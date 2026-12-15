// cert_drift.java — certainty-consistency gate for the integrate-topic pipeline.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/cert_drift.py (port; same checks, same output lines, same exit codes).
//   Why: the hand comparison G0 rounds 1–3 did left 12 of 13 certainty-bearing rows unchecked while
//     printing "0 findings"; a vacuous pass read as a pass.
//   Verify:   java --source 25 ops/scripts/cert_drift.java --stream adhd-menopause-dopamine-midlife \
//               --doc tmp/synthesis-adhd-menopause-dopamine-midlife-2026-12-09.md \
//               --doc ops/plans/adhd-menopause-dopamine-midlife-integration-plan.md \
//               --doc ops/research/literature-summary-adhd-menopause-dopamine-midlife-2026-12-09.md \
//               --plan ops/plans/adhd-menopause-dopamine-midlife-integration-plan.md \
//               --require-empty-bump-log --strict
//             Expect: a denominator block ("rows with a certainty", "checkable against a bib value",
//             "with no key named"), and 0 findings on a clean cycle. "rows with a certainty: 0" means
//             the gate checked nothing — treat a vacuous pass as a finding, not as a pass.
//   Semantics: warn by default (exit 0, findings printed). --strict exits 1 on any finding.
//              --require-empty-bump-log adds the Phase 6 check: the plan's bump log must be empty.
//
// Rules enforced
//   1. CONTAINER_OVER_SOURCE  a container/inventory row states a certainty higher than the
//       bib certainty of a key it cites. A container may not out-score its source.
//   2. MISMATCH              a row cites a key and a certainty the bib does not carry, where
//       the row is the cycle's own inventory (the plan and synthesis must agree with the bib).
//   3. PROSE_NUMBER          a numeric effect size appears in a row whose container column is
//       empty/absent (prose carries evidence, not mechanisms).
//   4. BUMP_LOG_NOT_EMPTY    the plan's "Certainty Bump Log" table has rows while the active
//       caps say no bumps (checked only when --require-empty-bump-log is passed).
//
// Markdown tables are parsed by header name: a table with a `Cert` (or `cert`) column and a
// `Container` column is treated as an environment inventory; a row's keys are the
// `AuthorYEAR…` tokens it names. Read-only.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class cert_drift {
    static final int U = Pattern.UNICODE_CHARACTER_CLASS;
    static final Pattern TOKEN = Pattern.compile("\\b[A-Z][A-Za-z]{1,20}\\d{4}[A-Za-z]*\\b", U);
    static final Pattern NUM = Pattern.compile("(?<![\\w.])\\d\\.\\d{2}(?![\\w])", U);

    record BibEntry(Double cert, String stream) {}

    static String normalizeNewlines(String s) {
        if (s.indexOf('\r') < 0) return s;
        return s.replace("\r\n", "\n").replace("\r", "\n");
    }

    static String readStrict(String p) throws IOException {
        return normalizeNewlines(Files.readString(Path.of(p), StandardCharsets.UTF_8));
    }

    static String readReplace(String p) throws IOException {
        return normalizeNewlines(new String(Files.readAllBytes(Path.of(p)), StandardCharsets.UTF_8));
    }

    static Map<String, BibEntry> loadBib(String bibDir) throws IOException {
        Map<String, BibEntry> out = new LinkedHashMap<>();
        if (!Files.isDirectory(Path.of(bibDir))) return out;
        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(Path.of(bibDir))) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".bib"))
                    .sorted()
                    .forEach(files::add);
        }
        Pattern art = Pattern.compile("@article\\{(\\w+),(.*?)\\n\\}", Pattern.DOTALL | U);
        Pattern certP = Pattern.compile("certainty\\s*=\\s*\\{([\\d.]+|n/a)\\}", U);
        Pattern streamP = Pattern.compile("research_stream\\s*=\\s*\\{([^}]*)\\}", U);
        for (Path f : files) {
            String txt = readStrict(f.toString());
            Matcher m = art.matcher(txt);
            while (m.find()) {
                String body = m.group(2);
                Matcher c = certP.matcher(body);
                Matcher s = streamP.matcher(body);
                Double cert = null;
                if (c.find() && !c.group(1).equals("n/a")) cert = Double.parseDouble(c.group(1));
                String stream = s.find() ? s.group(1) : "";
                out.put(m.group(1), new BibEntry(cert, stream));
            }
        }
        return out;
    }

    record Row(List<String> header, List<String> cells, int lineNo) {}
    record Orphan(int lineNo, String text) {}

    static String stripPipes(String s) {
        int a = 0, b = s.length();
        while (a < b && s.charAt(a) == '|') a++;
        while (b > a && s.charAt(b - 1) == '|') b--;
        return s.substring(a, b);
    }

    static List<String> splitTrimPipe(String line, boolean lower) {
        String s = stripPipes(line.strip());
        String[] parts = s.split("\\|", -1);
        List<String> out = new ArrayList<>(parts.length);
        for (String c : parts) {
            String v = c.strip();
            if (lower) v = v.toLowerCase(Locale.ROOT);
            out.add(v);
        }
        return out;
    }

    static Object[] tables(String text) {
        List<Row> rows = new ArrayList<>();
        Set<Integer> consumed = new HashSet<>();
        List<String> lines = Arrays.asList(text.split("\n", -1));
        Pattern sep = Pattern.compile("^\\|[\\s:|-]+\\|$");
        int i = 0;
        while (i < lines.size() - 1) {
            if (lines.get(i).strip().startsWith("|")
                    && sep.matcher(lines.get(i + 1).strip()).matches()) {
                List<String> header = splitTrimPipe(lines.get(i), true);
                consumed.add(i);
                consumed.add(i + 1);
                i += 2;
                while (i < lines.size() && lines.get(i).strip().startsWith("|")) {
                    List<String> cells = splitTrimPipe(lines.get(i), false);
                    rows.add(new Row(header, cells, i + 1));
                    consumed.add(i);
                    i += 1;
                }
            } else {
                i += 1;
            }
        }
        List<Orphan> orphans = new ArrayList<>();
        for (int j = 0; j < lines.size(); j++) {
            if (!consumed.contains(j) && lines.get(j).strip().startsWith("|")) {
                String l = lines.get(j);
                orphans.add(new Orphan(j + 1, l.substring(0, Math.min(80, l.length()))));
            }
        }
        return new Object[]{rows, orphans};
    }

    static boolean isFindingContainer(String container) {
        String head = Pattern.compile("\\(|—|-{2}").split(container, 2)[0];
        return Pattern.compile("#(clinical-)?finding\\b", U).matcher(head).find();
    }

    static boolean hasNum(String s) {
        return NUM.matcher(s).find();
    }

    static void usage(String msg) {
        System.err.println("cert_drift: " + msg);
        System.exit(2);
    }

    public static void main(String[] args) throws Exception {
        String stream = null;
        List<String> docs = new ArrayList<>();
        String plan = null;
        String bibDir = "src/main/typst/mecfs/bib";
        boolean requireEmptyBump = false;
        boolean strict = false;

        for (int i = 0; i < args.length; i++) {
            String raw = args[i];
            String arg = raw;
            String inlineVal = null;
            if (raw.startsWith("--") && raw.contains("=")) {
                int eq = raw.indexOf('=');
                arg = raw.substring(0, eq);
                inlineVal = raw.substring(eq + 1);
            }
            switch (arg) {
                case "--stream":
                    if (inlineVal != null) stream = inlineVal;
                    else { if (++i >= args.length) usage("argument --stream: expected one argument"); stream = args[i]; }
                    break;
                case "--doc":
                    if (inlineVal != null) docs.add(inlineVal);
                    else { if (++i >= args.length) usage("argument --doc: expected one argument"); docs.add(args[i]); }
                    break;
                case "--plan":
                    if (inlineVal != null) plan = inlineVal;
                    else { if (++i >= args.length) usage("argument --plan: expected one argument"); plan = args[i]; }
                    break;
                case "--bib-dir":
                    if (inlineVal != null) bibDir = inlineVal;
                    else { if (++i >= args.length) usage("argument --bib-dir: expected one argument"); bibDir = args[i]; }
                    break;
                case "--require-empty-bump-log":
                    requireEmptyBump = true;
                    break;
                case "--strict":
                    strict = true;
                    break;
                default:
                    usage("unrecognized arguments: " + raw);
            }
        }
        if (stream == null) usage("the following arguments are required: --stream");

        Map<String, BibEntry> bib = loadBib(bibDir);
        List<String[]> findings = new ArrayList<>();
        int examined = 0, checkable = 0, noKey = 0;

        for (String p : docs) {
            if (!Files.isRegularFile(Path.of(p))) {
                findings.add(new String[]{"MISSING_DOC", p});
                continue;
            }
            Object[] tab = tables(readReplace(p));
            @SuppressWarnings("unchecked") List<Row> rows = (List<Row>) tab[0];
            @SuppressWarnings("unchecked") List<Orphan> orphans = (List<Orphan>) tab[1];
            for (Orphan o : orphans) {
                findings.add(new String[]{"ORPHAN_ROW",
                        p + ":" + o.lineNo() + " pipe row in no table — " + o.text()});
            }
            for (Row row : rows) {
                List<String> header = row.header();
                List<String> cells = row.cells();
                int certI = -1;
                for (int j = 0; j < header.size(); j++) {
                    if (header.get(j).startsWith("cert")) { certI = j; break; }
                }
                int contI = -1;
                for (int j = 0; j < header.size(); j++) {
                    if (header.get(j).contains("container")) { contI = j; break; }
                }
                if (certI < 0 || certI >= cells.size()) continue;
                String raw = cells.get(certI);
                Matcher m = Pattern.compile("(\\d\\.\\d{2})", U).matcher(raw);
                List<String> keys = new ArrayList<>();
                String joined = String.join(" ", cells);
                Matcher tm = TOKEN.matcher(joined);
                while (tm.find()) {
                    if (bib.containsKey(tm.group())) keys.add(tm.group());
                }
                if (!m.find()) continue;
                double stated = Double.parseDouble(m.group(1));
                String container = (contI >= 0 && contI < cells.size()) ? cells.get(contI) : "";
                examined += 1;
                if (keys.isEmpty()) {
                    noKey += 1;
                    if (!container.isEmpty()) {
                        String c24 = container.substring(0, Math.min(24, container.length()));
                        findings.add(new String[]{"CONTAINER_NO_KEY",
                                String.format(Locale.ROOT,
                                        "%s:%d row states %.2f in container \"%s\" and names no bib key, so no source bounds it",
                                        p, row.lineNo(), stated, c24)});
                    }
                    continue;
                }
                checkable += 1;
                for (String k : keys) {
                    Double bibc = bib.get(k).cert();
                    if (bibc == null) continue;
                    if (stated > bibc + 1e-9) {
                        findings.add(new String[]{"CONTAINER_OVER_SOURCE",
                                String.format(Locale.ROOT, "%s:%d row cites %s at %.2f; bib carries %.2f",
                                        p, row.lineNo(), k, stated, bibc)});
                    } else if (isFindingContainer(container) && Math.abs(stated - bibc) > 1e-9) {
                        findings.add(new String[]{"MISMATCH",
                                String.format(Locale.ROOT, "%s:%d %s row states %.2f for %s; bib carries %.2f",
                                        p, row.lineNo(), container, stated, k, bibc)});
                    }
                }
                if (container.isEmpty()) {
                    boolean any = false;
                    for (String c : cells) {
                        if (hasNum(c)) { any = true; break; }
                    }
                    if (any) {
                        findings.add(new String[]{"PROSE_NUMBER",
                                p + ":" + row.lineNo() + " effect size in a row with no container column"});
                    }
                }
            }
        }

        if (plan != null && Files.isRegularFile(Path.of(plan)) && requireEmptyBump) {
            String t = readStrict(plan);
            int i = t.indexOf("## Certainty Bump Log");
            String body = "";
            if (i >= 0) {
                int j = t.indexOf("\n##", i + 1);
                if (j >= 0) body = t.substring(i, j);
                else body = t.substring(i, Math.max(i, t.length() - 1));
            }
            List<String> data = new ArrayList<>();
            Matcher pm = Pattern.compile("^\\|(.*)\\|$", Pattern.MULTILINE).matcher(body);
            while (pm.find()) {
                String r = pm.group(1);
                String rs = r.strip();
                if (rs.isEmpty()) continue;
                boolean onlyAllowed = true;
                for (int k = 0; k < rs.length(); k++) {
                    char ch = rs.charAt(k);
                    if (ch != '-' && ch != ':' && ch != ' ' && ch != '|') { onlyAllowed = false; break; }
                }
                if (onlyAllowed) continue;
                if (r.contains("Hypothesis")) continue;
                data.add(r);
            }
            if (!data.isEmpty()) {
                findings.add(new String[]{"BUMP_LOG_NOT_EMPTY",
                        plan + ": " + data.size() + " bump row(s) while the caps say no bumps"});
            }
        }

        findings.sort((a, b) -> {
            int c = a[0].compareTo(b[0]);
            return c != 0 ? c : a[1].compareTo(b[1]);
        });
        for (String[] f : findings) {
            System.out.println("  [" + f[0] + "] " + f[1]);
        }
        System.out.println("cert_drift: rows with a certainty: " + examined
                + "; checkable against a bib value: " + checkable
                + "; with no key named: " + noKey);
        System.out.println("cert_drift: " + findings.size() + " finding(s)");
        System.exit((strict && !findings.isEmpty()) ? 1 : 0);
    }
}
