// fragment_drift.java — transcript-drift / congruence check for fragment files.
//
// Creation card (ops/AGENTS.md rule 7):
//   Replaces:    ops/scripts/fragment_drift.py (Python; ported to Java 25 2026-11-29 —
//                same CLI, same verdicts, same warn/strict semantics; .py removed after
//                output-parity verification). Parity note: verdicts, finding counts
//                and exit codes are byte-identical across all 269 ledger rows; the
//                only difference is the advisory "near-match %" hint inside
//                FRAGMENT_DRIFT verdicts (windowed LCS ratio here vs Python difflib
//                ratio there — the Java value reads slightly higher; the DRIFT
//                detection itself is unaffected).
//   Verify:      java ops/scripts/fragment_drift.java ops/research/fragments-*.md
//                must report SOURCE_MISSING only for keys with no file at all under
//                Literature/; a real quote -> clean; an invented quote -> FRAGMENT_DRIFT.
//   Semantics:   WARN (default) prints findings, exit 0.
//                --strict exits 1 on FRAGMENT_DRIFT or INCONGRUENCE counts > 0.
//
// Verifies the fragment ledger written per the pipeline's Phase 3 fragment rule
// (`ops/research/fragments-<topic-slug>-<date>.md`, one line per claim:
//
//     @CiteKey | figure(s) | "literal quoted fragment >=15 chars" | page/section
//
// Checks (deterministic, no LLM):
//   1. SOURCE_MISSING    — no PDF found for the cite key under Literature/
//                          -> unresolvable; not treated as fabrication.
//   2. SOURCE_UNREADABLE — PDF present but text extraction failed -> warn only.
//   3. FRAGMENT_DRIFT    — quoted fragment not contained in the extracted PDF text
//                          -> copy error, translation substitution, or invented
//                          fragment; blocking in strict mode.
//   4. FIGURE_MISMATCH   — a listed figure does not appear in the quoted fragment.
//   5. FIGURE_ABSENT     — figure not found in the whole source text (soft signal;
//                          extraction can mangle tables).
//   6. INCONGRUENCE      — same @CiteKey + same page/section with DIFFERENT figure
//                          sets (same sample, two numbers). Repeats with the same
//                          figures are normal (many claims per paper) -> [DUPLICATE]
//                          note, not a finding that strict mode counts.
//
// Extraction uses pdftotext (poppler). If it is missing, every check degrades to
// SOURCE_UNREADABLE — warn only; that outcome is not an accusation.
//
// Key resolution matches the cite key against BOTH the file stem and the parent
// directory name, and prefers PDF over XML/TXT. Without the directory match, every
// abstract-only paper stored the repo's conventional way
// (`Literature/<category>/<CiteKey>/abstract.txt`, 216 such folders) resolved to
// SOURCE_MISSING, so the abstract-only claims — often the most load-bearing ones —
// escaped verification entirely. Extends the original stem-only resolver; no
// behaviour change for PDF-backed keys.
//
// Usage:
//   java ops/scripts/fragment_drift.java [fragment-files...] [--strict] [--literature DIR]
// No fragment files given -> all ops/research/fragments-*.md.

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.FileVisitOption;
import java.nio.file.FileVisitResult;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FragmentDrift {

    static final String FRAGMENT_GLOB_DIR = "ops/research";
    static final Pattern FRAGMENT_NAME = Pattern.compile("fragments-.*\\.md");
    static final Pattern LINE_RE =
            Pattern.compile("^\\s*(?:[-*+]\\s+)?(@[A-Za-z]\\w*)\\s*\\|([^|]*)\\|(.*)$");
    static final Pattern YEAR_RE =
            Pattern.compile("\\b(?:1[89]\\d{2}|20[0-9]{2}|21[0-9]{2})\\b");
    static final Pattern FIGURE_RE = Pattern.compile("\\d+(?:[.,]\\d+)?%?");
    static final Pattern QUOTED_RE = Pattern.compile("\"([^\"]{15,})\"");
    static final Pattern TAG_RE = Pattern.compile("<[^>]+>");
    static final Pattern ENTITY_RE = Pattern.compile("&(#[xX]?[0-9a-fA-F]+;|[a-zA-Z]+;)");
    static final Map<String, String> NAMED_ENTITIES = Map.ofEntries(
            Map.entry("&amp;", "&"), Map.entry("&lt;", "<"), Map.entry("&gt;", ">"),
            Map.entry("&quot;", "\""), Map.entry("&apos;", "'"), Map.entry("&nbsp;", " "),
            Map.entry("&ndash;", "\u2013"), Map.entry("&mdash;", "\u2014"),
            Map.entry("&lsquo;", "\u2018"), Map.entry("&rsquo;", "\u2019"),
            Map.entry("&ldquo;", "\u201C"), Map.entry("&rdquo;", "\u201D"),
            Map.entry("&hellip;", "\u2026"), Map.entry("&times;", "\u00D7"));

    record Row(Path file, int line, String key, List<String> figs,
               String page, String fragment, String raw) {}

    /** NFKD-fold, strip combining marks, lowercase, keep [a-z0-9%\s], collapse whitespace. */
    static String norm(String s) {
        String d = Normalizer.normalize(s, Normalizer.Form.NFKD);
        StringBuilder b = new StringBuilder(d.length());
        d.codePoints().forEach(cp -> {
            if (Character.getType(cp) != Character.NON_SPACING_MARK) b.appendCodePoint(cp);
        });
        return b.toString().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9%\\s]", " ")
                .replaceAll("\\s+", " ").strip();
    }

    /** A decimal printed with a leading zero: `-0.49`, `0.49`. */
    static final Pattern LEADING_ZERO = Pattern.compile("^(-?)0\\.(\\d+)$");

    /**
     * Is the figure present in the haystack? Literal containment, plus the leading-zero-free form
     * journals print: the Hendrix PDF has `SMD = .49 [.31-.67]` where the cycle writes
     * 0.49 (0.31-0.67), and Gu prints `.02` for 0.02. Accepting `.49` for figure 0.49 is a
     * typography normalization, not a widening — the digits must match exactly, the dot must not
     * be the decimal point of a bigger number (`.49` inside `1.49` is rejected), and the sign must
     * match. G0 round 8 (cynic): 20 ledger rows carried figures the source printed without the
     * leading zero, and the gate reported the row's own figures as missing — a warning the cycle
     * cannot fix by editing, because the fragment must stay literal.
     */
    static boolean figurePresent(String fig, String haystack) {
        if (haystack.contains(fig)) return true;
        Matcher m = LEADING_ZERO.matcher(fig);
        if (!m.matches()) return false;
        String bare = m.group(1) + "." + m.group(2);            // "0.49" -> ".49"
        for (int from = 0;;) {
            int k = haystack.indexOf(bare, from);
            if (k < 0) return false;
            char prev = k == 0 ? ' ' : haystack.charAt(k - 1);
            int tail = k + bare.length();
            char next = tail >= haystack.length() ? ' ' : haystack.charAt(tail);
            if (!Character.isDigit(prev) && !Character.isDigit(next)) return true;
            from = k + 1;
        }
    }

    static String unescapeXml(String s) {
        Matcher m = ENTITY_RE.matcher(s);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            String ent = m.group();
            String rep = NAMED_ENTITIES.get(ent);
            if (rep == null && ent.startsWith("&#")) {
                try {
                    if (ent.charAt(2) == 'x' || ent.charAt(2) == 'X') {
                        rep = new String(Character.toChars(
                                Integer.parseInt(ent.substring(3, ent.length() - 1), 16)));
                    } else {
                        rep = new String(Character.toChars(
                                Integer.parseInt(ent.substring(2, ent.length() - 1))));
                    }
                } catch (IllegalArgumentException ignored) {
                    rep = ent; // unknown/broken numeric entity — leave as-is
                }
            }
            m.appendReplacement(out, Matcher.quoteReplacement(rep != null ? rep : ent));
        }
        m.appendTail(out);
        return out.toString();
    }

    static String pdfText(Path pdf) {
        try {
            Process p = new ProcessBuilder("pdftotext", "-q", pdf.toString(), "-").start();
            byte[] raw;
            try (java.io.InputStream is = p.getInputStream()) {
                raw = is.readAllBytes();
            }
            if (!p.waitFor(60, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                return null;
            }
            return p.exitValue() == 0 ? new String(raw, StandardCharsets.UTF_8) : null;
        } catch (IOException e) {
            return null;      // pdftotext missing or IO failure — degrade to unreadable
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /** Faithful text of the held source copy: PDF, or full-text XML/TXT twin. */
    static String sourceText(Path path) {
        String n = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (n.endsWith(".pdf")) return pdfText(path);
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(path);
        } catch (IOException e) {
            return null;
        }
        java.nio.charset.CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE);
        String raw;
        try {
            raw = dec.decode(java.nio.ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            raw = new String(bytes, StandardCharsets.UTF_8);
        }
        if (n.endsWith(".xml")) return unescapeXml(TAG_RE.matcher(raw).replaceAll(" "));
        return raw;
    }

    /** One cached listing + one cached text per source file. */
    static final class SourceIndex {
        final Path root;
        final List<Path> sources = new ArrayList<>();
        final Map<Path, String> textCache = new HashMap<>();

        SourceIndex(Path root) {
            this.root = root;
            if (Files.isDirectory(root)) {
                try (Stream<Path> walk = Files.walk(root, Integer.MAX_VALUE, FileVisitOption.FOLLOW_LINKS)) {
                    walk.filter(p -> {
                        String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                        return n.endsWith(".pdf") || n.endsWith(".xml") || n.endsWith(".txt");
                    }).forEach(sources::add);
                } catch (IOException ignored) {
                    // listing failure degrades to an empty source set (warned in main)
                }
                sources.sort(Comparator.comparing(Path::toString));
            }
        }

        Optional<Path> resolve(String key) {
            String stem = key.replaceFirst("^@+", "").toLowerCase(Locale.ROOT);
            List<Path> cands = sources.stream()
                    .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).contains(stem)
                              || p.getParent().getFileName().toString().toLowerCase(Locale.ROOT).contains(stem))
                    .collect(Collectors.toList());
            if (cands.isEmpty()) {
                cands = sources.stream()
                        .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".fulltext")
                                  && p.getFileName().toString().toLowerCase(Locale.ROOT).contains(stem))
                        .collect(Collectors.toList());
            }
            if (cands.isEmpty()) return Optional.empty();
            // Prefer a full text over an abstract: PDF first, then XML, then TXT.
            Map<String, Integer> rank = Map.of(".pdf", 0, ".xml", 1, ".txt", 2);
            return cands.stream().min(Comparator
                    .comparingInt((Path p) -> rank.getOrDefault(
                            ext(p.getFileName().toString().toLowerCase(Locale.ROOT)), 3))
                    .thenComparingInt(p -> stem(p).length()));
        }

        private static String ext(String name) {
            int i = name.lastIndexOf('.');
            return i < 0 ? "" : name.substring(i);
        }

        private static String stem(Path p) {
            String n = p.getFileName().toString();
            int i = n.lastIndexOf('.');
            return i < 0 ? n : n.substring(0, i);
        }

        String text(Path path) {
            return textCache.computeIfAbsent(path, FragmentDrift::sourceText);
        }
    }

    static List<Row> parseFragments(Path path) throws IOException {
        List<Row> rows = new ArrayList<>();
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            int no = i + 1;
            String line = lines.get(i);
            if (line.isBlank() || line.stripLeading().startsWith("#")) continue;
            Matcher m = LINE_RE.matcher(line);
            if (!m.matches()) continue;
            String key = m.group(1), figsField = m.group(2), rest = m.group(3);
            Matcher q = QUOTED_RE.matcher(rest);
            String fragment = "";
            String pageTail;
            if (q.find()) {
                fragment = q.group(1);
                pageTail = rest.substring(q.end()).replaceFirst("^[| ]+", "");
            } else {
                pageTail = rest.replaceFirst("^[| ]+", "");
            }
            // Figures come from the figures field AND the fragment itself; years are not figures.
            List<String> figs = new ArrayList<>();
            for (Matcher f = FIGURE_RE.matcher(figsField + " " + fragment); f.find();) {
                String tok = f.group();
                if (!YEAR_RE.matcher(tok).matches()) figs.add(tok);
            }
            String raw = line.strip();
            if (raw.length() > 110) raw = raw.substring(0, 110);
            rows.add(new Row(path, no, key, figs, pageTail.strip().isEmpty() ? "-" : pageTail.strip(),
                    fragment, raw));
        }
        return rows;
    }

    /** Advisory near-match hint for a DRIFT verdict: best windowed LCS ratio (capped). */
    static double nearMatchRatio(String frag, String text) {
        final int CAP = 300, STEP = 200;
        String a = frag.length() > CAP ? frag.substring(0, CAP) : frag;
        if (a.isEmpty()) return 0;
        double best = 0;
        for (int i = 0; i < Math.max(1, text.length() - a.length()); i += STEP) {
            String w = text.substring(i, Math.min(text.length(), i + a.length()));
            String b = w.length() > CAP ? w.substring(0, CAP) : w;
            double r = (2.0 * lcs(a, b)) / (a.length() + b.length());
            if (r > best) best = r;
            if (best > 0.999) break;
        }
        return best;
    }

    static int lcs(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        int[] prev = new int[b.length() + 1];
        int[] cur = new int[b.length() + 1];
        for (int i = 1; i <= a.length(); i++) {
            char ca = a.charAt(i - 1);
            for (int j = 1; j <= b.length(); j++) {
                cur[j] = ca == b.charAt(j - 1)
                        ? prev[j - 1] + 1
                        : Math.max(prev[j], cur[j - 1]);
            }
            int[] t = prev; prev = cur; cur = t;
        }
        return prev[b.length()];
    }

    /** Python-style repr of a string list: ['a', 'b']. */
    static String pyList(List<String> items) {
        return items.stream().map(s -> "'" + s + "'")
                .collect(Collectors.joining(", ", "[", "]"));
    }

    public static void main(String[] args) throws Exception {
        boolean strict = false;
        String litDir = "Literature";
        List<Path> files = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--strict" -> strict = true;
                case "--literature" -> litDir = args[++i];
                default -> files.add(Paths.get(args[i]));
            }
        }
        if (files.isEmpty()) {
            try (Stream<Path> s = Files.list(Paths.get(FRAGMENT_GLOB_DIR))) {
                s.filter(p -> FRAGMENT_NAME.matcher(p.getFileName().toString()).matches())
                        .map(Path::toAbsolutePath).sorted().forEach(files::add);
            } catch (IOException ignored) {
                // no ops/research dir -> no ledgers
            }
        }
        if (files.isEmpty()) {
            System.out.println("fragment_drift: no fragment ledgers found — nothing to check");
            System.exit(0);
        }
        SourceIndex src = new SourceIndex(Paths.get(litDir));
        if (src.sources.isEmpty()) {
            System.out.println("fragment_drift: no source files (pdf/xml/txt) under '" + litDir
                    + "' — SOURCE checks degrade to unresolvable");
        }

        List<Row> rows = new ArrayList<>();
        for (Path f : files) {
            if (Files.exists(f)) rows.addAll(parseFragments(f));
            else System.out.println("fragment_drift: missing file " + f);
        }
        if (rows.isEmpty()) {
            System.out.println("fragment_drift: no fragment rows parsed");
            System.exit(0);
        }

        List<String> verdicts = new ArrayList<>();
        int nDrift = 0, nIncong = 0;
        Map<String, Set<String>> pagesSeen = new HashMap<>();
        Map<String, List<String>> pagesSeenOrder = new HashMap<>();

        for (Row r : rows) {
            Optional<Path> pdfOpt = src.resolve(r.key());
            if (pdfOpt.isEmpty()) {
                verdicts.add(r.file() + ":" + r.line() + ": [SOURCE_MISSING] " + r.key()
                        + " — no PDF in " + src.root + "/ (unresolvable, not an accusation)");
                continue;
            }
            Path pdf = pdfOpt.get();
            String text = src.text(pdf);
            if (text == null) {
                verdicts.add(r.file() + ":" + r.line() + ": [SOURCE_UNREADABLE] " + pdf.getFileName()
                        + " — extraction failed/missing; check by hand");
                continue;
            }
            String nFrag = norm(r.fragment()), nText = norm(text);
            if (!nFrag.isEmpty() && !nText.contains(nFrag)) {
                double pct = nearMatchRatio(nFrag, nText) * 100;
                String frag80 = r.fragment().length() > 80 ? r.fragment().substring(0, 80) : r.fragment();
                verdicts.add(r.file() + ":" + r.line() + ": [FRAGMENT_DRIFT] " + r.key()
                        + " — fragment not in source (near-match " + String.format(Locale.ROOT, "%.0f", pct)
                        + "%): \"" + frag80 + "...\"");
                nDrift++;
                continue;
            }
            for (String fig : r.figs()) {
                if (!figurePresent(fig, r.fragment())) {
                    verdicts.add(r.file() + ":" + r.line() + ": [FIGURE_MISMATCH] " + r.key()
                            + " figure " + fig + " not in quoted fragment");
                } else if (!nText.contains(fig.replace(",", ".")) && !figurePresent(fig, text)) {
                    verdicts.add(r.file() + ":" + r.line() + ": [FIGURE_ABSENT] " + r.key()
                            + " figure " + fig + " not found in source text (soft — tables may extract badly)");
                }
            }
            // Congruence: same key + same page/section must not carry different figure sets
            String slot = r.key() + "\u0000" + norm(r.page());
            Set<String> figset = new HashSet<>(r.figs());
            Set<String> seen = pagesSeen.get(slot);
            if (seen != null && !seen.equals(figset)) {
                verdicts.add(r.file() + ":" + r.line() + ": [INCONGRUENCE] " + r.key() + " on \""
                        + r.page() + "\" lists figures " + pyList(sorted(figset))
                        + " but earlier line(s) list " + pyList(pagesSeenOrder.get(slot))
                        + " — same sample, two numbers?");
                nIncong++;
            } else if (seen != null) {
                verdicts.add(r.file() + ":" + r.line() + ": [DUPLICATE] " + r.key() + " on \""
                        + r.page() + "\" repeats an identical figure set — drop one or split the page field");
            }
            pagesSeen.put(slot, figset);
            pagesSeenOrder.put(slot, sorted(figset));
        }

        PrintWriter out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        out.println(verdicts.isEmpty()
                ? "fragment_drift: all parsed fragments verified against sources"
                : String.join("\n", verdicts));
        out.println("fragment_drift: " + rows.size() + " fragment row(s), " + verdicts.size()
                + " finding(s) (" + nDrift + " drift, " + nIncong + " incongruence) — mode "
                + (strict ? "STRICT" : "WARN"));
        if (strict && (nDrift > 0 || nIncong > 0)) System.exit(1);
    }

    static List<String> sorted(Set<String> set) {
        return new ArrayList<>(new TreeSet<>(set));
    }
}
