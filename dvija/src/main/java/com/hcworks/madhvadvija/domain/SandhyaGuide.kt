package com.hcworks.madhvadvija.domain

/** Paddhatis the app knows. Only a paddhati with an installed guide unlocks procedural content (spec section 5). */
object Paddhatis {
    /** Records the user's tradition as a label; no procedure is shown. */
    const val GURU_FAMILY = "guru_family"

    /** Krishna Yajurveda, Taittiriya shakha, Apastamba sutra: has the morning Sandhyavandana guide. */
    const val YAJURVEDA_APASTAMBA = "krishna_yajurveda_apastamba"

    /** Rigveda, Ashvalayana sutra, Madhva: has the trikala Sandhyavandana guide. */
    const val RIGVEDA_ASHVALAYANA = "rigveda_ashvalayana"

    private val WITH_GUIDE = setOf(YAJURVEDA_APASTAMBA, RIGVEDA_ASHVALAYANA)

    /** Whether [paddhatiId] has a Sandhyavandana guide installed. Its asset is assets/sandhya/{paddhatiId}.json. */
    fun hasSandhyaGuide(paddhatiId: String?): Boolean = paddhatiId in WITH_GUIDE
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

    /** Mantra lines to recite (Kannada script), with an optional heading such as the paksha it is for. */
    data class Mantra(val lines: List<String>, val label: String? = null) : GuideBlock

    /** Viniyoga lines: the rishi, devata and chandas of the mantra that follows, and its use. */
    data class Viniyoga(val lines: List<String>) : GuideBlock

    /** Mantra and action pairs, such as a name in achamana and the place it is touched. */
    data class Actions(val items: List<Action>) : GuideBlock

    /** Nyasa lines (rishi, chandas, devata), recited while touching head, nose and chest. */
    data class Nyasa(val lines: List<String>) : GuideBlock
}

data class Action(val mantra: String, val action: String)

data class NamePair(val kn: String, val en: String)

data class GotraPravara(val gotraKn: String, val gotraEn: String, val pravaraKn: String)
