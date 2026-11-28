package com.hcworks.madhvadvija.domain

/** Display helpers for panchanga values. Pure Kotlin, unit tested. */
object PanchangaDisplay {

    /** A span's name in Kannada (the publisher's spelling), or null when it is not confirmed. */
    fun nameKn(span: PanchangaSpan): String? = span.nameKn

    /** Ghati and vighati as printed: 48 and 5 become "48-05". */
    fun ghati(span: PanchangaSpan): String = ghati(span.ghati, span.vighati) ?: ""

    /** Ghati and vighati as "44-01"; null when either is missing. */
    fun ghati(ghati: Int?, vighati: Int?): String? =
        if (ghati == null || vighati == null) null else "$ghati-${vighati.toString().padStart(2, '0')}"

    /** The row for a local date ("yyyy-MM-dd"), or null outside the year. */
    fun dayFor(year: PanchangaYear, date: String): PanchangaDay? = year.days.firstOrNull { it.date == date }
}
