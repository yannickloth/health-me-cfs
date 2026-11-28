#import "../../../shared/environments.typ": *

=== Medication Reference — Drug-Indexed Pharmacodiagnostic Compendium <sec:medication-reference>

The drug-indexed entries in this section provide the most granular pharmacodiagnostic resolution available in the paper — each drug's mechanism-exclusion logic (what a null response eliminates), dose-specific side-effect patterns, combination diagnostics, and worsening risk profiles.

*Reading rule for this entire section (applies to every entry below, no exceptions):* where an entry says a response "confirms", "localizes", or "is diagnostic of" a node, that wording is #strong[shorthand for a consistency statement] — the response is compatible with the named node and does not establish it. The cross-reference matrix (@sec:cross-reference-matrix) records three standing limits and a null rule; this section restates all four and adds rules of its own, numbered (1)-(7). The rules below govern every entry: (1) the agents are multi-target, so a response does not localise to one node (matrix limit 1); (2) for the mitochondrial probes, no clean discriminator exists between a cofactor-compensable and a structural lesion, and the mappings cannot exclude the lesion they diagnose (matrix limit 2; ch25 sec-02 subsec-01 subsubsec-03:8-10); (3) a null response does not *by itself* exclude the node — it is consistent with the node not being rate-limiting *or* with dosing, absorption, or disease-subtype factors (this restates the matrix legend's null rule; this section adds what the matrix does not say: null-exclusion readouts with stated preconditions exist at their own sites — e.g. the rituximab-plus-IVIG combined null, the preconditioned atomoxetine null, and the preconditioned DCA null in ch25 sec-10); (4) one probe in this section pushes its own target in both directions — DMF: the Nrf2 arm lowers HIF-1α, the fumarate arm stabilises it (subsubsec-02:8) — and one entry's timing premise assumes a circadian PHD peak no source in the book establishes (Vitamin C + NAC (Timed); subsubsec-02:9) (matrix limit 3); (5) the *risk tokens* — "diagnostic, not harmful" and "Rechallenge: Always acceptable" — never override the per-agent contraindication screens stated in each entry, and where an entry states *no* screen but its Mechanism field records a risk, the Mechanism field governs and makes the token conditional (screen case: the screen beats the token; no-screen case: the recorded risk beats it); (6) *scope* — the rule converts inference *wording* (confirms, localizes, is diagnostic of, rules out — where the entry states its own null-exclusion readout *and its preconditions* (zinc: a null after verified repletion excludes zinc deficiency, because repletion removes the dosing confound; naked nulls stay consistency statements)), every arrow-form claim of the shape "observed readout → named mechanism" (the sec-10 reading rule names the same grammar for that section; here it governs the finding explanations below), and specificity *claims* ("high specificity", "high spatial resolution", "highest-resolution", "most specific", "highest-specificity"); (7) *carve-out* — the rule does not reach demonstrative pharmacodynamic-engagement readouts: a measurement that tracks dose against a defined compartment (e.g. a prolactin fall tracking pramipexole dose as lactotroph D2 engagement) is a target-engagement fact, not a node-localisation claim. Entry-level hedges where an entry needs more than this rule are stated in that entry.

For the clinical-interpretation counterpart — what response means, dose-dependent differential diagnosis, and practical combination guidance — see @ch:medication-response-reference (Chapter @ch:medication-response-reference). Each entry below cross-references its Chapter @ch:medication-response-reference clinical section where one exists.

== 5-HTP (5-Hydroxytryptophan)

*Appears in:* @sec:trpm3-cascade Step A4 (serotonin precursor probe), @sec:vagal-cascade, cross-reference matrix Phase 4 Group C.

#finding(claim: [Serotonin synthesis is rate-limiting], explanation: [Serotonin synthesis is rate-limiting; IDO tryptophan drain confirmed. Cognitive or mood improvement confirms serotonin depletion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Serotonin synthesis not rate-limiting, or IDO drain is absent.], explanation: [Serotonin synthesis not rate-limiting, or IDO drain is absent.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GI distress at 50 mg], explanation: [GI distress at 50 mg → gut serotonin hypersensitivity (Pattern 3, @sec:side-effects-diagnostic). Serotonin syndrome at 50--100 mg → MAO-A dysfunction or AADC overactivity.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (if serotonin syndrome → metabolic cost of autonomic instability → PEM), E (discontinuation of chronic 5-HTP). *Protracted risk:* Low. *Permanent risk:* Very Low. Serotonin syndrome at standard doses is self-limited with drug clearance. The main avoidable risk: combining 5-HTP with SSRIs, SNRIs, MAOIs, or other serotonergics without washout period. *Rechallenge:* Yes, with careful serotonergic drug audit first.

=== Acyclovir

*Appears in:* Cross-reference matrix, antiviral cascade sections.
Restorative — suppresses active herpesvirus replication; suppression only, not eradication — relapse on discontinuation


#finding(claim: [Herpesvirus reactivation rate-limiting], explanation: [Herpesvirus reactivation rate-limiting — similar diagnostic to valacyclovir but with lower oral bioavailability. If acyclovir works where valacyclovir did → the patient preferentially converts the prodrug; acyclovir is the active drug. If both work → viral reactivation confirmed.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Viral reactivation not rate-limiting], explanation: [Viral reactivation not rate-limiting; or bioavailability too low. If acyclovir fails but valacyclovir works → acyclovir bioavailability (10--20%) is the bottleneck; valacyclovir prodrug conversion is required for adequate plasma levels.], certainty: [Low], level: [Partial root cause])

#finding(claim: [CNS toxicity (confusion, hallucinations, myoclonus) at standard dose], explanation: [CNS toxicity (confusion, hallucinations, myoclonus) at standard dose → occult renal impairment with acyclovir accumulation (Pattern K, pharmacokinetic catastrophe). The same principle as valacyclovir — acyclovir is the common active metabolite.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* K (acyclovir accumulation from impaired renal clearance → CNS toxicity) + F (unmasks occult renal impairment). Same as valacyclovir — CNS toxicity resolves with drug clearance; the renal impairment is permanent but not caused by acyclovir. *Protracted risk:* Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with dose adjustment for renal function. If CNS toxicity at standard dose: measure cystatin C, CrCl; adjust all renally cleared medications.

=== AIP (Autoimmune Protocol Diet)

*Appears in:* Cross-reference matrix Group C.
Corrective — eliminates food antigens driving immune activation; if food antigens drive pathology, addresses antigen source — diagnostic probe via reintroduction


#finding(claim: [Food-antigen-driven immune activation rate-limiting], explanation: [Food-antigen-driven immune activation rate-limiting. Structured elimination removes immunogenic triggers → multi-system improvement confirms food antigens are driving immune/inflammatory pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Food antigens not rate-limiting], explanation: [Food antigens not rate-limiting. If AIP fails but IVIG or rituximab works → autoimmunity is primary, not food-antigen-driven.], certainty: [Low], level: [Partial root cause])

#strong[SE] No diagnostic information from side effects per se — the elimination/reintroduction protocol itself IS the diagnostic probe. Specific reintroduction reactions (joint pain, brain fog, GI symptoms 24--72h post-reintroduction) map individual food-antigen sensitivities.

#strong[W] *Mechanism:* B (caloric deficit from over-restrictive elimination → metabolic PEM if intake is inadequate). The diet itself causes no pharmacologic harm. *Protracted risk:* Very Low. *Permanent risk:* Very Low. Nutritional deficiency only if maintained without guidance. *Rechallenge:* Always acceptable — an elimination diet is a no-drug-risk diagnostic probe — the risk it carries is its own Mechanism B (elimination-phase caloric deficit), and the reintroduction phase provides the diagnostic information.

=== ALA (Alpha-Lipoic Acid)

*Appears in:* @sec:pdh-cascade E2, cross-reference matrix Phase 4 Group C.
#strong[HD] Substrate-repletion — PDH cofactor + antioxidant; supports PDH function.


#finding(claim: [PDH cofactor + antioxidant], explanation: [PDH cofactor + antioxidant → PDH activation rate-limiting (lactate reduction, improved exercise tolerance) and/or antioxidant capacity is the bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Neither PDH cofactor nor antioxidant capacity rate-limiting], explanation: [Neither PDH cofactor nor antioxidant capacity rate-limiting. Lesion is elsewhere in mitochondrial chain.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Paradoxical worsening (Pattern 5) identifies ETC bottleneck — diagnostic, not harmful. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable; screen first — alpha-lipoic acid can lower glucose and has rare insulin-autoimmune-syndrome reports in the literature; no ME/CFS-specific safety data (this entry records none).

=== Allopregnanolone

*Appears in:* Cross-reference matrix Phase 4 Group C.
#strong[HD] Threshold-modulatory — GABA-A neurosteroid site PAM; if deficiency confirmed, replacement is substrate-repletion.


#finding(claim: [GABA-A neurosteroid site functional and rate-limiting], explanation: [GABA-A neurosteroid site functional and rate-limiting. Allopregnanolone is a potent endogenous positive allosteric modulator of GABA-A at neurosteroid binding sites — improvement confirms GABAergic neurosteroid deficiency is the lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GABA-A neurosteroid site not rate-limiting], explanation: [GABA-A neurosteroid site not rate-limiting; or receptor desensitized. If allopregnanolone fails but benzodiazepines work → the GABA-A benzodiazepine site is intact; neurosteroid site is the specific lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Sedation at low dose], explanation: [Sedation at low dose → GABA-A neurosteroid supersensitivity (Pattern 1). Sedation threshold is the ordinal readout of GABAergic neurosteroid reserve — lower threshold = greater deficiency with compensatory receptor sensitization. No sedation at therapeutic dose → GABA-A neurosteroid site desensitized (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* J (exogenous neurosteroid → potential feedback suppression of endogenous neurosteroid synthesis — theoretical; magnitude unknown). *Protracted risk:* Very Low. *Permanent risk:* Very Low. Effects reverse with drug clearance. *Rechallenge:* Yes. If diagnostic response: the lesion is at neurosteroid-GABA-A site specifically — distinguishes from benzodiazepine-site lesions. The combined probe (allopregnanolone + benzodiazepine) maps which GABA-A modulatory site is dysfunctional.

=== Amantadine

*Appears in:* @sec:gerlier-dopamine-node, @sec:microglial-cascade Step K2d, @sec:central-motor-drive-cascade Step C3, cross-reference matrix.
#strong[HD] Threshold-modulatory — enhances presynaptic DA release; distinguishes from DAT blockers diagnostically.


#finding(claim: [Presynaptic DA release is the bottleneck], explanation: [Presynaptic DA release is the bottleneck — DA stores exist but release is impaired. Amantadine enhances DA release without blocking reuptake, distinguishing from methylphenidate.], certainty: [Low], level: [Partial root cause])

#finding(claim: [DA release machinery is intact], explanation: [DA release machinery is intact; lesion is postsynaptic or non-dopaminergic. If methylphenidate worked but amantadine didn't → reuptake is the bottleneck, not release.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated at standard doses. Dizziness or confusion at 100 mg → subclinical renal impairment (renally cleared).

#strong[W] *Mechanism:* B (metabolic cost of sustained dopaminergic tone — modest compared to methylphenidate), E (withdrawal after chronic use). *Protracted risk:* Low. *Permanent risk:* Very Low. Unlike amphetamines, amantadine does not reverse DAT or deplete VMAT2. Unlike methylphenidate, it does not block DAT — DA levels rise from enhanced release, not blocked clearance, producing lower peak synaptic DA and lower metabolic cost. *Rechallenge:* Yes, at lower dose.

=== Ambrisentan

*Appears in:* Cross-reference matrix Phase 4 Group C.
#strong[HD] Threshold-modulatory — endothelin receptor antagonist reducing pulmonary vasoconstriction; limited to documented PAH context.


#finding(claim: [Endothelin-1 antagonism], explanation: [Endothelin-1 antagonism → pulmonary vasodilation → improved PAH-related symptoms (limited relevance outside documented PAH with ME/CFS).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Endothelin pathway not rate-limiting.], explanation: [Endothelin pathway not rate-limiting.], certainty: [Low], level: [Partial root cause])

#strong[SE] Hepatotoxicity (ET receptor antagonist class effect), fluid retention, anemia.

#strong[W] *Mechanism:* A (hepatotoxicity, teratogenicity), F (unmasking subclinical hepatic impairment). *Protracted risk:* Moderate. *Permanent risk:* Low (hepatotoxicity reversible if caught early). *Rechallenge:* Only if PAH is confirmed and other ET antagonists are the only option; LFT monitoring mandatory.

=== Ambroxol

*Appears in:* Cross-reference matrix Phase 4 Group C.
#strong[HD] Threshold-modulatory — TRPV1 antagonist reducing muscle pain and PEM; mucolytic if airway symptoms.


#finding(claim: [TRPV1 antagonism], explanation: [TRPV1 antagonism → muscle pain reduction, PEM reduction. Mucolytic effect (if airway symptoms present).], certainty: [Low], level: [Partial root cause])

#finding(claim: [TRPV1 not rate-limiting for pain/PEM.], explanation: [TRPV1 not rate-limiting for pain/PEM.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GI upset → enteric TRPV1 hypersensitivity], explanation: [GI upset → enteric TRPV1 hypersensitivity. Confirms systemic TRPV1 engagement.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None known. TRPV1 antagonism is reversible. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable.

=== Amitriptyline (Low-Dose)

*Appears in:* @sec:piezo2-cascade Step C1, @sec:microglial-cascade Step K2d, @sec:heds-cascade, @sec:gerlier-pathway3, cross-reference matrix.
#strong[HD] Threshold-modulatory — H1 + M1 + NE/5-HT reuptake inhibition at low dose; multimodal sensory modulation.


#finding(claim: [H1 + M1 + NE/5-HT reuptake inhibition], explanation: [H1 + M1 + NE/5-HT reuptake inhibition → multimodal benefit for neuropathic pain, sleep, and mood if these systems are deficient.], certainty: [Low], level: [Partial root cause])

#finding(claim: [None of these systems rate-limiting.], explanation: [None of these systems rate-limiting.], certainty: [Low], level: [Partial root cause])

#strong[SE] Sedation at 5--10 mg (below antidepressant dose) → H1 receptor supersensitivity. Anticholinergic symptoms at low dose → subclinical AChE deficiency or undiagnosed Sjögren's.

#strong[W] *Mechanism:* E (withdrawal-PEM convergence after chronic use), J (anticholinergic effects on HPA and autonomic regulation). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. Withdrawal risk from chronic use (anticholinergic rebound, sleep deterioration). *Rechallenge:* Yes, with very slow taper planned in advance if chronic use is anticipated.

=== Amlodipine

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — L-type Ca²⁺ channel blocker reducing TRPV1-mediated vasoconstriction downstream; does not correct TRPV1 dysfunction.


#finding(claim: [L-type Ca²⁺ channel-mediated vasoconstriction rate-limiting for microvascular perfusion deficits], explanation: [L-type Ca²⁺ channel-mediated vasoconstriction rate-limiting for microvascular perfusion deficits. TRPV1 activation on vascular smooth muscle opens L-type Ca²⁺ channels → vasoconstriction. Amlodipine blocks this downstream effect and restores perfusion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [L-type Ca²⁺ channels not rate-limiting for vascular dysfunction], explanation: [L-type Ca²⁺ channels not rate-limiting for vascular dysfunction. If amlodipine fails but cilostazol works → microvascular pathology is platelet/endothelial, not L-type channel-mediated.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Peripheral edema without perfusion benefit], explanation: [Peripheral edema without perfusion benefit → venous capacitance vessel dilation exceeding arteriolar benefit (Pattern 4) — confirms the microvascular lesion is arteriolar; the venous side is not the bottleneck. Flushing at therapeutic dose → dihydropyridine-mediated vasodilation confirms intact endothelium (informative null: absence of flush → severe endothelial dysfunction). BP drop without symptom improvement → the patient's orthostatic tolerance depends on L-type Ca²⁺-mediated vasoconstriction (Pattern 1).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — excessive vasodilation in POTS patients with borderline cerebral perfusion → worsening orthostasis). Reversible with drug clearance (half-life 30--50h). *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, at 1.25--2.5 mg with orthostatic monitoring. If BP drop without symptom improvement: L-type Ca²⁺-mediated vasoconstriction is load-bearing for orthostatic tolerance — diagnostic done; use alternative vasodilators (PDE5i, pentoxifylline).

=== Amphetamines (Dextroamphetamine, Lisdexamfetamine) <warn:amphetamine-permanent-risk>

*Appears in:* @sec:microglial-cascade Step K2b, @sec:central-motor-drive-cascade Step C2, cross-reference matrix.
#strong[HD] Symptomatic — reverses DAT + VMAT2 releasing DA/NE; most dangerous stimulant class: VMAT2 depletion, permanent terminal damage, PMC, metabolic PEM. Diagnostic value: confirms presynaptic DA terminals functional.


#finding(claim: [VMAT2 + DAT reversal], explanation: [VMAT2 + DAT reversal → DA release confirms presynaptic DA terminals are present and functional. Cognitive improvement confirms DA is rate-limiting.], certainty: [Low], level: [Partial root cause])

#finding(claim: [DAT absent or saturated, or DA system not bottleneck.], explanation: [DAT absent or saturated, or DA system not bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Cluster-dependent stimulant benefit — cognitive-predominant only], explanation: [Cluster-dependent stimulant benefit: in the $n = 3{,}925$ patient-reported survey, ADHD prescription stimulants helped brain fog (77.1%) and general fatigue (71.7%), but did NOT improve PEM (effect −1.5%) or POTS (−3.0%); they were beneficial in the cognitive/sleep-pain cluster (62.1% positive) where POTS is low (3.7%), yet showed no significant benefit in the multisystemic cluster @Eckey2025PatientReported. A minority (17–21%) reported these medications worsened their condition. This empirically grounds the recommendation to trial stimulants ONLY in a low-POTS, cognitive-predominant profile, never in POTS-dominant or multisystemic patients. Note that "helped brain fog" in this survey is a subjective report; large-sample evidence indicates the benefit is mediated by arousal/reward-effort salience rather than restored attention capacity @Kay2025stimulantarousalreward, so it is a symptomatic signal and not evidence of cognitive restoration.], certainty: [Medium], level: [Partial root cause])

#finding(claim: [Severe post-dose crash indistinguishable from PEM], explanation: [Severe post-dose crash indistinguishable from PEM → VMAT2 terminal compromise. See @sec:side-effects-diagnostic.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (VMAT2 depletion → direct terminal damage) + B (metabolic PEM from sustained increased energy expenditure + tachycardia) + C (paradoxical excitation if D2 supersensitivity) + E (withdrawal dopamine crash → PEM) + H (PMC — cognitive benefit masks PEM warning, enables sustained overexertion). *Protracted risk:* Very High. *Permanent risk:* High. VMAT2 terminal dropout, mitochondrial DNA damage, and epigenetic consolidation converge — the single most dangerous medication class in this chapter. *Rechallenge:* NEVER. Document as severe intolerance. Counsel patient that all catecholamine-releasing agents (pseudoephedrine, ephedrine, high-dose caffeine) carry the same risk.

=== Anakinra

*Appears in:* Cross-reference matrix Group A, @sec:innate-immune-hyperactivation-cascade U2.
Corrective — blocks IL-1 receptor, interrupting IL-1β-driven autoinflammatory amplification; does not address IL-1β source


#finding(claim: [IL-1α and IL-1β are rate-limiting for the sickness-behavior / inflammatory phenotype], explanation: [IL-1α and IL-1β are rate-limiting for the sickness-behavior / inflammatory phenotype. IL-1 receptor antagonism blocks both IL-1α and IL-1β — broader than canakinumab (IL-1β only). Improvement confirms IL-1-driven pathology dominates.], certainty: [Low], level: [Partial root cause])

#finding(claim: [IL-1 not rate-limiting], explanation: [IL-1 not rate-limiting. If anakinra fails but canakinumab works → IL-1β alone is the driver; IL-1α blockade adds no benefit (or is counterproductive). If anakinra fails but colchicine works → the inflammasome is the lesion, but IL-1 is not the dominant downstream effector (IL-18 or pyroptosis-driven).], certainty: [Low], level: [Partial root cause])

#strong[SE] Injection-site reaction → intact innate immune recognition — confirms immune competence within the context of autoimmune pathology (Pattern 2). Severe infection on anakinra → the IL-1 pathway was load-bearing for host defense — narrows the therapeutic window: IL-1 blockade is immunosuppressive in this patient (Pattern 4).

#strong[W] *Mechanism:* D (IL-1 blockade → immunosuppression → infection susceptibility during treatment window). IL-1 blockade is reversible with drug clearance (half-life 4--6h — short; daily dosing). *Protracted risk:* Low. *Permanent risk:* Very Low. Infection risk resolves with discontinuation. *Rechallenge:* Only if IL-1-driven pathology is confirmed by response and no severe infection occurred. Short half-life is an advantage — rapid reversibility if infection develops.

=== Apixaban

*Appears in:* Cross-reference matrix Group A.
Corrective — Factor Xa inhibitor reducing microthrombi formation — bleeding risk; research-stage


#finding(claim: [Factor Xa-mediated microclot pathology rate-limiting for tissue hypoperfusion and PEM], explanation: [Factor Xa-mediated microclot pathology rate-limiting for tissue hypoperfusion and PEM. Direct factor Xa inhibition prevents fibrin microclot formation — improvement confirms coagulation-driven microvascular occlusion is the dominant lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Microclot pathology not rate-limiting, or microclots are fibrinolytic-resistant (not Factor Xa-mediated)], explanation: [Microclot pathology not rate-limiting, or microclots are fibrinolytic-resistant (not Factor Xa-mediated). If apixaban fails but nattokinase/lumbrokinase works → the microclot pathology is fibrinolytic-sensitive, not anticoagulation-preventable. One factor Xa inhibitor has now failed in a randomised test: rivaroxaban produced no fatigue benefit over 12 weeks in 778 never-hospitalised post-COVID patients, adjusted difference $-1.06$ points (95% CI $-2.47$ to $0.35$) @StimulateICP2026rivaroxaban. That instantiates the predicted branch without resolving it, because the fibrinolytic arm of the differential remains untested.], certainty: [Low], level: [Partial root cause])

#strong[SE] Bleeding at prophylactic dose → hemostatic reserve critically low — the coagulation system is already strained; microclots may be compensatory, not pathological (Pattern 4). No bleeding at therapeutic dose → coagulation system intact — safe to continue (Pattern 5).

#strong[W] *Mechanism:* A (anticoagulation → bleeding risk — clinically significant if supratherapeutic or in patients with pre-existing hemostatic defects). *Protracted risk:* Low. *Permanent risk:* Very Low (unless intracranial or GI hemorrhage occurs). *Rechallenge:* Yes, with careful monitoring for bleeding signals. The diagnostic probe is obtained at the first bleeding signal — discontinue immediately. DOAC preferred over warfarin for predictability and lower monitoring burden. Never combine with antiplatelet agents unless specifically indicated and monitored.

=== Arginine

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Substrate-repletion — NO precursor; supports endothelial function if arginine is rate-limiting.


#finding(claim: [NO-mediated vasodilation is rate-limiting for microvascular perfusion], explanation: [NO-mediated vasodilation is rate-limiting for microvascular perfusion. Arginine is the NOS substrate — if supplementation improves perfusion, NOS is functional but substrate-limited.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NOS not substrate-limited], explanation: [NOS not substrate-limited; or endothelial NOS is dysfunctional (uncoupled — producing superoxide instead of NO). If citrulline works but arginine doesn't → first-pass metabolism limits arginine; the urea cycle is intact.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Herpesvirus outbreak at standard dose], explanation: [Herpesvirus outbreak at standard dose → arginine feeding viral replication — consistent with viral reactivation being the dominant pathology (Pattern 2). The outbreak is the primary readout: it supports arginine being absorbed and bioavailable, and active herpesvirus replication being present (section reading rule: support, not proof — the outbreak is compatible with several reactivation triggers, of which arginine availability is one). GI distress → rapid bacterial arginine metabolism producing polyamines. Worsening without viral outbreak → eNOS uncoupling — arginine feeds superoxide production rather than NO (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — arginine feeding herpesvirus replication → viral flare → PEM cascade), D (if eNOS uncoupled: arginine → superoxide → oxidative damage). *Protracted risk:* Low. *Permanent risk:* Very Low (viral outbreak resolves with cessation of arginine loading; acyclovir/valacyclovir can suppress). *Rechallenge:* Never if herpesvirus outbreak occurred — arginine is feeding active viral replication. Use citrulline as alternative NO precursor — bypasses first-pass arginase but does not bypass viral arginine uptake. If no outbreak but worsening: eNOS likely uncoupled — NO pathway probe is completed; do not rechallenge.

=== Aripiprazole (Low-Dose)

*Appears in:* @sec:gerlier-dopamine-node, @sec:microglial-cascade Step K2d, @sec:dopamine-convergence, cross-reference matrix. #emph[Clinical reference:] Chapter @ch:medication-response-reference, LDA section — response interpretation, dose-response differential (0.2–2 mg), combination inference with LDN.
#strong[HD] Threshold-modulatory — microglial D2 partial agonism raising activation threshold; symptomatic dopaminergic cognitive support. Does not remove what primed the microglia.

*Pharmacology caveats for the ME/CFS framework:* aripiprazole's partial-agonist properties are receptor-density-dependent — at high D2 density (the supersensitive state the framework postulates), its intrinsic activity rises to a robust partial agonist at D2L and a full agonist at D2S in vitro @Tadori2011D2D3FunctionalPotency, so the "safer in supersensitivity" framing degrades exactly where it is needed most. It is not ICD-sparing at the reported endpoints: aripiprazole's ICD-composite relative risk (7.71, 5.81–10.34) is of similar magnitude to pramipexole's gambling relative risk (7.61, 2.75–21.07) — the comparison is cross-endpoint, no pramipexole ICD-composite RR is reported, and ropinirole's ICD-composite RR (3.28, 2.31–4.66) is lower @Etminan2017ICDPharmacoepi — the actionable rule is to screen both, so QUIP-RS screening applies to LDA as well. In severe RLS with dopamine-agonist augmentation, aripiprazole 5 mg/day ("low-dose" per the source; outside the paper's 0.25–2 mg LDA window) was initiated first, followed by gradual DA tapering (the verified co-administration sequence; the "dopaminergic stabilizing" reading is the authors' rationale, not adjudicated from the data) — complete DA withdrawal in 18/18 @GarciaMalo2026AripiprazoleRLSAugmentation; a co-administration window during the taper, not a steady-state co-therapy with a full agonist. Full combination analysis: @sec:pramipexole-lda-combo.


#finding(claim: [D2/D3 partial agonism], explanation: [D2/D3 partial agonism → DA dysfunction rate-limiting. Lesion at or above D2/D3 receptor level.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Lesion below D2/D3 (VMAT2, ATP-dependent release, or non-dopaminergic).], explanation: [Lesion below D2/D3 (VMAT2, ATP-dependent release, or non-dopaminergic).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Akathisia at microdose (0.25--0.5 mg)], explanation: [Akathisia at microdose (0.25--0.5 mg) → severe DA deficiency with supersensitive D2/D3 receptors (Pattern 3). Duration of akathisia after clearance: ≤1 week → simple receptor occupancy; 2--6 weeks → receptor-state consolidation; >6 weeks → microglial triggering. If neither akathisia nor therapeutic response → D2/D3 neither deficient nor responsive (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (receptor-state consolidation — D2/D3 driven into persistent activated state), C (paradoxical — supersensitive receptors produce full-agonist-level activation from partial agonism), D (microglial triggering via D2/D3 on microglia). *Protracted risk:* Low--Moderate (akathisia persisting weeks beyond clearance). *Permanent risk:* Low (microglial triggering becoming self-sustaining — rare but theoretically plausible). *Rechallenge:* At 0.05--0.1 mg (liquid titration) if prior akathisia resolved with drug clearance. NEVER if akathisia persisted weeks beyond clearance or if microglial triggering suspected.

=== Ashwagandha (Withania somnifera)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — adaptogen with GABA-A modulation + cortisol reduction.


#finding(claim: [Cortisol-mediated stress-axis pathology is rate-limiting], explanation: [Cortisol-mediated stress-axis pathology is rate-limiting. Ashwagandha reduces stress-induced cortisol elevation — improvement confirms cortisol excess (not deficiency) is the dominant HPA lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [HPA axis not cortisol-excess driven], explanation: [HPA axis not cortisol-excess driven; patient may have low cortisol. If worsening → ashwagandha pushed already-low cortisol lower — confirms HPA axis is deficient, not excessive (Pattern 1).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Worsening of fatigue, orthostatic intolerance], explanation: [Worsening of fatigue, orthostatic intolerance → low-cortisol phenotype confirmed — the patient has adrenal insufficiency or blunted HPA axis; cortisol-lowering agents are contraindicated (Pattern 1). This worsening IS diagnostic: it localizes the HPA lesion to deficiency, not excess. Sedation at low dose → GABAergic component potent in this patient — ashwagandha's GABA-mimetic effects are dominant (Pattern 4).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* J (cortisol suppression in HPA-deficient patients → worsening of hypocortisolism). *Protracted risk:* Very Low. *Permanent risk:* Very Low. Cortisol suppression reverses with discontinuation. *Rechallenge:* Never if fatigue/orthostasis worsened — the hypocortisol phenotype is confirmed. If sedation only: lower dose; the GABAergic component is dominant. The worsening response is diagnostic information obtained at minimal risk.

=== Aspirin / NSAIDs

*Appears in:* @sec:side-effects-diagnostic, cross-reference matrix.
#strong[HD] Threshold-modulatory — COX inhibition reducing prostaglandin-mediated inflammation/pain; does not address trigger.


#finding(claim: [COX-1/COX-2 inhibition], explanation: [COX-1/COX-2 inhibition → prostaglandin-driven inflammation is rate-limiting (TRPV1 pain, PGE2-mediated vasodilation in POTS).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Prostaglandin pathway not rate-limiting], explanation: [Prostaglandin pathway not rate-limiting. Inflammation/pain is non-prostaglandin-mediated.], certainty: [Low], level: [Partial root cause])

#finding(claim: [MCAS worsening at antiplatelet dose], explanation: [MCAS worsening at antiplatelet dose → COX-1 inhibition removes prostaglandin brake on mast cell degranulation (a prostaglandin (presumed PGD2) was tonically inhibiting mast cells). Consistent with the prostaglandin-buffered MCAS subtype (section reading rule; and note the book's own caveat that flush/worsening prevention patterns do not by themselves establish the subtype — ch25 sec-10 subsec-14:218).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — mast cell destabilization via prostaglandin brake removal with sustained MCAS flare), D (mast cell sensitization from uncontrolled degranulation episode), G (cumulative GI mucosal damage → chronic iron-deficiency anemia in already-fatigued patient). *Protracted risk:* Low. *Permanent risk:* Very Low. MCAS flare resolves on discontinuation. *Standard NSAID/aspirin safety screen before any use in this book's protocols:* NSAID-exacerbated respiratory disease, GI ulceration or bleeding history, anticoagulation, platelet disorders, and adolescents (Reye syndrome) — the screen applies here, at every aspirin pre-medication site (ch25 sec-02 subsec-01 subsubsec-02:8; sec-10 subsec-14:218), at every aspirin trial site (this section's montelukast entry; ch25 sec-10 subsec-05 subsubsec-05), and at every deliberate aspirin challenge site (ch25 sec-10 subsec-01:25, the aspirin-worsening readout of the prostaglandin-buffered subtype; ch25 sec-10 subsec-05 subsubsec-02:7; appendix-j's graded aspirin AERD challenge — supervised, FEV1-monitored, and dosed to 650 mg, the highest aspirin exposure in this book), as well as at the patient-led and readout-side aspirin uses (the niacin flush-prevention readout at ch25 sec-10 subsec-01:51; this section's H1-antihistamines entry). *Rechallenge:* If aspirin worsened MCAS: trial celecoxib (COX-2 selective) after its own screen — celecoxib carries a sulfonamide group and is contraindicated in sulfonamide allergy (book's reading of the label) — and if tolerated, the protective prostaglandin is COX-1-derived (a mast-cell prostaglandin, presumed PGD2; COX-1 products include TXA2 and PGE2 as well, so the specific identity is an inference). If celecoxib also worsens, avoid all NSAIDs. Prefer celecoxib over etoricoxib in this population — an uncited comparative claim in the book's convention (no head-to-head trial compares them here; the preference rests on etoricoxib's stronger pressor/oedema signal and its US non-availability, while celecoxib carries its own BP/edema liability — the compendium's Celecoxib/Etoricoxib entry).

=== Atomoxetine

*Appears in:* @sec:microglial-cascade Step K2d, @sec:noradrenergic-node, cross-reference matrix.
#strong[HD] Threshold-modulatory — selective NET inhibitor increasing NE tone; does not correct why NE is deficient.


#finding(claim: [NE reuptake inhibition], explanation: [NE reuptake inhibition → NE deficiency rate-limiting. Cognitive benefit (PFC-dependent tasks) confirms prefrontal NE deficit.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NE not rate-limiting], explanation: [NE not rate-limiting. Did NE levels rise? If yes but no cognitive benefit → postsynaptic α2A lesion. If no → presynaptic synthesis failure.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Tachycardia/BP elevation at subtherapeutic dose without cognitive benefit], explanation: [Tachycardia/BP elevation at subtherapeutic dose without cognitive benefit → PFC α2A desensitization (Pattern 4). Cognitive benefit without BP/HR change → DA system is the bottleneck (NET block raises NE but not DA; benefit is from NE reuptake alone).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (metabolic PEM from HR increase + increased sympathetic tone — less than methylphenidate but still present), E (withdrawal after chronic use). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. Lower than methylphenidate because atomoxetine is pure NRI (no DAT block → no DA depletion). *Rechallenge:* Yes, at lower dose, with HR monitoring.

=== Azathioprine

*Appears in:* Cross-reference matrix Group B.
Corrective — purine synthesis inhibitor; broad immunosuppression — high side-effect burden; requires TPMT testing


#finding(claim: [Purine-dependent lymphocyte proliferation rate-limiting], explanation: [Purine-dependent lymphocyte proliferation rate-limiting — T-cell- and B-cell-driven autoimmunity confirmed. Azathioprine blocks purine synthesis → reduced lymphocyte expansion → improvement confirms lymphocyte-driven pathology is dominant.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Lymphocyte expansion not rate-limiting], explanation: [Lymphocyte expansion not rate-limiting — non-proliferative autoimmune mechanisms (autoantibody production by long-lived plasma cells, complement activation). If azathioprine fails but rituximab works → B-cell-driven, but the lesion is mature antibody-secreting cells, not proliferating precursors.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Myelotoxicity at subtherapeutic dose (ANC < 1,500 at 50 mg/day)], explanation: [Myelotoxicity at subtherapeutic dose (ANC < 1,500 at 50 mg/day) → TPMT deficiency / intermediate metabolizer — 6-MP accumulation from impaired methylation → the patient cannot safely metabolize azathioprine (Pattern K). The myelotoxicity at subtherapeutic dose is the diagnostic signal: TPMT genotype/phenotype is the bottleneck.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (direct hematopoietic toxicity — cumulative myelosuppression), D (prolonged immunosuppression → infection susceptibility, lymphoma risk — cumulative). *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate (secondary malignancy risk with prolonged use). *Rechallenge:* Only if TPMT normal and response confirmed. Weekly CBC monitoring mandatory. If myelotoxicity at subtherapeutic dose: TPMT deficiency confirmed — azathioprine permanently contraindicated. Use mycophenolate (different metabolic pathway) as alternative.

=== B12 (Vitamin B12 / Cobalamin)

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion — repletes B12 if deficient; supports methylation and mitochondrial function.


#finding(claim: [B12 deficiency rate-limiting for methylation, DNA synthesis, or neurological function], explanation: [B12 deficiency rate-limiting for methylation, DNA synthesis, or neurological function. Improvement confirms B12 was the bottleneck — one of the few fully reversible lesions in the ME/CFS differential.], certainty: [Low], level: [Partial root cause])

#finding(claim: [B12 not rate-limiting], explanation: [B12 not rate-limiting. Normal serum B12 + no improvement → methylation cycle competent; consider folate, SAMe, or non-methylation pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [No response despite documented low serum B12], explanation: [No response despite documented low serum B12 → functional B12 deficiency — serum B12 is normal or elevated but cellular B12 is unavailable (transcobalamin deficiency, autoantibodies to intrinsic factor, or impaired B12 transport across the BBB). Check MMA and homocysteine — if both normal, B12 status is adequate despite low serum level.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. B12 is a water-soluble vitamin. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. B12 should be the first nutritional deficiency excluded — fatigue, neuropathy, and cognitive dysfunction are indistinguishable from ME/CFS symptoms. Methylcobalamin preferred over cyanocobalamin for neurological symptoms (does not require hepatic conversion).

=== Baclofen

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — GABA-B agonist reducing muscle spasticity; does not address what causes the spasticity.


#finding(claim: [GABA-B-mediated muscle spasticity rate-limiting], explanation: [GABA-B-mediated muscle spasticity rate-limiting. GABA-B agonism reduces muscle hypertonia — confirms spinal GABA-B circuits are intact and spasticity is the dominant muscle symptom driver.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Muscle symptoms not GABA-B-mediated], explanation: [Muscle symptoms not GABA-B-mediated; or spasticity is non-neural. If baclofen fails but cyclobenzaprine works → 5-HT2-mediated muscle tension is dominant.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Sedation at 5 mg], explanation: [Sedation at 5 mg → central GABA-B supersensitivity — GABA-B circuits are hypersensitive from chronic GABA deficiency (Pattern 1). Intrathecal baclofen without sedation but with spasticity relief → the problem is spinal, not supraspinal — confirms the GABA-B lesion is at the spinal level. Paradoxical muscle stiffness → GABA-B desensitization with compensatory glutamatergic upregulation (Pattern 2).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal after chronic use → GABA-B receptor downregulation → severe spasticity rebound, autonomic instability, seizures at high chronic dose). *Protracted risk:* Low. *Permanent risk:* Very Low (withdrawal resolves with slow taper). *Rechallenge:* Yes, at 2.5--5 mg. Never discontinue abruptly if chronic use >2 weeks — taper over weeks. If sedation at low dose: GABA-B supersensitivity confirmed — the dose reduction is the diagnostic signal.

=== BC007 / Immunoadsorption

*Appears in:* @sec:gpcr-cascade I1, @sec:ion-channel-convergence, cross-reference matrix Phase 4 Group A.
Restorative — removes pathogenic GPCR autoantibodies from circulation; plasma cells continue producing AAb — effect transient


#finding(claim: [GPCR AAb rate-limiting], explanation: [GPCR AAb rate-limiting — AAb removal restores receptor function. If multi-channel improvement → PIP2 convergence. If BC007 works but IA doesn't → BC007-targeted AAb subtype (specific β2/M2/AT1 etc.) confirmed.], certainty: [Low], level: [Partial root cause])

#finding(claim: [AAb absent, non-pathogenic, not rate-limiting], explanation: [AAb absent, non-pathogenic, not rate-limiting; or AAb not removed by IA column type (column mismatch). If IA fails but BC007 works → different AAb removed.], certainty: [Low], level: [Partial root cause])

#finding(claim: [BC007 vs IA dissociation], explanation: [BC007 vs IA dissociation → narrows AAb subtype. No flare + no response → profound immune exhaustion or zero pathogenic AAb (Pattern 5). Hypotension during procedure → POTS with borderline cerebral perfusion.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (metabolic PEM — procedure time + hemodynamic stress + complement activation from blood-membrane contact in IA). Unlike IVIG, IA does not introduce exogenous IgG — no immune-complex formation risk. The risk is hemodynamic/metabolic: extracorporeal circuit stresses the cardiovascular system. *Protracted risk:* Low--Moderate. *Permanent risk:* Low. Procedure-induced catastrophic PEM is possible in the most severe patients but uncommon. *Rechallenge:* Acceptable with hemodynamic support (IV fluids, supine positioning, midodrine pre-treatment for POTS). BC007 (IV infusion without extracorporeal circuit) eliminates the hemodynamic stress of IA.

=== BCAA (Branched-Chain Amino Acids)

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion — supplies branched-chain amino acids; compensates for catabolic muscle breakdown.


#finding(claim: [Catabolic amino acid depletion rate-limiting for energy and muscle function], explanation: [Catabolic amino acid depletion rate-limiting for energy and muscle function. BCAA supplementation restores branched-chain amino acid pools — confirms catabolic metabolism is actively degrading muscle for gluconeogenic substrate.], certainty: [Low], level: [Partial root cause])

#finding(claim: [BCAA depletion not rate-limiting], explanation: [BCAA depletion not rate-limiting. Amino acid pools are adequate; energy failure is mitochondrial, not substrate-limited.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Worsening of brain fog], explanation: [Worsening of brain fog → BCAA competition with tryptophan at the large neutral amino acid transporter → reduced brain tryptophan → reduced serotonin synthesis. Confirms the blood-brain barrier amino acid transporter is the bottleneck — BCAAs outcompete tryptophan for CNS entry (Pattern 4). No effect → amino acid depletion is not the bottleneck.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. BCAAs are dietary amino acids. Brain fog from tryptophan competition resolves with dose reduction or discontinuation. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with lower dose or BCAA/tryptophan co-administration. If brain fog: the CNS amino acid transporter competition is confirmed — reduce BCAA dose or take with tryptophan.

=== Belzutifan

*Appears in:* @sec:hif1a-ct-cascade Step N3 (capillary basement membrane thickening intercept). Not in the cross-reference matrix (the matrix carries no belzutifan row).
Corrective — HIF-2α inhibitor; if HIF-2α drives vascular pathology, targets the hypoxic signaling cascade — research-stage


#finding(claim: [HIF-2α-driven pathology rate-limiting], explanation: [HIF-2α-driven pathology rate-limiting — the endothelial glycolytic shift and angiogenic imbalance are consistent with HIF-2α dependence. Belzutifan blocking HIF-2α transcription and the patient improving is consistent with HIF-2α stabilization being the dominant pathway; it does not establish the *origin* of that stabilization — a response cannot distinguish viral-induced ROS from other ROS sources, and HIF-2α has many upstream causes (section reading rule, item 1).], certainty: [Low], level: [Partial root cause])

#finding(claim: [HIF-2α not rate-limiting], explanation: [HIF-2α not rate-limiting; or the lesion is HIF-1α-driven (not HIF-2α-selective). If belzutifan fails but DMF works, the reading is *consistent with* a dominant HIF-1α contribution — with two caveats. DMF's Nrf2 arm is reported to suppress HIF-1α and HIF-2α downstream, and DMF's fumarate arm *inhibits* prolyl hydroxylase and stabilises HIF-1α, so DMF moves the target in both directions and a DMF response does not localise to one arm (ch25 sec-02 subsec-01 subsubsec-02:8). Belzutifan's own selectivity is for HIF-2α, so its null is the cleaner isoform readout.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Anemia at standard dose], explanation: [Anemia at standard dose → EPO is HIF-2α-dependent — confirms systemic HIF-2α engagement (Pattern 4). The anemia IS diagnostic: HIF-2α was load-bearing for erythropoiesis. Hypoxia symptoms without anemia → HIF-2α inhibition unmasks pre-existing pulmonary or cardiovascular limitation.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (anemia from EPO suppression → reduced oxygen-carrying capacity → tissue hypoxia → metabolic PEM in already energy-depleted patient). *Protracted risk:* Low--Moderate. *Permanent risk:* Low (anemia reverses with drug clearance or dose adjustment). *Rechallenge:* Only with hemoglobin monitoring and at lowest effective dose. The anemia confirms the drug is working at the molecular target — if benefit exceeds anemia cost, continue with supportive care.

=== Benzodiazepines / Z-Drugs

*Appears in:* Cross-reference matrix Group A (Z-drugs as zolpidem), sleep cascade sections.
#strong[HD] Symptomatic — GABA-A potentiation suppressing anxiety/spasm/insomnia without addressing cause — PMC (masking PEM), withdrawal risk.


#finding(claim: [GABA-A α1 system intact and responsive], explanation: [GABA-A α1 system intact and responsive — sleep initiation is GABA-A-dependent. Confirms sleep onset is GABA-A modulated.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GABA-A system not rate-limiting for sleep], explanation: [GABA-A system not rate-limiting for sleep. Sleep pathology is orexin, histaminergic, circadian, or pain-driven.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Paradoxical excitation], explanation: [Paradoxical excitation → GABAergic inversion (NKCC1/KCC2 chloride gradient reversal, Pattern 2). Absent amnesia → hippocampal α1 desensitized from chronic GABAergic tone. Complex behaviours at therapeutic dose → striatal GABA-A dysregulation (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical excitation from chloride gradient inversion), E (withdrawal-PEM convergence — benzodiazepine withdrawal is among the most severe withdrawal syndromes, with anxiety, insomnia, tachycardia, and autonomic instability persisting for months). Chronic use also causes H (PMC — anxiolysis and muscle relaxation suppress PEM warning signals). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. The withdrawal-triggered PEM cascade can advance the ratchet; additionally, chronic use may cause cumulative cognitive impairment (GABAergic suppression of glutamatergic plasticity) that does not fully reverse. *Rechallenge:* Yes with very slow taper planned in advance (months, not weeks). A patient on clonazepam 0.5 mg nightly for 2 years should taper over 6--12 months (0.0625--0.125 mg every 4--8 weeks).

=== Berberine

*Appears in:* Cross-reference matrix Group C.
Corrective — natural metformin analog; AMPK activation restoring metabolic efficiency — bioavailability-limited


#finding(claim: [AMPK/mTOR pathway rate-limiting for metabolic dysfunction], explanation: [AMPK/mTOR pathway rate-limiting for metabolic dysfunction. Berberine is a natural metformin analog — AMPK activation restores metabolic efficiency.], certainty: [Low], level: [Partial root cause])

#finding(claim: [AMPK pathway not rate-limiting], explanation: [AMPK pathway not rate-limiting; or GI side effects prevent titration to therapeutic dose.], certainty: [Low], level: [Partial root cause])

#strong[SE] GI ceiling before metabolic benefit → gut AMPK activation is the limiting factor, not systemic (Pattern 4). Gut mitochondrial vulnerability prevents reaching therapeutic systemic dose.

#strong[W] *Mechanism:* B (GI distress → reduced oral intake → metabolic PEM — minimal), G (cumulative GI mucosal effects with prolonged use — theoretical). *Protracted risk:* Very Low. *Permanent risk:* Very Low. Reversible on discontinuation. *Rechallenge:* Yes, at lower dose with gradual titration.

=== Beta-Blockers (Propranolol, Metoprolol, Bisoprolol, Nebivolol)

*Appears in:* @sec:pots-cascade Q1, cross-reference matrix.
#strong[HD] Threshold-modulatory — reduces sympathetic tone at cardiac/vascular β-receptors; compensates for excessive adrenergic signaling without correcting the source.


#finding(claim: [Sympathetic overactivation rate-limiting for HR], explanation: [Sympathetic overactivation rate-limiting for HR. β1 blockade controls tachycardia without the metabolic cost of full sympathetic suppression (if cardioselective). Nebivolol → additional NO-mediated vasodilation may benefit endothelial dysfunction.], certainty: [Low], level: [Partial root cause])

#finding(claim: [HR not the bottleneck], explanation: [HR not the bottleneck; or β2 metabolic cost unacceptable. Fatigue worsening → β2-AR lipolysis was a fallback energy pathway; PDH/ETC impairment (Pattern 1).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Real-world worsening confirms heterogeneous β-blocker response], explanation: [Real-world heterogeneity: in a $n = 3{,}925$ patient-reported survey, 17–21% of patients reported that beta-blockers (alongside ADHD stimulants and Mestinon) worsened their condition, even though a majority benefited (beta-blockers/ivabradine NAS 47.1%). This quantifies the β2-metabolic-cost failure mode — a minority experience fatigue- or PEM-worsening that the mean response obscures.], certainty: [Medium], level: [Partial root cause])

#finding(claim: [Fatigue worsening at low dose], explanation: [Fatigue worsening at low dose → β2-AR blockade removes lipolysis backup in PDH-impaired patients (Pattern 1). Nebivolol fatigue less than propranolol → β1-selectivity + NO benefit confirms β2 metabolic cost. Cold extremities → β2-mediated vasodilation in skin was load-bearing.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (β2 blockade → loss of lipolysis backup → mitochondrial fuel shortage), B (reduced cardiac output may trigger PEM in patients dependent on compensatory tachycardia for perfusion), F (unmasking dependency on sympathetic drive for cardiac output in stiff, hypovolemic ventricle). *Protracted risk:* Low. *Permanent risk:* Very Low. Effects reverse with drug clearance. *Rechallenge:* If fatigue from non-selective β-blocker: trial cardioselective (bisoprolol) or nebivolol (β1-selective + NO). If all β-blockers cause fatigue: β2-lipolysis is load-bearing → avoid β2 blockade.

=== Bisphosphonates (Alendronate, Risedronate)

*Appears in:* @subsec:bone-density-osteoporosis (osteoporosis treatment in ME/CFS, ch30).
Antiresorptive — inhibit osteoclast-mediated bone resorption (farnesyl pyrophosphate synthase in the mevalonate pathway), reducing bone turnover. Not approved for or studied in ME/CFS; relevant only as a documented osteoporosis-treatment option with ME/CFS-specific caveats (see @subsec:bone-density-osteoporosis).

#finding(claim: [Sustained reduction in bone turnover on biochemical markers confirms resorption-driven bone loss], explanation: [Sustained reduction in bone-turnover markers (CTX, NTX) on bisphosphonate confirms that the patient's bone loss is resorption-driven and responds to osteoclast inhibition — supporting a mechanical-unloading/disuse (or post-menopausal) bone-loss mechanism rather than a purely low bone-formation state. Response is not ME/CFS-specific; it reflects the shared bone-remodeling biology of any immobilization.], certainty: [Low], level: [Partial root cause])

#finding(claim: [No bone-turnover response or continued loss], explanation: [No bone-turnover response or continued BMD loss on bisphosphonate → non-osteoclast-driven bone loss (low bone formation, e.g. anabolic insufficiency, or an absorption/administration failure from the upright-posture/empty-stomach requirement). Atypical femur fracture on long-term use → atypical, low-turnover bone fragility that paradoxically worsens on bisphosphonate.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Side effects overlapping ME/CFS symptoms], explanation: [Side effects overlapping ME/CFS symptoms — the MEA reports trial-and-error difficulty. Musculoskeletal pain, oesophageal irritation, and (for some) fatigue can be indistinguishable from ME/CFS baseline, complicating attribution. If a ME/CFS patient worsens on bisphosphonate, distinguish drug-related musculoskeletal pain from PEM before attributing to disease flare.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (pharmacological side-effects overlapping ME/CFS symptom burden complicate differential attribution), H (atypical femur fracture on long-term use, approximately 100 per 100,000 person-years; calcium-only supplementation ↑ MI risk — see @subsec:bone-density-osteoporosis). *Protracted risk:* Low. *Permanent risk:* Low (atypical femur fracture is permanent once it occurs). *Rechallenge:* After a trial-offer for non-response. Administration constraints (upright posture, empty stomach) are difficult or impossible for many bedbound patients — this is a practical, not mechanistic, limitation. Pregnancy/lactation: not recommended.

=== Bromocriptine / Rotigotine

*Appears in:* Cross-reference matrix Group B, @sec:central-motor-drive-cascade Step C2.
#strong[HD] Threshold-modulatory — dopamine agonist compensating for deficient dopamine tone.


#finding(claim: [D2/D3 postsynaptic receptors intact and responsive], explanation: [D2/D3 postsynaptic receptors intact and responsive — same pharmacodiagnostic as pramipexole. Rotigotine patch provides continuous delivery to distinguish PK vs PD ceiling.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Lesion not at D2/D3], explanation: [Lesion not at D2/D3 — synthesis, storage, or downstream signaling is the bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Nausea/OH at RLS dose], explanation: [Nausea/OH at RLS dose → D2 supersensitivity in area postrema and vasculature (Pattern 1). Rotigotine patch tolerated but oral bromocriptine not → delivery kinetics matter — continuous vs pulsatile D2 activation.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (DA agonist → sustained D2/D3 activation → potential receptor-state consolidation in supersensitive patients), C (paradoxical — D2 agonism in a DA-deficient system may trigger agitation or dyskinesia). *Protracted risk:* Low--Moderate. *Permanent risk:* Low (same receptor-state consolidation risk as aripiprazole). *Rechallenge:* At lower dose with slow titration. Rotigotine patch preferred for smoother PK.

=== Butyrate / Tributyrin

*Appears in:* @sec:vagal-cascade R1, cross-reference matrix Group B.
#strong[HD] Substrate-repletion — SCFA supporting gut barrier integrity; repletes if microbiome production inadequate.


#finding(claim: [Enteric-chromaffin-vagal pathway functional], explanation: [Enteric-chromaffin-vagal pathway functional — gut dysbiosis → low butyrate was the vagal lesion. Improvement confirms gut-brain axis is intact and butyrate is the missing signal.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Enterochromaffin cells damaged (Long COVID pattern)], explanation: [Enterochromaffin cells damaged (Long COVID pattern); or the lesion is efferent (DMV), not afferent. If butyrate fails but pyridostigmine works → efferent lesion.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — GI tolerability is the main signal. No GI benefit → CNS/systemic mast cells or efferent DMV lesion dominate (Pattern 5).

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Butyrate is a gut metabolite already produced endogenously. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable.

=== Caffeine

*Appears in:* Cross-reference matrix.
#strong[HD] Symptomatic — adenosine antagonist; transient alertness — does not restore ATP production or address fatigue cause.


#finding(claim: [Catecholamine release intact], explanation: [Catecholamine release intact — presynaptic pool not exhausted. Adenosine A2A antagonism confirms adenosine-mediated fatigue is rate-limiting for alertness.], certainty: [Low], level: [Partial root cause])

#finding(claim: [CNS sympathetic activation failure (CNS NE deficiency)], explanation: [CNS sympathetic activation failure (CNS NE deficiency). No tachycardia → central sympathetic failure — the presynaptic NE pool cannot be released. No alertness → A2A receptors desensitized from chronic adenosine elevation (Pattern 5).], certainty: [Low], level: [Partial root cause])

#finding(claim: [No tachycardia at 200+ mg], explanation: [No tachycardia at 200+ mg → central sympathetic failure (Pattern 5). No alertness despite tachycardia → postsynaptic noradrenergic lesion (α2A desensitization). Jitteriness/anxiety at low dose → supersensitive adrenergic system (Pattern 1).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (at very high doses, caffeine mobilizes intracellular calcium → sustained excitation → metabolic drain in energy-depleted neurons), B (metabolic cost of sustained sympathetic activation — modest). *Protracted risk:* Very Low. *Permanent risk:* Very Low. Caffeine's half-life is 3--7h; effects resolve with drug clearance. *Rechallenge:* Acceptable within the Mechanism A/B limits above — in an energy-depleted patient the metabolic drain and sympathetic cost ARE the mechanism, so worsening is dose-related, not new diagnostic information. The diagnostic information (central vs peripheral sympathetic failure) is obtained at no permanent risk.

=== Canakinumab

*Appears in:* Cross-reference matrix Group A, @sec:innate-immune-hyperactivation-cascade U2.
Corrective — blocks IL-1β specifically, interrupting autoinflammatory amplification; does not address IL-1β source


#finding(claim: [IL-1β specifically rate-limiting for the inflammatory sickness-behavior phenotype], explanation: [IL-1β specifically rate-limiting for the inflammatory sickness-behavior phenotype. Canakinumab neutralizes IL-1β without affecting IL-1α — improvement confirms IL-1β (not IL-1α) is the dominant cytokine. More specific probe than anakinra (which blocks both).], certainty: [Low], level: [Partial root cause])

#finding(claim: [IL-1β not rate-limiting], explanation: [IL-1β not rate-limiting. If canakinumab fails but anakinra works → IL-1α is the dominant IL-1 driver (or dual blockade is required). If canakinumab fails but colchicine works → the NLRP3 inflammasome is rate-limiting but IL-18 or pyroptosis (not IL-1β) is the dominant downstream effector.], certainty: [Low], level: [Partial root cause])

#strong[SE] Infection on canakinumab → IL-1β host defense was load-bearing — same principle as anakinra but narrower (IL-1β-specific immunosuppression). The infection rate relative to anakinra informs whether IL-1α is load-bearing for host defense.

#strong[W] *Mechanism:* D (IL-1β blockade → immunosuppression). The clinical trial data (CANTOS) show modest infection increase but significant cardiovascular benefit — the risk-benefit in ME/CFS is unknown. *Protracted risk:* Low. *Permanent risk:* Very Low. *Rechallenge:* Only with response confirmation and infection surveillance. Long half-life (approximately 26 days) means effects persist for weeks after last dose — advantage for sustained effect, disadvantage if adverse event.

=== CBD (Cannabidiol)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — multi-target cannabinoid system modulator reducing inflammation/anxiety.


#finding(claim: [Endocannabinoid deficiency or TRPV1-driven pathology rate-limiting], explanation: [Endocannabinoid deficiency or TRPV1-driven pathology rate-limiting. CBD is multi-target: 5-HT1A agonist (anxiolytic), TRPV1 desensitizer (pain), PPARγ activator (anti-inflammatory), adenosine reuptake inhibitor (neuroprotective). Multi-domain improvement confirms multi-target convergence.], certainty: [Low], level: [Partial root cause])

#finding(claim: [None of CBD's targets rate-limiting], explanation: [None of CBD's targets rate-limiting. If CBD fails but LDN works → the pathology is TLR4-dependent, not endocannabinoid/TRPV1. If CBD fails but THC-containing products work → CB1 receptor is the dominant cannabinoid target.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Fatigue worsening at low dose], explanation: [Fatigue worsening at low dose → 5-HT1A agonism dominant — serotonergic activation overshoots, producing sedative effects indistinguishable from PEM (Pattern 4). Anxiety at low dose → paradoxical 5-HT1A activation — the serotonergic system is in a fragile state (Pattern 2). CYP450 drug interactions → CBD inhibits CYP3A4 and CYP2C19 — reduces clearance of many ME/CFS medications.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — anxiety from 5-HT1A activation in a fragile serotonergic system). *Protracted risk:* Very Low. *Permanent risk:* Very Low. CBD does not cause structural damage. *Rechallenge:* Yes, at lower dose. If fatigue worsening: the serotonergic component was dominant — diagnostic; use non-serotonergic alternatives. If anxiety: the paradoxical reactor phenotype for 5-HT1A is identified — avoid serotonergic agents.

=== CBT (Cognitive-Behavioral Therapy)

*Appears in:* Cross-reference matrix.
#strong[HD] Symptomatic — modulates illness perception and coping; does not correct pathophysiology (NICE 2021) — harmful if GET-based.


#finding(claim: [Coping deficit rate-limiting for quality of life], explanation: [Coping deficit rate-limiting for quality of life — CBT improves illness management. Does NOT address core pathophysiology. Positive response identifies the patient has reserve to engage in therapy without triggering PEM.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Coping is not the bottleneck], explanation: [Coping is not the bottleneck; or cognitive demand of therapy exceeds energy envelope. If CBT fails because sessions trigger PEM → the patient's cognitive exertion ceiling is below the therapy demand — confirms severe cognitive PEM threshold (Pattern 5).], certainty: [Low], level: [Partial root cause])

#finding(claim: [PEM triggered by therapy sessions], explanation: [PEM triggered by therapy sessions → cognitive exertion is rate-limiting — confirms the patient's cognitive energy envelope is extremely narrow. This is a diagnostic output, not a failure of the patient.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (cognitive exertion → PEM if sessions exceed energy envelope), H (PMC — if therapist attributes symptoms to "deconditioning" or "fear-avoidance" → patient ignores PEM warnings → PEM spiral). *Protracted risk:* Low. *Permanent risk:* Very Low (PEM from sessions is reversible if caught early). *Rechallenge:* Only if sessions did not trigger PEM and the therapist understands ME/CFS pathophysiology. Never if therapist promotes GET-based models — this is iatrogenic harm. CBT has no role in treating core ME/CFS pathology (NICE 2021).

=== Celecoxib / Etoricoxib

*Appears in:* @sec:trpv1-cascade B2, cross-reference matrix.
#strong[HD] Threshold-modulatory — selective COX-2 inhibition; anti-inflammatory with cardiovascular risk.


#finding(claim: [COX-2-driven inflammation rate-limiting for pain], explanation: [COX-2-driven inflammation rate-limiting for pain. Selective COX-2 inhibition avoids COX-1-mediated mast cell destabilization (safer than aspirin in MCAS).], certainty: [Low], level: [Partial root cause])

#finding(claim: [COX-2 not rate-limiting], explanation: [COX-2 not rate-limiting — inflammation is COX-1, complement, mast-cell, or non-inflammatory.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Fatigue worsening at celecoxib 100 mg BID (etoricoxib doses are 60/90/120 mg once daily)], explanation: [Fatigue worsening at 100 mg BID → COX-2-derived PGE2 was maintaining perfusion, mitochondrial function, or HPA axis integrity (Pattern 4). Distinguish: if aspirin also causes fatigue → prostaglandin pathway is load-bearing; if aspirin tolerated but celecoxib causes fatigue → COX-2-specific PGE2 was protective.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* G (cumulative COX-2 inhibition → impaired PGE2-mediated tissue repair and HPA axis support), J (COX-2-derived PGE2 tonically supports HPA axis → chronic COX-2 inhibition → gradual HPA desuppression). *Protracted risk:* Low. *Permanent risk:* Very Low. Cardiovascular risk from COX-2 inhibitors (thrombotic) is the population-level concern but not specific to ME/CFS worsening mechanism. Five screens gate this entry. Provenance: the label documents are not in this book's bibliography — the label-anchored screens below are the book's reading of them, and the prioritizations, population notes, and availability facts interleaved here are the book's own clinical reading. (1) *Sulfonamide:* celecoxib's label contraindicates allergic-type reactions to sulfonamides; the cross-reactivity literature shows no demonstrated antimicrobial↔non-antimicrobial cross-reactivity, so ask the reaction's kind — a non-allergic TMP-SMX intolerance (GI upset, photosensitivity, non-immune rash) is not the contraindication; a documented allergic-type reaction to any sulfonamide, TMP-SMX included, is. (2) *Aspirin/NSAID reaction history:* the label contraindicates asthma, urticaria, or other allergic-type reactions after aspirin or other NSAIDs (aspirin-exacerbated respiratory disease is the relevant form) — the screen that matters most on this book's rechallenge path, because the patients the aspirin entry routes here have just worsened on an NSAID, and a bronchospasm-dominant worsening is phenotypically inseparable from aspirin sensitivity by history; ask for the reaction's character before offering celecoxib. (3) *GI/renal/hepatic:* active peptic ulceration or GI bleeding (celecoxib carries the class GI warning; the Mechanism-G note above is cumulative GI mucosal damage), severe hepatic impairment, and etoricoxib at CrCl below 30 mL/min. (4) *Cardiovascular:* COX-2 thrombotic risk is a screen here, not narrative — ask about prior MI, stroke, or uncontrolled hypertension before a COX-2 trial. (5) *Blood pressure:* etoricoxib's SmPC contraindicates persistently uncontrolled BP above 140/90 mmHg and requires control before starting — the check that comes first in this book's POTS/dysautonomia population, where midodrine and fludrocortisone make supine hypertension the routine finding — and celecoxib is not BP-neutral either (class effect; celecoxib's label: BP at initiation and throughout therapy; etoricoxib's SmPC: within 2 weeks of initiation, then periodically). Etoricoxib is also not FDA-approved in the US — availability limits it for many readers. *Rechallenge:* Yes, with monitoring — after the sulfonamide-allergy screen (celecoxib) and with the COX-2 class BP caution in force (both agents). If aspirin worsens MCAS but celecoxib is tolerated → a COX-1-derived prostaglandin (presumed PGD2) was mast-cell protective (consistent-with, per the section reading rule; COX-1 products include TXA2 and PGE2 as well, so the specific identity is an inference). If both worsen → avoid all NSAIDs.

=== Cervical Collar

*Appears in:* @sec:cci-cascade O1, cross-reference matrix.
Corrective — mechanical stabilization of craniocervical junction; if CCI is the lesion, directly addresses structural instability — diagnostic probe


#finding(claim: [CCI present and rate-limiting], explanation: [CCI present and rate-limiting. If collar resolves dizziness but not POTS → non-cervical POTS mechanism. Complete resolution of brain fog and orthostatic symptoms → CCI is the dominant lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [CCI absent or not rate-limiting], explanation: [CCI absent or not rate-limiting. If collar resolves nothing → non-mechanical etiology.], certainty: [Low], level: [Partial root cause])

#strong[SE] None — mechanical device without pharmacologic side effects. Skin irritation at most.

#strong[W] *Mechanism:* None. A cervical collar is a passive mechanical support. No pharmacodynamic, metabolic, immune, or endocrine mechanism applies. *Protracted risk:* Very Low (muscle deconditioning from prolonged collar use — reversible with PT). *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. If collar is diagnostic-positive, proceed to upright MRI with flexion/extension for surgical evaluation.

=== Cilostazol

*Appears in:* Cross-reference matrix Group B.
#strong[HD] Threshold-modulatory — PDE3 inhibitor improving microvascular perfusion; addresses perfusion deficit without correcting the cause.


#finding(claim: [PDE3-mediated microvascular pathology rate-limiting], explanation: [PDE3-mediated microvascular pathology rate-limiting. Cilostazol increases cAMP in platelets and vascular smooth muscle → vasodilation + antiplatelet effects → improved microvascular perfusion. Confirms the combined platelet-endothelial lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Microvascular pathology not PDE3-mediated], explanation: [Microvascular pathology not PDE3-mediated. If cilostazol fails but pentoxifylline works → the perfusion deficit is RBC deformability-mediated, not cAMP/platelet-mediated. If cilostazol fails but L-type CCB works → the vascular lesion is Ca²⁺-channel-mediated, not cAMP-mediated.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Tachycardia ceiling], explanation: [Tachycardia ceiling → PDE3 inhibition in cardiac myocytes increases HR — confirms cardiac PDE3 engagement. If the HR increase triggers PEM → the perfusion benefit of vasodilation is outweighed by the metabolic cost of tachycardia (Pattern 4). Headache → PDE3-mediated cerebral vasodilation — confirms drug engagement.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (tachycardia → increased metabolic cost → PEM if benefit doesn't exceed HR burden). PDE3 inhibition is reversible with drug clearance. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, at lower dose. If tachycardia ceiling: the patient's metabolic compensation for increased HR is insufficient — diagnostic done; use pentoxifylline (no HR effect) or L-arginine. The tachycardia identifies the PDE3-cardiac isoform sensitivity.

=== Citrulline

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Substrate-repletion — arginine precursor with better bioavailability; supports NO synthesis.


#finding(claim: [Arginine-depletion-driven NO deficiency rate-limiting], explanation: [Arginine-depletion-driven NO deficiency rate-limiting. Citrulline bypasses hepatic arginase → sustained arginine elevation → sustained NO production. If citrulline works but arginine doesn't → first-pass arginase was degrading arginine in the liver; citrulline bypass confirms the NO pathway is intact downstream.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NO pathway not substrate-limited], explanation: [NO pathway not substrate-limited. If citrulline fails despite confirmed arginine elevation → eNOS is dysfunctional (uncoupled) or the NO receptor (sGC) is desensitized.], certainty: [Low], level: [Partial root cause])

#strong[SE] GI tolerance better than arginine → confirms arginine GI intolerance was osmotic, not NO-mediated — the patient can tolerate NO precursor therapy if the right precursor is used. This is a therapeutic advantage, not a diagnostic signal.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Citrulline is a non-proteinogenic amino acid; excess is excreted renally. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Citrulline is the preferred NO-donor probe over arginine — avoids first-pass metabolism, GI side effects, and herpesvirus arginine feeding. The citrulline-to-arginine conversion tests renal argininosuccinate synthetase function.

=== Clonazepam

*Appears in:* Cross-reference matrix, sleep cascade sections (GABA-A modulation, myoclonus/sensory hypersensitivity).
#strong[HD] Symptomatic — GABA-A potentiation (long half-life); suppresses symptoms without addressing cause — high PMC/withdrawal risk.


#finding(claim: [GABA-A-mediated sensory hypersensitivity or myoclonus rate-limiting], explanation: [GABA-A-mediated sensory hypersensitivity or myoclonus rate-limiting. Clonazepam's additional serotonergic effects may benefit where other benzodiazepines do not. High potency + long half-life provides sustained GABA-A potentiation.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GABA-A not rate-limiting], explanation: [GABA-A not rate-limiting; or the specific GABA-A subtype (non-α1) is the lesion. If clonazepam works but zolpidem (α1-selective) doesn't → the lesion is at α2/α3/α5 GABA-A subtypes — non-sleep GABA-A functions (anxiolysis, muscle relaxation, sensory gating) are the dominant pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Paradoxical excitation], explanation: [Paradoxical excitation → GABAergic inversion (NKCC1/KCC2 chloride gradient reversal, Pattern 2) — same principle as all benzodiazepines. Tolerance development within 4--8 weeks → receptor internalization from sustained GABA-A activation — the most rapid tolerance among benzodiazepines (Pattern 4). Severe withdrawal within 24h of missed dose → high potency + long half-life creates profound dependence — the GABA-A system has compensated dramatically during chronic use.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal-PEM convergence — clonazepam withdrawal is among the most severe: protracted anxiety, insomnia, dysautonomia, sensory hypersensitivity lasting months) + C (paradoxical excitation from chloride gradient inversion). *Protracted risk:* Moderate. *Permanent risk:* Low. The high potency creates a deeper dependence — clonazepam is the most dependence-producing benzodiazepine. *Rechallenge:* Only with 12--18 month taper planned from day 1. A patient on clonazepam 0.5 mg nightly should taper by 0.0625 mg every 8--12 weeks. For diagnostic use only: the information gained (GABA-A subtype localization) must be weighed against the withdrawal burden. Lorazepam or diazepam preferred for purely diagnostic probes.

=== Clonidine

*Appears in:* @sec:brainstem-cascade, cross-reference matrix.
#strong[HD] Threshold-modulatory — central α2 agonism reduces sympathetic outflow; suppresses compensatory drive without addressing why it is elevated.


#finding(claim: [Central sympathetic overactivation is rate-limiting], explanation: [Central sympathetic overactivation is rate-limiting. Brainstem baroreflex reset or GPCR AAb at area postrema → central α2 agonism reduces sympathetic outflow.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Central sympathetic drive is NOT load-bearing], explanation: [Central sympathetic drive is NOT load-bearing; α2 autoreceptors desensitized (hyperadrenergic POTS). If clonidine drops BP without symptom improvement → central α2 agonism is lowering an already-deficient sympathetic drive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [BP crash at 0.05 mg], explanation: [BP crash at 0.05 mg → zero sympathetic reserve — supine NE critically low, orthostatic BP completely sympathetically dependent (Pattern 1). No BP change at 0.1 mg → α2 receptors desensitized — hyperadrenergic POTS subtype confirmed (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (if BP crash → cerebral hypoperfusion → PEM from ischemic stress), C (paradoxical — in patients with already-low sympathetic reserve, clonidine suppresses the remaining drive → cardiovascular collapse). *Protracted risk:* Low. *Permanent risk:* Very Low (effects reverse with drug clearance, half-life 12--16h). *Rechallenge:* At 0.025 mg (quarter tablet) if initial BP crash was mild and recovered fully. Never if BP crash was severe or accompanied by syncope.

=== Clopidogrel

*Appears in:* Cross-reference matrix Group A.
Corrective — P2Y12 inhibitor reducing platelet aggregation — research-stage for microthrombi


#finding(claim: [P2Y12-mediated platelet activation rate-limiting for microclot pathology], explanation: [P2Y12-mediated platelet activation rate-limiting for microclot pathology. P2Y12 blockade reduces ADP-induced platelet aggregation — improvement confirms platelet-driven microthrombus formation is the dominant microvascular lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Platelet activation not P2Y12-mediated], explanation: [Platelet activation not P2Y12-mediated — thrombin or collagen-driven. If clopidogrel fails but apixaban works → the coagulation cascade (fibrin formation) is dominant, not platelet aggregation. If clopidogrel fails but aspirin works → COX-1/TXA2 pathway is the dominant platelet activation route.], certainty: [Low], level: [Partial root cause])

#strong[SE] Bleeding at standard dose → hemostatic reserve minimal — same diagnostic principle as apixaban. CYP2C19 poor metabolizer → clopidogrel is a prodrug — zero antiplatelet effect confirms CYP2C19 genotype is the bottleneck (Pattern K). Bruising without clinical bleeding → platelet inhibition confirmed — the drug is working.

#strong[W] *Mechanism:* A (antiplatelet effect → bleeding risk). *Protracted risk:* Low. *Permanent risk:* Very Low (unless intracranial or GI hemorrhage). *Rechallenge:* Yes, with monitoring. If zero antiplatelet effect: CYP2C19 poor metabolizer confirmed — use ticagrelor (non-prodrug) or aspirin as alternative. The CYP2C19 null response is diagnostic information about the patient's pharmacogenetics.

=== Coenzyme Q10 (CoQ10)

*Appears in:* @sec:wasf3-cascade D2, cross-reference matrix.
#strong[HD] Substrate-repletion — repletes CoQ10 consumed by oxidative stress; supports Complex III — does not correct the ROS source.


#finding(claim: [ETC inefficiency is functional (cofactor-compensable)], explanation: [ETC inefficiency is functional (cofactor-compensable). CoQ10 flooding restoring electron flux through Complex III is *consistent with* the supercomplex disruption being reversible rather than structural — it does not confirm it: no clean discriminator exists between a cofactor-compensable and a structural lesion, and the mapping cannot exclude the lesion it diagnoses (ch25 sec-02 subsec-01 subsubsec-03:8). Non-response likewise does not exclude mitochondrial dysfunction.], certainty: [Low], level: [Partial root cause])

#finding(claim: [SC disruption severe], explanation: [SC disruption severe — cofactor flooding inadequate. Lesion is structural (Complex III protein loss) or downstream.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Worsening of fatigue/energy], explanation: [Worsening of fatigue/energy → Complex III block — added electrons from CoQ10 overload produce ROS rather than ATP (Pattern 5). Combined with carnitine worsening → lipid peroxide production from FAO overload meeting ETC block.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Paradoxical worsening (Pattern 5) identifies Complex III bottleneck — diagnostic, not harmful. CoQ10 is an endogenous cofactor. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable after the warfarin screen — CoQ10 interacts with warfarin (INR monitoring, ch31:482, @Zhou2005CoQ10Warfarin), so a warfarin patient does not rechallenge unsupervised. For everyone else, worsening is consistent with a Complex III bottleneck (section reading rule) and self-limited.

=== Colchicine

*Appears in:* Cross-reference matrix Group A, @sec:innate-immune-hyperactivation-cascade U2.
Corrective — microtubule inhibitor with NLRP3 inflammasome suppression; anti-inflammatory with narrow therapeutic window


#finding(claim: [NLRP3 inflammasome-driven pathology rate-limiting], explanation: [NLRP3 inflammasome-driven pathology rate-limiting. Colchicine blocks microtubule polymerization → prevents NLRP3 inflammasome assembly + inhibits neutrophil chemotaxis. Improvement confirms the inflammasome is the dominant inflammatory driver.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NLRP3 not rate-limiting for inflammation], explanation: [NLRP3 not rate-limiting for inflammation. If colchicine fails but anakinra works → IL-1 is rate-limiting but NLRP3 is not the dominant source (other inflammasomes or non-inflammasome IL-1). If colchicine fails but prednisone works → inflammation is steroid-responsive, not inflammasome-driven.], certainty: [Low], level: [Partial root cause])

#strong[SE] GI toxicity (diarrhea) at subtherapeutic dose → microtubule-dependent enterocyte turnover is colchicine-sensitive — the drug's therapeutic window is too narrow; the GI ceiling prevents anti-inflammatory dosing (Pattern 4). Diarrhea IS diagnostic: the patient's enterocyte microtubule dynamics are highly colchicine-sensitive — the GI lesion may itself be microtubule-related. Neuromyopathy with prolonged use → cumulative microtubule toxicity — pre-existing SFN makes this patient vulnerable to microtubule toxins.

#strong[W] *Mechanism:* A (cumulative microtubule toxicity → neuromyopathy — can be permanent if unrecognized, especially in patients with pre-existing SFN) + G (cumulative dose-dependent — narrow therapeutic index). *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate. Colchicine-induced neuromyopathy can be permanent in patients with pre-existing IENFD reduction. *Rechallenge:* Only if GI ceiling was not reached and anti-inflammatory benefit confirmed. CK monitoring mandatory. If GI ceiling prevents therapeutic dose: NLRP3 inflammasome present but inaccessible via colchicine — use anakinra or canakinumab to target IL-1 downstream.

=== Cordyceps

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — fungal supplement with adenosine-like compounds — variable evidence.


#finding(claim: [Mitochondrial or immune dysfunction rate-limiting], explanation: [Mitochondrial or immune dysfunction rate-limiting. Cordyceps (cordycepin + polysaccharides) enhances mitochondrial function and modulates immunity — improvement confirms the mitochondrial-immune axis is accessible to adaptogenic support.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Mitochondrial/immune axis not cordyceps-responsive], explanation: [Mitochondrial/immune axis not cordyceps-responsive. Low-potency nutraceutical — null non-informative.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated at standard doses. No specific diagnostic side effects. Null non-informative given variable potency and standardization.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Medicinal mushroom supplement. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Cordyceps militaris (cultivated, standardized to cordycepin) preferred over C. sinensis (wild, inconsistent). The null is always possible from poor-quality product — source quality is a confound.

=== Corticosteroids (Prednisone, Methylprednisolone, Hydrocortisone)

*Appears in:* Cross-reference matrix, @sec:hpa-axis, @sec:innate-immune-hyperactivation-cascade U1.
#strong[HD] Threshold-modulatory — suppresses inflammation broadly via glucocorticoid receptor; does not address inflammatory driver — HPA suppression risk.


#finding(claim: [Inflammation is rate-limiting (does NOT identify source)], explanation: [Inflammation is rate-limiting (does NOT identify source). Broad anti-inflammatory effect confirms inflammatory component is present and steroid-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Steroid-resistant inflammation], explanation: [Steroid-resistant inflammation — inflammasome, complement, or mast-cell-driven. If inflammation improves with colchicine but not prednisone → inflammasome-driven. No improvement + no crash on taper → steroid-resistant but HPA axis intact.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Crash on taper → HPA axis fragile], explanation: [Crash on taper → HPA axis fragile — confirmed by morning cortisol/ACTH stimulation test (Pattern 5). Improvement during treatment + crash on taper → steroid-responsive inflammation but HPA axis was load-bearing and now suppressed. No improvement + crash on taper → HPA axis was already near-failure; steroids pushed it over the edge.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* J (HPA axis suppression → adrenal zona fasciculata atrophy → prolonged hypocortisolism) + E (corticosteroid withdrawal syndrome indistinguishable from severe ME/CFS crash — fatigue, myalgia, orthostatic intolerance, mood collapse). The two mechanisms converge: HPA axis suppression (J) produces withdrawal (E) that triggers PEM (B). *Protracted risk:* Moderate--High. *Permanent risk:* Low--Moderate. Prolonged HPA suppression → adrenal atrophy → permanent iatrogenic adrenal insufficiency if atrophy is severe. *Rechallenge:* Short courses only (≤5 days); taper over weeks, not days (decrease by 5--10 mg every 3--5 days for prednisone). If permanent worsening confirmed by low morning cortisol + blunted ACTH stimulation: treat with physiologic hydrocortisone replacement (15--25 mg/day divided doses). List corticosteroids as relative contraindication — life-threatening indications only.

=== CPAP

*Appears in:* Cross-reference matrix.
Corrective — restores airway patency in OSA; if OSA confounds sleep quality, directly addresses mechanical obstruction


#finding(claim: [Obstructive sleep apnea rate-limiting for sleep quality], explanation: [Obstructive sleep apnea rate-limiting for sleep quality — CPAP restores airway patency. If CPAP resolves unrefreshing sleep → OSA was the dominant sleep pathology, not ME/CFS-specific sleep dysfunction.], certainty: [Low], level: [Partial root cause])

#finding(claim: [OSA absent or not rate-limiting], explanation: [OSA absent or not rate-limiting. If CPAP normalizes AHI but unrefreshing sleep persists → sleep pathology is intrinsic to ME/CFS (alpha-delta intrusion, reduced SWS, glymphatic impairment), not OSA-related.], certainty: [Low], level: [Partial root cause])

#strong[SE] No symptomatic improvement despite normalized AHI → ME/CFS sleep pathology confirmed. This is the key diagnostic output — CPAP serves as a probe to exclude OSA as the confounder. Mask intolerance → standard CPAP compliance issue; not ME/CFS-specific.

#strong[W] *Mechanism:* None. CPAP is a pneumatic device without pharmacologic effects. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. CPAP should be used whenever OSA is diagnosed in an ME/CFS patient — OSA is a treatable confounder. The null (normal AHI without symptom resolution) confirms ME/CFS-specific sleep pathology.

=== Creatine

*Appears in:* @sec:wasf3-cascade D3, cross-reference matrix.
#strong[HD] Substrate-repletion — supplies creatine for ATP buffering via phosphocreatine system.


#finding(claim: [ATP pool insufficient], explanation: [ATP pool insufficient — consistent with reduced steady-state ATP production. Creatine phosphate buffering capacity is rate-limiting for high-demand activities.], certainty: [Low], level: [Partial root cause])

#finding(claim: [ATP buffering not rate-limiting], explanation: [ATP buffering not rate-limiting. Muscle creatine stores may already be saturated or the lesion is in ATP production (not buffering).], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated. GI bloating at loading doses → reduce to maintenance dose (3--5 g/day).

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Creatine is an endogenous metabolite. *Protracted risk:* Very Low. *Permanent risk:* Very Low. See Mitochondrial Supplements group entry for combined analysis. *Rechallenge:* Acceptable after the renal-readout note — creatine raises serum creatinine and confounds renal monitoring for weeks after stopping (cystatin C is the unaffected marker, ch31:493); not a contraindication, but time the rechallenge so a renal panel is not due.

=== Cromolyn Sodium

*Appears in:* @sec:piezo2-cascade C2, cross-reference matrix.
#strong[HD] Threshold-modulatory — stabilizes mast cells preventing degranulation; does not address what activates mast cells.


#finding(claim: [Gut mast cell degranulation rate-limiting for GI symptoms], explanation: [Gut mast cell degranulation rate-limiting for GI symptoms. Stabilization is consistent with MCAS with an enteric-dominant phenotype (section reading rule).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Gut mast cells not dominant MCAS source], explanation: [Gut mast cells not dominant MCAS source. CNS or systemic mast cells dominate.], certainty: [Low], level: [Partial root cause])

#strong[SE] No GI benefit → systemic MCAS (CNS, vascular, or cutaneous mast cells are the dominant source (Pattern 5)). The null is informative: directs treatment toward systemic mast-cell stabilizers (ketotifen, oral montelukast).

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Cromolyn is minimally absorbed — acts topically on gut mast cells. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable.

=== Curcumin

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — NF-κB inhibitor + antioxidant; reduces inflammatory signaling — limited bioavailability.


#finding(claim: [NF-κB-driven inflammation rate-limiting], explanation: [NF-κB-driven inflammation rate-limiting. Curcumin's pleiotropic anti-inflammatory effects (NF-κB inhibition, COX/LOX inhibition, Nrf2 activation) confirm the NF-κB-inflammatory axis is dominant and curcumin-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NF-κB or COX/LOX not rate-limiting], explanation: [NF-κB or COX/LOX not rate-limiting. If curcumin fails but celecoxib works → COX-2 inflammation is dominant but curcumin's COX inhibition is too weak — confirms the lesion but requires pharmaceutical potency.], certainty: [Low], level: [Partial root cause])

#strong[SE] No response despite confirmed bioavailable formulation → null non-informative or the lesion is curcumin-resistant. With bioavailable curcumin (Meriva, Longvida, Theracurmin): null response means NF-κB is not the bottleneck. GI intolerance → standard curcumin GI sensitivity — switching to a more bioavailable formulation may resolve.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Polyphenol supplement. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Only bioavailable formulations should be used for diagnostic probing — non-bioavailable curcumin (standard turmeric powder) produces false negatives. If standard curcumin fails: trial Meriva or Longvida to exclude bioavailability confound before concluding the inflammatory pathway is curcumin-resistant.

=== Cyclobenzaprine

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — 5-HT2 receptor antagonist + central muscle relaxant; modulates 5-HT2-mediated muscle tension.


#finding(claim: [5-HT2-mediated muscle hypertonia or central sensitization rate-limiting for pain and sleep], explanation: [5-HT2-mediated muscle hypertonia or central sensitization rate-limiting for pain and sleep. 5-HT2 antagonism + tricyclic-adjacent structure provides dual muscle relaxant and serotonergic effects.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Muscle symptoms not 5-HT2-mediated], explanation: [Muscle symptoms not 5-HT2-mediated. If cyclobenzaprine fails but baclofen works → the lesion is GABA-B-mediated spinal spasticity, not 5-HT2-driven. If cyclobenzaprine fails but tizanidine works → α2-mediated spinal spasticity, not 5-HT2.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Next-day sedation at 5 mg], explanation: [Next-day sedation at 5 mg → H1 + 5-HT2 supersensitivity — serotonin and histamine tone are load-bearing for wakefulness (Pattern 1). Anticholinergic symptoms (dry mouth, constipation) at low dose → M1 supersensitivity — confirms the tricyclic-adjacent anticholinergic component is dominant (Pattern 3). No sedation + no muscle relaxation at 10 mg → 5-HT2 desensitized — chronic central sensitization has desensitized serotonin receptors (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal after chronic use — serotonergic rebound, sleep deterioration), H (PMC — sedation masks PEM warning, enabling overexertion). *Protracted risk:* Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, at lower dose (2.5 mg). If next-day sedation: 5 mg is above the therapeutic ceiling for this patient — the receptor supersensitivity is the dose-limiting factor. The sedation threshold localizes the serotonin/histamine arousal reserve.

=== Cyclophosphamide

*Appears in:* Cross-reference matrix Group A.
Corrective — broad immunosuppression depleting B and T cells; high toxicity limits use to severe refractory cases


#finding(claim: [B-cell- and T-cell-driven autoimmunity rate-limiting], explanation: [B-cell- and T-cell-driven autoimmunity rate-limiting — severe, proliferative autoimmune disease confirmed. Cyclophosphamide's alkylating action depletes proliferating lymphocytes — improvement confirms autoimmune pathology is severe enough to justify the toxicity.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Autoimmunity not cyclophosphamide-responsive], explanation: [Autoimmunity not cyclophosphamide-responsive; or the AAb source is non-proliferating (long-lived plasma cells). If cyclophosphamide fails but daratumumab works → plasma-cell-driven — cyclophosphamide cannot deplete quiescent plasma cells.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Hemorrhagic cystitis], explanation: [Hemorrhagic cystitis → acrolein metabolite toxicity — the bladder is the canary for alkylating toxicity (Pattern A). Bone marrow suppression at subtherapeutic dose → HSC pool exhausted — same principle as valganciclovir but via alkylation rather than viral targeting. Infertility → germ cell alkylation — confirms cumulative toxicity at the gonadal stem-cell level.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (alkylating toxicity — direct DNA damage in hematopoietic stem cells, germ cells, and bladder epithelium → cumulative and potentially permanent), G (cumulative — each cycle depletes HSC and germ-cell pools; secondary malignancy risk (MDS/AML) increases with cumulative dose). *Protracted risk:* High. *Permanent risk:* High (infertility, bone marrow failure, secondary malignancy). The most toxic medication in this chapter — reserved for life-threatening autoimmune disease refractory to all other agents. *Rechallenge:* Only if prior response was transformative and no permanent toxicity occurred. Permanent toxicity (infertility, MDS) is irreversible — the decision to use at all is the critical one. Use MESNA for bladder protection; cryopreserve gametes before treatment if fertility matters.

=== Cyclosporine

*Appears in:* Cross-reference matrix Group B.
Corrective — calcineurin inhibitor suppressing T-cell activation; broad immunosuppression — nephrotoxicity risk


#finding(claim: [NFAT-mediated T-cell activation rate-limiting], explanation: [NFAT-mediated T-cell activation rate-limiting — confirms T-cell-driven autoimmunity. Cyclosporine blocks calcineurin → prevents NFAT dephosphorylation → blocks IL-2 transcription → T-cell suppression.], certainty: [Low], level: [Partial root cause])

#finding(claim: [T-cell-driven autoimmunity absent or calcineurin-independent], explanation: [T-cell-driven autoimmunity absent or calcineurin-independent. If cyclosporine fails but tacrolimus works → the specific calcineurin inhibitor matters (FKBP12 vs cyclophilin complex). If both fail → T-cell autoimmunity is not rate-limiting.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Hypertension at low dose], explanation: [Hypertension at low dose → calcineurin-mediated renal vasoconstriction — confirms the renal vasculature is calcineurin-sensitive (Pattern 4). Tremor → calcineurin-mediated cerebellar effect — CNS calcineurin engagement confirmed. Nephrotoxicity → cumulative calcineurin-mediated renal vasoconstriction + tubulointerstitial fibrosis.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (nephrotoxicity — cumulative calcineurin inhibition → renal vasoconstriction → ischemic injury → irreversible tubulointerstitial fibrosis), G (cumulative — each year of therapy incrementally reduces GFR). *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate. Nephrotoxicity is partially reversible early; irreversible fibrosis develops with prolonged use. *Rechallenge:* Only with documented T-cell autoimmunity, monthly renal function monitoring, and lowest effective trough level. If nephrotoxicity or hypertension: the renal calcineurin sensitivity is confirmed — dose reduction or tacrolimus switch. The T-cell-autoimmune confirmation must justify renal risk.

=== D-Ribose

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion — supplies ribose for de novo purine synthesis; bypasses impaired ATP regeneration.


#finding(claim: [Purine salvage pathway is rate-limiting for ATP regeneration], explanation: [Purine salvage pathway is rate-limiting for ATP regeneration. D-ribose bypasses the de novo purine synthesis bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [ATP regeneration not purine-limited], explanation: [ATP regeneration not purine-limited. Lesion is in ETC, PDH, or substrate availability — not purine synthesis.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Hypoglycemia → impaired gluconeogenesis], explanation: [Hypoglycemia → impaired gluconeogenesis — ribose may stimulate insulin release or compete with glucose metabolism (Pattern 4). GI symptoms at low doses → rapid absorption intolerance.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. D-ribose is a sugar molecule already present in every cell. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* NOT acceptable in diabetes mellitus, hypoglycaemia, or blood-sugar instability (@warn:d-ribose-diabetes) — for everyone else, acceptable, taken with meals; glucose meters misread ribose as falsely high (ch31:492).

=== Daratumumab (Anti-CD38)

*Appears in:* @sec:gpcr-cascade I1, cross-reference matrix Group B.
Corrective — depletes CD38+ long-lived plasma cells; targets the source rituximab spares — research-stage in ME/CFS


#finding(claim: [AAb from CD38+ long-lived plasma cells], explanation: [AAb from CD38+ long-lived plasma cells — works where rituximab (CD20) fails. Confirms plasma-cell-driven autoimmunity is rate-limiting. If rituximab transient response → daratumumab sustained response → plasma cells, not B cells, drive chronicity.], certainty: [Low], level: [Partial root cause])

#finding(claim: [AAb source not accessible to B-cell or plasma-cell depletion], explanation: [AAb source not accessible to B-cell or plasma-cell depletion — AAb from short-lived plasmablasts (rituximab-sensitive but not daratumumab-specific), CD38− cells, or non-immune AAb source.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Infusion reactions], explanation: [Infusion reactions → intact immune recognition and complement activation (Pattern 2). Neutropenia → marrow CD38+ myeloid precursors affected — hematopoietic reserve narrow (Pattern 4).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Viral dUTPase drives the TFH/LLPC axis daratumumab depletes], explanation: [Viral dUTPase drives the TFH/LLPC axis daratumumab depletes — EBV/HHV-6A dUTPases promote TFH differentiation, activin A and IL-21 secretion, and extrafollicular antibody responses in ME/CFS, plausibly generating the CD38+ long-lived plasma cells (LLPCs) that produce pathogenic autoantibodies @Cox2022dUTPaseMECFS. Provides the viral-trigger → cell-type bridge explaining why plasma-cell depletion (daratumumab) is mechanistically targeted where B-cell depletion (rituximab) failed: the relevant antibody source is the LLPC, not the cycling CD20+ pool.], certainty: [Medium], level: [Partial root cause])

#finding(claim: [Pre-existing NK-cell deficiency predicts daratumumab non-response], explanation: [Pre-existing NK-cell deficiency predicts daratumumab non-response — NK cells are an on-target CD38+ population depleted by daratumumab, and Long COVID studies show marked CD56+CD16+ NK depletion and reduced inflammatory capacity in post-viral fatigue @Ray2026nkLongCOVID. Consistent with the Fluge pilot observation that low baseline NK count predicted poor response @Fluge2025daratumumab. In NK-depleted patients the on-target immune loss is compounded and infection-risk is elevated during the immunosuppressed window.], certainty: [Medium], level: [Partial root cause])

#strong[W] *Mechanism:* A (CD38+ hematopoietic stem cell depletion → marrow suppression), B (infusion reaction → inflammatory flare → PEM), D (immune dysregulation from plasma-cell depletion → loss of protective antibodies → infection susceptibility). *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate. Marrow suppression and infection risk are reversible with time and supportive care, but severe infection during the immunosuppressed window can cause permanent decline through PEM. *Rechallenge:* Only with infection prophylaxis, immunoglobulin monitoring, and careful risk-benefit assessment. Reserved for severe, rituximab-refractory, AAb-confirmed cases.

=== DCA (Dichloroacetate)

*Appears in:* @sec:pdh-cascade E2, cross-reference matrix Group B.
Corrective — PDK inhibitor restoring PDH activity and pyruvate entry into TCA cycle; lowers blood lactate in congenital lactic acidosis @Stacpoole2006DCA — neurotoxicity risk at cumulative dose


#finding(claim: [PDH phosphorylation rate-limiting for metabolic block], explanation: [PDH phosphorylation rate-limiting for metabolic block. PDK inhibition → PDH activation → lactate reduction confirms PDH is the bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [PDH not rate-limiting], explanation: [PDH not rate-limiting. Metabolic block is downstream of PDH (ETC, TCA, substrate).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Neuropathy at low cumulative dose], explanation: [Neuropathy at low cumulative dose → pre-existing SFN vulnerability (Pattern 4). No lactate reduction at therapeutic dose → PDH not the bottleneck (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (direct cumulative axonal toxicity) + G (cumulative dose-dependent — above approximately 25--30 g lifetime dose, irreversible neuropathy risk increases substantially; ME/CFS patients with pre-existing IENFD reduction have lower threshold). *Protracted risk:* Moderate. *Permanent risk:* Moderate. DCA-induced neuropathy can be permanent — nerve regeneration machinery is already stressed in ME/CFS. *Rechallenge:* Only if no neuropathy develops, PDH is the last remaining hypothesis, and cumulative lifetime dose is monitored. Thiamine (which supports PDH without neurotoxicity) should be trialed first. If pre-existing IENFD reduction is documented, DCA is relatively contraindicated.

=== Devil's Claw (Harpagophytum procumbens)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — anti-inflammatory via COX-2 and iNOS inhibition — variable evidence.


#finding(claim: [COX/TNF-α-mediated inflammation rate-limiting], explanation: [COX/TNF-α-mediated inflammation rate-limiting. Herbal anti-inflammatory effect confirms inflammatory component is present and COX/TNF-α-dependent.], certainty: [Low], level: [Partial root cause])

#finding(claim: [COX/TNF-α not rate-limiting for pain], explanation: [COX/TNF-α not rate-limiting for pain. Inflammation is non-COX, non-TNF-α mediated.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — mild GI upset at high doses. Null is non-informative given low potency.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Herbal supplement with COX/TNF-α inhibition far weaker than pharmaceutical NSAIDs. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable.

=== DHEA (Dehydroepiandrosterone)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Substrate-repletion — neurosteroid/androgen precursor; repletes DHEA if adrenal synthesis deficient.


#finding(claim: [Neurosteroid or androgen deficiency rate-limiting], explanation: [Neurosteroid or androgen deficiency rate-limiting. DHEA supplementation restores GABAergic neurosteroid tone and/or androgen-dependent mitochondrial function.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Androgen/neurosteroid axis not rate-limiting.], explanation: [Androgen/neurosteroid axis not rate-limiting.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — androgenic side effects (acne, hirsutism) possible at supraphysiologic doses but not diagnostically informative in ME/CFS. Null is non-informative.

#strong[W] *Mechanism:* J (exogenous DHEA → suppression of endogenous adrenal DHEA production via feedback, though weaker than corticosteroid HPA suppression). If supraphysiologic dosing → possible HPA axis perturbation. *Protracted risk:* Very Low. *Permanent risk:* Very Low. Endogenous production recovers after discontinuation. *Rechallenge:* Yes, with physiologic monitoring (DHEA-S levels).

=== Diazepam

*Appears in:* Cross-reference matrix, muscle spasm / sleep cascade sections.
#strong[HD] Symptomatic — GABA-A potentiation (very long half-life); suppresses symptoms — high dependence risk.


#finding(claim: [GABA-A-mediated muscle spasm or anxiety rate-limiting], explanation: [GABA-A-mediated muscle spasm or anxiety rate-limiting. Diazepam's long half-life (20--100h including active metabolites) provides sustained GABA-A potentiation — useful for continuous symptom coverage.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GABA-A not rate-limiting], explanation: [GABA-A not rate-limiting. If diazepam works but zolpidem doesn't → the lesion is at non-α1 GABA-A subtypes (muscle relaxation, anxiolysis), not sleep-specific α1 GABA-A.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Accumulation with repeated dosing], explanation: [Accumulation with repeated dosing → active metabolite (nordiazepam) half-life up to 100h — next-day sedation is cumulative, not single-dose (Pattern 4). The accumulation pattern IS diagnostic: it maps the patient's hepatic metabolism rate. Paradoxical excitation → chloride gradient inversion (Pattern 2). Withdrawal sensitivity → same as all benzodiazepines but extended withdrawal duration due to long half-life.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal-PEM convergence — extended withdrawal duration from active metabolite accumulation), H (PMC — chronic muscle relaxation suppresses PEM warning signals from muscle tension). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. *Rechallenge:* Yes, with taper planned in advance over 6--12 months. Long half-life is both advantage (self-tapering, smoother withdrawal) and disadvantage (accumulation, extended withdrawal). For purely diagnostic use: lorazepam preferred (shorter half-life, no active metabolites). Never use diazepam for muscle spasm diagnosis if the patient has not been counseled about the 100h active metabolite half-life.
=== DMF (Dimethyl Fumarate)

*Appears in:* @sec:hif1a-ct-cascade, @sec:wasf3-cascade, cross-reference matrix Miscellaneous block (Phase 1–3; not Group B).
Corrective — Nrf2 activator + immunomodulator; activates endogenous anti-inflammatory programs via Keap1 modification


#finding(claim: [HIF-1α-driven pathology rate-limiting], explanation: [HIF-1α-driven pathology rate-limiting. Nrf2 activation reduces oxidative stress; improvement is consistent with HIF-1α → ROS → tissue damage as a dominant pathway. Two disclosures. (1) DMF acts through two independent arms (Nrf2→ROS and CBP/p300 competition), so the readout does not localize to one arm (subsubsec-02:8). (2) DMF is hydrolysed to fumarate, and fumarate inhibits prolyl hydroxylase and stabilises HIF-1α — the opposite direction to the one this probe is designed to test — so a positive response is not interpretable in the stated direction, and the probe cannot separate the two arms (subsubsec-02:8).], certainty: [Low], level: [Partial root cause])

#finding(claim: [HIF-1α not rate-limiting], explanation: [HIF-1α not rate-limiting — or Nrf2 activation insufficient to overcome HIF-1α-driven pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Severe flushing → mast cell hyper-reactivity], explanation: [Severe flushing → mast cell hyper-reactivity — DMF may trigger mast-cell prostaglandin (presumed PGD2) release. Flush prevented by aspirin → consistent with a COX-dependent prostaglandin-mediated MCAS readout (the prostaglandin is presumed PGD2; PGD2 vs PGI2 not separable by an aspirin-prevention test) (Pattern 3) (one soft observation; the section's own probe caveat at subsubsec-02:8 is calibrated to the same reading). The flush is the diagnostic signal.], certainty: [Low], level: [Partial root cause])

#strong[W] *Protracted risk:* Low (low probability, high-severity tail: PML — the reason monitoring is mandatory). *Permanent risk:* Very Low. *Rechallenge:* Yes, conditional on the aspirin screen below. *Mechanism:* A (direct pharmacodynamic toxicity: lymphopenia, liver-enzyme elevation — the monitoring drivers) + D (flush → mast-cell degranulation → potential mast-cell sensitization from repeated degranulation episodes — theoretical). The Nrf2 activation mechanism does not cause structural damage; the severity tail is PML, a protracted, potentially fatal event, which is why this rating is deliberately not "Very Low". *Monitoring:* DMF is a prescription drug requiring baseline CBC/LFT and regular lymphocyte monitoring (every 4 weeks — a book-chosen interval, tighter than the product label's periodic-counts convention; the book's own convention for other drugs is azathioprine weekly CBC (the compendium's azathioprine entry)), with hold/discontinue at persistent lymphocytes \<0.8 ×10⁹/L (a book-generated threshold, stricter than the product label's stated convention of counts below 0.5 ×10⁹/L persisting beyond 6 months; the label itself is not in this book's bibliography, so the comparator is recorded as the book's reading of it — see subsubsec-02:8). *Rechallenge detail:* aspirin pre-treatment for flush at the antiplatelet dose recorded for this use elsewhere (75--100 mg, ch25 sec-10 subsec-01:25), subject to the standard aspirin safety screen (NSAID-exacerbated respiratory disease, GI ulceration or bleeding, anticoagulation, platelet disorders, adolescents/Reye syndrome), and note: aspirin worsens MCAS symptoms in the prostaglandin-buffered subtype (ch25 sec-10 subsec-01:25 — NSAIDs are contraindicated in this MCAS subtype — and subsec-05 subsubsec-02:7), so aspirin pre-medication is itself a diagnostic probe, not just flush prevention. The aspirin prevention of DMF flush is consistent with prostaglandin-mediated MCAS (see subsubsec-02:8 caveat — soft observation, not confirmation).

=== Domperidone

*Appears in:* Cross-reference matrix, @subsec:gastroparesis, @oq:gastroparesis-enteric-icc-loss-mecfs (prokinetic response discriminates receptor-mediated from structural ICC/enteric-neuron loss).
#strong[HD] Threshold-modulatory — peripheral D2 antagonist; prokinetic — QT prolongation risk.


#finding(claim: [Peripheral D2-mediated gastroparesis rate-limiting], explanation: [Peripheral D2-mediated gastroparesis rate-limiting. Domperidone blocks D2 receptors in the GI tract (does not cross BBB) → improved gastric emptying confirms the gastroparesis is D2-mediated and the enteric D2 receptor population is intact.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Gastroparesis not D2-mediated], explanation: [Gastroparesis not D2-mediated — vagal efferent lesion, interstitial cells of Cajal dysfunction, or structural. If domperidone fails but erythromycin works → motilin receptor-mediated gastric emptying is intact; D2 was not the lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [QT prolongation at 30--40 mg/day], explanation: [QT prolongation at 30--40 mg/day → hERG channel sensitivity — confirms the cardiac potassium channel is domperidone-sensitive (Pattern 4). No prolactin elevation → D2 receptors in the pituitary are inaccessible (domperidone is peripheral) or pituitary D2 is desensitized — confirms peripherally-restricted action.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (QT prolongation → risk of torsades de pointes — potentially fatal if unrecognized). ECG monitoring at baseline and during treatment is mandatory. *Protracted risk:* Low. *Permanent risk:* Very Low (QT prolongation reverses with drug clearance). *Rechallenge:* Yes, with ECG monitoring and K⁺/Mg²⁺ supplementation. Avoid concurrent QT-prolonging medications (fluoroquinolones, macrolides, many antipsychotics). If QT prolongation at standard dose: GI D2 receptors are more sensitive than anticipated; reduce dose or switch to metoclopramide (with extrapyramidal monitoring).

=== Donepezil

*Appears in:* @sec:microglial-cascade Step K2d, cross-reference matrix.
#strong[HD] Threshold-modulatory — acetylcholinesterase inhibitor enhancing cholinergic transmission.


#finding(claim: [Central cholinergic deficiency rate-limiting for cognition], explanation: [Central cholinergic deficiency rate-limiting for cognition. Donepezil's CNS AChE inhibition enhances cholinergic tone → cognitive improvement confirms the cholinergic anti-inflammatory pathway and prefrontal cholinergic networks are functional and ACh-deficient.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Central cholinergic deficiency absent], explanation: [Central cholinergic deficiency absent; or nicotinic/muscarinic receptors desensitized. If donepezil fails but pyridostigmine works → peripheral cholinergic lesion is dominant; CNS cholinergic system is intact but not the bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GI cramping + bradycardia], explanation: [GI cramping + bradycardia → peripheral AChE inhibition at CNS doses — confirms the drug crosses into the periphery at cognitive-effective dose (Pattern 4). The GI cramping IS diagnostic: it confirms the peripheral and central cholinergic systems are both deficient — the drug is filling both. Vivid dreams at 5 mg → REM cholinergic activation — confirms CNS AChE engagement. No GI effect + no cognitive effect → AChE non-responsive — cholinergic lesion is postsynaptic (receptor desensitization) (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (bradycardia from peripheral AChE inhibition → if excessive → cerebral hypoperfusion in POTS patients). Reversible with drug clearance (half-life approximately 70h). *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, at 2.5 mg with HR monitoring. If GI cramping + bradycardia: the peripheral cholinergic hypersensitivity is confirmed — start at 1.25 mg with very slow titration (2--4 weeks per dose increment). If only GI effect without cognitive benefit: the cholinergic lesion is peripheral, not central — switch to pyridostigmine.

=== DORAs (Daridorexant, Suvorexant, Lemborexant)

*Appears in:* Cross-reference matrix Group A.
#strong[HD] Corrective — dual orexin receptor antagonists reducing orexin-mediated wakefulness drive; may have neuroprotective effects but in ME/CFS addresses only the sleep symptom.


#finding(claim: [Nocturnal orexin surges rate-limiting for sleep maintenance], explanation: [Nocturnal orexin surges rate-limiting for sleep maintenance. OX1R/OX2R antagonism improves sleep continuity — confirms orexin-mediated hyperarousal as sleep pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Orexin tone not rate-limiting], explanation: [Orexin tone not rate-limiting — or already at floor. If DORA produces no effect → orexin is already critically low, consistent with the orexin-suppression model in ME/CFS (Pattern 5).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Sleep paralysis at low dose], explanation: [Sleep paralysis at low dose → orexin critically low — DORA is contraindicated because orexin tone is already at narcolepsy-range levels (Pattern 4). Complex sleep behaviours → orexin-mediated sleep-wake boundary fragile. No effect → orexin already at floor (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — in patients with critically low orexin tone, DORA produces near-narcolepsy states with sleep paralysis). These resolve with drug clearance. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Never if sleep paralysis occurred — the patient's orexin tone is too low; diagnostic done. The sleep paralysis localizes the sleep pathology to orexin deficiency with elevated (not unlimited) specificity — consistent with orexin deficiency being the dominant driver in this patient, per the section reading rule — and no permanent consequence.

=== Dornase alfa

*Appears in:* Cross-reference matrix Group A.
Corrective — DNase enzyme degrading NET DNA; if NETosis confirmed, clears NET-derived DAMPs — research-stage


#finding(claim: [NET-derived extracellular DNA rate-limiting for microclot pathology], explanation: [NET-derived extracellular DNA rate-limiting for microclot pathology. Dornase alfa cleaves NET-derived DNA → degradation of the DNA scaffold in microclots → improved microvascular perfusion confirms NETs are the structural component of microclot pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NETs not the dominant component of microclot pathology], explanation: [NETs not the dominant component of microclot pathology — fibrin, amyloid, or platelet-derived. If dornase alfa fails but lumbrokinase works → fibrin is the structural component. If dornase alfa fails but nattokinase works → the microclot is fibrinolytic-accessible but NET concentration is not rate-limiting.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — inhaled administration limits systemic effects. No systemic bleeding risk — DNase is specific for extracellular DNA, not circulating coagulation factors. Minimal diagnostic side effects.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Recombinant human DNase — inhaled administration; minimal systemic absorption. *Protracted risk:* Very Low. *Permanent risk:* Very Low. One of the safest microclot probes — negligible coagulation-bleeding risk (it targets DNA, not the coagulation cascade), though inhaled use can produce minor blood-streaked sputum; if combined with an anticoagulant or fibrinolytic for comprehensive microclot treatment, the combination's bleeding profile is unstudied. *Rechallenge:* Always acceptable. If positive: NET-derived microclot pathology confirmed; combine with anticoagulant or fibrinolytic for comprehensive microclot treatment.

=== Doxepin (Low-Dose)

*Appears in:* Cross-reference matrix.
#strong[HD] Symptomatic — potent H1 antagonist at 3–6 mg for sleep initiation; does not restore restorative sleep.


#finding(claim: [Histaminergic arousal is dominant cause of nocturnal awakenings], explanation: [Histaminergic arousal is dominant cause of nocturnal awakenings. Pure H1 antagonism at 3--6 mg improves sleep maintenance — confirms histaminergic sleep disruption.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Awakenings are non-histaminergic], explanation: [Awakenings are non-histaminergic — orexin, adrenergic, or pain-driven.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Next-day sedation at 3 mg], explanation: [Next-day sedation at 3 mg → H1 receptor supersensitivity (Pattern 1). No sedation at 6 mg → H1 receptors desensitized from chronic MCAS histamine exposure (Pattern 5). Anticholinergic symptoms at low dose → M1 supersensitivity.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal after chronic use — antihistamine rebound insomnia). At 3--6 mg (pure H1) the risk is far lower than higher tricyclic doses. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with slow taper if chronic use anticipated.

=== Doxycycline (Low-Dose)

*Appears in:* @sec:ecm-autoantibody-cascade J3, cross-reference matrix Group B.
Corrective — MMP inhibition at sub-antimicrobial doses reduces ECM degradation; does not address what drives MMP-9


#finding(claim: [MMP-9-driven ECM degradation rate-limiting], explanation: [MMP-9-driven ECM degradation rate-limiting. MMP inhibition by doxycycline (independent of antimicrobial effect) stabilizes connective tissue.], certainty: [Low], level: [Partial root cause])

#finding(claim: [MMP-9 not rate-limiting for CT symptoms], explanation: [MMP-9 not rate-limiting for CT symptoms. ECM degradation is MMP-independent or structural (genetic EDS).], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal at sub-antimicrobial dose (40 mg/day). GI upset → standard doxycycline GI intolerance.

#strong[W] *Mechanism:* G (cumulative photosensitivity, esophageal erosion with prolonged use — standard doxycycline toxicity). At sub-antimicrobial dose, these risks are lower. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with food and sun protection.

=== DPP-4 Inhibitors (Sitagliptin)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — preserves endogenous incretins via DPP-4 inhibition; research-stage.


#finding(claim: [Endogenous incretin preservation rate-limiting], explanation: [Endogenous incretin preservation rate-limiting — GLP-1/GIP degradation reduction restores incretin signaling. Suggests metabolic-immune link through incretin axis.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Incretin axis not rate-limiting.], explanation: [Incretin axis not rate-limiting.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated at standard doses. Null is non-informative at supplement-level dosing.

#strong[W] *Mechanism:* None known. DPP-4 inhibitors have a favorable safety profile. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable with the heart-failure-hospitalisation signal (saxagliptin, alogliptin) and pancreatitis caution in view — prescription drug, clinician-supervised.

=== Droxidopa

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — norepinephrine prodrug restoring central NE; compensates for deficient synthesis — does not correct the pathway.


#finding(claim: [NE synthesis capacity intact], explanation: [NE synthesis capacity intact. Presynaptic NE stores loadable via AADC conversion of droxidopa to NE. Improvement confirms NE deficiency is synthesis-limited, not storage or release.], certainty: [Low], level: [Partial root cause])

#finding(claim: [AADC deficient or VMAT2 cannot store NE], explanation: [AADC deficient or VMAT2 cannot store NE — presynaptic lesion. If droxidopa fails but midodrine works → postsynaptic α1 intact, presynaptic NE machinery is the lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Supine HTN without orthostatic benefit], explanation: [Supine HTN without orthostatic benefit → postsynaptic α1 desensitized — confirms hyperadrenergic POTS (Pattern 4). NE cannot further activate already-maximally stimulated α1 receptors.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (supine HTN from NE overload in non-upright positions → potential baroreflex reset), B (metabolic cost of increased sympathetic tone — modest). *Protracted risk:* Low. *Permanent risk:* Very Low. Effects reverse with drug clearance (half-life approximately 2.5h for droxidopa, approximately 1.5h for NE). *Rechallenge:* Yes, with supine BP monitoring. If supine HTN without orthostatic benefit: the diagnostic information is obtained — no rechallenge needed.

=== Duloxetine

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — SNRI increasing synaptic 5-HT and NE; compensates for deficient monoamine tone.


#finding(claim: [NE or 5-HT deficiency rate-limiting for pain, cognition, or mood], explanation: [NE or 5-HT deficiency rate-limiting for pain, cognition, or mood. SNRI dual action confirms monoamine deficit is multimodal.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NE/5-HT not rate-limiting], explanation: [NE/5-HT not rate-limiting — or lesion is postsynaptic. If atomoxetine worked but duloxetine didn't → NE is rate-limiting; the 5-HT component adds no benefit and may cause side effects. If duloxetine worked but atomoxetine didn't → the 5-HT component is dominant; NE alone insufficient.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Anticholinergic symptoms at low dose], explanation: [Anticholinergic symptoms at low dose → subclinical AChE deficiency (Pattern 3). Nausea at 30 mg → 5-HT3 gut hypersensitivity — confirms enteric serotonin receptor supersensitivity. Insomnia ceiling → NET-mediated NE increase is activating; the sleep architecture depends on low NE tone (Pattern 4).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal-PEM convergence — SNRI discontinuation syndrome with brain zaps, dizziness, dysautonomia). Venlafaxine and duloxetine produce more severe withdrawal than SSRIs due to shorter half-life + dual monoamine withdrawal. *Protracted risk:* Low--Moderate. *Permanent risk:* Low. Withdrawal-triggered PEM can advance the ratchet if taper is too rapid. *Rechallenge:* Yes, with very slow taper planned in advance. If severe withdrawal on discontinuation: reinstate low dose to stabilize, then taper over months (5--10% dose reduction every 2--4 weeks). For future trials, prefer fluoxetine (self-tapering due to long half-life) over SNRIs.

=== EGCG (Epigallocatechin Gallate)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Substrate-repletion + Corrective — antioxidant + Nrf2 activator + COMT inhibitor; hepatotoxicity at supratherapeutic doses.


#finding(claim: [NF-κB-driven or Nrf2-deficient pathology rate-limiting], explanation: [NF-κB-driven or Nrf2-deficient pathology rate-limiting. EGCG inhibits NF-κB and activates Nrf2 → dual anti-inflammatory + antioxidant effect. Improvement confirms the NF-κB/Nrf2 axis is the dominant lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NF-κB/Nrf2 axis not rate-limiting], explanation: [NF-κB/Nrf2 axis not rate-limiting; or potency insufficient. If EGCG fails but sulforaphane works → Nrf2 is the bottleneck but EGCG's Nrf2 activation is too weak. If EGCG fails but curcumin works → NF-κB is the bottleneck but requires stronger inhibition.], certainty: [Low], level: [Partial root cause])

#strong[SE] Hepatotoxicity at high doses (800+ mg/day green tea extract) → idiosyncratic EGCG hepatotoxicity — confirms the patient has EGCG-sensitive hepatic metabolism (Pattern A). This is a known but rare toxicity — not diagnostically useful for ME/CFS; standard hepatotoxicity monitoring is required. GI upset at standard dose → standard catechin GI intolerance.

#strong[W] *Mechanism:* A (hepatotoxicity at supratherapeutic doses — idiosyncratic; resolves with discontinuation if caught early). *Protracted risk:* Very Low. *Permanent risk:* Very Low. Hepatotoxicity reverses with discontinuation. *Rechallenge:* Never if hepatotoxicity occurred — the idiosyncratic sensitivity is permanent. Use LFT monitoring at baseline and every 3--6 months if used chronically. Prefer EGCG isolate over whole green tea extract (reduced hepatotoxic component load).

=== EMDR (Eye Movement Desensitization and Reprocessing)

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — trauma processing therapy; addresses psychological amplifier only.


#finding(claim: [PTSD/trauma-related hyperarousal rate-limiting for the sympathetic component of ME/CFS], explanation: [PTSD/trauma-related hyperarousal rate-limiting for the sympathetic component of ME/CFS. EMDR reduces trauma-driven sympathetic activation → improved HRV and sleep confirms trauma-induced autonomic overload was rate-limiting.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Trauma not rate-limiting for autonomic dysfunction], explanation: [Trauma not rate-limiting for autonomic dysfunction. If EMDR reduces PTSD symptoms without ME/CFS improvement → PTSD was comorbid but not causal; the autonomic lesion is intrinsic to ME/CFS.], certainty: [Low], level: [Partial root cause])

#finding(claim: [PEM from session emotional intensity], explanation: [PEM from session emotional intensity → cognitive-emotional PEM confirmed (Pattern 5). The session intensity revealing PEM IS diagnostic: the patient's emotional processing ceiling is below the EMDR demand — confirms emotional exertion triggers PEM. Sessions should be paced within the patient's energy envelope.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (emotional exertion → PEM if sessions exceed energy envelope). *Protracted risk:* Very Low. *Permanent risk:* Very Low. PEM from emotional exertion is reversible with rest. *Rechallenge:* Yes, with shorter sessions and pacing within energy envelope. EMDR is a psychotherapeutic tool, not a pharmacological agent — the only risk is PEM from session demand exceeding capacity.

=== Epoprostenol

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — prostacyclin analog for pulmonary vasodilation; limited to documented PAH context.


#finding(claim: [Prostacyclin deficiency rate-limiting for pulmonary vasodilation], explanation: [Prostacyclin deficiency rate-limiting for pulmonary vasodilation. IP receptor agonism restores pulmonary vascular tone — limited relevance outside documented PAH with ME/CFS.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Prostacyclin pathway not rate-limiting.], explanation: [Prostacyclin pathway not rate-limiting.], certainty: [Low], level: [Partial root cause])

#strong[SE] Jaw pain, flushing, headache → prostacyclin-mediated vasodilation — confirms IP receptor engagement. Minimal diagnostic value for ME/CFS without PAH.

#strong[W] *Mechanism:* A (vasodilation → hypotension → potential cerebral hypoperfusion in POTS patients). *Protracted risk:* Low. *Permanent risk:* Very Low. PAH-specific; minimal ME/CFS relevance. *Rechallenge:* Only if PAH is confirmed and IP agonist is the indicated therapy.

=== Erythromycin (Low-Dose, Prokinetic)

*Appears in:* Cross-reference matrix, @subsec:gastroparesis, @oq:gastroparesis-enteric-icc-loss-mecfs (motilin-pathway response distinguishes functional motilin-driven emptying from structural ICC/enteric-neuron loss).
#strong[HD] Threshold-modulatory — motilin agonist; prokinetic — tachyphylaxis within 2–4 weeks.


#finding(claim: [Motilin receptor-mediated gastroparesis rate-limiting], explanation: [Motilin receptor-mediated gastroparesis rate-limiting. Erythromycin is a motilin receptor agonist at low doses (50--100 mg) — the prokinetic effect is independent of antibiotic action. Improved gastric emptying confirms the motilin pathway is functional.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Motilin receptor absent, desensitized, or accessory], explanation: [Motilin receptor absent, desensitized, or accessory. If erythromycin fails but domperidone works → the gastroparesis is D2-mediated, not motilin-mediated. If erythromycin fails but pyridostigmine works → the lesion is parasympathetic, not motilin receptor.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Tachyphylaxis within 2--4 weeks], explanation: [Tachyphylaxis within 2--4 weeks → motilin receptor desensitization — confirms the receptor is present but downregulates rapidly with sustained agonism (Pattern 4). The tachyphylaxis IS diagnostic: the motilin receptor is functional but cannot sustain prolonged activation — intermittent dosing (3--4 days/week) is the correct strategy. QT prolongation → hERG channel sensitivity — same risk as domperidone; ECG monitoring mandatory.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (QT prolongation from hERG channel block → torsades risk). *Protracted risk:* Very Low. *Permanent risk:* Very Low. QT prolongation reverses with drug clearance. Drug interactions: erythromycin is a potent CYP3A4 inhibitor — check all concurrent medications. *Rechallenge:* Yes, with ECG monitoring and intermittent dosing schedule (3--4 days/week to prevent tachyphylaxis). The tachyphylaxis is the key diagnostic output — it confirms the motilin pathway is the lesion and informs the correct dosing strategy. Avoid concurrent CYP3A4 substrates and QT-prolonging drugs.

=== Eszopiclone

*Appears in:* Cross-reference matrix, sleep cascade sections.
#strong[HD] Symptomatic — selective GABA-A α1 agonism for sleep onset; does not restore restorative sleep.


#finding(claim: [GABA-A α1-mediated sleep initiation AND maintenance rate-limiting], explanation: [GABA-A α1-mediated sleep initiation AND maintenance rate-limiting. Eszopiclone's longer half-life (approximately 6h) vs zolpidem (approximately 2.5h) targets sleep maintenance — confirmed by improved WASO if sleep maintenance is the dominant insomnia component.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GABA-A not rate-limiting for sleep maintenance], explanation: [GABA-A not rate-limiting for sleep maintenance. If eszopiclone induces sleep onset but doesn't maintain → the sleep-maintenance pathology is non-GABAergic (orexin hyperarousal, adrenergic night-time surges, pain). If DORA works for maintenance but eszopiclone doesn't → orexin is the dominant maintenance pathology.], certainty: [Low], level: [Partial root cause])

#strong[SE] Metallic taste (dysgeusia) → eszopiclone-specific — confirms drug engagement but not ME/CFS-diagnostic. Complex sleep behaviors at therapeutic dose → striatal GABA-A disinhibition — same as all Z-drugs (Pattern 5). Next-day sedation → CYP3A4 slow metabolizer — eszopiclone accumulation confirms pharmacogenetic variation.

#strong[W] *Mechanism:* E (withdrawal after chronic use — same GABA-A downregulation as all Z-drugs/benzodiazepines), H (PMC — sleep is artificially induced; sleep quality may not be restorative, masking the unrefreshing-sleep PEM warning). *Protracted risk:* Low. *Permanent risk:* Very Low. Same risks as the Benzodiazepines/Z-Drugs group entry. *Rechallenge:* Yes, with the same caveats as all Z-drugs — plan the exit, never use chronically without a taper plan, and monitor for PMC masking of unrefreshing sleep.

=== Famciclovir

*Appears in:* Cross-reference matrix, antiviral cascade sections.
Restorative — suppresses active herpesvirus replication; suppression only, not eradication — relapse on discontinuation


#finding(claim: [Herpesvirus reactivation rate-limiting], explanation: [Herpesvirus reactivation rate-limiting — similar diagnostic to valacyclovir but with penciclovir as the active drug. If famciclovir works where valacyclovir failed → the patient's viral strain is penciclovir-sensitive, acyclovir-resistant; or famciclovir's different pharmacokinetics achieve better tissue penetration.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Herpesvirus not rate-limiting], explanation: [Herpesvirus not rate-limiting. If famciclovir fails but valganciclovir works → broader-spectrum antiviral needed; the virus is CMV or HHV-6, which famciclovir does not cover.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated. Headache, nausea → standard nucleoside analogue GI intolerance. CNS effects less common than acyclovir/valacyclovir (no renal accumulation of penciclovir to the same degree).

#strong[W] *Mechanism:* K (penciclovir accumulation if renal impairment — milder than acyclovir). *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with renal function monitoring. Famciclovir's safety profile is better than valacyclovir and valganciclovir — preferred as a first-line antiviral probe if valacyclovir is not tolerated.

=== Famotidine / Cimetidine (H2 Antagonists)

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — H2 receptor antagonism; famotidine: gastric acid; cimetidine: T-cell enhancement via H2 on suppressor T cells.


#finding(claim: [H2-mediated gastric histamine or T-cell modulation rate-limiting], explanation: [H2-mediated gastric histamine or T-cell modulation rate-limiting. Cimetidine's additional immunomodulatory effect (T-cell suppression) may provide benefit where famotidine doesn't.], certainty: [Low], level: [Partial root cause])

#finding(claim: [H2 not rate-limiting for gastric or immune symptoms.], explanation: [H2 not rate-limiting for gastric or immune symptoms.], certainty: [Low], level: [Partial root cause])

#strong[SE] Depression or suicidal ideation → paradoxical reactor in CNS histaminergic pathways (Pattern 2). Famotidine worse depression than cimetidine → off-target effect. Cimetidine worse depression than famotidine → CYP450 drug interaction (cimetidine inhibits multiple CYPs).

#strong[W] *Mechanism:* C (paradoxical — CNS H2 receptor blockade → histaminergic pathway disruption → depressive episode → secondary HPA stress cascade → sustained mood disturbance). *Protracted risk:* Low--Moderate. *Permanent risk:* Very Low. Mood disturbance resolves with drug clearance, but the depressive episode can trigger a PEM cascade. *Rechallenge:* Never if psychiatric reaction occurred — the paradoxical reactor phenotype for histaminergic systems is a permanent trait (same principle as LDN for opioid systems).

=== Fludrocortisone

*Appears in:* @sec:pots-cascade Q3, cross-reference matrix.
#strong[HD] Threshold-modulatory — mineralocorticoid expanding plasma volume; compensates for hypovolemia without addressing volume regulation defect.


#finding(claim: [Hypovolemia present (RAAS paradox)], explanation: [Hypovolemia present (RAAS paradox). Mineralocorticoid-mediated volume expansion increases cardiac preload and improves orthostatic tolerance — confirms hypovolemic POTS subtype.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Not hypovolemic. CT laxity or hyperadrenergic POTS. If midodrine works but fludrocortisone doesn't], explanation: [Not hypovolemic. CT laxity or hyperadrenergic POTS. If midodrine works but fludrocortisone doesn't → neuropathic POTS (α1 agonists restore vascular tone; volume expansion alone insufficient).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Worsening orthostasis], explanation: [Worsening orthostasis → venous pooling — volume expansion pools in legs rather than increasing cardiac preload in CT-lax patients (Pattern 2). Hypokalemia → RAAS defect localized to renin — confirms the RAAS paradox: renin is high but aldosterone is inappropriately normal or low. The hypokalemia from fludrocortisone reveals that aldosterone receptor activation is intact but endogenous aldosterone is deficient.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — in hEDS patients with venous compliance from CT laxity, volume expansion pools peripherally; hypokalemia worsens vascular smooth muscle function). *Protracted risk:* Low. *Permanent risk:* Very Low. Effects on volume and electrolytes are fully reversible with drug clearance (approximately 3.5h half-life). *Rechallenge:* Yes, at 0.025 mg (half standard starting dose) with concurrent compression garments and potassium monitoring. If orthostatic symptoms worsen: the worsening confirms CT-driven venous pooling, not hypovolemia — compression garments should work; fludrocortisone should not.

=== Fluvoxamine (Low-Dose)

*Appears in:* Cross-reference matrix Group A.
Corrective — S1R agonism reduces ER stress and ISR activity; anti-inflammatory via S1R, not serotonin reuptake at low dose


#finding(claim: [Sigma1R agonism rate-limiting], explanation: [Sigma1R agonism rate-limiting — ER stress and autophagy deficit. Low-dose fluvoxamine (25--50 mg) preferentially activates sigma1R over 5-HT reuptake. Improvement confirms ER stress pathway is dominant, distinct from SSRI mechanism.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Neither sigma1R nor 5-HT reuptake is rate-limiting.], explanation: [Neither sigma1R nor 5-HT reuptake is rate-limiting.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GI distress at 25--50 mg], explanation: [GI distress at 25--50 mg → 5-HT3 hypersensitivity blocks the sigma1R window — the drug cannot reach sigma1R concentration before 5-HT side effects emerge (Pattern 3). Benefit lost at 100+ mg → sigma1R is dominant mechanism; 5-HT is counterproductive — confirms the sigma1R/5-HT selectivity window.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal after chronic use — same SSRI withdrawal risk, but lower at low dose). Sigma1R agonism is reversible. *Protracted risk:* Low. *Permanent risk:* Very Low at low dose (25--50 mg). *Rechallenge:* Yes, at 25 mg. If GI distress at 25 mg prevents titration: the sigma1R window is inaccessible — use alternative sigma1R agonists (donepezil, if cholinergic system intact).

=== FMT (Fecal Microbiota Transplantation)

*Appears in:* Cross-reference matrix.
Corrective — restores donor microbiome; if gut dysbiosis drives systemic inflammation, targets the microbial source — research-stage


#finding(claim: [Gut microbiome dysbiosis rate-limiting for systemic symptoms], explanation: [Gut microbiome dysbiosis rate-limiting for systemic symptoms. FMT restores donor microbiota → multi-system improvement confirms gut-brain axis pathology originates in the microbiome.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Gut dysbiosis not rate-limiting], explanation: [Gut dysbiosis not rate-limiting; or the lesion is host-dependent (immune response to microbiota, not microbiota composition). If FMT fails but low-FODMAP diet works → microbial metabolites are rate-limiting, not microbial composition. If FMT fails but butyrate works → the missing metabolite is rate-limiting, not the ecosystem.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Transient symptom flare 24--72h post-FMT], explanation: [Transient symptom flare 24--72h post-FMT → microbiome engraftment with immune recognition — the flare IS diagnostic: it confirms donor microbes are engrafting and host immunity is competent (Pattern 2). No flare + no improvement → engraftment failure — donor microbiota did not colonize, or host immune response rejected the transplant (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (procedure-day energy cost + potential PEM from immune response to new microbiota), D (risk of pathogen transmission from inadequately screened donor — mitigated by rigorous screening). *Protracted risk:* Low. *Permanent risk:* Very Low (screened donor; pathogen transmission risk is the only permanent risk pathway). *Rechallenge:* Yes, if donor screening is rigorous and prior response was positive. The flare is diagnostic information, not a failure — it confirms engraftment and immune competence.

=== FODMAP (Low-FODMAP Diet)

*Appears in:* Cross-reference matrix.
Corrective — reduces fermentable substrates driving SIBO/fermentation; addresses bacterial substrate source


#finding(claim: [Fermentable carbohydrate-driven GI symptoms rate-limiting for IBS/SIBO component], explanation: [Fermentable carbohydrate-driven GI symptoms rate-limiting for IBS/SIBO component. Low-FODMAP diet reduces bacterial fermentation → reduced bloating, distension, pain confirms bacterial overgrowth/fermentation is the dominant GI driver.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Fermentation not the dominant GI pathology], explanation: [Fermentation not the dominant GI pathology. If low-FODMAP fails but cromolyn works → mast-cell-driven GI symptoms, not fermentation. If low-FODMAP fails but pyridostigmine works → GI dysmotility is dominant, not fermentation.], certainty: [Low], level: [Partial root cause])

#finding(claim: [No response during elimination phase], explanation: [No response during elimination phase → SIBO absent or fermentation is not rate-limiting (Pattern 5). Response during elimination + specific food reintroduction triggers → maps the patient's individual FODMAP sensitivities. The reintroduction phase IS the diagnostic probe — each reintroduced FODMAP subgroup identifies which carbohydrate class triggers symptoms.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B only — elimination-phase caloric deficit → metabolic PEM in an energy-depleted patient is the entry's only risk; no pharmacologic risk. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Low-FODMAP is a low-pharmacologic-risk diagnostic probe for the fermentation component of GI symptoms — the risk it does carry is its own Mechanism B (caloric deficit in an energy-depleted patient), so a rechallenge that degrades intake is iatrogenic, not diagnostic. Should be done with dietitian guidance to avoid nutritional deficiency.

=== Gabapentin / Pregabalin

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — α2δ Ca²⁺ channel subunit binding reducing neurotransmitter release; reduces central sensitization without correcting the driver.


#finding(claim: [α2δ-CaV channels functional and rate-limiting for neuropathic pain], explanation: [α2δ-CaV channels functional and rate-limiting for neuropathic pain. Gabapentinoid binding reduces calcium channel trafficking → reduced neurotransmitter release → central sensitization suppression.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Central sensitization not α2δ-mediated], explanation: [Central sensitization not α2δ-mediated. Consider PEA, LDN, or ketamine for non-gabapentinoid-responsive pain pathways.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Sedation at minimal dose], explanation: [Sedation at minimal dose → severe central sensitization — calcium-channel-mediated neurotransmission is load-bearing for consciousness (Pattern 4). Paradoxical agitation → GAD dysfunction — GABA synthesis failure means α2δ block removes what little GABA tone exists (Pattern 2).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal-PEM convergence — gabapentinoid withdrawal: anxiety, insomnia, tachycardia, sweating; can persist weeks to months). H (PMC — pain suppression + sedation masks PEM warning signals, enabling overexertion). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. Withdrawal-triggered PEM can advance the ratchet. *Rechallenge:* Yes, with very slow taper planned in advance (months, not weeks). Use lowest effective dose. For ME/CFS-related anxiety, consider safer alternatives first: midodrine, ivabradine, or pyridostigmine for autonomic component + LDN for neuroinflammation.

=== GET (Graded Exercise Therapy)

*Appears in:* Cross-reference matrix.
#strong[HD] Symptomatic — HARMFUL in ME/CFS; ignores PEM and energy-ratchet model; contraindicated (NICE 2021).


#finding(claim: [GET is contraindicated — no therapeutic response possible], explanation: [GET is contraindicated in ME/CFS (NICE 2021). Any perceived improvement from GET represents PMC — the patient is borrowing energy against future PEM. The "improvement" IS the diagnostic signal of PMC.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GET-induced PEM at low exercise increments], explanation: [GET-induced PEM at low exercise increments → confirms the patient has ME/CFS with a narrow energy envelope. This is the expected and diagnostic outcome — GET functions as an iatrogenic CPET: it demonstrates the PEM threshold through harm.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Active PEM induction], explanation: [Active PEM induction — GET IS the side effect. The rate of deterioration with incremental exercise maps the patient's energy-ratchet sensitivity. GET functions diagnostically only in the perverse sense — it confirms ME/CFS by making the patient worse.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (structured progressive exertion → repeated PEM → each PEM episode ratchets the energy threshold down), H (PMC — the program explicitly trains the patient to ignore PEM signals → sustained overexertion → permanent decline). *Protracted risk:* Very High. *Permanent risk:* High. GET is the clinical equivalent of amphetamines in its potential to cause permanent worsening through repeated PEM induction. *Rechallenge:* NEVER. GET is contraindicated per NICE (2021) — the risk of permanent deterioration through repeated PEM is unacceptable. Patients who have been harmed by GET should have it documented as a severe adverse treatment reaction.

=== Ginkgo Biloba

*Appears in:* Cross-reference matrix Group B.
#strong[HD] Threshold-modulatory — multi-target neurovascular modulator improving microcirculation and cognition.


#finding(claim: [Microvascular platelet aggregation is rate-limiting], explanation: [Microvascular platelet aggregation is rate-limiting. Ginkgo improves microvascular perfusion through platelet inhibition and vasodilation.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Platelet aggregation not rate-limiting], explanation: [Platelet aggregation not rate-limiting. Microvascular pathology is non-platelet-mediated.], certainty: [Low], level: [Partial root cause])

#strong[SE] No bleeding at 240+ mg/day → platelet count and function intact (Pattern 5). Bleeding at standard dose → pre-existing platelet dysfunction or concurrent anticoagulant use — reveals occult hemostatic vulnerability.

#strong[W] *Mechanism:* A (excessive bleeding risk from platelet inhibition — theoretically reversible but clinically dangerous if CNS or GI bleeding occurs). *Protracted risk:* Very Low. *Permanent risk:* Very Low (unless intracranial hemorrhage occurs from severe overdose — extremely rare). *Rechallenge:* Yes, with monitoring. Stop before surgery.

=== GLP-1 Agonists (Semaglutide, Tirzepatide)

*Appears in:* Cross-reference matrix Group B.
Corrective — incretin axis modulation restoring metabolic-immune interface signaling — research-stage in ME/CFS


#finding(claim: [GLP-1R-mediated inflammation reduction is rate-limiting], explanation: [GLP-1R-mediated inflammation reduction is rate-limiting. GLP-1 agonism suppresses systemic inflammation (reduced TNF-α, IL-6) and may improve metabolic efficiency.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GLP-1R pathway not rate-limiting for inflammation], explanation: [GLP-1R pathway not rate-limiting for inflammation. Or GI side effects prevent titration.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Lean mass loss > anti-inflammatory benefit], explanation: [Lean mass loss > anti-inflammatory benefit → sarcopenic ME/CFS — contraindicated because loss of muscle mass reduces mitochondrial capacity and metabolic reserve (Pattern 4). Severe GI → pre-existing gastroparesis unmasked — confirms autonomic GI involvement.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (GI side effects → reduced oral intake → metabolic PEM from caloric deficit), G (cumulative muscle loss with prolonged use → sarcopenia → permanently reduced metabolic reserve). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. Muscle loss during sustained caloric deficit can compound existing mitochondrial dysfunction. *Rechallenge:* Only if lean mass is preserved and anti-inflammatory benefit is documented. If sarcopenic ME/CFS phenotype: contraindicated — the metabolic cost of muscle loss exceeds any anti-inflammatory benefit.

=== Glutathione

*Appears in:* @sec:wasf3-cascade D2, @sec:hif1a-ct-cascade N1, cross-reference matrix.
#strong[HD] Substrate-repletion — exogenous glutathione; limited oral bioavailability — IV/liposomal better.


#finding(claim: [Glutathione depletion rate-limiting for oxidative stress], explanation: [Glutathione depletion rate-limiting for oxidative stress. Direct glutathione supplementation (IV or liposomal) bypasses the synthesis bottleneck — improvement confirms GSH deficiency is the dominant antioxidant lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Glutathione not rate-limiting], explanation: [Glutathione not rate-limiting; or the lesion is in glutathione recycling (GPX, GR), not synthesis. If glutathione fails but NAC works → the synthesis precursor (cysteine) is rate-limiting, not direct GSH. If glutathione fails but sulforaphane works → Nrf2-mediated antioxidant enzyme induction is dominant, not GSH pool size.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated. Oral glutathione has negligible bioavailability — if oral GSH produces benefit, the effect is likely placebo or prebiotic (gut microbiome metabolizes glutathione). The bioavailability confound is critical: response to oral GSH cannot be interpreted as systemic GSH repletion. IV or liposomal GSH required for systemic probe.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Endogenous tripeptide. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Only IV or liposomal forms should be used for diagnostic probing — oral GSH produces false negatives due to negligible systemic bioavailability. Combine with NAC and glycine for a full glutathione synthesis probe rather than direct GSH supplementation.

=== Glycine

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Substrate-repletion — amino acid supporting glutathione synthesis and collagen.


#finding(claim: [Glycine-mediated inhibitory neurotransmission or glutathione precursor deficiency rate-limiting], explanation: [Glycine-mediated inhibitory neurotransmission or glutathione precursor deficiency rate-limiting. Glycine is dual-action: inhibitory neurotransmitter (glycine receptor) and glutathione precursor (with glutamate + cysteine). Sleep improvement confirms glycinergic tone is rate-limiting for sleep maintenance.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Glycine not rate-limiting for sleep or antioxidant synthesis], explanation: [Glycine not rate-limiting for sleep or antioxidant synthesis. If glycine fails but theanine works → the inhibitory amino acid lesion is GABAergic, not glycinergic. If glycine fails but NAC + glutamine works → glutathione synthesis is rate-limiting but glycine is not the bottleneck.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated amino acid. Sedation at 3 g → glycinergic tone was critically low; supplementation restores inhibitory neurotransmission (Pattern 1). No sedation at 3 g → glycinergic system is intact or desensitized (Pattern 5).

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Glycine is the simplest amino acid — endogenously produced and widely distributed. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. The sedation threshold at 3 g maps the patient's glycinergic inhibitory reserve — lower threshold = greater glycinergic deficiency.

=== Glycyrrhizin

*Appears in:* Cross-reference matrix Group B.
Corrective — HMGB1 inhibitor targeting a causal DAMP mediator in PEM — research-stage


#finding(claim: [HMGB1-driven TLR4/RAGE pathology rate-limiting], explanation: [HMGB1-driven TLR4/RAGE pathology rate-limiting. Glycyrrhizin directly binds and inhibits HMGB1, the key DAMP linking cellular stress to neuroinflammation. Improvement confirms HMGB1-mediated sterile inflammation is the dominant driver.], certainty: [Low], level: [Partial root cause])

#finding(claim: [HMGB1 not rate-limiting for neuroinflammation], explanation: [HMGB1 not rate-limiting for neuroinflammation. If glycyrrhizin fails but LDN works → TLR4 is rate-limiting but the ligand is not HMGB1 (LPS or other DAMPs). If glycyrrhizin fails but anakinra works → IL-1 is the dominant downstream effector regardless of HMGB1 status.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Hypertension + hypokalemia (pseudohyperaldosteronism) at standard dose], explanation: [Hypertension + hypokalemia (pseudohyperaldosteronism) at standard dose → 11β-HSD2 inhibition — glycyrrhizin's metabolite (glycyrrhetinic acid) blocks cortisol inactivation in the kidney, producing a mineralocorticoid-excess state (Pattern 4). The hypertension IS diagnostic: it confirms glycyrrhizin is absorbed and bioavailable; the 11β-HSD2 enzyme is sensitive. If no HTN at sustained dose → the patient is a rapid metabolizer — glycyrrhizin may be ineffective.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (pseudohyperaldosteronism — hypertension, hypokalemia from 11β-HSD2 inhibition — reversible with discontinuation but dangerous if unrecognized). *Protracted risk:* Low. *Permanent risk:* Very Low. Hypertension and hypokalemia reverse with discontinuation, but sustained undiagnosed hypertension can cause vascular damage. *Rechallenge:* Yes, with BP and K⁺ monitoring. If hypertension at standard dose: 11β-HSD2 sensitivity confirmed — dose reduction or intermittent dosing. Never use glycyrrhizin long-term without BP and K⁺ monitoring. The hypertension threshold maps 11β-HSD2 sensitivity — diagnostic information obtained at manageable risk.

=== Guanfacine

*Appears in:* @sec:microglial-cascade K2d, cross-reference matrix.
#strong[HD] Threshold-modulatory — α2A-adrenergic agonist with prefrontal specificity; modulates catecholamine inverted-U in prefrontal circuits.


#finding(claim: [PFC NE deficiency rate-limiting for cognition], explanation: [PFC NE deficiency rate-limiting for cognition. α2A agonism enhances PFC network connectivity by reducing cAMP and strengthening working-memory-related firing. Cognitive benefit confirms prefrontal noradrenergic lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [PFC lesion is not NE-mediated], explanation: [PFC lesion is not NE-mediated — glutamatergic or circuit-level. If atomoxetine improves cognition but guanfacine doesn't → presynaptic NE release is the bottleneck, not postsynaptic α2A.], certainty: [Low], level: [Partial root cause])

#finding(claim: [BP crash at 1 mg], explanation: [BP crash at 1 mg → sympathetically dependent BP — requires midodrine to access cognitive benefit. This combination (guanfacine + midodrine) isolates the PFC cognitive node: midodrine prevents peripheral hypotension; guanfacine improves central cognition (Pattern 4). No BP change + no cognitive benefit → PFC α2A desensitized or the cognitive lesion is non-noradrenergic (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (BP crash → cerebral hypoperfusion → PEM from ischemic stress in POTS patients with borderline cerebral perfusion), E (withdrawal rebound hypertension after chronic use). *Protracted risk:* Low. *Permanent risk:* Very Low. Effects reverse with drug clearance. *Rechallenge:* Yes, at 0.5 mg or lower, with BP monitoring. If BP crash but cognitive benefit is significant: add midodrine to maintain BP and isolate the central cognitive effect.

*Combination note:* Guanfacine is reported in fixed combination with N-acetylcysteine (NAC) for post-infectious/post-TBI cognitive deficits (@spec:guanfacine-nac-bridge, @clinical-finding:guanfacine-nac-postinfectious). The combination spans the catecholamine cluster (α2A PFC) and Nrf2 cluster (NAC redox support) — two non-overlapping bottlenecks. No ME/CFS data; hypothesis-generating only, not a treatment recommendation. Dose-related hypotension and bradyarrhythmia cautions apply as for guanfacine monotherapy.

=== H1 Antihistamines (Diphenhydramine, Hydroxyzine, Ketotifen)

*Appears in:* @sec:piezo2-cascade C2, cross-reference matrix.
#strong[HD] Threshold-modulatory — H1 receptor blockade preventing histamine-mediated symptoms without reducing mast cell degranulation.


#finding(claim: [Mast cell histamine is rate-limiting for symptoms], explanation: [Mast cell histamine is rate-limiting for symptoms. H1 blockade confirms histamine-driven pathology. Ketotifen additionally stabilizes mast cells (dual mechanism).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Histamine not the dominant mast cell mediator], explanation: [Histamine not the dominant mast cell mediator — PGD2, tryptase, or leukotrienes are dominant. If antihistamines fail but montelukast works → leukotrienes are dominant. If antihistamines fail but aspirin helps (aspirin here is a trial agent — it carries the standard NSAID safety screen, the compendium's Aspirin entry), that is consistent with a COX-dependent prostaglandin pathway dominating the symptom (PGD2 vs PGI2 not separable by this probe).], certainty: [Low], level: [Partial root cause])

#strong[SE] No sedation at standard dose → CNS H1 desensitized from chronic MCAS histamine exposure (Pattern 5). Sedation at low dose → histaminergic wakefulness depends on MCAS histamine (Pattern 1). Ketotifen sedation threshold identifies CNS mast cell involvement specifically — the dose at which sedation occurs is an ordinal readout of histaminergic arousal reserve.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Sedation resolves with drug clearance (hours to days). No known mechanism for H1 blockade → structural damage, immune sensitization, or HPA axis suppression. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. If sedation is severe: lower dose or non-sedating antihistamines (cetirizine, fexofenadine, loratadine).

=== HBOT (Hyperbaric Oxygen Therapy)

*Appears in:* Cross-reference matrix Group C.
Corrective — increases tissue oxygen delivery; may overcome microvascular oxygen extraction deficit — research-stage


#finding(claim: [Tissue hypoxia rate-limiting for PEM and mitochondrial dysfunction], explanation: [Tissue hypoxia rate-limiting for PEM and mitochondrial dysfunction. HBOT increases plasma-dissolved oxygen → bypasses RBC-dependent oxygen delivery → improvement confirms tissue hypoxia is the dominant perfusion lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Tissue hypoxia not rate-limiting], explanation: [Tissue hypoxia not rate-limiting — mitochondrial dysfunction is intrinsic, not oxygen-delivery-dependent. If HBOT fails but mitochondrial supplements work → the lesion is in mitochondrial utilization of oxygen, not oxygen delivery.], certainty: [Low], level: [Partial root cause])

#finding(claim: [PEM from procedure-day energy cost], explanation: [PEM from procedure-day energy cost → the physical demand of traveling to/from and undergoing HBOT exceeds the patient's energy envelope. This IS diagnostic: the patient's exertion ceiling is below the treatment-access threshold. Barotrauma → standard HBOT complication; not ME/CFS-specific.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (metabolic PEM from procedure-day exertion — the treatment process itself is the risk). The oxygen delivery itself is not harmful; the exertion to access it is. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with accommodations (home-based mild HBOT if available, reduced session frequency). The procedure-access exertion is the dose-limiting factor — if the patient cannot access HBOT without triggering PEM, the treatment is inaccessible.

=== Heparin

*Appears in:* Cross-reference matrix Group A.
Corrective — anticoagulant reducing microthrombi; if microclots are pathological, targets the coagulation cascade — bleeding risk; research-stage


#finding(claim: [Antithrombin III-mediated coagulation rate-limiting for microclot pathology], explanation: [Antithrombin III-mediated coagulation rate-limiting for microclot pathology. Heparin potentiates antithrombin III → inhibits thrombin and factor Xa → fibrin formation blocked. Improvement confirms thrombin-driven microclot formation is the dominant lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Thrombin-driven coagulation not rate-limiting], explanation: [Thrombin-driven coagulation not rate-limiting. If heparin fails but apixaban works → Factor Xa inhibition without thrombin inhibition is sufficient; or heparin's dependence on antithrombin III is the bottleneck (AT-III deficiency). If both fail → coagulation is not the dominant microclot driver — NETs or platelet aggregation dominant.], certainty: [Low], level: [Partial root cause])

#strong[SE] Bleeding at prophylactic dose → antithrombin III sensitivity — confirms AT-III is present and heparin-responsive but the therapeutic window is narrow (Pattern 1). Heparin-induced thrombocytopenia (HIT) at 5--14 days → PF4-heparin antibody formation — the patient forms antibodies to the heparin-PF4 complex; HIT is permanently contraindicated for all heparins (Pattern D).

#strong[W] *Mechanism:* A (bleeding risk), D (HIT → PF4-heparin immune complexes → platelet activation → thrombosis + thrombocytopenia — paradoxical thrombosis during anticoagulation, potentially fatal). *Protracted risk:* Low (bleeding). *Permanent risk:* Very Low (unless HIT develops — then permanent thrombosis risk during acute phase, and permanent contraindication to all heparins). *Rechallenge:* Never if HIT occurred — all heparins (UFH, LMWH, fondaparinux with caution) are permanently contraindicated. If bleeding only: dose adjustment. The HIT risk makes heparin a riskier microclot probe than DOACs — use apixaban or rivaroxaban first. Endogenous heparin from mast cells in MCAS may contribute to the coagulation phenotype.

=== Immunoadsorption / Plasmapheresis

Restorative — removes pathogenic autoantibodies and immune complexes from circulation; plasma cells continue producing — effect transient

See @sec:medication-reference entry for BC007 above (BC007 / Immunoadsorption). The worsening risk is identical — mechanism B, protracted risk Low--Moderate, permanent risk Low. IA does not introduce exogenous IgG (unlike IVIG), so immune-complex formation risk is absent. Rechallenge acceptable with hemodynamic support.

=== Iron

*Appears in:* Cross-reference matrix. @sec:iron-redox-cascade, @hyp:iron-redox-polarity-diagnostic-bifurcation, @pred:ferritin-tsat-ratio-diagnostic.
#strong[HD] Substrate-repletion — repletes iron if deficient; supports hemoglobin and ETC — contraindicated if iron overload.


#finding(claim: [Iron deficiency contributing to oxygen transport, ETC, and neurotransmitter synthesis limits], explanation: [Iron deficiency present and contributing. Iron repletion restoring haemoglobin, mitochondrial complexes, and catecholamine synthesis is consistent with iron deficiency being a correctable contributor; "dominant" is a comparative claim one agent cannot establish — dominance requires the alternatives to be tested and excluded (section reading rule, item 1). *Phenotype before prescribing:* if ferritin $<$ 30 µg/L or TSAT $<$ 16% (+ normal CRP) → genuine iron deficiency → iron supplementation indicated regardless of ME/CFS or LC diagnosis.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Iron not rate-limiting], explanation: [Iron not rate-limiting. Ferritin normal + no improvement → fatigue is not iron-mediated — one of the most common ME/CFS mimics excluded. If iron supplementation causes worsening → iron overload, ferroptosis risk, or functional iron deficiency (ferritin $>$150 µg/L, TSAT $<$ 20% — the body has iron but it is trapped in macrophages, @hyp:iron-redox-polarity-diagnostic-bifurcation). In functional iron deficiency, iron supplementation may be harmful: iron is sequestered via hepcidin-independent mechanisms (@spec:hepcidin-independent-ferroportin-blockade) and additional oral iron fuels oxidative stress and ferroptosis risk.], certainty: [Low], level: [Partial root cause])

#strong[SE] GI intolerance → standard iron GI side effects — switch to iron bisglycinate or heme iron polypeptide. No ferritin rise at 4 weeks → ferroportin blockade or hepcidin-independent iron trapping — the patient may have functional iron deficiency (Pattern 4, @spec:hepcidin-independent-ferroportin-blockade). NOTE: hepcidin is LOW in ME/CFS (@Kavyani2023Hepcidin), not high — "hepcidin blockade" is not the mechanism. The non-response IS diagnostic: the patient has functional iron deficiency (trapped iron), not simple iron deficiency — IV iron may bypass the enteral block, or iron chelation (deferiprone, @spec:deferiprone-functional-iron-deficiency) may be more appropriate if the problem is iron trapping rather than iron shortage.

#strong[W] *Mechanism:* A (iron overload if supplemented in the absence of deficiency — hemochromatosis gene carriers; ferroptosis risk if supplemented in functional iron deficiency with elevated ferritin + low TSAT). G (GI mucosal irritation with prolonged oral iron). *Protracted risk:* Very Low for genuine iron deficiency; MODERATE if supplemented in functional iron deficiency (chronic oxidative stress, lipid peroxidation, ferroptosis amplification via NTBI). *Permanent risk:* Very Low (unless undiagnosed hemochromatosis, or unless chronic iron supplementation in functional iron deficiency drives cumulative ferroptotic tissue damage). *Rechallenge:* Yes, with ferritin and TSAT monitoring. Iron deficiency must be excluded before diagnosing ME/CFS — the fatigue, cognitive dysfunction, and exercise intolerance are indistinguishable. MEASURE FULL PANEL BEFORE PRESCRIBING: serum Fe, ferritin, TSAT, sTfR, Hb, CRP. If ferritin $>$150 µg/L and TSAT $<$ 20% → functional iron deficiency → do NOT supplement oral iron; consider IV iron referral or deferiprone investigation (@spec:deferiprone-functional-iron-deficiency, prominent safety caveats apply). If ferritin $<$ 30 µg/L or TSAT $<$ 16% + normal CRP → genuine iron deficiency → supplement iron and recheck at 4 weeks.

=== Ivabradine

*Appears in:* @sec:pots-cascade Q1, cross-reference matrix.
#strong[HD] Threshold-modulatory — reduces heart rate via If channel inhibition; does not address why compensatory tachycardia is needed.


#finding(claim: [HR control without β2 blockade], explanation: [HR control without β2 blockade → rules out metabolic cost of beta-blockers. Pure If-channel blockade confirms SA node overactivation is rate-limiting, and the patient can tolerate HR reduction without β2-mediated fatigue. Patient-reported data ($n = 3{,}925$) align: ivabradine reported a significantly higher positive impact (NAS 66.8%) than beta-blockers — suggestive, though a single unblinded survey, that ivabradine may carry less fatigue burden as an HR-control probe in POTS-dominant ME/CFS @Eckey2025PatientReported.], certainty: [Medium], level: [Partial root cause])

#finding(claim: [SA node intrinsic dysfunction], explanation: [SA node intrinsic dysfunction — chronotropic incompetence, not autonomic. If ivabradine produces bradycardia without symptom improvement → the tachycardia was compensatory for low stroke volume.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Bradycardia ceiling], explanation: [Bradycardia ceiling → SA node lower limit reached before therapeutic HR is achieved — chronotropic incompetence confirmed (Pattern 4). At that point, the drug cannot lower HR further without causing symptoms. Visual phosphenes → If-current in retinal cells affected — benign, resolves with dose reduction.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (if bradycardia is excessive → cerebral hypoperfusion → PEM from ischemic stress). The If-current blockade is fully reversible. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, at lower dose. If bradycardia without symptom improvement: the diagnostic information (tachycardia was compensatory) is obtained — ivabradine is not the right drug.

=== IVIG (Intravenous Immunoglobulin)

*Appears in:* Cross-reference matrix, @spec:gastroparesis-autoimmune-ganglionic-blockade (immunotherapy response distinguishes reversible autoimmune ganglionic AChR blockade from structural gastroparesis), @subsec:gastroparesis.
Corrective — neutralizes autoantibodies + immunomodulation; does not eliminate the plasma cell source — transient effect


#finding(claim: [GPCR AAb present and rate-limiting], explanation: [GPCR AAb present and rate-limiting. IgG-mediated neutralization + immunomodulation → functional improvement confirms autoimmune mechanism. Transient response → B-cell repopulation restores AAb production.], certainty: [Low], level: [Partial root cause])

#finding(claim: [No AAb, AAb not rate-limiting, or IgG/IgM mismatch.], explanation: [No AAb, AAb not rate-limiting, or IgG/IgM mismatch.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Transient flare 48--72h], explanation: [Transient flare 48--72h → confirms AAb neutralization — immune complex formation + complement activation (Pattern 2). Flare >7 days → complement-MCAS amplification loop — C3a/C5a → mast cell degranulation → histamine, tryptase, PGD2 → further complement activation → sustained inflammatory amplification. No flare + no response → immune exhaustion (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (metabolic PEM from infusion-day energy cost + immune flare — the flare IS diagnostically useful but IS also metabolically costly) + D (immune sensitization — anti-IgA antibodies in IgA-deficient patients; complement-MCAS amplification loop that may not self-terminate). *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate. If complement-MCAS loop becomes self-sustaining, it can permanently lower the patient's baseline. *Rechallenge:* Only with mast-cell stabilization pre-treatment (ketotifen 1--2 mg BID for 2--4 weeks + aspirin (75--100 mg antiplatelet dose, the book's recorded pre-medication dose) after the three-way MCAS subtype readout (ch25 sec-10 subsec-14:218 — no single test confirms COX-1/COX-2 PGD2); aspirin pre-treatment carries the standard NSAID safety screen — NSAID-exacerbated respiratory disease, GI ulceration/bleeding, anticoagulation, platelet disorders, adolescents/Reye). Consider SCIG (subcutaneous immunoglobulin) as alternative — slower absorption, lower peak IgG, reduced complement activation. If permanent worsening: IVIG is no longer accessible — consider plasmapheresis or IA as alternatives that remove AAb without introducing exogenous IgG.

=== Ketamine (Sub-Anesthetic)

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — NMDA receptor antagonist with rapid neuroplastic effects — research-stage; not established in ME/CFS.


#finding(claim: [NMDA-mediated excitotoxicity (QUIN-driven) rate-limiting for pain and cognition], explanation: [NMDA-mediated excitotoxicity (QUIN-driven) rate-limiting for pain and cognition. Low-dose ketamine blocks NMDA receptor overactivation from quinolinic acid in the kynurenine pathway.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NMDA system not rate-limiting.], explanation: [NMDA system not rate-limiting.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Psychotomimetic reaction at 0.1 mg/kg], explanation: [Psychotomimetic reaction at 0.1 mg/kg → NMDA hypofunction — kynurenic acid dominance blocks basal NMDA tone; ketamine further reduces NMDA signaling below the threshold for normal perception (Pattern 4). Pain relief without psychotomimetic effects → QUIN-driven excitotoxicity confirmed — NMDA blockade is therapeutic, not disruptive.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (infusion-day metabolic cost + potential PEM from procedure stress), C (paradoxical — psychotomimetic reaction → traumatic psychological experience → PTSD-like chronic hypervigilance → permanently lowered PEM threshold through chronic sympathetic overactivation). *Protracted risk:* Low. *Permanent risk:* Very Low (psychological trauma from adverse reaction is the main permanent-risk pathway — rare but serious). *Rechallenge:* If psychotomimetic reaction occurred: NEVER — the NMDA hypofunction phenotype is identified, and the psychological trauma risk is unacceptable. If pain relief without psychotomimetic effects: yes, with appropriate setting and monitoring.

=== Ketotifen (Mast Cell Stabilizer)

*Appears in:* @sec:piezo2-cascade C2, @sec:gpcr-cascade I2, cross-reference matrix.
#strong[HD] Threshold-modulatory — mast cell stabilizer + H1 antagonist; prevents degranulation without addressing trigger.


#finding(claim: [Mast cell degranulation rate-limiting], explanation: [Mast cell degranulation rate-limiting. Dual mechanism — H1 antagonism + mast cell membrane stabilization — is consistent with MCAS being treatable with mast-cell-directed therapy.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Mast cells not rate-limiting], explanation: [Mast cells not rate-limiting; or IgE-driven MCAS not ketotifen-responsive. If ketotifen fails but cromolyn works → gut MCAS with differential drug sensitivity. If ketotifen fails but montelukast works → leukotrienes are dominant mediator, not histamine.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Sedation at 0.5 mg], explanation: [Sedation at 0.5 mg → histaminergic wakefulness depends on MCAS histamine release — supports MCAS histamine being load-bearing for arousal (Pattern 1). No sedation at 2 mg → CNS H1 desensitized from chronic MCAS histamine (Pattern 5). Weight gain at low dose → H1-mediated appetite regulation is histamine-dependent — is consistent with systemic MCAS (section reading rule; a single readout does not establish a systemic diagnosis).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Same as H1 Antihistamines — sedation resolves with drug clearance. Mast cell stabilization is reversible. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. The sedation threshold is diagnostic — lower dose for titration.

=== L-Carnitine

*Appears in:* @sec:wasf3-cascade D2, cross-reference matrix.
#strong[HD] Substrate-repletion — supplies carnitine for fatty acid transport into mitochondria.


#finding(claim: [FAO is functional and rate-limiting for ATP], explanation: [FAO is functional and rate-limiting for ATP. L-carnitine shuttles fatty acids into mitochondria — improvement is *consistent with* FAO being the bottleneck with an intact shuttle, and does not confirm it. The probe is logically incompatible with the Complex IV lesion it is meant to diagnose: a Complex IV defect also presents with fat oxidation that looks rate-limiting, so the mapping cannot exclude the lesion it diagnoses (ch25 sec-02 subsec-01 subsubsec-03:9). Non-response does not exclude mitochondrial dysfunction.], certainty: [Low], level: [Partial root cause])

#finding(claim: [FAO not bottleneck], explanation: [FAO not bottleneck — PDH/ETC defect dominates. If carnitine fails but CoQ10 works → the bottleneck is ETC, not FAO.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Worsening of fatigue], explanation: [Worsening of fatigue → lipid peroxide production — FAO is functional but ETC downstream is blocked; fatty acid oxidation produces ROS without ATP (Pattern 5). Try NAC first to boost glutathione before re-challenging carnitine — if NAC prevents the worsening, it confirms lipid peroxide was the mechanism.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Paradoxical worsening (Pattern 5) identifies the FAO-to-ETC bottleneck — diagnostic, not harmful. See Mitochondrial Supplements group entry for combined analysis. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable after two screens — the book's supplement chapter records the interaction one directionally ("carnitine may potentiate warfarin", ch31:1335); product-monograph literature reports INR change in both directions — the label is not in this book's bibliography, so the both-directions scope is the book's reading, and levothyroxine users need thyroid-function monitoring (ch31:485); with those managed, NAC pre-treatment may prevent lipid-peroxide worsening and unmask the therapeutic benefit.

=== L-DOPA / Carbidopa

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — dopamine precursor compensating for deficient DA synthesis; peripheral decarboxylase inhibitor limits systemic effects.


#finding(claim: [DA synthesis is the bottleneck], explanation: [DA synthesis is the bottleneck — AADC functional, substrate-limited. If L-DOPA works → the lesion is upstream of AADC (tyrosine hydroxylase, GTP cyclohydrolase, or substrate). If pramipexole worked but L-DOPA didn't → the DA system works postsynaptically but synthesis is not the bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Lesion not at DA synthesis], explanation: [Lesion not at DA synthesis — postsynaptic D2/D3 absent or desensitized, or non-dopaminergic. If L-DOPA fails but methylphenidate works → presynaptic release is intact but synthesis is not the bottleneck (DAT-mediated recycling is dominant).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Nausea/OH at 1/4 standard tablet], explanation: [Nausea/OH at 1/4 standard tablet → D2 supersensitivity in area postrema and vasculature (Pattern 1) — same supersensitivity pattern as pramipexole and aripiprazole. No benefit at full dose → lesion is not at DA synthesis (Pattern 5). Dyskinesia at low dose → DA receptor supersensitivity with postsynaptic hypersensitivity.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (metabolic cost of increased dopaminergic tone — modest compared to stimulants because L-DOPA does not reverse DAT or block reuptake), E (withdrawal after chronic use — DA synthesis downregulation). *Protracted risk:* Low. *Permanent risk:* Very Low. Unlike amphetamines, L-DOPA does not deplete VMAT2 (it loads vesicles, doesn't empty them). *Rechallenge:* Yes, at microdoses (1/8--1/4 tablet) with carbidopa to prevent peripheral conversion.

=== Lamotrigine

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — voltage-gated Na⁺ channel inhibitor reducing neuronal hyperexcitability; does not address what creates it.


#finding(claim: [Voltage-gated sodium channel-mediated glutamate release rate-limiting for neuropathic pain and sensory hypersensitivity], explanation: [Voltage-gated sodium channel-mediated glutamate release rate-limiting for neuropathic pain and sensory hypersensitivity. Lamotrigine stabilizes presynaptic Na⁺ channels → reduced glutamate release → improvement confirms glutamatergic hyperexcitability is the dominant pain pathway.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Glutamatergic hyperexcitability not rate-limiting], explanation: [Glutamatergic hyperexcitability not rate-limiting. If lamotrigine fails but gabapentin works → the pain is α2δ-Ca²⁺ channel-mediated, not Na⁺ channel-mediated. If lamotrigine fails but LDN works → the pain is microglial/TLR4-mediated, not synaptic.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Rash at subtherapeutic dose (25 mg)], explanation: [Rash at subtherapeutic dose (25 mg) → risk of Stevens-Johnson syndrome — the slow titration is mandatory; rash at low dose is the canary (Pattern A). Worsening of brain fog → reduced glutamate release suppresses already-deficient glutamatergic cognition — confirms the cognitive lesion is glutamate-deficient, not glutamate-toxic (Pattern 4). This is the same principle as memantine — both unmask a glutamate-deficient cognitive network.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (Stevens-Johnson syndrome — rare but potentially fatal; risk highest in first 8 weeks, especially with rapid titration). *Protracted risk:* Low. *Permanent risk:* Very Low (SJS is rare; slow titration reduces risk to near zero). *Rechallenge:* Never if rash with fever or mucosal involvement occurred — SJS/TEN risk confirmed; lamotrigine permanently contraindicated. If brain fog worsening only: reduced glutamate release confirmed as the mechanism — the cognitive lesion is glutamate-deficient; lamotrigine is the wrong probe (diagnostic done). Slow titration (25 mg every 2 weeks) mandatory — rapid titration increases SJS risk.

=== Larazotide

*Appears in:* Cross-reference matrix Group B.
Corrective — zonulin antagonist reducing intestinal permeability; if leaky gut drives inflammation, targets a structural barrier defect — research-stage


#finding(claim: [Zonulin-mediated intestinal permeability rate-limiting for metabolic endotoxemia and systemic inflammation], explanation: [Zonulin-mediated intestinal permeability rate-limiting for metabolic endotoxemia and systemic inflammation. Larazotide blocks zonulin → tight junction closure → reduced LPS translocation → improvement is consistent with gut barrier dysfunction contributing to systemic inflammation (it does not establish it as the source — section reading rule).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Zonulin-mediated permeability not the dominant contributor], explanation: [Zonulin-mediated permeability is not the dominant contributor on this patient's readouts — stated as a dominance finding, not an exclusion (the null does not exclude a contributing role). If larazotide fails but low-FODMAP works → consistent with fermentation being the dominant contributor (a different-agent response narrows the differential; it does not exclude a permeability component). If larazotide fails but cromolyn works → consistent with mast cells as a gut driver rather than zonulin-mediated permeability as the dominant one.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — zonulin antagonist with local gut action; minimal systemic absorption. No systemic side effects recorded in the sources this entry cites (the W field records no completed ME/CFS safety data). The null response is the diagnostic output — consistent with zonulin-mediated permeability not being the dominant mechanism (it does not exclude a contributing role; a null from an investigational agent with no stated exposure control is also compatible with inadequate exposure).

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Locally-acting tight junction regulator without systemic absorption. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable — an investigational agent with no completed ME/CFS safety data; the diagnostic readout for zonulin-mediated gut permeability is low-risk but not zero-risk (unstudied long-term exposure). Investigational status limits access. The null is consistent with zonulin-mediated permeability not being the dominant mechanism — it does not exclude a contributing role (a null is the probe's readout, not risk-free evidence).

=== LDN (Low-Dose Naltrexone)

*Appears in:* @sec:trpm3-cascade A2, @sec:microglial-cascade K2d, @sec:innate-immune-hyperactivation-cascade U3, @sec:dopamine-convergence, cross-reference matrix. #emph[Clinical reference:] Chapter @ch:medication-response-reference, LDN section — response interpretation, side effects per dose zone, combination inference, dose-dependent differential.
#strong[HD] Mixed — Restorative (TRPM3 Ca²⁺ influx restoration at 3.0–4.5 mg) + Corrective (TLR4/Nrf2 hormetic anti-inflammatory priming at 0.5–1.5 mg + compensatory endorphin upregulation at 1.5–3.0 mg). Dose-dependent: higher doses are more restorative; lower doses are threshold-modulatory/corrective.


*Dose-response structure:* LDN targets four mechanisms with non-overlapping dose optima — TLR4 hormetic window (Nrf2-mediated microglial M1→M2 priming peaking at 0.5--1.5 mg), opioid compensatory upregulation (endorphin ceiling at 1.5--3.0 mg), TRPM3 calcium flux restoration (possibly requiring 3.0--4.5 mg), and orexin disinhibition (tracking TLR4 microglial effects in hypothalamus). Dose-finding is therefore diagnostic: a patient whose optimal dose is 0.5--1.5 mg has TLR4/Nrf2 as the dominant therapeutic mechanism; a patient needing 3.0--4.5 mg has TRPM3 as dominant. @Calabrese2021Nrf2 @Kucic2021LDNmicroglia @Dara2023 @Toljan2018

*Dose-response diagnostic logic:*
- Benefit peaks at 0.5--1.5 mg and declines at 3.0--4.5 mg → TLR4 hormetic window is the dominant mechanism. Microglial Nrf2 reserve is narrow — this patient will likely show narrow hormetic windows for other Nrf2-activating drugs (sulforaphane, lithium). Neuroinflammation is confirmed but the anti-inflammatory benefit requires the priming-toxicity balance, not maximal TLR4 blockade.
- Benefit monotonic up to 4.5 mg with no decline → TRPM3 or endorphin mechanism is dominant (opioid compensatory ceiling not yet reached). This patient may tolerate well above 4.5 mg but risks catastrophic inversion at the μ-blockade threshold (approximately 50 mg).
- Benefit plateau from 1.5 mg upward → endorphin ceiling reached early; further dose escalation adds nothing. Try dropping to 1.5 mg — if benefit is preserved, the therapeutic mechanism is opioid compensatory, not TRPM3.
- No dose matters (equivalent benefit at all doses or no benefit at any dose) → either LDN effective via a saturating mechanism (receptor reserve high) or LDN ineffective for this patient.
- Worsening at 0.5 mg (paradoxical reactor) → opioid systems critically load-bearing for mood/pain homeostasis; avoid all opioid-modulating drugs.

#finding(claim: [Channelopathy rate-limiting], explanation: [Channelopathy rate-limiting — TRPM3 dysfunction confirmed. TLR4 antagonism on microglia → reduced neuroinflammation. Combined with clinical improvement across multiple domains (pain, cognition, PEM) suggests TRPM3/TLR4 pathway is dominant.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Patient-reported symptom profile — LDN does not improve POTS], explanation: [Patient-reported symptom profile: in a $n = 3{,}925$ survey, LDN improved fatigue (41.5%), PEM (33.2%), and brain fog (42.3%) but did NOT improve POTS @Eckey2025PatientReported. Differential implication: a POTS-dominant patient whose fatigue/brain fog persists on LDN may still be improving on LDN-targeted axes (immune/TLR4) while the POTS component — mechanistically distinct — requires autonomic/hemodynamic targeting (see @sec:pots-cascade). LDN non-response for POTS symptoms must NOT be read as overall LDN failure.], certainty: [Medium], level: [Partial root cause])

#finding(claim: [SE Dose-dependent mechanism identification], explanation: [SE Dose-dependent mechanism identification: the dose at which benefit peaks reveals which target is rate-limiting. 0.5--1.5 mg peak → TLR4/Nrf2 hormetic window dominant. 3.0--4.5 mg peak → TRPM3 restoration dominant. Benefit lost on dose increase within LDN range → hormetic window crossed; the inversion point measures Nrf2 transcriptional reserve.], certainty: [Low], level: [Partial root cause])

#finding(claim: [TRPM3 absent, non-responsive, or not rate-limiting], explanation: [TRPM3 absent, non-responsive, or not rate-limiting. If LDN fails but aripiprazole works → DA-specific lesion, not TRPM3. If LDN fails but IVIG works → AAb-driven, not TLR4-driven. *Critical:* non-response when only high doses (3.0--4.5 mg) were trialled is uninterpretable — the TLR4/Nrf2 hormetic window (0.5--1.5 mg) may be the patient's therapeutic range and was never tested. Non-response cannot be concluded unless both the low-dose window and the 3.0--4.5 mg range have been trialled.], certainty: [Low], level: [Partial root cause])

*Dose-specific side effects (diagnostic):*
#finding(claim: [Systemic sickness (malaise, flu-like, nausea) at a specific dose, absent below], explanation: [Systemic sickness (malaise, flu-like, nausea) at a specific dose, absent below → within-range hormetic crossing. TLR4 blockade threshold crossed between tolerated dose and sickness dose → Nrf2-mediated M2 microglial programme collapses → M1 reversion → cytokine surge. The inversion dose identifies the patient's TLR4 hormetic ceiling. Narrow window (sickness at 4.5 mg in a patient fine at 4.0 mg) → Nrf2 reserve is narrow, consistent with the tipping-point being near-maximal TLR4 blockade. Broad window (sickness only at 4.5 mg, fine at all lower doses) → Nrf2 reserve adequate but TLR4 signal is strong. Sickness at 1.5 mg → very narrow reserve; patient may need 0.5 mg.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GI-predominant nausea without systemic sickness], explanation: [GI-predominant nausea without systemic sickness → gut enteric TLR4 blockade dominates. Enteric glia express TLR4; first-pass gut concentration may exceed CNS concentration. Split dosing or transdermal LDN bypasses gut first-pass — if nausea resolves on transdermal → gut-localized. If nausea persists → CNS-mediated TLR4 threshold crossed.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Sedation at 0.5--1.5 mg (especially at initiation)], explanation: [Sedation at 0.5--1.5 mg (especially at initiation) → orexin critically low — opioid blockade further suppresses already-low orexin (Pattern 1). Sedation resolving after 2--4 weeks → endorphin compensation restabilized orexin — functional orexin reserve confirmed. Persistent sedation → structural orexin deficit.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Dysphoria/depression at any dose], explanation: [Dysphoria/depression at any dose → opioid-dependent mood regulation — paradoxical reactor phenotype identified (Pattern 2). Permanent trait: avoid all opioid-modulating drugs (naltrexone, naloxone, buprenorphine, tramadol, tapentadol). Occurs at any dose, including 0.5 mg — this is pharmacodynamic, not dose-rate-dependent.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Vivid dreams/nightmares], explanation: [Vivid dreams/nightmares → REM disinhibition from opioid blockade — confirms opioid tone was suppressing REM. Switch to morning dosing if sleep disruption unacceptable (concedes endorphin upregulation benefit, preserves TLR4/TRPM3).], certainty: [Low], level: [Partial root cause])

#strong[SE5] No side effects at any dose up to 4.5 mg + no therapeutic benefit → none of LDN's four receptor targets (TLR4, TRPM3, opioid, orexin) produced any perceptible signal. Strong null — these systems are not rate-limiting. But requires that ALL dose zones were tested.

#strong[W] *Mechanism:* C (paradoxical — opioid blockade unmasks severe endogenous opioid deficit → depressive episode → secondary HPA stress cascade → sustained mood disturbance). *Protracted risk:* Low. *Permanent risk:* Very Low (the most plausible permanent pathway is psychological trauma from severe adverse reaction, not pharmacodynamic damage). *Rechallenge:* Never if psychiatric reaction occurred — the paradoxical reactor phenotype for opioid systems is a permanent trait. The patient should avoid all opioid-modulating medications (naltrexone, naloxone, buprenorphine, tramadol, tapentadol). If LDN was tolerated but not therapeutic: the null diagnostic information is obtained; no rechallenge needed unless dosing window was incorrect.

=== LDN + Aripiprazole (Combo)

*Appears in:* Cross-reference matrix Group A.
#strong[HD] Mixed — LDN: Restorative/TRPM3 + Corrective/TLR4-endorphin. Aripiprazole: Threshold-modulatory/microglial. Complementary targets on same cell population.


#finding(claim: [Neuroinflammation + DA deficiency are independent co-rate-limiting mechanisms], explanation: [Neuroinflammation + DA deficiency are independent co-rate-limiting mechanisms. If the combination produces greater improvement than either alone → dual-pathway convergence confirmed — TLR4-microglial + D2/D3 are separate bottlenecks that reinforce each other.], certainty: [Low], level: [Partial root cause])

#finding(claim: [If LDN produced a dose-specific ceiling signal (sickness at 4.5 mg) with no therapeutic window at any tested dose, but LDA produces sharp...], explanation: [If LDN produced a dose-specific ceiling signal (sickness at 4.5 mg) with no therapeutic window at any tested dose, but LDA produces sharp threshold benefit (PEM protection at 1 mg, absent at 0.5 mg) → microglial involvement confirmed by two independent probes on the same cell population, but the therapeutically accessible receptor is D2, not TLR4. LDN's ceiling proves receptor engagement: the microglial TLR4 population is present and functional. But the hormetic collapse (sickness at 4.5 mg) occurred before any therapeutic window appeared — TLR4 blockade cannot produce benefit in this patient because the ceiling precedes the window. LDA's sharp threshold independently confirms the same microglial population is D2-responsive. The asymmetry — TLR4 has a ceiling with no window, D2 has a window with no ceiling below 2 mg — IS the diagnostic signal. This pattern excludes TLR4 as a therapeutic target while confirming D2 as the dominant microglial activation pathway. It is stronger evidence than simple LDN non-response, which could reflect inadequate dose-range testing or receptor inaccessibility rather than true mechanism exclusion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [If additive only (combo benefit = LDN + aripiprazole individually)], explanation: [If additive only (combo benefit = LDN + aripiprazole individually) → shared pathway — LDN reduces microglial TNF-α → partially restores DA synthesis; aripiprazole works downstream on D2/D3. No synergy means the pathways converge on the same node, not independent.], certainty: [Low], level: [Partial root cause])

#finding(claim: [If LDN alone causes sedation and aripiprazole alone causes akathisia but combo neutralizes both], explanation: [If LDN alone causes sedation and aripiprazole alone causes akathisia but combo neutralizes both → cross-modulation: LDN suppresses microglial D2/D3 overactivation; aripiprazole stabilizes DA tone that LDN's opioid blockade destabilized. If combo worsens both → antagonistic interaction — opioid blockade + D2/D3 partial agonism produces dysphoric dopaminergic-opioid imbalance (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* Same as individual agents (C for LDN, A+C+D for aripiprazole). The combination risk is additive, not synergistic — each drug's worsening risk is independent. *Protracted risk:* Low--Moderate (aripiprazole component). *Permanent risk:* Low. *Rechallenge:* If each alone was tolerated but combo failed → trial separately; the combination antagonism is pharmacokinetic or receptor-level, not permanent.

=== LDN + Midodrine (Combo)

*Appears in:* Cross-reference matrix Group A.
#strong[HD] Mixed — LDN: Restorative/TRPM3 + Corrective/TLR4. Midodrine: Threshold-modulatory/vasoconstriction. Parallel targeting of neuroinflammation + orthostatic intolerance.


#finding(claim: [Both TLR4/TRPM3 + α1 adrenergic are rate-limiting simultaneously], explanation: [Both TLR4/TRPM3 + α1 adrenergic are rate-limiting simultaneously. Parallel system dysfunction confirmed — autoimmune/inflammatory + autonomic.], certainty: [Low], level: [Partial root cause])

#finding(claim: [If each alone works but combo fails], explanation: [If each alone works but combo fails → pharmacodynamic antagonism (midodrine pressor effect counteracted by pyridostigmine bradycardia if also on pyridostigmine). Not a class effect — identify the specific antagonist drug.], certainty: [Low], level: [Partial root cause])

#finding(claim: [If midodrine's HTN ceiling is lowered by LDN], explanation: [If midodrine's HTN ceiling is lowered by LDN → LDN is reducing sympathetic outflow (unexpected — possibly through orexin-mediated sympathetic suppression). If LDN's therapeutic window narrows on midodrine → BP changes alter LDN's CNS penetration (theoretical).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* Same as individual agents. The combination does not introduce new mechanisms. *Protracted risk:* Low. *Permanent risk:* Very Low. *Rechallenge:* Yes — trial each alone first to confirm individual benefit before combining. If combo fails due to antagonism, identify and remove the antagonist drug.

=== Levetiracetam

*Appears in:* Cross-reference matrix Group A.
#strong[HD] Threshold-modulatory — SV2A binding modulating neurotransmitter release; empirical in CNS hyperexcitability.


#finding(claim: [PEM is a kindling/neuroplastic process], explanation: [PEM is a kindling/neuroplastic process — SV2A binding reduces PEM frequency. Levetiracetam's anti-kindling mechanism confirms PEM has a neuroplastic sensitization component.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Kindling not SV2A-mediated], explanation: [Kindling not SV2A-mediated; or PEM is metabolic, not neuroplastic. If levetiracetam fails but mitochondrial supplements work → PEM is metabolic (ETC, PDH), not neuroplastic kindling.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Psychiatric symptoms at low dose], explanation: [Psychiatric symptoms at low dose → limbic DA/5-HT reserve minimal — SV2A modulation unmasks limbic dopamine/serotonin insufficiency (Pattern 4). Sedation at low dose → cortical hypometabolism — SV2A binding reduces already-low cortical synaptic activity. No effect → PEM is not neuroplastic (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — psychiatric adverse effects from SV2A modulation in a system with minimal monoamine reserve). These resolve with drug clearance. *Protracted risk:* Low. *Permanent risk:* Very Low. *Rechallenge:* If psychiatric reaction at low dose: do NOT rechallenge — the limbic system's monoamine reserve is critically low. If no effect: diagnostic done — PEM is not kindling-mediated; no rechallenge needed.

=== Lion's Mane (Hericium erinaceus)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — NGF/BDNF induction supporting neuronal health — research-stage; limited ME/CFS evidence.


#finding(claim: [NGF-mediated neurogenesis/nerve repair rate-limiting for cognitive dysfunction and peripheral neuropathy], explanation: [NGF-mediated neurogenesis/nerve repair rate-limiting for cognitive dysfunction and peripheral neuropathy. Lion's Mane stimulates NGF synthesis → improved cognition and reduced neuropathic symptoms confirms the lesion is neurotrophin-deficient and NGF-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Neurotrophin deficiency absent], explanation: [Neurotrophin deficiency absent; or NGF pathway is intact but the lesion is structural (axon loss, not trophic factor deficiency). If Lion's Mane fails but donepezil works → the cognitive lesion is cholinergic, not neurotrophin-mediated.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated. Rare allergic sensitivity in those with mushroom allergy. No specific ME/CFS diagnostic side effects. The null is non-informative given variable extract standardization.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Medicinal mushroom supplement. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Extracts standardized to erinacines (mycelium) and hericenones (fruiting body) may have differential NGF-stimulating potency — standardization variability is a confound for null interpretation.

=== Lithium (Low-Dose)

*Appears in:* @sec:trpm3-cascade A1, cross-reference matrix.
Corrective — GSK-3β inhibition → Nrf2 nuclear localization + IMPase/inositol depletion + mTORC1 modulation; triple mechanism


#finding(claim: [PIP2 depletion rate-limiting], explanation: [PIP2 depletion rate-limiting. Lithium inhibits IMPase → increases PIP2 availability → improves GPCR signaling. Confirms GPCR AAb are upstream and PIP2 is the bottleneck — the Gq/11 → PLC → PIP2 → TRPM3 pathway is intact but PIP2-depleted.], certainty: [Low], level: [Partial root cause])

#finding(claim: [PIP2 not bottleneck], explanation: [PIP2 not bottleneck. Lesion is downstream of PIP2 (channel defect is PIP2-independent) or the GPCR AAb are not rate-limiting.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Polydipsia/polyuria at 2 mg], explanation: [Polydipsia/polyuria at 2 mg → occult nephrogenic diabetes insipidus — ADH receptor or aquaporin dysfunction confirmed (Pattern 3). Tremor at 2 mg → cerebellar NE sensitivity — lithium unmasks noradrenergic tremor pathway at a dose far below the standard psychiatric tremor threshold.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (nephrogenic DI from chronic lithium → aquaporin-2 downregulation), G (cumulative nephrotoxicity at standard psychiatric doses — far above the ME/CFS probe dose of 1--5 mg). At low-dose (1--5 mg), these risks are theoretical. *Protracted risk:* Very Low. *Permanent risk:* Very Low at low dose. *Rechallenge:* Yes, with monitoring of urine output and renal function. The low-dose probe (1--5 mg) carries orders of magnitude less risk than standard psychiatric doses (600--1200 mg).

=== LLLT (Low-Level Laser Therapy / Photobiomodulation)

*Appears in:* Cross-reference matrix Group C.
Corrective — cytochrome c oxidase photostimulation enhancing ATP production — research-stage


#finding(claim: [Cytochrome c oxidase photostimulation rate-limiting for mitochondrial function], explanation: [Cytochrome c oxidase photostimulation rate-limiting for mitochondrial function. LLLT delivers red/NIR light → photon absorption by Complex IV → increased electron transport → improved ATP production confirms the ETC bottleneck is photostimulable.], certainty: [Low], level: [Partial root cause])

#finding(claim: [ETC not photostimulable], explanation: [ETC not photostimulable — the lesion is structural (Complex IV protein loss), not functional. If LLLT fails but CoQ10 works → the bottleneck is upstream (Complex I--III shuttle), not Complex IV.], certainty: [Low], level: [Partial root cause])

#strong[SE] No objective response → null non-informative given limited evidence base and variable device parameters (wavelength, fluence, treatment site). The null is often a device/dosing confound, not a mechanism exclusion.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Non-ionizing radiation; no thermal tissue damage at therapeutic fluences. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. The evidence base in ME/CFS is limited — the diagnostic value is low compared to mitochondrial cofactor supplementation. If positive: Complex IV photostimulable lesion confirmed. If null: confounded by device parameters and dosing.

=== Lorazepam

*Appears in:* Cross-reference matrix, sleep cascade sections.
#strong[HD] Symptomatic — GABA-A potentiation (intermediate half-life); suppresses symptoms — dependence risk.


#finding(claim: [GABA-A-mediated acute anxiety or sleep initiation rate-limiting], explanation: [GABA-A-mediated acute anxiety or sleep initiation rate-limiting. Lorazepam's intermediate half-life (10--20h) and absence of active metabolites makes it pharmacokinetically cleaner than diazepam or clonazepam — preferred for diagnostic GABA-A probes.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GABA-A not rate-limiting], explanation: [GABA-A not rate-limiting. If lorazepam works for anxiety but zolpidem doesn't for sleep → non-α1 GABA-A subtypes are the dominant lesion. Lorazepam engages all GABA-A subtypes (pan-GABA-A), distinguishing from α1-selective Z-drugs.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Paradoxical excitation], explanation: [Paradoxical excitation → chloride gradient inversion (Pattern 2) — same as all benzodiazepines. Cognitive impairment at low dose (0.5 mg) → GABA-A-dependent cognition is load-bearing — the patient's cognitive network is GABA-A-dependent; further potentiation suppresses already-low glutamatergic tone (Pattern 4). Amnesia at therapeutic dose → hippocampal GABA-A supersensitivity.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal after chronic use — shorter withdrawal than clonazepam due to shorter half-life but still significant), H (PMC — anxiolysis masks anxiety-driven PEM warning). *Protracted risk:* Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, as a diagnostic probe with planned discontinuation. Lorazepam is the preferred benzodiazepine for diagnostic GABA-A probing — no active metabolites (safe in hepatic impairment), shorter half-life than diazepam/clonazepam, easier to discontinue. Chronic use still carries benzodiazepine dependence risk — the diagnostic probe should be converted to a taper plan from day 1.

=== Losartan

*Appears in:* Cross-reference matrix Group B.
#strong[HD] Threshold-modulatory — ARB reducing angiotensin II-mediated vasoconstriction and inflammation; modulates one arm of the RAAS.


#finding(claim: [Angiotensin II AT1R-mediated pathology rate-limiting], explanation: [Angiotensin II AT1R-mediated pathology rate-limiting — RAAS dysregulation with TGF-β overproduction. Losartan blocks AT1R → reduced TGF-β signaling + vasodilation → improvement confirms AT1R-driven TGF-β overproduction is the dominant fibrotic/inflammatory pathway.], certainty: [Low], level: [Partial root cause])

#finding(claim: [AT1R-TGF-β axis not rate-limiting], explanation: [AT1R-TGF-β axis not rate-limiting. If losartan fails but beta-blockers work → HR control is dominant, not AT1R-TGF-β. If losartan fails but fludrocortisone works → hypovolemia is dominant; AT1R blockade is irrelevant.], certainty: [Low], level: [Partial root cause])

#finding(claim: [BP crash at 12.5 mg], explanation: [BP crash at 12.5 mg → RAAS-dependent BP — the patient's orthostatic tolerance is entirely AT1R-mediated; angiotensin II vasoconstriction is load-bearing (Pattern 1). The BP crash IS diagnostic: it confirms AT1R dependence; RAAS blockade is contraindicated. No BP change → RAAS not load-bearing for BP — AT1R blockade is safe (Pattern 5). AKI → renal perfusion AT1R-dependent — unmasks occult renal artery stenosis (Pattern F).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (hypotension → cerebral hypoperfusion in POTS patients with borderline cerebral perfusion), F (unmasking occult renal artery stenosis → AKI). *Protracted risk:* Very Low. *Permanent risk:* Very Low (AKI reversible if caught early; hypotension resolves with drug clearance). *Rechallenge:* Yes, at 6.25 mg with orthostatic BP and renal function monitoring. If BP crash: AT1R-dependent BP confirmed — diagnostic; the RAAS is load-bearing; avoid all RAAS blockers. If BP stable: trial for TGF-β anti-fibrotic effect with ongoing monitoring.

=== Low-Dose IL-2

*Appears in:* Cross-reference matrix Group A.
Corrective — expands regulatory T cells; if autoantibodies fall, Treg deficiency was permissive — research-stage


#finding(claim: [Treg deficiency drives autoimmunity], explanation: [Treg deficiency drives autoimmunity — Treg-suppressible pathology confirmed. Low-dose IL-2 preferentially expands Tregs (CD4+CD25+FoxP3+), suppressing autoimmune effector T cells. Improvement confirms Treg-population-driven autoimmunity.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Tregs not rate-limiting], explanation: [Tregs not rate-limiting — B-cell-driven or Treg-resistant autoimmunity, or non-immune pathology. If low-dose IL-2 fails but rituximab works → B-cell-driven, not Treg-driven.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Flare at 24--48h], explanation: [Flare at 24--48h → effector T-cell activation precedes Treg expansion — confirms the immune system is competent and T-cell-mediated autoimmunity is present (Pattern 2). No flare + no improvement → Tregs not the bottleneck — immune exhaustion or non-T-cell pathology (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* D (effector T-cell flare → temporary autoimmune exacerbation → if severe, can trigger PEM cascade while awaiting Treg expansion). The flare is expected and diagnostic, but it is metabolically costly. *Protracted risk:* Low. *Permanent risk:* Very Low. The flare resolves with Treg expansion (peak at 5--7 days post-dose). *Rechallenge:* Yes, if flare was mild and diagnostic. If flare was severe (prolonged PEM, functional decline): the Treg expansion window is too slow relative to the effector T-cell activation — low-dose IL-2 is inaccessible for this patient.

=== Lumbrokinase

*Appears in:* Cross-reference matrix Group A.
Corrective — fibrinolytic enzyme degrading fibrin microthrombi — research-stage; limited quality control.

*Status of the target.* The burden this enzyme is meant to remove has not been shown to be in excess: a controlled count in 151 never-hospitalised Long COVID participants found microaggregate number, area and fibrin fibre density comparable to recovered controls, with normal D-dimer, PAI-1 and fibrinogen @Fraser2026LCcoagulation. No controlled trial has tested lumbrokinase or any fibrinolytic enzyme in ME/CFS, and the bleeding risk is real at fibrinolytic doses. The differential below therefore remains a research instrument, not a basis for prescribing.


#finding(claim: [Fibrinolytic-accessible microclot pathology rate-limiting], explanation: [Fibrinolytic-accessible microclot pathology rate-limiting. Lumbrokinase directly degrades fibrin and fibrinogen — improvement confirms fibrin is the dominant structural component of microclots and is lumbrokinase-sensitive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Microclot fibrin not lumbrokinase-sensitive], explanation: [Microclot fibrin not lumbrokinase-sensitive; or fibrinolytic resistance. If lumbrokinase fails but nattokinase works → the fibrinolytic enzyme specificity matters — different cleavage sites, different fibrinolytic profile. If lumbrokinase fails but apixaban works → the microclot formation rate (coagulation) exceeds the fibrinolytic capacity — anticoagulation is needed, not fibrinolysis.], certainty: [Low], level: [Partial root cause])

#strong[SE] Bleeding at fibrinolytic dose → hemostatic reserve narrow — the patient's coagulation system is already near the bleeding threshold; microclots may be compensatory (Pattern 4). No bleeding at therapeutic dose → platelet count and coagulation intact (Pattern 5).

#strong[W] *Mechanism:* A (fibrinolysis → bleeding risk — clinically significant at supratherapeutic doses or in patients with pre-existing coagulopathy). *Protracted risk:* Very Low. *Permanent risk:* Very Low (unless intracranial or GI hemorrhage — rare). *Rechallenge:* Yes, with monitoring for bleeding. Stop 1--2 weeks before surgery or dental procedures. If bleeding at standard dose: the hemostatic threshold is confirmed — dose reduction; the microclot pathology may require a gentler fibrinolytic approach.

=== Luteolin

*Appears in:* @sec:microglial-cascade K1, cross-reference matrix.
#strong[HD] Threshold-modulatory — mast cell stabilizer with BBB penetration; implicates CNS mast cells if benefit beyond quercetin.


#finding(claim: [Mast cell degranulation and microglial activation rate-limiting], explanation: [Mast cell degranulation and microglial activation rate-limiting — dual mast-cell and microglial stabilization. Luteolin inhibits mast cell degranulation and microglial activation → improvement in brain fog + MCAS symptoms confirms the mast-cell-microglial axis is dominant.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Mast cells and microglia not luteolin-responsive], explanation: [Mast cells and microglia not luteolin-responsive. If luteolin fails but ketotifen works → mast cells are rate-limiting but luteolin's mast-cell stabilization is insufficient. If luteolin fails but LDN works → microglial TLR4 is the dominant pathway.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — flavonoid supplement. Liposomal luteolin preferred for CNS penetration — non-liposomal form may produce false negative for brain fog due to limited BBB penetration. The liposomal vs non-liposomal difference is diagnostic: if liposomal works but non-liposomal doesn't → the lesion is CNS (requires BBB penetration); if both fail → mast-cell-microglial axis not rate-limiting.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Flavonoid supplement. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Combined with quercetin (for CD38 inhibition) and PEA (for PPAR-α microglial modulation), luteolin is part of a multi-target microglial/mast-cell probe. Use liposomal formulation for CNS penetration.

=== Lysine

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion — amino acid supporting collagen synthesis — research-stage.


#finding(claim: [Arginine-competitive herpesvirus replication rate-limiting], explanation: [Arginine-competitive herpesvirus replication rate-limiting. Lysine competes with arginine for cellular uptake → reduced intracellular arginine → reduced viral replication. Improvement during lysine loading confirms herpesvirus replication is active and arginine-dependent.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Herpesvirus not active], explanation: [Herpesvirus not active; or viral replication is arginine-independent (or the arginine pool is so large that lysine competition is insignificant). If lysine fails but acyclovir works → viral replication confirmed but direct antiviral required; competitive arginine antagonism insufficient.], certainty: [Low], level: [Partial root cause])

#strong[SE] GI upset at high dose (3+ g/day) → standard amino acid osmotic GI effect. No diagnostic-specific side effects for ME/CFS.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Dietary amino acid. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Lysine is a low-potency antiviral — the null response does not exclude herpesvirus reactivation (acyclovir/valacyclovir may be needed to achieve sufficient antiviral effect). The arginine-lysine competition ratio is the relevant variable — high-arginine diet may undermine lysine's efficacy.

=== Magnesium

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion — repletes magnesium if deficient; supports enzyme function and neuronal signaling.


#finding(claim: [Magnesium deficiency rate-limiting for ATP-dependent enzymes, muscle function, and sleep], explanation: [Magnesium deficiency rate-limiting for ATP-dependent enzymes, muscle function, and sleep. Magnesium repletion restores enzyme cofactor function — improvement confirms magnesium deficiency was a correctable lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Magnesium not rate-limiting], explanation: [Magnesium not rate-limiting. Serum Mg normal + no improvement → fatigue is not Mg-mediated. RBC Mg may be low despite normal serum Mg — functional magnesium deficiency.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Diarrhea at therapeutic dose], explanation: [Diarrhea at therapeutic dose → magnesium osmotic GI effect — the GI ceiling (usually 300--400 mg/day of certain salts) prevents therapeutic dosing (Pattern 4). Switch to Mg glycinate (less GI effect, better absorption) — if tolerated, confirms the GI ceiling was salt-specific. Sedation → Mg is an NMDA antagonist and GABA-A potentiator — confirms NMDA overactivity is dominant (Pattern 1).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Essential mineral. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Mg glycinate, threonate, or malate preferred over oxide or citrate for GI tolerability. Mg threonate specifically crosses BBB — preferred for cognitive symptoms. The GI ceiling identifies which salt form and dose is tolerable — diagnostic for the patient's Mg absorption capacity.

=== Maraviroc

*Appears in:* Cross-reference matrix Group B.
Corrective — CCR5 antagonist; if CCR5-mediated inflammatory cell trafficking drives neuroinflammation, targets a specific chemokine pathway — research-stage


#finding(claim: [CCR5-mediated monocyte chemotaxis rate-limiting for neuroinflammation], explanation: [CCR5-mediated monocyte chemotaxis rate-limiting for neuroinflammation. Maraviroc blocks CCR5 → prevents monocyte migration into inflamed CNS tissue → improvement confirms monocyte-driven neuroinflammation is the dominant CNS pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [CCR5 not rate-limiting], explanation: [CCR5 not rate-limiting. If maraviroc fails but LDN works → microglial TLR4 activation (resident microglia, not infiltrating monocytes) is dominant. If maraviroc fails but minocycline works → microglial suppression is needed regardless of CCR5 status.], certainty: [Low], level: [Partial root cause])

#strong[SE] Hepatotoxicity → standard CCR5 antagonist class effect. Minimal other side effects — CCR5 blockade is tolerated (CCR5-Δ32 homozygotes are healthy). The hepatotoxicity is not diagnostically useful for ME/CFS — standard monitoring required.

#strong[W] *Mechanism:* A (hepatotoxicity). *Protracted risk:* Low. *Permanent risk:* Very Low (hepatotoxicity reversible if caught early). *Rechallenge:* Only if CCR5-driven monocyte pathology is confirmed by prior response and no hepatotoxicity. LFT monitoring mandatory. Maraviroc + pravastatin combination (as tested in Long COVID) targets dual monocyte-endothelial axis — monocyte migration (maraviroc) + endothelial inflammation (pravastatin).

=== MBSR (Mindfulness-Based Stress Reduction)

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — modulates stress response and pain perception; adjunctive, not disease-modifying.


#finding(claim: [Stress-driven sympathetic overactivation rate-limiting], explanation: [Stress-driven sympathetic overactivation rate-limiting. MBSR reduces sympathetic tone through mindfulness practice → improved HRV and anxiety confirms the sympathetic component has a stress-modifiable component.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Stress not rate-limiting for sympathetic overactivation], explanation: [Stress not rate-limiting for sympathetic overactivation — the autonomic lesion is intrinsic and mindfulness-resistant. If MBSR improves anxiety without HRV improvement → the autonomic lesion is organic, not stress-driven.], certainty: [Low], level: [Partial root cause])

#finding(claim: [PEM from cognitive demand of the program], explanation: [PEM from cognitive demand of the program → the 8-week schedule and daily practice may exceed the cognitive energy envelope (Pattern 5). Meditation-induced depersonalization in trauma patients → mindfulness is counterproductive in some PTSD phenotypes.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (cognitive exertion → PEM if program demand exceeds energy envelope). *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with shortened sessions and pacing within energy envelope. MBSR is a supportive intervention, not a disease-modifying treatment. The null does not exclude ME/CFS — it confirms the autonomic lesion is not stress-modifiable.

=== Melatonin

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion at low-dose (0.3–0.5 mg) — circadian resynchronization + antioxidant; symptomatic at high-dose (MT1/MT2 desensitization).


#finding(claim: [Circadian phase disorder rate-limiting for sleep onset], explanation: [Circadian phase disorder rate-limiting for sleep onset. MT1/MT2 agonism phase-advances the sleep-wake cycle — confirms circadian rhythm is the dominant sleep pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Uniquely effective for unrefreshing sleep], explanation: [Patient-reported differential: among the top-20 treatment groups in a $n = 3{,}925$ survey, melatonin was the ONLY treatment that significantly improved unrefreshing sleep (43.0% symptom-specific improvement) @Eckey2025PatientReported — whereas pacing, fluids, stimulants, LDN, and others did not on this symptom. This isolates unrefreshing sleep as a melatonin-responsive (circadian/resynchronization) domain distinct from other core symptoms. Differential implication: if a patient's unrefreshing sleep does not improve on trial of melatonin, the sleep pathology is non-circadian (orexin hyperarousal, α1-GABA-A insensitivity, or sleep-structure defect) rather than a dose/substrate shortfall.], certainty: [Medium], level: [Partial root cause])

#finding(claim: [Sleep-onset insomnia is hyperarousal-driven (not circadian)], explanation: [Sleep-onset insomnia is hyperarousal-driven (not circadian). If melatonin fails but DORA works → orexin hyperarousal, not circadian phase disorder.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Paradoxical alertness], explanation: [Paradoxical alertness → severely delayed sleep phase or CYP1A2 rapid metabolism — melatonin is being cleared before it can exert phase-advancing effect (Pattern 2). Nightmares → REM disinhibition — melatonin enhances REM propensity, unmasking REM-sleep vulnerability. No effect at 5--10 mg → MT1/MT2 desensitized or circadian amplitude too blunted.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Melatonin is an endogenous hormone. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. If paradoxical alertness: try immediate-release at lower dose (0.5--1 mg) or switch to ramelteon (MT1/MT2 agonist without CYP1A2 metabolism issue). If nightmares: reduce dose or discontinue — the REM disinhibition phenotype is identified.

=== Memantine

*Appears in:* @sec:kynurenine-cascade H2b, cross-reference matrix.
#strong[HD] Threshold-modulatory — NMDA receptor antagonist reducing glutamatergic excitotoxicity; does not address why glutamate is elevated.


#finding(claim: [Quinolinic acid-driven NMDA excitotoxicity rate-limiting], explanation: [Quinolinic acid-driven NMDA excitotoxicity rate-limiting. Memantine's uncompetitive NMDA antagonism blocks tonic overactivation while preserving phasic signaling — improvement confirms QUIN-driven excitotoxicity dominant.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Excitotoxicity not rate-limiting], explanation: [Excitotoxicity not rate-limiting — glutamate tone may be low (kynurenic acid dominance). If memantine causes sedation at low dose → basal glutamate tone low (see SE).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Sedation at low dose (5 mg)], explanation: [Sedation at low dose (5 mg) → basal glutamate tone critically low — even weak NMDA blockade further reduces already-deficient glutamatergic signaling (Pattern 4). Brain fog worsening → NMDA-dependent working memory networks are glutamate-deficient, not glutamate-toxic.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (NMDA blockade in a glutamate-deficient system → cognitive impairment — reversible on discontinuation). *Protracted risk:* Very Low. *Permanent risk:* Very Low. Memantine has a long half-life (60--80h) but effects fully reverse with drug clearance. *Rechallenge:* Yes, at 2.5 mg. If sedation at 5 mg: the diagnostic information (basal glutamate tone is low, not high) is obtained — NMDA antagonism is contraindicated; consider NMDA co-agonists or glycine-site modulators instead.

=== Metformin

*Appears in:* Cross-reference matrix Group B.
Corrective — AMPK activation restoring metabolic efficiency + reducing mTORC1 activity; multi-mechanism metabolic intervention


#finding(claim: [AMPK pathway rate-limiting for metabolic dysfunction], explanation: [AMPK pathway rate-limiting for metabolic dysfunction. Metformin activates AMPK → improved mitochondrial efficiency, reduced hepatic gluconeogenesis, and anti-inflammatory effects.], certainty: [Low], level: [Partial root cause])

#finding(claim: [AMPK → MFF phosphorylation (Ser155/Ser172) blocks DRP1 recruitment → anti-fission effect (Toyama 2016, Science)], explanation: [AMPK → MFF phosphorylation (Ser155/Ser172) blocks DRP1 recruitment → anti-fission effect (Toyama 2016, Science). Shankar et al.\ 2025 demonstrated metformin attenuates T-cell hyperproliferation in ME/CFS lymphocytes in vitro @Shankar2025oxidativestress. AMPK → PGC-1α → mitochondrial biogenesis may restore spare respiratory capacity in memory T cells (Pearce 2013, Science). If metformin improves fatigue + CD8+ TEM ΔΨm (TMRE flow cytometry) → CD8+ mitochondrial fusion/fission imbalance may be rate-limiting for immune-mediated symptoms. If fatigue improves but CD8+ ΔΨm unchanged → AMPK benefit is through non-T-cell mechanisms (hepatic, CNS, endothelial). If CD8+ ΔΨm improves but fatigue unchanged → T-cell mitochondria are permissive but not sufficient for symptom improvement. Ex vivo test: metformin (1 mM, 24h) on sorted CD8+ TEM cells with p-AMPK(T172) + mitochondrial network morphology readout — direct probe of AMPK-MFF-DRP1 axis. Ex vivo mdivi-1 comparator (DRP1 inhibitor, 10 µM) → if mdivi-1 restores mito fusion but metformin does not → AMPK-MFF is not the dominant pathway; DRP1 is constitutively active downstream. *Clinical caveat:* the in-vitro T-cell signal is not yet supported by clinical data in established fatigue — the REVIVE-TOGETHER Long COVID RCT (Long COVID proxy population) halted the metformin arm for futility in established fatigue (@Reis2026fluvoxamine), while COVID-OUT supports only early-treatment *prevention* (41% reduction vs.\ placebo, @Reis2023COVIDOUT). Certainty: LOW — T-cell-specific clinical endpoint data pending; in vitro T-cell signal from Shankar 2025; AMPK-MFF-DRP1 pathway documented in non-ME/CFS contexts.], certainty: [Low], level: [Partial root cause])

#finding(claim: [AMPK not rate-limiting], explanation: [AMPK not rate-limiting; or GI side effects prevent titration to therapeutic dose. Or CD8+ ΔΨm normal despite fatigue → T-cell mitochondria not involved.], certainty: [Low], level: [Partial root cause])

#strong[SE] GI ceiling before metabolic benefit → gut mitochondrial vulnerability — enterocytes' AMPK activation produces GI symptoms before systemic AMPK activation occurs (Pattern 4). Lactic acidosis risk → pre-existing mitochondrial dysfunction — metformin accumulation from impaired clearance; check renal function and lactate.

#strong[W] *Mechanism:* B (GI distress → reduced oral intake → metabolic PEM from caloric deficit), G (cumulative vitamin B12 deficiency from impaired ileal absorption → subacute combined degeneration of spinal cord if unrecognized — compound existing neurocognitive deficits). K (lactic acidosis if renal impairment → impaired metformin clearance). *Protracted risk:* Low. *Permanent risk:* Very Low (B12 deficiency is treatable if recognized; lactic acidosis is uncommon at standard doses in patients with normal renal function). *Rechallenge:* Not for established ME/CFS outside a registered trial — metformin failed to show symptom benefit in two established-disease RCTs (one completed negative; one stopped for futility) and its only positive signal is acute-phase prevention (@Reis2026fluvoxamine @Lim2026MetforminPASC @Reis2023COVIDOUT); see @oq:ldn-metformin-phenotype-triage. If used under a research protocol: low dose (250--500 mg) with gradual titration, B12 monitoring, and renal function checks (contraindicated at eGFR $< 30$; not initiated at 30--44; hold during acute illness/dehydration). If GI ceiling prevents therapeutic dose: berberine (natural AMPK activator) may be better tolerated — research-protocol context only; berberine carries its own hypoglycemia and GI/microbiome caveats (see @sec:days-two-seven for the hypoglycemia warning).

=== Methylphenidate

*Appears in:* @sec:gerlier-dopamine-node, @sec:microglial-cascade K2d, @sec:central-motor-drive-cascade Step C1/C2, cross-reference matrix.
#strong[HD] Threshold-modulatory — DAT/NET blocker increasing synaptic DA/NE; +7% REE; diagnostic probe for DAT functional status.


#finding(claim: [NE/DA deficiency rate-limiting for cognition and fatigue], explanation: [NE/DA deficiency rate-limiting for cognition and fatigue. DAT/NET blockade confirms presynaptic terminals are present and functional — reuptake is the dominant clearance mechanism, and blocking it restores synaptic tone.], certainty: [Low], level: [Partial root cause])

#finding(claim: [DA/NE not rate-limiting], explanation: [DA/NE not rate-limiting. Or cognitive lesion is postsynaptic, not presynaptic. If atomoxetine works but methylphenidate doesn't → the lesion is NE-specific; the DA component (DAT block) provides no additional benefit.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Tachycardia ceiling], explanation: [Tachycardia ceiling → hyperadrenergic POTS — NET-mediated NE increase unmasks already-elevated sympathetic drive (Pattern 4). Crash ceiling → DA depletion + ATP deficit — DAT-mediated DA increase is metabolically costly and cannot be sustained (Pattern 4). Insomnia ceiling → DAT occupancy too high — supraphysiologic DA tone at night (Pattern 4). Three ceilings define the therapeutic window.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (metabolic PEM — estimated +7% energy expenditure increase, sustained tachycardia) + E (withdrawal-PEM convergence — dopamine crash on cessation superimposed on accumulated metabolic debt) + H (PMC — cognitive benefit masks PEM warning signals). Unlike amphetamines, methylphenidate does NOT cause direct VMAT2 depletion (Mechanism A absent). *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate. Sustained metabolic PEM can cross the ratchet threshold. *Rechallenge:* Only after full recovery, at lower dose (2.5--5 mg once daily), with concurrent mitochondrial support (CoQ10 + NADH). If methylphenidate crash but atomoxetine tolerated → the DA component was the metabolic stressor; pure NRI is safer. If permanent worsening (>12 months without recovery): all DNRI medications are relatively contraindicated.

=== Metoclopramide

*Appears in:* Cross-reference matrix, @subsec:gastroparesis, @oq:gastroparesis-enteric-icc-loss-mecfs (D2/5-HT4 response discriminates receptor-mediated from structural ICC/enteric-neuron gastroparesis).
#strong[HD] Threshold-modulatory — D2 antagonist + 5-HT4 agonist; prokinetic — extrapyramidal risk.


#finding(claim: [D2-mediated gastroparesis and 5-HT4-mediated prokinesis rate-limiting], explanation: [D2-mediated gastroparesis and 5-HT4-mediated prokinesis rate-limiting. Metoclopramide is dual-action: D2 antagonism (like domperidone) + 5-HT4 agonism (prokinetic). Improvement confirms the gastric emptying lesion is D2 and/or 5-HT4-mediated.], certainty: [Low], level: [Partial root cause])

#finding(claim: [D2 and 5-HT4 not rate-limiting], explanation: [D2 and 5-HT4 not rate-limiting. If metoclopramide fails but erythromycin works → motilin receptor is the dominant prokinetic pathway. If metoclopramide fails but domperidone works → D2-mediated but the patient needs a peripherally-restricted agent (CNS penetration causes side effects).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Extrapyramidal symptoms (EPS], explanation: [Extrapyramidal symptoms (EPS: akathisia, dystonia, parkinsonism) at standard dose → nigrostriatal D2 supersensitivity — the patient's dopamine system has compensatory D2 upregulation from chronic DA deficiency (Pattern 1). The EPS IS diagnostic: it confirms the patient has a supersensitive nigrostriatal D2 system — the same DA supersensitivity identified by aripiprazole/pramipexole. Tardive dyskinesia with prolonged use → cumulative D2 receptor-state consolidation — potentially irreversible (Pattern A). Prolactin elevation → pituitary D2 blockade — confirms drug engagement at the *pituitary compartment* (compartment-limited: a prolactin draw cannot read other D2 populations, whose brain penetrance differs by agent).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (tardive dyskinesia — D2 receptor-state consolidation from prolonged D2 blockade → potentially irreversible). Same receptor-state consolidation risk as aripiprazole but in the opposite direction (antagonist vs partial agonist). *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate. Tardive dyskinesia can be permanent. *Rechallenge:* Never if EPS or tardive dyskinesia occurred — the D2 supersensitivity phenotype is permanent; all D2 antagonists are contraindicated. Use domperidone (peripheral D2 only) as alternative for gastroparesis. The EPS at standard dose is consistent with systemic D2 supersensitivity (section reading rule: a single-drug induction is compatible with several supersensitivity mechanisms and does not localise the mechanism with high specificity) — the diagnostic information is obtained but at the cost of an adverse event. Domperidone should be trialed first.

=== Midodrine

*Appears in:* @sec:pots-cascade Q1, cross-reference matrix.
#strong[HD] Threshold-modulatory — α1 agonist providing vasoconstriction; compensates for inadequate vascular tone without correcting the cause.


#finding(claim: [Vasculature α1-responsive], explanation: [Vasculature α1-responsive — neuropathic POTS if supine NE is low. α1 agonism restores vascular tone → improved orthostatic tolerance confirms the vascular α1 receptor population is intact.], certainty: [Low], level: [Partial root cause])

#finding(claim: [α1 receptors absent, blocked (GPCR AAb), or vasculature structurally unresponsive], explanation: [α1 receptors absent, blocked (GPCR AAb), or vasculature structurally unresponsive. If midodrine fails but droxidopa works → presynaptic NE synthesis is the bottleneck, not postsynaptic α1.], certainty: [Low], level: [Partial root cause])

#finding(claim: [HTN at 2.5 mg → denervation hypersensitivity], explanation: [HTN at 2.5 mg → denervation hypersensitivity — α1 receptors are supersensitive from chronic NE deficiency, responding violently to even low-dose agonism (Pattern 1). No piloerection at standing dose → length-dependent SFN — the piloerection reflex requires intact small-fiber innervation (Pattern 5). Scalp tingling → normal α1-mediated piloerection — confirms drug engagement, not an adverse effect.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (supine HTN if taken before lying down → potential baroreflex reset with chronic use — reversible). *Protracted risk:* Very Low. *Permanent risk:* Very Low. Effects reverse within hours of drug clearance (half-life approximately 3h for active metabolite desglymidodrine). *Rechallenge:* Acceptable except with uncontrolled supine hypertension (this entry's own Mechanism field), urinary retention, severe organic heart disease, acute renal disease, or pheochromocytoma (label contraindications; the label is not in this book's bibliography — recorded as the book's reading of it). "Safest in the pharmacopeia" is a comparative impression, not a no-contraindication finding. If HTN at 2.5 mg: reduce to 1.25 mg or lower. The denervation hypersensitivity confirmed is diagnostic, not harmful.

=== Minocycline

*Appears in:* @sec:microglial-cascade K1, @sec:innate-immune-hyperactivation-cascade U3, cross-reference matrix.
Corrective — microglial anti-inflammatory + MMP-9 inhibition + neuroprotective; multi-mechanism tetracycline


#finding(claim: [Microglial activation through non-TLR4 pathways (P2X7, C5aR, IFN-γR) rate-limiting], explanation: [Microglial activation through non-TLR4 pathways (P2X7, C5aR, IFN-γR) rate-limiting. Minocycline's broad microglial suppression confirms neuroinflammation is the dominant pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Microglial activation absent or TLR4-dependent only], explanation: [Microglial activation absent or TLR4-dependent only. If minocycline fails but LDN works → TLR4 is the dominant microglial pathway (minocycline doesn't block TLR4 directly).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Vestibular symptoms], explanation: [Vestibular symptoms → brainstem microglial vulnerability — suppression of vestibular nucleus microglia unmasks pre-existing brainstem compensation deficit (Pattern 4). Hyperpigmentation at low cumulative dose → idiosyncratic minocycline tissue deposition.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* G (cumulative hyperpigmentation, drug-induced lupus, autoimmune hepatitis — rare but documented with prolonged use). D (drug-induced lupus — hapten formation → autoantibody production → autoimmune disease). *Protracted risk:* Low. *Permanent risk:* Very Low (drug-induced lupus resolves on discontinuation in most cases). *Rechallenge:* Yes, with monitoring for autoimmune symptoms. If vestibular symptoms occur: the brainstem microglial localization is diagnostic — discontinue and use LDN for microglial suppression instead.

=== Mitochondrial Supplements (CoQ10, NADH, NAC, L-Carnitine, Creatine) — GROUP ENTRY

*Appears in:* @sec:wasf3-cascade D2, @sec:pdh-cascade E2, @sec:nad-cascade G2, cross-reference matrix.
#strong[HD] Substrate-repletion — pooled mitochondrial cofactor/substrate repletion; augments impaired complexes without repairing them.


#finding(claim: [As a group, improvement with mitochondrial cofactors], explanation: [As a group, improvement with mitochondrial cofactors is *consistent with* functional (cofactor-compensable) mitochondrial impairment; it does not confirm it. The supplement that produces improvement gives a *candidate* localisation — CoQ10 → Complex III; NADH → Complex I; L-carnitine → FAO shuttle; creatine → ATP buffering; NAC → glutathione/ROS — not a demonstrated one: the agents are multi-target, and the book's own probe files state that no clean discriminator exists between a cofactor-compensable and a structural lesion (ch25 sec-02 subsec-01 subsubsec-03:8). Multi-supplement response → consistent with widespread cofactor deficiency from chronic metabolic stress.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Widespread mitochondrial cofactor failure], explanation: [Widespread mitochondrial cofactor failure → structural SC disruption — severe ETC protein loss, mtDNA deletion, or mitophagy failure. Cofactor flooding cannot compensate for structural damage.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Paradoxical worsening (Pattern 5) is the key diagnostic signal], explanation: [Paradoxical worsening (Pattern 5) is the book's key diagnostic signal — it is proposed to identify the specific bottleneck node without risk of permanent damage. CoQ10 worsening → Complex III block (electrons accumulate, ROS produced). NADH worsening → Complex I functional with downstream block. Carnitine worsening → FAO overload with lipid peroxide. NAC prevents carnitine worsening → consistent with a lipid peroxide mechanism. The specificity claim is the book's inference, not a validated diagnostic property: the book's own probe files state that no clean discriminator exists and that these mappings cannot exclude the lesion they diagnose (ch25 sec-02 subsec-01 subsubsec-03:8-10), and non-response does not exclude mitochondrial dysfunction. Pattern resolved within hours to days of discontinuation.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent structural damage. "Every supplement in this group is an endogenous cofactor or metabolite" — and "endogenous" is not "risk-free" (the same disclosure at the Vitamin C + NAC entry): the wider probe family this group sits in carries D-ribose contraindications in diabetes/hypoglycaemia (@warn:d-ribose-diabetes) and a MitoQ warfarin caution (ch31:482, by CoQ10-analogue inference); this group's own five members carry: NAC — bleeding caution with anticoagulants; CoQ10 and L-carnitine — INR interactions (ch31:482, ch31:1335) plus the carnitine-thyroid interaction (ch31:485); creatine — the creatinine/renal-readout caution (ch31:493); NADH — no ME/CFS safety data, supervised start (this entry). Paradoxical worsening (Pattern 5) is a *candidate* diagnostic signal — consistent with an ETC bottleneck node, not a demonstration (section reading rule) — and it is self-limited when the agent is stopped. *Protracted risk:* Very Low at ordinary doses, with the per-agent cautions above. *Permanent risk:* Very Low. *Rechallenge:* Acceptable after the specific agent's contraindication screen is passed — not "always": a patient on warfarin does not rechallenge CoQ10 or L-carnitine without INR monitoring, and a creatine rechallenge is timed away from any renal panel. The "worsening = diagnostic" principle applies to all five supplements only within those limits.

=== MitoQ

*Appears in:* @sec:wasf3-cascade D2, cross-reference matrix.
#strong[HD] Substrate-repletion — mitochondria-targeted CoQ10 analog; more efficient mitochondrial delivery.


#finding(claim: [Mitochondrial matrix ROS production rate-limiting for ETC dysfunction], explanation: [Mitochondrial matrix ROS production rate-limiting for ETC dysfunction. MitoQ is mitochondria-targeted CoQ10 — concentrates 100--1000× in the mitochondrial matrix where ROS is produced. Improvement is *consistent with* matrix-level oxidative stress being the dominant lesion and CoQ10-accessible; it does not confirm it, because MitoQ's own accumulation is itself an alternative explanation (ch25 sec-02 subsec-01 subsubsec-03:10). MitoQ carries a warfarin caution by CoQ10-analogue inference — the mechanism ch31:482 records for CoQ10 is that CYP450-mediated warfarin hydroxylation *may* be involved (@Zhou2005CoQ10Warfarin), with the vitamin-K structural similarity proposed and less well-documented; either way, INR monitoring is the operative response.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Mitochondrial ROS not rate-limiting], explanation: [Mitochondrial ROS not rate-limiting; or the lesion is not CoQ10-accessible. If MitoQ fails but standard CoQ10 works → the lesion is at the inner membrane (Complex I--III shuttle), not the matrix — standard CoQ10 distributes to membranes; MitoQ targets matrix. If MitoQ fails but SkQ1 works → the specific mitochondrial-targeted antioxidant matters — SkQ1 has different mitochondrial distribution.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Paradoxical worsening], explanation: [Paradoxical worsening → same principle as CoQ10 — electrons pushed through a blocked Complex III produce ROS (Pattern 5). The worsening localizes the ETC bottleneck: if MitoQ worsens but standard CoQ10 doesn't → the lesion is at the matrix side of Complex III. Minimal other side effects — TPP⁺ conjugation does not add toxicity at therapeutic doses.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Paradoxical worsening (Pattern 5) localizes the ETC bottleneck node — diagnostic, not harmful. Same as CoQ10 entry. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable after the warfarin screen (CoQ10-analogue caution, ch31:482). Worsening is consistent with a matrix-level Complex III bottleneck (section reading rule — a pattern, not a localising demonstration). MitoQ is *proposed* to add spatial information to the standard CoQ10 probe — matrix vs membrane localisation of the lesion — but the section reading rule applies: a response pattern is consistent with either location and does not resolve it.

=== Modafinil / Armodafinil

*Appears in:* @sec:microglial-cascade Step K2a, @sec:central-motor-drive-cascade Step C1, cross-reference matrix.
#strong[HD] Threshold-modulatory — DAT/NET inhibition with speculative Corrective component (brain ATP enhancement + M1→M2 microglial shift @Minzenberg2008modafinil); negative ME/CFS RCT (n=14).


#finding(claim: [DAT-mediated DA increase rate-limiting for cognition and wakefulness], explanation: [DAT-mediated DA increase rate-limiting for cognition and wakefulness. Modafinil's weak DAT block + histamine/orexin activation confirms DA reuptake is the dominant bottleneck for wakefulness.], certainty: [Low], level: [Partial root cause])

#finding(claim: [DAT absent, blocked (AAb), or non-functional], explanation: [DAT absent, blocked (AAb), or non-functional; or DA not rate-limiting. If modafinil fails but methylphenidate works → modafinil's DAT block is too weak; methylphenidate's stronger DAT blockade is needed.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Insomnia ceiling], explanation: [Insomnia ceiling → orexin/histamine intact and DA-sensitive — the wakefulness-promoting pathways are on a hair trigger (Pattern 4). No response → DAT dysfunctional — AAb blockade, absence, or saturation (Pattern 5). Headache at standard dose → histamine-mediated vasodilation.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (metabolic PEM from sustained wakefulness + insomnia → sleep deprivation → cumulative glymphatic impairment → neuroinflammatory escalation) + H (PMC — wakefulness promotion masks sleep-deprivation signal that would normally enforce rest; cumulative sleep debt + glymphatic impairment → neuroinflammatory crash). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. Lower than methylphenidate because modafinil's DAT block is weaker (no NET block → less sympathetic activation). *Rechallenge:* Yes, at lower dose (50--100 mg), with strict sleep hygiene and activity pacing. If insomnia ceiling: the drug is not compatible with the patient's sleep architecture. If no response: DAT is dysfunctional — diagnostic done; no rechallenge needed.

=== Montelukast

*Appears in:* Cross-reference matrix Group B.
#strong[HD] Threshold-modulatory — leukotriene receptor antagonist blocking one arm of mast-cell-derived inflammation.


#finding(claim: [Leukotrienes are the dominant MCAS mediator], explanation: [Leukotrienes are the dominant MCAS mediator — improvement where antihistamines fail. CysLT1 antagonism confirms leukotriene-driven MCAS subtype.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Leukotrienes not rate-limiting for MCAS symptoms], explanation: [Leukotrienes not rate-limiting for MCAS symptoms. If montelukast fails but antihistamines work → histamine is dominant. If montelukast fails but aspirin helps, that is consistent with a COX-dependent prostaglandin pathway dominating the symptom (PGD2 vs PGI2 not separable by this probe; aspirin here is a trial agent — it carries the standard NSAID safety screen, the compendium's Aspirin entry).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Psychiatric symptoms (depression, agitation)], explanation: [Psychiatric symptoms (depression, agitation) → paradoxical reactor in CNS leukotriene pathways (Pattern 2). This identifies the CNS leukotriene system as load-bearing for mood — the same paradoxical reactor principle as LDN (opioid) and H2 antagonists (histamine).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — CNS CysLT1 blockade → mood dysregulation → depressive episode). FDA black-box warning for neuropsychiatric events exists. *Protracted risk:* Low. *Permanent risk:* Very Low. Mood disturbance resolves with drug clearance, but the depressive episode can trigger PEM cascade. *Rechallenge:* Never if psychiatric reaction occurred — the paradoxical reactor phenotype for leukotriene pathways is permanent.

=== Mycophenolate

*Appears in:* Cross-reference matrix Group B.
Corrective — inhibits lymphocyte proliferation; broad immunosuppression — high side-effect burden


#finding(claim: [IMPDH-dependent lymphocyte proliferation rate-limiting], explanation: [IMPDH-dependent lymphocyte proliferation rate-limiting — confirms lymphocyte-driven autoimmunity. Mycophenolate blocks de novo purine synthesis in lymphocytes → inhibits proliferation more selectively than azathioprine (which blocks all purine synthesis).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Lymphocyte proliferation not rate-limiting], explanation: [Lymphocyte proliferation not rate-limiting. If mycophenolate fails but rituximab works → B cells are rate-limiting but the lesion is antibody production (not proliferation). If mycophenolate fails but cyclosporine works → T-cell activation (not proliferation) is the dominant lesion.], certainty: [Low], level: [Partial root cause])

#strong[SE] GI toxicity (diarrhea, nausea) → enterocyte IMPDH sensitivity — enterocytes also rely on de novo purine synthesis; the GI ceiling prevents therapeutic immunosuppression (Pattern 4). The GI toxicity IS diagnostic: it confirms the patient's enterocyte proliferation depends on de novo purine synthesis; the gut and immune system share the same metabolic vulnerability. Bone marrow suppression → same principle as azathioprine but less severe (lymphocyte-selective over myeloid).

#strong[W] *Mechanism:* D (immunosuppression → infection susceptibility, lymphoma risk with prolonged use — cumulative), G (GI mucosal effects with prolonged use). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. *Rechallenge:* If GI ceiling prevents therapeutic dose: mycophenolate is inaccessible via oral route — the patient's GI de novo purine synthesis is the bottleneck. Consider IVIG or rituximab as alternatives that do not target nucleotide synthesis. The GI ceiling confirms shared GI-immune purine metabolism vulnerability.

=== NAC (N-Acetylcysteine)

*Appears in:* @sec:wasf3-cascade D2, @sec:hif1a-ct-cascade N1, cross-reference matrix.
#strong[HD] Substrate-repletion + Corrective — repletes glutathione (consumed by ROS) + Nrf2 activation via Keap1 modification; dual mechanism.


#finding(claim: [Oxidative stress rate-limiting], explanation: [Oxidative stress rate-limiting — glutathione deficiency confirmed. NAC provides cysteine substrate for GSH synthesis; improvement confirms ROS/oxidative stress is the dominant pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Oxidative stress not rate-limiting], explanation: [Oxidative stress not rate-limiting; or glutathione is not the bottleneck.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated. If NAC prevents carnitine-induced worsening → confirms lipid peroxide was the carnitine worsening mechanism. NAC's main diagnostic value is as a combinatorial probe — it prevents other supplements' paradoxical worsening, isolating the ROS mechanism.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. NAC is an endogenous amino acid derivative. *Protracted risk:* Very Low. *Permanent risk:* Very Low. See Mitochondrial Supplements group entry for combined analysis. *Rechallenge:* Acceptable after the bleeding screen — NAC carries an antiplatelet caution with anticoagulants, and a bronchospasm caution in asthma that is established for IV and inhaled routes (rare oral; this entry's route is oral) — sibling disclosures at the Vitamin C + NAC entry.

=== NADH

*Appears in:* @sec:wasf3-cascade D2, cross-reference matrix.
#strong[HD] Substrate-repletion — supplies NADH as Complex I substrate; bypasses reduced endogenous production.


#finding(claim: [ETC Complex I electron donor deficiency rate-limiting], explanation: [ETC Complex I electron donor deficiency rate-limiting. NADH supplementation restores electron flux — confirms Complex I function is present and NADH is the bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NADH not rate-limiting], explanation: [NADH not rate-limiting — or ETC downstream block prevents NADH electrons from producing ATP.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Worsening → Complex I electron flux increases ROS downstream of the block (Pattern 5)], explanation: [Worsening → Complex I electron flux increases ROS downstream of the block (Pattern 5). If NADH worsening is prevented by CoQ10 → the block is at Complex III; NADH pushes electrons to Complex I, they accumulate at Complex III → ROS. If NADH worsening is prevented by NAC → ROS is the dominant effector.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Paradoxical worsening (Pattern 5) identifies the ETC bottleneck — diagnostic, not harmful. See Mitochondrial Supplements group entry for combined analysis. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable — no ME/CFS safety data exist; start under supervision. Co-administration with CoQ10 and NAC to unmask the therapeutic benefit inherits those agents' screens (warfarin, bleeding).

=== Nattokinase

*Appears in:* Cross-reference matrix Group A.
Corrective — fibrinolytic enzyme degrading fibrin microthrombi — research-stage; limited quality control


#finding(claim: [Microclot pathology rate-limiting for PEM and perfusion], explanation: [Microclot pathology rate-limiting for PEM and perfusion. Fibrinolytic activity degrades microclots → improved microvascular perfusion confirms fibrinolytic-accessible microclot pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Microclots not rate-limiting], explanation: [Microclots not rate-limiting — PEM is metabolic, mitochondrial, or neuroinflammatory. If nattokinase fails but mitochondrial supplements work → PEM is metabolic, not microclot-mediated.], certainty: [Low], level: [Partial root cause])

#strong[SE] Bleeding at fibrinolytic dose → hemostatic reserve narrow — microclots may be degradation-resistant because the hemostatic system is already strained (Pattern 4). No bleeding at therapeutic dose → platelet count and function intact (Pattern 5). Real-world safety signal ($n = 3{,}925$): 5% of patients using Rx anticoagulants/antiplatelets discontinued due to bleeding (bruising, nose bleeds, bleeding gums, heavier menstrual periods), and one patient reported a minor gastrointestinal bleed @Eckey2025PatientReported.

#strong[W] *Mechanism:* A (excessive fibrinolysis → bleeding risk — clinically significant at supratherapeutic doses or in patients with pre-existing coagulopathy). *Protracted risk:* Very Low. *Permanent risk:* Very Low (unless intracranial or GI hemorrhage occurs — rare). *Rechallenge:* Yes, with monitoring for bleeding. Stop before surgery or dental procedures. (Severity applicability: survey did not stratify by severity; bleeding risk is present at all levels.)

=== Niacin

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion — NAD⁺ precursor (vitamin B3); supports NAD⁺ pool.


#finding(claim: [Niacin HCA2 activation — prostaglandin-mediated mast cell response (presumed PGD2)], explanation: [Pure side-effect probe — niacin is NOT a therapeutic probe; it is used diagnostically. HCA2 (GPR109A) activation on mast cells → prostaglandin (presumed PGD2) release → flush. The flush threshold (dose at which flush occurs) is the diagnostic output.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Mast-cell prostaglandin pool (presumed PGD2) not responsive], explanation: [Not a therapeutic probe — null not informative.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Flush threshold at 25--500 mg], explanation: [Flush threshold at 25--500 mg → cutaneous MCAS prostaglandin hyper-reactivity (presumed PGD2) — the lower the flush threshold, the more reactive the presumed mast-cell PGD2 pool (Pattern 3; the pool identity is inferred from the readout, not measured). Flush prevented by aspirin → consistent with a COX-dependent prostaglandin pathway (PGD2 vs PGI2 not separable by an aspirin-prevention test). Flush prevented by antihistamines → consistent with a histamine-driven flush rather than a prostaglandin-driven one (an antihistamine-prevented flush does not by itself exclude a prostaglandin component — the same inference-scoped scoping the sec-10 readouts carry: the amplification reading is the book's inference at speculation grade (0.35, the mediator-escape speculation's own certainty), and the mediator-escape record notes PGD2's receptors are not antihistamine-blocked — which is also why an unblocked prostaglandin leg remains possible). No flush at 500 mg → the presumed mast-cell PGD2 pool depleted or non-reactive (or HCA2 desensitisation — the readout cannot separate these).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Niacin is vitamin B3 — the flush is transient (15--30 min) and resolves without sequelae. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable for the flush readout itself (the flush is the diagnostic output, not an adverse outcome), after the NSAID/aspirin safety screen if aspirin pre-treatment is planned; sustained high-dose niacin additionally warrants hepatic monitoring. The lower the flush threshold, the tighter the flush-threshold readout for the presumed mast-cell PGD2 pool (a threshold readout, not a specificity property — the section reading rule applies).

=== Nifedipine

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — L-type Ca²⁺ channel blocker reducing vasoconstriction; short half-life limits sustained benefit.


#finding(claim: [TRPV1-mediated L-type Ca²⁺ channel vasoconstriction rate-limiting for microvascular perfusion], explanation: [TRPV1-mediated L-type Ca²⁺ channel vasoconstriction rate-limiting for microvascular perfusion. Same diagnostic principle as amlodipine but with shorter half-life and more rapid vasodilation — the rapid onset provides a faster pharmacodiagnostic readout.], certainty: [Low], level: [Partial root cause])

#finding(claim: [L-type Ca²⁺ channels not rate-limiting], explanation: [L-type Ca²⁺ channels not rate-limiting. If nifedipine fails but amlodipine works → sustained (not pulsatile) L-type blockade is needed — the pharmacokinetics matter for vascular benefit. If nifedipine causes reflex tachycardia without perfusion benefit → baroreflex intact — the rapid vasodilation triggers compensatory sympathetic activation (Pattern 4).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Reflex tachycardia at therapeutic dose], explanation: [Reflex tachycardia at therapeutic dose → baroreflex intact and sensitive — rapid vasodilation drops BP; baroreflex responds with HR increase (Pattern 4). The tachycardia IS diagnostic: it confirms the baroreflex arc is functional; the sympathetic response is intact. Flushing, headache → rapid vasodilation — confirms drug engagement. The reflex tachycardia distinguishes nifedipine from amlodipine: amlodipine's gradual onset avoids baroreflex triggering — the comparison maps the patient's baroreflex sensitivity.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — reflex tachycardia + hypotension in POTS) + B (tachycardia → metabolic PEM). Shorter half-life than amlodipine (approximately 2--5h vs 30--50h) means effects reverse faster. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with HR monitoring. The reflex tachycardia confirms baroreflex integrity — diagnostic information obtained rapidly with fast drug clearance. If reflex tachycardia without benefit: switch to amlodipine (slower onset, no reflex HR increase). The nifedipine-to-amlodipine comparison maps baroreflex sensitivity with high temporal resolution.

=== NMN / NR (NAD⁺ Precursors)

*Appears in:* @sec:nad-cascade G2, cross-reference matrix.
#strong[HD] Substrate-repletion — supplies NAD⁺ precursors; compensates for NAD⁺ depletion.


#finding(claim: [NAD⁺ deficiency contributing], explanation: [NAD⁺ deficiency contributing. NMN/NR supplementation restoring NAD⁺ pools is consistent with NAD⁺ depletion being rate-limiting with an intact salvage pathway (NMNAT, NAMPT); it does not establish it — NAD⁺ precursors act beyond the salvage pathway and a response is compatible with several mechanisms (section reading rule, item 1; ch25 sec-02 subsec-01 subsubsec-04:10).], certainty: [Low], level: [Partial root cause])

#finding(claim: [NAD⁺ not rate-limiting], explanation: [NAD⁺ not rate-limiting — consumption excess (PARP, CD38) overwhelms even supplemented synthesis; or ETC is the downstream bottleneck. If NMN/NR fails but CoQ10 works → NAD⁺ is adequate; the bottleneck is Complex III.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated. If NMN/NR worsening occurs → the NAD⁺-consuming enzyme (PARP or CD38) is upregulated; supplemented NAD⁺ is consumed faster than it's produced, creating a futile cycle. Add quercetin (CD38 inhibitor) or olaparib (PARP inhibitor) to isolate the NAD⁺ sink.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. NMN/NR are endogenous NAD⁺ precursors. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable — no ME/CFS safety data; dosing derives from animal and short human PK studies (ch31), so start under supervision. If worsening: add quercetin as a CD38 probe — if quercetin prevents the worsening, CD38 is the dominant NAD⁺ sink.

=== Nortriptyline

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — NE/5-HT reuptake inhibition with less H1 antagonism than amitriptyline.


#finding(claim: [NE reuptake inhibition + 5-HT2/H1 antagonism rate-limiting for pain and sleep], explanation: [NE reuptake inhibition + 5-HT2/H1 antagonism rate-limiting for pain and sleep. Nortriptyline is the active metabolite of amitriptyline with less sedation and fewer anticholinergic effects — improvement with fewer side effects confirms the lesion is NE/5-HT-mediated, not H1/M1-mediated.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NE/5-HT not rate-limiting], explanation: [NE/5-HT not rate-limiting. If nortriptyline fails but amitriptyline works → the additional H1/M1 blockade (sedation, anticholinergic) was the therapeutic component. If nortriptyline fails but duloxetine works → the serotonergic component (5-HT reuptake) is dominant; the NE component alone insufficient.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Tachycardia at subtherapeutic dose], explanation: [Tachycardia at subtherapeutic dose → NET inhibition sensitive — confirms NE transporter is functional and blocking it increases synaptic NE (Pattern 4). The tachycardia threshold identifies the dose at which NET blockade becomes hemodynamically significant. Anticholinergic symptoms milder than amitriptyline at equivalent doses → the secondary amine has approximately 5--10× lower M1 affinity — confirms the patient's anticholinergic sensitivity was to the tertiary amine, not the M1 receptor.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal after chronic use — same TCA withdrawal as amitriptyline but milder), J (anticholinergic effects — milder than amitriptyline). *Protracted risk:* Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with slow taper planned in advance. Nortriptyline is preferred over amitriptyline for patients sensitive to sedation or anticholinergic effects — the reduced side-effect burden provides a wider therapeutic window. The nortriptyline/amitriptyline comparison maps the contribution of H1/M1 vs NE reuptake to therapeutic benefit.

=== Omalizumab

*Appears in:* Cross-reference matrix Group B.
Corrective — anti-IgE monoclonal antibody blocking IgE-mediated mast cell activation; targets a specific activation pathway


#finding(claim: [IgE-mediated mast cell degranulation rate-limiting], explanation: [IgE-mediated mast cell degranulation rate-limiting. Omalizumab binds free IgE → prevents IgE binding to FcεRI on mast cells → reduced mast cell degranulation confirms IgE-mediated MCAS is the dominant subtype.], certainty: [Low], level: [Partial root cause])

#finding(claim: [IgE not the dominant MCAS trigger], explanation: [Consistent with IgE not being the dominant MCAS trigger in this patient — but the specificity claim needs its scope stated: a null to one IgE-restricted agent rules out only IgE-mediated disease that was omalizumab-accessible at the dose used; it is also compatible with non-MCAS disease, inadequate dosing, or a mast-cell pathway omalizumab does not touch (section reading rule, item 3). "High specificity" is not defensible for a null. The majority of ME/CFS MCAS being non-IgE means an omalizumab null is the expected result in most patients — expected results carry little diagnostic weight.], certainty: [Low], level: [Partial root cause])

#strong[SE] Anaphylaxis (rare) → IgE-omalizumab immune complexes — confirms the drug is present and immune recognition is intact. This is a treatment emergency, not a diagnostic signal. Injection-site reaction → standard monoclonal antibody response.

#strong[W] *Mechanism:* D (anaphylaxis — rare but requires emergency preparedness). *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Never if anaphylaxis occurred. Omalizumab is only effective in IgE-mediated MCAS — a minority MCAS subtype. The null (no response) is the expected outcome for most ME/CFS MCAS patients and is highly informative: it is consistent with non-IgE-mediated MCAS. The null narrows the working hypothesis (a null cannot be "highly specific" — it is also produced by non-MCAS disease, inadequate dosing, or an inaccessible pathway, per the finding above).

=== Omega-3 (EPA/DHA)

*Appears in:* Cross-reference matrix Group C.
Corrective — SPM precursor supporting inflammation resolution; shifts eicosanoid balance toward pro-resolving mediators


#finding(claim: [Pro-inflammatory eicosanoid pathway rate-limiting for neuroinflammation], explanation: [Pro-inflammatory eicosanoid pathway rate-limiting for neuroinflammation. EPA/DHA compete with arachidonic acid for COX/LOX → shift eicosanoid production toward anti-inflammatory resolvins and protectins. Improvement confirms the eicosanoid balance is the dominant inflammatory lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Eicosanoid pathway not rate-limiting], explanation: [Eicosanoid pathway not rate-limiting. If omega-3 fails but celecoxib works → COX-2-driven inflammation confirmed but omega-3's eicosanoid competition is insufficient; pharmaceutical COX-2 inhibition required. If omega-3 fails but curcumin works → NF-κB-driven, not eicosanoid-driven.], certainty: [Low], level: [Partial root cause])

#strong[SE] Bleeding at high doses (3+ g/day EPA+DHA) → omega-3 antiplatelet effect — confirms systemic eicosanoid shift is achieved (Pattern 4). The bleeding threshold identifies the dose at which eicosanoid balance shifts from therapeutic to hemostatic risk. No bleeding at high dose → arachidonic acid pool is large enough to compensate — omega-3 dose may be subtherapeutic.

#strong[W] *Mechanism:* A (antiplatelet effect at high doses → bleeding risk). *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable at standard doses after the bleeding screen — the Mechanism field records the antiplatelet effect and this entry's own hold (stop before surgery, same as aspirin); the atrial-fibrillation signal at \>=1 g/day warrants clinician involvement at those doses. The eicosanoid balance probe is obtained at zero permanent risk. Stop before surgery (same as aspirin). The EPA:DHA ratio may matter — EPA-dominant for anti-inflammatory; DHA-dominant for neuronal membrane support.

=== Oxaloacetate

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Substrate-repletion — TCA cycle intermediate bypassing metabolic bottleneck — research-stage.


#finding(claim: [TCA cycle flux limitation at oxaloacetate entry step], explanation: [TCA cycle flux limitation at oxaloacetate entry step. Oxaloacetate supplementation restores TCA cycle throughput — confirms the TCA bottleneck is at or near oxaloacetate-dependent steps.], certainty: [Low], level: [Partial root cause])

#finding(claim: [TCA cycle not rate-limiting], explanation: [TCA cycle not rate-limiting. Nutraceutical — null non-informative given limited potency.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated. Null non-informative.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Oxaloacetate is a TCA cycle intermediate. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable.

=== Oxycodone

*Appears in:* Cross-reference matrix.
#strong[HD] Symptomatic — mu-opioid agonist; suppresses pain perception without reducing nociceptive driver — dependence risk.


#finding(claim: [Opioid-sensitive pain rate-limiting for QoL], explanation: [Opioid-sensitive pain rate-limiting for QoL. Oxycodone's μ-opioid agonism confirms the opioidergic pain-modulation system is functional — pain relief confirms opioid receptors are present and responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Pain is opioid-resistant], explanation: [Pain is opioid-resistant — neuropathic, central sensitization, or opioid receptor desensitized. If oxycodone fails but LDN works (at low dose for pain) → opioid system is functional but the pathology requires antagonism (paradoxical), not agonism. If oxycodone fails but gabapentin works → the pain is α2δ-mediated, not opioid-mediated.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Hyperalgesia with chronic use], explanation: [Hyperalgesia with chronic use → opioid-induced hyperalgesia (OIH) — opioid receptors downregulate; NMDA-mediated pain sensitization upregulates. The OIH IS diagnostic: it confirms the opioid system is plastic and susceptible to chronic rebound hyperalgesia. Severe constipation + worsening gastroparesis → μ-opioid-mediated inhibition of GI motility — confirms enteric opioid receptor sensitivity.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (opioid dependence → withdrawal-PEM convergence on discontinuation) + E (withdrawal is protracted, dysautonomic, and PEM-triggering) + H (PMC — opioid-induced pain relief masks PEM warning signals, enabling sustained overexertion) + G (opioid-induced hyperalgesia → escalating dose → escalating toxicity → permanent pain sensitization). *Protracted risk:* High. *Permanent risk:* Moderate. Opioid-induced hyperalgesia can permanently reset the pain threshold. *Rechallenge:* Only for acute, time-limited pain (post-surgical, fracture) with planned taper from day 1. Never for chronic ME/CFS pain — the risk of PMC masking + OIH + withdrawal PEM convergence makes chronic opioid use one of the most dangerous strategies in ME/CFS. The one exception: palliative ME/CFS (severe, bedbound, life-limiting) where opioid risks are acceptable relative to QoL.

=== Pacing

*Appears in:* Cross-reference matrix.
Corrective — respects energy envelope preventing PEM; adapts activity to capacity rather than correcting the capacity deficit


#finding(claim: [The patient's energy envelope is narrow but manageable], explanation: [The patient's energy envelope is narrow but manageable. Successful pacing prevents PEM — confirms the patient can stay within their energy envelope with discipline. Pacing is the treatment, not a probe — its diagnostic value is in demonstrating that the energy-ratchet model is reversible when exertion is capped.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Pacing fails when the energy envelope is below activities of daily living], explanation: [Pacing fails when the energy envelope is below activities of daily living — confirms severe ME/CFS with a negative energy balance at rest. The null is not a failure of pacing but a readout of disease severity.], certainty: [Low], level: [Partial root cause])

#strong[SE] No adverse effects from pacing — pacing does not cause PEM. Frustration/psychological distress from activity limitation is an iatrogenic harm of the disease, not of pacing. The psychological burden of pacing IS diagnostic: it measures the gap between the patient's desired and achievable activity levels.

#strong[W] *Mechanism:* None. Pacing is the only intervention in this entire chapter with zero risk of protracted or permanent worsening. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always. Pacing is not a drug — it is the foundational energy-management strategy for ME/CFS per NICE (2021). Every other probe in this section carries some risk of worsening through the energy-ratchet mechanism (B); pacing is the only strategy that explicitly avoids it. All pharmacodiagnostic probes should be done within a pacing framework.

=== Pantoprazole

*Appears in:* Cross-reference matrix.
#strong[HD] Symptomatic — proton pump inhibitor reducing gastric acid; may worsen SIBO/dysbiosis.


#finding(claim: [Gastric acid hypersecretion rate-limiting for GERD symptoms], explanation: [Gastric acid hypersecretion rate-limiting for GERD symptoms. PPI-induced acid suppression confirms the GERD component is acid-mediated. Pantoprazole has fewer CYP450 interactions than omeprazole — preferred in polypharmacy.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GERD not rate-limiting for GI symptoms], explanation: [GERD not rate-limiting for GI symptoms. If pantoprazole fails but famotidine works → H2-mediated acid secretion is the dominant pathway; or the H2 immunomodulatory effect is the therapeutic component. If pantoprazole fails but cromolyn works → mast cell GI symptoms; acid suppression alone insufficient.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Rebound acid hypersecretion on discontinuation], explanation: [Rebound acid hypersecretion on discontinuation → parietal cell gastrin sensitivity confirmed (Pattern E). B12 deficiency with prolonged use → impaired B12 absorption from achlorhydria — compounds existing ME/CFS B12 vulnerability (Pattern G). Hypomagnesemia with prolonged use → impaired Mg absorption — compounds Mg-dependent ATP enzymes.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* G (cumulative nutrient malabsorption: B12, Mg, Ca → B12 deficiency → neurological damage; Mg deficiency → worsened ATP-dependent enzyme function; Ca malabsorption → osteoporosis risk with prolonged use). *Protracted risk:* Low. *Permanent risk:* Very Low (nutrient deficiencies are treatable if recognized; B12 neuropathy reverses if caught early). *Rechallenge:* Yes, with B12, Mg, and Ca monitoring. Pantoprazole preferred over omeprazole in polypharmacy (fewer CYP450 interactions). Long-term PPI use should include scheduled deprescribing attempts — many GERD symptoms in ME/CFS improve with MCAS treatment.

=== PEA (Palmitoylethanolamide)

*Appears in:* Cross-reference matrix Group C.
Corrective — endogenous PPAR-α agonist + mast cell stabilizer; modulates neuroinflammation through endogenous lipid signaling


#finding(claim: [PPAR-α-mediated microglial modulation rate-limiting], explanation: [PPAR-α-mediated microglial modulation rate-limiting. PEA's anti-inflammatory and analgesic effects via PPAR-α confirm microglial/glial inflammation is PPAR-α-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [PPAR-α pathway not rate-limiting.], explanation: [PPAR-α pathway not rate-limiting.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — one of the best-tolerated supplements. Virtually no side effects. Null is non-informative given low potency.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. PEA is an endogenous fatty acid amide. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable.

=== PEMF (Pulsed Electromagnetic Field Therapy)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — electromagnetic field modulating cellular activity — research-stage.


#finding(claim: [Electromagnetic field-responsive tissue inflammation rate-limiting], explanation: [Electromagnetic field-responsive tissue inflammation rate-limiting. PEMF is proposed to reduce inflammation and enhance repair via electromagnetic effects on cell membranes. Improvement confirms the tissue is PEMF-responsive — mechanism unclear.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Tissue not PEMF-responsive], explanation: [Tissue not PEMF-responsive. Null non-informative given limited evidence base and variable device parameters (frequency, intensity, waveform, treatment site). The null is almost always a device/dosing confound.], certainty: [Low], level: [Partial root cause])

#strong[SE] No known adverse effects at therapeutic intensities. No diagnostic side effects. The null non-informative given evidence base.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Non-ionizing electromagnetic fields at therapeutic intensities. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. The evidence base in ME/CFS is minimal — diagnostic value is low. The treatment has minimal risk but also minimal evidence basis.

=== Pentoxifylline

*Appears in:* Cross-reference matrix Group B, @sec:aimm-cascade F0.
#strong[HD] Threshold-modulatory — PDE inhibitor reducing blood viscosity and TNF-α; modulates perfusion/cytokine balance.


#finding(claim: [RBC deformability deficit rate-limiting for microvascular perfusion], explanation: [RBC deformability deficit rate-limiting for microvascular perfusion. Pentoxifylline improves erythrocyte flexibility → improved capillary blood flow → confirms RBC rigidity is the dominant microvascular lesion. Additional TNF-α inhibition may provide anti-inflammatory benefit. If pentoxifylline improves NIRS-measured O₂ extraction → endothelial hypertrophy-induced luminal narrowing (Step F0c) is the rate-limiting barrier — flexible RBCs can now pass narrowed capillaries.], certainty: [Low], level: [Partial root cause])

#finding(claim: [RBC deformability not rate-limiting], explanation: [RBC deformability not rate-limiting. If pentoxifylline fails but cilostazol works → the perfusion deficit is platelet/cAMP-mediated, not RBC-mediated. If pentoxifylline fails but L-arginine works → NO-mediated vasodilation is dominant; RBC flexibility is adequate. If pentoxifylline fails AND endothelial hypertrophy is documented on EM → the bottleneck is NOT luminal narrowing but BM diffusion distance — making RBCs more flexible doesn't help if the BM itself is the barrier. Pentoxifylline response thus discriminates endothelial hypertrophy (F0c — treatable with RBC deformability enhancers) from BM thickening (F0a — not treatable with any currently approved drug).], certainty: [Low], level: [Partial root cause])

#strong[SE] GI upset → standard xanthine-derivative GI intolerance. Flushing → PDE inhibition-mediated vasodilation — confirms drug engagement. Minimal other side effects.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Hemorrheologic agent — does not alter coagulation, platelet function, or vascular tone permanently. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable except with recent cerebral or retinal haemorrhage (label contraindication) — the bleeding risk is low but real: pentoxifylline impairs platelet aggregation reversibly — the Mechanism field's "does not alter platelet function permanently" holds for permanence, and this reversible aggregation effect is what drives the haemorrhage contraindication. Pentoxifylline is a low-risk microvascular perfusion probe — no immunosuppression, minimal side effects. The RBC deformability hypothesis maps a distinct microvascular lesion from platelet aggregation, coagulation, or vasoconstriction.

=== Pitolisant

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — H3 antagonist/inverse agonist increasing histaminergic release; pro-cognitive — speculatively M1→M2 microglial shift.


#finding(claim: [Histaminergic anti-inflammatory (microglial M1→M2 shift) or wakefulness benefit], explanation: [Histaminergic anti-inflammatory (microglial M1→M2 shift) or wakefulness benefit. H3 inverse agonism releases endogenous histamine — improvement confirms histaminergic system is rate-limiting.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Histaminergic system not bottleneck], explanation: [Histaminergic system not bottleneck; H3 receptors downregulated; or histamine depleted.], certainty: [Low], level: [Partial root cause])

#strong[SE] Insomnia ceiling → histaminergic arousal on hair trigger — histamine release overshoots (Pattern 4). Headache ceiling → histamine-mediated vasodilation — confirms vascular histamine sensitivity (Pattern 4).

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. H3 inverse agonism is reversible — histamine release returns to baseline after pitolisant clearance. *Protracted risk:* Very Low. *Permanent risk:* Very Low. One of the safest neuroactive medications in the ME/CFS pharmacopeia. *Rechallenge:* Yes, at lower dose. The insomnia/headache ceiling identifies the histaminergic arousal threshold — diagnostic without risk of worsening.

=== PQQ (Pyrroloquinoline Quinone)

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion + Corrective — mitochondrial biogenesis promoter + antioxidant.


#finding(claim: [Mitochondrial biogenesis deficit rate-limiting], explanation: [Mitochondrial biogenesis deficit rate-limiting. PQQ stimulates PGC-1α/NRF1/2 → mitochondrial biogenesis → increased mitochondrial density confirms the lesion is quantitative (too few mitochondria), not qualitative (dysfunctional mitochondria).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Mitochondrial biogenesis not rate-limiting], explanation: [Mitochondrial biogenesis not rate-limiting — the lesion is qualitative (dysfunctional ETC, not mitochondrial number). If PQQ fails but CoQ10 works → the existing mitochondria are dysfunctional; making more mitochondria doesn't help if each one is impaired.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated redox cofactor. No specific ME/CFS diagnostic side effects.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. PQQ is a bacterial redox cofactor; humans obtain it from diet. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. PQQ distinguishes quantitative vs qualitative mitochondrial lesions: if PQQ + CoQ10 work together → both mitochondrial number and function are rate-limiting. The PQQ/CoQ10 combination probes the mitochondrial biogenesis-quality axis.

=== Pramipexole

*Appears in:* @sec:microglial-cascade Step K2b, cross-reference matrix; drug-specific framework synthesis: @syn:pramipexole-mecfs-model.
#strong[HD] Threshold-modulatory — D2/D3 full agonist (D3 > D2 > D4 affinity; negligible D1/D5) with preference for D3; dopamine agonist withdrawal syndrome (DAWS), impulse control disorder risk; augmentation risk in RLS. See @sec:dopamine-receptor-classification for receptor family context and why D2/D3 selectivity matters.

*Standard adult dosages:*
- RLS: starting 0.125 mg once daily (2–3 h before bedtime), titration doubling every 4–7 days if needed, maximum 0.5 mg/day (some use 0.75 mg off-label)
- Parkinson's (immediate-release): starting 0.125 mg three times daily (= 0.375 mg/day), titration every 5–7 days, maximum 4.5 mg/day divided TID
- Parkinson's (extended-release): starting 0.375 mg once daily, titration every 5–7 days, maximum 4.5 mg/day

*Clinical note for ME/CFS:* RLS doses (0.125–0.5 mg) are the relevant starting point for the RLS indication in ME/CFS patients — the guideline-concordant use for the comorbidity itself. If the intent is *dopaminergic augmentation of ME/CFS core symptoms*, that framework is a research-stage proposal, trial-only: do not dose outside a protocol (@sec:dopaminergic-augmentation). Parkinson's doses (1.5–4.5 mg) are not used for ME/CFS and carry substantially higher adverse-effect risk without therapeutic benefit in that context. Doses above 0.5 mg/day for RLS are off-label and associated with significantly increased augmentation risk (symptom worsening, earlier onset, spread to arms/torso). Pramipexole's selectivity for D2/D3 (no D1 activity) means it stimulates the D2-mediated "brake" pathway without activating the D1-mediated "go" pathway — a receptor-profile difference; in a D2-supersensitive system the stimulated limb is the supersensitive one, which is the framework's account of worsening core symptoms while treating RLS (see @sec:full-partial-agonist-d2-d3 for full vs partial agonist comparison). The extended-release formulation (Sifrol/Mirapexin PR in the EU, Mirapex ER in the US; 0.75 mg once daily) is steady-state bioequivalent to IR 0.25 mg three times daily at the measured point (Cmax ~11% lower, Cmin ~19% higher — the peak-driven vs trough-driven tolerability direction is not adjudicated by the PK data) @Jenner2009PramipexoleERpk; the quantified augmentation-risk threshold is 0.375 mg/day @Takahashi2017RLSaugmentation, and the guideline-concordant comparator is an alpha-2-delta ligand @Allen2014PregabalinPramipexole @Winkelman2025RLSguideline. Drug-specific clinical and combination content (IR/ER kinetics, LDA combination, co-prescription interactions, discontinuation protocol) is in @sec:pramipexole-mecfs.

#finding(claim: [D2/D3 receptors intact and responsive], explanation: [D2/D3 receptors intact and responsive. Pramipexole's D2/D3 agonism confirms the postsynaptic dopamine receptor population is functional.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Lesion is not at D2/D3], explanation: [Lesion is not at D2/D3 — synthesis, storage, or downstream signaling is the bottleneck. If pramipexole fails but L-DOPA works → DA synthesis is rate-limiting; D2/D3 can't be activated because there's no DA. This pair-reading is interpretable only under the D2/D3-intact premise: in a Pattern-5 silent-scan patient (no response at all to the full agonist), pramipexole is inert for want of a responsive receptor, L-DOPA fails with it, and the synthesis-vs-receptor discrimination is void.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Nausea at RLS dose (0.125 mg)], explanation: [Nausea at RLS dose (0.125 mg) → DA supersensitivity in area postrema (Pattern 1). No nausea + no dizziness + no benefit at full dose → D2/D3 too damaged to respond (Pattern 5). Impulse control disorders at low dose → mesolimbic D2/D3 supersensitivity.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Augmentation signature (earlier onset, spread to arms/torso, shortened dose window)], explanation: [Augmentation — symptoms start earlier in the evening, spread to the arms and torso, and the same dose stops covering the night — is a clinical symptom pattern, dose-linked in the RLS literature; the receptor-level mechanism (progressive D2 supersensitivity) is unestablished even in RLS. The dose-link the cited data show: augmentation in 9.1% of pramipexole-treated RLS patients, predictive cut-off 0.375 mg/day, duration threshold 46 months @Takahashi2017RLSaugmentation; the same signature is lower under a non-dopaminergic comparator in a dose-dependent fashion (pregabalin 2.1% vs pramipexole 0.5 mg 7.7%, and 2.1% vs 5.3% at 0.25 mg) @Allen2014PregabalinPramipexole. No primary-RLS progression study cited in this paper documents proximal spread in proportion to exposure — so a dose-linked, proximal, earlier-in-the-day shift carries the drug's signature, and the discriminator is the signature's dose-link, not a proximal-spread claim about disease. What this reveals for ME/CFS: in that patient, continuous full D2/D3 agonism produces a dose-linked symptom pattern in a system that can be measured; the supersensitivity framework reads that pattern as receptor-state reorganization — a framework inference, not a measured receptor change (@sec:dopamine-receptor-classification). Note the sign difference by axis: RLS symptoms improve (the indication) while the supersensitive-axis symptoms are the ones that worsen — the same exposure, opposite signs, which is why the RLS indication and the core-symptom prediction coexist in one patient (@syn:pramipexole-mecfs-model). Both variables are modifiable: total daily dose, and exposure duration. The mechanistically indicated step is to remove continuous full-agonist drive — an alpha-2-delta ligand @Winkelman2025RLSguideline, or the D2/D3 partial agonist used as a taper adjunct — complete dopamine-agonist withdrawal in 24/31 (77%) of the structured-protocol RLS cohort @MartinGarcia2026DAWSRLS, and in 18/18 of the smaller open-label severe-RLS rescue cohort @GarciaMalo2026AripiprazoleRLSAugmentation — carrying the Tadori 2011 density-dependence caveat (in vitro, not measured in vivo: aripiprazole behaves as a full agonist at high D2S density @Tadori2011D2D3FunctionalPotency), so any "partial agonist is safer in supersensitivity" reading degrades exactly where it is needed most (@sec:pramipexole-lda-combo). Non-augmentation over the treated period does not exclude the maladaptive state: the rate is 9.1% overall, it is dose- and duration-dependent, and it is observable only in a patient whose RLS symptoms are measurable at all. Cross-disease evidence grade: retrospective RLS cohort (n = 231), randomized RLS comparator (n = 719), open-label n = 18 — no ME/CFS data.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Nausea/dizziness threshold below the patient's own partial-agonist tolerance threshold], explanation: [Record the dose at which nausea and dizziness first appear — the nausea-threshold dose (NTD, @sec:nausea-threshold-dose) — which converts the Pattern-1 observation from a yes/no note into a directional measurement with a dose attached. In receptor-normal humans a single 0.5 mg dose (the top of the RLS working band — 0.375 mg, exactly at the Takahashi augmentation threshold, is 75% of this ceiling) produces measurable central and cardiovascular effects: reduced alertness, raised heart rate, lowered prolactin @Samuels2006PramipexoleModafinil — that study recorded no nausea endpoint, so this reference bounds central/cardiovascular responsiveness, not nausea tolerance; and nausea is a common label-level effect in RLS trials, so an NTD inside the RLS titration band is unremarkable by itself. The discriminating readout is the within-patient contrast: nausea or dizziness first appearing at the 0.125 mg starting dose (the floor of the RLS band) — below the dose at which the same patient tolerates a D2/D3 partial agonist without akathisia (the yardstick is uninterpretable for a patient who cannot tolerate the partial agonist at all — no within-patient contrast, not a negative result) — is a directional D2/D3 supersensitivity indicator consistent with Pattern 1 (cert 0.30; indicator, not confirmation): the margin is ordinal (how far down the band the threshold sits), not a quantified supersensitivity measure (the two ligands differ in potency and intrinsic activity, so the margin conflates the contrast with the ligand-potency difference). It identifies the full-agonist-high-risk phenotype before any therapeutic exposure is reached, which is the phenotype in which the full agonist is the higher-risk RLS choice (@sec:pramipexole-mecfs). NTD at or above the patient's partial-agonist tolerance threshold, or inside the RLS base-rate band: no supersensitivity evidence from this readout, and the full-versus-partial asymmetry loses its premise for this patient (@sec:full-partial-agonist-d2-d3). The threshold is comparable between patients, and if supersensitivity is a state rather than a trait it should move within one patient across disease phases — a titration ladder records that movement (the recording is zero-cost; the discriminating contrast itself requires a second drug this paper caps at trial-only). Two pre-analytic conditions: the threshold is recorded under matched conditions across titration steps (same time of day, same dosing relation to food and activity, the nausea/dizziness response noted at each step), because the nausea endpoint is tolerance- and expectation-prone and dosing timing shifts it — the threshold is a directional indicator under stable recording, not a calibrated quantity; and the readout discriminates receptor states, it does not establish them — the assay's premise (D2/D3 supersensitivity in this population) is contested by normal CSF DA indices in post-infectious ME/CFS (@Aregawi2026Noradrenergic). Cross-disease evidence grade: healthy-volunteer crossover pharmacodynamics (n = 16) as the reference point; no ME/CFS NTD data exists.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Silent scan — no nausea at any tested dose up to the reference exposure], explanation: [Silence is the most specific negative finding *this assay* can provide — a claim that holds under the assay's own premise (the area-postrema D2/D3 trigger model and the verified reference exposure, both stated below), not as a general pramipexole-specificity claim. Nausea is triggered by D2/D3 receptors in the area postrema (the emetic trigger zone on the floor of the brainstem's fourth ventricle, which lacks a blood-brain barrier, so drug in plasma reaches it directly — stated as standard pharmacology; no in-paper citation is attached to this emetic mechanism). The reference exposure engages D2/D3 measurably in receptor-normal humans for the central, cardiovascular, and prolactin readouts @Samuels2006PramipexoleModafinil, and pramipexole reaches that exposure by renal clearance of unchanged drug (about 80% of total clearance @Wright1997Pramipexolepk) — there is no hepatic activation step a patient could fail. The emetic leg of that reference is unverified: the study recorded no nausea endpoint, and nausea in the RLS-titration base rate is common (label-level), not universal — the expected-nausea leg of the contrast is a pharmacological expectation, not a verified frequency, so silence at the reference exposure is the strongest available negative, not a reading against a verified baseline. The readout completes at the highest dose allowed within the paper's own augmentation rule — escalation stops at the 0.375 mg/day threshold when augmentation signs appear, and the silent-scan inference is available at that highest reached dose (@Takahashi2017RLSaugmentation); completing the scan at the full 0.5 mg/day ceiling is not required for the inference and is not the default in a patient with no benefit. A patient who reaches that highest allowed dose with no nausea, no dizziness, and no benefit is a patient in whom the drug is inert on its own target at that exposure: D2/D3 absent, desensitized, blocked, or too damaged to respond (Pattern 5, @sec:ligand-receptor-duality). The readout requires only adequate plasma exposure and an intact emetic reflex arc, so a silent scan localizes the lesion at the receptor rather than at delivery; verify dose adequacy and renal function first (@Knop2015PramipexoleRenal). Why this matters: the silent scan is the finding that stops further full-agonist escalation, because titrating a drug whose target does not respond adds exposure without information, and it points the next dopaminergic probe at a ligand with a different receptor profile. Cross-disease evidence grade: healthy-volunteer pharmacodynamics (n = 16) and steady-state PK (n = 16); the Pattern-5 inference is framework-level and has not been measured in any fatigue cohort.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Dose-dependent fall in baseline prolactin during titration], explanation: [A prolactin fall that tracks the pramipexole dose confirms engagement of the lactotroph D2 compartment — the readout is compartment-limited (it does not read the striatal supersensitivity the same patient may carry) — the cheap, serial, blood-based analogue of the PET target-engagement readout in @Ventorp2026PramipexoleAnhedonia (@spec:pramipexole-prolactin-dopaminergic-tone-marker). The biology: prolactin is tonically inhibited by tuberoinfundibular dopamine acting on D2 receptors of the pituitary lactotrophs (the prolactin-secreting pituitary cells), so a D2/D3 agonist suppresses it, and 0.5 mg lowered prolactin and TSH in healthy men @Samuels2006PramipexoleModafinil. The expected pattern is a dose-dependent fall that tracks the nausea-threshold dose (@sec:nausea-threshold-dose) until the emetic co-response counteracts it — nausea itself raises prolactin via the stress reflex, so record nausea at each draw; the serial draws are matched pre-analytically (same time of day, same fasting and activity state, draw-stress noted) so the trend reads the dose, not the conditions — and no expected-delta threshold is claimed: the cited anchor reports a fall without a magnitude, so the readout is a trend across serial draws, not a delta against a laboratory norm. The falsifier is a dose-flat or rising *net* pattern across those serial draws, not a single flat value. Dose-flat-or-rising-in-net prolactin leaves target engagement unconfirmed: before reading any pramipexole signal, check the dose, renal clearance (@Wright1997Pramipexolepk, @Knop2015PramipexoleRenal), co-prescriptions that raise prolactin independently (antipsychotics, metoclopramide — standard on the ME/CFS chart), plus the three the laboratory hits first: pregnancy, chronic kidney disease, and macroprolactin (IgG-bound prolactin reads as a false elevation on standard immunoassays; repeat with PEG precipitation before treating an abnormal value as a dopaminergic signal). Prolactin is not dopamine-specific, so a single value is not a signal. Baseline elevation is the responder-enrichment observation: in the placebo-controlled post-polio fatigue crossover, the 3 responders had roughly twice the plasma prolactin of the 2 non-responders, with low fasting ACTH @Bruno1996BromocriptinePostPolio. Why this matters: this is the only dopaminergic target-engagement test in this paper that a community laboratory can run, at any ME/CFS severity, where VMAT2 PET and D2 occupancy are research-only scans. Cross-disease evidence grade: healthy-volunteer neuroendocrine (n = 16) plus post-polio pilot (n = 5); no study has measured prolactin on pramipexole in any fatigue population.], certainty: [Low], level: [Partial root cause])

*Severity applicability for the augmentation, NTD, silent-scan, and prolactin differentials:* unknown — no analogue cohort (RLS augmentation, healthy-volunteer pharmacodynamics, prolactin engagement) is stratified by ME/CFS severity. Each readout is obtainable at any severity; in bedbound patients the orthostatic-monitoring burden that accompanies the probe is highest (@sec:pramipexole-mecfs).

#strong[W] *Mechanism:* A (D2/D3 agonism → sustained receptor activation → potential receptor-state consolidation in supersensitive patients — with the competing reading from the same mechanism: sustained full-agonist drive also drives D2 internalization/downregulation, which in a supersensitive system would *reduce* supersensitivity over time (self-limiting); which reading holds in vivo is unmeasured — "receptor-state consolidation" is the framework term at its ≤0.35 cap, not asserted as identical to the cited internalization pharmacology), C (paradoxical — D2/D3 agonism in a DA-deficient system may trigger dyskinesia or impulse dyscontrol). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. The receptor-state risk framing is the framework term ("consolidation", ≤0.35 cap) — aripiprazole carries the same framework framing, and the cited internalization pharmacology is a distinct process, not the same as the consolidation construct. *Rechallenge:* Within the initial titration only, and capped by the augmentation rule — escalation stops at the 0.375 mg/day threshold when augmentation signs appear, and steps above it are risk decisions (@Takahashi2017RLSaugmentation); a paradoxical or protracted-worsening reaction stops the readout at the reaction point, and @def:protracted-worsening then governs (do NOT rechallenge). If nausea at 0.125 mg: the DA supersensitivity phenotype is indicated (graded by the within-patient full-vs-partial contrast, @sec:nausea-threshold-dose) — diagnostic information obtained without permanent damage on the readout's own axis (the Mechanism C caveat — dyskinesia or impulse dyscontrol — is not excluded by the readout). *Rechallenge — formulation is not the lever:* ER 0.75 mg once daily is steady-state bioequivalent to IR 0.25 mg three times daily (AUC 17.4 vs 16.0 ng·h/mL, lower Cmax, higher Cmin) @Jenner2009PramipexoleERpk, so an IR-to-ER switch delivers the same exposure with a flatter peak and does not count as a lower-dose rechallenge — reduce the total daily dose and lengthen each titration step instead. *Discontinuation:* never abrupt. Dopamine-agonist withdrawal syndrome (DAWS: anxiety, paresthesia, insomnia, autonomic distress) is documented in the RLS-dose literature — the paper's cited anchor is a single RLS case report (n = 1) @Dorfman2013DAWSRLS — and mimics an ME/CFS crash; discriminate by pattern — DAWS begins within days of a dose cut, is anxiety- and autonomic-predominant, and has no exertion trigger, while a PEM crash is exertion-linked with the characteristic 3–9 day lag — and taper with iron and alpha-2-delta coverage as symptom bridges @MartinGarcia2026DAWSRLS. Monitoring, the structured taper, and the full DAWS-versus-crash discrimination rule: @pwarn:pramipexole-mecfs-safety.

=== Pravastatin

*Appears in:* Cross-reference matrix Group B.
Corrective — statin with pleiotropic anti-inflammatory effects; may reduce endothelial inflammation — muscle symptoms concern in ME/CFS


#finding(claim: [Monocyte-endothelial inflammation rate-limiting], explanation: [Monocyte-endothelial inflammation rate-limiting. Pravastatin's pleiotropic anti-inflammatory effects (independent of cholesterol lowering) reduce monocyte activation and endothelial dysfunction. Improvement confirms the endothelial-monocyte axis is the dominant vascular-inflammatory lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Endothelial-monocyte axis not rate-limiting], explanation: [Endothelial-monocyte axis not rate-limiting. If pravastatin fails but losartan works → TGF-β-driven vascular pathology is dominant. If pravastatin fails but pentoxifylline works → the vascular lesion is hemorrheologic (RBC), not endothelial-inflammatory.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Myopathy/muscle pain at low dose], explanation: [Myopathy/muscle pain at low dose → statin-induced mitochondrial CoQ10 depletion — confirms the patient's mitochondrial reserve cannot tolerate even modest CoQ10 depletion (Pattern 4). The myopathy IS diagnostic: the patient is CoQ10-dependent; statin-induced HMG-CoA reductase inhibition also blocks CoQ10 synthesis. If CoQ10 co-administration prevents myopathy → confirms the mechanism was CoQ10 depletion.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (statin-induced myopathy → mitochondrial CoQ10 depletion → worsened mitochondrial function in already-energetically-impaired muscle). *Protracted risk:* Low. *Permanent risk:* Very Low (myopathy reverses with discontinuation + CoQ10 supplementation). *Rechallenge:* Yes, with CoQ10 co-administration (200--400 mg/day) starting 2 weeks before pravastatin. If myopathy at low dose despite CoQ10: the statin sensitivity is intrinsic, not CoQ10-mediated — pravastatin is contraindicated; use non-statin anti-inflammatory approaches. The CoQ10 co-administration converts a toxicity into a diagnostic probe.

=== Prazosin

*Appears in:* @sec:glymphatic-cascade M2, cross-reference matrix.
#strong[HD] Threshold-modulatory — α1 antagonist reducing noradrenergic hyperactivity; limited ME/CFS data.


#finding(claim: [NE-mediated vasoconstriction was suppressing glymphatic flow], explanation: [NE-mediated vasoconstriction was suppressing glymphatic flow — improved morning symptoms (headache, brain fog, sleep quality) confirms glymphatic impairment is NE-driven. Peripheral α1 antagonism reduces vasoconstriction → glymphatic drainage restored.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Glymphatic flow not NE-mediated], explanation: [Glymphatic flow not NE-mediated; or LC-NE vasomotion is not the bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [OH at 0.5 mg → α1-dependent standing BP], explanation: [OH at 0.5 mg → α1-dependent standing BP — neuropathic POTS confirmed (Pattern 1). No OH at 1 mg → BP not α1-dependent — hyperadrenergic POTS with central sympathetic overactivation (Pattern 5). Nightmares/vivid dreams → REM sleep α1 regulation — confirms α1 blockade enhances REM.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (OH → cerebral hypoperfusion → PEM from ischemic stress if dose too high or taken during daytime). Reversible with drug clearance (half-life approximately 2--3h). *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, at 0.25--0.5 mg at bedtime only. If OH at 0.5 mg: α1-dependent BP confirmed — diagnostic; the dose was too high. If no OH at 1 mg + no glymphatic benefit: glymphatic pathology is not NE-driven.

=== Prucalopride

*Appears in:* Cross-reference matrix, @subsec:gastroparesis, @oq:gastroparesis-enteric-icc-loss-mecfs (5-HT4-response discriminates receptor-mediated from structural ICC/enteric-neuron gastroparesis).
#strong[HD] Threshold-modulatory — selective 5-HT#sub[4] agonist; prokinetic that bypasses D2/motilin; no QT-signal in trials @Patel2024SHT4Gastroparesis but not approved for gastroparesis in all jurisdictions.


#finding(claim: [5-HT4-mediated gastric emptying rate-limiting], explanation: [5-HT4-mediated gastric emptying rate-limiting. Prucalopride's selective 5-HT4 agonism enhances cholinergic-driven peristalsis and gastric accommodation → improved emptying confirms the 5-HT4/enteric-cholinergic pathway is functional and rate-limiting, distinct from D2 (domperidone/metoclopramide) and motilin (erythromycin) nodes.], certainty: [Low], level: [Partial root cause])

#finding(claim: [5-HT4 not rate-limiting], explanation: [5-HT4 not rate-limiting. If prucalopride fails but a D2 or motilin prokinetic works → the emptying lesion is D2- or motilin-mediated, not 5-HT4. If all prokinetics (5-HT4, D2, motilin) fail → the lesion is downstream of receptor-driven motility: structural enteric-neuron/ICC loss, ganglionic AChR blockade, or severe efferent denervation (see @oq:gastroparesis-enteric-icc-loss-mecfs, @spec:gastroparesis-autoimmune-ganglionic-blockade).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Headache/diarrhoea at standard dose], explanation: [Headache/diarrhoea at standard dose → 5-HT4 engagement confirmed (Pattern 4). Abdominal cramping → enhanced peristalsis — the enteric cholinergic machinery is intact and responsive to 5-HT4 drive; confirms functional, non-structural gastroparesis.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening — 5-HT4 agonism is reversible and receptor-directed. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes. Lowest-risk prokinetic option where the gastroparesis is receptor-driven; a null response is itself diagnostic (points to structural or autoimmune, not functional 5-HT4, pathology).

=== Prednisolone

*Appears in:* Cross-reference matrix (same diagnostic as Corticosteroids group entry).
#strong[HD] Threshold-modulatory — suppresses inflammation broadly via glucocorticoid receptor; does not address inflammatory driver — HPA suppression risk.


#finding(claim: [Inflammation steroid-responsive], explanation: [Inflammation steroid-responsive — same diagnostic as the Corticosteroids group entry (Prednisone, Methylprednisolone, Hydrocortisone). Prednisolone is the active metabolite of prednisone — bypasses hepatic conversion; preferred in hepatic impairment.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Steroid-resistant inflammation], explanation: [Steroid-resistant inflammation — same null diagnostic as Corticosteroids group entry.], certainty: [Low], level: [Partial root cause])

#strong[SE] Same as Corticosteroids group entry — crash on taper, HPA suppression, steroid-induced hyperglycemia, osteoporosis with prolonged use.

#strong[W] *Mechanism:* J (HPA axis suppression) + E (corticosteroid withdrawal syndrome). Same worsening risk profile as the Corticosteroids group entry. *Protracted risk:* Moderate--High. *Permanent risk:* Low--Moderate. See Corticosteroids group entry for full worsening risk analysis. *Rechallenge:* Short courses only; taper over weeks. Prednisolone preferred over prednisone in hepatic impairment (prednisone requires hepatic conversion to prednisolone).

=== Pregnenolone

*Appears in:* @sec:trpm3-cascade A2, cross-reference matrix.
#strong[HD] Substrate-repletion — neurosteroid precursor upstream of all steroid hormones.


#finding(claim: [TRPM3 dysfunction rate-limiting], explanation: [TRPM3 dysfunction rate-limiting. Pregnenolone sulfate is a positive allosteric modulator of TRPM3 — improvement confirms the TRPM3 channel is present and pregnenolone-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [TRPM3 not rate-limiting or not pregnenolone-responsive], explanation: [TRPM3 not rate-limiting or not pregnenolone-responsive. If LDN works but pregnenolone doesn't → TRPM3 gating is not the lesion; the opioid-TLR4 pathway is dominant.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — neurosteroid supplement. Sedation at high doses → GABAergic potentiation from pregnenolone conversion to allopregnanolone.

#strong[W] *Mechanism:* J (exogenous neurosteroid → potential feedback suppression of endogenous neurosteroid synthesis — theoretical; much weaker than corticosteroid HPA suppression). *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable with the Mechanism-J caution in force — repeated cycles deepen the feedback suppression of endogenous neurosteroid synthesis; not unconditional. The combination LDN + pregnenolone provides complementary TRPM3 probes — LDN tests TRPM3's opioid-gating pathway; pregnenolone tests TRPM3's neurosteroid-gating pathway. Discordant results narrow the lesion within TRPM3 signaling.

=== Psilocybin

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — 5-HT2A agonist inducing neuroplastic states — research-stage.


#finding(claim: [5-HT2A-mediated central sensitization or maladaptive neural network entrenchment rate-limiting], explanation: [5-HT2A-mediated central sensitization or maladaptive neural network entrenchment rate-limiting. Psilocybin promotes neuroplasticity via 5-HT2A agonism → disruption of entrenched maladaptive pain/fatigue networks → improvement confirms the CNS lesion is network-level (plasticity-entrenched), not synaptic or metabolic.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Central sensitization not 5-HT2A-mediated or not plasticity-entrenched], explanation: [Central sensitization not 5-HT2A-mediated or not plasticity-entrenched. If psilocybin produces acute psychedelic effects without post-session improvement → 5-HT2A receptors are present and functional but neuroplastic reorganization did not occur — the networks are not 5-HT2A-malleable.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Acute anxiety/panic during session], explanation: [Acute anxiety/panic during session → 5-HT2A activation unmasks limbic hyper-reactivity — confirms the serotonergic system is intact but fragile (Pattern 4). The acute reaction IS diagnostic: maps the limbic 5-HT2A sensitivity. Prolonged perceptual disturbances (HPPD) → 5-HT2A receptor-state consolidation — rare but potentially persistent. Cardiovascular stress (acute hypertension, tachycardia) → 5-HT2B-mediated valvular concern only with chronic use; acute BP/HR increase may trigger PEM (Pattern B).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (acute cardiovascular stress from session → HR/BP increase → metabolic PEM in vulnerable patients), C (paradoxical — severe acute anxiety → psychological trauma → chronic sympathetic overactivation). *Protracted risk:* Low. *Permanent risk:* Very Low (HPPD is rare; the psychological-trauma pathway is the main permanent-risk mechanism). *Rechallenge:* Never if severe psychological adverse event occurred — the trauma pathway for permanent damage is real. Psilocybin is not clinically available for ME/CFS — investigational only. The mechanism (neuroplastic network reorganization) is distinct from all other probes in this chapter — 5-HT2A-mediated plasticity is a unique pharmacodiagnostic window.

=== Pyridostigmine

*Appears in:* @sec:aimm-cascade F0, @sec:aimm-cascade F1, cross-reference matrix, @subsec:gastroparesis, @spec:gastroparesis-autoimmune-ganglionic-blockade (cholinergic-enhancement response distinguishes functional efferent ACh deficit from ganglionic AChR blockade), @oq:gastroparesis-enteric-icc-loss-mecfs.
Corrective — acetylcholinesterase inhibitor enhancing ganglionic transmission + parasympathetic tone; compensates for impaired autonomic neurotransmission


#finding(claim: [Cholinergic signaling intact], explanation: [Cholinergic signaling intact — improves preload, HRV, and GI motility. AChE inhibition confirms the vagal efferent pathway is functional and rate-limiting. Modest VO₂ improvement (+0.9~mL/kg/min, $p = 0.002$ @Joseph2022neurovascularDysreg) suggests approximately 10% of the O₂ extraction deficit is perfusion-mediated; the remaining approximately 90% may be structural (capillary BM thickening — Step F0 @sec:aimm-cascade).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Vagal efferent non-functional], explanation: [Vagal efferent non-functional — DMV damage, ganglionic AChR AAb, or structural vagal lesion. If pyridostigmine fails but ivabradine works → HR is the bottleneck, not vagal tone. If pyridostigmine fails AND all other perfusion-enhancing interventions (midodrine, compression, pentoxifylline) also fail → the deficit is structural capillary BM thickening (Step F0) — no amount of improved blood flow can accelerate O₂ diffusion through a pathologically thickened capillary wall. This is the most important null inference: pyridostigmine failure in the context of multi-modal perfusion intervention failure shifts the diagnostic focus from functional perfusion deficits to structural capillary pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GI cramping at 30 mg], explanation: [GI cramping at 30 mg → gut muscarinic hypersensitivity — enteric cholinergic denervation with compensatory receptor upregulation (Pattern 3). The cramping IS diagnostic: it confirms the gut cholinergic system is intact but hypersensitive.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Pyridostigmine is a quaternary amine — does not cross BBB; peripheral effects only. No neuronal damage, mitochondrial dysfunction, immune activation, or HPA suppression. *Protracted risk:* Very Low. *Permanent risk:* Very Low. One of the safer drugs in the ME/CFS pharmacopeia (a comparative impression, not a no-contraindication finding — the contraindication named in the Rechallenge clause applies). *Rechallenge:* Acceptable except with mechanical GI/GU obstruction (the label contraindication) — and with particular caution, not absolute avoidance, in asthma or bronchospasm, bradycardia, or peptic ulcer (label warnings/precautions; the label is not in this book's bibliography — the class attribution is the book's reading) — at lower dose (10--15 mg). The GI cramping is diagnostic information (cholinergic hypersensitivity), not an adverse outcome.

=== Quercetin

*Appears in:* Cross-reference matrix Group C, @sec:nad-cascade G2.
#strong[HD] Threshold-modulatory — mast cell stabilizer + PI3K inhibitor + COMT inhibitor + antioxidant; multi-target flavonoid.


#finding(claim: [CD38-mediated NAD⁺ degradation rate-limiting], explanation: [CD38-mediated NAD⁺ degradation rate-limiting. Quercetin's CD38 inhibition preserves NAD⁺ pools — confirms CD38 is the dominant NAD⁺ sink.], certainty: [Low], level: [Partial root cause])

#finding(claim: [CD38 not the dominant NAD⁺ sink], explanation: [CD38 not the dominant NAD⁺ sink. If NMN/NR alone works → CD38 not rate-limiting. If NMN/NR alone worsens (futile cycle) but quercetin + NMN/NR is beneficial → CD38 confirmed as the sink.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — flavonoid supplement. Null non-informative alone, but diagnostic when combined with NMN/NR. The quercetin + NMN/NR combination is the probe — quercetin alone has no therapeutic or diagnostic value without NAD⁺ precursor co-administration.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Flavonoid supplement. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Best used as a combinatorial probe with NMN/NR — the combination tests whether CD38 is the NAD⁺ sink.

=== Quinine (Quinine Sulfate)

*Appears in:* Cross-reference matrix.
#strong[HD] Warning — OFF-LABEL CRAMP USE IS NOT RECOMMENDED. Quinine is FDA-boxed-warned and restricted (2010) for off-label leg/muscle-cramp use because serious adverse events outweigh its marginal, publication-bias-inflated efficacy. Its anti-cramp action is *proposed* to involve blockade of skeletal-muscle sodium and potassium channels (the specific Nav1.4 / Kv7-KCNQ attribution is pharmacologic proposal, not established), which is mechanistically relevant to the cramp/myotonia differential, but quinine itself is not a viable ME/CFS treatment probe: there are *zero ME/CFS studies*, and the general-population safety signal is strongly adverse. Documented as a caution, not an endorsement.

#finding(claim: [Quinine reduces cramp frequency only marginally and unreliably], explanation: [Quinine reduces leg-cramp frequency by a small, partly publication-bias-inflated amount. Cochrane review: 23 RCTs / 1586 patients found limited benefit with an unfavorable risk–benefit balance. The effect shrinks further once unpublished data are included. This marginal effect does not offset the serious adverse-event profile.], certainty: [High], level: [Limitation])

#finding(claim: [Cramp response to quinine is not a safe ion-channel probe in ME/CFS], explanation: [A positive cramp response to quinine cannot be used to infer skeletal-muscle sodium-channel dysfunction, because the drug's serious adverse-event risk (immune thrombocytopenia, drug-induced thrombotic microangiopathy, QT prolongation, hemolysis in G6PD deficiency, cinchonism) makes diagnostic challenge unsafe and because no ME/CFS efficacy or safety data exist. Sodium-channel blockers (mexiletine, carbamazepine) reduce *myotonia* per the Cochrane review — a distinct condition from idiopathic cramps — and remain prescription drugs with their own risks, so they are not a general cramp probe.], certainty: [Low], level: [Limitation])

#strong[SE] Cramp relief with quinine → *does not* warrant continued use — the benefit is marginal and the hematologic/cardiovascular risk is real. Tinnitus, nausea, headache (cinchonism) → dose-related toxicity. Palpitations, syncope → QT-prolongation warning. Unexplained bruising/petechiae → immune thrombocytopenia — stop immediately.

#finding(claim: [The quinine harm signal is partly indication-confounded, but the boxed warning still applies], explanation: [A portion of the strong quinine adverse-event signal (immune thrombocytopenia, QT prolongation) comes from an older, multimorbid, polypharmacy population taking the drug for cramps — some confounding by indication is likely @Liles2016QuinineAdverse @Haeusler2018QuinolineCardiotoxicity. Whether the full harm rate transfers to a younger, otherwise healthier ME/CFS cohort is uncertain. This does not change the recommendation: the FDA boxed warning applies regardless, there is no ME/CFS efficacy evidence, and the additive QT risk with common ME/CFS co-prescriptions (amitriptyline, trazodone, beta-blockers, sedating antihistamines) remains. Certainty: 0.45 — some portion of the harm signal is indication/confounding, but the residual drug-attributable risk is non-zero. Consequence: quinine is genuinely risky, but its danger is seen partly in sicker, older patients — a younger ME/CFS patient should still not take it for cramps, for the combined reasons of unproven benefit and real, non-zero risk.], certainty: [Low], level: [Limitation])

#strong[W] *Mechanism:* A (direct pharmacodynamic damage — QT prolongation/cardiotoxicity and hemolysis in G6PD deficiency at therapeutic doses). Contraindications: G6PD deficiency, pregnancy (abortifacient/teratogenic), prolonged QT, prior quinine hypersensitivity, thrombocytopenia history, myasthenia gravis, liver/renal impairment. *Drug interactions (major):* additive QT-prolongation with amitriptyline, trazodone, beta-blockers, and sedating antihistamines — a serious TdP risk in ME/CFS patients on these common co-prescriptions. *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate (immune-mediated thrombocytopenia/TMA can be severe). *Rechallenge:* Not recommended — the serious adverse-event profile makes re-exposure unsafe without clear indication. Off-label cramp use should be avoided entirely. *Monitoring:* none applicable for off-label use — the drug should not be initiated for cramps; if exposure occurs, monitor platelets, ECG, and for tinnitus/cinchonism. *Stopping criteria:* stop immediately for unexplained bruising/petechiae, palpitations, syncope, tinnitus, or visual disturbance.

*Consequence:* If you have ME/CFS and get leg or muscle cramps, quinine is a treatment to avoid — it is not studied in ME/CFS, it barely helps cramps in the general population, and it carries serious, documented risks including heart-rhythm problems, bleeding (low platelets), a destructive form of anemia in people with G6PD deficiency, and a higher risk if you are already taking common ME/CFS medications such as amitriptyline, trazodone, or beta-blockers. Better-supported cramp approaches (magnesium where appropriate, stretching, sodium-channel options only under specialist care) should be considered instead. (Severity applicability: unknown — no ME/CFS studies; general-population data not stratified by severity.)

=== Rapamycin (Sirolimus)

*Appears in:* @sec:aimm-cascade F4, cross-reference matrix Group A.
Corrective — mTORC1 inhibition restoring autophagy and reducing senescence; mTORC1/C2 dose selectivity critical


#finding(claim: [mTORC1-driven metabolic pathology rate-limiting], explanation: [mTORC1-driven metabolic pathology rate-limiting. mTORC1 inhibition restores mitophagy — confirms hyperactive mTORC1 is suppressing mitochondrial quality control.], certainty: [Low], level: [Partial root cause])

#finding(claim: [mTORC1 not rate-limiting], explanation: [mTORC1 not rate-limiting; or mTORC2 side effects prevent titration to therapeutic dose. If rapamycin fails at low dose but metformin works → AMPK is the dominant metabolic pathway; mTORC1 is not the bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Immunosuppression at \<3 mg/week], explanation: [Immunosuppression at \<3 mg/week → mTORC1/C2 selectivity narrow — mTORC2 inhibition at low weekly dose indicates high sensitivity; therapeutic window is too narrow (Pattern 4). Hyperlipidemia → hepatic mTORC1 sensitive — confirms systemic mTORC1 engagement at low dose. Mouth ulcers → mTORC1-mediated mucosal turnover is rapamycin-sensitive.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (mTORC2 inhibition at higher doses → immunosuppression, impaired wound healing, metabolic dysregulation), G (cumulative immunosuppression with prolonged use → infection susceptibility). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. mTORC2-mediated effects reverse with drug clearance. *Rechallenge:* At lower weekly dose (1--2 mg/week) if mTORC2 side effects were the limiting factor. If mTORC2 effects at \<3 mg/week: the therapeutic window is too narrow — rapamycin is inaccessible.

=== Rasagiline / Selegiline

*Appears in:* Cross-reference matrix Group B.
#strong[HD] Threshold-modulatory — MAO-B inhibitor increasing dopamine availability; compensates for deficient dopamine tone.


#finding(claim: [DA degradation rate-limiting for synaptic DA], explanation: [DA degradation rate-limiting for synaptic DA — accelerated DA turnover confirmed. MAO-B inhibition preserves synaptic DA, confirming that degradation (not synthesis or release) is the dominant DA clearance mechanism.], certainty: [Low], level: [Partial root cause])

#finding(claim: [DA degradation not rate-limiting], explanation: [DA degradation not rate-limiting. Synthesis, release, or postsynaptic is the bottleneck. If rasagiline fails but methylphenidate works → reuptake is the dominant clearance mechanism, not degradation.], certainty: [Low], level: [Partial root cause])

#strong[SE] Serotonin syndrome at standard dose → CYP2D6 poor metabolizer (selegiline) or idiosyncratic 5-HT sensitivity (rasagiline). Rasagiline-safe but selegiline-toxic → MAO-A crossover — selegiline loses MAO-B selectivity at higher doses. No DA benefit from either → COMT or DAT dominates DA clearance.

#strong[W] *Mechanism:* A (MAO-B irreversible inhibition → 2--4 weeks to resynthesize enzyme after discontinuation. In a patient dependent on MAO-B for DA recycling, this can trigger a protracted crash.) Serotonin syndrome from MAO-A crossover → metabolic PEM from autonomic instability. *Protracted risk:* Low--Moderate. *Permanent risk:* Low. MAO-B inhibition is irreversible but enzyme resynthesis restores function within weeks. *Rechallenge:* Rasagiline preferred over selegiline (no amphetamine metabolites, better MAO-B selectivity). If serotonin syndrome occurred: MAO-A crossover confirmed; all MAO inhibitors are contraindicated.

=== Reishi (Ganoderma lucidum)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — immunomodulatory polysaccharides.


#finding(claim: [Immunomodulatory and mast-cell-stabilizing effects rate-limiting], explanation: [Immunomodulatory and mast-cell-stabilizing effects rate-limiting. Reishi's β-glucans (immunomodulatory) + triterpenes (mast cell-stabilizing, anti-inflammatory) provide dual action — improvement confirms the immune-mast cell axis is reishi-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Immune-mast cell axis not reishi-responsive], explanation: [Immune-mast cell axis not reishi-responsive. Low-potency nutraceutical — null non-informative.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — well-tolerated. Rare hepatotoxicity at high doses of certain extracts — standard mushroom supplement caution. No specific ME/CFS diagnostic side effects.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Medicinal mushroom supplement. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Standardized to polysaccharides and triterpenes is essential — the diagnostic reliability depends on consistent active compound delivery. The null is confounded by product quality; source verification is critical.

=== Resveratrol

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Substrate-repletion + Corrective — SIRT1 activator + antioxidant; limited bioavailability.


#finding(claim: [SIRT1/AMPK-mediated mitochondrial biogenesis and metabolic reprogramming rate-limiting], explanation: [SIRT1/AMPK-mediated mitochondrial biogenesis and metabolic reprogramming rate-limiting. Resveratrol activates SIRT1 (NAD⁺-dependent) and AMPK → improved mitochondrial function confirms the SIRT1/AMPK metabolic axis is resveratrol-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [SIRT1/AMPK not rate-limiting], explanation: [SIRT1/AMPK not rate-limiting. If resveratrol fails but metformin works → AMPK is rate-limiting but resveratrol's AMPK activation is too weak. If resveratrol fails but NMN works → NAD⁺ is the bottleneck; SIRT1 activation alone (without NAD⁺ substrate) is insufficient.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — polyphenol supplement. Poor bioavailability is the main confound — standard resveratrol has approximately 0% systemic bioavailability; only specific formulations (micronized, combined with piperine) achieve detectable plasma levels. GI upset at high doses.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Polyphenol supplement. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Bioavailability confound is critical for diagnostic interpretation — only micronized or piperine-combined formulations should be used for probing. Non-bioavailable resveratrol produces guaranteed false negatives.

=== Rhodiola (Rhodiola rosea)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — adaptogen with monoamine modulation reducing fatigue perception.


#finding(claim: [Catecholamine and mitochondrial function rate-limiting for fatigue], explanation: [Catecholamine and mitochondrial function rate-limiting for fatigue. Rhodiola enhances mitochondrial function and modulates serotonin/dopamine — improvement confirms the fatigue is catecholamine/mitochondrial-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Fatigue not rhodiola-responsive], explanation: [Fatigue not rhodiola-responsive. The activating effect may be poorly tolerated in severe ME/CFS — null may reflect intolerance rather than mechanism absence.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Activation → overstimulation in severe ME/CFS], explanation: [Activation → overstimulation in severe ME/CFS — the activating effect triggers anxiety, insomnia, and PEM in patients near their energy ceiling (Pattern 4). The activation IS diagnostic: the patient's sympathetic system is on a hair trigger; adaptogenic activation exceeds the system's tolerance. If activation without benefit: the catecholamine/mitochondrial system is present but already at ceiling — further activation is counterproductive.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (activation → increased metabolic rate → PEM in patients with narrow energy envelope). *Protracted risk:* Very Low. *Permanent risk:* Very Low. Activation resolves with drug clearance. *Rechallenge:* Yes, at lower dose (50--100 mg) in less severe patients. If activation at standard dose: the patient's sympathetic system is at ceiling — adaptogens are relatively contraindicated in severe ME/CFS. The activation threshold maps the patient's catecholamine reserve.

=== Rintatolimod (Ampligen)

*Appears in:* Cross-reference matrix Group A.
Corrective — TLR3 agonist restoring RNase L pathway and innate antiviral immunity — research-stage


#finding(claim: [TLR3-mediated antiviral response deficiency rate-limiting], explanation: [TLR3-mediated antiviral response deficiency rate-limiting. Rintatolimod (poly I:poly C12U) activates TLR3 → induces type I interferon → restores antiviral defenses. Improvement confirms the lesion is a defective innate antiviral response (not persistent virus per se) — the immune system fails to clear latent virus.], certainty: [Low], level: [Partial root cause])

#finding(claim: [TLR3 pathway not the lesion], explanation: [TLR3 pathway not the lesion — persistent virus may be absent, or the antiviral defect is downstream of TLR3. If rintatolimod fails but valacyclovir/valganciclovir works → viral replication is the dominant pathology; the antiviral response is adequate; the virus load itself is the bottleneck.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Infusion reactions], explanation: [Infusion reactions → TLR3 activation with cytokine release — confirms the immune system is TLR3-responsive (Pattern 2). Flare at 24--48h → interferon-mediated sickness behavior — confirms IFN pathway is intact; the flare mimics ME/CFS symptoms (the same IFN pathways driving the disease are being activated therapeutically).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (infusion-day metabolic cost + IFN-mediated flare → PEM from procedure-day exertion + cytokine-induced sickness behavior). The flare IS the mechanism of action — it confirms TLR3 is functional. *Protracted risk:* Low. *Permanent risk:* Very Low. The flare resolves as the therapeutic antiviral response develops. *Rechallenge:* Yes, if flare was tolerable and therapeutic benefit followed. Rintatolimod is the only drug with RCT evidence in ME/CFS but access is extremely limited. The TLR3 probe maps whether the antiviral response defect is at the receptor level — distinct from direct antivirals (which bypass the immune response).

=== Rituximab

*Appears in:* @sec:gpcr-cascade I1, cross-reference matrix.
Corrective — depletes CD20+ B cells (short-lived plasmablast source); spares long-lived plasma cells (CD20−) — response often transient


#finding(claim: [B-cell-driven AAb pathogenic], explanation: [B-cell-driven AAb pathogenic — B-cell depletion removes AAb source and restores function. If transient → plasma cells drive chronicity — initial response then loss as B cells repopulate and AAb return.], certainty: [Low], level: [Partial root cause])

#finding(claim: [AAb from CD20− plasma cells (rituximab-spared)], explanation: [AAb from CD20− plasma cells (rituximab-spared) — the AAb source is not accessible to B-cell depletion. If rituximab fails but daratumumab works → plasma-cell-driven, not B-cell-driven.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Transient response], explanation: [Transient response → B-cell repopulation confirms AAb source — the timing of response loss maps the B-cell repopulation kinetics (Pattern 2). Infusion reactions → intact immune recognition. Late-onset neutropenia → bone marrow niche affected.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* D (late-onset neutropenia, secondary immunodeficiency → persistent infection susceptibility that outlasts B-cell repopulation because bone marrow niche was damaged). B (infusion reaction → inflammatory flare → PEM). *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate. Prolonged immunosuppression can cause permanent decline through severe infection during the B-cell-depleted window. *Rechallenge:* Only with documented AAb, infection prophylaxis, and immunoglobulin monitoring. If transient response with loss on B-cell repopulation: confirm plasma-cell source — consider daratumumab if accessible. If permanent worsening from infection: rituximab is no longer accessible.

=== Rizatriptan

*Appears in:* Cross-reference matrix.
#strong[HD] Symptomatic — 5-HT1B/1D agonist aborting migraine pain; does not address trigger.


#finding(claim: [5-HT1B/1D-mediated migraine pathology rate-limiting in ME/CFS patients with comorbid migraine], explanation: [5-HT1B/1D-mediated migraine pathology rate-limiting in ME/CFS patients with comorbid migraine. Rizatriptan's rapid onset (faster than sumatriptan) confirms the migraine is triptan-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Migraine not 5-HT1B/1D-mediated], explanation: [Migraine not 5-HT1B/1D-mediated — non-triptan-responsive migraine (CGRP-mediated, inflammatory). If rizatriptan fails but sumatriptan works → the triptan PK profile matters; rizatriptan's rapid metabolism is the bottleneck. If rizatriptan fails but CGRP antagonists work → the vasodilation is CGRP-mediated, not 5-HT-mediated.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Chest pressure/tightness], explanation: [Chest pressure/tightness → coronary 5-HT1B-mediated vasoconstriction — confirms coronary 5-HT1B receptor engagement. The chest pressure IS diagnostic: it confirms the patient has 5-HT1B-sensitive coronary arteries; triptans are relatively contraindicated. No vasoconstriction symptoms → the patient's vascular 5-HT1B receptors are tolerant.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (coronary vasoconstriction → myocardial ischemia if undiagnosed CAD). Resolves with drug clearance (half-life 2--3h). *Protracted risk:* Very Low. *Permanent risk:* Very Low (unless MI from severe vasospasm in CAD). *Rechallenge:* Never if cardiac chest pressure occurred — coronary 5-HT1B sensitivity confirmed; all triptans contraindicated. If tolerated: use for acute migraine per standard triptan protocol — this is a standard therapeutic probe, not an ME/CFS-specific diagnostic.

=== Roflumilast

*Appears in:* Cross-reference matrix Group B.
#strong[HD] Threshold-modulatory — PDE4 inhibitor reducing cAMP degradation; broad anti-inflammatory — GI side effects limit use.


#finding(claim: [PDE4-mediated inflammation rate-limiting], explanation: [PDE4-mediated inflammation rate-limiting — cAMP degradation in immune cells is the bottleneck. Roflumilast inhibits PDE4 → increased cAMP → suppressed TNF-α, IL-17, and other pro-inflammatory cytokines. Improvement confirms PDE4-driven inflammatory cytokine production is the dominant pathology.], certainty: [Low], level: [Partial root cause])

#finding(claim: [PDE4 not rate-limiting for inflammation], explanation: [PDE4 not rate-limiting for inflammation. If roflumilast fails but montelukast works → leukotrienes are dominant, not cAMP-mediated cytokines. If roflumilast fails but colchicine works → inflammasome-driven; cAMP augmentation doesn't suppress NLRP3 assembly.], certainty: [Low], level: [Partial root cause])

#strong[SE] GI toxicity (diarrhea, nausea) → gut PDE4 inhibition is the limiting factor — PDE4 is load-bearing for gut cAMP homeostasis; the GI ceiling prevents therapeutic systemic dosing (Pattern 4). Weight loss → PDE4-mediated lipolysis — confirms systemic PDE4 engagement. Psychiatric effects → CNS PDE4 (PDE4D) is involved in mood regulation — confirms CNS penetration.

#strong[W] *Mechanism:* C (paradoxical — CNS PDE4D inhibition → mood dysregulation). *Protracted risk:* Low. *Permanent risk:* Very Low. Psychiatric effects resolve with drug clearance. *Rechallenge:* Yes, with GI management and psychiatric monitoring. If GI ceiling prevents therapeutic dose: PDE4-driven inflammation is present but gut PDE4 sensitivity prevents access — use apremilast (PDE4 inhibitor with better GI tolerability) as alternative. The GI ceiling maps the gut cAMP dependence.

=== SAMe (S-Adenosyl Methionine)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Substrate-repletion — methyl donor supporting methylation cycle.


#finding(claim: [Methylation cycle deficiency rate-limiting for neurotransmitter synthesis and DNA methylation], explanation: [Methylation cycle deficiency rate-limiting for neurotransmitter synthesis and DNA methylation. SAMe is the universal methyl donor — improvement confirms methylation is the bottleneck for serotonin, dopamine, and creatine synthesis.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Methylation not rate-limiting], explanation: [Methylation not rate-limiting. If SAMe fails but B12 works → the methylation lesion is B12-dependent (homocysteine → methionine); SAMe bypasses this step but the lesion was B12, not SAMe synthesis. If SAMe fails but L-DOPA works → the catecholamine lesion is downstream — synthesis, not methylation.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Activation/mania at standard dose (400--800 mg)], explanation: [Activation/mania at standard dose (400--800 mg) → the methylation-dependent catecholamine synthesis is intact and hyper-responsive — SAMe pushed catecholamine production over the ceiling (Pattern 4). The activation IS diagnostic: it confirms methylation is functional and the catecholamine system is SAMe-sensitive. GI upset → standard SAMe GI intolerance.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — mania/hypomania from catecholamine surge in methylation-sensitive patients). *Protracted risk:* Very Low. *Permanent risk:* Very Low. Mania resolves with SAMe clearance. *Rechallenge:* Never if mania/hypomania occurred — the methylation-sensitive catecholamine phenotype is confirmed. Use at low dose (200 mg) with upward titration. SAMe should be combined with B12 + folate for a full methylation cycle probe.

=== Selenium

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion — repletes selenium if deficient; supports glutathione peroxidase and thyroid function.


#finding(claim: [Selenoprotein deficiency rate-limiting for antioxidant defense (GPX, TXNRD) and thyroid function], explanation: [Selenoprotein deficiency rate-limiting for antioxidant defense (GPX, TXNRD) and thyroid function. Selenium repletion restores GPX and TXNRD activity — improvement confirms selenoprotein deficiency is the dominant antioxidant lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Selenium not rate-limiting], explanation: [Selenium not rate-limiting. GPX activity normal despite supplementation → glutathione recycling is intact. If selenium fails but NAC works → the glutathione synthesis is the bottleneck, not GPX-dependent recycling.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal at recommended doses (< 200 μg/day). Toxicity at supratherapeutic doses (> 400 μg/day) → selenosis (garlic breath, hair loss, nail changes, neuropathy). No diagnostic value for ME/CFS per se — toxicity implies supraphysiologic dosing.

#strong[W] *Mechanism:* A (selenosis at supratherapeutic doses — peripheral neuropathy). *Protracted risk:* Very Low at standard doses. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable at < 200 μg/day. Selenium is often combined with NAC and CoQ10 for a full antioxidant-recycling probe. The GPX/TXNRD axis is one component of the broader antioxidant system.

=== Shoe Lift

*Appears in:* @sec:gerlier-pathway1 G1a, cross-reference matrix.
Corrective — mechanical correction of leg-length inequality; if skeletal asymmetry drives PEM via compensatory patterns, addresses the structural mismatch


#finding(claim: [Mechanical driver confirmed], explanation: [Mechanical driver confirmed — PEM from asymmetry-driven ATP drain. A shoe lift corrects leg-length discrepancy → reduced asymmetric muscle work → reduced metabolic cost of standing and walking.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Asymmetry non-contributory], explanation: [Asymmetry non-contributory. Direct to biochemical or autoimmune hypotheses. If shoe lift resolves symptoms partially → mechanical component present but not the sole driver.], certainty: [Low], level: [Partial root cause])

#strong[SE] None — mechanical intervention without pharmacologic side effects.

#strong[W] *Mechanism:* None. Passive mechanical correction. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. The shoe lift is a zero-risk diagnostic probe — if it works, it identifies a mechanically correctable component of PEM. If it doesn't: no harm done.

=== SkQ1

*Appears in:* Cross-reference matrix.
Corrective — mitochondria-targeted antioxidant reducing mitochondrial ROS at source — research-stage


#finding(claim: [Mitochondrial matrix ROS production rate-limiting], explanation: [Mitochondrial matrix ROS production rate-limiting — similar to MitoQ but with a different antioxidant payload (plastoquinone vs ubiquinone). SkQ1 targets the mitochondrial matrix with a different redox chemistry. Improvement confirms matrix-level oxidative stress and that the specific antioxidant chemistry matters.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Matrix ROS not rate-limiting], explanation: [Matrix ROS not rate-limiting; or the specific antioxidant payload is suboptimal. If SkQ1 fails but MitoQ works → ubiquinone-based (CoQ10-derived) antioxidant chemistry is required; plastoquinone-based is insufficient. If SkQ1 fails but NAC works → the ROS is extramitochondrial or generalized; matrix-targeted antioxidant is misdirected.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Paradoxical worsening], explanation: [Paradoxical worsening → same principle as CoQ10 and MitoQ (Pattern 5). The different antioxidant chemistries (plastoquinone vs ubiquinone) provide differential diagnostic resolution: which chemistry worsens maps the specific ROS species.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Same principle as MitoQ — paradoxical worsening is diagnostic. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Acceptable as a supervised research-stage probe — investigational, no long-term human safety data (the no-long-term-safety-data reasoning that screens NMN/NR (MitoQ's screen is the warfarin-interaction one)). SkQ1 is investigational — not commercially available. The SkQ1/MitoQ comparison provides the highest-resolution map of mitochondrial matrix ROS chemistry currently available.

=== Solriamfetol

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — DAT/NET inhibitor with mild TAAR1 agonism; pro-cognitive without amphetamine-level permanent risk.


#finding(claim: [DA/NE reuptake rate-limiting], explanation: [DA/NE reuptake rate-limiting — pure DNRI confirms presynaptic monoamine terminals are intact. Similar to methylphenidate but with different PK profile (longer half-life approximately 7h vs approximately 3--4h for methylphenidate).], certainty: [Low], level: [Partial root cause])

#finding(claim: [NE/DA reuptake not rate-limiting], explanation: [NE/DA reuptake not rate-limiting. Or cognitive lesion is postsynaptic. If atomoxetine worked but solriamfetol didn't → NE is rate-limiting but the DA component adds no benefit (pure NRI sufficient).], certainty: [Low], level: [Partial root cause])

#finding(claim: [BP/HR ceiling without cognition improvement], explanation: [BP/HR ceiling without cognition improvement → PFC α2A desensitized — the NE increase raises systemic BP/HR but PFC cognition doesn't respond (Pattern 4). Cognition improvement without BP/HR increase → DA bottleneck, not NE — the dopaminergic component is providing the benefit (Pattern 5).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (metabolic PEM from sustained NE/DA reuptake blockade — similar to methylphenidate but with longer half-life; sustained sympathetic activation may compound metabolic cost) + E (withdrawal after chronic use). *Protracted risk:* Low--Moderate. *Permanent risk:* Low. Similar to methylphenidate but less clinical experience in ME/CFS. *Rechallenge:* At lower dose with HR monitoring. Same principles as methylphenidate — careful activity pacing, concurrent mitochondrial support.

=== Spermidine

*Appears in:* Cross-reference matrix Group C.
Corrective — autophagy inducer supporting cellular renewal — research-stage; no ME/CFS data


#finding(claim: [Autophagic clearance deficit rate-limiting for mitochondrial quality control and protein-aggregate clearance], explanation: [Autophagic clearance deficit rate-limiting for mitochondrial quality control and protein-aggregate clearance. Spermidine induces autophagy via EP300 inhibition → clearance of damaged mitochondria and protein aggregates confirms the autophagic pathway is spermidine-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Autophagy not rate-limiting], explanation: [Autophagy not rate-limiting; or the autophagic machinery is deficient (not just EP300-suppressed). If spermidine fails but rapamycin works → mTORC1-mediated autophagy suppression (not EP300) is the dominant lesion. If spermidine fails but urolithin A works → mitophagy (PINK1/Parkin) specifically is the lesion; general autophagy enhancement is insufficient.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — dietary polyamine. GI effects at high doses → standard polyamine GI effect. No specific ME/CFS diagnostic side effects.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Dietary polyamine — endogenously present. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Spermidine + urolithin A combination probes both general autophagy (spermidine) and mitophagy (urolithin A) pathways — discordant results localize the autophagy defect to specific machinery.

=== SSRIs / SNRIs (as a Group)

*Appears in:* @sec:kynurenine-cascade H2a, cross-reference matrix.
#strong[HD] Threshold-modulatory — increase synaptic serotonin/norepinephrine; compensate for deficient monoamine tone without correcting the cause.


#finding(claim: [Serotonergic or noradrenergic deficiency rate-limiting for mood, pain, or sleep], explanation: [Serotonergic or noradrenergic deficiency rate-limiting for mood, pain, or sleep. SSRI response confirms 5-HT deficiency; SNRI response confirms NE/5-HT dual deficiency. Fluoxetine (long half-life) is the safest entry point.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Serotonergic/noradrenergic system not rate-limiting], explanation: [Serotonergic/noradrenergic system not rate-limiting. If SSRI fails but LDN works → neuroinflammation is dominant; the serotonergic system is not the primary lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Activation syndrome at initiation (anxiety, agitation, insomnia)], explanation: [Activation syndrome at initiation (anxiety, agitation, insomnia) → 5-HT1A autoreceptor desensitization lag — serotonergic system is present but slow to adapt. Severity of activation syndrome is ordinal: mild and transient → normal receptor adaptation; severe and prolonged → serotonergic system is hypersensitive and fragile (Pattern 4).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal-PEM convergence — SSRI/SNRI discontinuation syndrome: brain zaps, dizziness, dysautonomia, anxiety). The severity depends on: (a) drug half-life — fluoxetine (4--6 days, active metabolite 4--16 days) self-tapers and produces mildest withdrawal; paroxetine (approximately 21h, no active metabolite) produces most severe; (b) dose and duration; (c) taper speed — ME/CFS patients require 2--4× standard taper duration. *Protracted risk:* Low--Moderate. *Permanent risk:* Low. Withdrawal-triggered PEM can advance the ratchet. *Rechallenge:* Plan the exit before the entry. Choose long-half-life drug (fluoxetine first-line). Never start high-dose SNRI as first-line. Taper over months — 5--10% dose reduction every 2--4 weeks. If crash on discontinuation: reinstate low dose to stabilize, taper more slowly.

=== Sulforaphane

*Appears in:* Cross-reference matrix Group C.
Corrective — Nrf2 activator via Keap1 modification; activates endogenous anti-inflammatory programs; does not address Nrf2 activation trigger


#finding(claim: [Nrf2-dependent antioxidant defense deficiency rate-limiting], explanation: [Nrf2-dependent antioxidant defense deficiency rate-limiting. Sulforaphane is the most potent dietary Nrf2 activator → induces approximately 200+ cytoprotective genes including HO-1, NQO1, and glutathione synthesis enzymes. Improvement confirms the Nrf2 pathway is intact but under-activated.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Nrf2 pathway not the lesion], explanation: [Nrf2 pathway not the lesion — either Nrf2 is already maximally activated (ineffective due to downstream block) or the lesion is Nrf2-independent. If sulforaphane fails but NAC works → the ROS is thiol-mediated; direct glutathione precursor (not Nrf2 enzyme induction) is needed. If sulforaphane fails but DMF works → Nrf2 is rate-limiting but dimethyl fumarate's Nrf2 activation is more potent.], certainty: [Low], level: [Partial root cause])

#strong[SE] GI upset → standard isothiocyanate GI effect. No significant toxicity at standard doses (broccoli sprout extract equivalent). The Nrf2 probe has minimal risk — one of the safest pathway probes.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Dietary isothiocyanate. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Sulforaphane is the safer alternative to DMF for Nrf2 probing — no flushing, no mast cell degranulation. Standardized glucoraphanin (sulforaphane precursor) required — myrosinase enzyme activity determines sulforaphane yield.

=== Tacrolimus

*Appears in:* Cross-reference matrix Group B.
Corrective — calcineurin inhibitor suppressing T-cell activation; broad immunosuppression — nephrotoxicity risk


#finding(claim: [Calcineurin/NFAT-mediated T-cell activation rate-limiting], explanation: [Calcineurin/NFAT-mediated T-cell activation rate-limiting — similar diagnostic to cyclosporine but with different immunophilin binding (FKBP12 vs cyclophilin). Tacrolimus is more potent; if tacrolimus works where cyclosporine failed → FKBP12-mediated calcineurin inhibition is required.], certainty: [Low], level: [Partial root cause])

#finding(claim: [NFAT not rate-limiting], explanation: [NFAT not rate-limiting. If tacrolimus fails but cyclosporine works → cyclophilin-mediated calcineurin inhibition is required — the specific immunophilin matters. If both fail → T-cell autoimmunity is not rate-limiting.], certainty: [Low], level: [Partial root cause])

#strong[SE] Tremor → calcineurin-mediated cerebellar effect — more prominent than cyclosporine. Nephrotoxicity → same mechanism as cyclosporine (calcineurin-mediated renal vasoconstriction). Hyperglycemia → calcineurin-mediated β-cell toxicity — more prominent with tacrolimus than cyclosporine. Neurotoxicity (posterior reversible encephalopathy syndrome) → rare but serious.

#strong[W] *Mechanism:* A (nephrotoxicity, neurotoxicity), G (cumulative — same as cyclosporine). *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate. Same calcineurin inhibitor risk profile as cyclosporine but higher potency = higher therapeutic index but also higher toxicity potential. *Rechallenge:* Same conditions as cyclosporine — T-cell autoimmunity must be confirmed and monitoring intensive. The tacrolimus/cyclosporine comparison maps the specific immunophilin mediating the calcineurin lesion.

=== Taurine

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Substrate-repletion — amino acid with osmoregulation + antioxidant functions; repletes if deficient.


#finding(claim: [Taurine-mediated membrane stabilization, calcium regulation, or GABAergic tone rate-limiting], explanation: [Taurine-mediated membrane stabilization, calcium regulation, or GABAergic tone rate-limiting. Taurine stabilizes cell membranes, regulates intracellular Ca²⁺, and positively modulates GABA-A and glycine receptors. Multi-system improvement confirms taurine deficiency is the dominant lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Taurine not rate-limiting], explanation: [Taurine not rate-limiting. If taurine fails but magnesium works → the membrane/calcium lesion is Mg-dependent, not taurine-dependent. If taurine fails but glycine works → the inhibitory amino acid lesion is glycine-specific.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — sulfur-containing amino acid; well-tolerated. Sedation at 1--2 g → GABA-A/glycine receptor potentiation — confirms inhibitory neurotransmitter deficiency (Pattern 1). No sedation → taurine was adequate or receptors are desensitized.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Endogenous amino acid. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Taurine + magnesium is a common combination for muscle cramps, cardiac function, and sleep — probes overlapping but distinct mechanisms.

=== taVNS (Transcutaneous Auricular Vagus Nerve Stimulation)

*Appears in:* @sec:vagal-cascade, cross-reference matrix.
Corrective — enhances vagal tone activating cholinergic anti-inflammatory pathway; non-pharmacologic — research-stage


#finding(claim: [Auricular vagal afferent pathway intact and stimulable], explanation: [Auricular vagal afferent pathway intact and stimulable — parasympathetic tone is electrically augmentable via the auricular branch. taVNS increases HRV and reduces sympathetic tone non-invasively — improvement confirms the autonomic lesion is vagal-afferent-dependent.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Auricular vagal pathway non-stimulable], explanation: [Auricular vagal pathway non-stimulable — DMV efferent lesion, ganglionic AChR AAb, or the parasympathetic deficit is central (brainstem), not peripheral. If taVNS fails but pyridostigmine works → the vagal efferent pathway is functional but ACh degradation overwhelms release; electrical stimulation of afferents cannot overcome the efferent cholinergic deficit.], certainty: [Low], level: [Partial root cause])

#strong[SE] Auricular skin irritation → standard electrode contact dermatitis. No systemic side effects — the auricular vagus nerve carries only afferent fibers; no cardiac or respiratory effects at therapeutic intensities. Minimal — one of the safest autonomic probes.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Non-invasive electrical stimulation at the auricle — zero pharmacologic risk, zero surgical risk. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. taVNS is the preferred vagal diagnostic probe over invasive VNS — it provides the same diagnostic information (is the vagal pathway stimulable?) at zero permanent risk. If taVNS is positive: the vagal pathway is intact and stimulable — invasive VNS may be considered if sustained benefit is needed. If taVNS is negative: the vagal lesion is central (brainstem) or postsynaptic (ganglionic) — invasive VNS is unlikely to help.

=== Theanine (L-Theanine)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — glutamate antagonist + GABA modulator; calm without sedation.


#finding(claim: [Glutamate-GABA balance rate-limiting for cognitive arousal and anxiety], explanation: [Glutamate-GABA balance rate-limiting for cognitive arousal and anxiety. Theanine increases GABA, serotonin, and dopamine while promoting alpha brainwave activity (relaxed alertness). Improvement confirms the excitation-inhibition balance is theanine-restorable.], certainty: [Low], level: [Partial root cause])

#finding(claim: [E/I balance not theanine-responsive], explanation: [E/I balance not theanine-responsive. If theanine fails but ashwagandha works → the anxiety is cortisol-mediated. If theanine fails but CBD works → the anxiety is endocannabinoid/5-HT1A-mediated. If theanine fails but benzodiazepines work → GABA-A potentiation is required; indirect GABA enhancement (via theanine) is insufficient.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Sedation at 200 mg], explanation: [Sedation at 200 mg → GABAergic tone was critically low — theanine pushed GABA production over the threshold (Pattern 1). Paradoxical anxiety → theanine's glutamate-reducing effect removed excitatory tone from an already-glutamate-deficient network (Pattern 2) — same principle as memantine worsening.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Dietary amino acid. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. If paradoxical anxiety: same as memantine principle — the patient's glutamatergic system is deficient, not excessive. The theanine/memantine concordance maps the glutamate tone with complementary probes.

=== Thiamine (Vitamin B1)

*Appears in:* @sec:pdh-cascade E2, cross-reference matrix.
#strong[HD] Substrate-repletion — PDH cofactor; repletes thiamine if deficient.


#finding(claim: [PDH cofactor deficiency], explanation: [PDH cofactor deficiency — simple, reversible, nutritional. Thiamine (as TPP) is the rate-limiting cofactor for PDH; supplementation confirms the PDH block is cofactor-dependent, not PDK-driven phosphorylation.], certainty: [Low], level: [Partial root cause])

#finding(claim: [PDH block is not cofactor-dependent], explanation: [PDH block is not cofactor-dependent — PDK-driven phosphorylation. If thiamine fails but DCA works → the block is PDK-mediated phosphorylation, not cofactor deficiency.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — water-soluble vitamin. GI upset at high doses → standard thiamine GI intolerance.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Thiamine is vitamin B1 — water-soluble, excess excreted renally. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Thiamine should be trialed before DCA — it supports PDH without DCA's neurotoxicity risk.

=== TMS (Transcranial Magnetic Stimulation)

*Appears in:* Cross-reference matrix Group C.
#strong[HD] Threshold-modulatory — modulates cortical excitability; research-stage for ME/CFS.


#finding(claim: [Prefrontal cortical hypoactivity rate-limiting for cognitive dysfunction and depression], explanation: [Prefrontal cortical hypoactivity rate-limiting for cognitive dysfunction and depression. rTMS enhances prefrontal activity via electromagnetic induction → improvement confirms the cognitive lesion is prefrontal-cortex-level and excitable.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Prefrontal cortex not the lesion], explanation: [Prefrontal cortex not the lesion — or is hypoactive but non-excitable. If TMS fails but donepezil works → the cognitive lesion is cholinergic, not prefrontal-hypoactivity. If TMS fails but methylphenidate works → the cognitive lesion is catecholaminergic, not prefrontal-synaptic.], certainty: [Low], level: [Partial root cause])

#finding(claim: [PEM from procedure-day exertion], explanation: [PEM from procedure-day exertion → travel and procedure demand exceed energy envelope (Pattern B). Headache → standard TMS side effect. Seizure → very rare — confirms lowered seizure threshold; standard TMS screening.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (procedure-day exertion → PEM). The electromagnetic stimulation itself does not cause structural damage. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with accommodations for the most severe patients. TMS is a non-pharmacologic prefrontal probe — distinct from pharmacological catecholaminergic or cholinergic probes. The combination TMS + guanfacine compares prefrontal network excitability to postsynaptic α2A function.

=== Topiramate

*Appears in:* Cross-reference matrix.
#strong[HD] Threshold-modulatory — multi-mechanism neurostabilizer (Na⁺ channels, GABA-A, AMPA/kainate); cognitive side effects limit use.


#finding(claim: [Multi-mechanism migraine prophylaxis rate-limiting], explanation: [Multi-mechanism migraine prophylaxis rate-limiting. Topiramate's broad mechanisms (Na⁺ channel block, GABA-A potentiation, AMPA/kainate antagonism, carbonic anhydrase inhibition) address multi-factorial migraine in ME/CFS.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Migraine not responsive to topiramate's mechanism portfolio], explanation: [Migraine not responsive to topiramate's mechanism portfolio. If topiramate fails but valproate works → GABA-enhancing + HDAC inhibition is the dominant pathway. If topiramate fails but CGRP antagonists work → the migraine is CGRP-driven.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Cognitive impairment ("Dopamax") at low dose (25 mg)], explanation: [Cognitive impairment ("Dopamax") at low dose (25 mg) → carbonic anhydrase inhibition + reduced glutamatergic transmission in a glutamate-deficient cognitive network (Pattern 4). The cognitive impairment IS diagnostic: it confirms the patient's cognitive network depends on carbonic anhydrase and glutamate — both are already at critical levels. Weight loss → carbonic anhydrase-mediated metabolic effect — confirms systemic CA inhibition. Metabolic acidosis → CA inhibition confirmed systemically.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (metabolic acidosis from carbonic anhydrase inhibition → if severe → compensatory respiratory and renal stress). *Protracted risk:* Low. *Permanent risk:* Very Low. Cognitive impairment reverses with drug clearance. *Rechallenge:* Never if severe cognitive impairment occurred — the glutamate-deficient + CA-dependent cognitive network phenotype is confirmed. If weight loss only without cognitive impairment: the CA inhibition is selective — metabolic effect without CNS effect; continue with weight monitoring. The cognitive side effect is THE diagnostic signal for topiramate — it confirms the drug's mechanism is active in the CNS.

=== Trazodone

*Appears in:* Cross-reference matrix.
#strong[HD] Symptomatic — SERT + 5-HT2A + H1 antagonism; at low-dose primarily H1 sedation — does not restore restorative sleep.


#finding(claim: [5-HT2A blockade → increased SWS → improved glymphatic clearance], explanation: [5-HT2A blockade → increased SWS → improved glymphatic clearance. Trazodone's 5-HT2A antagonism at low dose (25--50 mg) enhances slow-wave sleep without the anticholinergic burden of tricyclics.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Sleep pathology not 5-HT2A/H1-mediated], explanation: [Sleep pathology not 5-HT2A/H1-mediated. If trazodone fails but DORA works → orexin-driven, not serotonergic/H1.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Next-day sedation at 25 mg], explanation: [Next-day sedation at 25 mg → H1 receptor supersensitivity (Pattern 4). OH at 50 mg → α1 antagonism unmasks α1-dependent BP (Pattern 4). Priapism → rare α1-mediated vasodilation in corpus cavernosum (emergency — report immediately).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (OH from α1 antagonism → cerebral hypoperfusion in POTS patients), E (withdrawal after chronic use — milder than SSRIs, but sleep architecture dependence can develop). *Protracted risk:* Low. *Permanent risk:* Very Low (priapism → permanent erectile dysfunction if untreated — rare). *Rechallenge:* Yes, at 12.5--25 mg. If OH: α1-dependent BP confirmed — use lower dose or bedtime-only dosing. If next-day sedation: H1 supersensitivity; lower dose or discontinue.

=== Tryptophan

*Appears in:* @sec:trpm3-cascade A4, cross-reference matrix.
#strong[HD] Substrate-repletion — serotonin precursor; supplies tryptophan if IDO-mediated depletion active.


#finding(claim: [Serotonin synthesis is rate-limiting], explanation: [Serotonin synthesis is rate-limiting — tryptophan successfully enters the brain and is converted to serotonin, confirming the blood-brain barrier transporter and TPH pathway are intact.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Serotonin synthesis not rate-limiting], explanation: [Serotonin synthesis not rate-limiting; or tryptophan is diverted to the kynurenine pathway (IDO/TDO activated). If tryptophan fails but 5-HTP works → the rate-limiting step is tryptophan hydroxylase (TPH), not tryptophan availability — tryptophan is present but TPH cannot convert it. If tryptophan causes worsening → tryptophan feeding the kynurenine pathway → increased QUIN (neurotoxic) rather than serotonin — confirms IDO/TDO activation (Pattern 4).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Worsening of brain fog, fatigue, or pain], explanation: [Worsening of brain fog, fatigue, or pain → kynurenine pathway activation — tryptophan is diverted to kynurenine → QUIN (NMDA excitotoxicity) rather than serotonin. The worsening IS diagnostic: it confirms IDO/TDO is active; tryptophan supplementation is feeding the neurotoxic pathway. This is one of the most important diagnostic signals in this section. GI symptoms → standard amino acid GI intolerance.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* C (paradoxical — tryptophan feeding QUIN production → NMDA excitotoxicity → neuroinflammation → worsening of brain fog and pain). *Protracted risk:* Very Low. *Permanent risk:* Very Low (QUIN-driven worsening resolves with tryptophan clearance). *Rechallenge:* Never if worsening occurred — IDO/TDO activation confirmed; all tryptophan supplementation is contraindicated. The patient should eat a tryptophan-moderated diet. This is one of the most important diagnostic probes in the section — tryptophan worsening → kynurenine pathway dominance with near certainty. If tryptophan is tolerably null: trial 5-HTP (bypasses TPH, the rate-limiting enzyme).

=== TUDCA (Tauroursodeoxycholic Acid)

*Appears in:* Cross-reference matrix Group B.
Corrective — ER stress reducer stabilizing protein folding and calming UPR — research-stage in ME/CFS


#finding(claim: [ER stress / unfolded protein response rate-limiting for cellular dysfunction], explanation: [ER stress / unfolded protein response rate-limiting for cellular dysfunction. TUDCA is a chemical chaperone → stabilizes protein folding, reduces PERK/IRE1/ATF6 activation → improvement confirms ER stress/UPR is the dominant cellular stress pathway.], certainty: [Low], level: [Partial root cause])

#finding(claim: [ER stress not rate-limiting], explanation: [ER stress not rate-limiting; or the UPR is structural (genetic), not TUDCA-compensable. If TUDCA fails but spermidine works → the protein-aggregate pathology requires autophagy (clearance), not chaperone stabilization (folding). If TUDCA fails but NAC works → the stress is oxidative, not ER-protein-folding.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — bile acid derivative; well-tolerated. GI effects at high doses → standard bile acid GI effect. No significant toxicity. The TUDCA probe is one of the safest pathway-specific probes.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Endogenous bile acid derivative. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. TUDCA + sulforaphane combination probes the cellular stress response from two angles: ER stress (TUDCA) + oxidative stress (sulforaphane) — together they map whether the cellular stress is ER-driven, oxidative-driven, or both.

=== Tyrosine

*Appears in:* @sec:dopamine-convergence, cross-reference matrix.
#strong[HD] Substrate-repletion — catecholamine precursor; supplies tyrosine if rate-limiting for DA/NE production.


#finding(claim: [Catecholamine synthesis is substrate-limited], explanation: [Catecholamine synthesis is substrate-limited — tyrosine hydroxylase (TH) and AADC are functional. Tyrosine supplementation increases catecholamine production → cognitive/physical improvement confirms tyrosine is the rate-limiting precursor.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Catecholamine synthesis not substrate-limited], explanation: [Catecholamine synthesis not substrate-limited — the bottleneck is TH activity (BH4-dependent) or AADC, not tyrosine availability. If tyrosine fails but L-DOPA works → tyrosine is present; TH is the bottleneck. If tyrosine fails but droxidopa works → NE synthesis is deficient at the AADC step; tyrosine cannot bypass this.], certainty: [Low], level: [Partial root cause])

#finding(claim: [HTN/tachycardia in hyperadrenergic POTS], explanation: [HTN/tachycardia in hyperadrenergic POTS → tyrosine feeding an already-overactive catecholamine system — confirms hyperadrenergic phenotype (Pattern 4). The HTN IS diagnostic: it confirms TH and AADC are not only functional but hyperactive — tyrosine provides additional substrate to an already-excessive pathway. Anxiety at low dose → catecholamine supersensitivity.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* B (HTN/tachycardia → metabolic PEM in hyperadrenergic patients). *Protracted risk:* Very Low. *Permanent risk:* Very Low. Effects reverse within hours of tyrosine clearance. *Rechallenge:* Yes, at low dose with BP/HR monitoring. If HTN/tachycardia at low dose: hyperadrenergic phenotype confirmed — the patient's catecholamine synthesis is already maximal; tyrosine supplementation is contraindicated. This maps the TH activity: hyperadrenergic = high TH activity; tyrosine-responsive = normal TH, low substrate. The diagnostic information is obtained without permanent risk.

=== Urolithin A

*Appears in:* Cross-reference matrix Group C.
Corrective — mitophagy activator clearing damaged mitochondria; restores mitochondrial quality control — research-stage


#finding(claim: [Mitophagy (PINK1/Parkin pathway) deficit rate-limiting for mitochondrial quality control], explanation: [Mitophagy (PINK1/Parkin pathway) deficit rate-limiting for mitochondrial quality control. Urolithin A induces selective mitochondrial autophagy → clearance of damaged mitochondria → improvement confirms mitochondrial quality control failure is the dominant lesion and the PINK1/Parkin pathway is urolithin-A-responsive.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Mitophagy not rate-limiting], explanation: [Mitophagy not rate-limiting — the lesion is in mitochondrial biogenesis (not clearance), or the PINK1/Parkin pathway is deficient. If urolithin A fails but PQQ works → the lesion is quantitative (too few mitochondria); biogenesis is the bottleneck, not clearance. If urolithin A fails but spermidine works → general autophagy (EP300-mediated) is the lesion; mitophagy-specific clearance is inadequate.], certainty: [Low], level: [Partial root cause])

#strong[SE] Minimal — gut-microbiome-derived metabolite. Only approximately 40% of people can convert ellagitannins to urolithin A (depends on gut microbiome composition). The null may reflect the patient's microbiome type, not mitophagy status — a critical confound. Direct urolithin A supplementation (Mitopure) bypasses the microbiome conversion bottleneck.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening. Gut-derived metabolite. *Protracted risk:* Very Low. *Permanent risk:* Very Low. *Rechallenge:* Always acceptable. Direct urolithin A supplementation (Mitopure) preferred over dietary ellagitannin precursors — avoids the microbiome conversion confound. Combination with spermidine distinguishes general autophagy vs mitophagy-specific lesions.

=== Valacyclovir

*Appears in:* Cross-reference matrix, antiviral cascade sections, @sec:lsr-cascade-interpretation (LSR).
Restorative — suppresses active herpesvirus replication; suppression only, not eradication — relapse on discontinuation


#finding(claim: [Herpesvirus reactivation rate-limiting], explanation: [Herpesvirus reactivation rate-limiting. EBV/HHV-6 suppression restores function — is consistent with viral reactivation being the dominant driver (section reading rule).], certainty: [Low], level: [Partial root cause])

#finding(claim: [EBV not rate-limiting], explanation: [EBV not rate-limiting; or virus in sanctuary site (CNS/DRG) inaccessible to valacyclovir. If valacyclovir fails but valganciclovir works → broader-spectrum antiviral needed, or the virus is CMV/HHV-6 (valacyclovir is EBV-selective).], certainty: [Low], level: [Partial root cause])

#finding(claim: [CNS effects at standard dose], explanation: [CNS effects at standard dose → subclinical renal impairment — acyclovir accumulation from reduced GFR unmasks occult renal disease (Pattern 4). CNS toxicity (confusion, hallucinations, myoclonus) at standard doses → Mechanism K (pharmacokinetic catastrophe) revealing Mechanism F (occult renal impairment).], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* K (acyclovir accumulation from impaired renal clearance → CNS toxicity) + F (unmasks occult renal impairment). The CNS toxicity resolves with dose adjustment; the renal impairment is permanent. *Protracted risk:* Low. *Permanent risk:* Very Low (CNS toxicity does not cause permanent CNS damage — resolves with drug clearance or dose adjustment. The unmasked renal impairment is permanent but valacyclovir did not cause it.) *Rechallenge:* Yes, with dose adjustment for renal function (measure cystatin C, CrCl). If CNS toxicity at standard dose: the occult renal impairment is identified — adjust all renally-cleared medications accordingly.

#finding(claim: [Lytic-to-Structural IgG Ratio], explanation: [Lytic-to-Structural IgG Ratio: See @sec:lsr-cascade-interpretation. If LSR is elevated (anti-BZLF1 IgG ÷ anti-VCA-p18 IgG elevated) and valacyclovir produces clinical improvement with LSR decline → abortive lytic reactivation is the likely driver. If valacyclovir produces zero response and LSR remains elevated → LLPC autoimmune drift is the more likely mechanism — the elevated lytic antibodies reflect B cell dysregulation, not viral activity. However, early-gene-only ALR (where the lytic cascade stalls before DNA replication) cannot be distinguished from LLPC drift by valacyclovir response alone — valacyclovir has no target if DNA replication never occurs.], certainty: [Low], level: [Partial root cause])

=== Valganciclovir

*Appears in:* Cross-reference matrix, antiviral cascade sections, @sec:lsr-cascade-interpretation (LSR).
Restorative — suppresses active herpesvirus replication; suppression only, not eradication — relapse on discontinuation


#finding(claim: [Broad-spectrum herpesvirus replication rate-limiting], explanation: [Broad-spectrum herpesvirus replication rate-limiting — active where valacyclovir failed. CMV/HHV-6/EBV broader coverage is consistent with viral reactivation being the driver and with a valganciclovir-sensitive virus (section reading rule; response does not identify the virus).], certainty: [Low], level: [Partial root cause])

#finding(claim: [Herpesvirus not rate-limiting, regardless of serology or PCR], explanation: [Herpesvirus not rate-limiting, regardless of serology or PCR. If valganciclovir fails despite positive serology → viral reactivation is present but not the dominant driver of symptoms.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Bone marrow suppression at subtherapeutic dose], explanation: [Bone marrow suppression at subtherapeutic dose → marrow reserve exhausted — hematopoietic stem cell pool critically low from chronic inflammation-driven myelosuppression (Pattern 4). The marrow suppression AT SUBTHERAPEUTIC dose is the key diagnostic: a standard therapeutic dose producing marrow suppression is expected; subtherapeutic dose producing marrow suppression means the reserve is near zero.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (direct hematopoietic toxicity — cumulative bone marrow suppression → each course depletes HSC pool) + G (cumulative dose-dependent — in a patient with chronic inflammation-driven myelosuppression, cumulative HSC loss may reach irreversible threshold). *Protracted risk:* Moderate. *Permanent risk:* Low. Marrow suppression usually reverses with dose reduction or discontinuation, but severe cumulative HSC depletion can be permanent. *Rechallenge:* Only with weekly ANC monitoring. Hold at ANC \<1,500; consider G-CSF support. If marrow suppression persists after discontinuation → HSC exhaustion confirmed — the patient has lost hematopoietic reserve; valganciclovir is permanently inaccessible.

#finding(claim: [If valganciclovir works where valacyclovir failed], explanation: [If valganciclovir works where valacyclovir failed → HHV-6 or CMV is the dominant reactivating virus, OR the virus is in a tissue sanctuary site (CNS, DRG) that ganciclovir accessed but acyclovir did not. If both valacyclovir and valganciclovir fail and LSR is confirmed elevated → the strongest available negative evidence that elevated LSR is NOT driven by ongoing viral replication — LLPC autoimmune drift is the leading explanation.], certainty: [Low], level: [Partial root cause])

=== Valproate (Valproic Acid / Divalproex)

*Appears in:* Cross-reference matrix.
Corrective — HDAC inhibitor + GABAergic modulation of gene expression; long-term safety concerns


#finding(claim: [GABA-enhancing + HDAC-inhibiting dual mechanism rate-limiting for mood instability and migraine], explanation: [GABA-enhancing + HDAC-inhibiting dual mechanism rate-limiting for mood instability and migraine. Valproate increases GABA and inhibits histone deacetylases (HDACs) → improvement confirms GABA deficiency and epigenetic HDAC pathology are the dominant drivers.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GABA/HDAC axis not rate-limiting], explanation: [GABA/HDAC axis not rate-limiting. If valproate fails but lamotrigine works → Na⁺ channel-mediated glutamate release is the lesion, not GABA enhancement. If valproate fails but lithium works → the mood instability is PIP2/IMPase-mediated, not GABA/HDAC.], certainty: [Low], level: [Partial root cause])

#strong[SE] Weight gain + insulin resistance → HDAC inhibition + GABAergic appetite stimulation — confirms systemic HDAC engagement. Tremor at standard dose → GABAergic cerebellar effect — confirms CNS penetration. PCOS in women of reproductive age → HDAC-mediated ovarian effects. Hepatotoxicity → standard valproate class effect — LFT monitoring mandatory.

#strong[W] *Mechanism:* A (hepatotoxicity, pancreatitis — rare but potentially fatal), G (metabolic — weight gain, insulin resistance, PCOS — cumulative). *Protracted risk:* Low--Moderate. *Permanent risk:* Low (metabolic effects may not fully reverse; PCOS can be persistent). Teratogenicity is the most severe risk — absolute contraindication in pregnancy. *Rechallenge:* Only if mood instability is severe and lithium/lamotrigine have failed. LFT, weight, and metabolic monitoring mandatory. In women of reproductive age, counsel about teratogenicity before prescribing.

=== Vitamin C (Ascorbic Acid)

*Appears in:* @sec:hif1a-ct-cascade N1, cross-reference matrix.
#strong[HD] Substrate-repletion — antioxidant + collagen synthesis cofactor; repletes if deficient.


#finding(claim: [Vitamin C as prolyl hydroxylase cofactor rate-limiting for collagen synthesis (acquired CT weakness) AND antioxidant function], explanation: [Vitamin C as prolyl hydroxylase cofactor rate-limiting for collagen synthesis (acquired CT weakness) AND antioxidant function. High-dose IV vitamin C separately probes oxidative stress. Improvement in joint/CT symptoms is *consistent with* a collagen synthesis lesion that is vitamin-C-dependent; it does not confirm it, because vitamin C is multi-target (antioxidant, immune, adrenal) and a placebo/expectancy response is uncontrolled here.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Vitamin C not rate-limiting for collagen synthesis or antioxidant defense], explanation: [Vitamin C not rate-limiting for collagen synthesis or antioxidant defense. CT weakness is genetic (EDS) or HIF-1α-driven (not cofactor-deficient).], certainty: [Low], level: [Partial root cause])

#strong[SE] GI at high oral doses → osmotic diarrhea — confirms the vitamin C GI ceiling (usually 2--5 g/day). The GI ceiling is the oral dose limit. IV vitamin C bypasses GI → higher plasma levels without GI effect. The oral-to-IV comparison maps whether the therapeutic effect requires supraphysiologic plasma concentrations.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening at ordinary doses. Water-soluble vitamin — excess excreted renally, with the cautions the combination entry and the probe file carry: high-dose vitamin C reaches a GI ceiling (osmotic diarrhoea above 2,000 mg), carries oxalate-uropathy/nephrolithiasis and renal-impairment caution, and enhances iron absorption (iron-overload caution) — screen for all three before high-dose oral or any IV use. *Protracted risk:* Very Low at ordinary doses, dose-dependent above them. *Permanent risk:* Very Low. *Rechallenge:* Acceptable after the renal/oxalate/iron screen is passed — not unconditionally. Vitamin C + NAC (timed) combination probes the HIF-1α-collagen axis — see Vitamin C + NAC entry (which carries the specificity limits). High-dose IV vitamin C probes oxidative stress at concentrations achievable only by the IV route; the IV route bypasses the GI ceiling but not the renal and oxalate cautions.

=== Vitamin C + NAC (Timed)

*Appears in:* @sec:hif1a-ct-cascade N1, cross-reference matrix.
#strong[HD] Substrate-repletion — combined antioxidant repletion with timed dosing for glutathione recycling optimization.


#finding(claim: [ROS-mediated PHD inhibition rate-limiting], explanation: [ROS-mediated PHD inhibition rate-limiting — acquired CT weakness, potentially reversible. Vitamin C (prolyl hydroxylase cofactor) + NAC (glutathione support) timing targets HIF-1α stabilization in CT — improvement is *consistent with* CT weakness being acquired (HIF-1α/ROS-driven); it does not confirm it and does not exclude a genetic cause, because both agents act far outside prolyl-hydroxylase cofaction and no specificity control exists (ch25 sec-02 subsec-01 subsubsec-02:9; sec-10 subsec-02:87).], certainty: [Low], level: [Partial root cause])

#finding(claim: [CT weakness is genetic (EDS)], explanation: [CT weakness is genetic (EDS) — not acquired — or ROS is not the CT lesion driver. If vitamin C + NAC fails but doxycycline works → MMP-mediated degradation is dominant, not HIF-1α/ROS.], certainty: [Low], level: [Partial root cause])

#strong[SE] GI effects are the dominant issue: both agents are usually well tolerated at ordinary doses, and high-dose vitamin C reaches a GI ceiling (osmotic diarrhoea above 2,000 mg, this entry's own SE line); NAC adds nausea and, with anticoagulants, a bleeding caution. The "timed" aspect (dosing relative to a circadian peak of prolyl hydroxylase activity (itself an unestablished premise, per the reading rule and ch25 sec-02 subsec-01 subsubsec-02:9)) is a book design choice, not an established schedule — no source in the book establishes a circadian peak of prolyl hydroxylase activity in human tissue (ch25 sec-02 subsec-01 subsubsec-02:9) — so a null attributable to "incorrect timing" is an unfalsifiable escape: the timing premise itself has no supporting evidence.

#strong[W] *Mechanism:* None plausibly causing protracted or permanent worsening at ordinary doses. Both are endogenous molecules — "endogenous" is not "risk-free": high-dose vitamin C carries oxalate uropathy/nephrolithiasis, renal impairment, and iron-overload cautions and a GI ceiling (this entry's own SE line records osmotic diarrhoea above 2,000 mg), and NAC carries antiplatelet/bleeding caution with anticoagulants, bronchospasm in asthma, nitroglycerin hypotension, and GI effects. *Protracted risk:* Very Low at ordinary doses, dose-dependent above them. *Permanent risk:* Very Low. *Rechallenge:* Acceptable after the renal/oxalate/iron screen (this entry's Mechanism field) and the NAC anticoagulant caution — not unconditionally. If null: adjusting the timing protocol before concluding the mechanism is absent is a book design choice — the circadian peak of prolyl hydroxylase activity this schedule assumes is not established by any source in the book (ch25 sec-02 subsec-01 subsubsec-02:9). The combination does *not* distinguish acquired CT weakness (HIF-1α/ROS) from genetic CT weakness (EDS): a response is consistent with the acquired reading and does not exclude a genetic cause, and vascular EDS must be excluded by its own criteria. Diagnostic value: low, not high; risk: not zero.

=== Vitamin D (Cholecalciferol / Ergocalciferol)

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion — repletes vitamin D if deficient; supports immune regulation.


#finding(claim: [Vitamin D deficiency rate-limiting for immune function and gene regulation via VDR], explanation: [Vitamin D deficiency rate-limiting for immune function and gene regulation via VDR. Vitamin D repletion restores VDR-mediated gene programs — improvement confirms vitamin D deficiency is the dominant immune lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Vitamin D not rate-limiting], explanation: [Vitamin D not rate-limiting. Serum 25(OH)D normalized + no improvement → immune dysfunction is VDR-independent. Vitamin D's immunomodulatory effect confirmed absent — consider other immune probes.], certainty: [Low], level: [Partial root cause])

#strong[SE] Hypercalcemia at supratherapeutic doses (>10,000 IU/day for months) → confirms vitamin D toxicity — serum 25(OH)D >150 ng/mL. Standard dosing (1000--5000 IU/day) is safe. Minimal side effects at therapeutic doses.

#strong[W] *Mechanism:* A (hypercalcemia → nephrocalcinosis, renal failure — only at supratherapeutic doses over prolonged periods). *Protracted risk:* Very Low at therapeutic doses. *Permanent risk:* Very Low at therapeutic doses. *Rechallenge:* Always acceptable at standard doses. Vitamin D deficiency is common in housebound ME/CFS patients and should be corrected as a standard-of-care intervention. Vitamin D is an exclusionary correction, not a diagnostic probe — normalizing deficiency is baseline medical care.

=== VNS (Vagus Nerve Stimulation)

*Appears in:* @sec:vagal-cascade, cross-reference matrix.
Corrective — enhances vagal tone activating cholinergic anti-inflammatory pathway; invasive implant — research-stage


#finding(claim: [Vagal efferent pathway rate-limiting for autonomic dysfunction], explanation: [Vagal efferent pathway rate-limiting for autonomic dysfunction — parasympathetic tone is stimulable. VNS increases parasympathetic output → improved HRV, reduced sympathetic tone confirms vagal efferent lesion is electrical-stimulation-compensable.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Vagal efferent pathway non-stimulable], explanation: [Vagal efferent pathway non-stimulable — DMV damage, ganglionic AChR AAb, or structural vagal lesion. If invasive VNS fails but pyridostigmine works → the vagal efferent is functional but AChE degradation overwhelms ACh release; electrical stimulation can't overcome the cholinergic deficit at the synapse.], certainty: [Low], level: [Partial root cause])

#strong[SE] Invasive VNS: surgical risk, infection, vocal cord paralysis — standard implant risks. Non-invasive tVNS/taVNS: minimal — auricular skin irritation. PEM from procedure-day exertion for invasive VNS. Non-invasive avoids all surgical risk.

#strong[W] *Mechanism:* Invasive: B (surgical stress → PEM from procedure). Non-invasive: None plausibly causing protracted or permanent worsening. *Protracted risk:* Invasive VNS: Low--Moderate (surgical). Non-invasive tVNS/taVNS: Very Low. *Permanent risk:* Invasive VNS: Low (surgical complications). Non-invasive: Very Low. *Rechallenge:* Invasive VNS: permanent implant — not a rechallengeable probe. Non-invasive tVNS/taVNS: Always acceptable — zero permanent risk. Use non-invasive tVNS as the diagnostic probe before committing to invasive VNS.

=== Warfarin

*Appears in:* Cross-reference matrix Group A.
Corrective — Vitamin K antagonist reducing coagulation cascade — narrow therapeutic window; bleeding risk; requires monitoring


#finding(claim: [Vitamin K-dependent coagulation factor synthesis rate-limiting for microclot pathology], explanation: [Vitamin K-dependent coagulation factor synthesis rate-limiting for microclot pathology. Warfarin inhibits synthesis of factors II, VII, IX, and X → reduced fibrin formation confirms vitamin-K-dependent coagulation is the dominant microclot driver.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Coagulation not vitamin-K-dependent], explanation: [Coagulation not vitamin-K-dependent — other pathways dominant (fibrinolysis-resistant clots, platelet aggregation). Warfarin is not used as a diagnostic probe in modern practice — DOACs (apixaban, rivaroxaban) are preferred for both treatment and diagnosis.], certainty: [Low], level: [Partial root cause])

#strong[SE] INR instability → dietary vitamin K variability + multiple drug interactions — warfarin's narrow therapeutic index makes it unsuitable as a diagnostic probe in polypharmacy patients. Bleeding at therapeutic INR → hemostatic reserve narrow. Skin necrosis on initiation → protein C deficiency — catastrophic thrombotic complication confirming protein C pathway vulnerability.

#strong[W] *Mechanism:* A (hemorrhage — intracranial, GI — potentially fatal with supratherapeutic INR), D (warfarin-induced skin necrosis — thrombotic complication from protein C deficiency). *Protracted risk:* Moderate. *Permanent risk:* Low--Moderate (hemorrhagic stroke can cause permanent neurological damage). *Rechallenge:* Warfarin is NOT recommended as a microclot diagnostic probe — DOACs (apixaban, rivaroxaban) are safer, more predictable, and require no INR monitoring. Never use warfarin for diagnostic purposes when DOACs are available. If skin necrosis occurred: protein C deficiency confirmed — warfarin permanently contraindicated.

=== Zinc

*Appears in:* Cross-reference matrix.
#strong[HD] Substrate-repletion — repletes zinc if deficient; supports immune function and antioxidant defence.


#finding(claim: [Zinc deficiency rate-limiting for immune function (T-cell maturation), antioxidant defense (Cu/Zn-SOD), and neurotransmitter synthesis], explanation: [Zinc deficiency rate-limiting for immune function (T-cell maturation), antioxidant defense (Cu/Zn-SOD), and neurotransmitter synthesis. Zinc repletion restores these functions — improvement confirms zinc deficiency was a correctable lesion.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Zinc not rate-limiting], explanation: [Zinc not rate-limiting. Serum zinc normal + no improvement → immune dysfunction is zinc-independent. Zinc's null after repletion excludes zinc deficiency as a driver.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GI upset (nausea) on empty stomach], explanation: [GI upset (nausea) on empty stomach → standard zinc GI effect — take with food. Copper deficiency with prolonged high-dose zinc supplementation (>50 mg/day for months) → zinc-induced metallothionein blocks copper absorption → anemia, neuropathy. Taste disturbance (metallic taste, hypogeusia) → confirms zinc receptor engagement but not ME/CFS-diagnostic.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* A (copper deficiency from prolonged high-dose zinc → anemia, myeloneuropathy). *Protracted risk:* Very Low at standard doses (15--30 mg/day). *Permanent risk:* Very Low (copper-deficiency myeloneuropathy reverses with copper repletion and zinc cessation). *Rechallenge:* Always acceptable at standard doses. Zinc should be combined with copper (zinc:copper ratio approximately 15:1) for any supplementation >30 mg/day lasting >3 months. Like iron and B12, zinc deficiency must be excluded as a correctable fatigue driver.

=== Zolpidem

*Appears in:* Cross-reference matrix, sleep cascade sections.
#strong[HD] Symptomatic — selective GABA-A α1 agonism inducing sleep without addressing why sleep is unrefreshing.


#finding(claim: [GABA-A α1-mediated sleep initiation rate-limiting], explanation: [GABA-A α1-mediated sleep initiation rate-limiting. Zolpidem's α1 selectivity and rapid onset (15--30 min) targets sleep-onset insomnia specifically — confirms the sleep-onset pathology is α1-GABA-A-dependent.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GABA-A α1 not rate-limiting for sleep onset], explanation: [GABA-A α1 not rate-limiting for sleep onset. If zolpidem fails but eszopiclone works → sleep-onset GABA-A α1 is present but requires longer half-life; zolpidem's 2.5h half-life is too short. If zolpidem fails but DORA works → orexin hyperarousal prevents sleep onset even with α1-GABA-A potentiation.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Complex sleep behaviors at therapeutic dose], explanation: [Complex sleep behaviors at therapeutic dose → striatal GABA-A α1 disinhibition — the α1 selectivity concentrates the drug's effect in striatal circuits (Pattern 5). Paradoxical excitation → chloride gradient inversion (Pattern 2) — less common than pan-GABA-A benzodiazepines but still possible. No effect + no next-day sedation → GABA-A α1 desensitized — the receptor is non-responsive (Pattern 5). Next-day sedation at 5 mg → CYP3A4 slow metabolizer — prolonged half-life.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal after chronic use — zolpidem-specific GABA-A α1 downregulation), H (PMC — artificially induced sleep may not be restorative; the patient may sleep without glymphatic clearance). *Protracted risk:* Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with the same caveats as all Z-drugs. Zolpidem is the narrowest GABA-A probe — α1-selective, short half-life. If positive: the sleep-onset lesion is specifically α1-GABA-A. If positive for onset but negative for maintenance: combine with eszopiclone or switch to longer half-life. The zolpidem/eszopiclone/DORA comparison maps the sleep components (onset vs maintenance) and receptor subtypes with high resolution.

=== Zopiclone

*Appears in:* Cross-reference matrix, sleep cascade sections.
#strong[HD] Symptomatic — GABA-A modulation for sleep; does not restore sleep architecture.


#finding(claim: [GABA-A-mediated sleep initiation rate-limiting], explanation: [GABA-A-mediated sleep initiation rate-limiting — similar diagnostic to eszopiclone. Zopiclone is the racemic mixture; eszopiclone is the purified S-enantiomer. The racemic/es-enantiomer comparison tests whether the R-enantiomer contributes benefit or side effects.], certainty: [Low], level: [Partial root cause])

#finding(claim: [GABA-A not rate-limiting for sleep initiation], explanation: [GABA-A not rate-limiting for sleep initiation. If zopiclone fails but eszopiclone works → the R-enantiomer in the racemic mixture interferes with S-enantiomer effect — the racemate is less effective; eszopiclone (pure S) is required. If zopiclone causes metallic taste but eszopiclone doesn't → the R-enantiomer is the cause of dysgeusia — switching to eszopiclone should resolve the taste complaint.], certainty: [Low], level: [Partial root cause])

#finding(claim: [Metallic taste (dysgeusia)], explanation: [Metallic taste (dysgeusia) → zopiclone specific — more common than eszopiclone due to R-enantiomer. Complex sleep behaviors → same as all Z-drugs (Pattern 5). Next-day sedation at standard dose → CYP metabolism variant — half-life prolonged.], certainty: [Low], level: [Partial root cause])

#strong[W] *Mechanism:* E (withdrawal after chronic use — same as all Z-drugs), H (PMC — artificially induced sleep masking non-restorative sleep quality). *Protracted risk:* Low. *Permanent risk:* Very Low. *Rechallenge:* Yes, with same Z-drug caveats. Zopiclone's diagnostic value is primarily in comparison with eszopiclone — the racemic/S-enantiomer comparison maps the R-enantiomer's contribution to both efficacy and side effects. Not FDA-approved in the US; available in EU/Canada.
