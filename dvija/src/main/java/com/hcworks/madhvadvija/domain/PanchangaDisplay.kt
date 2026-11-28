package com.hcworks.madhvadvija.domain

/** Display helpers for panchanga values. Pure Kotlin, unit tested. */
object PanchangaDisplay {

    /** A stored key as a name: "uttara_bhadrapada" becomes "Uttara Bhadrapada". Null stays null. */
    fun name(key: String?): String? =
        key?.split('_')?.joinToString(" ") { part -> part.replaceFirstChar { it.uppercaseChar() } }

    /** A span's name in Kannada (the publisher's spelling), or null when it is not confirmed. */
    fun nameKn(span: PanchangaSpan): String? = span.nameKn

    /** Ghati and vighati as printed: 48 and 5 become "48-05". */
    fun ghati(span: PanchangaSpan): String = "${span.ghati}-${span.vighati.toString().padStart(2, '0')}"

    /** The row for a local date ("yyyy-MM-dd"), or null outside the year. */
    fun dayFor(year: PanchangaYear, date: String): PanchangaDay? = year.days.firstOrNull { it.date == date }
}
