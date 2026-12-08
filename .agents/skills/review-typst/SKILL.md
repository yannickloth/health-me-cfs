---
name: review-typst
description: Use this skill to perform iterative adversarial review-fix-build rounds on Typst files until convergence to zero findings or max rounds. Use when reviewing Typst chapters, sections, or any .typ file for scientific rigor, citation accuracy, notation consistency, and writing quality.
---

Iterative adversarial review-fix-build loop on Typst files until convergence (zero findings) or max rounds.

**Scope**: $ARGUMENTS (glob or path, e.g., `src/main/typst/mecfs/part2-pathophysiology/ch08-immune-dysfunction/`, `src/main/typst/mecfs/part3-treatment/ch25-mechanistic-cascade-tracing/`)

**Repo paths (verified 2026-12-08 — the generic path names in this skill do not exist here):** there is NO `references.bib` — bib entries live in the split files `src/main/typst/mecfs/bib/*.bib`, wired by the `#bibliography((…))` tuple in `src/main/typst/mecfs/loth2026-mecfs.typ`. There is NO `typst/ms.typ` and NO `typst/contents/` tree. There is NO `template.typ` — theorem/environment definitions are in `src/main/typst/mecfs/shared/environments.typ`. Build with `nix build` (the derivation enumerates sources via `git ls-files`, so new files must be `git add`-ed first — an unstaged file is invisible to the build and looks like a missing-include error).

## Gotchas

- The available environments list and star variants may drift from `src/main/typst/mecfs/shared/environments.typ` — verify against the file's current exports before reviewing, not from memory or this SKILL.md.
- Never introduce citation keys without verifying existence in the split `src/main/typst/mecfs/bib/*.bib` files (there is no `references.bib`). Keys are `AuthorYEARkeyword`, case-exact — cite verbatim from the `.bib`, never re-cased. Ambiguous key → flag; do not guess.
- Never introduce Typst function calls without verifying the function exists in `src/main/typst/mecfs/shared/environments.typ` (or the `#import`/`#include` chain of the file under review).
- `nix build` must pass after fixes before proceeding to the next round. Quiet output (build logs are the pipeline's largest context consumer): `nix build > tmp/build-review.log 2>&1 || grep -E "error" tmp/build-review.log | head -40`. Build failure → stop and report; do not accumulate breakage.
- Convergence = 2 consecutive zero-finding rounds. Any correction resets the counter.
- A caller may impose a **lower** round cap (a pipeline gate caps its passes at 3–4 rounds). When it does, report status `CONVERGED` / `CAP-REACHED-WITH-FINDINGS` at the cap and hand the open findings back to the caller — do not roll them forward silently, and do not extend past the caller's cap.

## Protocol

Per round (R1, R2, ...):

1. **REVIEW** — R1: read all files in scope. R2+: review only changes from previous round. Audit for:
   - Logical errors + reasoning gaps
   - Citation accuracy (keys exist, case-exact, in the split `src/main/typst/mecfs/bib/*.bib` files)
   - Notation consistency (symbols match definitions)
   - Factual claims without supporting references
   - Typst correctness (undefined labels, broken cross-references, compilation errors)
   - Common Typst pitfalls
   - LaTeX remnants (unconverted `\command{}` syntax)
   - Writing style (checklist from `.opencode/agents/style-auditor.md`): US English, no AI markers, vocabulary precision, appropriate tone

2. **LIST** — Report findings with severity: critical / major / minor

3. **FIX** — Apply all fixes.

4. **BUILD** — `nix build` (quiet: redirect to a log, grep `error` only); verify zero errors. Stage new files first (`git add <new files>`) — the derivation enumerates sources via `git ls-files`.

5. **REPORT** — "Round RN complete: X findings fixed, build: PASS/FAIL"

6. **CHECKPOINT** — Every 3 rounds → write `tmp/continue-review-typst-<run-id>.md`: files reviewed, round number, outstanding findings, next steps. `<run-id>` names the caller's pass (e.g. `-G1`, `-G2`, `-11c`); a caller that runs this loop several times per cycle needs one file per pass, or the passes overwrite each other's state.

7. **REPEAT** from step 1 until two consecutive rounds produce zero findings | round 8 reached.

## Rules

- Convergence = **two consecutive zero-finding rounds** (first clean pass may miss issues; second confirms). A caller-imposed lower round cap binds first — report at the cap, hand findings to the caller.
- Never introduce citation keys without verifying them, case-exact, in the split `src/main/typst/mecfs/bib/*.bib` files
- Never introduce Typst functions without verifying them in `src/main/typst/mecfs/shared/environments.typ` (or the file's own `#import` chain)
- Available environments: the export list in `src/main/typst/mecfs/shared/environments.typ` is ground truth — regenerate it before reviewing (`grep -oE '^#let [a-z0-9-]+' src/main/typst/mecfs/shared/environments.typ`). Snapshot 2026-12-08: `achievement`, `assumption`, `axiom`, `calculation`, `chapter-abstract`, `clinical-finding`, `conclusion`, `consistency-check`, `continuation`, `corollary`, `definition`, `derivation`, `direction`, `example`, `fails-box`, `fhypothesis`, `finding`, `hypothesis`, `key-point`, `lemma`, `limitation`, `model-insight`, `note-env`, `observation`, `open-question`, `postdiction`, `practical-warning`, `prediction`, `principle`, `proof`, `proposal`, `proposition`, `protocol`, `qa`, `recommendation`, `registry-entry`, `remark`, `requirement`, `roadmap`, `speculation`, `synthesis`, `theorem`, `warning-env`, `works-box`.
- **There are NO `-box` aliases and NO `-star` variants.** The names `hypothesis-box`, `warning-box`, `requirement-box`, `axiom-box`, `assumption-box`, `protocol-box`, `continuation-box`, `keypoint`, `model-unique`, and every `*-star` name do not exist in this repo and appear in no `.typ` file. The unnumbered sibling of a numbered box is `<name>-unnumbered` (e.g. `hypothesis-unnumbered`, `limitation-unnumbered`, `fhypothesis-unnumbered`); the unnumbered sibling of `warning-env` is `warning-unnumbered`. Never "fix" a name toward this skill's older list.
- Invocation form: `#name(title: [Title])[ body ]`. `fhypothesis` additionally takes named `falsifiability:` and `justification:` arguments — a falsifiable hypothesis uses `fhypothesis`, not `hypothesis`.
- Do not invent content — flag gaps for author instead
- Ambiguous finding → flag; do not silently "fix"
- Build fails after fixes → stop + report; do not accumulate breakage
