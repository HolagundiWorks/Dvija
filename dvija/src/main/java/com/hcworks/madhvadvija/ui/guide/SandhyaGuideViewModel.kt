package com.hcworks.madhvadvija.ui.guide

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.data.PracticeDatabase
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.RitualPeriod
import com.hcworks.madhvadvija.domain.SandhyaGuide
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class SandhyaGuideState(
    val loaded: Boolean = false,
    /** The guide for the user's paddhati, or null when the paddhati has none (or none is selected). */
    val guide: SandhyaGuide? = null,
    val failed: Boolean = false,
    val period: RitualPeriod = RitualPeriod.PRATAH,
)

/**
 * The Sandhyavandana guide for the paddhati chosen in Settings. Procedural mantras appear only for a paddhati with an
 * installed guide (spec section 5); otherwise the screen explains how to choose one.
 */
class SandhyaGuideViewModel(
    private val container: AppContainer,
    hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
) : ViewModel() {

    private val _state = MutableStateFlow(SandhyaGuideState(period = initialPeriod(hour)))
    val state: StateFlow<SandhyaGuideState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            container.database.profiles().observeProfile(PracticeDatabase.PROFILE_ID)
                .map { it?.paddhatiId }
                .distinctUntilChanged()
                .collect { paddhatiId ->
                    val result = runCatching { container.sandhyaGuides.guideFor(paddhatiId) }
                    _state.value = _state.value.copy(
                        loaded = true,
                        guide = result.getOrNull(),
                        failed = result.isFailure,
                    )
                }
        }
    }

    fun showPeriod(period: RitualPeriod) {
        _state.value = _state.value.copy(period = period)
    }

    private companion object {
        /** Opens on the Sandhya of the current hour; at night, on Pratah. */
        fun initialPeriod(hour: Int): RitualPeriod =
            DashboardLogic.periodFor(hour).takeIf { it in DashboardLogic.SANDHYA_PERIODS } ?: RitualPeriod.PRATAH
    }
}
