package com.hcworks.madhvadvija.data

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Reads the static Panchanga API published in the Panchanga API Engine repository
 * (github.com/HolagundiWorks/Panchanga-API-Engine, folder `data`): monthly files of calculated days per place, the
 * festival labels, and the institution publications (the Sringeri year). No server is involved; the files are read
 * directly from the repository. The base URL comes from the build (`BuildConfig.PANCHANGA_API_BASE_URL`); an empty one
 * turns online data off. Only the month and the chosen place are visible in a request; nothing about the user or
 * their records.
 */
class PanchangaApiClient(baseUrl: String) {

    private val base = baseUrl.trim().trimEnd('/')

    val isConfigured: Boolean get() = base.isNotEmpty()

    /** The monthly file for [placeId] and [month] ("yyyy-MM"), or null when the repository has none. Blocking. */
    fun month(placeId: String, month: String): String? = get("/v1/panchanga/$placeId/$month.json")

    /** The festival labels (`v1/festivals.json`), or null when the repository has none. Blocking. */
    fun festivals(): String? = get("/v1/festivals.json")

    /**
     * The published panchanga file for [publicationId] (for example "sringeri_2026_27"), in the format of the bundled
     * asset (`v1/publications/{id}.json`), or null when the repository has none. Blocking. Throws when unreachable; the
     * caller then falls back to a saved or bundled copy.
     */
    fun publicationSource(publicationId: String): String? =
        get("/v1/publications/${URLEncoder.encode(publicationId, "UTF-8")}.json")

    /** The response body, or null for 404 (no such file). Other failures throw. */
    private fun get(path: String): String? {
        check(isConfigured) { "No Panchanga API address in this build" }
        val connection = URL(base + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            connection.setRequestProperty("Accept", "application/json")
            return when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                HttpURLConnection.HTTP_NOT_FOUND -> null
                else -> throw IOException("Panchanga API answered HTTP $code")
            }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 15_000
    }
}
