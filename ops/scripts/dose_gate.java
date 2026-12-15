// dose_gate.java — deterministic dose and dosing-frequency gate for translated posts.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/dose_gate.py (port; same CLI flags, outputs, exit codes, regexes, semantics).
//   Verify:   java --source 25 ops/scripts/dose_gate.java --selftest
//   Expected: built-in controls including the real corpus defect, then "all controls pass" (exit 0).
//   Warn/strict: read-only, warnings only; --strict exits 1 when any finding exists.

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class dose_gate {
    static final List<String> TARGET_LANGS = List.of("es", "pt");
    static final int IFLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS;

    static final Pattern DOSE_RE = Pattern.compile(
        "(?<!\\d)(?<![\\w.])"
        + "(\\d{1,3}(?:[.,]\\d{3})*(?:[.,]\\d+)?|\\d+(?:[.,]\\d+)?)\\s*"
        + "(mg|mcg|µg|ug|ml|dl|cl|IU|UI|mmol|µmol|umol|ng|pg|kg|gr|g|l|L|meq|mEq|U)"
        + "(?![\\w])"
        + "\\s*(?:/\\s*(kg|day|día|dia|h|hour|hora|semana|week))?",
        IFLAGS);

    static final LinkedHashMap<String, String> UNIT_ALIASES = new LinkedHashMap<>();
    static {
        UNIT_ALIASES.put("mcg", "µg"); UNIT_ALIASES.put("ug", "µg");
        UNIT_ALIASES.put("microgramos", "µg"); UNIT_ALIASES.put("microgramas", "µg");
        UNIT_ALIASES.put("ui", "iu"); UNIT_ALIASES.put("iu", "iu"); UNIT_ALIASES.put("unidades", "iu");
        UNIT_ALIASES.put("gr", "g"); UNIT_ALIASES.put("gramo", "g"); UNIT_ALIASES.put("gramos", "g");
        UNIT_ALIASES.put("grama", "g"); UNIT_ALIASES.put("gramas", "g");
        UNIT_ALIASES.put("ml", "ml"); UNIT_ALIASES.put("cc", "ml");
        UNIT_ALIASES.put("dl", "dl"); UNIT_ALIASES.put("cl", "cl");
        UNIT_ALIASES.put("meq", "meq"); UNIT_ALIASES.put("u", "u"); UNIT_ALIASES.put("l", "l");
    }

    static final Pattern INTERVAL_EVERY_RE = Pattern.compile(
        "(?:every|cada|a cada)\\s+(\\d{1,2})\\s*"
        + "(hours?|hrs?|horas?|days?|dias?|días?|weeks?|semanas?|meses|months?)"
        + "(?![a-zà-ÿ])", IFLAGS);
    static final Pattern INTERVAL_EVERY_N_RE = Pattern.compile(
        "\\bde\\s+(\\d{1,2})\\s+em\\s+(\\d{1,2})\\s*(horas?|hours?|dias?|días?|days?|semanas?|weeks?)"
        + "(?![a-zà-ÿ])", IFLAGS);
    static final Pattern QNOTATION_RE = Pattern.compile("\\bq\\.?\\s?(\\d+)\\s?h\\b|\\bq\\.?d\\.?\\b", IFLAGS);

    record Freq(Integer perDay, Integer interval) {}

    static final LinkedHashMap<String, Freq> FREQUENCY_TABLE = new LinkedHashMap<>();
    static {
        FREQUENCY_TABLE.put("once daily", new Freq(1, null));
        FREQUENCY_TABLE.put("once a day", new Freq(1, null));
        FREQUENCY_TABLE.put("one time a day", new Freq(1, null));
        FREQUENCY_TABLE.put("twice daily", new Freq(2, null));
        FREQUENCY_TABLE.put("twice a day", new Freq(2, null));
        FREQUENCY_TABLE.put("two times a day", new Freq(2, null));
        FREQUENCY_TABLE.put("three times daily", new Freq(3, null));
        FREQUENCY_TABLE.put("three times a day", new Freq(3, null));
        FREQUENCY_TABLE.put("four times daily", new Freq(4, null));
        FREQUENCY_TABLE.put("four times a day", new Freq(4, null));
        FREQUENCY_TABLE.put("as needed", new Freq(null, null));
        FREQUENCY_TABLE.put("una vez al día", new Freq(1, null));
        FREQUENCY_TABLE.put("una vez al dia", new Freq(1, null));
        FREQUENCY_TABLE.put("una vez por día", new Freq(1, null));
        FREQUENCY_TABLE.put("dos veces al día", new Freq(2, null));
        FREQUENCY_TABLE.put("dos veces al dia", new Freq(2, null));
        FREQUENCY_TABLE.put("dos veces por día", new Freq(2, null));
        FREQUENCY_TABLE.put("tres veces al día", new Freq(3, null));
        FREQUENCY_TABLE.put("tres veces al dia", new Freq(3, null));
        FREQUENCY_TABLE.put("tres veces por día", new Freq(3, null));
        FREQUENCY_TABLE.put("cuatro veces al día", new Freq(4, null));
        FREQUENCY_TABLE.put("cuatro veces al dia", new Freq(4, null));
        FREQUENCY_TABLE.put("cada 24 horas", new Freq(1, 24));
        FREQUENCY_TABLE.put("cada 12 horas", new Freq(2, 12));
        FREQUENCY_TABLE.put("cada 8 horas", new Freq(3, 8));
        FREQUENCY_TABLE.put("cada 6 horas", new Freq(4, 6));
        FREQUENCY_TABLE.put("cada 4 horas", new Freq(6, 4));
        FREQUENCY_TABLE.put("según necesidad", new Freq(null, null));
        FREQUENCY_TABLE.put("si es necesario", new Freq(null, null));
        FREQUENCY_TABLE.put("uma vez ao dia", new Freq(1, null));
        FREQUENCY_TABLE.put("uma vez por dia", new Freq(1, null));
        FREQUENCY_TABLE.put("duas vezes ao dia", new Freq(2, null));
        FREQUENCY_TABLE.put("duas vezes por dia", new Freq(2, null));
        FREQUENCY_TABLE.put("três vezes ao dia", new Freq(3, null));
        FREQUENCY_TABLE.put("tres vezes ao dia", new Freq(3, null));
        FREQUENCY_TABLE.put("quatro vezes ao dia", new Freq(4, null));
        FREQUENCY_TABLE.put("a cada 12 horas", new Freq(2, 12));
        FREQUENCY_TABLE.put("a cada 8 horas", new Freq(3, 8));
        FREQUENCY_TABLE.put("a cada 6 horas", new Freq(4, 6));
        FREQUENCY_TABLE.put("a cada 4 horas", new Freq(6, 4));
        FREQUENCY_TABLE.put("conforme necessário", new Freq(null, null));
        FREQUENCY_TABLE.put("se necessário", new Freq(null, null));
        FREQUENCY_TABLE.put("qd", new Freq(1, null));
        FREQUENCY_TABLE.put("od", new Freq(1, null));
        FREQUENCY_TABLE.put("bid", new Freq(2, null));
        FREQUENCY_TABLE.put("bd", new Freq(2, null));
        FREQUENCY_TABLE.put("tid", new Freq(3, null));
        FREQUENCY_TABLE.put("tds", new Freq(3, null));
        FREQUENCY_TABLE.put("qid", new Freq(4, null));
        FREQUENCY_TABLE.put("qds", new Freq(4, null));
        FREQUENCY_TABLE.put("prn", new Freq(null, null));
        FREQUENCY_TABLE.put("qhs", new Freq(1, null));
        FREQUENCY_TABLE.put("hs", new Freq(1, null));
    }

    static final Set<String> ABBREVIATIONS = new HashSet<>(List.of(
        "qd", "od", "bid", "bd", "tid", "tds", "qid", "qds", "prn", "qhs"));

    static final LinkedHashMap<String, List<String>> SPELLED_UNITS = new LinkedHashMap<>();
    static {
        SPELLED_UNITS.put("g", List.of("g", "gramos", "gramas"));
        SPELLED_UNITS.put("mg", List.of("mg", "miligramos", "miligramas"));
        SPELLED_UNITS.put("ml", List.of("ml", "mililitros", "mililitros"));
        SPELLED_UNITS.put("dl", List.of("dl", "decilitros"));
        SPELLED_UNITS.put("cl", List.of("cl", "centilitros"));
        SPELLED_UNITS.put("l", List.of("l", "litros", "litro"));
        SPELLED_UNITS.put("kg", List.of("kg", "kilos", "quilos"));
        SPELLED_UNITS.put("µg", List.of("µg", "microgramos", "microgramas"));
        SPELLED_UNITS.put("iu", List.of("iu", "unidades internacionales"));
        SPELLED_UNITS.put("iU", List.of("iu", "unidades internacionales"));
        SPELLED_UNITS.put("meq", List.of("meq", "miliequivalentes"));
    }

    // ---------------- Python-ish helpers ----------------
    static boolean isPySpace(int cp) {
        return Character.isWhitespace(cp) || Character.isSpaceChar(cp) || cp == 0x85 || cp == 0x2028 || cp == 0x2029;
    }
    static String pyStrip(String s) {
        int start = 0, end = s.length();
        while (start < end) {
            int cp = s.codePointAt(start);
            if (!isPySpace(cp)) break;
            start += Character.charCount(cp);
        }
        while (end > start) {
            int cp = s.codePointBefore(end);
            if (!isPySpace(cp)) break;
            end -= Character.charCount(cp);
        }
        return s.substring(start, end);
    }
    static boolean pyTruthy(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean b) return b;
        if (o instanceof String s) return !s.isEmpty();
        if (o instanceof Number n) return n.doubleValue() != 0.0;
        if (o instanceof List<?> l) return !l.isEmpty();
        if (o instanceof Map<?, ?> m) return !m.isEmpty();
        return true;
    }
    static String cpSlice(String s, int maxCp) {
        int cps = s.codePointCount(0, s.length());
        if (cps <= maxCp) return s;
        int end = s.offsetByCodePoints(0, maxCp);
        return s.substring(0, end);
    }
    static String pyStringRepr(String s) {
        boolean hasSingle = s.indexOf('\'') >= 0, hasDouble = s.indexOf('"') >= 0;
        char q = (hasSingle && !hasDouble) ? '"' : '\'';
        StringBuilder sb = new StringBuilder();
        sb.append(q);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') sb.append("\\\\");
            else if (c == q) sb.append('\\').append(q);
            else if (c == '\n') sb.append("\\n");
            else if (c == '\r') sb.append("\\r");
            else if (c == '\t') sb.append("\\t");
            else sb.append(c);
        }
        sb.append(q);
        return sb.toString();
    }
    static String pyListRepr(List<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(pyStringRepr(items.get(i)));
        }
        return sb.append(']').toString();
    }
    static String pyFloatRepr(double d) {
        if (Double.isNaN(d)) return "NaN";
        if (Double.isInfinite(d)) return d < 0 ? "-Infinity" : "Infinity";
        if (d == 0.0) return (1.0 / d < 0) ? "-0.0" : "0.0";
        String s = Double.toString(d);
        boolean neg = s.startsWith("-");
        if (neg) s = s.substring(1);
        int eIdx = s.indexOf('E');
        int E = 0;
        if (eIdx >= 0) { E = Integer.parseInt(s.substring(eIdx + 1)); s = s.substring(0, eIdx); }
        int dot = s.indexOf('.');
        int frac = 0;
        if (dot >= 0) { frac = s.length() - dot - 1; s = s.substring(0, dot) + s.substring(dot + 1); }
        while (s.length() > 1 && s.startsWith("0")) s = s.substring(1);
        while (s.length() > 1 && s.endsWith("0")) { s = s.substring(0, s.length() - 1); frac -= 1; }
        if (s.equals("0")) return neg ? "-0.0" : "0.0";
        int power = E - frac;
        int exp10 = s.length() - 1 + power;
        StringBuilder out = new StringBuilder();
        if (neg) out.append('-');
        if (exp10 < -4 || exp10 >= 16) {
            out.append(s.charAt(0));
            if (s.length() > 1) out.append('.').append(s.substring(1));
            out.append('e');
            if (exp10 >= 0) out.append('+'); else out.append('-');
            int ae = Math.abs(exp10);
            if (ae < 10) out.append('0');
            out.append(ae);
        } else {
            int pointPos = s.length() + power;
            if (pointPos <= 0) {
                out.append("0.");
                for (int i = 0; i < -pointPos; i++) out.append('0');
                out.append(s);
            } else if (pointPos >= s.length()) {
                out.append(s);
                for (int i = s.length(); i < pointPos; i++) out.append('0');
                out.append(".0");
            } else {
                out.append(s, 0, pointPos).append('.').append(s.substring(pointPos));
            }
        }
        return out.toString();
    }

    // ---------------- JSON ----------------
    static String quoteString(String s, boolean ensureAscii) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20 || (ensureAscii && c > 0x7e)) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }
    static void dumpValue(Object v, StringBuilder sb, int level, int indent, boolean ensureAscii) {
        if (v == null) { sb.append("null"); return; }
        if (v instanceof Boolean b) { sb.append(b ? "true" : "false"); return; }
        if (v instanceof String s) { sb.append(quoteString(s, ensureAscii)); return; }
        if (v instanceof Double d) { sb.append(pyFloatRepr(d)); return; }
        if (v instanceof Float f) { sb.append(pyFloatRepr(f.doubleValue())); return; }
        if (v instanceof Number n) { sb.append(n.toString()); return; }
        if (v instanceof Map<?, ?> m) {
            if (m.isEmpty()) { sb.append("{}"); return; }
            sb.append('{');
            if (indent >= 0) sb.append('\n');
            int j = 0;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (indent >= 0) sb.append(" ".repeat(indent * (level + 1)));
                sb.append(quoteString(String.valueOf(e.getKey()), ensureAscii));
                sb.append(indent >= 0 ? ": " : ":");
                dumpValue(e.getValue(), sb, level + 1, indent, ensureAscii);
                if (++j < m.size()) sb.append(indent >= 0 ? ",\n" : ",");
            }
            if (indent >= 0) sb.append('\n').append(" ".repeat(indent * level));
            sb.append('}');
            return;
        }
        if (v instanceof List<?> l) {
            if (l.isEmpty()) { sb.append("[]"); return; }
            sb.append('[');
            if (indent >= 0) sb.append('\n');
            for (int i = 0; i < l.size(); i++) {
                if (indent >= 0) sb.append(" ".repeat(indent * (level + 1)));
                dumpValue(l.get(i), sb, level + 1, indent, ensureAscii);
                if (i + 1 < l.size()) sb.append(indent >= 0 ? ",\n" : ",");
            }
            if (indent >= 0) sb.append('\n').append(" ".repeat(indent * level));
            sb.append(']');
            return;
        }
        sb.append(quoteString(String.valueOf(v), ensureAscii));
    }
    static String dumps(Object v, boolean ensureAscii, int indent) {
        StringBuilder sb = new StringBuilder();
        dumpValue(v, sb, 0, indent, ensureAscii);
        return sb.toString();
    }
    static RuntimeException jsonError(String msg) { return new RuntimeException("JSON error: " + msg); }
    static final class Parser {
        final String s; int i = 0; final int n;
        Parser(String s) { this.s = s; this.n = s.length(); }
        void ws() { while (i < n) { char c = s.charAt(i); if (c == ' ' || c == '\t' || c == '\n' || c == '\r') i++; else break; } }
        Object value() {
            ws();
            if (i >= n) throw jsonError("Expecting value");
            char c = s.charAt(i);
            if (c == '{') return object();
            if (c == '[') return array();
            if (c == '"') return string();
            if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
            if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
            if (s.startsWith("null", i)) { i += 4; return null; }
            if (c == '-' || (c >= '0' && c <= '9')) return number();
            throw jsonError("Expecting value at " + i);
        }
        Map<String, Object> object() {
            i++;
            LinkedHashMap<String, Object> m = new LinkedHashMap<>();
            ws();
            if (i < n && s.charAt(i) == '}') { i++; return m; }
            while (true) {
                ws();
                if (i >= n || s.charAt(i) != '"') throw jsonError("Expecting property name at " + i);
                String k = string();
                ws();
                if (i >= n || s.charAt(i) != ':') throw jsonError("Expecting ':' at " + i);
                i++;
                m.put(k, value());
                ws();
                if (i >= n) throw jsonError("Expecting ',' delimiter");
                char c = s.charAt(i);
                if (c == ',') { i++; continue; }
                if (c == '}') { i++; return m; }
                throw jsonError("Expecting ',' delimiter at " + i);
            }
        }
        List<Object> array() {
            i++;
            ArrayList<Object> a = new ArrayList<>();
            ws();
            if (i < n && s.charAt(i) == ']') { i++; return a; }
            while (true) {
                a.add(value());
                ws();
                if (i >= n) throw jsonError("Expecting ',' delimiter");
                char c = s.charAt(i);
                if (c == ',') { i++; continue; }
                if (c == ']') { i++; return a; }
                throw jsonError("Expecting ',' delimiter at " + i);
            }
        }
        String string() {
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < n) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (i >= n) throw jsonError("Unterminated escape");
                    char e = s.charAt(i++);
                    switch (e) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (i + 4 > n) throw jsonError("Invalid \\u escape");
                            sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                            i += 4;
                        }
                        default -> throw jsonError("Invalid escape");
                    }
                } else sb.append(c);
            }
            throw jsonError("Unterminated string");
        }
        Object number() {
            int start = i;
            if (s.charAt(i) == '-') i++;
            while (i < n && Character.isDigit(s.charAt(i))) i++;
            boolean isFloat = false;
            if (i < n && s.charAt(i) == '.') { isFloat = true; i++; while (i < n && Character.isDigit(s.charAt(i))) i++; }
            if (i < n && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) {
                isFloat = true; i++;
                if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) i++;
                while (i < n && Character.isDigit(s.charAt(i))) i++;
            }
            String tok = s.substring(start, i);
            if (isFloat) return Double.parseDouble(tok);
            try { return Long.parseLong(tok); }
            catch (NumberFormatException e) { return new BigInteger(tok); }
        }
    }
    static Object parseJson(String s) {
        Parser p = new Parser(s);
        Object v = p.value();
        p.ws();
        if (p.i != p.n) throw jsonError("Extra data at " + p.i);
        return v;
    }
    @SuppressWarnings("unchecked")
    static LinkedHashMap<String, Object> asMap(Object o) { return (LinkedHashMap<String, Object>) o; }
    @SuppressWarnings("unchecked")
    static List<Object> asList(Object o) { return (List<Object>) o; }

    // ---------------- fnmatch ----------------
    static String fnTranslate(String pat) {
        StringBuilder res = new StringBuilder();
        int i = 0, n = pat.length();
        while (i < n) {
            char c = pat.charAt(i++);
            if (c == '*') res.append(".*");
            else if (c == '?') res.append('.');
            else if (c == '[') {
                int j = i;
                if (j < n && pat.charAt(j) == '!') j++;
                if (j < n && pat.charAt(j) == ']') j++;
                while (j < n && pat.charAt(j) != ']') j++;
                if (j >= n) res.append("\\[");
                else {
                    String stuff = pat.substring(i, j).replace("\\", "\\\\");
                    i = j + 1;
                    if (!stuff.isEmpty() && stuff.charAt(0) == '!') stuff = "^" + stuff.substring(1);
                    else if (!stuff.isEmpty() && stuff.charAt(0) == '^') stuff = "\\" + stuff;
                    res.append('[').append(stuff).append(']');
                }
            } else {
                if ("\\.^$*+?{}[]|()".indexOf(c) >= 0) res.append('\\');
                res.append(c);
            }
        }
        res.append("\\z");
        return res.toString();
    }
    static boolean fnmatch(String name, String pat) {
        return Pattern.compile(fnTranslate(pat), Pattern.DOTALL).matcher(name).matches();
    }

    // ---------------- dose logic ----------------
    static boolean allDigitsNonEmpty(String s) {
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) if (!Character.isDigit(s.charAt(i))) return false;
        return true;
    }

    static String canonicalValue(String raw) {
        String value;
        if (raw.contains(",") && raw.contains(".")) {
            value = raw.lastIndexOf(',') < raw.lastIndexOf('.')
                ? raw.replace(",", "") : raw.replace(".", "").replace(",", ".");
        } else if (raw.contains(",")) {
            int idx = raw.lastIndexOf(',');
            String head = raw.substring(0, idx), tail = raw.substring(idx + 1);
            boolean thousands = tail.length() == 3 && !head.isEmpty() && !head.equals("0") && allDigitsNonEmpty(head);
            value = thousands ? raw.replace(",", "") : raw.replace(",", ".");
        } else if (raw.contains(".") && countChar(raw, '.') == 1) {
            int idx = raw.lastIndexOf('.');
            String head = raw.substring(0, idx), tail = raw.substring(idx + 1);
            boolean thousands = tail.length() == 3 && !head.isEmpty() && !head.equals("0") && allDigitsNonEmpty(head);
            value = thousands ? raw.replace(".", "") : raw;
        } else {
            value = countChar(raw, '.') > 1 ? raw.replace(".", "") : raw;
        }
        double number;
        try {
            number = Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
        if (Double.isInfinite(number) || Double.isNaN(number)) return null;
        if (number == Math.rint(number)) {
            return new BigDecimal(number).toBigInteger().toString();
        }
        return pyFloatRepr(number);
    }
    static int countChar(String s, char c) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == c) n++;
        return n;
    }

    static List<String> doseValues(String text) {
        Map<String, String> basisMap = new HashMap<>();
        basisMap.put("day", "day"); basisMap.put("día", "day"); basisMap.put("dia", "day"); basisMap.put("d", "day");
        basisMap.put("week", "week"); basisMap.put("semana", "week");
        basisMap.put("hour", "hour"); basisMap.put("hora", "hour"); basisMap.put("h", "hour");
        basisMap.put("kg", "kg");
        List<String> out = new ArrayList<>();
        Matcher m = DOSE_RE.matcher(text);
        while (m.find()) {
            String value = canonicalValue(m.group(1));
            if (value == null) continue;
            String unitLower = m.group(2).toLowerCase(Locale.ROOT);
            String unit = UNIT_ALIASES.getOrDefault(unitLower, unitLower);
            String token = value + unit;
            String basis = m.group(3);
            if (basis != null && !basis.isEmpty()) {
                String bl = basis.toLowerCase(Locale.ROOT);
                token += "/" + basisMap.getOrDefault(bl, bl);
            }
            out.add(token);
        }
        return out;
    }

    static final String LETTER = "[^\\W\\d_]";
    static final Map<String, Pattern> PHRASE_PATTERNS = new HashMap<>();
    static {
        for (String phrase : FREQUENCY_TABLE.keySet()) {
            PHRASE_PATTERNS.put(phrase, Pattern.compile(
                "(?<!" + LETTER + ")" + Pattern.quote(phrase) + "(?!" + LETTER + ")",
                Pattern.UNICODE_CHARACTER_CLASS));
        }
    }

    static boolean hasPhrase(String phrase, String text) {
        Pattern p = PHRASE_PATTERNS.get(phrase);
        if (p == null) {
            p = Pattern.compile("(?<!" + LETTER + ")" + Pattern.quote(phrase) + "(?!" + LETTER + ")",
                Pattern.UNICODE_CHARACTER_CLASS);
        }
        return p.matcher(text).find();
    }

    static final Pattern WS_RE = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

    static Integer intervalHours(String unit, int count) {
        unit = unit.toLowerCase(Locale.ROOT);
        if (unit.startsWith("hour") || unit.startsWith("hora") || unit.startsWith("h")) return count;
        if (unit.startsWith("dia") || unit.startsWith("día") || unit.startsWith("day") || unit.startsWith("d")) return count * 24;
        if (unit.startsWith("week") || unit.startsWith("semana")) return count * 24 * 7;
        return null;
    }

    static Set<Freq> frequencies(String text) {
        String lowered = " " + WS_RE.matcher(text.toLowerCase(Locale.ROOT)).replaceAll(" ") + " ";
        Set<Freq> found = new LinkedHashSet<>();
        for (Map.Entry<String, Freq> e : FREQUENCY_TABLE.entrySet()) {
            if (hasPhrase(e.getKey(), lowered)) found.add(e.getValue());
        }
        Matcher m = INTERVAL_EVERY_RE.matcher(lowered);
        while (m.find()) {
            Integer hours = intervalHours(m.group(2), Integer.parseInt(m.group(1)));
            if (hours != null && hours != 0) found.add(new Freq(null, hours));
        }
        Matcher mn = INTERVAL_EVERY_N_RE.matcher(lowered);
        while (mn.find()) {
            Integer hours = intervalHours(mn.group(3), Integer.parseInt(mn.group(2)));
            if (hours != null && hours != 0) found.add(new Freq(null, hours));
        }
        Matcher mq = QNOTATION_RE.matcher(lowered);
        if (mq.find()) {
            String g1 = mq.group(1);
            if (g1 != null && !g1.isEmpty()) found.add(new Freq(null, Integer.parseInt(g1)));
        }
        return found;
    }

    static int intervalToPerDay(int intervalHours) {
        if (intervalHours == 0) return 0;
        int r = (int) Math.rint(24.0 / intervalHours);
        return Math.max(1, r);
    }

    static Freq normalise(Freq canonical) {
        Integer perDay = canonical.perDay();
        Integer interval = canonical.interval();
        if (perDay == null && interval != null && interval != 0) {
            perDay = intervalToPerDay(interval);
        }
        return new Freq(perDay, null);
    }

    static boolean valueThenWord(String value, List<String> words, String text) {
        Set<String> forms = new LinkedHashSet<>();
        forms.add(value);
        if (value.contains(".")) forms.add(value.replace(".", ","));
        StringBuilder alts = new StringBuilder();
        for (int i = 0; i < words.size(); i++) {
            if (i > 0) alts.append('|');
            alts.append(Pattern.quote(words.get(i)));
        }
        for (String form : forms) {
            String pat = "(?<!\\d)" + Pattern.quote(form) + "\\s+(?:" + alts + ")(?![a-zà-ÿ])";
            if (Pattern.compile(pat, IFLAGS).matcher(text).find()) return true;
        }
        return false;
    }

    static String validateRecords(List<Object> records, String source) {
        String[] required = {"id", "post", "lang", "block", "en", "target"};
        for (int index = 0; index < records.size(); index++) {
            Object ro = records.get(index);
            if (!(ro instanceof Map<?, ?>)) return source + ": record " + index + " is not an object";
            Map<String, Object> record = asMap(ro);
            List<String> missing = new ArrayList<>();
            for (String key : required) if (!record.containsKey(key)) missing.add(key);
            if (!missing.isEmpty()) return source + ": record " + index + " is missing " + pyListRepr(missing);
        }
        return null;
    }

    static boolean restatesEnglishSchedule(String en, String target) {
        List<String> enDoses = doseValues(en);
        if (enDoses.isEmpty()) return false;
        return enDoses.size() >= 2 && doseValues(target).size() >= enDoses.size();
    }

    static String intList(Set<Integer> values) {
        List<Integer> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(sorted.get(i));
        }
        return sb.append(']').toString();
    }

    static final Pattern DOSE_PREFIX = Pattern.compile("^(\\d+(?:\\.\\d+)?)");

    static List<String> checkPair(String en, String target) {
        List<String> findings = new ArrayList<>();
        List<String> enDoses = doseValues(en), targetDoses = doseValues(target);
        for (String dose : enDoses) {
            if (targetDoses.contains(dose)) continue;
            Matcher vm = DOSE_PREFIX.matcher(dose);
            String value = vm.lookingAt() ? vm.group(1) : null;
            String unit = value != null ? dose.substring(value.length()) : "";
            List<String> spelled = SPELLED_UNITS.getOrDefault(unit, List.of());
            if (value != null && valueThenWord(value, spelled, target)) continue;
            findings.add("dose missing: " + dose);
        }

        Set<Freq> enFreq = new LinkedHashSet<>();
        for (Freq f : frequencies(en)) enFreq.add(normalise(f));
        Set<Freq> targetFreq = new LinkedHashSet<>();
        for (Freq f : frequencies(target)) targetFreq.add(normalise(f));
        Set<Integer> enPerDay = new LinkedHashSet<>();
        for (Freq f : enFreq) if (f.perDay() != null && f.perDay() != 0) enPerDay.add(f.perDay());
        Set<Integer> targetPerDay = new LinkedHashSet<>();
        for (Freq f : targetFreq) if (f.perDay() != null && f.perDay() != 0) targetPerDay.add(f.perDay());
        if (!enPerDay.isEmpty() && !targetPerDay.isEmpty() && Collections.disjoint(enPerDay, targetPerDay)) {
            findings.add("frequency mismatch: EN " + intList(enPerDay) + "x/day vs target "
                + intList(targetPerDay) + "x/day");
        }
        if (!enPerDay.isEmpty() && targetPerDay.isEmpty()) {
            findings.add("frequency dropped: EN states " + intList(enPerDay) + "x/day, target states none");
        }
        List<Freq> targetOnly = new ArrayList<>();
        for (Freq f : targetFreq) if (!enFreq.contains(f)) targetOnly.add(f);
        targetOnly.sort((a, b) -> {
            int c = compareNullable(a.perDay(), b.perDay());
            if (c != 0) return c;
            return compareNullable(a.interval(), b.interval());
        });
        for (Freq f : targetOnly) {
            Integer perDay = f.perDay();
            if (perDay == null || perDay == 0) continue;
            if (restatesEnglishSchedule(en, target)) continue;
            findings.add("frequency invented: target schedules " + perDay + "x/day, EN does not");
        }

        String loweredTarget = target.toLowerCase(Locale.ROOT);
        Set<Integer> enWords = new LinkedHashSet<>();
        for (Freq f : enFreq) if (f.perDay() != null && f.perDay() != 0) enWords.add(f.perDay());
        String enLower = en.toLowerCase(Locale.ROOT);
        for (Map.Entry<String, Freq> e : FREQUENCY_TABLE.entrySet()) {
            String phrase = e.getKey();
            if (!ABBREVIATIONS.contains(phrase) || !hasPhrase(phrase, loweredTarget)) continue;
            Freq canonical = normalise(e.getValue());
            if (canonical.perDay() != null && enWords.contains(canonical.perDay())
                && !hasPhrase(phrase, enLower)) {
                findings.add("frequency left as abbreviation in target: " + phrase.toUpperCase(Locale.ROOT));
            }
        }
        return findings;
    }

    static int compareNullable(Integer a, Integer b) {
        if (a == null && b == null) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return Integer.compare(a, b);
    }

    static int selftest() {
        Object[][] cases = {
            {"faithful-tid-expanded", "Take it TID with food.", "Tómelo tres veces al día con comida.", false},
            {"real-corpus-defect-tid-as-interval", "Take it 550 mg TID with food.",
                "Tómelo 550 mg cada 3 horas con comida.", true},
            {"dose-dropped", "Start at 0.5 mg and titrate to 4.5 mg.",
                "Empiece en 0,5 mg y aumente la dosis.", true},
            {"faithful-dose-and-interval", "4.5 mg once daily.", "4,5 mg una vez al día.", false},
            {"faithful-average-not-frequency", "The trial ran for 3 weeks with 2 mg/kg/day.",
                "El ensayo duró 3 semanas con 2 mg/kg/día.", false},
            {"faithful-word-to-interval", "Take it twice daily.", "Tómelo cada 12 horas.", false},
            {"faithful-tid-to-interval", "Take it TID.", "Tómelo cada 8 horas.", false},
            {"faithful-mcg-to-micrograms", "25 mcg once daily.", "25 µg una vez al día.", false},
            {"faithful-spelled-unit-comma", "0.5 g three times daily.", "0,5 gramos tres veces al día.", false},
            {"faithful-thousands-dose", "Give 2.000 mg once daily.", "Administrar 2000 mg una vez al día.", false},
            {"defect-abbreviation-kept", "Take it three times a day.", "Tómelo TID.", true},
            {"faithful-restated-schedule", "The standard dose is 500 mg twice daily, not 250 mg daily.",
                "La dosis estándar es 500 mg dos veces al día, no 250 mg al día.", false},
            {"defect-invented-schedule", "Take 500 mg.", "Tome 500 mg cada 8 horas.", true},
        };
        int passed = 0;
        for (Object[] c : cases) {
            String name = (String) c[0], en = (String) c[1], target = (String) c[2];
            boolean expectFinding = (Boolean) c[3];
            List<String> findings = checkPair(en, target);
            boolean ok = !findings.isEmpty() == expectFinding;
            if (ok) passed++;
            String line = String.format(Locale.ROOT, "  control %-34s findings=%2d expect=%-8s %s",
                name, findings.size(), expectFinding ? "findings" : "clean", ok ? "PASS" : "FAIL");
            if (!findings.isEmpty() && !ok) line += "  " + findings.get(0);
            System.out.println(line);
        }
        System.out.println(passed == cases.length ? "all controls pass" : passed + "/" + cases.length + " pass");
        return passed == cases.length ? 0 : 1;
    }

    static void usage() {
        System.out.println("usage: dose_gate.java [--align ALIGN] [--json JSON] [--only ONLY] [--langs LANGS [LANGS ...]]");
        System.out.println("       [--top TOP] [--selftest] [--strict]");
    }
    static void argError(String msg) {
        System.err.println("usage: dose_gate.java [-h] [--align ALIGN] [--json JSON] [--only ONLY]");
        System.err.println("dose_gate.java: error: " + msg);
        System.exit(2);
    }
    static String missing(String flag) { argError("argument " + flag + ": expected one argument"); return null; }

    static <T> List<T> pySlice(List<T> list, int top) {
        int n = list.size();
        if (top >= 0) return list.subList(0, Math.min(top, n));
        int start = Math.max(0, n + top);
        return list.subList(start, n);
    }

    static int run(String[] args) {
        String align = "tmp/align.json";
        String jsonOut = "tmp/dose.json";
        String only = null;
        List<String> langs = new ArrayList<>(TARGET_LANGS);
        long top = 15;
        boolean selftest = false, strict = false;
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            String inlineVal = null;
            if (arg.startsWith("--") && arg.contains("=")) {
                inlineVal = arg.substring(arg.indexOf('=') + 1);
                arg = arg.substring(0, arg.indexOf('='));
            }
            switch (arg) {
                case "-h", "--help": usage(); return 0;
                case "--align": align = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : missing("--align")); break;
                case "--json": jsonOut = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : missing("--json")); break;
                case "--only": only = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : missing("--only")); break;
                case "--top": {
                    String v = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : missing("--top"));
                    try { top = Long.parseLong(v); } catch (NumberFormatException e) { argError("argument --top: invalid int value: '" + v + "'"); }
                    break;
                }
                case "--langs": {
                    langs = new ArrayList<>();
                    if (inlineVal != null) langs.add(inlineVal);
                    else {
                        boolean consumed = false;
                        while (i + 1 < args.length && !args[i + 1].startsWith("-")) {
                            langs.add(args[++i]);
                            consumed = true;
                        }
                        if (!consumed) argError("argument --langs: expected at least one argument");
                    }
                    break;
                }
                case "--selftest": selftest = true; break;
                case "--strict": strict = true; break;
                default: argError("unrecognized arguments: " + args[i]);
            }
        }
        if (selftest) return selftest();

        Path path = Path.of(align);
        if (!Files.exists(path)) {
            System.err.println("ERROR: " + path + " not found; run paragraph_align.py first");
            return 2;
        }
        Object data;
        try {
            data = parseJson(Files.readString(path, StandardCharsets.UTF_8));
        } catch (Exception exc) {
            String msg = exc.getMessage() != null ? exc.getMessage() : exc.getClass().getSimpleName();
            System.err.println("ERROR: " + path + " is not valid JSON: " + msg);
            return 2;
        }
        Object recordsObj = data instanceof Map<?, ?> ? asMap(data).get("records") : data;
        if (!(recordsObj instanceof List<?>) || ((List<?>) recordsObj).isEmpty()) {
            System.err.println("ERROR: " + path + " contains no paragraph records");
            return 2;
        }
        List<Object> records = asList(recordsObj);
        String problem = validateRecords(records, path.toString());
        if (problem != null) {
            System.err.println("ERROR: " + problem);
            return 2;
        }

        if (only != null) {
            List<String> patterns = new ArrayList<>();
            for (String p : only.split(",", -1)) {
                String t = pyStrip(p);
                if (!t.isEmpty()) patterns.add(t);
            }
            List<Object> filtered = new ArrayList<>();
            for (Object ro : records) {
                Map<String, Object> r = asMap(ro);
                String post = String.valueOf(r.get("post"));
                boolean match = false;
                for (String pat : patterns) {
                    if (fnmatch(post, pat) || post.contains(pat)) { match = true; break; }
                }
                if (match) filtered.add(ro);
            }
            records = filtered;
        }

        int examined = 0;
        List<Map<String, Object>> findings = new ArrayList<>();
        for (Object ro : records) {
            Map<String, Object> record = asMap(ro);
            if (pyTruthy(record.get("guard")) || !langs.contains(String.valueOf(record.get("lang")))) continue;
            String en = String.valueOf(record.get("en"));
            String target = String.valueOf(record.get("target"));
            if (doseValues(en).isEmpty() && frequencies(en).isEmpty()) continue;
            examined++;
            List<String> issues = checkPair(en, target);
            if (!issues.isEmpty()) {
                LinkedHashMap<String, Object> f = new LinkedHashMap<>();
                f.put("id", record.get("id"));
                f.put("post", record.get("post"));
                f.put("lang", record.get("lang"));
                f.put("block", record.get("block"));
                f.put("issues", new ArrayList<Object>(issues));
                f.put("en", record.get("en"));
                f.put("target", record.get("target"));
                findings.add(f);
            }
        }

        LinkedHashMap<String, Object> out = new LinkedHashMap<>();
        out.put("findings", new ArrayList<Object>(findings));
        out.put("count", (long) findings.size());
        try {
            Files.writeString(Path.of(jsonOut), dumps(out, false, 1), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Set<String> posts = new LinkedHashSet<>();
        for (Map<String, Object> f : findings) posts.add(String.valueOf(f.get("post")));
        System.out.println("dose gate: " + findings.size() + " finding(s) across "
            + posts.size() + " post(s), " + examined + " dose-bearing paragraph(s) examined");
        for (Map<String, Object> f : pySlice(findings, (int) top)) {
            String post = cpSlice(String.valueOf(f.get("post")), 44);
            StringBuilder issues = new StringBuilder();
            for (Object o : asList(f.get("issues"))) {
                if (issues.length() > 0) issues.append("; ");
                issues.append(String.valueOf(o));
            }
            System.out.println("  " + f.get("lang") + " " + post + "#" + f.get("block") + ": "
                + cpSlice(issues.toString(), 110));
        }
        if (only != null && examined == 0) {
            System.err.println("ERROR: --only " + pyStringRepr(only) + " matched no dose-bearing paragraph");
            return 2;
        }
        if (strict && !findings.isEmpty()) return 1;
        return 0;
    }

    public static void main(String[] args) {
        System.exit(run(args));
    }
}
