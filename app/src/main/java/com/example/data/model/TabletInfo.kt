package com.example.data.model

import kotlin.math.abs

/**
 * General information about a common pregnancy tablet, shown behind its "i" button.
 * Based on NHS and MedlinePlus medicine pages; it never replaces the doctor's instructions.
 */
enum class TabletInfo(
    private val namePattern: Regex,
    val title: String,
    val why: String,
    val whenToTake: String,
    val tip: String,
    val sideEffects: String
) {
    FOLIC_ACID(
        Regex("\\bfol(ic|ate)", RegexOption.IGNORE_CASE),
        "Folic acid",
        "Helps your baby's brain and spine form well, especially in the first 12 weeks.",
        "Any time of day, with or without food.",
        "Take folic acid at the same time each day so it becomes a habit.",
        "Usually well tolerated. Some people feel bloated, windy or slightly sick."
    ),
    IRON(
        Regex("\\b(iron|ferrous|ferric)\\b", RegexOption.IGNORE_CASE),
        "Iron",
        "Helps your body make the extra blood you and your baby need, and prevents anaemia.",
        "Works best on an empty stomach. If it upsets your tummy, take it with or after food.",
        "Iron is absorbed better with vitamin C, such as orange or lemon water. Keep it away from tea, coffee, milk and calcium.",
        "Constipation or loose stools, tummy pain, feeling sick and dark stools are common."
    ),
    CALCIUM(
        Regex("\\bcalcium\\b", RegexOption.IGNORE_CASE),
        "Calcium and vitamin D3",
        "Supports your baby's bones and teeth and protects your own.",
        "With or just after food, with a full glass of water.",
        "Keep calcium and iron about 2 hours apart, because calcium makes iron harder to absorb.",
        "Constipation, burping or an upset stomach."
    ),
    THYROID(
        Regex("\\b(levo)?thyro", RegexOption.IGNORE_CASE),
        "Thyroid tablet",
        "Keeps your thyroid hormone steady, which matters for your health and your baby's growth.",
        "On an empty stomach with water, 30 to 60 minutes before breakfast, tea, coffee or other medicines.",
        "Iron and calcium can weaken a thyroid tablet. Ask your doctor how long to leave between them; 4 hours is often advised.",
        "Trouble sleeping, headaches, sweating or feeling anxious can mean the dose needs checking."
    ),
    OMEGA_3(
        Regex("\\b(omega|dha)\\b", RegexOption.IGNORE_CASE),
        "Omega-3 DHA",
        "DHA is a healthy fat found in your baby's growing brain and eyes.",
        "With a meal is usually easiest on the stomach.",
        "Taking omega-3 with food can reduce the fishy aftertaste.",
        "A fishy aftertaste or a mild upset stomach."
    ),
    PROGESTERONE(
        Regex("\\bprogesterone\\b", RegexOption.IGNORE_CASE),
        "Progesterone",
        "A hormone that doctors sometimes prescribe to support a pregnancy.",
        "Exactly as prescribed, often in the evening or at bedtime.",
        "Progesterone can make you sleepy or dizzy, so get up slowly after taking it.",
        "Headache, tender breasts, tiredness, dizziness or an upset stomach. " +
            "Get medical help straight away for chest pain, trouble breathing, a painful swollen leg or bleeding."
    ),
    VITAMIN_D3(
        Regex("\\bvitamin\\s*d3?\\b", RegexOption.IGNORE_CASE),
        "Vitamin D3",
        "Helps your body absorb calcium for your baby's growing bones and teeth, and supports your immunity.",
        "With your main meal (it absorbs best with a little healthy fat).",
        "Deficiency is common in India even with sunlight; follow the exact dose your doctor advises.",
        "Usually well tolerated at normal doses. Avoid taking extra high-dose sachets without a doctor's advice."
    ),
    VITAMIN_B12(
        Regex("\\b(vitamin\\s*)?b12\\b|\\bmethylcobalamin\\b", RegexOption.IGNORE_CASE),
        "Vitamin B12",
        "Supports your baby's brain and nerve development and helps prevent anaemia, especially on vegetarian diets.",
        "Any time of day, with or after food.",
        "Often paired with folic acid and iron in Indian prenatal plans; confirm your blood test level with your doctor.",
        "Usually very well tolerated. Rarely, mild stomach upset."
    ),
    PRENATAL_MULTI(
        Regex("\\bprenatal\\s*multi|\\bmultivitamin\\b", RegexOption.IGNORE_CASE),
        "Prenatal multivitamin",
        "Covers key vitamins and minerals together when your doctor recommends an all-in-one prenatal tablet.",
        "With or just after a meal and a full glass of water.",
        "Check with your doctor if your multivitamin already contains iron or calcium before adding separate tablets.",
        "Mild nausea, constipation or darker stools if it contains iron."
    ),
    PROTEIN(
        Regex("\\bprotein\\b", RegexOption.IGNORE_CASE),
        "Prenatal protein powder",
        "Helps meet higher daily protein needs in the second and third trimesters for your baby's tissue growth.",
        "Mixed in warm milk or water as a mid-morning or evening snack, as advised by your doctor.",
        "Keep iron tablets away from milk-based protein drinks by about 2 hours.",
        "Mild bloating or fullness. Check sugar content if you have gestational diabetes."
    ),
    DOXYLAMINE_B6(
        Regex("\\bdoxylamine\\b", RegexOption.IGNORE_CASE),
        "Doxylamine and vitamin B6",
        "Often prescribed in early pregnancy for morning sickness and nausea when small meals alone are not enough.",
        "Exactly as prescribed, commonly at bedtime because it can make you sleepy.",
        "Get up slowly from bed, and do not take more than your doctor's dose.",
        "Drowsiness, dry mouth or mild dizziness. Talk to your doctor if you still cannot keep fluids down."
    ),
    VITAMIN_B6(
        Regex("\\b(vitamin\\s*)?b6\\b|\\bpyridoxine\\b", RegexOption.IGNORE_CASE),
        "Vitamin B6 (pyridoxine)",
        "Helps ease mild nausea in early pregnancy and supports healthy nerve development.",
        "With food and water, as directed by your doctor.",
        "Works alongside small frequent meals, ginger or lemon water.",
        "Usually gentle at prescribed doses. Avoid high over-the-counter doses."
    ),
    MAGNESIUM(
        Regex("\\bmagnesium\\b", RegexOption.IGNORE_CASE),
        "Magnesium",
        "Sometimes advised by doctors to help ease pregnancy leg cramps and support muscle and nerve comfort.",
        "With food or at bedtime, as prescribed.",
        "Ask your doctor before adding magnesium alongside calcium or iron tablets.",
        "Soft stools or mild tummy upset."
    ),
    ASPIRIN(
        Regex("\\baspirin\\b|\\becosprin\\b", RegexOption.IGNORE_CASE),
        "Low-dose aspirin",
        "Only take if your doctor prescribes it; commonly used to lower the risk of high blood pressure in pregnancy.",
        "After dinner or as directed by your doctor, at the same time each day.",
        "Never start, stop or change aspirin on your own — always follow your OB-GYN's plan.",
        "Mild stomach upset or easier bruising. Call your doctor right away for any bleeding."
    ),
    L_ARGININE(
        Regex("\\bl-?arginine\\b|\\barginine\\b", RegexOption.IGNORE_CASE),
        "L-Arginine",
        "An amino acid sometimes prescribed by OB-GYNs to support blood flow to the placenta and baby.",
        "Dissolved in water as directed by your doctor, usually once or twice daily.",
        "Only take when specifically prescribed by your doctor, and check sugar content if monitoring glucose.",
        "Mild bloating, nausea or stomach upset."
    );

    companion object {
        fun forName(name: String): TabletInfo? = entries.firstOrNull { it.namePattern.containsMatchIn(name) }
    }
}

/** Explains why this tablet should not be taken so close to one of [others]; null if there is no clash. */
fun timingClash(name: String, minuteOfDay: Int, others: List<PrenatalTablet>): String? {
    val info = TabletInfo.forName(name) ?: return null
    return others.firstNotNullOfOrNull { other ->
        val pair = setOf(info, TabletInfo.forName(other.name))
        val apart = abs(minuteOfDay - other.minuteOfDay())
        when {
            pair == setOf(TabletInfo.IRON, TabletInfo.CALCIUM) && apart < 120 ->
                "Close to ${other.name} (${other.timeLabel}). Iron and calcium are better about 2 hours apart."
            TabletInfo.THYROID in pair && (TabletInfo.IRON in pair || TabletInfo.CALCIUM in pair) && apart < 240 ->
                "Close to ${other.name} (${other.timeLabel}). Ask your doctor how long to leave between them."
            else -> null
        }
    }
}

/** Notes that earlier versions filled in themselves. They could contradict the meal the user picked. */
private val AUTOMATIC_NOTES = setOf(
    "After breakfast for healthy baby development",
    "Take with water/citrus; keep 2 hrs away from Calcium",
    "After lunch; avoid taking together with Iron",
    "Take 30–45 min before morning tea or food",
    "Supports baby's brain & eye growth",
    "Take before sleep as advised by doctor",
    "After breakfast for healthy neural tube growth",
    "After lunch • keep 2 hrs apart from Iron",
    "After lunch • keep 2 hrs away from Iron",
    "After dinner with water or citrus for better absorption",
    "After breakfast (adjust per your OB-GYN)",
    "After dinner with water or amla/citrus"
)

/** The note the user wrote, leaving out text the app used to add by itself. */
fun PrenatalTablet.ownNotes(): String = notes.takeUnless { it.trim() in AUTOMATIC_NOTES }.orEmpty()
