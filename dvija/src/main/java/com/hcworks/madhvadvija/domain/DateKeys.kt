package com.hcworks.madhvadvija.domain

import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Local date keys ("yyyy-MM-dd") in the device zone (spec section 11). Instants stay in epoch millis. */
object DateKeys {
    fun of(epochMillis: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
    }

    fun today(): String = of(System.currentTimeMillis())

    /**
     * The current time, once now and then every [intervalMillis]. Screens map it to a day key and use
     * distinctUntilChanged, so they re-query only when the local day changes (midnight refresh).
     */
    fun minuteTicks(intervalMillis: Long = 60_000L): Flow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(intervalMillis)
        }
    }
}
