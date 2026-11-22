package com.hcworks.madhvadvija.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.data.DailyActivityEntity
import com.hcworks.madhvadvija.data.PanchangaSource
import com.hcworks.madhvadvija.data.PracticeDatabase
import com.hcworks.madhvadvija.domain.ActivityCatalogue
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.DateKeys
import com.hcworks.madhvadvija.domain.PanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaEstimate
import com.hcworks.madhvadvija.domain.RitualPeriod
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withContext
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
data class WeekDay(val date: String, val state: ActivityState, val periods: Map<RitualPeriod, ActivityState>)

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
    val bestStreak: Int = 0,
    val gayatriGoal: Long? = null,
    val namaGoal: Long? = null,
    val todayItems: List<TodayItem> = emptyList(),
    val nextItem: TodayItem? = null,
    val trackedIds: Set<String> = emptySet(),
    /** Today's Panchanga, or null when the source has not answered for the day (see [panchangaChecked]). */
    val panchanga: PanchangaDay? = null,
    /** True once the Panchanga fetch for the current day has finished, whether or not it found anything. */
    val panchangaChecked: Boolean = false,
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
                        // History back to the routine start feeds the best streak; the week is the last seven days.
                        val from = minOf(DashboardLogic.shiftDate(today, -6), start ?: today)
                        val goals = container.database.profiles()
                        val gayatriGoal = goals.profileActivity(PracticeDatabase.PROFILE_ID, "japa_gayatri")?.goal
                        val namaGoal = goals.profileActivity(PracticeDatabase.PROFILE_ID, "japa_nama")?.goal
                        emitAll(
                            container.database.dailyActivities()
                                .observeRange(PracticeDatabase.PROFILE_ID, from, today)
                                .map { rows ->
                                    build(rows, today, ashrama, period, tracked, start, gayatriGoal, namaGoal)
                                },
                        )
                    }
                }
                .collect { _state.value = it.copy(panchanga = _state.value.panchanga, panchangaChecked = _state.value.panchangaChecked) }
        }
        // The Panchanga is fetched once per local day and again when the chosen mutt changes, apart from the practice
        // data, so a slow or missing connection never holds the dashboard back. If the page fails, the local estimate
        // is shown and labelled; there is no retry until the next day or the next change of mutt.
        viewModelScope.launch {
            combine(
                DateKeys.minuteTicks().map { DateKeys.of(it) }.distinctUntilChanged(),
                container.panchangaPrefs.flow,
            ) { today, mutt -> today to mutt }
                .distinctUntilChanged()
                .collect { (today, mutt) ->
                    val day = withContext(Dispatchers.IO) { PanchangaSource.fetch(today, mutt) ?: PanchangaEstimate.forDate(today) }
                    _state.value = _state.value.copy(panchanga = day, panchangaChecked = true)
                }
        }
    }

    private fun build(
        rows: List<DailyActivityEntity>,
        today: String,
        ashrama: Ashrama?,
        period: RitualPeriod,
        tracked: Set<String>,
        start: String?,
        gayatriGoal: Long?,
        namaGoal: Long?,
    ): DashboardState {
        val sandhyaOn = "sandhya" in tracked
        val byDate = rows.groupBy { it.localDate }
        fun periodStates(date: String): Map<RitualPeriod, ActivityState> =
            byDate[date].orEmpty()
                .filter { it.activityDefinitionId == "sandhya" }
                .associate { RitualPeriod.valueOf(it.period) to ActivityState.valueOf(it.state) }

        fun stateOf(date: String): ActivityState =
            if (sandhyaOn) DashboardLogic.sandhyaDayState(date, today, start, periodStates(date)) else ActivityState.NOT_APPLICABLE
        val history = DashboardLogic.datesBetween(start ?: today, today).map { it to stateOf(it) }

        val weekFrom = DashboardLogic.shiftDate(today, -6)
        val days = (0..6).map { DashboardLogic.shiftDate(weekFrom, it) }
        val week = days.map { date ->
            val recorded = periodStates(date)
            val state = stateOf(date)
            val periods = DashboardLogic.SANDHYA_PERIODS.associateWith { period ->
                if (sandhyaOn) {
                    DashboardLogic.periodDisplayState(date, today, start, recorded[period])
                } else {
                    ActivityState.NOT_APPLICABLE
                }
            }
            WeekDay(date, state, periods)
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
            streak = DashboardLogic.streak(history.reversed(), today),
            bestStreak = DashboardLogic.longestStreak(history, today),
            gayatriGoal = gayatriGoal,
            namaGoal = namaGoal,
            todayItems = items,
            nextItem = remaining.firstOrNull(),
            trackedIds = tracked,
        )
    }
}
