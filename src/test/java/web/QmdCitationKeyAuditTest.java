import static java.nio.file.Files.*;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

/**
 * Citation-key resolution audit for the Quarto web build (src/main/quarto).
 *
 * Failure mode: a bib key is renamed or merged in src/main/typst/mecfs/bib (the
 * single bibliography corpus that _quarto.yml points at), prose sites under
 * src/main/typst are updated, but published .qmd posts still cite the deleted
 * key. The web build then renders unresolved citations (@[MISSING]) on the
 * public site. The Typst build does not catch this — it never reads the .qmd
 * files — and QmdQualityAuditTest checks citation *format*, not resolution.
 *
 * Checks:
 *   1. Every citation key used in any .qmd file under src/main/quarto resolves
 *      to an entry in the bib corpus that _quarto.yml declares. Keys may contain
 *      hyphens, digits, underscores, and non-ASCII letters (Unicode classes).
 *      Quarto cross-reference prefixes (fig/tbl/sec/lst/eq + digits) are skipped,
 *      not bib keys.
 *   2. The bibliography files declared in _quarto.yml all exist.
 *
 * Known limitation: a per-post frontmatter `bibliography:` override would make
 * Quarto resolve keys this gate cannot see. No post uses one today; if one is
 * added, extend this audit to parse qmd frontmatter.
 *
 * Exit code 1 on any unresolved key (HIGH); exit 2 on missing prerequisites.
 */
public class QmdCitationKeyAuditTest {

    static final List<String> findings = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        var quartoRoot = Path.of("src/main/quarto");
        var bibRoot = Path.of("src/main/typst/mecfs/bib");
        var yml = quartoRoot.resolve("_quarto.yml");
        if (!exists(quartoRoot) || !exists(bibRoot) || !exists(yml)) {
            System.err.println("FATAL: expected src/main/quarto, src/main/typst/mecfs/bib, _quarto.yml (run from repo root)");
            System.exit(2);
        }

        // ---- bib keys from the corpus _quarto.yml points at ----
        var bibKeys = new HashSet<String>();
        List<String> ymlLines;
        try (var br = Files.newBufferedReader(yml)) {
            ymlLines = br.lines().collect(Collectors.toList());
        }
        var bibDecl = Pattern.compile("^\\s*-\\s+\"?([^\"]+?\\.bib)\"?\\s*$");
        List<Path> bibFiles = new ArrayList<>();
        boolean inBib = false;
        for (var line : ymlLines) {
            if (line.strip().startsWith("bibliography:")) { inBib = true; continue; }
            if (inBib && !line.startsWith(" ")) break;
            if (inBib && line.strip().endsWith(".bib")) {
                var m = bibDecl.matcher(line);
                if (!m.matches()) {
                    findings.add("[HIGH] _quarto.yml bibliography line not parseable (quoted or malformed?): " + line.strip());
                }
                if (m.matches()) {
                    // paths in _quarto.yml are relative to src/main/quarto; the
                    // corpus lives in src/main/typst/mecfs/bib
                    var name = Path.of(m.group(1).trim()).getFileName().toString();
                    var resolved = bibRoot.resolve(name);
                    if (!exists(resolved)) {
                        findings.add("[HIGH] _quarto.yml declares " + m.group(1).trim()
                                + " but src/main/typst/mecfs/bib/" + name + " does not exist");
                    } else {
                        bibFiles.add(resolved);
                    }
                }
            }
        }
        if (bibFiles.isEmpty()) {
            System.err.println("FATAL: no .bib files resolved from _quarto.yml bibliography list");
            System.exit(2);
        }
        var entryPat = Pattern.compile("^\\s*@\\w+\\{([^,\\s]+),");
        for (var f : bibFiles) {
            try (var br = Files.newBufferedReader(f)) {
                br.lines().forEach(l -> {
                    var m = entryPat.matcher(l);
                    if (m.matches()) bibKeys.add(m.group(1));
                });
            }
        }
        System.out.printf("Parsed %d bib keys from %d declared bib files%n", bibKeys.size(), bibFiles.size());

        // ---- citation keys used in .qmd ----
        // forms: @key, [@key ...], [@key; @key2]; skip @heading-style uses that
        // are not citations (none known: qmd citations all use @key form; keys
        // contain letters, digits, underscore)
        var citePat = Pattern.compile("(?<![\\w./-])@([\\p{L}\\p{N}][\\p{L}\\p{N}_-]*)");
        var used = new HashMap<String, List<String>>();
        try (var walk = Files.walk(quartoRoot)) {
            for (var f : walk.filter(p -> p.toString().endsWith(".qmd")).sorted().toList()) {
                try (var br = Files.newBufferedReader(f)) {
                    br.lines().forEach(l -> {
                        var m = citePat.matcher(l);
                        while (m.find()) {
                            used.computeIfAbsent(m.group(1), k -> new ArrayList<>()).add(f.toString());
                        }
                    });
                }
            }
        }
        System.out.printf("Distinct citation keys in src/main/quarto/**/*.qmd: %d%n", used.size());

        // ---- Check 1: resolution ----
        var unresolved = new TreeMap<String, List<String>>();
        var xrefPrefixes = List.of("fig", "tbl", "sec", "lst", "eq");
        for (var e : used.entrySet()) {
            var k = e.getKey();
            var lower = k.toLowerCase(Locale.ROOT);
            if (xrefPrefixes.stream().anyMatch(pfx -> lower.equals(pfx) || (lower.startsWith(pfx) && lower.length() > pfx.length() && Character.isDigit(k.charAt(pfx.length()))))) continue;
            if (!bibKeys.contains(k)) unresolved.put(k, e.getValue());
        }
        if (!unresolved.isEmpty()) {
            findings.add("--- Check 1: unresolved citation keys (HIGH) ---");
            unresolved.forEach((k, fs) -> findings.add("  [HIGH] @" + k + " — cited in " + fs));
        }

        // ---- report ----
        System.out.println();
        if (findings.isEmpty()) {
            System.out.println("QmdCitationKeyAuditTest: PASS (all qmd citation keys resolve)");
            return;
        }
        System.out.println("QmdCitationKeyAuditTest: FAIL");
        findings.forEach(System.out::println);
        System.exit(1);
    }
}
