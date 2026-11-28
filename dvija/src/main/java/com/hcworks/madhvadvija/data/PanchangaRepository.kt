package com.hcworks.madhvadvija.data

import android.content.Context
import com.hcworks.madhvadvija.domain.PanchangaYear
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * The published Sringeri panchanga. Loaded once, off the main thread, then kept in memory.
 *
 * When the build has a Panchanga API address, the year is fetched from the API
 * (`/v1/publications/sringeri_2026_27/source`), so corrections reach the app without a new release. The last good
 * download is saved in the app's files for offline use. Without the API, or when it fails, the saved or bundled copy is
 * used ([PanchangaYearSource]). Only the publication id is sent.
 */
class PanchangaRepository(private val context: Context, private val client: PanchangaApiClient) {

    private val lock = Mutex()
    private var cached: PanchangaYear? = null

    /** Where the loaded year came from; null until [year] has run. */
    var origin: PanchangaYearSource.Origin? = null
        private set

    suspend fun year(): PanchangaYear = lock.withLock {
        cached ?: withContext(Dispatchers.IO) { load() }.also { cached = it }
    }

    private fun load(): PanchangaYear {
        val bundled = context.assets.open(ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val downloaded = if (client.isConfigured) runCatching { client.publicationSource(PUBLICATION_ID) }.getOrNull() else null
        val savedFile = File(context.filesDir, SAVED_FILE)
        val saved = runCatching { savedFile.takeIf { it.isFile }?.readText(Charsets.UTF_8) }.getOrNull()
        val choice = PanchangaYearSource.choose(downloaded, saved, bundled)
        if (choice.origin == PanchangaYearSource.Origin.API && choice.json != saved) save(savedFile, choice.json)
        origin = choice.origin
        return choice.year
    }

    /** Writes through a temporary file, so a failed write never leaves a broken saved copy. */
    private fun save(target: File, json: String) {
        runCatching {
            target.parentFile?.mkdirs()
            val temp = File(target.parentFile, target.name + ".tmp")
            temp.writeText(json, Charsets.UTF_8)
            if (!temp.renameTo(target)) temp.delete()
        }
    }

    companion object {
        const val ASSET = "panchanga/sringeri_panchanga_2026_27.json"
        const val PUBLICATION_ID = "sringeri_2026_27"
        private const val SAVED_FILE = "panchanga/sringeri_panchanga_2026_27.json"
    }
}
