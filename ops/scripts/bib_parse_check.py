#!/usr/bin/env python3
"""bib_parse_check.py — fast BibLaTeX parse gate (no Nix store, no full build).

Creation card (ops/AGENTS.md rule 7)
  Replaces / extends: new capability. Complements typst-source-audit (structure) and the full
    `nix build` (too heavy for a check loop, and it creates a store entry per run).
  Why: at the G0 gate of the adhd-menopause-dopamine-midlife cycle, a certainty correction was
    written by appending prose after a `certainty = {0.27}` field. That is not legal BibLaTeX,
    so the whole document stopped building, and the machine-readable record of the correction was
    the thing that broke. A full build is minutes; a parse check is seconds.
  Verify:
    python3 ops/scripts/bib_parse_check.py
    Expected on a clean tree: every bib file listed, "0 parse error(s)", exit 0.
    Negative control: append " certainty = {0.27} prose here" to a field in a scratch copy of a
    .bib file passed via --bib and expect a reported parse error and exit 1.
  Control for the collision fix (2026-12-10, round 7): run two invocations concurrently
    (`python3 ops/scripts/bib_parse_check.py & python3 ops/scripts/bib_parse_check.py; wait`) and expect
    both to print "0 parse error(s)", exit 0 — not the `[BIB_PROBE]`/not-found output one run produced
    when the other deleted its probe.
  Semantics:
    Compiles one throwaway Typst file that calls #bibliography() over the target .bib files,
    with --no-pdf and the repo's package cache. Reports "failed to parse BibLaTeX" locations.
    Warn mode prints errors and exits 0; --strict exits 1. The throwaway file is always removed.
"""
import argparse
import os
import re
import subprocess
import sys

ROOT = 'src/main/typst/mecfs'
CACHE = os.environ.get('TYPST_PACKAGE_CACHE_PATH', '/tmp/opencode/typst-pkg-cache')


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--bib', nargs='*', default=[], help='bib files (default: every bib/*.bib in the book root)')
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

    if a.bib:
        files = list(a.bib)
    else:
        bibdir = os.path.join(ROOT, 'bib')
        files = sorted(os.path.join('bib', f) for f in os.listdir(bibdir) if f.endswith('.bib'))

    # The probe must sit in the book root: the #bibliography() paths in it are root-relative. It is named
    # per process (round 7, cynic F7): a fixed name in the tracked tree collides when two runs overlap, and
    # the loser's compile reports "file not found" as a [BIB_PARSE]-style error. A gate whose failure can be
    # produced by scheduling is not a gate.
    probe = os.path.join(ROOT, f'g0-bib-parse-probe-{os.getpid()}.typ')
    with open(probe, 'w', encoding='utf-8') as fh:
        fh.write('#bibliography((' + ', '.join(f'"{f}"' for f in files) + '), style: "ieee")\n')
    try:
        r = subprocess.run(['typst', 'compile', '--jobs', '1',
                            '--package-cache-path', CACHE, '--root', ROOT,
                            probe, f'/tmp/opencode/g0-bib-parse-probe-{os.getpid()}.pdf'],
                           capture_output=True, text=True)
    finally:
        os.remove(probe)
        pdf_out = f'/tmp/opencode/g0-bib-parse-probe-{os.getpid()}.pdf'
        if os.path.exists(pdf_out):
            os.remove(pdf_out)

    out = (r.stdout or '') + (r.stderr or '')
    errs = re.findall(r'error:.*\n\s*┌─\s*(\S+):(\d+):(\d+)\n(.*)', out)
    parse = [e for e in errs if 'parse BibLaTeX' in e[3] or 'BibLaTeX' in out]
    print(f'checked {len(files)} bib file(s)')
    for f, ln, col, tail in errs:
        print(f'  [BIB_PARSE] {f}:{ln}:{col} {tail.strip()[:100]}')
    if not errs and r.returncode != 0:
        print('  [BIB_PROBE] typst exited nonzero without a located error:')
        print('    ' + out.strip().split('\n')[0][:160])
    # Entry-level parsing does not see a whole-file brace imbalance, and the cycle's plan claimed this
    # script reported one. A claim about a gate that the gate does not satisfy is itself a finding, so the
    # check is added rather than the claim removed.
    brace = []
    for f in files:
        # `files` are listed relative to the book root (that is how the probe resolves them), so the
        # brace scan resolves them the same way; opening them from the CWD misses every file.
        path = f if os.path.isfile(f) else os.path.join(ROOT, 'bib', os.path.basename(f))
        if not os.path.isfile(path):
            continue
        txt = open(path, encoding='utf-8', errors='replace').read()
        delta = txt.count('{') - txt.count('}')
        if delta:
            brace.append((path, txt.count('{'), txt.count('}'), delta))
    for f, o, c, d in brace:
        print(f'  [BRACE_BALANCE] {f}: {o} open, {c} close, delta {d:+d}')
    print(f'bib_parse_check: {len(errs)} parse error(s), {len(brace)} brace-balance warning(s)')
    # Brace imbalance is a warning, not a strict failure: a pre-existing whole-file condition in a file
    # this cycle does not own must not block the cycle's gate. It is printed so it cannot be unseen.
    return 1 if (a.strict and (errs or r.returncode != 0)) else 0


if __name__ == '__main__':
    sys.exit(main())
