---
name: integrate-topic
description: Use this skill to evaluate and integrate a new topic into the ME/CFS-centered paper — end-to-end pipeline from literature research and evidence synthesis through content integration, hypothesis compatibility checking, review convergence, and commit. Use when adding new research findings, treatments, mechanisms, biomarkers, or related-condition insights (Long COVID, post-treatment Lyme disease, fibromyalgia, ADHD, autism, viral/bacterial triggers, and other conditions that illuminate ME/CFS biology). Supports explicit rejection when evidence doesn't warrant integration.
---

# Evaluate and Integrate New Topic into the ME/CFS-Centered Paper

End-to-end: research (+ full-text PDF filed under `Literature/<category>/<BibKey>/`) → synthesize → **integration decision** → **G0 decision review** → develop → **safety gate** → **G1 layer review** → brainstorm → **drug-interaction check** → triage → integrate (tiered) → pathway-to-drug tracing → **G2 cascade review** → falsifiability sweep → retroactive adaptation → cross-hypothesis compatibility → build → quality assessment + **G3 adaptation review** → cross-chapter coherence → high-level synthesis → strategic-framing propagation → **G4 framing review** → **review convergence (integration seal)** → plan-record (Phase 12) → **completion gate (Phase Ledger)** → commit.

**Review gates are not optional phases.** G0–G4 are scoped review-fix rounds at the layer
boundaries (see **Review Gates G0–G4** below). Each gate's findings are fixed in its own batch;
an open finding blocks the phase that consumes that layer. They exist so that Phase 11 reviews the
assembled argument, and not the cycle's first real audit.

**Null hypothesis:** The default outcome is *non-integration*. The burden of proof is on demonstrating that the topic has sufficient evidence and relevance to warrant inclusion. Integration must be earned by passing evidence gates — not assumed.

**Topic**: $ARGUMENTS

**Guard:** `$ARGUMENTS` empty/blank/literal → ask user for topic before proceeding.

**Search routing (zg vs rg — apply to every search below):** Use `zg query "<question>"` (semantic, vector) when searching **workspace content by concept** — finding existing claims/environments that discuss the same mechanism under different wording, overlap sweeps, cross-terminology dedup. Use `rg`/`grep` only for **exact structural matches** — bib keys, `@label`/`@sec:` resolution, regex patterns, `[A-Z]` term extraction. `zg` indexes `src/main/typst/` + `bib/` + registry (see `zg status` for coverage); run it from the repo root so it auto-scopes to the workspace. **Never use `zg` for external literature search** (PubMed/Scholar/preprints — Phase 1) — it indexes only the workspace, not the scientific literature.

**Artifact locations (MANDATORY — see `ops/AGENTS.md` for the full map):** kept artifacts go under `ops/` (`ops/research/` = literature summaries + search logs; `ops/brainstorms/` = brainstorms; `ops/integration-guides/` = integration guides + bib fragments; `ops/plans/` = plans + hypothesis trees). Disposable one-cycle audit scratch (synthesis, compat-audit, coherence-audit, synonym-map) goes to `tmp/` and is NEVER committed. Never use the retired `content-staging/` folder (retired 2026-07-12; do not create or reference). Never write an `ops/` or `tmp/` path into the document (`src/**`).

---

## Working-Tree State Check (run FIRST, before Phase 0)

Determine tree cleanliness — governs checkpoint strategy + commit scope for the whole cycle.

```bash
git status --short
```

| Tree state | Meaning | Action |
|------------|---------|--------|
| Clean (empty output) | No pending changes | **CLEAN mode** — scratch-pointer checkpoints enabled (see Git Checkpoint Protocol) |
| Dirty, only this-topic files | (recursive cycle resuming own WIP) | CLEAN mode — checkpoints scoped to this topic's files only |
| Dirty, unrelated files present | Parallel session / prior WIP / other topic | **MIXED / CONCURRENT mode** — see below |

**MIXED / CONCURRENT mode (mandatory):**
1. Report to user: "Working tree has unrelated changes: `<file list>`. These are not part of this topic — another cycle may be active."
2. Ask: "(a) commit/stash them first, (b) proceed in MIXED mode (scratch-pointer checkpoints only; rollback via `git checkout <ref> -- <file>`, never `git reset`; commit scoped by explicit file list)?" Wait for answer.
3. If (b): shared-branch WIP commits are **SKIPPED**; use scratch pointers or `git reflog` refs only. Record in plan Phase-0 note: "MIXED tree — no shared-branch WIP commits; rollback = `git checkout <ref> -- <file>` (NEVER reset/rebase/amend); all phases scoped by explicit file lists, NOT `git diff`."
4. In MIXED mode every phase that uses `git diff --name-only` for scoping MUST instead use the **explicit file list from the plan's per-phase reports** (the plan is the source of truth — see Shared-File Ownership below). `git diff` is fallback only.
5. **All HARD CONCURRENCY GUARDS apply** (see Git Checkpoint Protocol): no `git reset`, no `rebase`, no `--amend`, no `git add -A`, no history rewrite of any kind. Ask before any destructive-looking git step.

## Concurrency & Shared-File Ownership Protocol

Multiple `/integrate-topic` cycles (or a parallel session) may write the same shared files. A parallel commit can sweep in *your* uncommitted entries, violating your Phase 13 scope. Mitigate:

**Shared files (always written by multiple streams):** `bib/*.bib`, `appendices/appendix-h-annotated-bibliography.typ`, `part4-research/hypothesis-registry.typ`, `ops/plans/hypotheses-trees/hypotheses-trees.md`, `ops/queued-topics.md`.

**Ownership rule:** Track *which entries* you added to each shared file by **key/label**, not just the filename, in the plan's per-phase reports. Examples: bib keys produced (Phase 1), registry labels added (Phases 3/5/7), Phase 12 plan-record topic-title, subtree row slug (Phase 4a). This lets a later commit or audit reconstruct ownership even if the file was committed by another stream.

**Re-check before commit (Phase 13):** A shared file you modified may have been committed by a parallel stream mid-cycle (`git status` no longer shows it as `M`, but `git show HEAD:<file>` contains your entries). This is acceptable — your entries shipped — but DO verify via `git show HEAD:<file> | grep <your-key>` that none of your entries were lost, and note in the Phase 13 report which of your entries landed in another stream's commit.

## Git Checkpoint Protocol

### HARD CONCURRENCY GUARDS (never violate — these prevent destroying parallel cycles' work)

Multiple `/integrate-topic` cycles may run against the same repo concurrently. History-rewriting operations on the shared branch have **dropped other cycles' committed work** (observed: a `git reset`/rebase/squash discarded 8 commits from 3 cycles). Therefore:

| Operation | Rule |
|-----------|------|
| `git reset --hard`, `git reset` to a prior commit | ✗ **FORBIDDEN** on the shared branch, always. Rollback = restore specific files with `git checkout <ref> -- <file>` (index/worktree only, no history change). |
| `git rebase` (any form) | ✗ **FORBIDDEN** on the shared branch, always. |
| `git commit --amend` | ✗ **FORBIDDEN** on any commit — even your own, even "unpushed". A parallel commit may already build on it. Fix = new commit. |
| squash / "rewrite in Phase 13" | ✗ **FORBIDDEN.** There are no WIP *commits* to squash (checkpoints are pointers — see below). Never squash or rewrite shared-branch history. |
| `git push --force` | ✗ **FORBIDDEN.** |
| `git revert` | ⚠ Use only to undo YOUR OWN most-recent commit when no parallel commit builds on it; on interleaved history it can clobber another cycle's changes. Prefer file-level `git checkout <ref> -- <file>` + a new corrective commit. |
| `git add -A` / `git add .` | ✗ **FORBIDDEN.** Always stage by explicit per-topic file list (sweeps other cycles' files otherwise). |
| `git restore --staged <file>` / unstaging a specific path | ✓ **Allowed** — index-only, changes no history. Use to remove a foreign pre-staged file before committing. |

**Concurrency detection (run before ANY commit/checkpoint):** `git status --short`. If files outside this cycle's explicit plan file-list appear as modified/untracked → **another cycle is active → CONCURRENT mode.** Treat CONCURRENT as a stricter MIXED mode for all git operations.

**Before any destructive-looking git step, STOP and ask the user** if the working tree contains another cycle's files. Never assume "unpushed = safe to rewrite" in a shared repo.

### Checkpoints (rollback WITHOUT rewriting shared history)

Checkpoints give phase-boundary rollback. To avoid the history-rewrite hazard entirely, use a **scratch branch**, never shared-branch WIP commits that later get squashed:

- **CLEAN mode (tree clean at start, no other cycle active):** before Phase 3, before Phase 5, before Phase 6, and before Phase 10a, create a scratch tag/branch pointer: `git branch wip/<topic-slug>-preN` (or `git tag wip/<topic-slug>-preN`). These are the rollback targets for gates G1 (pre-3), G2 (pre-5), G3 (pre-6), and G4 (pre-10a). This is a pointer, not a commit on the shared branch — nothing to squash later. To roll back: `git checkout wip/<topic-slug>-preN -- <files>` (restore files) — NOT `git reset`. Delete the scratch pointers at Phase 13 (`git branch -D` / `git tag -d`); deleting a pointer rewrites no history.
- **MIXED / CONCURRENT mode:** no checkpoint pointers needed beyond `git reflog`; rollback = `git checkout <reflog-ref> -- <explicit-files>`. Never `git reset`.

**Rollback mechanism (all modes):** restore specific files from a checkpoint ref with `git checkout <ref> -- <path...>`. This is non-destructive to history and to other cycles. **Never** roll back with `git reset`.

**Newly created files are not restorable from a ref (gate rollbacks depend on this).** `git checkout <ref> -- <newfile>` fails when the file does not exist at `<ref>` — which is the normal case for gate rollbacks, because gate layers are mostly *new* content (Phase 3 environments, Phase 5 `subsec-*` cascade directories, the `#synthesis` box). Rollback by content class:
- **File created by the phase being rolled back** → delete it (and unstage it); remove its `#include` line from the parent file.
- **File modified by that phase** (parent `sec-*.typ` include lists, registry, framing layers, chapter prose) → `git checkout <ref> -- <file>`.
- **Shared file** (bib, appendix-h, registry, trees, queue) → restore only your tracked entries by key/label (Shared-File Ownership), never the whole file from a ref — a ref restore would drop a parallel cycle's committed entries.

**Rollback triggers:**
- Phase 11 hits max rounds with >5 unresolved findings → offer file-level restore from pre-Phase-6 checkpoint ref
- Phase 8 build fails after 5 iterations → offer file-level restore from pre-Phase-3 checkpoint ref
- Phase 3.5 identifies consequence gaps requiring substantive rework of Phase 3 → offer restore from pre-Phase-3 checkpoint ref
- A **gate** (G0–G4) reaches its round cap with findings open and the defect class is foundational — G0 certainty inflation that invalidates the integration decision, G1 refuting a Phase 3 claim, G3 an unanchored Phase 6 deletion → offer restore from the checkpoint ref taken before that layer's phase, then re-run the affected phases and the gate
- Any phase produces results the user rejects → offer restore from previous checkpoint ref

---

## Agent Registry — Available Agents

Two classes of agent. **Verify before delegating** — existence means the agent actually resolves AND its model routes through the rank ladder:

- **Repo-local** (file + frontmatter `model:`): check `grep -m1 '^model:' .opencode/agents/<name>.md` — the file must exist AND its model must be a rank (`proxy/<rank>`, never a raw vendor id).
- **Harness-registered** (no repo file; provided by the plugin/harness subagent registry): check the `subagent` tool's agent list. Invoke with model `proxy/11-l-lieutenant` for reasoning phases (Model Policy rule 1); escalate to `proxy/14-r-major` only per Model Policy rule 2. Observed failure mode (2026-10-26, longcovid-coagulation-null cycle): a harness-registered agent silently routed to a direct pay-per-token provider and failed with "Insufficient Balance" mid-phase — rank routing through the proxy prevents this.

| Agent file | Used by phase | Exists as | Model |
|-----------|---------------|-----------|-------|
| `literature-integrator.md` | Phases 1, 5 (sub-research) | repo-local | `proxy/11-l-lieutenant` (refreshed 2026-06: `AuthorYEARkeyword` keys, Typst, split `bib/<topic-area>.bib`, verified key-list) |
| `scientific-insight-generator.md` | Phase 4 | repo-local | `proxy/11-l-lieutenant` |
| `falsifiability-auditor` | Phase 5a | harness-registered | invoke at `proxy/11-l-lieutenant` |
| `hypothesis-compatibility-auditor.md` | Phase 7 (reference only; inline execution) | repo-local | `proxy/11-l-lieutenant` |
| `hypothesis-reinforcement-builder.md` | Phase 7 (reference only; inline execution) | repo-local | `proxy/11-l-lieutenant` |
| `cynic-auditor` | Phase 11b | harness-registered | invoke at `proxy/11-l-lieutenant` |
| `sophist-auditor` | Phase 11b | harness-registered | invoke at `proxy/11-l-lieutenant` |
| `strawman-auditor` | Phase 11b | harness-registered | invoke at `proxy/11-l-lieutenant` |
| `reductionist-auditor` | Phase 11b | harness-registered | invoke at `proxy/11-l-lieutenant` |
| `clinician-auditor.md` | Phase 11b | repo-local | `proxy/11-l-lieutenant` |
| `devil-advocate-auditor` | Phase 11b | harness-registered | invoke at `proxy/11-l-lieutenant` |
| `medication-differential-analyst.md` | Phase 5c | repo-local | `proxy/11-l-lieutenant` |
| `cross-section-coherence-auditor` | None (Phase 10 inline) | ✗ not created — Phase 10 runs inline indefinitely. No agent because: (1) coherence audit requires integrative judgment across multiple chapters simultaneously, (2) span of files is large (~20+ .typ files), (3) each audit pass is context-heavy and single-session focused. The second objection is now absorbed by Phase 10's **two-pass architecture** (mechanical grep index → judgment over the index, 2026-11-29): the full corpus is never read whole, so the window constraint no longer forces delegation — but (1) and (3) still apply. If a future cycle wants parallel per-chapter indexing, that is Pass 1's job and is mechanical — it needs no agent. |

## Model Policy — Rank Ladder (MANDATORY for every phase and delegation)

**All model references in this skill use rank names (`proxy/<rank>`), never raw vendor
model ids.** A rank is a pure capability abstraction over the deployments currently
holding the slot (`~/code/nixos-config/docs/ai-ranks.md` is the source of truth; the
litellm proxy serves every rank at `proxy/<rank>`). A model swap therefore never edits
this skill, and subscription quota is always drawn before pay-per-token cash.

| Band | Rank | Deployments (order) | Use for |
|------|------|--------------------|---------|
| Free / local | `04-l-sergeant` | swift-1.5 (local) → Nemotron (Studio) | Pure mechanical execution: faithful instruction following, no judgment |
| Free / local | `08-l-warrant-officer` | Qwen3.6-35B (Hetzner free cloud) → swift-1.5 (local) | Mechanical work with light judgment: extraction, formatting, summaries |
| Free / local | `11-l-lieutenant` | swift-1.5 (local) | **Session default AND the standing rank for reasoning phases** (see rule 1). 262K window. |
| Paid | `14-r-major` | kimi-for-coding (K2.8) → glm-5.3-flash → deepseek-v4-pro | **Escalation tier**: reasoning whose output proved insufficient at 11-l-lieutenant (telemetry, rule 2b) — SOTA-complex tasks only. Window size is never an escalation ground: partition the task until it fits 262K (rule 2a). |
| Paid | `15-r-lieutenant-colonel` | glm-5.3 → k3 → k3-256k | Frontier — reserved for explicit user selection |

**Rules:**

1. **Reasoning phases run at `proxy/11-l-lieutenant`** (Phases 1, 4, 5a, 5c, 5d, 10, 11a–11c): research synthesis, creative generation, falsifiability, cascade tracing, coherence auditing, adversarial review. Basis (owner assessment, 2026-11-29, recorded per the pipeline's provenance idiom — not a recorded benchmark): swift-1.5 is Qwen3.8-27B-derived (same architecture, plus post-training) and delivers the strong band's quality with fewer thought tokens. Local deployment: zero quota, zero cash, no rate limit.
2. **Escalate to `proxy/14-r-major` only on observed grounds**: **context is a partitioning problem, not a procurement problem** — (a) when working context exceeds the 262K window, partition the task until it fits (grep-first discipline, per-cascade-branch traces, per-file-cluster audits, the Phase 10 index pass); a task can always be organized to fit, so **window size is never an escalation ground**; (b) **observed insufficiency, with a defined signal**: every delegated phase records its mechanical-gate counts in its report line (honesty-lint findings, structural-gate result, fragment-drift findings, convergence rounds needed). A phase whose gate findings exceed the prior cycle's band for the same phase → escalate that phase to `proxy/14-r-major`, record the counts and the trigger in the plan. Do not escalate preemptively — gate counts are the evidence, not impression. **Baseline:** the first cycle at a new rank sets the baseline — its counts are recorded without comparison and marked as baseline-setting in the plan; later cycles compare against the most recent completed cycle's recorded counts (plan records under `ops/plans/`).
3. **Mechanical phases run on a free rank** (Phases 5z, 12): glossary extraction, plan-record summary. The phase's mechanical gate (grep checks, plan validation) enforces quality — the model tier is not the gate.
4. **Main-session phases**: the session's own model. If a gated phase's session model is below its required rank, follow the phase's escalation note — never silently run a gated phase on a lower tier.
5. **"Model: current"** means the main session's own model — no substitution; the phase does not delegate or escalate.
6. Never name a raw model id (`deepseek-v4-pro`, `glm-5.3`, …) in a phase spec, prompt, or plan — name the rank and let the ladder's standing deployment order pick the model.


## Review Gates G0–G4 — Layer-Boundary Review-Fix Rounds

**Principle.** Downstream phases consume upstream phases' output as premises:

| Written at | Consumed as premise by |
|-----------|------------------------|
| Phase 2 (discounted certainties, Active Caps) | 3 (env type @0.45), 5 (Tier @0.45), 5d (cascade gates @0.30 / @0.10), 6 (evidence floor @0.40 / 0.60 / 0.70), 9 (`WEAK-EVIDENCE`) |
| Phase 3 (environments, ch30 category) | 4 (brainstorm), 4a (tree), 5 (Tier-1 sub-research), 5c, 5d (cascade + sec-12/09/13), 6 (edits committed corpus), 7, 10, 10a, 10b |
| Phase 5/5c/5d (cascades, sec-12/13, ch24) | 6, 7, 10, 10a, 10b |
| Phase 6+7 (adaptations, deletions, bumps, registry) | 9, 10, 10a, 10b |
| Phase 10a (`#synthesis`) | 10b (abstract, ch16 intro + root causes, reading guide, ch13) |

A defect that survives to Phase 11 has been replicated into every artifact derived from it. A
Phase 3 claim refuted at Phase 3.5 costs **one edit**. The same claim refuted at Phase 11 costs an
edit in every derived file — cascade branch files, sec-12 `*Appears in:*` lines, the sec-13 matrix
row, the registry row, the `#synthesis` box, the abstract sentence, the ch16 paragraph — inside the
cycle's largest diff, in its most exhausted context (the skill mandates a session hand-off at
context >35%). Measured cost of the end-only shape, from `ops/plans/`:
`episwitch-epigenetic-test-integration-plan.md` (6 rounds; recorded root cause: *"the escaped
defect was one repeated wording class across four files"* — amplification, not content);
`pharmacodiagnostic-corpus-integration-plan.md` (11a, 8 rounds);
`common-fatigue-biology-integration-plan.md` (11a, 6 rounds);
`global-perspectives-mecfs-integration-plan.md` (11c R3 spent 17 fixes, 16 of them UK→US spellings).

`review-convergence` makes the placement argument directly: its round-1 broad pass *"is the only
complete pass. Its quality sets the floor for everything the window eliminates."* Run at Phase 11,
that pass covers the union of Phases 3–7, 10, 10a, 10b — the largest diff of the cycle, at the
weakest context. Its self-audit demands family-grep (fix every site stating the same readout), and
the family is largest when the scope is largest. Four small homogeneous round-1 passes at fresh
context beat one giant round-1 pass at exhausted context.

| Gate | Position (execution order) | Scope = regions | Passes | Termination |
|------|--------------------------|-----------------|--------|-------------|
| **G0** | after Phase 2, before Phase 3 | `tmp/synthesis-*.md`, search log, plan `## Active Caps` | `/review-convergence` + cynic/sophist (read-only) | 2 clean rounds, cap 3 |
| **G1** | after Phase 3.5, before Phase 4 | Phase 3 `.typ` files + Phase 3 registry rows | mechanical pass + 5a citation battery + `/review-typst` + cynic/sophist/strawman | 2 clean rounds, cap 4 |
| **G2** | after Phase 5b, before Phase 5a | Phase 5/5c/5d files: ch30 `subsec-*`, sec-12, sec-09, sec-13, ch24 | `/review-typst` + `/review-convergence` + clinician/sophist | 2 clean rounds, cap 4 |
| **G3** | inside Phase 9, before Phase 10 | Phase 6/7 diff: touched committed chapters + `hypothesis-registry.typ` + bump log | `/review-convergence` + cynic/reductionist/devil-advocate + honesty-lint adjudication | 2 clean rounds, cap 3 |
| **G4** | after Phase 10b, before Phase 11 | new `#synthesis` + `shared/abstract.typ`, ch16 intro + root-cause sections, `shared/reading-guide.typ`, ch13 | `/review-typst` + `/review-convergence` + cynic | 2 clean rounds, cap 3 |

**Gate type.** G0–G3 are **premise gates**: they certify properties later phases cannot invalidate,
so their seals survive the edits those phases make. G4 is the **text gate**: it sits at the
stabilization point (after 10b) and is the cycle's only prose audit before Phase 11. See **Premise
gates vs text gates** below.

**Chapter-number mapping (verify before writing — the source tree is ground truth).** This skill
names chapters by their pre-2026 numbers. Current source paths: cascade tracing
`part3-treatment/ch25-mechanistic-cascade-tracing/` (this skill's "ch30"); causal hierarchy and
root-cause sections `part2-pathophysiology/ch19-causal-hierarchy/` ("ch16"); integrative models
`part2-pathophysiology/ch15-integrative-models/` ("ch13"); medication response reference
`part3-treatment/ch24-medication-response-reference/` ("ch24", matches); framing layers
`shared/abstract.typ`, `shared/reading-guide.typ`; registry
`part4-research/hypothesis-registry.typ`. Gate scopes below name the current paths. A gate that
audits a file list built from a stale chapter number audits the wrong files — resolve the path with
`ls` before collecting the region set.

**Rank.** Every gate pass runs at `proxy/11-l-lieutenant` (Model Policy rule 1) and passes the rank
explicitly to each spawned reviewer. Mechanical sub-steps run at `proxy/08-l-warrant-officer`. Gates
inherit the abstention and independence rules from Phase 11: a persona with insufficient evidence
for its lens abstains; no persona verifies its own output.

**How to invoke a persona subset (gate passes are scoped, `/review-adversarial` is not).**
`/review-adversarial` runs all six personas in a fixed order over the scope given. Gates name a
subset (G1: cynic, sophist, strawman; G2: clinician, sophist; G3: cynic, reductionist,
devil-advocate; G4: cynic). Invoke the **named persona agents directly** as read-only reviewers at
`proxy/11-l-lieutenant` with the gate's file list — do not invoke `/review-adversarial` and then discard
the other personas' output. Reserve `/review-adversarial` (all six, whole scope) for Phase 11b.
Persona agents are harness-registered except `clinician-auditor` (repo-local) — verify each resolves
before delegating (Agent Output Validation), and record the rank + counts in the gate report.

**Tier mapping.**

| Integration tier (Phase 11 tier test) | Gates that run |
|--------------------------------------|----------------|
| **Full** — multi-chapter, PROCEED with >3 environments, or any treatment/clinical content | G0, G1, G2, G3, G4 |
| **Lightweight** — single chapter, PARTIAL, ≤3 environments, no treatment/clinical | G1, plus G4 when Phase 10a wrote a synthesis. The Lightweight passes in Phase 11 remain the seal. |
| **REJECT / DEFER** — cycle ends at Phase 2 | G0. G1 runs on the `#limitation`/`#open-question` text if the REJECT branch wrote more than one environment. |

**Scope discipline — what a gate certifies, and what it must not re-open.** A gate certifies the
layer's *premises*: evidence-to-claim calibration (#1), causation framing (#2), translation and
compartment gaps (#3, Instruction C), competing mechanisms (#4), biomarker inference (#7),
certainty ↔ environment type, overclaim wording, falsifiability, citation existence and fragment
fidelity, cross-reference resolution, and the layer's internal consistency. A gate does **not**
judge the assembled cross-chapter argument — Phase 10 and Phase 11b do that. A gate does **not**
re-review files an earlier gate sealed: it reviews their *seams* only when its own fixes touch
them. A gate finding that changes a sealed region re-opens it with clean history reset (the
`review-convergence` re-add rule) — expect re-entry; that is the model working.

**Premise gates vs text gates (the anti-churn rule).** Content written early is routinely rewritten
by later phases. Chapter prose has seven writers after Phase 3: 3b (veto/reclassify), 3.5
(consequence fields), 5 (strengthen an existing environment; add `@sec:` cross-refs to existing
environment text), 6 (cite insertions, inline caveats, bump text — the cycle's *own* Phase 3
environments are pre-existing content for Phase 6), 7 (certainty values written into claim text), 10
(bridging sentences, terminology harmonization, cross-reference updates), 10a (condensing
environments). Observed in `ops/plans/`: Phase 10 fixing a Phase 6 certainty inflation in ch14d;
Phase 10 harmonizing terminology across chapters; Phase 10 with "7 files, 4 findings; 1 fix-now
(ch35 cert 0.45→0.40)"; Phase 10a condensing 8 and 17 environments; Phase 11 fixing 13 findings via
8 edits. A gate that certifies **final wording** before the text stabilizes re-opens nearly every
cycle — that shape is a churn generator, and is not what these gates are.

Split every gate check by whether a later phase can invalidate it:

| Property | Invalidated by a later phase? | Certified at |
|----------|------------------------------|--------------|
| Citation exists; claim matches its source fragment (4 axes) | No | **premise gate** (G1, G2) |
| Certainty ↔ environment type; tier and cascade-gate legality | No, if the certainty is right | **premise gate** |
| Causation framing, translation/compartment gap, severity coverage, falsifiability, consequence honesty, biomarker inference | No | **premise gate** |
| Label/xref resolution, formatting, spelling, glossary-key presence | No | **premise gate** (mechanical) |
| Wording, cross-chapter coherence, redundancy, framing-propagation scope | **Yes — routinely** | **text gate** (Phase 10, G4, Phase 11) |

**G0, G1, G2, G3 are premise gates. There is exactly one text gate (G4) plus Phase 10 and the Phase
11 seal.** G1 certifies that a Phase 3 claim is *earned by its evidence* and correctly typed; it
does not certify the final sentence. G3 certifies that adaptations are *legal and anchored*; it does
not certify prose. No gate audits finished prose between Phase 5 and Phase 10a, because that prose is
still volatile there.

**Stabilization map (last writer per file class).** Certify text at the last writer, premises at the
first stable point:

| File class | Writers, in order | Text stabilizes after |
|-----------|-----------------|----------------------|
| Chapter environments (Phase 3/5 files) | 3 → 3b → 3.5 → 5 → 6 → 7 → 10 → 10a | **Phase 10a** |
| ch30 cascade `subsec-*`/`subsubsec-*` | 5d → 5c → 10 → 10a (condense) | **Phase 10a** |
| sec-12 entries, sec-13 matrix | 5d → 5c → 10 → 10b (treatment-strategy propagation to sec-12) | **Phase 10b** |
| `hypothesis-registry.typ` | 3 → 5 → 7 → 10a | **Phase 10a** |
| `#synthesis` box | 10a | **Phase 10a** |
| Framing layers (abstract, causal-hierarchy intro + root causes, reading guide, ch13) | 10b | **Phase 10b** |
| `tmp/synthesis-*.md` + plan `## Active Caps` + `## Certainty Bump Log` (G0's scope) | 2 → 6/7 (bump log) → 9 (quality summary appended) | **Phase 9** — so G0 seals the *decision*, and its region re-opens at 6/7/9 by design (ledger records it; the Re-open rule's scripted checks apply) |

This map is why G4 sits after 10b and why Phase 10 (coherence) sits where it does: they are the text
gates, placed at the stabilization point.

**Re-open rule (bounded churn, MANDATORY).** When a sealed region changes in a later phase:
1. Re-review **the introduced diff plus the seam properties**, not the whole region. Region granularity
   and window bookkeeping stay per `review-convergence`; the re-open round reviews the new edit.
2. Re-verify the stable premise properties **by script, not by adversarial pass**: `honesty_lint.java`,
   `fragment_drift.java`, label/xref greps, `*Consequence:*` presence, certainty presence, severity
   coverage presence. A script check costs no reasoning tokens and no context.
3. Re-run **adversarial depth only when claim content changed** — new claim, new evidence, changed
   certainty, changed environment type, added/removed mechanistic step, changed drug→node inference.
   A citation insertion, a cross-reference, a certainty value, a hedged adjective, or a terminology
   swap is not claim-content change: it gets diff + seam review and the script battery.
4. Re-seal at 2 consecutive clean rounds over the new content. Record the re-open in the ledger with
   the phase that caused it, so the cycle's ledger shows *which* phases destabilize *which* layers —
   that is the data that tells us whether a gate earns its place.

**Cost asymmetry, stated so the gates stay honest.** Re-open cost scales with **files changed** (1
scoped round per changed file, mostly script-verified). Late-fix cost scales with **derived artifacts**
(cascade branch files, sec-12 `*Appears in:*` lines, sec-13 row, registry row, `#synthesis` box,
abstract sentence, causal-hierarchy paragraph) reviewed inside the full union. Worst case for a
20-file Phase 3 set with a 100 % re-open rate: 20 single-file scoped rounds, most of them scripted.
Observed late-fix batches: 8-file fix batches inside a 20-file review set, 6–8 rounds
(`episwitch-epigenetic-test`, `pharmacodiagnostic-corpus`).

**Gate-earning test.** A gate earns its place only if its scope is (a) premise-certifying, (b) stable
under later edits, and (c) cheaper than the late-fix batch it prevents. Record per gate: rounds spent,
re-opens caused by later phases, and late-fix batch size at Phase 11. A gate whose re-opens exceed the
late-fix batches it prevented is churn, and comes out — G2 and G4 are the first candidates (narrowest
scope, most stabilization after them), G1 and G3 are the last (seven-writer and committed-corpus
layers).

**Convergence Ledger (MANDATORY artifact).** Append to
`ops/plans/<topic-slug>-integration-plan.md` (the plan file is a tracked `ops/` artifact, so the
ledger ships with the commit):

```markdown
## Convergence Ledger
| Region (file) | Gate | Round | Findings | Fixed | Clean rounds | Sealed? | Re-opened by (phase) | Re-open scope |
|---------------|------|-------|----------|-------|--------------|---------|----------------------|---------------|
| ch08-immune-dysfunction/ | G1 | R2 | 3 | 3 | 2 | yes | 6 (cite insertion) | diff+seam, scripted |
| hypothesis-registry.typ | G3 | R1 | 2 | 2 | 1 | no | — | — |
```

Update it at the end of every gate. It is (a) the seed for Phase 11a's round-1 review set, (b) the
payload of every continuation prompt, (c) the per-layer evidence base for Model Policy rule 2b
escalation and for the `SLOW-CONVERGENCE` flag. **Never park an open finding in the ledger.** A
region with an open finding is not converged and its gate has not finished (`AGENTS.md` findings
discipline — no debt ledger).

**Caps and escalation.** A gate stops at 2 consecutive clean rounds. At its cap with findings open,
STOP and report to the user: the finding class, rounds spent, and file list. Ask: (a) continue the
gate, (b) address as a Gate C topic, (c) roll the layer back to its checkpoint, (d) waive the gate
with a recorded reason. Never silently roll a finding forward into Phase 11.

**Gate C carry-forward.** A gate finding naming a missing mechanism/pathway/body of evidence
follows the Phase 11 Gate C protocol: ask the user — address inline, queue as
`/integrate-topic <gap>`, or ignore — and record in `ops/queued-topics.md`. Early detection is the
point: the queue discipline ("finish before starting") stops content from being generated on top of
the gap.

**Checkpoint pairing (rollback targets, see Git Checkpoint Protocol).** Pre-Phase-3 covers G1;
pre-Phase-5 covers G2; pre-Phase-6 covers G3; `wip/<topic-slug>-pre10a` covers G4. Gate rollback uses
the content-class rule (new files are deleted, modified files restored from the ref, shared files
restored per entry) — see **Rollback mechanism** in the Git Checkpoint Protocol.

**Mechanical classes are cleared at gates, not at Phase 11.** US spelling, formatting,
`@label`/`@sec:`/`@fig:` resolution, glossary-key presence, and the honesty-lint script run per
layer at G1 and G2. 11c is then a thin seam pass. If 11c returns a mechanical finding, record it in
the ledger as a gate omission (the G1/G2 mechanical sub-step did not run) — that is where the gap
must become visible, not a late-round fix that hides it.

**Deduplication (no double-check, no dropped check).**

| Check | Runs at | Effect on later phases |
|-------|---------|------------------------|
| Stage 1 citation-existence + Stage 2 fragment four-axis battery — **Phase 3 content** | G1 | Phase 5a runs the battery for Phase 5 content only + a 3-key spot-check over the union |
| Falsifiability of Phase 3 hypotheses | Phase 3 (inline) + G1 (independent) | 5a keeps the Phase 5 scope |
| Mechanical (spelling, formatting, labels/xrefs, glossary keys, honesty lint) | G1, G2 | 11c is a thin seam pass |
| Honesty-lint adjudication + Phase 9 flag fixes | G3 (inside Phase 9) | Phase 9 keeps metric computation |
| Cross-chapter seams (certainty agreement, terminology, xref web) | Phase 10 (unchanged) + 11a seam pass | G4 covers the 10a/10b tail Phase 10 cannot reach — it writes after Phase 10 runs |
| Adversarial depth on the assembled argument | Phase 11b (whole scope, unchanged) | Personas spend findings on the argument, not on defects the gates already fixed |

**Known friction, stated honestly.**
- Gates add four scoped passes. They cost `proxy/11-l-lieutenant` local time (zero quota, zero cash) and
  save Phase 11 rounds, fix-batch size, and re-reads of the union diff.
- Net-win condition is measured, not assumed: track Phase 11 rounds per pass, findings per Phase 11
  round, and mean files touched per finding. Baseline = the three most recent completed cycles. If
  Phase 11 rounds do not fall within three cycles, revert G2 and G4 and keep G1 and G3.
- Mid-pipeline fixers defend the draft they just wrote. The abstention and independence rules apply
  verbatim at gates: personas read files, the main session applies fixes, and a verdict is not
  sealed by the agent that produced it.
- Layer scope cannot see cross-layer defects. Phase 11 is not replaced and its criteria are not
  relaxed.
- Gates do not review tracking artifacts. `/review-convergence` stays banned on plan/subtree
  tracking documents (Phase 0 rule) — the ledger is a record, not publishable content.
- Per-gate `review-convergence` runs must name their checkpoint file
  `$XDG_RUNTIME_DIR/review-convergence-<topic-slug>-<gate>.md`. The single default path collides
  across the gates of one cycle.


## Phase 0 — Plan Maintenance

**Agent:** main session | **Model:** current

Before starting any other phase:

0a. **Rank preflight (mechanical, run FIRST):** `java ops/scripts/rank_check.java` — every `proxy/<rank>` referenced by the pipeline skills and agent frontmatters must resolve on the live proxy. FAIL (missing rank, unreachable proxy, unreadable key) → stop and report; a renamed/removed rank breaks invocations mid-cycle, and silent failure at Phase 1 is exactly what this gate prevents.

0. **Check deferred topics (`ops/deferred-topics.md`):** If the file exists, scan for topics whose trigger conditions may now be met. A deferred topic recorded as "would need ≥2 papers with certainty ≥0.40" may have accumulated qualifying papers since deferral. If any deferred topic's trigger condition is now satisfied → flag: "Topic `<slug>` was deferred on [date] for [reason]. Trigger condition now met. Reactivate?" Ask user before proceeding.

1. **Locate existing plan:** check `ops/plans/` for a plan file that covers this topic (by topic slug, disease name, or thematic group). A topic may be a row in an existing plan's tracking table rather than needing its own file.
2. **If found:** read the relevant plan file. Mark the topic row status as `🔵 in progress` in the tracking table. Proceed to step 4.
3. **If not found:** 
   - Standalone `/integrate-topic` with no brainstorm origin → plan file optional; skip to step 4.
   - **Recursive invocation** (this topic was queued by a parent cycle's Phase 4 brainstorm or Gate A/B/C — identifiable because the user or continuation prompt will state the parent topic) → create `ops/plans/<topic-slug>-integration-plan.md` — lightweight, tracking-focused (the pipeline detail lives in this skill, not the plan):
     - **Purpose** — one sentence: what topic, why it matters for ME/CFS
     - **Target chapters** — bullet list
     - **Pre-identified hypotheses** — bullet list with preliminary certainty, if any already known
      - **Tracking table** — columns: `# | Idea / hypothesis | Tier | Certainty | Status | Notes`; one row per brainstorm idea, status `⬜ pending`
      - **Certainty bump log** — empty at creation; populated by Phases 6 and 7. Table: `Hypothesis | Phase | Old cert | New cert | Δ | Reason`. This is the single source of truth for bump-rate enforcement — the per-cycle "one bump per hypothesis" guard checks this log before applying any new bump. Bump log entries also serve as the audit trail for the Phase 9 G-UNSUSTAINED-CERTAINTY flag (≥2 bumps in one cycle triggers the flag).
      - **Notes** — constraints, links to related plans, parent topic
      - **Convergence Ledger** — empty at creation; populated by gates G0–G4 and by Phase 11. Table: `Region (file) | Gate | Round | Findings | Fixed | Clean rounds | Sealed? | Re-opened by (phase) | Re-open scope`. See **Review Gates G0–G4**. It seeds Phase 11a's round-1 review set, drives the Re-open rule, and is carried by every continuation prompt.
   Then validate the plan file mechanically: all required fields present, no empty statuses. Tracking table must have at least one row — for recursive invocations, populate with the parent cycle's queued idea(s) as initial rows (status `⬜ pending`); for standalone invocations, the table may be empty at creation and populated after Phase 1. Do NOT run `/review-convergence` on a tracking document — it is a coordination artifact, not publishable content. Only proceed to Phase 1 when validation passes.
4. **After every subsequent phase**, update the tracking table row(s) and any notes in the plan:
   - Phase 1 → papers found, bib entries added, search log path
   - Phase 2 → synthesis verdict, evidence quality summary, integration decision (PROCEED / PARTIAL / REJECT / DEFER), standing epistemic checklist (#1–#6 status)
   - Phase 2.5 (**G0**) → rounds, findings fixed (certainty inflation / threshold justifications / caps completeness), decision confirmed; ledger updated
    - Phase 3 → environments added, chapters touched, standing epistemic checklist per-claim (#1–#6), population-relevance discount applied per paper
    - Phase 3b → N environments gated, M passed, K warnings, J blocked/reclassified
    - Phase 3.5 → N environments verified, M missing consequence fields added
    - Phase 3c (**G1**) → rounds, findings fixed by class (mechanical / citation battery / typst / adversarial), files certified; ledger updated
   - Phase 4 → brainstorm file path, idea count
    - Phase 4a → subtree file path, N nodes written, root index updated
     - Phase 5 → ideas integrated (by tier); ch30 tiers (full cascade / drug-indexed / citation only / none); queued topics from Gates A/B with one-line rationale
      - Phase 5d → N cascade branches traced, M drug→node pairs, K discriminating probes; trace at `ops/integration-guides/pathway-drug-trace-<slug>.md`; ch30 cascades modified (sec-01–sec-08 files and subsec-* directories); sec-12 entries updated/created; sec-09 convergence patterns added/updated; sec-13 matrix rows/columns added; pruned branches count
     - Phase 5c → differential entry generated for <medication> (inference certainty: H/M/L), ch24 sections modified
     - Phase 5g (**G2**) → rounds, findings fixed by class (cascade logic / 5c↔5d conflicts / sec-12+13 integrity / typst), files certified; ledger updated
     - Phase 5a → N hypotheses audited (K fully falsifiable, L weakly, M unfalsifiable fixed/flagged)
     - Phase 5z → N glossary entries added, M terms filtered; [skipped — no file modifications / ran clean]
    - Phase 6 → M matches examined, N adapted (R reinforced, T contradicted, A ambiguous, S deferred); bump log updated with K bumps
    - Phase 7 → R reinforcement pairs, F feed-in pairs, C conflict pairs, I independents; J certainty bumps, K reductions, L tensions flagged; bump log updated with J+K adjustments
   - Phase 8 → build status
   - Phase 9 → quality metrics summary, quality flags
    - Phase 9b (**G3**) → rounds, findings fixed by class (deletion dependents / bump legality / reclassification sync / contingencies / flags adjudicated); ledger updated
    - Phase 10 → cross-chapter coherence status
    - Phase 10a → synthesis environment added (label, chapter), environments condensed
    - Phase 10b → framing layers updated (abstract, ch16 intro, root cause sections, reading guide, ch13)
    - Phase 10c (**G4**) → rounds, findings fixed by class (propagation scope / synthesis constraints / overclaim), files certified; ledger updated
    - Phase 11 → review convergence status per pass; **Convergence Ledger** final state (region / gate / sealed)
   - Phase 12 → plan-record summary (integration summary, no changelog.typ)
   - Phase 13 → row status `✅ done`; Notes: integration guide path, chapters updated, commit hash

**Recursive application:** When a queued topic from Gates A/B/C starts its own `/integrate-topic` cycle, it must execute its own Phase 0 in full — write its own plan (or locate an existing one), validate it mechanically (same rule as step 3 above — no `/review-convergence` on tracking documents), then proceed. This applies at every depth of recursion. Also check `ops/plans/hypotheses-trees/hypotheses-trees.md`: if the parent topic's subtree file already has a row for this topic as a child node, read that node's usefulness scores and pre-identified certainty as starting context for Phase 1.

**Queue persistence:** Maintain `ops/queued-topics.md` — a persistent file listing all queued `/integrate-topic` cycles with: topic slug, parent topic, one-line rationale, gate source (A/B/C/scope-escalation), date queued. Update this file whenever a topic is queued or started. Context rotations must read this file to recover the queue.

**Report:** "Phase 0: plan located at `ops/plans/<file>` / created at `ops/plans/<file>` and validated mechanically."

---

## Phase 1 — Literature Research

**Agent:** `literature-integrator` | **Model:** `proxy/11-l-lieutenant` (see Model Policy) | **Execution:** foreground (must write files)

**Step 0 — Rival framings BEFORE search (MANDATORY):** Before any query is written, generate 3–4 rival framings/hypotheses of the topic — deliberately including the framing that CONTRADICTS the consensus view — and search each. Tag every included paper with the framing it was found under; record the framings and per-framing paper counts at the top of the search log. Rationale: a single framing is a single blind spot — searching only the consensus view anchors the synthesis and loses minority signal. This step is GENERATIVE and runs FIRST; it is distinct from adversarial refutation (Phase 11, at the end) and from checklist item #4 (alternative enumeration at claim level).

- Search PubMed, Google Scholar, preprint servers — include null results, contradicting evidence, and competing mechanisms:
  - Null/negative: "[topic] negative results", "[topic] failed replication", "[topic] meta-analysis null"
  - Competing: "[alternative mechanism] explains [phenomenon]", "[topic] vs [other mechanism]"
  - **Harm (MANDATORY for treatment topics):** "[drug/intervention] adverse effects", "[drug/intervention] contraindications", "[drug/intervention] ME/CFS safety"
  - **Indirect biochemical/systemic links (MANDATORY):** Not just direct "[topic] AND ME/CFS" — also map what the topic *does* biochemically (its mechanism of action, its downstream effects, the pathways it touches) and search for those mechanisms in ME/CFS. A biomarker/drug/antibody/etc. may lack direct ME/CFS studies but its known biochemistry may intersect with documented ME/CFS pathophysiology. Search pattern: "[downstream effect] ME/CFS", "[pathway touched by topic] chronic fatigue", "[biochemical consequence] myalgic encephalomyelitis". Examples: RF → search "immune complex complement ME/CFS" and "cryoglobulin fatigue" and "Fc receptor chronic fatigue" because RF forms IgG ICs that activate complement, engage FcγRs, and can precipitate as cryoglobulins — all biochemically downstream of the topic even if RF itself isn't named. Document the logic: "Topic X does Y (literature: @ref); searched for 'Y AND ME/CFS' → N results."
- Target 5–15 papers (peer-reviewed preferred; preprints if recent + relevant)
- Per paper: evaluate quality (sample size, design, journal, replication status)

### Phase 1 PDF acquisition and filing (MANDATORY)

Every INCLUDED paper (Phase 1 set + the driving paper) gets a full-text PDF on disk. Abstract-only is a FAIL, not a fallback.

**Step A — resolve the OA link.** DOI → Crossref/Unpaywall → publisher PDF → PMC (`europepmc.org/api/fulltextRepo`/`PMC<id>`) → preprint server. J Transl Med / BMC / Frontiers / MDPI / Nature OA serve PDFs directly.

**Step B — download.** Try in this order; stop at the first success:
1. `curl -sSL -A "<browser UA>" -o tmp.pdf "<publisher-pdf-url>"` then `file tmp.pdf` — must report PDF and `pdfinfo` page count ≥ 2.
2. PMC: `https://europepmc.org/articles/PMC<id>?pdf=render` or `https://pmc.ncbi.nlm.nih.gov/articles/PMC<id>/pdf/`.
3. **BrowserOS neo** (when 1–2 return an HTML bot-check/challenge page, or the publisher needs JS):
   - `browseros-neo` `tabs` action=`new` with the article URL (do not hijack the user's tab)
   - dismiss cookie/consent banners, then `snapshot`, then click the PDF/Download link
   - read the finished download path (default `~/Downloads/<name>.pdf`), then `mv` it into the target folder
   - verify with `file` + `pdfinfo` before accepting; a 3 KB HTML file is a challenge page, not a PDF
4. If all three fail → record `PDF unavailable — <publisher> challenge` in the search log and mark the paper abstract-only. This is the ONLY accepted fallback, and it must be recorded per paper.

**Step C — file it (naming contract).** `Literature/` folder == PDF stem == bib key:

```
Literature/<category>/<AuthorYEARkeyword>/<AuthorYEARkeyword>.pdf
```

- `<AuthorYEARkeyword>` = the exact key written to `bib/<topic-area>.bib` (surname capitalized, no spaces/punctuation/Unicode). Never use a DOI, article number, or platform ID as the filename.
- `<category>` = the existing thematic subfolder that fits the paper's domain (`biomarkers/`, `immune-dysfunction/`, `neurological/`, `endocrine/`, `genetics/`, `epidemiology/`, `comorbidities/`, `clinical-studies/`, `treatments/`, `mechanisms/`, `pathophysiology/`, `reviews/`, `clinical-guidelines/`, `sociology/`, `severe-care/`, `severity-prognosis/`, `pediatric-insights/`, `respiratory/`, `tissue-level-findings/`, `cross-paper-synthesis/`). `ls Literature/` first — reuse before creating a new folder.
- Existing paper folder (with `abstract.txt`/`notes.md`) → reuse it; never create a second folder under a different name.
- The PDF is a source artifact → it IS committed in Phase 13 (only build-generated PDFs are excluded).

**Step D — sidecar.** Write `abstract.txt` (abstract + title/authors/journal/DOI/PMID/URL/retrieved date) in the same folder. `notes.md` only when the integration guide needs per-paper notes.

**Step E — verify.** `ls -l Literature/<category>/<key>/<key>.pdf` non-empty + `pdfinfo` pages ≥ 2 + `pdftotext` returns the paper's own title. Register the URL in `registry/scrape-registry.md`.

**Report line:** "PDFs filed: N/M papers — `<key>` → `Literature/<category>/<key>/<key>.pdf` (…); PDF unavailable: [papers + reason]."

- Add entries to the **topic-appropriate split bib file** under `src/main/typst/mecfs/bib/<topic-area>.bib` (e.g. `bib/immune.bib`, `bib/treatments.bib`, `bib/vascular.bib`). **There is NO `references.bib`** — the build wires every `bib/*.bib` file into the `#bibliography((...))` tuple in `loth2026-mecfs.typ` (read that tuple for the current list; do not assume a count). Entries written outside these listed files are invisible to the build → every `@Citation` to them silently fails. If a topic has no matching file, add to `bib/general.bib` (do NOT create a new `.bib` without also adding it to the `#bibliography(...)` tuple in `loth2026-mecfs.typ`).
  - Standard BibTeX fields + `certainty = {0.XX}` + `research_stream = {topic-slug}` + `tier = {guideline|meta-analysis|systematic-review|rct|non-randomized|prospective|retrospective|case-series|case-report|animal|in-vitro|in-silico|narrative|preprint|unknown}` (deterministic evidence tier — see ladder below; applies to NEW entries; existing entries get a tier lazily when Phase 6 overlap touches them)
  - **Bib key convention (MANDATORY):** Format `AuthorYEARkeyword` — surname capitalized, no spaces/punctuation/Unicode (e.g. `Batham2024MECFSAutoimmunity`, `Sotzny2022postcovid`, `Loebel2016`). This matches the existing corpus (~91% of keys contain uppercase). Do **NOT** lowercase or "normalize" keys — mixed case is the convention. Phase 1 report includes a "bib keys produced" list, but it is advisory only.
  - **Bib is ground truth (MANDATORY, HARD):** The agent's key list HAS been observed to contain typos/omissions. The `.bib` file is the ONLY authority. Before Phase 3 writes any `@` reference, extract the actual keys from the bib (`grep '^@' bib/<file>.bib` or `awk '/^@/{print} /research_stream = \{<slug>\}/{print}' bib/<file>.bib`) and cite ONLY verified keys — preserving their exact case. At each build check, confirm every `@CiteKey` in new `.typ` files is present in the bib (grep each key). Never transcribe or re-case keys from the report.
- Add annotated entries to `src/main/typst/mecfs/appendices/appendix-h-annotated-bibliography.typ`:
  ```
  === AuthorYear — Short Title
      / *Full Citation:*: ...
      / *DOI:*: ...
      / *Key Findings:*:
          - finding 1
          - finding 2
      / *Conclusion:*: ...
      / *Limitations:*: ...
  ```
- Check `registry/scrape-registry.md` before scraping any URL; update after

### Search Log (MANDATORY)

Write `ops/research/search-log-<topic-slug>-<date>.md`:

```markdown
# Search Log: <Topic>

## Queries

| # | Database | Query string | Hits | Screened | Included | Date |
|---|----------|-------------|------|----------|----------|------|

## Inclusion Criteria
- <criteria 1>
- <criteria 2>

## Exclusion Criteria
- <criteria 1>
- <criteria 2>

## Flow
- Total hits: N
- After deduplication: N
- After title/abstract screen: N
- After full-text review: N
- Final included: N
- Excluded with reasons: (table or list)

## Search Terms by Database
- PubMed MeSH: ...
- Scholar exact phrases: ...
- Preprint servers: ...

## Coverage Declaration (audited artifact — declares the search's blind spots)
- Opened: <each database / registry / language actually queried>
- Not opened: <declared gaps — e.g. non-EN literature, gray literature, trial registries (CT.gov / EU CTR / ISRCTN) — each with reason>
```

**Purpose:** Reproducibility — a second run with the same queries should find the same papers. Selection bias is visible via the exclusion log.

**Certainty scale** (ordinal heuristic — produces coarse bands, not precise values; treat any certainty value as ±0.10 approximate):

| Factor | High (0.7–1.0) | Medium (0.4–0.69) | Low (0.0–0.39) |
|--------|---------------|-------------------|----------------|
| Sample size | n > 100 | n = 20–100 | n < 20 |
| Publication | Top journal | Peer-reviewed | Preprint |
| Replication | Independent | Single study | Contradicted |
| Methodology | Rigorous | Adequate | Flawed |

**Limitation:** This scale measures *research quality*, not clinical significance, effect size, or patient relevance. High-certainty animal studies ≠ clinical evidence. The certainty value gates procedural decisions in this pipeline; it does not represent clinical confidence.

**Evidence tier (deterministic, per paper — fail-closed):** Assignment order: (1) registry signals are authoritative — PubMed publication type / MeSH Animals / Humans; (2) explicit questionnaire second; (3) keyword lexicon can only DOWNGRADE a tier, never upgrade. Insufficient signals → `unknown`. A model-assigned tier sits beside the registry tier only to expose disagreement — never to override it. Certainty above the tier cap is lowered to the cap, noted in the environment: `(tier: case-report → cap 0.45)`.

| Tier (max → min) | Certainty cap |
|---|---|
| guideline > meta-analysis > systematic review | none |
| RCT | 0.85 |
| non-randomized trial | 0.70 |
| prospective / retrospective cohort | 0.60 |
| case series / case report | 0.45 |
| animal / in vitro / in silico | 0.40 (population discount applies on top) |
| narrative review / preprint | 0.50 (preprint also counts as unreplicated) |
| unknown | 0.40 (fail-closed) |

**Population-relevance discount (MANDATORY — applied at Phase 2 before integration decision):**

The raw certainty from the scale above measures study quality. It does not measure relevance to the ME/CFS population. Before Phase 2's integration decision, apply a population-relevance weight:

| Population | Weight | Rationale |
|------------|--------|-----------|
| ME/CFS cohort | 1.00 | Directly study the target population |
| Long COVID / post-viral fatigue | 0.85 | Strong mechanistic overlap; post-infectious precedent |
| Fibromyalgia / POTS / comorbid condition | 0.80 | Shared features but distinct diagnosis; may not generalize |
| General population / healthy volunteers | 0.75 | General biology; may not hold in chronic illness |
| Other disease model (animal) | 0.50 | Cross-species inference; translation gap |
| In vitro / cell culture | 0.40 | No organism-level validation |
| In silico / computational only | 0.30 | No empirical validation |

**Application:** `discounted_certainty = raw_certainty × population_weight` (round to 2 decimal places, minimum 0.05). The discounted certainty is used in Phase 2 integration decision (PROCEED thresholds) and Phase 3 environment-type selection (`#hypothesis` vs `#speculation`). The raw certainty and population weight are retained in the environment body: "`(Raw certainty: 0.70, from general population → discounted to 0.52.)`"

**Example:** A well-replicated general-population study (n=500, top journal, replicated → raw cert 0.80) → discounted 0.80 × 0.75 = 0.60. This falls from "high-certainty hypothesis" to "medium-certainty speculation" territory, accurately reflecting the translation gap.

**Report:** Phase 1 report must list raw cert + population weight + discounted cert per paper. Phase 2 synthesis uses the highest discounted cert across papers for the PROCEED threshold (not the average — a single strong ME/CFS-specific paper can outweigh many general-population ones).

**Guard — Zero papers:** Zero papers found → stop; report: "Phase 1: No papers found. Reasons: too niche / search terms need refinement / literature sparse." Ask user: expand search terms, or abandon topic.

**Guard — Uniformly null evidence:** If all included papers report null results, failed replications, or conclude "no relationship to ME/CFS" → report: "Phase 1: N papers found, all null/negative. Evidence does not support this mechanism." Options: (a) integrate as `#limitation` or `#open-question` documenting the null evidence, (b) abandon topic. Do NOT proceed to brainstorming about a mechanism the evidence rejects.

**Output:** Literature summary in `ops/research/` + annotated bib entries + `bib/<topic-area>.bib` updates + search log (`ops/research/`). (See `ops/AGENTS.md` for folder conventions.)
**Report:** "Phase 1 complete: N papers found, M added to bib (`bib/<topic>.bib`), annotated bib updated, search log at `ops/research/search-log-<slug>-<date>.md`. Bib keys (VERIFIED against bib via awk, not transcribed): [list]. Any report/bib key mismatches noted. Rival framings searched: [F1..Fn], papers per framing: [counts]. Coverage declaration: opened [X]; not opened [Y]."

---

## Phase 2 — Evidence Synthesis and Integration Decision

**Agent:** main session | **Model:** current

**Purpose:** Validate Phase 1 outputs. Decide whether to integrate, reject, or partially integrate. Prevent incoherent narratives from propagating into the paper.

Read all Phase 1 outputs. Produce a synthesis assessment:

### Synthesis Steps

1. **Evidence landscape summary:**
   - What's strong (certainty ≥ 0.60, replicated, large n)?
   - What's weak (certainty < 0.40, single study, small n)?
   - What's missing (expected evidence that wasn't found)?
   - What's null (papers that found no effect)?
   - **What indirect biochemical/systemic links exist?** — Papers that don't study the topic directly but document downstream mechanisms of the topic in ME/CFS or related conditions. These are scored under Phase 1's indirect-link search. Summarize: "N indirect papers found linking [topic's biochemistry] to [ME/CFS-relevant mechanism/pathway]. Key connections: [list]." This column is critical for topics with zero direct studies — the integration decision must weigh indirect biochemical plausibility against the direct evidence vacuum.

2. **Internal contradiction detection:**
   - Do any included papers contradict each other?
   - If yes: document each contradiction (Paper A claims X, Paper B claims Y)
   - Determine: is the contradiction resolvable (methodological differences, different populations) or fundamental (same conditions, opposite results)?
   - **Gate:** If fundamental contradiction exists → decide framing before Phase 3 writes anything. Options: present both sides as `#open-question`, weight toward higher-certainty paper, or flag for user decision.
   - **Band rule:** If the certainty difference between contradicting papers is ≤ 0.15 (within the ±0.10 measurement uncertainty), treat as indistinguishable — default to presenting both sides as `#open-question`, not weighting toward either.

2a. **Convergence audit (anti-inflation):** Synthesis language of the form "several sources converge" / "multiple studies agree" requires that EACH source was opened and carries its own content. Sources that cite each other count ONCE — three papers citing the same original are ONE source. For a term suddenly exploding in the literature, ask "what was this called before?" and verify the skeptic and the interested party were searched, not only proponents. Inflated convergence is reformulated as: "headline repeated in N places, M opened."

2b. **PRISMA-lite decision gate:** This phase's output supports an integration decision, so the evidence base must be auditable. Full tier = all six: PICO-formulated question · reproducible search string + date (from the search log) · inclusion/exclusion criteria PRE-registered (if the log shows criteria written after screening → flag ⚠ post-hoc criteria) · screening flow with counts · included table with primary citations · limitations stated. Lite tier (search log alone) is acceptable only for reinforcement-only updates of existing content. Missing pieces → decision is marked "not auditable"; fix the log before deciding.

3. **Evidence summary** (replaces "narrative arc" — the summary describes the evidence; it does not prescribe how to frame integration):
   - What does this evidence establish? (one paragraph)
   - What is the strongest mechanistic claim supportable?
   - What must remain speculative?
   - What does the evidence *not* support (null findings, failed mechanisms)?
   - Which chapters will be the primary integration targets?

4. **Clinical relevance assessment:**
    - Does this topic have direct implications for patient care?
    - If treatment-related: is there human dosing data? Effect size data? Safety data?
    - Is the evidence preclinical only, general-population only, or ME/CFS-specific?
    - **Patient subset applicability:** Which severity levels does this apply to (mild / moderate / severe / very severe)? If not specified in the evidence → state explicitly: "severity applicability unknown."
    - **Off-label clinical experience:** If applicable, note: "Off-label clinical experience: [present — see checklist #6 / none]." Clinical relevance assessment accounts for both published evidence AND off-label experience when the latter meets checklist #6 criteria (preclinical rationale + case series, clinician consensus, patient-reported outcomes).
    - Summary: "Clinical relevance: [HIGH — actionable for clinicians / MEDIUM — mechanistic context for treatment decisions / LOW — research-only / NONE — purely theoretical]. Subset: [mild/moderate/severe/very severe/all/unknown]."
    - **Healing relevance (KPI field):** Which concrete decision could this topic change for the patient-author? One of: `treatment choice` / `diagnostic` / `pacing·management` / `none — knowledge only`. Recorded in the plan tracking table; tallied across completed integrations as the distance-to-goal metric (quarterly).

5. **Integration decision** (MANDATORY — explicit outcome). **Evaluate in order; first matching row wins:**

   | Decision | Criteria | Action |
   |----------|----------|--------|
   | **REJECT** | All evidence is null, OR (0 papers with certainty ≥ 0.40 AND no paper with certainty ≥ 0.60), OR evidence actively contradicts the topic's premise | Stop. Write a `#limitation` or `#open-question` in the appropriate chapter documenting why the evidence does not support this mechanism. **Run a mini-build check** (`git add <file>` then `nix build`) on the limitation text only — catches Typst-breaking syntax before commit. Update plan: status `🚫 rejected`. If a subtree file exists for this topic, update its status. If this is a recursive invocation, update the parent topic's subtree node status from `⏭️` to `🚫`. Then skip to Phase 8 (build verification) → Phase 12 (record the rejection with reason and evidence summary in the plan) → Phase 13 (commit). Phases 3–7, 9–11 are skipped. Report to user. |
    | **DEFER** | Insufficient evidence to decide — literature sparse but not null. **Before applying: verify zero meaningful indirect pathway evidence exists.** If the topic's known biochemistry intersects with mechanisms documented in ME/CFS (Phase 1 indirect-link search returned ≥2 papers with certainty ≥0.40), and those intersections support a testable mechanistic model → do NOT defer; override to PARTIAL (for speculative indirect evidence) or PROCEED (if indirect evidence is strong) and document the override rationale. If indirect links were searched and returned null/absent → DEFER applies. | Stop. Update plan: status `↩️ deferred`. If a subtree file exists for this topic, update its status. If this is a recursive invocation, update the parent topic's subtree node status from `⏭️` to `↩️`. **Write to `ops/deferred-topics.md`:** topic slug, date deferred, evidence summary, and the threshold evidence that would move it to PROCEED (e.g., "≥2 papers with discounted certainty ≥0.40"). **Write a minimal plan record** (Phase 12 light): "Deferred: [topic] — insufficient evidence." Then Phase 13 (commit plan file + deferred-topics). Report to user. |
   | **PARTIAL** | Some evidence supports integration but >50% of papers have certainty <0.40 (even if one paper has certainty ≥ 0.60), OR evidence is mixed (some supporting, some null) | Proceed with `#speculation`/`#open-question` environments only — this cap applies across ALL downstream phases (3, 5, 7): no `#hypothesis` or `#fhypothesis` environments even if individual idea certainty ≥ 0.45 or if a Phase 7 bump crosses 0.45. Brainstorm limited to categories 1–2 (hypotheses, research directions) and 10–12 (critical categories). Categories 3–9 (drug/supplement/intervention ideas) are deferred because weak evidence for the mechanism makes therapeutic brainstorming premature — ideas without a validated target risk misleading readers. Flag as `WEAK-EVIDENCE` preemptively. |
   | **PROCEED** | ≥2 papers with certainty ≥ 0.40, OR ≥1 paper with certainty ≥ 0.60; evidence is not uniformly null; AND ≤50% of papers have certainty <0.40 | Continue to Phase 3 |

   **Guard:** PARTIAL decision → this will trigger `WEAK-EVIDENCE` flag in Phase 9. Phase 9's trigger condition is: "Phase 2 decision was PARTIAL, OR >50% of papers have certainty <0.40" — either condition alone fires the flag. This is by design — the sufficiency gate and quality flag are aligned.

   **Active-caps checklist (MANDATORY — write into the plan file):** The integration decision sets caps that apply across ALL downstream phases and are easy to violate (they are restated in Phases 4, 5, 7, 9). To make them a gate rather than a memory test, Phase 2 MUST write a `## Active Caps` block into `ops/plans/<topic-slug>-integration-plan.md`. Each downstream phase reads it and confirms compliance in its report. Template:

   ```markdown
   ## Active Caps (set by Phase 2 — decision: <DECISION>)
   - Environments allowed: <all | speculation/open-question/limitation ONLY (PARTIAL)>
   - #hypothesis / #fhypothesis: <allowed | FORBIDDEN even if idea cert ≥0.45 or Phase 7 bump crosses 0.45 (PARTIAL)>
   - Brainstorm categories (Phase 4): <all 1–12 | 1–2 + 10–12 ONLY (PARTIAL — skip 3–9)>
   - Certainty bumps (Phases 6–7): <per normal rules | capped: no bump may cross 0.45 (PARTIAL)>
   - Phase 9 flags pre-fired: <none | WEAK-EVIDENCE (PARTIAL)>
   ```
   For PROCEED, write the block with "all"/"allowed"/"none" so downstream phases still have an explicit reference. For REJECT/DEFER, no caps block needed (cycle ends at Phase 2).

**Output:** `tmp/synthesis-<topic-slug>-<date>.md`
**Report:** "Phase 2 complete: N papers strong, M weak, K null, J missing. Decision: [PROCEED / PARTIAL / REJECT / DEFER]. Clinical relevance: [HIGH/MEDIUM/LOW/NONE]. Healing relevance: [treatment choice/diagnostic/pacing·management/none]. Contradictions: [none / N pairs]. Decision auditability: [PRISMA-lite complete / ⚠ gaps: ...]. Standing epistemic checklist: [#1 ✓/⚠/N/A] / [#2 ✓/⚠/N/A] / [#3 ✓/⚠/N/A] / [#4 ✓/⚠/N/A] / [#5 ✓/⚠/N/A] / [#6 ✓/⚠/N/A] / [#7 ✓/⚠/N/A]."

---

## Phase 2.5 — Gate G0: Decision Review (before Phase 3 writes anything)

**Agent:** main session + `cynic-auditor` + `sophist-auditor` (read-only) | **Model:** `proxy/11-l-lieutenant`

**Scope:** `tmp/synthesis-<topic-slug>-<date>.md`, `ops/research/search-log-<topic-slug>-<date>.md`, and the `## Active Caps` block in the plan. No `.typ` file is in scope — the paper has not been touched. Run `/review-convergence` on these files (Markdown scope: no `nix build` validation step, per the skill's own rule). Name the checkpoint `review-convergence-<topic-slug>-G0.md`.

**Phase 0 ban, reconciled:** Phase 0 forbids `/review-convergence` on *tracking* documents (tracking table, statuses, subtree nodes — coordination artifacts, not publishable content). G0 reads the `## Active Caps` block as **decision text** because the caps are the enforceable output of the decision; findings are fixed in the plan file, and the pass does not audit the tracking table's formatting or statuses. The ban keeps its full force: no convergence loop runs on a plan's tracking table, at any gate.

**Why here, before Phase 3:** every downstream number is a function of this file. Discounted certainty from Phase 2 sets the environment type (0.45), the Phase 5 triage tier (0.45 — which decides whether Tier-1 sub-research and a full ch30 cascade run at all), the ch30 chapter-integration gates (0.30 / 0.10), the Phase 6 evidence floor (0.40 / 0.60 / 0.70), and the Phase 9 `WEAK-EVIDENCE` flag. A 0.05 certainty error here is a one-line fix. The same error discovered at Phase 11 has already flipped environment types, triage tiers, cascade gates, and certainty bumps across the corpus, and has been propagated into the `#synthesis` box and the framing layers.

**Checks (adversarial, on the decision itself):**

1. **Certainty inflation** — shared-cohort papers counted as independent replications (Instruction B); "several sources converge" where the sources cite each other (Phase 2 step 2a: sources that cite each other count once); tier caps breached (case-report 0.45, animal/in-vitro 0.40, preprint 0.50, unknown 0.40); population-relevance discount omitted.
2. **Threshold proximity** — any discounted certainty within 0.05 of a gate threshold (0.40, 0.45, 0.60, 0.70) requires a written justification for which side of the threshold it lands on and why. Borderline values must not decide a tier, an environment type, or a cascade gate silently.
3. **Post-hoc criteria** — inclusion/exclusion criteria written after screening (PRISMA-lite ⚠): confirm the log dates, not the prose.
4. **Decision-rule order** — first matching row wins (REJECT → DEFER → PARTIAL → PROCEED). For DEFER: confirm the indirect-evidence override was evaluated before deferring (≥2 indirect papers with certainty ≥0.40 → override to PARTIAL/PROCEED, documented).
5. **Framing balance** — the rival framing from Phase 1 Step 0 that contradicts the consensus is present in the evidence summary, not dropped from it. Null findings are listed.
6. **Caps completeness** — `## Active Caps` present and complete (PROCEED: "all/allowed/none"); the PARTIAL environment cap, brainstorm-category cap, and bump cap are stated as text, not implied.
7. **REJECT/DEFER branch** — G0 runs on these decisions too: the rejection rationale and the DEFER threshold evidence are the decision under review.

**Gate:** the decision is not actionable until G0 is clean. Phase 3 does not write from an unreviewed decision; Phase 4 does not brainstorm from it.

**Report:** "Phase 2.5 (G0) complete: N rounds, M findings fixed (certainty inflation: a, threshold justifications: b, criteria auditability: c, caps: d). Decision confirmed: <DECISION>. Ledger updated."

---

## Phase 3 — Content Development and Integration

**Agent:** main session | **Model:** current

Read Phase 2 synthesis. Use the evidence summary and contradiction framing to guide integration — do not impose a predetermined narrative; let the evidence structure determine emphasis. Before writing any content, verify each item on the Standing Epistemic Checklist (#1–#7) against the available evidence. Per finding, determine integration target:

**Fragment rule (feeds Phase 5a Stage 2):** While writing (Phase 3) **and while adapting (Phases 6–7 — an adaptation that introduces or alters a quantitative claim stores its fragment the same session, or the adaptation is not done)**, every QUANTITATIVE claim (number, percentage, dose, N, effect size, p-value) taken from a cited source must have its supporting fragment stored the same session: append to `ops/research/fragments-<topic-slug>-<date>.md` one line per claim — `@CiteKey | figure(s) | "literal quoted fragment ≥15 chars" | page/section`. Translations and summaries are copies, never truth — quote from the original text. Phase 5a greps these fragments against the source and refutes mismatched claims; a figure without a fragment is an unverified figure (blocking for new content this cycle). **Phase 9 re-runs the drift check on the full ledger** — adaptations wrote fragments after 5a ran, so 5a's verification does not cover them; the Phase 9 re-run closes that gap (see the metrics section).

**Chapter mapping:**
- Pathophysiology mechanisms → Part 2 (ch06–ch16) | ch30 cascade sections (hypothesis tracing — see ch30 category router below)
- Treatment/interventions → Part 3 (ch14a–ch19) | ch30 sec-12 (medication reference) | ch30 sec-13 (pharmacodiagnostic matrix update)
- Biomarkers/diagnostics → Part 2 (ch20) | Part 4 (ch22–ch25)
- Clinical features/symptoms → Part 1 (ch02–ch05)
- Research questions/hypotheses → Part 4 | hypothesis registry
- Cross-disease comparisons → ch14d | ch13
- Medication → ch30 sec-12 (pharmacodiagnostic compendium entry, alphabetical) | ch30 sec-13 (update response matrix row if drug has differential diagnostic value)
- Any mechanistic claim with a specifiable causal chain (≥3 biochemical steps + at least one drug interception point) → ch30 cascade section (route via ch30 Category Router below) AND ch30 sec-12 (per-drug entries)

**ch30 Category Router (MANDATORY — run for every mechanistic claim integrated in Phase 3):**

Determine which ch30 sec-* category the mechanism falls into. This gates whether a new subsection file is created or whether the mechanism is placed inline in an existing cascade section. **This mapping is approximate — mechanisms may genuinely span categories or fit none. Document placement rationale whenever defaulting or edge-casing (required in Phase 5d Step 1 rationale field).**

GATE DECISION: if the mechanism has a specifiable causal chain with ≥3 biochemical steps and at least one existing ch30 sec-12 drug that plausibly intercepts → write a stand-alone `==== Cascade: <Title>` entry in a file under the correct sec-*/subsec-*/ directory (Phase 5d handles the writing). If the mechanism is purely correlational or has no drug interception point → the mechanism is cited inline in existing ch30 content but does not get a standalone cascade entry.

| Mechanism domain | ch30 section | Subsection suffix pattern |
|-----------------|-------------|--------------------------|
| Ion channel (TRP, Piezo, Na/K, Ca, ASIC, K2P, P2X, nAChR) | sec-01 | `subsec-*` or `sec-01-<new-subnum>/` |
| Mitochondrial (ETC, PDH, NAD, WASF3, metabolic trap, iron-redox) | sec-02 | `subsec-*` or `sec-02-<new-subnum>/` |
| Autoimmune (GPCR-AAB, ANA, cytokine-autoAb, complement, FcR) | sec-03 | `subsec-*` or `sec-03-<new-subnum>/` |
| Neuroinflammatory (microglia, brainstem, glymphatic, BBB, vagus) | sec-04 | `subsec-*` or `sec-04-<new-subnum>/` |
| Connective tissue (collagen, HIF-1, CCI, EDS, elastin, matrix) | sec-05 | `subsec-*` or `sec-05-<new-subnum>/` |
| Autonomic (POTS, vagal, sympathetic, orthostatic, NE signaling) | sec-06 | `subsec-*` or `sec-06-<new-subnum>/` |
| Integrative / multi-system / energy-triage | sec-08 | `subsec-*` or `sec-08-<new-subnum>/` |
| Cross-disease parallel / comparative pathophysiology | sec-09 | `subsec-*` under `sec-09-cross-hypothesis-convergence-patterns/` |
| None of the above | sec-08 | Default: file under integrative models; add a note in the cascade trace explaining placement rationale |

**Edge case — mechanism spans multiple categories:** If the mechanism genuinely bridges two categories (e.g., ion channel → mitochondrial downstream), place in the category of the *most proximal rate-limiting step*. Cross-reference the other category in the cascade text: "See @sec:<other-section> for the receptor-level steps upstream of this node."

**When to create a new directory vs inline (heuristic):** If the mechanism constitutes a distinct hypothesis with its own literature base (≥2 PMIDs) → create a new `subsec-<NN>-<snake-case-title>/` directory under the correct sec-*. If the mechanism is an extension of an existing cascade's branch → add inline as a `====` subsection within that cascade's file. This is a heuristic, not a deduction — a novel mechanism with 1 PMID may still warrant its own directory if structurally distinct; a 3-PMID extension of an existing cascade may belong inline. Operator judgment overrides the PMID count. Phase 5d decision framework (see below) formalizes this.

**sec-12 medication routing (for medication/integration topics):** Every drug, supplement, or intervention discussed MUST be checked for an existing sec-12 entry. If no entry exists AND the drug has differential diagnostic value (response/non-response/side-effects are mechanistically informative) → add an alphabetical entry per Phase 5d's sec-12 format. If the drug has zero differential diagnostic value (purely symptomatic, no known mechanism) → citation goes into treatment chapter only; sec-12 entry is optional.

**Environment selection:**

| Content type | Environment |
|-------------|-------------|
| Novel discovery, well-supported | `#achievement(title: [Title])[ ... ]` |
| Hypothesis (certainty ≥ 0.45) | `#hypothesis(title: [Title])[ ... ]` |
| Hypothesis (certainty ≥ 0.45, equally-evidenced competing mechanism) | `#open-question(title: [Title])[ ... ]` — override per `@rule:competing-mechanism-elevation` (Standing Epistemic Checklist #4: when a competing mechanism is equally well-evidenced — certainty diff ≤ 0.10, comparable methodology — the claim is elevated to `#open-question` rather than `#hypothesis`) |
| Hypothesis with explicit falsifiability fields | `#fhypothesis(title: [...], falsifiability: "...", justification: "...")[ ... ]` |
| Speculation (certainty < 0.45) | `#speculation(title: [Title])[ ... ]` |
| Testable prediction | `#prediction(title: [Title])[ ... ]` |
| Clinical finding | `#clinical-finding(title: [Title])[ ... ]` |
| Clinical finding (off-label clinical experience) | `#clinical-finding(title: [Title])[ ... ]` — checklist #6: preclinical rationale + accumulated off-label clinical experience (case series, clinician consensus, patient-reported outcomes) qualifies as `#clinical-finding` with certainty ≤ cap, not `#speculation` |
| Safety/risk | `#practical-warning(title: [Title])[ ... ]` or `#warning-env(title: [Title])[ ... ]` |
| Open research question | `#open-question(title: [Title])[ ... ]` |
| Limitation | `#limitation(title: [Title])[ ... ]` |
| Background prose | regular paragraph with `@CitationKey` |

**Environment names and invocation form (verified 2026-12-08, typst 0.14.2, against `src/main/typst/mecfs/shared/environments.typ`):**
- The file's `#let` exports are the only legal names. Regenerate before writing: `grep -oE '^#let [a-z0-9-]+' src/main/typst/mecfs/shared/environments.typ`.
- Form is `#name(title: [Title])[ body ]` — **one** content argument, title passed by name. `#name[Title][ body ]` fails: `error: unexpected argument`. `#fhypothesis` also takes named `falsifiability:` and `justification:`.
- No `-box` aliases and no `-star` variants exist. `hypothesis-box`, `warning-box`, `requirement-box`, `axiom-box`, `assumption-box`, `protocol-box`, `continuation-box`, `keypoint`, `model-unique`, and every `*-star` name fail: `error: unknown variable`. The unnumbered sibling is `<name>-unnumbered` (`warning-env` → `warning-unnumbered`). Names in this file map to exports; if a name here is absent from the export list, the export list wins.

**For every new hypothesis, speculation, prediction, or open-question:**
- Add entry to `src/main/typst/mecfs/part4-research/hypothesis-registry.typ` (match existing format)
  - **Registry multi-table-block caution:** the registry contains several dated `#table()` blocks each under a `=` heading. When adding a new dated block, write a COMPLETE block: `= Entries added <date>: <topic>` heading, then `#table(...)` with its own column spec + header row + your rows + closing `)`. Do NOT let your rows merge into an adjacent block or drop the next block's header. After editing, verify each existing `=` heading still has its own `#table(` opener and closing `)` (a build pass confirms bracket balance, but a dropped header compiles silently — visually confirm the seam).

**Integration rules:**
- Every mechanistic claim → `@CitationKey`
- Explicit certainty assessment in every environment
- Limitations for all findings
- Note replication status (fully / partially / not yet replicated)
- Never present mechanistic hypothesis as clinical recommendation
- Treatment content: use `#warning-env` or `#limitation` to flag hypothetical rationale
- Add cross-references (`@sec:related-section`, `@fig:diagram-label`) where relevant (Typst: `@` = citations + cross-references; difference is what the label resolves to)
- **Contradiction framing:** If Phase 2 identified contradictions, integrate both sides using the framing decided in Phase 2 (open-question, weighted, or user-decided)
- **Falsifiability:** Every `#hypothesis`, `#fhypothesis`, and `#speculation` written in Phase 3 must include a falsifiable prediction, same as Phase 5's inline requirement. If unfalsifiable: retain the environment type and certainty; add explicit note "Critique: structurally unfalsifiable." Only reclassify to `#open-question` if the claim is also poorly evidenced (certainty < 0.30). This rule is consistent with Phase 5a's reclassification constraint.
- **Clinical labelling:** Every treatment-related environment must state whether the evidence is preclinical, general-population, or ME/CFS-specific. If `#clinical-finding` is used, state the evidence type: case report, observational study, RCT, meta-analysis, or expert opinion.
- **Severity applicability (UNIVERSAL — not just Part 3):** ALL clinical findings, biomarkers, treatment claims, and symptom-related environments must state severity applicability (mild / moderate / severe / very severe). If evidence doesn't specify: `(Severity applicability: unknown — study population not stratified by severity.)` This applies across ALL chapters, not just treatment chapters. A biomarker finding in ch20 that doesn't specify whether it applies to severe patients is incomplete.
- **Non-specialist consequence (MANDATORY):** Every `#hypothesis`, `#fhypothesis`, `#speculation`, `#synthesis`, `#achievement`, `#clinical-finding`, `#prediction`, `#open-question`, and `#limitation` must end with a plain-language consequence sentence explaining why the finding matters. Format: `*Consequence:* [one sentence — what does this change for understanding, treatment, diagnosis, or research direction? Answer in terms an educated non-specialist can grasp. Never overstate. Never fabricate. If the finding has zero current practical consequence, state that honestly.]` Scientific precision is preserved — this is translation, not simplification. The mechanism description and certainty remain untouched. The consequence field translates significance, not the mechanism itself.

**Additional rules for Part 3 (ch14a–ch19):**
- State expected time-to-response if known
- State starting dose for severe/very-severe patients (often far below standard)
- State monitoring parameters (what to track, how often); if no validated monitoring protocol exists → state explicitly: "no validated monitoring protocol; general clinical monitoring recommended"
- State stopping criteria
- Check interactions with common ME/CFS co-prescriptions: fludrocortisone, midodrine, LDN, mestinon, beta-blockers, antihistamines, gabapentin, pregabalin, trazodone, amitriptyline, NSAIDs, IVIG, rituximab
- No human dosing data → state explicitly; flag as research-stage only
- Contraindications for bedbound patients → cross-reference ch14a
- Pregnancy/lactation safety: state available data or "no pregnancy/lactation safety data available"

**Report:** "Phase 3 complete: N environments added across M chapters, hypothesis registry updated. Files modified/created: <space-separated relative paths>. Standing epistemic checklist verified per-claim: [#1 ✓/⚠] / [#2 ✓/⚠] / [#3 ✓/⚠] / [#4 ✓/⚠] / [#5 ✓/⚠] / [#6 ✓/⚠]. Any ⚠ items detailed below: [list]."

## Phase 3a — Intermediate Build Check

**Agent:** main session | **Model:** current

**Purpose:** Catch compilation errors early before downstream phases build on broken content.

1. `git add <files-modified-or-created-in-Phase-3>` — stage ONLY Phase 3 files, not a blanket `-A`
2. `nix build` — check compilation
3. If build fails: fix ALL errors before proceeding to Phase 3.5. Common Phase 3 errors: import paths too short (new subdirectories need extra `../` levels), `include` directives pointing to files not yet staged, Typst syntax (`<` in prose interpreted as label opener), `@CitationKey` not matching a bib entry key
4. Report: "Phase 3a build: PASS / FAIL (N errors fixed)"

This check is also run after Phase 5 (see Phase 5b below — the intermediate build check after Phase 5).

## Phase 3b — Pre-Integration Safety Gate

**Agent:** main session | **Model:** current

**Purpose:** Consolidate all patient-safety checks into a single gate that runs before ANY treatment/clinical content is committed to chapter text. Catches gaps that would otherwise be detected post-hoc at Phase 9 (CLINICAL-RISK flag) — after the content is already in the paper.

**Scope:** All Phase 3 environments AND all Phase 5 Tier 1/2 brainstorm-origin environments that propose a treatment, supplement, intervention, or clinical recommendation.

**Gate checklist — ALL items must pass before Phase 3.5 begins:**

| # | Check | Source of requirement | Pass condition |
|---|-------|----------------------|----------------|
| 1 | **Harm/adverse effects searched** | Phase 1 harm-search mandate (line 166) | For every drug/supplement/intervention: PubMed/Google "adverse effects", "contraindications", "safety" queried. If treatment-origin is Phase 5 brainstorm and sub-research was NOT done (Tier 2, no literature-integrator launched) → run a direct WebSearch for "[drug] adverse effects" + "[drug] ME/CFS safety". State result. |
| 2 | **Severity applicability stated** | Phase 3 (line 388) | Every clinical/treatment claim states: mild, moderate, severe, very severe applicability. If evidence doesn't specify → "Severity applicability unknown — study population not stratified." This covers ALL clinical claims (biomarkers, findings, treatments), not just Part 3. |
| 3 | **Pregnancy/lactation stated** | Phase 3 (line 394) | Every drug/supplement/intervention environment states pregnancy/lactation safety. If unknown → "No pregnancy/lactation safety data available." |
| 4 | **Drug interactions checked** | Doc-Instruction H (line 1765) | For every proposed drug: WebSearch "[drug] interaction [fludrocortisone/midodrine/LDN/mestinon/beta-blockers/antihistamines/gabapentin/trazodone/amitriptyline/NSAIDs/pregabalin/IVIG/rituximab/abilify]". If WebSearch unavailable → state: "Interaction data not checked — drug-interaction search unavailable during integration." |
| 5 | **Contraindications for bedbound** | Phase 3 (line 393) | Every treatment applicable to severe/very severe states contraindications for bedbound patients. Cross-reference ch14a. |
| 6 | **Monitoring parameters stated** | Phase 3 (line 389-390) | For every proposed treatment: what to track, how often. If no validated protocol → "No validated monitoring protocol; general clinical monitoring recommended." |
| 7 | **Stopping criteria stated** | Phase 3 (line 391) | For every proposed treatment: when to stop. If research-stage → "Research-stage only; no clinical stopping criteria established." |

**Veto rule:** Any FAIL on items 1–4 → environment is **blocked** from integration. The claim must be either (a) downgraded to a non-treatment environment type (`#open-question` or `#limitation`), (b) deferred pending the missing check, or (c) the missing data added. Items 5–7 produce ⚠ warnings that must be explicitly noted in the environment body but do not block integration.

**Safety gate bypass for non-treatment content:** Pure mechanistic hypotheses, biomarkers without treatment implications, epidemiological findings, and methodological claims do NOT need the full gate. For these, only item 2 (severity applicability) applies.

**Output:** `tmp/safety-gate-<slug>.md` — populated checklist with pass/fail per environment.
**Report:** "Phase 3b complete: N environments gated, M passed all checks, K warnings (items 5–7), J blocked (items 1–4). Any blocked environments reclassified/deferred."

## Phase 3.5 — Non-Specialist Consequences Verification

**Agent:** main session | **Model:** current

**Scope:** All `.typ` files modified/created in Phase 3.

1. Read every new `#hypothesis`, `#fhypothesis`, `#speculation`, `#achievement`, `#clinical-finding`, `#prediction`, `#open-question`, and `#limitation` environment.
2. For each: verify a `*Consequence:* [sentence]` field is present inside the environment body.
3. If missing or consisting only of technical restatement with no accessible translation:
   - Write a one-sentence consequence that answers: what changes for understanding, treatment, diagnosis, or research direction because of this finding?
   - Use language an educated non-specialist can grasp without background in ME/CFS pathophysiology.
   - Never overstate: if the finding has zero current practical consequence (pure basic science, no translational horizon), state that honestly — e.g., "Consequence: currently a basic mechanistic observation with no direct clinical or diagnostic application."
   - Never fabricate implications.
4. Verify scientific accuracy is preserved — the consequence must not contradict or overstate the finding it translates.

**Quality criteria for consequence sentences:**
- Concrete, not abstract: "If replicated, this would give clinicians a blood test that distinguishes ME/CFS from depression" > "This has diagnostic implications."
- Specific about who it matters to: patients, clinicians, researchers, drug developers.
- Specific about timeframe if known: "This could be actionable within 2–3 years" vs "This is decades from clinical application."
- Honest about uncertainty: "This is early-stage — may turn out to be a dead end" is acceptable.

**Gate:** Every new environment from Phase 3 must have a consequence field before Phase 4 begins.

**Report:** "Phase 3.5 complete: N environments verified, M missing consequence fields added, K existing fields accepted as-is."

---

## Phase 3c — Gate G1: Evidence→Content Layer Review

**Agent:** main session + `/review-typst` + `/review-adversarial` (cynic, sophist, strawman — read-only) | **Model:** `proxy/11-l-lieutenant` (mechanical sub-steps: `proxy/08-l-warrant-officer`)

**Runs:** after Phase 3a (build PASS), Phase 3b (safety gate), Phase 3.5 (consequence fields) — **before Phase 4 brainstorms on top of this content.** Full and Lightweight tiers both run G1.

**Scope:** every `.typ` file created/modified in Phase 3, plus the `hypothesis-registry.typ` rows added in Phase 3. Use the explicit Phase 3 report file list (Invariants — tree-mode discipline: `git diff` in MIXED/CONCURRENT mode sweeps other cycles' files). Name the checkpoint `review-convergence-<topic-slug>-G1.md`.

**Why here:** Phase 3 is the most-consumed layer of the pipeline. Phase 4 brainstorms from its claims; Phase 5 integrates Tier-1 ideas on top of them; 5c/5d derive cascade branches, sec-12 `*Appears in:*` lines, sec-09 convergence patterns, and sec-13 matrix rows from its mechanisms and category assignment; Phase 6 edits the committed corpus against them; 7, 10, 10a, 10b inherit them. It is also the freshest context in the cycle — the pass whose quality sets the floor for every later
elimination runs here, where full-file reading is still affordable.

**What G1 certifies, and what it explicitly does not.** G1 is a **premise gate**. It certifies that
each Phase 3 claim is earned by its cited evidence, correctly typed for its certainty, honest about
gap/coverage/falsifiability/consequence, and wired with resolving labels. It does **not** certify the
final wording of those environments: Phases 5, 6, 7, 10, and 10a all write into Phase 3 files (cite
insertions, caveats, certainty values, terminology harmonization, condensing). Expect re-opens of
Phase 3 regions; handle them by the **Re-open rule** — diff + seam review plus the scripted premise
battery, adversarial depth only if claim content changed. G1's value is that a refuted claim is
removed before Phases 5/5c/5d/6/7/10a/10b derive artifacts from it, not that Phase 3 prose is final.

**Passes, in order:**

1. **Mechanical, no judgment (fix before reviewing):** `nix build` clean (Phase 3a); `java ops/scripts/honesty_lint.java <phase-3-files>`; the `typst-xref-checker` pass on new labels and `@sec:`/`@fig:` references; `typst-formatting-fixer` (US spelling, formatting). `typst-xref-checker` and `typst-formatting-fixer` are **harness-registered** (no repo file) — verify they resolve in the `subagent` tool's list before delegating, per Agent Output Validation, and invoke them at the rank. Documented cost of skipping this step: `ops/plans/global-perspectives-mecfs-integration-plan.md` spent a full Phase 11c round (R3, 17 fixes) on 16 UK→US spellings plus one escape.
2. **Citation battery — Phase 3 content (moved here from Phase 5a):** Stage 1 (deterministic, no LLM): resolve each new `@CitationKey`'s DOI/PMID via Crossref → PubMed → ClinicalTrials.gov; `FABRICATED` → BLOCK and mark [refuted]; `unresolvable` → retry, then hand-check; `unparseable` → manual verification, never auto-pass. Stage 2: `java ops/scripts/fragment_drift.java ops/research/fragments-<slug>-<date>.md`, then the four axes (direction / cohort / endpoint / arm) on every figure-bearing claim. Any axis mismatch → fix the claim now, before Phase 4 builds ideas on it. Phase 5a keeps the battery for Phase 5 content.
3. **`/review-typst`** on the Phase 3 files → 2 consecutive zero-finding rounds.
4. **Adversarial, scoped:** cynic (cherry-picking, overconfidence, advocacy-as-science), sophist (correlation-as-causation, non sequiturs, unfalsifiability), strawman (strawmanned competing mechanisms, missing steelman). Checklist coverage on this layer: #1 evidence-to-claim, #2 association vs causation, #3 translation gap, #4 competing explanations, #7 biomarker inference; Instruction A (severity coverage), Instruction C (compartment gap), Instruction D (diagnostic-era anchoring), Instruction E (GET/BPS hygiene), Instruction F (consequence honesty floor).
5. **Falsifiability confirmation** — every new `#hypothesis`/`#fhypothesis`/`#speculation` carries a testable prediction or the explicit "Critique: structurally unfalsifiable" note (Phase 3 rule). Phase 5a audits Phase 5 content; Phase 3 content is audited here.

**Gate:** Phase 4 does not launch until G1 is clean. Brainstorming over an unverified Phase 3 claim manufactures Tier-1 ideas, sub-research runs, cascade branches, and drug→node inferences from it. That is the amplification this gate exists to stop.

**Gate C carry-forward:** a G1 finding naming a missing mechanism/body of evidence follows the Phase 11 Gate C protocol (address inline / queue `/integrate-topic` / ignore) and is recorded in `ops/queued-topics.md`.

**Report:** "Phase 3c (G1) complete: N rounds, M findings fixed (mechanical: a, citation battery: b refuted of c checked, typst: d, adversarial: e, falsifiability: f). Files certified: <list>. Ledger updated."

---

## Phase 4 — Creative Brainstorming

**Agent:** `scientific-insight-generator` | **Model:** `proxy/11-l-lieutenant` (see Model Policy)

Synthesize Phase 1 findings + Phase 2 synthesis + existing paper. Generate ideas across all categories. **If Phase 2 decision was PARTIAL:** limit brainstorm to categories 1–2 and 10–12 only; skip categories 3–9 (therapeutic brainstorming premature on weak evidence base).

**Constructive categories:**
1. Novel hypotheses — mechanistic connections not yet in literature; new mechanisms from existing findings
2. Research directions — experiments that resolve key uncertainties; gaps
3. Drug/medication ideas — repurposed drugs, new targets, dose/timing
4. Supplement/nutraceutical ideas — micronutrients, botanicals, dietary; mechanistic rationale
5. Non-pharmacological interventions — breathing, pacing, vagal stimulation, rehabilitation; physiological rationale
6. Combinations + access — multi-component protocols, severity-level accessibility, caregiver-implementable
7. Mathematical model extensions — new variables, equations, parameters, predictions from ODE/DAG models
8. Cross-disease bridges — parallels suggesting testable ME/CFS predictions
9. Diagnostic/biomarker ideas — new ways to measure mechanisms, stratify patients, predict response

**Critical categories** (MANDATORY — brainstorm must include these):
10. Reasons this mechanism may NOT be relevant to ME/CFS — what evidence would be needed to disprove, what alternative mechanisms explain the same observations better
11. Null hypothesis assessment — what would it mean if this mechanism has no role? What existing paper claims would need revision?
12. Evidence quality concerns — limitations not captured by certainty scores (confounders, selection bias, measurement validity, generalizability gaps)

Per idea: mechanistic rationale + evidence link + preliminary certainty (0.0–1.0) + falsifiable prediction + **non-specialist consequence** (one sentence: why would this matter if true? Who would it affect — patient, clinician, researcher? What would change? Never overstate; if the idea has zero foreseeable practical consequence, state that).

**Brainstorm certainty is provisional:** Phase 4 certainties are the generator's self-assessment and MUST be independently reassessed in Phase 5 before integration decisions. The Phase 5 triage uses the reassessed certainty, not the Phase 4 value.

**Output:** `ops/brainstorms/brainstorm-[topic-slug]-[date].md` with ranked ideas. Every idea must carry `origin: brainstorm` tag — this tag persists into chapter text to distinguish brainstorm-generated content from literature-derived content.

**Plan update (mandatory after brainstorm):** After the brainstorm file is written, the main session must locate or create `ops/plans/<topic-slug>-integration-plan.md` and add every brainstorm idea as a row in the tracking table (`# | Idea / hypothesis | Tier | Certainty | Status | Notes`), status `⬜ pending`. Ideas integrated inline in Phase 5 are included — their status will be updated as they complete. Validate mechanically (all rows have status, no missing fields).

**Report:** "Phase 4 complete: N ideas generated (M hypotheses, K treatment ideas, J other); plan updated with N rows."

---

## Phase 4a — Hypothesis Tree Update

**Agent:** main session | **Model:** current (mechanical write)

After Phase 4 brainstorm file is written and the Phase 0 plan table is populated, update the hypothesis tree:

1. **Locate subtree file:** `ops/plans/hypotheses-trees/subtrees/<topic-slug>.md`
   - If the file does not exist: create it (see format below).
   - If it exists: append new rows; do not overwrite existing rows.

2. **Update root index:** add or update a row in the `Subtree index` table of `ops/plans/hypotheses-trees/hypotheses-trees.md`:
   ```
   | <topic-slug> | subtrees/<topic-slug>.md | <YYYY-MM-DD> | <N ideas> | 0 | ⬜ pending |
   ```

3. **Assign usefulness scores** for every idea row using the legend below. Scores are 0–5 integers; assign before integration work starts; revise in Phase 5 if integration reveals a different impact.

**Usefulness scoring heuristics:**

| Dimension | Score 5 | Score 3 | Score 1 | Score 0 |
|-----------|---------|---------|---------|---------|
| `mech` | Core causal pathway, directly advances pathophysiology model | Adds supporting mechanism | Tangential connection | No mechanistic connection |
| `tx` | High-confidence actionable therapeutic target | Plausible target, needs trials | Speculative, no direct route | No therapeutic relevance |
| `expl` | Explains ≥3 unexplained ME/CFS features | Explains one major feature | Minor explanatory addition | Does not explain any ME/CFS feature |
| `math` | New ODE variable / DAG node / parameter with quantifiable value | Qualitative model extension | Loose analogy to model | No model relevance |
| `dx` | Validated or near-validated biomarker | Measurable but unvalidated | Theoretical only | No diagnostic relevance |

Intermediate scores (2, 4) are interpolations between the defined anchors.

**Subtree file format:**

```markdown
# Hypothesis Subtree: <Topic Name>

**Origin:** `/integrate-topic <topic description>`
**Brainstorm file:** `ops/brainstorms/brainstorm-<topic-slug>-<date>.md`
**Plan file:** `ops/plans/<topic-slug>-integration-plan.md`
**Date:** <YYYY-MM-DD>
**Parent topic:** <parent slug or "root">
**Child subtrees:** (none yet)

## Nodes

| ID | Title | Env | Cert | mech | tx | expl | math | dx | Status | Children |
|----|-------|-----|------|------|----|------|------|----|--------|----------|
| (rows added here) |
```

**Per-row fields:**
- `ID` — brainstorm ID (e.g. `1.1`)
- `Title` — ≤8 words
- `Env` — `hypothesis` / `speculation` / `open-question` / `proposal`
- `Cert` — 0.00–1.00 or `n/a`
- `mech` / `tx` / `expl` / `math` / `dx` — 0–5 usefulness scores
- `Status` — `⬜` / `🔵` / `✅` / `⏭️` / `🚫` / `↩️`
- `Children` — slug of child subtree file if this node spawns its own `/integrate-topic`, else `—`

**When a node spawns a child `/integrate-topic` cycle:**
- Set the node's `Children` field to `subtrees/<child-slug>.md`
- Set node `Status` to `⏭️` (queued) until child cycle completes, then `✅`
- Add `<child-slug>` to the `Child subtrees:` header of the parent subtree file

**After Phase 5a**, update node statuses in the subtree file to reflect integrated / skipped / parked outcomes.

**Report:** "Phase 4a complete: subtree `subtrees/<topic-slug>.md` written/updated with N nodes; root index updated."

---

## Phase 5 — Tiered Integration of Brainstorm Ideas

**Agent:** main session | **Model:** current

### Certainty Reassessment (MANDATORY before triage)

Phase 4 certainties are the brainstorm generator's self-assessment. Before triage, independently reassess each idea's certainty AND usefulness scores:
- Does the idea have direct literature support (cited in Phase 1)?
- Is the mechanistic link to ME/CFS direct or analogical?
- Adjust certainty down if Phase 4 value exceeds what the evidence supports.
- Verify usefulness scores: does the idea genuinely merit the Phase 4a score, or was the generator over-enthusiastic? Adjust if needed.
- Record: "Phase 4 cert: 0.XX → reassessed cert: 0.YY (reason). Usefulness: [unchanged / adjusted from X to Y (reason)]"

### Phase 5 Safety Gate — Drug-Interaction Pre-Check (MANDATORY before triage)

**When:** After Phase 5 triage assigns Tier 1 or Tier 2 to any drug/supplement/intervention idea.
**Agent:** main session or delegated search agent.

For every drug idea triaged as Tier 1 or Tier 2:
1. Run WebSearch: `"[drug name] drug interactions" "[drug name] contraindications"`
2. Cross-check against **common ME/CFS co-prescriptions**: fludrocortisone, midodrine, LDN, mestinon, beta-blockers, antihistamines (H1/H2), gabapentin, pregabalin, trazodone, amitriptyline, NSAIDs, IVIG, rituximab, abilify, modafinil.
3. WebSearch: `"[drug] interaction [co-prescription]"` for each co-prescription with plausible interaction risk.
4. Record findings per drug: "Drug X: Y known interactions found (Z with common ME/CFS co-prescriptions)."
5. **If WebSearch unavailable:** state: "Interaction data not checked — web search unavailable during integration. Manual review required before clinical use."
6. This check produces output for Phase 3b's safety gate (item 4). Phase 3b confirms all checks were run.

**Maintenance:** The common co-prescriptions list lives here and in `ops/medication-list.md`. Update when new medications are added to the paper.

### Triage Protocol

Read Phase 4 output. Classify every idea into a tier using **reassessed** usefulness scores and **reassessed** certainty:

**Phase-3 deduplication (MANDATORY — run BEFORE triage):** Phase 3 already integrated the topic's *core* claims as environments. Several brainstorm ideas (especially critical-category items: nulls, competing-mechanism, null-assessment) are frequently *already covered* by a Phase 3 environment. For each Phase 4 idea, check whether an existing environment (from Phase 3 or pre-existing) already states the same claim — first run `zg query "<idea's core claim>"` from the repo root (catches paraphrased duplicates where the existing environment uses different wording than the idea), then `rg` the changed chapter files for the idea's key literal terms. If already covered: mark the idea `⏭️ covered-by-<label>` in the plan/subtree, do NOT integrate a duplicate, and (if the existing environment is weaker than the idea) optionally strengthen the existing environment instead of adding a new one. Only genuinely *new* content proceeds to triage.

| Tier | Criteria | Integration action |
|------|----------|-------------------|
| **Tier 1** | Reassessed certainty ≥ 0.45 OR any usefulness score ≥ 3 | Full integration: sub-research via `literature-integrator` → develop → write into chapter |
| **Tier 2** | Reassessed certainty 0.20–0.44 AND max usefulness score ≤ 2 | Integration as `#speculation` or `#open-question` — no sub-research required |
| **Tier 3** | Reassessed certainty < 0.20 AND all usefulness scores ≤ 2 | Record in hypothesis tree only; do NOT add to chapter text. Available for future cycles. |

**Tier coverage:** Tier 1's OR-condition captures any idea with a usefulness score ≥ 3 regardless of certainty. Tiers 2 and 3 partition the remaining ideas (max usefulness ≤ 2) by certainty. Every idea maps to exactly one tier.

**Tier 2 promotion:** If sub-research is likely to elevate a Tier 2 idea (e.g., the mechanism has a known literature base but wasn't covered in Phase 1), flag it: "Tier 2 — candidate for promotion if sub-research confirms." Pause and ask the user: "Tier 2 idea (`<idea>`) may qualify for Tier 1 with sub-research. Run sub-research to reassess, or keep as Tier 2?" Wait for answer before continuing.

**Critical categories bypass triage:** Ideas from categories 10–12 (negative hypotheses, null-hypothesis assessments, evidence quality concerns) are NOT subject to usefulness/certainty triage. They are integrated directly as `#limitation`, `#open-question`, or inline caveats in the appropriate chapter section, regardless of tier. These represent epistemic balance — the pipeline must integrate its own self-critique, not just its constructive output.

**Every integrated idea MUST carry an explicit certainty value** in the environment body. This is non-negotiable — certainty makes speculative ideas honest rather than misleading.

Per idea, map reassessed certainty → environment:

| Certainty | Evidence type | Environment | Certainty in body |
|-----------|---------------|-------------|-------------------|
| ≥ 0.45 | Direct ME/CFS data | `#hypothesis` (or `#fhypothesis` if falsifiability fields are used) | `(Certainty: 0.XX)` |
| 0.20–0.44 | Indirect / cross-disease / mechanistic inference | `#speculation` | `(Certainty: 0.XX)` |
| < 0.20 | Highly speculative, analogy only | `#speculation` | `(Certainty: 0.XX)` |
| No mechanistic anchor | Pure research question, tool proposal | `#open-question` | no certainty needed |

**Certainty anchoring rule:** Use the **reassessed** certainty value (not Phase 4's provisional value) as the starting point. State the reason for the certainty level in one sentence (e.g., "TRPM3 assay validated; combination untested").

### Inline Falsifiability Requirement

**Before writing any hypothesis or speculation into a chapter file**, draft the falsifiable prediction first. If you cannot write a specific, testable prediction:
- Classify as `#speculation` with `falsifiability: [none]` and note: "Critique: structurally unfalsifiable."
- Do NOT write as `#hypothesis` and downgrade later.

This prevents rework in Phase 5a.

### Brainstorm Origin Labelling

Every idea integrated from the brainstorm must carry `(Origin: brainstorm)` in the environment body, persisting into the published chapter text. This distinguishes AI-generated speculative content from literature-derived findings. Readers can see provenance.

### Non-Specialist Consequence (applies to Tiers 1–2 and Critical Categories)

Same requirement as Phase 3: every environment written in Phase 5 must contain a `*Consequence:* [one sentence]` field. For brainstorm ideas — inherently more speculative than Phase 3's literature-derived findings — consequences must be especially careful about certainty and must never overstate. Format: `*Consequence:* [what changes if this is true — for patients, clinicians, or researchers. If zero current practical consequence, state that honestly.]` This is translation of significance, not simplification of the science.

### Context Chunking

**Maximum ideas per session:** 8–10 ideas. If Phase 4 produced more, split Phase 5 into batched sessions with continuation prompts. Use the Phase 4a hypothesis tree as the coordination artifact between sessions — each session picks up where the last left off by reading tree node statuses. Sessions must check which `.typ` files other sessions modified to avoid conflicting edits.

**Scope-escalation rule — domain-neutral:** Any candidate idea that constitutes a *distinct ME/CFS-relevant topic* with its own separable literature base — regardless of domain (immune, neurological, metabolic, endocrine, cardiovascular, etc.) — should be evaluated for escalation to its own `/integrate-topic` cycle. The decision is based on scope and literature independence, not on topic domain. Pause and ask the user: "This idea appears to be a standalone topic (`<idea>`). Integrate inline or queue as a new `/integrate-topic` cycle?" Wait for answer before continuing.

**Queue discipline — finish before starting:** All queued topics (from Gates A, B, C and the scope-escalation rule) are deferred until the *current* `/integrate-topic` cycle reaches Phase 13 commit. Never start a new `/integrate-topic` cycle mid-pipeline. After Phase 13 commit, present the full queue (from `ops/queued-topics.md`) to the user with a one-line rationale per topic, and ask: "Ready to start the next topic (`<topic>`)? Or reorder/skip?" Wait for user confirmation before starting each new cycle.

**Gate A — Standalone topic escalation:** Before integrating a Tier 1 idea inline, check: does this idea have its own separable literature base (≥5 papers not already covered by the parent topic's Phase 1)? If yes → it's standalone. Ask user: "Integrate inline as Phase 5 or queue as a new `/integrate-topic` cycle?" Operational threshold: ≥5 separable papers = standalone; <5 = extension. Wait for answer before continuing. If extension → integrate inline as below.

1. **Research** (Tier 1 only) — delegate to `literature-integrator` (`proxy/11-l-lieutenant`): find supporting/contradicting evidence; produces integration guide in `ops/integration-guides/`; updates the topic-appropriate `bib/<topic-area>.bib` + annotated bib. Before launching, check whether Phase 1 papers already address this idea — if so, use existing evidence and skip redundant sub-research. **If the idea is treatment-oriented** (drug, supplement, intervention), the sub-research MUST include harm search terms (adverse effects, contraindications) even if the parent topic's Phase 1 was non-treatment.
2. **Develop + integrate** — main session reads guide; writes directly into target chapter files per Phase 3 rules
3. **Verify** — confirm `literature-integrator` added bib entries before proceeding

**Gate B — Sub-research surfaces new topic or contradiction:** If a Tier 1 `literature-integrator` sub-run surfaces papers pointing to a distinct ME/CFS-relevant topic not covered by the parent topic or any Phase 4 idea → pause and ask the user: "Sub-research found a potentially distinct topic (`<new-topic>`). Integrate inline, queue as `/integrate-topic <new-topic>`, or ignore?" If sub-research finds strong contradictory evidence that substantially undermines the idea's premise → pause and ask: "Sub-research found contradictory evidence for idea (`<idea>`). Downgrade to Tier 2/3, add as `#limitation`, or abandon?" Wait for answer before continuing. Add any queued topic to `ops/queued-topics.md`.

**Integration threshold (Tiers 1–2):** ANY mechanistic connection to ME/CFS is sufficient. Cross-disease parallels → appropriate chapter (ch13, ch14d). Non-pharmacological interventions → ch17. Research tools → ch20 or ch25b. Long-shot drug ideas → ch18 or ch06 as open questions. Cascading mechanistic hypotheses with drug interception points → ch30 cascade sections (sec-01–sec-11) + ch30 sec-12 medication reference entries.

**Ch30 relevance triage (MANDATORY — run for EVERY integrated idea, not just cascade-traced ones):**

Before finalizing integration, classify each integrated idea's ch30 footprint:

| Ch30 tier | Trigger | Action |
|-----------|---------|--------|
| **Full cascade** | Cert ≥ 0.30 AND ≥3 specifiable biochemical steps AND ≥1 existing sec-12 drug intercepts plausibly | Phase 5d: full cascade trace + chapter content (sec-12 entry update, sec-09 check, sec-13 update) |
| **Cascade trace only** | Cert 0.10–0.29 AND ≥3 specifiable biochemical steps AND ≥1 existing sec-12 drug intercepts plausibly | Phase 5d: cascade trace in `ops/integration-guides/` only; NO chapter content (no sec-12 update, no sec-09/13); tag trace "speculative — below chapter integration threshold" |
| **Drug-indexed only** | Idea is a drug/intervention with differential diagnostic value | Phase 5c: differential analysis; sec-12 alphabetical entry added/updated; sec-13 matrix row check |
| **Citation cross-ref only** | Mechanism has no specifiable cascade OR cert < 0.10 OR no drug intercepts | Add `@sec:<ch30-section>` cross-ref to the existing environment's text; no new ch30 file |
| **None** | Non-mechanistic content (clinical feature, epidemiology, methodology) | No ch30 footprint |

The ch30 tier decision gates downstream ch30 phases (5c, 5d). Record the decision in the Phase 5 report and in the plan tracking table.

**Report:** "Phase 5 complete: N ideas triaged (T1: X integrated, T2: Y integrated, T3: Z tree-only; ch30 tiers — full cascade: C, cascade trace: R, drug-indexed: D, citation: F, none: G), P queued as child topics. Files modified/created: <space-separated relative paths>. Standing epistemic checklist — [#1–#2 cross-check delegated to Phase 5a; #3–#6: no violations / ⚠ <description>]."

Subtree status updates are deferred to after Phase 5a (which follows the Phase 5b build check).

### Phase 5c — Differential Analysis for Treatment Topics

**Agent:** delegates to `medication-differential-analyst` | **Model:** `proxy/11-l-lieutenant` (see Model Policy)

**Trigger:** The integrated topic includes a medication, drug, supplement, or intervention that has a known mechanism of action and human evidence in ME/CFS.

**Skip if:** The topic is non-pharmacological (breathing, pacing) OR the intervention has no known mechanism OR evidence is purely animal/preclinical.

**Procedure:**
1. Load the skill: `skill medication-differential-analysis`. The skill delegates to the `medication-differential-analyst` agent internally; do not invoke the agent directly.
2. When prompted for medication name, provide `<topic-slug>`.
3. Update the consolidated Response Pattern Synthesis and From Patterns to Root Causes sections in ch24 if they already exist (if this is the first medication differential entry, the consolidated sections will be generated by a retroactive `skill medication-differential-analysis` run with "all" as the medication name)
4. Verify build after integration
5. **Trial status epistemics (any clinical trial named in integrated content — applies to Phase 5c, 5d ch30 cascades, and any chapter text):** record registry status + verification date + registry URL next to the trial's first mention. A registry status NEVER confirms eligibility or activity — it only rules out: closed or nonexistent trial → discard the claim; unresolvable lookup → do not cite. "Recruiting" status has a verification TTL of 90 days — content citing recruiting status older than 90 days without re-check is flagged for re-verification at review (Phase 11 scope).

**Report:** "Phase 5c complete: differential entry generated for <medication-name> (inference certainty: High/Medium/Low)."

### Phase 5d — Pathway-to-Drug Forward Tracing and ch30 Cascade Integration

**Agent:** main session | **Model:** `proxy/11-l-lieutenant` (see Model Policy rule 1). Chunk per cascade branch — a branch fits by construction; window size is never an escalation ground (Model Policy rule 2a). If the session model is below 11-l-lieutenant → follow the Phase 5d Model note below.

**Trigger:** The integrated topic introduces a **mechanistic hypothesis** (not a drug) that describes a causal cascade from an upstream trigger to downstream clinical symptoms. Phase 5d traces that cascade forward through every biochemical and physiological step, and at each node identifies which existing medications — documented in ch30 sec-12 (pharmacodiagnostic compendium), ch24, ch25, or ch27 — would be expected to intercept at that node.

**Skip if:** The topic is a drug/intervention (handled by Phase 5c) OR the hypothesis has no specifiable cascade (pure correlational claim, no mechanistic model) OR the hypothesis certainty is below 0.10 after Phase 5 reassessment.

**Three-tier output based on certainty:**

| Certainty band | Cascade trace (ops/) | Chapter content (src/) |
|----------------|---------------------|----------------------|
| ≥ 0.30 | Write full trace to `ops/integration-guides/pathway-drug-trace-<slug>.md` | Write differential predictions into ch30 cascade section + sec-12 entries + sec-09/13 updates (per placement matrix below) |
| 0.10–0.29 | Write full trace to `ops/integration-guides/pathway-drug-trace-<slug>.md` | Do NOT write to chapter — ops-only. Tag trace: "speculative — below chapter integration threshold (cert < 0.30)." |
| < 0.10 | Skip entirely | Skip entirely |

**Non-deletion guard:** Phase 5d never deletes or modifies content created by prior cycles. The skip condition controls whether NEW content is written. Existing chapter sections, ops traces, and hypothesis tree entries from prior integration cycles are preserved regardless of the current cycle's certainty reassessment.

**Execution order:** 5d runs BEFORE 5c when both fire for the same topic (see joint-trigger rule below).

**Purpose:** Phase 5c answers "given drug X, what does response tell us about mechanisms?" Phase 5d answers the inverse: "given hypothesis Y, what drug responses would help narrow which cascade step is rate-limiting?" Both produce differential content for ch24 + ch30 (sec-12 + cascade sections), but from opposite directions — drug→mechanism (5c) vs mechanism→drug (5d).

**Joint trigger rule:** If the integrated topic includes BOTH a medication AND a mechanistic hypothesis (rare but possible — e.g., a topic that integrates pyridostigmine treatment alongside cholinergic dysfunction mechanisms): run 5d first → then 5c → then cross-reference: do 5c's differential predictions for the medication conflict with 5d's cascade-level predictions for the same medication? Add a consistency note to both outputs.

---

### Procedure — ch30 Cascade Integration (Steps 1–9)

#### Step 1 — Confirm ch30 Category

Verify the **ch30 Category Router** assignment from Phase 3. Phase 3 is the authority — it classifies every mechanistic claim during initial integration. Phase 5d reads that assignment and executes file creation. If Phase 3 assigned no category (edge case: claim was not pre-identified as ch30-relevant but Phase 5 determined it has a cascade), assign now using the Phase 3 Category Router table and document the rationale for why this wasn't caught in Phase 3. Record the category and rationale in the ops/ trace.

#### Step 2 — Overlap Check (MANDATORY — before creating any new file)

Read the selected sec-* parent file (e.g., `sec-01-ion-channel-hypotheses.typ`) and all its `subsec-*` subdirectory files. For each subsection, grep for terms from the new hypothesis (mechanism name, drug names, pathway nodes, gene/protein symbols). Determine:

| Overlap finding | Action |
|----------------|--------|
| Identical cascade already exists | Do NOT create a new file. Add cross-ref from existing cascade to new Phase 3 environment. Note in plan: "ch30 overlap: cascade already in <existing-file> — cross-ref added, no new file." |
| Partial overlap (same upstream trigger, different downstream branch) | Extend the EXISTING subsec-* directory — add a new `==== Cascade: <branch-title>` subsection in the existing file or create a `<subsubsec-NN-*>.typ` file under the existing subsec-* directory. Do NOT create a new top-level subsec-* directory. |
| Same mechanism class, different specific entity (e.g., new GPCR-AAB in sec-03) | Create a new `subsec-<NN>-<snake-case>/` directory under the parent sec-*. |
| Completely new mechanism class under this category | Create a new `subsec-<NN>-<snake-case>/` directory. |
| Zero overlap (first entry in this category for this mechanism class) | Create the subsec- directory + ensure the parent sec-*.typ file's `#include` list includes it. |

#### Step 3 — Create Subsection File and Cascade Entry

**Directory/file naming:**
```
src/main/typst/mecfs/part3-treatment/ch30-mechanistic-cascade-tracing/
  sec-<XX>-<snake-case-category-name>/
    subsec-<NN>-<snake-case-hypothesis-name>/
      subsec-<NN>-<snake-case-hypothesis-name>.typ          # header/overview
      subsubsec-<NN>-<snake-case-cascade-title>.typ          # per-branch cascade trace
```

**Subsection header file format** (`subsec-<NN>-<snake-case-hypothesis-name>.typ`):
```
#import "../../../../shared/environments.typ": *

=== <Hypothesis Title>

<Prose paragraph describing the hypothesis, its evidence base, and why it belongs in this cascade category. Include @CitationKey references.>

Certainty: <0.XX>.

*Consequence:* <one sentence — what this cascade adds to differential diagnostic reasoning.>

#include "./subsubsec-<NN>-<snake-case-cascade-title>.typ"
```

**Cascade entry file format** (`subsubsec-<NN>-<snake-case-cascade-title>.typ` — one file per branch):
```
==== Cascade: <Short Descriptive Title>

#clinical-caution()

*Cascade:*
- Step <Label>: <biochemical state> → <next state>
- Step <Label>: <next state> → <next state>
...

*Step <Label>*: <Step description — mechanism, molecular targets, evidence.>

- *Intercept:* <DrugName> (`@sec:<drug-sec12-label>`) — <mechanism of interception>.
- *If <DrugName> works:* <diagnostic inference — what a positive response implies about bottleneck location. Certainty: 0.XX — <justification for inference certainty>. Off-target confound: <list all other targets of this drug and whether they could produce the same response independently>.>
- *If <DrugName> does NOT work:* <null diagnostic inference — what failure rules out (and what it leaves open). Certainty: 0.XX.>
- *If <DrugName> works when <other-drug> does not:* <discriminating probe — differential inference narrowing between node N and node M.> —OR— *Discriminating probe:* None — <explicit rationale>.

*Step <Next Label>*: ...

*Consequence:* <one sentence — what does this cascade branch imply for differential diagnosis, treatment stratification, or research design?>

*Origin:* <Phase 5d cascade trace — /integrate-topic <topic-slug>.>
```

**Writing rules for cascade entries:**
- Each cascade step (`Step <Label>`) MUST have the three bullet fields: `Intercept`, `If works`, `If does NOT work` — exactly this format. Match existing ch30 entries exactly (`src/main/typst/mecfs/part3-treatment/ch30-mechanistic-cascade-tracing/sec-07-gerlier-skeletal-asymmetry-4-pathway-model/subsec-01-pathway-1-compensatory-muscle-overuse-anaerobic-metabolism/subsubsec-01-cascade-skeletal-asymmetry-muscle-overuse-atp-drain-pem.typ` is the canonical reference).
- Every `If works` and `If does NOT work` MUST include its own inference certainty with explicit justification. Do NOT inherit the parent hypothesis's certainty — drug-response inferences have their own certainty.
- Off-target analysis is MANDATORY for every intercepting drug. List ALL known targets (even non-cascade ones). State whether the diagnostic inference survives under off-target explanations.
- Discriminating probes: identify at least one pair of drugs at different nodes whose differential response narrows the bottleneck location. If no clean discriminator exists → state explicitly: "No clean discriminator exists — all intercepting drugs have ≥3 targets."
- Pruning rule: stop tracing a branch when cumulative inference certainty (cascade cert × drug cert × specificity factor) < 0.05. State the pruning explicitly: "Branch pruned: cumulative inference 0.XX — below 0.05 threshold." **Threshold is approximate — treat 0.04–0.06 as a gray zone; operator judgment determines inclusion. Document the decision either way.**
- Label every `#speculation` or `#open-question` environment embedded in the cascade with certainty.
- Cross-reference the Phase 3 environment's `@sec:` label at least once.

**Include-into-parent mechanics:** After creating the subsec-* directory and files, update the parent sec-*.typ file's `#include` list:

1. Open the parent sec-* file (e.g., `sec-01-ion-channel-hypotheses.typ`).
2. Locate the ordered list of `#include` directives (each section has them in logical/chronological order).
3. Insert the new include in the correct position — alphabetically among subsec-* entries OR at the end if it's a new mechanism class without precedent.
4. Format: `#include "./sec-<XX>-<name>/subsec-<NN>-<hypothesis>/subsec-<NN>-<hypothesis>.typ"`

**Minimum includes for new sec-* parent files:** If creating a COMPLETELY new sec-* category (rare — only when no existing category fits per the Category Router), create the sec-* parent `sec-<XX>-<name>.typ` with this content:
```
#import "../../../shared/environments.typ": *

== <Category Title>

<One-line description of what hypotheses this section groups.>

Certainty: — (category-level certainty is per-subsection).

*Consequence:* <one sentence.>

#set heading(numbering: none, outlined: false)
=== Subsection Index

#include "./subsec-<NN>-<hypothesis>/subsec-<NN>-<hypothesis>.typ"
```
Then add `#include "./ch30-mechanistic-cascade-tracing/sec-<XX>-<name>/sec-<XX>-<name>.typ"` to `ch30-mechanistic-cascade-tracing.typ`.

#### Step 4 — Cascade Trace (ops/ record)

Write `ops/integration-guides/pathway-drug-trace-<topic-slug>.md` — the full research record. This is MORE detailed than the chapter files. Include:

```
# Pathway-to-Drug Trace: <Topic>
# Hypothesis: <description>
# Cascades certainty: 0.XX
# ch30 Category: sec-<XX>
# Date: <YYYY-MM-DD>

## Cascade Branches

### Branch <N>: <Branch Title>

*Cascade:* (full step-by-step with molecular details — may be 8+ steps; the chapter file uses the condensed 4-step version)

Per-node drug mappings with cumulative certainty scores:

| Step | Node | Drug(s) | Drug cert | Specificity factor | Cumulative cert | Chapter file? |
|------|------|--------|-----------|-------------------|----------------|---------------|
| ...  | ... | ...    | ...       | ...               | ...            | yes/pruned    |

### Differential Predictions

| Drug→node pair | If works | If fails | Inference cert | Off-target confounds | Discriminating? |
|---------------|----------|---------|----------------|---------------------|-----------------|
| ...           | ...      | ...     | ...            | ...                 | yes/no          |

## Discriminating Probes

- <Probe 1>: drug A at node N vs drug B at node M → discriminates between ...
- OR: No clean discriminator — <rationale>.

## Pruned Branches

- Branch <N> step <Label>: cumulative cert 0.XX, pruned (below 0.05).
```

#### Step 5 — Inventory and Trace Existing Medications

Grep ch30 sec-12 + ch24 + ch25 + ch27 for ALL medication entries:

```bash
grep '^=== ' src/main/typst/mecfs/part3-treatment/ch30-mechanistic-cascade-tracing/sec-12-medication-reference-drug-indexed-pharmacodiagnostic-compendium/sec-12-medication-reference-drug-indexed-pharmacodiagnostic-compendium.typ
grep '<sec:<label>>' src/main/typst/mecfs/part3-treatment/*.typ
```

Verify every label exists with grep. Never guess labels.

#### Step 6 — Identify Drug Interception Points

At each cascade step, map which existing medications target that node. Be precise about molecular targets. Apply pruning rule: **only trace branches where the intercepting drug has certainty ≥ 0.40 for the targeted mechanism in ME/CFS specifically.**

#### Step 7 — Update sec-12 Medication Entries

For each drug that intercepts the new cascade:

1. **If sec-12 entry already exists:** Update only the `*Appears in:*` line — add the new `@sec:` label for the cascade subsection. Do NOT rewrite `+/−` diagnostic inferences unless the new hypothesis specifically changes the inference (rare). If adding a new diagnostic dimension, append a new line: `  + @sec:<new-cascade>: <new inference>.`
2. **If no sec-12 entry exists** AND the drug has differential diagnostic value (response/non-response/side-effects are mechanistically informative): Create a new alphabetical entry. Format:
   ```
   === DrugName

   *Appears in:* @sec:<cascade-section>, @sec:<cross-ref>, cross-reference matrix — @sec:pharmacodiagnostic-matrix.

   #strong[+] Positive diagnostic inference — what it means if the drug works.

   #strong[−] Null diagnostic inference — what it means if the drug doesn't work.

   #strong[SE] Side-effect diagnostic patterns.

   #strong[W] *Mechanism:* <letter(s)> (see @sec:protracted-permanent-worsening). *Protracted risk:* <Very Low/Low/Moderate/High>. *Permanent risk:* <Very Low/Low/Moderate/High>. *Rechallenge:* <guidance>.

   *Severity:* <mild / moderate / severe / very severe / all / unknown> — which severity levels does the evidence for this drug's differential diagnostic inference cover?
   ```
   Length: 15–40 lines. Use the worsening risk taxonomy (Mechanisms A–K referencing `@sec:protracted-permanent-worsening`, side-effect Patterns 1–5 referencing `@sec:side-effects-diagnostic`). If worsening data is unavailable → state: "Worsening data unavailable — no controlled reports in ME/CFS." If severity applicability is unknown → state: "Severity: unknown — evidence does not stratify by severity."

3. **If the drug has zero differential diagnostic value** (purely symptomatic, no known mechanism → response traceable to a specific node): sec-12 entry is **optional**. Do NOT create entries for drugs whose response can't be differentially interpreted.

---

### Step 8 — Cross-Hypothesis Convergence (sec-09) Update

**Trigger:** The new cascade introduces a mechanism that converges with an EXISTING hypothesis at a shared downstream node. Both the new hypothesis and the existing hypothesis(s) must have ≥ 0.20 certainty.

**Procedure:**

1. Grep ALL ch30 sec-01–sec-08 cascade files for the shared downstream node's biochemical terms (gene, enzyme, signaling molecule, physiological endpoint).
2. Read the existing cascade entries for ≥20 lines of context each.
3. Determine the convergence pattern:

   | Pattern | Example | sec-09 subsec to update |
   |---------|---------|------------------------|
   | Two mechanisms converge on same receptor/enzyme | TRPM3 + ASIC3 → Ca²⁺ overload → PEM | `subsec-01-the-dopamine-convergence-node/` (or appropriate existing subsec) |
    | Two mechanisms converge on same clinical endpoint via different paths | immune → fatigue AND metabolic → fatigue | `subsec-03-the-perfusion-delivery-vs-mitochondrial-production-node/` or create new subsec |
   | Mechanical vs biochemical → same physiological endpoint | skeletal asymmetry → PEM AND autoimmune → PEM | `subsec-04-the-mechanical-vs-biochemical-dichotomy/` |
    | New convergence pattern, no existing subsec fits | — | Create new `subsec-<NN>-<snake-case-pattern>/` under `sec-09-cross-hypothesis-convergence-patterns/` |

**Anti-force rule:** If `zg`/grep produces zero meaningful overlaps (semantic hits on shared endpoints, lexical hits on common gene names, or no mechanistic convergence), do NOT force a convergence. The sec-09 section accepts null results. The procedure assumes convergence MAY exist, not that it MUST. A candide "no convergence nodes found — skip" is a valid and valuable finding.

4. **If an existing sec-09 subsec covers this pattern:** append to that file:
   - A new `=== <New Hypothesis> → <Endpoint>` heading
   - 1–2 paragraphs describing how the new hypothesis converges
   - Cross-references: `@sec:<new-cascade>` (new) + `@sec:<existing-cascade>` (old)
   - Convergence node certainty: min(new_cert, existing_cert)
   - `*Consequence:*` field

5. **If a NEW convergence pattern is discovered** (no existing sec-09 subsec fits): create a new `subsec-<NN>-<snake-case>/subsec-<NN>-<snake-case>.typ` and add its `#include` to `sec-09-cross-hypothesis-convergence-patterns.typ`.

6. **Skip if:** Zero convergence — the new cascade's nodes don't overlap with any existing cascade. Note in report: "sec-09: no convergence nodes found — skip."

---

### Step 9 — Pharmacodiagnostic Matrix (sec-13) Update

**Trigger:** A new drug (not previously in sec-12) was added with differential diagnostic value, OR an existing drug gains a new cascade interception point that changes its diagnostic inference.

**Procedure:**

1. Read `sec-13-pharmacodiagnostic-matrix.typ`.
2. The matrix maps (drug × mechanism) → diagnostic inference. If the new cascade introduces a column (new mechanism) not yet in the matrix AND the drug's diagnostic inference is differential → add a column to the matrix.
3. If a new drug was added to sec-12 AND it has at least one diagnostic inference (`#strong[+]` or `#strong[−]`) → add a row to the matrix.
4. **Format:** The matrix uses `#table(columns: N, ...)`. Count existing columns before adding. Match the Typst table syntax exactly. Example of adding a row (new drug) and column (new mechanism):
   ```
   // Existing header row + --- separator; append new column header:
   // [Header1], [Header2], [...], [New Mechanism (0.XX)]

   // Existing data rows; append new drug row:
   // #show regex("..."): set text(fill: green) ... [New Drug] , [-] , [0.XX] , [+] , ..., [X]
   ```
   Read `sec-13-pharmacodiagnostic-matrix.typ` before editing. Never re-indent or reformat existing rows — minimal diff: add one column to the header separator row, add one data row for the new drug, extend existing rows with a new final cell.
5. **Skip if:** Zero new drugs AND zero new mechanisms with diagnostic value. Note in report: "sec-13: no new matrix rows/columns — skip."

---

### Quality Gates

- [ ] ch30 category assigned (sec-01–08) with rationale
- [ ] Overlap check completed — no duplicate cascade files created
- [ ] Cascade trace has ≥4 biochemical steps per branch
- [ ] At least one drug identified per branch node (or explicit: "no drug known to target this node")
- [ ] Cascade has discriminating value — if every identified intercepting drug has specificity ≤ 0.30, the cascade provides zero differential diagnostic value. Gate: document in ops/ only as "cascade attempted — no discriminating value." Do NOT create ch30 files.
- [ ] At least one "if works vs if fails" pair with explicit certainty AND off-target analysis
- [ ] Discriminating probe identified, OR explicit "no clean discriminator exists" statement
- [ ] All drug `@sec:` labels verified by grep — never guessed
- [ ] All mechanism claims have `@sec:` cross-references to Part II chapters
- [ ] `#import "/src/main/typst/lib/clinical-caution.typ": clinical-caution` at file top + `#clinical-caution()` call present in each cascade `.typ` file (ensure `src/main/typst/lib/clinical-caution.typ` exists — idempotent create, see guard creation code above)
- [ ] Parent sec-* `#include` updated
- [ ] sec-12 entries updated (`*Appears in:*` lines) or created (alphabetical, correct format)
- [ ] sec-09 convergence update completed OR skip noted
- [ ] sec-13 matrix updated OR skip noted
- [ ] Pruning rules applied (drug cert ≥ 0.40, cumulative inference ≥ 0.05)
- [ ] Ch30-specific build check — all new `#include` directives resolve (verify via `nix build` in Phase 5b)

---

### Model note

Phase 5d requires reasoning across mechanistic biochemistry, pharmacology, and differential diagnosis. Run it at `proxy/11-l-lieutenant` (see Model Policy rule 1). If the phase's working context exceeds the 262K window, partition: trace per cascade branch — a branch fits by construction, and window size is never an escalation ground (Model Policy rule 2a). If the session model is below 11-l-lieutenant → **STOP and ask the user** (does NOT silently skip the phase): "Phase 5d runs below its required rank in this session. (a) run 5d in a one-shot subagent at `proxy/11-l-lieutenant`, (b) run 5d in the current session accepting lower reasoning fidelity, (c) explicitly waive 5d and record it as WAIVED." Do not silently skip — a waived phase must be recorded so the completion audit can distinguish it from an omission. Continue with remaining phases only after the user decides.

**Report:** "Phase 5d complete: N cascade branches traced, M drug→node pairs, K discriminated probes, L sec-12 entries updated/created, P sec-09 convergence patterns added/updated, Q sec-13 matrix rows/columns added. Cascades cert ≥ 0.30: R integrated into chapter; cert 0.10–0.29: S ops-only; cert < 0.10: T skipped. Ch30 files created/modified: <list>. Pruned branches: U. Cascade trace at `ops/integration-guides/pathway-drug-trace-<topic-slug>.md`."

## Phase 5b — Intermediate Build Check

**Note:** Phase 5b (build check, `b` = build) runs after Phase 5d (pathway-to-drug + ch30 cascade integration, `d` = drug/ch30) and Phase 5c (differential analysis, `c` = clinical), before Phase 5a (falsifiability, `a` = audit) and Phase 5z (glossary review, `z` = glossary). The lettering reflects content type, not execution order. Execution sequence: 5 → 5d → 5c → 5b → **G2 (Phase 5g)** → 5a → 5z. Phase 5d is the ch30 integration phase — it includes cascade section creation, sec-12 entry updates, sec-09 convergence checks, and sec-13 matrix updates. Phase 5d runs before 5c so that cascade-to-drug mappings are complete when 5c writes per-medication differential entries; if a topic triggers both, 5d's cascade nodes are available for 5c to cross-reference. Phase 5z (glossary review) runs after 5a when all chapter content is finalized. When new ch30 sec-12 entries are created by 5d, Phase 5z MUST also verify the glossary has corresponding entries (or add them).

**Agent:** main session | **Model:** current

1. `git add <files-modified-or-created-in-Phases-5/5d/5c>` — stage ONLY Phase 5 files, including new ch30 subsec-* directories, sec-12 entries, sec-09 updates, and sec-13 modifications. Use explicit file list from Phase 5/5d/5c reports.
2. **Mechanical structural gate (run BEFORE the build — grep, not judgment).** These checks mechanically enforce requirements the prose rules already impose (Phase 3 integration rules, Invariants). Count added gated environments vs added mandatory fields in this cycle's diff:
   ```bash
   # a) Non-specialist consequence (Invariant): every gated environment carries *Consequence:*
   envs=$(git diff HEAD -- '*.typ' | grep -cE '^\+.*#(hypothesis|fhypothesis|speculation|prediction|clinical-finding|synthesis|achievement|open-question|limitation)\(' || true)
   cons=$(git diff HEAD -- '*.typ' | grep -cE '^\+.*\*Consequence:\*' || true)
   # b) Falsifiability (Phase 3 rule): every new hypothesis/speculation carries a
   #    *Falsifiable prediction* OR the explicit *Critique: structurally unfalsifiable* note
   hyps=$(git diff HEAD -- '*.typ' | grep -cE '^\+.*#(hypothesis|fhypothesis|speculation)\(' || true)
   fals=$(git diff HEAD -- '*.typ' | grep -cE '^\+.*(\*Falsifiable prediction|Critique: structurally unfalsifiable)' || true)
   ```
   This is a **tripwire, not the authoritative audit** (multi-line environments make the counts approximate — a FAIL means "inspect by hand", a PASS does not certify). The semantic audits remain in Phases 3.5, 5a, and 11. Any FAIL → fix or explain in the report before building. **MIXED/CONCURRENT mode:** run the same greps against the explicit per-phase file list from the plan, not `git diff` — the diff would count other cycles' environments (Invariants: tree-mode discipline).
3. `nix build` — **quiet output: redirect to a log, read errors only, never paste the full log into context** (build logs are the largest context consumer in the pipeline):
   ```bash
   nix build > tmp/build-5b.log 2>&1 || grep -E "error" tmp/build-5b.log | head -40
   ```
   Common Phase 5 errors: new `@CitationKey` references not matching bib, `<` in prose, new `#include` directives to files not yet staged, new ch30 `#include` directives in parent sec-*.typ files referencing unstaged subsec-* files, incorrect Typst syntax in cascade entry files (missing `#import`, broken `@sec:` labels)
4. Fix ALL errors before proceeding to Phase 5g (gate G2) and Phase 5z (glossary review)
5. Report: "Phase 5b build: PASS / FAIL (N errors fixed). Structural gate: [PASS / FAIL — inspected]. Intermediate build checks at Phase 3a: [PASS/FAIL], Phase 5b: [PASS/FAIL]."

---

## Phase 5g — Gate G2: Cascade / ch30 Layer Review

**Agent:** main session + `/review-typst` + `/review-convergence` + clinician/sophist personas (read-only) | **Model:** `proxy/11-l-lieutenant`

**Runs:** after the Phase 5b build check, before Phase 5a. Full tier; Lightweight skips it (no 5c/5d output on the Lightweight path — record the condition, do not self-waive).

**Scope:** every file created/modified in Phases 5, 5c, 5d — new cascade `subsec-*`/`subsubsec-*` files under `part3-treatment/ch25-mechanistic-cascade-tracing/` (this skill's "ch30"), the parent `sec-*.typ` `#include` lists, `sec-12-*` medication entries, `sec-09-cross-hypothesis-convergence-patterns/` updates, the `sec-13-pharmacodiagnostic-matrix/` table, and `part3-treatment/ch24-medication-response-reference/` differential entries. Name the checkpoint `review-convergence-<topic-slug>-G2.md`.

**Why here:** cascade content is pure derivation — drug→node inference certainties, off-target analyses, discriminating probes, pruning arithmetic — built from Phase 3 mechanisms and Phase 5 reassessed certainties. Nothing downstream re-derives it: Phase 6 cites it, Phase 7 inherits its certainties, 10a condenses it, 10b propagates it. The sec-13 matrix is format-fragile (`#table(columns: N, ...)`, minimal-diff rule). Phase 5d's own quality gates are a self-check; this is the independent pass over the same material, at the point where a fix is still one file.

**Gate type: premise.** Cascade chain validity, per-inference certainty discipline, off-target
analysis, pruning arithmetic, and label/include integrity are properties later phases do not
invalidate. Text is not certified here: cascade files are touched by 10a (condensing) and sec-12/13 by
10b (treatment-strategy propagation), so those regions re-open by design — handle them by the Re-open
rule.

**Checks:**

1. **Cascade chain validity** — ≥4 biochemical steps per branch; every step carries `Intercept` / `If works` / `If does NOT work`; inference certainties are per-inference with written justification, never inherited from the parent hypothesis; off-target analysis present for every intercepting drug and the inference stated as surviving or not surviving under off-target explanation; pruning arithmetic recomputed (cumulative cert = cascade × drug cert × specificity factor), gray-zone (0.04–0.06) decisions documented; "no clean discriminator exists" statements carry a rationale.
2. **5c ↔ 5d conflict check** (joint-trigger rule) — do 5c's drug-level differential predictions contradict 5d's cascade-level predictions for the same drug? Consistency note in both outputs.
3. **sec-12 / sec-13 integrity** — every `@sec:` label verified by grep, never guessed; matrix column count matches the added header separator cell and every extended data row; existing rows not re-indented or reformatted; new sec-12 entries complete (`+`, `−`, `SE`, `W`, `Severity`).
4. **Include integrity** — new `subsec-*` present in the parent `sec-*.typ` `#include` list in the correct position; new sec-* parents wired into `ch30-mechanistic-cascade-tracing.typ`.
5. **Cross-reference to the Phase 3 `@sec:` label** present in every cascade file.
6. **Mechanical classes** (same list as G1 step 1: spelling, formatting, label/xref resolution, honesty lint) run on the Phase 5/5c/5d file list.
7. **Adversarial, scoped** — clinician-auditor (is the cascade usable at the bedside, or is it a mechanism diagram with no decision attached?) and sophist-auditor (does the "if works / if fails" inference follow from the node it names?).
8. `/review-typst` → 2 consecutive zero-finding rounds.

**Gate:** Phase 6 does not sweep the corpus with cascade-derived citations, and 10a does not condense cascades into a `#synthesis`, until G2 is clean. Phase 6's Evidence Quality Floor and certainty bumps inherit cascade certainties verbatim — an unverified cascade certainty propagates into registry bumps.

**Report:** "Phase 5g (G2) complete: N rounds, M findings fixed (cascade logic: a, 5c↔5d conflicts: b, sec-12/13 integrity: c, include integrity: d, typst: e, adversarial: f). Files certified: <list>. Ledger updated."

---

## Phase 5a — Falsifiability Sweep (Verification)

**Agent:** `falsifiability-auditor` | **Model:** `proxy/11-l-lieutenant` (see Model Policy) | **Execution:** foreground (report → main session fixes)

**Run after gate G2 (Phase 5g), before Phase 5z.** This is a verification sweep — most falsifiability work should have been done inline during Phases 3 and 5. Scope: `.typ` files modified/created in Phases 3 and 5. **Dedup with G1:** Phase 3 content already carries gate G1 (Phase 3c: citation battery Stage 1 + Stage 2, typst pass, adversarial pass, falsifiability confirmation). Do not re-run Stage 1/Stage 2 on files G1 sealed — run the battery on Phase 5/5c/5d content, and spot-check 3 keys at random across the union. Any Phase 3 defect found here is recorded in the Convergence Ledger as a **gate omission** (G1's battery did not run, or ran shallow) — not absorbed silently into this phase's counts.

1. Invoke `falsifiability-auditor` at `proxy/11-l-lieutenant` (harness-registered — see Agent Registry) on the changed files (CLEAN mode: `git diff --name-only HEAD | grep '\.typ$'` + `git ls-files --others --exclude-standard | grep '\.typ$'`; MIXED mode: use the explicit file list from plan reports — `git diff` would include unrelated files). Scope the auditor to the new section(s) of this cycle, not the whole changed file if the file is shared/pre-existing.
2. **Gate:** Every `#hypothesis()`, `#fhypothesis()`, `#speculation()`, and `#prediction()` that was newly integrated must have at least one falsifiable prediction.
3. Fix any that slipped through inline checking:
   - Criterion: "weakly" or missing falsifiability → add a specific, testable prediction (what observation would refute the hypothesis)
    - If a hypothesis is structurally unfalsifiable (accommodates any outcome) → add explicit note: "Critique: structurally unfalsifiable." Retain current environment type and certainty — unfalsifiability is a *methodological* property, not an *evidential* one. A well-evidenced but vague claim stays at its evidence-based certainty with the unfalsifiability flag. Only reclassify to `#open-question` if the claim is also poorly evidenced (certainty < 0.30, same as the Phase 3 falsifiability rule above).
   - If unsure how to falsify → pause and ask user before proceeding.

**Gate:** ALL new hypotheses/speculations must be falsifiable or explicitly flagged as structurally unfalsifiable before Phase 6 begins. No hypothesis ships to review without a falsifiability check.

**Checklist cross-check (delegated, two-stage citation battery):** The `falsifiability-auditor` also verifies Standing Epistemic Checklist items #1–#2 on ALL new environments from Phases 3 and 5:
- **Stage 1 — citation existence (deterministic, runs first, no LLM):** resolve each new `@CitationKey`'s DOI/PMID against public registries (Crossref → PubMed → ClinicalTrials.gov). Verdicts: `exists` → proceed; `FABRICATED` (no such record) → BLOCK, mark [refuted] in the report; `unresolvable` (network/rate-limit) → do NOT accuse — retry, then hand-check; `unparseable` (no resolvable id) → manual verification required, never auto-pass.
- **Stage 2 — claim-vs-fragment (four axes):** verify every fragment in `ops/research/fragments-<topic-slug>-<date>.md` against the source PDF text (abstract if no PDF) — run `java ops/scripts/fragment_drift.java <fragment-files>` for the deterministic containment/figure/congruence checks, then apply the four-axis judgment on top (the script proves containment and figure presence; it cannot prove the claim is fairly represented). Judge four axes per figure-bearing claim: **direction** (improves/worsens; significant vs trend), **cohort** ("all patients" ≠ "HR+ subset"), **endpoint** (fatigue ≠ PEM; one outcome ≠ another), **arm** (which figure belongs to which treatment). Any axis mismatch → claim refuted → fix the environment or delete the figure. Missing fragment → unverified figure (blocking for this cycle's content).
- (c) sample 3 additional keys at random for claim-fidelity spot-check beyond the fragment set. Report discrepancies in the Phase 5a report.

**Report:** "Phase 5a complete: N hypotheses audited across Phases 3 and 5 (K fully falsifiable, L weakly, M unfalsifiable fixed/flagged). Stage 1 existence: [E exists / F fabricated-blocked / U unresolvable / P unparseable]. Stage 2 fragments: [N checked, M four-axis mismatches refuted]. Standing epistemic checklist cross-check: [#1: P keys verified, Q discrepancies] / [#2: R claims checked, S evidence-type corrections]. Inline coverage: X% already handled during integration."

**Subtree status update (after Phase 5a):** Now update node statuses in `ops/plans/hypotheses-trees/subtrees/<topic-slug>.md`:
- Integrated (Tier 1–2) → `✅`
- Tree-only (Tier 3) → `↩️`; set `Children` = `—`; set `Status` note in plan file tracking table: "Tier 3 — available for future cycles"
- Skipped (no relevance) → `🚫`; set `Children` = `—`; set `Status` note in plan file tracking table: "skipped: [reason]"
- Queued for child `/integrate-topic` → `⏭️`; set `Children` = `subtrees/<child-slug>.md`
- Reclassified during Phase 5 (integration-driven, e.g., Tier 2 → `#speculation` when Phase 4a said `hypothesis`) or Phase 5a (falsifiability-driven) → update `Env` field to match actual chapter environment
- If Phase 5 reassessment adjusted any usefulness scores → update `mech/tx/expl/math/dx` columns in the subtree file to match reassessed values
- If Phase 5 reassessment adjusted certainty → update `Cert` column in the subtree file to match reassessed value
Update integrated count in root `hypotheses-trees.md` subtree index row.

---

## Phase 5z — Glossary Review

**Agent:** main session | **Model:** `proxy/08-l-warrant-officer` (mechanical check — free rank, see Model Policy)

**Purpose:** Scan newly added prose for undefined acronyms, medication names, and key terms that lack a tooltip entry in `src/main/resources/glossary-en.json`. Prevent new content from introducing orphaned terminology that readers can't hover-to-explain.

**Trigger:** Always run after Phase 5a (content final). Skips if no `.qmd` or `.typ` files were modified in Phases 3–5.

**Procedure:**

1. Extract all newly added acronyms/terms from the modified content:
   ```bash
   # From .qmd files (web)
   git diff --name-only HEAD | grep '\.qmd$' | xargs grep -rohP '\b[A-Z]{2,}(?:/[A-Z]{2,})?(?:\d)?\b' | sort -u > tmp/new-terms.txt
   # From .typ files (paper)
   git diff --name-only HEAD | grep '\.typ$' | xargs grep -rohP '\b[A-Z]{2,}(?:/[A-Z]{2,})?(?:\d)?\b' | sort -u >> tmp/new-terms.txt
   ```
   Also grep for medication/generic names and long technical terms (lowercase, multi-word) that appear in the new prose.

2. Cross-check against `src/main/resources/glossary-en.json` keys:
   ```bash
   jq -r 'keys[]' src/main/resources/glossary-en.json | sort -u > tmp/glossary-keys.txt
   awk 'length >= 3 && NF' tmp/new-terms.txt | sort -u > tmp/new-terms.sorted.txt
   comm -23 tmp/new-terms.sorted.txt tmp/glossary-keys.txt > tmp/glossary-missing.txt
   ```

3. **Filter false positives:**
   - Skip: Roman numerals (I, II, III, IV, V, VI, VII, VIII, IX, X, XI, XII, XIII, XIV, XV)
   - Skip: common English words caught by the regex (THE, AND, FOR, WITH, THIS, THAT, FROM, HAVE, WILL, WHEN, THEN, THAN, ONLY, ALSO, VERY, MUCH, SUCH, EACH, MANY, SOME, MOST, LESS, MORE, OVER, UNDER, INTO, ONTO, UPON, WITHIN, THERE, THEIR, ABOUT, AFTER, OTHER, WHICH, WOULD, COULD, SHOULD, BEEN, BEING, DOING)
   - Skip: single-character symbols, HTML entities, LaTeX commands
   - Skip: file-extensions-as-words (.PDF, .CSV)
   - Keep only: biomedical acronyms, medication names, methodological/statistical abbreviations, disease names, anatomical abbreviations, gene/protein symbols, pathway names

4. **For each remaining term, add to `src/main/resources/glossary-en.json`:**
   - `label`: the term itself
   - `category`: classify (medication, supplement, enzyme, pathway, condition, measurement, method, etc.)
   - `definition`: one-sentence explanation accessible to an educated non-specialist
   - If medication: add `generic`, `brand`, `class`, `rx` fields following existing schema
   - Use bracket notation for `class` in JSON (JS reserved word)

5. **For medications found in prose but in `glossary-en.json` only as bare molecules** (e.g., "Naltrexone" defined as a molecule but "LDN" is the clinical usage entry), ensure both forms are covered.

6. Set `category` to `treatment` for non-drug interventions (CBT, GET, HBOT, pacing, etc.) that don't fit medication/supplement.

| Category | Examples |
|----------|----------|
| `medication` | LDN, Gabapentin, Amitriptyline, Propranolol |
| `supplement` | CoQ10, NAC, Magnesium, Vitamin D |
| `medication_class` | SSRI, SNRI, TCA, NSAID |
| `treatment` | CBT, GET, HBOT, pacing, FODMAP |

**Guard:** If >20 missing terms found → pause and ask user: "Found N potential new glossary terms (<list first 10...>). Add all, or curate?" Wait for answer. This prevents spamming the glossary with noise from a large integration.

**Report:** "Phase 5z complete: N new glossary entries added, M terms identified but filtered (false positives / already covered by existing entries). Terms added: [list]."

---

## Phase 6 — Retrospective Adaptation (Evidence → Claim)

**Agent:** main session | **Model:** current

**Purpose:** New evidence doesn't only add new content — it changes what the paper already says. Phase 6 sweeps pre-existing content for claims that overlap with the new *evidence* and adapts them: reinforced if aligned, corrected if contradicted, left unchanged if the new evidence is too weak/indirect to justify any change. **Scope: evidence→claim only.** Hypothesis→hypothesis relationships are handled in Phase 7.

### Evidence Quality Floor

**Before any adaptation**, check the Phase 1 certainty of each paper driving the new evidence:

| Incoming certainty | Permitted action |
|--------------------|-----------------|
| ≥ 0.70 | Full adaptation including +0.10 bumps per the Certainty Adjustment Table; at most one adjustment per claim per paper (a single paper may drive adjustments to multiple claims) |
| 0.60–0.69 | Full adaptation; at most one +0.05 bump per paper; **no** +0.10 bumps |
| 0.40–0.59 | Citation insertions only (both supporting AND contradicting); **no** certainty bumps; contradiction → add inline caveat with citation (visible in paper, not just in report) |
| < 0.40 | Overlap noted in report only; **do not edit** pre-existing content. Record as "overlap deferred — incoming certainty too low." |

**Safety override (explicit exception to Visibility Symmetry invariant):** The <0.40 "do not edit" rule does NOT apply to safety-critical evidence (adverse effects, contraindications, drug interaction warnings) OR efficacy-refuting evidence (evidence that a treatment is ineffective). Both harm signals and inefficacy signals must be annotated as caveats in the paper (e.g., "⚠ Preliminary evidence [certainty 0.30] suggests [adverse effect X / no efficacy for Y] — @CiteKey"). This is a deliberate precautionary exception to the general visibility symmetry: safety-relevant information — whether about harm or futility — is too important to suppress on quality grounds. Positive findings at <0.40 remain deferred; negative/safety findings at <0.40 are surfaced.

**Visibility symmetry:** At every tier, confirming and contradicting evidence must receive equal visibility in the published paper. If a supporting citation is added to chapter text, a contradicting citation at the same certainty tier must also be added to chapter text (not relegated to a transient report).

**Only** the core paper(s) with certainty ≥ 0.60 drive certainty adjustments. Supporting papers (certainty < 0.60) may be cited but do not change certainties.

### Search Protocol

**Step 0 — Semantic claim matching (MANDATORY before grep):**

Grep-based keyword matching may miss contradictions where the new evidence and an existing claim describe the same mechanism using different terminology. Before the grep step, run a semantic pass with `zg`:

1. From the repo root, run `zg query` per mechanism/key-finding from Phase 1–3, phrased as a question about the workspace — e.g. `zg query "which environments claim ion channel dysregulation in sensory neurons"`. `zg` retrieves existing claims that relate by meaning, even where the wording differs (a paper finding "no TRPM3 involvement in pain" still matches a registry entry about "ion channel dysregulation in sensory neurons"). Prefer the hypothesis registry (`zg query ... --glob '*hypothesis-registry*'`) plus the broad workspace query; `zg` lifts the old 30-entry manual-scan budget since it no longer requires reading every registry row.
2. For each semantic match returned: read the surrounding claim, confirm the mechanism relationship (same mechanism, different terminology vs. lexical-only gene-name hit), and record the registry label / chapter environment, the claim summary, and the Phase 1 paper(s) that relate. Verified matches bypass the grep step and enter the adaptation pipeline directly.
3. Distinguish genuine semantic matches from lexical-only hits (shared gene name, unrelated pathway) — classify the latter under Phase 6's "No Action / lexical only" category.

1. **Mandatory synonym expansion:** Before searching, generate 3–5 semantic variants per mechanism from Phase 1–2 (medical synonyms, abbreviations, pathway names, gene/protein names). Store the synonym map in `tmp/synonym-map-<topic-slug>.md` for reproducibility.
2. **Glossary/index check:** Read the paper's glossary or index (if one exists) to find project-specific terminology for each concept.
3. Generate search terms from Phase 1–3: key mechanism names, drug names, symptom domains, author last names + all synonym variants.
4. **Semantic sweep first (`zg query`):** From the repo root, run one `zg query` per mechanism/knowledge-domain carrying the evidence (e.g. `zg query "immune complex complement activation in ME/CFS"`) plus one broad query per synonym variant. `zg` returns pre-existing claims whose *meaning* overlaps even when they use none of the literal search terms — this is what catches the cross-terminology contradictions the synonym map cannot. Run it before the exact-term grep.
5. **Exact-term grep second:** `rg`/`grep` across all `.typ` files for each literal term (original + synonyms simultaneously) to catch direct name matches the vector index may under-rank.
6. For each match (from either pass): read ≥ 10 lines of context; determine if the pre-existing claim engages with the same mechanism. Classify lexical-only hits (shared gene name, unrelated pathway) separately from genuine mechanism overlaps.
7. **Coverage check:** report total matches examined vs. total matches found, per pass (zg semantic vs. rg exact). Report synonym map used.

**Budget:** If > 30 candidate matches → prioritize in this order: hypothesis environments > treatment recommendations > biomarker discussions > drug warnings > phenotype descriptions > cross-disease comparisons > research gap statements. Stop at 30 (context window constraint — each match requires ≥10 lines of reading); record remaining as "sweep truncated — N matches unexamined." Phase 11 review agents may independently catch contradictions in truncated matches — truncation is not permanent exclusion.

### Adaptation Rules

For each overlap, classify the relationship and apply **one** primary action. Categories are exhaustive and mutually exclusive; if evidence falls on a boundary, default to the more conservative category (ambiguous > reinforcement, no action > ambiguous). **Classification errors toward false contradiction are safer than toward false reinforcement.**

#### 1. Reinforcement (evidence aligns with pre-existing claim)

| Action | When |
|--------|------|
| Add cite `@NewCiteKey` | New evidence supports an existing mechanistic claim |
| Raise certainty +0.05 (only if incoming certainty ≥ 0.60; see Certainty Adjustment Table below for +0.10 conditions) | External validation strengthens a pre-existing hypothesis. State reason: "0.XX→0.YY: externally validated by [source]" |
| Add cross-ref `@sec:new-section` | New section provides deeper treatment of the same mechanism |
| Update "no data exist in ME/CFS" → "no ME/CFS-specific data; mechanism validated in general population by [source]" | New evidence provides relevant non-ME/CFS data. Never say "partially validated" without the qualifier |
| Add treatment-mechanism cite, labelled as mechanistic | New evidence supports an intervention's mechanism. Format: `@CiteKey` preceded by "mechanistic rationale:" to distinguish from clinical outcome evidence |

**Guard — "Never silently inflate":** A reinforcement action that changes certainty OR crosses a threshold (speculation 0.45 → hypothesis) must document: (a) whether the new evidence is ME/CFS-specific or general-population, (b) whether it's mechanistic or clinical, (c) the incoming certainty of the paper driving the bump.

**Guard — "Never silently discount":** A contradiction action that changes certainty must document: (a) whether the new evidence is ME/CFS-specific or general-population, (b) whether it's mechanistic or clinical, (c) the incoming certainty of the paper driving the reduction. Symmetric with the inflation guard.

**Escalation:** If reinforcement pushes certainty across a threshold (≥ 0.45, ≥ 0.70), consider: should this claim be promoted to a dedicated section, or should the environment be reclassified (`#speculation` → `#hypothesis`)?

#### 2. Contradiction (evidence conflicts with pre-existing claim)

| Action | When |
|--------|------|
| Add `#limitation` or inline caveat with `@NewCiteKey` | New evidence weakens a prediction or suggests a different mechanism |
| Lower certainty (see table below) | External contradiction weakens a hypothesis. Only if incoming certainty ≥ 0.60 |
| Add competing-mechanism note | New evidence supports an alternative explanation |
| Flag as unresolved tension | Both pre-existing claim and new evidence have comparable-quality supporting data (both ≥ 0.60 certainty, similar n, similar journal tier) |
| Queue for dedicated `/integrate-topic` | Contradiction is a substantive topic needing its own literature review |
| **Remove or rewrite the claim** (with documented rationale) | **Direct refutation by superior evidence** — new study is larger, better-designed, and published in a higher-tier journal. Delete the refuted claim; do not merely annotate. Leave a one-line note: "[Claim] removed — refuted by [source, n=X, journal]." |
| **Never silently delete** — all deletions outside the removal row above must be recorded with file, line, and rationale | Deletions not covered by the removal row above (e.g., trimming redundant text, removing outdated data) |

**Guard — Certainty reduction:** If evidence warrants reducing a claim's certainty below 0.10 in a single cycle, flag for human review before applying — but do not cap the reduction. The evidence determines the certainty, not an artificial floor.

**Escalation:** If a contradiction reveals a gap large enough that the pre-existing section needs substantial rewriting (not just annotation), or if the contradiction itself is a distinct topic with its own literature base, queue as `/integrate-topic`. If the removal row (above) deletes a claim that other sections depend on, those dependent sections must be updated or flagged as needing review.

#### 3. Ambiguous (evidence partially aligns, partially diverges)

| Action | When |
|--------|------|
| Add qualified cite with both the supporting AND diverging finding | Evidence supports one aspect but contradicts another |
| Add `#open-question` | Evidence changes the question but doesn't resolve it |
| Split the pre-existing claim into two | New evidence shows it conflates two separate mechanisms |

#### 4. No Action (overlap exists, but adaptation not warranted)

| Action | When |
|--------|------|
| Record in report as "overlap noted, no action" | Evidence is too tangential, too weak, or too preliminary to justify any edit |
| Explicit reason required | e.g., "mechanism overlap is lexical only (same gene name, unrelated pathway)," "incoming certainty 0.20 — below edit threshold," "pre-existing claim already cites stronger evidence" |

### Certainty Adjustment Table

**All adjustments gated on incoming evidence certainty (per the Evidence Quality Floor above).** Adjustments are per-cycle. Each edit must record the new certainty value directly in the claim's text (e.g., `*Certainty: 0.45.* (0.40→0.45: externally validated by [source])`) so that cumulative history is self-documenting in the claim itself.

| Adj | Condition | Incoming evidence must be |
|-----|-----------|--------------------------|
| +0.10 | Direct ME/CFS replication of exact mechanism (n ≥ 50, pre-registered, AND conducted by an independent lab) | certainty ≥ 0.70 |
| +0.05 | External validation of the general principle (large-scale, different lab, top journal; non-ME/CFS population acceptable) | certainty ≥ 0.60 |
| +0.05 | Multiple independent lines now converge — at least one must be human data, at least two must be from different labs | certainty ≥ 0.60 per line |
| 0 | New evidence is consistent but adds no independent validation (same lab, same cohort, re-analysis, or incoming certainty < 0.40) | — |
| −0.05 | Partial contradiction (different direction, smaller effect, or cross-disease mismatch) | certainty ≥ 0.60 |
| −0.10 | Direct contradiction (null replication, opposite finding, comparable sample size) | certainty ≥ 0.60 |
| −0.15+ | Refutation by superior study (larger n, better design, higher-tier journal) | certainty ≥ 0.70 |

**Cumulative guards:**
- No claim exceeds certainty 0.95, regardless of supporting evidence.
- **Per-cycle cap:** No single hypothesis may receive more than one certainty bump (max +0.05 or +0.10) per integration cycle across Phases 6 and 7 combined. Multiple bump pathways in the same cycle do not stack.
- **Diminishing returns enforcement:** Before applying any bump, read the claim's self-documented certainty history in the chapter text. Count prior bumps. If 3+ prior bumps exist, apply the ≥ 0.70 incoming certainty requirement. This is an operational step, not just a rule — the main session must verify the count before approving.
- Certainty reductions are not artificially floored. If evidence warrants reduction below 0.10, apply it with human review flag.

### Certainty Bump Log (write to plan file after adjustments)

After all Phase 6 adjustments are applied, append entries to the plan's `## Certainty Bump Log` table:

```markdown
| Hypothesis | Phase | Old cert | New cert | Δ | Reason |
|------------|-------|----------|----------|---|--------|
| H-immune-paradox | 6 | 0.40 | 0.45 | +0.05 | External validation (Lancet 2024, independent lab, n=120) |
| NK-exhaustion-phase | 6 | 0.30 | 0.25 | −0.05 | Partial contradiction (smaller effect in replication) |
```

This log is the **mechanism of enforcement** for the per-cycle cap — before applying any bump in Phase 7, check the log: if the hypothesis already has a Phase 6 bump entry, reject any further +0.05 (the combined cap is ≤1 bump per hypothesis per cycle). The log is also the trigger for the Phase 9 G-UNSUSTAINED-CERTAINTY flag: ≥2 bumps for the same hypothesis in a single cycle fires the flag.

### Report

```
Phase 6 complete: M matches examined, N adapted
  Reinforcement:  R edits (C certainty bumps — specify ME/CFS vs general-population source)
  Contradiction:  T edits (Q reductions, L removals, U tensions flagged)
  Ambiguous:      A edits
  No action:      S overlaps deferred (D below quality floor, P too tangential/weak/preliminary)
  Truncated:      K matches unexamined (if budget exceeded)
  Skipped:        X matches had zero overlap (keyword hit, unrelated mechanism)
  Synonym map:    tmp/synonym-map-<topic-slug>.md

Coverage: N adapted + S deferred / M examined (if M < total grep hits, note remaining)
Zero-overlap case: if M=0 after deduplication, report "Phase 6: no overlapping pre-existing content found for search terms [list]."
Standing epistemic checklist: [no violations / #N ⚠ <description>].
```

Add to Phase 0 tracking: `6 | M matches examined, N adapted (R reinforced, T contradicted, A ambiguous, S deferred)`

---

## Phase 7 — Cross-Hypothesis Compatibility

**Purpose:** New hypotheses don't only interact with evidence — they interact with *each other*. Phase 7 maps how each newly integrated hypothesis relates to every existing hypothesis in the registry: which reinforce, which feed into, which conflict, which are independent. Output: compatibility matrix + reinforcement chains + conflict clusters + certainty adjustment proposals.

**Execution mode:** Phase 7 runs inline in the main session (current model). No separate agent is spawned — the main session performs all three steps below as a single integrated pass. The `hypothesis-compatibility-auditor` and `hypothesis-reinforcement-builder` agent files exist in `.opencode/agents/` for reference (audit checklist and reinforcement rules) but are not delegated to; the main session reads them for guidance and executes directly. This avoids the agent non-existence / blank output issues observed in prior cycles.

**Before starting Phase 7, verify agent output quality gate:** If a prior phase delegated to an agent that returned blank output, check whether the agent actually exists in `.opencode/agents/`. If it does not exist → escalate to user: "Agent `<agent-name>` not found in `.opencode/agents/`. Should I implement Phase N manually, or do you want to create the agent first?" Do not silently proceed with manual fallback; the user must approve the deviation from the cost model.

### Step 1 — Compatibility Audit (main session, inline)

1. For each newly integrated hypothesis, extract its mechanism terms (title, mechanism description, pathway/gene/protein names).
2. **Semantic candidate discovery (`zg query`):** From the repo root, run one `zg query` per new hypothesis phrased as a question about the mechanism — e.g. `zg query "which existing hypothesis involves <mechanism>" --glob '*hypothesis-registry*'`. `zg` retrieves existing registry entries (and chapter environments) that share the mechanism by *meaning*, even where the wording diverges — this finds pairs the literal-term index misses (a new "TRPV4 mechanotransduction in vascular tone" hypothesis should pair with an existing "endothelial shear sensing" entry that never names TRPV4).
3. **Exact-term cross-check:** For completeness, build a literal term index from the existing registry (title, mechanism, key references) and add any pair sharing ≥1 distinct literal mechanism term that `zg` did not surface. Union of the two → candidate-pair set.
4. For each candidate pair: `rg`/`grep` all `.typ` files for the shared terms — using the Phase 6 synonym map (`tmp/synonym-map-<topic-slug>.md`) if available — + read 20 lines of context per match to confirm the relationship is mechanistic (not lexical-only gene-name overlap).
5. Classify each pairwise relationship (reinforcement / feed-into / conflict / independent) with a relationship certainty (0.1–1.0).
6. Write output: `tmp/compat-audit-<topic-slug>-<date>.md`

**Independence validation:** For pairs classified as "independent," verify they share no common upstream mechanisms, shared assumptions, or common preconditions. If they do → reclassify as weak-reinforcement or weak-feed-into. Document: "Reclassified from independent: shares upstream mechanism [X] with [hypothesis Y]."

**Scale cap:** If the term index (Step 1) yields >200 candidate pairs, cap at 200. Prioritize by tiers: (0) pairs involving at least one hypothesis newly integrated in the current cycle (the point of Phase 7), then (1) pairs with the most shared mechanism terms, then (2) hypotheses in the same chapter, then (3) hypotheses with certainty ≥0.40. Document truncated pairs in report: "N pairs unexamined — deferred to Phase 11 review agents which independently sweep for contradictions."

**Guard:** If compatibility audit finds zero overlapping mechanism pairs (socioeconomic topics, pure methodological topics, or all new hypotheses are in systems with zero existing hypotheses in the registry) → skip Steps 2 and 3; report "Phase 7: zero mechanism overlap — no reinforcement/conflict pairs found." Still update the plan file. This is the most common outcome; the pipeline should handle it without error.

### Step 2 — Reinforcement Chains & Adjustments (main session, inline)

1. Build feed-into chains (H1→H2→H3) and reinforcement clusters
2. Identify conflict clusters
3. Propose certainty adjustments per rules below
4. Write all artifacts into the plan file

### Certainty Adjustment Rules

| Trigger | Adjustment | Guard |
|---------|------------|-------|
| Two independent lines converge on the same mechanism endpoint (different labs, different methods) | +0.05 to both | Both hypothesis certainties ≥ 0.20; at most one +0.05 per hypothesis per Phase 7 cycle |
| Feed-into chain: upstream H_a is well-established (cert ≥ 0.50) and downstream H_b's plausibility depends on the link | +0.05 to H_b; mark as "contingent on H_a cert ≥ 0.50" in chapter text, registry, AND plan file | Link relationship certainty ≥ 0.50. If H_a's certainty is later reduced below 0.50, the contingent bump is invalidated and H_b's certainty must be reduced accordingly. Future cycles must search for "contingent on" annotations before modifying upstream hypotheses. |
| Reinforcement between two speculative hypotheses (both < 0.30) | No bump | Mutual reinforcement is itself speculative |
| Conflict with substantially higher-certainty hypothesis (cert diff ≥ 0.20) | −0.05 to the weaker | Flag for human review before application |
| Conflict between moderately-different hypotheses (cert diff 0.11–0.19) | −0.05 to the weaker | Flag as "near-parity conflict — review context before applying" |
| Conflict between comparably-certain hypotheses (cert diff ≤ 0.10) | No change | Flag as "unresolved tension" |
| Any hypothesis already bumped 3+ times across prior cycles | Any bump requires that both hypotheses in the pair have certainty ≥ 0.50 | Diminishing returns guard (adapted from Phase 6's ≥ 0.70 rule to Phase 7's relationship context: since Phase 7 bumps are driven by hypothesis pairs rather than papers, the guard uses the paired hypotheses' own certainties as the quality signal) |

**Never exceed certainty 0.95.** Document every adjustment: "0.XX→0.YY: [reason] — [mechanism link]." Main session reviews all proposed adjustments from Step 2 before applying them — update the registry file directly (inline edit, no agent delegation):

### Step 3 — Apply Adjustments

**Agent:** main session | **Model:** current

Review the reinforcement builder's proposals. For each approved adjustment:
- **Update hypothesis registry:** Directly edit `src/main/typst/mecfs/part4-research/hypothesis-registry.typ` to change the certainty value, type, and label reference in the relevant entry row. Match existing format exactly.
- **Update chapter text:** Write the new certainty value into the claim's text with self-documenting provenance (e.g., `*Certainty: 0.50.* (0.45→0.50: reinforced by convergence with [hypothesis Y])`), same format as Phase 6 adjustments. This applies to ALL adjustments, not just threshold-crossing ones.
- **Cross-phase bump cap check:** Before approving any bump, verify whether the same hypothesis already received a Phase 6 bump in this cycle. If it did, reject the Phase 7 bump (per-cycle cap: max one bump across Phases 6 and 7 combined).
- If a bump crosses an environment threshold (speculation 0.45 → hypothesis), also reclassify the environment in the chapter text (e.g., `#speculation` → `#hypothesis`) and update the registry type column

**Gate:** All proposed certainty adjustments — both bumps and reductions — must be explicitly approved by the main session before application. Do not silently bump or lower.

**Certainty Bump Log:** After all Phase 7 adjustments are approved and applied, append entries to the plan's `## Certainty Bump Log` table (create one if it doesn't exist). Format same as Phase 6. Before appending any entry, check the log for any existing Phase 6 bump for the same hypothesis — if found, reject (per-cycle cap: ≤1 bump per hypothesis across Phases 6+7).

**Intra-cycle dependency check:** Before approving, verify no circular dependencies within the proposed adjustments. Specifically: if H_a is proposed for reduction (e.g., conflict with H_c) AND H_a feeds into H_b (proposed for bump contingent on H_a ≥ 0.50), and the reduction would take H_a below 0.50 → reject the contingent bump on H_b. Apply reductions first, then evaluate remaining bump proposals against updated certainties.

**Report:**
```
Phase 7 complete: N pairs audited
  Reinforcement:  R pairs (C chains built: longest K hops)
  Feed-into:      F pairs
  Conflict:       T pairs (X mutually exclusive groups, Y overlapping tensions)
  Independent:    I pairs (V reclassified from initial independent assessment)
  Certainty adjusted: J bumps, K reductions, L tensions flagged (no change)
  Plan file updated: ops/plans/<topic-slug>-integration-plan.md
  Standing epistemic checklist: [no violations / #N ⚠ <description>].
```

Add to Phase 0 tracking: `7 | R reinforcement pairs, F feed-in pairs, C conflict pairs, I independents; J certainty bumps, K reductions, L tensions flagged`

---

## Phase 8 — Build Verification

**Agent:** main session | **Model:** current

**Purpose:** Verify the paper compiles successfully. No agent delegation — the main session runs `nix build` directly.

**Pre-build staging (MANDATORY):** Before running `nix build`, stage all new and modified files:
```bash
# Stage ONLY files created/modified in Phases 3–7 (tracked in plan file reports).
# Use specific paths, not git add -A (which stages unrelated WIP changes).
git add <file-list-from-phase-reports>
```
The Nix derivation uses `git ls-files` to enumerate source files. Untracked `.typ` files are invisible to the build. Every build failure traced to an "include not found" error for a new file is caused by missing `git add`. Do not delegate this step — the main session executes it.

**MIXED-mode staging:** In MIXED mode (unrelated WIP in tree), `git add -A` is FORBIDDEN — it would stage another stream's work. Always use the explicit per-phase file list from the plan. The build derivation needs your new files tracked, but staging is per-topic; this is also what makes the Phase 13 commit scope clean.

**Build check at intermediate phases:** Phase 3a and Phase 5b are formal intermediate build checks with dedicated sections above — they catch import path errors, missing `#include` directives, citation key issues, and `<` escaping problems before downstream phases build on broken content. Phase 8 is the final build verification after all content changes (Phases 3–7).

**Phase 8 proper:** Full build verification after all content changes (Phases 3–7).

**Quiet build output (context discipline):** redirect the build to a log and read errors only — never paste the full log into context (build logs are the largest context consumer in the pipeline):
```bash
nix build > tmp/build-8.log 2>&1 || grep -E "error" tmp/build-8.log | head -40
```

**Citation key convention (enforced at Phase 3 build check):** Bib entries live in the split files `src/main/typst/mecfs/bib/*.bib` (there is NO `references.bib`). Keys use the `AuthorYEARkeyword` format with surname capitalized (e.g. `Batham2024MECFSAutoimmunity`), matching the existing corpus. All `@CitationKey` references in `.typ` files must match the key in the bib **exactly, preserving case**. Do NOT lowercase/PascalCase/re-case keys — cite them verbatim from the `.bib` file, which is ground truth (the agent's "bib keys produced" list is advisory only).

**Max 5 fix-verify iterations in Phase 8 proper.** Still failing → stop, report errors verbatim, offer rollback via `git reflog` or ask user before continuing.

**Report:** "Phase 8 complete: build PASS / FAIL (errors if FAIL). Intermediate build checks at Phase 3: PASS/FAIL, Phase 5: PASS/FAIL."

---

## Phase 9 — Integration Quality Assessment

**Agent:** main session | **Model:** current

**Purpose:** Measure whether the integration improved the paper or just made it longer — and do this BEFORE review convergence so quality flags are actionable. Activity metrics (Phase reports) ≠ quality metrics.

### Metrics to Compute

**Deterministic honesty lint (run first):** `java ops/scripts/honesty_lint.java <changed .typ files>` (warn mode). Adjudicate every finding inline: fix the claim, add a citation or hedge, or justify it (methodological statement, not an evidential one). Record counts in the report.

**Deterministic fragment drift re-run (immediately after):** `java ops/scripts/fragment_drift.java ops/research/fragments-<topic-slug>-<date>.md --strict` — Phase 6/7 adaptations stored fragments *after* Phase 5a's verification ran, so this re-run is the only mechanical check covering late-introduced numbers. STRICT mode: any drift blocks Phase 9 completion — fix the claim or the fragment first. Record counts in the report.

| Metric | Source | Signal |
|--------|--------|--------|
| Net certainty change | Sum of all certainty bumps and reductions across Phases 6–7 | Direction of evidential impact on existing claims |
| Reinforcement:contradiction ratio | Phase 6 report | **Interpret with caution**: the Evidence Quality Floor suppresses weak contradictions at <0.40 — this ratio partially reflects pipeline filtering, not just the evidence landscape. Report both the ratio and how many contradictions were deferred below the quality floor. |
| New falsifiable predictions | Phase 5a report | More = higher testability of new content |
| Paper length delta | `wc -w` on modified `.typ` files before/after for net delta; use `git diff --word-diff --stat` for gross additions count | Gross addition with few new hypotheses = verbose integration. |
| Tier distribution | Phase 5 report | High Tier-3 ratio = brainstorm produced mostly low-value ideas |
| Clinical relevance | Phase 2 clinical relevance assessment | HIGH/MEDIUM/LOW/NONE — carried from Phase 2 |
| Honesty-lint findings | `ops/scripts/honesty_lint.java` on changed `.typ` | Strong claims (absolutes, option-killers) without citation/hedge/stamp — each adjudicated: fixed, stamped, or justified |

### Quality Flags

| Flag | Condition | Action |
|------|-----------|--------|
| `BLOAT` | Gross words added (via `git diff --word-diff --stat`) > 2000 AND <3 new hypotheses/speculations | Review for verbose integration; consider condensing before Phase 10–11 reviews |
| `WEAK-EVIDENCE` | Phase 2 decision was PARTIAL, OR >50% of papers have certainty < 0.40 | Aligned with Phase 2 sufficiency gate by design |
| `CLINICAL-RISK` | Treatment environment integrated without harm literature search, OR `#clinical-finding` without evidence type stated, OR treatment claim with only preclinical evidence, OR treatment/clinical content without severity applicability statement, OR drug idea integrated without checking interactions with common ME/CFS co-prescriptions (Phase 5, Instruction H: Drug-Interaction Pre-Check) | Verify adverse effect search was done; add missing safety caveats; add severity applicability; run drug interaction check |
| `G-UNSUSTAINED-CERTAINTY` | ≥2 certainty bumps for the same hypothesis in a single cycle (detected via bump log) | Flag for human review — hypothesis certainty may be artificially inflated. Require explicit justification or revert to pre-cycle certainty. |
| `SLOW-CONVERGENCE` | (computed after Phase 11 — added to report retroactively; informational, not actionable) | Integration introduced structural issues |
| `HONESTY-LINT` | Unadjudicated honesty-lint findings remain after Phase 9 | List them for Phase 11 review scope. Flag is advisory while the lint runs in warn mode — switch the script to `--strict` (blocking) only after two cycles of measured false-positive rate |

**Note on net certainty direction:** Negative net certainty change is a *successful correction*, not a failure. Report direction without valence judgment: "Net certainty change: −0.15 (corrections predominated)." Positive direction is not inherently better than negative.

**Actionability:** If `BLOAT`, `WEAK-EVIDENCE`, or `CLINICAL-RISK` flags fire, address them in **gate G3 (Phase 9b, below)** — before Phase 10 (coherence) and Phase 11 (review convergence). BLOAT → condense verbose sections. WEAK-EVIDENCE → ensure all weak claims carry appropriate caveats. CLINICAL-RISK → verify adverse effect search was done; add missing safety caveats; ensure severity applicability is stated. Phase 9 computes; G3 fixes under independent review.

**Output:** Append quality summary to `tmp/synthesis-<topic-slug>-<date>.md`
**Report:** "Phase 9 complete: [metrics summary]. Honesty lint: [N findings, M fixed, K stamped, J justified]. Quality flags: [flags or NONE]."

---

## Phase 9b — Gate G3: Adaptation & Certainty Review

**Agent:** main session + `/review-convergence` + `/review-adversarial` (cynic, reductionist, devil-advocate — read-only) | **Model:** `proxy/11-l-lieutenant`

**Runs:** immediately after the Phase 9 metrics and flags, **before Phase 10 (coherence) and before 10a/10b write new content from these adaptations.** Full tier; Lightweight folds it into its single review pass. Skip condition: Phase 6 and Phase 7 made zero edits (zero adapted overlaps, zero adjustments) — record the condition with the Phase 6/7 report lines.

**Scope:** the Phase 6/7 diff — every pre-existing chapter file Phase 6 touched, `src/main/typst/mecfs/part4-research/hypothesis-registry.typ`, the plan's `## Certainty Bump Log`, and every environment Phase 6/7 reclassified. The scope is small by construction: Phase 6 is budgeted at 30 examined matches and Phase 7 caps at 200 pairs with ≤1 bump per hypothesis. Name the checkpoint `review-convergence-<topic-slug>-G3.md`.

**Why here — the irreversible layer.** Phase 6 edits and deletes claims in the **committed corpus** ("Remove or rewrite the claim … Leave a one-line note: '[Claim] removed — refuted by [source, n=X, journal]'"). Phase 7 moves registry certainties, creates `contingent on H_a cert ≥ 0.50` dependencies, and reclassifies environments when a bump crosses 0.45. Phase 10 then reads certainties for consistency, 10a condenses them into a `#synthesis`, and 10b propagates that synthesis into the abstract and the ch16 root-cause sections. An unanchored deletion or an unjustified bump found at Phase 11 has already become framing text in the most-read part of the paper. No other position audits this class cheaply.

**Gate type: premise (legality and anchoring), not prose.** G3 certifies that each adaptation is
permitted by the evidence-quality floor and the bump/reduction guards, that deletions are anchored to
their dependent sites, and that certainty changes are synchronized across chapter text, registry, and
tree. It does not certify the wording of the edited chapters: Phase 10 harmonizes terminology across
these same files and 10a/10b write new text from them, so wording re-opens downstream and is audited
at Phase 10, G4, and Phase 11.

**Checks:**

1. **Deletion integrity (the defect class this gate exists for).** For every Phase 6 removal, grep the deleted claim's labels, title terms, and mechanism terms across the tree; list every site that referenced it (chapter prose, cascade file, sec-12 `*Appears in:*`, sec-09 convergence pattern, sec-13 matrix cell, registry row, subtree node) and confirm each was updated or explicitly flagged. Phase 6's own escalation rule requires this; G3 verifies it.
2. **Visibility symmetry.** For every supporting citation added to chapter text, a contradicting citation at the same certainty tier is in chapter text too — not relegated to a transient report. Safety/inefficacy caveats below the 0.40 quality floor are present (safety override).
3. **Bump/reduction legality.** Per-cycle cap: ≤1 bump per hypothesis across Phases 6+7 (check the bump log, not the report prose). Diminishing returns: 3+ prior bumps ⇒ ≥0.70 incoming certainty. Instruction I mirror guard on reductions: N ≥ 3 prior reductions ⇒ ≥0.70 incoming, floor 0.05. Every adjustment self-documented in claim text with provenance. `G-UNSUSTAINED-CERTAINTY` adjudicated, not recorded.
4. **Reduction guard re-run.** Reductions applied before bump evaluation; every `contingent on H_a ≥ 0.50` annotation consistent with H_a's post-cycle certainty; invalidated contingent bumps removed.
5. **Reclassification completeness.** A bump crossing 0.45 updated the environment in chapter text **and** the registry type column **and** the subtree `Env` column **and** the plan tracking row. Four-way sync, checked by grep on the label.
6. **Adversarial depth on the adaptation set.** cynic: does the cited paper support the bump, or does the narrative want it? reductionist: is a reinforcement chain mutual support or mutual speculation (the "both < 0.30 → no bump" rule)? devil-advocate: attack the strongest post-cycle claim — the one whose certainty just rose.
7. **Adjudicate Phase 9 findings and flags here** — the honesty-lint findings, plus the fixes Phase 9's Actionability row calls for. This is the fix step Phase 9 computes but does not perform.

**Gate:** Phase 10 does not run until G3 is clean. Coherence auditing over certainties this gate has not validated produces coherence findings *about numbers that are themselves wrong*, and 10a/10b then propagate them into the framing layers.

**Report:** "Phase 9b (G3) complete: N rounds, M findings fixed (deletion dependents: a, bump/reduction legality: b, reclassification sync: c, contingencies: d, visibility symmetry: e, flags adjudicated: f). Files certified: <list>. Ledger updated."

---

## Phase 10 — Cross-Chapter Coherence Review

**Agent:** main session | **Model:** `proxy/11-l-lieutenant` (see Model Policy rule 1) — inline execution, no agent delegation, **two-pass architecture** (below). See Agent Registry for the rationale on why no `cross-section-coherence-auditor` agent exists. If the session model is below 11-l-lieutenant → STOP and ask the user (same options as the Phase 5d Model note).

**Purpose:** Phases 5 and 6 modify content across multiple chapters. This phase verifies the cross-chapter narrative is still coherent after scattered modifications.

**Scope boundary with the gates:** G3 (Phase 9b) has validated the Phase 6/7 adaptations this phase reads, so coherence findings here are about *relationships*, not about certainties that are themselves unverified. This phase runs **before** 10a/10b — the last two content writers of the cycle. The `#synthesis` box and every framing layer they touch are audited at **G4 (Phase 10c)**, not here; do not treat their absence from this audit as coverage.

**Input:** All `.typ` files modified in Phases 3, 5, 6, and 7 (Phase 7 may reclassify environments and update certainty values in chapter text), **plus their cross-reference targets** (chapters that reference the modified content).

### Two-pass architecture (grep-index-then-reason)

Reading 20+ full `.typ` files would blow the 262K window and buries cross-chapter judgment in retrieval. Split the phase:

**Pass 1 — mechanical index build (no judgment, no model needed).** Build `tmp/coherence-index-<topic-slug>-<date>.md` from grep extraction only — never read the files whole:

```bash
git diff --name-only HEAD -- '*.typ' > tmp/p10-files.txt        # CLEAN mode; MIXED: plan file list
idx=tmp/coherence-index-<topic-slug>-<date>.md
while read -r f; do
  echo "## $f" >> "$idx"
  grep -nE '^={2,4} ' "$f" >> "$idx"                             # heading skeleton
  grep -noE '@(sec|fig):[A-Za-z0-9-]+' "$f" >> "$idx"            # outgoing xrefs
  grep -noE '<[a-z]+:[A-Za-z0-9-]+>' "$f" >> "$idx"              # labels defined (incoming-xref targets)
  grep -nEi 'certainty|tier' "$f" >> "$idx"                      # certainty mentions
  grep -nE '\*Consequence:\*' "$f" >> "$idx"                     # consequence presence
done < tmp/p10-files.txt
# incoming xrefs: whole-tree grep for the labels defined above
grep -rnE '@(sec|fig):<label>' src/main/typst/mecfs/ >> "$idx"
```

Index budget: extraction lines only. If the index exceeds ~1500 lines → split per chapter cluster, run Pass 2 per cluster, merge findings. (This replaces blunt whole-file chunking — the default is ONE judgment pass over the whole index, which preserves the cross-chapter view that chunking would destroy.)

**Pass 2 — judgment (main session, `proxy/11-l-lieutenant`).** Read **only the index**. Open a source file solely to verify a specific finding (targeted window read, grep-first discipline). Findings cite `file:line` from the index or the targeted read. Run the checks:

**The main session checks:**
1. **Certainty consistency:** Same mechanism mentioned in multiple chapters → certainty values must agree. Flag any mismatches.
2. **Terminology consistency:** Same concept must use the same term across chapters. Flag divergences (e.g., "mitochondrial dysfunction" in ch06 vs "bioenergetic impairment" in ch09 for the same mechanism).
3. **Cross-reference web:** New `@sec:` and `@fig:` references must resolve. Existing cross-references to modified content must still be accurate.
4. **Narrative coherence:** If ch06 introduces a mechanism and ch14 discusses its treatment implications, the treatment rationale must accurately reflect the ch06 description (not a stale version).
5. **Contradiction detection:** Flag any case where two chapters make incompatible claims about the same mechanism (e.g., ch07 says "upregulated" and ch09 says "downregulated" for the same pathway).
6. **Evidence-to-claim calibration:** If the same mechanism has certainty 0.60 in ch06 and certainty 0.45 in ch09, verify that the difference reflects different evidence bases (not a synchronization error).
7. **Non-specialist consequence presence:** Every environment scope (new and pre-existing, across all modified chapters) must have a `*Consequence:*` field. Flag any environment missing it. For pre-existing environments that lack a consequence field (written before this rule existed), flag them as "retrofit needed."

**Output:** `tmp/coherence-audit-<topic-slug>-<date>.md` (the index file is disposable scratch — same `tmp/` rules)

**Fix protocol:** Main session reads the coherence audit and resolves all findings before Phase 11. Fixes may include alignment text (bridging sentences, terminology harmonization, cross-reference updates) — these are structural edits, not new substantive claims. Do not add new mechanistic claims or new evidence.

**Report:** "Phase 10 complete: N chapters audited, M inconsistencies found, K fixed, J require user decision. Standing epistemic checklist: [no violations / #N ⚠ <description>]."

---

## Phase 10a — High-Level Synthesis

**Agent:** main session | **Model:** current

**Purpose:** Phases 3, 5, and 6 scatter environments across multiple chapters. These collectively form an argument. Phase 10a condenses them into a single `#synthesis` environment so a reader skimming the chapter can grasp the convergent model without reading every individual environment. Without this, the paper has evidence components but no synthesized takeaway.

**When to run:** After Phase 10 (cross-chapter coherence), before Phase 11 (review convergence). Coherence must be verified before synthesis, since the synthesis cross-references the integrated environments.

**Trigger condition:** This phase runs when ≥2 environments jointly argue a distinct convergent point (previously: ≥3 across ≥2 chapters — the higher threshold silently dropped useful syntheses). For a single environment that stands alone, skip. When 2+ environments form a convergent argument OR the integration is single-chapter with ≥2 related environments: **add the `#synthesis` box automatically** (user decision 2026-08-29: "make this automatic instead of each time asking me"). Do not ask first — write the box per the procedure below and note in the Phase 10a report that it was auto-added per the standing default; the user may request removal of any auto-added synthesis. This removes both the silent-skip failure mode and the per-cycle question friction.

**Procedure:**

1. **Re-read all Phase 3 and Phase 5 environments** — including their certainties, falsifiable predictions, and limitations. Read any Phase 6 retroactive adaptations that modified pre-existing claims.

2. **Identify 2–4 convergent themes** that the environments collectively establish. A theme must be supported by ≥2 environments from different evidence sources (not just the brainstorm). Examples:
   - "Two independent mechanisms converge on the same endpoint"
   - "Cross-disease models provide in vivo precedent"
   - "Null findings constrain but do not refute"
   - "An approved drug represents a pathway-specific therapeutic probe"

3. **Draft a 4–8 sentence synthesis paragraph** using the `#synthesis` environment:
   ```
   #synthesis(title: [Short Descriptive Title])[
   First sentence: what the body of evidence collectively argues.
   Middle sentences: strongest constraints, open questions, and cross-references to key environments.
   Final sentence: the most actionable implication or the central unanswered question.
   ] <syn:topic-slug-model>
   ```

4. **Placement rules:**
   - If all environments are in a single chapter → after the last environment, before the next major section heading
   - If environments span multiple chapters → in the chapter where the *assembled framework* lives (typically ch14d for cross-disease, ch13 for integrative models); add a cross-reference from the mechanism-level chapter to the synthesis
   - Never place in the hypothesis registry or appendix — synthesis belongs in the narrative body

5. **Environment constraints:**
    - Must use `#synthesis` (not `#hypothesis`, `#speculation`, or `#achievement` — synthesis aggregates evidence, it doesn't present a new claim)
    - Must cross-reference at least two integrated environments via `@spec:`, `@hyp:`, `@oq:`, or `@lim:` labels
    - Must state the most important open question(s) — synthesis is not triumphalism
    - Must distinguish what the evidence supports from what remains speculative
    - No new citations beyond those already in the integrated environments
    - **Must include a `*Consequence:* [one sentence]` field** translating what the convergent model means for non-specialists. A synthesis consequence should capture the collective significance: e.g., "Consequence: multiple independent mechanisms pointing to the same cellular defect strengthen the case for targeting that defect therapeutically, even though each individual mechanism is still under investigation."

6. **Add label** `<syn:topic-slug-model>`.

**Environment definition:** `#synthesis(title: [...])[body] <label>` renders as a solid cyan box with `⇌` icon. Defined in `src/main/typst/mecfs/shared/environments.typ`. The Java Qmd converter (`src/build/java/RegexConversion.java`, via `TypstToQmd`) maps it to a Quarto `note` callout.

**Output:** The modified `.typ` file with the new `#synthesis` environment.
**Report:** "Phase 10a complete: synthesis environment @syn:<topic-slug>-model added to chapter N, condensing K environments into convergent model. Standing epistemic checklist: [no violations / #N ⚠ <description>]."

### Retroactive Synthesis for Completed Integrations

Many integrations completed before Phase 10a existed. They may contain scattered environments that collectively form a coherent argument without any synthesis to surface it. This section describes how to identify and fill those gaps retroactively.

**When to retro-apply:**
- User explicitly requests: "check for missing synthesis environments"
- A new `/integrate-topic` cycle integrates a topic that strongly reinforces an existing completed topic → flag whether the existing topic lacks a synthesis and offer to add one
- A cross-chapter coherence review or adversarial review finds that environments feel disconnected and would benefit from a convergent summary
- **Scope-boundary rule (not an absolute ban).** *Rationale:* a retroactive synthesis (a) edits another completed cycle's committed narrative (outside the current cycle's scope) and (b) makes an editorial *emphasis* choice — which themes to elevate — that the topic's author may want to own. So the default is **flag, don't silently write**. This is a scope/ownership guard, NOT a claim that the work is unsafe.
  - **User explicitly requested it** (e.g. "run Phase 10a", "check for missing synthesis") → the flag-and-ask gate is already satisfied; proceed to write the eligible single-topic syntheses directly. Do not ask again — re-confirming an explicit request is pure friction.
  - **Not user-requested** (triggered by a reinforcing cycle or a review finding) → flag the opportunity and ask before writing.
  - **Either way:** a single-*topic* synthesis (condensing one completed integration's own environments) is in-bounds once the gate is satisfied. A cross-*topic* synthesis or a decision to *merge two topics' syntheses* is a distinct scientific-structuring judgment with more than one defensible answer → always flag that specific choice to the user even under an explicit "run Phase 10a" (see step 5).

**Detection procedure:**

1. **Scan `ops/plans/*integration-plan.md`** for integration plans with tracking statuses indicating completion (Phase 13 row status `✅ done`, or ≥1 subtree node status `✅`).

2. **For each completed integration**, check:
   - Does the plan's tracking table show ≥3 environments integrated across ≥2 chapters? (Trigger condition)
   - Does a `#synthesis` environment already exist in the target chapter(s)? (Skip if yes)
   - Cross-reference the plan's target chapters against the actual `.typ` files to confirm environments still exist and haven't been moved.

3. **If ≥3 completed integrations lack synthesis** → present the user with a prioritized list:
   ```
   Integrations eligible for retroactive synthesis:
   1. <topic-slug> — N environments across M chapters — <one-line topic description>
   2. <topic-slug> — N environments across M chapters — <one-line topic description>
   ...
   ```
   Priority order: (a) cross-disease/integrative topics > (b) mechanistic topics > (c) treatment topics > (d) methodological/single-paper integrations.
   
   Ask: "Add synthesis environments to any of these? (select by number, or 'all')"

4. **For each selected integration:** re-read the Phase 3 and Phase 5 environments (same procedure as Phase 10a Step 1), identify emergent themes, write the synthesis, and add the label.

 5. **Cross-topic synthesis (advanced):** If ≥3 completed integrations share a common mechanism (e.g., mast cell activation, connective tissue degradation, mitochondrial dysfunction), flag this as a potential *cross-topic synthesis* — a `#synthesis` paragraph that transcends any single integration cycle and synthesizes across multiple completed topics. This is rare; it requires ≥3 completed integrations with overlapping mechanism terms. *Rationale for always flagging (even under an explicit "run Phase 10a"):* a cross-topic synthesis asserts a *new* unifying scientific claim (that mechanism X ties N topics together) rather than merely condensing one topic's existing environments — that is generative, not summarizing, and its scope/framing has multiple defensible forms. Likewise, deciding to **merge two eligible single-topic syntheses into one** (e.g. combining a HIF-1α and a HIF-2α synthesis) is a structuring judgment the user should own. Flag it; do not write it unilaterally. Ask: "These 3 completed integrations all focus on <mechanism X>. Add a cross-topic synthesis paragraph?" or "Topics A and B overlap — one combined synthesis or two separate ones?"

---

## Phase 10b — Strategic-Framing Propagation

**Agent:** main session | **Model:** current

**Trigger:** Runs after every Phase 10a synthesis (both forward and retroactive). Also runs on-demand via "check strategic framing" / "update framing" / "propagate to abstract."

**Purpose:** Phase 10a creates `#synthesis` environments within pathophysiology chapters — but synthesis environments are invisible to most readers. The paper's strategic framing layers (abstract, ch16 intro, reading guide) are where readers form their understanding of the paper's central argument. If a high-level synthesis carries implications for the paper's causal hierarchy, trigger-vs-amplifier classification, genetic architecture, or clinical-strategy claims, those implications must propagate to the framing layers. Phase 10b checks and applies this propagation.

**Strategic framing layers (checked in order):**

| Layer | File | Check |
|-------|------|-------|
| Abstract | `shared/abstract.typ` | Does the synthesis change what a reader should know about ME/CFS pathophysiology, cause, or treatment strategy? If so → the abstract must reflect it. |
| ch16 intro | `ch16-causal-hierarchy/ch16-causal-hierarchy.typ` (the prose paragraphs between the Voltaire epigraph and `== Framework`) | Does the synthesis constrain or strengthen the trigger-vs-amplifier classification? Does it add a new amplifier or modify the two-hit model? Does it reveal a tension between genetic architecture and a trigger-capable mechanism? If so → the intro must acknowledge it. |
| ch16 root cause sections | `ch16-causal-hierarchy/ch16-causal-hierarchy.typ` (the `=== CNS Energy Crisis`, `=== GPCR Autoantibody Cascade`, `=== Metabolic Safe Mode Lock`, `=== TRPM3 Channelopathy` sections) | Does the synthesis provide anchoring evidence, a structural tension, or a cross-reference that strengthens or constrains a root cause candidate? If so → the root cause section's assessment or evidence paragraph must cite it. |
| Reading guide | `shared/reading-guide.typ` | Does the synthesis represent a finding significant enough to signal to readers navigating the document? If so → mentionable in the guide. |
| ch13 unified model | `ch13-integrative-models/` | Does the synthesis add a new systemic interaction or causal arrow? If so → reference in the unified model. |

**Decision matrix:**

| Synthesis content type | Framing layers to check | Action if missing |
|------------------------|------------------------|-------------------|
| **Genetic architecture claim** (brain-enriched, immune-null, cell-type enrichment) | Abstract, ch16 intro, ch16 CNS energy crisis section, ch16 GPCR autoantibody section | All four must reflect the finding. Abstract: one sentence. ch16 intro: explicit as foundational constraint. CNS section: anchor as genetic support. GPCR section: acknowledge tension. |
| **New trigger-capable mechanism candidate** | ch16 intro, ch16 root cause sections | Intro: mention as candidate. Add assessment paragraph in root cause section, applying the four criteria. |
| **New amplifier layer** | ch16 intro (amplifier list), relevant ch16 amplifier sections | Add to amplifier inventory. If load-bearing → flag in intro. |
| **Diagnostic bifurcation** (condition A vs condition B, e.g. ME/CFS vs LC iron) | ch16 intro, ch13 unified model | Intro: note as constraint on trigger mechanisms. ch13: add cross-reference. |
| **Downstream consequence (non-actionable finding)** | — | No framing update needed. |
| **Methodological / epistemic constraint** (null R CT, replication gap) | ch16 intro (if constrains trigger classification), relevant root cause section | Add as constraint caveat. |
| **Treatment strategy implication** (drug response discriminates mechanisms) | Abstract (if clinically actionable), ch30 sec-12 | Abstract: one sentence. ch30: cascade subsection. |

**Propagation rules:**
- New content in framing layers must be **concise**: one sentence in abstract, one paragraph in ch16 intro, 2–4 sentences in a root cause section.
- Must cross-reference the `@syn:` label of the synthesis that supports the claim.
- Must not introduce new claims, citations, or certainties beyond what the synthesis already establishes.
- Must not overstate — the synthesis's own caveats and limitations travel with the propagation.
- If the synthesis is weak (PARTIAL decision, caps apply) → framing propagation is **lighter** (abstract may skip; ch16 intro gets a caveated mention only).

**Procedure:**

1. **Re-read the Phase 10a synthesis** — its claims, certainties, and constraints.
2. **Identify the synthesis content type** from the decision matrix above.
3. **Check each listed framing layer** for whether the synthesis's implications are reflected.
4. **For each missing propagation:** write the minimal framing content, insert it at the appropriate position, and add the `@syn:` cross-reference.
5. **If the synthesis changes nothing at the framing level** (pure downstream consequence, no trigger-vs-amplifier implication, no clinical strategy change): report "Phase 10b: no framing propagation needed — synthesis is downstream/non-actionable." This is a valid outcome, not a failure.
6. **Build:** stage the modified framing files (`git add <modified-framing-files>`) then `nix build` must pass before proceeding.

**Output:** Modified framing layer `.typ` files.
**Report:** "Phase 10b complete: N framing layers updated (abstract: [yes/no], ch16 intro: [yes/no], ch16 root cause sections: [CNS energy crisis, GPCR autoantibody cascade / TRPM3 channelopathy / none], reading guide: [yes/no], ch13: [yes/no]). Build: PASS/FAIL."

### Retroactive Phase 10b

Same scope-boundary rule as retroactive Phase 10a: edits another cycle's committed narrative → flag, don't silently write, unless user explicitly requested "check strategic framing" / "propagate to abstract" / "update framing."

**Detection procedure:**

1. **After Phase 10a retroactive synthesis completes**, for each new synthesis written:
   - Classify the synthesis content type (decision matrix above).
   - Check the listed framing layers for reflection.
   - If missing and the synthesis merits framing propagation → flag: "Synthesis @syn:X carries implications for [abstract/ch16 intro/etc]. Add framing content?"
   - Do NOT write unilaterally — the framing layer choice is an editorial emphasis decision. Ask user.

**Report:** "Retroactive Phase 10b scan: N syntheses scanned, M eligible for framing propagation, K flagged for user decision."

---

## Phase 10c — Gate G4: Synthesis & Framing Review

**Agent:** main session + `/review-typst` + `/review-convergence` + `cynic-auditor` (read-only) | **Model:** `proxy/11-l-lieutenant`

**Runs:** after Phase 10b — including the "no framing propagation needed" outcome (the decision is audited, not skipped). Skip condition: Phase 10a wrote no `#synthesis` (single standalone environment) — quote the Phase 10a trigger condition.

**Scope (small, high exposure):** the new `#synthesis` environment, plus every framing-layer file Phase 10b touched — `src/main/typst/mecfs/shared/abstract.typ`, `src/main/typst/mecfs/part2-pathophysiology/ch19-causal-hierarchy/` (intro prose + the trigger-capable root-cause sections; this skill's "ch16"), `src/main/typst/mecfs/shared/reading-guide.typ`, and `src/main/typst/mecfs/part2-pathophysiology/ch15-integrative-models/` ("ch13"). Resolve each path with `ls` before collecting the region set — Phase 10b's table names chapters by the pre-2026 numbering. Name the checkpoint `review-convergence-<topic-slug>-G4.md`. Rollback target: `wip/<topic-slug>-pre10a`.

**Why here:** this is the last content the cycle writes, and it is the most-visible content in the document. Phase 10's coherence audit runs before 10a/10b exist as writers, so today the abstract and ch16 intro are audited only inside Phase 11 — in the most exhausted context of the cycle, at the tail of a 20-file review set. The gate is ~6 files and a handful of sentences: the best benefit/cost ratio available in the pipeline.

**Gate type: text — the only prose gate before Phase 11.** G4 runs at the stabilization point: 10a and
10b are the last writers of the synthesis box and the framing layers, so nothing in G4's scope is
rewritten by a later phase in the same cycle. Its seal does not re-open. It inherits the premise seals
(G1/G2/G3) and audits what they cannot see: what the assembled claim says in the paper's most-read
text.

**Checks:**

1. **Propagation discipline** — framing text introduces no claim, citation, or certainty beyond what the synthesis establishes; the synthesis's caveats and limitations travel with the propagation; concision limits respected (one sentence in abstract, one paragraph in ch16 intro, 2–4 sentences in a root-cause section); PARTIAL-decision integrations get lighter propagation (abstract may skip).
2. `@syn:` cross-reference present and resolving in every propagated layer.
3. **Synthesis integrity** — `#synthesis` used (not `#hypothesis`/`#speculation`/`#achievement`); ≥2 integrated environments cross-referenced via `@spec:`/`@hyp:`/`@oq:`/`@lim:`; the most important open questions stated; supports-vs-speculative distinction present; `*Consequence:*` field present and honest (Instruction F phrase bans); no new citations; placement rules respected (never in registry/appendix).
4. **Cynic pass on the framing sentences** — does the abstract say more than the evidence behind it supports? Register and tone per Instruction G: the paper's patient-commissioned identity is not a strike; the claim must stand on its own terms.
5. `nix build` PASS after any fix (Phase 10b step 6 already builds — rebuild after every G4 fix).

**Gate:** Phase 11 does not run until G4 is clean. 11b's whole-scope adversarial pass should inherit framing text that has already been attacked at its own layer.

**Report:** "Phase 10c (G4) complete: N rounds, M findings fixed (propagation scope: a, synthesis constraints: b, overclaim: c, label: d). Files certified: <list>. Build: PASS. Ledger updated."

---

## Phase 11 — Review to Convergence

**Scope tier (choose based on integration size):**

| Tier | When | Review approach |
|------|------|-----------------|
| **Lightweight** | Single chapter/section touched AND (PARTIAL decision OR **≤3** new environments) AND no treatment/clinical content | Run focused `Task`-based passes: one adversarial pass (`devil-advocate-auditor` or a 6-persona prompt) + one `typst-xref-checker` pass, each scoped to the changed regions only. Fix CRITICAL/HIGH (+ opportunistically MEDIUM/LOW). Full multi-agent convergence skills are token-disproportionate for a small PARTIAL section. |
| **Full** | Multi-chapter integration OR PROCEED with **>3** new environments OR any treatment/clinical content | Run the full convergence loop below (11a/11b/11c skills to 2 consecutive zero-finding rounds). |

**Lightweight-tier bar (raised):** Previously the lightweight tier allowed ≤10 new environments. That let multi-environment, multi-claim integrations escape the full adversarial loop. The bar is now **≤3 environments AND a single chapter AND no treatment/clinical content**. Anything integrating 4+ environments, spanning chapters, or touching treatment/clinical content forces the Full tier. When PARTIAL decision interacts with a multi-environment integration, default to Full — the weak-evidence cap itself argues for heavier review, not lighter.

**Gate mapping:** Lightweight tier = **G1** (Phase 3c) + **G4** (Phase 10c, when 10a wrote a synthesis), then the focused passes below as the seal. G1 is not optional on this tier: a 3-environment integration is small, but Phase 5, 6, and 10a consume its claims exactly as they consume a Full-tier integration's.

State which tier you chose and why in the Phase 11 report. The lightweight tier still requires zero CRITICAL and zero HIGH before proceeding.

### Full-tier convergence loop

**Collect changed files** at the start of each review pass (not once for all passes — fixes may modify additional files). In CLEAN mode use `git diff`; in MIXED mode use the explicit file list from plan reports (git diff would sweep unrelated files):

```bash
git diff --name-only HEAD | grep '\.typ$'
git ls-files --others --exclude-standard | grep '\.typ$'
```

Refresh this list between passes 11a, 11b, 11c.

Pass combined list (space-separated paths) to each review skill.

| Pass | Skill | Convergence criterion | Gate interaction |
|------|-------|-----------------------|------------------|
| 11a | `/review-convergence <changed-files>` | 2 consecutive zero-finding rounds | Round 1 seeded from the Convergence Ledger (below) |
| 11b | `/review-adversarial <changed-files>` | all 6 personas; 2 consecutive passes with zero HIGH or CRITICAL severity findings (LOW/MEDIUM findings documented but do not block convergence) | Whole-scope, unchanged: the assembled argument is what no layer gate sees |
| 11c | `/review-typst <changed-files>` | 2 consecutive zero-finding rounds | Mechanical classes cleared at G1/G2 → thin seam pass, expect 1–2 rounds |

**Seed 11a round 1 from the Convergence Ledger.** Read `## Convergence Ledger` in the plan. Regions sealed by a gate (2 clean rounds) whose content has not changed since get a **seam pass**, not a content re-audit: check their cross-references, their certainty against content written later in the cycle, and their terminology against the Phase 10 harmonization — the Phase 10 check list applied at the edges. Regions with no clean history get a full pass. **Guard — this narrows scope, not depth.** `review-convergence` warns that a shallow round-1 broad pass eliminates under-reviewed regions; the seam pass is therefore mandatory and specific, never a skim. Any seam finding re-opens the region with clean history reset (its own re-add rule) and expects a full pass next round. Regions re-opened by a later phase are reviewed per the **Re-open rule** — introduced diff + seam properties + the scripted premise battery, adversarial depth only where claim content changed; the ledger's `Re-opened by (phase)` column is what tells 11a which regions to scope, and Phase 11 is where a region that re-opened three times gets reported as churn, not quietly re-sealed.

**Mechanical findings at 11c are a gate omission, not a late round.** If 11c returns spelling, formatting, label/xref, glossary-key, or honesty-lint findings, record them in the ledger as G1/G2 mechanical sub-steps that did not run, then fix them. Recording is the point: a late round that silently absorbs a skipped gate hides the gap and re-opens the same regions next cycle.

**Rank enforcement (11a–11c):** none of the three review skills sets a model themselves — their spawned reviewers run on harness defaults unless the invocation carries the rank. Every 11a/11b/11c invocation therefore **passes model `proxy/11-l-lieutenant` explicitly** to the spawned agents (Agent Output Validation: rank + gate telemetry). Escalation per Model Policy rule 2 only, with the gate counts recorded.

**Routing note (skill-scope mismatch, resolved 2026-12-08):** `/review-convergence` describes itself as the loop for non-Typst/non-LaTeX content and routes Typst to `/review-typst`, but 11a has always passed it `.typ` files. Run 11a as the **window protocol** (per-region sliding window + Convergence Ledger seeding + the round-1 broad pass) over the `.typ` scope, taking review depth from `/review-typst`; run `/review-convergence` as written on Markdown scopes (G0's synthesis/search-log/caps). Each per-run invocation names its checkpoint file (`review-convergence-<topic-slug>-<gate|pass>.md`) — one cycle runs this loop at G0, G2, G3, G4, and 11a, and the single default path collides.

**Abstention rule (all personas, 11b and the lightweight adversarial pass):** A persona whose lens finds insufficient evidence for a finding ABSTAINS on that axis — it reports "abstain: insufficient evidence for <lens>" instead of manufacturing a finding. An abstention is not a finding and does not block convergence; a persona may abstain on all axes for a file (recorded in the pass report, not a failure). Independence rule: a persona never verifies its own output, and a verifier's verdict is not sealed by the agent it checked — verify across different agents.

Between passes: run `nix build` — confirm no regressions from fixes.

**Convergence criterion:** All three reviews → 2 consecutive zero-finding rounds each.
**Report per pass:** "Review 11a/11b/11c complete: N rounds, M findings fixed, status: CONVERGED / MAX-ROUNDS-REACHED."
**Max rounds reached with findings remaining** → list unresolved; offer rollback to pre-Phase-6 checkpoint or ask user how to proceed.

**Gate C — Review surfaces missing topic:** If any review finding identifies a missing mechanism, pathway, or body of evidence that constitutes a *distinct ME/CFS-relevant topic* (not just a missing citation or clarification) → pause and ask the user: "Review identified a missing topic (`<topic-gap>`). Address inline, queue as `/integrate-topic <topic-gap>`, or ignore?" Add any queued topic to `ops/queued-topics.md`. Wait for answer before continuing.

**Context:** Pipeline is long. Context >35% before reviews complete → generate continuation prompt per CLAUDE.md; hand off to fresh session. Include: phases completed, files modified, review passes remaining, current HEAD hash + any scratch checkpoint pointers (`wip/<topic-slug>-preN`), queue file path, **the Convergence Ledger path with each gate's state (which regions are sealed, at which gate, and which regions have no clean history)**, and the gates already run (G0–G4) so a fresh session does not re-run a sealed layer.

**Post-convergence update:** Update Phase 9's `SLOW-CONVERGENCE` flag retroactively from the round counts of Phase 11 **and of each gate (G0–G4)** recorded in the Convergence Ledger. Report per layer: a gate that spent 4 rounds identifies the layer whose content needs work — that is the signal Model Policy rule 2b escalates on. One cycle-level number hides which layer was weak; `ops/plans/episwitch-epigenetic-test-integration-plan.md` is the example (6 rounds, defect = one wording class replicated across four files by the phases that consumed it).

**Additional review scope — non-specialist consequence audit:** During Phase 11a (review-convergence) and 11c (review-typst), the reviewer must also check: does every environment in the changed files include a `*Consequence:*` field? If not, flag as a finding. For pre-existing environments that lack consequence fields (written before this rule was added), flag as "retrofit-candidate: consequence field missing" — do not block convergence on these, but report them. For environments created in the current `/integrate-topic` cycle, missing consequence fields are blocking findings.

---

## Phase 12 — Changelog Update

**Agent:** main session | **Model:** `proxy/08-l-warrant-officer` (mechanical formatting — free rank, see Model Policy)

Write the plan-record summary **after** all reviews converged (reflects final integrated state, not pre-review draft).

There is **no changelog file.** `src/main/typst/mecfs/shared/changelog.typ` does not exist in the current source and is not maintained by this pipeline. Record the integration summary in the plan file's `## Phase 12` section instead (under `ops/plans/<topic-slug>-integration-plan.md`).

**Record content** (concise, matches the commit message):
- Topic slug + decision (PROCEED / PARTIAL / DEFER / REJECT)
- Environments added (labels), chapters touched, bib count, registry entries
- Key finding + why it matters (mirrors the commit message body)
- Phase 9 quality flags if any (e.g., "WEAK-EVIDENCE — evidence base is preliminary.")
- Phase 2 clinical relevance assessment
- Explicit note if the driving anecdote/source was NOT integrated (no provenance) — e.g., "Anecdote NOT integrated — single unverifiable post."
- Gate summary + convergence telemetry (for the net-win measurement in the Cost Model): gates run with round counts, Phase 11 rounds per pass, findings per Phase 11 round, mean files touched per finding, and any gate recorded as a mechanical omission by 11c.

**Report:** "Phase 12 complete: plan record written (no changelog.typ)."

---

## Phase 12.5 — Completion Gate (Phase Ledger)

**Agent:** main session | **Model:** current | **MANDATORY — before Phase 13 commit.**

**Purpose:** The pipeline is long and self-supervised. Phases and agents get dropped
without a recorded reason, and the plan record alone cannot distinguish a genuine
skip from an omission. This gate forces every phase into one of three states
BEFORE a commit is allowed. It is the in-skill equivalent of the
`/pipeline-governor` meta-skill's audit — run it even when not governed, and expect
the governor to re-audit it.

### Before Phase 13, walk every phase in the ledger:

Open `ops/plans/<topic-slug>-integration-plan.md` and append a `## Phase Ledger`
section. For **each** phase listed below, mark exactly one state:

| State | Meaning | Evidence to cite |
|-------|---------|------------------|
| `RAN` | Phase executed and left its artifact | Artifact path on disk + the phase's report line in the plan |
| `LEGIT-SKIP` | A documented skip/termination condition fired | Quote the specific condition that fired + the evidence it fired (e.g. "REJECT → cycle ends; Phase 2 decision", "5c: non-pharmacological topic", "5d: cert <0.10", "5z: no files modified", "10a: single standalone environment") |
| `WAIVED` | Explicitly user-authorized omission | The user's stated reason, recorded (user must have granted this — never self-waive) |

**Any phase left `OMISSION` (= no state assigned / no documented skip) BLOCKS Phase 13.** Do not commit. Do the phase, or get an explicit user waiver.

### Phase ledger checklist (every row must be RAN / LEGIT-SKIP / WAIVED):

| Phase | Must-run unless… | Required artifact if RAN |
|-------|------------------|--------------------------|
| 0 | always | plan file present + validated |
| 1 | gap-fill scope w/ already-cited lit (record WHY) | search-log + bib entries + PDF filed at `Literature/<category>/<BibKey>/<BibKey>.pdf` (or recorded unavailability) |
| 2 | always (REJECT/DEFER are RAN outcomes) | `tmp/synthesis-*` OR decision recorded (REJECT/DEFER branch) |
| 2.5 (**G0**) | always — the decision is reviewed on every branch, REJECT/DEFER included | G0 report line + ledger rows |
| 3 | always after PROCEED/PARTIAL | chapter envs + registry rows |
| 3a | always after 3 | build PASS (report) |
| 3b | non-treatment topic | `tmp/safety-gate-*` |
| 3.5 | always | consequence fields present |
| 3c (**G1**) | Phase 3 wrote 0 environments (REJECT/DEFER path) | G1 report line + ledger rows: every Phase 3 file sealed, citation battery counts present |
| 4 | REJECT/DEFER terminator; PARTIAL still runs (limited) | `ops/brainstorms/*` |
| 4a | standalone/gap-fill (record WHY) | subtree file + root index |
| 5 | always after 3 | triage + environments |
| 5b | always after 5/5c/5d | build PASS (report) |
| 5g (**G2**) | Lightweight tier, OR Phases 5/5c/5d wrote no cascade and no medication content | G2 report line + ledger rows |
| 5d | non-mechanistic / cert<0.10 / Major-tier escalation waived by user | cascade trace ops/ (if cascade) |
| 5c | non-pharm / no-target-mech | ch24 differential entry |
| 5a | always | falsifiability audit applied |
| 5z | no .typ/.qmd modified in 3–5 | glossary entries added |
| 6 | always | synonym-map + adapted claims |
| 7 | always (zero-overlap still records) | registry adjustments + bump log |
| 8 | always | build PASS |
| 9 | always | quality flags |
| 9b (**G3**) | Lightweight tier, OR Phases 6+7 made zero edits (zero adapted overlaps, zero adjustments) — quote the Phase 6/7 report lines | G3 report line + ledger rows |
| 10 | always | coherence-audit + fixes |
| 10a | single standalone env, or user-skipped | synthesis env |
| 10b | no framing implication | framing edits OR explicit note |
| 10c (**G4**) | Phase 10a wrote no synthesis (single standalone environment) | G4 report line + ledger rows + build PASS |
| 11 | always (lightweight counts as RAN) | convergence report |
| 12 | always | plan-record summary (no changelog.typ) |
| 13 | always | commit hash |

### Verification rules (do not trust the self-report only)

- For every `RAN`, verify the artifact exists: `ls <path>` / `git show HEAD:<shared>` /
  `nix build` passes. A report line without a disk artifact = `OMISSION`.
- Confirm the build passes with **no** `error:` lines: `nix build 2>&1 | grep -c 'error:'` → 0.
- Independently confirm (even if the phase said it did): every new
  `#hypothesis`/`#speculation`/`#prediction` has a falsifiability statement;
  every new environment has a `*Consequence:*` field; the hypothesis registry was
  updated if any new claim environment was added; bib keys used in new content
  resolve (case-exact) in the split `bib/*.bib`; every Phase 1 included paper has
  a filed PDF (or a recorded unavailability reason) at
  `Literature/<category>/<BibKey>/<BibKey>.pdf`.
- **Gate checks (G0–G4).** Open `## Convergence Ledger` in the plan and confirm: every
  gate in scope has rows; every region a gate certified carries `Sealed? = yes` with
  2 clean rounds; **no region carries an open finding** (an open finding means the gate
  did not finish — that is an `OMISSION`, not a `RAN`); Phase 11's round-1 review set was
  seeded from it. A gate row with a report line but no ledger rows = `OMISSION`.
- Confirm G1's report line carries citation-battery counts (checked / refuted) and G2/G4
  carry build PASS. A gate that reported "clean" with zero counts recorded did not run the
  battery.

**Actionable message on gate fail:** "Phase Ledger blocked: `<Phase N>` is OMISSION
(no artifact, no documented skip). Run it or waive it with a reason before Phase 13."
Fix, then re-walk the ledger. The gate is green only when every row is
RAN / LEGIT-SKIP / WAIVED and the build passes.

**Report:** "Phase 12.5 completion gate: N phases RAN, M LEGIT-SKIP (list with
conditions), W WAIVED (list with user reasons), 0 OMISSION. Build: PASS. Ledger
clean — Phase 13 may proceed."

---

## Phase 13 — Commit

Invoke `/commit` with scope hint `[topic-slug] integration`. Follow all `/commit` skill rules (conventional commits, no generated build outputs, PDF rule by provenance — source-copy PDFs under `Literature/**` ARE committed; only build-generated PDFs are excluded).

**Scope precisely (MANDATORY):** Stage ONLY this topic's files (chapters, registry, and the tracked `ops/` artifacts: plan, subtree, `ops/research/` literature summary + search log, `ops/brainstorms/` brainstorm, `ops/integration-guides/` guides). Use the explicit file list from the plan's per-phase reports — never `git add -A`. Exclude: the disposable audit scratch in `tmp/` (synthesis, compat-audit, coherence-audit, synonym-map — NEVER commit `tmp/`, it is gitignored); unrelated WIP (other topics' `SKILL.md` edits, etc.); and transient review-skill artifacts (e.g. review-checkpoint files — do NOT commit these). See `ops/AGENTS.md` for the folder map.

**Shared-file ownership re-check (MIXED mode / concurrency):** Before committing, verify your shared-file entries survived any parallel commit:
```bash
# For each shared file you wrote (bib, appendix-h, registry, trees):
git show HEAD:<shared-file> | grep <your-key-or-label>   # already committed by another stream?
git status --short <shared-file>                          # still pending in your tree?
```
If a shared file you modified is no longer in `git status` (committed by a parallel stream) BUT `git show HEAD` contains your entries → your entries shipped; note this in the Phase 13 report ("bib/appendix entries landed in commit <hash> of stream <X>"). If your entries are MISSING from both HEAD and your tree → they were lost; re-apply before committing.

**Checkpoint cleanup (NO history rewrite):** Scratch checkpoint pointers (`wip/<topic-slug>-pre*` branches/tags from the Git Checkpoint Protocol — pre-3, pre-5, pre-6, pre-10a; only the phases that ran created theirs) are deleted at the end: list them, then delete by name — `git branch --list 'wip/<topic-slug>-pre*'` / `git tag --list 'wip/<topic-slug>-pre*'`, then `git branch -D <name>` / `git tag -d <name>` for each. Deleting a pointer removes no commits and rewrites no history. **NEVER** squash, rebase, `--amend`, or `git reset` to "clean up" — those operations have dropped parallel cycles' committed work. If earlier drafts exist as extra commits on the shared branch, leave them; they are harmless and history-rewriting to remove them is forbidden.

**Checkpoint validity test (before deletion):** Before deleting a scratch pointer, verify the checkpoint is actually reachable — a pointer that was never created (missed Phase 3/Phase 6 checkpoint) would silently fail to roll back later:
```bash
# Verify pointers exist (a subset — only the phases that ran created theirs)
git branch --list 'wip/<topic-slug>-pre*' ; git tag --list 'wip/<topic-slug>-pre*'
```
If zero pointers exist and the tree was CLEAN at cycle start → non-destructive: checkpoint creation was skipped (no pre-commit phases produced meaningful change). Warn: "No scratch checkpoints found — rollback unavailable for this cycle. Checkpoint creation may have been missed." If MIXED mode → expected (no pointers needed). If ≥1 pointer exists: proceed with deletion.

**Post-commit integrity check (MANDATORY):** After committing, confirm the shared branch still builds and that no parallel work was lost:
```bash
git status --short          # only foreign/parallel files remain, none of yours
nix build 2>&1 | grep -c "error:"   # 0 — HEAD is referentially consistent
```
If `nix build` fails on a key that a parallel stream's rebase/reset may have dropped, restore it non-destructively with `git checkout <reflog-ref> -- <file>` and commit as a `fix(build): restore rebase-dropped content` commit — never reset.

**Report:** "Phase 13 complete: N commits created (hash). Shared-file entries verified present. Excluded: <unrelated files left untouched>."

---

## Cost Model

| Phase | Agent / Skill | Model | Reason |
|-------|---------------|-------|--------|
| 1 | `literature-integrator` (agent) | `proxy/11-l-lieutenant` | Research synthesis needs judgment (local — zero quota, zero cash) |
| 2 | main session | current | Evidence synthesis + integration decision at zero marginal cost |
| 2.5 (**G0**) | `cynic-auditor` + `sophist-auditor` + `review-convergence` | `proxy/11-l-lieutenant` | Decision review on the synthesis/search-log/caps scope — local rank, one file set, no build. Cheapest gate, highest threshold leverage |
| 3 | main session | current | Composition at zero marginal cost |
| 3.5 | main session | current | Non-specialist consequence verification — read environments, add missing consequence fields |
| 3c (**G1**) | `review-typst` + `review-adversarial` (cynic/sophist/strawman) + mechanical (`08-l-warrant-officer`) | `proxy/11-l-lieutenant` | Evidence→content layer review; absorbs Phase 5a's battery for Phase 3 content (no added cost — it moves, it does not duplicate) |
| 4 | `scientific-insight-generator` (agent) | `proxy/11-l-lieutenant` | Creative cross-domain synthesis (constructive + critical categories) |
| 4a | main session | current | Mechanical tree write |
| 5 | `literature-integrator` (agent, sub) | `proxy/11-l-lieutenant` | Per-idea research (Tier 1 only) |
| 5 | main session | current | Development + integration |
| 5a | `falsifiability-auditor` (agent) | `proxy/11-l-lieutenant` | Verification sweep (most work done inline in Phase 5) |
| 5b | main session | current | Structural grep gate + intermediate build check |
| 5g (**G2**) | `review-typst` + `review-convergence` + clinician/sophist personas | `proxy/11-l-lieutenant` | Cascade/ch30 layer review (Full tier only) |
| 5c | `medication-differential-analysis` (skill → `medication-differential-analyst` agent) | `proxy/11-l-lieutenant` | Differential diagnostic reasoning for medication topics |
| 5d | main session | `proxy/11-l-lieutenant` | Pathway-to-drug cascade tracing + ch30 integration (sec-* category assignment, cascade file creation, sec-12 entry updates, sec-09 convergence, sec-13 matrix). Partition per cascade branch — fits by construction; no window escalation (rule 2a). |
| 5z | main session | `proxy/08-l-warrant-officer` | Mechanical glossary term extraction (free rank; grep/JSON gate enforces quality) |
| 6 | main session | current | Evidence→claim retrospective adaptation |
| 7 | main session (inline) | current | Compatibility audit + reinforcement chains + adjustments — all three steps |
| 8 | main session | current | Build verification (quiet log) + pre-build staging. Intermediate checks at Phases 3 and 5 |
| 9 | main session | current | Quality metrics — actionable in G3 |
| 9b (**G3**) | `review-convergence` + `review-adversarial` (cynic/reductionist/devil-advocate) | `proxy/11-l-lieutenant` | Adaptation/certainty review on the Phase 6/7 diff (Full tier). Scope is small by construction (Phase 6 budget 30 matches) |
| 10 | main session (inline) | `proxy/11-l-lieutenant` | Cross-chapter consistency audit — two-pass: mechanical grep index, then judgment over the index only; cluster-split fallback above index budget — partitioning always suffices, no window escalation |
| 10a | main session | current | High-level synthesis → `#synthesis` environment condensing scattered environments into convergent model |
| 10b | main session | current | Strategic-framing propagation — synthesis implications into abstract, ch16 intro, root-cause sections, reading guide, ch13 (row added 2026-12-08; the phase had no cost-model row) |
| 10c (**G4**) | `review-typst` + `review-convergence` + `cynic-auditor` | `proxy/11-l-lieutenant` | Synthesis/framing review — ~6 files, highest reader exposure, best benefit/cost ratio of the gates |
| 11a | `review-convergence` (skill) | `proxy/11-l-lieutenant` | Consistency/logic checking — integration seal; round 1 seeded from the Convergence Ledger (seam pass on sealed regions) |
| 11b | `review-adversarial` (skill) | `proxy/11-l-lieutenant` | Adversarial personas (deep reasoning at the local rank) — whole-scope: the assembled argument |
| 11c | `review-typst` (skill) | `proxy/11-l-lieutenant` | Typst-specific review — thin seam pass; mechanical classes cleared at G1/G2 |
| 12 | main session | `proxy/08-l-warrant-officer` | Mechanical plan-record summary (free rank; no changelog.typ) |
| 13 | `commit` (skill) | current | Git operations |

**Gate cost accounting (net-win condition, measured).** Gates add four scoped passes at
`proxy/11-l-lieutenant` — local deployment: zero quota, zero cash, no rate limit. They save Phase 11
rounds, Phase 11 fix-batch size, and re-reads of the union diff. G1 re-runs no work: it *moves*
Phase 5a's citation battery for Phase 3 content to the point where the content is fresh. Track three
numbers per cycle in the plan's Phase 12 record: Phase 11 rounds per pass, findings per Phase 11
round, mean files touched per finding. Compare against the three most recent completed cycles
(baseline convention, Model Policy rule 2b). **If Phase 11 rounds do not fall within three cycles,
revert G2 and G4 and keep G1 and G3** — G1 and G3 are the two gates whose scope is provably the
amplification source (Phase 3 is consumed by seven later phases; Phase 6/7 is the only writer of the
committed corpus).

### Agent Output Validation (NEW — mandatory for every delegated phase)

**Before accepting any agent's output as complete**, the main session must verify:

| Check | Condition | Action if fails |
|-------|-----------|-----------------|
| Agent exists | Repo-local: file in `.opencode/agents/<name>.md`; harness-registered: present in the `subagent` tool's agent list (see Agent Registry) | If not found in either → escalate to user: "Agent `<name>` missing. Implement Phase N manually or create agent?" Do NOT silently fall back to manual execution. |
| Model routes through the rank ladder | Repo-local frontmatter `model:` is `proxy/<rank>`; harness-registered invoked with model `proxy/<rank>` per Agent Registry | If not → fix the frontmatter / re-invoke with the rank before accepting output. A direct-to-provider invocation can fail mid-phase on pay-per-token balance ("Insufficient Balance", observed 2026-10-26). |
| Rank + gate telemetry recorded | The delegating phase's report line names the rank used and its mechanical-gate counts (honesty-lint, structural gate, drift findings — Model Policy rule 2b) | If missing → append to the phase report before proceeding. This is the escalation evidence base — the fleet's 11-l-lieutenant default rests on an owner assessment (2026-11-29), unmeasured; if a findings spike cannot be resolved by rank escalation, flag it for human review. |
| Output non-empty | `task_result` is not null/blank | If blank → re-run once with same agent/prompt. If still blank → escalate to user: "Agent returned empty output twice. Run Phase N manually?" |
| Output files exist | Any paths claimed in output exist on disk | If missing → re-run once. If still missing → escalate. |
| Phase-specific checks | e.g., Phase 1: the target `bib/<topic-area>.bib` has new entries AND every key in the agent's "bib keys produced" list resolves (case-exact) to a real entry in that bib (reconcile — report typos/omissions); Phase 4: brainstorm file has ≥8 ideas across required categories | If failed → report which checks failed; ask user whether to proceed or fix. Phase 1 key mismatches are auto-resolved by using the bib as ground truth (do not block on them). |

**Re-run budget:** Each agent may be re-invoked at most once for blank output and once for missing files (2 total retries). After that, escalate. This prevents pipelines stalling on transient failures while avoiding infinite retry loops.

**Unattended mode fallback:** If the user indicated the pipeline should run unattended (e.g., continuation prompt, "run all phases"), blank-output agents may fall back to main-session inline execution after 1 retry without escalating — **except** for deep-reasoning agents (Phase 4 `scientific-insight-generator`, Phase 11b adversarial personas, all on `proxy/11-l-lieutenant`) and agents whose primary capability is web search (`literature-integrator` in any phase). Deep-reasoning and web-search workflows cannot be faithfully replicated by a lower-tier inline fallback; these must escalate to user even in unattended mode. For all other agents: state "[Phase N] agent returned blank — falling back to inline execution." This prevents long-running pipelines from blocking on user input while preserving quality for capability-critical phases.

**Rationale:** Agents returned silent blank outputs in prior cycles (`cross-section-coherence-auditor` did not exist at the time; now deferred indefinitely — see Agent Registry; some agents returned empty `task_result` despite valid `task_id`).

---

## Invariants (Never Violate)

These are cross-cutting constraints that apply regardless of phase. Phase-specific rules are not restated here — they live in their respective phase definitions.

- **Integration must be earned** — the null hypothesis is non-integration; PROCEED/PARTIAL/REJECT/DEFER decision is mandatory
- **No fabrication** — every claim traces to verified source
- **No hypothesis-as-recommendation** — mechanistic rationales ≠ clinical advice
- **Certainty always explicit** in every environment
- **Evidence visibility symmetry** — confirming and contradicting evidence receive equal visibility in the published paper at every certainty tier
- **Certainty symmetry** — per-cycle bump cap; no artificial reduction floor; documentation burden symmetric for bumps and reductions
- **Replication status always noted** (fully / partially / not yet replicated)
- **Brainstorm origin transparency** — brainstorm-generated content carries `(Origin: brainstorm)` tag in published text
- **Changelog "Motivated by:" required** — every entry needs `@CiteKey`
- **Hypothesis registry always updated** — new hypothesis/speculation/prediction/open-question → `hypothesis-registry.typ`
- **Scrape registry checked** before scraping any URL
- **Large tool output never enters context whole** — build logs, search dumps, fetched pages, PDF extractions: write to `tmp/`, grep/extract, read windows only (build logs are the pipeline's largest context consumer; the quiet-output pattern in Phases 5b/8 generalizes to every phase)
- **Build must pass** — do not declare completion if `nix build` fails
- **Full-text PDFs are filed** — every included paper's PDF lives at `Literature/<category>/<BibKey>/<BibKey>.pdf` (folder == stem == bib key); BrowserOS neo is the fallback when curl/PMC hits a bot challenge; abstract-only is allowed only with a recorded per-paper unavailability reason
- **Queue persistence** — all queued topics written to `ops/queued-topics.md`; survives context rotation
- **Non-specialist consequence required** — every `#hypothesis`, `#fhypothesis`, `#speculation`, `#synthesis`, `#achievement`, `#clinical-finding`, `#prediction`, `#open-question`, and `#limitation` must carry a `*Consequence:*` field translating why the finding matters in language an educated non-specialist can grasp. This is translation of significance — scientific precision is preserved, not diluted. If the finding has zero current practical consequence, that is the honest answer.
- **Tree-mode discipline** — run the Working-Tree State Check first; never use `git add -A`, and in MIXED/CONCURRENT mode never scope phases by `git diff` (use explicit plan file lists); use scratch-pointer checkpoints (not shared-branch WIP commits); NEVER `git reset`/`rebase`/`--amend`/squash/force-push — history rewriting has dropped parallel cycles' work; ask before any destructive-looking git step
- **Shared-file ownership** — track your entries in shared files (bib, appendix-h, registry, trees, queue) by key/label in plan reports; re-verify at Phase 13 that none were lost to a parallel commit
- **Bib is ground truth, not the agent's report** — bib entries live in the split `bib/*.bib` files (there is NO `references.bib`); cite only keys verified present in the `.bib` file, preserving their exact `AuthorYEARkeyword` case; never lowercase/normalize keys and never trust a transcribed key list
- **No duplicate integration** — Phase 5 must dedup brainstorm ideas against Phase 3 environments before integrating
- **Ch30 cascade overlap prevention** — Phase 5d must check for identical or partially-overlapping cascades in existing ch30 sections before creating new files; duplicate cascade entries waste context and confuse the differential diagnostic model
- **Ch30 category routing required** — every mechanistic claim must be classified into a ch30 sec-* category (Phase 3 Category Router); category assignment determines file placement, #include structure, and sec-09 convergence eligibility
- **Layer gates precede their consumers** — G0 before Phase 3, G1 before Phase 4, G2 before Phase 6, G3 before Phase 10, G4 before Phase 11. A phase may not write content that a later phase consumes as premise while the layer it derives from is unreviewed. A gate's findings are fixed in its own batch; an open finding blocks its downstream phase (findings discipline — no debt ledger, `AGENTS.md`). Phase 11 is the seal over the assembled argument, never the cycle's first real audit.
- **Gates certify premises early, text once** — G0–G3 certify properties no later phase can invalidate (evidence fidelity, certainty/type legality, gap and falsifiability coverage, anchoring of adaptations). Prose is certified at the stabilization point only: Phase 10 (cross-chapter), G4 (post-10b text gate), Phase 11 (seal). No gate audits finished prose between Phase 5 and Phase 10a, because that prose is volatile there. Re-opens are handled by the Re-open rule: diff + seam + scripted premise battery; adversarial depth only on claim-content change; 2 clean rounds to re-seal.
- **Convergence Ledger is the review state of record** — every gate appends region rows (gate / round / findings / fixed / clean rounds / sealed). It seeds Phase 11a round 1, it is carried by every continuation prompt, and it is where a skipped mechanical sub-step becomes visible. No open finding is parked in it: a region with an open finding is not converged.
- **Commit scope is per-topic** — Phase 13 stages only this topic's files by explicit list; never commit transient review-skill artifacts (review-checkpoint files) or unrelated WIP

---

## Standing Epistemic Checklist

**Scope:** Phases 2, 3, 5, 6, 7, 10, 10a (all claim-writing / integration-decision phases) and gates **G0, G1, G2, G3, G4** (each gate confirms the checklist against the layer it certifies). Every claim, environment, and certainty adjustment is implicitly subject to these boundaries.

**Role:** AI retrieves connections and generates hypotheses quickly but tends to smooth over uncertainty and confuse plausibility with proof. These boundaries are the human-researcher verification layer — continuously checking that evidence actually supports claims, association isn't mistaken for causation, model-system findings aren't translated directly to patients, competing explanations remain visible, and inferences are clinically testable.

**Enforcement:**
- Phases 2, 3: must explicitly confirm every item in their report template (see below). Cross-check: Phase 5a falsifiability auditor verifies checklist items #1–#2 against the agent's own cited evidence (grep each `@CitationKey` in new environments, confirm existence in bib, sample 3 keys at random for claim-fidelity spot-check).
- Phases 5, 6, 7, 10, 10a: must include a one-line confirmation in their phase report, even when clean: `"Standing epistemic checklist: no violations."` A boundary crossing uses the format: `"Standing epistemic checklist — [#N <boundary>: <description>]"` and must be resolved before Phase 11 review convergence. No phase may omit the confirmation line — silence is non-compliance, not evidence of cleanliness.
- Gates G0–G4: the gate report line carries the same one-line confirmation for the layer it certifies. A gate is the independent verifier for the #1–#4 and #7 checks on that layer (G1 on Phase 3 content; G3 on Phase 6/7 adjustments) — the writing phase's own ✓ is a self-check, and the gate's ✓ is the independent one. A gate finding on a checklist boundary is fixed in the gate's batch, never deferred to Phase 11.

| # | Boundary | Check | Failure mode | Phase 2 check | Phase 3 check |
|---|----------|-------|--------------|---------------|---------------|
| 1 | **Evidence-to-claim calibration** | Does the cited evidence *actually support* the claim being made? Does the claim's scope match the evidence's scope (population, outcome, effect size)? | Cargo-cult citation: a paper is cited as support for a claim it doesn't make, or a claim is stated more broadly than the evidence permits. | Confirm: every Phase 1 paper's key findings are faithfully summarized before assigning certainty. | Confirm: every `@CitationKey` in new environments is verified against the paper's actual findings (not just the bib's `certainty` field). |
| 2 | **Association vs. causation** | Has correlation/association been presented as mechanistic causality? Is the direction of causality established or inferred? | "X is elevated in ME/CFS" → "X causes symptom Y" without establishing whether X drives Y, Y drives X, or both are downstream of Z. | For each mechanistic pathway proposed: classify evidence as correlational, causal (intervention, RCT with adequate power, knockdown experiments), or unknown. Mendelian randomization is treated as quasi-causal (MR rests on untestable assumptions; state: "MR evidence — causal inference contingent on instrument validity.") | Every mechanistic claim must state the evidence type for causation (intervention / longitudinal / cross-sectional / in vitro only). If purely correlational → must say so. Also enumerate potential reverse-causation and common-cause candidates (e.g., deconditioning, medication effects, activity level). |
| 3 | **Translation gap: model system → patient** | Has animal, in vitro, or computational evidence been translated directly to patients without acknowledging the gap? Is a preclinical finding presented as though it were clinical? | "TRPM3 knockout mice show PEM-like behavior → TRPM3 dysfunction causes PEM in ME/CFS" without noting species/complexity gap. | For each evidence source: classify as human ME/CFS, human general-population, animal model, in vitro, in silico, or anecdotal. | Every claim whose primary evidence is non-human must carry a `(Translation gap: [model system → human]. Not yet validated in ME/CFS patients.)` annotation. Preclinical-only therapeutic claims → `#speculation`, not `#clinical-finding`. (Complements Instruction C: compartment gap is intra-human; translation gap is cross-species/system.) |
| 4 | **Competing explanations** | Has the paper acknowledged that the same observations could be explained by a different mechanism? Are alternative hypotheses visible alongside the favored one? | Monocausal framing: the pipeline picks the most narratively satisfying mechanism and ignores others that explain the same data equally well. | For each major mechanistic claim: enumerate at least one alternative explanation from Phase 1 competing-mechanism search. If none found → state "no competing mechanism identified in literature search." (Phase 4 categories 10–11 generate additional alternatives after Phase 2 — not retroactively gated but noted as enrichment in Phase 5.) | Every `#hypothesis` must enumerate competing mechanisms in the Phase 2 report (not inline in every box — avoids boilerplate). Competing mechanisms that are *equally* well-evidenced (certainty diff ≤ 0.10 with comparable methodology) → `#open-question`, not `#hypothesis`. (See Phase 3 environment table for this override — cross-ref `@rule:competing-mechanism-elevation`.) |
| 5 | **Clinical testability** | Can the proposed inference be tested in a clinical setting? | A mechanism is presented as clinically relevant when no measurement method exists, or a treatment is discussed as though trials are imminent when basic science is decades from application. | For each proposed clinical implication: state whether testable now or not testable with current methods (binary). | `*Consequence:*` fields inherit testability statements per Phase 3.5 quality criteria. No additional horizon clause needed — Phase 3.5's "concrete, specific, honest" rules already require temporal honesty. If consequence = none (per Instruction F), testability is N/A. |
| 6 | **Clinical utility** | Does this content inform a patient or clinician decision? Would checklist-driven demotion to `#speculation` or `#open-question` remove content that has clinical value despite falling short of epistemic standards? | A paper so epistemically pure it is clinically useless — the checklist is a one-way ratchet toward demotion without a balancing term for utility. A symmetric "clinical hazard" override: content that fails epistemic standards AND carries clinical risk (incorrectly elevated environment type could mislead patients/clinicians) should face *stricter* demotion — flag ⚠ with "clinical-hazard tension." | For clinical claims: if a checklist item (esp. #3 or #5) would demote or caveat content that an educated clinician would find actionable → flag ⚠ with "clinical-utility tension" and let human decide. For clinical claims that carry risk if overstated (treatment efficacy implied from preclinical evidence, unvalidated diagnostic claims): if checklist items would normally permit the current environment type, override to demote OR flag with "clinical-hazard tension." | Same. Off-label clinical experience (case series, clinician consensus, patient-reported outcomes) is a legitimate evidence class for ME/CFS — claims with preclinical rationale + off-label experience → `#clinical-finding` with certainty ≤ cap, not `#speculation`. |
| 7 | **Biomarker-inference integrity** | Does a biomarker/statistics claim respect what the study design can support? | "Marker X predicts response" claimed from a single-arm study; an omics signature called "validated" on its own discovery cohort; PPV/NPV quoted without the prevalence they assume. | For each biomarker claim: classify prognostic vs predictive — a single-arm study CANNOT support "predictive" (requires a control arm or a treatment×biomarker interaction). "Validated" requires an external cohort with model + threshold locked beforehand. Red-flag sweep: variable selection outside the CV loop · per-sample (not per-patient) splits · threshold tuned on the test set · no calibration · no CI · few events per candidate variable · site/batch confounded with outcome. State PPV/NPV only with their assumed prevalence. Utility test: which decision changes, at what threshold? | Every environment with a biomarker/diagnostic claim carries: (a) prognostic-or-predictive label, (b) validation status (discovery-only / external replication / locked threshold), (c) the red-flag sweep result, or N/A if the claim makes no predictive or diagnostic inference. |

**Phase 2 report must include:** `"Standing epistemic checklist: [#1 ✓/⚠/N/A] / [#2 ✓/⚠/N/A] / [#3 ✓/⚠/N/A] / [#4 ✓/⚠/N/A] / [#5 ✓/⚠/N/A] / [#6 ✓/⚠/N/A] / [#7 ✓/⚠/N/A]."` Each item: ✓ (verified clean) / ⚠ (issues flagged, with one-line explanation) / N/A (not applicable — #1 always applicable; #2: no mechanistic pathways; #3: all evidence human ME/CFS; #4: zero mechanistic claims; #5: no clinical implications; #6: no clinical/patient-facing content; #7: no biomarker or diagnostic-inference claims).

**Phase 3 report must include:** `"Standing epistemic checklist verified per-claim: [#1 ✓/⚠] / [#2 ✓/⚠] / [#3 ✓/⚠] / [#4 ✓/⚠] / [#5 ✓/⚠] / [#6 ✓/⚠] / [#7 ✓/⚠]."` N/A allowed when genuinely inapplicable per the Phase 2 N/A rules above. Phase 3 applies the same N/A criteria — the "no N/A" rule from the prior version is removed (forced ✓ invites rubber-stamping). Any ⚠ items detailed per-claim.

**Cross-check (delegated):** Phase 5a falsifiability auditor also verifies checklist items #1–#2 via the two-stage citation battery (Phase 5a: Stage 1 registry existence check → Stage 2 four-axis fragment cotejo against `ops/research/fragments-*.md`), plus checklist item #7 on biomarker claims. Report discrepancies.

**Publication-time honesty (meta-invariant):** The willingness to revise publicly when wording outruns evidence is what makes the process trustworthy — especially in ME/CFS where premature mechanistic certainty can misdirect both research and desperate patients. If any claim in published text is later discovered to overstate the evidence → it must be corrected, not defended. The Phase 6 retroactive adaptation is the formal mechanism for this. The checklist is the prevention mechanism. Both mechanisms depend on discovery: Phase 6 discovers overstatements via new-evidence overlap; adversarial review (Phase 11) discovers them during convergence passes. No separate retroactive audit phase exists — discovery is passive, not scheduled.

---

## Document-Specific Instruction Augments

These are not bugs — they are correctness improvements driven by what this document IS and what its adversaries are. A patient-commissioned ME/CFS paper faces unique epistemic challenges that generic scientific pipelines don't defend against. These rules harden the pipeline against those specific failure modes.

### A. Patient-Subset Visibility (all phases that write environments)

**Problem:** ME/CFS spans mild to very-severe — but most studies recruit only the most-abled patients. Integrated content that doesn't acknowledge this silently trains readers to think the paper's conclusions apply to a bedbound patient when the evidence came from an ambulatory cohort.

**Rule:** Every environment that references a clinical finding, biomarker, or treatment result must state which severity levels the evidence covers. If the evidence doesn't specify: `(Severity coverage: unknown — study population not stratified by severity.)` This is NOT yet required by the existing body rules (only treatment content specifies severity). Expand to all clinical claims.

### B. Cohort-Overlapping Detection (Phase 1, Phase 2)

**Problem:** In ME/CFS research, a single patient cohort gets sliced into multiple papers (same biobank, same recruitment wave, same PIs). If Phase 1 treats these as independent replications, certainty is systematically inflated.

**Rule:** Phase 1 must collate the study sites, recruitment years, and PI names for every included paper. Phase 2 must flag pairs (or triplets) where ≥2 papers share: (a) same PI AND recruitment year, OR (b) same PI AND same unique institutional biobank, OR (c) explicit statement that the cohorts overlap. If ≥2 papers share a cohort → only the highest-certainty paper's evidence weight counts toward the PROCEED/PARTIAL decision; the others are treated as re-analyses (add context but don't add independent evidence weight). Record the overlap verdict in the synthesis: `"Cohort overlap detected: papers X, Y, Z share [biobank/site/PI]. Treated as N independent evidence sources, not N+M+L."`

### C. Biomarker-to-Functional Claim Gap (Phase 3, Phase 5)

**Problem:** The most common error in ME/CFS research is: "blood marker X is elevated" → "therefore tissue/system X is dysfunctional." Most ME/CFS biomarkers are peripheral (blood, PBMCs, plasma), but the claims target central systems (brain, muscle tissue, mitochondria in situ). The pipeline writes `#hypothesis` content that elides this gap.

**Rule:** Every environment making a claim about a system whose evidence comes from a different compartment must explicitly bridge the gap: state where the evidence was measured, state where the claim is about, and state whether the link is direct (measured the target system) or indirect (measured in blood, inferred for target). Format: `(Evidence source: PBMC — Inference target: brain tissue. Link is indirect: [rationale or "no validation of PBMC-to-brain correlation in this pathway."])` If the inference gap is large (blood → brain without CSF or imaging), the claim may not be written as `#hypothesis` — it's `#speculation` regardless of how high the certainty of the blood finding is.

### D. Study-Date Anchoring (Phase 1, Phase 3)

**Problem:** ME/CFS is a field where diagnostic criteria, patient selection, and disease understanding have shifted dramatically — Fukuda (1994) ≠ CCC (2003) ≠ IOM (2015) ≠ ICC (2011). A paper that selects patients using Fukuda criteria in 2002 is measuring a different population than one using IOM criteria in 2020. Phase 3 integrates findings without always noting which diagnostic era produced them.

**Rule:** Every bib entry must include a `diagnostic_criteria = {Fukuda|CCC|ICC|IOM|NICE|custom}` field. Phase 3 must, for every environment that cites clinical evidence, state which diagnostic criteria the cited papers used. If ≥2 criteria are represented: note the heterogeneity explicitly. This is particularly important for findings from <2015 (almost entirely Fukuda) — do not present them as equivalent to post-IOM findings without the diagnostic gap noted.

### E. GET-Retracted / GET-Legacy Hygiene (Phase 3, Phase 5, strawman-auditor)

**Problem:** The paper attacks GET and BPS models. This is legitimate — the evidence warrants it. But the pipeline can over-correct into "everything associated with these models is wrong," which weakens credibility when a legitimate BPS-context finding (e.g., depression comorbidity, sleep hygiene benefits, pacing concepts from CBT) shows up in the literature.

**Rule:** Before any environment criticizes GET, BPS, or psychiatric models: verify the cited work is genuinely GET/BPS (operationalized: the paper uses graded exercise + cognitive reframing OR endorses the biopsychosocial model as the *primary* explanatory framework, not as one component). If the paper uses CBT for sleep in ME/CFS or recommends activity pacing (which BPS practitioners DO recommend too), do not bin it as "GET literature." Distinguish: "GET-therapy" (graded exercise as primary intervention) from "GET-adjacent" (activity management, pacing). Only the former is the target.

### F. Consequence Field — Honesty Floor (Phase 3.5, Phase 5)

**Problem:** The `*Consequence:*` field is mandatory but the existing rule allows "state that honestly" when there's no practical consequence. In practice, the pipeline fills this with not-quite-honest variations: "This may inform future research" (always true, always meaningless), "This adds to our understanding" (circular — the finding added itself to itself).

**Rule:** Prohibit the phrases: "may inform future research," "adds to our understanding," "contributes to the growing body of evidence," "warrants further investigation," and "highlights the complexity of" as standalone consequence sentences. If the honest answer is "no current practical consequence," write: `*Consequence:* none — basic mechanistic observation with no translational horizon.` If the only honest answer is "unknown," write: `*Consequence:* unknown — insufficient evidence to project what this finding would change for patients or clinical practice.`

### G. Adversarial Auditor Preamble: Document Identity

**Problem:** The cynic asks "would this appear in a Cochrane review?" The strawman flags emotional language about patient dismissal. Both are valid checks but both risk stripping the document of its identity as a patient-commissioned work. A Cochrane review and a patient-commissioned paper have different audiences, different scopes, and legitimately different tone. The auditors should distinguish "biased" from "not written for an audience of dispassionate academics."

**Rule:** All adversarial auditor definitions updated to include a scope qualifier: "Flag: X. Frame: This finding affects credibility with [audience: researcher / clinician / policymaker]. The paper's identity as a patient-commissioned document is NOT a strike against it — but within that identity, arguments must still be evidenced. Strike only when the particular claim fails on its own terms, not when the document's voice differs from a Cochrane review."

### H. Drug-Interaction Pre-Check (Phase 5 treatment ideas)

**Problem:** The pipeline brainstorms drug repurposing ideas, then writes them into environments with safety warnings. But it never checks whether the proposed drug interacts with the small, well-known set of medications ME/CFS patients commonly take (fludrocortisone, midodrine, LDN, mestinon, beta-blockers, antihistamines, gabapentin, low-dose naltrexone, trazodone, amitriptyline, NSAIDs). A Phase 6 retrospective safety check is too late — the brainstorm should self-censor ideas that are biologically plausible but pharmacologically dangerous for the target population.

**Rule:** For every drug idea Tier 1 or Tier 2, before integrating, run a WebSearch for `"[drug] interaction [common ME/CFS medication]"` for each of: fludrocortisone, midodrine, LDN, mestinon, propranolol/atenolol, antihistamines (diphenhydramine, cetirizine), gabapentin/pregabalin. If a moderate or higher interaction exists with ≥1 → the brainstorm idea is capped at `#open-question` (mechanism is interesting but practical deployment is blocked) and must note the interaction. This is a Phase 5 integration gate, not a Phase 9 quality check.

### I. Certainty Bump Symmetry Enforcement (Phase 6, 7)

**Problem:** The pipeline has a per-cycle bump cap and a diminishing-returns guard — but only for bumps. Reductions have no equivalent guard: a single contradictory paper can trigger a 0.05 or 0.10 reduction regardless of how many times the hypothesis has already been reduced. This is asymmetric: bumps face administrative friction, reductions don't. Over cycles, this creates a downward drift bias toward very-low certainty even for hypotheses whose evidence hasn't changed since their last cycle.

**Rule:** Mirror the bump guard for reductions: a hypothesis that has already been reduced in N prior cycles (N ≥ 3) requires a `≥ 0.70` incoming evidence certainty for further reduction. A hypothesis at 0.15 that gets reduced five times across cycles is at 0.00 — effectively deleted — through administrative drift rather than evidence. Track reductions in the bump log (they already are; just enforce the guard). Reduction floor: no hypothesis may be reduced below 0.05 through Phase 6/7 adjustments alone (deletion requires evidence of refutation, not incremental contradiction).
