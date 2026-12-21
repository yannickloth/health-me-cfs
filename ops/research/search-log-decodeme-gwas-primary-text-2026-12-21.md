# Search Log: DecodeME GWAS primary-text re-integration (decodeme-gwas-primary-text)

**Date:** 2026-12-21 | **Executor:** main session (inline — user-approved fallback; proxy/lieutenant inference route hung, 2026-12-21)

## Rival framings (Step 0 — searched before inclusion decisions)

| Framing | Thesis | Papers found under it |
|---------|--------|----------------------|
| F1 consensus | Brain/neuronal-enriched genetic architecture | DecodeME2025 (MAGMA 13/13 brain tissues); Slaughter2026BiobankGWAS (CLYBL-putamen coloc, GRIN2A, RORA, SBK1) |
| F2 immune-genetic (contradicts document's "no immune signal" framing) | Infection-response genes = immune involvement in genetic risk | DecodeME2025 (BTN2A2/TRIM38, RABGAP1L, OLFM4, ZNFX1; OLFM4 infection-stratified effect); StJean2026SymptomClusters (infectious onset → high-symptom cluster) |
| F3 skeptic/null | Limited explanatory power (h²≈9%); ascertainment/stratification artifacts; non-replication | DecodeME2025 own nulls (R-1/R-2 no corrected replication; GWAS-No-Infection zero hits); Slaughter2026BiobankGWAS DecodeME-validation null (reciprocal non-replication); Royal Society Proc B confounding paper (screened, excluded — not ME/CFS-specific); λ=1.003–1.066 robustness note |
| F4 utility/follow-up | Fine-mapping, colocalisation, PRS, drug-target feasibility | Slaughter2026BiobankGWAS (SuSiE/coloc, Arg259 probe); DecodeME2025 (summary statistics OSF, recontact cohort); Sardell2026combinatorial (already in bib) |

## Queries

| # | Database | Query string | Hits | Screened | Included | Date |
|---|----------|-------------|------|----------|----------|------|
| 1 | Web (search index) | DecodeME GWAS ME/CFS published journal Bretherick Ponting 2026 | ~8 | 8 | 0 new (confirmed: no journal version) | 2026-12-21 |
| 2 | Web (search index) | DecodeME GWAS critique population stratification ME/CFS heritability | ~9 | 9 | 2 (Slaughter2026BiobankGWAS, StJean2026SymptomClusters surfaced via citations of DecodeME) | 2026-12-21 |
| 3 | medRxiv (direct) | doi.org/10.64898/2026.09.09.26362115 PDF fetch | 1 | 1 | 1 | 2026-12-21 |
| 4 | medRxiv (direct) | doi.org/10.64898/2026.06.29.26356818 PDF fetch | 1 | 1 | 1 | 2026-12-21 |
| 5 | Crossref API | works/10.1101/2025.08.06.25333109 (version check) | 1 | 1 | 0 (posted-content, no updated-by) | 2026-12-21 |

## Inclusion criteria
- Primary analysis of DecodeME or UKB/AoU ME/CFS GWAS data (post-preprint developments)
- Peer-commentary or replication study specifically addressing DecodeME's eight loci
- ME/CFS population (weight 1.00) or explicit ME/CFS relevance

## Exclusion criteria
- Not ME/CFS-specific (e.g., Royal Society Proc B 2025 confounding methodology paper — generic GWAS confounding, no ME/CFS content; retained as background only, not entered in bib)
- Pre-DecodeME-era QC reviews (PMC7304330, 2020) — superseded context
- Already-integrated keys (see plan Notes: DecodeME2025, Sardell2026combinatorial, DecodeME2025Criteria, DevereuxCooke2022DecodeME, PrecisionLife2025decodeme, Maccallini2026metaGWAS, Kerrebijn2026FibromyalgiaGWAS, Lammi2025LongCOVIDGWAS, Huang2026mGWAS, Birch2025rare, Steen2026sharedgenetic, Hirsch2025comparativeGWAS, Polli2022COMTCFSFM, King2024gwas_drugs, Hajdarevic2022gwas, Schlauch2016gwas)

## Flow
- Total hits: ~19 | After dedup vs bib: 13 | Title/abstract screen: 5 | Full-text review: 3 | **Final included: 3** (DecodeME2025 primary re-read + Slaughter2026BiobankGWAS + StJean2026SymptomClusters)
- Excluded with reasons: Royal Society Proc B 2025 (not ME/CFS-specific); QC review 2020 (superseded); ~9 duplicates/already-integrated

## Per-paper certainty (raw | population weight | discounted)
| Key | Raw | Weight | Discounted | Tier cap applied |
|-----|-----|--------|------------|------------------|
| DecodeME2025 | 0.85 (n>15k cases, rigorous pre-registered methods, internal male/female replication; preprint, external replication null-after-correction) | 1.00 (ME/CFS cohort) | **0.50** | preprint → cap 0.50 (bib corrected 0.80→0.50) |
| Slaughter2026BiobankGWAS | 0.75 (multi-cohort replication incl. AoU; discovery n modest 1,268; preprint) | 1.00 | **0.50** | preprint → cap 0.50 |
| StJean2026SymptomClusters | 0.60 (n=19,019 cluster analysis; single method; null genetic result; preprint) | 1.00 | **0.50** | preprint → cap 0.50 |

## Search terms by database
- Web search: "DecodeME GWAS published journal", "Bretherick ME/CFS GWAS 2026", "DecodeME critique population stratification ME/CFS heritability"
- Crossref: DOI lookup + updated-by check
- Indirect gene-mechanism links: covered by primary text (CA10→neurexin/neuroligin pain; SUDS3→microglial inflammation; FBXL4→mitophagy/mtDNA depletion; RABGAP1L→bacterial expulsion/viral restriction; BTN2A2→Vγ9Vδ2 T cells; CSE1L/ARFGEF2→TNF-α; ZNFX1→dsRNA sensor) — each documented in `ops/research/decodeme2025-primary-text-summary-2026-12-21.md` with page numbers

## Coverage Declaration (audited artifact)
- **Opened:** medRxiv (via search index + direct PDF fetches), Crossref API, Europe PMC listing (via search index), University of Edinburgh DecodeME pages (via search index), existing corpus bib (grep audit)
- **Not opened:** Google Scholar (unavailable in this environment — search index covers it partially); ClinicalTrials.gov / EU CTR / ISRCTN (no trial evidence expected for a GWAS topic — DecodeME is observational; noted as gap); non-EN literature (no known non-EN DecodeME commentary); OSF supplementary materials of DecodeME2025 (rgqs3 — Tables S1–S8 not fetched; fine-mapping Tier-1 full lists and stratified lead variants live there — gap noted for fragment verification: claims restricted to main text)
