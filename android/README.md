# TankApp — Android (Kotlin + Jetpack Compose)

Implementation of the Claude Design handoff in `../project/design_handoff_tankapp/`
(`TankApp Prototype.dc.html` is the design reference; the spec lives in that
folder's `README.md`).

## Stack

- Kotlin, Jetpack Compose (Material 3), single-activity
- **Room** — Tankbuch (`fillups`) + Preis-Historie (`price_history`)
- **DataStore** — Einstellungen & Profil (Sprache, Standard-Kraftstoff, Radius,
  Preisalarm, API-Key, Name, Fahrzeug, Favoriten, Onboarding-Status)
- **WorkManager** — `PricePollWorker` loggt alle 15 min die aktuellen Preise
  aller bekannten Stationen nach Room (Basis für Chart/Prognose/Tankempfehlung)
- **Accompanist Permissions** — echte `ACCESS_FINE_LOCATION`-Abfrage in
  Onboarding-Schritt 3

## Build

```bash
cd android
./gradlew assembleDebug
```

Erster Build lädt Gradle 8.7 + AGP + Dependencies (Internet nötig). Oder das
Verzeichnis `android/` einfach in Android Studio öffnen. minSdk 26, targetSdk 34.

> Hinweis: Dieses Projekt wurde in einer Sandbox ohne Android SDK geschrieben
> und dort **nicht kompiliert** — beim ersten Build können Kleinigkeiten
> (Imports o. Ä.) auffallen.

## Was ist echt, was ist Platzhalter

| Bereich | Status |
| --- | --- |
| Alle 8 Screens (Onboarding, Home, Tankstellen, Karte, Erfassen, Statistik, Einstellungen, Stations-Sheet) | fertig, nach Design-Tokens |
| Tankbuch, Verbrauchs-/Statistik-Berechnungen, DE/EN, Favoriten, Snackbars | voll funktional, persistent |
| Preis-Historie + Prognose + Tankempfehlung | echtes Logging via WorkManager; fehlende Tage werden mit der deterministischen Seed-Kurve des Prototyps aufgefüllt, echte Daten verdrängen sie Tag für Tag |
| Stationsdaten | **Mock** (`MockStationRepository`, dieselben 6 Stationen wie im Prototyp) |
| Karte | stilisierter Platzhalter wie im Prototyp (später Google Maps SDK / MapLibre) |
| Werbung | gestrichelte Platzhalter-Slots (später AdMob-Banner, erst nach UMP-Consent) |
| Schrift | Systemfont; Manrope-TTFs in `app/src/main/res/font/` legen und `ui/theme/Type.kt` anpassen (dort dokumentiert) |
| Demo-Daten | 8 Tankungen werden beim ersten Start geseedet (wie `Component.SEED` im Prototyp); Datumswerte sind fix (März–Juli 2026) |

## Tankerkönig-API andocken (der eine vorgesehene Seam)

`data/repository/StationRepository.kt` ist das Interface; heute steckt
`MockStationRepository` dahinter (verdrahtet in `di/AppContainer.kt`).
Wenn dein API-Code fertig ist:

1. Eigene Klasse `TankerkoenigStationRepository : StationRepository` schreiben
   (Retrofit/Ktor, Endpoints stehen im Interface-Kdoc und im Design-README:
   `list.php` für Umkreissuche, `detail.php`).
   Der API-Key kommt aus `SettingsRepository.settings` (Feld in den
   Einstellungen existiert schon und wird persistiert).
2. In `AppContainer` die eine Zeile tauschen.
3. Regeln: Radius max. 25 km (Slider ist schon so begrenzt), Polling ≥ 5 min
   Abstand (Worker läuft 15-minütig), Attribution „Daten: Tankerkönig / MTS-K“
   einblenden.

UI, ViewModel und Preis-Logging brauchen dafür keine Änderung.
