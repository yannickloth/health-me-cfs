// gate_state.java — one generated file holds every gate's printed numbers.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/gate_state.py (port; same battery, same output lines, same exit codes;
//   removed 2026-12-14 under the rule "no Python unless a blocker makes Java impossible").
//   Why: the plan's enforcement rows printed counts, hashes and signal totals that the rows themselves
//   caused to move: editing a row to fix a count changed the line numbers the next pass measured, and
//   rounds 11-12b reported the rows as stale every time. This tool runs the battery, copies each gate's
//   last output line verbatim into ops/research/gate-state-<stream>.md, and prints a content hash that
//   two runs over one tree agree on. The plan cites the file instead of printing mutable numbers.
//   Verify: java --source 25 ops/scripts/gate_state.java --stream adhd-menopause-dopamine-midlife
//   Expected: "gate_state: 15 gate(s), 0 failing, sha256 <hash>, wrote ops/research/gate-state-<stream>.md", exit 0.
//   Warn/strict: a gate that exits non-zero is listed with its exit code and the run exits 1; a command
//   that cannot be started is MISSING and also exits 1. Writes only the gate-state file.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class gate_state {
    static String run(String[] argv) {
        try {
            Process p = new ProcessBuilder(argv).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!p.waitFor(1800, TimeUnit.SECONDS)) { p.destroyForcibly(); return "MISSING: TimeoutException"; }
            String[] lines = out.strip().split("\n");
            String last = "(no output)";
            for (int i = lines.length - 1; i >= 0; i--) if (!lines[i].trim().isEmpty()) { last = lines[i].trim(); break; }
            return p.exitValue() + "\u0000" + last;
        } catch (IOException e) {
            return "MISSING: " + e.getMessage();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "MISSING: " + e.getMessage();
        }
    }

    static String join(String... a) { return String.join(" ", a); }

    public static void main(String[] args) throws Exception {
        String S = "adhd-menopause-dopamine-midlife";
        String outArg = null;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--stream")) S = args[++i];
            else if (args[i].equals("--out")) outArg = args[++i];
        }
        String out = outArg != null ? outArg : "ops/research/gate-state-" + S + ".md";
        String plan = "ops/plans/" + S + "-integration-plan.md";
        String syn = "tmp/synthesis-" + S + "-2026-12-09.md";
        String summ = "ops/research/literature-summary-" + S + "-2026-12-09.md";
        String log = "ops/research/search-log-" + S + "-2026-12-09.md";
        String guide = "ops/integration-guides/" + S + ".md";
        String apx = "src/main/typst/mecfs/appendices/appendix-h-annotated-bibliography.typ";
        String sec = "<sec:bib-" + S + ">";
        String led = "ops/research/fragments-" + S + "-2026-12-09.md";
        String rec = "ops/research/fragments-" + S + "-2026-12-09-record.txt";
        String der = "ops/research/fragments-" + S + "-2026-12-09-derived.txt";
        String record = "";
        if (Files.exists(Path.of(rec))) {
            for (String line : Files.readString(Path.of(rec), StandardCharsets.UTF_8).split("\n"))
                if (line.startsWith("RECORD=")) record = line.substring("RECORD=".length());
        }
        List<String[]> entries = new ArrayList<>();
        entries.add(new String[]{"bans (diff over base)", "java", "-q", "x"});
        entries.clear();
        entries.add(new String[]{"bans (diff over base)", join("java"), "--source", "25", "ops/scripts/banned_strings.java", "--plan", plan, "--base", "512d8e17^", "--diff", "--strict"});
        entries.add(new String[]{"bans (cycle appendix section)", join("java"), "--source", "25", "ops/scripts/banned_strings.java", "--plan", plan, "--section", sec, apx, "--strict"});
        entries.add(new String[]{"bans (records)", join("java"), "--source", "25", "ops/scripts/banned_strings.java", "--plan", plan, "--scope", "all", "--scan", syn, summ, guide, log, plan, "--strict"});
        entries.add(new String[]{"class -> container", join("java"), "--source", "25", "ops/scripts/class_container_audit.java", "--plan", plan, "--doc", syn, "--strict"});
        entries.add(new String[]{"replication scope + author overlap", join("java"), "--source", "25", "ops/scripts/replication_scope_audit.java", "--typ", apx, "--section", sec, "--doc", syn, "--doc", summ, "--doc", guide, "--doc", log, "--base-file", log, "--bib-dir", "src/main/typst/mecfs/bib", "--strict"});
        entries.add(new String[]{"quoted strings", join("java"), "--source", "25", "ops/scripts/quoted_string_audit.java", "--stream", S, "--doc", syn, "--doc", summ, "--doc", guide, "--doc", log, "--typ", apx, "--section", sec, "--strict"});
        entries.add(new String[]{"certainty drift + bump log", join("java"), "--source", "25", "ops/scripts/cert_drift.java", "--stream", S, "--doc", syn, "--doc", plan, "--doc", summ, "--plan", plan, "--require-empty-bump-log", "--strict"});
        entries.add(new String[]{"citation keys", join("java"), "--source", "25", "ops/scripts/citation_key_audit.java", "--stream", S, "--base", "512d8e17^", "--added-only", "--scope", "auto", "--merged", "Hendrix2025AdrenergicMECFS=Hendrix2025AdrenergicDysfunction", "--allow-token", "Zhang2024MHTCV=key renamed to Gu2024MHTCV; named in the key-correction record", "Herborg2026DATDeficiencyADHD=screened out, never filed (mouse DAT-deficiency model)", "Herborg2026=screened out, never filed (short form)", "Callahan2025AgeCognitiveADHD=screened out, never filed (no midlife/hormonal strata)", "Callahan2025=screened out, never filed (short form)", "--strict"});
        entries.add(new String[]{"line citations", join("java"), "--source", "25", "ops/scripts/line_citation_audit.java", "--plan", plan, "--skill", ".agents/skills/integrate-topic/SKILL.md", "--summary", summ, "--log", log, "--appendix", apx, "--doc", syn, "--doc", plan, "--doc", summ, "--doc", log, "--strict"});
        entries.add(new String[]{"bib parse", join("java"), "--source", "25", "ops/scripts/bib_parse_check.java", "--strict"});
        entries.add(new String[]{"figure ledger (build)", join("java"), "--source", "25", "ops/scripts/fragment_ledger.java", "--stream", S, "--doc", syn, "--appendix", sec, apx, "--derived", der, "--record", record, "--out", led, "--count-scope", "--score-table", summ});
        entries.add(new String[]{"figure drift", join("java"), "--source", "25", "ops/scripts/fragment_drift.java", "--strict", led});
        entries.add(new String[]{"ledger freshness", join("java"), "--source", "25", "ops/scripts/fragment_ledger.java", "--stream", S, "--doc", syn, "--appendix", sec, apx, "--derived", der, "--record", record, "--score-table", summ, "--check-committed", led});
        entries.add(new String[]{"authored layer (containers + registry rows)", join("java"), "--source", "25", "ops/scripts/authored_layer_audit.java", "--stream", S, "--strict"});
        entries.add(new String[]{"Typst source audit", join("java"), "--source", "25", "src/test/java/web/TypstSourceAuditTest.java"});
        // each entry: [label, argv...]
        List<String[]> rows = new ArrayList<>();
        List<String> bad = new ArrayList<>();
        for (String[] e : entries) {
            String label = e[0];
            String[] argv = Arrays.copyOfRange(e, 1, e.length);
            String r = run(argv);
            String code, last;
            if (r.startsWith("MISSING:")) {
                code = "MISSING"; last = r;
                bad.add(label + ": " + last);
                rows.add(new String[]{label, "`" + String.join(" ", Arrays.copyOf(argv, Math.min(3, argv.length))) + " …`", code, last});
                continue;
            }
            int z = r.indexOf('\u0000');
            code = r.substring(0, z); last = r.substring(z + 1);
            if (!code.equals("0")) bad.add(label + ": exit " + code);
            rows.add(new String[]{label, "`" + String.join(" ", Arrays.copyOf(argv, Math.min(3, argv.length))) + " …`", code, last});
        }
        String[] body = {
            "# Gate state", "",
            "Generated by `java --source 25 ops/scripts/gate_state.java --stream " + S + "`. The file is regenerated in the",
            "same commit as the artifacts it reads; it carries no HEAD stamp because a stamp written",
            "before the commit would name the parent commit (round 10 measured exactly that). The",
            "content hash below is the identity, and the commit that contains the file is the tree.", "",
            "The plan cites this file instead of printing mutable numbers in prose. Regenerate it in",
            "the same batch as any change to the artifacts it reads; a stale copy is caught by the",
            "content hash below (the file carries no timestamp, so two runs over one tree agree).", "",
            "| gate | command | exit | last line |", "|---|---|---|---|"};
        StringBuilder text = new StringBuilder();
        for (String b : body) text.append(b).append('\n');
        for (String[] r : rows) {
            String esc = r[3].replace("|", "\\|");
            String last = esc.length() > 400 ? esc.substring(0, 400) : esc;
            text.append("| ").append(r[0]).append(" | ").append(r[1]).append(" | ").append(r[2]).append(" | ")
                .append(last).append(" |\n");
        }
        String pre = text.toString();
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hb = md.digest(pre.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : hb) hex.append(String.format("%02x", b));
        String h = hex.substring(0, 16);
        Files.writeString(Path.of(out), pre + "\ncontent sha256: `" + h + "`\n", StandardCharsets.UTF_8);
        System.out.println("gate_state: " + rows.size() + " gate(s), " + bad.size() + " failing, sha256 " + h + ", wrote " + out);
        for (String b : bad) System.out.println("  FAIL " + b);
        System.exit(bad.isEmpty() ? 0 : 1);
    }
}
