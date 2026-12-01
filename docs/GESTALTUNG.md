# Atemkraft – Gestaltungsablauf

Stand: 2026-11-27. Phase P3 „Gestalten“ aus [VORGEHEN.md](VORGEHEN.md). Gilt für den Neubau v3.0 und für jede spätere neue oder grundlegend umgebaute Seite. Verbindlich
nach [PROCESS.md](PROCESS.md) (PROZ-10); Regelformat wie dort: `ID | Stufe | Regel | Warum | Prüfung`. Design-Regeln im
Einzelnen stehen im [Styleguide](STYLEGUIDE.md), dieser Ablauf regelt, **in welcher Reihenfolge** entschieden, entworfen,
gebaut und geprüft wird und **woran** man den Stand jederzeit ablesen kann.

Kurz: **Von oben nach unten entwerfen, von unten nach oben prüfen.** Erst das Gesamtkonzept, dann die Dinge der App
(Objekte), dann die Wege (Navigation), dann die Seitentypen, dann die einzelnen Seiten und ihre Zustände, dann Bau und
Abnahme. Jede Ebene wird an den konkreten Bildschirmen der Ebene darunter geprüft; was nicht passt, ändert ausdrücklich
die Ebene darüber oder wird als Abweichung festgehalten – nie stillschweigend.

Grundlagen: menschzentrierte Gestaltung nach ISO 9241-210 (verstehen → Anforderungen → gestalten → mit Menschen prüfen,
wiederholen), objektorientierte UX (Objekte, Beziehungen, Aktionen, Eigenschaften vor Bildschirmen), Atomic Design
(Bausteine → Templates = Seitentypen → Pages = Bildschirme, mit Rückwirkung), Material-3-Fensterklassen und kanonische
Layouts (List-Detail, Supporting Pane, Feed) für Querformat und große Bildschirme.

## 1. Ebenen

| Ebene | Inhalt | Quelle der Wahrheit (Repo) | Sicht im Canvas | Entscheidet |
|---|---|---|---|---|
| E0 Grundsätze | Leitplanken, Datenschutz, Evidenz, Ton | STYLEGUIDE §1, SECURITY.md, RECHERCHE.md | – | fest |
| E1 Gesamtkonzept | Personen und Situationen, Kern-Aufgaben, Leitidee, Kern-Ablauf, Erfolgsmaße, „bewusst nicht“ | `docs/konzept/gesamtkonzept.md` | Gesamtkonzept | Eigentümer |
| E2 Objektmodell | Objekte, Beziehungen, Aktionen, Eigenschaften; wo und wie jedes Objekt erscheint | `docs/konzept/objekte.md` | Objektkarte | Eigentümer |
| E3 Navigation | Tabs, Tiefe, Regel Seite/Blatt/Dialog/Vollbild, Zurück, Einstiege von außen, Fensterklassen | `docs/konzept/navigation.md`, `docs/spec/navigation.md` | Wegekarte | Eigentümer |
| E4 Seitentypen | je Typ eine Vorlage (Abschnitt 4) | STYLEGUIDE §4.6, Designsystem | je Typ eine Canvas-Seite | Eigentümer |
| E5 Seitenkonzepte | je Seite: Typ, Zweck, Fragen der Person, Aufbau aus den Zonen des Typs, Zustände, Erfolgsmaß, Offenes | `docs/spec/<seite>.md` | Seitenkonzept oben auf der Seite | Eigentümer |
| E6 Zustände | je Zustand Ist, Soll, Konzept | Canvas (Soll ist Entwurf, keine Vorschrift über E5 hinaus) | Zeilen Ist · Soll · Konzept | Eigentümer |
| E7 Bau und Abnahme | Compose-Seite im Gerüst ihres Typs, Screenshots, Gates, Gerät, Nutzertest | Code, Referenzbilder | Spalte „Gebaut“, Stand | Eigentümer |

Der Canvas „Atemkraft 3 – Gestaltung“ ist die **Sicht** auf diese Ebenen, das Repo die **Quelle**. Widersprechen sie
sich, gilt das Repo, und der Canvas wird nachgezogen.

## 2. Status

Jedes Element jeder Ebene (eine Person, ein Objekt, ein Seitentyp, eine Seite, ein Zustand) hat genau einen Status:

1. **Konzept** – beschrieben, nicht gezeichnet.
2. **Entwurf** – gezeichnet und gerendert geprüft (GEST-07), Fragen können offen sein.
3. **Entschieden** – vom Eigentümer freigegeben; offene Fragen sind beantwortet und in DECISIONS festgehalten.
4. **Gebaut** – in der v3-Vorschau umgesetzt, Gates grün, Screenshot im Canvas.
5. **Geprüft** – mit Menschen getestet (GEST-08) oder bewusst ohne Test freigegeben.
6. **Abgenommen** – am Gerät durch den Eigentümer bestätigt.

Stufe 3, 5 (ohne Test) und 6 setzt nur der Eigentümer. Die Tafel „Stand“ zeigt alle Elemente mit Status und Zahl der
offenen Fragen; sie wird nach jeder Änderung neu erzeugt.

## 3. Regeln

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| GEST-01 | MUSS | **Reihenfolge:** Ein Element der Ebene n wird erst „Entschieden“, wenn alles, worauf es sich stützt, auf den Ebenen darüber „Entschieden“ ist. Entwürfe vorab sind erlaubt und heißen „Erkundung“. | Sonst entstehen Seiten ohne tragendes Konzept und werden einzeln nachgebessert. | manuell: `/vorgehen pruefen` |
| GEST-02 | MUSS | **Rückkopplung statt Sonderweg:** Passt ein Zustand nicht in Objekt, Navigation oder Seitentyp, entsteht ein Eintrag in der Abweichungsliste (`docs/konzept/abweichungen.md`, Canvas „Abweichungen“) mit Vorschlag: Ebene darüber ändern oder Seite ändern. Im Code nur mit `// Abweichung <ID>:`. | Ausnahmen ohne Begründung sind der Ursprung der Uneinheitlichkeit. | manuell: `/vorgehen pruefen` gleicht Marker im Code mit der Liste ab |
| GEST-03 | MUSS | **Rückverfolgbarkeit:** Jedes Soll nennt Seite, Seitentyp, Route, Objekt und Kern-Aufgabe; jede Aussage im Konzept nennt ihre Quelle (Dokument und Abschnitt). | Man muss jeden Bildschirm bis zur Begründung zurückverfolgen können. | auto (geplant): Generator prüft Pflichtfelder |
| GEST-04 | MUSS | **Eine Quelle je Ebene** (Tabelle Abschnitt 1). Der Canvas wird aus dem Repo erzeugt oder nachgezogen, nie umgekehrt ohne Commit. | Zwei Wahrheiten driften. | manuell |
| GEST-05 | MUSS | **Entscheidungen** trifft der Eigentümer; jede wird mit Datum in DECISIONS.md festgehalten, bevor der Status „Entschieden“ gesetzt wird. | Nachvollziehbarkeit, kein Wiederaufrollen. | manuell |
| GEST-06 | MUSS | **Zustandsabdeckung:** Jede Seite hat Soll-Tafeln für Grundzustand, leer, laden (wenn asynchron), Fehler (wenn möglich), jedes Blatt und jeden Dialog, Schrift 2,0, quer und 360 × 640 dp – soweit der Typ sie kennt. | Die meisten Fehler sitzen in Randzuständen. | auto (geplant): Stand zählt fehlende Pflichtzustände je Typ |
| GEST-07 | MUSS | **Gerendert geprüft:** Kein Soll und kein Bau gilt als „Entwurf“ oder „Gebaut“, bevor es gerendert und gegen die Checkliste (Abschnitt 6) angesehen wurde. Nicht geprüfte Tafeln tragen „ungeprüft“. | HTML- und Compose-Code allein verraten Umbrüche, Größen und Überlappungen nicht. | manuell: Renderer; Bau: Gates |
| GEST-08 | SOLL | **Menschen prüfen:** Tab-Startseiten und Kern-Ablauf werden vor „Entschieden“ mit 3–5 Personen als Klicktest geprüft (Aufgaben aus E1, lautes Denken); nach dem Bau dieselben Aufgaben am Gerät. Befunde stehen im Konzept der Seite. | Ohne Analytik ist der Test die einzige Rückmeldung von außen. | manuell: Testprotokoll in `docs/recherche/` |
| GEST-09 | SOLL | **Erfolgsmaße:** Jede Kern-Aufgabe hat einen Zielwert (z. B. Erststart bis zum ersten Atemzug ≤ 3 Tipps; Aufgabenerfolg ≥ 4 von 5; SUS ≥ 80), gemessen vor und nach dem Bau. | „Besser“ muss überprüfbar sein. | manuell: Testprotokoll |
| GEST-10 | MUSS | **Bau nach Typ:** Eine Seite wird im Gerüst ihres Seitentyps gebaut (SEITE-01); „Gebaut“ nur mit grünen Gates der Test-Matrix (SEITE-08) und mit Screenshot in der Spalte „Gebaut“. | Die Gerüste tragen die Regeln, nicht jede Seite einzeln. | auto: Gates |
| GEST-11 | MUSS | **Änderung von oben:** Ändert sich ein entschiedenes Element auf E1–E4, fallen alle abhängigen Elemente darunter auf „Entwurf“ zurück und werden im Stand markiert. | Sonst gelten alte Freigaben für neue Grundlagen. | manuell; geplant: Abhängigkeiten im Generator |
| GEST-12 | MUSS | **Kein Bildschirm ohne Typ, kein Typ ohne Begründung:** Jeder Bildschirm gehört genau einem Seitentyp an; ein Typ rechtfertigt sich durch mindestens zwei Seiten oder einen eigenen Ablauf (Vollbild, Dialog). | Zu viele Typen sind keine Typen; zu wenige erzwingen Sonderwege. | auto (geplant): Tabelle Route → Typ |
| GEST-13 | MUSS | **Werkzeuge im Repo:** Renderer, Canvas-Generator und Schemas liegen unter `scripts/gestaltung/`, nicht nur in einem Scratchpad. | Der Ablauf muss wiederholbar sein. | manuell |

## 4. Was eine Seitentyp-Vorlage enthält

Jeder Typ wird auf einer eigenen Canvas-Seite gezeigt: links die **graue Vorlage** (nur Zonen und Maße, kein Stil),
rechts zwei bis drei echte Bildschirme, die ihm folgen. Die Vorlage legt fest:

1. Name, Zweck, für welche Objekte und Aufgaben (aus E2/E1).
2. Zonen von oben nach unten mit Höhe, fest oder scrollend, Pflicht oder optional.
3. Ort und Form der Hauptaktion (eine je Bildschirm), Ort der Nebenaktionen.
4. Kopf: Titel, Zurück, Icons (wie viele, welche Reihenfolge).
5. Tab-Leiste oder Rail: sichtbar, eingeklappt, keine.
6. Zustände: leer, laden, Fehler, Blatt, Dialog – mit Text- und Wegregel (SEITE-05).
7. Querformat und große Fenster: welches M3-Layout (eine Spalte, List-Detail, Supporting Pane, Feed), Spaltenbreiten.
8. Schrift 2,0: was umbricht, was kürzt, was zweizeilig wird; Mindestinhalt (SEITE-02/-03).
9. Barrierefreiheit: Überschriften, Fokus-Reihenfolge, Live-Region, paneTitle.
10. Bausteine aus dem Designsystem, die der Typ benutzt, und welche er verbietet.
11. Gates und Szenen, die jede Seite dieses Typs mitbringen muss.

## 5. Ablauf

| Schritt | Eingang | Tätigkeit | Ergebnis | Fertig, wenn | Entscheidet |
|---|---|---|---|---|---|
| 1 Gesamtkonzept | E0, Konzeptprüfung, Eigentümer | Personen und Situationen (3–5), Kern-Aufgaben je Person („Wenn …, will ich …, damit …“), Leitidee, Kern-Ablauf, Erfolgsmaße, „bewusst nicht“ | `gesamtkonzept.md`, Canvas „Gesamtkonzept“ | jede Kern-Aufgabe hat Person, Situation und Zielwert | Eigentümer |
| 2 Objektmodell | 1 | Objekte sammeln, Beziehungen, Aktionen (CTAs), Eigenschaften; je Objekt die Darstellungen (Zeile, Karte, Detail) | `objekte.md`, Objektkarte | jede Kern-Aufgabe lässt sich als Aktion an einem Objekt ausdrücken | Eigentümer |
| 3 Navigation | 1, 2 | Wo lebt welches Objekt; Regel Seite/Blatt/Dialog/Vollbild; Zurück; Einstiege von außen; Fensterklassen | `navigation.md`, Wegekarte | jede Kern-Aufgabe hat einen Weg mit Tipp-Zahl | Eigentümer |
| 4 Seitentypen | 2, 3 | Typen ableiten (Objekt × Aufgabe × Lage), Vorlagen nach Abschnitt 4, M3-Layouts zuordnen | STYLEGUIDE §4.6, Canvas je Typ | GEST-12 erfüllt, jede Vorlage vollständig | Eigentümer |
| 5 Stresstest | 4, vorhandene Bildschirme | alle Bildschirme den Typen zuordnen, Grenzfälle 360 × 640, Schrift 2,0, quer, leer | Zuordnung im Stand, Abweichungsliste | jede Abweichung hat Vorschlag | Agenten, Eigentümer entscheidet Abweichungen |
| 6 Seitenkonzepte | 4, 5 | je Seite Konzept aus den Zonen des Typs; Zustände nach GEST-06 | `docs/spec/<seite>.md`, Canvas-Seite | GEST-03 und GEST-06 erfüllt | Eigentümer |
| 7 Klicktest | 6 | 3–5 Personen, Aufgaben aus Schritt 1, Prototyp im Canvas | Testprotokoll, Befunde je Seite | Befunde eingearbeitet oder bewusst verworfen | Eigentümer |
| 8 Gerüste | 4 | Compose-Gerüst je Typ mit Gates in `:core:designsystem` | Gerüste, Szenen | Gates grün an Beispielseiten | Eigentümer |
| 9 Seiten bauen | 6, 8 | Seite für Seite im v3-Modul; Screenshots in den Canvas | Spalte „Gebaut“ | GEST-10 | – |
| 10 Abnahme | 9 | Gerät, TalkBack, Nutzertest nach dem Bau, Erfolgsmaße | Status „Abgenommen“ | Zielwerte erreicht oder bewusst angepasst | Eigentümer |

Die Schritte 2 und 3 sowie 5 und 6 dürfen parallel laufen; 8 darf beginnen, sobald 4 entschieden ist. Zuerst läuft eine
Seite (Vorschlag: Detailseite) als Probe durch die Schritte 6–10, bevor alle Seiten folgen.

## 6. Checkliste „gerendert geprüft“ (GEST-07)

Für jedes Soll und jeden Bau bei 360 und 412 dp, Schrift 1,0 und 2,0, hoch und quer, soweit der Typ sie verlangt:

- Kein Wort bricht um oder wird abgeschnitten; nichts überlappt.
- Hauptaufgabe im ersten Bildschirm (SEITE-02); quer mindestens 120 dp Inhalt (SEITE-03).
- Benachbarte Elemente einer Leiste in einer Größe (LAYOUT-04); Tippflächen 48 dp.
- Jede Zahl genau einmal (SEITE-04); Farbe nur mit Bedeutung (Konzept C); eine Neon-Fläche (Pink = Start).
- Leer und laden mit Kopf, Satz und genau einem Weg (SEITE-05).
- Richtiger Tab markiert; Zurück führt dorthin, woher man kam.
- Texte aus strings.xml oder `src/data`, Begriffe nach STYLEGUIDE §11.1, keine Heil- oder Wirkversprechen.

## 7. Prüfen auf Abruf

Der Ablauf ist prüfbar. Auf Anforderung (`/vorgehen pruefen <Ziel>`; Ziel = Ebene, Seitentyp, Seite oder „alles“)
wird gegen diesen Ablauf geprüft und als Tabelle `Regel | Ort | Befund | Vorschlag` berichtet:

1. Status und Reihenfolge (GEST-01, -05, -11): Was ist „Entschieden“, ohne dass die Ebene darüber entschieden ist?
2. Rückverfolgbarkeit und Abdeckung (GEST-03, -06, -12): fehlende Pflichtfelder, fehlende Zustände, Bildschirme ohne Typ.
3. Abweichungen (GEST-02): offene Einträge ohne Entscheidung; `// Abweichung` im Code ohne Eintrag.
4. Darstellung (GEST-07): Tafeln „ungeprüft“; Stichprobe rendern und gegen Abschnitt 6 prüfen.
5. Quelle (GEST-04): Canvas und Repo widersprechen sich.
6. Menschen und Maße (GEST-08, -09): Kern-Aufgaben ohne Zielwert, Seiten ohne Test.

## 8. Auftrag an Agenten (Vorlage)

> Arbeite nach `docs/GESTALTUNG.md`, Schritt <n>, Ziel <Ebene/Typ/Seite>. Lies zuerst die Quellen der Ebenen darüber
> (Tabelle Abschnitt 1) und halte dich an ihren Status. Ergebnis: <Dateien>. Jede Aussage mit Quelle (GEST-03). Was
> nicht passt, als Abweichung mit Vorschlag (GEST-02), nicht stillschweigend lösen. Soll-Tafeln rendern und nach
> Abschnitt 6 prüfen (GEST-07). Status höchstens „Entwurf“. Nichts veröffentlichen, nicht pushen; Bericht: geändert,
> neu, offen, Fragen an den Eigentümer.

## 9. Vorlagen

**Person und Situation:** Name der Situation, wer, wann und wo, Stimmung, Zeitbudget, Vorwissen, Ziel, Hindernisse,
Kern-Aufgaben.

**Kern-Aufgabe:** „Wenn <Situation>, will ich <Absicht>, damit <Ergebnis>.“ – Objekt, Aktion, Weg (Tipps), Zielwert.

**Objekt:** Name, Beschreibung, Eigenschaften (welche sichtbar, wo), Beziehungen, Aktionen, Darstellungen (Zeile,
Karte, Detail, Blatt), Datenschutz (gespeichert ja/nein).

**Konzept eines Zustands** (`konzept/<Tafel>.json`): `board, bereich, seite, typ, route, spec, status, zweck, zonen[],
aenderungen[], regeln[], offen[], quelle, ist[], ist_hinweis` – dazu ab Schritt 2 `objekt`, ab Schritt 1 `aufgabe`.

**Seitenkonzept** (`konzept/_seite-<id>.json`): `seite_id, seite, zweck, fragen_der_person[], aufbau[], zustaende[],
entscheidungen[], offen[], bezug_gesamtkonzept[], quer, quelle` – dazu `typ`, `objekte[]`, `aufgaben[]`, `erfolgsmass`.
