package com.hcworks.madhvadvija.data

import android.content.Context
import com.hcworks.madhvadvija.domain.PanchangaYear
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** The bundled Sringeri panchanga. Read once from the app's assets, off the main thread, then kept in memory. */
class PanchangaRepository(private val context: Context) {

    private val lock = Mutex()
    private var cached: PanchangaYear? = null

    suspend fun year(): PanchangaYear = lock.withLock {
        cached ?: withContext(Dispatchers.IO) {
            val json = context.assets.open(ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
            PanchangaReader.read(json)
        }.also { cached = it }
    }

    companion object {
        const val ASSET = "panchanga/sringeri_panchanga_2026_27.json"
    }
}
