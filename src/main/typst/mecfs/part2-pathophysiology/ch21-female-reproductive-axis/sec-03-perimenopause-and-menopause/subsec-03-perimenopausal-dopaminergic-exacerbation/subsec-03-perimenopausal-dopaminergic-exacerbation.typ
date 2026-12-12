#import "../../../../shared/environments.typ": *

=== Perimenopausal Dopaminergic Exacerbation: the Estrogen–Dopamine Axis
<sec:fra-perimenopausal-dopaminergic-exacerbation>

The perimenopausal window is the one point in the female lifespan where a
dopaminergic symptom profile can appear *and* an energetic one can worsen at the
same time. The question this subsection answers is narrow: does the evidence
support a perimenopausal dopaminergic contribution to ME/CFS-relevant symptom
burden, or only a general menopausal worsening that ME/CFS shares with every other
condition?

Two bodies answer it directly, and they disagree. The Icelandic population-based
cohort (@JakobsdottirSmari2025PerimenopADHD) finds a large symptom excess in women
with ADHD across the transition: total perimenopausal symptom score 18.0 vs 13.0,
and 54.2 % vs 30.1 % reporting *severe perimenopausal symptoms* (PR 1.80, 95 %
CI 1.64–1.98). The independent direct test (@Chapman2025ADHDMenopauseNull) finds
no main effect of ADHD diagnosis on menopausal symptoms and no diagnosis-by-stage
interaction, FDR-corrected. The two cannot be ranked on effect size: the null study
reports no confidence intervals, and its own power calculation (390 participants
required, 656 obtained) says the null is not a power failure on the main contrast.
That calculation is the authors' arithmetic, not a pre-registration — the paper
prints no registration statement.

The mechanistic reading is where the record is thinnest. Estradiol modulates
dopaminergic tone through receptor and transporter density and through COMT and MAO
clearance, so perimenopausal withdrawal has a plausible dopaminergic consequence —
but that link is unmeasured in this cycle's base, and it is stated here as a
mechanism under test, not as a measurement. No retrieved study measures a
dopaminergic marker across the perimenopausal transition in ME/CFS, and in this cycle's search base the only retrieved
central catecholamine test in ME/CFS patients reports a *noradrenergic deficiency*
with a normal dopaminergic pathway — see the ascertainment constraint below. The
prefrontal-energy account of the interaction is developed in
@sec:prefrontal-executive-adhd; the within-woman contrast that makes it testable is
@sec:menstrual-cycle-dopaminergic-mast-cell-probe.

#open-question(title: [Perimenopausal Symptom Excess in ADHD Women: Two Direct Bodies, Opposite Verdicts])[
A population-based cohort reports a large perimenopausal symptom excess in women
with ADHD (@JakobsdottirSmari2025PerimenopADHD: total score 18.0 vs 13.0; 54.2 % vs
30.1 % reporting severe perimenopausal symptoms, PR 1.80 [1.64–1.98]), and an
independent test with an adequate sample reports no main effect and no
diagnosis-by-stage interaction (@Chapman2025ADHDMenopauseNull, FDR-corrected). The
cycle's certainty difference is 0.08, below the skill's 0.15 band rule, so both
sides are presented and neither is weighted.

*Certainty:* the pair is carried at *0.45 = min(0.53, 0.45)*, the scheme being raw × weight — the cohort
at 0.53 (raw 0.70 × population weight 0.75 = 0.525, round-half-up 0.53; its own ascertainment —
self-reported ADHD, cross-sectional symptom measurement — is carried in the record, not as an
unnumbered deduction) and the null at 0.45 (raw 0.75 × weight 0.60 = 0.45, its population
excluding surgical menopause and women on hormone therapy or hormonal contraceptives). Neither reaches
the `#clinical-finding` floor of 0.60. *(Severity applicability: unknown — the
outcome is a symptom-severity checklist in a population cohort, not a severity
grading of ME/CFS.)*

*Falsifiable prediction:* an adequately powered study of the same question whose
result resolves in one direction — a diagnosis-by-stage interaction on an
attention-sensitive outcome — would refute the pairing: it would make one of the
two bodies wrong rather than merely different, and the band rule would no longer
apply. *(Two-sided confirmations of both bodies do not count: the question is which
one the next adequately powered test agrees with.)*

*Consequence:* the pair belongs in the clinical picture as an open question, not as
a finding. It is the reason a perimenopausal worsening in a woman with ADHD should
not be attributed to a single mechanism, and the reason the record cites both
papers together or not at all.
] <oq:fra-perimenopausal-dopamine-pair>

#limitation(title: [The Only Central ME/CFS Test of the Dopaminergic Arm Is Normal])[
The dopaminergic arm of this hypothesis has no central test in ME/CFS that supports
it. The cycle's only cerebrospinal-fluid bioprofile in ME/CFS patients
(@Aregawi2026Noradrenergic) reports its *dopaminergic pathway as normal* and, in its
PI-ME/CFS cohort, a *central noradrenergic deficiency* (−15.9 [−26.1, −5.7], P = 0.0006) —
the opposite sign to the peripheral adrenergic *excess* measured in blood, which is
why the two are never merged. (The paper's −18.3 [−31.3, −5.3], P = 0.0018 is a different
subgroup's figure and is not used here.) The finding is a single-site, cross-sectional CSF
study (N=16, per-pathway panels n=15), and no second body testing the same measure
in ME/CFS was retrieved in this cycle's search base.

*Certainty:* 0.60 = min(0.90 legacy ceiling, 0.60 design-limited); cap 0.65
(non-randomized cross-sectional) × weight 1.00 (ME/CFS patients), raw 0.60 recorded
as a judgment (single site, N=16/n=15, cross-sectional CSF). *(Severity
applicability: unknown — no severity grading in the source.)* This is a
`#limitation`, not a mechanism claim: it bounds what the dopaminergic reading of the
perimenopausal window may assert.

*Falsifiable prediction:* a second, independent CSF bioprofile in ME/CFS patients
reporting a *dopaminergic* deficit, or a replication of the noradrenergic
deficiency in the dopaminergic pathway, would refute this limitation.

*Consequence:* the perimenopausal dopaminergic story is a *peripheral and clinical*
story in this document. Any statement that relies on a central dopaminergic deficit
in ME/CFS is unsupported and must be written as such.
] <lim:fra-perimenopausal-normal-dopaminergic-arm>

#warning-env(title: [Menopausal Hormone Therapy Carries Established Vascular and Cancer Risks])[
The harm base is the strongest evidence in this subsection and it is not about
cognition: long-term menopausal hormone therapy in the Cochrane review
(@BofillRodriguez2025CochraneHT, 24 RCTs, 45,660 participants) raises stroke
(RR 1.39), venous thromboembolism (RR 2.03) and breast cancer (RR 1.27), with the
combined continuous arm at a mean 5.6 years of follow-up and the oestrogen-only arm
at a mean 7 years after hysterectomy.

*Certainty:* *0.60* = min(0.90 legacy ceiling, 0.60 design-limited) — the value §8 row 7
prints, carried here unchanged rather than recomputed. The trial populations are a decade
past the midlife window this document addresses, so the magnitudes transfer to the
perimenopausal case only directionally. *(Severity
applicability: unknown — the trials enrolled postmenopausal women, not ME/CFS
patients.)* The subgroup counts behind the estimates are printed in the appendix
entry, because the gallbladder estimate (14,203 participants) and the 5.6-year
breast-cancer and fracture estimates (1 study, 16,608) do not share a denominator.

*Falsifiable prediction:* an adequately powered trial in the midlife window (women
within 3 years of the final menstrual period) that finds no excess of stroke, venous
thromboembolism or breast cancer would refute the transfer of these magnitudes to
the perimenopausal case.

*Consequence:* the risks are real and must travel with any discussion of hormone
therapy. They are also the reason a perimenopausal symptom trial cannot be read as
evidence that hormone therapy is safe for ME/CFS patients.
] <warn:fra-perimenopausal-mht-harm>

#limitation(title: [Clinical Consensus, Not Trial Evidence, on Hormone Therapy in Perimenopausal ADHD])[
The one clinical-consensus source on treating perimenopausal women with ADHD
(@Wynchank2026ADHDPerimenopauseMx) is a narrative review by authors who report
serving a commercial platform in this space, and it is one body of work with the
cohort above (co-authors Wynchank and Kooij) and with the conference notes of the
same presenter. It recommends individualised dosing, cardiovascular monitoring and
comorbidity consideration, calls for stimulant–hormone-therapy combination trials,
and states the practice rule that when perimenopausal symptoms persist on an
optimally titrated stimulant, hormone therapy is added where clinically indicated
rather than the stimulant dose being raised pre-emptively.

*Certainty:* 0.38 — clinician opinion without trial support; the `#clinical-finding`
floor of 0.60 is not met and no exemption is claimed. *(Severity applicability:
unknown — the review addresses symptom management generally, not ME/CFS-specific
severity.)*

*Falsifiable prediction:* a controlled trial of the recommended sequencing that
fails to reproduce the consensus expectation, or a revision of the review
withdrawing the rule, would refute it.

*Consequence:* the recommendation is consensus-level guidance for specialist
practice. It is not evidence, it is not a protocol for ME/CFS, and it must not be
written as one.
] <lim:fra-perimenopausal-consensus-not-evidence>

#speculation(title: [The Perimenopausal Energy Gradient and the Dopaminergic Gradient Are Separate Axes])[
A single-site FDG-PET cohort of 43 healthy midlife women in three endocrine stages
(@Mosconi2017PerimenopauseBioenergetic: 15 premenopausal controls, 14
perimenopausal, 14 postmenopausal) reports a perimenopausal bioenergetic gradient —
brain glucose metabolism 19 % lower in postmenopausal than premenopausal women, 13 %
lower against the perimenopausal group, 8 % between perimenopausal and premenopausal
— and a parallel platelet COX gradient. The groups were not matched: the
postmenopausal group was older, and the analyses adjust for age rather than match on
it.

*Certainty:* 0.42 = raw 0.70 × population weight 0.60 (weight 0.60 = the table's
`narrow single-site small-n imaging` band, corrected 2026-12-09 from 0.75; n=43, one site). *(Severity applicability: unknown — the
cohort is healthy volunteers, not ME/CFS patients.)* It is `#speculation`: a
bioenergetic gradient is not a dopaminergic measurement, and the two axes are held
separate here so that neither borrows the other's certainty.

*Falsifiable prediction:* a two-site imaging cohort with age matching (or a
within-woman longitudinal design) reproduces the gradient at the same magnitude
*and* a dopaminergic tracer in the same women correlates with it at r > 0.5 —
in which case the two axes are not separate and this container's claim fails.

*Consequence:* clinicians may reasonably describe both axes to a patient; the
document must not present them as a single mechanism.
] <spec:fra-perimenopausal-two-axes>

In this cycle's search base, no study links these two observations; the link is
unmeasured.
