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
        PregnancyTriviaQuestion(
            id = "t1_1",
            trimester = 1,
            weekRange = "Weeks 5–6",
            question = "Around which pregnancy week does your baby's tiny heart usually begin its first rhythmic beat?",
            options = listOf("Week 3", "Week 6", "Week 12", "Week 16"),
            correctIndex = 1,
            explanation = "By Week 6, your baby's tiny heart tube starts fluttering at around 100–120 gentle beats per minute!"
        ),
        PregnancyTriviaQuestion(
            id = "t1_2",
            trimester = 1,
            weekRange = "Weeks 8–10",
            question = "Which vital nutrient during the first trimester especially nurtures baby's early neural tube and brain development?",
            options = listOf("Folate (Folic Acid)", "Sodium", "Caffeine", "Vitamin K only"),
            correctIndex = 0,
            explanation = "Folate (folic acid) found in lentils, leafy greens, and prenatal vitamins is essential for healthy brain and spine formation."
        ),
        PregnancyTriviaQuestion(
            id = "t1_3",
            trimester = 1,
            weekRange = "Weeks 10–12",
            question = "In Indian Garbha Sanskar tradition, why are gentle rhythmic breathing and peaceful evening rest emphasized right from Trimester 1?",
            options = listOf(
                "They lower maternal stress hormones (cortisol) and support calm fetal environment",
                "They make baby sleep 24 hours a day",
                "They replace the need for prenatal checkups",
                "They only matter in Week 39"
            ),
            correctIndex = 0,
            explanation = "Modern science and Ayurveda agree: calm maternal breathing lowers cortisol and promotes steady oxygen-rich blood flow to the placenta."
        ),
        PregnancyTriviaQuestion(
            id = "t2_1",
            trimester = 2,
            weekRange = "Weeks 18–20",
            question = "Around Weeks 18–20, which remarkable sense awakens so baby can start hearing mother's heartbeat and father's voice?",
            options = listOf("Full color vision", "Hearing", "Walking reflexes", "Reading"),
            correctIndex = 1,
            explanation = "Tiny inner-ear bones harden around Week 18, letting your baby listen to your heartbeat, soothing ragas, and loving voices!"
        ),
        PregnancyTriviaQuestion(
            id = "t2_2",
            trimester = 2,
            weekRange = "Weeks 16–22",
            question = "What is the poetic name given to the very first fluttery baby movements a mother feels?",
            options = listOf("Quickening", "Lullabying", "Blooming", "Nesting"),
            correctIndex = 0,
            explanation = "'Quickening' describes those magical first butterfly-wing flutters, typically felt between Weeks 16 and 22."
        ),
        PregnancyTriviaQuestion(
            id = "t2_3",
            trimester = 2,
            weekRange = "Weeks 20–24",
            question = "Why do doctors often recommend sleeping on the left side from mid-pregnancy onward?",
            options = listOf(
                "It improves blood and nutrient flow to the placenta and baby",
                "It prevents baby from kicking",
                "It makes morning tea taste sweeter",
                "It doubles baby's height overnight"
            ),
            correctIndex = 0,
            explanation = "Resting on your left side relieves pressure on the major vena cava vein, maximizing gentle circulation to your growing baby."
        ),
        PregnancyTriviaQuestion(
            id = "t2_4",
            trimester = 2,
            weekRange = "Weeks 22–26",
            question = "Can your baby taste subtle flavors from the nutritious foods mother eats during Trimester 2?",
            options = listOf(
                "No, taste buds only appear after age one",
                "Yes, aromatic flavors gently infuse the amniotic fluid",
                "Only salty foods",
                "Only cold water"
            ),
            correctIndex = 1,
            explanation = "By Week 21–24, taste buds mature and mild aromatic flavors like cardamom, fruits, and vegetables gently introduce baby to healthy tastes!"
        ),
        PregnancyTriviaQuestion(
            id = "t3_1",
            trimester = 3,
            weekRange = "Weeks 28–32",
            question = "What happens around Week 28 when baby enters REM sleep cycles?",
            options = listOf(
                "Baby's brain practices dreaming and early memory consolidation",
                "Baby stops growing",
                "Baby can no longer hear voices",
                "Baby's heartbeat pauses"
            ),
            correctIndex = 0,
            explanation = "Around Week 28, rapid eye movement (REM) cycles appear, supporting rapid brain wiring and soothing recognition of familiar lullabies."
        ),
        PregnancyTriviaQuestion(
            id = "t3_2",
            trimester = 3,
            weekRange = "Weeks 30–36",
            question = "How does avoiding bright late-night smartphone scrolling help both mother and baby?",
            options = listOf(
                "Protects natural melatonin rhythm for deeper sleep and calmer fetal rest cycles",
                "Makes the phone heavier",
                "Reduces water absorption",
                "Has no effect on sleep"
            ),
            correctIndex = 0,
            explanation = "Blue light suppresses melatonin, which crosses the placenta to help regulate baby's gentle day-night circadian rhythm!"
        ),
        PregnancyTriviaQuestion(
            id = "t3_3",
            trimester = 3,
            weekRange = "Weeks 34–40",
            question = "After birth, how do newborns often react when they hear a soothing lullaby or nature sound played regularly in the third trimester?",
            options = listOf(
                "They recognize it and calm down more easily",
                "They completely forget it within 1 minute",
                "They cannot hear until 6 months old",
                "They only recognize loud alarms"
            ),
            correctIndex = 0,
            explanation = "Studies show newborns recognize melodies and gentle voices heard repeatedly in the third trimester, finding instant comfort in them."
        )
    )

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

    val mantras: List<GarbhaMantra> = listOf(
        GarbhaMantra(
            id = "garbha_raksha",
            title = "Garbha Rakshambika Stotram",
            intentionTag = "Protection & Safe Growth",
            bestTime = "Morning & Bedtime",
            sanskritVerse = "Om Devendrani Namastubhyam Devendra Priya Bhamini, Vivaha Bhagyam Arogyam Putram Labham Cha Dehi Me.",
            englishMeaning = "O Divine Mother Garbha Rakshambika, bless this mother and child with protection, radiant health, and peaceful arrival.",
            garbhaBenefit = "Cherished across India during pregnancy to calm maternal anxiety and surround baby with gentle rhythmic assurance.",
            spokenChant = "Om Devendrani Namastubhyam, Devendra Priya Bhamini. Garbha Rakshambike Devi, Raksha Raksha Sadaa Mama.",
            pairedSound = CalmSoundCue.CHIMES
        ),
        GarbhaMantra(
            id = "gayatri",
            title = "Gayatri Mantra",
            intentionTag = "Wisdom & Clarity",
            bestTime = "Sunrise / Morning",
            sanskritVerse = "Om Bhur Bhuvah Svah, Tat Savitur Varenyam, Bhargo Devasya Dhimahi, Dhiyo Yo Nah Prachodayat.",
            englishMeaning = "We meditate on the radiant spiritual light of creation; may it gently illuminate our minds and guide our little one with wisdom.",
            garbhaBenefit = "Its steady 24-syllable cadence naturally slows your breath and brings bright, sattvic calm.",
            spokenChant = "Om Bhur Bhuvah Svah. Tat Savitur Varenyam. Bhargo Devasya Dhimahi. Dhiyo Yo Nah Prachodayat.",
            pairedSound = CalmSoundCue.BREEZE
        ),
        GarbhaMantra(
            id = "om_shanti",
            title = "Om Shanti Peace Invocation",
            intentionTag = "Deep Calm & Rest",
            bestTime = "Afternoon Rest",
            sanskritVerse = "Om Saha Navavatu, Saha Nau Bhunaktu, Saha Viryam Karavavahai, Tejasvi Navadhitamastu, Ma Vidvishavahai. Om Shanti Shanti Shantih.",
            englishMeaning = "May we be protected together, nourished together, and live in radiant harmony. Peace in body, mind, and heart.",
            garbhaBenefit = "Ideal with eyes closed whenever you feel tired or overwhelmed — softens tension in the shoulders and belly.",
            spokenChant = "Om Saha Navavatu. Saha Nau Bhunaktu. Saha Viryam Karavavahai. Om Shanti, Shanti, Shantih.",
            pairedSound = CalmSoundCue.RIVER
        ),
        GarbhaMantra(
            id = "mahamrityunjaya",
            title = "Mahamrityunjaya Blessing",
            intentionTag = "Health & Vitality",
            bestTime = "Morning or Evening",
            sanskritVerse = "Om Tryambakam Yajamahe, Sugandhim Pushtivardhanam, Urvarukamiva Bandhanan, Mrityor Mukshiya Mamritat.",
            englishMeaning = "We bow to the nurturing Source of life that nourishes every cell with fragrance, vitality, and wholeness.",
            garbhaBenefit = "A deeply grounding vibration traditionally chanted for physical resilience and peaceful sleep.",
            spokenChant = "Om Tryambakam Yajamahe, Sugandhim Pushtivardhanam. Urvarukamiva Bandhanan, Mrityor Mukshiya Mamritat.",
            pairedSound = CalmSoundCue.CHIMES
        ),
        GarbhaMantra(
            id = "saraswati",
            title = "Saraswati Vandana",
            intentionTag = "Music & Joyful Mind",
            bestTime = "Midday Garbha Sanskar",
            sanskritVerse = "Ya Kundendu Tushara Hara Dhavala, Ya Shubhra Vastravrita, Ya Veena Vara Danda Mandita Kara, Ya Shveta Padmasana.",
            englishMeaning = "Salutations to Goddess Saraswati, luminous as jasmine and moonbeams, holding the serene veena of harmony and learning.",
            garbhaBenefit = "Pairs wonderfully with soft tanpura or rain audio to welcome curiosity, gentleness, and musical rhythm.",
            spokenChant = "Ya Kundendu Tushara Hara Dhavala, Ya Shubhra Vastravrita. Saraswati Namastubhyam, Varade Kamarupini.",
            pairedSound = CalmSoundCue.RAIN
        ),
        GarbhaMantra(
            id = "shubham_karoti",
            title = "Shubham Karoti Evening Prayer",
            intentionTag = "Gratitude & Sleep",
            bestTime = "Dusk / Night",
            sanskritVerse = "Shubham Karoti Kalyanam Arogyam Dhana Sampada, Shatru Buddhi Vinashaya Deepa Jyotir Namostute.",
            englishMeaning = "We bow to the gentle evening lamp that brings auspiciousness, good health, warmth, and peaceful thoughts to our home.",
            garbhaBenefit = "A comforting bedtime ritual for Maa and Pita to wind down away from screens before sleep.",
            spokenChant = "Shubham Karoti Kalyanam, Arogyam Dhana Sampada. Deepa Jyotir Namostute. Om Shanti Shanti Shantih.",
            pairedSound = CalmSoundCue.RAIN
        )
    )
}

data class GarbhaMantra(
    val id: String,
    val title: String,
    val intentionTag: String,
    val bestTime: String,
    val sanskritVerse: String,
    val englishMeaning: String,
    val garbhaBenefit: String,
    val spokenChant: String,
    val pairedSound: CalmSoundCue
)

