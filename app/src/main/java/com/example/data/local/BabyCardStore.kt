package com.example.data.local

import android.content.Context

data class BabyCardPrefs(
    val shown: Boolean = true,
    /** Off until she turns it on. */
    val morningReminder: Boolean = false,
    /** The last day whose message was opened, so the lotus stays open for the rest of that day. */
    val openedEpochDay: Long = -1L
)

/** Choices for baby's daily message. They belong to this phone only. */
class BabyCardStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(userId: String): BabyCardPrefs = BabyCardPrefs(
        shown = prefs.getBoolean("${userId}_shown", true),
        morningReminder = prefs.getBoolean("${userId}_reminder", false),
        openedEpochDay = prefs.getLong("${userId}_opened", -1L)
    )

    fun save(userId: String, card: BabyCardPrefs) {
        prefs.edit()
            .putBoolean("${userId}_shown", card.shown)
            .putBoolean("${userId}_reminder", card.morningReminder)
            .putLong("${userId}_opened", card.openedEpochDay)
            .apply()
    }

    fun clear(userId: String) {
        prefs.edit().remove("${userId}_shown").remove("${userId}_reminder").remove("${userId}_opened").apply()
    }

    private companion object {
        const val PREFS_NAME = "garbha_veda_baby_card"
    }
}
