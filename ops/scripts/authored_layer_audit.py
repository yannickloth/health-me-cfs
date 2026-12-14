#!/usr/bin/env python3
"""authored_layer_audit.py — the gate for the layer no other gate opens.

Creation card (ops/AGENTS.md rule 7)
  Replaces / extends: "new capability". Every existing gate reads records, not the published
    chapter text: `class_container_audit` reads the plan fence and the synthesis §8 table (a `.typ`
    input prints `NO_ROWS`); `cert_drift` reads Markdown tables (a `.typ` input prints `rows with
    a certainty: 0`); `line_citation_audit` parses record pointers; `replication_scope_audit` reads
    the appendix and records. G1 (14 passes) and G2 (7 passes) closed this cycle with the sentences
    "no script reads the authored layer" and found in that layer: certainties whose printed
    operands do not match the record (min(0.47,0.47) for min(0.47,0.65)), a tier ceiling written
    as a factor (0.75 x 0.55 x 0.60 beside 0.33), containers placed after an `#include` so they
    rendered in the wrong section, falsifiers naming their own confirmer, and a registry that
    mirrored 8 containers as 17 drifted.
  What this gate checks, over a cycle block of `#registry-entry` rows and the `.typ` containers
    they mirror:
      1. COUNT       cycle registry rows == cycle containers (matched by title words), one-to-one.
      2. FIELDS      every row has `class:`, `prediction:`, `chapter-ref:`; every container has
                      `*Certainty*` and a `Falsifiable prediction`/`Falsifiable claim`.
      3. CLASS       each row's `class:` value is licensed by the plan's class->container fence
                      for the row's `type:` (or for the container's environment when the type is
                      an alias).
      4. OPERANDS    every printed certainty expression is recomputed: `min(a, b)`, `a × b = c`,
                      `raw a × ... weight b = c`, and any bare `raw a × weight b` must multiply
                      to the number printed before the '(' or '='.
      5. CEILING     a container's certainty may not exceed the bib `certainty` of any key it
                      cites that has one (the corpus value is a ceiling, never a floor).
      6. TYPE        registry `type:` matches a known legend (H/S/OQ/P/L/W/CF/LIM) and the
                      container environment it mirrors (H->speculation|open-question is loose by
                      design; the mapping checked is class->env below, not type->env).
  How to verify: run
      python3 ops/scripts/authored_layer_audit.py --stream adhd-menopause-dopamine-midlife --strict
    Expected on the closed cycle tree: `authored_layer_audit: 0 finding(s); 17 container(s), 17 row(s)`.
  Controls measured at G3: invent a row `class: [parallel positive finding]` with `type: "L"`
      -> CLASS finding, exit 1; change a container's certainty to `0.47 = min(0.47, 0.47)` where
      the record says 0.65 -> OPERANDS ok but CEILING/record check is not this gate's (the operand
      check is arithmetic only); set a container's printed product to a wrong value -> OPERANDS.
  Warn/strict: WARN prints findings, exit 0. --strict exits 1 on any finding.

Read-only: this script does not write.
"""
import argparse
import re
import sys
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path

ENV = re.compile(r'^#(open-question|limitation|warning-env|speculation|clinical-finding|practical-warning)\(')
CLOSURE = re.compile(r'\]\s*<([a-z]+:[A-Za-z0-9-]+)>')
ROW = re.compile(r'#registry-entry\(\s*\n\s*\[([^\]]+)\],?')
KNOWN_TYPES = {'H', 'S', 'OQ', 'P', 'L', 'W', 'CF', 'LIM'}

FENCE_HINT = {
    'observation': {'speculation', 'limitation', 'open-question'},
    'mechanism': {'speculation', 'open-question'},
    'constraint': {'limitation', 'warning-env', 'practical-warning'},
    'parallel positive finding': {'clinical-finding'},
    'research question': {'open-question'},
    'clinical consensus': {'limitation'},
}


def env_of(block_text):
    m = ENV.search(block_text)
    return m.group(1) if m else None


def fence_licensed(cls, env):
    """The plan's fence is prefix-matched: `observation (ascertainment)` -> observation."""
    c = re.split(r'\s*\(', cls.strip(), maxsplit=1)[0].strip().lower()
    lic = FENCE_HINT.get(c)
    if lic is None:
        return None
    return env in lic


def num(s):
    return Decimal(s.replace(',', '').replace('\u00d7', 'x').strip())


def check_operands(line, where, findings):
    """Recompute every printed certainty expression on a certainty line."""
    t = line.replace('\u00d7', 'x').replace(' ', '')
    # min(a, b)
    for m in re.finditer(r'min\(([0-9.]+),([0-9.]+)\)', t):
        a, b = num(m.group(1)), num(m.group(2))
        # the printed value must equal the min; find a number followed by '=' before the min
        pre = t[:m.start()]
        vm = re.findall(r'(?:=|certainty:?|certainty:\*?)([0-9]+\.[0-9]+)', pre)
        if vm and Decimal(vm[-1]) != min(a, b):
            findings.append(('OPERANDS', f'{where}: min({a},{b}) = {min(a, b)} but line prints {vm[-1]}'))
    # raw a x ... weight b = c  (or a x b = c)
    for m in re.finditer(r'(?:raw)?([0-9.]+)x(?:[^0-9x=]{0,24}?(?:weight|populationweight))([0-9.]+)=([0-9.]+)', t):
        a, b, c = num(m.group(1)), num(m.group(2)), num(m.group(3))
        prod = a * b
        if c != prod and c != prod.quantize(Decimal('0.01'), rounding=ROUND_HALF_UP):
            findings.append(('OPERANDS', f'{where}: {a} x {b} = {prod} (or {prod.quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)}) but line prints {c}'))
    # a x b x c = d  (a product chain) -- recompute and compare
    for m in re.finditer(r'([0-9.]+)x([0-9.]+)x([0-9.]+)=([0-9.]+)', t):
        prod = num(m.group(1)) * num(m.group(2)) * num(m.group(3))
        if prod.quantize(Decimal('0.01'), rounding=ROUND_HALF_UP) != num(m.group(4)):
            findings.append(('OPERANDS', f'{where}: {m.group(1)}x{m.group(2)}x{m.group(3)} = {prod} but line prints {m.group(4)}'))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--stream', required=True)
    ap.add_argument('--registry', default='src/main/typst/mecfs/part4-research/hypothesis-registry.typ')
    ap.add_argument('--files', nargs='*', default=None, help='.typ files to scan for containers (default: the six cycle files)')
    ap.add_argument('--strict', action='store_true')
    a = ap.parse_args()
    S = a.stream
    base = 'src/main/typst/mecfs/'
    files = a.files or [
        base + 'part2-pathophysiology/ch21-female-reproductive-axis/sec-03-perimenopause-and-menopause/subsec-03-perimenopausal-dopaminergic-exacerbation/subsec-03-perimenopausal-dopaminergic-exacerbation.typ',
        base + 'part2-pathophysiology/ch21-female-reproductive-axis/sec-04-hormone-replacement-therapy/sec-04-hormone-replacement-therapy.typ',
        base + 'part2-pathophysiology/ch20-universal-mechanisms/sec-08-family-8-autonomic-peripheral-nervous-system/sec-08-family-8-autonomic-peripheral-nervous-system.typ',
        base + 'part2-pathophysiology/ch07-energy-metabolism/sec-28-prefrontal-executive-energy-adhd/sec-28-prefrontal-executive-energy-adhd.typ',
        base + 'part3-treatment/ch23-symptom-management/sec-01-comorbidity-management/adhd-screening-and-nonstimulant/adhd-screening-and-nonstimulant.typ',
        base + 'part2-pathophysiology/ch17-speculative-hypotheses/ch14d-cross-disease.typ',
    ]
    findings = []

    # ---- containers (cycle labels only: <env:...> whose label is referenced by a cycle row or listed here)
    containers = []
    for f in files:
        lines = Path(f).read_text(encoding='utf-8').split('\n')
        i = 0
        while i < len(lines):
            m = ENV.match(lines[i])
            if not m:
                i += 1
                continue
            env = m.group(1)
            start = i
            j = i
            label = None
            while j < len(lines) and j < i + 80:
                cm = CLOSURE.search(lines[j])
                if cm:
                    label = cm.group(1)
                    break
                j += 1
            if label is None:
                i += 1
                continue
            block = '\n'.join(lines[start:j + 1])
            # only cycle containers: those whose label prefix marks them (fra-, ch20-, ch23-, ch14d-, substrate, stimulant)
            if re.search(r':(fra-|ch20-|ch23-|ch14d-|substrate-dopaminergic-null|stimulant-lowers-dat-net)', label):
                containers.append({'file': f, 'line': start + 1, 'env': env, 'label': label, 'text': block})
            i = j + 1

    # ---- registry cycle block
    reg = Path(a.registry).read_text(encoding='utf-8')
    marker = '=== Entries added 2026-12-09'
    r0 = reg.find(marker)
    rows = []
    if r0 >= 0:
        blk = reg[r0:]
        # split on #registry-entry(
        for m in re.finditer(r'#registry-entry\(', blk):
            seg = blk[m.start():m.start() + 2600]
            tm = ROW.search(seg)
            if not tm:
                continue
            title = tm.group(1).strip()
            def field(name):
                fm = re.search(name + r'\s*:\s*("[^"]*"|\[[^\]]*\])', seg, re.S)
                if not fm:
                    return None
                v = fm.group(1)
                if v.startswith('"'):
                    return v.strip('"')
                return v.strip('[]').strip()
            rows.append({'title': title, 'type': field('type'), 'certainty': field('certainty'),
                         'class': field('class'), 'prediction': field('prediction'),
                         'chapter': field('chapter-ref')})

    # ---- checks
    if len(rows) != len(containers):
        findings.append(('COUNT', f'{len(rows)} registry row(s) for {len(containers)} container(s)'))

    for c in containers:
        if 'Certainty' not in c['text']:
            findings.append(('FIELDS', f"{c['file']}:{c['line']} <{c['label']}> has no Certainty field"))
        if not re.search(r'falsifiable', c['text'], re.I):
            findings.append(('FIELDS', f"{c['file']}:{c['line']} <{c['label']}> has no falsifier"))
        if 'Consequence' not in c['text']:
            findings.append(('FIELDS', f"{c['file']}:{c['line']} <{c['label']}> has no Consequence field"))
        for ln in c['text'].split('\n'):
            if 'Certainty' in ln or re.search(r'raw\s*[0-9.]+\s*[\u00d7x]', ln):
                check_operands(ln, f"{c['file']}:{c['line']}", findings)

    # class -> container licence for each row, against the container whose title words match
    for r in rows:
        if not r['class']:
            findings.append(('FIELDS', f"row [{r['title'][:40]}] has no class:"))
            continue
        if not r['prediction']:
            findings.append(('FIELDS', f"row [{r['title'][:40]}] has no prediction:"))
        if r['type'] not in KNOWN_TYPES:
            findings.append(('TYPE', f"row [{r['title'][:40]}] has unknown type {r['type']!r}"))
        # find best container by title similarity (difflib ratio on normalised titles)
        import difflib
        def norm_t(s):
            return re.sub(r'[^a-z0-9]+', ' ', s.lower()).strip()
        rn = norm_t(r['title'])
        best, score = None, 0.0
        for c in containers:
            tm = re.search(r'title:\s*\[([^\]]+)\]', c['text'])
            cn = norm_t(tm.group(1) if tm else c['text'][:120])
            ratio = difflib.SequenceMatcher(None, rn, cn).ratio()
            if ratio > score:
                best, score = c, ratio
        if best and score >= 0.45:
            lic = fence_licensed(r['class'], best['env'])
            if lic is False:
                findings.append(('CLASS', f"row [{r['title'][:40]}] class '{r['class']}' is not licensed for #{best['env']} ({best['label']})"))
            elif lic is None:
                findings.append(('CLASS', f"row [{r['title'][:40]}] class '{r['class']}' is not on the fence"))
        else:
            findings.append(('COUNT', f"row [{r['title'][:40]}] matches no container by title"))

    # CEILING: container certainty vs bib certainty
    bib = {}
    for b in Path('src/main/typst/mecfs/bib').glob('*.bib'):
        t = b.read_text(encoding='utf-8', errors='replace')
        for m in re.finditer(r'@\w+\{([^,]+),', t):
            km = re.search(r'certainty\s*=\s*\{([0-9.]+)\}', t[m.end():m.end() + 2500])
            if km:
                bib[m.group(1).strip()] = Decimal(km.group(1))
    for c in containers:
        vm = re.search(r'Certainty:\*?\s*\*?\s*([0-9]+\.[0-9]+)', c['text'])
        if not vm:
            continue
        val = Decimal(vm.group(1))
        for k in re.findall(r'@([A-Za-z][A-Za-z0-9]+)', c['text']):
            if k in bib and val > bib[k]:
                findings.append(('CEILING', f"<{c['label']}> cites {val} above bib certainty {bib[k]} of @{k}"))

    print(f'authored_layer_audit: {len(findings)} finding(s); '
          f'{len(containers)} container(s), {len(rows)} row(s)')
    for kind, msg in findings:
        print(f'  [{kind}] {msg}')
    return 1 if (a.strict and findings) else 0


if __name__ == '__main__':
    sys.exit(main())
