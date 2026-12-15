// cross_check.java — figure-of-speech (calque) triage plus second-translator cross-check.
//
// Port of ops/scripts/cross_check.py to Java 25 single-file launcher form.
// Same CLI flags, outputs, exit codes, regexes and semantics. The dose/frequency
// helpers imported from dose_gate.py are inlined here.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces / extends: ops/scripts/cross_check.py (Python; ported to Java 25).
//   Why: no Python in the repo unless a hard blocker makes Java impossible.
//   Verify:
//     java ops/scripts/cross_check.java --selftest
//     java ops/scripts/cross_check.java --figures --align tmp/align.json --out tmp/figures.json
//   Semantics:
//     Read-only. --strict exits 1 on any disagreement (cross-check) or candidate (figures).

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class cross_check {
    static final int PYFLAGS = Pattern.UNICODE_CHARACTER_CLASS;
    static final int PYI = Pattern.UNICODE_CHARACTER_CLASS | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

    static final String DOC = "Figure-of-speech (calque) triage plus second-translator cross-check.\n\n"
        + "Extends the cross-check with a *mechanical* calque detector. A calque — an\n"
        + "idiom or metaphor transferred word-for-word instead of rendered with the target\n"
        + "language's own expression — is invisible to every other check in this repo.";

    static final Pattern NUMBER_RE = Pattern.compile("\\d+(?:[.,]\\d+)*", PYFLAGS);
    static final Set<String> NEGATIONS = new HashSet<>(Arrays.asList(
        "no", "not", "never", "none", "neither", "nor", "without", "cannot", "can't",
        "sin", "nunca", "ningún", "ningun", "ninguna", "tampoco", "nada", "sem",
        "não", "nao", "nenhum", "nenhuma", "jamais"));
    static final Pattern CAP_TOKEN_RE = Pattern.compile("\\b[A-Z][A-Za-z0-9-]{2,}\\b", PYFLAGS);
    static final Set<String> ENTITY_STOP = new HashSet<>(Arrays.asList(
        "The", "This", "That", "These", "Those", "There", "Then", "They", "It",
        "In", "If", "For", "And", "But", "Not", "All", "Any", "One", "Two",
        "What", "Why", "How", "When", "Where", "Which", "Who", "You", "Your",
        "Our", "We", "It", "A", "An", "ME", "CFS"));

    // -----------------------------------------------------------------------
    // Python-compatible helpers + JSON
    // -----------------------------------------------------------------------

    static String cpSlice(String s, int from, int to) {
        int total = s.codePointCount(0, s.length());
        int a = Math.max(0, Math.min(total, from));
        int b = Math.max(a, Math.min(total, to));
        return s.substring(s.offsetByCodePoints(0, a), s.offsetByCodePoints(0, b));
    }

    static boolean isPySpace(int cp) {
        return Character.isWhitespace(cp) || Character.isSpaceChar(cp);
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

    static List<String> pySplitWords(String s) {
        List<String> out = new ArrayList<>();
        int i = 0, n = s.length();
        while (i < n) {
            int cp = s.codePointAt(i);
            if (isPySpace(cp)) { i += Character.charCount(cp); continue; }
            int start = i;
            while (i < n) {
                cp = s.codePointAt(i);
                if (isPySpace(cp)) break;
                i += Character.charCount(cp);
            }
            out.add(s.substring(start, i));
        }
        return out;
    }

    static List<String> splitLines(String s) {
        List<String> out = new ArrayList<>();
        int i = 0, n = s.length(), start = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '\n' || c == '\r') {
                out.add(s.substring(start, i));
                if (c == '\r' && i + 1 < n && s.charAt(i + 1) == '\n') i++;
                i++;
                start = i;
            } else i++;
        }
        if (start < n) out.add(s.substring(start));
        return out;
    }

    static String pyLower(String s) { return s.toLowerCase(Locale.ROOT); }

    static String pyFloatRepr(double d) {
        if (Double.isNaN(d)) return "NaN";
        if (Double.isInfinite(d)) return d > 0 ? "Infinity" : "-Infinity";
        if (d == 0.0) return (1.0 / d < 0) ? "-0.0" : "0.0";
        boolean neg = d < 0;
        double ad = Math.abs(d);
        String s = Double.toString(ad);
        int e = 0;
        int ei = s.indexOf('E');
        String mant;
        if (ei >= 0) {
            mant = s.substring(0, ei);
            e = Integer.parseInt(s.substring(ei + 1));
        } else mant = s;
        int dot = mant.indexOf('.');
        String intPart = dot >= 0 ? mant.substring(0, dot) : mant;
        String fracPart = dot >= 0 ? mant.substring(dot + 1) : "";
        String all = intPart + fracPart;
        int pointPos = intPart.length();
        int first = 0;
        while (first < all.length() && all.charAt(first) == '0') first++;
        if (first == all.length()) return neg ? "-0.0" : "0.0";
        int exponent = pointPos - first - 1 + e;
        String sig = all.substring(first);
        int end = sig.length();
        while (end > 1 && sig.charAt(end - 1) == '0') end--;
        sig = sig.substring(0, end);
        StringBuilder out = new StringBuilder();
        if (neg) out.append('-');
        if (exponent >= -4 && exponent < 16) {
            if (exponent >= 0) {
                if (sig.length() <= exponent + 1) {
                    out.append(sig);
                    for (int k = sig.length(); k < exponent + 1; k++) out.append('0');
                    out.append(".0");
                } else {
                    out.append(sig, 0, exponent + 1).append('.').append(sig, exponent + 1, sig.length());
                }
            } else {
                out.append("0.");
                for (int k = 0; k < -exponent - 1; k++) out.append('0');
                out.append(sig);
            }
        } else {
            out.append(sig.charAt(0));
            if (sig.length() > 1) out.append('.').append(sig, 1, sig.length());
            out.append('e');
            if (exponent >= 0) out.append('+'); else out.append('-');
            int ae = Math.abs(exponent);
            if (ae < 10) out.append('0');
            out.append(ae);
        }
        return out.toString();
    }

    static String pyReprStr(String s) {
        char quote = '\'';
        boolean hasSingle = s.indexOf('\'') >= 0;
        boolean hasDouble = s.indexOf('"') >= 0;
        if (hasSingle && !hasDouble) quote = '"';
        StringBuilder sb = new StringBuilder();
        sb.append(quote);
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == '\\') sb.append("\\\\");
            else if (cp == quote) sb.append('\\').append((char) cp);
            else if (cp == '\n') sb.append("\\n");
            else if (cp == '\r') sb.append("\\r");
            else if (cp == '\t') sb.append("\\t");
            else if (cp < 0x20 || cp == 0x7f) sb.append(String.format("\\x%02x", cp));
            else sb.appendCodePoint(cp);
        }
        sb.append(quote);
        return sb.toString();
    }

    static String pyRepr(Object o) {
        if (o == null) return "None";
        if (o instanceof String s) return pyReprStr(s);
        if (o instanceof Boolean b) return b ? "True" : "False";
        if (o instanceof Double d) return pyFloatRepr(d);
        if (o instanceof Number n) return n.toString();
        if (o instanceof List<?> l) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(pyRepr(l.get(i)));
            }
            return sb.append("]").toString();
        }
        if (o instanceof Map<?, ?> m) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!first) sb.append(", ");
                first = false;
                sb.append(pyRepr(e.getKey())).append(": ").append(pyRepr(e.getValue()));
            }
            return sb.append("}").toString();
        }
        return String.valueOf(o);
    }

    static double pyRound(double x, int nd) {
        if (!Double.isFinite(x)) return x;
        return new BigDecimal(x).setScale(nd, RoundingMode.HALF_EVEN).doubleValue();
    }

    static String fixed2(double x) {
        return new BigDecimal(x).setScale(2, RoundingMode.HALF_EVEN).toPlainString();
    }

    static String replaceWithFunction(Pattern p, String text, Function<Matcher, String> fn) {
        Matcher m = p.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(fn.apply(m)));
        m.appendTail(sb);
        return sb.toString();
    }

    static class JsonException extends RuntimeException {
        JsonException(String m) { super(m); }
    }

    static Object jsonParse(String s) {
        Parser p = new Parser(s);
        Object v = p.value();
        p.ws();
        if (p.i != s.length()) throw new JsonException("Extra data: char " + p.i);
        return v;
    }

    static class Parser {
        final String s;
        int i;
        Parser(String s) { this.s = s; }
        void ws() {
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') i++; else break;
            }
        }
        Object value() {
            ws();
            if (i >= s.length()) throw new JsonException("Expecting value");
            char c = s.charAt(i);
            if (c == '{') return object();
            if (c == '[') return array();
            if (c == '"') return string();
            if (c == '-' || (c >= '0' && c <= '9')) return number();
            if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
            if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
            if (s.startsWith("null", i)) { i += 4; return null; }
            throw new JsonException("Expecting value: char " + i);
        }
        Map<String, Object> object() {
            Map<String, Object> m = new LinkedHashMap<>();
            i++;
            ws();
            if (i < s.length() && s.charAt(i) == '}') { i++; return m; }
            while (true) {
                ws();
                if (i >= s.length() || s.charAt(i) != '"') throw new JsonException("Expecting property name");
                String k = string();
                ws();
                if (i >= s.length() || s.charAt(i) != ':') throw new JsonException("Expecting ':' delimiter");
                i++;
                m.put(k, value());
                ws();
                if (i >= s.length()) throw new JsonException("Expecting ',' delimiter");
                char c = s.charAt(i);
                if (c == ',') { i++; continue; }
                if (c == '}') { i++; return m; }
                throw new JsonException("Expecting ',' delimiter: char " + i);
            }
        }
        List<Object> array() {
            List<Object> l = new ArrayList<>();
            i++;
            ws();
            if (i < s.length() && s.charAt(i) == ']') { i++; return l; }
            while (true) {
                l.add(value());
                ws();
                if (i >= s.length()) throw new JsonException("Expecting ',' delimiter");
                char c = s.charAt(i);
                if (c == ',') { i++; continue; }
                if (c == ']') { i++; return l; }
                throw new JsonException("Expecting ',' delimiter: char " + i);
            }
        }
        String string() {
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (i >= s.length()) throw new JsonException("Invalid \\escape");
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
                            if (i + 4 > s.length()) throw new JsonException("Invalid \\uXXXX escape");
                            sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                            i += 4;
                        }
                        default -> throw new JsonException("Invalid \\escape: " + e);
                    }
                } else sb.append(c);
            }
            throw new JsonException("Unterminated string");
        }
        Object number() {
            int start = i;
            if (s.charAt(i) == '-') i++;
            while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            boolean flt = false;
            if (i < s.length() && s.charAt(i) == '.') {
                flt = true; i++;
                while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            }
            if (i < s.length() && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) {
                flt = true; i++;
                if (i < s.length() && (s.charAt(i) == '+' || s.charAt(i) == '-')) i++;
                while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            }
            String tok = s.substring(start, i);
            if (flt) return Double.parseDouble(tok);
            try { return Long.parseLong(tok); } catch (NumberFormatException ex) { return new BigDecimal(tok); }
        }
    }

    static String jsonString(String s, boolean ensureAscii) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            switch (cp) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (cp < 0x20) sb.append(String.format("\\u%04x", cp));
                    else if (ensureAscii && cp > 0x7f) {
                        if (cp <= 0xffff) sb.append(String.format("\\u%04x", cp));
                        else {
                            char[] pair = Character.toChars(cp);
                            sb.append(String.format("\\u%04x\\u%04x", (int) pair[0], (int) pair[1]));
                        }
                    } else sb.appendCodePoint(cp);
                }
            }
        }
        return sb.append('"').toString();
    }

    static String jsonDumps(Object v, boolean ensureAscii, int indent) {
        StringBuilder sb = new StringBuilder();
        writeJson(sb, v, ensureAscii, indent, 0);
        return sb.toString();
    }

    static void writeJson(StringBuilder sb, Object v, boolean ensureAscii, int indent, int level) {
        if (v == null) { sb.append("null"); return; }
        if (v instanceof String s) { sb.append(jsonString(s, ensureAscii)); return; }
        if (v instanceof Boolean b) { sb.append(b ? "true" : "false"); return; }
        if (v instanceof Double d) { sb.append(pyFloatRepr(d)); return; }
        if (v instanceof Float f) { sb.append(pyFloatRepr(f.doubleValue())); return; }
        if (v instanceof Number n) { sb.append(n.toString()); return; }
        if (v instanceof List<?> l) {
            if (l.isEmpty()) { sb.append("[]"); return; }
            sb.append('[');
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) sb.append(indent >= 0 ? "," : ", ");
                if (indent >= 0) {
                    sb.append('\n');
                    indentTo(sb, indent, level + 1);
                }
                writeJson(sb, l.get(i), ensureAscii, indent, level + 1);
            }
            if (indent >= 0) {
                sb.append('\n');
                indentTo(sb, indent, level);
            }
            sb.append(']');
            return;
        }
        if (v instanceof Map<?, ?> m) {
            if (m.isEmpty()) { sb.append("{}"); return; }
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!first) sb.append(indent >= 0 ? "," : ", ");
                first = false;
                if (indent >= 0) {
                    sb.append('\n');
                    indentTo(sb, indent, level + 1);
                }
                sb.append(jsonString(String.valueOf(e.getKey()), ensureAscii));
                sb.append(": ");
                writeJson(sb, e.getValue(), ensureAscii, indent, level + 1);
            }
            if (indent >= 0) {
                sb.append('\n');
                indentTo(sb, indent, level);
            }
            sb.append('}');
            return;
        }
        sb.append(jsonString(String.valueOf(v), ensureAscii));
    }

    static void indentTo(StringBuilder sb, int indent, int level) {
        for (int i = 0; i < indent * level; i++) sb.append(' ');
    }

    // -----------------------------------------------------------------------
    // Numbers / negation / entities
    // -----------------------------------------------------------------------

    static String normaliseNumber(String token) {
        String value;
        if (token.contains(",") && token.contains(".")) {
            value = token.lastIndexOf(',') < token.lastIndexOf('.')
                ? token.replace(",", "")
                : token.replace(".", "").replace(",", ".");
        } else if (token.contains(",")) {
            int idx = token.lastIndexOf(',');
            String head = token.substring(0, idx);
            String tail = token.substring(idx + 1);
            boolean thousands = tail.length() == 3 && !head.isEmpty() && !head.equals("0") && allDigits(head);
            value = thousands ? token.replace(",", "") : token.replace(",", ".");
        } else if (token.contains(".") && countChar(token, '.') == 1) {
            int idx = token.lastIndexOf('.');
            String head = token.substring(0, idx);
            String tail = token.substring(idx + 1);
            boolean thousands = tail.length() == 3 && !head.isEmpty() && !head.equals("0") && allDigits(head);
            value = thousands ? token.replace(".", "") : token;
        } else {
            value = countChar(token, '.') > 1 ? token.replace(".", "") : token;
        }
        double number;
        try {
            number = Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
        long iv = (long) number;
        return number == (double) iv ? Long.toString(iv) : pyFloatRepr(number);
    }

    static boolean allDigits(String s) {
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) if (!Character.isDigit(s.charAt(i))) return false;
        return true;
    }

    static int countChar(String s, char c) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == c) n++;
        return n;
    }

    record Range(int start, int stop) {}

    static List<String> numbers(String text) {
        String cleaned = text.replace('\u00a0', ' ').replace('\u202f', ' ');
        cleaned = Pattern.compile("(?<=\\d)\\s+(?=\\d{3}\\b)", PYFLAGS).matcher(cleaned).replaceAll("");
        Pattern elided = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*[–—-]\\s*(\\d+(?:[.,]\\d+)?)\\s*[KM]\\b", PYFLAGS);
        List<Range> ranges = new ArrayList<>();
        Matcher em = elided.matcher(cleaned);
        while (em.find()) ranges.add(new Range(em.start(1), em.end(2)));
        Map<Integer, String> values = new HashMap<>();
        Matcher nm = NUMBER_RE.matcher(cleaned);
        while (nm.find()) {
            if (inElidedRange(nm.start(), ranges)) continue;
            String value = normaliseNumber(nm.group(0));
            if (value != null) values.put(nm.start(), value);
        }
        Pattern suffix = Pattern.compile("(?<![\\w.])(\\d+(?:[.,]\\d+)?)\\s*([KM])\\b", PYFLAGS);
        Matcher sm = suffix.matcher(cleaned);
        while (sm.find()) {
            if (inElidedRange(sm.start(), ranges)) continue;
            String value = normaliseNumber(sm.group(1));
            if (value == null) continue;
            long factor = sm.group(2).equalsIgnoreCase("K") ? 1000L : 1_000_000L;
            try {
                double d = Double.parseDouble(value) * factor;
                values.put(sm.start(), Long.toString((long) d));
            } catch (NumberFormatException e) {
                // continue
            }
        }
        TreeSet<String> sorted = new TreeSet<>(values.values());
        return new ArrayList<>(sorted);
    }

    static boolean inElidedRange(int position, List<Range> ranges) {
        for (Range r : ranges) if (r.start <= position && position < r.stop) return true;
        return false;
    }

    static int negationCount(String text) {
        Matcher m = Pattern.compile("[A-Za-zÀ-ÿ']+", PYFLAGS).matcher(pyLower(text));
        int n = 0;
        while (m.find()) if (NEGATIONS.contains(m.group(0))) n++;
        return n;
    }

    static Set<String> entities(String text) {
        Set<String> out = new LinkedHashSet<>();
        Matcher m = CAP_TOKEN_RE.matcher(text);
        while (m.find()) if (!ENTITY_STOP.contains(m.group(0))) out.add(m.group(0));
        return out;
    }

    // -----------------------------------------------------------------------
    // Dose-gate helpers (inlined from dose_gate.py)
    // -----------------------------------------------------------------------

    static final Pattern DOSE_RE = Pattern.compile(
        "(?<!\\d)(?<![\\w.])(\\d{1,3}(?:[.,]\\d{3})*(?:[.,]\\d+)?|\\d+(?:[.,]\\d+)?)\\s*"
        + "(mg|mcg|µg|ug|ml|dl|cl|IU|UI|mmol|µmol|umol|ng|pg|kg|gr|g|l|L|meq|mEq|U)"
        + "(?![\\w])\\s*(?:/\\s*(kg|day|día|dia|h|hour|hora|semana|week))?", PYI);

    static final Map<String, String> UNIT_ALIASES = new HashMap<>();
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
        + "(?![a-zà-ÿ])", PYI);
    static final Pattern INTERVAL_EVERY_N_RE = Pattern.compile(
        "\\bde\\s+(\\d{1,2})\\s+em\\s+(\\d{1,2})\\s*(horas?|hours?|dias?|días?|days?|semanas?|weeks?)"
        + "(?![a-zà-ÿ])", PYI);
    static final Pattern QNOTATION_RE = Pattern.compile("\\bq\\.?\\s?(\\d+)\\s?h\\b|\\bq\\.?d\\.?\\b", PYI);

    record Freq(Integer perDay, Integer interval) {}

    static final List<Map.Entry<String, Freq>> FREQUENCY_TABLE = new ArrayList<>();
    static void freq(String phrase, Integer perDay, Integer interval) {
        FREQUENCY_TABLE.add(Map.entry(phrase, new Freq(perDay, interval)));
    }
    static {
        freq("once daily", 1, null); freq("once a day", 1, null); freq("one time a day", 1, null);
        freq("twice daily", 2, null); freq("twice a day", 2, null); freq("two times a day", 2, null);
        freq("three times daily", 3, null); freq("three times a day", 3, null);
        freq("four times daily", 4, null); freq("four times a day", 4, null);
        freq("as needed", null, null);
        freq("una vez al día", 1, null); freq("una vez al dia", 1, null); freq("una vez por día", 1, null);
        freq("dos veces al día", 2, null); freq("dos veces al dia", 2, null); freq("dos veces por día", 2, null);
        freq("tres veces al día", 3, null); freq("tres veces al dia", 3, null); freq("tres veces por día", 3, null);
        freq("cuatro veces al día", 4, null); freq("cuatro veces al dia", 4, null);
        freq("cada 24 horas", 1, 24); freq("cada 12 horas", 2, 12); freq("cada 8 horas", 3, 8);
        freq("cada 6 horas", 4, 6); freq("cada 4 horas", 6, 4);
        freq("según necesidad", null, null); freq("si es necesario", null, null);
        freq("uma vez ao dia", 1, null); freq("uma vez por dia", 1, null);
        freq("duas vezes ao dia", 2, null); freq("duas vezes por dia", 2, null);
        freq("três vezes ao dia", 3, null); freq("tres vezes ao dia", 3, null);
        freq("quatro vezes ao dia", 4, null);
        freq("a cada 12 horas", 2, 12); freq("a cada 8 horas", 3, 8);
        freq("a cada 6 horas", 4, 6); freq("a cada 4 horas", 6, 4);
        freq("conforme necessário", null, null); freq("se necessário", null, null);
        freq("qd", 1, null); freq("od", 1, null); freq("bid", 2, null); freq("bd", 2, null);
        freq("tid", 3, null); freq("tds", 3, null); freq("qid", 4, null); freq("qds", 4, null);
        freq("prn", null, null); freq("qhs", 1, null); freq("hs", 1, null);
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
            String value = normaliseNumber(m.group(1));
            if (value == null) continue;
            String unitLower = pyLower(m.group(2));
            String unit = UNIT_ALIASES.getOrDefault(unitLower, unitLower);
            String token = value + unit;
            String basis = m.group(3);
            if (basis != null) {
                String bl = pyLower(basis);
                token += "/" + basisMap.getOrDefault(bl, bl);
            }
            out.add(token);
        }
        return out;
    }

    static boolean isPyWord(int cp) {
        if (cp == '_') return true;
        if (Character.isLetter(cp)) return true;
        int type = Character.getType(cp);
        return type == Character.DECIMAL_DIGIT_NUMBER
            || type == Character.LETTER_NUMBER
            || type == Character.OTHER_NUMBER;
    }

    static boolean isPyDecimalDigit(int cp) {
        return Character.getType(cp) == Character.DECIMAL_DIGIT_NUMBER;
    }

    static boolean isPyLetterClass(int cp) {
        return isPyWord(cp) && !isPyDecimalDigit(cp) && cp != '_';
    }

    static boolean hasPhrase(String phrase, String text) {
        if (phrase.isEmpty()) return true;
        int from = 0;
        while (true) {
            int idx = text.indexOf(phrase, from);
            if (idx < 0) return false;
            boolean beforeOk = true, afterOk = true;
            if (idx > 0) {
                int cp = text.codePointBefore(idx);
                beforeOk = !isPyLetterClass(cp);
            }
            int endIdx = idx + phrase.length();
            if (endIdx < text.length()) {
                int cp = text.codePointAt(endIdx);
                afterOk = !isPyLetterClass(cp);
            }
            if (beforeOk && afterOk) return true;
            from = idx + 1;
        }
    }

    static String intervalHours(String unit, int count) {
        String u = pyLower(unit);
        if (u.startsWith("hour") || u.startsWith("hora") || u.startsWith("h")) return String.valueOf(count);
        if (u.startsWith("dia") || u.startsWith("día") || u.startsWith("day") || u.startsWith("d")) return String.valueOf(count * 24);
        if (u.startsWith("week") || u.startsWith("semana")) return String.valueOf(count * 24 * 7);
        return null;
    }

    static int parseIntervalHours(String unit, int count) {
        String u = pyLower(unit);
        if (u.startsWith("hour") || u.startsWith("hora") || u.startsWith("h")) return count;
        if (u.startsWith("dia") || u.startsWith("día") || u.startsWith("day") || u.startsWith("d")) return count * 24;
        if (u.startsWith("week") || u.startsWith("semana")) return count * 24 * 7;
        return -1;
    }

    static Set<Freq> frequencies(String text) {
        String lowered = " " + Pattern.compile("\\s+", PYFLAGS).matcher(pyLower(text)).replaceAll(" ") + " ";
        Set<Freq> found = new LinkedHashSet<>();
        for (Map.Entry<String, Freq> e : FREQUENCY_TABLE) {
            if (hasPhrase(e.getKey(), lowered)) found.add(e.getValue());
        }
        Matcher m = INTERVAL_EVERY_RE.matcher(lowered);
        while (m.find()) {
            int hours = parseIntervalHours(m.group(2), Integer.parseInt(m.group(1)));
            if (hours > 0) found.add(new Freq(null, hours));
        }
        Matcher m2 = INTERVAL_EVERY_N_RE.matcher(lowered);
        while (m2.find()) {
            int hours = parseIntervalHours(m2.group(3), Integer.parseInt(m2.group(2)));
            if (hours > 0) found.add(new Freq(null, hours));
        }
        Matcher m3 = QNOTATION_RE.matcher(lowered);
        if (m3.find()) {
            Matcher m4 = QNOTATION_RE.matcher(lowered);
            if (m4.find() && m4.group(1) != null) {
                int h = Integer.parseInt(m4.group(1));
                found.add(new Freq(null, h));
            }
        }
        return found;
    }

    static int intervalToPerDay(int intervalHours) {
        if (intervalHours == 0) return 0;
        double v = 24.0 / intervalHours;
        return Math.max(1, (int) pyRound(v, 0));
    }

    static Freq normalise(Freq canonical) {
        Integer perDay = canonical.perDay;
        Integer interval = canonical.interval;
        if (perDay == null && interval != null && interval != 0) {
            perDay = intervalToPerDay(interval);
        }
        return new Freq(perDay, null);
    }

    // -----------------------------------------------------------------------
    // Figure-of-speech (calque) triage
    // -----------------------------------------------------------------------

    static final Map<String, List<String>> FIGURE_INVENTORY = new LinkedHashMap<>();
    static void figures(String label, String... phrases) {
        FIGURE_INVENTORY.put(label, Arrays.asList(phrases));
    }
    static {
        figures("idiom",
            "not a free lunch", "free lunch", "no free lunch", "a free ride",
            "the bill comes due", "the bill came due", "pay the price",
            "the price you pay", "comes at a price", "at what cost",
            "at all costs", "cost an arm and a leg", "the whole nine yards",
            "the last straw", "a blessing in disguise", "the tip of the iceberg",
            "a slippery slope", "the elephant in the room", "the silver lining",
            "a double-edged sword", "a catch-22", "catch-22", "a chicken-and-egg",
            "the writing on the wall", "read the writing on the wall",
            "the blind leading the blind", "a bitter pill", "a mixed bag",
            "a smoking gun", "the crux of", "a game changer", "a ballpark figure",
            "sets the stage", "opens the door", "closes the door", "the bottom line",
            "against the clock", "a level playing field", "the fine print",
            "the devil is in the detail", "a grey area", "a red herring",
            "the thin end of the wedge", "a house of cards", "a gold standard",
            "worth its weight in gold", "in the same boat", "a wild goose chase",
            "a red flag", "red flag", "double-blind", "double blind");
        figures("proverb",
            "the proof of the pudding", "you reap what you sow",
            "put the cart before the horse", "the exception proves the rule",
            "correlation does not imply causation is not",
            "one swallow does not make a summer", "don't count your chickens",
            "you can't have your cake and eat it");
        figures("phrasal",
            "boils down to", "boil down to", "comes down to", "come down to",
            "kicks in", "kick in", "sits with", "sit with", "pushes through",
            "push through", "lands on", "land on", "turns out", "turn out",
            "pans out", "pan out", "plays out", "play out", "ends up", "end up",
            "adds up to", "add up to", "piles up", "pile up", "weighs in",
            "weigh in", "holds up", "hold up", "breaks down", "break down",
            "drills down", "drill down", "pins down", "pin down", "nails down",
            "nail down", "zeros in", "zero in", "comes up", "come up",
            "gives rise", "give rise", "amounts to", "amount to",
            "stems from", "stem from", "hinges on", "hinge on", "rests on",
            "rest on", "rides on", "ride on", "comes with", "come with",
            "goes with", "go with", "carries over", "carry over",
            "falls short", "fall short", "holds water", "hold water",
            "stands out", "stand out", "fits the bill", "fit the bill",
            "cuts both ways", "cut both ways", "cuts against",
            "runs the risk", "run the risk", "takes its toll", "take its toll",
            "comes to grips", "grapples with", "grapple with", "swallows up",
            "doles out", "hand out", "hands out", "does the work",
            "doing the work", "does the heavy lifting", "doing the heavy lifting",
            "does more work", "doing more work", "does the talking",
            "wearing the clothes", "wear the clothes", "wears the clothes");
        figures("metaphor",
            "the wall", "hits a wall", "hitting a wall", "hits the wall",
            "the glass ceiling", "the ceiling", "the floor", "the bottleneck",
            "the snowball", "snowball effect", "the domino effect", "the cascade",
            "the tipping point", "the breaking point", "the point of no return",
            "the leash", "on a leash", "off the leash", "the switch",
            "flips a switch", "flip a switch", "the brake", "the brakes",
            "the accelerator", "the gas pedal", "the fuel", "runs on",
            "the engine", "the machinery", "the plumbing", "under the hood",
            "the search space", "the rabbit hole", "down the rabbit hole",
            "the tightrope", "walking a tightrope", "the map", "the territory",
            "the ground truth", "the bridge", "the gap", "the chasm",
            "the wall of immunity", "the firewall", "the seatbelt", "the alarm",
            "the smoke alarm", "the canary in the coal mine", "the tripwire",
            "the reset button", "the dimmer switch", "the thermostat",
            "the well runs dry", "runs dry", "the reservoir", "the bucket",
            "the drain", "down the drain", "the leak", "the floodgates",
            "the spark", "sparks a", "the seed", "the root", "the soil",
            "the tapestry", "the thread", "the fabric");
        figures("sports_military",
            "moving the goalposts", "moves the goalposts", "the goalposts",
            "on the back foot", "on the front foot", "a level playing field",
            "in the same ballpark", "the ball is in", "the home stretch",
            "a curveball", "throws a curveball", "a slam dunk", "the ballpark",
            "the endgame", "the long game", "in the trenches", "on the front line",
            "the front line", "friendly fire", "the battle", "the war on",
            "the arms race", "the ammunition", "the arsenal", "the target",
            "the silver bullet", "the magic bullet", "the blunt instrument",
            "the sledgehammer", "the shotgun", "the sniper");
        figures("body_nature",
            "at arm's length", "at arms length", "in the dark", "in the loop",
            "out of the loop", "keeps the lights on", "in the spotlight",
            "under the radar", "under the microscope", "under the hood",
            "in the crosshairs", "on the same page", "off the table",
            "on the table", "out of the box", "outside the box",
            "a shot in the dark", "a gut feeling", "a gut reaction",
            "the gut", "the heart of", "the backbone", "the lifeblood",
            "the fabric of", "the wheels come off", "the wheels fall off",
            "gains traction", "gains ground", "loses ground", "in the weeds",
            "the low-hanging fruit", "a needle in a haystack", "a can of worms",
            "a canary in the coal mine", "the tip of the spear");
        figures("intensifier",
            "by no means", "by all means", "at all", "hardly", "scarcely",
            "barely", "for what it's worth", "for what it is worth",
            "in and of itself", "if anything", "at best", "at worst",
            "at the very least", "to say the least", "needless to say",
            "goes without saying", "little more than", "nothing short of",
            "far from", "as a rule", "at the end of the day",
            "when all is said and done", "by and large", "of course",
            "let alone", "not least", "in no small part", "par for the course",
            "the name of the game", "a matter of", "a question of");
    }

    static final Set<String> INTERNATIONAL_FIGURES = new LinkedHashSet<>(Arrays.asList(
        "double-blind", "red flag", "in vitro", "in vivo", "gold standard",
        "immune system", "the immune system", "trigger", "biomarker",
        "game changer", "catch-22", "the elephant in the room",
        "a smoking gun", "the tip of the iceberg"));

    record FigMatcher(String label, String phrase, Pattern pattern) {}
    static final List<FigMatcher> FIGURE_MATCHERS = new ArrayList<>();
    static {
        for (Map.Entry<String, List<String>> e : FIGURE_INVENTORY.entrySet()) {
            for (String phrase : e.getValue()) {
                Pattern p = Pattern.compile("(?<![A-Za-z])" + Pattern.quote(phrase) + "(?![A-Za-z])", PYI);
                FIGURE_MATCHERS.add(new FigMatcher(e.getKey(), phrase, p));
            }
        }
    }

    record FigMatch(int start, int end, String label, String phrase) {}
    record FigHit(String label, String phrase) {}

    static List<FigHit> figureCandidates(String en) {
        List<FigMatch> matched = new ArrayList<>();
        for (FigMatcher fm : FIGURE_MATCHERS) {
            Matcher m = fm.pattern.matcher(en);
            while (m.find()) matched.add(new FigMatch(m.start(), m.end(), fm.label, pyLower(fm.phrase)));
        }
        matched.sort((a, b) -> {
            int c = Integer.compare(a.start, b.start);
            if (c != 0) return c;
            return Integer.compare(b.end - b.start, a.end - a.start);
        });
        List<FigMatch> kept = new ArrayList<>();
        for (FigMatch m : matched) {
            boolean overlap = false;
            for (FigMatch k : kept) {
                if (m.start < k.end && m.end > k.start) { overlap = true; break; }
            }
            if (!overlap) kept.add(m);
        }
        List<FigMatch> sortedKept = new ArrayList<>(kept);
        sortedKept.sort(Comparator.comparingInt(k -> k.start));
        Set<String> seen = new HashSet<>();
        List<FigHit> hits = new ArrayList<>();
        for (FigMatch k : sortedKept) {
            if (seen.contains(k.phrase)) continue;
            seen.add(k.phrase);
            hits.add(new FigHit(k.label, k.phrase));
        }
        return hits;
    }

    static final Pattern PUNCT_RE = Pattern.compile("[^\\w\\s–—-]|[–—-]", PYFLAGS);
    static final Pattern WS_RE = Pattern.compile("\\s+", PYFLAGS);

    static List<String> surfaceTokens(String text) {
        String lowered = pyLower(text);
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < lowered.length(); ) {
            int cp = lowered.codePointAt(i);
            i += Character.charCount(cp);
            if (isPyWord(cp)) {
                cur.appendCodePoint(cp);
            } else if (cur.length() > 0) {
                out.add(cur.toString());
                cur.setLength(0);
            }
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }

    static double lexicalCloseness(String es, String pt) {
        List<String> a = surfaceTokens(es), b = surfaceTokens(pt);
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        Set<String> ta = new LinkedHashSet<>(a), tb = new LinkedHashSet<>(b);
        Set<String> inter = new LinkedHashSet<>(ta); inter.retainAll(tb);
        Set<String> union = new LinkedHashSet<>(ta); union.addAll(tb);
        double tokenJ = (double) inter.size() / union.size();
        Set<String> ga = grams(a), gb = grams(b);
        Set<String> ginter = new LinkedHashSet<>(ga); ginter.retainAll(gb);
        Set<String> gunion = new LinkedHashSet<>(ga); gunion.addAll(gb);
        double gramJ = gunion.isEmpty() ? 1.0 : (double) ginter.size() / gunion.size();
        return pyRound((tokenJ + gramJ) / 2, 3);
    }

    static Set<String> grams(List<String> tokens) {
        Set<String> out = new LinkedHashSet<>();
        for (String token : tokens) {
            int n = token.length();
            for (int i = 0; i < Math.max(0, n - 2); i++) {
                out.add(token.substring(i, Math.min(n, i + 3)));
            }
        }
        return out;
    }

    record FigScore(double score, Map<String, Object> signals) {}

    static FigScore figureScore(String en, String es, String pt) {
        List<FigHit> candidates = figureCandidates(en);
        Map<String, Object> signals = new LinkedHashMap<>();
        if (candidates.isEmpty()) return new FigScore(0.0, signals);

        TreeSet<String> labelSet = new TreeSet<>();
        List<String> phrases = new ArrayList<>();
        for (FigHit h : candidates) {
            labelSet.add(h.label);
            phrases.add(h.phrase);
        }
        List<String> labels = new ArrayList<>(labelSet);
        signals.put("figure_candidates", phrases);
        signals.put("figure_labels", labels);

        double score = 1.0 + 0.5 * (candidates.size() - 1);
        if (labels.contains("intensifier")) score = Math.max(1.0, score - 0.5);

        if (es != null && pt != null) {
            double closeness = lexicalCloseness(es, pt);
            signals.put("es_pt_closeness", closeness);
            if (closeness >= 0.62) score += 1.5;
            else if (closeness >= 0.50) score += 0.75;
        }

        boolean allIntl = true;
        for (String phrase : phrases) {
            boolean any = false;
            String lp = pyLower(phrase);
            for (String fig : INTERNATIONAL_FIGURES) {
                if (lp.contains(fig) || fig.contains(lp)) { any = true; break; }
            }
            if (!any) { allIntl = false; break; }
        }
        if (allIntl) score *= 0.3;

        return new FigScore(pyRound(score, 2), signals);
    }

    record DoseUnit(String spelled, String factor) {}

    static final List<DoseUnit> SPELLED_UNIT_VALUES = new ArrayList<>(Arrays.asList(
        new DoseUnit("g", "1"), new DoseUnit("gramos", "1"), new DoseUnit("gramas", "1"),
        new DoseUnit("mg", "0.001"), new DoseUnit("miligramos", "0.001"), new DoseUnit("miligramas", "0.001"),
        new DoseUnit("kg", "1000"), new DoseUnit("kilos", "1000"), new DoseUnit("quilos", "1000")));

    static String canonicalDose(String dose) {
        Matcher m = Pattern.compile("^(\\d+(?:\\.\\d+)?)(.*)$", PYFLAGS).matcher(dose);
        if (!m.find()) return dose;
        String value = m.group(1);
        String unit = pyLower(m.group(2));
        List<DoseUnit> sorted = new ArrayList<>(SPELLED_UNIT_VALUES);
        sorted.sort((a, b) -> Integer.compare(b.spelled.length(), a.spelled.length()));
        for (DoseUnit du : sorted) {
            if (!unit.startsWith(du.spelled)) continue;
            try {
                double grams = Double.parseDouble(value) * Double.parseDouble(du.factor);
                long gi = (long) grams;
                String gramsText = grams == (double) gi ? Long.toString(gi) : pyFloatRepr(grams);
                return gramsText + "g" + unit.substring(du.spelled.length());
            } catch (NumberFormatException e) {
                return dose;
            }
        }
        return dose;
    }

    static List<String> compare(String en, String corpus, String cross) {
        List<String> issues = new ArrayList<>();

        List<String> corpusNums = numbers(corpus), crossNums = numbers(cross);
        if (!corpusNums.equals(crossNums)) {
            List<String> onlyCorpus = new ArrayList<>();
            for (String n : corpusNums) if (!crossNums.contains(n)) onlyCorpus.add(n);
            List<String> onlyCross = new ArrayList<>();
            for (String n : crossNums) if (!corpusNums.contains(n)) onlyCross.add(n);
            if (!onlyCorpus.isEmpty() || !onlyCross.isEmpty()) {
                issues.add("numbers differ: corpus-only " + pyRepr(onlyCorpus)
                    + ", cross-only " + pyRepr(onlyCross));
            }
        }

        boolean corpusNeg = negationCount(corpus) > 0;
        boolean crossNeg = negationCount(cross) > 0;
        if (corpusNeg != crossNeg) {
            issues.add("negation presence differs: corpus=" + (corpusNeg ? "yes" : "no")
                + ", cross=" + (crossNeg ? "yes" : "no"));
        }

        TreeSet<String> corpusDoses = new TreeSet<>();
        for (String d : doseValues(corpus)) corpusDoses.add(canonicalDose(d));
        TreeSet<String> crossDoses = new TreeSet<>();
        for (String d : doseValues(cross)) crossDoses.add(canonicalDose(d));
        if (!corpusDoses.equals(crossDoses)) {
            TreeSet<String> onlyCorpus = new TreeSet<>(corpusDoses); onlyCorpus.removeAll(crossDoses);
            TreeSet<String> onlyCross = new TreeSet<>(crossDoses); onlyCross.removeAll(corpusDoses);
            issues.add("doses differ: corpus-only " + pyRepr(new ArrayList<>(onlyCorpus))
                + ", cross-only " + pyRepr(new ArrayList<>(onlyCross)));
        }

        TreeSet<Integer> corpusDay = new TreeSet<>();
        for (Freq f : frequencies(corpus)) {
            Freq nf = normalise(f);
            if (nf.perDay != null && nf.perDay != 0) corpusDay.add(nf.perDay);
        }
        TreeSet<Integer> crossDay = new TreeSet<>();
        for (Freq f : frequencies(cross)) {
            Freq nf = normalise(f);
            if (nf.perDay != null && nf.perDay != 0) crossDay.add(nf.perDay);
        }
        if (!corpusDay.equals(crossDay) && (!corpusDay.isEmpty() || !crossDay.isEmpty())) {
            List<Object> corpusList = new ArrayList<>(corpusDay);
            List<Object> crossList = new ArrayList<>(crossDay);
            issues.add("dosing frequency differs: corpus " + pyRepr(corpusList)
                + ", cross " + pyRepr(crossList));
        }

        Set<String> enEntities = entities(en);
        if (!enEntities.isEmpty()) {
            Set<String> corpusEnt = entities(corpus), crossEnt = entities(cross);
            Set<String> missingCorpus = new LinkedHashSet<>(enEntities); missingCorpus.removeAll(corpusEnt);
            Set<String> missingCross = new LinkedHashSet<>(enEntities); missingCross.removeAll(crossEnt);
            if (!missingCorpus.isEmpty() && missingCross.isEmpty() && corpusDoses.equals(crossDoses)) {
                TreeSet<String> sorted = new TreeSet<>(missingCorpus);
                List<String> first = new ArrayList<>(sorted);
                if (first.size() > 6) first = first.subList(0, 6);
                issues.add("entity missing from corpus but present in cross-check: " + pyRepr(first));
            }
        }
        return issues;
    }

    static String translate(String baseUrl, String model, String text, String lang, int timeout) {
        String code = lang.equals("es") ? "es-ES" : "pt-PT";
        List<Object> messages = new ArrayList<>();
        Map<String, Object> msg = new LinkedHashMap<>();
        msg.put("role", "user");
        msg.put("content", text);
        messages.add(msg);
        Map<String, Object> kwargs = new LinkedHashMap<>();
        kwargs.put("source_lang_code", "en-GB");
        kwargs.put("target_lang_code", code);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("messages", messages);
        payload.put("chat_template_kwargs", kwargs);
        payload.put("temperature", 0.1);
        payload.put("max_tokens", (long) Math.min(2048, Math.max(256, pySplitWords(text).size() * 4)));
        payload.put("stream", false);
        String data = jsonDumps(payload, true, -1);
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(timeout)).build();
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl.replaceAll("/+$", "") + "/v1/chat/completions"))
            .timeout(Duration.ofSeconds(timeout))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(data, StandardCharsets.UTF_8))
            .build();
        try {
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                throw new IOException("HTTP Error " + resp.statusCode() + ": " + resp.body());
            }
            Object parsed = jsonParse(resp.body());
            Map<?, ?> result = (Map<?, ?>) parsed;
            List<?> choices = (List<?>) result.get("choices");
            Map<?, ?> choice = (Map<?, ?>) choices.get(0);
            Map<?, ?> message = (Map<?, ?>) choice.get("message");
            Object content = message.get("content");
            return content == null || String.valueOf(content).isEmpty() ? "" : pyStrip(String.valueOf(content));
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    static int selftest() {
        Object[][] cases = {
            {"agree", "Take 500 mg twice daily for 14 days.",
                "Tome 500 mg dos veces al día durante 14 días.",
                "Tome 500 mg duas vezes ao dia durante 14 dias.", false},
            {"frequency-disagrees", "Take 500 mg twice daily for 14 days.",
                "Tome 500 mg cada dos horas durante 14 días.",
                "Tome 500 mg duas vezes ao dia durante 14 dias.", true},
            {"dose-disagrees", "Start at 4.5 mg once daily.",
                "Empiece con 4,5 mg una vez al día.",
                "Empiece con 45 mg una vez al día.", true},
            {"negation-disagrees", "This is not a treatment.",
                "Este es un tratamiento.",
                "Este não é um tratamento.", true},
            {"numbers-agree-locale", "About 30% of 1,200 patients.",
                "Alrededor del 30% de 1.200 pacientes.",
                "Cerca de 30% de 1.200 pacientes.", false}
        };
        int passed = 0;
        for (Object[] c : cases) {
            String name = (String) c[0], en = (String) c[1], corpus = (String) c[2], cross = (String) c[3];
            boolean expect = (Boolean) c[4];
            List<String> issues = compare(en, corpus, cross);
            boolean ok = !issues.isEmpty() == expect;
            if (ok) passed++;
            String extra = (!issues.isEmpty() && !ok) ? "  " + cpSlice(issues.get(0), 0, 70) : "";
            System.out.println(String.format(Locale.ROOT, "  control %-22s issues=%2d %s%s",
                name, issues.size(), ok ? "PASS" : "FAIL", extra));
        }

        Object[][] figureCases = {
            {"real-calque-detected",
                "Electrical muscle stimulation is not a free lunch.",
                "La estimulación muscular eléctrica no es un regalo gratis.",
                "A estimulação muscular elétrica não é um presente grátis.", true},
            {"phrasal-idiom-detected",
                "It all boils down to energy availability.",
                "Todo se reduce a la disponibilidad de energía.",
                "Tudo se resume à disponibilidade de energia.", true},
            {"metaphor-noun-detected",
                "When the dose is doing the work, the effect looks real.",
                "Cuando la dosis hace el trabajo, el efecto parece real.",
                "Quando a dose faz o trabalho, o efeito parece real.", true},
            {"plain-prose-silent",
                "The trial measured fatigue after exercise in 42 patients.",
                "El ensayo midió la fatiga tras el ejercicio en 42 pacientes.",
                "O ensaio mediu a fadiga após o exercício em 42 pacientes.", false},
            {"international-figure-downgraded",
                "The study was double-blind and used a red flag threshold.",
                "El estudio fue doble ciego y usó un umbral de bandera roja.",
                "O estudo foi duplo-cego e usou um limiar de bandeira vermelha.", true}
        };
        int figPassed = 0;
        for (Object[] c : figureCases) {
            String name = (String) c[0], en = (String) c[1], es = (String) c[2], pt = (String) c[3];
            boolean expectCandidate = (Boolean) c[4];
            FigScore fs = figureScore(en, es, pt);
            boolean hasCandidate = fs.signals.containsKey("figure_candidates");
            boolean ok = hasCandidate == expectCandidate;
            if (name.equals("international-figure-downgraded")) ok = ok && fs.score <= 0.7;
            if (ok) figPassed++;
            System.out.println(String.format(Locale.ROOT, "  control %-30s score %5s cand=%s %s",
                name, fixed2(fs.score), hasCandidate ? "yes" : "no ", ok ? "PASS" : "FAIL"));
        }
        int total = cases.length + figureCases.length;
        passed += figPassed;
        System.out.println(passed == total ? "all controls pass" : passed + "/" + total + " pass");
        return passed == total ? 0 : 1;
    }

    record BlockKey(String post, long block) {}

    static int runFigures(Args args) {
        Path path = Paths.get(args.align);
        if (!Files.exists(path)) {
            System.err.println("ERROR: " + path + " not found; run paragraph_align.py first");
            return 2;
        }
        Object data;
        try {
            data = jsonParse(Files.readString(path, StandardCharsets.UTF_8));
        } catch (Exception exc) {
            System.err.println("ERROR: " + path + " is not valid JSON: " + exc.getMessage());
            return 2;
        }
        Object recordsObj = data instanceof Map<?, ?> m ? m.get("records") : data;
        if (!(recordsObj instanceof List<?>) || ((List<?>) recordsObj).isEmpty()) {
            System.err.println("ERROR: " + path + " contains no paragraph records");
            return 2;
        }
        List<?> records = (List<?>) recordsObj;
        Map<BlockKey, Map<String, String>> byBlock = new LinkedHashMap<>();
        Map<BlockKey, String> enByBlock = new LinkedHashMap<>();
        Map<BlockKey, Object> enWords = new LinkedHashMap<>();
        for (Object ro : records) {
            Map<?, ?> record = (Map<?, ?>) ro;
            String post = (String) record.get("post");
            long block = ((Number) record.get("block")).longValue();
            BlockKey key = new BlockKey(post, block);
            byBlock.computeIfAbsent(key, k -> new LinkedHashMap<>())
                .put((String) record.get("lang"), (String) record.get("target"));
            String en = (String) record.get("en");
            enByBlock.put(key, en);
            Object ew = record.containsKey("en_words") ? record.get("en_words") : (long) pySplitWords(en).size();
            enWords.put(key, ew);
        }
        List<Map<String, Object>> scored = new ArrayList<>();
        int candidates = 0;
        for (Map.Entry<BlockKey, Map<String, String>> e : byBlock.entrySet()) {
            BlockKey key = e.getKey();
            String en = enByBlock.get(key);
            Map<String, String> langs = e.getValue();
            FigScore fs = figureScore(en, langs.get("es"), langs.get("pt"));
            if (fs.signals.isEmpty()) continue;
            candidates++;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("post", key.post);
            item.put("block", key.block);
            item.put("score", fs.score);
            item.put("en_words", enWords.get(key));
            item.put("en", en);
            item.put("es", langs.getOrDefault("es", ""));
            item.put("pt", langs.getOrDefault("pt", ""));
            item.putAll(fs.signals);
            scored.add(item);
        }
        scored.sort((a, b) -> {
            double sa = ((Number) a.get("score")).doubleValue();
            double sb = ((Number) b.get("score")).doubleValue();
            int c = Double.compare(sb, sa);
            if (c != 0) return c;
            c = ((String) a.get("post")).compareTo((String) b.get("post"));
            if (c != 0) return c;
            return Long.compare(((Number) a.get("block")).longValue(), ((Number) b.get("block")).longValue());
        });
        List<Map<String, Object>> flagged = new ArrayList<>();
        for (Map<String, Object> item : scored) {
            if (((Number) item.get("score")).doubleValue() >= args.threshold) flagged.add(item);
        }
        Path outPath = Paths.get(args.figuresJson);
        try {
            if (outPath.getParent() != null) Files.createDirectories(outPath.getParent());
            Map<String, Object> outObj = new LinkedHashMap<>();
            outObj.put("blocks", (long) byBlock.size());
            outObj.put("with_candidate", (long) candidates);
            outObj.put("flagged", (long) flagged.size());
            outObj.put("threshold", args.threshold);
            outObj.put("records", scored);
            Files.writeString(outPath, jsonDumps(outObj, false, 1), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Map<String, Integer> labelCounts = new LinkedHashMap<>();
        for (Map<String, Object> item : scored) {
            Object labelsObj = item.get("figure_labels");
            if (labelsObj instanceof List<?> labels) {
                for (Object l : labels) {
                    String label = String.valueOf(l);
                    labelCounts.merge(label, 1, Integer::sum);
                }
            }
        }
        List<Map.Entry<String, Integer>> mc = new ArrayList<>(labelCounts.entrySet());
        mc.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        List<String> classParts = new ArrayList<>();
        for (Map.Entry<String, Integer> e : mc) classParts.add(e.getKey() + " " + e.getValue());
        System.out.println(byBlock.size() + " paragraph(s), " + candidates + " with a figure candidate, "
            + flagged.size() + " at or above " + pyFloatRepr(args.threshold) + " -> " + outPath);
        System.out.println("candidates by class: " + String.join(", ", classParts));
        System.out.println("top " + args.top + " blocks by calque score:");
        int top = Math.min(args.top, scored.size());
        for (int i = 0; i < top; i++) {
            Map<String, Object> item = scored.get(i);
            List<?> cands = (List<?>) item.get("figure_candidates");
            List<String> first = new ArrayList<>();
            for (int j = 0; j < Math.min(3, cands.size()); j++) first.add(String.valueOf(cands.get(j)));
            String post = (String) item.get("post");
            System.out.println("  " + String.format(Locale.ROOT, "%5s", fixed2(((Number) item.get("score")).doubleValue()))
                + " " + cpSlice(post, 0, 40) + "#" + item.get("block")
                + " [" + String.join(", ", first) + "]");
        }
        if (args.strict && !flagged.isEmpty()) return 1;
        return 0;
    }

    // -----------------------------------------------------------------------
    // CLI
    // -----------------------------------------------------------------------

    static class Args {
        String pairs = "tmp/judge/crossval.json";
        String out = "tmp/judge/crossval.jsonl";
        String baseUrl = "http://127.0.0.1:8902";
        String model = "translategemma";
        Integer limit = null;
        boolean strict = false;
        boolean selftest = false;
        boolean figures = false;
        String align = "tmp/align.json";
        String figuresJson = "tmp/figures.json";
        int top = 25;
        double threshold = 1.0;
    }

    static void usageHelp() {
        System.out.println("usage: cross_check.java [-h] [--pairs PAIRS] [--out OUT] [--base-url BASE_URL]");
        System.out.println("                        [--model MODEL] [--limit LIMIT] [--strict] [--selftest]");
        System.out.println("                        [--figures] [--align ALIGN] [--figures-json FIGURES_JSON]");
        System.out.println("                        [--top TOP] [--threshold THRESHOLD]");
        System.out.println();
        System.out.println(DOC);
        System.out.println();
        System.out.println("options:");
        System.out.println("  -h, --help            show this help message and exit");
        System.out.println("  --pairs PAIRS         (default: tmp/judge/crossval.json)");
        System.out.println("  --out OUT             (default: tmp/judge/crossval.jsonl)");
        System.out.println("  --base-url BASE_URL   (default: http://127.0.0.1:8902)");
        System.out.println("  --model MODEL         (default: translategemma)");
        System.out.println("  --limit LIMIT");
        System.out.println("  --strict              exit 1 when any disagreement/candidate exists");
        System.out.println("  --selftest            run built-in comparator and figure controls");
        System.out.println("  --figures             calque triage mode (no server needed)");
        System.out.println("  --align ALIGN         paragraph-align output (default: tmp/align.json)");
        System.out.println("  --figures-json FIGURES_JSON");
        System.out.println("                        JSON worklist output (default: tmp/figures.json)");
        System.out.println("  --top TOP             (default: 25)");
        System.out.println("  --threshold THRESHOLD (default: 1.0)");
    }

    static String nextVal(String[] argv, int i, String flag) {
        if (i >= argv.length) {
            System.err.println("cross_check.java: error: argument " + flag + ": expected one argument");
            System.exit(2);
        }
        return argv[i];
    }

    static Integer intArg(String flag, String v) {
        try { return Integer.parseInt(v); } catch (NumberFormatException e) {
            System.err.println("cross_check.java: error: argument " + flag + ": invalid int value: '" + v + "'");
            System.exit(2);
            return null;
        }
    }

    static double doubleArg(String flag, String v) {
        try { return Double.parseDouble(v); } catch (NumberFormatException e) {
            System.err.println("cross_check.java: error: argument " + flag + ": invalid float value: '" + v + "'");
            System.exit(2);
            return 0;
        }
    }

    static Args parseArgs(String[] argv) {
        Args a = new Args();
        for (int i = 0; i < argv.length; i++) {
            String arg = argv[i];
            if (arg.equals("-h") || arg.equals("--help")) { usageHelp(); System.exit(0); }
            String flag = arg, val = null;
            int eq = arg.indexOf('=');
            if (arg.startsWith("--") && eq > 0) { flag = arg.substring(0, eq); val = arg.substring(eq + 1); }
            switch (flag) {
                case "--pairs" -> a.pairs = val != null ? val : nextVal(argv, ++i, flag);
                case "--out" -> a.out = val != null ? val : nextVal(argv, ++i, flag);
                case "--base-url" -> a.baseUrl = val != null ? val : nextVal(argv, ++i, flag);
                case "--model" -> a.model = val != null ? val : nextVal(argv, ++i, flag);
                case "--limit" -> a.limit = intArg(flag, val != null ? val : nextVal(argv, ++i, flag));
                case "--strict" -> a.strict = true;
                case "--selftest" -> a.selftest = true;
                case "--figures" -> a.figures = true;
                case "--align" -> a.align = val != null ? val : nextVal(argv, ++i, flag);
                case "--figures-json" -> a.figuresJson = val != null ? val : nextVal(argv, ++i, flag);
                case "--top" -> a.top = intArg(flag, val != null ? val : nextVal(argv, ++i, flag));
                case "--threshold" -> a.threshold = doubleArg(flag, val != null ? val : nextVal(argv, ++i, flag));
                default -> {
                    System.err.println("usage: cross_check.java [options]");
                    System.err.println("cross_check.java: error: unrecognized arguments: " + arg);
                    System.exit(2);
                }
            }
        }
        return a;
    }

    public static void main(String[] argv) {
        System.exit(run(argv));
    }

    static Object recordsFrom(Object pairs) {
        if (pairs instanceof Map<?, ?> m) {
            Object rec = m.get("records");
            if (rec == null) return new ArrayList<>();
            if (rec instanceof List<?> l && l.isEmpty()) return new ArrayList<>();
            if (rec instanceof String s && s.isEmpty()) return new ArrayList<>();
            return rec;
        }
        return pairs;
    }

    @SuppressWarnings("unchecked")
    static int run(String[] argv) {
        Args args = parseArgs(argv);
        if (args.selftest) return selftest();
        if (args.figures) return runFigures(args);

        Path path = Paths.get(args.pairs);
        if (!Files.exists(path)) {
            System.err.println("ERROR: " + path + " not found");
            return 2;
        }
        Object pairsObj;
        try {
            pairsObj = jsonParse(Files.readString(path, StandardCharsets.UTF_8));
        } catch (Exception exc) {
            System.err.println("ERROR: " + path + " is not valid JSON: " + exc.getMessage());
            return 2;
        }
        Object pairsRaw = recordsFrom(pairsObj);
        if (!(pairsRaw instanceof List<?>) || ((List<?>) pairsRaw).isEmpty()) {
            System.err.println("ERROR: " + path + " contains no paragraph records");
            return 2;
        }
        List<Object> pairs = new ArrayList<>((List<?>) pairsRaw);
        List<String> required = List.of("id", "post", "lang", "block", "en", "target");
        for (int index = 0; index < pairs.size(); index++) {
            Object po = pairs.get(index);
            if (!(po instanceof Map<?, ?> pair)) {
                System.err.println("ERROR: " + path + ": record " + index + " is not an object");
                return 2;
            }
            List<String> missing = new ArrayList<>();
            for (String key : required) if (!pair.containsKey(key)) missing.add(key);
            if (!missing.isEmpty()) {
                System.err.println("ERROR: " + path + ": record " + index + " is missing " + pyRepr(missing));
                return 2;
            }
        }
        if (args.limit != null && args.limit != 0) {
            pairs = new ArrayList<>(pairs.subList(0, Math.min(args.limit, pairs.size())));
        }

        Path outPath = Paths.get(args.out);
        try {
            if (outPath.getParent() != null) Files.createDirectories(outPath.getParent());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Set<Object> done = new HashSet<>();
        if (Files.exists(outPath)) {
            try {
                for (String line : splitLines(Files.readString(outPath, StandardCharsets.UTF_8))) {
                    try {
                        Map<?, ?> row = (Map<?, ?>) jsonParse(line);
                        done.add(row.get("id"));
                    } catch (Exception ignored) {
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        List<Map<String, Object>> remaining = new ArrayList<>();
        for (Object po : pairs) {
            Map<String, Object> pair = (Map<String, Object>) po;
            if (!done.contains(pair.get("id"))) remaining.add(pair);
        }

        int checked = 0, disagree = 0, errors = 0;
        try (BufferedWriter sink = Files.newBufferedWriter(outPath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE)) {
            for (int index = 1; index <= remaining.size(); index++) {
                Map<String, Object> pair = remaining.get(index - 1);
                String cross;
                try {
                    cross = translate(args.baseUrl, args.model, (String) pair.get("en"),
                        (String) pair.get("lang"), 180);
                } catch (Exception exc) {
                    errors++;
                    System.err.println("  ERROR " + pair.get("id") + ": " + exc.getMessage());
                    continue;
                }
                List<String> issues = compare((String) pair.get("en"), (String) pair.get("target"), cross);
                checked++;
                if (!issues.isEmpty()) disagree++;
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", pair.get("id"));
                row.put("post", pair.get("post"));
                row.put("lang", pair.get("lang"));
                row.put("block", pair.get("block"));
                row.put("agree", issues.isEmpty());
                row.put("issues", issues);
                row.put("corpus", pair.get("target"));
                row.put("cross", cross);
                row.put("en", pair.get("en"));
                sink.write(jsonDumps(row, false, -1));
                sink.write("\n");
                sink.flush();
                if (index % 25 == 0) {
                    System.out.println("  " + index + "/" + remaining.size() + " checked, " + disagree + " disagree");
                    System.out.flush();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println(checked + "/" + remaining.size() + " checked, " + disagree + " disagree, "
            + errors + " errors -> " + outPath);
        if (errors > 0) {
            System.err.println("WARNING: " + errors + " paragraph(s) could not be cross-checked");
        }
        if (args.strict && (disagree > 0 || errors > 0)) return 1;
        return 0;
    }
}
