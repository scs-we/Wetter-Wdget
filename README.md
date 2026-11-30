# GlasWetter – Android-Widget

Ein eigenständiges, transparentes Wetter-Widget ohne GPS-Berechtigung. Der Ort wird bei der Platzierung manuell gesucht.

## Funktionsumfang 1.0

- aktuelles Wetter, Temperatur, Tagesmaximum/-minimum und gefühlte Temperatur
- kompakte Vorschau für die nächsten fünf Tage
- halbtransparentes Glas-Design mit abgerundeten Ecken
- manuelle Ortssuche nach Name oder Postleitzahl
- mehrere Widgets mit jeweils eigenem Ort
- Aktualisierung durch Android etwa stündlich sowie manuell über `↻`
- lokaler Cache; bei fehlendem Netz wird der letzte Stand angezeigt
- kein Konto, keine Werbung, keine Analysefunktionen und keine Standortberechtigung

## Datenquelle

Geocoding und Vorhersage kommen von Open-Meteo. Für die vorgesehene persönliche, nicht-kommerzielle Nutzung ist kein API-Schlüssel nötig. Im Widget ist die Datenquelle sichtbar angegeben.

## Bauen

Voraussetzungen: Android Studio mit Android SDK 36 oder JDK 17 + Gradle 8.13 + Android SDK 36.

```bash
gradle :app:assembleDebug
```

Die installierbare Datei liegt danach unter:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Alternativ kann der enthaltene GitHub-Workflow **Android APK** manuell gestartet werden. Er erzeugt `GlasWetter-debug-apk` als herunterladbares Build-Artefakt.

## Installation und Einrichtung

1. APK auf das Android-Gerät übertragen und installieren. Bei Bedarf die Installation aus dieser Quelle einmalig erlauben.
2. Auf dem Startbildschirm lange drücken und **Widgets** öffnen.
3. **GlasWetter Widget** auswählen und auf den Startbildschirm ziehen.
4. Ort oder Postleitzahl suchen und das passende Ergebnis antippen.
5. Auf den Ortsnamen tippen, um den Ort später zu ändern; mit `↻` werden Daten sofort neu geladen.

## Technische Hinweise

- Paketname: `com.softstar.glaswetter`
- Mindestversion: Android 8.0 (API 26)
- Zielversion: Android 16 / API 36
- Das Widget verwendet klassische `RemoteViews`, damit keine zusätzliche UI-Bibliothek erforderlich ist.
- Android entscheidet letztlich, wann periodische Hintergrundaktualisierungen ausgeführt werden. Die manuelle Aktualisierung bleibt jederzeit verfügbar.
