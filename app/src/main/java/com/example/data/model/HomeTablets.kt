package com.example.data.model

/** The tablets to show on Home: the next ones to take first, then ones already taken, by time. */
fun List<PrenatalTablet>.tabletsForHome(todayKey: String = todayDateKey(), limit: Int = 3): List<PrenatalTablet> =
    sortedWith(
        compareBy<PrenatalTablet> { it.takenToday(todayKey) }
            .thenBy { it.hourOfDay }
            .thenBy { it.minuteOfHour }
            .thenBy { it.name }
    ).take(limit)
