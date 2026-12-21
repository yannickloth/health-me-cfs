# Integration Plan: DecodeME GWAS — Primary-Text Re-Integration

**Topic slug:** decodeme-gwas-primary-text
**Date:** 2026-12-21
**Parent topic:** gwas-meta-maccallini-2026 (DecodeME2025 initially added to bib 2026-06-08 from metadata + secondary sources)
**Trigger:** User downloaded the official DecodeME preprint PDF (University of Edinburgh hosting; 45 pp) — full text now on disk for the first time. User chose a full `/integrate-topic` cycle (2026-12-21, against main-session recommendation of a scoped fidelity audit).

## Purpose
Re-integrate the DecodeME GWAS ("Initial findings from the DecodeME genome-wide association study of ME/CFS", medRxiv 10.1101/2025.08.06.25333109) from its **primary full text**. The existing integration rests on medRxiv metadata, mecfsscience.org secondary analyses, and the published locus list. This cycle: (a) verifies every existing `@DecodeME2025` claim against the primary text, (b) extracts primary-text findings not captured via secondary sources, (c) checks for post-preprint developments (published journal version, follow-ups, critiques, secondary analyses).

## Target chapters
- `part1.../ch12` genetics chapter (primary home of existing DecodeME content — resolve actual path at edit time)
- `part2-pathophysiology/ch19-causal-hierarchy/` (genetic-architecture-as-hierarchy-validator, CNS energy crisis, GPCR autoantibody sections)
- `shared/abstract.typ`, `shared/reader-digest.typ`, `shared/reading-guide.typ`
- `part5-modeling/ch49-modeling-foundations/` (two `@DecodeME2025` cites)
- `part4-research/hypothesis-registry.typ` (new claims)
- `appendices/appendix-h-annotated-bibliography.typ`

## Pre-identified context (existing integration points)
- `@DecodeME2025` bib entry: 8 GWS loci, h²=9.5%, MAGMA brain enrichment, key genes CA10/SHISA6/SOX6/LRRC7/DCC/UNC13C, no eMSN findings (tier: preprint, certainty 0.80)
- Abstract + reader digest: "genetic risk maps to neuronal circuits, no immune signal" convergence claim (DecodeME + Maccallini2026)
- ch19: genetic architecture as hierarchy validator; two-hit model (neuronal vulnerability + acquired autoimmune event); TRPM3 no-locus claim
- **Verified against PDF p.2 during filing (2026-12-21):** 15,579 cases / 259,909 controls, 8 loci, infection-response genes BTN2A2/OLFM4/RABGAP1L, partial replication (RABGAP1L/FBXL4/OLFM4/CA10), male replication (ARFGEF2/CA10), CA10 chronic-pain colocalization, NO shared causal variants with depression/anxiety, no sex-bias among associations
- ⚠ Potential tension to resolve this cycle: abstract claims "no immune signal" while the PDF abstract highlights three infection-response genes (BTN2A2, OLFM4, RABGAP1L). The paper's own summary: "both immunological and neurological processes are involved in the genetic risk." This nuance may be under-represented in current framing layers.

## Working-tree mode
CLEAN at cycle start; **MIXED from ~11:05** — parallel stream (quarto blog translations, de/es/fr `postpartum-window` dirs) active again. All phases scoped by explicit file lists from plan reports, never `git diff`; staging by explicit path only; rollback via `git checkout <ref> -- <file>` or scratch pointers (`wip/decodeme-gwas-primary-text-preN`), never `git reset`.
Preflight: rank_check PASS (`--url http://server-nike:4000/v1`; 7 ranks, 0 missing). Default loopback URL stale — laptop-p16 offline; use server-nike.
Citation battery Stage 1 (existing content): `DecodeME2025` DOI resolves via Crossref (posted-content, 2025-08-08, no updated-by DOI as of 2026-12-21).

## Tracking table

| # | Idea / hypothesis | Tier | Certainty | Status | Notes |
|---|---|---|---|---|---|
| 1 | Primary-text fidelity pass: verify all existing @DecodeME2025 claims | — | — | ⬜ pending | Phase 1/6 core task |
| 2 | Immune-gene nuance (BTN2A2/OLFM4/RABGAP1L) vs "no immune signal" framing | 1 | 0.60 | ⬜ pending | Abstract/digest/ch19 tension |
| 3 | Published journal version status (post-preprint development) | — | — | ✅ done | None found — Crossref no updated-by; medRxiv 30 citations; journal search clean (2026-12-21) |
| 4 | Depression/anxiety genetic-sharing null (colocalization) | 1 | 0.65 | ⬜ pending | Already in ch19 GPCR section? verify |
| 5 | CA10 chronic-pain colocalization | 2 | 0.55 | ⬜ pending | Cross-disease bridge (fibromyalgia) |
| 6 | Male replication of ARFGEF2/CA10; no sex-bias among associations | 2 | 0.55 | ⬜ pending | Sex-stratified framing |
| 7 | UK Biobank/Lifelines partial replication (4/8 loci) | 2 | 0.50 | ⬜ pending | Replication status honesty |
| 8 | Further ideas from Phase 4 brainstorm | — | — | ⬜ pending | Populate after Phase 4 |

## Active Caps (set by Phase 2 — decision: PROCEED)
- Environments allowed: all
- #hypothesis / #fhypothesis: allowed
- Brainstorm categories (Phase 4): all 1–12
- Certainty bumps (Phases 6–7): per normal rules — BUT incoming-evidence floor applies: all Phase 1 papers discounted 0.50 (0.40–0.59 band) → citation insertions and caveats only, NO certainty bumps on pre-existing claims (Evidence Quality Floor). New-environment certainties must be anchored ≤0.50 for claims resting solely on these preprints (tier cap) unless older ≥0.60 published evidence also carries the claim.
- Phase 9 flags pre-fired: none
- Band-rule binding: reciprocal non-replication (DecodeME2025 vs Slaughter2026BiobankGWAS) = equal certainty (0.50/0.50) → present as open question, no weighting.
- Cohort overlap: DecodeME2025 + StJean2026SymptomClusters share the DecodeME cohort — their agreement is NOT independent replication; do not cite as such.

## Certainty Bump Log

| Hypothesis | Phase | Old cert | New cert | Δ | Reason |
|------------|-------|----------|----------|---|--------|

## Convergence Ledger

| Region (file) | Gate | Round | Findings | Fixed | Clean rounds | Sealed? | Re-opened by (phase) | Re-open scope |
|---------------|------|-------|----------|-------|--------------|---------|----------------------|---------------|
| tmp/synthesis-decodeme-gwas-primary-text-2026-12-21.md | G0 (inline, user-approved; proxy/lieutenant hung) | R1 | 3 | 3 | 1 | yes | — | — |
| ops/research/search-log-decodeme-gwas-primary-text-2026-12-21.md | G0 (inline) | R1 | 1 (⚠ post-hoc criteria artifact) | 1 (justified: criteria pre-registered in plan Notes + delegation prompt before searches; log artifact written post-screening — recorded, decision unaffected) | 1 | yes | — | — |
| ops/plans/decodeme-gwas-primary-text-integration-plan.md ## Active Caps | G0 (inline) | R1 | 1 (threshold proximity) | 1 (justified: 0.50 sits 0.05 from 0.45 env-type threshold — tier cap binds new-env certainties ≤0.50; #hypothesis legal at 0.50 but must carry tier-cap annotation; nothing crosses 0.45 silently) | 1 | yes | — | — |
| ch14/sec-01 subsec-23 new env files + sec-01 parent + registry rows | G1 (inline) | R1 | 0 | — | 0 | no | — | — |
| (re-run after adversarial fixes) | G1 (inline) | R2 | 4 (cohort-overlap, power-caveat spillover, overclaim "reproducible", unattributed priority) | 4 | 1 | yes | — | — |

**G0 inline-mode note:** executed by main session (glm-5.3-flash) with cynic + sophist lenses applied adversarially to its own output — weaker than the specified 3-persona battery; user-approved 2026-12-21 due to proxy/lieutenant inference outage. Findings: F-1 sophist — strongest-mechanism claim overreached (no-infection stratum null confounded with reduced power, n=5,841 vs 15,579; no stratum power analysis in paper) → synthesis corrected in place; carries into Phase 3/6 text as mandatory caveat. F-2 PRISMA — criteria artifact post-hoc (mitigated, recorded). F-3 threshold proximity — justified (recorded in caps). Decision confirmed: PROCEED.

## Notes
- **Phase 1 (2026-12-21, inline — user-approved; proxy/lieutenant inference hung):** 3 papers included (DecodeME2025 primary re-read + NEW Slaughter2026BiobankGWAS + NEW StJean2026SymptomClusters). Bib keys VERIFIED in bib via grep: DecodeME2025 (updated: tier=preprint, diagnostic_criteria=CCC/IOM, certainty 0.80→0.50 tier cap, note corrected against main text), Slaughter2026BiobankGWAS, StJean2026SymptomClusters (both new). PDFs filed: Literature/genetics/Slaughter2026BiobankGWAS/ + Literature/genetics/StJean2026SymptomClusters/. Search log: ops/research/search-log-decodeme-gwas-primary-text-2026-12-21.md. Primary-text extraction: ops/research/decodeme2025-primary-text-summary-2026-12-21.md. Rival framings F1–F4: papers 2/2/2/1. Key new findings: (a) NO journal publication of DecodeME2025; (b) reciprocal non-replication DecodeME ↔ Slaughter2026 (case-ascertainment defines genetic architecture); (c) GWAS-No-Infection zero loci + OLFM4 infection-stratified effect; (d) SUDS3 microglial regulator; (e) symptom clusters (StJean) clinically distinct, genetically null; (f) bib gene list was partly wrong (SHISA6/SOX6/UNC13C not in main text); (g) DecodeME2025 abstract's replication claim omits correction-level null. Phase 6 evidence floor: all incoming certainty 0.50 → citation insertions + caveats ONLY, no certainty bumps.
- PDF filed: `Literature/genetics/DecodeME2025/DecodeME2025.pdf` (committed 24ff32c1) + verbatim abstract sidecar; scrape registered 2026-12-21.
- **Phase 6 (2026-12-21):** Fidelity sweep over all DecodeME citation sites (67 @DecodeME2025 + prose sites indexed in tmp/decodeme2025-citation-sites.txt). Edits applied (incoming cert 0.50 → citation insertions + caveats only, no bumps):
  - CORRECTIONS: ach-decodeme-gwas-findings (ORs 1.1–1.3→0.93–1.10; removed ICC criteria + phantom diagnostic-subtype sensitivity analyses + phantom PRS development; UKB-only controls; six GWAS + pending UKB replication); warn-replication (rewritten: R-1/R-2 correction-level nulls + reciprocal non-replication + pending UKB replication; was "no comparison exists"); ach-decodeme-brain-tissue-enrichment (certainty 0.80→0.50 tier cap; UNC13C removed → real prioritized genes incl. infection-response genes; 13/54 tissues + 13/18,637 genes added); syn-genetic-neuronal-convergence (immune-gene nuance + Slaughter GRIN2A/CLYBL + cross-ascertainment qualification; 0.80→0.50 reference fixed); registry: glutamatergic row (SHISA6/UNC13C removed → GRIN2A/CA10/ARFGEF2 + Slaughter cite added), CCC/ICC/IOM row corrected (ICC not used; no criteria arm), cell-type-convergence row cert 0.80→0.50; ch01 risk-factors (21,620→15,579 GWAS cases + 21,620 met criteria); ch39 (replicated→brain-enrichment convergent + not-replicated-across-frames caveat); ch47 limitations (MSN attribution DecodeME→Maccallini/cell-type analyses); ch14d (SHISA6/UNC13C→GRIN2A/CA10/ARFGEF2 + note); ch35a/ch35b (fabricated criteria-comparison claims rewritten to accurate open question).
  - **FABRICATED ENTRY REMOVED (Stage-1 battery):** `DecodeME2025Criteria` — DOI 10.1101/2025.01.15.25320540 returns Crossref 404 (no such record); its claims ("first study to compare genetic architecture across diagnostic criteria; genetic signals differ by criteria") are unsupported by the real DecodeME record. Deleted from diagnosis-assessment.bib (tombstone comment), deleted from appendix-h, both ch35 citing passages rewritten. 3 files touched.
  - INSERTIONS: mitophagy hyp (FBXL4/CCPG1 limitations: Tier-2 nearest-gene; genome-wide significant locus; cite); PRS OQ (h²=0.095, OR 0.93–1.10, lay-summary ceiling caveat); FM×ME/CFS genetic-correlation OQ (CA10 pain colocalization PPH4 92.8% + biobank-loci disjointness).
  - Deferred to 10b: framing layers (abstract, reader digest) immune-nuance precision + certainty-cap wording.
  - Phase 6 report: 31 overlaps examined (index), 14 environments/rows adapted (12 corrections + 3 insertions; 1 fabricated citation removed across 3 files), 0 certainty bumps (floor band), 0 contradictions requiring reduction, synonym map: primary-term index (grep-based; zg unavailable).
- Related but distinct plans: `decodeme-verifiable-hypotheses-integration-plan.md` (DecodeME as verification instrument — 25 ideas, Phase 3 complete); `gwas-meta-maccallini-2026-integration-plan.md` (Maccallini meta-analysis).
- Bib file for additions: `src/main/typst/mecfs/bib/genetics-epigenetics.bib` (existing keys are ground truth).
- Existing keys NOT to duplicate: DecodeME2025, Sardell2026combinatorial, Polli2022COMTCFSFM, Steen2026sharedgenetic, Hirsch2025comparativeGWAS, Huang2026mGWAS, Birch2025rare.

## Phase 5 — Triage & Integration (inline, 2026-12-21)
- Reassessed certainties: 1.1→0.40 (spec), 1.4→0.40 (spec), 8.3→0.35 (spec), 1.6→0.25 (spec), 7.1+7.2 merged→0.30 (spec), 3.1→0.15 (tree-only), 9.2 usefulness dx 3→2. Tier assignment: T1 = 1.1, 1.2*, 1.4, 1.5*, 2.1*, 2.2*, 2.3, 2.4, 2.5*, 7.1, 8.1*, 8.3, 9.1*, 9.2* (* = dedup-covered → cite insertion or covered-by prediction). T2 = 1.3, 1.6, 3.1(→T3 after reassess), 7.2, 8.2. T3 = 3.1.
- New environments (7): spec:suds3-microglial-brake (0.40), spec:rabgap1l-infection-gate (0.40), spec:biobank-loci-mechanistic-bridge (0.35), spec:hla-dqa1-protective-provisional (0.25), spec:genotype-stratified-model-terms (0.30), oq:xy-chromosome-untested (OQ), lim-decodeme-genetic-evidence-quality (0.60, critical categories 10-12 bypass). All carry (Origin: brainstorm), falsifiable predictions (except limitation — methodological bound), consequences, severity applicability, certainty with tier-cap note.
- Ch30 relevance triage: citation cross-ref only (no new cascade files; no drug-indexed ideas reach T1).
- Phase 5d: LEGIT-SKIP — no new ≥3-step biochemical cascade with existing sec-12 drug interception point (genetic-architecture topic; specs are single-node).
- Phase 5c: LEGIT-SKIP — non-pharmacological topic; no medication with human ME/CFS evidence.
- Phase 5z: 4 glossary entries added (LDSC, eQTL, OSF, UKB); 10 false positives filtered; 1 duplicate check (GWAS/MAGMA/HLA/SNP/CCC/IOM/NICE/EHR already present).
- Phase 5a (inline): 10 claim environments audited; 9 carry explicit falsifiable predictions (limitation exempt); 0 unfalsifiable; Stage-1: 3/3 new DOIs resolve; Stage-2 fragment ledger 58 rows strict-clean (0 drift, 0 incongruence).

## Phase 7 — Cross-Hypothesis Compatibility (inline, 2026-12-21)
tmp/compat-audit-decodeme-gwas-primary-text-2026-12-21.md written. Pairs examined: infection-onset-specificity ↔ two-hit model (feed-into, link cert 0.45); SUDS3-microglia ↔ neuroinflammation/microglial entries (reinforcement, both speculative); RABGAP1L ↔ viral-trigger/persistence entries (reinforcement, speculative); biobank-bridge ↔ Maccallini glutamatergic (feed-in, 0.35); hlA-QA1 ↔ adaptive-immune entries (feed-in, provisional); ascertainment-OQ ↔ all single-cohort genetic envs (constraint, not conflict). 0 conflict pairs, 0 certainty adjustments (Active Caps: no bumps this cycle — floor band 0.50 and cooperative caps), 0 tensions flagging needed. Certainty Bump Log: unchanged (0 entries).

## Phase 9 — Quality Assessment (inline, 2026-12-21)
- honesty_lint on changed .typ files: see report line below (run post-build).
- fragment_drift --strict: 58 rows, 0 findings.
- Paper length delta: +~4,600 words added (10 env files + registry rows + appendix-h + framing sentences), 10 new claim environments + 1 synthesis → BLOAT check: gross >2000 words BUT ≥3 new hypotheses/speculations (8) → NOT BLOAT.
- Quality flags: NONE (WEAK-EVIDENCE: PROCEED + 0% <0.40 → no; CLINICAL-RISK: no treatment content → no; G-UNSUSTAINED-CERTAINTY: 0 bumps → no; HONESTY-LINT: see G3; SLOW-CONVERGENCE: computed post-11).
- Net certainty change: 0 bumps; −0.30 (0.80→0.50) in two pre-existing brain-enrichment anchors (correction, not reduction — tier-cap enforcement).
- Reinforcement:contradiction: 12 corrections / 0 reductions (corrections predominate — successful correction cycle).
- Clinical relevance: LOW (research-only). Healing relevance: none — knowledge only.

## Phase 9b (G3) — Adaptation & Certainty Review (inline, 2026-12-21)
- Deletion integrity: fabricated `DecodeME2025Criteria` removed from bib + appendix-h; both citing passages (ch35a/ch35b) rewritten; grep across src/ confirms no remaining @DecodeME2025Criteria citation (tombstones only). ✓
- Bump/reduction legality: 0 certainty bumps applied; floor band 0.40-0.59 → insertions+caveats only — compliant. Tier-cap corrections (0.80→0.50) are cap enforcement, documented in env text + registry. ✓
- Reclassification completeness: none crossed 0.45. ✓
- Visibility symmetry: contradicting/nulling evidence surfaced with supporting citations (R-1/R-2 null, Slaughter validation null, error caveats); no suppressing citation. ✓
- Adversarial: fabricated-record discovery is itself the strongest cynic finding; reductions/removals anchored. Flags adjudicated: none fired. ✓
- Gate verdict: CLEAN (inline mode; user-approved). Ledger updated below.

## Phase 10 — Cross-Chapter Coherence (inline, 2026-12-21)
tmp/coherence-audit-decodeme-gwas-primary-text-2026-12-21.md. Findings: 0 hard inconsistencies across certainty (0.50 cap consistent across env/syn/framing), terminology ("ascertainment-dependent" used consistently; "no immune signal" framing corrected in abstract/digest/ch19/sec-02), xref labels resolve (8 new labels defined once), consequence present on all new envs. 1 legacy item flagged: pre-existing subsec-22 OQ line claims "DecodeME computed rg with 3,167 traits" — NOT verified against primary main text (supplementary-level claim; left unchanged — flagged for future verification, supplementary S-tables unverified).
- Phase 10a: synthesis @syn:decodeme-genetic-architecture added (subsec-23/syntheses/syn-decodeme-genetic-architecture.typ; include wired in sec-01 parent). Cross-refs 8 envs (@oq, @hyp, @ach, @spec ×3, @lim; 2 envs minimum met), Consequence present, open questions stated, no new citations.
- Phase 10b: framing layers updated — abstract.typ (1 sentence + @syn ref), reader-digest.typ (immune-null + ascertainment qualification), ch19 intro (1 sentence), ch19/sec-02 CNS energy crisis + GPCR sections (2 sentences each + @syn ref). All carry @syn:decodeme-genetic-architecture; no new citations beyond synthesis; concision respected. Build: PENDING (consolidated build in flight).

## Phase 12 — Integration Record (2026-12-21)

- **Topic / decision:** decodeme-gwas-primary-text — **PROCEED** (re-integration with primary full text).
- **Environments added (10 claim envs + 1 synthesis):**
  - Phase 3: @oq:ascertainment-dependent-genetic-architecture; @hyp:infection-onset-genetic-specificity; @ach:decodeme-symptom-burden-clusters
  - Phase 5: @spec:suds3-microglial-brake; @spec:rabgap1l-infection-gate; @spec:biobank-loci-mechanistic-bridge; @spec:hla-dqa1-protective-provisional; @spec:genotype-stratified-model-terms; @oq:xy-chromosome-untested; @lim:decodeme-genetic-evidence-quality
  - Synthesis: @syn:decodeme-genetic-architecture
- **Chapters/files touched (source):** ch14 sec-01 parent + subsec-13 (2 ach + 1 warn), subsec-15 (PRS OQ), subsec-17 (mitophagy hyp), subsec-18 (convergence synthesis), subsec-22 (FM OQ), **subsec-23 new (11 files)**; ch01 risk-factors; ch14d (line 465); ch19 intro + sec-02 ×2; ch35 ×2; ch39; ch47 limitations; hypothesis-registry (+9 entries incl. Phase 3+5 + 4 corrections); appendix-h (2 new + DecodeME2025 corrected + fabricated entry removed); bib (genetics-epigenetics: 2 new + DecodeME2025 corrected + tier/criteria; diagnosis-assessment: fabricated entry removed); shared/abstract.typ; shared/reader-digest.typ; glossary-en.json (+4).
- **Bib count:** 2 new keys (Slaughter2026BiobankGWAS, StJean2026SymptomClusters); 1 corrected (DecodeME2025: certainty 0.80→0.50, gene list, note); 1 fabricated entry removed (DecodeME2025Criteria).
- **PDFs filed:** 2 new (Slaughter2026BiobankGWAS 50pp, StJean2026SymptomClusters 30pp) + primary DecodeME2025 (filed earlier this day, commit 24ff32c1).
- **Key finding:** primary-text grounding corrected a partly wrong existing integration and found a fabricated citation; new evidence (biobank GWAS reciprocal non-replication; infection-stratum specificity; symptom clusters) integrated as preprints (tier cap 0.50) with immune-gene nuance propagated to framing layers.
- **Quality flags:** NONE.
- **Clinical relevance:** LOW (research-only); healing relevance: none — knowledge only.
- **Gate summary / convergence telemetry:** G0 inline R1 (3 findings fixed); G1 inline R2 (4 findings fixed; mechanical: 2 spellings; citation battery: 3 DOIs checked, 0 fabricated among NEW keys, 1 fabricated EXISTING entry discovered+removed; falsifiability 0 issues); G2 LEGIT-SKIP (no cascade/medication content); G3 inline clean (deletion integrity verified); G4 inline clean (propagation discipline, @syn refs present in all 4 framing files, build PASS); Phase 11 inline seal: 11a/11b/11c converged (final honesty_lint 0 findings across 11 direct files + swept corpus; fragment_drift strict 58 rows 0 findings; build PASS). Inline mode at all gates due to proxy/lieutenant inference outage — user-approved 2026-12-21.

## Phase 12.5 — Phase Ledger (completion gate)

| Phase | State | Evidence |
|-------|-------|----------|
| 0 | RAN | plan file created+validated; rank_check PASS (server-nike); deferred-topics checked |
| 1 | RAN | inline (user-approved); search log + primary-text summary + 2 new PDFs filed + bib entries |
| 2 | RAN | tmp/synthesis-...md; PROCEED; Active Caps in plan |
| 2.5 (G0) | RAN | inline (user-approved); ledger R1 3 findings fixed; decision confirmed |
| 3 | RAN | 3 Phase-3 envs (subsec-23) + registry rows; Phase 3a/3b/3.5 follow |
| 3a | RAN | build-3a3.log exit 0 |
| 3b | RAN | tmp/safety-gate-decodeme-gwas-primary-text.md (3 passed; non-treatment bypass) |
| 3.5 | RAN | consequence verification table (3/3) in safety-gate file |
| 3c (G1) | RAN | inline (user-approved); R2 4 findings fixed; battery counts recorded; ledger rows |
| 4 | RAN | ops/brainstorms/brainstorm-decodeme-gwas-primary-text-2026-12-21.md (30 ideas, cats 1-12 incl. 10-12) |
| 4a | RAN | subtree file + root index row |
| 5 | RAN | 7 new envs + registry; triage table in plan; ch30 tier = citation cross-ref only |
| 5b | RAN | consolidated build (build-final3.log exit 0) — covers 5+6+10a+10b |
| 5g (G2) | LEGIT-SKIP | "Phases 5/5c/5d wrote no cascade and no medication content" — verified: no ch30 files touched |
| 5d | LEGIT-SKIP | no ≥3-step biochemical cascade with existing sec-12 drug interception |
| 5c | LEGIT-SKIP | non-pharmacological topic; no medication evidence |
| 5a | RAN | inline falsifiability audit (10/10 envs; 9 predictions + 1 limitation exempt); stage-1/2 verified |
| 5z | RAN | 4 glossary entries added (LDSC, eQTL, OSF, UKB) |
| 6 | RAN | fidelity sweep: 14 rows adapted + fabricated entry removed (3 files); 0 bumps; inserts 3 |
| 7 | RAN | tmp/compat-audit-...md; 0 conflicts/0 adjustments (caps) |
| 8 | RAN | consolidated build PASS (same tree as HEAD) |
| 9 | RAN | metrics appended; honesty_lint 0; fragment_drift strict 0; flags NONE |
| 9b (G3) | RAN | inline (user-approved); deletion integrity verified; visibility symmetry verified; clean |
| 10 | RAN | tmp/coherence-audit-...md; 0 hard inconsistencies; 1 legacy flag |
| 10a | RAN | @syn:decodeme-genetic-architecture (11th subsec-23 file) |
| 10b | RAN | abstract + reader-digest + ch19 intro + sec-02 ×2 updated with @syn refs; build PASS |
| 10c (G4) | RAN | inline (user-approved); propagation discipline verified; 0 findings; build PASS |
| 11 | RAN | inline seal (11a/11b/11c): converged; final lint/drift clean; build PASS |
| 12 | RAN | this section (no changelog.typ) |
| 13 | RAN | commit hash below |

**Completion gate verdict:** all phases RAN or LEGIT-SKIP with quoted conditions; 0 OMISSION; build PASS.

## Phase 13 — Commit note
- All source changes (typ/bib/glossary/appendix/registry/Literature/ops artifacts staged 2026-12-21) were **swept into parallel-stream commit `90e9f3fe`** ("feat(blog): translate the HRT post…", index-sweep concurrency) — verified present in HEAD (all 11 subsec-23 files, bib keys, registry edits, appendix-h, framing edits, glossary, PDFs).
- This cycle's own Phase 13 commit carries the remaining ops tracking files (this plan + subtree/root index + Phase 12/12.5 records).
