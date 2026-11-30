package com.prayerkey.manna.data.discover

/** Blessings from Scripture to speak over someone you love. */
internal object DeckBlessings {
    private fun b(title: String, refs: String, meaning: String, speak: String) =
        deckCard(title, refs = refs, meaning = meaning, pray = speak)

    val cards: List<DeckCard> = listOf(
        b(
            "The priestly blessing", "Numbers 6:24-26",
            "God gave these words to Aaron and his sons to speak over Israel. It asks for God's keeping, His smile, His grace and His peace.",
            "The Lord bless you and keep you. May He smile on you and give you peace.",
        ),
        b(
            "Grace, love and fellowship", "2 Corinthians 13:14",
            "Paul's goodbye to the church at Corinth names the Father, the Son and the Holy Spirit in one breath.",
            "May the grace of Jesus, the love of God and the fellowship of the Holy Spirit be with you.",
        ),
        b(
            "Joy and peace in believing", "Romans 15:13",
            "A blessing for anyone who is discouraged: joy, peace and hope that overflows.",
            "May the God of hope fill you with joy and peace, until you overflow with hope.",
        ),
        b(
            "Kept from falling", "Jude 1:24-25",
            "Jude ends his letter by praising the God who can keep us from falling and present us faultless with great joy.",
            "May the One who is able to keep you from falling hold you fast.",
        ),
        b(
            "Made perfect in every good work", "Hebrews 13:20-21",
            "The God of peace, who raised Jesus from the dead, equips us to do His will.",
            "May the God of peace equip you with everything good to do His will.",
        ),
        b(
            "Health and prosperity", "3 John 1:2",
            "John wished his friend Gaius good health and well being, as his soul was doing well.",
            "I pray you prosper and be in good health, even as your soul prospers.",
        ),
        b(
            "Rooted in love", "Ephesians 3:17-19",
            "Paul prays that Christ would live in our hearts by faith and that we would know His love, which is beyond knowing.",
            "May you be rooted in love and know how wide and deep the love of Christ is.",
        ),
        b(
            "Peace that passes understanding", "Philippians 4:7",
            "God's peace is more than we can explain. It guards our hearts and minds in Christ.",
            "May the peace of God guard your heart and mind in Christ Jesus.",
        ),
        b(
            "Love that abounds", "Philippians 1:9-10",
            "Paul's prayer that love would grow along with knowledge and good judgment.",
            "May your love grow more and more, with wisdom to choose what is best.",
        ),
        b(
            "Help from the sanctuary", "Psalms 20:1-2",
            "A blessing sung over the king before battle. It asks God to answer, defend and strengthen.",
            "May the Lord answer you in the day of trouble and send you help.",
        ),
        b(
            "Your heart's desire", "Psalms 20:4",
            "From the same psalm, a prayer that God would grant the good plans of your heart.",
            "May the Lord grant you your heart's desire and fulfil all your plans.",
        ),
        b(
            "Kept going and coming", "Psalms 121:7-8",
            "A song for travellers on the road to Jerusalem. The Lord keeps you all the way.",
            "May the Lord keep you from all evil, in your going out and your coming in.",
        ),
        b(
            "Whole and blameless", "1 Thessalonians 5:23-24",
            "Paul blesses the whole person, spirit, soul and body, and reminds us God is faithful to do it.",
            "May the God of peace make you holy through and through, spirit, soul and body.",
        ),
        b(
            "Peace always, by all means", "2 Thessalonians 3:16",
            "A blessing of peace at all times and in every way, and of the Lord's presence.",
            "May the Lord of peace give you peace always, in every way.",
        ),
        b(
            "Filled with His will", "Colossians 1:9-10",
            "Paul never stopped praying that believers would know God's will and live in a way that pleases Him.",
            "May you be filled with the knowledge of His will and walk worthy of the Lord.",
        ),
        b(
            "Blessed in the city and the field", "Deuteronomy 28:3-6",
            "God's blessing on those who follow Him reaches everywhere: town and country, family, work, home and travel.",
            "May you be blessed at home and at work, coming in and going out.",
        ),
        b(
            "Heaven's good treasure", "Deuteronomy 28:12",
            "God promised to open His good treasure and bless the work of His people's hands.",
            "May the Lord open His good treasure to you and bless the work of your hands.",
        ),
        b(
            "Comfort and strength", "2 Thessalonians 2:16-17",
            "God has given us everlasting comfort and good hope. Paul asks Him to comfort hearts and make them strong.",
            "May God comfort your heart and make you strong in every good word and work.",
        ),
        b(
            "Restored and settled", "1 Peter 5:10",
            "After a season of suffering, the God of all grace will make you whole, strong and settled.",
            "May the God of all grace restore you, strengthen you and settle you.",
        ),
        b(
            "Eyes of understanding", "Ephesians 1:17-18",
            "Paul prays for wisdom, and for the eyes of the heart to be opened to the hope of God's calling.",
            "May God open the eyes of your heart to know the hope of His calling.",
        ),
        b(
            "Increase more and more", "Psalms 115:14-15",
            "A blessing on God's people and on their children, from the Lord who made heaven and earth.",
            "May the Lord increase you more and more, you and your children.",
        ),
        b(
            "He rejoices over you", "Zephaniah 3:17",
            "God is in the midst of His people, and He sings over them with joy.",
            "May you know that the Lord is with you, and He rejoices over you with singing.",
        ),
        b(
            "The work of our hands", "Psalms 90:17",
            "Moses' prayer asks for God's beauty to rest on us and for Him to make our work last.",
            "May the beauty of the Lord be on you, and may He establish the work of your hands.",
        ),
        b(
            "Blessed indeed", "1 Chronicles 4:10",
            "Jabez asked God to bless him, enlarge his borders and keep him from harm, and God granted his request.",
            "May God bless you indeed, enlarge your borders and keep His hand on you.",
        ),
    )
}
