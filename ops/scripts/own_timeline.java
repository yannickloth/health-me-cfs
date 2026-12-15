// own_timeline.java — longitudinal own-data timeline (Polaris biomarcadores analog).
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/own_timeline.py (port; same CLI, same output, same exit codes).
//   Why: no Python in the repo unless a hard blocker makes Java impossible; a JDK-only
//     subset YAML reader covers the self-reported records without a third-party library.
//   Verify: java --source 25 ops/scripts/own_timeline.java --patient yannick --kind meds --json
//   Expected: one JSON object per patient with meds/symptoms/vitals/dose_changes/confirm/skipped.
//   Warn/strict: --strict exits 1 (preserved from the Python script); a missing patient root
//     prints "own_timeline: no patient dirs found" and exits 0.
//
// Joins a patient's self-reported records into one timeline:
//   - daily medication/supplement intake YAMLs  (self-reported/medications/*.yaml)
//   - regimen reference + titration history     (medications/_reference.yaml)
//   - wide medication log CSV                   (tracking/medication-log.csv)
//   - daily symptom YAMLs                       (self-reported/symptoms/**/*.yaml)
//
// Doctrine (inherited from Polaris biomarcadores.py):
//   - Joins only; interprets nothing. Stores value + flag only — no meaning assigned.
//   - Unknown item names are NOT silently dropped: they land on the
//     CONFIRM list (por-confirmar) for the patient to validate.
//   - A parsed-but-suspicious value goes to the confirm list with low confidence.

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class own_timeline {
    static final Pattern VITAL_KEY_RE = Pattern.compile(
        "(heart_rate|blood_pressure|bp(_sys|_dia)?|spo2|temperature|weight|hr_bpm)",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS);
    static final Pattern DOSE_RE = Pattern.compile(
        "(\\d+(?:[.,]\\d+)?)\\s*(mg|mcg|\u00b5g|ug|g|iu|ui|ml|drops?)\\b",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS);

    static String readText(Path p) throws IOException {
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }

    static String pyStr(Object v) {
        if (v == null) return "None";
        if (v instanceof Boolean b) return b ? "True" : "False";
        if (v instanceof String s) return s;
        if (v instanceof YDate d) return d.iso;
        if (v instanceof Double || v instanceof Float) return Double.toString(((Number) v).doubleValue());
        if (v instanceof Number n) return n.toString();
        if (v instanceof List<?> l) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) sb.append(", ");
                Object x = l.get(i);
                if (x instanceof String s) sb.append("'").append(s).append("'");
                else sb.append(pyStr(x));
            }
            return sb.append("]").toString();
        }
        if (v instanceof Map<?, ?> m) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!first) sb.append(", ");
                first = false;
                sb.append("'").append(e.getKey()).append("': ");
                Object x = e.getValue();
                if (x instanceof String s) sb.append("'").append(s).append("'");
                else sb.append(pyStr(x));
            }
            return sb.append("}").toString();
        }
        return String.valueOf(v);
    }

    static boolean pyTruthy(Object v) {
        if (v == null) return false;
        if (v instanceof Boolean b) return b;
        if (v instanceof String s) return !s.isEmpty();
        if (v instanceof Number n) return n.doubleValue() != 0.0;
        if (v instanceof List<?> l) return !l.isEmpty();
        if (v instanceof Map<?, ?> m) return !m.isEmpty();
        return true;
    }

    static boolean isNumberLike(Object v) {
        // Python isinstance(v, (int, float)) is true for bool as well.
        return v instanceof Boolean || v instanceof Number;
    }

    static boolean isScalarSymptom(Object v) {
        return v instanceof Boolean || v instanceof Number || v instanceof String;
    }

    static String pyLower(String s) {
        return s.toLowerCase(Locale.ROOT);
    }

    static String normItem(Object name) {
        String n = pyStr(name);
        n = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS).matcher(n).replaceAll(" ");
        n = strip(n).toLowerCase(Locale.ROOT);
        n = Pattern.compile("\\(.*?\\)", Pattern.DOTALL).matcher(n).replaceAll("");
        return strip(n);
    }

    static String strip(String s) {
        int a = 0, b = s.length();
        while (a < b && isPySpace(s.charAt(a))) a++;
        while (b > a && isPySpace(s.charAt(b - 1))) b--;
        return s.substring(a, b);
    }

    static boolean isPySpace(char c) {
        return Character.isWhitespace(c) || c == '\u001c' || c == '\u001d' || c == '\u001e' || c == '\u001f' || c == '\u0085';
    }

    static String lstrip(String s) {
        int a = 0;
        while (a < s.length() && isPySpace(s.charAt(a))) a++;
        return s.substring(a);
    }

    static String[] parseDose(Object dose) {
        if (dose == null) return null;
        Matcher m = DOSE_RE.matcher(pyStr(dose));
        if (!m.find()) return null;
        return new String[] { m.group(1).replace(",", "."), pyLower(m.group(2)) };
    }

    static void iterVitals(Object node, List<Object[]> out, String prefix) {
        if (node instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> e : map.entrySet()) {
                String k = pyStr(e.getKey());
                Object v = e.getValue();
                String key = prefix.isEmpty() ? k : prefix + "." + k;
                if (prefix.startsWith("weather")) continue;
                if (VITAL_KEY_RE.matcher(k).find() && isNumberLike(v)) {
                    out.add(new Object[] { key, v });
                } else {
                    iterVitals(v, out, key);
                }
            }
        } else if (node instanceof List<?> list) {
            for (Object v : list) iterVitals(v, out, prefix);
        }
    }

    // ------------------------------------------------------------------
    // Minimal JDK-only YAML loader for the self-reported record subset.
    // ------------------------------------------------------------------

    static final class YDate {
        final String iso;
        YDate(String iso) { this.iso = iso; }
    }

    static final class YamlError extends RuntimeException {
        YamlError(String m) { super(m); }
    }

    static final class Yaml {
        final List<String> raw;
        int pos = 0;

        Yaml(String text) {
            if (!text.isEmpty() && text.charAt(0) == '\ufeff') text = text.substring(1);
            text = text.replace("\r\n", "\n").replace("\r", "\n");
            raw = new ArrayList<>(List.of(text.split("\n", -1)));
        }

        static int indentOf(String line) {
            int i = 0;
            while (i < line.length() && line.charAt(i) == ' ') i++;
            return i;
        }

        static boolean blankOrComment(String line) {
            String t = line.strip();
            return t.isEmpty() || t.startsWith("#");
        }

        int nextSig(int from) {
            int i = from;
            while (i < raw.size()) {
                String line = raw.get(i);
                String t = line.strip();
                if (t.isEmpty() || t.startsWith("#")) { i++; continue; }
                if (t.equals("---") || t.equals("...")) { i++; continue; }
                return i;
            }
            return -1;
        }

        static boolean isDashLine(String content) {
            return content.equals("-") || content.startsWith("- ") || content.startsWith("-\t");
        }

        Object parse() {
            int i = nextSig(0);
            if (i < 0) return null;
            pos = i;
            int ind = indentOf(raw.get(i));
            Object v = parseBlock(ind);
            int j = nextSig(pos);
            if (j >= 0) {
                throw new YamlError("unexpected content at line " + (j + 1));
            }
            return v;
        }

        Object parseBlock(int indent) {
            int i = nextSig(pos);
            if (i < 0) return null;
            String line = raw.get(i);
            int ind = indentOf(line);
            if (ind < indent) return null;
            if (ind > indent) {
                // Caller can pass the actual indentation of the child block.
                indent = ind;
            }
            pos = i;
            String content = line.substring(indent);
            if (isDashLine(content)) return parseSequence(indent);
            return parseMapping(indent, null);
        }

        Object parseMapping(int indent, String firstContent) {
            LinkedHashMap<String, Object> map = new LinkedHashMap<>();
            boolean first = true;
            String pending = firstContent;
            while (true) {
                String content;
                int lineIndex;
                if (first && pending != null) {
                    content = pending;
                    lineIndex = pos - 1;
                    pending = null;
                } else {
                    int i = nextSig(pos);
                    if (i < 0) break;
                    String line = raw.get(i);
                    int ind = indentOf(line);
                    if (ind < indent) break;
                    if (ind > indent) {
                        throw new YamlError("unexpected indentation at line " + (i + 1));
                    }
                    content = line.substring(ind);
                    if (isDashLine(content)) {
                        throw new YamlError("unexpected sequence item at line " + (i + 1));
                    }
                    lineIndex = i;
                    pos = i + 1;
                }
                first = false;
                int colon = findMappingColon(content);
                if (colon < 0) {
                    throw new YamlError("expected mapping entry at line " + (lineIndex + 1));
                }
                String keyPart = strip(content.substring(0, colon));
                Object keyObj = parseKey(keyPart, lineIndex);
                String key = pyStr(keyObj);
                String rest = content.substring(colon + 1).trim();
                int lineIndent = indent;
                Object value = parseValueAfterColon(rest, lineIndent, lineIndex);
                map.put(key, value);
            }
            return map;
        }

        Object parseKey(String keyPart, int lineIndex) {
            if (keyPart.isEmpty()) throw new YamlError("empty key at line " + (lineIndex + 1));
            char c = keyPart.charAt(0);
            if (c == '"' || c == '\'') {
                return parseQuoted(keyPart, 0)[0];
            }
            return keyPart;
        }

        static int findMappingColon(String s) {
            boolean inSingle = false, inDouble = false;
            int bracket = 0, brace = 0;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (inDouble) {
                    if (c == '\\') { i++; continue; }
                    if (c == '"') inDouble = false;
                    continue;
                }
                if (inSingle) {
                    if (c == '\'') {
                        if (i + 1 < s.length() && s.charAt(i + 1) == '\'') { i++; continue; }
                        inSingle = false;
                    }
                    continue;
                }
                if (c == '"') { inDouble = true; continue; }
                if (c == '\'') { inSingle = true; continue; }
                if (c == '[') { bracket++; continue; }
                if (c == ']') { if (bracket > 0) bracket--; continue; }
                if (c == '{') { brace++; continue; }
                if (c == '}') { if (brace > 0) brace--; continue; }
                if (c == ':' && bracket == 0 && brace == 0) {
                    if (i + 1 == s.length() || Character.isWhitespace(s.charAt(i + 1))) return i;
                }
            }
            return -1;
        }

        static boolean looksLikeMappingEntry(String s) {
            s = lstrip(s);
            if (s.isEmpty()) return false;
            char c = s.charAt(0);
            if (c == '"' || c == '\'' || c == '[' || c == '{' || c == '|' || c == '>') {
                // A quoted scalar can still be a key only if followed by ": ", handled below.
            }
            int colon = findMappingColon(s);
            if (colon < 0) return false;
            // If the value before the colon is quoted, parse as key; otherwise require non-empty key.
            String key = strip(s.substring(0, colon));
            return !key.isEmpty();
        }

        Object parseValueAfterColon(String rest, int lineIndent, int lineIndex) {
            // Strip trailing comment only if the value is not quoted/flow/block.
            if (rest.isEmpty() || rest.startsWith("#")) {
                int i = nextSig(pos);
                if (i >= 0) {
                    int ind = indentOf(raw.get(i));
                    if (ind > lineIndent) {
                        pos = i;
                        return parseBlock(ind);
                    }
                    if (ind == lineIndent && isDashLine(raw.get(i).substring(ind))) {
                        pos = i;
                        return parseSequence(ind);
                    }
                }
                return null;
            }
            char c = rest.charAt(0);
            if (c == '|' || c == '>') {
                String head = strip(stripComment(rest));
                if (head.matches("[|>][+-]?[0-9]?")) {
                    return parseBlockScalar(head, lineIndent);
                }
            }
            if (c == '"' || c == '\'') {
                Object[] q = parseQuoted(rest, 0);
                return q[0];
            }
            if (c == '[' || c == '{') {
                return parseFlow(rest);
            }
            String plain = strip(stripComment(rest));
            // Plain multi-line scalar continuation (rare; not used by the corpus).
            StringBuilder sb = new StringBuilder(plain);
            while (true) {
                int i = nextSig(pos);
                if (i < 0) break;
                String line = raw.get(i);
                int ind = indentOf(line);
                if (ind <= lineIndent) break;
                pos = i + 1;
                sb.append(" ").append(strip(stripComment(line.substring(ind))));
            }
            return resolveScalar(sb.toString());
        }

        Object parseSequence(int indent) {
            ArrayList<Object> list = new ArrayList<>();
            while (true) {
                int i = nextSig(pos);
                if (i < 0) break;
                String line = raw.get(i);
                int ind = indentOf(line);
                if (ind < indent) break;
                if (ind > indent) {
                    throw new YamlError("unexpected indentation at line " + (i + 1));
                }
                String content = line.substring(ind);
                if (!isDashLine(content)) break;
                pos = i + 1;
                String afterDash = content.substring(1);
                int spaces = 0;
                while (spaces < afterDash.length() && (afterDash.charAt(spaces) == ' ' || afterDash.charAt(spaces) == '\t')) spaces++;
                String rest = afterDash.substring(spaces);
                if (rest.isEmpty() || rest.startsWith("#")) {
                    int j = nextSig(pos);
                    if (j >= 0 && indentOf(raw.get(j)) > ind) {
                        pos = j;
                        list.add(parseBlock(indentOf(raw.get(j))));
                    } else {
                        list.add(null);
                    }
                    continue;
                }
                int contentCol = ind + 1 + spaces;
                if ((rest.charAt(0) == '|' || rest.charAt(0) == '>')) {
                    String head = strip(stripComment(rest));
                    if (head.matches("[|>][+-]?[0-9]?")) {
                        list.add(parseBlockScalar(head, ind));
                        continue;
                    }
                }
                if (looksLikeMappingEntry(rest)) {
                    list.add(parseMapping(contentCol, rest));
                } else {
                    char c = rest.charAt(0);
                    if (c == '"' || c == '\'') {
                        list.add(parseQuoted(rest, 0)[0]);
                    } else if (c == '[' || c == '{') {
                        list.add(parseFlow(rest));
                    } else {
                        String plain = strip(stripComment(rest));
                        list.add(resolveScalar(plain));
                    }
                }
            }
            return list;
        }

        Object parseBlockScalar(String head, int parentIndent) {
            char style = head.charAt(0);
            String chop = "";
            int explicitIndent = -1;
            for (int i = 1; i < head.length(); i++) {
                char c = head.charAt(i);
                if (c == '-' || c == '+') chop = String.valueOf(c);
                else if (Character.isDigit(c)) explicitIndent = c - '0';
            }
            int contentIndent = -1;
            if (explicitIndent > 0) contentIndent = parentIndent + explicitIndent;
            else {
                int j = pos;
                while (j < raw.size() && raw.get(j).strip().isEmpty()) j++;
                if (j < raw.size()) {
                    int ind = indentOf(raw.get(j));
                    if (ind > parentIndent) contentIndent = ind;
                }
            }
            if (contentIndent < 0) {
                // No indented content; consume nothing further.
                return "";
            }
            List<String> lines = new ArrayList<>();
            while (pos < raw.size()) {
                String line = raw.get(pos);
                if (line.strip().isEmpty()) {
                    lines.add("");
                    pos++;
                    continue;
                }
                int ind = indentOf(line);
                if (ind < contentIndent) break;
                lines.add(line.substring(contentIndent));
                pos++;
            }
            // Split trailing empty lines.
            int retained = lines.size();
            while (retained > 0 && lines.get(retained - 1).isEmpty()) retained--;
            int trailingBlanks = lines.size() - retained;
            List<String> body = lines.subList(0, retained);
            String out;
            if (style == '|') {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < body.size(); i++) {
                    if (i > 0) sb.append('\n');
                    sb.append(body.get(i));
                }
                out = sb.toString();
            } else {
                StringBuilder sb = new StringBuilder();
                boolean first = true;
                int blankCount = 0;
                boolean prevMore = false;
                for (String line : body) {
                    if (line.isEmpty()) { blankCount++; continue; }
                    boolean more = line.startsWith(" ") || line.startsWith("\t");
                    if (first) {
                        for (int k = 0; k < blankCount; k++) sb.append('\n');
                        first = false;
                    } else if (blankCount > 0) {
                        int n = (more || prevMore) ? blankCount + 1 : blankCount;
                        for (int k = 0; k < n; k++) sb.append('\n');
                    } else if (prevMore || more) {
                        sb.append('\n');
                    } else {
                        sb.append(' ');
                    }
                    sb.append(line);
                    prevMore = more;
                    blankCount = 0;
                }
                out = sb.toString();
            }
            if (out.isEmpty()) {
                return chop.equals("+") ? "\n".repeat(trailingBlanks) : "";
            }
            if (chop.equals("-")) return out;
            if (chop.equals("+")) return out + "\n" + "\n".repeat(trailingBlanks);
            return out + "\n";
        }

        Object[] parseQuoted(String s, int start) {
            char quote = s.charAt(start);
            StringBuilder sb = new StringBuilder();
            int i = start + 1;
            while (i < s.length()) {
                char c = s.charAt(i);
                if (quote == '\'') {
                    if (c == '\'') {
                        if (i + 1 < s.length() && s.charAt(i + 1) == '\'') {
                            sb.append('\'');
                            i += 2;
                            continue;
                        }
                        return new Object[] { sb.toString(), i + 1 };
                    }
                    sb.append(c);
                    i++;
                } else {
                    if (c == '"') return new Object[] { sb.toString(), i + 1 };
                    if (c == '\\') {
                        if (i + 1 >= s.length()) { i++; break; }
                        char e = s.charAt(i + 1);
                        switch (e) {
                            case 'n' -> sb.append('\n');
                            case 't' -> sb.append('\t');
                            case 'r' -> sb.append('\r');
                            case 'b' -> sb.append('\b');
                            case 'f' -> sb.append('\f');
                            case '0' -> sb.append('\0');
                            case 'a' -> sb.append('\u0007');
                            case 'v' -> sb.append('\u000b');
                            case 'e' -> sb.append('\u001b');
                            case '"' -> sb.append('"');
                            case '\\' -> sb.append('\\');
                            case '/' -> sb.append('/');
                            case ' ' -> sb.append(' ');
                            case 'x' -> {
                                int cp = Integer.parseInt(s.substring(i + 2, i + 4), 16);
                                sb.append((char) cp);
                                i += 2;
                            }
                            case 'u' -> {
                                int cp = Integer.parseInt(s.substring(i + 2, i + 6), 16);
                                sb.append((char) cp);
                                i += 4;
                            }
                            case 'U' -> {
                                int cp = Integer.parseInt(s.substring(i + 2, i + 10), 16);
                                sb.appendCodePoint(cp);
                                i += 8;
                            }
                            default -> sb.append(e);
                        }
                        i += 2;
                    } else {
                        sb.append(c);
                        i++;
                    }
                }
            }
            throw new YamlError("unterminated quoted scalar");
        }

        Object parseFlow(String s) {
            FlowParser fp = new FlowParser(s);
            Object v = fp.parseValue();
            fp.skipWs();
            if (fp.i < fp.s.length() && fp.peek() != '#') {
                throw new YamlError("unexpected trailing flow content");
            }
            return v;
        }

        final class FlowParser {
            final String s;
            int i = 0;
            FlowParser(String s) { this.s = s; }
            char peek() { return s.charAt(i); }
            void skipWs() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }
            Object parseValue() {
                skipWs();
                if (i >= s.length()) return null;
                char c = peek();
                if (c == '[') {
                    i++;
                    ArrayList<Object> list = new ArrayList<>();
                    skipWs();
                    if (i < s.length() && peek() == ']') { i++; return list; }
                    while (true) {
                        list.add(parseValue());
                        skipWs();
                        if (i < s.length() && peek() == ',') { i++; skipWs(); if (i < s.length() && peek() == ']') { i++; break; } continue; }
                        if (i < s.length() && peek() == ']') { i++; break; }
                        throw new YamlError("bad flow sequence");
                    }
                    return list;
                }
                if (c == '{') {
                    i++;
                    LinkedHashMap<String, Object> map = new LinkedHashMap<>();
                    skipWs();
                    if (i < s.length() && peek() == '}') { i++; return map; }
                    while (true) {
                        skipWs();
                        Object k;
                        if (i < s.length() && (peek() == '"' || peek() == '\'')) {
                            Object[] q = parseQuoted(s, i);
                            k = q[0];
                            i = (Integer) q[1];
                        } else {
                            int ks = i;
                            while (i < s.length() && s.charAt(i) != ':' && s.charAt(i) != '}' && s.charAt(i) != ',') i++;
                            k = resolveScalar(strip(s.substring(ks, i)));
                        }
                        skipWs();
                        if (i >= s.length() || peek() != ':') throw new YamlError("bad flow mapping");
                        i++;
                        Object v = parseValue();
                        map.put(pyStr(k), v);
                        skipWs();
                        if (i < s.length() && peek() == ',') { i++; continue; }
                        if (i < s.length() && peek() == '}') { i++; break; }
                        throw new YamlError("bad flow mapping");
                    }
                    return map;
                }
                if (c == '"' || c == '\'') {
                    Object[] q = parseQuoted(s, i);
                    i = (Integer) q[1];
                    return q[0];
                }
                int start = i;
                while (i < s.length()) {
                    c = s.charAt(i);
                    if (c == ',' || c == ']' || c == '}') break;
                    i++;
                }
                String tok = strip(s.substring(start, i));
                return resolveScalar(tok);
            }
        }

        static String stripComment(String s) {
            boolean inSingle = false, inDouble = false;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (inDouble) {
                    if (c == '\\') { i++; continue; }
                    if (c == '"') inDouble = false;
                    continue;
                }
                if (inSingle) {
                    if (c == '\'') {
                        if (i + 1 < s.length() && s.charAt(i + 1) == '\'') { i++; continue; }
                        inSingle = false;
                    }
                    continue;
                }
                if (c == '"') { inDouble = true; continue; }
                if (c == '\'') { inSingle = true; continue; }
                if (c == '#' && (i == 0 || Character.isWhitespace(s.charAt(i - 1)))) {
                    return s.substring(0, i);
                }
            }
            return s;
        }

        static Object resolveScalar(String rawVal) {
            String v = strip(rawVal);
            if (v.isEmpty() || v.equals("~") || v.equals("null") || v.equals("Null") || v.equals("NULL")) return null;
            if (v.equals("true") || v.equals("True") || v.equals("TRUE")
                || v.equals("yes") || v.equals("Yes") || v.equals("YES")
                || v.equals("on") || v.equals("On") || v.equals("ON")) return Boolean.TRUE;
            if (v.equals("false") || v.equals("False") || v.equals("FALSE")
                || v.equals("no") || v.equals("No") || v.equals("NO")
                || v.equals("off") || v.equals("Off") || v.equals("OFF")) return Boolean.FALSE;
            String digits = v.replace("_", "");
            if (digits.matches("[+-]?\\d+")) {
                try {
                    if (digits.startsWith("+")) digits = digits.substring(1);
                    return Long.parseLong(digits);
                } catch (NumberFormatException e) {
                    return new BigInteger(digits);
                }
            }
            if (digits.matches("[+-]?(?:\\d+\\.\\d*|\\.\\d+|\\d+)(?:[eE][+-]?\\d+)?") || digits.matches("[+-]?(?:\\.inf|\\.Inf|\\.INF)")) {
                if (digits.contains(".") || digits.contains("e") || digits.contains("E")) {
                    try {
                        return Double.parseDouble(digits);
                    } catch (NumberFormatException ignored) {}
                }
            }
            if (v.matches("\\d{4}-\\d{2}-\\d{2}")) {
                try {
                    LocalDate.parse(v);
                    return new YDate(v);
                } catch (Exception ignored) {}
            }
            return v;
        }
    }

    static Object loadYaml(Path path) {
        try {
            String text = readText(path);
            return new Yaml(text).parse();
        } catch (Exception e) {
            LinkedHashMap<String, Object> err = new LinkedHashMap<>();
            err.put("__parse_error__", e.getMessage() == null ? e.toString() : e.getMessage());
            return err;
        }
    }

    static final class Timeline {
        ArrayList<LinkedHashMap<String, Object>> meds = new ArrayList<>();
        ArrayList<LinkedHashMap<String, Object>> symptoms = new ArrayList<>();
        ArrayList<LinkedHashMap<String, Object>> vitals = new ArrayList<>();
        ArrayList<LinkedHashMap<String, Object>> doseChanges = new ArrayList<>();
        ArrayList<String> confirm = new ArrayList<>();
        ArrayList<String> skipped = new ArrayList<>();

        void addMed(Object d, Object item, Object value, Object unit, Object src, Object taken) {
            LinkedHashMap<String, Object> m = new LinkedHashMap<>();
            m.put("date", d);
            m.put("item", item);
            m.put("value", value);
            m.put("unit", unit);
            m.put("taken", taken);
            m.put("src", pyStr(src));
            meds.add(m);
        }
    }

    static boolean isMap(Object o) { return o instanceof Map<?, ?>; }

    static Map<?, ?> asMap(Object o) {
        if (o instanceof Map<?, ?> m) return m;
        return null;
    }

    static Object getMap(Map<?, ?> m, String key, Object dflt) {
        if (m == null) return dflt;
        return m.containsKey(key) ? m.get(key) : dflt;
    }

    static List<?> asListOrEmpty(Object o) {
        if (!pyTruthy(o)) return List.of();
        if (o instanceof List<?> l) return l;
        return List.of();
    }

    static void ingestMedsYaml(Timeline tl, Path path) {
        Object dataObj = loadYaml(path);
        Map<?, ?> data = asMap(dataObj);
        if (data == null) {
            tl.skipped.add(path + ": parse error");
            return;
        }
        if (data.containsKey("__parse_error__")) {
            tl.skipped.add(path + ": parse error \u2014 " + pyStr(data.get("__parse_error__")));
            return;
        }
        Object dateVal = data.get("date");
        String d = pyStr(pyTruthy(dateVal) ? dateVal : stem(path));
        for (Object itObj : asListOrEmpty(data.get("intake"))) {
            Map<?, ?> it = asMap(itObj);
            if (it == null || !pyTruthy(it.get("name"))) continue;
            String item = normItem(it.get("name"));
            Object doseObj = it.get("dose");
            String[] parsed = parseDose(doseObj);
            String val = parsed == null ? null : parsed[0];
            String unit = parsed == null ? "" : parsed[1];
            if (doseObj != null && val == null) {
                tl.confirm.add(path + ": dose '" + pyStr(doseObj) + "' for '" + item + "' has no recognizable unit");
            }
            Object count = it.get("count_taken");
            if (val != null) {
                tl.addMed(d, item, val, unit, path.getFileName().toString(), it.get("taken"));
            }
            if (isNumberLike(count)) {
                tl.addMed(d, item + "#count", count, "count", path.getFileName().toString(), it.get("taken"));
            }
        }
    }

    static void ingestReference(Timeline tl, Path path) {
        Map<?, ?> data = asMap(loadYaml(path));
        if (data == null) {
            tl.skipped.add(path + ": parse error");
            return;
        }
        if (data.containsKey("__parse_error__")) {
            tl.skipped.add(path + ": parse error");
            return;
        }
        for (Object regObj : asListOrEmpty(data.get("regimen"))) {
            Map<?, ?> reg = asMap(regObj);
            if (reg == null) continue;
            String item = normItem(getMap(reg, "name", ""));
            for (Object tObj : asListOrEmpty(reg.get("titration"))) {
                Map<?, ?> t = asMap(tObj);
                if (t == null) continue;
                String[] parsed = parseDose(t.get("dose"));
                String val = parsed == null ? null : parsed[0];
                String unit = parsed == null ? "" : parsed[1];
                if (val != null) {
                    LinkedHashMap<String, Object> dc = new LinkedHashMap<>();
                    dc.put("item", item);
                    dc.put("value", val);
                    dc.put("unit", unit);
                    dc.put("from", pyStr(t.get("from")));
                    dc.put("to", pyStr(t.get("to")));
                    dc.put("src", path.getFileName().toString());
                    tl.doseChanges.add(dc);
                }
            }
        }
    }

    static List<List<String>> parseCsv(String text) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(c);
                }
            } else {
                if (c == '"' && field.length() == 0) {
                    inQuotes = true;
                } else if (c == ',') {
                    row.add(field.toString());
                    field.setLength(0);
                } else if (c == '\n' || c == '\r') {
                    if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++;
                    row.add(field.toString());
                    field.setLength(0);
                    rows.add(row);
                    row = new ArrayList<>();
                } else {
                    field.append(c);
                }
            }
        }
        if (field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            rows.add(row);
        }
        return rows;
    }

    static void ingestCsv(Timeline tl, Path path) {
        try {
            List<List<String>> rows = parseCsv(readText(path));
            if (rows.isEmpty()) return;
            List<String> header = rows.get(0);
            Pattern unitPattern = Pattern.compile("_(mg|iu|ui)$");
            Pattern numPattern = Pattern.compile("\\d+(\\.\\d+)?", Pattern.UNICODE_CHARACTER_CLASS);
            for (int r = 1; r < rows.size(); r++) {
                List<String> row = rows.get(r);
                if (row.size() == 1 && row.get(0).isEmpty()) continue;
                LinkedHashMap<String, String> dict = new LinkedHashMap<>();
                for (int c = 0; c < header.size(); c++) {
                    dict.put(header.get(c), c < row.size() ? row.get(c) : null);
                }
                String dv = dict.get("date");
                String d = strip(dv == null ? "" : dv);
                for (Map.Entry<String, String> e : dict.entrySet()) {
                    String col = e.getKey();
                    String v = e.getValue();
                    if (col.equals("date") || col.equals("day") || col.equals("notes") || v == null || v.isEmpty()) continue;
                    String unit = "count";
                    Matcher cm = unitPattern.matcher(col);
                    if (cm.find()) unit = cm.group(1);
                    String vs = strip(v);
                    if (numPattern.matcher(vs).matches()) {
                        tl.addMed(d, col, vs, unit, path.getFileName().toString(), null);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static void ingestSymptoms(Timeline tl, Path path) {
        Map<?, ?> data = asMap(loadYaml(path));
        if (data == null) {
            tl.skipped.add(path + ": parse error");
            return;
        }
        if (data.containsKey("__parse_error__")) {
            tl.skipped.add(path + ": parse error");
            return;
        }
        Object dateVal = data.get("date");
        String d = pyStr(pyTruthy(dateVal) ? dateVal : stem(path));
        Object symsObj = pyTruthy(data.get("symptoms")) ? data.get("symptoms") : new LinkedHashMap<>();
        if (symsObj instanceof Map<?, ?> syms) {
            for (Map.Entry<?, ?> e : syms.entrySet()) {
                String k = pyStr(e.getKey());
                Object v = e.getValue();
                if (isScalarSymptom(v) && !pyLower(pyStr(v)).equals("not_scored")) {
                    LinkedHashMap<String, Object> s = new LinkedHashMap<>();
                    s.put("date", d);
                    s.put("item", normItem(k));
                    s.put("value", v);
                    s.put("src", path.getFileName().toString());
                    tl.symptoms.add(s);
                } else if (v instanceof Map<?, ?> nested) {
                    for (String kk : new String[] { "severity", "present", "outcome", "description" }) {
                        Object vv = nested.get(kk);
                        if (isScalarSymptom(vv)) {
                            LinkedHashMap<String, Object> s = new LinkedHashMap<>();
                            s.put("date", d);
                            s.put("item", normItem(k) + "." + kk);
                            s.put("value", vv);
                            s.put("src", path.getFileName().toString());
                            tl.symptoms.add(s);
                        }
                    }
                }
            }
        }
        List<Object[]> vit = new ArrayList<>();
        iterVitals(data, vit, "");
        for (Object[] kv : vit) {
            LinkedHashMap<String, Object> v = new LinkedHashMap<>();
            v.put("date", d);
            v.put("item", kv[0]);
            v.put("value", kv[1]);
            v.put("src", path.getFileName().toString());
            tl.vitals.add(v);
        }
    }

    static String stem(Path path) {
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    static boolean pyInNoneTrue(Object taken) {
        if (taken == null) return true;
        if (taken instanceof Boolean b) return b;
        if (taken instanceof Number n) return n.doubleValue() == 1.0;
        return false;
    }

    static void renderMd(Timeline tl, String patient, Path out) {
        TreeMap<String, List<String>> byDate = new TreeMap<>();
        for (Map<String, Object> m : tl.meds) {
            String date = pyStr(m.get("date"));
            String line = "  - " + pyStr(m.get("item")) + ": " + pyStr(m.get("value")) + " " + pyStr(m.get("unit"))
                + (pyInNoneTrue(m.get("taken")) ? "" : " (taken: no)");
            byDate.computeIfAbsent(date, k -> new ArrayList<>()).add(line);
        }
        List<String> lines = new ArrayList<>();
        lines.add("# Own-data timeline \u2014 " + patient);
        lines.add("# generated " + LocalDate.now() + " by ops/scripts/own_timeline.py \u2014 values only, no interpretation");
        lines.add("");
        lines.add("## Medication/supplement intake (per day)");
        for (Map.Entry<String, List<String>> e : byDate.entrySet()) {
            lines.add("- " + e.getKey());
            lines.addAll(e.getValue());
        }
        lines.add("");
        lines.add("## Symptom scores (per day)");
        TreeMap<String, List<String>> sby = new TreeMap<>();
        for (Map<String, Object> s : tl.symptoms) {
            String line = "  - " + pyStr(s.get("item")) + ": " + pyStr(s.get("value"));
            sby.computeIfAbsent(pyStr(s.get("date")), k -> new ArrayList<>()).add(line);
        }
        for (Map.Entry<String, List<String>> e : sby.entrySet()) {
            lines.add("- " + e.getKey());
            lines.addAll(e.getValue());
        }
        lines.add("");
        lines.add("## Vitals seen in notes");
        for (Map<String, Object> v : tl.vitals) {
            lines.add("- " + pyStr(v.get("date")) + " " + pyStr(v.get("item")) + ": " + pyStr(v.get("value"))
                + " (" + pyStr(v.get("src")) + ")");
        }
        lines.add("");
        lines.add("## Dose changes (from _reference titration)");
        List<Map<String, Object>> doses = new ArrayList<>(tl.doseChanges);
        doses.sort(Comparator.comparing((Map<String, Object> x) -> pyStr(x.get("item")))
            .thenComparing(x -> pyStr(x.get("from"))));
        for (Map<String, Object> dc : doses) {
            Object to = dc.get("to");
            String toStr = pyTruthy(to) ? pyStr(to) : "open";
            lines.add("- " + pyStr(dc.get("item")) + ": " + pyStr(dc.get("value")) + " " + pyStr(dc.get("unit"))
                + " from " + pyStr(dc.get("from")) + " to " + toStr);
        }
        lines.add("");
        lines.add("## CONFIRM list (por-confirmar \u2014 items to validate)");
        if (tl.confirm.isEmpty()) {
            lines.add("- (empty)");
        } else {
            for (String c : tl.confirm) lines.add("- " + c);
        }
        if (!tl.skipped.isEmpty()) {
            lines.add("");
            lines.add("## Skipped (parse errors)");
            for (String s : tl.skipped) lines.add("- " + s);
        }
        try {
            Files.writeString(out, String.join("\n", lines) + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // ------------------------------------------------------------------
    // Python-json-compatible serialization (indent=1, default=str)
    // ------------------------------------------------------------------

    static String jsonEscape(String s, boolean ensureAscii) {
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
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else if (ensureAscii && c > 0x7e) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }

    static String jsonNumber(Object v) {
        if (v instanceof Double || v instanceof Float) {
            double d = ((Number) v).doubleValue();
            if (Double.isNaN(d)) return "NaN";
            if (Double.isInfinite(d)) return d > 0 ? "Infinity" : "-Infinity";
            return Double.toString(d);
        }
        return v.toString();
    }

    static String jsonDumps(Object v, int level) {
        String pad = " ".repeat(level);
        String pad2 = " ".repeat(level + 1);
        if (v == null) return "null";
        if (v instanceof Boolean b) return b ? "true" : "false";
        if (v instanceof YDate d) return jsonEscape(d.iso, true);
        if (v instanceof String s) return jsonEscape(s, true);
        if (v instanceof Number n) return jsonNumber(n);
        if (v instanceof List<?> l) {
            if (l.isEmpty()) return "[]";
            StringBuilder sb = new StringBuilder("[\n");
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) sb.append(",\n");
                sb.append(pad2).append(jsonDumps(l.get(i), level + 1));
            }
            sb.append('\n').append(pad).append(']');
            return sb.toString();
        }
        if (v instanceof Map<?, ?> m) {
            if (m.isEmpty()) return "{}";
            StringBuilder sb = new StringBuilder("{\n");
            int i = 0;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (i++ > 0) sb.append(",\n");
                sb.append(pad2).append(jsonEscape(pyStr(e.getKey()), true)).append(": ")
                  .append(jsonDumps(e.getValue(), level + 1));
            }
            sb.append('\n').append(pad).append('}');
            return sb.toString();
        }
        return jsonEscape(pyStr(v), true);
    }

    static String helpText() {
        return "usage: own_timeline.java [-h] [--patient PATIENT] [--kind {all,meds,symptoms}]\n"
            + "                           [--json] [--strict]\n\n"
            + "own_timeline.py \u2014 longitudinal own-data timeline (Polaris biomarcadores analog).\n\n"
            + "options:\n"
            + "  -h, --help            show this help message and exit\n"
            + "  --patient PATIENT     patient dir name (default: all)\n"
            + "  --kind {all,meds,symptoms}\n"
            + "  --json\n"
            + "  --strict              exit 1 if the CONFIRM list is non-empty\n";
    }

    static void argError(String msg) {
        System.err.println("usage: own_timeline.java [-h] [--patient PATIENT] [--kind {all,meds,symptoms}] [--json] [--strict]");
        System.err.println("own_timeline.java: error: " + msg);
        System.exit(2);
    }

    public static void main(String[] args) throws Exception {
        String patient = null;
        String kind = "all";
        boolean json = false;
        boolean strict = false;
        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            if (a.equals("-h") || a.equals("--help")) {
                System.out.print(helpText());
                return;
            } else if (a.equals("--json")) {
                json = true;
            } else if (a.equals("--strict")) {
                strict = true;
            } else if (a.equals("--patient") || a.startsWith("--patient=")) {
                if (a.startsWith("--patient=")) patient = a.substring("--patient=".length());
                else if (i + 1 < args.length) patient = args[++i];
                else argError("argument --patient: expected one argument");
            } else if (a.equals("--kind") || a.startsWith("--kind=")) {
                if (a.startsWith("--kind=")) kind = a.substring("--kind=".length());
                else if (i + 1 < args.length) kind = args[++i];
                else argError("argument --kind: expected one argument");
                if (!kind.equals("all") && !kind.equals("meds") && !kind.equals("symptoms")) {
                    argError("argument --kind: invalid choice: '" + kind + "' (choose from 'all', 'meds', 'symptoms')");
                }
            } else {
                argError("unrecognized arguments: " + a);
            }
        }

        Path root = Path.of("patients");
        List<Path> patients = new ArrayList<>();
        if (patient != null) {
            Path p = root.resolve(patient);
            if (Files.isDirectory(p)) patients.add(p);
        } else {
            if (!Files.exists(root)) throw new IOException("No such file or directory: 'patients'");
            List<Path> entries = new ArrayList<>();
            try (Stream<Path> s = Files.list(root)) {
                s.forEach(entries::add);
            }
            Collections.sort(entries);
            for (Path p : entries) if (Files.isDirectory(p)) patients.add(p);
        }
        if (patients.isEmpty()) {
            System.out.println("own_timeline: no patient dirs found");
            return;
        }

        PrintWriter outWriter = new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8));
        for (Path pdir : patients) {
            Timeline tl = new Timeline();
            Path sr = pdir.resolve("self-reported");
            if (kind.equals("all") || kind.equals("meds")) {
                Path medsDir = sr.resolve("medications");
                if (Files.exists(medsDir)) {
                    List<Path> medFiles = new ArrayList<>();
                    try (Stream<Path> s = Files.list(medsDir)) {
                        s.filter(p -> p.getFileName().toString().endsWith(".yaml") && Files.isRegularFile(p))
                            .forEach(medFiles::add);
                    }
                    Collections.sort(medFiles);
                    for (Path f : medFiles) {
                        if (f.getFileName().toString().equals("_reference.yaml")) ingestReference(tl, f);
                        else ingestMedsYaml(tl, f);
                    }
                }
                Path csvf = sr.resolve("tracking").resolve("medication-log.csv");
                if (Files.exists(csvf)) ingestCsv(tl, csvf);
            }
            if (kind.equals("all") || kind.equals("symptoms")) {
                Path symDir = sr.resolve("symptoms");
                if (Files.exists(symDir)) {
                    List<Path> symFiles = new ArrayList<>();
                    try (Stream<Path> s = Files.walk(symDir)) {
                        s.filter(p -> p.getFileName().toString().endsWith(".yaml") && Files.isRegularFile(p))
                            .forEach(symFiles::add);
                    }
                    Collections.sort(symFiles);
                    for (Path f : symFiles) ingestSymptoms(tl, f);
                }
            }
            String pname = pdir.getFileName().toString();
            if (json) {
                LinkedHashMap<String, Object> obj = new LinkedHashMap<>();
                obj.put("patient", pname);
                obj.put("meds", tl.meds);
                obj.put("symptoms", tl.symptoms);
                obj.put("vitals", tl.vitals);
                obj.put("dose_changes", tl.doseChanges);
                obj.put("confirm", tl.confirm);
                obj.put("skipped", tl.skipped);
                outWriter.println(jsonDumps(obj, 0));
                outWriter.flush();
                continue;
            }
            LocalDate today = LocalDate.now();
            String dateTag = String.format("%04d%02d%02d", today.getYear(), today.getMonthValue(), today.getDayOfMonth());
            Path out = Path.of("ops/research/own-timeline-" + pname + "-" + dateTag + ".md");
            renderMd(tl, pname, out);
            outWriter.println("own_timeline: " + pname + " \u2014 " + tl.meds.size() + " med rows, "
                + tl.symptoms.size() + " symptom rows, " + tl.vitals.size() + " vitals, "
                + tl.doseChanges.size() + " titration steps, CONFIRM=" + tl.confirm.size() + " \u2192 " + out);
            outWriter.flush();
        }

        if (strict) System.exit(1);
    }
}
