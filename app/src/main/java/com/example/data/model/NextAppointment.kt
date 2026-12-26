package com.example.data.model

import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

private val MONTHS = listOf("jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec")
private val YEAR_FIRST = Regex("""\b(\d{4})-(\d{1,2})-(\d{1,2})\b""")
private val DAY_FIRST = Regex("""\b(\d{1,2})[/.-](\d{1,2})(?:[/.-](\d{4}|\d{2}))?\b""")
private val DAY_THEN_MONTH = Regex("""\b(\d{1,2})(?:st|nd|rd|th)?[\s-]+([a-z]{3})[a-z]*(?:[\s,-]+(\d{4}))?""")
private val MONTH_THEN_DAY = Regex("""\b([a-z]{3})[a-z]*[\s-]+(\d{1,2})(?:st|nd|rd|th)?\b(?:[\s,]+(\d{4}))?""")

/** Visit dates are typed by hand, so this reads the usual ways of writing one. Null if unsure. */
internal fun parseVisitDate(text: String, today: Calendar): Calendar? {
    val clean = text.trim().lowercase(Locale.ENGLISH)
    YEAR_FIRST.find(clean)?.destructured?.let { (y, m, d) -> return visitDate(d, m.toInt(), y, today) }
    DAY_FIRST.find(clean)?.destructured?.let { (d, m, y) -> return visitDate(d, m.toInt(), y, today) }
    DAY_THEN_MONTH.find(clean)?.destructured?.let { (d, m, y) ->
        if (m in MONTHS) return visitDate(d, MONTHS.indexOf(m) + 1, y, today)
    }
    MONTH_THEN_DAY.find(clean)?.destructured?.let { (m, d, y) ->
        if (m in MONTHS) return visitDate(d, MONTHS.indexOf(m) + 1, y, today)
    }
    return null
}

private fun visitDate(day: String, month: Int, year: String, today: Calendar): Calendar? {
    fun build(fullYear: Int): Calendar? = try {
        Calendar.getInstance().apply {
            clear()
            isLenient = false
            set(fullYear, month - 1, day.toInt())
            timeInMillis
        }
    } catch (_: IllegalArgumentException) {
        null
    }
    val thisYear = today.get(Calendar.YEAR)
    return when (year.length) {
        4 -> build(year.toInt())
        2 -> build(2000 + year.toInt())
        // No year given: the nearest such date, so "5 Jan" written in December is next month
        else -> (thisYear - 1..thisYear + 1).mapNotNull(::build)
            .minByOrNull { abs(it.timeInMillis - today.timeInMillis) }
    }
}

/**
 * The soonest visit still to come. Visits whose date has passed are skipped even if she did not tick
 * them. A visit with an unreadable date is used only when no dated one is ahead.
 */
fun List<DoctorAppointment>.nextVisit(now: Calendar = Calendar.getInstance()): DoctorAppointment? {
    val today = (now.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val dated = filterNot { it.completed }.map { it to parseVisitDate(it.dateText, today) }
    return dated.filter { (_, date) -> date != null && date >= today }.minByOrNull { (_, date) -> date!! }?.first
        ?: dated.filter { (_, date) -> date == null }.minByOrNull { (visit, _) -> visit.epochMillis }?.first
}

/** "28 Dec, 10:30 AM", leaving out what she did not fill in. */
fun DoctorAppointment.whenText(): String =
    listOf(dateText.trim(), timeText.trim()).filter { it.isNotEmpty() }.joinToString(", ")
