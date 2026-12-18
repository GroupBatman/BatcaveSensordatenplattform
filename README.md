# Batcave Sensor Data Platform

Eine Java-Konsolenanwendung zum Importieren, Vereinheitlichen, Auswerten und Speichern von Sensordaten aus unterschiedlichen Datenquellen. Das Projekt setzt das **Adapter-Pattern** innerhalb einer MVC-orientierten Architektur ein.

## Inhaltsverzeichnis

- [Projektziel](#projektziel)
- [Funktionen](#funktionen)
- [Technologien und Voraussetzungen](#technologien-und-voraussetzungen)
- [Projektstruktur](#projektstruktur)
- [Architektur und Adapter-Pattern](#architektur-und-adapter-pattern)
- [Unterstützte Datenformate](#unterstützte-datenformate)
- [Starten](#starten)
- [Bedienung](#bedienung)
- [Speichern und Laden](#speichern-und-laden)
- [Fehlerbehandlung](#fehlerbehandlung)
- [Dokumentation und Tests](#dokumentation-und-tests)

## Projektziel

Die Anwendung liest Sensordaten aus drei unterschiedlichen Formaten ein. Die Daten werden in ein gemeinsames Messwertmodell überführt, damit sie unabhängig von ihrer ursprünglichen Quelle ausgewertet werden können.

Das Adapter-Pattern löst dabei das Problem unterschiedlicher Datenstrukturen: Die Fachlogik muss nicht wissen, ob ein Messwert aus einer CSV-, JSON- oder proprietären Textdatei stammt.

## Funktionen

- Import von CSV-, JSON- und proprietären TXT-Dateien
- Umwandlung aller Eingaben in ein gemeinsames `Measurement`-Modell
- Speicherung von Temperatur in Grad Celsius und Luftfeuchtigkeit in Prozent
- Anzeige der jeweils neuesten gültigen Messwerte pro Sensor und Messgröße
- Berechnung von Minimum, Maximum, Durchschnitt und Anzahl je Messgröße
- Erkennung und Protokollierung ungültiger Messwerte
- Speicherung und erneutes Laden der Messwerte über CSV
- Bedienung über eine Konsolenoberfläche

## Technologien und Voraussetzungen

| Technologie | Verwendung |
|---|---|
| Java 17 | Programmiersprache und Laufzeit |
| Maven | Build-Verwaltung und Abhängigkeiten |
| Jackson Databind 2.18.2 | Einlesen der JSON-Dateien |
| Java NIO | Dateioperationen |

Voraussetzungen:

- Installiertes JDK 17 oder neuer
- Installiertes Maven 3.x
- Für den erstmaligen Maven-Build eine Internetverbindung, damit Maven die benötigten Abhängigkeiten herunterladen kann

## Projektstruktur

```text
BatcaveSensordatenplattform/
├── pom.xml
├── README.md
├── ANFORDERUNGSLISTE.md
├── data/
│   ├── sensors.csv
│   ├── sensors.json
│   ├── sensors.txt
│   └── measurements.csv          # wird beim Speichern erzeugt
├── logs/
│   └── import-errors.log         # wird bei Importfehlern erzeugt
└── src/
    └── main/
        └── java/
            └── batcaveSensor/
                ├── Main.java
                ├── controller/
                │   ├── Constants.java
                │   └── MeasurementController.java
                ├── models/
                │   ├── adapters/
                │   ├── dtos/
                │   ├── repositorys/
                │   ├── services/
                │   └── sources/
                └── view/
                    └── ConsoleView.java
```

### Packages

| Package | Aufgabe |
|---|---|
| `batcaveSensor` | Einstiegspunkt und Zusammenbau der Anwendung |
| `batcaveSensor.controller` | Konsolenaktionen koordinieren und zentrale Konstanten bereitstellen |
| `batcaveSensor.models.adapters` | Einheitliche Schnittstelle und konkrete Adapter |
| `batcaveSensor.models.dtos` | Einheitliche Messwert- und Statistikobjekte |
| `batcaveSensor.models.repositorys` | Speichern und Laden der Messwerte |
| `batcaveSensor.models.services` | Importkoordination, Auswertung und Fehlerprotokollierung |
| `batcaveSensor.models.sources` | Rohdaten lesen und formatspezifisch parsen |
| `batcaveSensor.view` | Konsolenein- und -ausgabe |

Der Package-Name `repositorys` entspricht dem aktuellen Quellcode und wird deshalb hier genauso geschrieben.

## Architektur und Adapter-Pattern

### Adapter-Pattern

Die drei Adapter implementieren das gemeinsame Interface `MeasurementSource`:

- `CsvMeasurementAdapter`
- `JsonMeasurementAdapter`
- `ProprietaryMeasurementAdapter`

Jeder Adapter erhält eine `DataSource` zum Lesen der Rohdaten und einen `MeasurementParser` zum Interpretieren des jeweiligen Formats. Er gibt anschließend eine Liste einheitlicher `Measurement`-Objekte zurück.

Der `ImportService` arbeitet gegen `MeasurementSource` und muss die konkreten Eingabeformate nicht kennen. Dadurch kann eine weitere Datenquelle ergänzt werden, ohne die statistische Fachlogik umzuschreiben.

### MVC-Aufteilung

- **Model:** Messwertobjekte, Parser, Adapter, Services und Repository. Hier befinden sich Datenverarbeitung und Fachlogik.
- **View:** `ConsoleView` zeigt das Menü, nimmt Eingaben entgegen und stellt Ergebnisse dar.
- **Controller:** `MeasurementController` nimmt Menüaktionen entgegen und ruft die passenden Model-Komponenten auf.
- **Main:** Erzeugt die Komponenten und verbindet sie als Composition Root.



## Daten laden

Die Dateipfade werden zentral in `controller/Constants.java` festgelegt. Standardmäßig erwartet die Anwendung die Dateien relativ zum Projekt- bzw. Arbeitsverzeichnis:

- `data/sensors.csv`
- `data/sensors.json`
- `data/sensors.txt`

### CSV

Erwartete Spaltenüberschriften:

```text
sensor;timestamp;temp_c;humidity_pct
```

Beispiel:

```text
sensor;timestamp;temp_c;humidity_pct
ALT-1;2026-11-17T10:00:00;21.5;48
ALT-1;2026-11-17T10:05:00;22.1;47
ALT-1;2026-11-17T10:10:00;FEHLER;46
```


### JSON

Erwartet wird ein JSON-Array mit `deviceId`, `time` und einem `measurements`-Objekt:

```json
[
  {
    "deviceId": "NEW-7",
    "time": "2026-11-17T10:00:00",
    "measurements": {
      "temperatureKelvin": 294.65,
      "humidityFraction": 0.5
    }
  }
]
```

### Proprietäres TXT-Format

Jede Zeile enthält Sensor-ID, Zeitstempel, Temperatur und Luftfeuchtigkeit, getrennt durch `|`:

```text
ESP32|2026-11-17T10:00:00|T=23.4|H=44
ESP32|2026-11-17T10:05:00|T=23.8|H=43
ESP32|2026-11-17T10:10:00|T=INVALID|H=43
```

### Einheitliches Messwertmodell

Jede einzelne Messgröße wird als eigenes `Measurement`-Objekt gespeichert. Ein Objekt enthält:

- `timestamp`: Zeitpunkt der Messung (`LocalDateTime`)
- `sensorId`: Kennung des Sensors
- `measurementType`: `TEMPERATURE_C` oder `HUMIDITY_PERCENT`
- `value`: numerischer Messwert

## Bedienung

Nach dem Start erscheint ein Konsolenmenü:

| Eingabe | Aktion |
|---:|---|
| 1 | CSV importieren |
| 2 | JSON importieren |
| 3 | Proprietäre TXT-Datei importieren |
| 4 | Aktuelle Messwerte anzeigen |
| 5 | Statistiken anzeigen |
| 6 | Messwerte speichern |
| 7 | Gespeicherte Messwerte laden |
| 0 | Anwendung beenden |

Die aktuellen Messwerte werden je Kombination aus Sensor-ID und Messgrößentyp ermittelt. Es wird jeweils der zeitlich neueste **gültige** Messwert angezeigt.

Die Statistik wird je Messgrößentyp über alle derzeit verwalteten Messwerte berechnet. Angezeigt werden Minimum, Maximum, Durchschnitt und Anzahl.

## Speichern und Laden

Die Persistenz wird über das Interface `MeasurementRepository` abstrahiert. Die aktuelle Implementierung heißt `CsvMeasurementRepository`.

- Speicherdatei: `data/measurements.csv`
- Das Speichern überschreibt die bisherige Speicherdatei mit dem aktuellen Datenbestand.
- Das Laden liest die Datei erneut ein und ersetzt den momentan im `MeasurementService` verwalteten Datenbestand.

Die Persistenzdatei wird bei Bedarf automatisch erzeugt. Der übergeordnete Ordner wird ebenfalls angelegt.

## Fehlerbehandlung

Ungültige Zeitstempel, fehlerhafte Datensatzstrukturen und nicht numerische bzw. unzulässige Messwerte werden protokolliert. Ein ungültiger Temperaturwert verhindert nicht, dass die gültige Luftfeuchtigkeit desselben Datensatzes übernommen wird (und umgekehrt).

Die Fehlerdatei lautet:

```text
logs/import-errors.log
```

Die Logdatei und ihr übergeordneter Ordner werden bei Bedarf angelegt. Fehler beim Lesen einer Quelldatei werden dem Benutzer über die Konsolenoberfläche gemeldet.

