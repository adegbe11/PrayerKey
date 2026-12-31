import type { PrayerTopic } from "./prayer-topics";

// Batch 12: the New Year. People search the year itself ("prayer points for
// 2027", "prayer request for 2027", "new year prayer 2027"), so the titles name
// it, but the addresses do not: next December, change the year in the words and
// the same pages carry on. Scripture is KJV.

const PUBLISHED = "2026-12-30";

export const BATCH12_PRAYER_TOPICS: PrayerTopic[] = [
  /* ── prayer points ─────────────────────────────────────────────────── */
  {
    slug: "new-year-prayer-points",
    title: "Prayer Points for 2027",
    seoTitle: "Prayer Points for 2027: 40 for the New Year, With Scripture",
    metaDesc: "40 prayer points for 2027, each with a Bible verse: thanksgiving, crossover night, guidance, family, work, health, protection and the church. Pray them alone or with others.",
    category: "Celebration",
    keywords: ["prayer points for 2027", "prayer points for new year 2027", "2027 prayer points", "new year prayer points with scriptures", "crossover prayer points", "prayer points for the new year"],
    published: PUBLISHED,
    meta: "40 prayer points",
    sectionsFirst: true,
    prayerTitle: "A prayer over 2027",
    samplePrayer: "Father, 2027 belongs to You before it belongs to me. Thank You for bringing me through 2026, through the days I understood and the days I did not. I leave behind what You have forgiven, and I will not carry it into another year. Teach me to number my days, so that I spend them on what matters. Lead me when the way is clear and hold me when it is not. Keep my family. Bless the work of my hands and make me generous with what it brings. Give me strength in my body, peace in my mind and a heart that is quick to obey You. Where You open a door, give me courage to walk through it. Where You close one, give me grace to trust You. Whatever this year holds, let it bring me closer to You. In Jesus' name, Amen.",
    scripture: [
      { ref: "Psalm 90:12", text: "So teach us to number our days, that we may apply our hearts unto wisdom." },
      { ref: "Psalm 65:11", text: "Thou crownest the year with thy goodness; and thy paths drop fatness." },
    ],
    related: ["new-year-prayer", "new-year-prayer-request", "prayer-for-new-years-eve", "new-month-prayer"],
    sections: [
      {
        id: "thanksgiving",
        nav: "Thanksgiving",
        title: "Thank God for 2026",
        points: [
          { text: "Thank God that you are here to see the end of the year. He has helped you this far.", ref: "1 Samuel 7:12", verse: "Hitherto hath the LORD helped us." },
          { text: "Name three good things He did in 2026, and thank Him for each one out loud.", ref: "Psalm 103:2", verse: "Bless the LORD, O my soul, and forget not all his benefits" },
          { text: "Thank Him for the hard months too, and for not leaving you alone in them.", ref: "1 Thessalonians 5:18", verse: "In every thing give thanks" },
          { text: "Thank Him for the people who prayed for you, fed you, called you or stood by you.", ref: "Philippians 1:3", verse: "I thank my God upon every remembrance of you" },
          { text: "Thank Him for His mercy on the days you got it wrong.", ref: "Lamentations 3:22", verse: "It is of the LORD's mercies that we are not consumed, because his compassions fail not." },
        ],
      },
      {
        id: "crossover",
        nav: "Crossover night",
        title: "Crossover night prayer points",
        intro: "For a watch night service, or the last hour of December 31 at home.",
        points: [
          { text: "Confess what you do not want to carry into 2027, and receive God's forgiveness for it.", ref: "1 John 1:9", verse: "If we confess our sins, he is faithful and just to forgive us our sins" },
          { text: "Forgive the people who hurt you this year. Say their names to God and let the debt go.", ref: "Ephesians 4:32", verse: "forgiving one another, even as God for Christ's sake hath forgiven you" },
          { text: "Leave old regrets behind, and ask for strength to press on.", ref: "Philippians 3:13", verse: "forgetting those things which are behind, and reaching forth unto those things which are before" },
          { text: "Ask God to go with you into the new year. Do not cross over without Him.", ref: "Exodus 33:15", verse: "If thy presence go not with me, carry us not up hence." },
          { text: "Give Him the first minutes of 2027, before the messages and the noise.", ref: "Proverbs 3:9", verse: "Honour the LORD with thy substance, and with the firstfruits of all thine increase" },
        ],
      },
      {
        id: "faith",
        nav: "Walk with God",
        title: "Your walk with God",
        points: [
          { text: "Ask for a clean heart and a fresh start.", ref: "Psalm 51:10", verse: "Create in me a clean heart, O God; and renew a right spirit within me." },
          { text: "Pray for a steady habit of prayer that lasts longer than January.", ref: "Colossians 4:2", verse: "Continue in prayer, and watch in the same with thanksgiving" },
          { text: "Ask for a love for the Bible, and for understanding as you read it.", ref: "Psalm 119:105", verse: "Thy word is a lamp unto my feet, and a light unto my path." },
          { text: "Pray to put God first in 2027: before the plans, the money and the phone.", ref: "Matthew 6:33", verse: "But seek ye first the kingdom of God, and his righteousness" },
          { text: "Ask the Holy Spirit to grow His fruit in you, so the people at home notice.", ref: "Galatians 5:22", verse: "the fruit of the Spirit is love, joy, peace, longsuffering, gentleness, goodness, faith" },
        ],
      },
      {
        id: "guidance",
        nav: "Guidance",
        title: "Guidance and new doors",
        points: [
          { text: "Lay your plans for 2027 before God, and ask Him to change what He wants to change.", ref: "Proverbs 16:9", verse: "A man's heart deviseth his way: but the LORD directeth his steps." },
          { text: "Ask for wisdom for the biggest decision you will face this year.", ref: "James 1:5", verse: "If any of you lack wisdom, let him ask of God, that giveth to all men liberally" },
          { text: "Pray to trust Him when you cannot see the next step.", ref: "Proverbs 3:5", verse: "Trust in the LORD with all thine heart; and lean not unto thine own understanding." },
          { text: "Ask God to open the right doors, and to close the ones that would harm you.", ref: "Revelation 3:8", verse: "behold, I have set before thee an open door, and no man can shut it" },
          { text: "Pray for eyes to see the new thing He is doing.", ref: "Isaiah 43:19", verse: "Behold, I will do a new thing; now it shall spring forth; shall ye not know it?" },
        ],
      },
      {
        id: "family",
        nav: "Family",
        title: "Family and home",
        points: [
          { text: "Dedicate your home to God for the whole of 2027.", ref: "Joshua 24:15", verse: "as for me and my house, we will serve the LORD" },
          { text: "Pray for your marriage, or for the one you hope for: patience, truth and kindness.", ref: "1 Corinthians 13:4", verse: "Charity suffereth long, and is kind" },
          { text: "Pray for each child by name: their faith, their friends and their school year.", ref: "Isaiah 54:13", verse: "all thy children shall be taught of the LORD; and great shall be the peace of thy children" },
          { text: "Ask God to heal what is broken between relatives, and to let it begin with you.", ref: "Romans 12:18", verse: "If it be possible, as much as lieth in you, live peaceably with all men." },
          { text: "Pray for family members who do not know Jesus yet.", ref: "Acts 16:31", verse: "Believe on the Lord Jesus Christ, and thou shalt be saved, and thy house." },
        ],
      },
      {
        id: "work",
        nav: "Work and money",
        title: "Work and money",
        points: [
          { text: "Ask God to bless the work of your hands, and to make it work worth doing.", ref: "Psalm 90:17", verse: "establish thou the work of our hands upon us" },
          { text: "If you are looking for a job, ask for the right door and for hope while you wait.", ref: "Galatians 6:9", verse: "let us not be weary in well doing: for in due season we shall reap, if we faint not" },
          { text: "Bring Him your needs one by one: rent, food, school fees, bills.", ref: "Philippians 4:19", verse: "But my God shall supply all your need according to his riches in glory by Christ Jesus." },
          { text: "Ask for wisdom to budget, to get out of debt and to save.", ref: "Proverbs 21:5", verse: "The thoughts of the diligent tend only to plenteousness" },
          { text: "Pray to be generous in 2027, whatever you earn.", ref: "2 Corinthians 9:7", verse: "for God loveth a cheerful giver" },
        ],
      },
      {
        id: "health",
        nav: "Health and safety",
        title: "Health, peace and protection",
        points: [
          { text: "Pray for strength in your body, and for healing where you need it.", ref: "Jeremiah 17:14", verse: "Heal me, O LORD, and I shall be healed; save me, and I shall be saved" },
          { text: "Give God the worry you already feel about this year.", ref: "1 Peter 5:7", verse: "Casting all your care upon him; for he careth for you." },
          { text: "Ask for rest, for good sleep and for a quiet mind.", ref: "Isaiah 26:3", verse: "Thou wilt keep him in perfect peace, whose mind is stayed on thee" },
          { text: "Pray for safety on every journey you and your family will make.", ref: "Psalm 121:8", verse: "The LORD shall preserve thy going out and thy coming in from this time forth, and even for evermore." },
          { text: "Pray for courage. Fear does not get to lead this year.", ref: "2 Timothy 1:7", verse: "For God hath not given us the spirit of fear; but of power, and of love, and of a sound mind." },
        ],
      },
      {
        id: "church",
        nav: "Church and nation",
        title: "Church, nation and world",
        points: [
          { text: "Pray for your pastor and leaders: for strength, honesty and rest.", ref: "Hebrews 13:7", verse: "Remember them which have the rule over you, who have spoken unto you the word of God" },
          { text: "Ask God to make your church one, and to make it welcoming.", ref: "Psalm 133:1", verse: "Behold, how good and how pleasant it is for brethren to dwell together in unity!" },
          { text: "Pray for your country's leaders, and for any election it holds in 2027.", ref: "1 Timothy 2:2", verse: "For kings, and for all that are in authority; that we may lead a quiet and peaceable life" },
          { text: "Pray for places at war, and for the people living through it.", ref: "Psalm 46:9", verse: "He maketh wars to cease unto the end of the earth" },
          { text: "Ask God to send you to someone who needs Him in 2027.", ref: "Isaiah 6:8", verse: "Here am I; send me." },
        ],
      },
    ],
    howTitle: "How to use these prayer points",
    howToPray: [
      "On your own: pray one group a day. The eight groups take you from New Year's Day to January 8.",
      "At a crossover or watch night service: start with thanksgiving about an hour before midnight, then pray the crossover points, and leave the last minutes for silence and praise.",
      "In a group: one person reads the point and the verse, then everyone prays for a minute or two before the next one.",
      "During a new year fast: choose one group for each day and read the whole chapter each verse comes from.",
      "Write down what you asked for. Come back to the list at the start of each month and mark what God has answered.",
    ],
    context: "A prayer point is one clear thing to pray about, short enough to remember and usually tied to a verse. Many churches use them on crossover night, when people gather to pray out the old year and pray in the new one. None of these points is a formula, and none of them promises an easy year. They are a way to bring the whole of your life to God at the start of it, one part at a time, and to pray with His words when you have run out of your own.",
    faqs: [
      { q: "What are good prayer points for 2027?", a: "Start with thanksgiving for 2026, then pray for forgiveness, your walk with God, guidance, family, work and money, health and protection, and your church and nation. This page has 40 prayer points for 2027 in those eight groups, each with a Bible verse." },
      { q: "What are crossover night prayer points?", a: "They are the prayers said on the night of December 31 as one year ends and the next begins. Most begin with thanksgiving, move to confession and forgiveness, and end by giving the new year to God. The crossover section on this page has five you can use at church or at home." },
      { q: "Which Bible verse is best for the new year 2027?", a: "Psalm 90:12 is a good one to begin with: So teach us to number our days, that we may apply our hearts unto wisdom. Isaiah 43:19, Lamentations 3:22-23, Proverbs 3:5-6 and Psalm 65:11 are also often prayed at the new year." },
      { q: "How do I pray the prayer points for the new year?", a: "Read the point, read the verse, then pray it in your own words with the real names and needs in your life. One group a day is enough. It is better to pray five points honestly than to hurry through all forty." },
      { q: "Can I use these prayer points in my church?", a: "Yes. Read them aloud at a crossover service, a prayer meeting or a new year fast. Each point comes with its verse, so a different person can lead each one." },
    ],
  },

  /* ── prayer request ────────────────────────────────────────────────── */
  {
    slug: "new-year-prayer-request",
    title: "Prayer Request for 2027",
    seoTitle: "Prayer Request for 2027: Examples to Copy and Send",
    metaDesc: "Prayer request examples for 2027 to copy and send to your church, pastor, family or friends, for health, work, money, marriage, children and more, and how to write your own.",
    category: "Celebration",
    keywords: ["prayer request for 2027", "2027 prayer request", "prayer request for new year", "short prayer request for new year", "how to write prayer request for new year", "prayer request examples"],
    published: PUBLISHED,
    meta: "16 examples to copy",
    sectionsFirst: true,
    prayerTitle: "Pray your request first",
    samplePrayer: "Father, before I ask anyone else to pray, I bring this to You. You already know what I need in 2027, and You know what I am afraid to say out loud. I ask You for it plainly. Give me the words to share it, and people I can trust with it. Bless the ones who will pray for me, and show me how to pray for them. While I wait, keep me from giving up. If Your answer is yes, let me be quick to thank You. If it is wait, give me patience. If it is no, hold me close and show me the better way. I leave this request with You, and I leave the year with You too. In Jesus' name, Amen.",
    scripture: [
      { ref: "Philippians 4:6", text: "Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God." },
      { ref: "Matthew 18:19", text: "if two of you shall agree on earth as touching any thing that they shall ask, it shall be done for them of my Father which is in heaven." },
    ],
    related: ["new-year-prayer-points", "new-year-prayer", "prayer-for-new-years-eve", "prayer-of-the-year"],
    sections: [
      {
        id: "short",
        nav: "Short requests",
        title: "Short prayer requests for 2027",
        intro: "One or two lines, for a prayer card, a group chat or a message to your pastor.",
        prayers: [
          { title: "For the whole year", text: "Please pray for me in 2027: that I would stay close to God, hear Him clearly and follow where He leads." },
          { title: "For a fresh start", text: "2026 was a hard year for me. Please pray that God would heal what is behind me and give me hope for 2027." },
          { title: "For guidance", text: "I have a big decision to make early in 2027. Please pray for wisdom, and for peace about the right choice." },
          { title: "For peace of mind", text: "Please pray for me as the new year starts. I feel anxious about what is ahead and I need God's peace." },
          { title: "When you cannot share details", text: "I have a private need going into 2027. I can't say much about it, but God knows. Please pray for me." },
        ],
      },
      {
        id: "needs",
        nav: "By need",
        title: "Prayer requests for a need",
        intro: "Change the words in brackets to fit your own situation.",
        prayers: [
          { title: "Health", text: "Please pray for my health in 2027. I am dealing with [condition], and my next appointment is on [date]. Please ask God for healing, for wisdom for the doctors and for strength for me while I wait." },
          { title: "A job", text: "I am looking for work in the new year. Please pray for the right job in [area of work], for favour in my interviews, and that I would not lose heart while I am waiting." },
          { title: "Money and bills", text: "Please pray for our finances in 2027. We are facing [rent, debt or school fees]. Pray for provision, for wisdom with what we have and for peace at home while we work it out." },
          { title: "Studies and exams", text: "I have [exam] in [month] 2027. Please pray for focus while I study, a clear mind on the day and trust in God for the result." },
          { title: "Grief", text: "This will be our first year without [name]. Please pray for comfort for our family, especially on [birthday or anniversary]." },
        ],
      },
      {
        id: "people",
        nav: "For others",
        title: "Prayer requests for the people you love",
        intro: "Ask before you share someone else's story. Leave out anything they would not want known.",
        prayers: [
          { title: "Your family", text: "Please pray for my family in 2027: for unity in our home, for good health, and that we would all grow closer to God and to each other." },
          { title: "Your marriage", text: "Please pray for my marriage this year. Pray that we would listen well, forgive quickly and make time for each other and for God." },
          { title: "Your children", text: "Please pray for my children, [names], in 2027: for their faith, good friends, their school year and God's protection over them." },
          { title: "Someone far from God", text: "Please pray for [first name], someone I love who does not know Jesus. Pray for a soft heart, and that I would know what to say and when to just listen." },
          { title: "Hoping for a baby", text: "Please pray for us in 2027 as we hope for a child. Pray for our bodies, for our hearts on the hard days and for trust in God's timing." },
          { title: "Your church", text: "Please pray for our church in 2027: for our pastor and leaders, for unity, and that people who are far from God would find a home here." },
        ],
      },
    ],
    howTitle: "How to write a prayer request for the new year",
    howToPray: [
      "Say what you need in one plain sentence. \"Please pray for\" is all the opening you need.",
      "Add one detail that helps people pray: a date, a decision or a first name.",
      "Say how they can pray. Ask for healing, wisdom, peace or provision, so they know what to ask God for.",
      "Think about who will read it. Share less on a public page or in a large group than you would with a close friend.",
      "Tell them what happened. When God answers, go back and let the people who prayed give thanks with you.",
    ],
    context: "The New Testament is full of people asking for prayer. Paul did it often: Brethren, pray for us (1 Thessalonians 5:25). James tells believers to pray one for another, that ye may be healed (James 5:16). The start of a year is a natural time to ask. Churches collect prayer cards at watch night services and on the first Sunday, and families and friends ask each other what to pray for. Sharing a request is not a sign of weak faith. It lets other people carry the year with you.",
    faqs: [
      { q: "What should I write in a prayer request for 2027?", a: "Write what you need, one detail that helps people pray, and how you would like them to pray. For example: Please pray for my health in 2027. I have an appointment on January 12, and I am asking God for healing and peace." },
      { q: "What is a short prayer request for the new year?", a: "Try this: Please pray for me in 2027, that I would stay close to God, hear Him clearly and follow where He leads. There are five short requests on this page that you can copy." },
      { q: "How do I ask someone to pray for me?", a: "Ask simply and directly: Would you pray for me about this? Most people are glad to be asked. Tell them the need and when it matters most, and thank them." },
      { q: "Is it right to ask God for things in the new year?", a: "Yes. Philippians 4:6 says to let your requests be made known unto God, by prayer and supplication with thanksgiving. Bring what you need, thank Him for what He has done, and trust Him with the answer." },
      { q: "Can I send a prayer request for someone else?", a: "Yes, and it is a kind thing to do. Ask them first if you can, use a first name only, and leave out medical or family details they have not chosen to share." },
    ],
  },

  /* ── prayers ───────────────────────────────────────────────────────── */
  {
    slug: "new-year-prayer",
    title: "Prayer for the New Year 2027",
    seoTitle: "New Year Prayer 2027: Short Prayers for the New Year",
    metaDesc: "New Year prayers for 2027: a prayer for the year ahead, short prayers for midnight and New Year's morning, and prayers for family, friends and church, with Bible verses.",
    category: "Celebration",
    keywords: ["new year prayer 2027", "prayer for 2027", "prayers for new year 2027", "new year prayer", "prayer for new year", "prayer to start the year", "short new year prayer", "new year prayer for family"],
    published: PUBLISHED,
    meta: "13 prayers",
    samplePrayer: "Lord, as 2027 opens, I bring all of it to You. I cannot see what lies ahead, but You can. Thank You for carrying me through 2026 and for mercies that were new every morning, even on the mornings I did not notice. Forgive what I got wrong, and help me leave it with You. Order my steps this year. Guard my family. Bless the work of my hands. Give me strength for the hard days and a thankful heart on the good ones. Teach me to pray before I worry, to listen before I speak and to love the people You have put near me. I do not ask for a year without trouble. I ask You to be with me in every day of it. Whatever comes, I face it with You. In Jesus' name, Amen.",
    scripture: [
      { ref: "Lamentations 3:22-23", text: "It is of the LORD's mercies that we are not consumed, because his compassions fail not. They are new every morning: great is thy faithfulness." },
      { ref: "Isaiah 43:19", text: "Behold, I will do a new thing; now it shall spring forth; shall ye not know it?" },
    ],
    related: ["new-year-prayer-points", "new-year-prayer-request", "prayer-for-new-years-eve", "new-beginnings"],
    sections: [
      {
        id: "short",
        nav: "Short",
        title: "Short New Year prayers",
        prayers: [
          { title: "A short prayer for 2027", text: "Father, thank You for a new year. Go before me, stay beside me and keep my heart close to Yours. I give You 2027. In Jesus' name, Amen." },
          { title: "One line to pray every day", text: "Lord, this day of 2027 is Yours. Show me how to live it. Amen." },
          { title: "After a hard year", text: "Lord, I am tired, and I am not sure I am ready for another year. Thank You that I do not have to be strong to come to You. Heal what 2026 broke. Give me enough hope for today, and tomorrow give me enough again. Amen." },
        ],
      },
      {
        id: "midnight",
        nav: "Midnight",
        title: "New Year's Eve and midnight",
        prayers: [
          { title: "For the last hour of 2026", text: "Father, the year is almost over. Thank You for every day of it. I hand You what I finished and what I could not finish, what I won and what I lost. Forgive me, and help me forgive. Let me end this year at peace with You. Amen." },
          { title: "For midnight", text: "Lord, You were God before this year began and You will be God when it ends. We step into 2027 with You. Fill the first minutes of this year with praise, and let every day that follows belong to You. In Jesus' name, Amen." },
          { title: "For New Year's morning", text: "Good morning, Lord. This is the first day, and I want to spend the start of it with You. Set my mind on what matters. Give me one good thing to do today and the willingness to do it. Thank You for new mercies this morning. Amen." },
        ],
      },
      {
        id: "family",
        nav: "Family and friends",
        title: "New Year prayers for family and friends",
        prayers: [
          { title: "To pray together as a family", text: "Father, we thank You for bringing our family into 2027. Make our home a place of peace. Help us to be patient, to say sorry quickly and to laugh often. Keep us safe when we are apart and bring us back together. As for us and our house, we will serve You. Amen." },
          { title: "For children to say", text: "Dear God, thank You for a new year. Thank You for my family and my friends. Help me to be kind, to be brave and to learn new things. Please look after everyone I love. Amen." },
          { title: "For a friend", text: "Lord, thank You for my friend. Bless them in 2027. Give them strength for what is hard, joy in what is ordinary and good people around them. Let them know today how loved they are. Amen." },
          { title: "For the one you love", text: "Father, thank You for the one I love. Guard their heart and mind this year. Bless their work, give them rest, and teach us to love each other the way You love us. Amen." },
          { title: "For someone who is grieving", text: "God of all comfort, be near to those who enter 2027 missing someone. Sit with them in the quiet. Carry them on the days that hurt most, and give them hope that is stronger than death. In Jesus' name, Amen." },
        ],
      },
      {
        id: "church",
        nav: "Church",
        title: "A New Year prayer for church",
        prayers: [
          { title: "For the first service of 2027", text: "Almighty God, we gather at the start of this year to give it to You. Thank You for Your faithfulness to this church. Make us one. Strengthen our leaders, comfort our sick, welcome the lonely through us, and send us out to serve our neighbours. Let Your word be heard here and Your love be seen here in 2027. Through Jesus Christ our Lord, Amen." },
        ],
      },
    ],
    prayerPoints: [
      "Thank God for one thing from every season of 2026.",
      "Leave behind what He has forgiven. As far as the east is from the west, so far hath he removed our transgressions from us (Psalm 103:12).",
      "Give Him your plans. Commit thy way unto the LORD; trust also in him (Psalm 37:5).",
      "Pray for each person in your home by name.",
      "Ask for strength for what you already know will be hard this year.",
      "Close with thanks: Jesus Christ the same yesterday, and to day, and for ever (Hebrews 13:8).",
    ],
    howToPray: [
      "Choose the moment: the last hour of December 31, midnight, or the first quiet part of New Year's morning.",
      "Look back before you look ahead. Thank God for what He did in 2026, and name it.",
      "Pray the prayer aloud, slowly, and add the names of the people you love.",
      "Choose one verse for 2027. Write it down and put it where you will see it every day.",
      "Come back on the first Sunday, January 3, and pray it again with your family or church.",
    ],
    context: "A new year is a natural place to stop and pray. In the Bible, God's people marked their beginnings with Him, and Moses prayed, so teach us to number our days, that we may apply our hearts unto wisdom (Psalm 90:12). Many Christians spend the last night of December in a watch night or crossover service, and others pray quietly at home. A New Year prayer does not control what the year will bring. It puts the year in the hands of the One who already knows.",
    faqs: [
      { q: "What is a good prayer for the new year 2027?", a: "A good New Year prayer thanks God for the past year, asks His forgiveness, gives Him the year ahead, and prays for the people you love. The main prayer on this page does all four, and there are shorter ones for midnight, New Year's morning, family, friends and church." },
      { q: "What is a short New Year prayer?", a: "Father, thank You for a new year. Go before me, stay beside me and keep my heart close to Yours. I give You 2027. In Jesus' name, Amen." },
      { q: "What do you pray at midnight on New Year's Eve?", a: "Many people thank God for the year that has ended, then give Him the first minutes of the new one. The midnight prayer on this page can be read aloud by one person or by everyone together." },
      { q: "What Bible verse is good for the new year?", a: "Lamentations 3:22-23 says his compassions fail not; they are new every morning. Isaiah 43:19 says behold, I will do a new thing. Psalm 90:12 asks God to teach us to number our days." },
      { q: "How do I pray for my family in the new year?", a: "Gather for a few minutes, let each person thank God for one thing from the past year, then pray the family prayer on this page and add each name. Even two minutes together is a good start." },
    ],
  },
];
