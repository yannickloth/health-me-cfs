#!/usr/bin/env python3
"""cert_drift.py — certainty-consistency gate for the integrate-topic pipeline.

Creation card (ops/AGENTS.md rule 7)
  Replaces: the hand comparison G0 rounds 1–3 did. The round-4 audit measured it: of 13
            certainty-bearing rows in the cycle's three scanned documents, 1 named a bib key, so 12
            rows were unchecked, the gate printed "0 findings", and it read as a pass.
  Verify:   python3 ops/scripts/cert_drift.py --stream adhd-menopause-dopamine-midlife \
              --doc tmp/synthesis-adhd-menopause-dopamine-midlife-2026-12-09.md \
              --doc ops/plans/adhd-menopause-dopamine-midlife-integration-plan.md \
              --doc ops/research/literature-summary-adhd-menopause-dopamine-midlife-2026-12-09.md \
              --plan ops/plans/adhd-menopause-dopamine-midlife-integration-plan.md \
              --require-empty-bump-log --strict
            Expect: a denominator block ("rows with a certainty", "checkable against a bib value",
            "with no key named"), and 0 findings on a clean cycle. "rows with a certainty: 0" means
            the gate checked nothing — treat a vacuous pass as a finding, not as a pass.
  Semantics: warn by default (exit 0, findings printed). --strict exits 1 on any finding.
             --require-empty-bump-log adds the Phase 6 check: the plan's bump log must be empty.

Rules enforced
  1. CONTAINER_OVER_SOURCE  a container/inventory row states a certainty higher than the
      bib certainty of a key it cites. A container may not out-score its source.
  2. MISMATCH              a row cites a key and a certainty the bib does not carry, where
      the row is the cycle's own inventory (the plan and synthesis must agree with the bib).
  3. PROSE_NUMBER          a numeric effect size appears in a row whose container column is
      empty/absent (prose carries evidence, not mechanisms).
  4. BUMP_LOG_NOT_EMPTY    the plan's "Certainty Bump Log" table has rows while the active
      caps say no bumps (checked only when --require-empty-bump-log is passed).

Markdown tables are parsed by header name: a table with a `Cert` (or `cert`) column and a
`Container` column is treated as an environment inventory; a row's keys are the
`AuthorYEAR…` tokens it names.

Usage
  python3 ops/scripts/cert_drift.py --stream <slug> --doc FILE [--doc FILE ...]
      [--plan FILE] [--bib-dir src/main/typst/mecfs/bib] [--require-empty-bump-log] [--strict]
"""
import argparse
import os
import re
import sys

TOKEN = re.compile(r'\b[A-Z][A-Za-z]{1,20}\d{4}[A-Za-z]*\b')
NUM = re.compile(r'(?<![\w.])\d\.\d{2}(?![\w])')


def load_bib(bib_dir):
    out = {}
    for root, _, files in os.walk(bib_dir):
        for f in files:
            if f.endswith('.bib'):
                txt = open(os.path.join(root, f), encoding='utf-8').read()
                for m in re.finditer(r'@article\{(\w+),(.*?)\n\}', txt, re.S):
                    c = re.search(r'certainty\s*=\s*\{([\d.]+|n/a)\}', m.group(2))
                    s = re.search(r'research_stream\s*=\s*\{([^}]*)\}', m.group(2))
                    out[m.group(1)] = (float(c.group(1)) if c and c.group(1) not in (None, 'n/a') else None,
                                       s.group(1) if s else '')
    return out


def tables(text):
    """Every table row, plus every pipe row that belongs to no parsed table.

    Round 12 (2026-12-11, sophist F1): section 8's row 16 sat below a blank line, so the parser stopped
    at the blank and row 16 was never emitted — `rows with a certainty: 13` was the count of rows the
    gate read, presented as the count of rows that carry a certainty. A mutation control (row 16's
    certainty raised above the bib ceiling) produced `0 finding(s)`, because the gate never opened the
    row. The table is joined now, and an orphan pipe row is a finding, so a split table cannot hide a
    row again.
    """
    rows, consumed, i = [], set(), 0
    lines = text.split('\n')
    while i < len(lines) - 1:
        if lines[i].strip().startswith('|') and re.match(r'^\|[\s:|-]+\|$', lines[i + 1].strip()):
            header = [c.strip().lower() for c in lines[i].strip().strip('|').split('|')]
            consumed.update((i, i + 1))
            i += 2
            while i < len(lines) and lines[i].strip().startswith('|'):
                cells = [c.strip() for c in lines[i].strip().strip('|').split('|')]
                rows.append((header, cells, i + 1))
                consumed.add(i)
                i += 1
        else:
            i += 1
    orphans = [(i + 1, lines[i][:80]) for i in range(len(lines))
               if i not in consumed and lines[i].strip().startswith('|')]
    return rows, orphans


def is_finding_container(container):
    """True when the row's assigned container is a finding box.

    A substring test on the whole cell is wrong: a row assigned `#limitation` whose stated reason reads
    "below the `#clinical-finding` floor" mentions the word and was reported as a certainty mismatch on a
    container that is not a finding box. Read the assigned environment token(s), not the prose.
    """
    head = re.split(r'\(|—|-{2}', container, maxsplit=1)[0]
    return bool(re.search(r'#(clinical-)?finding\b', head))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--stream', required=True)
    ap.add_argument('--doc', action='append', default=[])
    ap.add_argument('--plan')
    ap.add_argument('--bib-dir', default='src/main/typst/mecfs/bib')
    ap.add_argument('--require-empty-bump-log', action='store_true')
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

    bib = load_bib(a.bib_dir)
    findings = []
    examined = checkable = no_key = 0

    for p in a.doc:
        if not os.path.isfile(p):
            findings.append(('MISSING_DOC', p))
            continue
        _rows, _orphans = tables(open(p, encoding='utf-8', errors='replace').read())
        for _ln, _txt in _orphans:
            findings.append(('ORPHAN_ROW', f'{p}:{_ln} pipe row in no table — {_txt}'))
        for header, cells, ln in _rows:
            cert_i = next((j for j, h in enumerate(header) if h.startswith('cert')), None)
            cont_i = next((j for j, h in enumerate(header) if 'container' in h), None)
            if cert_i is None or cert_i >= len(cells):
                continue
            raw = cells[cert_i]
            m = re.search(r'(\d\.\d{2})', raw)
            keys = [t for t in TOKEN.findall(' '.join(cells)) if t in bib]
            if not m:
                continue
            stated = float(m.group(1))
            container = cells[cont_i] if cont_i is not None and cont_i < len(cells) else ''
            examined += 1
            if not keys:
                # A certainty row with no key cannot be checked. Counting it as a pass is how the gate
                # reached "0 findings" while checking 1 row in 13.
                no_key += 1
                if container:
                    findings.append(('CONTAINER_NO_KEY',
                                     f'{p}:{ln} row states {stated:.2f} in container "{container[:24]}" '
                                     f'and names no bib key, so no source bounds it'))
                continue
            checkable += 1
            for k in keys:
                bibc = bib[k][0]
                if bibc is None:
                    continue
                if stated > bibc + 1e-9:
                    findings.append(('CONTAINER_OVER_SOURCE',
                                     f'{p}:{ln} row cites {k} at {stated:.2f}; bib carries {bibc:.2f}'))
                elif is_finding_container(container) and abs(stated - bibc) > 1e-9:
                    findings.append(('MISMATCH',
                                     f'{p}:{ln} {container} row states {stated:.2f} for {k}; bib carries {bibc:.2f}'))
            if not container and any(NUM.findall(c) for c in cells):
                findings.append(('PROSE_NUMBER', f'{p}:{ln} effect size in a row with no container column'))

    if a.plan and os.path.isfile(a.plan) and a.require_empty_bump_log:
        t = open(a.plan, encoding='utf-8').read()
        i = t.find('## Certainty Bump Log')
        body = t[i:t.find('\n##', i + 1)] if i >= 0 else ''
        data = [r for r in re.findall(r'^\|(.*)\|$', body, re.M)
                if r.strip() and not set(r.strip()) <= set('-: |') and 'Hypothesis' not in r]
        if data:
            findings.append(('BUMP_LOG_NOT_EMPTY', f'{a.plan}: {len(data)} bump row(s) while the caps say no bumps'))

    for kind, where in sorted(findings):
        print(f'  [{kind}] {where}')
    print(f'cert_drift: rows with a certainty: {examined}; checkable against a bib value: {checkable}; '
          f'with no key named: {no_key}')
    print(f'cert_drift: {len(findings)} finding(s)')
    return 1 if (a.strict and findings) else 0


if __name__ == '__main__':
    sys.exit(main())
