package app.atemkraft.ui.theme

import android.animation.ValueAnimator
import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.IntSize

/**
 * Laufen System-Animationen (Animator-Skala > 0)? Einmal je Komposition gelesen. Sind sie aus,
 * steht alles still, was sich von selbst bewegt (MOTION-02): Laufschrift, Vorschau der Atemkurve,
 * vāyu-Bild, Tap-Flash; der Punkt der Rhythmuskurve fehlt dann ganz.
 */
@Composable
fun rememberAnimationsEnabled(): Boolean = remember { ValueAnimator.areAnimatorsEnabled() }

/**
 * Zentrale Bewegungs-Tokens (MOTION-04): Dauern in ms und die wenigen Animations-Specs, die mehr
 * als eine Stelle teilen (Aufklappen, Aufdecken, Schimmer).
 */
object Motion {
    /** Push-Ziele (Detail, Einstellungen, …): Hinein-/Hinausgleiten samt Blende. */
    val NavPush = 300

    /** Tab-Wechsel: nur dezentes Überblenden, kein Gleiten. */
    val NavTab = 180

    /**
     * Ruhe-Ansicht der Atem-Session: Bedienelemente blenden sanft aus und ein (`HideableSlot`).
     * Bewusst langsamer als neue UI-Bewegung (MOTION-04): Das Ausblenden soll nicht auffallen.
     */
    val CalmFade = 500

    /**
     * Nachklang am Ende einer Atemübung (Eigentümer 2026-11-25): so lange atmet der Kreis still aus
     * und erlischt, bevor „Spür kurz nach …“ kommt. Bewusst lang – ein Ausklang, keine UI-Bewegung
     * im Sinn von MOTION-04.
     */
    val Afterglow = 18_000L

    /** Nachklang bei Animator-Skala 0: Der Kreis steht still, nur eine kurze Ruhe. */
    val AfterglowStill = 5_000L

    /** Knöpfe der Session-Steuerung erscheinen nach der Vorbereitung (`SessionControlBar`). */
    val ControlFade = 300

    /** Tap-Flash: Halt in voller Deckkraft, bevor das Symbol ausblendet. */
    val TapFlashHold = 220L

    /** Tap-Flash: Dauer eines Ausblend-Schritts ([TapFlashFadeSteps] Schritte, zusammen ≈ 0,5 s). */
    val TapFlashFadeStep = 34L

    /** Tap-Flash: Anzahl der Ausblend-Schritte. */
    val TapFlashFadeSteps = 16

    /**
     * Tap-Flash bei abgeschalteten Animationen (Animator-Skala 0): so lange steht das Symbol
     * still, dann verschwindet es ohne Übergang (MOTION-02).
     */
    val TapFlashStatic = 500L

    /**
     * Trefferstatus der Befindens-Suche (`SearchStatus`): so lange muss die Zahl stehen, bevor sie
     * erscheint und angesagt wird – beim Tippen spräche die Live-Region sonst je Buchstabe (A11Y-04).
     */
    val SearchStatusSettle = 600L

    /**
     * Auto-Speichern im Muster-Editor (MUSTER-14): so lange muss ein bestehendes Muster unverändert
     * stehen, bevor es geschrieben wird – ein Zug an der Kurve rastet je Sekunde, geschrieben wird
     * einmal danach, nicht je Raste. Kurz genug, dass der Stand „· gespeichert“ fast sofort folgt;
     * Verlassen, Hintergrund und Start schreiben ohnehin sofort.
     */
    val AutoSaveSettle = 800L

    /** vāyu-Bild: Strömungslinien rücken in dieser Zeit um zwei Strich-Abstände weiter (ruhig). */
    val VayuFlow = 2400

    /** vāyu-Bild: Linien der gewählten Strömung fließen schneller. */
    val VayuFlowSelected = 1100

    /** vāyu-Bild: ein Pulsieren der gewählten Fläche, hin und zurück. */
    val VayuPulse = 2600

    /** Figur „Ein Atemzug“ im Tab Lernen: ein ganzer Atemzug (5 s ein, 5 s aus, Resonanz-Atmung). */
    val LearnBreath = 10_000

    /**
     * Auf- und Zuklappen: Höhe bzw. Breite von Expandern und Abschnitten
     * (`animateContentSize`) und von aufgedeckten Teilen (`expand…`/`shrink…`). Die Default-Spring
     * von Compose (weich, ohne Bounce), hier nur benannt, damit alle Stellen denselben Wert tragen.
     */
    val Disclosure: FiniteAnimationSpec<IntSize> = spring(stiffness = Spring.StiffnessMediumLow, visibilityThreshold = IntSize.VisibilityThreshold)

    /**
     * Einrasten der Tab-Leiste in der Tiefe nach dem Wischen, Antippen des Griffs oder einem
     * Seitenwechsel (`TabBarState.settle`): die Steifigkeit des M3-Defaults (700) ohne Nachschwingen
     * (Dämpfung 1) – gut 250 ms für die Leiste (MOTION-04), und sie übernimmt das Tempo des Fingers.
     */
    val TabBar: FiniteAnimationSpec<Float> = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 700f)

    /** Ein- und Ausblenden eines aufgedeckten Teils (`fadeIn`/`fadeOut` zu [Disclosure]): Default-Spring von Compose. */
    val Reveal: FiniteAnimationSpec<Float> = spring(stiffness = Spring.StiffnessMediumLow)

    /**
     * Schimmer des Scheins hinter dem Atemkreis (`BreathingCircle`): 8 s hin, 8 s zurück, sanft
     * an den Enden – Yoga-Tempo, kein Puls-Gefühl; der Schein bleibt bei Alpha ≤ 0,16. Bewusst
     * langsamer als neue UI-Bewegung (MOTION-04); bei Animator-Skala 0 steht er still (MOTION-02).
     */
    val AmbientShimmer: DurationBasedAnimationSpec<Float> = tween(durationMillis = 8000, easing = EaseInOutSine)
}
