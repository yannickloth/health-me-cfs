# Pathway-to-Drug Trace: WASF3 Brain Metabolism
# Hypothesis: WASF3 (ER-stress-inducible) localizes to MAMs, disrupts Complex IV, and via p38→IEX1 degrades ATPIF1 → reduced OXPHOS + glycolytic shift + hypometabolic state → impaired learning / brain fog.
# Cascades certainty: 0.35 (brain arm — mouse-only, single lab). Muscle arm 0.35 (existing @sec:wasf3-cascade).
# ch30 (ch25) Category: sec-02 mitochondrial — partial overlap with existing subsec-01-wasf3-mediated-supercomplex-disruption (Steps D1–D3, muscle-side).
# Date: 2026-11-21

## GATE DECISION (ch30 quality gate)
The WASF3-SPECIFIC node (p38 MAPK → IEX1 → ATPIF1 degradation) has **no approved or in-use drug** for ME/CFS — p38 inhibitors, IEX1 inhibitors and ATPIF1 modulators are research-stage only. The only current ME/CFS discriminator reachable on this branch is the **general production-vs-delivery pair** (Complex-IV support: idebenone/CoQ10  vs  perfusion support: midodrine/fludrocortisone), which is **already framed** in `oq:brain-hypometabolism-primary-vs-secondary` (ch07 sec-27) and the energy-triage model (ch25 sec-08). Per the Phase 5d quality gate ("if every identified intercepting drug has specificity ≤ 0.30 for the targeted ME/CFS mechanism → document in ops/ only; do NOT create ch30 files") **and** the anti-force/duplicate-cascade rule, this branch is **ops-only: NO ch25 cascade file is created.** The branch's differential value today is *research direction* (it names the ATPIF1/p38 node and the MAM as measurable, potentially-future druggable targets), not a new treatment discriminator.

## Cascade Branch (condensed for chapter-level cross-reference; no ch25 file written)
- Step B1: Upstream ER stress (PERK) induces WASF3; WASF3 localizes to MAMs (ATAD3-positive fraction).
- Step B2: MAM-localized WASF3 disrupts Complex IV (CIII2+IV) → reduced OXPHOS (MTCO1/COX) + glycolytic shift → hypometabolic state.
- Step B3: WASF3 → p38 MAPK → IEX1 → ATPIF1 degradation → reduced synaptic transmission.
- Step B4: Brain energy deficit → impaired associative learning / brain fog.

## Per-node drug mapping
| Step | Node | Candidate intercept | Drug cert (ME/CFS, targeted mech) | Specificity | Cumulative cert | Chapter file? |
|------|------|--------------------|-----------------------------------|-------------|-----------------|---------------|
| B1 | ER stress → WASF3 induction | TUDCA / 4-phenylbutyrate (general ER-stress chaperones); p38 inhibitors (research) | 0.20 (general probe, no WASF3-specific ME/CFS data) | ≤0.30 | 0.35×0.20×0.30 ≈ 0.02 | NO (pruned — below 0.05) |
| B2 | Complex IV / OXPHOS (production) | Idebenone / CoQ10 (Complex IV support); ketone/MCT bypass | 0.25 (production-vs-delivery is general, not WASF3-specific) | ≤0.30 | ≈ 0.03 | NO (pruned — general discriminator, already in paper) |
| B2′ | (perfusion, the delivery branch) | Midodrine / fludrocortisone | 0.30 (CBF reduction documented @VanCampenEtAl2020) | ≤0.30 for WASF3 production specifically | ≈ 0.03 | NO (already in @oq:brain-hypometabolism-primary-vs-secondary) |
| B3 | p38 → IEX1 → ATPIF1 | **None in use** (p38/IEX1/ATPIF1 inhibitors are research-stage) | 0.10 (hypothetical, no compound) | n/a | ≈ 0.01 | NO (no drug) |
| B4 | Brain energy → cognition | Cognitive pacing (non-drug); the above | — | — | — | NO |

## Differential predictions (only the general pair has current discriminating value)
| Drug→node pair | If works | If fails | Inference cert | Off-target confounds | WASF3-specific? |
|---------------|----------|----------|----------------|----------------------|-----------------|
| Complex-IV support (idebenone/CoQ10) vs perfusion support (midodrine) | CoQ10/idebenone helps, midodrine does not → PRODUCTION bottleneck (WASF3/Complex IV arm rate-limiting) | midodrine helps, CoQ10 does not → DELIVERY bottleneck (WASF3 arm not rate-limiting) | 0.25–0.30 | CoQ10 also supports Complex I/II; midodrine also affects BP/HR and global perfusion; both pleiotropic | NO — this is the general production-vs-delivery discriminator, not WASF3-specific |
| p38/ATPIF1-targeted agent (future) | Helps only in ATPIF1-low/WASF3-high subgroup → p38→IEX1→ATPIF1 node rate-limiting | No subgroup-specific effect → node not rate-limiting | 0.10 | No current compound; hypothetical | YES, but no drug exists |

## Discriminating probes
- Current: production-vs-delivery (idebenone/CoQ10 vs midodrine/fludrocortisone) — already in `oq:brain-hypometabolism-primary-vs-secondary`; not WASF3-specific.
- Future: ATPIF1/p38-targeted agent, subgroup-stratified — no compound in use; a named future probe.
- **No WASF3-SPECIFIC clean discriminator exists today.**

## Pruned branches
- B1 (ER-stress chaperones): cumulative ≈ 0.02 < 0.05 — pruned (general probe, no WASF3-specific effect).
- B3 (p38/IEX1/ATPIF1): cumulative ≈ 0.01 — pruned (no drug).
- B2/B2′ (production-vs-delivery): not pruned on math alone but **not written to ch25** because the discriminator already exists in the paper (duplicate-cascade rule).

## Ch25 action
NONE (ops-only). The existing muscle-side cascade `sec-02-mitochondrial-hypotheses/subsec-01-wasf3-mediated-supercomplex-disruption` (Steps D1–D3) is left unchanged. The brain extension is cross-referenced from `@spec:wasf3-mam-brain-energy` and this trace. If a future drug reaches the p38/IEX1/ATPIF1 node with ME/CFS data ≥ 0.40, re-run Phase 5d to add the brain branch to ch25 subsec-01.
