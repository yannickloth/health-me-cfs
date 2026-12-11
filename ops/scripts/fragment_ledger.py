#!/usr/bin/env python3
"""fragment_ledger.py — build a figure ledger that `fragment_drift.java` can gate.

Creation card (ops/AGENTS.md rule 7)
  Replaces / extends: new capability; the input side of
    ops/scripts/fragment_drift.java (which verifies a ledger but does not build one).
    It extends that script's ledger format, it does not duplicate its verdicts.
  Why: at the G0 decision gate of the adhd-menopause-dopamine-midlife cycle, a key-existence
    check passed while three invented figures and one invented certainty were present in the
    decision document. A check that verifies structure, not figures, misses fabrication.
  Verify:
    python3 ops/scripts/fragment_ledger.py --stream <slug> \
        --doc tmp/synthesis-<slug>-<date>.md \
        --out ops/research/fragments-<slug>-<date>.md
    java ops/scripts/fragment_drift.java --strict ops/research/fragments-<slug>-<date>.md
    Expected: every figure in the scanned document that the filed sources report resolves to a
    literal fragment; each uncovered figure appears in the printed coverage denominator.
    A figure with no support in ANY cycle source emits a sentinel fragment, which
    fragment_drift.java reports as FRAGMENT_DRIFT — the fabrication signal, blocking in --strict.
  Semantics:
    This builder is informational (exit 0); the gate is fragment_drift.java --strict.
    Row classes, recorded in the row's page/section field:
      pdf-fragment        figure found in the filed PDF
      abstract-sidecar    figure found in Literature/<cat>/<KEY>/abstract.txt (no PDF filed)
      cross-attributed    figure found in another cycle key's source; the row is filed under the
                          owning key, because an unattributed numeral found anywhere is NOT
                          evidence that the cited paper reported it
      derived             figure is arithmetic over source-reported numbers; the row carries the
                          expression, which this script evaluates (an unevaluated derivation is
                          a prose claim, not a check)
      unsourced           no support anywhere -> sentinel fragment -> FRAGMENT_DRIFT
    Coverage is a gate output: the builder prints figures found, rows emitted, and the list of
    figures with no row, so the ledger's denominator is visible to the reviewer.
    Fragment quality rule: a fragment must carry >= --min-frag characters including at least
    --min-prose alphabetic characters, so a bare numeral in a table cell cannot certify itself.

Usage
  python3 ops/scripts/fragment_ledger.py --stream SLUG --doc FILE [--doc FILE ...]
      [--appendix SECTION_LABEL FILE] [--derived FILE] [--out FILE]
      [--bib-dir src/main/typst/mecfs/bib] [--literature Literature]
      [--min-frag 25] [--min-prose 15]
"""
import argparse
import collections
import os
import re
import subprocess
import sys
import tempfile

SENTINEL = 'NOT-FOUND-IN-FILED-SOURCE this figure has no literal support in the source'
NUM = re.compile(r'(?<![\w.])\d{1,3}(?:,\d{3})*(?:\.\d+)?(?![\w])')
KEYRE = re.compile(r'`@?([A-Z][A-Za-z]+\d{4}[A-Za-z]*)`')
# Strips reference syntax, not content. The original pattern dropped every bracketed span, and Typst writes
# content in brackets: a fabricated CI "[−1.0, 1.0]" in a cycle appendix line vanished from the ledger's
# token set, so the gate never inventoried the figure it exists to catch (G0 round 5, CRITICAL). The colon
# branch had the same defect in prose — "patients: 1.88" lost its leading digit. Keep only cross-reference
# shapes: a bracketed span followed by a link target, and digits that follow a section/line label.
XREF = re.compile(r'\[[^\]]*\]\([^)]*\)|\b(?:sec|subsec|ch|line|fig|tab)[\w-]*:\s*\d+(?:[-\u2013]\s*\d+)?')
YEAR = re.compile(r'(19|20)\d\d')
ALLOWED_EXPR = re.compile(r'^[\d+\-*/(). ]+$')


def load_stream_keys(bib_dir, stream):
    """Stream keys, plus the certainty values the bib records for every key.

    A certainty is not paper content: 0.27 appears in no PDF because no paper prints it. It is the
    pipeline's own score, so its source of truth is the bib. The ledger therefore has a separate
    verification class for scores (verifiable-source=bib-certainty) — otherwise the gate either
    ignores every certainty value, as the first ledger did, or reports every certainty value as an
    unsourced figure, which is noise that hides real fabrications.
    """
    keys, all_keys, certs = set(), set(), {}
    for root, _, files in os.walk(bib_dir):
        for f in files:
            if f.endswith('.bib'):
                txt = open(os.path.join(root, f), encoding='utf-8').read()
                for m in re.finditer(r'@article\{(\w+),(.*?)\n\}', txt, re.S):
                    all_keys.add(m.group(1))
                    c = re.search(r'certainty\s*=\s*\{([\d.]+)\}', m.group(2))
                    if c:
                        certs[m.group(1)] = c.group(1)
                    if stream in m.group(2):
                        keys.add(m.group(1))
    return keys, all_keys, certs


INTERNAL_REF = re.compile(
    r'(skill|summary|log|plan|appendix[- ]h|apph|checkpoint|sec|subsec|subsubsec|§|lines?|rows?|'
    r'tables?|round|rev|g0|g1|g2|g3|g4|phase|tier|fig|qa|ql|n\s*≥|>\s*=|<=)\s*:\s*$', re.I)


IDENTIFIER = re.compile(r'(10\.\d{4,9}/|\bdoi\b|\bpmid\b|\bpmcid\b|\bhttp|\barkat\b|\bark:)', re.I)


def is_internal_ref(clean, start):
    """True when the token is a pointer, not a quantity.

    Two kinds. A pipeline pointer (skill:772, summary:176, §8 row 11) — a line number in an artifact.
    A bibliographic identifier (DOI 10.1111/eci.14318, PMID, PMC, a label like ark:1234): its digits are
    an index, and no gate should demand that a study's results contain them.
    """
    window_before = clean[max(0, start - 14):start]
    if INTERNAL_REF.search(window_before):
        return True
    return bool(IDENTIFIER.search(clean[max(0, start - 22):start + 4]))


def index_sources(literature, wanted):
    """key -> the source PDF and the abstract sidecar.

    Round 12 (2026-12-11): the first version kept the LAST `*.pdf` an `os.walk` happened to reach, so
    filing a supplementary PDF beside the main one silently re-pointed the key's source at the
    supplement. The ledger then quoted captions from `Andy2024MHTCognitionMeta_SupplementaryImages.pdf`
    while the drift gate resolved the main PDF and reported both rows as drift. Prefer the corpus
    convention `<KEY>.pdf` (the file named after the key); fall back to the sorted first PDF only when
    that file is absent, so an added supplement cannot move a source.
    """
    pdf, sidecar = {}, {}
    for root, _, files in os.walk(literature):
        base = os.path.basename(root)
        if base not in wanted:
            continue
        pdfs = sorted(f for f in files if f.endswith('.pdf'))
        named = f'{base}.pdf'
        if named in pdfs:
            pdf[base] = os.path.join(root, named)
        elif pdfs:
            pdf[base] = os.path.join(root, pdfs[0])
        if 'abstract.txt' in files:
            sidecar[base] = os.path.join(root, 'abstract.txt')
    # A PDF filed loose at a category root is named after its key
    # (`Literature/neurological/Aregawi2026Noradrenergic.pdf`), not folded into a
    # `<KEY>/` directory. Keying sources by directory name alone reported "no source
    # file" for those keys, so 20 Aregawi figures sat outside the gate that exists to
    # catch invented numbers (round 12, 2026-12-11, sophist F2). Index those too.
    for root, _, files in os.walk(literature):
        for f in files:
            if not f.endswith('.pdf'):
                continue
            stem = f[:-len('.pdf')]
            if stem in wanted and stem not in pdf:
                pdf[stem] = os.path.join(root, f)
    return pdf, sidecar


def lines_of(key, pdf, sidecar, cache):
    if key in cache:
        return cache[key]
    out = None
    if key in pdf:
        with tempfile.TemporaryDirectory() as d:
            p = os.path.join(d, 't.txt')
            subprocess.run(['pdftotext', '-q', pdf[key], p], check=False)
            if os.path.exists(p):
                out = [l.strip() for l in open(p, encoding='utf-8', errors='replace').read().split('\n') if l.strip()]
    if out is None and key in sidecar:
        out = [l.strip() for l in open(sidecar[key], encoding='utf-8', errors='replace').read().split('\n') if l.strip()]
    cache[key] = out
    return out


def canonical_rendering(tok, line):
    """The rendering of `tok` to print, chosen from ONE line under a total order.

    Equal-length renderings ("12 679" and "12,679") trade places if the choice iterates a set without a
    total order, and the ledger then prints a different rendering on each run: a reviewer diffing two runs
    of the same input sees changed lines and stops trusting the artifact. Order by (-length, string), and
    pick only after the quoted fragment is fixed.
    """
    hits = [v for v in variants(tok) if contains_fig(line, v)]
    return sorted(hits, key=lambda x: (-len(x), x))[0] if hits else tok


def contains_fig(line, tok):
    """Boundary-clean numeral match — the same rule the PDF gate applies.

    Plain substring matching produced FALSE verifications: the first ledger "verified" the claim
    "0.45" against a table cell printing "2.45", and "0.33" against "0.338". A row quoting a cell that
    contains a longer number as support for a shorter one is worse than no row: it launders a
    fabrication into a checked figure. An occurrence counts only when neither neighbouring character is
    a digit — "0.45)", " 0.45 ", "14,914," match; "2.45", "0.338", "-0.413" do not.
    """
    for v in variants(tok):
        for m in re.finditer(re.escape(v), line):
            before = line[m.start() - 1] if m.start() else ' '
            after = line[m.end()] if m.end() < len(line) else ' '
            if before.isdigit() or after.isdigit():
                continue
            return True
    return False


def first_fig_line(body, tok):
    return next((i for i, l in enumerate(body) if contains_fig(l, tok)), None)


def variants(tok):
    """Every rendering of a number that a source may print.

    Sources differ: "14,914" (Andy), "3 931 532" (Zhang, thin spaces), ".49" for 0.49 (Hendrix
    prints SMDs without a leading zero). A gate that misses a rendering reports a true figure as
    fabrication, and the reviewer learns to ignore the gate — the worse failure.
    """
    base = tok.replace(',', '').replace(' ', '')
    out = {tok, base}
    if '.' in base and base.startswith('0.'):
        out.add(base[1:])            # 0.49 -> .49 / 0.49
    grouped_sp, grouped_com = '', ''
    # Thousands grouping applies to integers of more than three digits, never to a decimal. Grouping a
    # decimal's digits produced the nonsense renderings "1,.13" and "0 .76" for 1.13 and 0.76, which the
    # ledger printed as source renderings; because those candidates tie in length, the printed rendering
    # also changed between runs, which makes the gate non-reproducible.
    if '.' not in base and len(base) > 3:
        for i, ch in enumerate(reversed(base)):
            grouped_sp = ch + grouped_sp
            grouped_com = ch + grouped_com
            if (i + 1) % 3 == 0 and i + 1 < len(base):
                grouped_sp = ' ' + grouped_sp
                grouped_com = ',' + grouped_com
        out.add(grouped_sp)
        out.add(grouped_com)
    return {v for v in out if v}


def prose_len(s):
    return len(re.findall(r'[A-Za-z]', s))


# fragment_drift.java's quoted-fragment regex is `"([^"]{15,})"` — 15 characters minimum.
GATE_MIN_FRAGMENT = 15


def pick_fragment(body, i, min_frag, min_prose):
    """A literal fragment from ONE source line, widened to two lines only when needed.

    Two rules, each learned from the gate being wrong in a specific way:
      * Minimum size — at least --min-frag characters, of which --min-prose are alphabetic. A bare
        numeral in a table cell cannot certify itself: "1.80" is a CI bound in several papers at once,
        so a short fragment lets an invented number pass by coincidence.
      * Stay on one line where the line is long enough. fragment_drift.java reads figures out of the
        fragment as well as from the figures field, so a four-line fragment of a results table makes
        the row report a dozen numerals nobody claimed, and the finding list stops being readable.
    """
    # Widen over **successive non-blank lines** until the fragment clears every floor at once:
    # --min-frag, --min-prose, and GATE_MIN_FRAGMENT. The third floor is the drift gate's own
    # quoted-fragment regex, `"([^"]{15,})"`: a fragment shorter than 15 characters does not
    # parse as a quote, the gate reads it as an empty fragment, and reports the row's own figure as
    # missing (round 8: 5 such findings, e.g. a 7-character Gleason table cell "62.238 2"). The
    # old rule widened exactly ONE line, and a table cell is followed by a blank line, so the
    # widening did nothing. Contiguity is preserved: the lines are joined in source order, and the
    # gate normalizes whitespace, so a joined span is still a literal span of the source text.
    frag = body[i].strip()
    k = i + 1
    while k < len(body) and (len(frag) < min_frag or prose_len(frag) < min_prose
                             or len(frag) < GATE_MIN_FRAGMENT):
        nxt = body[k].strip()
        if nxt:
            frag = (frag + ' ' + nxt).strip()
        k += 1
    frag = frag.strip()
    # Window, don't chop: a fragment truncated at the line's head drops the very numeral the row
    # claims, and the gate reports the row's own figure as missing. Round 8 (the widening of
    # keep_token) made this cap visible: a §8 inventory row is ONE line carrying a dozen claimed
    # figures, and a 220-character window cannot contain them, so the drift gate reported the
    # row's own figures as `FIGURE_MISMATCH` (20 such warnings at round 8). A markdown table row is
    # the natural unit — the row's figures all live in it — so the window spans the row, capped at
    # 900 so a multi-row table cannot be swallowed.
    cap = 900 if body[i].lstrip().startswith('|') else 220
    if len(frag) > cap:
        frag = frag[:cap].rstrip()
    return frag


# keep_token's default is KEEP. Round 8 (F4, HIGH) found the predicate built as a keep-list, which
# dropped 174 of the 482 numeral sites in the cycle's appendix section: "20 drug-naive adults with
# ADHD", "16 high-functioning adult males with ASD vs 24 age/sex-matched controls", "*Sample:* n=20
# vs 20", "43 clinically and cognitively normal women aged 40–60 y", "ages 35–39", "10 → 20 per 1000",
# "transdermal estradiol 50 µg/d", "aged 45–60 y", every percentage written "48 %", and its own three
# docstring examples (`n=20`, `37 studies`, `24 RCTs` — all returned False). A numeral the gate will
# not read is invisible work: the sample size a reader checks first is exactly the shape that list
# dropped, because a noun two words away, an abbreviated unit, a leading space before "%", and a
# counting word **before** the token all fell outside it.
#
# So the rule is inverted and small: drop only what is not a quantity, by pattern — a year, a date
# part, a journal volume(issue), a page range, a list marker, and the references `is_internal_ref`
# already removes. Everything else is examined, and the examined/dropped counts are printed per scope
# (--count-scope) so a narrowing is visible in the gate's own output. Over-keeping costs an
# UNCOVERED finding that is printed; under-keeping costs silence.
DATE = re.compile(r'\b\d{4}-\d{1,2}-\d{1,2}\b')   # a document date is not a figure; stripped at scan
DROP_VOLUME_TAIL = re.compile(r'^\(\s*\d{1,3}\)\s*:')      # "68(1):e133" → 68 is the volume
DROP_ISSUE_HEAD = re.compile(r'\(\s*$')                    # head ends at an open paren: "68("
DROP_ISSUE_TAIL = re.compile(r'^\)\s*:')
DROP_LIST = re.compile(r'^\s*(?:[-*]|\d{1,3}\.)\s*$')      # the token is a list marker: "- 5. Severity"
DROP_AFTER_LIST = re.compile(r'^\s*[.)]\s')
YEARISH = re.compile(r'(1[89]\d{2}|20\d{2})')


def keep_token(tok, after='', before=''):
    """Is this numeric token a figure the gate must read?

    KEEP by default; see the note above for why. Drops: a year (1900–2099), a date part inside
    `YYYY-MM-DD`, a journal volume followed by `(issue)`, a list marker, and internal references
    (handled by `is_internal_ref`). Decimals, comma-grouped integers, percentages, counts and doses
    are all kept, including every SMD/RR below 1.05 — a rule that skipped sub-1.05 values would skip
    most of an evidence base made of standardized mean differences.
    """
    if YEARISH.fullmatch(tok):
        return False
    tail, head = after.lstrip(), before.rstrip()
    if DROP_VOLUME_TAIL.match(after):
        return False                       # journal volume: "2025;68(1):e133"
    if DROP_ISSUE_HEAD.search(head) and DROP_ISSUE_TAIL.match(after):
        return False                       # the issue number inside "68(1):e133"
    if DROP_AFTER_LIST.match(tail) and DROP_LIST.search(before):
        return False                       # "- 5. Severity applicability"
    return True


SCORE_MARKERS = re.compile(
    r'(certainty|cert\b|score\b|weight|raw\b|discount|population 0\.|bump|floor|cap\b|tier|band|'
    r'corpus value|tier-insensitive|\u00d7|>=|<=|\u2264|\u2265|0\.[0-9]{2}\s*(gate|floor|line|band))',
    re.I)
# Deliberate limits, stated so a reader knows what the class can hide:
#   * A bare arrow and a bare "x" are NOT markers — the document writes "SMD -1.853 -> MMSE decline" in
#     prose, and treating an arrow as a score marker would move real paper effect sizes into the class
#     that skips PDF verification.
#   * "population 0." is a marker because the appendix score line is written "0.80 (raw; population 0.75
#     -> discounted 0.60)". A real study figure printed within 60 characters of that phrasing would be
#     classified as a pipeline value and skip the PDF check. The plan's cap is the mitigation: prose that
#     carries a number must name the number's class, and cert_drift.py checks every container's number
#     against the bib.


def is_score(clean, start):
    """True when a decimal token is the pipeline's own number (certainty, raw, weight, a gate band),
    not a quantity reported by a study.

    Decided by the words beside it, not by matching against the set of every certainty in the corpus:
    a corpus-wide value set also contains most SMDs and CI bounds in the literature, so real measured
    effects (0.79) get reported as "score not in the bib" and the gate's output becomes noise.
    """
    if '.' not in clean[start:start + 4]:
        return False
    window = clean[max(0, start - 60):start + 40]
    return bool(SCORE_MARKERS.search(window))


CLAUSE = re.compile(r'[.;|]|\bvs\.?\b|\bm/s\b')


def clause_spans(text):
    """Split a line into clauses.

    A figure belongs to the cite key **in its own clause**. "PD RR 1.38 (0.76–2.49) null; parkinsonism
    RR 1.80 (@Ali2024) positive; @Gleason2024 all-null" must not be read as if 1.80 sat in Gleason's
    clause. Character windows get this wrong in both directions: a window wide enough to reach a key
    across a semicolon attributes the number to the wrong study, and a window narrow enough to avoid
    that reports honest multi-clause lines as unattributed.
    """
    spans, start = [], 0
    for m in CLAUSE.finditer(text):
        spans.append((start, m.start()))
        start = m.end()
    spans.append((start, len(text)))
    return [(a, b) for a, b in spans if b > a]


def owners_in_window(clean, start, keys_present, before=70, after=25):
    """Keys in the same clause as the figure, nearest first."""
    span = next(((a, b) for a, b in clause_spans(clean) if a <= start < b), (0, len(clean)))
    cands = sorted([(abs(pos - start), pos, k) for pos, k in keys_present if span[0] <= pos < span[1]])
    if not cands:
        return []
    # A clause with exactly one key: that key owns every figure in it. With several keys, take the
    # nearest preceding one; a figure placed before every key in its clause is attributed to the
    # first key that follows it, which is how "SMD 0.49 (@Key)" is written.
    if len({k for _, _, k in cands}) == 1:
        return [cands[0][2]]
    before_keys = [c for c in cands if c[1] < start]
    if before_keys:
        return [before_keys[-1][2]]
    after_keys = [c for c in cands if c[1] >= start]
    return [after_keys[0][2]] if after_keys else []


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--stream', required=True)
    ap.add_argument('--doc', action='append', default=[])
    ap.add_argument('--appendix', nargs=2, metavar=('SECTION_LABEL', 'FILE'))
    ap.add_argument('--derived', help='file of lines: KEY | figure | arithmetic expression')
    ap.add_argument('--out')
    ap.add_argument('--check-committed', metavar='LEDGER', default=None,
                    help='Fail (exit 1) unless the committed ledger file has EXACTLY the content these '
                         'inputs produce. Round 8 (F2, HIGH): the drift gate `fragment_drift.java --strict '
                         '<ledger>` reads the ledger file on disk. When the committed ledger is a stale '
                         'build, the gate reads text the cycle no longer contains and prints 0 findings — '
                         'measured at 87be2d0c: the committed ledger was 15 commits behind (row-content '
                         'hash 69bf914885c85f7b, 220 tokens, 428 findings) while the same inputs built '
                         '2866905899091a0f, 225 tokens, 440 findings, and the drift gate passed on both. '
                         'A gate over a stale artifact is a gate over the past. This option makes '
                         'staleness a finding. The header line naming --out is excluded from the '
                         'comparison (it names the output path, not content).')
    ap.add_argument('--count-scope', action='store_true',
                    help='print, per scanned scope, how many numeral sites were examined and how many '
                         'keep_token dropped. Round 8 (F4): the drop count was invisible, which is how a '
                         'predicate that dropped its own docstring examples passed for 7 rounds.')
    ap.add_argument('--bib-dir', default='src/main/typst/mecfs/bib')
    ap.add_argument('--literature', default='Literature')
    ap.add_argument('--min-frag', type=int, default=25)
    ap.add_argument('--min-prose', type=int, default=15)
    ap.add_argument('--score-table', default='ops/research/literature-summary-{stream}-*.md',
                    help='the Phase 1 score table; its raw/weight/discounted numbers form the cycle score vocabulary')
    ap.add_argument('--record', action='append', default=[], metavar='NUMBER=SOURCE',
                    help='figures that count the cycle itself (queries, screened papers, keys), each with the '
                         'artifact that reports it; a record number with no entry is an uncovered figure. '
                         'Repeatable, and each occurrence may carry several pairs separated by semicolons.')
    ap.add_argument('--fail-on-uncovered', action='store_true',
                    help='exit non-zero when a figure has no verification class. Use on document-text scopes '
                         '(the new .typ files), not on scratch Markdown, where narrative sentences legitimately '
                         'carry figures whose key sits in another clause.')
    ap.add_argument('--scheme-constants',
                    default='0.05,0.10,0.15,0.25,0.30,0.40,0.45,0.50,0.60,0.70,0.80,0.85,1.00',
                    help='skill-defined band constants (gates, caps, floors). These are not paper figures and '
                         'have no PDF; they are thresholds defined by the skill, not measured quantities.')
    a = ap.parse_args()

    stream_keys, all_keys, bib_certs = load_stream_keys(a.bib_dir, a.stream)
    # Cycle score vocabulary: the certainties the bib records for this stream's keys, plus every number in
    # the Phase 1 score table (raw, weight, discounted). A score outside this set is a finding. A score
    # inside it is verified against the bib/score table, not against a PDF — no PDF prints 0.27.
    vocab = set(bib_certs.values())
    import glob as _glob
    for f in sorted(_glob.glob(a.score_table.replace('{stream}', a.stream))):
        txt = open(f, encoding='utf-8', errors='replace').read()
        for m in re.finditer(r'(?<![\w.])\d\.\d{1,3}(?![\w])', txt):
            vocab.add(m.group(0))
    scheme = {s.strip() for s in a.scheme_constants.split(',') if s.strip()}
    records = {}
    for spec in a.record:
        for pair in spec.split(';'):
            n, _, src = pair.partition('=')
            if n.strip():
                records[n.strip()] = src.strip() or '(no source given)' 

    pdf, sidecar = index_sources(a.literature, all_keys)
    cache = {}
    derived = {}
    if a.derived and os.path.isfile(a.derived):
        for ln in open(a.derived, encoding='utf-8'):
            # Comment lines are documentation inside the data file (where the record figures live). Reading
            # them as expressions would create rows for keys nobody cites, and a record line, which has many
            # pipe fields, would silently become a bogus derived entry.
            if ln.lstrip().startswith('#'):
                continue
            parts = [p.strip() for p in ln.split('|')]
            if len(parts) == 3:
                derived[(parts[0], parts[1])] = parts[2]

    harvest = []
    for p in a.doc:
        if os.path.isfile(p):
            harvest.append((p, open(p, encoding='utf-8').read()))
    if a.appendix:
        label, path = a.appendix
        if os.path.isfile(path):
            t = open(path, encoding='utf-8').read()
            i = t.find(label)
            harvest.append((path + ' [' + label + ']', t[i:] if i >= 0 else ''))

    pairs, score_rows, total_tokens = {}, {}, set()
    # Round 8 (F4): keep_token's drop count is printed, not hidden. A predicate that silently narrows
    # the gate's input is invisible for as long as its output stays 0 findings.
    num_sites, num_dropped = collections.Counter(), collections.Counter()
    arith_rows = []      # raw x weight = score, recomputed here
    generic_scores, record_rows = set(), set()
    MULT = re.compile(r'(\d\.\d{2,4})\s*[\u00d7x]\s*(?:weight\s*)?(\d\.\d{2,4})'
                      r'[^\d]{0,24}(\d\.\d{2,4})')
    uncovered = []
    for path, text in harvest:
        lines = text.split('\n')
        headers = []          # column headers of the markdown table currently being scanned
        headers, prev = [], None
        for ln in lines:
            clean = DATE.sub(' ', XREF.sub(' ', ln))
            if prev is not None and re.match(r'^\s*\|[\s:|-]+\|\s*$', prev):
                headers = [c.strip() for c in prev.split('|')]      # placeholder, replaced below
                headers = []
            if re.match(r'^\s*\|[\s:|-]+\|\s*$', ln):
                headers = [c.strip() for c in (prev or '').split('|')]
            prev = ln
            kp = [(m.start(), m.group(1)) for m in KEYRE.finditer(clean) if m.group(1) in stream_keys]
            is_row = clean.strip().startswith('|')
            if is_row:
                cells = clean.split('|')
                widths = [len(c) + 1 for c in cells]           # start offset of each cell
                starts, acc = [], 0
                for w in widths:
                    starts.append(acc)
                    acc += w
                col_of = lambda pos: next((i for i in range(len(cells) - 1, -1, -1)
                                           if starts[i] <= pos), None)
            else:
                col_of = lambda pos: None
            for m in MULT.finditer(clean):
                # names must not shadow the parsed args (a, b) — a shadow turns into an AttributeError
                # dozens of lines later, on the arg object
                raw_v, wt_v, res_v = m.group(1), m.group(2), m.group(3)
                own = owners_in_window(clean, m.start(3), kp, before=120, after=60)
                if not own and len(set(k for _, k in kp)) == 1:
                    own = [kp[0][1]]
                key = own[0] if own else '(unattributed)'
                prod = float(raw_v) * float(wt_v)
                tol = 0.005 + 1e-9
                okmul = abs(prod - float(res_v)) <= tol
                bibv = bib_certs.get(key)
                bib_ok = bibv is not None and abs(float(bibv) - float(res_v)) <= tol
                arith_rows.append((key, raw_v, wt_v, res_v, f'{raw_v} x {wt_v} = {prod:.4f}',
                                   'OK' if okmul else 'MISMATCH',
                                   'bib-agrees' if bib_ok else ('bib-disagrees' if bibv else 'no-bib-value')))
            for m in NUM.finditer(clean):
                tok = m.group(0)
                num_sites[path] += 1
                if not keep_token(tok, clean[m.end():m.end() + 12], clean[max(0, m.start() - 14):m.start()]):
                    num_dropped[path] += 1
                    continue
                if is_internal_ref(clean, m.start()):
                    continue  # a pointer into a pipeline artifact, not a measured quantity
                total_tokens.add(tok)
                # A table column named Cert/Score is the pipeline's own number: the bib is its source.
                ci = col_of(m.start())
                in_cert_col = (ci is not None and ci < len(headers)
                               and re.search(r'cert|score|certainty', headers[ci] or '', re.I))
                if in_cert_col or is_score(clean, m.start()):
                    own = owners_in_window(clean, m.start(), kp, before=120, after=60)
                    if not own and len(set(k for _, k in kp)) == 1:
                        own = [kp[0][1]]           # the whole line cites one key: it owns the line
                    if own and (tok == bib_certs.get(own[0]) or tok in vocab or tok in scheme):
                        score_rows.setdefault(own[0], set()).add(tok)
                    elif own:
                        uncovered.append((own[0], tok,
                                          f'{path}: a number read as a pipeline value (certainty / raw / weight / '
                                          f'threshold) that is neither the bib certainty '
                                          f'({bib_certs.get(own[0])}), nor in the Phase 1 score table, nor a skill '
                                          f'band constant'))
                    elif tok in vocab:
                        generic_scores.add(tok)        # the cycle's own score (bib + Phase 1 score table)
                    elif tok in scheme:
                        generic_scores.add(tok)        # a skill band constant: a threshold, not a figure
                    else:
                        uncovered.append(('(unattributed score)', tok,
                                          f'{path}: a score in no vocabulary — the row must name its source key, '
                                          f'or the number must appear in the bib / Phase 1 score table'))
                    continue
                own = owners_in_window(clean, m.start(), kp, before=120, after=60)
                if not own and len(set(k for _, k in kp)) == 1:
                    own = [kp[0][1]]               # single-key line: the key owns every figure on it
                if not own:
                    if tok in records:
                        record_rows.add((tok, records[tok]))
                        continue
                    amb = sorted({k for pos, k in kp if m.start() - 160 <= pos})
                    uncovered.append(('(unattributed)', tok,
                                      f'{path}: figure has no adjacent key'
                                      + (f' (line cites {", ".join("@" + a for a in amb)})' if amb else
                                         ' — the row names no source key, and it is not a declared cycle record')))
                    continue
                pairs.setdefault(own[0], set()).add(tok)

    rows = []
    for key, raw_v, wt_v, res_v, prod, okmul, bibstate in arith_rows:
        flag = '' if (okmul and bibstate != 'bib-disagrees') else ' ⇒ FINDING'
        rows.append(f'note-score | @{key} | {res_v} (stated) | recomputed {prod}; bib certainty checked: {bibstate} | '
                    f'verifiable-source=score-arithmetic; the score formula is recomputed here, not trusted{flag}')
    if generic_scores:
        rows.append('note-score | @(cycle) | ' + ', '.join(sorted(generic_scores)) +
                    ' | recorded in bib / Phase 1 score table | '
                    'verifiable-source=cycle-score-vocabulary; the pipeline\'s own scores and skill band '
                    'constants: no PDF prints them, the bib and the score table do, and cert_drift.py gates '
                    'every container against the bib value. Ledger comment by design.')
    for tok, src in sorted(record_rows):
        rows.append(f'note-score | @(cycle) | {tok} | stated by: {src} | verifiable-source=cycle-record; a count of '
                    f'the cycle itself, verified in the named artifact, not in a study. Ledger comment by design.')
    for key in sorted(score_rows):
        vals = sorted(score_rows[key])
        bib = bib_certs.get(key)
        # A pipeline number is admissible when it is the bib certainty, a value in the Phase 1 score
        # table (raw / weight / a superseded discounted value the text names explicitly), or a skill
        # band constant. Requiring equality with the bib certainty alone reports every legitimate
        # raw/weight as a fabrication, which trains the reader to ignore the gate.
        listed = [v for v in vals if v == bib]
        vocab_ok = [v for v in vals if v != bib and (v in vocab or v in scheme)]
        stray = [v for v in vals if v != bib and v not in vocab and v not in scheme]
        if listed:
            rows.append(f'note-score | @{key} | {", ".join(listed)} | bib certainty = {bib} | verifiable-source=bib-certainty; '
                        f'the pipeline score, checked against the bib entry. Ledger comment: the PDF gate checks '
                        f'figures a PDF can confirm; scores are checked here and by cert_drift.py.')
        if vocab_ok:
            rows.append(f'note-score | @{key} | {", ".join(sorted(vocab_ok))} | recorded in the Phase 1 score table / skill bands | '
                        f'verifiable-source=cycle-score-vocabulary; raw, weight, superseded value, or gate threshold '
                        f'named by the text — not the paper\'s number, and not the bib certainty ({bib}). '
                        f'A container may not cite these as the paper\'s effect size.')
        for v in stray:
            pass  # finding only: see the uncovered list (a row would be checked as a claim)
            uncovered.append((key, v, f'score not in the bib (bib certainty = {bib})'))
    for key in sorted(pairs):
        body = lines_of(key, pdf, sidecar, cache)
        if not body:
            for fig in sorted(pairs[key]):
                pass  # finding only: see the uncovered list (a row would be checked as a claim)
                uncovered.append((key, fig, 'no source file'))
            continue
        src = 'pdf-fragment' if key in pdf else 'abstract-sidecar'
        by_line, loose = {}, []
        for fig in sorted(pairs[key]):
            vs = variants(fig)
            hit = first_fig_line(body, fig)
            if hit is None:
                loose.append(fig)
            else:
                # Record the rendering the SOURCE prints, and name the rendering the text uses.
                # "14,914" (source) vs "14914" (text), ".49" (source) vs "0.49" (text): a literal
                # gate needs the row's figure to appear in the fragment, and the reviewer needs to
                # see that the two renderings are the same number.
                shown = next((v for v in sorted(vs, key=len, reverse=True) if contains_fig(body[hit], v)), fig)
                by_line.setdefault(hit, []).append((fig, shown))
        for i in sorted(by_line):
            line = body[i].strip()
            figs = [fig for fig, _ in sorted(by_line[i])]
            frag = pick_fragment(body, i, a.min_frag, a.min_prose)
            # Every figure the row claims must sit inside the quoted fragment. When a long source line puts
            # a claimed numeral past the window, quote the window that contains it.
            if any(not contains_fig(frag, f) for f in figs):
                inside = [line.find(f) for f in figs if f in line]
                if inside:
                    lo = max(0, max(inside) - 150)
                    frag = line[lo:lo + 220].strip()
            # The rendering, and the note about it, are named from the fragment under a total order. Naming
            # them before the fragment exists made both the cell and the note vary between runs.
            cells, notes = [], []
            for f in figs:
                shown = canonical_rendering(f, frag)
                cells.append(shown)
                if shown != f:
                    notes.append(f'text renders {f} as {shown}')
            tail = ('; ' + '; '.join(notes)) if notes else ''
            rows.append(f'@{key} | {", ".join(sorted(cells))} | "{frag}" | verifiable-source={src}; pdf-text-line-{i + 1}{tail}')
        for fig in loose:
            owner, olines, ohit = None, None, None
            for k2 in sorted(pairs):
                if k2 == key:
                    continue
                b2 = lines_of(k2, pdf, sidecar, cache)
                if not b2:
                    continue
                h = first_fig_line(b2, fig)
                if h is not None:
                    owner, olines, ohit = k2, b2, h
                    break
            if (key, fig) in derived:
                expr = derived[(key, fig)]
                if not ALLOWED_EXPR.match(expr):
                    pass  # finding only: see the uncovered list (a row would be checked as a claim)
                    uncovered.append((key, fig, 'derived expression refused'))
                    continue
                value = eval(expr, {'__builtins__': {}}, {})
                comps_raw = sorted(set(re.findall(r'\d[\d,]*', expr)))
                # Selecting the addend's rendering before the line is chosen makes the line choice depend
                # on the rendering, and equal-length renderings then trade places between runs. Match the
                # plain addend, fix the line, then name the rendering from that line.
                hit = next((i for i, l in enumerate(body) if all(contains_fig(l, c) for c in comps_raw)), None)
                if hit is None:  # addends on adjacent lines (PDF line wrapping)
                    for i in range(len(body) - 1):
                        joined = ' '.join(body[i:i + 3])
                        if all(contains_fig(joined, c) for c in comps_raw):
                            hit = i
                            break
                if hit is None:
                    pass  # finding only: see the uncovered list (a row would be checked as a claim)
                    uncovered.append((key, fig, f'derived: addends {", ".join(comps_raw)} not found in the cited source'))
                    continue
                frag = pick_fragment(body, hit, a.min_frag, a.min_prose)
                comps = [canonical_rendering(c, frag) for c in comps_raw]
                ok = abs(value - float(fig.replace(',', ''))) < 1e-9
                # the figures field lists only what the fragment contains (the addends); the computed
                # total is named in the annotation, because no source line prints it
                rows.append(f'@{key} | {", ".join(comps)} (addends in the fragment) | "{frag}" | '
                            f'verifiable-source=derived; the cycle computes {fig} as {expr} = {value:g}; '
                            f'evaluated {"OK" if ok else "MISMATCH"}; the total is not reported by the paper')
                if not ok:
                    uncovered.append((key, fig, f'derived expression {expr} = {value}, states {fig}'))
            elif owner:
                # NOT a pass for the cited key. An unattributed numeral whose only literal support is in
                # a different paper does not verify the cited claim — and the "support" is often a
                # substring artifact ("727" inside a printed "0.727"). So no fragment is quoted as if it
                # verified anything: the row is a sentinel, and the finding goes to the uncovered list.
                pass  # finding only: see the uncovered list (a row would be checked as a claim)
                uncovered.append((key, fig, f'cited under @{key}; the only literal support is in @{owner}'))
            else:
                pass  # finding only: see the uncovered list (a row would be checked as a claim)
                uncovered.append((key, fig, 'no literal support'))

    # Rows and their content hash, computed before the header so the header can print the hash.
    numbered = [r + f'; ledger-row-{i}' for i, r in enumerate(rows, 1) if not r.startswith('#')]
    import hashlib
    body_hash = hashlib.sha256('\n'.join(numbered).encode('utf-8')).hexdigest()[:16]

    # Verification-class populations, printed so a reader can see what the gate does NOT check.
    covered_figs = set()
    for r in rows:
        if r.startswith('@'):
            parts = r.split('|')
            if len(parts) > 1:
                covered_figs.update(re.findall(r'\d[\d,]*', parts[1]))
    pipeline_vals = (set(generic_scores) | {v for vals in score_rows.values() for v in vals}
                     | {res_v for _, _, _, res_v, _, _, _ in arith_rows} | {tok for tok, _ in record_rows})
    uncovered_figs = {f for _, f, _ in uncovered}
    findings = sum(1 for _, _, _, _, _, okmul, bibstate in arith_rows if not okmul or bibstate == 'bib-disagrees')
    hdr = [f'# Fragment ledger — {a.stream}', '',
           'Built by `ops/scripts/fragment_ledger.py`; gated by:', '',
           f'    java ops/scripts/fragment_drift.java --strict {a.out or "<out>"}', '',
           f'- distinct numeric tokens in the scanned scope: **{len(total_tokens)}**',
           f'- numeral sites read: **{sum(num_sites.values())}** = examined '
           f'**{sum(num_sites.values()) - sum(num_dropped.values())}** + dropped by keep_token '
           f'**{sum(num_dropped.values())}** (per-scope counts print with --count-scope; a drop count '
           f'with no examined count is how a gate narrows itself unnoticed)',
           f'- ledger rows (verified claims; one figure may sit in several rows): **{len(rows)}**',
           f'- distinct figures covered by a verified row: **{len(covered_figs)}**',
           f'- distinct figures in pipeline-value classes (bib certainty / score table / band constant / cycle record / derived arithmetic): **{len(pipeline_vals)}**',
           f'- distinct figures with no verification class: **{len(uncovered_figs)}** ({len(uncovered)} findings, one per site)',
           f'- score arithmetic recomputed: **{len(arith_rows)}** statement(s), findings: **{findings}**',
           f'- findings total (uncovered sites + refused arithmetic): **{len(uncovered) + findings}**',
           f'- row content sha256 (first 16 hex): **{body_hash}** — two runs over the same input must print the same hash',
           f'- note: a token can sit in two classes; the ledger prints both counts and does not hide the overlap', '']
    hdr += [f'  - `{k}` {f} — {why}' for k, f, why in uncovered]
    hdr += ['', '## Ledger', '']
    # Every row carries a unique ledger-row id in its page field. fragment_drift.java compares the
    # figure set of rows sharing @key + page field; reusing one label across a paper's rows invents
    # INCONGRUENCE findings that have nothing to do with a claim.
    numbered = [r + f'; ledger-row-{i}' for i, r in enumerate(rows, 1) if not r.startswith('#')]
    text = '\n'.join(hdr) + '\n' + '\n'.join(numbered) + '\n'
    if a.count_scope:
        for path in sorted(num_sites):
            print(f'  SCOPE {path}: numeral sites {num_sites[path]}, examined '
                  f'{num_sites[path] - num_dropped[path]}, dropped by keep_token {num_dropped[path]}')
    if a.check_committed:
        if not os.path.isfile(a.check_committed):
            print(f'ledger_state: [MISSING_FILE] {a.check_committed}', file=sys.stderr)
            return 1
        committed = open(a.check_committed, encoding='utf-8', errors='replace').read()

        def _norm(s):
            # The header line naming --out is the run's output path, not content.
            return '\n'.join(l for l in s.split('\n') if 'fragment_drift.java' not in l)

        c_h = hashlib.sha256(_norm(committed).encode('utf-8')).hexdigest()[:16]
        r_h = hashlib.sha256(_norm(text).encode('utf-8')).hexdigest()[:16]
        print(f'ledger_state: committed {a.check_committed} sha256 {c_h}; rebuilt-from-current-inputs '
              f'sha256 {r_h}')
        if c_h != r_h:
            print('ledger_state: [STALE] the committed ledger is not what these inputs produce. The drift '
                  'gate reads the committed file, so it verified a build of the document as it was '
                  'several commits ago. Regenerate the ledger, then run the drift gate.', file=sys.stderr)
            return 1
        print('ledger_state: committed ledger matches current inputs')
    if a.out:
        open(a.out, 'w', encoding='utf-8').write(text)
    print(text[:1200] if not a.out else f'wrote {a.out}')
    print(f'coverage: {len(covered_figs)} covered, {len(pipeline_vals)} pipeline-value, '
          f'{len(uncovered_figs)} uncovered of {len(total_tokens)} distinct tokens; {len(rows)} rows')
    for k, f, why in uncovered:
        print(f'  UNCOVERED {k} {f} — {why}')
    for key, raw_v, wt_v, res_v, prod, okmul, bibstate in arith_rows:
        if not okmul or bibstate == 'bib-disagrees':
            print(f'  SCORE_FINDING @{key} {raw_v} x {wt_v} = {prod}, states {res_v}, bib check {bibstate}')
    print(f'findings: {len(uncovered) + findings}')
    if a.fail_on_uncovered and (uncovered or findings):
        print('fragment_ledger: FAIL — uncovered figures in a strict scope (--fail-on-uncovered)')
        return 1
    return 0


if __name__ == '__main__':
    sys.exit(main())
