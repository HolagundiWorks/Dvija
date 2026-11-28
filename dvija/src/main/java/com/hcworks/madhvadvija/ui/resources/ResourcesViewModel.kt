package com.hcworks.madhvadvija.ui.resources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.DateKeys
import com.hcworks.madhvadvija.domain.PanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaDisplay
import com.hcworks.madhvadvija.domain.PanchangaYear
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PanchangaUiState(
    val loaded: Boolean = false,
    val failed: Boolean = false,
    /** The shown local date, "yyyy-MM-dd", and the same date for display. */
    val date: String = "",
    val dateLabel: String = "",
    /** The panchanga row for [date], or null outside the bundled year. */
    val day: PanchangaDay? = null,
    val publisher: String = "",
    val samvatsara: String = "",
    val firstDate: String = "",
    val lastDate: String = "",
) {
    val hasPrevious: Boolean get() = loaded && !failed && date > firstDate
    val hasNext: Boolean get() = loaded && !failed && date < lastDate
}

private val KANNADA: Locale = Locale.forLanguageTag("kn-IN")

/** One day of the bundled Sringeri panchanga at a time, starting with today. Shown in Kannada. */
class ResourcesViewModel(
    private val container: AppContainer,
    private val today: () -> String = DateKeys::today,
) : ViewModel() {

    private val _state = MutableStateFlow(PanchangaUiState())
    val state: StateFlow<PanchangaUiState> = _state.asStateFlow()

    private var year: PanchangaYear? = null

    init {
        viewModelScope.launch {
            runCatching { container.panchanga.year() }
                .onSuccess { year = it; show(today()) }
                .onFailure { _state.value = PanchangaUiState(loaded = true, failed = true) }
        }
    }

    fun previousDay() { if (_state.value.hasPrevious) show(DashboardLogic.shiftDate(_state.value.date, -1)) }

    fun nextDay() { if (_state.value.hasNext) show(DashboardLogic.shiftDate(_state.value.date, 1)) }

    fun showToday() = show(today())

    private fun show(date: String) {
        val y = year ?: return
        _state.value = PanchangaUiState(
            loaded = true,
            date = date,
            dateLabel = label(date),
            day = PanchangaDisplay.dayFor(y, date),
            publisher = y.publisherKn ?: y.publisher,
            samvatsara = y.samvatsaraKn ?: y.samvatsara,
            firstDate = y.days.firstOrNull()?.date.orEmpty(),
            lastDate = y.days.lastOrNull()?.date.orEmpty(),
        )
    }

    private fun label(date: String): String {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date) ?: return date
        // The panchanga is shown in Kannada, so the date uses Kannada weekday and month names.
        return SimpleDateFormat("EEEE, d MMMM yyyy", KANNADA).format(parsed)
    }
}
