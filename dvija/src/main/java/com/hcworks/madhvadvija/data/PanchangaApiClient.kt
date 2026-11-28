package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.CalculatedPanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaPlace
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * HTTP client for the Panchanga API Engine (github.com/HolagundiWorks/Panchanga-API-Engine). The base URL comes from
 * the build (`BuildConfig.PANCHANGA_API_BASE_URL`); with none set, online calculation is off. Only the date and the
 * chosen place's coordinates are sent; nothing about the user or their records.
 */
class PanchangaApiClient(baseUrl: String) {

    private val base = baseUrl.trim().trimEnd('/')

    val isConfigured: Boolean get() = base.isNotEmpty()

    /** The calculated day for [date] ("yyyy-MM-dd") at [place], with the API's festival label when it has one. Blocking. */
    fun day(date: String, place: PanchangaPlace): CalculatedPanchangaDay {
        check(isConfigured) { "No Panchanga API address in this build" }
        val query = listOf(
            "day" to date,
            "latitude" to place.latitude.toString(),
            "longitude" to place.longitude.toString(),
            "timezone" to place.timezone,
            "ayanamsha" to AYANAMSHA,
        ).joinToString("&") { (key, value) -> "$key=${URLEncoder.encode(value, "UTF-8")}" }
        val day = get("/v1/panchanga?$query") ?: throw IOException("The Panchanga API has no record for $date")
        val festival = get("/v1/resources/festivals/$date")
        return CalculatedPanchangaParser.parse(day, festival)
    }

    /**
     * The published panchanga file for [publicationId] (for example "sringeri_2026_27"), in the format of the bundled
     * asset. Blocking. Throws when the API is unreachable or does not serve that publication (it answers 422 for an
     * unknown id); the caller then falls back to a saved or bundled copy.
     */
    fun publicationSource(publicationId: String): String? {
        check(isConfigured) { "No Panchanga API address in this build" }
        return get("/v1/publications/${URLEncoder.encode(publicationId, "UTF-8")}/source")
    }

    /** The response body, or null for 404 (no such record). Other failures throw. */
    private fun get(path: String): String? {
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
        const val AYANAMSHA = "lahiri"
        const val TIMEOUT_MILLIS = 15_000
    }
}
