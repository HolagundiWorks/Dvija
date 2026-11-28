package com.hcworks.madhvadvija.domain

/**
 * Names of the panchanga elements: the keys used by the app, the order the Panchanga API numbers them in, and the
 * Kannada names in the Sringeri Sharada Peetham's own spelling (from its digital panchanga). Pure Kotlin.
 */
object PanchangaNames {

    /** Tithi by the API's index 1 to 30: Shukla pratipada (1) to purnima (15), Krishna pratipada (16) to amavasya (30). */
    val TITHI_BY_INDEX: List<String> = listOf(
        "pratipada",
        "dvitiya",
        "tritiya",
        "chaturthi",
        "panchami",
        "shashthi",
        "saptami",
        "ashtami",
        "navami",
        "dashami",
        "ekadashi",
        "dvadashi",
        "trayodashi",
        "chaturdashi",
        "purnima",
        "pratipada",
        "dvitiya",
        "tritiya",
        "chaturthi",
        "panchami",
        "shashthi",
        "saptami",
        "ashtami",
        "navami",
        "dashami",
        "ekadashi",
        "dvadashi",
        "trayodashi",
        "chaturdashi",
        "amavasya",
    )

    /** Nakshatra by the API's index 1 to 27. */
    val NAKSHATRA_BY_INDEX: List<String> = listOf(
        "ashwini",
        "bharani",
        "krittika",
        "rohini",
        "mrigashira",
        "ardra",
        "punarvasu",
        "pushya",
        "ashlesha",
        "magha",
        "purva_phalguni",
        "uttara_phalguni",
        "hasta",
        "chitra",
        "swati",
        "vishakha",
        "anuradha",
        "jyeshtha",
        "mula",
        "purva_ashadha",
        "uttara_ashadha",
        "shravana",
        "dhanishtha",
        "shatabhisha",
        "purva_bhadrapada",
        "uttara_bhadrapada",
        "revati",
    )

    /** Yoga by the API's index 1 to 27. */
    val YOGA_BY_INDEX: List<String> = listOf(
        "vishkambha",
        "priti",
        "ayushman",
        "saubhagya",
        "shobhana",
        "atiganda",
        "sukarma",
        "dhriti",
        "shula",
        "ganda",
        "vriddhi",
        "dhruva",
        "vyaghata",
        "harshana",
        "vajra",
        "siddhi",
        "vyatipata",
        "variyan",
        "parigha",
        "shiva",
        "siddha",
        "sadhya",
        "shubha",
        "shukla",
        "brahma",
        "aindra",
        "vaidhriti",
    )

    private val TITHI_KN: Map<String, String> = mapOf(
        "pratipada" to "ಪ್ರತಿಪತ್",
        "dvitiya" to "ದ್ವಿತೀಯಾ",
        "tritiya" to "ತೃತೀಯಾ",
        "chaturthi" to "ಚತುರ್ಥೀ",
        "panchami" to "ಪಂಚಮೀ",
        "shashthi" to "ಷಷ್ಠೀ",
        "saptami" to "ಸಪ್ತಮೀ",
        "ashtami" to "ಅಷ್ಟಮೀ",
        "navami" to "ನವಮೀ",
        "dashami" to "ದಶಮೀ",
        "ekadashi" to "ಏಕಾದಶೀ",
        "dvadashi" to "ದ್ವಾದಶೀ",
        "trayodashi" to "ತ್ರಯೋದಶೀ",
        "chaturdashi" to "ಚತುರ್ದಶೀ",
        "purnima" to "ಪೂರ್ಣಿಮಾ",
        "amavasya" to "ಅಮಾವಾಸ್ಯಾ",
    )

    private val NAKSHATRA_KN: Map<String, String> = mapOf(
        "ashwini" to "ಅಶ್ವಿನೀ",
        "bharani" to "ಭರಣೀ",
        "krittika" to "ಕೃತ್ತಿಕಾ",
        "rohini" to "ರೋಹಿಣೀ",
        "mrigashira" to "ಮೃಗಶಿರಃ",
        "ardra" to "ಆರ್ದ್ರಾ",
        "punarvasu" to "ಪುನರ್ವಸುಃ",
        "pushya" to "ಪುಷ್ಯಾ",
        "ashlesha" to "ಆಶ್ಲೇಷಾ",
        "magha" to "ಮಘಾ",
        "purva_phalguni" to "ಪೂರ್ವಫಲ್ಗುನೀ",
        "uttara_phalguni" to "ಉತ್ತರಫಲ್ಗುನೀ",
        "hasta" to "ಹಸ್ತಾ",
        "chitra" to "ಚಿತ್ರಾ",
        "swati" to "ಸ್ವಾತೀ",
        "vishakha" to "ವಿಶಾಖಾ",
        "anuradha" to "ಅನೂರಾಧಾ",
        "jyeshtha" to "ಜ್ಯೇಷ್ಠಾ",
        "mula" to "ಮೂಲಾ",
        "purva_ashadha" to "ಪೂರ್ವಾಷಾಢಾ",
        "uttara_ashadha" to "ಉತ್ತರಾಷಾಢಾ",
        "shravana" to "ಶ್ರವಣಾ",
        "dhanishtha" to "ಧನಿಷ್ಠಾ",
        "shatabhisha" to "ಶತಭಿಷಾ",
        "purva_bhadrapada" to "ಪೂರ್ವಭಾದ್ರಾ",
        "uttara_bhadrapada" to "ಉತ್ತರಭಾದ್ರಾ",
        "revati" to "ರೇವತೀ",
    )

    private val YOGA_KN: Map<String, String> = mapOf(
        "vishkambha" to "ವಿಷ್ಕಂಭಃ",
        "priti" to "ಪ್ರೀತಿಃ",
        "ayushman" to "ಆಯುಃ",
        "saubhagya" to "ಸೌಭಾಗ್ಯಃ",
        "shobhana" to "ಶೋಭನಃ",
        "atiganda" to "ಅತಿಗಂಡಃ",
        "sukarma" to "ಸುಕರ್ಮಾ",
        "dhriti" to "ಧೃತಿಃ",
        "shula" to "ಶೂಲಃ",
        "ganda" to "ಗಂಡಃ",
        "vriddhi" to "ವೃದ್ಧಿಃ",
        "dhruva" to "ಧ್ರುವಃ",
        "vyaghata" to "ವ್ಯಾಘಾತಃ",
        "harshana" to "ಹರ್ಷಣಃ",
        "vajra" to "ವಜ್ರಃ",
        "siddhi" to "ಸಿದ್ಧಿಃ",
        "vyatipata" to "ವ್ಯತೀಪಾತಃ",
        "variyan" to "ವರೀಯಾನ್",
        "parigha" to "ಪರಿಘಃ",
        "shiva" to "ಶಿವಃ",
        "siddha" to "ಸಿದ್ಧಃ",
        "sadhya" to "ಸಾಧ್ಯಃ",
        "shubha" to "ಶುಭಃ",
        "shukla" to "ಶುಕ್ಲಃ",
        "brahma" to "ಬ್ರಹ್ಮ",
        "aindra" to "ಐಂದ್ರಃ",
        "vaidhriti" to "ವೈಧೃತಿಃ",
    )

    private val KARANA_KN: Map<String, String> = mapOf(
        "bava" to "ಬವಃ",
        "balava" to "ಬಾಲವಃ",
        "kaulava" to "ಕೌಲವಃ",
        "taitila" to "ತೈತಿಲಃ",
        "garaja" to "ಗರಜಃ",
        "vanija" to "ವಣಿಕ್",
        "vishti" to "ಭದ್ರಃ",
        "shakuni" to "ಶಕುನಿಃ",
        "chatushpada" to "ಚತುಷ್ಪಾತ್",
        "naga" to "ನಾಗವಾನ್",
        "kimstughna" to "ಕಿಂಸ್ತುಘ್ನಃ",
    )

    private val PAKSHA_KN: Map<String, String> = mapOf(
        "shukla" to "ಶುಕ್ಲಃ",
        "krishna" to "ಕೃಷ್ಣಃ",
    )

    /** The tithi key for the API's 1-based index, or null outside 1 to 30. */
    fun tithiKey(index: Int): String? = TITHI_BY_INDEX.getOrNull(index - 1)

    fun nakshatraKey(index: Int): String? = NAKSHATRA_BY_INDEX.getOrNull(index - 1)

    fun yogaKey(index: Int): String? = YOGA_BY_INDEX.getOrNull(index - 1)

    /** The karana key for the API's English name ("Vishti" becomes "vishti"), or null for an unknown name. */
    fun karanaKey(name: String): String? = name.trim().lowercase().takeIf { it in KARANA_KN }

    /** The paksha key for the API's paksha ("Shukla" or "Krishna"), or null. */
    fun pakshaKey(name: String): String? = name.trim().lowercase().takeIf { it in PAKSHA_KN }

    fun tithiKn(key: String): String? = TITHI_KN[key]

    fun nakshatraKn(key: String): String? = NAKSHATRA_KN[key]

    fun yogaKn(key: String): String? = YOGA_KN[key]

    fun karanaKn(key: String): String? = KARANA_KN[key]

    fun pakshaKn(key: String): String? = PAKSHA_KN[key]
}
