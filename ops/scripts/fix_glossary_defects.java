// fix_glossary_defects.java — fix the audited defects in the ES/PT tooltip glossaries.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/fix_glossary_defects.py (port; same CLI flags, outputs, exit codes, regexes, semantics).
//   Verify:   java --source 25 ops/scripts/fix_glossary_defects.java --selftest
//   Expected: one result per built-in case and "all controls pass" (exit 0).
//   Warn/strict: --check is the default and writes nothing; --apply writes; --strict exits 1 on stale findings.

import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class fix_glossary_defects {
    static final Path REPO_ROOT_PATH = repoRoot();
    static final Path DEFAULT_ES = REPO_ROOT_PATH.resolve("src").resolve("main").resolve("resources").resolve("glossary-es.json");
    static final Path DEFAULT_PT = REPO_ROOT_PATH.resolve("src").resolve("main").resolve("resources").resolve("glossary-pt.json");

    static Path repoRoot() {
        String src = System.getProperty("jdk.launcher.sourcefile");
        if (src != null) {
            Path p = Path.of(src).toAbsolutePath().normalize();
            if (p.getParent() != null && p.getParent().getParent() != null && p.getParent().getParent().getParent() != null) {
                return p.getParent().getParent().getParent();
            }
        }
        return Path.of("").toAbsolutePath();
    }

    // ---------------- JSON helpers ----------------
    static String pyFloatRepr(double d) {
        if (Double.isNaN(d)) return "NaN";
        if (Double.isInfinite(d)) return d < 0 ? "-Infinity" : "Infinity";
        if (d == 0.0) return (1.0 / d < 0) ? "-0.0" : "0.0";
        String s = Double.toString(d);
        boolean neg = s.startsWith("-");
        if (neg) s = s.substring(1);
        int eIdx = s.indexOf('E');
        int E = 0;
        if (eIdx >= 0) { E = Integer.parseInt(s.substring(eIdx + 1)); s = s.substring(0, eIdx); }
        int dot = s.indexOf('.');
        int frac = 0;
        if (dot >= 0) { frac = s.length() - dot - 1; s = s.substring(0, dot) + s.substring(dot + 1); }
        while (s.length() > 1 && s.startsWith("0")) s = s.substring(1);
        while (s.length() > 1 && s.endsWith("0")) { s = s.substring(0, s.length() - 1); frac -= 1; }
        if (s.equals("0")) return neg ? "-0.0" : "0.0";
        int power = E - frac;
        int exp10 = s.length() - 1 + power;
        StringBuilder out = new StringBuilder();
        if (neg) out.append('-');
        if (exp10 < -4 || exp10 >= 16) {
            out.append(s.charAt(0));
            if (s.length() > 1) out.append('.').append(s.substring(1));
            out.append('e');
            if (exp10 >= 0) out.append('+'); else out.append('-');
            int ae = Math.abs(exp10);
            if (ae < 10) out.append('0');
            out.append(ae);
        } else {
            int pointPos = s.length() + power;
            if (pointPos <= 0) {
                out.append("0.");
                for (int i = 0; i < -pointPos; i++) out.append('0');
                out.append(s);
            } else if (pointPos >= s.length()) {
                out.append(s);
                for (int i = s.length(); i < pointPos; i++) out.append('0');
                out.append(".0");
            } else {
                out.append(s, 0, pointPos).append('.').append(s.substring(pointPos));
            }
        }
        return out.toString();
    }

    static String quoteString(String s, boolean ensureAscii) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20 || (ensureAscii && c > 0x7e)) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }

    static void dumpValue(Object v, StringBuilder sb, int level, int indent, boolean ensureAscii) {
        if (v == null) { sb.append("null"); return; }
        if (v instanceof Boolean b) { sb.append(b ? "true" : "false"); return; }
        if (v instanceof String s) { sb.append(quoteString(s, ensureAscii)); return; }
        if (v instanceof Double d) { sb.append(pyFloatRepr(d)); return; }
        if (v instanceof Float f) { sb.append(pyFloatRepr(f.doubleValue())); return; }
        if (v instanceof Number n) { sb.append(n.toString()); return; }
        if (v instanceof Map<?, ?> m) {
            if (m.isEmpty()) { sb.append("{}"); return; }
            sb.append('{');
            if (indent >= 0) sb.append('\n');
            int j = 0;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (indent >= 0) sb.append(" ".repeat(indent * (level + 1)));
                sb.append(quoteString(String.valueOf(e.getKey()), ensureAscii));
                sb.append(indent >= 0 ? ": " : ":");
                dumpValue(e.getValue(), sb, level + 1, indent, ensureAscii);
                if (++j < m.size()) sb.append(indent >= 0 ? ",\n" : ",");
            }
            if (indent >= 0) { sb.append('\n').append(" ".repeat(indent * level)); }
            sb.append('}');
            return;
        }
        if (v instanceof List<?> l) {
            if (l.isEmpty()) { sb.append("[]"); return; }
            sb.append('[');
            if (indent >= 0) sb.append('\n');
            for (int i = 0; i < l.size(); i++) {
                if (indent >= 0) sb.append(" ".repeat(indent * (level + 1)));
                dumpValue(l.get(i), sb, level + 1, indent, ensureAscii);
                if (i + 1 < l.size()) sb.append(indent >= 0 ? ",\n" : ",");
            }
            if (indent >= 0) { sb.append('\n').append(" ".repeat(indent * level)); }
            sb.append(']');
            return;
        }
        sb.append(quoteString(String.valueOf(v), ensureAscii));
    }

    static String dumps(Object v, boolean ensureAscii, int indent) {
        StringBuilder sb = new StringBuilder();
        dumpValue(v, sb, 0, indent, ensureAscii);
        return sb.toString();
    }

    static RuntimeException jsonError(String msg) { return new RuntimeException("JSON error: " + msg); }

    static final class Parser {
        final String s; int i = 0; final int n;
        Parser(String s) { this.s = s; this.n = s.length(); }
        void ws() { while (i < n) { char c = s.charAt(i); if (c == ' ' || c == '\t' || c == '\n' || c == '\r') i++; else break; } }
        Object value() {
            ws();
            if (i >= n) throw jsonError("Expecting value");
            char c = s.charAt(i);
            if (c == '{') return object();
            if (c == '[') return array();
            if (c == '"') return string();
            if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
            if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
            if (s.startsWith("null", i)) { i += 4; return null; }
            if (c == '-' || (c >= '0' && c <= '9')) return number();
            throw jsonError("Expecting value at " + i);
        }
        Map<String, Object> object() {
            i++;
            LinkedHashMap<String, Object> m = new LinkedHashMap<>();
            ws();
            if (i < n && s.charAt(i) == '}') { i++; return m; }
            while (true) {
                ws();
                if (i >= n || s.charAt(i) != '"') throw jsonError("Expecting property name at " + i);
                String k = string();
                ws();
                if (i >= n || s.charAt(i) != ':') throw jsonError("Expecting ':' at " + i);
                i++;
                m.put(k, value());
                ws();
                if (i >= n) throw jsonError("Expecting ',' delimiter");
                char c = s.charAt(i);
                if (c == ',') { i++; continue; }
                if (c == '}') { i++; return m; }
                throw jsonError("Expecting ',' delimiter at " + i);
            }
        }
        List<Object> array() {
            i++;
            ArrayList<Object> a = new ArrayList<>();
            ws();
            if (i < n && s.charAt(i) == ']') { i++; return a; }
            while (true) {
                a.add(value());
                ws();
                if (i >= n) throw jsonError("Expecting ',' delimiter");
                char c = s.charAt(i);
                if (c == ',') { i++; continue; }
                if (c == ']') { i++; return a; }
                throw jsonError("Expecting ',' delimiter at " + i);
            }
        }
        String string() {
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < n) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (i >= n) throw jsonError("Unterminated escape");
                    char e = s.charAt(i++);
                    switch (e) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (i + 4 > n) throw jsonError("Invalid \\u escape");
                            sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                            i += 4;
                        }
                        default -> throw jsonError("Invalid escape");
                    }
                } else sb.append(c);
            }
            throw jsonError("Unterminated string");
        }
        Object number() {
            int start = i;
            if (s.charAt(i) == '-') i++;
            while (i < n && Character.isDigit(s.charAt(i))) i++;
            boolean isFloat = false;
            if (i < n && s.charAt(i) == '.') { isFloat = true; i++; while (i < n && Character.isDigit(s.charAt(i))) i++; }
            if (i < n && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) {
                isFloat = true; i++;
                if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) i++;
                while (i < n && Character.isDigit(s.charAt(i))) i++;
            }
            String tok = s.substring(start, i);
            if (isFloat) return Double.parseDouble(tok);
            try { return Long.parseLong(tok); }
            catch (NumberFormatException e) { return new BigInteger(tok); }
        }
    }

    static Object parseJson(String s) {
        Parser p = new Parser(s);
        Object v = p.value();
        p.ws();
        if (p.i != p.n) throw jsonError("Extra data at " + p.i);
        return v;
    }

    @SuppressWarnings("unchecked")
    static LinkedHashMap<String, Object> asMap(Object o) { return (LinkedHashMap<String, Object>) o; }

    @SuppressWarnings("unchecked")
    static List<Object> asList(Object o) { return (List<Object>) o; }

    static String pyStringRepr(String s) {
        boolean hasSingle = s.indexOf('\'') >= 0, hasDouble = s.indexOf('"') >= 0;
        char q = (hasSingle && !hasDouble) ? '"' : '\'';
        StringBuilder sb = new StringBuilder();
        sb.append(q);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') sb.append("\\\\");
            else if (c == q) sb.append('\\').append(q);
            else if (c == '\n') sb.append("\\n");
            else if (c == '\r') sb.append("\\r");
            else if (c == '\t') sb.append("\\t");
            else sb.append(c);
        }
        sb.append(q);
        return sb.toString();
    }

    // ---------------- fixes data ----------------
    static final LinkedHashMap<String, String> LABEL_FIXES_ES = new LinkedHashMap<>();
    static final LinkedHashMap<String, String> LABEL_FIXES_PT = new LinkedHashMap<>();
    static final LinkedHashMap<String, List<String[]>> DEF_FIXES_ES = new LinkedHashMap<>();
    static final LinkedHashMap<String, List<String[]>> DEF_FIXES_PT = new LinkedHashMap<>();
    static final List<String[]> PROPER_NAMES_ES = new ArrayList<>();
    static final List<String[]> PROPER_NAMES_PT = new ArrayList<>();
    static final List<String[]> BR_TO_EP = new ArrayList<>();
    static final List<String[]> GENDER_FIXES = new ArrayList<>();
    static final LinkedHashMap<String, Pattern> RE_BR = new LinkedHashMap<>();

    static void label(LinkedHashMap<String, String> m, String k, String v) { m.put(k, v); }
    static void def(LinkedHashMap<String, List<String[]>> m, String k, String[][] pairs) {
        List<String[]> list = new ArrayList<>();
        for (String[] p : pairs) list.add(p);
        m.put(k, list);
    }
    static void pair(List<String[]> l, String a, String b) { l.add(new String[]{a, b}); }

    static {
        label(LABEL_FIXES_ES, "OI", "Intolerancia ortostática");
        label(LABEL_FIXES_ES, "EMG", "Electromiografía");
        label(LABEL_FIXES_ES, "macrophage", "Macrófago");
        label(LABEL_FIXES_ES, "ubiquitin", "Ubiquitina");
        label(LABEL_FIXES_ES, "wakefulness", "Vigilia");
        label(LABEL_FIXES_ES, "dysautonomia", "Disautonomía");
        label(LABEL_FIXES_ES, "tanycyte", "Tanicito");
        label(LABEL_FIXES_ES, "Saffron", "Azafrán");
        label(LABEL_FIXES_ES, "labile iron pool", "Reserva de hierro lábil");
        label(LABEL_FIXES_ES, "resensitization", "Resensibilización");
        label(LABEL_FIXES_ES, "non-POTS dysautonomia", "Disautonomía no POTS");
        label(LABEL_FIXES_ES, "creatine kinase", "Creatina quinasa");
        label(LABEL_FIXES_ES, "histamine N-methyltransferase", "Histamina N-metiltransferasa");
        label(LABEL_FIXES_ES, "neurodegeneration", "Neurodegeneración");
        label(LABEL_FIXES_ES, "Interoception", "Interocepción");
        label(LABEL_FIXES_ES, "medium-chain triglycerides", "Triglicéridos de cadena media");
        label(LABEL_FIXES_ES, "myo-inositol", "Mioinositol");
        label(LABEL_FIXES_ES, "iNOS", "iNOS");
        label(LABEL_FIXES_ES, "influenza", "Gripe");
        label(LABEL_FIXES_ES, "tVNS", "tVNS");
        label(LABEL_FIXES_ES, "striatum", "Cuerpo estriado");
        label(LABEL_FIXES_ES, "ventral striatum", "Estriado ventral");
        label(LABEL_FIXES_ES, "GALT", "Tejido linfoide asociado al intestino (GALT)");
        label(LABEL_FIXES_ES, "HIC", "HIC");
        label(LABEL_FIXES_ES, "PTLDS", "PTLDS");
        label(LABEL_FIXES_ES, "EBV", "Virus de Epstein-Barr");
        label(LABEL_FIXES_ES, "CFS/ME", "SFC/EM");
        label(LABEL_FIXES_ES, "IACFS/ME", "Asociación Internacional de EM/SFC");
        label(LABEL_FIXES_ES, "SWRA", "Análisis reponderado por gravedad");
        label(LABEL_FIXES_ES, "CTX", "CTX (telopéptido C-terminal)");
        label(LABEL_FIXES_ES, "gastric emptying scintigraphy", "Gammagrafía de vaciado gástrico");
        label(LABEL_FIXES_ES, "immune exhaustion", "Agotamiento inmunitario");
        label(LABEL_FIXES_ES, "histaminylation", "Histaminilación");
        label(LABEL_FIXES_ES, "lipid peroxidation", "Peroxidación de lípidos");
        label(LABEL_FIXES_ES, "VTE", "Tromboembolismo venoso (VTE)");
        label(LABEL_FIXES_ES, "bradykinin", "Bradicinina");
        label(LABEL_FIXES_ES, "nociceptor", "Nociceptor");
        label(LABEL_FIXES_ES, "salience network", "Red de saliencia");
        label(LABEL_FIXES_ES, "phonophobia", "Fonofobia");
        label(LABEL_FIXES_ES, "hyperacusis", "Hiperacusia");
        label(LABEL_FIXES_ES, "PEM", "Malestar post-esfuerzo (MPE)");
        label(LABEL_FIXES_ES, "IBS", "SII (síndrome del intestino irritable)");
        label(LABEL_FIXES_ES, "PTSD", "TEPT (trastorno de estrés postraumático)");

        label(LABEL_FIXES_PT, "OI", "Intolerância ortostática");
        label(LABEL_FIXES_PT, "dysbiosis", "Disbiose");
        label(LABEL_FIXES_PT, "striatum", "Estriado");
        label(LABEL_FIXES_PT, "ubiquitin", "Ubiquitina");
        label(LABEL_FIXES_PT, "nocebo", "Nocebo");
        label(LABEL_FIXES_PT, "wakefulness", "Vigília");
        label(LABEL_FIXES_PT, "anterior cingulate cortex", "Córtex cingulado anterior");
        label(LABEL_FIXES_PT, "PTLDS", "PTLDS");
        label(LABEL_FIXES_PT, "MCAS", "Síndrome de Ativação de Mastócitos");
        label(LABEL_FIXES_PT, "OMF", "OMF");
        label(LABEL_FIXES_PT, "CFS/ME", "SFC/EM");
        label(LABEL_FIXES_PT, "IACFS/ME", "Associação Internacional de EM/SFC");
        label(LABEL_FIXES_PT, "ESR", "VHS (velocidade de hemossedimentação)");
        label(LABEL_FIXES_PT, "GALT", "Tecido linfoide associado ao intestino (GALT)");
        label(LABEL_FIXES_PT, "HIC", "HIC");
        label(LABEL_FIXES_PT, "MEG", "MEG");
        label(LABEL_FIXES_PT, "NO", "NO");
        label(LABEL_FIXES_PT, "VTE", "TEV (tromboembolismo venoso)");
        label(LABEL_FIXES_PT, "QSM", "Mapeamento quantitativo de suscetibilidade (QSM)");
        label(LABEL_FIXES_PT, "PTSD", "TEPT");
        label(LABEL_FIXES_PT, "Parathyroid", "Paratireoide");
        label(LABEL_FIXES_PT, "Cobalamin", "Cobalamina");
        label(LABEL_FIXES_PT, "Prednisone", "Prednisona");
        label(LABEL_FIXES_PT, "Cyclosporine", "Ciclosporina");
        label(LABEL_FIXES_PT, "MHC", "Complexo principal de histocompatibilidade (MHC)");
        label(LABEL_FIXES_PT, "AD", "DA (Doença de Alzheimer)");
        label(LABEL_FIXES_PT, "therapeutic plasma exchange", "Troca de plasma terapêutica");
        label(LABEL_FIXES_PT, "myo-inositol", "Mioinositol");
        label(LABEL_FIXES_PT, "influenza", "Gripe");
        label(LABEL_FIXES_PT, "tVNS", "tVNS");
        label(LABEL_FIXES_PT, "molecular mimicry", "Mimetismo molecular");
        label(LABEL_FIXES_PT, "sarcolemmal", "Sarcolemal");
        label(LABEL_FIXES_PT, "neurodegeneration", "Neurodegeneração");
        label(LABEL_FIXES_PT, "tanycyte", "Tanicito");
        label(LABEL_FIXES_PT, "brown adipose tissue", "Tecido adiposo castanho");
        label(LABEL_FIXES_PT, "CTX", "CTX (telopéptido C-terminal)");
        label(LABEL_FIXES_PT, "Lactate-to-creatine ratio", "Razão lactato-creatina");
        label(LABEL_FIXES_PT, "bioavailability", "Biodisponibilidade");
        label(LABEL_FIXES_PT, "putamen", "Putamen");
        label(LABEL_FIXES_PT, "MDD", "Perturbação depressiva maior");
        label(LABEL_FIXES_PT, "tilt table testing", "Teste de mesa basculante");
        label(LABEL_FIXES_PT, "bradykinin", "Bradicinina");
        label(LABEL_FIXES_PT, "nociceptor", "Nociceptor");
        label(LABEL_FIXES_PT, "salience network", "Rede de saliência");
        label(LABEL_FIXES_PT, "phonophobia", "Fonofobia");
        label(LABEL_FIXES_PT, "PEM", "Mal-estar pós-esforço (MPE)");
        label(LABEL_FIXES_PT, "ADHD", "PHDA (Perturbação de Hiperatividade e Défice de Atenção)");
        label(LABEL_FIXES_PT, "AD(H)D", "PHDA (Perturbação de Défice de Atenção/Hiperatividade)");
        label(LABEL_FIXES_PT, "PTSD", "PSPT (Perturbação de Stress Pós-Traumático)");
        label(LABEL_FIXES_PT, "IBS", "SII (síndrome do intestino irritável)");

        def(DEF_FIXES_ES, "Amlodipine", new String[][]{{"componente vascular del síndrome de fatiga crónica",
                "componente vascular del malestar post-esfuerzo (PEM)"}});
        def(DEF_FIXES_ES, "Armodafinil", new String[][]{{"riesgo de ocultamiento del síndrome de fatiga crónica",
                "riesgo de ocultamiento del malestar post-esfuerzo (PEM)"}});
        def(DEF_FIXES_ES, "CCC", new String[][]{{"requieren síndrome de fatiga crónica más múltiples dominios",
                "requieren malestar post-esfuerzo (PEM) más múltiples dominios"}});
        def(DEF_FIXES_ES, "CPET", new String[][]{{"señal fisiológica del síndrome de fatiga crónica",
                "señal fisiológica del malestar post-esfuerzo (PEM)"}});
        def(DEF_FIXES_ES, "LC", new String[][]{{"comparten síndrome de fatiga crónica, intolerancia ortostática",
                "comparten malestar post-esfuerzo (PEM), intolerancia ortostática"}});
        def(DEF_FIXES_ES, "Long COVID", new String[][]{{"fatiga, síndrome de fatiga crónica, niebla cerebral",
                "fatiga, malestar post-esfuerzo (PEM), niebla cerebral"}});
        def(DEF_FIXES_ES, "boom-bust cycle", new String[][]{{"provocando síndrome de fatiga crónica",
                "provocando malestar post-esfuerzo (PEM)"}});
        def(DEF_FIXES_ES, "energy envelope", new String[][]{{"sin desencadenar síndrome de fatiga crónica",
                "sin desencadenar malestar post-esfuerzo (PEM)"}});
        def(DEF_FIXES_ES, "mPTP", new String[][]{
                {"Orifico de transición", "Poro de transición"},
                {"en el síndrome de fatiga crónica", "en el malestar post-esfuerzo (PEM)"}});
        def(DEF_FIXES_ES, "pacing", new String[][]{{"evitar desencadenar síndrome de fatiga crónica",
                "evitar desencadenar malestar post-esfuerzo (PEM)"}});
        def(DEF_FIXES_ES, "sensory overload", new String[][]{{"apagamiento cognitivo y síndrome de fatiga crónica",
                "apagamiento cognitivo y malestar post-esfuerzo (PEM)"}});
        def(DEF_FIXES_ES, "HTT", new String[][]{{"EM/SFC (huntingtin)", "HTT (huntingtina)"}});
        def(DEF_FIXES_ES, "OTC", new String[][]{{"Sobre la mesa", "De venta libre"}});
        def(DEF_FIXES_ES, "ALS", new String[][]{{"neurones motoros", "neuronas motoras"}});
        def(DEF_FIXES_ES, "nociplastic", new String[][]{{"dolor nocipléptico", "dolor nociplástico"}});
        def(DEF_FIXES_ES, "NO", new String[][]{{"Óxido de nitrógeno", "Óxido nítrico"}});

        def(DEF_FIXES_PT, "CCC", new String[][]{{"exigem síndrome de fadiga crónica mais múltiplos domínios",
                "exigem mal-estar pós-esforço (PEM) mais múltiplos domínios"}});
        def(DEF_FIXES_PT, "CPET", new String[][]{{"sinal fisiológico da síndrome de fadiga crónica",
                "sinal fisiológico do mal-estar pós-esforço (PEM)"}});
        def(DEF_FIXES_PT, "LC", new String[][]{{"compartilham síndrome de fadiga crónica, intolerância",
                "compartilham mal-estar pós-esforço (PEM), intolerância"}});
        def(DEF_FIXES_PT, "Long COVID", new String[][]{{"fadiga, síndrome de fadiga crónica, névoa cerebral",
                "fadiga, mal-estar pós-esforço (PEM), névoa cerebral"}});
        def(DEF_FIXES_PT, "SWRA", new String[][]{{"induzido pela síndrome de fadiga crónica",
                "induzido pelo mal-estar pós-esforço (PEM)"}});
        def(DEF_FIXES_PT, "WASF3", new String[][]{{"e síndrome de fadiga crónica", "e mal-estar pós-esforço (PEM)"}});
        def(DEF_FIXES_PT, "boom-bust cycle", new String[][]{{"desencadeando síndrome de fadiga crónica",
                "desencadeando mal-estar pós-esforço (PEM)"}});
        def(DEF_FIXES_PT, "energy envelope", new String[][]{{"sem desencadear a síndrome de fadiga crónica",
                "sem desencadear o mal-estar pós-esforço (PEM)"}});
        def(DEF_FIXES_PT, "mPTP", new String[][]{{"na síndrome de fadiga crónica", "no mal-estar pós-esforço (PEM)"}});
        def(DEF_FIXES_PT, "pacing", new String[][]{{"evitar o desencadeamento da síndrome de fadiga crónica",
                "evitar o desencadeamento do mal-estar pós-esforço (PEM)"}});
        def(DEF_FIXES_PT, "sensory overload", new String[][]{{"desligamento cognitivo e síndrome de fadiga crónica",
                "desligamento cognitivo e mal-estar pós-esforço (PEM)"}});
        def(DEF_FIXES_PT, "ALS", new String[][]{{"Esclerose Lateral Miopática", "Esclerose Lateral Amiotrófica"}});
        def(DEF_FIXES_PT, "nociplastic", new String[][]{{"dor nocipática", "dor nociplástica"}});
        def(DEF_FIXES_PT, "NO", new String[][]{{"Óxido de Nitrogênio", "Óxido nítrico"}});
        def(DEF_FIXES_PT, "BMAL1", new String[][]{{"Gênio do circuito cerebral", "Gene cerebral e muscular ARNT-like 1"}});
        def(DEF_FIXES_PT, "Gαq", new String[][]{{"Subunidade G Protein Alpha-q", "Subunidade da proteína G alfa-q"}});
        def(DEF_FIXES_PT, "HSC", new String[][]{{"Célula Stem Hematopoiética", "Célula estaminal hematopoiética"}});
        def(DEF_FIXES_PT, "O₂", new String[][]{{"acceptor de elétrons", "aceitador de eletrões"}});

        def(DEF_FIXES_ES, "Gαq", new String[][]{{"Subunidad de la proteína G Alpha-q", "Subunidad de la proteína G alfa-q"}});

        pair(PROPER_NAMES_ES, "DecodificaME", "DecodeME");
        pair(PROPER_NAMES_ES, "Resuelve la EM/SFC", "Solve ME");
        pair(PROPER_NAMES_ES, "Recarga tu energía", "REenergizeME");
        pair(PROPER_NAMES_ES, "Asociación EM/SFC", "ME Association");
        pair(PROPER_NAMES_PT, "DecodificarME", "DecodeME");
        pair(PROPER_NAMES_PT, "Resolva a EM", "Solve ME");
        pair(PROPER_NAMES_PT, "RecarregueME", "REenergizeME");
        pair(PROPER_NAMES_PT, "Associação EM/SFC", "ME Association");

        String[][] brPairs = {
            {"hormônio", "hormona"}, {"hormônios", "hormonas"},
            {"neurônio", "neurónio"}, {"neurônios", "neurónios"},
            {"controle", "controlo"}, {"controles", "controlos"},
            {"marrom", "castanho"}, {"marrons", "castanhos"},
            {"oxigênio", "oxigénio"}, {"crônica", "crónica"}, {"crônico", "crónico"},
            {"crônicas", "crónicas"}, {"crônicos", "crónicos"},
            {"lipídios", "lípidos"}, {"lipídio", "lípido"},
            {"tireoide", "tiróide"}, {"câncer", "cancro"},
            {"protônica", "protónica"}, {"protônico", "protónico"},
            {"putamênio", "putamen"}, {"sistêmica", "sistémica"}, {"sistêmico", "sistémico"},
            {"histômica", "histológica"}, {"histômico", "histológico"},
            {"estrogênio", "estrogénio"}, {"androgênio", "androgénio"},
            {"estresse", "stress"}, {"estresses", "stresses"},
            {"deficiência", "défice"}, {"deficiências", "défices"},
            {"TDAH", "PHDA"},
            {"norepinefrina", "noradrenalina"}, {"norepinefrina", "noradrenalina"},
            {"epinefrina", "adrenalina"},
            {"reabsorção", "recaptação"}, {"Reabsorção", "Recaptação"},
        };
        for (String[] p : brPairs) pair(BR_TO_EP, p[0], p[1]);

        String[][] genderPairs = {
            {"o distúrbio", "a perturbação"}, {"os distúrbios", "as perturbações"},
            {"do distúrbio", "da perturbação"}, {"dos distúrbios", "das perturbações"},
            {"no distúrbio", "na perturbação"}, {"nos distúrbios", "nas perturbações"},
            {"um distúrbio", "uma perturbação"}, {"uns distúrbios", "umas perturbações"},
            {"ao distúrbio", "à perturbação"}, {"aos distúrbios", "às perturbações"},
            {"a desordem", "a perturbação"}, {"as desordens", "as perturbações"},
            {"uma desordem", "uma perturbação"}, {"desordem", "perturbação"},
            {"desordens", "perturbações"},
            {"distúrbio", "perturbação"}, {"distúrbios", "perturbações"},
            {"transtorno", "perturbação"}, {"transtornos", "perturbações"},
        };
        for (String[] p : genderPairs) pair(GENDER_FIXES, p[0], p[1]);

        int flags = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS;
        for (String[] p : BR_TO_EP) {
            RE_BR.put(p[0], Pattern.compile("\\b" + Pattern.quote(p[0]) + "\\b", flags));
        }
    }

    record Changed(int count, List<String> problems) {}

    static Changed applyLabelFixes(Map<String, Object> data, LinkedHashMap<String, String> fixes) {
        int changed = 0;
        List<String> problems = new ArrayList<>();
        for (Map.Entry<String, String> e : fixes.entrySet()) {
            String key = e.getKey(), label = e.getValue();
            Object entryObj = data.get(key);
            if (!(entryObj instanceof Map<?, ?>)) {
                problems.add("missing key " + pyStringRepr(key));
                continue;
            }
            Map<String, Object> entry = asMap(entryObj);
            if (Objects.equals(entry.get("label"), label)) continue;
            entry.put("label", label);
            changed++;
        }
        return new Changed(changed, problems);
    }

    static Changed applyTextFixes(Map<String, Object> data, LinkedHashMap<String, List<String[]>> fixes) {
        int changed = 0;
        List<String> problems = new ArrayList<>();
        for (Map.Entry<String, List<String[]>> e : fixes.entrySet()) {
            String key = e.getKey();
            Object entryObj = data.get(key);
            if (!(entryObj instanceof Map<?, ?>)) {
                problems.add("missing key " + pyStringRepr(key));
                continue;
            }
            Map<String, Object> entry = asMap(entryObj);
            Object defObj = entry.get("definition");
            String text = (defObj == null || Boolean.FALSE.equals(defObj)) ? "" : String.valueOf(defObj);
            if (defObj instanceof String s && s.isEmpty()) text = "";
            if (!(defObj instanceof String) && defObj != null) text = String.valueOf(defObj);
            String original = text;
            for (String[] p : e.getValue()) {
                if (text.contains(p[0])) text = text.replace(p[0], p[1]);
            }
            if (!text.equals(original)) {
                entry.put("definition", text);
                changed++;
            } else {
                problems.add(key + ": expected text not found");
            }
        }
        return new Changed(changed, problems);
    }

    static int applyEverywhere(Map<String, Object> data, List<String[]> pairs) {
        int changed = 0;
        for (Object entryObj : data.values()) {
            if (!(entryObj instanceof Map<?, ?>)) continue;
            Map<String, Object> entry = asMap(entryObj);
            for (String field : List.of("label", "definition")) {
                Object val = entry.get(field);
                if (!(val instanceof String text)) continue;
                String neu = text;
                for (String[] p : pairs) {
                    if (neu.contains(p[0])) neu = neu.replace(p[0], p[1]);
                }
                if (!neu.equals(text)) {
                    entry.put(field, neu);
                    changed++;
                }
            }
        }
        return changed;
    }

    static int applyBrToEp(Map<String, Object> data) {
        int changed = 0;
        int gflags = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS;
        List<Pattern> genderPatterns = new ArrayList<>();
        for (String[] p : GENDER_FIXES) {
            genderPatterns.add(Pattern.compile("(?<![a-zà-ÿ])" + Pattern.quote(p[0]) + "(?![a-zà-ÿ])", gflags));
        }
        for (Object entryObj : data.values()) {
            if (!(entryObj instanceof Map<?, ?>)) continue;
            Map<String, Object> entry = asMap(entryObj);
            for (String field : List.of("label", "definition")) {
                Object val = entry.get(field);
                if (!(val instanceof String text)) continue;
                String neu = text;
                for (int gi = 0; gi < GENDER_FIXES.size(); gi++) {
                    String ep = GENDER_FIXES.get(gi)[1];
                    Matcher m = genderPatterns.get(gi).matcher(neu);
                    StringBuilder sb = new StringBuilder();
                    while (m.find()) {
                        String found = m.group();
                        String repl = Character.isUpperCase(found.charAt(0))
                            ? (Character.toUpperCase(ep.charAt(0)) + ep.substring(1)) : ep;
                        m.appendReplacement(sb, Matcher.quoteReplacement(repl));
                    }
                    m.appendTail(sb);
                    neu = sb.toString();
                }
                for (String[] p : BR_TO_EP) {
                    String ep = p[1];
                    Pattern pat = RE_BR.get(p[0]);
                    Matcher m = pat.matcher(neu);
                    StringBuilder sb = new StringBuilder();
                    while (m.find()) {
                        String found = m.group();
                        String repl = Character.isUpperCase(found.charAt(0))
                            ? (Character.toUpperCase(ep.charAt(0)) + ep.substring(1)) : ep;
                        m.appendReplacement(sb, Matcher.quoteReplacement(repl));
                    }
                    m.appendTail(sb);
                    neu = sb.toString();
                }
                if (!neu.equals(text)) {
                    entry.put(field, neu);
                    changed++;
                }
            }
        }
        return changed;
    }

    static int selftest() {
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();
        LinkedHashMap<String, Object> oi = new LinkedHashMap<>();
        oi.put("label", "Hola."); oi.put("definition", "…");
        LinkedHashMap<String, Object> ccc = new LinkedHashMap<>();
        ccc.put("label", "CCC");
        ccc.put("definition", "requieren síndrome de fatiga crónica más múltiples dominios");
        LinkedHashMap<String, Object> mac = new LinkedHashMap<>();
        mac.put("label", "Máfago"); mac.put("definition", "los máfagos");
        data.put("OI", oi); data.put("CCC", ccc); data.put("macrophage", mac);

        List<String[]> cases = new ArrayList<>();
        LinkedHashMap<String, String> lf = new LinkedHashMap<>();
        lf.put("OI", "Intolerancia ortostática"); lf.put("EMG", "Electromiografía");
        Changed r1 = applyLabelFixes(data, lf);
        cases.add(new String[]{"label fixed", String.valueOf(r1.count == 1)});
        cases.add(new String[]{"missing key reported", String.valueOf(r1.problems.stream().anyMatch(p -> p.contains("EMG")))});
        cases.add(new String[]{"label value correct", String.valueOf("Intolerancia ortostática".equals(oi.get("label")))});

        LinkedHashMap<String, List<String[]>> tf = new LinkedHashMap<>();
        tf.put("CCC", List.<String[]>of(new String[]{"requieren síndrome de fatiga crónica más múltiples dominios",
            "requieren malestar post-esfuerzo (PEM) más múltiples dominios"}));
        tf.put("nope", List.<String[]>of(new String[]{"x", "y"}));
        Changed r2 = applyTextFixes(data, tf);
        cases.add(new String[]{"definition fixed", String.valueOf(r2.count == 1)});
        cases.add(new String[]{"absent text reported", String.valueOf(r2.problems.stream().anyMatch(p -> p.contains("nope")))});
        cases.add(new String[]{"substitution applied", String.valueOf(String.valueOf(ccc.get("definition")).contains("malestar post-esfuerzo"))});

        int r3 = applyEverywhere(data, List.<String[]>of(new String[]{"Máfago", "Macrófago"}, new String[]{"máfagos", "macrófagos"}));
        cases.add(new String[]{"global replace works", String.valueOf(r3 >= 1 && "Macrófago".equals(mac.get("label")))});
        LinkedHashMap<String, Object> a = new LinkedHashMap<>();
        LinkedHashMap<String, Object> aEntry = new LinkedHashMap<>(); aEntry.put("label", "x"); a.put("A", aEntry);
        cases.add(new String[]{"no-op replace is silent", String.valueOf(applyEverywhere(a, List.<String[]>of(new String[]{"zzz", "y"})) == 0)});

        LinkedHashMap<String, Object> br = new LinkedHashMap<>();
        LinkedHashMap<String, Object> brA = new LinkedHashMap<>();
        brA.put("label", "Hormônio"); brA.put("definition", "o controle do distúrbio");
        LinkedHashMap<String, Object> brB = new LinkedHashMap<>();
        brB.put("label", "hormonas"); brB.put("definition", "sem alteração");
        br.put("A", brA); br.put("B", brB);
        applyBrToEp(br);
        cases.add(new String[]{"BR->EP label with capital", String.valueOf("Hormona".equals(brA.get("label")))});
        cases.add(new String[]{"BR->EP definition with article", String.valueOf("o controlo da perturbação".equals(brA.get("definition")))});
        cases.add(new String[]{"EP left untouched", String.valueOf("hormonas".equals(brB.get("label")))});
        LinkedHashMap<String, Object> c = new LinkedHashMap<>();
        LinkedHashMap<String, Object> cEntry = new LinkedHashMap<>(); cEntry.put("definition", "controlador"); c.put("C", cEntry);
        cases.add(new String[]{"no substring damage", String.valueOf(applyBrToEp(c) == 0)});

        int passed = 0;
        for (String[] cs : cases) {
            boolean ok = Boolean.parseBoolean(cs[1]);
            System.out.println(String.format(Locale.ROOT, "  %-24s %s", cs[0], ok ? "PASS" : "FAIL"));
            if (ok) passed++;
        }
        System.out.println(passed == cases.size() ? "all controls pass" : passed + "/" + cases.size() + " pass");
        return passed == cases.size() ? 0 : 1;
    }

    static void usage() {
        System.out.println("usage: fix_glossary_defects.java [--es ES] [--pt PT] [--apply] [--check]");
        System.out.println("       [--strict] [--selftest]");
    }

    static void argError(String msg) {
        System.err.println("usage: fix_glossary_defects.java [--es ES] [--pt PT] [--apply] [--check] [--strict] [--selftest]");
        System.err.println("fix_glossary_defects.java: error: " + msg);
        System.exit(2);
    }

    static int run(String[] args) {
        String esStr = DEFAULT_ES.toString();
        String ptStr = DEFAULT_PT.toString();
        boolean apply = false, strict = false, selftest = false, check = false;
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            String inlineVal = null;
            if (arg.startsWith("--") && arg.contains("=")) {
                inlineVal = arg.substring(arg.indexOf('=') + 1);
                arg = arg.substring(0, arg.indexOf('='));
            }
            switch (arg) {
                case "-h", "--help": usage(); return 0;
                case "--es": esStr = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : missing("--es")); break;
                case "--pt": ptStr = inlineVal != null ? inlineVal : (i + 1 < args.length ? args[++i] : missing("--pt")); break;
                case "--apply": apply = true; break;
                case "--check": check = true; break;
                case "--strict": strict = true; break;
                case "--selftest": selftest = true; break;
                default: argError("unrecognized arguments: " + args[i]);
            }
        }
        if (selftest) return selftest();

        List<String> problems = new ArrayList<>();
        List<String> report = new ArrayList<>();
        Object[][] targets = {
            {esStr, LABEL_FIXES_ES, DEF_FIXES_ES, PROPER_NAMES_ES},
            {ptStr, LABEL_FIXES_PT, DEF_FIXES_PT, PROPER_NAMES_PT},
        };
        for (Object[] target : targets) {
            Path path = Path.of((String) target[0]);
            @SuppressWarnings("unchecked") LinkedHashMap<String, String> labels = (LinkedHashMap<String, String>) target[1];
            @SuppressWarnings("unchecked") LinkedHashMap<String, List<String[]>> defs = (LinkedHashMap<String, List<String[]>>) target[2];
            @SuppressWarnings("unchecked") List<String[]> names = (List<String[]>) target[3];
            if (!Files.exists(path)) {
                System.err.println("ERROR: " + path + " not found");
                return 2;
            }
            Map<String, Object> data;
            try {
                Object parsed = parseJson(Files.readString(path, StandardCharsets.UTF_8));
                data = asMap(parsed);
            } catch (Exception exc) {
                String msg = exc.getMessage() != null ? exc.getMessage() : exc.getClass().getSimpleName();
                System.err.println("ERROR: " + path + " is not valid JSON: " + msg);
                return 2;
            }
            Changed lr = applyLabelFixes(data, labels);
            Changed dr = applyTextFixes(data, defs);
            int nameCount = applyEverywhere(data, names);
            int brCount = path.getFileName().toString().endsWith("pt.json") ? applyBrToEp(data) : 0;
            for (String p : lr.problems) problems.add(path.getFileName() + ": " + p);
            for (String p : dr.problems) problems.add(path.getFileName() + ": " + p);
            report.add(path.getFileName() + ": " + lr.count + " label(s), " + dr.count + " definition(s), "
                + nameCount + " proper name(s) restored, " + brCount + " pt-PT spelling field(s)");
            if (apply) {
                try {
                    Files.writeString(path, dumps(data, false, 1) + "\n", StandardCharsets.UTF_8);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        for (String line : report) {
            System.out.println((apply ? "APPLIED  " : "PLANNED  ") + line);
        }
        if (!problems.isEmpty()) {
            System.err.println(problems.size() + " fix(es) not applied:");
            for (String p : problems) System.err.println("  " + p);
        }
        if (!apply) System.out.println("(dry run; pass --apply to write)");
        if (strict && !problems.isEmpty()) return 1;
        return 0;
    }

    static String missing(String flag) { argError("argument " + flag + ": expected one argument"); return null; }

    public static void main(String[] args) {
        System.exit(run(args));
    }
}
