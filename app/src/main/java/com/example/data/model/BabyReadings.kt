package com.example.data.model

/** What the lines are about. They take turns in this order, so two days in a row are never alike. */
enum class ReadingKind { AFFIRMATION, PROMISE, PARTNER, BLESSING, STORY }

data class BabyReading(
    val kind: ReadingKind,
    /** Read aloud. "Maa" and "Paa" stand for the names the family uses. */
    val lines: List<String>,
    /** For stories: what to add in the parent's own words. Not read aloud. */
    val thenSay: String?
)

/** Short lines for a parent to read to baby, with a separate set for each parent. */
object BabyReadings {
    private const val DAYS_AFTER_DUE_DATE = 13L

    /** A skip goes far ahead, so the lines it brings are not the ones for tomorrow. */
    private const val SKIP_STEP = 17L

    /** They end two weeks after the due date, when the baby has surely been born. */
    fun lastEpochDay(dueDateEpochDay: Long): Long = dueDateEpochDay + DAYS_AFTER_DUE_DATE

    /** Null once [lastEpochDay] has passed. [skips] is how many times today's lines were changed. */
    fun forDay(role: ParentRole, dueDateEpochDay: Long, todayEpochDay: Long, skips: Int = 0): BabyReading? {
        if (todayEpochDay > lastEpochDay(dueDateEpochDay)) return null
        val all = allFor(role)
        return all[(todayEpochDay + skips * SKIP_STEP).mod(all.size)]
    }

    internal fun allFor(role: ParentRole): List<BabyReading> = if (role == ParentRole.MOTHER) forMother else forFather

    private class Lines(val lines: List<String>, val thenSay: String?)

    private fun reading(vararg lines: String, thenSay: String? = null) = Lines(lines.toList(), thenSay)

    private fun readings(vararg all: Lines): List<BabyReading> = all.mapIndexed { i, it ->
        BabyReading(ReadingKind.entries[i % ReadingKind.entries.size], it.lines, it.thenSay)
    }

    private val forFather = readings(
        reading(
            "You are loved.",
            "You are safe.",
            "We are ready for you."
        ),
        reading(
            "I promise to listen to you, even when you are small.",
            "Your questions will never be too many.",
            "Your feelings will always matter to me."
        ),
        reading(
            "Your Maa is strong, and I am proud of her.",
            "She cares for you all day and all night.",
            "Today I will take good care of her."
        ),
        reading(
            "Sarve bhavantu sukhinah, sarve santu niramayah.",
            "It means: may everyone be happy, may everyone be well.",
            "That is my wish for you too, little one."
        ),
        reading(
            "Let me tell you how I met your Maa.",
            "I still remember that day clearly.",
            "I did not know then that it would lead to you.",
            thenSay = "Now tell the story in your own words."
        ),
        reading(
            "You do not have to be perfect.",
            "You do not have to hurry.",
            "You are already enough for us."
        ),
        reading(
            "I promise to say sorry when I am wrong.",
            "I promise to try again when it is hard.",
            "I am learning to be your Paa, one day at a time."
        ),
        reading(
            "Your Maa has a beautiful laugh.",
            "I hope you get to hear it every day.",
            "I will do my best to keep her smiling."
        ),
        reading(
            "Lokah samastah sukhino bhavantu.",
            "It means: may everyone, everywhere, be happy.",
            "May you be kind to people, animals and trees."
        ),
        reading(
            "When I was small, I had a favourite game.",
            "I would play it until it was dark outside.",
            "One day I will teach it to you.",
            thenSay = "Tell baby which game it was."
        ),
        reading(
            "This home has a place for you.",
            "Our hearts have a place for you too.",
            "It was yours before we even knew you."
        ),
        reading(
            "I promise to make time for you.",
            "Work can wait when you need me.",
            "I want to be there for the small things as well."
        ),
        reading(
            "Thank you to your Maa, for everything she does for you.",
            "Some days are not easy for her.",
            "She keeps going with so much love."
        ),
        reading(
            "Asato ma sad gamaya, tamaso ma jyotir gamaya.",
            "It means: lead me from what is false to what is true, and from darkness to light.",
            "May you always find your way to the light."
        ),
        reading(
            "Let me tell you about the day we knew you were coming.",
            "My heart was so full that I did not know what to say.",
            "I think I am still smiling.",
            thenSay = "Tell baby what you did that day."
        ),
        reading(
            "Good things are waiting for you.",
            "Morning sun, warm rain and sweet mangoes.",
            "I cannot wait to show you all of them."
        ),
        reading(
            "I promise to hold your hand while you learn to walk.",
            "If you fall, I will be close by.",
            "And then we will try again."
        ),
        reading(
            "Your Maa and I are a team.",
            "We help each other, and we laugh together.",
            "Soon you will be in our team too."
        ),
        reading(
            "Vasudhaiva kutumbakam.",
            "It means: the whole world is one family.",
            "May you find friends wherever you go."
        ),
        reading(
            "Let me tell you about my own parents.",
            "They taught me many things without saying a word.",
            "I hope to pass the best of them on to you.",
            thenSay = "Share one thing they taught you."
        ),
        reading(
            "You are never alone.",
            "I am here, and your Maa is here.",
            "A whole family is waiting to love you."
        ),
        reading(
            "I promise to let you be yourself.",
            "You can be quiet or loud, slow or quick.",
            "I will love the person you are."
        ),
        reading(
            "I see how much your Maa does.",
            "She is patient, even when she is tired.",
            "I hope you and I both learn that from her."
        ),
        reading(
            "Satyam vada, dharmam chara.",
            "It means: speak the truth, and do what is right.",
            "It is not always easy, but I will help you."
        ),
        reading(
            "There is a place I want to take you.",
            "I have thought about it many times.",
            "We will go together, and I will carry you when you are tired.",
            thenSay = "Tell baby about the place."
        ),
        reading(
            "Rest well, little one.",
            "There is nothing you need to do.",
            "We are looking after everything."
        ),
        reading(
            "I promise to read to you.",
            "The same story again and again, if you like.",
            "I will even do all the funny voices."
        ),
        reading(
            "Your Maa already loves you so much.",
            "I can see it in her face when she thinks of you.",
            "You are lucky to have her, and so am I."
        ),
        reading(
            "Matru devo bhava, pitru devo bhava.",
            "It means: honour your mother and your father.",
            "And we will honour you, with care and respect."
        ),
        reading(
            "Once, I was very afraid of something.",
            "I did it anyway, one small step at a time.",
            "That is what courage feels like.",
            thenSay = "Tell baby what it was."
        ),
        reading(
            "You bring us so much joy.",
            "Even an ordinary day feels special now.",
            "Thank you for choosing us."
        ),
        reading(
            "I promise to be patient.",
            "You can take your time to learn.",
            "I will not compare you with anyone."
        ),
        reading(
            "When your Maa needs rest, I will be here.",
            "When she needs to talk, I will listen.",
            "That is how we take care of each other."
        ),
        reading(
            "Vakratunda mahakaya, suryakoti samaprabha. Nirvighnam kuru me deva, sarva karyeshu sarvada.",
            "It means: dear Ganesha, bright as countless suns, please clear the way in all that I do.",
            "May your path be clear and bright."
        ),
        reading(
            "Let me tell you about a friend of mine.",
            "We have laughed together for years.",
            "I hope you find a friend like that.",
            thenSay = "Tell baby a funny story about your friend."
        ),
        reading(
            "You are brave and you are gentle.",
            "You can be both at the same time.",
            "I will always believe in you."
        ),
        reading(
            "I promise to keep you safe.",
            "And when you are ready, I will let you explore.",
            "My arms will be here when you come back."
        ),
        reading(
            "Your Maa will sing to you, and I will too.",
            "I may not know all the words.",
            "But I will mean every one of them."
        ),
        reading(
            "Shubham karoti kalyanam, arogyam dhana sampada.",
            "We say this when we light the lamp. It means: may this light bring goodness, health and plenty.",
            "You are the light of our home."
        ),
        reading(
            "I want to tell you what I am thankful for today.",
            "It is a small thing, but it made me smile.",
            "One day I will ask you the same question.",
            thenSay = "Tell baby what it was."
        )
    )

    private val forMother = readings(
        reading(
            "You are loved, my little one.",
            "You are safe with me.",
            "We will take each day together."
        ),
        reading(
            "I promise to hug you often.",
            "On good days and on hard days.",
            "You will never have to ask."
        ),
        reading(
            "Your Paa cannot wait to hold you.",
            "He is learning so many new things for you.",
            "You are going to love him."
        ),
        reading(
            "Sarve bhavantu sukhinah, sarve santu niramayah.",
            "It means: may everyone be happy, may everyone be well.",
            "I say it for you, and for me too."
        ),
        reading(
            "Let me tell you about the day I knew you were there.",
            "Everything looked the same, but nothing was.",
            "I had a lovely secret, and it was you.",
            thenSay = "Now tell the story in your own words."
        ),
        reading(
            "I am doing my best, and that is enough.",
            "You are growing, and I am growing too.",
            "We are learning together."
        ),
        reading(
            "I promise to listen, even to your smallest stories.",
            "I will put my work down and look at you.",
            "You will always be worth my time."
        ),
        reading(
            "Let me tell you what I love about your Paa.",
            "He makes me feel that we can do this.",
            "I hope you have his heart."
        ),
        reading(
            "Lokah samastah sukhino bhavantu.",
            "It means: may everyone, everywhere, be happy.",
            "May your kindness reach far."
        ),
        reading(
            "When I was small, there was a song I loved.",
            "Someone would sing it to me at night.",
            "Now I will sing it to you.",
            thenSay = "Sing a line of it, or just hum."
        ),
        reading(
            "You do not have to be anything but you.",
            "I am not waiting for a perfect baby.",
            "I am waiting for you."
        ),
        reading(
            "I promise to rest when I need to.",
            "Taking care of me is taking care of you.",
            "I will teach you to be gentle with yourself too."
        ),
        reading(
            "Your Paa and I talk about you all the time.",
            "We wonder what will make you laugh.",
            "We plan to find out together."
        ),
        reading(
            "Asato ma sad gamaya, tamaso ma jyotir gamaya.",
            "It means: lead me from what is false to what is true, and from darkness to light.",
            "May there always be a light for you."
        ),
        reading(
            "Let me tell you about your grandmother.",
            "She has a way of making things better.",
            "You will feel at home with her.",
            thenSay = "Share a small memory of her."
        ),
        reading(
            "Breathe with me, little one.",
            "In softly, and out slowly.",
            "All is well in this moment."
        ),
        reading(
            "I promise to let you get messy.",
            "We will play in the mud and jump in the rain.",
            "The clothes can be washed."
        ),
        reading(
            "Some days I lean on your Paa.",
            "That is what a family is for.",
            "One day you can lean on us both."
        ),
        reading(
            "Vasudhaiva kutumbakam.",
            "It means: the whole world is one family.",
            "You already belong here."
        ),
        reading(
            "There is a dish I will make for you one day.",
            "It smells of my childhood.",
            "We will eat it with our hands and smile.",
            thenSay = "Tell baby which dish it is."
        ),
        reading(
            "You have already changed me.",
            "I am softer, and I am stronger.",
            "Thank you for that."
        ),
        reading(
            "I promise to tell you the truth, with love.",
            "You can tell me anything as well.",
            "I will stay close and listen."
        ),
        reading(
            "Your Paa has kind hands.",
            "They will hold you, feed you and rock you to sleep.",
            "You will know them well."
        ),
        reading(
            "Satyam vada, dharmam chara.",
            "It means: speak the truth, and do what is right.",
            "We will learn it together, day by day."
        ),
        reading(
            "Let me tell you about something I am proud of.",
            "It took time, and I nearly gave up.",
            "I am glad that I did not.",
            thenSay = "Tell baby what it was."
        ),
        reading(
            "You are my calm in a busy day.",
            "When I think of you, I slow down.",
            "Let us stay here for one more breath."
        ),
        reading(
            "I promise to celebrate the small things.",
            "A new word, a shared mango, a clear sky.",
            "We will find a reason to smile."
        ),
        reading(
            "Your Paa and I are different in many ways.",
            "That is why we fit so well.",
            "You will have a little of us both, and much of your own."
        ),
        reading(
            "Matru devo bhava, pitru devo bhava.",
            "It means: honour your mother and your father.",
            "We will always treat you with the same respect."
        ),
        reading(
            "I have a favourite time of the day.",
            "The world is quiet, and I can think of you.",
            "Soon we will share it.",
            thenSay = "Tell baby about that time."
        ),
        reading(
            "Whatever today was like, you were part of it.",
            "That made it better.",
            "Tomorrow we begin again."
        ),
        reading(
            "I promise to say yes to one more story.",
            "And one more hug after that.",
            "Bedtime can wait a little."
        ),
        reading(
            "We are not alone, you and I.",
            "Your Paa is here, and so are many people who care.",
            "There is so much love around you."
        ),
        reading(
            "Vakratunda mahakaya, suryakoti samaprabha. Nirvighnam kuru me deva, sarva karyeshu sarvada.",
            "It means: dear Ganesha, bright as countless suns, please clear the way in all that I do.",
            "May everything open gently for you."
        ),
        reading(
            "Let me tell you about my best friend.",
            "She knows all my secrets.",
            "She will spoil you, I am sure.",
            thenSay = "Tell baby about something you did together."
        ),
        reading(
            "I trust myself, and I trust you.",
            "We have come this far together.",
            "We will go on, one step at a time."
        ),
        reading(
            "I promise to look at the moon with you.",
            "We will count the stars until you fall asleep.",
            "Then I will count your breaths."
        ),
        reading(
            "When your Paa tells you a joke, please laugh.",
            "He has been practising.",
            "His smile will be your reward."
        ),
        reading(
            "Shubham karoti kalyanam, arogyam dhana sampada.",
            "We say this when we light the lamp. It means: may this light bring goodness, health and plenty.",
            "You are the light of my days."
        ),
        reading(
            "Today I noticed something beautiful.",
            "I wanted to show it to you.",
            "Until I can, I will tell you about it.",
            thenSay = "Tell baby what you saw."
        )
    )
}
