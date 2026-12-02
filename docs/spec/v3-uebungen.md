# Spezifikation: Alle Übungen (v3, Scheibe 3)

Stand 2026-12-02, Neubau v3.0 Scheibe 3, Paket P2 (Liste, Familien, Filter, Register, Gewohnheiten, eigene Muster). Suche und Anlässe folgen in Paket P3. Nur im Debug-Build hinter `BuildConfig.V3_UI`. Baut auf [v3-raum.md](v3-raum.md) und [v3-ablauf.md](v3-ablauf.md) auf. Grundlage: Tafeln RN-13, RN-14 (#bis3, #filter, #az, #reg-form), RN-42 #filter-leer, RN-12, [RN-NOTIZEN](../konzept/tafeln/RN-NOTIZEN.md), Abdeckung Nr. 5, 12, 21–33, 132, N11, Befunde AB-05, SA-09, SA-24.

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| Liste (rein) | `:feature:uebungen` `UebungenList.kt` (`uebungenView`) | Gruppen nach Familie, Atemform oder A–Z, Trefferliste der Filter, Gewohnheiten, eigene Muster, Warnsatz-Ort; Filter über `ExerciseFilters.matches` mit den angepassten Übungen (`SessionPlanFactory.adjusted`) |
| ViewModel | `UebungenViewModel` | Markierungen, eigene Muster, je Übung die Anpassung (ab Erzeugung gesammelt), Muster des Tages (ruhig/aktivierend); Filter und Ordnung im `SavedStateHandle` (kein gespeicherter Schlüssel), Ordnung anfangs aus der Route |
| Seite | `UebungenScreen` | Seitentyp Liste: `PageHeader`, `LazyColumn` bis `ContentMaxWidth` mittig, Mini-Leiste unten |
| Atemform | `:core:domain` `BreathShape`, `breathShapeOf` | aus den Segmenten berechnet: kräftig (intensiv) → in Stufen → mit Halten → langer Ausatem (Nachatmen oder Aus ≥ 1,6 × Ein) → gleichmäßig; Test `BreathShapeTest` gegen RN-14 #reg-form |
| Yoga-Reihenfolge | `ExerciseFilters.yogaOrdered` | Reihenfolge der Lehre; 2.11 (`HomeScreen`) nutzt dieselbe Funktion |
| Beginnen | `RaumViewModel.startExercise(id)` | wie jedes Beginnen im Raum: gespeicherte Anpassung, intensiv erst die Sicherheitsfrage, läuft etwas, die Nachfrage; auch eigene Muster (`ExerciseRepository.byId`) |
| Fragen | `RaumQuestions` | Sicherheitsfrage und Nachfrage, einmal in der Schale über dem NavHost (über jeder Seite, nie doppelt) |

## Anatomie RN-13

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Zurück („Zurück zu Mehr“ bzw. „Zurück in den Raum“), „Alle Übungen“ | `PageHeader`, `paneTitle` |
| Filter | Label „FILTER“ mit Zahl „17 Übungen“; Chips „Bis 3 min“ · „Ohne Halten“ · „Aus dem Yoga“; mit Filter „Filter zurücksetzen“; „Mehr in der Yoga-Lehre ›“ | `SectionLabel` (Überschrift), `ToggleChipRow` kompakt (Kontrollkästchen mit Zustand, Glut-Rand `ListChoiceSelection`, bricht zwischen ganzen Chips um); die Zahl ist die eine Live-Region der Seite (höflich, entprellt 600 ms) |
| Ordnen nach | Familie · Atemform · A–Z | `ChoiceRow` kompakt mit Glut-Rand; nur ohne Filter |
| Muster des Tages | „Muster des Tages“, „Heute ruhig · oder selbst gestalten“ (aktivierend: „Heute sanft aktivierend · …“) | `BandRow`; bis Scheibe 5 ein ehrlicher Platzhalter; nur ohne Filter |
| Familie | Kopf „Beruhigen“ mit „9 Übungen“, Zeilen | `GroupHeader`; „Aktivieren“ mit dem Warnsatz darüber (`CautionLine`, `Situations.INTENSE_WARNING`) |
| Gewohnheiten | Kopf „Gewohnheiten · 3 zum Lesen“, „Gewohnheiten übst du im Alltag, ohne Takt in der App. Ihre Tafel erklärt, wie.“, Nasenatmung, Buteyko, SKY | Zeile ohne Dauer, Kurve und ▶, mit Chevron (SA-24); nur nach Familie und ohne Filter |
| Eigene Muster | Kopf „Eigene Muster · 2 Muster“, Zeilen mit „eigenes Muster“, „Neue Muster entstehen in Meins ›“ | AB-05; nur, wenn es welche gibt |
| Fuß | „◉ hinter dem Namen: Tut mir gut – deine Markierung, keine Bewertung“ | nur, wenn ein Zeichen dasteht |

Zeile (`ExerciseRow`): graue Rhythmuskurve (ab Schrift 1,5 weg), Name mit ◉ als Linien-Marke, ▶; darunter Dauer (mit gespeicherter Anpassung, Regel der Raum-Bänder: „10 min“, „ab 3 min“, „unter 1 min“), Studienlage, „eigenes Muster“, „nur gesund & ausgeruht“, der Satz (`shortDescription`; nach Atemform und A–Z ohne Satz, wie RN-14). Zwei Fokus-Stopps: „Tafel: Name, Dauer, Studienlage[, nur gesund und ausgeruht][, Tut mir gut]“ und „Name beginnen“.

## Zustände

| Zustand | Inhalt |
|---|---|
| Familie (Grund) | vier Familien 9 · 2 · 4 · 2 = 17 Übungen, Gewohnheiten, eigene Muster |
| Atemform | Satz „Wie der Atem läuft: …“, Gruppen Gleichmäßig, ohne Halten · Langer Ausatem · Mit Halten · In Stufen · Kräftig (Warnsatz darüber); eigene Muster nach ihrer Form darin; keine Gewohnheiten |
| A–Z | Buchstaben (Ziffern unter „0–9“, gesprochen „Ziffern“), deutsch sortiert, eigene Muster darin (19 Einträge mit zwei Mustern); Warnsatz unter einem Buchstaben mit intensiver Übung (F, W) |
| Filter | eine Trefferliste ohne Köpfe in Familien-Reihenfolge, mit „Aus dem Yoga“ in der Reihenfolge der Lehre (Satz „In der Reihenfolge der Yoga-Lehre, vom Einstieg zum Fortgeschrittenen.“); passende eigene Muster darunter; Ordnen und Muster des Tages ruhen und kommen mit „Filter zurücksetzen“ wieder. „Bis 3 min“ = Physiological Sigh, 4-7-8, Bhramari, Box; alle drei = Bhramari |
| Filter leer | „Keine Übung passt zu allen Filtern.“ + „Filter zurücksetzen“; die Zahl sagt „Keine Übung“ (angesagt: der Satz) |

## Wege

| Von | Nach | Tipps |
|---|---|---|
| Raum › Mehr › Alle Übungen | Seite (Ebene 1); Zurück öffnet Mehr wieder (NF6) | 2 |
| Fuß von RN-2 „Alle Übungen“ | Seite; Zurück in den Raum | – |
| ▶ an einer Zeile | Countdown im Vollbild über der Liste (`RaumViewModel.startExercise`); intensiv erst die Sicherheitsfrage, läuft etwas, die Nachfrage | 3 ab Raum (K7) |
| Zeile | Tafel (Ebene 2): bis Scheibe 4 der ehrliche Platzhalter mit dem Namen (`PlatzhalterRoute(title)`, auch eigene Muster); Zurück: Filter, Ordnung und Stelle der Liste bleiben | – |
| „Muster des Tages ›“ | Platzhalter `DAILY` (Scheibe 5) | – |
| „Mehr in der Yoga-Lehre ›“ | Yoga-Lehre von 2.11 im alten Look (`LehreUebergangRoute`, Übergang bis zur Scheibe Wissen); eine Übung darin ersetzt die Lehre im Stapel (Tafel-Platzhalter, Tiefe ≤ 2) | – |
| „Neue Muster entstehen in Meins ›“ | Platzhalter Meins | – |
| Ende „Zurück in den Raum“ | Raum, auch wenn auf der Liste begonnen wurde (`popBackStack(RaumRoute)`), Mehr bleibt zu | – |

Alle Wege nur aus dem aktiven Ziel (ein zweiter Tipp in der Animation öffnet nichts doppelt).

## Speichern

Kein neuer Schlüssel, keine Berechtigung, keine Verbindung. Markierungen, Anpassungen und eigene Muster sind die von 2.11; Filter und Ordnung leben nur im Zustand der Seite (`SavedStateHandle`, wie `rememberSaveable` in 2.11).

## Abweichungen

- **„Bis 3 min“ zählt die gespeicherte Anpassung** (RN-42 #filter-leer, abdeckung Nr. 33): 2.11 rechnet mit der Standarddauer. Mit den eingebauten Werten passt immer Bhramari; leer wird die Liste erst, wenn eine Übung angepasst ist. Bestätigung durch den Eigentümer offen.
- **Dauer-Texte** nach der einen v3-Regel des Raums („unter 1 min“, „ab 3 min“, „2 min“), nicht „24 s“, „4 Runden“, „ca. 2 min“ wie auf RN-13.
- **Mit Filter** stehen Ordnen und „Muster des Tages“ nicht da (wie RN-14 #bis3); die Ordnung bleibt gemerkt.
- **Register Körper** fehlt bis zur Scheibe Wissen/Körper (Inhalt „setzt hier an“, Zonen-Seiten RN-8).
- **Reihenfolge in Atemform-Gruppen** folgt den Familien (wie die Liste); RN-14 #reg-form ordnet einzelne Gruppen anders (Box vor 4-7-8, Dirgha zuerst).
- **Sätze eigener Muster** sind die erzeugten (`shortDescription`, „Einatmen 4 s · Ausatmen 8 s. …“), nicht „Von dir gestaltet: …“ wie auf der Tafel; sie brechen nur an ihren Punkten um.
- **Gewählte Chips mit Glut-Rand** (E-11 offen, eine Stelle `ListChoiceSelection`); Familie nur als Wort (E-2/F6 offen).
- **Yoga-Lehre als Übergang** im alten Look (wie die Stimmen in Scheibe 2) bis zur Scheibe Wissen.

## Prüfung

`UebungenListTest` (Grundliste 9/2/4/2, Gewohnheiten ohne Sitzung, eigene Muster mit Anpassung, Markierungen; Filter UND, „Bis 3 min“, alle drei, Bhramari auf 5 min → leer, Yoga in Lernreihenfolge, eigene Muster gefiltert; Atemform und A–Z mit 19 Einträgen, Warnsatz-Orte), `BreathShapeTest`, `RaumNavigationTest` („Alle Übungen – Wege, Beginnen, Sicherheitsfrage, Tafel und zurück“, „– Nachfrage bei laufender Übung, Zurück in den Raum am Ende“, Neuerstellen behält Filter). Szenen `v3_alle_uebungen`, `_bis3`, `_filter`, `v3_filter_leer`, `_atemform`, `_az`, `_minimiert` (bei Schrift 2,0 auch 412 dp), `v3_sicherheit_liste`, `v3_alle_uebungen_quer` (Gates WORTBRUCH, ABGESCHNITTEN, TIPPFLAECHE, ANATOMIE). Das Gate ANATOMIE endet ein Band jetzt spätestens am Rand seiner Scroll-Fläche (die Mini-Leiste darunter gehört nicht zu ihm).
