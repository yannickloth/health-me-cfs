// authored_layer_audit.java — the gate for the layer no other gate opens.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces / extends: "new capability" (port of the Python prototype written and deleted the same day,
//   2026-12-14, to follow the project's default-language rule: Java >= 25 for tooling, not Python).
//     Every existing gate reads records, not the published chapter text: `class_container_audit` reads
//     the plan fence and the synthesis §8 table (a `.typ` input prints NO_ROWS); `cert_drift` reads
//     Markdown tables (a `.typ` input prints "rows with a certainty: 0"); `line_citation_audit` parses
//     record pointers; `replication_scope_audit` reads the appendix and records. G1 (14 passes) and G2
//     (7 passes) closed this cycle with the sentence "no script reads the authored layer" and found in
//     that layer: certainties whose printed operands do not match the record (min(0.47,0.47) for
//     min(0.47,0.65)), a tier ceiling written as a factor (0.75 x 0.55 x 0.60 beside 0.33), containers
//     placed after an `#include` rendering in the wrong section, falsifiers naming their own confirmer,
//     and a registry mirroring 8 containers as 17 drifted.
//   What it checks, over a cycle block of `#registry-entry` rows and the `.typ` containers they mirror:
//     1. COUNT     cycle registry rows == cycle containers (matched by title tokens)
//     2. FIELDS    every row has class:, prediction:, chapter-ref:; every container has *Certainty*,
//                  a falsifier, and *Consequence*
//     3. CLASS     each row's class: is licensed by the plan's class->container fence for its container
//     4. OPERANDS  printed certainty arithmetic recomputed with BigDecimal half-up: min(a,b),
//                  raw a x ... weight b = c, and product chains a x b x c = d
//     5. CEILING   a container's certainty may not exceed the bib `certainty` of any key it cites
//     6. TYPE      registry type: is one of the legend's codes (H/S/OQ/P/L/W/CF/LIM)
//   How to verify: java --source 25 ops/scripts/authored_layer_audit.java --stream adhd-menopause-dopamine-midlife --strict
//                  expected on the closed cycle tree: "authored_layer_audit: 0 finding(s); 17 container(s), 17 row(s)"
//                  control: a fieldless probe container -> FIELDS findings, exit 1.
//   Warn/strict: WARN prints findings, exit 0; --strict exits 1 on any finding. Read-only.

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class authored_layer_audit {
    static final Pattern ENV = Pattern.compile("^#(open-question|limitation|warning-env|speculation|clinical-finding|practical-warning)\\(");
    static final Pattern CLOSURE = Pattern.compile("\\]\\s*<([a-z]+:[A-Za-z0-9-]+)>");
    static final Pattern ROW_TITLE = Pattern.compile("#registry-entry\\(\\s*\\n\\s*\\[([^\\]]+)\\]");
    static final Set<String> KNOWN_TYPES = Set.of("H", "S", "OQ", "P", "L", "W", "CF", "LIM");
    static final Map<String, Set<String>> FENCE = Map.of(
            "observation", Set.of("speculation", "limitation", "open-question"),
            "mechanism", Set.of("speculation", "open-question"),
            "constraint", Set.of("limitation", "warning-env", "practical-warning"),
            "parallel positive finding", Set.of("clinical-finding"),
            "research question", Set.of("open-question"),
            "clinical consensus", Set.of("limitation"));
    static final Set<String> STOP = Set.of("the", "this", "that", "with", "from", "only", "base", "search",
            "cycle", "perimenopausal", "dopaminergic", "evidence", "central", "normal", "and", "for", "are",
            "not", "its", "does", "into", "two", "one", "all", "but", "has", "have", "was", "were");
    static final List<String> FINDINGS = new ArrayList<>();

    record Container(String file, int line, String env, String label, String text) {}

    static Map<String, String> field(String seg, String name) {
        // name: type | certainty | class | prediction | chapter-ref
        String key = name.equals("chapter-ref") ? "chapter-ref" : name;
        Matcher m = Pattern.compile("\\b" + Pattern.quote(key) + "\\s*:\\s*(\"[^\"]*\"|\\[[^\\]]*\\])", Pattern.DOTALL).matcher(seg);
        Map<String, String> out = new HashMap<>();
        if (m.find()) {
            String v = m.group(1);
            out.put(key, v.startsWith("\"") ? v.substring(1, v.length() - 1) : v.substring(1, v.length() - 1).trim());
        }
        return out;
    }

    static Set<String> tokens(String s) {
        Set<String> t = new LinkedHashSet<>();
        Matcher m = Pattern.compile("[A-Za-z0-9]{3,}").matcher(s.toLowerCase());
        while (m.find()) {
            String w = m.group();
            if (!STOP.contains(w)) t.add(w);
        }
        return t;
    }

    static boolean licensed(String cls, String env) {
        if (cls == null) return false;
        String c = cls.trim().toLowerCase();
        int p = c.indexOf('(');
        if (p >= 0) c = c.substring(0, p).trim();
        Set<String> lic = FENCE.get(c);
        return lic == null ? false : lic.contains(env);
    }

    static void operands(String line, String where) {
        String t = line.replace("\u00d7", "x").replace(" ", "");
        Matcher mn = Pattern.compile("min\\(([0-9.]+),([0-9.]+)\\)").matcher(t);
        while (mn.find()) {
            BigDecimal a = new BigDecimal(mn.group(1)), b = new BigDecimal(mn.group(2));
            BigDecimal min = a.min(b);
            String pre = t.substring(0, mn.start());
            Matcher vm = Pattern.compile("(?:=|Certainty:?\\*?)([0-9]+\\.[0-9]+)").matcher(pre);
            String last = null;
            while (vm.find()) last = vm.group(1);
            if (last != null && new BigDecimal(last).compareTo(min) != 0)
                FINDINGS.add("OPERANDS " + where + ": min(" + a + "," + b + ") = " + min + " but line prints " + last);
        }
        Matcher mw = Pattern.compile("(?:raw)?([0-9.]+)x(?:[^0-9x=]{0,24}?(?:weight|populationweight))([0-9.]+)=([0-9.]+)").matcher(t);
        while (mw.find()) {
            BigDecimal a = new BigDecimal(mw.group(1)), b = new BigDecimal(mw.group(2)), c = new BigDecimal(mw.group(3));
            BigDecimal prod = a.multiply(b);
            BigDecimal hp = prod.setScale(2, RoundingMode.HALF_UP);
            if (c.compareTo(prod) != 0 && c.compareTo(hp) != 0)
                FINDINGS.add("OPERANDS " + where + ": " + a + " x " + b + " = " + prod + " (or " + hp + ") but line prints " + c);
        }
        Matcher mc = Pattern.compile("([0-9.]+)x([0-9.]+)x([0-9.]+)=([0-9.]+)").matcher(t);
        while (mc.find()) {
            BigDecimal prod = new BigDecimal(mc.group(1)).multiply(new BigDecimal(mc.group(2))).multiply(new BigDecimal(mc.group(3)));
            if (prod.setScale(2, RoundingMode.HALF_UP).compareTo(new BigDecimal(mc.group(4))) != 0)
                FINDINGS.add("OPERANDS " + where + ": product " + prod + " but line prints " + mc.group(4));
        }
    }

    public static void main(String[] args) throws IOException {
        String stream = null; boolean strict = false; List<String> files = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--stream")) stream = args[++i];
            else if (args[i].equals("--strict")) strict = true;
            else if (args[i].equals("--files")) { while (i + 1 < args.length && !args[i + 1].startsWith("--")) files.add(args[++i]); }
        }
        if (stream == null) { System.err.println("--stream required"); System.exit(2); }
        String base = "src/main/typst/mecfs/";
        if (files.isEmpty()) files = List.of(
                base + "part2-pathophysiology/ch21-female-reproductive-axis/sec-03-perimenopause-and-menopause/subsec-03-perimenopausal-dopaminergic-exacerbation/subsec-03-perimenopausal-dopaminergic-exacerbation.typ",
                base + "part2-pathophysiology/ch21-female-reproductive-axis/sec-04-hormone-replacement-therapy/sec-04-hormone-replacement-therapy.typ",
                base + "part2-pathophysiology/ch20-universal-mechanisms/sec-08-family-8-autonomic-peripheral-nervous-system/sec-08-family-8-autonomic-peripheral-nervous-system.typ",
                base + "part2-pathophysiology/ch07-energy-metabolism/sec-28-prefrontal-executive-energy-adhd/sec-28-prefrontal-executive-energy-adhd.typ",
                base + "part3-treatment/ch23-symptom-management/sec-01-comorbidity-management/adhd-screening-and-nonstimulant/adhd-screening-and-nonstimulant.typ",
                base + "part2-pathophysiology/ch17-speculative-hypotheses/ch14d-cross-disease.typ");
        List<Container> containers = new ArrayList<>();
        Pattern labelFilter = Pattern.compile(":(fra-|ch20-|ch23-|ch14d-|substrate-dopaminergic-null|stimulant-lowers-dat-net)");
        for (String f : files) {
            List<String> lines = Files.readAllLines(Path.of(f), StandardCharsets.UTF_8);
            int i = 0;
            while (i < lines.size()) {
                Matcher m = ENV.matcher(lines.get(i));
                if (!m.find()) { i++; continue; }
                String env = m.group(1);
                int j = i; String label = null;
                while (j < lines.size() && j < i + 80) {
                    Matcher cm = CLOSURE.matcher(lines.get(j));
                    if (cm.find()) { label = cm.group(1); break; }
                    j++;
                }
                if (label == null) { i++; continue; }
                if (labelFilter.matcher(label).find()) {
                    StringBuilder sb = new StringBuilder();
                    for (int k = i; k <= j; k++) sb.append(lines.get(k)).append('\n');
                    containers.add(new Container(f, i + 1, env, label, sb.toString()));
                }
                i = j + 1;
            }
        }
        // registry cycle block
        String reg = Files.readString(Path.of(base + "part4-research/hypothesis-registry.typ"), StandardCharsets.UTF_8);
        int r0 = reg.indexOf("=== Entries added 2026-12-09");
        record Row(String title, String type, String certainty, String cls, String prediction, String chapter) {}
        List<Row> rows = new ArrayList<>();
        if (r0 >= 0) {
            String blk = reg.substring(r0);
            Matcher em = Pattern.compile("#registry-entry\\(").matcher(blk);
            while (em.find()) {
                String seg = blk.substring(em.start(), Math.min(blk.length(), em.start() + 2600));
                Matcher tm = ROW_TITLE.matcher(seg);
                if (!tm.find()) continue;
                String title = tm.group(1).trim();
                rows.add(new Row(title,
                        field(seg, "type").get("type"), field(seg, "certainty").get("certainty"),
                        field(seg, "class").get("class"), field(seg, "prediction").get("prediction"),
                        field(seg, "chapter-ref").get("chapter-ref")));
            }
        }
        if (rows.size() != containers.size())
            FINDINGS.add("COUNT: " + rows.size() + " registry row(s) for " + containers.size() + " container(s)");
        for (Container c : containers) {
            if (!c.text().contains("Certainty")) FINDINGS.add("FIELDS " + c.file() + ":" + c.line() + " <" + c.label() + "> has no Certainty field");
            if (!Pattern.compile("falsifiable", Pattern.CASE_INSENSITIVE).matcher(c.text()).find())
                FINDINGS.add("FIELDS " + c.file() + ":" + c.line() + " <" + c.label() + "> has no falsifier");
            if (!c.text().contains("Consequence")) FINDINGS.add("FIELDS " + c.file() + ":" + c.line() + " <" + c.label() + "> has no Consequence field");
            for (String ln : c.text().split("\n")) {
                if (ln.contains("Certainty") || Pattern.compile("raw\\s*[0-9.]+\\s*[\u00d7x]").matcher(ln).find())
                    operands(ln, c.file() + ":" + c.line());
            }
        }
        for (Row r : rows) {
            if (r.cls() == null) { FINDINGS.add("FIELDS row [" + r.title().substring(0, Math.min(40, r.title().length())) + "] has no class:"); continue; }
            if (r.prediction() == null) FINDINGS.add("FIELDS row [" + r.title().substring(0, Math.min(40, r.title().length())) + "] has no prediction:");
            if (r.type() == null || !KNOWN_TYPES.contains(r.type())) FINDINGS.add("TYPE row [" + r.title().substring(0, Math.min(40, r.title().length())) + "] has unknown type " + r.type());
            Set<String> rw = tokens(r.title());
            Container best = null; double bestScore = 0;
            for (Container c : containers) {
                Matcher tmatch = Pattern.compile("title:\\s*\\[([^\\]]+)\\]").matcher(c.text());
                String ct = tmatch.find() ? tmatch.group(1) : c.text().substring(0, Math.min(120, c.text().length()));
                Set<String> cw = tokens(ct);
                Set<String> inter = new HashSet<>(rw); inter.retainAll(cw);
                Set<String> uni = new HashSet<>(rw); uni.addAll(cw);
                double ratio = uni.isEmpty() ? 0 : (double) inter.size() / uni.size();
                if (ratio > bestScore) { bestScore = ratio; best = c; }
            }
            if (best != null && bestScore >= 0.3) {
                if (!licensed(r.cls(), best.env()))
                    FINDINGS.add("CLASS row [" + r.title().substring(0, Math.min(40, r.title().length())) + "] class '" + r.cls() + "' is not licensed for #" + best.env() + " (" + best.label() + ")");
            } else {
                FINDINGS.add("COUNT row [" + r.title().substring(0, Math.min(40, r.title().length())) + "] matches no container by title");
            }
        }
        // bib certainties
        Map<String, BigDecimal> bib = new HashMap<>();
        Path bibDir = Path.of(base + "bib");
        try (var ds = Files.newDirectoryStream(bibDir, "*.bib")) {
            for (Path b : ds) {
                String t = Files.readString(b, StandardCharsets.UTF_8);
                Matcher km = Pattern.compile("@\\w+\\{([^,]+),").matcher(t);
                while (km.find()) {
                    Matcher cm = Pattern.compile("certainty\\s*=\\s*\\{([0-9.]+)\\}").matcher(t.substring(km.end(), Math.min(t.length(), km.end() + 2500)));
                    if (cm.find()) bib.put(km.group(1).trim(), new BigDecimal(cm.group(1)));
                }
            }
        }
        for (Container c : containers) {
            Matcher vm = Pattern.compile("Certainty:\\*?\\s*\\*?\\s*([0-9]+\\.[0-9]+)").matcher(c.text());
            if (!vm.find()) continue;
            BigDecimal val = new BigDecimal(vm.group(1));
            Matcher kk = Pattern.compile("@([A-Za-z][A-Za-z0-9]+)").matcher(c.text());
            while (kk.find()) {
                String k = kk.group(1);
                if (bib.containsKey(k) && val.compareTo(bib.get(k)) > 0)
                    FINDINGS.add("CEILING <" + c.label() + "> cites " + val + " above bib certainty " + bib.get(k) + " of @" + k);
            }
        }
        System.out.println("authored_layer_audit: " + FINDINGS.size() + " finding(s); " + containers.size() + " container(s), " + rows.size() + " row(s)");
        for (String s : FINDINGS) System.out.println("  [" + s + "]");
        System.exit(strict && !FINDINGS.isEmpty() ? 1 : 0);
    }
}
