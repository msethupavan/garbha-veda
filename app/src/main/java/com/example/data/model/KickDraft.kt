package com.example.data.model

/** A kick count that has been started but not saved yet. */
data class KickDraft(
    val startedAtMillis: Long = 0L,
    val kickTimestamps: List<Long> = emptyList(),
    val strength: KickStrength = KickStrength.STEADY,
    val note: String = ""
) {
    val isActive: Boolean get() = kickTimestamps.isNotEmpty()

    /** True once no kick has been added for so long that new kicks belong to a separate count. */
    fun isLeftOver(nowMillis: Long): Boolean =
        isActive && nowMillis - kickTimestamps.last() > LEFT_OVER_AFTER_MILLIS

    /** A left-over count ends at its last kick, not at the moment it is finally saved. */
    fun endMillis(nowMillis: Long): Long = when {
        !isActive -> 0L
        isLeftOver(nowMillis) -> kickTimestamps.last()
        else -> maxOf(nowMillis, kickTimestamps.last())
    }

    fun elapsedSeconds(nowMillis: Long): Long =
        if (isActive) ((endMillis(nowMillis) - startedAtMillis) / 1000L).coerceAtLeast(0L) else 0L

    fun withKick(nowMillis: Long): KickDraft = copy(
        startedAtMillis = if (isActive) startedAtMillis else nowMillis,
        kickTimestamps = (kickTimestamps + nowMillis).take(MAX_KICKS)
    )

    fun withoutLastKick(): KickDraft {
        val remaining = kickTimestamps.dropLast(1)
        return copy(
            startedAtMillis = if (remaining.isEmpty()) 0L else startedAtMillis,
            kickTimestamps = remaining
        )
    }

    fun encode(): String =
        listOf(startedAtMillis, kickTimestamps.joinToString(","), strength.name, note).joinToString("|")

    companion object {
        private const val LEFT_OVER_AFTER_MILLIS = 4 * 60 * 60 * 1000L
        private const val MAX_KICKS = 200

        fun decode(raw: String?): KickDraft {
            val parts = raw?.split("|", limit = 4)?.takeIf { it.size == 4 } ?: return KickDraft()
            val started = parts[0].toLongOrNull() ?: return KickDraft()
            return KickDraft(
                startedAtMillis = started,
                kickTimestamps = parts[1].split(",").mapNotNull { it.toLongOrNull() },
                strength = KickStrength.fromRaw(parts[2]),
                note = parts[3]
            )
        }
    }
}
