# Session prompt — naik2026-ldn-postcovid-rct residual adoption (6 patient-safety rows)

You are adopting six **patient-safety-class** open findings from the completed
`naik2026-ldn-postcovid-rct` cycle (Naik 2026 LDN null-RCT integration,
Phase 11 residuals, 2026-10-27). These concern low-dose naltrexone (LDN)
guidance a patient or GP could act on. Priority: high — this is the
patient-safety class.

## Input evidence

`ops/research/debt-ledger-recovered-f472b844.md` — section "Open findings —
naik2026-ldn-postcovid-rct (Phase 11 residuals, 2026-10-27)". Rows:

1. General opioid-analgesic contraindication for LDN is missing — LDN blocks
   opioid receptors; patients on opioids (tramadol, codeine, oxycodone,
   tapentadol, buprenorphine) risk loss of analgesia or precipitated withdrawal
2. Direct stop-and-avoid directive at ch24 line 90 — "stop LDN immediately" /
   "permanently avoid all opioid-modulating drugs" — without prescriber
   involvement or taper framing
3. Lithium listed as an Nrf2-activator action without safety caveat (narrow
   therapeutic index, blood monitoring required)
4. 6 mg LDN dosing in ch30 differential analysis vs 4.5 mg max clinical dose in
   ch24 — inconsistent ceiling, no citation for 6 mg
5. Blanket "LDN can be tried even in severe patients" — uncited, undermined by
   paradoxical-reactor worsening
6. Dosing/titration instructions in ch30 differential analysis lack a
   clinician-supervision caveat

## Protocol

1. Read current text at each site first. The contraindication-ladder
   (`ch25 sec-05 subsubsec-06-contraindication-ladder`) and the sec-12 LDN
   entry were reworked by later cycles — a row may be covered already
   (the ladder has an "LDN dysphoria → all μ-opioid-modulating drugs" row;
   judge whether that covers row 1's analgesia-loss/withdrawal mechanism or
   whether ch24 still needs its own clause).
2. Fix on merits. The house pattern for patient-safety guidance is the
   per-agent screen block (model: the Celecoxib/Etoricoxib five-screen entry
   at `sec-12:502`, and the D-ribose screen at `:754`) — named
   contraindication, named decision owner, named monitoring.
3. Row 4 needs a source decision: find the 6 mg basis ( Naik 2026 protocol
   dose? another trial?) and either harmonize to 4.5 mg or state both doses
   with their evidence — do not silently pick one.
4. Row 3: lithium's Nrf2 claim needs its context (which section, what
   mechanism claim) — add the monitoring caveat; if the claim itself is
   speculative, mark it so.

## Gates

typst compile 0/0; `nix build` PASS; `nix flake check` ALL PASSED;
`java --source 25 ops/scripts/honesty_lint.java <changed files>` adjudicated inline;
`java --source 25 ops/scripts/rechallenge_entry_audit.java` PASS.

## Discipline

Explicit-path staging; no `git add -A`; no reset/amend. ASD-STE100 prose in
replies. The ch24/ch30 LDN content belongs to the LDN-focused cycles — you are
correcting safety guidance, not rewriting their narratives.

## Report

Append `## Residual adoption report` to
`ops/plans/naik2026-ldn-postcovid-rct-integration-plan.md`: all 6 rows with
verdicts, gate outputs, commit hash. Terminate when all 6 have verdicts and
gates pass.
