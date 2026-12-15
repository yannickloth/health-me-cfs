// line_citation_audit.java — a line citation must point at a line that prints what is cited.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/line_citation_audit.py (port; same CLI, same regexes, same printed lines and
//   exit codes; removed under the rule "no Python unless a blocker makes Java impossible").
//   Why: a line citation is how this cycle points a reader at its own evidence rules. An
//   unverifiable pointer makes the rule look verified while being unreadable.
//   Design: a pointer is verifiable when the citing clause names its target, and the name can
//   be matched against the cited line. Three anchor forms are recognised:
//     - a rule id in brackets — `[S-R3-10]`, `[C-R2-15]` (ids are stable under inserts);
//     - a row/field label in backticks — `` `figure ledger (build)` ``;
//     - a quoted phrase — a backticked or double-quoted span of >= 8 characters.
//   Verify:
//     java --source 25 ops/scripts/line_citation_audit.java \
//         --plan ops/plans/<slug>-integration-plan.md \
//         --skill .agents/skills/integrate-topic/SKILL.md \
//         --doc tmp/synthesis-<slug>-<date>.md --doc ops/plans/<slug>-integration-plan.md --strict
//     Expected: per-target citation counts, then one line per pointer with its anchor status, then
//       a verdict count. Exit 0 clean, 1 findings, 2 usage/input error.
//   Strict verdicts (three, each deterministic with zero false positives measured on this cycle's text):
//       LINE_OOB        the cited line is outside the target file's line range.
//       LINE_BLANK      the cited line is blank — it prints nothing.
//       LINE_STRUCTURAL the cited line is only table structure (`|`, `-`, `:`, whitespace) — a pointer
//                       landing on a `|---|---|` separator points at nothing.
//   Review signals (printed with counts, never verdicts):
//       ID_POINTER_REVIEW, LABEL_POINTER, ANCHOR_OFF, ANCHOR_AMBIGUOUS, TOKEN_REVIEW, NO_ANCHOR.
//   Warn/strict: WARN prints findings, exit 0; --strict exits 1 on any finding. Read-only.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class line_citation_audit {
    static final int UFLAGS = Pattern.UNICODE_CHARACTER_CLASS;
    static final Pattern CITE = Pattern.compile(
            "\\b(plan|skill|SKILL\\.md|summary|literature-summary|log|search-log|appendix-h|appendix):(\\d+)", UFLAGS);
    static final Pattern ID_ = Pattern.compile("\\[([A-Za-z]{1,6}(?:-[A-Za-z0-9]{1,10}){1,4})\\]", UFLAGS);
    static final Pattern LABEL = Pattern.compile("`([^`]{4,60})`", UFLAGS);
    static final Pattern LABEL_SHORT = LABEL;
    static final Pattern PHRASE = Pattern.compile("`([^`]{8,})`|\"([^\"]{8,})\"|\u201c([^\u201d]{8,})\u201d", UFLAGS);
    static final Set<String> STOP = Set.of(
            "the", "this", "that", "with", "from", "which", "into", "about", "every", "each",
            "must", "may", "shall", "not", "and", "for", "are", "was", "has", "have", "its",
            "row", "rows", "rule", "plan", "skill", "cited", "cites", "line", "lines", "said");
    static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]+", UFLAGS);
    static final Pattern STRUCT = Pattern.compile("[|\\-:\\s]", UFLAGS);
    static final Pattern ROW_NOUN = Pattern.compile("\\b(row|cap line|cap-line|table|bullet|entry|mapping)\\b",
            Pattern.CASE_INSENSITIVE | UFLAGS);

    static String norm(String s) {
        return NON_ALNUM.matcher(s.toLowerCase(Locale.ROOT)).replaceAll(" ").strip();
    }

    static List<String> tokens(String s) {
        List<String> out = new ArrayList<>();
        for (String w : norm(s).split(" ")) {
            if (!w.isEmpty() && w.codePointCount(0, w.length()) >= 4 && !STOP.contains(w)) out.add(w);
        }
        return out;
    }

    static String clause(String line, int at) {
        String left = line.substring(Math.max(0, at - 320), Math.min(at, line.length()));
        int b = at + 8; // len('plan:000')
        String right = b >= line.length() ? "" : line.substring(b, Math.min(at + 120, line.length()));
        return left + " " + right;
    }

    static String pyRepr(String s) {
        boolean hasSingle = s.indexOf('\'') >= 0;
        boolean hasDouble = s.indexOf('"') >= 0;
        char q = (hasSingle && !hasDouble) ? '"' : '\'';
        StringBuilder sb = new StringBuilder();
        sb.append(q);
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == '\\') sb.append("\\\\");
            else if (cp == q) sb.append('\\').append((char) q);
            else if (cp == '\n') sb.append("\\n");
            else if (cp == '\r') sb.append("\\r");
            else if (cp == '\t') sb.append("\\t");
            else if (cp < 0x20 || cp == 0x7f) sb.append(String.format("\\x%02x", cp));
            else if (cp < 0x7f) sb.append((char) cp);
            else if (cp < 0x10000 && !Character.isISOControl(cp) && cp != 0x2028 && cp != 0x2029)
                sb.appendCodePoint(cp);
            else if (cp < 0x10000) sb.append(String.format("\\u%04x", cp));
            else sb.appendCodePoint(cp);
        }
        sb.append(q);
        return sb.toString();
    }

    static String sliceCp(String s, int n) {
        if (n <= 0) return "";
        int cps = s.codePointCount(0, s.length());
        if (cps <= n) return s;
        return s.substring(0, s.offsetByCodePoints(0, n));
    }

    static boolean isFile(Path p) {
        return Files.isRegularFile(p);
    }

    static String readText(Path p) throws IOException {
        byte[] b = Files.readAllBytes(p);
        return new String(b, StandardCharsets.UTF_8);
    }

    static List<String> splitLines(String s) {
        // Python str.split('\n') keeps trailing empty fields (equivalent to Java split(..., -1)).
        return Arrays.asList(s.split("\n", -1));
    }

    static class Args {
        String plan, skill, summary, log, appendix;
        List<String> doc = new ArrayList<>();
        boolean strict, report;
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
                case "--plan", "--skill", "--summary", "--log", "--appendix", "--doc" -> {
                    if (value == null) {
                        if (i + 1 >= args.size()) usage(name);
                        value = args.get(++i);
                    }
                    switch (name) {
                        case "--plan" -> a.plan = value;
                        case "--skill" -> a.skill = value;
                        case "--summary" -> a.summary = value;
                        case "--log" -> a.log = value;
                        case "--appendix" -> a.appendix = value;
                        case "--doc" -> a.doc.add(value);
                    }
                }
                case "--strict" -> a.strict = true;
                case "--report" -> a.report = true;
                default -> usage(s);
            }
        }
        if (a.plan == null || a.skill == null || a.doc.isEmpty()) usage("missing required argument");
        return a;
    }

    static void usage(String msg) {
        System.err.println("usage: line_citation_audit --plan PLAN --skill SKILL --doc DOC [--doc DOC ...] "
                + "[--summary FILE] [--log FILE] [--appendix FILE] [--strict] [--report]");
        System.err.println("error: " + msg);
        System.exit(2);
    }

    public static void main(String[] argv) throws IOException {
        Args a = parse(argv);

        Map<String, Path> targets = new LinkedHashMap<>();
        targets.put("plan", Path.of(a.plan));
        targets.put("skill", Path.of(a.skill));
        targets.put("SKILL.md", Path.of(a.skill));
        if (a.summary != null) {
            targets.put("summary", Path.of(a.summary));
            targets.put("literature-summary", Path.of(a.summary));
        }
        if (a.log != null) {
            targets.put("log", Path.of(a.log));
            targets.put("search-log", Path.of(a.log));
        }
        if (a.appendix != null) {
            targets.put("appendix-h", Path.of(a.appendix));
            targets.put("appendix", Path.of(a.appendix));
        }
        Map<String, List<String>> cache = new LinkedHashMap<>();
        for (Map.Entry<String, Path> e : targets.entrySet()) {
            String key = e.getKey();
            Path path = e.getValue();
            if (!isFile(path)) {
                System.err.println("input error: target " + key + " -> " + path);
                System.exit(2);
            }
            cache.put(key, splitLines(readText(path)));
        }

        int findings = 0;
        int review = 0;
        Map<String, Integer> perTarget = new LinkedHashMap<>();
        for (String doc : a.doc) {
            Path p = Path.of(doc);
            if (!isFile(p)) {
                System.err.println("input error: " + doc);
                System.exit(2);
            }
            List<String> docLines = splitLines(readText(p));
            for (int li = 0; li < docLines.size(); li++) {
                int lineno = li + 1;
                String line = docLines.get(li);
                Matcher cm = CITE.matcher(line);
                while (cm.find()) {
                    String key = cm.group(1);
                    int n = Integer.parseInt(cm.group(2));
                    if (!cache.containsKey(key)) continue;
                    List<String> lines = cache.get(key);
                    perTarget.merge(key, 1, Integer::sum);
                    String tag = doc + ":" + lineno;

                    if (n > lines.size()) {
                        System.out.println(tag + ": [LINE_OOB] " + key + ":" + n + " \u2014 target has "
                                + lines.size() + " lines");
                        findings++;
                        continue;
                    }
                    String target = lines.get(n - 1);
                    if (target.strip().isEmpty()) {
                        System.out.println(tag + ": [LINE_BLANK] " + key + ":" + n
                                + " \u2014 the cited line is blank");
                        findings++;
                        continue;
                    }
                    if (STRUCT.matcher(target).replaceAll("").isEmpty()) {
                        System.out.println(tag + ": [LINE_STRUCTURAL] " + key + ":" + n
                                + " \u2014 the cited line is table structure (" + pyRepr(target.strip())
                                + "): it prints no rule. A pointer landing on a `|---|---|` separator is a "
                                + "pointer to nothing (measured: 3 sites cited plan:134 for the fabricated-key "
                                + "class; that class is stated at plan:184)");
                        findings++;
                        continue;
                    }

                    String head = clause(line, cm.start());

                    // own_ids is unused in the Python original; kept for shape parity.
                    Matcher idLine = ID_.matcher(line);
                    Set<String> ownIds = new LinkedHashSet<>();
                    while (idLine.find()) {
                        String id = idLine.group(1);
                        if (id.codePointCount(0, id.length()) >= 4) ownIds.add(id);
                    }
                    List<String> namedIds = new ArrayList<>();
                    if (key.equals("plan")) {
                        Matcher idHead = ID_.matcher(head);
                        while (idHead.find()) {
                            String id = idHead.group(1);
                            if (id.codePointCount(0, id.length()) >= 4) namedIds.add(id);
                        }
                    }
                    int wStart = Math.max(0, cm.start() - 90);
                    int wEnd = cm.start();
                    Matcher rn = ROW_NOUN.matcher(line.substring(wStart, wEnd));
                    boolean rowNoun = rn.find();
                    String labWin = line.substring(Math.max(0, cm.start() - 80), cm.start());
                    List<String> labels = new ArrayList<>();
                    Matcher lm = LABEL_SHORT.matcher(labWin);
                    while (lm.find()) {
                        String l = lm.group(1);
                        if (!l.contains("[") && !l.contains("--") && !l.contains(".py")
                                && !l.startsWith("python") && !l.startsWith("java")
                                && !l.startsWith("ops/") && l.strip().contains(" ")) labels.add(l);
                    }
                    List<String> phrases = new ArrayList<>();
                    Matcher pm = PHRASE.matcher(head);
                    while (pm.find()) {
                        for (int g = 1; g <= 3; g++) {
                            String v = pm.group(g);
                            if (v != null && !v.isEmpty()) phrases.add(v);
                        }
                    }
                    Set<String> tnormTokens = new HashSet<>(Arrays.asList(norm(target).split(" ")));

                    Map<String, List<Integer>> located = new LinkedHashMap<>();
                    if (!rowNoun) {
                        for (String id : namedIds) {
                            List<Integer> hits = new ArrayList<>();
                            String needle = id.toLowerCase(Locale.ROOT);
                            for (int j = 0; j < lines.size(); j++) {
                                if (lines.get(j).toLowerCase(Locale.ROOT).contains(needle)) hits.add(j + 1);
                            }
                            located.put(id, hits);
                        }
                    }
                    Map<String, Integer> bad = new TreeMap<>();
                    for (Map.Entry<String, List<Integer>> e : located.entrySet()) {
                        if (e.getValue().size() == 1 && e.getValue().get(0) != n)
                            bad.put(e.getKey(), e.getValue().get(0));
                    }
                    if (!bad.isEmpty()) {
                        List<String> badKeys = new ArrayList<>(bad.keySet());
                        Collections.sort(badKeys);
                        TreeSet<Integer> badLines = new TreeSet<>(bad.values());
                        System.out.println(tag + ": [ID_POINTER_REVIEW] " + key + ":" + n + " names "
                                + String.join(",", badKeys) + ", whose only home in the target is plan:"
                                + badLines + " and the cited line is not that line \u2014 signal, not a verdict "
                                + "(the clause may name the id as provenance for the finding it records, not as "
                                + "the pointer target: measured at this tree, 2 of 3 such sites are provenance "
                                + "labels and 1 is a stale pointer, so the test cannot separate them)");
                        review++;
                    }

                    if (labels.isEmpty() && phrases.isEmpty() && namedIds.isEmpty()) {
                        System.out.println(tag + ": [NO_ANCHOR] " + key + ":" + n + " \u2014 the citing clause "
                                + "names no row/bullet label, rule id or quoted phrase, so the pointer is checked "
                                + "only by range and blank-line tests; cited line: " + pyRepr(sliceCp(target, 80)));
                        review++;
                        continue;
                    }

                    boolean namedOnLine = !namedIds.isEmpty();
                    if (!namedOnLine) {
                        for (String l : labels) {
                            if (target.toLowerCase(Locale.ROOT).contains(l.toLowerCase(Locale.ROOT))) {
                                namedOnLine = true;
                                break;
                            }
                        }
                    }
                    if (!namedOnLine) {
                        outer:
                        for (String ph : phrases) {
                            for (String t : tokens(ph)) {
                                if (tnormTokens.contains(t)) { namedOnLine = true; break outer; }
                            }
                        }
                    }
                    if (namedOnLine) {
                        if (a.report) {
                            List<String> sn = new ArrayList<>(namedIds);
                            Collections.sort(sn);
                            String ids = namedIds.isEmpty() ? "" : String.join(",", sn);
                            String labs = labels.isEmpty() ? "(phrase)"
                                    : String.join(",", labels.subList(0, Math.min(2, labels.size())));
                            System.out.println(tag + ": ok " + key + ":" + n + " anchors " + ids + labs
                                    + " | " + pyRepr(sliceCp(target, 70)));
                        }
                        continue;
                    }

                    List<String> tks = new ArrayList<>();
                    for (String ph : phrases) tks.addAll(tokens(ph));
                    List<Integer> cands = new ArrayList<>();
                    for (int j = 0; j < lines.size(); j++) {
                        Set<String> tlToks = new HashSet<>(Arrays.asList(norm(lines.get(j)).split(" ")));
                        int count = 0;
                        for (String t : tks) if (tlToks.contains(t)) count++;
                        if (count >= 2) cands.add(j + 1);
                    }
                    Map<String, List<Integer>> labelLines = new LinkedHashMap<>();
                    for (String l : labels) {
                        List<Integer> hits = new ArrayList<>();
                        String needle = l.toLowerCase(Locale.ROOT);
                        for (int j = 0; j < lines.size(); j++) {
                            if (lines.get(j).toLowerCase(Locale.ROOT).contains(needle)) hits.add(j + 1);
                        }
                        labelLines.put(l, hits);
                    }
                    TreeSet<Integer> exact = new TreeSet<>();
                    for (List<Integer> v : labelLines.values())
                        if (v.size() == 1) exact.add(v.get(0));
                    List<String> multi = new ArrayList<>();
                    for (Map.Entry<String, List<Integer>> e : labelLines.entrySet())
                        if (e.getValue().size() > 1) multi.add(e.getKey());
                    Collections.sort(multi);
                    String named;
                    if (!labels.isEmpty()) {
                        named = " labels " + String.join(",", labels.subList(0, Math.min(2, labels.size())));
                    } else {
                        named = " phrase " + pyRepr(sliceCp(phrases.get(0), 40));
                    }

                    if (!multi.isEmpty()) {
                        System.out.println(tag + ": [ANCHOR_AMBIGUOUS] " + key + ":" + n + " names "
                                + String.join(",", multi.subList(0, Math.min(3, multi.size())))
                                + ", which occurs on several target lines \u2014 signal, not a verdict");
                        review++;
                    } else if (!exact.isEmpty()) {
                        System.out.println(tag + ": [LABEL_POINTER] " + key + ":" + n + " names" + named
                                + " \u2014 the cited line prints none of it; the name is printed at " + key + ":"
                                + new ArrayList<>(exact).subList(0, Math.min(4, exact.size()))
                                + " \u2014 signal, not a verdict (a quoted span may name a key, a command, or an "
                                + "environment rather than the pointer target)");
                        review++;
                    } else if (!cands.isEmpty()) {
                        System.out.println(tag + ": [TOKEN_REVIEW] " + key + ":" + n + " cites a phrase whose "
                                + "tokens are printed at " + key + ":"
                                + cands.subList(0, Math.min(4, cands.size())) + " and not on the cited line ("
                                + pyRepr(sliceCp(target, 70)) + ") \u2014 signal, not a verdict");
                        review++;
                    } else {
                        System.out.println(tag + ": [ANCHOR_OFF] " + key + ":" + n + " names" + named
                                + ", printed neither on the cited line nor on any target line \u2014 signal, not a "
                                + "verdict; cited line: " + pyRepr(sliceCp(target, 80)));
                        review++;
                    }
                }
            }
        }

        List<String> pkeys = new ArrayList<>(perTarget.keySet());
        Collections.sort(pkeys);
        for (String k : pkeys) {
            System.out.println("citations checked against " + k + ": " + perTarget.get(k));
        }
        System.out.println("line_citation_audit: " + findings + " finding(s) \u2014 LINE_OOB / LINE_BLANK / "
                + "LINE_STRUCTURAL \u2014 in " + a.doc.size() + " document(s); " + review + " signal(s) "
                + "(ID_POINTER_REVIEW, LABEL_POINTER, ANCHOR_OFF, ANCHOR_AMBIGUOUS, TOKEN_REVIEW, NO_ANCHOR)");
        System.out.println("  A pointer is verifiable when the citing clause names its target (rule id, row "
                + "label, quoted phrase) and the cited line prints that name. A bare line number is a position, "
                + "and inserting lines moves every position below it \u2014 that is how rounds 8 and 9 kept "
                + "making stale pointers. The token check stays a signal because a citation may paraphrase "
                + "its target; failing on paraphrase would print findings the cycle cannot verify.");
        System.exit((findings > 0 && a.strict) ? 1 : 0);
    }
}
