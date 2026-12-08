#!/usr/bin/env python3
from pathlib import Path
import re,sys,xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[1];errors=[]
xml_files=list((root/'app/src/main').rglob('*.xml'))
for path in xml_files:
    try: ET.parse(path)
    except ET.ParseError as exc: errors.append(f"XML ungültig: {path.relative_to(root)}: {exc}")
layout_ids=set()
for path in (root/'app/src/main/res/layout').glob('*.xml'):
    layout_ids.update(re.findall(r'android:id="@\+id/([A-Za-z0-9_]+)"',path.read_text(encoding='utf-8')))
java_text='\n'.join(p.read_text(encoding='utf-8') for p in (root/'app/src/main/java').rglob('*.java'))
used_ids=set(re.findall(r'R\.id\.([A-Za-z0-9_]+)',java_text));missing=sorted(used_ids-layout_ids)
if missing:errors.append('In Java referenzierte, aber nicht angelegte IDs: '+', '.join(missing))
manifest=(root/'app/src/main/AndroidManifest.xml').read_text(encoding='utf-8')
for cls in ('MainActivity','ConfigureActivity','WeatherWidgetProvider'):
    if f'.{cls}' not in manifest or not (root/f'app/src/main/java/com/softstar/glaswetter/{cls}.java').exists():errors.append(f'Manifest-Klasse fehlt: {cls}')
all_text='\n'.join(p.read_text(encoding='utf-8',errors='ignore') for p in root.rglob('*') if p.is_file())
required={'Internet':'android.permission.INTERNET','Launcher':'android.intent.category.LAUNCHER','Widget':'android.appwidget.action.APPWIDGET_UPDATE','Open-Meteo Forecast':'api.open-meteo.com/v1/forecast','Open-Meteo Geocoding':'geocoding-api.open-meteo.com/v1/search','Stundenwerte':'hourly=temperature_2m','Fünf Folgetage':'forecast_days=6','Große Uhr':'android.widget.TextClock'}
for name,needle in required.items():
    if needle not in all_text:errors.append(f'Pflichtmerkmal fehlt: {name}')
for drawable in ('weather_clear_day','weather_clear_night','weather_partly_cloudy','weather_cloudy','weather_cloudy_night','weather_fog','weather_drizzle','weather_rain','weather_showers','weather_snow','weather_thunder'):
    if not (root/f'app/src/main/res/drawable-nodpi/{drawable}.png').exists():errors.append(f'Wettergrafik fehlt: {drawable}')
if errors:
    print('VALIDIERUNG FEHLGESCHLAGEN');[print('-',e) for e in errors];sys.exit(1)
print(f'Projektvalidierung erfolgreich: {len(xml_files)} XML-Dateien, {len(layout_ids)} Layout-IDs, {len(used_ids)} Java-ID-Referenzen')
