package com.hcworks.madhvadvija.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.data.DailyActivityEntity
import com.hcworks.madhvadvija.data.PracticeDatabase
import com.hcworks.madhvadvija.data.SandhyaStreak
import com.hcworks.madhvadvija.domain.ActivityCatalogue
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.DateKeys
import com.hcworks.madhvadvija.domain.RitualPeriod
import java.util.Calendar
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** One day in the weekly Sandhya overview. */
data class WeekDay(val date: String, val state: ActivityState)

/** One of today's activity rows, for the "remaining today" list. */
data class TodayItem(val activityId: String, val period: RitualPeriod, val state: ActivityState)

data class DashboardState(
    val loaded: Boolean = false,
    val today: String = "",
    val ashrama: Ashrama? = null,
    val currentPeriod: RitualPeriod = RitualPeriod.PRATAH,
    val sandhyaEnabled: Boolean = true,
    val sandhyaPeriods: Map<RitualPeriod, ActivityState> = emptyMap(),
    val week: List<WeekDay> = emptyList(),
    val streak: Int = 0,
    val todayItems: List<TodayItem> = emptyList(),
    val nextItem: TodayItem? = null,
    val trackedIds: Set<String> = emptySet(),
    /** The user's own daily goals (optional) and lifetime totals, for the japa cards. Gayatri and Nama are separate. */
    val gayatriGoal: Long? = null,
    val namaGoal: Long? = null,
    val gayatriTotal: Long = 0L,
    val namaTotal: Long = 0L,
)

/**
 * Dashboard state from Room (spec section 9). The screen follows the clock: when the local day changes it
 * refreshes today's rows (which also closes past days), and the period label follows the hour.
 * Nothing here is a religious judgement: states are only completion records.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            DateKeys.minuteTicks()
                .map { millis ->
                    val calendar = Calendar.getInstance().apply { timeInMillis = millis }
                    Pair(DateKeys.of(millis), DashboardLogic.periodFor(calendar.get(Calendar.HOUR_OF_DAY)))
                }
                .distinctUntilChanged()
                .flatMapLatest { (today, period) ->
                    flow {
                        container.profiles.refreshDay(today)
                        val profile = container.database.profiles().profile(PracticeDatabase.PROFILE_ID)
                        val ashrama = profile?.currentAshrama?.let { runCatching { Ashrama.valueOf(it) }.getOrNull() }
                        val tracked = container.profiles.enabledActivityIds()
                        val start = container.profiles.routineStartDate { DateKeys.of(it) }
                        val from = DashboardLogic.shiftDate(today, -6)
                        val dailyActivities = container.database.dailyActivities()
                        val sessions = container.database.sessions()
                        val profileId = PracticeDatabase.PROFILE_ID
                        emitAll(
                            combine(
                                dailyActivities.observeRange(profileId, from, today),
                                dailyActivities.observeSandhya(profileId),
                                container.database.profiles().observeProfileActivities(profileId),
                                sessions.observeLifetimeCount(profileId, "japa_gayatri"),
                                sessions.observeLifetimeCount(profileId, "japa_nama"),
                            ) { rows, history, activities, gayatriTotal, namaTotal ->
                                build(rows, history, today, from, ashrama, period, tracked, start).copy(
                                    gayatriGoal = activities.firstOrNull { it.activityDefinitionId == "japa_gayatri" }?.goal,
                                    namaGoal = activities.firstOrNull { it.activityDefinitionId == "japa_nama" }?.goal,
                                    gayatriTotal = gayatriTotal,
                                    namaTotal = namaTotal,
                                )
                            },
                        )
                    }
                }
                .collect { _state.value = it }
        }
    }

    private fun build(
        rows: List<DailyActivityEntity>,
        history: List<DailyActivityEntity>,
        today: String,
        from: String,
        ashrama: Ashrama?,
        period: RitualPeriod,
        tracked: Set<String>,
        start: String?,
    ): DashboardState {
        val sandhyaOn = "sandhya" in tracked
        val byDate = rows.groupBy { it.localDate }
        fun periodStates(date: String): Map<RitualPeriod, ActivityState> =
            byDate[date].orEmpty()
                .filter { it.activityDefinitionId == "sandhya" }
                .associate { RitualPeriod.valueOf(it.period) to ActivityState.valueOf(it.state) }

        val days = (0..6).map { DashboardLogic.shiftDate(from, it) }
        val week = days.map { date ->
            val state = if (sandhyaOn) {
                DashboardLogic.sandhyaDayState(date, today, start, periodStates(date))
            } else {
                ActivityState.NOT_APPLICABLE
            }
            WeekDay(date, state)
        }
        val todayRows = byDate[today].orEmpty()
        val items = todayRows
            .map { TodayItem(it.activityDefinitionId, RitualPeriod.valueOf(it.period), ActivityState.valueOf(it.state)) }
            .sortedWith(compareBy({ it.period.ordinal }, { ActivityCatalogue.all.indexOfFirst { spec -> spec.id == it.activityId } }))
        val remaining = items.filter { it.state != ActivityState.COMPLETED }

        return DashboardState(
            loaded = true,
            today = today,
            ashrama = ashrama,
            currentPeriod = period,
            sandhyaEnabled = sandhyaOn,
            sandhyaPeriods = periodStates(today),
            week = week,
            streak = if (sandhyaOn) SandhyaStreak.count(history, today, start) else 0,
            todayItems = items,
            nextItem = remaining.firstOrNull(),
            trackedIds = tracked,
        )
    }
}
