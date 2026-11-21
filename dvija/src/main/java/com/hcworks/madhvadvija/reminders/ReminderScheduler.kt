package com.hcworks.madhvadvija.reminders

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.hcworks.madhvadvija.DvijaApp
import com.hcworks.madhvadvija.MainActivity
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.data.PracticeDatabase
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.DateKeys
import com.hcworks.madhvadvija.domain.ReminderRules
import com.hcworks.madhvadvija.domain.RitualPeriod
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderChannel {
    const val ID = "sandhya_reminders"
}

/**
 * Reminders (spec sections 2 and 16): deferrable WorkManager work, checked about every six hours while on.
 * Off by default. Notifications are optional: a denied permission is handled quietly, and no notification is sent.
 * The check is not tied to exact times; it names a period only while that period is current and still pending.
 */
class ReminderScheduler(private val context: Context) {

    fun apply(enabled: Boolean) {
        val work = WorkManager.getInstance(context)
        if (enabled) {
            work.enqueueUniquePeriodicWork(
                NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<ReminderWorker>(6, TimeUnit.HOURS).build(),
            )
        } else {
            work.cancelUniqueWork(NAME)
        }
    }

    companion object {
        const val NAME = "sandhya_reminder"
    }
}

/** Notification permission is requested only on the user's action, so it is checked here, not assumed. */
/** Android 13 (API 33) and later ask for notification permission at runtime. */
fun needsNotificationPermission(): Boolean = Build.VERSION.SDK_INT >= 33

fun notificationsAllowed(context: Context): Boolean =
    Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

class ReminderWorker(private val appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): androidx.work.ListenableWorker.Result {
        val container = (appContext.applicationContext as DvijaApp).container
        val profile = container.database.profiles().profile(PracticeDatabase.PROFILE_ID) ?: return androidx.work.ListenableWorker.Result.success()
        if (profile.onboardingCompletedAt == null) return androidx.work.ListenableWorker.Result.success()
        val reminderOn = container.database.profiles().profileActivity(PracticeDatabase.PROFILE_ID, "sandhya")?.reminderConfig != null
        if (!reminderOn) return androidx.work.ListenableWorker.Result.success()

        val today = DateKeys.today()
        val pendingPeriods = container.database.dailyActivities()
            .rowsForDay(PracticeDatabase.PROFILE_ID, today)
            .filter { it.activityDefinitionId == "sandhya" && it.state == ActivityState.PENDING.name }
            .map { RitualPeriod.valueOf(it.period) }
            .toSet()
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val due = ReminderRules.dueFor(hour, pendingPeriods)
        if (due != null && notificationsAllowed(appContext)) {
            notify(due)
        }
        return androidx.work.ListenableWorker.Result.success()
    }

    private fun notify(period: RitualPeriod) {
        val open = PendingIntent.getActivity(
            appContext,
            0,
            Intent(appContext, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(appContext, ReminderChannel.ID)
            .setSmallIcon(R.drawable.ic_stat_madhva_dvija)
            .setContentTitle(appContext.getString(R.string.reminder_title))
            .setContentText(appContext.getString(R.string.reminder_body, appContext.getString(periodRes(period))))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        appContext.getSystemService(NotificationManager::class.java).notify(1001, notification)
    }

    private fun periodRes(period: RitualPeriod): Int = when (period) {
        RitualPeriod.PRATAH -> R.string.period_pratah
        RitualPeriod.MADHYAHNA -> R.string.period_madhyahna
        RitualPeriod.SAYAM -> R.string.period_sayam
        RitualPeriod.RATRI -> R.string.period_ratri
        RitualPeriod.ANYTIME -> R.string.period_anytime
    }
}
