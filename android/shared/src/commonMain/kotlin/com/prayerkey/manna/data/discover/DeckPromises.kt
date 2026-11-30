package com.prayerkey.manna.data.discover

/** Promises of God, grouped by what you are going through. */
internal object DeckPromises {
    private fun p(group: String, title: String, refs: String, meaning: String, pray: String) =
        deckCard(title, refs = refs, meaning = meaning, pray = pray, group = group)

    /** The needs, in the order they are shown. */
    val groups = listOf(
        "Fear", "Worry", "Provision", "Healing", "Guidance", "Rest", "Strength", "Forgiveness",
        "Family", "Waiting", "Grief", "Protection", "Prayer", "Hope",
    )

    val cards: List<DeckCard> = listOf(
        // Fear
        p(
            "Fear", "I am with you", "Isaiah 41:10",
            "God gives three reasons not to fear: He is with you, He is your God, and He will hold you up.",
            "Lord, You are with me. Hold me up with Your right hand.",
        ),
        p(
            "Fear", "Be strong and of good courage", "Joshua 1:9",
            "Joshua had to lead a nation into the unknown. God's answer to his fear was His presence, wherever he went.",
            "Lord, You are with me wherever I go. I will not be dismayed.",
        ),
        p(
            "Fear", "Whom shall I fear?", "Psalms 27:1",
            "When the Lord is your light and your strength, fear loses its grip.",
            "Lord, You are my light and my salvation. I will not be afraid.",
        ),
        p(
            "Fear", "When I am afraid", "Psalms 56:3",
            "David did not pretend he was never afraid. He chose what to do when fear came: trust God.",
            "Lord, when I am afraid, I will trust in You.",
        ),
        p(
            "Fear", "Through the waters", "Isaiah 43:1-2",
            "God does not promise there will be no deep water or fire. He promises you will not go through them alone.",
            "Lord, You called me by name. Walk with me through the waters.",
        ),
        p(
            "Fear", "Through the valley", "Psalms 23:4",
            "Even in the darkest valley, the Shepherd is right there with His rod and staff.",
            "Lord, You are with me in this valley. I will fear no evil.",
        ),
        // Worry
        p(
            "Worry", "Peace that guards your heart", "Philippians 4:6-7",
            "Turn every worry into a prayer, with thanks. God's peace will stand guard over your heart and mind.",
            "Lord, here is everything on my mind. Guard my heart with Your peace.",
        ),
        p(
            "Worry", "He cares for you", "1 Peter 5:7",
            "You can throw your worries onto God, because He really does care about you.",
            "Lord, I cast all my care on You, because You care for me.",
        ),
        p(
            "Worry", "Perfect peace", "Isaiah 26:3",
            "God keeps in perfect peace the person whose mind stays on Him.",
            "Lord, keep my mind on You and keep me in perfect peace.",
        ),
        p(
            "Worry", "My peace I give you", "John 14:27",
            "Jesus gives a peace the world cannot give and cannot take away.",
            "Jesus, I receive Your peace. My heart will not be troubled.",
        ),
        p(
            "Worry", "One day at a time", "Matthew 6:34",
            "Tomorrow has its own troubles, and God will be there for them too. Live today with Him.",
            "Lord, I give You tomorrow. Help me live today.",
        ),
        // Provision
        p(
            "Provision", "All your need", "Philippians 4:19",
            "God will meet every need you have, out of His riches in Christ, not out of your bank balance.",
            "Father, supply all my need from Your riches in Christ.",
        ),
        p(
            "Provision", "Seek Him first", "Matthew 6:33",
            "Put God and His ways first, and He will add what you need.",
            "Lord, I seek You first. I trust You with the rest.",
        ),
        p(
            "Provision", "Never forsaken", "Psalms 37:25",
            "An old man looking back on his life says he never saw God abandon the righteous.",
            "Lord, You have never forsaken me, and You will not start now.",
        ),
        p(
            "Provision", "No good thing will be lacking", "Psalms 34:10",
            "Even strong young lions go hungry, but those who seek the Lord will not lack any good thing.",
            "Lord, I seek You. I will not lack any good thing.",
        ),
        p(
            "Provision", "Enough to give", "2 Corinthians 9:8",
            "God is able to give you more than enough, so you have plenty for every good work.",
            "Lord, make all grace abound to me, so I can bless others.",
        ),
        p(
            "Provision", "The windows of heaven", "Malachi 3:10",
            "God invites His people to trust Him with their giving and see Him pour out blessing.",
            "Lord, I trust You with what I give. Open the windows of heaven.",
        ),
        // Healing
        p(
            "Healing", "I will restore health", "Jeremiah 30:17",
            "God promised His wounded people that He would heal them and restore their health.",
            "Lord, restore my health and heal my wounds.",
        ),
        p(
            "Healing", "By His stripes", "Isaiah 53:5",
            "Seven hundred years before the cross, Isaiah saw the Servant wounded for us. By His stripes we are healed.",
            "Jesus, You were wounded for me. By Your stripes I am healed.",
        ),
        p(
            "Healing", "He heals all your diseases", "Psalms 103:2-3",
            "Do not forget what God has done. He forgives all your sins and heals all your diseases.",
            "Lord, I will not forget Your goodness. Forgive me and heal me.",
        ),
        p(
            "Healing", "The prayer of faith", "James 5:15",
            "James tells the sick to call the elders to pray. The prayer of faith will save the sick, and the Lord will raise them up.",
            "Lord, raise up the sick. I pray in faith for healing.",
        ),
        // Guidance
        p(
            "Guidance", "He will direct your paths", "Proverbs 3:5-6",
            "Lean on God, not on your own understanding, and He will make your way straight.",
            "Lord, I trust You with all my heart. Direct my path.",
        ),
        p(
            "Guidance", "I will guide you with My eye", "Psalms 32:8",
            "God does not only point the way. He promises to teach you and keep His eye on you.",
            "Lord, teach me the way I should go today.",
        ),
        p(
            "Guidance", "This is the way", "Isaiah 30:21",
            "When you are unsure whether to turn right or left, God promises a word behind you showing the way.",
            "Lord, speak to me. Show me the way and I will walk in it.",
        ),
        p(
            "Guidance", "Ask for wisdom", "James 1:5",
            "If you do not know what to do, ask God. He gives wisdom generously and does not scold you for asking.",
            "Father, I need wisdom. I am asking, and I believe You will give it.",
        ),
        p(
            "Guidance", "Your steps are ordered", "Psalms 37:23",
            "God orders the steps of a good man, and He delights in his way.",
            "Lord, order my steps today.",
        ),
        p(
            "Guidance", "Like a watered garden", "Isaiah 58:11",
            "The Lord will guide you always and refresh you even in dry places.",
            "Lord, guide me always. Make my life like a watered garden.",
        ),
        // Rest
        p(
            "Rest", "Come unto Me", "Matthew 11:28-29",
            "Jesus invites the tired and the burdened to come to Him. He is gentle, and He gives rest.",
            "Jesus, I am tired. I come to You for rest.",
        ),
        p(
            "Rest", "Sleep in peace", "Psalms 4:8",
            "You can lie down and sleep, because the Lord is the one who keeps you safe.",
            "Lord, I lie down in peace. You keep me safe tonight.",
        ),
        p(
            "Rest", "He gives His beloved sleep", "Psalms 127:2",
            "Staying up late and rising early with worry gets you nowhere. God gives rest to those He loves.",
            "Lord, I am Your beloved. Give me sleep.",
        ),
        p(
            "Rest", "My presence shall go with you", "Exodus 33:14",
            "Moses asked God not to send them on alone. God promised His presence and His rest.",
            "Lord, go with me, and give me rest.",
        ),
        // Strength
        p(
            "Strength", "Wings like eagles", "Isaiah 40:31",
            "Those who wait on the Lord get new strength. They will run and not be weary.",
            "Lord, I wait on You. Renew my strength.",
        ),
        p(
            "Strength", "Power to the faint", "Isaiah 40:29",
            "When you have nothing left, God gives power. He adds strength to the weak.",
            "Lord, I am weak today. Give me Your strength.",
        ),
        p(
            "Strength", "My grace is sufficient", "2 Corinthians 12:9",
            "God did not take away Paul's weakness. He gave him grace for it, and His power showed best there.",
            "Lord, Your grace is enough for me. Show Your strength in my weakness.",
        ),
        p(
            "Strength", "The joy of the Lord", "Nehemiah 8:10",
            "The people were weeping, and Nehemiah told them to celebrate instead. Joy in God makes us strong.",
            "Lord, Your joy is my strength today.",
        ),
        p(
            "Strength", "A very present help", "Psalms 46:1-2",
            "God is not far off when trouble comes. He is right there, so we will not fear.",
            "God, You are my refuge and strength, my help right now.",
        ),
        // Forgiveness
        p(
            "Forgiveness", "If we confess", "1 John 1:9",
            "Tell God the truth about your sin. He is faithful to forgive and to make you clean.",
            "Lord, I confess my sin. Thank You for forgiving me and making me clean.",
        ),
        p(
            "Forgiveness", "As far as the east from the west", "Psalms 103:12",
            "East and west never meet. That is how far God has taken your sins from you.",
            "Lord, You have removed my sin far away. I will not go looking for it.",
        ),
        p(
            "Forgiveness", "White as snow", "Isaiah 1:18",
            "However deep the stain, God can make it white as snow.",
            "Lord, wash me and I will be whiter than snow.",
        ),
        p(
            "Forgiveness", "Into the depths of the sea", "Micah 7:19",
            "God does not keep our sins on a shelf. He throws them into the deepest sea.",
            "Lord, thank You for casting my sins into the sea.",
        ),
        p(
            "Forgiveness", "I will not remember your sins", "Isaiah 43:25",
            "God chooses to blot out your sins and not hold them against you, for His own sake.",
            "Lord, You have blotted out my sins. Help me forgive myself too.",
        ),
        // Family
        p(
            "Family", "You and your house", "Acts 16:31",
            "Paul told the jailer to believe on Jesus, and the promise reached his whole household.",
            "Lord Jesus, I believe. Save my whole household.",
        ),
        p(
            "Family", "Great peace for your children", "Isaiah 54:13",
            "God promises to teach your children Himself, and great shall be their peace.",
            "Lord, teach my children Yourself and give them great peace.",
        ),
        p(
            "Family", "Train up a child", "Proverbs 22:6",
            "What children are taught in the way of God stays with them when they are old.",
            "Lord, help me train my children in Your way.",
        ),
        p(
            "Family", "Mercy to your children's children", "Psalms 103:17",
            "God's mercy lasts forever on those who fear Him, and His goodness reaches their grandchildren.",
            "Lord, let Your mercy reach my children and their children.",
        ),
        p(
            "Family", "My Spirit on your offspring", "Isaiah 44:3",
            "God promises to pour out water on dry ground and His Spirit and blessing on your children.",
            "Lord, pour Your Spirit on my children and Your blessing on their children.",
        ),
        // Waiting
        p(
            "Waiting", "Good to those who wait", "Lamentations 3:25-26",
            "Written among ruins, these verses say the Lord is good to the one who waits quietly for Him.",
            "Lord, You are good to those who wait for You. I will wait.",
        ),
        p(
            "Waiting", "It will surely come", "Habakkuk 2:3",
            "God's promise has an appointed time. It may seem slow, but it will not be late.",
            "Lord, I believe it will come at Your time. I will wait for it.",
        ),
        p(
            "Waiting", "Wait on the Lord", "Psalms 27:14",
            "Waiting is not doing nothing. It is staying strong and keeping your heart fixed on God.",
            "Lord, I wait on You. Strengthen my heart.",
        ),
        p(
            "Waiting", "You will reap", "Galatians 6:9",
            "Keep doing good. The harvest comes in due season, if you do not give up.",
            "Lord, I will not grow weary. I trust You for the harvest.",
        ),
        p(
            "Waiting", "All things work together", "Romans 8:28",
            "Not everything is good, but God works everything together for good for those who love Him.",
            "Lord, I love You. Work this together for good.",
        ),
        p(
            "Waiting", "Beautiful in His time", "Ecclesiastes 3:11",
            "God makes everything beautiful in its own time, even what does not look beautiful yet.",
            "Lord, make this beautiful in Your time.",
        ),
        // Grief
        p(
            "Grief", "Close to the brokenhearted", "Psalms 34:18",
            "When your heart is broken, God is not far away. He comes closer.",
            "Lord, my heart is broken. Come close to me.",
        ),
        p(
            "Grief", "He binds up our wounds", "Psalms 147:3",
            "The God who counts the stars also bandages broken hearts.",
            "Lord, heal my broken heart and bind up my wounds.",
        ),
        p(
            "Grief", "Blessed are they that mourn", "Matthew 5:4",
            "Jesus promises that those who mourn will be comforted.",
            "Lord, I am mourning. Comfort me.",
        ),
        p(
            "Grief", "Joy comes in the morning", "Psalms 30:5",
            "Weeping may last through the night, but it is not the end. Morning is coming.",
            "Lord, I am in the night. I wait for the joy of the morning.",
        ),
        p(
            "Grief", "No more tears", "Revelation 21:4",
            "One day God will wipe away every tear. No more death, sorrow, crying or pain.",
            "Lord, I hold on to the day when You wipe away every tear.",
        ),
        // Protection
        p(
            "Protection", "Angels to keep you", "Psalms 91:11",
            "God gives His angels charge over you, to keep you in all your ways.",
            "Lord, send Your angels to keep me and my family today.",
        ),
        p(
            "Protection", "Your going out and coming in", "Psalms 121:7-8",
            "The Lord keeps your life, every time you leave home and every time you return, from now on.",
            "Lord, keep my going out and my coming in today.",
        ),
        p(
            "Protection", "No weapon shall prosper", "Isaiah 54:17",
            "Weapons may be formed against you, but they will not succeed. This is the heritage of God's servants.",
            "Lord, no weapon formed against me will prosper.",
        ),
        p(
            "Protection", "He will keep you from evil", "2 Thessalonians 3:3",
            "The Lord is faithful. He will make you strong and keep you from evil.",
            "Lord, You are faithful. Establish me and keep me from evil.",
        ),
        // Prayer
        p(
            "Prayer", "Call unto Me", "Jeremiah 33:3",
            "God invites you to call, and promises to answer and show you great things you did not know.",
            "Lord, I am calling to You. Answer me and show me great things.",
        ),
        p(
            "Prayer", "Ask, seek, knock", "Matthew 7:7",
            "Keep asking, keep seeking, keep knocking. God is a Father who answers.",
            "Father, I am asking, seeking and knocking. Open the door.",
        ),
        p(
            "Prayer", "He hears us", "1 John 5:14-15",
            "When we ask anything that fits His will, God hears us, and we can be sure of the answer.",
            "Lord, You hear me. I ask for Your will to be done.",
        ),
        p(
            "Prayer", "Believe that you receive", "Mark 11:24",
            "Jesus taught His disciples to pray with faith, believing God will answer.",
            "Lord, I pray believing, and I trust You to answer.",
        ),
        // Hope
        p(
            "Hope", "A future and a hope", "Jeremiah 29:11",
            "God said this to people far from home in exile. His thoughts toward them were peace, not evil.",
            "Lord, Your plans for me are good. I hold on to the future You have for me.",
        ),
        p(
            "Hope", "A place for you", "John 14:2-3",
            "Jesus is preparing a place for you, and He will come back to take you to be with Him.",
            "Jesus, thank You for the place You are preparing. Come, Lord.",
        ),
        p(
            "Hope", "Everlasting life", "John 3:16",
            "God loved the world so much He gave His only Son. Whoever believes in Him will not perish.",
            "Thank You, Father, for loving me and giving Your Son.",
        ),
        p(
            "Hope", "Abound in hope", "Romans 15:13",
            "God is the God of hope. As you trust Him, He fills you with joy and peace by the Holy Spirit.",
            "God of hope, fill me with joy and peace as I trust You.",
        ),
    )
}
