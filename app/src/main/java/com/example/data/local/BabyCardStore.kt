package com.example.data.local

import android.content.Context
import com.example.data.model.ParentRole

data class BabyCardPrefs(
    val shown: Boolean = true,
    /** Off until it is turned on in Settings. */
    val morningReminder: Boolean = false,
    /** The last day baby's message was opened, so the lotus stays open for the rest of that day. */
    val openedEpochDay: Long = -1L,
    /** The last day each parent finished reading on this phone. */
    val motherReadDay: Long = -1L,
    val fatherReadDay: Long = -1L,
    /** How many times the lines were changed on [skipDay]. */
    val skipDay: Long = -1L,
    val skips: Int = 0
) {
    fun readDay(role: ParentRole): Long = if (role == ParentRole.MOTHER) motherReadDay else fatherReadDay

    fun withRead(role: ParentRole, day: Long): BabyCardPrefs =
        if (role == ParentRole.MOTHER) copy(motherReadDay = day) else copy(fatherReadDay = day)

    fun skipsOn(day: Long): Int = if (skipDay == day) skips else 0

    fun withSkip(day: Long): BabyCardPrefs = copy(skipDay = day, skips = skipsOn(day) + 1)
}

/** Choices for baby's messages and "Read to baby". They belong to this phone only. */
class BabyCardStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(userId: String): BabyCardPrefs = BabyCardPrefs(
        shown = prefs.getBoolean("${userId}_shown", true),
        morningReminder = prefs.getBoolean("${userId}_reminder", false),
        openedEpochDay = prefs.getLong("${userId}_opened", -1L),
        motherReadDay = prefs.getLong("${userId}_mother_read", -1L),
        fatherReadDay = prefs.getLong("${userId}_father_read", -1L),
        skipDay = prefs.getLong("${userId}_skip_day", -1L),
        skips = prefs.getInt("${userId}_skips", 0)
    )

    fun save(userId: String, card: BabyCardPrefs) {
        prefs.edit()
            .putBoolean("${userId}_shown", card.shown)
            .putBoolean("${userId}_reminder", card.morningReminder)
            .putLong("${userId}_opened", card.openedEpochDay)
            .putLong("${userId}_mother_read", card.motherReadDay)
            .putLong("${userId}_father_read", card.fatherReadDay)
            .putLong("${userId}_skip_day", card.skipDay)
            .putInt("${userId}_skips", card.skips)
            .apply()
    }

    fun clear(userId: String) {
        val edit = prefs.edit()
        listOf("shown", "reminder", "opened", "mother_read", "father_read", "skip_day", "skips")
            .forEach { edit.remove("${userId}_$it") }
        edit.apply()
    }

    private companion object {
        const val PREFS_NAME = "garbha_veda_baby_card"
    }
}
