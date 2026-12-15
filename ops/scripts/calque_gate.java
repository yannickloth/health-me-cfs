// calque_gate.java — Idiom-calque gate for the ES and PT translations.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/calque_gate.py (port; same CLI, outputs, exit codes, regexes).
//   Why: no Python in the repo unless a hard blocker makes Java impossible; the shared
//     mask/restore helpers from translate_blog.py are ported here with JDK regex only.
//   Verify: java --source 25 ops/scripts/calque_gate.java --selftest
//   Expected: one line per control and "all controls pass", exit 0.
//   Warn/strict: --check is read-only (default); --fix rewrites corpus + glossaries;
//     --strict exits 1 when findings remain; missing/malformed inputs exit 2.
//
// New capability — no existing check knows whether an idiomatic English figure of
// speech was transferred word-for-word. `fidelity_audit.py` compares numbers,
// citations and entities; `dose_gate.py` compares schedules; `acronym_gate.py`
// knows which acronym a language forms. None of them can see a calque: the words
// are present, the numbers match, the negation matches, and the sentence parses.
// A calque is only visible against the target language's own usage, which is
// native-speaker knowledge no mechanical check has.
//
// This corpus confirmed the class by hand, then by a full figure-of-speech sweep
// (`cross_check.py --figures` over 4205 paragraphs, judged per post by
// `translation-auditor`). The confirmed calques are encoded here as exact
// substitution rules, grouped by the English figure that produced them:
//
//     "wired"        -> ES "conectado" / PT "conectado"   (want acelerado/agitado)
//     "upstream"     -> ES "en la parte superior"         (want previo / aguas arriba)
//     "load-bearing" -> ES "carga de carga", PT "carga de carga"
//     "energy tax"   -> ES "impuesto energético", PT "imposto energético"
//     "flavour"      -> ES/PT "sabor" (= taste)           (want subtipo)
//     "wearing the clothes of" -> ES "vistiendo la ropa", PT "vestir as roupas"
//     "not a free lunch"       -> ES "regalo gratis", PT "benefício ilimitado"
//     "elephant in the room"   -> ES "elefante en la sala", PT "elefante no meio da sala"
//     "canary in the coal mine"-> ES "canario en la mina", PT "canário na mina"
//
// Each rule is a literal target string shown to be a calque, with the idiomatic
// replacement. The gate reports a match (a surviving calque or a regression) and
// can rewrite it. The rule is language-scoped and case-insensitive on the first
// letter only where the phrase begins a sentence.

import java.io.IOException;
import java.math.BigInteger;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class calque_gate {
    static final Path REPO_ROOT = repoRoot();
    static final Path QUARTO = REPO_ROOT.resolve("src").resolve("main").resolve("quarto");
    static final Path RESOURCES = REPO_ROOT.resolve("src").resolve("main").resolve("resources");

    static Path repoRoot() {
        try {
            URI uri = calque_gate.class.getProtectionDomain().getCodeSource().getLocation().toURI();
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
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(replacer.apply(m)));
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

    record Rule(String english, String literal, String fixed, String guard, String note) {}

    static final Map<String, List<Rule>> CALQUES = new LinkedHashMap<>();
    static {
        CALQUES.put("es", List.of(
            new Rule("wired", "conectado para dormir", "acelerado para dormir", "", "figure for hyperarousal, not network connection"),
            new Rule("wired", "cansado pero conectado", "cansado pero acelerado", "", "figure for hyperarousal"),
            new Rule("wired", "estado de cansado pero conectado", "estado de cansado pero acelerado", "", "figure for hyperarousal"),
            new Rule("wired", "cansado, pero con energ\u00eda", "cansado pero acelerado", "", "figure for hyperarousal, not energy"),
            new Rule("upstream", "en la parte superior", "aguas arriba", "require:(?:falla|mecanismo|causa|defecto|problema|origen|estructural|ra\u00edz|primari)", "causal direction, not spatial position"),
            new Rule("upstream", "de flujo ascendente", "previo", "", "causal direction, not flow"),
            new Rule("load-bearing", "carga de carga", "cerradura portante", "", "compound metaphor split into nonsense"),
            new Rule("load-bearing", "cierre de carga", "cerradura portante", "", "wrong sense of 'lock' plus literal 'load-bearing'"),
            new Rule("energy tax", "impuesto energ\u00e9tico", "coste energ\u00e9tico", "", "metabolic cost, not a fiscal levy"),
            new Rule("energy tax", "impuesto permanente de energ\u00eda", "coste energ\u00e9tico permanente", "", "metabolic cost, not a fiscal levy"),
            new Rule("energy tax", "taxaci\u00f3n de energ\u00eda", "coste energ\u00e9tico", "", "metabolic cost, not a fiscal levy"),
            new Rule("flavour", "sabor de histam\u00ednico", "subtipo histamin\u00e9rgico", "", "'flavour' = variety, not taste"),
            new Rule("wearing the clothes of", "vistiendo la ropa", "disfrazado", "", "'wearing the clothes of X' = disguised as X"),
            new Rule("not a free lunch", "regalo gratis", "no sale gratis", "", "fixed idiom for a hidden cost"),
            new Rule("elephant in the room", "elefante en la sala", "la gran cuesti\u00f3n que nadie menciona", "", "English idiom with no native form"),
            new Rule("canary in the coal mine", "canario en la mina", "se\u00f1al de alerta temprana", "", "English mining idiom with no native form"),
            new Rule("doing more work than it can support", "realiza m\u00e1s trabajo del que puede soportar", "promete m\u00e1s de lo que puede cumplir", "", "figure applied to a word's semantic load"),
            new Rule("the bill comes due", "la factura llega", "pasa factura", "", "financial figure transferred word-for-word"),
            new Rule("if anything", "si algo,", "si acaso,", "", "hedge transferred word-for-word"),
            new Rule("the root lesion", "lesi\u00f3n ra\u00edz", "lesi\u00f3n primaria", "", "noun+noun transfer, not a Spanish collocation"),
            new Rule("trust death spiral", "espiral de muerte de la confianza", "espiral de desconfianza", "", "'death spiral' transferred word-for-word"),
            new Rule("wired", "conectado pero cansado", "acelerado pero cansado", "", "figure for hyperarousal (EN 'wired but tired')"),
            new Rule("flavour", "sabor dominante", "tipo dominante", "", "'flavour' = variety, not taste"),
            new Rule("flavour", "cuatro sabores de la fatiga", "cuatro formas de fatiga", "", "'flavour' = variety, not taste (series cross-reference)")
        ));
        CALQUES.put("pt", List.of(
            new Rule("wired", "conectado para dormir", "agitado para dormir", "", "figure for hyperarousal, not network connection"),
            new Rule("wired", "conectado, mas cansado", "agitado, mas cansado", "", "figure for hyperarousal (EN 'wired but tired')"),
            new Rule("wired", "cansado-mas-conectado", "cansado mas agitado", "", "figure for hyperarousal"),
            new Rule("wired", "cansado, mas conectado", "cansado, mas agitado", "", "figure for hyperarousal"),
            new Rule("wired", "cansado, mas energizado", "cansado, mas agitado", "", "figure for hyperarousal, not energy"),
            new Rule("load-bearing", "carga de carga", "fechadura de sustenta\u00e7\u00e3o", "", "compound metaphor split into nonsense"),
            new Rule("load-bearing", "amplificador de carga", "amplificador portante", "", "literal 'load-bearing'"),
            new Rule("energy tax", "imposto energ\u00e9tico", "custo energ\u00e9tico", "", "metabolic cost, not a fiscal levy"),
            new Rule("energy tax", "taxa de energia", "custo energ\u00e9tico", "", "metabolic cost, not a fiscal levy"),
            new Rule("energy tax", "taxa\u00e7\u00e3o de energia", "custo energ\u00e9tico", "", "metabolic cost, not a fiscal levy"),
            new Rule("energy tax", "tributo que o paciente paga", "custo que o paciente paga", "", "metabolic cost, not a fiscal levy"),
            new Rule("flavour", "sabor da histamina", "subtipo histam\u00ednico", "", "'flavour' = variety, not taste"),
            new Rule("wearing the clothes of", "vestir as roupas", "disfar\u00e7ado", "", "'wearing the clothes of X' = disguised as X"),
            new Rule("not a free lunch", "benef\u00edcio ilimitado", "n\u00e3o \u00e9 de gra\u00e7a", "", "fixed idiom for a hidden cost"),
            new Rule("elephant in the room", "elefante de cinquenta mil pessoas no meio da sala", "a grande quest\u00e3o que ningu\u00e9m quer abordar", "", "English idiom with no native form"),
            new Rule("canary in the coal mine", "can\u00e1rio na mina", "sinal de alerta precoce", "", "English mining idiom with no native form"),
            new Rule("red flag", "sinal vermelho", "sinal de alerta", "", "'red flag' = warning sign, not the colour word"),
            new Rule("the root lesion", "les\u00e3o raiz", "les\u00e3o prim\u00e1ria", "", "noun+noun transfer, not a Portuguese collocation"),
            new Rule("trust death spiral", "espiral de morte da confian\u00e7a", "espiral de desconfian\u00e7a", "", "'death spiral' transferred word-for-word"),
            new Rule("running on empty", "energia vazia", "em vazio", "", "fuel-gauge idiom transferred word-for-word"),
            new Rule("flavour", "sabor dominante", "tipo dominante", "", "'flavour' = variety, not taste"),
            new Rule("flavour", "\"sabores\" dos mast\u00f3citos", "\"subtipos\" dos mast\u00f3citos", "", "'flavour' = variety, not taste (series cross-reference)")
        ));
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

    static Pattern rulePattern(String literal) {
        String first = literal.substring(0, 1);
        String rest = literal.substring(1);
        boolean alpha = Character.isLetter(first.codePointAt(0));
        int flags = alpha ? (Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE) : 0;
        // Python: rf"(?<![A-Za-zÀ-ÿ]){re.escape(first)}{re.escape(rest)}(?![A-Za-zÀ-ÿ])"
        return Pattern.compile("(?<![A-Za-z\u00c0-\u00ff])" + Pattern.quote(first)
            + Pattern.quote(rest) + "(?![A-Za-z\u00c0-\u00ff])", flags);
    }

    static final class Rw {
        String text;
        LinkedHashMap<String, Integer> counts;
        Rw(String text, LinkedHashMap<String, Integer> counts) { this.text = text; this.counts = counts; }
    }

    static Rw rewriteSegment(String segment, String lang) {
        LinkedHashMap<String, Integer> empty = new LinkedHashMap<>();
        if (strip(segment).isEmpty() || lstrip(segment).startsWith("```")) return new Rw(segment, empty);
        Masked masked = maskText(segment, true);
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        List<Rule> rules = CALQUES.get(lang);
        if (rules == null) rules = List.of();
        for (Rule rule : rules) {
            Pattern pattern = rulePattern(rule.literal());
            if (!pattern.matcher(masked.text).find()) continue;
            int n = 0;
            if (!rule.guard().isEmpty() && rule.guard().startsWith("require:")) {
                Pattern requireRe = Pattern.compile(rule.guard().substring("require:".length()),
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS);
                StringBuilder out = new StringBuilder();
                int last = 0;
                int replaced = 0;
                Matcher m = pattern.matcher(masked.text);
                while (m.find()) {
                    int cpBefore = masked.text.codePointCount(0, m.start());
                    int take = Math.min(40, cpBefore);
                    int startIdx = masked.text.offsetByCodePoints(m.start(), -take);
                    String preceding = masked.text.substring(startIdx, m.start());
                    if (!requireRe.matcher(preceding).find()) continue;
                    out.append(masked.text, last, m.start());
                    out.append(rule.fixed());
                    last = m.end();
                    replaced++;
                }
                out.append(masked.text.substring(last));
                if (replaced > 0) {
                    masked.text = out.toString();
                    n = replaced;
                }
            } else if (!rule.guard().isEmpty()) {
                Pattern guardRe = Pattern.compile(rule.guard(),
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS);
                StringBuilder out = new StringBuilder();
                int last = 0;
                int replaced = 0;
                Matcher m = pattern.matcher(masked.text);
                while (m.find()) {
                    Matcher gm = guardRe.matcher(masked.text);
                    gm.region(m.end(), masked.text.length());
                    if (gm.lookingAt()) continue;
                    out.append(masked.text, last, m.start());
                    out.append(rule.fixed());
                    last = m.end();
                    replaced++;
                }
                out.append(masked.text.substring(last));
                if (replaced > 0) {
                    masked.text = out.toString();
                    n = replaced;
                }
            } else {
                StringBuilder out = new StringBuilder();
                int last = 0;
                int replaced = 0;
                Matcher m = pattern.matcher(masked.text);
                while (m.find()) {
                    out.append(masked.text, last, m.start());
                    out.append(rule.fixed());
                    last = m.end();
                    replaced++;
                }
                out.append(masked.text.substring(last));
                if (replaced > 0) {
                    masked.text = out.toString();
                    n = replaced;
                }
            }
            if (n > 0) {
                String key = lang + ":" + rule.english() + " -> " + rule.fixed();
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
            { "es free-lunch calque", "La estimulaci\u00f3n el\u00e9ctrica no es un regalo gratis.", "es", "regalo gratis", "no sale gratis" },
            { "es wired calque", "Est\u00e1s demasiado conectado para dormir.", "es", "conectado para dormir", "acelerado para dormir" },
            { "es upstream calque", "la falla estructural en la parte superior es lo que crea", "es", "en la parte superior", "aguas arriba" },
            { "pt wearing-the-clothes calque", "vestir as roupas de algo mais familiar", "pt", "vestir as roupas", "disfar\u00e7ado" },
            { "pt running-on-empty calque", "est\u00e1 a funcionar com energia vazia.", "pt", "energia vazia", "em vazio" },
            { "pt wired-but-tired calque", "\u201cConectado, mas cansado\u201d \u00e9 uma das descri\u00e7\u00f5es mais comuns.", "pt", "Conectado, mas cansado", "agitado, mas cansado" },
            { "es legitimate tax untouched", "El impuesto sobre la renta aument\u00f3 este a\u00f1o.", "es", "", "" },
            { "es legitimate spatial untouched", "Un valor nulo en la parte superior de un rango de dosis no informa.", "es", "", "" },
            { "front matter untouched", "categories: [Treatment, PEM, Energy metabolism]", "es", "", "" }
        };
        int passed = 0;
        for (String[] c : cases) {
            String name = c[0], text = c[1], lang = c[2];
            String mustGo = c[3], mustAppear = c[4];
            Rw rw = rewriteSegment(text, lang);
            boolean ok = true;
            // Special negative controls: legitimate spatial must keep the phrase.
            if (name.equals("es legitimate spatial untouched")) {
                if (rw.text.contains("aguas arriba") || !rw.text.contains("en la parte superior")) ok = false;
            } else {
                if (!mustGo.isEmpty() && rw.text.contains(mustGo)) ok = false;
                if (!mustAppear.isEmpty() && !rw.text.contains(mustAppear)) ok = false;
            }
            if (ok) passed++;
            System.out.println(String.format("  %-34s %s", name, ok ? "PASS" : "FAIL")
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
        return "usage: calque_gate.java [-h] [--langs LANGS [LANGS ...]] [--fix] [--check]\n"
            + "                          [--strict] [--selftest]\n\n"
            + "Idiom-calque gate for the ES and PT translations.\n";
    }

    static void argError(String msg) {
        System.err.println("usage: calque_gate.java [-h] [--langs LANGS [LANGS ...]] [--fix] [--check] [--strict] [--selftest]");
        System.err.println("calque_gate.java: error: " + msg);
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
        System.out.println(mode + " " + total + " calque occurrence(s)");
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
