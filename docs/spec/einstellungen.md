# Spezifikation: Einstellungen

Regeln: [STYLEGUIDE TEXT-15](../STYLEGUIDE.md#text) (Texte nach einem Muster), LAYOUT-07 (Steuerung beim Label); Anatomie „Zeile mit Steuerelement“ in [§4.5](../STYLEGUIDE.md#anatomie). Entscheidungen in [DECISIONS.md](../DECISIONS.md). Code: `ui/settings/` (`SettingsScreen`, `VoicesScreen`, `SettingsColumns.kt`, `PatternTransfer.kt`).

## Texte nach einem Muster (TEXT-15)

- **Karte:** Titel (`CardHeader` mit `heading`, `onSurface`), direkt darunter höchstens ein Satz, wofür die Karte gilt (`SettingsCard(intro)`), nur wo er etwas sagt, das die Zeilen nicht sagen („Gilt für Atemübungen und Meditation.“).
- **Schalter** (`ToggleRow`): Name sagt, was geschaltet wird, als Substantiv oder kurze Wendung („Vibration“, „Nächste Phase“, „Sicherheitshinweis immer zeigen“); darunter höchstens ein erklärender Satz zur Wirkung – was sich ändert, wann es nützt, bei Bedarf „Aus: …“ –, kein Hinweis, wenn der Name alles sagt (Fortschrittsring der Meditation).
- **Auswahlreihe** (`SegmentedChoiceRow`): Unterüberschrift (`SubLabel`) darüber, darunter ein `HintText` zur gewählten Option (Ton) oder zur Wahl allgemein; er wiederholt nicht die Segmentbeschriftungen.
- **Aktionen** (Export/Import): Unterüberschrift darüber, Satz darunter.
- Langes, Quellen, Rechtliches nur im Aufklapper (`DisclosureToggle`), dessen Text nicht mit der Frage des Umschalters beginnt.
- **Nichts doppelt:** Was zwei Karten teilen, steht einmal erklärt, die zweite verweist („Wie bei der Atemübung.“); kein Hinweis wiederholt Titel, Kartensatz oder Beschriftung. Begriffe nach §11.1, Orte als Tab „Meditation“, Startwerte als solche benennen („Danach in die Stille“: nur der Startwert, je Übung unter „Anpassen“ mit Dauer, in der Übung oben umschaltbar).

## Zeilen und Endspalten (LAYOUT-07)

- Ein Schalter steht in der Zeile seines Namens, der Hinweis darunter in der Textspalte: Er endet vor dem Schalter, statt unter ihn zu laufen (`ToggleRow`: Hinweis mit `padding(end = SwitchWidth + Abstand)`). Switch in M3-Größe, sichtbar bündig; die ganze Zeile `toggleable(Role.Switch)`, ≥ 48 dp.
- **Feste Endspalten** (`TrailingRow` in `SettingsColumns.kt`): Zeilen mit Vorhören und Aktionen haben rechts drei Fächer – Vorhören (48 dp), Zustand (Breite gemessen an der breitesten Beschriftung „Laden“/„Wählen“/„✓ Aktiv“ samt Text-Button-Polster, `rememberWidestTextWidth`) und Icon-Spalte (`flushEnd(inCard = true)`). Leere Fächer behalten ihre Breite: Alle Play-Knöpfe der Stimmenliste stehen untereinander, ebenso Löschen und Abbrechen der Stimmen und der Papierkorb der Zeile „Logbuch“. Passt der Text daneben nicht ohne Wortbruch, stehen die Fächer unter dem Text.
- Das Gong-Vorhören („Gong-Nachhall“) steht in der Reihe der Auswahl: Kurz/Lang belegen zwei Drittel, das Play mittig im freien Drittel – alle Segmente der Karten „Klang“ und „Atemübung“ sind ein Drittel breit. Es hält Audio-Fokus wie eine Session (`playback/GongPreview`, AUDIO-02), weitere Taps während des Gongs zählen nicht.
- Stepper (`Stepper`): Label links mit `weight(1f)`, Knöpfe als rechte Spalte, der sichtbare Kreis von „+“ bündig an der Inhaltskante (Polster rechts um `CircleOverhang` kleiner).

## Aufbau und Wege

Gegliedert nach der Frage der Person (Seitenkonzept 2026-11-26, Entscheidung S7, umgesetzt 2026-11-27). Jede Gruppe hat einen Kopf (`SectionHeader`, klebt oben, Ebene 1); der erste ohne Rand darüber (§4.3 Push). Nur selten Genutztes steht hier, Kataloge haben eigene Seiten, Zerstörendes steht zuletzt.

```
‹ Einstellungen
Während der Übung                 ← Gruppenkopf, klebt
┌ Klang ──────────────────┐       Karte mit Titel (Unterteilung der Gruppe)
│ Lautstärke · Gong-Nachhall │
└──────────────────────────┘
┌ Atemübung ──────────────┐       Ton (+ Zäsur beim Dauerton), Phasen ansagen, Vibration
│ … Danach in die Stille · Sicherheitshinweis │      (+ Welle), Danach in die Stille, Sicherheitshinweis
└──────────────────────────┘
┌ Anzeige der Atemübung ──┐       Ausblenden, Ring, Sekunden, nächste Phase, Nachklang
Meditation                        ← Kopf + ein Satz, wofür die Gruppe gilt
┌ Ausblenden · Ring · Zeit ┐      Karte ohne Titel
┌ Stimme der Sprachanleitung ›  Thorsten ┐   NavCard → Seite „Stimmen“
Erinnerung
┌ Ans Atmen erinnern (+ Uhrzeit, Tage) ┐
Logbuch & Befinden
┌ Befinden am Ende fragen · Serie zeigen · Logbuch (n Sitzungen), Papierkorb ┐
Sicherung                          ← Kopf + „Alles bleibt auf deinem Gerät …“
┌ Exportieren · Importieren, Vorschau, Hinweis, „Beim Handywechsel?“ ┐
Über Atemkraft ›                   NavCard
(Entwicklung, nur Debug-Build)
```

- **Während der Übung:** Karten „Klang“ (gilt für beide Sitzungsarten), „Atemübung“ und „Anzeige der Atemübung“ wie bisher. „Phasen ansagen“ nach dem Ton (aus ab Werk, [session.md](session.md#klang)); „Vibration als Welle“ nur bei eingeschalteter Vibration. „Danach in die Stille“ ist der Startwert jeder Übung, der Hinweis sagt das in einem Satz (je Übung im Blatt „Anpassen“). „Wie funktioniert das?“ beim Dauerton nennt das Prinzip ohne Markennamen (S-23 erledigt: die Quelle RESPeRATE war ein Patent, kein Studienzitat, und trug ein Wirkversprechen).
- **Meditation:** Karte ohne Titel mit „Automatisch ausblenden“ (Hinweis verweist auf die Atemübung), „Fortschrittsring“, „Zeit im Kreis“; darunter `NavCard` „Stimme der Sprachanleitung ›“ mit dem Zustand (gewählte Stimme, „Eine Stimme lädt …“, „Keine Stimme gewählt“, „Noch keine Stimme geladen“). `SettingsRoute(focusMeditation)` springt vom Zahnrad der Meditation direkt zu diesem Gruppenkopf.
- **Seite „Stimmen“** (`VoicesRoute`, `VoicesScreen`, Typ Liste): oben der Satz zur Herkunft vor dem ersten „Laden“ (SEC-NET-02), darunter der Katalog in einer Karte (`VoiceRow`: Vorhören → Laden → Wählen/Löschen, mehrere behaltbar). Einstiege: die Zeile in den Einstellungen und „Stimme laden ›“ im Blatt „Klang & Stimme“.
- **Erinnerung:** Schalter „Ans Atmen erinnern“ (`ToggleRow`, aus ab Werk); an: `Stepper` „Uhrzeit“ in Viertelstunden (sichtbar „08:15“, gesprochen „8:15 Uhr“) und „Tage“ als `FilterChipFlow` aus `TonalChip`s „Mo“ … „So“ (der letzte gewählte Tag bleibt). Beim Einschalten fragt Android ab 13 einmal nach der Benachrichtigung; abgelehnt oder in Android aus, sagt der Hinweis das. Ein Tipp auf die Erinnerung öffnet die zuletzt geübte Übung (`OPEN_LAST`, ohne Logbuch die Startseite). Planung `playback/ReminderScheduler` (JobScheduler, Fenster 15 min, nichts nach drei Stunden Verspätung), Ausführung `ReminderJobService`.
- **Logbuch & Befinden:** „Befinden am Ende fragen“ ([session.md](session.md), „Befinden am Ende“), „Serie zeigen“ (ab Werk aus seit 2.12, AB-25; eine gespeicherte Wahl bleibt; aus: das Logbuch nennt keine Tage in Folge), zuletzt die Zeile „Logbuch“ mit der Zahl der Sitzungen und dem Papierkorb (zweistufig, MUSTER-05). Geöffnet wird das Logbuch im Tab „Meins“.
- **Sicherung:** Exportieren · Importieren (`AppOutlinedButton` in `AdaptiveButtonRow`; Datei `atemkraft-sicherung-<datum>.json` mit Kreationen, Logbuch samt Befinden, „Tut mir gut“ und Einstellungen ohne Gerätespezifisches, `PatternTransferService`). Nach dem Wählen einer Datei eine Vorschau in der Karte („In der Datei“, Satz zum Zusammenführen, bei Einstellungen „Einstellungen ersetzen“, Standard aus), dann „Übernehmen“ · „Abbrechen“; erst „Übernehmen“ schreibt (MUSTER-01). „Beim Handywechsel?“ als `DisclosureToggle`.
- **Über Atemkraft** als `NavCard`. **Nur im Debug-Build** (`BuildConfig.DEBUG`, `SettingsScreen(devPages = …)`): „Atemlehre (alt) ›“ und „Pranayama (alt) ›“ zu den früheren Einzelseiten der Lehre (Entscheidung S8). Der Debug-Build trägt die Kennung `app.atemkraft.debug` und heißt „Atemkraft 3 (Vorschau)“, damit er neben der Release-App läuft ([SECURITY.md](../SECURITY.md)).
- Ansage und Fokus der Stimmen-Zeile (`VoiceRow`): Der Untertitel ist die eine Live-Region der Zeile und sagt jeden Zustandswechsel einmal an, ohne Prozentwerte. Verschwinden Laden, Abbrechen oder Löschen unter dem Fokus, geht er auf den Knopf, der an ihre Stelle tritt (A11Y-04, A11Y-07). Fehler inline mit nächstem Schritt (`VoiceFailure`, MUSTER-04).

## Prüfung

`ScreenshotTest` (`05_einstellungen_daten` mit allen längsten Varianten, `05_einstellungen_erinnerung` mit Uhrzeit und Tagen, `05_stimmen` mit geladener und ungeladenen Stimmen; Gates samt ANATOMIE für `ToggleRow` und `Stepper`), manuell R-TEXT, R-A11Y (Download-Status, Fokus beim Löschen).
