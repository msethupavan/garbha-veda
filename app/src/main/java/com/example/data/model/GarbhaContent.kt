package com.example.data.model

data class WeekGrowthInfo(
    val week: Int,
    val sizeMetaphor: String,
    val indianSymbol: String,
    val lengthCm: String,
    val weightGrams: String,
    val babyHighlight: String,
    val motherWellnessTip: String,
    val garbhaSanskarPractice: String,
    val partnerAction: String
)

data class PregnancyTriviaQuestion(
    val id: String,
    val trimester: Int,
    val weekRange: String,
    val topic: String = "Baby Growth",
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class DharmaStory(
    val id: String,
    val title: String,
    val scriptureSource: String,
    val virtueTag: String,
    val readingMinutes: Int,
    val recommendedTrimester: String,
    val sanskritBlessing: String,
    val blessingMeaning: String,
    val summary: String,
    val paragraphs: List<String>,
    val reflectionForBaby: String
)

object GarbhaContentCatalog {

    private val milestonesByWeek: List<WeekGrowthInfo> = listOf(
        WeekGrowthInfo(
            week = 4,
            sizeMetaphor = "Mustard Seed",
            indianSymbol = "Sarson (Rai)",
            lengthCm = "0.2 cm",
            weightGrams = "< 1 g",
            babyHighlight = "A sacred spark of life has nestled gently in the womb, forming the foundation of the nervous system.",
            motherWellnessTip = "Begin daily folic acid, warm nourishing meals, and calm early sleep.",
            garbhaSanskarPractice = "Whisper a welcoming sankalpa (loving intention) with both palms resting over your belly.",
            partnerAction = "Prepare a glass of warm water with soaked raisins and share a quiet 5-minute gratitude talk."
        ),
        WeekGrowthInfo(
            week = 6,
            sizeMetaphor = "Cardamom Pod",
            indianSymbol = "Elaichi",
            lengthCm = "0.6 cm",
            weightGrams = "< 1 g",
            babyHighlight = "A tiny rhythmic heartbeat begins to flutter, beating nearly twice as fast as yours.",
            motherWellnessTip = "Sip ginger-tulsi warm infusion if morning nausea appears; eat small sattvic portions.",
            garbhaSanskarPractice = "Listen to 10 minutes of soft tanpura drone with eyes closed to settle the nervous system.",
            partnerAction = "Take over evening kitchen chores so mother can rest away from screens."
        ),
        WeekGrowthInfo(
            week = 8,
            sizeMetaphor = "Lotus Seed",
            indianSymbol = "Makhana",
            lengthCm = "1.6 cm",
            weightGrams = "1 g",
            babyHighlight = "Tiny fingers, toes, and delicate facial features are gently sculpting themselves.",
            motherWellnessTip = "Stay hydrated with coconut water or warm jeera water throughout the day.",
            garbhaSanskarPractice = "Practice slow Bhramari (humming bee breath) for 5 gentle rounds.",
            partnerAction = "Join the first prenatal ultrasound visit and write a short welcome note in Milestones."
        ),
        WeekGrowthInfo(
            week = 10,
            sizeMetaphor = "Indian Gooseberry",
            indianSymbol = "Amla",
            lengthCm = "3.1 cm",
            weightGrams = "4 g",
            babyHighlight = "Vital organs are formed and your little one now makes tiny spontaneous stretches.",
            motherWellnessTip = "Enjoy vitamin C-rich seasonal fruits and gentle morning sunlight for Vitamin D.",
            garbhaSanskarPractice = "Read the story of Prahlada aloud in a soft, rhythmic voice.",
            partnerAction = "Offer a warm foot massage before bedtime with a drop of sesame or almond oil."
        ),
        WeekGrowthInfo(
            week = 12,
            sizeMetaphor = "Sweet Lime",
            indianSymbol = "Nimbu",
            lengthCm = "5.4 cm",
            weightGrams = "14 g",
            babyHighlight = "Reflexes awaken! Baby can curl tiny fingers and gently open and close the mouth.",
            motherWellnessTip = "Energy often begins returning as the first trimester gracefully concludes.",
            garbhaSanskarPractice = "Spend 15 minutes in nature or looking at green foliage instead of phone feeds.",
            partnerAction = "Plan a peaceful evening walk together and talk about names or blessings for baby."
        ),
        WeekGrowthInfo(
            week = 14,
            sizeMetaphor = "Ripe Chickoo",
            indianSymbol = "Sapota",
            lengthCm = "8.7 cm",
            weightGrams = "43 g",
            babyHighlight = "Baby begins making tiny facial expressions like squinting and gentle smiles.",
            motherWellnessTip = "Include iron-rich leafy greens, dates, and lentils to support growing blood volume.",
            garbhaSanskarPractice = "Play the Vedic Mandala Raga Echo game slowly for calm visual-musical harmony.",
            partnerAction = "Read a Sanatana Dharma story aloud while mother rests with closed eyes."
        ),
        WeekGrowthInfo(
            week = 16,
            sizeMetaphor = "Ripe Guava",
            indianSymbol = "Amrood",
            lengthCm = "11.6 cm",
            weightGrams = "100 g",
            babyHighlight = "Delicate bones in the inner ear are forming — baby will soon hear the warmth of your voice!",
            motherWellnessTip = "Begin sleeping comfortably on your left side with a supportive pillow.",
            garbhaSanskarPractice = "Hum a simple lullaby or Gayatri mantra softly at the same time each evening.",
            partnerAction = "Speak close to the belly each evening — baby is learning to recognize Pita's voice too."
        ),
        WeekGrowthInfo(
            week = 18,
            sizeMetaphor = "Sweet Pomegranate",
            indianSymbol = "Anar",
            lengthCm = "14.2 cm",
            weightGrams = "190 g",
            babyHighlight = "Baby can now hear your heartbeat and soothing ambient sounds like gentle rain and flute!",
            motherWellnessTip = "You may notice the first butterfly-like flutters (quickening) — log them in Milestones.",
            garbhaSanskarPractice = "Use Eyes-Rest Sanctuary mode with Sacred River soundscape for 20 minutes.",
            partnerAction = "Prepare a bowl of fresh pomegranate seeds and send a warm blessing pulse."
        ),
        WeekGrowthInfo(
            week = 20,
            sizeMetaphor = "Halfway Mango",
            indianSymbol = "Kesar Aam",
            lengthCm = "25.6 cm",
            weightGrams = "300 g",
            babyHighlight = "Halfway milestone! Taste buds are developing and baby swallows gentle amniotic fluid.",
            motherWellnessTip = "Celebrate the mid-pregnancy scan and keep posture tall during walks.",
            garbhaSanskarPractice = "Write a heartfelt Halfway Letter to Baby together in the shared Milestone Notes.",
            partnerAction = "Schedule and attend the anomaly scan together, jotting down all questions beforehand."
        ),
        WeekGrowthInfo(
            week = 22,
            sizeMetaphor = "Small Papaya",
            indianSymbol = "Papita",
            lengthCm = "27.8 cm",
            weightGrams = "430 g",
            babyHighlight = "Eyebrows, eyelashes, and sense of touch are blossoming — baby responds to gentle belly strokes.",
            motherWellnessTip = "Elevate feet for 15 minutes in the afternoon to ease circulation.",
            garbhaSanskarPractice = "Trace slow clockwise circles on the belly during Lotus Breath Sync.",
            partnerAction = "Place your hand gently on the belly during evening story time to feel baby respond."
        ),
        WeekGrowthInfo(
            week = 24,
            sizeMetaphor = "Sweet Corn Ear",
            indianSymbol = "Bhutta",
            lengthCm = "30.0 cm",
            weightGrams = "600 g",
            babyHighlight = "Baby's inner ear balance develops, letting baby sense gentle swaying when you walk.",
            motherWellnessTip = "Ask your doctor about the routine glucose screening and keep hydration steady.",
            garbhaSanskarPractice = "Share the story of Dhruva's Steadfast Star for inner calm and clarity.",
            partnerAction = "Help set a screen-free hour after 8 PM for both husband and wife."
        ),
        WeekGrowthInfo(
            week = 26,
            sizeMetaphor = "Cluster of Marigolds",
            indianSymbol = "Genda Phool",
            lengthCm = "35.6 cm",
            weightGrams = "760 g",
            babyHighlight = "Baby's eyes begin opening and can sense warm golden sunlight filtering through the belly.",
            motherWellnessTip = "Sit in gentle morning sunshine for 10 minutes while practicing deep diaphragmatic breaths.",
            garbhaSanskarPractice = "Play the Twilight Diya Pond game gently whenever baby is playfully awake.",
            partnerAction = "Check upcoming doctor appointments and ensure prenatal vitamins are stocked."
        ),
        WeekGrowthInfo(
            week = 28,
            sizeMetaphor = "Tender Green Coconut",
            indianSymbol = "Nariyal",
            lengthCm = "37.6 cm",
            weightGrams = "1,000 g",
            babyHighlight = "Welcome to Trimester 3! Baby enters REM dream sleep cycles and recognizes familiar lullabies.",
            motherWellnessTip = "Start gentle daily kick counting — aim for calm awareness of baby's active rhythm.",
            garbhaSanskarPractice = "Play the same soothing Temple Chimes soundscape nightly so baby associates it with peace.",
            partnerAction = "Check in on daily kick logs and celebrate reaching 1 kilogram of healthy growth."
        ),
        WeekGrowthInfo(
            week = 30,
            sizeMetaphor = "Fresh Cabbage",
            indianSymbol = "Patta Gobhi",
            lengthCm = "39.9 cm",
            weightGrams = "1,320 g",
            babyHighlight = "Rapid brain folds develop as baby processes voices, rhythm, and maternal serenity.",
            motherWellnessTip = "Eat smaller, warm, easily digestible meals with a teaspoon of pure ghee if advised.",
            garbhaSanskarPractice = "Listen to the story of Ashtavakra with eyes closed in Sanctuary mode.",
            partnerAction = "Give gentle upper-back and shoulder acupressure while listening to forest breeze audio."
        ),
        WeekGrowthInfo(
            week = 32,
            sizeMetaphor = "Golden Muskmelon",
            indianSymbol = "Kharbuja",
            lengthCm = "42.4 cm",
            weightGrams = "1,700 g",
            babyHighlight = "Baby practices rhythmic breathing movements and stretches joyfully inside the cozy womb.",
            motherWellnessTip = "Prioritize afternoon naps and limit late-night screen brightness completely.",
            garbhaSanskarPractice = "Practice 10 minutes of slow 4-4-6 Lotus Breath Sync before sleep.",
            partnerAction = "Organize the hospital bag checklist together in Milestone Notes."
        ),
        WeekGrowthInfo(
            week = 34,
            sizeMetaphor = "Ripe Pineapple",
            indianSymbol = "Ananas",
            lengthCm = "45.0 cm",
            weightGrams = "2,150 g",
            babyHighlight = "Baby's nervous system and lungs mature steadily; familiar voices visibly slow baby's heart rate in calm.",
            motherWellnessTip = "Keep hydrated, practice gentle pelvic tilts, and listen to your body's cues for rest.",
            garbhaSanskarPractice = "Recite or listen to Savitri's story of grace and quiet courage.",
            partnerAction = "Confirm hospital route, doctor emergency numbers, and upcoming bi-weekly checkups."
        ),
        WeekGrowthInfo(
            week = 36,
            sizeMetaphor = "Sweet Honeydew",
            indianSymbol = "Sarda Melon",
            lengthCm = "47.4 cm",
            weightGrams = "2,620 g",
            babyHighlight = "Chubby cheeks and rosy skin fill out as baby settles gently into a head-down nest.",
            motherWellnessTip = "Weekly prenatal visits begin — bring all questions noted in your shared Care tab.",
            garbhaSanskarPractice = "Visualize a smooth, joyful, peaceful arrival surrounded by loving family warmth.",
            partnerAction = "Keep your phone charged and send reassuring morning & evening blessings."
        ),
        WeekGrowthInfo(
            week = 38,
            sizeMetaphor = "Sacred Ash Gourd",
            indianSymbol = "Petha",
            lengthCm = "49.8 cm",
            weightGrams = "3,080 g",
            babyHighlight = "Baby is full term! Tiny grasping reflexes are strong and ready to hold your finger.",
            motherWellnessTip = "Stay calm, take unhurried walks, enjoy warm saffron-milk if comfortable, and rest eyes often.",
            garbhaSanskarPractice = "Read Ganesha's Wisdom story — celebrating parents as baby's whole loving universe.",
            partnerAction = "Prepare a calm welcome playlist of the exact nature sounds baby loved in the womb."
        ),
        WeekGrowthInfo(
            week = 40,
            sizeMetaphor = "Ripe Watermelon",
            indianSymbol = "Tarbooz",
            lengthCm = "51.2 cm",
            weightGrams = "3,460 g",
            babyHighlight = "Your little lotus is ready to blossom into your arms! Every calm breath brings you closer.",
            motherWellnessTip = "Trust your body's ancient wisdom; breathe slowly through each wave with your partner beside you.",
            garbhaSanskarPractice = "Rest in quiet stillness with gentle rhythmic heartbeat vibrations and gratitude for this sacred journey.",
            partnerAction = "Be the anchor of calm — guide her breathing and whisper loving affirmations."
        )
    )

    fun growthForWeek(week: Int): WeekGrowthInfo {
        val clamped = week.coerceIn(4, 40)
        return milestonesByWeek.minByOrNull { kotlin.math.abs(it.week - clamped) } ?: milestonesByWeek.first()
    }

    val triviaQuestions: List<PregnancyTriviaQuestion> = listOf(
        // ==================== TRIMESTER 1 (12 Essential Questions) ====================
        PregnancyTriviaQuestion(
            id = "t1_1",
            trimester = 1,
            weekRange = "Weeks 5–6",
            topic = "Baby Growth",
            question = "Around which pregnancy week does your baby's tiny heart usually begin its first rhythmic beat?",
            options = listOf("Week 3", "Week 6", "Week 12", "Week 16"),
            correctIndex = 1,
            explanation = "By Week 6, your baby's tiny heart tube begins fluttering at around 100–120 gentle beats per minute."
        ),
        PregnancyTriviaQuestion(
            id = "t1_2",
            trimester = 1,
            weekRange = "Weeks 4–12",
            topic = "Nutrition",
            question = "Which vital nutrient before and during early pregnancy helps prevent neural tube defects in baby's brain and spine?",
            options = listOf("Folate (Folic Acid)", "Extra Sodium", "Vitamin K only", "Caffeine"),
            correctIndex = 0,
            explanation = "The neural tube closes very early in Trimester 1, making daily Folate (folic acid) from prenatal tablets, lentils, and leafy greens essential."
        ),
        PregnancyTriviaQuestion(
            id = "t1_3",
            trimester = 1,
            weekRange = "Weeks 4–13",
            topic = "Baby Growth",
            question = "During which trimester do a baby's major internal organs first form (organogenesis)?",
            options = listOf(
                "First Trimester",
                "Second Trimester",
                "Third Trimester",
                "Only after birth"
            ),
            correctIndex = 0,
            explanation = "Major organs begin forming during the First Trimester, which is why gentle nutrition, avoiding toxins, and checking medications with your OB-GYN matter so much early on."
        ),
        PregnancyTriviaQuestion(
            id = "t1_4",
            trimester = 1,
            weekRange = "Weeks 4–13",
            topic = "Safety & Diet",
            question = "What is the widely recommended daily caffeine limit during pregnancy (counting tea, coffee, cola, and chocolate)?",
            options = listOf(
                "Under 200 mg per day (about 1 mug of coffee or 2 light cups of tea)",
                "Up to 600 mg per day",
                "1,000 mg per day",
                "Caffeine is not absorbed during pregnancy"
            ),
            correctIndex = 0,
            explanation = "Caffeine crosses the placenta and is metabolized much more slowly in pregnancy, so staying under 200 mg/day helps protect healthy birth weight and restful sleep."
        ),
        PregnancyTriviaQuestion(
            id = "t1_5",
            trimester = 1,
            weekRange = "Weeks 4–13",
            topic = "Food Safety",
            question = "Which foods should expecting mothers strictly avoid to prevent harmful bacteria like Listeria or Salmonella?",
            options = listOf(
                "Well-cooked moong dal and steamed vegetables",
                "Unpasteurized milk/cheeses, raw sprouts, and raw or undercooked seafood",
                "Pasteurized homemade curd and thoroughly washed fruits",
                "Soaked and peeled almonds"
            ),
            correctIndex = 1,
            explanation = "Always boil or choose pasteurized milk, steam sprouts lightly, and eat freshly cooked hot foods to avoid foodborne infections."
        ),
        PregnancyTriviaQuestion(
            id = "t1_6",
            trimester = 1,
            weekRange = "Weeks 8–12",
            topic = "Baby Senses",
            question = "Which sense is the very FIRST to begin developing in a growing baby inside the womb?",
            options = listOf("Full color sight", "Touch", "Smell", "Balance"),
            correctIndex = 1,
            explanation = "Touch receptors around the baby's face and mouth begin forming as early as Week 8, making touch the earliest awakening sense."
        ),
        PregnancyTriviaQuestion(
            id = "t1_7",
            trimester = 1,
            weekRange = "Weeks 6–12",
            topic = "Wellness",
            question = "What simple eating habit best helps soothe morning nausea and early pregnancy acidity?",
            options = listOf(
                "Skipping breakfast until 1 PM",
                "Eating 5–6 small, light, bland meals every 2–3 hours",
                "Drinking very spicy tea on an empty stomach",
                "Eating one huge heavy meal at midnight"
            ),
            correctIndex = 1,
            explanation = "An empty stomach worsens nausea and acid buildup. Small frequent portions — plus a dry cracker or roasted makhana on waking — keep blood sugar steady."
        ),
        PregnancyTriviaQuestion(
            id = "t1_8",
            trimester = 1,
            weekRange = "Weeks 6–13",
            topic = "Garbha Sanskar",
            question = "Why do both Ayurveda and modern obstetrics value slow rhythmic breathing and calm evening rest from Trimester 1?",
            options = listOf(
                "They lower stress hormones (cortisol) and support steady placental circulation",
                "They replace prenatal checkups",
                "They only help in Week 39",
                "They stop the baby from moving"
            ),
            correctIndex = 0,
            explanation = "Calm maternal breathing lowers cortisol and activates the body's relaxation response, creating a peaceful, oxygen-rich sanctuary for baby."
        ),
        PregnancyTriviaQuestion(
            id = "t1_9",
            trimester = 1,
            weekRange = "Weeks 6–12",
            topic = "Hydration",
            question = "If plain water triggers nausea in early pregnancy, what is a safe, soothing way to stay hydrated?",
            options = listOf(
                "Avoid all liquids until evening",
                "Take small sips of tender coconut water, lemon-mint water, or diluted jeera water",
                "Drink energy drinks",
                "Drink ice-cold soda all day"
            ),
            correctIndex = 1,
            explanation = "Small frequent sips of room-temperature coconut water, lemon-ginger water, or clear soups restore electrolytes gently without triggering gag reflexes."
        ),
        PregnancyTriviaQuestion(
            id = "t1_10",
            trimester = 1,
            weekRange = "Weeks 4–13",
            topic = "Safety & Care",
            question = "Before taking any over-the-counter medicine or strong herbal kadha/choorna during pregnancy, what should you always do?",
            options = listOf(
                "Assume anything labeled 'natural' is automatically safe",
                "Confirm with your OB-GYN or healthcare provider first",
                "Double the adult dose",
                "Ask on social media instead of your doctor"
            ),
            correctIndex = 1,
            explanation = "Even natural herbs and common OTC tablets can cross the placenta or stimulate contractions — always check with your OB-GYN first."
        ),
        PregnancyTriviaQuestion(
            id = "t1_11",
            trimester = 1,
            weekRange = "Weeks 8–13",
            topic = "Movement",
            question = "For most uncomplicated pregnancies (with doctor approval), what kind of movement is healthiest?",
            options = listOf(
                "Complete bed rest for all 9 months",
                "Gentle daily walking and pregnancy-safe stretches at a comfortable talk pace",
                "High-impact contact sports",
                "Hot sauna workouts"
            ),
            correctIndex = 1,
            explanation = "Gentle daily walking (20–30 min) supports mood, circulation, digestion, and sleep — just avoid overheating and always follow your doctor's advice."
        ),
        PregnancyTriviaQuestion(
            id = "t1_12",
            trimester = 1,
            weekRange = "Weeks 7–12",
            topic = "Mother Care",
            question = "Why do many mothers feel unusually sleepy and tired during the first trimester even though baby is still tiny?",
            options = listOf(
                "Rising progesterone, placenta building, and growing blood volume take huge energy",
                "It means something is always wrong",
                "Because the baby is already 3 kilograms",
                "Because drinking water makes you sleepy"
            ),
            correctIndex = 0,
            explanation = "Building the entire placenta and surging progesterone require tremendous metabolic work. Honoring extra rest is one of the best gifts you can give yourself!"
        ),

        // ==================== TRIMESTER 2 (12 Essential Questions) ====================
        PregnancyTriviaQuestion(
            id = "t2_1",
            trimester = 2,
            weekRange = "Weeks 18–24",
            topic = "Baby Senses",
            question = "Around Weeks 18–24, which remarkable sense awakens so baby can start hearing mother's heartbeat and father's voice?",
            options = listOf("Full color vision", "Hearing", "Reading", "Walking reflexes"),
            correctIndex = 1,
            explanation = "Inner-ear bones harden around Week 18–22, allowing baby to hear your heartbeat, soothing ragas, mantras, and both parents' loving voices."
        ),
        PregnancyTriviaQuestion(
            id = "t2_2",
            trimester = 2,
            weekRange = "Weeks 16–22",
            topic = "Baby Growth",
            question = "What is the special name for the very first butterfly-like baby flutters a mother feels?",
            options = listOf("Quickening", "Lullabying", "Blooming", "Nesting"),
            correctIndex = 0,
            explanation = "'Quickening' describes those magical first gentle flutters, typically noticed between Weeks 16 and 22 (sometimes slightly earlier in second pregnancies)."
        ),
        PregnancyTriviaQuestion(
            id = "t2_3",
            trimester = 2,
            weekRange = "Weeks 20–27",
            topic = "Safe Sleep",
            question = "From mid-pregnancy onward, why do doctors recommend sleeping on your left side instead of flat on your back?",
            options = listOf(
                "It keeps the heavy uterus from pressing on the vena cava vein, maximizing blood flow to baby",
                "It stops the baby from kicking",
                "It makes baby grow twice as fast overnight",
                "It prevents dreams"
            ),
            correctIndex = 0,
            explanation = "Lying flat on your back can compress the inferior vena cava, causing dizziness and reducing placental blood flow. Left-side sleeping with a pillow between knees keeps circulation optimal."
        ),
        PregnancyTriviaQuestion(
            id = "t2_4",
            trimester = 2,
            weekRange = "Weeks 18–22",
            topic = "Prenatal Scans",
            question = "What is the primary purpose of the mid-pregnancy 'Anomaly Scan' (typically done between Weeks 18 and 22)?",
            options = listOf(
                "Only to check mother's height",
                "A detailed check of baby's organs, spine, heart, limbs, placenta position, and fluid levels",
                "To schedule the exact hour of birth",
                "To test blood sugar"
            ),
            correctIndex = 1,
            explanation = "The targeted 18–22 week Anomaly Scan gives your OB-GYN a thorough look at baby's structural growth and placental placement."
        ),
        PregnancyTriviaQuestion(
            id = "t2_5",
            trimester = 2,
            weekRange = "Weeks 24–28",
            topic = "Prenatal Tests",
            question = "What routine screening test is usually done between Weeks 24 and 28 to check for Gestational Diabetes?",
            options = listOf(
                "Oral Glucose Tolerance Test (OGTT / Glucose Challenge)",
                "Eye vision chart test",
                "Hearing test",
                "Dental X-ray"
            ),
            correctIndex = 0,
            explanation = "Pregnancy hormones can temporarily raise blood sugar. Catching Gestational Diabetes early through the 24–28 week glucose test keeps both mother and baby safe and healthy."
        ),
        PregnancyTriviaQuestion(
            id = "t2_6",
            trimester = 2,
            weekRange = "Weeks 14–27",
            topic = "Nutrition",
            question = "Why is pairing iron-rich foods (like palak, dal, or iron tablets) with Vitamin C (lemon, amla, or orange) so helpful?",
            options = listOf(
                "Vitamin C significantly boosts your body's absorption of iron",
                "Vitamin C cancels out iron",
                "It makes food taste salty",
                "It replaces all water intake"
            ),
            correctIndex = 0,
            explanation = "Vitamin C converts plant/supplement iron into a form your gut absorbs far better, helping prevent iron-deficiency anemia and fatigue."
        ),
        PregnancyTriviaQuestion(
            id = "t2_7",
            trimester = 2,
            weekRange = "Weeks 14–27",
            topic = "Nutrition",
            question = "Why do doctors advise spacing Iron and Calcium tablets (or milk/tea) at least 2 hours apart?",
            options = listOf(
                "Calcium and tea tannins block iron from absorbing well when taken together",
                "They change color in the bottle",
                "Calcium cannot be taken in the afternoon",
                "There is no reason to space them"
            ),
            correctIndex = 0,
            explanation = "Calcium competes with iron for absorption in the gut, and tea/coffee tannins bind to iron. Spacing them by 2 hours ensures you get full benefit from both!"
        ),
        PregnancyTriviaQuestion(
            id = "t2_8",
            trimester = 2,
            weekRange = "Weeks 14–27",
            topic = "Mother Care",
            question = "By roughly how much does a pregnant mother's blood volume increase to nourish the placenta and growing baby?",
            options = listOf("About 5%", "Nearly 45–50%", "It decreases by 20%", "It stays exactly the same"),
            correctIndex = 1,
            explanation = "Maternal blood volume rises by nearly 50%! That's why adequate iron, protein, and daily hydration (8+ glasses) are vital for steady energy."
        ),
        PregnancyTriviaQuestion(
            id = "t2_9",
            trimester = 2,
            weekRange = "Weeks 21–26",
            topic = "Baby Senses",
            question = "Can your baby taste subtle flavors from the nutritious meals mother enjoys during Trimester 2?",
            options = listOf(
                "No, taste buds appear only after age one",
                "Yes — mild aromatic flavors gently infuse the amniotic fluid",
                "Only ice-cold drinks",
                "Only salt"
            ),
            correctIndex = 1,
            explanation = "By Weeks 21–24, baby's taste buds mature! Eating varied fruits, greens, dals, and gentle spices like cardamom introduces healthy flavor preferences early."
        ),
        PregnancyTriviaQuestion(
            id = "t2_10",
            trimester = 2,
            weekRange = "Weeks 20–27",
            topic = "Warning Signs",
            question = "Which set of symptoms should prompt an IMMEDIATE call to your OB-GYN or clinic?",
            options = listOf(
                "Mild afternoon sleepiness",
                "Vaginal bleeding, fluid leaking, severe persistent headache/blurry vision, or sudden face/hand swelling",
                "Feeling hungry every 3 hours",
                "Baby kicking playfully after dinner"
            ),
            correctIndex = 1,
            explanation = "Bleeding, fluid leakage, severe headaches/vision changes, sudden facial/hand swelling, or high fever can signal preeclampsia or urgent issues — always call your doctor right away."
        ),
        PregnancyTriviaQuestion(
            id = "t2_11",
            trimester = 2,
            weekRange = "Weeks 18–26",
            topic = "Partner Bonding",
            question = "Why is it wonderful for Pita (father) to speak or read aloud softly near the belly in the evening?",
            options = listOf(
                "Lower-pitched voices carry clearly through amniotic fluid, helping baby recognize Pita's voice at birth",
                "Only mother's voice can be heard inside the womb",
                "It stops baby from sleeping",
                "Baby can only hear loud alarms"
            ),
            correctIndex = 0,
            explanation = "Research shows deeper voice frequencies travel smoothly into the womb — newborns often calm down immediately when they hear a father's familiar loving voice!"
        ),
        PregnancyTriviaQuestion(
            id = "t2_12",
            trimester = 2,
            weekRange = "Weeks 20–27",
            topic = "Mother Care",
            question = "What simple daily habit gently eases mild ankle swelling and heavy legs in mid-to-late pregnancy?",
            options = listOf(
                "Standing still in one spot for hours",
                "Elevating feet for 15 minutes, staying hydrated, and reducing extra salty snacks",
                "Stopping water intake completely",
                "Wearing tight elastic socks"
            ),
            correctIndex = 1,
            explanation = "Resting with feet gently elevated, flexing ankles, staying well-hydrated, and keeping salt light all support healthy circulation."
        ),

        // ==================== TRIMESTER 3 (12 Essential Questions) ====================
        PregnancyTriviaQuestion(
            id = "t3_1",
            trimester = 3,
            weekRange = "Weeks 28–38",
            topic = "Baby Safety",
            question = "Why do doctors recommend daily 'Kick Counts' in Trimester 3, and what is a common reassuring target?",
            options = listOf(
                "To track baby's well-being; feeling about 10 distinct movements within 2 hours (call doctor if movements noticeably drop)",
                "To predict baby's height",
                "Only 1 kick per week is expected",
                "To decide baby's zodiac sign"
            ),
            correctIndex = 0,
            explanation = "Steady daily movement is a reassuring sign of good oxygenation and health. Pick a quiet time when baby is active, and contact your OB-GYN right away if movements suddenly decrease."
        ),
        PregnancyTriviaQuestion(
            id = "t3_2",
            trimester = 3,
            weekRange = "Weeks 28–34",
            topic = "Baby Growth",
            question = "What exciting brain milestone begins around Week 28 when baby enters REM sleep cycles?",
            options = listOf(
                "Baby's brain practices dreaming and early memory consolidation",
                "Baby stops growing",
                "Baby loses hearing temporarily",
                "Baby stops moving"
            ),
            correctIndex = 0,
            explanation = "Around Week 28, rapid eye movement (REM) sleep appears, helping wire trillions of brain connections while baby rests."
        ),
        PregnancyTriviaQuestion(
            id = "t3_3",
            trimester = 3,
            weekRange = "Weeks 30–36",
            topic = "Safe Sleep",
            question = "How does dimming screens and avoiding bright late-night scrolling help both mother and baby?",
            options = listOf(
                "Protects natural melatonin, which crosses the placenta to help regulate baby's day-night rhythm",
                "Makes the phone battery heavier",
                "Stops hydration",
                "Has zero effect on sleep"
            ),
            correctIndex = 0,
            explanation = "Bright blue light suppresses melatonin. Using Eyes-Rest audio mode before bed protects deeper maternal sleep and nurtures baby's circadian rhythm."
        ),
        PregnancyTriviaQuestion(
            id = "t3_4",
            trimester = 3,
            weekRange = "Weeks 37–40",
            topic = "Labor Prep",
            question = "Medically, which gestational window is defined as a 'Full-Term' pregnancy?",
            options = listOf("32–34 weeks", "35–36 weeks", "39 weeks 0 days to 40 weeks 6 days", "44–45 weeks"),
            correctIndex = 2,
            explanation = "While 'early term' starts at 37 weeks, 'full term' is 39–40 weeks — giving baby's lungs, brain, and liver precious final weeks to mature."
        ),
        PregnancyTriviaQuestion(
            id = "t3_5",
            trimester = 3,
            weekRange = "Weeks 34–40",
            topic = "Labor Prep",
            question = "How can you usually tell True Labor contractions apart from Braxton Hicks ('practice') contractions?",
            options = listOf(
                "True labor contractions fade away when you rest or drink water",
                "True labor contractions grow progressively regular, closer together, stronger, and don't stop with rest",
                "True labor only lasts 5 seconds once a day",
                "Braxton Hicks always break your water"
            ),
            correctIndex = 1,
            explanation = "Braxton Hicks are irregular and ease up with water or changing position. True labor settles into a steady, intensifying pattern that dilates the cervix."
        ),
        PregnancyTriviaQuestion(
            id = "t3_6",
            trimester = 3,
            weekRange = "Weeks 36–40",
            topic = "Labor Prep",
            question = "If your water breaks (either a sudden gush or a steady trickle), what is the safest next step?",
            options = listOf(
                "Wait 24 hours without telling anyone",
                "Note the time, color (clear vs green/brown), and odor, and call your OB-GYN or hospital right away",
                "Take a long hot bath first",
                "Go to sleep and check tomorrow"
            ),
            correctIndex = 1,
            explanation = "Once the amniotic sac opens, noting the time and fluid color (clear is expected; greenish/brownish needs prompt evaluation) and calling your care team protects baby from infection."
        ),
        PregnancyTriviaQuestion(
            id = "t3_7",
            trimester = 3,
            weekRange = "Weeks 34–40",
            topic = "Newborn Care",
            question = "What is 'Colostrum' — often lovingly called 'liquid gold' — produced in late pregnancy and the first days after birth?",
            options = listOf(
                "Baby's first bath oil",
                "Thick, concentrated, antibody-rich first breast milk that acts as baby's natural first immunization",
                "A formula powder",
                "A newborn blanket"
            ),
            correctIndex = 1,
            explanation = "Newborns have tiny cherry-sized stomachs! Just a few drops of antibody-packed colostrum per feed coat baby's gut and protect immunity beautifully."
        ),
        PregnancyTriviaQuestion(
            id = "t3_8",
            trimester = 3,
            weekRange = "Weeks 36–40",
            topic = "Newborn Care",
            question = "Why is immediate 'Skin-to-Skin' contact (holding baby bare on parent's chest) encouraged during the first Golden Hour after birth?",
            options = listOf(
                "It naturally stabilizes baby's temperature, heartbeat, blood sugar, and supports early bonding & feeding",
                "It is only done after 1 month",
                "It makes baby colder",
                "Only doctors can hold baby"
            ),
            correctIndex = 0,
            explanation = "Immediate skin-to-skin warmth calms baby's crying, regulates breathing and body heat, and triggers bonding oxytocin for both parent and newborn."
        ),
        PregnancyTriviaQuestion(
            id = "t3_9",
            trimester = 3,
            weekRange = "Weeks 36–40",
            topic = "Newborn Safety",
            question = "According to Newborn Safe Sleep ABC guidelines, how should a baby ALWAYS be placed to sleep?",
            options = listOf(
                "On their stomach with plush pillows",
                "Alone, on their Back, on a firm flat mattress in a bare Crib (no loose blankets, pillows, or toys)",
                "Propped on their side with rolled towels",
                "Under a heavy quilt"
            ),
            correctIndex = 1,
            explanation = "Back-to-sleep on a firm, clear sleep surface dramatically reduces Sudden Infant Death Syndrome (SIDS) risk."
        ),
        PregnancyTriviaQuestion(
            id = "t3_10",
            trimester = 3,
            weekRange = "Weeks 36–40",
            topic = "Newborn Basics",
            question = "What are the soft spots on a newborn's head called, and why are they completely normal?",
            options = listOf(
                "Fontanelles — they let the skull flex safely during birth and give room for rapid brain growth",
                "Bruises from kicking",
                "Hollow spaces that never close",
                "Cartilage ears"
            ),
            correctIndex = 0,
            explanation = "Fontanelles are protected by a tough membrane and naturally allow safe delivery and extraordinary brain growth during baby's first 18 months."
        ),
        PregnancyTriviaQuestion(
            id = "t3_11",
            trimester = 3,
            weekRange = "Weeks 34–40",
            topic = "Baby Senses",
            question = "How do newborns often respond after birth when they hear a soothing mantra, lullaby, or rain sound played regularly in Trimester 3?",
            options = listOf(
                "They recognize the familiar rhythm and settle down more calmly",
                "They forget all sounds within 1 minute of birth",
                "They cannot hear until 6 months old",
                "They only respond to loud beeps"
            ),
            correctIndex = 0,
            explanation = "Babies remember melodies and calm voices heard repeatedly in the womb — playing your favorite Garbha Veda soundscape after birth feels like home!"
        ),
        PregnancyTriviaQuestion(
            id = "t3_12",
            trimester = 3,
            weekRange = "Weeks 32–40",
            topic = "Newborn Fun Fact",
            question = "True or False: Newborn babies are born with hard, bony kneecaps just like adults.",
            options = listOf(
                "True — kneecaps are solid bone at birth",
                "False — newborns have soft flexible cartilage kneecaps that harden into bone in early childhood"
            ),
            correctIndex = 1,
            explanation = "Amazingly, babies are born with soft cartilage instead of bony kneecaps, making birth and early crawling super flexible until bone ossifies between ages 2 and 6!"
        )
    )

    /**
     * Selects a focused daily batch of [setSize] questions (default 5) from the pool for
     * [trimesterFilter] (0 = All 36 questions, 1/2/3 = 12 questions for that trimester).
     * Rotates deterministically every day via [daySeed], and supports bonus sets via [setOffset].
     */
    fun dailyTriviaSet(
        trimesterFilter: Int,
        daySeed: Long = currentUtcEpochDay(),
        setOffset: Int = 0,
        setSize: Int = 5
    ): List<PregnancyTriviaQuestion> {
        val pool = if (trimesterFilter == 0) {
            triviaQuestions
        } else {
            triviaQuestions.filter { it.trimester == trimesterFilter }
        }
        if (pool.size <= setSize) return pool
        val totalSlots = pool.size
        // Step through a deterministic daily permutation so consecutive days feel fresh and balanced
        val shuffledPool = pool.shuffled(java.util.Random(daySeed / 7L + trimesterFilter * 97L))
        val startIndex = (((daySeed + setOffset).toInt() * setSize) % totalSlots + totalSlots) % totalSlots
        return List(setSize) { idx ->
            shuffledPool[(startIndex + idx) % totalSlots]
        }
    }

    fun triviaPoolSize(trimesterFilter: Int): Int {
        return if (trimesterFilter == 0) triviaQuestions.size
        else triviaQuestions.count { it.trimester == trimesterFilter }
    }

    val dharmaStories: List<DharmaStory> = listOf(
        DharmaStory(
            id = "prahlada",
            title = "Prahlada's Devotion in the Womb",
            scriptureSource = "Srimad Bhagavata Purana",
            virtueTag = "Serenity & Faith",
            readingMinutes = 4,
            recommendedTrimester = "All Trimesters",
            sanskritBlessing = "Om Namo Bhagavate Vasudevaya",
            blessingMeaning = "I bow to the serene indwelling light present in all beings.",
            summary = "How young Prahlada absorbed fearless peace and divine wisdom while resting safely inside his mother Kayadhu's womb.",
            paragraphs = listOf(
                "Long ago, while Queen Kayadhu carried her unborn child, tumultuous storms raged outside the palace walls. Compassionate Sage Narada welcomed her into his tranquil forest ashram, where gentle rivers sang and lamps glowed warmly at dusk.",
                "Every morning and evening, Sage Narada plucked his resonant veena and spoke softly of kindness, truth, courage, and the boundless love that holds the universe together. Kayadhu listened with peaceful breath and gentle tears of gratitude.",
                "Though Kayadhu sometimes drifted off into restful sleep, the tiny child within her womb listened awake and radiant, answering every verse with a quiet inner hum of joy. Every serene word wove itself into the child's very heart.",
                "When Prahlada was born, he carried an unshakable warmth and fearlessness that amazed sages and kings alike. Even amidst challenges, his mind remained as calm as a still lotus pond — a timeless reminder that a peaceful sanctuary and loving words spoken before birth bloom forever."
            ),
            reflectionForBaby = "Rest a warm hand on your belly and whisper: May you grow in fearless serenity, kindness, and inner light."
        ),
        DharmaStory(
            id = "abhimanyu",
            title = "Abhimanyu & the Listening Heart",
            scriptureSource = "Mahabharata",
            virtueTag = "Focus & Courage",
            readingMinutes = 4,
            recommendedTrimester = "Trimester 2 & 3",
            sanskritBlessing = "Dheerah Shantah Sthitaprajnah",
            blessingMeaning = "Steadfast, peaceful, and clear in wisdom.",
            summary = "The beloved tale of Subhadra and Arjuna sharing quiet evening wisdom while little Abhimanyu listened intently from within.",
            paragraphs = listOf(
                "One moonlit evening in Dwarka, the great archer Arjuna sat beside his beloved wife Subhadra. Seeing her radiant glow as she awaited their child, Arjuna wanted to keep her mind uplifted, engaged, and joyful.",
                "With calm precision, he began describing the intricate sacred geometry of the Chakravyuha — a spiraling lotus formation requiring clarity, poise, and creative intelligence to navigate step by step.",
                "Subhadra listened warmly, resting comfortably against soft cushions. Inside her womb, baby Abhimanyu absorbed every subtle nuance of his father's voice, his keen young mind awakening to rhythm, geometry, and focus.",
                "Years later, Abhimanyu remembered the very wisdom he had first heard in his father's tender voice. In Garbha Sanskar, this story reminds both mother and father that speaking together with warmth, curiosity, and clarity nurtures an attentive, bright little soul."
            ),
            reflectionForBaby = "Invite Pita to speak a few gentle words directly to baby tonight — tiny ears treasure both parents' voices."
        ),
        DharmaStory(
            id = "dhruva",
            title = "Dhruva, the Steadfast Star",
            scriptureSource = "Vishnu Purana",
            virtueTag = "Stillness & Purpose",
            readingMinutes = 4,
            recommendedTrimester = "Trimester 2 & 3",
            sanskritBlessing = "Shantakaram Bhujagashayanam",
            blessingMeaning = "Embodying tranquil stillness and boundless grace.",
            summary = "How gentle five-year-old Dhruva discovered inner stillness through his mother Suniti's compassionate words and became the shining North Star.",
            paragraphs = listOf(
                "Little Prince Dhruva once felt deeply hurt when he was denied a place upon his father's lap. Running home with tear-filled eyes, he sought comfort in the arms of his gentle mother, Queen Suniti.",
                "Instead of answering hurt with anger, Suniti wiped his cheeks with tenderness and taught him the highest strength of all: never harbor bitterness, speak kindly to all creatures, and seek the eternal stillness within your own heart.",
                "Guided by her loving counsel and Sage Narada's gentle breath meditation, Dhruva sat beneath a quiet canopy of trees along the Yamuna river. As his breathing softened and grew steady, the whole forest grew peaceful around him.",
                "Blessed for his pure heart and unwavering gentleness, Dhruva was honored as the radiant Pole Star — Dhruva Tara — guiding travelers across every night sky with constant, calm light."
            ),
            reflectionForBaby = "Take three slow breaths together: May your heart always know stillness, compassion, and a guiding light."
        ),
        DharmaStory(
            id = "ganesha",
            title = "Ganesha's Journey Around the World",
            scriptureSource = "Shiva Purana",
            virtueTag = "Wisdom & Love",
            readingMinutes = 3,
            recommendedTrimester = "All Trimesters",
            sanskritBlessing = "Vakratunda Mahakaya Suryakoti Samaprabha",
            blessingMeaning = "Remover of obstacles, radiant as a million gentle suns.",
            summary = "The joyful story of young Ganesha showing that a loving home with mother and father encompasses the entire universe.",
            paragraphs = listOf(
                "Upon the snowy peaks of Mount Kailash, a playful contest was announced between brothers Kartikeya and Ganesha: whoever circled the entire universe three times first would receive a golden fruit of wisdom.",
                "Swift Kartikeya soared immediately into the clouds upon his gleaming peacock, racing across oceans, mountains, and starlit skies.",
                "Little Ganesha paused with a warm twinkle in his eyes. Gently folding his palms, he walked three serene, loving circles around his mother Parvati and his father Shiva, bowing with deep affection.",
                "When asked why he had not flown away, Ganesha smiled sweetly: 'For a child, Mother and Father are the entire universe.' Moved by his tender wisdom, the heavens showered petals of marigold and jasmine — reminding every expecting couple that their love is baby's very first cosmos."
            ),
            reflectionForBaby = "Smile warmly at your partner today — your harmony is the whole universe for your little one."
        ),
        DharmaStory(
            id = "ashtavakra",
            title = "Ashtavakra's Luminous Clarity",
            scriptureSource = "Mahabharata & Ashtavakra Gita",
            virtueTag = "Clarity & Joy",
            readingMinutes = 4,
            recommendedTrimester = "Trimester 1 & 2",
            sanskritBlessing = "Satyam Jnanam Anantam",
            blessingMeaning = "Truth, pure awareness, and boundless joy.",
            summary = "The inspiring story of how joyful Vedic chanting and loving curiosity awakened luminous clarity in young Ashtavakra before birth.",
            paragraphs = listOf(
                "In a quiet riverside gurukul lived scholar Kahoda and his devoted wife Sujata. Each dawn, the courtyard filled with the musical cadence of Sanskrit chants, rhythmic meters, and gentle laughter.",
                "As Sujata carried their baby, she sat near the tulsi courtyard listening to the timeless melodies of the Vedas. Within her womb, baby Ashtavakra absorbed the subtle rhythm, tone, and sweetness of every verse.",
                "Born with extraordinary brightness of mind and warmth of heart, Ashtavakra grew to speak wisdom even in the great court of King Janaka, teaching that true beauty shines from a joyful, unhurried spirit rather than outer appearances.",
                "His life celebrates the power of harmonious sound, uplifting reading, and affectionate curiosity during pregnancy."
            ),
            reflectionForBaby = "Enjoy a calm melody or chant today, knowing harmony resonates tenderly with baby."
        ),
        DharmaStory(
            id = "hanuman",
            title = "Little Hanuman & the Golden Sun",
            scriptureSource = "Valmiki Ramayana",
            virtueTag = "Joy & Vitality",
            readingMinutes = 3,
            recommendedTrimester = "All Trimesters",
            sanskritBlessing = "Buddhir Balam Yasho Dhairyam",
            blessingMeaning = "Intelligence, vitality, grace, and fearless calm.",
            summary = "A lighthearted, playful tale of baby Hanuman leaping joyfully toward the golden morning sun thinking it was a ripe sweet mango!",
            paragraphs = listOf(
                "High upon Anjanadri hill, Mother Anjana rocked her playful infant Hanuman beneath swaying mango branches. One bright dawn, the rising sun glowed soft tangerine and gold right above the misty horizon.",
                "Baby Hanuman giggled with delight, mistaking the radiant morning sun for the sweetest, ripest golden mango in the sky! Full of innocent wonder, he bounded upward on a gentle breeze to reach the glowing fruit.",
                "Watching the fearless little child laugh among the clouds, the celestial guardians smiled in sheer affection and showered him with blessings of vitality, humility, eloquence, and lifelong strength.",
                "Mother Anjana gathered her rosy-cheeked little one back into her warm embrace, reminding us all to welcome a child's boundless curiosity and playful spirit with laughter and tenderness."
            ),
            reflectionForBaby = "Let out a gentle smile — playful joy is one of the finest gifts you can share with baby today."
        ),
        DharmaStory(
            id = "savitri",
            title = "Savitri's Grace & Gentle Wisdom",
            scriptureSource = "Mahabharata (Vana Parva)",
            virtueTag = "Courage & Grace",
            readingMinutes = 4,
            recommendedTrimester = "Trimester 3",
            sanskritBlessing = "Ayushmati Bhava, Saubhagyavati Bhava",
            blessingMeaning = "May you be blessed with radiant vitality and auspicious grace.",
            summary = "How luminous Savitri met life's greatest test not with fear, but with poetic wisdom, poise, and boundless devotion.",
            paragraphs = listOf(
                "Princess Savitri was celebrated across the land for her luminous grace, calm intelligence, and tender heart. She chose to share a simple forest life with Satyavan, filling their humble hermitage with warmth, music, and care.",
                "When a great shadow threatened her family, Savitri did not panic or lose her breath. Instead, she walked steadily with calm clarity, speaking gentle truths about compassion, friendship, and dharma.",
                "Even Yama, the Lord of Dharma himself, paused in admiration of her serene, fearless speech. Moved by her selfless wishes for her family's wellbeing and harmony, he blessed her with renewed life and generations of joy.",
                "For mothers entering the final stretch of pregnancy, Savitri stands as a radiant symbol of quiet feminine strength, grace under pressure, and calm trust."
            ),
            reflectionForBaby = "Breathe in quiet strength and breathe out worry — you carry timeless maternal grace."
        )
    )

    /** Her licence (CC BY-NC) needs this credit on screen, and allows the audio only while the app is non-commercial. */
    private fun tapaswiCredit(recording: String, album: String): String =
        "“${recording.replace('_', ' ')}” sung by Meena Murari Tapaswi • archive.org/details/$album • " +
            "CC BY-NC 2.5 India (creativecommons.org/licenses/by-nc/2.5/in) • Played slightly slower and softer"

    val mantras: List<GarbhaMantra> = listOf(
        GarbhaMantra(
            id = "gayatri",
            title = "Gayatri Mantra",
            scriptureSource = "Rigveda 3.62.10",
            intentionTag = "Wisdom & Clarity",
            bestTime = "Sunrise / Morning",
            devanagariVerse = "ॐ भूर्भुवः स्वः ।\nतत्सवितुर्वरेण्यं भर्गो देवस्य धीमहि ।\nधियो यो नः प्रचोदयात् ॥",
            sanskritVerse = "Oṁ bhūr bhuvaḥ svaḥ, tat savitur vareṇyaṁ, bhargo devasya dhīmahi, dhiyo yo naḥ pracodayāt.",
            englishMeaning = "We meditate upon the radiant divine light of Savitr, the source of all creation; may that luminous wisdom illuminate our intellect and gently guide our little one.",
            garbhaBenefit = "Its classical 24-syllable Vedic meter with traditional swaras naturally slows maternal breathing and nurtures bright, sattvic serenity.",
            audioUrls = listOf(
                "https://commons.wikimedia.org/wiki/Special:FilePath/Gayatri_Mantra_as_it_is.ogg",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Gayatri_mantra.ogg"
            ),
            durationLabel = "0:22",
            isShortMantra = true,
            reciterAttribution = "Traditional Vedic Swara Recitation • Rameshvar (Wikimedia Commons, Free Art License / CC0)",
            pairedSound = CalmSoundCue.BREEZE
        ),
        GarbhaMantra(
            id = "mahamrityunjaya",
            title = "Mahamrityunjaya Mantra",
            scriptureSource = "Rigveda 7.59.12",
            intentionTag = "Health & Protection",
            bestTime = "Morning or Evening",
            devanagariVerse = "ॐ त्र्यम्बकं यजामहे सुगन्धिं पुष्टिवर्धनम् ।\nउर्वारुकमिव बन्धनान्मृत्योर्मुक्षीय माऽमृतात् ॥",
            sanskritVerse = "Oṁ tryambakaṁ yajāmahe sugandhiṁ puṣṭi-vardhanam, urvārukam iva bandhanān mṛtyor mukṣīya mā'mṛtāt.",
            englishMeaning = "We honor the three-eyed nurturing source of life, fragrant and life-sustaining; may we be freed from all fear and illness into wholeness and vitality.",
            garbhaBenefit = "Traditionally chanted throughout pregnancy for deep physical resilience, calm heart rhythms, and protective stillness.",
            audioUrls = emptyList(),
            bundledAudio = "mantras/mahamrityunjaya.mp3",
            isAiVoice = true,
            durationLabel = "0:28",
            isShortMantra = true,
            reciterAttribution = "AI-generated voice, not a human recitation • kalsstockmedia on Pixabay (Pixabay Content License) • " +
                "Mixed with a soft river sound • Played slightly slower and softer",
            pairedSound = CalmSoundCue.CHIMES
        ),
        GarbhaMantra(
            id = "namo_devyai",
            title = "Namo Devyai (Devi Stuti)",
            scriptureSource = "Devi Mahatmya, Chapter 5",
            intentionTag = "Divine Mother & Grace",
            bestTime = "Morning / Garbha Sanskar",
            devanagariVerse = "नमो देव्यै महादेव्यै शिवायै सततं नमः ।\nनमः प्रकृत्यै भद्रायै नियताः प्रणताः स्म ताम् ॥",
            sanskritVerse = "Namo devyai mahādevyai śivāyai satataṁ namaḥ, namaḥ prakṛtyai bhadrāyai niyatāḥ praṇatāḥ sma tām.",
            englishMeaning = "We bow always to the great and gracious Mother, the kindly source of all nature; with steady hearts we bow to Her.",
            garbhaBenefit = "A flowing hymn whose gentle refrain, namastasyai namo namaḥ, honours the Mother present in every living being.",
            audioUrls = listOf(
                "https://archive.org/download/ShlokAndBhaktigeetDevi/Namastasye_Namastasye.mp3"
            ),
            durationLabel = "3:35",
            isShortMantra = false,
            reciterAttribution = tapaswiCredit("Namastasye_Namastasye", "ShlokAndBhaktigeetDevi"),
            playbackVolume = 0.63f,
            pairedSound = CalmSoundCue.RIVER
        ),
        GarbhaMantra(
            id = "ganapati_stotra",
            title = "Ganapati Stotra (Pranamya Shirasa)",
            scriptureSource = "Narada Purana • Sankatanashana Stotra",
            intentionTag = "Auspicious Beginnings",
            bestTime = "Morning",
            devanagariVerse = "प्रणम्य शिरसा देवं गौरीपुत्रं विनायकम् ।\nभक्तावासं स्मरेन्नित्यमायुःकामार्थसिद्धये ॥",
            sanskritVerse = "Praṇamya śirasā devaṁ gaurī-putraṁ vināyakam, bhaktāvāsaṁ smaren nityam āyuḥ-kāmārtha-siddhaye.",
            englishMeaning = "Bowing the head to Vinayaka, the son of Gauri who dwells in the hearts of devotees, one should remember Him daily for long life and the fulfilment of good wishes.",
            garbhaBenefit = "A well-loved family prayer to begin the day, remembering Ganesha by his twelve names.",
            audioUrls = listOf(
                "https://archive.org/download/ShlokaAndBhaktigeetGanesh-MeenaTapaswi/MahaGanapati_Stotra.mp3"
            ),
            durationLabel = "2:09",
            isShortMantra = false,
            reciterAttribution = tapaswiCredit("MahaGanapati_Stotra", "ShlokaAndBhaktigeetGanesh-MeenaTapaswi"),
            pairedSound = CalmSoundCue.CHIMES
        ),
        GarbhaMantra(
            id = "karagre_vasate",
            title = "Karagre Vasate Lakshmi (Morning Prayer)",
            scriptureSource = "Traditional Pratah Smarana",
            intentionTag = "Peaceful Morning",
            bestTime = "On Waking",
            devanagariVerse = "कराग्रे वसते लक्ष्मीः करमूले सरस्वती ।\nकरमध्ये तु गोविन्दः प्रभाते करदर्शनम् ॥",
            sanskritVerse = "Karāgre vasate lakṣmīḥ kara-mūle sarasvatī, kara-madhye tu govindaḥ prabhāte kara-darśanam.",
            englishMeaning = "Lakshmi dwells at the fingertips, Saraswati at the base of the hand and Govinda in its centre; so look upon your hands at dawn.",
            garbhaBenefit = "Traditionally said on waking, while looking softly at the open palms before getting out of bed.",
            audioUrls = listOf(
                "https://archive.org/download/ShlokAndBhaktigeetDevi/Karagre_Vasate_Lakshmi.mp3"
            ),
            durationLabel = "0:15",
            isShortMantra = true,
            reciterAttribution = tapaswiCredit("Karagre_Vasate_Lakshmi", "ShlokAndBhaktigeetDevi"),
            playbackVolume = 0.68f,
            pairedSound = CalmSoundCue.BREEZE
        ),
        GarbhaMantra(
            id = "vasudeva_sutam",
            title = "Vasudeva Sutam Devam",
            scriptureSource = "Krishnashtakam",
            intentionTag = "Mother Devaki's Joy",
            bestTime = "Afternoon / Bedtime",
            devanagariVerse = "वसुदेवसुतं देवं कंसचाणूरमर्दनम् ।\nदेवकीपरमानन्दं कृष्णं वन्दे जगद्गुरुम् ॥",
            sanskritVerse = "Vasudeva-sutaṁ devaṁ kaṁsa-cāṇūra-mardanam, devakī-paramānandaṁ kṛṣṇaṁ vande jagad-gurum.",
            englishMeaning = "I bow to Krishna, teacher of the world, the divine son of Vasudeva who overcame Kamsa and Chanura, and the supreme joy of his mother Devaki.",
            garbhaBenefit = "A short, easy verse to sing to your little one, celebrating the joy a child brings to a mother.",
            audioUrls = listOf(
                "https://archive.org/download/ShlokaAndBhaktigeetVishnuRamAndKrishna/Vasudev_Sutam_Devam.mp3"
            ),
            durationLabel = "0:19",
            isShortMantra = true,
            reciterAttribution = tapaswiCredit("Vasudev_Sutam_Devam", "ShlokaAndBhaktigeetVishnuRamAndKrishna"),
            playbackVolume = 0.61f,
            pairedSound = CalmSoundCue.RAIN
        ),
        GarbhaMantra(
            id = "shantakaram",
            title = "Shantakaram (Vishnu Dhyanam)",
            scriptureSource = "Vishnu Sahasranama • Dhyana Shloka",
            intentionTag = "Deep Peace",
            bestTime = "Midday Rest",
            devanagariVerse = "शान्ताकारं भुजगशयनं पद्मनाभं सुरेशं\nविश्वाधारं गगनसदृशं मेघवर्णं शुभाङ्गम् ।\nलक्ष्मीकान्तं कमलनयनं योगिभिर्ध्यानगम्यं\nवन्दे विष्णुं भवभयहरं सर्वलोकैकनाथम् ॥",
            sanskritVerse = "Śāntākāraṁ bhujaga-śayanaṁ padmanābhaṁ sureśaṁ, viśvādhāraṁ gagana-sadṛśaṁ megha-varṇaṁ śubhāṅgam, lakṣmī-kāntaṁ kamala-nayanaṁ yogibhir dhyāna-gamyaṁ, vande viṣṇuṁ bhava-bhaya-haraṁ sarva-lokaika-nātham.",
            englishMeaning = "I bow to Vishnu, whose form is peace itself, who rests upon the serpent and holds up the universe; lotus-eyed, vast as the sky, the remover of worldly fear.",
            garbhaBenefit = "It opens with the word for peace, making it a natural companion for Eyes-Closed Dim Mode rest.",
            audioUrls = listOf(
                "https://archive.org/download/ShlokaAndBhaktigeetVishnuRamAndKrishna/Shaantaakaram_Bhujagashayanam.mp3"
            ),
            durationLabel = "0:32",
            isShortMantra = true,
            reciterAttribution = tapaswiCredit("Shaantaakaram_Bhujagashayanam", "ShlokaAndBhaktigeetVishnuRamAndKrishna"),
            playbackVolume = 0.65f,
            pairedSound = CalmSoundCue.RIVER
        ),
        GarbhaMantra(
            id = "mahalakshmi_ashtakam",
            title = "Mahalakshmi Ashtakam",
            scriptureSource = "Padma Purana (traditional)",
            intentionTag = "Abundance & Serenity",
            bestTime = "Evening / Dusk",
            devanagariVerse = "नमस्तेऽस्तु महामाये श्रीपीठे सुरपूजिते ।\nशङ्खचक्रगदाहस्ते महालक्ष्मि नमोऽस्तु ते ॥",
            sanskritVerse = "Namas te'stu mahāmāye śrī-pīṭhe sura-pūjite, śaṅkha-cakra-gadā-haste mahālakṣmi namo'stu te.",
            englishMeaning = "Salutations to You, great Mahamaya, seated on the throne of prosperity and honoured by the gods; Mahalakshmi, who holds the conch, discus and mace, I bow to You.",
            garbhaBenefit = "Eight short verses to share as a family at lamp-lighting time in the evening.",
            audioUrls = listOf(
                "https://archive.org/download/ShlokAndBhaktigeetDevi/Shrimahalakshmi_Stotra.mp3"
            ),
            durationLabel = "1:41",
            isShortMantra = false,
            reciterAttribution = tapaswiCredit("Shrimahalakshmi_Stotra", "ShlokAndBhaktigeetDevi"),
            playbackVolume = 0.34f,
            pairedSound = CalmSoundCue.RAIN
        )
    )
}

data class GarbhaMantra(
    val id: String,
    val title: String,
    val scriptureSource: String,
    val intentionTag: String,
    val bestTime: String,
    val devanagariVerse: String,
    val sanskritVerse: String,
    val englishMeaning: String,
    val garbhaBenefit: String,
    val audioUrls: List<String>,
    val durationLabel: String,
    val isShortMantra: Boolean,
    val reciterAttribution: String,
    val pairedSound: CalmSoundCue,
    /** Evens out recordings made at different levels; 1 is full volume. */
    val playbackVolume: Float = 1f,
    /** A recording inside the app, under assets. It is used in place of [audioUrls]. */
    val bundledAudio: String? = null,
    /** Shown to her wherever the chant is listed, so nobody takes it for a person. */
    val isAiVoice: Boolean = false
)


