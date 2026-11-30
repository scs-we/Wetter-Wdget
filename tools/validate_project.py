#!/usr/bin/env python3
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
errors = []
xml_files = list((root / "app/src/main").rglob("*.xml"))
for path in xml_files:
    try:
        ET.parse(path)
    except ET.ParseError as exc:
        errors.append(f"XML ungültig: {path.relative_to(root)}: {exc}")

layout_ids = set()
for path in (root / "app/src/main/res/layout").glob("*.xml"):
    text = path.read_text(encoding="utf-8")
    layout_ids.update(re.findall(r'android:id="@\+id/([A-Za-z0-9_]+)"', text))

java_text = "\n".join(p.read_text(encoding="utf-8") for p in (root / "app/src/main/java").rglob("*.java"))
used_ids = set(re.findall(r'R\.id\.([A-Za-z0-9_]+)', java_text))
missing = sorted(used_ids - layout_ids)
if missing:
    errors.append("In Java referenzierte, aber nicht angelegte IDs: " + ", ".join(missing))

manifest = (root / "app/src/main/AndroidManifest.xml").read_text(encoding="utf-8")
for cls in ("ConfigureActivity", "WeatherWidgetProvider"):
    if f'.{cls}' not in manifest or not (root / f"app/src/main/java/com/softstar/glaswetter/{cls}.java").exists():
        errors.append(f"Manifest-Klasse fehlt: {cls}")

required = {
    "INTERNET-Berechtigung": 'android.permission.INTERNET',
    "Widget-Aktualisierung": 'android.appwidget.action.APPWIDGET_UPDATE',
    "Konfigurationsaktivität": 'android.appwidget.action.APPWIDGET_CONFIGURE',
    "Open-Meteo Forecast": 'api.open-meteo.com/v1/forecast',
    "Open-Meteo Geocoding": 'geocoding-api.open-meteo.com/v1/search',
    "Sechs Vorhersagetage": 'forecast_days=6',
}
all_text = "\n".join(p.read_text(encoding="utf-8", errors="ignore") for p in root.rglob("*") if p.is_file())
for name, needle in required.items():
    if needle not in all_text:
        errors.append(f"Pflichtmerkmal fehlt: {name}")

if errors:
    print("VALIDIERUNG FEHLGESCHLAGEN")
    for error in errors:
        print("-", error)
    sys.exit(1)
print(f"Projektvalidierung erfolgreich: {len(xml_files)} XML-Dateien, {len(layout_ids)} Layout-IDs, {len(used_ids)} Java-ID-Referenzen")
