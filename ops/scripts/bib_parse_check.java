// bib_parse_check.java — fast BibLaTeX parse gate (no Nix store, no full build).
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/bib_parse_check.py (port; same probe, same output lines, same exit semantics;
//   removed 2026-12-14 under the rule "no Python unless a blocker makes Java impossible").
//   Why: a certainty correction was once written as prose after a `certainty = {0.27}` field, which is not
//   legal BibLaTeX and broke the whole build. A full build is minutes; this check is seconds.
//   Semantics: writes one throwaway Typst file in the book root (named per process) that calls
//   #bibliography() over the bib files, runs `typst compile --jobs 1 --no-pdf ...` with the repo package
//   cache, reports located parse errors, removes the probe. Whole-file brace imbalance is a WARNING,
//   printed and not fatal: a pre-existing condition in a file this cycle does not own must not block it.
//   Verify: java --source 25 ops/scripts/bib_parse_check.java --strict
//   Expected on the closed cycle tree: "bib_parse_check: 0 parse error(s), 1 brace-balance warning(s)", exit 0.
//   Warn mode prints errors and exits 0; --strict exits 1 on parse errors or a nonzero typst exit. Read-only
//   except the probe file it always removes.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class bib_parse_check {
    public static void main(String[] args) throws Exception {
        String root = "src/main/typst/mecfs";
        String cache = System.getenv().getOrDefault("TYPST_PACKAGE_CACHE_PATH", "/tmp/opencode/typst-pkg-cache");
        boolean strict = false;
        List<String> files = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--strict")) strict = true;
            else if (args[i].equals("--bib")) { while (i + 1 < args.length && !args[i + 1].startsWith("--")) files.add(args[++i]); }
        }
        if (files.isEmpty()) {
            try (var ds = Files.newDirectoryStream(Path.of(root, "bib"), "*.bib")) {
                List<String> names = new ArrayList<>();
                for (Path p : ds) names.add("bib/" + p.getFileName().toString());
                Collections.sort(names);
                files.addAll(names);
            }
        }
        long pid = ProcessHandle.current().pid();
        Path probe = Path.of(root, "g0-bib-parse-probe-" + pid + ".typ");
        Path pdf = Path.of("/tmp/opencode/g0-bib-parse-probe-" + pid + ".pdf");
        StringBuilder bib = new StringBuilder("#bibliography((");
        for (int i = 0; i < files.size(); i++) {
            if (i > 0) bib.append(", ");
            bib.append("\"").append(files.get(i)).append("\"");
        }
        bib.append("), style: \"ieee\")\n");
        Files.writeString(probe, bib.toString(), StandardCharsets.UTF_8);
        int rc;
        String out = "";
        try {
            Process p = new ProcessBuilder("typst", "compile", "--jobs", "1", "--package-cache-path", cache,
                    "--root", root, probe.toString(), pdf.toString()).redirectErrorStream(true).start();
            out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            rc = p.waitFor();
        } finally {
            Files.deleteIfExists(probe);
            Files.deleteIfExists(pdf);
        }
        Matcher em = Pattern.compile("error:.*\\n\\s*┌─\\s*(\\S+):(\\d+):(\\d+)\\n(.*)").matcher(out);
        List<String[]> errs = new ArrayList<>();
        while (em.find()) errs.add(new String[]{em.group(1), em.group(2), em.group(3), em.group(4)});
        System.out.println("checked " + files.size() + " bib file(s)");
        for (String[] e : errs) {
            String tail = e[3].trim();
            System.out.println("  [BIB_PARSE] " + e[0] + ":" + e[1] + ":" + e[2] + " " + tail.substring(0, Math.min(100, tail.length())));
        }
        if (errs.isEmpty() && rc != 0) {
            System.out.println("  [BIB_PROBE] typst exited nonzero without a located error:");
            String first = out.trim().split("\n")[0];
            System.out.println("    " + first.substring(0, Math.min(160, first.length())));
        }
        List<String[]> brace = new ArrayList<>();
        for (String f : files) {
            Path path = Files.exists(Path.of(f)) ? Path.of(f) : Path.of(root, "bib", Path.of(f).getFileName().toString());
            if (!Files.isRegularFile(path)) continue;
            String txt = Files.readString(path, StandardCharsets.UTF_8);
            long o = txt.chars().filter(c -> c == '{').count();
            long c = txt.chars().filter(ch -> ch == '}').count();
            if (o != c) brace.add(new String[]{path.toString(), String.valueOf(o), String.valueOf(c), (o - c > 0 ? "+" : "") + (o - c)});
        }
        for (String[] b : brace) System.out.println("  [BRACE_BALANCE] " + b[0] + ": " + b[1] + " open, " + b[2] + " close, delta " + b[3]);
        System.out.println("bib_parse_check: " + errs.size() + " parse error(s), " + brace.size() + " brace-balance warning(s)");
        System.exit(strict && (!errs.isEmpty() || rc != 0) ? 1 : 0);
    }
}
