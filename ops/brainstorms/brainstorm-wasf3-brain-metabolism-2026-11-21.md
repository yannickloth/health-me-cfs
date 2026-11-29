# Brainstorm: WASF3 Brain Metabolism (wasf3-brain-metabolism)
Date: 2026-11-21 · Decision: PROCEED (brain-specific claim integrated as #speculation, cert 0.35)
Base evidence: single-lab (NHLBI/Hwang) mouse model + one n=14 Fukuda muscle-biopsy cohort; NO human ME/CFS brain data. Certainty ceiling for any brain-specific idea ≈ 0.40.

Core mechanism recap: WASF3 ↑ in ME/CFS muscle (@wang2023wasf3, n=14 Fukuda cohort). In mouse brain (@Syed2026WASF3Brain): WASF3 localizes to MAMs (ATAD3-positive fraction) → disrupts Complex IV (↓MTCO1/COX, ↓CIII2+IV supercomplex) → glycolytic shift + hypometabolic state (↓OCR; fructose 1,6-bisphosphate 0.68×; ↑ 1-lignoceroyl-GPC 24:0 VLC-lysophosphatidylcholine, peroxisome signal; ↓β-oxidation; "resembles" Naviaux 2016 @Naviaux2016metabolic) → p38 MAPK→IEX1→ATPIF1 (ATP5IF1) degradation → ↓ATPIF1 → impaired cued fear-conditioning. WASF3 KO: ↑ATPIF1, ↑oxidative metabolism, cognition preserved under stress; KO has no spontaneous phenotype (WASF3 = effector, not root cause). Voluntary wheel running reverses WASF3/p38/ATPIF1 in rodents only. ATPIF1 = established cognition node (@EsparzaMolto2021ATPIF1); serum ATPIF1 lower in ME/CFS (@Hoel2026proteome). ATAD3A binds WASF3 at the mitochondrial membrane (@Teng2016ATAD3A).

Already integrated in Phase 3 (not re-proposed here): `spec:wasf3-mam-brain-energy` (core mechanism + predictions), `lim:wasf3-effector-not-root-cause`.

---

## 1. Novel hypotheses

### 1.1 p38 MAPK → IEX1 → ATPIF1 as a druggable cognition node
- **Mechanistic rationale:** The WASF3 paper's cognitive arm runs through a linear, pharmacologically tractable cascade: p38 MAPK activation → IEX1 (NDRG2 family) induction → ATPIF1 degradation → loss of the ATPIF1-dependent metabolic brake that @EsparzaMolto2021ATPIF1 showed is required for learning-associated metabolic reprogramming in neurons. If ME/CFS brain fog uses this cascade, the node is druggable at three points (p38, IEX1, ATPIF1 stabilization), and serum ATPIF1 (@Hoel2026proteome) gives a peripheral window onto it.
- **Evidence link:** @Syed2026WASF3Brain (mouse brain cascade); @EsparzaMolto2021ATPIF1 (ATPIF1 as cognition node, independent lab); @Hoel2026proteome (ME/CFS serum ATPIF1 ↓, independent proteome cohort).
- **Certainty:** 0.30 (two independent supports for the ATPIF1-cognition link; the WASF3→ATPIF1 bridge is single-lab mouse only)
- **Falsifiable prediction:** In a human ME/CFS cohort, serum/plasma ATPIF1 correlates with cognitive impairment scores (e.g., SSQ, digit vigilance) inversely, controlling for severity; in ME/CFS patient-derived cells, p38 inhibition (losmapimod-class) raises ATPIF1 protein. If no ATPIF1–cognition correlation exists in humans, the cascade is not the brain-fog mechanism.
- **Consequence:** If true, brain fog in a ME/CFS subset becomes a treatable metabolic target with named drugs already in development for other diseases, rather than an untreatable symptom.
- `origin: brainstorm`

### 1.2 MAM integrity as a measurable upstream node in ME/CFS
- **Mechanistic rationale:** The WASF3 paper puts the protein at mitochondria-associated membranes, the ER–mitochondria contact site that governs calcium transfer, lipid exchange, fission positioning, and local ATP supply to ER function. MAM integrity is therefore a plausible convergent upstream node: it is measurable (proximity ligation, split-GFP, EM contact-site quantification in peripheral cells), and its disruption would generate several documented ME/CFS findings at once (impaired Ca2+ handling, mitochondrial fission imbalance, lipid transport defects, ER stress amplification). The paper currently has MAM as a gap (gap-g13); this idea reframes the gap as a testable node.
- **Evidence link:** @Syed2026WASF3Brain (MAM localization via ATAD3 fraction); @Teng2016ATAD3A (ATAD3A–WASF3 binding); gap-g13 (MAM node in paper).
- **Certainty:** 0.20 (localization is solid in the mouse paper; MAM disruption as an ME/CFS phenomenon is unmeasured in humans)
- **Falsifiable prediction:** Primary fibroblasts or blood-derived cells from ME/CFS patients show reduced ER–mitochondria contact-site density (EM) or reduced VAPB–PTPIP51-type proximity signal vs matched controls, correlating with disease duration. If peripheral cells show normal MAM architecture, the MAM hypothesis loses its measurable hook.
- **Consequence:** A routine blood-cell test could one day measure the physical tethering between a patient's mitochondria and ER, turning "mitochondrial dysfunction" from a vague claim into a quantified, trackable one.
- `origin: brainstorm`

### 1.3 WASF3 as an MAM convergence point: ER stress (UPR/PERK) + calcium + fission (ATAD3A/DRP1)
- **Mechanistic rationale:** WASF3 is stress-inducible and ER-stress-inducible. ME/CFS literature carries independent evidence of UPR/PERK activation, calcium-handling defects, and mitochondrial fission–fusion imbalance — usually discussed as separate findings. WASF3 at the MAM is a single node where all three can meet: stress → WASF3 → MAM remodeling → fission (via ATAD3A/DRP1 geometry at contact sites) + calcium leak + lipid-transfer defect → Complex IV disruption. Unification matters because it converts three parallel open threads into one cascade with a common upstream trigger.
- **Evidence link:** @Syed2026WASF3Brain + @Teng2016ATAD3A (WASF3–ATAD3A–fission axis); UPR/PERK and fission content already in ch07/ch08 (no new papers needed to frame the link, but each leg needs its own citation at integration time); "no literature — novel" for the specific unifying claim.
- **Certainty:** 0.15 (each leg is evidenced elsewhere; the unification is the novel part, and it is asserted by localization + co-binding only)
- **Falsifiable prediction:** In a cell model, PERK activation (tunicamycin) raises WASF3 and increases DRP1-positive fission at MAM contact sites; WASF3 knockdown blunts stress-induced fission without changing basal fission. If stress-induced fission is WASF3-independent, the unification fails.
- **Consequence:** If true, one upstream test (a WASF3/ER-stress panel) would explain several disconnected ME/CFS lab findings in a single report, giving clinicians one target instead of three.
- `origin: brainstorm`

### 1.4 The VLC-lysophospholipid signal (1-lignoceroyl-GPC 24:0) as a second, peroxisomal organellar defect
- **Mechanistic rationale:** The WASF3 metabolome shows ↑1-lignoceroyl-GPC 24:0, a very-long-chain lysophosphatidylcholine whose handling implicates peroxisomal α-oxidation/phospholipid remodeling, alongside ↓β-oxidation (mitochondrial). Two organelles in one signature is more than a "mitochondria" story: peroxisomes and mitochondria share fatty-acid chains (peroxisomal α/β-oxidation shortens VLCFAs, mitochondria finish them), and peroxisome–ER contacts are increasingly recognized in membrane lipid homeostasis. ME/CFS has scattered peroxisome-adjacent evidence (plasmalogen deficits, DHA metabolism) never linked to a brain metabolic phenotype.
- **Evidence link:** @Syed2026WASF3Brain (the VLC-LPC 24:0 finding itself); "no literature — novel" for linking it to plasmalogen/peroxisomal findings in ME/CFS.
- **Certainty:** 0.12 (single un-replicated metabolomic finding in mouse brain; the peroxisome bridge is associative)
- **Falsifiable prediction:** Plasma very-long-chain lysoPC species (24:0, 26:0 GPC species) are elevated in ME/CFS vs controls, and correlate with the plasmalogen index (NLR). If plasma VLC-lysoPCs are normal in ME/CFS cohorts, the brain peroxisome signal is mouse-specific noise.
- **Consequence:** A cheap targeted blood lipid test could reveal that some ME/CFS patients have a second, peroxisome-side membrane problem, opening an entirely unexplored diagnostic lane.
- `origin: brainstorm`

### 1.5 IAA (histamine-derived endogenous GABA-A agonist) as a brain-fog signal tied to a hypometabolic state
- **Mechanistic rationale:** Indole-3-acetic acid (IAA) is a histamine-pathway-derived endogenous GABA-A-receptor agonist; Nakatomi et al. (@Nakatomi2014neuroinflammation) proposed elevated IAA in ME/CFS CSF as a mechanism of "brain fog" via tonic GABAergic inhibition. A WASF3-driven hypometabolic, glycolytic-shifted brain state is the kind of metabolic environment (altered astrocyte metabolism, reduced oxidative capacity) in which local GABAergic tone shifts (astrocytic glutamate→GABA routing, reduced GABA uptake energy dependence) plausibly emerge. IAA elevation and hypometabolism may be two readouts of one brain state, not two mechanisms.
- **Evidence link:** @Nakatomi2014neuroinflammation (IAA claim, contested, single-source); @Syed2026WASF3Brain (hypometabolic state); "no literature — novel" for the IAA–hypometabolism link.
- **Certainty:** 0.10 (both legs weak; IAA replication failed in @Nakatomi2014 replication attempts — treat as low)
- **Falsifiable prediction:** In an ME/CFS CSF cohort, IAA correlates inversely with brain FDG-PET SUV (hypometabolism marker) and with brain-fog symptom scores. If IAA does not replicate at all in independent ME/CFS CSF samples, the bridge is moot.
- **Consequence:** If the link holds, brain fog gains a single measurable spinal-fluid marker that a neurologist could order, instead of a symptom checklist.
- `origin: brainstorm`

### 1.6 F-1,6-BP / PKM2 tetramer–dimer switch as the glycolytic-shift target
- **Mechanistic rationale:** ↓fructose 1,6-bisphosphate (0.68×) in WASF3-brain means flux through PFK-1 is down — the brain is deliberately running the glycolytic gate shut, not failing at glycolysis (lactate/pyruvate handling is consistent with a suppressed-oxidative, gated-glycolysis state, like the Naviaux transition metabolome @Naviaux2016metabolic). PKM2 tetramerization (pyruvate kinase M2) is a pharmacologically targetable gate on the same flux axis: tetramer promotes oxidative funneling, dimer promotes anabolic/glycolytic shunting. The F-1,6-BP drop is a quantifiable output; PKM2 ligand biology (metformin-class effects, DASA-derivative class preclinical activators) offers a lever.
- **Evidence link:** @Syed2026WASF3Brain (F-1,6-BP 0.68×); @Naviaux2016metabolic (transition metabolome framing). PKM2 pharmacology citations needed at integration (Ch-inami/PKM2 literature is outside current bib).
- **Certainty:** 0.12 (the measurement is real in the mouse; targeting the switch for ME/CFS is inference stacked on inference)
- **Falsifiable prediction:** ME/CFS plasma/serum F-1,6-BP (and glycolytic intermediate ratios, e.g., F-1,6-BP/F-6-P) are reduced vs controls and normalize in patients who improve; in the mouse model, a PKM2 activator restores brain OCR without changing WASF3 levels (places the switch downstream of WASF3).
- **Consequence:** A standard metabolite panel on a blood draw could track how deeply "metabolically switched-down" a brain is, giving one objective number to the subjective complaint of brain fog.
- `origin: brainstorm`

### 1.7 Is the Naviaux "hypometabolic/transcriptional metabolic response" state the SAME state as WASF3-driven hypometabolism?
- **Mechanistic rationale:** @Naviaux2016metabolic describes a cell-metabolic stress response (CSF signature: ↑TCA intermediates, ↑lactate/pyruvate ratio in some readings, ↓oxaloacetate/α-ketoglutarate dynamics, anti-inflammatory/anti-apoptotic, hypometabolic, reverse-Warburg-like) triggered by mitochondrial injury. @Syed2026WASF3Brain independently finds a glycolytic shift, ↓OCR, ↓β-oxidation, "resembles Naviaux." If the states are the same downstream program, WASF3 is one upstream route to it — meaning the Naviaux CSF biomarker battery is a proxy readout of WASF3-axis activity, and ME/CFS hypometabolism findings (@Hrvatin2020torpor framing, ch07 sec-27 framework) collapse toward one mechanism. If they are distinct states, the paper keeps two independent hypometabolism hypotheses and must not merge them.
- **Evidence link:** @Naviaux2016metabolic; @Syed2026WASF3Brain; @Hrvatin2020torpor (torpor framing); ch07 open question @oq:brain-hypometabolism-primary-vs-secondary (the primary-vs-secondary question this idea feeds).
- **Certainty:** 0.22 (overlap is asserted by the source paper's own language; head-to-head metabolomic comparison has never been done)
- **Falsifiable prediction:** Direct comparison: WASF3-overexpressing mouse brain metabolome overlaid with the Naviaux CSF/plasma signature — shared axis (which metabolites move in both) vs divergence (which do not). Quantitative prediction: ≥6 of the 16 Naviaux signature components move concordantly in the WASF3 model. If the signatures are orthogonal, they are distinct states and the paper must present them as competing.
- **Consequence:** This decides whether the ME/CFS field is describing one metabolic state by three names, or several separate ones — a map-of-the-field question patients and clinicians have been asking for a decade.
- `origin: brainstorm`

### 1.8 Brain ATPIF1 tone as the coupling term between metabolic state and cognition, modifiable by sleep architecture
- **Mechanistic rationale:** @EsparzaMolto2021ATPIF1 shows ATPIF1 enables the learning-evoked metabolic switch in neurons (localized ATP/ADP control at synapses) and is degraded under excess network activity. ME/CFS has both impaired learning/memory ("brain fog", ch09 sec-07) and unrefreshing sleep with disrupted architecture. Candidate coupling: unrestorative sleep → chronic network overactivity/p38 tone → ATPIF1 degradation → synapse metabolic inflexibility → cognitive complaints. This positions ATPIF1 as the molecular bridge between the sleep findings and the cognition findings, and it is peripherally visible (@Hoel2026proteome serum ATPIF1).
- **Evidence link:** @EsparzaMolto2021ATPIF1; @Hoel2026proteome; "no literature — novel" for the sleep-architecture→ATPIF1 leg.
- **Certainty:** 0.12 (the sleep-cognition coupling is clinical fact; the molecular bridge is invented here)
- **Falsifiable prediction:** In ME/CFS subjects, serum ATPIF1 measured before/after a sleep-normalization intervention (CBT-I or melatonin-anchored, no exercise) tracks the magnitude of brain-fog improvement. No change → bridge unsupported.
- **Consequence:** If true, fixing sleep becomes a molecularly-targeted treatment for brain fog with a blood test attached, not a lifestyle suggestion.
- `origin: brainstorm`

## 2. Research directions

### 2.1 Human brain WASF3/ATPIF1 protein measurement (post-mortem cohort)
- **Mechanistic rationale:** Every brain-specific claim in this brainstorm rests on mouse. The only way to raise any brain claim's ceiling is to show WASF3 and ATPIF1 are altered in human ME/CFS brain tissue. Existing ME/CFS brain banks (e.g., NPF/Brain Biodiagnostics Bank, Johns Hopkins ME/CFS biobank) have fixed tissue; IHC/Western for WASF3, ATPIF1, MTCO1, IEX1 in frontal cortex + hippocampus, matched for age/PMED/fixation time, is a tractable first study.
- **Evidence link:** @wang2023wasf3 (muscle precedent); @Syed2026WASF3Brain (targets to measure); "no literature — novel" for the human brain study itself.
- **Certainty:** 0.35 (this is a study proposal, not a claim — the number is the prior that the human finding replicates the mouse)
- **Falsifiable prediction:** ME/CFS cases show ↑WASF3 and/or ↓ATPIF1 in cortex vs matched controls. Null result is the informative outcome: it freezes brain WASF3 claims at mouse-only status.
- **Consequence:** Decides within one study, at modest cost, whether this whole brain hypothesis deserves the next decade of attention.
- `origin: brainstorm`

### 2.2 Independent replication of the WASF3 muscle finding (the n=14 Fukuda cohort problem)
- **Mechanistic rationale:** @wang2023wasf3 rests on 14 sedentary ME/CFS biopsies vs 15 controls with a BMI-matched + exercise-matched design, and the same lab generated the brain paper. The entire cascade imported into this chapter stands on that cohort. A blinded replication in an independent cohort (e.g., OpenME/CFS biobank quad muscle biopsies, n≥60, severity-stratified, NIH-IRB-defined ME/CFS criteria) measuring WASF3 protein + citrate synthase + fiber-type composition is prerequisite to everything else.
- **Evidence link:** @wang2023wasf3; @Syed2026WASF3Brain (downstream consumer of the finding).
- **Certainty:** 0.30 (prior that a single-lab western-blot finding replicates — historically ~50% for proteomics-adjacent findings, tempered by the group's internal consistency with @Hoel2026proteome ATPIF1)
- **Falsifiable prediction:** Independent cohort reproduces elevated WASF3 in sedentary ME/CFS muscle vs matched controls, with effect size within a factor of two of the original. Failure collapses the cascade to "mouse mechanism with a single unreplicated human muscle hint."
- **Consequence:** Patients and clinicians get a yes/no answer about whether a muscle biopsy could ever be part of ME/CFS diagnosis, instead of a hypothesis kept alive by one small study.
- `origin: brainstorm`

### 2.3 MAM integrity measurement in ME/CFS peripheral cells (assay development study)
- **Mechanistic rationale:** MAM is the paper's known gap (gap-g13). No ME/CFS study has ever quantified ER–mitochondria apposition. Study design: immortalized lymphoblast lines or skin fibroblasts from ME/CFS (n≥30) vs controls (n≥30); readouts: EM contact-site density, VAPB–PTPIP51 proximity ligation, citrate synthase–ER colocalization, MAM fraction proteomics (ATAD3, WASF3, DRP1, IP3R, VDAC). Secondary readout: is MAM fraction WASF3 elevated in human cells the way it is in mouse brain?
- **Evidence link:** @Syed2026WASF3Brain; @Teng2016ATAD3A; gap-g13.
- **Certainty:** 0.20 (feasibility is high; prior of a positive human signal is moderate-low)
- **Falsifiable prediction:** ME/CFS fibroblasts show a reproducible MAM phenotype (contact density, proteome shift) separable from controls. Null closes gap-g13 with a negative, which is worth publishing.
- **Consequence:** Gives ME/CFS research its first cell-based structural assay — a measurable thing to aim treatments at — and costs far less than a brain study.
- `origin: brainstorm`

### 2.4 ATPIF1 in CSF and serial blood as a surrogate cognition-linked marker
- **Mechanistic rationale:** ATPIF1 is the most independently supported node in this whole cascade (@EsparzaMolto2021ATPIF1 cognition requirement; @Hoel2026proteome ME/CFS serum ↓, independent cohort). The gap is: is serum ATPIF1 state-linked (drops during crashes, tracks cognition week-to-week) or trait-linked (stable low baseline)? Longitudinal design: 20 ME/CFS + 20 controls, weekly serum for 12 weeks with symptom/cognition diaries (digit vigilance, SSQ), plus a lumbar-PET-paired CSF subset (n≈12) for CSF:serum ratio. State-linked behavior is what makes it usable as a monitoring surrogate.
- **Evidence link:** @Hoel2026proteome; @EsparzaMolto2021ATPIF1.
- **Certainty:** 0.25 (biomarker-development prior; the discovery cohort is small and proteomic)
- **Falsifiable prediction:** Serum ATPIF1 shows within-subject covariation with within-subject cognitive worsening over weeks (ICC > 0.5 with diary scores). If stable-trait only, it can never be a crash monitor, only a cohort-level finding.
- **Consequence:** Patients could one day get a blood test that objectively tracks their brain-fog severity over time, replacing self-report in trials.
- `origin: brainstorm`

### 2.5 CBF-vs-production co-measurement in the same patient (delivery vs production, resolved)
- **Mechanistic rationale:** The paper carries two competing brain-energy explanations: hypoperfusion (reduced CBF, especially upright; @VanCampenEtAl2020 — delivery problem) and WASF3/torpor-like hypometabolism (production problem; @Hrvatin2020torpor, @Syed2026WASF3Brain, ch07 sec-27 framework @oq:brain-hypometabolism-primary-vs-secondary). They have never been measured in the same patients. Design: same cohort gets arterial-spin-labeling CBF (supine + upright) AND FDG-PET (CMRglc), plus orthostatic symptoms and severity strata. The mathematical decoupling: if CBF is reduced and CMRglc per unit flow is normal, delivery explains the deficit; if CMRglc falls beyond flow, production is primary.
- **Evidence link:** @VanCampenEtAl2020; @Hrvatin2020torpor; @Syed2026WASF3Brain; @oq:brain-hypometabolism-primary-vs-secondary.
- **Certainty:** 0.30 (strongest near-term discriminator available; two independent literatures support doing it)
- **Falsifiable prediction:** In ME/CFS, the flow–metabolism coupling ratio separates a hypoperfusion-predominant subgroup from a hypometabolism-predominant subgroup. A uniform pattern (all patients flow-coupled) collapses the production-side hypotheses toward irrelevance.
- **Consequence:** Settles the central argument about the tired brain — is it starved of fuel supply, or has it deliberately turned the fuel down — which determines which treatments can ever work.
- `origin: brainstorm`

### 2.6 Closing the muscle→brain link: is WASF3 a whole-body stress effector?
- **Mechanistic rationale:** The muscle finding (@wang2023wasf3) and the brain finding (@Syed2026WASF3Brain) are linked only by the same protein. Missing link: what systemic signal raises WASF3 in both tissues? Candidate mediators in the mouse paper's own data: p38 activation is a shared upstream kinase; stress-axis hormones (corticosterone), lactate, cytokines (IL-6 → p38), and sympathetic tone are candidate carriers. Design: measure WASF3 in muscle AND a peripheral p38-activation marker (phospho-p38 in blood cells) in the same ME/CFS subjects; test in the mouse whether brain WASF3 rises after forced muscle use (the exercise myokine direction, rodent only).
- **Evidence link:** @wang2023wasf3 + @Syed2026WASF3Brain (the two endpoints to bridge); "no literature — novel" for the mediator study.
- **Certainty:** 0.15
- **Falsifiable prediction:** Within ME/CFS subjects, muscle WASF3 and blood phospho-p38 correlate within-subject; in mice, a single forced-exercise bout raises brain WASF3 within 24-48 h (relevant to post-exertional worsening). If no within-subject correlation exists, the two WASF3 findings are probably two separate observations, and the chapter must stop implying one cascade spans both tissues.
- **Consequence:** Directly addresses the most patient-relevant question — why symptoms worsen after exertion — by testing whether exertion talks to the brain through this pathway.
- `origin: brainstorm`

## 3. Drug ideas (all research-stage; ME/CFS safety flags mandatory)

### 3.1 p38 MAPK inhibitors (losmapimod, ralimetinib class)
- **Mechanistic rationale:** The WASF3→ATPIF1 degradation arm runs through p38. p38 inhibitors are advanced pharmaceuticals (losmapimod completed phase II in COPD/CVD; ralimetinib approved in Japan for RA) with human safety data. In the WASF3 mouse model, p38 inhibition should stabilize IEX1/ATPIF1 balance and preserve cognition under stress. Also relevant: p38 is downstream of IL-6/IL-1, tying the idea to the neuroinflammation branch.
- **Evidence link:** @Syed2026WASF3Brain (p38 arm); @EsparzaMolto2021ATPIF1 (the node the drug would protect).
- **Certainty:** 0.15 (target engagement is real in mouse; human ME/CFS evidence: zero)
- **Falsifiable prediction:** In the WASF3 stress model, losmapimod-class dosing prevents ATPIF1 loss and fear-conditioning deficit. Human prediction (far off): ME/CFS subset with low serum ATPIF1 + high phospho-p38 shows cognitive signal from p38-targeted therapy in a challenge trial. ⚠️ SAFETY FLAG: p38 inhibitors show cardiomyocyte effects (losmapimod transaminase/EF observations in COPD trials); ME/CFS cardiac findings (reduced VO2max, chronotropic issues) make cardiac monitoring non-negotiable. ME/CFS crash risk from any CNS-active agent is unquantified.
- **Consequence:** A class of heart-safe, clinically-tested anti-inflammatory drugs is sitting in pharma freezers with a plausible ticket to ME/CFS brain fog — nobody has tried it.
- `origin: brainstorm`

### 3.2 Direct ATPIF1 modulation (stabilization, not inhibition)
- **Mechanistic rationale:** ME/CFS is unusual here: ATPIF1 is LOW (serum @Hoel2026proteome; brain, in the model), and ATPIF1 is *required* for the learning-associated metabolic switch (@EsparzaMolto2021ATPIF1). The therapeutic direction is to prevent ATPIF1 degradation (p38-axis as above, IEX1-axis, or proteasome-axis), NOT to inhibit ATPIF1 — the opposite of the oncology literature's direction, where ATPIF1 is high and inhibition is pursued. No ATPIF1-targeted drug exists. Small-molecule work would need structural programs (ATPase IF inhibitor complexes exist as screening tools in cancer).
- **Evidence link:** @Hoel2026proteome; @EsparzaMolto2021ATPIF1; @Syed2026WASF3Brain.
- **Certainty:** 0.08 (target is real, drug does not exist; ME/CFS-specific direction is a genuine novelty of this brainstorm)
- **Falsifiable prediction:** Overexpressing a degradation-resistant ATPIF1 mutant in the WASF3 mouse brain rescues fear-conditioning. If rescue fails, ATPIF1 is not the cognitive effector in this model and the drug direction collapses.
- **Consequence:** Long-horizon: it would take a new drug program, so patients won't feel this for a decade — its near-term value is that it tells cancer-phase companies their ATPIF1-targeting assumption is upside-down for ME/CFS, and ME/CFS patients are the human population where ATPIF1-low cognition claims live.
- `origin: brainstorm`

### 3.3 Complex IV support (COX/ubiquinol, copper supplementation, mitochondrial COX cofactor biology)
- **Mechanistic rationale:** WASF3 disrupts Complex IV assembly/activity (↓MTCO1, ↓CIII2+IV supercomplex). Complex IV is the unique O2-reducing, copper-dependent step: cytochrome c is the substrate gate (the paper's cytochrome-c thread, subsec-01), CuA/CuB centers require copper, heme a requires heme synthesis, ubiquinone gates the Q-cycle feeding the supercomplex. A targeted question: does copper/ubiquinol repletion in a copper-deficient WASF3 mouse brain (measurable hepatic/serum copper, ceruloplasmin) partially restore MTCO1 and OCR? This keeps the intervention tethered to the defect, not to generic "mitochondrial cocktail" practice.
- **Evidence link:** @Syed2026WASF3Brain (Complex IV defect); paper's cytochrome-c subsec-01 (ch25 sec-02) for the substrate-axis framing.
- **Certainty:** 0.12 (mechanistic tether is real; no evidence ME/CFS has copper deficiency — that is the open variable)
- **Falsifiable prediction:** WASF3 mouse brain shows normal Cu and COX-cofactor content (if normal, cofactor repletion cannot fix it — the defect is WASF3-steric, not nutritional, and the idea dies, which is the useful outcome).
- **Consequence:** A blood test (ceruloplasmin, copper, ubiquinol panel) tells a clinician within a week whether the "mitochondrial supplements" a patient takes can touch the specific Complex IV lesion this model predicts, for most patients: no.
- `origin: brainstorm`

### 3.4 MAM-stabilizing agents (treprostinil-class, PRX-12835/PKCα-inhibitor for VAPB–PTPIP51, lithium's GSK3β/GRP2 axis)
- **Mechanistic rationale:** MAM composition is drug-modifiable in other diseases: treprostinil improves mitophagy/MAM-related defects in ALS models; PRX-12835 (PKCα inhibitor, Alzheimer's prodromal trial) acts on the GRP2 → VAPB–PTPIP51 MAM axis; low-dose lithium acts on GSK3β/GRP2 and has published cognition and autonomic effects. If WASF3 sits at the MAM, MAM-geometry drugs act *upstream-adjacent* to it without touching WASF3 itself. The rationale is MAM biology's own literature, imported — nothing was invented for ME/CFS.
- **Evidence link:** "no literature — novel" for ME/CFS; requires ALS/AD MAM-pharmacology citations at integration.
- **Certainty:** 0.10
- **Falsifiable prediction:** In the WASF3 model, PRX-12835-class dosing restores MAM contact geometry and Complex IV activity in brain. If MAM geometry in the model is WASF3-driven at a step drug-insensitive, flag it as un-druggable.
- **Consequence:** Three drugs already in human trials for other brain diseases would have a mechanistically-reasoned ME/CFS study attached — faster translation than any new drug.
- `origin: brainstorm`

### 3.5 IEX1 (NDRG2) axis: upstream-of-ATPIF1 target with a genetic readout
- **Mechanistic rationale:** IEX1 is the adapter p38 uses to drive ATPIF1 degradation (MEL28/ubiquitin-axis in the source paper). IEX1 is a stress-inducible NDRG family protein with E2F/CCND1 interactions in cancer biology, so ligand biology and knockout animals exist in adjacent literatures. In the WASF3 model, IEX1 manipulation should shift ATPIF1 *without* touching WASF3 — the cleanest epistasis test available to place the cascade in order: WASF3 → p38 → IEX1 → ATPIF1.
- **Evidence link:** @Syed2026WASF3Brain (IEX1 arm); "no literature — novel" for ME/CFS.
- **Certainty:** 0.08 (single source, single species, no human disease literature)
- **Falsifiable prediction:** IEX1 knockdown in WASF3-overexpressing mice prevents ATPIF1 loss and cognitive deficit (epistasis confirmed). Simultaneous IEX1 knockdown + ATPIF1 knockout abolishes the rescue (order confirmed).
- **Consequence:** Mainly a lab-mechanism study: today it buys a cleaner map of the pathway, not a treatment.
- `origin: brainstorm`

### 3.6 Senolytic adjacency: dasatinib + quercetin acting on the stress-senescent muscle origin
- **Mechanistic rationale:** (Supplemental idea, research-stage.) The paper's senescence content (@BakkenEtAl2025senescence, senescence section) and the muscle WASF3 finding intersect: senescent cells are SASP-rich, SASP (IL-6) activates p38, p38 is the WASF3 cascade's trunk. If a senescent-cell burden is the systemic "stress signal" raising WASF3, senolytics would reduce the upstream driver, not just the downstream effector. Pilot: in the WASF3 mouse, senolytic clearance (D+Q, or navitoclax) before stress → measure brain WASF3 cascade attenuation.
- **Evidence link:** @Syed2026WASF3Brain (the cascade to attenuate); senescence content in paper; "no literature — novel" for the senolytic→WASF3 link.
- **Certainty:** 0.07 (two speculative legs in series)
- **Falsifiable prediction:** Senolytic treatment in the mouse model lowers brain WASF3/p38 activation and preserves ATPIF1 under stress. Null: senescence cleared, WASF3 unchanged — the stress signal is not senescence-derived.
- **Consequence:** Senolytics are already in early human trials for age diseases; this supplies the mechanistic rationale for ME/CFS, the population that volunteers for these trials most eagerly.
- `origin: brainstorm`

## 4. Supplement / nutraceutical ideas (mechanistic tether mandatory; most fail it)

### 4.1 Ubiquinol (reduced CoQ10) + creatine, with a specific Complex IV/supercomplex rationale
- **Mechanistic rationale:** The WASF3 defect is CIII2+IV supercomplex disruption and ↓MTCO1. Ubiquinone at the Q-cycle gates electron flow into the supercomplex, and CoQ10 deficiency is a documented cause of low-complex-activity states; ubiquinol is the measured deficiency form; creatine phosphate buffers the ATP/ADP ratio that ATPIF1 senses (ATPIF1 inhibition is ADP-relief: it is a low-energy brake — creatine moves exactly that variable). Honest assessment: neither is *specific* to WASF3 — this is cofactor coverage for the measured lesion, standard ME/CFS practice with a mechanism label attached, effect expected small.
- **Evidence link:** @Syed2026WASF3Brain (the lesion); CoQ10- deficiency literature outside current bib (integration must add: e.g., Quinone complex deficiency reviews).
- **Certainty:** 0.15 (safe, cheap, mechanism-tethered; ME/CFS trial evidence for CoQ10 is weak-positive at best)
- **Falsifiable prediction:** WASF3 mouse brain CoQ10/CoQ10-redox-ratio content is normal → predicts supplements cannot touch the lesion. Subgroup corollary: ME/CFS patients with low plasma ubiquinol show larger response.
- **Consequence:** Cheap and safe enough that a patient can A/B it with blood levels in weeks — most patients will get a personal answer about CoQ10, not a population claim.
- `origin: brainstorm`

### 4.2 DHA/phosphatidylcholine for the VLC-lysophospholipid and cardiolipin axis
- **Mechanistic rationale:** The WASF3 metabolome's VLC-LPC 24:0 signal (peroxisomal phospholipid remodeling) and Complex IV supercomplex stability both converge on membrane lipid composition — cardiolipin binds Complex IV and supercomplexes, and its remodeling (de-lignoceroylation → maturation) is enzymatically dependent on acyl-chain supply and phospholipid precursors. DHA/PC supplementation is mechanistically tied to lipid remodeling, with a real caveat: lysoPC species can *increase* lipid peroxidation burden and ME/CFS has oxidative-stress findings. Honest tether: exists, weak, bidirectional risk.
- **Evidence link:** @Syed2026WASF3Brain (VLC-LPC 24:0); cardiolipin/Complex IV literature outside current bib.
- **Certainty:** 0.08
- **Falsifiable prediction:** WASF3 mouse brain cardiolipin content/acyl composition (targeted lipidomics) is altered, and DHA-PC supplementation normalizes supercomplex assembly in the model. If cardiolipin is normal in the model, drop this idea.
- **Consequence:** Patients taking high-dose fish oil for "inflammation" have no mechanistic reason to take it for this lesion, and for the VLC-lysoPC finding, extra PUFA-lipids carry peroxidation risk.
- `origin: brainstorm`

### 4.3 Peroxisome-support candidate: docosanol-class and α-oxidation cofactor logic (honest low value)
- **Mechanistic rationale:** The VLC-LPC signal implies peroxisomal α-oxidation handling (branched-chain VLCFA chain shortening). Real cofactor dependencies: FAD, oxygen, PEX-gene machinery — none supplement-responsive in a demonstrated way. Honest assessment: there is no nutraceutical that measurably drives peroxisomal α-oxidation in humans. This idea is listed to document the tether test and its failure.
- **Evidence link:** @Syed2026WASF3Brain (signal); "no literature — novel" for supplementation.
- **Certainty:** 0.04 (near-placeholder; honest answer: none)
- **Falsifiable prediction:** Phytanic/pristanic acid panels (peroxisomal function markers) are normal in ME/CFS plasma → peroxisome axis is not measurably engaged in patients, supplement idea closed.
- **Consequence:** none — basic observation. (Documented so the chapter does not imply a supplement exists.)
- `origin: brainstorm`

### 4.4 GABAergic-tone supplement caution (theanine-class GABA-A modulators): a contraindication hypothesis
- **Mechanistic rationale:** If the ME/CFS hypometabolic brain carries elevated tonic GABAergic tone (the IAA hypothesis, @Nakatomi2014neuroinflammation), then the most-used "calm" supplements in ME/CFS self-management (L-theanine, low-dose GABA, high-dose taurine, valerian) are GABA-A-direction agents in a brain that may not need more inhibition. Mechanistically tethered to section 1.5. Predicts cognitive flattening in a subset.
- **Evidence link:** @Nakatomi2014neuroinflammation (contested IAA leg); "no literature — novel" for the supplement-direction claim.
- **Certainty:** 0.06 (speculative caution, flagged precisely because patients currently take these)
- **Falsifiable prediction:** ME/CFS subjects on chronic GABAergic supplements show worse digit-vigilance scores, dose-dependently; a 6-week washout improves processing speed in that subgroup.
- **Consequence:** Some patients' brain fog may be partly self-medicated; a two-month pause of "calming" supplements is a zero-cost, zero-risk experiment every patient can run.
- `origin: brainstorm`

## 5. Non-pharmacological interventions (no exercise-as-good, no graded-exercise framing)

### 5.1 Energy-conservation as a mechanism-matched therapy for the hypometabolic state
- **Mechanistic rationale:** The WASF3 brain is hypometabolic by construction — ↓OCR, gated glycolysis, reduced β-oxidation — with preserved function under low demand, deficit under cued-learning demand. A brain in that state has a fixed, lowered ATP budget. The non-pharmacological corollary is not "exercise is good" (contraindicated: rodent wheel running reverses WASF3 in rodents, and no safe human translation exists for ME/CFS) but *budget management*: pacing as the direct physiological response to a lowered metabolic ceiling, matching the adaptive-hypometabolism framing (@Hrvatin2020torpor) and the paper's conservation model (spec:astrocyte-brain-energy-conservation). The novel contribution is that the WASF3 model gives the conservation recommendation a named molecular substrate and a *ceiling* to titrate against — demand exceeding ceiling costs cognition (the fear-conditioning deficit is the mouse version of post-exertional cognitive crash).
- **Evidence link:** @Hrvatin2020torpor; @Syed2026WASF3Brain (demand-dependent cognitive failure); ch09 sec-07.
- **Certainty:** 0.30
- **Falsifiable prediction:** ME/CFS subjects whose cognitive-load pacing tracks a metabolic ceiling (measured by symptom-contingent cognitive failures after load) show less brain-fog progression than equal-severity subjects with unmanaged cognitive load, independent of physical activity.
- **Consequence:** Turns pacing from a coping suggestion into a stated mechanism: managing demand against a measured metabolic ceiling, with cognitive load (not just physical) counted in the budget.
- `origin: brainstorm`

### 5.2 Cognitive-load quantification as a measurable variable (the missing vital sign)
- **Mechanistic rationale:** Pacing protocols count steps, chores, and heart rate. None count cognitive load, yet the WASF3 model's behavioral phenotype is a *learning-demand* deficit (cued fear conditioning), and brain energy consumption concentrates in synaptic/cognitive work. A pacing tool that quantifies cognitive load (n-back minutes, decision density, sensory load) as a metabolic expenditure axis, tracked alongside crash events, operationalizes the WASF3 phenotype: demand-dependent cognition failure. This is a physiological rationale (brain ATP accounting, the paper's conservation budget) that does not reduce to "exercise is good."
- **Evidence link:** @Syed2026WASF3Brain (learning-demand phenotype); "no literature — novel" for cognitive-load pacing instrumentation.
- **Certainty:** 0.22
- **Falsifiable prediction:** ME/CFS crash and brain-fog episodes are predicted by cognitive-load history (last 24-72 h) with effect sizes comparable to physical-load history — and in a subset, cognitive load predicts crashes that physical pacing alone would not have predicted.
- **Consequence:** Patients who crash from thinking, reading, screens, and conversations (the "cognitive crash") get a validated, trackable budget axis, and pacing apps get a feature nobody has built.
- `origin: brainstorm`

### 5.3 Non-exercise metabolic state shifters (heat/cold/thermal physiology — flagged weak)
- **Mechanistic rationale:** Rodent wheel running is the source's only reversal intervention and is off the table for ME/CFS (graded-exercise harms, @WiltenburgEtAl2023 fatigue-reversal evidence, and the crash physiology). The transferable variable from wheel running is not "movement" — it is the systemic metabolic shift it produces (lactate-mediated signaling, myokine tone, BDNF-p38 interplay, improved MAM geometry in rodent liver/muscle). Candidate non-exercise shifters with a physiological tether: thermal induction (heat therapy raises HSP70/HSF1 axis, which intersects the stress-responsive WASF3/p38 system; cold activates peroxisome-adjacent fatty-acid oxidation signaling). Honest tether: these act on stress-protein arms adjacent to WASF3, not on WASF3; effect prediction is small, and heat intolerance is common in ME/CFS — self-flagged.
- **Evidence link:** "no literature — novel" for ME/CFS; heat-shock/HSF1 literature outside current bib.
- **Certainty:** 0.05
- **Falsifiable prediction:** In the WASF3 mouse, repeated passive heat exposure (cage heating, forced exercise-free) lowers brain WASF3/p38 tone. Null outcome is plausible and cheap to obtain.
- **Consequence:** If null, patients get a mechanism-informed reason to stop paying for infrared saunas; if positive, a movement-free lever.
- `origin: brainstorm`

## 6. Combinations + access

### 6.1 The multi-component access probe (a diagnostic + monitoring package)
- **Mechanistic rationale:** The pieces needed to operationalize this hypothesis stack: serum ATPIF1 (ELISA, commercial-grade? needs assay development), phospho-p38 in PBMCs (flow), MAM contact density (fibroblast biopsy + EM), WASF3 in muscle (quad biopsy, western — Fukuda protocol exists), brain FDG-PET + ASL-MRI (existing radiology), metabolite panel (F-1,6-BP, VLC-lysoPC, targeted assay). No single clinic has all; the combination *is* the unit — a "brain energy panel" research protocol, not a clinic order. Access logic: stage it — Tier 1 (blood: ATPIF1 + metabolites) for cohort studies at any biobank; Tier 2 (fibroblast MAM) for research centers; Tier 3 (PET+ASL co-scan) for the discriminator study (§2.5).
- **Evidence link:** @Hoel2026proteome; @wang2023wasf3; @Syed2026WASF3Brain.
- **Certainty:** 0.18
- **Falsifiable prediction:** The staged panel classifies a subset of ME/CFS as "WASF3-axis positive" (high muscle WASF3 + low serum ATPIF1 + low F-1,6-BP) with a reproducible, cross-lab-concordant signature. Failure mode: components measure noise, no cluster emerges.
- **Consequence:** A patient who wants answers today has a defined, staged list of tests to ask a research clinic for — and researchers get a shared panel definition instead of 14 labs choosing 14 panels.
- `origin: brainstorm`

### 6.2 Severity-stratified access to the near-term actionable pieces
- **Mechanistic rationale:** The ideas differ in severity-accessibility: the pacing/cognitive-load interventions (5.1, 5.2) are usable at severe levels (no metabolic cost); blood-based ATPIF1/metabolite sampling is usable at moderate-severe (min-draw volume, mobile labs); PET/ASL, fibroblast biopsy, and muscle biopsy require moderate/mild mobility, and upright tolerance (positioning protocols needed — the orthostatic intolerance that degrades ASL quality is itself a measurement confounder, @VanCampenEtAl2020). The panel must specify a severity-accessibility map at publication, not just a method list.
- **Evidence link:** @VanCampenEtAl2020 (upright measurement confound); paper's severity stratification conventions.
- **Certainty:** 0.25
- **Falsifiable prediction:** (Operational claim, not a mechanism: the map exists.) Testable form: each published test reports a minimum-severity level below which it cannot be administered.
- **Consequence:** Severe and very-severe patients, who are excluded from 90% of ME/CFS research, get named routes into this research that they can actually complete.
- `origin: brainstorm`

### 6.3 A cheap ATPIF1 self-monitoring test — conditional existence
- **Mechanistic rationale:** If §2.4 shows serum ATPIF1 is state-linked, a dried-blood-spot ATPIF1 assay (DBS ELISA, home-collectible, the technology exists for several proteins) becomes the first patient-run molecular monitor of cognitive state, with the same structure as home CRP monitoring. Conditional on: ATPIF1 measurable in DBS at physiologic range; within-subject variance > assay noise. State-linked is the hard gate.
- **Evidence link:** @Hoel2026proteome; @EsparzaMolto2021ATPIF1.
- **Certainty:** 0.10 (conditional chain: 0.25 × P(state-linked) × P(DBS-able) ≈ 0.10)
- **Falsifiable prediction:** DBS ATPIF1 measurements match serum values within 15% in paired samples. Assay failure is the most likely null.
- **Consequence:** If it works, patients measure their own brain-energy biochemistry weekly at home, at pharmacy price — the first of its kind in ME/CFS.
- `origin: brainstorm`

## 7. Math model extensions (DAG / ODE / EPC)

### 7.1 WASF3 as a DAG node linking ER stress → OXPHOS → cognition
- **Mechanistic rationale:** Add node W (WASF3), with edges: ER-stress/UPR → W (stress-inducibility); W → SC (supercomplex/Complex IV activity, negative); W → p38 → IEX1 → A (ATPIF1, negative); A → Cog (learning-associated cognition, positive per @EsparzaMolto2021ATPIF1); SC → ATP → Cog (positive). Existing paper nodes it must couple to: HIF1α (muscle cascade, ch25), cytochrome-c node, neuroinflammation nodes. Quantifiable prediction: in the coupled model, stress-induced cognitive failure (Cog deficit at fixed SC) requires the A-degradation path — knocking A's edge to zero abolishes modeled cognitive deficit under stress. That is a model-internal prediction testable in the mouse (cued fear-conditioning under WASF3 + ATPIF1 knockout).
- **Evidence link:** @Syed2026WASF3Brain; @EsparzaMolto2021ATPIF1.
- **Certainty:** 0.25 (nodes map to measured entities; the edges are the mouse paper's own stated causal claims)
- **Falsifiable prediction:** Model runs on published parameter ranges predict the observed fear-conditioning deficit within the published effect-size band; the KO epistasis prediction above.
- **Consequence:** Gives clinicians and drug developers a diagram naming the exact molecular path from stress to cognitive crash in ME/CFS, with a predicted drug target at the narrowest point.
- `origin: brainstorm`

### 7.2 ODE coupling: WASF3 dynamics ↔ the paper's CBF/hypoperfusion dynamics (the delivery-vs-production model)
- **Mechanistic rationale:** Extend a brain-energy compartment ODE with a production term P(t) (mitochondrial capacity, degraded by WASF3 dynamics W(t), restored slowly) and a delivery term F(t) (CBF, from the existing hypoperfusion model, @VanCampenEtAl2020). Cognition C(t) integrates min(F, P)-style supply against demand D(t) (activity/pacing, §5.2). Quantifiable predictions: (i) crash event = D exceeding max supply; (ii) postural symptom severity = F-driven subset; (iii) cognitive-crash-after-mental-work = supply-coupled with D in cognitive units; (iv) recovery hysteresis (P(t) recovers slower than F(t)), which predicts the asymmetry where symptoms worsen faster than they improve. Parameters estimable from §2.5 data alone.
- **Evidence link:** @Syed2026WASF3Brain; @VanCampenEtAl2020; @Hrvatin2020torpor.
- **Certainty:** 0.18 (structure defensible; all WASF3 parameters human-unknown — structural honesty flag mandatory: W(t) in humans is unparameterized, carry with literature-anchored priors only, per model-auditor discipline)
- **Falsifiable prediction:** Symptom time-course data from ME/CFS activity/symptom diaries fit the F-vs-P dual-supply model better than a single-supply model (model comparison on real diary data; diary data exists in patient communities).
- **Consequence:** A diary-fitting model could tell a patient which kind of supply problem they have (flow vs production) from weeks of self-tracking — the §2.5 discriminator, run at home.
- `origin: brainstorm`

### 7.3 MAM integrity as a coupling parameter (not a state variable): MAM as the multiplier on calcium → mitochondrial activation
- **Mechanistic rationale:** MAM integrity is geometric — best modeled as a coupling coefficient κ multiplying Ca2+ transfer from ER to mitochondria (the MAM's defining function), not as a quantity with its own dynamics. κ ∈ (0,1] scales both the Ca2+ activation of TCA dehydrogenases (mild coupling → normal) and the Ca2+-overload/fission/ATP-depletion branch (over-coupling, MAM-adjacent pathology). Existing paper calcium content (ch08) gains κ as the missing parameter explaining why calcium findings are inconsistent — coupling, not concentration. Quantifiable prediction: κ reduction (MAM loss) shifts Ca2+ effects from pro-oxidative to ATP-depleting at fixed ER-Ca stores; measurable as bioenergetic flux shift in fibroblasts with quantified contact density.
- **Evidence link:** "no literature — novel" for the κ formalization in ME/CFS; MAM Ca2+ biology citations from MAM literature at integration.
- **Certainty:** 0.12
- **Falsifiable prediction:** Contact density (EM) × Ca2+-stimulated respiration (fibroblast, measured) show the κ-predicted monotonic relationship across a single cell panel spanning measured κ values.
- **Consequence:** Resolves why calcium findings in ME/CFS point in different directions: the model predicts the same calcium signal has opposite energy effects depending on contact-site geometry.
- `origin: brainstorm`

### 7.4 EPC addition: the exertion → brain-cognitive-crash event chain
- **Mechanistic rationale:** Add an EPC chain: event: exertion → (muscle WASF3/p38 tone↑, signal carriers per §2.6) → brain p38 tone↑ → IEX1↑ → ATPIF1 degradation → synaptic metabolic inflexibility → event: cognitive crash (brain fog worsening). Temporal annotation from the mouse data is absent (only "stress" time-scales exist) → annotate as un-anchored, 24-72 h window inferred from crash phenomenology, branching probability estimated from patient diary data (cognitive crash after exertion = branch with probability p; physical crash = branch q). First EPC in the paper with a cognitive outcome node.
- **Evidence link:** @wang2023wasf3 + @Syed2026WASF3Brain (chain endpoints); "no literature — novel" for the EPC construction.
- **Certainty:** 0.15
- **Falsifiable prediction:** Diary data: p (cognitive-crash branch after exertion) > 0 in subjects with no physical crash history (pure cognitive crashes exist). If cognitive crashes never occur after exertion in diaries, the chain's brain endpoint has no human behavioral signature.
- **Consequence:** Produces a testable, time-stamped explanation of "crashes that hit cognition" — a symptom pattern patients report constantly and the literature almost never measures.
- `origin: brainstorm`

### 7.5 Certainty propagation: the ceiling term
- **Mechanistic rationale:** Every WASF3→brain edge enters the formal models with human-certainty 0.35-0.40; per propagation rules, any model prediction downstream of a WASF3-brain node inherits the ceiling: model outputs touching brain fog are labeled evidence-limited. The contribution is a formal, auditable propagation chain (muscle finding 0.55 → brain mechanism 0.40 → cognition model 0.35 → treatment prediction 0.15-0.20) so downstream users (patients reading "take p38 inhibitor" summaries) inherit the ceiling automatically. Quantifiable: model prediction variance is reported as a band derived from ceiling propagation, not a point.
- **Evidence link:** paper's propagation conventions; @Syed2026WASF3Brain (source of ceilings).
- **Certainty:** 0.40 (the ceiling itself is a documentation claim — high by definition)
- **Falsifiable prediction:** (Not a mechanism test; an audit invariant: no WASF3-brain downstream claim in the model exceeds 0.40.)
- **Consequence:** Stops "WASF3 causes your brain fog" from being quoted as settled science in patient summaries.
- `origin: brainstorm`

## 8. Cross-disease bridges

### 8.1 Neurodegeneration: the MAM pharmacology transfer (Alzheimer prodromal, ALS)
- **Mechanistic rationale:** MAM loss is documented in AD (VAPB–PTPIP51 alterations, PRX-12835 prodromal-AD trial), ALS (VAPB mutations, treprostinil), and frontotemporal dementia (GRP2–VAPB axis). The paper's MAM-WASF3 claim and the ATPIF1 cognition claim both have a literature home in neurodegeneration. Testable ME/CFS prediction: ME/CFS brain-tissue signatures should show the MAM-protein profile changes (VAPB, PTPIP51, GRIP1, ceramide-PA axis) *without* amyloid/tau — a "MAMopathy without proteinopathy" signature. Predicts a molecular-neurology assay group can score MAM-protein profiles on ME/CFS post-mortem tissue as a first study.
- **Evidence link:** @Syed2026WASF3Brain; AD/ALS MAM literature outside current bib (integration: PRX-12835 trial papers, VAPB papers); @EsparzaMolto2021ATPIF1.
- **Certainty:** 0.18
- **Falsifiable prediction:** ME/CFS post-mortem cortex shows MAM-protein complex shifts (PL/split-GFP readout) without Aβ/tau pathology; AD cortex shows MAM shifts *with* proteinopathy. If ME/CFS tissue has normal MAM proteins, the AD-MAM bridge does not transfer.
- **Consequence:** A test developed for Alzheimer's tissue could be run on ME/CFS tissue within a year, at existing neurology labs, to test the brain hypothesis this paper has no other way to test.
- `origin: brainstorm`

### 8.2 Ischemia/reperfusion: ATPIF1 is the known rescue protein — the direction ME/CFS needs reversed
- **Mechanistic rationale:** In ischemia-reperfusion, the documented intervention is *inhibiting* ATPIF1 to preserve ATP during reperfusion (the well-known ATPIF1-inhibitor peptide/protein programs, e.g., the ISx/beta-IVD-line preclinical work). The ME/CFS-relevant inversion: ischemia literature says ATPIF1's pathological direction is *overactivity* during ATP depletion (ATP synthase runs in reverse, wasting ATP). The ME/CFS WASF3 story says ATPIF1 is *lost* under chronic stress. Testable prediction: ME/CFS has neither the ischemia pattern nor the cancer pattern — it is the third population, ATPIF1-low, and its ATP crisis (if real) is a brake-loss, not a brake-excess. Assay: ATPIF1 protein content across ME/CFS, AD, cancer, cardiac surgical tissue — the four-quadrant comparison nobody has done.
- **Evidence link:** @Hoel2026proteome (low ATPIF1 in ME/CFS); @EsparzaMolto2021ATPIF1; ischemia ATPIF1 literature outside current bib.
- **Certainty:** 0.20
- **Falsifiable prediction:** Tissue ATPIF1 content: ME/CFS-brain low / cancer high / post-ischemic high, verified in a single lab running one assay on four tissue sets. If ME/CFS brain ATPIF1 is normal, @Hoel2026proteome serum finding is peripheral-only and loses its brain inference.
- **Consequence:** Decides which of three disease literatures' ATPIF1 assumptions applies to ME/CFS — the difference between "block this protein" and "protect this protein," which points two opposite drug programs at the same disease.
- `origin: brainstorm`

### 8.3 Torpor/hibernation: the regulated-hypometabolism comparison (the state WASF3 mimics)
- **Mechanistic rationale:** @Hrvatin2020torpor (astrocytic GLT1 → hypometabolic, torpor-like state in response to acute inflammation, mice) and the WASF3 hypometabolic state (chronic, stress-induced, mice) are two independent mouse observations of regulated brain hypometabolism. The hibernation literature supplies the comparison set: natural hypometabolic states run with ↓glucose utilization + ↑fat-derived fuel handling; the WASF3 metabolome shows ↓F-1,6-BP (glucose gate shut) + ↓β-oxidation — i.e., fuel flexibility is *lost*, not switched. Testable prediction: a head-to-head metabolomic comparison of torpor vs WASF3 states distinguishes "regulated fuel switch" (torpor/hibernation, reversible, protective) from "fuel rigidity" (WASF3, maladaptive). ME/CFS-relevant: predicts ME/CFS brain shows rigidity signatures (inability to upshift fuels), not torpor signatures, via FDG-PET + ketogenic-diet probe studies.
- **Evidence link:** @Hrvatin2020torpor; @Syed2026WASF3Brain; hibernation metabolomics literature outside current bib.
- **Certainty:** 0.15
- **Falsifiable prediction:** A controlled pilot (n≈10 ME/CFS, ketogenic-diet challenge, FDG-PET): if ME/CFS brains cannot switch to ketone utilization (rigid), the WASF3/torpor-hybrid model fits; if they switch normally, fuel rigidity is not present and the hypometabolic framing weakens.
- **Consequence:** Tells patients right now, cheaply and testably, whether ketogenic diets can move brain fog, by naming the exact mechanism the diet must engage.
- `origin: brainstorm`

### 8.4 Cancer metabolic reprogramming (Warburg / reverse Warburg): the WASF3 origin tissue
- **Mechanistic rationale:** WASF3's established identity is an actin-cytoskeleton/cancer-invasion protein (the paper's subsec-01 context and Wang 2023 cite the cancer line). Its mitochondrial role is discovered in a brain-stress model — meaning ME/CFS borrows a protein whose home literature is cancer metabolism (Warburg: oxidative-to-glycolytic switch, the same direction the WASF3 brain shows). The transferable, testable item: cancer literature has characterized WASF3's *regulation* (HIF-1α-driven hypoxia induction, per the paper's existing HIF-1α→WASF3 cascade). ME/CFS prediction: WASF3 in ME/CFS tissue should show hypoxia-axis co-activation (HIF-1α targets, BNIP3, PDK1) in the same biopsies. If present, hypoxia (from perfusion defects, @VanCampenEtAl2020) is the systemic trigger uniting the perfusion and WASF3 hypotheses in the same tissue.
- **Evidence link:** @wang2023wasf3; paper's existing HIF-1α→WASF3 cascade (ch25 sec-02 subsec-01); "no literature — novel" for the co-activation study in ME/CFS tissue.
- **Certainty:** 0.22 (one leg, the HIF-1α→WASF3 axis, is already paper-integrated)
- **Falsifiable prediction:** ME/CFS muscle biopsies: WASF3 protein correlates with hypoxia-signature markers (HIF-1α, PDK1, BNIP3) within-subject; hypoxia culture raises WASF3 in myotubes from ME/CFS donors. If no correlation, WASF3 elevation is not hypoxia-driven and the perfusion bridge closes.
- **Consequence:** If the correlation exists, restoring blood flow (the POTS/hypoperfusion treatment lane) becomes a mechanism-matched WASF3 treatment — two disconnected ME/CFS treatment conversations merge.
- `origin: brainstorm`

### 8.5 Primary mitochondrial disease: the Complex IV lesion as a measurable human phenotype
- **Mechanistic rationale:** Primary mitochondrial disease (mtDNA mutations, COX assembly factors: COX10/COX17, SURF1, cytochrome-c — the cytochrome-c thread already in ch25) supplies the human-proven clinical infrastructure for exactly the lesion WASF3 produces: isolated Complex IV deficiency with MTCO1 staining and COX/SDH histochemistry, muscle single-fiber COX staining, and respiratory-chain enzyme spectrophotometry — all standardized human assays at existing mito centers. The bridge: run ME/CFS muscle biopsies through the primary-mito-disease assay pipeline (single-fiber COX/SDH mosaicity, complex IV activity, supercomplex blue-native gels) and look for the WASF3 pattern (focal COX-deficient fibers with normal mtDNA). A mosaic focal pattern is the discriminator between WASF3-mediated assembly disruption (focal, adult-onset, normal mtDNA) and mtDNA disease (mtDNA deletion pattern).
- **Evidence link:** "no literature — novel" for running the mito-disease pipeline on ME/CFS biopsies; @Syed2026WASF3Brain (pattern to look for); @wang2023wasf3 (tissue source); paper's cytochrome-c section.
- **Certainty:** 0.25
- **Falsifiable prediction:** ME/CFS quad biopsies show focal COX-deficient fibers with mosaic pattern at rates above age-matched controls, with intact mtDNA — the "acquired Complex IV assembly defect" signature. Uniformly normal histochemistry argues WASF3's Complex IV effect is not at the tissue-visible level in humans.
- **Consequence:** ME/CFS patients get access to a diagnostic pathway and a lab network that already exists for mitochondrial disease, using biopsies insurance will cover — the only brain-adjacent assay in this whole brainstorm a patient can do this year.
- `origin: brainstorm`

## 9. Diagnostic / biomarker ideas

### 9.1 Serum ATPIF1 as a ME/CFS biomarker: prognostic vs predictive (neither shown; discovery-only)
- **Mechanistic rationale:** @Hoel2026proteome (n=26 plasma proteome, discovery-only, p-valued, unvalidated) found serum ATPIF1 lower in ME/CFS. Biomarker status rules: NOT validated, NOT prognostic (no longitudinal outcome data), NOT predictive (no treatment-interaction data). Its only current status is a discovery finding with a mechanistic story attached (the most interesting thing about it: the direction matches @EsparzaMolto2021ATPIF1's cognition requirement — it is a hypothesis-generating anomaly, not a biomarker). The required development path: sandwich ELISA → n≥200 case-control with severity covariates (diagnostic performance: AUC, effect size) → longitudinal arm (prognostic test: does baseline ATPIF1 predict 2-yr trajectory) → intervention-interaction arm (predictive test: does baseline ATPIF1 modify response to a p38/cognition intervention).
- **Evidence link:** @Hoel2026proteome; @EsparzaMolto2021ATPIF1; @Syed2026WASF3Brain.
- **Certainty:** 0.15 (discovery stage; honest)
- **Falsifiable prediction:** Case-control ELISA: ATPIF1 separates ME/CFS from controls at AUC ≥ 0.7, severity-correlated. Expect modest effect; a null here closes the peripheral story.
- **Consequence:** Today, none (it is a lab finding). If validated, the ME/CFS field gets its first cognition-linked blood marker — the kind of test every future brain-fog trial needs to stratify patients.
- `origin: brainstorm`

### 9.2 MAM marker panel (proximity + proteomic + EM scoring) as a cell-based diagnostic
- **Mechanistic rationale:** Composite panel: (1) VAPB–PTPIP51 (or the paper's mouse-equivalent, WASF3–ATAD3) proximity ligation in fibroblasts; (2) MAM-fraction proteomic score (ATAD3, WASF3, DRP1, MFN2, IP3R3, VAPB — six-target panel); (3) EM contact-site density with standardized scoring. Panel logic: MAM readouts are geometry measurements — they are reproducible across labs with published MAM-methodology standards (the MAM-field methods papers). ME/CFS-specific novelty is the *panel* plus the fibroblast (not brain) source.
- **Evidence link:** "no literature — novel" for ME/CFS; MAM methods literature outside current bib; @Teng2016ATAD3A (WASF3–ATAD3 target pair).
- **Certainty:** 0.12
- **Falsifiable prediction:** Panel separates ME/CFS from controls with cross-lab concordance (each component validated independently in ≥1 replication lab). High failure mode: fibroblast MAM does not mirror brain MAM — the panel needs that mirror validated first in the mouse (brain vs fibroblast WASF3/MAM concordance).
- **Consequence:** A skin biopsy and a lab assay, repeatable for monitoring, giving ME/CFS the objective structural readout the field lacks.
- `origin: brainstorm`

### 9.3 Metabolomic signature F-1,6-BP↓ + VLC-lysoPC 24:0↑ as a candidate ME/CFS plasma signature
- **Mechanistic rationale:** The WASF3 brain metabolome's two most striking moves (F-1,6-BP 0.68×; 1-lignoceroyl-GPC 24:0 ↑) are both plasma-measurable (targeted glycolytic-intermediate panels and targeted lysoPLC panels exist as CLIA-validated assays). Design: targeted plasma panel (n≥100 ME/CFS, severity-stratified, n≥100 controls, matched for sex/diurnal/fasting — the glycolytic intermediates are highly diet- and time-sensitive, which is the assay's main failure mode, pre-analytical discipline mandatory per the paper's biomarker rules). The signature's ME/CFS value is as a surrogate of brain glycolytic gating — the plasma-to-brain inference (plasma F-1,6-BP tracks brain PFK-1 flux) is asserted by nothing, so the design includes the mouse brain↔plasma concordance arm.
- **Evidence link:** @Syed2026WASF3Brain.
- **Certainty:** 0.10 (the plasma→brain inference is the weak link; honest)
- **Falsifiable prediction:** In the mouse, brain F-1,6-BP and plasma F-1,6-BP correlate across WASF3-overexpressing/wt states (validates the surrogate). Then, in humans, ME/CFS plasma shows the 2-metabolite signature. Both arms required; first arm failure kills the biomarker before it is proposed.
- **Consequence:** If it survives, a single blood tube scores "how switched-down the brain's glucose handling is" — the paper's hypometabolism discussion gains its first peripheral number.
- `origin: brainstorm`

### 9.4 The brain scan that stratifies who benefits: FDG-PET hypometabolism as a treatment-stratification tool
- **Mechanistic rationale:** The paper's hypometabolism literature (FDG-PET findings in ME/CFS/chronic fatigue, the torpor framing @Hrvatin2020torpor) supports a stratification concept: patients with demonstrable cerebral hypometabolism form the target population for metabolic-direction interventions (pacing, §5.1-5.2; metabolic drugs, §3.1; ketogenic probe, §8.3), while patients with normal FDG uptake form the group where the hypometabolic hypotheses cannot apply, and flow/sympathetic direction (perfusion, orthostatic management) is the plausible lane. Testable as a trial design: enroll by scan stratum, randomize within stratum — the first ME/CFS treatment trial structure that uses a mechanism-matched enrichment, in a field notorious for trials that enrich on nothing.
- **Evidence link:** @Hrvatin2020torpor; paper's hypometabolism content (ch07 sec-27: @oq:brain-hypometabolism-primary-vs-secondary, spec:astrocyte-brain-energy-conservation); @Syed2026WASF3Brain (the hypometabolism-mechanism side of the enrichment logic).
- **Certainty:** 0.18
- **Falsifiable prediction:** Hypometabolic-stratum patients show a larger treatment response to metabolic-direction interventions than normal-metabolism stratum patients in a small randomized-stratified pilot. Zero difference → stratification has no value, the hypometabolic subgroups are noise.
- **Consequence:** ME/CFS trial failures have partly come from running one-size trials on a mixed population; this gives trial designers a scan-based way to test a treatment on the patients it can work in — and gives scan-positive patients a defined treatment lane to seek.
- `origin: brainstorm`

## 10. Reasons this mechanism may NOT be relevant to ME/CFS (mandatory)

### 10.1 The hypometabolic state may be an overexpression artifact
- **Mechanistic rationale:** The core evidence is a WASF3 *overexpression* construct (transgenic), where supraphysiologic protein is forced into tissues where its normal level is low (WASF3's basal expression is muscle/skeletal, its cancer role is invadopodia-related). Overexpressed proteins generate phenotypes at MAM, Complex IV, and p38 that endogenous WASF3 regulation never reaches. The mouse paper's own KO data is consistent with the low-end of this worry: WASF3 KO has no spontaneous phenotype — the protein's *basal* importance in brain is nil; the phenotype appears only under stress/overexpression.
- **Evidence link:** @Syed2026WASF3Brain (construct design, KO phenotype absence).
- **Certainty of the worry:** 0.40 (the worry is stronger than the claim)
- **Disproof test:** Measure endogenous brain WASF3 protein in ME/CFS at the level the mouse overexpresses; if human brain WASF3 rises only 1.2× where the model uses 8-10×, the mechanism's quantitative plausibility collapses.
- **Consequence:** The mouse result may be about a laboratory protein, not about human ME/CFS — patients reading "WASF3 is the brain mechanism" may be reading a lab artifact.
- `origin: brainstorm`

### 10.2 MAM localization may be a stress bystander
- **Mechanistic rationale:** WASF3 reaches the MAM in an ATAD3-positive fraction. Stress-inducible cytosolic proteins partition into fractionated MAM preps at variable efficiency; MAM "localization" can reflect protein abundance in a high-abundance membrane compartment, fractionation stickiness, and co-sedimentation — not regulated function. @Teng2016ATAD3A (ATAD3A–WASF3 binding, from a mitochondrial fission paper) supports binding, not an ME/CFS-relevant function. The MAM story may be: a stress protein accumulates near mitochondria because that is where stress proteins go.
- **Evidence link:** @Syed2026WASF3Brain; @Teng2016ATAD3A.
- **Certainty of the worry:** 0.30
- **Disproof test:** Demonstrate *regulated* MAM behavior — WASF3's MAM occupancy changes with a physiologic stimulus independent of total WASF3 abundance (stimulus without overexpression, endogenous protein, quantified), and MAM occupancy correlates with Complex IV state in endogenous systems. Static co-sedimentation cannot exclude bystander status.
- **Consequence:** The MAM framing — the newest and most quotable part of this integration — may rest on a fractionation detail.
- `origin: brainstorm`

### 10.3 Naviaux-likeness may be superficial
- **Mechanistic rationale:** "Resembles the Naviaux 2016 hypometabolic state" is a qualitative comparison in a discussion section: ↓OCR + glycolytic shift exists in the WASF3 data; the full Naviaux signature (16-component CSF/plasma network with specific TCA and antioxidant components, the ↑lactate + ↑pyruvate + ↑specific TCA intermediates) is not measured in the WASF3 paper's dataset at all. "Hypometabolic" is a broad adjective; half-a-dozen cellular states qualify. The comparison borrows Naviaux's authority without sharing his measurements.
- **Evidence link:** @Naviaux2016metabolic; @Syed2026WASF3Brain.
- **Certainty of the worry:** 0.35
- **Disproof test:** §1.7's head-to-head overlay (quantitative signature concordance). Superficial-likeness is the default hypothesis until the concordance is run.
- **Consequence:** The two most cited "metabolic ME/CFS" frameworks may be being merged by an author's adjective, not by data — a merge patients and clinicians will inherit for years.
- `origin: brainstorm`

### 10.4 WASF3's established role is actin/cancer — the mitochondrial role may be context-specific
- **Mechanistic rationale:** WASF3/WASL-family literature is dominated by actin polymerization, invadopodia, Src/HGH signaling, and cancer invasion, with the paper's own HIF-1α→WASF3→supercomplex cascade built on that literature's muscle-side extension (the Wang 2023 finding). The mitochondrial/MAM role is published by one group in one model organism. Proteins with a dominant primary function (actin branching) do not typically have a second, equally dominant primary function (mitochondrial regulation) discovered in a single lab; more often, second roles are tissue-state-specific, overexpression-dependent, or adaptor-permissive.
- **Evidence link:** @wang2023wasf3 (the actin-lineage protein in muscle); @Syed2026WASF3Brain (single-lab mitochondrial claim).
- **Certainty of the worry:** 0.30
- **Disproof test:** Independent lab reproduces the mitochondrial/WASF3 interaction in a non-transgenic system (endogenous WASF3 knockdown raising Complex IV activity in a non-brain cell, published independently).
- **Consequence:** The brain mechanism may belong to WASF3's cancer biography — an actin protein moonlighting in a mouse transgene, not a human brain pathway.
- `origin: brainstorm`

### 10.5 The muscle→brain bridge has no demonstrated carrier
- **Mechanistic rationale:** The paper's narrative connects a muscle finding (Wang 2023) and a brain finding (Syed 2026) as one cascade. Nothing demonstrates that muscle WASF3 elevation and brain WASF3 elevation co-occur in any human, that a signal connects them, or that the brain finding has any muscle-independent support in ME/CFS. The cascade is a two-observation conjunction, not a demonstrated axis.
- **Evidence link:** @wang2023wasf3; @Syed2026WASF3Brain.
- **Certainty of the worry:** 0.35
- **Disproof test:** §2.6 within-subject study (muscle WASF3 and brain-proxy markers measured in the same humans). If the conjunction never appears in humans, the bridge is narrative.
- **Consequence:** "Your muscles and brain share this pathway" is currently an inference across two papers with no shared subject anywhere in the literature.
- `origin: brainstorm`

### 10.6 Fear-conditioning is not brain fog
- **Mechanistic rationale:** The behavioral readout is cued fear conditioning — hippocampus/amygdala associative freezing learning in mice, measured at 24 h. ME/CFS brain fog is reported as processing-speed, working-memory, and word-finding failure with fatigue-dependent fluctuation. Construct validity for translating fear-conditioning → human cognition is weak on face; translational neuropsychology's standard mouse→human mapping targets (spatial learning, sustained attention, effort-based decision) are not the paper's assay. The cognitive arm is the most patient-relevant arm and the most translationally distant one.
- **Evidence link:** @Syed2026WASF3Brain (assay choice).
- **Certainty of the worry:** 0.35
- **Disproof test:** Mouse-model cognitive deficits reproduced in a translational-assay format (attention-set-shifting, sustained attention in operant tasks) sensitive to WASF3 manipulation, plus the ATPIF1 rescue tested in the same translational format.
- **Consequence:** The headline "WASF3 impairs learning → explains brain fog" rests on a rodent freezing assay; the gap to what "brain fog" means clinically is wider than the mouse result suggests.
- `origin: brainstorm`

## 11. Null-hypothesis assessment (mandatory)

**Premise:** WASF3 has no role in the ME/CFS brain. What changes, what stands, what closes.

### 11.1 What survives the null
- @wang2023wasf3 muscle finding stands on its own terms: elevated WASF3 protein in ME/CFS skeletal muscle, n=14, unreplicated. The null about the brain does not touch muscle. The paper's muscle-side WASF3 cascade (ch25 sec-02 subsec-01, HIF-1α→WASF3→supercomplex) is muscle-local and remains as integrated.
- ch09 sec-07 (brain fog) stands unchanged: its clinical content — symptom description, the cognitive testing literature, the orthostatic and sleep contributors — never depended on WASF3. Under the null, brain fog keeps all existing candidate explanations (neuroinflammation, hypoperfusion, torpor/conservation, GABA/IAA, glutamate) and loses one proposed molecular effector.
- The paper's hypometabolism framework (ch07 sec-27, @oq:brain-hypometabolism-primary-vs-secondary, spec:astrocyte-brain-energy-conservation, @Hrvatin2020torpor) stands; WASF3 was a *mechanism-candidate* for it, not its foundation. Under the null, hypometabolism remains an open primary-vs-secondary question exactly as the paper already frames it.

### 11.2 What shrinks
- spec:wasf3-mam-brain-energy (integrated Phase 3, cert 0.35): under a demonstrated null, drops to a mouse-mechanism note with a human-muscle footnote, and MAM-as-ME/CFS-node (gap-g13) re-opens as an open gap, not a WASF3-anchored one.
- lim:wasf3-effector-not-root-cause: under a null, the limit statement about a mechanism that isn't in the brain at all is moot — retire.
- §2.4's ATPIF1-surrogate program: survives (its anchors are @Hoel2026proteome and @EsparzaMolto2021ATPIF1, independent of WASF3), loses its WASF3 framing. ATPIF1's ME/CFS relevance is the most null-resistant idea in this brainstorm — the honest summary: ATPIF1 deserves study in its own right; WASF3 is its current proposed upstream, and that is the part the null deletes.
- p38 drug idea: shrinks from cascade-motivated to neuroinflammation-motivated (p38 stays relevant via IL-6/IL-1 content; the specificity is lost).
- The MAM pharmacology drug line (§3.4): shrinks from WASF3-adjacent to gap-g13-adjacent; survives if MAM-integrity evidence (§2.3) replicates independent of WASF3.

### 11.3 What closes entirely
- Muscle→brain WASF3 axis (§2.6): closes (it exists only as a conjunction).
- VLC-lysoPC peroxisome→ME/CFS chain: closes (single mouse observation, no independent anchor).
- F-1,6-BP surrogate-biomarker chain: closes (brain-flux surrogate validated in the WASF3 model only).
- Cognitive-load/brain-ATP pacing instrumentation: survives conceptually (the conservation framework supports it) and loses the WASF3 phenotype anchor.
- The Naviaux-same-state question (§1.7): closes as a WASF3 question, re-opens as a general hypometabolism-unification question.

### 11.4 The honest summary of the null
If WASF3 has no role in the ME/CFS brain, the paper's existing brain-energy discussion (ch07, ch09) is unchanged, its muscle discussion (ch25) is unchanged, and the net effect is the removal of one candidate mechanism at ~0.35 from a section that carries four competing candidates. No claim in the paper is load-bearing on WASF3-brain. This is why the integration decision (as #speculation, cert 0.35) is safe: the null has a bounded cost.

### 11.5 What the null cannot delete
@Hoel2026proteome's low serum ATPIF1 finding and @EsparzaMolto2021ATPIF1's cognition requirement are independent of WASF3. A WASF3 null leaves ATPIF1 standing as an unexplained ME/CFS finding with a cognition literature attached. The chapter should treat ATPIF1's ME/CFS relevance as the durable finding and WASF3 as its current best-guessed upstream.
- `origin: brainstorm` (assessed across sections)

## 12. Evidence-quality concerns (mandatory)

### 12.1 Single-lab / same-source cohort overlap
- The muscle finding (@wang2023wasf3, Fukuda lab, NHLBI) and the brain mechanism (@Syed2026WASF3Brain, NHLBI) share institutional origin. The paper's independent anchors are @Hoel2026proteome (independent cohort/proteome) and @EsparzaMolto2021ATPIF1 (independent cognition lab). Independence structure: two of four legs are same-source. Every chain that uses muscle→brain→ATPIF1 in one narrative uses a 2-of-2 single-source span for its two WASF3 links. Standard replication discipline (independent-cohort replication, §2.2) has not yet been satisfied for the load-bearing finding.
- **Certainty impact:** −0.15 applied to any claim that requires both WASF3 papers to be true simultaneously.
- `origin: brainstorm`

### 12.2 Mouse→human translation gap
- No human ME/CFS brain has ever been measured for WASF3, ATPIF1, MTCO1, MAM geometry, F-1,6-BP, VLC-lysoPC 24:0, p38 tone, or IEX1. The human dataset is: muscle WASF3 protein (n=14) + serum ATPIF1 (n=26 proteome). Every brain claim is an inference from a mouse overexpression model with a KO that shows no basal brain phenotype. The ceiling 0.40 is the paper's honest cap.
- `origin: brainstorm`

### 12.3 n=14 Fukuda cohort
- 14 sedentary ME/CFS (CDC-2011 criteria, with the known CDC-2011/Canadian-MCFS specificity issues), sedentary-matched design controls for the known physical-inactivity confound (a genuine methodological strength) at the cost of a tiny, sedentary, unstratified sample. Small-n proteomic/western findings of this type have a meaningful replication-failure rate. Subgroup structure (severity, illness duration, post-infectious onset) is unresolvable at n=14. The strength (sedentary matching, biopsies in ME/CFS — genuinely hard data) and the weakness (n=14) must both be stated.
- `origin: brainstorm`

### 12.4 Fear-conditioning ≠ brain fog
- (Stated fully at §10.6.) Construct-validity gap in the most patient-relevant arm: cued freezing in a transgenic mouse, in a 24 h protocol, against human brain fog. No translational-assay validation, no human cognitive testing in the model, no EEG/sustained-attention correlate.
- `origin: brainstorm`

### 12.5 TSPO-PET is contested, and the WASF3 story sits adjacent to it
- @Nakatomi2014neuroinflammation's IAA/TSPO-PET finding is contested and un-replicated; @Lee2024neuroimaging's meta-analysis treats the neuroinflammation imaging evidence as heterogeneous and TSPO-ligand interpretation-dependent (rs6971 genotype effects). The WASF3 integration does not use TSPO-PET — but it feeds the same "brain inflammation/stress" cluster, and readers will merge them. The chapter must keep the WASF3 claim's evidence base (metabolic, not glial-imaging) visibly separate from the contested neuroinflammation imaging evidence, and not let "multiple brain mechanisms converge" imply cross-support that does not exist.
- `origin: brainstorm`

### 12.6 No human brain measurement — the measurement-status statement
- State plainly in the chapter: the ME/CFS brain-metabolism literature contains zero WASF3/ATPIF1/MAM human brain measurements. All brain-energy claims in ME/CFS rest on: imaging (contested PET, small-n ASL/MRS), CSF (n=20-scale, contested), blood proteome (n=26, discovery), and mouse models (n per lab). The WASF3 paper raises, and does not close, this standard problem — it joins the mouse side.
- `origin: brainstorm`

### 12.7 Metabolomics not replicated
- The F-1,6-BP 0.68× and 1-lignoceroyl-GPC 24:0 findings are single-experiment, single-lab, mouse-brain, single-tissue metabolomics. Mouse-brain metabolomics is sensitive to dissection timing, post-mortem interval, fasting state, diurnal phase, anesthesia (anesthesia choice shifts glycolytic intermediates measurably), and strain. None of those pre-analytical controls are established as replication-ready. The VLC-lysoPC finding in particular: lysophospholipid species are highly diet/strain-sensitive, and 1-lignoceroyl-GPC 24:0 has not been reported in an ME/CFS context by any other group.
- `origin: brainstorm`

### 12.8 Sex differences underpowered
- ME/CFS is female-predominant (~70-80% in clinic ascertainment). Rodent WASF3 experiments report (per the abstract-level record) mixed-sex designs with sex as a variable, sex-stratified, small-n; no sex-interaction analysis at published power. Both @wang2023wasf3 and @Hoel2026proteome are sex-mixed, n small. Mouse stress-biology studies show frequent sex-specific metabolic phenotypes. The brain mechanism's sex structure (estrogen effects on MAM contacts, on Complex IV, on p38) is completely unstudied — a known confound, unaddressed, for a disease that predominantly affects women.
- `origin: brainstorm`

---

## Top-10 ranked

| # | Id | One line | Cert | Category | Standalone? |
|---|----|----------|------|----------|-------------|
| 1 | §2.5 | CBF-vs-production co-measurement in same patients: the delivery/production discriminator study — best-powered study in scope, exists outside WASF3 dependence (Van Campen, torpor, ch07 all feed it) | 0.30 | Research | YES (CBF+neuroimaging+torpor literature >5 papers) |
| 2 | §2.4 | ATPIF1 in serum/CSF as a state-linked cognition surrogate: most independently-anchored biomarker idea, anchored by two independent labs | 0.25 | Research/Biomarker | YES (ATPIF1 cognition + ME/CFS proteome + surrogate-monitoring literature separable) |
| 3 | §2.1 | Post-mortem ME/CFS brain WASF3/ATPIF1 measurement: the ceiling-raiser study; the field's unavoidable next experiment | 0.35 | Research | NO (single-study gate) |
| 4 | §2.2 | Independent replication of the n=14 muscle WASF3 finding: prerequisite gate for every claim in this topic | 0.30 | Research | NO (single-study gate) |
| 5 | §8.5 | Run the primary-mito-disease assay pipeline (single-fiber COX/SDH, BNG gels) on ME/CFS biopsies: the only patient-actionable test in scope, via existing clinical labs | 0.25 | Cross-disease/Dx | YES (mito-disease diagnostics + muscle-pathology literature separable; pairs with ch25 cytochrome-c content) |
| 6 | §1.7 | Same-state or distinct: Naviaux hypometabolism vs WASF3 hypometabolism — head-to-head signature overlay, decides a field-level merge | 0.22 | Hypothesis | YES (Naviaux CSF network + torpor + hypometabolism imaging literature separable) |
| 7 | §7.2 | ODE dual-supply model (flow F vs production P, cognition integrated): diary-fittable model predicting crash events, estimable from §2.5 data | 0.18 | Math model | NO (rides on §2.5) |
| 8 | §5.2 | Cognitive-load quantification as a pacing axis: testable, no-exercise, ME/CFS-crash-relevant intervention research, mechanism-anchored via conservation model + learning-demand phenotype | 0.22 | Non-pharm | YES (fatigability/cognitive-crash/pacing literature separable, ≥5 papers) |
| 9 | §8.4 | HIF-1α→WASF3 hypoxia co-activation in ME/CFS muscle: merges the perfusion and WASF3 hypotheses in the same tissue; one leg already paper-integrated | 0.22 | Hypothesis/Cross-disease | NO (rides on existing cascade) |
| 10 | §10.1 + §10.4 | The overexpression-artifact + actin-protein-moonlighting worry pair: the strongest internal objections, and the reason every brain claim stays ≤0.40 | 0.40 (worry strength) | Anti-hypothesis | NO (chapter caveats) |

**Standalone-topic candidates (≥5-paper separable literature base):** §2.5 (brain energy delivery-vs-production; CBF + ASL + FDG-PET + torpor + orthostatic literature — the strongest), §2.4/§9.1 (ATPIF1 as a cognition-linked surrogate; @EsparzaMolto2021ATPIF1 + @Hoel2026proteome + ischemia/cancer ATPIF1 programs + biomarker-development literature), §8.5 (ME/CFS-through-the-mitochondrial-disease-diagnostic-pipeline, pairs with existing cytochrome-c content), §5.2 (cognitive-load/fatigability instrumentation), §1.7 (hypometabolic-state unification: Naviaux/torpor/WASF3).
