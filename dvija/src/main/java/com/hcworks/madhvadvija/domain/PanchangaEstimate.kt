package com.hcworks.madhvadvija.domain

import java.util.Calendar
import java.util.Locale
import kotlin.math.floor
import kotlin.math.sin

/**
 * A local estimate of one day's Panchanga, used only when the Mantralaya page cannot be read. It is ported from the
 * Madhva Nidhi calculator. It uses a low-precision sun and moon and a mean sidereal correction, so it can differ from
 * a tradition's almanac, especially close to a boundary. It does not depend on the tradition: every mutt would get the
 * same numbers. The card must label it as an estimate.
 */
object PanchangaEstimate {

    /** The estimate for a civil date (yyyy-MM-dd) at 06:00 device time, or null if the date is not valid. */
    fun forDate(date: String): PanchangaDay? {
        val cal = parseDate(date) ?: return null
        val jd = julian(cal)
        val sun = sunLon(jd)
        val moon = moonLon(jd)
        val elong = norm(moon - sun)
        val tithiN = floor(elong / 12.0).toInt() % 30
        val shukla = tithiN < 15
        val siderealMoon = siderealLongitude(moon, jd)
        val siderealSun = siderealLongitude(sun, jd)
        val nakshatra = NAKSHATRA[floor(siderealMoon / (360.0 / 27.0)).toInt() % 27]
        val yoga = YOGA[floor(norm(siderealSun + siderealMoon) / (360.0 / 27.0)).toInt() % 27]
        val masa = MASA[floor(norm(sun - 30.0) / 30.0).toInt() % 12]
        val ayana = if (norm(sun) >= 180) "DAKSHINAYANA" else "UTTARAYANA"
        val ritu = RITU[floor(norm(sun - 30.0) / 60.0).toInt() % 6]
        val samvatsara = SAMVATSARA[((chandramanaYear(cal) - 1987) % 60 + 60) % 60]
        val vara = VARA[cal.get(Calendar.DAY_OF_WEEK) - 1]
        return PanchangaDay(
            date = dateKey(cal),
            samvatsara = samvatsara,
            ayana = ayana,
            ritu = ritu,
            masa = masa,
            paksha = if (shukla) "SHUKLA" else "KRISHNA",
            tithi = if (shukla) TITHI_SHUKLA[tithiN] else TITHI_KRISHNA[tithiN - 15],
            vara = vara,
            nakshatra = nakshatra,
            yoga = yoga,
            origin = PanchangaOrigin.ESTIMATE,
        )
    }

    private fun parseDate(date: String): Calendar? {
        val parts = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$").matchEntire(date)?.groupValues ?: return null
        return runCatching {
            Calendar.getInstance().apply {
                clear()
                isLenient = false
                set(parts[1].toInt(), parts[2].toInt() - 1, parts[3].toInt(), 6, 0, 0)
                timeInMillis // validates month and day without rollover
            }
        }.getOrNull()
    }

    private fun dateKey(cal: Calendar): String =
        String.format(Locale.US, "%04d-%02d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))

    /** South-Indian chandramana year; Prabhava starts at Ugadi 1987, so the year turns in March. */
    private fun chandramanaYear(cal: Calendar): Int {
        val year = cal.get(Calendar.YEAR)
        return if (cal.get(Calendar.MONTH) < Calendar.MARCH) year - 1 else year
    }

    /** Julian day from the instant, including the device zone offset. */
    private fun julian(cal: Calendar): Double = cal.timeInMillis / 86400000.0 + 2440587.5

    private fun sunLon(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = 280.46646 + 36000.76983 * t
        val m = rad(357.52911 + 35999.05029 * t)
        val c = 1.914602 * sin(m) + 0.019993 * sin(2 * m)
        return norm(l0 + c)
    }

    private fun moonLon(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val lp = 218.3164477 + 481267.88123421 * t
        val d = rad(297.8501921 + 445267.1114034 * t)
        val m = rad(357.5291092 + 35999.0502909 * t)
        val mp = rad(134.9633964 + 477198.867398 * t)
        val f = rad(93.272095 + 483202.0175233 * t)
        val lon = lp + 6.289 * sin(mp) + 1.274 * sin(2 * d - mp) + 0.658 * sin(2 * d) +
            0.214 * sin(2 * mp) - 0.186 * sin(m) - 0.114 * sin(2 * f)
        return norm(lon)
    }

    /** Low-precision Lahiri-like mean correction. It is not a tradition-specific ephemeris. */
    private fun siderealLongitude(tropical: Double, jd: Double): Double {
        val centuries = (jd - 2451545.0) / 36525.0
        val ayanamsha = 23.857092333333 + 1.3969713 * centuries + 0.0003086 * centuries * centuries
        return norm(tropical - ayanamsha)
    }

    private fun rad(deg: Double): Double = Math.toRadians(norm(deg))

    private fun norm(deg: Double): Double {
        var x = deg % 360.0
        if (x < 0) x += 360.0
        return x
    }

    private val TITHI_SHUKLA = arrayOf(
        "PRATIPADA", "DWITIYA", "TRITIYA", "CHATURTHI", "PANCHAMI", "SHASHTHI", "SAPTAMI",
        "ASHTAMI", "NAVAMI", "DASHAMI", "EKADASHI", "DWADASHI", "TRAYODASHI", "CHATURDASHI", "PURNIMA",
    )
    private val TITHI_KRISHNA = arrayOf(
        "PRATIPADA", "DWITIYA", "TRITIYA", "CHATURTHI", "PANCHAMI", "SHASHTHI", "SAPTAMI",
        "ASHTAMI", "NAVAMI", "DASHAMI", "EKADASHI", "DWADASHI", "TRAYODASHI", "CHATURDASHI", "AMAVASYA",
    )
    private val NAKSHATRA = arrayOf(
        "ASHWINI", "BHARANI", "KRITTIKA", "ROHINI", "MRIGASHIRA", "ARDRA", "PUNARVASU", "PUSHYA",
        "ASHLESHA", "MAGHA", "PURVA PHALGUNI", "UTTARA PHALGUNI", "HASTA", "CHITRA", "SWATI",
        "VISHAKHA", "ANURADHA", "JYESHTHA", "MULA", "PURVA ASHADHA", "UTTARA ASHADHA", "SHRAVANA",
        "DHANISHTA", "SHATABHISHA", "PURVA BHADRAPADA", "UTTARA BHADRAPADA", "REVATI",
    )
    private val MASA = arrayOf(
        "CHAITRA", "VAISHAKHA", "JYESHTHA", "ASHADHA", "SHRAVANA", "BHADRAPADA",
        "ASHWAYUJA", "KARTIKA", "MARGASHIRSHA", "PUSHYA", "MAGHA", "PHALGUNA",
    )
    private val RITU = arrayOf("VASANTA", "GRISHMA", "VARSHA", "SHARAD", "HEMANTA", "SHISHIRA")
    private val YOGA = arrayOf(
        "VISHKAMBHA", "PRITI", "AYUSHMAN", "SAUBHAGYA", "SHOBHANA", "ATI GANDA", "SUKARMA", "DHRITI",
        "SHOOLA", "GANDA", "VRIDDHI", "DHRUVA", "VYAGHATA", "HARSHANA", "VAJRA", "SIDDHI", "VYATIPATA",
        "VARIYAN", "PARIGHA", "SHIVA", "SIDDHA", "SADHYA", "SHUBHA", "SHUKLA", "BRAHMA", "INDRA", "VAIDHRITI",
    )
    private val VARA = arrayOf("SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY")
    private val SAMVATSARA = arrayOf(
        "PRABHAVA", "VIBHAVA", "SHUKLA", "PRAMODA", "PRAJAPATI", "ANGIRA", "SHRIMUKHA", "BHAVA",
        "YUVA", "DHATA", "ISHVARA", "BAHUDHANYA", "PRAMATHI", "VIKRAMA", "VRISHA", "CHITRABHANU",
        "SVABHANU", "TARANA", "PARTHIVA", "VYAYA", "SARVAJIT", "SARVADHARI", "VIRODHI", "VIKRITI",
        "KHARA", "NANDANA", "VIJAYA", "JAYA", "MANMATHA", "DURMUKHI", "HEVILAMBI", "VILAMBI",
        "VIKARI", "SHARVARI", "PLAVA", "SHUBHAKRIT", "SHOBHAKRIT", "KRODHI", "VISHVAVASU", "PARABHAVA",
        "PLAVANGA", "KILAKA", "SAUMYA", "SADHARANA", "VIRODHIKRIT", "PARIDHAVI", "PRAMADI", "ANANDA",
        "RAKSHASA", "ANALA", "PINGALA", "KALAYUKTI", "SIDDHARTHI", "RAUDRA", "DURMATI", "DUNDUBHI",
        "RUDHIRODGARI", "RAKTAKSHA", "KRODHANA", "AKSHAYA",
    )
}
