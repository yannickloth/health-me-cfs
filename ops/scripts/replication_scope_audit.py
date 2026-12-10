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
      --doc <summary.md> [--doc ...] --strict

Exit 0 with no findings, 1 with findings under --strict. Creation card: added 2026-12-10 by the
adhd-menopause-dopamine-midlife G0 round-6 batch; registered in that plan's enforcement table.
"""
import argparse
import re
import sys

# Coverage universals: properties of the literature asserted from a property of the search.
UNIVERSAL = [
    (r'\bnot\s+(independently\s+)?replicated\b', 'unbounded "not replicated"'),
    (r'\bunreplicated\b', 'unbounded "unreplicated"'),
    (r'\bfirst\s+independent\s+test\b', 'claims primacy over all literature'),
    (r'\bonly\s+randomi[sz]ed\s+test\b', 'claims exclusivity over all literature'),
    (r'\bno\b[^.;\n]{0,80}\bfound\b', 'claims an absence found by non-systematic search'),
]
# Any of these binds the claim to the artifact that produced it.
MARKER = [
    r'this cycle\'s search base',
    r'not systematically searched',
    r'search base',
    r'in the retrieved set',
    r'retrieved',
]

REPLICATION_FIELD = re.compile(r'\*Replication:\*\*?|\*\*Replication:\*\*|Replication:', re.I)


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
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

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
    scanned_lines = 0
    for path, base, lines in targets:
        for i, line in enumerate(lines):
            if not REPLICATION_FIELD.search(line):
                continue
            # Join the field with its wrapped continuation so a marker on the next line counts.
            body = line
            j = i + 1
            while j < len(lines) and lines[j].startswith('  ') and len(body) < 600:
                body += ' ' + lines[j].strip()
                j += 1
            scanned_lines += 1
            if not any(re.search(m, body, re.I) for m in MARKER):
                for pat, why in UNIVERSAL:
                    m = re.search(pat, body, re.I)
                    if m:
                        findings.append((path, base + i, m.group(0)[:48], why, body[:220]))
                        break

    for path, ln, hit, why, ctx in findings:
        print(f'  [UNSCOPED_REPLICATION] {path}:{ln} — {why}: "{hit}"')
        print(f'      {ctx}')
    print(f'replication_scope_audit: {len(findings)} finding(s); '
          f'{scanned_lines} replication field(s) examined in {len(targets)} scope(s)')
    return 1 if (a.strict and findings) else 0


if __name__ == '__main__':
    sys.exit(main())
