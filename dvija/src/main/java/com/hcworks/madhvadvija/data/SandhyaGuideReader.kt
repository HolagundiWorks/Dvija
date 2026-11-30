package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.Action
import com.hcworks.madhvadvija.domain.GotraPravara
import com.hcworks.madhvadvija.domain.GuideBlock
import com.hcworks.madhvadvija.domain.GuideSource
import com.hcworks.madhvadvija.domain.GuideStep
import com.hcworks.madhvadvija.domain.NamePair
import com.hcworks.madhvadvija.domain.RitualPeriod
import com.hcworks.madhvadvija.domain.SandhyaGuide
import org.json.JSONArray
import org.json.JSONObject

/** Reads a Sandhyavandana guide asset (assets/sandhya, built by docs/data/sandhya/build_guide.py). */
object SandhyaGuideReader {

    private val PERIODS = mapOf(
        "pratah" to RitualPeriod.PRATAH,
        "madhyahna" to RitualPeriod.MADHYAHNA,
        "sayam" to RitualPeriod.SAYAM,
    )

    fun read(json: String): SandhyaGuide {
        val root = JSONObject(json)
        val source = root.getJSONObject("source")
        val periods = root.getJSONObject("periods")
        val table = root.optJSONObject("gotra_pravara")
        return SandhyaGuide(
            id = root.getString("id"),
            paddhatiId = root.getString("paddhati_id"),
            title = root.getString("title"),
            titleKn = root.getString("title_kn"),
            source = GuideSource(
                title = source.getString("title"),
                compilers = source.getString("compilers"),
                published = source.getString("published"),
                tradition = source.getString("tradition"),
            ),
            reviewStatus = root.getString("review_status"),
            notes = strings(root.optJSONArray("notes")),
            periods = PERIODS.mapNotNull { (key, period) ->
                val entry = periods.optJSONObject(key) ?: return@mapNotNull null
                if (entry.optString("status") != "available") return@mapNotNull null
                period to objects(entry.getJSONArray("steps")).map(::step)
            }.toMap(),
            sutras = objects(table?.optJSONArray("sutras")).map { NamePair(it.getString("kn"), it.getString("en")) },
            gotras = objects(table?.optJSONArray("rows")).map {
                GotraPravara(it.getString("gotra_kn"), it.getString("gotra_en"), it.getString("pravara_kn"))
            },
        )
    }

    private fun step(o: JSONObject) = GuideStep(
        number = o.getInt("number"),
        section = o.getString("section"),
        title = o.getString("title"),
        titleKn = o.getString("title_kn"),
        blocks = objects(o.getJSONArray("blocks")).map(::block),
    )

    private fun block(o: JSONObject): GuideBlock = when (val type = o.getString("type")) {
        "procedure" -> GuideBlock.Procedure(o.getString("text"))
        "note" -> GuideBlock.Note(o.getString("text"))
        "repeat" -> GuideBlock.Repeat(o.getInt("step"), if (o.has("times")) o.getInt("times") else null)
        "mantra" -> GuideBlock.Mantra(strings(o.getJSONArray("lines")), o.optString("label").takeIf { it.isNotBlank() })
        "viniyoga" -> GuideBlock.Viniyoga(strings(o.getJSONArray("lines")))
        "actions" -> GuideBlock.Actions(objects(o.getJSONArray("items")).map { Action(it.getString("mantra"), it.getString("action")) })
        "nyasa" -> GuideBlock.Nyasa(strings(o.getJSONArray("lines")))
        else -> throw IllegalArgumentException("Unknown guide block type: $type")
    }

    private fun objects(array: JSONArray?): List<JSONObject> =
        if (array == null) emptyList() else (0 until array.length()).map { array.getJSONObject(it) }

    private fun strings(array: JSONArray?): List<String> =
        if (array == null) emptyList() else (0 until array.length()).map { array.getString(it) }
}
