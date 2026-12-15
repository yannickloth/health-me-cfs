// split_all.java — split part4 chapter files into the canonical content hierarchy (v2).
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: src/main/typst/mecfs/part4-research/split-all.py (port; removed 2026-12-15 under the rule
//   "no Python in the repo unless a blocker makes Java impossible"; no blocker - standard text handling).
//   Why: per chapter `<chapter>.typ` it extracts every claim environment (#limitation, #hypothesis, ...) into
//   `<chapter>/<claim-dirs>/<env>-<label>.typ` with the shared-environments import, and writes the aggregator
//   and its h2/h3/h4 section files, replacing each claim in the prose with a `#include`.
//   Verify: java --source 25 ops/scripts/split_all.java [chapter ...]  (default: the eight part4 chapters the
//   original defaulted to). On an already-split tree the chapter sources are the aggregators; there are no
//   inline claim environments left to extract, so the run is a no-op rewrite of the same files.
//   Read/write: writes under src/main/typst/mecfs/part4-research only.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class split_all {
    static final String BASE = "/home/nicky/code/health-me-cfs/src/main/typst/mecfs/part4-research";
    static final Map<String, String> CLAIM_DIRS = new LinkedHashMap<>();
    static final String CLAIM_ENVS;
    static {
        String[][] d = {{"limitation","limitations"},{"hypothesis","hypotheses"},{"speculation","speculations"},
                {"open-question","open-questions"},{"achievement","achievements"},{"warning","warnings"},
                {"proposal","proposals"},{"observation","observations"},{"prediction","predictions"},
                {"clinical-finding","clinical-findings"},{"requirement","requirements"},
                {"recommendation","recommendations"},{"protocol","protocols"},{"direction","directions"},
                {"model-insight","model-insights"}};
        StringBuilder sb = new StringBuilder();
        for (String[] p : d) { CLAIM_DIRS.put(p[0], p[1]); if (sb.length() > 0) sb.append("|"); sb.append(p[0]); }
        CLAIM_ENVS = sb.toString();
    }

    static String slugify(String text, int maxlen) {
        String s = text.toLowerCase().trim();
        s = s.replaceAll("[^a-z0-9\\s-]", "");
        s = s.replaceAll("[\\s]+", "-").replaceAll("^-+", "").replaceAll("-+$", "");
        if (s.isEmpty()) return "unnamed";
        if (s.length() > maxlen) s = s.substring(0, maxlen).replaceAll("-+$", "");
        return s.isEmpty() ? "unnamed" : s;
    }

    static String isClaimStart(String line) {
        Matcher m = Pattern.compile("^\\s*#(" + CLAIM_ENVS + ")\\s*[(\\[]").matcher(line);
        return m.find() ? m.group(1) : null;
    }

    static int findClaimEnd(List<String> lines, int start) {
        int paren = 0, bracket = 0; boolean found = false;
        int i = start;
        while (i < lines.size()) {
            for (char c : lines.get(i).toCharArray()) {
                if (c == '(') paren++;
                else if (c == ')') paren--;
                else if (c == '[') { bracket++; found = true; }
                else if (c == ']') bracket--;
            }
            if (found && bracket <= 0 && paren <= 0) return i + 1;
            i++;
        }
        return i;
    }

    static String extractLabel(String text) {
        String t = text.trim();
        Matcher m = Pattern.compile("\\]\\s*<\\s*([a-z][-a-z0-9:]*)\\s*>\\s*$", Pattern.MULTILINE).matcher(t);
        if (m.find()) return m.group(1);
        String[] ls = t.split("\n");
        for (int i = ls.length - 1; i >= 0; i--) {
            Matcher m2 = Pattern.compile("\\s*<\\s*([a-z][-a-z0-9:]*)\\s*>\\s*$").matcher(ls[i]);
            if (m2.find()) return m2.group(1);
        }
        return "";
    }

    static String getHeadingLabel(List<String> lines, int idx) {
        if (idx + 1 < lines.size()) {
            Matcher m = Pattern.compile("^\\s*<([a-z][-a-z0-9:]*)>\\s*$").matcher(lines.get(idx + 1));
            if (m.find()) return m.group(1);
        }
        return "";
    }

    record Claim(int start, int end, String env, String text) {}
    record Heading(int idx, int level, String title, String label) {}

    static String[] collectProseAndClaims(List<String> lines, int start, int end, List<Claim> claims) {
        List<String> prose = new ArrayList<>();
        List<Integer> starts = new ArrayList<>();
        for (int p = start; p < end; p++) {
            String l = lines.get(p);
            if (l.trim().isEmpty()) continue;
            Integer cm = null;
            for (Claim c : claims) if (c.start() <= p && p < c.end()) { cm = c.start(); break; }
            if (cm != null) { if (!starts.contains(cm)) starts.add(cm); }
            else prose.add(l);
        }
        String[] out = new String[1 + starts.size()];
        out[0] = String.join("\n", prose);
        for (int i = 0; i < starts.size(); i++) out[1 + i] = String.valueOf(starts.get(i));
        return out;
    }

    static void processChapter(String chapterName) throws IOException {
        Path src = Path.of(BASE, chapterName + ".typ");
        Path chDir = Path.of(BASE, chapterName);
        if (!Files.exists(src)) { System.out.println("  SKIP: " + src + " not found"); return; }
        Files.createDirectories(chDir);
        for (String sd : new LinkedHashSet<>(CLAIM_DIRS.values())) Files.createDirectories(chDir.resolve(sd));
        String content = Files.readString(src, StandardCharsets.UTF_8);
        List<String> lines = new ArrayList<>(Arrays.asList(content.split("\n", -1)));
        List<Claim> claims = new ArrayList<>();
        int i = 0;
        while (i < lines.size()) {
            String et = isClaimStart(lines.get(i));
            if (et != null) {
                int end = findClaimEnd(lines, i);
                String ct = String.join("\n", lines.subList(i, end));
                claims.add(new Claim(i, end, et, ct));
                i = end;
            } else i++;
        }
        Map<Integer, String> claimInfo = new HashMap<>();
        for (Claim c : claims) {
            String label = extractLabel(c.text());
            String subdir = CLAIM_DIRS.getOrDefault(c.env(), "claims");
            Path claimDir = chDir.resolve(subdir);
            Matcher tm = Pattern.compile("title:\\s*\\[([^\\]]*)\\]").matcher(c.text());
            String title = tm.find() ? tm.group(1) : "";
            if (title.length() > 40) title = title.substring(0, 40);
            String fn = !label.isEmpty() ? c.env() + "-" + label + ".typ" : c.env() + "-" + slugify(title, 50) + ".typ";
            Path fpath = claimDir.resolve(fn);
            int ctr = 1;
            while (Files.exists(fpath)) { fpath = claimDir.resolve(fn.substring(0, fn.length() - 4) + "-" + ctr + ".typ"); ctr++; }
            Files.writeString(fpath, "#import \"../../../../shared/environments.typ\": *\n\n" + c.text() + "\n", StandardCharsets.UTF_8);
            claimInfo.put(c.start(), fpath.toString());
            for (int x = c.start(); x < c.end(); x++) lines.set(x, "");
        }
        List<Heading> headings = new ArrayList<>();
        for (int x = 0; x < lines.size(); x++) {
            Matcher m = Pattern.compile("^(={1,4})\\s+(.+?)\\s*$").matcher(lines.get(x));
            if (m.find()) headings.add(new Heading(x, m.group(1).length(), m.group(2).trim(), getHeadingLabel(lines, x)));
        }
        if (headings.isEmpty()) { System.out.println("  No headings in " + chapterName); return; }
        Heading ch = headings.get(0);
        int chIdx = ch.idx(), chLevel = ch.level();
        java.util.function.BiFunction<Integer, Integer, Integer> nextHeading = (idx, level) -> {
            for (Heading h : headings) if (h.idx() > idx && h.level() <= level) return h.idx();
            return lines.size();
        };
        List<Object[]> h2 = new ArrayList<>();
        for (Heading h : headings) {
            if (h.level() != 2) continue;
            int end = nextHeading.apply(h.idx(), 2);
            List<Object[]> h3 = new ArrayList<>();
            for (Heading j : headings) {
                if (j.level() != 3 || j.idx() <= h.idx() || j.idx() >= end) continue;
                int jend = nextHeading.apply(j.idx(), 3);
                List<Heading> h4 = new ArrayList<>();
                for (Heading k : headings) {
                    if (k.level() != 4 || k.idx() <= j.idx() || k.idx() >= jend) continue;
                    h4.add(k);
                }
                h3.add(new Object[]{j.idx(), jend, j.title(), j.label(), h4});
            }
            h2.add(new Object[]{h.idx(), end, h.title(), h.label(), h3});
        }
        int introEnd = h2.isEmpty() ? lines.size() : (int) h2.get(0)[0];
        int introStart = chIdx + 1 + (!ch.label().isEmpty() ? 1 : 0);
        String[] introRes = collectProseAndClaims(lines, introStart, introEnd, claims);
        boolean isCh30 = chapterName.contains("ch30-clinical-trials");
        List<String> agg = new ArrayList<>();
        agg.add("#import \"../../shared/environments.typ\": *"); agg.add("");
        agg.add(lines.get(chIdx));
        if (!ch.label().isEmpty()) agg.add("<" + ch.label() + ">");
        agg.add("");
        if (!introRes[0].isEmpty()) for (String l : introRes[0].split("\n", -1)) agg.add(l);
        if (!introRes[0].isEmpty()) agg.add("");
        for (Object[] sec : h2) {
            int idx = (int) sec[0], endIdx = (int) sec[1];
            String title = (String) sec[2], label = (String) sec[3];
            @SuppressWarnings("unchecked") List<Object[]> h3s = (List<Object[]>) sec[4];
            String secSlug = slugify(title, 30);
            Path secDir = chDir.resolve(secSlug);
            Files.createDirectories(secDir);
            int proStart = idx + 1 + (!label.isEmpty() ? 1 : 0);
            int h3Start = h3s.isEmpty() ? endIdx : (int) h3s.get(0)[0];
            String[] pres = collectProseAndClaims(lines, proStart, h3Start, claims);
            List<String> secOut = new ArrayList<>();
            secOut.add("#import \"../../../shared/environments.typ\": *"); secOut.add("");
            secOut.add(lines.get(idx));
            if (!label.isEmpty()) secOut.add("<" + label + ">");
            secOut.add("");
            for (int z = 1; z < pres.length; z++) {
                int cs = Integer.parseInt(pres[z]);
                if (claimInfo.containsKey(cs)) secOut.add("#include \"" + Path.of(secDir.toString()).relativize(Path.of(claimInfo.get(cs))).toString().replace('\\', '/') + "\"");
            }
            if (!pres[0].isEmpty()) for (String l : pres[0].split("\n", -1)) secOut.add(l);
            if (!pres[0].isEmpty()) secOut.add("");
            for (Object[] s3 : h3s) {
                int jdx = (int) s3[0], jend = (int) s3[1];
                String jtitle = (String) s3[2], jlabel = (String) s3[3];
                @SuppressWarnings("unchecked") List<Heading> h4s = (List<Heading>) s3[4];
                String h3Slug = slugify(jtitle, 30);
                Path h3Dir = secDir.resolve(h3Slug);
                Files.createDirectories(h3Dir);
                int h3ProStart = jdx + 1 + (!jlabel.isEmpty() ? 1 : 0);
                int h4Start = h4s.isEmpty() ? jend : h4s.get(0).idx();
                String[] h3res = collectProseAndClaims(lines, h3ProStart, h4Start, claims);
                List<String> h3Out = new ArrayList<>();
                h3Out.add("#import \"../../../../shared/environments.typ\": *"); h3Out.add("");
                h3Out.add(lines.get(jdx));
                if (!jlabel.isEmpty()) h3Out.add("<" + jlabel + ">");
                h3Out.add("");
                for (int z = 1; z < h3res.length; z++) {
                    int cs = Integer.parseInt(h3res[z]);
                    if (claimInfo.containsKey(cs)) h3Out.add("#include \"" + h3Dir.relativize(Path.of(claimInfo.get(cs))).toString().replace('\\', '/') + "\"");
                }
                if (!h3res[0].isEmpty()) for (String l : h3res[0].split("\n", -1)) h3Out.add(l);
                if (!h3res[0].isEmpty()) h3Out.add("");
                for (Heading k : h4s) {
                    String ktitle = k.title(), klabel = k.label();
                    String h4Slug = slugify(ktitle, 30);
                    Path h4Dir = h3Dir.resolve(h4Slug);
                    Files.createDirectories(h4Dir);
                    int h4ProStart = k.idx() + 1 + (!klabel.isEmpty() ? 1 : 0);
                    String[] h4res = collectProseAndClaims(lines, h4ProStart, nextHeading.apply(k.idx(), 4), claims);
                    List<String> h4Out = new ArrayList<>();
                    h4Out.add("#import \"../../../../../../shared/environments.typ\": *"); h4Out.add("");
                    h4Out.add(lines.get(k.idx()));
                    if (!klabel.isEmpty()) h4Out.add("<" + klabel + ">");
                    h4Out.add("");
                    for (int z = 1; z < h4res.length; z++) {
                        int cs = Integer.parseInt(h4res[z]);
                        if (claimInfo.containsKey(cs)) h4Out.add("#include \"" + h4Dir.relativize(Path.of(claimInfo.get(cs))).toString().replace('\\', '/') + "\"");
                    }
                    if (!h4res[0].isEmpty()) for (String l : h4res[0].split("\n", -1)) h4Out.add(l);
                    h4Out.add("");
                    Files.writeString(h4Dir.resolve(h4Slug + ".typ"), String.join("\n", h4Out) + "\n", StandardCharsets.UTF_8);
                    h3Out.add("#include \"./" + h4Slug + "/" + h4Slug + ".typ\"");
                }
                h3Out.add("");
                Files.writeString(h3Dir.resolve(h3Slug + ".typ"), String.join("\n", h3Out) + "\n", StandardCharsets.UTF_8);
                secOut.add("#include \"./" + h3Slug + "/" + h3Slug + ".typ\"");
            }
            secOut.add("");
            Files.writeString(secDir.resolve(secSlug + ".typ"), String.join("\n", secOut) + "\n", StandardCharsets.UTF_8);
            agg.add("#include \"./" + secSlug + "/" + secSlug + ".typ\"");
        }
        if (isCh30 && content.contains("negative-trials.typ")) {
            agg.add(""); agg.add("#include \"negative-trials.typ\"");
            System.out.println("  (preserved negative-trials.typ include)");
        }
        agg.add("");
        Files.writeString(chDir.resolve(chapterName + ".typ"), String.join("\n", agg) + "\n", StandardCharsets.UTF_8);
        int h2c = h2.size(), h3c = 0, h4c = 0;
        for (Object[] sec : h2) {
            @SuppressWarnings("unchecked") List<Object[]> h3s = (List<Object[]>) sec[4];
            h3c += h3s.size();
            for (Object[] s3 : h3s) h4c += ((List<?>) s3[4]).size();
        }
        System.out.println("  " + chapterName + ": " + h2c + "h2/" + h3c + "h3/" + h4c + "h4, " + claims.size() + " claims");
    }

    public static void main(String[] args) throws IOException {
        String[] chapters = args.length > 0 ? args : new String[]{
                "ch29-biomarker-research", "ch30-clinical-trials", "ch31-mechanistic-studies",
                "ch32-epidemiology-outcomes", "ch33-controversies", "ch34-translational-findings",
                "ch35-research-infrastructure", "ch36-proposed-studies"};
        for (String ch : chapters) {
            System.out.println("Processing " + ch + "...");
            processChapter(ch);
        }
    }
}
