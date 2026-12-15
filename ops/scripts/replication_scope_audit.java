// replication_scope_audit.java — coverage universals in a replication claim need a scope marker.
//
// Port of ops/scripts/replication_scope_audit.py to Java 25 single-file launcher form.
// Same CLI flags, same printed lines, same exit codes (WARN/exit 0; --strict exit 1 on findings).
//
// Why this gate exists (G0 round 6, sophist F8): the cycle's appendix and summary state, in the field a
// reader skims for "replicated?", claims of the form "Not replicated", "First independent test", "the only
// randomized test", "no comparable design found". Each is a universal over the whole literature. The same
// section states that replication "was not systematically searched". A bound on a non-systematic search
// cannot establish a *first*, an *only*, or an *absence*: it establishes only what was retrieved. Round 5
// punished exactly this move for `Only measured` and `the dopaminergic arm is unmeasured`; the replication
// cells were the surviving instance, and the literal ban list could not see them.
//
// Rule: a line making a coverage claim about replication must name the bound — the search base, or that
// replication was not systematically searched, or that the statement is about the retrieved set.
//
// Usage:
//   java ops/scripts/replication_scope_audit.java \
//       --typ <appendix.typ> --section '<sec:label>' \
//       --doc <summary.md> [--doc ...] --base-file <search-log.md> --strict
//   --show-keywords prints the keyword/universal/marker lists and exits 0.

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class replication_scope_audit {
    static final int PYFLAGS = Pattern.UNICODE_CHARACTER_CLASS;
    static final int PYI = Pattern.UNICODE_CHARACTER_CLASS | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

    // Coverage universals: properties of the literature asserted from a property of the search.
    static final String[][] UNIVERSAL = {
        { "\\bnot\\s+(independently\\s+)?replicated\\b", "unbounded \"not replicated\"" },
        { "\\bunreplicated\\b", "unbounded \"unreplicated\"" },
        { "\\bfirst\\s+independent\\s+test\\b", "claims primacy over all literature" },
        { "\\bonly\\s+randomi[sz]ed\\s+test\\b", "claims exclusivity over all literature" },
        { "\\bno\\b[^.;\\n]{0,80}\\bfound\\b", "claims an absence found by non-systematic search" },
        { "\\bno\\s+second\\s+body\\b", "claims no second body exists" },
        { "\\bhas\\s+no\\s+second\\b", "claims no second body exists" },
        { "\\bno\\s+independent\\s+replication\\b", "claims no independent replication exists" },
        { "\\bno\\s+replication\\s+of\\b", "claims no replication exists" },
        { "\\bno\\s+randomi[sz]ed\\s+(trial|controlled\\s+trial|rct)\\b", "claims no randomised trial exists" },
        { "\\bno\\s+rcts?\\b", "claims no RCT exists" },
        { "\\bno\\s+(published|peer-reviewed|comparable|adequate)\\s+(study|studies|trial|trials|cohort|design|body)\\b",
          "claims an absent literature" },
        { "\\bzero\\s+(independent\\s+)?(replications?|studies|trials|cohorts?|bodies)\\b", "counts the literature as empty" },
        { "\\bno\\s+(published\\s+|identified\\s+|retrieved\\s+)?(trial|trials|study|studies|cohort|cohorts|body|bodies)"
          + "\\b[^.;\\n]{0,60}\\b(report|measure|show|exist|include|enrol|recruit|stratif|examin|stud|describ|"
          + "evaluat|compar|find|analys|randomi[sz]|stratif|monitor|assess|document|trial|test)\\w*\\b",
          "claims an absent literature" },
        { "\\bno\\s+(any\\s+)?(trials?|studies?|cohorts?)\\s+(in|among|for|that)\\b", "claims an empty literature in a named base" },
        { "\\bthere\\s+(is|are)\\s+no\\s+(published\\s+)?(trial|trials|study|studies|cohort|cohorts|body|bodies)\\b",
          "claims an empty literature" },
    };

    // Any of these binds the claim to the artifact that produced it.
    static final String[] MARKER = {
        "this cycle\\'s search base",
        "this cycle\\'s search\\b",
        "not systematically searched",
        "search base",
    };

    static final Pattern QUOTED = Pattern.compile("`[^`]*`|\"[^\"]*\"|\u201c[^\u201d]*\u201d", PYFLAGS);
    static final Pattern REPLICATION_FIELD = Pattern.compile(
        "\\*Replication:\\*\\*?|\\*\\*Replication:\\*\\*|Replication:", PYI);
    static final Pattern KEYWORD = Pattern.compile(
        "replicat|second body|independent|corroborat|converge|consisten|confirm|corroborat|"
        + "cohort|stud(?:y|ies)|design|body|literature|trial", PYI);
    static final String[] STRONG = new String[UNIVERSAL.length];
    static {
        for (int i = 0; i < UNIVERSAL.length; i++) STRONG[i] = UNIVERSAL[i][0];
    }
    static final Pattern TEX_CMD = Pattern.compile("\\\\[a-zA-Z]+|\\\\[^a-zA-Z]", PYFLAGS);
    static final Pattern AUTHOR_EQ = Pattern.compile("author\\s*=\\s*", PYFLAGS);
    static final Pattern BIB_ENTRY = Pattern.compile("@\\w+\\{([^,]+),", PYFLAGS);
    static final Pattern AND_SPLIT = Pattern.compile("\\s+and\\s+", PYFLAGS);
    static final Pattern INITIAL = Pattern.compile("\\b([A-Z])", PYFLAGS);
    static final Pattern DISCLOSURE = Pattern.compile(
        "co-auth|coauthor|co-author|not independent|not independently|"
        + "share[sd]? authorship|shared authorship|same presenter|one body of work|"
        + "non-independence", PYI);
    static final Pattern FIELD_HEAD = Pattern.compile(
        "^\\s*[-*]?\\s*\\*(?:[A-Za-z][^*]{0,40}):\\*|^\\s*[-\\d]{2,4}\\s", PYI);
    static final Pattern BASE_PHRASE = Pattern.compile("this cycle's search base", PYI);
    static final Pattern BASE_DEF = Pattern.compile(
        "^[ \t>*#-]*Search base \\(definition", PYI | Pattern.MULTILINE);
    static final Pattern ABSENT = Pattern.compile(
        "\\bno\\s+second\\s+body\\b|\\bno\\s+other\\b[^.;]{0,90}?\\bretrieved\\b", PYI);
    static final Pattern SCOPE3 = Pattern.compile(
        "positive|same\\s+direction|same\\s+measure|measure\\s+the\\s+same|"
        + "in\\s+the\\s+same\\s+population|direction\\s+consist|consistent\\s+with|"
        + "direction-only|not\\s+an\\s+independent", PYI);
    static final Pattern CITED = Pattern.compile("@([A-Za-z][A-Za-z0-9]+)", PYFLAGS);
    static final Pattern BLOCK_HEAD = Pattern.compile("^\\s*(===|#{2,4}\\s)", PYFLAGS);
    static final Pattern CITED_ALL = Pattern.compile("@?([A-Z][A-Za-z0-9]{5,})", PYFLAGS);

    record Target(String path, int base, List<String> lines) {}
    record Finding(String path, int ln, String hit, String why, String ctx) {}
    record SelfRefute(String path, int ln, String hit, List<String> cited, String ctx) {}
    record Overlap(String path, int ln, String ka, String kb, List<String> shared, boolean typst) {}
    record AuthorName(String surname, String initials) {}
    static class Block {
        String path;
        int start;
        List<String> text = new ArrayList<>();
    }

    static String cpSlice(String s, int from, int to) {
        if (s == null) return null;
        int len = s.length();
        if (from < 0) from = 0;
        if (to > len) to = len;
        if (from >= to) return "";
        int a = s.offsetByCodePoints(0, Math.min(s.codePointCount(0, len), from));
        int b = s.offsetByCodePoints(0, Math.min(s.codePointCount(0, len), to));
        return s.substring(a, b);
    }

    static int cpLen(String s) {
        return s.codePointCount(0, s.length());
    }

    static String pyStrip(String s) {
        int n = s.length();
        int a = 0;
        while (a < n) {
            int cp = s.codePointAt(a);
            if (!isPySpace(cp)) break;
            a += Character.charCount(cp);
        }
        int b = n;
        while (b > a) {
            int cp = s.codePointBefore(b);
            if (!isPySpace(cp)) break;
            b -= Character.charCount(cp);
        }
        return s.substring(a, b);
    }

    static boolean isPySpace(int cp) {
        return Character.isWhitespace(cp) || Character.isSpaceChar(cp)
            || cp == 0x85 || (cp >= 0x1c && cp <= 0x1f);
    }

    static String readText(String path, boolean replace) throws IOException {
        byte[] bytes = Files.readAllBytes(Paths.get(path));
        CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
            .onMalformedInput(replace ? CodingErrorAction.REPLACE : CodingErrorAction.REPORT)
            .onUnmappableCharacter(replace ? CodingErrorAction.REPLACE : CodingErrorAction.REPORT);
        String s;
        try {
            s = dec.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            throw new IOException(e);
        }
        if (s.indexOf('\r') >= 0) {
            s = s.replace("\r\n", "\n").replace("\r", "\n");
        }
        return s;
    }

    static String[] splitLines(String s) {
        return s.split("\n", -1);
    }

    static String unquoted(String s) {
        Matcher m = QUOTED.matcher(s);
        StringBuilder sb = new StringBuilder();
        int last = 0;
        while (m.find()) {
            sb.append(s, last, m.start());
            int n = cpLen(m.group(0));
            sb.append(" ".repeat(n));
            last = m.end();
        }
        sb.append(s, last, s.length());
        return sb.toString();
    }

    static String authorField(String text, int start) {
        int regionEnd = Math.min(text.length(), start + 3000);
        Matcher m = AUTHOR_EQ.matcher(text);
        m.region(start, regionEnd);
        if (!m.find()) return null;
        int i = m.end();
        while (i < text.length() && " \t\r\n".indexOf(text.charAt(i)) >= 0) i++;
        if (i >= text.length()) return null;
        if (text.charAt(i) == '"') {
            int j = text.indexOf('"', i + 1);
            return j > 0 ? text.substring(i + 1, j) : null;
        }
        if (text.charAt(i) != '{') return null;
        int depth = 0;
        int j = i;
        while (j < text.length()) {
            char ch = text.charAt(j);
            if (ch == '{') depth++;
            else if (ch == '}') {
                depth--;
                if (depth == 0) return text.substring(i + 1, j);
            }
            j++;
        }
        return null;
    }

    static AuthorName oneName(String part) {
        part = TEX_CMD.matcher(part).replaceAll("").replace("{", "").replace("}", "");
        part = pyStrip(part);
        if (part.isEmpty()) return null;
        String sur, given;
        int comma = part.indexOf(',');
        if (comma >= 0) {
            sur = part.substring(0, comma);
            given = part.substring(comma + 1);
        } else {
            sur = part;
            given = "";
        }
        sur = Normalizer.normalize(pyStrip(sur), Normalizer.Form.NFKD);
        StringBuilder ascii = new StringBuilder();
        for (int i = 0; i < sur.length(); ) {
            int cp = sur.codePointAt(i);
            i += Character.charCount(cp);
            if (cp <= 0x7f) ascii.append((char) cp);
        }
        sur = ascii.toString().replaceAll("[^A-Za-z]", "").toLowerCase();
        StringBuilder init = new StringBuilder();
        Matcher im = INITIAL.matcher(pyStrip(given));
        while (im.find()) init.append(im.group(1));
        if (cpLen(sur) >= 2) return new AuthorName(sur, init.toString());
        return null;
    }

    static Map<String, List<AuthorName>> loadAuthors(String bibDir) throws IOException {
        Map<String, List<AuthorName>> out = new LinkedHashMap<>();
        Path dir = Paths.get(bibDir);
        List<Path> bibs = new ArrayList<>();
        if (Files.isDirectory(dir)) {
            try (Stream<Path> st = Files.list(dir)) {
                st.filter(p -> p.getFileName().toString().endsWith(".bib"))
                  .forEach(bibs::add);
            }
        }
        bibs.sort(Comparator.comparing(Path::toString));
        for (Path bib : bibs) {
            String t = readText(bib.toString(), true);
            Matcher m = BIB_ENTRY.matcher(t);
            while (m.find()) {
                String key = pyStrip(m.group(1));
                String raw = authorField(t, m.end());
                if (raw == null) continue;
                List<AuthorName> names = new ArrayList<>();
                String[] parts = AND_SPLIT.split(raw, -1);
                for (String p : parts) {
                    AuthorName n = oneName(p);
                    if (n != null) names.add(n);
                }
                out.putIfAbsent(key, names);
            }
        }
        return out;
    }

    static List<String> overlapSurnames(List<AuthorName> na, List<AuthorName> nb) {
        Set<String> shared = new TreeSet<>();
        for (AuthorName x : na) {
            for (AuthorName y : nb) {
                if (x.surname().equals(y.surname())
                    && (x.initials().isEmpty() || y.initials().isEmpty()
                        || x.initials().charAt(0) == y.initials().charAt(0))) {
                    shared.add(x.surname());
                }
            }
        }
        return new ArrayList<>(shared);
    }

    record SliceResult(List<String> lines, int extra, int start) {}

    static SliceResult sectionSlice(List<String> lines, String label) {
        int start = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains(label)) {
                start = i;
                break;
            }
        }
        if (start < 0) return new SliceResult(null, 0, -1);
        List<String> out = lines.subList(start + 1, lines.size());
        int extra = 0;
        for (int i = 1; i < out.size(); i++) {
            if (out.get(i).startsWith("== ")) extra++;
        }
        return new SliceResult(out, extra, start);
    }

    static List<String> bodyWithContinuation(List<String> lines, int i) {
        // returns [body, j-string] via pair
        String body = lines.get(i);
        int j = i + 1;
        while (j < lines.size() && lines.get(j).startsWith("  ") && cpLen(body) < 600) {
            if (FIELD_HEAD.matcher(lines.get(j)).lookingAt()) break;
            body += " " + pyStrip(lines.get(j));
            j++;
        }
        List<String> res = new ArrayList<>(2);
        res.add(body);
        res.add(Integer.toString(j));
        return res;
    }

    static boolean anySearch(String pattern, String s, int flags) {
        return Pattern.compile(pattern, flags).matcher(s).find();
    }

    public static void main(String[] args) {
        System.exit(run(args));
    }

    static int run(String[] args) {
        List<String> typ = new ArrayList<>();
        List<String> doc = new ArrayList<>();
        String section = null;
        boolean showKeywords = false;
        String bibDir = null;
        String baseFile = null;
        boolean strict = false;
        for (int idx = 0; idx < args.length; idx++) {
            String arg = args[idx];
            String name = arg;
            String inline = null;
            if (arg.startsWith("--") && arg.contains("=")) {
                int eq = arg.indexOf('=');
                name = arg.substring(0, eq);
                inline = arg.substring(eq + 1);
            }
            switch (name) {
                case "--typ" -> {
                    if (inline == null) {
                        if (++idx >= args.length) return usage();
                        inline = args[idx];
                    }
                    typ.add(inline);
                }
                case "--doc" -> {
                    if (inline == null) {
                        if (++idx >= args.length) return usage();
                        inline = args[idx];
                    }
                    doc.add(inline);
                }
                case "--section" -> {
                    if (inline == null) {
                        if (++idx >= args.length) return usage();
                        inline = args[idx];
                    }
                    section = inline;
                }
                case "--show-keywords" -> showKeywords = true;
                case "--bib-dir" -> {
                    if (inline == null) {
                        if (++idx >= args.length) return usage();
                        inline = args[idx];
                    }
                    bibDir = inline;
                }
                case "--base-file" -> {
                    if (inline == null) {
                        if (++idx >= args.length) return usage();
                        inline = args[idx];
                    }
                    baseFile = inline;
                }
                case "--strict" -> strict = true;
                default -> { return usage(); }
            }
        }

        if (showKeywords) {
            System.out.println("KEYWORD: " + KEYWORD.pattern());
            System.out.println("MARKER: " + String.join(" | ", MARKER));
            for (String[] u : UNIVERSAL) {
                boolean strong = java.util.Arrays.asList(STRONG).contains(u[0]);
                String s = strong ? " [STRONG: fires without a keyword]" : "";
                System.out.println("UNIVERSAL: " + u[0] + "  (" + u[1] + ")" + s);
            }
            return 0;
        }

        List<Target> targets = new ArrayList<>();
        if (!typ.isEmpty()) {
            if (section == null) {
                System.err.println("replication_scope_audit: --typ requires --section (the cycle section) — refusing");
                return 1;
            }
            for (String p : typ) {
                String content;
                try {
                    content = readText(p, true);
                } catch (IOException e) {
                    System.err.println("replication_scope_audit: [MISSING_FILE] " + p);
                    return 1;
                }
                List<String> lines = List.of(splitLines(content));
                SliceResult sl = sectionSlice(lines, section);
                if (sl.lines() == null) {
                    System.err.println("replication_scope_audit: [LABEL_NOT_FOUND] " + section + " in " + p);
                    return 1;
                }
                int off = sl.start();
                if (sl.extra() > 0) {
                    System.out.println("replication_scope_audit: scope note — " + sl.extra()
                        + " level-2 heading(s) after " + section
                        + ": the slice covers later sections too (mirrors fragment_ledger)");
                }
                targets.add(new Target(p, off + 2, sl.lines()));
            }
        }
        for (String p : doc) {
            String content;
            try {
                content = readText(p, true);
            } catch (IOException e) {
                System.err.println("replication_scope_audit: [MISSING_FILE] " + p);
                return 1;
            }
            targets.add(new Target(p, 1, List.of(splitLines(content))));
        }

        List<Finding> findings = new ArrayList<>();
        int scannedFields = 0;
        int scannedLines = 0;
        int scannedSelfref = 0;
        int scopedSelfref = 0;
        int[] totalPairs = { 0 };
        int[] disclosed = { 0 };

        if (targets.isEmpty()) {
            System.err.println("replication_scope_audit: [EMPTY_SCAN] no scope (--typ requires --section; --doc names records)");
            return 1;
        }

        Map<String, Set<Integer>> covered = new HashMap<>();
        // Pass 1 — the labelled replication fields.
        for (Target t : targets) {
            String path = t.path();
            List<String> lines = t.lines();
            Set<Integer> cov = covered.computeIfAbsent(path, k -> new HashSet<>());
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (!REPLICATION_FIELD.matcher(line).find()) continue;
                List<String> bc = bodyWithContinuation(lines, i);
                String body = bc.get(0);
                int j = Integer.parseInt(bc.get(1));
                scannedFields++;
                for (int k = i; k < j; k++) cov.add(k);
                boolean bounded = false;
                for (String mk : MARKER) {
                    if (anySearch(mk, body, PYI)) { bounded = true; break; }
                }
                if (!bounded) {
                    String uq = unquoted(body);
                    for (String[] u : UNIVERSAL) {
                        Matcher m = Pattern.compile(u[0], PYI).matcher(uq);
                        if (m.find()) {
                            findings.add(new Finding(path, t.base() + i, cpSlice(m.group(0), 0, 48),
                                u[1], cpSlice(body, 0, 220)));
                            break;
                        }
                    }
                }
            }
        }

        // Pass 2 — every other line in scope.
        for (Target t : targets) {
            String path = t.path();
            List<String> lines = t.lines();
            Set<Integer> cov = covered.getOrDefault(path, new HashSet<>());
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (baseFile != null && path.equals(baseFile)) continue;
                if (cov.contains(i) || pyStrip(line).isEmpty()) continue;
                String uqLine = unquoted(line);
                boolean strong = false;
                for (String pat : STRONG) {
                    if (Pattern.compile(pat, PYI).matcher(uqLine).find()) { strong = true; break; }
                }
                if (!(strong || KEYWORD.matcher(line).find())) continue;
                scannedLines++;
                String hit = null;
                String whyHit = null;
                for (String[] u : UNIVERSAL) {
                    Matcher m = Pattern.compile(u[0], PYI).matcher(uqLine);
                    if (m.find()) {
                        hit = cpSlice(m.group(0), 0, 48);
                        whyHit = u[1] + " (outside a Replication field)";
                        break;
                    }
                }
                if (hit == null) continue;
                List<String> bc = bodyWithContinuation(lines, i);
                String body = bc.get(0);
                boolean bounded = false;
                for (String mk : MARKER) {
                    if (anySearch(mk, body, PYI)) { bounded = true; break; }
                }
                if (bounded) continue;
                findings.add(new Finding(path, t.base() + i, hit, whyHit, cpSlice(body, 0, 220)));
            }
        }

        // The bound itself must be defined somewhere the reader can reach.
        boolean usedBound = false;
        outer:
        for (Target t : targets) {
            for (String l : t.lines()) {
                if (BASE_PHRASE.matcher(l).find()) { usedBound = true; break outer; }
            }
        }
        if (usedBound) {
            if (baseFile == null) {
                findings.add(new Finding("<none>", 0, "this cycle's search base",
                    "the bound is used in scope and no --base-file was given (undefined bound)", ""));
            } else if (!Files.isRegularFile(Paths.get(baseFile))) {
                findings.add(new Finding(baseFile, 0, baseFile, "the --base-file named is not a file", ""));
            } else {
                String bt;
                try {
                    bt = readText(baseFile, true);
                } catch (IOException e) {
                    bt = "";
                }
                if (!BASE_DEF.matcher(bt).find()) {
                    findings.add(new Finding(baseFile, 0, "Search base (definition",
                        "the bound \"this cycle's search base\" is used in scope and the base file "
                        + "carries no definition heading at the start of a line", ""));
                }
            }
        }

        // Pass 3: a body-level absence claim refuted by the body it names in the same field.
        List<SelfRefute> selfRefute = new ArrayList<>();
        for (Target t : targets) {
            String path = t.path();
            List<String> lines = t.lines();
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                Matcher m = ABSENT.matcher(line);
                if (!m.find()) continue;
                List<String> bc = bodyWithContinuation(lines, i);
                String body = bc.get(0);
                String tail = body.substring(m.end());
                List<String> cited = new ArrayList<>();
                Matcher cm = CITED.matcher(tail);
                while (cm.find()) cited.add(cm.group(1));
                boolean scoped = SCOPE3.matcher(body).find();
                if (!cited.isEmpty() && scoped) scopedSelfref++;
                if (!cited.isEmpty() && !scoped) {
                    TreeSet<String> uniq = new TreeSet<>(cited);
                    selfRefute.add(new SelfRefute(path, t.base() + i, cpSlice(m.group(0), 0, 40),
                        new ArrayList<>(uniq), cpSlice(body, 0, 200)));
                    scannedSelfref++;
                }
            }
        }

        // Pass 4: author overlap between cited keys.
        List<Overlap> overlaps = new ArrayList<>();
        if (bibDir != null) {
            Map<String, List<AuthorName>> keyAuthors;
            try {
                keyAuthors = loadAuthors(bibDir);
            } catch (IOException e) {
                keyAuthors = new HashMap<>();
            }
            List<Block> blocks = new ArrayList<>();
            for (Target t : targets) {
                Block cur = null;
                List<String> lines = t.lines();
                for (int n = 0; n < lines.size(); n++) {
                    String l = lines.get(n);
                    if (BLOCK_HEAD.matcher(l).lookingAt()) {
                        cur = new Block();
                        cur.path = t.path();
                        cur.start = t.base() + n;
                        blocks.add(cur);
                    } else if (cur != null) {
                        cur.text.add(l);
                    }
                }
            }
            Set<String> citedAll = new TreeSet<>();
            for (Target t : targets) {
                String joined = String.join("\n", t.lines());
                Matcher m = CITED_ALL.matcher(joined);
                while (m.find()) citedAll.add(m.group(1));
            }
            List<String> present = new ArrayList<>();
            for (String k : citedAll) {
                if (keyAuthors.containsKey(k)) present.add(k);
            }
            for (int i = 0; i < present.size(); i++) {
                String ka = present.get(i);
                for (int j = i + 1; j < present.size(); j++) {
                    String kb = present.get(j);
                    List<String> shared = overlapSurnames(keyAuthors.get(ka), keyAuthors.get(kb));
                    if (shared.isEmpty()) continue;
                    totalPairs[0]++;
                    Block hitBlk = null;
                    for (Block blk : blocks) {
                        String txt = String.join("\n", blk.text);
                        if (txt.contains(ka) && txt.contains(kb)) {
                            hitBlk = blk;
                            boolean disc = false;
                            for (String l : blk.text) {
                                if (DISCLOSURE.matcher(l).find()
                                    && Pattern.compile("@" + Pattern.quote(kb), PYFLAGS).matcher(l).find()) {
                                    disc = true;
                                    break;
                                }
                            }
                            if (!disc) {
                                for (String l : blk.text) {
                                    if (DISCLOSURE.matcher(l).find()
                                        && Pattern.compile("@" + Pattern.quote(ka), PYFLAGS).matcher(l).find()) {
                                        disc = true;
                                        break;
                                    }
                                }
                            }
                            if (disc) {
                                disclosed[0]++;
                            } else {
                                overlaps.add(new Overlap(blk.path, blk.start, ka, kb, shared,
                                    blk.path.endsWith(".typ")));
                            }
                            break;
                        }
                    }
                }
            }
        }

        int unscopedSelfref = selfRefute.size();
        for (Finding f : findings) {
            System.out.println("  [UNSCOPED_REPLICATION] " + f.path() + ":" + f.ln() + " — " + f.why()
                + ": \"" + f.hit() + "\"");
            System.out.println("      " + f.ctx());
        }
        for (SelfRefute s : selfRefute) {
            StringBuilder c = new StringBuilder();
            for (int i = 0; i < s.cited().size(); i++) {
                if (i > 0) c.append(", ");
                c.append("@").append(s.cited().get(i));
            }
            System.out.println("  [SELF_REFUTING_ABSENCE] " + s.path() + ":" + s.ln() + " — the field asserts \""
                + s.hit() + "\" and cites, in the same field, " + c
                + ": the cited body is a retrieved body, so the field refutes its own absence claim. Scope the claim "
                + "(name what kind of body is absent — e.g. \"no second body testing the same measure in the same direction\") "
                + "and keep the bound.");
            System.out.println("      " + s.ctx());
        }
        List<Overlap> docPairs = new ArrayList<>();
        List<Overlap> typstPairs = new ArrayList<>();
        for (Overlap o : overlaps) {
            if (o.typst()) typstPairs.add(o);
            else docPairs.add(o);
        }
        for (Overlap o : docPairs) {
            System.out.println("  [AUTHOR_OVERLAP_REVIEW] " + o.path() + ":" + o.ln() + " — " + o.ka()
                + " and " + o.kb() + " share authorship (" + String.join(", ", o.shared())
                + ") in a Markdown record block. Signal, not a finding: guides and records cite prior literature "
                + "lists, and a disclosure duty there is not a claim the published document makes. It becomes a "
                + "finding when the same pair sits in a published appendix entry.");
        }
        for (Overlap o : typstPairs) {
            System.out.println("  [AUTHOR_OVERLAP_UNDISCLOSED] " + o.path() + ":" + o.ln() + " — " + o.ka()
                + " and " + o.kb() + " share authorship (" + String.join(", ", o.shared())
                + ") and sit in the same entry block with no disclosure line naming both keys. Disclose it: name "
                + "the overlap and say what it does to the independence of the two bodies (measured 2026-12-11: "
                + "Wynchank/Kooij co-author the Jakobsdóttir cohort; Mosconi co-authors the Andy meta-analysis; "
                + "Chang/Larsson/Garcia-Argibay co-author Zhang and Farhat).");
        }
        System.out.println("replication_scope_audit: "
            + (findings.size() + selfRefute.size() + typstPairs.size()) + " finding(s); "
            + scannedFields + " replication field(s) (label-scoped) + " + scannedLines + " claim line(s) "
            + "(line-scoped) examined in " + targets.size() + " scope(s); " + unscopedSelfref
            + " unscoped self-refuting absence field(s) reported and " + scopedSelfref + " scoped; "
            + disclosed[0] + "/" + totalPairs[0] + " author-overlap pair(s) disclosed "
            + "(" + typstPairs.size() + " undisclosed in published scopes, " + docPairs.size() + " in records)");
        return (strict && (!findings.isEmpty() || !selfRefute.isEmpty() || !typstPairs.isEmpty())) ? 1 : 0;
    }

    static int usage() {
        System.err.println("replication_scope_audit: unrecognized argument");
        return 2;
    }
}
