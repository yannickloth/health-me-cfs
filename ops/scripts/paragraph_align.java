// paragraph_align.java — align EN blog paragraphs with ES/PT translations for fidelity triage.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/paragraph_align.py (port; same CLI flags, defaults, JSON output, exit codes).
//   Why: paragraph-level alignment for a triage scorer; block index is a safe alignment key because
//     structure parity is already proven.
//   Verify:
//     java --source 25 ops/scripts/paragraph_align.java --only '*sleep-hangover*' --json tmp/a.json
//   Expected: one record per aligned paragraph pair with id, post, lang, block, en, target, en_words, guard;
//     misaligned posts are reported on stderr; --strict exits 1 when any post is misaligned.
//   Semantics: read-only; writes only --json. Blocks that do not align 1:1 are reported as misaligned and
//     excluded. guard is true when the block contains only protected material (code, math, citations, links,
//     URLs, formula quotes).

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

public class paragraph_align {
    static final Pattern FRONT = Pattern.compile("\\A---\\r?\\n(.*?)\\r?\\n---\\r?\\n?", Pattern.DOTALL);
    static final Pattern URL = Pattern.compile("https?://\\S+", Pattern.UNICODE_CHARACTER_CLASS);
    static final Pattern WORDS = Pattern.compile("[A-Za-zÀ-ÖØ-öø-ÿ]{4,}");
    static final Pattern SPLIT = Pattern.compile("\\S+", Pattern.UNICODE_CHARACTER_CLASS);

    static Path repoRoot() {
        try {
            var cs = paragraph_align.class.getProtectionDomain().getCodeSource();
            if (cs != null) {
                Path src = Path.of(cs.getLocation().toURI());
                if (Files.isRegularFile(src)) {
                    return src.toRealPath().getParent().getParent().getParent();
                }
            }
        } catch (Exception ignored) {
        }
        return Path.of("").toAbsolutePath();
    }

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

    static String readText(Path p) throws IOException {
        String s = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
        return s.replace("\r\n", "\n").replace("\r", "\n");
    }

    static String[] splitFront(String text) {
        Matcher m = FRONT.matcher(text);
        if (!m.find()) return new String[]{"", text};
        return new String[]{m.group(1), text.substring(m.end())};
    }

    static List<String> splitBlocks(String body) {
        List<String> blocks = new ArrayList<>();
        List<String> current = new ArrayList<>();
        String fence = null;
        boolean mathFence = false;
        for (String line : pySplitlines(body)) {
            String stripped = pyStrip(line);
            if (stripped.isEmpty() && fence == null && !mathFence) {
                if (!current.isEmpty()) {
                    blocks.add(String.join("\n", current));
                    current.clear();
                }
                continue;
            }
            current.add(line);
            if (stripped.startsWith("```") || stripped.startsWith("~~~")) {
                String marker = stripped.substring(0, 3);
                if (fence == null) {
                    fence = marker;
                } else if (stripped.startsWith(fence)) {
                    fence = null;
                }
            } else if (stripped.equals("$$")) {
                mathFence = !mathFence;
            }
        }
        if (!current.isEmpty()) blocks.add(String.join("\n", current));
        List<String> out = new ArrayList<>();
        for (String block : blocks) {
            if (!pyStrip(block).isEmpty()) out.add(block);
        }
        return out;
    }

    static String sub(String text, String regex, String replacement, int flags) {
        return Pattern.compile(regex, flags | Pattern.UNICODE_CHARACTER_CLASS)
                .matcher(text).replaceAll(replacement);
    }

    static boolean guard(String block) {
        String text = Pattern.compile("```.*?```", Pattern.DOTALL).matcher(block).replaceAll("");
        text = Pattern.compile("\\$\\$.*?\\$\\$", Pattern.DOTALL).matcher(text).replaceAll("");
        text = Pattern.compile("!?\\[(?:[^\\[\\]]|\\[[^\\]]*\\])*\\]\\([^)]*\\)")
                .matcher(text).replaceAll("");
        text = Pattern.compile("\\[[^\\]]*@[^\\]]+\\]").matcher(text).replaceAll("");
        text = URL.matcher(text).replaceAll("");
        text = Pattern.compile("`[^`\\n]+`").matcher(text).replaceAll("");
        text = Pattern.compile("\\$[^$\\n]+\\$").matcher(text).replaceAll("");
        text = Pattern.compile("^>[^\\n]+$", Pattern.MULTILINE).matcher(text).replaceAll("");
        text = Pattern.compile("^#{1,6}\\s*", Pattern.MULTILINE | Pattern.UNICODE_CHARACTER_CLASS)
                .matcher(text).replaceAll("");
        text = Pattern.compile("[*_]").matcher(text).replaceAll("");
        Matcher m = WORDS.matcher(text);
        int count = 0;
        while (m.find()) count++;
        return count < 3;
    }

    static int splitWordCount(String s) {
        Matcher m = SPLIT.matcher(s);
        int n = 0;
        while (m.find()) n++;
        return n;
    }

    static String jsonString(String s) {
        StringBuilder sb = new StringBuilder();
        jsonString(sb, s);
        return sb.toString();
    }

    static void jsonString(StringBuilder sb, String s) {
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
                    else sb.append(c);
                }
            }
        }
        sb.append('"');
    }

    static void indent(StringBuilder sb, int level) {
        sb.append(" ".repeat(level));
    }

    static void jsonPretty(StringBuilder sb, Object value, int level) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof Boolean b) {
            sb.append(b ? "true" : "false");
        } else if (value instanceof Integer || value instanceof Long) {
            sb.append(value.toString());
        } else if (value instanceof String s) {
            jsonString(sb, s);
        } else if (value instanceof Map<?, ?> map) {
            if (map.isEmpty()) {
                sb.append("{}");
                return;
            }
            sb.append("{\n");
            int i = 0;
            int n = map.size();
            for (var e : map.entrySet()) {
                indent(sb, level + 1);
                jsonString(sb, String.valueOf(e.getKey()));
                sb.append(": ");
                jsonPretty(sb, e.getValue(), level + 1);
                if (++i < n) sb.append(',');
                sb.append('\n');
            }
            indent(sb, level);
            sb.append('}');
        } else if (value instanceof List<?> list) {
            if (list.isEmpty()) {
                sb.append("[]");
                return;
            }
            sb.append("[\n");
            for (int i = 0; i < list.size(); i++) {
                indent(sb, level + 1);
                jsonPretty(sb, list.get(i), level + 1);
                if (i + 1 < list.size()) sb.append(',');
                sb.append('\n');
            }
            indent(sb, level);
            sb.append(']');
        } else {
            jsonString(sb, String.valueOf(value));
        }
    }

    static Pattern fnmatchPattern(String pat) {
        StringBuilder sb = new StringBuilder("(?s:");
        int i = 0, n = pat.length();
        while (i < n) {
            char c = pat.charAt(i++);
            if (c == '*') {
                sb.append(".*");
            } else if (c == '?') {
                sb.append('.');
            } else if (c == '[') {
                int j = i;
                if (j < n && pat.charAt(j) == '!') j++;
                if (j < n && pat.charAt(j) == ']') j++;
                while (j < n && pat.charAt(j) != ']') j++;
                if (j >= n) {
                    sb.append("\\[");
                } else {
                    String stuff = pat.substring(i, j).replace("\\", "\\\\");
                    i = j + 1;
                    if (stuff.startsWith("!")) stuff = "^" + stuff.substring(1);
                    else if (stuff.startsWith("^")) stuff = "\\" + stuff;
                    sb.append('[').append(stuff).append(']');
                }
            } else {
                sb.append(Pattern.quote(String.valueOf(c)));
            }
        }
        sb.append(")\\z");
        return Pattern.compile(sb.toString());
    }

    static boolean fnmatch(String value, String pattern) {
        return fnmatchPattern(pattern).matcher(value).matches();
    }

    static String relativeParent(Path rel) {
        Path parent = rel.getParent();
        return parent == null ? "." : parent.toString();
    }

    static int compareCodePoints(String a, String b) {
        int i = 0, j = 0;
        while (i < a.length() && j < b.length()) {
            int ca = a.codePointAt(i);
            int cb = b.codePointAt(j);
            if (ca != cb) return Integer.compare(ca, cb);
            i += Character.charCount(ca);
            j += Character.charCount(cb);
        }
        return Integer.compare(a.length() - i, b.length() - j);
    }

    // Python PurePath ordering compares the tuple of path parts (not the joined string).
    static int comparePaths(Path enPosts, Path a, Path b) {
        List<String> pa = new ArrayList<>();
        List<String> pb = new ArrayList<>();
        for (Path p : enPosts.relativize(a)) pa.add(p.toString());
        for (Path p : enPosts.relativize(b)) pb.add(p.toString());
        int n = Math.min(pa.size(), pb.size());
        for (int i = 0; i < n; i++) {
            int c = compareCodePoints(pa.get(i), pb.get(i));
            if (c != 0) return c;
        }
        return Integer.compare(pa.size(), pb.size());
    }

    static void usageError(String msg) {
        System.err.println("usage: paragraph_align.java [-h] [--langs LANGS [LANGS ...]] [--only ONLY]\n"
                + "                           [--json JSON] [--min-words MIN_WORDS] [--strict]");
        System.err.println("paragraph_align.java: error: " + msg);
        System.exit(2);
    }

    static String helpText() {
        return "usage: paragraph_align.java [-h] [--langs LANGS [LANGS ...]] [--only ONLY]\n"
                + "                           [--json JSON] [--min-words MIN_WORDS] [--strict]\n\n"
                + "Align EN blog paragraphs with their ES/PT translations for fidelity triage.\n";
    }

    public static void main(String[] argv) throws Exception {
        List<String> langs = new ArrayList<>(List.of("es", "pt"));
        String only = null;
        String jsonOut = "tmp/align.json";
        int minWords = 8;
        boolean strict = false;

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
                    return;
                }
                case "--langs" -> {
                    langs = new ArrayList<>();
                    if (inline != null) {
                        langs.add(inline);
                    } else {
                        while (i + 1 < argv.length && !(argv[i + 1].startsWith("-") && argv[i + 1].length() > 1
                                && !argv[i + 1].matches("-\\d.*"))) {
                            langs.add(argv[++i]);
                        }
                        if (langs.isEmpty()) usageError("argument --langs: expected at least one argument");
                    }
                }
                case "--only" -> {
                    if (inline != null) only = inline;
                    else if (i + 1 < argv.length) only = argv[++i];
                    else usageError("argument --only: expected one argument");
                }
                case "--json" -> {
                    if (inline != null) jsonOut = inline;
                    else if (i + 1 < argv.length) jsonOut = argv[++i];
                    else usageError("argument --json: expected one argument");
                }
                case "--min-words" -> {
                    String val;
                    if (inline != null) val = inline;
                    else if (i + 1 < argv.length) val = argv[++i];
                    else {
                        usageError("argument --min-words: expected one argument");
                        return;
                    }
                    try {
                        minWords = Integer.parseInt(val);
                    } catch (NumberFormatException e) {
                        usageError("argument --min-words: invalid int value: '" + val + "'");
                    }
                }
                case "--strict" -> strict = true;
                default -> usageError("unrecognized arguments: " + arg);
            }
        }

        Path root = repoRoot();
        Path quarto = root.resolve("src").resolve("main").resolve("quarto");
        Path enPosts = quarto.resolve("en").resolve("blog").resolve("posts");

        List<Path> posts;
        try (Stream<Path> walk = Files.walk(enPosts)) {
            posts = walk.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().equals("index.qmd"))
                    .sorted((a, b) -> comparePaths(enPosts, a, b))
                    .collect(Collectors.toList());
        }
        if (only != null && !only.isEmpty()) {
            List<String> patterns = new ArrayList<>();
            for (String p : only.split(",", -1)) {
                String s = pyStrip(p);
                if (!s.isEmpty()) patterns.add(s);
            }
            List<Path> filtered = new ArrayList<>();
            for (Path p : posts) {
                String abs = p.toString();
                String rel = enPosts.relativize(p).toString();
                boolean ok = false;
                for (String pat : patterns) {
                    if (fnmatch(abs, pat) || fnmatch(rel, pat) || abs.contains(pat)) {
                        ok = true;
                        break;
                    }
                }
                if (ok) filtered.add(p);
            }
            posts = filtered;
        }

        List<Map<String, Object>> pairs = new ArrayList<>();
        List<String> misaligned = new ArrayList<>();
        for (Path post : posts) {
            Path rel = enPosts.relativize(post);
            String relative = relativeParent(rel);
            String[] enFront = splitFront(readText(post));
            List<String> enBlocks = splitBlocks(enFront[1]);
            for (String lang : langs) {
                Path target = quarto.resolve(lang).resolve("blog").resolve("posts")
                        .resolve(rel.getParent() == null ? Path.of("") : rel.getParent())
                        .resolve("index.qmd");
                // rel.getParent() is the post directory, relative to en posts.
                if (!Files.exists(target)) {
                    misaligned.add(lang + ":" + relative + " (missing file)");
                    continue;
                }
                String[] targetFront = splitFront(readText(target));
                List<String> blocks = splitBlocks(targetFront[1]);
                if (blocks.size() != enBlocks.size()) {
                    misaligned.add(lang + ":" + relative + " en=" + enBlocks.size() + " target=" + blocks.size());
                    continue;
                }
                for (int index = 0; index < enBlocks.size(); index++) {
                    String enBlock = enBlocks.get(index);
                    String targetBlock = blocks.get(index);
                    int enWords = splitWordCount(enBlock);
                    if (enWords < minWords) continue;
                    Map<String, Object> rec = new LinkedHashMap<>();
                    rec.put("id", lang + "|" + relative + "|" + index);
                    rec.put("post", relative);
                    rec.put("lang", lang);
                    rec.put("block", index);
                    rec.put("en", enBlock);
                    rec.put("target", targetBlock);
                    rec.put("en_words", enWords);
                    rec.put("guard", guard(enBlock) || guard(targetBlock));
                    pairs.add(rec);
                }
            }
        }

        int scoreable = 0;
        for (var p : pairs) if (!Boolean.TRUE.equals(p.get("guard"))) scoreable++;

        Map<String, Object> outMap = new LinkedHashMap<>();
        outMap.put("posts", posts.size());
        outMap.put("pairs", pairs.size());
        outMap.put("scoreable", scoreable);
        outMap.put("misaligned", misaligned);
        outMap.put("records", pairs);

        StringBuilder sb = new StringBuilder();
        jsonPretty(sb, outMap, 0);
        Path out = Path.of(jsonOut);
        if (out.getParent() != null) Files.createDirectories(out.getParent());
        Files.writeString(out, sb.toString(), StandardCharsets.UTF_8);

        System.out.println("aligned " + pairs.size() + " paragraph pairs from " + posts.size() + " posts ("
                + scoreable + " scoreable)");
        for (int i = 0; i < misaligned.size() && i < 10; i++) {
            System.err.println("  MISALIGNED " + misaligned.get(i));
        }
        if (strict && !misaligned.isEmpty()) System.exit(1);
    }
}
