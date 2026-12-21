// Figure: Latent herpesvirus reservoirs and the proposed two-step reactivation route to HSAT2
// Redrawn for the HSAT2 section from the December 2026 project presentation.
// Original Typst/CeTZ figure; no slide image is reused.

#import "@preview/cetz:0.3.4": canvas, draw

#let navy = rgb("#274472")
#let blue-fill = rgb("#eaf1fb")
#let red-stroke = rgb("#a23b3b")
#let red-fill = rgb("#fbecec")
#let green-stroke = rgb("#2f7d4f")
#let green-fill = rgb("#eaf6ee")
#let purple-stroke = rgb("#6b4a9a")
#let purple-fill = rgb("#f2ecfa")
#let gray = rgb("#777777")

#figure(
  canvas(length: 1cm, {
    import draw: *

    // Reservoir box
    rect((0.3, 1.9), (6.2, 7.0), radius: 0.2,
      fill: green-fill, stroke: (paint: green-stroke, thickness: 1.2pt))
    content((3.25, 6.55), text(size: 9pt, weight: "bold", fill: green-stroke,
      [Latent herpesvirus reservoirs]))
    content((3.25, 4.25), box(width: 5.4 * 1cm, align(left,
      text(size: 7.6pt, [
        *HSV-1* → sensory ganglia (DRG)\
        *HCMV* → CD34+ progenitors, myeloid progenitors,\
        #h(0.4em)monocytes/macrophages, VSMC, pericytes, endothelium\
        *HHV-6* → CD34+ progenitors, myeloid cells\
        *EBV* → memory B cells
      ]))))
    content((3.25, 2.30), box(width: 5.4 * 1cm, align(center,
      text(size: 6.7pt, fill: gray, [CD34+ subsets differ in support of HCMV latency]))))

    // Arrow to middle
    line((6.2, 4.45), (7.25, 4.45),
      stroke: (paint: gray, thickness: 1.2pt), mark: (end: ">"))
    content((6.72, 4.85), text(size: 6.8pt, fill: gray, [trigger]))

    // Middle: two-step process
    rect((7.25, 4.45), (10.75, 6.45), radius: 0.2,
      fill: blue-fill, stroke: (paint: navy, thickness: 1pt))
    content((9.0, 5.45), box(width: 3.15 * 1cm, align(center,
      text(size: 7.3pt, [*First viral multiplication*\
        Immune perturbation (e.g. SARS-CoV-2)\
        → impaired immune surveillance]))))

    line((9.0, 4.45), (9.0, 3.85),
      stroke: (paint: gray, thickness: 1.1pt), mark: (end: ">"))
    content((9.0, 4.15), text(size: 7pt, fill: red-stroke, [herpesvirus reactivation]))

    rect((7.25, 1.85), (10.75, 3.85), radius: 0.2,
      fill: red-fill, stroke: (paint: red-stroke, thickness: 1pt))
    content((9.0, 2.85), box(width: 3.15 * 1cm, align(center,
      text(size: 7.3pt, [*Second viral multiplication*\
        In endothelial cells, pericytes,\
        myeloid cells; co-infection may amplify]))))

    // Arrow to proposed HSAT2 consequence
    line((10.75, 4.45), (11.85, 4.45),
      stroke: (paint: gray, thickness: 1.2pt), mark: (end: ">"))
    content((11.30, 4.85), text(size: 6.8pt, fill: gray, [proposed]))

    // Right: proposed HSAT2 trigger
    rect((11.85, 1.9), (16.85, 7.0), radius: 0.2,
      fill: purple-fill, stroke: (paint: purple-stroke, thickness: 1.2pt))
    content((14.35, 6.55), text(size: 9pt, weight: "bold", fill: purple-stroke,
      [Proposed HSAT2 trigger]))
    content((14.35, 4.35), box(width: 4.55 * 1cm, align(center,
      text(size: 7.4pt, [Herpesvirus proteins (ICP0, IE1/IE2)\
        → centromeric DNA amplification (VICAR)\
        → DNA-damage stress (noncanonical ATM)\
        → HSAT2 transcription in CD34+ or\
        myeloid progeny?]))))
    content((14.35, 2.30), box(width: 4.55 * 1cm, align(center,
      text(size: 6.8pt, fill: purple-stroke, [Hypothesis; not measured in ME/CFS]))))

    // Evidence note
    content((8.58, 1.35), box(width: 16.3 * 1cm, align(center,
      text(size: 6.8pt, fill: gray, [SARS-CoV-2 need not infect HSPC directly: a bone-marrow herpesvirus reactivation could initiate aberrant HSAT2 transcription. Reservoir tropism is well-established virology; the HSAT2 step is proposed.]))))
  }),
  caption: [A proposed two-step route from latent herpesvirus reservoirs to HSAT2 transcription. Latent HSV-1, HCMV, HHV-6 and EBV occupy distinct neural, haematopoietic, vascular and immune niches. An initial viral insult such as SARS-CoV-2 can perturb immune surveillance and allow herpesvirus reactivation; reactivation of a bone-marrow herpesvirus could then trigger HSAT2 through centromere disruption and DNA-damage signalling. The reservoir cell types are established; the HSAT2 consequence is proposed and not measured in ME/CFS.]
) <fig:herpesvirus-reservoirs>
