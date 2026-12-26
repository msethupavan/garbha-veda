package com.example.i18n

import androidx.compose.runtime.compositionLocalOf
import com.example.data.model.CalmSoundCue
import com.example.data.model.KickStrength
import com.example.data.model.MaternalMood
import com.example.data.model.MilestoneCategory
import com.example.data.model.ParentRole
import com.example.data.model.PartnerTaskCategory
import com.example.data.model.ReminderCategory
import com.example.data.model.TabletMeal
import com.example.data.model.TabletMealTiming
import com.example.data.model.TaskAssignee

data class ExtendedStrings(
    // Common
    val cancel: String,
    val ok: String,
    val done: String,
    val delete: String,
    val edit: String,
    val reset: String,
    val change: String,
    val all: String,
    val today: String,
    val yesterday: String,
    val understood: String,
    val optional: String,
    val minShort: String,
    val hrsShort: String,
    val dayShort: String,
    val wkShort: String,
    val cuePrefix: String,
    val byPrefix: String,
    // Time Picker
    val reminderTime: String,
    val useClockInstead: String,
    val typeTimeInstead: String,
    val setTime: String,
    // Kick Counter
    val kickReady: String,
    val kickGoalTarget: String,
    val kickGoalReached: String,
    val kickUndoTap: String,
    val kickMovementStrength: String,
    val kickStrengthGentle: String,
    val kickStrengthSteady: String,
    val kickStrengthLively: String,
    val kickNoteLabel: String,
    val kickDailyGuide: String,
    val kickWeeklyRhythm: String,
    val kickTodaySummary: String,
    val kickAvgApart: String,
    val kickEmptyTitle: String,
    val kickEmptySubtitle: String,
    val kickViewTimestamps: String,
    val kickHideTimestamps: String,
    val kickGoalBadge: String,
    val kickWord: String,
    val kickSessionsSynced: String,
    // History
    val historyAllDays: String,
    val historyTabletsLog: String,
    val historyHealthVitals: String,
    val historyEmptyTitle: String,
    val historyEmptySubtitle: String,
    val history7DaySummary: String,
    val historyAvgWater: String,
    val historyTotalKicks: String,
    val historyTabletDoses: String,
    val historyCalmMins: String,
    val historyTabletsTaken: String,
    val historyRoutinesDone: String,
    val historyWeight: String,
    val historyBloodPressure: String,
    val historySleep: String,
    // Tablets
    val tabletsEmptyTitle: String,
    val tabletsEmptySubtitle: String,
    val tabletsAddFirst: String,
    val tabletsAdd: String,
    val tabletsEdit: String,
    val tabletsNameLabel: String,
    val tabletsDosageLabel: String,
    val tabletsNotesLabel: String,
    val tabletsSave: String,
    val tabletsEnableAlerts: String,
    val tabletsTakenToday: String,
    val tabletsMarkTaken: String,
    val tabletsAllDone: String,
    val tabletsDailyTip: String,
    val tabletsNextPrefix: String,
    val tabletsInfoTitle: String,
    val tabletsWhyItHelps: String,
    val tabletsWhenToTake: String,
    val tabletsHelpfulTip: String,
    val tabletsSideEffects: String,
    val tabletsDoctorNotice: String,
    val mealEarlyMorning: String,
    val mealBreakfast: String,
    val mealLunch: String,
    val mealDinner: String,
    val mealBedtime: String,
    val timingEmptyStomach: String,
    val timingBeforeMeal: String,
    val timingAfterMeal: String,
    val timingWithMilk: String,
    val timingBedtime: String,
    // Care Routines & Doctor Visits
    val routinesBanner: String,
    val routinesEmptyTitle: String,
    val routinesEmptySubtitle: String,
    val routinesNewTitle: String,
    val routinesNameLabel: String,
    val routinesPlaceholder: String,
    val categoryLabel: String,
    val soundCueLabel: String,
    val routinesSave: String,
    val visitsEmptyTitle: String,
    val visitsEmptySubtitle: String,
    val visitsAddTitle: String,
    val visitsTitleLabel: String,
    val visitsPlaceholder: String,
    val visitsDoctorLabel: String,
    val visitsClinicLabel: String,
    val visitsDateLabel: String,
    val visitsTimeLabel: String,
    val visitsNotesLabel: String,
    val visitsSave: String,
    // Partner Checklist & Shared Sync
    val addTask: String,
    val addJointTaskTitle: String,
    val taskTitleLabel: String,
    val assignedToLabel: String,
    val helpfulNoteLabel: String,
    val saveTask: String,
    val emptyCategoryTitle: String,
    val emptyCategorySubtitle: String,
    val ownerBoth: String,
    val ownerMother: String,
    val ownerFather: String,
    val completedByPrefix: String,
    val copyCode: String,
    val partnerCodePrefix: String,
    val liveSyncActiveNote: String,
    val guestSyncNote: String,
    val pairPartnerNote: String,
    // Milestones
    val milestonesSubtitle: String,
    val newMilestoneTitle: String,
    val milestoneTitleLabel: String,
    val milestoneContentLabel: String,
    val pregnancyWeekLabel: String,
    val treasureMemory: String,
    val writtenByPrefix: String,
    val emptyMilestonesSubtitle: String,
    // Auth & Onboarding
    val signingIn: String,
    val setBabyAgeTitle: String,
    val startSanctuary: String,
    val beginJourney: String,
    val beginJourneySubtitle: String,
    val whoIsJoining: String,
    val yourNameLabel: String,
    val startNewJourney: String,
    val connectPartner: String,
    val howFarAlong: String,
    val extraDays: String,
    val estDueDatePrefix: String,
    val babySizePrefix: String,
    val createSharedSanctuary: String,
    val connectSpouseTitle: String,
    val connectSpouseDesc: String,
    val partnerCodeInputLabel: String,
    val connectTogether: String,
    // Settings
    val settingsGuestBanner: String,
    val natureSoundsDesc: String,
    val gentlePulsesDesc: String,
    val disclaimerTitle: String,
    val disclaimerBody1: String,
    val disclaimerBody2: String,
    val supportContactPrefix: String,
    val clearGuestConfirmTitle: String,
    val clearGuestConfirmBody: String,
    val clearDataButton: String,
    val appVersionFooter: String,
    // Home, Sanctuary, Wisdom & Pranayama
    val sendBlessing: String,
    val blessingDialogTitle: String,
    val vitalsDialogTitle: String,
    val startSession: String,
    val stopSession: String,
    val playAudio: String,
    val stopAudio: String,
    val pauseAudio: String,
    val resumeAudio: String,
    val correctLabel: String,
    val scorePrefix: String,
    val questionPrefix: String,
    val beginPractice: String,
    val endSession: String,
    val calmSanctuarySub: String,
    val dailyCountPrefix: String,
    val jointCountPrefix: String,
    val milestonesCountPrefix: String,
    // Moods
    val moodSerene: String,
    val moodJoyful: String,
    val moodGrateful: String,
    val moodTired: String,
    val moodRestless: String,
    // Reminder Categories
    val remNutrition: String,
    val remVitamin: String,
    val remMindful: String,
    val remMovement: String,
    val remRest: String,
    // Sound Cues
    val cueChimes: String,
    val cueRain: String,
    val cueRiver: String,
    val cueBreeze: String,
    // Milestone Categories
    val msFirstKick: String,
    val msScan: String,
    val msLetter: String,
    val msGratitude: String,
    val msPartner: String,
    val msDharma: String,
    // Partner Task Categories
    val ptDailyCare: String,
    val ptDoctorPrep: String,
    val ptHospitalBag: String,
    val ptSurprise: String,
    // Roles
    val roleMother: String,
    val roleFather: String,
    val roleMaa: String,
    val rolePita: String
)

object ExtendedStringsCatalog {
    fun forLanguage(language: AppLanguage): ExtendedStrings = when (language) {
        AppLanguage.EN -> EnglishExtendedStrings
        AppLanguage.HI -> HindiExtendedStrings
        AppLanguage.TE -> TeluguExtendedStrings
        AppLanguage.TA -> TamilExtendedStrings
        AppLanguage.KN -> KannadaExtendedStrings
        AppLanguage.ML -> MalayalamExtendedStrings
    }
}

val LocalExtendedStrings = compositionLocalOf { ExtendedStringsCatalog.forLanguage(AppLanguage.EN) }

fun MaternalMood.localizedLabel(ext: ExtendedStrings): String = when (this) {
    MaternalMood.SERENE -> ext.moodSerene
    MaternalMood.JOYFUL -> ext.moodJoyful
    MaternalMood.GRATEFUL -> ext.moodGrateful
    MaternalMood.TIRED -> ext.moodTired
    MaternalMood.RESTLESS -> ext.moodRestless
}

fun ReminderCategory.localizedLabel(ext: ExtendedStrings): String = when (this) {
    ReminderCategory.NUTRITION -> ext.remNutrition
    ReminderCategory.VITAMIN -> ext.remVitamin
    ReminderCategory.MINDFUL -> ext.remMindful
    ReminderCategory.MOVEMENT -> ext.remMovement
    ReminderCategory.REST -> ext.remRest
}

fun CalmSoundCue.localizedLabel(ext: ExtendedStrings): String = when (this) {
    CalmSoundCue.CHIMES -> ext.cueChimes
    CalmSoundCue.RAIN -> ext.cueRain
    CalmSoundCue.RIVER -> ext.cueRiver
    CalmSoundCue.BREEZE -> ext.cueBreeze
}

fun MilestoneCategory.localizedLabel(ext: ExtendedStrings): String = when (this) {
    MilestoneCategory.FIRST_KICK -> ext.msFirstKick
    MilestoneCategory.SCAN -> ext.msScan
    MilestoneCategory.LETTER -> ext.msLetter
    MilestoneCategory.GRATITUDE -> ext.msGratitude
    MilestoneCategory.PARTNER -> ext.msPartner
    MilestoneCategory.DHARMA -> ext.msDharma
}

fun PartnerTaskCategory.localizedLabel(ext: ExtendedStrings): String = when (this) {
    PartnerTaskCategory.DAILY_CARE -> ext.ptDailyCare
    PartnerTaskCategory.DOCTOR_PREP -> ext.ptDoctorPrep
    PartnerTaskCategory.HOSPITAL_BAG -> ext.ptHospitalBag
    PartnerTaskCategory.SURPRISE -> ext.ptSurprise
}

fun TaskAssignee.localizedLabel(ext: ExtendedStrings): String = when (this) {
    TaskAssignee.BOTH -> ext.ownerBoth
    TaskAssignee.MOTHER -> ext.ownerMother
    TaskAssignee.FATHER -> ext.ownerFather
}

fun KickStrength.localizedLabel(ext: ExtendedStrings): String = when (this) {
    KickStrength.GENTLE -> ext.kickStrengthGentle
    KickStrength.STEADY -> ext.kickStrengthSteady
    KickStrength.LIVELY -> ext.kickStrengthLively
}

fun TabletMeal.localizedLabel(ext: ExtendedStrings): String = when (this) {
    TabletMeal.EARLY_MORNING -> ext.mealEarlyMorning
    TabletMeal.BREAKFAST -> ext.mealBreakfast
    TabletMeal.LUNCH -> ext.mealLunch
    TabletMeal.DINNER -> ext.mealDinner
    TabletMeal.BEDTIME -> ext.mealBedtime
}

fun TabletMealTiming.localizedLabel(ext: ExtendedStrings): String = when (this) {
    TabletMealTiming.EMPTY_STOMACH -> ext.timingEmptyStomach
    TabletMealTiming.BEFORE_MEAL -> ext.timingBeforeMeal
    TabletMealTiming.AFTER_MEAL -> ext.timingAfterMeal
    TabletMealTiming.WITH_MILK -> ext.timingWithMilk
    TabletMealTiming.BEDTIME -> ext.timingBedtime
}

fun ParentRole.localizedLabel(ext: ExtendedStrings): String = when (this) {
    ParentRole.MOTHER -> ext.roleMother
    ParentRole.FATHER -> ext.roleFather
}

fun ParentRole.localizedTitle(ext: ExtendedStrings): String = when (this) {
    ParentRole.MOTHER -> ext.roleMaa
    ParentRole.FATHER -> ext.rolePita
}
