package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.data.CalculatedPanchangaParser.Festival
import com.hcworks.madhvadvija.domain.CalculatedPanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaPlace
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Calculated panchanga days from the static Panchanga API, fetched a month at a time and kept in memory per place and
 * month for the app's lifetime. Festival labels are fetched once; if they cannot be read, days are shown without them.
 */
class CalculatedPanchangaRepository(
    private val client: PanchangaApiClient,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {

    private val lock = Mutex()
    private val months = mutableMapOf<Pair<String, String>, Map<String, CalculatedPanchangaDay>>()
    private var festivals: Map<String, Festival>? = null

    val isConfigured: Boolean get() = client.isConfigured

    suspend fun day(date: String, place: PanchangaPlace): CalculatedPanchangaDay = lock.withLock {
        val key = place.id to date.take(MONTH_LENGTH)
        val month = months[key] ?: withContext(io) {
            val json = client.month(place.id, key.second)
                ?: throw IOException("The Panchanga API has no data for ${key.second} at ${place.id}")
            CalculatedPanchangaParser.parseMonth(json, festivals())
        }.also { months[key] = it }
        month[date] ?: throw IOException("The Panchanga API has no record for $date")
    }

    /** Called under [lock] on the IO dispatcher. A failure is not cached, so the next month tries again. */
    private fun festivals(): Map<String, Festival> = festivals ?: runCatching {
        client.festivals()?.let(CalculatedPanchangaParser::parseFestivals).orEmpty()
    }.getOrNull()?.also { festivals = it }.orEmpty()

    private companion object {
        const val MONTH_LENGTH = 7
    }
}
