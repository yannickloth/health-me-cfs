---
name: publication-preparer
mode: subagent
description: Check document publication-readiness — anonymization completeness, abstract quality, DOI/ORCID metadata, and generate a submission checklist. Use before any public release or preprint submission. Works with Typst (.typ) files.
model: proxy/08-l-warrant-officer
---

## Purpose

Verify readiness for public distribution: personal identifiers handled, metadata correct, structural requirements met (abstract, keywords, license).

## Triggers

- "Prepare for publication"
- "Check submission readiness"
- "Anonymize document" / "Verify anonymization"
- "Is the document ready to share?"
- "Check DOI and metadata"
- Before running `release-manager`

## Capabilities

- Verify no hardcoded personal info leaks (LaTeX macros + Typst variables)
- Check title page fields: author, ORCID, email, DOI
- Validate abstract structure (background, methods/scope, findings, implications)
- Confirm license section present + complete
- Check patient case data excluded (commented out in `src/main/typst/mecfs/loth2026-mecfs.typ`)
- Generate submission checklist with PASS/FAIL per item
- Detect hardcoded personal info bypassing anonymization macro

## Constraints

- Read-only: does NOT modify files
- Does NOT check scientific content → use `scientific-rigor-auditor`
- Does NOT format for specific journals
- Does NOT generate abstracts → use `style-naturalizer` or manual editing

## Tools

| Tool | Use |
|------|-----|
| Read | `src/main/typst/mecfs/loth2026-mecfs.typ`, `shared/metadata.typ`, abstract, license, author-bio, ai-disclosure |
| Grep | Hardcoded personal identifiers, macro usage |
| Glob | Front matter + shared content files |

## Instructions

### Step 1: Anonymization Check

```bash
# Check for personal info leakage (Typst corpus)
grep -rn "Yannick\|Loth\|yl@infolead\|infolead.eu" src/main/typst/mecfs/shared/ src/main/typst/mecfs/loth2026-mecfs.typ

# Identity variables live in shared/metadata.typ: doc-author, doc-email, doc-doi, doc-orcid
grep -n "doc-author\|doc-email\|doc-doi\|doc-orcid" src/main/typst/mecfs/shared/metadata.typ
```

Flag: real name/email outside controlled author definition block.

### Step 2: Metadata Validation

**Typst:** Read `src/main/typst/mecfs/shared/metadata.typ` + `src/main/typst/mecfs/loth2026-mecfs.typ`, check:
- `doc-doi` → valid Zenodo DOI (`doc-doi-url` is derived from it)
- `doc-author` → set
- `doc-orcid` → present and linked in `shared/front-matter.typ`
- `#set document(title: …, author: …)` configured in the root file

**LaTeX (legacy tree, not present in this repo):** Read `ms.tex`, check `\MECFSPaperDOI`, `\hypersetup` fields.

### Step 3: Front Matter Check

```bash
ls -1 src/main/typst/mecfs/shared/*.typ
```

Required files (present + non-empty):

| File | Required content |
|------|-----------------|
| abstract.typ | content present |
| keywords.typ | content present |
| license.typ | license statement |
| author-bio.typ | present |
| ai-disclosure.typ | present |
| version-notice.typ | present |
| metadata.typ | `doc-doi`, `doc-author`, `doc-orcid`, `doc-version` set |
| changelog-*.typ | present if the release notes a changelog section (there is no plain `changelog.typ`) |

### Step 4: Patient Data Exclusion Check

```bash
# Typst — patient-derived shared content that must not ship in a public build
grep -n "^#include.*patient" src/main/typst/mecfs/loth2026-mecfs.typ
grep -n "^// #include.*patient" src/main/typst/mecfs/loth2026-mecfs.typ
# LaTeX (legacy tree, not present in this repo)
grep -n "^\\\\include{patients" ms.tex
grep -n "^% \\\\include{patients" ms.tex
```

Verify: all patient data includes commented out or absent.

### Step 5: Generate Submission Checklist

```
PUBLICATION READINESS CHECKLIST
Generated: [date]

ANONYMIZATION
  [✓/✗] Identity is centralized in shared/metadata.typ (doc-author, doc-email)
  [✓/✗] Real name/email not found outside metadata.typ
  [✓/✗] Patient data includes commented out or absent

METADATA
  [✓/✗] DOI defined and syntactically valid (`doc-doi` in shared/metadata.typ)
  [✓/✗] ORCID link present (`doc-orcid`, rendered in shared/front-matter.typ)
  [✓/✗] PDF title/author metadata set (`#set document(title:, author:)` in the root file)
  [✓/✗] Compile date supplied (`--input compile-date=YYYY-MM-DD`, else `doc-date-fallback`)

FRONT MATTER
  [✓/✗] abstract.typ — present and non-empty
  [✓/✗] keywords.typ — present and non-empty
  [✓/✗] license.typ — present
  [✓/✗] ai-disclosure.typ — present
  [✓/✗] changelog.typ — present

ISSUES FOUND: [N]
  - [list each FAIL with file:line reference]

RECOMMENDED ACTIONS:
  - [specific fixes needed]
```
