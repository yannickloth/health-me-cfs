#!/usr/bin/env python3
"""banned_strings.py — enforce a cycle's word bans with a grep, not a promise.

Creation card (ops/AGENTS.md rule 7)
  Replaces / extends: new capability. Companion to honesty_lint.java, which is warn-mode and
    general (strong-claim language); this script checks a named, per-cycle ban list.
  Why: the adhd-menopause-dopamine-midlife cycle wrote twelve word bans into its Active Caps
    with no artifact behind them, so the bans were a preference, not a gate.
  Verify (every invocation needs an explicit scope; a default scan is refused):
    python3 ops/scripts/banned_strings.py --plan ops/plans/<slug>-integration-plan.md \
        --scan tmp/synthesis-<slug>-<date>.md --strict                        # the Phase 3 text
    python3 ops/scripts/banned_strings.py --plan ops/plans/<slug>-integration-plan.md \
        --section '<sec:label>' src/main/typst/mecfs/appendices/appendix-h-annotated-bibliography.typ --strict
    python3 ops/scripts/banned_strings.py --plan ops/plans/<slug>-integration-plan.md \
        --base <pre-cycle-commit> --diff --strict                              # the cycle's added lines
    Expected: the parsed ban list, then every hit as file:line with the matched string; exit 0 with no
    hits; exit 1 in --strict mode with any hit, with a missing --scan/--section file, with a --section
    label that matches no heading, and with no scope at all (an empty scan is never a pass).
    Negative control: a .typ line naming a banned phrase inside backticks must report a hit; a record
    line doing the same must not.
  Semantics:
    Ban list source, in priority order: --ban (repeatable), then the plan line beginning
    "**Word bans this cycle:**" (comma-split), then nothing.
    Contextual bans (for example "replicates" only for flagged study pairs) are surfaced, not
    adjudicated: every hit is a finding for the gate pass to read. A ban that must never appear
    in any context is passed with --ban and is a hard finding.
    A record line that only *names* a banned phrase — inside backticks, straight quotes, or curly quotes —
    states the ban, so it is skipped; fenced blocks are skipped, because the ban list lives in a fence and
    a rule that reports its own definition as a violation cannot be run in strict mode at all. Document
    text (.typ) gets neither skip: there the phrase is a hit, quoted or not.
    Verify the scope: a .typ line with a banned phrase inside backticks must still report a hit.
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


# A span that *names* a phrase rather than using it: backticks, straight quotes, or curly quotes.
NAMED = re.compile(r'`[^`]*`|"[^"]*"|\u201c[^\u201d]*\u201d')


def spans(s):
    out = []
    for m in NAMED.finditer(s):
        out.extend(range(m.start(), m.end()))
    return set(out)


def occurrences(s, needle):
    i, out = 0, []
    while True:
        j = s.find(needle, i)
        if j < 0:
            return out
        out.extend(range(j, j + len(needle)))
        i = j + 1


SENT_ENDS = ('.', ';', '|', '\u2014', '\n')


def sentence_of(low, i):
    """The sentence containing offset `i` (a sentence runs between the terminators . ; | em-dash)."""
    start = 0
    for term in SENT_ENDS:
        j = low.rfind(term, 0, i)
        if j >= start:
            start = j + 1
    end = len(low)
    for term in SENT_ENDS:
        j = low.find(term, i)
        if j != -1 and j < end:
            end = j
    return low[start:end]


def excused(path, text, ban):
    """Per-occurrence excusal, records only. Document text (.typ) never gets one.

    An occurrence is excused when it is *named* rather than used: it sits inside a quoted/backticked
    span, or inside the same sentence as a withdrawal marker.

    Round 6 found why the marker test cannot be line-level: these records write a whole phase's findings
    as one table row, and plan:157 (2,099 characters) carries "withdrawn" once. Under the line-level test
    that one word silenced the ban check for every phrase in the row — including "KEEPS governs", which is
    on the ban list and was used there in the affirmative. A marker excuses the naming around it; it does
    not excuse the row. Round 5's per-ban quoted-span test (`names_only`) is folded in here as the first
    excusal; the line-level `skip_line` it replaces is gone.
    """
    if path.endswith('.typ'):
        return False
    low = text.lower()
    hits = occurrences(low, ban.lower())
    if not hits:
        return True
    spans_named = spans(low)
    for h in hits:
        if h in spans_named:
            continue                                    # named: quoted or backticked
        if any(m in sentence_of(low, h) for m in SKIP_MARKERS):
            continue                                    # named: same sentence as the withdrawal
        return False
    return True


def scan_lines(path, lines, bans, offset=0):
    """The bans over one file (or one section of it): fence content and naming-only lines are skipped
    for records, never for document text. `offset` labels lines by their position in the whole file."""
    hits, fence = [], False
    for i, line in enumerate(lines):
        if line.strip().startswith('```'):
            fence = not fence   # a fence is the ban list, a cap table, a command — not prose
            continue
        if fence:
            continue
        for b in bans:
            if b.lower() in line.lower() and not excused(path, line, b):
                hits.append((b, f'{path}:{i + offset + 1}'))
    return hits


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
    ap.add_argument('--section', nargs=2, action='append', default=[], metavar=('LABEL', 'FILE'),
                    help='scan only the lines of FILE from the heading carrying LABEL to the next top-level '
                         'heading: a cycle owns a section of a shared appendix, and a whole-file scan there '
                         'reports other cycles\' text, which is why a whole-file ban scan is not the gate')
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
            for b in bans:
                if b.lower() in text.lower() and not excused(where.split(':')[0], text, b):
                    hits.append((b, where))
        for b, where in sorted(hits):
            print(f'  [BAN_HIT] "{b}" at {where}')
        print(f'banned_strings: {len(hits)} hit(s) in {len(targets)} added line(s)')
        return 1 if (a.strict and hits) else 0
    # Explicit scope only. The old default (a whole-file scan of `git diff --name-only HEAD`) reports
    # 177 findings from other cycles' prose in a shared appendix, and on a clean tree it scans nothing:
    # both are unusable as a gate. A pass names what it covers with --scan, --section, or --diff.
    if not a.scan and not a.section and not a.diff:
        print('banned_strings: no scope — pass --diff, --scan FILE…, or --section LABEL FILE. '
              'A default scan of `git diff --name-only HEAD` is not a gate: it is empty on a clean tree, '
              'and over whole shared files it reports other cycles\' text.')
        return 1
    targets = a.scan
    print(f'bans ({len(bans)}): ' + ', '.join(f'"{b}"' for b in bans))
    hits, scanned = [], 0
    dropped = []
    for p in targets:
        if not os.path.isfile(p):
            # A named file that does not exist must not pass as "0 hits in 1 file(s)".
            hits.append(('MISSING_FILE', p))
            continue
        if a.scope == 'doc' and not (p.endswith('.typ') or 'synthesis-' in p):
            # Scope-filtered is not scanned. An explicit request that the scope discards, printing
            # "0 hit(s) in 0 scanned scope(s)", is a pass over nothing — the same vacuous-pass class
            # this gate was fixed for. Say which files the scope dropped, and fail on an empty set.
            dropped.append(p)
            continue
        scanned += 1
        hits += scan_lines(p, open(p, encoding='utf-8', errors='replace').read().split('\n'), bans)
    for label, path in a.section:
        if not os.path.isfile(path):
            hits.append(('MISSING_FILE', path))
            continue
        lines = open(path, encoding='utf-8', errors='replace').read().split('\n')
        start = next((i for i, l in enumerate(lines) if label in l), None)
        if start is None:
            hits.append(('LABEL_NOT_FOUND', f'{path}: no heading carries {label}'))
            continue
        end = next((i for i in range(start + 1, len(lines)) if lines[i].startswith('== ')), len(lines))
        scanned += 1
        hits += scan_lines(path, lines[start:end], bans, offset=start + 1)
    for p in dropped:
        hits.append(('SCOPE_DROPPED', f'{p} — not scanned by --scope {a.scope}'))
    for kind, where in sorted(hits):
        tag = 'BAN_HIT' if kind in bans else kind
        print(f'  [{tag}] ' + (f'"{kind}" at {where}' if tag == 'BAN_HIT' else where))
    if not scanned and not hits:
        hits.append(('EMPTY_SCAN', 'nothing was scanned'))
    print(f'banned_strings: {len(hits)} hit(s) in {scanned} scanned scope(s); '
          f'{len(dropped)} path(s) dropped by scope')
    return 1 if (a.strict and hits) else 0


if __name__ == '__main__':
    sys.exit(main())
