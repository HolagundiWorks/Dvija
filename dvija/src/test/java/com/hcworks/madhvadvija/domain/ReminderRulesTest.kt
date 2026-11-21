package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderRulesTest {

    @Test
    fun noReminderAtNight_evenIfSandhyaIsPending() {
        assertNull(ReminderRules.dueFor(23, setOf(RitualPeriod.RATRI, RitualPeriod.PRATAH)))
        assertNull(ReminderRules.dueFor(2, setOf(RitualPeriod.PRATAH)))
    }

    @Test
    fun reminderNamesTheCurrentPeriod_whenItIsPending() {
        assertEquals(RitualPeriod.PRATAH, ReminderRules.dueFor(6, setOf(RitualPeriod.PRATAH, RitualPeriod.SAYAM)))
        assertEquals(RitualPeriod.SAYAM, ReminderRules.dueFor(18, setOf(RitualPeriod.SAYAM)))
    }

    @Test
    fun noReminder_whenTheCurrentPeriodIsDoneOrExcused() {
        assertNull(ReminderRules.dueFor(13, setOf(RitualPeriod.PRATAH, RitualPeriod.SAYAM)))
    }
}
