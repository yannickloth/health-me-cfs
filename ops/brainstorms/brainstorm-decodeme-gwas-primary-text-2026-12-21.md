# Brainstorm: DecodeME Primary-Text Re-Integration (decodeme-gwas-primary-text)

**Date:** 2026-12-21 | **Executor:** main session inline (user-approved; proxy/lieutenant inference hung)
**Inputs:** Phase 1 primary-text extractions (DecodeME2025, Slaughter2026BiobankGWAS, StJean2026SymptomClusters), Phase 2 synthesis + G0, Phase 3 environments (subsec-23).
**Note:** brainstorm-origin ideas carry the `(Origin: brainstorm)` tag if integrated. All ideas below provisional certainty (reassessed in Phase 5).

## Constructive ideas

### Category 1 — Novel hypotheses

| ID | Idea | Mechanism | Evidence link | Prelim cert | Falsifiable prediction | Consequence |
|----|------|-----------|---------------|-------------|------------------------|-------------|
| 1.1 | **SUDS3 microglial-brake loss** | SUDS3 (chr12q24.23, colocalised with ME/CFS risk in 22 GTEx tissues) encodes a negative regulator of microglial inflammation; risk allele concordant with SUDS3 expression → weakened brake → microglial over-activation | @DecodeME2025 (p.18) | 0.40 | iPSC-microglia carrying SUDS3 risk allele show differential inflammatory response; SUDS3-risk carriers show higher neuroinflammatory markers | If true, the first ME/CFS genetic locus pointing at microglial regulation — a druggable, testable neuroimmune node |
| 1.2 | **FBXL4 mitophagy-mtDNA axis (common-variant arm)** | FBXL4 (chr6q16.1 Tier-2 gene): Mendelian FBXL4 mutations cause increased mitophagy + mtDNA depletion; common ME/CFS risk allele may subtly tip mitophagy balance | @DecodeME2025 (p.18) + existing hyp:genetic-mitophagy-vulnerability | 0.35 | Risk-allele carriers show altered mitophagy flux/mtDNA copy number in PBMCs or fibroblasts; mitophagy-inducer response differs by genotype | Connects the mitophagy hypothesis to a genome-wide significant locus for the first time (Tier-2, functional untested) |
| 1.3 | **BTN2A2 / Vγ9Vδ2 T-cell surveillance** | Butyrophilin complex (BTN2A2/BTN3A1-3) lets Vγ9Vδ2 T cells distinguish self/non-self phosphoantigens; risk allele may impair T-cell responses (Btn2a2-KO precedent) | @DecodeME2025 (p.18) | 0.30 | Vγ9Vδ2 T-cell expansion/effector response differs by BTN2A2 genotype in ME/CFS cases; risk allele associates with impaired responses to intracellular infection | A genetic route to the immune-infective trigger overlap — currently the most speculative of the immune-gene hypotheses |
| 1.4 | **RABGAP1L infection-susceptibility gate** | Risk allele ↓RABGAP1L expression (24/50 tissues); RABGAP1L promotes bacterial expulsion (S. pyogenes) and limits viral replication → impaired early pathogen clearance → higher infection-triggered ME/CFS risk | @DecodeME2025 (p.16) | 0.40 | RABGAP1L-knockdown cells show increased viral/bacterial load; risk carriers show altered acute-infection response in prospective cohorts (e.g., EBV/glandular fever follow-up) | Frames genetics as affecting who fails to clear an infection — matches the 63% infection-onset share |
| 1.5 | **Trigger-susceptibility vs disease-susceptibility split** | The infection-response loci (BTN2A2, RABGAP1L, OLFM4, ZNFX1, TRIM38) may govern susceptibility to infection-precipitated disease rather than ME/CFS generally; predicts genotype × infection-onset interaction for these loci but not CA10/ARFGEF2 | @DecodeME2025 (p.13–14, p.22), @Slaughter2026BiobankGWAS | 0.35 | Formal variant × onset-type interaction test significant for infection-response loci and null for CA10/ARFGEF2 | If true, infection-triggered and non-triggered ME/CFS have different genetic handles — directly changes trial stratification |
| 1.6 | **HLA-DQA1\*05:01 protective class II signal** | HLA class II allele p=1.4×10⁻¹⁰ protective (21.7% cases vs 23.2% controls); authors' LD-partner anomaly leaves it unverified | @DecodeME2025 (p.19) | 0.25 | Joint case+control HLA imputation confirms or dismisses the association; confirmation would make it the first adaptive-immune genetic anchor | Provisional only — if confirmed, shifts adaptive immunity from epiphenomenon to risk factor |

### Category 2 — Research directions

| ID | Idea | Rationale | Prelim cert | Falsifiable prediction | Consequence |
|----|------|-----------|-------------|------------------------|-------------|
| 2.1 | **Dual-phenotyping validation study** | Operationalizes the ascertainment OQ: phenotype one subsample under both CCC/IOM+PEM and multi-evidence biobank schemes, genotype once, test whether architectures stay disjoint | 0.50 | Ascertainment-determinism predicts disjointness within the same individuals; chance predicts overlap at equalised n | Settles whether "ME/CFS genetics" is one or several subjects (data partially exist: DecodeME recontact consent + UKB) |
| 2.2 | **Formal infection × locus interaction test at OLFM4** | The paper reports strata side-by-side but no interaction test; directly testable from public summary statistics (OSF) | 0.55 | Interaction p<0.05; null interaction refutes the infection-specificity hypothesis | Cheap, immediate reanalysis of existing public data |
| 2.3 | **X/Y chromosome analysis** | Untested by DecodeME; female bias (84.5% cohort) unexplained; explicit paper gap | 0.50 | X-chromosome GWAS identifies sex-chromosome signal; null narrows female-predominance to non-genetic or non-common-variant explanations | Answers the question the paper itself poses |
| 2.4 | **Ascertainment-harmonised meta-analysis** | Reconcile DecodeME + Maccallini2026 + Slaughter2026 with explicit ascertainment strata; test definition-specific vs shared loci | 0.45 | Shared loci survive harmonisation; null harmonisation supports ascertainment-dependence | Turns three apparently conflicting GWAS into one analysis frame |
| 2.5 | **Await UKB-targeted DecodeME replication** | Promised "in due course" (DecodeME2025 p.14); criteria-defined cases inside UKB that failed R-2 — the natural ascertainment test | 0.50 (recorded, not newly funded) | ≥4/8 loci replicate → ascertainment supported; <4 → ascertainment weakened | Free evidence stream already promised by the authors |

### Category 3 — Drug/medication ideas (screened — none reaches Tier 1)

| ID | Idea | Rationale | Prelim cert | Falsifiable prediction | Consequence |
|----|------|-----------|-------------|------------------------|-------------|
| 3.1 | **CSE1L/TNF-α trafficking modulation** (ARFGEF2/CSE1L locus) | Small-molecule CSE1L inhibitor ↓SP1 nuclear translocation in macrophages → ↓TNF-α; ARFGEF2 releases TNF-α receptor in exosome-like vesicles @DecodeME2025 (p.18) | 0.20 | Target validation first: CSE1L inhibition lowers TNF-α in ME/CFS-relevant myeloid cells; no efficacy claim without trials | Research-stage only; NOT clinical advice; no ME/CFS trial exists; off-target burden high (CSE1L is nuclear-export machinery) |

### Categories 4–6 — Supplement / non-pharmacological / combination ideas
**None proposed.** Genetic-architecture topic: no intervention rationale arises from common-variant associations at OR 1.08–1.15; any supplement or protocol claim would be unanchored. (Explicit record for Phase 5 triage: zero ideas in cats 4–6.)

### Category 7 — Mathematical model extensions

| ID | Idea | Rationale | Prelim cert | Falsifiable prediction | Consequence |
|----|------|-----------|-------------|------------------------|-------------|
| 7.1 | **Genetic-risk parameters in Part V models** (SUDS3 microglial-brake term; FBXL4 mitophagy-rate term; CA10 pain/synaptic term) | Add genotype-modulated parameter arms to existing ODE/DAG models (mitophagy flux k; microglial activation threshold; nociceptive gain) | 0.35 | Simulation predicts carriers cross severity thresholds at lower inflammatory loads; empirically, genotype-stratified cohorts show the predicted shift | Makes Part V models genotype-stratifiable without new structure |
| 7.2 | **Ascertainment-aware prevalence/prior parameter** | Formally model the ascertainment frame as a hidden variable in the genetic-vulnerability prior | 0.30 | Dual-phenotyped data falsify a shared prior if architectures stay disjoint | Keeps formal models honest about which population their parameters describe |

### Category 8 — Cross-disease bridges

| ID | Idea | Rationale | Prelim cert | Falsifiable prediction | Consequence |
|----|------|-----------|-------------|------------------------|-------------|
| 8.1 | **CA10 → fibromyalgia/multisite-pain shared genetic axis** | CA10 colocalises with multisite chronic pain (PPH4 92.8%); fibromyalgia shares brain-enriched architecture; direct FM×CA10 correlation untested (existing oq:fm-mecfs-genetic-correlation-untested) | 0.45 | Colocalisation of DecodeME CA10 signal with FM GWAS summary stats (Kerrebijn2026); null = pain colocalisation is chronic-pain-general, not FM-specific | Positions CA10 as the one pain-anchored ME/CFS locus across comorbidities |
| 8.2 | **Long COVID FOXP4 non-sharing = genetic boundary** | LC's one GWAS locus (FOXP4) not shared with ME/CFS (p=0.59) @DecodeME2025 (p.22) | 0.40 | Larger LC GWAS adds shared loci → weakens boundary; absence of sharing across multiple LC GWAS supports distinct genetic architectures despite phenotype overlap | Constrains "LC = ME/CFS" claims to phenotypic overlap, not shared genetics |
| 8.3 | **GRIN2A/CLYBL/RORA: biobank loci bridge to glutamate + metabolism + circadian** | Slaughter loci include GRIN2A (NMDA receptor subunit — glutamatergic synapse theme of Maccallini2026), CLYBL (citramalyl-CoA lyase — B12/odd-chain metabolism), RORA (nuclear receptor, circadian/neuroinflammation), SBK1, ETV5, CSMD1, BICD1 @Slaughter2026BiobankGWAS | 0.35 | Pathway enrichment of the biobank loci overlaps glutamatergic-synaptic gene sets and mitochondrial metabolism; hypothesis testable by gene-set enrichment | If the biobank architecture also points at synapses (+ metabolism), the two disjoint locus sets may still converge on mechanisms — a crucial nuance to the reciprocal-non-replication story |

### Category 9 — Diagnostic/biomarker ideas

| ID | Idea | Rationale | Prelim cert | Falsifiable prediction | Consequence |
|----|------|-----------|-------------|------------------------|-------------|
| 9.1 | **PRS utility-ceiling analysis** | h²≈9.5%, ORs 1.08–1.15 (paper's lay summary: variants "cannot cleanly separate who is at risk") → compute formal AUC/PPV ceiling from summary stats and prevalence | 0.55 | Published ceiling calculation bounds predicted PRS AUC < ~0.60; any commercial PRS claim above that ceiling is falsified in advance | Protects patients from direct-to-consumer genetic-test overclaiming; computable now |
| 9.2 | **Genotype→mechanism→biomarker pathway map** | Map the 8+7 loci to measurable intermediates (RABGAP1L expression, FBXL4 mtDNA copy number, SUDS3 microglial mediators, CA10 synaptic peptides) for candidate biomarker panels | 0.35 | Candidate intermediate correlates with genotype in an independent cohort | Turns loci into a measurement agenda rather than diagnostic claims |

## Critical categories (MANDATORY)

### Category 10 — Reasons this mechanism may NOT be relevant to ME/CFS

| ID | Critique | Detail | Prelim cert | Falsifiable prediction |
|----|----------|--------|-------------|------------------------|
| 10.1 | **Common-variant genetics explains little at the individual level** | h²≈9.5%; per-allele ORs 1.08–1.15; cannot separate cases from controls (authors' own lay summary) — mechanism inference from such loci is weak | 0.60 | Any individual-level genetic test remains below clinical utility threshold (see 9.1) |
| 10.2 | **European-ancestry-only discovery (96.5% White)** | Generalizability to other ancestries unknown; MAF-differential effects could shift architectures | 0.55 | Non-European GWAS yields different loci or nulls |
| 10.3 | **Recruitment/selection bias** | Internet-based recruitment: 84.5% female (vs 79.4% English G93.3 cohort), fewer older patients; severity skew toward mild/moderate by NICE labels (though 13.2% severe/very severe included) | 0.50 | Registry-based replication shifts locus set |
| 10.4 | **Case-control array & batch differences** | Cases genotyped on UKB Axiom array vs UKB controls same array (mitigates), but array-type differences between DecodeME (Axiom) and other biobanks (different arrays) may contribute to non-replication | 0.40 | Harmonised genotyping of same individuals yields overlap |

### Category 11 — Null hypothesis assessment

| ID | Null assessment | What it would mean | Prelim cert |
|----|----------------|--------------------|-------------|
| 11.1 | **Genetic loci are real but not causal handles** | If no locus yields a mechanistic intervention, genetics remains a prior for mechanism discovery, not a diagnostic or therapeutic shortcut — "genetic foundation" ≠ actionable target | 0.50 |
| 11.2 | **If ascertainment-dependence is real, every single-cohort genetic model is frame-bound** | Part V models anchored on Maccallini2026/DecodeME loci would need explicit ascertainment scope; mixing cohorts in meta-analyses mixes architectures | 0.50 |

### Category 12 — Evidence quality concerns

| ID | Concern | Detail | Prelim cert |
|----|---------|--------|-------------|
| 12.1 | **All three papers are preprints** | No peer review; tier cap 0.50; DecodeME2025 has ~30 citations pre-publication (fast uptake without gatekeeping) | 0.60 |
| 12.2 | **Power confounds in strata and replication** | No-infection stratum n=5,841 vs 9,738 (40% fewer); Slaughter discovery n=1,268; replication cohorts smaller than discovery; null may be power, not biology (G0 F-1 binding) | 0.55 |
| 12.3 | **Tissue-level vs cell-type-level enrichment conflation** | DecodeME MAGMA is tissue-level (all brain); "no immune signal" claims in the document derive from cell-type studies (elsewhere) — DecodeME neither ran nor can run cell-type MAGMA in its main text | 0.60 |
| 12.4 | **Supplementary tables S1–S8 unverified** | OSF supplementary not fetched (confirmed gap in search-log Coverage Declaration); claim boundaries limited to main text | 0.50 |
| 12.5 | **Abstract reporting spin** | Abstract's "four loci associated at p<0.05" omits correction-level null; Table 4 vs text R-2 numbers inconsistent (15,251/1,878,066 vs 14,250/1,433,490) | 0.60 |

## Ranked summary (by preliminary certainty × usefulness)

| Rank | ID | Idea | Prelim cert | Notes |
|------|----|------|-------------|-------|
| 1 | 12.1–12.5 | Evidence-quality concerns | 0.50–0.60 | Critical category — always integrated as caveats/limitations regardless of tier |
| 2 | 10.1–10.4 | Relevance limits | 0.40–0.60 | Critical category — always integrated |
| 3 | 9.1 | PRS utility-ceiling analysis | 0.55 | Computable now |
| 4 | 2.2 | OLFM4 interaction test | 0.55 | Computable now |
| 5 | 2.1 | Dual-phenotyping study | 0.50 | Operationalizes OQ |
| 6 | 2.3 | X/Y analysis | 0.50 | Paper's own gap |
| 7 | 2.5 | Pending UKB replication | 0.50 | Free evidence stream |
| 8 | 2.4 | Ascertainment-harmonised meta-analysis | 0.45 | Research direction |
| 9 | 8.1 | CA10–FM pain axis | 0.45 | Cross-disease bridge |
| 10 | 1.1 | SUDS3 microglial brake | 0.40 | Mechanistic |
| 11 | 1.4 | RABGAP1L infection gate | 0.40 | Mechanistic |
| 12 | 8.2 | FOXP4 null boundary | 0.40 | Boundary constraint |
| 13 | 1.5, 1.2, 7.1, 8.3, 9.2 | Various | 0.30–0.35 | Speculative / model-extensions |
| 14 | 1.3, 3.1, 11.1–11.2 | Various | 0.20–0.30 | Speculative / critical |
| 15 | 1.6 | HLA-DQA1 | 0.25 | Provisional |
