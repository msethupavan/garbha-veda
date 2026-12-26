package com.example

import com.example.data.model.DoctorAppointment
import com.example.data.model.nextVisit
import com.example.data.model.parseVisitDate
import com.example.data.model.whenText
import java.util.Calendar
import java.util.GregorianCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NextAppointmentTest {
    private val now = GregorianCalendar(2026, Calendar.DECEMBER, 26, 15, 30)

    private fun read(text: String): String? = parseVisitDate(text, now)?.let {
        "${it.get(Calendar.YEAR)}-${it.get(Calendar.MONTH) + 1}-${it.get(Calendar.DAY_OF_MONTH)}"
    }

    private fun visit(date: String, done: Boolean = false, added: Long = 0L) =
        DoctorAppointment(title = date, dateText = date, completed = done, epochMillis = added)

    @Test
    fun readsTheUsualWaysOfWritingADate() {
        listOf("28 Dec", "Dec 28", "28th December 2026", "Mon, 28 Dec", "December 28, 2026", "28/12", "28/12/26", "28-12-2026", "2026-12-28")
            .forEach { assertEquals(it, "2026-12-28", read(it)) }
        assertEquals("2027-1-5", read("5 Jan"))
    }

    @Test
    fun doesNotGuessWhenUnsure() {
        listOf("", "next Monday", "31/02/2027", "28 दिसंबर", "after 2 weeks").forEach { assertNull(it, read(it)) }
    }

    @Test
    fun picksTheSoonestVisitStillToCome() {
        val visits = listOf(visit("10 Jan"), visit("20 Dec"), visit("26 Dec", done = true), visit("30 Dec"), visit("soon"))
        assertEquals("30 Dec", visits.nextVisit(now)?.title)
    }

    @Test
    fun aVisitTodayStillCounts() {
        assertEquals("26 Dec", listOf(visit("30 Dec"), visit("26 Dec")).nextVisit(now)?.title)
    }

    @Test
    fun usesAnUnreadableDateOnlyWhenNothingElseIsAhead() {
        assertEquals("soon", listOf(visit("20 Dec"), visit("later", added = 9), visit("soon", added = 3)).nextVisit(now)?.title)
        assertNull(listOf(visit("20 Dec"), visit("soon", done = true)).nextVisit(now))
    }

    @Test
    fun leavesOutAnEmptyDateOrTime() {
        assertEquals("28 Dec, 10:30 AM", DoctorAppointment(dateText = "28 Dec", timeText = "10:30 AM").whenText())
        assertEquals("10:30 AM", DoctorAppointment(dateText = " ", timeText = "10:30 AM").whenText())
    }
}
