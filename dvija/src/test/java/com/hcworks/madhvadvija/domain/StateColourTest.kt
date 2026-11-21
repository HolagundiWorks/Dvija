package com.hcworks.madhvadvija.domain

import androidx.compose.ui.graphics.Color
import com.hcworks.madhvadvija.designsystem.CarbonAlert
import com.hcworks.madhvadvija.ui.components.stateTint
import org.junit.Assert.assertEquals
import org.junit.Test

/** Icon colours per state (owner decision, 22 Nov 2026). Missed, skipped and not-done states are neutral grey. */
class StateColourTest {

    private val grey = Color(0xFF8D8D8D)

    @Test
    fun completed_isGreen() {
        assertEquals(CarbonAlert.SuccessSolid, stateTint(ActivityState.COMPLETED, grey))
    }

    @Test
    fun pending_isYellow() {
        assertEquals(CarbonAlert.WarningSolid, stateTint(ActivityState.PENDING, grey))
    }

    @Test
    fun excused_isAmber() {
        assertEquals(CarbonAlert.WarningIcon, stateTint(ActivityState.EXCUSED, grey))
    }

    @Test
    fun notDone_isGrey() {
        listOf(
            ActivityState.MISSED,
            ActivityState.SKIPPED,
            ActivityState.NOT_APPLICABLE,
            ActivityState.NOT_DUE,
        ).forEach { state -> assertEquals(state.name, grey, stateTint(state, grey)) }
        assertEquals(grey, stateTint(null, grey))
    }
}
