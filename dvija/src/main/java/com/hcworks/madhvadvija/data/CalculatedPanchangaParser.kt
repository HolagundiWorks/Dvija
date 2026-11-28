package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.CalculatedPanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaCalculation
import com.hcworks.madhvadvija.domain.PanchangaCalculation.Transition
import com.hcworks.madhvadvija.domain.PanchangaNames
import org.json.JSONArray
import org.json.JSONObject

/**
 * Reads daily records of the Panchanga API Engine (daily schema 1.0.0): a monthly file of the static API
 * (`v1/panchanga/{place}/{month}.json`, an array of records) or a single record, with the festival labels of
 * `v1/festivals.json`.
 */
object CalculatedPanchangaParser {

    /** A festival label for one date, as published in `v1/festivals.json`. */
    data class Festival(val kn: String?, val status: String?)

    /** Every record of a monthly file, by date. */
    fun parseMonth(monthJson: String, festivals: Map<String, Festival> = emptyMap()): Map<String, CalculatedPanchangaDay> {
        val array = JSONArray(monthJson)
        return (0 until array.length()).associate { index ->
            val record = array.getJSONObject(index)
            val date = record.getString("date")
            date to parse(record, festivals[date])
        }
    }

    /** `v1/festivals.json`: labels by date, each with the dataset's review status. */
    fun parseFestivals(json: String): Map<String, Festival> {
        val root = JSONObject(json)
        val status = root.optString("verification_status").takeIf { it.isNotBlank() }
        val days = root.getJSONObject("days")
        return days.keys().asSequence().associateWith { date ->
            Festival(days.getJSONObject(date).optString("kn").takeIf { it.isNotBlank() }, status)
        }
    }

    fun parse(dayJson: String, festival: Festival? = null): CalculatedPanchangaDay = parse(JSONObject(dayJson), festival)

    fun parse(root: JSONObject, festival: Festival? = null): CalculatedPanchangaDay {
        val date = root.getString("date")
        val profile = root.getJSONObject("calculation_profile")
        val calculated = root.getJSONObject("calculated")
        val sunrise = calculated.getString("sunrise")
        val atSunrise = calculated.getJSONObject("at_sunrise")
        val transitions = calculated.getJSONObject("transitions")

        fun indexed(field: String, keyOf: (Int) -> String?) = PanchangaCalculation.segments(
            date, sunrise,
            keyOf(atSunrise.getJSONObject(field).getInt("index")),
            list(transitions.optJSONArray(field)) { keyOf(it.getInt("index")) },
            kannadaFor(field),
        )

        val karanas = PanchangaCalculation.segments(
            date, sunrise,
            PanchangaNames.karanaKey(atSunrise.getJSONObject("karana").getString("name")),
            list(transitions.optJSONArray("karana")) { PanchangaNames.karanaKey(it.getString("name")) },
            PanchangaNames::karanaKn,
        )

        return CalculatedPanchangaDay(
            date = date,
            sunrise = PanchangaCalculation.clock(sunrise),
            sunset = PanchangaCalculation.clock(calculated.getString("sunset")),
            pakshaKn = atSunrise.getJSONObject("tithi").optString("paksha").let(PanchangaNames::pakshaKey)
                ?.let(PanchangaNames::pakshaKn),
            tithis = indexed("tithi", PanchangaNames::tithiKey),
            nakshatras = indexed("nakshatra", PanchangaNames::nakshatraKey),
            yogas = indexed("yoga", PanchangaNames::yogaKey),
            karanas = karanas,
            method = profile.optString("method"),
            ayanamsha = profile.optString("ayanamsha"),
            verificationStatus = root.optJSONObject("verification")?.optString("status").orEmpty(),
            festivalKn = festival?.kn,
            festivalStatus = festival?.kn?.let { festival.status },
        )
    }

    private fun kannadaFor(field: String): (String) -> String? = when (field) {
        "tithi" -> PanchangaNames::tithiKn
        "nakshatra" -> PanchangaNames::nakshatraKn
        else -> PanchangaNames::yogaKn
    }

    /** Transitions of one element; an entry whose element cannot be named keeps its time with a null key. */
    private fun list(array: JSONArray?, keyOf: (JSONObject) -> String?): List<Transition> =
        if (array == null) emptyList() else (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            Transition(item.getString("at"), keyOf(item.getJSONObject("enters")))
        }
}
