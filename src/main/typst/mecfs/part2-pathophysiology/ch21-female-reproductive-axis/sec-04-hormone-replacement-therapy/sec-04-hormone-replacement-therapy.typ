#import "../../../shared/environments.typ": *

== Hormone Replacement Therapy
<sec:fra-hrt>

Hormone replacement therapy (HRT) is the clinical question that most often surfaces at the interface of ME/CFS and the reproductive axis: as a woman enters perimenopause, should estrogen-based therapy be considered for symptom control, and does it interact with the disease itself? The honest answer, on current evidence, is that *HRT benefit in ME/CFS is unproven, while its safety profile is well characterised and route-dependent*. This asymmetry — real safety data, absent efficacy data — must govern how HRT is discussed.

Two mechanistic threads connect HRT to ME/CFS. First, if the menopause transition compounds symptoms by withdrawing hormonal vascular, volume, and metabolic support (see @sec:fra-menopause), then replacing that support is a physiologically motivated intervention to test. Second, estrogen and progesterone directly modulate mast cell activity — the estrogen–progesterone–mast-cell axis that links the female predominance of ME/CFS to its MCAS comorbidity — which is a double-edged mechanism: it could be the basis for benefit, or the basis for harm if hormones aggravate mast cell activation in susceptible women @Zaitsu2007estradiolMastCell @MunozCruz2015sexSteroidsMastCell.

*Pregnancy and lactation:* HRT is *contraindicated during pregnancy* (estrogen-containing therapy is not used in pregnancy) and is not the intended treatment population, which is peri/post-menopausal women. HRT is not a lactation-management therapy; breastfeeding women who need menopausal-symptom management should consult specialist guidance. No HRT-in-pregnancy safety data are relevant here because HRT is not prescribed in pregnancy.

*Drug interactions:* HRT (estrogen) can interact with a number of medications relevant to ME/CFS care, including thyroid hormone replacement (estrogen raises thyroxine-binding globulin, potentially requiring a thyroid-dose adjustment), and can alter the metabolism of some anticonvulsants and corticosteroids. A targeted drug-interaction search against the standard ME/CFS co-prescription list (fludrocortisone, midodrine, low-dose naltrexone, pyridostigmine, beta-blockers, antihistamines, gabapentin/pregabalin, trazodone, amitriptyline, NSAIDs, IVIG, rituximab) was not individually performed during this integration; the clinically salient interactions for HRT are those affecting thyroid, corticosteroid, and anticoagulant use, and any HRT decision should be reviewed for drug interactions by the prescribing clinician.

#include "subsec-01-hrt-safety-and-route/subsec-01-hrt-safety-and-route.typ"

#include "subsec-02-estrogen-progesterone-mast-cell-axis/subsec-02-estrogen-progesterone-mast-cell-axis.typ"

#include "subsec-03-hrt-in-mecfs-unproven-benefit/subsec-03-hrt-in-mecfs-unproven-benefit.typ"

#warning-env(title: [Menopausal Hormone Therapy Carries Established Vascular and Cancer Risks])[
The harm base for long-term hormone therapy, and the reason a perimenopausal
trial cannot be read as evidence of safety in ME/CFS: long-term menopausal hormone therapy in the Cochrane review
(@BofillRodriguez2025CochraneHT, 24 RCTs, 45,660 participants) raises stroke
(RR 1.39), venous thromboembolism (RR 2.03) and breast cancer (RR 1.27), with the
combined continuous arm at a mean 5.6 years of follow-up and the oestrogen-only arm
at a mean 7 years after hysterectomy.

*Certainty:* *0.60* = min(0.64, 0.60) — the harm row's value, carried here unchanged rather than
recomputed (`LC_ALL=C.UTF-8 qalc "min(0.64,0.60)"` = 0.60; 0.64 is Bofill's bib value, 0.60 is
Zhang's, @Zhang2022ADHDMedCV). The trial populations are a decade
past the midlife window this document addresses, so the magnitudes transfer to the
perimenopausal case only directionally. *(Severity
applicability: unknown — the trials enrolled postmenopausal women, not ME/CFS
patients.)* The subgroup counts behind the estimates are printed in the appendix
entry, because the gallbladder estimate (14,203 participants) and the 5.6-year
breast-cancer and fracture estimates (1 study, 16,608) do not share a denominator.

*Falsifiable prediction:* an adequately powered trial in the midlife window (women within
3 years of the final menstrual period) that finds no excess of stroke, venous thromboembolism
or breast cancer would refute the transfer of these magnitudes to the perimenopausal case.
This container records two limbs (the registry row carries the bound, not the limbs): an adequately powered stimulant cardiovascular endpoint in
women is not missing from the base (it is the Zhang female subgroup, uninformative), and an
adequately powered female-specific MHT cardiovascular endpoint is present in the base itself
(the combined arm, 16,608 women) — so the unmet limb is a midlife-window trial, not the
absence of any trial.

*Consequence:* the risks are real and must travel with any discussion of hormone
therapy. They are also the reason a perimenopausal symptom trial cannot be read as
evidence that hormone therapy is safe for ME/CFS patients.

*(Severity applicability: unknown — not graded in the source.)*
] <warn:fra-perimenopausal-mht-harm>



#limitation(title: [No Detected Long-Term Cognitive Benefit of Hormone Therapy])[
The best available cognitive evidence does not detect a long-term benefit of menopausal
hormone therapy: the Cochrane review's cognitive outcomes and the KEEPS continuation
trial both report nulls, and the review of 34 RCTs finds small, inconsistent effects
that do not survive attention-sensitive measurement (@BofillRodriguez2025CochraneHT;
@Gleason2024KEEPSContinuation; @Andy2024MHTCognitionMeta). The cardiovascular-benefit
meta-analysis (Gu et al., 2024) is not cognitive evidence either way: it measures coronary and
stroke outcomes, and its apparent benefits come from the same trials, so it neither supports
nor refutes a cognitive benefit.

*Certainty:* 0.60 = min over the two sources (KEEPS and Andy), both 0.60. Instrument
clause: attention is measured only as composite factor scores in the meta-analysis, so
an attention-specific benefit is not excluded. *(Severity applicability: unknown — the
trials enrolled postmenopausal women, not ME/CFS patients.)*

*Falsifiable prediction:* a midlife-window trial with an attention-specific primary
endpoint that detects a benefit refutes this bound.

*Consequence:* "no detected benefit" is the claim; "no benefit" is not.
] <lim:fra-perimenopausal-no-cognitive-benefit>
