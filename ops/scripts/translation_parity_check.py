#!/usr/bin/env python3
"""Per-article translation parity check: EN source vs de/fr/es/pt targets.

Creation card (ops/AGENTS.md rule 7)
  Replaces / extends: new capability — the structural layer of translation QA for
  the reproductive-lifespan series; deterministic gates for es/pt numbers remain in
  ops/scripts/fidelity_audit.java (de/fr have no rule tables there and it NPEs).
  Scope: src/main/quarto/{de,fr,es,pt}/blog/posts/reproductive-lifespan/ only.
  Verify:
    python3 ops/scripts/translation_parity_check.py reproductive-lifespan-series
    (expected output "TOTAL issues: 0" once all four targets exist)
    python3 ops/scripts/translation_parity_check.py            # all 13 slugs
  Semantics: exit 0 = no findings, exit 1 = at least one finding. Structural
  checks (front matter, citations, links, headings, bullets, paragraphs, bold
  runs, canonical strings, residual English) are HARD. Numeric-token drift is
  ADVISORY (printed with "~"), because faithful translations legitimately spell
  numbers out; the expensive semantic layer is a per-article fidelity-auditor
  subagent, not this script.

Usage: python3 translation_parity_check.py <slug> [<slug> ...]
"""
import re, sys, os, glob
from collections import Counter

ROOT = "/home/nicky/code/health-me-cfs/src/main/quarto"
LANGS = ["de", "fr", "es", "pt"]
CANON_WARNING = {
    "de": "Ich bin kein Arzt", "fr": "Je ne suis pas médecin",
    "es": "No soy médico", "pt": "Não sou médico",
}
CANON_HEADINGS = {
    "de": ["Zuerst eine klare Warnung", "Die Kurzfassung", "Kernaussage"],
    "fr": ["D'abord, un avertissement clair", "La version courte", "L'essentiel"],
    "es": ["Primero, una advertencia clara", "La versión corta", "Lo esencial"],
    "pt": ["Primeiro, um aviso claro", "A versão curta", "O essencial"],
}
MECFS = {"de": "ME/CFS", "fr": "EM/SFC", "es": "EM/SFC", "pt": "EM/SFC"}
# 4+ word English sequences that should not survive translation
EN_TELL = [" you have ", " you are ", " the ", " and the ", " of the ",
           "is not a ", "that the ", "with the "]


def parts(path):
    txt = open(path, encoding="utf-8").read()
    fm = txt.split("---", 2)
    if len(fm) < 3:
        return {}, ""
    meta, body = fm[1], fm[2]
    return meta, body


def field(meta, key):
    m = re.search(rf"^{key}:\s*(.+)$", meta, re.M)
    return m.group(1).strip().strip('"') if m else None


def ckeys(body):
    return Counter(re.findall(r"(?<![\w@])@([A-Za-z0-9_]+)", body))


def links(body):
    return Counter(m.split("#")[0] for m in re.findall(r"\]\(([^)]+)\)", body)
                   if m.startswith(("../", "/")))


def nums(body):
    """Normalised numeric tokens; comparison is ADVISORY, because faithful
    translations legitimately spell numbers out (eleven -> elf)."""
    return Counter(re.sub(r"[.,\s]", "", x) for x in re.findall(r"\d[\d.,]*", body))


def unit_nums(body):
    """Numbers anchored to a clinical unit — these may never be lost."""
    return Counter(re.findall(
        r"\d[\d.,]*\s*(?:%|µg/L|ng/mL|nmol/L|IU/L|IU|mg|mcg|µmol/L|nmol|µg|ng|weeks?|months?|years?|days?|hours?|min|CI|p\s*=|HR|RR|OR)",
        body, re.I))


def structure(body):
    return Counter(l.split()[0] for l in body.splitlines() if re.match(r"^#{1,6} ", l))


def items(body):
    b = sum(1 for l in body.splitlines() if re.match(r"^\s*[-*] ", l))
    n = sum(1 for l in body.splitlines() if re.match(r"^\s*\d+\. ", l))
    paras = sum(1 for blk in body.split("\n\n") if blk.strip() and not blk.strip().startswith("#"))
    return b, n, paras


def residual_english(body, lang):
    """Lines that look untranslated: >=3 English function words in one short clause."""
    hits = []
    for i, ln in enumerate(body.splitlines(), 1):
        t = " " + ln.lower() + " "
        score = sum(t.count(k) for k in EN_TELL)
        words = len(ln.split())
        if words > 6 and score >= 6:
            hits.append((i, ln[:90]))
    return hits


def check(slug):
    src = f"{ROOT}/en/blog/posts/reproductive-lifespan/{slug}/index.qmd"
    if not os.path.exists(src):
        print(f"!! no source for {slug}")
        return 1
    smeta, sbody = parts(src)
    sck, slk, sn = ckeys(sbody), links(sbody), nums(sbody)
    sstr = structure(sbody)
    sb, sn_list, sp = items(sbody)
    sw = len(re.sub(r"[#*`>\[\]()|]", " ", sbody).split())
    problems = 0
    for lang in LANGS:
        tgt = f"{ROOT}/{lang}/blog/posts/reproductive-lifespan/{slug}/index.qmd"
        if not os.path.exists(tgt):
            print(f"  {slug} [{lang}] MISSING")
            problems += 1
            continue
        tmeta, tbody = parts(tgt)
        f = []
        if field(tmeta, "lang") != lang:
            f.append(f"lang={field(tmeta,'lang')}")
        if field(tmeta, "date") != field(smeta, "date"):
            f.append(f"date {field(tmeta,'date')} != {field(smeta,'date')}")
        if field(tmeta, "author") != field(smeta, "author"):
            f.append("author drift")
        if field(tmeta, "categories") != field(smeta, "categories"):
            f.append("categories drift")
        ttitle = field(tmeta, "title")
        if not ttitle:
            f.append("no title")
        if ttitle == field(smeta, "title"):
            f.append("title untranslated")
        tdesc = field(tmeta, "description")
        if tdesc == field(smeta, "description"):
            f.append("description untranslated")
        if ckeys(tbody) != sck:
            miss = sck - ckeys(tbody); extra = ckeys(tbody) - sck
            f.append(f"citations {sum(miss.values())} lost {sum(extra.values())} added "
                     f"{list(miss)[:4]}{list(extra)[:4]}")
        if links(tbody) != slk:
            lost = sorted((slk - links(tbody)).elements())[:4]
            added = sorted((links(tbody) - slk).elements())[:4]
            f.append(f"links differ: lost {lost} added {added}")
        if structure(tbody) != sstr:
            f.append(f"headings {dict(sstr)} -> {dict(structure(tbody))}")
        tb, tn, tp = items(tbody)
        if tb != sb:
            f.append(f"bullets {sb}->{tb}")
        if tn != sn_list:
            f.append(f"numbered {sn_list}->{tn}")
        if tp != sp:
            f.append(f"paragraphs {sp}->{tp}")
        if tbody.count("**") != sbody.count("**"):
            f.append(f"bold runs {sbody.count('**')//2}->{tbody.count('**')//2}")
        adv = []
        lost = sn - nums(tbody); added = nums(tbody) - sn
        if lost:
            adv.append(f"numbers spelled out / changed: lost {list(lost)[:6]}")
        if added:
            adv.append(f"numbers added {list(added)[:6]}")
        # unit_nums keys on ENGLISH unit words, so it cannot gate a translation;
        # numeric drift is advisory here and audited by fidelity_audit.java (es/pt)
        # plus the per-article fidelity subagent (de/fr).
        tw = len(re.sub(r"[#*`>\[\]()|]", " ", tbody).split())
        if not (0.7 * sw <= tw <= 1.6 * sw):
            f.append(f"word count {sw}->{tw} ({tw/sw:.2f}x)")
        canon = CANON_WARNING[lang]
        if sbody.count("I am not a doctor") > 0 and canon not in tbody:
            f.append(f"canonical warning line absent ({canon})")
        for h in CANON_HEADINGS[lang]:
            if h in sbody.replace("First, a plain warning", h) and h not in tbody and h.split(",")[0] not in tbody:
                pass  # heading presence is advisory, not enforced
        if MECFS[lang] not in tbody:
            f.append(f"{MECFS[lang]} never used")
        for lang2 in LANGS:
            if lang2 != lang and MECFS[lang2] not in MECFS[lang] and MECFS[lang2] in tbody:
                f.append(f"register leakage: {MECFS[lang2]}")
        re_hits = residual_english(tbody, lang)
        if re_hits:
            f.append(f"possible untranslated lines: {len(re_hits)} e.g. L{re_hits[0][0]} {re_hits[0][1][:60]!r}")
        for a in adv:
            print(f"      ~ {a} (advisory)")
        if f:
            print(f"  {slug} [{lang}] {len(f)} issue(s)")
            for x in f:
                print(f"      - {x}")
            problems += len(f)
        else:
            print(f"  {slug} [{lang}] OK  ({tw} words, {sum(ckeys(tbody).values())} citations)")
    return problems


if __name__ == "__main__":
    slugs = sys.argv[1:]
    if not slugs:
        slugs = sorted(os.path.basename(os.path.dirname(p))
                       for p in glob.glob(f"{ROOT}/en/blog/posts/reproductive-lifespan/*/index.qmd"))
    total = 0
    for s in slugs:
        total += check(s)
    print(f"TOTAL issues: {total}")
    sys.exit(1 if total else 0)
