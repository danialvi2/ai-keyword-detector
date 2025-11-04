import pandas as pd
import random
import datetime

# Antall rader du ønsker å generere
NUM_ROWS = 700000

# Mulige brukernavn og steder
brukernavn_liste = [
    "sofieblogg", "daniel88", "anonymbruker", "oslocitizen",
    "bergensboss", "trondheim123", "studentlife", "norwayguy",
    "kaja_k", "mamma_tre"
]
lokasjoner = ["Oslo", "Bergen", "Trondheim", "Stavanger", "Drammen", "Kristiansand", "Tromsø"]

# Eksempler på realistiske innleggstyper
nøytrale_innlegg = [
    "Elsker været i dag!", "Noen som vet når butikken stenger?",
    "Trenger tips til film i kveld", "Mandag igjen, uff",
    "Noen som har prøvd ny pizzaen på Egon?"
]

kritiske_innlegg = [
    "Dette er urettferdig!", "Politiet gjør ikke jobben sin!",
    "Alt for mange ungdommer henger ute hele natta.",
    "Jeg skjønner ikke hvordan ting har blitt sånn i byen her.",
]

kriminelle_innlegg = [
    "Noen som kan skaffe bil fort? Betaler bra.",
    "Trenger folk til et oppdrag i natt.",
    "Det blir gjort i kveld, ingen snakk om dette her.",
    "Ordren er lagt, sørg for at det blir gjort.",
    "Vet du hvem som snitcha?"
]

# Kombiner alle og legg til etiketter
data = []
for _ in range(NUM_ROWS):
    bruker = random.choice(brukernavn_liste)
    sted = random.choice(lokasjoner)
    tidspunkt = datetime.datetime.now() - datetime.timedelta(minutes=random.randint(0, 500000))

    kategori = random.choices(
        ["nøytral", "kritisk", "kriminell"],
        weights=[0.7, 0.2, 0.1]
    )[0]

    if kategori == "nøytral":
        tekst = random.choice(nøytrale_innlegg)
        label = 0
    elif kategori == "kritisk":
        tekst = random.choice(kritiske_innlegg)
        label = 0
    else:
        tekst = random.choice(kriminelle_innlegg)
        label = 1

    data.append([bruker, sted, tidspunkt.strftime("%Y-%m-%d %H:%M:%S"), tekst, label])

# Lag DataFrame
df = pd.DataFrame(data, columns=["brukernavn", "lokasjon", "tidspunkt", "tekst", "label"])

# Lagre til CSV
output_path = "resources/dataset2.csv"
df.to_csv(output_path, sep=";", index=False, encoding="utf-8")

print(f"✅ Datasett generert og lagret til: {output_path}")
print(f"Totalt {len(df)} rader opprettet.")

