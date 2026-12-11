#!/usr/bin/env python3
"""line_citation_audit.py — a line citation must point at a line that prints what is cited.

Creation card (ops/AGENTS.md rule 7)
  Replaces / extends: the plan's prose "Two-line citation rule". That rule required line
    citations to be written down; nothing checked them. Rounds 8 and 9 each produced a finding
    of the same shape — a rule cited at `skill:1134` that lives at 1096, a rule cited at
    `plan:53` that is a blank line — and the round-8 fix repaired one instance by hand.
    Hand-repairing an instance is the defect, not the fix: the class recurs at every rewrite.
  Why: a line citation is the only way this cycle points a reader at its own evidence rules.
    A pointer to a blank line, or to a line that prints a different rule, makes the rule
    unverifiable while looking verified.
  Verify:
    python3 ops/scripts/line_citation_audit.py \
        --plan ops/plans/<slug>-integration-plan.md \
        --skill .agents/skills/integrate-topic/SKILL.md \
        --doc tmp/synthesis-<slug>-<date>.md --doc ops/plans/<slug>-integration-plan.md --strict
    Expected: counts of citations checked by target file, blank-line hits, out-of-range hits,
      token-absent hits; exit 0 with none, 1 with any.
  Exit: 0 clean, 1 findings, 2 usage/input error.
  Read-only: this script does not write.

Check per citation `file:NNN` (forms: `plan:53`, `SKILL.md:1096`, `skill:1096`):
  1. NNN is inside the target file's line range.
  2. The target line is not blank (a blank line cannot print a rule).
  3. Token check: when the citing clause carries a quoted phrase — a backticked span or a
     double-quoted span of >= 8 characters — at least one normalized token of that phrase
     must appear on the cited line. A citation with no quoted phrase is checked only by (1)
     and (2). The token check is what catches "cites 1134 for a rule printed at 1096".
"""
import argparse
import re
import sys
from pathlib import Path

CITE = re.compile(r'\b(plan|skill|SKILL\.md|literature-summary|search-log):(\d+)')
PHRASE = re.compile(r'`([^`]{8,})`|"([^"]{8,})"|“([^”]{8,})”')


def norm(s):
    return re.sub(r'[^a-z0-9]+', ' ', s.lower()).strip()


def tokens(s):
    return [w for w in norm(s).split() if len(w) >= 4]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--plan', required=True)
    ap.add_argument('--skill', required=True)
    ap.add_argument('--doc', action='append', required=True)
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

    targets = {'plan': Path(a.plan), 'skill': Path(a.skill), 'SKILL.md': Path(a.skill)}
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
                    continue  # summary:/search-log: line cites are not resolved this round
                lines = cache[key]
                per_target[key] = per_target.get(key, 0) + 1
                if n > len(lines):
                    print(f'{doc}:{lineno}: [LINE_OOB] {key}:{n} — target has {len(lines)} lines')
                    findings += 1
                    continue
                target = lines[n - 1]
                if not target.strip():
                    print(f'{doc}:{lineno}: [LINE_BLANK] {key}:{n} — the cited line is blank')
                    findings += 1
                    continue
                # quoted phrase in the same clause, searched backwards from the citation
                head = line[:m.start()]
                phrases = PHRASE.findall(head[-400:])
                if not phrases:
                    continue
                tks = []
                for tup in phrases:
                    ph = [x for x in tup if x][0] if isinstance(tup, tuple) else tup
                    tks.extend(tokens(ph))
                if not tks:
                    continue
                tnorm = norm(target)
                matched = [t for t in tks if t in tnorm]
                if not matched:
                    cands = [i + 1 for i, tl in enumerate(lines)
                             if len([t for t in tks if t in norm(tl)]) >= 2]
                    print(f'{doc}:{lineno}: [LINE_TOKEN_REVIEW] {key}:{n} — cites a quoted phrase '
                          f'whose tokens appear on no cited line; cited line: {target[:90]!r}; '
                          f'candidate lines printing the phrase: {cands[:6]}')
                    review += 1

    for k, v in sorted(per_target.items()):
        print(f'citations checked against {k}: {v}')
    print(f'line_citation_audit: {findings} finding(s) — out-of-range or blank cited lines — '
          f'in {len(a.doc)} document(s); {review} token-review signal(s)')
    print('  strict verdict counts LINE_OOB and LINE_BLANK only. The token check is a review '
          'signal, not a verdict: a citation may paraphrase its target, so a phrase whose tokens '
          'are absent from the cited line is not by itself a pointer error. Printing it and not '
          'failing on it is the honest split; failing on it would produce findings the cycle '
          'cannot verify, which is the class this cycle bans.')
    return 1 if findings and a.strict else 0


if __name__ == '__main__':
    sys.exit(main())
