#!/usr/bin/env python3
"""gate_state.py — one generated file holds every gate's printed numbers.

Creation card (ops/AGENTS.md rule 7)
  Replaces / extends: the hand-maintained numbers in the plan's enforcement rows (135-158). Those
    rows printed counts, hashes and signal totals that they also caused: editing a row to fix a
    count moved the file's lines, changed the pointer breakdown, and the next review round reported
    the row as stale. Rounds 11 and 12b each produced findings of exactly that shape ("Current hash
    `ad4e…`" while the tree printed `dc60…`; "37 plan citations" while the gate printed 38). A
    number that a review pass can invalidate by editing the sentence that prints it is not evidence;
    it is a treadmill. This script holds the numbers instead: derived, regenerated, and committed
    with the batch, so the plan cites a file rather than a value.
  How to verify: run
      python3 ops/scripts/gate_state.py --stream adhd-menopause-dopamine-midlife
    It rewrites ops/research/gate-state-<stream>.md, prints `gate_state: <n> gate(s), sha256 <hash>`,
    and exits 0 when every gate exits 0. Run it twice: the content sha256 must not move (the file
    carries no timestamp and no absolute path).
  Warn/strict: a gate that exits non-zero is listed with its exit code and the run exits 1. A gate
    command that cannot be started is `MISSING` and also exits 1 — a gate that did not run is not a
    passing gate.

Scope: the battery this cycle's plan names. Each entry is (label, argv). Numbers the gates compute
themselves (counts, hashes, signals) are copied verbatim from their last output line; nothing here is
computed twice.
"""
import argparse
import hashlib
import re
import subprocess
import sys
from pathlib import Path

S_DEFAULT = 'adhd-menopause-dopamine-midlife'


def sh(argv):
    try:
        p = subprocess.run(argv, capture_output=True, text=True, timeout=1800)
    except (OSError, subprocess.TimeoutExpired) as e:
        return None, f'MISSING: {e}'
    lines = [l for l in (p.stdout or '').strip().split('\n') if l.strip()]
    return p.returncode, (lines[-1] if lines else '(no output)')


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--stream', default=S_DEFAULT)
    ap.add_argument('--out', default=None)
    a = ap.parse_args()
    S = a.stream
    out = Path(a.out or f'ops/research/gate-state-{S}.md')
    plan = f'ops/plans/{S}-integration-plan.md'
    syn = f'tmp/synthesis-{S}-2026-12-09.md'
    summ = f'ops/research/literature-summary-{S}-2026-12-09.md'
    log = f'ops/research/search-log-{S}-2026-12-09.md'
    guide = f'ops/integration-guides/{S}.md'
    apx = 'src/main/typst/mecfs/appendices/appendix-h-annotated-bibliography.typ'
    sec = f'<sec:bib-{S}>'
    led = f'ops/research/fragments-{S}-2026-12-09.md'
    rec = f'ops/research/fragments-{S}-2026-12-09-record.txt'
    der = f'ops/research/fragments-{S}-2026-12-09-derived.txt'
    record = ''
    if Path(rec).exists():
        for line in Path(rec).read_text(encoding='utf-8').split('\n'):
            if line.startswith('RECORD='):
                record = line[len('RECORD='):]
    key_cmd = ['python3', 'ops/scripts/citation_key_audit.py', '--stream', S, '--base', '512d8e17^',
               '--added-only', '--scope', 'auto',
               '--merged', 'Hendrix2025AdrenergicMECFS=Hendrix2025AdrenergicDysfunction',
               '--allow-token',
               'Zhang2024MHTCV=key renamed to Gu2024MHTCV; named in the key-correction record',
               'Herborg2026DATDeficiencyADHD=screened out, never filed (mouse DAT-deficiency model)',
               'Herborg2026=screened out, never filed (short form)',
               'Callahan2025AgeCognitiveADHD=screened out, never filed (no midlife/hormonal strata)',
               'Callahan2025=screened out, never filed (short form)']
    battery = [
        ('bans (diff over base)', ['python3', 'ops/scripts/banned_strings.py', '--plan', plan,
                                   '--base', '512d8e17^', '--diff', '--strict']),
        ('bans (cycle appendix section)', ['python3', 'ops/scripts/banned_strings.py', '--plan', plan,
                                           '--section', sec, apx, '--strict']),
        ('bans (records)', ['python3', 'ops/scripts/banned_strings.py', '--plan', plan, '--scope',
                            'all', '--scan', syn, summ, guide, log, plan, '--strict']),
        ('class -> container', ['java', '--source', '25', 'ops/scripts/class_container_audit.java', '--plan', plan,
                                '--doc', syn, '--strict']),
        ('replication scope + author overlap', ['python3', 'ops/scripts/replication_scope_audit.py',
                                                '--typ', apx, '--section', sec, '--doc', syn,
                                                '--doc', summ, '--doc', guide, '--doc', log,
                                                '--base-file', log,
                                                '--bib-dir', 'src/main/typst/mecfs/bib', '--strict']),
        ('quoted strings', ['python3', 'ops/scripts/quoted_string_audit.py', '--stream', S,
                            '--doc', syn, '--doc', summ, '--doc', guide, '--doc', log,
                            '--typ', apx, '--section', sec, '--strict']),
        ('certainty drift + bump log', ['python3', 'ops/scripts/cert_drift.py', '--stream', S,
                                        '--doc', syn, '--doc', plan, '--doc', summ, '--plan', plan,
                                        '--require-empty-bump-log', '--strict']),
        ('citation keys', key_cmd + ['--strict']),
        ('line citations', ['python3', 'ops/scripts/line_citation_audit.py', '--plan', plan,
                            '--skill', '.agents/skills/integrate-topic/SKILL.md', '--summary', summ,
                            '--log', log, '--appendix', apx, '--doc', syn, '--doc', plan,
                            '--doc', summ, '--doc', log, '--strict']),
        ('bib parse', ['java', '--source', '25', 'ops/scripts/bib_parse_check.java', '--strict']),
        ('figure ledger (build)', ['python3', 'ops/scripts/fragment_ledger.py', '--stream', S,
                                   '--doc', syn, '--appendix', sec, apx, '--derived', der,
                                   '--record', record, '--out', led, '--count-scope',
                                   '--score-table', summ]),
        ('figure drift', ['java', 'ops/scripts/fragment_drift.java', '--strict', led]),
        ('ledger freshness', ['python3', 'ops/scripts/fragment_ledger.py', '--stream', S,
                              '--doc', syn, '--appendix', sec, apx, '--derived', der,
                              '--record', record, '--score-table', summ, '--check-committed', led]),
        ('authored layer (containers + registry rows)', ['java', '--source', '25', 'ops/scripts/authored_layer_audit.java',
                                                           '--stream', S, '--strict']),
        ('Typst source audit', ['java', '--source', '25',
                                'src/test/java/web/TypstSourceAuditTest.java']),
    ]
    rows, bad = [], []
    for label, argv in battery:
        code, last = sh(argv)
        if code is None:
            bad.append((label, last))
            rows.append((label, '`' + ' '.join(argv[:3]) + ' …`', 'MISSING', last))
            continue
        if code != 0:
            bad.append((label, f'exit {code}'))
        rows.append((label, '`' + ' '.join(argv[:3]) + ' …`', str(code), last))
    body = ['# Gate state', '',
            'Generated by `ops/scripts/gate_state.py --stream ' + S + '`. The file is regenerated in the',
            'same commit as the artifacts it reads; it carries no HEAD stamp because a stamp written',
            'before the commit would name the parent commit (round 10 measured exactly that). The',
            'content hash below is the identity, and the commit that contains the file is the tree.', '',
            'The plan cites this file instead of printing mutable numbers in prose. Regenerate it in',
            'the same batch as any change to the artifacts it reads; a stale copy is caught by the',
            'content hash below (the file carries no timestamp, so two runs over one tree agree).', '',
            '| gate | command | exit | last line |', '|---|---|---|---|']
    for label, cmd, code, last in rows:
        body.append(f'| {label} | {cmd} | {code} | {last.replace("|", "\\|")[:400]} |')
    text = '\n'.join(body) + '\n'
    h = hashlib.sha256(text.encode('utf-8')).hexdigest()[:16]
    text += f'\ncontent sha256: `{h}`\n'
    out.write_text(text, encoding='utf-8')
    print(f'gate_state: {len(rows)} gate(s), {len(bad)} failing, sha256 {h}, wrote {out}')
    for label, why in bad:
        print(f'  FAIL {label}: {why}')
    return 0 if not bad else 1


if __name__ == '__main__':
    sys.exit(main())
