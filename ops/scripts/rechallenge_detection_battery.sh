#!/usr/bin/env bash
# Detection battery for ops/scripts/rechallenge_entry_audit.py.
#
# The batch commits cite detection counts ("11/11", "15/15") as evidence.
# Those runs existed only as ephemeral heredocs; this script makes the
# battery a reproducible artifact. Run from repo root:
#   bash ops/scripts/rechallenge_detection_battery.sh
# Exit 0 iff every scenario behaves as its expectation states.
set -u
cd "$(dirname "$0")/../.."

GUARD=ops/scripts/rechallenge_entry_audit.py
COMPENDIUM="src/main/typst/mecfs/part3-treatment/ch25-mechanistic-cascade-tracing/sec-12-medication-reference-drug-indexed-pharmacodiagnostic-compendium/sec-12-medication-reference-drug-indexed-pharmacodiagnostic-compendium.typ"

pass=0; total=0
run_case () {
  local desc="$1" expect="$2" lineno="$3" frag="$4" need="$5"
  total=$((total+1))
  python3 - "$COMPENDIUM" "$GUARD" "$lineno" "$frag" "$expect" "$need" << 'PYEOF'
import subprocess, sys
comp, guard, ln, frag, expect, need = sys.argv[1], sys.argv[2], int(sys.argv[3]), sys.argv[4], sys.argv[5], sys.argv[6]
orig = open(comp).read()
lines = orig.split('\n')
lines[ln-1] = lines[ln-1] + " " + frag
open(comp, 'w').write('\n'.join(lines))
r = subprocess.run(['python3', guard], capture_output=True, text=True)
caught = r.returncode == 1
ok = caught == (expect == "CAUGHT")
if ok and need and need not in r.stdout:
    ok = False  # canonical-name requirement
open(comp, 'w').write(orig)
print(("OK  " if ok else "FAIL") + f" {sys.argv[0] and ''}{ln}: {frag[:45]}... -> {'CAUGHT' if caught else 'passed'}")
sys.exit(0 if ok else 1)
PYEOF
  if [ $? -eq 0 ]; then pass=$((pass+1)); fi
}

# --- detection scenarios (expect CAUGHT) ---
run_case "foreign entry token under ALA"            CAUGHT 63   "Acceptable; screen D-Ribose first."                     ""
run_case "CoQ10 alias under Creatine"               CAUGHT 670  "Acceptable after the warfarin screen — CoQ10 rule."     "Coenzyme Q10"
run_case "Pyridostigmine under Niacin"              CAUGHT 1889 "Acceptable except with mechanical GI/GU obstruction — Pyridostigmine caution." ""
run_case "lowercase aspirin alias under Creatine"   CAUGHT 670  "Acceptable except with aspirin caution."                "Aspirin / NSAIDs"
run_case "spelled multiword under Niacin (phrase)"  CAUGHT 1889 "Acceptable except with Coenzyme Q10 caution."           "Coenzyme Q10"
run_case "prose-form alias under Creatine"          CAUGHT 670  "Acceptable except with NMN/NR caution."                 "NMN / NR"
run_case "SAMe entry casing under CoQ10"            CAUGHT 600  "Acceptable except with SAMe caution."                   "SAMe"
run_case "Iron casing under Creatine"               CAUGHT 670  "Acceptable except with Iron caution."                   "Iron"
run_case "lowercase aspirin under SkQ1 (no baseline)" CAUGHT 2426 "Acceptable except with aspirin caution."              "Aspirin / NSAIDs"
run_case "compound mention under NAC, blessing removed implied" CAUGHT 1847 "Acceptable except with Celecoxib caution." "Celecoxib / Etoricoxib"

# --- pass scenarios (expect pass; documented holes or baselined mentions) ---
run_case "lowercase same (English vs SAMe)"         PASS 600  "Acceptable, the same as any trial."                       ""
run_case "lowercase iron (stopword)"                PASS 670  "Acceptable; iron panels unaffected."                      ""
run_case "5-HTP digit-initial (documented hole)"    PASS 670  "Acceptable except with 5-HTP caution."                    ""
run_case "CoQ10-analogue compound (documented hole)" PASS 670 "Acceptable per the CoQ10-analogue caution."               ""
run_case "warfarin bare under SkQ1 (blessed)"       PASS 2426 "Acceptable; warfarin interaction check first."            ""
run_case "aspirin under Niacin (blessed)"           PASS 1889 "Acceptable; the aspirin screen applies."                  ""

echo "battery: $pass/$total scenarios as expected"
[ "$pass" -eq "$total" ]
