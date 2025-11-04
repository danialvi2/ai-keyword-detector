from flask import Flask, request, jsonify
import joblib
import pandas as pd
import datetime


print("detect_api.py starter opp...")

app = Flask (__name__)

#Laste inn modellen
model = joblib.load("resources/model.pkl")
vectorizer = joblib.load("resources/vectorizer.pkl")
MODEL_VERSION = "v1.0"

@app.route("/detect", methods=["POST"])
def detect():
    data = request.get_json()
    text = data.get("text", "")

    if not text.strip():
        return jsonify({"error":"Missing text"}), 400

    X_vec = vectorizer.transform([text])
    prediction = model.predict(X_vec)[0]
    proba = model.predict_proba(X_vec)[0][prediction]

    result = {
        "label":int(prediction),
        "confidence":round(float(proba),3),
        "model_version": MODEL_VERSION,
        "timestamp": datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    }

    return jsonify(result)

if __name__=="__main__":
    print("Flask kjører:",__file__)
    app.run(debug=True)