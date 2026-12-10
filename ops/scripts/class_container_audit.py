#!/usr/bin/env python3
"""class_container_audit.py — check every §8 row's container against the plan's class->container mapping.

Why (G0 round 6, sophist F9 + F10): the plan says G1 "checks class against container **mechanically**
(plan:120)", and the mapping G1 needs was written into the plan only at round 6 — round 5 recorded its
mapping in a review report, where the next session cannot execute it, and that recorded mapping
(`clinical consensus -> #open-question`) contradicted §8 row 15, which is `#limitation`. Rows 5 and 9 used
`#open-question`, which the cap table's Observation row did not license. A promise of a mechanical check
with no mapping and no script is a claim about a gate that does not exist.

Mapping source: the fenced block in the plan that begins after the line containing
"Class -> container mapping fence (machine-consumed)". One mapping per line:

    <class label> | #containerA, #containerB

Class labels are matched to §8 rows by the label before any `(`: `[class: observation (contested
association + direct null)]` is class `observation`. The container cell of a row is the text between the
row's class cell and its Cert cell.

Checks:
  CONTAINER_NOT_LICENSED  a `#name` in the row's container cell that the mapping does not allow for that class
  CLASS_NOT_MAPPED        the row's class has no mapping line
  CLINICAL_FLOOR          `#clinical-finding` used with a certainty below 0.60 (plan:51, absolute floor)
  FORBIDDEN_CONTAINER     a container the cap forbids for the contested mechanism

Usage:
  python3 ops/scripts/class_container_audit.py --plan ops/plans/<plan>.md \
      --doc tmp/synthesis-<slug>-<date>.md --strict

Creation card: added 2026-12-10 by the adhd-menopause-dopamine-midlife G0 round-6 batch; registered in
that plan's enforcement table. Exit 1 under --strict with any finding.
"""
import argparse
import re
import sys

FORBIDDEN = ('#hypothesis', '#fhypothesis', '#achievement', '#prediction')


def mapping_from_plan(text):
    """The fenced class->container block. A fence is consumed verbatim, like the ban fence."""
    m = re.search(r'Class -> container mapping fence', text)
    if not m:
        return None, 'no fence marker'
    tail = text[m.end():]
    fence = re.search(r'```(.*?)```', tail, re.S)
    if not fence:
        return None, 'no fenced block after the marker'
    rows = {}
    for line in fence.group(1).split('\n'):
        line = line.strip()
        if not line or line.startswith('#'):
            continue
        if '|' not in line:
            return None, f'mapping line without "|": {line!r}'
        cls, conts = [x.strip() for x in line.split('|', 1)]
        rows[cls.lower()] = [c.strip() for c in re.split(r'[,\s]+', conts) if c.startswith('#')]
    if not rows:
        return None, 'fence is empty'
    return rows, None


def used_containers(cell):
    """The containers a row *uses*.

    The container column writes the container(s) it uses, then a parenthetical justification. A token inside
    that justification is a mention, not a use: §8 rows 1, 8 and 9 write "so not `#clinical-finding`" /
    "**not** `#clinical-finding`: 0.53 < 0.60", and row 11 writes "`#speculation` … equally admissible"
    inside its parentheses. Counting a mention as a use makes the gate report the plan's own prohibition as a
    violation of it (6 of the 7 findings on this gate's first run were that).

    Round 7 (sophist F2) found the opposite failure: the cell was **truncated** at the first `(`, so a
    container written *after* the parenthetical — §8 row 11's `#limitation` — was never read, and identical
    content passed or failed purely by token order. The rule is now the one the fence states: delete every
    parenthetical span (nested included) and read what remains. A container that needs a parenthetical to be
    legitimate is a row that has not stated it uses one.
    """
    depth, out = 0, []
    for ch in cell:
        if ch == '(':
            depth += 1
            continue
        if ch == ')':
            depth = max(0, depth - 1)
            continue
        if depth == 0:
            out.append(ch)
    return re.findall(r'#\w[\w-]*', ''.join(out))


def class_key(label):
    """The fence line a row's class matches: the full label first (so `mechanism (capped)` can be licensed
    separately), then the label before any `(` (`mechanism`). Round 7, sophist F2/F3: a mapping keyed only on
    the prefix cannot express a per-label rule, and the cap table speaks of `mechanism (capped)` specifically."""
    return [label.strip().lower(), label.split('(')[0].strip().lower()]


def rows_from_synthesis(text):
    """The §8 table rows: (row number, class label, container cell, cert cell)."""
    out = []
    for line in text.split('\n'):
        m = re.match(r'\|\s*(\d+)\s*\|\s*\[class:\s*([^\]]+)\]', line)
        if not m:
            continue
        num, cls = m.group(1), m.group(2).strip()
        cells = [c.strip() for c in line.strip().strip('|').split('|')]
        container = cells[2] if len(cells) > 2 else ''
        cert = cells[3] if len(cells) > 3 else ''
        out.append((num, cls, container, cert))
    return out


def cert_value(cell):
    m = re.search(r'(\d\.\d{2,4})', cell)
    return float(m.group(1)) if m else None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--plan', required=True)
    ap.add_argument('--doc', action='append', required=True, help='synthesis file carrying the §8 table')
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

    plan = open(a.plan, encoding='utf-8', errors='replace').read()
    mapping, err = mapping_from_plan(plan)
    if mapping is None:
        print(f'class_container_audit: mapping unusable — {err}', file=sys.stderr)
        return 1

    findings = []
    checked = 0
    for path in a.doc:
        text = open(path, encoding='utf-8', errors='replace').read()
        rows = rows_from_synthesis(text)
        if not rows:
            # A --doc that carries no §8 table is not a pass: it is a scan that read nothing.
            findings.append(('NO_ROWS', f'{path}: no §8 row parsed (the gate read no container in this file)'))
            continue
        for num, cls, container, cert in rows:
            checked += 1
            allowed = None
            for key in class_key(cls):
                if key in mapping:
                    allowed = mapping[key]
                    break
            if allowed is None:
                findings.append(('CLASS_NOT_MAPPED', f'{path} §8 row {num}: class "{cls}" has no mapping line'))
                continue
            used = used_containers(container)
            for name in used:
                if name in FORBIDDEN:
                    findings.append(('FORBIDDEN_CONTAINER',
                                     f'{path} §8 row {num}: {name} is forbidden for the contested mechanism'))
                elif name not in allowed:
                    findings.append(('CONTAINER_NOT_LICENSED',
                                     f'{path} §8 row {num}: {name} not allowed for class "{cls}" '
                                     f'(mapping: {", ".join(allowed)})'))
            if '#clinical-finding' in used:
                cval = cert_value(cert)
                if cval is None:
                    findings.append(('CLINICAL_FLOOR',
                                     f'{path} §8 row {num}: #clinical-finding with no certainty in the Cert cell'))
                elif cval < 0.60:
                    findings.append(('CLINICAL_FLOOR',
                                     f'{path} §8 row {num}: #clinical-finding at {cval} < 0.60 (plan:51, absolute)'))

    for kind, msg in findings:
        print(f'  [{kind}] {msg}')
    print(f'class_container_audit: {len(findings)} finding(s); {checked} §8 row(s) checked against '
          f'{len(mapping)} mapping line(s)')
    return 1 if (a.strict and findings) else 0


if __name__ == '__main__':
    sys.exit(main())
