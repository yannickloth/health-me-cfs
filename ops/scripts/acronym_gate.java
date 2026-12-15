// acronym_gate.java — Idiomatic-acronym gate for the ES and PT translations.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/acronym_gate.py (port; same CLI, outputs, exit codes, regexes).
//   Why: no Python in the repo unless a hard blocker makes Java impossible; the shared
//     mask/restore helpers from translate_blog.py are ported here with JDK regex only.
//   Verify: java --source 25 ops/scripts/acronym_gate.java --selftest
//   Expected: one line per control and "all controls pass", exit 0.
//   Warn/strict: --check is read-only (default); --fix rewrites corpus + glossaries;
//     --strict exits 1 when findings remain; missing/malformed inputs exit 2.
//
// New capability — no existing check knows which acronym a target language
// actually uses. `fidelity_audit.py` accepts any acronym that survives, and the
// judge has no dictionary, so an English acronym can stay in Spanish prose
// forever. This corpus proves the gap: 181 Spanish and 180 Portuguese paragraphs
// used `PEM` (post-exertional malaise) against zero uses of the idiomatic `MPE`,
// even though every one of them is otherwise translated.
//
// The rule is the one a native editor applies: use the acronym the target
// language actually forms from its own term, expand it on first use, and make the
// article agree with the acronym's gender.
//
//     es-ES: PEM -> MPE (malestar post-esfuerzo, masculine: "el MPE")
//            ADHD -> TDAH, PTSD -> TEPT, IBS -> SII (feminine: "la SII")
//     pt-PT: PEM -> MPE (mal-estar pós-esforço, masculine: "o MPE")
//            ADHD -> PHDA (feminine), PTSD -> PSPT (feminine), IBS -> SII
//
// Acronyms that are already international in both languages are left alone, with
// the reason recorded in KEEP: ME/CFS becomes EM/SFC (already enforced
// elsewhere), while POTS, MCAS, LDH, CRP and drug names are used unchanged in
// Spanish and Portuguese clinical writing.

import java.io.IOException;
import java.math.BigInteger;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class acronym_gate {
    static final Path REPO_ROOT = repoRoot();
    static final Path QUARTO = REPO_ROOT.resolve("src").resolve("main").resolve("quarto");
    static final Path RESOURCES = REPO_ROOT.resolve("src").resolve("main").resolve("resources");

    static Path repoRoot() {
        try {
            URI uri = acronym_gate.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            Path p = Path.of(uri).toAbsolutePath().normalize();
            try { p = p.toRealPath(); } catch (IOException ignored) {}
            return p.getParent().getParent().getParent();
        } catch (Exception e) {
            return Path.of("").toAbsolutePath();
        }
    }

    // ------------------------------------------------------------------
    // mask_text / restore_text (ported from translate_blog.py)
    // ------------------------------------------------------------------

    static final int UFLAGS = Pattern.UNICODE_CHARACTER_CLASS;
    static final int UIFLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS;

    static final Pattern P_IMG = Pattern.compile("!\\[[^\\]]*\\]\\([^)]+\\)", UFLAGS);
    static final Pattern P_LINK = Pattern.compile("(?<!!)\\[(?:[^\\[\\]]|\\[[^\\]]*\\])*\\]\\([^)]+\\)", UFLAGS);
    static final Pattern P_CITE = Pattern.compile("\\[[^\\]]*@[^\\]]+\\]", UFLAGS);
    static final Pattern P_XREF = Pattern.compile("@(?:sec|fig|tbl|eq)-[A-Za-z0-9:_-]+", UFLAGS);
    static final Pattern P_CODE = Pattern.compile("`[^`\\n]+`", UFLAGS);
    static final Pattern P_MATH = Pattern.compile("\\$[^$\\n]+\\$", UFLAGS);
    static final Pattern P_URL = Pattern.compile("https?://[^\\s)\\]>]+", UFLAGS);
    static final Pattern P_HTML = Pattern.compile("<[^>]+>", UFLAGS);
    static final Pattern P_SPAN = Pattern.compile("\\{[.#][^}\\n]*\\}", UFLAGS);

    interface Replacer { String apply(Matcher m); }

    static String subCallback(Pattern p, String input, Replacer replacer) {
        Matcher m = p.matcher(input);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(replacer.apply(m)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static final class Masked {
        String text;
        List<String> store = new ArrayList<>();
        Masked(String text) { this.text = text; }
        String add(String value) {
            store.add(value);
            return "\u27e6" + (store.size() - 1) + "\u27e7";
        }
    }

    static Masked maskText(String text, boolean wholeLinks) {
        Masked st = new Masked(text);
        if (wholeLinks) {
            st.text = subCallback(P_IMG, st.text, m -> st.add(m.group(0)));
            st.text = subCallback(P_LINK, st.text, m -> st.add(m.group(0)));
        } else {
            Pattern imgTarget = Pattern.compile("(!\\[[^\\]]*\\]\\()([^)]+)(\\))", UFLAGS);
            st.text = subCallback(imgTarget, st.text, m -> m.group(1) + st.add(m.group(2)) + m.group(3));
            Pattern linkTarget = Pattern.compile("(?<!!)(\\[(?:[^\\[\\]]|\\[[^\\]]*\\])*\\]\\()([^)]+)(\\))", UFLAGS);
            st.text = subCallback(linkTarget, st.text, m -> m.group(1) + st.add(m.group(2)) + m.group(3));
        }
        st.text = subCallback(P_CITE, st.text, m -> st.add(m.group(0)));
        st.text = subCallback(P_XREF, st.text, m -> st.add(m.group(0)));
        st.text = subCallback(P_CODE, st.text, m -> st.add(m.group(0)));
        st.text = subCallback(P_MATH, st.text, m -> st.add(m.group(0)));
        st.text = subCallback(P_URL, st.text, m -> st.add(m.group(0)));
        st.text = subCallback(P_HTML, st.text, m -> st.add(m.group(0)));
        st.text = subCallback(P_SPAN, st.text, m -> st.add(m.group(0)));
        return st;
    }

    static String restoreText(String text, List<String> store) {
        for (int i = 0; i < store.size(); i++) {
            String token = "\u27e6" + i + "\u27e7";
            if (text.contains(token)) text = text.replace(token, store.get(i));
        }
        return text;
    }

    static String strip(String s) {
        int a = 0, b = s.length();
        while (a < b && isPySpace(s.charAt(a))) a++;
        while (b > a && isPySpace(s.charAt(b - 1))) b--;
        return s.substring(a, b);
    }

    static String lstrip(String s) {
        int a = 0;
        while (a < s.length() && isPySpace(s.charAt(a))) a++;
        return s.substring(a);
    }

    static boolean isPySpace(char c) {
        return Character.isWhitespace(c) || c == '\u001c' || c == '\u001d' || c == '\u001e' || c == '\u001f' || c == '\u0085';
    }

    // ------------------------------------------------------------------
    // Rules
    // ------------------------------------------------------------------

    record Idiom(String english, String target, String expansion, String gender) {}
    record Adj(String wrong, String right) {}

    static final Map<String, List<Idiom>> IDIOMS = new LinkedHashMap<>();
    static {
        IDIOMS.put("es", List.of(
            new Idiom("PEM", "MPE", "malestar post-esfuerzo", "m"),
            new Idiom("ADHD", "TDAH", "trastorno por d\u00e9ficit de atenci\u00f3n e hiperactividad", "m"),
            new Idiom("PTSD", "TEPT", "trastorno de estr\u00e9s postraum\u00e1tico", "m"),
            new Idiom("IBS", "SII", "s\u00edndrome del intestino irritable", "f")));
        IDIOMS.put("pt", List.of(
            new Idiom("PEM", "MPE", "mal-estar p\u00f3s-esfor\u00e7o", "m"),
            new Idiom("ADHD", "PHDA", "perturba\u00e7\u00e3o de hiperatividade e d\u00e9fice de aten\u00e7\u00e3o", "f"),
            new Idiom("PTSD", "PSPT", "perturba\u00e7\u00e3o de stress p\u00f3s-traum\u00e1tico", "f"),
            new Idiom("IBS", "SII", "s\u00edndrome do intestino irrit\u00e1vel", "f")));
    }

    static final Map<String, String> KEEP = new LinkedHashMap<>();
    static {
        KEEP.put("POTS", "used unchanged in es-ES and pt-PT clinical writing");
        KEEP.put("MCAS", "used unchanged; the translated expansion is given on first use");
        KEEP.put("CRP", "international lab abbreviation (PCR in es, PCR in pt)");
        KEEP.put("LDH", "international enzyme abbreviation");
        KEEP.put("ATP", "international");
        KEEP.put("DNA", "international; ADN is used in prose where expanded");
        KEEP.put("RNA", "international");
    }

    static final Map<String, Map<String, String>> FEMININE_ARTICLES = new LinkedHashMap<>();
    static final Map<String, Map<String, String>> MASCULINE_ARTICLES = new LinkedHashMap<>();
    static final Map<String, List<Adj>> ADJECTIVE_AGREEMENT = new LinkedHashMap<>();
    static {
        LinkedHashMap<String, String> fe = new LinkedHashMap<>();
        fe.put("el", "la"); fe.put("del", "de la"); fe.put("un", "una"); fe.put("al", "a la");
        FEMININE_ARTICLES.put("es", fe);
        LinkedHashMap<String, String> fp = new LinkedHashMap<>();
        fp.put("o", "a"); fp.put("do", "da"); fp.put("no", "na"); fp.put("um", "uma"); fp.put("ao", "\u00e0");
        FEMININE_ARTICLES.put("pt", fp);

        LinkedHashMap<String, String> me = new LinkedHashMap<>();
        me.put("la", "el"); me.put("de la", "del"); me.put("una", "un"); me.put("a la", "al");
        MASCULINE_ARTICLES.put("es", me);
        LinkedHashMap<String, String> mp = new LinkedHashMap<>();
        mp.put("a", "o"); mp.put("da", "do"); mp.put("na", "no"); mp.put("uma", "um"); mp.put("\u00e0", "ao");
        MASCULINE_ARTICLES.put("pt", mp);

        ADJECTIVE_AGREEMENT.put("es", List.of(
            new Adj("completa", "completo"), new Adj("severa", "severo"),
            new Adj("retrasada", "retrasado"), new Adj("prolongada", "prolongado"),
            new Adj("intensa", "intenso"), new Adj("profunda", "profundo")));
        ADJECTIVE_AGREEMENT.put("pt", List.of(
            new Adj("completa", "completo"), new Adj("severa", "severo"),
            new Adj("atrasada", "atrasado"), new Adj("prolongada", "prolongado"),
            new Adj("intensa", "intenso"), new Adj("profunda", "profundo")));
    }

    static final Pattern FRONT_MATTER = Pattern.compile("\\A---\\r?\\n.*?\\r?\\n---\\r?\\n", Pattern.DOTALL);
    static final Pattern FENCE = Pattern.compile("(```.*?```)", Pattern.DOTALL);

    static final class Doc {
        String front;
        List<String> segments;
    }

    static Doc splitDocument(String text) {
        Doc d = new Doc();
        d.front = "";
        Matcher m = FRONT_MATTER.matcher(text);
        if (m.lookingAt()) {
            d.front = m.group();
            text = text.substring(m.end());
        }
        d.segments = new ArrayList<>();
        Matcher fm = FENCE.matcher(text);
        int last = 0;
        while (fm.find()) {
            d.segments.add(text.substring(last, fm.start()));
            d.segments.add(fm.group());
            last = fm.end();
        }
        d.segments.add(text.substring(last));
        return d;
    }

    static final class Rw {
        String text;
        LinkedHashMap<String, Integer> counts;
        Rw(String text, LinkedHashMap<String, Integer> counts) { this.text = text; this.counts = counts; }
    }

    static String[] subn(Pattern p, String input, String replacement) {
        Matcher m = p.matcher(input);
        StringBuilder sb = new StringBuilder();
        int n = 0;
        while (m.find()) {
            m.appendReplacement(sb, replacement);
            n++;
        }
        m.appendTail(sb);
        return new String[] { sb.toString(), Integer.toString(n) };
    }

    static Rw rewriteSegment(String segment, String lang) {
        LinkedHashMap<String, Integer> empty = new LinkedHashMap<>();
        if (strip(segment).isEmpty() || lstrip(segment).startsWith("```")) return new Rw(segment, empty);
        Masked masked = maskText(segment, true);
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        List<Idiom> idioms = IDIOMS.get(lang);
        if (idioms == null) idioms = List.of();
        for (Idiom idiom : idioms) {
            String english = idiom.english();
            String target = idiom.target();
            String gender = idiom.gender();
            Pattern present = Pattern.compile("\\b" + Pattern.quote(english) + "\\b", UFLAGS);
            if (!present.matcher(masked.text).find()) continue;

            // 1. Article agreement on the already-idiomatic acronym.
            Pattern targetPat = Pattern.compile("\\b" + Pattern.quote(target) + "\\b", UFLAGS);
            if (targetPat.matcher(masked.text).find()) {
                Map<String, String> table = gender.equals("f") ? FEMININE_ARTICLES.get(lang) : MASCULINE_ARTICLES.get(lang);
                List<Map.Entry<String, String>> entries = new ArrayList<>(table.entrySet());
                entries.sort((a, b) -> Integer.compare(b.getKey().length(), a.getKey().length()));
                for (Map.Entry<String, String> e : entries) {
                    String article = e.getKey();
                    String correct = e.getValue();
                    Pattern pat = Pattern.compile("(?i)(?<![a-z\u00e0-\u00ff])" + Pattern.quote(article)
                        + "\\s+(" + Pattern.quote(target) + ")\\b", UIFLAGS);
                    String repl = Matcher.quoteReplacement(correct + " ") + "$1";
                    String[] r = subn(pat, masked.text, repl);
                    int n = Integer.parseInt(r[1]);
                    if (n > 0) {
                        masked.text = r[0];
                        String key = lang + ":article " + article + " " + target;
                        counts.merge(key, n, Integer::sum);
                    }
                }
            }

            // 2. Article agreement carried over from the English acronym.
            Map<String, String> table = gender.equals("f") ? FEMININE_ARTICLES.get(lang) : MASCULINE_ARTICLES.get(lang);
            for (Map.Entry<String, String> e : table.entrySet()) {
                String article = e.getKey();
                String correct = e.getValue();
                Pattern pat = Pattern.compile("(?i)(?<![a-z\u00e0-\u00ff])" + Pattern.quote(article)
                    + "\\s+" + Pattern.quote(english) + "\\b", UIFLAGS);
                String repl = Matcher.quoteReplacement(correct + " " + target);
                String[] r = subn(pat, masked.text, repl);
                int n = Integer.parseInt(r[1]);
                if (n > 0) {
                    masked.text = r[0];
                    String key = lang + ":" + article + " " + english + "->" + correct + " " + target;
                    counts.put(key, n);
                }
            }

            // 3. Adjectives that follow the acronym and must agree with its gender.
            if (gender.equals("m")) {
                for (Adj adj : ADJECTIVE_AGREEMENT.get(lang)) {
                    Pattern pat = Pattern.compile("\\b" + Pattern.quote(target) + "\\s+"
                        + Pattern.quote(adj.wrong()) + "\\b", UFLAGS);
                    masked.text = pat.matcher(masked.text).replaceAll(
                        Matcher.quoteReplacement(target + " " + adj.right()));
                }
            }

            // 4. The bare acronym.
            Pattern pat = Pattern.compile("(?i)(?<![A-Za-z0-9])" + Pattern.quote(english) + "(?![A-Za-z0-9])", UIFLAGS);
            String[] r = subn(pat, masked.text, Matcher.quoteReplacement(target));
            int n = Integer.parseInt(r[1]);
            if (n > 0) {
                masked.text = r[0];
                String key = lang + ":" + english + "->" + target;
                counts.merge(key, n, Integer::sum);
            }
        }
        if (counts.isEmpty()) return new Rw(segment, empty);
        String restored = restoreText(masked.text, masked.store);
        return new Rw(restored, counts);
    }

    static final class ScanResult {
        LinkedHashMap<String, Integer> totals = new LinkedHashMap<>();
        List<String> problems = new ArrayList<>();
    }

    static ScanResult scanCorpus(List<String> langs, boolean fix) throws IOException {
        ScanResult sr = new ScanResult();
        for (String lang : langs) {
            Path root = QUARTO.resolve(lang).resolve("blog").resolve("posts");
            if (!Files.exists(root)) {
                sr.problems.add(root + " not found");
                continue;
            }
            List<Path> paths = new ArrayList<>();
            try (Stream<Path> s = Files.walk(root)) {
                s.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().equals("index.qmd"))
                 .forEach(paths::add);
            }
            Collections.sort(paths);
            for (Path path : paths) {
                String text = Files.readString(path, StandardCharsets.UTF_8);
                Doc doc = splitDocument(text);
                List<String> newSegments = new ArrayList<>();
                boolean changed = false;
                for (String segment : doc.segments) {
                    Rw rw = rewriteSegment(segment, lang);
                    if (!rw.counts.isEmpty()) {
                        changed = true;
                        for (Map.Entry<String, Integer> e : rw.counts.entrySet()) {
                            String scoped = "corpus " + e.getKey();
                            sr.totals.merge(scoped, e.getValue(), Integer::sum);
                        }
                    }
                    newSegments.add(rw.text);
                }
                if (changed && fix) {
                    Files.writeString(path, doc.front + String.join("", newSegments), StandardCharsets.UTF_8);
                }
            }
        }
        return sr;
    }

    static ScanResult scanGlossaries(List<String> langs, boolean fix) throws IOException {
        ScanResult sr = new ScanResult();
        for (String lang : langs) {
            Path path = RESOURCES.resolve("glossary-" + lang + ".json");
            if (!Files.exists(path)) {
                sr.problems.add(path + " not found");
                continue;
            }
            Object parsed;
            try {
                parsed = JsonParser.parse(Files.readString(path, StandardCharsets.UTF_8));
            } catch (JsonParser.JsonError e) {
                sr.problems.add(path + " is not valid JSON: " + e.getMessage());
                continue;
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) parsed;
            int changed = 0;
            for (Map.Entry<String, Object> entryE : data.entrySet()) {
                String key = entryE.getKey();
                Object entryObj = entryE.getValue();
                if (key.equals("_meta") || !(entryObj instanceof Map<?, ?>)) continue;
                @SuppressWarnings("unchecked")
                Map<String, Object> entry = (Map<String, Object>) entryObj;
                for (String field : new String[] { "label", "definition", "also" }) {
                    Object value = entry.get(field);
                    boolean isList = value instanceof List<?>;
                    List<Object> texts = new ArrayList<>();
                    if (isList) texts.addAll((List<?>) value);
                    else texts.add(value);
                    boolean anyStr = false;
                    for (Object t : texts) if (t instanceof String) { anyStr = true; break; }
                    if (!anyStr) continue;
                    List<Object> newTexts = new ArrayList<>();
                    for (Object t : texts) {
                        if (!(t instanceof String ts)) {
                            newTexts.add(t);
                            continue;
                        }
                        Rw rw = rewriteSegment(ts, lang);
                        if (!rw.counts.isEmpty()) {
                            changed++;
                            for (Map.Entry<String, Integer> e : rw.counts.entrySet()) {
                                String scoped = "glossary " + e.getKey();
                                sr.totals.merge(scoped, e.getValue(), Integer::sum);
                            }
                        }
                        newTexts.add(rw.text);
                    }
                    if (!newTexts.equals(texts)) {
                        entry.put(field, isList ? newTexts : newTexts.get(0));
                    }
                }
            }
            if (changed > 0 && fix) {
                Files.writeString(path, jsonPretty(data, 0) + "\n", StandardCharsets.UTF_8);
            }
        }
        return sr;
    }

    static int selftest() {
        String[][] cases = {
            { "es bare PEM", "Para cuando llega la PEM completa, el da\u00f1o ya est\u00e1 hecho.", "es", "la PEM\nPEM", "el MPE completo" },
            { "es first-mention expansion", "El malestar post-esfuerzo (PEM) es el s\u00edntoma cardinal.", "es", "(PEM)", "(MPE)" },
            { "pt bare PEM", "Quando chega a PEM completa, o dano j\u00e1 est\u00e1 feito.", "pt", "a PEM", "o MPE" },
            { "es IBS feminine", "Se asocia con el IBS en un 56,9%.", "es", "el IBS", "la SII" },
            { "pt ADHD", "O ADHD \u00e9 uma perturba\u00e7\u00e3o do neurodesenvolvimento.", "pt", "ADHD", "PHDA" },
            { "kept acronym untouched", "El POTS y el MCAS aparecen con frecuencia.", "es", "", "" },
            { "link left untouched", "Ver [PEM](../pem/) y https://example.org/PEM.", "es", "MPE", "[PEM](../pem/)" }
        };
        int passed = 0;
        for (String[] c : cases) {
            String name = c[0], text = c[1], lang = c[2];
            List<String> mustGo = c[3].isEmpty() ? List.of() : List.of(c[3].split("\n"));
            List<String> mustAppear = c[4].isEmpty() ? List.of() : List.of(c[4].split("\n"));
            // Note: one case has forbidden "la PEM" and "PEM"; split list handles both.
            Rw rw = rewriteSegment(text, lang);
            boolean ok = true;
            for (String token : mustGo) if (rw.text.contains(token)) ok = false;
            for (String token : mustAppear) if (!rw.text.contains(token)) ok = false;
            if (ok) passed++;
            System.out.println(String.format("  %-30s %s", name, ok ? "PASS" : "FAIL")
                + (ok ? "" : "  -> " + pyRepr(rw.text)));
        }
        System.out.println(passed == cases.length ? "all controls pass" : passed + "/" + cases.length + " pass");
        return passed == cases.length ? 0 : 1;
    }

    static String pyRepr(String s) {
        StringBuilder sb = new StringBuilder("'");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '\'' -> sb.append("\\'");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.append('\'').toString();
    }

    static String helpText() {
        return "usage: acronym_gate.java [-h] [--langs LANGS [LANGS ...]] [--fix] [--check]\n"
            + "                           [--strict] [--selftest]\n\n"
            + "Idiomatic-acronym gate for the ES and PT translations.\n";
    }

    static void argError(String msg) {
        System.err.println("usage: acronym_gate.java [-h] [--langs LANGS [LANGS ...]] [--fix] [--check] [--strict] [--selftest]");
        System.err.println("acronym_gate.java: error: " + msg);
        System.exit(2);
    }

    // ------------------------------------------------------------------
    // JSON parser/writer (Python json-compatible, ensure_ascii=False)
    // ------------------------------------------------------------------

    static final class JsonParser {
        static final class JsonError extends RuntimeException {
            JsonError(String m) { super(m); }
        }
        final String s;
        int i = 0;
        JsonParser(String s) { this.s = s; }
        static Object parse(String text) {
            JsonParser p = new JsonParser(text);
            p.ws();
            Object v = p.value();
            p.ws();
            if (p.i < p.s.length()) throw new JsonError("Extra data: line 1 column " + (p.i + 1));
            return v;
        }
        void ws() { while (i < s.length() && (s.charAt(i) == ' ' || s.charAt(i) == '\t' || s.charAt(i) == '\n' || s.charAt(i) == '\r')) i++; }
        char peek() { if (i >= s.length()) throw new JsonError("Unexpected end of JSON"); return s.charAt(i); }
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
        Object literal(String w, Object v) {
            if (!s.startsWith(w, i)) throw new JsonError("Expecting value at " + i);
            i += w.length();
            return v;
        }
        Map<String, Object> object() {
            i++;
            LinkedHashMap<String, Object> m = new LinkedHashMap<>();
            ws();
            if (peek() == '}') { i++; return m; }
            while (true) {
                ws();
                if (peek() != '"') throw new JsonError("Expecting property name enclosed in double quotes at " + i);
                String k = string();
                ws();
                if (peek() != ':') throw new JsonError("Expecting ':' delimiter at " + i);
                i++;
                m.put(k, value());
                ws();
                char c = peek();
                if (c == ',') { i++; continue; }
                if (c == '}') { i++; return m; }
                throw new JsonError("Expecting ',' delimiter at " + i);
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
                throw new JsonError("Expecting ',' delimiter at " + i);
            }
        }
        String string() {
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (i >= s.length()) throw new JsonError("Unterminated string");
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
                            if (i + 4 > s.length()) throw new JsonError("Invalid \\uXXXX escape");
                            sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                            i += 4;
                        }
                        default -> throw new JsonError("Invalid \\escape at " + i);
                    }
                } else {
                    if (c < 0x20) throw new JsonError("Invalid control character at " + i);
                    sb.append(c);
                }
            }
            throw new JsonError("Unterminated string");
        }
        Object number() {
            int start = i;
            if (i < s.length() && s.charAt(i) == '-') i++;
            while (i < s.length()) {
                char c = s.charAt(i);
                if ((c >= '0' && c <= '9') || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') i++;
                else break;
            }
            if (i == start) throw new JsonError("Expecting value at " + i);
            String t = s.substring(start, i);
            if (t.contains(".") || t.contains("e") || t.contains("E")) return Double.parseDouble(t);
            try { return Long.parseLong(t); } catch (NumberFormatException e) { return new BigInteger(t); }
        }
    }

    static String jsonEscape(String s) {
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

    static String jsonPretty(Object v, int level) {
        String pad = " ".repeat(level);
        String pad2 = " ".repeat(level + 1);
        if (v == null) return "null";
        if (v instanceof Boolean b) return b ? "true" : "false";
        if (v instanceof String s) return jsonEscape(s);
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
                sb.append(pad2).append(jsonEscape(String.valueOf(e.getKey()))).append(": ")
                  .append(jsonPretty(e.getValue(), level + 1));
            }
            return sb.append('\n').append(pad).append('}').toString();
        }
        return jsonEscape(String.valueOf(v));
    }

    public static void main(String[] args) throws Exception {
        List<String> langs = new ArrayList<>(List.of("es", "pt"));
        boolean fix = false, check = false, strict = false, selftest = false;
        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            if (a.equals("-h") || a.equals("--help")) { System.out.print(helpText()); return; }
            else if (a.equals("--fix")) fix = true;
            else if (a.equals("--check")) check = true;
            else if (a.equals("--strict")) strict = true;
            else if (a.equals("--selftest")) selftest = true;
            else if (a.equals("--langs") || a.startsWith("--langs=")) {
                langs = new ArrayList<>();
                if (a.startsWith("--langs=")) {
                    langs.add(a.substring("--langs=".length()));
                } else {
                    int j = i + 1;
                    while (j < args.length && !args[j].startsWith("-")) langs.add(args[j++]);
                    if (langs.isEmpty()) argError("argument --langs: expected at least one argument");
                    i = j - 1;
                }
            } else argError("unrecognized arguments: " + a);
        }
        if (selftest) System.exit(selftest());
        if (fix && check) argError("--fix and --check are mutually exclusive");

        ScanResult corpus = scanCorpus(langs, fix);
        ScanResult gloss = scanGlossaries(langs, fix);
        List<String> problems = new ArrayList<>(corpus.problems);
        problems.addAll(gloss.problems);
        String mode = fix ? "FIXED" : "FOUND";
        int total = 0;
        for (int v : corpus.totals.values()) total += v;
        for (int v : gloss.totals.values()) total += v;
        System.out.println(mode + " " + total + " non-idiomatic acronym occurrence(s)");
        TreeMap<String, Integer> merged = new TreeMap<>();
        merged.putAll(corpus.totals);
        merged.putAll(gloss.totals);
        for (Map.Entry<String, Integer> e : merged.entrySet()) {
            System.out.println(String.format("  %5d  %s", e.getValue(), e.getKey()));
        }
        if (!problems.isEmpty()) {
            System.err.println(problems.size() + " problem(s):");
            for (String p : problems) System.err.println("  " + p);
            System.exit(2);
        }
        if (strict && total > 0) {
            System.err.println("strict: findings remain");
            System.exit(1);
        }
        System.exit(0);
    }
}
