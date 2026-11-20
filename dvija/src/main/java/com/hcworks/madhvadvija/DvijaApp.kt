package com.hcworks.madhvadvija

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.reminders.ReminderChannel

/** One process-wide container, shared by the activity, the ViewModels and the reminder worker. */
class DvijaApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(ReminderChannel.ID, getString(R.string.reminder_channel_name), NotificationManager.IMPORTANCE_DEFAULT),
        )
    }
}
