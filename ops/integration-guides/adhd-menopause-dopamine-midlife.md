# Integration Guide: adhd-menopause-dopamine-midlife (Phase 1 output)

Date: 2026-12-09. Prepared by: literature-integrator (Phase 1).
Plan: `ops/plans/adhd-menopause-dopamine-midlife-integration-plan.md`
Search log: `ops/research/search-log-adhd-menopause-dopamine-midlife-2026-12-09.md`
Per-paper scoring: `ops/research/literature-summary-adhd-menopause-dopamine-midlife-2026-12-09.md`

**This agent did not edit any chapter file.** All 20 bib entries carrying `research_stream` and the 20 appendix-H blocks (19 papers + the labelled grey-literature block) are already on disk. The main session writes the chapter content below.

## Bib keys produced (awk-extracted from the bib files — paste-ready)

```
JakobsdottirSmari2025PerimenopADHD     Chapman2025ADHDMenopauseNull
Osianlis2025ADHDSexHormones            Camara2022SexHormonesADHD
Gleason2024KEEPSContinuation           Andy2024MHTCognitionMeta
Mosconi2017PerimenopauseBioenergetic   Sasaki2022LateManifestationADHD
Haavisto2026LateDiagnosedADHD          Itagaki2024DATDrugNaiveADHD
Oya2026MethylphenidateDATNET           Noppari2026D2AutismPET
Ali2024OophorectomyPD                  Wynchank2026ADHDPerimenopauseMx
BofillRodriguez2025CochraneHT          Metcalf2024LisdexamfetamineRSO
Zhang2022ADHDMedCV                     Gu2024MHTCV
Hendrix2025AdrenergicDysfunction             Polli2022COMTCFSFM
```

Routing: `endocrine-reproductive.bib` 7 · `neurology-comorbidities.bib` 5 ·
`treatments.bib` 5 · `epidemiology.bib` 1 · `neuroinflammation.bib` 1 (`Hendrix2025AdrenergicDysfunction`) ·
`genetics-epigenetics.bib` 1 · `autonomic-cardiovascular.bib` **0** (round 6 counted the
`research_stream` fields: the file names no entry of this cycle). Every entry carries `certainty`,
`tier`, `research_stream = {adhd-menopause-dopamine-midlife}` and a long `note`
with the effect sizes.

Existing keys to reuse, **do not re-add**: `Aregawi2026Noradrenergic`,
`Liu2026VMAT2longcovid`, `Kay2025stimulantarousalreward`, `Volkow2011adhddopamine`,
`Farhat2025CVsafety`, `Hennissen2017CVmeta`, `Blitshteyn2026POTSmenopause`,
`Gkouvi2026fibromyalgiaMenopause`, `Zaitsu2007estradiolMastCell`,
`Petersen2021D2estradiol`, `Sellers2015estrogenSynaptic`, `Mosconi2013GlucoseAD`,
`Swerdlow2014MitoCascadeAD`, `boneva2015menopause`, `Sibley2018lateonsetADHD`,
`Asherson2019lateonsetADHD`, `Moffitt2015adhdadult`, `Breda2020adhdrecall`.

## Non-duplication (binding)

The ADHD→dementia association is prior-cycle content at
`@sec:adhd-late-life-dementia` (`@hyp:adhd-dementia-risk`,
`@lim:adhd-dementia-confounding`). Cross-reference; do not restate.
`@Sasaki2022LateManifestationADHD` is the **opposite-direction** mimicry finding
and belongs in differential diagnosis, not in that section.

## Pairing rules (mandatory — prevents overclaim)

| Always together | Why |
|-----------------|-----|
| `@JakobsdottirSmari2025PerimenopADHD` + `@Chapman2025ADHDMenopauseNull` | Positive cohort PR 1.80 (1.64–1.98) vs FDR-corrected null in an independent sample. Citing one without the other is an overclaim |
| `@Osianlis2025ADHDSexHormones` + `@Camara2022SexHormonesADHD` | "Suggestive" 11-study review vs "contradicting information" 4-study review; both state menopause is unstudied |
| `@Metcalf2024LisdexamfetamineRSO` + `@Zhang2022ADHDMedCV` + `@Wynchank2026ADHDPerimenopauseMx` | Positive stimulant RCT (n=69; **ADHD diagnosis was exclusionary**, filed PDF:112, so the response is not an ADHD response) + null/uninformative CV safety + consensus that there are `no randomised controlled trials specific to (peri)menopausal women` — the review's own words, not the cycle's coverage claim (this cycle retrieved 2 estrogen-ADHD trial records, neither an RCT) (`@Wynchank2026ADHDPerimenopauseMx`, the paper's words; this cycle's `estrogen therapy AND ADHD AND (trial)` search: 2 records, neither an RCT), with the authors' commercial COI. The scoped form is the paper's own words; the shorthand `no RCTs exist` is the cycle's, not the paper's, and this row's own first item is a randomised crossover trial in surgical menopause (n=69) |
| `@Gleason2024KEEPSContinuation` + `@Andy2024MHTCognitionMeta` + `@BofillRodriguez2025CochraneHT` | Cognitive null + timing-dependent effects incl. an MMSE decline signal + guideline-tier stroke/VTE/breast-cancer risk. No hormone recommendation may be written without all three |
| `@Itagaki2024DATDrugNaiveADHD` + `@Noppari2026D2AutismPET` + `@Aregawi2026Noradrenergic` | Two positive dopaminergic imaging findings (n=20, n=16 males) balanced by the direct ME/CFS CSF null on the dopaminergic pathway |
| `@Hendrix2025AdrenergicDysfunction` + `@Polli2022COMTCFSFM` | **Candidate bridge, not a closed chain** (G0 2026-12-09: the phrases `chain closure` and `chain closed` are withdrawn and on this cycle's ban list, so this row uses neither; the bridge is stated as a candidate with its gap named): the ME/CFS end is documented, the estradiol → COMT end has **0 included papers** (QA5 58/30/0, QL8 67/20/0) and **no stated sign**; COMT metabolises dopamine, noradrenaline and adrenaline, so a COMT result cannot adjudicate between the arms. Shared-authorship/VUB-sample non-independence stated: one body, not two replications |

## Placement 1 — ch21 female reproductive axis (primary home)

**File:** `src/main/typst/mecfs/part2-pathophysiology/ch21-female-reproductive-axis/sec-03-perimenopause-and-menopause/`
new `subsec-03-perimenopausal-dopaminergic-exacerbation/` + `#include` in the
section aggregator (per the plan's Phase 3 target map).
**Environment types (G0 2026-12-09 — `## Active Caps` in the plan govern; the Phase-1 list below is superseded):**
`speculation` / `open-question` (F1 mechanism, capped), `limitation` (F3 nulls, evidence boundaries),
`speculation` (F4 between-stage observation), `warning-env` / `practical-warning` (MHT and stimulant
harm magnitudes), `clinical-finding` (**measured sources ≥0.60 only, with no exemption** — the checklist-#6
clinical-consensus route was withdrawn at G0 round 3: skill:748 is conjunctive and the preclinical limb is
unretrievable). `Hendrix2025AdrenergicDysfunction` at its corpus value 0.65, labelled a **parallel positive
finding**, not a constraint. `Aregawi2026Noradrenergic` is cited at **0.60**, with its scheme operands stated: cap 0.65 (non-randomized-cross-sectional) × weight 1.00 (ME/CFS patients directly), raw 0.60 assigned as a judgment (`qalc "0.60*1.00"` = 0.60); design-limited under the ceiling rule, and the `0.60 = narrow single-site small-n imaging` weight band is **not** its derivation (Aregawi is CSF, not imaging). Its bib 0.90 is a legacy annotation and is not a container value.
**`#hypothesis`, `#fhypothesis`, `#achievement` and `#prediction` are FORBIDDEN for the contested mechanism** —
so the sample blocks below, written before G0, are shown in their permitted form.
**Rationale:** the plan names this the primary home, beside
`@hyp:fra-estrogen-mastcell-axis`, and the three standing limitations
`@lim:fra-reverse-causation` (0.50), `@lim:fra-null-incidental` (0.45),
`@lim:fra-model-overreach` must not be outrun.

```typst
#speculation(title: [Perimenopausal estradiol withdrawal unmasks an attention/energy phenotype in midlife women])
[
Estradiol modulates dopaminergic signalling (tyrosine hydroxylase, D2 receptor
density, MAO, COMT) and mitochondrial bioenergetics. Population evidence: women
with ADHD report a total Menopause Rating Scale symptom score of 18.0 vs 13.0,
with the gap widest at ages 35–39, and severe perimenopausal symptoms in 54.2%
vs 30.1% (PR 1.80, 95% CI 1.64–1.98) @JakobsdottirSmari2025PerimenopADHD.

*Competing reading:* in an independent sample of 656 women aged 45–60, ADHD
diagnosis had no main effect and no diagnosis-by-menopause-stage interaction on
menopausal complaints after FDR correction; the authors attribute the
divergence to symptom attribution @Chapman2025ADHDMenopauseNull. The systematic
reviews agree that menopause is not yet studied @Osianlis2025ADHDSexHormones and
that the available studies "present contradicting information"
@Camara2022SexHormonesADHD. No randomized trial of estrogen for ADHD symptoms was retrieved in this cycle's search base
exists @Wynchank2026ADHDPerimenopauseMx.

*Falsifiable prediction:* in a cohort of women with ME/CFS, symptom onset should
cluster in the perimenopausal window, and perimenopausal patients should show
lower platelet cytochrome-oxidase activity than premenopausal patients.

*Consequence:* if the window is real, midlife-onset ME/CFS in women has a named
endocrine transition to measure — not an incidental life-stage coincidence.
(Certainty: 0.45 — capped by the null above; do not exceed 0.50 while
`@lim:fra-null-incidental` stands. Container is `#speculation`, not `#hypothesis`: the cycle's
Active Caps forbid the hypothesis class for this mechanism, and the row must name its falsifier.)
]
```

```typst
#speculation(title: [The perimenopause is a neuroenergetic transition, not only a dopaminergic one])
[
In 43 clinically and cognitively normal women aged 40–60, both perimenopausal and
postmenopausal groups showed reduced cerebral glucose metabolism in
Alzheimer-vulnerable regions, correlated with reduced platelet mitochondrial
cytochrome-oxidase activity (p \< 0.001), with a biomarker gradient post \> peri
\> pre (p \< 0.001) after matching for APOE4 @Mosconi2017PerimenopauseBioenergetic.
This is the same peripheral mitochondrial readout this book uses in ME/CFS.

*Consequence:* the midlife cognitive-energy drop in women has a measurable
bioenergetic signature that does not require a dopaminergic hypothesis — which is
why the axis can be stated for ME/CFS without settling the ADHD debate.
(Certainty: **0.42** — raw 0.70 × population weight 0.60, the narrow single-site small-n imaging band,
corrected at G0 2026-12-09 from 0.53; single study, n=43, cross-sectional **between stages**, no estradiol
level measured against the gradient, no replication of the stage gradient in this cycle's search base.)
]
```

## Placement 2 — ch25 dopamine convergence node

**File:** `.../ch25-mechanistic-cascade-tracing/sec-09-cross-hypothesis-convergence-patterns/subsec-01-the-dopamine-convergence-node/`
**Environment:** append to the existing node list (contributing hypothesis +
probe). Node cert 0.35 is **structural, not empirical** — inherit that discipline.
**Content:** perimenopausal estradiol withdrawal as an upstream dopaminergic
driver, with the **adrenergic-dominance constraint**:

```typst
// append into the existing node list, matching its table/probe format
Contributing driver — estradiol withdrawal (midlife women):
  upstream: menopause-stage estradiol decline → COMT and catecholamine clearance
  evidence: @Hendrix2025AdrenergicDysfunction (ME/CFS at rest: adrenaline SMD 0.49
    [0.31–0.67], β1-AR SMD 0.79 [0.06–1.52]; exercise-induced COMT SMD 0.42
    [0.03–0.81]); @Polli2022COMTCFSFM (COMT methylation/expression in CFS and FM)
  constraint: in this cycle's search base the adrenergic arm has a substantial peripheral
    measured literature in ME/CFS @Hendrix2025AdrenergicDysfunction; the dopaminergic arm in
    ME/CFS has one central test, and it is **normal** @Aregawi2026Noradrenergic, with no
    imaging study of dopaminergic tone in ME/CFS in the retrieved set
  confound: stimulant treatment lowers measured DAT and NET @Oya2026MethylphenidateDATNET,
    so medicated cohorts cannot be pooled with drug-naive ones
  probe: cycle-phase (or menopause-stage) stratification of platelet COMT and
    plasma adrenaline in the existing ME/CFS cohorts
```

## Placement 3 — ch14d cross-disease (after `@lim:adhd-dementia-confounding`)

**File:** `.../ch17-speculative-hypotheses/ch14d-cross-disease.typ`, inside
`@sec:adhd-late-life-dementia`.
**Environment types:** `limitation` + `clinical-finding`. **Do not restate**
`@hyp:adhd-dementia-risk` / `@lim:adhd-dementia-confounding`.

```typst
#limitation(title: [Midlife "late-onset" ADHD is a contested category — mimicry runs both ways])
[
This section treats ADHD as an upstream exposure. Two findings run the opposite
direction. In a Japanese dementia clinic, 7 of 446 consecutive patients (1.6%)
first suspected of Alzheimer's disease were ultimately diagnosed with ADHD —
predominantly inattentive, younger than the clinic population, with a stressful
life event before manifestation; the authors propose "late-manifestation" ADHD in
the dementia differential @Sasaki2022LateManifestationADHD. In a Finnish register
follow-up of 508 adolescent inpatients, the late-diagnosed ADHD group (n=55,
female-predominant) reported FEWER adolescent ADHD symptoms than the no-ADHD
group and carried more comorbidity; female sex with anxiety raised the odds of a
late diagnosis @Haavisto2026LateDiagnosedADHD.

*Consequence:* a new ADHD label after 50 cannot be read as a lifelong exposure
without childhood evidence, so the ADHD→dementia association and the
mimicry pathway must be reported as two separate, competing readings.
(Certainty: 0.38 and 0.45; n=7 and n=55; no replication retrieved in this cycle's search
base, which was not systematically searched for replication.)
]
```

## Placement 4 — ch10 endocrine sex-hormone mechanisms (bridge only)

**File:** `.../ch10-endocrine/sec-03-sex-hormones-and-gender-differences/subsec-03-mechanisms-of-sex-hormone-influence-on-me-cfs.typ`
One bridging paragraph + `@sec:` cross-reference to the ch21 subsection. Cite the
indirect-link chain, with the **documented gaps stated**:

- estradiol → tyrosine hydroxylase/dopamine synthesis: 182 PubMed records on the
  mechanism side; `tyrosine hydroxylase AND (ME/CFS OR CFS)` → **5**, none adequate
- estradiol → COMT: 67 records retrieved, 20 screened, **0 included** (QL8), **no stated sign**; the ME/CFS end (COMT methylation/expression altered in CFS/FM) is documented by `@Hendrix2025AdrenergicDysfunction` + `@Polli2022COMTCFSFM` (18 records) — **one end documented, the estradiol end unmeasured**, which is the gap this placement must state (plan:63)
- estradiol → brain glucose / mitochondrial complex I: 401 and 49 records,
  containing `@Mosconi2017PerimenopauseBioenergetic`;
  `(estradiol OR estrogen) AND platelet mitochondrial AND chronic fatigue` → **0 records**
- `dopamine AND (ME/CFS OR CFS) AND (CSF OR PET)` → **2 records**, one of them the
  negative `@Aregawi2026Noradrenergic`

Write these as search results, not as biological facts.

## Placement 5 — ch23 comorbidity management (treatment content → safety gate)

**File:** `.../part3-treatment/ch23-symptom-management/sec-01-comorbidity-management/adhd-screening-and-nonstimulant/`
**Environment:** `clinical-finding` + `warning-env` (or `practical-warning`).
**Phase 3b full safety gate applies.** Required content:

1. Assessment: ask about hormone status and cycle/reproductive stage in the ADHD
   interview for women over 40; symptoms may be cycle-phase dependent
   `@Wynchank2026ADHDPerimenopauseMx` (conference-note provenance for the
   cycle-phase dosing idea: Geneva 2024 colloquium notes — label as such).
2. Evidence gap to quote, not paraphrase: **no RCTs specific to (peri)menopausal women were retrieved in this cycle's search base** (the review states none exist); the figure
   women** `@Wynchank2026ADHDPerimenopauseMx`; menopause `not yet studied`
   `@Osianlis2025ADHDSexHormones`; `estrogen therapy AND ADHD AND (trial)` → 2
   records, neither an RCT.
3. Positive signal, with its limits: randomized crossover lisdexamfetamine after
   risk-reducing salpingo-oophorectomy, n=69, improved total Brown ADD score and
   attention/working memory, **more side effects on active drug**; **ADHD diagnosis was
   exclusionary** (filed PDF:112 — the trial excluded ADHD, so this is a stimulant response in
   midlife women without ADHD); surgical menopause; BRCA-risk population
   `@Metcalf2024LisdexamfetamineRSO`.
4. Harm block (must sit with any recommendation):
   - HRT: stroke RR 1.39 (1.09–1.77 by the text and findings table at mean 5.6 y; the abstract
     prints 1.09–2.09 — a source-internal discrepancy), VTE RR 2.03 (1.55–2.64 by the text
     and findings table, 10 → 20 per 1000; the abstract prints 1.55–6.64), breast cancer
     RR 1.27 (1.03–1.56), gallbladder RR 1.64; oestrogen-only stroke RR 1.33
     (1.06–1.67), VTE RR 1.32 (1.00–1.74); mean trial age >60, only ~30% aged
     50–59 `@BofillRodriguez2025CochraneHT` — **pub7 checked 2026-12-10: the harm
     magnitudes are unchanged** (PMID 42695385; scrape-registry entry dated 2026-12-10).
   - Cognition: MHT has no overall cognitive effect; estrogen–progestogen in
     spontaneous menopause was associated with MMSE **decline** SMD −1.853
     (−2.974 to −0.733) `@Andy2024MHTCognitionMeta`; ~10-year KEEPS follow-up
     shows neither benefit nor harm `@Gleason2024KEEPSContinuation`.
   - Stimulants: no significant CV association overall in 3,931,532 participants;
     female subgroup RR 1.88 (0.43–8.24) uninformative; cardiac
     arrest/arrhythmia 1.60 (0.94–2.72) not significant `@Zhang2022ADHDMedCV`.
   - HRT cardiovascular balance and initiation timing `@Gu2024MHTCV`.
 5. Severity applicability + interactions: write **structurally unrepresented**, never an
    exclusion-criterion claim. No filed source names an ME/CFS severity exclusion: the KEEPS
    PDF lists cardiovascular history (myocardial infarction, angina, congestive heart failure,
    stroke, transient ischemic attack, thromboembolic disease), uncontrolled hypertension,
    smoking >10 cigarettes daily, BMI >35 kg/m², diabetes, dyslipidemia and coronary artery
    calcium ≥50 Agatston units, and prints zero occurrences of `ME/CFS` or `chronic fatigue`
    (the terms, in backticks, are what the cycle searched for). State that the protocols demand
    exertion and clinic visits a severe/very-severe ME/CFS patient cannot complete — an exercise
    protocol plus an orthostatic test (`@Hendrix2025AdrenergicDysfunction`: catecholamines after
    exercise and in an orthostatic test; `peak exercise` is not the paper's term), a 10-year
    follow-up analysing 275 of the 727 original KEEPS participants
    (`@Gleason2024KEEPSContinuation`), risk-reducing salpingo-oophorectomy in BRCA-risk women
    (`@Metcalf2024LisdexamfetamineRSO`), and FDG-PET scanning
    (`@Mosconi2017PerimenopauseBioenergetic`). `@Blitshteyn2026POTSmenopause` is not filed, so
    no POTS protocol claim is made. State that the study populations are not stratified by
    ME/CFS severity, and carry the mandated annotation verbatim: *(Severity applicability:
    unknown — study population not stratified by severity.)* Pregnancy and lactation are out of
    scope, and stimulant cardiovascular monitoring interacts with the common ME/CFS
    co-prescription list (sympathomimetics, thyroid, stimulants for orthostatic intolerance).

## Placement 6 — epidemiology + registry

- `part4-research/ch39-epidemiology-outcomes/`: sex-stratified midlife cognitive
  outcome epidemiology — `@Ali2024OophorectomyPD` (PD RR 1.38, 0.76–2.49,
  I²=89% null; parkinsonism RR 1.80, 1.29–2.52; HRT RR 1.07, 0.92–1.26) as the
  boundary on the estrogen-withdrawal→neurodegeneration claim — it fails to confirm the claim and does not cap it.
- `part4-research/hypothesis-registry.typ`: new dated block
  `= Entries added 2026-12-09: adhd-menopause-dopamine-midlife`, one row per new
  environment, certainties as proposed above.
- `ops/plans/hypotheses-trees/hypotheses-trees.md` + subtree; `ops/queued-topics.md`
  (shared-file ownership per the plan).

## Research gaps to write as `open-question`

1. No direct dopaminergic measurement in ME/CFS: the query
   `dopamine AND (ME/CFS OR CFS) AND (cerebrospinal OR PET)` returns **2** records,
   and the one direct test is negative `@Aregawi2026Noradrenergic`.
2. `(estradiol OR estrogen) AND platelet mitochondrial AND chronic fatigue`
   returns **0** records: the book's platelet-mitochondrial content has never been
   stratified by reproductive stage.
3. No RCT of estrogen or HRT for ADHD symptoms was retrieved in this cycle's search base (2 records, neither a trial).
4. Stimulant cardiovascular safety in women is uninformative, not negative
   (RR 1.88, 0.43–8.24) `@Zhang2022ADHDMedCV`.
5. The perimenopausal-ADHD cohort finding is Icelandic and self-reported; the
   null is British; no low- or middle-income-country body was retrieved in this cycle's search base (replication was not systematically searched).

## Verified file state at handoff

| Item | Count |
|------|-------|
| Literature folders (PDF + `abstract.txt`) | 20, sidecars 20/20, PDFs 19/20 |
| Full-text PDF unavailable | Ali2024OophorectomyPD (Elsevier bot challenge, no OA copy); Camara2022SexHormonesADHD, Haavisto2026LateDiagnosedADHD and **Hendrix2025AdrenergicDysfunction** = landing-page PDFs, abstract-level — **16 of 20 papers are full text** |
| Bib entries appended | 20 across 6 existing files; no new `.bib`; keys awk-verified, surname-capitalized |
| Appendix-H entries appended | 20 `===` blocks in `<sec:bib-adhd-menopause-dopamine-midlife>` (19 papers + the Booth 2024 grey-literature block), counted 2026-12-11. **The 21st cycle paper sits outside that section:** `Hendrix2025AdrenergicDysfunction` keeps its pre-existing block at appendix 9048–9065, because the cycle's duplicate key was merged into it — so it is outside every `--section`/`--appendix` scope this cycle uses, and repairs there are verified by direct read, not by a gate |
| Typst full-document compile | PASS (typst 0.14.2, exit 0) after escaping `p \< 0.001` / `p \< 0.01` |
| Scrape registry | section appended, incl. paywall failures and the wrong-paper PII record |
| git | 29 commits over the cycle base `512d8e17^` (measured `git rev-list --count 512d8e17^..HEAD` at HEAD `a0d03de3`, 2026-12-10); the cycle's records, appendix section, bib entries and gate scripts are committed |

---

## Phase 4 — integration guide (added 2026-12-13, G1 closed)

# Phase 4 integration guide — adhd-menopause-dopamine-midlife

Cycle date 2026-12-09; authored layer closed at G1 on 2026-12-13 (0 CRITICAL, 0 HIGH, no
blocking MEDIUM). This guide is the reader's route into the integrated content: where each
claim lives, what it rests on, how strong it is, and what would falsify it.

## 1. Where the cycle landed

Seventeen containers across six files, and seventeen registry rows mirroring them.

| Location | Label | Container | Certainty |
|---|---|---|---|
| `ch21/…/sec-03/…/subsec-03-perimenopausal-dopaminergic-exacerbation/` | `<sec:fra-perimenopausal-dopaminergic-exacerbation>` | `#open-question` pair (Jakobsdottir/Chapman) | 0.45 = min(0.53, 0.45) |
| same | same | `#open-question` onset clustering | n/a |
| same | same | `#speculation` COMT hinge | 0.47 = min(0.47, 0.65) |
| same | same | `#speculation` energy vs dopaminergic axes | 0.42 = raw 0.70 × weight 0.60 |
| same | same | `#limitation` oophorectomy not neurodegeneration | 0.45 |
| same | same | `#limitation` evidence base 4-11 studies | 0.41 = min(0.41, 0.49) |
| same | same | `#limitation` peripheral not central | n/a |
| `ch21/…/sec-04-hormone-replacement-therapy.typ` | `<sec:fra-hrt>` | `#warning-env` harm base (two source scores, a transfer sentence; no population weight is printed) | 0.60 = min(0.64, 0.60) |
| same | same | `#limitation` no detected long-term cognitive benefit | 0.60 = min over KEEPS/Andy |
| `ch20/…/sec-08-family-8-autonomic-peripheral-nervous-system.typ` | family 8 | `#clinical-finding` peripheral adrenergic excess | 0.65 corpus value |
| `ch07/…/sec-28-prefrontal-executive-energy-adhd.typ` | `<sec:prefrontal-executive-adhd>` | `#limitation` ascertainment (moved here) | 0.60 = min(0.90, 0.60) |
| same | same | `#open-question` dopaminergic substrate vs the ME/CFS null | 0.27 = raw 0.45 × weight 0.60 |
| same | same | `#limitation` stimulant lowers DAT/NET | 0.33 |
| `ch23/…/adhd-screening-and-nonstimulant.typ` | `<subsec:adhd-comorbidity-screening>` | `#limitation` screening, do not treat from it | 0.38 |
| same | same | `#speculation` stimulant response after surgical menopause | 0.53 = raw 0.70 × weight 0.75 |
| same | same | `#limitation` late-manifestation ADHD in the dementia differential (ch23) | 0.38 |
| `ch10/…/subsec-03-mechanisms-of-sex-hormone-influence-on-me-cfs.typ` | — | probing paragraph only | — |
| `ch14d-cross-disease.typ` | `<sec:adhd-late-life-dementia>` | `#open-question` ADHD-to-dementia ascertainment | 0.38 |
| `part4-research/hypothesis-registry.typ` | the cycle block (entries added 2026-12-09) | 17 rows, `class:` present | mirrors the containers |

## 2. The argument in one page

Two direct bodies disagree about whether women with ADHD have a perimenopausal symptom
excess: a population cohort (18.0 vs 13.0; 54.2 % vs 30.1 %; PR 1.80 [1.64–1.98]) and an
independent test (no main effect, no diagnosis × stage interaction, FDR-corrected). The
certainty difference is 0.08, below the 0.15 band rule, so both sides are presented and
neither is weighted. Neither body is in ME/CFS and neither measures a dopaminergic marker.

The mechanism is where the record is thin: the receptor limb has a null direct test
(D2 availability across high/low estrogen), the COMT limb has no ME/CFS measurement
across the transition, and no study in this cycle's search base measures a dopaminergic
marker across the perimenopausal transition in ME/CFS. The only central catecholamine test
(PI-ME/CFS) reports a normal dopaminergic pathway and a central noradrenergic deficiency
(−15.9 [−26.1, −5.7], P = 0.0006) — the opposite sign to the peripheral blood excess, and
never merged with it.

The harm base is the strongest evidence here and is not about cognition: Cochrane's
long-term hormone therapy risks (stroke 1.39, VTE 2.03, breast cancer 1.27 over 24 RCTs,
45,660 participants), carried at 0.60 = min(0.64, 0.60), with the two source scores and a transfer sentence; no
population weight is printed. Clinical guidance
for perimenopausal ADHD is consensus only (0.38), by authors in one body of work with the
cohort and the conference notes.

## 3. Links that must hold (all verified at G1)

- ch21 subsection → `@sec:prefrontal-executive-adhd` (energy home) and
  `@sec:menstrual-cycle-dopaminergic-mast-cell-probe` (`subsubsec-01`, not `subsubsec-05`).
- ch07 pointer → the ch21 subsection; the ascertainment bound physically lives in ch07 and
  is pointed at from ch21 — a cross-chapter container reference. An edit to ch07 that
  deletes it breaks the ch21 claim's bound.
- ch21 subsection → `@sec:fra-hrt` for the harm evidence; the container lives in sec-04.
  Same fragility as above.
- ch23 note → `@subsec:adhd-comorbidity-screening`; the review's sequencing words are quoted in
  ch23 and again in the appendix entry for that review (appendix entries quote their source), and
  nowhere else.
- ch10 → the ch21 subsection, as a pointer that makes no claim of its own.

## 4. What a reader should check before citing the cycle

1. Every certainty prints its operands (`raw × weight`, or `min(legacy, design-limited)`), with two
documented exceptions where the value is the source's own score and the operand is the ceiling it was
checked against: Ali 0.45 (the abstract's four-study score) and the ch23 note 0.38 (consensus, floor
not met). No container cites more than its bib ceiling.
2. Every container carries a falsifier that can fail, and the falsifier bears on the
   container's own claim (G1's recurring defect class was a falsifier that could not fail).
3. The absences are bounded to this cycle's search base: 55 PubMed queries, 1,348 records
   screened, 2015–2026, humans, English, plus two grey pages. Not in the base: EMBASE,
   PsycINFO, Web of Science, Scopus, registries, reference mining, non-English literature.
4. Pointers into the appendix cite entry titles; pointers into the record are avoided in
   published text.

## 5. Residual risk

- The central question rests on one cohort and one null; the cohort, the review and the
  notes are one body of work (shared authors and presenter), so they are not independent
  corroboration of each other.
- Four of the twenty papers are abstract-level or landing-page filings (`Ali`,
  `Camara`, `Haavisto`, `Hendrix`); `Andys` supplementary forest plots were read by OCR
  because they are raster.
- One L2 co-author overlap class (Zhang↔Farhat, 4 shared authors) means the cardiovascular
  agreement between those two bodies is shared-trial agreement, not independent replication.

## 6. Gate coverage, stated honestly

| Gate | Reads | Does not read |
|---|---|---|
| `banned_strings` | the plan's 36-phrase fence, over added lines and the records | prose semantics |
| `class_container_audit` | plan fence + synthesis §8 Markdown table | any `.typ` container; the 17 published `class:` values are hand-checked at G1 |
| `cert_drift` | Markdown tables only | `.typ` certainties (a `.typ` input prints `rows with a certainty: 0`) |
| `line_citation_audit` | `plan:`/`skill:`/`summary:`/`log:`/`appendix:` pointers | `.typ` coordinates, which are read by hand at G1 |
| `replication_scope_audit` | appendix section + records | the new authored chapter files |
| `fragment_ledger` + `fragment_drift` | synthesis, appendix, records | chapter prose |

This table is the reason G1 ran fourteen passes: the authored layer is the one surface no
script opens, and every defect it found was of a kind the gates above cannot see.
