---
name: review-chapter
description: Use this skill for comprehensive chapter review — run all review agents sequentially on a single chapter to produce a consolidated report. Use when reviewing a book chapter, checking chapter quality, or performing a full chapter audit.
---

Full audit of a book chapter: all review agents in sequence → consolidated report.

**Scope**: $ARGUMENTS (e.g., `src/main/typst/mecfs/part2-pathophysiology/ch08-immune-dysfunction/`, `src/main/typst/mecfs/part1-clinical/`; LaTeX examples: `contents/part2-pathophysiology/ch07-immune-dysfunction.tex`)

## Format Detection

| Signal | Mode | Agents |
|--------|------|--------|
| `.tex` or path under `contents/` | LaTeX | `xref-checker`, `citation-checker`, `figure-caption-auditor`, etc. |
| `.typ` or path under `src/main/typst/` | Typst | `typst-xref-checker`, `typst-citation-checker`, `typst-figure-caption-auditor`, etc. |

## Gotchas

- Phase 1 >20 critical findings → **STOP immediately.** Deeper review phases won't help until structural issues are fixed. Report and abort.
- Agent mapping is format-dependent (LaTeX vs Typst) — use the correct agent variant for the detected format. Verify each agent exists before launching.
- Not all agents apply to every chapter — check the `Condition` column before launching (e.g., skip `proof-validator` if chapter has no proofs, skip `exercise-validator` if no exercises).
- Checkpoint path uses `tmp/` (project-relative), not `$XDG_RUNTIME_DIR`.

**Agent mapping:**

| LaTeX | Typst |
|-------|-------|
| `xref-checker` | `typst-xref-checker` |
| `index-auditor` | _(skip — no Typst indexing yet)_ |
| `figure-caption-auditor` | `typst-figure-caption-auditor` |
| `production-readiness-checker` | `typst-production-readiness-checker` |
| `notation-consistency-checker` | `typst-notation-consistency-checker` |
| `citation-checker` | `typst-citation-checker` |
| `proof-validator` | `typst-proof-validator` |
| `tikz-layout-checker` | `typst-diagram-checker` |

Content-agnostic (both formats): `definition-use-checker`, `definition-auditor`, `code-listing-validator`, `prerequisite-checker`, `misconception-auditor`, `trade-off-auditor`, `scope-qualifier-checker`, `blooms-alignment-checker`, `exercise-validator`, `redundancy-auditor`, `style-auditor`, `longevity-checker`

## Review Pipeline

Phases in order; each builds on previous. Report findings per phase; produce consolidated report at end.

### Phase 1: Structural Integrity (mechanical — parallel)

| # | Agent | Model | Focus |
|---|-------|-------|-------|
| 1 | `xref-checker` / `typst-xref-checker` | proxy/08-l-warrant-officer (parallel, cloud) | Cross-ref integrity: all refs + labels resolve |
| 2 | `definition-use-checker` | proxy/08-l-warrant-officer (parallel, cloud) | Every formal term defined before first use |
| 3 | `index-auditor` | proxy/08-l-warrant-officer (parallel, cloud) | Key terms, definitions, theorems indexed _(LaTeX only)_ |
| 4 | `figure-caption-auditor` / `typst-figure-caption-auditor` | proxy/08-l-warrant-officer (parallel, cloud) | Captions, labels, text references on all figures/tables |
| 5 | `production-readiness-checker` / `typst-production-readiness-checker` | proxy/08-l-warrant-officer (parallel, cloud) | No TODO/FIXME, placeholder text, debug artifacts |

**Report:** "Phase 1 complete: X critical, Y warning, Z info across 5 agents"

### Phase 2: Content Correctness (judgment — sequential)

| # | Agent | Model | Condition | Focus |
|---|-------|-------|-----------|-------|
| 6 | `notation-consistency-checker` / `typst-notation-consistency-checker` | proxy/04-l-sergeant (sequential) | always | Symbols match canonical notation |
| 7 | `citation-checker` / `typst-citation-checker` | proxy/04-l-sergeant (sequential) | always | All citations resolve against bibliography |
| 8 | `definition-auditor` | proxy/11-l-lieutenant | chapter has definitions | Formal rigor, circularity, undefined terms, ambiguity |
| 9 | `code-listing-validator` | proxy/11-l-lieutenant | always | Code examples syntactically correct, idiomatic |
| 10 | `proof-validator` / `typst-proof-validator` | proxy/11-l-lieutenant | chapter has proofs | Logical soundness, reference completeness |

**Report:** "Phase 2 complete: X critical, Y warning, Z info across N agents"

### Phase 3: Pedagogical Quality (deep judgment — sequential)

| # | Agent | Model | Condition | Focus |
|---|-------|-------|-----------|-------|
| 11 | `prerequisite-checker` | proxy/11-l-lieutenant | always | No forward dependencies blocking comprehension |
| 12 | `misconception-auditor` | proxy/11-l-lieutenant | always | Common misunderstandings explicitly addressed |
| 13 | `trade-off-auditor` | proxy/11-l-lieutenant | always | Design advice states costs + limitations |
| 14 | `scope-qualifier-checker` | proxy/11-l-lieutenant | always | Claims state level of applicability |
| 15 | `blooms-alignment-checker` | proxy/11-l-lieutenant | chapter has exercises | Exercise stars match Bloom's levels |
| 16 | `exercise-validator` | proxy/11-l-lieutenant | chapter has exercises | Solutions correct, coverage adequate |

**Report:** "Phase 3 complete: X critical, Y warning, Z info across N agents"

### Phase 3b: Redundancy (cross-chapter context — after Phase 3)

| # | Agent | Model | Focus |
|---|-------|-------|-------|
| 17 | `redundancy-auditor` | proxy/11-l-lieutenant | Per paragraph: duplicate content, repeated conclusions, parallel arguments across volume |

**Report:** "Phase 3b complete: X redundant, Y overlapping, Z acceptable"

### Phase 4: Style and Longevity (final polish — sequential)

| # | Agent | Model | Focus |
|---|-------|-------|-------|
| 18 | `style-auditor` | proxy/10-l-second-lieutenant | Writing style consistency, AI markers, tone |
| 19 | `longevity-checker` | proxy/11-l-lieutenant | Technology references well-framed, trend claims qualified |

**Report:** "Phase 4 complete: X critical, Y warning, Z info across 2 agents"

### Phase 5: Build Verification

| Format | Command |
|--------|---------|
| LaTeX | `nix build` |
| Typst | `nix build` (quiet: `nix build > tmp/build-chapter.log 2>&1 \|\| grep -E "error" tmp/build-chapter.log \| head -40`) |

**Report:** "Phase 5: Build PASS/FAIL"

## Consolidated Report

```
=== CHAPTER REVIEW: [chapter name] ===
Date: [date]

Phase 1 (Structural):    X critical, Y warning, Z info
Phase 2 (Correctness):   X critical, Y warning, Z info
Phase 3 (Pedagogical):   X critical, Y warning, Z info
Phase 3b (Redundancy):   X redundant, Y overlapping, Z acceptable
Phase 4 (Style):         X critical, Y warning, Z info
Phase 5 (Build):         PASS/FAIL

TOTAL: X critical, Y warning, Z info

TOP FINDINGS (critical + warning, sorted by severity):
  1. [agent] [severity] [file:line] Description
  2. ...

VERDICT: READY FOR REVIEW / NEEDS WORK (X critical findings remain)
```

## Rules

- Skip non-applicable agents (`proof-validator` if no proofs; `exercise-validator` if no exercises)
- Do NOT fix findings — report only; user decides
- Phase 1 > 20 critical findings → STOP; chapter needs structural work before deeper review
- Before each phase: verify the agents required for that phase exist. If agent not found → report, skip that step, continue.
- Checkpoint → `tmp/review-chapter-checkpoint.md` after Phase 2 (guards against session limits)
- Use model specified per agent (haiku = mechanical; sonnet = judgment; opus = proofs)
