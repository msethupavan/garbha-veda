package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.min

enum class ParentRole(val label: String, val sanskritTitle: String) {
    MOTHER("Mother", "Maa"),
    FATHER("Father", "Paa");

    companion object {
        fun fromRaw(raw: String?): ParentRole =
            entries.firstOrNull { it.name == raw } ?: MOTHER
    }
}

enum class MaternalMood(val label: String, val guidance: String) {
    SERENE("Serene", "Your calm breath wraps your little one in warmth."),
    JOYFUL("Joyful", "Joyful hormones flow gently to your growing baby."),
    GRATEFUL("Grateful", "Gratitude nurtures sattvic peace in mind and body."),
    TIRED("Tired", "Rest deeply — building a tiny life takes sacred energy."),
    RESTLESS("Restless", "Try 5 minutes of Lotus Breath with warm rain sounds.");

    companion object {
        /** Null when she has not chosen a mood. */
        fun fromRaw(raw: String?): MaternalMood? = entries.firstOrNull { it.name == raw }
    }
}

enum class ReminderCategory(val label: String) {
    NUTRITION("Nutrition"),
    VITAMIN("Vitamins"),
    MINDFUL("Garbha Sanskar"),
    MOVEMENT("Gentle Walk"),
    REST("Eyes Rest");

    companion object {
        fun fromRaw(raw: String?): ReminderCategory =
            entries.firstOrNull { it.name == raw } ?: MINDFUL
    }
}

enum class CalmSoundCue(val label: String, val subtitle: String) {
    CHIMES("Temple Chimes", "Soft bamboo & tanpura harmonics"),
    RAIN("Monsoon Rain", "Warm gentle rainfall droplets"),
    RIVER("Sacred River", "Flowing mountain stream cadence"),
    BREEZE("Forest Breeze", "Dawn breeze through bamboo leaves");

    companion object {
        fun fromRaw(raw: String?): CalmSoundCue =
            entries.firstOrNull { it.name == raw } ?: CHIMES
    }
}

enum class MilestoneCategory(val label: String) {
    FIRST_KICK("First Kick"),
    SCAN("Doctor Scan"),
    LETTER("Letter to Baby"),
    GRATITUDE("Gratitude"),
    PARTNER("Partner Moment"),
    DHARMA("Dharma Reflection");

    companion object {
        fun fromRaw(raw: String?): MilestoneCategory =
            entries.firstOrNull { it.name == raw } ?: LETTER
    }
}

enum class TabletMealTiming(val label: String, val shortHint: String) {
    EMPTY_STOMACH("Empty Stomach", "Before morning tea/food"),
    BEFORE_MEAL("Before Meal", "20–30 min before eating"),
    AFTER_MEAL("After Meal", "Right after eating"),
    WITH_MILK("With Warm Milk", "With milk or saffron milk"),
    BEDTIME("At Bedtime", "Before resting for the night");

    companion object {
        fun fromRaw(raw: String?): TabletMealTiming =
            entries.firstOrNull { it.name == raw } ?: AFTER_MEAL
    }
}

enum class PartnerTaskCategory(val label: String) {
    DAILY_CARE("Daily Care"),
    DOCTOR_PREP("Doctor & Scans"),
    HOSPITAL_BAG("Hospital Bag"),
    SURPRISE("Sweet Care");

    companion object {
        fun fromRaw(raw: String?): PartnerTaskCategory =
            entries.firstOrNull { it.name == raw } ?: DAILY_CARE
    }
}

enum class TaskAssignee(val label: String, val shortLabel: String) {
    BOTH("Together (Maa & Paa)", "Together"),
    MOTHER("Mother (Maa)", "Maa"),
    FATHER("Father (Paa)", "Paa");

    companion object {
        fun fromRaw(raw: String?): TaskAssignee =
            entries.firstOrNull { it.name == raw } ?: BOTH
    }
}

enum class KickStrength(val label: String, val subtitle: String) {
    GENTLE("Gentle Flutter", "Soft butterfly or ripple sensation"),
    STEADY("Steady Rhythm", "Clear, rhythmic kicks or rolls"),
    LIVELY("Lively & Strong", "Energetic stretches and strong kicks");

    companion object {
        fun fromRaw(raw: String?): KickStrength =
            entries.firstOrNull { it.name == raw } ?: STEADY
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = ParentRole.MOTHER.name,
    val journeyId: String? = null,
    val calmSoundEnabled: Boolean = true,
    val warmHapticsEnabled: Boolean = true,
    val dailyScreenFreeGoalMins: Long = 45L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedRole(): ParentRole = ParentRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class PregnancyJourney(
    @DocumentId val id: String = "",
    val creatorUid: String = "",
    val memberUids: List<String> = emptyList(),
    val motherName: String = "",
    val fatherName: String = "",
    /** What the family calls each parent. Blank until they choose, so the usual names are used. */
    val motherCalled: String = "",
    val fatherCalled: String = "",
    /** The last day each parent read to baby, so the other one can see it. */
    val motherReadEpochDay: Long = -1L,
    val fatherReadEpochDay: Long = -1L,
    val babyNickname: String = "Little Lotus",
    val dueDateEpochDay: Long = defaultDueDateEpochDay(),
    val inviteCode: String = "",
    val latestBlessing: String = "",
    val latestBlessingFrom: String = "",
    val triviaScore: Long = 0L,
    val completedStoriesCount: Long = 0L,
    val screenFreeMinutesTotal: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun currentPregnancyWeek(todayEpochDay: Long = currentUtcEpochDay()): Int {
        val daysRemaining = dueDateEpochDay - todayEpochDay
        val daysElapsed = (280L - daysRemaining).coerceIn(28L, 280L)
        return min(40, max(4, (daysElapsed / 7L).toInt()))
    }

    fun currentPregnancyDaysIntoWeek(todayEpochDay: Long = currentUtcEpochDay()): Int {
        val daysRemaining = dueDateEpochDay - todayEpochDay
        val daysElapsed = (280L - daysRemaining).coerceIn(28L, 280L)
        return (daysElapsed % 7L).toInt().coerceIn(0, 6)
    }

    fun readEpochDay(role: ParentRole): Long =
        if (role == ParentRole.MOTHER) motherReadEpochDay else fatherReadEpochDay

    fun daysUntilDue(todayEpochDay: Long = currentUtcEpochDay()): Int {
        return max(0, (dueDateEpochDay - todayEpochDay).toInt())
    }

    fun trimester(week: Int = currentPregnancyWeek()): Int = when {
        week <= 13 -> 1
        week <= 27 -> 2
        else -> 3
    }

    fun partnerConnected(): Boolean = memberUids.size >= 2
}

@Keep
@IgnoreExtraProperties
data class PartnerInvite(
    @DocumentId val id: String = "",
    val journeyId: String = "",
    val creatorUid: String = "",
    val creatorName: String = "",
    val creatorRole: String = ParentRole.MOTHER.name,
    val claimed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyHealthLog(
    @DocumentId val id: String = "",
    val journeyId: String = "",
    val memberUids: List<String> = emptyList(),
    val dateKey: String = todayDateKey(),
    val waterGlasses: Long = 0L,
    val kickCount: Long = 0L,
    /** Null until she enters it. Must never be filled in for her. */
    val sleepHours: Double? = null,
    /** Null until she chooses it. Must never be filled in for her. */
    val mood: String? = null,
    val vitaminsTaken: Boolean = false,
    val screenFreeMinutes: Long = 0L,
    val weightKg: Double? = null,
    val bloodPressure: String? = null,
    val takenTabletNames: List<String> = emptyList(),
    val completedRoutineTitles: List<String> = emptyList(),
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedMood(): MaternalMood? = if (hasPlaceholderMood()) null else MaternalMood.fromRaw(mood)

    fun enteredSleepHours(): Double? = sleepHours?.let(::toHundredths)?.takeIf { it > 0.0 }

    fun hasPlaceholderMood(): Boolean = sleepHours != null && Math.round(sleepHours * 1000) % 10 == 1L

    companion object {
        /*
         * Database rules from before December 2026 refuse a day without sleep and mood. Until newer
         * rules are live, such a day is saved with 0 hours and a Serene mood, and with 0.001 added
         * to the hours to say that she did not choose that mood.
         */
        private const val PLACEHOLDER_MOOD_MARK = 0.001

        fun sleepToStore(sleepHours: Double, moodIsPlaceholder: Boolean): Double =
            toHundredths(sleepHours.coerceIn(0.0, 23.99)) + if (moodIsPlaceholder) PLACEHOLDER_MOOD_MARK else 0.0

        private fun toHundredths(hours: Double): Double = Math.round(hours * 100) / 100.0
    }
}

@Keep
@IgnoreExtraProperties
data class CareReminder(
    @DocumentId val id: String = "",
    val journeyId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val timeLabel: String = "08:00 AM",
    val hourOfDay: Long = 8L,
    val minuteOfHour: Long = 0L,
    val category: String = ReminderCategory.MINDFUL.name,
    val lastCompletedDate: String = "",
    val completedByName: String = "",
    val completedByRole: String = "",
    val soundCue: String = CalmSoundCue.CHIMES.name,
    val enabled: Boolean = true,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun completedToday(todayKey: String = todayDateKey()): Boolean = lastCompletedDate == todayKey
    fun parsedCategory(): ReminderCategory = ReminderCategory.fromRaw(category)
    fun parsedSoundCue(): CalmSoundCue = CalmSoundCue.fromRaw(soundCue)
}

@Keep
@IgnoreExtraProperties
data class DoctorAppointment(
    @DocumentId val id: String = "",
    val journeyId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val doctorName: String = "",
    val clinicLocation: String = "",
    val dateText: String = "",
    val timeText: String = "",
    val epochMillis: Long = 0L,
    val notes: String = "",
    val completed: Boolean = false,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MilestoneNote(
    @DocumentId val id: String = "",
    val journeyId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val content: String = "",
    val pregnancyWeek: Long = 16L,
    val category: String = MilestoneCategory.LETTER.name,
    val authorUid: String = "",
    val authorName: String = "",
    val authorRole: String = ParentRole.MOTHER.name,
    val completed: Boolean = false,
    val completedByName: String = "",
    val completedByRole: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedCategory(): MilestoneCategory = MilestoneCategory.fromRaw(category)
    fun parsedAuthorRole(): ParentRole = ParentRole.fromRaw(authorRole)
}

@Keep
@IgnoreExtraProperties
data class PrenatalTablet(
    @DocumentId val id: String = "",
    val journeyId: String = "",
    val memberUids: List<String> = emptyList(),
    val name: String = "",
    val dosage: String = "1 tablet",
    val mealTiming: String = TabletMealTiming.AFTER_MEAL.name,
    val timeLabel: String = "08:30 AM",
    val hourOfDay: Long = 8L,
    val minuteOfHour: Long = 30L,
    val notes: String = "",
    val soundCue: String = CalmSoundCue.CHIMES.name,
    val reminderEnabled: Boolean = true,
    val lastTakenDate: String = "",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun takenToday(todayKey: String = todayDateKey()): Boolean = lastTakenDate == todayKey
    fun parsedMealTiming(): TabletMealTiming = TabletMealTiming.fromRaw(mealTiming)
    fun parsedSoundCue(): CalmSoundCue = CalmSoundCue.fromRaw(soundCue)
}

@Keep
@IgnoreExtraProperties
data class PartnerCareTask(
    @DocumentId val id: String = "",
    val journeyId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val category: String = PartnerTaskCategory.DAILY_CARE.name,
    val note: String = "",
    val completed: Boolean = false,
    val assignee: String = TaskAssignee.BOTH.name,
    val completedByName: String = "",
    val completedByRole: String = "",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedCategory(): PartnerTaskCategory = PartnerTaskCategory.fromRaw(category)
    fun parsedAssignee(): TaskAssignee = TaskAssignee.fromRaw(assignee)
}

@Keep
@IgnoreExtraProperties
data class KickSession(
    @DocumentId val id: String = "",
    val journeyId: String = "",
    val memberUids: List<String> = emptyList(),
    val dateKey: String = todayDateKey(),
    val startedAtMillis: Long = 0L,
    val endedAtMillis: Long = 0L,
    val durationSeconds: Long = 0L,
    val kickCount: Long = 0L,
    val kickTimestampsMillis: List<Long> = emptyList(),
    val targetReached: Boolean = false,
    val strength: String = KickStrength.STEADY.name,
    val note: String = "",
    val recordedByUid: String = "",
    val recordedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedStrength(): KickStrength = KickStrength.fromRaw(strength)
}

fun todayDateKey(): String = dateKeyOf(System.currentTimeMillis())

fun dateKeyOf(millis: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

fun dateKeyDaysAgo(daysAgo: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(cal.time)
}

fun formatDateKeyReadable(dateKey: String): String {
    val today = todayDateKey()
    val yesterday = dateKeyDaysAgo(1)
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = parser.parse(dateKey)
        if (parsed == null) return dateKey
        val shortDate = SimpleDateFormat("dd MMM", Locale.US).format(parsed)
        val dayOfWeek = SimpleDateFormat("EEE", Locale.US).format(parsed)
        when (dateKey) {
            today -> "Today • $shortDate"
            yesterday -> "Yesterday • $shortDate"
            else -> "$dayOfWeek, $shortDate"
        }
    } catch (_: Exception) {
        dateKey
    }
}

fun currentUtcEpochDay(): Long {
    val now = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    return now.timeInMillis / 86_400_000L
}

fun defaultDueDateEpochDay(): Long = currentUtcEpochDay() + 140L

fun dueDateEpochDayFromPregnancyAge(
    weeks: Int,
    extraDays: Int = 0,
    todayEpochDay: Long = currentUtcEpochDay()
): Long {
    val safeWeeks = weeks.coerceIn(4, 40)
    val safeDays = extraDays.coerceIn(0, 6)
    val elapsedDays = (safeWeeks * 7L + safeDays).coerceIn(28L, 280L)
    val remainingDays = (280L - elapsedDays).coerceAtLeast(0L)
    return (todayEpochDay + remainingDays).coerceIn(18000L, 32000L)
}

fun formatEpochDay(epochDay: Long): String {
    val millis = epochDay * 86_400_000L
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date(millis))
}

fun formatTime12Hour(hour24: Int, minute: Int): String {
    val amPm = if (hour24 >= 12) "PM" else "AM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.US, "%02d:%02d %s", hour12, minute, amPm)
}
