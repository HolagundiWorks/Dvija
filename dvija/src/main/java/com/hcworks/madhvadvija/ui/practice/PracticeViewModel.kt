package com.hcworks.madhvadvija.ui.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.data.DailyActivityEntity
import com.hcworks.madhvadvija.data.PracticeDatabase
import com.hcworks.madhvadvija.data.SessionTotal
import com.hcworks.madhvadvija.domain.ActivityCatalogue
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.DateKeys
import com.hcworks.madhvadvija.domain.RitualPeriod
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

/** One row of today's practice, with its count total and optional personal goal. */
data class PracticeRow(
    val rowId: Long,
    val activityId: String,
    val period: RitualPeriod,
    val state: ActivityState,
    val total: Long,
    val goal: Long?,
    /** Minutes logged on this row today (Svadhyaya and Stotra). */
    val minutes: Long = 0L,
)

data class PracticeState(
    val today: String = "",
    val loaded: Boolean = false,
    val rows: List<PracticeRow> = emptyList(),
    val tracked: Set<String> = emptySet(),
    /** Lifetime count per japa practice (Gayatri and Nama separately), for the milestones. */
    val lifetime: Map<String, Long> = emptyMap(),
) {
    /** Lifetime count for one japa practice; zero before the first count. */
    fun lifetimeOf(activityId: String): Long = lifetime[activityId] ?: 0L
}

/** Today's practice for the Nityanushthana and Pathana screens. Changes go through PracticeRepository. */
/** The two japa practices, counted separately. */
private val JAPA_IDS = listOf("japa_gayatri", "japa_nama")

@OptIn(ExperimentalCoroutinesApi::class)
class PracticeViewModel(
    private val container: AppContainer,
    private val nowMillis: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private val _state = MutableStateFlow(PracticeState())
    val state: StateFlow<PracticeState> = _state.asStateFlow()

    private var today: String = ""

    init {
        viewModelScope.launch {
            // Follows the clock: at local midnight the screen moves to the new day (refreshDay closes the old one).
            DateKeys.minuteTicks()
                .map { DateKeys.of(it) }
                .distinctUntilChanged()
                .flatMapLatest { day ->
                    flow {
                        today = day
                        container.profiles.refreshDay(day)
                        val tracked = container.profiles.enabledActivityIds()
                        val profileId = PracticeDatabase.PROFILE_ID
                        val sessions = container.database.sessions()
                        // Both japa goals, observed live, so a goal set in Settings shows here at once.
                        val goals = container.database.profiles().observeProfileActivities(profileId).map { activities ->
                            JAPA_IDS.associateWith { id -> activities.firstOrNull { it.activityDefinitionId == id }?.goal }
                        }
                        val lifetime = combine(
                            sessions.observeLifetimeCount(profileId, "japa_gayatri"),
                            sessions.observeLifetimeCount(profileId, "japa_nama"),
                        ) { gayatri, nama -> mapOf("japa_gayatri" to gayatri, "japa_nama" to nama) }
                        emitAll(
                            combine(
                                container.practice.observeDay(day),
                                container.practice.observeTotals(),
                                container.practice.observeDurationTotals(),
                                goals,
                                lifetime,
                            ) { rows, totals, minutes, goalMap, lifetimeMap ->
                                build(rows, totals, minutes, tracked, goalMap).copy(lifetime = lifetimeMap)
                            },
                        )
                    }
                }
                .collect { _state.value = it }
        }
    }

    private fun build(
        rows: List<DailyActivityEntity>,
        totals: List<SessionTotal>,
        durations: List<SessionTotal>,
        tracked: Set<String>,
        goals: Map<String, Long?>,
    ): PracticeState {
        val totalByRow = totals.associate { it.dailyActivityId to (it.total ?: 0L) }
        val minutesByRow = durations.associate { it.dailyActivityId to ((it.total ?: 0L) / 60L) }
        val mapped = rows.map { row ->
            PracticeRow(
                rowId = row.id,
                activityId = row.activityDefinitionId,
                period = RitualPeriod.valueOf(row.period),
                state = ActivityState.valueOf(row.state),
                total = totalByRow[row.id] ?: 0L,
                goal = goals[row.activityDefinitionId],
                minutes = minutesByRow[row.id] ?: 0L,
            )
        }.sortedWith(
            compareBy(
                { r: PracticeRow -> ActivityCatalogue.all.indexOfFirst { spec -> spec.id == r.activityId } },
                { r: PracticeRow -> r.period.ordinal },
            ),
        )
        return PracticeState(today = today, loaded = true, rows = mapped, tracked = tracked)
    }

    /** Toggling is allowed for today only. */
    fun toggle(activityId: String, period: RitualPeriod) {
        viewModelScope.launch { container.practice.toggle(today, activityId, period, nowMillis(), today) }
    }

    fun logCount(activityId: String, amount: Long) {
        viewModelScope.launch { container.practice.logCount(today, activityId, amount, nowMillis()) }
    }

    fun logMinutes(activityId: String, minutes: Long) {
        viewModelScope.launch { container.practice.logDuration(today, activityId, minutes, nowMillis()) }
    }
}
