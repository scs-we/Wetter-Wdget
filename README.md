# GlasWetter 2.0 – App und großes Android-Homescreen-Widget

GlasWetter 2.0 ist für ein großes Tablet im Querformat (insbesondere Cozyla Calendar+ 2, 15,6 Zoll) ausgelegt. Die App und das Widget verwenden Live-Daten von Open-Meteo und benötigen weder API-Schlüssel noch GPS-Berechtigung.

## Enthalten

- sichtbare Android-App mit Launcher-Symbol und Live-Wetteransicht
- echtes `AppWidgetProvider`-Homescreen-Widget, für große Querformatflächen optimiert
- kräftiges blaues Design mit großen, eigens erzeugten Wettergrafiken
- laufende große Uhr, deutsches Datum und aktuelle Temperatur
- acht aufeinanderfolgende Stunden mit Temperatur, Wetter und Regenwahrscheinlichkeit
- Vorschau für die nächsten fünf Tage
- manuelle Ortssuche; München ist der sofort funktionierende Startort
- lokaler Cache und Offline-Anzeige
- Aktualisierung alle 30 Minuten (durch Android zeitlich gesteuert) und manuell über `↻`
- stabile persönliche Debug-Signatur, damit spätere GitHub-Actions-Builds als Update installiert werden können

## Warum die App und das Widget jetzt sichtbar sind

Version 2.0 besitzt eine echte `MAIN`/`LAUNCHER`-Activity. Deshalb erscheint **GlasWetter 2.0** auch als App. Der Widget-Receiver ist für die Kommunikation mit OEM-Launchern wie dem Cozyla-Launcher explizit aktiviert/exportiert. Die Erstplatzierung benötigt keine vorgeschaltete Konfigurations-Activity: Das Widget erscheint sofort mit München und der Ort kann danach durch Tippen auf den Ortsnamen geändert werden.

## APK ohne Android Studio bauen

1. Projekt in GitHub hochladen bzw. die Dateien im vorhandenen Repository ersetzen.
2. In GitHub **Actions → GlasWetter 2.0 APK → Run workflow** öffnen.
3. Nach dem grünen Haken unten das Artefakt **GlasWetter-2.0-installierbare-APK** laden.
4. ZIP entpacken und `GlasWetter-2.0.apk` auf dem Cozyla installieren.

Der Workflow installiert JDK, Gradle und Android SDK selbst, baut die APK, prüft die Signatur und veröffentlicht nur die fertige installierbare Datei.

## Installation auf dem Cozyla

1. Eine eventuell vorhandene alte GlasWetter-Version zuerst deinstallieren, wenn Android einen Signaturkonflikt meldet.
2. `GlasWetter-2.0.apk` öffnen und die Installation aus dieser Quelle erlauben.
3. Die App **GlasWetter 2.0** einmal starten. So ist sofort erkennbar, dass die Installation erfolgreich war.
4. Auf dem Startbildschirm lange drücken → **Widgets** → **GlasWetter 2.0 – Großes Wetter**.
5. Widget aufziehen und möglichst groß im Querformat platzieren.
6. Auf den Ortsnamen tippen, um den gewünschten Ort auszuwählen.

## Technische Daten

- Paket: `com.softstar.glaswetter`
- Version: 2.0.0 (VersionCode 20)
- Mindestversion: Android 8.0 / API 26
- Zielversion: Android 16 / API 36
- UI: klassische Android Views und RemoteViews, keine Drittbibliotheken
- Daten: Open-Meteo Forecast- und Geocoding-API
