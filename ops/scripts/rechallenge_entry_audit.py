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
  reaches them only if the full name appears verbatim in the clause
  ("5-HTP" has no space, so it is not in the phrase set either).
- Slash/hyphen compounds are single tokens ("CoQ10-analogue",
  "renal/oxalate/iron") and match nothing; partial names ("Coenzyme"
  alone) match nothing.
- A foreign name placed after the first "]" of the clause is invisible
  (the clause capture stops at "]").
- The phrase channel skips entry names contained in the audited entry's
  own name (the self-embed rule): a mention of "Vitamin C" inside the
  "Vitamin C + NAC" entry is invisible unless baselined. The reverse
  direction (a longer name containing the entry's name, e.g. "Vitamin
  C + NAC" inside the NAC entry) IS detectable since v28 and is governed
  by the entry's baseline.
- The casing-gated stopword suppresses an all-lowercase colliding token
  ("same", "iron") — a genuine lowercase mention of such an entry is
  therefore undetectable by design; the entry's own casing ("SAMe")
  is detected.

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
# Re-derived 2026-11-28 for the two-channel tokenizer (v22/v24): every
# allowed name below is an entry name verified as a legitimate comparative
# mention in that entry's clause text. Two blessing mechanisms:
# - compound-blessed (today's mention is invisible inside a slash/hyphen
#   compound, so the entry passes by invisibility; the baseline governs the
#   day someone writes the name bare — judged legitimate in advance here,
#   and worth re-verifying at that edit): SkQ1 "warfarin-interaction" ->
#   Warfarin; Vitamin C + NAC "renal/oxalate/iron screen" -> Iron.
# - load-bearing (the bare/lowercase token is live and flagged if removed):
#   Omega-3 "same as aspirin" -> Aspirin / NSAIDs; Niacin "NSAID/aspirin
#   safety screen" -> Aspirin / NSAIDs.
# Compound-swallowed census (2026-11-28): five sites total — the four above
# plus MitoQ "CoQ10-analogue" and SkQ1 "SkQ1/MitoQ", both already covered by
# their entries' baselines.
BASELINE = {
    "ALA": set(),
    "Coenzyme Q10": {"Warfarin"},
    "Creatine": set(),
    "D-Ribose": set(),
    "L-Carnitine": {"NAC", "Warfarin"},
    "MitoQ": {"CoQ10", "Warfarin"},
    "NAC": {"Vitamin C + NAC", "Vitamin C"},
    "NADH": {"CoQ10", "Coenzyme Q10", "NAC", "Warfarin"},
    "Niacin": {"Aspirin / NSAIDs"},
    "NMN / NR": {"Quercetin"},
    "Omega-3": {"Aspirin / NSAIDs"},
    "Pentoxifylline": set(),
    "Pregnenolone": {"LDN"},
    "Pyridostigmine": set(),
    "SkQ1": {"NMN", "MitoQ", "NMN / NR", "Warfarin"},
    "Vitamin C + NAC": {"NAC", "Iron"},
}

# Ordinary English words that exactly collide with an entry name once
# case-insensitive matching is on. Suppression applies ONLY to all-lowercase
# tokens (prose); the entry's own casing ("SAMe", "PEA", "GET") still canon-
# matches. Re-scan this set whenever a heading is added.
ORDINARY_WORDS = {"same", "iron", "zinc", "pacing", "get", "selenium", "pea"}
# (removed as inert: "claw", "mane" — the entries are "Devil's Claw"/"Lion's
# Mane"; bare Claw/Mane tokens are absorbed into the possessive compound and
# never canon-match, so suppressing them did nothing)

def entry_name(heading: str) -> str:
    # works for both "== Name (...)" and "=== Name (...)" heading levels
    h = re.sub(r"^=+\s*", "", heading).strip()
    return re.split(r"\s*\(", h)[0].strip().rstrip("/").strip()


ALIAS_BY_LOWER = {k.lower(): v for k, v in ALIASES.items() if v}

def canon(token: str, all_names: set) -> str | None:
    """Map a token to an entry name it exactly denotes (case-insensitive),
    through the alias map or direct name equality. None if no match."""
    t = token.strip().lower()
    if t in ALIAS_BY_LOWER:
        target = ALIAS_BY_LOWER[t]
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
        multiword = {n for n in all_names if " " in n and n != entry
                     and n not in entry}  # self-embed skipped; a LONGER name
        # containing the entry's name IS detectable (baselines govern it)
        for clause in clauses:
            low = clause.lower()
            for name in multiword:
                # whole-name equality only: a short baseline name must not
                # bless a longer name that merely contains it
                if name.lower() in low and not any(
                        name == a for a in allowed):
                    foreign.add(name)
            # bare tokens: no spaces (so multi-word prose is not absorbed)
            for tok in re.findall(r"\b([A-Za-z][A-Za-z0-9+/-]{1,40})\b", clause):
                # casing rule: an all-lowercase token colliding with an entry
                # name is ordinary prose ("same", "iron"); the entry's own
                # casing ("SAMe") is a real mention. Cased tokens are never
                # suppressed.
                if tok.islower() and tok.lower() in ORDINARY_WORDS:
                    continue
                name = canon(tok, all_names)
                if name is None or name == entry:
                    continue
                if name in allowed or tok in allowed:
                    continue
                foreign.add(name)  # canonical: NMN/NR reports once, not thrice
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
