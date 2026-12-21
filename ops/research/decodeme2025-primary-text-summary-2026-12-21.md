# DecodeME2025 Primary-Text Extraction (2026-12-21)

Source: `Literature/genetics/DecodeME2025/DecodeME2025.pdf` (45 pp; full text at `tmp/decodeme-fulltext.txt`, page markers = form feeds). All page numbers below are PDF pages. This file is the fragment source for Phase 3/5a/9 verification (fragment rule: quote from here, never from summaries).

## Cohort and methods
- Recruitment 12 Sep 2022 – 31 Jan 2024; 26,901 completed questionnaire (84% female) → **21,620 met case criteria** (85% female) → 18,051 samples → 16,730 passed QC → **15,579 (93.1%) European ancestry** vs **259,909 UKB controls** (p.6, p.10).
- Case definition: Canadian Consensus and/or IOM/NAM criteria, **PEM required**, health-professional diagnosis, UK resident, ≥16 y, illness >6 months; post-COVID cases excluded if hospitalised or heart/lung damage (p.4). → `diagnostic_criteria = {CCC/IOM}`.
- Six GWAS (Table 2, p.10): GWAS-1 (15,579 vs 259,909); GWAS-Female (12,833 vs 218,949); GWAS-Male (2,746 vs 40,960); GWAS-Infection (9,738); GWAS-No-Infection (5,841); GWAS-2 (15,579 vs 155,790). REGENIE Firth logistic; 8,835,520 variants; MAF ≥1%; INFO ≥0.90; chr 1–22 (p.5, p.10).
- **Genomic inflation λ = 1.003–1.066** across the six GWAS — authors: results "robust to residual population stratification" (p.14).
- Data Analysis Plan published online March 2023, updated March 2024 **before** case-genotype data received (p.4) — pre-registration discipline.

## Cohort characteristics (Table 1, p.9) — severity coverage for Instruction A
- NICE severity: **mild 28.7% (4,795), moderate 58.2% (9,731), severe 12.4% (2,073), very severe 0.8% (131)**.
- Symptoms: unrefreshing sleep 97.2%; brain fog 94.5%; activities significantly affected 94.7%; disabling fatigue 92.7%; muscle pain 86.1%.
- Comorbidities: IBS 42.6%; clinical depression 33.3%; fibromyalgia 31.5%; anaemia 14.5%.
- Infection at/before onset: **63%** (glandular fever 16.3%, COVID-19 3.3%, another infection 43.1%); no infection 15.7%; don't know 21.6%.
- Course: worsening 17.2%; fluctuating 60.8%; relapsing-remitting 10.9%. Illness >10 y: 59.5%. White 96.5%.
- Cohort vs English G93.3 patients: fewer older people, greater female bias (84.5% vs 79.4%), >2× IBS diagnosis rate, ~2× more "mild/moderate" labels vs lived experience (p.7–8).

## Results
- **GWAS-1: six genome-wide significant loci** (p<5×10⁻⁸); chr6p22.2 and chr20q13.13 each contain **two unlinked variants (r²<0.1)** → two causal signals each (p.10, p.20).
- **SNP heritability (liability, LDSC): h²l = 0.095 (SD 0.006)** — "modest but significantly different from zero" (p.10).
- GWAS-2 added **OLFM4 (chr13q14.3)** and **TAOK3/SUDS3 (chr12q24.23)** → **total eight loci** (p.10).
- Table 3 lead genes (p.13): **RABGAP1L** (chr1q25.1), **BTN2A2** (chr6p22.2), **FBXL4** (chr6q16.1), **SUDS3** (chr12q24.23), **OLFM4** (chr13q14.3), **CCPG1** (chr15q21.3), **CA10** (chr17q22), **ARFGEF2/CSE1L** (chr20q13.13). ORs 0.92–1.15.
- Sex: GWAS-Female rediscovered 3/6 GWAS-1 loci; GWAS-Male zero genome-wide hits but **ARFGEF2 (chr20q13.13) and CA10 (chr17q22) replicated in males** at Bonferroni p<0.05/3 (p.12). **No sex-bias at any of the 8 loci** (t-test, Table S2). **X and Y variants not yet tested** (p.22).
- Infection stratification (p.13–14): GWAS-Infection → 3 loci (chr6p22.2, chr20q13.13, OLFM4). **OLFM4 effect stronger in infection-onset (β=0.095±0.017, −log10p=7.59) than no-infection (β=0.034±0.022, −log10p=0.93)**. **GWAS-No-Infection: ZERO significant associations** (p.14).
- **Replication (p.14–15, 21)**: R-1 (Lifelines+UKB, PEM+fatigue; 13,767/212,183): **no association survived multiple-testing correction** (p<0.05/22); 9/22 nominal p<0.05 — more than chance — incl. RABGAP1L, FBXL4, OLFM4, CA10 + LRRC7 (MAGMA) + DCC (chronic-pain gene). R-2 (EHR-defined, no PEM; **Table 4: 15,251/1,878,066, seven cohorts** vs **text p.15: 14,250/1,433,490, six cohorts — internal inconsistency in the preprint**): no replication. UKB-targeted replication: "results will be provided in due course" (p.14) — pending at preprint time. Authors attribute R-2 failure to loose case definition (p.21).
- **MAGMA (p.15–16)**: 13 genes of 18,637 significant (p<0.05/18637); of 54 tissues, **13 significant — ALL brain regions** (p<0.05/54). No other gene sets significant. *Tissue-level only — no cell-type analysis in the primary text.*
- **Gene prioritisation (p.16–19)**: 43 genes with eQTLs in intervals; **29 Tier 1** (PPH4≥75% in ≥1 of 50 GTEx tissues).
  - chr1q25.1: 11 Tier 1; **RABGAP1L colocalises in 24/50 tissues**; risk allele ↓expression; promotes S. pyogenes expulsion, limits virus replication → "ME/CFS-associated RABGAP1L variants could enhance susceptibility to bacterial and viral infection" (p.16).
  - chr6p22.2: 7 Tier 1; **BTN2A2** (7 tissues) — butyrophilin complex lets Vγ9Vδ2 T cells discriminate self/non-self pyrophosphate antigens; Btn2a2-KO phenotypes + expression/risk discordance → risk allele "could impair T-cell responses and worsen autoimmune disease"; **TRIM38** (5 tissues) prevents excessive DNA-viral response (p.17).
  - chr12q24.23: 3 Tier 1; **SUDS3 colocalised in 22 tissues — negative regulator of microglial inflammation**; "ME/CFS genetic risk at this locus could act to suppress the microglial inflammatory response" (p.18).
  - chr17q22: **CA10** — inhibits heparan-sulfation of presynaptic neurexins → neurexin–neuroligin trans-synaptic binding; disruption "prevents pain" in rodent model; "could begin to explain the pain experienced by over 86% of DecodeME's cases" (p.18).
  - chr20q13.13: 7 Tier 1; **CSE1L** (8 tissues) — inhibitor ↓SP1 nuclear translocation in macrophages → ↓TNF-α; **ARFGEF2** (7 tissues) — releases TNF-α receptor in exosome-like vesicles; **ZNFX1** — interferon-stimulated dsRNA sensor restricting RNA viruses (p.18).
  - Tier 2 (closest gene): **FBXL4** — "mutations cause increased mitophagy, and mitochondrial DNA depletion"; **OLFM4** — suppresses neutrophil antibacterial/inflammatory responses; **CCPG1** — ER autophagy (eriphagy), host defense, deficiency facilitates viral infection (p.18–19).
- **HLA (p.19)**: **HLA-DQA1*05:01** associated p=1.4×10⁻¹⁰; frequency LOWER in cases (21.7% vs 23.2%) → predicted **protective**; robust in White British subset (p=7.2×10⁻⁸). BUT expected LD partners HLA-DRB1*03:01 (p=0.27) and HLA-DQB1*02:01 (p=0.042) NOT associated → authors require joint-imputation re-analysis "to verify (or dismiss)". Treat as provisional.
- **Colocalisation (p.19–20)**: depression — NO colocalisation at chr1q25.1, chr13q14.3, chr20q13.13. Multisite chronic pain — **YES at chr17q22 (PPH4=92.8%)**. Anxiety near BTN2A2 — no coloc possible (no summary stats); lead-variant LD R²<0.05 (GBR) → distinct signals. Long COVID FOXP4 — not shared with ME/CFS (p=0.59, rs9367106) (p.22).

## Discussion claims (p.20–22)
- "DecodeME's results … now place ME/CFS research on a firm biological foundation"; "first robust evidence that genetic variation contributes to the risk of developing ME/CFS".
- **Previous smaller studies not replicated, "including here by DecodeME"** (refs 16 = Hajdarevic2022gwas, 21) (p.20).
- Female bias unexplained by the 8 loci; X/Y untested (p.22).
- Future: fine-mapping, all-ancestry analyses, WGS of 18,824 stored samples (p.22).
- Data: summary statistics public (OSF rgqs3); managed-access individual data; ~thousands consented for recontact (p.20, p.26).

## Discrepancies: primary text vs existing bib note / document framing
1. **Bib note gene list wrong in part.** Existing note: "key genes: CA10, SHISA6, SOX6, LRRC7, DCC, UNC13C". Primary lead genes: RABGAP1L, BTN2A2, FBXL4, SUDS3, OLFM4, CCPG1, CA10, ARFGEF2/CSE1L. Of the old list, only CA10 is a lead gene; LRRC7/DCC appear only via MAGMA/replication mentions; SHISA6, SOX6, UNC13C do not appear in the main text at all (likely from Table S5/S6 or secondary sources). → correct the note (done in Phase 1 bib edit).
2. **"No immune signal" framing vs the paper's own conclusion.** The paper's abstract: "both immunological and neurological processes are involved in the genetic risk"; three lead loci are infection-response genes; MAGMA enrichment is brain-tissue *expression* (tissue-level, not cell-type). Document framing layers (abstract, reader digest, ch19) stress "zero immune signal" — based on cell-type analyses DecodeME never ran. Nuance needed (tracked as plan row 2).
3. **Abstract's replication claim omits the correction.** Abstract: "Four of the eight loci were associated at p<0.05…" — without stating that NO association survived multiple-testing correction in R-1 or R-2. Document environments citing replication must carry the correction-level null (tracked as plan row 7).
4. **Internal R-2 inconsistency**: Table 4 (15,251 cases / 1,878,066 controls / seven cohorts) vs text p.15 (14,250 / 1,433,490 / six cohorts). Secondary papers (Sardell2026) cite the Table 4 numbers. Use Table 4 numbers, note the inconsistency.
5. **Tier-cap violation risk**: existing bib certainty 0.80; tier ladder caps preprints at 0.50 → bib corrected to 0.50 in Phase 1 (was missing `tier` field). Downstream environments citing DecodeME2025 certainty >0.50 need Phase 6 reconciliation.
6. h² = 0.095 (SD 0.006) ≈ 9.5% — existing note accurate. "15,000+ participants; 8 million SNPs" → 15,579 cases; 8,835,520 variants — accurate.
