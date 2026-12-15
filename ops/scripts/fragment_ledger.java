// fragment_ledger.java — build a figure ledger that `fragment_drift.java` can gate.
//
// Port of ops/scripts/fragment_ledger.py to Java 25 single-file launcher form.
// Same CLI flags, same printed lines, same exit codes, byte-for-byte same ledger output.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces / extends: ops/scripts/fragment_ledger.py (Python; ported to Java 25).
//     It extends ops/scripts/fragment_drift.java's ledger format, it does not duplicate its verdicts.
//   Why: at the G0 decision gate of the adhd-menopause-dopamine-midlife cycle, a key-existence
//     check passed while three invented figures and one invented certainty were present in the
//     decision document. A check that verifies structure, not figures, misses fabrication.
//   Verify:
//     java ops/scripts/fragment_ledger.java --stream <slug> \
//         --doc tmp/synthesis-<slug>-<date>.md \
//         --out ops/research/fragments-<slug>-<date>.md
//     java ops/scripts/fragment_drift.java --strict ops/research/fragments-<slug>-<date>.md
//   Semantics:
//     This builder is informational (exit 0); the gate is fragment_drift.java --strict.

import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class fragment_ledger {
    static final int PYFLAGS = Pattern.UNICODE_CHARACTER_CLASS;
    static final int PYI = Pattern.UNICODE_CHARACTER_CLASS | Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

    static final String SENTINEL = "NOT-FOUND-IN-FILED-SOURCE this figure has no literal support in the source";
    static final Pattern NUM = Pattern.compile("(?<![\\w.])\\d{1,3}(?:,\\d{3})*(?:\\.\\d+)?(?![\\w])", PYFLAGS);
    static final Pattern KEYRE = Pattern.compile("`@?([A-Z][A-Za-z]+\\d{4}[A-Za-z]*)`", PYFLAGS);
    static final Pattern XREF = Pattern.compile(
        "\\[[^\\]]*\\]\\([^)]*\\)|\\b(?:sec|subsec|ch|line|fig|tab)[\\w-]*:\\s*\\d+(?:[-\u2013]\\s*\\d+)?", PYFLAGS);
    static final Pattern ALLOWED_EXPR = Pattern.compile("^[\\d+\\-*/(). ]+$", PYFLAGS);
    static final Pattern INTERNAL_REF = Pattern.compile(
        "(skill|summary|log|plan|appendix[- ]h|apph|checkpoint|sec|subsec|subsubsec|\u00a7|lines?|rows?|"
        + "tables?|round|rev|g0|g1|g2|g3|g4|phase|tier|fig|qa|ql|n\\s*\u2265|>\\s*=|<=)\\s*:\\s*$", PYI);
    static final Pattern IDENTIFIER = Pattern.compile(
        "(10\\.\\d{4,9}/|\\bdoi\\b|\\bpmid\\b|\\bpmcid\\b|\\bhttp\\b|\\barkat\\b|\\bark:)", PYI);
    static final Pattern DATE = Pattern.compile("\\b\\d{4}-\\d{1,2}-\\d{1,2}\\b", PYFLAGS);
    static final Pattern DROP_VOLUME_TAIL = Pattern.compile("^\\(\\s*\\d{1,3}\\)\\s*:", PYFLAGS);
    static final Pattern DROP_ISSUE_HEAD = Pattern.compile("\\(\\s*$", PYFLAGS);
    static final Pattern DROP_ISSUE_TAIL = Pattern.compile("^\\)\\s*:", PYFLAGS);
    static final Pattern DROP_LIST = Pattern.compile("^\\s*(?:[-*]|\\d{1,3}\\.)\\s*$", PYFLAGS);
    static final Pattern DROP_AFTER_LIST = Pattern.compile("^\\s*[.)]\\s", PYFLAGS);
    static final Pattern YEARISH = Pattern.compile("(1[89]\\d{2}|20\\d{2})", PYFLAGS);
    static final Pattern SCORE_MARKERS = Pattern.compile(
        "(certainty|cert\\b|score\\b|weight|raw\\b|discount|population 0\\.|bump|floor|cap\\b|tier|band|"
        + "corpus value|tier-insensitive|\u00d7|>=|<=|\u2264|\u2265|0\\.[0-9]{2}\\s*(gate|floor|line|band))", PYI);
    static final Pattern CLAUSE = Pattern.compile("[.;|]|\\bvs\\.?\\b|\\bm/s\\b", PYFLAGS);
    static final Pattern MULT = Pattern.compile(
        "(\\d\\.\\d{2,4})\\s*[\u00d7x]\\s*(?:weight\\s*)?(\\d\\.\\d{2,4})[^\\d]{0,24}(\\d\\.\\d{2,4})", PYFLAGS);
    static final Pattern ARTICLE = Pattern.compile("@article\\{(\\w+),(.*?)\\n\\}", PYFLAGS | Pattern.DOTALL);
    static final Pattern CERTAINTY = Pattern.compile("certainty\\s*=\\s*\\{([\\d.]+)\\}", PYFLAGS);
    static final Pattern SCORE_TABLE_NUM = Pattern.compile("(?<![\\w.])\\d\\.\\d{1,3}(?![\\w])", PYFLAGS);
    static final Pattern SEP_ROW = Pattern.compile("^\\s*\\|[\\s:|-]+\\|\\s*$", PYFLAGS);
    static final Pattern CERT_COL = Pattern.compile("cert|score|certainty", PYI);
    static final Pattern PROSE = Pattern.compile("[A-Za-z]");
    static final Pattern ADDEND = Pattern.compile("\\d[\\d,]*", PYFLAGS);

    static final int GATE_MIN_FRAGMENT = 15;

    static final Pattern TABLE_SEP = Pattern.compile("^\\s*\\|[\\s:|-]+\\|\\s*$", PYFLAGS);

    record StreamKeys(Set<String> keys, Set<String> allKeys, Map<String, String> certs) {}
    record PdfIndex(Map<String, String> pdf, Map<String, String> sidecar) {}
    record ArithRow(String key, String rawV, String wtV, String resV, String prod, String okmul, String bibstate) {}
    record Triple(String k, String f, String why) {}
    record Pair2(String a, String b) implements Comparable<Pair2> {
        public int compareTo(Pair2 o) {
            int c = a.compareTo(o.a);
            return c != 0 ? c : b.compareTo(o.b);
        }
    }
    record Harvest(String path, String text) {}
    record KeyPos(int pos, String key) {}
    record Cand(int dist, int pos, String key) {}
    record Block(int start, int end) {}
    record Value(boolean isInt, BigInteger iv, double dv) {
        static Value ofInt(BigInteger i) { return new Value(true, i, i.doubleValue()); }
        static Value ofDouble(double d) { return new Value(false, null, d); }
        double asDouble() { return isInt ? iv.doubleValue() : dv; }
    }

    static String cpSlice(String s, int from, int to) {
        int total = s.codePointCount(0, s.length());
        int a = Math.max(0, Math.min(total, from));
        int b = Math.max(a, Math.min(total, to));
        int ia = s.offsetByCodePoints(0, a);
        int ib = s.offsetByCodePoints(0, b);
        return s.substring(ia, ib);
    }

    static int cpLen(String s) {
        return s.codePointCount(0, s.length());
    }

    static boolean isPySpace(int cp) {
        return Character.isWhitespace(cp) || Character.isSpaceChar(cp)
            || cp == 0x85 || (cp >= 0x1c && cp <= 0x1f);
    }

    static String pyStrip(String s) {
        int n = s.length();
        int a = 0;
        while (a < n) {
            int cp = s.codePointAt(a);
            if (!isPySpace(cp)) break;
            a += Character.charCount(cp);
        }
        int b = n;
        while (b > a) {
            int cp = s.codePointBefore(b);
            if (!isPySpace(cp)) break;
            b -= Character.charCount(cp);
        }
        return s.substring(a, b);
    }

    static String pyLstrip(String s) {
        int n = s.length();
        int a = 0;
        while (a < n) {
            int cp = s.codePointAt(a);
            if (!isPySpace(cp)) break;
            a += Character.charCount(cp);
        }
        return s.substring(a);
    }

    static String pyRstrip(String s) {
        int b = s.length();
        while (b > 0) {
            int cp = s.codePointBefore(b);
            if (!isPySpace(cp)) break;
            b -= Character.charCount(cp);
        }
        return s.substring(0, b);
    }

    static String readText(String path, boolean replace) throws IOException {
        byte[] bytes = Files.readAllBytes(Paths.get(path));
        CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
            .onMalformedInput(replace ? CodingErrorAction.REPLACE : CodingErrorAction.REPORT)
            .onUnmappableCharacter(replace ? CodingErrorAction.REPLACE : CodingErrorAction.REPORT);
        String s;
        try {
            s = dec.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            throw new IOException(e);
        }
        if (s.indexOf('\r') >= 0) {
            s = s.replace("\r\n", "\n").replace("\r", "\n");
        }
        return s;
    }

    static String[] splitLines(String s) {
        return s.split("\n", -1);
    }

    static String pyStr(Object o) {
        return o == null ? "None" : o.toString();
    }

    static StreamKeys loadStreamKeys(String bibDir, String stream) throws IOException {
        Set<String> keys = new HashSet<>();
        Set<String> allKeys = new HashSet<>();
        Map<String, String> certs = new HashMap<>();
        Path root = Paths.get(bibDir);
        if (!Files.exists(root)) return new StreamKeys(keys, allKeys, certs);
        List<Path> files = new ArrayList<>();
        try (Stream<Path> st = Files.walk(root)) {
            st.filter(Files::isRegularFile).forEach(files::add);
        }
        files.sort(Comparator.comparing(Path::toString));
        for (Path f : files) {
            if (!f.getFileName().toString().endsWith(".bib")) continue;
            String txt = readText(f.toString(), false);
            Matcher m = ARTICLE.matcher(txt);
            while (m.find()) {
                String k = m.group(1);
                allKeys.add(k);
                String body = m.group(2);
                Matcher c = CERTAINTY.matcher(body);
                if (c.find()) certs.put(k, c.group(1));
                if (body.contains(stream)) keys.add(k);
            }
        }
        return new StreamKeys(keys, allKeys, certs);
    }

    static boolean isInternalRef(String clean, int start) {
        String windowBefore = cpSlice(clean, Math.max(0, start - 14), start);
        if (INTERNAL_REF.matcher(windowBefore).find()) return true;
        String win = cpSlice(clean, Math.max(0, start - 22), Math.min(cpLen(clean), start + 4));
        return IDENTIFIER.matcher(win).find();
    }

    static PdfIndex indexSources(String literature, Set<String> wanted) throws IOException {
        Map<String, String> pdf = new HashMap<>();
        Map<String, String> sidecar = new HashMap<>();
        Path lit = Paths.get(literature);
        if (!Files.exists(lit)) return new PdfIndex(pdf, sidecar);
        List<Path> all = new ArrayList<>();
        try (Stream<Path> st = Files.walk(lit)) {
            st.forEach(all::add);
        }
        all.sort(Comparator.comparing(Path::toString));
        for (Path dir : all) {
            if (!Files.isDirectory(dir)) continue;
            String base = dir.getFileName() == null ? "" : dir.getFileName().toString();
            if (!wanted.contains(base)) continue;
            List<String> fileNames = new ArrayList<>();
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
                for (Path p : ds) {
                    if (Files.isRegularFile(p)) fileNames.add(p.getFileName().toString());
                }
            }
            List<String> pdfs = new ArrayList<>();
            for (String f : fileNames) if (f.endsWith(".pdf")) pdfs.add(f);
            pdfs.sort(Comparator.naturalOrder());
            String named = base + ".pdf";
            if (pdfs.contains(named)) {
                pdf.put(base, dir.resolve(named).toString());
            } else if (!pdfs.isEmpty()) {
                pdf.put(base, dir.resolve(pdfs.get(0)).toString());
            }
            if (fileNames.contains("abstract.txt")) {
                sidecar.put(base, dir.resolve("abstract.txt").toString());
            }
        }
        for (Path f : all) {
            if (!Files.isRegularFile(f)) continue;
            String name = f.getFileName().toString();
            if (!name.endsWith(".pdf")) continue;
            String stem = name.substring(0, name.length() - 4);
            if (wanted.contains(stem) && !pdf.containsKey(stem)) {
                pdf.put(stem, f.toString());
            }
        }
        return new PdfIndex(pdf, sidecar);
    }

    static List<String> linesOf(String key, Map<String, String> pdf, Map<String, String> sidecar,
                                Map<String, List<String>> cache) {
        if (cache.containsKey(key)) return cache.get(key);
        List<String> out = null;
        if (pdf.containsKey(key)) {
            Path d = null;
            try {
                d = Files.createTempDirectory("fragment-ledger");
                Path p = d.resolve("t.txt");
                try {
                    ProcessBuilder pb = new ProcessBuilder("pdftotext", "-q", pdf.get(key), p.toString());
                    pb.inheritIO();
                    Process proc = pb.start();
                    proc.waitFor();
                } catch (Exception e) {
                    // keep parity: a missing pdftotext leaves out null
                }
                if (Files.exists(p)) {
                    String t = readText(p.toString(), true);
                    out = new ArrayList<>();
                    for (String line : splitLines(t)) {
                        String s = pyStrip(line);
                        if (!s.isEmpty()) out.add(s);
                    }
                }
            } catch (IOException e) {
                out = null;
            } finally {
                if (d != null) {
                    try {
                        Path p = d.resolve("t.txt");
                        Files.deleteIfExists(p);
                        Files.deleteIfExists(d);
                    } catch (IOException ignored) {
                    }
                }
            }
        }
        if (out == null && sidecar.containsKey(key)) {
            try {
                String t = readText(sidecar.get(key), true);
                out = new ArrayList<>();
                for (String line : splitLines(t)) {
                    String s = pyStrip(line);
                    if (!s.isEmpty()) out.add(s);
                }
            } catch (IOException e) {
                out = null;
            }
        }
        cache.put(key, out);
        return out;
    }

    static Set<String> variants(String tok) {
        String base = tok.replace(",", "").replace(" ", "");
        Set<String> out = new LinkedHashSet<>();
        out.add(tok);
        out.add(base);
        if (base.contains(".") && base.startsWith("0.")) out.add(base.substring(1));
        String groupedSp = "";
        String groupedCom = "";
        if (!base.contains(".") && base.length() > 3) {
            int n = base.length();
            for (int i = 0; i < n; i++) {
                char ch = base.charAt(n - 1 - i);
                groupedSp = ch + groupedSp;
                groupedCom = ch + groupedCom;
                if ((i + 1) % 3 == 0 && i + 1 < n) {
                    groupedSp = " " + groupedSp;
                    groupedCom = "," + groupedCom;
                }
            }
            out.add(groupedSp);
            out.add(groupedCom);
        }
        Set<String> res = new LinkedHashSet<>();
        for (String v : out) if (!v.isEmpty()) res.add(v);
        return res;
    }

    static boolean containsFig(String line, String tok) {
        for (String v : variants(tok)) {
            Pattern p = Pattern.compile(Pattern.quote(v));
            Matcher m = p.matcher(line);
            while (m.find()) {
                char before = m.start() > 0 ? line.charAt(m.start() - 1) : ' ';
                char after = m.end() < line.length() ? line.charAt(m.end()) : ' ';
                if (Character.isDigit(before) || Character.isDigit(after)) continue;
                return true;
            }
        }
        return false;
    }

    static Integer firstFigLine(List<String> body, String tok) {
        for (int i = 0; i < body.size(); i++) {
            if (containsFig(body.get(i), tok)) return i;
        }
        return null;
    }

    static String canonicalRendering(String tok, String line) {
        List<String> hits = new ArrayList<>();
        for (String v : variants(tok)) {
            if (containsFig(line, v)) hits.add(v);
        }
        if (hits.isEmpty()) return tok;
        hits.sort((a, b) -> {
            int c = Integer.compare(cpLen(b), cpLen(a));
            return c != 0 ? c : a.compareTo(b);
        });
        return hits.get(0);
    }

    static int proseLen(String s) {
        Matcher m = PROSE.matcher(s);
        int n = 0;
        while (m.find()) n++;
        return n;
    }

    static String pickFragment(List<String> body, int i, int minFrag, int minProse) {
        String frag = pyStrip(body.get(i));
        int k = i + 1;
        while (k < body.size() && (cpLen(frag) < minFrag || proseLen(frag) < minProse
                                   || cpLen(frag) < GATE_MIN_FRAGMENT)) {
            String nxt = pyStrip(body.get(k));
            if (!nxt.isEmpty()) frag = pyStrip(frag + " " + nxt);
            k++;
        }
        frag = pyStrip(frag);
        int cap = pyLstrip(body.get(i)).startsWith("|") ? 900 : 220;
        if (cpLen(frag) > cap) {
            frag = pyRstrip(cpSlice(frag, 0, cap));
        }
        return frag;
    }

    static boolean keepToken(String tok, String after, String before) {
        if (YEARISH.matcher(tok).matches()) return false;
        String tail = pyLstrip(after);
        String head = pyRstrip(before);
        if (DROP_VOLUME_TAIL.matcher(after).lookingAt()) return false;
        if (DROP_ISSUE_HEAD.matcher(head).find() && DROP_ISSUE_TAIL.matcher(after).lookingAt()) return false;
        if (DROP_AFTER_LIST.matcher(tail).lookingAt() && DROP_LIST.matcher(before).find()) return false;
        return true;
    }

    static boolean isScore(String clean, int start) {
        String near = cpSlice(clean, start, Math.min(cpLen(clean), start + 4));
        if (!near.contains(".")) return false;
        String window = cpSlice(clean, Math.max(0, start - 60),
            Math.min(cpLen(clean), start + 40));
        return SCORE_MARKERS.matcher(window).find();
    }

    static List<int[]> clauseSpans(String text) {
        List<int[]> spans = new ArrayList<>();
        int start = 0;
        Matcher m = CLAUSE.matcher(text);
        while (m.find()) {
            spans.add(new int[] { start, m.start() });
            start = m.end();
        }
        spans.add(new int[] { start, text.length() });
        List<int[]> out = new ArrayList<>();
        for (int[] s : spans) if (s[1] > s[0]) out.add(s);
        return out;
    }

    static List<String> ownersInWindow(String clean, int start, List<KeyPos> keysPresent,
                                       int before, int after) {
        int sa = 0, sb = clean.length();
        for (int[] sp : clauseSpans(clean)) {
            if (sp[0] <= start && start < sp[1]) { sa = sp[0]; sb = sp[1]; break; }
        }
        List<Cand> cands = new ArrayList<>();
        for (KeyPos kp : keysPresent) {
            if (sa <= kp.pos && kp.pos < sb) {
                cands.add(new Cand(Math.abs(kp.pos - start), kp.pos, kp.key));
            }
        }
        cands.sort((a, b) -> {
            int c = Integer.compare(a.dist, b.dist);
            if (c != 0) return c;
            c = Integer.compare(a.pos, b.pos);
            if (c != 0) return c;
            return a.key.compareTo(b.key);
        });
        if (cands.isEmpty()) return new ArrayList<>();
        Set<String> distinct = new HashSet<>();
        for (Cand c : cands) distinct.add(c.key);
        if (distinct.size() == 1) {
            List<String> r = new ArrayList<>();
            r.add(cands.get(0).key);
            return r;
        }
        List<Cand> beforeKeys = new ArrayList<>();
        for (Cand c : cands) if (c.pos < start) beforeKeys.add(c);
        if (!beforeKeys.isEmpty()) {
            List<String> r = new ArrayList<>();
            r.add(beforeKeys.get(beforeKeys.size() - 1).key);
            return r;
        }
        List<Cand> afterKeys = new ArrayList<>();
        for (Cand c : cands) if (c.pos >= start) afterKeys.add(c);
        List<String> r = new ArrayList<>();
        if (!afterKeys.isEmpty()) r.add(afterKeys.get(0).key);
        return r;
    }

    static List<String> globSorted(String pattern) {
        List<String> out = new ArrayList<>();
        String[] segs = pattern.split("/", -1);
        Path start = Paths.get(pattern.startsWith("/") ? "/" : ".");
        List<Path> frontier = new ArrayList<>();
        frontier.add(start);
        int idx = 0;
        boolean absolute = pattern.startsWith("/");
        if (absolute) idx = 1;
        for (; idx < segs.length; idx++) {
            String seg = segs[idx];
            List<Path> next = new ArrayList<>();
            boolean wild = seg.contains("*") || seg.contains("?") || seg.contains("[");
            for (Path base : frontier) {
                if (!wild) {
                    Path p = base.resolve(seg);
                    if (Files.exists(p)) next.add(p);
                } else {
                    if (!Files.isDirectory(base)) continue;
                    try (DirectoryStream<Path> ds = Files.newDirectoryStream(base)) {
                        PathMatcher pm = FileSystems.getDefault().getPathMatcher("glob:" + seg);
                        for (Path p : ds) {
                            if (pm.matches(p.getFileName())) next.add(p);
                        }
                    } catch (IOException ignored) {
                    }
                }
            }
            frontier = next;
        }
        for (Path p : frontier) {
            String s = p.toString();
            if (!absolute && s.startsWith("./")) s = s.substring(2);
            out.add(s);
        }
        out.sort(Comparator.naturalOrder());
        return out;
    }

    static String sha256Hex16(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                sb.append(String.format(Locale.ROOT, "%02x", d[i] & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static String formatG(Value v) {
        double d = v.asDouble();
        if (d == 0.0) return "0";
        BigDecimal bd = new BigDecimal(Double.toString(d));
        bd = bd.round(new MathContext(6, RoundingMode.HALF_EVEN));
        int exp = bd.precision() - bd.scale() - 1;
        if (exp >= -4 && exp < 6) {
            BigDecimal plain = bd.stripTrailingZeros();
            if (plain.scale() < 0) plain = plain.setScale(0);
            return plain.toPlainString();
        }
        BigDecimal mant = bd.movePointLeft(exp).stripTrailingZeros();
        String ms = mant.toPlainString();
        String sign = exp >= 0 ? "+" : "-";
        int ae = Math.abs(exp);
        String es = ae < 10 ? "0" + ae : Integer.toString(ae);
        return ms + "e" + sign + es;
    }

    static class ExprParser {
        String s;
        int pos = 0;
        ExprParser(String s) { this.s = s; }
        void skip() { while (pos < s.length() && s.charAt(pos) == ' ') pos++; }
        Value parse() {
            Value v = parseExpr();
            skip();
            return v;
        }
        Value parseExpr() {
            Value v = parseTerm();
            while (true) {
                skip();
                if (pos >= s.length()) break;
                char c = s.charAt(pos);
                if (c == '+' || c == '-') {
                    pos++;
                    Value r = parseTerm();
                    v = add(v, r, c == '+');
                } else break;
            }
            return v;
        }
        Value parseTerm() {
            Value v = parseFactor();
            while (true) {
                skip();
                if (pos >= s.length()) break;
                char c = s.charAt(pos);
                if (c == '*' || c == '/') {
                    pos++;
                    Value r = parseFactor();
                    v = mul(v, r, c == '*');
                } else break;
            }
            return v;
        }
        Value parseFactor() {
            skip();
            if (pos < s.length() && s.charAt(pos) == '+') { pos++; return parseFactor(); }
            if (pos < s.length() && s.charAt(pos) == '-') {
                pos++;
                Value v = parseFactor();
                return v.isInt() ? Value.ofInt(v.iv.negate()) : Value.ofDouble(-v.dv);
            }
            return parsePrimary();
        }
        Value parsePrimary() {
            skip();
            if (pos < s.length() && s.charAt(pos) == '(') {
                pos++;
                Value v = parseExpr();
                skip();
                if (pos < s.length() && s.charAt(pos) == ')') pos++;
                return v;
            }
            int st = pos;
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if ((c >= '0' && c <= '9') || c == '.') pos++;
                else break;
            }
            String tok = s.substring(st, pos);
            if (tok.contains(".")) return Value.ofDouble(Double.parseDouble(tok));
            return Value.ofInt(new BigInteger(tok));
        }
        static Value add(Value a, Value b, boolean plus) {
            if (a.isInt() && b.isInt()) return Value.ofInt(plus ? a.iv.add(b.iv) : a.iv.subtract(b.iv));
            return Value.ofDouble(plus ? a.asDouble() + b.asDouble() : a.asDouble() - b.asDouble());
        }
        static Value mul(Value a, Value b, boolean times) {
            if (times) {
                if (a.isInt() && b.isInt()) return Value.ofInt(a.iv.multiply(b.iv));
                return Value.ofDouble(a.asDouble() * b.asDouble());
            }
            return Value.ofDouble(a.asDouble() / b.asDouble());
        }
    }

    static int run(String[] args) {
        String stream = null;
        List<String> docs = new ArrayList<>();
        String[] appendix = null;
        String derivedPath = null;
        String out = null;
        String checkCommitted = null;
        boolean countScope = false;
        String bibDir = "src/main/typst/mecfs/bib";
        String literature = "Literature";
        int minFrag = 25;
        int minProse = 15;
        String scoreTable = "ops/research/literature-summary-{stream}-*.md";
        List<String> recordSpecs = new ArrayList<>();
        boolean failOnUncovered = false;
        String schemeConstants = "0.05,0.10,0.15,0.25,0.30,0.40,0.45,0.50,0.60,0.70,0.80,0.85,1.00";

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            String name = arg;
            String inline = null;
            if (arg.startsWith("--") && arg.contains("=")) {
                int eq = arg.indexOf('=');
                name = arg.substring(0, eq);
                inline = arg.substring(eq + 1);
            }
            switch (name) {
                case "--stream" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    stream = inline;
                }
                case "--doc" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    docs.add(inline);
                }
                case "--appendix" -> {
                    if (inline == null) {
                        if (i + 2 >= args.length) return usage();
                        appendix = new String[] { args[i + 1], args[i + 2] };
                        i += 2;
                    } else {
                        return usage();
                    }
                }
                case "--derived" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    derivedPath = inline;
                }
                case "--out" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    out = inline;
                }
                case "--check-committed" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    checkCommitted = inline;
                }
                case "--count-scope" -> countScope = true;
                case "--bib-dir" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    bibDir = inline;
                }
                case "--literature" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    literature = inline;
                }
                case "--min-frag" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    minFrag = Integer.parseInt(inline);
                }
                case "--min-prose" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    minProse = Integer.parseInt(inline);
                }
                case "--score-table" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    scoreTable = inline;
                }
                case "--record" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    recordSpecs.add(inline);
                }
                case "--fail-on-uncovered" -> failOnUncovered = true;
                case "--scheme-constants" -> {
                    if (inline == null) { if (++i >= args.length) return usage(); inline = args[i]; }
                    schemeConstants = inline;
                }
                default -> { return usage(); }
            }
        }
        if (stream == null) return usage();

        StreamKeys sk;
        try {
            sk = loadStreamKeys(bibDir, stream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Set<String> streamKeys = sk.keys();
        Set<String> allKeys = sk.allKeys();
        Map<String, String> bibCerts = sk.certs();

        Set<String> vocab = new HashSet<>(bibCerts.values());
        for (String f : globSorted(scoreTable.replace("{stream}", stream))) {
            String txt;
            try {
                txt = readText(f, true);
            } catch (IOException e) {
                continue;
            }
            Matcher m = SCORE_TABLE_NUM.matcher(txt);
            while (m.find()) vocab.add(m.group(0));
        }
        Set<String> scheme = new HashSet<>();
        for (String s : schemeConstants.split(",", -1)) {
            String t = pyStrip(s);
            if (!t.isEmpty()) scheme.add(t);
        }
        Map<String, String> records = new LinkedHashMap<>();
        for (String spec : recordSpecs) {
            for (String pair : spec.split(";", -1)) {
                int eq = pair.indexOf('=');
                String n, src;
                if (eq < 0) { n = pair; src = ""; }
                else { n = pair.substring(0, eq); src = pair.substring(eq + 1); }
                String ns = pyStrip(n);
                if (!ns.isEmpty()) {
                    String ss = pyStrip(src);
                    records.put(ns, ss.isEmpty() ? "(no source given)" : ss);
                }
            }
        }

        PdfIndex pidx;
        try {
            pidx = indexSources(literature, allKeys);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Map<String, String> pdf = pidx.pdf();
        Map<String, String> sidecar = pidx.sidecar();
        Map<String, List<String>> cache = new HashMap<>();
        Map<Pair2, String> derived = new HashMap<>();
        if (derivedPath != null && Files.isRegularFile(Paths.get(derivedPath))) {
            try {
                String dt = readText(derivedPath, false);
                for (String ln : splitLines(dt)) {
                    if (pyLstrip(ln).startsWith("#")) continue;
                    String[] parts = ln.split("\\|", -1);
                    if (parts.length == 3) {
                        for (int k = 0; k < 3; k++) parts[k] = pyStrip(parts[k]);
                        derived.put(new Pair2(parts[0], parts[1]), parts[2]);
                    }
                }
            } catch (IOException e) {
                // ignore unreadable derived file like an absent one
            }
        }

        List<Harvest> harvest = new ArrayList<>();
        for (String p : docs) {
            if (Files.isRegularFile(Paths.get(p))) {
                try {
                    harvest.add(new Harvest(p, readText(p, false)));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        if (appendix != null) {
            String label = appendix[0];
            String path = appendix[1];
            if (Files.isRegularFile(Paths.get(path))) {
                try {
                    String t = readText(path, false);
                    int i = t.indexOf(label);
                    harvest.add(new Harvest(path + " [" + label + "]", i >= 0 ? t.substring(i) : ""));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        Map<String, Set<String>> pairs = new TreeMap<>();
        Map<String, Set<String>> scoreRows = new TreeMap<>();
        Set<String> totalTokens = new HashSet<>();
        Map<String, Integer> numSites = new TreeMap<>();
        Map<String, Integer> numDropped = new TreeMap<>();
        List<ArithRow> arithRows = new ArrayList<>();
        Set<String> genericScores = new HashSet<>();
        Set<Pair2> recordRows = new TreeSet<>();
        List<Triple> uncovered = new ArrayList<>();

        for (Harvest h : harvest) {
            String path = h.path();
            String[] lines = splitLines(h.text());
            List<String> headers = new ArrayList<>();
            String prev = null;
            for (String ln : lines) {
                String clean = DATE.matcher(XREF.matcher(ln).replaceAll(" ")).replaceAll(" ");
                boolean prevSep = prev != null && SEP_ROW.matcher(prev).lookingAt();
                if (prevSep) headers = new ArrayList<>();
                if (SEP_ROW.matcher(ln).lookingAt()) {
                    headers = new ArrayList<>();
                    String src = prev != null ? prev : "";
                    for (String c : src.split("\\|", -1)) headers.add(pyStrip(c));
                }
                prev = ln;
                List<KeyPos> kp = new ArrayList<>();
                Matcher km = KEYRE.matcher(clean);
                while (km.find()) {
                    if (streamKeys.contains(km.group(1))) kp.add(new KeyPos(km.start(), km.group(1)));
                }
                boolean isRow = pyStrip(clean).startsWith("|");
                int[] starts = null;
                int cellCount = 0;
                if (isRow) {
                    String[] cells = clean.split("\\|", -1);
                    cellCount = cells.length;
                    starts = new int[cellCount];
                    int acc = 0;
                    for (int i = 0; i < cellCount; i++) {
                        starts[i] = acc;
                        acc += cpLen(cells[i]) + 1;
                    }
                }
                Matcher mm = MULT.matcher(clean);
                while (mm.find()) {
                    String rawV = mm.group(1);
                    String wtV = mm.group(2);
                    String resV = mm.group(3);
                    List<String> own = ownersInWindow(clean, mm.start(3), kp, 120, 60);
                    if (own.isEmpty()) {
                        Set<String> distinct = new HashSet<>();
                        for (KeyPos x : kp) distinct.add(x.key);
                        if (distinct.size() == 1) own = List.of(kp.get(0).key);
                    }
                    String key = own.isEmpty() ? "(unattributed)" : own.get(0);
                    double prodVal = Double.parseDouble(rawV) * Double.parseDouble(wtV);
                    double tol = 0.005 + 1e-9;
                    boolean okmulBool = Math.abs(prodVal - Double.parseDouble(resV)) <= tol;
                    String bibv = bibCerts.get(key);
                    boolean bibOk = bibv != null && Math.abs(Double.parseDouble(bibv) - Double.parseDouble(resV)) <= tol;
                    String prodStr = rawV + " x " + wtV + " = " + String.format(Locale.ROOT, "%.4f", prodVal);
                    String okmul = okmulBool ? "OK" : "MISMATCH";
                    String bibstate = bibOk ? "bib-agrees"
                        : ((bibv != null && !bibv.isEmpty()) ? "bib-disagrees" : "no-bib-value");
                    arithRows.add(new ArithRow(key, rawV, wtV, resV, prodStr, okmul, bibstate));
                }
                Matcher nm = NUM.matcher(clean);
                while (nm.find()) {
                    String tok = nm.group(0);
                    numSites.merge(path, 1, Integer::sum);
                    String after = cpSlice(clean, nm.end(), Math.min(cpLen(clean), nm.end() + 12));
                    String before = cpSlice(clean, Math.max(0, nm.start() - 14), nm.start());
                    if (!keepToken(tok, after, before)) {
                        numDropped.merge(path, 1, Integer::sum);
                        continue;
                    }
                    if (isInternalRef(clean, nm.start())) continue;
                    totalTokens.add(tok);
                    Integer ci = null;
                    if (isRow) {
                        for (int k = cellCount - 1; k >= 0; k--) {
                            if (starts[k] <= nm.start()) { ci = k; break; }
                        }
                    }
                    boolean inCertCol = ci != null && ci < headers.size()
                        && CERT_COL.matcher(headers.get(ci)).find();
                    if (inCertCol || isScore(clean, nm.start())) {
                        List<String> own = ownersInWindow(clean, nm.start(), kp, 120, 60);
                        if (own.isEmpty()) {
                            Set<String> distinct = new HashSet<>();
                            for (KeyPos x : kp) distinct.add(x.key);
                            if (distinct.size() == 1) own = List.of(kp.get(0).key);
                        }
                        if (!own.isEmpty() && (Objects.equals(tok, bibCerts.get(own.get(0)))
                            || vocab.contains(tok) || scheme.contains(tok))) {
                            scoreRows.computeIfAbsent(own.get(0), k -> new HashSet<>()).add(tok);
                        } else if (!own.isEmpty()) {
                            uncovered.add(new Triple(own.get(0), tok,
                                path + ": a number read as a pipeline value (certainty / raw / weight / "
                                + "threshold) that is neither the bib certainty ("
                                + pyStr(bibCerts.get(own.get(0))) + "), nor in the Phase 1 score table, nor a skill "
                                + "band constant"));
                        } else if (vocab.contains(tok)) {
                            genericScores.add(tok);
                        } else if (scheme.contains(tok)) {
                            genericScores.add(tok);
                        } else {
                            uncovered.add(new Triple("(unattributed score)", tok,
                                path + ": a score in no vocabulary — the row must name its source key, "
                                + "or the number must appear in the bib / Phase 1 score table"));
                        }
                        continue;
                    }
                    List<String> own = ownersInWindow(clean, nm.start(), kp, 120, 60);
                    if (own.isEmpty()) {
                        Set<String> distinct = new HashSet<>();
                        for (KeyPos x : kp) distinct.add(x.key);
                        if (distinct.size() == 1) own = List.of(kp.get(0).key);
                    }
                    if (own.isEmpty()) {
                        if (records.containsKey(tok)) {
                            recordRows.add(new Pair2(tok, records.get(tok)));
                            continue;
                        }
                        TreeSet<String> amb = new TreeSet<>();
                        for (KeyPos x : kp) if (nm.start() - 160 <= x.pos) amb.add(x.key);
                        StringBuilder ambStr = new StringBuilder();
                        if (!amb.isEmpty()) {
                            ambStr.append(" (line cites ");
                            boolean first = true;
                            for (String a : amb) {
                                if (!first) ambStr.append(", ");
                                ambStr.append("@").append(a);
                                first = false;
                            }
                            ambStr.append(")");
                        } else {
                            ambStr.append(" — the row names no source key, and it is not a declared cycle record");
                        }
                        uncovered.add(new Triple("(unattributed)", tok,
                            path + ": figure has no adjacent key" + ambStr));
                        continue;
                    }
                    pairs.computeIfAbsent(own.get(0), k -> new HashSet<>()).add(tok);
                }
            }
        }

        List<String> rows = new ArrayList<>();
        for (ArithRow ar : arithRows) {
            boolean okmulTruthy = !ar.okmul.isEmpty();
            boolean flagCond = okmulTruthy && !ar.bibstate.equals("bib-disagrees");
            String flag = flagCond ? "" : " \u21d2 FINDING";
            rows.add("note-score | @" + ar.key + " | " + ar.resV + " (stated) | recomputed " + ar.prod
                + "; bib certainty checked: " + ar.bibstate
                + " | verifiable-source=score-arithmetic; the score formula is recomputed here, not trusted" + flag);
        }
        if (!genericScores.isEmpty()) {
            List<String> gs = new ArrayList<>(genericScores);
            gs.sort(Comparator.naturalOrder());
            rows.add("note-score | @(cycle) | " + String.join(", ", gs)
                + " | recorded in bib / Phase 1 score table | "
                + "verifiable-source=cycle-score-vocabulary; the pipeline's own scores and skill band "
                + "constants: no PDF prints them, the bib and the score table do, and cert_drift.py gates "
                + "every container against the bib value. Ledger comment by design.");
        }
        for (Pair2 rr : recordRows) {
            rows.add("note-score | @(cycle) | " + rr.a + " | stated by: " + rr.b
                + " | verifiable-source=cycle-record; a count of "
                + "the cycle itself, verified in the named artifact, not in a study. Ledger comment by design.");
        }
        for (String key : scoreRows.keySet()) {
            List<String> vals = new ArrayList<>(scoreRows.get(key));
            vals.sort(Comparator.naturalOrder());
            String bib = bibCerts.get(key);
            List<String> listed = new ArrayList<>();
            List<String> vocabOk = new ArrayList<>();
            List<String> stray = new ArrayList<>();
            for (String v : vals) {
                boolean eqBib = bib != null && v.equals(bib);
                if (eqBib) listed.add(v);
                else if (vocab.contains(v) || scheme.contains(v)) vocabOk.add(v);
                else stray.add(v);
            }
            if (!listed.isEmpty()) {
                rows.add("note-score | @" + key + " | " + String.join(", ", listed) + " | bib certainty = "
                    + pyStr(bib) + " | verifiable-source=bib-certainty; "
                    + "the pipeline score, checked against the bib entry. Ledger comment: the PDF gate checks "
                    + "figures a PDF can confirm; scores are checked here and by cert_drift.py.");
            }
            if (!vocabOk.isEmpty()) {
                List<String> vs = new ArrayList<>(vocabOk);
                vs.sort(Comparator.naturalOrder());
                rows.add("note-score | @" + key + " | " + String.join(", ", vs)
                    + " | recorded in the Phase 1 score table / skill bands | "
                    + "verifiable-source=cycle-score-vocabulary; raw, weight, superseded value, or gate threshold "
                    + "named by the text — not the paper's number, and not the bib certainty (" + pyStr(bib) + "). "
                    + "A container may not cite these as the paper's effect size.");
            }
            for (String v : stray) {
                uncovered.add(new Triple(key, v, "score not in the bib (bib certainty = " + pyStr(bib) + ")"));
            }
        }
        for (String key : new ArrayList<>(pairs.keySet())) {
            List<String> body = linesOf(key, pdf, sidecar, cache);
            if (body == null || body.isEmpty()) {
                List<String> figs = new ArrayList<>(pairs.get(key));
                figs.sort(Comparator.naturalOrder());
                for (String fig : figs) uncovered.add(new Triple(key, fig, "no source file"));
                continue;
            }
            String src = pdf.containsKey(key) ? "pdf-fragment" : "abstract-sidecar";
            Map<Integer, List<String[]>> byLine = new TreeMap<>();
            List<String> loose = new ArrayList<>();
            List<String> figList = new ArrayList<>(pairs.get(key));
            figList.sort(Comparator.naturalOrder());
            for (String fig : figList) {
                Integer hit = firstFigLine(body, fig);
                if (hit == null) {
                    loose.add(fig);
                } else {
                    String shown = fig;
                    List<String> vsSorted = new ArrayList<>(variants(fig));
                    vsSorted.sort((a, b) -> {
                        int c = Integer.compare(cpLen(b), cpLen(a));
                        return c != 0 ? c : a.compareTo(b);
                    });
                    for (String v : vsSorted) {
                        if (containsFig(body.get(hit), v)) { shown = v; break; }
                    }
                    byLine.computeIfAbsent(hit, k -> new ArrayList<>()).add(new String[] { fig, shown });
                }
            }
            for (Integer i : new ArrayList<>(byLine.keySet())) {
                String line = pyStrip(body.get(i));
                List<String> figs = new ArrayList<>();
                for (String[] pair : byLine.get(i)) figs.add(pair[0]);
                figs.sort(Comparator.naturalOrder());
                String frag = pickFragment(body, i, minFrag, minProse);
                boolean allIn = true;
                for (String f : figs) {
                    if (!containsFig(frag, f)) { allIn = false; break; }
                }
                if (!allIn) {
                    List<Integer> inside = new ArrayList<>();
                    for (String f : figs) {
                        int j = line.indexOf(f);
                        if (j >= 0) inside.add(j);
                    }
                    if (!inside.isEmpty()) {
                        int mx = inside.stream().mapToInt(Integer::intValue).max().getAsInt();
                        int lo = Math.max(0, mx - 150);
                        frag = pyStrip(cpSlice(line, lo, Math.min(cpLen(line), lo + 220)));
                    }
                }
                List<String> cells = new ArrayList<>();
                List<String> notes = new ArrayList<>();
                for (String f : figs) {
                    String shown = canonicalRendering(f, frag);
                    cells.add(shown);
                    if (!shown.equals(f)) notes.add("text renders " + f + " as " + shown);
                }
                cells.sort(Comparator.naturalOrder());
                String tail = notes.isEmpty() ? "" : "; " + String.join("; ", notes);
                rows.add("@" + key + " | " + String.join(", ", cells) + " | \"" + frag
                    + "\" | verifiable-source=" + src + "; pdf-text-line-" + (i + 1) + tail);
            }
            for (String fig : loose) {
                String owner = null;
                List<String> olines = null;
                Integer ohit = null;
                List<String> k2s = new ArrayList<>(pairs.keySet());
                k2s.sort(Comparator.naturalOrder());
                for (String k2 : k2s) {
                    if (k2.equals(key)) continue;
                    List<String> b2 = linesOf(k2, pdf, sidecar, cache);
                    if (b2 == null || b2.isEmpty()) continue;
                    Integer h = firstFigLine(b2, fig);
                    if (h != null) {
                        owner = k2;
                        olines = b2;
                        ohit = h;
                        break;
                    }
                }
                Pair2 dk = new Pair2(key, fig);
                if (derived.containsKey(dk)) {
                    String expr = derived.get(dk);
                    if (!ALLOWED_EXPR.matcher(expr).matches()) {
                        uncovered.add(new Triple(key, fig, "derived expression refused"));
                        continue;
                    }
                    Value value = new ExprParser(expr).parse();
                    TreeSet<String> compsRawSet = new TreeSet<>();
                    Matcher am = ADDEND.matcher(expr);
                    while (am.find()) compsRawSet.add(am.group(0));
                    List<String> compsRaw = new ArrayList<>(compsRawSet);
                    Integer hit = null;
                    for (int i = 0; i < body.size(); i++) {
                        String l = body.get(i);
                        boolean all = true;
                        for (String c : compsRaw) if (!containsFig(l, c)) { all = false; break; }
                        if (all) { hit = i; break; }
                    }
                    if (hit == null) {
                        for (int i = 0; i < body.size() - 1; i++) {
                            List<String> slice = body.subList(i, Math.min(body.size(), i + 3));
                            String joined = String.join(" ", slice);
                            boolean all = true;
                            for (String c : compsRaw) if (!containsFig(joined, c)) { all = false; break; }
                            if (all) { hit = i; break; }
                        }
                    }
                    if (hit == null) {
                        uncovered.add(new Triple(key, fig,
                            "derived: addends " + String.join(", ", compsRaw) + " not found in the cited source"));
                        continue;
                    }
                    String frag = pickFragment(body, hit, minFrag, minProse);
                    List<String> comps = new ArrayList<>();
                    for (String c : compsRaw) comps.add(canonicalRendering(c, frag));
                    double figVal = Double.parseDouble(fig.replace(",", ""));
                    boolean ok = Math.abs(value.asDouble() - figVal) < 1e-9;
                    String valueStr = formatG(value);
                    rows.add("@" + key + " | " + String.join(", ", comps)
                        + " (addends in the fragment) | \"" + frag + "\" | "
                        + "verifiable-source=derived; the cycle computes " + fig + " as " + expr + " = "
                        + valueStr + "; evaluated " + (ok ? "OK" : "MISMATCH")
                        + "; the total is not reported by the paper");
                    if (!ok) {
                        uncovered.add(new Triple(key, fig,
                            "derived expression " + expr + " = " + valueStr + ", states " + fig));
                    }
                } else if (owner != null) {
                    uncovered.add(new Triple(key, fig,
                        "cited under @" + key + "; the only literal support is in @" + owner));
                } else {
                    uncovered.add(new Triple(key, fig, "no literal support"));
                }
            }
        }

        List<String> numbered = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            String r = rows.get(i);
            if (!r.startsWith("#")) numbered.add(r + "; ledger-row-" + (i + 1));
        }
        String bodyHash = sha256Hex16(String.join("\n", numbered));

        Set<String> coveredFigs = new HashSet<>();
        for (String r : rows) {
            if (r.startsWith("@")) {
                String[] parts = r.split("\\|", -1);
                if (parts.length > 1) {
                    Matcher m = ADDEND.matcher(parts[1]);
                    while (m.find()) coveredFigs.add(m.group(0));
                }
            }
        }
        Set<String> pipelineVals = new HashSet<>();
        pipelineVals.addAll(genericScores);
        for (Set<String> vals : scoreRows.values()) pipelineVals.addAll(vals);
        for (ArithRow ar : arithRows) pipelineVals.add(ar.resV);
        for (Pair2 rr : recordRows) pipelineVals.add(rr.a);
        Set<String> uncoveredFigs = new HashSet<>();
        for (Triple t : uncovered) uncoveredFigs.add(t.f);
        int findings = 0;
        for (ArithRow ar : arithRows) {
            boolean okmulTruthy = !ar.okmul.isEmpty();
            if (!okmulTruthy || ar.bibstate.equals("bib-disagrees")) findings++;
        }

        List<String> hdr = new ArrayList<>();
        hdr.add("# Fragment ledger — " + stream);
        hdr.add("");
        hdr.add("Built by `ops/scripts/fragment_ledger.py`; gated by:");
        hdr.add("");
        hdr.add("    java ops/scripts/fragment_drift.java --strict " + (out != null ? out : "<out>"));
        hdr.add("");
        hdr.add("- distinct numeric tokens in the scanned scope: **" + totalTokens.size() + "**");
        int totalSites = numSites.values().stream().mapToInt(Integer::intValue).sum();
        int totalDropped = numDropped.values().stream().mapToInt(Integer::intValue).sum();
        hdr.add("- numeral sites read: **" + totalSites + "** = examined **" + (totalSites - totalDropped)
            + "** + dropped by keep_token **" + totalDropped
            + "** (per-scope counts print with --count-scope; a drop count with no examined count is how a gate narrows itself unnoticed)");
        hdr.add("- ledger rows (verified claims; one figure may sit in several rows): **" + rows.size() + "**");
        hdr.add("- distinct figures covered by a verified row: **" + coveredFigs.size() + "**");
        hdr.add("- distinct figures in pipeline-value classes (bib certainty / score table / band constant / cycle record / derived arithmetic): **"
            + pipelineVals.size() + "**");
        hdr.add("- distinct figures with no verification class: **" + uncoveredFigs.size() + "** ("
            + uncovered.size() + " findings, one per site)");
        hdr.add("- score arithmetic recomputed: **" + arithRows.size() + "** statement(s), findings: **"
            + findings + "**");
        hdr.add("- findings total (uncovered sites + refused arithmetic): **" + (uncovered.size() + findings) + "**");
        hdr.add("- row content sha256 (first 16 hex): **" + bodyHash
            + "** — two runs over the same input must print the same hash");
        hdr.add("- note: a token can sit in two classes; the ledger prints both counts and does not hide the overlap");
        hdr.add("");
        for (Triple t : uncovered) {
            hdr.add("  - `" + t.k + "` " + t.f + " — " + t.why);
        }
        hdr.add("");
        hdr.add("## Ledger");
        hdr.add("");
        List<String> numbered2 = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            String r = rows.get(i);
            if (!r.startsWith("#")) numbered2.add(r + "; ledger-row-" + (i + 1));
        }
        String text = String.join("\n", hdr) + "\n" + String.join("\n", numbered2) + "\n";

        PrintStream outStream = System.out;
        if (countScope) {
            for (String path : numSites.keySet()) {
                int sites = numSites.get(path);
                int dropped = numDropped.getOrDefault(path, 0);
                outStream.println("  SCOPE " + path + ": numeral sites " + sites + ", examined "
                    + (sites - dropped) + ", dropped by keep_token " + dropped);
            }
        }
        if (checkCommitted != null) {
            if (!Files.isRegularFile(Paths.get(checkCommitted))) {
                System.err.println("ledger_state: [MISSING_FILE] " + checkCommitted);
                return 1;
            }
            String committed;
            try {
                committed = readText(checkCommitted, true);
            } catch (IOException e) {
                committed = "";
            }
            String cH = sha256Hex16(normLedger(committed));
            String rH = sha256Hex16(normLedger(text));
            outStream.println("ledger_state: committed " + checkCommitted + " sha256 " + cH
                + "; rebuilt-from-current-inputs sha256 " + rH);
            if (!cH.equals(rH)) {
                System.err.println("ledger_state: [STALE] the committed ledger is not what these inputs produce. The drift "
                    + "gate reads the committed file, so it verified a build of the document as it was "
                    + "several commits ago. Regenerate the ledger, then run the drift gate.");
                return 1;
            }
            outStream.println("ledger_state: committed ledger matches current inputs");
        }
        if (out != null) {
            try {
                Files.writeString(Paths.get(out), text, StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        outStream.println(out == null ? cpSlice(text, 0, 1200) : "wrote " + out);
        outStream.println("coverage: " + coveredFigs.size() + " covered, " + pipelineVals.size()
            + " pipeline-value, " + uncoveredFigs.size() + " uncovered of " + totalTokens.size()
            + " distinct tokens; " + rows.size() + " rows");
        for (Triple t : uncovered) {
            outStream.println("  UNCOVERED " + t.k + " " + t.f + " — " + t.why);
        }
        for (ArithRow ar : arithRows) {
            boolean okmulTruthy = !ar.okmul.isEmpty();
            if (!okmulTruthy || ar.bibstate.equals("bib-disagrees")) {
                outStream.println("  SCORE_FINDING @" + ar.key + " " + ar.rawV + " x " + ar.wtV + " = "
                    + ar.prod + ", states " + ar.resV + ", bib check " + ar.bibstate);
            }
        }
        outStream.println("findings: " + (uncovered.size() + findings));
        if (failOnUncovered && (!uncovered.isEmpty() || findings > 0)) {
            outStream.println("fragment_ledger: FAIL — uncovered figures in a strict scope (--fail-on-uncovered)");
            return 1;
        }
        return 0;
    }

    static String normLedger(String s) {
        List<String> kept = new ArrayList<>();
        for (String l : splitLines(s)) {
            if (!l.contains("fragment_drift.java")) kept.add(l);
        }
        return String.join("\n", kept);
    }

    static int usage() {
        System.err.println("fragment_ledger: unrecognized argument or missing --stream");
        return 2;
    }

    public static void main(String[] args) {
        System.exit(run(args));
    }
}
