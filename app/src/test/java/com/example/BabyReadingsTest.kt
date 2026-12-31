package com.example

import com.example.data.model.BabyReadings
import com.example.data.model.ParentRole
import com.example.data.model.ReadingKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BabyReadingsTest {
    private val due = 20_800L

    @Test
    fun eachParentHasTheirOwnShortLines() {
        val all = ParentRole.entries.map { BabyReadings.allFor(it) }
        all.forEach { readings ->
            assertEquals(40, readings.toSet().size)
            readings.forEach {
                assertTrue(it.lines.size in 3..4 && it.lines.none { line -> line.isBlank() })
                assertEquals(it.kind == ReadingKind.STORY, it.thenSay != null)
            }
        }
        assertTrue(all[0].intersect(all[1].toSet()).isEmpty())
    }

    @Test
    fun parentsSpeakAboutEachOther() {
        fun text(role: ParentRole) = BabyReadings.allFor(role).filter { it.kind == ReadingKind.PARTNER }.map { it.lines.joinToString(" ") }
        assertTrue(text(ParentRole.FATHER).all { "Maa" in it })
        assertTrue(text(ParentRole.MOTHER).all { "Paa" in it })
    }

    @Test
    fun everyDayAndEverySkipIsNew() {
        ParentRole.entries.forEach { role ->
            for (day in due - 252 until due) {
                val today = BabyReadings.forDay(role, due, day)
                val tomorrow = BabyReadings.forDay(role, due, day + 1)
                assertNotEquals(today, tomorrow)
                assertNotEquals(tomorrow, BabyReadings.forDay(role, due, day, skips = 1))
            }
            assertEquals(40, (0 until 40).map { BabyReadings.forDay(role, due, due, it) }.toSet().size)
        }
    }

    @Test
    fun readingEndsTwoWeeksAfterTheDueDate() {
        assertTrue(BabyReadings.forDay(ParentRole.FATHER, due, due + 13) != null)
        assertNull(BabyReadings.forDay(ParentRole.FATHER, due, due + 14))
    }
}
