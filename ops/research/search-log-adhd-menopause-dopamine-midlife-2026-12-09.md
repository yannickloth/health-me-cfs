# Search Log — adhd-menopause-dopamine-midlife

Cycle: `/integrate-topic` Phase 1 (literature research).
Date: 2026-12-09. Searcher: literature-integrator subagent.
Plan file: `ops/plans/adhd-menopause-dopamine-midlife-integration-plan.md`

## Status

```
papers assessed: 20/20
PDFs filed:      19/20 files, of which **16 are full text** and **3 are publisher landing
                          pages** (Camara2022SexHormonesADHD, Haavisto2026LateDiagnosedADHD, and
                          `Hendrix2025AdrenergicDysfunction` — its PDF `Title` metadata ends
                          `. - Wiley Online Library`, Producer Skia/PDF m155, 13 pages, and 0
                          occurrences of Introduction / Discussion / Table 1 / Figure 1 / References).
                          Ali2024OophorectomyPD: no PDF at all — Elsevier bot challenge, no OA copy.
                          (G0 round 9, 2026-12-11: Hendrix was counted as full text; it is a landing
                          page, so the full-text count is 16/20, not 19/20. Its abstract sidecar and
                          the publisher's structured abstract are the filed evidence.)
abstract sidecars: 20/20 (Literature/<cat>/<KEY>/abstract.txt)
bib entries:     20      (6 routed .bib files; awk-verified key list in the run report)
appendix-H entries: 20/21 (20 papers; Booth 2024 conference notes have no bibliography block — non-peer-reviewed notes are cited in text, not given an annotated-bibliography entry,
                     new section <sec:bib-adhd-menopause-dopamine-midlife>)
scrape-registry: appended (section `ADHD × Menopause × Midlife Dopamine
                   (adhd-menopause-dopamine-midlife) — Literature Search (2026-12-09)` — this record's own heading, in backticks)
typst compile:   PASS (typst 0.14.2, full document, exit 0)
search log:      complete (55 logged queries + 2 grey-literature items, F1–F4 counts,
                   nulls, harm, indirect-link chains, coverage declaration)
literature summary: complete (20 blocks + scoring table + integration ranking)
phase: report (all file phases done)
```

Typst fixes applied during the append: `p<0.001` / `p<0.01` in the new appendix
entries parse as label starts in Typst. They are written as `p \< 0.001` /
`p \< 0.01`, matching the existing convention in this file (8 prior uses).

Resumption note: every fact needed to finish is on disk in
`/tmp/opencode/adhd/` (round1.txt–round4.txt = queries+hit counts,
abs*.txt = abstracts, gen_bib.py = verified metadata + notes for all 20 papers),
plus `Literature/*/<KEY>/` (PDF + abstract.txt) and
`src/main/typst/mecfs/bib/*.bib` (entries with
`research_stream = {adhd-menopause-dopamine-midlife}`).

## Scope and exclusion

In scope: (A) ADHD × menopause/perimenopause in women; (B) midlife-onset
"ADHD" vs prodromal cognitive decline / diagnostic mimicry; (C) menopause →
dopaminergic and energetic decline in women > 50 y; (D) dopaminergic substrate
of the fatigue–neurodivergent spectrum.

**Excluded by instruction (already integrated in cycle
`adhd-dementia-energy-deficit`, section `@sec:adhd-late-life-dementia`):**
all ADHD→dementia cohort replications. Not re-searched, not re-added. Existing
keys reused where needed: `Sibley2018lateonsetADHD`, `Asherson2019lateonsetADHD`,
`Moffitt2015adhdadult`, `Breda2020adhdrecall`, `Aregawi2026Noradrenergic`,
`Liu2026VMAT2longcovid`, `Kay2025stimulantarousalreward`, `Volkow2011adhddopamine`,
`Farhat2025CVsafety`, `Hennissen2017CVmeta`, `Blitshteyn2026POTSmenopause`,
`Gkouvi2026fibromyalgiaMenopause`, `Zaitsu2007estradiolMastCell`,
`Petersen2021D2estradiol`, `Sellers2015estrogenSynaptic`, `Mosconi2013GlucoseAD`,
`Swerdlow2014MitoCascadeAD`, `boneva2015menopause`.

## Rival framings searched (F1–F4)

Framings were treated as rival hypotheses to be tested, not as one thesis to be
supported. Each query below is tagged to the framing(s) it serves.

| ID | Framing | What would confirm it | What would refute it |
|----|---------|----------------------|----------------------|
| **F1** | **Hormonal unmasking / exacerbation** — the perimenopausal estradiol decline lowers dopaminergic tone (synthesis, D2/DAT, COMT, MAO), so midlife women show new or worsening ADHD-type inattention. | Cohort or imaging evidence of excess perimenopausal ADHD symptoms; estradiol→dopamine mechanism links; stimulant response after surgical menopause. | Null association between menopause stage and ADHD symptoms; hormone therapy with no cognitive effect. |
| **F2** | **Diagnostic mimicry / ascertainment** — midlife "ADHD" in women is mislabelled menopausal brain fog, sleep loss, distress, prodromal decline, or under-diagnosed childhood ADHD surfacing through care contact. | Late-diagnosed cohorts with fewer childhood symptoms; ADHD found in dementia clinics; diagnostic-mimicry series. | Late-diagnosed groups with clear childhood symptom reports; validated diagnostic accuracy in older adults. |
| **F3** | **Null / no specific hormonal link** — the hormonal ADHD literature is thin, small, and contradicting; measured menopause–ADHD links are null after correction. | Systematic reviews reporting contradicting evidence; adequately powered nulls; no randomised trial of a hormonal intervention for ADHD. | Large replicated positive effect; RCT evidence of estrogen benefit for ADHD. |
| **F4** | **Energetic / bioenergetic reading** — the midlife female cognitive-energy drop is a neuroenergetic transition (glucose metabolism, mitochondrial oxidative phosphorylation), not primarily a dopaminergic one; it maps onto the ME/CFS energy-deficit frame. | Perimenopausal brain glucose/mitochondrial decline; fatigue-syndrome bioenergetic measures across menopause. | Dopamine-specific findings that are not accompanied by energetic change. |

### Per-framing evidence counts (included papers)

| Framing | Included papers supporting | Included papers refuting / constraining | Net |
|---------|---------------------------|------------------------------------------|-----|
| **F1** hormonal unmasking | `JakobsdottirSmari2025PerimenopADHD`, `Wynchank2026ADHDPerimenopauseMx`, `Osianlis2025ADHDSexHormones` (menstrual cycle/puberty only), `Metcalf2024LisdexamfetamineRSO`, `Mosconi2017PerimenopauseBioenergetic` (adjacent) | `Chapman2025ADHDMenopauseNull`, `Camara2022SexHormonesADHD`, `Ali2024OophorectomyPD`, `Gleason2024KEEPSContinuation` | **Balanced, leaning weak.** 5 support / 4 direct refutation. No RCT of the hormonal ADHD claim. |
| **F2** mimicry / ascertainment | `Sasaki2022LateManifestationADHD`, `Haavisto2026LateDiagnosedADHD` | none in this set | **2 supporting, 0 refuting.** Small n (7 and 55 cases). |
| **F3** null / contradicting | `Chapman2025ADHDMenopauseNull`, `Camara2022SexHormonesADHD`, `Gleason2024KEEPSContinuation`, `Ali2024OophorectomyPD`, `Andy2024MHTCognitionMeta` (null overall), `Zhang2022ADHDMedCV` (null overall), `Osianlis2025ADHDSexHormones` (explicit gap) | `JakobsdottirSmari2025PerimenopADHD` | **Strongest framing: 7 of 20 papers.** |
| **F4** energetic | `Mosconi2017PerimenopauseBioenergetic`, `Hendrix2025AdrenergicDysfunction` (the ME/CFS arm measured here is adrenergic; the one central dopaminergic test in ME/CFS is normal), `Polli2022COMTCFSFM` | `Itagaki2024DATDrugNaiveADHD`, `Oya2026MethylphenidateDATNET`, `Noppari2026D2AutismPET` (dopaminergic specificity) | **3 energetic / 3 dopaminergic** (the supporting list carries Mosconi, Hendrix, Polli; the dopaminergic-specificity list carries Itagaki, Oya, Noppari). Denominators named: the dopamine arm is direct but every study is small-n; the energetic arm is one imaging cohort (n=43) plus one meta-analysis and one molecular sample, so "single-study" would undercount the list this cell prints — the cell is a key count, not a study count. |

**F1 null test (must be reported with equal visibility):**
`Aregawi2026Noradrenergic` (the bib key; the PubMed record's PMID is 42205163 — a bibliographic identifier, not a figure the filed PDF prints) is a direct null test
of the dopaminergic hypothesis in ME/CFS CSF: noradrenergic deficiency was found,
the dopaminergic pathway was normal. It is the strongest single constraint on F1/D
in this cycle and must appear alongside the positive dopaminergic findings.

## Queries

Database: PubMed via NCBI E-utilities (`esearch` → `esummary` → `efetch`),
retmax 60, filters: humans, English, 2015–2026 unless stated. Year ranges were
applied in the query string for mechanism searches. Screened = titles/abstracts
examined. Included = papers that reached the final list.

| # | DB | Query | Hits | Screened | Included | Framing |
|---|----|-------|------|----------|----------|---------|
| QA1 | PubMed | `((attention-deficit disorder) OR ADHD) AND (menopause OR perimenopause OR postmenopause OR menopausal)` | 64 | 64 | 4 | F1 |
| QA2 | PubMed | `(adult ADHD) AND (estrogen OR estradiol OR oestrogen)` | 30 | 30 | 1 | F1 |
| QA3 | PubMed | `ADHD AND (premenstrual OR menstrual cycle) AND (attention OR symptom)` | 67 | 40 | 0 | F1 |
| QA4 | PubMed | `estradiol AND dopamine AND (prefrontal cortex OR attention)` | 82 | 30 | 0 | F1 |
| QA5 | PubMed | `COMT AND (estradiol OR estrogen) AND (prefrontal OR dopamine)` | 58 | 30 | 0 (link evidence) | F1 |
| QA6 | PubMed | `estradiol AND (dopamine transporter OR DAT) AND (ovary OR ovariectomized OR menopause)` | 26 | 26 | 0 | F1 |
| QA7 | PubMed | `menopause AND (executive function OR attention) AND (women) AND (ADHD OR attention-deficit)` | 44 | 44 | 1 | F1 |
| QA8 | PubMed | `(methylphenidate OR amphetamine OR stimulant) AND (menstrual cycle OR menopause) AND (pharmacokinetic OR clearance)` | 36 | 36 | 0 | F1 |
| QB1 | PubMed | `(new-onset ADHD) AND (older OR late OR adult-onset)` | 10 | 10 | 0 (prior-cycle keys reused) | F2 |
| QB2 | PubMed | `ADHD AND (mild cognitive impairment) AND (older adults)` | 304 | 30 | 0 | F2 |
| QB3 | PubMed | `adult ADHD AND (cognitive decline OR dementia) AND (prodrome OR reverse causation)` | 13 | 13 | 0 (prior-cycle content) | F2 |
| QB4 | PubMed | `adult ADHD AND (women) AND (late diagnosis OR underdiagnosis OR diagnosis)` | 773 | 60 | 1 | F2 |
| QB5 | PubMed | `(late-onset OR adult-onset) AND ADHD AND (elderly OR (age > 50) OR geriatric)` | 50 | 50 | 1 | F2 |
| QB6 | PubMed | `mild cognitive impairment AND (misdiagnosis OR misdiagnosed) AND (ADHD OR attention)` | 90 | 30 | 0 | F2 |
| QB7 | PubMed | `attention AND (decline) AND (incident dementia prodrome)` | 16 | 16 | 0 | F2 |
| QB8 | PubMed | `ADHD AND dementia AND (lag OR time)` — **query malformed, count unusable** | 5,938,547 | 0 | 0 | F2 |
| QB9 | PubMed | `(subjective cognitive decline) AND (menopause OR perimenopause) AND women` | 35 | 35 | 0 | F2/F4 |
| QC1 | PubMed | `age at menopause AND (Parkinson disease)` | 110 | 30 | 0 | F1/F4 |
| QC2 | PubMed | `(oophorectomy OR hysterectomy) AND (Parkinson disease)` | 120 | 40 | 1 | F1/F4 |
| QC3 | PubMed | `menopausal hormone therapy AND (Parkinson disease risk)` | 62 | 30 | 0 (null captured in QC2 paper) | F1 |
| QC4 | PubMed | `estradiol AND (mitochondrial AND (complex I OR bioenergetic))` | 366 | 20 | 0 (link evidence) | F4 |
| QC5 | PubMed | `menopause AND (brain glucose metabolism OR FDG-PET)` | 205 | 30 | 1 | F4 |
| QC6 | PubMed | `restless legs syndrome AND (menopause OR perimenopause)` | 56 | 20 | 0 | F2 |
| QC7 | PubMed | `hormone therapy AND cognition AND (women aged) AND (randomized)` | 454 | 40 | 2 | F1/F3 |
| QD1 | PubMed | `ADHD AND (dopamine transporter) AND (PET OR SPECT OR imaging)` | 192 | 40 | 2 | D |
| QD2 | PubMed | `ADHD AND (D2 OR D3) AND (receptor availability OR binding OR PET)` | 101 | 30 | 0 | D |
| QD3 | PubMed | `ADHD AND (substantia nigra OR ventral tegmental OR dopaminergic neuron) AND (number OR count OR histology)` | 128 | 20 | 0 | D |
| QD4 | PubMed | `autism AND (dopamine AND (PET OR transporter OR receptor))` | 537 | 30 | 1 | D |
| QD5 | PubMed | `(chronic fatigue syndrome OR ME/CFS OR fibromyalgia) AND (dopamine AND (PET OR homovanillic OR prolactin))` | 17 | 17 | 1 | D |
| QD6 | PubMed | `long COVID AND (nigrostriatal OR dopaminergic AND (PET OR DAT))` | 6 | 6 | 0 (`Liu2026VMAT2longcovid` already in bib) | D |
| QH1 | PubMed | `menopausal hormone therapy AND (venous thromboembolism OR stroke) AND (risk AND meta-analysis)` | 87 | 30 | 2 | harm |
| QH2 | PubMed | `ADHD medication AND (cardiovascular AND (adults AND (myocardial infarction OR stroke)))` | 49 | 30 | 1 | harm |
| QH3 | PubMed | `(stimulant OR amphetamine OR methylphenidate) AND (menopause) AND (cardiovascular)` | 12 | 12 | 0 | harm |
| QN1 | PubMed | `menopausal hormone therapy AND cognition AND (null OR no effect OR Cochrane)` | 1,612 | 40 | 3 | F3 |
| QN2 | PubMed | `estrogen therapy AND ADHD AND (trial)` | **2** | 2 | 0 | F1 gap |
| QN3 | PubMed | `adult ADHD AND (diagnostic accuracy OR validity) AND (older)` | 91 | 20 | 0 | F2 |
| QN4 | PubMed | `ADHD AND (obstructive sleep apnea) AND (misdiagnosis OR prevalence)` | 97 | 20 | 0 | F2 |
| QN5 | PubMed | `estrogen AND ADHD symptoms AND (women) AND (treatment)` | 13 | 13 | 1 | F1 |
| QF3a | PubMed | `midlife women AND (caregiving OR multitasking) AND (cognition OR cognitive)` | 465 | 20 | 0 | F2 |
| QF3b | PubMed | `menopause AND sleep disturbance AND (attention OR working memory)` | 74 | 20 | 0 | F2/F4 |
| QL1 | PubMed | `estradiol AND tyrosine hydroxylase AND (dopamine synthesis)` | 182 | 20 | 0 (link) | link |
| QL2 | PubMed | `estradiol AND (dopamine receptor D2 OR D2 receptor density) AND (midbrain OR striatum)` | 16 | 16 | 0 (link; `Petersen2021D2estradiol` in bib) | link |
| QL3 | PubMed | `estradiol AND (monoamine oxidase OR MAO) AND (brain)` | 100 | 20 | 0 (link) | link |
| QL4 | PubMed | `estrogen AND (mitochondrial complex I OR cytochrome c oxidase) AND (brain OR platelet)` | 49 | 20 | 1 (PMID 29016679) | link |
| QL5 | PubMed | `estradiol AND (cerebral glucose metabolism OR brain glucose)` | 401 | 20 | 0 (link) | link |
| QL6 | PubMed | `estradiol AND (nitric oxide AND cerebral blood flow)` | 24 | 20 | 0 (link) | link |
| QL7 | PubMed | `(estradiol OR estrogen withdrawal) AND neuroinflammation AND (microglia)` | 76 | 20 | 0 (link) | link |
| QL8 | PubMed | `estradiol AND (COMT) AND (catechol-O-methyltransferase expression)` | 67 | 20 | 0 (link) | link |
| QL9 | PubMed | `tyrosine hydroxylase AND (myalgic encephalomyelitis OR chronic fatigue syndrome)` | **5** | 5 | 0 | link |
| QL10 | PubMed | `dopamine AND (myalgic encephalomyelitis OR chronic fatigue syndrome) AND (cerebrospinal OR pet)` | **2** | 2 | 0 (Aregawi + fibro PET review) | link |
| QL11 | PubMed | `(estradiol OR estrogen) AND (platelet mitochondrial) AND (chronic fatigue)` | **0** | 0 | 0 | link gap |
| QL12 | PubMed | `COMT AND (myalgic encephalomyelitis OR chronic fatigue syndrome)` | 18 | 18 | 2 | link |
| QL13 | PubMed | `MAO-A AND (myalgic encephalomyelitis OR chronic fatigue syndrome OR fibromyalgia)` | 50 | 20 | 0 | link |
| QL14 | PubMed | `estradiol AND (mast cell) AND (priming OR activation)` | 76 | 20 | 0 (`Zaitsu2007estradiolMastCell` in bib) | link |
| QL15 | PubMed | `(menopause OR estrogen) AND (POTS OR postural tachycardia)` | 20 | 20 | 0 (`Blitshteyn2026POTSmenopause` in bib) | link |
| GL1 | Web (conference) | 8th Francophone ADHD Colloquium, Geneva 26–27 Sep 2024 — programme + Wynchank perimenopausal-ADHD talk notes | 2 pages | 2 | 1 (grey literature, conference notes only) | F1 |
| GL2 | Web (grey) | Stéphanie Booth's notes page on the Wynchank Geneva talk | 1 page | 1 | (same as GL1) | F1 |

**Counts reconstruction note:** all hit counts above are the live
`esearch COUNT` values recorded in `/tmp` at run time and **not filed**; the
query table below is the record of record, and a count that cannot be rebuilt
from it is marked `count unusable`. "Screened" values below the hit count are my own title-scan depth and are
recorded as executed; where I did not record a screening depth, the column shows
the hit count (full scan) or `0` where the query was diagnostic only. No count is
`unrecorded` except the QB8 malformed query, which is marked unusable.

## Indirect biochemical-link chains (required documentation)

The ADHD–menopause literature asserts a hormonal→dopamine mechanism. Each link
was resolved on the ADHD side from published literature, then searched on the
ME/CFS side. Hit counts are PubMed results.

1. **Estradiol → dopamine synthesis.** Estradiol up-regulates tyrosine
   hydroxylase and dopamine synthesis (searched: `estradiol AND tyrosine
   hydroxylase AND dopamine synthesis` → **182** results; canonical
   neuroendocrine literature). ME/CFS side: `tyrosine hydroxylase AND (ME/CFS
   OR CFS)` → **5** results, none a ME/CFS TH study of adequate size.
   ⇒ Link is established on the ADHD side, **unmeasured in ME/CFS**.
2. **Estradiol → postsynaptic D2/DA receptor density.** `estradiol AND D2
   receptor density AND (midbrain OR striatum)` → **16**. Existing key
   `Petersen2021D2estradiol` already carries this in the book. ME/CFS side:
   not measured.
3. **Estradiol → MAO (catecholamine/serotonin catabolism).** `estradiol AND
   MAO AND brain` → **100**. ME/CFS side: `MAO-A AND (ME/CFS OR CFS OR fibro)`
   → **50**, mixed direction, no synthesis paper included.
4. **Estradiol → COMT / catecholamine clearance.** `estradiol AND COMT` →
   **67**. ME/CFS side: `COMT AND CFS` → **18**, of which
   `@Hendrix2025AdrenergicDysfunction` (exercise-induced COMT SMD 0.42, interval
   0.03–0.81) and `@Polli2022COMTCFSFM` (COMT methylation/expression in CFS and
   FM) report altered COMT in fatigue-syndrome samples. The ME/CFS half has included papers; **the estradiol half has none** (see the G0 correction below this list).

> **G0 correction (2026-12-09, decision gate): this line, as written, overstates the record and must not reach document text.** The estradiol → COMT end has **zero included papers** in this cycle (QA5 58/30/0, QL8 67/20/0), links COMT → catecholamine availability and availability → adrenergic phenotype are **unmeasured**, and **no retrieved source states the sign** of any link. The chain is a candidate bridge with named gaps. Recorded at G0 because the Phase 1 record is what later cycles and the Phase 6 sweep read. Also corrected here: the framing table's F1 `5 support` count is a **query-count** observation, not a corpus-level claim, and the F1-supporting set collapses to one body under the cycle's non-independence rule (shared authors/sample: Wynchank, Kooij, Larsson).
5. **Estradiol → brain glucose metabolism / mitochondrial oxidative
   phosphorylation.** `estradiol AND brain glucose` → **401**; `estrogen AND
   mitochondrial complex I / cytochrome c oxidase AND (brain OR platelet)` →
   **49**, containing PMID 29016679 = `@Mosconi2017PerimenopauseBioenergetic`.
   ME/CFS side: `(estradiol OR estrogen) AND platelet mitochondrial AND chronic
   fatigue` → **0 results**. ⇒ **Documented gap.** The book's platelet-mito
   content has no estrogen-stage stratification.
6. **Estradiol → cerebral blood flow / NO.** `estradiol AND nitric oxide AND
   cerebral blood flow` → **24**. Not measured in ME/CFS in this search.
7. **Estradiol withdrawal → microglia / neuroinflammation.** → **76**. Not
   included; noted as a candidate mechanism for post-partum/perimenopausal
   `brain fog` overlap.
8. **Estradiol → mast-cell priming.** → **76**; the book already carries
   `@Zaitsu2007estradiolMastCell`.
9. **Menopause/estrogen → POTS/dysautonomia.** → **20**; the book already
   carries `@Blitshteyn2026POTSmenopause`.
10. **Dopamine-side evidence in ME/CFS (direct test).** `dopamine AND (ME/CFS
    OR CFS) AND (CSF OR PET)` → **2 results only**: `@Aregawi2026Noradrenergic`
    (dopaminergic pathway normal in ME/CFS CSF; noradrenergic deficiency) and a
    fibromyalgia dopamine-PET review. ⇒ **The dopaminergic arm of the
    fatigue–neurodivergent spectrum is essentially untested in ME/CFS, and the
    one direct test is negative.** This is a research-gap finding, reported with
    the same visibility as the positive dopaminergic findings.

## Null / contradicting findings found (required search)

| Finding | Source | Effect on the cycle |
|---------|--------|---------------------|
| No ADHD-diagnosis main effect and no diagnosis × menopause-stage interaction on menopausal complaints, after FDR correction (n=656) | `Chapman2025ADHDMenopauseNull` | Direct null test of F1 |
| Only 4 studies met inclusion criteria across all reproductive stages; "available studies present contradicting information" | `Camara2022SexHormonesADHD` | Caps how far the hormonal mechanism may be claimed |
| Menopause explicitly not yet studied in the ADHD–sex-hormone literature (11 studies, puberty/menstrual cycle only) | `Osianlis2025ADHDSexHormones` | Coverage map: the midlife claim has no direct trial base |
| KEEPS Continuation: estradiol/CEE randomization produced no long-term cognitive benefit AND no harm (~10 y, n=275) | `Gleason2024KEEPSContinuation` | Removes the `estrogen protects midlife cognition` lever (the cycle's term, not the paper's words) |
| MHT meta-analysis: no overall cognitive effect; estrogen–progestogen for spontaneous menopause associated with MMSE **decline** (SMD −1.853) | `Andy2024MHTCognitionMeta` | Timing/formulation-dependent, not a general benefit |
| Bilateral oophorectomy NOT associated with Parkinson disease (RR 1.38, 0.76–2.49, I²=89%); post-menopausal hormone use not protective (RR 1.07, 0.92–1.26) | `Ali2024OophorectomyPD` | Fails to confirm estrogen-withdrawal→dopaminergic-degeneration |
| No significant cardiovascular association for ADHD medication overall (3.9M participants); female subgroup RR 1.88 (0.43–8.24) uninformative | `Zhang2022ADHDMedCV` | Safety evidence is null overall, uninformative for women specifically |
| ME/CFS CSF dopaminergic pathway normal; noradrenergic deficiency only | `Aregawi2026Noradrenergic` (existing key) | Direct null on the dopaminergic hypothesis in ME/CFS |
| `estrogen therapy AND ADHD AND (trial)` → **2 hits, no RCT** | PubMed | Evidence gap: no estrogen RCT for ADHD symptoms was retrieved in this cycle's search base (the review states the same for (peri)menopausal women) |

## Harm findings found (required search)

| Harm | Source | Magnitude |
|------|--------|-----------|
| Combined estrogen + medroxyprogesterone: stroke RR 1.39 (1.09–2.09); VTE RR 2.03 (1.55–6.64); breast cancer RR 1.27 (1.03–1.56); gallbladder RR 1.64 | `BofillRodriguez2025CochraneHT` | Guideline tier. Only ~30% of trial participants aged 50–59; mean age >60; estimates rest largely on oral formulations |
| Oestrogen-only: stroke RR 1.33 (1.06–1.67); VTE RR 1.32 (1.00–1.74); gallbladder RR 1.78; fractures RR 0.73 (protective); breast cancer RR 0.79 (0.61–1.01) | `BofillRodriguez2025CochraneHT` | Same cohort caveats |
| MHT cardiovascular benefit/risk profile with initiation-timing dependence | `Gu2024MHTCV` | Constrains any estradiol-as-cognitive-intervention proposal |
| Stimulant/lisdexamfetamine side effects in midlife women post-RRSO; more side effects endorsed on active drug | `Metcalf2024LisdexamfetamineRSO` | RCT-level, short exposure, BRCA-risk population |
| ADHD medication CV safety: cardiac arrest/tachyarrhythmia RR 1.60 (0.94–2.72) not significant; older adults 1.59 (0.62–4.05) | `Zhang2022ADHDMedCV` | "a modest risk increase could not be ruled out, especially for the risk of cardiac arrest or tachyarrhythmias" is the authors' own limit (verbatim from the filed abstract; an earlier draft paraphrased it as `modest increase cannot be excluded`, in backticks, which is the form for wording the paper does not print) |
| Stimulant prescribing in perimenopause requires cardiovascular monitoring per expert consensus; NO RCTs in (peri)menopausal women | `Wynchank2026ADHDPerimenopauseMx` | Authors have a commercial COI (ADHD Powerbank founder) |

## Shared-cohort overlap flags (non-independence)

- `JakobsdottirSmari2025PerimenopADHD` (Iceland STRESS-Gene cohort) and
  `Zhang2022ADHDMedCV` (Swedish register + Swedish pharma registers, co-author
  Larsson) draw on overlapping Scandinavian register infrastructure and share a
  co-author (Henrik Larsson). **Treat as non-independent for any pooled
  meta-analytic claim.**
- `Haavisto2026LateDiagnosedADHD` (Finnish Care Register) and
  `Noppari2026D2AutismPET` (Turku/Finland imaging) are Finnish; the ADHD
  prevalence and imaging findings in `Noppari` are not from the Haavisto cohort.
  No cohort sharing, same national ascertainment system.
- `Metcalf2024LisdexamfetamineRSO` (Penn/ORMC, NCT03187353) and
  `Andy2024MHTCognitionMeta` / `Mosconi2017PerimenopauseBioenergetic` (Weill
  Cornell, Mosconi) are separate cohorts; Mosconi appears as a co-author on
  `Andy2024MHTCognitionMeta`, so the Andy meta-analysis and Mosconi 2017 are
  **author-overlapping** and must not be counted as two independent
  replications.
- `Hendrix2025AdrenergicDysfunction` and `Polli2022COMTCFSFM` share authorship
  (Polli, Hendrix, Ickmans, Nijs, Godderis) and VUB cohort samples:
  **non-independent**, count as one body of work.
- All of Us is not used by any included paper; no All-of-Us overlap applies.

## Inclusion / exclusion record

Included 20 (see `literature-summary-adhd-menopause-dopamine-midlife-2026-12-09.md`).

Screened and **excluded** (with reasons):

| Candidate | Reason |
|-----------|--------|
| Sibley 2018, Asherson 2019 (late-onset ADHD debate papers) | Already in bib as `Sibley2018lateonsetADHD`, `Asherson2019lateonsetADHD`; prior-cycle content |
| ADHD→dementia cohort replications (Swedish register, Korean register, UK Biobank) | Excluded by instruction; already integrated as `@sec:adhd-late-life-dementia` |
| Restless-legs × menopause studies (QC6, 56 hits) | Mechanism is iron/sensory-motor, not dopaminergic-substrate relevant to the cycle claim |
| Menopause × brain-age MRI studies (QC5) | Structural ageing, no dopaminergic or energetic measure; F4 covered by Mosconi FDG-PET |
| `Herborg2026DATDeficiencyADHD` (PMID 41591817, JCI) | Mouse DAT-deficiency model, not human in-vivo evidence for the cycle claim; recorded as screened-not-included |
| `Callahan2025AgeCognitiveADHD` (PMID 41126935) | Age-stratified cognitive profile in ADHD without midlife/hormonal strata; recorded as screened-not-included |
| POTS × menopause HRT clinical review (PMID 41753164, J Clin Med 2026) | Content already carried by `Blitshteyn2026POTSmenopause` |
| Estradiol–D2 striatal animal studies (QL2, 16 hits) | Mechanism already cited in-book via `Petersen2021D2estradiol` |
| Midlife caregiving/multitasking cognition studies (QF3a, 465 hits) | Non-clinical social-load literature; supports F2 narrative only, no clinical effect sizes |
| OSA × ADHD misdiagnosis (QN4, 97 hits) | Relevant to F2, but no midlife female sample; flagged for a future sleep-specific cycle |

## Coverage declaration

Search depth: **55 logged PubMed queries** (4 rounds; the query table has **57** rows — 55 PubMed
query rows plus 2 grey-literature rows, each PubMed row carrying a distinct `Q…` id; the raw
`esearch` outputs were written to `/tmp` at run time and are **not filed**, so this table is the record) + 2 grey-literature pages, 2015–2026, humans, English.
**Screened: 1,348 title/abstract records** — the sum of the table's Screened column over its 57
rows, measured 2026-12-11 by parsing the table with its header row to locate the column, then
summing with three engines: `LC_ALL=C.UTF-8 qalc`, `bc`, `awk` — all three print **1348**.
**Composition of the column (measured 2026-12-11, same header-column parse, 57 rows asserted):**
the column carries **two conventions**. **21 rows** show Screened == Hits — the hit-proxy
convention (`full scan`), summing **435** = 32.27002967 % of the total
(`LC_ALL=C.UTF-8 qalc "435/1348*100"`); **34 rows** show Screened < Hits, my recorded
title-scan depth, summing **910**; 2 rows are the grey pages and carry 3 records between them
(`2` + `1`), and `LC_ALL=C.UTF-8 qalc "910+435+3"` = **1348**. The earlier `913` was computed as
`1348-435` and therefore counted those 3 grey records as recorded-scan depth (G0 round 12b,
2026-12-11: the sum of the 34 rows is 910, measured from the same parse). **29 rows
print Hits above the `retmax 60` retrieval cap stated above** (QA1 64/64, QA3 67/40, QA4 82/30,
QB2 304/30, QB4 773/60), so their screening is a scan of a retrieved subset, not of every hit.
**Wherever 1,348 is used as a bound, this composition travels with it**: 1,348 counts records
looked at under two conventions, and the recorded-scan part is **910** (435 hit-proxy + 3 grey).

**Three numbers in this declaration have been wrong. The trace is printed here.** (a) The line
printed 1,345 for eight rounds; the column sums to 1,348. (b) At round 6 an auditor computed 1,348
and this log recorded that as *the auditor's* arithmetic error; the verdict was backwards — the
auditor's 1,348 is right and the log's 1,345 was wrong. (c) At round 9 I re-measured the total to
1,308 and propagated it into the plan, the synthesis and the record. That measurement was mine and
it was wrong. Cause, with its composition measured: a row-id regex (`^[A-Za-z]*\d+$`) silently dropped the two rows whose ids end in a letter — `QF3a` (465 hits, 20 screened) and `QF3b` (74 hits, 20 screened). The **Screened** difference is entirely those two rows: 1,348 − 1,308 = 40 = 20 + 20 (`qalc`). The **Hits** difference is 5,946,187 − 5,945,639 = **548** = 465 + 74 + 9 (`qalc`), where the 9 is four **bold** Hits cells my round-9 parser rejected as non-numeric (`QN2` 2, `QL9` 5, `QL10` 2, `QL11` 0), leaving 49 numeric cells instead of 55. An earlier version of this trace attributed the whole −40 to the dropped rows *and* the bold cells: the bold cells are Hits cells and contribute nothing to the Screened column. Rule taken: parse a table by its **header
columns**, and assert that the parsed row count equals the declared row count before trusting a sum.

The Hits column sums to **5,946,187** over its 55 numeric cells (`qalc` and `bc`), with two
non-numeric cells (`2 pages`, `1 page` — the grey rows). **Composition, printed 2026-12-11
(G0 round 11): the single widest query, QB8, is 5,938,547 of that total — 99.87151430 %
(`LC_ALL=C.UTF-8 qalc "5938547/5946187*100"`), and QB8 is the row this table marks
`query malformed, count unusable`. The other 54 numeric query rows together sum to 7,640
(`LC_ALL=C.UTF-8 qalc "5946187-5938547"`).** So the cycle's **search volume** is stated as
**7,640 hits over 54 queries**; 5,946,187 is the raw column sum and is printed only with the
QB8 composition attached. An earlier line printed 5,940,111, which no cell prints. Total hits
is not a measure of screen depth, so no reading in this cycle uses it. (G0 round 5: this line said `~60 queries` and
`~1,700 screened`; neither is derivable from the table, so both are withdrawn.)
Included: 20 papers + 1 grey-literature item.

**Search base (definition, added 2026-12-10 at G0 round 7).** The phrase `this cycle's search base` is
named as a bound **64 times** across this cycle's records (measured 2026-12-11 by counting the phrase literally in each record — the phrase is the one this sentence names
in backticks above: plan 8, synthesis 17, summary 15, guide 6, appendix **cycle section 16**, log 2 (this sentence and the one above it),
registry 0 — that is **62 in scope**; the whole appendix file prints 18, and the 2 extra sit at appendix-h:9059 and :9064,
above the cycle section header, in the region this cycle's scopes exclude. The earlier headline of 60 counted them under a
label that excluded them; the earlier `50 times` did not reproduce at all (its parts summed to 48) and is withdrawn. The earlier `50 times` did not reproduce (its own parts summed to 48) and is withdrawn — **12 of them inside published
appendix replication fields** — and until now it was defined nowhere. A bound that is never defined bounds
nothing, so it is defined here, once:

- **In the base:** the 55 logged PubMed queries of this log (NCBI E-utilities `esearch` → `esummary` →
  `efetch`), run 2026-12-09, humans, English, 2015–2026, and the 1,348 title/abstract records screened
  from them — the screened set counted under two conventions (910 recorded-scan records + 3 grey + 435
  hit-proxy `full scan` rows; composition printed above), so a bound stated over the base is a
  bound on **this log's queries at this log's depth**, not on the literature. Full text was retrieved by the channels listed under PDF retrieval (curl for open-access,
  BrowserOS neo for PMC and publisher pages). The two grey-literature pages (Geneva colloquium, Booth's
  session notes) are in the base as grey items.
- **Not in the base:** the **Cochrane Library as a search platform** — no Cochrane Library search was run.
  `@BofillRodriguez2025CochraneHT` entered this cycle through a PubMed query and was fetched from
  PMC12658958; its own 24 studies, 45,660 participants and its 26 September 2024 search date are **the
  review's base, not this cycle's**. Also out: EMBASE, PsycINFO, Web of Science, Scopus;
  ClinicalTrials.gov and the WHO ICTRP; reference-list and citation-list mining; non-English literature;
  LMIC-indexed journals; and everything in `Not searched (out of scope this cycle)` below.
- **What the bound licenses:** a statement that no second body, trial, cohort or replication was
  *retrieved* in this 55-query PubMed set. It does not license `first`, `only`, `no … exists`, `the only
  randomized test`, or any systematic-coverage claim. `ops/scripts/replication_scope_audit.java` enforces
  that a coverage universal names a bound, and its `--base-file` option checks that the bound it names is
  defined on this page.

**Coverage claim — what is and is not established:**

- **Fully searched *within this cycle's 55-query PubMed base* (55 queries, 1,348 records
  screened under the two conventions above; EMBASE, PsycINFO, Web of Science, Scopus and
  registry searches are **not** in the base, per the block above):** menopause/perimenopause × ADHD in women; late-diagnosed /
  late-manifestation ADHD; MHT cognition RCT syntheses; MHT cardiovascular and
  thromboembolic harm; ADHD-medication cardiovascular safety; oophorectomy →
  Parkinson disease; DAT/D2 human imaging in ADHD and autism; adrenergic/COMT
  measures in ME/CFS and FM.
- **Thin by evidence, not by search:** any *randomized* test of the hormonal ADHD
  claim. `estrogen therapy AND ADHD AND (trial)` returned 2 records and neither is an RCT.
  Wynchank & Kooij 2026 state explicitly that no RCTs exist for (peri)menopausal
  women. The cycle's F1 framing therefore rests on one observational cohort
  (n=535 of the 5,392 respondents — the exposed subgroup, self-reported ADHD; the full cohort is `synthesis:61`'s 5,392), one positive crossover RCT in surgically menopausal women in
  whom **an ADHD diagnosis was exclusionary** (`Metcalf2024LisdexamfetamineRSO.pdf` :112),
  and expert consensus. The wording `without an ADHD diagnosis requirement` is withdrawn here:
  it is true of the entry criteria and inverted in effect.
- **Not found at all *in this cycle's base* (documented gaps — an upper bound on these 55
  queries, not on the literature: two reviews filed by this cycle searched wider bases, e.g.
  @Osianlis2025ADHDSexHormones searched Ovid MEDLINE + Embase + PsycINFO 1980–Jan 2025):**
  `(estradiol OR estrogen) AND platelet
  mitochondrial AND chronic fatigue` → 0 records; direct dopaminergic testing in
  ME/CFS → 2 records: the Aregawi CSF bioprofile (negative in its dopaminergic arm) and a fibromyalgia PET review (a different condition, not a second ME/CFS test).
- **Not searched (out of scope this cycle):** testosterone-based ADHD modulation
  in women; thyroid–catecholamine interaction; non-US/non-Scandinavian midlife
  female ADHD cohorts (the available literature is Scandinavian, Japanese,
  Finnish, UK); all ADHD→dementia association work; the Cochrane Library as a
  search platform; EMBASE, PsycINFO, Web of Science, Scopus; ClinicalTrials.gov and
  the WHO ICTRP; reference-list and citation-list mining; non-English literature.
  See `Search base (definition)` above.
- **Geographic/population bias to declare:** the positive perimenopause–ADHD
  evidence is Icelandic (one cohort, self-reported diagnosis). The null is British
  (one cross-sectional sample, existing diagnoses). No low- or middle-income
  country data was found in these queries.

## Overage justification (target 5–15 papers, 20 delivered)

20 entries were filed, above the 15 target. Reason: three classes of entry are
mandated by the cycle contract and each carries at least two papers — the harm
search (HRT thromboembolic/stroke + stimulant CV safety + MHT CV: 4 papers),
the null/contradiction search (4 nulls + 2 contradicting systematic reviews:
6 papers), and the indirect biochemical-link completion (adrenergic/COMT
ME/CFS-side pair: 2 papers). Removing any class would break a mandated
deliverable. Every mandated class is represented; no paper is included that
duplicates another framing. The 20 split as: F1 support 5, F2 support 2,
F3 null/contradiction 7, F4 energetic 2, dopaminergic-substrate direct tests 3,
indirect-link completion 2 (overlapping counts: Hendrix serves both F4 and the
link chain, Metcalf serves both F1 and the harm class).

## PDF filing status

| Key | PDF on disk | pdftotext title check | Source |
|-----|-------------|----------------------|--------|
| JakobsdottirSmari2025PerimenopADHD | yes, 28 p | pass | PMC12538516 via BrowserOS neo |
| Chapman2025ADHDMenopauseNull | yes, 39 p | pass | PMC12569137 via BrowserOS neo |
| Osianlis2025ADHDSexHormones | yes | pass | PMC12145478 via BrowserOS neo |
| Camara2022SexHormonesADHD | yes, 12 p — **publisher landing page, not full text** | title present, body paywalled | Springer (paywall). **PDF unavailable — Springer paywall; abstract-only** |
| Gleason2024KEEPSContinuation | yes, 21 p | pass | PLOS Med (OA) via curl |
| Andy2024MHTCognitionMeta | yes, 24 p + supplementary filed 2026-12-11 (Supplementary Tables DOCX; e-Figures 1–10 PDF, 10 p) | pass | Frontiers (OA) via curl; supplementary from the Frontiers CDN via curl (`data.frontiersin.org` returns a JS page, the CDN host serves the file) |
| Mosconi2017PerimenopauseBioenergetic | yes, 16 p | pass | PLOS One (OA) via curl |
| Sasaki2022LateManifestationADHD | yes, 24 p | pass | PMC9128193 via BrowserOS neo |
| Haavisto2026LateDiagnosedADHD | yes — **publisher landing page, not full text** | title present | Taylor & Francis (paywall). **PDF unavailable — T&F paywall; abstract-only** |
| Ali2024OophorectomyPD | **no PDF** | n/a | Elsevier ScienceDirect bot challenge (`Heath Advance` challenge page returned for the DOI). **PDF unavailable — Elsevier bot challenge; abstract-only** |
| Itagaki2024DATDrugNaiveADHD | yes | pass | PMC11114433 via BrowserOS neo |
| Oya2026MethylphenidateDATNET | yes | pass | PMC12757760 via BrowserOS neo |
| Noppari2026D2AutismPET | yes | pass | PMC12860854 via BrowserOS neo |
| Wynchank2026ADHDPerimenopauseMx | yes, 32 p | pass | PMC13149623 via BrowserOS neo |
| BofillRodriguez2025CochraneHT | yes, 7.2 MB | pass | PMC12658958 via BrowserOS neo |
| Metcalf2024LisdexamfetamineRSO | yes | pass | PMC11702344 via BrowserOS neo |
| Zhang2022ADHDMedCV | yes | pass | PMC9685490 via BrowserOS neo |
| Gu2024MHTCV | yes | pass | PMC10804786 via BrowserOS neo |
| Hendrix2025AdrenergicDysfunction | **landing page, not full text** (13 p) | title check pass; body markers Introduction / Discussion / Table 1 / Figure 1 = 0 | Wiley Online Library page via BrowserOS neo — `pdfinfo` Title ends `… - Wiley Online Library` (file metadata, not the paper's words), Producer Skia/PDF m155; 3 of 20 papers are landing pages (Camara2022, Haavisto2026, Hendrix2025), so 16 of 20 are full text |
| Polli2022COMTCFSFM | yes | pass | PMC9598022 via BrowserOS neo |

Title check method: `pdftotext <file> - | tr '\n' ' ' | tr -s ' ' | grep -ic
`<paper title>` → 1+ for every filed PDF. Line-broken titles required the
whitespace-normalized form (a naive grep returned 0 for 8 papers and was
re-run; all 8 then passed).

Publisher landing-page PDFs (`Camara2022SexHormonesADHD`,
`Haavisto2026LateDiagnosedADHD`) contain the paper title and metadata, not the
full article. They are marked as **abstract-level** in the bib `note` field where
applicable, and counted as **not full-text filed** in the Status line count of
16/20 full-text PDFs (3 landing pages, Ali2024 has no PDF at all). G0 round 9 (2026-12-11)
applies this rule to `Hendrix2025AdrenergicDysfunction` as well: its filed PDF is the Wiley
Online Library landing page.

Key-name correction: the PubMed first author of PMID 38263123 is **Gu Y**, not
Zhang. The key was renamed from `Zhang2024MHTCV` to `Gu2024MHTCV` before the bib
append, and the Literature folder and files were renamed to match
(`Literature/treatments/Gu2024MHTCV/Gu2024MHTCV.pdf`).

## Conference notes (grey literature — not primary evidence)

Source: Stéphanie Booth's write-up of Dora Wynchank's talk at the 8th Francophone
ADHD Colloquium, Geneva, 26–27 September 2024.
URLs: the Geneva colloquium programme page and Booth's notes page (see
scrape-registry entry).

Content captured (attributed to Wynchank's talk as reported by Booth):

- Hormonal fluctuations, oestrogen in particular, have a direct effect on
  dopamine and must be taken into account in both the diagnosis and the treatment
  of ADHD. Oestradiol is described as the most potent oestrogen and the one that
  acts on dopamine.
- Three "critical" oestrogen-decline windows are named: premenstrual,
  post-partum, perimenopausal.
- Perimenopausal women with ADHD report about 3× more anxiety, depression,
  vasomotor symptoms, and sexual dysfunction than women without ADHD.
- Symptoms are described as emerging from the mid-40s.
- ADHD is reported as a risk factor for post-partum depression (57% vs 13–19%).
- The peak of new ADHD diagnoses coincides with perimenopause/menopause.
- A luteal-phase SSRI response is described as rapid; psychostimulant dose may be
  raised during the symptomatic cycle phase.
- HRT is presented as a replacement strategy.
- PCOS and endometriosis are reported as elevated in ADHD.
- Mirena (levonorgestrel IUS) is reported to worsen depressive ADHD symptoms,
  mechanism unclear.
- Booth states that no breastfeeding/ADHD studies exist, per Wynchank.

**Evidence weight:** conference notes, second-hand, and explicitly incomplete
(Booth arrived mid-session and took notes on a phone). Cite as clinical-experience
report / conference notes only. The quantitative items above are **not**
independent evidence: the perimenopausal symptom excess is the same presenter's
work that appears as the peer-reviewed cohort `JakobsdottirSmari2025PerimenopADHD`,
and the post-partum depression figure has no citable source in the notes.

## Scrape registry

Checked `registry/scrape-registry.md` (1,722 lines) before scraping: neither the
Geneva colloquium page nor Booth's notes page was registered. Registry entries
for this cycle are appended in `registry/scrape-registry.md`.
