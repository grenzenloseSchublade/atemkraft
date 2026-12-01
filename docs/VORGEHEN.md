# Atemkraft – Vorgehen in der Produktentwicklung

Stand: 2026-12-01. Wie ein Produktteam in einem Unternehmen vorgehen würde – übertragen auf ein Ein-Personen-Projekt mit
Agenten. Verbindlich nach [PROCESS.md](PROCESS.md) (PROZ-10). Dieses Dokument ordnet die Phasen und Entscheidungstore;
die Gestaltung im Einzelnen regelt [GESTALTUNG.md](GESTALTUNG.md), Commit, Push und Release regeln
[PROCESS.md](PROCESS.md) und [SECURITY.md](SECURITY.md).

## 1. Wie Unternehmen es machen

| Ansatz | Kern | Was wir übernehmen |
|---|---|---|
| **Vision → Strategie → Roadmap** (Produktmanagement) | Erst Richtung und Prioritäten, dann Vorhaben; Ziele mit Erfolgsmaßen | P0 Vision als Leitplanke jeder Entscheidung |
| **Double Diamond** (UK Design Council, 2005) | Entdecken → Definieren → Entwickeln → Liefern; zweimal öffnen und eingrenzen | Phasen P1–P4; jede Phase erst breit, dann eingrenzen |
| **Dual-Track Agile** (Cagan, Patton) | Discovery klärt *was*, Delivery baut *wie*; beide laufen parallel, Discovery liefert geprüfte Vorhaben | Gestalten der nächsten Seite, während die vorige gebaut wird |
| **Shape Up** (Basecamp) | Vorhaben „formen“ (Problem, Appetit, Lösung, Fallstricke, No-Gos), dann bewusst „setzen“; feste Zyklen | Jedes Vorhaben als Steckbrief mit Appetit, Entscheidung in der Entscheidungsrunde |
| **Stage-Gate** | Zwischen Phasen ein Tor mit klaren Kriterien | Tore G0–G5, entschieden vom Eigentümer |
| **Menschzentriert, ISO 9241-210** | Kontext verstehen, Anforderungen, gestalten, mit Menschen prüfen – wiederholt | Personen, Aufgaben, Klicktests vor und nach dem Bau |

**Top-down?** Ja für die **Richtung** (Vision vor Strategie vor Seiten), nein als Wasserfall. Unternehmen planen von oben,
liefern in kleinen, geprüften Scheiben und lassen Erkenntnisse nach oben zurückfließen. Für uns heißt das: oben
entscheiden, dann früh **eine Seite ganz durch alle Phasen** (vertikale Scheibe) und erst danach in die Breite.

## 2. Rollen

| Rolle im Unternehmen | Bei Atemkraft | Verantwortung |
|---|---|---|
| Produktverantwortung, Design-Leitung, Freigabe | Eigentümer | entscheidet an den Toren, setzt „Entschieden“ und „Abgenommen“ |
| Produktmanagement, Design, Entwicklung, QA | Claude | bereitet vor, entwirft, baut, prüft, berichtet – entscheidet nicht |
| Spezialisten, parallele Teams | Agenten | klar umrissene Aufträge nach GESTALTUNG.md §8, eigener Worktree |
| Nutzerforschung | Eigentümer mit 3–5 Testpersonen | Klicktests, Gerätetests |

## 3. Phasen und Tore

| Phase | Frage | Ergebnis (Quelle im Repo) | Tor – fertig, wenn |
|---|---|---|---|
| **P0 Vision & Strategie** | Wer wollen wir sein? Für wen? Was nie? | `docs/konzept/vision.md`: Vision in einem Satz, Positionierung, Prinzipien, Nicht-Ziele, Erfolgsmaße | **G0:** Eigentümer bestätigt; jede spätere Entscheidung lässt sich daran messen |
| **P1 Verstehen** | Was wissen wir über Menschen, Markt, Ist-Stand, Technik? | Recherche, Ist-Analyse, technische Bestandsaufnahme, **Inventar aller Erkenntnisse** (`docs/konzept/inventar.md`) | **G1:** nichts Bekanntes fehlt; Widersprüche sind benannt |
| **P2 Festlegen** | Was genau lösen wir, und wie hängt es zusammen? | Personen und Kern-Aufgaben, Kern-Ablauf, Objektmodell, Navigation, Anforderungen, Architektur (ADR), Roadmap mit Appetit je Vorhaben | **G2:** jede Kern-Aufgabe hat Weg, Objekt und Zielwert; Architektur entschieden |
| **P3 Gestalten** | Wie sieht und fühlt es sich an? | nach GESTALTUNG.md: Designsystem, Seitentypen, Seitenkonzepte, Zustände (Ist · Ziel), Inhalte, Ton/Vibration/Bewegung, Prototyp, Klicktest | **G3** je Seite: Ziel entschieden, Klicktest ausgewertet |
| **P4 Bauen** | Ist es richtig gebaut? | Fundament, Kern, Seiten im Gerüst ihres Typs; Gates; Spalte „Gebaut“ | **G4** je Seite: Gates grün, Screenshot = Ziel oder Abweichung begründet |
| **P5 Veröffentlichen & Lernen** | Wirkt es, und was lernen wir? | Abnahme am Gerät, Nachtest mit Zielwerten, Release nach PROCESS, Rückblick ins Inventar | **G5:** Zielwerte erreicht oder bewusst angepasst; Release nur mit OK (PROZ-04) |

P3 und P4 laufen **zweigleisig**: Während Seite n gebaut wird, wird Seite n+1 gestaltet. Ein Tor darf nur der Eigentümer
öffnen; ein geöffnetes Tor wird mit Datum in DECISIONS.md festgehalten.

## 4. Was sich durch alle Phasen zieht

- **Vier Schichten je Seite und für die ganze App**, jeweils heute ↔ Ziel: 1) *Wer wollen wir sein* (Absicht, Gefühl,
  für wen, nie), 2) *Bild* (ganze Seite), 3) *Entscheidungen und Offenes*, 4) *Technik* mit *Erkenntnissen*. Quelle:
  `docs/konzept/<seite>.md`; der Canvas „Atemkraft 3 – Gestaltung“ zeigt sie (GESTALTUNG.md §1).
- **Inventar statt Vergessen:** Jede Entscheidung, Erkenntnis, jeder Befund und Fallstrick kommt mit Quelle ins Inventar
  und wird einer Phase und einem Ort zugeordnet. Abgelöste Entscheidungen bleiben mit „abgelöst durch …“ stehen.
- **Entscheidungsrunde:** feste Runde (Vorschlag wöchentlich), höchstens zehn vorbereitete Fragen mit Empfehlung;
  Ergebnis sofort in DECISIONS.md und Inventar.
- **Steckbrief je Vorhaben** (nach Shape Up): Problem, Appetit (wie viel Aufwand ist es uns wert), Lösungsskizze,
  Fallstricke, No-Gos, Erfolgsmaß.
- **Qualität und Recht:** ISO-25010-Kurzcheck (PROZ-09), Barrierefreiheit (STYLEGUIDE §1 Nr. 6), Datenschutz und
  Lieferkette (SECURITY.md), keine Heil- und Wirkversprechen (`config/health-claims.txt`).

## 5. Stand am 2026-12-01

Grundlage: Entscheidung des Eigentümers 2026-12-01 ([DECISIONS.md](DECISIONS.md)), [ist-ziel.md](konzept/ist-ziel.md) §7.
Kein Tor ist bisher ausdrücklich geöffnet.

| Phase | Stand | Fehlt | Tor |
|---|---|---|---|
| P0 | [vision.md](konzept/vision.md) als Entwurf (atmen · fühlen · privat · wissenschaftlich fundiert), Erfolgsmaße K1–K10 im [Gesamtkonzept](konzept/gesamtkonzept.md); Richtung „Atemraum“ (2026-11-30), Umfang v3.0 = alles von 2.11 plus Atlas (2026-12-01) | Bestätigung der Vision und der Erfolgsmaße (E-1) | **G0 offen** |
| P1 | [inventar.md](konzept/inventar.md), [bestand-2.11.md](konzept/bestand-2.11.md), zwei unabhängige Prüfungen von Ist und Ziel ([ist-ziel](konzept/ist-ziel.md), [ist-ziel-fable](konzept/ist-ziel-fable.md)), [abdeckung.md](konzept/abdeckung.md) mit allen 201 Funktionen | Gespräche mit Nutzern; 27 Funktionen hängen an Fragen F1–F15 | **G1 offen** |
| P2 | Personen und K1–K10 mit Weg und Zielwert, [objekte.md](konzept/objekte.md), [navigation.md](konzept/navigation.md), Architektur (ADR 2026-11-27, [adr-nachtrag](konzept/adr-nachtrag.md)), [ablauf-kern](spec/ablauf-kern.md); Korrekturen am Ziel 2026-12-01 eingearbeitet | Entscheidungen E-1 … E-11 (E-10 entschieden, E-2/3/4/6 zum Teil), adr-nachtrag §2 und §6 an KL-1 und KL-3 anpassen, Roadmap mit Appetit | **G2 offen** |
| P3 | [designsystem-v3](konzept/designsystem-v3.md) mit eigener Warnfarbe, [sinne.md](konzept/sinne.md), Tafeln RN-1 … RN-57 in [konzept/tafeln/](konzept/tafeln/) (Tafel-Runde 2026-12-01: 8 Konzept-Lücken gelöst, 8 teilweise), [Klicktest](recherche/2026-12-klicktest.md) vorbereitet | Rest der KL, Klicktest-Lücken L13, L14, L17, L20; danach der Klicktest durch den Eigentümer mit allen zehn Aufgaben | **G3 offen** (je Seite, braucht den Klicktest) |
| P4 | **2.12 im Altbau** (Schritt 2, E-10): fünf Fixes auf `fix/v2.12`, `check.sh` grün, Review ohne Blocker. **Fundament parallel** auf `build/v3-fundament`: Phase 2 Schritte 1–6, 8 und 9 (Module `:core:domain`, `:core:content`, `:core:data`, `:core:playback`, `:core:testing`, Vorschau-Build mit `v3Ui`), `SessionEngine` mit Review-Fixes und 9 Tests; Schritt 7 `:core:designsystem` zurückgestellt bis zum Look | 2.12: Gerätetest (Dialog nach Shortcut oder Erinnerung, ◉ mit TalkBack) und Live-Region am ◉; Fundament: Adapter, `CheckpointPort` (E-9); alle Seiten des Neubaus | **G4 offen** |
| P5 | Release-Prozess vorhanden; 2.12 und Fundament sind nicht gepusht | Push, Version und Release nur mit Zusage (PROZ-04) | **G5 offen** |

**Ausnahme zu §3 (Entscheidung 2026-12-01):** Das technische Fundament (Module, `SessionEngine`) wird parallel zu P2 und P3
gebaut, weil es vom Aussehen nicht abhängt. Seiten des Neubaus entstehen weiter erst nach G3 ihrer Seite; was vom Look
abhängt (`:core:designsystem`), wartet.

## 6. Prüfen auf Abruf

`/vorgehen stand` zeigt Phasen, Tore und das Nächste; `/vorgehen pruefen <Phase|Seite>` prüft gegen dieses Dokument und
GESTALTUNG.md (Tabelle `Regel | Ort | Befund | Vorschlag`).

Quellen: [Design Council: Framework for Innovation](https://www.designcouncil.org.uk/our-resources/framework-for-innovation/),
[Product Talk: Rise of Modern Product Discovery](https://www.producttalk.org/2016/03/rise-modern-product-discovery/),
[Jeff Patton: Dual-Track Development](https://jpattonassociates.com/dual-track-development/),
[Basecamp: Shape Up](https://basecamp.com/shapeup/0.3-chapter-01), ISO 9241-210.
