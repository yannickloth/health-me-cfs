# Session prompt — cell-tissue-enrichment-li2023-atac residual adoption (10 ledger rows)

You are adopting the open findings of the completed
`cell-tissue-enrichment-li2023-atac` cycle (Phase 11 residuals, 2026-10-12,
plus three 2026-10-18 rows surfaced by the handgrip cycle). The ledger was
abolished; the house rule: **fix on merits or justify with a specific reason —
"pre-existing" is not a reason.**

## Input evidence

`ops/research/debt-ledger-recovered-f472b844.md` — section "Open findings —
cell-tissue-enrichment-li2023-atac (Phase 11 residuals, 2026-10-12)". Rows
verbatim:

1. citation-fidelity — Rare-variant→synaptic claim cited to `@Birch2025rare`
   (should be `@Snyder2025rareBrain`) — file:
   `ch14/.../subsec-18-.../achievements/ach-maccallini-meta-gwas-brain-first-genetic.typ`
2. citation-fidelity — eMSN "most specific hit" attributed to
   `@Maccallini2026metaGWAS` (bib places eMSN in an unpublished HBA/Duncan
   analysis) — ch09 subsec-01 achievement; registry row 81
3. numeric — Tryptophan/kynurenine flux figures 95% vs "up to 90%" vs 99%
   internally inconsistent — ch09 subsec-01 (`obs` tryptophan block)
4. bibliography — duplicate bib entries for Walitt 2024 (`walitt2024deep`,
   `Walitt2024NIH`) — `bib/modeling.bib`, `bib/neuroinflammation.bib`
5. numeric — Aregawi group sizes n=16/34/40 vs correlation N 63/38 — ch09
   subsec-01
6. factual — Buspirone characterised as dopamine-D2 blocker (it is a 5-HT1A
   partial agonist) — ch09 subsec-01 `obs:dopamine`
7. factual — Solriamfetol (dual DA/NE) cited as dopaminergic-specific support
   — ch09 `syn:vmat2-dopaminergic-convergence`
8. style/scope — ch42 deconditioning paragraph uses loaded framing and
   appeal-to-authority ("deconditioning myth", "pioneer of invasive CPET",
   "leading long COVID researcher"); editorial's long-COVID scope slid onto
   ME/CFS (found by the 2026-10-18 handgrip cycle)
9. logic — `@clf:central-fatigability` (ch03) states central drive failure
   "rather than peripheral muscle exhaustion" — a false dichotomy the cited
   study does not support (verify against `@Bedard2026centralFatigability`)
10. hygiene — `ch25/sec-09/subsec-02-the-noradrenergic-selectivity-node`
    line 41 writes an `ops/integration-guides/...` pipeline path into the
    published document

## Protocol

1. Read the current text at each site first — later cycles (wasf3-brain-
   metabolism 11b, R14–R27) reworked ch09 subsec-01 and ch03; a row may be
   fixed already → verdict FIXED-BY-LATER-BATCH (cite the commit via
   `git log -L`).
2. Fix on merits: correct the citation key (verify it exists in
   `bib/*.bib` case-exact), reconcile the numbers to the source (verify
   against the paper — PDFs under `Literature/`), fix the factual errors,
   deduplicate the bib entries (keep the cited key; merge notes; run
   `nix flake check` — the bib-integrity audit gates duplicates).
3. Row 8 is a content rewrite of another cycle's committed narrative —
   rewrite per the recorded close condition ("myth" → "hypothesis",
   credentials removed, population/evidence-type stated), keeping the
   paragraph's legitimate point.
4. Row 9: reword per the close condition and verify against
   `@Bedard2026centralFatigability`'s actual findings.
5. Row 10: replace the pipeline path with the recorded sentence.

## Gates

- typst compile 0 errors / 0 warnings; `nix build` PASS
- `nix flake check` → ALL CHECKS PASSED (green today — includes the
  bib-integrity duplicate audit that row 4 touches)
- `java --source 25 ops/scripts/honesty_lint.java <changed files>` → adjudicate new
  findings inline

## Discipline

Explicit-path staging only; no `git add -A`; no reset/amend. Never edit
`*Full Citation:*` verbatim title text. Prose replies in ASD-STE100.

## Report

Append `## Residual adoption report` to
`ops/plans/cell-tissue-enrichment-li2023-atac-integration-plan.md`: all 10
rows with verdicts (FIXED / JUSTIFIED-reason / FIXED-BY-LATER-BATCH + commit),
gate outputs, commit hash. Terminate when all 10 have verdicts and gates pass.
