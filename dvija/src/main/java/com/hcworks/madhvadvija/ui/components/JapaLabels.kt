package com.hcworks.madhvadvija.ui.components

import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.domain.JapaMilestone
import com.hcworks.madhvadvija.domain.JapaPreset

/** Display names for the optional japa presets and the lifetime milestones (the counts live in the domain). */
fun presetNameRes(preset: JapaPreset): Int = when (preset) {
    JapaPreset.DASHAKA -> R.string.japa_preset_dashaka
    JapaPreset.TRADITIONAL_GAYATRI -> R.string.japa_preset_traditional_gayatri
    JapaPreset.ALTERNATIVE_TRADITIONAL -> R.string.japa_preset_alternative_traditional
    JapaPreset.HALF_MALA -> R.string.japa_preset_half_mala
    JapaPreset.ONE_MALA -> R.string.japa_preset_one_mala
    JapaPreset.TWO_MALAS -> R.string.japa_preset_two_malas
    JapaPreset.THREE_MALAS -> R.string.japa_preset_three_malas
    JapaPreset.FIVE_MALAS -> R.string.japa_preset_five_malas
    JapaPreset.SAHASRA_ASHTAKA -> R.string.japa_preset_sahasra_ashtaka
    JapaPreset.TEN_MALAS -> R.string.japa_preset_ten_malas
}

fun milestoneNameRes(milestone: JapaMilestone): Int = when (milestone) {
    JapaMilestone.FIRST -> R.string.japa_milestone_first
    JapaMilestone.DASHA_SAHASRA -> R.string.japa_milestone_dasha_sahasra
    JapaMilestone.QUARTER_LAKH -> R.string.japa_milestone_quarter_lakh
    JapaMilestone.HALF_LAKH -> R.string.japa_milestone_half_lakh
    JapaMilestone.LAKSHA -> R.string.japa_milestone_laksha
    JapaMilestone.DVI_LAKSHA -> R.string.japa_milestone_dvi_laksha
    JapaMilestone.PANCHA_LAKSHA -> R.string.japa_milestone_pancha_laksha
    JapaMilestone.DASHA_LAKSHA -> R.string.japa_milestone_dasha_laksha
    JapaMilestone.PURASHCHARANA -> R.string.japa_milestone_purashcharana
    JapaMilestone.KOTI -> R.string.japa_milestone_koti
}
