---
name: vorgehen
description: Atemkraft-Vorgehen nach docs/VORGEHEN.md (Phasen P0–P5, Tore G0–G5) und docs/GESTALTUNG.md (Gestaltung E0–E7) – Stand zeigen, einen Schritt ausführen oder gegen das Vorgehen prüfen. Aufruf /vorgehen stand | schritt <Phase/Schritt> <Ziel> | pruefen <Phase|Ebene|Seitentyp|Seite|alles>.
---

# /vorgehen

Verbindlich sind `docs/VORGEHEN.md` und `docs/GESTALTUNG.md` (PROZ-10). Lies beide vollständig, dazu
`docs/konzept/inventar.md` und die Quellen der Phasen und Ebenen über deinem Ziel. Der Canvas „Atemkraft 3 – Gestaltung“
ist nur Sicht; bei Widerspruch gilt das Repo (GEST-04).

## Modi

**`stand`** – Je Phase P0–P5: Stand, offenes Tor, nächste Entscheidung des Eigentümers; je Gestaltungsebene E1–E7 die
Elemente mit Status und Zahl offener Fragen. Nichts ändern.

**`schritt <Phase oder Schritt> <Ziel>`** – Führe den Schritt aus (VORGEHEN.md §3, GESTALTUNG.md §5). Vorher prüfen, ob
das Tor davor offen ist (GEST-01); wenn nicht, sag es und biete eine „Erkundung“ an. Arbeite im Worktree, setze höchstens
„Entwurf“, prüfe Soll-Tafeln gerendert (GEST-07), halte Abweichungen fest (GEST-02) und trage neue Erkenntnisse ins
Inventar ein. Veröffentlichen, Commit und Push nur nach PROCESS.md.

**`pruefen <Ziel>`** – Prüfe gegen VORGEHEN.md §3–§4 und GESTALTUNG.md §7 und berichte als Tabelle
`Regel | Ort | Befund | Vorschlag`, schwerste zuerst; für die Darstellung eine Stichprobe rendern. Nur berichten, nichts
ändern; am Ende die Fragen für die nächste Entscheidungsrunde (höchstens zehn, je mit Empfehlung).

## Immer

- Tore öffnen, „Entschieden“ und „Abgenommen“ setzt nur der Eigentümer (GEST-05).
- Nichts Bekanntes geht verloren: Erkenntnisse mit Quelle ins Inventar, Abgelöstes bleibt als „abgelöst durch …“.
- Antworte auf Deutsch, kurz, mit Datei:Zeile oder Canvas-Tafel als Ort.
