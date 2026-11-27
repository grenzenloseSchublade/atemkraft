---
name: gestaltung
description: Atemkraft-Gestaltungsablauf nach docs/GESTALTUNG.md – Stand zeigen, einen Schritt ausführen oder eine Ebene, einen Seitentyp oder eine Seite gegen den Ablauf prüfen. Aufruf /gestaltung stand | schritt <1-10> <Ziel> | pruefen <Ziel>.
---

# /gestaltung

Verbindlich ist `docs/GESTALTUNG.md` (PROZ-10). Lies sie vollständig, bevor du etwas tust, und dazu die Quellen der
Ebenen über deinem Ziel (Tabelle Abschnitt 1). Der Canvas „Atemkraft 3 – Gestaltung“ ist nur Sicht; bei Widerspruch gilt
das Repo (GEST-04).

## Modi

**`stand`** – Berichte je Ebene (E1–E7) die Elemente mit Status, Zahl der offenen Fragen und die nächste Entscheidung
des Eigentümers. Quellen: `docs/konzept/`, STYLEGUIDE §4.6, `docs/spec/`, DECISIONS.md, die Tafel „Stand“ im Canvas.
Nichts ändern.

**`schritt <n> <Ziel>`** – Führe Schritt n aus Abschnitt 5 für das Ziel aus. Vorher prüfen, ob die Eingänge des Schritts
„Entschieden“ sind (GEST-01); wenn nicht, sag es und biete eine „Erkundung“ an. Arbeite im Worktree, setze höchstens
„Entwurf“, prüfe Soll-Tafeln gerendert (GEST-07, Checkliste Abschnitt 6), halte Abweichungen fest (GEST-02).
Veröffentlichen, Commit und Push nur nach den Regeln in PROCESS.md.

**`pruefen <Ziel>`** – Ziel ist eine Ebene (E1…E7), ein Seitentyp, eine Seite oder `alles`. Gehe die sechs Punkte aus
Abschnitt 7 durch und berichte als Tabelle `Regel | Ort | Befund | Vorschlag`, schwerste zuerst. Für die Darstellung eine
Stichprobe rendern. Nur berichten, nichts ändern; am Ende die Entscheidungen auflisten, die der Eigentümer treffen muss.

## Immer

- Entscheidungen (Status „Entschieden“, „Abgenommen“) trifft nur der Eigentümer (GEST-05).
- Keine Seite ohne Typ, kein stiller Sonderweg (GEST-02, GEST-12).
- Antworte auf Deutsch, kurz, mit Datei:Zeile oder Canvas-Tafel als Ort.
