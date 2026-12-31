package com.example.data.model

/** Baby's average size in one week, something of about that size, and one thing that is developing. */
internal data class BabyGrowth(
    val sizeMetaphor: String,
    val length: String,
    val weight: String,
    val developing: String
)

/** Up to this week baby is measured from head to bottom, and after it from head to heel. */
const val LAST_WEEK_MEASURED_TO_BOTTOM = 19

internal const val FIRST_GROWTH_WEEK = 4

/**
 * One entry for each week from 4 to 40.
 *
 * Lengths and weights from week 8 are the averages in
 * https://parenting.firstcry.com/articles/foetal-growth-chart-week-by-week-length-weight/
 * Earlier weeks are rough, as baby is too small to weigh. What is developing follows
 * https://my.clevelandclinic.org/health/articles/7247-fetal-development-stages-of-growth
 */
internal val babyGrowthByWeek: List<BabyGrowth> = listOf(
    // Week 4
    BabyGrowth(
        "Mustard seed", "0.2 cm", "< 1 g",
        "Baby is settling into the womb, and the sac that will protect them is starting to form."
    ),
    // Week 5
    BabyGrowth(
        "Sesame seed", "0.3 cm", "< 1 g",
        "The beginnings of the brain and spine are forming, and a tiny heart tube starts to pulse."
    ),
    // Week 6
    BabyGrowth(
        "Lentil", "0.6 cm", "< 1 g",
        "Small buds appear that will grow into arms and legs."
    ),
    // Week 7
    BabyGrowth(
        "Chickpea", "1 cm", "< 1 g",
        "Bones are beginning to form, and the face is slowly taking shape."
    ),
    // Week 8
    BabyGrowth(
        "Lotus seed", "1.6 cm", "1 g",
        "All the main organs have started to develop. Hands and feet are still webbed."
    ),
    // Week 9
    BabyGrowth(
        "Grape", "2.3 cm", "2 g",
        "Tooth buds and taste buds are starting to form."
    ),
    // Week 10
    BabyGrowth(
        "Amla", "3.1 cm", "4 g",
        "Arms, legs, fingers and toes are formed, and the outer ears are taking shape."
    ),
    // Week 11
    BabyGrowth(
        "Fig", "4.1 cm", "7 g",
        "Baby can open and close their fists and mouth."
    ),
    // Week 12
    BabyGrowth(
        "Lime", "5.4 cm", "14 g",
        "All the organs are in place and will keep maturing until birth."
    ),
    // Week 13
    BabyGrowth(
        "Peach", "7.4 cm", "23 g",
        "The vocal cords are forming, and the body is catching up with the head."
    ),
    // Week 14
    BabyGrowth(
        "Chikoo", "8.7 cm", "43 g",
        "The skin is getting thicker, and fine hair is starting to grow."
    ),
    // Week 15
    BabyGrowth(
        "Apple", "10.1 cm", "70 g",
        "Baby is starting to move with purpose, such as bringing a hand to the mouth."
    ),
    // Week 16
    BabyGrowth(
        "Guava", "11.6 cm", "100 g",
        "The ears are developing, and baby may begin to hear your voices."
    ),
    // Week 17
    BabyGrowth(
        "Pear", "13 cm", "140 g",
        "Baby is starting to put on fat, and a creamy coating protects the skin."
    ),
    // Week 18
    BabyGrowth(
        "Pomegranate", "14.2 cm", "190 g",
        "Soft, fine hair covers the body, and baby may have times of sleeping and waking."
    ),
    // Week 19
    BabyGrowth(
        "Sweet potato", "15.3 cm", "240 g",
        "Baby is getting stronger. You may feel the first small kicks around now."
    ),
    // Week 20
    BabyGrowth(
        "Mango", "25.6 cm", "300 g",
        "Halfway there. The parts of the brain for touch, taste, smell, sight and hearing are growing."
    ),
    // Week 21
    BabyGrowth(
        "Carrot", "26.7 cm", "360 g",
        "Arms and legs move together more smoothly, and more often."
    ),
    // Week 22
    BabyGrowth(
        "Papaya", "27.8 cm", "430 g",
        "Baby's grip is getting stronger, and your heartbeat is a familiar sound."
    ),
    // Week 23
    BabyGrowth(
        "Brinjal", "28.9 cm", "501 g",
        "Baby is starting to gain weight faster."
    ),
    // Week 24
    BabyGrowth(
        "Corn cob", "30 cm", "600 g",
        "The lungs are growing, though they still need many weeks to be ready."
    ),
    // Week 25
    BabyGrowth(
        "Cauliflower", "34.6 cm", "660 g",
        "More body fat is making the skin look smoother, and the nerves are maturing quickly."
    ),
    // Week 26
    BabyGrowth(
        "Bunch of marigolds", "35.6 cm", "760 g",
        "The lungs begin making a substance that will help baby breathe after birth."
    ),
    // Week 27
    BabyGrowth(
        "Bottle gourd", "36.6 cm", "875 g",
        "Baby can open their eyes and blink, and has eyelashes."
    ),
    // Week 28
    BabyGrowth(
        "Tender coconut", "37.6 cm", "1 kg",
        "Baby may start to turn head down over the coming weeks."
    ),
    // Week 29
    BabyGrowth(
        "Ridge gourd", "38.6 cm", "1.2 kg",
        "There is less room now, so movements may feel more like pokes and stretches."
    ),
    // Week 30
    BabyGrowth(
        "Cabbage", "39.9 cm", "1.3 kg",
        "The brain is growing fast, and baby is getting better at staying warm."
    ),
    // Week 31
    BabyGrowth(
        "Bunch of bananas", "41.1 cm", "1.5 kg",
        "Baby takes in more sounds and light, with clearer times of sleeping and waking."
    ),
    // Week 32
    BabyGrowth(
        "Muskmelon", "42.4 cm", "1.7 kg",
        "The skin is no longer see-through. Most organs are well formed, and the lungs and brain are still maturing."
    ),
    // Week 33
    BabyGrowth(
        "Banana flower", "43.7 cm", "1.9 kg",
        "The bones are hardening, but the skull stays soft to make birth easier."
    ),
    // Week 34
    BabyGrowth(
        "Pineapple", "45 cm", "2.1 kg",
        "The creamy coating that protects baby's skin is getting thicker."
    ),
    // Week 35
    BabyGrowth(
        "Pumpkin", "46.2 cm", "2.4 kg",
        "The brain is still growing, and baby is filling out week by week."
    ),
    // Week 36
    BabyGrowth(
        "Honeydew melon", "47.4 cm", "2.6 kg",
        "Most of the fine body hair is gone, and there may be hair on the head."
    ),
    // Week 37
    BabyGrowth(
        "Jackfruit", "48.6 cm", "2.9 kg",
        "Baby may move lower into your pelvis, getting ready for birth."
    ),
    // Week 38
    BabyGrowth(
        "Ash gourd", "49.8 cm", "3.1 kg",
        "Baby is still gaining weight, and the lungs and brain keep maturing."
    ),
    // Week 39
    BabyGrowth(
        "Bunch of coconuts", "50.7 cm", "3.3 kg",
        "Baby is now full term and ready to be born."
    ),
    // Week 40
    BabyGrowth(
        "Watermelon", "51.2 cm", "3.5 kg",
        "This is the week of your due date. Many babies come a little before or after it."
    )
)
