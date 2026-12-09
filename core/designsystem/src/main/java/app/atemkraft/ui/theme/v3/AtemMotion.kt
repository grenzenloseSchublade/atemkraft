package app.atemkraft.ui.theme.v3

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

/**
 * Bewegungs-Tokens des Designsystems „Atemraum“ (MOTION-04): Dauern in ms und die zwei Kurven. Jede Bewegung kommt von
 * hier, Dauer **und** Kurve (UX-Prüfung 2026-12-02, Befund 3: zwischen weichen Atemzügen wirkten harte Schnitte wie
 * Stolperer). Was kommt, setzt sich mit [EaseEnter]; was geht, löst sich mit [EaseExit] und geht schneller, als es kam.
 * „Bewegung reduzieren“ (Systemeinstellung, `rememberReduceMotion`) hält jede Figur an; Übergänge blenden dann nur kurz
 * über ([Reduced]) statt zu gleiten. Licht ist keine Bewegung: Helligkeit und dunkler Schleier behalten ihre Dauer ([light]).
 */
object AtemMotion {
    /** Schicht und Seitenwechsel: Hineingleiten (und die Seite darunter, die mitzieht). */
    val NavPush = 300

    /** Zurück: Die Seite gleitet hinaus, die darunter kommt zurück – kürzer als hinein. */
    val NavPop = 250

    /**
     * Ein Zustand der Sitzung blendet in den nächsten (Countdown → Atmen → Stille → Pause → Nachklang → Nachspüren); auch
     * Zeilen, die im Lauf kommen und gehen („Wo bin ich?“, Tonverlust, „Stimme lädt“, Rückweg). Die Atemfigur blendet nie mit.
     */
    val StageFade = 400

    /**
     * Das Alte geht beim Überblenden etwas schneller, als das Neue kommt ([StageFade]); nur über [stage], [stageOut] und [fade]. Bis
     * 2026-12-07 250 ms mit [EaseExit]: Das Alte hielt 125 ms fast voll und riss dann ab (Zielgerade 3.0, A11, E7).
     */
    private val StageFadeOut = 300

    /**
     * Beim Überblenden eines Zustands ([stage]) beginnt das Neue so viel später als das Alte zu gehen: Das Alte ist dann schon ein
     * Viertel blasser, und zwei Zustände stehen nie gleich stark übereinander (Zielgerade 3.0, W10).
     */
    private val StageFadeDelay = 100

    /**
     * „Bewegung reduzieren“: statt zu gleiten oder zu wachsen nur kurz überblenden (nie ein harter Schnitt); nur über [enter] und
     * [exit] mit `reduced`.
     */
    private val Reduced = 150

    /** Kurve „hinein“ (verlangsamend, wie M3 emphasized decelerate): Was kommt, gleitet aus und setzt sich. */
    val EaseEnter: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /** Kurve „hinaus“ (beschleunigend, wie M3 emphasized accelerate): Was geht, löst sich zügig. */
    val EaseExit: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    /**
     * Kurve für Deckkraft (Zielgerade 3.0, A9–A11): symmetrisch und weich an beiden Enden (Kosinus, „ease in out sine“). [EaseEnter]
     * und [EaseExit] sind für Bewegung gemacht – als Deckkraft stand das Neue nach 40 ms schon zu 62 % da („Plopp“), das Alte riss
     * ab. Kommen und Gehen wirken mit derselben Kurve am ruhigsten; Licht der Figur ([FormFade]) und Zustände ([stage], [fade]).
     */
    val EaseEven: Easing = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)

    /** Atemfigur: vom Atmen in die Stille und zurück (legt sich hin, richtet sich auf). */
    val FormSettle = 1_200

    /**
     * Ziel-Schein der Atemfigur (Eigentümer 2026-12-05): So lange blendet beim Phasenwechsel der Schein des alten Ziels aus und der
     * des neuen ein (stetig je Bild aus dem Anker, wie das Licht der Umkehr); bei kurzen Phasen höchstens ihre erste Hälfte. Seit
     * 2026-12-07 nur noch „wie bisher“ im Prüfstand und die Höchstdauer des Wanderns beim Nachatmen; ab Werk [AimIn] und [AimOut].
     */
    val AimFade = 550

    /**
     * Ziel-Schein ein (Zielgerade 3.0, W1, E4): So lange blendet das neue Ziel ein, gleichmäßig fürs Auge (Kosinus²), bei kurzen Phasen
     * höchstens ihre erste Hälfte. Mit 550 ms lief das Licht dem Körper voraus: Die Figur hatte sich in der Zeit nur 2–3 % bewegt (A1).
     */
    val AimIn = 1_200

    /**
     * Ziel-Schein aus (W2): So lange verblasst das alte Ziel, nicht mehr an das Einblenden gekoppelt und etwas länger als dieses (1 −
     * smootherstep); bei kurzen Phasen höchstens ihre erste Hälfte, im Nachklang ganz.
     */
    val AimOut = 1_500

    /**
     * Ziel-Schein aus beim Wechsel „nacheinander“ (nur Prüfstand, Review 2026-12-08): so lange, dass der größte Lichtsprung am Ziel
     * „voll“ der Glut-Welle gerechnet unter 1,5 je 100 ms bleibt (mit [AimOut] 2,0).
     */
    val AimOutLong = 2_200

    /** Ziel-Wechsel „mit dem Atem“ (nur Prüfstand): ein und aus in 30 % der Phase, mindestens so lange … */
    val AimBreathMin = 800

    /** … und höchstens so lange ([AimBreathMin]). */
    val AimBreathMax = 2_000

    /**
     * Festes Halten (Zielgerade 3.0, §2b, V1): So lange (höchstens ein Fünftel des Haltens) steigt das Licht der Ankunft in das
     * Verglimmen, das danach bis zum Ende des Haltens auskühlt.
     */
    val HoldRise = 700

    /**
     * Halten-Bewegung (Eigentümer 2026-12-09, `HoldMove`): Die Figur lehnt sich im letzten Teil eines festen Haltens (30 %) in die
     * Folgephase, höchstens so lange – über länger verteilt wären 3 % des Hubs eine allmähliche Änderung, die niemand bemerkt.
     */
    val HoldLeanMax = 2_000

    /** „Sammeln + Lehnen“ (nur Prüfstand): So lange (höchstens ein Fünftel des Haltens) zieht sich das Licht vor dem Lehnen zusammen. */
    val HoldGather = 1_000

    /**
     * Abbruch (Zielgerade 3.0, §2b-4, W7; Review 2026-12-08): So lange klingt das Licht einer Lage aus, die abbricht – das Glimmen des
     * offenen Haltens nach dem Tipp (es pulsiert dabei weiter) und Rand, Ziel-Scheine und Halten der Phase, in der jemand beendet
     * (1 − smootherstep). Vorher rissen sie in einem Bild ab.
     */
    val Release = 900

    // Zeitwerte der Atemfigur an einer Stelle (Zielgerade 3.0, P0): Wer die Übergänge abstimmt, findet sie hier statt privat in
    // `BreathForm`. Die Zeiten der Ankündigung (`ANNOUNCE_MS`, `ANNOUNCE_FADE_MS`, `BRIEF_PHASE_MS`) bleiben im reinen Kotlin der
    // Domain (`PhaseAnchor.kt`); die Wertetabelle in docs/spec/v3-ablauf.md nennt alle zusammen.

    /** Halten: Das Glimmen geht in dieser Zeit einmal auf und ab (bis 2026-12-03 2,4 s); ruhig, kein Puls-Gefühl. */
    val HoldGlow = 4_000

    /** Glutkugel: langsames Schimmern, ein Auf und Ab in dieser Zeit (2.x: etwa 8 s, Yoga-Tempo). */
    val Shimmer = 8_000

    /**
     * Glut-Welle: Der Schein folgt dem Füllstand mit dieser Zeitkonstante (Tiefpass), träger als der Bogen (Regel 10). Bis 2026-12-07
     * 450 ms: Sein Gipfel lag 570 ms nach der Umkehr, er wurde noch heller, während Rand und Ziel schon verloschen (Zielgerade 3.0,
     * A3, E8); mit 300 ms geht er mit ihnen.
     */
    val ArcHaloLag = 300

    /** Glut-Welle: Längere Lücken zwischen zwei Bildern (Pause, Hintergrund) holt der träge Schein nicht nach, er steht dort weiter. */
    val ArcLagGap = 1_000

    /** Glut-Welle: So lange vor dem Wechsel zieht der Vorschein an (Regel 9, Prüfstand, ab Werk aus). */
    val ArcPreLead = 200

    /** Glut-Welle: Erst ein Ausatmen ab dieser Dauer setzt beim Landen nach (das Nachsetzen im letzten Fünftel dauert ≥ 400 ms). */
    val ArcSettleMin = 2_000

    /**
     * Seufzer: So lange setzt der Schwall des Nachatmens weich an (sein Tempo wächst von 0), statt mit voller Geschwindigkeit loszuschießen. Der
     * Ruck bleibt (Recherche Regel 7), nur ruckt nicht alles in einem Bild zugleich (Zielgerade 3.0, A5, W8).
     */
    val SurgeOnset = 70

    /**
     * Deckkraft der Atemfigur: Pause und Weiter, Countdown → Atmen blenden so lange über (mit [light] und [EaseEven]), statt in einem
     * Bild zu springen (Zielgerade 3.0, A9, A10, W9).
     */
    val FormFade = 500

    /** Ablauf: so lange ohne Berührung, bis Ruhe-Ansicht oder „Beim Atmen dunkel“ kommen (RN-19, sinne §7). */
    val FlowIdle = 5_000

    /** Ruhe-Ansicht: Kopf, Führung und Kacheln blenden langsam aus (wie `Motion.CalmFade` in 2.11). */
    val CalmFade = 500

    /**
     * „Beim Atmen dunkel“ (UX-Prüfung 2026-12-02, Befund 6): So lange sinken schwarzer Schleier und Fensterhelligkeit gemeinsam –
     * vorher wurde es schlagartig schwarz. Mit [EaseEnter]: rasch aus dem Hellen, langsam ins Dunkle, wo das Auge empfindlich ist.
     */
    val DarkFadeIn = 1_500

    /** Wecken aus dem Dunkel: Schleier und Helligkeit kommen zurück, zuerst nur bis zu einer gedämpften Stufe (mit [EaseExit]). */
    val DarkFadeOut = 500

    /** Atmen (G7): So lange steht der Hinweis der Phase („durch die Nase“), dann verblasst er; mit Bedienhilfe bleibt er. */
    val PhaseHint = 2_000

    /**
     * Atmen: Das große Wort und der Hinweis wechseln, indem das Alte im Neuen verblasst (Eigentümer 2026-12-05 zum Seufzer: „Das wirkt
     * abgehackt.“) – nie geschoben; so kommt auch die leise Ergänzung einer Teilphase („… und noch etwas nach“). Nur über [word].
     */
    private val WordFade = 350

    /** Nachklang: So lange atmet die Form nach dem Ende aus (RN-21, wie `Motion.Afterglow` in 2.11). */
    val Afterglow = 18_000

    /** Nachklang bei „Bewegung reduzieren“: Die Form steht so lange (wie `Motion.AfterglowStill`). */
    val AfterglowStill = 5_000

    /**
     * Suche: So lange muss die Eingabe stehen, bis die Trefferzahl sich ansagt (eine Ansage je
     * Zustandswechsel, nicht je Buchstabe; wie `Motion.SearchStatusSettle` in 2.11).
     */
    val SearchStatusSettle = 600

    /**
     * Antipp-Licht (Eigentümer 2026-12-09: „Buttons haben nicht designtechnisch ansprechende Touch-Umrahmung.“, Paket T): So lange
     * hellt die Fläche unter dem Finger warm auf, gleichmäßig ([EaseEven]); ein kurzer Tipp zeigt es ganz, bevor es ausklingt.
     */
    val TapIn = 150

    /** Antipp-Licht: So lange klingt es nach dem Loslassen aus, doppelt so lang, wie es kam. */
    val TapOut = 300

    /** Aufklapper: der Pfeil dreht sich (Tafel RN-16 „Phasen anpassen“, „Mehr dazu“). */
    val Disclosure = 200

    /**
     * Editor: So lange muss ein bestehendes Muster unverändert stehen, bis es sich selbst speichert (ein Zug an der
     * Kurve schreibt einmal, nicht je Raste; wie `Motion.AutoSaveSettle` in 2.11, MUSTER-14).
     */
    val AutoSaveSettle = 800L

    /** Hinein: [durationMs] mit [EaseEnter]; bei „Bewegung reduzieren“ ([reduced]) nur [Reduced] lang, ohne Kurve. */
    fun <T> enter(reduced: Boolean, durationMs: Int): FiniteAnimationSpec<T> = if (reduced) tween(Reduced) else tween(durationMs, easing = EaseEnter)

    /** Hinaus: [durationMs] mit [EaseExit]; bei „Bewegung reduzieren“ ([reduced]) nur [Reduced] lang, ohne Kurve. */
    fun <T> exit(reduced: Boolean, durationMs: Int): FiniteAnimationSpec<T> = if (reduced) tween(Reduced) else tween(durationMs, easing = EaseExit)

    /**
     * Licht statt Bewegung (Schleier und Fensterhelligkeit bei „Beim Atmen dunkel“, [DarkFadeIn], [DarkFadeOut]): immer die volle
     * [durationMs] – „Bewegung reduzieren“ ([reduced]) nimmt nur die Kurve ([easing], dann gleichmäßig). Ein kurzes Aufblenden wäre
     * im dunklen Zimmer genau das Blitzen, das die Dauer verhindert, und träfe gerade die, die Bewegung reduzieren.
     */
    fun <T> light(reduced: Boolean, durationMs: Int, easing: Easing): FiniteAnimationSpec<T> = tween(durationMs, easing = if (reduced) LinearEasing else easing)

    /**
     * Wortwechsel beim Atmen ([WordFade]): reine Überblendung, gleichmäßig, damit Altes und Neues zusammen nie dunkler werden. Licht
     * statt Bewegung: auch bei „Bewegung reduzieren“ in voller Dauer – ein kurzes Umschlagen wäre der harte Schnitt.
     */
    fun <T> word(): FiniteAnimationSpec<T> = tween(WordFade, easing = LinearEasing)

    /**
     * Antipp-Licht kommt ([TapIn], [EaseEven]); bei „Bewegung reduzieren“ ([reduced]) steht es sofort (MOTION-02: Tap-Licht
     * statisch) und klingt nur kurz aus ([tapOut]).
     */
    fun <T> tapIn(reduced: Boolean): FiniteAnimationSpec<T> = if (reduced) snap() else tween(TapIn, easing = EaseEven)

    /** Antipp-Licht geht ([TapOut], [EaseEven]); bei „Bewegung reduzieren“ ([reduced]) nur [Reduced] lang, gleichmäßig. */
    fun <T> tapOut(reduced: Boolean): FiniteAnimationSpec<T> = if (reduced) tween(Reduced) else tween(TapOut, easing = EaseEven)

    /**
     * Höhe, die nachgibt (eine offene Schicht, deren Inhalt mit einem Mal wächst oder schrumpft, Paket M): [durationMs] mit
     * [EaseEven] – symmetrisch, damit kein Bild mehr als wenige dp springt; bei „Bewegung reduzieren“ ([reduced]) nur [Reduced] lang.
     */
    fun <T> glide(reduced: Boolean, durationMs: Int): FiniteAnimationSpec<T> = if (reduced) tween(Reduced) else tween(durationMs, easing = EaseEven)

    /**
     * Deckkraft, die kommt oder geht ([EaseEven], symmetrisch): [durationMs] lang, nach [delayMs]; bei „Bewegung reduzieren“
     * ([reduced]) nur [Reduced] lang, ohne Kurve.
     */
    fun <T> fade(reduced: Boolean, durationMs: Int, delayMs: Int = 0): FiniteAnimationSpec<T> = if (reduced) tween(Reduced) else tween(durationMs, delayMs, EaseEven)

    /**
     * Ein Zustand der Sitzung blendet in den nächsten (`AnimatedContent`; nur die Sitzung nutzt ihn, Zielgerade 3.0, E7): das Alte geht
     * in [StageFadeOut], das Neue kommt [StageFadeDelay] später in [StageFade], beide mit derselben symmetrischen Kurve ([fade]); die
     * Höhe folgt weich (ohne Beschnitt, damit nichts angeschnitten aussieht). Bis 2026-12-07 mit [EaseEnter] und [EaseExit] – als
     * Deckkraft ein „Plopp“ (A11).
     */
    fun stage(reduced: Boolean): ContentTransform = ContentTransform(
        targetContentEnter = fadeIn(fade(reduced, StageFade, StageFadeDelay)),
        initialContentExit = fadeOut(fade(reduced, StageFadeOut)),
        sizeTransform = SizeTransform(clip = false) { _, _ -> enter(reduced, StageFade) },
    )

    /** Eine Zeile kommt im Lauf dazu (`AnimatedVisibility`, „Wo bin ich?“, „Stimme lädt“): blendet in [StageFade] ein ([fade]). */
    fun stageIn(reduced: Boolean): EnterTransition = fadeIn(fade(reduced, StageFade))

    /** Eine Zeile geht: blendet in [StageFadeOut] aus ([fade]). */
    fun stageOut(reduced: Boolean): ExitTransition = fadeOut(fade(reduced, StageFadeOut))
}
