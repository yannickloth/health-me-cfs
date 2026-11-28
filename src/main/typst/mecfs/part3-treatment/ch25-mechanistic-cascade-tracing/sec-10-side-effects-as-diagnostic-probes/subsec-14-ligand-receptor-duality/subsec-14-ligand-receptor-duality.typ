#import "../../../../shared/environments.typ": *

// Subsec-14: The Ligand-Receptor Duality
// Added 2026-07-26 — meta-framework for signal classification

=== The Ligand-Receptor Duality: Which Signal Carries the Diagnostic Information?
  <sec:ligand-receptor-duality>

The five diagnostic patterns above (Patterns 1--5: exaggerated, paradoxical, off-target, tolerability ceiling, absent) classify *what kind* of side-effect signal the body is producing. But there is a prior and more fundamental question: for any given medication, *which signal* — the therapeutic effect or the side effect — carries the diagnostic information in the first place?

This is the Ligand-Receptor Duality: every drug a patient takes binds to a receptor and produces two classes of signal. In standard pharmacology, the *therapeutic signal* is the drug's purpose and the *side-effect signal* is noise to be tolerated or avoided. But in ME/CFS — where receptor populations may be desensitized, absent, autoantibody-blocked, or supersensitive from chronic deficiency — this polarity can invert. The side effect may be the primary diagnostic signal, revealing which systems are intact enough to react. The therapeutic effect may be irrelevant, not because the drug failed, but because the target system is too damaged to produce a response in either direction.

==== The Principle

Every medication produces two signals:

#strong[Signal 1 — Therapeutic:] Does the drug produce its intended clinical effect? This tells you whether the target mechanism is *broken enough to be rate-limiting* — if the drug fixes it and the patient improves, the target was a bottleneck. If the drug does nothing, the target is either not rate-limiting or too damaged to respond even when corrected.

#strong[Signal 2 — Side-Effect:] What does the body do in response to the presence of the drug? This tells you whether the responding systems are *intact enough to react* — if a system produces a side effect, it is functional. If it produces an exaggerated side effect, it is supersensitive. If it produces the opposite effect, regulatory polarity is inverted. If it produces no side effect when one is expected, the system is absent, desensitized, or blocked.

In a healthy patient, Signal 1 >> Signal 2 — the therapeutic effect dominates, and side effects are nuisance to be minimized.

In ME/CFS, Signal 2 >= Signal 1 for many drug classes — and for some, Signal 2 is the ONLY informative signal.

==== Classification Rubric: Which Signal Dominates Diagnostics?

For each drug, classify into one of four categories:

#table(
  columns: (auto, auto, auto, auto),
  table.header(
    [*Category*],
    [*Label*],
    [*Definition*],
    [*Diagnostic rule*],
  ),
  [I], [Therapeutic = Primary, Side-Effect = Null], [Target mechanism is the diagnostic signal. Responding systems are intact.], [If therapeutic effect is present → mechanism confirmed. If absent → mechanism not rate-limiting. Side effects are nuisance, not diagnostic.],
  [II], [Side-Effect = Primary, Therapeutic = Null], [The side-effect signal is the diagnostic signal. The target may be too damaged to produce a therapeutic response.], [If side effect is present → the responding system is intact. If expected side effect is absent → the system is damaged \(Pattern 5: absent expected side effect\) — the readout is directional under the framework's premise that the drug reached its target at an adequate exposure (verify dose adequacy and delivery first); the therapeutic effect may be irrelevant — a null therapeutic response does not rule out the mechanism, and an absent side effect does not by itself falsify the receptor-state hypothesis: it only narrows the differential.],
  [III], [Both Therapeutic AND Side-Effect Are Diagnostic], [Each provides orthogonal information. Full bidirectional probe — the therapeutic response localizes the lesion, the side-effect profile maps the surrounding systems.], [Both signals are tracked. Response without expected side effect = important dissociation. Side effect without therapeutic response = the responding system is intact but the target is either not the bottleneck or is too damaged for the drug to fix.],
  [IV], [Neither Signal Is Diagnostic], [The drug's binding does not interact with a system that is damaged or rate-limiting in ME/CFS.], [Null results across both signals are non-informative.],
)


==== Mechanism-Family Matrix: Which Signal Dominates for Each Drug Class

The classification depends on which mechanism family the drug targets — and what ME/CFS does to that family's receptors and downstream effectors. The matrix below is organized by mechanism family, with drugs grouped under the family whose receptor state determines the dominant signal.

*Mechanism Family 1 — Dopaminergic:* Chronic dopamine deficiency in ME/CFS produces D2-like (D2, D3, D4) receptor supersensitivity (upregulation from low tonic dopamine) @sec:dopamine-receptor-classification. The receptors are hypersensitive — any D2/D3/D4 agonist or partial agonist will produce an exaggerated side effect at a dose that should be subclinical. This receptor state makes the side-effect signal dominant. The two opposing receptor families (D1-like stimulating, D2-like inhibiting) mean that drugs with different receptor selectivities — e.g., pramipexole (D2/D3-preferring, no D1) versus L-DOPA (all five receptors) — produce different net effects even though both are "dopaminergic." @sec:full-partial-agonist-d2-d3 provides the full vs partial agonist comparison.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [Aripiprazole/LDA \(0.25--2 mg\)], [II], [Cognitive improvement → D2/D3 system is rate-limiting for cognition \(certainty: Medium\). Null is ambiguous — the receptor could be functional but D2/D3 is not the cognitive bottleneck, or receptors are desensitized.], [Akathisia at microdose → D2/D3 supersensitivity indicated \(certainty: Low--Medium, ≤0.35 — the parent framework is 0.25–0.30; the side effect at 0.25--0.5 mg is the strongest single-patient signal in this framework, irrespective of whether the drug works for cognition\). No akathisia at any dose → D2/D3 receptors are desensitized, absent, or blocked \(Pattern 5\). No akathisia BUT drug works for cognition → dissociation — D2/D3 signalling in ventral striatum is distinct from prefrontal D2/D3; striatal D2 is desensitized, prefrontal D1/D3 is intact.], [The side-effect signal is the diagnostic signal. The therapeutic response tells you whether dopamine is a cognitive bottleneck; the side effect tells you whether D2/D3 receptors exist at all. The side-effect signal carries higher certainty.],
  [Pramipexole \(0.125--0.25 mg\)], [II], [RLS relief → D2/D3 postsynaptic intact \(certainty: Medium\). Null → D2/D3 not rate-limiting for RLS, or receptors desensitized.], [Nausea at RLS dose → area postrema D2/D3 supersensitivity indicated \(certainty: Low--Medium, ≤0.35 — parent framework 0.25–0.30; graded by the nausea-threshold dose, @sec:nausea-threshold-dose\). Dizziness at RLS dose → cardiovascular D2/D3 supersensitivity indicated. Neither → D2/D3 too damaged to respond \(Pattern 5\). Nausea without dizziness → dissociation \(area postrema D2 intact, cardiovascular D2 desensitized\).], [Same logic as aripiprazole. The side-effect profile at subclinical doses IS the receptor-function assay — directional under the framework's supersensitivity premise (normal CSF DA indices in post-infectious ME/CFS contest that premise, @Aregawi2026Noradrenergic); the falsification path is the within-patient crossover full-vs-partial side-effect dissociation plus the core-symptom condition (@spec:pramipexole-full-agonist-worsening-mecfs), not a single absent side effect.],
  [Methylphenidate, Amphetamines], [III], [Cognitive/energy benefit → DA/NE deficiency confirmed \(certainty: Medium--High if response is robust\). Null → DA/NE not rate-limiting, or terminals depleted beyond what reuptake inhibition can salvage.], [Tachycardia ceiling → NE-responsive cardiovascular system intact \(Pattern 4\). Crash → DA depletion confirmed \(VMAT2 terminal compromise\). Insomnia → orexin-histamine axis is DA-sensitive. All three are diagnostic.], [Both signals carry orthogonal information. The therapeutic response tells you whether DA/NE is the bottleneck; the side-effect ceiling tells you which supporting system has the least reserve.],
  [Amantadine, L-DOPA, Selegiline/Rasagiline], [III], [Therapeutic response → presynaptic DA system is the bottleneck \(certainty: Medium\). Null → lesion not at DA release/synthesis/degradation.], [Side effects reveal whether: \(a\) D2/D3 receptors exist \(nausea from L-DOPA\), \(b\) peripheral sympathetic system has reserve \(livedo from amantadine\), \(c\) NMDA system has reserve \(confusion from amantadine\), \(d\) serotonergic system is fragile \(serotonin syndrome from MAO-B inhibitor\).], [Both signals are diagnostic.],
)


==== Full Agonist vs Partial Agonist: Why Pramipexole and Aripiprazole Behave Differently <sec:full-partial-agonist-d2-d3>

Both pramipexole and aripiprazole bind D2/D3 receptors and both are called "agonists." But they are mechanistically different in ways that are clinically decisive for ME/CFS patients. The table below maps the differences:

#table(
  columns: (auto, auto, auto),
  table.header(
    [*Property*],
    [*Pramipexole \(Sifrol/Mirapexin\)*],
    [*Aripiprazole/LDA*],
  ),
  [Intrinsic efficacy at D2], [100\% \(full agonist\) — activates receptor to maximum], [25–30\% \(partial agonist\) — can activate only to a quarter of receptor capacity],
  [State dependence], [No — adds full signal regardless of endogenous DA level], [Yes — in low-DA states: net agonist; in high-DA states: net antagonist \(blocks endogenous DA at 25\% output\)],
  [Dose–response shape], [Linear — effect increases monotonically with dose \(no inverted U\)], [Inverted U — benefits at 0.25–2 mg, then reverses to net antagonism as more receptors are occupied by the 25\%-efficacy ligand],
  [Receptor internalization], [Yes — drives D2L receptor internalization and long-term downregulation], [No — minimal D2L internalization; receptor population preserved],
  [β-arrestin recruitment at D2], [Full pathway activation \(canonical agonism\)], [Minimal — functionally selective \(biased toward cAMP pathway, away from β-arrestin\)],
  [5-HT \(serotonin\) activity], [None], [Significant — 5-HT1A partial agonist, 5-HT2A antagonist],
  [Therapeutic window], [Narrow for RLS \(0.125–0.5 mg\); above this, augmentation risk increases linearly], [Defined by the partial-agonist occupancy inversion point \(50\% receptor occupancy\); below = net agonism, above = net antagonism],
  [Effect of dose escalation], [More receptor activation → more side effects, linearly], [Dose 0.25–2 mg: therapeutic window; dose >2 mg: net antagonism \(drug becomes a blocker\)],
  [Rechallenge in supersensitive patient], [High risk — full agonism in D2-supersensitive system produces maladaptive overstimulation, dyskinesia-like symptoms], [Can work in supersensitive patients because partial agonism provides tonic stimulation without overactivation — with the Tadori 2011 caveat (in-vitro single-ligand pharmacology — receptor densities set by transfection, never calibrated on any disease state; no published in-patient combination assay): at high D2 density, aripiprazole's intrinsic activity rises toward full agonism, so the protection degrades in exactly the state it is meant to protect (@sec:pramipexole-mecfs, @Tadori2011D2D3FunctionalPotency)],
)


*Clinical consequence for ME/CFS:* In a patient with chronic dopamine deficiency → D2 receptor supersensitivity, pramipexole's full agonism acts like pressing the accelerator to the floor in a car with a sensitive gas pedal — the response is maximal and unmodulated, producing overstimulation rather than therapeutic benefit. Aripiprazole's partial agonism acts like a cruise control set to 25% — it provides steady, modulated dopamine receptor stimulation without overactivating supersensitive receptors. This distinction is consistent with aripiprazole producing benefit at low doses in ME/CFS — a claim whose in-paper support is open-label ME/CFS use and safety observations (@sec:dopaminergic-augmentation), not a controlled ME/CFS efficacy datum — and both directions here rest on the same ≤0.35 framework premise (the supersensitivity claim): the aripiprazole-benefit side and the pramipexole-worsening side carry the same certainty status, and neither is independently supported by a measured ME/CFS receptor-state datum (@spec:pramipexole-full-agonist-worsening-mecfs). *Caveat (mandatory with this distinction):* aripiprazole's partial-agonist properties are receptor-density-dependent — in vitro it behaves as a full agonist at high D2S density, so in a genuinely upregulated (high-density) system its protective ceiling degrades precisely where the supersensitivity story needs it most (@sec:pramipexole-mecfs, @Tadori2011D2D3FunctionalPotency).

*Case illustration — the author:* In the author's own case (patient record `patients/yannick/`), restless legs emerge as a secondary PEM symptom during neuroinflammatory episodes (post-exertion, days 3–9 post-trigger). This is not primary RLS — it is dopaminergic dysregulation secondary to exertion-induced neuroinflammation. When pramipexole (Sifrol) was considered for this indication, the patient experienced significant adverse effects. The ligand-receptor framework reads the case this way: his D2 receptors are supersensitive (the LDA microdose akathisia is the framework's readout for it; a peak-PK effect at Cmax is not excluded, @sec:full-partial-agonist-d2-d3), and pramipexole's full agonism at these supersensitive receptors produces maladaptive overstimulation — nausea, dizziness, and worsened fatigue rather than therapeutic relief. The drug that treats primary RLS can worsen secondary RLS-phenotype symptoms in ME/CFS because the underlying receptor state is different. The same receptor (D2) is supersensitive in both cases, but the difference between full agonism (pramipexole) and partial agonism (aripiprazole) determines whether the response is therapeutic or maladaptive — a reading from the in-vitro single-ligand density model (Tadori 2011), and an unobserved counterfactual in this patient: he never took aripiprazole, and the same LDA microdose the framework reads as supersensitivity produced akathisia in him — a partial-agonist intolerance — which contradicts the "partial → therapeutic" reading for this specific patient.

*Research context:* Pramipexole has been studied in fibromyalgia (Holman et al. 2005 — improved fatigue and pain, but at a 4.5 mg nightly Parkinson's-range dose, roughly 10× the RLS range — the positive fatigue-syndrome trial is therefore not about the dose an ME/CFS patient would take), and fibromyalgia has a different pathophysiological profile from ME/CFS. The fatigue-analogue literature is conflicted in direction, not merely sparse: Morita 2011 (PD) associated dopamine-agonist exposure with *lower* fatigue prevalence, while Oved 2006 (PD) found no change in objective fatigability and a rise in somnolence — within PD the two are the same disease, which the receptor-state variable cannot separate; the split is partially explained by endpoint (prevalence vs. fatigability) and design (cross-sectional vs. pre/post), and the receptor-state mapping is the framework's post-hoc interpretation of the split, not a pre-registered discriminator — across diseases the directional conflict is stable by construction (@cf:pramipexole-fatigue-analogue-conflict). The augmented symptom profile, impulse control disorders (14–17% incidence in DA-treated Parkinson's populations @sec:dopaminergic-augmentation, with elevated relative risks at the reported endpoints — aripiprazole ICD composite 7.71 (5.81–10.34) and pramipexole gambling 7.61 (2.75–21.07), similar magnitude across the two endpoints, with no pramipexole ICD-composite RR reported and ropinirole ICD 3.28 (2.31–4.66) lower; the actionable rule is to screen both @Etminan2017ICDPharmacoepi), and dopamine agonist withdrawal syndrome (DAWS, 10–20% incidence) are established risks. In ME/CFS, the additional risk of worsening PEM via full agonism in a supersensitive dopaminergic system is a clinically significant concern not captured in fibromyalgia trials. Drug-specific clinical and combination content (RLS dosing, IR/ER kinetics, LDA combination, co-prescriptions, discontinuation) is in @sec:pramipexole-mecfs.

==== The Nausea-Threshold Dose: The Side-Effect Signal as a Directional Readout <sec:nausea-threshold-dose>

The yes/no side-effect classification above can be sharpened into a directional measurement with a dose attached. Instead of asking whether a given side effect occurred, record the dose at which it first appears — for pramipexole, the nausea-threshold dose (NTD), and its dizziness equivalent. Two reference points bound the readout. First, a receptor-normal exposure: a single 0.5 mg dose of pramipexole (the top of the RLS working band — 0.375 mg, exactly at the Takahashi augmentation threshold, is 75% of this ceiling) produced measurable central (alertness) and cardiovascular effects in a healthy-volunteer crossover @Samuels2006PramipexoleModafinil — a normal system responds at this exposure (that study recorded no nausea endpoint, so it bounds central/cardiovascular responsiveness, not nausea tolerance). Second, the RLS-population base rate: nausea is a common label-level effect in RLS trials, so an NTD anywhere inside the RLS titration band is unremarkable by itself. The discriminating comparison is therefore *relative*: in a D2/D3-supersensitive patient the NTD is predicted to fall *below* the dose at which the same patient tolerates a D2/D3 partial agonist without akathisia — the within-patient full-vs-partial contrast, which separates supersensitivity-driven overstimulation from generic dose-response or cholinergic sensitivity. Three limits on the readout: the yardstick is uninterpretable for a patient who cannot tolerate the partial agonist at all (for that patient there is no within-patient contrast — not a negative result; the readout degenerates to the initial-dose response profile, which is the documented harm datum — the author case); the yardstick does not exist at all for a patient with no prior partial-agonist exposure (no within-patient contrast to build, and the discriminating arm requires a second drug this paper caps at trial-only — the "zero-cost" claim covers the recording, not the contrast); and the two ligands differ in potency and intrinsic activity, so the dose margin conflates the supersensitivity contrast with the ligand-potency difference — a directional indicator, not a quantified supersensitivity measure. The nausea endpoint itself is tolerance- and expectation-prone (nausea is the most tolerance-prone dopamine-agonist side effect), and dosing timing shifts it — the threshold is a directional indicator only, not a stable calibrated quantity. Nausea or dizziness at the RLS starting dose (0.125 mg, the floor of the RLS band) is a directional Pattern-1 indicator with a dose attached only when that within-patient contrast holds. The author-case reaction above (nausea, dizziness, worsened fatigue on pramipexole) is the qualitative expression of Pattern 1 — but it recorded no threshold dose, which is the gap this assay closes.

Three outcomes are each diagnostic: (a) NTD below the patient's own partial-agonist tolerance threshold — *consistent with* D2/D3 supersensitivity (cert 0.30; the within-patient contrast is what discriminates, and the readout is an indicator, not a confirmation) — a directional indicator: the margin is ordinal (how far down the band the threshold sits), not a quantified supersensitivity measure; (b) NTD at or above that threshold, or inside the RLS-population base-rate band — no evidence of supersensitivity from this readout, and the full-vs-partial asymmetry above loses its premise for this patient; (c) no nausea at any tested dose up to the reference exposure — a null for *this assay at these doses* (the detection floor is dose- and potency-limited; a lower-potency or higher-dose assay could still be positive), which becomes the Pattern-5 sentinel reading only together with the no-dizziness and no-benefit limbs, under the assay's own premise (sentinel case below). The NTD is comparable across patients and, if supersensitivity is a state rather than a trait, should move within a single patient across disease phases — a structured threshold-recording ladder during the *initial* supervised titration can record that movement, capped by the augmentation rule: augmentation signs at the 0.375 mg/day threshold stop the ladder, and the NTD and silent-scan inferences are available at the highest dose reached within that rule (steps above the threshold are risk decisions, @Takahashi2017RLSaugmentation). The ladder is not a rechallenge protocol: a paradoxical or protracted-worsening reaction during titration stops the readout at the reaction point, and @def:protracted-worsening then governs (do NOT rechallenge); the compendium's rechallenge line for pramipexole carries the same scope (@sec:medication-reference, Pramipexole entry). Recording the threshold dose converts the side-effect observation from a narrative annotation into a serial, dose-attached, ordinal receptor-competence indicator that the patient generates during a titration they are already undergoing — the recording is zero-cost; the discriminating contrast itself requires a second drug (@sec:pramipexole-mecfs). *Severity applicability:* the ladder presumes a patient who can titrate and record a threshold; for severe/very-severe (bedbound) patients the NTD is recorded only under supervised administration, or the assay is not applicable at that severity (@pwarn-pramipexole-mecfs-safety).

*Certainty: 0.30.* The assay logic is a direct operationalization (ordinal, dose-attached) of the Pattern-1/Pattern-5 framework above; the receptor-normal reference point is healthy-volunteer pharmacodynamics, not an ME/CFS measurement; no ME/CFS NTD data exist. The assay's premise — D2/D3 supersensitivity in this population — is contested by normal CSF DA indices in post-infectious ME/CFS (@Aregawi2026Noradrenergic): the readout discriminates receptor states, it does not establish them. Origin: pramipexole-mecfs integration cycle, 2026-11-21 (brainstorm 9.2).

*Mechanism Family 2 — Noradrenergic/Adrenergic:* The noradrenergic system has two subtypes — hyperadrenergic (chronic NE overstimulation → α1/α2 desensitization) vs. neuropathic (sympathetic denervation → α1 supersensitivity). Which subtype a patient has determines which drug produces which side-effect signal.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [Midodrine \(2.5--10 mg\)], [II, with subtype-dependent dominance], [BP/orthostatic improvement → α1 receptors are present and functional \(certainty: Medium\). Null → α1 absent, blocked \(GPCR AAb\), or orthostatic intolerance is not hypovolemic/neuropathic.], [Severe hypertension at 2.5 mg → α1 denervation hypersensitivity confirmed \(neuropathic POTS — certainty: High\). No piloerection → length-dependent sympathetic neuropathy \(certainty: Medium--High\). No BP response → α1 absent or autoantibody-blocked \(Pattern 5\).], [The side-effect signal is the primary diagnostic signal. The therapeutic response is downstream of what the side effect already revealed.],
  [Clonidine \(0.05--0.1 mg\)], [II], [Central sympathetic suppression → sympathetic drive confirmed as load-bearing \(certainty: Medium\). Controlled HR/BP reduction → some sympathetic reserve.], [Hypotensive crash at 0.05 mg → minimal sympathetic reserve \(certainty: High — the dose at which BP drops is an ordinal readout of sympathetic reserve\). No BP change at 0.1 mg → α2 autoreceptors desensitized \(hyperadrenergic POTS — certainty: High\).], [The side-effect signal is the diagnostic signal. The therapeutic effect is secondary — the drug is primarily a probe, not a treatment.],
  [Prazosin \(0.5--1 mg\)], [II], [Glymphatic improvement \(morning symptom reduction\) → NE-mediated vasoconstriction was suppressing glymphatic flow \(certainty: Low--Medium\). Null → glymphatic impairment is not NE-driven, or prazosin dose insufficient.], [Severe OH at 0.5 mg → standing BP depends on α1-mediated vasoconstriction \(neuropathic POTS — certainty: High\). No OH at 1 mg → BP is not α1-dependent \(hyperadrenergic POTS or adequate reserve\).], [The side-effect signal is the primary diagnostic signal. The glymphatic therapeutic effect is what the patient wants, but the OH at microdose is what tells the doctor which POTS subtype the patient has.],
  [Beta-blockers], [III], [HR reduction without fatigue worsening → sympathetic overactivation isolated to HR \(certainty: Medium\). Null → HR is not sympathetically driven \(SA node dysfunction\).], [Fatigue worsening beyond HR-matched ivabradine → β2-AR-mediated lipolysis was metabolic fallback \(certainty: Medium--High\). Implies PDH/ETC glucose-to-ATP impairment.], [Both signals are diagnostic and orthogonal.],
  [Droxidopa], [III], [Orthostatic improvement → NE synthesis capacity intact and rate-limiting \(certainty: Medium\). Null + midodrine works → presynaptic NE synthesis/storage deficit.], [Supine hypertension without orthostatic benefit → postsynaptic vasculature desensitized \(hyperadrenergic POTS — certainty: Medium\).], [Both signals differentiate presynaptic vs. postsynaptic lesions.],
  [Atomoxetine, Solriamfetol], [III], [Cognitive benefit → NE deficiency confirmed, prefrontal α2A intact \(certainty: Medium\). Null cognitive benefit with BP/HR increase → prefrontal α2A desensitized.], [BP/HR increase without cognitive benefit → NE is available at the synapse but prefrontal cortex cannot use it \(α2A desensitization — certainty: Medium\).], [The dissociation between therapeutic and side-effect signals IS the diagnostic finding.],
)


*Mechanism Family 3 — Cholinergic:* Acetylcholine receptors (muscarinic, nicotinic) can be supersensitive from denervation or desensitized from autoantibody blockade. The gut cholinergic system is the most accessible readout.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [Pyridostigmine \(30--60 mg\)], [II], [POTS symptom improvement → cholinergic signaling intact at autonomic ganglia \(certainty: Medium\). Null → vagal efferent pathway non-functional, or AChE not rate-limiting.], [Severe GI cramping/diarrhea at 30 mg → gut muscarinic hypersensitivity from enteric denervation \(certainty: High\). No GI effects at 60 mg → gut muscarinic receptors desensitized or absent \(Pattern 5\). No HRV improvement + GI effect → cholinergic system intact at gut but not at heart — denervation pattern is tissue-specific.], [The side-effect signal is the diagnostic signal. The therapeutic response for POTS tells you whether cardiac vagal tone is improvable; the GI side effect tells you whether muscarinic receptors exist at all.],
)


*Mechanism Family 4 — Opioid and TLR4:* LDN is the probe. Two competing mechanisms — opioid receptor blockade → endorphin upregulation (therapeutic) vs. TLR4 antagonism → microglial suppression (therapeutic). The side-effect signal tells you which mechanism dominates and whether opioid receptors are functional.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [LDN \(0.5--4.5 mg\)], [II], [Symptom improvement → neuroinflammation/TRPM3 present \(certainty: Medium\). Null → TLR4/opioid systems not rate-limiting. Note: therapeutic response cannot distinguish opioid vs TRPM3 mechanism.], [Sedation at low dose → orexin system critically low \(certainty: High\). Dysphoria/depression → opioid-dependent homeostasis confirmed \(certainty: High — the "paradoxical reactor" phenotype for opioid systems\). No response to either → TLR4 and opioid systems both non-functional or non-contributory \(Pattern 5\).], [The side-effect signal is the diagnostic signal for LDN. A patient who gets dysphoria at 0.5 mg has told you more about their opioid system than any therapeutic response could.],
)


*Mechanism Family 5 — Histaminergic:* H1 and H2 receptors can be desensitized (chronic mast cell histamine exposure), supersensitive (histaminergic insufficiency), or paradoxically inverted (CNS histamine dysregulation). The side-effect signal IS the receptor-function assay.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [H1 antihistamines \(cetirizine, fexofenadine, etc.\)], [II], [MCAS symptom reduction → peripheral mast cell histamine is rate-limiting for flushing/pruritus/GI \(certainty: Medium\). Null → mast cells not rate-limiting, or histamine is not the dominant MCAS mediator \(leukotrienes, prostaglandins\).], [No sedation at 4× dose → CNS H1 receptors desensitized from chronic mast cell histamine exposure \(MCAS with CNS involvement — certainty: High\). Dose-dependent somnolence → H1 receptors intact, MCAS is peripheral-only.], [The side-effect signal \(sedation or its absence\) is the primary diagnostic signal — it tells you whether CNS H1 receptors exist and are functional, which determines whether MCAS is CNS-involved.],
  [Ketotifen], [II], [MCAS improvement → mast cell degranulation rate-limiting \(certainty: Medium\). Null → mast cells not rate-limiting.], [Severe sedation at 0.5 mg → histaminergic wakefulness depends on mast-cell-derived histamine; the patient is "held awake" by their MCAS \(certainty: High\). MCAS improvement without sedation → H1 receptors intact but ketotifen benefits via mast cell stabilization, not H1 block.], [The side-effect signal dominates — sedation at 0.5 mg diagnoses CNS MCAS involvement more precisely than any MCAS lab test.],
  [Doxepin \(3--6 mg, pure H1 antagonist\)], [II], [Improved sleep maintenance → histaminergic arousal is the dominant cause of awakenings \(certainty: Medium\). Null → awakenings are non-histaminergic \(orexin, adrenergic, pain\).], [Next-day sedation at 3 mg → H1 supersensitivity from histaminergic insufficiency \(certainty: High\). No next-day sedation → H1 desensitized from chronic histamine exposure.], [The side-effect signal \(next-day sedation at microdose\) is the primary diagnostic signal.],
  [Pitolisant \(H3 inverse agonist\)], [III], [Cognitive/mast-cell improvement → histaminergic anti-inflammatory mechanism \(M1→M2 switch\) confirmed \(certainty: Medium\). Null → histaminergic system not the bottleneck.], [Insomnia ceiling → histaminergic system is on a hair trigger \(orexin-suppression model\) — certainty: High. Headache ceiling → histamine-mediated vasodilation \(MCAS vascular hyper-reactivity\).], [Both signals are diagnostic and orthogonal.],
  [Famotidine/Cimetidine], [II], [MCAS/GI improvement → H2-mediated gastric histamine or T-cell modulation \(cimetidine\) rate-limiting \(certainty: Low—Medium\). Null → H2 not rate-limiting for GI or systemic MCAS.], [Depression/suicidal ideation → paradoxical reactor phenotype extended to histaminergic system \(certainty: High — the side effect is a permanent trait marker\). The dissociation \(famotidine depression but not cimetidine, or vice versa\) distinguishes off-target from class effect.], [The side-effect signal is the primary diagnostic signal — and the most clinically important one, since it identifies a permanent contraindication.],
)


*Mechanism Family 6 — GABAergic:* The GABA-A system in ME/CFS may have chloride gradient inversion (NKCC1/KCC2 imbalance) from neuroinflammation, making GABA excitatory rather than inhibitory. The side effect IS the polarity assay.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [Z-drugs \(zolpidem, eszopiclone\)], [II], [Sleep initiation → GABA-A α1 functional and PAM-responsive \(certainty: Medium\). Null → sleep-onset insomnia is not GABA-A α1-mediated.], [Paradoxical excitation/complex sleep behaviours → GABAergic inversion confirmed \(NKCC1/KCC2 imbalance — certainty: High\). Absent expected amnesia → hippocampal GABA-A α1 desensitized. Normal sedation + amnesia → GABA-A α1 intact.], [The side-effect signal IS the diagnostic signal. A patient who gets paradoxical excitation from zolpidem has just had their chloride gradient tested without an invasive procedure. No GABA-A PAM should ever be prescribed to this patient.],
  [Benzodiazepines], [II], [Anxiety reduction → GABA-A functional \(certainty: Medium\). Null → GABA-A not rate-limiting for anxiety, or GABAergic inversion limits response.], [Paradoxical excitation → same GABAergic inversion mechanism as Z-drugs \(certainty: High\). Severe sedation at minimal dose → GABA-A hypersensitivity \(consistent with low GABAergic tone from interneuron dysfunction\).], [Same polarity assay as Z-drugs.],
)


*Mechanism Family 7 — NMDA/Glutamatergic:* NMDA receptor tone in ME/CFS may be globally low (kynurenic acid dominance) or regionally excessive (quinolinic acid excitotoxicity). The side effect distinguishes which.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [Memantine], [II], [Cognitive improvement → NMDA excitotoxicity rate-limiting \(certainty: Low—Medium\). Null → NMDA not the cognitive bottleneck.], [Sedation/brain fog at low dose → basal glutamate tone globally low \(kynurenic acid dominance, not quinolinic acid excess — certainty: High\). No sedation at therapeutic dose → adequate glutamatergic reserve.], [The side-effect signal distinguishes KYNA dominance from QUIN excess — a distinction no lab test can make.],
  [Ketamine \(0.1--0.5 mg/kg\)], [II], [Rapid pain relief → QUIN-driven NMDA excitotoxicity rate-limiting for pain \(certainty: Medium\). Rapid mood improvement → mTORC1/BDNF synaptogenesis, not NMDA block.], [Psychotomimetic at 0.1 mg/kg → severe NMDA hypofunction \(KYNA dominance confirmed — certainty: High\). The dissociation at sub-anesthetic dose IS the NMDA-tone assay.], [The psychotomimetic side effect is the primary diagnostic signal. Pain relief without psychotomimesis tells you the opposite \(QUIN excess\). Null for all → NMDA not rate-limiting.],
  [Amantadine \(100 mg\)], [II], [Cognitive/energy benefit → presynaptic DA release bottleneck \(certainty: Medium\).], [Confusion at 100 mg → NMDA hypofunction confirmed \(same pattern as ketamine sensitivity — two structurally different NMDA antagonists produce the same cognitive ceiling at subtherapeutic doses — certainty: High\).], [NMDA side-effect signal dominance for the NMDA component, Category III for the DA component.],
)


*Mechanism Family 8 — Mast Cell (MCAS):* Mast cells release histamine, prostaglandins, leukotrienes, and tryptase. Different drugs probe different mediators. The side-effect signal identifies which mediator dominates.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [Niacin \(50--500 mg\)], [II \(pure probe\)], [No therapeutic indication for niacin at these doses for MCAS.], [Severe flush at 25--50 mg → dermal mast-cell prostaglandin hyper-reactivity (presumed PGD2; severe cutaneous MCAS — certainty: High for the MCAS severity, not for the mediator identity). No flush at 500 mg → HCA2 desensitization or PGD2 synthase deficiency. Flush prevented by aspirin → strongly supports a COX-dependent prostaglandin pathway (PGD2 vs PGI2 not separable by this probe). Flush prevented by antihistamines → consistent with a histamine-driven flush rather than a prostaglandin-driven one (an antihistamine-prevented flush does not by itself exclude a prostaglandin component — one candidate reading is a two-leg cascade in which the prostaglandin initiates mast-cell histamine release and the antihistamine blocks that second leg; this amplification reading is the book's inference at speculation grade (0.35), not a cited mechanism — the book's own mediator-escape record notes PGD2's receptors (DP1/CRTH2/TP) are not antihistamine-blocked, which is also why an unblocked prostaglandin leg remains possible).], [Niacin is a pure side-effect probe. It has no therapeutic indication as an MCAS probe — the side effect IS the entire diagnostic signal.],
  [Aspirin \(low-dose\)], [II], [Anti-inflammatory/pain benefit → COX-1/COX-2-driven inflammation rate-limiting \(certainty: Medium\).], [Worsening MCAS symptoms → prostaglandin-mediated mast cell stabilization was active; removing it unmasks MCAS \(certainty: High — a book-generated mechanistic rule, deductively strong but not source-anchored: no primary aspirin-challenge study is cited in this probe family\). No MCAS worsening → prostaglandin-independent MCAS.], [The side-effect signal IS the diagnostic signal. A patient whose MCAS worsens on aspirin has produced a pattern consistent with prostaglandin-buffered mast cells (a worsening pattern, not a subtype identification — the three-way readout above governs).],
  [DMF \(dimethyl fumarate\)], [II], [Nrf2 activation → antioxidant benefit \(certainty: Medium\). Null → Nrf2 not rate-limiting.], [Severe flushing at 120 mg → mast cell hyper-reactivity \(consistent with a prostaglandin-mediated MCAS readout (COX-dependent; the specific prostaglandin is presumed PGD2), Pattern 3\) (certainty: Low — one soft observation; matches the probe caveat at ch25 sec-02 subsec-01 subsubsec-02:8 (one soft observation, not confirmation; the prostaglandin is presumed PGD2 — COX-1 products are not separable by this probe)). Flushing prevented by aspirin → consistent with a prostaglandin-mediated MCAS readout (COX-dependent; the specific prostaglandin is presumed PGD2). Note: aspirin worsens MCAS symptoms in the prostaglandin-buffered subtype (see ch25 sec-10 subsec-01:25 — NSAIDs are contraindicated in this MCAS subtype — and subsec-05 subsubsec-02:7) — so aspirin pre-medication is itself a diagnostic probe, not just a prevention. The cited source separates three readouts this row compresses: systemic prostaglandin-buffered MCAS (aspirin worsens symptoms → avoid NSAIDs in this subtype, use antihistamine-led control), cutaneous prostaglandin hyper-reactivity (presumed PGD2; aspirin prevents flush → aspirin is usable prophylactically, and the prevention is the readout), and prostaglandin-independent MCAS (no aspirin effect → antihistamine-led control, look outside prostaglandins) — flush prevention alone does not identify the subtype. Aspirin pre-medication carries the standard NSAID safety screen: NSAID-exacerbated respiratory disease, GI ulceration or bleeding, anticoagulation, platelet disorders, and adolescents (Reye syndrome).], [The flushing side effect is the MCAS probe; the Nrf2 therapeutic effect is a separate diagnostic axis.],
)


*Mechanism Family 9 — Glutathione/Nrf2/Oxidative Stress:* The side-effect signal reveals which downstream system is the bottleneck in the redox cascade.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [NAC \(600--1,200 mg\)], [II], [Reduced oxidative stress → glutathione synthesis rate-limiting \(certainty: Low—Medium\). Null → GSH system not rate-limiting, or cysteine is diverted to other pathways.], [Worsening fatigue at 600 mg → thiol-radical burst exhausts GSH before synthesis, OR cysteine diverted from transsulfuration \(H₂S vasodilation lost\), OR copper chelation impairs DBH \(certainty: Medium—High for each\). Worse at 600 mg, better at 1,200 mg → initial radical burst cleared by higher GSH synthesis — confirms high oxidative stress AND functional GSH machinery. Worse at all doses → chronic thiol stress or H₂S pathway dependence.], [The side-effect signal is the primary diagnostic signal. A patient who gets worse at 600 mg and better at 1,200 mg has confirmed their oxidative stress level and GSH synthesis capacity simultaneously.],
)


*Mechanism Family 10 — Mitochondrial:* Energy substrate supplementation can produce worsening if the ETC bottleneck is downstream of the supplemented node. The side-effect signal maps the block site.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [CoQ10, NADH, L-carnitine, D-ribose], [II], [Improved energy → supplemented node was rate-limiting \(certainty: Low—Medium for any single supplement\). Null → node not rate-limiting \(most common outcome; non-informative\).], [Worsening, not improvement → downstream ETC block confirmed \(certainty: Medium--High\). CoQ10 worsen → Complex III block. NADH worsen → Complex I functional, Complex III+ blocked. Carnitine worsen → lipid peroxide overload. The pattern of which supplement worsens and which doesn't maps the ETC block site.], [The side-effect signal dominates diagnostic yield. Therapeutic null is common and non-informative because the bottleneck is rarely at the node being supplemented. Worsening is rare but highly informative.],
)


*Mechanism Family 11 — Orexin/Arousal:* The orexin system in ME/CFS may be suppressed (microglial inflammation → orexin neuron inhibition) or desensitized from chronic compensatory activation. The side-effect signal reveals which.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [DORA \(daridorexant, suvorexant\)], [II], [Improved sleep maintenance → pathological nocturnal orexin surges suppressed \(certainty: Medium\). Null → orexin-driven awakenings not the mechanism, or orexin tone already at floor.], [Sleep paralysis at low dose → orexin tone critically low \(certainty: High — borderline narcolepsy-level deficiency\). No effect on sleep → orexin tone already at floor. No sleep paralysis + improved maintenance → orexin tone normal.], [The side-effect signal \(sleep paralysis at microdose\) IS the orexin-tone assay. The therapeutic effect is secondary.],
  [Modafinil/Armodafinil], [III], [Cognitive benefit → DA deficiency confirmed \(certainty: Medium\). Null → DAT dysfunctional.], [Insomnia ceiling → orexin/histamine axis intact + DA-sensitive. Next-day fatigue → energy reserve is bottleneck, not arousal. No insomnia at 200 mg → orexin/histamine axis desensitized \(consistent with orexin suppression model\).], [Both signals are diagnostic and orthogonal.],
)


*Mechanism Family 12 — Autoimmune (GPCR AAb, B-cell, Plasma-cell):* Immune-modulating drugs produce a response pattern that distinguishes AAb subtype, B-cell vs. plasma-cell source, and complement involvement.

#table(
  columns: (auto, auto, auto, auto, auto),
  table.header(
    [*Drug*],
    [*Category*],
    [*Signal-1 \(Therapeutic\)*],
    [*Signal-2 \(Side-Effect — dominant\)*],
    [*Reasoning*],
  ),
  [IVIG], [II], [Sustained improvement → circulating IgG AAb present + rate-limiting \(certainty: Medium\). Null → AAb absent or not rate-limiting, or profound immune exhaustion.], [Transient flare \(48--72h\) → consistent with AAb neutralization + complement activation \(the flare is the primary readout; 'diagnostic signal' means it is the observed endpoint, not proof of the mechanism\). Flare >7 days → complement-MCAS amplification loop. No flare + no response → no AAb, or immune exhaustion.], [The side-effect signal is the primary diagnostic signal. The flare confirms AAb presence more directly than the therapeutic response — the body is mounting a reaction to the neutralized immune complexes.],
  [Rituximab], [III], [Response → AAb from dividing plasmablasts \(certainty: Medium\). Null → AAb from long-lived plasma cells \(rituximab-spared\), or AAb not rate-limiting.], [Infusion reactions → intact immune recognition. Transient response \(weeks → relapse\) → B-cell repopulation re-drives AAb.], [Both signals contribute. The null/non-null distinction for rituximab vs. IVIG vs. daratumumab distinguishes plasmablast vs. plasma-cell AAb source.],
  [BC007, Immunoadsorption], [III], [Response → GPCR AAb present and rate-limiting \(certainty: Medium--High if response is robust\). Null → AAb absent or not rate-limiting.], [BC007 working where IA fails → AAb subtype not removed by protein A columns \(IgG3, IgA\). IA working where BC007 fails → AAb target not among BC007's known aptamers.], [Both signals are diagnostic.],
)


==== The Fifth Diagnostic Pattern as a Category II Sentinel

Note that Pattern 5 — *absence of an expected side effect* — is the most information-dense signal in the entire framework, and it is almost exclusively a Category II phenomenon (Side-Effect = Primary). When a drug that *should* produce a side effect produces none, the responding system is too damaged to react. This is the body's silence as diagnostic data:

- Midodrine producing no piloerection → cutaneous α1 receptors denervated (length-dependent sympathetic neuropathy). The body cannot produce goosebumps — and that inability is the diagnosis.
- Antihistamines producing no sedation → CNS H1 receptors desensitized from chronic mast cell histamine exposure. The body is so accustomed to high histamine that blocking it produces no perceptible change.
- Caffeine producing no tachycardia → central sympathetic activation failure. The CNS cannot mount a catecholamine response to adenosine blockade.
- Droxidopa producing no orthostatic improvement → AADC deficiency or VMAT2 terminal loss. The precursor arrives but cannot be converted or stored.
- Pramipexole producing no nausea or dizziness → D2/D3 receptors in area postrema and cardiovascular centres are too damaged to respond. The drug that commonly causes nausea at label level during RLS and Parkinson's titration is inert in this patient — and that inertness is the tightest readout this drug can produce (specificity of the readout, not of the inference — section reading rule).

In each case, the *lack* of the drug's most reliable and universal side effect is a readout that constrains the hypothesis space more tightly than a therapeutic response — certainty of the inference is still governed by the section reading rule. A null therapeutic response has many possible explanations (wrong dose, wrong duration, mechanism not rate-limiting, individual metabolism). An absent universal side effect has far fewer: the responding system is absent, desensitized, or blocked.

==== Practical Clinical Integration

For every new medication trial, patients and clinicians should record two questions with equal weight:

#strong[Before each trial:] For this drug, which signal is Category I (therapeutic = primary), II (side-effect = primary), or III (both)?

#strong[After each trial:] Record both: (1) Did the therapeutic effect occur? At what dose? (2) Did the expected side effects occur? At what dose? Which expected side effects were ABSENT?

The side-effect profile — including the silences — is as much a part of the diagnostic record as the therapeutic response. A patient who has tried 10 medications has generated 20 signals (10 therapeutic, 10 side-effect profiles), not 10. A patient whose records show "LDN: did not help" has discarded diagnostic information. The same patient whose records show "LDN: no therapeutic response. ALSO no sedation, no dysphoria, no GI effects, no sleep changes at any dose up to 4.5 mg" has generated a high-certainty finding: their TLR4 and opioid systems are either non-functional or non-contributory — both receptors must be non-responsive for neither agonism nor antagonism to produce any perceptible effect.

This is the Ligand-Receptor Duality in practice: the drug is two probes, not one. The patient's body is the assay. And in ME/CFS — where the readout systems may be damaged in ways that conventional medicine has no other way to measure — the side effect may be the most valuable diagnostic test the patient ever undergoes.

*Consequence:* Every medication section in this paper's treatment chapters should, where applicable, include a Ligand-Receptor Duality classification (Category I--IV) for that drug in ME/CFS, specifying which signal carries the diagnostic information and why. The classification should cite the relevant mechanism family from the matrix above.

*Certainty: 0.25.* The Ligand-Receptor Duality is a conceptual meta-framework for organizing the existing five diagnostic patterns (Patterns 1--5). It introduces no new empirical claims — it is a reclassification of existing pharmacodiagnostic logic under a unified principle. The Category assignments for each drug are derived from the mechanistic reasoning embedded in Patterns 1--5, which themselves carry certainty = 0.30. The meta-framework inherits this certainty and applies an additional 0.05 discount for the abstraction layer between principle and specific drug assignments. No formal validation of the classification rubric against clinical data has been performed; the rubric is offered as a tool for structuring diagnostic reasoning, not as a validated diagnostic instrument.

*Origin:* mechanisms-of-action framework, user-specified conceptual framing, 2026-07-26.
