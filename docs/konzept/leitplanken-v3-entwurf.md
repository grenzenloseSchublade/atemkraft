# Atemkraft 3 – Leitplanken v3 (Entwurf)

Stand: 2026-12-02 · Status: **§1 angenommen und eingepflegt am 2026-12-06** (Eigentümer, E16 des Plans 3.0; STYLEGUIDE §1, PRIN-02, DECISIONS 2026-12-06, mit Korrekturen: die gewählte Wahl trägt nur einen Glut-Rand, keine Fläche – so prüft es `EINE-GLUT`; Vorsicht nur als Zeichen in Warnfarbe, der Satz in Textfarbe – E9; „Zeilen und Bänder statt Karten“ nach der Ruhe 2026-12-05). Abschnitte 2–4 sind Backlog S-80; **seit 2026-12-07 (P6, E12) sind STYLEGUIDE §2–§5 auf v3 neu gefasst und der Parkplatz von 2.11 gelöscht** – offen bleiben aus Abschnitt 2 MUSTER-09, -10, -12, -13 und aus Abschnitt 3 `neon-fill`, `card-style`, `color-source`. Vorher: **Entwurf, nicht eingepflegt** (Eigentümer-Frage Q5 = E-2 in [ist-ziel.md](ist-ziel.md),
F13 in [abdeckung.md](abdeckung.md)). „Entschieden“ setzt nur der Eigentümer (GEST-05). Bis dahin gelten
[STYLEGUIDE §1](../STYLEGUIDE.md#leitplanken) und [CLAUDE.md](../../CLAUDE.md) unverändert, und der Code von v3 trägt
`// Abweichung PRIN-01/PRIN-02/TYPO-01`.

**Anlass:** Seit dem Umschalten (Phase 5, P5-2 bis P5-5, lokal) ist der Atemraum die einzige Oberfläche. Die Leitplanken
und viele Regeln beschreiben noch 2.11 (vier Tabs, Neon, Material-Schrift, Karten, Familienfarbe). Dieser Entwurf
sammelt, was für 3.0 zu entscheiden ist. Die Vorschläge für §2–§4.6 stehen schon in
[designsystem-v3.md §7](designsystem-v3.md); hier stehen nur die Leitplanken (§1), die Regeln und Checks, die seit P5-5
ins Leere oder nur noch auf den Parkplatz der Lese-Seiten (Q1) zielen, und die Reihenfolge der Umstellung.

## 1. Leitplanken §1 – Vorschlag

Nur die Nummern, die sich ändern; die übrigen (3, 4, 6–12) bleiben im Wortlaut.

| Nr. | heute (STYLEGUIDE §1, CLAUDE.md) | Vorschlag 3.0 | Grundlage |
|---|---|---|---|
| 1 | Nur dunkel, ruhig, minimal: ein `darkColorScheme`, pro Screen eine gefüllte Neon-Fläche, Aktionen Icon-only mit `contentDescription`, nichts schwebt. | **Nur dunkel, ruhig, minimal – Nacht und Glut:** ein `darkColorScheme`, je Bildschirm höchstens eine Glut-Fläche (Hauptaktion *oder* gewählte Wahl), Bänder statt Karten; Kopf-Aktionen Icon-only mit Namen, Hauptaktionen mit Wort; nichts schwebt. | designsystem-v3 §7, F9 |
| 2 | Köpfe weiß; Farbe nur bei Gruppenlabel, Kartenrand, Familie, Studienlage, Warnung, Atemphase, eigenem Muster. | **Köpfe hell, Farbe trägt Bedeutung:** Köpfe in `Text`; Farbe nur für Glut (Hauptaktion, Wahl, Atemfigur), Studienlage (mit Punkten), Lehre (mit Raute), Vorsicht #FF6B8B (immer mit Zeichen und Wort). Familie, Atemphase und eigenes Muster zeigt Wort oder Form. | designsystem-v3 §7, F2 (entschieden 2026-12-01), F10 |
| 4 | … Komponenten statt Nachbau (`ui/components/`) … | **… Bausteine statt Nachbau (`ui/components/v3`, STYLEGUIDE §5.3) …**; Pfade `ui/theme/v3` statt `ui/theme`. | P5-5 |
| 5 | Material-Schrift und M3-Größen ohne eigenen Skalierfaktor. | **Material-nahe Schrift ohne eigenen Skalierfaktor:** Atkinson Hyperlegible auf den M3-Rollen in M3-nahen Größen (45 · 24 · 20 · 16 · 15 · 14 · 13 · 12), nie unter 12 sp; höchstens vier Größen je Bild; fett nur Seitenkopf, Abschnittskopf, Zeilentitel, Hauptaktion; Rahmen nur für die gewählte Wahl und Eingabefelder. **Entschieden 2026-12-05** (ersetzt den Vorschlag „nie unter 15 sp“). | DECISIONS 2026-12-05, STYLEGUIDE §1, §3.1 |

Gleichzeitig zu ändern (PROZ-02): CLAUDE.md (gleiche Nummern, Kurzform), STYLEGUIDE §1, DECISIONS (Eintrag mit Datum),
die Marker `// Abweichung PRIN-01/PRIN-02/TYPO-01` im Code von v3 fallen weg. **Stand 2026-12-05:** Nr. 5 ist entschieden und in
STYLEGUIDE §1, §3.1 und DECISIONS eingetragen, der Marker `// Abweichung TYPO-01` in `Type.kt` ist entfallen; die Kurzform in
CLAUDE.md zieht der Eigentümer nach (sie sagt sinngleich „Material-Schrift und M3-Größen ohne eigenen Skalierfaktor“). Dazu
entschieden: eine Fläche mit ≥ 1,3:1 (FARBE-08), Abstände in fünf Stufen (LAYOUT-09), erstes Bild ohne Scrollen (LAYOUT-08
verallgemeinert), Mini-Figuren ganz (LAYOUT-10), ruhige Schrift (TYPO-05).

## 2. Regeln, die nur noch 2.11 beschreiben

Die Prüfspalten sind seit P5-4/P5-5 nachgezogen („entfallen mit den Seiten von 2.11“); die Regeltexte nicht.

| Regel | beschreibt | Vorschlag |
|---|---|---|
| LAYOUT-08 | Meditations-Tab ohne Scrollen, `DurationPickerMin` | **erledigt 2026-12-05:** verallgemeinert auf „Erstes Bild ohne Scrollen, bewusst platziert“ (Raum, Ablauf, Stille, kleine Blätter; erstes Bild jeder Seite), Gates `SCROLLT`, `ERSTES-BILD` |
| MUSTER-09 | Suche im Tab „Atmen“, Chips | auf `SearchPill` in „Alle Übungen“ (`v3-uebungen.md`) |
| MUSTER-10 | Muster-Editor von 2.11 (`KOMPAKT_FEHLT`) | auf den Editor v3 (`v3-editor.md`); F16 „Zurücksetzen“ gebaut 2026-12-04 (Nachfrage als `// Abweichung MUSTER-01`) |
| MUSTER-12 | Filterreihe `TonalChip` | auf die Anlässe/Filter in „Alle Übungen“ |
| MUSTER-13 | Willkommenskarte im Atmen-Tab | auf das Band „Neu hier?“ im Raum (RN-5) |
| §4.3 `ERSTER_KOPF` | Tab-Startseiten | entfällt (keine Tabs) |
| §4.5 | Anatomien Karte, Tab-Leiste, Rail, Griff | Band, Schicht, Statuszeile, Ablauf-Knöpfe (designsystem-v3 §7) |
| FARBE-01, -04, PRIN-02 | Neon-Tokens, `primary` nur Start | Glut-Regeln (designsystem-v3 §1.3) |
| FARBE-07 | Köpfe weiß, Familienfarbe am `GroupLabel` | Köpfe in `Text`, keine Kartenränder |
| KOMP-02, -03 | Karten (`CardHeader`, `DividerSubtle`) | Bänder (`BandHeader`, `topLine`) |
| TYPO-01…03, §3 | Roboto, Rollentabelle 2.11 | designsystem-v3 §2 |
| §2.1, §2.2 | Tokens und Alpha von 2.11 (ungeprüft seit P5-5) | Tabelle 1.1 (geprüft vom `ThemeV3ContrastTest`) |

## 3. Checks, die seit P5-5 nur noch den Parkplatz treffen

Kein Check prüft eine gelöschte Datei (`check-style.sh --self-test` grün). Diese Checks laufen weiter, ihre Muster kennen
aber nur Namen von 2.11 und finden in v3 nichts – sie wirken nur noch auf den Parkplatz der Lese-Seiten (Q1):

| Check | Regel | Muster | Vorschlag mit den Leitplanken v3 |
|---|---|---|---|
| `head-color` | FARBE-07 | `SectionHeader`, `CollapsibleSection`, `GroupLabel`, `CardTitle`, `CardHeader`, `ExpanderSection`, `ExpanderCard` | **erledigt 2026-12-07:** kennt `BandHeader`, Ausnahmen der gelöschten Dateien entfallen; die Köpfe v3 nehmen keine Farbe an |
| `neon-fill` | PRIN-02 | `containerColor = primary/secondary/tertiary` oder `Neon*` | auf `AtemColors.Ember` (designsystem-v3 §6) |
| `card-style` | KOMP-02 | `HorizontalDivider` ohne `DividerSubtle` | auf `topLine` der Bänder |
| `color-source` | FARBE-01 | zweites Muster: Namen `NeonMagenta`, `NeonCyan`, `DarkSurface`, … | `Color(0x…)` außerhalb `ui/theme` bleibt; Namensliste entfällt |
| `anatomy-overlay` | KOMP-02 | Ausnahme `CardHeader.kt` | **erledigt 2026-12-07:** Ausnahme entfallen |
| Gate `ANATOMIE` | §4.5 | nur noch Band-Tags v3 | unverändert |

`theme-tokens`, `semantics-heading` und `pane-title` stehen seit P5-5 auf v3 (`ui/theme/v3`; `Headers`, `Band`, `Plate`;
`Headers`, `AtemSheet`, `AblaufOverlay`).

## 4. Reihenfolge

1. Eigentümer entscheidet E-2/F13 (dieser Entwurf, designsystem-v3 §7 und §8).
2. Ein Commit: STYLEGUIDE §1 und CLAUDE.md, DECISIONS, Marker im Code entfernen.
3. STYLEGUIDE §2–§4.6 nach designsystem-v3 §7, Regeln aus Abschnitt 2 umschreiben, Checks aus Abschnitt 3 umstellen
   (mit Fixtures, `--self-test`, Check-Tabelle).
4. **Erledigt 2026-12-07 (P6, E12):** Nach Q1: Parkplatz (`ui/atemlehre`, Rest von `ui/components` und `ui/theme` von 2.11) löschen oder auf v3 umbauen;
   dann entfallen §5.1 und die Ausnahmen in `.editorconfig` (`LocalStickyHeaders`, `LocalStickyCopy`, `LocalCompactHeight`).
