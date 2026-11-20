package com.hcworks.madhvadvija.domain

/**
 * Seed definitions for ActivityDefinition (spec section 11). Titles are keys resolved from strings.xml.
 * Eligibility is data (`eligibilityRule`), never a UI decision. Ritual steps are not stored here: they need
 * reviewed ContentReference entries (milestone M6).
 */
data class ActivitySpec(
    val id: String,
    val category: ActivityCategory,
    val titleKey: String,
    val ashramas: Set<Ashrama>,
    val obligationClass: ObligationClass,
    val eligibilityRule: String,
    val householdObservance: HouseholdObservance? = null,
)

object ActivityCatalogue {
    private val BOTH = setOf(Ashrama.BRAHMACHARI, Ashrama.GRIHASTHA)
    private val GRIHASTHA = setOf(Ashrama.GRIHASTHA)

    /** Core activities, available to both ashramas. Sandhya has three periods (PRATAH, MADHYAHNA, SAYAM). */
    val core: List<ActivitySpec> = listOf(
        ActivitySpec("sandhya", ActivityCategory.SANDHYA, "activity_sandhya", BOTH, ObligationClass.NITYA_KARMA, "all-ashramas"),
        ActivitySpec("puja", ActivityCategory.PUJA, "activity_puja", BOTH, ObligationClass.NITYA_KARMA, "all-ashramas"),
        ActivitySpec("japa_gayatri", ActivityCategory.JAPA, "activity_japa_gayatri", BOTH, ObligationClass.OPTIONAL_SADHANA, "tracked-only"),
        ActivitySpec("japa_nama", ActivityCategory.JAPA, "activity_japa_nama", BOTH, ObligationClass.OPTIONAL_SADHANA, "tracked-only"),
        ActivitySpec("svadhyaya", ActivityCategory.SVADHYAYA, "activity_svadhyaya", BOTH, ObligationClass.OPTIONAL_SADHANA, "verified-content-gated"),
        ActivitySpec("stotra", ActivityCategory.STOTRA, "activity_stotra", BOTH, ObligationClass.OPTIONAL_SADHANA, "verified-content-gated"),
    )

    /** Opt-in household observances. Grihastha only (spec section 7). */
    val household: List<ActivitySpec> = HouseholdObservance.entries.map { obs ->
        ActivitySpec(
            id = "household_${obs.name.lowercase()}",
            category = ActivityCategory.HOUSEHOLD,
            titleKey = "household_${obs.name.lowercase()}",
            ashramas = GRIHASTHA,
            obligationClass = obs.obligationClass,
            eligibilityRule = "grihastha-opt-in",
            householdObservance = obs,
        )
    }

    val all: List<ActivitySpec> get() = core + household

    /** Activities that apply to [ashrama]. Brahmachari never sees household observances. */
    fun applicableTo(ashrama: Ashrama): List<ActivitySpec> = all.filter { ashrama in it.ashramas }

    /** Whether an activity is on for a routine. Enabled means tracked, not prescribed. */
    fun isEnabled(spec: ActivitySpec, state: OnboardingState): Boolean = when (spec.category) {
        ActivityCategory.HOUSEHOLD -> spec.householdObservance in state.householdObservances
        else -> spec.category in state.tracked
    }

    /** Daily periods for an activity. Sandhya has three independent sessions (spec section 4). */
    fun periodsFor(spec: ActivitySpec): List<RitualPeriod> = when (spec.id) {
        "sandhya" -> listOf(RitualPeriod.PRATAH, RitualPeriod.MADHYAHNA, RitualPeriod.SAYAM)
        else -> listOf(RitualPeriod.ANYTIME)
    }
}
