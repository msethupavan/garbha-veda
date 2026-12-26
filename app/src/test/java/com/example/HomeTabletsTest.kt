package com.example

import com.example.data.model.PrenatalTablet
import com.example.data.model.tabletsForHome
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeTabletsTest {
    private val today = "2026-12-26"

    private fun tablet(name: String, hour: Long, takenOn: String = "") =
        PrenatalTablet(id = name, name = name, hourOfDay = hour, minuteOfHour = 0L, lastTakenDate = takenOn)

    @Test
    fun tabletsStillToTakeComeFirst() {
        val tablets = listOf(
            tablet("Folic", 8, today), tablet("Calcium", 14), tablet("Iron", 9, "2026-12-25"), tablet("Omega", 20)
        )
        assertEquals(listOf("Iron", "Calcium", "Omega"), tablets.tabletsForHome(today).map { it.name })
    }

    @Test
    fun takenOnesFillTheRemainingRows() {
        val tablets = listOf(tablet("Folic", 8, today), tablet("Calcium", 14))
        assertEquals(listOf("Calcium", "Folic"), tablets.tabletsForHome(today).map { it.name })
    }
}
