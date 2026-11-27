> **Style rule:** All `.agents/context/` config files must use schematic, telegraphic style — tables/lists/symbols > prose, short phrases, filler words dropped. Goal: minimize context window consumption.

# AGENTS.md

ME/CFS-centered documentation — Typst PDF + Quarto HTML web generation, Nix-hermetic.

**Scope:** The document is anchored in myalgic encephalomyelitis/chronic fatigue syndrome (ME/CFS) but is not limited to it. The paper explicitly covers related conditions and mechanisms that illuminate ME/CFS biology: energy metabolism (deficit, dysregulation, and conservation); post-infectious and fatigue syndromes (Long COVID, post-treatment Lyme disease, Q fever fatigue syndrome, post-sepsis syndrome, fibromyalgia); neurodevelopmental and attention conditions whose biology intersects with brain energy regulation (ADHD, autism); common comorbid syndromes (POTS/dysautonomia, mast cell activation syndrome, hypermobile Ehlers-Danlos syndrome); sleep disorders with circadian or energy overlap (narcolepsy, idiopathic hypersomnia, non-24-hour sleep-wake disorder); autoimmune and neuroinflammatory conditions with prominent fatigue (multiple sclerosis, lupus, rheumatoid arthritis, Sjögren's syndrome); primary mitochondrial and OXPHOS disorders; cancer-related fatigue; and the viral, bacterial, and environmental triggers that can initiate ME/CFS or related symptom profiles. Agents and skills should treat any of these domains as in-scope when they advance the document's core questions.

---

## Response language

Write all prose replies in **ASD-STE100 Simplified Technical English**: active
voice, short sentences, one instruction per sentence, approved words only, no
synonyms, no slang or idioms. This applies to prose only — do not change code,
code comments, commit messages, file contents, or command output.

---

## Build

```bash
nix build              # → result/loth2026-mecfs.pdf
nix build .#web        # → result/ (HTML site)
nix build .#web-full   # → result/ (HTML + PDF)
nix flake check         # section-audit, qmd-label-audit, typst-source-audit, blog-audit, glossary-test
nix run .#clean         # .cache, .build, result, *.pdf in src/main/typst/
nix develop             # Dev shell (typst, quarto, jdk25; TYPST_PACKAGE_CACHE_PATH, TYPST_FONT_PATHS preset)
```

Full build system + fix discipline: [`.agents/context/build-system.md`](.agents/context/build-system.md)

---

## Findings discipline — no debt ledger

There is **no debt ledger** in this work. The concept must not be used:

- A finding is **fixed** in the current batch, or flagged for human review when
  it cannot be verified. No third state exists.
- Never park open findings in a ledger, backlog, or "known-issues" file as a
  step toward convergence. An unresolved finding means the region is not
  converged.
- Do not cite a ledger entry as closure. Closure = the text is correct.
- Convergence review uses a per-region sliding window: broad pass first, then
  only regions changed in the previous two rounds that have not converged; a
  region is eliminated once two consecutive in-window rounds return zero
  findings, and any later change re-adds it. Cleared ground is not re-audited;
  effort goes to what is still muddy.

---

## Routing

| Concern | Reference |
|---------|-----------|
| Global operating rules (git safety, never-fabricate, anti-sycophancy, tool discipline, IVP) | [`.agents/context/global-rules.md`](.agents/context/global-rules.md) |
| Context & cost management | [`.agents/context/context-management.md`](.agents/context/context-management.md) |
| Scrape registry (MANDATORY) | `{PROJECT ROOT}/registry/scrape-registry.md`; protocol: [`.agents/context/scrape-registry.md`](.agents/context/scrape-registry.md) |
| Skills index | [`.agents/context/skills-index.md`](.agents/context/skills-index.md) |
| Systems index (agents, formalization, literature, review) | [`.agents/context/systems-index.md`](.agents/context/systems-index.md) |
| Healing norms (ALWAYS-LOADED — read before any work) | [`.agents/context/healing-norms.md`](.agents/context/healing-norms.md) |
| Web box color system (accepted colors + usage conditions) | [`.agents/context/web-theme.md`](.agents/context/web-theme.md) |

---

## Lazy-Loading

This file: routing and core behavior only. Full details on demand from `.agents/context/`.
