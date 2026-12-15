// retranslate_flagged.java — fresh translation of flagged paragraphs with the translator of record.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/retranslate_flagged.py (port; same CLI flags, defaults, JSONL rows, exit codes).
//   Why: the fidelity judge can say a paragraph drifted, but its suggested text is not a translation. This
//     re-translates the same English paragraph with the translator of record (Hy-MT2 GGUF through an
//     OpenAI-compatible llama.cpp server started by `unsloth studio run`), using the project glossary,
//     link/citation masking, chunk splitting and post-fixes that produced the corpus.
//   Verify:
//     java --source 25 ops/scripts/retranslate_flagged.java --selftest
//   Expected: one translated control sentence and "selftest PASS"; exit 1 on failure. A real run prints
//     "N/N translated (F failed, E empty, R with English residue)" and writes JSONL rows with fresh,
//     current and english_residue; resumes by id.
//   Semantics: read-only with respect to the repository; writes only --out. --strict exits 1 when a
//     translation is empty, failed, or still contains an English sentence.

import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

public class retranslate_flagged {
    static final String DEFAULT_MODEL = "unsloth/Hy-MT2-1.8B-GGUF";
    static final String DEFAULT_VARIANT = "IQ4_XS";

    static final List<String> ENGLISH_FUNCTION_WORDS = List.of(
            "the", "and", "with", "which", "that", "from", "this", "these", "those",
            "their", "there", "because", "while", "would", "should", "could", "been",
            "about", "after", "before", "between", "into", "than", "then", "they");

    // "no" and "as" are deliberately excluded: both are common English words.
    // "los" appears twice in the original tuple and is counted twice.
    static final List<String> ROMANCE_MARKERS = List.of(
            "que", "de", "la", "el", "los", "las", "una", "para", "por", "con", "como",
            "más", "pero", "se", "su", "sus", "es", "son", "na", "os", "um", "uma",
            "com", "não", "mais", "seu", "sua", "dos", "das", "los", "del", "al");

    static final Pattern RESIDUE_WORDS = Pattern.compile("[A-Za-zÀ-ÿ]{4,}");
    static final Pattern ACCENT = Pattern.compile("[áéíóúñçãõâêôàü]",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    record LangConfig(String name, String instructions) {
    }

    record Pair(String source, String target) {
    }

    static Pair entry(String source, String target) {
        return new Pair(source, target);
    }

    record Fix(String pattern, String replacement) {
    }

    static final class Glossary {
        final LinkedHashMap<String, String> entries = new LinkedHashMap<>();

        Glossary(Pair... pairs) {
            for (Pair p : pairs) entries.put(p.source(), p.target());
        }
    }

    static final Map<String, LangConfig> LANGUAGES = new LinkedHashMap<>();
    static final Map<String, Glossary> GLOSSARY = new LinkedHashMap<>();
    static final Map<String, Fix[]> POST_FIXES = new LinkedHashMap<>();

    static {
    LANGUAGES.put("es", new LangConfig("European Spanish", "Write European Spanish as used in Spain (es-ES), not Latin American Spanish. Use 'tú' for the reader. Prefer peninsular vocabulary: 'ordenador' (not 'computadora'), 'coche' (not 'carro'), 'móvil' (not 'celular'), 'conducir' (not 'manejar'), 'residuos' (not 'desechos'), 'probado' (not 'testado'), 'ratón/ratones' for mice."));
    LANGUAGES.put("pt", new LangConfig("European Portuguese", "Write European Portuguese as used in Portugal (pt-PT), not Brazilian Portuguese. Use 'está a + infinitivo' rather than the Brazilian gerund. Use 'num/numa' rather than 'em um/em uma'. Prefer European vocabulary: 'equipa' (not 'equipe'), 'ecrã' (not 'tela'), 'telemóvel' (not 'celular'), 'planeamento' (not 'planejamento'), 'registo' (not 'registro'), 'contacto' (not 'contato'), 'facto' (not 'fato'), 'células imunitárias' (not 'células imunes'), 'astrocitário' (not 'astrocítico'). Avoid 'você' when an impersonal construction is natural."));
    GLOSSARY.put("es", new Glossary(entry("ME/CFS", "EM/SFC"), entry("myalgic encephalomyelitis", "encefalomielitis miálgica"), entry("chronic fatigue syndrome", "síndrome de fatiga crónica"), entry("post-exertional malaise", "malestar post-esfuerzo"), entry("post-exertional neuroimmune exhaustion", "agotamiento neuroinmunitario post-esfuerzo"), entry("orthostatic intolerance", "intolerancia ortostática"), entry("orthostatic tachycardia", "taquicardia ortostática"), entry("brain fog", "niebla cerebral"), entry("glymphatic system", "sistema glifático"), entry("glymphatic clearance", "aclaramiento glifático"), entry("glymphatic flow", "flujo glifático"), entry("aquaporin-4", "acuaporina-4"), entry("astrocyte", "astrocito"), entry("microglia", "microglía"), entry("neuroinflammation", "neuroinflamación"), entry("mast cell", "mastocito"), entry("autoantibody", "autoanticuerpo"), entry("mitochondria", "mitocondria"), entry("mitochondrial dysfunction", "disfunción mitocondrial"), entry("oxidative stress", "estrés oxidativo"), entry("reactive oxygen species", "especies reactivas de oxígeno"), entry("norepinephrine", "noradrenalina"), entry("HPA axis", "eje hipotálamo-hipófisis-suprarrenal"), entry("vagus nerve", "nervio vago"), entry("blood-brain barrier", "barrera hematoencefálica"), entry("cerebrospinal fluid", "líquido cefalorraquídeo"), entry("slow-wave sleep", "sueño de ondas lentas"), entry("sleep inertia", "inercia del sueño"), entry("alpha-delta sleep", "sueño alfa-delta"), entry("thalamus", "tálamo"), entry("brainstem", "tronco encefálico"), entry("basal ganglia", "ganglios basales"), entry("cytokine", "citocina"), entry("interleukin", "interleucina"), entry("T cell", "linfocito T"), entry("B cell", "linfocito B"), entry("NK cell", "célula NK"), entry("Epstein-Barr virus", "virus de Epstein-Barr"), entry("low-dose naltrexone", "naltrexona en dosis bajas"), entry("ivabradine", "ivabradina"), entry("midodrine", "midodrina"), entry("fludrocortisone", "fludrocortisona"), entry("pyridostigmine", "piridostigmina"), entry("modafinil", "modafinilo"), entry("methylphenidate", "metilfenidato"), entry("antihistamine", "antihistamínico"), entry("ketotifen", "ketotifeno"), entry("cromolyn", "cromoglicato"), entry("guanfacine", "guanfacina"), entry("clonidine", "clonidina"), entry("folate", "folato"), entry("ferritin", "ferritina"), entry("thyroid", "tiroides"), entry("small fibre neuropathy", "neuropatía de fibras pequeñas"), entry("tilt table test", "prueba de mesa basculante"), entry("pupillometry", "pupilometría"), entry("heart rate variability", "variabilidad de la frecuencia cardíaca"), entry("dysbiosis", "disbiosis"), entry("intestinal permeability", "permeabilidad intestinal"), entry("hydrogen sulfide", "sulfuro de hidrógeno"), entry("kynurenine", "quinurenina"), entry("tryptophan", "triptófano"), entry("glycolysis", "glucólisis"), entry("fatty acid oxidation", "oxidación de ácidos grasos"), entry("lactate", "lactato"), entry("pyruvate", "piruvato"), entry("TCA cycle", "ciclo del ácido tricarboxílico"), entry("complex I", "complejo I"), entry("graded exercise therapy", "terapia de ejercicio gradual"), entry("cognitive behavioural therapy", "terapia cognitivo-conductual"), entry("energy envelope", "envelope energético"), entry("spoon theory", "teoría de las cucharas"), entry("crash", "crisis"), entry("flare", "brote"), entry("healthcare", "atención sanitaria"), entry("general practitioner", "médico de familia"), entry("hangover", "resaca"), entry("waste clearance", "eliminación de residuos"), entry("mouse model", "modelo en ratón"), entry("mouse models", "modelos en ratones"), entry("mice", "ratones"), entry("rat model", "modelo en rata"), entry("rat models", "modelos en ratas"), entry("rats", "ratas"), entry("disregulation", "desregulación"), entry("dysregulation", "desregulación"), entry("cell body", "cuerpo celular"), entry("astrocytic endfeet", "pies astrocitarios"), entry("endfeet", "pies astrocitarios"), entry("basement membrane", "membrana basal"), entry("perivascular basement membrane", "membrana basal perivascular"), entry("fibrotic", "fibrótico"), entry("tubes", "tubos"), entry("plumbing", "tuberías"), entry("ADHD", "TDAH"), entry("attention-deficit/hyperactivity disorder", "trastorno por déficit de atención e hiperactividad (TDAH)"), entry("inflammasome", "inflamasoma"), entry("multi-pathway", "multivía"), entry("cross-disease", "transversal entre enfermedades"), entry("post-inflammatory", "postinflamatorio"), entry("immune system", "sistema inmunitario")));
    GLOSSARY.put("pt", new Glossary(entry("ME/CFS", "EM/SFC"), entry("myalgic encephalomyelitis", "encefalomielite miálgica"), entry("chronic fatigue syndrome", "síndrome de fadiga crónica"), entry("post-exertional malaise", "mal-estar pós-esforço"), entry("post-exertional neuroimmune exhaustion", "exaustão neuroimunitária pós-esforço"), entry("orthostatic intolerance", "intolerância ortostática"), entry("orthostatic tachycardia", "taquicardia ortostática"), entry("brain fog", "névoa cerebral"), entry("glymphatic system", "sistema glifático"), entry("glymphatic clearance", "depuração glifática"), entry("glymphatic flow", "fluxo glifático"), entry("aquaporin-4", "aquaporina-4"), entry("astrocyte", "astrócito"), entry("microglia", "microglia"), entry("neuroinflammation", "neuroinflamação"), entry("mast cell", "mastócito"), entry("autoantibody", "autoanticorpo"), entry("mitochondria", "mitocôndria"), entry("mitochondrial dysfunction", "disfunção mitocondrial"), entry("oxidative stress", "stress oxidativo"), entry("reactive oxygen species", "espécies reativas de oxigénio"), entry("norepinephrine", "noradrenalina"), entry("HPA axis", "eixo hipotálamo-hipófise-suprarrenal"), entry("vagus nerve", "nervo vago"), entry("blood-brain barrier", "barreira hematoencefálica"), entry("cerebrospinal fluid", "líquido cefalorraquidiano"), entry("slow-wave sleep", "sono de ondas lentas"), entry("sleep inertia", "inércia do sono"), entry("alpha-delta sleep", "sono alfa-delta"), entry("thalamus", "tálamo"), entry("brainstem", "tronco cerebral"), entry("basal ganglia", "gânglios da base"), entry("cytokine", "citocina"), entry("interleukin", "interleucina"), entry("T cell", "linfócito T"), entry("B cell", "linfócito B"), entry("NK cell", "célula NK"), entry("Epstein-Barr virus", "vírus de Epstein-Barr"), entry("low-dose naltrexone", "naltrexona em doses baixas"), entry("ivabradine", "ivabradina"), entry("midodrine", "midodrina"), entry("fludrocortisone", "fludrocortisona"), entry("pyridostigmine", "piridostigmina"), entry("modafinil", "modafinilo"), entry("methylphenidate", "metilfenidato"), entry("antihistamine", "anti-histamínico"), entry("ketotifen", "ketotifeno"), entry("cromolyn", "cromoglicato"), entry("guanfacine", "guanfacina"), entry("clonidine", "clonidina"), entry("folate", "folato"), entry("ferritin", "ferritina"), entry("thyroid", "tiróide"), entry("small fibre neuropathy", "neuropatia de fibras pequenas"), entry("tilt table test", "teste de inclinação"), entry("pupillometry", "pupilometria"), entry("heart rate variability", "variabilidade da frequência cardíaca"), entry("dysbiosis", "disbiose"), entry("intestinal permeability", "permeabilidade intestinal"), entry("hydrogen sulfide", "sulfureto de hidrogénio"), entry("kynurenine", "quinurenina"), entry("tryptophan", "triptofano"), entry("glycolysis", "glicólise"), entry("fatty acid oxidation", "oxidação de ácidos gordos"), entry("lactate", "lactato"), entry("pyruvate", "piruvato"), entry("TCA cycle", "ciclo do ácido tricarboxílico"), entry("complex I", "complexo I"), entry("graded exercise therapy", "terapia de exercício gradual"), entry("cognitive behavioural therapy", "terapia cognitivo-comportamental"), entry("energy envelope", "envelope de energia"), entry("spoon theory", "teoria das colheres"), entry("crash", "crise"), entry("flare", "exacerbação"), entry("healthcare", "cuidados de saúde"), entry("general practitioner", "médico de família"), entry("hangover", "ressaca"), entry("waste clearance", "depuração de resíduos"), entry("mouse model", "modelo em ratinho"), entry("mouse models", "modelos em ratinhos"), entry("mice", "ratinhos"), entry("rat model", "modelo em rata"), entry("rat models", "modelos em ratas"), entry("rats", "ratas"), entry("disregulation", "desregulação"), entry("dysregulation", "desregulação"), entry("cell body", "corpo celular"), entry("astrocytic endfeet", "pés astrocitários"), entry("endfeet", "pés astrocitários"), entry("basement membrane", "membrana basal"), entry("perivascular basement membrane", "membrana basal perivascular"), entry("fibrotic", "fibrótica"), entry("tubes", "tubos"), entry("plumbing", "tubagem"), entry("ADHD", "PHDA"), entry("attention-deficit/hyperactivity disorder", "perturbação de hiperatividade e défice de atenção (PHDA)"), entry("inflammasome", "inflamassoma"), entry("multi-pathway", "multivias"), entry("cross-disease", "transversal entre doenças"), entry("post-inflammatory", "pós-inflamatório"), entry("immune system", "sistema imunitário")));
    POST_FIXES.put("es", new Fix[]{new Fix("\\btestada\\b", "probada"), new Fix("\\btestado\\b", "probado"), new Fix("\\btestadas\\b", "probadas"), new Fix("\\btestados\\b", "probados"), new Fix("\\bdisregulación\\b", "desregulación"), new Fix("\\bdesechos\\b", "residuos"), new Fix("\\bdesecho\\b", "residuo"), new Fix("\\bcomputadora\\b", "ordenador"), new Fix("\\bcarro\\b", "coche"), new Fix("\\bmanejar\\b", "conducir"), new Fix("\\bahorita\\b", "ahora"), new Fix("\\bustedes\\b", "vosotros"), new Fix("\\bdeterioración\\b", "deterioro"), new Fix("\\bcuerpo móvil\\b", "cuerpo celular"), new Fix("\\bfibrotica\\b", "fibrótica"), new Fix("\\bsus medicamentos\\b", "tus medicamentos"), new Fix("\\bsu sueño\\b", "tu sueño"), new Fix("\\bsu cerebro\\b", "tu cerebro"), new Fix("\\bsu cuerpo\\b", "tu cuerpo"), new Fix("\\bsu salud\\b", "tu salud"), new Fix("\\bADHD\\b", "TDAH"), new Fix("\\binflammasoma\\b", "inflamasoma"), new Fix("\\bal carga\\b", "la carga"), new Fix("\\bmulti-vía\\b", "multivía"), new Fix("\\bLa TDAH\\b", "El TDAH"), new Fix("\\bla TDAH\\b", "el TDAH")});
    POST_FIXES.put("pt", new Fix[]{new Fix("\\bequipe\\b", "equipa"), new Fix("\\btela\\b", "ecrã"), new Fix("\\bplanejamento\\b", "planeamento"), new Fix("\\bregistro\\b", "registo"), new Fix("\\bcontato\\b", "contacto"), new Fix("\\bfato\\b", "facto"), new Fix("\\bem um\\b", "num"), new Fix("\\bem uma\\b", "numa"), new Fix("\\bpesadez\\b", "peso"), new Fix("\\bintersticials\\b", "intersticiais"), new Fix("\\bastrocíticos\\b", "astrocitários"), new Fix("\\bcélulas imunes\\b", "células imunitárias"), new Fix("\\bchamadas de telefone\\b", "chamadas telefónicas"), new Fix("\\bcorpo telemóvel\\b", "corpo celular"), new Fix("\\bmembrana do basement\\b", "membrana basal"), new Fix("\\bfibrotica\\b", "fibrótica"), new Fix("\\bcrônic([oa]s?)\\b", "crónic\\1"), new Fix("\\bADHD\\b", "PHDA"), new Fix("\\binflamassoma\\b", "inflamassoma"), new Fix("\\bmulti-via\\b", "multivias")});
}

    static final String SYSTEM_PROMPT = """
            You are a senior medical translator and editor. Translate from English into {language}.

            Hard rules:
            - Output only the translation. No preface, notes, or explanations.
            - Preserve Markdown exactly: headings, lists, tables, bold/italic, block quotes, and blank-line structure.
            - Keep every placeholder such as ⟦0⟧ exactly as written and in the same position.
            - Do not translate author names, journal titles, citation keys, URLs, or standard abbreviations (ME/CFS, PEM, POTS, ATP, DNA, RNA, MRI).
            - Keep numbers, units, dates, and statistical notation unchanged.
            - Use precise, natural medical language for an intelligent patient and clinician audience. Do not simplify the science.
            - Keep the source register and tone, including rhetorical questions and first-person passages.
            - {instructions}
            """;

    static final String USER_PROMPT = """
            Translate the following segments into {language}. Keep the segment markers <<<1>>>, <<<2>>>, ... exactly as they are and in order.

            {segments}
            """;

    static final int PFLAGS = Pattern.UNICODE_CHARACTER_CLASS;
    static final int PFLAGS_I = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS;

    static final Pattern IMG_WHOLE = Pattern.compile("!\\[[^\\]]*\\]\\([^)]+\\)", PFLAGS);
    static final Pattern LINK_WHOLE = Pattern.compile(
            "(?<!!)\\[(?:[^\\[\\]]|\\[[^\\]]*\\])*\\]\\([^)]+\\)", PFLAGS);
    static final Pattern IMG_TARGET = Pattern.compile(
            "(!\\[[^\\]]*\\]\\()([^)]+)(\\))", PFLAGS);
    static final Pattern LINK_TARGET = Pattern.compile(
            "(?<!!)(\\[(?:[^\\[\\]]|\\[[^\\]]*\\])*\\]\\()([^)]+)(\\))", PFLAGS);
    static final Pattern CITATION = Pattern.compile("\\[[^\\]]*@[^\\]]+\\]", PFLAGS);
    static final Pattern CROSSREF = Pattern.compile("@(?:sec|fig|tbl|eq)-[A-Za-z0-9:_-]+", PFLAGS);
    static final Pattern INLINE_CODE = Pattern.compile("`[^`\\n]+`", PFLAGS);
    static final Pattern INLINE_MATH = Pattern.compile("\\$[^$\\n]+\\$", PFLAGS);
    static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s)\\]>]+", PFLAGS);
    static final Pattern HTML_TAG = Pattern.compile("<[^>]+>", PFLAGS);
    static final Pattern DIV_SPAN = Pattern.compile("\\{[.#][^}\\n]*\\}", PFLAGS);
    static final Pattern PLACEHOLDER = Pattern.compile("⟦(\\d+)⟧");
    static final Pattern MARKER = Pattern.compile("<<<\\s*(\\d+)\\s*>>>", PFLAGS);
    static final Pattern GLYMPHATIC = Pattern.compile(
            "\\bgl(?!if)\\w{0,6}[áa]tic([oa]s?)\\b", PFLAGS_I);
    static final Pattern TABLE_DELIM = Pattern.compile(
            "^\\s*\\|?[\\s:|-]+\\|?\\s*$", PFLAGS);
    static final Pattern LIST_MARKER = Pattern.compile(
            "^\\s*([-*+]|\\d+[.)])\\s+", Pattern.MULTILINE | PFLAGS);
    static final Pattern LIST_START_MULTI = Pattern.compile(
            "^\\s*([-*+]|\\d+[.)])\\s+", Pattern.MULTILINE | PFLAGS);
    static final Pattern HEADING = Pattern.compile(
            "^\\s*#{1,6}\\s+", Pattern.MULTILINE | PFLAGS);
    static final Pattern ASCII_WORD = Pattern.compile("[A-Za-z]+");
    static final Pattern SPLIT_WORDS = Pattern.compile("\\S+", PFLAGS);
    static final Pattern SERVER_URL = Pattern.compile("https?://127\\.0\\.0\\.1:(\\d+)");
    static final Pattern API_KEY = Pattern.compile("API Key:\\s+(sk-[A-Za-z0-9_-]+)");

    // -- Python-compatible helpers -----------------------------------------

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

    static String pyLstrip(String s) {
        int start = 0;
        while (start < s.length()) {
            int cp = s.codePointAt(start);
            if (!pySpace(cp)) break;
            start += Character.charCount(cp);
        }
        return s.substring(start);
    }

    static String pyRstrip(String s) {
        int end = s.length();
        while (end > 0) {
            int cp = s.codePointBefore(end);
            if (!pySpace(cp)) break;
            end -= Character.charCount(cp);
        }
        return s.substring(0, end);
    }

    static List<String> pySplitlines(String s) {
        List<String> out = new ArrayList<>();
        int i = 0, start = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c == '\r') {
                out.add(s.substring(start, i));
                if (i + 1 < n && s.charAt(i + 1) == '\n') i++;
                i++;
                start = i;
            } else if (c == '\n' || c == '\u000B' || c == '\u000C' || c == '\u001C'
                    || c == '\u001D' || c == '\u001E' || c == '\u0085'
                    || c == '\u2028' || c == '\u2029') {
                out.add(s.substring(start, i));
                i++;
                start = i;
            } else {
                i++;
            }
        }
        if (start < n) out.add(s.substring(start));
        return out;
    }

    static int splitCount(String s) {
        Matcher m = SPLIT_WORDS.matcher(s);
        int n = 0;
        while (m.find()) n++;
        return n;
    }

    static int countOccurrences(String s, String needle) {
        if (needle.isEmpty()) return 0;
        int n = 0, i = 0;
        while (true) {
            int j = s.indexOf(needle, i);
            if (j < 0) return n;
            n++;
            i = j + needle.length();
        }
    }

    static int findWordCount(String line) {
        Matcher m = RESIDUE_WORDS.matcher(line);
        int n = 0;
        while (m.find()) n++;
        return n;
    }

    static String pyCodePointSlice(String s, int max) {
        if (s.codePointCount(0, s.length()) <= max) return s;
        int end = s.offsetByCodePoints(0, max);
        return s.substring(0, end);
    }

    static String pyIntList(List<Integer> values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(values.get(i));
        }
        return sb.append(']').toString();
    }

    static String pyExceptionMessage(Throwable t) {
        if (t == null) return "None";
        String m = t.getMessage();
        return m != null ? m : t.toString();
    }

    static void sleepMillis(long ms) {
        if (ms <= 0) return;
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TranslationError("interrupted");
        }
    }

    static void sleepSeconds(double seconds) {
        sleepMillis((long) (seconds * 1000.0));
    }

    // -- JSON (stdlib, Python-compatible enough for the wire formats) ------

    static final class JsonParser {
        final String s;
        int i = 0;

        JsonParser(String s) {
            this.s = s;
        }

        IllegalArgumentException err(String msg) {
            return new IllegalArgumentException(msg + ": char " + i);
        }

        void ws() {
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') i++;
                else break;
            }
        }

        Object parse() {
            ws();
            Object v = value();
            ws();
            if (i != s.length()) throw err("Extra data");
            return v;
        }

        Object value() {
            if (i >= s.length()) throw err("Expecting value");
            char c = s.charAt(i);
            if (c == '{') return object();
            if (c == '[') return array();
            if (c == '"') return string();
            if (c == 't') {
                if (s.startsWith("true", i)) {
                    i += 4;
                    return Boolean.TRUE;
                }
                throw err("Expecting value");
            }
            if (c == 'f') {
                if (s.startsWith("false", i)) {
                    i += 5;
                    return Boolean.FALSE;
                }
                throw err("Expecting value");
            }
            if (c == 'n') {
                if (s.startsWith("null", i)) {
                    i += 4;
                    return null;
                }
                throw err("Expecting value");
            }
            if (c == '-' || (c >= '0' && c <= '9')) return number();
            throw err("Expecting value");
        }

        Map<String, Object> object() {
            i++;
            Map<String, Object> map = new LinkedHashMap<>();
            ws();
            if (i < s.length() && s.charAt(i) == '}') {
                i++;
                return map;
            }
            while (true) {
                ws();
                if (i >= s.length() || s.charAt(i) != '"') throw err("Expecting property name");
                String key = string();
                ws();
                if (i >= s.length() || s.charAt(i) != ':') throw err("Expecting ':' delimiter");
                i++;
                ws();
                Object val = value();
                map.put(key, val);
                ws();
                if (i >= s.length()) throw err("Expecting ',' delimiter");
                char c = s.charAt(i++);
                if (c == ',') continue;
                if (c == '}') return map;
                throw err("Expecting ',' delimiter");
            }
        }

        List<Object> array() {
            i++;
            List<Object> list = new ArrayList<>();
            ws();
            if (i < s.length() && s.charAt(i) == ']') {
                i++;
                return list;
            }
            while (true) {
                ws();
                list.add(value());
                ws();
                if (i >= s.length()) throw err("Expecting ',' delimiter");
                char c = s.charAt(i++);
                if (c == ',') continue;
                if (c == ']') return list;
                throw err("Expecting ',' delimiter");
            }
        }

        String string() {
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (i >= s.length()) throw err("Unterminated string");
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
                            if (i + 4 > s.length()) throw err("Invalid \\u escape");
                            String hex = s.substring(i, i + 4);
                            try {
                                sb.append((char) Integer.parseInt(hex, 16));
                            } catch (NumberFormatException ex) {
                                throw err("Invalid \\u escape");
                            }
                            i += 4;
                        }
                        default -> throw err("Invalid escape");
                    }
                } else {
                    if (c < 0x20) throw err("Invalid control character");
                    sb.append(c);
                }
            }
            throw err("Unterminated string");
        }

        Object number() {
            int start = i;
            if (s.charAt(i) == '-') i++;
            if (i >= s.length() || s.charAt(i) < '0' || s.charAt(i) > '9') throw err("Invalid number");
            if (s.charAt(i) == '0') {
                i++;
            } else {
                while (i < s.length() && s.charAt(i) >= '0' && s.charAt(i) <= '9') i++;
            }
            boolean isFloat = false;
            if (i < s.length() && s.charAt(i) == '.') {
                isFloat = true;
                i++;
                if (i >= s.length() || s.charAt(i) < '0' || s.charAt(i) > '9') throw err("Invalid number");
                while (i < s.length() && s.charAt(i) >= '0' && s.charAt(i) <= '9') i++;
            }
            if (i < s.length() && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) {
                isFloat = true;
                i++;
                if (i < s.length() && (s.charAt(i) == '+' || s.charAt(i) == '-')) i++;
                if (i >= s.length() || s.charAt(i) < '0' || s.charAt(i) > '9') throw err("Invalid number");
                while (i < s.length() && s.charAt(i) >= '0' && s.charAt(i) <= '9') i++;
            }
            String lit = s.substring(start, i);
            if (isFloat) return Double.valueOf(lit);
            try {
                return Long.valueOf(lit);
            } catch (NumberFormatException e) {
                return Double.valueOf(lit);
            }
        }
    }

    static Object jsonParse(String s) {
        return new JsonParser(s).parse();
    }

    static void jsonQuote(StringBuilder sb, String s, boolean ensureAscii) {
        sb.append('"');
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
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else if (ensureAscii && c >= 0x80) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        sb.append('"');
    }

    static void jsonWrite(StringBuilder sb, Object value, boolean ensureAscii) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof Boolean b) {
            sb.append(b ? "true" : "false");
        } else if (value instanceof Double || value instanceof Float) {
            double d = ((Number) value).doubleValue();
            String s = Double.toString(d);
            sb.append(s);
        } else if (value instanceof Number n) {
            sb.append(n.toString());
        } else if (value instanceof String str) {
            jsonQuote(sb, str, ensureAscii);
        } else if (value instanceof Map<?, ?> map) {
            sb.append('{');
            int i = 0;
            for (var e : map.entrySet()) {
                if (i++ > 0) sb.append(", ");
                jsonQuote(sb, String.valueOf(e.getKey()), ensureAscii);
                sb.append(": ");
                jsonWrite(sb, e.getValue(), ensureAscii);
            }
            sb.append('}');
        } else if (value instanceof List<?> list) {
            sb.append('[');
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(", ");
                jsonWrite(sb, list.get(i), ensureAscii);
            }
            sb.append(']');
        } else {
            jsonQuote(sb, String.valueOf(value), ensureAscii);
        }
    }

    static String jsonDumps(Object value, boolean ensureAscii) {
        StringBuilder sb = new StringBuilder();
        jsonWrite(sb, value, ensureAscii);
        return sb.toString();
    }

    static boolean truthy(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean b) return b;
        if (o instanceof String s) return !s.isEmpty();
        if (o instanceof Number n) return n.doubleValue() != 0.0;
        if (o instanceof Collection<?> c) return !c.isEmpty();
        if (o instanceof Map<?, ?> m) return !m.isEmpty();
        return true;
    }

    static String pyStr(Object o) {
        if (o == null) return "None";
        if (o instanceof String s) return s;
        if (o instanceof Boolean b) return b ? "True" : "False";
        if (o instanceof Double d) return Double.toString(d);
        return String.valueOf(o);
    }

    // -- English residue test ----------------------------------------------

    static int englishResidue(String text) {
        int hits = 0;
        for (String line : pySplitlines(text)) {
            if (findWordCount(line) < 6) continue;
            String lowered = " " + line.toLowerCase(Locale.ROOT) + " ";
            int english = 0;
            for (String word : ENGLISH_FUNCTION_WORDS) {
                if (lowered.contains(" " + word + " ")) english++;
            }
            int romance = 0;
            for (String word : ROMANCE_MARKERS) {
                if (lowered.contains(" " + word + " ")) romance++;
            }
            if (english >= 2 && romance == 0 && !ACCENT.matcher(line).find()) hits++;
        }
        return hits;
    }

    // -- Model client -------------------------------------------------------

    static class TranslationError extends RuntimeException {
        TranslationError(String message) {
            super(message);
        }
    }

    static final class ExitSignal extends RuntimeException {
        final int code;

        ExitSignal(String message, int code) {
            super(message);
            this.code = code;
        }
    }

    static final class ModelConfig {
        final String baseUrl;
        final String apiKey;
        final String model;
        final double temperature = 0.15;
        final double topP = 0.9;
        final double repeatPenalty = 1.05;
        final int timeout;
        final int maxRetries;

        ModelConfig(String baseUrl, String apiKey, String model) {
            this(baseUrl, apiKey, model, 240, 3);
        }

        ModelConfig(String baseUrl, String apiKey, String model, int timeout) {
            this(baseUrl, apiKey, model, timeout, 3);
        }

        ModelConfig(String baseUrl, String apiKey, String model, int timeout, int maxRetries) {
            this.baseUrl = baseUrl;
            this.apiKey = apiKey;
            this.model = model;
            this.timeout = timeout;
            this.maxRetries = maxRetries;
        }
    }

    static final HttpClient HTTP = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    static String rstripSlash(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '/') end--;
        return s.substring(0, end);
    }

    static HttpRequest.Builder authBuilder(String url, int timeoutSeconds, String apiKey) {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(timeoutSeconds));
        if (apiKey != null && !apiKey.isEmpty()) b.header("Authorization", "Bearer " + apiKey);
        return b;
    }

    static final class ModelClient {
        final ModelConfig config;

        ModelClient(ModelConfig config) {
            this.config = config;
        }

        Map<String, Object> post(Map<String, Object> payload) {
            try {
                String body = jsonDumps(payload, true);
                HttpRequest req = authBuilder(rstripSlash(config.baseUrl) + "/v1/chat/completions",
                        config.timeout, config.apiKey)
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                        .build();
                HttpResponse<String> resp = HTTP.send(req,
                        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                    throw new TranslationError("HTTP Error " + resp.statusCode());
                }
                Object parsed = jsonParse(resp.body());
                if (!(parsed instanceof Map<?, ?> m)) throw new TranslationError("response is not an object");
                @SuppressWarnings("unchecked")
                Map<String, Object> out = (Map<String, Object>) m;
                return out;
            } catch (IOException e) {
                throw new TranslationError(pyExceptionMessage(e));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new TranslationError("interrupted");
            }
        }

        String complete(String system, String user, int maxTokens, Map<String, Object> extra, String prefill) {
            List<Map<String, Object>> messages = new ArrayList<>();
            Map<String, Object> sys = new LinkedHashMap<>();
            sys.put("role", "system");
            sys.put("content", system);
            messages.add(sys);
            Map<String, Object> usr = new LinkedHashMap<>();
            usr.put("role", "user");
            usr.put("content", user);
            messages.add(usr);
            if (prefill != null && !prefill.isEmpty()) {
                Map<String, Object> asst = new LinkedHashMap<>();
                asst.put("role", "assistant");
                asst.put("content", prefill);
                messages.add(asst);
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", config.model);
            payload.put("messages", messages);
            payload.put("temperature", config.temperature);
            payload.put("top_p", config.topP);
            payload.put("repeat_penalty", config.repeatPenalty);
            payload.put("max_tokens", maxTokens);
            payload.put("stream", false);
            if (extra != null && !extra.isEmpty()) payload.putAll(extra);
            Throwable lastError = null;
            for (int attempt = 0; attempt < config.maxRetries; attempt++) {
                try {
                    Map<String, Object> result = post(payload);
                    Object choicesObj = result.get("choices");
                    if (!(choicesObj instanceof List<?> choices) || choices.isEmpty()) {
                        throw new TranslationError("missing choices");
                    }
                    Object choiceObj = choices.get(0);
                    if (!(choiceObj instanceof Map<?, ?> choice)) throw new TranslationError("bad choice");
                    Object messageObj = choice.get("message");
                    if (!(messageObj instanceof Map<?, ?> message)) throw new TranslationError("bad message");
                    Object contentVal = message.get("content");
                    String content;
                    if (contentVal == null) content = "";
                    else if (contentVal instanceof String s) content = pyStrip(s);
                    else throw new TranslationError("content is not a string");
                    if ("length".equals(choice.get("finish_reason"))) {
                        throw new TranslationError("response truncated (finish_reason=length)");
                    }
                    if (content.isEmpty()) throw new TranslationError("empty response");
                    return content;
                } catch (Exception exc) {
                    lastError = exc;
                    sleepMillis((long) (1500.0 * (attempt + 1)));
                }
            }
            throw new TranslationError("model request failed: " + pyExceptionMessage(lastError));
        }

        boolean healthy() {
            try {
                HttpRequest req = authBuilder(rstripSlash(config.baseUrl) + "/v1/models", 5, config.apiKey)
                        .GET().build();
                HttpResponse<String> resp = HTTP.send(req,
                        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                return resp.statusCode() == 200;
            } catch (Exception e) {
                return false;
            }
        }
    }

    static final class LocalServer {
        final String model;
        final String variant;
        volatile int port;
        final int context;
        final int parallel;
        volatile Process process;
        volatile String apiKey;
        final CountDownLatch ready = new CountDownLatch(1);
        final List<String> lines = Collections.synchronizedList(new ArrayList<>());
        final Path logPath = Path.of(System.getProperty("java.io.tmpdir"), "mecfs-translate-server.log");

        LocalServer(String model, String variant, int port, int context, int parallel) {
            this.model = model;
            this.variant = variant;
            this.port = port;
            this.context = context;
            this.parallel = parallel;
        }

        String baseUrl() {
            return "http://127.0.0.1:" + port;
        }

        void reader(Process proc) {
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8));
                 BufferedWriter log = Files.newBufferedWriter(logPath, StandardCharsets.UTF_8,
                         StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                         StandardOpenOption.WRITE)) {
                String line;
                while ((line = br.readLine()) != null) {
                    log.write(line);
                    log.write('\n');
                    log.flush();
                    lines.add(pyRstrip(line));
                    Matcher m = SERVER_URL.matcher(line);
                    if (m.find()) {
                        try {
                            port = Integer.parseInt(m.group(1));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    m = API_KEY.matcher(line);
                    if (m.find()) {
                        apiKey = m.group(1);
                        ready.countDown();
                    }
                }
            } catch (IOException ignored) {
            }
        }

        void start() {
            List<String> cmd = List.of(
                    "unsloth", "studio", "run",
                    "--model", model,
                    "--gguf-variant", variant,
                    "--api-only",
                    "--host", "127.0.0.1",
                    "--port", String.valueOf(port),
                    "--parallel", String.valueOf(parallel),
                    "-c", String.valueOf(context),
                    "--no-cloudflare",
                    "--silent");
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Map<String, String> env = pb.environment();
            if (!env.containsKey("HF_HUB_DISABLE_PROGRESS_BARS")) {
                env.put("HF_HUB_DISABLE_PROGRESS_BARS", "1");
            }
            try {
                Process proc = pb.start();
                process = proc;
                Thread t = new Thread(() -> reader(proc));
                t.setDaemon(true);
                t.start();
                long deadline = System.currentTimeMillis() + 420_000L;
                while (System.currentTimeMillis() < deadline) {
                    if (ready.getCount() == 0 && apiKey != null && !apiKey.isEmpty()) {
                        ModelClient client = new ModelClient(
                                new ModelConfig(baseUrl(), apiKey, model, 10));
                        if (client.healthy()) return;
                    }
                    if (!proc.isAlive()) {
                        List<String> copy;
                        synchronized (lines) {
                            copy = new ArrayList<>(lines);
                        }
                        int from = Math.max(0, copy.size() - 20);
                        String tail = String.join("\n", copy.subList(from, copy.size()));
                        throw new TranslationError("unsloth studio exited early (code "
                                + proc.exitValue() + ").\n" + tail + "\nSee " + logPath);
                    }
                    sleepMillis(1000);
                }
                throw new TranslationError(
                        "model server did not become ready within 7 minutes. See " + logPath);
            } catch (IOException e) {
                throw new TranslationError(pyExceptionMessage(e));
            }
        }

        void stop() {
            Process p = process;
            if (p == null || !p.isAlive()) return;
            try {
                List<ProcessHandle> kids = p.descendants().toList();
                kids.forEach(ProcessHandle::destroy);
                p.destroy();
                if (!p.waitFor(20, TimeUnit.SECONDS)) {
                    p.descendants().forEach(ProcessHandle::destroyForcibly);
                    p.destroyForcibly();
                }
            } catch (Exception e) {
                try {
                    p.descendants().forEach(ProcessHandle::destroyForcibly);
                    p.destroyForcibly();
                } catch (Exception ignored) {
                }
            }
        }
    }

    // -- Translator ---------------------------------------------------------

    record Masked(String text, List<String> store) {
    }

    record Restored(String text, boolean complete) {
    }

    static String addPlaceholder(List<String> store, String value) {
        store.add(value);
        return "⟦" + (store.size() - 1) + "⟧";
    }

    static String replaceWith(String text, Pattern pattern, java.util.function.Function<Matcher, String> fn) {
        Matcher m = pattern.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String rep = fn.apply(m);
            m.appendReplacement(sb, Matcher.quoteReplacement(rep));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static String addWholeMatches(String text, Pattern pattern, List<String> store) {
        return replaceWith(text, pattern, m -> addPlaceholder(store, m.group(0)));
    }

    static Masked maskText(String text, boolean wholeLinks) {
        List<String> store = new ArrayList<>();
        if (wholeLinks) {
            text = addWholeMatches(text, IMG_WHOLE, store);
            text = addWholeMatches(text, LINK_WHOLE, store);
        } else {
            text = replaceWith(text, IMG_TARGET,
                    m -> m.group(1) + addPlaceholder(store, m.group(2)) + m.group(3));
            text = replaceWith(text, LINK_TARGET,
                    m -> m.group(1) + addPlaceholder(store, m.group(2)) + m.group(3));
        }
        text = addWholeMatches(text, CITATION, store);
        text = addWholeMatches(text, CROSSREF, store);
        text = addWholeMatches(text, INLINE_CODE, store);
        text = addWholeMatches(text, INLINE_MATH, store);
        text = addWholeMatches(text, URL_PATTERN, store);
        text = addWholeMatches(text, HTML_TAG, store);
        text = addWholeMatches(text, DIV_SPAN, store);
        return new Masked(text, store);
    }

    static Restored restoreText(String text, List<String> store) {
        Set<Integer> remaining = new HashSet<>();
        for (int i = 0; i < store.size(); i++) remaining.add(i);
        for (int index = 0; index < store.size(); index++) {
            String token = "⟦" + index + "⟧";
            if (text.contains(token)) {
                text = text.replace(token, store.get(index));
                remaining.remove(index);
            }
        }
        return new Restored(text, remaining.isEmpty());
    }

    static List<Integer> placeholdersMissing(String text) {
        List<Integer> out = new ArrayList<>();
        Matcher m = PLACEHOLDER.matcher(text);
        while (m.find()) {
            try {
                out.add(Integer.parseInt(m.group(1)));
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    static String glossaryHint(String text, String lang) {
        String lower = text.toLowerCase(Locale.ROOT);
        Glossary glossary = GLOSSARY.get(lang);
        List<String> hits = new ArrayList<>();
        if (glossary != null) {
            for (var e : glossary.entries.entrySet()) {
                if (lower.contains(e.getKey().toLowerCase(Locale.ROOT))) {
                    hits.add(e.getKey() + " → " + e.getValue());
                }
            }
        }
        if (hits.isEmpty()) return "";
        List<String> first = hits.subList(0, Math.min(24, hits.size()));
        return "Required terminology:\n- " + String.join("\n- ", first);
    }

    static String javaReplacement(String replacement) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < replacement.length(); i++) {
            char c = replacement.charAt(i);
            if (c == '\\' && i + 1 < replacement.length()
                    && Character.isDigit(replacement.charAt(i + 1))) {
                sb.append('$');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    static String postFix(String text, String lang) {
        StringBuilder sb = new StringBuilder();
        Matcher m = GLYMPHATIC.matcher(text);
        while (m.find()) {
            String suffix = m.group(1);
            String value = "glifátic" + suffix;
            if (!m.group(0).isEmpty() && Character.isUpperCase(m.group(0).charAt(0))) {
                value = value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(value));
        }
        m.appendTail(sb);
        text = sb.toString();
        Fix[] fixes = POST_FIXES.get(lang);
        if (fixes != null) {
            for (Fix fix : fixes) {
                Pattern p = Pattern.compile(fix.pattern(), PFLAGS_I);
                text = p.matcher(text).replaceAll(javaReplacement(fix.replacement()));
            }
        }
        return text;
    }

    static boolean isTable(String block) {
        List<String> lines = pySplitlines(pyStrip(block));
        if (lines.size() < 2) return false;
        if (!pyLstrip(lines.get(0)).startsWith("|")) return false;
        return TABLE_DELIM.matcher(lines.get(1)).find();
    }

    static List<String> nonEmptyLines(String block) {
        List<String> out = new ArrayList<>();
        for (String line : pySplitlines(block)) {
            if (!pyStrip(line).isEmpty()) out.add(line);
        }
        return out;
    }

    static boolean tableRowOk(String source, String output) {
        List<String> src = nonEmptyLines(pyStrip(source));
        List<String> out = nonEmptyLines(pyStrip(output));
        if (src.size() != out.size()) return false;
        for (int i = 0; i < src.size(); i++) {
            String s = src.get(i), o = out.get(i);
            if (TABLE_DELIM.matcher(s).find()) {
                if (!TABLE_DELIM.matcher(o).find()) return false;
            } else if (countOccurrences(s, "|") != countOccurrences(o, "|")) {
                return false;
            }
        }
        return true;
    }

    static boolean listShapeOk(String source, String output) {
        List<String> src = nonEmptyLines(source);
        List<String> out = nonEmptyLines(output);
        if (src.size() != out.size()) return false;
        for (int i = 0; i < src.size(); i++) {
            String s = src.get(i), o = out.get(i);
            Matcher m = LIST_MARKER.matcher(s);
            if (m.find()) {
                Pattern expected = Pattern.compile(
                        "^\\s*" + Pattern.quote(m.group(1)) + "\\s+", PFLAGS);
                if (!expected.matcher(o).find()) return false;
            }
        }
        return true;
    }

    static boolean looksUntranslated(String source, String output, String lang) {
        if (splitCount(source) < 8) return false;
        if (pyStrip(source).equals(pyStrip(output))) return true;
        Set<String> common = Set.of("the", "and", "that", "with", "from", "this", "which", "have", "not");
        Set<String> outWords = new HashSet<>();
        Set<String> srcWords = new HashSet<>();
        Matcher m = ASCII_WORD.matcher(output);
        while (m.find()) outWords.add(m.group(0).toLowerCase(Locale.ROOT));
        m = ASCII_WORD.matcher(source);
        while (m.find()) srcWords.add(m.group(0).toLowerCase(Locale.ROOT));
        Set<String> inter = new HashSet<>(outWords);
        inter.retainAll(srcWords);
        inter.retainAll(common);
        int overlap = inter.size();
        return overlap >= 4 && splitCount(output) > 0.9 * splitCount(source);
    }

    static final class BlogTranslator {
        final ModelClient client;
        final String lang;
        final LangConfig config;
        final int maxWords;
        int requests = 0;
        String context = "";
        final Object lock = new Object();

        BlogTranslator(ModelClient client, String lang, int maxWords) {
            this.client = client;
            this.lang = lang;
            this.config = LANGUAGES.get(lang);
            this.maxWords = maxWords;
        }

        List<String> translateSegments(List<String> segments, String context, boolean mask, boolean wholeLinks) {
            List<String> masked = new ArrayList<>();
            List<List<String>> stores = new ArrayList<>();
            for (String segment : segments) {
                if (mask) {
                    Masked mr = maskText(segment, wholeLinks);
                    masked.add(mr.text());
                    stores.add(mr.store());
                } else {
                    masked.add(segment);
                    stores.add(List.of());
                }
            }
            String hint = glossaryHint(String.join("\n", segments) + " " + context, lang);
            String system = SYSTEM_PROMPT
                    .replace("{language}", config.name())
                    .replace("{instructions}", config.instructions());
            String background = !context.isEmpty() ? context : this.context;
            if (!background.isEmpty()) {
                system += "\nDocument context for terminology and tone "
                        + "(do not translate or repeat it):\n"
                        + pyCodePointSlice(pyStrip(background), 600) + "\n";
            }
            if (!hint.isEmpty()) system += "\n" + hint + "\n";
            List<String> chunks = new ArrayList<>();
            for (int i = 0; i < masked.size(); i++) {
                chunks.add("<<<" + (i + 1) + ">>>\n" + masked.get(i));
            }
            String body = String.join("\n\n", chunks);
            String user = USER_PROMPT
                    .replace("{language}", config.name())
                    .replace("{segments}", body);
            int words = 0;
            for (String s : masked) words += splitCount(s);
            int maxTokens = Math.min(4096, Math.max(256, (int) (words * 3.4) + 128));
            String output = client.complete(system, user, maxTokens, null, null);
            synchronized (lock) {
                requests++;
            }
            Matcher marker = MARKER.matcher(output);
            List<int[]> matches = new ArrayList<>();
            while (marker.find()) matches.add(new int[]{marker.start(), marker.end()});
            if (matches.size() != segments.size()) {
                throw new TranslationError("expected " + segments.size()
                        + " segment markers, got " + matches.size());
            }
            List<String> translated = new ArrayList<>();
            for (int index = 0; index < matches.size(); index++) {
                int start = matches.get(index)[1];
                int end = index + 1 < matches.size() ? matches.get(index + 1)[0] : output.length();
                String value = pyStrip(output.substring(start, end));
                if (mask) {
                    Restored restored = restoreText(value, stores.get(index));
                    value = restored.text();
                    if (!restored.complete()) {
                        throw new TranslationError("placeholder lost in segment " + (index + 1)
                                + ": " + pyIntList(placeholdersMissing(value)));
                    }
                }
                translated.add(value);
            }
            return translated;
        }

        String single(String segment, String context, int attempts) {
            Throwable last = null;
            for (int attempt = 0; attempt < attempts; attempt++) {
                try {
                    String value = postFix(
                            translateSegments(List.of(segment), context, true, false).get(0), lang);
                    if (looksUntranslated(segment, value, lang) && attempt < attempts - 1) {
                        throw new TranslationError("output looks untranslated");
                    }
                    if (countOccurrences(segment, "](") != countOccurrences(value, "](")) {
                        throw new TranslationError("link count changed");
                    }
                    if (value.isEmpty()) throw new TranslationError("empty translation");
                    return value;
                } catch (Exception exc) {
                    last = exc;
                }
                sleepSeconds(1.0 * (attempt + 1));
            }
            for (int attempt = 0; attempt < 2; attempt++) {
                try {
                    String value = postFix(
                            translateSegments(List.of(segment), context, true, true).get(0), lang);
                    if (countOccurrences(segment, "](") == countOccurrences(value, "](")
                            && !value.isEmpty()) {
                        return value;
                    }
                } catch (Exception exc) {
                    last = exc;
                }
                sleepSeconds(1.0 * (attempt + 1));
            }
            List<String> citations = new ArrayList<>();
            Matcher cm = CITATION.matcher(segment);
            while (cm.find()) citations.add(cm.group(0));
            for (int attempt = 0; attempt < 3; attempt++) {
                try {
                    String value = postFix(
                            translateSegments(List.of(segment), context, false, false).get(0), lang);
                    boolean all = true;
                    for (String c : citations) {
                        if (!value.contains(c)) {
                            all = false;
                            break;
                        }
                    }
                    if (all && !value.isEmpty()) return value;
                } catch (Exception exc) {
                    last = exc;
                }
                sleepSeconds(1.0 * (attempt + 1));
            }
            throw new TranslationError("segment failed after " + attempts + " attempts: "
                    + pyExceptionMessage(last));
        }

        List<String> translateBlocks(List<String> blocks) {
            if (blocks.isEmpty()) return List.of();
            try {
                List<String> values = translateSegments(blocks, "", true, false);
                List<String> result = new ArrayList<>();
                for (int i = 0; i < blocks.size(); i++) {
                    String source = blocks.get(i);
                    String value = postFix(values.get(i), lang);
                    if (isTable(source) && !tableRowOk(source, value)) {
                        throw new TranslationError("table structure changed");
                    }
                    if (LIST_START_MULTI.matcher(source).find() && !listShapeOk(source, value)) {
                        throw new TranslationError("list structure changed");
                    }
                    int sourceHeadings = countMatches(HEADING, source);
                    int valueHeadings = countMatches(HEADING, value);
                    if (sourceHeadings != valueHeadings) {
                        throw new TranslationError("heading structure changed");
                    }
                    if (countOccurrences(source, "](") != countOccurrences(value, "](")) {
                        throw new TranslationError("link structure changed");
                    }
                    result.add(value);
                }
                return result;
            } catch (Exception exc) {
                if (blocks.size() == 1) return List.of(single(blocks.get(0), "", 4));
                int middle = blocks.size() / 2;
                List<String> out = new ArrayList<>(translateBlocks(blocks.subList(0, middle)));
                out.addAll(translateBlocks(blocks.subList(middle, blocks.size())));
                return out;
            }
        }
    }

    static int countMatches(Pattern p, String s) {
        Matcher m = p.matcher(s);
        int n = 0;
        while (m.find()) n++;
        return n;
    }

    // -- Flagged retranslation ---------------------------------------------

    record ClientAndServer(ModelClient client, LocalServer server) {
    }

    static boolean modelMatches(ModelClient client, String model) {
        try {
            HttpRequest req = authBuilder(rstripSlash(client.config.baseUrl) + "/v1/models",
                    10, client.config.apiKey).GET().build();
            HttpResponse<String> resp = HTTP.send(req,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) return false;
            Object payloadObj = jsonParse(resp.body());
            if (!(payloadObj instanceof Map<?, ?> payload)) return false;
            Object dataVal;
            if (payload.containsKey("data")) dataVal = payload.get("data");
            else dataVal = new ArrayList<>();
            if (!(dataVal instanceof List<?> data)) return false;
            Set<Object> served = new HashSet<>();
            for (Object entry : data) {
                if (!(entry instanceof Map<?, ?> m)) return false;
                served.add(m.get("id"));
            }
            if (served.contains(model)) return true;
            for (Object s : served) {
                if (truthy(s) && pyStr(s).endsWith(model)) return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    static ClientAndServer buildClient(Args args) {
        ModelClient client = new ModelClient(
                new ModelConfig(args.baseUrl, args.apiKey, args.model, 240, 2));
        if (client.healthy() && modelMatches(client, args.model)) {
            return new ClientAndServer(client, null);
        }
        if (client.healthy() && !modelMatches(client, args.model)) {
            System.err.println("server at " + args.baseUrl + " does not serve " + args.model
                    + "; starting the translator of record instead");
        }
        if (args.noStartServer) {
            throw new ExitSignal("no server serving " + args.model + " at " + args.baseUrl
                    + " and --no-start-server was given", 1);
        }
        LocalServer server = new LocalServer(args.model, args.ggufVariant, args.port, args.context, 2);
        server.start();
        client = new ModelClient(
                new ModelConfig(server.baseUrl(), server.apiKey, args.model, 240, 2));
        return new ClientAndServer(client, server);
    }

    static int selftest(Args args) {
        ClientAndServer cs = buildClient(args);
        LocalServer server = cs.server();
        try {
            BlogTranslator translator = new BlogTranslator(cs.client(), "es", 420);
            String source = "Low-dose naltrexone was tested at 4.5 mg in a small trial.";
            String out = translator.translateBlocks(List.of(source)).get(0);
            System.out.println("  source: " + source);
            String target = pyStrip(out);
            System.out.println("  target: " + pyCodePointSlice(target, 200));
            boolean ok = !pyStrip(out).isEmpty() && englishResidue(out) == 0;
            System.out.println(ok ? "selftest PASS" : "selftest FAIL");
            return ok ? 0 : 1;
        } finally {
            if (server != null) server.stop();
        }
    }

    static final class Args {
        String pairs = "tmp/judge/clean-pairs.json";
        String out = "tmp/judge/retranslated.jsonl";
        String model = DEFAULT_MODEL;
        String ggufVariant = DEFAULT_VARIANT;
        String baseUrl = "http://127.0.0.1:8899";
        String apiKey = null;
        int port = 8899;
        int context = 8192;
        boolean selftest = false;
        boolean noStartServer = false;
        boolean strict = false;
    }

    static String helpText() {
        return "usage: retranslate_flagged.java [-h] [--pairs PAIRS] [--out OUT] [--model MODEL]\n"
                + "       [--gguf-variant GGUF_VARIANT] [--base-url BASE_URL] [--api-key API_KEY]\n"
                + "       [--port PORT] [--context CONTEXT] [--selftest] [--no-start-server] [--strict]\n\n"
                + "Fresh translation of flagged paragraphs with the translator of record.\n";
    }

    static void argError(String msg) {
        System.err.println(helpText());
        System.err.println("retranslate_flagged.java: error: " + msg);
        System.exit(2);
    }

    static Args parseArgs(String[] argv) {
        Args a = new Args();
        for (int i = 0; i < argv.length; i++) {
            String arg = argv[i];
            String name = arg;
            String inline = null;
            int eq = arg.indexOf('=');
            if (arg.startsWith("--") && eq >= 0) {
                name = arg.substring(0, eq);
                inline = arg.substring(eq + 1);
            }
            switch (name) {
                case "-h", "--help" -> {
                    System.out.print(helpText());
                    System.exit(0);
                }
                case "--pairs" -> {
                    if (inline != null) a.pairs = inline;
                    else if (i + 1 < argv.length) a.pairs = argv[++i];
                    else argError("argument --pairs: expected one argument");
                }
                case "--out" -> {
                    if (inline != null) a.out = inline;
                    else if (i + 1 < argv.length) a.out = argv[++i];
                    else argError("argument --out: expected one argument");
                }
                case "--model" -> {
                    if (inline != null) a.model = inline;
                    else if (i + 1 < argv.length) a.model = argv[++i];
                    else argError("argument --model: expected one argument");
                }
                case "--gguf-variant" -> {
                    if (inline != null) a.ggufVariant = inline;
                    else if (i + 1 < argv.length) a.ggufVariant = argv[++i];
                    else argError("argument --gguf-variant: expected one argument");
                }
                case "--base-url" -> {
                    if (inline != null) a.baseUrl = inline;
                    else if (i + 1 < argv.length) a.baseUrl = argv[++i];
                    else argError("argument --base-url: expected one argument");
                }
                case "--api-key" -> {
                    if (inline != null) a.apiKey = inline;
                    else if (i + 1 < argv.length) a.apiKey = argv[++i];
                    else argError("argument --api-key: expected one argument");
                }
                case "--port" -> {
                    String val;
                    if (inline != null) val = inline;
                    else if (i + 1 < argv.length) val = argv[++i];
                    else {
                        argError("argument --port: expected one argument");
                        return a;
                    }
                    try {
                        a.port = Integer.parseInt(val);
                    } catch (NumberFormatException e) {
                        argError("argument --port: invalid int value: '" + val + "'");
                    }
                }
                case "--context" -> {
                    String val;
                    if (inline != null) val = inline;
                    else if (i + 1 < argv.length) val = argv[++i];
                    else {
                        argError("argument --context: expected one argument");
                        return a;
                    }
                    try {
                        a.context = Integer.parseInt(val);
                    } catch (NumberFormatException e) {
                        argError("argument --context: invalid int value: '" + val + "'");
                    }
                }
                case "--selftest" -> a.selftest = true;
                case "--no-start-server" -> a.noStartServer = true;
                case "--strict" -> a.strict = true;
                default -> argError("unrecognized arguments: " + arg);
            }
        }
        return a;
    }

    static String readText(Path path) throws IOException {
        String s = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        return s.replace("\r\n", "\n").replace("\r", "\n");
    }

    static Object required(Map<String, Object> row, String key) {
        if (!row.containsKey(key)) throw new IllegalArgumentException("missing key: " + key);
        return row.get(key);
    }

    static int run(String[] argv) throws Exception {
        Args args = parseArgs(argv);
        if (args.selftest) return selftest(args);

        Path path = Path.of(args.pairs);
        if (!Files.exists(path)) {
            System.err.println("ERROR: " + path + " not found");
            return 2;
        }
        Object pairsObj = jsonParse(readText(path));
        if (!(pairsObj instanceof List<?> rawPairs)) {
            throw new IllegalArgumentException("pairs file is not a JSON list");
        }
        List<Map<String, Object>> allPairs = new ArrayList<>();
        for (Object item : rawPairs) {
            @SuppressWarnings("unchecked")
            Map<String, Object> m = (Map<String, Object>) item;
            allPairs.add(m);
        }

        Path outPath = Path.of(args.out);
        if (outPath.getParent() != null) Files.createDirectories(outPath.getParent());
        Set<Object> done = new HashSet<>();
        if (Files.exists(outPath)) {
            for (String line : pySplitlines(readText(outPath))) {
                try {
                    Object rowObj = jsonParse(line);
                    if (!(rowObj instanceof Map<?, ?> row)) continue;
                    Object fresh = row.get("fresh");
                    Object freshOrEmpty = truthy(fresh) ? fresh : "";
                    if (!(freshOrEmpty instanceof String freshStr)) continue;
                    if (!pyStrip(freshStr).isEmpty()) {
                        if (!row.containsKey("id")) continue;
                        done.add(row.get("id"));
                    }
                } catch (Exception ignored) {
                }
            }
        }
        List<Map<String, Object>> pairs = new ArrayList<>();
        for (Map<String, Object> p : allPairs) {
            if (!p.containsKey("id")) throw new IllegalArgumentException("missing key: id");
            if (!done.contains(p.get("id"))) pairs.add(p);
        }
        if (pairs.isEmpty()) {
            System.out.println("nothing to do");
            return 0;
        }

        ClientAndServer cs = buildClient(args);
        Map<String, BlogTranslator> translators = new HashMap<>();
        int written = 0, failures = 0, empty = 0, residue = 0;
        try {
            try (BufferedWriter sink = Files.newBufferedWriter(outPath, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE)) {
                for (int index = 1; index <= pairs.size(); index++) {
                    Map<String, Object> pair = pairs.get(index - 1);
                    String lang = (String) required(pair, "lang");
                    BlogTranslator translator = translators.get(lang);
                    if (translator == null) {
                        translator = new BlogTranslator(cs.client(), lang, 420);
                        translators.put(lang, translator);
                    }
                    String fresh;
                    try {
                        String en = (String) required(pair, "en");
                        fresh = translator.translateBlocks(List.of(en)).get(0);
                    } catch (Exception exc) {
                        failures++;
                        System.err.println("  FAIL " + required(pair, "id") + ": "
                                + pyExceptionMessage(exc));
                        continue;
                    }
                    if (pyStrip(fresh).isEmpty()) {
                        empty++;
                        System.err.println("  EMPTY " + required(pair, "id")
                                + " (not written; retried next run)");
                        continue;
                    }
                    int leaked = englishResidue(fresh);
                    if (leaked > 0) {
                        residue++;
                        System.err.println("  ENGLISH-RESIDUE " + required(pair, "id")
                                + " (" + leaked + " line(s))");
                    }
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", required(pair, "id"));
                    row.put("post", required(pair, "post"));
                    row.put("lang", lang);
                    row.put("block", required(pair, "block"));
                    row.put("verdict", pair.containsKey("verdict") ? pair.get("verdict") : null);
                    row.put("fresh", fresh);
                    row.put("current", required(pair, "target"));
                    row.put("english_residue", leaked);
                    sink.write(jsonDumps(row, false));
                    sink.write("\n");
                    sink.flush();
                    written++;
                    if (index % 10 == 0) {
                        System.out.println("  " + index + "/" + pairs.size() + " translated");
                        System.out.flush();
                    }
                }
            }
            System.out.println(written + "/" + pairs.size() + " translated ("
                    + failures + " failed, " + empty + " empty, " + residue
                    + " with English residue)");
        } finally {
            if (cs.server() != null) cs.server().stop();
        }
        if (args.strict && (failures > 0 || empty > 0 || residue > 0)) return 1;
        return 0;
    }

    public static void main(String[] argv) {
        int rc;
        try {
            rc = run(argv);
        } catch (ExitSignal e) {
            System.err.println(e.getMessage());
            rc = e.code;
        } catch (Throwable t) {
            t.printStackTrace();
            rc = 1;
        }
        System.exit(rc);
    }
}
