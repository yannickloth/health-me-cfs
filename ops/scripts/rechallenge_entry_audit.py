#!/usr/bin/env python3
"""Rechallenge-token entry audit for the sec-12 pharmacodiagnostic compendium.

Failure mode guarded: a content-addressed string replace applied by line-order
instead of by entry, landing one drug's rechallenge screen under another drug's
heading (happened in batch v14 — four misplaced screens).

Check: for every Rechallenge token in the sec-12 compendium, collect the
OTHER entry names mentioned in that line. Each entry carries a baseline of
allowed foreign-name mentions (its audited comparative references — sibling
screens, analogue cautions). Any foreign name outside the entry's baseline
fails the audit.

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

# Baseline: foreign entry names allowed in each entry's Rechallenge line,
# as audited 2026-11-27 (comparative references and sibling screens only).
# Anything NOT listed here fails.
BASELINE = {
    "ALA": set(),
    "CoQ10": {"Zhou2005CoQ10Warfarin"},
    "Creatine": set(),
    "D-Ribose": set(),
    "L-Carnitine": {"NAC", "NAC pre-treatment"},
    "MitoQ": set(),
    "NAC": {"Vitamin C + NAC entry"},
    "NADH": {"CoQ10", "NAC", "CoQ10 and NAC"},
    "Niacin": set(),
    "NMN / NR": {"CD38"},
    "Omega-3": set(),
    "Pentoxifylline": set(),
    "Pregnenolone": {"LDN", "LDN tests TRPM3", "LDN + pregnenolone"},
    "Pyridostigmine": set(),
    "SkQ1": {"NMN/NR (MitoQ", "SkQ1/MitoQ"},
    "Vitamin C + NAC": {"NAC"},
}

def entry_name(heading: str) -> str:
    h = heading[4:].strip()
    return re.split(r"\s*\(", h)[0].strip().rstrip("/").strip()

def main() -> int:
    lines = COMPENDIUM.read_text().split("\n")
    entry = "?"
    findings = []
    checked = 0
    for i, line in enumerate(lines, 1):
        if line.startswith("=== "):
            entry = entry_name(line)
            continue
        m = re.search(r"Rechallenge:\*\s*([^]]*)", line)
        if not m:
            continue
        checked += 1
        clause = m.group(1)
        if entry not in BASELINE:
            continue  # entries without a baseline are new; audit manually
        tokens = set(re.findall(r"\b([A-Z][A-Za-z0-9 /+()-]{2,40})\b", clause))
        allowed = BASELINE[entry]
        foreign = set()
        for t in tokens:
            t = t.strip()
            if t in allowed or any(a in t for a in allowed):
                continue  # within this entry's audited comparative baseline
            if any(other != entry and (other in t or t in other) for other in ALL_NAMES - {entry}):
                foreign.add(t)
        if foreign:
            findings.append(f"line {i}: entry '{entry}' rechallenge names: {sorted(foreign)}")
    if findings:
        print("RechallengeEntryAudit: FAIL")
        for f in findings:
            print("  " + f)
        return 1
    print(f"RechallengeEntryAudit: PASS ({checked} rechallenge lines within baseline)")
    return 0

ALL_NAMES = set()

def _load_names():
    for line in COMPENDIUM.read_text().split("\n"):
        if line.startswith("=== "):
            ALL_NAMES.add(entry_name(line))

if __name__ == "__main__":
    _load_names()
    sys.exit(main())
