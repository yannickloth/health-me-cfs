#!/usr/bin/env python3
"""quoted_string_audit.py — every quotation must be found in the source it is attributed to.

Creation card (ops/AGENTS.md rule 7)
  New capability. It closes the defect class the plan's "quoted-string audit" named but did not implement:
  a quoted phrase ("…") asserts that a paper's own words say it. G0 round 2 caught one such quotation
  attributed to @Osianlis2025ADHDSexHormones that occurs in no source, and round 4 showed the audit
  existed only as a line in the plan. Unimplemented gates are the failure mode this card is written against.

  Verify:
    python3 ops/scripts/quoted_string_audit.py --stream adhd-menopause-dopamine-midlife \
      --doc tmp/synthesis-adhd-menopause-dopamine-midlife-2026-12-09.md \
      --typ src/main/typst/mecfs/appendices/appendix-h-annotated-bibliography.typ \
      --strict
  Expect: a denominator ("quotations examined", "attributed to a key", "verified in that source") and 0
  findings on clean text. A run reporting "quotations examined: 0" has checked nothing.

  Semantics: warn by default; --strict exits 1 on any finding. --allow repeats a phrase the cycle quotes
  deliberately (a withdrawn phrase named in order to withdraw it), each with its reason.

Attribution rule: a quotation belongs to the cite key in its own clause, the same rule the figure ledger
uses. In appendix-H text, the enclosing bibliography block supplies the key. A quotation with no
attributable key is a finding: an unattributed quotation is read by a reader as the paper's words.
"""
import argparse
import importlib.util
import glob
import os
import re
import subprocess
import sys

QUOTE = re.compile(r'[“"]([^“”"]{8,}?)[”"]')
KEY = re.compile(r'@?([A-Za-z][A-Za-z]*\d{4}[A-Za-z0-9]*)')
# Records write keys as `AuthorYEARname` in backticks, not as @AuthorYEARname. Matching only the @ form
# made every quotation in a Markdown record look unattributed, which buried the real finding class.

# A clause ends at ";", "|", a newline, "vs", or a sentence period. A period between digits is a decimal
# point, not a clause end: splitting on it cut "0.49 (11 studies, \"largely suggestive\"…)" into a keyless
# fragment and the gate attributed Osianlis's own words to a paper that never wrote them.
# A quotation may name us as its author. G0 round 4 quotes a cell of its own rule and a cell of the plan in
# order to withdraw them; those are not claims about a paper, and a gate that flags them trains reviewers to
# ignore the gate. The exemption fires only when the clause says so in words.
SELF_AUTHOR = ('our wording', 'our own wording', 'this cycle\'s wording', 'our earlier wording',
               'our phrasing', 'our text', 'rule text', 'rule as worded', 'skill rule',
               # Round 7 (cynic F1): records also quote *their own earlier drafts* and the *skill text*.
               # Neither is a claim about a paper, and the clause says so in words ("Rev 1's derivation",
               # "the skill's literal test", "an earlier draft"), so the declaration is recognised.
               'rev 1\'s', 'rev 2\'s', 'rev 3\'s', 'rev 4\'s', 'rev 5\'s', 'rev 6\'s', 'rev 7\'s',
               'an earlier draft', 'the skill', 'skill:', 'the plan\'s', 'the plan row', 'this record',
               'the cycle\'s own', 'the guide\'s', 'the log\'s', 'this line said', 'round 5 recorded',
               'this book', 'the book\'s')

CLAUSE = re.compile(r'[;|]|\n|\bvs\.?\b|\.(?!\d)(?=\s|$)')


def clause_around(text, pos, qlen):
    """The clause that holds the quotation, not the whole paragraph.

    Round 12c (2026-12-11, cynic F8): the self-authorship test read `clause_text` = the enclosing unit,
    and a Typst entry is one paragraph of bullet lines, so a single `the book's` anywhere in the entry
    exempted every quotation in it from source verification. Control measured: a fabricated sentence
    inserted next to a real quotation left the findings at 0 and the denominators unmoved; deleting the
    quotation moved examined 46 -> 45 and self-attributed 12 -> 11, which is what proved it had never
    been checked. The clause is now cut at the nearest CLAUSE boundaries around the quotation.
    """
    start = 0
    for m in CLAUSE.finditer(text, 0, pos):
        start = m.end()
    m = CLAUSE.search(text, pos + qlen)
    end = m.start() if m else len(text)
    return text[start:end]

BLOCK = re.compile(r'^=== .*?—', re.M)


def units(lines):
    """(first_line, last_line, text, offset) for each paragraph: maximal runs of non-empty lines.

    Records and Typst fields wrap, so a quotation routinely spans several lines. Pairing marks line by
    line splits those quotations in half and leaves an unmatched mark on each line — the pairing unit must
    be the paragraph. The offset is the character position of the paragraph in the file text, which the
    Typst path needs to locate the enclosing bibliography block.
    """
    i, off, out = 0, 0, []
    while i < len(lines):
        if not lines[i].strip():
            i += 1
            continue
        j = i
        while j + 1 < len(lines) and lines[j + 1].strip():
            j += 1
        out.append((i, j, '\n'.join(lines[i:j + 1]), sum(len(lines[k]) + 1 for k in range(i))))
        i = j + 1
    return out


def quote_pairs(text):
    """Pair quotation marks in order (1st-2nd, 3rd-4th, …) and report whether one is left over.

    Matching `"[^"]{8,}"` skips a short quote like "95 %". The skipped mark then pairs with the *next*
    opening mark, so the gate reported the prose between two unrelated quotations as a fabricated
    quotation — measured on synthesis:61 and synthesis:129, where a 4-character quote ("95 %") produced
    two `QUOT_NOT_IN_SOURCE` findings about text no one quoted. Pairing the marks and filtering
    afterwards removes that artifact. A leftover mark is a finding in itself: a line whose quotation
    marks do not pair cannot be audited, and until now it was silently unauditable.
    """
    pos = [i for i, c in enumerate(text) if c in '\u201c\u201d"']
    out = [(i, j, text[i + 1:j]) for i, j in zip(pos[0::2], pos[1::2])]
    return out, (len(pos) % 2 == 1)


def load_ledger_module():
    """Reuse the ledger's source-file resolution so both gates read the same filed sources."""
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'fragment_ledger.py')
    spec = importlib.util.spec_from_file_location('fl', path)
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m


def norm(s):
    s = s.replace('\u00a0', ' ').replace('\u2019', "'").replace('\u2018', "'")
    s = s.replace('\u201c', '"').replace('\u201d', '"').replace('\u2014', '-')
    return re.sub(r'\s+', ' ', s).strip().lower()


def clause_of(text, pos):
    spans, start = [], 0
    for m in CLAUSE.finditer(text):
        spans.append((start, m.start()))
        start = m.end()
    spans.append((start, len(text)))
    return next(((a, b) for a, b in spans if a <= pos < b), (0, len(text)))


def block_of(lines, i):
    """The Markdown block a line belongs to: its list-item head, its own line, and its continuations.

    Records nest facts as list items: a numbered item's head line carries the cite key, and a wrapped
    continuation line carries the quotation. Round 7 (cynic F1) is the case this function exists for —
    attribution by line alone found no key on the quotation's line, dropped it, and said nothing.
    The head is the nearest preceding non-empty line with an indent smaller than the line's own (the item
    the continuation belongs to); the tail is the following run of blank lines and deeper-indented lines.
    """
    def indent(s):
        return len(s) - len(s.lstrip())

    # The unit is the paragraph (or list item) the line sits in: the run of contiguous non-empty lines whose
    # indent is at least the line's own, bounded by a blank line or a shallower indent. Sentences in these
    # records wrap across lines, so the cite key of a quotation's own sentence is often on the line above or
    # below it — guide:93 quotes Camara's words and names @Camara2022SexHormonesADHD on the next line.
    # Excluding those lines made a real quotation look unattributed.
    base = indent(lines[i])
    top = i
    while top > 0 and lines[top - 1].strip() and indent(lines[top - 1]) >= base:
        top -= 1
    bottom = i
    while bottom + 1 < len(lines) and lines[bottom + 1].strip() and indent(lines[bottom + 1]) >= base:
        bottom += 1
    return '\n'.join(lines[top:bottom + 1])


def blocks_of(apx_text):
    """(start, key) for every appendix bibliography block, so block text can be attributed."""
    out = []
    for m in re.finditer(r'^=== (.*)$', apx_text, re.M):
        out.append((m.start(), m.group(1)))
    return out


def block_key(blocks, title_line, pos):
    """Keys named in a block's title line and in the 40 lines following it."""
    idx = next((i for i in range(len(blocks) - 1, -1, -1) if blocks[i][0] <= pos), None)
    if idx is None:
        return set()
    seg = apx[blocks[idx][0]:blocks[idx + 1][0] if idx + 1 < len(blocks) else len(apx)]
    return set(KEY.findall(seg))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--stream', required=True)
    ap.add_argument('--doc', action='append', default=[], help='markdown to scan (synthesis, summaries, guides)')
    ap.add_argument('--typ', action='append', default=[], help='Typst files to scan (document text)')
    ap.add_argument('--bib-dir', default='src/main/typst/mecfs/bib')
    ap.add_argument('--literature', default='Literature')
    ap.add_argument('--section', action='append', default=[],
                    help='restrict a Typst scan to one labelled section (e.g. <sec:bib-adhd-menopause-dopamine-midlife>). '
                         "A cycle gate over a 47,000-line appendix reports every other cycle's pre-existing "
                         "text and becomes noise; the gate applies to the text this cycle wrote.")
    ap.add_argument('--allow', action='append', default=[], help='phrase||reason: a quotation the cycle quotes deliberately')
    ap.add_argument('--record-terms-ok', action='store_true',
                    help='suppress QUOT_NO_KEY for quotations in Markdown records that name no cite key. Off by '
                         'default (round 7, cynic F1): such a quotation was dropped silently, so the header '
                         'reported a denominator a reader could not check. A quotation with no named source in a '
                         'record is read as a paper\'s words; write cycle wording in backticks. Use this flag '
                         'only for a file that is mostly quoted rule text, and say so in the plan row.')
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

    fl = load_ledger_module()
    stream_keys, all_keys, _ = fl.load_stream_keys(a.bib_dir, a.stream)
    # Records cite short forms (`Chapman2025` for `Chapman2025ADHDMenopauseNull`). Round 7 (cynic F1): the
    # attribution test required a full bib key, so a quotation in a clause naming a short form found no key
    # and fell out of the gate. AuthorYEAR prefixes are resolved to the key they name; a prefix naming two
    # keys stays ambiguous and is counted, so the reader sees the citation the cycle must disambiguate.
    prefix_map = {}
    for k in all_keys:
        m = re.match(r'([A-Za-z]+\d{4})', k)
        if m:
            prefix_map.setdefault(m.group(1), []).append(k)

    def resolve(tok):
        """Full bib key(s) a citation token names: exact first, unique AuthorYEAR prefix second."""
        if tok in all_keys:
            return [tok]
        cands = prefix_map.get(tok, [])
        return sorted(cands)

    def keys_in(text):
        """Keys a span names, short forms resolved. Ambiguous prefixes are counted, not dropped."""
        out = []
        for tok in KEY.findall(text):
            ks = resolve(tok)
            if len(ks) > 1:
                ambiguous.append(f'{tok} -> {", ".join(ks)}')
            out.extend(ks)
        return sorted(set(out))

    # Sources: every text file in the key's Literature directory, plus the key's PDF (which may sit loose
    # in a theme folder with no directory of its own, as Aregawi2026Noradrenergic does).
    pdf, sidecars = {}, {}
    for root, dirs, files in os.walk(a.literature):
        for f in files:
            p = os.path.join(root, f)
            if f.endswith('.pdf'):
                pdf.setdefault(f[:-4], []).append(p)
            elif f.endswith('.txt'):
                sidecars.setdefault(os.path.basename(root), []).append(p)
    cache = {}

    def src_text(key):
        """The whole filed text of one paper, whitespace-collapsed, as one string.

        A quotation may cross a line break in pdftotext output, so matching line by line rejects quotations
        the source prints — Camara's conclusion sentence is split across two PDF lines and the per-line test
        called it fabricated. Match the document.
        """
        if key in cache:
            return cache[key]
        parts = []
        for d in glob.glob(f'{a.literature}/**/{key}', recursive=True):
            for f in glob.glob(os.path.join(d, '*.txt')):
                parts.append(open(f, encoding='utf-8', errors='replace').read())
        for q in pdf.get(key, []):
            parts.append(subprocess.run(['pdftotext', '-q', q, '-'],
                                        capture_output=True, text=True, errors='replace').stdout)
        cache[key] = norm('\n'.join(parts))
        return cache[key]
    allow = {}
    for spec in a.allow:
        ph, _, why = spec.partition('||')
        allow[norm(ph)] = why or '(no reason given)'

    findings, examined, attributed, verified, selfattr = [], 0, 0, 0, 0
    skipped_nonprose, record_terms = 0, 0
    ambiguous, cross = [], []
    unfiled = []

    def check(quote, keys, where, clause_text='', clause_keys=()):
        """Verify a quotation against the keys its own clause names.

        Several keys in one clause is normal prose — a row comparing Camara with Osianlis. The quotation is
        verified if any named source prints it; reporting it as fabricated when only the last key on the
        line was tried put false findings on real quotations.
        """
        nonlocal attributed, verified, selfattr
        # Markdown emphasis inside a quotation is a formatting artifact of the record, not part of the quoted
        # words: `**a sample of 390 participants was required**` quotes the PDF. Strip the markers before
        # matching, so the gate checks the words and not the record's styling.
        quote = re.sub(r'[*`]', '', quote)
        if norm(quote) in allow:
            verified += 1
            return
        if not keys:
            findings.append(('QUOT_NO_KEY', f'{where}: "{quote[:60]}" is quoted with no cite key in its clause'))
            return
        attributed += 1
        q = norm(quote)
        low = clause_text.lower()   # the quotation's own clause, never the where-string
        if any(m in low for m in SELF_AUTHOR):
            selfattr += 1
            return
        seen = False
        for key in keys:
            body = src_text(key)
            if not body:
                unfiled.append(f'{where}: "{quote[:60]}" attributed to @{key} (no filed PDF/abstract)')
                continue
            seen = True
            if q in body:
                verified += 1
                if clause_keys and key not in clause_keys:
                    # Block attribution widens the net a quotation may be verified against. Verification by a
                    # key the quotation's own sentence does not name is printed, so a reader can see a quote
                    # that is true of one paper sitting in a sentence about another.
                    cross.append(f'{where}: "{quote[:60]}" verified in @{key}; its own clause names '
                                 f'{", ".join("@" + k for k in clause_keys)}')
                return
        if not seen:
            return
        findings.append(('QUOT_NOT_IN_SOURCE',
                         f'{where}: "{quote[:60]}" is quoted as the words of '
                         f'{", ".join("@" + k for k in keys)}; the string does not appear in the filed '
                         f'PDF/abstract for any of them'))

    # Markdown: attribute by clause, then line, then enclosing block.
    #
    # G0 round 7 (cynic F1): the Markdown path attributed by line only. Records write a fact as a wrapped
    # block — a numbered item whose cite key sits on the item's first line while the quotation sits on its
    # third — so a quotation attributed by line found no key, was dropped, and the header never said so.
    # Control run, same day: a fabricated quotation inserted in the guide's block shape reported
    # `findings: 0`, exit 0. Two changes follow. (1) A quote inherits keys from its enclosing block, so a
    # fabricated quotation inside a block that names a key is checked. (2) Every skipped span is counted and
    # printed, so the header reports the quotations in the files and the ones the gate opened, not one
    # number a reader cannot check.
    for p in a.doc:
        if not os.path.isfile(p):
            findings.append(('MISSING_DOC', p))
            continue
        lines = open(p, encoding='utf-8', errors='replace').read().split('\n')
        for first, last, unit, _off in units(lines):
            pairs, odd = quote_pairs(unit)
            if odd:
                findings.append(('QUOTE_UNBALANCED',
                                 f'{p}:{first + 1}: the quotation marks in this paragraph (lines '
                                 f'{first + 1}–{last + 1}) do not pair, so no quotation in it can be audited'))
            for q_open, _q_close, q in pairs:
                ln = first + unit.count('\n', 0, q_open)
                if '://' in q or q.strip().count(' ') < 1 or len(q) < 8:
                    skipped_nonprose += 1
                    continue
                examined += 1
                span = clause_of(unit, q_open)
                keys = keys_in(unit[span[0]:span[1]])
                if not keys:
                    keys = keys_in(unit)
                if not keys:
                    keys = keys_in(block_of(lines, ln))
                if not keys:
                    record_terms += 1
                    if not a.record_terms_ok:
                        findings.append((
                            'QUOT_NO_KEY',
                            f'{p}:{ln + 1}: "{q[:60]}" is quoted in a record with no cite key in its '
                            'clause, unit, or block. A quotation with no named source is read as a paper\'s '
                            'words. Write cycle wording in backticks, or name the key.'))
                        continue
                check(q, keys, f'{p}:{ln + 1}', unit[span[0]:span[1]], keys_in(unit[span[0]:span[1]]))

    # Typst: attribute by the enclosing bibliography block
    global apx
    for p in a.typ:
        if not os.path.isfile(p):
            findings.append(('MISSING_FILE', p))
            continue
        apx_full = open(p, encoding='utf-8', errors='replace').read()
        apx = apx_full
        line_offset = 0
        if a.section:
            cuts = []
            for lab in a.section:
                i = apx.find(lab)
                if i < 0:
                    continue
                j = apx.find('\n== ', i + len(lab))
                cuts.append((i, len(apx) if j < 0 else j))
            apx = '\n'.join(apx[i:j] for i, j in cuts)
            # keep the file's own line numbers in the report: a reviewer needs a location to open
            line_offset = apx_full[:cuts[0][0]].count('\n')
        blocks = blocks_of(apx)
        apx_lines = apx.split('\n')
        for first, last, unit, off in units(apx_lines):
            pairs, odd = quote_pairs(unit)
            if odd:
                findings.append(('QUOTE_UNBALANCED',
                                 f'{p}:{first + 1 + line_offset}: the quotation marks in this paragraph '
                                 f'(lines {first + 1 + line_offset}\u2013{last + 1 + line_offset}) do not pair, '
                                 f'so no quotation in it can be audited'))
            for q_open, _q_close, q in pairs:
                # A DOI/URL in quotes is a link, not a claim about a paper's words, and a single token is not
                # prose. Counting them made the gate report 3,060 findings, of which almost none were
                # quotations. Typst links are written #link("url")[text]; the quote inside #link( is an
                # argument, not prose.
                if '://' in q or q.strip().count(' ') < 1 or len(q) < 8:
                    skipped_nonprose += 1
                    continue
                ln = first + unit.count('\n', 0, q_open)
                if unit[max(0, q_open - 12):q_open].endswith('link('):
                    skipped_nonprose += 1
                    continue
                examined += 1
                keys = keys_in(unit)
                if not keys:
                    keys = keys_in(' '.join(KEY.findall(' '.join(block_key(blocks, unit, off + q_open)))))
                check(q, keys, f'{p}:{ln + 1 + line_offset}',
                      clause_around(unit, q_open, len(q)), keys_in(unit))

    for kind, where in sorted(findings):
        print(f'  [{kind}] {where}')
    for u in sorted(set(unfiled)):
        print(f'  [QUOT_UNFILED_SOURCE] {u}')
    for c in sorted(set(cross))[:12]:
        print(f'  [QUOT_VERIFIED_IN_OTHER_KEY] {c}')
    for a_tok in sorted(set(ambiguous))[:12]:
        print(f'  [QUOT_AMBIGUOUS_PREFIX] {a_tok} — a short form naming more than one filed key; the gate '
              f'accepts the quotation if any candidate prints it, and the citation is ambiguous on the page')
    print(f'quoted_string_audit: quotations examined: {examined}; attributed to a key: {attributed}; '
          f'verified in that source: {verified}; self-attributed: {selfattr}; '
          f'unfiled-source notes: {len(set(unfiled))}; '
          f'quoted spans skipped as non-prose (link/URL/single token): {skipped_nonprose}; '
          f'record quotations naming no key: {record_terms}; '
          f'verified by a key outside the quotation\'s own clause: {len(set(cross))}; '
          f'ambiguous short-form citations: {len(set(ambiguous))}; '
          f'findings: {len(findings)}')
    if examined == 0:
        print('quoted_string_audit: examined nothing — the invocation checked no quotation (a vacuous pass)')
        return 1 if a.strict else 0
    return 1 if (a.strict and findings) else 0


if __name__ == '__main__':
    sys.exit(main())
