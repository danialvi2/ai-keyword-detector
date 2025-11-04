# 🔍 Keyword Detection AI — Fullstack Project

Et komplett AI-prosjekt bygget for å identifisere og flagge potensielt skadelige eller mistenkelige innlegg fra sosiale medier.  
Systemet er utviklet for læringsformål og som et realistisk eksempel på et **AI + Spring Boot + SQL**-økosystem.

---

## 🚀 Arkitektur

- **Python (Flask + Scikit-learn)**  
  Trener og kjører en ML-modell (TF-IDF + Logistic Regression) for tekstanalyse.  
  Flask eksponerer et REST-API som Java-backenden kommuniserer med.

- **Java (Spring Boot)**  
  Backend håndterer:
    - Import av generert datasett (fra CSV til PostgreSQL)
    - Kall til AI-API for å analysere tekst og lagre resultater
    - Asynkron prosessering med batcher (10 000 av gangen)
    - REST-endepunkter for analyserte og flaggede innlegg

- **PostgreSQL**  
  Databasen lagrer alle innlegg og analyserte resultater med label, confidence og modellversjon.

---

## 🧠 Databehandling

Datasettet (`dataset.csv`) genereres automatisk i Python og består av:
| Kolonne | Beskrivelse |
|----------|--------------|
| id | Unik ID |
| brukernavn | Brukerens navn |
| lokasjon | Tilfeldig sted |
| tidspunkt | Tidsstempel for innlegget |
| tekst | Simulert innlegg |
| label | 0 = normalt, 1 = mistenkelig |

---

## DatabaseOppsett (PostgreSQL)
Prosjektet bruker to hovedtabeller:

### 1. 'social_media_posts'
Lagrer alle orginale innlegg som skal analyseres

'''Sql
CREATE TABLE social_media_posts(
id SERIAL PRIMARY KEY,
brukernavn VARCHAR(100),
lokasjon VARCHAR(100),
tidspunkt TIMESTAMP NOT NULL,
tekst TEXT NOT NULL
);

### 2. 'analyzed_data'
Lagrer resultatet etter at AI-modellen har analysert teksten.

'''Sql
CREATE TABLE analyzed_data(
id SERIAL PRIMARY KEY,
post_id INT NOT NULL,
CONSTRAINT unique_post_id UNIQUE(post_id),
text TEXT NOT NULL,
label INT NOT NULL,
confidence DOUBLE PRECISION,
model_version VARCHAR(20),
analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

label: 0 = normalt, 1 = mistenklig
confidence: sannsynlighet fra AI-modellen
unique_post_id: hindrer duplikate analyser av samme innlegg

---
## Teknologistack

| Komponent | Teknologi |
|------------|------------|
| **Backend** | Java 17, Spring Boot, JDBC, Async |
| **AI-modell** | Python, Flask, Scikit-learn |
| **Database** | PostgreSQL |
| **Bygg** | Gradle |
| **Verktøy** | IntelliJ IDEA, Postman |

---

## Kjøre prosjektet

### 1. Start AI-server (Python)
Fra `ai-python/`-mappen:
```bash
source venv/bin/activate
python detect_api.py
```

### 2. Starte backend(Java)
Fra rotmappen:
```bash
./gradlew bootRun
```

---

## Endepunkter

| Endpoint                            | Metode | Beskrivelse                              |
| ----------------------------------- | ------ | ---------------------------------------- |
| `/api/ai/analyzeAll`                | POST   | Kjører full analyse av alle poster       |
| `/api/dashboard/`                   | GET    | Oversikt over analysert data             |
| `/api/import`                       | POST   | Importerer datasett fra CSV til database |


---

## Analyseprosess

    1. Import → CSV-data lastes inn i PostgreSQL

    2. Analyse → Spring Boot sender hver tekst til Flask

    3. AI-modell → ML-modellen returnerer label og confidence

    4. Lagring → Resultatet lagres i tabellen analyzed_data

    5. Dashboard → Flaggete innlegg hentes ut via REST-API
    
---

### Ytelse og batch-håndtering

    - Analyserer data i batcher på 10 000 rader for å unngå OutOfMemoryError

    - Etter hver batch tømmes minnet, og offset oppdaters slik at neste batch fortsetter der forrige slapp.
    
    - Bruker NOT EXISTS i SQL for å hoppe over tidligere analyserte rader

    - Robust mot avbrudd: hvis prosessen stoppes, kan den startes igjen uten duplikater.
    
---


Danial Alvi
Developer
  
