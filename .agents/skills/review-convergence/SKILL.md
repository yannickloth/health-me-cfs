---
name: review-convergence
description: Use this skill to run autonomous adversarial review-fix loops with a per-region sliding review window — converged regions are eliminated from review and re-enter only when changed. Use when reviewing config files, agent files, Markdown, YAML, or other non-Typst/non-LaTeX content for internal consistency and logical coherence.
---

# Autonomous Review Convergence (per-region sliding window)

Adversarial review-fix loop. Round 1 covers the full scope; every later round
covers only regions changed in the previous two rounds that have not yet
converged. The loop ends when the review set is empty.

For Typst → `/review-typst`; for LaTeX → `/review-latex`. On a Typst scope, this skill's **window
protocol** (region model, per-round review set, ledger state) is still the right loop — take review
depth from `/review-typst` and keep this skill's window and reporting discipline. A pipeline skill
may invoke this loop several times per cycle on disjoint scopes (`/integrate-topic` gates G0, G2,
G3, G4, 11a); see the Checkpoint rule for per-run naming.

## Arguments

- `$ARGUMENTS` — file path(s) or glob (e.g., `.opencode/agents/*.md`, `AGENTS.md`)

**Guard:** `$ARGUMENTS` empty/blank/literal → ask user for scope; do not start without concrete path/glob.
**Guard:** Glob resolves to zero files → report empty match; ask user to refine; do not start with empty file set.

## Core model

- **Region** = one file, or a line range inside a large file. Fix the
  granularity once at round 1 and keep it stable for the whole loop. File-level
  is the default; use sub-file regions when a single file is large enough that
  re-reviewing it whole would dominate the round.
- **Change** = any edit to a region made during a round's FIX phase.
- **Review set, round N:**
  - `N = 1` — every region in scope (the broad pass).
  - `N > 1` — regions changed during round `N-1` or round `N-2`, minus regions
    already converged.
- **Converged (eliminated):** a region whose two most recent in-window review
  rounds both returned zero findings for it, and which has not been changed
  since the second of them. Eliminated regions are never re-reviewed on
  schedule. They are not "parked" anywhere — elimination is the converged
  state, not a deferred state.
- **Re-add (cleared regions can come back):** a region eliminated in an earlier
  round may be changed in a later round — directly, or indirectly when a fix
  elsewhere requires editing it. Any such change re-adds the region as a review
  target, with its clean history reset. A previously converged region that must
  be modified converges again the same way: two clean rounds over the new
  content.
- **Termination:** the review set computed for the next round is empty →
  converged; stop. Round 12 with findings still open → stop; report remaining
  findings for human review.

There is no global counter. Two regions can be clean while a third re-opens;
only per-region state decides what is reviewed next.

## Protocol

Per round (R1, R2, ...):

1. **COMPUTE REVIEW SET** — from the window rule (R1: everything). State the
   set and why each region is in it (changed R-1 / changed R-2 / initial).
2. **REVIEW** — audit only regions in the set:
   - Internal consistency: no contradictions within or between in-scope regions
   - Cross-file references: every referenced path, command, agent, locator exists
   - Completeness: no unhandled branches, missing instructions, unstated assumptions
   - Logical coherence: no circular reasoning, non sequiturs, ambiguous directives
   - Correctness: stated behaviors match actual implementations
   Report findings **per region**.
3. **FIX** — apply all fixes. A finding is fixed in this round's batch or
   flagged for human review. Do not defer findings to a ledger, backlog, or
   "known-issues" list as part of reaching convergence — an open finding
   always means its region is not converged.
4. **SELF-AUDIT the batch before closing the round** — this is what keeps the
   window from re-opening on your own fixes:
   - every cross-reference/locator added resolves to a target that contains the
     claimed content;
   - arithmetic re-checked on every number the batch touched;
   - family-grep: for each hedge, correction, or disclosure added, grep the
     whole scope for every other site stating the same readout and fix all of
     them in the same batch. A correction that lands at one site while its
     family persists elsewhere is the defect class that re-opens regions.
   - minimal prose: prefer the smallest edit that fixes the finding; every new
     sentence is new attack surface.
5. **REPORT:**
   ```
   Round RN: review set = [regions]; findings by region: {region: count}
   Fixed in batch: [regions changed]
   Next round's review set: [regions]  (changed this round / changed RN-1)
   Converged and eliminated: [regions with two clean rounds]
   ```
6. **DECIDE:** build the next round's set from the window rule; stop when empty.

## Checkpoint

Every 3 rounds → write a continuation checkpoint (scope, region state table —
region / last change round / last reviewed round / clean-round count /
converged — current round, remaining findings, exact next steps) to an
**ephemeral, out-of-repo** location — never into the working tree, `tmp/`, or
any tracked config directory:

- Prefer `$XDG_RUNTIME_DIR/review-convergence-<run-id>.md` (tmpfs, user-private). `<run-id>` = `<topic-slug>-<gate|pass>` when a pipeline runs this loop more than once per cycle (e.g. `episwitch-epigenetic-test-G2`, `…-11a`); a bare `review-convergence-checkpoint.md` is acceptable for a single standalone run. Per-run names are required for multi-gate cycles: one shared path overwrites the previous gate's region state.
- Fallback if `$XDG_RUNTIME_DIR` is unset: `$TMPDIR` or `~/.cache/review-convergence-checkpoint.md`.
- Checkpoint is a throwaway resume aid. Do not commit it; delete it once the loop converges.

## Gotchas

- The round-1 broad pass is the only complete pass. Its quality sets the floor
  for everything the window eliminates — if R1 is shallow, you eliminate
  under-reviewed regions. Do not let the broad pass be a skim.
- Cleared ≠ permanent: a region cleared in earlier rounds can be changed in
  later rounds — directly, or because a fix elsewhere requires it. Every such
  change re-adds it as a review target. Expect eliminated regions to re-enter;
  that is the model working, not a failure of it. When the caller's protocol
  scopes a re-review to the introduced diff (a pipeline gate does this), review
  the new edit plus the region's seam properties; re-check script-verifiable
  properties by script, and re-run judgment passes only where the substance
  changed. Record the re-open with its cause, so churn becomes visible instead
  of absorbed.
- A round with zero findings over a non-empty set eliminates those regions; the
  next set is whatever else is still in its window, else empty → stop.
- For non-LaTeX/non-Typst file types (Markdown, YAML, config, agent files), do
  **not** run `nix build` or any build tool as a validation step — only review
  the files themselves.
- Do not invent content when fixing — if a finding requires domain knowledge or
  factual claims you cannot verify, flag it for human review instead.

## Constraints

- Do NOT invent content or factual claims
- Do NOT add content beyond what's needed to fix a finding
- Do NOT refactor code that isn't broken
- Unsure about a claim → flag for human review; do not change
