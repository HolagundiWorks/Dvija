package com.hcworks.madhvadvija.domain

import java.util.Calendar
import java.util.Locale

/** Local date keys ("yyyy-MM-dd") in the device zone (spec section 11). Instants stay in epoch millis. */
object DateKeys {
    fun of(epochMillis: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
    }

    fun today(): String = of(System.currentTimeMillis())
}
