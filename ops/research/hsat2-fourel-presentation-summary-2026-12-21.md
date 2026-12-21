# HSAT2 Project Presentation — Primary-Text Extraction (2026-12-21)

## Source

- File: `src/main/latex/hsat2/20261221_Pres.HYPO.HSAT2_ME.CFS-IT-FINAL.pdf`
- Original: `~/code/learning/topics/hsat2-biology/Pres.HYPO.HSAT2_ME.CFS-IT-FINAL.pdf`
- SHA-256: `8c1f372c209f5bb64103e695d83c20c04cdf2e3f782ed316fc7bf1de26225259`
- Author: Geneviève Fourel (DR2 INSERM, LBMC CNRS, Lyon)
- Collaborators: Patrick Lomonte (HSV-1/Herpesviridae), Olivier Croce (bioinformatics/repeated sequences), Yannick Loth (AI/independent researcher)
- 36 slides, 21 December 2026, French project presentation for Inserm-Transfert
- Status: unpublished project presentation; no new patient data

## Extracted content added to long-form paper

| Slide topic | Content | Integrated at |
|---|---|---|
| Work plan | publish → interest labs → test hypothesis; muscle biopsy HSAT2 RNA detection; ex vivo viral infection; test ASO; computational analysis of public blood/PBMC/muscle data | `hyp:hsat2-activation-mecfs`; ch14a HSAT2 section; `cf:hsat2-detection-methods` |
| Herpesvirus reservoirs | HSV-1 DRG; HCMV CD34+ progenitors, myeloid progenitors, monocytes/macrophages, VSMC/pericytes, endothelium; HHV-6 CD34+/myeloid; EBV memory B | ch14a peripheral-reservoir subsection; `fig:herpesvirus-reservoirs` |
| Two-step reactivation | SARS-CoV-2 immune perturbation → herpesvirus reactivation → second multiplication; CD34+ subtype latency differences; bone-marrow herpesvirus trigger without direct HSPC infection | ch14a peripheral-reservoir subsection; hypothesis; registry |
| HSAT2 induction | herpesviruses strong (+ + +); other viruses weaker (+) | hypothesis; ch14a; ch08 exosomal MDSC speculation |
| TF sequestration | HSAT2/HSAT3 foci sequester TFs (ETS, CTCF, MeCP2, PRC1); HSAT3A4 TEAD/NFAT motifs; MCF7 heat shock; not yet rigorous for HSAT2 | ch14a sequestration subsection; `fig:hsat2-sequestration`; ch08 ETS-sponge speculation |
| Detection/therapy | RNA-FISH (DUX4/FSHD positive control); antisense LNA gapmer RNase H degradation; reduces dsRNA foci and DUX4 toxicity | hypothesis treatment/predictions; ch36 detection clinical finding |
| Development/haematopoiesis | Sat2/Sat3 RNA during early human development and haematopoiesis | ch14a biology bullet; hypothesis |
| RBC/erythropoiesis | altered RBC shape could reflect persistent erythroid-differentiation perturbation; Hanson 2024 stress erythropoiesis predicts Long COVID; hypocapnia → cerebral vasoconstriction; untested | ch11 RBC deformability subsection |

## Source corrections triggered by presentation

- Removed fabricated entry `Nogalski2019HSATII` (claim of HSV-1 miRNA-dependent HSAT2 induction did not match a real publication).
- Added real `Nogalski2019herpesvirus` (Nat Commun 2019;10:90; DOI 10.1038/s41467-018-07944-x): HSV-1 >1500-fold, HCMV IE1/IE2, adenovirus negative.
- Added `Nogalski2020HSATII` (PNAS 2020;117:31891; DOI 10.1073/pnas.2017734117): noncanonical ATM DNA-damage pathway.
- Corrected `Shadle2019HSATII` metadata (actual paper: DUX4-induced bidirectional HSATII dsRNA foci in FSHD; Hum Mol Genet 2019;28:3997; DOI 10.1093/hmg/ddz242). Removed unsupported methylation claims tied to that key; methylation claim now cites `BonnetFourel2026ProAB`.
- Removed "viral microRNAs induce HSAT2" wording from ch08, ch14a, ch19, hypothesis, appendix-h.

## Verification dates

- Metadata verified via Europe PMC / Crossref / bioRxiv API, 2026-12-21.
- Certainty of `hyp:hsat2-activation-mecfs` remains 0.40; composite exosomal chain remains ~0.01.
