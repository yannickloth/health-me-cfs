// fidelity_audit.java — mechanical fidelity audit of translated Quarto blog posts.
//
// Port of ops/scripts/fidelity_audit.py to Java 25 single-file launcher form.
// Same CLI flags, outputs, exit codes, regexes and semantics.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces / extends: ops/scripts/fidelity_audit.py (Python; ported to Java 25).
//   Why: no Python in the repo unless a hard blocker makes Java impossible.
//   Verify:
//     java ops/scripts/fidelity_audit.java --only '*sleep-hangover*'
//   Semantics:
//     Warnings only, read-only except --fix-numbers; --strict exits 1 on findings.

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class fidelity_audit {
    static final int PYFLAGS = Pattern.UNICODE_CHARACTER_CLASS;
    static final int PYI = Pattern.UNICODE_CHARACTER_CLASS | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    static final int PYIS = PYI | Pattern.DOTALL;
    static final int PYM = PYFLAGS | Pattern.MULTILINE;
    static final int PYMI = PYI | Pattern.MULTILINE;
    static final int PYMD = PYM | Pattern.DOTALL;

    static final Path REPO_ROOT = repoRoot();
    static final Path QUARTO = REPO_ROOT.resolve("src").resolve("main").resolve("quarto");
    static final Path EN_POSTS = QUARTO.resolve("en").resolve("blog").resolve("posts");

    static final String DOC = "Mechanical fidelity audit of translated Quarto blog posts.\n\n"
        + "New capability — no fidelity audit tool existed before this script. It is the\n"
        + "cheap first stage of translation review: it finds the objectively checkable\n"
        + "defects (dropped numbers, lost citations, untranslated English, language\n"
        + "register leakage, glossary-term drift) so the expensive semantic review\n"
        + "(`warrant-officer`, one post at a time) only has reasoning left to do.";

    static Path repoRoot() {
        try {
            String cmd = System.getProperty("sun.java.command", "");
            String first = cmd.split("\\s+")[0];
            if (!first.isEmpty()) {
                Path p = Paths.get(first).toAbsolutePath();
                if (Files.isRegularFile(p)) return p.getParent().getParent().getParent();
            }
        } catch (Exception ignored) {
        }
        return Paths.get("").toAbsolutePath();
    }

    // -----------------------------------------------------------------------
    // Python-compatible helpers
    // -----------------------------------------------------------------------

    static String cpSlice(String s, int from, int to) {
        int total = s.codePointCount(0, s.length());
        int a = Math.max(0, Math.min(total, from));
        int b = Math.max(a, Math.min(total, to));
        return s.substring(s.offsetByCodePoints(0, a), s.offsetByCodePoints(0, b));
    }

    static boolean isPySpace(int cp) {
        return Character.isWhitespace(cp) || Character.isSpaceChar(cp);
    }

    static String pyStrip(String s) {
        int start = 0, end = s.length();
        while (start < end) {
            int cp = s.codePointAt(start);
            if (!isPySpace(cp)) break;
            start += Character.charCount(cp);
        }
        while (end > start) {
            int cp = s.codePointBefore(end);
            if (!isPySpace(cp)) break;
            end -= Character.charCount(cp);
        }
        return s.substring(start, end);
    }

    static String pyLstrip(String s) {
        int start = 0;
        while (start < s.length()) {
            int cp = s.codePointAt(start);
            if (!isPySpace(cp)) break;
            start += Character.charCount(cp);
        }
        return s.substring(start);
    }

    static List<String> pySplitWords(String s) {
        List<String> out = new ArrayList<>();
        int i = 0, n = s.length();
        while (i < n) {
            int cp = s.codePointAt(i);
            if (isPySpace(cp)) { i += Character.charCount(cp); continue; }
            int start = i;
            while (i < n) {
                cp = s.codePointAt(i);
                if (isPySpace(cp)) break;
                i += Character.charCount(cp);
            }
            out.add(s.substring(start, i));
        }
        return out;
    }

    static List<String> splitLines(String s) {
        List<String> out = new ArrayList<>();
        int i = 0, n = s.length(), start = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '\n' || c == '\r' || c == '\u000b' || c == '\u000c'
                || c == '\u0085' || c == '\u2028' || c == '\u2029') {
                out.add(s.substring(start, i));
                if (c == '\r' && i + 1 < n && s.charAt(i + 1) == '\n') i++;
                i++;
                start = i;
            } else i++;
        }
        if (start < n) out.add(s.substring(start));
        return out;
    }

    static String pyLower(String s) { return s.toLowerCase(Locale.ROOT); }
    static String pyUpper(String s) { return s.toUpperCase(Locale.ROOT); }

    static String pyReprStr(String s) {
        char quote = '\'';
        boolean hasSingle = s.indexOf('\'') >= 0;
        boolean hasDouble = s.indexOf('"') >= 0;
        if (hasSingle && !hasDouble) quote = '"';
        StringBuilder sb = new StringBuilder();
        sb.append(quote);
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == '\\') sb.append("\\\\");
            else if (cp == quote) sb.append('\\').append((char) cp);
            else if (cp == '\n') sb.append("\\n");
            else if (cp == '\r') sb.append("\\r");
            else if (cp == '\t') sb.append("\\t");
            else if (cp == '\b') sb.append("\\b");
            else if (cp == '\f') sb.append("\\f");
            else if (cp < 0x20 || cp == 0x7f) sb.append(String.format("\\x%02x", cp));
            else {
                int type = Character.getType(cp);
                if (type == Character.CONTROL || type == Character.SURROGATE || type == Character.UNASSIGNED) {
                    if (cp <= 0xffff) sb.append(String.format("\\u%04x", cp));
                    else sb.append(String.format("\\U%08x", cp));
                } else sb.appendCodePoint(cp);
            }
        }
        sb.append(quote);
        return sb.toString();
    }

    static String pyRepr(Object o) {
        if (o == null) return "None";
        if (o instanceof String s) return pyReprStr(s);
        if (o instanceof Boolean b) return b ? "True" : "False";
        if (o instanceof Number n) return n.toString();
        if (o instanceof List<?> l) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(pyRepr(l.get(i)));
            }
            return sb.append("]").toString();
        }
        if (o instanceof Map<?, ?> m) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!first) sb.append(", ");
                first = false;
                sb.append(pyRepr(e.getKey())).append(": ").append(pyRepr(e.getValue()));
            }
            return sb.append("}").toString();
        }
        return String.valueOf(o);
    }

    static String replaceWithFunction(Pattern p, String text, Function<Matcher, String> fn) {
        Matcher m = p.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(fn.apply(m)));
        m.appendTail(sb);
        return sb.toString();
    }

    static String countStr(int n) { return String.valueOf(n); }

    // -----------------------------------------------------------------------
    // Minimal JSON serialiser (indent=1, ensure_ascii=True for report output)
    // -----------------------------------------------------------------------

    static String jsonString(String s, boolean ensureAscii) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            switch (cp) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (cp < 0x20) sb.append(String.format("\\u%04x", cp));
                    else if (ensureAscii && cp > 0x7f) {
                        if (cp <= 0xffff) sb.append(String.format("\\u%04x", cp));
                        else {
                            char[] pair = Character.toChars(cp);
                            sb.append(String.format("\\u%04x\\u%04x", (int) pair[0], (int) pair[1]));
                        }
                    } else sb.appendCodePoint(cp);
                }
            }
        }
        return sb.append('"').toString();
    }

    static String jsonDumps(Object v, boolean ensureAscii, int indent) {
        StringBuilder sb = new StringBuilder();
        writeJson(sb, v, ensureAscii, indent, 0);
        return sb.toString();
    }

    static void writeJson(StringBuilder sb, Object v, boolean ensureAscii, int indent, int level) {
        if (v == null) { sb.append("null"); return; }
        if (v instanceof String s) { sb.append(jsonString(s, ensureAscii)); return; }
        if (v instanceof Boolean b) { sb.append(b ? "true" : "false"); return; }
        if (v instanceof Double d) {
            BigDecimal bd = BigDecimal.valueOf(d);
            String s = bd.toPlainString();
            if (!s.contains(".") && !s.contains("E")) s = s + ".0";
            sb.append(s);
            return;
        }
        if (v instanceof Float f) { sb.append(f.toString()); return; }
        if (v instanceof Number n) { sb.append(n.toString()); return; }
        if (v instanceof List<?> l) {
            if (l.isEmpty()) { sb.append("[]"); return; }
            sb.append('[');
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append('\n');
                indentTo(sb, indent, level + 1);
                writeJson(sb, l.get(i), ensureAscii, indent, level + 1);
            }
            sb.append('\n');
            indentTo(sb, indent, level);
            sb.append(']');
            return;
        }
        if (v instanceof Map<?, ?> m) {
            if (m.isEmpty()) { sb.append("{}"); return; }
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!first) sb.append(',');
                first = false;
                sb.append('\n');
                indentTo(sb, indent, level + 1);
                sb.append(jsonString(String.valueOf(e.getKey()), ensureAscii));
                sb.append(": ");
                writeJson(sb, e.getValue(), ensureAscii, indent, level + 1);
            }
            sb.append('\n');
            indentTo(sb, indent, level);
            sb.append('}');
            return;
        }
        sb.append(jsonString(String.valueOf(v), ensureAscii));
    }

    static void indentTo(StringBuilder sb, int indent, int level) {
        for (int i = 0; i < indent * level; i++) sb.append(' ');
    }

    // -----------------------------------------------------------------------
    // Target-language configuration
    // -----------------------------------------------------------------------

    static Map<String, List<String>> EN_ONLY_WORDS = new LinkedHashMap<>();
    static {
        EN_ONLY_WORDS.put("es", splitWordsString(
            "the and with from that these those their there they been being had "
            + "not your all will would should could may might must about after before "
            + "between during under over into upon than when where which while what how why "
            + "who whose such only also very just like other every both own many much more "
            + "most less least been being out off yet still well our its his "
            + "part life set system information run high low new old day "
            + "time year week month night sleep brain body pain doctor patient drug dose "
            + "effect blood heart cell energy fatigue exercise treatment study research "
            + "symptom diagnosis disease condition therapy when these those people make "
            + "takes gets give know need seen used shown found based given taken"));
        EN_ONLY_WORDS.put("pt", splitWordsString(
            "the and with from that these those their there they been being had "
            + "not your all will would should could may might must about after before "
            + "between during under over into upon than when where which while what how why "
            + "who whose such only very just other every both own many much most less least "
            + "out off yet still well his were set system information test run "
            + "high low new old day time year week month night sleep brain body pain "
            + "doctor patient drug effect blood heart cell energy fatigue exercise "
            + "treatment study research symptom diagnosis disease condition therapy people "
            + "make takes gets give know need seen used shown found based given taken"));
    }

    static List<String> splitWordsString(String s) {
        List<String> out = new ArrayList<>();
        for (String p : s.split("\\s+")) if (!p.isEmpty()) out.add(p);
        return out;
    }

    record Triple(String a, String b, String c) {}
    record Pair(String a, String b) {}

    static final Map<String, List<Triple>> FALSE_FRIENDS = new LinkedHashMap<>();
    static {
        List<Triple> es = new ArrayList<>();
        es.add(new Triple("\\bactually\\b", "\\bactualmente\\b", "ES 'actualmente' = 'currently', not 'actually'"));
        es.add(new Triple("\\beventually\\b", "\\beventualmente\\b", "ES 'eventualmente' = 'possibly', not 'eventually'"));
        es.add(new Triple("\\bembarrassed\\b", "\\bembarazada\\b", "ES 'embarazada' = 'pregnant'"));
        es.add(new Triple("\\bassist(?:ed|ing|s)?\\b", "\\basist(?:e|ir|iendo|ido)\\b", "ES 'asistir' = 'to attend'"));
        es.add(new Triple("\\bconstipat(?:ed|ion)\\b", "\\bconstipad[oa]\\b", "ES/PT 'constipado' check target idiom"));
        es.add(new Triple("\\bintoxicated\\b", "\\bintoxicad[oa]\\b", "EN 'intoxicated' = drunk; ES 'intoxicado' = poisoned"));
        es.add(new Triple("\\bmasking\\b", "\\bmascar\\b", "ES 'mascar' = to chew; masking = 'enmascarar'"));
        es.add(new Triple("\\bpriming\\b", "\\bpreparad[oa]\\b", "ES 'priming' (pharmacology) = 'cebado', not 'preparado'"));
        es.add(new Triple("\\bflavou?rs?\\b", "\\bsabores?\\b", "ES 'sabor' = taste; 'flavour' (variety) = 'tipo/variante'"));
        es.add(new Triple("\\ballostatic\\b", "\\balloster", "double-l 'alloster…' is not Spanish: allostatic = 'alostático', allosteric = 'alostérico'"));
        es.add(new Triple("\\benvelope\\b", "sobre energético|\\bdel sobre\\b|\\bel sobre\\b", "energy envelope = 'envolvente (energética)', not 'sobre'"));
        es.add(new Triple("\\bhangover\\b", "efecto secundario", "hangover = 'resaca', not 'efecto secundario'"));
        es.add(new Triple("tipping point", "punto de partida", "tipping point = 'punto de inflexión'; 'punto de partida' = starting point (inverts the claim)"));
        es.add(new Triple("\\bbaseline\\b", "punto de partida", "baseline (measurement) = 'línea base'"));
        es.add(new Triple("\\bcompounds\\b", "compit[ei]\\b", "'X compounds Y' = X worsens Y ('agrava'), not 'compite' (competes)"));
        es.add(new Triple("disinhibition", "disinhibici", "'disinhibición' is not a Spanish word: 'desinhibición'"));
        es.add(new Triple("\\ballopregnanolone\\b", "allopregnanolona", "transliteration drops one l: 'alopregnanolona'"));
        FALSE_FRIENDS.put("es", es);

        List<Triple> pt = new ArrayList<>();
        pt.add(new Triple("\\bactually\\b", "\\batualmente\\b", "PT 'atualmente' = 'currently', not 'actually'"));
        pt.add(new Triple("\\beventually\\b", "\\beventualmente\\b", "PT 'eventualmente' = 'occasionally', not 'eventually'"));
        pt.add(new Triple("\\boffice\\b", "\\boficina\\b", "PT 'oficina' = workshop, not office"));
        pt.add(new Triple("\\bembarrassed\\b", "\\bembaraçad[oa]\\b", "PT 'embaraçado' is acceptable; verify context"));
        pt.add(new Triple("\\bassist(?:ed|ing|s)?\\b", "\\bassist(?:e|iu|indo|ido)\\b", "PT 'assistir' = to watch/attend"));
        pt.add(new Triple("\\bconstipat(?:ed|ion)\\b", "\\bconstipad[oa]\\b", "PT 'constipado' = a cold, not constipation"));
        pt.add(new Triple("\\bsoap\\b", "\\bsopa\\b", "PT 'sopa' = soap; EN soup is 'sopa' too, check sense"));
        pt.add(new Triple("\\bflavou?rs?\\b", "\\bsabores?\\b", "PT 'sabor' = taste; 'flavour' (variety) = 'tipo'"));
        pt.add(new Triple("\\bpriming\\b", "\\bpreparo\\b", "PT 'priming' (pharmacology) = 'cebamento', not 'preparo'"));
        pt.add(new Triple("\\bprovable\\b", "\\bprovável\\b", "PT 'provável' = probable; provable = 'demonstrável'"));
        pt.add(new Triple("\\ballostatic\\b", "\\balloster", "double-l 'alloster…' is not Portuguese: allostatic = 'alostático', allosteric = 'alostérico'"));
        pt.add(new Triple("tipping point", "ponto de queda|ponto de partida", "tipping point = 'ponto de viragem' (pt-PT)"));
        pt.add(new Triple("\\bflushing\\b", "arrepiament", "flushing = 'rubor', not 'arrepiamento' (goosebumps)"));
        pt.add(new Triple("tipping point|turning point|flip", "virada", "pt-PT uses 'viragem'; 'virada' is Brazilian"));
        FALSE_FRIENDS.put("pt", pt);
    }

    static final Map<String, List<Pair>> REGISTER = new LinkedHashMap<>();
    static {
        List<Pair> es = new ArrayList<>();
        es.add(new Pair("\\bcomputadora\\b", "LatAm for 'ordenador'"));
        es.add(new Pair("\\bcarro\\b", "LatAm for 'coche'"));
        es.add(new Pair("\\b(?:el|un|tu|su|este|ese)\\s+celular\\b", "'el celular' = LatAm phone; Spain uses 'móvil' (adjective 'cuerpo celular' is fine)"));
        es.add(new Pair("\\bmanejar\\b", "LatAm for 'conducir'"));
        es.add(new Pair("\\bahorita\\b", "LatAm diminutive"));
        es.add(new Pair("\\bustedes\\b", "LatAm/neutral plural; Spain prefers 'vosotros'"));
        es.add(new Pair("\\b(?:vos|tenés|sabés|querés|podés|venís|hacés|decís)\\b", "voseo (Argentina/Uruguay)"));
        es.add(new Pair("\\btestad[oa]s?\\b|\\btestar\\b", "'testar'/'testado' is LatAm-flavoured; Spain uses 'probar'"));
        es.add(new Pair("\\bdesechos?\\b", "LatAm; Spain uses 'residuos'"));
        es.add(new Pair("[a-záéíóú]ção\\b", "PT suffix '-ção' in Spanish text"));
        es.add(new Pair("\\b\\w*[ãõ]\\w*\\b", "PT nasal diacritics in Spanish text"));
        es.add(new Pair("\\bç\\w*\\b|\\b\\w+ç\\w*\\b", "'ç' is Portuguese, not Spanish"));
        es.add(new Pair("\\bcosteo\\b|\\bcostear\\b", "LatAm; Spain uses 'coste'"));
        REGISTER.put("es", es);

        List<Pair> pt = new ArrayList<>();
        pt.add(new Pair("\\b(?:planejamento|planejamentos)\\b", "BR for 'planeamento'"));
        pt.add(new Pair("\\bregistro\\b", "BR for 'registo'"));
        pt.add(new Pair("\\bcontato\\b", "BR for 'contacto'"));
        pt.add(new Pair("\\bfato\\b", "BR for 'facto'"));
        pt.add(new Pair("\\b(?:a|uma|sua)\\s+tela\\b", "'a tela' = BR screen; pt-PT uses 'ecrã'"));
        pt.add(new Pair("\\b(?:o|um|seu|no|teu)\\s+celular\\b", "'o celular' = BR phone; pt-PT uses 'telemóvel' (adjective 'corpo celular' is fine)"));
        pt.add(new Pair("\\bequipe\\b", "BR for 'equipa'"));
        pt.add(new Pair("\\ba gente\\b", "BR 'a gente'"));
        pt.add(new Pair("\\bcrônic[oa]s?\\b|\\bfenômen\\w*\\b|\\bgêner\\w*\\b|\\bheróic\\w*\\b", "BR circumflex spelling"));
        pt.add(new Pair("est(?:á|ão|ou|amos|ava|avam)\\s+\\w+(?:ando|endo|indo)", "BR progressive; pt-PT uses 'a + infinitivo'"));
        pt.add(new Pair("\\b[a-záéíóúâêôãõç]+ción\\b", "ES suffix '-ción' in Portuguese text"));
        pt.add(new Pair("\\b\\w*ñ\\w*\\b", "'ñ' is Spanish, not Portuguese"));
        pt.add(new Pair("\\bvocês\\b|\\bvocê\\b", "BR-flavoured address; pt-PT prefers impersonal (report only)"));
        pt.add(new Pair("\\bmolecada\\b|\\bmoleque\\b", "BR idiom"));
        pt.add(new Pair("\\bônibus\\b|\\bgeladeira\\b|\\bsorvete\\b", "BR vocabulary"));
        REGISTER.put("pt", pt);
    }

    static final Map<String, List<Triple>> TERMS = new LinkedHashMap<>();
    static {
        String gly = "glymphatic|glinfátic\\w*|glímnátic\\w*|glicmátic\\w*|glimfátic\\w*|glímfátic\\w*|glifmátic\\w*";
        List<Triple> es = new ArrayList<>();
        es.add(new Triple("ME/CFS", "\\bEM/SFC\\b", "\\bME/CFS\\b"));
        es.add(new Triple("post-exertional malaise", "malestar post-esfuerzo", "post-exertional malaise"));
        es.add(new Triple("orthostatic", "ortostátic", "orthostatic"));
        es.add(new Triple("glymphatic", "glifátic", gly));
        es.add(new Triple("mast cell", "mastocit", "mast cell"));
        es.add(new Triple("autoantibody", "autoanticuerp", "autoantibod"));
        es.add(new Triple("cytokine", "citocin", "cytokin"));
        es.add(new Triple("norepinephrine", "noradrenalin", "norepinephrin"));
        es.add(new Triple("blood-brain barrier", "hematoencefálic", "blood-brain barrier"));
        es.add(new Triple("cerebrospinal", "cefalorraquíde", "cerebrospinal"));
        es.add(new Triple("T cell", "linfocito[s]? T\\b|células? T\\b", "T cell"));
        es.add(new Triple("B cell", "linfocito[s]? B\\b|células? B\\b", "B cell"));
        es.add(new Triple("thyroid", "tiroid", "thyroid"));
        es.add(new Triple("dysbiosis", "disbiosis", "dysbiosis"));
        es.add(new Triple("glycolysis", "glucólis", "glycolys"));
        es.add(new Triple("ADHD", "\\bTDAH\\b", "\\bADHD\\b"));
        es.add(new Triple("mitochondri", "mitocondri", "mitochondri"));
        es.add(new Triple("neuroinflammation", "neuroinflamaci", "neuroinflammation"));
        es.add(new Triple("microglia", "microgl[íi]a", "microglia\\b"));
        TERMS.put("es", es);

        List<Triple> pt = new ArrayList<>();
        pt.add(new Triple("ME/CFS", "\\bEM/SFC\\b", "\\bME/CFS\\b"));
        pt.add(new Triple("post-exertional malaise", "mal-estar pós-esforço", "post-exertional malaise"));
        pt.add(new Triple("orthostatic", "ortostátic", "orthostatic"));
        pt.add(new Triple("glymphatic", "glifátic", gly));
        pt.add(new Triple("mast cell", "mastócit", "mast cell"));
        pt.add(new Triple("autoantibody", "autoanticorp", "autoantibod"));
        pt.add(new Triple("cytokine", "citocin", "cytokin"));
        pt.add(new Triple("norepinephrine", "noradrenalin", "norepinephrin"));
        pt.add(new Triple("blood-brain barrier", "hematoencefálic", "blood-brain barrier"));
        pt.add(new Triple("cerebrospinal", "cefalorraquidi", "cerebrospinal"));
        pt.add(new Triple("T cell", "linfócit[oa]s? T\\b|células? T\\b", "T cell"));
        pt.add(new Triple("B cell", "linfócit[oa]s? B\\b|células? B\\b", "B cell"));
        pt.add(new Triple("thyroid", "tir[óo]id", "thyroid"));
        pt.add(new Triple("dysbiosis", "disbiose", "dysbiosis"));
        pt.add(new Triple("glycolysis", "glicólise", "glycolys"));
        pt.add(new Triple("ADHD", "\\bPHDA\\b", "\\bADHD\\b"));
        pt.add(new Triple("mitochondri", "mitoc[ôo]ndri", "mitochondri"));
        pt.add(new Triple("neuroinflammation", "neuroinflamaç", "neuroinflammation"));
        pt.add(new Triple("microglia", "microglia", ""));
        TERMS.put("pt", pt);
    }

    static final Pattern FRONT_RE = Pattern.compile("\\A---\\r?\\n(.*?)\\r?=\\n---\\r?\\n?", PYMD);
    static final Pattern CITATION_RE = Pattern.compile("\\[[^\\]]*@[^\\]]+\\]", PYFLAGS);
    static final Pattern CODE_RE = Pattern.compile("`[^`\\n]+`", PYFLAGS);
    static final Pattern MATH_INLINE_RE = Pattern.compile("\\$[^$\\n]+\\$", PYFLAGS);
    static final Pattern URL_RE = Pattern.compile("https?://[^\\s)\\]>]+", PYFLAGS);
    static final Pattern LINK_RE = Pattern.compile("\\]\\(([^)\\s]+)\\)", PYFLAGS);
    static final Pattern NUM_RE = Pattern.compile("\\d+(?:[.,]\\d+)*", PYFLAGS);
    static final Pattern WORD_RE = Pattern.compile("[A-Za-zÀ-ÖØ-öø-ÿ]+", PYFLAGS);
    static final Pattern STAT_DF_RE = Pattern.compile(
        "\\b[FfTtZz]\\(\\s*\\d+(?:\\s*[,;]\\s*\\d+)+\\s*\\)|\\b[FfTt]\\d+(?:\\s*[,;]\\s*\\d+)+", PYFLAGS);

    // -----------------------------------------------------------------------
    // Core logic
    // -----------------------------------------------------------------------

    static List<String> splitBlocks(String body) {
        List<String> blocks = new ArrayList<>();
        List<String> current = new ArrayList<>();
        String fence = null;
        boolean mathFence = false;
        for (String line : splitLines(body)) {
            String stripped = pyStrip(line);
            if (stripped.isEmpty() && fence == null && !mathFence) {
                if (!current.isEmpty()) { blocks.add(String.join("\n", current)); current.clear(); }
                continue;
            }
            current.add(line);
            if (stripped.startsWith("```") || stripped.startsWith("~~~")) {
                String marker = cpSlice(stripped, 0, 3);
                if (fence == null) fence = marker;
                else if (stripped.startsWith(fence)) fence = null;
            } else if (stripped.equals("$$")) {
                mathFence = !mathFence;
            }
        }
        if (!current.isEmpty()) blocks.add(String.join("\n", current));
        return blocks;
    }

    static final Pattern SPLIT_FRONT = Pattern.compile("\\A---\\r?\\n(.*?)\\r?\\n---\\r?\\n?", PYMD);

    static String[] splitFront(String text) {
        Matcher m = SPLIT_FRONT.matcher(text);
        if (!m.find()) return new String[]{"", text};
        return new String[]{m.group(1), text.substring(m.end())};
    }

    static String cleanBody(String body) {
        String text = maskProtected(body).text;
        text = Pattern.compile("\u0000\\d+\u0000", PYFLAGS).matcher(text).replaceAll(" ");
        text = Pattern.compile("(?<!\\*)\\*(?!\\*)[^*\\n]+\\*(?!\\*)(?!\\*)", PYFLAGS)
            .matcher(text).replaceAll(" ");
        text = Pattern.compile("catch[\\s-]*22", PYI).matcher(text).replaceAll(" ");
        return text;
    }

    static Map<String, Object> frontFields(String front) {
        Map<String, Object> fields = new LinkedHashMap<>();
        for (String key : List.of("title", "description", "author", "date", "lang")) {
            Pattern p = Pattern.compile("^" + key + ":\\s*(.*)$", PYMI);
            Matcher m = p.matcher(front);
            if (m.find()) {
                String v = pyStrip(m.group(1));
                while (v.startsWith("\"")) v = v.substring(1);
                while (v.endsWith("\"") && !v.isEmpty()) v = v.substring(0, v.length() - 1);
                fields.put(key, v);
            }
        }
        Matcher m = Pattern.compile("^categories:\\s*\\[(.*?)\\]", PYMD).matcher(front);
        if (m.find()) {
            List<String> cats = new ArrayList<>();
            for (String x : m.group(1).split(",", -1)) {
                String t = pyStrip(x);
                if (!t.isEmpty()) cats.add(t);
            }
            fields.put("categories", cats);
        }
        return fields;
    }

    static final class Counter {
        final LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        void add(String k, int n) { map.merge(k, n, Integer::sum); }
        void add(String k) { add(k, 1); }
        int get(String k) { return map.getOrDefault(k, 0); }
        boolean containsKey(String k) { return map.containsKey(k); }
        void put(String k, int v) { map.put(k, v); }
        void remove(String k) { map.remove(k); }
        boolean isEmpty() { return map.isEmpty(); }
        Counter copy() { Counter c = new Counter(); c.map.putAll(map); return c; }
        Counter minus(Counter other) {
            Counter out = new Counter();
            for (Map.Entry<String, Integer> e : map.entrySet()) {
                int v = e.getValue() - other.get(e.getKey());
                if (v > 0) out.map.put(e.getKey(), v);
            }
            return out;
        }
        List<String> sortedKeys() {
            TreeSet<String> s = new TreeSet<>(map.keySet());
            return new ArrayList<>(s);
        }
        List<Map.Entry<String, Integer>> mostCommon() {
            List<Map.Entry<String, Integer>> list = new ArrayList<>(map.entrySet());
            list.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
            return list;
        }
    }

    static Counter citations(String body) {
        Counter keys = new Counter();
        Matcher m = CITATION_RE.matcher(body);
        while (m.find()) {
            String chunk = m.group(0);
            String inner = chunk.substring(1, chunk.length() - 1);
            for (String part : inner.split(";", -1)) {
                part = pyStrip(part);
                if (part.startsWith("@")) keys.add(part.substring(1));
            }
        }
        return keys;
    }

    static final Map<String, Map<String, String>> NUM_WORDS = new LinkedHashMap<>();
    static {
        Map<String, String> en = new LinkedHashMap<>();
        String[] enPairs = {"one","1","two","2","three","3","four","4","five","5","six","6",
            "seven","7","eight","8","nine","9","ten","10","eleven","11","twelve","12"};
        for (int i = 0; i < enPairs.length; i += 2) en.put(enPairs[i], enPairs[i + 1]);
        NUM_WORDS.put("en", en);
        Map<String, String> es = new LinkedHashMap<>();
        String[] esPairs = {"un","1","una","1","uno","1","dos","2","tres","3","cuatro","4",
            "cinco","5","seis","6","siete","7","ocho","8","nueve","9","diez","10","once","11","doce","12"};
        for (int i = 0; i < esPairs.length; i += 2) es.put(esPairs[i], esPairs[i + 1]);
        NUM_WORDS.put("es", es);
        Map<String, String> pt = new LinkedHashMap<>();
        String[] ptPairs = {"um","1","uma","1","dois","2","duas","2","três","3","quatro","4",
            "cinco","5","seis","6","sete","7","oito","8","nove","9","dez","10","onze","11","doze","12"};
        for (int i = 0; i < ptPairs.length; i += 2) pt.put(ptPairs[i], ptPairs[i + 1]);
        NUM_WORDS.put("pt", pt);
    }

    static String canonToken(String tok, String lang) {
        if (!tok.contains(".") && !tok.contains(",")) return tok;
        if (lang.equals("en")) {
            return tok.contains(",") ? tok.replace(",", "") : tok;
        }
        if (tok.contains(",") && tok.contains(".")) {
            return tok.replace(".", "").replace(",", ".");
        }
        if (tok.contains(".")) {
            String[] parts = tok.split("\\.", -1);
            boolean all3 = true;
            for (int i = 1; i < parts.length; i++) if (parts[i].length() != 3) { all3 = false; break; }
            if (parts.length > 1 && parts[0].length() <= 3 && all3) return String.join("", parts);
            return tok;
        }
        return tok.replace(",", ".");
    }

    static Counter numbers(String text, String lang) {
        String cleaned = CITATION_RE.matcher(text).replaceAll(" ");
        cleaned = STAT_DF_RE.matcher(cleaned).replaceAll(" ");
        Counter out = new Counter();
        Matcher m = NUM_RE.matcher(cleaned);
        while (m.find()) out.add(canonToken(m.group(0), lang));
        return out;
    }

    static Counter spelled(String text, String lang) {
        Counter out = new Counter();
        String lowered = pyLower(text);
        for (Map.Entry<String, String> e : NUM_WORDS.get(lang).entrySet()) {
            Pattern p = Pattern.compile("(?<![A-Za-zÀ-ÿ])" + Pattern.quote(e.getKey()) + "(?![A-Za-zÀ-ÿ])", PYFLAGS);
            Matcher m = p.matcher(lowered);
            int count = 0;
            while (m.find()) count++;
            if (count > 0) out.add(e.getValue(), count);
        }
        return out;
    }

    static Counter reconcile(Counter missing, Counter allowance) {
        Counter out = missing.copy();
        for (String value : new ArrayList<>(out.map.keySet())) {
            int need = out.get(value);
            int usable = allowance.get(value);
            if (usable > 0) {
                int v = Math.max(0, need - usable);
                if (v == 0) out.remove(value);
                else out.put(value, v);
            }
        }
        return out;
    }

    static Counter wordHits(String text, List<String> words, Set<String> skip) {
        Counter found = new Counter();
        String lowered = pyLower(text);
        LinkedHashSet<String> unique = new LinkedHashSet<>(words);
        unique.removeAll(skip);
        for (String word : unique) {
            Pattern p = Pattern.compile("(?<![A-Za-zÀ-ÿ])" + Pattern.quote(word) + "(?![A-Za-zÀ-ÿ])", PYFLAGS);
            Matcher m = p.matcher(lowered);
            int count = 0;
            while (m.find()) count++;
            if (count > 0) found.add(word, count);
        }
        return found;
    }

    static List<String> ngramLeak(List<String> sourceWords, String target) {
        List<String> targetTokens = new ArrayList<>();
        Matcher tm = WORD_RE.matcher(target);
        while (tm.find()) targetTokens.add(tm.group(0));
        List<String> lowerTarget = new ArrayList<>();
        for (String t : targetTokens) lowerTarget.add(pyLower(t));
        String targetJoin = String.join(" ", lowerTarget);
        List<String> leaks = new ArrayList<>();
        for (int i = 0; i < Math.max(0, sourceWords.size() - 7); i++) {
            List<String> part = new ArrayList<>();
            for (String w : sourceWords.subList(i, i + 8)) part.add(pyLower(w));
            String gram = String.join(" ", part);
            if (targetJoin.contains(gram)) leaks.add(gram);
        }
        return new ArrayList<>(leaks.subList(0, Math.min(8, leaks.size())));
    }

    static List<String> headingLanguage(List<String> enBlocks, List<String> targetBlocks) {
        List<String> issues = new ArrayList<>();
        List<String> enHeadings = new ArrayList<>();
        List<String> targetHeadings = new ArrayList<>();
        for (String b : enBlocks) if (pyLstrip(b).startsWith("#")) enHeadings.add(b);
        for (String b : targetBlocks) if (pyLstrip(b).startsWith("#")) targetHeadings.add(b);
        for (int index = 0; index < enHeadings.size(); index++) {
            if (index >= targetHeadings.size()) break;
            String source = enHeadings.get(index);
            Set<String> sourceWords = wordSet(source);
            Set<String> targetWords = wordSet(targetHeadings.get(index));
            if (sourceWords.size() >= 3 && sourceWords.equals(targetWords)) {
                issues.add("untranslated heading: " + pyReprStr(cpSlice(pyStrip(source), 0, 60)));
            }
        }
        return issues;
    }

    static Set<String> wordSet(String s) {
        Set<String> out = new LinkedHashSet<>();
        Matcher m = WORD_RE.matcher(s);
        while (m.find()) out.add(pyLower(m.group(0)));
        return out;
    }

    static List<String> blockAlignment(List<String> enBlocks, List<String> targetBlocks) {
        List<String> issues = new ArrayList<>();
        if (enBlocks.size() != targetBlocks.size()) {
            issues.add("block count en=" + enBlocks.size() + " target=" + targetBlocks.size());
            return issues;
        }
        for (int index = 0; index < enBlocks.size(); index++) {
            String source = enBlocks.get(index), target = targetBlocks.get(index);
            int srcWords = pySplitWords(source).size();
            int tgtWords = pySplitWords(target).size();
            if (srcWords >= 12 && tgtWords < srcWords * 0.4) {
                issues.add("block " + index + " shrank " + srcWords + "->" + tgtWords + " words: "
                    + pyReprStr(cpSlice(pyStrip(source), 0, 50)));
            }
        }
        return issues;
    }

    static List<String> auditPost(String enText, String targetText, String lang, String enName) {
        List<String> issues = new ArrayList<>();
        String[] enSplit = splitFront(enText);
        String[] trSplit = splitFront(targetText);
        String enFront = enSplit[0], enBody = enSplit[1];
        String trFront = trSplit[0], trBody = trSplit[1];
        Map<String, Object> enFields = frontFields(enFront);
        Map<String, Object> trFields = frontFields(trFront);

        if (!Objects.equals(trFields.get("lang"), lang)) {
            issues.add("front matter lang=" + pyRepr(trFields.get("lang")) + ", expected " + pyReprStr(lang));
        }
        for (String key : List.of("author", "date")) {
            if (!Objects.equals(enFields.get(key), trFields.get(key))) {
                issues.add("front matter " + key + " changed: " + pyRepr(enFields.get(key)) + " -> "
                    + pyRepr(trFields.get(key)));
            }
        }
        if (!Objects.equals(enFields.get("categories"), trFields.get("categories"))) {
            issues.add("front matter categories changed (must stay English)");
        }
        String title = strOrEmpty(trFields.getOrDefault("title", ""));
        if (title.equals(strOrEmpty(enFields.getOrDefault("title", "")))) {
            issues.add("title not translated: " + pyReprStr(cpSlice(title, 0, 60)));
        }
        String description = strOrEmpty(trFields.getOrDefault("description", ""));
        if (description.equals(strOrEmpty(enFields.getOrDefault("description", "")))) {
            issues.add("description not translated");
        }
        String enDesc = strOrEmpty(enFields.getOrDefault("description", ""));
        if (enDesc.endsWith("...") && !description.endsWith("...")) {
            issues.add("description lost its truncation ellipsis");
        }

        String enClean = cleanBody(enBody);
        String trClean = cleanBody(trBody);
        List<String> enBlocks = splitBlocks(enBody);
        List<String> trBlocks = splitBlocks(trBody);

        issues.addAll(blockAlignment(enBlocks, trBlocks));
        issues.addAll(headingLanguage(enBlocks, trBlocks));

        Counter enCites = citations(enBody), trCites = citations(trBody);
        Counter missingCites = enCites.minus(trCites);
        Counter extraCites = trCites.minus(enCites);
        if (!missingCites.isEmpty()) {
            issues.add("citations dropped: " + String.join(", ", missingCites.sortedKeys()));
        }
        if (!extraCites.isEmpty()) {
            issues.add("citations invented: " + String.join(", ", extraCites.sortedKeys()));
        }

        Counter enLinks = linkCounter(enBody), trLinks = linkCounter(trBody);
        Counter missingLinks = enLinks.minus(trLinks);
        if (!missingLinks.isEmpty()) {
            issues.add("link targets dropped: " + String.join(", ", missingLinks.sortedKeys()));
        }
        Counter extraLinks = trLinks.minus(enLinks);
        if (!extraLinks.isEmpty()) {
            issues.add("link targets changed: " + String.join(", ", extraLinks.sortedKeys()));
        }

        Counter enNums = numbers(enClean, "en"), trNums = numbers(trClean, lang);
        Counter dropped = reconcile(enNums.minus(trNums), spelled(trClean, lang));
        Counter invented = reconcile(trNums.minus(enNums), spelled(enClean, "en"));
        if (!dropped.isEmpty()) {
            List<String> keys = dropped.sortedKeys();
            issues.add("numbers dropped: " + String.join(", ", keys.subList(0, Math.min(12, keys.size()))));
        }
        if (!invented.isEmpty()) {
            List<String> keys = invented.sortedKeys();
            issues.add("numbers invented: " + String.join(", ", keys.subList(0, Math.min(12, keys.size()))));
        }

        Set<String> acronyms = new LinkedHashSet<>();
        Matcher ac = Pattern.compile("\\b[A-Z]{2,}\\b", PYFLAGS).matcher(enBody);
        while (ac.find()) acronyms.add(pyLower(ac.group(0)));
        Counter hits = wordHits(trClean, EN_ONLY_WORDS.get(lang), acronyms);
        if (!hits.isEmpty()) {
            List<String> parts = new ArrayList<>();
            List<Map.Entry<String, Integer>> mc = hits.mostCommon();
            for (int i = 0; i < Math.min(12, mc.size()); i++) {
                parts.add(mc.get(i).getKey() + "x" + mc.get(i).getValue());
            }
            issues.add("untranslated English words: " + String.join(", ", parts));
        }

        for (Pair p : REGISTER.get(lang)) {
            Pattern pat = Pattern.compile(p.a, PYI);
            Matcher m = pat.matcher(trClean);
            TreeSet<String> uniq = new TreeSet<>();
            while (m.find()) uniq.add(pyLower(m.group(0)));
            if (!uniq.isEmpty()) {
                List<String> list = new ArrayList<>(uniq);
                issues.add(p.b + ": " + String.join(", ", list.subList(0, Math.min(8, list.size()))));
            }
        }
        for (Triple f : FALSE_FRIENDS.get(lang)) {
            int found = 0;
            int n = Math.min(enBlocks.size(), trBlocks.size());
            for (int i = 0; i < n; i++) {
                if (Pattern.compile(f.a, PYI).matcher(cleanBody(enBlocks.get(i))).find()
                    && Pattern.compile(f.b, PYI).matcher(cleanBody(trBlocks.get(i))).find()) {
                    found++;
                }
            }
            if (found > 0) {
                issues.add("possible false friend in " + found + " block(s) (" + f.c + ")");
            }
        }

        List<String> enCleanWords = new ArrayList<>();
        Matcher wm = WORD_RE.matcher(enClean);
        while (wm.find()) enCleanWords.add(wm.group(0));
        List<String> leaks = ngramLeak(enCleanWords, trClean);
        if (!leaks.isEmpty()) {
            issues.add(leaks.size() + " verbatim 8-word English run(s): "
                + String.join("; ", leaks.subList(0, Math.min(3, leaks.size()))));
        }

        for (Triple term : TERMS.get(lang)) {
            String source = term.a, canonical = term.b, forbidden = term.c;
            boolean hasUpper = false;
            for (int i = 0; i < source.length(); ) {
                int cp = source.codePointAt(i);
                if (Character.isUpperCase(cp)) { hasUpper = true; break; }
                i += Character.charCount(cp);
            }
            int flags = hasUpper ? PYFLAGS : PYI;
            Pattern srcPat = Pattern.compile("\\b" + Pattern.quote(source) + "\\b", flags);
            if (!srcPat.matcher(enClean).find()) continue;
            int good = countMatches(Pattern.compile(canonical, PYI), trClean);
            int bad = forbidden.isEmpty() ? 0 : countMatches(Pattern.compile(forbidden, PYI), trClean);
            if (bad > 0) issues.add("untranslated term " + pyReprStr(source) + " kept " + bad + "x (want " + canonical + ")");
            if (good == 0 && bad == 0) {
                issues.add("term " + pyReprStr(source) + " present in EN but no canonical target form found");
            }
        }

        String bodyOpen = pyLower(cpSlice(pyStrip(trBody), 0, 80));
        if (Pattern.compile("^(traduc|translation|aquí está|aqui está)", PYFLAGS).matcher(bodyOpen).lookingAt()) {
            issues.add("translation preface left in body");
        }
        return issues;
    }

    static String strOrEmpty(Object o) {
        if (o == null) return "";
        return String.valueOf(o);
    }

    static int countMatches(Pattern p, String s) {
        Matcher m = p.matcher(s);
        int n = 0;
        while (m.find()) n++;
        return n;
    }

    static Counter linkCounter(String body) {
        Counter c = new Counter();
        Matcher m = LINK_RE.matcher(body);
        while (m.find()) c.add(m.group(1));
        return c;
    }

    static String enValue(String tok) {
        if (tok.contains(".") && tok.contains(",")) return tok.replace(",", "");
        if (tok.contains(",")) return tok.replace(",", "");
        return tok;
    }

    static String localValue(String tok) {
        if (tok.contains(".") && tok.contains(",")) return tok.replace(".", "").replace(",", ".");
        if (tok.contains(".")) {
            String[] parts = tok.split("\\.", -1);
            if (parts[0].equals("0")) return tok;
            boolean all3 = true;
            for (int i = 1; i < parts.length; i++) if (parts[i].length() != 3) { all3 = false; break; }
            if (parts.length > 1 && parts[0].length() <= 3 && all3) return String.join("", parts);
            return tok;
        }
        if (tok.contains(",")) return tok.replace(",", ".");
        return tok;
    }

    static String euroFormat(String value) {
        int dot = value.indexOf('.');
        String intPart = dot >= 0 ? value.substring(0, dot) : value;
        String frac = dot >= 0 ? value.substring(dot + 1) : "";
        List<String> groups = new ArrayList<>();
        while (intPart.length() > 3) {
            groups.add(0, intPart.substring(intPart.length() - 3));
            intPart = intPart.substring(0, intPart.length() - 3);
        }
        groups.add(0, intPart);
        String out = String.join(".", groups);
        if (!frac.isEmpty()) out += "," + frac;
        return out;
    }

    static final class Masked {
        final String text;
        final List<String> store;
        Masked(String text, List<String> store) { this.text = text; this.store = store; }
    }

    static int countChar(String s, char c) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == c) n++;
        return n;
    }

    static Masked maskProtected(String body) {
        List<String> store = new ArrayList<>();
        String text = body;

        Pattern fenceP = Pattern.compile("^\\s*(```|~~~).*?^\\s*\\1\\s*$", PYMD);
        text = replaceWithFunction(fenceP, text, m -> addMask(store, m.group(0)));
        text = replaceWithFunction(Pattern.compile("\\$\\$.*?\\$\\$", PYIS), text, m -> addMask(store, m.group(0)));
        text = replaceWithFunction(
            Pattern.compile("^>[^\\n]*\\b\\w+\\([^\\n)]*\\)[^\\n]*$", PYM), text,
            m -> m.group(0).contains("_") ? addMask(store, m.group(0)) : m.group(0));
        text = replaceWithFunction(
            Pattern.compile("!?\\[(?:[^\\[\\]]|\\[[^\\]]*\\])*\\]\\([^)]*\\)", PYFLAGS), text,
            m -> addMask(store, m.group(0)));
        text = replaceWithFunction(
            Pattern.compile("\\((?:[^()\\n]*@[^()\\n]*)\\)", PYFLAGS), text,
            m -> addMask(store, m.group(0)));
        text = replaceWithFunction(Pattern.compile("`[^`\\n]+`", PYFLAGS), text, m -> addMask(store, m.group(0)));
        text = replaceWithFunction(Pattern.compile("\\$[^$\\n]+\\$", PYFLAGS), text, m -> addMask(store, m.group(0)));
        text = replaceWithFunction(CITATION_RE, text, m -> addMask(store, m.group(0)));
        text = replaceWithFunction(URL_RE, text, m -> addMask(store, m.group(0)));
        return new Masked(text, store);
    }

    static String addMask(List<String> store, String value) {
        store.add(value);
        return "\u0000" + (store.size() - 1) + "\u0000";
    }

    static String unmask(String text, List<String> store) {
        return replaceWithFunction(Pattern.compile("\u0000(\\d+)\u0000", PYFLAGS), text,
            m -> store.get(Integer.parseInt(m.group(1))));
    }

    record FixedResult(String body, int changed) {}

    static FixedResult fixNumbers(String enBody, String trBody, String lang) {
        Masked enMasked = maskProtected(enBody);
        Counter counter = new Counter();
        String enNoCite = CITATION_RE.matcher(enMasked.text).replaceAll(" ");
        Matcher enm = NUM_RE.matcher(enNoCite);
        while (enm.find()) counter.add(enValue(enm.group(0)));

        Masked masked = maskProtected(trBody);
        String fixed = replaceWithFunction(NUM_RE, masked.text, m -> {
            String token = m.group(0);
            if (!token.contains(".") && !token.contains(",")) return token;
            for (String candidate : List.of(localValue(token), enValue(token))) {
                if (counter.get(candidate) > 0) {
                    int c = counter.get(candidate) - 1;
                    if (c == 0) counter.remove(candidate);
                    else counter.put(candidate, c);
                    return euroFormat(candidate);
                }
            }
            return token;
        });
        String resultBody = unmask(fixed, masked.store);
        String[] origLines = trBody.split("\n", -1);
        String[] fixedLines = fixed.split("\n", -1);
        int changed = 0;
        int n = Math.min(origLines.length, fixedLines.length);
        for (int i = 0; i < n; i++) if (!origLines[i].equals(fixedLines[i])) changed++;
        return new FixedResult(resultBody, changed);
    }

    static String resolveTarget(String lang, String relative) {
        Path p = QUARTO.resolve(lang).resolve("blog").resolve("posts");
        if (!relative.isEmpty()) p = p.resolve(relative);
        return p.resolve("index.qmd").toString();
    }

    static Path targetPath(String lang, String relative) {
        Path p = QUARTO.resolve(lang).resolve("blog").resolve("posts");
        if (!relative.isEmpty()) p = p.resolve(relative);
        return p.resolve("index.qmd");
    }

    static int comparePaths(Path a, Path b) {
        java.util.Iterator<Path> ia = a.iterator();
        java.util.Iterator<Path> ib = b.iterator();
        while (ia.hasNext() && ib.hasNext()) {
            int c = ia.next().toString().compareTo(ib.next().toString());
            if (c != 0) return c;
        }
        return Boolean.compare(ia.hasNext(), ib.hasNext());
    }

    static boolean fnmatch(String name, String pat) {
        return fnmAux(name, 0, pat, 0);
    }

    static boolean fnmAux(String s, int si, String p, int pi) {
        while (pi < p.length()) {
            char c = p.charAt(pi);
            if (c == '*') {
                while (pi < p.length() && p.charAt(pi) == '*') pi++;
                if (pi == p.length()) return true;
                for (int k = si; k <= s.length(); k++) if (fnmAux(s, k, p, pi)) return true;
                return false;
            }
            if (si >= s.length()) return false;
            if (c == '?') { si++; pi++; continue; }
            if (c == '[') {
                int end = p.indexOf(']', pi + 1);
                if (end < 0) { if (s.charAt(si) != '[') return false; si++; pi++; continue; }
                String set = p.substring(pi + 1, end);
                boolean neg = false, matched = false;
                int j = 0;
                if (j < set.length() && (set.charAt(j) == '!' || set.charAt(j) == '^')) { neg = true; j++; }
                char sc = s.charAt(si);
                for (; j < set.length(); j++) {
                    if (j + 2 < set.length() && set.charAt(j + 1) == '-') {
                        if (sc >= set.charAt(j) && sc <= set.charAt(j + 2)) matched = true;
                        j += 2;
                    } else if (sc == set.charAt(j)) matched = true;
                }
                if (matched == neg) return false;
                si++; pi = end + 1; continue;
            }
            if (s.charAt(si) != c) return false;
            si++; pi++;
        }
        return si == s.length();
    }

    static class Args {
        List<String> langs = new ArrayList<>(List.of("es", "pt"));
        String only = null;
        String json = null;
        boolean strict = false;
        boolean quiet = false;
        boolean fixNumbers = false;
    }

    static void usageHelp() {
        System.out.println("usage: fidelity_audit.java [-h] [--langs LANGS [LANGS ...]] [--only ONLY]");
        System.out.println("                           [--json JSON] [--strict] [--quiet] [--fix-numbers]");
        System.out.println();
        System.out.println(DOC);
        System.out.println();
        System.out.println("options:");
        System.out.println("  -h, --help            show this help message and exit");
        System.out.println("  --langs LANGS [LANGS ...]");
        System.out.println("                        target languages (default: es pt)");
        System.out.println("  --only ONLY           comma-separated globs / substrings");
        System.out.println("  --json JSON           write findings JSON here");
        System.out.println("  --strict              exit 1 on any finding");
        System.out.println("  --quiet               suppress per-post lines");
        System.out.println("  --fix-numbers         rewrite target numbers to es-ES / pt-PT separators (value-matched)");
    }

    static Args parseArgs(String[] argv) {
        Args a = new Args();
        for (int i = 0; i < argv.length; i++) {
            String arg = argv[i];
            if (arg.equals("-h") || arg.equals("--help")) { usageHelp(); System.exit(0); }
            String flag = arg, val = null;
            int eq = arg.indexOf('=');
            if (arg.startsWith("--") && eq > 0) { flag = arg.substring(0, eq); val = arg.substring(eq + 1); }
            switch (flag) {
                case "--langs" -> {
                    a.langs = new ArrayList<>();
                    if (val != null) a.langs.add(val);
                    else while (i + 1 < argv.length && !argv[i + 1].startsWith("-")) a.langs.add(argv[++i]);
                    if (a.langs.isEmpty()) {
                        System.err.println("fidelity_audit.java: error: argument --langs: expected at least one argument");
                        System.exit(2);
                    }
                }
                case "--only" -> a.only = val != null ? val : nextVal(argv, ++i, flag);
                case "--json" -> a.json = val != null ? val : nextVal(argv, ++i, flag);
                case "--strict" -> a.strict = true;
                case "--quiet" -> a.quiet = true;
                case "--fix-numbers" -> a.fixNumbers = true;
                default -> {
                    System.err.println("usage: fidelity_audit.java [options]");
                    System.err.println("fidelity_audit.java: error: unrecognized arguments: " + arg);
                    System.exit(2);
                }
            }
        }
        return a;
    }

    static String nextVal(String[] argv, int i, String flag) {
        if (i >= argv.length) {
            System.err.println("fidelity_audit.java: error: argument " + flag + ": expected one argument");
            System.exit(2);
        }
        return argv[i];
    }

    public static void main(String[] argv) {
        System.exit(run(argv));
    }

    static int run(String[] argv) {
        Args args = parseArgs(argv);
        List<Path> posts = new ArrayList<>();
        if (Files.isDirectory(EN_POSTS)) {
            try (Stream<Path> st = Files.walk(EN_POSTS)) {
                st.filter(p -> p.getFileName().toString().equals("index.qmd")).forEach(posts::add);
            } catch (IOException ignored) {
            }
        }
        posts.sort(fidelity_audit::comparePaths);
        if (args.only != null && !args.only.isEmpty()) {
            List<String> patterns = new ArrayList<>();
            for (String p : args.only.split(",")) {
                String t = pyStrip(p);
                if (!t.isEmpty()) patterns.add(t);
            }
            List<Path> filtered = new ArrayList<>();
            for (Path p : posts) {
                String abs = p.toString();
                String rel = EN_POSTS.relativize(p).toString();
                boolean ok = false;
                for (String pat : patterns) {
                    if (fnmatch(abs, pat) || fnmatch(rel, pat) || abs.contains(pat)) { ok = true; break; }
                }
                if (ok) filtered.add(p);
            }
            posts = filtered;
        }

        List<Map<String, Object>> report = new ArrayList<>();
        int flagged = 0;
        for (Path post : posts) {
            Path relativePath = post.getParent() == null ? null : EN_POSTS.relativize(post).getParent();
            String relative = relativePath == null ? "" : relativePath.toString();
            String enText;
            try {
                enText = Files.readString(post, StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            String enBodyOnly = splitFront(enText)[1];
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("post", relative);
            Map<String, Object> issuesMap = new LinkedHashMap<>();
            entry.put("issues", issuesMap);
            int postFindings = 0;
            for (String lang : args.langs) {
                Path target = targetPath(lang, relative);
                if (!Files.exists(target)) {
                    List<String> list = new ArrayList<>();
                    list.add("missing translation file: " + resolveTarget(lang, relative));
                    issuesMap.put(lang, list);
                    postFindings++;
                    continue;
                }
                String targetText;
                try {
                    targetText = Files.readString(target, StandardCharsets.UTF_8);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                if (args.fixNumbers) {
                    String[] sp = splitFront(targetText);
                    String front = sp[0], body = sp[1];
                    FixedResult fr = fixNumbers(enBodyOnly, body, lang);
                    if (fr.changed() > 0) {
                        String fixed = "---\n" + front + "\n---\n" + fr.body();
                        Path tmp = target.resolveSibling(target.getFileName().toString() + ".tmp");
                        try {
                            Files.writeString(tmp, fixed, StandardCharsets.UTF_8);
                            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                        targetText = fixed;
                        int prev = entry.containsKey("number_lines_fixed")
                            ? ((Number) entry.get("number_lines_fixed")).intValue() : 0;
                        entry.put("number_lines_fixed", prev + fr.changed());
                    }
                }
                List<String> found = auditPost(enText, targetText, lang, relative);
                issuesMap.put(lang, found);
                postFindings += found.size();
            }
            if (postFindings > 0) flagged++;
            report.add(entry);
            if (!args.quiet) {
                Map<String, Object> counts = new LinkedHashMap<>();
                for (Map.Entry<String, Object> e : issuesMap.entrySet()) {
                    counts.put(e.getKey(), ((List<?>) e.getValue()).size());
                }
                System.out.println(relative + "  " + pyRepr(counts));
            }
        }

        if (args.json != null) {
            try {
                Files.writeString(Paths.get(args.json), jsonDumps(report, true, 1), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        System.out.println("audited " + posts.size() + " posts, " + flagged + " with findings");
        if (args.strict && flagged > 0) return 1;
        return 0;
    }
}
