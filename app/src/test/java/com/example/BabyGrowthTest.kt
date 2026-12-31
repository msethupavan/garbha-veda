package com.example

import com.example.data.model.GarbhaContentCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BabyGrowthTest {
    private val weeks = (4..40).map { GarbhaContentCatalog.growthForWeek(it) }

    private fun grams(weight: String): Double {
        val number = weight.filter { it.isDigit() || it == '.' }.toDouble()
        return if (weight.endsWith("kg")) number * 1000 else number
    }

    @Test
    fun everyWeekHasItsOwnPictureAndNews() {
        assertEquals((4..40).toList(), weeks.map { it.week })
        assertEquals(37, weeks.map { it.sizeMetaphor }.toSet().size)
        assertEquals(37, weeks.map { it.babyHighlight }.toSet().size)
    }

    @Test
    fun babyNeverShrinks() {
        weeks.zipWithNext().forEach { (now, next) ->
            assertTrue("length in week ${next.week}", next.lengthCm.removeSuffix(" cm").toDouble() > now.lengthCm.removeSuffix(" cm").toDouble())
            assertTrue("weight in week ${next.week}", grams(next.weightGrams) >= grams(now.weightGrams))
        }
    }

    @Test
    fun weeksOutsideTheRangeUseTheNearest() {
        assertEquals(4, GarbhaContentCatalog.growthForWeek(1).week)
        assertEquals(40, GarbhaContentCatalog.growthForWeek(42).week)
    }
}
