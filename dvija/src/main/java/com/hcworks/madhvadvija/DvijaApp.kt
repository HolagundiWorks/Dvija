package com.hcworks.madhvadvija

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.room.InvalidationTracker
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.reminders.ReminderChannel
import com.hcworks.madhvadvija.widget.SandhyaStreakWidgets

/** One process-wide container, shared by the activity, the ViewModels, the reminder worker and the widgets. */
class DvijaApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    /** Any write to these tables can change the streak, so the widgets are refreshed. */
    private val widgetObserver = object : InvalidationTracker.Observer(
        arrayOf("user_profile", "profile_revision", "profile_activity", "daily_activity", "practice_session"),
    ) {
        override fun onInvalidated(tables: Set<String>) {
            SandhyaStreakWidgets.refreshAll(this@DvijaApp)
        }
    }

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(ReminderChannel.ID, getString(R.string.reminder_channel_name), NotificationManager.IMPORTANCE_DEFAULT),
        )
        container.database.invalidationTracker.addObserver(widgetObserver)
    }
}
