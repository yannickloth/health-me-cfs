// citation_key_audit.java — mechanical citation gate for the integrate-topic pipeline.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/citation_key_audit.py (port; same checks, same output lines, same exit codes).
//   Why: in the adhd-menopause-dopamine-midlife cycle a fabricated citation key reached a Phase 2
//     synthesis, one paper was filed twice under two keys with two certainties, and a shorthand
//     ("Zhang2022") resolved to two different bib keys. Typst reports an unresolved bibliography entry
//     as a warning, so a passing build does not gate identity.
//   Verify:
//     # document text (hard scope): name the .typ files the cycle wrote
//     java --source 25 ops/scripts/citation_key_audit.java --stream adhd-menopause-dopamine-midlife \
//         --scope doc --scan src/main/typst/mecfs/appendices/appendix-h-annotated-bibliography.typ --strict
//     # records (info scope), and the merge record
//     java --source 25 ops/scripts/citation_key_audit.java --stream adhd-menopause-dopamine-midlife \
//         --scope meta --merged Hendrix2025AdrenergicMECFS=Hendrix2025AdrenergicDysfunction \
//         --scan ops/plans/<slug>-integration-plan.md ops/research/<slug>-literature-summary*.md
//     # whole-cycle diff scope, from the commit before Phase 1
//     java --source 25 ops/scripts/citation_key_audit.java --stream <slug> --base <pre-cycle-ref> --strict
//   Expected on this cycle's records: the shorthand list is printed, `Zhang2022` is shown AMBIGUOUS,
//     the merged key is shown MERGED, and exit is 0 in meta scope. Negative control: pass a .typ file
//     that cites `AuthorYYYYNoSuchKey` with --scope doc --strict and expect UNRESOLVED plus exit 1.
//   Semantics:
//     scope=doc (document text, `src/main/typst/mecfs/**`): SHORTHAND, AMBIGUOUS, MERGED_IN_DOC and
//       UNRESOLVED are hard findings — document text uses full case-exact keys only.
//     scope=meta (plans, research records, integration guides): SHORTHAND/AMBIGUOUS are INFO, MERGED
//       is INFO; UNRESOLVED and DOI/PMID collisions stay hard.
//     Warn mode prints findings and exits 0; --strict exits 1 on any hard finding. Read-only.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class citation_key_audit {
    static final int U = Pattern.UNICODE_CHARACTER_CLASS;
    static final Pattern TOKEN = Pattern.compile("\\b[A-Z][A-Za-z]{1,20}\\d{4}[A-Za-z]*\\b", U);
    static final String[] TEXT_EXT = {".typ", ".md", ".bib", ".txt", ".qmd"};

    record Entry(String doi, String pmid, String stream, String cert) {}

    static String normalizeNewlines(String s) {
        if (s.indexOf('\r') < 0) return s;
        return s.replace("\r\n", "\n").replace("\r", "\n");
    }

    static String readText(String p) throws IOException {
        return normalizeNewlines(new String(Files.readAllBytes(Path.of(p)), StandardCharsets.UTF_8));
    }

    static String readStrict(String p) throws IOException {
        return normalizeNewlines(Files.readString(Path.of(p), StandardCharsets.UTF_8));
    }

    static boolean isTextExt(String p) {
        for (String e : TEXT_EXT) if (p.endsWith(e)) return true;
        return false;
    }

    static Map<String, Entry> loadBib(String bibDir) throws IOException {
        Map<String, Entry> entries = new LinkedHashMap<>();
        if (!Files.isDirectory(Path.of(bibDir))) return entries;
        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(Path.of(bibDir))) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".bib"))
                    .sorted()
                    .forEach(files::add);
        }
        Pattern art = Pattern.compile("@article\\{(\\w+),(.*?)\\n\\}", Pattern.DOTALL | U);
        Pattern doiP = Pattern.compile("\\bdoi\\s*=\\s*\\{?([^,\\n}]+)", U);
        Pattern pmidP = Pattern.compile("\\bpmid\\s*=\\s*\\{?(\\d+)", U);
        Pattern streamP = Pattern.compile("research_stream\\s*=\\s*\\{([^}]*)\\}", U);
        Pattern certP = Pattern.compile("certainty\\s*=\\s*\\{([\\d.]+|n/a)\\}", U);
        for (Path f : files) {
            String txt = readStrict(f.toString());
            Matcher m = art.matcher(txt);
            while (m.find()) {
                String body = m.group(2);
                Matcher doi = doiP.matcher(body);
                Matcher pmid = pmidP.matcher(body);
                Matcher stream = streamP.matcher(body);
                Matcher cert = certP.matcher(body);
                String doiV = doi.find() ? doi.group(1).strip().toLowerCase(Locale.ROOT) : null;
                String pmidV = pmid.find() ? pmid.group(1).strip() : null;
                String streamV = stream.find() ? stream.group(1) : "";
                String certV = cert.find() ? cert.group(1) : null;
                entries.put(m.group(1), new Entry(doiV, pmidV, streamV, certV));
            }
        }
        return entries;
    }

    static String runGit(String... cmd) throws IOException, InterruptedException {
        Process p = new ProcessBuilder(cmd).start();
        byte[] stdout = p.getInputStream().readAllBytes();
        p.waitFor();
        return normalizeNewlines(new String(stdout, StandardCharsets.UTF_8));
    }

    static List<String> changedFiles(String base) throws IOException, InterruptedException {
        String out = runGit("git", "diff", "--name-only", base);
        List<String> res = new ArrayList<>();
        for (String p : out.split("\n", -1)) {
            if (!p.strip().isEmpty() && isTextExt(p)) res.add(p);
        }
        return res;
    }

    record Line(int ln, String text) {}

    static List<Line> addedLines(String base, String path) throws IOException, InterruptedException {
        String out = runGit("git", "diff", "--unified=0", base, "--", path);
        List<Line> res = new ArrayList<>();
        int ln = 0;
        for (String l : out.split("\n", -1)) {
            if (l.startsWith("@@")) {
                Matcher m = Pattern.compile("\\+\\d+(?:,(\\d+))?", U).matcher(l);
                if (m.find()) {
                    String g = m.group(0);
                    ln = Integer.parseInt(g.substring(1).split(",")[0]);
                } else {
                    ln = 0;
                }
                continue;
            }
            if (l.startsWith("+") && !l.startsWith("+++")) {
                res.add(new Line(ln, l.substring(1)));
                ln += 1;
            } else if (!l.startsWith("-")) {
                ln += 1;
            }
        }
        return res;
    }

    static String scopeOf(String path, String scope) {
        if (!scope.equals("auto")) return scope;
        return (path.startsWith("src/main/typst/") && path.endsWith(".typ")) ? "doc" : "meta";
    }

    static boolean isOpt(String s) {
        return s.startsWith("-") && s.length() > 1 && !s.matches("-\\d.*");
    }

    static void usage(String msg) {
        System.err.println("citation_key_audit: " + msg);
        System.exit(2);
    }

    public static void main(String[] args) throws Exception {
        String stream = null;
        List<String> scan = new ArrayList<>();
        String bibDir = "src/main/typst/mecfs/bib";
        String base = "HEAD";
        boolean addedOnly = false;
        String scope = "doc";
        List<String> allowToken = new ArrayList<>();
        List<String> mergedArg = new ArrayList<>();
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
                case "--scan":
                    if (inlineVal != null) scan.add(inlineVal);
                    else while (i + 1 < args.length && !isOpt(args[i + 1])) scan.add(args[++i]);
                    break;
                case "--bib-dir":
                    if (inlineVal != null) bibDir = inlineVal;
                    else { if (++i >= args.length) usage("argument --bib-dir: expected one argument"); bibDir = args[i]; }
                    break;
                case "--base":
                    if (inlineVal != null) base = inlineVal;
                    else { if (++i >= args.length) usage("argument --base: expected one argument"); base = args[i]; }
                    break;
                case "--added-only":
                    addedOnly = true;
                    break;
                case "--scope":
                    if (inlineVal != null) scope = inlineVal;
                    else { if (++i >= args.length) usage("argument --scope: expected one argument"); scope = args[i]; }
                    if (!scope.equals("doc") && !scope.equals("meta") && !scope.equals("auto"))
                        usage("argument --scope: invalid choice: '" + scope + "' (choose from 'doc', 'meta', 'auto')");
                    break;
                case "--allow-token":
                    if (inlineVal != null) allowToken.add(inlineVal);
                    else while (i + 1 < args.length && !isOpt(args[i + 1])) allowToken.add(args[++i]);
                    break;
                case "--merged":
                    if (inlineVal != null) mergedArg.add(inlineVal);
                    else while (i + 1 < args.length && !isOpt(args[i + 1])) mergedArg.add(args[++i]);
                    break;
                case "--strict":
                    strict = true;
                    break;
                default:
                    usage("unrecognized arguments: " + raw);
            }
        }
        if (stream == null) usage("the following arguments are required: --stream");

        Map<String, Entry> entries = loadBib(bibDir);
        List<String> keys = new ArrayList<>(entries.keySet());
        Collections.sort(keys);
        Set<String> streamKeys = new HashSet<>();
        for (String k : keys) {
            if (entries.get(k).stream().contains(stream)) streamKeys.add(k);
        }
        Map<String, String> allowTok = new LinkedHashMap<>();
        for (String spec : allowToken) {
            int eq = spec.indexOf('=');
            String tok, why;
            if (eq >= 0) { tok = spec.substring(0, eq); why = spec.substring(eq + 1); }
            else { tok = spec; why = ""; }
            allowTok.put(tok.strip(), why.strip().isEmpty() ? "(no reason given)" : why.strip());
        }
        Map<String, String> merged = new LinkedHashMap<>();
        for (String spec : mergedArg) {
            int eq = spec.indexOf('=');
            String tok, into;
            if (eq >= 0) { tok = spec.substring(0, eq); into = spec.substring(eq + 1); }
            else { tok = spec; into = ""; }
            merged.put(tok.strip(), into.strip().isEmpty() ? "(no target given)" : into.strip());
        }

        List<String> targets = !scan.isEmpty() ? scan : changedFiles(base);
        if (targets.isEmpty()) {
            System.out.println("citation_key_audit: no files to scan (--scan <files> or --base <pre-cycle-ref> is required)");
            System.out.println("citation_key_audit: 1 hard finding(s)");
            System.exit(strict ? 1 : 0);
        }
        List<String[]> findings = new ArrayList<>();
        Map<String, Integer> shorthand = new LinkedHashMap<>();

        for (String p : targets) {
            if (!Files.isRegularFile(Path.of(p))) {
                findings.add(new String[]{"MISSING_FILE", p + " does not exist; the invocation scanned nothing"});
                continue;
            }
            if (!isTextExt(p)) continue;
            String sc = scopeOf(p, scope);
            List<Line> lines;
            if (addedOnly) {
                lines = addedLines(base, p);
            } else {
                lines = new ArrayList<>();
                String[] rawLines = readText(p).split("\n", -1);
                for (int j = 0; j < rawLines.length; j++) lines.add(new Line(j + 1, rawLines[j]));
            }
            for (Line lineObj : lines) {
                int ln = lineObj.ln();
                String line = lineObj.text();
                LinkedHashSet<String> toks = new LinkedHashSet<>();
                Matcher tm = TOKEN.matcher(line);
                while (tm.find()) toks.add(tm.group());
                for (String tok : toks) {
                    if (entries.containsKey(tok)) continue;
                    if (allowTok.containsKey(tok) && !sc.equals("doc")) {
                        findings.add(new String[]{"ALLOWED",
                                p + ":" + ln + " `" + tok + "` is not a bib key: " + allowTok.get(tok)});
                        continue;
                    }
                    List<String> cands = new ArrayList<>();
                    for (String k : keys) if (k.startsWith(tok)) cands.add(k);
                    if (cands.size() > 1) {
                        String kind = sc.equals("doc") ? "AMBIGUOUS" : "INFO";
                        List<String> first4 = cands.subList(0, Math.min(4, cands.size()));
                        findings.add(new String[]{kind,
                                p + ":" + ln + " `" + tok + "` -> " + String.join(", ", first4)});
                    } else if (cands.size() == 1) {
                        shorthand.put(tok, shorthand.getOrDefault(tok, 0) + 1);
                        String kind = sc.equals("doc") ? "SHORTHAND" : "INFO";
                        findings.add(new String[]{kind,
                                p + ":" + ln + " `" + tok + "` abbreviates `" + cands.get(0) + "`"});
                    } else if (merged.containsKey(tok)) {
                        String kind = sc.equals("doc") ? "MERGED_IN_DOC" : "MERGED";
                        findings.add(new String[]{kind,
                                p + ":" + ln + " `" + tok + "` was merged into `" + merged.get(tok)
                                        + "` — allowed in the merge record only, never in document text"});
                    } else {
                        findings.add(new String[]{"UNRESOLVED",
                                p + ":" + ln + " `" + tok + "` resolves to no bib key"});
                    }
                }
            }
        }

        for (String field : new String[]{"doi", "pmid"}) {
            Map<String, List<String>> byValue = new HashMap<>();
            for (String k : keys) {
                Entry v = entries.get(k);
                String val = field.equals("doi") ? v.doi() : v.pmid();
                if (val != null && !val.isEmpty()) {
                    byValue.computeIfAbsent(val, x -> new ArrayList<>()).add(k);
                }
            }
            List<String> vals = new ArrayList<>(byValue.keySet());
            Collections.sort(vals);
            for (String val : vals) {
                List<String> ks = byValue.get(val);
                if (ks.size() > 1) {
                    boolean intersects = false;
                    for (String k : ks) if (streamKeys.contains(k)) { intersects = true; break; }
                    if (intersects) {
                        List<String> sortedKs = new ArrayList<>(ks);
                        Collections.sort(sortedKs);
                        findings.add(new String[]{field.toUpperCase(Locale.ROOT) + "_COLLISION",
                                field + "=" + val + " shared by " + String.join(", ", sortedKs)});
                    }
                }
            }
        }

        Set<String> referenced = new HashSet<>();
        for (String p : targets) {
            if (!Files.isRegularFile(Path.of(p)) || !isTextExt(p)) continue;
            String txt;
            if (addedOnly) {
                List<Line> ls = addedLines(base, p);
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < ls.size(); j++) {
                    if (j > 0) sb.append('\n');
                    sb.append(ls.get(j).text());
                }
                txt = sb.toString();
            } else {
                txt = readText(p);
            }
            for (String k : keys) {
                if (txt.contains(k)) referenced.add(k);
            }
        }
        List<String> unused = new ArrayList<>();
        for (String k : streamKeys) if (!referenced.contains(k)) unused.add(k);
        Collections.sort(unused);

        Set<String> softOk = Set.of("UNUSED", "INFO", "MERGED", "ALLOWED");
        List<String[]> hard = new ArrayList<>();
        for (String[] f : findings) if (!softOk.contains(f[0])) hard.add(f);

        StringBuilder l1 = new StringBuilder("citation_key_audit: scanned " + targets.size() + " file(s)");
        if (addedOnly) l1.append(" (added lines only)");
        l1.append("; ").append(streamKeys.size()).append(" keys in stream `").append(stream)
                .append("`; scope=").append(scope)
                .append("; tokens allowed with a reason: ").append(allowTok.size());
        System.out.println(l1);

        int shTotal = 0;
        for (int v : shorthand.values()) shTotal += v;
        StringBuilder l2 = new StringBuilder("shorthand tokens counted: " + shTotal
                + " occurrences over " + shorthand.size() + " token form(s): ");
        if (shorthand.isEmpty()) {
            l2.append("none");
        } else {
            List<String> sk = new ArrayList<>(shorthand.keySet());
            Collections.sort(sk);
            for (int j = 0; j < sk.size(); j++) {
                if (j > 0) l2.append(", ");
                l2.append("`").append(sk.get(j)).append("` x").append(shorthand.get(sk.get(j)));
            }
        }
        System.out.println(l2);

        findings.sort((a, b) -> {
            int c = a[0].compareTo(b[0]);
            return c != 0 ? c : a[1].compareTo(b[1]);
        });
        for (String[] f : findings) {
            if (f[0].equals("UNUSED")) continue;
            System.out.println("  [" + f[0] + "] " + f[1]);
        }
        if (!unused.isEmpty()) {
            System.out.println("  [INFO] stream keys not referenced in the scanned set: " + unused.size());
        }
        System.out.println("citation_key_audit: " + hard.size() + " hard finding(s)");
        System.exit((strict && !hard.isEmpty()) ? 1 : 0);
    }
}
