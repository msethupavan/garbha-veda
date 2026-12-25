package com.example.wellness

import android.content.Context
import com.example.data.model.PrenatalTablet
import com.example.data.model.meal
import com.example.data.model.minuteOfDay
import com.example.data.model.ownNotes
import com.example.data.model.whenToTake

private fun mealRequestCode(minuteOfDay: Int): Int = "tablets_at_$minuteOfDay".hashCode()

/** Versions up to 6.0 set one alarm for each tablet, under this code. */
private fun oldTabletRequestCode(key: String): Int = "tablet_$key".hashCode()

/** One alarm for each time of day, listing every tablet due then. */
internal fun tabletMealAlarms(tablets: List<PrenatalTablet>): List<CalmAlarm> =
    tablets.filter { it.reminderEnabled }
        .groupBy { it.minuteOfDay() }
        .map { (minuteOfDay, due) ->
            CalmAlarm(
                requestCode = mealRequestCode(minuteOfDay),
                group = AlarmGroup.TABLET,
                title = due.first().meal().reminderTitle,
                body = due.joinToString("\n") { tablet ->
                    val note = tablet.ownNotes()
                    "${tablet.name} (${tablet.dosage}) • ${tablet.whenToTake()}" +
                        if (note.isNotBlank()) " • $note" else ""
                },
                hourOfDay = minuteOfDay / 60,
                minuteOfHour = minuteOfDay % 60
            )
        }

/**
 * Brings this phone's tablet alarms in line with [tablets], and replaces the older one-per-tablet
 * alarms. Unless [startNew] is set, a phone that has never had tablet alarms stays silent.
 */
internal fun syncTabletAlarms(context: Context, tablets: List<PrenatalTablet>, startNew: Boolean) {
    val oldCodes = tablets.flatMap {
        listOf(
            oldTabletRequestCode(it.id),
            oldTabletRequestCode("${it.name}_${it.hourOfDay}_${it.minuteOfHour}")
        )
    }
    val alreadyUsed = CalmReminderScheduler.hasAlarms(context, AlarmGroup.TABLET, oldCodes)
    CalmReminderScheduler.syncSavedAlarms(
        context, AlarmGroup.TABLET, tabletMealAlarms(tablets), startNew = startNew || alreadyUsed
    )
    oldCodes.forEach { CalmReminderScheduler.cancelReminder(context, it) }
}
