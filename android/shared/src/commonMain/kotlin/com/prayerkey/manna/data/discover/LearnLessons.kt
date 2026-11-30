package com.prayerkey.manna.data.discover

import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.platform.keyValues

data class LearnSection(val heading: String, val body: String, val verses: List<LearnRef>)

data class LearnLesson(val id: String, val title: String, val sections: List<LearnSection>)

object LearnLessons {

    private fun s(heading: String, body: String, vararg verses: LearnRef) = LearnSection(heading, body, verses.toList())

    val all: List<LearnLesson> = listOf(
        LearnLesson(
            "pray", "How to pray",
            listOf(
                s(
                    "Just talk to your Father",
                    "Prayer is talking with God. You do not need special words. Find a quiet place, start where you are, and speak to Him as a child speaks to a loving father.",
                    r("Matthew", 6, 6), r("Matthew", 6, 9),
                ),
                s(
                    "A is for Adoration",
                    "Start with who God is, not what you need. Praise Him for His love, His power and His faithfulness. It lifts your eyes before you bring your list.",
                    r("Psalms", 145, 3),
                ),
                s(
                    "C is for Confession",
                    "Tell God honestly where you went wrong. You are not telling Him anything new. He is ready to forgive and to make you clean.",
                    r("1 John", 1, 9),
                ),
                s(
                    "T is for Thanksgiving",
                    "Thank Him for what He has done: today, this week, this year. Name small things as well as big ones.",
                    r("1 Thessalonians", 5, 18),
                ),
                s(
                    "S is for Supplication",
                    "Now ask. Bring your needs and the needs of the people you love. Nothing is too small or too big to bring to Him.",
                    r("Philippians", 4, 6), r("Matthew", 7, 7),
                ),
                s(
                    "Keep going",
                    "Some prayers are answered quickly and some take years. Keep praying. A few honest minutes every day is better than one long prayer once a month.",
                    r("Luke", 18, 1),
                ),
            ),
        ),
        LearnLesson(
            "read", "How to read the Bible",
            listOf(
                s(
                    "Start small",
                    "You do not have to read a lot. One chapter a day, read slowly, will change you more than ten chapters rushed.",
                    r("Psalms", 119, 105),
                ),
                s(
                    "Pray before you read",
                    "Ask God to help you understand and to speak to you through what you read.",
                    r("Psalms", 119, 18),
                ),
                s(
                    "Begin with a Gospel",
                    "If you are new, start with Mark or John. They tell the story of Jesus, and everything else in the Bible makes more sense once you know Him.",
                    r("John", 20, 31),
                ),
                s(
                    "Ask three questions",
                    "What does it say? What does it mean? What will I do about it today? The last question is the one that matters most.",
                    r("James", 1, 22),
                ),
                s(
                    "Keep it with you",
                    "Pick one verse from your reading and carry it through the day. Read it again at lunch and before bed.",
                    r("Psalms", 119, 11), r("Joshua", 1, 8),
                ),
            ),
        ),
        LearnLesson(
            "fast", "How to fast",
            listOf(
                s(
                    "What fasting is",
                    "Fasting is going without food, or something else, for a set time so you can give that time and hunger to God. Jesus expected His followers to fast.",
                    r("Matthew", 6, 16),
                ),
                s(
                    "Keep it between you and God",
                    "You do not need to tell everyone. Wash your face, carry on with your day, and let it be a quiet gift to your Father.",
                    r("Matthew", 6, 17, 18),
                ),
                s(
                    "Fast for a reason",
                    "Know why you are fasting: for guidance, for a need, for someone you love, or simply to draw near. When the hunger comes, turn it into prayer.",
                    r("Ezra", 8, 23), r("Joel", 2, 12),
                ),
                s(
                    "Start small and be safe",
                    "Begin by missing one meal and praying in that time. Drink water. If you are pregnant, unwell, diabetic, or take medicine, talk to a doctor first, or fast from something other than food.",
                    r("Matthew", 4, 4),
                ),
                s(
                    "What God cares about most",
                    "A fast is not a way to earn anything. God cares that our hearts turn to Him and our hands turn to people in need.",
                    r("Isaiah", 58, 6, 7),
                ),
            ),
        ),
        LearnLesson(
            "hear", "How to hear God through Scripture",
            listOf(
                s(
                    "God speaks through His word",
                    "The Bible is not just an old book. It is the main way God speaks to us today, and it is alive.",
                    r("2 Timothy", 3, 16), r("Hebrews", 4, 12),
                ),
                s(
                    "Slow down and listen",
                    "Put your phone down, take a breath, and tell God you are listening.",
                    r("1 Samuel", 3, 10), r("Psalms", 46, 10),
                ),
                s(
                    "Read it twice",
                    "Read a short passage slowly, then read it again. Notice the word or line that stays with you. Ask God what He is saying to you through it.",
                    r("John", 10, 27),
                ),
                s(
                    "Check it with the whole Bible",
                    "God never contradicts Himself. If what you think you heard goes against the rest of Scripture, it is not from Him. Talk it over with a mature Christian you trust.",
                    r("Acts", 17, 11), r("1 John", 4, 1),
                ),
                s(
                    "Do what it says",
                    "Hearing God is not just for knowing more. It is for living it. Take one small step today.",
                    r("Luke", 11, 28),
                ),
            ),
        ),
        LearnLesson(
            "grace", "What is grace",
            listOf(
                s(
                    "A gift we did not earn",
                    "Grace is God's kindness to people who do not deserve it. You cannot earn it, buy it, or work for it. You can only receive it.",
                    r("Ephesians", 2, 8, 9),
                ),
                s(
                    "We all need it",
                    "No one is good enough on their own. That is not bad news, because it means everyone is in the same place before God and everyone can be forgiven.",
                    r("Romans", 3, 23, 24),
                ),
                s(
                    "It came through Jesus",
                    "Grace is not just an idea. Grace and truth came to us through Jesus, who gave His life for us.",
                    r("John", 1, 17),
                ),
                s(
                    "Enough for your weak days",
                    "When you feel you have nothing left, His grace is still enough. His strength shows best when we are weak.",
                    r("2 Corinthians", 12, 9),
                ),
                s(
                    "It changes how we live",
                    "Grace does not mean sin no longer matters. Being loved this much teaches us to say no to what is wrong and to live well.",
                    r("Titus", 2, 11, 12),
                ),
                s(
                    "Come boldly",
                    "Because of grace, you never need to be afraid to come to God. Come as you are, any time.",
                    r("Hebrews", 4, 16),
                ),
            ),
        ),
        LearnLesson(
            "spirit", "What is the Holy Spirit",
            listOf(
                s(
                    "God with us",
                    "The Holy Spirit is God, not a force or a feeling. Jesus promised Him to His friends as a Comforter who would never leave.",
                    r("John", 14, 16, 17),
                ),
                s(
                    "He came at Pentecost",
                    "After Jesus went back to heaven, the Holy Spirit came on the believers, just as Jesus had said, and the church was born.",
                    r("Acts", 2, 4),
                ),
                s(
                    "He teaches us",
                    "He helps us understand what Jesus said and brings it back to our minds when we need it.",
                    r("John", 14, 26),
                ),
                s(
                    "He helps us pray",
                    "When you do not know what to say, the Spirit prays with you and for you.",
                    r("Romans", 8, 26),
                ),
                s(
                    "He grows good fruit",
                    "Over time He makes us more loving, patient and kind. It is slow, like fruit on a tree, but it is real.",
                    r("Galatians", 5, 22, 23),
                ),
                s(
                    "He gives us power",
                    "He gives ordinary people courage to live for Jesus and to tell others about Him.",
                    r("Acts", 1, 8),
                ),
            ),
        ),
        LearnLesson(
            "forgive", "How to forgive",
            listOf(
                s(
                    "We forgive because we were forgiven",
                    "God has forgiven us so much. Forgiving others is how we pass that on.",
                    r("Ephesians", 4, 32), r("Colossians", 3, 13),
                ),
                s(
                    "It is a choice, not a feeling",
                    "You may not feel like forgiving. Choose it anyway, and choose it again when the hurt comes back. Jesus said to keep forgiving.",
                    r("Matthew", 18, 21, 22),
                ),
                s(
                    "Tell God the truth about the hurt",
                    "Forgiving does not mean pretending it did not hurt. Pour out your heart to God first. He can take it.",
                    r("Psalms", 62, 8),
                ),
                s(
                    "Pray for them",
                    "It is hard to stay bitter against someone you are praying for. Start with one honest sentence.",
                    r("Matthew", 5, 44),
                ),
                s(
                    "Forgiving is not the same as trusting",
                    "You can forgive someone and still keep yourself safe. Forgiveness lets go of revenge. Trust is rebuilt slowly, if at all.",
                    r("Romans", 12, 18),
                ),
                s(
                    "Leave justice to God",
                    "You do not have to settle the score. God sees everything and He will do what is right.",
                    r("Romans", 12, 19),
                ),
            ),
        ),
        LearnLesson(
            "share", "How to share your faith",
            listOf(
                s(
                    "Your story matters",
                    "You do not need to be a preacher. Start by telling people what God has done for you.",
                    r("Mark", 5, 19),
                ),
                s(
                    "Be ready and be gentle",
                    "When someone asks why you have hope, answer kindly and with respect. Listen more than you talk.",
                    r("1 Peter", 3, 15),
                ),
                s(
                    "Keep the message simple",
                    "Christ died for our sins, was buried, and rose again. God loves the world and gave His Son so that whoever believes in Him will live.",
                    r("1 Corinthians", 15, 3, 4), r("John", 3, 16),
                ),
                s(
                    "Live it first",
                    "People notice how we treat them long before they listen to what we say.",
                    r("Matthew", 5, 16),
                ),
                s(
                    "Pray for people by name",
                    "Make a short list of people you love who do not know Jesus, and pray for them every day.",
                    r("Romans", 10, 1),
                ),
                s(
                    "Leave the results to God",
                    "Your part is to plant and water. Only God makes things grow, so you can share without pressure.",
                    r("1 Corinthians", 3, 6),
                ),
            ),
        ),
    )

    private const val STORE = "discover_learn"

    fun finished(context: PlatformContext): Set<String> =
        context.keyValues(STORE).getStringSet("done", emptySet()).orEmpty()

    fun setFinished(context: PlatformContext, id: String, done: Boolean) {
        val now = finished(context).toMutableSet()
        if (done) now += id else now -= id
        context.keyValues(STORE).edit().putStringSet("done", now).apply()
    }
}
