package com.example.wellness

import android.content.Context
import com.example.data.local.BabyCardPrefs
import com.example.data.model.BabyMessages

private const val MORNING_HOUR = 9
private val requestCode = "baby_daily_message".hashCode()

/** Sets, moves or removes the morning reminder to match [card]. It ends by itself after the due date. */
internal fun syncBabyReminder(
    context: Context,
    card: BabyCardPrefs,
    dueDateEpochDay: Long,
    title: String,
    body: String
) {
    val alarm = CalmAlarm(
        requestCode = requestCode,
        group = AlarmGroup.BABY,
        title = title,
        body = body,
        hourOfDay = MORNING_HOUR,
        minuteOfHour = 0,
        lastEpochDay = BabyMessages.lastEpochDay(dueDateEpochDay)
    )
    CalmReminderScheduler.syncSavedAlarms(
        context,
        AlarmGroup.BABY,
        if (card.shown && card.morningReminder) listOf(alarm) else emptyList(),
        startNew = true
    )
}
