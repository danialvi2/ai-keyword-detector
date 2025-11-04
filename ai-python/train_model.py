import pandas as pd
from sklearn.model_selection import train_test_split
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import classification_report, accuracy_score
from datetime import datetime
import joblib

# Lese datasettet
print("Leser datasett...")
df = pd.read_csv("resources/dataset2.csv", sep=";")

#Sjekke at kolonner finnes
assert "tekst" in df.columns and "label" in df.columns, "Kolonner 'tekst' og 'label' mangler"

#Split test
X_train, X_test, y_train, y_test = train_test_split(df["tekst"], df["label"], test_size=0.2, random_state=42)

#Vektorisere tekst
print("Lager TF-IDF vektorisering...")
vectorizer = TfidfVectorizer(max_features=5000,
                             ngram_range=(1,2))
X_train_vec = vectorizer.fit_transform(X_train)
X_test_vec = vectorizer.transform(X_test)

#Trene modellen
print("Trener Logistic Regression...")
model = LogisticRegression(max_iter=1000)
model.fit(X_train_vec, y_train)

#Evualering
y_pred = model.predict(X_test_vec)
print("\n Klassifikasjonsrapport:\n",
      classification_report(y_test, y_pred))
print("Accuracy:", round(accuracy_score(y_test, y_pred)*100,2),"%")

#Lagre modellen og vektorisering
joblib.dump(model, "resources/model.pkl")
joblib.dump(vectorizer, "resources/vectorizer.pkl")
print("Modell og vectorizer lagret i resources/")

#Logging av treningsresultat
log_entry=(
    f"\n[{datetime.now().strftime('%Y-%m-%d %H:%M:%S')}]\n"
    f"Dataset size: {len(df)}\n"
    f"Features: {len(vectorizer.get_feature_names_out())}\n"
    f"Accuracy: {round(accuracy_score(y_test, y_pred)*100,2)}%\n"
    f"Saved model: resources/model.pkl\n"
)

with open("resources/train_log.txt", "a", encoding="UTF-8") as log_file:
    log_file.write(log_entry)

    print("Treningslogg oppdatert: resources/train_log.txt")

