# Atemkraft 3 – Sinne: Ton, Vibration, Bewegung, Stimme, Gesten

Stand: 2026-12-01 · Status: **Entwurf** (P3 „Ton/Vibration/Bewegung“, VORGEHEN.md §3; entscheidet der Eigentümer).

Grundlage: [vision.md](vision.md) (Richtung „Atemraum“, Regeln 3 und 4), DECISIONS.md 2026-11-30, Konzept-Tafeln RN-4
(Atmen), RN-5 (Stille), RN-11 (Einstellungen), RN-Atemfigur; Ist-Stand: `app/src/main/java/app/atemkraft/cue/`,
[spec/session.md](../spec/session.md) (Abschnitte „Klang und Haptik“, „Audio-Fokus“, „Ruhe-Ansicht“, „Ende“),
`ui/theme/Motion.kt`, `PlaybackHost.kt`.

Leitsatz: **Die Form führt, die Sinne tragen.** Wer die Augen schließt oder den Bildschirm dunkel hat, wird von Welle,
Ton oder Stimme geführt. Alles ist abschaltbar; nichts davon ist der einzige Weg (Entscheidung 2026-11-30: „Gesten als
einziger Weg“ nicht gewählt).

Zeichen in der Spalte **Abgleich**: = wie heute · **Δ** Abweichung zum Ist (Vorschlag, muss entschieden werden) ·
**neu** gibt es heute nicht.

## 1. Kanäle im Überblick

| Kanal | Ziel v3.0 | Ist v2.11 (Quelle) | Abgleich |
|---|---|---|---|
| Vibration als Welle | Stärke folgt dem Füllstand der Form; Standard, wo der Motor die Stärke regeln kann | Option „Vibration als Welle“, aus ab Werk (`BreathWave`, `HapticPlayer.wave`; session.md) | **Δ** Standard |
| Vibration als Impuls | Rückfall ohne Stärkeregelung, und Wahl für alle, die Impulse lieber mögen | Impuls je Wechsel, immer wenn „Vibration“ an (`HapticPlayer.play`); ein lang, aus zwei kurz, halten kurz (Vorschlag E2) | = |
| Ton | Wechselton oder Dauerton, wie heute | „Ton aus / Töne / Dauerton“, Zäsur, Lautstärke (`ToneCuePlayer`, `ContinuousTonePlayer`) | = |
| Stimme | sagt die Phase an; zusätzlich Antwort auf „Wo bin ich?“ | „Phasen ansagen“, aus ab Werk (`PhaseVoice`, `PhaseWord`) | = / **neu** (Antwort) |
| Gesten | tippen = Pause/Weiter, lang drücken = „Wo bin ich?“, nach unten wischen = verkleinern (seit 2026-12-02; vorher „In die Stille“) – je mit Knopf | Kreis-Tipp = Pause/Weiter, Tipp daneben = Ruhe-Ansicht; keine weiteren Gesten | **neu** (2 Gesten) |
| Bewegung | Atemfigur nach Wahl (Glut-Welle als Standard, Lichtkiesel, Kurve mit Stift), nur wo geatmet wird; „Bewegung reduzieren“ | ein Kreis (`BreathingCircle`), Animator-Skala 0 lässt ihn stehen (MOTION-02) | **Δ** Figur (Standard Glut-Welle: der Kreis von heute, ganz nah), **neu** App-Schalter |
| Bildschirm | „Beim Atmen dunkel“: nach 5 s schwarz | Ruhe-Ansicht blendet Bedienung nach 5 s aus, Kreis bleibt (`CalmHost`, `AUTO_CALM_DELAY_MS`) | **neu** |
| Audio-Fokus, Kopfhörer | wie heute | `AudioFocusController`, `UnplugWatcher`, MediaSession | = |

Einstellungen (RN-11): „Führen mit“ als Mehrfachwahl **Welle · Ton · Stimme** (Wort-Chips, ohne Häkchen, STYLEGUIDE §1
Nr. 4), darunter „Gesten beim Atmen“, „Bewegung reduzieren“, „Beim Atmen dunkel“, „Atemfigur“. Heute stehen die Schalter
einzeln unter „Während der Übung“ (BESTAND-2.11 „Einstellungen“). **Δ** Gruppierung, Begriffe gleich halten (TEXT-02).

## 2. Vibration

| Zustand | Ziel v3.0 | Ist (Wert, Ort) | Abgleich |
|---|---|---|---|
| Einatmen | Welle schwillt an, Stärke 30 → 200 von 255, Schritte 50 ms, höchstens 400 je Phase | genau so (`BreathWave.MIN/MAX_AMPLITUDE`, `STEP_MS`, `MAX_STEPS`) | = |
| Ausatmen | Welle klingt ab 200 → 30 | genau so | = |
| Halten | still, markiert durch Halte-Impuls 70 ms | genau so (`CueEvent.HOLD`) | = |
| Offenes Halten | still bis zum Tipp; dann Einatmen-Welle | genau so | = |
| Ende | Doppel-Muster 200/120/280 ms | genau so (`CueEvent.FINISH`) | = |
| Pause, Abbruch, Countdown | Welle hält sofort an; Fortsetzen dort, wo die Form steht | genau so (`stopWave`, `elapsedMs`) | = |
| Bildschirm aus | läuft weiter (Alarm-Vibration) | `USAGE_ALARM`, ab API 33 `VibrationAttributes` | = |
| Tipp auf die Form | kurzer Tick | `tick()` als Alarm-Vibration | = |
| „Wo bin ich?“ | Antwort auch fühlbar: je ein kurzer Impuls je Phase der Runde bis zur jetzigen (z. B. 2 Impulse = „halten“ in Box) | – | **neu**, offen (Frage 4) |

**Rückfall ohne Stärkeregelung** (`Vibrator.hasAmplitudeControl() == false`): Impulse je Wechsel wie heute (Ein/Aus
110 ms, Halten 70 ms, volle Stärke). Primitive-Folgen sind weiterhin kein Ersatz (Höchstzahl je Auftrag nicht abfragbar,
Kommentar `HapticPlayer.waveSupported`). Ziel-Text in den Einstellungen statt stillem Rückfall:
„Dein Gerät kann die Stärke nicht regeln. Du spürst einen Impuls je Wechsel.“ – **Δ** heute zeigt der Schalter „Vibration
als Welle“ auch auf solchen Geräten und fällt still zurück (`SessionAudioCoordinator.waveOn`).

Ohne Vibrator (`hasVibrator() == false`): „Welle“ erscheint nicht in „Führen mit“. **neu**

## 3. Ton

| Thema | Ziel v3.0 | Ist | Abgleich |
|---|---|---|---|
| Wechselton | 528/396/440 Hz (Ein/Aus/Halten), 180 ms, Attack 12, Release 60 ms | session.md „Klang und Haptik“ | = |
| Dauerton | 196 ↔ 294 Hz (reine Quinte), Tonhöhe folgt dem Füllstand der Form, Fortsetzen an der Tonhöhe der Pause | `ContinuousTonePlayer`, `PhaseAudio.elapsedMs` | = |
| Gong | Teiltöne 330/331,6/894/1698 Hz, lang 11,5 s, kurz 6 s; Abschluss-Gong als Beginn der Stille | `ToneCuePlayer`, `ON_BREATH_GONG` | = |
| Lautstärke | leise/mittel/laut | = | = |
| Kopf-Schalter Ton | Ton an/aus im Kopf der laufenden Übung, schaltet nur Töne, nicht Stimme | `SoundSwitch` | = |
| Name | „Ton“ in „Führen mit“; Modus Töne/Dauerton als Unterwahl | „Ton aus / Töne / Dauerton“ | **Δ** Ort, nicht Klang |

Alle Töne synthetisch zur Laufzeit (44,1 kHz, PCM16 mono), keine Audiodateien, kein Netz (vision „privat“).

## 4. Stimme

| Thema | Ziel v3.0 | Ist | Abgleich |
|---|---|---|---|
| Phasenwort | „ein“, „noch ein“, „aus“, „halten“, „locker“ zu Beginn jeder Phase | `PhaseWord` | = |
| Kurze Phasen | unter 1,5 s Ton statt Wort | `PhaseWord.MIN_SPOKEN_MS` | = |
| Stimme | gewählte Piper-Stimme (offline nach Download per Tipp), sonst System-Sprachausgabe | `PhaseVoice`, `PiperSpeechGuide`, `SpeechGuide` | = |
| Verdrängen | jede Ansage verdrängt die vorige; nie in die nächste Phase | `PhaseVoice.say` | = |
| Schweigen | in der Pause, bei Fokusverlust, bei abgezogenen Kopfhörern, vor dem Abschluss-Gong; der Kopf-Schalter „Ton“ nimmt beim Atmen nur die Töne (§3), in der Stille Gong und Sätze (Nachtrag §11) | AUDIO-03 | = |
| „Wo bin ich?“ | spricht „Runde 3 von 10, ausatmen, noch 6 Minuten“ (nur Zählen, keine Bewertung) | – | **neu** |
| Wahl der Stimme | eigene Seite „Stimmen“ (RN-33), gilt für Atmen und Stille | heute im Tab Meditation gewählt | **Δ** Ort (Commit 6f22766: eigene Seite) |
| Ohne Stimme | „Stimme“ in „Führen mit“ zeigt „Systemstimme“ oder, wenn keine deutsche Sprachausgabe da ist, „Keine Stimme auf diesem Gerät.“ | `PhaseVoice.available` still | **Δ** sichtbarer Hinweis |

## 5. Gesten

Gesten gelten nur im Bild „Atmen“ (RN-4) und „Stille läuft“ (RN-25), nie in Listen. Jede Geste hat einen benannten Knopf
und eine TalkBack-Aktion (STYLEGUIDE §1 Nr. 6; DECISIONS 2026-11-30: Gesten nie als einziger Weg).

| Geste | Wirkung | Knopf-Ersatz (sichtbar) | TalkBack | Ist | Abgleich |
|---|---|---|---|---|---|
| Tippen (irgendwo) | ~~Pause / Weiter~~ **seit 2026-12-02 gemischt (§11):** auf freie Fläche Knöpfe zeigen/verbergen, auf die Form Pause / Weiter; bei „Beim Atmen dunkel“ irgendwo Pause / Weiter (der erste Tipp weckt); im offenen Halten „weiter atmen“ | „Pause“ / „Weiter“ (48 dp, Hauptknopf) | Knopf „Pause“; Zustand über Live-Region („Pausiert, ein“) | Tipp nur auf den Kreis; Tipp daneben = Ruhe-Ansicht (`CalmHost`) | wie 2.11, dazu „dunkel“ |
| Lang drücken (≥ 500 ms) | „Wo bin ich?“: Bildschirm hellt 3 s auf (Phase, Runde, Restzeit), Stimme sagt es, wenn „Stimme“ an; Tick zur Bestätigung | „Wo bin ich?“ | eigene Aktion „Wo bin ich?“ (`CustomAccessibilityAction`), Antwort einmal als Ansage | – | **neu** |
| Nach unten wischen (≥ 96 dp, Start nicht im oberen Rand 48 dp) | verkleinern wie Zurück (Entscheidung 2026-12-02; bis dahin „In die Stille“) | Pfeil im Kopf | – (Zurück) | – | **geändert** (Frage 2 beantwortet) |
| Schalter „Gesten beim Atmen“ aus | nur Knöpfe; Tippen auf die Form bleibt Pause | – | – | – | **neu** |

Regeln: Mit TalkBack oder Switch Access sind die Gesten aus, die Knöpfe bleiben (heute: `rememberAccessibilityActive`
verhindert die Ruhe-Ansicht – gleicher Weg). Im Countdown wirkt keine Geste außer „Beenden“ (heute `swallowWhenIdle`).
Jede ausgelöste Geste gibt einen Tick (Vibration an) und eine Live-Region-Meldung (eine je Zustandswechsel). Das obere
Randband bleibt frei, damit das Herunterziehen der Systemleiste nicht „In die Stille“ auslöst.

## 6. Bewegung: die Atemfigur

Einstellung „Atemfigur“ (RN-11, RN-Atemfigur): **Glut-Welle** (Standard) · Lichtkiesel · Kurve mit Stift. Sie gilt
überall gleich, wo geatmet wird oder ein Atemzug startet: Raum (die „Form“), Atmen (alle Zustände), Stille, Vorschau auf
der Tafel und im Blatt „Anpassen“, die Einstellung „Atemfigur“ selbst (Wiederverwendung = gleiches Verhalten). Sonst nirgends: Listen zeigen eine kleine
Rhythmuskurve, Meins schlichte Punkte, leere Seiten nur Text (Entscheidung 2026-12-01, [designsystem-v3](designsystem-v3.md)
KOMP-04). Takt aus der Session-Uhr (MOTION-01), stetig über die Phasengrenzen (MOTION-03).

Die **Glut-Welle** ist neu als Kreisbogen gezeichnet: der Atemkreis von heute, ganz nah gesehen, nur sein oberer Bogen als
große Glut-Scheibe über die volle Breite; sie hebt und senkt sich mit dem Atem. Eine gestrichelte Linie zeigt „ganz voll“.

| Figur | Ein | Halten | Aus | Stille | „Bewegung reduzieren“ |
|---|---|---|---|---|---|
| **Glut-Welle** (Standard) | Bogen hebt sich bis zur gestrichelten Linie (Standbild `scale .9`) | steht an der gestrichelten Linie (`scale 1`) | Bogen senkt sich (Standbild `scale .78`) | liegt tief und fast flach, entsättigt (`Still`) | steht an der gestrichelten Linie („halten“); Phasenwort |
| **Lichtkiesel** | höher, runder (`scale .96 / 1.06`) | steht | breiter, flacher (`scale 1.15 / .8`) | legt sich auf eine Linie | steht in „halten“-Form; Phasenwort darunter |
| **Kurve mit Stift** | Lichtpunkt zeichnet die Kurve des Musters | Punkt läuft waagrecht | Punkt fällt | Linie wird flach | Kurve steht, Abschnitt der Phase leuchtet, Punkt springt |

| Thema | Ziel v3.0 | Ist | Abgleich |
|---|---|---|---|
| Form | drei Figuren nach Wahl; Standard Glut-Welle (der Kreis ganz nah, oberer Bogen) | Kreis von 0,42 bis 0,97 (`BreathingCircle`) | **Δ** Ausschnitt statt ganzer Kreis; Lichtkiesel und Kurve **neu** |
| Sekunden, Bogen | keine Sekunden beim Atmen (RN-4); Fortschritt nur leise im Kopf | Sekunden und Cyan-Bogen, abschaltbar (`SessionDisplay`) | **Δ**, offen (Frage 5) |
| Phasenwort | „ein“ / „halten“ / „aus“, groß, `aria-live="polite"` | Phasenwort im Kreis, Live-Region | = |
| „Bewegung reduzieren“ | eigener App-Schalter **und** System (Animator-Skala 0) – eines genügt | nur System (`rememberAnimationsEnabled`, `Motion.AfterglowStill` 5 s) | **neu** App-Schalter |
| Nachklang | Figur atmet 18 s still aus; reduziert: steht 5 s | `Motion.Afterglow`, `AfterglowStill` | = |
| Übergänge | Ruhe-Ausblendung 500 ms (`Motion.CalmFade`), langsamer als UI-Bewegung | = | = |

## 7. „Beim Atmen dunkel“

Eigene Einstellung (vision Regel 3), aus ab Werk. 5 s nach Beginn der ersten Phase und nach jeder Berührung wird der
Bildschirm schwarz (`#050406`, OLED-Pixel aus); Welle, Ton und Stimme führen. Ein Tipp hellt ihn auf und pausiert
**nicht** (erst der zweite Tipp pausiert), lang drücken antwortet wie „Wo bin ich?“.

| Thema | Ziel | Ist | Abgleich |
|---|---|---|---|
| Abdunkeln | schwarze Fläche über allem, Systemleisten aus | Ruhe-Ansicht: Bedienung und Leisten aus, Kreis bleibt sichtbar | **neu** (baut auf `CalmHost`) |
| Bildschirm an | bleibt an (schwarz), damit Gesten wirken | `KeepScreenOn` während der Übung | = |
| Voraussetzung | mindestens ein Kanal in „Führen mit“ an; sonst Hinweis „Ohne Welle, Ton oder Stimme siehst du den Atem nicht mehr.“ und kein Abdunkeln | – | **neu** |
| TalkBack, Switch Access | nie dunkel (wie Ruhe-Ansicht heute) | `rememberAccessibilityActive` | = |
| Pause, Ende | hellen auf | Pause und Ende blenden ein | = |

## 8. Audio-Fokus, Kopfhörer, Hintergrund (bleibt)

| Thema | Verhalten (Ist = Ziel) | Ort |
|---|---|---|
| Fokus | transient mit Ducken (`GAIN_TRANSIENT_MAY_DUCK`, `USAGE_MEDIA`), erst wenn etwas klingt; nicht im Countdown, nicht in der Pause, nicht stumm | `AudioFocusController`, `SessionAudioCoordinator` |
| Anruf, andere App | Ton, Gong, Stimme schweigen; Ablauf und Vibration laufen weiter, nichts pausiert von selbst | Listener `onLostChange` |
| Fokus zurück | klingt wieder; nach dauerhaftem Verlust erst nach Pause/Weiter oder Ton aus/an | `held`/`lost` |
| Kopfhörer ab | wirkt wie „Ton aus“: Ton, Gong, Stimme schweigen, Vibration läuft, Schalter steht auf stumm | `UnplugWatcher` (nur während des Laufs registriert, nie im Manifest, SEC-PLAT-01) |
| Kopfhörer-Taste | Pause/Weiter über Plattform-`MediaSession`; im Countdown und offenen Halten ohne Wirkung | `PlaybackService` |
| Gong-Ende | Fokus und Dienst enden nach Gong + 500 ms | `ToneCuePlayer.GONG_END_RESERVE_MS` |
| „Beim Atmen dunkel“ + Bildschirm-Sperre | Übung läuft weiter (Vordergrund-Dienst), Vibration als Alarm auch bei Bildschirm aus | `PlaybackService`, `USAGE_ALARM` |

## 9. Abweichungen zum Ist (Vorschläge für die Abweichungsliste, GEST-02)

| ID | Was | Vorschlag |
|---|---|---|
| SI-A1 | Welle ist heute aus ab Werk (Eigentümer 2026-11-25: „erst Option“) | Standard an, wo `hasAmplitudeControl`; sonst Impulse – Eigentümer entscheidet |
| SI-A2 | Stiller Rückfall auf Impulse | Hinweissatz in den Einstellungen (Abschnitt 2) |
| SI-A3 | Tipp nur auf den Kreis, daneben Ruhe-Ansicht | ~~ganze Fläche = Pause~~ **zurückgenommen 2026-12-02 (§11):** wie 2.11 – freie Fläche zeigt/verbirgt, die Form pausiert; nur „Beim Atmen dunkel“ pausiert ein Tipp irgendwo. Ruhe kommt weiter automatisch nach 5 s |
| SI-A4 | „Danach in die Stille“ als Schalter im Kopf | bleibt als Schalter; dazu Knopf/Geste „In die Stille“ für jetzt sofort |
| SI-A5 | Kreis mit Sekunden und Bogen | drei Atemfiguren ohne Sekunden (Standard: Glut-Welle, der Kreis ganz nah); Sekunden nur auf der Tafel |
| SI-A6 | „Bewegung reduzieren“ nur über System | zusätzlicher App-Schalter |
| SI-A7 | Stimme wird im Tab Meditation gewählt | Seite „Stimmen“ für beides |

## 10. Offene Fragen an den Eigentümer

1. Welle als Standard (SI-A1) oder weiter erst als Option?
2. ~~Nach unten wischen heißt in Android oft „schließen/minimieren“ – soll es „In die Stille“ bleiben (RN-4) oder minimieren (heute Zurück/Pfeil)?~~ Beantwortet 2026-12-02 (UX-Prüfung, [DECISIONS](../DECISIONS.md)): Der Wisch verkleinert; „In die Stille“ bleibt Kachel und eigene Aktion und lässt sich 10 s lang zurücknehmen („Zurück zum Atmen“). Gebaut 2026-12-03.
3. ~~Tippen auf die ganze Fläche pausiert: zu leicht versehentlich im Bett? Alternative: Pause nur über Knopf und Form.~~ Beantwortet 2026-12-02 (§11): Pause über Knopf und Form; nur „Beim Atmen dunkel“ pausiert ein Tipp irgendwo.
4. „Wo bin ich?“ ohne Stimme und bei dunklem Bildschirm: nur aufhellen, oder zusätzlich fühlbare Impulse?
5. Sekunden ganz weg beim Atmen oder als Schalter (heute `SessionDisplay.showSeconds`)?
6. Gilt „Beim Atmen dunkel“ auch für die Stille (RN-25), oder dort wie heute „Bildschirm darf aus“?

## 11. Nachtrag 2026-12-02: Test am S24 (Bedienung, Paket R1)

Entscheidung des Eigentümers 2026-12-02 ([DECISIONS.md](../DECISIONS.md)); Befunde im Analysebericht zur Sitzung.

| Thema | Gilt jetzt | Ersetzt |
|---|---|---|
| Tippen beim Atmen | **gemischt:** Beim Hinschauen zeigt und verbirgt ein Tipp auf freie Fläche die Bedienschicht (symmetrisch wie 2.11, ohne zu pausieren; Hinweis „Tippen zeigt und verbirgt die Knöpfe“), ein Tipp auf die Form heißt Pause/Weiter, ebenso der Knopf. Nur bei „Beim Atmen dunkel“ heißt ein Tipp auf freie Fläche Pause/Weiter; der erste Tipp auf den dunklen Schirm weckt nur (§7). In Ruhe und dunkel sind Status- und Navigationsleiste aus. Lang drücken und Wischen bleiben. | §5 Zeile „Tippen“, SI-A3 |
| Beenden | pausiert sofort und fragt „Wirklich beenden?“ („Weiter atmen“ ist die Vorgabe); gilt auch für ✕ der Mini-Leiste und die Benachrichtigung; ein Stopp über die MediaSession pausiert nur. | – |
| Führung in der Sitzung (NF5/N3) | Beim Atmen Wort-Schalter „Welle · Ton · Stimme“ statt der Anzeige: Sie zeigen, was wirklich vibriert und klingt (Welle nur, wo das Gerät sie kann, sonst „Vibration“; „Ton“ nicht, wenn stumm; „Stimme“ nur, wenn eine spricht) und schalten an Ort und Stelle. Vibration und Stimme schalten die bestehenden Einstellungen (`haptics`, `speak_phases`), „Ton“ macht den Lauf stumm bzw. schaltet „Töne“ ein. Spricht keine Stimme, sagt ein Satz das ehrlich, „Stimme laden“ führt zu „Stimmen“ (die Übung läuft minimiert weiter, Zurück öffnet sie). In der Stille bleibt die Statuszeile Anzeige. | NF5 (Statuszeile nur Anzeige), §1 „Führen mit“ nur in den Einstellungen |
| Kopf-Schalter „Ton“ (Widerspruch §3 :64 gegen §4 :73) | **§3 gilt:** „Ton“ nimmt beim Atmen nur die Töne (Wechselton, Dauerton, Abschluss-Gong), nie die Stimme. Die Stimme schweigt bei Fokusverlust und abgezogenen Kopfhörern. In der Stille nimmt „Ton“ weiter Gong und Sätze – dort gibt es keinen eigenen Schalter für die Stimme. | §4 „Schweigen … stumm“ |


## 12. Nachtrag 2026-12-03: „Beim Atmen dunkel“ ausgebaut, Kurve mit Stift als Band (Paket R2/R3)

Entscheidung des Eigentümers 2026-12-02 (R2, R3; [DECISIONS.md](../DECISIONS.md)). Was gebaut ist; Varianten wählt der
Eigentümer am Gerät im Prüfstand des Debug-Builds (Paket 5 macht die Wahl fest).

| Thema | Gilt jetzt | Ersetzt |
|---|---|---|
| Vorankündigung im Kern | Der Kern meldet 1 s vor dem Ende jeder festen Phase ab 2 s einmal `PhaseEndingSoon` (auch nach Pause und Weiter nicht doppelt). Die Figur kündigt den Wechsel selbst an (§6, `endingAt`); spürbar und hörbar wird er nur bei „Beim Atmen dunkel“. | – |
| Halten dunkel | beginnt wie immer mit dem Halte-Impuls; 1 s vor seinem Ende ein kurzer, leichter Impuls (45 ms, kürzer als der Halte-Impuls). Prüfstand: Halten auch mit Ton (nur wo sonst nichts klänge, etwa beim Dauerton), Ankündigung aus / Impuls / Impuls und leiser Ton (Quinte, halb so laut), vor dem Ende des Haltens (Vorgabe) oder jeder Phase. Mitten in einer Welle nie ein Impuls – er bräche sie ab. | §7 „Welle, Ton und Stimme führen“ ohne eigene Zeichen |
| Nachatmen dunkel (W7) | „noch ein“ (1 s) ist zu kurz für ein Wort: Es wird eine fühlbare Stufe – ein kurzer, leiser Anstoß, dann der lange Einatem-Impuls (Vorschlag E2; vorher zwei Impulse, der zweite stärker, das fühlte sich wie „aus“ an) – statt des gewöhnlichen Impulses oder eines Stücks Welle. | – |
| Stimme dunkel | sagt die Phasen nur in den ersten 3 Atemzügen an (`DARK_VOICE_BREATHS`; ein Atemzug beginnt mit jedem Einatmen), danach führt wie ohne Stimme der Wechselton bzw. der Dauerton und die Vibration. Ist die Stimme der einzige Kanal, spricht sie weiter. Der Satz auf dem dunklen Schirm sagt es: „… führen weiter, die Stimme in den ersten Atemzügen.“ | §7 „Stimme führt“ durchgehend |
| Lang drücken dunkel | fragt „Wo bin ich?“; mit Stimme antwortet die Stimme und der Schirm bleibt schwarz (Augen zu), ohne Stimme hellt er auf und zeigt die Zeile (Frage 4: aufhellen, keine eigenen Impulse). | Frage 4 |
| Glutsaum | Unten auf dem schwarzen Schirm atmet ein schwacher Saum in Glut mit (bei voller Lunge 56 dp hoch, halb hell; leer ein Drittel davon). Er führt nicht, er zeigt nur, dass die Übung läuft; bildgenau aus dem Anker wie die Figur, bei „Bewegung reduzieren“ steht er je Phase. | §7 „schwarze Fläche über allem“ |
| Kurve mit Stift | **laufendes Band:** Der Rhythmus der angepassten Übung (W2) zieht ohne Zahlen von rechts nach links durch einen festen Lichtpunkt; rechts kommt der Atem, links leuchtet das Gewesene. Halten ist ein Plateau (gestrichelt), das Nachatmen eine Stufe (steigt schnell an). Bei „Bewegung reduzieren“ steht das Band, der Abschnitt der Phase leuchtet, der Punkt steht an der Lage im Atemzug. | §6 Tabelle Zeile „Kurve mit Stift“ (Punkt zeichnet die Kurve, läuft waagrecht, springt) |


## 13. Nachtrag 2026-12-03: Übergänge, Bedienhilfe, Ansagen (UX-Prüfung 2026-12-02, Paket 3)

Grundlage: UX-Prüfbericht vom 2026-12-02 (Befunde 3, 4, 7, 12 und „Kleineres“), Entscheidungen in [DECISIONS.md](../DECISIONS.md).
Spezifikation: [v3-ablauf.md](../spec/v3-ablauf.md) „Übergänge und Ansagen“.

| Thema | Gilt jetzt | Ersetzt |
|---|---|---|
| Bedienhilfe (§5, §7) | zwei Stufen: Gesten aus nur, solange ein Screenreader abtastet (TalkBack „Tippen zum Erkunden“); keine Ruhe-Ansicht, nie „dunkel“ und der Hinweis der Phase bleibt nur, solange ein Werkzeug der Bedienhilfe läuft (Screenreader, Braille, Schalter- oder Sprachsteuerung: ab Android 12 `isAccessibilityTool`, darunter gesprochene oder Braille-Rückmeldung und die Schaltersteuerung). Passwortmanager, Automatisierung und Assistenten-Menüs zählen nicht mehr. Die Einstellungen sagen es unter „Knöpfe ausblenden“ und „Beim Atmen dunkel“, solange ein solches Werkzeug läuft. Im Zweifel bleibt es sichtbar (die sichere Richtung). | „jeder aktive Dienst zählt“ (Abnahme 0.8, F10) |
| Ansage der Phasen (§5, RN-45) | Die Live-Region sagt jede Phase an, die mindestens 2 s dauert (offene immer); kürzere schweigen, die folgende kommt durch. Beim Seufzer hört man „ein“ und „aus“, nicht „noch ein“. | „höchstens alle 2 s“ (beim Seufzer fiel „aus“ weg) |
| „Wo bin ich?“ (§5) | steht 4 s, mit Bedienhilfe so lange, wie das System zum Lesen empfiehlt; ein Tipp auf die Zeile schließt sie früher. | fest 4 s |
| Kopf-Schalter „Ton“ (§11) | nur noch in der Stille; beim Atmen, im Countdown, im offenen Halten und am Ende nicht (dort schaltet der Wort-Schalter bzw. klingt nichts mehr). | „in der Stille und im offenen Halten ab Schrift 1,5“, Ton-Knopf am Ende |
| Sinne-Schalter merken sich Verschiedenes (§11) | Verhalten unverändert (Welle und Stimme bleiben, „Ton“ gilt für diesen Lauf); nach dem ersten Umschalten je Sinn und Lauf sagt ein Satz 3 s lang, was gilt. Frage an den Eigentümer: alle „bleibt“ oder alle „nur diese Übung“? | – |
| Stille (§6) | Fortschritt als Linie unter der Form, kein Ring um sie; die gestrichelte Linie „ganz voll“ der Glut-Welle blendet mit dem Hinlegen aus. | Ring um die liegende Form |
| Übergänge (§6) | Zustände blenden über, die Figur steht durch (`AtemMotion.StageFade`, Kurven `EaseEnter`/`EaseExit`); bei „Bewegung reduzieren“ kurz überblenden statt zu springen. | harte Schnitte |

## 14. Nachtrag 2026-12-03: Dunkel, hörbare Führung, Akku (UX-Prüfung 2026-12-02, Paket 4)

Grundlage: UX-Prüfbericht vom 2026-12-02 (Befunde 6 „Dunkel“, 8, 9, 10, „Kleineres“ Akku). Spezifikation: [v3-ablauf.md](../spec/v3-ablauf.md) „Ruhe, dunkel, Nachklang“, [ablauf-kern.md](../spec/ablauf-kern.md) „Takt“.

| Thema | Gilt jetzt | Ersetzt |
|---|---|---|
| „Beim Atmen dunkel“ (§7) | Schleier und Fensterhelligkeit sinken gemeinsam in 1,5 s (`AtemMotion.DarkFadeIn`); geweckt (Tipp, Tonverlust, Ende des Atmens) kommen sie in 0,5 s zurück, aber nur bis zu einer gedämpften Stufe (30 % der vorigen Helligkeit); die volle Helligkeit kommt mit der nächsten Berührung. Unter dem ganz deckenden Schleier wird die Figur nicht gezeichnet. | schlagartig schwarz und schlagartig hell |
| Leises Gerät (§3, §4) | Steht die Medien-Lautstärke auf null, während Ton oder Stimme führen sollen (in der Stille: Gong oder Sätze), sagt eine ruhige Zeile unter der Führung „Die Lautstärke steht auf null – Ton und Stimme sind nicht zu hören.“ (auch in der Pause, eine höfliche Ansage). Die Lautstärketasten stellen während einer Sitzung die Medien-Lautstärke. Der Wort-Schalter „Ton“ bleibt, wie er ist (was die App spielt; die Zeile sagt, was das Gerät hörbar macht). | die App merkte es nicht |
| Stimme taktgenau (§4) | Die gewählte neuronale Stimme spricht ihre fünf Phasenwörter gleich nach dem Laden einmal vorab (nur im Speicher, keine Datei) und spielt sie beim Phasenwechsel sofort; geladen wird ab dem Countdown, der dafür höchstens 2 s länger auf „1“ steht. Die Sprachausgabe des Geräts bleibt, wie sie ist. | jedes Wort live gerechnet, verspätet; Stimme setzte mitten im Atmen ein |
| Akku | Der Kern schläft zwischen den Ereignissen und meldet Sekunden nur, wenn sie zu sehen sind; der Raum unter dem Vollbild steht. | 30 Zustände je Sekunde, auch bei Bildschirm aus; zwei Figuren zeichneten |
