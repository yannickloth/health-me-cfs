// translate_glossary.java — translate the tooltip glossary into a new language with the translator of record.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/translate_glossary.py (port; same CLI flags, outputs, exit codes, regexes, semantics).
//   Verify:   java --source 25 ops/scripts/translate_glossary.java --lang es --dry-run
//   Expected: one progress line per language; --dry-run writes nothing and prints up to 10 planned keys.
//   Warn/strict: exits 0 by default; --strict exits 1 when any entry failed.

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class translate_glossary {
    static final Path REPO_ROOT_PATH = repoRoot();
    static final Path RESOURCES = REPO_ROOT_PATH.resolve("src").resolve("main").resolve("resources");
    static final Path EN_PATH = RESOURCES.resolve("glossary-en.json");

    static Path repoRoot() {
        String src = System.getProperty("jdk.launcher.sourcefile");
        if (src != null) {
            Path p = Path.of(src).toAbsolutePath().normalize();
            if (p.getParent() != null && p.getParent().getParent() != null && p.getParent().getParent().getParent() != null) {
                return p.getParent().getParent().getParent();
            }
        }
        return Path.of("").toAbsolutePath();
    }

    static final String DEFAULT_BASE_URL = "http://127.0.0.1:8899";
    static final String DEFAULT_MODEL = "unsloth/Hy-MT2-1.8B-GGUF";
    static final String DEFAULT_KEY = "sk-unsloth-40c0ea042369861ae5c53f1e5173f8d0";

    static final String SYSTEM_PROMPT = """
You are a senior medical translator and terminologist. Translate from English into {language}.

Hard rules:
- Output only the numbered translations, one per marker, in order.
- Keep the markers <<<1>>>, <<<2>>>, ... exactly as written.
- Preserve numbers, units, doses, statistics, and chemical notation EXACTLY as in
  the source. Do not reformat decimals: write 0.5, 0.3, 1.0 and 0.80 with a
  period, never with a comma. Never drop or round a digit.
- Do not translate gene symbols, protein abbreviations, trial names, drug generic
  names, or acronyms such as {acronyms}. Keep them as in the source.
- Use precise, natural medical language. Do not simplify the science.
- {instructions}
- Required terminology:{terms}
""";

    static final String USER_PROMPT = """
Translate each segment into {language}.

{segments}
""";

    static final List<String> TRANSLATABLE = List.of("label", "definition", "class", "also", "rx");
    static final Pattern MARKER = Pattern.compile("<<<\\s*(\\d+)\\s*>>>");

    // ---------------- JSON helpers ----------------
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
        while (s.length() > 1 && s.endsWith("0")) { s = s.substring(0, s.length() - 1); E += 0; frac -= 1; }
        // value = int(s) * 10^(E - frac) (frac adjusted after trailing-zero strip)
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
                    if (c < 0x20 || (ensureAscii && (c < 0x20 || c > 0x7e))) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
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
            if (indent >= 0) { sb.append('\n').append(" ".repeat(indent * level)); }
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
            if (indent >= 0) { sb.append('\n').append(" ".repeat(indent * level)); }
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
                            String hex = s.substring(i, i + 4);
                            i += 4;
                            sb.append((char) Integer.parseInt(hex, 16));
                        }
                        default -> throw jsonError("Invalid escape");
                    }
                } else {
                    sb.append(c);
                }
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

    static Object parseJsonFile(Path path) throws IOException {
        return parseJson(Files.readString(path, StandardCharsets.UTF_8));
    }

    static Object deepCopy(Object v) {
        if (v instanceof Map<?, ?> m) {
            LinkedHashMap<String, Object> out = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : m.entrySet()) out.put(String.valueOf(e.getKey()), deepCopy(e.getValue()));
            return out;
        }
        if (v instanceof List<?> l) {
            ArrayList<Object> out = new ArrayList<>();
            for (Object x : l) out.add(deepCopy(x));
            return out;
        }
        return v;
    }

    @SuppressWarnings("unchecked")
    static LinkedHashMap<String, Object> asMap(Object o) { return (LinkedHashMap<String, Object>) o; }

    @SuppressWarnings("unchecked")
    static List<Object> asList(Object o) { return (List<Object>) o; }

    // ---------------- Python-ish string helpers ----------------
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

    // ---------------- data ----------------
    record Fix(String pattern, String replacement) {}
    static final class LangCfg {
        String name; String instructions; LinkedHashMap<String, String> terms = new LinkedHashMap<>();
        List<Fix> fixes = new ArrayList<>();
    }
    static final LinkedHashMap<String, LangCfg> LANGUAGES = new LinkedHashMap<>();

    static {
        LangCfg es = new LangCfg();
        es.name = "European Spanish (es-ES)";
        es.instructions = "Write European Spanish as used in Spain, not Latin American Spanish. "
            + "Use an impersonal, clinical register. Use 'tú' only where the source "
            + "addresses the reader directly.";
        String[][] esTerms = {
            {"ME/CFS", "EM/SFC"},
            {"myalgic encephalomyelitis", "encefalomielitis miálgica"},
            {"chronic fatigue syndrome", "síndrome de fatiga crónica"},
            {"post-exertional malaise", "malestar post-esfuerzo"},
            {"brain fog", "niebla cerebral"},
            {"microglia", "microglía"},
            {"astrocyte", "astrocito"},
            {"neuroinflammation", "neuroinflamación"},
            {"blood-brain barrier", "barrera hematoencefálica"},
            {"cerebrospinal fluid", "líquido cefalorraquídeo"},
            {"small fibre neuropathy", "neuropatía de fibras pequeñas"},
            {"orthostatic intolerance", "intolerancia ortostática"},
            {"norepinephrine", "noradrenalina"},
            {"mast cell", "mastocito"},
            {"mitochondrial", "mitocondrial"},
            {"oxidative stress", "estrés oxidativo"},
            {"inflammasome", "inflamasoma"},
            {"cytokine", "citocina"},
            {"T cell", "linfocito T"},
            {"B cell", "linfocito B"},
            {"NK cell", "célula NK"},
            {"low-dose naltrexone", "naltrexona en dosis bajas"},
            {"graded exercise therapy", "terapia de ejercicio gradual"},
            {"cognitive behavioural therapy", "terapia cognitivo-conductual"},
            {"energy envelope", "envelope energético"},
        };
        for (String[] t : esTerms) es.terms.put(t[0], t[1]);
        es.fixes.add(new Fix("\\bmicroglias\\b", "microglías"));
        es.fixes.add(new Fix("\\bmicroglia\\b", "microglía"));
        es.fixes.add(new Fix("\\bastrocitos?\\b", null));
        LANGUAGES.put("es", es);

        LangCfg pt = new LangCfg();
        pt.name = "European Portuguese (pt-PT)";
        pt.instructions = "Write European Portuguese as used in Portugal, not Brazilian Portuguese. "
            + "Use 'está a + infinitivo' rather than the gerund. Use 'num/numa' rather "
            + "than 'em um/em uma'. Use an impersonal, clinical register.";
        String[][] ptTerms = {
            {"ME/CFS", "EM/SFC"},
            {"myalgic encephalomyelitis", "encefalomielite miálgica"},
            {"chronic fatigue syndrome", "síndrome de fadiga crónica"},
            {"post-exertional malaise", "mal-estar pós-esforço"},
            {"brain fog", "névoa cerebral"},
            {"microglia", "microglia"},
            {"astrocyte", "astrócito"},
            {"neuroinflammation", "neuroinflamação"},
            {"blood-brain barrier", "barreira hematoencefálica"},
            {"cerebrospinal fluid", "líquido cefalorraquidiano"},
            {"small fibre neuropathy", "neuropatia de fibras pequenas"},
            {"orthostatic intolerance", "intolerância ortostática"},
            {"norepinephrine", "noradrenalina"},
            {"mast cell", "mastócito"},
            {"mitochondrial", "mitocondrial"},
            {"oxidative stress", "stress oxidativo"},
            {"inflammasome", "inflamassoma"},
            {"cytokine", "citocina"},
            {"T cell", "linfócito T"},
            {"B cell", "linfócito B"},
            {"NK cell", "célula NK"},
            {"low-dose naltrexone", "naltrexona em doses baixas"},
            {"graded exercise therapy", "terapia de exercício gradual"},
            {"cognitive behavioural therapy", "terapia cognitivo-comportamental"},
            {"energy envelope", "envelope de energia"},
        };
        for (String[] t : ptTerms) pt.terms.put(t[0], t[1]);
        pt.fixes.add(new Fix("\\bequipe\\b", "equipa"));
        pt.fixes.add(new Fix("\\bregistro\\b", "registo"));
        pt.fixes.add(new Fix("\\bcontato\\b", "contacto"));
        pt.fixes.add(new Fix("\\bplanejamento\\b", "planeamento"));
        LANGUAGES.put("pt", pt);
    }

    record Seg(List<Object> path, String text) {}

    static void dumpJson(Path path, Object data) throws IOException {
        String text = dumps(data, false, 2) + "\n";
        Path tmp = Path.of(path.toString() + ".tmp");
        Files.writeString(tmp, text, StandardCharsets.UTF_8);
        Files.move(tmp, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    static List<String> digitRuns(String text) {
        List<String> out = new ArrayList<>();
        Matcher m = Pattern.compile("\\d+").matcher(text);
        while (m.find()) out.add(m.group());
        return out;
    }

    static final Pattern NUMERIC_TERM = Pattern.compile(
        "\\b(?:[A-Za-z]{1,6}[\\-\\u2011]?\\d+[A-Za-z0-9\\-]*|\\d+[\\-\\u2011][A-Za-z][A-Za-z\\-]*)\\b",
        Pattern.UNICODE_CHARACTER_CLASS);
    static final String PLACEHOLDER_PRE = "\u2986";
    static final String PLACEHOLDER_POST = "\u2987";
    static String placeholder(int i) { return PLACEHOLDER_PRE + i + PLACEHOLDER_POST; }

    record Masked(String text, List<String> store) {}

    static Masked maskNumericTerms(String text) {
        List<String> store = new ArrayList<>();
        Matcher m = NUMERIC_TERM.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            store.add(m.group());
            m.appendReplacement(sb, Matcher.quoteReplacement(placeholder(store.size() - 1)));
        }
        m.appendTail(sb);
        return new Masked(sb.toString(), store);
    }

    static String restoreNumericTerms(String text, List<String> store) {
        for (int i = 0; i < store.size(); i++) {
            text = text.replace(placeholder(i), store.get(i));
        }
        return text;
    }

    static final Map<String, String> NAMED_ENTITIES = new HashMap<>();
    static {
        NAMED_ENTITIES.put("amp", "&"); NAMED_ENTITIES.put("lt", "<"); NAMED_ENTITIES.put("gt", ">");
        NAMED_ENTITIES.put("quot", "\""); NAMED_ENTITIES.put("apos", "'");
        NAMED_ENTITIES.put("nbsp", "\u00a0"); NAMED_ENTITIES.put("ndash", "\u2013");
        NAMED_ENTITIES.put("mdash", "\u2014"); NAMED_ENTITIES.put("lsquo", "\u2018");
        NAMED_ENTITIES.put("rsquo", "\u2019"); NAMED_ENTITIES.put("ldquo", "\u201c");
        NAMED_ENTITIES.put("rdquo", "\u201d"); NAMED_ENTITIES.put("hellip", "\u2026");
        NAMED_ENTITIES.put("middot", "\u00b7"); NAMED_ENTITIES.put("times", "\u00d7");
        NAMED_ENTITIES.put("micro", "\u00b5"); NAMED_ENTITIES.put("deg", "\u00b0");
        NAMED_ENTITIES.put("plusmn", "\u00b1"); NAMED_ENTITIES.put("frac12", "\u00bd");
        NAMED_ENTITIES.put("copy", "\u00a9"); NAMED_ENTITIES.put("reg", "\u00ae");
        NAMED_ENTITIES.put("eacute", "é"); NAMED_ENTITIES.put("aacute", "á");
        NAMED_ENTITIES.put("iacute", "í"); NAMED_ENTITIES.put("oacute", "ó");
        NAMED_ENTITIES.put("uacute", "ú"); NAMED_ENTITIES.put("ntilde", "ñ");
        NAMED_ENTITIES.put("ccedil", "ç");
    }

    static String decodeEntities(String text) {
        Pattern p = Pattern.compile("&(#[xX][0-9A-Fa-f]+|#[0-9]+|[A-Za-z][A-Za-z0-9]+);");
        Matcher m = p.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String body = m.group(1);
            String repl = null;
            if (body.charAt(0) == '#') {
                try {
                    int cp = (body.length() > 1 && (body.charAt(1) == 'x' || body.charAt(1) == 'X'))
                        ? Integer.parseInt(body.substring(2), 16) : Integer.parseInt(body.substring(1));
                    if (cp >= 0x80 && cp <= 0x9f) {
                        int[] win = {0x20ac, 0x81, 0x201a, 0x192, 0x201e, 0x2026, 0x2020, 0x2021,
                            0x2c6, 0x2030, 0x160, 0x2039, 0x152, 0x8d, 0x17d, 0x8f,
                            0x90, 0x2018, 0x2019, 0x201c, 0x201d, 0x2022, 0x2013, 0x2014,
                            0x2dc, 0x2122, 0x161, 0x203a, 0x153, 0x9d, 0x17e, 0x178};
                        cp = win[cp - 0x80];
                    }
                    if (cp > 0 && cp <= 0x10FFFF) repl = new String(Character.toChars(cp));
                } catch (NumberFormatException ignored) {}
            } else {
                repl = NAMED_ENTITIES.get(body);
            }
            if (repl != null) m.appendReplacement(sb, Matcher.quoteReplacement(repl));
            else m.appendReplacement(sb, Matcher.quoteReplacement(m.group()));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static List<Seg> segmentsFor(Map<String, Object> entry) {
        List<Seg> out = new ArrayList<>();
        for (String field : TRANSLATABLE) {
            Object value = entry.get(field);
            if (value instanceof String s && !pyStrip(s).isEmpty()) {
                out.add(new Seg(List.of(field), s));
            }
        }
        Object synRaw = entry.get("synonyms");
        if (synRaw instanceof List<?> syns) {
            for (int i = 0; i < syns.size(); i++) {
                Object syn = syns.get(i);
                if (syn instanceof String s && !pyStrip(s).isEmpty()) {
                    out.add(new Seg(List.of("synonyms", i), s));
                }
            }
        }
        Object ntRaw = entry.get("noTooltip");
        if (ntRaw instanceof List<?> nts) {
            for (int i = 0; i < nts.size(); i++) {
                Object nt = nts.get(i);
                if (nt instanceof String s && !pyStrip(s).isEmpty()) {
                    out.add(new Seg(List.of("noTooltip", i), s));
                }
            }
        }
        Object dzRaw = entry.get("doseZones");
        if (dzRaw instanceof List<?> zones) {
            for (int i = 0; i < zones.size(); i++) {
                Object zoneObj = zones.get(i);
                if (!(zoneObj instanceof Map<?, ?>)) continue;
                Map<String, Object> zone = asMap(zoneObj);
                for (String field : List.of("dose", "mechanism", "sideEffects")) {
                    Object value = zone.get(field);
                    if (value instanceof String s && !pyStrip(s).isEmpty()) {
                        out.add(new Seg(List.of("doseZones", i, field), s));
                    }
                }
            }
        }
        return out;
    }

    static void setPath(Map<String, Object> entry, List<Object> path, String value) {
        if (path.size() == 1) {
            entry.put((String) path.get(0), value);
        } else if (path.size() == 2) {
            String field = (String) path.get(0);
            Object idx = path.get(1);
            Object container = entry.get(field);
            if (idx instanceof Integer i) asList(container).set(i, value);
            else asMap(container).put(String.valueOf(idx), value);
        } else {
            String field = (String) path.get(0);
            int i = (Integer) path.get(1);
            String sub = (String) path.get(2);
            Map<String, Object> zone = asMap(asList(entry.get(field)).get(i));
            zone.put(sub, value);
        }
    }

    // ---------------- HTTP client ----------------
    static final class Client {
        final String baseUrl;
        final String apiKey;
        final String model;
        final long timeout;
        int requests = 0;
        final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(180))
            .build();

        Client(String baseUrl, String apiKey, String model) {
            this.baseUrl = baseUrl.endsWith("/") ? baseUrl.replaceAll("/+$", "") : baseUrl;
            this.apiKey = apiKey;
            this.model = model;
            this.timeout = 180;
        }

        String complete(String system, String user, int maxTokens) {
            LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", model);
            List<Object> messages = new ArrayList<>();
            LinkedHashMap<String, Object> sm = new LinkedHashMap<>();
            sm.put("role", "system"); sm.put("content", system);
            LinkedHashMap<String, Object> um = new LinkedHashMap<>();
            um.put("role", "user"); um.put("content", user);
            messages.add(sm); messages.add(um);
            payload.put("messages", messages);
            payload.put("temperature", 0.12);
            payload.put("top_p", 0.9);
            payload.put("max_tokens", (long) maxTokens);
            payload.put("stream", false);
            String data = dumps(payload, true, -1);
            String last = null;
            for (int attempt = 0; attempt < 3; attempt++) {
                try {
                    HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/v1/chat/completions"))
                        .timeout(Duration.ofSeconds(timeout))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + apiKey)
                        .POST(HttpRequest.BodyPublishers.ofString(data, StandardCharsets.UTF_8))
                        .build();
                    HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                    if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                        throw new RuntimeException("HTTP Error " + resp.statusCode());
                    }
                    Object bodyObj = parseJson(resp.body());
                    Map<String, Object> body = asMap(bodyObj);
                    requests++;
                    List<Object> choices = asList(body.get("choices"));
                    Map<String, Object> choice = asMap(choices.get(0));
                    if ("length".equals(choice.get("finish_reason"))) {
                        throw new RuntimeException("truncated");
                    }
                    Map<String, Object> message = asMap(choice.get("message"));
                    Object contentObj = message.get("content");
                    String content = contentObj == null ? "" : String.valueOf(contentObj);
                    content = pyStrip(content);
                    if (content.isEmpty()) throw new RuntimeException("empty response");
                    return content;
                } catch (Exception exc) {
                    last = exc.getMessage() != null ? exc.getMessage() : exc.getClass().getSimpleName();
                    try { Thread.sleep((long) (1000L * (attempt + 1))); }
                    catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            }
            throw new RuntimeException("request failed: " + last);
        }

        boolean healthy() {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/v1/models"))
                    .timeout(Duration.ofSeconds(5))
                    .header("Authorization", "Bearer " + apiKey)
                    .GET()
                    .build();
                HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                return resp.statusCode() == 200;
            } catch (Exception e) {
                return false;
            }
        }
    }

    static String applyFixes(String text, String lang) {
        LangCfg cfg = LANGUAGES.get(lang);
        int flags = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS;
        for (Fix fix : cfg.fixes) {
            Pattern p = Pattern.compile(fix.pattern, flags);
            Matcher m = p.matcher(text);
            StringBuilder sb = new StringBuilder();
            while (m.find()) {
                String repl = fix.replacement != null ? fix.replacement : m.group();
                m.appendReplacement(sb, Matcher.quoteReplacement(repl));
            }
            m.appendTail(sb);
            text = sb.toString();
        }
        return text;
    }

    static List<String> translateSegments(Client client, String lang, List<String> texts) {
        LangCfg cfg = LANGUAGES.get(lang);
        StringBuilder termLines = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> e : cfg.terms.entrySet()) {
            if (first) termLines.append(e.getKey()).append(" → ").append(e.getValue());
            else termLines.append("\n- ").append(e.getKey()).append(" → ").append(e.getValue());
            first = false;
        }
        String terms = "\n- " + termLines;
        String acronyms = "ME/CFS, PEM, POTS, TSPO, PET, MRI, CNS, CSF, IL-6, CRP, DNA, RNA";
        String system = SYSTEM_PROMPT
            .replace("{language}", cfg.name)
            .replace("{instructions}", cfg.instructions)
            .replace("{terms}", terms)
            .replace("{acronyms}", acronyms);
        StringBuilder body = new StringBuilder();
        for (int i = 0; i < texts.size(); i++) {
            if (i > 0) body.append("\n\n");
            body.append("<<<").append(i + 1).append(">>>\n").append(texts.get(i));
        }
        String user = USER_PROMPT.replace("{language}", cfg.name).replace("{segments}", body.toString());
        int words = 0;
        for (String t : texts) words += pySplitWs(t).size();
        int maxTokens = Math.min(4096, Math.max(256, (int) (words * 3.2) + 160));
        String output = client.complete(system, user, maxTokens);
        Matcher m = MARKER.matcher(output);
        List<Matcher> matches = new ArrayList<>();
        List<int[]> spans = new ArrayList<>();
        while (m.find()) { spans.add(new int[]{m.start(), m.end()}); }
        if (spans.size() != texts.size()) {
            throw new RuntimeException("expected " + texts.size() + " markers, got " + spans.size());
        }
        List<String> result = new ArrayList<>();
        for (int i = 0; i < spans.size(); i++) {
            int start = spans.get(i)[1];
            int end = i + 1 < spans.size() ? spans.get(i + 1)[0] : output.length();
            result.add(pyStrip(output.substring(start, end)));
        }
        return result;
    }

    record EntryResult(int translated, List<String> unresolved) {}

    static EntryResult translateEntry(Client client, String lang, Map<String, Object> entry) {
        List<Seg> pairs = segmentsFor(entry);
        if (pairs.isEmpty()) return new EntryResult(0, List.of());

        List<String> texts = new ArrayList<>();
        for (Seg s : pairs) texts.add(s.text);
        Map<String, List<String>> masked = new HashMap<>();
        List<String> outbound = new ArrayList<>();
        for (String text : texts) {
            Masked mt = maskNumericTerms(text);
            masked.put(text, mt.store);
            outbound.add(mt.text);
        }
        Map<Integer, String> resolved = new HashMap<>();

        // check(path, source, value) inlined as helper lambda below
        Map<Integer, String> finalResolved = resolved;
        java.util.function.Function<Object[], String> check = args -> {
            @SuppressWarnings("unchecked") List<Object> path = (List<Object>) args[0];
            String source = (String) args[1];
            String value = (String) args[2];
            value = restoreNumericTerms(value, masked.get(source));
            value = applyFixes(value, lang);
            if (value == null || value.isEmpty()) return null;
            List<String> expected = digitRuns(decodeEntities(source));
            List<String> actual = digitRuns(value);
            for (String d : expected) {
                if (!actual.contains(d)) return null;
            }
            return value;
        };

        try {
            List<String> translated = translateSegments(client, lang, outbound);
            for (int i = 0; i < translated.size(); i++) {
                String checked = check.apply(new Object[]{pairs.get(i).path, texts.get(i), translated.get(i)});
                if (checked != null) finalResolved.put(i, checked);
            }
        } catch (Exception ignored) {}

        List<String> unresolved = new ArrayList<>();
        for (int i = 0; i < pairs.size(); i++) {
            if (finalResolved.containsKey(i)) continue;
            boolean ok = false;
            for (int attempt = 0; attempt < 3; attempt++) {
                String value;
                try {
                    value = translateSegments(client, lang, List.of(outbound.get(i))).get(0);
                } catch (Exception e) {
                    continue;
                }
                String checked = check.apply(new Object[]{pairs.get(i).path, texts.get(i), value});
                if (checked != null) {
                    finalResolved.put(i, checked);
                    ok = true;
                    break;
                }
            }
            if (!ok) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < pairs.get(i).path.size(); j++) {
                    if (j > 0) sb.append('.');
                    sb.append(pairs.get(i).path.get(j));
                }
                unresolved.add(sb.toString());
            }
        }
        for (int i = 0; i < pairs.size(); i++) {
            if (finalResolved.containsKey(i)) setPath(entry, pairs.get(i).path, finalResolved.get(i));
        }
        return new EntryResult(finalResolved.size(), unresolved);
    }

    record KeyEntry(String key, Map<String, Object> entry) {}

    static List<List<KeyEntry>> batchEntries(List<KeyEntry> items, int maxWords) {
        List<List<KeyEntry>> batches = new ArrayList<>();
        List<KeyEntry> current = new ArrayList<>();
        int words = 0;
        for (KeyEntry item : items) {
            int size = 0;
            for (Seg s : segmentsFor(item.entry)) size += pySplitWs(s.text).size();
            if (size == 0) size = 1;
            if (!current.isEmpty() && words + size > maxWords) {
                batches.add(current);
                current = new ArrayList<>();
                words = 0;
            }
            current.add(item);
            words += size;
        }
        if (!current.isEmpty()) batches.add(current);
        return batches;
    }

    static void usage() {
        System.out.println("usage: translate_glossary.java --lang {es,pt} [--lang ...] [--force] [--limit LIMIT]");
        System.out.println("       [--batch-words BATCH_WORDS] [--base-url BASE_URL] [--api-key API_KEY]");
        System.out.println("       [--model MODEL] [--strict] [--dry-run]");
    }

    static void argError(String msg) {
        System.err.println("usage: translate_glossary.java [--lang {es,pt} [--lang {es,pt} ...]]");
        System.err.println("translate_glossary.java: error: " + msg);
        System.exit(2);
    }

    static long parseLongArg(String flag, String val) {
        try { return Long.parseLong(val); } catch (NumberFormatException e) { argError("argument " + flag + ": invalid int value: '" + val + "'"); return 0; }
    }

    static int run(String[] args) {
        List<String> langs = new ArrayList<>();
        boolean force = false, strict = false, dryRun = false;
        long limit = 0;
        boolean hasLimit = false;
        long batchWords = 340;
        String baseUrl = DEFAULT_BASE_URL, apiKey = DEFAULT_KEY, model = DEFAULT_MODEL;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            String inlineVal = null;
            if (arg.startsWith("--") && arg.contains("=")) {
                inlineVal = arg.substring(arg.indexOf('=') + 1);
                arg = arg.substring(0, arg.indexOf('='));
            }
            switch (arg) {
                case "-h", "--help": usage(); return 0;
                case "--lang": {
                    langs.clear();
                    if (inlineVal != null) {
                        if (!LANGUAGES.containsKey(inlineVal)) argError("argument --lang: invalid choice: '" + inlineVal + "' (choose from 'es', 'pt')");
                        langs.add(inlineVal);
                    } else {
                        boolean consumed = false;
                        while (i + 1 < args.length && !args[i + 1].startsWith("-")) {
                            String val = args[++i];
                            if (!LANGUAGES.containsKey(val)) argError("argument --lang: invalid choice: '" + val + "' (choose from 'es', 'pt')");
                            langs.add(val);
                            consumed = true;
                        }
                        if (!consumed) argError("argument --lang: expected at least one argument");
                    }
                    break;
                }
                case "--force": force = true; break;
                case "--strict": strict = true; break;
                case "--dry-run": dryRun = true; break;
                case "--limit": {
                    String val = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : null);
                    if (val == null) argError("argument --limit: expected one argument");
                    limit = parseLongArg("--limit", val);
                    hasLimit = true;
                    break;
                }
                case "--batch-words": {
                    String val = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : null);
                    if (val == null) argError("argument --batch-words: expected one argument");
                    batchWords = parseLongArg("--batch-words", val);
                    break;
                }
                case "--base-url": {
                    baseUrl = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : argErrorVal("--base-url"));
                    break;
                }
                case "--api-key": {
                    apiKey = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : argErrorVal("--api-key"));
                    break;
                }
                case "--model": {
                    model = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : argErrorVal("--model"));
                    break;
                }
                default:
                    argError("unrecognized arguments: " + args[i]);
            }
        }
        if (langs.isEmpty()) argError("the following arguments are required: --lang");

        Map<String, Object> source;
        try {
            source = asMap(parseJsonFile(EN_PATH));
        } catch (IOException e) {
            System.err.println("ERROR: could not read " + EN_PATH + ": " + e.getMessage());
            return 1;
        }
        Client client = new Client(baseUrl, apiKey, model);
        if (!dryRun && !client.healthy()) {
            System.err.println("ERROR: no model server at " + baseUrl);
            return 2;
        }

        int status = 0;
        for (String lang : langs) {
            Path outPath = RESOURCES.resolve("glossary-" + lang + ".json");
            Map<String, Object> existing;
            try {
                existing = Files.exists(outPath) ? asMap(parseJsonFile(outPath)) : new LinkedHashMap<>();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            LinkedHashMap<String, Object> result = new LinkedHashMap<>();
            List<KeyEntry> pending = new ArrayList<>();
            int copied = 0;
            for (Map.Entry<String, Object> se : source.entrySet()) {
                String key = se.getKey();
                Map<String, Object> entry = asMap(se.getValue());
                if (key.startsWith("_")) {
                    result.put(key, entry);
                    continue;
                }
                Object alias = entry.get("alias");
                Object definition = entry.get("definition");
                if (pyTruthy(alias) || !pyTruthy(definition)) {
                    result.put(key, entry);
                    copied++;
                    continue;
                }
                Object doneObj = existing.get(key);
                if (!force && doneObj instanceof Map<?, ?> doneMap && pyTruthy(doneMap.get("definition"))) {
                    result.put(key, doneObj);
                    copied++;
                } else {
                    pending.add(new KeyEntry(key, entry));
                }
            }
            if (hasLimit && limit != 0) {
                int lim = (int) limit;
                if (lim > 0) pending = new ArrayList<>(pending.subList(0, Math.min(lim, pending.size())));
                else {
                    int end = Math.max(0, pending.size() + lim);
                    pending = new ArrayList<>(pending.subList(0, end));
                }
            }
            System.out.println(lang + ": " + pending.size() + " to translate, " + copied + " reused, " + result.size() + " carried over");

            if (dryRun) {
                for (int i = 0; i < Math.min(10, pending.size()); i++) {
                    System.out.println("  would translate " + pending.get(i).key);
                }
                continue;
            }

            List<List<KeyEntry>> batches = batchEntries(pending, (int) batchWords);
            int doneCount = 0, failed = 0;
            try {
                for (int index = 1; index <= batches.size(); index++) {
                    for (KeyEntry ke : batches.get(index - 1)) {
                        String key = ke.key;
                        Map<String, Object> entry = ke.entry;
                        Map<String, Object> translatedEntry = asMap(deepCopy(entry));
                        try {
                            EntryResult tr = translateEntry(client, lang, translatedEntry);
                            if (!tr.unresolved.isEmpty()) {
                                result.put(key, translatedEntry);
                                failed++;
                                System.err.println("  PARTIAL " + key + ": kept English for " + String.join(", ", tr.unresolved));
                            } else {
                                result.put(key, translatedEntry);
                                doneCount++;
                            }
                        } catch (Exception exc) {
                            result.put(key, entry);
                            failed++;
                            System.err.println("  FAIL " + key + ": " + (exc.getMessage() != null ? exc.getMessage() : exc.getClass().getSimpleName()));
                        }
                    }
                    if (index % 5 == 0 || index == batches.size()) {
                        LinkedHashMap<String, Object> ordered = new LinkedHashMap<>();
                        for (String k : source.keySet()) if (result.containsKey(k)) ordered.put(k, result.get(k));
                        dumpJson(outPath, ordered);
                        System.out.println("  [" + index + "/" + batches.size() + "] translated=" + doneCount + " failed=" + failed + " requests=" + client.requests);
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            LinkedHashMap<String, Object> ordered = new LinkedHashMap<>();
            for (String k : source.keySet()) if (result.containsKey(k)) ordered.put(k, result.get(k));
            List<String> missing = new ArrayList<>();
            for (String k : source.keySet()) if (!ordered.containsKey(k)) missing.add(k);
            if (!missing.isEmpty()) {
                System.err.println("ERROR: " + missing.size() + " keys missing, e.g. " + pyListRepr(missing.subList(0, Math.min(5, missing.size()))));
                status = 1;
            }
            try { dumpJson(outPath, ordered); } catch (IOException e) { throw new RuntimeException(e); }
            System.out.println(lang + ": " + doneCount + " entries translated, " + copied + " copied as-is, " + failed + " failed -> " + outPath);
            if (failed > 0 && strict) status = 1;
        }
        return status;
    }

    static String argErrorVal(String flag) { argError("argument " + flag + ": expected one argument"); return null; }

    static boolean pyTruthy(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean b) return b;
        if (o instanceof String s) return !s.isEmpty();
        if (o instanceof Number n) return n.doubleValue() != 0.0;
        if (o instanceof List<?> l) return !l.isEmpty();
        if (o instanceof Map<?, ?> m) return !m.isEmpty();
        return true;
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

    public static void main(String[] args) {
        System.exit(run(args));
    }
}
