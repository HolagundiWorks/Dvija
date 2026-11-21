package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.PanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaParser
import java.net.HttpURLConnection
import java.net.URL

/**
 * Fetches one day's Panchanga from the Mantralaya daily page. Only the date is sent. Returns null on any failure
 * (no connection, a non-200 answer, or a page that does not parse), so the card can say it is not available.
 * Call from a background thread.
 */
object PanchangaSource {
    private const val PAGE = "https://srsmatha.org/panchanga.php?pdate="

    fun fetch(date: String): PanchangaDay? {
        var connection: HttpURLConnection? = null
        return try {
            connection = URL(PAGE + date).openConnection() as HttpURLConnection
            connection.connectTimeout = 12000
            connection.readTimeout = 15000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", "MadhvaDvija")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                null
            } else {
                val html = connection.inputStream.bufferedReader().use { it.readText() }
                PanchangaParser.parseSrs(html, date)
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
