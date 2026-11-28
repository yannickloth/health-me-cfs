#!/usr/bin/env python3
"""Rechallenge-token entry audit for the sec-12 pharmacodiagnostic compendium.

Failure mode this guards: a content-addressed string replace applied by
line-order instead of by entry, landing one drug's rechallenge screen under
another drug's heading (happened in batch v14 — four misplaced screens).

Check and TRUE COVERAGE: for every Rechallenge line under an entry whose name
is in BASELINE, collect the OTHER entry names mentioned in that line; any
foreign name outside the entry's baseline fails. This is a BASELINE REGRESSION
TRIPWIRE, not placement verification:

- it only audits entries that carry a baseline (16 of ~197 headings; the
  rest are counted as skipped);
- it only catches foreign-name mentions in Rechallenge clauses, not screen
  placement per se;
- a misplaced screen naming an agent already in the target's baseline passes;
- the baseline ratifies today's text: a misplacement already present when the
  baseline was recorded is blessed.

Matching is EXACT-NAME (a foreign token must equal an entry's computed
name, case-insensitive): tokens merely CONTAINING an entry name inside a
longer phrase (e.g. "CoQ10 and NAC") do not match unless the entry's
baseline allows them — a narrowing vs the earlier substring form. On the
audited corpus both forms return identical results.

The PASS line reports audited and skipped counts separately — read it as
"16 audited, 179 skipped", not "195 verified".

Known hole (documented, not fixed): `== `-level and `=== `-level headings are
both resolved, but a heading whose computed name differs from the BASELINE key
silently has no baseline (e.g. "Coenzyme Q10" vs "CoQ10" — fixed by keying the
baseline on the computed name).

Run from repo root:  python3 ops/scripts/rechallenge_entry_audit.py
Exit 1 on any unexpected foreign-name mention.
"""
import re
import sys
from pathlib import Path

COMPENDIUM = Path(
    "src/main/typst/mecfs/part3-treatment/ch25-mechanistic-cascade-tracing/"
    "sec-12-medication-reference-drug-indexed-pharmacodiagnostic-compendium/"
    "sec-12-medication-reference-drug-indexed-pharmacodiagnostic-compendium.typ"
)

# Baseline: foreign entry names allowed in each entry's Rechallenge lines,
# as audited 2026-11-27 (comparative references and sibling screens only).
# Keyed by the name entry_name() computes from the heading.
BASELINE = {
    "ALA": set(),
    "Coenzyme Q10": {"Zhou2005CoQ10Warfarin", "Warfarin",
                     "Acceptable after the warfarin screen"},
    "Creatine": set(),
    "D-Ribose": set(),
    "L-Carnitine": {"NAC", "NAC pre-treatment"},
    "MitoQ": set(),
    "NAC": {"Vitamin C + NAC entry"},
    "NADH": {"CoQ10", "NAC", "CoQ10 and NAC"},
    "Niacin": set(),
    "NMN / NR": {"CD38"},
    "Omega-3": {"Stop before surgery (same as aspirin",
                "The eicosanoid balance probe is obtained"},
    "Pentoxifylline": set(),
    "Pregnenolone": {"LDN", "LDN tests TRPM3", "LDN + pregnenolone"},
    "Pyridostigmine": set(),
    "SkQ1": {"NMN/NR (MitoQ", "SkQ1/MitoQ"},
    "Vitamin C + NAC": {"NAC",
                        "Acceptable after the renal/oxalate/iron"},
}

def entry_name(heading: str) -> str:
    h = heading[4:].strip()
    return re.split(r"\s*\(", h)[0].strip().rstrip("/").strip()

def main() -> int:
    lines = COMPENDIUM.read_text().split("\n")
    entry = "?"
    findings = []
    audited = 0
    skipped = 0
    for i, line in enumerate(lines, 1):
        if line.startswith("=== ") or line.startswith("== "):
            entry = entry_name(line)
            continue
        clauses = re.findall(r"Rechallenge(?: detail)?:\*\s*([^]]*)", line)
        if not clauses:
            continue
        if entry not in BASELINE:
            skipped += 1
            continue
        audited += 1
        allowed = BASELINE[entry]
        foreign = set()
        for clause in clauses:
            tokens = set(re.findall(r"\b([A-Z][A-Za-z0-9 /+()-]{2,40})\b", clause))
            for t in tokens:
                t = t.strip()
                if t in allowed or any(a in t for a in allowed):
                    continue
                tl = t.lower()
                if any(other != entry and tl == other.lower()
                       for other in ALL_NAMES - {entry}):
                    foreign.add(t)
        if foreign:
            findings.append(f"line {i}: entry '{entry}' rechallenge names: {sorted(foreign)}")
    if findings:
        print("RechallengeEntryAudit: FAIL")
        for f in findings:
            print("  " + f)
        return 1
    print(f"RechallengeEntryAudit: PASS ({audited} rechallenge lines audited, "
          f"{skipped} skipped — entries without a baseline; baseline regression "
          f"tripwire only, see docstring)")
    return 0

ALL_NAMES = set()

def _load_names():
    for line in COMPENDIUM.read_text().split("\n"):
        if line.startswith("=== ") or line.startswith("== "):
            ALL_NAMES.add(entry_name(line))

if __name__ == "__main__":
    _load_names()
    sys.exit(main())
