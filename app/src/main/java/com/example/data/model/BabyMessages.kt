package com.example.data.model

/** What baby talks about. One for each day of a pregnancy week, in this order. */
enum class BabyTopic { GROWING, MOVING, EATING, BONDING, CHECKUP, FATHER, CALM }

data class BabyMessage(
    val topic: BabyTopic,
    val hello: String,
    val words: String,
    val activity: String
)

/**
 * A message from baby for every day from week 4, with one small thing to do at that stage.
 *
 * Written from these sources, read in December 2026. A doctor should review any change:
 * - Check-ups, tablets, vaccines, scan, sugar test, birth plan and danger signs: ICMR Standard
 *   Treatment Workflow "Ante-natal management of normal pregnancy" (December 2025)
 * - Td, Tdap (27 to 36 weeks) and flu vaccines: FOGSI position statement (2026)
 * - Free check-ups on the 9th: National Health Mission, PMSMA
 * - Yoga and breathing: Ministry of Women and Child Development protocol on Vikaspedia. It says to
 *   avoid Kapalabhati, Bhastrika and holding the breath
 * - Exercise, food, caffeine and baby's movements: NHS
 * - Falling asleep on the side from 28 weeks: NHS trusts and Tommy's
 * - Baby's development: Cleveland Clinic and MedlinePlus
 */
object BabyMessages {
    private const val PREGNANCY_DAYS = 280L
    private const val FIRST_DAY = 28L

    /** Baby stops writing two weeks after the due date, when the baby has surely been born. */
    fun lastEpochDay(dueDateEpochDay: Long): Long = BabyReadings.lastEpochDay(dueDateEpochDay)

    /** Null once [lastEpochDay] has passed. Week 40 is used again for the week after it. */
    fun forDay(dueDateEpochDay: Long, todayEpochDay: Long): BabyMessage? {
        if (todayEpochDay > lastEpochDay(dueDateEpochDay)) return null
        val daysPregnant = (PREGNANCY_DAYS - (dueDateEpochDay - todayEpochDay)).coerceAtLeast(FIRST_DAY)
        val index = (daysPregnant - FIRST_DAY).toInt()
        return all.getOrNull(index) ?: all.getOrNull(index - BabyTopic.entries.size)
    }

    /** Never the message meant for the father. On that day of the week she gets a loving note instead. */
    fun forMother(dueDateEpochDay: Long, todayEpochDay: Long): BabyMessage? {
        val message = forDay(dueDateEpochDay, todayEpochDay)
        if (message?.topic != BabyTopic.FATHER) return message
        val week = (PREGNANCY_DAYS - (dueDateEpochDay - todayEpochDay)).coerceAtLeast(FIRST_DAY) / 7
        return lovingNotes[week.mod(lovingNotes.size)]
    }

    /** Baby's small request to the father, once a week. Null on the other days. */
    fun forFather(dueDateEpochDay: Long, todayEpochDay: Long): BabyMessage? =
        forDay(dueDateEpochDay, todayEpochDay)?.takeIf { it.topic == BabyTopic.FATHER }

    private fun day(hello: String, words: String, activity: String) = Triple(hello, words, activity)

    private fun week(vararg days: Triple<String, String, String>): List<BabyMessage> =
        days.mapIndexed { i, (hello, words, activity) ->
            BabyMessage(BabyTopic.entries[i], hello, words, activity)
        }

    internal val lovingNotes: List<BabyMessage> = listOf(
        BabyMessage(
            BabyTopic.BONDING, "You are my favourite place.", "It is warm here, and I am with you all day.",
            "Rest both hands on your belly for a minute."
        ),
        BabyMessage(
            BabyTopic.BONDING, "I like being with you.", "We don't have to do anything special today.",
            "Sit somewhere comfortable for 5 minutes and do nothing."
        ),
        BabyMessage(
            BabyTopic.BONDING, "You are doing well, Maa.", "Even on the days when it doesn't feel like it.",
            "Tell yourself one kind thing, out loud."
        ),
        BabyMessage(
            BabyTopic.BONDING, "Let's look at the sky.", "I want to see it with you one day.",
            "Look up for a minute and tell me what you see."
        ),
        BabyMessage(
            BabyTopic.BONDING, "What made you smile today?", "I would love to know.",
            "Tell me about one good moment from today."
        ),
        BabyMessage(
            BabyTopic.BONDING, "Your voice is my home.", "Loud, soft or sleepy, I will love it.",
            "Talk to me about anything for a minute."
        ),
        BabyMessage(
            BabyTopic.BONDING, "Let someone help you.", "You take care of me. Someone can take care of you.",
            "Ask for help with one small thing today."
        ),
        BabyMessage(
            BabyTopic.BONDING, "I will have your stories.", "The funny ones are the best.",
            "Tell me about a time you laughed until you cried."
        ),
        BabyMessage(
            BabyTopic.BONDING, "Do something you love.", "Your happy things will be my happy things.",
            "Spend 10 minutes on something just for you."
        ),
        BabyMessage(
            BabyTopic.BONDING, "Thank you for today.", "You carried me through all of it.",
            "Name one thing your body did well today."
        ),
        BabyMessage(
            BabyTopic.BONDING, "Remember this day with me.", "It will be a story for us later.",
            "Take a photo of something ordinary and lovely."
        ),
        BabyMessage(
            BabyTopic.BONDING, "I am never far away.", "Wherever you go today, I come too.",
            "Say \"we\" instead of \"I\" for a while, and smile."
        )
    )

    internal val all: List<BabyMessage> = listOf(
        week( // 4
            day("Hi Maa! I have just arrived.", "I am about as big as a mustard seed, and I am settling into my new home.",
                "Put one hand on your belly and say hello."),
            day("Let's start softly.", "You don't need to do anything big for me. A gentle walk is lovely.",
                "Walk for 10 minutes at a pace where you can still talk easily."),
            day("I like simple food.", "Fresh, warm, well-cooked food is a good start for both of us.",
                "Wash fruits and vegetables well before you eat them today."),
            day("You are my whole world.", "I can't hear you yet, but you can begin our story now.",
                "Write one line to me in Notes: how did you feel when you found out?"),
            day("A small tablet helps me.", "Folic acid helps my brain and spine form well in these early weeks.",
                "Ask your doctor about your daily folic acid tablet, if you have not yet."),
            day("A message for Paa.", "Maa may feel tired already, even if nobody can see me.",
                "Paa, take one job off Maa's list today."),
            day("Breathe with me.", "When you slow down, our day feels softer.",
                "Sit comfortably and take 5 slow breaths, without holding any of them.")
        ),
        week( // 5
            day("My heart is starting!", "This week a tiny tube that will become my heart begins to pulse.",
                "Close your eyes for a minute and feel your own heartbeat too."),
            day("Roll your shoulders.", "Little movements keep you comfortable.",
                "Roll your shoulders forward and back, 3 slow times each."),
            day("Small meals are fine.", "If your tummy feels unsettled, eat a little at a time.",
                "Keep a dry snack near your bed for the morning."),
            day("Tell me your name for me.", "I would love a sweet name, even a funny one.",
                "Choose a nickname for me. You can add it in Settings."),
            day("Let's make a list.", "A doctor will want to know about your health before me too.",
                "Write down any medicines you take and any illness you have had."),
            day("Paa, listen first.", "Maa may have big feelings this week.",
                "Paa, ask her \"How are you today?\" and just listen."),
            day("Hum like a bee.", "Bhramari is a soft humming breath from yoga.",
                "Breathe in, then hum gently as you breathe out. Do 5 rounds.")
        ),
        week( // 6
            day("I have tiny buds!", "They will grow into my arms and legs.",
                "Wiggle your fingers and toes, and think of mine."),
            day("Turn your ankles.", "It feels good after sitting for a long time.",
                "Circle each ankle 5 times one way, then 5 times the other."),
            day("Water, please!", "Sip often, more so if you have been sick.",
                "Keep a bottle of water beside you today."),
            day("Draw our family.", "Stick figures are perfect. I am the smallest one!",
                "Make a small drawing and keep it for me."),
            day("Time for our first visit.", "The doctor checks your weight, blood pressure, blood and urine.",
                "Book your first check-up if you have not had one yet."),
            day("Paa, come along!", "I would love you both at the first visit.",
                "Paa, keep the day of the next visit free."),
            day("Rest is work too.", "You are building a whole person. That is why you feel sleepy.",
                "Lie down for 20 minutes this afternoon, if you can.")
        ),
        week( // 7
            day("My head is so big!", "It is large for my body, because my brain is growing fast.",
                "Smile at your round-headed little one."),
            day("Stretch your neck.", "Slow and easy, no pushing.",
                "Tilt your head to the right and left, 3 times each."),
            day("A little protein for us.", "Dal, curd, paneer and well-cooked eggs are good choices.",
                "Add one of these to a meal today."),
            day("Do you know this song?", "One day I will know the songs you love.",
                "Pick one song that will be ours."),
            day("I get my own card.", "The Mother and Child Protection card keeps all our checks in one place.",
                "Ask for it at your visit, and keep it safe."),
            day("Paa, open the windows.", "Strong smells can upset Maa now.",
                "Paa, cook something simple that she can enjoy."),
            day("Mountain time.", "In Tadasana, you stand tall and steady like a mountain.",
                "Stand with both feet flat and take 5 slow breaths. Keep a wall nearby.")
        ),
        week( // 8
            day("My hands look like paddles!", "My fingers are still joined together.",
                "Rest your open palm on your belly, like a high five."),
            day("Ten easy minutes.", "A short walk counts, and you can add more later.",
                "Take a 10 minute walk after a meal."),
            day("Tea time? Just a little.", "Too much caffeine is not good for us.",
                "Keep tea and coffee to about 2 small cups in the whole day."),
            day("Tell me about your own mother.", "She is my grandmother. What is she like?",
                "Tell me one happy story from when you were small."),
            day("Will you see me soon?", "A scan before 24 weeks shows how old I am and how I am doing.",
                "Ask your doctor when our first scan should be."),
            day("Paa, a kind word.", "Maa may not feel like herself today.",
                "Paa, tell her one thing you love about her."),
            day("Sleep early tonight.", "The night is quiet, and so am I.",
                "Put your phone away 30 minutes before bed.")
        ),
        week( // 9
            day("I have toes!", "My taste buds are beginning too.",
                "Eat something you truly enjoy today and tell me its name."),
            day("Sit tall with me.", "Sukhasana is simply sitting cross-legged in comfort.",
                "Sit on a cushion with a straight back for 3 minutes."),
            day("Something colourful.", "Different colours on your plate bring us different good things.",
                "Eat one orange and one green vegetable today."),
            day("Write me a letter.", "I will read it when I am big.",
                "Write three lines to me and save them in Notes."),
            day("No new tablets without asking.", "Even common tablets and herbs can affect us.",
                "Check with your doctor before taking any new medicine."),
            day("Paa, the heavy things are yours.", "Buckets and big bags can wait for you.",
                "Paa, carry the shopping and the water today."),
            day("Left and right breath.", "Nadi Shodhana is slow breathing through one side, then the other.",
                "Do 5 slow rounds. Don't hold your breath in between.")
        ),
        week( // 10
            day("Count my fingers!", "They are separate now, and so are my toes.",
                "Count your own fingers slowly, one for each thing you love."),
            day("Feel your strong centre.", "The muscles low in your body hold me up.",
                "Squeeze them as if stopping urine, but not while you are passing it. Let go. Repeat 10 times."),
            day("Curd is cool.", "Curd and milk give us calcium. Choose boiled or pasteurised milk.",
                "Have a bowl of curd with lunch."),
            day("Read to us.", "It doesn't matter what you read. It is our time.",
                "Read one page of any book aloud."),
            day("Know when to call.", "Bleeding, bad pain or fever should not wait.",
                "Open \"When to call the doctor\" and save your doctor's number."),
            day("Paa, save the number too.", "Then we are all ready.",
                "Paa, save Maa's doctor in your phone."),
            day("A quiet mind.", "You don't have to stop your thoughts. Let them pass like clouds.",
                "Sit quietly for 5 minutes.")
        ),
        week( // 11
            day("I can open my fists!", "I open and close my hands and my mouth. You can't feel me yet.",
                "Open and close your hands slowly 5 times with me."),
            day("Let's sway.", "Music makes walking more fun.",
                "Put on a slow song and sway for a few minutes."),
            day("Nuts for you.", "A small handful makes a good snack between meals.",
                "Try a few almonds, walnuts or roasted chana, unless you are allergic."),
            day("I have a secret.", "You may not look different yet, but I am here.",
                "Take a photo of yourself today for our memories."),
            day("A question for the doctor.", "Some parents choose extra screening tests around now.",
                "Ask which tests are useful for us, and why."),
            day("Paa, a foot rub?", "Maa's feet carry two of us now.",
                "Paa, give her feet a gentle rub tonight."),
            day("Rest from the screen.", "Your eyes work hard all day.",
                "Close your eyes for 5 minutes with a sound you like.")
        ),
        week( // 12
            day("I am practising!", "I can drink tiny sips of the water around me.",
                "Drink a glass of water with me. Cheers!"),
            day("A longer walk today?", "If you feel well, we can do a bit more.",
                "Walk for 15 minutes, and slow down if you can't talk easily."),
            day("Fruit for a snack.", "I like it when you feel fresh.",
                "Eat one fruit you have not had this week."),
            day("Shall we tell people?", "Some families share the news now. It is your choice.",
                "Talk about who you want to tell first."),
            day("A vaccine for us both.", "The Td vaccine protects us from tetanus and diphtheria.",
                "Ask if your first Td dose is due."),
            day("Paa, plan something small.", "A happy day is a gift for all of us.",
                "Paa, plan a quiet outing Maa will enjoy."),
            day("Thank you, Maa.", "Twelve weeks of care, and I felt all of it.",
                "Think of three things you are thankful for tonight.")
        ),
        week( // 13
            day("I am growing a voice!", "My vocal cords are forming, ready for my first cry.",
                "Say your favourite word to me out loud."),
            day("Loosen your back.", "On hands and knees, make your back round and then flat, like a cat.",
                "Do 5 slow rounds, if it feels comfortable."),
            day("Dal day!", "Dal, beans and leafy greens give us iron.",
                "Squeeze a little lemon on top. It helps you take in the iron."),
            day("What do you hope for me?", "You don't have to say something big.",
                "Finish this line: \"I hope you will always...\""),
            day("Next visit, please!", "We are moving into the second part of our journey.",
                "Check the date of your next visit, and add it in Care."),
            day("Paa, talk to me.", "I can't hear you yet, but it is good practice.",
                "Paa, say goodnight to me tonight."),
            day("Slow your breath out.", "Make it longer than your breath in. It is calming.",
                "Breathe in for 4 and out for 6, five times.")
        ),
        week( // 14
            day("I have my own marks!", "My fingerprints are beginning to form. Nobody else has the same.",
                "Look closely at your fingertips. They are only yours too."),
            day("A new stage, a new step.", "Many mothers have more energy now.",
                "Try 20 minutes of walking today, all at once or in parts."),
            day("Iron time.", "You need more blood now, for both of us.",
                "Add greens, beetroot or rajma to one meal today."),
            day("Let's dance slowly.", "I am floating, so every step feels like a swing.",
                "Dance to one slow song in your room."),
            day("A new tablet may begin.", "Doctors often start iron and folic acid tablets around 14 to 16 weeks.",
                "Ask about yours. Take it with water or lemon juice."),
            day("Paa, be the reminder.", "Tablets are easy to forget.",
                "Paa, ask Maa if she has taken today's tablets."),
            day("Easy yoga.", "A trained teacher can show you what is safe for us.",
                "Before you join a class, ask your doctor if yoga suits you.")
        ),
        week( // 15
            day("I may be sucking my thumb!", "I am moving on purpose now.",
                "Rest your hand low on your belly for a minute."),
            day("Strong legs, happy back.", "Sit on a chair and stand up slowly, using your legs.",
                "Do it 8 times, holding on to something if you need to."),
            day("Calcium is for bones.", "Mine are getting harder every week.",
                "Have milk, curd, ragi or til today."),
            day("Tell me about today.", "I like ordinary days too.",
                "Tell me the best thing that happened today."),
            day("Two tablets, two times.", "Iron and calcium don't work well when taken together.",
                "Take calcium with a meal, and iron at a different time."),
            day("Paa, what will you teach me?", "Cricket? Cooking? Jokes?",
                "Paa, tell Maa one thing you want to teach me."),
            day("A cooling breath.", "A slow, soft breath can help on a warm day.",
                "Sit in a cool place and take 10 slow breaths.")
        ),
        week( // 16
            day("I might hear you soon!", "My ears are getting ready for your voice.",
                "Say good morning to me tomorrow, as soon as you wake up."),
            day("Off your back, please.", "From now on, exercise is better sitting, standing or on your side.",
                "Skip exercises that keep you flat on your back."),
            day("A good breakfast.", "Starting the day with food helps you feel steady.",
                "Eat something warm within an hour of waking."),
            day("Our bedtime song.", "If you sing the same one often, it can become ours.",
                "Hum our song tonight before you sleep."),
            day("Is a second dose due?", "The second Td dose comes at least four weeks after the first.",
                "Check your card for the date."),
            day("Paa, sing too!", "Your voice will be special to me.",
                "Paa, sing one line with Maa. Even badly!"),
            day("Feet up.", "You have been carrying us both all day.",
                "Rest with your feet raised for 15 minutes.")
        ),
        week( // 17
            day("I have a creamy coat!", "It protects my skin while I float.",
                "Rub a little oil or cream on your own skin, slowly."),
            day("Balance with me.", "My weight is changing how you stand.",
                "Wear flat shoes and stand tall on your walk today."),
            day("Snack smart.", "Two small snacks can keep you from getting too hungry.",
                "Try fruit with curd, or roasted makhana."),
            day("Do we have a photo?", "One day I will ask what you looked like.",
                "Take a picture of your belly from the side."),
            day("A question about worms.", "In India, one deworming tablet is often given in this stage.",
                "Ask your doctor if you need it. Don't take it on your own."),
            day("Paa, make her laugh.", "I like happy days.",
                "Paa, tell Maa your silliest joke."),
            day("Listen to the rain.", "Nature sounds can be so restful.",
                "Play a river or rain sound for 10 minutes.")
        ),
        week( // 18
            day("I am soft and fuzzy!", "Fine hair is growing on my skin. It goes away before I come.",
                "Stroke your belly as softly as you would stroke my hair."),
            day("Warm up first.", "Your body likes a gentle start.",
                "Do 3 shoulder rolls and 5 ankle circles before you walk."),
            day("Fresh and cooked.", "Food cooked well is safer for us.",
                "Eat eggs, fish and meat only when they are fully cooked."),
            day("Did you feel me?", "It can be like bubbles or a flutter. For many it comes later.",
                "Sit still for a few minutes and notice."),
            day("The big scan.", "The detailed scan is usually done between 18 and 20 weeks.",
                "Ask for your scan date, if you don't have one."),
            day("Paa, come to the scan!", "You may see me moving.",
                "Paa, keep the scan day free."),
            day("A happy picture.", "Think of a place where you feel safe.",
                "Close your eyes and picture it for 3 minutes.")
        ),
        week( // 19
            day("Hic! Hic!", "I can get hiccups now.",
                "Laugh with me. Tell me what gives you hiccups."),
            day("Get up and move.", "Sitting too long makes you stiff.",
                "Stand and stretch for 2 minutes every hour today."),
            day("Bones and teeth.", "Calcium keeps you strong too.",
                "If the doctor gave you calcium, take it with food."),
            day("Say my name again.", "I can start hearing sounds around now.",
                "Call me by my nickname three times today."),
            day("Bring your questions.", "No question is too small for the doctor.",
                "Write two questions for the scan or your next visit."),
            day("Paa, come close.", "I am learning voices.",
                "Paa, speak to me near Maa's belly tonight."),
            day("A kind thought.", "Your body is doing something wonderful.",
                "Tell yourself: \"I am doing well.\"")
        ),
        week( // 20
            day("We are halfway!", "My brain is making places for touch, taste, smell, sight and sound.",
                "Celebrate with something sweet and small."),
            day("Open your hips.", "Badhakonasana is sitting with the soles of your feet together.",
                "Sit this way for 1 minute. Don't press your knees down."),
            day("Fibre helps.", "Whole grains, fruit and vegetables keep your tummy moving.",
                "Eat one extra helping of vegetables today."),
            day("A halfway letter.", "So much has already happened.",
                "Write to me about the best moment so far."),
            day("Our halfway check.", "The doctor checks your blood, urine, blood pressure and my growth.",
                "Make sure a visit is booked around now."),
            day("Paa, you are halfway too!", "You are becoming a father, day by day.",
                "Paa, write one line to me in Notes."),
            day("Rest your eyes.", "Twenty quiet minutes can feel like a holiday.",
                "Use Eye rest once today.")
        ),
        week( // 21
            day("I am doing kicks!", "My arms and legs move together better now.",
                "Move your arms like a slow swimmer, just like me."),
            day("Stand up to wash up.", "Pelvic tilts can ease your back.",
                "Stand against a wall and gently tuck your tailbone under, 10 times."),
            day("Little and often.", "I am taking up more space now.",
                "Try five small meals instead of three big ones."),
            day("What does the sky look like?", "I can't see it, so tell me.",
                "Go outside and describe the sky to me."),
            day("The 9th is for us.", "Government health centres give free check-ups to mothers on the 9th of every month.",
                "Ask your ASHA worker or health centre about it."),
            day("Paa, feel for me.", "Be patient. I may be sleeping!",
                "Paa, rest your hand on Maa's belly for 5 minutes."),
            day("Hum me a tune.", "A slow hum relaxes you.",
                "Do 5 rounds of Bhramari, the humming breath.")
        ),
        week( // 22
            day("I can hear your heart!", "Your heartbeat and your breathing are my music.",
                "Take 5 slow breaths, and know I may be listening."),
            day("A walk with a friend.", "If you can chat, your speed is right.",
                "Invite someone to walk with you today."),
            day("Good fats.", "Nuts and seeds help us both.",
                "Add a spoon of seeds or a few nuts to your food."),
            day("Let's play a game.", "I touch my ears and my cord. What can you touch?",
                "Name five things you can touch right now."),
            day("Have you felt me yet?", "Most mothers feel their baby move by 24 weeks.",
                "If you have not by 24 weeks, tell your doctor."),
            day("Paa, a story please.", "A short one is fine.",
                "Paa, read a story aloud tonight."),
            day("Legs on a pillow.", "It feels good after a long day.",
                "Rest with your legs raised for 15 minutes.")
        ),
        week( // 23
            day("I am filling out!", "I am starting to store fat, so I will look rounder.",
                "Smile at your growing belly in the mirror."),
            day("Warrior Maa!", "A strong stance can make you feel brave.",
                "Stand with your feet wide and arms out for 3 breaths. Stay near a wall."),
            day("Keep the iron going.", "My little store of iron comes from you.",
                "Have greens or dal with lemon today."),
            day("Which song was that?", "If a song makes you happy, play it again.",
                "Play our song at the same time as yesterday."),
            day("How is your blood?", "A simple blood test shows if you need more iron.",
                "Ask when your haemoglobin was last checked."),
            day("Paa, dinner is on you.", "Even khichdi is perfect.",
                "Paa, make or bring dinner tonight."),
            day("Slow evening.", "The way we end the day matters.",
                "Dim the lights an hour before you sleep.")
        ),
        week( // 24
            day("My lungs are growing.", "They are not ready for air yet, so I will stay with you.",
                "Take a deep breath in for me, then let it go slowly."),
            day("Side to side.", "I float gently as you move.",
                "Sway from side to side for 2 minutes. Hold a chair if you like."),
            day("Easy on the sugar.", "A sweet once in a while is fine. Every day is too much.",
                "Choose fruit in place of a sweet today."),
            day("Sing it again!", "Babies can remember songs they hear often.",
                "Sing the same lullaby every evening this week."),
            day("A test for sugar.", "Doctors check for pregnancy diabetes after 24 weeks. It is common.",
                "Ask when to have your sugar test."),
            day("Paa, after dinner?", "A short walk is good for all of us.",
                "Paa, take Maa for a 10 minute walk tonight."),
            day("Just be here.", "Nothing to finish, nothing to fix.",
                "Sit with both hands on your belly for 5 minutes.")
        ),
        week( // 25
            day("My skin is getting smoother.", "I am putting on a little weight.",
                "Stroke your belly slowly in circles."),
            day("Squeeze and let go.", "Those low muscles need practice for my birth day.",
                "Squeeze, hold for a few seconds and let go. Do it 10 times."),
            day("Drink up!", "Water helps with tiredness and a slow tummy.",
                "Drink one more glass than you did yesterday."),
            day("Was that you, Maa?", "I react to sounds now.",
                "Clap softly near your belly, and see if I move."),
            day("Did you get your results?", "It is good to know what each test says.",
                "Ask your doctor to explain your last reports."),
            day("Paa, listen for me.", "I may move when you speak.",
                "Paa, say hello to me and wait for an answer."),
            day("A cooler room.", "You may feel warmer than usual now.",
                "Rest somewhere airy and take 10 slow breaths.")
        ),
        week( // 26
            day("I am getting my colour!", "My body is making the colour for my skin and eyes.",
                "Guess whose eyes I will have."),
            day("Reach up, gently.", "Tadasana helps you stand well with a bigger belly.",
                "Stand tall for 5 breaths. Lower your arms if you feel dizzy."),
            day("A rainbow plate.", "I can taste some of what you eat.",
                "Try three colours of food in one meal."),
            day("What are you wearing?", "Describe it to me, with every colour.",
                "Dress in something that makes you feel beautiful."),
            day("A flu vaccine?", "It can protect you, and me after I am born.",
                "Ask your doctor if you should have it."),
            day("Paa, a list!", "I will need some small clothes.",
                "Paa, start a list of what I will need."),
            day("Rest in a soft light.", "Sunrise and sunset are calm times.",
                "Sit where you can see the sky for 10 minutes.")
        ),
        week( // 27
            day("Peekaboo!", "I can open my eyes and blink.",
                "Play peekaboo with me: cover your eyes, then say boo!"),
            day("Stretch your legs.", "They work harder with me on board.",
                "Sit with your legs straight and point your toes up and down, 10 times."),
            day("Something for later.", "Constant hunger is no fun.",
                "Keep a healthy snack in your bag."),
            day("Read me a story.", "I am getting used to the rhythm of your voice.",
                "Read a Dharma story from Wisdom aloud to me."),
            day("One more vaccine.", "Tdap helps protect me from whooping cough. It is given at 27 to 36 weeks.",
                "Ask your doctor about it."),
            day("Paa, do you snore?", "Then I may know that sound too!",
                "Paa, let Maa pick the comfortable side of the bed."),
            day("A longer breath out.", "You will use this breath when I am born.",
                "Breathe out slowly, as if cooling hot tea. Do it 10 times.")
        ),
        week( // 28
            day("The last part begins!", "I may start turning my head down one of these weeks.",
                "Tell me what you want to show me first."),
            day("Shorter walks are fine.", "You are carrying more of me now.",
                "Try two 10 minute walks in place of a long one."),
            day("Slow supper.", "A big, late dinner can burn.",
                "Eat a light dinner, 2 hours before you lie down."),
            day("Learn my dance.", "I have busy times and sleepy times.",
                "Notice when I move most today."),
            day("If I move less, call.", "My usual pattern matters more than any number.",
                "If I move less than usual, call your doctor at once. Don't wait for tomorrow."),
            day("Paa, learn my dance too.", "Ask Maa when I am most awake.",
                "Paa, sit with us at that time today."),
            day("Sleep on your side.", "From now on, it is safest to fall asleep on your side.",
                "Put a pillow between your knees tonight. If you wake on your back, just turn over.")
        ),
        week( // 29
            day("Poke, poke!", "I have less room, so my kicks feel sharper.",
                "Gently press back where I poke you."),
            day("Open your chest.", "It gives your lungs more room.",
                "Sit tall, roll your shoulders back and take 5 breaths."),
            day("Protein again, please.", "I am growing fast now.",
                "Have dal, paneer, egg, fish or chicken in two meals today."),
            day("What makes you laugh?", "I would like to laugh at it too.",
                "Watch or read something funny today."),
            day("Our third visit.", "A visit is planned between 28 and 34 weeks.",
                "Check that it is booked."),
            day("Paa, build my corner.", "A small, clean place is enough.",
                "Paa, choose where I will sleep, together with Maa."),
            day("Nap with me.", "I sleep a lot, and you may too.",
                "Take a short nap on your side today.")
        ),
        week( // 30
            day("I can keep warm!", "My body is learning to control its own heat.",
                "Wrap yourself in a soft shawl and feel cosy with me."),
            day("Cat stretch.", "It can ease a tired back.",
                "On hands and knees, round your back and then flatten it. Do 5 rounds."),
            day("Small and warm.", "My feet may be near your tummy, so big meals feel heavy.",
                "Eat a little every 2 to 3 hours."),
            day("Which name do you like?", "Say them aloud. I am listening.",
                "Make a list of three names you love."),
            day("Where will I be born?", "It helps to decide early.",
                "Choose the hospital and ask how to register."),
            day("Paa, time the trip.", "How long does it take to reach the hospital?",
                "Paa, travel the route once and note the time."),
            day("Worries can be spoken.", "It is normal to feel nervous.",
                "Tell one worry to someone you trust.")
        ),
        week( // 31
            day("I sleep and wake now.", "My sleeping times are getting clearer.",
                "Notice when I am quiet, and rest then too."),
            day("Loosen your neck.", "A bigger belly can make you slouch.",
                "Turn your head slowly to each side, 3 times."),
            day("A handful of dates?", "They are sweet and full of fibre.",
                "Have two dates in place of a sweet, unless your doctor limits sugar."),
            day("Tell me about my family.", "How many people are waiting for me?",
                "Name them all for me, one by one."),
            day("How will we go?", "A vehicle at 2 in the morning needs a plan.",
                "Save the number of a driver and of the ambulance."),
            day("Paa, keep it full.", "Charge the phone, fill the tank.",
                "Paa, check that there is always a way to travel."),
            day("Low lights, low voices.", "I can hear some of our home now.",
                "Have one quiet, screen-free hour this evening.")
        ),
        week( // 32
            day("My bones are formed.", "They are still soft, and I am storing iron and calcium.",
                "Give me a gentle rub from top to bottom."),
            day("Seated twist, very soft.", "Turn only from the head to the waist, and never squeeze me.",
                "Sit cross-legged and look over each shoulder, 3 times."),
            day("Milk at bedtime?", "It is calming, and has calcium.",
                "Have a warm cup of milk before you brush your teeth."),
            day("Play me a mantra.", "A calm sound at the same time each day becomes our habit.",
                "Play one mantra softly. Keep headphones off your belly."),
            day("Someone who can give blood.", "It is rarely needed, but good to plan.",
                "Ask your doctor about blood donors, and know your blood group."),
            day("Paa, what is your blood group?", "Ask a few relatives too.",
                "Paa, write down who can give blood if needed."),
            day("Hands on your ribs.", "Feel them open as you breathe.",
                "Take 8 slow breaths into your sides.")
        ),
        week( // 33
            day("My head is still soft.", "That helps me fit through when I am born.",
                "Stroke your belly and tell me you are ready to wait."),
            day("Easy squats?", "Only if your doctor is happy with it.",
                "Hold a steady chair and lower yourself a little, 5 times."),
            day("Water all day.", "Sipping is easier than a big glass now.",
                "Finish one bottle before lunch."),
            day("What did you wish for?", "When you were a child, I mean.",
                "Tell me your childhood dream."),
            day("Who will be with you?", "A person you trust makes birth easier.",
                "Choose your birth companion, and ask if the hospital allows it."),
            day("Paa, practise with us.", "Slow breathing works better together.",
                "Paa, breathe slowly with Maa for 3 minutes."),
            day("Let go of one thing.", "Not everything must be done before I come.",
                "Cross one thing off your list today.")
        ),
        week( // 34
            day("My white coat is thicker.", "It keeps my skin soft in the water.",
                "Moisturise your belly and hum to me."),
            day("Rock with me.", "Gentle hip circles can feel lovely.",
                "Stand and circle your hips slowly, 10 times each way."),
            day("Keep your tablets going.", "I am saving iron for after I am born.",
                "Take today's iron and calcium, at different times."),
            day("Tell me about our home.", "What will I see first?",
                "Describe the room where I will sleep."),
            day("Which way am I facing?", "The doctor can feel my position.",
                "Ask about my position and growth at your next visit."),
            day("Paa, pack with us.", "Clothes for Maa, clothes for me, and all the papers.",
                "Paa, bring out the hospital bag tonight."),
            day("So-ham.", "Think \"so\" as you breathe in, and \"ham\" as you breathe out.",
                "Sit with this soft sound for 5 minutes.")
        ),
        week( // 35
            day("My brain is still growing.", "There is a lot to learn before we meet.",
                "Teach me one word in your mother tongue today."),
            day("Only what feels good.", "Some days, a little is enough.",
                "Walk around the house for 5 minutes, two or three times."),
            day("Easy food.", "You may get full quickly.",
                "Make a soft, simple meal such as khichdi or idli."),
            day("Your voice is special.", "I have been hearing it for weeks now.",
                "Tell me about the day you and Paa met."),
            day("Let's go over it again.", "Bad headache, blurry vision, bleeding, leaking water or less movement: call at once.",
                "Open \"When to call the doctor\" and read it with Paa."),
            day("Paa, you read it too.", "You may be the one who has to call.",
                "Paa, learn the warning signs by heart."),
            day("A rest for your back.", "Pillows are your friends now.",
                "Lie on your side with a pillow behind your back.")
        ),
        week( // 36
            day("I have hair on my head!", "My soft body fuzz is falling away.",
                "Oil and comb your own hair slowly today."),
            day("Butterfly sit.", "Soles of the feet together, back against a wall.",
                "Sit this way for 1 or 2 minutes. No bouncing."),
            day("Eat for energy.", "My birth day will need strength.",
                "Include rice or roti, dal and vegetables in one good meal."),
            day("Are you ready to see me?", "I am trying to imagine your face.",
                "Look in the mirror and give me your best smile."),
            day("Our last few visits.", "You may be seen more often from now on.",
                "Ask how often you should come until I am born."),
            day("Paa, stay near.", "I could choose any day soon.",
                "Paa, tell your workplace that I am coming."),
            day("Relax your jaw.", "When your face is soft, your body softens too.",
                "Loosen your jaw, shoulders and hands, one by one.")
        ),
        week( // 37
            day("I may be moving lower.", "Then you can breathe a little easier.",
                "Take a deep breath, and thank your body."),
            day("Slow steps.", "I am heavy now, I know!",
                "Walk slowly for 10 minutes with someone beside you."),
            day("A cool drink.", "Buttermilk or coconut water makes a nice change.",
                "Have one in place of a sugary drink."),
            day("Our quiet talk.", "Soon we will do this face to face.",
                "Tell me what you will say when you first see me."),
            day("What do pains feel like?", "Labour pains come regularly and get stronger. Water may leak too.",
                "Ask your doctor when exactly to leave for the hospital."),
            day("Paa, check the bag.", "Is the Mother and Child card inside?",
                "Paa, put the reports and ID papers in the bag."),
            day("Breathe like a wave.", "It rises, and then it always passes.",
                "Practise 5 slow breaths, imagining a wave each time.")
        ),
        week( // 38
            day("Look at my nails!", "They now reach past my fingertips.",
                "Trim your own nails, so you are ready to hold me."),
            day("Sit well.", "Leaning back in a sofa all day can hurt your back.",
                "Sit upright on a firm chair for some of the day."),
            day("Simple food today.", "Nothing too oily or spicy, if it troubles you.",
                "Eat small, fresh meals through the day."),
            day("What will you sing first?", "I will know our song when I hear it.",
                "Sing our song tonight, all the way through."),
            day("My first food is your milk.", "It is all I need for six months.",
                "Ask who at the hospital can help you with breastfeeding."),
            day("Paa, guard her rest.", "Many people will want to visit.",
                "Paa, keep today calm and quiet for Maa."),
            day("You are ready.", "Not perfect. Ready. That is all I need.",
                "Say it aloud: \"We can do this, together.\"")
        ),
        week( // 39
            day("I am fully ready!", "Now I am just waiting for the right day.",
                "Put both hands on me and say \"Come when you are ready.\""),
            day("Move as you wish.", "Your body knows what it needs.",
                "Walk, sway or rest. Choose what feels right."),
            day("Keep something light ready.", "You may not want to cook this week.",
                "Keep easy snacks and water within reach."),
            day("Do you wonder about me?", "I wonder about you too!",
                "Guess the day I will come, and write it down."),
            day("I still move every day.", "I should not slow down before birth.",
                "If I move less than usual, call your doctor straight away."),
            day("Paa, is the phone charged?", "Mine doesn't work in here.",
                "Paa, keep it on and near you, day and night."),
            day("Sleep when you can.", "The nights ahead will be busy with me.",
                "Rest on your side whenever you feel tired today.")
        ),
        week( // 40
            day("Any day now, Maa!", "Very few babies come on their exact date, so don't worry.",
                "Take a last photo with me in your belly."),
            day("A gentle walk.", "Only if you feel like it, and not alone.",
                "Walk slowly for a few minutes with someone."),
            day("Eat and sip.", "You need your strength.",
                "Have a light meal, and keep water beside you."),
            day("I can't wait to hold your finger.", "My grip is strong already.",
                "Tell me again how much you are waiting for me."),
            day("Stay close to your doctor.", "If my date has passed, they will want to check on us.",
                "Ask when your next check should be."),
            day("Paa, hold her hand.", "That helps more than any words.",
                "Paa, tell Maa how proud you are of her."),
            day("One breath at a time.", "That is how we got here, and how we will meet.",
                "Take 5 slow breaths with your hand on your belly.")
        )
    ).flatten()
}
