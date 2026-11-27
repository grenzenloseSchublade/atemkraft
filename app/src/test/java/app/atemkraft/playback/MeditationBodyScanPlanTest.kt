package app.atemkraft.playback

import app.atemkraft.data.MeditationCues
import app.atemkraft.domain.MeditationMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Body-Scan und „Zum Einschlafen“ (Seitenkonzept 2026-11-26): Die Sätze wandern in ihrer
 * Reihenfolge von den Füßen zum Kopf und verteilen sich über die Dauer; reicht die Zeit nicht,
 * wird gleichmäßig ausgedünnt, Füße und Kopf bleiben. „Zum Einschlafen“ lässt die letzten Minuten still.
 */
class MeditationBodyScanPlanTest {
    @Test
    fun bodyScanSpreadsOverTheDurationInOrderAndSleepEndsQuiet() {
        val total = 15 * 60_000L
        val full = planMeditationSpeech(MeditationMode.TIMED, total, Random(1), bodyScan = true).toList()
        val scan = full.filter { it.text in MeditationCues.bodyScan }
        // Alle Sätze, in Reihenfolge, gleichmäßig bis vor den Ausklang, mit Mindestabstand.
        assertEquals(MeditationCues.bodyScan, scan.map { it.text })
        assertTrue(scan.zipWithNext().all { (a, b) -> b.atMs - a.atMs >= MIN_SPACING_MS })
        assertTrue(scan.last().atMs >= total / 2)
        assertEquals(MeditationCues.closing, full.last().text)

        // 3 min: ausgedünnt, Füße zuerst, Kopf zuletzt, Reihenfolge bleibt.
        val short = planMeditationSpeech(MeditationMode.TIMED, 3 * 60_000L, Random(1), bodyScan = true)
            .map { it.text }.filter { it in MeditationCues.bodyScan }.toList()
        assertTrue(short.size in 2 until MeditationCues.bodyScan.size)
        assertEquals(MeditationCues.bodyScan.first(), short.first())
        assertEquals(MeditationCues.bodyScan.last(), short.last())
        assertEquals(short.sortedBy { MeditationCues.bodyScan.indexOf(it) }, short)

        // Zum Einschlafen: kein Ausklang, die letzten zwei Minuten still – mit und ohne Body-Scan.
        for (scanOn in listOf(true, false)) {
            val sleep = planMeditationSpeech(MeditationMode.TIMED, total, Random(1), bodyScan = scanOn, sleepEnding = true).toList()
            assertTrue(sleep.none { it.text == MeditationCues.closing })
            assertTrue(sleep.all { it.atMs <= total - SLEEP_QUIET_MS })
        }
    }
}
