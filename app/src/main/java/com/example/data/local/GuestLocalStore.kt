package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.CalmSoundCue
import com.example.data.model.CareReminder
import com.example.data.model.DailyHealthLog
import com.example.data.model.DoctorAppointment
import com.example.data.model.KickSession
import com.example.data.model.KickStrength
import com.example.data.model.MilestoneCategory
import com.example.data.model.MilestoneNote
import com.example.data.model.ParentRole
import com.example.data.model.PartnerCareTask
import com.example.data.model.PartnerTaskCategory
import com.example.data.model.PregnancyJourney
import com.example.data.model.PrenatalTablet
import com.example.data.model.ReminderCategory
import com.example.data.model.TabletMealTiming
import com.example.data.model.TaskAssignee
import com.example.data.model.UserProfile
import com.example.data.model.defaultDueDateEpochDay
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight on-device persistence for Guest Mode using Android SharedPreferences + org.json.
 * Keeps local-only user data safe across app restarts without touching Firestore or adding dependencies.
 */
class GuestLocalStore(context: Context) {

    private val kickDrafts = KickDraftStore(context)
    private val doctorContacts = DoctorContactStore(context)
    private val babyCards = BabyCardStore(context)

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasSavedJourney(): Boolean = prefs.contains(KEY_JOURNEY)

    fun isGuestSessionActive(): Boolean = prefs.getBoolean(KEY_GUEST_ACTIVE, false)

    fun setGuestSessionActive(active: Boolean) {
        prefs.edit().putBoolean(KEY_GUEST_ACTIVE, active).apply()
    }

    fun saveProfile(profile: UserProfile) {
        val obj = JSONObject().apply {
            put("id", profile.id)
            put("userId", profile.userId)
            put("displayName", profile.displayName)
            put("role", profile.role)
            put("journeyId", profile.journeyId ?: "guest_local")
            put("calmSoundEnabled", profile.calmSoundEnabled)
            put("warmHapticsEnabled", profile.warmHapticsEnabled)
            put("dailyScreenFreeGoalMins", profile.dailyScreenFreeGoalMins)
        }
        prefs.edit().putString(KEY_PROFILE, obj.toString()).apply()
    }

    fun loadProfile(): UserProfile? {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            UserProfile(
                id = obj.optString("id", "guest"),
                userId = obj.optString("userId", "guest"),
                displayName = obj.optString("displayName", "Maa (Guest)"),
                role = obj.optString("role", ParentRole.MOTHER.name),
                journeyId = obj.optString("journeyId", "guest_local"),
                calmSoundEnabled = obj.optBoolean("calmSoundEnabled", true),
                warmHapticsEnabled = obj.optBoolean("warmHapticsEnabled", true),
                dailyScreenFreeGoalMins = obj.optLong("dailyScreenFreeGoalMins", 45L)
            )
        }.getOrNull()
    }

    fun saveJourney(journey: PregnancyJourney) {
        val obj = JSONObject().apply {
            put("id", journey.id)
            put("creatorUid", journey.creatorUid)
            put("motherName", journey.motherName)
            put("fatherName", journey.fatherName)
            put("motherCalled", journey.motherCalled)
            put("fatherCalled", journey.fatherCalled)
            put("babyNickname", journey.babyNickname)
            put("dueDateEpochDay", journey.dueDateEpochDay)
            put("inviteCode", journey.inviteCode)
            put("latestBlessing", journey.latestBlessing)
            put("latestBlessingFrom", journey.latestBlessingFrom)
            put("triviaScore", journey.triviaScore)
            put("completedStoriesCount", journey.completedStoriesCount)
            put("screenFreeMinutesTotal", journey.screenFreeMinutesTotal)
        }
        prefs.edit().putString(KEY_JOURNEY, obj.toString()).apply()
    }

    fun loadJourney(): PregnancyJourney? {
        val raw = prefs.getString(KEY_JOURNEY, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            PregnancyJourney(
                id = obj.optString("id", "guest_local"),
                creatorUid = obj.optString("creatorUid", "guest"),
                memberUids = listOf("guest"),
                motherName = obj.optString("motherName", "Maa (Guest)"),
                fatherName = obj.optString("fatherName", ""),
                motherCalled = obj.optString("motherCalled", ""),
                fatherCalled = obj.optString("fatherCalled", ""),
                babyNickname = obj.optString("babyNickname", "Little Lotus"),
                dueDateEpochDay = obj.optLong("dueDateEpochDay", defaultDueDateEpochDay()),
                inviteCode = obj.optString("inviteCode", "GUEST"),
                latestBlessing = obj.optString("latestBlessing", ""),
                latestBlessingFrom = obj.optString("latestBlessingFrom", "Garbha Veda"),
                triviaScore = obj.optLong("triviaScore", 0L),
                completedStoriesCount = obj.optLong("completedStoriesCount", 0L),
                screenFreeMinutesTotal = obj.optLong("screenFreeMinutesTotal", 0L)
            )
        }.getOrNull()
    }

    fun saveHealthLogs(logs: List<DailyHealthLog>) {
        val arr = JSONArray()
        logs.forEach { log ->
            arr.put(JSONObject().apply {
                put("id", log.id)
                put("dateKey", log.dateKey)
                put("waterGlasses", log.waterGlasses)
                put("kickCount", log.kickCount)
                if (log.sleepHours != null) put("sleepHours", log.sleepHours)
                if (log.mood != null) put("mood", log.mood)
                put("vitaminsTaken", log.vitaminsTaken)
                put("screenFreeMinutes", log.screenFreeMinutes)
                if (log.weightKg != null) put("weightKg", log.weightKg)
                if (log.bloodPressure != null) put("bloodPressure", log.bloodPressure)
                put("takenTabletNames", JSONArray(log.takenTabletNames))
                put("completedRoutineTitles", JSONArray(log.completedRoutineTitles))
            })
        }
        prefs.edit().putString(KEY_HEALTH_LOGS, arr.toString()).apply()
    }

    fun loadHealthLogs(): List<DailyHealthLog>? {
        val raw = prefs.getString(KEY_HEALTH_LOGS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                DailyHealthLog(
                    id = obj.optString("id"),
                    journeyId = "guest_local",
                    memberUids = listOf("guest"),
                    dateKey = obj.optString("dateKey"),
                    waterGlasses = obj.optLong("waterGlasses", 0L),
                    kickCount = obj.optLong("kickCount", 0L),
                    sleepHours = if (obj.has("sleepHours")) obj.optDouble("sleepHours") else null,
                    mood = if (obj.has("mood")) obj.optString("mood") else null,
                    vitaminsTaken = obj.optBoolean("vitaminsTaken", false),
                    screenFreeMinutes = obj.optLong("screenFreeMinutes", 0L),
                    weightKg = if (obj.has("weightKg") && !obj.isNull("weightKg")) obj.optDouble("weightKg") else null,
                    bloodPressure = if (obj.has("bloodPressure") && !obj.isNull("bloodPressure")) obj.optString("bloodPressure") else null,
                    takenTabletNames = obj.optJSONArray("takenTabletNames").toStringList(),
                    completedRoutineTitles = obj.optJSONArray("completedRoutineTitles").toStringList(),
                    updatedByUid = "guest"
                )
            }
        }.getOrNull()
    }

    fun saveTablets(tablets: List<PrenatalTablet>) {
        val arr = JSONArray()
        tablets.forEach { tab ->
            arr.put(JSONObject().apply {
                put("id", tab.id)
                put("name", tab.name)
                put("dosage", tab.dosage)
                put("mealTiming", tab.mealTiming)
                put("timeLabel", tab.timeLabel)
                put("hourOfDay", tab.hourOfDay)
                put("minuteOfHour", tab.minuteOfHour)
                put("notes", tab.notes)
                put("soundCue", tab.soundCue)
                put("reminderEnabled", tab.reminderEnabled)
                put("lastTakenDate", tab.lastTakenDate)
            })
        }
        prefs.edit().putString(KEY_TABLETS, arr.toString()).apply()
    }

    fun loadTablets(): List<PrenatalTablet>? {
        val raw = prefs.getString(KEY_TABLETS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                PrenatalTablet(
                    id = obj.optString("id"),
                    journeyId = "guest_local",
                    name = obj.optString("name"),
                    dosage = obj.optString("dosage", "1 tablet"),
                    mealTiming = obj.optString("mealTiming", TabletMealTiming.AFTER_MEAL.name),
                    timeLabel = obj.optString("timeLabel", "08:30 AM"),
                    hourOfDay = obj.optLong("hourOfDay", 8L),
                    minuteOfHour = obj.optLong("minuteOfHour", 30L),
                    notes = obj.optString("notes", ""),
                    soundCue = obj.optString("soundCue", CalmSoundCue.CHIMES.name),
                    reminderEnabled = obj.optBoolean("reminderEnabled", true),
                    lastTakenDate = obj.optString("lastTakenDate", "")
                )
            }
        }.getOrNull()
    }

    fun saveReminders(reminders: List<CareReminder>) {
        val arr = JSONArray()
        reminders.forEach { rem ->
            arr.put(JSONObject().apply {
                put("id", rem.id)
                put("title", rem.title)
                put("timeLabel", rem.timeLabel)
                put("hourOfDay", rem.hourOfDay)
                put("minuteOfHour", rem.minuteOfHour)
                put("category", rem.category)
                put("lastCompletedDate", rem.lastCompletedDate)
                put("completedByName", rem.completedByName)
                put("completedByRole", rem.completedByRole)
                put("soundCue", rem.soundCue)
                put("enabled", rem.enabled)
            })
        }
        prefs.edit().putString(KEY_REMINDERS, arr.toString()).apply()
    }

    fun loadReminders(): List<CareReminder>? {
        val raw = prefs.getString(KEY_REMINDERS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                CareReminder(
                    id = obj.optString("id"),
                    journeyId = "guest_local",
                    title = obj.optString("title"),
                    timeLabel = obj.optString("timeLabel", "08:00 AM"),
                    hourOfDay = obj.optLong("hourOfDay", 8L),
                    minuteOfHour = obj.optLong("minuteOfHour", 0L),
                    category = obj.optString("category", ReminderCategory.MINDFUL.name),
                    lastCompletedDate = obj.optString("lastCompletedDate", ""),
                    completedByName = obj.optString("completedByName", ""),
                    completedByRole = obj.optString("completedByRole", ""),
                    soundCue = obj.optString("soundCue", CalmSoundCue.CHIMES.name),
                    enabled = obj.optBoolean("enabled", true)
                )
            }
        }.getOrNull()
    }

    fun saveAppointments(appointments: List<DoctorAppointment>) {
        val arr = JSONArray()
        appointments.forEach { appt ->
            arr.put(JSONObject().apply {
                put("id", appt.id)
                put("title", appt.title)
                put("doctorName", appt.doctorName)
                put("clinicLocation", appt.clinicLocation)
                put("dateText", appt.dateText)
                put("timeText", appt.timeText)
                put("epochMillis", appt.epochMillis)
                put("notes", appt.notes)
                put("completed", appt.completed)
            })
        }
        prefs.edit().putString(KEY_APPOINTMENTS, arr.toString()).apply()
    }

    fun loadAppointments(): List<DoctorAppointment>? {
        val raw = prefs.getString(KEY_APPOINTMENTS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                DoctorAppointment(
                    id = obj.optString("id"),
                    journeyId = "guest_local",
                    title = obj.optString("title"),
                    doctorName = obj.optString("doctorName", ""),
                    clinicLocation = obj.optString("clinicLocation", ""),
                    dateText = obj.optString("dateText", ""),
                    timeText = obj.optString("timeText", ""),
                    epochMillis = obj.optLong("epochMillis", 0L),
                    notes = obj.optString("notes", ""),
                    completed = obj.optBoolean("completed", false)
                )
            }
        }.getOrNull()
    }

    fun saveMilestones(milestones: List<MilestoneNote>) {
        val arr = JSONArray()
        milestones.forEach { note ->
            arr.put(JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("pregnancyWeek", note.pregnancyWeek)
                put("category", note.category)
                put("authorName", note.authorName)
                put("authorRole", note.authorRole)
                put("completed", note.completed)
                put("completedByName", note.completedByName)
                put("completedByRole", note.completedByRole)
            })
        }
        prefs.edit().putString(KEY_MILESTONES, arr.toString()).apply()
    }

    fun loadMilestones(): List<MilestoneNote>? {
        val raw = prefs.getString(KEY_MILESTONES, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                MilestoneNote(
                    id = obj.optString("id"),
                    journeyId = "guest_local",
                    title = obj.optString("title"),
                    content = obj.optString("content", ""),
                    pregnancyWeek = obj.optLong("pregnancyWeek", 16L),
                    category = obj.optString("category", MilestoneCategory.LETTER.name),
                    authorUid = "guest",
                    authorName = obj.optString("authorName", "Maa (Guest)"),
                    authorRole = obj.optString("authorRole", ParentRole.MOTHER.name),
                    completed = obj.optBoolean("completed", false),
                    completedByName = obj.optString("completedByName", ""),
                    completedByRole = obj.optString("completedByRole", "")
                )
            }
        }.getOrNull()
    }

    fun savePartnerTasks(tasks: List<PartnerCareTask>) {
        val arr = JSONArray()
        tasks.forEach { task ->
            arr.put(JSONObject().apply {
                put("id", task.id)
                put("title", task.title)
                put("category", task.category)
                put("note", task.note)
                put("completed", task.completed)
                put("assignee", task.assignee)
                put("completedByName", task.completedByName)
                put("completedByRole", task.completedByRole)
            })
        }
        prefs.edit().putString(KEY_PARTNER_TASKS, arr.toString()).apply()
    }

    fun loadPartnerTasks(): List<PartnerCareTask>? {
        val raw = prefs.getString(KEY_PARTNER_TASKS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                PartnerCareTask(
                    id = obj.optString("id"),
                    journeyId = "guest_local",
                    title = obj.optString("title"),
                    category = obj.optString("category", PartnerTaskCategory.DAILY_CARE.name),
                    note = obj.optString("note", ""),
                    completed = obj.optBoolean("completed", false),
                    assignee = obj.optString("assignee", TaskAssignee.BOTH.name),
                    completedByName = obj.optString("completedByName", ""),
                    completedByRole = obj.optString("completedByRole", "")
                )
            }
        }.getOrNull()
    }

    fun saveKickSessions(sessions: List<KickSession>) {
        val arr = JSONArray()
        sessions.forEach { session ->
            arr.put(JSONObject().apply {
                put("id", session.id)
                put("dateKey", session.dateKey)
                put("startedAtMillis", session.startedAtMillis)
                put("endedAtMillis", session.endedAtMillis)
                put("durationSeconds", session.durationSeconds)
                put("kickCount", session.kickCount)
                put("kickTimestampsMillis", JSONArray(session.kickTimestampsMillis))
                put("targetReached", session.targetReached)
                put("strength", session.strength)
                put("note", session.note)
                put("recordedByName", session.recordedByName)
            })
        }
        prefs.edit().putString(KEY_KICK_SESSIONS, arr.toString()).apply()
    }

    fun loadKickSessions(): List<KickSession>? {
        val raw = prefs.getString(KEY_KICK_SESSIONS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val tsArr = obj.optJSONArray("kickTimestampsMillis")
                val timestamps = if (tsArr != null) {
                    List(tsArr.length()) { idx -> tsArr.optLong(idx, 0L) }.filter { it > 0L }
                } else {
                    emptyList()
                }
                KickSession(
                    id = obj.optString("id"),
                    journeyId = "guest_local",
                    memberUids = listOf("guest"),
                    dateKey = obj.optString("dateKey"),
                    startedAtMillis = obj.optLong("startedAtMillis", 0L),
                    endedAtMillis = obj.optLong("endedAtMillis", 0L),
                    durationSeconds = obj.optLong("durationSeconds", 0L),
                    kickCount = obj.optLong("kickCount", 0L),
                    kickTimestampsMillis = timestamps,
                    targetReached = obj.optBoolean("targetReached", false),
                    strength = obj.optString("strength", KickStrength.STEADY.name),
                    note = obj.optString("note", ""),
                    recordedByUid = "guest",
                    recordedByName = obj.optString("recordedByName", "Maa (Guest)")
                )
            }
        }.getOrNull()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
        kickDrafts.clear(GUEST_USER_ID)
        doctorContacts.clear(GUEST_USER_ID)
        babyCards.clear(GUEST_USER_ID)
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { optString(it) }.filter { it.isNotBlank() }
    }

    companion object {
        private const val PREFS_NAME = "garbha_veda_guest_store"
        private const val GUEST_USER_ID = "guest"
        private const val KEY_GUEST_ACTIVE = "guest_session_active"
        private const val KEY_PROFILE = "guest_profile"
        private const val KEY_JOURNEY = "guest_journey"
        private const val KEY_HEALTH_LOGS = "guest_health_logs"
        private const val KEY_TABLETS = "guest_tablets"
        private const val KEY_REMINDERS = "guest_reminders"
        private const val KEY_APPOINTMENTS = "guest_appointments"
        private const val KEY_MILESTONES = "guest_milestones"
        private const val KEY_PARTNER_TASKS = "guest_partner_tasks"
        private const val KEY_KICK_SESSIONS = "guest_kick_sessions"
    }
}
