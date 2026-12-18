# Anforderungsliste – Batcave Sensor Data Platform

## Was die Anwendung können muss

- CSV-, JSON- und TXT-Sensordaten einlesen.
- Alle Formate in ein gemeinsames `Measurement`-Modell umwandeln.
- Temperatur einheitlich in °C und Luftfeuchtigkeit in % speichern.
- Die neuesten gültigen Werte pro Sensor und Messgröße anzeigen.
- Minimum, Maximum, Durchschnitt und Anzahl je Messgröße berechnen.
- Fehlerhafte Datensätze erkennen und protokollieren. Gültige Werte aus demselben Datensatz sollen trotzdem übernommen werden.
- Messwerte als CSV speichern und später wieder laden.
- Fachlogik, Oberfläche und Steuerung sauber trennen (MVC).
- Das Adapter-Pattern so einsetzen, dass alle Datenquellen über eine gemeinsame Schnittstelle angesprochen werden.

## Noch offen

- Aussagekräftige automatisierte JUnit-Tests schreiben (mindestens fünf). Sinnvolle Fälle wären die drei Importe, die Umrechnung der Einheiten, die Behandlung ungültiger Werte, die Statistikberechnung sowie das Speichern und Laden.
