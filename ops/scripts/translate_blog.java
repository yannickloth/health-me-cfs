// translate_blog.java — translate the Quarto blog with a local Hy-MT2 GGUF model.
//
// Port of ops/scripts/translate_blog.py to Java 25 single-file launcher form.
// Same CLI flags and defaults, same outputs, same exit codes, same regexes and
// semantics. PyYAML was optional in the Python script (try/except ImportError
// with a scalar fallback), so a small front-matter scalar parser replaces it
// with no third-party dependency.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces / extends: ops/scripts/translate_blog.py (Python; ported to Java 25).
//   Why: no Python in the repo unless a hard blocker makes Java impossible.
//   Verify:
//     java ops/scripts/translate_blog.java --help
//     java ops/scripts/translate_blog.java --langs es --only '*sleep-hangover*' --dry-run
//   Semantics:
//     Failures are per post; exit 0 by default, --strict exits 1 on any failure.

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.FileSystems;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class translate_blog {
    static final int PYFLAGS = Pattern.UNICODE_CHARACTER_CLASS;
    static final int PYI = Pattern.UNICODE_CHARACTER_CLASS | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    static final int PYIS = PYI | Pattern.DOTALL;
    static final int PYM = PYFLAGS | Pattern.MULTILINE;
    static final int PYMI = PYI | Pattern.MULTILINE;

    static final String LANGUAGE_NAMES_JSON =
        "{\"en\":\"English\",\"fr\":\"Français\",\"de\":\"Deutsch\",\"es\":\"Español\",\"pt\":\"Português\"}";
    static final Map<String, String> LANGUAGE_NAMES = new LinkedHashMap<>();
    static {
        LANGUAGE_NAMES.put("en", "English");
        LANGUAGE_NAMES.put("fr", "Français");
        LANGUAGE_NAMES.put("de", "Deutsch");
        LANGUAGE_NAMES.put("es", "Español");
        LANGUAGE_NAMES.put("pt", "Português");
    }

    static final String DEFAULT_MODEL = "unsloth/Hy-MT2-1.8B-GGUF";
    static final String DEFAULT_VARIANT = "IQ4_XS";
    static final String DEFAULT_BASE_URL = "http://127.0.0.1:8899";
    static final int DEFAULT_PORT = 8899;

    static final Path REPO_ROOT = repoRoot();
    static final Path QUARTO_ROOT = REPO_ROOT.resolve("src").resolve("main").resolve("quarto");
    static final Path EN_POSTS = QUARTO_ROOT.resolve("en").resolve("blog").resolve("posts");

    static final String DOC = "Translate the Quarto blog with a local Hy-MT2 GGUF model.\n\n"
        + "The agent talks to an OpenAI-compatible llama.cpp server.  By default it starts\n"
        + "one through `unsloth studio run` using:\n\n"
        + "    unsloth/Hy-MT2-1.8B-GGUF : IQ4_XS\n\n"
        + "It preserves YAML front matter, Markdown structure, citation keys, cross\n"
        + "references, links, inline code, math, and tables.  Translations are written to\n"
        + "`src/main/quarto/<lang>/blog/posts/.../index.qmd` and are resumable: existing\n"
        + "files are skipped unless `--force` is given.";

    static Path repoRoot() {
        try {
            String cmd = System.getProperty("sun.java.command", "");
            String first = cmd.split("\\s+")[0];
            if (!first.isEmpty()) {
                Path p = Paths.get(first).toAbsolutePath();
                if (Files.isRegularFile(p)) {
                    return p.getParent().getParent().getParent();
                }
            }
        } catch (Exception ignored) {
        }
        return Paths.get("").toAbsolutePath();
    }

    // -----------------------------------------------------------------------
    // Python-compatible helpers
    // -----------------------------------------------------------------------

    static String cpSlice(String s, int from, int to) {
        int total = s.codePointCount(0, s.length());
        int a = Math.max(0, Math.min(total, from));
        int b = Math.max(a, Math.min(total, to));
        int ia = s.offsetByCodePoints(0, a);
        int ib = s.offsetByCodePoints(0, b);
        return s.substring(ia, ib);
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

    static String pyRstrip(String s) {
        int end = s.length();
        while (end > 0) {
            int cp = s.codePointBefore(end);
            if (!isPySpace(cp)) break;
            end -= Character.charCount(cp);
        }
        return s.substring(0, end);
    }

    static List<String> pySplitWords(String s) {
        List<String> out = new ArrayList<>();
        int i = 0, n = s.length();
        while (i < n) {
            int cp = s.codePointAt(i);
            if (isPySpace(cp)) {
                i += Character.charCount(cp);
                continue;
            }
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
            if (c == '\n' || c == '\r' || c == '\u000b' || c == '\u000c'
                || c == '\u0085' || c == '\u2028' || c == '\u2029') {
                out.add(s.substring(start, i));
                if (c == '\r' && i + 1 < n && s.charAt(i + 1) == '\n') i++;
                i++;
                start = i;
            } else {
                i++;
            }
        }
        if (start < n) out.add(s.substring(start));
        return out;
    }

    static String pyLower(String s) {
        return s.toLowerCase(Locale.ROOT);
    }

    static String pyUpper(String s) {
        return s.toUpperCase(Locale.ROOT);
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
            else if (cp == '\b') sb.append("\\b");
            else if (cp == '\f') sb.append("\\f");
            else if (cp < 0x20 || cp == 0x7f) sb.append(String.format("\\x%02x", cp));
            else if (!Character.isDefined(cp) || Character.getType(cp) == Character.CONTROL
                || Character.getType(cp) == Character.SURROGATE
                || Character.getType(cp) == Character.UNASSIGNED) {
                if (cp <= 0xffff) sb.append(String.format("\\u%04x", cp));
                else sb.append(String.format("\\U%08x", cp));
            } else {
                sb.appendCodePoint(cp);
            }
        }
        sb.append(quote);
        return sb.toString();
    }

    static String pyRepr(Object o) {
        if (o == null) return "None";
        if (o instanceof String s) return pyReprStr(s);
        if (o instanceof Boolean b) return b ? "True" : "False";
        if (o instanceof Double d) return pyFloatRepr(d);
        if (o instanceof Float f) return pyFloatRepr(f.doubleValue());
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
        } else {
            mant = s;
        }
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
            if (exponent >= 0) out.append('+');
            else out.append('-');
            int ae = Math.abs(exponent);
            if (ae < 10) out.append('0');
            out.append(ae);
        }
        return out.toString();
    }

    static double pyRound(double x, int nd) {
        if (!Double.isFinite(x)) return x;
        return new BigDecimal(x).setScale(nd, RoundingMode.HALF_EVEN).doubleValue();
    }

    // -----------------------------------------------------------------------
    // Minimal JSON parser / serialiser
    // -----------------------------------------------------------------------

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
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') i++;
                else break;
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
            if (s.startsWith("NaN", i)) { i += 3; return Double.NaN; }
            if (s.startsWith("Infinity", i)) { i += 8; return Double.POSITIVE_INFINITY; }
            if (s.startsWith("-Infinity", i)) { i += 9; return Double.NEGATIVE_INFINITY; }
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
                Object v = value();
                m.put(k, v);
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
                            String hex = s.substring(i, i + 4);
                            i += 4;
                            sb.append((char) Integer.parseInt(hex, 16));
                        }
                        default -> throw new JsonException("Invalid \\escape: " + e);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new JsonException("Unterminated string");
        }
        Object number() {
            int start = i;
            if (s.charAt(i) == '-') i++;
            while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            boolean flt = false;
            if (i < s.length() && s.charAt(i) == '.') {
                flt = true;
                i++;
                while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            }
            if (i < s.length() && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) {
                flt = true;
                i++;
                if (i < s.length() && (s.charAt(i) == '+' || s.charAt(i) == '-')) i++;
                while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            }
            String tok = s.substring(start, i);
            if (flt) return Double.parseDouble(tok);
            try {
                return Long.parseLong(tok);
            } catch (NumberFormatException ex) {
                return new BigDecimal(tok);
            }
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
                    if (cp < 0x20) {
                        sb.append(String.format("\\u%04x", cp));
                    } else if (ensureAscii && cp > 0x7f) {
                        if (cp <= 0xffff) sb.append(String.format("\\u%04x", cp));
                        else {
                            char[] pair = Character.toChars(cp);
                            sb.append(String.format("\\u%04x\\u%04x", (int) pair[0], (int) pair[1]));
                        }
                    } else {
                        sb.appendCodePoint(cp);
                    }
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
    // Language configuration
    // -----------------------------------------------------------------------

    static final class LangConfig {
        final String name, adjective, code, nav, rss, available, self, instructions;
        final List<String> refusalMarkers;
        LangConfig(String name, String adjective, String code, String nav, String rss,
                   String available, String self, String instructions, String... refusal) {
            this.name = name; this.adjective = adjective; this.code = code; this.nav = nav;
            this.rss = rss; this.available = available; this.self = self;
            this.instructions = instructions; this.refusalMarkers = Arrays.asList(refusal);
        }
    }

    static final Map<String, LangConfig> LANGUAGES = new LinkedHashMap<>();
    static {
        LANGUAGES.put("es", new LangConfig(
            "European Spanish", "Castilian Spanish", "es-ES", "🇪🇸 Blog (ES)", "🇪🇸 RSS (ES)",
            "También disponible en", "Español",
            "Write European Spanish as used in Spain (es-ES), not Latin American "
            + "Spanish. Use 'tú' for the reader. Prefer peninsular vocabulary: "
            + "'ordenador' (not 'computadora'), 'coche' (not 'carro'), 'móvil' "
            + "(not 'celular'), 'conducir' (not 'manejar'), 'residuos' (not "
            + "'desechos'), 'probado' (not 'testado'), 'ratón/ratones' for mice.",
            "no puedo traducir", "lo siento", "como modelo"));
        LANGUAGES.put("pt", new LangConfig(
            "European Portuguese", "European Portuguese", "pt-PT", "🇵🇹 Blog (PT)", "🇵🇹 RSS (PT)",
            "Também disponível em", "Português",
            "Write European Portuguese as used in Portugal (pt-PT), not Brazilian "
            + "Portuguese. Use 'está a + infinitivo' rather than the Brazilian gerund. "
            + "Use 'num/numa' rather than 'em um/em uma'. Prefer European vocabulary: "
            + "'equipa' (not 'equipe'), 'ecrã' (not 'tela'), 'telemóvel' (not "
            + "'celular'), 'planeamento' (not 'planejamento'), 'registo' (not "
            + "'registro'), 'contacto' (not 'contato'), 'facto' (not 'fato'), "
            + "'células imunitárias' (not 'células imunes'), 'astrocitário' (not "
            + "'astrocítico'). Avoid 'você' when an impersonal construction is natural.",
            "não posso traduzir", "desculpe", "como modelo"));
    }

    static final Map<String, Map<String, String>> GLOSSARY = new LinkedHashMap<>();
    static {
        Map<String, String> es = new LinkedHashMap<>();
        es.put("ME/CFS", "EM/SFC");
        es.put("myalgic encephalomyelitis", "encefalomielitis miálgica");
        es.put("chronic fatigue syndrome", "síndrome de fatiga crónica");
        es.put("post-exertional malaise", "malestar post-esfuerzo");
        es.put("post-exertional neuroimmune exhaustion", "agotamiento neuroinmunitario post-esfuerzo");
        es.put("orthostatic intolerance", "intolerancia ortostática");
        es.put("orthostatic tachycardia", "taquicardia ortostática");
        es.put("brain fog", "niebla cerebral");
        es.put("glymphatic system", "sistema glifático");
        es.put("glymphatic clearance", "aclaramiento glifático");
        es.put("glymphatic flow", "flujo glifático");
        es.put("aquaporin-4", "acuaporina-4");
        es.put("astrocyte", "astrocito");
        es.put("microglia", "microglía");
        es.put("neuroinflammation", "neuroinflamación");
        es.put("mast cell", "mastocito");
        es.put("autoantibody", "autoanticuerpo");
        es.put("mitochondria", "mitocondria");
        es.put("mitochondrial dysfunction", "disfunción mitocondrial");
        es.put("oxidative stress", "estrés oxidativo");
        es.put("reactive oxygen species", "especies reactivas de oxígeno");
        es.put("norepinephrine", "noradrenalina");
        es.put("HPA axis", "eje hipotálamo-hipófisis-suprarrenal");
        es.put("vagus nerve", "nervio vago");
        es.put("blood-brain barrier", "barrera hematoencefálica");
        es.put("cerebrospinal fluid", "líquido cefalorraquídeo");
        es.put("slow-wave sleep", "sueño de ondas lentas");
        es.put("sleep inertia", "inercia del sueño");
        es.put("alpha-delta sleep", "sueño alfa-delta");
        es.put("thalamus", "tálamo");
        es.put("brainstem", "tronco encefálico");
        es.put("basal ganglia", "ganglios basales");
        es.put("cytokine", "citocina");
        es.put("interleukin", "interleucina");
        es.put("T cell", "linfocito T");
        es.put("B cell", "linfocito B");
        es.put("NK cell", "célula NK");
        es.put("Epstein-Barr virus", "virus de Epstein-Barr");
        es.put("low-dose naltrexone", "naltrexona en dosis bajas");
        es.put("ivabradine", "ivabradina");
        es.put("midodrine", "midodrina");
        es.put("fludrocortisone", "fludrocortisona");
        es.put("pyridostigmine", "piridostigmina");
        es.put("modafinil", "modafinilo");
        es.put("methylphenidate", "metilfenidato");
        es.put("antihistamine", "antihistamínico");
        es.put("ketotifen", "ketotifeno");
        es.put("cromolyn", "cromoglicato");
        es.put("guanfacine", "guanfacina");
        es.put("clonidine", "clonidina");
        es.put("folate", "folato");
        es.put("ferritin", "ferritina");
        es.put("thyroid", "tiroides");
        es.put("small fibre neuropathy", "neuropatía de fibras pequeñas");
        es.put("tilt table test", "prueba de mesa basculante");
        es.put("pupillometry", "pupilometría");
        es.put("heart rate variability", "variabilidad de la frecuencia cardíaca");
        es.put("dysbiosis", "disbiosis");
        es.put("intestinal permeability", "permeabilidad intestinal");
        es.put("hydrogen sulfide", "sulfuro de hidrógeno");
        es.put("kynurenine", "quinurenina");
        es.put("tryptophan", "triptófano");
        es.put("glycolysis", "glucólisis");
        es.put("fatty acid oxidation", "oxidación de ácidos grasos");
        es.put("lactate", "lactato");
        es.put("pyruvate", "piruvato");
        es.put("TCA cycle", "ciclo del ácido tricarboxílico");
        es.put("complex I", "complejo I");
        es.put("graded exercise therapy", "terapia de ejercicio gradual");
        es.put("cognitive behavioural therapy", "terapia cognitivo-conductual");
        es.put("energy envelope", "envelope energético");
        es.put("spoon theory", "teoría de las cucharas");
        es.put("crash", "crisis");
        es.put("flare", "brote");
        es.put("healthcare", "atención sanitaria");
        es.put("general practitioner", "médico de familia");
        es.put("hangover", "resaca");
        es.put("waste clearance", "eliminación de residuos");
        es.put("mouse model", "modelo en ratón");
        es.put("mouse models", "modelos en ratones");
        es.put("mice", "ratones");
        es.put("rat model", "modelo en rata");
        es.put("rat models", "modelos en ratas");
        es.put("rats", "ratas");
        es.put("disregulation", "desregulación");
        es.put("dysregulation", "desregulación");
        es.put("cell body", "cuerpo celular");
        es.put("astrocytic endfeet", "pies astrocitarios");
        es.put("endfeet", "pies astrocitarios");
        es.put("basement membrane", "membrana basal");
        es.put("perivascular basement membrane", "membrana basal perivascular");
        es.put("fibrotic", "fibrótico");
        es.put("tubes", "tubos");
        es.put("plumbing", "tuberías");
        es.put("ADHD", "TDAH");
        es.put("attention-deficit/hyperactivity disorder", "trastorno por déficit de atención e hiperactividad (TDAH)");
        es.put("inflammasome", "inflamasoma");
        es.put("multi-pathway", "multivía");
        es.put("cross-disease", "transversal entre enfermedades");
        es.put("post-inflammatory", "postinflamatorio");
        es.put("immune system", "sistema inmunitario");
        GLOSSARY.put("es", es);

        Map<String, String> pt = new LinkedHashMap<>();
        pt.put("ME/CFS", "EM/SFC");
        pt.put("myalgic encephalomyelitis", "encefalomielite miálgica");
        pt.put("chronic fatigue syndrome", "síndrome de fadiga crónica");
        pt.put("post-exertional malaise", "mal-estar pós-esforço");
        pt.put("post-exertional neuroimmune exhaustion", "exaustão neuroimunitária pós-esforço");
        pt.put("orthostatic intolerance", "intolerância ortostática");
        pt.put("orthostatic tachycardia", "taquicardia ortostática");
        pt.put("brain fog", "névoa cerebral");
        pt.put("glymphatic system", "sistema glifático");
        pt.put("glymphatic clearance", "depuração glifática");
        pt.put("glymphatic flow", "fluxo glifático");
        pt.put("aquaporin-4", "aquaporina-4");
        pt.put("astrocyte", "astrócito");
        pt.put("microglia", "microglia");
        pt.put("neuroinflammation", "neuroinflamação");
        pt.put("mast cell", "mastócito");
        pt.put("autoantibody", "autoanticorpo");
        pt.put("mitochondria", "mitocôndria");
        pt.put("mitochondrial dysfunction", "disfunção mitocondrial");
        pt.put("oxidative stress", "stress oxidativo");
        pt.put("reactive oxygen species", "espécies reativas de oxigénio");
        pt.put("norepinephrine", "noradrenalina");
        pt.put("HPA axis", "eixo hipotálamo-hipófise-suprarrenal");
        pt.put("vagus nerve", "nervo vago");
        pt.put("blood-brain barrier", "barreira hematoencefálica");
        pt.put("cerebrospinal fluid", "líquido cefalorraquidiano");
        pt.put("slow-wave sleep", "sono de ondas lentas");
        pt.put("sleep inertia", "inércia do sono");
        pt.put("alpha-delta sleep", "sono alfa-delta");
        pt.put("thalamus", "tálamo");
        pt.put("brainstem", "tronco cerebral");
        pt.put("basal ganglia", "gânglios da base");
        pt.put("cytokine", "citocina");
        pt.put("interleukin", "interleucina");
        pt.put("T cell", "linfócito T");
        pt.put("B cell", "linfócito B");
        pt.put("NK cell", "célula NK");
        pt.put("Epstein-Barr virus", "vírus de Epstein-Barr");
        pt.put("low-dose naltrexone", "naltrexona em doses baixas");
        pt.put("ivabradine", "ivabradina");
        pt.put("midodrine", "midodrina");
        pt.put("fludrocortisone", "fludrocortisona");
        pt.put("pyridostigmine", "piridostigmina");
        pt.put("modafinil", "modafinilo");
        pt.put("methylphenidate", "metilfenidato");
        pt.put("antihistamine", "anti-histamínico");
        pt.put("ketotifen", "quetotifeno");
        pt.put("cromolyn", "cromoglicato");
        pt.put("guanfacine", "guanfacina");
        pt.put("clonidine", "clonidina");
        pt.put("folate", "folato");
        pt.put("ferritin", "ferritina");
        pt.put("thyroid", "tiróide");
        pt.put("small fibre neuropathy", "neuropatia de fibras pequenas");
        pt.put("tilt table test", "teste de inclinação");
        pt.put("pupillometry", "pupilometria");
        pt.put("heart rate variability", "variabilidade da frequência cardíaca");
        pt.put("dysbiosis", "disbiose");
        pt.put("intestinal permeability", "permeabilidade intestinal");
        pt.put("hydrogen sulfide", "sulfureto de hidrogénio");
        pt.put("kynurenine", "quinurenina");
        pt.put("tryptophan", "triptofano");
        pt.put("glycolysis", "glicólise");
        pt.put("fatty acid oxidation", "oxidação de ácidos gordos");
        pt.put("lactate", "lactato");
        pt.put("pyruvate", "piruvato");
        pt.put("TCA cycle", "ciclo do ácido tricarboxílico");
        pt.put("complex I", "complexo I");
        pt.put("graded exercise therapy", "terapia de exercício gradual");
        pt.put("cognitive behavioural therapy", "terapia cognitivo-comportamental");
        pt.put("energy envelope", "envelope de energia");
        pt.put("spoon theory", "teoria das colheres");
        pt.put("crash", "crise");
        pt.put("flare", "exacerbação");
        pt.put("healthcare", "cuidados de saúde");
        pt.put("general practitioner", "médico de família");
        pt.put("hangover", "ressaca");
        pt.put("waste clearance", "depuração de resíduos");
        pt.put("mouse model", "modelo em ratinho");
        pt.put("mouse models", "modelos em ratinhos");
        pt.put("mice", "ratinhos");
        pt.put("rat model", "modelo em rata");
        pt.put("rat models", "modelos em ratas");
        pt.put("rats", "ratas");
        pt.put("disregulation", "desregulação");
        pt.put("dysregulation", "desregulação");
        pt.put("cell body", "corpo celular");
        pt.put("astrocytic endfeet", "pés astrocitários");
        pt.put("endfeet", "pés astrocitários");
        pt.put("basement membrane", "membrana basal");
        pt.put("perivascular basement membrane", "membrana basal perivascular");
        pt.put("fibrotic", "fibrótica");
        pt.put("tubes", "tubos");
        pt.put("plumbing", "tubagem");
        pt.put("ADHD", "PHDA");
        pt.put("attention-deficit/hyperactivity disorder", "perturbação de hiperatividade e défice de atenção (PHDA)");
        pt.put("inflammasome", "inflamassoma");
        pt.put("multi-pathway", "multivias");
        pt.put("cross-disease", "transversal entre doenças");
        pt.put("post-inflammatory", "pós-inflamatório");
        pt.put("immune system", "sistema imunitário");
        GLOSSARY.put("pt", pt);
    }

    static final Map<String, List<String[]>> POST_FIXES = new LinkedHashMap<>();
    static {
        List<String[]> es = new ArrayList<>();
        es.add(new String[]{"\\btestada\\b", "probada"});
        es.add(new String[]{"\\btestado\\b", "probado"});
        es.add(new String[]{"\\btestadas\\b", "probadas"});
        es.add(new String[]{"\\btestados\\b", "probados"});
        es.add(new String[]{"\\bdisregulación\\b", "desregulación"});
        es.add(new String[]{"\\bdesechos\\b", "residuos"});
        es.add(new String[]{"\\bdesecho\\b", "residuo"});
        es.add(new String[]{"\\bcomputadora\\b", "ordenador"});
        es.add(new String[]{"\\bcarro\\b", "coche"});
        es.add(new String[]{"\\bmanejar\\b", "conducir"});
        es.add(new String[]{"\\bahorita\\b", "ahora"});
        es.add(new String[]{"\\bustedes\\b", "vosotros"});
        es.add(new String[]{"\\bdeterioración\\b", "deterioro"});
        es.add(new String[]{"\\bcuerpo móvil\\b", "cuerpo celular"});
        es.add(new String[]{"\\bfibrotica\\b", "fibrótica"});
        es.add(new String[]{"\\bsus medicamentos\\b", "tus medicamentos"});
        es.add(new String[]{"\\bsu sueño\\b", "tu sueño"});
        es.add(new String[]{"\\bsu cerebro\\b", "tu cerebro"});
        es.add(new String[]{"\\bsu cuerpo\\b", "tu cuerpo"});
        es.add(new String[]{"\\bsu salud\\b", "tu salud"});
        es.add(new String[]{"\\bADHD\\b", "TDAH"});
        es.add(new String[]{"\\binflammasoma\\b", "inflamasoma"});
        es.add(new String[]{"\\bal carga\\b", "la carga"});
        es.add(new String[]{"\\bmulti-vía\\b", "multivía"});
        es.add(new String[]{"\\bLa TDAH\\b", "El TDAH"});
        es.add(new String[]{"\\bla TDAH\\b", "el TDAH"});
        POST_FIXES.put("es", es);

        List<String[]> pt = new ArrayList<>();
        pt.add(new String[]{"\\bequipe\\b", "equipa"});
        pt.add(new String[]{"\\btela\\b", "ecrã"});
        pt.add(new String[]{"\\bplanejamento\\b", "planeamento"});
        pt.add(new String[]{"\\bregistro\\b", "registo"});
        pt.add(new String[]{"\\bcontato\\b", "contacto"});
        pt.add(new String[]{"\\bfato\\b", "facto"});
        pt.add(new String[]{"\\bem um\\b", "num"});
        pt.add(new String[]{"\\bem uma\\b", "numa"});
        pt.add(new String[]{"\\bpesadez\\b", "peso"});
        pt.add(new String[]{"\\bintersticials\\b", "intersticiais"});
        pt.add(new String[]{"\\bastrocíticos\\b", "astrocitários"});
        pt.add(new String[]{"\\bcélulas imunes\\b", "células imunitárias"});
        pt.add(new String[]{"\\bchamadas de telefone\\b", "chamadas telefónicas"});
        pt.add(new String[]{"\\bcorpo telemóvel\\b", "corpo celular"});
        pt.add(new String[]{"\\bmembrana do basement\\b", "membrana basal"});
        pt.add(new String[]{"\\bfibrotica\\b", "fibrótica"});
        pt.add(new String[]{"\\bcrônic([oa]s?)\\b", "crónic\\1"});
        pt.add(new String[]{"\\bADHD\\b", "PHDA"});
        pt.add(new String[]{"\\binflamassoma\\b", "inflamassoma"});
        pt.add(new String[]{"\\bmulti-via\\b", "multivias"});
        POST_FIXES.put("pt", pt);
    }

    static final String SYSTEM_PROMPT = "You are a senior medical translator and editor. Translate from English into {language}.\n\n"
        + "Hard rules:\n"
        + "- Output only the translation. No preface, notes, or explanations.\n"
        + "- Preserve Markdown exactly: headings, lists, tables, bold/italic, block quotes, and blank-line structure.\n"
        + "- Keep every placeholder such as ⟦0⟧ exactly as written and in the same position.\n"
        + "- Do not translate author names, journal titles, citation keys, URLs, or standard abbreviations (ME/CFS, PEM, POTS, ATP, DNA, RNA, MRI).\n"
        + "- Keep numbers, units, dates, and statistical notation unchanged.\n"
        + "- Use precise, natural medical language for an intelligent patient and clinician audience. Do not simplify the science.\n"
        + "- Keep the source register and tone, including rhetorical questions and first-person passages.\n"
        + "- {instructions}\n";

    static final String USER_PROMPT = "Translate the following segments into {language}. Keep the segment markers <<<1>>>, <<<2>>>, ... exactly as they are and in order.\n\n"
        + "{segments}\n";

    // -----------------------------------------------------------------------
    // Markdown helpers
    // -----------------------------------------------------------------------

    static final Pattern DIV_FENCE = Pattern.compile(":::+.*", PYFLAGS);
    static final Pattern HR_RULE = Pattern.compile("(-{3,}|\\*{3,}|_{3,})", PYFLAGS);
    static final Pattern HTML_START = Pattern.compile("</?[A-Za-z][^>]*>", PYFLAGS);
    static final Pattern TABLE_SEP = Pattern.compile("^\\s*\\|?[\\s:|-]+\\|?\\s*$", PYFLAGS);
    static final Pattern CITE_RE = Pattern.compile("\\[[^\\]]*@[^\\]]+\\]", PYFLAGS);

    static boolean isProtected(String block) {
        String s = pyStrip(block);
        if (s.isEmpty()) return true;
        if (s.startsWith("```") || s.startsWith("~~~")) return true;
        if (s.startsWith("$$")) return true;
        if (DIV_FENCE.matcher(s).matches() && !s.contains("\n")) return true;
        if (HR_RULE.matcher(s).matches()) return true;
        if (s.startsWith("<!--")) return true;
        if (HTML_START.matcher(s).lookingAt() && !s.contains("\n")) return true;
        return false;
    }

    static boolean isTable(String block) {
        List<String> lines = splitLines(pyStrip(block));
        if (lines.size() < 2) return false;
        if (!pyLstrip(lines.get(0)).startsWith("|")) return false;
        return TABLE_SEP.matcher(lines.get(1)).lookingAt();
    }

    static String pyLstrip(String s) {
        int start = 0;
        while (start < s.length()) {
            int cp = s.codePointAt(start);
            if (!isPySpace(cp)) break;
            start += Character.charCount(cp);
        }
        return s.substring(start);
    }

    static String replaceWithFunction(Pattern p, String text, Function<Matcher, String> fn) {
        Matcher m = p.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(fn.apply(m)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static String maskText(String text, boolean wholeLinks, List<String> storeOut) {
        List<String> store = new ArrayList<>();
        if (wholeLinks) {
            text = replaceWithFunction(
                Pattern.compile("!\\[[^\\]]*\\]\\([^)]+\\)", PYFLAGS), text,
                m -> addStore(store, m.group(0)));
            text = replaceWithFunction(
                Pattern.compile("(?<!!)\\[(?:[^\\[\\]]|\\[[^\\]]*\\])*\\]\\([^)]+\\)", PYFLAGS), text,
                m -> addStore(store, m.group(0)));
        } else {
            text = replaceWithFunction(
                Pattern.compile("(!\\[[^\\]]*\\]\\()([^)]+)(\\))", PYFLAGS), text,
                m -> m.group(1) + addStore(store, m.group(2)) + m.group(3));
            text = replaceWithFunction(
                Pattern.compile("(?<!!)(\\[(?:[^\\[\\]]|\\[[^\\]]*\\])\\]\\()([^)]+)(\\))", PYFLAGS), text,
                m -> m.group(1) + addStore(store, m.group(2)) + m.group(3));
        }
        text = replaceWithFunction(CITE_RE, text, m -> addStore(store, m.group(0)));
        text = replaceWithFunction(
            Pattern.compile("@(?:sec|fig|tbl|eq)-[A-Za-z0-9:_-]+", PYFLAGS), text,
            m -> addStore(store, m.group(0)));
        text = replaceWithFunction(
            Pattern.compile("`[^`\\n]+`", PYFLAGS), text, m -> addStore(store, m.group(0)));
        text = replaceWithFunction(
            Pattern.compile("\\$[^$\\n]+\\$", PYFLAGS), text, m -> addStore(store, m.group(0)));
        text = replaceWithFunction(
            Pattern.compile("https?://[^\\s)\\]>]+", PYFLAGS), text, m -> addStore(store, m.group(0)));
        text = replaceWithFunction(
            Pattern.compile("<[^>]+>", PYFLAGS), text, m -> addStore(store, m.group(0)));
        text = replaceWithFunction(
            Pattern.compile("\\{[.#][^}\\n]*\\}", PYFLAGS), text, m -> addStore(store, m.group(0)));
        if (storeOut != null) storeOut.addAll(store);
        return text;
    }

    static String addStore(List<String> store, String value) {
        store.add(value);
        return "⟦" + (store.size() - 1) + "⟧";
    }

    static final class RestoreResult {
        final String text;
        final boolean complete;
        RestoreResult(String text, boolean complete) { this.text = text; this.complete = complete; }
    }

    static RestoreResult restoreText(String text, List<String> store) {
        Set<Integer> remaining = new LinkedHashSet<>();
        for (int i = 0; i < store.size(); i++) remaining.add(i);
        for (int index = 0; index < store.size(); index++) {
            String token = "⟦" + index + "⟧";
            if (text.contains(token)) {
                text = text.replace(token, store.get(index));
                remaining.remove(index);
            }
        }
        return new RestoreResult(text, remaining.isEmpty());
    }

    static List<Integer> placeholdersMissing(String text) {
        List<Integer> out = new ArrayList<>();
        Matcher m = Pattern.compile("⟦(\\d+)⟧", PYFLAGS).matcher(text);
        while (m.find()) out.add(Integer.parseInt(m.group(1)));
        return out;
    }

    static String glossaryHint(String text, String lang) {
        String lower = pyLower(text);
        List<String> hits = new ArrayList<>();
        for (Map.Entry<String, String> e : GLOSSARY.get(lang).entrySet()) {
            if (lower.contains(pyLower(e.getKey()))) {
                hits.add(e.getKey() + " → " + e.getValue());
            }
        }
        if (hits.isEmpty()) return "";
        return "Required terminology:\n- " + String.join("\n- ", hits.subList(0, Math.min(24, hits.size())));
    }

    static String postFix(String text, String lang) {
        Pattern gly = Pattern.compile("\\bgl(?!if)\\w{0,6}[áa]tic([oa]s?)\\b", PYI);
        text = replaceWithFunction(gly, text, m -> {
            String suffix = m.group(1);
            String value = "glifátic" + suffix;
            int first = m.group(0).codePointAt(0);
            if (Character.isUpperCase(first)) {
                return pyUpper(cpSlice(value, 0, 1)) + cpSlice(value, 1, value.codePointCount(0, value.length()));
            }
            return value;
        });
        for (String[] pair : POST_FIXES.get(lang)) {
            Pattern p = Pattern.compile(pair[0], PYIS);
            String repl = pair[1].replace("\\1", "$1").replace("\\2", "$2").replace("\\3", "$3");
            text = p.matcher(text).replaceAll(repl);
        }
        return text;
    }

    static List<String> splitMarkdownBlocks(String body) {
        List<String> blocks = new ArrayList<>();
        List<String> current = new ArrayList<>();
        String fence = null;
        boolean mathFence = false;
        for (String line : splitLines(body)) {
            String stripped = pyStrip(line);
            if (stripped.isEmpty() && fence == null && !mathFence) {
                if (!current.isEmpty()) {
                    blocks.add(String.join("\n", current));
                    current.clear();
                }
                continue;
            }
            if (fence == null && !mathFence && stripped.startsWith(":::")) {
                if (!current.isEmpty()) {
                    blocks.add(String.join("\n", current));
                    current.clear();
                }
                blocks.add(line);
                continue;
            }
            current.add(line);
            if (stripped.startsWith("```") || stripped.startsWith("~~~")) {
                String marker = cpSlice(stripped, 0, 3);
                if (fence == null) fence = marker;
                else if (stripped.startsWith(fence)) fence = null;
            } else if (stripped.equals("$$")) {
                mathFence = !mathFence;
            }
        }
        if (!current.isEmpty()) blocks.add(String.join("\n", current));
        return blocks;
    }

    static boolean tableRowOk(String source, String output) {
        List<String> src = new ArrayList<>();
        for (String line : splitLines(pyStrip(source))) if (!pyStrip(line).isEmpty()) src.add(line);
        List<String> out = new ArrayList<>();
        for (String line : splitLines(pyStrip(output))) if (!pyStrip(line).isEmpty()) out.add(line);
        if (src.size() != out.size()) return false;
        for (int i = 0; i < src.size(); i++) {
            String s = src.get(i), o = out.get(i);
            if (TABLE_SEP.matcher(s).lookingAt()) {
                if (!TABLE_SEP.matcher(o).lookingAt()) return false;
            } else if (countChar(s, '|') != countChar(o, '|')) return false;
        }
        return true;
    }

    static boolean listShapeOk(String source, String output) {
        List<String> src = new ArrayList<>();
        for (String line : splitLines(source)) if (!pyStrip(line).isEmpty()) src.add(line);
        List<String> out = new ArrayList<>();
        for (String line : splitLines(output)) if (!pyStrip(line).isEmpty()) out.add(line);
        if (src.size() != out.size()) return false;
        Pattern marker = Pattern.compile("^\\s*([-*+]|\\d+[.)])\\s+", PYFLAGS);
        for (int i = 0; i < src.size(); i++) {
            Matcher m = marker.matcher(src.get(i));
            if (m.find()) {
                Pattern o = Pattern.compile("^\\s*" + Pattern.quote(m.group(1)) + "\\s+", PYFLAGS);
                if (!o.matcher(out.get(i)).find()) return false;
            }
        }
        return true;
    }

    static boolean looksUntranslated(String source, String output, String lang) {
        if (pySplitWords(source).size() < 8) return false;
        if (pyStrip(source).equals(pyStrip(output))) return true;
        Set<String> common = Set.of("the", "and", "that", "with", "from", "this", "which", "have", "not");
        Set<String> outWords = wordSet(output);
        Set<String> srcWords = wordSet(source);
        int overlap = 0;
        for (String w : common) if (outWords.contains(w) && srcWords.contains(w)) overlap++;
        return overlap >= 4 && pySplitWords(output).size() > 0.9 * pySplitWords(source).size();
    }

    static Set<String> wordSet(String text) {
        Set<String> out = new LinkedHashSet<>();
        Matcher m = Pattern.compile("[A-Za-z]+", PYFLAGS).matcher(text);
        while (m.find()) out.add(pyLower(m.group(0)));
        return out;
    }

    static int countChar(String s, char c) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == c) n++;
        return n;
    }

    // -----------------------------------------------------------------------
    // Minimal YAML scalar handling (PyYAML optional fallback in the original)
    // -----------------------------------------------------------------------

    static Map<String, Object> parseYamlTop(String front) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (String line : splitLines(front)) {
            if (line.isEmpty() || Character.isWhitespace(line.charAt(0))) continue;
            Matcher m = Pattern.compile("^([A-Za-z0-9_-]+):(.*)$", PYFLAGS).matcher(line);
            if (!m.matches()) continue;
            String key = m.group(1);
            String rest = m.group(2);
            Object val;
            try {
                val = parseYamlScalar(rest);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            out.put(key, val);
        }
        return out;
    }

    static Object parseYamlScalar(String rest) {
        String s = pyLstrip(rest);
        if (s.isEmpty()) return null;
        char c0 = s.charAt(0);
        if (c0 == '"') {
            StringBuilder sb = new StringBuilder();
            int i = 1;
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\' && i < s.length()) {
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n' -> sb.append('\n');
                        case 't' -> sb.append('\t');
                        case 'r' -> sb.append('\r');
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case '0' -> sb.append('\0');
                        case 'a' -> sb.append('\u0007');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'v' -> sb.append('\u000b');
                        case 'e' -> sb.append('\u001b');
                        case ' ' -> sb.append(' ');
                        case 'x' -> {
                            if (i + 2 <= s.length()) { sb.append((char) Integer.parseInt(s.substring(i, i + 2), 16)); i += 2; }
                        }
                        case 'u' -> {
                            if (i + 4 <= s.length()) { sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                        }
                        case 'U' -> {
                            if (i + 8 <= s.length()) {
                                int cp = Integer.parseInt(s.substring(i, i + 8), 16);
                                sb.appendCodePoint(cp);
                                i += 8;
                            }
                        }
                        default -> sb.append(e);
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }
        if (c0 == '\'') {
            StringBuilder sb = new StringBuilder();
            int i = 1;
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '\'') {
                    if (i < s.length() && s.charAt(i) == '\'') {
                        sb.append('\'');
                        i++;
                    } else {
                        return sb.toString();
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }
        // plain scalar
        int hash = s.indexOf(" #");
        if (hash >= 0) s = pyRstrip(s.substring(0, hash));
        s = pyRstrip(s);
        if (s.isEmpty() || s.equals("null") || s.equals("Null") || s.equals("NULL") || s.equals("~")) return null;
        if (s.equals("true") || s.equals("True") || s.equals("TRUE")) return Boolean.TRUE;
        if (s.equals("false") || s.equals("False") || s.equals("FALSE")) return Boolean.FALSE;
        if (s.matches("[-+]?[0-9]+")) {
            try { return Long.parseLong(s); } catch (NumberFormatException ignored) { return s; }
        }
        if (s.matches("[-+]?(?:[0-9]+\\.[0-9]*|\\.[0-9]+)(?:[eE][-+]?[0-9]+)?")) {
            try { return Double.parseDouble(s); } catch (NumberFormatException ignored) { return s; }
        }
        return s;
    }

    static Object yamlField(String front, String key) {
        try {
            Map<String, Object> m = parseYamlTop(front);
            return m.get(key);
        } catch (Exception e) {
            return null;
        }
    }

    // -----------------------------------------------------------------------
    // Model client
    // -----------------------------------------------------------------------

    static class TranslationError extends RuntimeException {
        TranslationError(String m) { super(m); }
        TranslationError(String m, Throwable t) { super(m, t); }
    }

    static class ModelConfig {
        String baseUrl;
        String apiKey;
        String model;
        double temperature = 0.15;
        double topP = 0.9;
        double repeatPenalty = 1.05;
        int timeout = 240;
        int maxRetries = 3;

        ModelConfig(String baseUrl, String apiKey, String model) {
            this.baseUrl = baseUrl; this.apiKey = apiKey; this.model = model;
        }
        ModelConfig(String baseUrl, String apiKey, String model, int timeout, int maxRetries) {
            this(baseUrl, apiKey, model);
            this.timeout = timeout;
            this.maxRetries = maxRetries;
        }
    }

    static class ModelClient {
        final ModelConfig config;
        final HttpClient http;

        ModelClient(ModelConfig config) {
            this.config = config;
            this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(Math.max(1, config.timeout))).build();
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> _post(Map<String, Object> payload) {
            String data = jsonDumps(payload, true, -1);
            HttpRequest.Builder rb = HttpRequest.newBuilder()
                .uri(URI.create(config.baseUrl.replaceAll("/+$", "") + "/v1/chat/completions"))
                .timeout(Duration.ofSeconds(config.timeout))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(data, StandardCharsets.UTF_8));
            if (config.apiKey != null && !config.apiKey.isEmpty()) {
                rb.header("Authorization", "Bearer " + config.apiKey);
            }
            try {
                HttpResponse<String> resp = http.send(rb.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                    throw new IOException("HTTP Error " + resp.statusCode() + ": " + resp.body());
                }
                Object parsed = jsonParse(resp.body());
                if (!(parsed instanceof Map<?, ?>)) throw new IOException("invalid JSON response");
                return (Map<String, Object>) parsed;
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }

        @SuppressWarnings("unchecked")
        String complete(String system, String user, int maxTokens, Map<String, Object> extra, String prefill) {
            List<Object> messages = new ArrayList<>();
            Map<String, Object> sys = new LinkedHashMap<>();
            sys.put("role", "system");
            sys.put("content", system);
            messages.add(sys);
            Map<String, Object> usr = new LinkedHashMap<>();
            usr.put("role", "user");
            usr.put("content", user);
            messages.add(usr);
            if (prefill != null && !prefill.isEmpty()) {
                Map<String, Object> asst = new LinkedHashMap<>();
                asst.put("role", "assistant");
                asst.put("content", prefill);
                messages.add(asst);
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", config.model);
            payload.put("messages", messages);
            payload.put("temperature", config.temperature);
            payload.put("top_p", config.topP);
            payload.put("repeat_penalty", config.repeatPenalty);
            payload.put("max_tokens", (long) maxTokens);
            payload.put("stream", false);
            if (extra != null) payload.putAll(extra);
            String lastError = null;
            for (int attempt = 0; attempt < config.maxRetries; attempt++) {
                try {
                    Map<String, Object> result = _post(payload);
                    List<Object> choices = (List<Object>) result.get("choices");
                    Map<String, Object> choice = (Map<String, Object>) choices.get(0);
                    Map<String, Object> message = (Map<String, Object>) choice.get("message");
                    Object contentObj = message.get("content");
                    String content = contentObj == null ? "" : pyStrip(String.valueOf(contentObj));
                    if ("length".equals(choice.get("finish_reason"))) {
                        throw new TranslationError("response truncated (finish_reason=length)");
                    }
                    if (content.isEmpty()) throw new TranslationError("empty response");
                    return content;
                } catch (Exception exc) {
                    lastError = exc.getMessage() != null ? exc.getMessage() : exc.toString();
                    try {
                        Thread.sleep((long) (1500L * (attempt + 1)));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
            throw new TranslationError("model request failed: " + lastError);
        }

        boolean healthy() {
            HttpRequest.Builder rb = HttpRequest.newBuilder()
                .uri(URI.create(config.baseUrl.replaceAll("/+$", "") + "/v1/models"))
                .timeout(Duration.ofSeconds(5))
                .GET();
            if (config.apiKey != null && !config.apiKey.isEmpty()) {
                rb.header("Authorization", "Bearer " + config.apiKey);
            }
            try {
                HttpResponse<String> resp = http.send(rb.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                return resp.statusCode() == 200;
            } catch (Exception e) {
                return false;
            }
        }
    }

    static boolean waitForServer(String baseUrl, String apiKey, String model, int seconds) {
        long deadline = System.nanoTime() + seconds * 1_000_000_000L;
        while (System.nanoTime() < deadline) {
            if (new ModelClient(new ModelConfig(baseUrl, apiKey, model, 5, 3)).healthy()) return true;
            try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return false; }
        }
        return false;
    }

    // -----------------------------------------------------------------------
    // Local server
    // -----------------------------------------------------------------------

    static class LocalServer {
        final String model, variant;
        volatile int port;
        final int context, parallel;
        volatile Process process;
        volatile String apiKey;
        final CountDownLatch ready = new CountDownLatch(1);
        final List<String> lines = Collections.synchronizedList(new ArrayList<>());
        final Path logPath = Paths.get(System.getProperty("java.io.tmpdir")).resolve("mecfs-translate-server.log");

        LocalServer(String model, String variant, int port, int context, int parallel) {
            this.model = model; this.variant = variant; this.port = port;
            this.context = context; this.parallel = parallel;
        }

        String baseUrl() {
            return "http://127.0.0.1:" + port;
        }

        void reader() {
            Process p = process;
            if (p == null) return;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8));
                 BufferedWriter log = Files.newBufferedWriter(logPath, StandardCharsets.UTF_8,
                     StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
                String line;
                Pattern urlPat = Pattern.compile("https?://127\\.0\\.0\\.1:(\\d+)", PYFLAGS);
                Pattern keyPat = Pattern.compile("API Key:\\s+(sk-[A-Za-z0-9_-]+)", PYFLAGS);
                while ((line = br.readLine()) != null) {
                    log.write(line);
                    log.write("\n");
                    log.flush();
                    lines.add(pyRstrip(line));
                    Matcher m = urlPat.matcher(line);
                    if (m.find()) port = Integer.parseInt(m.group(1));
                    m = keyPat.matcher(line);
                    if (m.find()) {
                        apiKey = m.group(1);
                        ready.countDown();
                    }
                }
            } catch (IOException ignored) {
            }
        }

        void start() {
            List<String> cmd = new ArrayList<>(Arrays.asList(
                "unsloth", "studio", "run",
                "--model", model,
                "--gguf-variant", variant,
                "--api-only",
                "--host", "127.0.0.1",
                "--port", String.valueOf(port),
                "--parallel", String.valueOf(parallel),
                "-c", String.valueOf(context),
                "--no-cloudflare",
                "--silent"));
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            pb.environment().putIfAbsent("HF_HUB_DISABLE_PROGRESS_BARS", "1");
            try {
                process = pb.start();
            } catch (IOException e) {
                throw new TranslationError("failed to start server: " + e.getMessage());
            }
            Thread t = new Thread(this::reader, "local-server-reader");
            t.setDaemon(true);
            t.start();
            long deadline = System.nanoTime() + 420L * 1_000_000_000L;
            while (System.nanoTime() < deadline) {
                if (ready.getCount() == 0 && apiKey != null) {
                    ModelClient client = new ModelClient(new ModelConfig(baseUrl(), apiKey, model, 10, 3));
                    if (client.healthy()) return;
                }
                Process p = process;
                if (p != null && !p.isAlive()) {
                    int code = p.exitValue();
                    String tail;
                    synchronized (lines) {
                        int from = Math.max(0, lines.size() - 20);
                        tail = String.join("\n", lines.subList(from, lines.size()));
                    }
                    throw new TranslationError("unsloth studio exited early (code " + code + ").\n" + tail
                        + "\nSee " + logPath);
                }
                try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
            }
            throw new TranslationError("model server did not become ready within 7 minutes. See " + logPath);
        }

        void stop() {
            Process p = process;
            if (p == null || !p.isAlive()) return;
            try {
                List<ProcessHandle> descendants = new ArrayList<>();
                p.descendants().forEach(descendants::add);
                for (ProcessHandle h : descendants) h.destroy();
                p.destroy();
                if (!p.waitFor(20, TimeUnit.SECONDS)) {
                    for (ProcessHandle h : descendants) { try { h.destroyForcibly(); } catch (Exception ignored) {} }
                    p.destroyForcibly();
                }
            } catch (Exception ignored) {
                try { p.destroyForcibly(); } catch (Exception ignored2) {}
            }
        }
    }

    // -----------------------------------------------------------------------
    // Translator
    // -----------------------------------------------------------------------

    static class BlogTranslator {
        final ModelClient client;
        final String lang;
        final LangConfig config;
        final int maxWords;
        int requests = 0;
        String context = "";
        final Object lock = new Object();

        BlogTranslator(ModelClient client, String lang, int maxWords) {
            this.client = client;
            this.lang = lang;
            this.config = LANGUAGES.get(lang);
            this.maxWords = maxWords;
        }

        List<String> translateSegments(List<String> segments, String context, boolean mask, boolean wholeLinks) {
            List<String> masked = new ArrayList<>();
            List<List<String>> stores = new ArrayList<>();
            for (String segment : segments) {
                if (mask) {
                    List<String> store = new ArrayList<>();
                    masked.add(maskText(segment, wholeLinks, store));
                    stores.add(store);
                } else {
                    masked.add(segment);
                    stores.add(new ArrayList<>());
                }
            }
            String hint = glossaryHint(String.join("\n", segments) + " " + context, lang);
            String system = SYSTEM_PROMPT.replace("{language}", config.name).replace("{instructions}", config.instructions);
            String background = !context.isEmpty() ? context : this.context;
            if (!background.isEmpty()) {
                system += "\nDocument context for terminology and tone (do not translate or repeat it):\n"
                    + cpSlice(pyStrip(background), 0, 600) + "\n";
            }
            if (!hint.isEmpty()) system += "\n" + hint + "\n";
            List<String> bodyParts = new ArrayList<>();
            for (int i = 0; i < masked.size(); i++) {
                bodyParts.add("<<<" + (i + 1) + ">>>\n" + masked.get(i));
            }
            String body = String.join("\n\n", bodyParts);
            String user = USER_PROMPT.replace("{language}", config.name).replace("{segments}", body);
            int words = 0;
            for (String s : masked) words += pySplitWords(s).size();
            int maxTokens = Math.min(4096, Math.max(256, (int) (words * 3.4) + 128));
            String output = client.complete(system, user, maxTokens, null, null);
            synchronized (lock) { requests++; }

            Pattern marker = Pattern.compile("<<<\\s*(\\d+)\\s*>>>", PYFLAGS);
            List<int[]> spans = new ArrayList<>();
            Matcher m2 = marker.matcher(output);
            while (m2.find()) spans.add(new int[]{m2.start(), m2.end()});
            if (spans.size() != segments.size()) {
                throw new TranslationError("expected " + segments.size() + " segment markers, got " + spans.size());
            }
            List<String> translated = new ArrayList<>();
            for (int index = 0; index < spans.size(); index++) {
                int start = spans.get(index)[1];
                int end = index + 1 < spans.size() ? spans.get(index + 1)[0] : output.length();
                String value = pyStrip(output.substring(start, end));
                if (mask) {
                    RestoreResult rr = restoreText(value, stores.get(index));
                    value = rr.text;
                    if (!rr.complete) {
                        throw new TranslationError("placeholder lost in segment " + (index + 1) + ": "
                            + pyRepr(placeholdersMissing(value)));
                    }
                }
                translated.add(value);
            }
            return translated;
        }

        String _single(String segment, String context, int attempts) {
            String last = null;
            for (int attempt = 0; attempt < attempts; attempt++) {
                try {
                    String value = translateSegments(List.of(segment), context, true, false).get(0);
                    value = postFix(value, lang);
                    if (looksUntranslated(segment, value, lang) && attempt < attempts - 1) {
                        throw new TranslationError("output looks untranslated");
                    }
                    if (countSub(segment, "](") != countSub(value, "](")) {
                        throw new TranslationError("link count changed");
                    }
                    if (value.isEmpty()) throw new TranslationError("empty translation");
                    return value;
                } catch (Exception exc) {
                    last = exc.getMessage() != null ? exc.getMessage() : exc.toString();
                    try { Thread.sleep((long) (1000L * (attempt + 1))); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            }
            for (int attempt = 0; attempt < 2; attempt++) {
                try {
                    String value = translateSegments(List.of(segment), context, true, true).get(0);
                    value = postFix(value, lang);
                    if (countSub(segment, "](") == countSub(value, "](") && !value.isEmpty()) return value;
                } catch (Exception exc) {
                    last = exc.getMessage() != null ? exc.getMessage() : exc.toString();
                }
                try { Thread.sleep((long) (1000L * (attempt + 1))); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
            List<String> citations = new ArrayList<>();
            Matcher cm = CITE_RE.matcher(segment);
            while (cm.find()) citations.add(cm.group(0));
            for (int attempt = 0; attempt < 3; attempt++) {
                try {
                    String value = translateSegments(List.of(segment), context, false, false).get(0);
                    value = postFix(value, lang);
                    boolean all = true;
                    for (String c : citations) if (!value.contains(c)) { all = false; break; }
                    if (all && !value.isEmpty()) return value;
                } catch (Exception exc) {
                    last = exc.getMessage() != null ? exc.getMessage() : exc.toString();
                }
                try { Thread.sleep((long) (1000L * (attempt + 1))); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
            throw new TranslationError("segment failed after " + attempts + " attempts: " + last);
        }

        static int countSub(String s, String sub) {
            int n = 0, i = 0;
            while ((i = s.indexOf(sub, i)) >= 0) { n++; i += sub.length(); }
            return n;
        }

        List<String> translateBlocks(List<String> blocks) {
            if (blocks.isEmpty()) return new ArrayList<>();
            try {
                List<String> values = translateSegments(blocks, "", true, false);
                List<String> result = new ArrayList<>();
                for (int i = 0; i < blocks.size(); i++) {
                    String source = blocks.get(i);
                    String value = postFix(values.get(i), lang);
                    if (isTable(source) && !tableRowOk(source, value)) {
                        throw new TranslationError("table structure changed");
                    }
                    Pattern listPat = Pattern.compile("^\\s*([-*+]|\\d+[.)])\\s+", PYMI);
                    if (listPat.matcher(source).find() && !listShapeOk(source, value)) {
                        throw new TranslationError("list structure changed");
                    }
                    Pattern headPat = Pattern.compile("^\\s*#{1,6}\\s+", PYMI);
                    if (countMatches(headPat, source) != countMatches(headPat, value)) {
                        throw new TranslationError("heading structure changed");
                    }
                    if (countSub(source, "](") != countSub(value, "](")) {
                        throw new TranslationError("link structure changed");
                    }
                    result.add(value);
                }
                return result;
            } catch (Exception exc) {
                if (blocks.size() == 1) {
                    return new ArrayList<>(List.of(_single(blocks.get(0), "", 4)));
                }
                int middle = blocks.size() / 2;
                List<String> out = new ArrayList<>();
                out.addAll(translateBlocks(new ArrayList<>(blocks.subList(0, middle))));
                out.addAll(translateBlocks(new ArrayList<>(blocks.subList(middle, blocks.size()))));
                return out;
            }
        }

        static int countMatches(Pattern p, String s) {
            Matcher m = p.matcher(s);
            int n = 0;
            while (m.find()) n++;
            return n;
        }

        String translateFrontMatter(String front, Object title) {
            Object description = yamlField(front, "description");
            List<String> lines = splitLines(front);
            List<String> output = new ArrayList<>();
            boolean hasLang = false;
            Pattern keyPat = Pattern.compile("^(title|description):", PYFLAGS);
            for (String line : lines) {
                String stripped = pyStrip(line);
                if (stripped.startsWith("lang:")) {
                    hasLang = true;
                    output.add("lang: " + lang);
                    continue;
                }
                if (keyPat.matcher(stripped).find()) {
                    String key = stripped.split(":", 2)[0];
                    Object value;
                    boolean parseOk = true;
                    try {
                        value = parseYamlScalar(stripped.split(":", 2)[1]);
                    } catch (Exception e) {
                        parseOk = false;
                        value = null;
                    }
                    if (!parseOk) {
                        // fallback path of the original when yaml is absent or parsing fails
                        String rest = stripped.split(":", 2)[1];
                        String s = pyStrip(rest);
                        s = stripChar(s, '"');
                        s = stripChar(s, '\'');
                        value = s;
                    }
                    if (!(value instanceof String)) {
                        output.add(line);
                        continue;
                    }
                    String strValue = (String) value;
                    String context = "";
                    if (key.equals("title")) {
                        if (description instanceof String) context = (String) description;
                    } else {
                        if (title instanceof String) context = (String) title;
                    }
                    String translated = _single(strValue, context, 4);
                    translated = pyStrip(translated.replace("\n", " "));
                    if (translated.startsWith("\"") && translated.endsWith("\"")) {
                        translated = translated.length() >= 2 ? translated.substring(1, translated.length() - 1) : "";
                    }
                    output.add(key + ": " + jsonString(translated, false));
                    continue;
                }
                output.add(line);
            }
            if (!hasLang) output.add("lang: " + lang);
            return String.join("\n", output);
        }

        static String stripChar(String s, char c) {
            int start = 0, end = s.length();
            while (start < end && s.charAt(start) == c) start++;
            while (end > start && s.charAt(end - 1) == c) end--;
            return s.substring(start, end);
        }

        String translateDocument(String text) {
            Pattern frontPat = Pattern.compile("\\A---\\r?\\n(.*?)\\r?\\n---\\r?\\n?", PYIS);
            Matcher match = frontPat.matcher(text);
            if (!match.find()) throw new TranslationError("missing YAML front matter");
            String front = match.group(1);
            String body = text.substring(match.end());

            Object title = yamlField(front, "title");
            if (title instanceof String) this.context = (String) title;
            String translatedFront = translateFrontMatter(front, title);

            List<String> blocks = splitMarkdownBlocks(body);
            List<String> outputBlocks = new ArrayList<>();

            RunState state = new RunState();

            for (int index = 0; index < blocks.size(); index++) {
                String block = blocks.get(index);
                outputBlocks.add(block);
                if (pyStrip(block).isEmpty() || isProtected(block)) {
                    flushBlocks(state, outputBlocks);
                    continue;
                }
                int words = pySplitWords(block).size();
                if (words > maxWords && !isTable(block)) {
                    flushBlocks(state, outputBlocks);
                    List<String> sentences = pyReSplit(Pattern.compile("(?<=[.!?])\\s+", PYFLAGS), block);
                    List<String> pieces = new ArrayList<>();
                    String current = "";
                    for (String sentence : sentences) {
                        if (!current.isEmpty() && pySplitWords(current + " " + sentence).size() > maxWords) {
                            pieces.add(current);
                            current = sentence;
                        } else {
                            current = pyStrip(current + " " + sentence);
                        }
                    }
                    if (!current.isEmpty()) pieces.add(current);
                    outputBlocks.set(index, String.join(" ", translateBlocks(pieces)));
                    continue;
                }
                state.run.add(block);
                state.indices.add(index);
                int runWords = 0;
                for (String item : state.run) runWords += pySplitWords(item).size();
                if (runWords >= maxWords) flushBlocks(state, outputBlocks);
            }
            flushBlocks(state, outputBlocks);

            List<String> kept = new ArrayList<>();
            for (String block : outputBlocks) if (!pyStrip(block).isEmpty()) kept.add(block);
            String translatedBody = String.join("\n\n", kept);
            return "---\n" + translatedFront + "\n---\n\n" + pyStrip(translatedBody) + "\n";
        }

        static class RunState {
            List<String> run = new ArrayList<>();
            List<Integer> indices = new ArrayList<>();
        }

        void flushBlocks(RunState state, List<String> outputBlocks) {
            if (state.run.isEmpty()) return;
            List<String> translated = translateBlocks(state.run);
            int n = Math.min(state.indices.size(), translated.size());
            for (int i = 0; i < n; i++) {
                outputBlocks.set(state.indices.get(i), translated.get(i));
            }
            state.run = new ArrayList<>();
            state.indices = new ArrayList<>();
        }
    }

    static List<String> pyReSplit(Pattern p, String text) {
        Matcher m = p.matcher(text);
        List<String> out = new ArrayList<>();
        int last = 0;
        while (m.find()) {
            out.add(text.substring(last, m.start()));
            last = m.end();
        }
        out.add(text.substring(last));
        return out;
    }

    // -----------------------------------------------------------------------
    // Validation and orchestration
    // -----------------------------------------------------------------------

    static List<String> validateDocument(String source, String output) {
        List<String> warnings = new ArrayList<>();
        String[][] checks = {
            {"citations", "\\[[^\\]]*@[^\\]]+\\]"},
            {"headings", "^#{1,6}\\s+"},
            {"links", "\\]\\("},
            {"table delimiters", "^\\|[ :|-]+\\|$"},
            {"horizontal rules", "^---$"},
            {"display math", "\\$\\$"},
            {"code fences", "^```"}
        };
        for (String[] c : checks) {
            int left = BlogTranslator.countMatches(Pattern.compile(c[1], PYM), source);
            int right = BlogTranslator.countMatches(Pattern.compile(c[1], PYM), output);
            if (left != right) warnings.add(c[0] + ": source=" + left + " output=" + right);
        }
        int sourceWords = pySplitWords(source).size();
        int outputWords = pySplitWords(output).size();
        if (sourceWords != 0) {
            double ratio = (double) outputWords / sourceWords;
            if (!(0.65 <= ratio && ratio <= 1.75)) {
                warnings.add("word ratio " + formatFixed2(ratio) + " (" + sourceWords + " -> " + outputWords + ")");
            }
        }
        return warnings;
    }

    static String formatFixed2(double x) {
        return new BigDecimal(x).setScale(2, RoundingMode.HALF_EVEN).toPlainString();
    }

    static void atomicWrite(Path path, String content) {
        try {
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            String name = path.getFileName().toString();
            int dot = name.lastIndexOf('.');
            String tmpName = (dot >= 0 ? name.substring(0, dot) : name) + (dot >= 0 ? name.substring(dot) : "")
                + ".tmp";
            Path temporary = path.resolveSibling(tmpName);
            Files.writeString(temporary, content, StandardCharsets.UTF_8);
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static List<Path> iterPosts(String only) {
        List<Path> posts = new ArrayList<>();
        if (Files.isDirectory(EN_POSTS)) {
            try (Stream<Path> st = Files.walk(EN_POSTS)) {
                st.filter(p -> p.getFileName().toString().equals("index.qmd")).forEach(posts::add);
            } catch (IOException ignored) {
            }
        }
        posts.sort(translate_blog::comparePaths);
        if (only != null && !only.isEmpty()) {
            List<String> patterns = new ArrayList<>();
            for (String item : only.split(",")) {
                String t = pyStrip(item);
                if (!t.isEmpty()) patterns.add(t);
            }
            List<Path> filtered = new ArrayList<>();
            for (Path p : posts) {
                String abs = p.toString();
                String rel = EN_POSTS.relativize(p).toString();
                boolean ok = false;
                for (String pat : patterns) {
                    if (fnmatch(abs, pat) || fnmatch(rel, pat) || abs.contains(pat)) { ok = true; break; }
                }
                if (ok) filtered.add(p);
            }
            posts = filtered;
        }
        return posts;
    }

    static int comparePaths(Path a, Path b) {
        java.util.Iterator<Path> ia = a.iterator();
        java.util.Iterator<Path> ib = b.iterator();
        while (ia.hasNext() && ib.hasNext()) {
            int c = ia.next().toString().compareTo(ib.next().toString());
            if (c != 0) return c;
        }
        return Boolean.compare(ia.hasNext(), ib.hasNext());
    }

    static boolean fnmatch(String name, String pat) {
        return fnmAux(name, 0, pat, 0);
    }

    static boolean fnmAux(String s, int si, String p, int pi) {
        while (pi < p.length()) {
            char c = p.charAt(pi);
            if (c == '*') {
                while (pi < p.length() && p.charAt(pi) == '*') pi++;
                if (pi == p.length()) return true;
                for (int k = si; k <= s.length(); k++) {
                    if (fnmAux(s, k, p, pi)) return true;
                }
                return false;
            }
            if (si >= s.length()) return false;
            if (c == '?') { si++; pi++; continue; }
            if (c == '[') {
                int end = p.indexOf(']', pi + 1);
                if (end < 0) { if (s.charAt(si) != '[') return false; si++; pi++; continue; }
                String set = p.substring(pi + 1, end);
                boolean neg = false, matched = false;
                int j = 0;
                if (j < set.length() && (set.charAt(j) == '!' || set.charAt(j) == '^')) { neg = true; j++; }
                char sc = s.charAt(si);
                for (; j < set.length(); j++) {
                    if (j + 2 < set.length() && set.charAt(j + 1) == '-') {
                        if (sc >= set.charAt(j) && sc <= set.charAt(j + 2)) matched = true;
                        j += 2;
                    } else if (sc == set.charAt(j)) matched = true;
                }
                if (matched == neg) return false;
                si++; pi = end + 1; continue;
            }
            if (s.charAt(si) != c) return false;
            si++; pi++;
        }
        return si == s.length();
    }

    static void ensureIndex(String lang) {
        Path blog = QUARTO_ROOT.resolve(lang).resolve("blog");
        try {
            Files.createDirectories(blog);
            Path meta = blog.resolve("_metadata.yml");
            if (!Files.exists(meta)) {
                Files.writeString(meta, "sidebar: false\nnumber-sections: false\nlang: " + lang + "\n",
                    StandardCharsets.UTF_8);
            }
            Path index = blog.resolve("index.qmd");
            if (Files.exists(index)) return;
            LangConfig config = LANGUAGES.get(lang);
            List<String> links = new ArrayList<>();
            for (String code : List.of("en", "fr", "de", "es", "pt")) {
                if (code.equals(lang)) links.add(config.self);
                else links.add("[" + LANGUAGE_NAMES.get(code) + "](/" + code + "/blog/)");
            }
            List<String> lines = List.of(
                "---",
                "title: \"Blog\"",
                "lang: " + lang,
                "listing:",
                "  contents: posts",
                "  sort:",
                "    - \"date desc\"",
                "    - \"title asc\"",
                "  type: default",
                "  categories: true",
                "  feed: true",
                "  filter-ui: true",
                "  sort-ui: true",
                "  page-size: 100",
                "  date-format: iso",
                "page-layout: full",
                "---",
                "",
                "::: {.blog-lang-links}",
                config.available + ": " + String.join(" · ", links),
                ":::",
                "");
            Files.writeString(index, String.join("\n", lines), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    record PostResult(String label, double elapsed, int requests, List<String> warnings) {}

    static PostResult runPost(ModelClient client, Path post, String lang, int maxWords) {
        Path relative = EN_POSTS.relativize(post);
        Path destination = QUARTO_ROOT.resolve(lang).resolve("blog").resolve("posts").resolve(relative);
        long started = System.nanoTime();
        BlogTranslator translator = new BlogTranslator(client, lang, maxWords);
        String source;
        try {
            source = Files.readString(post, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String translated = translator.translateDocument(source);
        List<String> warnings = validateDocument(source, translated);
        for (String item : warnings) {
            if (!item.startsWith("word ratio")) {
                throw new TranslationError("structure check failed: " + String.join("; ", warnings));
            }
        }
        atomicWrite(destination, translated);
        String parent = relative.getParent() == null ? "" : relative.getParent().toString();
        return new PostResult(lang + ":" + parent, (System.nanoTime() - started) / 1e9,
            translator.requests, warnings);
    }

    // -----------------------------------------------------------------------
    // CLI
    // -----------------------------------------------------------------------

    static class Args {
        List<String> langs = new ArrayList<>(List.of("es", "pt"));
        String only = null;
        Integer limit = null;
        boolean force = false;
        boolean dryRun = false;
        String model = DEFAULT_MODEL;
        String ggufVariant = DEFAULT_VARIANT;
        String baseUrl = DEFAULT_BASE_URL;
        String apiKey = System.getenv("UNSLOTH_API_KEY");
        int port = DEFAULT_PORT;
        int context = 16384;
        int parallel = 4;
        int jobs = 4;
        int maxWords = 420;
        boolean noStartServer = false;
        boolean strict = false;
    }

    static void usageHelp() {
        PrintStream out = System.out;
        out.println("usage: translate_blog.java [-h] [--langs {es,pt} [{es,pt} ...]] [--only ONLY]");
        out.println("                            [--limit LIMIT] [--force] [--dry-run] [--model MODEL]");
        out.println("                            [--gguf-variant GGUF_VARIANT] [--base-url BASE_URL]");
        out.println("                            [--api-key API_KEY] [--port PORT] [--context CONTEXT]");
        out.println("                            [--parallel PARALLEL] [--jobs JOBS] [--max-words MAX_WORDS]");
        out.println("                            [--no-start-server] [--strict]");
        out.println();
        out.println(DOC);
        out.println();
        out.println("options:");
        out.println("  -h, --help            show this help message and exit");
        out.println("  --langs {es,pt} [{es,pt} ...]");
        out.println("                        language codes to translate into (default: es pt)");
        out.println("  --only ONLY           glob or substring filter for post paths");
        out.println("  --limit LIMIT         translate at most N posts per language");
        out.println("  --force               overwrite existing translations");
        out.println("  --dry-run             show what would be translated");
        out.println("  --model MODEL         model name (default: " + DEFAULT_MODEL + ")");
        out.println("  --gguf-variant GGUF_VARIANT");
        out.println("                        GGUF quant variant (default: " + DEFAULT_VARIANT + ")");
        out.println("  --base-url BASE_URL   OpenAI-compatible server URL (default: " + DEFAULT_BASE_URL + ")");
        out.println("  --api-key API_KEY     optional bearer key (default: $UNSLOTH_API_KEY)");
        out.println("  --port PORT           port for auto-started server (default: " + DEFAULT_PORT + ")");
        out.println("  --context CONTEXT     context size for auto-started server (default: 16384)");
        out.println("  --parallel PARALLEL   server parallel slots (default: 4)");
        out.println("  --jobs JOBS           posts translated concurrently (default: 4)");
        out.println("  --max-words MAX_WORDS chunk size in words (default: 420)");
        out.println("  --no-start-server     fail if no model server is running");
        out.println("  --strict              exit non-zero on any failure");
    }

    static Integer parseIntArg(String flag, String val) {
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            System.err.println("usage: translate_blog.java [options]");
            System.err.println("translate_blog.java: error: argument " + flag + ": invalid int value: '" + val + "'");
            System.exit(2);
            return null;
        }
    }

    static Args parseArgs(String[] argv) {
        Args a = new Args();
        for (int i = 0; i < argv.length; i++) {
            String arg = argv[i];
            if (arg.equals("-h") || arg.equals("--help")) {
                usageHelp();
                System.exit(0);
            }
            String flag = arg, val = null;
            int eq = arg.indexOf('=');
            if (arg.startsWith("--") && eq > 0) {
                flag = arg.substring(0, eq);
                val = arg.substring(eq + 1);
            }
            switch (flag) {
                case "--langs" -> {
                    a.langs = new ArrayList<>();
                    if (val != null) {
                        a.langs.add(val);
                    } else {
                        while (i + 1 < argv.length && !argv[i + 1].startsWith("-")) {
                            a.langs.add(argv[++i]);
                        }
                    }
                    if (a.langs.isEmpty()) {
                        System.err.println("translate_blog.java: error: argument --langs: expected at least one argument");
                        System.exit(2);
                    }
                    for (String l : a.langs) {
                        if (!LANGUAGES.containsKey(l)) {
                            System.err.println("translate_blog.java: error: argument --langs: invalid choice: '" + l
                                + "' (choose from 'es', 'pt')");
                            System.exit(2);
                        }
                    }
                }
                case "--only" -> { a.only = val != null ? val : nextValue(argv, ++i, flag); }
                case "--limit" -> {
                    String v = val != null ? val : nextValue(argv, ++i, flag);
                    a.limit = parseIntArg(flag, v);
                }
                case "--force" -> a.force = true;
                case "--dry-run" -> a.dryRun = true;
                case "--model" -> a.model = val != null ? val : nextValue(argv, ++i, flag);
                case "--gguf-variant" -> a.ggufVariant = val != null ? val : nextValue(argv, ++i, flag);
                case "--base-url" -> a.baseUrl = val != null ? val : nextValue(argv, ++i, flag);
                case "--api-key" -> a.apiKey = val != null ? val : nextValue(argv, ++i, flag);
                case "--port" -> {
                    String v = val != null ? val : nextValue(argv, ++i, flag);
                    a.port = parseIntArg(flag, v);
                }
                case "--context" -> {
                    String v = val != null ? val : nextValue(argv, ++i, flag);
                    a.context = parseIntArg(flag, v);
                }
                case "--parallel" -> {
                    String v = val != null ? val : nextValue(argv, ++i, flag);
                    a.parallel = parseIntArg(flag, v);
                }
                case "--jobs" -> {
                    String v = val != null ? val : nextValue(argv, ++i, flag);
                    a.jobs = parseIntArg(flag, v);
                }
                case "--max-words" -> {
                    String v = val != null ? val : nextValue(argv, ++i, flag);
                    a.maxWords = parseIntArg(flag, v);
                }
                case "--no-start-server" -> a.noStartServer = true;
                case "--strict" -> a.strict = true;
                default -> {
                    System.err.println("usage: translate_blog.java [options]");
                    System.err.println("translate_blog.java: error: unrecognized arguments: " + arg);
                    System.exit(2);
                }
            }
        }
        return a;
    }

    static String nextValue(String[] argv, int i, String flag) {
        if (i >= argv.length) {
            System.err.println("translate_blog.java: error: argument " + flag + ": expected one argument");
            System.exit(2);
        }
        return argv[i];
    }

    public static void main(String[] argv) {
        System.exit(run(argv));
    }

    static int run(String[] argv) {
        Args args = parseArgs(argv);

        List<Path> posts = iterPosts(args.only);
        if (args.limit != null && args.limit != 0) {
            int n = args.limit;
            if (n > 0) posts = new ArrayList<>(posts.subList(0, Math.min(n, posts.size())));
            else {
                int keep = Math.max(0, posts.size() + n);
                posts = new ArrayList<>(posts.subList(0, keep));
            }
        }
        if (posts.isEmpty()) {
            System.err.println("No posts matched.");
            return 2;
        }

        for (String lang : args.langs) ensureIndex(lang);

        LocalServer server = null;
        String apiKey = args.apiKey;
        String baseUrl = args.baseUrl;
        if (!waitForServer(baseUrl, apiKey, args.model, 8)) {
            if (args.noStartServer) {
                System.err.println("ERROR: no model server at " + baseUrl);
                return 2;
            }
            if (!args.baseUrl.equals(DEFAULT_BASE_URL)) {
                System.err.println("ERROR: " + baseUrl + " is not reachable and auto-start only binds "
                    + "127.0.0.1:" + DEFAULT_PORT);
                return 2;
            }
            System.out.println("Starting " + args.model + " (" + args.ggufVariant + ") on port " + args.port + " ...");
            server = new LocalServer(args.model, args.ggufVariant, args.port, args.context,
                Math.max(args.parallel, args.jobs));
            try {
                server.start();
            } catch (TranslationError exc) {
                System.err.println("ERROR: " + exc.getMessage());
                return 2;
            }
            baseUrl = server.baseUrl();
            apiKey = server.apiKey;
            System.out.println("Model ready; API key acquired from server log.");
        }

        ModelClient client = new ModelClient(new ModelConfig(baseUrl, apiKey, args.model));

        int total = posts.size() * args.langs.size();
        int done = 0;
        List<String[]> failures = new ArrayList<>();
        final Object counterLock = new Object();
        LocalServer srv = server;

        try {
            for (String lang : args.langs) {
                System.out.println("\n=== " + LANGUAGES.get(lang).name + " (" + lang + ") ===");
                List<Path> pending = new ArrayList<>();
                for (Path post : posts) {
                    Path relative = EN_POSTS.relativize(post);
                    Path destination = QUARTO_ROOT.resolve(lang).resolve("blog").resolve("posts").resolve(relative);
                    String parent = relative.getParent() == null ? "" : relative.getParent().toString();
                    String label = lang + ":" + parent;
                    if (Files.exists(destination) && !args.force) {
                        done++;
                        System.out.println("[" + done + "/" + total + "] skip  " + label);
                    } else if (args.dryRun) {
                        done++;
                        System.out.println("[" + done + "/" + total + "] would translate " + label);
                    } else {
                        pending.add(post);
                    }
                }
                if (pending.isEmpty()) continue;
                if (args.jobs <= 1) {
                    for (Path post : pending) {
                        try {
                            PostResult res = runPost(client, post, lang, args.maxWords);
                            synchronized (counterLock) { done++; }
                            String note = res.warnings().isEmpty() ? "" : "  (" + String.join("; ", res.warnings()) + ")";
                            System.out.println("[" + done + "/" + total + "] ok    " + res.label() + "  "
                                + formatZero(res.elapsed()) + "s, " + res.requests() + " req" + note);
                        } catch (Exception exc) {
                            Path relative = EN_POSTS.relativize(post);
                            String parent = relative.getParent() == null ? "" : relative.getParent().toString();
                            String label = lang + ":" + parent;
                            synchronized (counterLock) { done++; }
                            failures.add(new String[]{lang, parent, String.valueOf(exc.getMessage() != null ? exc.getMessage() : exc)});
                            System.err.println("[" + done + "/" + total + "] FAIL  " + label + ": " + exc.getMessage());
                        }
                    }
                } else {
                    ExecutorService pool = Executors.newFixedThreadPool(args.jobs);
                    List<Future<PostResult>> futures = new ArrayList<>();
                    List<Path> submitted = new ArrayList<>();
                    for (Path post : pending) {
                        submitted.add(post);
                        futures.add(pool.submit(() -> runPost(client, post, lang, args.maxWords)));
                    }
                    try {
                        for (int fi = 0; fi < futures.size(); fi++) {
                            Future<PostResult> future = futures.get(fi);
                            Path post = submitted.get(fi);
                            Path relative = EN_POSTS.relativize(post);
                            String parent = relative.getParent() == null ? "" : relative.getParent().toString();
                            String label = lang + ":" + parent;
                            try {
                                PostResult res = future.get();
                                synchronized (counterLock) { done++; }
                                String note = res.warnings().isEmpty() ? "" : "  (" + String.join("; ", res.warnings()) + ")";
                                System.out.println("[" + done + "/" + total + "] ok    " + res.label() + "  "
                                    + formatZero(res.elapsed()) + "s, " + res.requests() + " req" + note);
                            } catch (Exception exc) {
                                Throwable cause = exc.getCause() != null ? exc.getCause() : exc;
                                String msg = cause.getMessage() != null ? cause.getMessage() : cause.toString();
                                synchronized (counterLock) { done++; }
                                failures.add(new String[]{lang, parent, msg});
                                System.err.println("[" + done + "/" + total + "] FAIL  " + label + ": " + msg);
                            }
                        }
                    } finally {
                        pool.shutdownNow();
                    }
                }
            }
        } finally {
            if (srv != null) srv.stop();
        }

        System.out.println("\nDone: " + (done - failures.size()) + " translated, " + failures.size() + " failed.");
        for (String[] f : failures) {
            System.err.println("  FAILED " + f[0] + ":" + f[1] + ": " + f[2]);
        }
        if (!failures.isEmpty()) {
            System.err.println("Re-run with --force --only '<post>' after fixing the cause.");
            return args.strict ? 1 : 0;
        }
        return 0;
    }

    static String formatZero(double x) {
        return new BigDecimal(x).setScale(0, RoundingMode.HALF_EVEN).toPlainString();
    }
}
