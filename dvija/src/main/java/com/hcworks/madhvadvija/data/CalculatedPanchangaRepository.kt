package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.CalculatedPanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaPlace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Calculated panchanga days from the Panchanga API, kept in memory per date and place for the app's lifetime. */
class CalculatedPanchangaRepository(private val client: PanchangaApiClient) {

    private val lock = Mutex()
    private val cache = mutableMapOf<Pair<String, String>, CalculatedPanchangaDay>()

    val isConfigured: Boolean get() = client.isConfigured

    suspend fun day(date: String, place: PanchangaPlace): CalculatedPanchangaDay {
        val key = date to place.id
        lock.withLock { cache[key] }?.let { return it }
        val day = withContext(Dispatchers.IO) { client.day(date, place) }
        lock.withLock { cache[key] = day }
        return day
    }
}
