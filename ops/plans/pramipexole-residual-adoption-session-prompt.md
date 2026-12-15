# Session prompt — pramipexole-mecfs residual adoption (20 ledger rows)

You are adopting the adjudicated-but-unfixed review findings of the completed
`pramipexole-mecfs` integration cycle. Its pipeline finished under an older
stop-rule ("zero HIGH/CRITICAL; LOW/MEDIUM routed to a debt ledger"). That
ledger was abolished; the house rule is now: **every finding is fixed in-batch
or justified with a specific reason — provenance is not an adjudication, and
no third state exists.**

## Input evidence (read first, verbatim rows)

- `ops/research/debt-ledger-recovered-f472b844.md` — sections:
  - "Open findings — pramipexole-mecfs (Phase 7 + 10 residuals, 2026-11-21/22)" — 5 rows
  - "Open findings — pramipexole-mecfs (Phase 11b residuals, 2026-11-23)" — 5 rows
  - "Open findings — pramipexole-mecfs (Phase 11b pass 2 residuals, 2026-11-24)" — 10 rows
- Full pass-2 review archive: `tmp/review-adversarial-pramipexole-mecfs-pass2-2026-11-24.md` (517 lines; verify it still exists, else recover via `git log`/session store as that cycle did)
- The cycle's own plan: `ops/plans/pramipexole-mecfs-integration-plan.md` (its Phase Ledger says all phases RAN; its 11b stopped at "zero HIGH/CRITICAL" — that is why you exist)

## Protocol

1. For each of the 20 rows: **read the current text at the named site first.**
   Some rows are already fixed — the wasf3-brain-metabolism session's 2026-11-27/28
   batches (v12–v28) reworked ch25 sec-12 and sec-10 subsec-14/subsec-12
   heavily (e.g. the "reliably causes nausea … most specific diagnostic
   finding" line at subsec-14:293 was already softened to "tightest readout").
   A row whose defect no longer exists → verdict FIXED-BY-LATER-BATCH (cite
   the commit).
2. A row whose defect still exists → **fix on merits**: correct the claim,
   add the citation (verify the key in `bib/*.bib` first), add the hedge, or
   add the missing artifact (registry row, glossary entry, Consequence field).
3. Only an absolute that is a deliberate safety restriction or a
   falsifiable-prediction form may be JUSTIFIED — with the specific reason
   written down. "Pre-existing" is not a reason.
4. Rows that add missing artifacts (e.g. "No registry entry for
   ICD/DAWS/impulse control", "spec:da-atp-double-hit has no registry anchor"):
   create the artifact properly (registry row with all fields; registry anchor
   label adopted by all three citing entries), not a stub.
5. Cross-check rows against each other — several name the same sites
   (Tadori qualifier, ch09 neurotransmitter table, sec-14:77–84 table).

## Gates (all must pass before you report done)

- `nix develop --command typst compile --root . --font-path "$TYPST_FONT_PATHS" src/main/typst/mecfs/loth2026-mecfs.typ` → 0 errors, 0 warnings
- `nix build` → PASS
- `nix flake check` → ALL CHECKS PASSED (it is currently green — keep it green)
- `java --source 25 ops/scripts/rechallenge_entry_audit.java` → PASS
- `bash ops/scripts/rechallenge_detection_battery.sh` → 16/16

## Discipline

- Stage by explicit path only; never `git add -A`; never reset/amend.
- `hypothesis-registry.typ` and `appendices/appendix-h-annotated-bibliography.typ`
  are fully committed as of `c22e7b15` — normal staging is safe now.
- One commit for the adoption (or a few logical ones); message lists each row
  → verdict (FIXED / JUSTIFIED-reason / ALREADY-FIXED-by-commit).
- Prose replies in ASD-STE100 (short sentences, active voice).
- Content conventions in force: the sec-10 and sec-12 reading rules
  (consistency-not-confirmation, arrow grammar, risk-token/screen precedence),
  the five-screen celecoxib pattern at `sec-12:502` as the model for
  safety-screen blocks, and the per-agent screen pattern in the compendium.

## Report

Append a `## Residual adoption report` section to
`ops/plans/pramipexole-mecfs-integration-plan.md`: a table of all 20 rows with
verdicts, the gate outputs, and the commit hash(es). Terminate only when all
20 rows have verdicts and every gate is green.
