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
               'our phrasing', 'our text', 'rule text', 'rule as worded', 'skill rule')

CLAUSE = re.compile(r'[;|]|\n|\bvs\.?\b|\.(?!\d)(?=\s|$)')
BLOCK = re.compile(r'^=== .*?—', re.M)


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
    ap.add_argument('--markdown-no-key', action='store_true',
                    help='also report quotations in Markdown that carry no key. Off by default: a plan quoting '
                         '"Only measured" as a term is not claiming a paper wrote it. Document text (.typ) has '
                         'no such exemption — a quotation there is read as the paper\'s words.')
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

    fl = load_ledger_module()
    stream_keys, all_keys, _ = fl.load_stream_keys(a.bib_dir, a.stream)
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
    unfiled = []

    def check(quote, keys, where, clause_text=''):
        """Verify a quotation against the keys its own clause names.

        Several keys in one clause is normal prose — a row comparing Camara with Osianlis. The quotation is
        verified if any named source prints it; reporting it as fabricated when only the last key on the
        line was tried put false findings on real quotations.
        """
        nonlocal attributed, verified, selfattr
        if norm(quote) in allow:
            verified += 1
            return
        if not keys:
            findings.append(('QUOT_NO_KEY', f'{where}: "{quote[:60]}" is quoted with no cite key in its clause'))
            return
        attributed += 1
        q = norm(quote)
        low = (where + ' ' + clause_text).lower()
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
                return
        if not seen:
            return
        findings.append(('QUOT_NOT_IN_SOURCE',
                         f'{where}: "{quote[:60]}" is quoted as the words of '
                         f'{", ".join("@" + k for k in keys)}; the string does not appear in the filed '
                         f'PDF/abstract for any of them'))

    # Markdown: attribute by clause
    for p in a.doc:
        if not os.path.isfile(p):
            findings.append(('MISSING_DOC', p))
            continue
        for ln, line in enumerate(open(p, encoding='utf-8', errors='replace').read().split('\n'), 1):
            for m in QUOTE.finditer(line):
                if '://' in m.group(1) or m.group(1).strip().count(' ') < 1:
                    continue
                examined += 1
                span = clause_of(line, m.start())
                keys = [k for k in KEY.findall(line[span[0]:span[1]]) if k in all_keys]
                if not keys:
                    keys = [k for k in KEY.findall(line) if k in all_keys]
                    if not keys and not a.markdown_no_key:
                        continue          # a quoted term in a record, not a claim about a paper
                check(m.group(1), keys, f'{p}:{ln}', line[span[0]:span[1]])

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
        for m in QUOTE.finditer(apx):
            q = m.group(1)
            # A DOI/URL in quotes is a link, not a claim about a paper's words, and a single token is not
            # prose. Counting them made the gate report 3,060 findings, of which almost none were quotations.
            if '://' in q or q.strip().count(' ') < 1:
                continue
            # Typst links are written #link("url")[text]; the quote inside #link( is an argument, not prose.
            pre = apx[max(0, m.start() - 12):m.start()]
            if pre.endswith('link(') or '\n' in q:
                continue
            examined += 1
            line_start = apx.rfind('\n', 0, m.start()) + 1
            line = apx[line_start:apx.find('\n', m.start())]
            keys = sorted(set(KEY.findall(line)) & all_keys)
            if not keys:
                keys = sorted(block_key(blocks, line, m.start()) & all_keys)
            check(m.group(1), keys, f'{p}:{apx.count(chr(10), 0, m.start()) + 1 + line_offset}', line)

    for kind, where in sorted(findings):
        print(f'  [{kind}] {where}')
    for u in sorted(set(unfiled)):
        print(f'  [QUOT_UNFILED_SOURCE] {u}')
    print(f'quoted_string_audit: quotations examined: {examined}; attributed to a key: {attributed}; '
          f'verified in that source: {verified}; self-attributed: {selfattr}; '
          f'unfiled-source notes: {len(set(unfiled))}; '
          f'findings: {len(findings)}')
    if examined == 0:
        print('quoted_string_audit: examined nothing — the invocation checked no quotation (a vacuous pass)')
        return 1 if a.strict else 0
    return 1 if (a.strict and findings) else 0


if __name__ == '__main__':
    sys.exit(main())
