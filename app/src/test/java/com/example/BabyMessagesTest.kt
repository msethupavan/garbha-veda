package com.example

import com.example.data.model.BabyMessages
import com.example.data.model.BabyTopic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BabyMessagesTest {
    private val due = 20_800L

    private fun onDay(week: Int, day: Int = 0) = BabyMessages.forDay(due, due - 280 + week * 7 + day)

    @Test
    fun everyWeekHasSevenMessages() {
        assertEquals((40 - 4 + 1) * 7, BabyMessages.all.size)
        assertTrue(BabyMessages.all.none { it.hello.isBlank() || it.words.isBlank() || it.activity.isBlank() })
        assertEquals(BabyMessages.all.size, BabyMessages.all.map { it.hello }.toSet().size)
    }

    @Test
    fun messagesMatchTheWeek() {
        assertEquals("Hi Maa! I have just arrived.", onDay(4)?.hello)
        assertEquals("We are halfway!", onDay(20)?.hello)
        assertEquals("A test for sugar.", onDay(24, 4)?.hello)
        assertEquals("Sleep on your side.", onDay(28, 6)?.hello)
        assertEquals("Any day now, Maa!", onDay(40)?.hello)
    }

    @Test
    fun everyDayUpToTwoWeeksAfterTheDueDateIsNew() {
        val messages = (due - 252..BabyMessages.lastEpochDay(due)).map { BabyMessages.forDay(due, it)!! }
        messages.zipWithNext().forEach { (one, next) -> assertNotEquals(one, next) }
        messages.forEachIndexed { i, it -> assertEquals(BabyTopic.entries[i % 7], it.topic) }
    }

    @Test
    fun babyStopsWritingTwoWeeksAfterTheDueDate() {
        assertEquals(onDay(40, 6), onDay(41, 6))
        assertNull(onDay(42))
    }

    @Test
    fun aVeryEarlyDateStillHasAMessage() {
        assertEquals(onDay(4), onDay(2))
    }

    @Test
    fun eachParentGetsOnlyTheirOwnMessages() {
        for (day in due - 252..BabyMessages.lastEpochDay(due)) {
            val mother = BabyMessages.forMother(due, day)!!
            assertTrue(mother.topic != BabyTopic.FATHER)
            assertTrue(listOf(mother.hello, mother.words, mother.activity).none { it.startsWith("Paa") })
            assertEquals(BabyMessages.forDay(due, day)!!.topic == BabyTopic.FATHER, BabyMessages.forFather(due, day) != null)
        }
        assertEquals("A message for Paa.", BabyMessages.forFather(due, due - 280 + 4 * 7 + 5)?.hello)
        assertNull(BabyMessages.forMother(due, due + 14))
    }

    @Test
    fun lovingNotesAreAllDifferent() {
        assertEquals(12, BabyMessages.lovingNotes.toSet().size)
    }
}
