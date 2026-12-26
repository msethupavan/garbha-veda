package com.example

import com.example.data.model.DailyHealthLog
import com.example.data.model.MaternalMood
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DailyHealthLogTest {
    @Test
    fun nothingIsFilledInForHer() {
        val log = DailyHealthLog(waterGlasses = 1L)
        assertNull(log.enteredSleepHours())
        assertNull(log.parsedMood())
    }

    @Test
    fun enteredValuesAreKept() {
        val log = DailyHealthLog(sleepHours = 6.5, mood = MaternalMood.TIRED.name)
        assertEquals(6.5, log.enteredSleepHours()!!, 0.0)
        assertEquals(MaternalMood.TIRED, log.parsedMood())
    }

    @Test
    fun placeholderSleepAndUnknownMoodCountAsNotEntered() {
        val log = DailyHealthLog(sleepHours = 0.0, mood = "")
        assertNull(log.enteredSleepHours())
        assertNull(log.parsedMood())
    }

    @Test
    fun placeholderMoodIsNotShownAsHers() {
        val day = DailyHealthLog(sleepHours = DailyHealthLog.sleepToStore(0.0, true), mood = MaternalMood.SERENE.name)
        assertNull(day.parsedMood())
        assertNull(day.enteredSleepHours())

        val sleepAdded = day.copy(sleepHours = DailyHealthLog.sleepToStore(7.5, day.hasPlaceholderMood()))
        assertNull(sleepAdded.parsedMood())
        assertEquals(7.5, sleepAdded.enteredSleepHours()!!, 0.0)

        val moodAdded = sleepAdded.copy(sleepHours = DailyHealthLog.sleepToStore(sleepAdded.sleepHours!!, false))
        assertEquals(MaternalMood.SERENE, moodAdded.parsedMood())
        assertEquals(7.5, moodAdded.enteredSleepHours()!!, 0.0)
    }

    @Test
    fun everyLikelySleepValueKeepsItsMood() {
        for (quarterHours in 1..95) {
            val hours = quarterHours / 4.0
            listOf(true, false).forEach { placeholder ->
                val log = DailyHealthLog(sleepHours = DailyHealthLog.sleepToStore(hours, placeholder), mood = "SERENE")
                assertEquals("$hours", placeholder, log.hasPlaceholderMood())
                assertEquals(hours, log.enteredSleepHours()!!, 0.0)
            }
        }
    }
}
