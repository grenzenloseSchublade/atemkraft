# Spezifikation: Ablauf-Kern `SessionEngine` (v3)

Stand 2026-11-27, Neubau v3.0 Phase 1. Grundlage: [Phase-0-Prüfung §3](../recherche/2026-11-27-v3-pruefung.md#3-abläufe), Entscheidung „v3-Architektur“ ([DECISIONS 2026-11-27](../DECISIONS.md)), Backlog S-41. Gilt ab Phase 3; bis zur Umschaltung liefen `BreathSessionController` und `MeditationController` unverändert. Seit Phase 5 (P5-6, 2026-12-02) gibt es sie nicht mehr: Nur der Kern führt Sitzungen (Abschnitt „Abläufe von 2.11 entfernt“).

## Ziel

Ein einziger, plattformneutraler Kern für jede Sitzung: Atemübung, stille Meditation, „Danach in die Stille“, „Vorher atmen“ und Body-Scan. Heute machen zwei Controller dasselbe auf zwei Arten (Uhr, Pause, Logbuch, Ausklang, Fehler); die Übergabe zwischen ihnen hängt an der Reihenfolge von Aufrufen. Der Kern macht daraus **einen Lauf aus Segmenten**.

## Plan aus Segmenten

```kotlin
sealed interface Segment {
    data class Breath(
        val exerciseId: String, val name: String, val family: BreathingFamily?,
        val timeline: List<RuntimePhase>, val rounds: Int,
    ) : Segment
    data class Silence(
        val durationMs: Long?,            // null = offen (∞)
        val startGong: Boolean, val endGong: Boolean, val gongEveryMs: Long?,
        val speech: List<SpeechCue>,      // Stille-Bogen oder Body-Scan, vorab geplant
        val sleepEnding: Boolean,
    ) : Segment
}
data class SessionPlan(val segments: List<Segment>, val countdown: Boolean = true)
```

- Atemübung allein: `[Breath]`. Meditation allein: `[Silence]`. „Danach in die Stille“: `[Breath, Silence]`. „Vorher atmen“: `[Breath(Resonanz), Silence]`. Body-Scan ist ein `Silence` mit anderem `speech`.
- Den Plan baut die Oberfläche bzw. ihr ViewModel aus Übung und Einstellungen; der Kern kennt keine Einstellungen und keine Texte (die Sätze werden hineingereicht).

## Zustände und Ereignisse

```kotlin
enum class EndReason { NATURAL, USER }      // Ersetzen, Verwerfen, Fehler: ohne Ende-Screen nach Idle
sealed interface EngineState {
    data object Idle : EngineState
    data class Preparing(val secondsLeft: Int, val plan: SessionPlan) : EngineState
    data class Active(
        val segment: Int, val phase: RuntimePhase?, val remainingMs: Long, val elapsedMs: Long,
        val paused: Boolean, val waiting: Boolean, val activeMs: Long, val progress: Float, val muted: Boolean,
    ) : EngineState
    data class Finishing(val reason: EndReason) : EngineState
    data class Finished(
        val reason: EndReason, val atMs: Long, val logId: Long?, val activeMs: Long,
        val silenceMs: Long, val feelingOptions: List<Feeling>,
    ) : EngineState
}
sealed interface EngineEvent {
    data class PhaseStarted(val audio: PhaseAudio, val fresh: Boolean) : EngineEvent
    data class Gong(val kind: GongKind) : EngineEvent      // START, INTERVAL, END, BREATH_FINISH
    data class Speak(val text: String) : EngineEvent
    data object StopSpeech : EngineEvent
    data class SegmentChanged(val to: Int) : EngineEvent   // Oberfläche: Stille blendet ein
}
```

`Finishing` ist sichtbar (heute ein verstecktes Flag in der Meditation). Aus genau diesem einen Zustand leiten sich Nachklang, Wachhalten, Bildschirm-an und Benachrichtigung ab.

## Ports (vom Kern gefordert, von `:core:data` und `:core:playback` geliefert)

```kotlin
fun interface MonotonicClock { fun nowMs(): Long }          // App: elapsedRealtime; Test: virtuelle Zeit
interface LogbookPort {
    suspend fun append(entry: SessionLogEntry): Long
    suspend fun addSilence(id: Long, ms: Long): Boolean
    suspend fun setFeeling(id: Long, feeling: Feeling)
}
interface ForegroundPort { fun hold(); fun release() }     // ein Halter für einen Lauf
interface CheckpointPort {                                 // E-9: in der App FileCheckpointPort (no_backup)
    suspend fun save(checkpoint: Checkpoint?); suspend fun load(): Checkpoint?
}   // Checkpoint(savedAtEpochMs, drafts: List<LogDraft>, resume: ResumePoint?)
```

## Schnittstelle

```kotlin
class SessionEngine(
    clock: MonotonicClock, dispatcher: CoroutineDispatcher,
    log: LogbookPort, foreground: ForegroundPort,
    gongTailMs: () -> Long, epochMs: () -> Long,   // Dauer eines hörbaren End-Gongs; ob er klingt, entscheidet der Kern
) {
    val state: StateFlow<EngineState>
    val events: SharedFlow<EngineEvent>
    fun start(plan: SessionPlan)            // ersetzt einen laufenden Plan (Logbuch-Regel, ohne Ende-Screen)
    fun pause(); fun resume(); fun continueOpenPhase()
    fun stop()                              // Nutzer beendet
    fun discard()                           // ersetzt ohne Ende-Screen
    fun setSilenceTail(tail: Segment.Silence?)  // Schalter „Danach in die Stille“ in der Übung
    fun toggleMute(); fun onUnplugged(); fun onFocusLost(lost: Boolean)
    fun answerFeeling(feeling: Feeling)
}

/** Rein und tabellarisch testbar: was klingt, vibriert und spricht in welchem Zustand. */
fun audioIntent(state: EngineState, cues: CueSettings, muted: Boolean, focusLost: Boolean): AudioIntent
```

## Regeln

1. **Ein Ablauf zur Zeit, an einer Stelle:** `start` ersetzt einen laufenden Plan; der Ausschluss lebt nur im Kern (heute an drei Stellen).
2. **Atmen → Stille ist ein Lauf.** Beim Segmentwechsel wird der Eintrag der Atemübung angelegt, die Stille später per `addSilence` ergänzt; unter 60 s Stille bleibt der Eintrag unverändert. Kein Warten auf einen fremden Eintrag, keine Übergabe des Service.
3. **Logbuch:** natürliches Ende immer ein Eintrag; vorzeitiges Ende ab 60 s aktiver Zeit, mit den vollständigen Runden; leere Timeline schreibt nichts.
4. **Fehler wirkt wie ein Stopp der Person:** gleiche Logbuch-Regel, dann `Idle`, Hinweis über `UncaughtErrors` – für beide Segmentarten gleich.
5. **Geschrieben wird in einem eigenen Scope**, unabhängig vom laufenden Runner: Abbruch während `Finishing` verliert nichts.
6. **Gong:** Der Start-Gong einer Stille klingt nur, wenn kein Ausklang der Atemübung mehr läuft (Ausklang 0: kein Abschluss-Gong mit Ton, stumm oder Fokus fort – entschieden im Kern); sonst ist der Gong der Atemübung der Beginn der Stille (ein Gong statt zwei).
7. **Pause** in `Preparing` und im offenen Halten nicht möglich; die Restzeit wird beim Pausieren exakt aus der Uhr genommen, nicht vom letzten Tick.
8. **Befinden:** `answerFeeling` wartet höchstens auf das Schreiben des Eintrags; schlägt das Schreiben fehl, ist die Frage beendet statt zu hängen.
9. **Audio-Entscheidungen** (Ton, Haptik, Stimme, Fokus) nur über `audioIntent`; die Adapter führen sie aus und entscheiden nichts.

## Befunde der Phase 0 und ihre Behebung

| Befund | Behebung im Kern |
|---|---|
| B1 Fehlerpolitik ungleich | Regel 4 |
| B2 Prozesstod ohne Zwischenstand | **Entschieden 2026-12-02 (E-9), gebaut 2026-12-03:** `CheckpointPort` speichert Plan und Stand lokal (SEC-PRIV-04: nur auf dem Gerät, nicht in der Sicherung, beim Ende gelöscht); beim nächsten Öffnen wird der Lauf pausiert an derselben Stelle angeboten, älter als 12 h nach der Logbuch-Regel nachgetragen (Abschnitt „Rückweg und Wiederaufnahme“). |
| B3 Ausschluss und Übergabe verteilt | Regel 1 und 2 |
| B4 Eintrag geht beim Abbruch in `finishing` verloren | Regel 5, sichtbarer Zustand `Finishing` |
| B5 Fokus vor Gong-Ende abgegeben (unsicher) | `audioIntent` hält den Fokus bis `tailMs` vorbei; R-AUDIO am A54 |
| B6 Stimmen-Modell beim Übergang doppelt geladen (unsicher) | ein Lauf, eine Stimme je Plan im Adapter |
| B7 Uhr mit implizitem Laufzustand | `MonotonicClock` ohne Zustand; aktive Zeit führt der Kern |
| B8 Restzeit vom letzten Tick | Regel 7 |
| B9 Befinden wartet ewig, Eintrag mit 0 ms | Regel 3 und 8 |
| B10 Wach- und Bildschirm-Politik doppelt | abgeleitet aus `EngineState` |
| B11 Nachklang liest die Systemuhr | `Finished.atMs` aus der Kern-Uhr |
| B12 `stopService` direkt nach dem Start (unsicher) | `ForegroundPort.hold()` erst bei `Preparing`, `release()` erst nach dem Ausklang |
| B13 Coordinator nie freigegeben, Dauerton-Thread läuft stumm | Adapter-Lebenszyklus an `hold`/`release` gebunden |

## Tests

- Alle Fälle in reinem Kotlin mit virtueller Zeit (`runTest`, `StandardTestDispatcher`, Uhr = `testScheduler.currentTime`), ohne Android und ohne DataStore; Fakes `FakeLogbook`, `FakeForeground` in `:core:testing`.
- Pflichtfälle: Atmen → Stille (ein Gong, ein Eintrag mit `silenceMs`, Halter fällt nie auf 0), Fehler ab 60 s schreibt, Abbruch in `Finishing`, Pause in `Preparing`/Warten abgelehnt, „Nochmal“, „Vorher atmen“, `audioIntent` als Tabelle (Fokusverlust, stumm, End-Gong, Einschlafen). Takt über 30 min (Resonanz und Box, mit Pausen, Sekundentakt und Prozesstod) mit einer Uhr, die nach jedem Warten 0–8 ms zu spät weckt: jeder Phasenwechsel höchstens ein spätes Aufwachen hinter der Summe der Phasen davor, die Verspätung sammelt sich nicht an (ein Anker auf „jetzt“ statt aufs Soll-Ende scheitert daran).
- `PlaybackFlowTest` wandert auf den Kern; der Teil von R-AUDIO, der sich heute nicht automatisch prüfen lässt, wird zur Tabelle. **Erledigt mit P5-6** (Abschnitt „Abläufe von 2.11 entfernt“).

## Umsetzung (Phase 2, 2026-12-01)

Code in `:core:playback`, Paket `app.atemkraft.playback.engine` (`EngineModel.kt`, `SessionEngine.kt`, `AudioIntent.kt`), ohne Android-Importe; Fakes `FakeLogbook`, `FakeForeground`, `FakeCheckpoint` in `:core:testing`, Tests in `SessionEngineTest`. Seit dem Umschalten (Phase 5) nutzt die Oberfläche nur den Kern; `PlaybackFlowTest` ist mit P5-6 aufgegangen (Abschnitt „Abläufe von 2.11 entfernt“). Abweichungen von der Skizze oben:

- **Befinden als `FeelingAnswer`** (`:core:domain`) statt nacktem `Feeling`: `LogbookPort.setAnswer`, `answerFeeling(FeelingAnswer)`, `Finished.answer`. Die Körperzone (`FeltZone`, Kopf/Brust/Bauch) kommt später als optionales Feld dazu, ohne `Feeling` und seine eingefrorenen Namen zu ändern.
- **Zusätzliche Felder:** `Active.plan`, `Active.phaseIndex`, `Breath.activating` (Antwortreihe), `Breath.finishGong` (Abschluss-Gong mit Ton, aus dem Ton-Modus wie die Gongs der Stille), `Finishing.endGong`/`tailMs` und `Finished.endGong`/`tailMs` (für `audioIntent`), `Active.soundLoss`, `muted` und `focusLost` als `StateFlow`; `again()` für „Nochmal“ mit dem zuletzt gelaufenen Plan.
- **Befinden-Reihe** nach dem Segment, in dem der Lauf endet: endet er in einer Stille (auch „Danach in die Stille“ und „Vorher atmen“), fragt der Kern wie heute der `MeditationController` mit `CALM_SCALE`, auch nach einer aktivierenden Übung – das Gefühl am Ende prägt die Stille, nicht die Übung davor. Endet er in der Atemübung, gilt die Reihe der Übung (`Feeling.scaleFor`).
- **Ausklang im Kern (Regel 6 und 9):** Statt `tailMs(muted)` liefert der Adapter nur `gongTailMs()`, die Dauer eines hörbaren Gongs. Ob der End-Gong klingt (`Breath.finishGong`, Stummschalter, Fokusverlust), entscheidet der Kern beim Ende und legt es als `tailMs` in `Finishing`/`Finished` (0 = keiner); daran hängen Start-Gong der Stille, Fokus bis zum Ausklang (`audioIntent`) und Freigabe des Halters (B12).
- **`EndReason`** hat nur `NATURAL` und `USER`: Ersetzen, Verwerfen und Fehler schreiben nach der Logbuch-Regel und führen ohne Ende-Screen nach `Idle`, ein `Finishing` dafür gibt es nicht.
- **Bilanz = Logbuch-Zeit:** Stille unter einer Minute nach dem Atmen geht weder ins Logbuch noch in `Finished.activeMs`/`silenceMs`.
- **Tonverlust (Entscheidung 2026-12-01):** `Active.soundLoss` sagt, warum gerade nichts klingt – `FOCUS` (andere App), `UNPLUGGED` (Kopfhörer abgezogen, stumm), `MUTED` (Stummschalter); Unfreiwilliges geht vor. Die v3-Oberfläche macht daraus einen spürbaren Hinweis; ob der Lauf überhaupt Ton hätte, weiß sie aus den Einstellungen.
- **Thread-Vertrag:** Der Kern ist nicht synchronisiert. Alle öffentlichen Aufrufe kommen auf dem einen Thread des übergebenen Dispatchers (App: `Dispatchers.Main.immediate`, Test: `StandardTestDispatcher`). Der erste Aufruf legt den Thread fest; jeder Aufruf und jeder Takt von einem anderen Thread wirft `IllegalStateException`.
- **Zeit:** Phasenenden, Restzeit und Gongs hängen an der aktiven Zeit des Laufs; Takt der Stille 200 ms statt 33 ms (ZT-19).
- **Takt (UX-Prüfung 2026-12-02 „Akku“, seit 2026-12-03):** Seit die Atemfigur ihren Füllstand selbst aus dem Anker rechnet (G1), braucht kein Bild den Kern. `setTickNeed(seconds)` sagt ihm, ob die Oberfläche jede Sekunde einen Stand braucht (Sekunden der Phase, Fortschritt, Uhr der Stille sichtbar, App im Vordergrund; das Vollbild meldet es über `TickNeed`, das `AblaufViewModel` setzt beim Entstehen und beim Abräumen „nein“). Sonst schläft er beim Atmen bis zum nächsten Ereignis: Phasenende, Vorankündigung (`PhaseEndingSoon`), Zwischenstand, volle Minute der aktiven Zeit (Logbuch-Minuten der Nachfrage und des Raums) und des Rests („noch … min“ der Mini-Leiste, Benachrichtigung); in der Stille dazu Intervall-Gong und nächster Satz; im offenen Halten höchstens jede Sekunde. Ein Wechsel des Bedarfs weckt ihn sofort. Phasenwechsel bleiben exakt, weil sie an der Uhr hängen, nicht am Takt. Bis zum ersten `setTickNeed` meldet er wie bis 3.0 je Bild (33 ms, Stille 200 ms) – für Aufrufer ohne Oberfläche, die den Zustand fortlaufend lesen (Kern-Tests). Test: `SessionEngineTest.takt_…` (ohne Anzeige höchstens drei Zustände je Phase, mit Sekunden jede Sekunde, Phasenbeginn auf die Millisekunde).
- **Start wartet auf die Stimme (Befund 8):** `startReady` (vom Audio-Adapter: die gewählte Stimme lädt nicht mehr, ihre fünf Phasenwörter sind vorab gesprochen) – der Countdown bleibt höchstens 2 s länger auf „1“; ein Tipp auf die Zahl beginnt sofort.
- **Ende durch die Person:** mit Eintrag (ab einer Minute bzw. nach fertigem Atem-Segment) Ende-Screen `Finished(USER)` mit dem End-Gong des laufenden Segments, sonst `Idle` – für beide Segmentarten gleich (ZT-05; ob es so bleibt, entscheidet E-6).
- **`audioIntent`** nimmt zusätzlich `AudioCapabilities` (Stimme bereit, Welle möglich), damit die Adapter auch dort nichts entscheiden; dazu `EngineState.keepsScreenOn` (B10).
- **`CheckpointPort`** ist ein optionaler Parameter; ohne ihn speichert der Kern nichts (Tests). In der App hängt seit E-9 `FileCheckpointPort` daran (Abschnitt „Rückweg und Wiederaufnahme“). Zwischenstände laufen streng nacheinander; gelöscht wird erst, wenn der Eintrag geschrieben ist. Stirbt der Prozess genau zwischen Schreiben und Löschen, entsteht der Eintrag beim Nachtragen doppelt bzw. kommt der beendete Lauf noch einmal – ein Fenster von Millisekunden, bewusst offen. B5, B6 und B13 liegen bei den Adaptern, die mit der Umschaltung entstehen.


### Kern in der App (Scheibe 1, Paket P2, 2026-12-01)

Der Kern läuft jetzt mit allen Adaptern in der App, aber nur in der Vorschau v3 (`BuildConfig.V3_UI`); im Release entsteht keine Instanz (`AtemkraftApplication.sessionEngine` fragt den Schalter, `AppContainer.sessionEngine` ist `by lazy`). Eine Oberfläche nutzt ihn erst ab P3. **Seit dem Umschalten (Phase 5, P5-3, 2026-12-02):** Release und Debug nutzen ihn; der Schalter ist weg, `AtemkraftApplication.sessionEngine` und `PlaybackDependencies.sessionEngine` sind nicht mehr nullbar, `AppContainer.sessionEngine` bleibt `by lazy` (angelegt mit der ersten Seite, die ihn braucht, oder beim Speicherdruck).

- **Neu im Kern (additiv):** `skipCountdown()` („Tippen beginnt sofort“, RN-18); `toSilence(fallback)` (adr-nachtrag Regel 12: das Atem-Segment endet wie ein Stopp nach Regel 3 – unter einer Minute ohne Eintrag und ohne Bilanz –, die Stille aus dem Plan oder `fallback` beginnt sofort, auch aus Pause und offenem Halten; Gong nach Regel 6: der Abschluss-Gong klingt, hörbar ist er der Beginn der Stille); `positionOf(state)` in `Position.kt` („Wo bin ich?“: Phase, Runde x/y, Rest der Phase, Rest des Segments und des Plans aus festen Teilen mit Merker für offene Teile, als Nächstes; der Wert ist der Stand des letzten Takts); in `AudioIntent.kt` `darkAllowed(cues)` (Ton, Stimme oder Vibration führen), `noticeableSoundLoss` (Tonverlust zählt nur unfreiwillig und nur, wenn das Segment Ton hätte), `gongAudible` und `phaseStartIntent` (Ereignisse klingen unabhängig davon, welchen Zustand der Adapter zuletzt sah: Der erste Phasenbeginn kommt vor dem ersten `Active`, der Start-Gong der Stille vor ihrem).
- **Plan-Fabrik `SessionPlanFactory`:** Übung + gespeicherte Anpassung (`IntervalOverrides`, geklemmt wie `SessionAdjustState.applyStored`) + `CueSettings` → `[Breath]` oder `[Breath, Silence]`; `activating` aus der Übung, `finishGong` = Ton-Modus nicht aus. **Stille nach dem Atmen mit eigener Begleitung** (RN-45a, gegen AB-11): Gong am Anfang und am Ende, keine Sätze, kein Intervall-Gong, nie „Zum Einschlafen“; Dauer aus „Anpassen“ (0 = aus), sonst bei eingeschaltetem „Danach in die Stille“ die Minuten der Stille-Wahl, bei ∞ 5 min (KL-3, Vorschlag; adr-nachtrag Regel 12 sagt noch „erbt“). Nie nach Übungen mit `silenceAfterAllowed = false`. „Lieber nur Stille“: `stillness(config)` → `[Silence]` aus der gespeicherten Stille-Wahl mit `planMeditationSpeech` (Bogen bzw. Body-Scan, „Zum Einschlafen“, Intervall-Gong); bei ∞ reicht der Sprachplan 12 h weit.
- **Adapter** (`playback/engine/adapter`): `ElapsedRealtimeClock`; `RoomLogbookPort` (dieselbe Tabelle wie 2.11, Antwort über `setFeeling`); `ServiceForegroundPort` am eigenen Halter `PlaybackServiceLinks.link("engine")`, mit `open`/`close` des Audio-Adapters (B13); `EngineAudioAdapter` führt `audioIntent` aus: Wechselton und Gong (`ToneCuePlayer`), Dauerton (`ContinuousTonePlayer`, Thread endet mit dem Intent `OFF` bzw. `close`; einen Track, den das Gerät nicht hergibt, und einen toten Track nach einem Neustart des Audioservers fängt er ab: einmal neu bauen, sonst still weiter, `isRunning` wird falsch), Vibration als Impuls oder Welle (`HapticPlayer`), eine Stimme für Phasenwörter und Sätze der Stille (`PhaseVoice`, B6; neu `sayText`), Telefonat pausiert (`CallWatcher`, E3), Audio-Fokus (`HOLD` beim Atmen, `PER_SOUND` je Gong oder Satz in der Stille, `UNTIL_TAIL` bis `close` nach dem Ausklang, B5) und Kopfhörer-Wächter. **Tonverlust:** `SoundLossNotice` (Anruf erkannt am Audio-Modus des Geräts, ohne Berechtigung; andere App; Kopfhörer ab), einmal dreimal kurz vibrieren (`HapticPlayer.soundLossNotice`, folgt dem Schalter „Vibration“ wie AUDIO-05); `reclaimSound()` fragt den Fokus neu an bzw. spielt nach abgezogenen Kopfhörern am Handy weiter. `EngineRuntime` bündelt Kern und Adapter, Dispatcher `Main.immediate`.
- **Service:** `PlaybackDependencies.sessionEngine` (seit P5-3 nicht nullbar) ist seit P5-6 die einzige Quelle des Service. Benachrichtigung nach RN-39 ohne Übungsnamen („Atemübung läuft/pausiert/wartet“, „Stille läuft/pausiert“, Restzeit in ganzen Minuten; mit offenen Phasen die Runde), im offenen Halten „Weiter“ (KL-14, auch die Kopfhörertaste), beim Tonverlust der Wortlaut aus RN-43 und ein Tipp holt den Ton zurück; sonst öffnet ein Tipp die App mit `PlaybackService.ACTION_OPEN_SESSION` (Vollbild ab P3). Wakelock im Countdown und im Lauf, nicht in der Pause. Bis P5-3 war der Wert nullbar und ohne Kern blieb alles wie in 2.11; das gibt es nicht mehr.
- **Nicht gebaut:** Körperzone, Vorher-Wort (`CheckpointPort` kam 2026-12-03, Abschnitt „Rückweg und Wiederaufnahme“); die Pause nach 5 min offenem Halten (KL-14, Vorschlag); der End-Gong als drei Vibrationen bei dauerhaftem Tonverlust (RN-43, Vorschlag). Keine neue Berechtigung, keine neue Verbindung, kein neuer gespeicherter Wert.

### Kern der Stille (Scheibe 2, Paket P1, 2026-12-02)

Was die Oberfläche der Stille (RN-23, RN-25, RN-5b) aus dem Kern liest; additiv, die Abläufe von 2.11 bleiben unberührt.

- **Herkunft des Plans:** `SessionPlan.origin` (`PlanOrigin.EXERCISE` ab Werk, `STILLNESS` aus „Stille einrichten“ bzw. „Lieber nur Stille“). `again()`, `toSilence` und `setSilenceTail` kopieren den Plan und behalten sie. Die Oberfläche richtet danach Pause und Ende aus („Danach in die Stille“ nur bei Übungen, „Anpassen“ am Ende der Stille); der Kern unterscheidet nicht.
- **Anleitung der Stille:** `Segment.Silence.guide` (`SilenceGuide.NONE`, `SENTENCES`, `BODY_SCAN`, ab Werk `NONE`) sagt, welche Sätze `speech` sind; der Kern spricht weiter nur `speech`.
- **Plan-Fabrik `stillness(config, before, cues, random, countdown)`:** Sätze nach der Wahl, nicht danach, ob beim Planen schon eine Stimme spricht (die Sprachausgabe des Geräts meldet sich erst nach dem Anbinden; ein schneller Start verlöre sonst die Anleitung, auch für „Nochmal“). Ohne Stimme schweigt ein Satz im Adapter, und die Oberfläche zählt ihn nicht (`FlowSound.speechAvailable`); 2.11 prüfte nach dem Countdown. `guide` aus Anleitung und Body-Scan. „Zum Einschlafen“ nur bei fester Dauer (RN-24 „Nicht bei ∞ offen“; 2.11 ließ es bei ∞ zu und ließ dort nur den End-Gong weg). Mit `breathBeforeMinutes` > 0 und `before` (`ExerciseIds.BREATH_BEFORE`, die Resonanz-Atmung, jetzt auch von 2.11 gelesen) entsteht `[Breath(N min, Abschluss-Gong nach Ton-Modus), Silence(Wahl)]`: ein Lauf, ein Eintrag „Resonanz-Atmung“ mit der Stille daran, beim Übergang nach Regel 6 nur ein Gong. Die Atemübung nimmt wie 2.11 nur die Minuten, nicht ihre gespeicherte Anpassung. Alle Pläne der Fabrik für die Stille tragen `STILLNESS`.
- **Stand der Stille `silenceInfoOf(state)`** in `Position.kt`: Zeit seit Beginn, Rest (null bei ∞), Zeit bis zum nächsten Intervall-Gong nach derselben Regel wie der Kern (nie auf dem Ende, bei „Zum Einschlafen“ nie in den letzten 2 min, in der Pause steht er), Anleitung, gesagte und geplante Sätze (beim Body-Scan nur die Stellen des Körpers ohne den Ausklang: „Body-Scan · 7 von 15“), „Zum Einschlafen“ und ob ein End-Gong kommt. Dafür trägt `EngineState.Active` neu `spoken` (gesagte Sätze der laufenden Stille, 0 beim Atmen).
- **Stimme verfügbar:** `PhaseVoice.availability` (installierte Stimme oder Sprachausgabe des Geräts, beobachtbar) und `PhaseVoice.checkSpeech()`; `EngineAudioAdapter`/`EngineRuntime` reichen sie als `speechAvailable` (StateFlow) und `checkSpeech()` weiter. Nur lesend, kein gespeicherter Wert, keine Verbindung. Der Adapter spricht einen Satz der Stille (`EngineEvent.Speak`) nur, wenn eine Stimme da ist, und nimmt sonst auch keinen Fokus.
- **Noch nicht verdrahtet:** Der Raum baut „Lieber nur Stille“ weiter ohne „Vorher atmen“ und ohne Blick auf die Stimme; das übernimmt „Stille einrichten“ (P2).

### Abläufe von 2.11 entfernt (Phase 5, Paket P5-6, 2026-12-02)

Nur noch der Kern führt Sitzungen. Gelöscht sind `BreathSessionController` und `MeditationController` mit ihren Zuständen (`SessionUiState`, `MeditationUiState`, `SessionStatus`, `MeditationStatus`) und Audio-Ports, `SilenceAfterBreath` („Danach in die Stille“ ist ein Lauf des Kerns), `SessionAudioCoordinator` und `MeditationAudioCoordinator`. `ForegroundLink` liegt jetzt neben `PlaybackServiceLinks` (`PlaybackService.kt`). Geblieben sind `MeditationSpeechPlan` (Sprachplan der Stille), `GongPreview`, `PreviewCuePlayer` und die Erinnerung.

- **Service:** `PlaybackService` zeigt nur noch den Kern (Benachrichtigung nach RN-39, Pause/Weiter aus Benachrichtigung und Kopfhörer-Taste – „Beenden“ öffnet seit 2026-12-02 die App mit der Frage (`ACTION_ASK_STOP`), ein Stopp über die MediaSession pausiert nur –, Tipp auf den Tonverlust holt den Ton zurück); `PlaybackDependencies` kennt nur `sessionEngine`, `launchActivity` und `playbackResources`. Kanal `meditation`, `NOTIF_ID` 42, die Aktionen und `ACTION_OPEN_SESSION` sind unverändert; der Wakelock (nur CPU) hält im Countdown und im Lauf, nicht in der Pause, verlängert bis 12 h wie bisher. `PlaybackServiceLinks.canStartNow` ist entfallen (nur `SilenceAfterBreath` fragte es; der Kern startet aus der sichtbaren App). In `PlaybackResources` sind die Felder der alten Karte weg (`sessionNotificationTitle`, `meditationNotificationTitle`, `meditationNotificationRemaining`, `paused`, samt drei Texten in `:app`), `engineTexts` ist Pflicht.
- **Stimmen:** Wählen schreibt nur `med_neural_voice` (`SettingsRepository.setNeuralVoiceId`); der Kern folgt über `activeVoice`. Löschen (und Abbrechen eines Downloads) fragt die Wahl der Engine (`EngineRuntime.isActiveVoice`), gibt das Modell im Kern frei und löscht danach die Dateien auf dem Thread der Engine (`EngineRuntime.deleteVoice` → `PhaseVoice.deleteVoice` → `PiperSpeechGuide.releaseVoiceThen`), dann setzt es eine gewählte Stimme zurück. Die einzige geladene neuronale Stimme der App ist die des Kerns; bis 2.11 gab der Meditations-Ablauf beim Löschen nur sein eigenes Modell frei. Eine Wahl, die nicht mehr im Katalog steht, räumt `AppContainer` beim Start weg (`dropUnknownNeuralVoice`, wie bisher der Meditations-Ablauf).
- **Speicherdruck:** `AtemkraftApplication.onTrimMemory` gibt nur noch das Stimmenmodell des Kerns frei, und nur, wenn der Kern schon angelegt ist (`AppContainer.trimMemory`).
- **Tests:** `PlaybackFlowTest` ist gelöscht; Fall für Fall: Phasenfolge, Pause, Logbuch ab einer Minute mit vollständigen Runden, Fehlstart und Befinden → `SessionEngineTest` (`pause_…`, `ersetzen_…`, `befinden_…`, `atmenDannStille_…`); „Danach in die Stille“ mit gewählter Dauer, einem Gong, einem Eintrag und durchgehendem Halter → `SessionEngineTest` (`atmenDannStille_…`, `inDieStille_…`) und `SessionPlanFactoryTest` (`stilleNachDemAtmen_…`); Fehler im Ablauf → `fehler_ab60s_…`. Neu übernommen: Wim Hof mit offenem Halten und abgezogenem Kopfhörer und die offene Stille (∞) mit Intervall-Gong an der aktiven Zeit und Ende unter bzw. ab einer Minute (`SessionEngineTest`), der Bogen der Sprache Ankommen/Mitte/Ausklang (`MeditationSpeechPlanTest`, vorher `MeditationBodyScanPlanTest`; die Ruhe nach dem Weiter prüft `stille_intervallGong…`); „Letzte 7 Tage“ rollend deckt `LogHistoryModelTest` (heute Dienstag, ab Montag gezählt wäre die Gruppe leer). Nicht übertragen: die Übergabe zwischen zwei Abläufen samt `consumeHandover` (gibt es im Kern nicht mehr) und das Laden des Sprachmodells erst mit dem Start (liegt im Adapter: `AudioIntent.voiceLoaded`, Tabelle `audioIntent_alsTabelle`). Ob es am Gerät klingt (Fokus, Anruf, Kopfhörer, Sperrbildschirm, neuronale Stimme im Release), bleibt R-AUDIO in der Abnahme.

### Rückweg und Wiederaufnahme (UX-Paket 2, 2026-12-03)

Entscheidungen des Eigentümers vom 2026-12-02 („In die Stille“ aus Versehen, E-9). Ein Mechanismus im Kern für beide: Der Lauf
kann an einer Stelle wieder aufgesetzt werden – im Speicher für den Rückweg, aus der Datei nach einem Prozesstod.

- **Rückweg:** `toSilence(fallback, undoWindowMs)` und `again(undoWindowMs)` („Von vorne“ aus einem laufenden Lauf) bieten
  den Wechsel so lange zum Zurücknehmen an (`UndoOffer(kind, windowMs)` in `Active.undo` bzw. `Preparing.undo`; Frist
  `UNDO_WINDOW_MS` 10 s, mit Bedienhilfe die empfohlene Zeit des Systems, höchstens `UNDO_WINDOW_MAX_MS` 60 s, monotone Uhr
  ab dem Wechsel, auch in der Pause). `undo()` setzt nach „In die Stille“ das Atmen an derselben Stelle fort (Phase, Restzeit,
  Pause wie vorher; die Sekunden der Stille zählen nicht, Plan ohne die Stille) und nach „Von vorne“ den alten Lauf – ohne Gong,
  ohne Wechselton (`PhaseStarted.fresh = false`). Den Abschluss-Gong, der beim Wechsel schon klang, nimmt es nicht zurück.
- **Logbuch beim Rückweg:** Der Eintrag des Atmens (Regel 3, ab einer Minute) bzw. was der alte Lauf schriebe, wird erst nach
  der Frist geschrieben – oder sofort, wenn vorher etwas anderes geschieht (Stopp, Verwerfen, Ersetzen, Ende eines Segments,
  ein neuer Wechsel). So hat jeder Lauf genau einen Eintrag, auch nach einem Rückweg. Was zurückgehalten wird, steht im
  Zwischenstand (`ResumePoint.breathEntry`, `carried`); ein Prozesstod in der Frist verliert nichts.
- **Zwischenstand:** `Checkpoint(savedAtEpochMs, drafts, resume)`. `drafts` ist, was die Logbuch-Regel jetzt schriebe
  (`LogDraft.Append` bzw. `AddSilence`); `resume` ist der `ResumePoint` (ganzer Plan, Segment, Phase, aktive Zeit in Phase,
  Segment und Lauf, nicht Geloggtes, Stille, gesagte Sätze, Start, Id des Atem-Eintrags). Geschrieben beim Betreten jedes
  Segments (nach dem Countdown), beim Beginn einer Phase höchstens alle 10 s, bei Pause, Weiter, „Danach in die Stille“,
  „In die Stille“, Rückweg und alle 30 s aktiver Zeit; gelöscht beim Ende, Verwerfen und Ersetzen.
- **Wiederaufnahme (E-9):** `recover()` einmal je Prozess, ausgelöst vom `AblaufViewModel` beim Entstehen, in der Reihe der
  Zwischenstände. Ist ein `resume` da, passt er zu seinem Plan (`ResumePoint.valid`), ist er höchstens `RESUME_MAX_AGE_MS`
  (12 h) alt und lief in diesem Prozess noch nichts, setzt `resumeAt` den Lauf pausiert an die Stelle (`Active.interrupted`;
  Zurückgehaltenes wird jetzt geschrieben) → `Recovery.OFFERED`. Der Dienst beginnt erst mit `resume()` („Weiter“, App im
  Vordergrund; kein Start aus dem Hintergrund). Sonst – älter, anderes Format, unpassend, schon etwas gestartet – werden die
  `drafts` nachgetragen und der Zwischenstand gelöscht → `Recovery.LOGGED`. Die 12 h zählen ab dem letzten Laufen; ein
  pausiert angebotener Lauf verlängert sie nicht.
- **Datei:** `FileCheckpointPort` in `playback/engine/adapter` bildet den Stand auf `CheckpointFileData` in `:core:data` ab
  (`SessionCheckpointFile.kt`, `kotlinx.serialization` wie die Sicherung, Enums als Namen, Format 1) und schreibt
  `no_backup/session_resume.json` atomar (Datei daneben, dann umbenannt). Eine Datei in einem anderen Format liefert nur die
  `drafts`. Nicht in der Sicherung und nicht im Backup (SECURITY Daten-Inventar, PRIVACY).
- **Tests:** `SessionEngineTest.rueckweg_…` (In die Stille → zurück an dieselbe Stelle ohne Gong und ohne Wechselton, Frist
  verstrichen → Eintrag kommt, „Von vorne“ → zurück pausiert; genau ein Eintrag je Lauf); `ZwischenstandTest` über die echte
  Datei (pausiert an derselben Stelle, „Weiter“ startet erst dann den Dienst, Stille hängt sich an den Eintrag; 13 h alt →
  nachgetragen, nichts angeboten; offene Phasen überstehen die Datei); `RaumNavigationTest` (Zeile „Zurück zum Atmen“,
  Prozesstod öffnet das Vollbild pausiert).
