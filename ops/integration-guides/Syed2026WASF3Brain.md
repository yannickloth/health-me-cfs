# Integration Guide: Syed et al. 2026 — WASF3 Regulates Brain Metabolism and Cognitive Function

## Paper Citation Key
- **Bib key:** `Syed2026WASF3Brain` (mixed-case surname, as per project convention)
- **DOI:** 10.1073/pnas.2617198123
- **PMID:** 42945241
- **PMCID:** PMC13732061
- **Journal:** Proc Natl Acad Sci U S A. 2026 Nov 3;123(44):e2617198123. Epub 2026-10-27.
- **Authors:** Syed AM, Ma J, Wang PY, Son Y, Penjweini R, Mattu N, Knutson JR, Nakamori-Yamashita S, Springer DA, Ganguly A, Liu C, Hwang PM
- **Affiliation:** NHLBI/NIH Intramural (Cardiovascular Branch, Advanced Microscopy & Biophotonics Lab, Murine Phenotyping Core, Transgenic Core)
- **Funding:** Division of Intramural Research, NHLBI (HL005101)
- **COI:** None declared

## Known Pre-Existing Duplication (REPORTED, NOT FIXED)
The 2023 WASF3 PNAS paper exists under THREE keys:
- `wang2023wasf3` (energy-metabolism.bib)
- `gorman2023wasf3` (pathophysiology-general.bib)
- `gorman2024wasf3` (pathophysiology-general.bib — alias entry)

This is a known duplication issue. DO NOT fix — report it. The new driving paper (Syed 2026) has a unique key.

## Cohort-Overlap Flag — CRITICAL
This paper is from the **SAME lab and SAME research stream** as:
1. Wang 2023 (PNAS) — human ME/CFS muscle biopsies (n=14), PI: Hwang PM
2. Syed 2025 (Physiology) — comprehensive review, PI: Hwang PM
3. Hoel 2026 (Cell Rep Med) — serum proteomics, PI: Hwang PM

**All four papers from this cohort count as ONE evidence source, NOT four independent replications.** The Wang 2023 human ME/CFS cohort is the ONLY human ME/CFS data point in this entire research stream.

## Human ME/CFS Data in This Paper
**Answer: NO human ME/CFS brain tissue in this paper — brain claims are mouse-only.**

This paper contains ZERO human subjects. It uses:
- Mouse models: B6D2F1/J transgenic overexpression, C57BL/6 CRISPR KO, C57BL/6 Cre-mediated KO
- Mouse cell line: C2C12 (myoblast)
- Doxorubicin-induced ER stress in mice (chemo-fog model)

The paper references Wang 2023 for the human ME/CFS finding (elevated WASF3 in skeletal muscle biopsies) and cites it as the bridge from human muscle to mouse brain.

## Recommended Chapters for Integration

### Primary Target: ch06-energy-metabolism.typ
**Section hint:** "WASF3 and ER Stress" or "Mitochondrial Complex IV Disruption" section
**Environment type:** achievement (for mouse findings) + open-question (for human translation)
**Rationale:** This paper directly extends the WASF3/ER stress mechanism from muscle (ch06) to brain (ch06)

**Suggested Typst:**
```typst
In a complementary study using mouse models, the same research group demonstrated that WASF3 also regulates brain metabolism. WASF3 overexpression in the hippocampus disrupted respiratory complex IV, reduced ATPIF1 levels, and impaired fear conditioning performance (Syed et al. 2026) @Syed2026WASF3Brain. WASF3-deficient mice showed enhanced oxidative metabolism and preserved cognitive function under stress. Hippocampal metabolomic profiling revealed depletion of fructose-1,6-bisphosphate, reduced beta-oxidation intermediates, and accumulation of very-long-chain lysophosphatidylcholines — a pattern resembling the chronic fatigue syndrome metabolic profile described by Naviaux et al. 2016. (Certainty: 0.50)

*Limitation:*: All findings are from mouse models. No human ME/CFS brain tissue has been measured for WASF3 expression. The human ME/CFS WASF3 data comes only from skeletal muscle biopsies (Wang et al. 2023) @wang2023wasf3. The brain-specific claims represent an extrapolation from muscle to brain that has not been directly tested in humans.
```

### Secondary Target: ch17-cognitive-dysfunction.typ (or equivalent)
**Section hint:** "Mitochondrial and metabolic mechanisms"
**Environment type:** achievement
**Rationale:** Direct relevance to cognitive dysfunction mechanisms

**Suggested Typst:**
```typst
A recent study proposed that the stress-inducible protein WASF3 links endoplasmic reticulum stress to cognitive impairment. WASF3 overexpression in mouse brain disrupted mitochondrial complex IV, reduced ATPIF1 (a protein known to facilitate synaptic transmission and learning), and impaired associative learning (Syed et al. 2026) @Syed2026WASF3Brain. These findings position WASF3 at the intersection of ER stress and brain bioenergetics, potentially mediating the "brain fog" reported in ME/CFS. However, this mechanism has only been demonstrated in mouse models and has not been independently replicated. (Certainty: 0.50)
```

### Cross-Reference Target: ch14-differential-diagnosis.typ or ch30-medications-systems.typ
**Section hint:** "Differential: primary mitochondrial vs. perfusion-based energy deficit"
**Environment type:** open-question
**Rationale:** This paper presents a mitochondrial PRODUCTION hypothesis that competes with the cerebral hypoperfusion DELIVERY hypothesis (van Campen 2020-2024; Lee 2025)

**Suggested Typst:**
```typst
The relationship between mitochondrial dysfunction and cerebral hypoperfusion in ME/CFS remains unresolved. A recent study proposed that WASF3-mediated disruption of mitochondrial complex IV in the brain directly causes cognitive impairment (Syed et al. 2026) @Syed2026WASF3Brain, while other studies have shown that cerebral blood flow is reduced by approximately 26% during upright posture in ME/CFS patients compared to 7% in controls (van Campen et al. 2020) @vanCampen2020CBF. These two mechanisms — reduced OXPHOS production and reduced substrate delivery — are not mutually exclusive and may act synergistically. No study has simultaneously measured both mitochondrial function and cerebral perfusion in the same ME/CFS subjects. (Certainty: 0.40)
```

## Key Points to Convey
1. **Mouse-only brain data:** The brain-specific findings are from transgenic and KO mouse models. The human connection is via extrapolation from muscle WASF3 elevation (Wang 2023).
2. **Same-lab limitation:** All WASF3-ME/CFS papers (2023, 2025, 2026) are from the NHLBI Hwang lab. Single evidence source.
3. **No spontaneous KO deficit:** WASF3 knockout mice have NORMAL cognition under baseline conditions. WASF3 is a stress-response protein, not a constitutive deficit.
4. **Metabolomic match to Naviaux 2016:** The WASF3 Tg metabolomic profile (depleted glycolytic intermediates, accumulated FAO substrates, elevated very-long-chain lysophosphatidylcholines) resembles the chronic fatigue syndrome metabolic profile. This is an interesting convergence but not proof of causation.
5. **ATPIF1 as intermediary:** WASF3 → p38/p53 → IEX1 → ATPIF1 degradation is the proposed molecular pathway. This links WASF3 to synaptic function (ATPIF1 overexpression enhances memory, knockout impairs it).
6. **Exercise reversibility:** 8 weeks of voluntary wheel running reduced WASF3, p-PERK, p-p38 and restored MTCO1/ATPIF1. Suggests ER stress inhibition could be therapeutic.
7. **Sex differences:** Female Tg mice showed spatial learning deficits; male mice showed reduced locomotor activity. Parallels ME/CFS female preponderance.

## Certainty Assessment for Integration
- **Quality:** High (PNAS, NIH intramural, CC BY OA, 63 references, primary data on FigShare)
- **Human data:** NONE — all brain findings are mouse models
- **Replication:** NONE independently — same lab as all other WASF3-ME/CFS papers
- **Population weight:** 0.50 (animal model only)
- **Limitations:**
  - Mouse fear conditioning ≠ human brain fog
  - No human brain WASF3 measurements exist
  - WASF3 KO mice have normal cognition (stress-response protein, not constitutive)
  - ATPIF1 reduction could be compensatory, not primary pathology
  - Doxorubicin-induced ER stress is a non-specific stress model ("chemo fog")
  - C2C12 is a myoblast, not a neuronal cell line
  - Sex-dependent effects present but mechanisms unclear
