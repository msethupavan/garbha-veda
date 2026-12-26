package com.example

import com.example.data.model.KickDraft
import com.example.data.model.KickStrength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KickDraftTest {
    private val start = 1_800_000_000_000L
    private val minute = 60_000L
    private val hour = 60 * minute

    @Test
    fun savedDraftComesBackUnchanged() {
        val draft = KickDraft().withKick(start).withKick(start + minute)
            .copy(strength = KickStrength.LIVELY, note = "after lunch | lying down\nleft side")
        assertEquals(draft, KickDraft.decode(draft.encode()))
        assertEquals(KickDraft(), KickDraft.decode(KickDraft().encode()))
    }

    @Test
    fun missingOrBrokenDraftIsEmpty() {
        listOf(null, "", "nonsense", "x|1,2|STEADY|", "5|6").forEach {
            assertEquals(KickDraft(), KickDraft.decode(it))
        }
    }

    @Test
    fun undoingEveryKickEndsTheCount() {
        val one = KickDraft().withKick(start)
        assertEquals(start, one.withKick(start + 5).withoutLastKick().startedAtMillis)
        val none = one.withoutLastKick()
        assertFalse(none.isActive)
        assertEquals(0L, none.startedAtMillis)
        assertEquals(start + hour, none.withKick(start + hour).startedAtMillis)
    }

    @Test
    fun runningCountIsTimedToNow() {
        val draft = KickDraft().withKick(start).withKick(start + minute)
        assertEquals(600L, draft.elapsedSeconds(start + 10 * minute))
        assertFalse(draft.isLeftOver(start + 4 * hour))
    }

    @Test
    fun leftOverCountEndsAtItsLastKick() {
        val draft = KickDraft().withKick(start).withKick(start + 20 * minute)
        val nextDay = start + 24 * hour
        assertTrue(draft.isLeftOver(nextDay))
        assertEquals(start + 20 * minute, draft.endMillis(nextDay))
        assertEquals(1200L, draft.elapsedSeconds(nextDay))
    }
}
