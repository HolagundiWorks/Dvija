package com.hcworks.madhvadvija.ui.resources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.domain.CalculatedPanchangaDay
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.DateKeys
import com.hcworks.madhvadvija.domain.PanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaDisplay
import com.hcworks.madhvadvija.domain.PanchangaPlace
import com.hcworks.madhvadvija.domain.PanchangaPlaces
import com.hcworks.madhvadvija.domain.PanchangaYear
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class PanchangaUiState(
    val loaded: Boolean = false,
    val failed: Boolean = false,
    /** The shown local date, "yyyy-MM-dd", and the same date for display. */
    val date: String = "",
    val dateLabel: String = "",
    /** The Sringeri panchanga row for [date], or null outside the bundled year. */
    val day: PanchangaDay? = null,
    val publisher: String = "",
    val samvatsara: String = "",
    val firstDate: String = "",
    val lastDate: String = "",
    /** With the Panchanga API configured, any date can be shown; otherwise only the bundled year. */
    val unbounded: Boolean = false,
    val calculated: CalculatedUiState = CalculatedUiState(),
) {
    val hasPrevious: Boolean get() = loaded && !failed && (unbounded || date > firstDate)
    val hasNext: Boolean get() = loaded && !failed && (unbounded || date < lastDate)
}

/** The calculated panchanga from the Panchanga API for the shown date and the place chosen in Settings. */
data class CalculatedUiState(
    val status: CalculatedStatus = CalculatedStatus.OFF,
    val place: PanchangaPlace = PanchangaPlaces.DEFAULT,
    val day: CalculatedPanchangaDay? = null,
)

enum class CalculatedStatus {
    /** No Panchanga API address in this build. */
    OFF,
    LOADING,
    FAILED,
    LOADED,
}

private val KANNADA: Locale = Locale.forLanguageTag("kn-IN")

/**
 * One day at a time, starting with today, shown in Kannada: the Sringeri panchanga (bundled) and, when the Panchanga
 * API is configured, the calculated panchanga for the chosen place, labelled separately.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ResourcesViewModel(
    private val container: AppContainer,
    private val today: () -> String = DateKeys::today,
) : ViewModel() {

    private val _state = MutableStateFlow(PanchangaUiState())
    val state: StateFlow<PanchangaUiState> = _state.asStateFlow()

    private var year: PanchangaYear? = null
    private val shownDate = MutableStateFlow(today())
    private val retries = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            runCatching { container.panchanga.year() }
                .onSuccess { year = it; show(shownDate.value) }
                .onFailure { _state.value = PanchangaUiState(loaded = true, failed = true, date = shownDate.value, dateLabel = label(shownDate.value)) }
        }
        viewModelScope.launch {
            combine(shownDate, container.panchangaSettings.place, retries) { date, place, _ -> date to place }
                .collectLatest { (date, place) -> loadCalculated(date, place) }
        }
    }

    fun previousDay() { if (_state.value.hasPrevious) show(DashboardLogic.shiftDate(_state.value.date, -1)) }

    fun nextDay() { if (_state.value.hasNext) show(DashboardLogic.shiftDate(_state.value.date, 1)) }

    fun showToday() = show(today())

    /** Tries the Panchanga API again for the shown date. */
    fun retryCalculated() { retries.value += 1 }

    private suspend fun loadCalculated(date: String, place: PanchangaPlace) {
        val repository = container.calculatedPanchanga
        if (!repository.isConfigured) {
            update { it.copy(calculated = CalculatedUiState(CalculatedStatus.OFF, place)) }
            return
        }
        update { it.copy(calculated = CalculatedUiState(CalculatedStatus.LOADING, place)) }
        val result = runCatching { repository.day(date, place) }
        update {
            it.copy(
                calculated = result.fold(
                    onSuccess = { day -> CalculatedUiState(CalculatedStatus.LOADED, place, day) },
                    onFailure = { CalculatedUiState(CalculatedStatus.FAILED, place) },
                ),
            )
        }
    }

    private fun update(change: (PanchangaUiState) -> PanchangaUiState) {
        _state.value = change(_state.value)
    }

    private fun show(date: String) {
        shownDate.value = date
        val y = year ?: return
        update {
            it.copy(
                loaded = true,
                date = date,
                dateLabel = label(date),
                day = PanchangaDisplay.dayFor(y, date),
                publisher = y.publisherKn ?: y.publisher,
                samvatsara = y.samvatsaraKn ?: y.samvatsara,
                firstDate = y.days.firstOrNull()?.date.orEmpty(),
                lastDate = y.days.lastOrNull()?.date.orEmpty(),
                unbounded = container.calculatedPanchanga.isConfigured,
            )
        }
    }

    private fun label(date: String): String {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date) ?: return date
        // The panchanga is shown in Kannada, so the date uses Kannada weekday and month names.
        return SimpleDateFormat("EEEE, d MMMM yyyy", KANNADA).format(parsed)
    }
}
