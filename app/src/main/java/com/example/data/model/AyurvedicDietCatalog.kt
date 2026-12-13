package com.example.data.model

data class MonthlyParicharyaNote(
    val monthNumber: Int,
    val title: String,
    val focus: String
)

data class MealSlotGuidance(
    val timeWindow: String,
    val slotName: String,
    val sattvicIdeas: String,
    val ayurvedicWhy: String
)

data class AyurvedicSuperfood(
    val name: String,
    val ayurvedicQuality: String,
    val nutrientHighlight: String,
    val howToEnjoy: String
)

data class GentleRemedyTip(
    val discomfort: String,
    val kitchenTip: String
)

data class DietCautionItem(
    val item: String,
    val reason: String
)

data class TrimesterDietPlan(
    val trimester: Int,
    val title: String,
    val weeksRange: String,
    val sanskritTheme: String,
    val doshaFocus: String,
    val summary: String,
    val keyNutrients: List<String>,
    val monthlyNotes: List<MonthlyParicharyaNote>,
    val dailyMealRhythm: List<MealSlotGuidance>,
    val superfoods: List<AyurvedicSuperfood>,
    val gentleRemedies: List<GentleRemedyTip>,
    val foodsToLimit: List<DietCautionItem>,
    val partnerKitchenTip: String
)

object AyurvedicDietCatalog {

    val plans: List<TrimesterDietPlan> = listOf(
        TrimesterDietPlan(
            trimester = 1,
            title = "Gentle Cooling & Stability",
            weeksRange = "Weeks 1–13",
            sanskritTheme = "Garbha Sthapana • Root & Settle",
            doshaFocus = "Cooling, liquid-rich & easy to digest (Sattvic Madhura)",
            summary = "In classical Garbhini Paricharya, the first trimester focuses on stabilizing the growing embryo with sweet, cooling, light, and hydrating home-cooked foods that soothe nausea and protect gentle digestion.",
            keyNutrients = listOf("Folate (B9)", "Vitamin B6", "Electrolytes", "Gentle Carbs", "A2 Milk / Calcium"),
            monthlyNotes = listOf(
                MonthlyParicharyaNote(
                    monthNumber = 1,
                    title = "Month 1 • Cool & Liquid",
                    focus = "Small sips of pasteurized warm or room-temperature milk, tender coconut water, and light home-cooked meals as appetite settles."
                ),
                MonthlyParicharyaNote(
                    monthNumber = 2,
                    title = "Month 2 • Sweet & Soothing",
                    focus = "Milk infused with a pinch of cardamom, soft moong dal, soaked raisins, and mild stewed fruits to calm morning queasiness."
                ),
                MonthlyParicharyaNote(
                    monthNumber = 3,
                    title = "Month 3 • Ghee & Gentle Strength",
                    focus = "Warm khichdi topped with 1 tsp A2 cow ghee, fresh seasonal fruits, and small frequent meals to build steady energy."
                )
            ),
            dailyMealRhythm = listOf(
                MealSlotGuidance(
                    timeWindow = "7:00 – 7:30 AM",
                    slotName = "Early Morning",
                    sattvicIdeas = "Warm water, 4–5 overnight soaked & peeled almonds, and 5–6 soaked black raisins.",
                    ayurvedicWhy = "Awakens digestion gently without upsetting an empty stomach."
                ),
                MealSlotGuidance(
                    timeWindow = "8:30 – 9:30 AM",
                    slotName = "Breakfast",
                    sattvicIdeas = "Soft vegetable upma, moong dal chilla, idli with mild coconut chutney, or warm oats porridge with stewed apple.",
                    ayurvedicWhy = "Provides steady folate-friendly carbs and Vitamin B6 to ease morning sickness."
                ),
                MealSlotGuidance(
                    timeWindow = "11:00 – 11:30 AM",
                    slotName = "Mid-Morning Hydration",
                    sattvicIdeas = "Fresh tender coconut water, sweet lime (mosambi), pomegranate seeds, or diluted amla-mint cooler.",
                    ayurvedicWhy = "Restores electrolytes and cools Pitta heat when plain water feels heavy."
                ),
                MealSlotGuidance(
                    timeWindow = "1:00 – 2:00 PM",
                    slotName = "Lunch (Main Meal)",
                    sattvicIdeas = "Soft phulkas or hand-pounded rice, yellow moong dal tadka with jeera & 1 tsp ghee, lauki/tinda sabzi, and fresh lightly spiced curd.",
                    ayurvedicWhy = "Digestive fire (Agni) peaks at midday — ideal for warm, balanced nourishment."
                ),
                MealSlotGuidance(
                    timeWindow = "4:30 – 5:00 PM",
                    slotName = "Evening Snack",
                    sattvicIdeas = "Roasted makhana (fox nuts) in a drop of ghee, murmura chivda with peanuts, or warm ginger-cardamom milk.",
                    ayurvedicWhy = "Prevents evening acidity and keeps blood sugar steady without heavy frying."
                ),
                MealSlotGuidance(
                    timeWindow = "7:30 – 8:30 PM",
                    slotName = "Light Dinner & Bedtime",
                    sattvicIdeas = "Comforting moong-rice khichdi or vegetable dalia with ghee; optional warm pasteurized milk with a pinch of nutmeg or cardamom before bed.",
                    ayurvedicWhy = "Light evening meals prevent overnight reflux and invite restful sleep."
                )
            ),
            superfoods = listOf(
                AyurvedicSuperfood(
                    name = "Yellow Moong Dal",
                    ayurvedicQuality = "Laghu (Light) • Tridosha-balancing",
                    nutrientHighlight = "Plant protein + Folate + Easy fiber",
                    howToEnjoy = "Soak 20 min before cooking with turmeric, hing (a pinch), and cumin for zero bloating."
                ),
                AyurvedicSuperfood(
                    name = "Soaked Almonds & Black Raisins",
                    ayurvedicQuality = "Balya (Strength-giving) • Cooling",
                    nutrientHighlight = "Vitamin E, healthy fats, natural iron",
                    howToEnjoy = "Soak overnight, peel almond skins in the morning, and chew slowly."
                ),
                AyurvedicSuperfood(
                    name = "Tender Coconut Water",
                    ayurvedicQuality = "Sheetala (Cooling) • Hydrating",
                    nutrientHighlight = "Potassium, magnesium & natural electrolytes",
                    howToEnjoy = "Sip fresh at room temperature mid-morning, never ice-cold."
                ),
                AyurvedicSuperfood(
                    name = "A2 Cow Ghee (1–2 tsp/day)",
                    ayurvedicQuality = "Ojas-building • Deeply nourishing",
                    nutrientHighlight = "Healthy fat-soluble vitamin absorption",
                    howToEnjoy = "Drizzle warm over dal, khichdi, or soft phulkas."
                ),
                AyurvedicSuperfood(
                    name = "Pomegranate (Anar) & Amla",
                    ayurvedicQuality = "Raktavardhaka • Gentle astringent-sweet",
                    nutrientHighlight = "Vitamin C, antioxidants & folate",
                    howToEnjoy = "Enjoy fresh seeds mid-morning to naturally soothe nausea."
                )
            ),
            gentleRemedies = listOf(
                GentleRemedyTip(
                    discomfort = "Morning Nausea & Food Aversions",
                    kitchenTip = "Keep 2–3 roasted makhana or a dry cracker by the bedside before rising, and sip warm lemon-mint or roasted jeera water through the morning."
                ),
                GentleRemedyTip(
                    discomfort = "Bloating & Sluggish Digestion",
                    kitchenTip = "Favor freshly cooked warm meals over leftovers, and add a pinch of roasted cumin (jeera) and ginger to lunch dal."
                ),
                GentleRemedyTip(
                    discomfort = "Early Fatigue & Low Appetite",
                    kitchenTip = "Switch from 3 large meals to 6 small soothing portions every 2.5–3 hours so your stomach is never completely empty."
                )
            ),
            foodsToLimit = listOf(
                DietCautionItem(
                    item = "Unripe or semi-ripe papaya & excess pineapple core",
                    reason = "Traditional caution and latex enzymes can irritate the uterus; enjoy ripe seasonal fruits like apple, banana, pomegranate, and pear instead."
                ),
                DietCautionItem(
                    item = "Unpasteurized milk, raw cheeses & raw sprouts",
                    reason = "Always boil or use pasteurized dairy and lightly steam sprouts to avoid foodborne infections."
                ),
                DietCautionItem(
                    item = "Excess tea/coffee (>1–2 light cups) & very spicy fried foods",
                    reason = "High caffeine and excess chili aggravate Pitta, heartburn, and restlessness."
                ),
                DietCautionItem(
                    item = "Unprescribed herbal kadhas or strong Ayurvedic choornas",
                    reason = "Even natural herbs can be potent in early pregnancy — always check with your OB-GYN first."
                )
            ),
            partnerKitchenTip = "Pita can soak 5 almonds + 6 black raisins each night and keep fresh tender coconut or peeled fruit ready for mid-morning — zero effort for Maa when nausea hits."
        ),

        TrimesterDietPlan(
            trimester = 2,
            title = "Tissue Building & Radiant Ojas",
            weeksRange = "Weeks 14–27",
            sanskritTheme = "Dhatu Poshana • Bones, Blood & Brain",
            doshaFocus = "Nourishing, iron-rich, calcium-rich & protein-steady",
            summary = "As morning nausea fades and baby grows rapidly, Ayurveda emphasizes butter, ghee, milk, wholesome grains, leafy greens, and iron-rich foods to nurture baby's bones, blood volume, and budding brain.",
            keyNutrients = listOf("Iron + Vitamin C", "Calcium + D3", "Protein", "Omega-3 / Walnuts", "B-Complex"),
            monthlyNotes = listOf(
                MonthlyParicharyaNote(
                    monthNumber = 4,
                    title = "Month 4 • Heart & Butter (Navaneeta)",
                    focus = "Fresh homemade white butter (makkhan) or ghee with warm rotis, paneer/lentils for protein, and calm joyful mealtime energy as baby's heart strengthens."
                ),
                MonthlyParicharyaNote(
                    monthNumber = 5,
                    title = "Month 5 • Mind & Memory (Ghee)",
                    focus = "Ayurveda highlights warm ghee, soaked walnuts, and saffron-cardamom milk (1–2 strands) to support baby's developing nervous system."
                ),
                MonthlyParicharyaNote(
                    monthNumber = 6,
                    title = "Month 6 • Strength & Complexion",
                    focus = "Balanced iron-rich greens (palak, methi, drumstick leaves), ragi, and gentle hydration to prevent swelling and fatigue."
                )
            ),
            dailyMealRhythm = listOf(
                MealSlotGuidance(
                    timeWindow = "7:00 – 7:30 AM",
                    slotName = "Early Morning",
                    sattvicIdeas = "Warm water, 5 soaked peeled almonds, 2 soaked walnut halves, and 1 soaked dried fig (anjeer).",
                    ayurvedicWhy = "Plant Omega-3s from walnuts and natural iron/fiber from figs nourish baby's brain and keep digestion smooth."
                ),
                MealSlotGuidance(
                    timeWindow = "8:30 – 9:30 AM",
                    slotName = "Protein-Rich Breakfast",
                    sattvicIdeas = "Paneer or besan chilla with mint chutney, stuffed methi/palak paratha with fresh curd, or ragi dosa with sambar.",
                    ayurvedicWhy = "Combines complex grains with calcium and protein to support rapid second-trimester growth."
                ),
                MealSlotGuidance(
                    timeWindow = "11:00 – 11:30 AM",
                    slotName = "Mid-Morning Nourishment",
                    sattvicIdeas = "Seasonal fruit bowl (guava, orange, apple, or chikoo) or lightly spiced roasted chana with lemon.",
                    ayurvedicWhy = "Vitamin C boosts absorption of dietary iron and prevents mid-day energy dips."
                ),
                MealSlotGuidance(
                    timeWindow = "1:00 – 2:00 PM",
                    slotName = "Wholesome Lunch",
                    sattvicIdeas = "Multigrain/jowar/wheat rotis, thick toor or masoor dal, palak-paneer or seasonal sabzi (beetroot, carrot, beans), fresh salad, and buttermilk (chaas) with roasted jeera.",
                    ayurvedicWhy = "Chaas aids midday digestion while colorful greens and legumes build healthy hemoglobin."
                ),
                MealSlotGuidance(
                    timeWindow = "4:30 – 5:00 PM",
                    slotName = "Evening Energy Snack",
                    sattvicIdeas = "Warm ragi malt (nachni satva), steamed corn/sprout chaat with lemon, or homemade sesame-jaggery/dry-fruit laddu (in moderation if glucose is normal).",
                    ayurvedicWhy = "Replenishes calcium and iron between meals (keep calcium snacks 2 hours away from iron tablets)."
                ),
                MealSlotGuidance(
                    timeWindow = "7:30 – 8:30 PM",
                    slotName = "Dinner & Golden Bedtime Milk",
                    sattvicIdeas = "Soft phulkas with bottle gourd/methi sabzi and moong dal; 1 hour later, warm milk with 1–2 strands of pure saffron (kesar) and crushed cardamom.",
                    ayurvedicWhy = "Saffron-cardamom milk in Trimester 2–3 calms the nervous system and supports gentle sleep."
                )
            ),
            superfoods = listOf(
                AyurvedicSuperfood(
                    name = "Ragi (Finger Millet)",
                    ayurvedicQuality = "Balya • Cooling & grounding",
                    nutrientHighlight = "Rich plant Calcium + Iron + Fiber",
                    howToEnjoy = "Enjoy as warm ragi porridge, ragi dosa, or mixed into roti atta."
                ),
                AyurvedicSuperfood(
                    name = "Soaked Walnuts & Pumpkin Seeds",
                    ayurvedicQuality = "Medhya (Mind-nourishing)",
                    nutrientHighlight = "Omega-3 ALA, zinc & magnesium",
                    howToEnjoy = "Soak 2 walnut halves overnight; sprinkle 1 tbsp roasted pumpkin seeds on salads or curd."
                ),
                AyurvedicSuperfood(
                    name = "Palak, Methi & Beetroot",
                    ayurvedicQuality = "Raktavardhaka (Blood-building)",
                    nutrientHighlight = "Iron, folate & natural nitrates",
                    howToEnjoy = "Always pair with a squeeze of fresh lemon (Vitamin C) and avoid drinking tea right after."
                ),
                AyurvedicSuperfood(
                    name = "Homemade Curd & Buttermilk (Chaas)",
                    ayurvedicQuality = "Deepana (Digestive-friendly)",
                    nutrientHighlight = "Probiotics, calcium & Vitamin B12",
                    howToEnjoy = "Have fresh daytime curd/chaas with roasted cumin; avoid cold curd late at night."
                ),
                AyurvedicSuperfood(
                    name = "Pure Saffron Milk (1–2 strands)",
                    ayurvedicQuality = "Varnya & Sattvic • Gentle mood uplifter",
                    nutrientHighlight = "Antioxidants + Calcium + Tryptophan",
                    howToEnjoy = "Steep just 1–2 strands in warm milk after month 4 — avoid excessive amounts."
                )
            ),
            gentleRemedies = listOf(
                GentleRemedyTip(
                    discomfort = "Acidity & Heartburn",
                    kitchenTip = "Chew 1/2 tsp roasted fennel seeds (saunf) after meals, sip room-temperature milk or coconut water, and stay upright for 45 minutes after dinner."
                ),
                GentleRemedyTip(
                    discomfort = "Iron & Calcium Absorption",
                    kitchenTip = "Keep iron-rich meals/tablets at least 2 hours apart from milk or calcium tablets so both absorb well."
                ),
                GentleRemedyTip(
                    discomfort = "Leg Cramps at Night",
                    kitchenTip = "Include banana, soaked almonds, curd, and plenty of water during the day for magnesium and potassium support."
                )
            ),
            foodsToLimit = listOf(
                DietCautionItem(
                    item = "Tea or coffee immediately after meals",
                    reason = "Tannins block iron absorption from your dal, greens, and prenatal tablets."
                ),
                DietCautionItem(
                    item = "Refined sugary drinks & excess packaged snacks",
                    reason = "Can spike blood sugar ahead of your 24–28 week glucose screening test."
                ),
                DietCautionItem(
                    item = "Very heavy, reheated, or deep-fried late dinners",
                    reason = "Slows digestion and triggers acid reflux as the growing baby presses upward."
                ),
                DietCautionItem(
                    item = "Raw/unwashed salads outside home & unpasteurized juices",
                    reason = "Stick to freshly washed home produce and freshly prepared meals."
                )
            ),
            partnerKitchenTip = "Pita can prepare a soothing warm glass of 2-strand saffron cardamom milk after dinner and remind Maa to space her Calcium and Iron tablets 2 hours apart."
        ),

        TrimesterDietPlan(
            trimester = 3,
            title = "Gentle Strength & Calm Readiness",
            weeksRange = "Weeks 28–40",
            sanskritTheme = "Vata Anulomana • Lightness, Fiber & Strength",
            doshaFocus = "Warm, unctuous (Snigdha), low-salt & Vata-calming",
            summary = "In the final months, baby gains weight rapidly while stomach space feels smaller. Ayurveda favors warm, easily digested, ghee-nourished meals, gentle hydration to ease swelling, and fiber-rich foods to calm Vata.",
            keyNutrients = listOf("High-Quality Protein", "Omega-3 DHA", "Soluble Fiber", "Iron & Potassium", "Warm Hydration"),
            monthlyNotes = listOf(
                MonthlyParicharyaNote(
                    monthNumber = 7,
                    title = "Month 7 • Light & Less Salt",
                    focus = "Keep meals lightly salted and low in excess oil to prevent water retention (edema), with smaller meals more frequently."
                ),
                MonthlyParicharyaNote(
                    monthNumber = 8,
                    title = "Month 8 • Warm Rice Porridge (Yavagu)",
                    focus = "Classical Ayurveda recommends comforting warm rice-milk kheer/porridge (lightly sweetened) and soft khichdi with ghee to sustain maternal Ojas."
                ),
                MonthlyParicharyaNote(
                    monthNumber = 9,
                    title = "Month 9 • Softness & Readiness",
                    focus = "Warm soupy dals, seasonal fruits, soaked dates (if approved by OB-GYN & non-GDM), and calm Vata-soothing warm meals."
                )
            ),
            dailyMealRhythm = listOf(
                MealSlotGuidance(
                    timeWindow = "7:00 – 7:30 AM",
                    slotName = "Early Morning",
                    sattvicIdeas = "Warm water, 5 soaked peeled almonds, 2 walnuts, and 2 soaked soft dates or prunes (skip dates if managing gestational diabetes).",
                    ayurvedicWhy = "Softens digestion, combats constipation, and offers gentle slow-release energy."
                ),
                MealSlotGuidance(
                    timeWindow = "8:30 – 9:30 AM",
                    slotName = "Light, Nourishing Breakfast",
                    sattvicIdeas = "Vegetable dalia, soft paneer bhurji with 1 phulka, oats with chia/flax seeds, or moong dal idli.",
                    ayurvedicWhy = "High fiber + protein keeps fullness comfortable without crowding your stomach."
                ),
                MealSlotGuidance(
                    timeWindow = "11:00 – 11:30 AM",
                    slotName = "Swelling-Relief Hydration",
                    sattvicIdeas = "Coriander-seed infused water (dhania pani), tender coconut water, or fresh cucumber/melon bowl.",
                    ayurvedicWhy = "Gently supports healthy fluid balance and cools late-pregnancy warmth."
                ),
                MealSlotGuidance(
                    timeWindow = "1:00 – 2:00 PM",
                    slotName = "Balanced Midday Meal",
                    sattvicIdeas = "2 soft phulkas + small bowl of rice, thick moong/masoor dal with 1 tsp warm ghee, stir-fried green beans/lauki/toria, and light jeera buttermilk.",
                    ayurvedicWhy = "Provides steady protein for baby's final brain and weight growth without heaviness."
                ),
                MealSlotGuidance(
                    timeWindow = "4:30 – 5:00 PM",
                    slotName = "Small Evening Boost",
                    sattvicIdeas = "Warm vegetable/moong soup, roasted makhana, boiled sweet potato chaat with lemon, or a small bowl of lightly sweetened sabudana/rice kheer.",
                    ayurvedicWhy = "Easy on a compressed stomach while satisfying afternoon hunger calmly."
                ),
                MealSlotGuidance(
                    timeWindow = "7:00 – 8:00 PM",
                    slotName = "Early Dinner & Warm Milk",
                    sattvicIdeas = "Early, soft soupy khichdi or lauki-dal with 1 tsp ghee; sip warm turmeric-cardamom or plain warm milk 1 hour before sleeping on your left side.",
                    ayurvedicWhy = "Eating 2+ hours before lying down dramatically eases late-trimester heartburn."
                )
            ),
            superfoods = listOf(
                AyurvedicSuperfood(
                    name = "Warm Moong Khichdi & Ghee",
                    ayurvedicQuality = "Snigdha & Vata-pacifying",
                    nutrientHighlight = "Complete amino acids + gentle energy",
                    howToEnjoy = "Cook slightly soupy with bottle gourd (lauki), turmeric, and 1 tsp pure ghee."
                ),
                AyurvedicSuperfood(
                    name = "Soaked Dates & Prunes (Weeks 36+)",
                    ayurvedicQuality = "Balya • Natural gentle fiber",
                    nutrientHighlight = "Iron, potassium & natural fiber",
                    howToEnjoy = "Enjoy 2–4 soft dates daily only if your blood sugar is normal (check with OB-GYN for GDM)."
                ),
                AyurvedicSuperfood(
                    name = "Coriander Seed Water (Dhania Pani)",
                    ayurvedicQuality = "Mutrala & Cooling",
                    nutrientHighlight = "Gentle natural hydration support",
                    howToEnjoy = "Soak 1 tsp whole coriander seeds overnight, strain, and sip cool/room-temp in the morning."
                ),
                AyurvedicSuperfood(
                    name = "Roasted Flax & Chia Seeds",
                    ayurvedicQuality = "Vata-calming • Lubricating",
                    nutrientHighlight = "Plant Omega-3 + gentle bowel regularity",
                    howToEnjoy = "Stir 1 tsp ground flax or soaked chia into morning oats, curd, or roti dough."
                ),
                AyurvedicSuperfood(
                    name = "Warm Rice-Milk Porridge (Yavagu)",
                    ayurvedicQuality = "Ojas-enhancing • Month 8 classic",
                    nutrientHighlight = "Easy carbohydrates + calcium",
                    howToEnjoy = "Simmer hand-pounded rice in milk with green cardamom and minimal jaggery/palm sugar."
                )
            ),
            gentleRemedies = listOf(
                GentleRemedyTip(
                    discomfort = "Ankle & Foot Swelling",
                    kitchenTip = "Reduce extra table salt, pickles, and papad; sip coriander-seed water and elevate feet for 15 minutes in the afternoon."
                ),
                GentleRemedyTip(
                    discomfort = "Constipation & Heaviness",
                    kitchenTip = "Sip warm water on waking, eat soaked raisins/prunes or ripe pear, and include 1 tsp warm ghee in dinner khichdi."
                ),
                GentleRemedyTip(
                    discomfort = "Late-Night Heartburn & Shortness of Breath",
                    kitchenTip = "Keep dinner portions small and finish eating by 7:30–8:00 PM; avoid drinking large glasses of water during meals — sip between meals instead."
                )
            ),
            foodsToLimit = listOf(
                DietCautionItem(
                    item = "Excess salt, pickles (achaar), papad & salty snacks",
                    reason = "Increases fluid retention, foot swelling, and blood pressure strain in late pregnancy."
                ),
                DietCautionItem(
                    item = "Large heavy meals right before bedtime",
                    reason = "Worsens reflux and disrupts restful left-side sleep."
                ),
                DietCautionItem(
                    item = "Castor oil or 'labor-inducing' home concoctions",
                    reason = "Never take herbal labor-inducing remedies or castor oil — always follow your OB-GYN's safe delivery plan."
                ),
                DietCautionItem(
                    item = "Excess sweet laddus if managing Gestational Diabetes (GDM)",
                    reason = "Pair carbs with protein/fiber and follow your dietitian's blood-sugar meal plan."
                )
            ),
            partnerKitchenTip = "Pita can take over early dinner prep (warm soupy khichdi or dal-roti by 7:30 PM) and keep soaked coriander water & healthy bedside snacks stocked for Maa."
        )
    )

    fun planForTrimester(trimester: Int): TrimesterDietPlan {
        val safeTri = trimester.coerceIn(1, 3)
        return plans.first { it.trimester == safeTri }
    }
}
