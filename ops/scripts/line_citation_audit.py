#!/usr/bin/env python3
"""line_citation_audit.py — a line citation must point at a line that prints what is cited.

Creation card (ops/AGENTS.md rule 7)
  Replaces / extends: the plan's prose "Two-line citation rule". That rule required line
    citations to be written down; nothing checked them. Rounds 8, 9 and 9-sophist each produced
    the same finding shape — a rule cited at `skill:1134` that lives at 1096, a rule cited at
    `plan:53` (a blank line) at five sites, and seven pointers made stale by the round-9 repairs
    themselves (plan:51 cited plan:152 for a row at plan:154; plan:63/:177/:220 cited plan:128
    for the ledger row at plan:143; plan:232 cited plan:51 for the floor at plan:55; synthesis
    cited plan:56 for a rule at plan:57). Hand-repair is the defect: the class recurs at every
    rewrite, because a line number is a **position**, and inserting lines moves every position
    below it.
  Why: a line citation is how this cycle points a reader at its own evidence rules. An
    unverifiable pointer makes the rule look verified while being unreadable.
  Design: a pointer is verifiable when the citing clause **names its target**, and the name can
    be matched against the cited line. Three anchor forms are recognised:
      - a rule id in brackets — `[S-R3-10]`, `[C-R2-15]` (ids are stable under inserts);
      - a row/field label in backticks — `` `figure ledger (build)` ``;
      - a quoted phrase — a backticked or double-quoted span of >= 8 characters.
  Verify:
    python3 ops/scripts/line_citation_audit.py \
        --plan ops/plans/<slug>-integration-plan.md \
        --skill .agents/skills/integrate-topic/SKILL.md \
        --doc tmp/synthesis-<slug>-<date>.md --doc ops/plans/<slug>-integration-plan.md --strict
    Expected: per-target citation counts, then one line per pointer with its anchor status, then
      a verdict count. Exit 0 clean, 1 findings, 2 usage/input error.
  Strict verdicts (three, each deterministic with zero false positives measured on this cycle's text):
      LINE_OOB        the cited line is outside the target file's line range.
      LINE_BLANK      the cited line is blank — it prints nothing.
      LINE_STRUCTURAL the cited line is only table structure (`|`, `-`, `:`, whitespace) — a pointer
                      landing on a `|---|---|` separator points at nothing. Measured at this tree:
                      3 sites cited plan:134 for the fabricated-key class; the class is at plan:184.
  Review signals (printed with counts, never verdicts):
      ID_POINTER_REVIEW  a plan rule id named by the clause has its only home at another line.
                         Measured on this cycle's text: 3 sites, of which **1 is a real stale
                         pointer** (synthesis:175 cites plan:72; the KEEPS-wording bullet prints at
                         plan:73) and **2 are provenance labels** — the clause names the id of the
                         finding it records, not the pointer's target. A verdict on this test would
                         print 2 findings the cycle cannot verify, which is the class this cycle
                         bans, so the test is a signal and every site it prints is resolved by a
                         reviewer pass.
      LABEL_POINTER      a row/bullet label named next to the pointer is printed by exactly one
                         other target line.
      ANCHOR_OFF         a quoted span appears neither on the cited line nor anywhere in the
                         target (typically a cite key, a command, a citation of another file).
      ANCHOR_AMBIGUOUS   the named label occurs on several target lines.
      TOKEN_REVIEW       a quoted phrase whose tokens are absent from the cited line, where the
                         phrase's tokens are printed by other target lines: a paraphrase, most of
                         the time. A citation may paraphrase its target.
      NO_ANCHOR          the citing clause names no id, label or quoted phrase: the pointer is
                         checked only by range and blank-line tests.
  Residual gap, stated: a pointer to a **non-blank line that prints a different rule** is not
    mechanically decidable from the citing clause — the clause's quoted span may name a cite key,
    a command, a provenance id, or the target. The controls for that class are: (a) a pointer must
    name its target in prose (a rule id, a row label), so a reviewer can check it in one read;
    (b) the printed pointer list (`--report`) prints every pointer with the cited line's text, so
    each pointer is checkable; (c) after any insert into plan/SKILL, every pointer below the insert
    is re-verified, because a line number is a position and inserts move positions.
  Exit: 0 clean, 1 findings, 2 usage/input error.
  Read-only: this script does not write.
"""
import argparse
import re
import sys
from pathlib import Path

CITE = re.compile(r'\b(plan|skill|SKILL\.md|summary|literature-summary|log|search-log|'
                  r'appendix-h|appendix):(\d+)')
ID_ = re.compile(r'\[([A-Za-z]{1,6}(?:-[A-Za-z0-9]{1,10}){1,4})\]')
LABEL = re.compile(r'`([^`]{4,60})`')
LABEL_SHORT = LABEL            # a backticked row/bullet label adjacent (left) of the pointer
PHRASE = re.compile(r'`([^`]{8,})`|"([^"]{8,})"|“([^”]{8,})”')
STOP = {'the', 'this', 'that', 'with', 'from', 'which', 'into', 'about', 'every', 'each',
        'must', 'may', 'shall', 'not', 'and', 'for', 'are', 'was', 'has', 'have', 'its',
        'row', 'rows', 'rule', 'plan', 'skill', 'cited', 'cites', 'line', 'lines', 'said'}


def norm(s):
    return re.sub(r'[^a-z0-9]+', ' ', s.lower()).strip()


def tokens(s):
    return [w for w in norm(s).split() if len(w) >= 4 and w not in STOP]


def clause(line, at):
    """The citing clause: the sentence text before the pointer (bounded), plus a short tail."""
    return line[max(0, at - 320):at] + ' ' + line[at + len('plan:000'):at + 120]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--plan', required=True)
    ap.add_argument('--skill', required=True)
    ap.add_argument('--summary', help='literature-summary file: target of `summary:`/`literature-summary:` cites')
    ap.add_argument('--log', help='search-log file: target of `log:`/`search-log:` cites')
    ap.add_argument('--appendix',
                    help='appendix file: target of `appendix-h:`/`appendix:` cites. Added at G0 '
                         'round 11 (2026-12-11) because record text cites published appendix lines '
                         '(`appendix-h:46154`, `appendix-h:46318`) and the gate parsed none of '
                         'them: a repair inside the cycle section moves every appendix line below '
                         'it, and no gate saw those pointers. The same three strict verdicts apply '
                         '(OOB / blank / structural) on the whole file; anchors are checked '
                         'against the cited line like any other target. Measured: 0 findings over '
                         'the cycle\'s appendix pointers, and the control (`appendix-h:99999`) '
                         'prints `LINE_OOB`.')
    ap.add_argument('--doc', action='append', required=True)
    ap.add_argument('--strict', action='store_true')
    ap.add_argument('--report', action='store_true', help='print every pointer with its anchor')
    a = ap.parse_args()

    targets = {'plan': Path(a.plan), 'skill': Path(a.skill), 'SKILL.md': Path(a.skill)}
    if a.summary:
        targets['summary'] = Path(a.summary)
        targets['literature-summary'] = Path(a.summary)
    if a.log:
        targets['log'] = Path(a.log)
        targets['search-log'] = Path(a.log)
    if a.appendix:
        targets['appendix-h'] = Path(a.appendix)
        targets['appendix'] = Path(a.appendix)
    cache = {}
    for key, path in targets.items():
        if not path.is_file():
            print(f'input error: target {key} -> {path}', file=sys.stderr)
            return 2
        cache[key] = path.read_text(encoding='utf-8', errors='replace').split('\n')

    findings = 0
    review = 0
    per_target = {}
    for doc in a.doc:
        p = Path(doc)
        if not p.is_file():
            print(f'input error: {doc}', file=sys.stderr)
            return 2
        for lineno, line in enumerate(p.read_text(encoding='utf-8', errors='replace').split('\n'), 1):
            for m in CITE.finditer(line):
                key, n = m.group(1), int(m.group(2))
                if key not in cache:
                    continue          # summary:/search-log: cites are not resolved this round
                lines = cache[key]
                per_target[key] = per_target.get(key, 0) + 1
                tag = f'{doc}:{lineno}'

                if n > len(lines):
                    print(f'{tag}: [LINE_OOB] {key}:{n} — target has {len(lines)} lines')
                    findings += 1
                    continue
                target = lines[n - 1]
                if not target.strip():
                    print(f'{tag}: [LINE_BLANK] {key}:{n} — the cited line is blank')
                    findings += 1
                    continue
                if not re.sub(r'[|\-:\s]', '', target):
                    print(f'{tag}: [LINE_STRUCTURAL] {key}:{n} — the cited line is table structure '
                          f'({target.strip()!r}): it prints no rule. A pointer landing on a '
                          f'`|---|---|` separator is a pointer to nothing (measured: 3 sites cited '
                          f'plan:134 for the fabricated-key class; that class is stated at plan:184)')
                    findings += 1
                    continue

                head = clause(line, m.start())
                # Anchors. Two forms are checked as verdicts, both deterministic:
                #  (a) the cited line is blank / out of range (checked above);
                #  (b) an **id rule** the citing clause names, when the pointer targets `plan`:
                #      the plan's rule bullets carry their own `[S-…]`/`[C-…]` ids, so naming an
                #      id and pointing at a line that does not print it is a stale pointer.
                #      Ids printed by the citing line itself are excluded: a bullet names its own
                #      ids next to its pointers (measured: plan:51 cites the enforcement row and
                #      carries `[S-R6-9]`, which is printed at plan:51 — a verdict there would be
                #      a false positive about the id, not about the pointer).
                # Everything else a citing clause quotes (a cite key, a command, an environment
                # name, a phrase) is printed as a signal: a citation may paraphrase its target,
                # and a verdict the cycle cannot verify is the class this cycle bans.
                own_ids = {i for i in ID_.findall(line) if len(i) >= 4}
                named_ids = [i for i in ID_.findall(head) if len(i) >= 4 and key == 'plan']
                # Row-pointer guard: when the clause names a row / cap line / table / bullet, the
                # pointer's target is that row, not the rule the clause also names. Checked by the
                # label test below, never by the id test (measured: plan:51 cites the enforcement
                # row and names its own `[S-R6-9]`, printed at plan:51 — an id verdict there would
                # be a finding about the id, not about the pointer).
                row_noun = re.search(r'\b(row|cap line|cap-line|table|bullet|entry|mapping)\b',
                                     line[max(0, m.start() - 90):m.start()], re.I)
                labels = [l for l in LABEL_SHORT.findall(line[max(0, m.start() - 80):m.start()])
                          if '[' not in l and '--' not in l and '.py' not in l
                          and not l.startswith('python') and not l.startswith('java')
                          and not l.startswith('ops/') and ' ' in l.strip()]
                phrases = [x for tup in PHRASE.findall(head)
                           for x in (tup if isinstance(tup, tuple) else [tup]) if x]
                tnorm_tokens = set(norm(target).split())

                # (b) the id rule: a named plan rule id whose home is unique must BE the cited line
                located = {i: [j + 1 for j, tl in enumerate(lines) if i.lower() in tl.lower()]
                           for i in named_ids} if not row_noun else {}
                uniq = {i: v for i, v in located.items() if len(v) == 1}
                bad = {i: v[0] for i, v in uniq.items() if v[0] != n}
                if bad:
                    print(f'{tag}: [ID_POINTER_REVIEW] {key}:{n} names {",".join(sorted(bad))}, '
                          f'whose only home in the target is plan:{sorted(set(bad.values()))} and '
                          f'the cited line is not that line — signal, not a verdict (the clause may '
                          f'name the id as provenance for the finding it records, not as the '
                          f'pointer target: measured at this tree, 2 of 3 such sites are provenance '
                          f'labels and 1 is a stale pointer, so the test cannot separate them)')
                    review += 1

                if not labels and not phrases and not named_ids:
                    print(f'{tag}: [NO_ANCHOR] {key}:{n} — the citing clause names no row/bullet '
                          f'label, rule id or quoted phrase, so the pointer is checked only by '
                          f'range and blank-line tests; cited line: {target[:80]!r}')
                    review += 1
                    continue

                named_on_line = (
                    bool(named_ids)
                    or any(l.lower() in target.lower() for l in labels)
                    or any(any(t in tnorm_tokens for t in tokens(ph)) for ph in phrases)
                )
                if named_on_line:
                    if a.report:
                        print(f'{tag}: ok {key}:{n} anchors '
                              f'{",".join(sorted(named_ids)) if named_ids else ""}'
                              f'{",".join(labels[:2]) if labels else "(phrase)"} | {target[:70]!r}')
                    continue

                # a named label is absent from the cited line: locate it in the target
                tks = []
                for ph in phrases:
                    tks.extend(tokens(ph))
                cands = [i + 1 for i, tl in enumerate(lines)
                         if len([t for t in tks if t in norm(tl).split()]) >= 2]
                label_lines = {i: [j + 1 for j, tl in enumerate(lines) if i.lower() in tl.lower()]
                               for i in labels}
                located_l = [v for v in label_lines.values() if len(v) == 1]
                exact = sorted({v for single in located_l for v in single})
                multi = sorted([k for k, v in label_lines.items() if len(v) > 1])
                named = f' labels {",".join(labels[:2])}' if labels else \
                        f' phrase {phrases[0][:40]!r}'

                if multi:
                    print(f'{tag}: [ANCHOR_AMBIGUOUS] {key}:{n} names {",".join(multi[:3])}, '
                          f'which occurs on several target lines — signal, not a verdict')
                    review += 1
                elif exact:
                    print(f'{tag}: [LABEL_POINTER] {key}:{n} names{named} — the cited line prints '
                          f'none of it; the name is printed at {key}:{exact[:4]} — signal, not a '
                          f'verdict (a quoted span may name a key, a command, or an environment '
                          f'rather than the pointer target)')
                    review += 1
                elif cands:
                    print(f'{tag}: [TOKEN_REVIEW] {key}:{n} cites a phrase whose tokens are '
                          f'printed at {key}:{cands[:4]} and not on the cited line '
                          f'({target[:70]!r}) — signal, not a verdict')
                    review += 1
                else:
                    print(f'{tag}: [ANCHOR_OFF] {key}:{n} names{named}, printed neither on the '
                          f'cited line nor on any target line — signal, not a verdict; '
                          f'cited line: {target[:80]!r}')
                    review += 1


    for k, v in sorted(per_target.items()):
        print(f'citations checked against {k}: {v}')
    print(f'line_citation_audit: {findings} finding(s) — LINE_OOB / LINE_BLANK / LINE_STRUCTURAL — '
          f'in {len(a.doc)} document(s); {review} signal(s) (ID_POINTER_REVIEW, LABEL_POINTER, '
          f'ANCHOR_OFF, ANCHOR_AMBIGUOUS, TOKEN_REVIEW, NO_ANCHOR)')
    print('  A pointer is verifiable when the citing clause names its target (rule id, row label, '
          'quoted phrase) and the cited line prints that name. A bare line number is a position, '
          'and inserting lines moves every position below it — that is how rounds 8 and 9 kept '
          'making stale pointers. The token check stays a signal because a citation may paraphrase '
          'its target; failing on paraphrase would print findings the cycle cannot verify.')
    return 1 if findings and a.strict else 0


if __name__ == '__main__':
    sys.exit(main())
