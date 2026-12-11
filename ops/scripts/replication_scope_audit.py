#!/usr/bin/env python3
"""replication_scope_audit.py — coverage universals in a replication claim need a scope marker.

Why this gate exists (G0 round 6, sophist F8): the cycle's appendix and summary state, in the field a
reader skims for "replicated?", claims of the form "Not replicated", "First independent test", "the only
randomized test", "no comparable design found". Each is a universal over the whole literature. The same
section states that replication "was not systematically searched". A bound on a non-systematic search
cannot establish a *first*, an *only*, or an *absence*: it establishes only what was retrieved. Round 5
punished exactly this move for `Only measured` and `the dopaminergic arm is unmeasured`; the replication
cells were the surviving instance, and the literal ban list could not see them.

Rule: a line making a coverage claim about replication must name the bound — the search base, or that
replication was not systematically searched, or that the statement is about the retrieved set.

Usage:
  python3 ops/scripts/replication_scope_audit.py \
      --typ <appendix.typ> --section '<sec:label>' \
      --doc <summary.md> [--doc ...] --base-file <search-log.md> --strict
  --show-keywords prints the keyword/universal/marker lists and exits 0.

Verify: on the adhd-menopause-dopamine-midlife scopes, after the round-7 text fixes,
  ... --typ appendix-h --section '<sec:bib-adhd-menopause-dopamine-midlife>' --doc <synthesis> --doc <summary>
      --doc <guide> --strict
prints `0 finding(s)` with the field + line counts, exit 0. Negative control (same day): the appendix line
46264 with "no second body" restored to its unbounded form → `UNSCOPED_REPLICATION` at appendix-h:46264,
exit 1. No scope at all is `EMPTY_SCAN`, exit 1 — a scan over nothing is not a pass. Negative control, same day:
the same scopes with `--base-file` pointing at a copy of the search log with its "Search base (definition)"
block removed → `UNSCOPED_REPLICATION` on the undefined bound, exit 1.

Exit 0 with no findings, 1 with findings under --strict. Creation card: added 2026-12-10 by the
adhd-menopause-dopamine-midlife G0 round-6 batch; extended the same day at G0 round 7 (F6) from
label-scoped fields to every claim line in scope; registered in that plan's enforcement table.
"""
import argparse
import os
import re
import sys
from pathlib import Path

# Coverage universals: properties of the literature asserted from a property of the search.
UNIVERSAL = [
    (r'\bnot\s+(independently\s+)?replicated\b', 'unbounded "not replicated"'),
    (r'\bunreplicated\b', 'unbounded "unreplicated"'),
    (r'\bfirst\s+independent\s+test\b', 'claims primacy over all literature'),
    (r'\bonly\s+randomi[sz]ed\s+test\b', 'claims exclusivity over all literature'),
    (r'\bno\b[^.;\n]{0,80}\bfound\b', 'claims an absence found by non-systematic search'),
    # Round 7 (F6): the appendix form this gate was built to catch, in the field the gate did not open.
    (r'\bno\s+second\s+body\b', 'claims no second body exists'),
    (r'\bhas\s+no\s+second\b', 'claims no second body exists'),
    (r'\bno\s+independent\s+replication\b', 'claims no independent replication exists'),
    # Round 13 (2026-12-11, scoped sophist HIGH): plan:71 prescribes the bounded form, and the gate
    # passed its unbounded counterpart. 'no replication of X exists' printed 0 findings, and so did
    # 'There is no replication of the stage gradient.' — the pattern list named 'no independent
    # replication' but not 'no replication of', and MARKER accepted a bare 'retrieved' as a bound.
    (r'\bno\s+replication\s+of\b', 'claims no replication exists'),
    # Round 14 (2026-12-11, scoped pass 3 HIGH): the cycle's own summary form — 'no randomised trial of a
    # hormonal intervention for ADHD outcomes' — is an unbounded absence claim, and the list had no RCT form.
    (r'\bno\s+randomi[sz]ed\s+(trial|controlled\s+trial|rct)\b', 'claims no randomised trial exists'),
    (r'\bno\s+rcts?\b', 'claims no RCT exists'),
    (r'\bno\s+(published|peer-reviewed|comparable|adequate)\s+(study|studies|trial|trials|cohort|design|body)\b',
     'claims an absent literature'),
    (r'\bzero\s+(independent\s+)?(replications?|studies|trials|cohorts?|bodies)\b', 'counts the literature as empty'),    # Round 8 (F10, HIGH): the forms this cycle writes that no entry covered. Measured on
    # /tmp/opencode/probe9/probeC.md: "No trial was found ..." fired, "No trials report ..." and
    # "No trial measured ..." did not — an unbounded absence claim in the cycle's own idiom was
    # invisible to the gate built for it. These forms claim an absent literature by their own noun.
    (r'\bno\s+(published\s+|identified\s+|retrieved\s+)?(trial|trials|study|studies|cohort|cohorts|body|bodies)'
     r'\b[^.;\n]{0,60}\b(report|measure|show|exist|include|enrol|recruit|stratif|examin|stud|describ|'
     r'evaluat|compar|find|analys|randomi[sz]|stratif|monitor|assess|document|trial|test)\w*\b',
     'claims an absent literature'),
    (r'\bno\s+(any\s+)?(trials?|studies?|cohorts?)\s+(in|among|for|that)\b', 'claims an empty literature in a named base'),
    (r'\bthere\s+(is|are)\s+no\s+(published\s+)?(trial|trials|study|studies|cohort|cohorts|body|bodies)\b',
     'claims an empty literature'),
]
# Any of these binds the claim to the artifact that produced it.
MARKER = [
    r'this cycle\'s search base',
    r'this cycle\'s search\b',
    r'not systematically searched',
    r'search base',
    # Round 13: a bare 'retrieved' ('no replication was retrieved') is a verb, not a bound — the bound is
    # the named base. Keeping it excused every sentence that said 'retrieved' anywhere near the claim.
]

QUOTED = re.compile(r'`[^`]*`|"[^"]*"|\u201c[^\u201d]*\u201d')


def unquoted(s):
    """The line with quoted and backticked spans blanked.

    Round 14 (2026-12-11, scoped pass 3): the new RCT-absence patterns fired inside spans the cycle
    uses to *name a source's phrase* ('no RCTs' in backticks, "no randomised controlled trials specific to
    (peri)menopausal women"). Those are named strings, not the cycle's own coverage claims — the same
    rule the quotation gate applies. A claim outside a span still fires.
    """
    return QUOTED.sub(lambda m: ' ' * len(m.group(0)), s)


REPLICATION_FIELD = re.compile(r'\*Replication:\*\*?|\*\*Replication:\*\*|Replication:', re.I)

# Round 7 (sophist F6): the gate opened only the field labelled `Replication:`, and the cycle's replication
# claims do not all live there. appendix-h:46264 asserts "the perimenopausal stage gradient has no second
# body" inside a `*Concordance:*` field; :46365 asserts independence inside `*ME/CFS Relevance:*`. The gate
# printed "0 finding(s); 37 replication field(s) examined" while never opening the line that carries the
# claim. A gate whose input is a field *label* is a gate over labels, not over claims.
#
# Pass 2 therefore reads every line in scope. It fires on a coverage universal that sits next to a
# replication-family keyword, so it does not police ordinary prose containing "no … found"; the keyword list
# is printed by --show-keywords so a reviewer can see exactly what the gate considers a replication claim.
KEYWORD = re.compile(
    r'replicat|second body|independent|corroborat|converge|consisten|confirm|corroborat|'
    r'cohort|stud(?:y|ies)|design|body|literature|trial', re.I)
# STRONG: a universal that makes its coverage claim **by its own noun** needs no neighbouring keyword.
# Round 8 (F10, HIGH): pass 2 required KEYWORD **and** a universal. A sentence whose only noun is
# "trial" ("No trial was found that stratifies the outcome by ME/CFS severity") matched no keyword,
# so the line was never examined — measured on /tmp/opencode/probe9/probeC.md: 4 unbounded absence
# sentences, 1 line examined. The gate's own UNIVERSAL list names "no … trial" and "zero trials" as
# claims that count the literature as empty; requiring a second word to look at them made the list
# decorative. A STRONG universal fires on its own.
# Every entry in UNIVERSAL is a coverage claim by its own noun, so every one is STRONG: the lists
# cannot drift, and no claim on the list is demoted to keyword-dependent by an edit to the other list.
STRONG = tuple(pat for pat, _why in UNIVERSAL)


TEX_CMD = re.compile(r"\\[a-zA-Z]+|\\[^a-zA-Z]")


def _author_field(text, start):
    """The `author = { ... }` value at `start`, braces balanced; None when absent.

    Round 12 (2026-12-11): the previous regex `[{\"](.+?)[}\"]` stopped at the first `}`, so a
    brace-accented surname truncated the whole list (JakobsdottirSmari2025PerimenopADHD read as 1
    author instead of 14; Farhat2025CVsafety as 11 instead of 14). Verified after the fix against the
    author-overlap inventory, which parsed with balanced braces independently.
    """
    m = re.search(r"author\s*=\s*", text[start:start + 3000])
    if not m:
        return None
    i = start + m.end()
    while i < len(text) and text[i] in " \t\r\n":
        i += 1
    if i >= len(text):
        return None
    if text[i] == '"':
        j = text.find('"', i + 1)
        return text[i + 1:j] if j > 0 else None
    if text[i] != "{":
        return None
    depth = 0
    j = i
    while j < len(text):
        if text[j] == "{":
            depth += 1
        elif text[j] == "}":
            depth -= 1
            if depth == 0:
                return text[i + 1:j]
        j += 1
    return None


def _one_name(part):
    import unicodedata
    part = TEX_CMD.sub("", part).replace("{", "").replace("}", "").strip()
    if not part:
        return None
    sur, given = (part.split(",", 1) + [""])[:2] if "," in part else (part, "")
    sur = unicodedata.normalize("NFKD", sur.strip()).encode("ascii", "ignore").decode()
    sur = re.sub(r"[^A-Za-z]", "", sur).lower()
    init = "".join(re.findall(r"\b([A-Z])", given.strip()))
    return (sur, init) if len(sur) >= 2 else None


def load_authors(bib_dir):
    """key -> [(surname_lower, initials)] from every `author = {...}` field under bib_dir."""
    out = {}
    for bib in sorted(Path(bib_dir).glob('*.bib')):
        t = bib.read_text(encoding='utf-8', errors='replace')
        for m in re.finditer(r'@\w+\{([^,]+),', t):
            key = m.group(1).strip()
            raw = _author_field(t, m.end())
            if raw is None:
                continue
            names = [n for n in (_one_name(p) for p in re.split(r"\s+and\s+", raw)) if n]
            out.setdefault(key, names)
    return out


def overlap_surnames(na, nb):
    """Shared surnames, with the initial test relaxed when one list carries no initials."""
    shared = set()
    for x in na:
        for y in nb:
            if x[0] == y[0] and (not x[1] or not y[1] or x[1][0] == y[1][0]):
                shared.add(x[0])
    return sorted(shared)


def section_slice(lines, label):
    """Lines of the appendix section whose Typst label is `label`.

    Mirrors `fragment_ledger.py`, which slices from the label to end of file. That is exact for a shared
    appendix whose cycle section is the last one (appendix-h is 46541 lines; the cycle section starts at
    46109 and runs to EOF). A level-2 `== ` heading *after* the label means the slice covers a later
    section too — printed as a scope note, because a gate that quietly scans more than it names is the
    vacuous-scan class in reverse.
    """
    start = None
    for i, l in enumerate(lines):
        if label in l:
            start = i
            break
    if start is None:
        return None, 0
    out = lines[start + 1:]
    extra = sum(1 for l in out[1:] if l.startswith('== '))
    return out, extra


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--typ', action='append', default=[], help='Typst appendix file')
    ap.add_argument('--section', help='appendix section label, used with --typ')
    ap.add_argument('--doc', action='append', default=[], help='Markdown record to scan')
    ap.add_argument('--show-keywords', action='store_true',
                    help='print the replication keyword list and the universal patterns, then exit')
    ap.add_argument('--bib-dir', default=None,
                    help='directory of .bib files; enables the author-overlap pass (added '
                         '"2026-12-11, G0 round 11: no gate read author lists, so the class '
                         '"Wynchank/Kooij co-author the cohort they advocate for) was invisible '
                         '"to every gate. Run it: --bib-dir src/main/typst/mecfs/bib')
    ap.add_argument('--base-file', default=None,
                    help='the record that DEFINES the bound "this cycle\'s search base". Round 7 (cynic F3): '
                         'the phrase is named as a bound 50 times across the cycle (12 times inside published '
                         'appendix replication fields) and was defined nowhere, so a claim bounded by it is '
                         'bounded by a phrase with no content. When the phrase appears in scope, this gate '
                         'requires the base file to contain a line headed "Search base (definition". Without '
                         '--base-file the phrase is an undefined bound, which is a finding, not a pass.')
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

    if a.show_keywords:
        print('KEYWORD:', KEYWORD.pattern)
        print('MARKER:', ' | '.join(MARKER))
        for pat, why in UNIVERSAL:
            strong = ' [STRONG: fires without a keyword]' if pat in STRONG else ''
            print(f'UNIVERSAL: {pat}  ({why}){strong}')
        return 0

    targets = []
    if a.typ:
        if not a.section:
            print('replication_scope_audit: --typ requires --section (the cycle section) — refusing',
                  file=sys.stderr)
            return 1
        for p in a.typ:
            try:
                lines = open(p, encoding='utf-8', errors='replace').read().split('\n')
            except OSError:
                print(f'replication_scope_audit: [MISSING_FILE] {p}', file=sys.stderr)
                return 1
            sl, extra = section_slice(lines, a.section)
            if sl is None:
                print(f'replication_scope_audit: [LABEL_NOT_FOUND] {a.section} in {p}', file=sys.stderr)
                return 1
            off = lines.index(next(l for l in lines if a.section in l))
            if extra:
                print(f'replication_scope_audit: scope note — {extra} level-2 heading(s) after '
                      f'{a.section}: the slice covers later sections too (mirrors fragment_ledger)')
            targets.append((p, off + 2, sl))
    for p in a.doc:
        try:
            lines = open(p, encoding='utf-8', errors='replace').read().split('\n')
        except OSError:
            print(f'replication_scope_audit: [MISSING_FILE] {p}', file=sys.stderr)
            return 1
        targets.append((p, 1, lines))

    findings = []
    scanned_fields = 0
    scanned_lines = 0
    scanned_selfref = 0
    scoped_selfref = 0
    total_pairs = [0]
    disclosed = [0]
    DISCLOSURE = re.compile(r'co-auth|coauthor|co-author|not independent|not independently|'
                            r'share[sd]? authorship|shared authorship|same presenter|one body of work|'
                            r'non-independence', re.I)
    if not targets:
        print('replication_scope_audit: [EMPTY_SCAN] no scope (--typ requires --section; --doc names records)',
              file=sys.stderr)
        return 1

    FIELD_HEAD = re.compile(r'^\s*[-*]?\s*\*(?:[A-Za-z][^*]{0,40}):\*|^\s*[-\d]{2,4}\s', re.I)

    def body_with_continuation(lines, i):
        """A labeled field plus its indented wrapped continuation, so a marker on the next line counts.

        Round 8 (F12, MEDIUM): the continuation rule stopped only on indentation, so a field absorbed
        the **next labelled field's** text. Probe (/tmp/opencode/probe9/probeD.md): a `*Replication:*`
        field carrying "No second body was retrieved", followed by a `*Concordance:*` field carrying
        "bounded by this cycle's search base", printed **0 findings** — the bound belonging to the
        second field excused the first field's unbounded claim. A bound binds the claim it sits with.
        The body therefore stops at the next labelled field.
        """
        body = lines[i]
        j = i + 1
        while j < len(lines) and lines[j].startswith('  ') and len(body) < 600:
            # Stop at a labelled field, **including the line immediately after**: sibling fields in
            # the appendix sit at the same indent, so the next field is the common case (F12).
            if FIELD_HEAD.match(lines[j]):
                break
            body += ' ' + lines[j].strip()
            j += 1
        return body, j

    covered = {}
    # Pass 1 — the labelled replication fields (the round-6 behaviour, kept so its count stays checkable).
    for path, base, lines in targets:
        cov = covered.setdefault(path, set())
        for i, line in enumerate(lines):
            if not REPLICATION_FIELD.search(line):
                continue
            body, j = body_with_continuation(lines, i)
            scanned_fields += 1
            cov.update(range(i, j))
            if not any(re.search(m, body, re.I) for m in MARKER):
                for pat, why in UNIVERSAL:
                    m = re.search(pat, unquoted(body), re.I)
                    if m:
                        findings.append((path, base + i, m.group(0)[:48], why, body[:220]))
                        break

    # Pass 2 — every other line in scope: a coverage universal next to a replication keyword needs the bound.
    # The universal must occur **in the line**; only the marker may arrive on a wrapped continuation. Without
    # that rule a paragraph reporting one unbounded claim is reported once per line of its wrapping
    # (measured: appendix 46259–46264 for the single clause at 46264), which burrows the finding.
    for path, base, lines in targets:
        cov = covered.get(path, set())
        for i, line in enumerate(lines):
            # The search log is the base definition: a bare absence claim inside it is a statement about
            # its own queries, and the file is the bound. Round 14 measured the alternative: opening the
            # log as a scope produced ten findings on its own net-result table cells ('No RCT', 'NO
            # RCTs'), every one of which the log's own base paragraph already bounds.
            if a.base_file and path == a.base_file:
                continue
            if i in cov or not line.strip():
                continue
            strong = any(re.search(pat, unquoted(line), re.I) for pat in STRONG)
            if not (strong or KEYWORD.search(line)):
                continue
            scanned_lines += 1
            hit = None
            for pat, why in UNIVERSAL:
                m = re.search(pat, unquoted(line), re.I)
                if m:
                    hit, why_hit = m.group(0)[:48], f'{why} (outside a Replication field)'
                    break
            if not hit:
                continue
            body, _ = body_with_continuation(lines, i)
            if any(re.search(m, body, re.I) for m in MARKER):
                continue
            findings.append((path, base + i, hit, why_hit, body[:220]))

    # The bound itself must be defined somewhere the reader can reach.
    base_phrase = re.compile(r"this cycle's search base", re.I)
    used_bound = any(base_phrase.search(l) for _, _, lines in targets for l in lines)
    if used_bound:
        if not a.base_file:
            findings.append(('<none>', 0, "this cycle's search base",
                             'the bound is used in scope and no --base-file was given (undefined bound)', ''))
        elif not os.path.isfile(a.base_file):
            findings.append((a.base_file, 0, a.base_file, 'the --base-file named is not a file', ''))
        else:
            bt = open(a.base_file, encoding='utf-8', errors='replace').read()
            # Anchored at line start, not a substring search: a cross-reference ("See `Search base
            # (definition)` above") is not a definition. A control run showed the substring test passed a
            # file whose definition heading had been deleted, because the cross-reference to it survived.
            if not re.search(r'^[ \t>*#-]*Search base \(definition', bt, re.I | re.M):
                findings.append((a.base_file, 0, 'Search base (definition',
                                 'the bound "this cycle\'s search base" is used in scope and the base file '
                                 'carries no definition heading at the start of a line', ''))

    # ---- Pass 3 (added 2026-12-11, G0 round 11): a body-level absence claim refuted by the
    # body it names in the same field. The round-11 finding was appendix 46137: the field asserted
    # `No second body retrieved in this cycle's search base` and, in the same field, cited
    # @Chapman2025ADHDMenopauseNull as the direct test of that very claim. Pass 1 does not see it:
    # it checks that a coverage universal **names a bound**, and the bound was named. Deterministic
    # shape: an unscoped body-absence phrase + a citation key in the same field. Scoping words
    # (`positive`, `same direction`, `same measure`, `direction consistent with`, …) discharge it.
    ABSENT = re.compile(r'\bno\s+second\s+body\b|\bno\s+other\b[^.;]{0,90}?\bretrieved\b', re.I)
    SCOPE3 = re.compile(r'positive|same\s+direction|same\s+measure|measure\s+the\s+same|'
                        r'in\s+the\s+same\s+population|direction\s+consist|consistent\s+with|'
                        r'direction-only|not\s+an\s+independent', re.I)
    self_refute = []
    for path, base, lines in targets:
        for i, line in enumerate(lines):
            m = ABSENT.search(line)
            if not m:
                continue
            body, _ = body_with_continuation(lines, i)
            # Only a key that appears **after** the absence phrase can refute it. When the key
            # precedes the phrase, the field is talking about that key's own finding ("the only
            # test of X is normal; no second body retrieved") — the cycle's normal shape for an
            # ascertainment constraint. Measured 2026-12-11: synthesis:201 (§8 row 16) is that
            # shape; appendix 46137 (the round-11 CRITICAL-class site) is the after-position shape.
            tail = body[m.end():]
            cited = re.findall(r'@([A-Za-z][A-Za-z0-9]+)', tail)
            if cited and SCOPE3.search(body):
                scoped_selfref += 1
            if cited and not SCOPE3.search(body):
                self_refute.append((path, base + i, m.group(0)[:40], sorted(set(cited)), body[:200]))
                scanned_selfref += 1

    # ---- Pass 4 (added 2026-12-11, G0 round 11): author overlap between cited keys must be
    # disclosed where the keys sit together. The round-11 finding: Wynchank D and Kooij S are
    # co-authors of @JakobsdottirSmari2025PerimenopADHD (filed PDF author list :11, :13) and are
    # the two authors of @Wynchank2026ADHDPerimenopauseMx — the review with the commercial-platform
    # COI. The cycle disclosed that overlap only through the Booth grey item. No gate read author
    # lists, so the class was invisible to every gate in the battery.
    overlaps = []
    if a.bib_dir:
        key_authors = load_authors(a.bib_dir)
        blocks = []
        for path, base, lines in targets:
            cur = None
            for n, l in enumerate(lines):
                if re.match(r'^\s*(===|#{2,4}\s)', l):
                    cur = {'path': path, 'start': base + n, 'text': []}
                    blocks.append(cur)
                elif cur is not None:
                    cur['text'].append(l)
        cited_all = set()
        for path, base, lines in targets:
            cited_all.update(re.findall(r'@?([A-Z][A-Za-z0-9]{5,})', '\n'.join(lines)))
        present = [k for k in sorted(cited_all) if k in key_authors]
        for i, ka in enumerate(present):
            for kb in present[i + 1:]:
                shared = overlap_surnames(key_authors[ka], key_authors[kb])
                if not shared:
                    continue
                total_pairs[0] += 1
                hit_blk = None
                for blk in blocks:
                    txt = '\n'.join(blk['text'])
                    if ka in txt and kb in txt:
                        hit_blk = blk
                        # A disclosure line sits in the block that contains both keys and names the
                        # other key in citation form next to the overlap words (measured: the Andy
                        # entry's `Mosconi is a co-author, so this review is not independent of
                        # @Mosconi2017PerimenopauseBioenergetic` names one key in prose and the other
                        # as @Key — requiring BOTH key strings on one line rejected a true disclosure).
                        if any(DISCLOSURE.search(l) and re.search(r'@' + kb, l) for l in blk['text']):
                            disclosed[0] += 1
                        elif any(DISCLOSURE.search(l) and re.search(r'@' + ka, l) for l in blk['text']):
                            disclosed[0] += 1
                        else:
                            overlaps.append((blk['path'], blk['start'], ka, kb, shared,
                                             blk['path'].endswith('.typ')))
                        break

    unscoped_selfref = len(self_refute)
    for path, ln, hit, why, ctx in findings:
        print(f'  [UNSCOPED_REPLICATION] {path}:{ln} — {why}: "{hit}"')
        print(f'      {ctx}')
    for path, ln, hit, cited, ctx in self_refute:
        print(f'  [SELF_REFUTING_ABSENCE] {path}:{ln} — the field asserts "{hit}" and cites, in the '
              f'same field, {", ".join("@" + k for k in cited)}: the cited body is a retrieved body, '
              f'so the field refutes its own absence claim. Scope the claim (name what kind of body '
              f'is absent — e.g. "no second body testing the same measure in the same direction") '
              f'and keep the bound.')
        print(f'      {ctx}')
    doc_pairs = [o for o in overlaps if not o[5]]
    typst_pairs = [o for o in overlaps if o[5]]
    for path, ln, ka, kb, shared, _ in doc_pairs:
        print(f'  [AUTHOR_OVERLAP_REVIEW] {path}:{ln} — {ka} and {kb} share authorship '
              f'({", ".join(shared)}) in a Markdown record block. Signal, not a finding: guides and '
              f'records cite prior literature lists, and a disclosure duty there is not a claim the '
              f'published document makes. It becomes a finding when the same pair sits in a '
              f'published appendix entry.')
    for path, ln, ka, kb, shared, _ in typst_pairs:
        print(f'  [AUTHOR_OVERLAP_UNDISCLOSED] {path}:{ln} — {ka} and {kb} share authorship '
              f'({", ".join(shared)}) and sit in the same entry block with no disclosure line '
              f'naming both keys. Disclose it: name the overlap and say what it does to the '
              f'independence of the two bodies (measured 2026-12-11: Wynchank/Kooij co-author the '
              f'Jakobsdóttir cohort; Mosconi co-authors the Andy meta-analysis; Chang/Larsson/'
              f'Garcia-Argibay co-author Zhang and Farhat).')
    print(f'replication_scope_audit: {len(findings) + len(self_refute) + len(typst_pairs)} '
          f'finding(s); '
          f'{scanned_fields} replication field(s) (label-scoped) + {scanned_lines} claim line(s) '
          f'(line-scoped) examined in {len(targets)} scope(s); {unscoped_selfref} unscoped '
          f'self-refuting absence field(s) reported and {scoped_selfref} scoped; '
          f'{disclosed[0]}/{total_pairs[0]} author-overlap pair(s) disclosed '
          f'({len(typst_pairs)} undisclosed in published scopes, {len(doc_pairs)} in records)')
    return 1 if (a.strict and (findings or self_refute or typst_pairs)) else 0


if __name__ == '__main__':
    sys.exit(main())
