package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.CalculatedPanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaCalculation
import com.hcworks.madhvadvija.domain.PanchangaCalculation.Transition
import com.hcworks.madhvadvija.domain.PanchangaNames
import org.json.JSONArray
import org.json.JSONObject

/**
 * Reads a daily record from the Panchanga API (`GET /v1/panchanga`, schema 1.0.0) and, when there is one, the festival
 * entry for the same date (`GET /v1/resources/festivals/{day}`).
 */
object CalculatedPanchangaParser {

    fun parse(dayJson: String, festivalJson: String? = null): CalculatedPanchangaDay {
        val root = JSONObject(dayJson)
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

        val festival = festivalJson?.let { JSONObject(it) }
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
            festivalKn = festival?.optJSONObject("labels")?.optString("kn")?.takeIf { it.isNotBlank() },
            festivalStatus = festival?.optString("verification_status")?.takeIf { it.isNotBlank() },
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
