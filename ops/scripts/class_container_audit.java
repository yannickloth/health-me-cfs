// class_container_audit.java — check every §8 row's container against the plan's class->container mapping.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/class_container_audit.py (port, same checks, same output lines, same exit codes;
//   removed 2026-12-14 under the rule "no Python unless a blocker makes Java impossible").
//   Why (G0 round 6, sophist F9 + F10): G1 must check class against container mechanically; the mapping is the
//   fenced block in the plan after "Class -> container mapping fence (machine-consumed)", one line per class:
//       <class label> | #containerA, #containerB
//   Checks: CONTAINER_NOT_LICENSED, CLASS_NOT_MAPPED, CLINICAL_FLOOR (#clinical-finding below 0.60, absolute),
//   FORBIDDEN_CONTAINER (#hypothesis / #fhypothesis / #achievement / #prediction), NO_ROWS (a --doc with no §8
//   table is a scan that read nothing, never a pass).
//   Verify: java --source 25 ops/scripts/class_container_audit.java --plan ops/plans/<plan>.md --doc <synthesis> --strict
//   Expected on the closed cycle tree: "class_container_audit: 0 finding(s); 16 §8 row(s) checked against 6 mapping line(s)".
//   Warn/strict: WARN prints findings and exits 0; --strict exits 1 with any finding. Read-only.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class class_container_audit {
    static final Set<String> FORBIDDEN = Set.of("#hypothesis", "#fhypothesis", "#achievement", "#prediction");
    static final List<String> FINDINGS = new ArrayList<>();

    static Map<String, List<String>> mappingFromPlan(String text) {
        Matcher m = Pattern.compile("Class -> container mapping fence").matcher(text);
        if (!m.find()) { System.err.println("class_container_audit: mapping unusable — no fence marker"); return null; }
        String tail = text.substring(m.end());
        Matcher f = Pattern.compile("```(.*?)```", Pattern.DOTALL).matcher(tail);
        if (!f.find()) { System.err.println("class_container_audit: mapping unusable — no fenced block after the marker"); return null; }
        Map<String, List<String>> rows = new LinkedHashMap<>();
        for (String line : f.group(1).split("\n")) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int bar = line.indexOf('|');
            if (bar < 0) { System.err.println("class_container_audit: mapping unusable — mapping line without \"|\": " + line); return null; }
            String cls = line.substring(0, bar).trim().toLowerCase();
            String conts = line.substring(bar + 1).trim();
            List<String> vals = new ArrayList<>();
            for (String c : conts.split("[,\\s]+")) if (c.startsWith("#")) vals.add(c);
            rows.put(cls, vals);
        }
        if (rows.isEmpty()) { System.err.println("class_container_audit: mapping unusable — fence is empty"); return null; }
        return rows;
    }

    /** Containers a row *uses*: delete every parenthetical span (nested included), then read #tokens. */
    static List<String> usedContainers(String cell) {
        int depth = 0;
        StringBuilder out = new StringBuilder();
        for (char ch : cell.toCharArray()) {
            if (ch == '(') { depth++; continue; }
            if (ch == ')') { depth = Math.max(0, depth - 1); continue; }
            if (depth == 0) out.append(ch);
        }
        List<String> res = new ArrayList<>();
        Matcher m = Pattern.compile("#\\w[\\w-]*").matcher(out.toString());
        while (m.find()) res.add(m.group());
        return res;
    }

    static List<String> classKey(String label) {
        List<String> keys = new ArrayList<>();
        keys.add(label.trim().toLowerCase());
        int p = label.indexOf('(');
        keys.add((p >= 0 ? label.substring(0, p) : label).trim().toLowerCase());
        return keys;
    }

    static Double certValue(String cell) {
        Matcher m = Pattern.compile("(\\d\\.\\d{2,4})").matcher(cell);
        return m.find() ? Double.parseDouble(m.group(1)) : null;
    }

    public static void main(String[] args) throws IOException {
        String plan = null; boolean strict = false; List<String> docs = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--plan")) plan = args[++i];
            else if (args[i].equals("--doc")) docs.add(args[++i]);
            else if (args[i].equals("--strict")) strict = true;
        }
        if (plan == null || docs.isEmpty()) { System.err.println("usage: --plan <plan.md> --doc <synthesis.md> [--strict]"); System.exit(2); }
        String ptext = Files.readString(Path.of(plan), StandardCharsets.UTF_8);
        Map<String, List<String>> mapping = mappingFromPlan(ptext);
        if (mapping == null) System.exit(1);
        int checked = 0;
        for (String doc : docs) {
            String text = Files.readString(Path.of(doc), StandardCharsets.UTF_8);
            boolean any = false;
            for (String line : text.split("\n")) {
                Matcher m = Pattern.compile("^\\|\\s*(\\d+)\\s*\\|\\s*\\[class:\\s*([^\\]]+)\\]").matcher(line);
                if (!m.find()) continue;
                any = true;
                String num = m.group(1);
                String cls = m.group(2).trim();
                String[] cells = line.trim().replaceAll("^\\|", "").replaceAll("\\|$", "").split("\\|", -1);
                String container = cells.length > 2 ? cells[2].trim() : "";
                String cert = cells.length > 3 ? cells[3].trim() : "";
                checked++;
                List<String> allowed = null;
                for (String key : classKey(cls)) if (mapping.containsKey(key)) { allowed = mapping.get(key); break; }
                if (allowed == null) {
                    FINDINGS.add("CLASS_NOT_MAPPED " + doc + " §8 row " + num + ": class \"" + cls + "\" has no mapping line");
                    continue;
                }
                List<String> used = usedContainers(container);
                for (String name : used) {
                    if (FORBIDDEN.contains(name)) {
                        FINDINGS.add("FORBIDDEN_CONTAINER " + doc + " §8 row " + num + ": " + name + " is forbidden for the contested mechanism");
                    } else if (!allowed.contains(name)) {
                        FINDINGS.add("CONTAINER_NOT_LICENSED " + doc + " §8 row " + num + ": " + name + " not allowed for class \"" + cls + "\" (mapping: " + String.join(", ", allowed) + ")");
                    }
                }
                if (used.contains("#clinical-finding")) {
                    Double cval = certValue(cert);
                    if (cval == null) FINDINGS.add("CLINICAL_FLOOR " + doc + " §8 row " + num + ": #clinical-finding with no certainty in the Cert cell");
                    else if (cval < 0.60) FINDINGS.add("CLINICAL_FLOOR " + doc + " §8 row " + num + ": #clinical-finding at " + cval + " < 0.60 (plan:51, absolute)");
                }
            }
            if (!any) FINDINGS.add("NO_ROWS " + doc + ": no §8 row parsed (the gate read no container in this file)");
        }
        for (String s : FINDINGS) System.out.println("  [" + s + "]");
        System.out.println("class_container_audit: " + FINDINGS.size() + " finding(s); " + checked + " §8 row(s) checked against " + mapping.size() + " mapping line(s)");
        System.exit(strict && !FINDINGS.isEmpty() ? 1 : 0);
    }
}
