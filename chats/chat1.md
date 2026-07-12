# TankApp Prototyp Design

_Started 2026-07-12 18:16 UTC_

---

## User

Make an interactive prototype of eine TankApp, stell mir fragen damit du genau wissen kannst was du möchtest. Es geht um eine Android App, außerdem möchte ich den Prototyp nachher mit Claude Code nachher es programmieren so das es funktioniert also kümmer dich auch darum

## Assistant

_[tool: local_ls]_

_[tool: list_files]_

_[tool: questions_v2]_

## User

Questions answered:
- kernzweck: Tankvorgänge protokollieren (Tankbuch: Kosten, Verbrauch), Günstigste Tankstellen in der Nähe finden (Spritpreisvergleich), Tankstellen-Navigation / Karte
- kraftstoffe: Alle, ich möchte die API von https://onboarding.tankerkoenig.de/thanks benutzen
- screens: Am besten alles
- datenquelle: Tankerkönig-API (offizielle MTS-K Daten, Deutschland)
- mehrere_fahrzeuge: Nein, nur eines
- stil: Clean & minimalistisch, eigenständig
- sprache: Deutsch und englisch
- variationen: Nein, direkt ein durchgängiger Prototyp
- interaktionen: Voll klickbar mit echtem State (Eingaben, Navigation, Berechnungen)

## Assistant

_[tool: update_todos]_

_[tool: copy_starter_component]_

_[tool: read_file]_

_[tool: dc_write]_

_[tool: ready_for_verification]_

Der Prototyp läuft — jetzt noch das Handoff-Paket für Claude Code.

_[tool: read_skill_prompt]_

_[tool: write_file]_

_[tool: copy_files]_

_[tool: present_fs_item_for_download]_

_[tool: update_todos]_

Fertig. Der Prototyp ist voll klickbar: Onboarding (3 Schritte), Home, Tankstellen-Liste mit Preisfilter/Sortierung/Favoriten, Karte mit Preis-Pins, Tankung erfassen (mit Live-Berechnung und echter Speicherung), Statistik und Einstellungen inkl. DE/EN-Umschaltung und Tankerkönig-API-Key-Feld.

Das Handoff-Paket oben enthält die komplette Spezifikation (Design-Tokens, alle Screens, Tankerkönig-API-Endpoints, Datenmodell) — damit kann Claude Code die App direkt in Kotlin/Compose umsetzen.

Nächste Schritte, falls gewünscht: Dark Mode, Preisverlauf-Chart pro Tankstelle, oder Belegfoto-Upload im Erfassen-Formular.

## User

Ok, perfekt vielen Dank! Jetzt die sachen die ich verändert haben möchte

1. der name  ist noch festgelegt
2. es soll auch einen Chart geben wo man sehen kann wie sich der Preis entwickelt hat, außerdem soll es auch prognosen geben
3. Es soll werbung nachher in der App geben, also füge schonmal Blocker ein
4. Es soll auch eine Tankempfehlung geben ob es sich lohnt jetzt zu tanken oder ob man warten soll

außerdem beantworte mir die frage wie ich nachher den prototype coden kann? also wie bekomme ich das hin das dies nachher fable 5.0 coden kann

## Assistant

_[tool: dc_html_str_replace]_

_[tool: dc_html_str_replace]_

_[tool: dc_html_str_replace]_

_[tool: dc_html_str_replace]_

_[tool: dc_html_str_replace]_

_[tool: dc_html_str_replace]_

_[tool: dc_html_str_replace]_

_[tool: dc_html_str_replace]_

_[tool: dc_html_str_replace]_

_[tool: dc_js_str_replace]_

_[tool: dc_js_str_replace]_

_[tool: dc_js_str_replace]_

_[tool: dc_js_str_replace]_

_[tool: dc_js_str_replace]_

_[tool: dc_js_str_replace]_

_[tool: dc_js_str_replace]_

_[tool: copy_files]_

_[tool: str_replace_edit]_

_[tool: grep]_

_[tool: str_replace_edit]_

_[tool: ready_for_verification]_

Alle vier Punkte sind drin:

1. **Name** — im Onboarding (Schritt 2) und in den Einstellungen (Profil) kannst du jetzt deinen Namen und den Fahrzeugnamen eingeben; die Begrüßung wird personalisiert („Guten Morgen, Max").
2. **Preisverlauf + Prognose** — im Tankstellen-Detail (auf Station tippen): 7-Tage-Verlauf (grün) + Prognose (orange gestrichelt) mit Min/Max.
3. **Werbe-Blocker** — Platzhalter „ANZEIGE · Banner 320×50" auf Home, in der Tankstellen-Liste und in der Statistik (später AdMob-Slots).
4. **Tankempfehlung** — Karte auf dem Home-Screen: „Jetzt tanken" (grün) oder „Lieber warten" (rot), basierend auf Vergleich zum 7-Tage-Schnitt; auch im Stations-Detail unter dem Chart.

Das Handoff-Paket (`design_handoff_tankapp/`) ist aktualisiert.

**Wie du das nachher coden lässt** (egal ob mit Claude Code oder einem anderen KI-Coding-Tool):
1. Lade das Handoff-Paket hier herunter (Download-Karte von vorhin, enthält README + Prototyp).
2. Entpacke es in einen neuen Projektordner.
3. Öffne dein Coding-Tool in diesem Ordner und gib als Prompt z.B.: *„Lies design_handoff_tankapp/README.md und implementiere die App als Android-App in Kotlin mit Jetpack Compose. Die HTML-Datei ist die Design-Referenz — baue sie pixelgenau nach. Nutze Room für das Tankbuch, Retrofit für die Tankerkönig-API und DataStore für Einstellungen."*
4. Wichtig für echte Daten: Hol dir vorher deinen kostenlosen API-Key auf creativecommons.tankerkoenig.de und trag ihn in der App ein.

Das README ist so geschrieben, dass ein Entwickler (oder eine KI) ohne diesen Chat alles Nötige hat: alle Farben, Maße, Screens, die API-Endpoints und das Datenmodell. Soll ich das Paket nochmal als frischen Download bereitstellen?

