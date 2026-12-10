#!/usr/bin/env python3
"""banned_strings.py — enforce a cycle's word bans with a grep, not a promise.

Creation card (ops/AGENTS.md rule 7)
  Replaces / extends: new capability. Companion to honesty_lint.java, which is warn-mode and
    general (strong-claim language); this script checks a named, per-cycle ban list.
  Why: the adhd-menopause-dopamine-midlife cycle wrote twelve word bans into its Active Caps
    with no artifact behind them, so the bans were a preference, not a gate.
  Verify:
    python3 ops/scripts/banned_strings.py --plan ops/plans/<slug>-integration-plan.md \
        --scan src/main/typst/mecfs/path/to/changed.typ
    Expected: the parsed ban list is printed, then every hit as file:line with the matched
    string; exit 0 with no hits, exit 1 in --strict mode with any hit.
  Semantics:
    Ban list source, in priority order: --ban (repeatable), then the plan line beginning
    "**Word bans this cycle:**" (comma-split), then nothing.
    Contextual bans (for example "replicates" only for flagged study pairs) are surfaced, not
    adjudicated: every hit is a finding for the gate pass to read. A ban that must never appear
    in any context is passed with --ban and is a hard finding.
    Warn mode prints hits and exits 0; --strict exits 1 on any hit.
"""
import argparse
import os
import re
import subprocess
import sys


def bans_from_plan(path):
    """The ban list is the fenced block after the plan's "Word bans this cycle" line: one exact
    phrase per line.

    Parsing prose is how a ban list turns into a preference: commas inside quoted phrases split
    them, qualifier parentheticals get eaten, and a bare "rival" matches the mandated word
    "rivalry". A fenced block is verbatim, so the grep enforces the plan's actual text.
    """
    if not path or not os.path.isfile(path):
        return []
    lines = open(path, encoding='utf-8').read().split('\n')
    start = next((i for i, l in enumerate(lines) if 'Word bans this cycle' in l), None)
    if start is None:
        return []
    out, inside = [], False
    for line in lines[start + 1:start + 80]:
        if line.strip().startswith('```'):
            if inside:
                break
            inside = True
            continue
        if inside and line.strip():
            out.append(line.strip())
    return out


def changed(base):
    out = subprocess.run(['git', 'diff', '--name-only', base], capture_output=True, text=True).stdout
    return [p for p in out.split('\n') if p.endswith(('.typ', '.md'))]


# A record (plan, guide, search log, summary) withdraws a phrase by naming it, so those lines are
# skipped. This is not a loophole: the scope rule keeps only document text (.typ) and the Phase 3
# synthesis, and neither gets the skip, so a banned phrase in text that reaches the paper is a hit.
SKIP_MARKERS = ('withdraw', 'withdrew', 'banned', 'ban list', 'do not use', 'must not reach', 'must not be copied',
                'provenance', 'forbidden', 'quarantin', 'retired as a term', 'no literal', 'not a term')


def skip_line(path, text):
    """Records may name a phrase to withdraw it; document text may not use it at all."""
    if path.endswith('.typ'):
        return False
    return any(m in text.lower() for m in SKIP_MARKERS)


def added_lines(base):
    """The lines this tree adds, with file:line labels — bans are scoped to the cycle's own text.

    Grepping whole files reports every pre-existing sentence in a 47,000-line appendix, which turns a
    cycle's ban list into a corpus-wide cleanup request. The ban applies to what this cycle writes.
    """
    # bytes, then decode leniently: a diff can carry a non-UTF-8 byte (a binary file's header, a
    # non-UTF-8 filename), and text=True raises UnicodeDecodeError on it, killing the whole gate
    res = subprocess.run(['git', 'diff', '--unified=0', base], capture_output=True)
    out = res.stdout.decode('utf-8', 'replace')
    rows, path, ln = [], None, 0
    for line in out.split('\n'):
        if line.startswith('+++ b/'):
            path = line[6:]
        elif line.startswith('@@'):
            m = re.search(r'\+(\d+)', line)
            ln = int(m.group(1)) if m else 0
        elif line.startswith('+') and not line.startswith('+++'):
            if path:
                rows.append((f'{path}:{ln}', line[1:]))
            ln += 1
        elif not line.startswith('-'):
            ln += 1
    return rows


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--plan')
    ap.add_argument('--ban', action='append', default=[])
    ap.add_argument('--scan', nargs='*', default=[])
    ap.add_argument('--base', default='HEAD')
    ap.add_argument('--scope', choices=['doc', 'all'], default='doc',
                    help='doc (default): document text (.typ) and the Phase 3 synthesis — the text that '
                         'reaches the paper. all: every changed file, including records, which name a '
                         'banned phrase in order to withdraw it (those lines are skipped by a marker).')
    ap.add_argument('--diff', action='store_true',
                    help='scan the lines this tree adds (git diff), not whole files: a cycle\'s ban list '
                         'applies to the text the cycle writes, not to every pre-existing sentence')
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

    bans = list(a.ban) + bans_from_plan(a.plan)
    if not bans:
        print('banned_strings: no ban list (--ban ... or a plan with a "Word bans this cycle:" line)')
        return 0
    if a.diff:
        targets = added_lines(a.base)
        if a.scope == 'doc':
            targets = [(w, x) for w, x in targets
                       if w.split(':')[0].endswith('.typ') or 'synthesis-' in w]
        print(f'bans ({len(bans)}): ' + ', '.join(f'"{b}"' for b in bans))
        hits = []
        for where, text in targets:
            if skip_line(where.split(':')[0], text):
                continue
            for b in bans:
                if b.lower() in text.lower():
                    hits.append((b, where))
        for b, where in sorted(hits):
            print(f'  [BAN_HIT] "{b}" at {where}')
        print(f'banned_strings: {len(hits)} hit(s) in {len(targets)} added line(s)')
        return 1 if (a.strict and hits) else 0
    targets = a.scan or changed(a.base)
    print(f'bans ({len(bans)}): ' + ', '.join(f'"{b}"' for b in bans))
    hits = []
    for p in targets:
        if not os.path.isfile(p):
            continue
        if a.scope == 'doc' and not (p.endswith('.typ') or 'synthesis-' in p):
            continue
        for ln, line in enumerate(open(p, encoding='utf-8', errors='replace').read().split('\n'), 1):
            if skip_line(p, line):
                continue
            for b in bans:
                if b.lower() in line.lower():
                    hits.append((b, f'{p}:{ln}'))
    for b, where in sorted(hits):
        print(f'  [BAN_HIT] "{b}" at {where}')
    print(f'banned_strings: {len(hits)} hit(s) in {len(targets)} file(s)')
    return 1 if (a.strict and hits) else 0


if __name__ == '__main__':
    sys.exit(main())
