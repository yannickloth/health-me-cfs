// Figure: HSAT2/HSAT3 derepression, nuclear sequestration, and extracellular-vesicle transfer
// Redrawn for the HSAT2 section from the December 2026 project presentation schematic.
// Original Typst/CeTZ figure; no slide image is reused.

#import "@preview/cetz:0.3.4": canvas, draw

#let navy = rgb("#274472")
#let blue-fill = rgb("#eaf1fb")
#let red-stroke = rgb("#a23b3b")
#let red-fill = rgb("#fbecec")
#let green-stroke = rgb("#2f7d4f")
#let green-fill = rgb("#eaf6ee")
#let orange-stroke = rgb("#b86a1b")
#let orange-fill = rgb("#fff3e2")
#let purple-stroke = rgb("#6b4a9a")
#let purple-fill = rgb("#f2ecfa")
#let gray = rgb("#777777")

#figure(
  canvas(length: 1cm, {
    import draw: *

    // Cell boundary
    rect((0.3, 0.9), (10.9, 8.2), radius: 0.35,
      fill: blue-fill, stroke: (paint: navy, thickness: 1.2pt))
    content((5.6, 7.75), text(size: 9pt, weight: "bold", fill: navy,
      [HSAT2/HSAT3-expressing cell (model systems)]))

    // A: silenced array
    rect((0.9, 6.45), (10.3, 7.35), radius: 0.15,
      fill: red-fill, stroke: (paint: red-stroke, thickness: 1pt))
    content((5.6, 6.90), text(size: 7.5pt, [*A  Silenced pericentromeric array*\
      H3K9me3 + CpG methylation; heterochromatin, inaccessible]))

    // Arrow A -> B with trigger label
    line((2.2, 6.45), (2.2, 5.65),
      stroke: (paint: gray, thickness: 1.1pt), mark: (end: ">"))
    content((6.2, 6.05), box(width: 8.2 * 1cm, align(left,
      text(size: 7pt, fill: red-stroke, [Trigger: herpesvirus proteins (IE1/IE2, ICP0), DNA damage, stress]))))

    // B: open array
    rect((0.9, 4.55), (10.3, 5.65), radius: 0.15,
      fill: green-fill, stroke: (paint: green-stroke, thickness: 1pt))
    content((5.6, 5.10), text(size: 7.3pt, [*B  Open array: GGAA-rich TF binding platforms*\
      HSAT3: TEAD1--4, NFAT and >12 TFs mapped (preprint)\
      HSAT2: proposed, not yet rigorously mapped]))

    // Arrow B -> C
    line((2.2, 4.55), (2.2, 3.78),
      stroke: (paint: gray, thickness: 1.1pt), mark: (end: ">"))
    content((6.2, 4.15), text(size: 7pt, fill: gray, [transcription]))

    // C: RNA/DNA sequestration
    rect((0.9, 2.35), (6.35, 3.78), radius: 0.15,
      fill: purple-fill, stroke: (paint: purple-stroke, thickness: 1pt))
    content((3.62, 3.07), text(size: 7.2pt, [*C  RNA/DNA foci: factor sinks*\
      ETS factors, CTCF, MeCP2, PRC1\
      → altered gene expression]))

    // D: dsRNA sensing
    rect((6.9, 2.35), (10.3, 3.78), radius: 0.15,
      fill: orange-fill, stroke: (paint: orange-stroke, thickness: 1pt))
    content((8.6, 3.07), text(size: 7.2pt, [*dsRNA sensing*\
      Cytoplasmic sensors →\
      IFN / inflammation]))

    line((6.35, 3.07), (6.9, 3.07),
      stroke: (paint: gray, thickness: 1pt), mark: (end: ">"))

    // EV arrow to neighbouring cell
    line((10.9, 4.35), (13.25, 4.35),
      stroke: (paint: navy, thickness: 1.2pt), mark: (end: ">"))
    content((12.08, 4.75), box(width: 2.4 * 1cm, align(center,
      text(size: 6.8pt, fill: navy, [extracellular vesicles]))))

    // Neighbouring cell
    rect((13.25, 1.7), (16.9, 7.2), radius: 0.35,
      fill: blue-fill.lighten(35%), stroke: (paint: navy, thickness: 1.1pt))
    content((15.08, 6.65), text(size: 8.5pt, weight: "bold", fill: navy,
      [Neighbouring cell]))
    content((15.08, 4.45), box(width: 3.1 * 1cm, align(center,
      text(size: 7.2pt, [Repeat RNA uptake\
        → cGAS--TBK1 / IFN\
        → gene reprogramming\
        → DNA damage / senescence\
        (cancer models)]))))

    // Evidence boundary note below the cells
    content((8.6, 0.45), box(width: 16.2 * 1cm, align(center,
      text(size: 6.7pt, fill: gray, [Evidence boundary: cancer, senescence and FSHD models; HSAT3 TF platform is a preprint; HSAT2 mapping is not rigorous; no ME/CFS tissue data. Proposed mechanism.]))))
  }),
  caption: [HSAT2/HSAT3 derepression can reprogram a cell through DNA and RNA sequestration of transcription factors and chromatin regulators, and through extracellular-vesicle transfer to neighbouring cells. The figure separates established model-system evidence (HSAT3 transcription-factor platforms, HSATII PRC1/MeCP2 foci, pericentromeric RNA impairment of CTCF, and HSAT2/HSAT3 extracellular vesicles) from the proposed ME/CFS application, which remains untested.]
) <fig:hsat2-sequestration>
