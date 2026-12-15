// rechallenge_entry_audit.java — rechallenge-token entry audit for the sec-12 pharmacodiagnostic compendium.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/rechallenge_entry_audit.py (port; same two detection channels, baseline, exit code).
//   Why: a content-addressed string replace applied by line-order instead of by entry landed one drug's
//     rechallenge screen under another drug's heading (batch v14). This is a regression tripwire.
//   Verify:
//     java --source 25 ops/scripts/rechallenge_entry_audit.java
//   Expected: "RechallengeEntryAudit: PASS (...)" exit 0; "FAIL" with one line per finding, exit 1.
//   Semantics: exact entry-name tokens (case-insensitive through the alias map) and multi-word entry names
//     as case-insensitive substrings of `Rechallenge:` / `Rechallenge detail:` clauses. Any hit outside that
//     entry's baseline fails. See the original docstring for the known detection blind spots.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class rechallenge_entry_audit {
    static final Path COMPENDIUM = Path.of(
            "src/main/typst/mecfs/part3-treatment/ch25-mechanistic-cascade-tracing/",
            "sec-12-medication-reference-drug-indexed-pharmacodiagnostic-compendium/",
            "sec-12-medication-reference-drug-indexed-pharmacodiagnostic-compendium.typ");

    static final Map<String, String> ALIASES = new LinkedHashMap<>();

    static {
        ALIASES.put("CoQ10", "Coenzyme Q10");
        ALIASES.put("MitoQ", "MitoQ");
        ALIASES.put("NMN", "NMN / NR");
        ALIASES.put("NR", "NMN / NR");
        ALIASES.put("NMN/NR", "NMN / NR");
        ALIASES.put("Celecoxib", "Celecoxib / Etoricoxib");
        ALIASES.put("Etoricoxib", "Celecoxib / Etoricoxib");
        ALIASES.put("Aspirin", "Aspirin / NSAIDs");
        ALIASES.put("NSAIDs", "Aspirin / NSAIDs");
        ALIASES.put("NADH", "NADH");
        ALIASES.put("NAC", "NAC");
        ALIASES.put("LDN", null);
    }

    static final Map<String, Set<String>> BASELINE = new LinkedHashMap<>();

    static Set<String> setOf(String... values) {
        return new LinkedHashSet<>(Arrays.asList(values));
    }

    static {
        BASELINE.put("ALA", setOf());
        BASELINE.put("Coenzyme Q10", setOf("Warfarin"));
        BASELINE.put("Creatine", setOf());
        BASELINE.put("D-Ribose", setOf());
        BASELINE.put("L-Carnitine", setOf("NAC", "Warfarin"));
        BASELINE.put("MitoQ", setOf("CoQ10", "Warfarin"));
        BASELINE.put("NAC", setOf("Vitamin C + NAC", "Vitamin C"));
        BASELINE.put("NADH", setOf("CoQ10", "Coenzyme Q10", "NAC", "Warfarin"));
        BASELINE.put("Niacin", setOf("Aspirin / NSAIDs"));
        BASELINE.put("NMN / NR", setOf("Quercetin"));
        BASELINE.put("Omega-3", setOf("Aspirin / NSAIDs"));
        BASELINE.put("Pentoxifylline", setOf());
        BASELINE.put("Pregnenolone", setOf("LDN"));
        BASELINE.put("Pyridostigmine", setOf());
        BASELINE.put("SkQ1", setOf("NMN", "MitoQ", "NMN / NR", "Warfarin"));
        BASELINE.put("Vitamin C + NAC", setOf("NAC", "Iron"));
    }

    static final Set<String> ORDINARY_WORDS = setOf("same", "iron", "zinc", "pacing", "get", "selenium", "pea");

    static final Map<String, String> ALIAS_BY_LOWER = new LinkedHashMap<>();

    static {
        for (var e : ALIASES.entrySet()) {
            if (e.getValue() != null) ALIAS_BY_LOWER.put(e.getKey().toLowerCase(Locale.ROOT), e.getValue());
        }
    }

    static final Pattern CLAUSE = Pattern.compile("Rechallenge(?: detail)?:\\*\\s*([^\\]]*)",
            Pattern.UNICODE_CHARACTER_CLASS);
    static final Pattern TOKEN = Pattern.compile("\\b([A-Za-z][A-Za-z0-9+/-]{1,40})\\b",
            Pattern.UNICODE_CHARACTER_CLASS);

    static boolean pySpace(int cp) {
        return Character.isWhitespace(cp) || Character.isSpaceChar(cp) || cp == 0x85;
    }

    static String pyStrip(String s) {
        int start = 0, end = s.length();
        while (start < end) {
            int cp = s.codePointAt(start);
            if (!pySpace(cp)) break;
            start += Character.charCount(cp);
        }
        while (end > start) {
            int cp = s.codePointBefore(end);
            if (!pySpace(cp)) break;
            end -= Character.charCount(cp);
        }
        return s.substring(start, end);
    }

    static String pyRstripSlash(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '/') end--;
        return s.substring(0, end);
    }

    static String entry_name(String heading) {
        String h = heading.replaceFirst("^=+\\s*", "");
        h = pyStrip(h);
        int paren = h.indexOf('(');
        if (paren >= 0) h = h.substring(0, paren);
        return pyStrip(pyRstripSlash(pyStrip(h)));
    }

    static String canon(String token, Set<String> allNames) {
        String t = pyStrip(token).toLowerCase(Locale.ROOT);
        if (ALIAS_BY_LOWER.containsKey(t)) {
            String target = ALIAS_BY_LOWER.get(t);
            if (allNames.contains(target)) return target;
        }
        for (String name : allNames) {
            if (t.equals(name.toLowerCase(Locale.ROOT))) return name;
        }
        return null;
    }

    static boolean pyIsLower(String s) {
        boolean hasLower = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 'A' && c <= 'Z') return false;
            if (c >= 'a' && c <= 'z') hasLower = true;
        }
        return hasLower;
    }

    static String pyRepr(String s) {
        char quote = '\'';
        if (s.indexOf('\'') >= 0 && s.indexOf('"') < 0) quote = '"';
        StringBuilder sb = new StringBuilder();
        sb.append(quote);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') sb.append("\\\\");
            else if (c == quote) sb.append('\\').append(quote);
            else if (c == '\n') sb.append("\\n");
            else if (c == '\r') sb.append("\\r");
            else if (c == '\t') sb.append("\\t");
            else if (c == '\b') sb.append("\\b");
            else if (c == '\f') sb.append("\\f");
            else if (c < 0x20 || c == 0x7f) sb.append(String.format("\\x%02x", (int) c));
            else sb.append(c);
        }
        sb.append(quote);
        return sb.toString();
    }

    static String pyListRepr(Collection<String> values) {
        List<String> parts = new ArrayList<>();
        for (String v : values) parts.add(pyRepr(v));
        return "[" + String.join(", ", parts) + "]";
    }

    public static void main(String[] args) throws Exception {
        String text = new String(Files.readAllBytes(COMPENDIUM), StandardCharsets.UTF_8)
                .replace("\r\n", "\n").replace("\r", "\n");
        String[] lines = text.split("\n", -1);
        Set<String> allNames = new LinkedHashSet<>();
        for (String l : lines) {
            if (l.startsWith("=== ") || l.startsWith("== ")) allNames.add(entry_name(l));
        }
        String entry = "?";
        List<String> findings = new ArrayList<>();
        int audited = 0;
        int skipped = 0;
        for (int i = 1; i <= lines.length; i++) {
            String line = lines[i - 1];
            if (line.startsWith("=== ") || line.startsWith("== ")) {
                entry = entry_name(line);
                continue;
            }
            List<String> clauses = new ArrayList<>();
            Matcher cm = CLAUSE.matcher(line);
            while (cm.find()) clauses.add(cm.group(1));
            if (clauses.isEmpty()) continue;
            if (!BASELINE.containsKey(entry)) {
                skipped += 1;
                continue;
            }
            audited += 1;
            Set<String> allowed = BASELINE.get(entry);
            Set<String> foreign = new TreeSet<>();
            Set<String> multiword = new LinkedHashSet<>();
            for (String n : allNames) {
                if (n.contains(" ") && !n.equals(entry) && !entry.contains(n)) multiword.add(n);
            }
            for (String clause : clauses) {
                String low = clause.toLowerCase(Locale.ROOT);
                for (String name : multiword) {
                    if (low.contains(name.toLowerCase(Locale.ROOT)) && !allowed.contains(name)) {
                        foreign.add(name);
                    }
                }
                Matcher tm = TOKEN.matcher(clause);
                while (tm.find()) {
                    String tok = tm.group(1);
                    if (pyIsLower(tok) && ORDINARY_WORDS.contains(tok.toLowerCase(Locale.ROOT))) continue;
                    String name = canon(tok, allNames);
                    if (name == null || name.equals(entry)) continue;
                    if (allowed.contains(name) || allowed.contains(tok)) continue;
                    foreign.add(name);
                }
            }
            if (!foreign.isEmpty()) {
                findings.add("line " + i + ": entry '" + entry + "' rechallenge names: "
                        + pyListRepr(foreign));
            }
        }
        if (!findings.isEmpty()) {
            System.out.println("RechallengeEntryAudit: FAIL");
            for (String f : findings) System.out.println("  " + f);
            System.exit(1);
        }
        System.out.println("RechallengeEntryAudit: PASS (" + audited + " rechallenge lines audited, "
                + skipped + " skipped — entries without a baseline; foreign-name "
                + "tripwire + baseline regression check, see docstring)");
    }
}
