package app.atemkraft.playback

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobParameters
import android.app.job.JobService
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.atemkraft.data.ReminderSettings
import app.atemkraft.domain.supervisedScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

/** Was der [ReminderJobService] von der App braucht; die Application liefert es (wie [PlaybackDependencies]). */
interface ReminderDependencies {
    val reminderSettings: Flow<ReminderSettings>
    val launchActivity: Class<out Activity>

    /** Feste Aktion, mit der ein Tipp auf die Erinnerung die zuletzt geübte Übung öffnet (wie der Shortcut). */
    val openLastAction: String

    /** Texte und Symbol der Erinnerung aus der App. */
    val playbackResources: PlaybackResources

    /**
     * Läuft gerade eine Übung oder Stille? Dann bleibt die Erinnerung still (RN-34 „Während du atmest, kommt sie nicht.“);
     * die nächste wird trotzdem geplant. Vorgabe false: So verhält sich die App ohne die Vorschau v3 wie bisher.
     */
    fun sessionRunning(): Boolean = false
}

/**
 * Führt die geplante Erinnerung aus ([ReminderScheduler]): liest die Einstellung, zeigt – wenn es
 * noch die Zeit dafür ist ([reminderDue]) – eine schlichte Benachrichtigung „Zeit für ein paar
 * Atemzüge?“ auf eigenem Kanal – nicht, solange eine Übung läuft ([ReminderDependencies.sessionRunning]) –
 * und plant die nächste. Tippen öffnet die zuletzt geübte Übung; kein Zähler, keine Serie, kein Übungsname (auch auf dem Sperrbildschirm, SEC-PRIV-03). Ohne Erlaubnis für
 * Benachrichtigungen bleibt sie aus, geplant wird trotzdem weiter. Nicht exportiert: Nur der
 * JobScheduler des Systems bindet ihn (`BIND_JOB_SERVICE`).
 */
class ReminderJobService : JobService() {

    private val scope = supervisedScope(Dispatchers.Default)

    private val dependencies get() = application as ReminderDependencies
    private val res get() = dependencies.playbackResources

    override fun onStartJob(params: JobParameters): Boolean {
        scope.launch {
            try {
                val settings = dependencies.reminderSettings.first()
                val now = ZonedDateTime.now()
                if (reminderDue(settings, now) && !dependencies.sessionRunning()) notifyReminder()
                ReminderScheduler(this@ReminderJobService).plan(settings, now)
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean = true

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun notifyReminder() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(res.reminderChannel), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = getString(res.reminderChannelDescription)
                setShowBadge(false)
            },
        )
        // Tippen öffnet die zuletzt geübte Übung wie der Shortcut „Zuletzt geübt“ (Eigentümer 2026-11-25):
        // dieselbe feste Aktion ohne Daten (SEC-PLAT-02); was „zuletzt“ war, liest die App beim Öffnen
        // selbst, ohne Logbuch bleibt sie auf der Startseite. Eine frische Aufgabe wie beim Shortcut.
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(dependencies.openLastAction)
                .setClass(this, dependencies.launchActivity)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(res.breathIcon)
            .setContentTitle(getString(res.reminderTitle))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
        try {
            NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Erlaubnis zwischen Prüfung und Anzeige entzogen: dann eben keine Erinnerung.
        }
    }

    private companion object {
        const val CHANNEL_ID = "reminder"
        const val NOTIFICATION_ID = 2_901
    }
}
