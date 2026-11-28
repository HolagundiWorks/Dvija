package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.PanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaSpan
import com.hcworks.madhvadvija.domain.PanchangaYear
import org.json.JSONArray
import org.json.JSONObject

/** Reads a panchanga JSON file (the format of the files in assets/panchanga) into [PanchangaYear]. */
object PanchangaReader {

    fun read(json: String): PanchangaYear {
        val root = JSONObject(json)
        val days = root.getJSONArray("days")
        return PanchangaYear(
            publisher = root.getString("publisher"),
            samvatsara = root.getString("samvatsara"),
            calculationMethod = root.getString("calculation_method"),
            status = root.getString("status"),
            days = (0 until days.length()).map { day(days.getJSONObject(it)) },
            publisherKn = root.opt("publisher_kn") as? String,
            samvatsaraKn = root.opt("samvatsara_kn") as? String,
        )
    }

    private fun day(o: JSONObject) = PanchangaDay(
        date = o.getString("date"),
        weekday = o.getString("weekday"),
        masa = o.getString("masa"),
        paksha = o.getString("paksha"),
        sourcePage = o.getInt("source_page"),
        tithis = spans(o.getJSONArray("tithi")),
        nakshatras = spans(o.getJSONArray("nakshatra")),
        yoga = span(o.optJSONObject("yoga")),
        karana = span(o.optJSONObject("karana")),
        reviewRequired = o.getBoolean("review_required"),
        sunrise = o.opt("sunrise") as? String,
        sunset = o.opt("sunset") as? String,
        masaKn = o.opt("masa_kn") as? String,
        pakshaKn = o.opt("paksha_kn") as? String,
    )

    private fun spans(array: JSONArray): List<PanchangaSpan> =
        (0 until array.length()).map { span(array.getJSONObject(it))!! }

    /** A null name (JSON null or absent) stays null; it is not an empty string. */
    private fun span(o: JSONObject?): PanchangaSpan? {
        if (o == null) return null
        return PanchangaSpan(
            name = o.opt("name") as? String,
            ghati = o.getInt("ghati"),
            vighati = o.getInt("vighati"),
            endTime = o.opt("end_time") as? String,
            dayOffset = if (o.has("day_offset")) o.getInt("day_offset") else null,
            nameKn = o.opt("name_kn") as? String,
        )
    }
}
