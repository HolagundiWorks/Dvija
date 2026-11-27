package com.hcworks.madhvadvija.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.hcworks.madhvadvija.DvijaApp
import com.hcworks.madhvadvija.MainActivity
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.RitualPeriod
import com.hcworks.madhvadvija.ui.components.stateLabelRes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Base for the Sandhyavandana streak widgets. The widgets are plain RemoteViews (no extra library), so they draw on
 * launchers without Compose. Tapping any widget opens the app.
 */
abstract class StreakWidgetProvider : AppWidgetProvider() {

    protected abstract val layoutRes: Int

    /** [snapshot] is null when the data could not be read; the widget then says so instead of showing a number. */
    protected abstract fun bind(context: Context, views: RemoteViews, snapshot: StreakSnapshot?)

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        if (appWidgetIds.isEmpty()) return
        val pending = goAsync()
        val container = (context.applicationContext as DvijaApp).container
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val snapshot = try {
                    StreakSnapshotLoader.load(container, System.currentTimeMillis())
                } catch (e: Exception) {
                    null
                }
                appWidgetIds.forEach { id ->
                    val views = RemoteViews(context.packageName, layoutRes)
                    bind(context, views, snapshot)
                    views.setOnClickPendingIntent(R.id.widget_root, openApp(context))
                    manager.updateAppWidget(id, views)
                }
            } finally {
                pending.finish()
            }
        }
    }

    protected fun bindHeadline(context: Context, views: RemoteViews, snapshot: StreakSnapshot?) {
        val noValue = context.getString(R.string.widget_no_value)
        when {
            snapshot == null -> {
                views.setTextViewText(R.id.widget_streak_value, noValue)
                views.setTextViewText(R.id.widget_streak_caption, context.getString(R.string.widget_unavailable))
            }
            !snapshot.onboarded -> {
                views.setTextViewText(R.id.widget_streak_value, noValue)
                views.setTextViewText(R.id.widget_streak_caption, context.getString(R.string.widget_open_app))
            }
            !snapshot.sandhyaTracked -> {
                views.setTextViewText(R.id.widget_streak_value, noValue)
                views.setTextViewText(R.id.widget_streak_caption, context.getString(R.string.widget_not_tracked))
            }
            else -> {
                views.setTextViewText(R.id.widget_streak_value, snapshot.streak.toString())
                views.setTextViewText(R.id.widget_streak_caption, context.getString(R.string.widget_streak_caption))
            }
        }
    }

    private fun openApp(context: Context): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

/** Streak number only. Fits a small home-screen cell. */
class SandhyaStreakCompactWidget : StreakWidgetProvider() {
    override val layoutRes: Int = R.layout.widget_streak_compact

    override fun bind(context: Context, views: RemoteViews, snapshot: StreakSnapshot?) {
        bindHeadline(context, views, snapshot)
    }
}

/** Streak number plus today's three Sandhya sessions. */
class SandhyaStreakWideWidget : StreakWidgetProvider() {
    override val layoutRes: Int = R.layout.widget_streak_wide

    override fun bind(context: Context, views: RemoteViews, snapshot: StreakSnapshot?) {
        bindHeadline(context, views, snapshot)
        val periodViews = listOf(R.id.widget_period_1, R.id.widget_period_2, R.id.widget_period_3)
        val showPeriods = snapshot != null && snapshot.onboarded && snapshot.sandhyaTracked
        periodViews.forEachIndexed { index, viewId ->
            val text = if (showPeriods) {
                val (period, state) = snapshot!!.todayPeriods[index]
                context.getString(R.string.widget_period_status, context.getString(periodLabelRes(period)), context.getString(stateLabelRes(state)))
            } else {
                ""
            }
            views.setTextViewText(viewId, text)
        }
    }

    private fun periodLabelRes(period: RitualPeriod): Int = when (period) {
        RitualPeriod.PRATAH -> R.string.period_pratah
        RitualPeriod.MADHYAHNA -> R.string.period_madhyahna
        RitualPeriod.SAYAM -> R.string.period_sayam
        RitualPeriod.RATRI -> R.string.period_ratri
        RitualPeriod.ANYTIME -> R.string.period_anytime
    }
}

/** Refreshes every installed streak widget. Called whenever the app's records change. */
object SandhyaStreakWidgets {

    private val providers = listOf(SandhyaStreakCompactWidget::class.java, SandhyaStreakWideWidget::class.java)

    fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        providers.forEach { provider ->
            val ids = manager.getAppWidgetIds(ComponentName(context, provider))
            if (ids.isNotEmpty()) {
                context.sendBroadcast(
                    Intent(context, provider)
                        .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids),
                )
            }
        }
    }
}
