# Handoff: TankApp — Android Tank-/Spritpreis-App

## Overview
TankApp ist eine deutsche Android-App mit drei Kernfunktionen:
1. **Spritpreisvergleich** — günstigste Tankstellen in der Nähe finden (Datenquelle: Tankerkönig-API / MTS-K)
2. **Tankbuch** — Tankvorgänge erfassen (Liter, Preis, Kilometerstand) mit automatischer Verbrauchsberechnung
3. **Statistiken** — Monatskosten, Ø Verbrauch, Ø Preis, gefahrene Kilometer

Ein Fahrzeug (kein Multi-Fahrzeug-Support). Zweisprachig: Deutsch (Standard) und Englisch, umschaltbar in den Einstellungen.

## About the Design Files
Die Datei `TankApp Prototype.dc.html` in diesem Bundle ist eine **Design-Referenz in HTML** — ein klickbarer Prototyp, der Aussehen und Verhalten zeigt, KEIN Produktionscode. Aufgabe: Diese Designs in einer echten Android-App nachbauen. Empfohlener Stack (da noch kein Codebase existiert): **Kotlin + Jetpack Compose + Material 3** (alternativ Flutter, falls Cross-Platform gewünscht). Room für lokale Persistenz des Tankbuchs, Retrofit/Ktor für die Tankerkönig-API, DataStore für Einstellungen.

## Fidelity
**High-fidelity.** Farben, Typografie, Abstände, Radien und Copy sind final gemeint und sollen pixelgenau übernommen werden (übersetzt in Compose-Äquivalente).

## Design Tokens
- **Akzent (Primary):** `#0E5F4F` (dunkles Petrol-Grün) · Hover/dunkler: `#0A4A3E`
- **Akzent-Fläche:** `#E5F0EC` · Chart inaktiv: `#CFE0DA`
- **Text primär:** `#17211C` · Text sekundär: `#6B7671` · Text schwach: `#9AA49E`
- **Linien/Borders:** `#ECEFEA` (1.5px) · `#DDE3DD` (Checkbox/Toggle aus)
- **Flächen:** Weiß `#FFFFFF`, Karten-Hover `#FAFBF9`, Soft-Grau `#F3F6F3`
- **Warnung (geschlossen):** Text `#B4552D` auf `#F7E8E0`
- **Favorit-Stern:** `#E8A33D`
- **Snackbar:** `#17211C`, Icon-Häkchen `#7BC9AE`
- **Map:** Fläche `#EAEFE9`, Straßen `#FFFFFF`, Blöcke `#DFE8DE`, Wasser `#D4E4EE`, Nutzerposition `#2A78D6`
- **Schrift:** Manrope (400/500/600/700/800). Titel 22px/800, Kartenwert 19–22px/800, Preis groß 40px/800, Body 13–15px, Labels 11–12px/600–700.
- **Radien:** Cards 16px, große Karten/Panels 20px, Buttons pill (26px bei 52px Höhe), Chips 17px, Bottom Sheet 24px oben.
- **Buttons:** Primär 52px hoch, `#0E5F4F`, weißer Text 15px/700. Disabled: `#E4E9E4` / Text `#9AA49E`.

## Screens / Views

### 1. Onboarding (3 Schritte)
- Schritt 1: Zapfsäulen-Icon in 76px-Kachel (`#0E5F4F`, Radius 22), Titel „Willkommen bei TankApp", Subline. 
- Schritt 2: Fahrzeugkarte („VW Golf 1.5 TSI · 50 l") + Kraftstoff-Chips (Super E5 / Super E10 / Diesel), Auswahl setzt Standard-Kraftstoff. Darunter Eingabefeld „Dein Name“ (für die Begrüßung).
- Schritt 3: Standort-Icon, Erklärung zur Standortfreigabe + Hinweis auf Tankerkönig-API. **Hier echte Runtime-Permission (ACCESS_FINE_LOCATION) anfragen.**
- Unten: Fortschritts-Dots (aktiv 22×7px Pill `#0E5F4F`), Primärbutton „Weiter" → „Los geht's", oben rechts „Überspringen".

### 2. Home / Start
- **Tankempfehlungs-Karte** (unter der Best-Preis-Karte): Blitz-Icon in 42px-Kachel. Verdikt „Jetzt tanken“ (grün `#0E5F4F`/`#E5F0EC`) oder „Lieber warten“ (orange-rot `#B4552D`/`#F7E8E0`) + Begründung („X,X ct unter/über dem 7-Tage-Schnitt“). Logik: aktueller Bestpreis vs. 7-Tage-Durchschnitt (Schwelle −0,3 ct).
- **Werbe-Platzhalter**: gestrichelte Kachel 56px hoch, Label „ANZEIGE“ + „Werbeplatz · Banner 320×50“. In echt: AdMob Banner. Gleiche Platzhalter auch oben in der Tankstellen-Liste und unten in der Statistik.
- Header: Begrüßung klein grau (personalisiert: „Guten Morgen, {Name}“, Name aus Onboarding/Einstellungen), „TankApp" 22px/800, rechts runder Settings-Button (42px, Border).
- **Best-Preis-Karte** (`#0E5F4F`, Radius 20): Label „GÜNSTIGSTE IN DER NÄHE", Kraftstoff-Badge, Preis 40px mit hochgestellter dritter Nachkommastelle (z.B. 1,71⁹), Marke + Straße, Entfernung rechts. Tap → Tankstellen-Liste.
- **3 Quick-Stat-Kacheln** (Grid 1:1:1): Ø Verbrauch (l/100 km), Ausgaben diesen Monat, zuletzt gezahlter Literpreis.
- **Letzte Tankungen** (3 Einträge): Marken-Initialen-Avatar (42px, `#F3F6F3`), Marke, Datum · Liter, rechts Gesamtbetrag + Verbrauch. „Alle ansehen" → Statistik.

### 3. Tankstellen (Liste)
- Kraftstoff-Chips (E5/E10/Diesel) + Sortier-Toggle (Preis ↔ Entfernung).
- Zeile: Marke fett + Offen/Geschlossen-Badge, Straße · Entfernung, Preis 20px/800 (günstigster geöffneter = grün `#0E5F4F`), Favoriten-Stern (Toggle, gefüllt `#E8A33D`).
- Tap auf Zeile → Bottom Sheet (Detail).

### 4. Karte
- Prototyp zeigt stilisierte Platzhalter-Karte. **In echt: Google Maps SDK oder MapLibre/OSM.**
- Preis-Pins (Pill, weiß mit Schatten; ausgewählt `#0E5F4F` mit weißem Text; geschlossene Stationen grau), blauer Nutzerstandort-Punkt.
- Pin-Tap → gleiches Bottom Sheet wie Liste.

### 5. Bottom Sheet: Tankstellen-Detail
- Grabber, Marke 20px/800, Straße · Entfernung, Offen-Badge.
- 3 Preiskacheln (E5 / E10 / Diesel).
- **Preisverlauf-Chart**: Liniendiagramm letzte 7 Tage (solid, `#0E5F4F`) + Prognose nächste Schritte (gestrichelt, `#E8A33D`), Min/Max-Beschriftung, darunter Empfehlungszeile (Punkt + Verdikt + Begründung). Datenquelle in echt: eigene Preis-Historie speichern (Tankerkönig liefert keine Historie — Preise regelmäßig abfragen und lokal/serverseitig loggen); Prognose z.B. über Tageszeitmuster (Preise fallen typisch 18–20 Uhr).
- Buttons: „Route" (Outline, → Google Maps Intent mit geo:-URI) und „Hier getankt" (gefüllt, → Erfassen-Formular mit Station + aktuellem Literpreis vorausgefüllt).
- Scrim: `rgba(23,33,28,0.35)`, Einblendanimation ~220ms von unten.

### 6. Tankung erfassen (FAB „+")
- Felder: Datum (Date Picker), Tankstelle (Dropdown), Kraftstoff-Chips, Liter (Dezimal, Komma erlaubt), Preis pro Liter €, Kilometerstand, Checkbox „Vollgetankt".
- **Gesamt** wird live berechnet (Liter × Preis) in grauer Kachel.
- Speichern-Button erst aktiv, wenn Liter, Preis und Kilometerstand > 0. Nach Speichern: zurück zu Home + Snackbar „Tankung gespeichert".

### 7. Statistik
- 4 Kacheln: Ø Verbrauch, Ø Preis, Ausgaben (Zeitraum), gefahrene km.
- Balkendiagramm „Kosten pro Monat" (letzte 5 Monate, aktueller Monat `#0E5F4F`, Rest `#CFE0DA`, Beträge über den Balken).
- Liste aller Tankungen (wie Home, zusätzlich mit Literpreis).

### 8. Einstellungen
- Profil: Name + Fahrzeugname (Textfelder, editierbar).
- Sprache: Segmented Control DE/EN (schaltet alle Texte um).
- Standard-Kraftstoff: Chips.
- Suchradius: Slider 1–25 km (Wert rechts in grün).
- Preisalarm: Switch (48×28px, Knob 22px).
- Tankerkönig API-Key: Textfeld + Hinweis „creativecommons.tankerkoenig.de".

## Interactions & Behavior
- Bottom Navigation: Start / Tankstellen / [FAB +] / Karte / Statistik. Aktiv `#0E5F4F`, inaktiv `#9AA49E`. FAB 58px zentriert, überlappt die Nav.
- Screenwechsel: Fade ~180ms. Bottom Sheet: Slide-up 220ms. Snackbar: 2,2s sichtbar.
- Verbrauchsberechnung: nur zwischen zwei aufeinanderfolgenden **Voll**-Tankungen: `liter / (odo_neu − odo_alt) × 100`.
- Zahlformat: DE mit Komma (1,72), EN mit Punkt. Preise mit hochgestellter dritter Nachkommastelle.
- Dezimaleingaben akzeptieren Komma UND Punkt.

## State Management
- `fillups[]` (Tankbuch, persistent → Room): date, stationId/brand, fuel, liters, pricePerLiter, odometer, isFull.
- Settings (persistent → DataStore): language, defaultFuel, searchRadiusKm, priceAlertEnabled, tankerkoenigApiKey, onboardingDone.
- UI-State: aktiver Tab, gewählter Kraftstoff-Filter, Sortierung (Preis/Entfernung), Favoriten (persistent), ausgewählte Station (Sheet).
- Profil (persistent → DataStore): userName, vehicleName.
- Preis-Historie (persistent → Room): stationId, fuel, price, timestamp — Basis für Verlaufs-Chart, Prognose und Tankempfehlung.

## Werbung
Platzhalter im Prototyp = AdMob-Banner-Slots (320×50): Home (nach Quick-Stats), Tankstellen-Liste (oben), Statistik (unten). Empfehlung: Google AdMob SDK, `BannerAd` Composable-Wrapper, Ads erst nach Consent (UMP/DSGVO).

## Tankerkönig-API (echte Datenquelle)
- Registrierung/API-Key: https://creativecommons.tankerkoenig.de (Onboarding unter tankerkoenig.de)
- Umkreissuche: `GET https://creativecommons.tankerkoenig.de/json/list.php?lat={lat}&lng={lng}&rad={km}&sort=price&type={e5|e10|diesel|all}&apikey={key}`
- Detail: `GET .../json/detail.php?id={stationUUID}&apikey={key}`
- Regeln: Radius max. 25 km (daher Slider-Maximum), nicht öfter als alle ~5 Min. pollen, Attribution „Daten: Tankerkönig / MTS-K" anzeigen.
- Prototyp nutzt Mock-Daten mit denselben Feldern (brand, street, dist, e5, e10, diesel, isOpen).

## Assets
Keine Bild-Assets. Alle Icons sind einfache Stroke-SVGs (1.7–2.2px Stroke, round caps): Zapfsäule, Haus, Karte, Balken-Chart, Zahnrad, Stern, Pin, Auto, Plus, Häkchen, Pfeile. In Compose durch Material Symbols (outlined) oder eigene ImageVectors ersetzen. Schrift Manrope via Google Fonts.

## Files
- `TankApp Prototype.dc.html` — der komplette klickbare Prototyp (alle 8 Screens, DE/EN, echte Berechnungen)
- `android-frame.jsx` — nur Geräterahmen fürs Preview, NICHT Teil des Designs
