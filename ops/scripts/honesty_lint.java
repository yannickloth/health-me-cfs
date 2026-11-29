// honesty_lint.java — deterministic strong-claim linter for .typ sources.
//
// Creation card (ops/AGENTS.md rule 7):
//   Replaces:    ops/scripts/honesty_lint.py (Python; ported to Java 25 2026-11-29 —
//                same triggers, same stamps, same warn/strict semantics; .py removed
//                after output-parity verification).
//   Verify:      java ops/scripts/honesty_lint.java <changed .typ files> — a strong
//                claim WITH a citation/hedge/stamp on the same line must NOT fire;
//                the full-corpus baseline (ops/research/honesty-lint-baseline-20261011.md,
//                318 findings / 3805 files, warn mode) transfers unchanged.
//   Semantics:   WARN (default) prints findings, exit 0 (measure false positives first).
//                --strict prints findings and exits 1 (enable only after FP measurement).
//
// Finds lines that make STRONG claims (absolutes, option-killing negatives)
// without an evidence stamp on the same line (citation, hedge, or explicit
// stamp). It catches a class of pattern, not all falsehood — it is one layer
// only — not the whole safety case.
//
// Inputs: file paths as arguments. No arguments → changed .typ files via git
// (staged+unstaged diff vs HEAD + untracked), matching the pipeline's
// changed-file collection.
//
// Polaris doctrine (keep with the script):
//   - Start in warn mode; move to strict only after measured false-positive rate.
//   - Never silence a trigger wholesale; refine patterns instead.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HonestyLint {

    // ---- Strong-claim triggers (first match in list order wins) --------------
    record Trigger(String tag, Pattern rx) {}

    static final List<Trigger> TRIGGERS = List.of(
        new Trigger("absolute",   Pattern.compile("\\balways\\b")),
        new Trigger("absolute",   Pattern.compile("\\bnever\\b")),
        new Trigger("absolute",   Pattern.compile("\\ball patients\\b")),
        new Trigger("absolute",   Pattern.compile("\\bevery patient\\b")),
        new Trigger("absolute",   Pattern.compile("\\bwithout exception\\b")),
        new Trigger("absolute",   Pattern.compile("\\binvariably\\b")),
        new Trigger("absolute",   Pattern.compile("\\bimpossible\\b")),
        new Trigger("absolute",   Pattern.compile("\\bproven\\b")),
        new Trigger("absolute",   Pattern.compile("\\bdisproven\\b")),
        new Trigger("absolute",   Pattern.compile("\\bdefinitively\\b")),
        new Trigger("absolute",   Pattern.compile("\\bundoubtedly\\b")),
        new Trigger("absolute",   Pattern.compile("\\bcertainly\\b")),
        new Trigger("absolute",   Pattern.compile("\\bguarantee(s|d)?\\b")),
        new Trigger("absolute",   Pattern.compile("\\bconclusively\\b")),
        new Trigger("absolute",   Pattern.compile("\\bthe only (treatment|therapy|explanation|cause|mechanism)\\b")),
        new Trigger("absolute",   Pattern.compile("\\bfully explains\\b")),
        new Trigger("absolute",   Pattern.compile("\\bcompletely (explains|accounts for|resolves|abrogates|prevents)\\b")),
        new Trigger("absolute",   Pattern.compile("\\bno evidence whatsoever\\b")),
        new Trigger("absolute",   Pattern.compile("\\bcurative\\b")),
        new Trigger("neg-killer", Pattern.compile("\\bdoes not work\\b")),
        new Trigger("neg-killer", Pattern.compile("\\bdoesn't work\\b")),
        new Trigger("neg-killer", Pattern.compile("\\bcannot treat\\b")),
        new Trigger("neg-killer", Pattern.compile("\\bis not effective\\b")),
        new Trigger("neg-killer", Pattern.compile("\\bare not effective\\b")),
        new Trigger("neg-killer", Pattern.compile("\\bno benefit\\b")),
        new Trigger("neg-killer", Pattern.compile("\\bshould be abandoned\\b")),
        new Trigger("neg-killer", Pattern.compile("\\bis useless\\b")),
        new Trigger("neg-killer", Pattern.compile("\\bno role\\b")));

    // ---- Evidence stamps that exempt a line ----------------------------------
    static final Pattern STAMP_RE = Pattern.compile(String.join("|", List.of(
            "@[A-Za-z][A-Za-z0-9_]*",                 // Typst citation @CiteKey
            "\\bmay\\b", "\\bmight\\b", "\\bcould\\b",
            "\\bsuggest(s|ed|ing)?\\b",
            "\\bappear(s|ed)?\\b",
            "\\bpossible\\b", "\\bpossibly\\b",
            "\\bprobable\\b", "\\blikely\\b", "\\bunlikely\\b",
            "\\bhypothes(is|ize|ized|ise|ised|es)\\b",
            "\\bspeculat(e|es|ed|ive|ion)\\b",
            "\\bproposed?\\b",
            "\\bplausible\\b",
            "\\bconsistent with\\b",
            "\\bunknown\\b", "\\buncertain(t)?\\b",
            "\\bsome\\b", "\\bseveral\\b", "\\bmany\\b",
            "\\bin vitro\\b", "\\bin vivo\\b", "\\bin (mice|rats|cells|silico)\\b",
            "\\bpreliminary\\b",
            "\\bnot yet\\b",
            "\\bremains?\\b",
            "\\[verificado\\]|\\[verified\\]|\\[literatura\\]|\\[literature\\]|\\[supuesto\\]|\\[assumption\\]|\\[incierto\\]",
            "\\bcertainty\\b", "\\btier:", "\\bCap\\b",
            "\\bcontra(s|ry)?\\b"                     // "contrary", "contrasts" soften
        )), Pattern.CASE_INSENSITIVE);

    static final Pattern COMMENT_RE = Pattern.compile("^\\s*//");

    static final String[] SKIP_PREFIXES = {"#", "<"}; // headings, labels, function-ish lines starting with #

    static List<String> runGit(List<String> cmd) {
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            byte[] raw;
            try (var is = p.getInputStream()) {
                raw = is.readAllBytes();
            }
            if (!p.waitFor(30, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                return List.of();
            }
            if (p.exitValue() != 0) return List.of();
            return new String(raw, StandardCharsets.UTF_8).lines().toList();
        } catch (IOException e) {
            return List.of();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return List.of();
        }
    }

    static List<Path> changedTypFiles() {
        Set<String> names = new TreeSet<>();
        List<String> raw = new ArrayList<>(runGit(List.of("git", "diff", "--name-only", "HEAD")));
        raw.addAll(runGit(List.of("git", "ls-files", "--others", "--exclude-standard")));
        for (String l : raw) if (l.endsWith(".typ")) names.add(l);
        List<Path> files = new ArrayList<>();
        for (String n : names) files.add(Paths.get(n));
        return files;
    }

    static void scanFile(Path path, List<String> out) {
        boolean inCode = false;
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return;
        }
        for (int i = 0; i < lines.size(); i++) {
            int no = i + 1;
            String line = lines.get(i);
            if (line.strip().startsWith("```")) {
                inCode = !inCode;
                continue;
            }
            if (inCode || COMMENT_RE.matcher(line).matches()) continue;
            String lstripped = line.stripLeading();
            if (lstripped.startsWith(SKIP_PREFIXES[0]) || lstripped.startsWith(SKIP_PREFIXES[1])) continue;
            String tag = null;
            for (Trigger t : TRIGGERS) {
                if (t.rx().matcher(line).find()) {
                    tag = t.tag();
                    break;
                }
            }
            if (tag == null) continue;
            if (STAMP_RE.matcher(line).find()) continue;
            String text = line.strip();
            if (text.length() > 120) text = text.substring(0, 120);
            out.add(path + ":" + no + ": [" + tag + "] " + text);
        }
    }

    public static void main(String[] args) throws Exception {
        boolean strict = false;
        List<Path> files = new ArrayList<>();
        for (String a : args) {
            if (a.equals("--strict")) strict = true;
            else files.add(Paths.get(a));
        }
        if (files.isEmpty()) files = changedTypFiles();
        if (files.isEmpty()) {
            System.out.println("honesty_lint: no files to scan (no args, no git changes)");
            System.exit(0);
        }

        int total = 0;
        List<String> findings = new ArrayList<>();
        for (Path f : files) {
            if (!Files.exists(f)) {
                System.out.println("honesty_lint: missing file " + f);
                continue;
            }
            List<String> fileFindings = new ArrayList<>();
            scanFile(f, fileFindings);
            findings.addAll(fileFindings);
            total += fileFindings.size();
        }
        findings.forEach(System.out::println);
        System.out.println("honesty_lint: " + total + " finding(s) in " + files.size()
                + " file(s) — mode " + (strict ? "STRICT" : "WARN"));
        if (strict && total > 0) System.exit(1);
    }
}
