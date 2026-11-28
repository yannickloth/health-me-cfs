#!/usr/bin/env python3
"""Rechallenge-token entry audit for the sec-12 pharmacodiagnostic compendium.

WHAT IT IS: a baseline regression tripwire on the sec-12 compendium's
Rechallenge clauses, plus a foreign-agent-name detector with a real
detection channel.

Failure mode context: a content-addressed string replace applied by
line-order instead of by entry landed one drug's rechallenge screen under
another drug's heading (batch v14 — four misplaced screens, caught by
manual audit).

WHAT IT CHECKS: two channels, both on the Rechallenge clauses of entries
whose name is in BASELINE:
1. bare entry-name tokens (exact, case-insensitive — lowercase
   mid-sentence mentions like "niacin" are captured and matched — through
   a small alias map: "CoQ10" resolves to the entry "Coenzyme Q10");
2. multi-word entry names checked as case-insensitive substrings of the
   clause ("Coenzyme Q10", "Aspirin / NSAIDs", "Vitamin C + NAC" — names
   that cannot survive space-free tokenisation).
Any hit outside that entry's baseline fails.

DETECTION BLIND SPOTS (verified empirically, 2026-11-28):
- Digit-initial entry names ("5-HTP") are never tokenised (the token
  regex requires an alphabetic first character); the phrase channel
  reaches them only if the full name appears verbatim in the clause.
- A foreign name placed after the first "]" of the clause is invisible
  (the clause capture stops at "]").

WHAT IT CANNOT DO (stated plainly — this is a tripwire, not placement
verification):
- It audits only entries that carry a baseline (16 of ~197 headings); the
  rest are counted as skipped.
- A relocated screen whose text names no foreign entry (or only agents in
  the target's baseline) passes. The v14 misplacements were of this kind;
  this guard would not have caught them.
- The baseline ratifies today's text: a foreign-name mention already
  present when the baseline was recorded is blessed.
- Detection runs only on `Rechallenge:*` and `Rechallenge detail:*` tokens
  at line level; prose-only rechallenge mentions are invisible.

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

# Common short names that resolve to a compendium entry's computed name.
ALIASES = {
    "CoQ10": "Coenzyme Q10",
    "MitoQ": "MitoQ",
    "NMN": "NMN / NR",
    "NR": "NMN / NR",
    "NMN/NR": "NMN / NR",
    "Celecoxib": "Celecoxib / Etoricoxib",
    "Etoricoxib": "Celecoxib / Etoricoxib",
    "Aspirin": "Aspirin / NSAIDs",
    "NSAIDs": "Aspirin / NSAIDs",
    "NADH": "NADH",
    "NAC": "NAC",
    # LDN has its own entry ("=== LDN (Low-Dose Naltrexone)"); the name
    # loop resolves it — no alias needed here.
    "LDN": None,
}

# Baseline: foreign entry-name tokens allowed in each entry's Rechallenge
# lines, audited 2026-11-28 against the current text (comparative references
# and sibling screens only). Keyed by entry_name()'s computed name.
# Entries removed as inert (the token they allowed never canon()-matches an
# entry name): Coenzyme Q10/"Warfarin", Omega-3/"Aspirin", NAC/"Vitamin" —
# none is an entry name, so the allowed-check was never reached.
BASELINE = {
    "ALA": set(),
    "Coenzyme Q10": {"Warfarin"},
    "Creatine": set(),
    "D-Ribose": set(),
    "L-Carnitine": {"NAC", "Warfarin"},
    "MitoQ": {"CoQ10", "Warfarin"},
    "NAC": {"Vitamin C + NAC", "Vitamin C"},
    "NADH": {"CoQ10", "Coenzyme Q10", "NAC", "Warfarin"},
    "Niacin": set(),
    "NMN / NR": {"Quercetin"},
    "Omega-3": set(),
    "Pentoxifylline": set(),
    "Pregnenolone": {"LDN"},
    "Pyridostigmine": set(),
    "SkQ1": {"NMN", "MitoQ", "NMN / NR"},
    "Vitamin C + NAC": {"NAC"},
}

# Ordinary English words that exactly collide with an entry name once
# case-insensitive matching is on. "same"/"SAMe" is the live instance.
ORDINARY_WORDS = {"same", "same."}

def entry_name(heading: str) -> str:
    # works for both "== Name (...)" and "=== Name (...)" heading levels
    h = re.sub(r"^=+\s*", "", heading).strip()
    return re.split(r"\s*\(", h)[0].strip().rstrip("/").strip()


def canon(token: str, all_names: set) -> str | None:
    """Map a token to an entry name it exactly denotes (case-insensitive),
    through the alias map or direct name equality. None if no match."""
    t = token.strip().lower()
    if token in ALIASES and ALIASES[token]:
        target = ALIASES[token]
        if target in all_names:
            return target
    for name in all_names:
        if t == name.lower():
            return name
    return None


def main() -> int:
    lines = COMPENDIUM.read_text().split("\n")
    all_names = {entry_name(l) for l in lines if l.startswith("=== ") or l.startswith("== ")}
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
        multiword = {n for n in all_names if " " in n and n != entry}
        for clause in clauses:
            low = clause.lower()
            for name in multiword:
                if name.lower() in low and not any(
                        name in a or a in name for a in allowed):
                    foreign.add(f'"{name}" (phrase)')
            # bare tokens: no spaces (so multi-word prose is not absorbed)
            for tok in re.findall(r"\b([A-Za-z][A-Za-z0-9+/-]{1,40})\b", clause):
                if tok.lower() in ORDINARY_WORDS:
                    continue  # e.g. "same" (English) vs "SAMe" (entry)
                name = canon(tok, all_names)
                if name is None or name == entry:
                    continue
                if name in allowed or tok in allowed:
                    continue
                foreign.add(f"{tok} (-> {name})")
        if foreign:
            findings.append(f"line {i}: entry '{entry}' rechallenge names: {sorted(foreign)}")
    if findings:
        print("RechallengeEntryAudit: FAIL")
        for f in findings:
            print("  " + f)
        return 1
    print(f"RechallengeEntryAudit: PASS ({audited} rechallenge lines audited, "
          f"{skipped} skipped — entries without a baseline; foreign-name "
          f"tripwire + baseline regression check, see docstring)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
