# Datenschutzerklärung Atemkraft

Für die Android-App Atemkraft (`app.atemkraft`), gleich über welche Bezugsquelle du sie installierst: GitHub-Releases dieses Repos, Google Play oder F-Droid (siehe [Bezugsquellen](#bezugsquellen)).

- **Stand:** 2026-12-05. Gilt ab Version 2.6.0, geprüft gegen Version 2.11.0 und den Quellcode auf `main` am 2026-11-07 (vorherige Fassung eigener Muster, Bestätigungen je Muster-Inhalt). Angaben „ab Version 3.0“ beschreiben den Neubau mit der Oberfläche „Atemraum“, zuletzt geprüft gegen dessen Quellcode am 2026-12-05: gespeicherte Schlüssel, Datenbank, Zwischenstand, Berechtigungen, Netzverbindung und Benachrichtigung (noch nicht veröffentlicht; keine neue Berechtigung, keine neue Verbindung). Berichtigt am 2026-12-05: Die Einstellung „Wechsel betonen“ (seit Version 1.0 gespeichert) fehlte in der Liste. Wie sich frühere Versionen unterscheiden, steht im [Anhang](#fruehere-versionen).
- **Anbieter:** grenzenloseSchublade, Maintainer von [github.com/grenzenloseSchublade/atemkraft](https://github.com/grenzenloseSchublade/atemkraft). Kontakt siehe [unten](#kontakt).

## Kurzfassung

Atemkraft erhebt keine Daten über dich. Es gibt kein Konto, keinen Server des Anbieters, keine Analyse, keine Werbung, keine Absturzberichte und kein Tracking; die App enthält keine solchen Bibliotheken und keine Google Play Services. Was du in der App tust, bleibt auf deinem Gerät, solange du es nicht selbst exportierst oder beim Handywechsel überträgst. Die einzige Netzverbindung der App ist der Download einer Stimme, und den löst nur ein Tippen von dir aus. Was die Stores beim Installieren selbst verarbeiten, steht unter [Bezugsquellen](#bezugsquellen).

## Was auf deinem Gerät gespeichert wird

Alles liegt im privaten Speicher der App, den andere Apps nicht lesen können; einzige Ausnahme ist die Beschriftung des Shortcuts „Zuletzt geübt“, die Android selbst auf dem Gerät verwaltet. Der Anbieter erhält davon nichts.

| Ort | Inhalt | So löschst du es |
|---|---|---|
| Logbuch (Datenbank) | abgeschlossene Sitzungen: Übung bzw. Meditation, Zeitpunkt, Dauer, Runden, ab der Version nach 2.11.0 wie lange du danach in der Stille warst (eine Atemübung mit Stille danach ist ein Eintrag); ab Version 2.9.0 auf Wunsch, wie es dir danach ging („ruhiger“, „wie vorher“, „unruhiger“ bzw. „wacher“, „müder“) | einzelne Einträge: ab Version 3.0 *Meins → Logbuch →* Eintrag *→ „Eintrag löschen“*, bis 2.11.0 im Logbuch über den Stift; alles: ab Version 3.0 *Mehr → Einstellungen → „Logbuch leeren …“* oder im Logbuch „Logbuch leeren“, bis 2.11.0 *Einstellungen → Daten → „Logbuch leeren“* (je ein zweiter Tipp bestätigt); App-Speicher löschen |
| Eigene Kreationen (Datenbank) | Name (bei selbst zusammengestellten Mustern frei wählbar, höchstens 80 Zeichen), Phasenlängen (bei selbst zusammengestellten Mustern die ganze Folge aus Ein, Halten und Aus), Art (aktivierend oder nicht), Herkunft (Muster des Tages oder selbst zusammengestellt) und Dauer gespeicherter Muster, Zeitpunkt des Speicherns; ab der Version nach 2.11.0 je Muster die vorherige Fassung (Phasenfolge, Dauer und Name von vor deiner letzten Bearbeitung), damit du sie zurückholen kannst (ab Version 3.0 auf der Tafel des Musters) | einzeln löschen: ab Version 3.0 auf der Tafel des Musters (*Meins →* Muster *→ „Löschen“*), bis 2.11.0 im Tab „Meins“ unter „Eigene Kreationen“ oder auf der Detailseite des Musters (ein zweiter Tipp bestätigt; Anpassungen und bestätigte Sicherheitshinweise des Musters gehen mit); bis Version 2.11.0 auch mit dem Atemkreis ◉ im Muster-Editor |
| Einstellungen | Klang (Lautstärke, Gong-Nachhall, wie deutlich der Ton den Wechsel betont), Atemübung (Ton, ob eine Stimme die Phasen ansagt, Vibration und ob sie als Welle läuft, „Danach in die Stille“ als Startwert jeder Atemübung, „Sicherheitshinweis immer zeigen“ und für welche Übung du den Sicherheitshinweis schon einmal bestätigt hast, bei eigenen Mustern für welche Phasenfolge), Anzeige der Atemübung (automatisch ausblenden, Fortschritt – bis 2.11.0 als Ring, ab Version 3.0 als Linie unter der Form –, Sekunden, nächste Phase, Nachklang am Ende), Meditation (zuletzt gewählte Dauer, Gongs und Anleitung, wie lange du vorher atmest, ob die Anleitung ein Body-Scan ist und ob die Sitzung „zum Einschlafen“ ohne End-Gong endet, Gong-Abstand sowie die Anzeige: automatisch ausblenden, Fortschrittsring, Zeit im Kreis), gewählte Stimme, Anpassungen pro Übung (Dauer, Phasenlängen und ab der Version nach 2.11.0 die Dauer der Stille danach), Übungen, die du mit „Tut mir gut“ markiert hast, bis Version 3.0 ob Verlauf und Logbuch die Tage in Folge zeigen („Serie zeigen“; ab 3.0 gibt es die Serie nicht mehr, der gespeicherte Wert wird beim ersten Start gelöscht und nicht mehr in die Sicherungsdatei geschrieben), ob der Verlauf in „Meins“ eine oder vier Wochen zeigt und bis 2.11.0, welche Sammlung im Tab „Meins“ gewählt war (der Wert bleibt gespeichert, ab Version 3.0 liest ihn die App nicht mehr), ob die App am Ende nach deinem Befinden fragt, ob und wann sie dich erinnert (Uhrzeit, Wochentage), ob du die Willkommenskarte geschlossen hast, ob die App schon nach der Benachrichtigung gefragt hat, ab Version 3.0 die gewählte Atemfigur und ob der Bildschirm beim Atmen dunkel wird (beides in der Sicherungsdatei, sobald du es eingestellt hast) sowie eine Marke, dass die Anzeige beim Atmen einmal auf die Vorgaben von 3.0 umgestellt ist (Sekunden, nächste Phase und Fortschritt sind neu ab Werk aus; wer von 2.11 kommt und sie nie umgestellt hat, behält sie an) und, falls die Einstellungsdatei einmal beschädigt war, wann die App sie zurückgesetzt hat und ob du den Hinweis dazu gesehen hast | Anpassungen pro Übung zurücksetzen (ab Version 3.0 auf der Tafel der Übung bei „Anpassen“ mit ↺); Markierung durch erneutes Antippen aufheben; App-Speicher löschen |
| App-Shortcut „Zuletzt geübt“ (Android) | Name der zuletzt geübten Übung bzw. deines Musters; erscheint, wenn du lange auf das App-Symbol drückst (nicht bei der Resonanz-Atmung, die einen festen Shortcut hat). Android hält ihn auf dem Gerät und sichert ihn nicht. | verschwindet mit dem Leeren des Logbuchs bzw. dem Löschen des Musters; App-Speicher löschen |
| Zwischenstand einer laufenden Übung (ab Version 3.0) | solange eine Übung oder Stille läuft: welche es ist (mit ihrer Phasenfolge und ob sie als intensiv gilt bzw. mit ihren Sätzen), wo sie gerade steht, seit wann sie läuft und was am Ende ins Logbuch käme – damit sie weitergehen kann, wenn Android die App mittendrin beendet. Kein Befinden, kein Wort von „Wie ist dir gerade?“. Er kommt nicht in die Sicherungsdatei und nicht in ein Backup oder auf ein neues Gerät | löscht die App selbst, sobald die Übung endet oder du sie beendest; nach einem Abbruch durch Android beim nächsten Öffnen: Du kannst an derselben Stelle weitermachen oder beenden; ist er älter als 12 Stunden, trägt die App die Übung nach der üblichen Regel ins Logbuch ein (ab 1 Minute) und löscht ihn; App-Speicher löschen |
| Stimmen | heruntergeladene Stimmmodelle (öffentliche Dateien; die Größe zeigt die App vor dem Laden) | „Stimme löschen“ in den Einstellungen |
| Zwischenspeicher | ein laufender Download und beim Entpacken ein Zwischenordner | bei Abbruch oder Fehler löscht die App beides sofort; wird die App mittendrin beendet, beim nächsten Start. In Version 2.5.0 liegt der Download im Cache, den Android auch bei Speichermangel leert; ab der Version danach im Speicher der Stimmen |

Die Suche „Name, Anlass oder Wort“ in „Alle Übungen“ (ab Version 3.0; bis Version 2.11.0 die Befindens-Suche „Wie fühlst du dich?“ im Tab „Atmen“) wird nicht gespeichert: Der Suchtext bleibt nur erhalten, solange er im Feld steht (auch beim Drehen oder wenn Android die App im Hintergrund beendet und du zurückkehrst), und ist weg, sobald du ihn löschst oder mit Zurück die Suche verlässt. Die App bittet die Tastatur, deine Eingaben nicht zu lernen. Ob eine Tastatur-App dieser Bitte folgt, liegt bei ihr.

**Befinden am Ende:** Am Ende einer Übung oder Meditation kannst du mit einem Tipp sagen, wie es dir jetzt geht, verglichen mit vorher. Das ist freiwillig; du kannst es überspringen und unter *Einstellungen → Daten → „Befinden am Ende fragen“* abschalten (ab Version 3.0 *Mehr → Einstellungen → „Logbuch und Befinden“ → „Nach dem Befinden fragen“*). Die Antwort steht nur als Wort an deinem Logbuch-Eintrag; an einem Eintrag im Logbuch (bis 2.11.0 über den Stift) trägst du sie nach, änderst sie oder nimmst sie zurück. Die App rechnet nicht damit: keine Durchschnitte, keine Verläufe, keine Empfehlungen, keine Bewertung. „Logbuch leeren“ löscht sie mit.

**Vorschlag beim Öffnen (ab Version 3.0):** Die App schlägt beim Öffnen eine Übung zur Tageszeit vor. Dafür liest sie die Uhrzeit deines Geräts, keinen Standort; sie speichert davon nichts und schickt nichts weg. Das Wort, das du bei „Wie ist dir gerade?“ tippst, bleibt nur im Arbeitsspeicher, solange die Übung läuft, und steht am Ende als „Vorher: …“ da; es kommt nicht ins Logbuch und nicht in die Sicherung.

Das Logbuch kann Rückschlüsse auf dein Befinden zulassen, weil manche Übungen zu bestimmten Anlässen passen und weil es deine Antworten am Ende enthält. Es steht deshalb nicht im Cloud-Backup; mitgenommen wird es nur, wenn du es selbst tust: ab Version 2.9.0 in der Sicherungsdatei (siehe [Export und Import](#export)) oder bei einer Übertragung beim Handywechsel (siehe [Handywechsel](#wechsel)). Bis Version 2.8.0 enthielt die Export-Datei kein Logbuch.

<a id="deinstallieren"></a>
**Beim Deinstallieren** löscht Android alle Daten der App. Ab Version 2.6.0 bietet Android ab Android 10 dabei an, die Daten zu behalten (Kästchen „App-Daten behalten“ o. Ä., je nach Hersteller und Weg des Deinstallierens). Wählst du das, bleiben Logbuch, Muster, Einstellungen und Stimmen im Speicher deines Geräts, nicht in einer Cloud; installierst du Atemkraft mit derselben Signatur neu, sind sie wieder da. Entfernen kannst du sie dann, indem du die App wieder installierst und den App-Speicher löschst.

<a id="netz"></a>
## Stimm-Download – die einzige Netzverbindung

Wenn du in den Einstellungen bei einer Stimme auf „Laden“ tippst, lädt die App ein Archiv von GitHub:

| Punkt | Inhalt |
|---|---|
| Adresse | `https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/<stimme>.tar.bz2`, von dort weitergeleitet zu `release-assets.githubusercontent.com` |
| Auslöser | nur dein Tippen auf „Laden“; nie automatisch oder im Hintergrund |
| Was GitHub dabei sieht | deine IP-Adresse, Zeitpunkt, die angefragte Datei und den User-Agent der App |
| User-Agent | nur `Atemkraft/<Version>`, ohne Gerätemodell oder Android-Version |
| Was nicht übertragen wird | keine Kennung, kein Konto, keine Daten aus der App |
| Empfänger | GitHub, Inc. (ein Unternehmen von Microsoft, USA). Für die Verarbeitung dort gilt das [GitHub General Privacy Statement](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement). Der Anbieter von Atemkraft hat keinen Zugriff auf diese Daten. |

Die Verbindung ist verschlüsselt (HTTPS). Die App prüft jedes Archiv gegen eine fest hinterlegte Prüfsumme, bevor sie es entpackt. Danach läuft die Sprachausgabe ohne Netz.

Links im Über-Screen (Quellcode, diese Erklärung, Lizenzen) öffnen deinen Browser; diese Aufrufe macht der Browser, nicht die App.

## Sprachausgabe des Systems

Hast du keine Stimme geladen oder gewählt, kann die gesprochene Meditationsanleitung die Sprachausgabe deines Geräts nutzen. Sie erhält nur die festen Ansagetexte der App, nie Daten aus Logbuch oder Einstellungen. Die App wählt dabei eine deutsche Stimme, die kein Netz braucht, sofern eine installiert ist. Ob die Sprachausgabe selbst eine Netzverbindung nutzt, hängt von der installierten Sprach-App ab, nicht von Atemkraft.

## Benachrichtigung

Während einer Meditation zeigt die App eine Benachrichtigung „Meditation läuft“ mit der verbleibenden bzw. vergangenen Zeit, während einer Atemübung „Atemübung läuft“ mit der Runde (z. B. „Runde 2 von 4“), beides auch auf dem Sperrbildschirm. Sie nennt keine Übungen und keine Logbuchdaten. Ab der Version nach 2.11.0 hat sie dazu „Pause“ bzw. „Weiter“, und die Taste am Kopfhörer steuert die Sitzung über eine Android-Mediensitzung; diese meldet dem System (und z. B. einem verbundenen Auto oder einer Uhr) nur denselben Titel, „Atemübung läuft“ bzw. „Meditation läuft“. Ab Version 3.0 heißt die Meditation „Stille“ („Stille läuft“); dazu kommen die Zustände „pausiert“ und, im offenen Halten, „Atemübung wartet“ sowie bei unterbrochenem Ton ein Satz, wodurch (Anruf, andere App, Kopfhörer getrennt). Auch dann nennt sie keine Übung. Damit ein Telefonat die Übung pausiert, liest die App während eines Laufs den Audio-Modus des Geräts (wird gerade telefoniert, ja oder nein) – ohne Berechtigung, ohne Nummern oder Gesprächsdaten, nichts davon wird gespeichert.

**Erinnerung (ab Version 2.9.0):** Schaltest du unter *Einstellungen → Erinnerung* (ab Version 3.0 *Mehr → Einstellungen → Erinnerung*) „Ans Atmen erinnern“ ein (ab Werk aus), zeigt die App zur gewählten Uhrzeit an den gewählten Tagen die Benachrichtigung „Zeit für ein paar Atemzüge?“; ein Tipp öffnet die App. Geplant wird sie vom Android-System auf deinem Gerät (JobScheduler), ohne Netzverbindung; Android kann sie im Energiesparmodus etwas später zeigen, kommt sie mehr als drei Stunden zu spät, lässt die App sie aus. Sie zählt nichts und nennt keine Übung. Ausschalten in den Einstellungen; die Benachrichtigungen selbst schaltest du auch in den Android-Einstellungen ab (Kanal „Erinnerung“).

<a id="export"></a>
## Export und Import

Unter *Einstellungen → Daten* (ab Version 3.0 *Mehr → Einstellungen → Sicherung*) sicherst du mit „Exportieren“ ab Version 2.9.0 alles in einer Datei (`atemkraft-sicherung-<datum>.json`): deine eigenen Kreationen (Name, Phasenlängen bzw. Phasenfolge, Art, Herkunft, Dauer, Zeitpunkt des Speicherns und ihre Anpassungen), das **Logbuch** (Übung bzw. Meditation, Zeitpunkt, Dauer, Runden, die Stille danach und, falls du es angegeben hast, dein Befinden danach), die Übungen, Muster und die Meditation mit „Tut mir gut“ und die Einstellungen, die auf jedem Gerät gleich gelten (Klang, Anzeige, Meditation, Anpassungen eingebauter Übungen; ab Version 3.0 auch die Atemfigur und „Beim Atmen dunkel“, wenn du sie eingestellt hast), dazu den Zeitpunkt des Exports. Ab Version 3.0 findest du die Sicherung unter *Mehr → Einstellungen → Sicherung*, unter *Meins → Als Datei sichern* und im Logbuch vor dem Leeren; sie sichert dieselbe Datei. Nicht darin: Suchtexte, die gewählte Stimme, die Erinnerung, ob du Sicherheitshinweise bestätigt hast und die vorherige Fassung deiner Muster (sie dient nur dem Zurückholen auf diesem Gerät). Die Datei ist nicht verschlüsselt; wer sie hat, kann dein Logbuch lesen. Den Speicherort wählst du selbst über die Dateiauswahl von Android; die App behält danach keinen Zugriff. Wohin die Datei weitergeht (z. B. in einen Cloud-Ordner), entscheidest du. Bis Version 2.8.0 enthielt die Datei (`atemkraft-muster-<datum>.json`) nur die Kreationen.

Mit „Importieren“ liest die App eine Datei, die du in der Dateiauswahl wählst, einmal ein, prüft sie und zeigt zuerst, was darin ist; geschrieben wird erst nach „Übernehmen“. Kreationen, Logbuch-Einträge und Markierungen kommen zu dem dazu, was schon da ist (Doppeltes bleibt einmal); die Einstellungen ersetzt sie nur, wenn du „Einstellungen ersetzen“ einschaltest. Ältere Dateien mit nur Kreationen lassen sich weiter einlesen. Auch hier behält die App keinen Zugriff auf die Datei.

<a id="wechsel"></a>
## Kein Cloud-Backup, Handywechsel

Die App ist vom Android-Cloud-Backup ausgeschlossen. Ab Android 12 kann die direkte Übertragung beim Handywechsel (Kabel oder WLAN-Direkt, z. B. Smart Switch) Logbuch, Muster und Einstellungen von Gerät zu Gerät mitnehmen, ohne Umweg über eine Cloud; ob sie das tut, hängt laut Android-Dokumentation vom Gerätehersteller ab. Stimmen lädst du danach neu. Bis Android 11 ist auch diese Übertragung abgeschaltet.

<a id="berechtigungen"></a>
## Berechtigungen

| Berechtigung | Wofür |
|---|---|
| Internet (`INTERNET`) | nur der Stimm-Download |
| Vibration (`VIBRATE`) | fühlbare Phasenwechsel oder, wenn du es wählst, eine Welle im Takt des Atems und ein kurzer Tick beim Antippen des Kreises; beides folgt dem Schalter „Vibration“. Die Rasten des Zeitrings in der Meditation sind Berührungs-Feedback und folgen der Android-Einstellung dafür, nicht dem Schalter |
| Aktiv halten (`WAKE_LOCK`) | hält den Prozessor während einer laufenden Meditation oder Atemübung wach, damit Gongs und Phasen-Töne pünktlich kommen |
| Vordergrunddienst (`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`) | Meditation und Atemübung laufen bei ausgeschaltetem Bildschirm und im Hintergrund weiter |
| Benachrichtigungen (`POST_NOTIFICATIONS`) | Status der laufenden Meditation oder Atemübung mit „Pause“/„Weiter“ und „Beenden“; ab Android 13 fragt die App einmal danach, wenn deine erste Sitzung zu Ende ist (ab der Version nach 2.11.0; vorher beim ersten Start) – ab Version 3.0 zurück im Raum als Zeile mit einem Satz, wozu, und erst „Erlauben“ öffnet die Abfrage von Android; „Nicht jetzt“ fragt nicht wieder. Lehnst du ab, laufen Sitzungen trotzdem, nur ohne diese Benachrichtigung. Ab Version 2.9.0 auch die Erinnerung; ist die Erlaubnis noch nicht erteilt, fragt das Einschalten der Erinnerung danach |
| Nach dem Neustart ausführen (`RECEIVE_BOOT_COMPLETED`) | ab Version 2.9.0, nur damit eine eingeschaltete Erinnerung einen Neustart des Geräts übersteht; die App startet dabei nichts selbst |
| Sichtbarkeit der Sprachausgabe (`<queries>` für `TTS_SERVICE`) | die Sprachausgabe des Geräts finden |

Hinzu kommt `app.atemkraft.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, die Android-Bibliothek AndroidX automatisch einträgt; sie gilt nur innerhalb der App. Die App fragt weder Standort, Kontakte, Kamera, Mikrofon noch Speicher ab.

<a id="bezugsquellen"></a>
## Bezugsquellen und Store-Betreiber

Die App ist auf allen Wegen dieselbe, mit derselben Signatur. Wer dir die App liefert, verarbeitet dabei eigene Daten nach seinen eigenen Regeln; darauf hat der Anbieter keinen Einfluss.

| Bezugsquelle | Wer was verarbeitet | Was der Anbieter davon erhält |
|---|---|---|
| GitHub-Releases (auch über Apps wie Obtainium) | GitHub sieht beim Herunterladen IP-Adresse, Zeitpunkt und User-Agent ([GitHub General Privacy Statement](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement)) | nur die Zahl der Downloads je Datei |
| Google Play (geplant) | Google verarbeitet als Store-Betreiber dein Google-Konto, Installationen, Updates und Bewertungen ([Datenschutzerklärung von Google](https://policies.google.com/privacy)) | zusammengefasste Zahlen in der Play Console (z. B. Installationen nach Land und Gerät) und öffentliche Bewertungen; hast du in Android erlaubt, Nutzungs- und Diagnosedaten mit Google zu teilen, auch anonymisierte Absturzberichte (Android vitals), ohne Angaben zu deiner Person |
| F-Droid (geplant) | der F-Droid-Client und die Server des F-Droid-Repos, ohne Konto ([Über F-Droid](https://f-droid.org/en/about/)) | nichts |

Die App selbst sendet auf keinem dieser Wege etwas an den Anbieter oder an den Store.

## Deine Rechte

Über die App verarbeitet der Anbieter keine Daten über dich; es gibt bei ihm also nichts, worüber er Auskunft geben, was er berichtigen oder löschen könnte. Schreibst du ihm über GitHub (siehe [Kontakt](#kontakt)), sieht er deinen GitHub-Namen und was du dort schreibst; ein Issue ist öffentlich. Deine Daten in der App verwaltest und löschst du selbst (siehe oben). Für Daten bei GitHub, Google oder F-Droid wende dich an diese. Du hast das Recht, dich bei einer Datenschutz-Aufsichtsbehörde zu beschweren (Art. 77 DSGVO).

<a id="kontakt"></a>
## Kontakt

Fragen zum Datenschutz: [Issue im Repo](https://github.com/grenzenloseSchublade/atemkraft/issues) eröffnen. Vertraulich, etwa bei einer Sicherheitslücke: [Private Vulnerability Reporting](https://github.com/grenzenloseSchublade/atemkraft/security/advisories/new), siehe [SECURITY.md](SECURITY.md#melden).

## Änderungen

Ändert sich etwas am Umgang mit Daten, steht das in dieser Datei mit neuem Stand-Datum; frühere Fassungen zeigt die Versionsgeschichte im Repo.

<a id="fruehere-versionen"></a>
## Anhang: frühere Versionen

Wer eine ältere Version nutzt: Diese Punkte weichen von der Beschreibung oben ab.

| Thema | Abweichung |
|---|---|
| Cloud-Backup | **Bis einschließlich Version 1.5.1** ist das Android-Backup erlaubt: Ist auf deinem Gerät die Sicherung eingeschaltet (meist in dein Google-Konto), kann Android Logbuch, Muster und Einstellungen dorthin sichern, Stimmen nicht. Auch die Übertragung beim Handywechsel funktioniert dort unter Android 11 und älter. Der Anbieter hat auf diese Sicherung keinen Zugriff. Abschalten lässt sie sich in der Regel nur für das ganze Gerät, in den Sicherungs-Einstellungen von Android (Bezeichnung je nach Hersteller). Ob das Update auf Version 1.6.0 eine schon angelegte Sicherung entfernt, dokumentiert Android nicht; ansehen und löschen kannst du Sicherungen in deinem Google-Konto. |
| User-Agent beim Stimm-Download | **Bis einschließlich Version 1.5.1** sendet die App den Standard von Android, der Android-Version und Gerätemodell enthält (z. B. `Dalvik/2.1.0 (Linux; U; Android 14; <Modell> Build/…)`). |
| Stimme GLaDOS | **Bis einschließlich Version 1.5.1** gibt es die Stimme GLaDOS. Ab Version 1.6.0 löscht die App ein geladenes Modell beim Start selbst und vergisst die Wahl; die Meditationsanleitung nutzt dann die Sprachausgabe des Systems. |
| Befindens-Suche, Export und Import | erst ab Version 1.6.0. Die Suche lag bis Version 2.1.0 im eigenen Tab „Anlass“ (vorher „Situationen“ bzw. „Anlässe“ genannt). |
| Vibration | **Bis einschließlich Version 1.5.1** vibriert der Tick beim Antippen des Kreises auch bei ausgeschaltetem Schalter. Die Rasten des Zeitrings gibt es ab Version 1.6.5. |
| Benachrichtigung, Vordergrunddienst, Aktiv halten | **Bis einschließlich Version 2.0.2** nur bei der Meditation, nicht bei der Atemübung; die Frage nach der Benachrichtigung kommt dort beim ersten Start einer Meditation. |
| Teil-Downloads | **Bis einschließlich Version 2.5.0** im Cache der App (siehe Zwischenspeicher oben). |
| Deinstallieren | **Bis einschließlich Version 2.5.0** bietet Android nicht an, die Daten zu behalten. |
