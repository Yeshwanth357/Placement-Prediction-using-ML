# ============================================================
#  update_html_weights.py
#  After training, run this script to automatically replace
#  the hard-coded weights in your index.html with the
#  real trained weights from model_weights.json
#
#  Usage:
#    python update_html_weights.py index.html
#    (creates index_updated.html with new weights)
# ============================================================

import json
import sys
import re
import os

HTML_FILE   = sys.argv[1] if len(sys.argv) > 1 else 'model.html'
WEIGHT_FILE = 'model_weights.json'
OUT_FILE    = HTML_FILE.replace('.html', '_updated.html')

if not os.path.exists(WEIGHT_FILE):
    print(f"ERROR: {WEIGHT_FILE} not found. Run train_model.py first.")
    sys.exit(1)

if not os.path.exists(HTML_FILE):
    print(f"ERROR: {HTML_FILE} not found.")
    sys.exit(1)

with open(WEIGHT_FILE, encoding='utf-8') as f:
    w = json.load(f)

# Build the replacement weights JS block
new_weights_block = f"""  const weights = {{
    bias:           {w['bias']},
    cgpa:           {w['cgpa']},
    internships:    {w['internships']},
    projects:       {w['projects']},
    branch_cse:     {w['branch_cse']},
    branch_ece:     {w['branch_ece']},
    branch_mech:    {w['branch_mech']},
    branch_civil:   {w['branch_civil']},
    branch_other:   {w['branch_other']},
    backlog_penalty:{w['backlog_penalty']},
    codingTest:     {w['codingTest']},
    englishTest:    {w['englishTest']}
  }};"""

with open(HTML_FILE, encoding='utf-8') as f:
    html = f.read()

# Replace the existing weights block
pattern = r'const weights\s*=\s*\{[^}]+\};'
new_html, count = re.subn(pattern, new_weights_block.strip(), html, flags=re.DOTALL)

if count == 0:
    print("WARNING: Could not find 'const weights = {...}' block in HTML.")
    print("Copy the following into your HTML manually:")
    print(new_weights_block)
else:
    with open(OUT_FILE, 'w', encoding='utf-8') as f:
        f.write(new_html)
    print(f"✅ Updated weights written to: {OUT_FILE}")
    print(f"\nNew weights applied:")
    for k, v in w.items():
        if not k.startswith('_'):
            print(f"  {k:20s}: {v}")
    print(f"\nModel accuracy: {w.get('_accuracy_pct', '?')}%")
    print(f"AUC score     : {w.get('_auc', '?')}")