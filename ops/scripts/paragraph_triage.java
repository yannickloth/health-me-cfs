// paragraph_triage.java — paragraph-level fidelity triage for the ES/PT blog translations.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/paragraph_triage.py (port; same CLI flags, outputs, exit codes, regexes, semantics).
//   Verify:   java --source 25 ops/scripts/paragraph_triage.java --selftest
//   Expected: built-in positive/negative control results and "all controls pass" (exit 0).
//   Warn/strict: read-only, warnings only; --strict exits 1 when any pair in the selected mode scores at/above threshold.

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class paragraph_triage {
    static final Pattern SENT_SPLIT = Pattern.compile("(?<=[.!?])\\s+", Pattern.UNICODE_CHARACTER_CLASS);
    static final Pattern WORD_RE = Pattern.compile("[A-Za-zÀ-ÖØ-öø-ÿ]+");
    static final Pattern CITE_RE = Pattern.compile("\\[[^\\]]*@[^\\]]+\\]");
    static final Pattern NUM_RE = Pattern.compile("\\d+(?:[.,]\\d+)*");
    static final Pattern STAT_DF_RE = Pattern.compile(
        "\\b[FfTtZz]\\(\\s*\\d+(?:\\s*[,;]\\s*\\d+)+\\s*\\)|\\b[FfTt]\\d+(?:\\s*[,;]\\s*\\d+)+",
        Pattern.UNICODE_CHARACTER_CLASS);

    static final Set<String> STOP = new HashSet<>(pySplitWs("""
        the of and in to is are was were be been being with that this it for as on at by an
        a you your your not but from they them their there then than when where which who what how
        all any some more most less least just also very so such no nor too can will would may
        might must shall should have has had do does did about into over under between during
        la el los las le les de del en con para por que se su sus lo al un una unos unas el
        os as um uma dos das em no na do da que quem como mais menos muito pouco já não ser
        está estão sua seu seus suas de e o a os as dos das num em numa"""));

    static final String[] SUFFIXES = {
        "ismos", "ismo", "isms", "ization", "isation", "ción", "ção", "tion",
        "dades", "dad", "ties", "ty", "ments", "ment", "mico",
        "ical", "icales", "ais", "ales", "ous", "osas", "osos",
    };

    static final Set<String> HARD_SIGNALS = new HashSet<>(List.of(
        "numbers_dropped", "numbers_invented", "citations_dropped", "citations_invented",
        "verbatim_copy", "english_residue", "sentence_shrink", "length_shrink",
        "sentence_growth", "length_growth"));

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
    static List<String> pySplitWs(String s) {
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
    static boolean pyTruthy(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean b) return b;
        if (o instanceof String s) return !s.isEmpty();
        if (o instanceof Number n) return n.doubleValue() != 0.0;
        if (o instanceof List<?> l) return !l.isEmpty();
        if (o instanceof Map<?, ?> m) return !m.isEmpty();
        return true;
    }
    static double pyRound(double v, int scale) {
        return new BigDecimal(v).setScale(scale, RoundingMode.HALF_EVEN).doubleValue();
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
    static String formatFixed(double v, int width, int decimals) {
        String s = new BigDecimal(v).setScale(decimals, RoundingMode.HALF_EVEN).toPlainString();
        if (s.length() < width) s = " ".repeat(width - s.length()) + s;
        return s;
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
                if (j >= n) {
                    res.append("\\[");
                } else {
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

    // ---------------- fidelity_audit shared rules ----------------
    static final List<String> EN_ONLY_WORDS_ES = pySplitWs("""
        the and with from that these those their there they been being had
        not your all will would should could may might must about after before
        between during under over into upon than when where which while what how why
        who whose such only also very just like other every both own many much more
        most less least been being out off yet still well our its his
        part life set system information run high low new old day
        time year week month night sleep brain body pain doctor patient drug dose
        effect blood heart cell energy fatigue exercise treatment study research
        symptom diagnosis disease condition therapy when these those people make
        takes gets give know need seen used shown found based given taken""");
    static final List<String> EN_ONLY_WORDS_PT = pySplitWs("""
        the and with from that these those their there they been being had
        not your all will would should could may might must about after before
        between during under over into upon than when where which while what how why
        who whose such only very just other every both own many much most less least
        out off yet still well his were set system information test run
        high low new old day time year week month night sleep brain body pain
        doctor patient drug effect blood heart cell energy fatigue exercise
        treatment study research symptom diagnosis disease condition therapy people
        make takes gets give know need seen used shown found based given taken""");

    static final Map<String, Map<String, String>> NUM_WORDS = new LinkedHashMap<>();
    static {
        Map<String, String> en = new LinkedHashMap<>();
        String[] enW = {"one","two","three","four","five","six","seven","eight","nine","ten","eleven","twelve"};
        for (int i = 0; i < enW.length; i++) en.put(enW[i], String.valueOf(i + 1));
        NUM_WORDS.put("en", en);
        Map<String, String> es = new LinkedHashMap<>();
        String[][] esW = {{"un","1"},{"una","1"},{"uno","1"},{"dos","2"},{"tres","3"},
            {"cuatro","4"},{"cinco","5"},{"seis","6"},{"siete","7"},{"ocho","8"},
            {"nueve","9"},{"diez","10"},{"once","11"},{"doce","12"}};
        for (String[] w : esW) es.put(w[0], w[1]);
        NUM_WORDS.put("es", es);
        Map<String, String> pt = new LinkedHashMap<>();
        String[][] ptW = {{"um","1"},{"uma","1"},{"dois","2"},{"duas","2"},{"três","3"},
            {"quatro","4"},{"cinco","5"},{"seis","6"},{"sete","7"},{"oito","8"},
            {"nove","9"},{"dez","10"},{"onze","11"},{"doze","12"}};
        for (String[] w : ptW) pt.put(w[0], w[1]);
        NUM_WORDS.put("pt", pt);
    }

    static final Map<String, LinkedHashMap<String, String>> ORDINALS = new LinkedHashMap<>();
    static {
        LinkedHashMap<String, String> es = new LinkedHashMap<>();
        String[][] esO = {{"primer","1"},{"primera","1"},{"primero","1"},{"primeros","1"},{"primeras","1"},
            {"segund","2"},{"tercer","3"},{"terceros","3"},{"cuart","4"},{"quint","5"},
            {"sext","6"},{"séptim","7"},{"octav","8"},{"noven","9"},{"décim","10"},
            {"undécim","11"},{"duodécim","12"}};
        for (String[] p : esO) es.put(p[0], p[1]);
        ORDINALS.put("es", es);
        LinkedHashMap<String, String> pt = new LinkedHashMap<>();
        String[][] ptO = {{"primeir","1"},{"primeiros","1"},{"primeiras","1"},{"segund","2"},{"terceir","3"},
            {"quart","4"},{"quint","5"},{"sext","6"},{"sétim","7"},{"oitav","8"},{"non","9"},
            {"décim","10"},{"undécim","11"},{"duodécim","12"}};
        for (String[] p : ptO) pt.put(p[0], p[1]);
        ORDINALS.put("pt", pt);
        LinkedHashMap<String, String> en = new LinkedHashMap<>();
        String[][] enO = {{"first","1"},{"second","2"},{"third","3"},{"fourth","4"},{"fifth","5"},
            {"sixth","6"},{"seventh","7"},{"eighth","8"},{"ninth","9"},{"tenth","10"},
            {"eleventh","11"},{"twelfth","12"}};
        for (String[] p : enO) en.put(p[0], p[1]);
        ORDINALS.put("en", en);
    }

    static final class PyCounter extends LinkedHashMap<String, Integer> {
        int count(String k) { return getOrDefault(k, 0); }
        void increment(String k, int by) { put(k, count(k) + by); }
        PyCounter copy() { PyCounter c = new PyCounter(); c.putAll(this); return c; }
        PyCounter subtract(PyCounter other) {
            PyCounter r = new PyCounter();
            for (Map.Entry<String, Integer> e : entrySet()) {
                int c = e.getValue() - other.count(e.getKey());
                if (c > 0) r.put(e.getKey(), c);
            }
            return r;
        }
        PyCounter addCounter(PyCounter other) {
            PyCounter r = new PyCounter();
            for (Map.Entry<String, Integer> e : entrySet()) {
                if (e.getValue() > 0) r.put(e.getKey(), e.getValue());
            }
            for (Map.Entry<String, Integer> e : other.entrySet()) {
                if (e.getValue() > 0) {
                    int c = r.count(e.getKey()) + e.getValue();
                    if (c > 0) r.put(e.getKey(), c); else r.remove(e.getKey());
                }
            }
            return r;
        }
        List<String> sortedKeys() {
            List<String> ks = new ArrayList<>(keySet());
            Collections.sort(ks);
            return ks;
        }
    }

    static PyCounter reconcile(PyCounter missing, PyCounter allowance) {
        PyCounter out = missing.copy();
        for (Map.Entry<String, Integer> e : new ArrayList<>(out.entrySet())) {
            String value = e.getKey();
            int need = e.getValue();
            int usable = allowance.count(value);
            if (usable > 0) {
                int v = Math.max(0, need - usable);
                if (v == 0) out.remove(value);
                else out.put(value, v);
            }
        }
        return out;
    }

    static String stripAccents(String text) {
        String norm = Normalizer.normalize(text, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < norm.length()) {
            int cp = norm.codePointAt(i);
            if (Character.getType(cp) != Character.NON_SPACING_MARK) sb.appendCodePoint(cp);
            i += Character.charCount(cp);
        }
        return sb.toString();
    }

    static String fold(String word) {
        String stem = stripAccents(word.toLowerCase(Locale.ROOT));
        for (String suffix : SUFFIXES) {
            if (stem.endsWith(suffix) && stem.length() - suffix.length() >= 4) {
                return stem.substring(0, stem.length() - suffix.length());
            }
        }
        return stem;
    }

    static Set<String> contentTokens(String text) {
        Set<String> tokens = new HashSet<>();
        Matcher m = WORD_RE.matcher(text);
        while (m.find()) tokens.add(fold(m.group()));
        Set<String> out = new HashSet<>();
        for (String t : tokens) if (t.length() >= 4 && !STOP.contains(t)) out.add(t);
        return out;
    }

    static final Pattern FENCE_RE = Pattern.compile("```.*?```", Pattern.DOTALL);
    static final Pattern DMATH_RE = Pattern.compile("\\$\\$.*?\\$\\$", Pattern.DOTALL);
    static final Pattern IMATH_RE = Pattern.compile("\\$[^$\\n]+\\$");
    static final Pattern LINK_RE = Pattern.compile("!?\\[(?:[^\\[\\]]|\\[[^\\]]*\\])*\\]\\([^)]*\\)");
    static final Pattern URL_RE = Pattern.compile("https?://\\S+", Pattern.UNICODE_CHARACTER_CLASS);
    static final Pattern ICODE_RE = Pattern.compile("`[^`\\n]+`");
    static final Pattern QUOTE_RE = Pattern.compile("^\\s*>.*$", Pattern.MULTILINE | Pattern.UNICODE_CHARACTER_CLASS);

    static String stripProse(String text) {
        text = FENCE_RE.matcher(text).replaceAll(" ");
        text = DMATH_RE.matcher(text).replaceAll(" ");
        text = IMATH_RE.matcher(text).replaceAll(" ");
        text = LINK_RE.matcher(text).replaceAll(" ");
        text = CITE_RE.matcher(text).replaceAll(" ");
        text = URL_RE.matcher(text).replaceAll(" ");
        text = ICODE_RE.matcher(text).replaceAll(" ");
        text = QUOTE_RE.matcher(text).replaceAll(" ");
        return text;
    }

    static PyCounter ordinalAllowance(String text, String lang) {
        PyCounter out = new PyCounter();
        String lowered = stripAccents(text.toLowerCase(Locale.ROOT));
        Map<String, String> ords = ORDINALS.get(lang);
        if (ords == null) return out;
        for (Map.Entry<String, String> e : ords.entrySet()) {
            String stem = e.getKey();
            Pattern p = Pattern.compile("(?<![a-z])" + Pattern.quote(stem) + "[a-z]*");
            Matcher m = p.matcher(lowered);
            int count = 0;
            while (m.find()) count++;
            if (count > 0) out.increment(e.getValue(), count);
        }
        return out;
    }

    static String numericKey(String token, String lang) {
        if (lang.equals("en")) {
            if (token.contains(",") && token.contains(".")) return token.replace(",", "");
            if (token.contains(",")) {
                String[] groups = token.split(",", -1);
                boolean all3 = true;
                for (int i = 1; i < groups.length; i++) if (groups[i].length() != 3) { all3 = false; break; }
                if (groups[0].length() <= 3 && all3) {
                    return String.join("", groups);
                }
                return token.replace(",", ".");
            }
            return token;
        }
        if (token.contains(".") && token.contains(",")) return token.replace(".", "").replace(",", ".");
        if (token.contains(".")) {
            String[] parts = token.split("\\.", -1);
            boolean all3 = true;
            for (int i = 1; i < parts.length; i++) if (parts[i].length() != 3) { all3 = false; break; }
            if (parts[0].length() <= 3 && !parts[0].equals("0") && all3) {
                return String.join("", parts);
            }
            return token;
        }
        if (token.contains(",")) return token.replace(",", ".");
        return token;
    }

    static PyCounter numbers(String text, String lang) {
        String cleaned = STAT_DF_RE.matcher(CITE_RE.matcher(text).replaceAll(" ")).replaceAll(" ");
        PyCounter out = new PyCounter();
        Matcher m = NUM_RE.matcher(cleaned);
        while (m.find()) out.increment(numericKey(m.group(), lang), 1);
        return out;
    }

    static PyCounter spelled(String text, String lang) {
        PyCounter out = new PyCounter();
        String lowered = text.toLowerCase(Locale.ROOT);
        Map<String, String> words = NUM_WORDS.get(lang);
        for (Map.Entry<String, String> e : words.entrySet()) {
            String word = e.getKey();
            Pattern p = Pattern.compile("(?<![A-Za-zÀ-ÿ])" + Pattern.quote(word) + "(?![A-Za-zÀ-ÿ])");
            Matcher m = p.matcher(lowered);
            int count = 0;
            while (m.find()) count++;
            if (count > 0) out.increment(e.getValue(), count);
        }
        return out;
    }

    static PyCounter citationKeys(String text) {
        PyCounter keys = new PyCounter();
        Matcher m = CITE_RE.matcher(text);
        while (m.find()) {
            String chunk = m.group();
            String inner = chunk.substring(1, chunk.length() - 1);
            for (String part : inner.split(";", -1)) {
                part = pyStrip(part);
                if (part.startsWith("@")) keys.increment(part.substring(1), 1);
            }
        }
        return keys;
    }

    static final String[] ABBREVIATIONS = {
        "ch", "vs", "et al", "eg", "ie", "etc", "fig", "no", "st", "dr", "prof",
        "approx", "e.g", "i.e", "cf", "p", "sec", "mg", "kg", "hr", "day",
    };

    static int sentences(String text) {
        String prose = stripProse(text);
        int flags = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS;
        for (String abbr : ABBREVIATIONS) {
            Pattern p = Pattern.compile("\\b" + Pattern.quote(abbr) + "\\.", flags);
            prose = p.matcher(prose).replaceAll(Matcher.quoteReplacement(abbr + "\u0000"));
        }
        String stripped = pyStrip(prose);
        String[] parts = SENT_SPLIT.split(stripped);
        int count = 0;
        for (String s : parts) if (!pyStrip(s).isEmpty()) count++;
        return count;
    }

    static Set<String> ngrams(String word, int size) {
        Set<String> out = new HashSet<>();
        int range = Math.max(0, word.length() - size + 1);
        for (int i = 0; i < range; i++) out.add(word.substring(i, i + size));
        return out;
    }
    static Set<String> ngrams(String word) { return ngrams(word, 4); }

    static double cognateOverlap(String en, String target) {
        Set<String> enTokens = contentTokens(en);
        Set<String> targetTokens = contentTokens(target);
        if (enTokens.isEmpty()) return 1.0;
        Set<String> targetGrams = new HashSet<>();
        for (String token : targetTokens) {
            targetGrams.addAll(ngrams(token));
            targetGrams.add(token);
        }
        int matched = 0;
        for (String token : enTokens) {
            if (targetTokens.contains(token)) { matched++; continue; }
            Set<String> grams = ngrams(token);
            if (!grams.isEmpty()) {
                for (String g : grams) {
                    if (targetGrams.contains(g)) { matched++; break; }
                }
            }
        }
        return (double) matched / enTokens.size();
    }

    static boolean isUpperPy(String word) {
        boolean hasCased = false;
        for (int i = 0; i < word.length(); ) {
            int cp = word.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.isLetter(cp)) {
                hasCased = true;
                if (!Character.isUpperCase(cp)) return false;
            }
        }
        return hasCased;
    }

    static Set<String> verbatimTokens(String text) {
        Set<String> out = new HashSet<>();
        Matcher m = WORD_RE.matcher(text);
        while (m.find()) {
            String word = m.group();
            if (word.length() < 4) continue;
            if (isUpperPy(word)) continue;
            String lowered = word.toLowerCase(Locale.ROOT);
            if (STOP.contains(lowered)) continue;
            out.add(lowered);
        }
        return out;
    }

    record Ratio(double ratio, int shared) {}

    static Ratio verbatimRatio(String en, String target) {
        Set<String> enTokens = verbatimTokens(stripProse(en));
        Set<String> targetTokens = verbatimTokens(stripProse(target));
        if (targetTokens.isEmpty()) return new Ratio(0.0, 0);
        Set<String> shared = new HashSet<>(enTokens);
        shared.retainAll(targetTokens);
        return new Ratio((double) shared.size() / targetTokens.size(), shared.size());
    }

    static List<String> englishResidue(String target, String lang) {
        String prose = stripProse(target).toLowerCase(Locale.ROOT);
        List<String> hits = new ArrayList<>();
        List<String> words = lang.equals("es") ? EN_ONLY_WORDS_ES : EN_ONLY_WORDS_PT;
        for (String word : words) {
            Pattern p = Pattern.compile("(?<![a-zà-ÿ])" + Pattern.quote(word) + "(?![a-zà-ÿ])");
            if (p.matcher(prose).find()) hits.add(word);
        }
        return hits;
    }

    record Scored(double score, LinkedHashMap<String, Object> signals) {}

    static Scored scorePair(String en, String target, String lang) {
        LinkedHashMap<String, Object> signals = new LinkedHashMap<>();
        double score = 0.0;

        PyCounter enNums = numbers(stripProse(en), "en");
        PyCounter tgtNums = numbers(stripProse(target), lang);
        PyCounter dropped = reconcile(
            enNums.subtract(tgtNums),
            spelled(stripProse(target), lang).addCounter(ordinalAllowance(stripProse(target), lang)));
        PyCounter invented = reconcile(
            tgtNums.subtract(enNums),
            spelled(stripProse(en), "en").addCounter(ordinalAllowance(stripProse(en), "en")));
        if (!dropped.isEmpty()) {
            score += 3.0;
            signals.put("numbers_dropped", dropped.sortedKeys());
        }
        if (!invented.isEmpty()) {
            score += 2.0;
            signals.put("numbers_invented", invented.sortedKeys());
        }

        PyCounter enCites = citationKeys(en);
        PyCounter tgtCites = citationKeys(target);
        if (!enCites.subtract(tgtCites).isEmpty()) {
            score += 3.0;
            signals.put("citations_dropped", enCites.subtract(tgtCites).sortedKeys());
        }
        if (!tgtCites.subtract(enCites).isEmpty()) {
            score += 3.0;
            signals.put("citations_invented", tgtCites.subtract(enCites).sortedKeys());
        }

        int enSents = sentences(en), tgtSents = sentences(target);
        if (enSents > 0 && tgtSents > 0) {
            double ratio = (double) tgtSents / enSents;
            if (ratio < 0.7) {
                score += 2.5;
                signals.put("sentence_shrink", pyRound(ratio, 2));
            } else if (ratio > 1.5) {
                score += 1.0;
                signals.put("sentence_growth", pyRound(ratio, 2));
            }
        }

        int enWords = pySplitWs(en).size(), tgtWords = pySplitWs(target).size();
        if (enWords > 0 && tgtWords > 0) {
            double ratio = (double) tgtWords / enWords;
            if (ratio < 0.6) {
                score += 2.5;
                signals.put("length_shrink", pyRound(ratio, 2));
            } else if (ratio > 1.9) {
                score += 1.0;
                signals.put("length_growth", pyRound(ratio, 2));
            }
        }

        Ratio vr = verbatimRatio(en, target);
        if (vr.shared >= 5 && vr.ratio >= 0.35) {
            score += 3.0;
            signals.put("verbatim_copy", pyRound(vr.ratio, 2));
        } else if (vr.shared >= 4 && vr.ratio >= 0.20) {
            score += 1.5;
            signals.put("verbatim_copy", pyRound(vr.ratio, 2));
        }

        List<String> residue = englishResidue(target, lang);
        if (!residue.isEmpty()) {
            score += Math.min(1.0, 0.25 * residue.size());
            signals.put("english_residue", new ArrayList<>(residue.subList(0, Math.min(8, residue.size()))));
        }

        double overlap = cognateOverlap(en, target);
        if (overlap < 0.25 && enWords > 25) {
            score += 2.0;
            signals.put("low_cognate_overlap", pyRound(overlap, 3));
        } else if (overlap < 0.40) {
            score += 0.75;
            signals.put("weak_cognate_overlap", pyRound(overlap, 3));
        }

        return new Scored(pyRound(score, 2), signals);
    }

    static boolean hasHard(Map<String, Object> signals) {
        for (String k : signals.keySet()) if (HARD_SIGNALS.contains(k)) return true;
        return false;
    }

    static int[] selftest() {
        String en = "In the trial, 42 of 100 patients improved by 30% on the 48-hour "
            + "follow-up, which supports the mitochondrial hypothesis [@Smith2020mt]. "
            + "The effect was not sustained after 12 weeks.";
        String faithfulEs = "En el ensayo, 42 de 100 pacientes mejoraron un 30% en el seguimiento "
            + "de 48 horas, lo que respalda la hipótesis mitocondrial [@Smith2020mt]. "
            + "El efecto no se sostuvo tras 12 semanas.";
        String droppedEs = "En el ensayo, los pacientes mejoraron en el seguimiento, lo que "
            + "respalda la hipótesis mitocondrial. El efecto no se sostuvo.";
        String invertedEs = "En el ensayo, 42 de 100 pacientes empeoraron un 30% en el seguimiento "
            + "de 48 horas, lo que refuta la hipótesis mitocondrial [@Smith2020mt]. "
            + "El efecto se sostuvo tras 12 semanas.";
        String englishEs = "In the trial, 42 of 100 patients improved by 30% on the 48-hour "
            + "follow-up, which supports the hypothesis [@Smith2020mt]. El efecto "
            + "no se sostuvo tras 12 semanas.";
        LinkedHashMap<String, String[]> cases = new LinkedHashMap<>();
        cases.put("faithful", new String[]{faithfulEs, "low"});
        cases.put("dropped_numbers_citations", new String[]{droppedEs, "high"});
        cases.put("inverted_claim", new String[]{invertedEs, "low"});
        cases.put("untranslated_english", new String[]{englishEs, "high"});
        Map<String, Double> results = new LinkedHashMap<>();
        for (Map.Entry<String, String[]> e : cases.entrySet()) {
            results.put(e.getKey(), scorePair(en, e.getValue()[0], "es").score);
        }
        int passed = 0, total = 0;
        for (Map.Entry<String, String[]> e : cases.entrySet()) {
            String name = e.getKey();
            String expect = e.getValue()[1];
            total++;
            double score = results.get(name);
            boolean ok = expect.equals("low") ? score < 2.0 : score >= 2.0;
            if (name.equals("inverted_claim")) {
                ok = score < 2.0;
                System.out.println(String.format(Locale.ROOT,
                    "  control %-26s score %s expect low  %s (lexical layer blind; judge required)",
                    name, formatFixed(score, 5, 2), ok ? "PASS" : "FAIL"));
                if (ok) passed++;
                continue;
            }
            System.out.println(String.format(Locale.ROOT,
                "  control %-26s score %s expect %-4s %s",
                name, formatFixed(score, 5, 2), expect, ok ? "PASS" : "FAIL"));
            if (ok) passed++;
        }
        return new int[]{passed, total};
    }

    static final class EntryCounter {
        final LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        void increment(String k) { counts.put(k, counts.getOrDefault(k, 0) + 1); }
        List<Map.Entry<String, Integer>> mostCommon(int n) {
            List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
            list.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
            return list.subList(0, Math.min(n, list.size()));
        }
    }

    static void usage() {
        System.out.println("usage: paragraph_triage.java [--align ALIGN] [--json JSON] [--only ONLY] [--top TOP]");
        System.out.println("       [--threshold THRESHOLD] [--strict] [--selftest] [--hard-only] [--soft-only]");
    }
    static void argError(String msg) {
        System.err.println("usage: paragraph_triage.java [-h] [--align ALIGN] [--json JSON] [--only ONLY]");
        System.err.println("paragraph_triage.java: error: " + msg);
        System.exit(2);
    }

    static <T> List<T> pySlice(List<T> list, int top) {
        int n = list.size();
        if (top >= 0) return list.subList(0, Math.min(top, n));
        int start = Math.max(0, n + top);
        return list.subList(start, n);
    }

    static int run(String[] args) {
        String align = "tmp/align.json";
        String jsonOut = "tmp/triage.json";
        String only = null;
        long top = 25;
        double threshold = 2.0;
        boolean strict = false, selftest = false, hardOnly = false, softOnly = false;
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
                case "--threshold": {
                    String v = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : missing("--threshold"));
                    try { threshold = Double.parseDouble(v); } catch (NumberFormatException e) { argError("argument --threshold: invalid float value: '" + v + "'"); }
                    break;
                }
                case "--strict": strict = true; break;
                case "--selftest": selftest = true; break;
                case "--hard-only": hardOnly = true; break;
                case "--soft-only": softOnly = true; break;
                default: argError("unrecognized arguments: " + args[i]);
            }
        }
        if (hardOnly && softOnly) argError("--hard-only and --soft-only are mutually exclusive");
        if (selftest) {
            int[] pt = selftest();
            System.out.println(pt[0] == pt[1] ? "all controls pass" : pt[0] + "/" + pt[1] + " pass");
            return pt[0] == pt[1] ? 0 : 1;
        }
        Path path = Path.of(align);
        if (!Files.exists(path)) {
            System.err.println("ERROR: " + path + " not found; run paragraph_align.py first");
            return 2;
        }
        Map<String, Object> data;
        try {
            data = asMap(parseJson(Files.readString(path, StandardCharsets.UTF_8)));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        List<Object> records = asList(data.get("records"));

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

        List<Map<String, Object>> scored = new ArrayList<>();
        for (Object ro : records) {
            Map<String, Object> record = asMap(ro);
            if (pyTruthy(record.get("guard"))) continue;
            Scored result = scorePair(String.valueOf(record.get("en")), String.valueOf(record.get("target")),
                String.valueOf(record.get("lang")));
            if (result.signals.isEmpty()) continue;
            LinkedHashMap<String, Object> item = new LinkedHashMap<>();
            item.put("id", record.get("id"));
            item.put("post", record.get("post"));
            item.put("lang", record.get("lang"));
            item.put("block", record.get("block"));
            item.put("score", result.score);
            item.put("signals", result.signals);
            item.put("en_words", record.get("en_words"));
            item.put("en", record.get("en"));
            item.put("target", record.get("target"));
            scored.add(item);
        }
        scored.sort((a, b) -> {
            int c = Double.compare((Double) b.get("score"), (Double) a.get("score"));
            if (c != 0) return c;
            return String.valueOf(a.get("post")).compareTo(String.valueOf(b.get("post")));
        });

        String mode = "all";
        if (hardOnly) {
            List<Map<String, Object>> filtered = new ArrayList<>();
            for (Map<String, Object> item : scored) {
                if (hasHard(asMap(item.get("signals")))) filtered.add(item);
            }
            scored = filtered;
            mode = "hard-only";
        } else if (softOnly) {
            List<Map<String, Object>> filtered = new ArrayList<>();
            for (Map<String, Object> item : scored) {
                if (!hasHard(asMap(item.get("signals")))) filtered.add(item);
            }
            scored = filtered;
            mode = "soft-only";
        }

        List<Map<String, Object>> flagged = new ArrayList<>();
        for (Map<String, Object> item : scored) {
            if ((Double) item.get("score") >= threshold) flagged.add(item);
        }
        int pairsScoreable = 0;
        for (Object ro : records) if (!pyTruthy(asMap(ro).get("guard"))) pairsScoreable++;

        EntryCounter byPostCounter = new EntryCounter();
        for (Map<String, Object> item : flagged) byPostCounter.increment(String.valueOf(item.get("post")));
        LinkedHashMap<String, Object> byPost = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : byPostCounter.mostCommon(25)) byPost.put(e.getKey(), (long) e.getValue());

        LinkedHashMap<String, Object> out = new LinkedHashMap<>();
        out.put("mode", mode);
        out.put("scored", (long) scored.size());
        out.put("pairs_scoreable", (long) pairsScoreable);
        out.put("threshold", threshold);
        out.put("flagged", (long) flagged.size());
        out.put("by_post", byPost);
        out.put("records", new ArrayList<Object>(scored));
        try {
            Files.writeString(Path.of(jsonOut), dumps(out, false, 1), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println("ranked " + scored.size() + " pairs (" + mode + "), " + flagged.size() + " above " + pyFloatRepr(threshold));
        System.out.println("top " + top + " paragraph pairs by triage score:");
        for (Map<String, Object> item : pySlice(scored, (int) top)) {
            List<String> keys = new ArrayList<>(asMap(item.get("signals")).keySet());
            Collections.sort(keys);
            String post = cpSlice(String.valueOf(item.get("post")), 38);
            System.out.println("  " + formatFixed((Double) item.get("score"), 5, 2) + " " + item.get("lang") + " "
                + post + "#" + item.get("block") + " [" + String.join(",", keys) + "]");
        }
        System.out.println("worst posts:");
        for (Map.Entry<String, Integer> e : byPostCounter.mostCommon(8)) {
            System.out.println(String.format(Locale.ROOT, "  %3d %s", e.getValue(), e.getKey()));
        }
        if (strict && !flagged.isEmpty()) return 1;
        return 0;
    }

    static String missing(String flag) { argError("argument " + flag + ": expected one argument"); return null; }

    public static void main(String[] args) {
        System.exit(run(args));
    }
}
