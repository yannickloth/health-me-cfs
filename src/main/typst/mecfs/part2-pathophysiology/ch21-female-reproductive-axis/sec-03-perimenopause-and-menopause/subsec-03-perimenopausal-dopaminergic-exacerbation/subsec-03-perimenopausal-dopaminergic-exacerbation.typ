#import "../../../../shared/environments.typ": *

// Phase 3 draft — target: ch21-female-reproductive-axis/sec-03-perimenopause-and-menopause/
//                     subsec-03-perimenopausal-dopaminergic-exacerbation/
// Cycle: adhd-menopause-dopamine-midlife (G0 decision: PROCEED, PARTIAL).
// Container classes follow the plan's class→container fence (plan:154):
//   observation → #speculation / #limitation / #open-question
//   mechanism → #speculation / #open-question
//   constraint → #limitation / #warning-env / #practical-warning
//   parallel positive finding → #clinical-finding (absolute floor 0.60)
//   research question → #open-question ; clinical consensus → #limitation
// Every container carries a falsifier. No #hypothesis / #fhypothesis / #achievement / #prediction.

=== Perimenopausal Dopaminergic Exacerbation: the Estrogen–Dopamine Axis
<sec:fra-perimenopausal-dopaminergic-exacerbation>

The perimenopausal window is the one point in the female lifespan where a
dopaminergic symptom profile can appear *and* an energetic one can worsen at the
same time. The question this subsection answers is narrow: does the evidence
support a perimenopausal dopaminergic contribution to ME/CFS-relevant symptom
burden, or only a general menopausal worsening that ME/CFS shares with every
other condition?

Two bodies answer it directly, and they disagree. The Icelandic
population-based cohort (`@JakobsdottirSmari2025PerimenopADHD`) finds a large
symptom excess in women with ADHD across the transition — total perimenopausal
symptom score 18.0 vs 13.0, and 54.2 % vs 30.1 % reporting the largest symptom
cluster (PR 1.80, 95 % CI 1.64–1.98). The independent, pre-registered direct
test (`@Chapman2025ADHDMenopauseNull`) finds no main effect of ADHD diagnosis on
menopausal symptoms and no diagnosis-by-stage interaction, FDR-corrected. The
two cannot be ranked on effect size: the null study reports no confidence
intervals, and its own power calculation (390 participants required, 656
obtained) says the null is not a power failure on the main contrast.

The mechanistic reading is where the record is thinnest. Estradiol modulates
dopaminergic tone through receptor and transporter density and through COMT and
MAO clearance; perimenopausal withdrawal therefore has a plausible dopaminergic
consequence. But no retrieved study measures a dopaminergic marker across the
perimenopausal transition in ME/CFS, and the only central noradrenergic test in
ME/CFS patients is normal in its dopaminergic arm — see the ascertainment
constraint below. The prefrontal-energy account of that interaction is developed
in @sec:prefrontal-executive-adhd; the menstrual-cycle probe that supplies the
within-woman contrast is @sec:menstrual-cycle-dopaminergic-mast-cell-probe.

#open-question(title: [Perimenopausal Dopaminergic Exacerbation: Two Direct Bodies, Opposite Verdicts])[
A population-based cohort reports a large perimenopausal symptom excess in women
with ADHD (`@JakobsdottirSmari2025PerimenopADHD`: 18.0 vs 13.0 on the Menopause
Rating Scale; 54.2 % vs 30.1 %, PR 1.80 [1.64–1.98]), and an independent
pre-registered test with an adequate sample reports no main effect
(`@Chapman2025ADHDMenopauseNull`: no diagnosis main effect, no diagnosis × stage
interaction, FDR-corrected). The cycle's certainty difference between the two is
0.08 (0.53 vs 0.45), below the skill's 0.15 band rule, so both sides are
presented and neither is weighted.

*Certainty:* 0.53 for the cohort (`min(0.90 legacy ceiling, 0.53 design-limited)`;
cap 0.75 × weight 0.75 = 0.5625 → 0.56 at full weight — the cohort's own
ascertainment, self-reported ADHD and cross-sectional symptom measurement take it
to 0.53); 0.45 for the null (`min(0.90, 0.45)`; cap 0.75 × weight 0.60, because
the null's population is spontaneous-menopause women not on hormones — the study
excludes surgical menopause and women on MHT or hormonal contraceptives). Neither
reaches the `#clinical-finding` floor of 0.60; both are stated as `#open-question`.

*Falsifiable prediction:* a pre-registered cohort that measures menopausal
symptoms, hormonal status (FSH/estradiol) and ADHD ascertainment by interview in
the same women across the transition, with surgical menopause and hormonal
therapy handled as strata rather than exclusions, will reproduce the cohort's PR
within its interval — or the null's absence of a diagnosis-by-stage interaction.
The two verdicts are separable by that design, and the record does not yet
contain it.

*Consequence:* the pair belongs in the clinical picture as an open question, not
as a finding. It is the reason a perimenopausal worsening in a woman with ADHD
should not be attributed to a single mechanism, and the reason the record cites
both papers together or not at all.
] <oq:fra-perimenopausal-dopamine-pair>

#limitation(title: [The Only Central ME/CFS Test of the Dopaminergic Arm Is Normal])[
The dopaminergic arm of this hypothesis has no central test in ME/CFS that
supports it. The cycle's only cerebrospinal-fluid bioprofile in ME/CFS patients
(`@Aregawi2026Noradrenergic`) reports its dopaminergic pathway as normal while
the noradrenergic pathway is elevated; the finding is a single-site,
cross-sectional CSF study (N=16, with the per-pathway panels at n=15) and no
second body testing the same measure in ME/CFS was retrieved in this cycle's
search base.

*Certainty:* 0.60 = min(0.90 legacy ceiling, 0.60 design-limited); cap 0.65
(non-randomized cross-sectional) × weight 1.00 (ME/CFS patients) with the raw
0.60 recorded as a judgment on a single site and a small n. This is a
`#limitation`, not a mechanism claim: it bounds what the dopaminergic reading of
the perimenopausal window may assert.

*Falsifiable prediction:* a second, independent CSF bioprofile in ME/CFS patients that reports a dopaminergic deficit (or a replication of the noradrenergic excess in the dopaminergic pathway) would refute this limitation.

*Consequence:* the perimenopausal dopaminergic story is a *peripheral and
clinical* story in this document. Any statement that relies on a central
dopaminergic deficit in ME/CFS is unsupported and must be written as such.
] <lim:fra-perimenopausal-normal-dopaminergic-arm>

#warning-env(title: [Menopausal Hormone Therapy Carries Established Vascular and Cancer Risks])[
The harm base is the strongest evidence in this subsection and it is not about
cognition: long-term menopausal hormone therapy in the Cochrane review
(`@BofillRodriguez2025CochraneHT`, 24 RCTs, 45,660 participants) raises stroke
(RR 1.39), venous thromboembolism (RR 2.03) and breast cancer (RR 1.27), with the
combined continuous arm at a mean 5.6 years of follow-up and the oestrogen-only
arm at a mean 7 years after hysterectomy.

*Certainty:* 0.60 = min(0.90 legacy, 0.60 design-limited); cap 0.90 × weight 0.60
(the trial populations are a decade past the midlife window this document
addresses, so the harm magnitudes transfer to the perimenopausal case only
directionally). The subgroup counts behind the estimates are printed in the
appendix entry, because the gallbladder estimate (14,203 participants) and the
5.6-year breast-cancer and fracture estimates (1 study, 16,608) do not share a
denominator.

*Falsifiable prediction:* an adequately powered trial in the midlife window (women within 3 years of the final menstrual period) that finds no excess of stroke, venous thromboembolism or breast cancer would refute the transfer of these magnitudes to the perimenopausal case.

*Consequence:* the risks are real and must travel with any discussion of hormone
therapy. They are also the reason a perimenopausal symptom trial cannot be read
as evidence that hormone therapy is safe for ME/CFS patients.
] <warn:fra-perimenopausal-mht-harm>

#limitation(title: [Clinical Consensus, Not Trial Evidence, on Hormone Therapy in Perimenopausal ADHD])[
The one clinical-consensus source on treating perimenopausal women with ADHD
(`@Wynchank2026ADHDPerimenopauseMx`) is a narrative review by authors who report
serving a commercial platform in this space, and it is one body of work with the
cohort above (co-authors Wynchank and Kooij) and with the conference notes of the
same presenter. It recommends individualised dosing, cardiovascular monitoring
and comorbidity consideration, calls for stimulant–hormone-therapy combination
trials, and states the practice rule that when perimenopausal symptoms persist on
an optimally titrated stimulant, hormone therapy is added where clinically
indicated rather than the stimulant dose being raised pre-emptively.

*Certainty:* 0.38 — the consensus is clinician opinion without trial support; the
`#clinical-finding` floor of 0.60 is not met and no exemption is claimed.

*Falsifiable prediction:* a controlled trial of the recommended sequencing (hormone therapy added on a stable stimulant dose versus a stimulant increase) that fails to reproduce the consensus expectation, or a revision of the review withdrawing the rule, would refute it.

*Consequence:* the recommendation is consensus-level guidance for specialist
practice. It is not evidence, it is not a protocol for ME/CFS, and it must not be
written as one.
] <lim:fra-perimenopausal-consensus-not-evidence>

#speculation(title: [The Perimenopausal Energy Gradient and the Dopaminergic Gradient Are Separate Axes])[
A single-site FDG-PET cohort of 43 midlife women (`@Mosconi2017PerimenopauseBioenergetic`)
reports a perimenopausal bioenergetic gradient — brain glucose metabolism
19 % lower in postmenopausal than premenopausal women, 13 % lower against the
perimenopausal group, 8 % between perimenopausal and premenopausal — and a
parallel platelet COX gradient. The groups were not matched: the postmenopausal
group was older, and the analyses adjust for age rather than match on it.

*Certainty:* 0.42 = min(0.90 legacy, 0.42); cap 0.75 × weight 0.60 (n=43, one
site, `narrow single-site small-n imaging`). It is `#speculation`: a
bioenergetic gradient is not a dopaminergic measurement, and the two axes are
held separate here so that neither borrows the other's certainty.

*Falsifiable prediction:* a two-site imaging cohort with age matching (or a
within-woman longitudinal design) reproduces the gradient at the same magnitude,
and a dopaminergic tracer in the same women does *not* correlate with it — in
which case the perimenopausal energetic and dopaminergic axes are dissociable and
the conflation is refuted.

*Consequence:* clinicians may reasonably describe both axes to a patient; the
document must not present them as a single mechanism.
] <spec:fra-perimenopausal-two-axes>
