# ============================================================
#  train_model.py
#  Run this file to train the logistic regression model.
#  It will:
#    1. Generate / load student training data
#    2. Train a LogisticRegression model using scikit-learn
#    3. Print accuracy, classification report, confusion matrix
#    4. Export weights to:
#         - model_weights.json  (for the HTML frontend)
#         - model_weights.txt   (for easy reading)
#         - placement_model.pkl (the full saved model)
#
#  Install dependencies first:
#    pip install scikit-learn pandas numpy joblib matplotlib seaborn
# ============================================================

import numpy as np
import pandas as pd
import json
import joblib
import warnings
warnings.filterwarnings('ignore')

from sklearn.linear_model import LogisticRegression
from sklearn.model_selection import train_test_split, cross_val_score, StratifiedKFold
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import (
    accuracy_score, precision_score, recall_score,
    f1_score, confusion_matrix, classification_report, roc_auc_score
)

# ─── 1. Generate synthetic training dataset ───────────────────────────────────
# This simulates 2000 student records. Replace this section with
# your real CSV data if you have it:
#   df = pd.read_csv('students.csv')

df = pd.read_excel('Student_Placement_Dataset.xlsx', header=1)

# Rename columns to match expected names
column_mapping = {
    'Branch': 'branch',
    'CGPA': 'cgpa',
    'Internships': 'internships',
    'Projects': 'projects',
    'Backlogs': 'has_backlogs',
    'Coding Score\n(0-10)': 'coding_score',
    'English Score\n(0-5)': 'english_score',
    'Placed': 'placed'
}
df = df.rename(columns=column_mapping)

# Convert 'Yes'/'No' to 1/0 for placed column
df['placed'] = df['placed'].map({'Yes': 1, 'No': 0})

# Convert backlogs to numeric (assuming 'Yes' means has backlogs)
df['has_backlogs'] = df['has_backlogs'].map({'Yes': 1, 'No': 0}).fillna(0)

# Ensure all branch columns exist even if not in sample
for b in ['branch_cse', 'branch_ece', 'branch_mech', 'branch_civil', 'branch_other']:
    if b not in df.columns:
        df[b] = 0

# Normalise test scores to [0,1] to match frontend fractions
df['coding_frac']  = df['coding_score']  / 10.0
df['english_frac'] = df['english_score'] / 5.0

FEATURES = [
    'cgpa', 'internships', 'projects',
    'has_backlogs',
    'coding_frac', 'english_frac',
    'branch_cse', 'branch_ece', 'branch_mech', 'branch_civil', 'branch_other'
]

X = df[FEATURES].values
y = df['placed'].values

# ─── 3. Train / test split ────────────────────────────────────────────────────
X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42, stratify=y
)
print(f"\nTrain: {len(X_train)} rows  |  Test: {len(X_test)} rows")

# ─── 4. Scale features ────────────────────────────────────────────────────────
scaler = StandardScaler()
X_train_sc = scaler.fit_transform(X_train)
X_test_sc  = scaler.transform(X_test)

# ─── 5. Train the model ───────────────────────────────────────────────────────
model = LogisticRegression(
    C=1.0,              # inverse of regularisation strength
    max_iter=1000,
    random_state=42,
    solver='lbfgs'
)
model.fit(X_train_sc, y_train)

# ─── 6. Evaluate ──────────────────────────────────────────────────────────────
y_pred = model.predict(X_test_sc)
y_prob = model.predict_proba(X_test_sc)[:, 1]

acc  = accuracy_score(y_test, y_pred)
prec = precision_score(y_test, y_pred)
rec  = recall_score(y_test, y_pred)
f1   = f1_score(y_test, y_pred)
auc  = roc_auc_score(y_test, y_prob)
cm   = confusion_matrix(y_test, y_pred)

print("\n─── Test Set Metrics ──────────────────────────────────")
print(f"  Accuracy  : {acc*100:.2f}%")
print(f"  Precision : {prec*100:.2f}%")
print(f"  Recall    : {rec*100:.2f}%")
print(f"  F1-Score  : {f1*100:.2f}%")
print(f"  ROC-AUC   : {auc:.4f}")
print("\n─── Confusion Matrix ──────────────────────────────────")
print(f"  True Positive  (TP): {cm[1][1]}")
print(f"  True Negative  (TN): {cm[0][0]}")
print(f"  False Positive (FP): {cm[0][1]}")
print(f"  False Negative (FN): {cm[1][0]}")
print("\n─── Classification Report ─────────────────────────────")
print(classification_report(y_test, y_pred, target_names=['Not Placed', 'Placed']))

# 5-Fold cross validation
cv = StratifiedKFold(n_splits=5, shuffle=True, random_state=42)
cv_scores = cross_val_score(model, X_train_sc, y_train, cv=cv, scoring='accuracy')
print("─── 5-Fold Cross Validation ───────────────────────────")
for i, s in enumerate(cv_scores):
    print(f"  Fold {i+1}: {s*100:.2f}%")
print(f"  Mean  : {cv_scores.mean()*100:.2f}%  ±  {cv_scores.std()*100:.2f}%")

# ─── 7. Extract weights ───────────────────────────────────────────────────────
# The logistic regression equation is:
#   z = bias + w1*cgpa + w2*internships + ...
# We extract these coefficients so the frontend JS can compute z directly.

# Un-scale the coefficients back to original feature space
# w_orig = w_scaled / std,  bias_orig = bias_scaled - sum(w_orig * mean)
coef_scaled = model.coef_[0]          # shape: (n_features,)
bias_scaled = model.intercept_[0]

w_orig = coef_scaled / scaler.scale_
b_orig = bias_scaled - np.sum(w_orig * scaler.mean_)

# Map back to named weights
feature_names = FEATURES
w = dict(zip(feature_names, w_orig))

weights_out = {
    "bias":           round(float(b_orig), 6),
    "cgpa":           round(float(w['cgpa']), 6),
    "internships":    round(float(w['internships']), 6),
    "projects":       round(float(w['projects']), 6),
    "backlog_penalty":round(float(w['has_backlogs']), 6),
    "codingTest":     round(float(w['coding_frac']), 6),
    "englishTest":    round(float(w['english_frac']), 6),
    "branch_cse":     round(float(w['branch_cse']), 6),
    "branch_ece":     round(float(w['branch_ece']), 6),
    "branch_mech":    round(float(w['branch_mech']), 6),
    "branch_civil":   round(float(w['branch_civil']), 6),
    "branch_other":   round(float(w['branch_other']), 6),
    # Metadata
    "_accuracy_pct":  round(acc * 100, 2),
    "_auc":           round(auc, 4),
    "_trained_on":    len(df),
    "_features":      FEATURES
}

print("\n─── Trained Weights (replace in frontend JS) ──────────")
for k, v in weights_out.items():
    if not k.startswith('_'):
        print(f"  {k:20s}: {v}")

# ─── 8. Save outputs ──────────────────────────────────────────────────────────

# 8a. JSON weights — used by frontend HTML and Java API
with open('model_weights.json', 'w') as f:
    json.dump(weights_out, f, indent=2)
print("\n✅ Saved: model_weights.json")

# 8b. Human-readable weights
with open('model_weights.txt', 'w') as f:
    f.write("Placement Predictor — Trained Logistic Regression Weights\n")
    f.write("=" * 60 + "\n\n")
    f.write(f"Training samples : {len(df)}\n")
    f.write(f"Test Accuracy    : {acc*100:.2f}%\n")
    f.write(f"ROC-AUC          : {auc:.4f}\n\n")
    f.write("Weights (copy into JS weights object):\n\n")
    for k, v in weights_out.items():
        if not k.startswith('_'):
            f.write(f"  {k:20s}: {v}\n")
print("✅ Saved: model_weights.txt")

# 8c. Full sklearn model + scaler (for the Flask API)
joblib.dump({'model': model, 'scaler': scaler, 'features': FEATURES}, 'placement_model.pkl')
print("✅ Saved: placement_model.pkl")

print("\n" + "=" * 60)
print("  Training complete! Next steps:")
print("  1. Copy model_weights.json values into index.html")
print("  2. Run flask_api.py to serve predictions via REST")
print("  3. Point Java backend to http://localhost:5000/predict")
print("=" * 60)