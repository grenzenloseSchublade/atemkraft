# Spezifikation: Alle Übungen (v3, Scheibe 3)

Stand 2026-12-02, Neubau v3.0 Scheibe 3, Pakete P2 (Liste, Familien, Filter, Register, Gewohnheiten, eigene Muster) und P3 (Anlässe, Suche, Fokus-Sprung), dazu die Befunde der Prüfer. Seit dem Umschalten (Phase 5) in Release und Debug; den Schalter `V3_UI` gibt es seit P5-3 nicht mehr. Baut auf [v3-raum.md](v3-raum.md) und [v3-ablauf.md](v3-ablauf.md) auf. Grundlage: Tafeln RN-13, RN-14 (#s-478, #s-yoga, #s-fam, #leer, #s-eigen, #bis3, #filter, #az, #reg-form), RN-46, RN-42 #filter-leer, RN-12, [RN-NOTIZEN](../konzept/tafeln/RN-NOTIZEN.md), Abdeckung Nr. 5, 12–19, 21–33, 132, N11, Befunde AB-05, SA-09, SA-14, SA-24, KL-13.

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
| Anlass, Suche (rein) | `uebungenView` mit `anlass`/`query` → `AnlassView`, `SucheView` | Anlass aus den Daten von `Situations`; Suche nur über `SituationSearch.search` (eingebaute Übungen mit Sitzung und eigene Muster als Namen, `Situations.all`, `Areas.all`, `Pranayama.exerciseIds`, `JvmUnicodeNormalizer`), eigene Muster getrennt über `ExerciseIds.savedIdOf` |
| Verweis auf die Familie | `:core:domain` `moreFamilyFor` | Regel von 2.11: Familie des Anlasses, nur wenn sie mehr zeigt und nicht schon Treffer ist; 2.11 (`HomeScreen`) nutzt dieselbe Funktion |

## Anatomie RN-13

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Zurück („Zurück zu Mehr“ bzw. „Zurück in den Raum“; mit Anlass oder Suche „Zurück zu Alle Übungen“), „Alle Übungen“ | `PageHeader`, `paneTitle` |
| Suche | Pille „Name, Anlass oder Wort“ | `SearchPill`; Text nur im `rememberTextFieldState` der Seite |
| Werkzeugzeile | zwei leise Knöpfe „Anlässe“ und „Filtern und ordnen“ (mit Anlass nur „Anlässe“); gilt etwas anderes als „Nach Familie“, darunter leise, was gilt, mit der Zahl („Bis 3 min · 4 Übungen“, „Nach A–Z · 17 Übungen“) | `SecondaryButton` in einer `FlowRow` (Entscheid 2026-12-05: Anlässe und Filter zugeklappt in einer Zeile; vorher sieben Chips und eine Filterzeile vor der ersten Übung); „Filtern und ordnen“ heißt „Filtern und ordnen: Nach Familie, 17 Übungen“; Ziele des Fokus: „Anlässe“ nach „Alle Übungen ›“, „Filtern und ordnen“ nach „Filter zurücksetzen“ auf der Seite |
| Blatt „Anlässe“ | sieben Chips (Stress, Kurzatmig, Schlafen, Fokus, Wach, Erschöpft, Ankommen) | `AtemSheet`, `ToggleChipRow` kompakt, gewählt wie überall (E-11: Fläche mit Glut-Rand); gewählt „gewählt. Tippen hebt den Anlass auf“; eine Wahl schließt das Blatt, der Kopf des Anlasses bekommt den Fokus |
| Blatt „Filtern und ordnen“ | Label „FILTER“ mit Zahl „17 Übungen“; Chips „Bis 3 min“ · „Ohne Halten“ · „Aus dem Yoga“; mit Filter „Filter zurücksetzen“; ohne Filter „ORDNEN NACH“ Familie · Atemform · A–Z | `AtemSheet` (MUSTER-11: sofort wirksam), `GroupLabel`, `ToggleChipRow` und `ChoiceRow` kompakt, gewählt wie überall (E-11); die Zahl ist die eine Live-Region der Liste (höflich, entprellt 600 ms); nach „Filter zurücksetzen“ geht der Fokus an „Filter“ |
| Familie | Kopf „Beruhigen“ mit „9 Übungen“, Zeilen | `SectionHeader` mit Zahl; „Aktivieren“ mit dem Warnsatz darüber (`CautionLine`, `Situations.INTENSE_WARNING`) |
| Gewohnheiten | Kopf „Gewohnheiten · 3 zum Lesen“, „Gewohnheiten übst du im Alltag, ohne Takt in der App. Ihre Tafel erklärt, wie.“, Nasenatmung, Buteyko, SKY (von der Basis zum Kursprogramm, `Habits.order` in `:core:content`) | Zeile ohne Dauer, Kurve und ▶, mit Chevron (SA-24); nur nach Familie und ohne Filter |
| Eigene Muster | Kopf „Eigene Muster · 2 Muster“, Zeilen mit „eigenes Muster“, „Neue Muster entstehen in Meins ›“ | AB-05; nur, wenn es welche gibt |
| Fuß | „◉ hinter dem Namen: Tut mir gut – deine Markierung, keine Bewertung“ | nur, wenn ein Zeichen dasteht; TalkBack: „Zeichen Tut mir gut hinter dem Namen: …“ (das Zeichen ist stumm) |

Zeile (`ExerciseRow`, seit 2026-12-05 Titel + eine Meta-Zeile): graue Rhythmuskurve (ab Schrift 1,5 weg), Name (Regular) mit ◉ als Linien-Marke, ▶; darunter Dauer (mit gespeicherter Anpassung, Regel der Raum-Bänder: „10 min“, „ab 3 min“, „unter 1 min“), Studienlage als Punkte, „eigenes Muster“, bei intensiven nur ⚠ (der Warnsatz steht einmal je Gruppe). Kein Satz mehr in Liste, Anlass und Suche: der Teaser steht nur auf der Tafel. Zwei Fokus-Stopps: „Name, Dauer, Studienlage[, nur gesund und ausgeruht][, Tut mir gut]“ und „Name beginnen“.

Kurve (`Exercise.listRhythm`, `:core:domain`, RN-NOTIZEN „Tabelle Übung → Pfad“): eine ganze Runde – Nadi Shodhana zwei Wellen; bei mehreren Teilen je Runde jeder Teil, ein wiederholter mit vier Wiederholungen und gestauchten Breiten (Wim Hof: Zacken, Ausatmen, Halten leer, Einatmen, Halten voll, Ausatmen; Feueratmung: Stöße unter dem vollen Atem, dann eine kleine Welle für das lockere Atmen). Jede Übung mit Sitzung hat eine; nur Gewohnheiten nicht. Die Kurve der Detailseite von 2.11 und die Atemfigur des Raums bleiben bei `breathRhythm`.

## Suche und Anlässe

Zustände derselben Seite, entweder–oder wie 2.11: Ein Anlass-Chip leert die Eingabe, eine Eingabe hebt den Anlass auf (`InputTransformation`, nur bei Eingaben). Mit Anlass oder Suche ruhen Filter und Ordnen (sie bleiben gemerkt); in der Suche ruhen auch die Anlass-Chips.

| Zustand | Aufbau (Reihenfolge der Tafel) |
|---|---|
| Anlass (RN-46) | Werkzeugzeile mit „Anlässe“ (zum Wechseln; das Blatt markiert den gewählten mit Glut-Rand); `SectionHeader` Wort mit Zahl („2 Übungen“, „2 Übungen · 2 Gewohnheiten“; Live-Region); bei „Kurzatmig“ der Notruf-Satz als `CautionLine` vor allem anderen (ohne Dialog, macht den Anlass nicht intensiv); Begründungssatz; mit kräftigen Übungen „SANFT“ und „KRÄFTIG“ mit dem Warnsatz direkt darüber; Gewohnheiten („Ohne Takt, für den Alltag über Wochen.“, Zeilen ohne Satz); „Mehr: <Familie> ›“ (nur mit Mehrwert, `moreFamilyFor`); „Muster des Tages ›“; „Alle Übungen ›“ |
| Suche „478“ (#s-478) | „NACH NAME“ · „1 Übung“ (trifft der Name eine Gewohnheit, etwa „Sudarshan“: „1 Gewohnheit“, Zeile ohne ▶), die Zeile; Hinweise „Ziffern ab drei treffen den Namen …“ und „Anlässe, Filter und Ordnen kommen zurück, wenn du die Suche leerst.“ |
| Suche „Yoga“ (#s-yoga) | „AUS DEM YOGA“ · „8 Übungen“, Satz zur Lernreihenfolge, „Mehr in der Yoga-Lehre ›“, die Übungen in der Reihenfolge der Lehre (weitere Namens-Treffer danach) |
| Suche „beruhigen“ (#s-fam) | `SectionHeader` „Beruhigen“ · „Familie · 9 Übungen“, drei Zeilen, „Dazu: …“ (die übrigen Namen), „Alle 9 zeigen“; „Aktivieren“ mit Warnsatz |
| Suche „Abend“ (#s-eigen) | „EIGENE MUSTER“ · „1 Muster“, Abendwelle; „PASST ZUM ANLASS“ · „1 Anlass“, Band „Schlafen · 3 Übungen“ (wählt den Anlass); Hinweis zu eigenen Mustern |
| Nichts gefunden (#leer) | „Nichts gefunden“ (Überschrift, Live-Region), „Die Suche kennt Alltagswörter … – keine Beschwerden.“, „VIELLEICHT PASST EIN ANLASS“ mit den sieben Chips, „Alle Übungen zeigen“ |

Eine Live-Region je Zustandswechsel, höflich, entprellt um `AtemMotion.SearchStatusSettle` (600 ms): die Trefferzahl der Filter (mit passenden eigenen Mustern „4 Übungen · 1 Muster“, nur Muster „1 Muster“), „Stress, 2 Übungen“ beim Anlass, in der Suche die Zusammenfassung aller Gruppen („Nach Name: 1 Übung“, „Eigene Muster: 1 Muster, Passt zum Anlass: 1 Anlass“) bzw. „Nichts gefunden“. Die Ansage hängt am ersten Kopf des Zustands. Sichtbar wechselt die Zahl sofort; für TalkBack trägt der Knoten nur die feststehende Ansage (`clearAndSetSemantics`), er ändert sich also einmal je Zustandswechsel und spricht nicht je Buchstabe oder Tipp. Ein eben erschienener Knoten ist stumm, bis die Ansage seines Zustands feststeht. Beim Öffnen der Seite, auch wenn die gespeicherten Werte nachkommen, sagt sie nichts: Das ViewModel beginnt mit der Liste aus Standardwerten (17 Übungen, sieben Anlässe), und die Ansage gilt ab `loaded` sofort.

**Zurück**, wie 2.11 (Nutzer 2026-10-24): Das System-Zurück schließt mit Fokus im Feld nur die Tastatur; sonst leert es Eingabe und Anlass; erst danach verlässt es die Seite. Der Kopf heißt „Zurück zu Alle Übungen“ und leert, solange Suche oder Anlass gelten; bei einer Eingabe unter drei Buchstaben (noch keine Suche, die Liste steht) führt er dorthin, wohin sein Name sagt.

**Fokus-Sprung** (KL-13, SA-14, A11Y-07): „Mehr: <Familie> ›“ und „Alle 9 zeigen“ leeren Suche, Anlass und Filter, stellen die Ordnung auf Familie (`UebungenViewModel.showFamilies`), scrollen zum Familienkopf (bei „Bewegung reduzieren“ ohne Animation) und geben ihm danach den Fokus (`FocusRequester` am Titel, der dafür `focusable` wird); „Alle Übungen ›“ und „Alle Übungen zeigen“ springen an den Anfang, Fokus auf „Anlässe“. Verschwindet, was getippt wurde, geht der Fokus weiter, statt ins Leere: „Filter zurücksetzen“ (unter den Chips und im leeren Zustand) → „Filter“; ein Anlass aus der Suche (Band „Passt zum Anlass“, „Vielleicht passt ein Anlass“) → Kopf des Anlasses; ✕ in der Pille → das Feld. Die Liste scrollt dafür nur, wenn das Ziel nicht im Bild ist. Route-Parameter `anlass` (Name einer `Situation`) und `order` wirken beim Öffnen (für „Anlass: Wach“ aus RN-17 und Wege aus Wissen).

## Zustände

| Zustand | Inhalt |
|---|---|
| Familie (Grund) | vier Familien 9 · 2 · 4 · 2 = 17 Übungen, Gewohnheiten, eigene Muster |
| Atemform | Gruppen Gleichmäßig, ohne Halten · Langer Ausatem · Mit Halten · In Stufen · Kräftig (Warnsatz darüber); eigene Muster nach ihrer Form darin; keine Gewohnheiten |
| A–Z | Buchstaben als leise Unterköpfe in 14 sp `Text3` (Ziffern unter „0–9“, gesprochen „Ziffern“), deutsch sortiert, eigene Muster darin (19 Einträge mit zwei Mustern); Warnsatz unter einem Buchstaben mit intensiver Übung (F, W) |
| Filter | eine Trefferliste ohne Köpfe in Familien-Reihenfolge, mit „Aus dem Yoga“ in der Reihenfolge der Lehre (Satz „In der Reihenfolge der Yoga-Lehre, vom Einstieg zum Fortgeschrittenen.“); passende eigene Muster darunter; Ordnen und Muster des Tages ruhen und kommen mit „Filter zurücksetzen“ wieder. „Bis 3 min“ = Physiological Sigh, 4-7-8, Bhramari, Box; alle drei = Bhramari |
| Filter leer | „Keine Übung passt zu allen Filtern.“ + „Filter zurücksetzen“; die Zahl sagt „Keine Übung“ (angesagt: der Satz) |

## Wege

| Von | Nach | Tipps |
|---|---|---|
| Raum › Mehr › Alle Übungen | Seite (Ebene 1); Zurück öffnet Mehr wieder (NF6) | 2 |
| Fuß von RN-2 „Alle Übungen“ | Seite; Zurück in den Raum | – |
| ▶ an einer Zeile | Countdown im Vollbild über der Liste (`RaumViewModel.startExercise`); intensiv erst die Sicherheitsfrage, läuft etwas, die Nachfrage | 3 ab Raum (K7) |
| Zeile | Tafel (Ebene 2, Scheibe 4: `TafelRoute(id, LIST, title)`, [v3-tafel.md](v3-tafel.md), auch eigene Muster); Zurück heißt „Zurück zu Alle Übungen“ (`TafelBack.LIST`); Filter, Ordnung und Stelle der Liste bleiben | – |
| „Muster des Tages ›“ | Blatt „Muster des Tages“ über der Liste (Scheibe 5, RN-26); Schließen bleibt hier, „Unter der Form ›“ öffnet die Tafel des Tagesmusters (Zurück zur Liste) | – |
| „Mehr in der Yoga-Lehre ›“ | Yoga-Lehre (RN-38, `LehreRoute`, Scheibe 6 P3; Zurück zu Alle Übungen); eine Übung darin ersetzt die Lehre im Stapel (Tafel, Tiefe ≤ 2) | – |
| „Neue Muster entstehen in Meins ›“ | Meins (`MeinsRoute(LIST)`, Zurück zu Alle Übungen) | – |
| Zeile unter einem Anlass oder in der Suche | Tafel; Zurück: Anlass bzw. Suchtext und Stelle bleiben | – |
| Band „Passt zum Anlass“ | wählt den Anlass (leert die Eingabe) | – |
| Ende „Zurück in den Raum“ | Raum, auch wenn auf der Liste begonnen wurde (`popBackStack(RaumRoute)`), Mehr bleibt zu | – |

Alle Wege nur aus dem aktiven Ziel (ein zweiter Tipp in der Animation öffnet nichts doppelt). ▶ beginnt nichts doppelt: Solange `startExercise` die Anpassung liest, gilt ein zweiter Tipp nicht.

## Speichern

Kein neuer Schlüssel, keine Berechtigung, keine Verbindung. Markierungen, Anpassungen und eigene Muster sind die von 2.11; Filter, Ordnung und Anlass leben nur im Zustand der Seite (`SavedStateHandle`, wie `rememberSaveable` in 2.11). Der Suchtext lebt nur im `rememberTextFieldState` der Seite und als Wert im Speicher des `UebungenViewModel` (`setQuery`), nie im `SavedStateHandle`, in DataStore oder im Log (SEC-PRIV-06); die Pille hat keine Autokorrektur und bittet die Tastatur, nichts zu lernen.

## Abweichungen

- **„Bis 3 min“ zählt die gespeicherte Anpassung** (RN-42 #filter-leer, abdeckung Nr. 33): 2.11 rechnet mit der Standarddauer. Mit den eingebauten Werten passt immer Bhramari; leer wird die Liste erst, wenn eine Übung angepasst ist. Bestätigung durch den Eigentümer offen.
- **Dauer-Texte** nach der einen v3-Regel des Raums („unter 1 min“, „ab 3 min“, „2 min“), nicht „24 s“, „4 Runden“, „ca. 2 min“ wie auf RN-13.
- **Mit Filter** stehen Ordnen und „Muster des Tages“ nicht da (wie RN-14 #bis3); die Ordnung bleibt gemerkt.
- **Register Körper** fehlt bis zur Scheibe Wissen/Körper (Inhalt „setzt hier an“, Zonen-Seiten RN-8).
- **Reihenfolge in Atemform-Gruppen** folgt den Familien (wie die Liste); RN-14 #reg-form ordnet einzelne Gruppen anders (Box vor 4-7-8, Dirgha zuerst).
- **Sätze eigener Muster** sind die erzeugten (`shortDescription`, „Einatmen 4 s · Ausatmen 8 s. …“), nicht „Von dir gestaltet: …“ wie auf der Tafel; sie brechen nur an ihren Punkten um.
- **Gewählte Chips** wie überall (E-11, entschieden 2026-12-02: Fläche mit Glut-Rand); Familie nur als Wort (E-2/F6 offen).
- **Am Ende der Liste** (nach den Gruppen, ohne Filter): „Muster des Tages ›“ (`BandRow`, öffnet das Blatt über der Liste, [v3-meins.md](v3-meins.md)) und „Mehr in der Yoga-Lehre ›“, dann die Legende: die drei Studienpunkte mit ihrem Wort (immer, TalkBack ein Satz; Vorschlag E5) und ◉ (nur, wenn etwas gemerkt ist) – erst der Inhalt, dann, was weiterführt. Bei 360 dp und Schrift 1,0 stehen auf einem 800 dp hohen Gerät drei Übungen im ersten Bild, auf 360 × 640 zwei (die Sätze der Liste nach Familie brauchen den Platz; `v3FilterBlatt`).
- **Yoga-Lehre** war bis Scheibe 6 P3 ein Übergang im alten Look; seitdem die v3-Seite (RN-38).
- **Anlass-Treffer der Suche** stehen als Band „Passt zum Anlass“ (RN-14 #s-eigen), das den Anlass wählt – in 2.11 standen die Empfehlungen aufgeklappt in der Suche (ein Tipp mehr). Das Echo des getroffenen Worts („„abends“ gehört zu diesem Anlass“) kennt `SituationSearch` nicht; das Band sagt nur die Zahl („Schlafen · 3 Übungen“).
- **„Mehr: Atem schulen“** unter „Kurzatmig“ (RN-46) steht nicht: Die Familie zeigt nur die zwei Übungen der Empfehlung (Regel von 2.11, `moreFamilyFor`).
- **„Sanft“** steht als Label über den sanften Übungen eines Anlasses mit kräftigen (RN-46 #wach); 2.11 hatte nur „Kräftig“.
- **„Aus dem Yoga“ in der Suche** in der Reihenfolge der Lehre (RN-14 #s-yoga); 2.11 zeigte die Treffer in Familien-Reihenfolge.
- **Getroffene Familie** zeigt drei Zeilen und die übrigen als Namen („Dazu: …“, volle Namen, RN-14 kürzt „Viloma II“); „Alle 9 zeigen“ springt in die Liste (in 2.11 stand die ganze Familie in der Suche).
- **Hinweis „Anlässe, Filter und Ordnen kommen zurück …“** steht unter jeder Suche mit Treffern, nicht nur bei „478“.
- **Zurück-Abfangen** für Suche und Anlass folgt 2.11 (2026-10-24), nicht navigation N4; ohne Vorschau-Animation.
- **Gewohnheiten in der Suche:** Ihr Name trifft (sie stehen auf dieser Seite als Zeilen; in 2.11 standen sie nicht in der Liste und blieben bei ihrem Anlass). „Yoga“ zeigt weiter nur Übungen mit Sitzung.
- **Kopf klappt nicht weg** (navigation.md §7, Seiten „Kopf klappt beim Scrollen weg“): wie auf den übrigen Seiten der Vorschau (Stille, Einstellungen) steht `PageHeader` fest. Das Wegklappen kommt einmal für alle Seiten in `PageHeader` (gleiches Verhalten überall), nicht nur hier; offen.
- **Anlass-Chips** sind Kontrollkästchen mit Zustand „gewählt“ und dem Namen der Aktion „Anlass wählen“/„Anlass aufheben“ (die Tafel sagt beides im Namen: „gewählt. Tippen hebt den Anlass auf“). Ein Optionsfeld ließe sich nicht wieder abwählen; eine Rolle „Umschaltfläche“ (`aria-pressed`) kennt Compose nicht.
- **Gate FOKUS-SPRUNG** (ist-ziel Schritt 10) fehlt noch: Die Sprünge belegen zwei Robolectric-Fälle (Familie, „Filter zurücksetzen“); das Gate über alle Sprünge der Matrix kommt mit der Scheibe Wissen.

## Prüfung

**Stand 2026-12-05 (Tests verschlankt, [DECISIONS](../DECISIONS.md)):** Die hier genannten Einzeltests und Szenen sind in den Szenen-Katalog des `ScreenshotTest`, die Wege-Tabellen des `RaumNavigationTest`, `InhaltsMatrixTest`, `KeineAuswertungTest` und `EingefroreneNamenTest` aufgegangen oder gestrichen; was heute prüft, steht in [CHECKS.md](../CHECKS.md#weitere).

`UebungenListTest` (Anlass: Wach sanft vor kräftig mit Warnsatz, Kurzatmig mit Notruf-Satz zuerst, Gewohnheiten und ohne „Mehr“, Stress mit „Mehr: Beruhigen“; Suche: „478“, „Yoga“ in Lernreihenfolge, „beruhigen“ als Familie 9/3/6, „Abend“ mit eigenem Muster und Anlass Schlafen, „Kopfschmerzen“ leer, „ab“ noch keine Suche; Grundliste 9/2/4/2, Gewohnheiten ohne Sitzung, eigene Muster mit Anpassung, Markierungen; Filter UND, „Bis 3 min“, alle drei, Bhramari auf 5 min → leer, Yoga in Lernreihenfolge, eigene Muster gefiltert; Atemform und A–Z mit 19 Einträgen, Warnsatz-Orte; Gewohnheiten in der Reihenfolge der Tafel, „Sudarshan“ findet SKY, nur eigene Muster gefiltert zählt die Zahl sie), `BreathShapeTest` (Atemform; Listenkurve: jede Übung mit Sitzung hat eine; Wim Hof, Feueratmung, Nadi Shodhana; stetig), `RaumNavigationTest` („Alle Übungen – Wege, Beginnen, Sicherheitsfrage, Tafel (Zurück heißt „Zurück zu Alle Übungen“) und zurück, „Filter zurücksetzen“ gibt „Filter“ den Fokus“, „– Nachfrage bei laufender Übung, Zurück in den Raum am Ende“, Neuerstellen behält Filter und Suchtext, DataStore enthält ihn nie; „Anlass und Suche“: Anlass → Tafel → Zurück, „Mehr: Beruhigen ›“ setzt den Fokus auf den Kopf, Zurück erst Tastatur, dann Suche, dann Seite). Szenen auch `v3_anlass_stress`, `_kurzatmig`, `_wach`, `v3_suche_478`, `_yoga`, `_beruhigen`, `_abend`, `_leer` (bei Schrift 2,0 auch 412 dp), `v3_suche_quer`. Szenen `v3_alle_uebungen`, `_bis3`, `_filter`, `v3_filter_leer`, `_atemform`, `_az`, `_minimiert` (bei Schrift 2,0 auch 412 dp), `v3_sicherheit_liste`, `v3_alle_uebungen_quer` (Gates WORTBRUCH, ABGESCHNITTEN, TIPPFLAECHE, ANATOMIE). Das Gate ANATOMIE endet ein Band jetzt spätestens am Rand seiner Scroll-Fläche (die Mini-Leiste darunter gehört nicht zu ihm).
