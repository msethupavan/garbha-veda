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
}
