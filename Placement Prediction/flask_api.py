# ============================================================
#  flask_api.py
#  A lightweight REST API that:
#    - Loads the trained sklearn model (placement_model.pkl)
#    - Exposes POST /predict  → returns probability + verdict
#    - Exposes GET  /weights  → returns current model weights
#    - Exposes GET  /health   → Spring Boot can ping this
#
#  Run:  python flask_api.py
#  Port: 5000
#
#  Install:  pip install flask flask-cors joblib scikit-learn numpy
# ============================================================

from flask import Flask, request, jsonify
from flask_cors import CORS
import joblib
import numpy as np
import json
import os

app = Flask(__name__)
CORS(app)   # Allow requests from Java (localhost:8011) and HTML

# ─── Load model on startup ────────────────────────────────────────────────────
MODEL_PATH = 'placement_model.pkl'

if not os.path.exists(MODEL_PATH):
    raise FileNotFoundError(
        f"Model file '{MODEL_PATH}' not found.\n"
        "Run train_model.py first to generate it."
    )

bundle  = joblib.load(MODEL_PATH)
model   = bundle['model']
scaler  = bundle['scaler']
FEATURES = bundle['features']

print(f"Model loaded from {MODEL_PATH}")
print(f"Features: {FEATURES}")

# ─── Helper: build feature vector ────────────────────────────────────────────
def build_feature_vector(data: dict) -> np.ndarray:
    """
    Accepts a dict with keys:
      cgpa, internships, projects, branch,
      hasBacklogs (bool), codingTestScore (0-10 or null),
      englishTestScore (0-5 or null)
    Returns a numpy array in the same column order as FEATURES.
    """
    branch = data.get('branch', 'other').lower()

    row = {
        'cgpa':           float(data.get('cgpa', 0)),
        'internships':    int(data.get('internships', 0)),
        'projects':       int(data.get('projects', 0)),
        'has_backlogs':   1 if data.get('hasBacklogs', False) else 0,
        'coding_frac':    (int(data['codingTestScore']) / 10.0)
                          if data.get('codingTestScore') is not None else 0.5,
        'english_frac':   (int(data['englishTestScore']) / 5.0)
                          if data.get('englishTestScore') is not None else 0.5,
        'branch_cse':     1 if branch == 'cse'   else 0,
        'branch_ece':     1 if branch == 'ece'   else 0,
        'branch_mech':    1 if branch == 'mech'  else 0,
        'branch_civil':   1 if branch == 'civil' else 0,
        'branch_other':   1 if branch == 'other' else 0,
    }

    # Build in the exact order the model was trained on
    vec = np.array([[row[f] for f in FEATURES]])
    return vec

def to_verdict(prob_pct: float) -> str:
    if prob_pct >= 65:
        return "LIKELY"
    elif prob_pct >= 40:
        return "MODERATE"
    return "LOW CHANCE"

# ─── Routes ───────────────────────────────────────────────────────────────────

@app.route('/health', methods=['GET'])
def health():
    return jsonify({"status": "ok", "model": MODEL_PATH})


@app.route('/weights', methods=['GET'])
def get_weights():
    """Return current model weights as JSON (used by Java to update frontend)."""
    if not os.path.exists('model_weights.json'):
        return jsonify({"error": "model_weights.json not found, run train_model.py"}), 404
    with open('model_weights.json') as f:
        return jsonify(json.load(f))


@app.route('/predict', methods=['POST'])
def predict():
    """
    Accepts JSON:
    {
      "cgpa": 8.5,
      "internships": 2,
      "projects": 4,
      "branch": "cse",
      "hasBacklogs": false,
      "codingTestScore": 7,    // optional, null if not taken
      "englishTestScore": 4    // optional, null if not taken
    }

    Returns:
    {
      "probability": 82.34,
      "verdict": "LIKELY",
      "confidence": "high"
    }
    """
    data = request.get_json(force=True)

    # Validate required fields
    required = ['cgpa', 'internships', 'projects', 'branch', 'hasBacklogs']
    missing = [k for k in required if k not in data]
    if missing:
        return jsonify({"error": f"Missing fields: {missing}"}), 400

    # Build feature vector and scale
    X = build_feature_vector(data)
    X_scaled = scaler.transform(X)

    # Predict
    prob = float(model.predict_proba(X_scaled)[0][1])
    prob_pct = round(prob * 100, 2)
    verdict = to_verdict(prob_pct)
    confidence = "high" if prob_pct >= 70 or prob_pct <= 30 else "medium"

    return jsonify({
        "probability": prob_pct,
        "verdict":     verdict,
        "confidence":  confidence
    })


@app.route('/predict/batch', methods=['POST'])
def predict_batch():
    """
    Accepts a JSON array of student objects.
    Returns array of predictions.
    """
    records = request.get_json(force=True)
    if not isinstance(records, list):
        return jsonify({"error": "Expected a JSON array"}), 400

    results = []
    for i, data in enumerate(records):
        try:
            X = build_feature_vector(data)
            X_scaled = scaler.transform(X)
            prob_pct = round(float(model.predict_proba(X_scaled)[0][1]) * 100, 2)
            results.append({
                "index":       i,
                "probability": prob_pct,
                "verdict":     to_verdict(prob_pct)
            })
        except Exception as e:
            results.append({"index": i, "error": str(e)})

    return jsonify(results)


if __name__ == '__main__':
    print("\nFlask ML API running on http://localhost:5000")
    print("Endpoints:")
    print("  GET  /health          — ping check")
    print("  GET  /weights         — current model weights")
    print("  POST /predict         — predict one student")
    print("  POST /predict/batch   — predict multiple students\n")
    app.run(host='0.0.0.0', port=5000, debug=False)