package com.hcworks.madhvadvija.data

import android.content.Context
import com.hcworks.madhvadvija.domain.Paddhatis
import com.hcworks.madhvadvija.domain.SandhyaGuide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** The bundled Sandhyavandana guides, read once and kept in memory. */
class SandhyaGuideRepository(private val context: Context) {

    private val lock = Mutex()
    private val cache = mutableMapOf<String, SandhyaGuide>()

    /** The guide for [paddhatiId], or null when that paddhati has none installed. */
    suspend fun guideFor(paddhatiId: String?): SandhyaGuide? {
        if (paddhatiId == null || !Paddhatis.hasSandhyaGuide(paddhatiId)) return null
        return lock.withLock {
            cache[paddhatiId] ?: withContext(Dispatchers.IO) {
                val json = context.assets.open("sandhya/$paddhatiId.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
                SandhyaGuideReader.read(json)
            }.also { cache[paddhatiId] = it }
        }
    }
}
