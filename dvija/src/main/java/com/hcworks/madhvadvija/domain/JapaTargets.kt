package com.hcworks.madhvadvija.domain

/**
 * Optional daily japa presets and lifetime milestones. Pure Kotlin, unit tested.
 *
 * Nothing here is required: a preset only fills the user's own daily goal (spec section 10: targets are optional),
 * and the user can always enter a custom count, as prescribed by their Guru. Milestones are private encouragement,
 * counted separately for Gayatri and Nama Japa (no double counting).
 */
enum class JapaPreset(val count: Long) {
    DASHAKA(10L),
    TRADITIONAL_GAYATRI(28L),
    ALTERNATIVE_TRADITIONAL(32L),
    HALF_MALA(54L),
    ONE_MALA(108L),
    TWO_MALAS(216L),
    THREE_MALAS(324L),
    FIVE_MALAS(540L),
    SAHASRA_ASHTAKA(1_008L),
    TEN_MALAS(1_080L),
}

enum class JapaMilestone(val count: Long) {
    FIRST(1_008L),
    DASHA_SAHASRA(10_000L),
    QUARTER_LAKH(25_000L),
    HALF_LAKH(50_000L),
    LAKSHA(100_000L),
    DVI_LAKSHA(200_000L),
    PANCHA_LAKSHA(500_000L),
    DASHA_LAKSHA(1_000_000L),
    PURASHCHARANA(2_400_000L),
    KOTI(10_000_000L),
}

object JapaTargets {

    /** The preset whose count equals [goal], or null for no goal or a custom count. */
    fun presetFor(goal: Long?): JapaPreset? = JapaPreset.entries.firstOrNull { it.count == goal }

    /** The highest milestone reached by a lifetime [total], or null before the first. */
    fun highestReached(total: Long): JapaMilestone? = JapaMilestone.entries.lastOrNull { total >= it.count }

    /** The next milestone after a lifetime [total], or null once all are reached. */
    fun next(total: Long): JapaMilestone? = JapaMilestone.entries.firstOrNull { total < it.count }

    /** Progress from the last milestone reached (or zero) towards the next one, from 0 to 1. 1 when all are reached. */
    fun progressToNext(total: Long): Float {
        val next = next(total) ?: return 1f
        val from = highestReached(total)?.count ?: 0L
        val done = (total.coerceAtLeast(0L) - from).toFloat()
        return (done / (next.count - from)).coerceIn(0f, 1f)
    }

    /** A count with Indian digit grouping, as the user writes it: 1,008; 1,00,000; 1,00,00,000. */
    fun indianGrouping(count: Long): String {
        val digits = count.toString().removePrefix("-")
        val sign = if (count < 0) "-" else ""
        if (digits.length <= 3) return sign + digits
        // The last three digits form one group; the digits before them are grouped in twos.
        val groups = mutableListOf(digits.takeLast(3))
        var rest = digits.dropLast(3)
        while (rest.length > 2) {
            groups.add(0, rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        groups.add(0, rest)
        return sign + groups.joinToString(",")
    }
}
