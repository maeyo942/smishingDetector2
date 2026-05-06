"""
train_model.py
==============
Retrain the smishing detection model on new data and export
weights as smishing_model.json for embedding in the Android app.

Usage:
    python train_model.py --data bongo_scam.csv --output smishing_model.json

Requirements:
    pip install pandas scikit-learn
"""

import argparse
import json
import re
import sys

import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import classification_report, accuracy_score
from sklearn.model_selection import cross_val_score, train_test_split
from sklearn.pipeline import Pipeline


# ── Text preprocessing ────────────────────────────────────────────────────────

def clean_text(text: str) -> str:
    """Normalise SMS text for feature extraction."""
    text = str(text).lower()
    text = re.sub(r'\d{10,}', 'PHONENUMBER', text)   # long digit strings → token
    text = re.sub(r'http\S+', 'URL', text)            # URLs → token
    text = re.sub(r'\s+', ' ', text)
    return text.strip()


# ── Training ──────────────────────────────────────────────────────────────────

def train(data_path: str, output_path: str) -> None:
    print(f"[1/5] Loading data from {data_path} ...")
    df = pd.read_csv(data_path)
    df.columns = df.columns.str.strip()

    # Support 'Category'/'Sms' or 'label'/'text' column names
    if 'Category' in df.columns and 'Sms' in df.columns:
        df = df.rename(columns={'Category': 'label', 'Sms': 'text'})
    elif 'label' not in df.columns or 'text' not in df.columns:
        sys.exit("ERROR: CSV must have columns 'Category'+'Sms' or 'label'+'text'")

    df = df.dropna(subset=['label', 'text'])
    df['label_int'] = (df['label'].str.lower() == 'scam').astype(int)
    df['clean'] = df['text'].apply(clean_text)

    print(f"      Rows: {len(df)}  |  scam: {df['label_int'].sum()}  |  safe: {(1 - df['label_int']).sum()}")

    X, y = df['clean'].values, df['label_int'].values
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=42, stratify=y
    )

    print("[2/5] Training TF-IDF + Logistic Regression pipeline ...")
    pipe = Pipeline([
        ('tfidf', TfidfVectorizer(ngram_range=(1, 2), max_features=3000, sublinear_tf=True)),
        ('clf',   LogisticRegression(C=1.0, max_iter=1000, class_weight='balanced'))
    ])
    pipe.fit(X_train, y_train)

    print("[3/5] Evaluating ...")
    y_pred = pipe.predict(X_test)
    print(f"      Test accuracy : {accuracy_score(y_test, y_pred):.4f}")
    print(classification_report(y_test, y_pred, target_names=['safe', 'scam']))

    cv_f1 = cross_val_score(pipe, X, y, cv=5, scoring='f1')
    print(f"      5-fold F1     : {cv_f1.mean():.4f} ± {cv_f1.std():.4f}")

    print("[4/5] Exporting model weights ...")
    vectorizer = pipe.named_steps['tfidf']
    clf        = pipe.named_steps['clf']

    model_data = {
        'vocabulary':    {k: int(v) for k, v in vectorizer.vocabulary_.items()},
        'idf':           [float(x)  for x in vectorizer.idf_],
        'feature_names': vectorizer.get_feature_names_out().tolist(),
        'coef':          [float(x)  for x in clf.coef_[0]],
        'intercept':     float(clf.intercept_[0]),
        'ngram_range':   list(vectorizer.ngram_range),
        'max_features':  int(vectorizer.max_features),
    }

    with open(output_path, 'w', encoding='utf-8') as f:
        json.dump(model_data, f, ensure_ascii=False)

    print(f"[5/5] Saved → {output_path}  ({len(model_data['vocabulary'])} features)")
    print()
    print("Next step: copy smishing_model.json to")
    print("  app/src/main/assets/smishing_model.json")
    print("then rebuild the Android app.")


# ── Quick smoke test ──────────────────────────────────────────────────────────

def smoke_test(pipe) -> None:
    samples = [
        ("Pesa itume kwenye namba hii 0657538690",            "SCAM"),
        ("Habari yako rafiki, tutaonana kesho",               "SAFE"),
        ("Umeshinda mkopo wa shilingi 500000 tuma namba yako","SCAM"),
        ("Watoto wanapenda sana zawadi ulizowaletea",         "SAFE"),
    ]
    print("\nSmoke test:")
    for text, expected in samples:
        pred  = pipe.predict([clean_text(text)])[0]
        prob  = pipe.predict_proba([clean_text(text)])[0][1]
        label = "SCAM" if pred else "SAFE"
        ok    = "✓" if label == expected else "✗"
        print(f"  {ok} [{label}] {prob:.2f}  {text[:60]}")


# ── CLI ───────────────────────────────────────────────────────────────────────

if __name__ == '__main__':
    parser = argparse.ArgumentParser(description='Train smishing detection model')
    parser.add_argument('--data',   default='bongo_scam.csv',      help='Path to CSV dataset')
    parser.add_argument('--output', default='smishing_model.json', help='Output JSON model path')
    args = parser.parse_args()
    train(args.data, args.output)
