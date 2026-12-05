# Atemkraft – Backlog

Offene Arbeit zu den Regeln aus [STYLEGUIDE.md](STYLEGUIDE.md), [SECURITY.md](SECURITY.md) und [PROCESS.md](PROCESS.md). Die IDs `S-n` und `A-n` nennen die Baseline (`config/style-baseline.txt`, STYLEGUIDE §13.2) und `// TODO(S-n)` im Code (CODE-06). Regelzellen der S-Zeilen prüft `rule-length` wie im Styleguide (≤ 400 Zeichen).

Nur Offenes; Erledigtes steht in [DECISIONS.md](DECISIONS.md). Sicherheitsbefunde werden nicht öffentlich geführt ([SECURITY.md](SECURITY.md#melden)). Reihenfolge = Priorität. Aufwand **S** < 1 h · **M** ≤ 1 Tag · **L** > 1 Tag. IDs werden nie neu vergeben; die nächste freie ist S-80 bzw. A-28.

### Fragen an den Eigentümer

Alle offenen Fragen an einer Stelle (gesammelt 2026-12-04 aus der [Abnahme der Atem-Sitzung](recherche/2026-12-sitzung-abnahme.md), der [Abnahme 3.0](recherche/2026-12-02-abnahme-v3.md) §9 und §11, den Spezifikationen `spec/v3-*.md`, [ist-ziel.md](konzept/ist-ziel.md) und [abdeckung.md](konzept/abdeckung.md)). Gebaut ist überall die Empfehlung (konservativ, „Vorgabe nach Empfehlung“ in [DECISIONS.md](DECISIONS.md)); ohne Antwort bleibt es so. Die Quellen behalten ihre Nummern (F1–F10, Q1–Q6, E-n, F-n der Abdeckung), EF-n ist nur die Sammelnummer; die nächste freie ist EF-64. Beantwortetes wandert mit Datum nach DECISIONS und fällt hier heraus. Reihenfolge = Priorität innerhalb der Gruppe. Nicht mehr offen und deshalb nicht aufgeführt: Sitzung F10 (seit UX-Paket 3, 2026-12-03, zählen nur Werkzeuge der Bedienhilfe), Q6 (keine Frage, sondern Abnahme 3.0 §1 und §2), E-5/F4/F15 (entschieden 2026-12-02), „Ganze Tafel ›“ aus einer Lese-Seite (Vorgabe 2026-12-04, S-70), Scrollstelle des Zonen-Blatts und „BandRow 4 dp eingerückt“ (gebaut 2026-12-04).

#### Atem-Sitzung (vor der Wahl im Prüfstand)

| ID | Frage (Quelle) | Empfehlung, gebaut ist | Wo |
|---|---|---|---|
| EF-1 | Varianten des Prüfstands wählen (Sitzung V1, V4–V11, V13–V16 und Ziel-Schein; V2, V3, V12 seit 2026-12-05 entschieden: Glimmen, 0,65, hell): Glut-Welle (Ruhelage, Hub, Krümmung, Landen, Vorschein, Bogen 2.12), Kern, Schimmern, Nachschub des Seufzers, Ankündigen, Licht am Ziel, Führung dunkel. | Die Vorgaben: tragender Bogen, Ruhelage, Hub und Krümmung mittel, Landen an, Vorschein aus, Kern mittel (0,42), Schimmern an, Nachschub deutlich, Ankündigen an, Ziel-Schein leise, dunkel Impuls/Impuls/vor dem Halten. Danach Prüfstand und übrige Varianten löschen (Sitzung §3). | Sitzung §2 |
| EF-2 | Fühlbare Figur am S24 (A12, A13): Trägt die Glut-Welle als Bogen (seit 2026-12-05) – spürst du das Ende unten (Ruhelage) und die Zwischenstufen, liest du den Kreis? Krümmung, Ruhelage, Nachsetzen, Vorschein (V13–V16)? Glutkugel: blendet sie voll im Dunkeln? Soll die Bühne höher werden? | Vorgaben lassen (tragend, Krümmung mittel, Ruhelage mittel, Nachsetzen an, Vorschein aus), Bühne 390 : 220; Töne nur nach Befund nachstellen (`AtemAlpha.ArcRest`, `ArcGlimmer`; Glutkugel `DiscEmpty`, `DiscCore`, `DiscHalo`). | Sitzung A12, A13 |
| EF-3 | Zahlen (A14): Welche Stelle war „das Widget“? Wirkt Regular bei 52 sp im Dunkeln kräftig genug? Stundenkacheln im Blatt „Uhrzeit wählen“ auch gleich breit? Mini-Leiste „noch N min“ und Benachrichtigung „N min verbleibend“ gleich formulieren? | Regular lassen (fett mit „tnum“ wäre eine Zeile in `Type.kt`); Kacheln und Wortlaut unverändert bis nach dem Release. | Sitzung A14 |
| EF-4 | F1: Darf eine 2.11-Installation ohne jede gespeicherte Einstellung als neu gelten (Anzeigen aus)? | Ja, wie gebaut: Es trifft nur, wer nie etwas gestellt hat, und dem fehlt nichts. | Sitzung F1 |
| EF-5 | F2: Soll das Wählen einer Stimme auf „Stimmen“ sie gleich einschalten? | Nein, wie gebaut: Wählen ist nicht Einschalten; in der Übung schaltet „Stimme“ im Blatt „Führen mit“. | Sitzung F2 |
| EF-6 | F3: Soll der erste Wort-Schalter nur die Welle schalten statt die ganze Vibration? | **Überholt 2026-12-05:** Im Blatt „Führen mit“ (Sitzung und Einstellungen) schaltet „Vibration“ die Vibration, ihre Art Welle · Impuls steht direkt darunter. | Sitzung §2 |
| EF-7 | F4: Soll „Ton“ in der Stille nur den Gong stumm machen (die Sätze sprechen weiter)? | Nein, wie gebaut: Gong und Sätze – in der Stille ist „Ton“ alles, was klingt. | Sitzung F4 |
| EF-8 | F5: Auch sehr kurze Phasen (unter 2 s) im Dunkeln vorankündigen? | Nein, wie gebaut: Zwei Impulse in einer Sekunde verwischen. | Sitzung F5 |
| EF-9 | F6: Soll „Von vorne“ in der Pause erst fragen? | Nein, wie gebaut: Ein Tipp genügt, der Rückweg „Zurück zur vorigen Stelle“ (10 s) ist das Netz. | Sitzung F6 |
| EF-10 | F7: Pause per Tipp auf die Figur – ganze Bühne, nur die gezeichnete Figur oder gar nicht? | Ganze Bühne wie gebaut, bis A4 am Gerät einen Fehlgriff zeigt; dann „nur die Figur“. | Sitzung F7, A4 |
| EF-11 | F8: Im Countdown bricht ✕ der Mini-Leiste bzw. „Beenden“ der Benachrichtigung ohne Frage ab. So lassen? | Ja: Noch ist nichts begonnen, kein Eintrag. | Sitzung F8 |
| EF-12 | F9: Soll ein sichtbarer Satz sagen, dass ein Tipp auf die Figur pausiert? | Nein, wie gebaut: nur der Hinweis zum Ein- und Ausblenden; die Geste steht im Namen für TalkBack. | Sitzung F9 |
| EF-13 | Zwischenstand älter als 12 h (E-9): nachtragen statt „verwerfen“, wie DECISIONS 2026-12-02 es sagt? | Nachtragen wie gebaut (ab 1 min mit dem alten Beginn ins Logbuch, nicht mehr anbieten): So geht keine geübte Zeit verloren. | DECISIONS 2026-12-03 |
| EF-14 | Im Countdown nach „Von vorne“ heißt der Knopf weiter „Abbrechen“, beendet aber die Übung samt Eintrag des Begonnenen (gesprochen sagt er das). Wort lassen oder „Beenden“? | „Abbrechen“ lassen: ein Wort für den Countdown; daneben steht 10 s „Zurück zur vorigen Stelle“. | v3-ablauf, Rückweg |
| EF-15 | Stille ∞ offen: Sie endet nur über „Beenden“ und „Wirklich beenden?“, ab 1 min mit End-Gong und „Zu Ende · N min Stille“. End-Gong und Nachfrage so lassen? Obergrenze oder leiser Hinweis nach langer Zeit? | Gong und Nachfrage wie gebaut; keine Obergrenze. Ein Hinweis nach langer Zeit erst mit S-77 („pausierte Sitzung nach langer Zeit schließen“). | v3-stille, S-77 |
| EF-16 | Führungszeile der Stille: bei „Zum Einschlafen“ mit Gong „Gong am Anfang“ statt „Gong Start & Ende“. So recht? | Ja, wie gebaut: Am Ende klingt dort kein Gong. | v3-stille |
| EF-17 | Neue Texte aus Scheibe 1, die auf keiner Tafel stehen: „Die Übung wartet auf dich.“, „noch gut N min“, „Die Form ruht mit deiner Stille.“, „Die Form ruht, solange Bewegung reduziert ist.“ | So lassen; beim Lesen am Gerät mit S-71 (Tonfall) prüfen. | strings `ablauf`, `raum` |
| EF-18 | Ab Schrift 1,5 fällt Zusätzliches weg (Zeichen vorn in Zeilen, Sekunden und „Als Nächstes“ beim Atmen, Wort-Schalter im offenen Halten). So recht? | Ja, eine Schwelle für alle Zeilen (`LEADING_MAX_FONT_SCALE`); die Inhalte sagt „Wo bin ich?“. | DECISIONS 2026-12-04 (T) |
| EF-19 | Shortcut „Resonanz-Atmung“ legt sie ohne Grund der Tageszeit in den Raum (bis zum nächsten Beginnen). So recht? | Ja, wie gebaut: Der Grund passt nur zum Vorschlag nach Tageszeit. | v3-raum |
| EF-20 | E-4 Rest: Shortcut „Zuletzt“ und Erinnerung in den Raum mit „Zuletzt“ (ein Tipp) oder gleich in den Countdown (RN-39)? | Raum wie gebaut: Nichts beginnt, ohne dass du tippst. | ist-ziel E-4 |
| EF-21 | R-3: Uhrzeit der Erinnerung mit freien Minuten statt im Raster von 15 min? | Raster lassen (2.11 liest denselben Schlüssel); freie Minuten nach dem Release. | v3-einstellungen |
| EF-22 | „Führen mit · Ton“: die Art „Dauerton“ dauerhaft merken (neuer gespeicherter Schlüssel)? | Nein: kein neues Feld; heute gilt sie, solange die Seite offen ist. | v3-einstellungen |
| EF-23 | Hintergrundfehler in „Über“: bis zum Ende des Prozesses stehen lassen oder verschwinden, sobald die nächste Änderung gelingt (RN-42)? | Stehen lassen wie gebaut: ehrlich, und `UncaughtErrors` kennt den Vorgang nicht. | v3-einstellungen |
| EF-24 | A-25: Atmen quer mit der Tafel darunter? Scrollen stößt sich mit „nach unten = verkleinern“, Ruhe und dunkel. | Nicht bauen für 3.0; quer bleibt ohne Tafel. | A-25 |
| EF-25 | S-69: Sinne-Schalter merken sich Verschiedenes – alle „bleibt“ oder alle „nur diese Übung“? | Siehe S-69; gebaut ist die Mischung mit verblassendem Satz. | S-69 |
| EF-26 | S-73: Phasenwort gedämpft gegen hell im dunklen Zimmer; „Wie ist dir gerade?“ mit einem fünften, neutralen Wort? | Hell und vier Wörter lassen, bis der Blick im Dunkeln (V12) etwas anderes sagt. | S-73 |

#### Lesen, Wege und Muster

| ID | Frage (Quelle) | Empfehlung, gebaut ist | Wo |
|---|---|---|---|
| EF-27 | Lese-Pfad statt „Tiefe ≤ 2“ (N2 neu gefasst): Lese-Seiten legen sich obenauf, jede höchstens einmal im Stapel; aus einer Lese-Seite können zwei Tafeln im Stapel liegen. Bestätigen? | Ja, wie gebaut 2026-12-04: Zurück führt Schritt für Schritt, die Lesestelle bleibt. | navigation N2, Abnahme 11.22, 11.27 |
| EF-28 | Yoga-Lehre: neun Kapitel ohne Gruppen – oder gruppiert (Grundlagen / Üben / Herkunft)? „‹ Voriges Kapitel“ dazu? | Neun Kapitel, kein „Voriges“: Zurück und der Inhalt reichen. Gruppen erst, wenn man sich am Gerät nicht zurechtfindet. | v3-wissen |
| EF-29 | Sprung aus der Tafel in die Lehre legt Inhalt und Kapitel auf den Stapel: Zurück braucht zwei Schritte bis zur Tafel. Stört das? Sonst Kapitel direkt über der Tafel. | So lassen: Der Inhalt zeigt, wo man ist. | Abnahme 11.27 |
| EF-30 | Lehre aus dem Editor als Blatt über dem Entwurf, dort ohne „Muster des Tages“ (sonst öffnete „Selbst anpassen“ einen zweiten Editor). So recht? | Ja, wie gebaut. | v3-wissen, v3-editor |
| EF-31 | S-70 Rest: „Mehr“ als echtes Ziel im Stapel – nur mit Blatt-Ziel aus einer neuen Bibliothek. | Nicht bauen (keine neue Bibliothek); „Mehr“ öffnet wieder, wenn der Raum oben liegt. | S-70 |
| EF-32 | F16 bestätigen: ↺ im Kopf vor ▦ (oder leise unter der Infozeile), Nachfrage „Wie beim Öffnen?“ trotz MUSTER-01, Dauer kommt mit zurück, „Danach Stille“ bleibt. | Wie gebaut 2026-12-04; MUSTER-01 bekommt dann die Ausnahme „Zurücksetzen auf den Öffnungsstand fragt“. | v3-editor, Abnahme 11.23, 11.28 |
| EF-33 | Editor: Diskette → im Editor bleiben (DECISIONS) oder zur Muster-Tafel (RN-27)? Startpunkt „Resonanz“ statt „4·6“? | Im Editor bleiben, „Resonanz“: wie gebaut. | v3-editor |
| EF-34 | S-64: „Später“ in der Nachfrage „Muster speichern?“ nach Shortcut oder Erinnerung? | Nicht vor 3.0; erst entscheiden, dann bauen (S-64). | S-64 |
| EF-35 | Muster-Tafel (RN-31): Satz „Gut untersucht ist langsames Atmen um 5–6 Atemzüge pro Minute, etwa die Resonanz-Atmung.“ als neuer Inhalt mit Quelle? | Nicht ergänzen: „Siehe auch“ führt langsame Muster schon zur Resonanz-Atmung mit ihrer Studienlage. | v3-tafel |
| EF-36 | Muster-Tafel: Label „Fassungen“ sichtbar (RN-31 nennt es nur für Vorleser); „Zuletzt geübt“ als eigener Abschnitt statt in der Meta. | Beides wie gebaut: Überschriften gliedern, und jede Tafel zeigt „Zuletzt geübt“ gleich. | v3-tafel |
| EF-37 | „Siehe auch“ der Tafeln inhaltlich durchsehen (`TafelLinks.seeAlsoFor`): stimmen die Verwandtschaften? | Am Gerät je Übung einmal lesen; gebaut nach inhalte-atlas. | v3-tafel |
| EF-38 | Kurve in Listen für Übungen aus mehreren Teilen (Wim Hof: Zacken und Halten, Feueratmung: Stöße) als allgemeine Regel (`Exercise.listRhythm`)? | Ja, wie gebaut: eine ganze Runde, ein wiederholter Teil viermal gestaucht. | v3-uebungen |
| EF-39 | Filter „Bis 3 min“ zählt die gespeicherte Anpassung (2.11: Standarddauer). Bestätigen? | Ja: Es zählt, was du wirklich üben würdest. | v3-uebungen |
| EF-40 | ◉ am Muster des Tages: Entfernen zweistufig am Knopf (F-03) oder nur auf der Muster-Tafel (RN-26)? | Am Knopf wie gebaut. | v3-meins |
| EF-41 | „Stille einrichten“ als Seite mit Blatt (Tafel RN-23) statt Blatt (navigation §2). Bestätigen? | Seite wie gebaut (Tafel vor Konzepttext). | v3-stille |
| EF-42 | F3: Sanskrit mit Punkt darunter (*prāṇa*, *iḍā*, *suṣumṇā*) kommt aus der Systemschrift. Fällt es beim Lesen auf? | Für 3.0 so lassen (kein neues Asset); sonst „Atkinson Hyperlegible Next“ nach Glyphen-Prüfung. | Abnahme 11.24 |
| EF-43 | Editor bei Schrift 1,3 auf schmalem Gerät: Name als Laufschrift in eigener Zeile unter dem Kopf – oder ↺ lieber unter die Infozeile? | Eigene Zeile wie gebaut. | v3-editor, Abnahme 11.24 |
| EF-44 | Gleichnamige Feature-Bausteine (`Hint`, `LoreSectionView` in Editor und Tafel) vereinheitlichen? Dafür wäre zu entscheiden, welches Verhalten gilt. | Nicht vor 3.0. | DECISIONS 2026-12-04 (T) |
| EF-45 | Wissen, Inhalt: „gilt als kühlend/wärmend“ (IA-A2), Sitali ohne Zone (IA-A6), Legende der Kanäle nach der Figur statt nach RN-10. | Wie gebaut. | v3-wissen |
| EF-62 | Kasten „Studien“ (`StudiesBox`): im Kapitel mit eigener Fläche, im Blatt über dem Editor ohne (dessen Grund ist schon `Surface1`, ANATOMIE verlangt dort Text bis zur Kante). Das ist ein Schalter je Ort gegen „gleiches Verhalten“. Ein Aussehen für beide (z. B. überall ohne Fläche, nur Label und Satz)? | Wie gebaut, bis du beide Orte am Gerät gesehen hast; ein Aussehen erst danach. | Abnahme 11.27, LehreRows.kt |
| EF-63 | Lese-Pfad (Prüfung 2026-12-04): Ein Verweis auf eine Seite, die schon unter der Yoga-Lehre liegt, legt sie ein zweites Mal obenauf, statt die Lehre abzuräumen (höchstens eine Kopie über der Lehre). Bestätigen, oder lieber kürzer (die Lehre geht, „Weiterlesen“ bringt zurück)? | Obenauf, wie gebaut. | navigation N2, Abnahme 11.29 |

#### Release und Konzept

| ID | Frage (Quelle) | Empfehlung, gebaut ist | Wo |
|---|---|---|---|
| EF-46 | Q2: Store-Texte und -Bilder für 3.0. | Entwurf [store-3.0-entwurf.md](konzept/store-3.0-entwurf.md) annehmen (Titel bleibt, Kurzbeschreibung A), dann `fastlane/` und Store-Bilder neu (S-67). | Abnahme 3.0 §9 |
| EF-47 | Q5: Leitplanken für 3.0 (E-2 Rest, F13, F6): Glut statt Neon, Atkinson statt Material-Schrift, Familie und Charakter nur als Wort. | Entwurf [leitplanken-v3-entwurf.md](konzept/leitplanken-v3-entwurf.md) als eigener Schritt vor dem Release übernehmen; bis dahin `// Abweichung PRIN-01`. | Abnahme 3.0 §9 |
| EF-48 | Q1: Atemlehre und Pranayama von 2.11 (geparkt in `ui/atemlehre`, in keinem Build erreichbar) löschen oder als eigene Kapitel umbauen (F11)? | Löschen nach Zusage: Die Inhalte stehen als Kapitel in der Yoga-Lehre und bleiben in `:core:content`. Auf `build/v3-empfehlungen` schon gelöscht (Vorschlag E18, Eigentümer-Entscheid offen); die Bausteine und das Theme von 2.11 bleiben ohne Nutzer bis zur Neufassung des STYLEGUIDE (E16). | Abnahme 3.0 §9 |
| EF-49 | Q3: Darf Robolectric das SDK für API 26 aus Maven Central laden, auch im CI? | Nein (außerhalb der Gradle-Prüfsummen); einmal Smoke-Test im Emulator mit Android 8 (Abnahme 3.0 §7, S-56). | Abnahme 3.0 §9 |
| EF-50 | Q4: Name des Debug-Builds „Atemkraft 3 (Vorschau)“. | Lassen bis nach dem Release. | Abnahme 3.0 §9 |
| EF-51 | E-1: Vision und Erfolgsmaße bestätigen (K1 = 1 Tipp, Erststart ≤ 2; „Unter der Form“ und Meins werden gefunden). | Ja; gemessen im Klicktest des Eigentümers (Abnahme 3.0 §8, 11.16). | ist-ziel E-1 |
| EF-52 | E-3: Serie „N Tage in Folge“ in v3 streichen (Schalter ab Werk aus)? | Streichen nach dem Release; bis dahin aus und abschaltbar (Leitplanke 8). Auf `build/v3-empfehlungen` schon gestrichen (Vorschlag E8, Eigentümer-Entscheid offen). | ist-ziel E-3 |
| EF-53 | E-6 Rest: „Von vorne“ in der Pause behalten (F7)? | Behalten wie gebaut, als leiser Link mit Rückweg. | ist-ziel E-6 |
| EF-54 | E-8 Rest: durchgehend „Stille“ statt „Meditation“, auch in Store und Feature-Grafik (IDs bleiben)? | Ja; der Store-Entwurf sagt schon „Stille“. | ist-ziel E-8 |
| EF-55 | E-7: ◉ und „In Meins“ am Ende auch für Muster des Tages und Entwurf? | Nicht vor 3.0; am Ende gibt es beim Muster des Tages nur „Nochmal“. | ist-ziel E-7 |
| EF-56 | E-9 Rest: neue gespeicherte Felder für Befinden vorher, Körperzone, Gesten und „Bewegung reduzieren“ in der App? | Nicht vor 3.0 (je Feld SECURITY.md und PRIVACY.md im selben Commit). | ist-ziel E-9 |
| EF-57 | S-71 und S-72: Wörter mit Entscheidungsbezug, Tonfall; Pillen immer fett. | Siehe S-71, S-72; nichts geändert. Auf `build/v3-empfehlungen` Namen deutsch vorn, „Tafel“ ersetzt, „Welle“ der Vibration „Gleitend“ (Vorschlag E6, Eigentümer-Entscheid offen). | S-71, S-72 |
| EF-58 | S-75: „Alle Übungen“ auf 360 × 640 zeigt nur zwei Übungen im ersten Bild. Sätze erst ab der zweiten Zeile oder kürzer? | Siehe S-75; so lassen bis zum Gerätetest. | S-75 |
| EF-59 | DataStore-Singleton im `UpgradeFromV211Test` per Reflexion vergessen – so lassen oder eigene Robolectric-Sandbox? A-27 (Upgrade-Fixture mit Schema 6) bauen? | Reflexion lassen (scheitert laut); A-27 bauen, klein. | Abnahme 3.0 §9, A-27 |
| EF-60 | AUDIO-04 nennt den Ablauf-Kern statt der alten Klassen – als Verweis-Korrektur recht? Die fünf `phase_*`-Strings nur als Quelle für `PhaseNames` behalten? | Beides ja, wie gebaut. | Abnahme 3.0 §9 |
| EF-61 | S-68: Domain-Code ohne Nutzer seit 3.0 entfernen? | Ja, nach Zusage, je Kandidat mit dem Compiler bestätigt. Auf `build/v3-empfehlungen` schon entfernt (Vorschlag E18, Eigentümer-Entscheid offen). | S-68 |

### Qualität (Maßnahmen aus den Qualitätsberichten [2026-10-30](recherche/2026-10-30-iso25010.md) und [3.0, 2026-12-02](recherche/2026-12-02-iso25010-v3.md), [ISO-Zuordnung](PROCESS.md#iso25010); Abnahme 3.0: [Checkliste](recherche/2026-12-02-abnahme-v3.md))

| ID | Regel | Befund und Maßnahme | Aufwand |
|---|---|---|---|
| S-43 | SEC-REPO-02 | **Nur der Eigentümer:** Rulesets anlegen – `main` ohne Force-Push und Löschen, Tags `refs/tags/v*` ohne Update und Löschen; danach `scripts/check-github.sh` grün (heute 4× „fehlt“). | S |
| S-44 | A11Y-01 … -07, FARBE-05 | **Nur der Eigentümer (Gerät):** R-A11Y am A54 (TalkBack, Switch Access, D-Pad, Accessibility Scanner, Kontrast) mit Protokoll `docs/recherche/<datum>-a11y.md` (Screen × Prüfpunkt × ok/Befund); die Release-Checkliste verweist darauf. | M |
| S-67 | SEC-PRIV-05, R-STORE | Öffentliche Texte vor dem Release 3.0 auf die Wege des Atemraums: PRIVACY (Einstellungen → Daten, Tab Meins, Detailseite, Stift im Logbuch), README (Bild und Text der Tabs), Store-Texte und -Bilder nach Q2; Entwurf: [store-3.0-entwurf.md](konzept/store-3.0-entwurf.md) (2026-12-04, EF-46). | S |
| S-49 | PERF-01 | Rest der Referenzmessung (R-PERF): `meminfo` ohne installierte Stimme (Anteil des Sprachmodells), `gfxinfo` in der laufenden Sitzung, Editor über Blatt „Muster des Tages“ und über „Meins“ → „+“ nach `closeThen`, Vorladen und Baseline-Profil (2026-10-30) nachmessen ([spec/muster-editor.md](spec/muster-editor.md), „Öffnen ohne Ruckeln“). | S |
| S-51 | MUSTER-06, TEXT-08 | Abschnitt „Gesundheitliche Sicherheit“: Gefahr (Ohnmacht, Wasser, Hypokapnie, Pressen, Schwangerschaft) → Maßnahme → Prüfung; Herleitung der Intensitäts-Schwellen (Halten voll > 10 s, leer > 8 s, > 20 Atemzüge/min) in DECISIONS. | M |
| S-52 | SEC-BUILD-04 | SSH-Signatur mindestens für Release-Tags; `git tag -v` in `verify-release-body`. | S |
| S-53 | SEC-SUP-02 | Dependency Verification auf Gradle-Plugins ausweiten, langfristig auf alle Gruppen. | M |
| S-54 | LAYOUT-03, -05 | Querformat bei Schrift 2,0: Mindesthöhe des Inhalts (z. B. ≥ 120 dp, Detailseite heute 94 dp) im `ScreenshotTest` prüfen; Kopf und Leiste mitscrollen lassen oder einklappen. | M |
| S-55 | CODE-02 | Lange Composables aufteilen (seit 3.0: `AtemraumApp` 421 Zeilen nach Bereichen, `TafelScreen`, `EditorScreen`, `DailySheet`; die Ziele von 2.11 sind gelöscht), dazu Check `composable-length` (> 120 Zeilen) mit Baseline. | M |
| S-56 | – (Kompatibilität) | minSdk 26 absichern, Rest: Die kritischen Wege laufen seit P5-7 in Robolectric auf API 28 und 35. Offen: API 26 in Robolectric (Q3: Download außerhalb der Gradle-Prüfsummen) und ein Smoke-Test im Emulator mit Android 8 ([Abnahme 3.0](recherche/2026-12-02-abnahme-v3.md), Abschnitt 7) – oder minSdk bewusst anheben. | S |
| S-57 | PROZ-04, SEC-BUILD-04 | **Push und Tag nur nach Bestätigung:** Tag v2.10.0 mit grünem `release-verify`, F-Droid-Probebau im fdroidserver-Container. | S/M |
| S-58 | LAYOUT-03, -05 | Splitscreen (320 × 640) und Tablet bei Schrift 2,0 in die `TestMatrix` (nur Gates); R-VISUAL bekommt einen Splitscreen-Schritt. | S |
| S-60 | – (Interaktion) | Laut-Denken-Test mit 3–5 Personen: erste Übung, eigenes Muster, Logbuch finden. | M |
| S-64 | MUSTER-14 | **Nur der Eigentümer (Gerät):** Nachfrage „Muster speichern?“ nach Shortcut oder Erinnerung (`EditorDrafts`, F-01): Wegtippen und Zurück öffnen den Entwurf heute wieder im Editor über dem Ziel. Ist ein „Später“ besser (Entwurf behalten, Dialog zu, Ziel bleibt)? Dafür fehlt ein Weg zurück zum Entwurf und ein dritter Knopf im Dialog – erst entscheiden, dann bauen. | S |
| S-69 | – (Eigentümer) | **Nur der Eigentümer:** UX-Prüfung 2026-12-02, konservativ gebaut – Sinne-Schalter merken sich Verschiedenes (Welle und Stimme bleiben, Ton nur für diese Übung; ein verblassender Satz zeigt es): alle „bleibt“ oder alle „nur diese Übung“? | S |
| S-70 | N2, NF1 | **Nur der Eigentümer:** „Mehr“ als echtes Ziel im Stapel braucht ein Blatt-Ziel der Navigation aus einer neuen Bibliothek – nicht gebaut. („Ganze Tafel ›“ legt die Tafel seit 2026-12-04 obenauf, Vorgabe nach Empfehlung; am Gerät bestätigen, DECISIONS 2026-12-04.) | S |
| S-71 | TEXT-02 | **Nur der Eigentümer:** Wörter mit Entscheidungsbezug nicht geändert (Wortliste v3 nur eindeutige Fälle): Form/Atemfigur/Atemform (Entscheidung 2026-12-01), „Welle“ für Vibration gegen Glut-Welle, „noch ein“/„nachatmen“, Übungsnamen deutsch vorn, Original in Klammern (KL-6); Tonfall „Wirklich beenden?“, „Gute Nacht.“, Telegrammstil in Anleitungen (→, ×). | M |
| S-72 | TYPO-01, F4 | **Nur der Eigentümer:** Pillen immer fett (F4) übertönen den Inhalt; Vorschlag der UX-Prüfung: ungewählt Regular in `Text2`, gewählt `Text` (Breite springt nicht, wenn das Gewicht gleich bleibt). Nicht geändert. | S |
| S-73 | – (Gerät) | **Nur der Eigentümer (Gerät):** Phasenwort (2026-12-05 entschieden: hell, kein „gedämpft“ mehr); Raum Variante b gegen Entwurf a ([raum-variante-a.md](konzept/raum-variante-a.md), Abnahme 11.17); „Wie ist dir gerade?“ nur mit Mangel-Wörtern, ein fünftes neutrales Wort (UX-Bericht zugang 12). | S |
| S-74 | A11Y-07 | Fokus-Rückgabe mit TalkBack: Ziele ohne `.focusable()` (Klick-Elemente im Ablauf, Assistance) scheitern vermutlich still; erst nach dem Gerätetest (Abnahme 11.1) nachrüsten. | S |
| S-75 | SEITE-02, Befund 15 | „Alle Übungen“ auf 360 × 640 bei Schrift 1,0: nur zwei Übungen im ersten Bild (die Sätze der Liste nach Familie brauchen den Platz; auf 360 × 800 drei, `v3FilterBlatt`). Sätze erst ab der zweiten Zeile zeigen oder kürzer setzen – Entscheidung offen. | S |
| S-76 | FARBE-04 | Glut als Zeichenfarbe schärfen (Kurve der Mechanik, Editor, Körperlinien in `Still`/`Text2`, nur der laufende Punkt bzw. die gewählte Zone in Glut; UX-Bericht Stil 8) – zusammen mit dem Farbkonzept; Yoga-Lehre an das System angleichen (Bänder statt Kästchen, Lila nur als Kennzeichen). | M |
| S-77 | – (UX-Prüfung, Danach) | Nach dem Release neu ansehen: eigene Wahl „Form bewegt sich auch reduziert“ (SI-A6), Raum auf Tablets 600 dp breit, Dauerton mit Audio-Priorität und Gong vorab, Audiofokus beim Atmen, pausierte Sitzung nach langer Zeit schließen, Bluetooth-Versatz, Lasche folgt dem Finger, „Mehr“ unten (Einhand). | M |
| S-78 | MOTION-04 | Die Schicht von unten (`AtemSheet`) gleitet mit der Bewegung von M3; `ModalBottomSheet` nimmt keine eigene Kurve an (STYLEGUIDE §8). Erst mit einer neuen M3-Fassung oder eigenem Gerüst. | S |
| S-61 | MUSTER-05 | Zweistufiges Löschen (`rememberArmedConfirm`) im Compose-Test mit Uhr +4 s und mit Bedienungshilfe. | S |

Kleinere Punkte ohne ID (Gong-Import auf wählbare Werte, `withinCreationRules` im `DailyPatternGoldenTest`, Fall für den `corruptionHandler` u. a.) führt der Bericht unter „Niedrig, bei Gelegenheit“.

### Automatisierung

| ID | Aufgabe | Aufwand |
|---|---|---|
| A-10 | vorgezogen (Qualitätsbericht): Compose-Semantiktests – `enableAccessibilityChecks()` im `ScreenshotHarness`, Live-Regionen je Szene zählen (A11Y-04), Glyphen als eigene Fokus-Stopps melden (A11Y-06) | M |
| A-22 | monatlicher OSV-Abgleich der nativen Komponenten (sherpa-onnx, onnxruntime, espeak-ng) aus einer kleinen SBOM-Liste (SEC-SUP-03) | M |
| A-25 | Vorschau v3 quer (RN-40, Scheibe 7 P4): Atmen quer mit der Tafel darunter ist nicht gebaut („Stille einrichten“ mit Form links, Wahl rechts steht seit den Prüfbefunden). Eigentümer-Frage vor dem Bau: Scrollen nach unten zur Tafel stößt sich mit der Geste „nach unten = In die Stille“ und mit Ruhe-Ansicht und „Beim Atmen dunkel“. SEITE-03 hält bei Schrift 2,0 überall (≥ 220 dp). Ein wegklappender Kopf wie 2.11 wäre erst bei einem Verstoß nötig. Frage: EF-24. | M |
| A-26 | Prüfung `SICHT` (SEITE-03) misst die Quer-Szenen in voller Fensterhöhe ohne Status- und Navigationsleiste; wie in `landscape` von 2.11 die Höhe des Geräts abzüglich der Leisten nehmen (Gerät quer etwa 312 dp statt 360 dp). | S |
| A-27 | nur nach Zusage: Upgrade-Fixture mit Room-Schema 6 (öffentlicher Stand 14b340d) durch `AppContainer` wie `UpgradeFromV211Test`; heute deckt den Weg nur `DatabaseMigrationTest` (MigrationTestHelper) | S |
| A-14 | Check `icon-size` (ICON-01, LAYOUT-04): `Icon(` ohne Größen-Token außerhalb von `AppIconButton`; regulär nicht ohne Fehlalarm, erst mit Parser | S |

### Design und Code

| ID | Regel | Befund (Ort) | Aufwand |
|---|---|---|---|
| S-41 | CODE-01, -02 | Bewusst offen (Architektur-Review), Rest: lange Composables aufteilen (S-55); `javaClass` als expect/actual für KMP. Der gemeinsame Ablauf-Kern ist mit 3.0 gebaut (`SessionEngine`), `SectionHeader` hängt nur noch am Parkplatz (Q1). | L |
| S-62 | MUSTER-09 | nur auf Zuruf: Embeddings für die Befindens-Suche (erst bei Hunderten freier Inhalte sinnvoll) | L |
| S-68 | CODE-01 | nur nach Zusage: Domain-Code ohne Nutzer seit 3.0 entfernen – `DayPart`, `dayPartOf`, `NIGHT_END_HOUR`, `recentlyPracticed` (`Practiced.kt`), `approxMinutes`, `STRONG_LABEL`, `SessionClock`, `SessionSummary`/`sessionSummary`. Nicht `LogGroup` (Meins nutzt es abgeleitet); je Kandidat mit dem Compiler bestätigen. Auf `build/v3-empfehlungen` entfernt (E18). | S |
| S-79 | PERF-01, R-PERF | Atemfigur: je Bild entstehen zwei kleine Objekte (`Pose`, `BreathFormState`), bei 120 Hz etwa 240 je Sekunde (Prüfung 2026-12-04; schon vor der Scheibe so). Nur angehen, wenn der Prüfstand am Gerät verspätete Bilder zählt: `Pose` als veränderlichen Halter im `drawWithCache`, den Zustand ohne neue data class lesen. | S |
| S-63 | FARBE-02 | Freie Alpha-Konstanten außerhalb von `ui/theme/` (`AURA_LAYER` in `VayuFigure` – auf `build/v3-empfehlungen` mit der Seite gelöscht, E18 –, Glow-Alpha in `BreathingCircle`) als Tokens in `Color.kt` und §2.2 führen; `alpha-literal` findet benannte Konstanten nicht. | S |
