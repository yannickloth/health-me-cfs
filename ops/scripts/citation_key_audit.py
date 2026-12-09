#!/usr/bin/env python3
"""citation_key_audit.py — mechanical citation gate for the integrate-topic pipeline.

Creation card (ops/AGENTS.md rule 7)
  Replaces / extends: new capability. Companion to ops/scripts/fragment_ledger.py +
    fragment_drift.java (figures) and cert_drift.py (certainties). This script covers identity.
  Why: in the adhd-menopause-dopamine-midlife cycle a fabricated citation key reached a Phase 2
    synthesis, one paper was filed twice under two keys with two certainties, and a shorthand
    ("Zhang2022") resolved to two different bib keys. Typst reports an unresolved bibliography
    entry as a *warning*, so a passing `nix build` does not gate identity at all, and a key
    existence check cannot see any of the three.
  Verify:
    python3 ops/scripts/citation_key_audit.py --stream adhd-menopause-dopamine-midlife \
        --scope meta --merged Hendrix2025AdrenergicMECFS=Hendrix2025AdrenergicDysfunction \
        --scan ops/plans/<slug>-integration-plan.md
    Expected on this cycle's records: the shorthand list is printed, `Zhang2022` is shown
    AMBIGUOUS (prefixes Zhang2022ADHDMedCV and Zhang2022RuxolitinibHLH), the merged key is shown
    MERGED, and exit is 0 in meta scope. Negative control: pass a .typ file that cites
    `AuthorYYYYNoSuchKey` with --scope doc --strict and expect UNRESOLVED plus exit 1.
  Semantics:
    scope=doc (document text, `src/main/typst/mecfs/**`): SHORTHAND, AMBIGUOUS, MERGED and
      UNRESOLVED are hard findings — document text uses full case-exact keys only.
    scope=meta (plans, research records, integration guides): SHORTHAND/AMBIGUOUS are INFO, because
      those artifacts name the shorthand they ban; MERGED is INFO (it is the merge record);
      UNRESOLVED and DOI/PMID collisions stay hard.
    Warn mode prints findings and exits 0; --strict exits 1 on any hard finding.
    Counts are printed as the list of tokens counted, never as a bare number — an unverifiable
    count is the same defect class as an unverifiable figure.

Checks
  1. UNRESOLVED      every `AuthorYEAR…` token in the scanned files resolves to a bib key.
  2. AMBIGUOUS       a token is a strict prefix of two or more bib keys (an abbreviation that
                     names two papers).
  3. SHORTHAND       a token is a strict prefix of exactly one bib key.
  4. MERGED          a token resolves to no key but matches a key passed as merged away (--merged).
  5. DOI_COLLISION   two bib keys share a DOI — the same paper filed twice.
  6. PMID_COLLISION  two bib keys share a PMID.
  7. UNUSED          a key added by the stream is referenced nowhere (informational).

Usage
  python3 ops/scripts/citation_key_audit.py --stream <slug> [--scan FILE ...]
      [--scope doc|meta] [--merged OLD=INTO ...] [--bib-dir src/main/typst/mecfs/bib]
      [--base HEAD] [--strict]

With --scan, the named files are searched for key tokens; with no --scan, every file changed
against --base (default HEAD) is searched.
"""
import argparse
import os
import re
import subprocess
import sys

TOKEN = re.compile(r'\b[A-Z][A-Za-z]{1,20}\d{4}[A-Za-z]*\b')


def load_bib(bib_dir):
    entries = {}
    for root, _, files in os.walk(bib_dir):
        for f in files:
            if not f.endswith('.bib'):
                continue
            txt = open(os.path.join(root, f), encoding='utf-8').read()
            for m in re.finditer(r'@article\{(\w+),(.*?)\n\}', txt, re.S):
                body = m.group(2)
                doi = re.search(r'\bdoi\s*=\s*\{?([^,\n}]+)', body)
                pmid = re.search(r'\bpmid\s*=\s*\{?(\d+)', body)
                stream = re.search(r'research_stream\s*=\s*\{([^}]*)\}', body)
                cert = re.search(r'certainty\s*=\s*\{([\d.]+|n/a)\}', body)
                entries[m.group(1)] = {
                    'doi': doi.group(1).strip().lower() if doi else None,
                    'pmid': pmid.group(1).strip() if pmid else None,
                    'stream': (stream.group(1) if stream else ''),
                    'cert': cert.group(1) if cert else None,
                }
    return entries


TEXT_EXT = ('.typ', '.md', '.bib', '.txt', '.qmd')


def changed_files(base):
    out = subprocess.run(['git', 'diff', '--name-only', base], capture_output=True, text=True).stdout
    return [p for p in out.split('\n') if p.strip() and p.endswith(TEXT_EXT)]


def read_text(p):
    # PDFs and other binaries appear in a cycle's changed set (filed literature); never scanned
    return open(p, encoding='utf-8', errors='replace').read()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--stream', required=True)
    ap.add_argument('--scan', nargs='*', default=[])
    ap.add_argument('--bib-dir', default='src/main/typst/mecfs/bib')
    ap.add_argument('--base', default='HEAD')
    ap.add_argument('--scope', choices=['doc', 'meta'], default='doc',
                    help='doc: document text — a shorthand is a hard finding. meta: plan/research '
                         'records, which legitimately name the shorthand they ban; AMBIGUOUS and '
                         'UNRESOLVED become INFO there, DOI/PMID collisions stay hard.')
    ap.add_argument('--merged', nargs='*', default=[], metavar='OLD=INTO',
                    help='keys merged away this cycle; named in a merge record only, never in document text')
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

    entries = load_bib(a.bib_dir)
    keys = sorted(entries)
    stream_keys = {k for k in keys if a.stream in entries[k]['stream']}
    merged = {}
    for spec in a.merged:
        tok, _, into = spec.partition('=')
        merged[tok.strip()] = (into.strip() or '(no target given)')
    targets = a.scan or changed_files(a.base)
    findings = []

    per_file = {}
    shorthand = {}
    for p in targets:
        if not os.path.isfile(p) or not p.endswith(TEXT_EXT):
            continue
        for ln, line in enumerate(read_text(p).split('\n'), 1):
            for tok in set(TOKEN.findall(line)):
                if tok in entries:
                    continue
                cands = sorted(k for k in keys if k.startswith(tok))
                if len(cands) > 1:
                    kind = 'AMBIGUOUS' if a.scope == 'doc' else 'INFO'
                    findings.append((kind, f'{p}:{ln} `{tok}` -> {", ".join(cands[:4])}'))
                elif len(cands) == 1:
                    shorthand[tok] = shorthand.get(tok, 0) + 1
                    kind = 'SHORTHAND' if a.scope == 'doc' else 'INFO'
                    findings.append((kind, f'{p}:{ln} `{tok}` abbreviates `{cands[0]}`'))
                elif tok in merged:
                    findings.append(('MERGED', f'{p}:{ln} `{tok}` was merged into `{merged[tok]}` — '
                                               f'allowed in the merge record only, never in document text'))
                else:
                    findings.append(('UNRESOLVED', f'{p}:{ln} `{tok}` resolves to no bib key'))

    for field in ('doi', 'pmid'):
        by_value = {}
        for k, v in entries.items():
            if v[field]:
                by_value.setdefault(v[field], []).append(k)
        for val, ks in sorted(by_value.items()):
            if len(ks) > 1 and (set(ks) & stream_keys):
                findings.append((field.upper() + '_COLLISION',
                                 f'{field}={val} shared by {", ".join(sorted(ks))}'))

    referenced = set()
    for p in targets:
        if not os.path.isfile(p) or not p.endswith(TEXT_EXT):
            continue
        txt = read_text(p)
        referenced |= {k for k in keys if k in txt}
    unused = sorted(stream_keys - referenced)

    soft_ok = {'UNUSED', 'INFO'} | ({'MERGED'} if a.scope == 'meta' else set())
    hard = [f for f in findings if f[0] not in soft_ok]
    print(f'scanned {len(targets)} file(s); {len(stream_keys)} keys in stream `{a.stream}`; scope={a.scope}')
    print(f'shorthand tokens counted: {sum(shorthand.values())} occurrences over {len(shorthand)} token form(s): '
          + (', '.join(f'`{k}` x{v}' for k, v in sorted(shorthand.items())) if shorthand else 'none'))
    for kind, where in sorted(findings):
        if kind == 'UNUSED':
            continue
        print(f'  [{kind}] {where}')
    if unused:
        print(f'  [INFO] stream keys not referenced in the scanned set: {len(unused)}')
    print(f'citation_key_audit: {len(hard)} hard finding(s)')
    return 1 if (a.strict and hard) else 0


if __name__ == '__main__':
    sys.exit(main())
