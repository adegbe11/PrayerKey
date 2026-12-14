package com.prayerkey.manna.data

/** Local pastoral responses. A relative mentioned in a request isn't always the person asking for help. */
object PersonalPrayer {
    private val near = "Psalm 34:18" to "The LORD is nigh unto them that are of a broken heart; and saveth such as be of a contrite spirit."
    private val care = "1 Peter 5:7" to "Casting all your care upon him; for he careth for you."
    private val quiet = "Psalm 62:8" to "Trust in him at all times; ye people, pour out your heart before him: God is a refuge for us. Selah."
    private val wait = "Psalm 56:3" to "What time I am afraid, I will trust in thee."
    private val mercy = "Ephesians 4:32" to "And be ye kind one to another, tenderhearted, forgiving one another, even as God for Christ’s sake hath forgiven you."

    fun compose(raw: String): GeneratedPrayer {
        val request = raw.trim().replace(Regex("""\s+"""), " ")
        val text = request.lowercase().replace('’', '\'')
        fun mentions(pattern: String) = Regex("""\b(?:$pattern)\b""").containsMatchIn(text)
        val night = mentions("sleep|insomnia|awake|night|tonight")
        fun prayer(title: String, verse: Pair<String, String>, opening: String, ask: String, closing: String) =
            GeneratedPrayer("personal-"+nowMillis(), title, "$opening\n\n$ask\n\n$closing\n\nAmen.", "", listOf(verse))

        val loss = mentions("died|passed away|funeral|bereave\\w*|grie(?:f|v\\w*)|mourning|miscarriage|stillborn|lost (?:my|our|her|his|their) (?:mom|mum|dad|mother|father|brother|sister|baby|son|child|daughter|wife|husband|friend|grand\\w+)")
        if (loss) {
            val bereaved = Regex("""(?:^|pray for |for )((?:[Mm]y |[Oo]ur )?[\p{L}'-]+) (?:as (?:she|he|they) |who |is )?(?:griev\w*|mourn\w*|(?:has )?lost (?:her|his|their) )""").find(request)
                ?.groupValues?.get(1)?.takeUnless { it.lowercase() in listOf("i","i'm","we","the","a","for","in","am","my","our") }
            if (bereaved != null) return prayer("Comfort for $bereaved", near,
                "Father, I bring $bereaved before You in this grief.",
                "When a familiar voice is missing and the days feel unfamiliar, be near. Make room for tears, for stories, and for silence.",
                "Show me how to be present, even when I have no words to offer. In Jesus’ name.")
            return prayer("When grief feels heavy", near,
                "Father, I miss the one I love. I bring You the ache I cannot put into words.",
                if (night) "In the quiet of this night, stay with me. When memories keep me awake, let me weep without shame and rest when I can."
                else "Sit with me in the empty moments. Help me hold the memories that bring joy alongside the ones that still hurt.",
                "Give me someone to lean on and strength for just the next hour. In Jesus’ name.")
        }
        if (mentions("forgive myself|forgive (?!me\\b|us\\b)|forgiveness for (?:my|our) (?:brother|sister)|let go of resentment")) {
            return prayer("Finding the strength to forgive", mercy,
                "Lord, You know what happened and how hard it is for me to let go.",
                "Help me name the hurt honestly. Give me the grace to take one step toward forgiveness, even if it takes time.",
                "Give me wisdom to keep the boundaries I need and peace as I heal. In Jesus’ name.")
        }
        if (mentions("angry (?:with|at) (?:you|god)|mad at god|doubt\\w*|where is god|god (?:is silent|has forgotten me)"))
            return prayer("An honest prayer", quiet,
                "God, I have questions. I do not want to hide my anger or pretend I understand.",
                "Hear the words I can say and the ones I am afraid to say. Stay close when faith feels difficult.",
                "Help me speak honestly with someone I trust. Let this small prayer be enough for today.")
        if (mentions("no words|cannot pray|can't pray|don't know (?:how|what) to pray|nothing to say|lost for words"))
            return prayer("When words won’t come", quiet, "God, I am here.", "You know what I cannot say.", "Stay with me in the silence.")
        if (mentions("test results?|results? (?:of|from)|scan results?|biopsy|lab results?|waiting for (?:my |the )?results?") && !mentions("school|exam\\w*|studies|grades?|college"))
            return prayer("While I wait", wait,
                "Lord, You know the news I am waiting for and all the possibilities on my mind.",
                "When my thoughts run ahead, bring me back to this moment. Help me face what I know without guessing at what I do not.",
                "Give me courage to ask questions, someone to stand beside me, and wisdom for the next step. In Jesus’ name.")
        if (mentions("i miss|missing my"))
            return prayer("Missing someone I love", near, "God, I feel the distance today.",
                "Thank You for the memories we share. Hold me in the moments when I wish we could be together.",
                "Help me carry this love into the rest of my day. In Jesus’ name.")
        if (mentions("rent|evict\\w*|laid off|lost my job|unemploy\\w*|bills?|debt\\w*") && !mentions("thank\\w*|grateful"))
            return prayer("Provision for today", care, "Father, I bring You the pressure of making ends meet.",
                if (mentions("rent|evict\\w*")) "You know when the rent is due. Help me find support, have the conversations I fear and take a practical step toward a safe home."
                else "Help me see which need to bring to someone today. Give me the courage to ask for help and the wisdom to recognize a good opportunity.",
                "Open a way toward steady provision. Remind me that my worth is greater than what I earn. In Jesus’ name.")
        return PrayerKeyApi.localPrayer(request, emptyList())
    }

    /** Read and guided modes must speak the same prayer, including its original subject. */
    fun guide(request: String, prayer: GeneratedPrayer): PrayerMachine.Guided {
        val topic = PrayerTopic(prayer.id, prayer.title, "Personal", prayer.prayer, prayer.verses, emptyList())
        val steps = buildList {
            add(PrayerMachine.Step(PrayerMachine.Kind.Still, "Be still", "Take a quiet moment."))
            prayer.verses.firstOrNull()?.let { (ref, text) ->
                if (text.isNotBlank()) add(PrayerMachine.Step(PrayerMachine.Kind.Word, "Scripture", text, ref))
            }
            prayer.prayer.trim().removeSuffix("Amen.").removeSuffix("Amen").split("\n\n")
                .map { it.trim() }.filter { it.isNotEmpty() }.forEach {
                    add(PrayerMachine.Step(PrayerMachine.Kind.Ask, "Pray", it))
                }
            add(PrayerMachine.Step(PrayerMachine.Kind.Listen, "Rest", "Stay in silence for as long as you need."))
            add(PrayerMachine.Step(PrayerMachine.Kind.Amen, "Amen", "Amen."))
        }
        return PrayerMachine.Guided(request, topic, steps)
    }
}
