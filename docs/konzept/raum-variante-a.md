# Raum: Variante a („Form und ein Satz“) – Entwurf zum Vergleich

Stand 2026-12-05 · **gebaut** (Seiten-Paket S1 zum Entscheid des Eigentümers „Ruhe“ 2026-12-05: Raum ≤ 5 Zeilen, 3 Ziele plus
„Mehr“, Befinden eingeklappt; [DECISIONS](../DECISIONS.md)). Antworten auf die offenen Fragen unten als Vorgabe nach Empfehlung:
„Lieber nur Stille“ und „Tut mir gut“ liegen in der Lasche, „Wie ist dir gerade?“ ist eine Zeile mit Blatt. Bis dahin war
Variante b gebaut (Entscheidung des Eigentümers 2026-12-02); dieser Entwurf lag daneben, damit beide am Gerät verglichen werden können
(Abnahme-Checkliste [§11](../recherche/2026-12-02-abnahme-v3.md), Punkt 11.17). Grundlage: UX-Prüfung 2026-12-02,
Befund 14 („Den Raum entschlacken“), Frage 3; Tafel [RN-1](tafeln/RN-1-Raum.dc.html); Spezifikation
[v3-raum.md](../spec/v3-raum.md).

## Worum es geht

Der Raum ist das erste Bild der App und soll das ruhigste sein: ein Tipp atmet (Vision). Vor der UX-Prüfung standen dort
rund 13 Textzeilen und 9 Tippziele; bei 384 dp stieß die zweite Pillenreihe an die Lasche.

- **Variante b (gebaut):** aufräumen ohne neuen Entwurf. „Zuletzt“ und „Tut mir gut“ sind leise Textzeilen statt
  umrandeter Kacheln, „Tippen, um zu beginnen“ und der Grund des Vorschlags stehen nur, solange das Logbuch noch leer
  ist, und über der Lasche bleibt immer Luft (Gate `LASCHE-FREI`).
- **Variante a (dieser Entwurf):** drei Stufen statt einer Fläche. Oben die Form und ein Satz, darunter eine Zeile
  „Wie ist dir gerade? ›“, alles Wiederkehrende („Zuletzt“, „Tut mir gut“, „Lieber nur Stille“) in der Lasche.

## Aufbau von Variante a

| Zone | Inhalt | Verhalten |
|---|---|---|
| Kopf | Marke, „Mehr“ | wie heute |
| Gruß | „Guten Abend.“ (Erststart: „Schön, dass du da bist.“) | Überschrift, wie heute |
| Form | die Atemfigur im Takt des Vorschlags | ein Tipp beginnt (wie heute) |
| Ein Satz | „Resonanz-Atmung · 10 min“ | gehört zur Form, kein eigener Knopf |
| Eine Zeile | „Wie ist dir gerade? ›“ | öffnet das Blatt mit den vier Wörtern und den Vorschlägen (RN-2) |
| Lasche | „Unter der Form“ | öffnet ein Blatt: oben „Zuletzt: Box-Atmung ▶“, „Tut mir gut (3) ›“, „Lieber nur Stille ›“, darunter „Was hier passiert“ (die Tafel des Vorschlags) |

Beim Erststart steht „Neu hier?“ wie heute unter dem Satz; die Zeile zur Benachrichtigung ebenso nach der ersten Sitzung.
Läuft eine Übung verkleinert, atmet die Form mit, die Mini-Leiste steht über der Lasche (wie heute).

## Vergleich (A54, 384 dp, Schrift 1,0, mit „Zuletzt“ und drei gemerkten Übungen)

| | vor der Prüfung | Variante b (gebaut) | Variante a (Entwurf) |
|---|---|---|---|
| Textzeilen im ersten Bild | ca. 13 | ca. 10 (Gruß, Satz, Übung, Zuletzt, Tut mir gut, Lieber nur Stille, Frage, zwei Wortreihen, Lasche) | ca. 5 (Gruß, Satz, Übung, Frage, Lasche) |
| Tippziele ohne „Mehr“ | 9 (Form, 2 Kacheln, Link, 4 Wörter, Lasche) | 9 (Form, 2 Zeilen, Link, 4 Wörter, Lasche) | 3 (Form, Frage, Lasche) |
| Kastenformen | 2 Kacheln, Lasche (+ Mini-Leiste) | Lasche (+ Mini-Leiste) | Lasche (+ Mini-Leiste) |
| Tipps bis „Zuletzt“ beginnt (K6) | 1 | 1 | 2 (Lasche, ▶) |
| Tipps bis „Wie ist dir gerade?“-Vorschlag (K2) | 2 | 2 | 3 (Zeile, Wort, Vorschlag) |
| Tipps bis „Lieber nur Stille“ (K3) | 1 | 1 | 2 |
| Scrollt bei Schrift 1,0 | ja (Pillen an der Lasche) | nein (`noScroll`) | nein |

## Abwägung

- **Für a:** das ruhigste Bild; die Form ist allein das Hellste und Größte (Vision „ein Tipp atmet“); bei großer Schrift
  bleibt fast alles ohne Scrollen sichtbar.
- **Gegen a:** Wiederkehrer brauchen einen Tipp mehr (K2, K3, K6 verschlechtern sich je um 1); „Unter der Form“ trägt
  dann zwei Bedeutungen (Wege und „was hier passiert“), was der First-Click-Test erst zeigen müsste; die Lasche wird zur
  Schublade.
- **Für b:** keine neuen Wege, keine Tafel neu zu zeichnen, die Tipps der Klickaufgaben bleiben; wer wiederkommt, sieht
  den Grund-Satz und „Tippen, um zu beginnen“ nicht mehr.

## Offene Fragen an den Eigentümer

1. Nach dem Gerätevergleich: bei b bleiben oder a bauen? Wenn a: gehören „Lieber nur Stille“ und „Tut mir gut“ in die
   Lasche oder als eine leise Zeile unter den Satz?
2. Soll „Wie ist dir gerade?“ in a als Zeile mit Blatt stehen (ein Tipp mehr) oder die vier Wörter wie heute zeigen?
