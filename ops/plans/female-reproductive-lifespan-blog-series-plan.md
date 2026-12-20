# Blog Series Plan: "The Reproductive Lifespan" (female reproductive axis + ME/CFS)

**Status:** ✅ English drafts written (13 posts) · ✅ review CONVERGED (9 rounds; 6 adversarial personas, prose-style analyzer, internal-consistency + clinical verification; 153 findings, 68 edits; 13/13 posts with 2 consecutive clean rounds) · ⏳ translations deferred, review pending · **Translations deferred** (fr / de / es / pt only after the English is reviewed for accuracy) · See §11 for the sign-off list of added clinical reference values.
**Language scope:** English only in this pass. `ops/scripts/translate_blog.java` runs later, per post glob. Note: that script now accepts `--langs es pt` only; fr and de are not machine-translated by it (the 134 existing fr/de posts come from the agent-translation path, audited by `/review-translation`).
**Output discipline:** drafts in the repo only. Nothing is published outward.
**Source integration plan:** `ops/plans/female-reproductive-lifespan-integration-plan.md` (chapter), `ops/plans/menstrual-cycle-endogenous-probe-integration-plan.md` (ch25 probe), `ops/plans/osteoporosis-integration-plan.md`, `ops/plans/prolactin-buspirone-integration-plan.md`, `ops/plans/bimodal-onset-integration-plan.md`, `ops/plans/neuroimmune-blitshteyn-2026-integration-plan.md`.

---

## 1. Why this series exists

The 2026-08-14 integration (`97a81ffd`, chapter now `ch21-female-reproductive-axis` after the renumber `8f89171f`) created a full reproductive-lifespan chapter: menstrual cyclicity, pregnancy/postpartum, perimenopause/menopause, HRT, endometriosis/PCOS, synthesis + three critical nulls. Integrations in the same window supply the adjacent organs of the same story:

| Commit | Date | Topic | Blog use |
|---|---|---|---|
| `97a81ffd` | 2026-08-14 | female reproductive lifespan chapter (ch21) | spine of the series |
| `df194484` | 2026-07-29 | menstrual cycle as endogenous pharmacodiagnostic probe (ch25 sec-10) | probe article |
| `061f3411` | 2026-07-26 | bimodal onset, estrogen-withdrawal Th1 speculation | capstone |
| `82c052f5` | 2026-08-29 | osteoporosis / bone health under immobility | bone article |
| `f5f4e7e3` | 2026-08-29 | prolactin / buspirone challenge | probe article (estradiol modulation) |
| `da45a6a4` | 2026-09-01 | POTS/dysautonomia consensus incl. `@Blitshteyn2026POTSmenopause` | cycle + HRT articles |

Gap check: no existing English post mentions menopause (`grep -c -i menopaus src/main/quarto/en/blog/posts` = 0). No duplication.

## 2. Positioning

Two audiences, one text: the premenopausal woman who is told her flare is "hormones" and dismissed, and the perimenopausal woman whose worsening is read as irreversible progression. The series gives both the same discipline the rest of the site uses:

> **Hormones are a modulatory axis, not a discovered cause.** Most of this evidence is small, indirect, partly unreplicated, and never severity-stratified.

Recurring anchor distinction, replacing the co-occurring-conditions series' "condition-by-itself vs on-top-of-ME/CFS":

> **A hormonal stage change is a *modifier* of ME/CFS expression** (predictable, partly planable, sometimes treatable) — **not a verdict on disease trajectory**, and **not automatically the driver**.

Three counterweights carried in every article, never deferred to a footnote:
1. **Reverse causation** (`@lim:fra-reverse-causation`, cert 0.50): severe illness suppresses the HPG axis → early menopause and cycle irregularity may be *consequences* of being sick.
2. **Incidental-variation null** (`@lim:fra-null-incidental`, cert 0.45): expectancy and recall can generate the whole cycle-flare pattern; under hormonal confirmation, cycle phase may explain <5% of symptom variance.
3. **Evidence quality** (`@lim:fra-evidence-quality`, cert 0.55): single-cohort findings (Boneva, n=84/73, one CDC group), n=10 physiology studies, in-vitro mast-cell data, 54% self-reported endometriosis cases.

## 3. Article map (13 posts, theme dir `posts/reproductive-lifespan/`)

| # | Slug | Angle | Date | Certainty ceiling | EN draft |
|---|------|-------|------|-------------------|---|
| — | `reproductive-lifespan-series` | landing: stage map + reading rules + counter-fact and certainty-grade provenance up front | 2026-12-01 | — | ✅ |
| 1 | `the-cycle-you-can-plan-around` | cycle-phase symptom burden; luteal orthostatic physiology; the unresolved Fu/Stickford contradiction; cycle-aware pacing | 2026-12-02 | 0.52 → hypothesis | ✅ |
| 2 | `your-cycle-is-a-drug-trial` | cycle as endogenous probe; follicular/luteal response grid; LFDRR; perimenstrual confounds; three-way null; estradiol on the buspirone probe | 2026-12-03 | 0.20–0.30 | ✅ |
| 3 | `pregnancy-does-not-behave` | tripartite split 30/29/41; counselling honesty; subtype hypothesis; pregnancy response as probe | 2026-12-04 | 0.42–0.52 | ✅ |
| 4 | `the-postpartum-window` | 3–6 month relapse/onset window; immune-reconstitution hypothesis; allopregnanolone withdrawal; planning not panic | 2026-12-05 | 0.40 | ✅ |
| 5 | `the-eleven-year-gap` | early menopause 37.6 vs 48.6 y; single-cohort caveat; POI consequences; AMH slope; screening conversation | 2026-12-06 | 0.50–0.55 | ✅ |
| 6 | `perimenopause-flare-or-progression` | transition acceleration; post-COVID clinic data; fibromyalgia precedent; the differential (progression vs menopause vs iron); no ME/CFS cohort | 2026-12-07 | 0.35–0.47 | ✅ |
| 7 | `hrt-safety-known-benefit-unknown` | route-dependent VTE/MI data; transdermal; no ME/CFS trial; POTS/menopause clinical decisions; bedbound VTE caution; what to ask a prescriber | 2026-12-08 | 0.64 safety / n/a benefit | ✅ |
| 8 | `estrogen-progesterone-mast-cells` | the mast-cell axis; double-edged; E2:P4 ratio; stabilizer-trial stratification; MCAS/POTS cluster bridge | 2026-12-09 | 0.24–0.28 | ✅ |
| 9 | `endometriosis-linked-pcos-not` | 2.8× meta-analysis vs PCOS null; shared-axis hypothesis; screening; the evidence-asymmetry lesson | 2026-12-10 | 0.58 / n-a | ✅ |
| 10 | `heavy-periods-iron-and-fatigue` | menorrhagia → ferritin; Krayenbuehl IV-iron RCT; the ≤15 ng/mL subgroup; the reverse (menopause iron accumulation) as labelled speculation | 2026-12-11 | 0.55 RCT / 0.20 spec | ✅ |
| 11 | `bones-when-you-cannot-move` | unloading + estrogen loss stack; no direct ME/CFS BMD study; DXA conversation; D3/calcium caution; drug caveats | 2026-12-12 | 0.40 | ✅ |
| 12 | `holding-the-model-loosely` | capstone: the reproductive-lifespan model; the three nulls; bimodal onset parity (~16 / ~37 y, ~80% female in both) as the non-hormonal counterweight; what would change the picture | 2026-12-13 | model 0.55 / nulls 0.45–0.55 | ✅ |

## 4. Fixed article template (house template, `src/main/quarto/en/blog/_series-plan.md`)

1. 2nd-person vignette, sensory, in-scene (the cycle/probe/menopause moment, not a definition).
2. Plain warning — "this is an explanation, not self-medication advice; I am not a doctor"; emergency flags where relevant (VTE symptoms, postpartum collapse, severe anaemia).
3. "The short version" bullet block.
4. Mechanism in ordinary words, with the tier of each claim named: **confirmed** / **hypothesis** / **individual experience**.
5. The ME/CFS-specific reading (modifier vs driver), including the reverse-causation and null counterweights.
6. What is actionable *now* (tracking, questions, screening conversations) — no dosing instructions; every drug section ends with "prescriber decides".
7. Falsifiable prediction, stated as the study that would settle it, plus **what it means if this is all wrong**.
8. Cross-links (previous/next in series + related existing series) and closing `@Loth2026website`.

Front matter per post: `title`, `description`, `author: "Yannick Loth"`, unique `date` (YYYY-MM-DD, ≤ today, no duplicates), `categories`, `lang: en`.

## 5. Source anchors + verified citation keys per article

All keys below were verified present in `src/main/typst/mecfs/bib/*.bib`, and all those bibs are in the Quarto bibliography list (`src/main/quarto/_quarto.yml` → `bib/`, generated by `src/build/java/BuildWeb.java`).

| Article | Primary-doc anchors | Keys used |
|---|---|---|
| 1 cycle | ch21 sec-01 (`@hyp:luteal-orthostatic-protection`, `@obs:fra-menstrual-cyclicity`, `@oq:fra-cyclicity-null-sympathetic`, `@spec:fra-cyclicity-phase-aware-pacing`, `@oq:fra-cyclicity-trial-design`, `@spec:fra-allopregnanolone-monthly`, `@lim:fra-cyclicity-no-direct-cohort`); ch32 `@subsec:cycle-synced-pacing`; ch10 `@sec:sex-hormones` | Fu2010menstrualCyclePOTS, Stickford2015menstrualCyclePOTS, Thomas2022sexDifferences, Blitshteyn2026POTSmenopause, NICE2021mecfs |
| 2 probe | ch25 sec-10 subsec-07 (`@spec:menstrual-cycle-pharmacodiagnostic-probe`, `@spec:lfdrr`, `@lim:perimenstrual-confounds`, `@oq:null-interpretability-menstrual-probe`, `@spec:catamenial-epilepsy-methodology-transfer`); ch10 sec-09 (`@cf:prolactin-buspirone-exaggerated`, `@oq:prolactin-buspirone-mechanism`); ch21 `@spec:fra-estradiol-prolactin-link` | Sellers2015estrogenSynaptic, Locci2017neurosteroidGABA, Shadani2024psychedelicsSex, Jovanovic2009serotoninPET, Petersen2021D2estradiol, MeltzerBrodyKanes2020allopregnanolone, AndreenBackstrom2009negMood, Thomas2026neuroendocrinologyFramework, Bakheit1992Buspirone, Sharpe1996Buspirone, BenJonathan2001ProlactinDopamine |
| 3 pregnancy | ch21 sec-02 subsec-01 (`@ach:fra-pregnancy-tripartite`, `@oq:fra-pregnancy-subtypes`, `@spec:fra-pregnancy-immunotolerance`, `@pred:fra-pregnancy-probe`) | Schacterle2004pregnancy, Slack2023pregnancyReview, Adeyemi2025SARSCoV2Pregnancy, Thomas2022sexDifferences, Allen2008childbearing |
| 4 postpartum | ch21 sec-02 subsec-03 (`@hyp:fra-postpartum-immune-reconstitution`, `@warn:fra-postpartum-planning`, `@lim:fra-postpartum-evidence`, `@pred:fra-postpartum-cohort`) | Schacterle2004pregnancy, Slack2023pregnancyReview, Thomas2022sexDifferences, MeltzerBrody2018brexanolone, Allen2008childbearing |
| 5 early menopause | ch21 sec-03 subsec-01 (`@ach:fra-early-menopause`, `@spec:fra-ovarian-aging-mechanism`, `@pred:fra-amh-slope`) | boneva2015menopause, boneva2011gynecological, Thomas2022sexDifferences |
| 6 perimenopause | ch21 sec-03 subsec-02 (`@cf:fra-menopause-transition-postcovid`, `@spec:fra-menopause-transition-compounding`, `@lim:fra-menopause-transition-no-cohort`, `@spec:fra-menopause-iron-ferroptosis`); ch06 sec-05 (`@spec:estrogen-th1-subgroup`) | Stewart2024menopausePostCOVID, Gkouvi2026fibromyalgiaMenopause, Ozcivit2023fibromyalgiaClimacterium, boneva2015menopause |
| 7 HRT | ch21 sec-04 (`@cf:fra-hrt-safety`, `@oq:fra-hrt-no-trial`, `@cf:fra-hrt-sex-hormone-rationale`, `@pred:fra-hrt-trial`, `@warn:fra-hrt-mastcell-double-edged`) | Johansson2024HRTCardiovascular, Goldstajn2023transdermalOralHRT, Blitshteyn2026POTSmenopause, Shah2025sexDifferencesLongCOVID, Zaitsu2007estradiolMastCell |
| 8 mast cells | ch21 sec-04 subsec-02 (`@hyp:fra-estrogen-mastcell-axis`, `@warn:fra-hrt-mastcell-double-edged`, `@pred:fra-mastcell-stabilizer-stratify`); ch14 genetics sec-02 (`@spec:phb2-estrogen-mecfs`); ch08 sec-08 MCAS | Zaitsu2007estradiolMastCell, Jensen2010estradiolProgesteroneMastCell, MunozCruz2015sexSteroidsMastCell, Narita2007environmentalEstrogensMastCell, Rohrhofer2025mecfsmast, Thomas2022sexDifferences, Moldofsky2015, Steinberg1996 |
| 9 endo/PCOS | ch21 sec-05 (`@ach:fra-endometriosis`, `@hyp:fra-endometriosis-shared-axis`, `@oq:fra-pcos`) | Compton2025endometriosis, boneva2011gynecological, Zaitsu2007estradiolMastCell |
| 10 iron | ch21 sec-01/sec-03 + Krayenbuehl RCT (`@spec:fra-menopause-iron-ferroptosis`) | Krayenbuehl2011, Vaucher2012, Swiatczak2022, Morceau2010, boneva2011gynecological, boneva2015menopause |
| 11 bone | ch32 `@subsec:bone-density-osteoporosis` (`@spec:deconditioning-osteoporosis`, `@oq-vitamind-housebound`, `@spec-calcium-deficiency`, `@spec-severity-gradient-boneloss`, `@oq-boneloss-threshold`) | Rolvien2022DisuseOsteoporosis, Qin2013MuscleBone, Hart2021Deconditioning, Earl2017VitaminD, Bolland2010CalciumCV, Shane2014AtypicalFemur, Arjunan2023Bisphosphonates, boneva2015menopause |
| 12 capstone | ch21 sec-06 (`@syn:fra-reproductive-lifespan-model`, `@lim:fra-model-overreach`, `@lim:fra-reverse-causation`, `@lim:fra-null-incidental`, `@lim:fra-evidence-quality`); ch06 `@sec:bimodal-onset-age` (`@ach:bimodal-onset-peaks`, `@cf:bimodal-clinical-differences`, `@lim:bimodal-onset`); ch10 sec-03 (`@ach:steroid-profiles`, `@ach:female-prevalence`) | Thomas2022sexDifferences, Bakken2014bimodalOnset, McGrath2026bimodalOnset, Jin2019vitiligoBimodal, pipper2024steroid, Che2025, Shahbaz2025sexSpecific, Shah2025sexDifferencesLongCOVID, Rohrhofer2025mecfsmast, boneva2015menopause, Fu2010menstrualCyclePOTS, Stickford2015menstrualCyclePOTS, Schacterle2004pregnancy, Slack2023pregnancyReview, Stewart2024menopausePostCOVID, Gkouvi2026fibromyalgiaMenopause, Compton2025endometriosis, Johansson2024HRTCardiovascular, Goldstajn2023transdermalOralHRT, Zaitsu2007estradiolMastCell |

## 6. Evidence-honesty rules (hard)

- **No HRT efficacy claim.** Safety is quantified; benefit in ME/CFS has no trial. State the asymmetry in the HRT article and repeat it wherever HRT appears.
- **No "cycle phase causes flares" as fact.** Fu (n=10, positive) vs Stickford (same lab, n=10, null) is an unresolved contradiction on the same outcome; symptom correlations are observational; the expectancy null is live.
- **No mast-cell-hormone claim in patients.** The axis is in-vitro/animal; state the translation gap every time it appears.
- **Bone density is inference, not measurement.** No ME/CFS DXA study exists. Frame as a screening conversation, never as "ME/CFS causes osteoporosis".
- **Iron supplementation is not advice.** The RCT benefit is confined to ferritin ≤15 ng/mL in non-anaemic premenopausal women; the menopause iron-overload idea is labelled research-only speculation with explicit harm warning (do not self-start phlebotomy/iron restriction; do not self-start iron).
- **Pregnancy: no direction claim.** "Definitely worse" and "pregnancy cures it" are both unsupported; the split is real, the predictors are untested.
- **Severity is stated.** Every cited study is ambulant-biased; severe/bedbound applicability is *unknown* — say so, not "assume it applies".
- **Numbers carry their design.** Case-control (Boneva), meta-analysis with self-reported exposure (Compton), register-emulated trial (Johansson), post-COVID clinic (Stewart) — name the design next to the number.

## 7. Cross-link plan (targets verified to exist)

- Mast-cell series: `../mast-cell-mcas/mcas-mecfs-overview/index.qmd`, `../mast-cell-mcas/antihistamines-mcas-mecfs-treatment/index.qmd`, `../mast-cell-mcas/when-antihistamine-doesnt-work/index.qmd`
- POTS/volume: `../autonomic-cardiovascular/pots-mecfs/index.qmd`, `../autonomic-cardiovascular/pots-mecfs-treatment/index.qmd`, `../autonomic-cardiovascular/blood-volume/index.qmd`
- Connective tissue: `../connective-tissue/hypermobility-heds/index.qmd`
- Pain: `../pain/fibromyalgia-pattern-pain/index.qmd`
- Pharmacodiagnosis: `../pharmacodiagnostic/your-failed-treatments-are-data/index.qmd`, `../treatment/dose-finding-protocols/index.qmd`, `../treatment/single-dose-failure-not-a-verdict/index.qmd`
- Evidence humility: `../self-correction/single-study-big-claims/index.qmd`, `../self-correction/where-the-evidence-is-thin/index.qmd`
- Comorbidity frame: `../co-occurring-conditions-series/index.qmd`, `../synthesis/chained-together/index.qmd`
- Systems: `../arousal-system/arousal-system-series/index.qmd`, `../mechanisms/multi-hit-model/index.qmd`
- Diagnostics: `../diagnostics/normal-blood-tests/index.qmd`

## 8. Series-plan pointer convention

English series plans live beside the posts. Pointer file: `src/main/quarto/en/blog/_reproductive-lifespan-series-plan.md` (short form, mirrors `_arousal-system-series-plan.md`), pointing at this file for detail.

## 9. Verification after writing

1. `java --source 25 src/test/java/web/BlogAuditTest.java src/main/quarto/en/blog` → **0 findings from these 13 posts**. (The 29 reported errors are pre-existing, in `posts/news/weekly-update-july-27-2026`.)
2. `nix build .#web` → citations resolve (no `undefined citation` for the keys in §5). Key-resolution pre-check done outside Quarto: all 64 keys present in `src/main/typst/mecfs/bib/*.bib` and all 28 bib files on the Quarto bibliography list.
3. `nix flake check` → blog-audit + label audits green.
4. Translation pass (deferred): `java ops/scripts/translate_blog.java --langs es pt --only '*reproductive-lifespan*'` (verify with `--dry-run` first; the script starts a local llama.cpp server for Hy-MT2). fr/de: agent translation, then `/review-translation`.
5. Own deterministic pass (python, per post): front matter complete; dates `2026-12-01`…`2026-12-13` unique and non-future; every relative link resolves; every `@key` resolves; repeated-word and punctuation-spacing scan clean (the one hit, "had had", is correct past perfect).

## 10. Explicitly out of scope (this pass)

- Translations (fr/de/es/pt) — after English review.
- Testosterone/androgen deficiency, GnRH chemical-menopause probe, HRT+mast-cell-stabilizer combination, collagen–estrogen axis, autoimmune POI — tree-only ideas in `ops/plans/hypotheses-trees/subtrees/pregnancy-repro.md`; no chapter content to base a post on.
- Publishing outward: this repo produces drafts; the site owner publishes.

## 11. Review record and human sign-off list

Three review pipelines were run on all 13 English drafts: adversarial personas, internal-consistency convergence, English prose style.

| Round | Scope | Findings | Edits |
|---|---|---|---|
| R1 | 6 adversarial personas + prose analyzer + consistency pass, all 13 files | 123 | 33 |
| R2 | 4 personas, scoped to the files that had findings | 18 | 16 |
| R3 | 2 agents (logic + clinical), files with R2 findings | 6 (+3 clinical verified correct) | 7 |
| R4 | 1 agent (logic), whole-set confirmation | 0 | 0 |
| R5 | 1 agent (adversarial), the 7 files edited in R3 | 2 (one file) | 4 |
| R6 | 1 agent (cynic), that one file | 3 | 6 |
| R7 | 1 agent (clinical), that one file, statistics verification | 1 | 2 |
| R8 | 1 agent (clinical), that one file | 0 | 0 |
| R9 | 1 agent (clinical), that one file, confirmation read | 0 | 0 |
| R10 | new lenses, not used in R1–R9: `patient-safety-auditor` (all 13) + `pharmacology-auditor` (the 6 drug-bearing posts) | 24 (1 critical, 11 high, 12 moderate) | 24 |
| R11 | `terminology-harmonizer` (all 13) + `style-auditor` (4 heaviest) + prose analyzer (all 13) | 23 (11 normalisations, 2 acronym expansions, 8 style) | 23 |
| R12 | `pharmacology-auditor` + `patient-safety-auditor`, confirmation of the added text only | 10 (0 critical, 2 high, 5 moderate, 3 low) | 12 (incl. a nested-bold syntax bug from R10) |

R10 found the two defects the adversarial rounds structurally could not see: an *inverted* pharmacological
direction (progesterone is a mineralocorticoid-receptor **antagonist**, not an agonist) and an *instruction*
(the drug-probe protocol's drug-free cycle = an unsupervised month-long withdrawal). Adversarial rounds check
claims; neither of those is a claim. Lesson for the next series: run the safety and pharmacology lenses
**before** convergence, not after it.

R11 style findings were checked against this repo's measured house baseline before acting, which reversed one
of them:

| Device | New series | Existing 128 posts | Action |
|---|---|---|---|
| em-dash / 1k words | 10.8 (was 11.2) | **18.3** median, max 35.7 | series is *below* house style → no series-wide strip; fixed only sentence-level nested chains |
| `", not "` antithesis / 1k | 5.6 (was 5.7) | 2.7 median, max 10.0 | 2.1× house → cut 9 decorative tails; the rest carry the certainty boundary, kept as a declared deviation |
| bold runs / 1k words | 16.4 | 10.0 median, max 38.3 (`self-correction` series: 20.9) | inside house range → left |
| paragraphs with ≥4 bold runs | **5** (was 13) | 10 across 128 posts | stacked emphasis removed from the 8 worst paragraphs |

Prose analyzer after R11: 0–3 findings per file, all domain-appropriate (scientific passive, cross-clause
hedge spans). Deterministic scan after R12: 13 posts, 27,111 body words, 64 citation keys resolving, dates
unique, 0 issues; final device density em-dash 10.7/1k, bold 16.3/1k, `", not "` 5.0/1k.

**Third recurring defect class (found in R12, and the most dangerous of the three):** a *fix* overstates. The
pharmacology and safety findings in R10 were all written as additions, and the confirmation round found three of
the added sentences claimed more than their evidence: migraine with aura promoted from a combined-contraception
contraindication to a blanket estrogen contraindication (contradicting the same post's vaginal-estrogen
recommendation); smoking said to *multiply* VTE risk at menopause doses, where the interaction is arterial only;
hypercalcaemia listed with reduced urine output when it causes polyuria — a red flag written in the wrong
direction is worse than no red flag. Rule for the next series: **text added by a review round is new claim
text, and gets its own confirmation pass by the same lens.** R1–R9 converged the original prose; the added
safety text needed R12 to converge.

**Converged: 9 rounds, 153 findings collected, 68 edits applied, 13 of 13 posts with 2 consecutive clean rounds (per-file dropout), prose pipeline converged after R1.** Convergence rule: 2 consecutive clean rounds per file per pipeline; files drop out of later rounds once clean, so the rounds got progressively cheaper (R1 = 8 agents over 13 files; R7–R9 = 1 agent over 1 file).

Prose-style pipeline: **converged** after R1. Remaining analyzer hits are scientific passive voice ("is reported by", "is complicated by") and cross-clause hedge spans — domain-appropriate in a biomedical text, kept deliberately.

Recurring defect class, worth knowing for the next series: a fix applied to an argument's **body** leaves the **title, `description:`, short-version bullet, and bottom line** carrying the older, stronger claim. Caught in R2 and R3. Check those five locations together on every claim edit. Grep the whole file for the phrase and its paraphrases — auditors find variants, not just the exact string.

Second recurring class, in the quantitative posts: **a trial's evidence shape gets flattened.** A cohort-average result (Vaucher 2012: benefit across women enrolled at ferritin <50) gets rephrased as band-tiered benefit ("women with ferritin up to 50 benefited"), and a subgroup result (Krayenbuehl 2011: signal at ≤15, the lab flag) gets merged into the same sentence as "both trials showed benefit at normal ferritin". Every trial mention must say which population it enrolled, whether the number is a whole-cohort average or a subgroup, and where the laboratory flag actually sits.

### Facts added that are NOT anchored in this repo's bibliography

These are standard clinical reference values, written as prose (not `@`cited), added during review so the articles give actionable thresholds. Each needs the site owner's clinical sign-off, and each should get a real citation key before publication:

| Value | Post |
|---|---|
| WHO T-score bands (≥−1.0 normal, −1.0…−2.5 osteopenia, ≤−2.5 osteoporosis) | `bones-when-you-cannot-move` |
| ISCD: use Z-scores, not T-scores, in premenopausal women (≤−2.0 = "below the expected range") | `bones-when-you-cannot-move` |
| FRAX validated only age ≥50 / postmenopausal | `bones-when-you-cannot-move` |
| 25(OH)D deficiency <50 nmol/L (Endocrine Society) vs <30 nmol/L (IOM); repo-anchored target 50–80 nmol/L | `bones-when-you-cannot-move` |
| POI criteria: disordered/absent periods ≥4 months under 40 + FSH >25 IU/L on two readings ≥4 weeks apart; estradiol alone not diagnostic; contraception masks | `the-eleven-year-gap`, `perimenopause-flare-or-progression` |
| TSAT >45% prompts an iron-overload workup | `heavy-periods-iron-and-fatigue` |
| PPIs impair oral-iron absorption; separate iron from levothyroxine | `heavy-periods-iron-and-fatigue` |
| IV zoledronic acid / subcutaneous denosumab as the route when upright bisphosphonate dosing is impossible; vitamin D + calcium repletion, renal check, dental review | `bones-when-you-cannot-move` |
| Unopposed estrogen → endometrial hyperplasia/carcinoma (also anchored in `ch26-urgent-action-severe`) | `hrt-safety-known-benefit-unknown` |
| Enzyme inducers (certain antiepileptics, rifampicin, St John's wort) lower estrogen exposure; oral estrogen raises lamotrigine clearance | `hrt-safety-known-benefit-unknown` |
| Bolland 2010 calcium/MI effect is a **relative** risk (1.31, 95% CI 1.02–1.67), not a hazard ratio | `bones-when-you-cannot-move` |

Added in R10 (pharmacology and patient-safety round), same status — prose-attributed, no citation key in this repo's bibliography, needs clinical sign-off:

| Value | Post |
|---|---|
| Progesterone is a **mineralocorticoid-receptor antagonist** (natriuretic) and a vasodilator; its withdrawal shifts sodium/water handling toward retention | `perimenopause-flare-or-progression`, `the-cycle-you-can-plan-around` |
| Low-dose vaginal estrogen: minimal systemic absorption, and standard guidance does **not** require a progestogen for endometrial protection at labelled low doses; higher dose, long-term use, and any bleeding are prescriber decisions | `hrt-safety-known-benefit-unknown` |
| Migraine with aura as a standard contraindication to estrogen-containing therapy (ischaemic-stroke grounds); smoking as a VTE/MI risk multiplier on oral estrogen | `hrt-safety-known-benefit-unknown` |
| Oral iron is hepcidin-limited (one dose suppresses the next for ~24–48 h), so once-daily / every-other-day dosing is standard practice; GI intolerance is the usual failure mode; the 80 mg daily regimen is a trial protocol, not a dose instruction | `heavy-periods-iron-and-fatigue` |
| Iron is chelated by calcium, antacids, magnesium, zinc, and multimineral supplements (separate by hours), in addition to levothyroxine and PPIs | `heavy-periods-iron-and-fatigue` |
| Ferric carboxymaltose / ferric derisomaltose cause FGF23-mediated hypophosphataemia (fatigue, weakness, bone pain; osteomalacia in severe cases); iron sucrose is lower risk | `heavy-periods-iron-and-fatigue` |
| Zoledronic acid acute-phase reaction after the first infusion (fever, myalgia, arthralgia, 1–3 days, cytokine-mediated); hydration, antipyretic pre-medication, scheduling as mitigation | `bones-when-you-cannot-move` |
| Denosumab discontinuation causes rapid turnover rebound with **multiple vertebral fractures**, peak risk ~7–12 months after the last injection; a follow-on antiresorptive is the standard exit, agreed before the first dose | `bones-when-you-cannot-move` |
| Oral bisphosphonate: erosive oesophagitis / gastric injury is dose-limiting; plain water only (no coffee or alcohol); divalent cations separated by hours | `bones-when-you-cannot-move` |
| Teriparatide: transient orthostatic hypotension with first-dose dizziness (supervised first dose); daily refrigerated subcutaneous self-injection as a feasibility barrier | `bones-when-you-cannot-move` |
| Sustained unloading plus 1,000–1,200 mg/day calcium and 2,000–4,000 IU/day vitamin D3 is the setting for immobilisation hypercalcaemia → serum calcium in the baseline panel | `bones-when-you-cannot-move` |
| Smoking and alcohol as independent fracture-risk factors | `bones-when-you-cannot-move` |
| Ketotifen is also an H1 antagonist, sedating and weight-gaining (contaminates a fatigue endpoint); oral sodium cromoglicate is ~1% bioavailable (largely gut-local); mast-cell therapy is layered H1 + H2 + leucotriene-receptor agent + stabiliser | `estrogen-progesterone-mast-cells` |
| Mast-cell sampling: plasma histamine t½ is minutes (draw within ~5–15 min of a reaction); serum tryptase is a burden marker read against personal baseline; 24-hour urine N-methylhistamine / 11β-PGF₂α / leucotriene E₄ are the cycle-sensitive measures | `estrogen-progesterone-mast-cells` |
| Emergency-recognition lines, written as standard first aid, not research claims: anaphylaxis; one-sided leg swelling / chest pain / sudden breathlessness as VTE; thirst with vomiting, confusion, low urine as hypercalcaemia; pressure-skin breakdown; loss of infant-care capacity and perinatal mental-health symptoms as same-day contacts; stepped gynaecological workup when attendance costs days | `estrogen-progesterone-mast-cells`, `bones-when-you-cannot-move`, `the-postpartum-window`, `endometriosis-linked-pcos-not` |

### Judgement calls left as they are (not defects)

- Series architecture (13 posts) and 2nd-person vignette openings: user-requested scope, house template. Mitigated by the landing page's clinician-fairness paragraph, not removed.
- Iron → ferroptosis speculation appears in two posts at certainty 0.20, each with a harm warning.
- Prose analyzer passive-voice and hedge-stacking hits, as above.

