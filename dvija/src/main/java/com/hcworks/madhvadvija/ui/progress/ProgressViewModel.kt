package com.hcworks.madhvadvija.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.data.DailyActivityEntity
import com.hcworks.madhvadvija.data.PracticeDatabase
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.DateKeys
import com.hcworks.madhvadvija.domain.ProgressRules
import com.hcworks.madhvadvija.domain.RitualPeriod
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** One day on the Progress screen. [periods] has no entry for a period that has no row. */
data class ProgressDay(
    val date: String,
    val dayState: ActivityState,
    val periods: Map<RitualPeriod, ActivityState>,
)

data class ProgressState(
    val loaded: Boolean = false,
    val sandhyaEnabled: Boolean = false,
    val today: String = "",
    val days: List<ProgressDay> = emptyList(),
    val completedDays: Int = 0,
)

/**
 * The last [ProgressRules.WINDOW_DAYS] days of Sandhyavandana, newest first. Past periods can be corrected here.
 * Each correction goes through PracticeRepository, so it is recorded as an audit session.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProgressViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(ProgressState())
    val state: StateFlow<ProgressState> = _state.asStateFlow()

    private var today: String = ""

    init {
        viewModelScope.launch {
            // Follows the clock: a new local day refreshes the rows (closing past days) and shifts the window.
            DateKeys.minuteTicks()
                .map { DateKeys.of(it) }
                .distinctUntilChanged()
                .flatMapLatest { day ->
                    flow {
                        today = day
                        container.profiles.refreshDay(day)
                        val tracked = container.profiles.enabledActivityIds()
                        val start = container.profiles.routineStartDate { DateKeys.of(it) }
                        val from = DashboardLogic.shiftDate(day, -(ProgressRules.WINDOW_DAYS - 1))
                        emitAll(
                            container.database.dailyActivities()
                                .observeRange(PracticeDatabase.PROFILE_ID, from, day)
                                .map { rows -> build(rows, from, tracked, start) },
                        )
                    }
                }
                .collect { _state.value = it }
        }
    }

    private fun build(
        rows: List<DailyActivityEntity>,
        from: String,
        tracked: Set<String>,
        start: String?,
    ): ProgressState {
        val sandhyaOn = SANDHYA in tracked
        val byDate = rows.filter { it.activityDefinitionId == SANDHYA }.groupBy { it.localDate }
        val days = (0 until ProgressRules.WINDOW_DAYS).map { DashboardLogic.shiftDate(today, -it) }
            .filter { it >= from }
            .map { date ->
                val periods = byDate[date].orEmpty()
                    .associate { RitualPeriod.valueOf(it.period) to ActivityState.valueOf(it.state) }
                val dayState = if (sandhyaOn) {
                    DashboardLogic.sandhyaDayState(date, today, start, periods)
                } else {
                    ActivityState.NOT_APPLICABLE
                }
                ProgressDay(date, dayState, periods)
            }
        return ProgressState(
            loaded = true,
            sandhyaEnabled = sandhyaOn,
            today = today,
            days = days,
            completedDays = days.count { it.dayState == ActivityState.COMPLETED },
        )
    }

    /** Marks a period done, or undoes it. Refused for days and periods that cannot be changed. */
    fun togglePeriod(date: String, period: RitualPeriod) {
        val state = _state.value.days.firstOrNull { it.date == date }?.periods?.get(period)
        if (!ProgressRules.isEditable(date, today, state)) return
        viewModelScope.launch {
            container.practice.toggle(date, SANDHYA, period, System.currentTimeMillis(), today)
        }
    }

    /** Excuses a period, or removes the excuse. A completed period is never excused over. */
    fun setExcused(date: String, period: RitualPeriod, excused: Boolean) {
        val state = _state.value.days.firstOrNull { it.date == date }?.periods?.get(period)
        if (!ProgressRules.isEditable(date, today, state)) return
        if (excused && !ProgressRules.canExcuse(state)) return
        viewModelScope.launch {
            container.practice.setExcused(date, SANDHYA, period, excused, System.currentTimeMillis(), today)
        }
    }

    private companion object {
        const val SANDHYA = "sandhya"
    }
}
