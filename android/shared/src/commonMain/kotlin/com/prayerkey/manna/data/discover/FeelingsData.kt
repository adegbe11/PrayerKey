package com.prayerkey.manna.data.discover

/**
 * How do you feel? Each feeling has a few KJV places (the words are read from
 * the Bible at runtime) and a short prayer in plain words.
 */
data class Feeling(
    val id: String,
    val name: String,
    /** True for the good days, false for the hard ones. */
    val good: Boolean,
    /** A soft tint for the tile, as 0xAARRGGBB. */
    val tint: Long,
    val verses: List<HeartVerse>,
    val prayer: String,
)

object Feelings {
    private const val Blue = 0xFFDCE6F5
    private const val Lilac = 0xFFE6DFF3
    private const val Sand = 0xFFF1E6D2
    private const val Rose = 0xFFF3DEDF
    private const val Mint = 0xFFDCEEE4
    private const val Sun = 0xFFF6EBC8

    val all: List<Feeling> = listOf(
        // hard days
        Feeling(
            "anxious", "Anxious", false, Blue,
            listOf(v("Philippians", 4, 6), v("Philippians", 4, 7), v("1 Peter", 5, 7), v("Matthew", 6, 34), v("Isaiah", 26, 3)),
            "Lord, my mind will not slow down. I keep thinking about what could go wrong. " +
                "I give you each worry now, one by one. You care for me, so I do not have to carry this alone. " +
                "Guard my heart and my thoughts with your peace, and help me live just this day. Amen.",
        ),
        Feeling(
            "afraid", "Afraid", false, Lilac,
            listOf(v("Isaiah", 41, 10), v("Psalms", 56, 3), v("2 Timothy", 1, 7), v("Psalms", 27, 1), v("Joshua", 1, 9)),
            "Father, I am scared. You know what I am facing better than I do. " +
                "Be near me right now. Hold my hand and steady me. " +
                "When I am afraid, I will trust in you. You are bigger than this, and you are with me wherever I go. Amen.",
        ),
        Feeling(
            "lonely", "Lonely", false, Blue,
            listOf(v("Deuteronomy", 31, 6), v("Hebrews", 13, 5), v("Psalms", 68, 6), v("Psalms", 25, 16), v("Matthew", 28, 20)),
            "Jesus, I feel alone today. Thank you that you never leave me. " +
                "Fill the empty places in my heart with your love. " +
                "Please bring good people into my life, and show me someone I can be a friend to as well. Amen.",
        ),
        Feeling(
            "grieving", "Grieving", false, Lilac,
            listOf(v("Psalms", 34, 18), v("Matthew", 5, 4), v("John", 11, 25), v("1 Thessalonians", 4, 13), v("Revelation", 21, 4)),
            "Lord, it hurts. I miss them, and some days I do not know how to keep going. " +
                "You are close to the brokenhearted, so come close to me. " +
                "Comfort me in the quiet moments and the hard ones. Thank you that death is not the end, and that one day you will wipe away every tear. Amen.",
        ),
        Feeling(
            "angry", "Angry", false, Rose,
            listOf(v("James", 1, 19), v("James", 1, 20), v("Ephesians", 4, 26), v("Proverbs", 15, 1), v("Psalms", 37, 8)),
            "God, I am angry, and I bring it to you honestly. " +
                "Help me not to say or do something I will regret. Slow me down. " +
                "Show me what is right here, give me a soft answer when I want to shout, and help me let it go before the sun goes down. Amen.",
        ),
        Feeling(
            "tired", "Tired", false, Sand,
            listOf(v("Matthew", 11, 28), v("Isaiah", 40, 29), v("Isaiah", 40, 31), v("Psalms", 23, 2), v("Galatians", 6, 9)),
            "Jesus, I am worn out. My body is tired and so is my heart. " +
                "You said to come to you for rest, so here I am. " +
                "Give strength where I have none left. Help me rest well, and help me not give up on doing good. Amen.",
        ),
        Feeling(
            "ashamed", "Ashamed", false, Rose,
            listOf(v("Romans", 8, 1), v("1 John", 1, 9), v("Psalms", 34, 5), v("Isaiah", 54, 4), v("Hebrews", 4, 16)),
            "Father, I feel ashamed of what I have done and who I have been. " +
                "I bring it into your light instead of hiding it. Thank you that in Christ there is no condemnation for me. " +
                "Wash me clean. Help me lift my head again, because you have not turned me away. Amen.",
        ),
        Feeling(
            "tempted", "Tempted", false, Rose,
            listOf(v("1 Corinthians", 10, 13), v("James", 4, 7), v("Hebrews", 2, 18), v("Hebrews", 4, 15), v("Luke", 22, 40)),
            "Lord, I am being pulled toward something I know is wrong. " +
                "You were tempted too, so you understand. Give me strength to say no right now. " +
                "Show me the way out you have promised, and help me take it. I choose you. Amen.",
        ),
        Feeling(
            "sick", "Sick", false, Mint,
            listOf(v("Jeremiah", 17, 14), v("Psalms", 103, 2, 3), v("James", 5, 14, 15), v("Isaiah", 53, 5), v("Psalms", 41, 3)),
            "Lord, I am not well. I ask you to heal my body. " +
                "Bless the doctors, the medicine and the people caring for me. " +
                "When I feel weak, be my strength. Give me rest, ease the pain, and help me trust you while I wait to get better. Amen.",
        ),
        Feeling(
            "waiting", "Waiting", false, Sand,
            listOf(v("Psalms", 27, 14), v("Isaiah", 40, 31), v("Lamentations", 3, 25, 26), v("Psalms", 130, 5), v("Habakkuk", 2, 3)),
            "Father, I have been waiting a long time, and it is hard. " +
                "Help me trust your timing more than my own. " +
                "Keep my heart from giving up. While I wait, help me grow, and help me keep hoping in you. Amen.",
        ),
        Feeling(
            "confused", "Confused", false, Blue,
            listOf(v("Proverbs", 3, 5, 6), v("James", 1, 5), v("Psalms", 119, 105), v("1 Corinthians", 14, 33), v("Isaiah", 30, 21)),
            "God, I do not know what to think or what to do. Things feel mixed up. " +
                "You promised wisdom to anyone who asks, so I am asking. " +
                "Clear my mind. Show me the next step, even if I cannot see the whole road. Amen.",
        ),
        Feeling(
            "rejected", "Rejected", false, Lilac,
            listOf(v("John", 6, 37), v("Psalms", 27, 10), v("Isaiah", 53, 3), v("1 Peter", 2, 4), v("Ephesians", 1, 6)),
            "Jesus, I was pushed aside, and it hurts. You know what that is like, because people rejected you too. " +
                "Thank you that you will never turn me away. " +
                "Heal this wound, and help me remember that I am accepted and loved by you. Amen.",
        ),
        Feeling(
            "overwhelmed", "Overwhelmed", false, Blue,
            listOf(v("Psalms", 61, 2), v("Psalms", 46, 1), v("Psalms", 55, 22), v("2 Corinthians", 4, 8, 9), v("Isaiah", 43, 2)),
            "Lord, it is all too much. I cannot hold it all together. " +
                "Lead me to the rock that is higher than I. " +
                "Show me the one thing to do next and help me leave the rest with you. You will not let me be swept away. Amen.",
        ),
        Feeling(
            "discouraged", "Discouraged", false, Sand,
            listOf(v("Psalms", 42, 11), v("Joshua", 1, 9), v("Galatians", 6, 9), v("2 Corinthians", 4, 16), v("Philippians", 1, 6)),
            "Father, I feel like giving up. Nothing seems to be working. " +
                "Lift my head and put hope back in my heart. " +
                "Remind me that you are not finished with me, and give me courage to keep going one more day. Amen.",
        ),
        Feeling(
            "money", "Worried about money", false, Sand,
            listOf(v("Philippians", 4, 19), v("Matthew", 6, 31, 33), v("Hebrews", 13, 5), v("Psalms", 37, 25), v("Luke", 12, 24)),
            "Lord, I am worried about money and the bills in front of me. " +
                "You know what I need. Please provide for me and my home. " +
                "Give me wisdom with what I have, open the right doors, and help me trust you instead of fear. Amen.",
        ),
        Feeling(
            "family", "Worried about family", false, Mint,
            listOf(v("Joshua", 24, 15), v("Acts", 16, 31), v("Isaiah", 54, 13), v("Psalms", 127, 1), v("Psalms", 103, 17)),
            "Father, I am worried about my family. You love them even more than I do. " +
                "Watch over each one. Bring peace into our home, heal what is broken between us, and draw every one of us closer to you. Amen.",
        ),
        Feeling(
            "sleep", "Cannot sleep", false, Lilac,
            listOf(v("Psalms", 4, 8), v("Psalms", 127, 2), v("Proverbs", 3, 24), v("Psalms", 121, 3, 4), v("Psalms", 3, 5)),
            "Lord, I cannot sleep. My mind is still running. " +
                "I give you today and I give you tomorrow. You never sleep, so I can. " +
                "Quiet my thoughts, relax my body, and let me lie down in peace. Amen.",
        ),
        Feeling(
            "forgiveness", "Needing forgiveness", false, Rose,
            listOf(v("1 John", 1, 9), v("Psalms", 51, 1, 2), v("Psalms", 51, 10), v("Psalms", 103, 12), v("Isaiah", 1, 18)),
            "God, I have sinned, and I am sorry. I do not want to make excuses. " +
                "Please forgive me and make me clean. " +
                "Give me a new heart, help me make things right where I can, and help me walk with you again. Amen.",
        ),
        Feeling(
            "guidance", "Needing guidance", false, Blue,
            listOf(v("Psalms", 32, 8), v("Proverbs", 3, 5, 6), v("Isaiah", 30, 21), v("James", 1, 5), v("Psalms", 25, 4, 5)),
            "Lord, I have a choice to make and I do not want to get it wrong. " +
                "Show me your way. Close the doors that are not from you and open the ones that are. " +
                "Give me peace about the right path, and courage to take it. Amen.",
        ),
        Feeling(
            "hurt", "Hurt by someone", false, Rose,
            listOf(v("Psalms", 147, 3), v("Ephesians", 4, 32), v("Colossians", 3, 13), v("Matthew", 6, 14), v("Romans", 12, 19)),
            "Father, someone hurt me, and it still stings. You saw it all. " +
                "Heal my heart. I do not want bitterness to grow in me. " +
                "Help me forgive, even slowly, the way you have forgiven me. I leave the rest in your hands. Amen.",
        ),
        Feeling(
            "doubting", "Doubting", false, Lilac,
            listOf(v("Mark", 9, 24), v("Matthew", 14, 31), v("Hebrews", 11, 1), v("John", 20, 29), v("Romans", 10, 17)),
            "Lord, I believe, but I have questions and doubts too. " +
                "Thank you that you are not afraid of my questions. " +
                "Meet me in your word. Help my unbelief, and make my faith strong again. Amen.",
        ),
        Feeling(
            "far", "Far from God", false, Sand,
            listOf(v("James", 4, 8), v("Jeremiah", 29, 13), v("Luke", 15, 20), v("Psalms", 139, 7, 8), v("Revelation", 3, 20)),
            "God, I feel far from you. I have drifted, and I miss you. " +
                "Thank you that you run to meet those who come home. " +
                "I am turning back to you now. Draw near to me as I draw near to you. Amen.",
        ),

        // good days
        Feeling(
            "joyful", "Joyful", true, Sun,
            listOf(v("Psalms", 118, 24), v("Philippians", 4, 4), v("Psalms", 16, 11), v("Nehemiah", 8, 10), v("John", 15, 11)),
            "Lord, my heart is happy today, and I want to share it with you. " +
                "Thank you for this joy. Every good thing comes from you. " +
                "Help me spread it to the people around me today. Amen.",
        ),
        Feeling(
            "thankful", "Thankful", true, Sun,
            listOf(v("Psalms", 100, 4), v("1 Thessalonians", 5, 18), v("Psalms", 107, 1), v("James", 1, 17), v("Psalms", 103, 2)),
            "Father, thank you. Thank you for life, for breath, for the people I love and the food on my table. " +
                "Thank you for Jesus. Help me never forget all you have done for me. Amen.",
        ),
        Feeling(
            "hopeful", "Hopeful", true, Mint,
            listOf(v("Romans", 15, 13), v("Jeremiah", 29, 11), v("Lamentations", 3, 22, 23), v("Romans", 5, 5), v("Hebrews", 6, 19)),
            "Lord, I feel hope rising in me. Thank you. " +
                "Your mercies are new every morning, and your plans for me are good. " +
                "Fill me with hope and peace, and let that hope hold steady when things change. Amen.",
        ),
        Feeling(
            "love", "In love", true, Rose,
            listOf(v("1 Corinthians", 13, 4, 7), v("1 John", 4, 7), v("Song of Solomon", 8, 7), v("Ecclesiastes", 4, 9, 10), v("Colossians", 3, 14)),
            "God, thank you for this love in my heart. You are love, and every true love comes from you. " +
                "Keep it patient and kind. Help us honour you together, and guide our steps. Amen.",
        ),
        Feeling(
            "peaceful", "Peaceful", true, Mint,
            listOf(v("John", 14, 27), v("Isaiah", 26, 3), v("Philippians", 4, 7), v("Colossians", 3, 15), v("Numbers", 6, 24, 26)),
            "Lord, my heart is quiet today. Thank you for this peace. " +
                "Let it stay with me through the day, and let me be someone who brings peace to others. Amen.",
        ),
        Feeling(
            "loved", "Loved", true, Rose,
            listOf(v("Jeremiah", 31, 3), v("John", 3, 16), v("Romans", 8, 38, 39), v("1 John", 3, 1), v("Zephaniah", 3, 17)),
            "Father, I know today that I am loved by you. Nothing can take that away. " +
                "Thank you for loving me before I ever loved you. Help me love others the same way. Amen.",
        ),
        Feeling(
            "blessed", "Blessed", true, Sun,
            listOf(v("Ephesians", 1, 3), v("Psalms", 103, 1, 2), v("Psalms", 23, 5, 6), v("Numbers", 6, 24, 26), v("James", 1, 17)),
            "Lord, my cup is full. You have been so good to me. " +
                "Thank you for every blessing, the big ones and the small ones. " +
                "Help me hold them with open hands and share with those who have less. Amen.",
        ),
        Feeling(
            "new", "Starting something new", true, Blue,
            listOf(v("Isaiah", 43, 19), v("2 Corinthians", 5, 17), v("Proverbs", 16, 3), v("Psalms", 37, 5), v("Joshua", 1, 9)),
            "God, I am beginning something new. I am excited and a little nervous. " +
                "I give this to you from the start. Go before me, bless the work of my hands, and keep me close to you all the way. Amen.",
        ),
    )

    val hard: List<Feeling> get() = all.filterNot { it.good }
    val goodDays: List<Feeling> get() = all.filter { it.good }

    fun byId(id: String): Feeling? = all.firstOrNull { it.id == id }
}
