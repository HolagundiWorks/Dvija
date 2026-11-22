package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.PanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaParser
import java.net.HttpURLConnection
import java.net.URL

import com.hcworks.madhvadvija.domain.DateKeys

/**
 * Fetches one day's Panchanga from the chosen mutt's daily page. Returns null on any failure (no connection, a non-200
 * answer, or a page that does not parse), so the caller can fall back to the local estimate. Call from a background
 * thread.
 *
 * Mantralaya takes the date in the request; only the date is sent. The Vyasaraja page takes no date and always shows
 * today, so it is used for the current day only and nothing is sent.
 */
object PanchangaSource {
    private const val MANTRALAYA_PAGE = "https://srsmatha.org/panchanga.php?pdate="
    private const val VYASARAJA_PAGE = "https://www.vyasarajamatha.org/panchanga.php"

    fun fetch(date: String, mutt: PanchangaMutt): PanchangaDay? = when (mutt) {
        PanchangaMutt.MANTRALAYA -> get(MANTRALAYA_PAGE + date)?.let { PanchangaParser.parseSrs(it, date) }
        PanchangaMutt.VYASARAJA -> if (date == DateKeys.today()) {
            get(VYASARAJA_PAGE)?.let { PanchangaParser.parseVyasaraja(it, date) }
        } else {
            null
        }
    }

    private fun get(url: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = 12000
            connection.readTimeout = 15000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", "MadhvaDvija")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                null
            } else {
                connection.inputStream.bufferedReader().use { it.readText() }
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
