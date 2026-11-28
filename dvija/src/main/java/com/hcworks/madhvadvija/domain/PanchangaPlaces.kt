package com.hcworks.madhvadvija.domain

/**
 * Places the calculated panchanga can be computed for (chosen in Settings; no location permission). Coordinates are
 * approximate city centres; the time zone is India Standard Time for all of them.
 */
data class PanchangaPlace(
    val id: String,
    val nameEn: String,
    val nameKn: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String = "Asia/Kolkata",
)

object PanchangaPlaces {
    val SRINGERI = PanchangaPlace("sringeri", "Sringeri", "ಶೃಂಗೇರಿ", 13.4198, 75.2567)

    val ALL: List<PanchangaPlace> = listOf(
        SRINGERI,
        PanchangaPlace("bengaluru", "Bengaluru", "ಬೆಂಗಳೂರು", 12.9716, 77.5946),
        PanchangaPlace("mysuru", "Mysuru", "ಮೈಸೂರು", 12.2958, 76.6394),
        PanchangaPlace("udupi", "Udupi", "ಉಡುಪಿ", 13.3409, 74.7421),
        PanchangaPlace("mangaluru", "Mangaluru", "ಮಂಗಳೂರು", 12.9141, 74.8560),
        PanchangaPlace("hubballi", "Hubballi", "ಹುಬ್ಬಳ್ಳಿ", 15.3647, 75.1240),
        PanchangaPlace("mantralayam", "Mantralayam", "ಮಂತ್ರಾಲಯ", 15.9430, 77.4280),
        PanchangaPlace("chennai", "Chennai", "ಚೆನ್ನೈ", 13.0827, 80.2707),
        PanchangaPlace("hyderabad", "Hyderabad", "ಹೈದರಾಬಾದ್", 17.3850, 78.4867),
        PanchangaPlace("mumbai", "Mumbai", "ಮುಂಬೈ", 19.0760, 72.8777),
        PanchangaPlace("new_delhi", "New Delhi", "ನವದೆಹಲಿ", 28.6139, 77.2090),
    )

    val DEFAULT: PanchangaPlace = SRINGERI

    /** The place with [id], or the default (Sringeri) for null or an unknown id. */
    fun byId(id: String?): PanchangaPlace = ALL.firstOrNull { it.id == id } ?: DEFAULT
}
