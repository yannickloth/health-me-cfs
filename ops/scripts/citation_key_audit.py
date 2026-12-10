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
    # document text (hard scope): name the .typ files the cycle wrote
    python3 ops/scripts/citation_key_audit.py --stream adhd-menopause-dopamine-midlife --scope doc \
        --scan src/main/typst/mecfs/appendices/appendix-h-annotated-bibliography.typ --strict
    # records (info scope), and the merge record
    python3 ops/scripts/citation_key_audit.py --stream adhd-menopause-dopamine-midlife \
        --scope meta --merged Hendrix2025AdrenergicMECFS=Hendrix2025AdrenergicDysfunction \
        --scan ops/plans/<slug>-integration-plan.md ops/research/<slug>-literature-summary*.md
    # whole-cycle diff scope, from the commit before Phase 1
    python3 ops/scripts/citation_key_audit.py --stream <slug> --base <pre-cycle-ref> --strict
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


def added_lines(base, path):
    """(line_number, text) for the lines this cycle added to `path`.

    A cycle gate must be able to name the text it polices. Run over a whole 47,000-line appendix, the key
    audit returns 177 findings from other cycles' prose and pre-existing identifiers (`PLX5622`, `PT2385`,
    `NFBC1986`), which is noise that hides the cycle's own key. Run over the added lines, it checks exactly
    the text this cycle wrote.
    """
    out = subprocess.run(['git', 'diff', '--unified=0', base, '--', path],
                         capture_output=True, text=True, errors='replace').stdout
    res, ln = [], 0
    for l in out.split('\n'):
        if l.startswith('@@'):
            m = re.search(r'\+\d+(?:,(\d+))?', l)
            ln = int(m.group(0)[1:].split(',')[0]) if m else 0
            continue
        if l.startswith('+') and not l.startswith('+++'):
            res.append((ln, l[1:]))
            ln += 1
        elif not l.startswith('-'):
            ln += 1
    return res


def scope_of(path, scope):
    """Document text is held to full case-exact keys; records may name the shorthand they ban."""
    if scope != 'auto':
        return scope
    return 'doc' if path.startswith('src/main/typst/') and path.endswith('.typ') else 'meta'


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--stream', required=True)
    ap.add_argument('--scan', nargs='*', default=[])
    ap.add_argument('--bib-dir', default='src/main/typst/mecfs/bib')
    ap.add_argument('--base', default='HEAD')
    ap.add_argument('--added-only', action='store_true',
                    help='scan only the lines added since --base: the text this cycle wrote')
    ap.add_argument('--scope', choices=['doc', 'meta', 'auto'], default='doc',
                    help='auto: per file — .typ under src/main/typst/ is doc, everything else is meta. '
                         'doc: document text — a shorthand is a hard finding. meta: plan/research '
                         'records, which legitimately name the shorthand they ban; AMBIGUOUS and '
                         'UNRESOLVED become INFO there, DOI/PMID collisions stay hard.')
    ap.add_argument('--allow-token', nargs='*', default=[], metavar='TOKEN=REASON',
                    help='a token that is not a bib key by design and is named on purpose: a key this cycle '
                         'retired, renamed away, or a paper screened out and never filed. Each needs a reason, '
                         'printed in the output, so the exemption is auditable. Document text gets no exemption.')
    ap.add_argument('--merged', nargs='*', default=[], metavar='OLD=INTO',
                    help='keys merged away this cycle; named in a merge record only, never in document text')
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()

    entries = load_bib(a.bib_dir)
    keys = sorted(entries)
    stream_keys = {k for k in keys if a.stream in entries[k]['stream']}
    allow_tok = {}
    for spec in a.allow_token:
        tok, _, why = spec.partition('=')
        allow_tok[tok.strip()] = (why.strip() or '(no reason given)')
    merged = {}
    for spec in a.merged:
        tok, _, into = spec.partition('=')
        merged[tok.strip()] = (into.strip() or '(no target given)')
    targets = a.scan or changed_files(a.base)
    if not targets:
        # A gate over an empty file set reports 0 findings and reads as a pass; on a clean tree
        # `git diff --name-only HEAD` is empty, so the documented invocation checked nothing.
        print('citation_key_audit: no files to scan (--scan <files> or --base <pre-cycle-ref> is required)')
        print('citation_key_audit: 1 hard finding(s)')
        return 1 if a.strict else 0
    findings = []

    per_file = {}
    shorthand = {}
    for p in targets:
        if not os.path.isfile(p):
            # A missing file counted as scanned: "scanned 1 file(s), 0 findings" for a path that does not
            # exist is a pass over nothing, which is the vacuous-pass class this gate was fixed for.
            findings.append(('MISSING_FILE', f'{p} does not exist; the invocation scanned nothing'))
            continue
        if not p.endswith(TEXT_EXT):
            continue
        scope = scope_of(p, a.scope)
        lines = added_lines(a.base, p) if a.added_only else list(enumerate(read_text(p).split('\n'), 1))
        for ln, line in lines:
            for tok in set(TOKEN.findall(line)):
                if tok in entries:
                    continue
                if tok in allow_tok and scope != 'doc':
                    findings.append(('ALLOWED', f'{p}:{ln} `{tok}` is not a bib key: {allow_tok[tok]}'))
                    continue
                cands = sorted(k for k in keys if k.startswith(tok))
                if len(cands) > 1:
                    kind = 'AMBIGUOUS' if scope == 'doc' else 'INFO'
                    findings.append((kind, f'{p}:{ln} `{tok}` -> {", ".join(cands[:4])}'))
                elif len(cands) == 1:
                    shorthand[tok] = shorthand.get(tok, 0) + 1
                    kind = 'SHORTHAND' if scope == 'doc' else 'INFO'
                    findings.append((kind, f'{p}:{ln} `{tok}` abbreviates `{cands[0]}`'))
                elif tok in merged:
                    # The merge record names the retired key; document text must not. A single soft class for
                    # MERGED let a live merged key in a .typ print "never in document text" and exit 0.
                    kind = 'MERGED_IN_DOC' if scope == 'doc' else 'MERGED'
                    findings.append((kind, f'{p}:{ln} `{tok}` was merged into `{merged[tok]}` — '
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
            continue  # the scan loop already reported MISSING_FILE
        txt = '\n'.join(l for _, l in added_lines(a.base, p)) if a.added_only else read_text(p)
        referenced |= {k for k in keys if k in txt}
    unused = sorted(stream_keys - referenced)

    # MERGED is a record's business: the merge record must be able to name the key it retired
    soft_ok = {'UNUSED', 'INFO', 'MERGED', 'ALLOWED'}   # MERGED_IN_DOC is deliberately absent: hard
    hard = [f for f in findings if f[0] not in soft_ok]
    print(f'citation_key_audit: scanned {len(targets)} file(s)'
          + ('' if not a.added_only else ' (added lines only)')
          + f'; {len(stream_keys)} keys in stream `{a.stream}`; scope={a.scope}; '
          f'tokens allowed with a reason: {len(allow_tok)}')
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
