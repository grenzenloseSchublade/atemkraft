package app.atemkraft.ui.theme.v3

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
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

    /** Das Alte geht beim Überblenden schneller, als das Neue kommt ([StageFade]); nur über [stage] und [stageOut]. */
    private val StageFadeOut = 250

    /**
     * „Bewegung reduzieren“: statt zu gleiten oder zu wachsen nur kurz überblenden (nie ein harter Schnitt); nur über [enter] und
     * [exit] mit `reduced`.
     */
    private val Reduced = 150

    /** Kurve „hinein“ (verlangsamend, wie M3 emphasized decelerate): Was kommt, gleitet aus und setzt sich. */
    val EaseEnter: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /** Kurve „hinaus“ (beschleunigend, wie M3 emphasized accelerate): Was geht, löst sich zügig. */
    val EaseExit: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    /** Atemfigur: vom Atmen in die Stille und zurück (legt sich hin, richtet sich auf). */
    val FormSettle = 1_200

    /**
     * Ziel-Schein der Atemfigur (Eigentümer 2026-12-05): So lange blendet beim Phasenwechsel der Schein des alten Ziels aus und der
     * des neuen ein (stetig je Bild aus dem Anker, wie das Licht der Umkehr); bei kurzen Phasen höchstens ihre erste Hälfte.
     */
    val AimFade = 550

    // Zeitwerte der Atemfigur an einer Stelle (Zielgerade 3.0, P0): Wer die Übergänge abstimmt, findet sie hier statt privat in
    // `BreathForm`. Die Zeiten der Ankündigung (`ANNOUNCE_MS`, `ANNOUNCE_FADE_MS`, `BRIEF_PHASE_MS`) bleiben im reinen Kotlin der
    // Domain (`PhaseAnchor.kt`); die Wertetabelle in docs/spec/v3-ablauf.md nennt alle zusammen.

    /** Halten: Das Glimmen geht in dieser Zeit einmal auf und ab (bis 2026-12-03 2,4 s); ruhig, kein Puls-Gefühl. */
    val HoldGlow = 4_000

    /** Glutkugel: langsames Schimmern, ein Auf und Ab in dieser Zeit (2.x: etwa 8 s, Yoga-Tempo). */
    val Shimmer = 8_000

    /** Glut-Welle: Der Schein folgt dem Füllstand mit dieser Zeitkonstante (Tiefpass), träger als der Bogen (Regel 10). */
    val ArcHaloLag = 450

    /** Glut-Welle: Längere Lücken zwischen zwei Bildern (Pause, Hintergrund) holt der träge Schein nicht nach, er steht dort weiter. */
    val ArcLagGap = 1_000

    /** Glut-Welle: So lange vor dem Wechsel zieht der Vorschein an (Regel 9, Prüfstand, ab Werk aus). */
    val ArcPreLead = 200

    /** Glut-Welle: Erst ein Ausatmen ab dieser Dauer setzt beim Landen nach (das Nachsetzen im letzten Fünftel dauert ≥ 400 ms). */
    val ArcSettleMin = 2_000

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
     * Ein Zustand blendet in den nächsten (`AnimatedContent`): das Neue in [StageFade] mit [EaseEnter], das Alte schneller in
     * [StageFadeOut] mit [EaseExit]; die Höhe folgt weich (ohne Beschnitt, damit nichts angeschnitten aussieht).
     */
    fun stage(reduced: Boolean): ContentTransform = ContentTransform(
        targetContentEnter = fadeIn(enter(reduced, StageFade)),
        initialContentExit = fadeOut(exit(reduced, StageFadeOut)),
        sizeTransform = SizeTransform(clip = false) { _, _ -> enter(reduced, StageFade) },
    )

    /** Eine Zeile kommt im Lauf dazu (`AnimatedVisibility`, „Wo bin ich?“, „Stimme lädt“): blendet in [StageFade] ein. */
    fun stageIn(reduced: Boolean): EnterTransition = fadeIn(enter(reduced, StageFade))

    /** Eine Zeile geht: blendet in [StageFadeOut] aus. */
    fun stageOut(reduced: Boolean): ExitTransition = fadeOut(exit(reduced, StageFadeOut))
}
