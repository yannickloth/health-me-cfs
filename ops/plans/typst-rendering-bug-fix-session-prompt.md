# Session prompt — document-wide typst rendering bug fix (breakable callouts)

**The bug (document-wide, in the published PDF):** with typst 0.14.2,
`_callout` (in `src/main/typst/mecfs/shared/environments.typ`) wraps its body
in `figure(block(breakable: true))`. When such a callout spans a page break,
typst drops the continuation fragment and renders the page footer mid-page
over body text. Surfaced 2026-11-22 during the pramipexole-mecfs cycle's
Phase 8 PDF verification (store
`jiwf5sdgbmv05csphf4k7d55448phpvp-mecfs-pdf`). Document-wide: every
`#finding` / `#warning-env` / `#clinical-finding` / other callout environment
built on `_callout` is affected wherever one crosses a page.

## Mission

Make long callouts break cleanly across pages with no dropped content and no
footer collision — or make them deliberately unbreakable with an explicit
layout consequence the user has seen — then verify book-wide.

## Fix paths, in preference order

1. **Upgrade typst** in `flake.nix` to the newest release and test whether the
   breakable-figure bug is fixed upstream. Check the typst changelog for
   `breakable` / `figure` / `page` fixes after 0.14.2. If fixed: bump, full
   build, verify.
2. If not fixed upstream: restructure `_callout` — e.g. replace
   `figure(block(breakable: true))` with a plain `block(breakable: true,
   above: ..., below: ...)` (dropping the figure wrapper if its caption
   behaviour is not needed), or use `block(breakable: true)` with
   `rowbreak`-safe internals. Verify the visual contract: title bar, body,
   and any trailing label survive breaks; footers stay in footers.
3. Last resort: make callouts unbreakable (`breakable: false`) and measure the
   layout cost (widow pages, stretched breaks) — report the cost to the user
   before committing this option.

## Verification (mandatory)

- Reproduce first: find 2–3 callouts that currently span page breaks in the
  built PDF (the pramipexole Phase 8 store path above is one specimen) and
  record the broken pages.
- After the fix: `pdftotext` the new PDF and diff against the old at those
  passages — the dropped text must be present.
- Full book: `nix build` PASS; spot-render 5 callout-heavy chapters
  (sec-12 compendium, sec-10, ch25 cascade, ch24, ch14-family) at their
  callout page breaks.
- `nix flake check` → ALL CHECKS PASSED.

## Discipline

- `shared/environments.typ` is the single definition point — one fix, all
  environments inherit it.
- Never `git add -A`; explicit paths. No reset/amend.
- ASD-STE100 prose in replies and in any comment you add.

## Report

Append `## Rendering-bug fix report` to
`ops/plans/pramipexole-mecfs-integration-plan.md` (it surfaced there):
typst version before/after (or restructure description), the reproduction
pages, the pdftotext diff result, gate outputs, commit hash.
