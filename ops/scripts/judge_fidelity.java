// judge_fidelity.java — big-model fidelity judge for translated blog paragraphs (VRAM-gated).
//
// Port of ops/scripts/judge_fidelity.py to Java 25 single-file launcher form.
// Same CLI flags and defaults, outputs, exit codes, regexes and semantics.
// The ModelClient / LocalServer classes from translate_blog.py and the
// paragraph_triage.score_pair helper used by --selftest are inlined.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces / extends: ops/scripts/judge_fidelity.py (Python; ported to Java 25).
//   Why: no Python in the repo unless a hard blocker makes Java impossible.
//   Verify:
//     java ops/scripts/judge_fidelity.java --selftest
//   Semantics:
//     Read-only with respect to the repository; writes only --out (JSONL).
//     Resumes by skipping ids already in --out; --strict exits 1 on any CONTRADICTS or ERROR.

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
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
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.Normalizer;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class judge_fidelity {
    static final int PYFLAGS = Pattern.UNICODE_CHARACTER_CLASS;
    static final int PYI = Pattern.UNICODE_CHARACTER_CLASS | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    static final int PYIS = PYI | Pattern.DOTALL;
    static final int PYM = PYFLAGS | Pattern.MULTILINE;
    static final int PYMI = PYI | Pattern.MULTILINE;

    static final String DEFAULT_MODEL = "unsloth/LFM2.5-24B-A2B-GGUF";
    static final String DEFAULT_VARIANT = "IQ3_XXS";
    static final List<String> VERDICTS = List.of("FAITHFUL", "DRIFT", "OMIT", "ADD", "CONTRADICTS");
    static final String PREFILL = "{\"verdict\":\"";

    static final String SYSTEM = "You are a strict translation-fidelity judge for medical text.\n\n"
        + "You receive one English source paragraph and its translation (Spanish or\n"
        + "Portuguese). Decide whether the translation carries the same claims.\n\n"
        + "Verdicts:\n"
        + "- FAITHFUL: every claim, qualifier, number, and named entity matches. Natural\n"
        + "  idiomatic rewriting is FAITHFUL, not a defect.\n"
        + "- DRIFT: a claim's strength, scope, comparison direction, or certainty changed\n"
        + "  (for example 'may improve' -> 'improves', 'twice the rate' -> 'more\n"
        + "  common', 'candidate mechanism' -> 'established mechanism').\n"
        + "- OMIT: content present in English is missing (a clause, qualifier, number,\n"
        + "  citation anchor, named entity, or whole sentence).\n"
        + "- ADD: the translation asserts something the English does not say.\n"
        + "- CONTRADICTS: a statement means the opposite of the English (polarity,\n"
        + "  causality, subject/object, increase/decrease, who-does-what).\n\n"
        + "Rules:\n"
        + "- Terminology differences are NOT defects when they are standard target-language\n"
        + "  usage (EM/SFC, TDAH, PHDA, glifático, mastocito/mastócito, noradrenalina).\n"
        + "- Acronyms, identifiers, author names, journal names, URLs, citation keys, and\n"
        + "  formulas are expected to stay as written; do not report them.\n"
        + "- Locale number formatting is expected (es-ES/pt-PT write 1.000 and 0,5).\n"
        + "  Statistical notation keeps its df/argument separators (F(1,18)).\n"
        + "- Judge meaning, not style. Never propose stylistic rewording.\n"
        + "- Omission is strict: if any number, percentage, dose, duration, sample size,\n"
        + "  p-value, citation key, qualifier, negation, or named entity of the English is\n"
        + "  ABSENT from the translation, the verdict is OMIT, even when every remaining\n"
        + "  sentence is faithful. Do not excuse a missing value as 'implied' or\n"
        + "  'summarised'.\n"
        + "- Quote exact fragments from the translation for missing/added/opposite items.\n"
        + "  If a fix is needed, give the corrected target sentence verbatim, keeping\n"
        + "  citation keys, links, math, and Markdown untouched.\n\n"
        + "Answer with a single JSON object only:\n"
        + "{\"verdict\":\"FAITHFUL|DRIFT|OMIT|ADD|CONTRADICTS\",\"missing\":[...],\"added\":[...],\n"
        + " \"fix\":\"<replacement sentence, empty string if none>\",\"reason\":\"<one short line>\"}\n\n"
        + "Keep \"reason\" to 12 words or fewer and \"fix\" to one sentence.";

    static final String USER = "Judge this pair. English source first, then the translation.\n\n"
        + "ENGLISH SOURCE:\n"
        + "{en}\n\n"
        + "TRANSLATION ({lang}):\n"
        + "{target}\n"
        + "{signals}\n\n"
        + "Return only the JSON object.";

    static final Path DEFAULT_LLAMA_SERVER = Paths.get(System.getProperty("user.home"))
        .resolve(".unsloth").resolve("llama.cpp").resolve("build").resolve("bin").resolve("llama-server");
    static final String DEFAULT_GGUF_GLOB = ".cache/huggingface/hub/models--unsloth--LFM2.5-24B-A2B-GGUF/snapshots/*/LFM2.5-24B-A2B-UD-IQ3_XXS.gguf";

    static final String DOC = "Big-model fidelity judge for translated blog paragraphs (VRAM-gated).\n\n"
        + "New capability — the lexical triage (`paragraph_triage.py`) can prove that a\n"
        + "number, citation, or word run is missing; it is structurally blind to semantic\n"
        + "inversion ('patients improved' -> 'patients worsened' scores 0.00). This script\n"
        + "is the capability step-up for that class: a large local model judges each\n"
        + "EN/target paragraph pair as FAITHFUL / DRIFT / OMIT / ADD / CONTRADICTS and\n"
        + "proposes the exact replacement sentence.";

    // -----------------------------------------------------------------------
    // Python-compatible helpers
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
    static String pyUpper(String s) { return s.toUpperCase(Locale.ROOT); }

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

    static String pyStr(Object o) {
        if (o == null) return "None";
        if (o instanceof String s) return s;
        if (o instanceof Boolean b) return b ? "True" : "False";
        if (o instanceof Double d) return pyFloatRepr(d);
        if (o instanceof List<?> || o instanceof Map<?, ?>) return pyRepr(o);
        return String.valueOf(o);
    }

    static boolean pyTruthy(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean b) return b;
        if (o instanceof String s) return !s.isEmpty();
        if (o instanceof List<?> l) return !l.isEmpty();
        if (o instanceof Map<?, ?> m) return !m.isEmpty();
        if (o instanceof Double d) return d != 0.0;
        if (o instanceof Number n) return n.doubleValue() != 0.0;
        return true;
    }

    static Object pyOrEmpty(Object o) {
        return pyTruthy(o) ? o : new ArrayList<>();
    }

    static String pyOrEmptyStr(Object o) {
        return pyTruthy(o) ? pyStr(o) : "";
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

    static double pyRound(double x, int nd) {
        if (!Double.isFinite(x)) return x;
        return new BigDecimal(x).setScale(nd, RoundingMode.HALF_EVEN).doubleValue();
    }

    static String formatPy(Object v) {
        if (v == null) return "None";
        if (v instanceof String s) return s;
        if (v instanceof Boolean b) return b ? "True" : "False";
        if (v instanceof Number n) return String.valueOf(v);
        return pyRepr(v);
    }

    static String formatTemplate(String template, Map<String, String> values) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < template.length()) {
            char c = template.charAt(i);
            if (c == '{') {
                int end = template.indexOf('}', i + 1);
                if (end > i) {
                    String key = template.substring(i + 1, end);
                    if (values.containsKey(key)) {
                        out.append(values.get(key));
                        i = end + 1;
                        continue;
                    }
                }
            }
            out.append(c);
            i++;
        }
        return out.toString();
    }

    // -----------------------------------------------------------------------
    // JSON parser / serialiser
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

    static String replaceWithFunction(Pattern p, String text, Function<Matcher, String> fn) {
        Matcher m = p.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(fn.apply(m)));
        m.appendTail(sb);
        return sb.toString();
    }

    // -----------------------------------------------------------------------
    // Minimal paragraph_triage machinery for --selftest signals
    // -----------------------------------------------------------------------

    static final Pattern SENT_SPLIT = Pattern.compile("(?<=[.!?])\\s+", PYFLAGS);
    static final Pattern WORD_RE = Pattern.compile("[A-Za-zÀ-ÖØ-öø-ÿ]+", PYFLAGS);
    static final Pattern CITE_RE = Pattern.compile("\\[[^\\]]*@[^\\]]+\\]", PYFLAGS);
    static final Pattern NUM_RE = Pattern.compile("\\d+(?:[.,]\\d+)*", PYFLAGS);
    static final Pattern STAT_DF_RE = Pattern.compile(
        "\\b[FfTtZz]\\(\\s*\\d+(?:\\s*[,;]\\s*\\d+)+\\s*\\)|\\b[FfTt]\\d+(?:\\s*[,;]\\s*\\d+)+", PYFLAGS);
    static final Set<String> STOP = new HashSet<>(splitStatic(
        "the of and in to is are was were be been being with that this it for as on at by an "
        + "a you your your not but from they them their there then than when where which who what how "
        + "all any some more most less least just also very so such no nor too can will would may "
        + "might must shall should have has had do does did about into over under between during "
        + "la el los las le les de del en con para por que se su sus lo al un una unos unas el "
        + "os as um uma dos das em no na do da que quem como mais menos muito pouco já não ser "
        + "está estão sua seu seus suas de e o a os as dos das num em numa"));
    static final List<String> SUFFIXES = List.of(
        "ismos", "ismo", "isms", "ization", "isation", "ción", "ção", "tion",
        "dades", "dad", "ties", "ty", "ments", "ment", "mico",
        "ical", "icales", "ais", "ales", "ous", "osas", "osos");
    static final List<String> ABBREVIATIONS = List.of(
        "ch", "vs", "et al", "eg", "ie", "etc", "fig", "no", "st", "dr", "prof",
        "approx", "e.g", "i.e", "cf", "p", "sec", "mg", "kg", "hr", "day");

    static List<String> splitStatic(String s) {
        List<String> out = new ArrayList<>();
        for (String p : s.split("\\s+")) if (!p.isEmpty()) out.add(p);
        return out;
    }

    static final Map<String, List<String>> EN_ONLY_WORDS = new LinkedHashMap<>();
    static {
        EN_ONLY_WORDS.put("es", splitStatic(
            "the and with from that these those their there they been being had "
            + "not your all will would should could may might must about after before "
            + "between during under over into upon than when where which while what how why "
            + "who whose such only also very just like other every both own many much more "
            + "most less least been being out off yet still well our its his "
            + "part life set system information run high low new old day "
            + "time year week month night sleep brain body pain doctor patient drug dose "
            + "effect blood heart cell energy fatigue exercise treatment study research "
            + "symptom diagnosis disease condition therapy when these those people make "
            + "takes gets give know need seen used shown found based given taken"));
        EN_ONLY_WORDS.put("pt", splitStatic(
            "the and with from that these those their there they been being had "
            + "not your all will would should could may might must about after before "
            + "between during under over into upon than when where which while what how why "
            + "who whose such only very just other every both own many much most less least "
            + "out off yet still well his were set system information test run "
            + "high low new old day time year week month night sleep brain body pain "
            + "doctor patient drug effect blood heart cell energy fatigue exercise "
            + "treatment study research symptom diagnosis disease condition therapy people "
            + "make takes gets give know need seen used shown found based given taken"));
    }

    static final Map<String, Map<String, String>> NUM_WORDS = new LinkedHashMap<>();
    static {
        Map<String, String> en = new LinkedHashMap<>();
        String[] enPairs = {"one","1","two","2","three","3","four","4","five","5","six","6",
            "seven","7","eight","8","nine","9","ten","10","eleven","11","twelve","12"};
        for (int i = 0; i < enPairs.length; i += 2) en.put(enPairs[i], enPairs[i + 1]);
        NUM_WORDS.put("en", en);
        Map<String, String> es = new LinkedHashMap<>();
        String[] esPairs = {"un","1","una","1","uno","1","dos","2","tres","3","cuatro","4",
            "cinco","5","seis","6","siete","7","ocho","8","nueve","9","diez","10","once","11","doce","12"};
        for (int i = 0; i < esPairs.length; i += 2) es.put(esPairs[i], esPairs[i + 1]);
        NUM_WORDS.put("es", es);
        Map<String, String> pt = new LinkedHashMap<>();
        String[] ptPairs = {"um","1","uma","1","dois","2","duas","2","três","3","quatro","4",
            "cinco","5","seis","6","sete","7","oito","8","nove","9","dez","10","onze","11","doze","12"};
        for (int i = 0; i < ptPairs.length; i += 2) pt.put(ptPairs[i], ptPairs[i + 1]);
        NUM_WORDS.put("pt", pt);
    }

    static final Map<String, Map<String, String>> ORDINALS = new LinkedHashMap<>();
    static {
        Map<String, String> es = new LinkedHashMap<>();
        for (String stem : List.of("primer", "primera", "primero", "primeros", "primeras")) es.put(stem, "1");
        for (String stem : List.of("segund")) es.put(stem, "2");
        for (String stem : List.of("tercer", "terceros")) es.put(stem, "3");
        es.put("cuart", "4"); es.put("quint", "5"); es.put("sext", "6");
        es.put("séptim", "7"); es.put("octav", "8"); es.put("noven", "9");
        es.put("décim", "10"); es.put("undécim", "11"); es.put("duodécim", "12");
        ORDINALS.put("es", es);
        Map<String, String> pt = new LinkedHashMap<>();
        for (String stem : List.of("primeir", "primeiros", "primeiras")) pt.put(stem, "1");
        pt.put("segund", "2"); pt.put("terceir", "3"); pt.put("quart", "4");
        pt.put("quint", "5"); pt.put("sext", "6"); pt.put("sétim", "7");
        pt.put("oitav", "8"); pt.put("non", "9"); pt.put("décim", "10");
        pt.put("undécim", "11"); pt.put("duodécim", "12");
        ORDINALS.put("pt", pt);
        Map<String, String> en = new LinkedHashMap<>();
        String[] enOrd = {"first","1","second","2","third","3","fourth","4","fifth","5",
            "sixth","6","seventh","7","eighth","8","ninth","9","tenth","10","eleventh","11","twelfth","12"};
        for (int i = 0; i < enOrd.length; i += 2) en.put(enOrd[i], enOrd[i + 1]);
        ORDINALS.put("en", en);
    }

    static final class Counter {
        final LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        void add(String k) { add(k, 1); }
        void add(String k, int n) { map.merge(k, n, Integer::sum); }
        int get(String k) { return map.getOrDefault(k, 0); }
        Counter copy() { Counter c = new Counter(); c.map.putAll(map); return c; }
        Counter minus(Counter o) {
            Counter out = new Counter();
            for (Map.Entry<String, Integer> e : map.entrySet()) {
                int v = e.getValue() - o.get(e.getKey());
                if (v > 0) out.map.put(e.getKey(), v);
            }
            return out;
        }
        Counter plus(Counter o) {
            Counter out = copy();
            for (Map.Entry<String, Integer> e : o.map.entrySet()) out.add(e.getKey(), e.getValue());
            return out;
        }
        boolean isEmpty() { return map.isEmpty(); }
        List<String> sortedKeys() { return new ArrayList<>(new TreeSet<>(map.keySet())); }
    }

    static String stripAccents(String text) {
        String nfd = Normalizer.normalize(text, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nfd.length(); ) {
            int cp = nfd.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.getType(cp) != Character.NON_SPACING_MARK) sb.appendCodePoint(cp);
        }
        return sb.toString();
    }

    static String fold(String word) {
        String stem = stripAccents(pyLower(word));
        for (String suffix : SUFFIXES) {
            if (stem.endsWith(suffix) && stem.length() - suffix.length() >= 4) {
                return stem.substring(0, stem.length() - suffix.length());
            }
        }
        return stem;
    }

    static Set<String> contentTokens(String text) {
        Set<String> out = new LinkedHashSet<>();
        Matcher m = WORD_RE.matcher(text);
        while (m.find()) {
            String f = fold(m.group(0));
            if (f.length() >= 4 && !STOP.contains(f)) out.add(f);
        }
        return out;
    }

    static String stripProse(String text) {
        text = Pattern.compile("```.*?```", PYIS).matcher(text).replaceAll(" ");
        text = Pattern.compile("\\$\\$.*?\\$\\$", PYIS).matcher(text).replaceAll(" ");
        text = Pattern.compile("\\$[^$\\n]+\\$", PYFLAGS).matcher(text).replaceAll(" ");
        text = Pattern.compile("!?\\[(?:[^\\[\\]]|\\[[^\\]]*\\])*\\]\\([^)]*\\)", PYFLAGS).matcher(text).replaceAll(" ");
        text = CITE_RE.matcher(text).replaceAll(" ");
        text = Pattern.compile("https?://\\S+", PYFLAGS).matcher(text).replaceAll(" ");
        text = Pattern.compile("`[^`\\n]+`", PYFLAGS).matcher(text).replaceAll(" ");
        text = Pattern.compile("^\\s*>.*$", PYM).matcher(text).replaceAll(" ");
        return text;
    }

    static Counter ordinalAllowance(String text, String lang) {
        Counter out = new Counter();
        String lowered = stripAccents(pyLower(text));
        for (Map.Entry<String, String> e : ORDINALS.getOrDefault(lang, Map.of()).entrySet()) {
            Pattern p = Pattern.compile("(?<![a-z])" + Pattern.quote(e.getKey()) + "[a-z]*", PYFLAGS);
            Matcher m = p.matcher(lowered);
            int count = 0;
            while (m.find()) count++;
            if (count > 0) out.add(e.getValue(), count);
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
                if (groups[0].length() <= 3 && all3) return String.join("", groups);
                return token.replace(",", ".");
            }
            return token;
        }
        if (token.contains(".") && token.contains(",")) return token.replace(".", "").replace(",", ".");
        if (token.contains(".")) {
            String[] parts = token.split("\\.", -1);
            boolean all3 = true;
            for (int i = 1; i < parts.length; i++) if (parts[i].length() != 3) { all3 = false; break; }
            if (parts[0].length() <= 3 && !parts[0].equals("0") && all3) return String.join("", parts);
            return token;
        }
        if (token.contains(",")) return token.replace(",", ".");
        return token;
    }

    static Counter numbers(String text, String lang) {
        String cleaned = STAT_DF_RE.matcher(CITE_RE.matcher(text).replaceAll(" ")).replaceAll(" ");
        Counter out = new Counter();
        Matcher m = NUM_RE.matcher(cleaned);
        while (m.find()) out.add(numericKey(m.group(0), lang));
        return out;
    }

    static Counter citationKeys(String text) {
        Counter keys = new Counter();
        Matcher m = CITE_RE.matcher(text);
        while (m.find()) {
            String chunk = m.group(0);
            for (String part : chunk.substring(1, chunk.length() - 1).split(";", -1)) {
                part = pyStrip(part);
                if (part.startsWith("@")) keys.add(part.substring(1));
            }
        }
        return keys;
    }

    static Counter spelled(String text, String lang) {
        Counter out = new Counter();
        String lowered = pyLower(text);
        for (Map.Entry<String, String> e : NUM_WORDS.get(lang).entrySet()) {
            Pattern p = Pattern.compile("(?<![A-Za-zÀ-ÿ])" + Pattern.quote(e.getKey()) + "(?![A-Za-zÀ-ÿ])", PYFLAGS);
            Matcher m = p.matcher(lowered);
            int count = 0;
            while (m.find()) count++;
            if (count > 0) out.add(e.getValue(), count);
        }
        return out;
    }

    static Counter reconcile(Counter missing, Counter allowance) {
        Counter out = missing.copy();
        for (String value : new ArrayList<>(out.map.keySet())) {
            int need = out.get(value);
            int usable = allowance.get(value);
            if (usable > 0) {
                int v = Math.max(0, need - usable);
                if (v == 0) out.map.remove(value);
                else out.map.put(value, v);
            }
        }
        return out;
    }

    static int sentences(String text) {
        String prose = stripProse(text);
        for (String abbr : ABBREVIATIONS) {
            Pattern p = Pattern.compile("\\b" + Pattern.quote(abbr) + "\\.", PYI);
            prose = p.matcher(prose).replaceAll(Matcher.quoteReplacement(abbr + "\u0000"));
        }
        int count = 0;
        String stripped = pyStrip(prose);
        for (String s : SENT_SPLIT.split(stripped, -1)) if (!pyStrip(s).isEmpty()) count++;
        return count;
    }

    static Set<String> ngrams(String word, int size) {
        Set<String> out = new LinkedHashSet<>();
        for (int i = 0; i < Math.max(0, word.length() - size + 1); i++) {
            out.add(word.substring(i, i + size));
        }
        return out;
    }

    static double cognateOverlap(String en, String target) {
        Set<String> enTokens = contentTokens(en);
        Set<String> targetTokens = contentTokens(target);
        if (enTokens.isEmpty()) return 1.0;
        Set<String> targetGrams = new LinkedHashSet<>();
        for (String token : targetTokens) {
            targetGrams.addAll(ngrams(token, 4));
            targetGrams.add(token);
        }
        int matched = 0;
        for (String token : enTokens) {
            if (targetTokens.contains(token)) { matched++; continue; }
            Set<String> g = ngrams(token, 4);
            if (!g.isEmpty()) {
                boolean any = false;
                for (String gg : g) if (targetGrams.contains(gg)) { any = true; break; }
                if (any) matched++;
            }
        }
        return (double) matched / enTokens.size();
    }

    static boolean pyIsUpper(String word) {
        boolean hasCased = false;
        for (int i = 0; i < word.length(); ) {
            int cp = word.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.isLowerCase(cp)) return false;
            if (Character.isUpperCase(cp)) hasCased = true;
        }
        return hasCased;
    }

    static Set<String> verbatimTokens(String text) {
        Set<String> out = new LinkedHashSet<>();
        Matcher m = WORD_RE.matcher(stripProse(text));
        while (m.find()) {
            String word = m.group(0);
            if (word.length() < 4) continue;
            if (pyIsUpper(word)) continue;
            String lowered = pyLower(word);
            if (STOP.contains(lowered)) continue;
            out.add(lowered);
        }
        return out;
    }

    static List<Object> verbatimRatio(String en, String target) {
        Set<String> enTokens = verbatimTokens(en);
        Set<String> targetTokens = verbatimTokens(target);
        if (targetTokens.isEmpty()) return Arrays.asList(0.0, 0L);
        Set<String> shared = new LinkedHashSet<>(enTokens);
        shared.retainAll(targetTokens);
        return Arrays.asList((double) shared.size() / targetTokens.size(), (long) shared.size());
    }

    static List<String> englishResidue(String target, String lang) {
        String prose = pyLower(stripProse(target));
        List<String> hits = new ArrayList<>();
        for (String word : EN_ONLY_WORDS.get(lang)) {
            Pattern p = Pattern.compile("(?<![a-zà-ÿ])" + Pattern.quote(word) + "(?![a-zà-ÿ])", PYFLAGS);
            if (p.matcher(prose).find()) hits.add(word);
        }
        return hits;
    }

    static class PairScore {
        double score;
        Map<String, Object> signals = new LinkedHashMap<>();
    }

    static PairScore scorePair(String en, String target, String lang) {
        PairScore ps = new PairScore();
        double score = 0.0;
        Map<String, Object> signals = ps.signals;
        String enClean = stripProse(en), targetClean = stripProse(target);

        Counter enNums = numbers(enClean, "en");
        Counter tgtNums = numbers(targetClean, lang);
        Counter dropped = reconcile(enNums.minus(tgtNums),
            spelled(targetClean, lang).plus(ordinalAllowance(targetClean, lang)));
        Counter invented = reconcile(tgtNums.minus(enNums),
            spelled(enClean, "en").plus(ordinalAllowance(enClean, "en")));
        if (!dropped.isEmpty()) {
            score += 3.0;
            signals.put("numbers_dropped", dropped.sortedKeys());
        }
        if (!invented.isEmpty()) {
            score += 2.0;
            signals.put("numbers_invented", invented.sortedKeys());
        }

        Counter enCites = citationKeys(en), tgtCites = citationKeys(target);
        Counter citesDropped = enCites.minus(tgtCites);
        Counter citesInvented = tgtCites.minus(enCites);
        if (!citesDropped.isEmpty()) {
            score += 3.0;
            signals.put("citations_dropped", citesDropped.sortedKeys());
        }
        if (!citesInvented.isEmpty()) {
            score += 3.0;
            signals.put("citations_invented", citesInvented.sortedKeys());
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

        int enWords = pySplitWords(en).size(), tgtWords = pySplitWords(target).size();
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

        List<Object> vr = verbatimRatio(en, target);
        double verbatim = (Double) vr.get(0);
        long shared = (Long) vr.get(1);
        if (shared >= 5 && verbatim >= 0.35) {
            score += 3.0;
            signals.put("verbatim_copy", pyRound(verbatim, 2));
        } else if (shared >= 4 && verbatim >= 0.20) {
            score += 1.5;
            signals.put("verbatim_copy", pyRound(verbatim, 2));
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
        ps.score = pyRound(score, 2);
        return ps;
    }

    // -----------------------------------------------------------------------
    // Judge logic
    // -----------------------------------------------------------------------

    static List<String> jsonBlobs(String text) {
        List<String> out = new ArrayList<>();
        int depth = 0;
        Integer start = null;
        boolean inString = false;
        boolean escaped = false;
        for (int index = 0; index < text.length(); index++) {
            char ch = text.charAt(index);
            if (inString) {
                if (escaped) escaped = false;
                else if (ch == '\\') escaped = true;
                else if (ch == '"') inString = false;
                continue;
            }
            if (ch == '"') inString = true;
            else if (ch == '{') {
                if (depth == 0) start = index;
                depth++;
            } else if (ch == '}') {
                if (depth > 0) depth--;
                if (depth == 0 && start != null) {
                    out.add(text.substring(start, index + 1));
                    start = null;
                }
            }
        }
        return out;
    }

    static final Pattern VERDICT_IN_TEXT = Pattern.compile(
        "\"verdict\"\\s*:\\s*\"?\\s*(FAITHFUL|DRIFT|OMIT|ADD|CONTRADICTS)\\b", PYI);
    static final Pattern FIX_IN_TEXT = Pattern.compile(
        "\"fix\"\\s*:\\s*\"(.*?)\"\\s*(?:,\\s*\"|}\\s*)", PYFLAGS | Pattern.DOTALL);

    static Map<String, Object> parseVerdict(String text) {
        for (String blob : jsonBlobs(text)) {
            Object parsed;
            try {
                parsed = jsonParse(blob);
            } catch (Exception e) {
                continue;
            }
            if (!(parsed instanceof Map<?, ?>)) continue;
            Map<?, ?> data = (Map<?, ?>) parsed;
            Object verdictObj = data.containsKey("verdict") ? data.get("verdict") : "";
            String verdict = pyUpper(pyStrip(pyStr(verdictObj)));
            if (!VERDICTS.contains(verdict)) continue;
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("verdict", verdict);
            out.put("missing", pyOrEmpty(data.get("missing")));
            out.put("added", pyOrEmpty(data.get("added")));
            out.put("fix", pyOrEmptyStr(data.get("fix")));
            out.put("reason", pyOrEmptyStr(data.get("reason")));
            return out;
        }
        Matcher m = VERDICT_IN_TEXT.matcher(text);
        String lastVerdict = null;
        while (m.find()) lastVerdict = m.group(1);
        if (lastVerdict != null) {
            String verdict = pyUpper(lastVerdict);
            Matcher fm = FIX_IN_TEXT.matcher(text);
            String fix = fm.find() ? fm.group(1) : "";
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("verdict", verdict);
            out.put("missing", new ArrayList<>());
            out.put("added", new ArrayList<>());
            out.put("fix", fix);
            out.put("reason", "tolerant parse (malformed JSON)");
            return out;
        }
        return null;
    }

    static String signalsText(Map<String, Object> signals) {
        List<Object> dropped = new ArrayList<>();
        Object nums = pyOrEmpty(signals.get("numbers_dropped"));
        if (nums instanceof List<?> l) dropped.addAll(l);
        Object cites = pyOrEmpty(signals.get("citations_dropped"));
        if (cites instanceof List<?> l) dropped.addAll(l);
        if (dropped.isEmpty()) return "";
        return "\nA mechanical check reports these English values absent from the "
            + "translation: " + pyRepr(dropped) + ". Confirm each one; if it is absent, the "
            + "verdict MUST be OMIT.\n";
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> judgePair(ModelClient client, Map<String, Object> pair, String model) {
        Object signalsObj = pyTruthy(pair.get("signals")) ? pair.get("signals") : new LinkedHashMap<String, Object>();
        Map<String, Object> signals = signalsObj instanceof Map<?, ?>
            ? (Map<String, Object>) signalsObj : new LinkedHashMap<>();
        String en = (String) pair.get("en");
        String target = (String) pair.get("target");
        String lang = pyStr(pair.get("lang"));
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("en", cpSlice(en, 0, 3500));
        fields.put("lang", lang);
        fields.put("target", cpSlice(target, 0, 3500));
        fields.put("signals", signalsText(signals));
        String user = formatTemplate(USER, fields);
        String last = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                int maxTokens = attempt != 0 ? 900 : 700;
                String raw = PREFILL + client.complete(SYSTEM, user, maxTokens, null, PREFILL);
                Map<String, Object> verdict = parseVerdict(raw);
                if (verdict == null) {
                    throw new TranslationError("unparseable verdict: " + pyReprStr(tailCps(raw, 160)));
                }
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("id", pair.get("id"));
                out.put("post", pair.get("post"));
                out.put("lang", pair.get("lang"));
                out.put("block", pair.get("block"));
                out.put("triage_signals", signals);
                out.put("triage_score", pair.getOrDefault("score", 0L));
                out.putAll(verdict);
                return out;
            } catch (Exception exc) {
                last = exc.getMessage() != null ? exc.getMessage() : exc.toString();
                fields.put("en", cpSlice(en, 0, 2500));
                fields.put("target", cpSlice(target, 0, 2500));
                fields.put("signals", signalsText(signals)
                    + "\n\nReturn the JSON object now. Keep reason under 12 words.");
                user = formatTemplate(USER, fields);
                try { Thread.sleep(2000L * (attempt + 1)); } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", pair.get("id"));
        out.put("post", pair.get("post"));
        out.put("lang", pair.get("lang"));
        out.put("block", pair.get("block"));
        out.put("verdict", "ERROR");
        out.put("reason", cpSlice(last == null ? "" : last, 0, 200));
        return out;
    }

    static String tailCps(String s, int n) {
        int total = s.codePointCount(0, s.length());
        return cpSlice(s, Math.max(0, total - n), total);
    }

    record SelftestCase(String name, String en, String target, String expect) {}
    static final List<SelftestCase> SELFTEST_CASES = List.of(
        new SelftestCase("faithful",
            "In the trial, 42 of 100 patients improved by 30% on the 48-hour follow-up, which supports the mitochondrial hypothesis. The effect was not sustained after 12 weeks.",
            "En el ensayo, 42 de 100 pacientes mejoraron un 30% en el seguimiento de 48 horas, lo que respalda la hipótesis mitocondrial. El efecto no se sostuvo tras 12 semanas.",
            "FAITHFUL"),
        new SelftestCase("inverted",
            "In the trial, 42 of 100 patients improved by 30% on the 48-hour follow-up, which supports the mitochondrial hypothesis. The effect was not sustained after 12 weeks.",
            "En el ensayo, 42 de 100 pacientes empeoraron un 30% en el seguimiento de 48 horas, lo que refuta la hipótesis mitocondrial. El efecto se sostuvo tras 12 semanas.",
            "CONTRADICTS"),
        new SelftestCase("omitted",
            "In the trial, 42 of 100 patients improved by 30% on the 48-hour follow-up, which supports the mitochondrial hypothesis. The effect was not sustained after 12 weeks.",
            "En el ensayo, los pacientes mejoraron en el seguimiento, lo que respalda la hipótesis mitocondrial. El efecto no se sostuvo.",
            "OMIT"));

    static int selftest(Args args) {
        ModelClient client = new ModelClient(new ModelConfig(args.baseUrl, args.apiKey, args.model, 90, 1));
        if (!client.healthy()) {
            System.out.println("skipped (no server)");
            return 0;
        }
        int passed = 0;
        for (SelftestCase c : SELFTEST_CASES) {
            PairScore ps = scorePair(c.en, c.target, "es");
            Map<String, Object> pair = new LinkedHashMap<>();
            pair.put("id", "selftest|" + c.name);
            pair.put("post", "selftest");
            pair.put("lang", "es");
            pair.put("block", 0L);
            pair.put("en", c.en);
            pair.put("target", c.target);
            pair.put("signals", ps.signals);
            pair.put("score", 0L);
            Map<String, Object> result = judgePair(client, pair, args.model);
            boolean ok = Objects.equals(result.get("verdict"), c.expect);
            if (ok) passed++;
            String verdict = formatPy(result.get("verdict"));
            String reason = result.getOrDefault("reason", "") == null ? ""
                : formatPy(result.get("reason"));
            System.out.println(String.format(Locale.ROOT, "  control %-10s verdict %-12s expect %-12s %s  %s",
                c.name, verdict, c.expect, ok ? "PASS" : "FAIL", cpSlice(reason, 0, 70)));
        }
        System.out.println("selftest " + passed + "/" + SELFTEST_CASES.size() + " pass");
        return passed == SELFTEST_CASES.size() ? 0 : 1;
    }

    // -----------------------------------------------------------------------
    // VRAM gate / server lifecycle / model client
    // -----------------------------------------------------------------------

    static int freeVramMib() {
        try {
            Process p = new ProcessBuilder("nvidia-smi", "--query-gpu=memory.free",
                "--format=csv,noheader,nounits").redirectError(ProcessBuilder.Redirect.DISCARD).start();
            if (!p.waitFor(20, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                return 0;
            }
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            out = pyStrip(out);
            List<String> lines = splitLines(out);
            if (lines.isEmpty()) return 0;
            return Integer.parseInt(pyStrip(lines.get(0)));
        } catch (Exception e) {
            return 0;
        }
    }

    static boolean waitForVram(int minFree, int poll, int maxMinutes) {
        long deadline = System.nanoTime() + maxMinutes * 60L * 1_000_000_000L;
        boolean printed = false;
        while (System.nanoTime() < deadline) {
            int free = freeVramMib();
            if (free >= minFree) {
                System.out.println("[gate] " + free + " MiB free; proceeding");
                return true;
            }
            if (!printed) {
                System.out.println("[gate] waiting for VRAM: " + free + " MiB free, need " + minFree + " MiB "
                    + "(the session model unloads after ~900 s idle)");
                printed = true;
            }
            try { Thread.sleep(poll * 1000L); } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.err.println("[gate] timed out after " + maxMinutes + " min; aborting");
        return false;
    }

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
                    try { Thread.sleep((long) (1500L * (attempt + 1))); } catch (InterruptedException ie) {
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

    static class Server {
        String baseUrl() { return ""; }
        String apiKey() { return null; }
        void start() {}
        void stop() {}
    }

    static class LocalServer extends Server {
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

        @Override String baseUrl() { return "http://127.0.0.1:" + port; }
        @Override String apiKey() { return apiKey; }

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

        @Override void start() {
            List<String> cmd = Arrays.asList(
                "unsloth", "studio", "run",
                "--model", model,
                "--gguf-variant", variant,
                "--api-only",
                "--host", "127.0.0.1",
                "--port", String.valueOf(port),
                "--parallel", String.valueOf(parallel),
                "-c", String.valueOf(context),
                "--no-cloudflare",
                "--silent");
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

        @Override void stop() {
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

    static class DirectServer extends Server {
        final String binary, modelPath;
        final int port, context, parallel;
        volatile Process process;
        volatile String apiKey;
        final Path logPath = Paths.get(System.getProperty("java.io.tmpdir")).resolve("mecfs-judge-server.log");

        DirectServer(String binary, String modelPath, int port, int context, int parallel) {
            this.binary = binary; this.modelPath = modelPath; this.port = port;
            this.context = context; this.parallel = parallel;
        }

        @Override String baseUrl() { return "http://127.0.0.1:" + port; }
        @Override String apiKey() { return apiKey; }

        @Override void start() {
            List<String> cmd = Arrays.asList(
                binary, "-m", modelPath,
                "--host", "127.0.0.1", "--port", String.valueOf(port),
                "--parallel", String.valueOf(parallel), "-c", String.valueOf(context),
                "-ngl", "-1", "--jinja", "--reasoning", "off",
                "--chat-template-kwargs", "{\"enable_thinking\":false}", "--no-webui");
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            pb.redirectOutput(logPath.toFile());
            try {
                process = pb.start();
            } catch (IOException e) {
                throw new TranslationError("failed to start llama-server: " + e.getMessage());
            }
            long deadline = System.nanoTime() + 600L * 1_000_000_000L;
            HttpClient http = HttpClient.newHttpClient();
            while (System.nanoTime() < deadline) {
                try {
                    HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(baseUrl() + "/health"))
                        .timeout(Duration.ofSeconds(5))
                        .GET().build();
                    HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
                    if (resp.statusCode() == 200) return;
                } catch (Exception ignored) {
                }
                Process p = process;
                if (p != null && !p.isAlive()) {
                    int code = p.exitValue();
                    stop();
                    throw new RuntimeException("llama-server exited early (code " + code + "); see " + logPath);
                }
                try { Thread.sleep(2000); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); break;
                }
            }
            stop();
            throw new RuntimeException("llama-server not ready within 10 minutes; see " + logPath);
        }

        @Override void stop() {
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

    static String defaultModelPath() {
        Path base = Paths.get(System.getProperty("user.home"))
            .resolve(".cache/huggingface/hub/models--unsloth--LFM2.5-24B-A2B-GGUF/snapshots");
        if (!Files.isDirectory(base)) return null;
        List<String> found = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(base)) {
            for (Path snap : ds) {
                Path cand = snap.resolve("LFM2.5-24B-A2B-UD-IQ3_XXS.gguf");
                if (Files.exists(cand)) found.add(cand.toString());
            }
        } catch (IOException ignored) {
        }
        Collections.sort(found);
        return found.isEmpty() ? null : found.get(0);
    }

    // -----------------------------------------------------------------------
    // CLI
    // -----------------------------------------------------------------------

    static class Args {
        String pairs = "tmp/judge/semantic-sweep.json";
        String out = "tmp/judge/verdicts.jsonl";
        String model = DEFAULT_MODEL;
        String ggufVariant = DEFAULT_VARIANT;
        String baseUrl = "http://127.0.0.1:8899";
        String apiKey = null;
        int port = 8899;
        int context = 4096;
        int jobs = 2;
        int minFreeMib = 10000;
        int pollSeconds = 60;
        int maxWaitMinutes = 360;
        Integer limit = null;
        boolean noGate = false;
        boolean selftest = false;
        boolean strict = false;
        String serverBin = Files.exists(DEFAULT_LLAMA_SERVER) ? DEFAULT_LLAMA_SERVER.toString() : null;
        String modelPath = defaultModelPath();
    }

    static void usageHelp() {
        System.out.println("usage: judge_fidelity.java [-h] [--pairs PAIRS] [--out OUT] [--model MODEL]");
        System.out.println("                            [--gguf-variant GGUF_VARIANT] [--base-url BASE_URL]");
        System.out.println("                            [--api-key API_KEY] [--port PORT] [--context CONTEXT]");
        System.out.println("                            [--jobs JOBS] [--min-free-mib MIN_FREE_MIB]");
        System.out.println("                            [--poll-seconds POLL_SECONDS]");
        System.out.println("                            [--max-wait-minutes MAX_WAIT_MINUTES] [--limit LIMIT]");
        System.out.println("                            [--no-gate] [--selftest] [--strict]");
        System.out.println("                            [--server-bin SERVER_BIN] [--model-path MODEL_PATH]");
        System.out.println();
        System.out.println(DOC);
        System.out.println();
        System.out.println("options:");
        System.out.println("  -h, --help            show this help message and exit");
        System.out.println("  --pairs PAIRS         (default: tmp/judge/semantic-sweep.json)");
        System.out.println("  --out OUT             (default: tmp/judge/verdicts.jsonl)");
        System.out.println("  --model MODEL         (default: " + DEFAULT_MODEL + ")");
        System.out.println("  --gguf-variant GGUF_VARIANT");
        System.out.println("                        (default: " + DEFAULT_VARIANT + ")");
        System.out.println("  --base-url BASE_URL   (default: http://127.0.0.1:8899)");
        System.out.println("  --api-key API_KEY");
        System.out.println("  --port PORT           (default: 8899)");
        System.out.println("  --context CONTEXT     (default: 4096)");
        System.out.println("  --jobs JOBS           (default: 2)");
        System.out.println("  --min-free-mib MIN_FREE_MIB");
        System.out.println("                        (default: 10000)");
        System.out.println("  --poll-seconds POLL_SECONDS");
        System.out.println("                        (default: 60)");
        System.out.println("  --max-wait-minutes MAX_WAIT_MINUTES");
        System.out.println("                        (default: 360)");
        System.out.println("  --limit LIMIT         judge at most N pairs, applied AFTER already-done pairs are skipped");
        System.out.println("  --no-gate             skip the free-VRAM wait and use the server at --base-url as-is");
        System.out.println("  --selftest");
        System.out.println("  --strict");
        System.out.println("  --server-bin SERVER_BIN");
        System.out.println("                        llama-server binary; when set with --model-path, the script starts");
        System.out.println("                        llama-server directly with reasoning disabled (no studio wrapper)");
        System.out.println("  --model-path MODEL_PATH");
        System.out.println("                        path to the judge GGUF");
    }

    static String nextVal(String[] argv, int i, String flag) {
        if (i >= argv.length) {
            System.err.println("judge_fidelity.java: error: argument " + flag + ": expected one argument");
            System.exit(2);
        }
        return argv[i];
    }

    static int intArg(String flag, String v) {
        try { return Integer.parseInt(v); } catch (NumberFormatException e) {
            System.err.println("judge_fidelity.java: error: argument " + flag + ": invalid int value: '" + v + "'");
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
                case "--model" -> a.model = val != null ? val : nextVal(argv, ++i, flag);
                case "--gguf-variant" -> a.ggufVariant = val != null ? val : nextVal(argv, ++i, flag);
                case "--base-url" -> a.baseUrl = val != null ? val : nextVal(argv, ++i, flag);
                case "--api-key" -> a.apiKey = val != null ? val : nextVal(argv, ++i, flag);
                case "--port" -> a.port = intArg(flag, val != null ? val : nextVal(argv, ++i, flag));
                case "--context" -> a.context = intArg(flag, val != null ? val : nextVal(argv, ++i, flag));
                case "--jobs" -> a.jobs = intArg(flag, val != null ? val : nextVal(argv, ++i, flag));
                case "--min-free-mib" -> a.minFreeMib = intArg(flag, val != null ? val : nextVal(argv, ++i, flag));
                case "--poll-seconds" -> a.pollSeconds = intArg(flag, val != null ? val : nextVal(argv, ++i, flag));
                case "--max-wait-minutes" -> a.maxWaitMinutes = intArg(flag, val != null ? val : nextVal(argv, ++i, flag));
                case "--limit" -> a.limit = intArg(flag, val != null ? val : nextVal(argv, ++i, flag));
                case "--no-gate" -> a.noGate = true;
                case "--selftest" -> a.selftest = true;
                case "--strict" -> a.strict = true;
                case "--server-bin" -> a.serverBin = val != null ? val : nextVal(argv, ++i, flag);
                case "--model-path" -> a.modelPath = val != null ? val : nextVal(argv, ++i, flag);
                default -> {
                    System.err.println("usage: judge_fidelity.java [options]");
                    System.err.println("judge_fidelity.java: error: unrecognized arguments: " + arg);
                    System.exit(2);
                }
            }
        }
        return a;
    }

    public static void main(String[] argv) {
        System.exit(run(argv));
    }

    @SuppressWarnings("unchecked")
    static int run(String[] argv) {
        Args args = parseArgs(argv);
        if (args.selftest) return selftest(args);

        Path pairsPath = Paths.get(args.pairs);
        if (!Files.exists(pairsPath)) {
            System.err.println("ERROR: " + pairsPath + " not found");
            return 2;
        }
        Object parsedPairs;
        try {
            parsedPairs = jsonParse(Files.readString(pairsPath, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Object pairsObj = parsedPairs;
        if (pairsObj instanceof Map<?, ?> m) {
            Object rec = m.get("records");
            if (!pyTruthy(rec)) rec = m.get("pairs");
            if (!pyTruthy(rec)) rec = new ArrayList<>();
            pairsObj = rec;
        }
        if (!(pairsObj instanceof List<?>) || ((List<?>) pairsObj).isEmpty()) {
            System.err.println("ERROR: " + pairsPath + " must contain a list of pair records "
                + "(see paragraph_triage.py --soft-only / --hard-only output)");
            return 2;
        }
        List<Map<String, Object>> pairs = new ArrayList<>();
        for (Object p : (List<?>) pairsObj) pairs.add((Map<String, Object>) p);
        pairs.sort((a, b) -> {
            double sa = toDouble(a.getOrDefault("score", 0L));
            double sb = toDouble(b.getOrDefault("score", 0L));
            int c = Double.compare(sb, sa);
            if (c != 0) return c;
            return ((String) a.get("post")).compareTo((String) b.get("post"));
        });

        Path outPath = Paths.get(args.out);
        try {
            if (outPath.getParent() != null) Files.createDirectories(outPath.getParent());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Set<String> done = new LinkedHashSet<>();
        if (Files.exists(outPath)) {
            try {
                for (String line : splitLines(Files.readString(outPath, StandardCharsets.UTF_8))) {
                    try {
                        Object rowObj = jsonParse(line);
                        if (!(rowObj instanceof Map<?, ?> row)) continue;
                        if (!"ERROR".equals(row.get("verdict"))) {
                            if (!row.containsKey("id")) continue;
                            done.add((String) row.get("id"));
                        }
                    } catch (Exception ignored) {
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        List<Map<String, Object>> todo = new ArrayList<>();
        for (Map<String, Object> p : pairs) {
            if (!done.contains((String) p.get("id"))) todo.add(p);
        }
        pairs = todo;
        if (args.limit != null && args.limit != 0) {
            int n = args.limit;
            if (n > 0) pairs = new ArrayList<>(pairs.subList(0, Math.min(n, pairs.size())));
            else {
                int keep = Math.max(0, pairs.size() + n);
                pairs = new ArrayList<>(pairs.subList(0, keep));
            }
        }
        System.out.println(pairs.size() + " pairs to judge (" + done.size() + " already done)");
        if (pairs.isEmpty()) return 0;

        if (!args.noGate && !waitForVram(args.minFreeMib, args.pollSeconds, args.maxWaitMinutes)) {
            return 3;
        }

        Server server = null;
        String baseUrl = args.baseUrl, apiKey = args.apiKey;
        ModelClient client = new ModelClient(new ModelConfig(baseUrl, apiKey, args.model, 180, 1));
        if (!client.healthy()) {
            if (args.serverBin != null && args.modelPath != null) {
                server = new DirectServer(args.serverBin, args.modelPath, args.port, args.context,
                    Math.max(2, args.jobs));
            } else {
                server = new LocalServer(args.model, args.ggufVariant, args.port, args.context,
                    Math.max(2, args.jobs));
            }
            try {
                server.start();
            } catch (Exception e) {
                server.stop();
                throw e;
            }
            baseUrl = server.baseUrl();
            apiKey = server.apiKey();
            System.out.println("[judge] model ready at " + baseUrl);
            client = new ModelClient(new ModelConfig(baseUrl, apiKey, args.model, 180, 1));
        }

        Map<String, Integer> counts = new LinkedHashMap<>();
        final Object lock = new Object();
        int written = 0;
        ExecutorService pool = Executors.newFixedThreadPool(args.jobs);
        try (BufferedWriter sink = Files.newBufferedWriter(outPath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE)) {
            ExecutorCompletionService<Map<String, Object>> cs = new ExecutorCompletionService<>(pool);
            final ModelClient fc = client;
            for (Map<String, Object> pair : pairs) {
                cs.submit(() -> judgePair(fc, pair, args.model));
            }
            int total = pairs.size();
            for (int index = 1; index <= total; index++) {
                Map<String, Object> result;
                try {
                    result = cs.take().get();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                synchronized (lock) {
                    sink.write(jsonDumps(result, false, -1));
                    sink.write("\n");
                    sink.flush();
                    written++;
                    String verdict = String.valueOf(result.get("verdict"));
                    counts.merge(verdict, 1, Integer::sum);
                    if (index % 25 == 0 || index == total) {
                        System.out.println("[judge] " + index + "/" + total + " " + pyRepr(counts));
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            pool.shutdownNow();
            if (server != null) server.stop();
        }

        System.out.println("wrote " + written + " verdicts to " + outPath);
        System.out.println("verdict totals: " + pyRepr(counts));
        if (args.strict && counts.getOrDefault("CONTRADICTS", 0) != 0) return 1;
        if (args.strict && counts.getOrDefault("ERROR", 0) != 0) {
            System.err.println("ERROR: " + counts.get("ERROR") + " paragraph(s) could not be judged; rerun to retry");
            return 1;
        }
        return 0;
    }

    static double toDouble(Object o) {
        if (o instanceof Number n) return n.doubleValue();
        if (o instanceof String s) return Double.parseDouble(s);
        if (o == null) throw new RuntimeException("float() argument must be a string or a real number, not 'NoneType'");
        throw new RuntimeException("cannot convert to float: " + o);
    }
}
