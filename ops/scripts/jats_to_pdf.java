// jats_to_pdf.java — render a JATS XML full text to PDF with Typst.
//
// Creation card (ops/AGENTS.md rule 7)
//   Replaces: ops/scripts/jats_to_pdf.py (port; same CLI, markup, warnings, exit codes).
//   Why: publishers answer automated requests with bot-challenge HTML; Europe PMC serves the complete
//     JATS full text from EBI, and this turns it into a verifiable PDF archive.
//   Verify:
//     java --source 25 ops/scripts/jats_to_pdf.java <input.xml> <output.pdf>
//     file <output.pdf> -> "PDF document"; pdftotext <output.pdf> - | head -20 -> title present
//   Semantics: warn, never silent: skipped elements are counted and printed on stderr. Exit 0 on a written
//     PDF, 1 when the body is too small/empty or Typst fails to compile.

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import org.xml.sax.*;

public class jats_to_pdf {
    static final String DOC = """
            Render a JATS XML full text to PDF with Typst.

            Replaces / extends
            ------------------
            New capability. Publishers (Wiley, PMC, MDPI, Europe PMC render endpoints)
            answer automated requests with bot-challenge HTML, so a publisher PDF cannot
            always be filed for an INCLUDED paper. Europe PMC still serves the complete
            JATS full text from the EBI REST host, which is not challenge-gated. This
            script turns that full text into a readable PDF archive so Phase 1 keeps a
            verifiable full-text artifact on disk instead of degrading to abstract-only.

            Provenance rule: a PDF produced here is NOT the publisher's typeset PDF. The
            search log must record the provenance string for every paper filed this way.

            Usage
            -----
                java --source 25 ops/scripts/jats_to_pdf.java <input.xml> <output.pdf>

            Verify
            ------
                java --source 25 ops/scripts/jats_to_pdf.java /tmp/x.xml /tmp/x.pdf
                file /tmp/x.pdf      -> "PDF document"
                pdfinfo /tmp/x.pdf   -> Pages >= 2
                pdftotext /tmp/x.pdf - | head -20   -> paper title present

            Semantics
            ---------
            Warn, never silent: an element the converter cannot represent is skipped and
            counted, and the count is printed on stderr. Exit code 0 on a written PDF,
            1 when the JATS body is empty or Typst fails to compile.
            """;

    static final Pattern TYPST_SPECIALS = Pattern.compile("([\\\\#$*_`<>@\\[\\]~])");
    static final Pattern WS = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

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

    static String pyCapitalize(String s) {
        if (s.isEmpty()) return s;
        int cp = s.codePointAt(0);
        int len = Character.charCount(cp);
        return new String(Character.toChars(Character.toUpperCase(cp)))
                + s.substring(len).toLowerCase(Locale.ROOT);
    }

    static String esc(String text) {
        Matcher m = TYPST_SPECIALS.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement("\\" + m.group(1)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static String localname(Element e) {
        String ln = e.getLocalName();
        if (ln != null && !ln.isEmpty()) return ln;
        String tag = e.getTagName();
        int colon = tag.indexOf(':');
        return colon >= 0 ? tag.substring(colon + 1) : tag;
    }

    static String localname(Node n) {
        if (n instanceof Element e) return localname(e);
        String name = n.getNodeName();
        int colon = name.indexOf(':');
        return colon >= 0 ? name.substring(colon + 1) : name;
    }

    static void collect(Node node, String name, List<Element> out) {
        if (node instanceof Element e && localname(e).equals(name)) out.add(e);
        for (Node c = node.getFirstChild(); c != null; c = c.getNextSibling()) {
            if (c.getNodeType() == Node.ELEMENT_NODE) collect(c, name, out);
        }
    }

    static List<Element> find_all(Node elem, String name) {
        List<Element> out = new ArrayList<>();
        collect(elem, name, out);
        return out;
    }

    static Element first(Node elem, String name) {
        if (elem == null) return null;
        List<Element> out = new ArrayList<>();
        collect(elem, name, out);
        return out.isEmpty() ? null : out.get(0);
    }

    static List<Element> childElements(Element e) {
        List<Element> out = new ArrayList<>();
        for (Node c = e.getFirstChild(); c != null; c = c.getNextSibling()) {
            if (c.getNodeType() == Node.ELEMENT_NODE) out.add((Element) c);
        }
        return out;
    }

    static String attr(Element e, String name) {
        return e.hasAttribute(name) ? e.getAttribute(name) : null;
    }

    static String text_of(Element elem) {
        if (elem == null) return "";
        String text = elem.getTextContent();
        if (text == null) text = "";
        return pyStrip(WS.matcher(text).replaceAll(" "));
    }

    static String inline(Element elem) {
        if (elem == null) return "";
        StringBuilder parts = new StringBuilder();
        for (Node c = elem.getFirstChild(); c != null; c = c.getNextSibling()) {
            short type = c.getNodeType();
            if (type == Node.TEXT_NODE || type == Node.CDATA_SECTION_NODE) {
                String text = c.getNodeValue();
                if (text != null && !text.isEmpty()) parts.append(esc(text));
            } else if (type == Node.ELEMENT_NODE) {
                Element child = (Element) c;
                String name = localname(child);
                String inner = inline(child);
                if (name.equals("italic") || name.equals("i")) {
                    parts.append("#emph[").append(inner).append(']');
                } else if (name.equals("bold") || name.equals("b")) {
                    parts.append("#strong[").append(inner).append(']');
                } else {
                    parts.append(inner);
                }
            }
        }
        return parts.toString();
    }

    static List<String> front_matter(Element root) {
        List<String> out = new ArrayList<>();
        Element front = first(root, "front");
        if (front == null) return out;
        Element title = first(front, "article-title");
        String journal = text_of(first(front, "journal-title"));
        String doi = null;
        for (Element e : find_all(front, "article-id")) {
            if ("doi".equals(attr(e, "pub-id-type"))) doi = text_of(e);
        }
        String year = null;
        for (Element e : find_all(front, "year")) {
            year = text_of(e);
            break;
        }
        String vol = text_of(first(front, "volume"));
        String issue = text_of(first(front, "issue"));
        String fpage = text_of(first(front, "fpage"));
        String lpage = text_of(first(front, "lpage"));

        if (title != null) {
            out.add("#align(center)[#text(size: 15pt, weight: \"bold\")[" + inline(title) + "]]");
            out.add("");
        }
        List<String> authors = new ArrayList<>();
        for (Element contrib : find_all(front, "contrib")) {
            String ctype = attr(contrib, "contrib-type");
            if (ctype != null && !ctype.equals("author")) continue;
            String surname = text_of(first(contrib, "surname"));
            String given = text_of(first(contrib, "given-names"));
            if (!surname.isEmpty()) {
                authors.add(pyStrip(surname + " " + given));
            }
        }
        if (!authors.isEmpty()) {
            out.add("#align(center)[" + esc(String.join("; ", authors)) + "]");
            out.add("");
        }
        List<String> meta = new ArrayList<>();
        meta.add("*" + esc(journal) + "*");
        StringBuilder loc = new StringBuilder();
        if (year != null && !year.isEmpty()) loc.append(year);
        if (!vol.isEmpty()) loc.append(';').append(vol);
        if (!issue.isEmpty()) loc.append('(').append(issue).append(')');
        if (!fpage.isEmpty()) {
            loc.append(':').append(fpage);
            if (!lpage.isEmpty()) loc.append('-').append(lpage);
        }
        if (loc.length() > 0) meta.add(esc(loc.toString()));
        if (doi != null && !doi.isEmpty()) meta.add("DOI: " + esc(doi));
        if (!meta.isEmpty()) {
            out.add("#align(center)[" + String.join(", ", meta) + "]");
            out.add("");
        }
        out.add("#line(length: 100%)");
        out.add("");

        for (Element abstractEl : find_all(front, "abstract")) {
            String atype = attr(abstractEl, "abstract-type");
            if (atype == null || atype.isEmpty()) atype = "Abstract";
            out.add("= " + esc(pyCapitalize(atype)));
            for (Element p : childElements(abstractEl)) {
                String name = localname(p);
                if (name.equals("p")) {
                    out.add(inline(p));
                    out.add("");
                } else if (name.equals("title")) {
                    out.add("*" + inline(p) + "*");
                    out.add("");
                }
            }
        }
        return out;
    }

    static void walk_body(Element elem, int depth, List<String> out, List<String> skipped) {
        for (Element child : childElements(elem)) {
            String name = localname(child);
            switch (name) {
                case "sec" -> {
                    Element title = null;
                    for (Element sub : childElements(child)) {
                        if (localname(sub).equals("title")) {
                            title = sub;
                            break;
                        }
                    }
                    if (title != null) {
                        String level = "=".repeat(Math.min(depth, 5));
                        out.add(level + " " + inline(title));
                        out.add("");
                    }
                    walk_body(child, depth + 1, out, skipped);
                }
                case "p" -> {
                    String body = inline(child);
                    if (!body.isEmpty()) {
                        out.add(body);
                        out.add("");
                    }
                }
                case "title" -> {
                }
                case "fig" -> {
                    Element cap = first(child, "caption");
                    if (cap != null) {
                        out.add("#quote(block: true)[*Figure.* " + inline(cap) + "]");
                        out.add("");
                    } else {
                        skipped.add("fig(no caption)");
                    }
                }
                case "table-wrap" -> {
                    Element cap = first(child, "caption");
                    String label = text_of(first(child, "label"));
                    if (cap != null) {
                        String shown = esc(label);
                        if (shown.isEmpty()) shown = "Table";
                        out.add("#quote(block: true)[*" + shown + ".* " + inline(cap) + "]");
                        out.add("");
                    } else {
                        skipped.add("table(no caption)");
                    }
                }
                case "list" -> {
                    for (Element item : childElements(child)) {
                        if (localname(item).equals("list-item")) {
                            out.add("- " + inline(item));
                        }
                    }
                    out.add("");
                }
                case "disp-formula", "disp-quote", "boxed-text", "supplementary-material" ->
                        skipped.add(name);
                case "caption", "label" -> {
                }
                default -> walk_body(child, depth, out, skipped);
            }
        }
    }

    static List<String> back_matter(Element root) {
        List<String> out = new ArrayList<>();
        Element back = first(root, "back");
        if (back == null) return out;
        for (Element refList : find_all(back, "ref-list")) {
            out.add("= References");
            out.add("");
            int n = 0;
            for (Element ref : childElements(refList)) {
                if (!localname(ref).equals("ref")) continue;
                n += 1;
                String body = text_of(ref);
                if (!body.isEmpty()) {
                    out.add(n + ". " + esc(body));
                    out.add("");
                }
            }
        }
        return out;
    }

    record Built(String markup, List<String> skipped) {
    }

    static Built build_typ(Element root) {
        List<String> skipped = new ArrayList<>();
        Element body = first(root, "body");
        List<String> lines = front_matter(root);
        if (body != null) walk_body(body, 1, lines, skipped);
        lines.addAll(back_matter(root));
        return new Built(String.join("\n", lines), skipped);
    }

    static Element parseXml(String xml) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        dbf.setExpandEntityReferences(true);
        try {
            dbf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        } catch (Exception ignored) {
        }
        try {
            dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
        } catch (Exception ignored) {
        }
        try {
            dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        } catch (Exception ignored) {
        }
        DocumentBuilder db = dbf.newDocumentBuilder();
        db.setErrorHandler(new ErrorHandler() {
            @Override
            public void warning(SAXParseException e) {
            }

            @Override
            public void error(SAXParseException e) {
            }

            @Override
            public void fatalError(SAXParseException e) throws SAXException {
                throw e;
            }
        });
        Document doc = db.parse(new InputSource(new StringReader(xml)));
        return doc.getDocumentElement();
    }

    static String pythonListRepr(Collection<String> values) {
        List<String> items = new ArrayList<>();
        for (String v : values) {
            String q = "'" + v.replace("\\", "\\\\").replace("'", "\\'") + "'";
            items.add(q);
        }
        return "[" + String.join(", ", items) + "]";
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.print(DOC);
            System.err.println();
            System.exit(1);
        }
        Path src = Path.of(args[0]);
        Path dst = Path.of(args[1]);
        String xml = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE)
                .decode(ByteBuffer.wrap(Files.readAllBytes(src))).toString();
        Element root = parseXml(xml);
        Built built = build_typ(root);
        String markup = built.markup();
        List<String> skipped = built.skipped();
        if (pyStrip(markup).codePointCount(0, pyStrip(markup).length()) < 500) {
            int len = markup.codePointCount(0, markup.length());
            System.err.println("error: extracted body too small (" + len + " chars) for " + src);
            System.exit(1);
        }
        String preamble = "#set page(paper: \"a4\", margin: 2.2cm, numbering: \"1\")\n"
                + "#set text(size: 10pt, hyphenate: true)\n"
                + "#set par(justify: true, leading: 0.6em)\n"
                + "#set heading(numbering: \"1.1\")\n";
        if (dst.getParent() != null) Files.createDirectories(dst.getParent());
        Path typ = Files.createTempFile("jats", ".typ");
        Process proc = null;
        byte[] outBytes;
        byte[] errBytes;
        int rc;
        try {
            Files.writeString(typ, preamble + markup, StandardCharsets.UTF_8);
            Path dstResolved = dst.toAbsolutePath().normalize();
            ProcessBuilder pb = new ProcessBuilder(
                    "typst", "compile", "--root", "/", typ.toString(), dstResolved.toString());
            proc = pb.start();
            final Process running = proc;
            CompletableFuture<byte[]> errFuture = CompletableFuture.supplyAsync(() -> {
                try {
                    return running.getErrorStream().readAllBytes();
                } catch (IOException e) {
                    return new byte[0];
                }
            });
            outBytes = proc.getInputStream().readAllBytes();
            errBytes = errFuture.join();
            rc = proc.waitFor();
        } finally {
            Files.deleteIfExists(typ);
        }
        if (rc != 0) {
            System.err.println(pyStrip(new String(errBytes, StandardCharsets.UTF_8)));
            System.exit(1);
        }
        if (!skipped.isEmpty()) {
            TreeSet<String> unique = new TreeSet<>(skipped);
            System.err.println("warn: skipped elements in " + src.getFileName() + ": "
                    + pythonListRepr(unique));
        }
        System.out.println("wrote " + dst);
    }
}
