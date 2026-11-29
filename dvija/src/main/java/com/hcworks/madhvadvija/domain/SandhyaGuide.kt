package com.hcworks.madhvadvija.domain

/** Paddhatis the app knows. Only a paddhati with an installed guide unlocks procedural content (spec section 5). */
object Paddhatis {
    /** Records the user's tradition as a label; no procedure is shown. */
    const val GURU_FAMILY = "guru_family"

    /** Krishna Yajurveda, Taittiriya shakha, Apastamba sutra: has the Sandhyavandana guide. */
    const val YAJURVEDA_APASTAMBA = "krishna_yajurveda_apastamba"

    /** Whether [paddhatiId] has the Sandhyavandana guide installed. */
    fun hasSandhyaGuide(paddhatiId: String?): Boolean = paddhatiId == YAJURVEDA_APASTAMBA
}

/** A Sandhyavandana guide for one paddhati, from a cited source, with its steps per Sandhya period. */
data class SandhyaGuide(
    val id: String,
    val paddhatiId: String,
    val title: String,
    val titleKn: String,
    val source: GuideSource,
    /** "not_reviewed" until a reviewer signs it off. */
    val reviewStatus: String,
    val notes: List<String>,
    /** Steps per period; a period without a source is absent. */
    val periods: Map<RitualPeriod, List<GuideStep>>,
    val sutras: List<NamePair>,
    val gotras: List<GotraPravara>,
) {
    fun steps(period: RitualPeriod): List<GuideStep>? = periods[period]

    fun step(period: RitualPeriod, number: Int): GuideStep? = periods[period]?.firstOrNull { it.number == number }
}

data class GuideSource(val title: String, val compilers: String, val published: String, val tradition: String)

data class GuideStep(
    val number: Int,
    /** "poorvangam" or "uttarangam". */
    val section: String,
    /** English title as printed in the source. */
    val title: String,
    val titleKn: String,
    val blocks: List<GuideBlock>,
)

sealed interface GuideBlock {
    /** What to do, in English as printed. */
    data class Procedure(val text: String) : GuideBlock

    /** A short instruction, such as how many times to repeat. */
    data class Note(val text: String) : GuideBlock

    /** Perform an earlier step here, [times] times when given. */
    data class Repeat(val step: Int, val times: Int?) : GuideBlock

    /** Mantra lines to recite (Kannada script). */
    data class Mantra(val lines: List<String>) : GuideBlock

    /** Nyasa lines (rishi, chandas, devata), recited while touching head, nose and chest. */
    data class Nyasa(val lines: List<String>) : GuideBlock
}

data class NamePair(val kn: String, val en: String)

data class GotraPravara(val gotraKn: String, val gotraEn: String, val pravaraKn: String)
