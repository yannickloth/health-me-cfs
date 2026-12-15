// banned_strings.java — enforce a cycle's word bans with a grep, not a promise.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/banned_strings.py (port; same checks, same output lines, same exit codes).
//   Why: the adhd-menopause-dopamine-midlife cycle wrote twelve word bans into its Active Caps with no
//     artifact behind them, so the bans were a preference, not a gate.
//   Verify (every invocation needs an explicit scope; a default scan is refused):
//     java --source 25 ops/scripts/banned_strings.java --plan ops/plans/<slug>-integration-plan.md \
//         --scan tmp/synthesis-<slug>-<date>.md --strict                        # the Phase 3 text
//     java --source 25 ops/scripts/banned_strings.java --plan ops/plans/<slug>-integration-plan.md \
//         --section '<sec:label>' src/main/typst/mecfs/appendices/appendix-h-annotated-bibliography.typ --strict
//     java --source 25 ops/scripts/banned_strings.java --plan ops/plans/<slug>-integration-plan.md \
//         --base <pre-cycle-commit> --diff --strict                              # the cycle's added lines
//   Expected: the parsed ban list, then every hit as file:line with the matched string; exit 0 with no
//     hits; exit 1 in --strict mode with any hit, with a missing --scan/--section file, with a --section
//     label that matches no heading, and with no scope at all (an empty scan is never a pass).
//   Negative control: a .typ line naming a banned phrase inside backticks must report a hit; a record
//     line doing the same must not.
//   Semantics:
//     Ban list source, in priority order: --ban (repeatable), then the plan's fenced block after the
//     line beginning "**Word bans this cycle:**" (one exact phrase per line), then nothing.
//     Contextual bans are surfaced, not adjudicated. A record line that only *names* a banned phrase —
//     inside backticks, straight quotes, or curly quotes — is skipped; fenced blocks are skipped for
//     records. Document text (.typ) gets neither skip: there the phrase is a hit, quoted or not.
//     Warn mode prints hits and exits 0; --strict exits 1 on any hit. Read-only.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class banned_strings {
    // A span that *names* a phrase rather than using it: backticks, straight quotes, or curly quotes.
    static final Pattern NAMED = Pattern.compile("`[^`]*`|\"[^\"]*\"|\u201c[^\u201d]*\u201d");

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

    static List<String> bansFromPlan(String path) throws IOException {
        List<String> out = new ArrayList<>();
        if (path == null || path.isEmpty() || !Files.isRegularFile(Path.of(path))) return out;
        List<String> lines = Arrays.asList(readStrict(path).split("\n", -1));
        int start = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains("Word bans this cycle")) { start = i; break; }
        }
        if (start < 0) return out;
        boolean inside = false;
        int end = Math.min(lines.size(), start + 80);
        for (int i = start + 1; i < end; i++) {
            String line = lines.get(i);
            if (line.strip().startsWith("```")) {
                if (inside) break;
                inside = true;
                continue;
            }
            if (inside && !line.strip().isEmpty()) out.add(line.strip());
        }
        return out;
    }

    static boolean[] spans(String s) {
        boolean[] out = new boolean[s.length()];
        Matcher m = NAMED.matcher(s);
        while (m.find()) {
            for (int i = m.start(); i < m.end(); i++) out[i] = true;
        }
        return out;
    }

    static List<Integer> occurrences(String s, String needle) {
        List<Integer> out = new ArrayList<>();
        if (needle.isEmpty()) return out;
        int i = 0;
        while (true) {
            int j = s.indexOf(needle, i);
            if (j < 0) return out;
            for (int k = j; k < j + needle.length(); k++) out.add(k);
            i = j + 1;
        }
    }

    static boolean excused(String path, String text, String ban) {
        if (path.endsWith(".typ")) return false;
        String low = text.toLowerCase(Locale.ROOT);
        List<Integer> hits = occurrences(low, ban.toLowerCase(Locale.ROOT));
        if (hits.isEmpty()) return true;
        boolean[] named = spans(low);
        for (int h : hits) {
            if (h < named.length && named[h]) continue; // named: quoted or backticked
            return false;
        }
        return true;
    }

    static List<String[]> scanLines(String path, List<String> lines, List<String> bans, int offset) {
        List<String[]> hits = new ArrayList<>();
        boolean fence = false;
        List<Integer> keptIdx = new ArrayList<>();
        List<String> keptText = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.strip().startsWith("```")) {
                fence = !fence; // a fence is the ban list, a cap table, a command — not prose
                continue;
            }
            if (fence) continue;
            for (String b : bans) {
                if (line.toLowerCase(Locale.ROOT).contains(b.toLowerCase(Locale.ROOT))
                        && !excused(path, line, b)) {
                    hits.add(new String[]{b, path + ":" + (i + offset + 1)});
                }
            }
            keptIdx.add(i);
            keptText.add(line);
        }

        // Pass 2: wrapped phrases. A ban found whole on one line is already reported above, so a wrap
        // finding is only raised when no single line contains the ban.
        for (String sep : new String[]{" ", ""}) {
            StringBuilder jb = new StringBuilder();
            for (int k = 0; k < keptText.size(); k++) {
                if (k > 0) jb.append(sep);
                jb.append(keptText.get(k));
            }
            String low = jb.toString().toLowerCase(Locale.ROOT);
            for (String b : bans) {
                String bl = b.toLowerCase(Locale.ROOT);
                if (bl.isEmpty()) continue;
                List<Integer> starts = occurrences(low, bl);
                if (starts.isEmpty()) continue;
                boolean anyLine = false;
                for (String l : keptText) {
                    if (l.toLowerCase(Locale.ROOT).contains(bl)) { anyLine = true; break; }
                }
                if (anyLine) continue; // reported by the per-line pass
                int pos = starts.get(0);
                int consumed = 0;
                Integer lineNo = null;
                for (int p = 0; p < keptText.size(); p++) {
                    String l = keptText.get(p);
                    if (consumed + l.length() + sep.length() >= pos + 1) {
                        lineNo = keptIdx.get(p);
                        break;
                    }
                    consumed += l.length() + sep.length();
                }
                if (lineNo == null) {
                    if (keptIdx.isEmpty()) continue;
                    lineNo = keptIdx.get(keptIdx.size() - 1);
                }
                int spanEnd = Math.min(keptText.size() - 1, lineNo + 3);
                StringBuilder sb = new StringBuilder();
                for (int p = lineNo; p <= spanEnd && p < keptText.size(); p++) {
                    if (p > lineNo) sb.append(sep);
                    sb.append(keptText.get(p));
                }
                String span = sb.toString();
                if (excused(path, span, b)) continue;
                hits.add(new String[]{b, path + ":" + (lineNo + offset + 1) + " (phrase spans a line break)"});
            }
        }
        return hits;
    }

    static List<String[]> addedLines(String base) throws IOException, InterruptedException {
        Process p = new ProcessBuilder("git", "diff", "--unified=0", base).start();
        byte[] stdout = p.getInputStream().readAllBytes();
        p.waitFor();
        String out = new String(stdout, StandardCharsets.UTF_8);
        List<String[]> rows = new ArrayList<>();
        String path = null;
        int ln = 0;
        for (String line : out.split("\n", -1)) {
            if (line.startsWith("+++ b/")) {
                path = line.substring(6);
            } else if (line.startsWith("@@")) {
                Matcher m = Pattern.compile("\\+(\\d+)").matcher(line);
                ln = m.find() ? Integer.parseInt(m.group(1)) : 0;
            } else if (line.startsWith("+") && !line.startsWith("+++")) {
                if (path != null) rows.add(new String[]{path + ":" + ln, line.substring(1)});
                ln += 1;
            } else if (!line.startsWith("-")) {
                ln += 1;
            }
        }
        return rows;
    }

    static int cmpPair(String[] a, String[] b) {
        int c = a[0].compareTo(b[0]);
        if (c != 0) return c;
        return a[1].compareTo(b[1]);
    }

    static void usage(String msg) {
        System.err.println("banned_strings: " + msg);
        System.exit(2);
    }

    static String takeValue(String[] args, int[] idx, String flag) {
        if (idx[0] + 1 >= args.length) usage("argument " + flag + ": expected one argument");
        // Support --flag=value.
        String cur = args[idx[0]];
        int eq = cur.indexOf('=');
        if (eq >= 0) return cur.substring(eq + 1);
        return args[++idx[0]];
    }

    static boolean isOpt(String s) {
        return s.startsWith("-") && s.length() > 1 && !s.matches("-\\d.*");
    }

    public static void main(String[] args) throws Exception {
        String plan = null;
        List<String> bansArg = new ArrayList<>();
        List<String> scan = new ArrayList<>();
        List<String[]> sections = new ArrayList<>();
        String base = "HEAD";
        String scope = "doc";
        boolean diff = false;
        boolean strict = false;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.startsWith("--") && arg.contains("=")) arg = arg.substring(0, arg.indexOf('='));
            switch (arg) {
                case "--plan": {
                    int[] idx = {i};
                    plan = takeValue(args, idx, "--plan");
                    i = idx[0];
                    break;
                }
                case "--ban": {
                    String cur = args[i];
                    int eq = cur.indexOf('=');
                    if (eq >= 0) bansArg.add(cur.substring(eq + 1));
                    else {
                        if (i + 1 >= args.length) usage("argument --ban: expected one argument");
                        bansArg.add(args[++i]);
                    }
                    break;
                }
                case "--scan": {
                    // nargs='*': consume following values until the next option.
                    if (args[i].contains("=")) {
                        scan.add(args[i].substring(args[i].indexOf('=') + 1));
                    } else {
                        while (i + 1 < args.length && !isOpt(args[i + 1])) scan.add(args[++i]);
                    }
                    break;
                }
                case "--section": {
                    if (args[i].contains("=")) {
                        usage("argument --section: expected 2 arguments");
                    }
                    if (i + 2 >= args.length) usage("argument --section: expected 2 arguments");
                    String label = args[++i];
                    String file = args[++i];
                    sections.add(new String[]{label, file});
                    break;
                }
                case "--base": {
                    int[] idx = {i};
                    base = takeValue(args, idx, "--base");
                    i = idx[0];
                    break;
                }
                case "--scope": {
                    int[] idx = {i};
                    scope = takeValue(args, idx, "--scope");
                    i = idx[0];
                    if (!scope.equals("doc") && !scope.equals("all"))
                        usage("argument --scope: invalid choice: '" + scope + "' (choose from 'doc', 'all')");
                    break;
                }
                case "--diff":
                    diff = true;
                    break;
                case "--strict":
                    strict = true;
                    break;
                default:
                    usage("unrecognized arguments: " + args[i]);
            }
        }

        List<String> bans = new ArrayList<>(bansArg);
        bans.addAll(bansFromPlan(plan));
        if (bans.isEmpty()) {
            System.out.println("banned_strings: no ban list (--ban ... or a plan with a \"Word bans this cycle:\" line)");
            return; // exit 0
        }

        if (diff) {
            List<String[]> targets = addedLines(base);
            if (scope.equals("doc")) {
                List<String[]> filtered = new ArrayList<>();
                for (String[] t : targets) {
                    String w = t[0];
                    int c = w.indexOf(':');
                    String p = c >= 0 ? w.substring(0, c) : w;
                    if (p.endsWith(".typ") || w.contains("synthesis-")) filtered.add(t);
                }
                targets = filtered;
            }
            StringBuilder bl = new StringBuilder("bans (" + bans.size() + "): ");
            for (int i = 0; i < bans.size(); i++) {
                if (i > 0) bl.append(", ");
                bl.append("\"").append(bans.get(i)).append("\"");
            }
            System.out.println(bl);
            List<String[]> hits = new ArrayList<>();
            for (String[] t : targets) {
                String where = t[0], text = t[1];
                int c = where.indexOf(':');
                String p = c >= 0 ? where.substring(0, c) : where;
                for (String b : bans) {
                    if (text.toLowerCase(Locale.ROOT).contains(b.toLowerCase(Locale.ROOT))
                            && !excused(p, text, b)) {
                        hits.add(new String[]{b, where});
                    }
                }
            }
            hits.sort(banned_strings::cmpPair);
            for (String[] h : hits) {
                System.out.println("  [BAN_HIT] \"" + h[0] + "\" at " + h[1]);
            }
            System.out.println("banned_strings: " + hits.size() + " hit(s) in " + targets.size() + " added line(s)");
            System.exit((strict && !hits.isEmpty()) ? 1 : 0);
        }

        // Explicit scope only. A pass names what it covers with --scan, --section, or --diff.
        if (scan.isEmpty() && sections.isEmpty() && !diff) {
            System.out.println("banned_strings: no scope — pass --diff, --scan FILE…, or --section LABEL FILE. "
                    + "A default scan of `git diff --name-only HEAD` is not a gate: it is empty on a clean tree, "
                    + "and over whole shared files it reports other cycles' text.");
            System.exit(1);
        }

        List<String> targets = scan;
        StringBuilder bl = new StringBuilder("bans (" + bans.size() + "): ");
        for (int i = 0; i < bans.size(); i++) {
            if (i > 0) bl.append(", ");
            bl.append("\"").append(bans.get(i)).append("\"");
        }
        System.out.println(bl);
        List<String[]> hits = new ArrayList<>();
        int scanned = 0;
        List<String> dropped = new ArrayList<>();
        for (String p : targets) {
            if (!Files.isRegularFile(Path.of(p))) {
                // A named file that does not exist must not pass as "0 hits in 1 file(s)".
                hits.add(new String[]{"MISSING_FILE", p});
                continue;
            }
            if (scope.equals("doc") && !(p.endsWith(".typ") || p.contains("synthesis-"))) {
                dropped.add(p);
                continue;
            }
            scanned += 1;
            hits.addAll(scanLines(p, Arrays.asList(readReplace(p).split("\n", -1)), bans, 0));
        }
        for (String[] sec : sections) {
            String label = sec[0], path = sec[1];
            if (!Files.isRegularFile(Path.of(path))) {
                hits.add(new String[]{"MISSING_FILE", path});
                continue;
            }
            List<String> lines = Arrays.asList(readReplace(path).split("\n", -1));
            int start = -1;
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).contains(label)) { start = i; break; }
            }
            if (start < 0) {
                hits.add(new String[]{"LABEL_NOT_FOUND", path + ": no heading carries " + label});
                continue;
            }
            int end = lines.size();
            for (int i = start + 1; i < lines.size(); i++) {
                if (lines.get(i).startsWith("== ")) { end = i; break; }
            }
            scanned += 1;
            hits.addAll(scanLines(path, new ArrayList<>(lines.subList(start, end)), bans, start + 1));
        }
        for (String p : dropped) {
            hits.add(new String[]{"SCOPE_DROPPED", p + " — not scanned by --scope " + scope});
        }
        hits.sort(banned_strings::cmpPair);
        Set<String> banSet = new HashSet<>(bans);
        for (String[] h : hits) {
            String kind = h[0], where = h[1];
            String tag = banSet.contains(kind) ? "BAN_HIT" : kind;
            System.out.println("  [" + tag + "] " + (tag.equals("BAN_HIT") ? ("\"" + kind + "\" at " + where) : where));
        }
        if (scanned == 0 && hits.isEmpty()) {
            hits.add(new String[]{"EMPTY_SCAN", "nothing was scanned"});
        }
        System.out.println("banned_strings: " + hits.size() + " hit(s) in " + scanned + " scanned scope(s); "
                + dropped.size() + " path(s) dropped by scope");
        System.exit((strict && !hits.isEmpty()) ? 1 : 0);
    }
}
