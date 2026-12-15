// quoted_string_audit.java — every quotation must be found in the source it is attributed to.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/quoted_string_audit.py (port; same CLI, same regexes, same printed lines and
//   exit codes; removed under the rule "no Python unless a blocker makes Java impossible").
//   Why: a quoted phrase ("…") asserts that a paper's own words say it. An unimplemented gate is
//   the failure mode this card is written against.
//   Verify:
//     java --source 25 ops/scripts/quoted_string_audit.java --stream adhd-menopause-dopamine-midlife \
//       --doc tmp/synthesis-adhd-menopause-dopamine-midlife-2026-12-09.md \
//       --typ src/main/typst/mecfs/appendices/appendix-h-annotated-bibliography.typ \
//       --strict
//   Expect: a denominator ("quotations examined", "attributed to a key", "verified in that source") and 0
//   findings on clean text. A run reporting "quotations examined: 0" has checked nothing.
//   Semantics: warn by default; --strict exits 1 on any finding. --allow repeats a phrase the cycle quotes
//   deliberately (a withdrawn phrase named in order to withdraw it), each with its reason.
//   Attribution rule: a quotation belongs to the cite key in its own clause, the same rule the figure ledger
//   uses. In appendix-H text, the enclosing bibliography block supplies the key. A quotation with no
//   attributable key is a finding.
//   The bib-key resolution (load_stream_keys) is inlined from fragment_ledger.py so this remains one file.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class quoted_string_audit {
    static final int UFLAGS = Pattern.UNICODE_CHARACTER_CLASS;
    static final Pattern QUOTE = Pattern.compile("[\u201c\"]([^\u201c\u201d\"]{8,}?)[\u201d\"]", UFLAGS);
    static final Pattern KEY = Pattern.compile("@?([A-Za-z][A-Za-z]*\\d{4}[A-Za-z0-9]*)", UFLAGS);
    static final Pattern CLAUSE = Pattern.compile(
            "[;|]|\\n|\\bvs\\.?\\b|\\.(?!\\d)(?=\\s|$)", UFLAGS);
    static final Pattern BLOCK = Pattern.compile("^=== ([^\\n]*)", Pattern.MULTILINE);
    static final Pattern KEY_PREFIX = Pattern.compile("^([A-Za-z]+\\d{4})", UFLAGS);
    static final Pattern SPACE_RUN = Pattern.compile("\\s+", UFLAGS);
    static final Pattern BIB_ARTICLE = Pattern.compile("@article\\{(\\w+),(.*?)\\n\\}", Pattern.DOTALL | UFLAGS);

    static final String[] SELF_AUTHOR = {
            "our wording", "our own wording", "this cycle's wording", "our earlier wording",
            "our phrasing", "our text", "rule text", "rule as worded", "skill rule",
            "rev 1's", "rev 2's", "rev 3's", "rev 4's", "rev 5's", "rev 6's", "rev 7's",
            "an earlier draft", "the skill", "skill:", "the plan's", "the plan row", "this record",
            "the cycle's own", "the guide's", "the log's", "this line said", "round 5 recorded",
            "this book", "the book's"};

    // Mutable run state (the Python original keeps these in main() closure variables).
    static List<String[]> findings;
    static int examined, attributed, verified, selfattr, skippedNonprose, recordTerms;
    static List<String> ambiguous, cross, unfiled;
    static Map<String, List<String>> pdfMap, sidecarMap;
    static Map<String, String> srcCache, allowMap;
    static String literatureDir;
    static String currentApx;
    static Set<String> allKeys;

    static String norm(String s) {
        s = s.replace('\u00a0', ' ').replace('\u2019', '\'').replace('\u2018', '\'');
        s = s.replace('\u201c', '"').replace('\u201d', '"').replace('\u2014', '-');
        return SPACE_RUN.matcher(s).replaceAll(" ").strip().toLowerCase(Locale.ROOT);
    }

    static String sliceCp(String s, int n) {
        if (n <= 0) return "";
        if (s.codePointCount(0, s.length()) <= n) return s;
        return s.substring(0, s.offsetByCodePoints(0, n));
    }

    static int cpLen(String s) {
        return s.codePointCount(0, s.length());
    }

    static String readText(Path p) throws IOException {
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }

    static List<String> splitLines(String s) {
        return Arrays.asList(s.split("\n", -1));
    }

    static int countNewlines(String s) {
        int c = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == '\n') c++;
        return c;
    }

    // ---- clause handling ----
    static String clauseAround(String text, int pos, int qlen) {
        int start = 0;
        Matcher m = CLAUSE.matcher(text);
        m.region(0, Math.min(pos, text.length()));
        m.useTransparentBounds(true);
        m.useAnchoringBounds(false);
        while (m.find()) start = m.end();
        Matcher m2 = CLAUSE.matcher(text);
        int end;
        if (m2.find(Math.min(pos + qlen, text.length()))) end = m2.start();
        else end = text.length();
        return text.substring(start, end);
    }

    static int[] clauseOf(String text, int pos) {
        int start = 0;
        Matcher m = CLAUSE.matcher(text);
        while (m.find()) {
            int a = start, b = m.start();
            if (a <= pos && pos < b) return new int[]{a, b};
            start = m.end();
        }
        int a = start, b = text.length();
        if (a <= pos && pos < b) return new int[]{a, b};
        return new int[]{0, text.length()};
    }

    // ---- paragraph units ----
    static class Unit {
        int first, last; String text; int off;
        Unit(int f, int l, String t, int o) { first = f; last = l; text = t; off = o; }
    }

    static List<Unit> units(List<String> lines) {
        int i = 0;
        List<Unit> out = new ArrayList<>();
        while (i < lines.size()) {
            if (lines.get(i).strip().isEmpty()) { i++; continue; }
            int j = i;
            while (j + 1 < lines.size() && !lines.get(j + 1).strip().isEmpty()) j++;
            StringBuilder sb = new StringBuilder();
            for (int k = i; k <= j; k++) {
                if (k > i) sb.append('\n');
                sb.append(lines.get(k));
            }
            int off = 0;
            for (int k = 0; k < i; k++) off += lines.get(k).length() + 1;
            out.add(new Unit(i, j, sb.toString(), off));
            i = j + 1;
        }
        return out;
    }

    static class QuotePair {
        int open, close; String quote;
        QuotePair(int o, int c, String q) { open = o; close = c; quote = q; }
    }

    static class PairResult { List<QuotePair> pairs; boolean odd; }

    static PairResult quotePairs(String text) {
        List<Integer> pos = new ArrayList<>();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u201c' || c == '\u201d' || c == '"') pos.add(i);
        }
        List<QuotePair> out = new ArrayList<>();
        for (int k = 0; k + 1 < pos.size(); k += 2) {
            int i = pos.get(k), j = pos.get(k + 1);
            out.add(new QuotePair(i, j, text.substring(i + 1, j)));
        }
        PairResult r = new PairResult();
        r.pairs = out;
        r.odd = (pos.size() % 2 == 1);
        return r;
    }

    static int indent(String s) {
        return s.length() - s.stripLeading().length();
    }

    static String blockOf(List<String> lines, int i) {
        int base = indent(lines.get(i));
        int top = i;
        while (top > 0 && !lines.get(top - 1).strip().isEmpty() && indent(lines.get(top - 1)) >= base) top--;
        int bottom = i;
        while (bottom + 1 < lines.size() && !lines.get(bottom + 1).strip().isEmpty()
                && indent(lines.get(bottom + 1)) >= base) bottom++;
        StringBuilder sb = new StringBuilder();
        for (int k = top; k <= bottom; k++) {
            if (k > top) sb.append('\n');
            sb.append(lines.get(k));
        }
        return sb.toString();
    }

    static List<int[]> blocksOf(String apxText) {
        // entries: [start, endTitle?] title unused by block_key; keep start only.
        List<int[]> out = new ArrayList<>();
        Matcher m = BLOCK.matcher(apxText);
        while (m.find()) out.add(new int[]{m.start()});
        return out;
    }

    static Set<String> blockKey(List<int[]> blocks, String titleLine, int pos) {
        int idx = -1;
        for (int i = blocks.size() - 1; i >= 0; i--) {
            if (blocks.get(i)[0] <= pos) { idx = i; break; }
        }
        if (idx < 0) return new LinkedHashSet<>();
        int end = (idx + 1 < blocks.size()) ? blocks.get(idx + 1)[0] : currentApx.length();
        String seg = currentApx.substring(blocks.get(idx)[0], end);
        Set<String> out = new LinkedHashSet<>();
        Matcher m = KEY.matcher(seg);
        while (m.find()) out.add(m.group(1));
        return out;
    }

    // ---- bib keys (from fragment_ledger.load_stream_keys) ----
    static void loadStreamKeys(String bibDir) throws IOException {
        allKeys = new LinkedHashSet<>();
        Path root = Path.of(bibDir);
        if (!Files.exists(root)) return;
        List<Path> bibFiles = new ArrayList<>();
        try (Stream<Path> st = Files.walk(root)) {
            st.filter(Files::isRegularFile).filter(p -> p.getFileName().toString().endsWith(".bib"))
                    .forEach(bibFiles::add);
        }
        for (Path f : bibFiles) {
            String txt = Files.readString(f, StandardCharsets.UTF_8);
            Matcher m = BIB_ARTICLE.matcher(txt);
            while (m.find()) allKeys.add(m.group(1));
        }
    }

    static Map<String, List<String>> prefixMap;
    static Set<String> allKeysSet;

    static List<String> resolve(String tok) {
        if (allKeysSet.contains(tok)) return List.of(tok);
        List<String> cands = prefixMap.get(tok);
        if (cands == null) return new ArrayList<>();
        List<String> out = new ArrayList<>(cands);
        Collections.sort(out);
        return out;
    }

    static List<String> keysIn(String text) {
        TreeSet<String> out = new TreeSet<>();
        Matcher m = KEY.matcher(text);
        while (m.find()) {
            String tok = m.group(1);
            List<String> ks = resolve(tok);
            if (ks.size() > 1) ambiguous.add(tok + " -> " + String.join(", ", ks));
            out.addAll(ks);
        }
        return new ArrayList<>(out);
    }

    // ---- source text ----
    static void indexLiterature(String literature) throws IOException {
        pdfMap = new LinkedHashMap<>();
        sidecarMap = new LinkedHashMap<>();
        Path root = Path.of(literature);
        if (!Files.exists(root)) return;
        try (Stream<Path> st = Files.walk(root)) {
            List<Path> paths = new ArrayList<>();
            st.filter(Files::isRegularFile).forEach(paths::add);
            for (Path p : paths) {
                String fn = p.getFileName().toString();
                if (fn.endsWith(".pdf")) {
                    String stem = fn.substring(0, fn.length() - 4);
                    pdfMap.computeIfAbsent(stem, k -> new ArrayList<>()).add(p.toString());
                } else if (fn.endsWith(".txt")) {
                    Path parent = p.getParent();
                    String base = parent == null || parent.getFileName() == null
                            ? "" : parent.getFileName().toString();
                    sidecarMap.computeIfAbsent(base, k -> new ArrayList<>()).add(p.toString());
                }
            }
        }
    }

    static String srcText(String key) throws IOException {
        if (srcCache.containsKey(key)) return srcCache.get(key);
        List<String> parts = new ArrayList<>();
        Path lit = Path.of(literatureDir);
        if (Files.exists(lit)) {
            List<Path> named = new ArrayList<>();
            try (Stream<Path> st = Files.walk(lit)) {
                st.filter(p -> p.getFileName() != null && p.getFileName().toString().equals(key))
                        .forEach(named::add);
            }
            for (Path d : named) {
                if (!Files.isDirectory(d)) continue;
                List<Path> txts = new ArrayList<>();
                try (Stream<Path> st = Files.list(d)) {
                    st.filter(p -> p.getFileName().toString().endsWith(".txt") && Files.isRegularFile(p))
                            .forEach(txts::add);
                }
                for (Path f : txts) parts.add(readText(f));
            }
        }
        List<String> pdfs = pdfMap.get(key);
        if (pdfs != null) {
            for (String q : pdfs) {
                try {
                    ProcessBuilder pb = new ProcessBuilder("pdftotext", "-q", q, "-");
                    pb.redirectError(ProcessBuilder.Redirect.DISCARD);
                    Process proc = pb.start();
                    byte[] out = proc.getInputStream().readAllBytes();
                    proc.waitFor();
                    parts.add(new String(out, StandardCharsets.UTF_8));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new IOException(ie);
                }
            }
        }
        String body = norm(String.join("\n", parts));
        srcCache.put(key, body);
        return body;
    }

    static String joinKeys(List<String> keys, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < keys.size(); i++) {
            if (i > 0) sb.append(sep);
            sb.append("@").append(keys.get(i));
        }
        return sb.toString();
    }

    static void check(String quote, List<String> keys, String where, String clauseText, List<String> clauseKeys)
            throws IOException {
        quote = quote.replace("*", "").replace("`", "");
        if (allowMap.containsKey(norm(quote))) {
            verified++;
            return;
        }
        if (keys.isEmpty()) {
            findings.add(new String[]{"QUOT_NO_KEY",
                    where + ": \"" + sliceCp(quote, 60) + "\" is quoted with no cite key in its clause"});
            return;
        }
        attributed++;
        String q = norm(quote);
        String low = clauseText.toLowerCase(Locale.ROOT);
        for (String m : SELF_AUTHOR) {
            if (low.contains(m)) {
                selfattr++;
                return;
            }
        }
        boolean seen = false;
        for (String key : keys) {
            String body = srcText(key);
            if (body.isEmpty()) {
                unfiled.add(where + ": \"" + sliceCp(quote, 60) + "\" attributed to @" + key
                        + " (no filed PDF/abstract)");
                continue;
            }
            seen = true;
            if (body.contains(q)) {
                verified++;
                if (!clauseKeys.isEmpty() && !clauseKeys.contains(key)) {
                    cross.add(where + ": \"" + sliceCp(quote, 60) + "\" verified in @" + key
                            + "; its own clause names " + joinKeys(clauseKeys, ", "));
                }
                return;
            }
        }
        if (!seen) return;
        findings.add(new String[]{"QUOT_NOT_IN_SOURCE",
                where + ": \"" + sliceCp(quote, 60) + "\" is quoted as the words of "
                        + joinKeys(keys, ", ") + "; the string does not appear in the filed PDF/abstract "
                        + "for any of them"});
    }

    static class Args {
        String stream;
        List<String> doc = new ArrayList<>();
        List<String> typ = new ArrayList<>();
        String bibDir = "src/main/typst/mecfs/bib";
        String literature = "Literature";
        List<String> section = new ArrayList<>();
        List<String> allow = new ArrayList<>();
        boolean recordTermsOk, strict;
    }

    static Args parse(String[] argv) {
        Args a = new Args();
        List<String> args = new ArrayList<>(Arrays.asList(argv));
        for (int i = 0; i < args.size(); i++) {
            String s = args.get(i);
            String name = s, value = null;
            int eq = s.indexOf('=');
            if (s.startsWith("--") && eq > 0) { name = s.substring(0, eq); value = s.substring(eq + 1); }
            switch (name) {
                case "--stream", "--doc", "--typ", "--bib-dir", "--literature", "--section", "--allow" -> {
                    if (value == null) {
                        if (i + 1 >= args.size()) usage(name);
                        value = args.get(++i);
                    }
                    switch (name) {
                        case "--stream" -> a.stream = value;
                        case "--doc" -> a.doc.add(value);
                        case "--typ" -> a.typ.add(value);
                        case "--bib-dir" -> a.bibDir = value;
                        case "--literature" -> a.literature = value;
                        case "--section" -> a.section.add(value);
                        case "--allow" -> a.allow.add(value);
                    }
                }
                case "--record-terms-ok" -> a.recordTermsOk = true;
                case "--strict" -> a.strict = true;
                default -> usage(s);
            }
        }
        if (a.stream == null) usage("the following arguments are required: --stream");
        return a;
    }

    static void usage(String msg) {
        System.err.println("usage: quoted_string_audit --stream STREAM [--doc FILE ...] [--typ FILE ...] "
                + "[--bib-dir DIR] [--literature DIR] [--section LABEL ...] [--allow PHRASE||REASON ...] "
                + "[--record-terms-ok] [--strict]");
        System.err.println("error: " + msg);
        System.exit(2);
    }

    static int cmpCp(String a, String b) {
        int ia = 0, ib = 0;
        while (ia < a.length() && ib < b.length()) {
            int ca = a.codePointAt(ia), cb = b.codePointAt(ib);
            if (ca != cb) return Integer.compare(ca, cb);
            ia += Character.charCount(ca);
            ib += Character.charCount(cb);
        }
        return Integer.compare(a.length() - ia, b.length() - ib);
    }

    public static void main(String[] argv) throws IOException {
        Args a = parse(argv);

        loadStreamKeys(a.bibDir);
        allKeysSet = allKeys;
        prefixMap = new LinkedHashMap<>();
        for (String k : allKeys) {
            Matcher m = KEY_PREFIX.matcher(k);
            if (m.find()) prefixMap.computeIfAbsent(m.group(1), x -> new ArrayList<>()).add(k);
        }

        literatureDir = a.literature;
        indexLiterature(a.literature);
        srcCache = new HashMap<>();

        allowMap = new LinkedHashMap<>();
        for (String spec : a.allow) {
            int p = spec.indexOf("||");
            String ph = p >= 0 ? spec.substring(0, p) : spec;
            String why = p >= 0 ? spec.substring(p + 2) : "";
            allowMap.put(norm(ph), why.isEmpty() ? "(no reason given)" : why);
        }

        findings = new ArrayList<>();
        examined = attributed = verified = selfattr = 0;
        skippedNonprose = 0;
        recordTerms = 0;
        ambiguous = new ArrayList<>();
        cross = new ArrayList<>();
        unfiled = new ArrayList<>();

        // Markdown: attribute by clause, then line, then enclosing block.
        for (String p : a.doc) {
            Path path = Path.of(p);
            if (!Files.isRegularFile(path)) {
                findings.add(new String[]{"MISSING_DOC", p});
                continue;
            }
            List<String> lines = splitLines(readText(path));
            for (Unit u : units(lines)) {
                PairResult pr = quotePairs(u.text);
                if (pr.odd) {
                    findings.add(new String[]{"QUOTE_UNBALANCED",
                            p + ":" + (u.first + 1) + ": the quotation marks in this paragraph (lines "
                                    + (u.first + 1) + "\u2013" + (u.last + 1)
                                    + ") do not pair, so no quotation in it can be audited"});
                }
                for (QuotePair qp : pr.pairs) {
                    int qOpen = qp.open;
                    String q = qp.quote;
                    int ln = u.first + countNewlines(u.text.substring(0, qOpen));
                    if (q.contains("://") || countSpaces(q.strip()) < 1 || cpLen(q) < 8) {
                        skippedNonprose++;
                        continue;
                    }
                    examined++;
                    int[] span = clauseOf(u.text, qOpen);
                    String spanText = u.text.substring(span[0], span[1]);
                    List<String> keys = keysIn(spanText);
                    if (keys.isEmpty()) keys = keysIn(u.text);
                    if (keys.isEmpty()) keys = keysIn(blockOf(lines, ln));
                    if (keys.isEmpty()) {
                        recordTerms++;
                        if (!a.recordTermsOk) {
                            findings.add(new String[]{"QUOT_NO_KEY",
                                    p + ":" + (ln + 1) + ": \"" + sliceCp(q, 60)
                                            + "\" is quoted in a record with no cite key in its clause, unit, "
                                            + "or block. A quotation with no named source is read as a paper's "
                                            + "words. Write cycle wording in backticks, or name the key."});
                            continue;
                        }
                    }
                    check(q, keys, p + ":" + (ln + 1), spanText, keysIn(spanText));
                }
            }
        }

        // Typst: attribute by the enclosing bibliography block.
        for (String p : a.typ) {
            Path path = Path.of(p);
            if (!Files.isRegularFile(path)) {
                findings.add(new String[]{"MISSING_FILE", p});
                continue;
            }
            String apxFull = readText(path);
            String apx = apxFull;
            int lineOffset = 0;
            if (!a.section.isEmpty()) {
                List<int[]> cuts = new ArrayList<>();
                for (String lab : a.section) {
                    int i = apx.indexOf(lab);
                    if (i < 0) continue;
                    int j = apx.indexOf("\n== ", i + lab.length());
                    cuts.add(new int[]{i, j < 0 ? apx.length() : j});
                }
                StringBuilder joined = new StringBuilder();
                for (int c = 0; c < cuts.size(); c++) {
                    if (c > 0) joined.append('\n');
                    joined.append(apx, cuts.get(c)[0], cuts.get(c)[1]);
                }
                apx = joined.toString();
                lineOffset = countNewlines(apxFull.substring(0, cuts.get(0)[0]));
            }
            currentApx = apx;
            List<int[]> blocks = blocksOf(apx);
            List<String> apxLines = splitLines(apx);
            for (Unit u : units(apxLines)) {
                PairResult pr = quotePairs(u.text);
                if (pr.odd) {
                    findings.add(new String[]{"QUOTE_UNBALANCED",
                            p + ":" + (u.first + 1 + lineOffset)
                                    + ": the quotation marks in this paragraph (lines "
                                    + (u.first + 1 + lineOffset) + "\u2013" + (u.last + 1 + lineOffset)
                                    + ") do not pair, so no quotation in it can be audited"});
                }
                for (QuotePair qp : pr.pairs) {
                    int qOpen = qp.open;
                    String q = qp.quote;
                    if (q.contains("://") || countSpaces(q.strip()) < 1 || cpLen(q) < 8) {
                        skippedNonprose++;
                        continue;
                    }
                    int ln = u.first + countNewlines(u.text.substring(0, qOpen));
                    int ws = Math.max(0, qOpen - 12);
                    if (u.text.substring(ws, qOpen).endsWith("link(")) {
                        skippedNonprose++;
                        continue;
                    }
                    examined++;
                    List<String> keys = keysIn(u.text);
                    if (keys.isEmpty()) {
                        Set<String> bk = blockKey(blocks, u.text, u.off + qOpen);
                        String joinedBk = String.join(" ", bk);
                        StringBuilder toks = new StringBuilder();
                        Matcher km = KEY.matcher(joinedBk);
                        boolean first = true;
                        while (km.find()) {
                            if (!first) toks.append(' ');
                            toks.append(km.group(1));
                            first = false;
                        }
                        keys = keysIn(toks.toString());
                    }
                    check(q, keys, p + ":" + (ln + 1 + lineOffset),
                            clauseAround(u.text, qOpen, q.length()), keysIn(u.text));
                }
            }
        }

        findings.sort((x, y) -> {
            int c = cmpCp(x[0], y[0]);
            return c != 0 ? c : cmpCp(x[1], y[1]);
        });
        for (String[] f : findings) System.out.println("  [" + f[0] + "] " + f[1]);

        List<String> uns = new ArrayList<>(new TreeSet<>(unfiled));
        Collections.sort(uns, quoted_string_audit::cmpCp);
        for (String u : uns) System.out.println("  [QUOT_UNFILED_SOURCE] " + u);

        List<String> crs = new ArrayList<>(new TreeSet<>(cross));
        Collections.sort(crs, quoted_string_audit::cmpCp);
        for (String c : crs.subList(0, Math.min(12, crs.size())))
            System.out.println("  [QUOT_VERIFIED_IN_OTHER_KEY] " + c);

        List<String> amb = new ArrayList<>(new TreeSet<>(ambiguous));
        Collections.sort(amb, quoted_string_audit::cmpCp);
        for (String at : amb.subList(0, Math.min(12, amb.size())))
            System.out.println("  [QUOT_AMBIGUOUS_PREFIX] " + at + " \u2014 a short form naming more than one "
                    + "filed key; the gate accepts the quotation if any candidate prints it, and the citation "
                    + "is ambiguous on the page");

        System.out.println("quoted_string_audit: quotations examined: " + examined + "; attributed to a key: "
                + attributed + "; verified in that source: " + verified + "; self-attributed: " + selfattr
                + "; unfiled-source notes: " + new HashSet<>(unfiled).size()
                + "; quoted spans skipped as non-prose (link/URL/single token): " + skippedNonprose
                + "; record quotations naming no key: " + recordTerms
                + "; verified by a key outside the quotation's own clause: " + new HashSet<>(cross).size()
                + "; ambiguous short-form citations: " + new HashSet<>(ambiguous).size()
                + "; findings: " + findings.size());
        if (examined == 0) {
            System.out.println("quoted_string_audit: examined nothing \u2014 the invocation checked no quotation "
                    + "(a vacuous pass)");
            System.exit(a.strict ? 1 : 0);
        }
        System.exit((a.strict && !findings.isEmpty()) ? 1 : 0);
    }

    static long countSpaces(String s) {
        return s.chars().filter(c -> c == ' ').count();
    }
}
