# Project-Specific Agents

Specialized subagents for this LaTeX ME/CFS documentation project.

**Routing logic and general agents are defined globally.** This directory contains only project-specific specialized agents.

## Lazy-Loading Principle

**Agent definitions are lazy-loaded on demand.** Each agent file contains full specifications. The router reads these to make routing decisions.

## Format

```yaml
---
name: agent-name
description: When to use this agent (router reads this to decide)
model: proxy/04-l-sergeant|proxy/08-l-warrant-officer|proxy/11-l-lieutenant
---

System prompt / instructions for the agent...
```

## Model Ranks

| Rank | Relative cost | Use For |
|------|---------------|---------|
| Sergeant | 0.25x | Pattern matching, mechanical transforms |
| Warrant-officer | ~1x | Moderate reasoning, cross-referencing |
| Lieutenant | ~12x | Deep reasoning, proofs, logic |

The rank is the agent name, the `proxy/<rank>` model name, and the tier label at
once. Ranks and their prices are owned by the LiteLLM rank gateway, not by this
doc. Above 11-l-lieutenant the gateway also serves `12-r-captain`, `13-r-captain-commandant`,
`14-r-major`, `15-r-lieutenant-colonel`, `16-r-brigadier-general` for skill-axis work.

## Available Specialized Agents

**Quick lookup:** Find agent in `.opencode/agents/{name}.md` for full specs.

### Sergeant (mechanical)

| Agent | Use when... |
| --- | --- |
| `syntax-fixer` | LaTeX build fails, errors, warnings, overfull boxes |
| `formatting-fixer` | Markdown syntax in .typ, inconsistent formatting |
| `dictionary-manager` | LTeX false positives, adding medical terms to dictionary |
| `tikz-validator` | TikZ diagrams have compilation errors, spacing issues |
| `test-runner` | Running nix build, verifying compilation succeeds |
| `link-checker` | Validating \ref, \cite, \label references before build |
| `xref-checker` | Cross-references (\ref, \cref, \autoref, \eqref, \nameref) resolve correctly |
| `terminology-harmonizer` | Checking/normalizing medical term consistency across .typ files |
| `document-health-monitor` | Document metrics, finding stubs/placeholders, chapter balance |
| `figure-caption-auditor` | Figure/table captions quality, standalone-readable, referenced in text |
| `notation-consistency-checker` | Mathematical symbol consistency across chapters |
| `production-readiness-checker` | TODO markers, placeholders, draft artifacts before submission |
| `definition-use-checker` | Terms defined before first use, forward-reference detection |

### Sergeant — Typst (mechanical)

| Agent | Use when... |
| --- | --- |
| `typst-syntax-fixer` | Typst build fails, compilation errors in .typ files |
| `typst-formatting-fixer` | Markdown/LaTeX remnants in .typ, inconsistent formatting |
| `typst-xref-checker` | Typst @label cross-references resolve correctly |
| `typst-citation-checker` | Typst citation validity, undefined citations |
| `typst-figure-caption-auditor` | Figure/table captions in .typ files |
| `typst-notation-consistency-checker` | Symbol consistency in .typ files |
| `typst-production-readiness-checker` | TODO markers, LaTeX remnants, draft artifacts in .typ |

### SCM/Git (Warrant-officer)

| Agent | Use when... |
| --- | --- |
| `commit-writer` | Writing commit messages, staging changes, creating commits |
| `changelog-generator` | Generating changelogs, release notes, summarizing history |
| `git-historian` | Querying history, blame, "what changed", content evolution |
| `release-manager` | Creating releases, tags, PRs, version management |

### Warrant-officer (reasoning)

| Agent | Use when... |
| --- | --- |
| `config-auditor` | Checking Claude config for conflicts, inconsistencies, undefined agents |
| `config-optimizer` | Optimizing agent definitions for context efficiency, creating new agents with best practices |
| `content-reviewer` | Checking document consistency, completeness, coherence |
| `style-naturalizer` | Text sounds robotic, AI-like, excessive lists, unnatural |
| `style-auditor` | Writing style consistency, AI markers, vocabulary precision |
| `definition-auditor` | Formal definition rigor, circularity, undefined terms, rootedness |
| `redundancy-auditor` | Duplicate arguments/conclusions at multiple locations |
| `scope-qualifier-checker` | Claims state applicability scope (ME/CFS vs CFS, pediatric vs adult, severity tier) |
| `trade-off-auditor` | Treatment recommendations state trade-offs, not silver bullets |
| `misconception-auditor` | Common misconceptions anticipated and inoculated (e.g. psychosomatic framing, GET safety) |
| `index-auditor` | Index coverage: key terms, definitions, named concepts all indexed |
| `literature-integrator` | Full pipeline: finding, downloading, organizing papers, updating .bib |
| `scientific-insight-generator` | Generating insights from research, synthesizing evidence |
| `template-advisor` | Choosing LaTeX environments, theorem vs definition |
| `protocol-linker` | Linking protocols to underlying mechanisms |
| `file-splitter` | Analyzing and splitting large files for context optimization |
| `tikz-illustrator` | Creating TikZ diagrams with spatial positioning |
| `svg-illustrator` | Creating publication-quality SVG scientific diagrams (genome maps, pathway schematics, cell diagrams) |
| `svg-validator` | Validating SVG diagrams: layout overlaps, journal compliance, colorblind accessibility, typography |
| `formalization-advisor` | Deciding whether to formalize, choosing EPC/BPMN |
| `causal-model-builder` | Building causal models with proper notation |
| `epc-model-builder` | Creating EPC process diagrams |
| `quantitative-model-builder` | Building quantitative models with uncertainty |
| `model-integrator` | Converting completed YAML/TikZ models into Part V chapter LaTeX |
| `meta-analysis-coordinator` | Synthesizing findings across multiple papers into evidence tables |
| `hypothesis-compatibility-auditor` | Cross-hypothesis compatibility: pairwise mechanism overlap, reinforcement/feed-into/conflict classification, writes audit file |
| `hypothesis-reinforcement-builder` | From compatibility audit: builds reinforcement chains, conflict clusters, proposes certainty adjustments, writes to plan file |
| `hypothesis-registry-updater` | Applies approved certainty adjustments to hypothesis-registry.typ entries |
| `publication-preparer` | Checking publication-readiness: anonymization, metadata, checklist |
| `evidence-mapper` | Building citation→model-component reverse index for Part V |
| `research-gap-synthesizer` | Harvesting open_question/hypothesis/speculation into research agenda |

### Biomedical Review Agents (Warrant-officer)

| Agent | Use when... |
| --- | --- |
| `safety-auditor` | Checking hypothesis-as-recommendation, contraindications, dosing, disclaimers |
| `falsifiability-auditor` | Checking falsifiable predictions, registry consistency, overclaiming |
| `bibliography-auditor` | Duplicate bib entries, missing fields, broken/uncited citations |
| `pathway-auditor` | Biological pathway accuracy, nomenclature, gene/protein distinction |
| `pharmacology-auditor` | Drug MOA, interactions, off-label, withdrawal, population cautions |
| `biomarker-auditor` | Sensitivity/specificity, reference ranges, pre-analytical variables |
| `immunology-auditor` | Cell subset precision, cytokine context, assay limitations |
| `biochemistry-auditor` | Stoichiometry, redox specificity, mitochondrial precision |
| `neuro-auditor` | Brain region specificity, HPA nuance, autonomic methods, BBB |
| `microbiome-auditor` | 16S vs shotgun, correlation vs causation, strain precision |
| `epidemiology-auditor` | Case definitions, selection bias, control adequacy, sex stratification |
| `comorbidity-auditor` | Overlap conditions, shared vs distinct mechanisms, exclusion criteria |
| `patient-safety-auditor` | PEM harm, severity representation, psychological framing, supplement safety |

**Orchestrator skill:** `/review-biomedical <scope>` runs all 20 review categories sequentially.

### Illustration Pipelines

| Skill | Use when... |
| --- | --- |
| `svg-illustration-pipeline` | Generating publication-quality SVG scientific figures with iterative vision-based review |
| `tikz-illustration-pipeline` | Generating TikZ diagrams with compilation + spacing validation |
| `review-illustrations` | Auditing existing figure files for layout, accuracy, rhetoric, and consistency |

### Lieutenant (deep analysis)

| Agent | Use when... |
| --- | --- |
| `math-verifier` | Verifying proofs, derivations, calculations |
| `logic-auditor` | Detecting circular reasoning, completeness gaps |
| `scientific-rigor-auditor` | Checking scientific claims, evidence quality |
| `model-auditor` | Cross-validating DAG ↔ EPC ↔ ODE consistency (formalization Stage 4) |
| `uncertainty-analyst` | Propagating certainty through model hierarchy, flagging overconfident claims |
| `typst-proof-validator` | Formal proof soundness in .typ files |

### Warrant-officer — Typst (reasoning)

| Agent | Use when... |
| --- | --- |
| `typst-diagram-checker` | Diagram layout issues in .typ (overlaps, margins, contrast, print safety) |

### Medical Agents (Warrant-officer)

| Agent | Use when... |
| --- | --- |
| `case-documenter` | Updating symptom logs, tracking case data, Appendix I |
| `medical-advisor` | Generating evidence-based recommendations (MD review needed) |
| `treatment-analyst` | Analyzing treatment trial outcomes, statistics |
| `crisis-manager` | Severe deterioration, crashes, emergency protocols |
| `pacing-coach` | Activity planning, preventing PEM, energy envelope |
| `data-validator` | Validating case data quality, checking errors |
| `hypothesis-generator` | Analyzing patterns, generating testable hypotheses |
| `research-monitor` | Monitoring new ME/CFS research, alerting |
| `benefit-navigator` | Disability documentation, benefit applications |
| `caregiver-coordinator` | Caregiver docs, support protocols |

## How Delegation Works

Claude automatically delegates based on the `description` field. Include trigger phrases like:
- "Use when..."
- "Use proactively when..."

Claude matches your request to agent descriptions and spawns the appropriate subagent.

## Context Minimization

Each agent has limited tools to enforce focus:
- Read-only agents can't accidentally modify files
- Agents only receive files relevant to their task
- Use `tools:` field to restrict capabilities

## Routing Examples

**Example 1: Specialized agent exists**
- User: "The build is broken"
- Route to: `syntax-fixer` (04-l-sergeant) — LaTeX build errors match this agent

**Example 2: Research task**
- User: "Add some citations for this claim about NK cells"
- Route to: `literature-integrator` (08-l-warrant-officer) — finding and integrating papers

**Example 3: Text quality**
- User: "This paragraph sounds robotic"
- Route to: `style-naturalizer` (08-l-warrant-officer) — AI-like text

**Example 4: General task, simple**
- User: "Rename all instances of `foo` to `bar` in file X"
- Route to: `04-l-sergeant` — simple replacement, explicit file, low risk

**Example 5: General task, requires judgment**
- User: "Clean up the old files in this directory"
- Route to: `08-l-warrant-officer` — destructive, ambiguous ("old"?), no explicit paths → HIGH RISK

**Example 6: Complex reasoning**
- User: "Verify the proof in section 3.2 is correct"
- Route to: `11-l-lieutenant` — mathematical verification needs deep reasoning

**Example 7: Workflow coordination**
- User: "Find papers on mitochondrial dysfunction"
- Route to: `literature-integrator` (handles full pipeline); main session writes to chapter files

## Anti-Patterns (NEVER DO THIS)

**Anti-Pattern 1: Executing tasks without delegation**

❌ User: "Fix the build errors"
❌ Claude: "Let me try to fix this myself first..." *(attempts manual fixes)*
✅ Correct: Route through router → router spawns `syntax-fixer`

**Anti-Pattern 2: Skipping router for "obvious" tasks**

❌ User: "This text needs better flow"
❌ Claude: "I'll spawn style-naturalizer directly" *(bypasses router)*
✅ Correct: Route through router → router spawns `style-naturalizer`

**Anti-Pattern 3: Wrong model tier for destructive operations**

❌ User: "Delete the old implementation files"
❌ Router: "I'll use 04-l-sergeant for fast cleanup..."
✅ Correct: Destructive + ambiguous → `08-l-warrant-officer` for analysis first

**Anti-Pattern 4: Using expensive models for simple tasks**

❌ User: "Change 'colour' to 'color' throughout the file"
❌ Router: "This requires careful analysis..." → `11-l-lieutenant`
✅ Correct: Simple find-replace, explicit file → `04-l-sergeant`

**Anti-Pattern 5: Skipping specialized agents**

❌ User: "This text needs better flow"
❌ Router: Route to `08-l-warrant-officer`
✅ Correct: Text quality → `style-naturalizer` exists, use it
