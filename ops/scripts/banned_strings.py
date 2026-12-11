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


# A span that *names* a phrase rather than using it: backticks, straight quotes, or curly quotes.
# This is the only excusal (records only). Round 6's withdrawal-marker excusal is gone — see `excused`.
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


def excused(path, text, ban):
    """Per-occurrence excusal, records only. Document text (.typ) never gets one.

    An occurrence is excused only when it is *named*, i.e. written inside a quoted/backticked span.

    Round 6 removed the line-level marker skip (one "withdrawn" in a 2,099-character table row silenced the
    check for the whole row) and replaced it with a per-sentence marker test. Round 7 found the same move at
    sentence scale: guide:57 writes **Candidate bridge, not chain closure** — a banned phrase, used
    affirmatively as a term of the guide — and the sentence also contains "withdrawn", so all 13 occurrences
    in that row were excused. A sentence that mentions a ban cannot make the ban inert inside that sentence:
    the marker is a claim about the phrase's status, and a claim about status is not a use-licence. Naming is
    a *form* (quotes/backticks), and only the form excuses. The marker words are gone from the gate.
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
        return False
    return True


def scan_lines(path, lines, bans, offset=0):
    """The bans over one file (or one section of it): fence content and naming-only lines are skipped
    for records, never for document text. `offset` labels lines by their position in the whole file.

    Two passes. (1) Per line, as the gate has always done. (2) G0 round 9: the joined text, because a
    hard line break splits a phrase the ban list names whole. The cycle's own signature banned claim
    — "adrenergic, not dopaminergic" — sat in a literature record across two lines: line 634 ended at
    "adrenergic," and line 635 began "not dopaminergic", so the per-line matcher saw two fragments
    and reported 0 hits, exit 0, while the ban was in fact present. Joining lines with a space, and
    with no separator, makes a wrapped phrase visible. Round 7's hard-wrap control passed, so the
    plan row now carries the split-phrase control too.
    """
    hits, fence = [], False
    kept = []                                             # (index, line) outside any fence
    for i, line in enumerate(lines):
        if line.strip().startswith('```'):
            fence = not fence   # a fence is the ban list, a cap table, a command — not prose
            continue
        if fence:
            continue
        for b in bans:
            if b.lower() in line.lower() and not excused(path, line, b):
                hits.append((b, f'{path}:{i + offset + 1}'))
        kept.append((i, line))

    # Pass 2: wrapped phrases. A ban found whole on one line is already reported above, so a wrap
    # finding is only raised when no single line contains the ban.
    for sep in (' ', ''):
        joined = sep.join(l for _, l in kept)
        low = joined.lower()
        for b in bans:
            bl = b.lower()
            if not bl:
                continue
            starts = occurrences(low, bl)
            if not starts:
                continue
            if any(b.lower() in l.lower() for _, l in kept):
                continue                                  # reported by the per-line pass
            pos = starts[0]
            consumed, line_no = 0, None
            for i, l in kept:
                if consumed + len(l) + len(sep) >= pos + 1:
                    line_no = i
                    break
                consumed += len(l) + len(sep)
            if line_no is None:
                line_no = kept[-1][0]
            span_end = min(len(kept) - 1, line_no + 3)
            span = sep.join(l for _, l in kept[line_no:span_end + 1])
            if excused(path, span, b):
                continue
            hits.append((b, f'{path}:{line_no + offset + 1} (phrase spans a line break)'))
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
                         'reaches the paper. all: every scanned file, including records, which name a '
                         'banned phrase to withdraw it; a named occurrence is excused only when it sits '
                         'inside quotes or backticks.')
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
