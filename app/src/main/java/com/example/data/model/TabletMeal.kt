package com.example.data.model

/** The part of the day a tablet belongs to. Tablets at the same time share one reminder. */
enum class TabletMeal(
    val label: String,
    val reminderTitle: String,
    val defaultHour: Int,
    val defaultMinute: Int
) {
    EARLY_MORNING("Early morning", "Early morning tablets", 6, 30),
    BREAKFAST("Breakfast", "Morning tablets", 8, 30),
    LUNCH("Lunch", "Afternoon tablets", 14, 0),
    DINNER("Dinner", "Evening tablets", 21, 0),
    BEDTIME("Bedtime", "Bedtime tablets", 22, 0);

    /** Ways of taking a tablet that make sense at this time; the first is the usual one. */
    fun foodOptions(): List<TabletMealTiming> = when (this) {
        EARLY_MORNING -> listOf(TabletMealTiming.EMPTY_STOMACH, TabletMealTiming.WITH_MILK)
        BEDTIME -> listOf(TabletMealTiming.BEDTIME, TabletMealTiming.WITH_MILK)
        else -> listOf(TabletMealTiming.AFTER_MEAL, TabletMealTiming.BEFORE_MEAL, TabletMealTiming.WITH_MILK)
    }

    /** Keeps [current] if it still makes sense at this meal, so "after food" never moves to bedtime. */
    fun foodTimingFrom(current: TabletMealTiming): TabletMealTiming =
        if (current in foodOptions()) current else foodOptions().first()

    /** For example "After breakfast". */
    fun describe(timing: TabletMealTiming): String {
        val meal = if (this == EARLY_MORNING || this == BEDTIME) "food" else label.lowercase()
        return when (timing) {
            TabletMealTiming.EMPTY_STOMACH -> "On an empty stomach"
            TabletMealTiming.BEFORE_MEAL -> "Before $meal"
            TabletMealTiming.AFTER_MEAL -> "After $meal"
            TabletMealTiming.WITH_MILK -> "With milk"
            TabletMealTiming.BEDTIME -> "At bedtime"
        }
    }

    companion object {
        fun forHour(hour: Int): TabletMeal = when {
            hour < 4 -> BEDTIME
            hour < 7 -> EARLY_MORNING
            hour < 12 -> BREAKFAST
            hour < 17 -> LUNCH
            hour < 22 -> DINNER
            else -> BEDTIME
        }
    }
}

fun PrenatalTablet.minuteOfDay(): Int = (hourOfDay * 60 + minuteOfHour).toInt()

fun PrenatalTablet.meal(): TabletMeal = TabletMeal.forHour(hourOfDay.toInt())

/** For example "After breakfast". */
fun PrenatalTablet.whenToTake(): String = meal().describe(parsedMealTiming())
