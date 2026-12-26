package com.example.wellness

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.GuestLocalStore
import com.example.data.model.currentUtcEpochDay
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONObject
import java.util.Calendar

enum class AlarmGroup { CARE, TABLET, BABY }

/** One daily alarm, as saved on the device so it can be set again after a reboot. */
data class CalmAlarm(
    val requestCode: Int,
    val group: AlarmGroup,
    val title: String,
    val body: String,
    val hourOfDay: Int,
    val minuteOfHour: Int,
    /** After this day the alarm stops by itself. Null means it goes on. */
    val lastEpochDay: Long? = null
)

object CalmReminderScheduler {
    const val CHANNEL_ID = "garbha_veda_calm_chimes"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_NOTIF_ID = "extra_notif_id"
    const val EXTRA_LAST_DAY = "extra_last_day"

    // Excluded from cloud backup in res/xml: these alarms belong to this device only.
    private const val ALARM_PREFS = "garbha_veda_alarms"
    private const val GUEST_OWNER = "guest"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = mgr.getNotificationChannel(CHANNEL_ID)
            if (existing != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.calm_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.calm_channel_description)
                // Gentle wave vibration instead of harsh buzzing, and silent system beep
                // so in-app calm nature sounds take precedence
                setSound(null, null)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 60, 140, 50, 160, 40)
            }
            mgr.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    /**
     * Android drops alarms when the phone restarts, so each one is also saved for
     * [restoreAfterReboot].
     */
    fun scheduleDailyCalmReminder(
        context: Context,
        requestCode: Int,
        title: String,
        body: String,
        hourOfDay: Int,
        minuteOfHour: Int,
        group: AlarmGroup,
        lastEpochDay: Long? = null
    ) {
        saveAlarm(context, CalmAlarm(requestCode, group, title, body, hourOfDay, minuteOfHour, lastEpochDay))
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, CalmReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIF_ID, requestCode)
            if (lastEpochDay != null) putExtra(EXTRA_LAST_DAY, lastEpochDay)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay.coerceIn(0, 23))
            set(Calendar.MINUTE, minuteOfHour.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        try {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        } catch (_: SecurityException) {
            // Safe fallback if OS restricts alarms
        }
    }

    fun cancelReminder(context: Context, requestCode: Int) {
        alarmPrefs(context).edit().remove(requestCode.toString()).apply()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = existingPendingIntent(context, requestCode) ?: return
        alarmManager.cancel(pendingIntent)
        // Also drop the intent itself, so existingPendingIntent() only finds live alarms
        pendingIntent.cancel()
    }

    /** Sets the saved alarms again for whoever is still using the app on this device. */
    fun restoreAfterReboot(context: Context) {
        val owner = currentOwner(context) ?: return
        savedAlarms(context).values
            .filter { it.owner == owner }
            .forEach { schedule(context, it.alarm) }
    }

    /**
     * Brings saved alarms in line with the reminders currently switched on in [group]: drops ones
     * deleted or switched off elsewhere (e.g. by the partner), and picks up changes and alarms set
     * before alarms were saved. Unless [startNew] is set, never starts an alarm the user has not
     * already had on this device.
     *
     * Only call this with a loaded, non-empty list; an empty one may just mean "still loading".
     */
    fun syncSavedAlarms(
        context: Context,
        group: AlarmGroup,
        active: List<CalmAlarm>,
        startNew: Boolean = false
    ) {
        val owner = currentOwner(context) ?: return
        val saved = savedAlarms(context)
        val activeCodes = active.map { it.requestCode }.toSet()
        saved.values
            .filter { it.alarm.group == group && it.alarm.requestCode !in activeCodes }
            .forEach { cancelReminder(context, it.alarm.requestCode) }

        active.forEach { alarm ->
            val savedAlarm = saved[alarm.requestCode]
            val isSet = existingPendingIntent(context, alarm.requestCode) != null
            val neverSet = savedAlarm == null && !isSet
            val upToDate = savedAlarm == SavedAlarm(owner, alarm) && isSet
            if ((startNew || !neverSet) && !upToDate) schedule(context, alarm)
        }
    }

    /** True if this device has alarms in [group], saved or set earlier under one of [oldCodes]. */
    fun hasAlarms(context: Context, group: AlarmGroup, oldCodes: List<Int>): Boolean {
        val owner = currentOwner(context) ?: return false
        return savedAlarms(context).values.any { it.owner == owner && it.alarm.group == group } ||
            oldCodes.any { existingPendingIntent(context, it) != null }
    }

    private fun schedule(context: Context, alarm: CalmAlarm) = scheduleDailyCalmReminder(
        context = context,
        requestCode = alarm.requestCode,
        title = alarm.title,
        body = alarm.body,
        hourOfDay = alarm.hourOfDay,
        minuteOfHour = alarm.minuteOfHour,
        group = alarm.group,
        lastEpochDay = alarm.lastEpochDay
    )

    private fun existingPendingIntent(context: Context, requestCode: Int): PendingIntent? =
        PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, CalmReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )

    private data class SavedAlarm(val owner: String, val alarm: CalmAlarm)

    private fun alarmPrefs(context: Context) =
        context.applicationContext.getSharedPreferences(ALARM_PREFS, Context.MODE_PRIVATE)

    private fun currentOwner(context: Context): String? =
        Firebase.auth.currentUser?.uid
            ?: GUEST_OWNER.takeIf { GuestLocalStore(context).isGuestSessionActive() }

    private fun saveAlarm(context: Context, alarm: CalmAlarm) {
        val owner = currentOwner(context) ?: return
        val json = JSONObject()
            .put("owner", owner)
            .put("group", alarm.group.name)
            .put("title", alarm.title)
            .put("body", alarm.body)
            .put("hour", alarm.hourOfDay)
            .put("minute", alarm.minuteOfHour)
            .putOpt("lastDay", alarm.lastEpochDay)
        alarmPrefs(context).edit().putString(alarm.requestCode.toString(), json.toString()).apply()
    }

    private fun savedAlarms(context: Context): Map<Int, SavedAlarm> =
        alarmPrefs(context).all.mapNotNull { (key, value) ->
            runCatching {
                val json = JSONObject(value as String)
                val alarm = CalmAlarm(
                    requestCode = key.toInt(),
                    group = AlarmGroup.valueOf(json.getString("group")),
                    title = json.getString("title"),
                    body = json.getString("body"),
                    hourOfDay = json.getInt("hour"),
                    minuteOfHour = json.getInt("minute"),
                    lastEpochDay = if (json.has("lastDay")) json.getLong("lastDay") else null
                )
                alarm.requestCode to SavedAlarm(json.getString("owner"), alarm)
            }.getOrNull()
        }.toMap()
}

class CalmReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CalmReminderScheduler.restoreAfterReboot(context)
        }
    }
}

class CalmReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (currentUtcEpochDay() > intent.getLongExtra(CalmReminderScheduler.EXTRA_LAST_DAY, Long.MAX_VALUE)) {
            CalmReminderScheduler.cancelReminder(
                context, intent.getIntExtra(CalmReminderScheduler.EXTRA_NOTIF_ID, 1001)
            )
            return
        }
        if (!CalmReminderScheduler.hasNotificationPermission(context)) return
        CalmReminderScheduler.ensureChannel(context)
        val title = intent.getStringExtra(CalmReminderScheduler.EXTRA_TITLE) ?: "Garbha Veda Gentle Pause"
        val body = intent.getStringExtra(CalmReminderScheduler.EXTRA_BODY)
            ?: "Take a slow breath, sip warm water, and rest your eyes."
        val notifId = intent.getIntExtra(CalmReminderScheduler.EXTRA_NOTIF_ID, 1001)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CalmReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notif_lotus)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setSilent(false)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        mgr?.notify(notifId, notification)
    }
}
