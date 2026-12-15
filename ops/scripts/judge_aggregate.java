// judge_aggregate.java — Aggregate big-model fidelity verdicts into per-post fix worklists.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/judge_aggregate.py (port; same CLI, output, exit codes).
//   Why: no Python in the repo unless a hard blocker makes Java impossible; a JDK-only
//     JSON reader/writer covers the JSONL verdict log, worklist, briefs and index.
//   Verify: java --source 25 ops/scripts/judge_aggregate.java --selftest
//   Expected: "5/5 pass", exit 0. Real run prints "N posts flagged, M paragraphs".
//   Warn/strict: --strict exits 1 when any CONTRADICTS verdict exists (figures mode:
//     when any candidate exists). Missing inputs exit 2. Writes only under --out/--json.
//
// New capability — `judge_fidelity.py` writes one JSONL row per paragraph pair;
// a fix agent needs the rows for *one post* in one readable file. This script
// does that grouping, so a per-post agent gets a bounded brief instead of the
// whole verdict log.
//
// `--figures` reuses the same grouping on the calque worklist from
// `cross_check.py --figures`, so a `translation-auditor` gets one per-post brief
// carrying the English source, both target renderings, and the figure candidates
// that fired — the evidence it needs to judge transferred figures of speech.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

public class judge_aggregate {
    // ------------------------------------------------------------------
    // JSON parser (LinkedHashMap order, Long/Double numbers)
    // ------------------------------------------------------------------

    static final class JsonError extends RuntimeException {
        JsonError(String m) { super(m); }
    }

    static final class JsonParser {
        final String s;
        int i = 0;
        JsonParser(String s) { this.s = s; }

        static Object parse(String text) {
            JsonParser p = new JsonParser(text);
            p.ws();
            Object v = p.value();
            p.ws();
            if (p.i < p.s.length()) throw new JsonError("extra data at " + p.i);
            return v;
        }

        void ws() {
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') i++;
                else break;
            }
        }

        char peek() {
            if (i >= s.length()) throw new JsonError("unexpected end of JSON");
            return s.charAt(i);
        }

        Object value() {
            ws();
            char c = peek();
            return switch (c) {
                case '{' -> object();
                case '[' -> array();
                case '"' -> string();
                case 't' -> literal("true", Boolean.TRUE);
                case 'f' -> literal("false", Boolean.FALSE);
                case 'n' -> literal("null", null);
                default -> number();
            };
        }

        Object literal(String word, Object val) {
            if (!s.startsWith(word, i)) throw new JsonError("bad literal at " + i);
            i += word.length();
            return val;
        }

        Map<String, Object> object() {
            i++;
            LinkedHashMap<String, Object> m = new LinkedHashMap<>();
            ws();
            if (peek() == '}') { i++; return m; }
            while (true) {
                ws();
                if (peek() != '"') throw new JsonError("expected string key at " + i);
                String k = string();
                ws();
                if (peek() != ':') throw new JsonError("expected ':' at " + i);
                i++;
                Object v = value();
                m.put(k, v);
                ws();
                char c = peek();
                if (c == ',') { i++; continue; }
                if (c == '}') { i++; return m; }
                throw new JsonError("expected ',' or '}' at " + i);
            }
        }

        List<Object> array() {
            i++;
            ArrayList<Object> a = new ArrayList<>();
            ws();
            if (peek() == ']') { i++; return a; }
            while (true) {
                a.add(value());
                ws();
                char c = peek();
                if (c == ',') { i++; continue; }
                if (c == ']') { i++; return a; }
                throw new JsonError("expected ',' or ']' at " + i);
            }
        }

        String string() {
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (i >= s.length()) throw new JsonError("bad escape");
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
                            if (i + 4 > s.length()) throw new JsonError("bad unicode escape");
                            int cp = Integer.parseInt(s.substring(i, i + 4), 16);
                            sb.append((char) cp);
                            i += 4;
                        }
                        default -> throw new JsonError("bad escape \\" + e);
                    }
                } else {
                    if (c < 0x20) throw new JsonError("control character in string");
                    sb.append(c);
                }
            }
            throw new JsonError("unterminated string");
        }

        Object number() {
            int start = i;
            if (i < s.length() && s.charAt(i) == '-') i++;
            while (i < s.length()) {
                char c = s.charAt(i);
                if ((c >= '0' && c <= '9') || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') i++;
                else break;
            }
            if (i == start) throw new JsonError("unexpected character at " + i);
            String t = s.substring(start, i);
            if (t.contains(".") || t.contains("e") || t.contains("E")) {
                return Double.parseDouble(t);
            }
            try {
                return Long.parseLong(t);
            } catch (NumberFormatException e) {
                return new java.math.BigInteger(t);
            }
        }
    }

    static String jsonEscape(String s, boolean ensureAscii) {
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
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else if (ensureAscii && c > 0x7e) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }

    static String jsonNumber(Object v) {
        if (v instanceof Double || v instanceof Float) {
            double d = ((Number) v).doubleValue();
            if (Double.isNaN(d)) return "NaN";
            if (Double.isInfinite(d)) return d > 0 ? "Infinity" : "-Infinity";
            return Double.toString(d);
        }
        return v.toString();
    }

    static String jsonCompact(Object v) {
        if (v == null) return "null";
        if (v instanceof Boolean b) return b ? "true" : "false";
        if (v instanceof String s) return jsonEscape(s, false);
        if (v instanceof Number n) return jsonNumber(n);
        if (v instanceof List<?> l) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(jsonCompact(l.get(i)));
            }
            return sb.append("]").toString();
        }
        if (v instanceof Map<?, ?> m) {
            StringBuilder sb = new StringBuilder("{");
            int i = 0;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (i++ > 0) sb.append(", ");
                sb.append(jsonEscape(pyStr(e.getKey()), false)).append(": ").append(jsonCompact(e.getValue()));
            }
            return sb.append("}").toString();
        }
        return jsonEscape(pyStr(v), false);
    }

    static String jsonPretty(Object v, int level) {
        String pad = " ".repeat(level);
        String pad2 = " ".repeat(level + 1);
        if (v == null) return "null";
        if (v instanceof Boolean b) return b ? "true" : "false";
        if (v instanceof String s) return jsonEscape(s, false);
        if (v instanceof Number n) return jsonNumber(n);
        if (v instanceof List<?> l) {
            if (l.isEmpty()) return "[]";
            StringBuilder sb = new StringBuilder("[\n");
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) sb.append(",\n");
                sb.append(pad2).append(jsonPretty(l.get(i), level + 1));
            }
            return sb.append('\n').append(pad).append(']').toString();
        }
        if (v instanceof Map<?, ?> m) {
            if (m.isEmpty()) return "{}";
            StringBuilder sb = new StringBuilder("{\n");
            int i = 0;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (i++ > 0) sb.append(",\n");
                sb.append(pad2).append(jsonEscape(pyStr(e.getKey()), false)).append(": ")
                  .append(jsonPretty(e.getValue(), level + 1));
            }
            return sb.append('\n').append(pad).append('}').toString();
        }
        return jsonEscape(pyStr(v), false);
    }

    static String pyStr(Object v) {
        if (v == null) return "None";
        if (v instanceof Boolean b) return b ? "True" : "False";
        if (v instanceof String s) return s;
        if (v instanceof Double || v instanceof Float) return Double.toString(((Number) v).doubleValue());
        if (v instanceof Number n) return n.toString();
        if (v instanceof List<?> l) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) sb.append(", ");
                Object x = l.get(i);
                if (x instanceof String s) sb.append("'").append(s).append("'");
                else sb.append(pyStr(x));
            }
            return sb.append("]").toString();
        }
        if (v instanceof Map<?, ?> m) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!first) sb.append(", ");
                first = false;
                sb.append("'").append(e.getKey()).append("': ");
                Object x = e.getValue();
                if (x instanceof String s) sb.append("'").append(s).append("'");
                else sb.append(pyStr(x));
            }
            return sb.append("}").toString();
        }
        return String.valueOf(v);
    }

    static boolean pyTruthy(Object v) {
        if (v == null) return false;
        if (v instanceof Boolean b) return b;
        if (v instanceof String s) return !s.isEmpty();
        if (v instanceof Number n) return n.doubleValue() != 0.0;
        if (v instanceof List<?> l) return !l.isEmpty();
        if (v instanceof Map<?, ?> m) return !m.isEmpty();
        return true;
    }

    static String strip(String s) {
        int a = 0, b = s.length();
        while (a < b && isPySpace(s.charAt(a))) a++;
        while (b > a && isPySpace(s.charAt(b - 1))) b--;
        return s.substring(a, b);
    }

    static boolean isPySpace(char c) {
        return Character.isWhitespace(c) || c == '\u001c' || c == '\u001d' || c == '\u001e' || c == '\u001f' || c == '\u0085';
    }

    static Map<String, Object> asMap(Object o) {
        if (o instanceof Map<?, ?> m) {
            @SuppressWarnings("unchecked")
            Map<String, Object> r = (Map<String, Object>) m;
            return r;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> asRows(Object o) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (o instanceof List<?> l) {
            for (Object x : l) out.add((Map<String, Object>) x);
        }
        return out;
    }

    static Object get(Map<String, Object> m, String k) { return m.get(k); }

    static String strField(Map<String, Object> m, String k) {
        Object v = m.get(k);
        if (v == null) return null;
        return v instanceof String s ? s : pyStr(v);
    }

    static int compareBlocks(Map<String, Object> a, Map<String, Object> b) {
        Object x = a.get("block");
        Object y = b.get("block");
        if (x instanceof Number nx && y instanceof Number ny) {
            return Double.compare(nx.doubleValue(), ny.doubleValue());
        }
        if (x instanceof String sx && y instanceof String sy) return sx.compareTo(sy);
        return pyStr(x).compareTo(pyStr(y));
    }

    static String renderPost(String post, List<Map<String, Object>> rows) {
        List<String> lines = new ArrayList<>();
        lines.add("POST: " + post);
        lines.add("");
        Map<String, List<Map<String, Object>>> byLang = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String lang = pyStr(row.get("lang"));
            byLang.computeIfAbsent(lang, k -> new ArrayList<>()).add(row);
        }
        for (String lang : new String[] { "es", "pt" }) {
            if (!byLang.containsKey(lang)) continue;
            List<Map<String, Object>> langRows = new ArrayList<>(byLang.get(lang));
            langRows.sort(judge_aggregate::compareBlocks);
            lines.add("## " + lang.toUpperCase(java.util.Locale.ROOT) + " \u2014 " + langRows.size() + " flagged paragraph(s)");
            lines.add("");
            for (Map<String, Object> row : langRows) {
                lines.add("### block " + pyStr(row.get("block")) + " \u2014 " + pyStr(row.get("verdict")));
                lines.add("");
                lines.add("EN SOURCE:");
                lines.add(strip(pyStr(row.get("en"))));
                lines.add("");
                lines.add(lang.toUpperCase(java.util.Locale.ROOT) + " CURRENT:");
                lines.add(strip(pyStr(row.get("target"))));
                lines.add("");
                if (pyTruthy(row.get("missing"))) {
                    lines.add("JUDGE says missing: " + jsonCompact(row.get("missing")));
                }
                if (pyTruthy(row.get("added"))) {
                    lines.add("JUDGE says added: " + jsonCompact(row.get("added")));
                }
                if (pyTruthy(row.get("fix"))) {
                    lines.add("JUDGE suggested fix: " + pyStr(row.get("fix")));
                }
                if (pyTruthy(row.get("triage_signals"))) {
                    lines.add("MECHANICAL signals: " + jsonCompact(row.get("triage_signals")));
                }
                lines.add("");
            }
        }
        return String.join("\n", lines);
    }

    static String joinColumn(List<?> values) {
        StringBuilder sb = new StringBuilder();
        if (values != null) {
            for (int i = 0; i < values.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(pyStr(values.get(i)));
            }
        }
        return sb.toString();
    }

    static String renderFiguresPost(String post, List<Map<String, Object>> rows) {
        List<String> lines = new ArrayList<>();
        lines.add("POST: " + post);
        lines.add("");
        lines.add(rows.size() + " paragraph(s) with an English figure-of-speech candidate. "
            + "For each: decide whether the target renderings carry the MEANING with "
            + "an idiomatic target expression, or transfer the English figure "
            + "word-for-word (a calque). Report only confirmed calques.");
        lines.add("");
        List<Map<String, Object>> sorted = new ArrayList<>(rows);
        sorted.sort(judge_aggregate::compareBlocks);
        for (Map<String, Object> row : sorted) {
            Object candObj = row.containsKey("figure_candidates") ? row.get("figure_candidates") : List.of();
            Object labObj = row.containsKey("figure_labels") ? row.get("figure_labels") : List.of();
            String cands = joinColumn(asList(candObj));
            String labels = joinColumn(asList(labObj));
            lines.add("### block " + pyStr(row.get("block")) + " \u2014 score " + pyStr(row.get("score")));
            lines.add("FIGURES: " + cands + "  (" + labels + ")");
            if (row.get("es_pt_closeness") != null) {
                lines.add("ES/PT lexical closeness: " + pyStr(row.get("es_pt_closeness")));
            }
            lines.add("");
            lines.add("EN SOURCE:");
            lines.add(strip(pyStr(row.get("en"))));
            lines.add("");
            lines.add("ES CURRENT:");
            Object es = row.get("es");
            lines.add(strip(pyTruthy(es) ? pyStr(es) : "(missing)"));
            lines.add("");
            lines.add("PT CURRENT:");
            Object pt = row.get("pt");
            lines.add(strip(pyTruthy(pt) ? pyStr(pt) : "(missing)"));
            lines.add("");
        }
        return String.join("\n", lines);
    }

    static List<?> asList(Object o) {
        return o instanceof List<?> l ? l : List.of();
    }

    static void deleteOldMd(Path out) throws IOException {
        try (Stream<Path> s = Files.list(out)) {
            for (Path p : (Iterable<Path>) s::iterator) {
                if (p.getFileName().toString().endsWith(".md")) Files.deleteIfExists(p);
            }
        }
    }

    static int runFigures(String outArg, String jsonArg, String figuresJson, boolean strict) throws IOException {
        Path path = Path.of(figuresJson);
        if (!Files.exists(path)) {
            System.err.println("ERROR: " + path + " not found; run cross_check.py --figures first");
            return 2;
        }
        Object worklist = JsonParser.parse(Files.readString(path, StandardCharsets.UTF_8));
        Object recordsObj = worklist instanceof Map<?, ?> m ? ((Map<?, ?>) m).get("records") : worklist;
        if (!(recordsObj instanceof List<?> recordsRaw) || recordsRaw.isEmpty()) {
            System.err.println("ERROR: " + path + " contains no candidate records");
            return 2;
        }
        List<Map<String, Object>> records = asRows(recordsRaw);
        Map<String, List<Map<String, Object>>> byPost = new LinkedHashMap<>();
        for (Map<String, Object> row : records) {
            String post = pyStr(row.get("post"));
            byPost.computeIfAbsent(post, k -> new ArrayList<>()).add(row);
        }
        Path out = Path.of(outArg);
        Files.createDirectories(out);
        deleteOldMd(out);
        Map<String, Object> index = new LinkedHashMap<>();
        List<String> posts = new ArrayList<>(byPost.keySet());
        Collections.sort(posts);
        for (String post : posts) {
            List<Map<String, Object>> postRows = byPost.get(post);
            String slug = post.replace("/", "-");
            Files.writeString(out.resolve(slug + ".md"), renderFiguresPost(post, postRows), StandardCharsets.UTF_8);
            index.put(post, (long) postRows.size());
        }
        LinkedHashMap<String, Object> doc = new LinkedHashMap<>();
        doc.put("posts", index);
        doc.put("candidates", (long) records.size());
        Files.writeString(Path.of(jsonArg), jsonPretty(doc, 0), StandardCharsets.UTF_8);
        System.out.println(posts.size() + " posts, " + records.size() + " candidate paragraph(s) -> " + out);
        List<Map.Entry<String, Object>> entries = new ArrayList<>(index.entrySet());
        entries.sort((a, b) -> {
            long ca = ((Number) a.getValue()).longValue();
            long cb = ((Number) b.getValue()).longValue();
            return Long.compare(cb, ca);
        });
        for (int i = 0; i < Math.min(15, entries.size()); i++) {
            Map.Entry<String, Object> e = entries.get(i);
            System.out.println(String.format("  %3d  %s", ((Number) e.getValue()).longValue(), e.getKey()));
        }
        if (strict && !records.isEmpty()) return 1;
        return 0;
    }

    static int selftest() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(row("a/x", "es", 1L, "DRIFT", "e", "t"));
        rows.add(row("a/x", "pt", 2L, "CONTRADICTS", "e", "t"));
        rows.add(row("a/x", "es", 3L, "FAITHFUL", "e", "t"));
        rows.add(row("b/y", "es", 0L, "ERROR", "e", "t"));
        rows.add(row("b/y", "es", 1L, "OMIT", "e", "t"));
        List<Map<String, Object>> flagged = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            Object v = r.get("verdict");
            if (!"FAITHFUL".equals(v) && !"ERROR".equals(v)) flagged.add(r);
        }
        Set<String> posts = new LinkedHashSet<>();
        for (Map<String, Object> r : flagged) posts.add(strField(r, "post"));
        boolean detects = false;
        for (Map<String, Object> r : rows) if ("CONTRADICTS".equals(r.get("verdict"))) detects = true;
        List<Map<String, Object>> first2 = flagged.subList(0, Math.min(2, flagged.size()));
        List<Map<String, Object>> checks = new ArrayList<>();
        checks.add(check("excludes FAITHFUL and ERROR", flagged.size() == 3));
        checks.add(check("groups by post", posts.equals(new LinkedHashSet<>(List.of("a/x", "b/y")))));
        checks.add(check("detects CONTRADICTS", detects));
        checks.add(check("renders EN source", renderPost("a/x", first2).contains("EN SOURCE:")));
        checks.add(check("renders verdict heading", renderPost("a/x", flagged).contains("### block 1")));
        int passed = 0;
        for (Map<String, Object> c : checks) {
            boolean ok = (Boolean) c.get("ok");
            System.out.println(String.format("  %-32s %s", c.get("name"), ok ? "PASS" : "FAIL"));
            if (ok) passed++;
        }
        System.out.println(passed + "/" + checks.size() + " pass");
        return passed == checks.size() ? 0 : 1;
    }

    static Map<String, Object> row(String post, String lang, long block, String verdict, String en, String target) {
        LinkedHashMap<String, Object> m = new LinkedHashMap<>();
        m.put("post", post);
        m.put("lang", lang);
        m.put("block", block);
        m.put("verdict", verdict);
        m.put("en", en);
        m.put("target", target);
        return m;
    }

    static Map<String, Object> check(String name, boolean ok) {
        LinkedHashMap<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("ok", ok);
        return m;
    }

    static String helpText() {
        return "usage: judge_aggregate.java [-h] [--verdicts VERDICTS] [--pairs PAIRS]\n"
            + "                             [--out OUT] [--json JSON] [--selftest] [--strict]\n"
            + "                             [--figures] [--figures-json FIGURES_JSON]\n\n"
            + "Aggregate big-model fidelity verdicts into per-post fix worklists.\n";
    }

    static void argError(String msg) {
        System.err.println("usage: judge_aggregate.java [-h] [--verdicts VERDICTS] [--pairs PAIRS] [--out OUT] [--json JSON] [--selftest] [--strict] [--figures] [--figures-json FIGURES_JSON]");
        System.err.println("judge_aggregate.java: error: " + msg);
        System.exit(2);
    }

    public static void main(String[] args) throws Exception {
        String verdicts = "tmp/judge/verdicts.jsonl";
        String pairs = "tmp/judge/semantic-sweep.json";
        String out = "tmp/judge/flagged";
        String json = "tmp/judge/flagged.json";
        String figuresJson = "tmp/figures.json";
        boolean selftest = false;
        boolean strict = false;
        boolean figures = false;
        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            if (a.equals("-h") || a.equals("--help")) { System.out.print(helpText()); return; }
            else if (a.equals("--selftest")) selftest = true;
            else if (a.equals("--strict")) strict = true;
            else if (a.equals("--figures")) figures = true;
            else if (a.equals("--verdicts") || a.startsWith("--verdicts=")) {
                if (a.startsWith("--verdicts=")) verdicts = a.substring("--verdicts=".length());
                else if (i + 1 < args.length) verdicts = args[++i];
                else argError("argument --verdicts: expected one argument");
            } else if (a.equals("--pairs") || a.startsWith("--pairs=")) {
                if (a.startsWith("--pairs=")) pairs = a.substring("--pairs=".length());
                else if (i + 1 < args.length) pairs = args[++i];
                else argError("argument --pairs: expected one argument");
            } else if (a.equals("--out") || a.startsWith("--out=")) {
                if (a.startsWith("--out=")) out = a.substring("--out=".length());
                else if (i + 1 < args.length) out = args[++i];
                else argError("argument --out: expected one argument");
            } else if (a.equals("--json") || a.startsWith("--json=")) {
                if (a.startsWith("--json=")) json = a.substring("--json=".length());
                else if (i + 1 < args.length) json = args[++i];
                else argError("argument --json: expected one argument");
            } else if (a.equals("--figures-json") || a.startsWith("--figures-json=")) {
                if (a.startsWith("--figures-json=")) figuresJson = a.substring("--figures-json=".length());
                else if (i + 1 < args.length) figuresJson = args[++i];
                else argError("argument --figures-json: expected one argument");
            } else argError("unrecognized arguments: " + a);
        }
        if (selftest) System.exit(selftest());
        if (figures) System.exit(runFigures(out, json, figuresJson, strict));

        Path path = Path.of(verdicts);
        if (!Files.exists(path)) {
            System.err.println("ERROR: " + path + " not found");
            System.exit(2);
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (String line : Files.readString(path, StandardCharsets.UTF_8).split("\n", -1)) {
            if (line.endsWith("\r")) line = line.substring(0, line.length() - 1);
            if (!strip(line).isEmpty()) rows.add(asMap(JsonParser.parse(line)));
        }
        Path pairsPath = Path.of(pairs);
        if (!Files.exists(pairsPath)) {
            System.err.println("ERROR: " + pairsPath + " not found (needed to attach paragraph text)");
            System.exit(2);
        }
        Object worklist = JsonParser.parse(Files.readString(pairsPath, StandardCharsets.UTF_8));
        if (worklist instanceof Map<?, ?> wm) {
            Object rec = wm.get("records");
            if (pyTruthy(rec)) worklist = rec;
            else {
                Object p = wm.get("pairs");
                worklist = pyTruthy(p) ? p : List.of();
            }
        }
        if (!(worklist instanceof List<?>) || ((List<?>) worklist).isEmpty()) {
            System.err.println("ERROR: " + pairsPath + " must contain a list of pair records");
            System.exit(2);
        }
        List<?> workList = (List<?>) worklist;
        Map<Object, Map<String, Object>> lookup = new LinkedHashMap<>();
        for (Object entryObj : workList) {
            Map<String, Object> entry = asMap(entryObj);
            if (entry == null || !entry.containsKey("id")) {
                System.err.println("ERROR: " + pairsPath + " contains an entry without an 'id' field");
                System.exit(2);
            }
            lookup.put(entry.get("id"), entry);
        }
        List<Map<String, Object>> flagged = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            Object v = r.get("verdict");
            if (!"FAITHFUL".equals(v) && !"ERROR".equals(v)) flagged.add(r);
        }
        List<Object> missingText = new ArrayList<>();
        for (Map<String, Object> r : flagged) {
            if (!lookup.containsKey(r.get("id"))) missingText.add(r.get("id"));
        }
        if (!missingText.isEmpty()) {
            System.err.println("ERROR: " + missingText.size() + " flagged verdict(s) are absent from "
                + pairsPath + " (first: " + pyStr(missingText.get(0)) + "); regenerate the worklist");
            System.exit(2);
        }
        for (Map<String, Object> row : flagged) {
            Map<String, Object> pair = lookup.get(row.get("id"));
            if (!row.containsKey("en")) row.put("en", pair.get("en"));
            if (!row.containsKey("target")) row.put("target", pair.get("target"));
        }
        Map<String, List<Map<String, Object>>> byPost = new LinkedHashMap<>();
        for (Map<String, Object> row : flagged) {
            String post = pyStr(row.get("post"));
            byPost.computeIfAbsent(post, k -> new ArrayList<>()).add(row);
        }
        Path outPath = Path.of(out);
        Files.createDirectories(outPath);
        deleteOldMd(outPath);
        Map<String, Object> index = new LinkedHashMap<>();
        List<String> posts = new ArrayList<>(byPost.keySet());
        Collections.sort(posts);
        for (String post : posts) {
            List<Map<String, Object>> postRows = byPost.get(post);
            String slug = post.replace("/", "-");
            Files.writeString(outPath.resolve(slug + ".md"), renderPost(post, postRows), StandardCharsets.UTF_8);
            LinkedHashMap<String, Object> counts = new LinkedHashMap<>();
            for (Map<String, Object> r : postRows) {
                String verdict = pyStr(r.get("verdict"));
                long c = counts.containsKey(verdict) ? ((Number) counts.get(verdict)).longValue() : 0L;
                counts.put(verdict, c + 1);
            }
            index.put(post, counts);
        }
        LinkedHashMap<String, Object> globalCounts = new LinkedHashMap<>();
        for (Map<String, Object> r : flagged) {
            String verdict = pyStr(r.get("verdict"));
            long c = globalCounts.containsKey(verdict) ? ((Number) globalCounts.get(verdict)).longValue() : 0L;
            globalCounts.put(verdict, c + 1);
        }
        LinkedHashMap<String, Object> doc = new LinkedHashMap<>();
        doc.put("posts", index);
        doc.put("counts", globalCounts);
        Files.writeString(Path.of(json), jsonPretty(doc, 0), StandardCharsets.UTF_8);
        System.out.println(posts.size() + " posts flagged, " + flagged.size() + " paragraphs");
        List<Map.Entry<String, Object>> entries = new ArrayList<>(index.entrySet());
        entries.sort((a, b) -> {
            long ca = sumCounts(a.getValue());
            long cb = sumCounts(b.getValue());
            return Long.compare(cb, ca);
        });
        for (int i = 0; i < Math.min(15, entries.size()); i++) {
            Map.Entry<String, Object> e = entries.get(i);
            Map<String, Object> counts = asMap(e.getValue());
            TreeMap<String, Object> sortedCounts = new TreeMap<>(counts);
            StringBuilder summary = new StringBuilder();
            boolean first = true;
            for (Map.Entry<String, Object> ce : sortedCounts.entrySet()) {
                if (!first) summary.append(", ");
                first = false;
                summary.append(ce.getKey()).append(' ').append(pyStr(ce.getValue()));
            }
            System.out.println(String.format("  %2d  %s  (%s)", sumCounts(e.getValue()), e.getKey(), summary));
        }
        boolean anyContradicts = false;
        for (Map<String, Object> r : flagged) if ("CONTRADICTS".equals(r.get("verdict"))) anyContradicts = true;
        System.exit(strict && anyContradicts ? 1 : 0);
    }

    static long sumCounts(Object countsObj) {
        long s = 0;
        if (countsObj instanceof Map<?, ?> m) {
            for (Object v : m.values()) if (v instanceof Number n) s += n.longValue();
        }
        return s;
    }

}
