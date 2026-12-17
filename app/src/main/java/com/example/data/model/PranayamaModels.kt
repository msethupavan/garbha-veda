package com.example.data.model

/**
 * Breath phase direction for visual lotus scaling, nostril cues, and soft audio chimes.
 */
enum class BreathMotion {
    INHALE,
    SOFT_PAUSE,
    EXHALE,
    HUMMING_EXHALE
}

/**
 * Optional nostril indicator for alternate-nostril Anulom Vilom guidance.
 */
enum class NostrilFocus {
    BOTH,
    LEFT,
    RIGHT
}

data class BreathPhaseSpec(
    val label: String,
    val gentleCue: String,
    val durationSec: Int,
    val motion: BreathMotion,
    val nostril: NostrilFocus = NostrilFocus.BOTH,
    val chimeNoteIndex: Int
)

/**
 * Pregnancy-safe classical Pranayama and mindful breathing practice.
 * All practices intentionally avoid forceful breath retention (Kumbhaka) or rapid abdominal pumping.
 */
data class PranayamaPractice(
    val id: String,
    val title: String,
    val sanskritName: String,
    val subtitle: String,
    val bestFor: String,
    val trimesterGuidance: String,
    val postureTip: String,
    val pairedSound: CalmSoundCue,
    val recommendedMinutes: Int,
    val phases: List<BreathPhaseSpec>,
    val benefits: List<String>,
    val closingAffirmation: String
) {
    val cycleDurationSec: Int
        get() = phases.sumOf { it.durationSec }.coerceAtLeast(1)

    val rhythmBadge: String
        get() = phases.joinToString("-") { "${it.durationSec}s" }
}

object PranayamaCatalog {
    val durationOptionsMinutes: List<Int> = listOf(2, 3, 5, 10)

    val practices: List<PranayamaPractice> = listOf(
        PranayamaPractice(
            id = "anulom_vilom",
            title = "Anulom Vilom",
            sanskritName = "अनुलोम विलोम",
            subtitle = "Gentle Alternate-Nostril Balance (No Breath Hold)",
            bestFor = "Calm mind & emotional harmony",
            trimesterGuidance = "Safe & nurturing across all 3 trimesters",
            postureTip = "Sit upright on a soft cushion with shoulders relaxed. Rest left palm on your knee; gently guide nostrils with right thumb and ring finger.",
            pairedSound = CalmSoundCue.CHIMES,
            recommendedMinutes = 5,
            phases = listOf(
                BreathPhaseSpec(
                    label = "Inhale Left",
                    gentleCue = "Close right nostril softly • Draw cool air in through the left",
                    durationSec = 4,
                    motion = BreathMotion.INHALE,
                    nostril = NostrilFocus.LEFT,
                    chimeNoteIndex = 2
                ),
                BreathPhaseSpec(
                    label = "Exhale Right",
                    gentleCue = "Close left nostril softly • Release smoothly through the right",
                    durationSec = 4,
                    motion = BreathMotion.EXHALE,
                    nostril = NostrilFocus.RIGHT,
                    chimeNoteIndex = 0
                ),
                BreathPhaseSpec(
                    label = "Inhale Right",
                    gentleCue = "Keep left closed • Draw warm steady breath through the right",
                    durationSec = 4,
                    motion = BreathMotion.INHALE,
                    nostril = NostrilFocus.RIGHT,
                    chimeNoteIndex = 3
                ),
                BreathPhaseSpec(
                    label = "Exhale Left",
                    gentleCue = "Close right nostril softly • Let tension melt out through the left",
                    durationSec = 4,
                    motion = BreathMotion.EXHALE,
                    nostril = NostrilFocus.LEFT,
                    chimeNoteIndex = 0
                )
            ),
            benefits = listOf(
                "Balances left & right energy channels (Ida & Pingala) without any breath-hold strain.",
                "Encourages steady oxygen flow and peaceful emotional grounding for mother and baby.",
                "Gently eases racing evening thoughts and daytime fatigue."
            ),
            closingAffirmation = "Balanced breath, balanced heart. Both you and little one rest in peaceful harmony."
        ),
        PranayamaPractice(
            id = "bhramari",
            title = "Bhramari",
            sanskritName = "भ्रामरी प्राणायाम",
            subtitle = "Soothing Humming Bee Resonance",
            bestFor = "Evening serenity & baby sound bonding",
            trimesterGuidance = "Wonderful in all trimesters • Especially calming at dusk",
            postureTip = "Sit comfortably with jaw unclenched and lips softly touching. You may keep hands resting tenderly on your belly rather than pressing on your ears.",
            pairedSound = CalmSoundCue.RIVER,
            recommendedMinutes = 3,
            phases = listOf(
                BreathPhaseSpec(
                    label = "Soft Inhale",
                    gentleCue = "Breathe in gently through your nose • Feel your ribs widen softly",
                    durationSec = 4,
                    motion = BreathMotion.INHALE,
                    chimeNoteIndex = 2
                ),
                BreathPhaseSpec(
                    label = "Gentle Hum",
                    gentleCue = "Exhale with a soft, warm 'Mmm...' hum like a peaceful garden bee",
                    durationSec = 6,
                    motion = BreathMotion.HUMMING_EXHALE,
                    chimeNoteIndex = 4
                )
            ),
            benefits = listOf(
                "Soft humming vibration naturally soothes the vagus nerve and relieves mental tension.",
                "Creates a warm, comforting acoustic resonance that baby can gently sense in the womb.",
                "Lengthens the exhale organically to invite deeper nighttime rest."
            ),
            closingAffirmation = "Your gentle hum wraps your baby in warmth, safety, and quiet joy."
        ),
        PranayamaPractice(
            id = "dirgha_swasa",
            title = "Dirgha Swasa",
            sanskritName = "दीर्घ श्वास",
            subtitle = "Three-Part Deep Belly & Heart Breath",
            bestFor = "Deep oxygenation & releasing tight shoulders",
            trimesterGuidance = "Ideal for Trimesters 1, 2 & 3 • Great for midday reset",
            postureTip = "Place one warm hand on your belly and one over your heart. Let the breath rise effortlessly like a gentle wave without forcing.",
            pairedSound = CalmSoundCue.RAIN,
            recommendedMinutes = 5,
            phases = listOf(
                BreathPhaseSpec(
                    label = "Deep Inhale",
                    gentleCue = "Fill belly softly, then ribs, then upper chest in one smooth wave",
                    durationSec = 4,
                    motion = BreathMotion.INHALE,
                    chimeNoteIndex = 1
                ),
                BreathPhaseSpec(
                    label = "Soft Stillness",
                    gentleCue = "A feather-light natural pause — no locking or straining",
                    durationSec = 1,
                    motion = BreathMotion.SOFT_PAUSE,
                    chimeNoteIndex = 3
                ),
                BreathPhaseSpec(
                    label = "Slow Exhale",
                    gentleCue = "Empty chest, ribs, then belly gently • Soften shoulders and jaw",
                    durationSec = 6,
                    motion = BreathMotion.EXHALE,
                    chimeNoteIndex = 0
                )
            ),
            benefits = listOf(
                "Creates spaciousness around the diaphragm as baby grows.",
                "Activates the body's natural calm-and-rest response with a longer, unhurried exhale.",
                "Deepens mindful awareness of baby's gentle presence beneath your palm."
            ),
            closingAffirmation = "Every unhurried breath nourishes both you and your growing little miracle."
        ),
        PranayamaPractice(
            id = "sheetali_cooling",
            title = "Sheetali & Chandra",
            sanskritName = "शीतली • चंद्र श्वास",
            subtitle = "Cooling Lunar Breath for Warmth & Acidity",
            bestFor = "Cooling body heat, heartburn & afternoon calm",
            trimesterGuidance = "Especially comforting in Trimesters 2 & 3 (skip if chilly)",
            postureTip = "Curl tongue gently like a straw — or simply inhale softly through lightly parted lips/teeth (Sitkari) — then exhale smoothly through your nose.",
            pairedSound = CalmSoundCue.BREEZE,
            recommendedMinutes = 3,
            phases = listOf(
                BreathPhaseSpec(
                    label = "Cool Inhale",
                    gentleCue = "Sip cool air gently through curled tongue or softly parted lips",
                    durationSec = 4,
                    motion = BreathMotion.INHALE,
                    chimeNoteIndex = 5
                ),
                BreathPhaseSpec(
                    label = "Warm Nasal Exhale",
                    gentleCue = "Close lips gently • Release warm breath steadily through your nose",
                    durationSec = 5,
                    motion = BreathMotion.EXHALE,
                    chimeNoteIndex = 1
                )
            ),
            benefits = listOf(
                "Traditional Ayurvedic Pitta-pacifying breath to soothe internal warmth and irritability.",
                "Calms heartburn discomfort and refreshes a tired mind on warm afternoons.",
                "Gentle, cooling rhythm without any abdominal pressure."
            ),
            closingAffirmation = "Cool lunar peace flows through every cell, leaving you refreshed and serene."
        ),
        PranayamaPractice(
            id = "garbha_samavritti",
            title = "Garbha Samavritti",
            sanskritName = "समवृत्ति • शांत लय",
            subtitle = "Equal-Wave Lullaby Breath for Sleep & Birth Calm",
            bestFor = "Bedtime wind-down & steady calm rhythm",
            trimesterGuidance = "Effortless for all trimesters & gentle preparation for labor",
            postureTip = "Sit supported by pillows or rest comfortably on your left side. Let each inhale and exhale match like calm ripples on a still pond.",
            pairedSound = CalmSoundCue.RIVER,
            recommendedMinutes = 5,
            phases = listOf(
                BreathPhaseSpec(
                    label = "Gentle Inhale",
                    gentleCue = "Breathe in smoothly for four unhurried counts",
                    durationSec = 4,
                    motion = BreathMotion.INHALE,
                    chimeNoteIndex = 2
                ),
                BreathPhaseSpec(
                    label = "Gentle Exhale",
                    gentleCue = "Breathe out smoothly for four equal, softening counts",
                    durationSec = 4,
                    motion = BreathMotion.EXHALE,
                    chimeNoteIndex = 0
                )
            ),
            benefits = listOf(
                "Simple, rhythmic cadence that is easy to follow even with eyes closed.",
                "Helps quiet bedtime restlessness and builds a comforting breath anchor for birth.",
                "Zero breath-holding makes it completely gentle at any stage of pregnancy."
            ),
            closingAffirmation = "You carry a steady sanctuary of calm within every breath."
        )
    )

    fun recommendedForTrimester(trimester: Int): PranayamaPractice = when (trimester) {
        1 -> practices[2] // Dirgha Swasa for grounding & nausea calm
        2 -> practices[0] // Anulom Vilom for harmonious energy
        else -> practices[1] // Bhramari for third-trimester serenity & sound bonding
    }
}
