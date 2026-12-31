import type { Rewrite } from "./prayer-rewrites";

// The most visited prayers, written out in full (part 1 of 2). Each page answers
// what people type to reach it. Every verse is the King James text, word for word.

export const REWRITES_1: Record<string, Rewrite> = {
  "prayer-for-ivf": {
    seoTitle: "Prayer for IVF Success and Embryo Transfer",
    metaDesc: "Prayers for IVF: one for the whole journey, and short ones for egg retrieval, the days the embryos grow, transfer day, the two-week wait and a friend going through it.",
    samplePrayer: "Father, You know how long we have wanted this child, and what it has cost us to get here. We bring You this IVF cycle, every appointment, every injection and every phone call. Give wisdom to the doctors and care to the people in the laboratory. Watch over each embryo. When the day of transfer comes, give us calm hearts, and let this little life take hold and grow. Guard our marriage from the strain of waiting. Keep us from blaming ourselves or each other. We ask You plainly for a healthy pregnancy and a healthy baby. And if the answer is not what we hope for, stay close, hold us together, and show us the next step. Our hope is in You before it is in any result. In Jesus' name, Amen.",
    scripture: [
      { ref: "1 Samuel 1:27", text: "For this child I prayed; and the LORD hath given me my petition which I asked of him:" },
      { ref: "Psalm 113:9", text: "He maketh the barren woman to keep house, and to be a joyful mother of children." },
      { ref: "Psalm 27:14", text: "Wait on the LORD: be of good courage, and he shall strengthen thine heart: wait, I say, on the LORD." },
    ],
    sections: [
      {
        id: "stages", nav: "Prayers for each stage", title: "A prayer for each stage of IVF",
        intro: "Short enough to pray in a waiting room, or to send to someone.",
        prayers: [
          { title: "Before egg retrieval", text: "Lord, steady my body and quiet my mind this morning. Guide the hands of the team caring for me. Let the retrieval be safe, let me wake without fear, and let what is gathered today be healthy. I am in Your care from start to finish. Amen." },
          { title: "While the embryos grow", text: "Father, these are the days when I can do nothing but wait for the phone. You see what I cannot see. Watch over every embryo, give skill to the people caring for them, and give me grace for whatever the next call says. Amen." },
          { title: "On embryo transfer day", text: "Lord Jesus, be with us in this room. We receive this little life with thanks. Let it settle, let it hold, and let it grow strong. Make my body a safe place, and fill my heart with Your peace. Amen." },
          { title: "In the two-week wait", text: "God, every hour feels long and every feeling in my body makes me wonder. Take the guessing from me. Help me to rest, eat, sleep and hope. Whatever the test says, You will still be my God that morning. Amen." },
          { title: "If this cycle did not work", text: "Father, my heart is broken and I do not have the words. Sit with me in this. Thank You that You do not hurry my grief. Hold us close to each other and close to You, and when we are ready, show us what comes next. Amen." },
          { title: "For a friend going through IVF", text: "Lord, I lift my friend to You. Carry her through the appointments and the waiting. Give her good news, and give me the wisdom to know when to speak and when to simply be there. Let her know she is not doing this alone. Amen." },
        ],
      },
      {
        id: "verses", nav: "Bible verses", title: "Bible verses to pray during IVF",
        points: [
          { text: "Ask Him for what you want, as Hannah did. She did not pretend, and she was not told off for crying.", ref: "1 Samuel 1:20", verse: "Because I have asked him of the LORD." },
          { text: "Pray together as a couple. Isaac prayed for Rebekah, not only beside her.", ref: "Genesis 25:21", verse: "And Isaac intreated the LORD for his wife, because she was barren" },
          { text: "Remember who is watching over what is too small for you to see.", ref: "Psalm 139:16", verse: "Thine eyes did see my substance, yet being unperfect" },
          { text: "Hand Him the worry by name: the numbers, the scan, the call.", ref: "Philippians 4:6-7", verse: "And the peace of God, which passeth all understanding, shall keep your hearts and minds through Christ Jesus." },
          { text: "When you run out of words, let the Spirit pray.", ref: "Romans 8:26", verse: "the Spirit itself maketh intercession for us with groanings which cannot be uttered" },
          { text: "On the hardest days, remember where God stands.", ref: "Psalm 34:18", verse: "The LORD is nigh unto them that are of a broken heart" },
        ],
      },
    ],
    howToPray: [
      "Write the dates of your cycle down and choose one short prayer for each. On the day itself you may not have the strength to look for words.",
      "Pray with your husband or wife the night before each appointment, even if it is one sentence each.",
      "Ask two or three people you trust to pray. Tell them whether you want to be asked about results, so you do not have to manage their questions.",
      "Pray for the people in the clinic by name when you know them.",
      "Give yourself permission to stop. God hears a tired prayer as well as a long one.",
    ],
    contextTitle: "What the Bible shows about waiting for a child",
    context: "Sarah, Rebekah, Rachel, Hannah and Elisabeth all waited for children, and the Bible does not hide how much it hurt. Hannah wept and could not eat. Isaac was forty when he married Rebekah and sixty when their twins were born, so his prayer for her was not answered in a month. Their stories do not promise that every couple will conceive. They do show that God listens to people who ask Him for a child, and that longing for one is nothing to be ashamed of.\n\nIVF puts that longing on a calendar. There are stages, numbers and phone calls, and each one can lift you or flatten you. That is why this page has a prayer for each stage instead of one prayer for all of it.",
    faqs: [
      { q: "What is a short prayer for a successful embryo transfer?", a: "Lord Jesus, be with us in this room. Let this little life settle, hold and grow strong. Make my body a safe place, and fill my heart with Your peace. Amen." },
      { q: "What Bible verse can I pray for IVF success?", a: "Many people pray 1 Samuel 1:27, For this child I prayed. Psalm 113:9 speaks of a joyful mother of children, and Luke 1:37 says, For with God nothing shall be impossible." },
      { q: "Is it wrong for a Christian to have IVF?", a: "Christians do not all agree. The Catholic Church teaches against IVF, while many Protestant churches accept it, often with care about how many embryos are created and what happens to them. If you are unsure, talk with your pastor or priest and ask your clinic to explain each step before you begin." },
      { q: "If IVF fails, does it mean I did not have enough faith?", a: "No. An IVF cycle can fail for many medical reasons, and most have nothing to do with anything you did. God is not marking your prayers. Psalm 34:18 says He is near to the broken-hearted, and that includes the morning of a negative test." },
    ],
  },

  "prayer-for-stomach-healing": {
    metaDesc: "Prayers for stomach pain, an upset stomach, long-term digestive problems and a stomach tied up with worry, with healing scriptures and the signs that mean you should see a doctor.",
    samplePrayer: "Lord, my stomach hurts and I am tired of it. You made this body and You know what is wrong in it, even when I cannot explain it to anyone. Please ease the pain. Calm what is inflamed, settle what is upset, and heal what is damaged. Let me eat without fear and sleep without waking in pain. If there is something the doctors need to find, let them find it soon, and give them wisdom to treat it well. Show me what my body needs, and help me to look after it. Where worry has settled in my stomach, take the worry too. I trust You with what I feel and with what I do not understand. In Jesus' name, Amen.",
    scripture: [
      { ref: "Jeremiah 17:14", text: "Heal me, O LORD, and I shall be healed; save me, and I shall be saved: for thou art my praise." },
      { ref: "Exodus 23:25", text: "And ye shall serve the LORD your God, and he shall bless thy bread, and thy water; and I will take sickness away from the midst of thee." },
      { ref: "3 John 1:2", text: "Beloved, I wish above all things that thou mayest prosper and be in health, even as thy soul prospereth." },
    ],
    sections: [
      {
        id: "short", nav: "Short prayers", title: "Short prayers for stomach problems",
        prayers: [
          { title: "For stomach pain to go away", text: "Jesus, the pain is here right now. Put Your hand where it hurts. Loosen what is tight, quiet what is burning, and let the pain pass. Stay with me until it does. Amen." },
          { title: "For an upset stomach and diarrhoea", text: "Father, settle my stomach. Stop the cramps and the sickness, keep my body from drying out, and give me back my strength. Let me rest tonight and be well by morning. Amen." },
          { title: "For ulcers, IBS, reflux or Crohn's", text: "Lord, this has gone on for a long time. Heal my digestive system at the root. Give my doctors the right answer and the right treatment, and give me patience on the bad days. Let there be more good days than bad. Amen." },
          { title: "When worry has gone to your stomach", text: "God, my mind is racing and my stomach is in knots. I give You the thing I keep turning over. Slow my breathing. Let Your peace reach my body as well as my thoughts. Amen." },
          { title: "For a child with a tummy ache", text: "Dear Jesus, please make this tummy better. Thank You that You are here and that You love little ones. Help us sleep and wake up well. Amen." },
        ],
      },
      {
        id: "scriptures", nav: "Healing scriptures", title: "Healing scriptures for the stomach",
        points: [
          { text: "Pray this one when you cannot face food. It describes people who could not eat, and what God did.", ref: "Psalm 107:18-20", verse: "He sent his word, and healed them, and delivered them from their destructions." },
          { text: "Thank Him that no part of your body is outside His care.", ref: "Psalm 103:2-3", verse: "Who forgiveth all thine iniquities; who healeth all thy diseases;" },
          { text: "Ask plainly, as David did when he was weak.", ref: "Psalm 6:2", verse: "Have mercy upon me, O LORD; for I am weak: O LORD, heal me" },
          { text: "Give Him what is making you anxious.", ref: "1 Peter 5:7", verse: "Casting all your care upon him; for he careth for you." },
          { text: "Remember what Jesus did wherever He went.", ref: "Matthew 4:23", verse: "healing all manner of sickness and all manner of disease among the people" },
        ],
      },
    ],
    howToPray: [
      "Rest your hand on your stomach, breathe out slowly, and say where it hurts. Be as exact with God as you would be with a doctor.",
      "Pray one of the short prayers above, then read one verse aloud.",
      "Before you eat, thank God for the food and ask Him to let it do you good.",
      "Keep a small note of what you ate, how you felt and what was worrying you. It helps you pray, and it helps your doctor.",
    ],
    contextTitle: "What the Bible says about stomach trouble",
    context: "Stomach trouble is in the Bible. Timothy had it often enough that Paul gave him practical advice in a letter: use a little wine for thy stomach's sake and thine often infirmities (1 Timothy 5:23). Wine was a common remedy in his day. It is worth noticing that Paul, who had seen people healed in answer to prayer, did not tell Timothy that he lacked faith. He told him to look after his stomach.\n\nSo pray, and take the medicine too. See a doctor soon about pain that keeps coming back, weight loss you cannot explain, or trouble swallowing. Get urgent help for sudden severe pain, vomiting blood, black or bloody stools, or a stomach that is hard and very tender.",
    faqs: [
      { q: "What is a good prayer for stomach pain?", a: "Jesus, the pain is here right now. Put Your hand where it hurts. Loosen what is tight, quiet what is burning, and let the pain pass. Stay with me until it does. Amen." },
      { q: "Which Bible verses are good for stomach healing?", a: "Exodus 23:25 speaks of God blessing your bread and water and taking sickness away. Psalm 107:18-20 is about people who could not eat and were healed. Jeremiah 17:14 is a short one to learn by heart: Heal me, O LORD, and I shall be healed." },
      { q: "Can anxiety cause stomach pain?", a: "Yes. The stomach and the brain are closely linked, and worry can bring on cramps, nausea and an upset stomach. Pray about the worry as well as the pain, and tell a doctor if it keeps happening, because both can be treated." },
      { q: "Who is the patron saint of stomach problems?", a: "In Catholic tradition it is Saint Erasmus, also called Saint Elmo. The prayers on this page are spoken to God directly, so Christians of any church can use them." },
    ],
  },

  "new-month-prayer": {
    metaDesc: "A new month prayer with 12 prayer points and Bible verses, plus short prayers for your family, your work and your money, and a blessing to send on the first day of the month.",
    samplePrayer: "Father, thank You for bringing me into a new month. You carried me through the last one, on the days I noticed and the days I did not. I give You this month before it fills up. Go ahead of me into every week of it. Teach me to spend my days on what matters. Bless the work of my hands, provide for my home, and keep my family going out and coming in. Forgive what I got wrong last month and help me not to drag it into this one. Where I need courage, give it. Where I need patience, give that too. Send me to someone who needs help, and let me be quick to say yes. When this month ends, let me be able to say that You were in it. In Jesus' name, Amen.",
    scripture: [
      { ref: "Lamentations 3:22-23", text: "It is of the LORD's mercies that we are not consumed, because his compassions fail not. They are new every morning: great is thy faithfulness." },
      { ref: "Psalm 90:12", text: "So teach us to number our days, that we may apply our hearts unto wisdom." },
      { ref: "Isaiah 43:19", text: "Behold, I will do a new thing; now it shall spring forth; shall ye not know it?" },
    ],
    sections: [
      {
        id: "points", nav: "Prayer points", title: "12 new month prayer points with Bible verses",
        points: [
          { text: "Thank God for last month. Name one thing He did.", ref: "Psalm 68:19", verse: "Blessed be the Lord, who daily loadeth us with benefits" },
          { text: "Ask forgiveness for what you do not want to carry over.", ref: "Lamentations 3:22-23", verse: "They are new every morning: great is thy faithfulness." },
          { text: "Give Him the first day, and the rest will follow it.", ref: "Proverbs 16:3", verse: "Commit thy works unto the LORD, and thy thoughts shall be established." },
          { text: "Ask to be led in the decisions this month holds.", ref: "Psalm 32:8", verse: "I will instruct thee and teach thee in the way which thou shalt go" },
          { text: "Pray for your work and your business.", ref: "Psalm 90:17", verse: "establish thou the work of our hands upon us" },
          { text: "Pray for what your home needs: food, rent, school fees.", ref: "Philippians 4:19", verse: "But my God shall supply all your need according to his riches in glory by Christ Jesus." },
          { text: "Ask for protection on every journey.", ref: "Psalm 121:8", verse: "The LORD shall preserve thy going out and thy coming in" },
          { text: "Pray for health and fresh strength.", ref: "Psalm 103:5", verse: "so that thy youth is renewed like the eagle's" },
          { text: "Ask for courage for the thing you have been putting off.", ref: "Joshua 1:9", verse: "Be strong and of a good courage; be not afraid" },
          { text: "Pray for a door where there has not been one.", ref: "Isaiah 43:19", verse: "I will even make a way in the wilderness, and rivers in the desert." },
          { text: "Ask for joy that does not depend on how the month goes.", ref: "Psalm 90:14", verse: "O satisfy us early with thy mercy; that we may rejoice and be glad all our days." },
          { text: "Trust Him with the end of the month from the start of it.", ref: "Psalm 37:5", verse: "Commit thy way unto the LORD; trust also in him; and he shall bring it to pass." },
        ],
      },
      {
        id: "short", nav: "Short prayers", title: "Short new month prayers to say or send",
        prayers: [
          { title: "A new month blessing to send", text: "Happy new month. May God go before you into every week of it, bless the work of your hands, keep your family safe, and give you peace on the ordinary days as well as the big ones. Amen." },
          { title: "For your family", text: "Father, I place my family in Your hands this month. Keep us healthy, keep us kind to each other, and bring us all home safely each day. Let our house be a place of peace. Amen." },
          { title: "For work and business", text: "Lord, bless my work this month. Give me good ideas, honest customers, fair dealings and the strength to finish what I start. Let what I earn be enough, with something left to share. Amen." },
          { title: "When last month was hard", text: "God, I am coming into this month tired. I do not have much to bring. Thank You that Your mercies are new even when I am not. Carry me through the first week, and then the next one. Amen." },
        ],
      },
    ],
    howToPray: [
      "Pray on the first morning, before you open your phone.",
      "Look at the calendar for the month and pray over the dates that matter: the interview, the exam, the birthday, the bill.",
      "Take one prayer point every two or three days, so the twelve last you the month.",
      "Write one request down and date it. Read it again on the last day of the month.",
    ],
    contextTitle: "New months in the Bible",
    context: "Israel's calendar followed the moon, and each new month was marked before God. Numbers 10:10 tells the priests to blow the trumpets in the beginnings of your months, as a memorial before the Lord. When God brought His people out of Egypt He also reset their calendar: This month shall be unto you the beginning of months (Exodus 12:2). Their year now started with the night He rescued them.\n\nChristians are not commanded to keep new moons, and there is no special power in the first of the month. It is simply a good place to stop, look back with thanks, and hand the next few weeks to God before they fill up by themselves.",
    faqs: [
      { q: "What is a good prayer for a new month?", a: "Thank God for the month that has ended, ask Him to go ahead of you into the new one, and pray for your family, your work, your health and the decisions you can already see coming. The prayer at the top of this page does this and takes about a minute." },
      { q: "What is the best Bible verse for a new month?", a: "Lamentations 3:22-23 is the one most people choose: They are new every morning: great is thy faithfulness. Isaiah 43:19, Psalm 90:12 and Psalm 65:11 are also good to pray over a new month." },
      { q: "What are good prayer points for a new month?", a: "Thanksgiving, forgiveness, guidance, work, provision, safe travel, health, courage, new openings, joy and trust. All twelve on this page have a verse beside them, so you can use them alone, in a family prayer or in a church meeting." },
      { q: "Can I pray a new month prayer after the first day?", a: "Yes. The date is only a reminder. Pray it on whatever day you remember, and begin from there." },
    ],
  },

  "prayer-for-house-warming": {
    metaDesc: "Housewarming prayers to bless a new home: one to read aloud with guests, a short one, a blessing for each room, and Bible verses for a new house.",
    samplePrayer: "Lord, thank You for this home. Thank You for the years, the work and the people it took to get here. We dedicate this house to You today. Come and live here with us. Let there be peace in these rooms, honest words at this table and real rest in these beds. Bless everyone who lives here, and give them patience with one another. Bless everyone who comes through this door, and let them leave lighter than they came. Keep this house from fire, from theft and from every kind of evil. Provide for all it will need. When there is joy here, let us remember to thank You, and when there is trouble, let us remember to call on You. As for us and our house, we will serve the Lord. In Jesus' name, Amen.",
    scripture: [
      { ref: "Joshua 24:15", text: "but as for me and my house, we will serve the LORD" },
      { ref: "Psalm 127:1", text: "Except the LORD build the house, they labour in vain that build it" },
      { ref: "2 Samuel 7:29", text: "with thy blessing let the house of thy servant be blessed for ever" },
    ],
    sections: [
      {
        id: "short", nav: "Short prayers", title: "Short prayers for a new home",
        prayers: [
          { title: "One to say in under a minute", text: "Father, bless this new home and everyone who will live in it. Fill it with peace, keep it safe, and let love be easy to find here. Be the first guest we welcome and the one who never leaves. Amen." },
          { title: "Before the housewarming meal", text: "Lord, thank You for this house, this food and these friends. Bless the hands that cooked and the people who came. Let this be the first of many good meals at this table. Amen." },
          { title: "For friends to pray over the owners", text: "God, we ask You to bless our friends in their new home. Give them happy mornings, quiet nights and enough for every need. Let their children, their guests and their neighbours all find kindness here. Amen." },
          { title: "For the first night, on your own", text: "Father, it is quiet and everything is still in boxes. Thank You for a door that locks and a place to sleep. Make this feel like home. I am not alone here, because You are with me. Amen." },
        ],
      },
      {
        id: "rooms", nav: "Room by room", title: "A blessing for each room",
        intro: "Walk through the house together. Someone reads the line and someone else reads the verse.",
        points: [
          { text: "At the front door: bless everyone who comes in and everyone who goes out.", ref: "Luke 10:5", verse: "Peace be to this house." },
          { text: "In the living room: let there be laughter here, and let us listen to one another.", ref: "Psalm 122:7", verse: "Peace be within thy walls, and prosperity within thy palaces." },
          { text: "In the kitchen: let there always be enough, and someone to share it with.", ref: "Acts 2:46", verse: "did eat their meat with gladness and singleness of heart" },
          { text: "In the bedrooms: give rest to everyone who sleeps here.", ref: "Isaiah 32:18", verse: "And my people shall dwell in a peaceable habitation, and in sure dwellings, and in quiet resting places;" },
          { text: "In the children's room: let them grow up knowing they are loved.", ref: "Psalm 128:3", verse: "thy children like olive plants round about thy table" },
          { text: "In the guest room, or by the sofa bed: make us glad to have people stay.", ref: "Hebrews 13:2", verse: "Be not forgetful to entertain strangers: for thereby some have entertained angels unawares." },
        ],
      },
    ],
    howToPray: [
      "Choose the moment. Just before the food works well, when everyone has arrived and nobody is eating yet.",
      "Ask one person to read a verse and one to pray. The owners can close with a sentence of thanks.",
      "If you have time, walk through the rooms with the short blessings above.",
      "Write a verse on a card and keep it by the door, as a reminder of the day.",
    ],
    contextTitle: "Why people bless a new house",
    context: "People in the Bible marked their homes as God's. Israel was told to write His words upon the posts of thy house, and on thy gates (Deuteronomy 6:9). When Jesus sent His disciples out, He told them that the first thing to say at any door was Peace be to this house (Luke 10:5). A housewarming prayer does the same two things. It says who the home belongs to, and it asks for peace on the people in it.\n\nYou do not need a pastor or a priest to do it, though you may like to invite one. You do not need oil, salt or a special day. A few people, a verse and an honest prayer are enough, whether it is a house you built, a flat you rent or one room.",
    faqs: [
      { q: "What do you say when blessing a new home?", a: "Thank God for the house, ask Him to live there with the family, and pray for peace, safety and provision. A short one: Father, bless this new home and everyone who will live in it. Fill it with peace, keep it safe, and let love be easy to find here. Amen." },
      { q: "What Bible verse is good for a housewarming?", a: "Joshua 24:15 is the favourite: as for me and my house, we will serve the LORD. Psalm 127:1, Psalm 122:7 and Numbers 6:24-26 also read well aloud and fit on a card or a gift." },
      { q: "Who should pray at a housewarming?", a: "Anyone. It is often the head of the home, a parent, a pastor or a close friend. If you are shy about praying aloud, read the prayer from this page. Nobody will mind." },
      { q: "Can I bless a rented flat?", a: "Yes. The prayer is for the people who live there and what happens there, and that is the same whether you own it or not." },
    ],
  },

  "prayer-for-eyes-healing": {
    metaDesc: "Prayers for eye healing: for failing eyesight, eye infections, cataract or eye surgery, and glaucoma, with healing scriptures and the stories of the blind people Jesus healed.",
    samplePrayer: "Lord Jesus, You stopped for blind people when others told them to be quiet. I bring You my eyes. You know how much I see and how much I have lost. Please heal them. Clear what is cloudy, calm what is inflamed, and protect the sight I still have. Give my doctors skill, and let the drops, the glasses or the operation do their work. When I am afraid of what is coming, sit with me in that fear. Let me see the faces of the people I love. Thank You for every colour and every morning I have already seen. And whatever happens to my eyesight, let me not lose sight of You. In Jesus' name, Amen.",
    scripture: [
      { ref: "Psalm 146:8", text: "The LORD openeth the eyes of the blind: the LORD raiseth them that are bowed down" },
      { ref: "Mark 10:51", text: "What wilt thou that I should do unto thee? The blind man said unto him, Lord, that I might receive my sight." },
      { ref: "Isaiah 35:5", text: "Then the eyes of the blind shall be opened, and the ears of the deaf shall be unstopped." },
    ],
    sections: [
      {
        id: "short", nav: "Short prayers", title: "Short prayers for your eyes",
        prayers: [
          { title: "For better eyesight", text: "Father, my sight is not what it was. Strengthen my eyes and slow down what is getting worse. Help me to read, to drive safely and to do my work. Thank You for the sight I have today. Amen." },
          { title: "For an eye infection", text: "Lord, my eyes are red and sore. Clear this infection, take away the pain and the swelling, and let the treatment work quickly. Keep it from spreading to anyone else at home. Amen." },
          { title: "Before eye surgery", text: "God, I am nervous about anyone touching my eyes. Steady the surgeon's hands and steady my heart. Let everything go as it should, and let me heal without trouble. Hold my hand while I lie still. Amen." },
          { title: "For glaucoma or macular disease", text: "Lord, this is slow and I cannot stop it on my own. Protect what I can still see. Help me to keep up the treatment on the days I am tired of it, and give me courage for each check-up. Amen." },
          { title: "For someone who is losing their sight", text: "Father, be close to them as things grow dim. Give them good help, patient people and the confidence to keep living fully. Let them know they are not a burden. Amen." },
        ],
      },
      {
        id: "stories", nav: "Healing scriptures", title: "Healing scriptures for eyesight",
        points: [
          { text: "Two blind men followed Jesus and asked for mercy. Pray it as they did, with the faith you have.", ref: "Matthew 9:29-30", verse: "According to your faith be it unto you. And their eyes were opened" },
          { text: "One man was healed in two stages. At first people looked to him like trees walking. Do not lose heart if healing is slow.", ref: "Mark 8:25", verse: "After that he put his hands again upon his eyes, and made him look up: and he was restored, and saw every man clearly." },
          { text: "Jesus healed because He cared. Ask Him for that same kindness.", ref: "Matthew 20:34", verse: "So Jesus had compassion on them, and touched their eyes" },
          { text: "A man born blind washed as he was told, and came back seeing.", ref: "John 9:25", verse: "one thing I know, that, whereas I was blind, now I see" },
          { text: "Pray for the kind of sight that does not depend on your eyes.", ref: "Ephesians 1:18", verse: "The eyes of your understanding being enlightened" },
        ],
      },
    ],
    howToPray: [
      "Close your eyes and rest them for a minute before you begin. It is prayer and it is good for them.",
      "Answer the question Jesus asked blind Bartimaeus: What wilt thou that I should do unto thee? Tell Him exactly.",
      "If reading is hard, use the Listen button on the prayer above, or ask someone to read a verse to you.",
      "Pray when you put in your drops. It ties the prayer to something you already do each day.",
    ],
    contextTitle: "Jesus and people who could not see",
    context: "The Gospels tell of Jesus giving sight to blind people again and again, and no two stories are the same. He touched the eyes of two men in a house. He put mud on one man's eyes and sent him to wash. He laid hands on another man twice. Blind Bartimaeus only had to ask. There was never one method, so there is no special formula for you to get right either.\n\nPrayer and eye care belong together. Many eye diseases can be slowed or treated when they are found early, so keep your check-ups. Get help the same day for sudden loss of vision, a shadow or curtain across your sight, sudden flashes and new floaters, or a painful red eye.",
    faqs: [
      { q: "What is a good prayer for eyesight?", a: "Father, my sight is not what it was. Strengthen my eyes and slow down what is getting worse. Thank You for the sight I have today. Amen. The longer prayer at the top of this page is for eye disease, infection or surgery." },
      { q: "What are the healing scriptures for eyes?", a: "Psalm 146:8, Isaiah 35:5, Matthew 9:29-30, Matthew 20:34, Mark 8:25, Mark 10:51 and John 9:25. All seven are on this page, and each one links to the verse so you can read more of it." },
      { q: "Who is the patron saint of eyes?", a: "Saint Lucy, a Christian who was martyred in Sicily in about the year 304. Catholics remember her on 13 December and often ask for her prayers for their eyes. The prayers on this page are spoken to God directly." },
      { q: "Should I stop my eye drops while I pray for healing?", a: "No. Keep using them unless your doctor tells you to stop. With glaucoma in particular, sight that is lost cannot usually be brought back, and the drops protect what you have." },
    ],
  },

  "home-protection": {
    metaDesc: "Powerful prayers to protect your home and family from evil: one for the whole house, short ones for the front door, night time and travel, and the Bible verses to pray over your home.",
    samplePrayer: "Father, I put this house and everyone in it under Your care. You do not sleep, so tonight we can. Set Your angels around this home. Guard the doors, the windows and the people behind them. Keep out every evil thing: violence, theft, fire, sickness and fear. Where there has been anger in these rooms, bring peace. Where something dark has been allowed in, through what we watched, said or did, forgive us and make us clean. Watch over my family when they go out, and bring each one home. Let anyone who comes here meaning harm turn away, and let anyone who comes in need find help. We trust in Your name and not in our locks. This house belongs to You. In Jesus' name, Amen.",
    scripture: [
      { ref: "Psalm 91:10-11", text: "There shall no evil befall thee, neither shall any plague come nigh thy dwelling. For he shall give his angels charge over thee, to keep thee in all thy ways." },
      { ref: "2 Thessalonians 3:3", text: "But the Lord is faithful, who shall stablish you, and keep you from evil." },
      { ref: "Proverbs 3:33", text: "he blesseth the habitation of the just" },
    ],
    sections: [
      {
        id: "short", nav: "Short prayers", title: "Short prayers to protect your home",
        prayers: [
          { title: "At the front door", text: "Lord, stand at this door. Let peace come in and let evil stay out. Bless everyone who crosses this step today, and bring my family back through it safely. Amen." },
          { title: "Before you sleep", text: "Father, the doors are locked and the lights are off. Now I leave the watching to You. Keep every person in this house safe until morning, and keep fear out of our dreams. Amen." },
          { title: "When you are home alone and afraid", text: "Jesus, every noise sounds bigger tonight. Be with me in this room. Calm my heart, keep this house safe, and let me sleep. I am not alone, because You are here. Amen." },
          { title: "When the house has felt heavy", text: "Lord, there has been too much arguing and sadness here. Clear the air. Forgive us for what we have said to each other. Fill these rooms with Your Spirit and make this a peaceful house again. Amen." },
          { title: "When you leave the house empty", text: "God, we are going away and leaving this home with You. Keep it from thieves, from fire and from flood, and bring us back to find it as we left it. Amen." },
        ],
      },
      {
        id: "verses", nav: "Bible verses", title: "Bible verses to protect your home from evil",
        points: [
          { text: "Remember who is on watch tonight.", ref: "Psalm 121:4", verse: "Behold, he that keepeth Israel shall neither slumber nor sleep." },
          { text: "Ask for the angels God promises to those who fear Him.", ref: "Psalm 34:7", verse: "The angel of the LORD encampeth round about them that fear him, and delivereth them." },
          { text: "Pray a hedge around your house, as God set one around Job's.", ref: "Job 1:10", verse: "Hast not thou made an hedge about him, and about his house, and about all that he hath on every side?" },
          { text: "Pray for His fire around you and His glory inside.", ref: "Zechariah 2:5", verse: "For I, saith the LORD, will be unto her a wall of fire round about, and will be the glory in the midst of her." },
          { text: "Submit your house to God first, then stand your ground.", ref: "James 4:7", verse: "Resist the devil, and he will flee from you." },
          { text: "Run to His name when you are frightened.", ref: "Proverbs 18:10", verse: "The name of the LORD is a strong tower: the righteous runneth into it, and is safe." },
          { text: "Finish by lying down in peace.", ref: "Psalm 4:8", verse: "I will both lay me down in peace, and sleep: for thou, LORD, only makest me dwell in safety." },
        ],
      },
    ],
    howToPray: [
      "Start at the front door. Rest your hand on the frame and pray the first short prayer.",
      "Walk through each room and name the person who sleeps or works there.",
      "Read Psalm 91 aloud. It takes about two minutes.",
      "Take out anything you know should not be in the house, and make peace with anyone you are fighting with under that roof.",
      "Then lock the doors as well. Praying and being careful go together.",
    ],
    contextTitle: "Where the Bible speaks of guarding a house",
    context: "The best known story is the first Passover. Israel marked the doorposts with the blood of a lamb, and God said, when I see the blood, I will pass over you (Exodus 12:13). Christians see Jesus in that lamb, and it is why many people pray the blood of Jesus over their doors. Nothing is painted on the house today. It is a way of saying that this family trusts in what Christ has done.\n\nPsalm 91 is the other passage people reach for, because it names the fears of a household one by one: the terror by night, the arrow by day, sickness and danger. It begins with where a person lives, in the secret place of the most High. The protection in the psalm comes from staying close to God. It does not work like a charm.",
    faqs: [
      { q: "What is a powerful prayer to keep evil away from your home?", a: "Lord, stand at this door. Let peace come in and let evil stay out. Bless everyone who crosses this step today, and bring my family back through it safely. Amen. For a longer one, pray the main prayer on this page with Psalm 91." },
      { q: "Which psalm protects the home?", a: "Psalm 91 is the one most people pray, especially verse 10: There shall no evil befall thee, neither shall any plague come nigh thy dwelling. Psalm 121 and Psalm 127 also speak of God keeping His people and their houses." },
      { q: "Do I need holy water or anointing oil?", a: "No. Some churches use them as signs of blessing, and you may do so if that is your tradition. The Bible does not require either to pray over a house. What matters is the God you are praying to." },
      { q: "How often should I pray over my home?", a: "As often as you like. Many families pray at the door in the morning and again before bed. It is also good to pray when you move in, after a frightening event, or when there has been trouble in the house." },
    ],
  },

  "safe-delivery": {
    seoTitle: "Prayer for Safe Labor and Delivery of Baby and Mother",
    metaDesc: "Prayers for a safe delivery of baby and mother: for the last weeks, for labor, for a C-section, and one for a husband, mother or friend to pray, with Bible verses for childbirth.",
    samplePrayer: "Father, the time is close, and we give this birth to You. You formed this baby in secret and You know the day and the hour. Keep mother and child safe. Give her strength for each contraction and rest in between. Let the baby come well, breathe well and cry out loud. Guide the midwives, nurses and doctors, and help them to see quickly if anything is wrong. If plans have to change, keep us calm and make the next step clear. Take away the fear that comes at night. Let the room be full of Your peace. And when it is over, put this child safely into loving arms. We will remember to thank You. In Jesus' name, Amen.",
    scripture: [
      { ref: "Isaiah 41:10", text: "Fear thou not; for I am with thee: be not dismayed; for I am thy God: I will strengthen thee; yea, I will help thee" },
      { ref: "Psalm 22:9-10", text: "But thou art he that took me out of the womb" },
      { ref: "John 16:21", text: "as soon as she is delivered of the child, she remembereth no more the anguish, for joy that a man is born into the world" },
    ],
    sections: [
      {
        id: "short", nav: "Short prayers", title: "Short prayers for labor and delivery",
        prayers: [
          { title: "To say between contractions", text: "Jesus, be with me in this one. Give me strength, then give me rest. Bring my baby safely. Amen." },
          { title: "For the last weeks of pregnancy", text: "Lord, I am tired and I am ready. Keep my baby growing well and in the right position. Let labor start at the right time. Quiet my mind at night, and help me trust You with a day I cannot plan. Amen." },
          { title: "Before a C-section", text: "Father, this is how my baby will come, and I give it to You. Guide the surgeon and everyone in the room. Keep me calm and awake to the joy of it. Heal me well afterwards. Amen." },
          { title: "For a husband or partner to pray", text: "God, I feel helpless watching this. Give her the strength I cannot give her. Help me to stay calm, hold her hand and say the right things. Keep them both safe. Amen." },
          { title: "For someone in labor right now", text: "Lord, she is in labor as I pray. Be in that room. Ease her pain, steady her heart, and bring mother and baby through safely. Let us hear good news. Amen." },
          { title: "After the birth", text: "Thank You, Father, for this child and for bringing them both through. Help mother and baby to heal, feed and rest. Let this little one grow up knowing You. Amen." },
        ],
      },
      {
        id: "verses", nav: "Bible verses", title: "Bible verses for childbirth",
        points: [
          { text: "God finishes what He begins.", ref: "Isaiah 66:9", verse: "Shall I bring to the birth, and not cause to bring forth? saith the LORD" },
          { text: "A verse to breathe with, one half in and one half out.", ref: "Isaiah 26:3", verse: "Thou wilt keep him in perfect peace, whose mind is stayed on thee" },
          { text: "For the moment it feels too much.", ref: "Isaiah 43:2", verse: "When thou passest through the waters, I will be with thee" },
          { text: "He is gentle with mothers.", ref: "Isaiah 40:11", verse: "and shall gently lead those that are with young" },
          { text: "For the people waiting outside.", ref: "Psalm 46:5", verse: "God is in the midst of her; she shall not be moved: God shall help her, and that right early." },
          { text: "A picture of the moment you are waiting for.", ref: "Luke 1:57", verse: "Now Elisabeth's full time came that she should be delivered; and she brought forth a son." },
        ],
      },
    ],
    howToPray: [
      "Copy one short prayer and one verse onto a card and pack it in the hospital bag.",
      "Tell your birth partner which verse you want to hear. In labor you may not be able to ask.",
      "Pray for the staff on shift by name when you meet them.",
      "Ask one friend to be the person who tells others to pray, so your own phone can stay quiet.",
    ],
    contextTitle: "Praying for a birth",
    context: "The Bible is honest that birth is hard. Jesus Himself used it as a picture of pain that turns into joy: as soon as she is delivered of the child, she remembereth no more the anguish (John 16:21). It is also full of women who helped each other through it, from the Hebrew midwives Shiphrah and Puah to the neighbours who came to celebrate with Elisabeth.\n\nPraying for a safe delivery does not mean praying for only one kind of delivery. A C-section, an epidural or an induction can be how God brings your baby to you safely. Call your midwife or hospital straight away if you are bleeding, if your baby is moving less than usual, if your waters break, or if you have a bad headache with changes in your sight.",
    faqs: [
      { q: "What is a short prayer for labor and delivery?", a: "Jesus, be with me in this one. Give me strength, then give me rest. Bring my baby safely. Amen. It is short enough to say between contractions." },
      { q: "What Bible verse is good for a safe delivery?", a: "Isaiah 41:10 is the one many mothers take in with them: Fear thou not; for I am with thee. Isaiah 66:9, Isaiah 26:3 and Psalm 46:5 are also often prayed during childbirth." },
      { q: "What can I pray for someone who is in labor?", a: "Lord, she is in labor as I pray. Be in that room. Ease her pain, steady her heart, and bring mother and baby through safely. Let us hear good news. Amen. You can send it to her partner instead of her, so she does not need to look at a phone." },
      { q: "Does needing pain relief or a C-section mean my prayer failed?", a: "No. You prayed for a safe birth, and these are ways that doctors and midwives keep mothers and babies safe. Thank God for them." },
    ],
  },

  "prayer-for-land-and-property": {
    metaDesc: "Prayers for land and property: for buying, for a deal or title deed, for selling land or a house, for a land dispute, and to dedicate land to God, with Bible verses for each.",
    samplePrayer: "Lord, the earth is Yours and everything in it. I am asking You for a piece of it to care for. You know why I want this land: a home for my family, honest work, something to leave to my children. Lead me to the right place at the right price. Give me patience to save and wisdom to check. Bring hidden problems into the light before I sign anything. Keep me from fraud, from debt I cannot carry and from grabbing what belongs to someone else. Let the papers be clean and the sellers be truthful, and let me be truthful too. If this one is not for me, close the door early and help me not to resent it. When You do give me land, let me use it well and share what it brings. In Jesus' name, Amen.",
    scripture: [
      { ref: "Psalm 24:1", text: "The earth is the LORD's, and the fulness thereof; the world, and they that dwell therein." },
      { ref: "Genesis 13:17", text: "Arise, walk through the land in the length of it and in the breadth of it; for I will give it unto thee." },
      { ref: "Isaiah 65:21", text: "And they shall build houses, and inhabit them; and they shall plant vineyards, and eat the fruit of them." },
    ],
    sections: [
      {
        id: "short", nav: "Short prayers", title: "Prayers for buying, selling and keeping land",
        prayers: [
          { title: "Before you buy", text: "Father, before I pay for this land, show me what I need to know. Let the title be good, the boundaries be clear and the price be fair. Give me peace to go ahead, or the sense to walk away. Amen." },
          { title: "To sell land or a house", text: "Lord, this has been on the market a long time. Bring the right buyer, someone who will be glad of it. Let the price be fair to both of us and the sale go through without trouble. Amen." },
          { title: "For a land dispute", text: "God of justice, You see where the boundary really is. Bring out the truth. Keep us from violence and lies. Give wisdom to the people who will decide, and make peace possible between us afterwards. Amen." },
          { title: "To dedicate land to God", text: "Lord, we stand on this ground and give it back to You. Bless what is built here and what is planted here. Let no one be cheated or hurt on it. Let it feed people, shelter people and bring You honour. Amen." },
          { title: "For a home of your own", text: "Father, I am tired of moving. I am asking You for a door that is mine. Help me to save, open the way, and give me contentment while I wait. Amen." },
          { title: "For the place where you live", text: "Lord, I pray for this town and this land. Heal what is broken here. Give us good leaders, safe streets, rain and honest work, and make me part of the answer. Amen." },
        ],
      },
      {
        id: "verses", nav: "Bible verses", title: "Bible verses about land and property",
        points: [
          { text: "Ask God to make room for you, as He did for Isaac after two quarrels over wells.", ref: "Genesis 26:22", verse: "For now the LORD hath made room for us, and we shall be fruitful in the land." },
          { text: "Pray over the signing. Jeremiah's deed was written, sealed and witnessed.", ref: "Jeremiah 32:44", verse: "Men shall buy fields for money, and subscribe evidences, and seal them, and take witnesses" },
          { text: "Count the cost before you start to build.", ref: "Luke 14:28", verse: "sitteth not down first, and counteth the cost, whether he have sufficient to finish it?" },
          { text: "Respect the boundary, and ask that yours be respected.", ref: "Proverbs 22:28", verse: "Remove not the ancient landmark, which thy fathers have set." },
          { text: "Pray for the land where you live, even if it is not where you want to stay.", ref: "Jeremiah 29:7", verse: "And seek the peace of the city" },
          { text: "Pray with a humble heart for the healing of your country.", ref: "2 Chronicles 7:14", verse: "then will I hear from heaven, and will forgive their sin, and will heal their land" },
        ],
      },
    ],
    howToPray: [
      "If you can, walk the land. Abraham was told to walk through his, and you will notice things on foot that a photograph hides.",
      "Pray before each step and not only at the end: the viewing, the offer, the survey, the signing.",
      "Check the title at the land registry and use a lawyer you chose yourself. Asking God for wisdom includes using it.",
      "Thank Him on the day it is settled, and decide then how the land will bless someone else.",
    ],
    contextTitle: "Land in the Bible",
    context: "Land runs all through the Bible, and often in practical ways. Abraham was promised a whole country, but the first piece of it he owned was a burial field that he paid for in full, in front of witnesses (Genesis 23). Jeremiah bought a field while Jerusalem was under siege, had the deed signed and sealed, and stored it in a clay jar to last, because God had said that houses and fields and vineyards shall be possessed again in this land (Jeremiah 32:15).\n\nThere is a warning there too. King Ahab wanted Naboth's vineyard, and took it by lies and murder. God did not overlook it. So it is right to ask God for land, and it is also right to ask Him to keep the way you get it clean. Joshua 1:3 is often quoted over property, but it was a promise to Israel at a particular time. It gives courage. It does not give anyone the right to a neighbour's plot.",
    faqs: [
      { q: "What Bible verse can I pray for land?", a: "Genesis 13:17, Genesis 26:22, Psalm 24:1 and Isaiah 65:21 are good places to begin. For the sale itself, Jeremiah 32:44 speaks of fields bought for money, with the papers signed, sealed and witnessed." },
      { q: "What is a prayer to sell land quickly?", a: "Lord, this has been on the market a long time. Bring the right buyer, someone who will be glad of it. Let the price be fair to both of us and the sale go through without trouble. Amen." },
      { q: "How do you dedicate land to God?", a: "Stand on it, thank Him for it, and tell Him what you hope it will be used for. Read a verse such as Psalm 24:1, pray for the people who will live or work there, and ask for His blessing. Your family or church can join you." },
      { q: "How should I pray about a land dispute?", a: "Pray for the truth to come out, for calm, and for a fair decision. Then gather your documents and get legal advice. Isaac moved on twice from wells that others claimed, and God gave him a place with room (Genesis 26:20-22), so ask too whether this is one to fight." },
    ],
  },

  "prayer-for-skin-healing": {
    seoTitle: "Prayer for Skin Healing: Eczema, Acne and Itching",
    metaDesc: "Prayers for skin healing: for eczema, psoriasis, acne, itching, a wound that will not close, and a child with sore skin, with Bible verses and kind words for how you see yourself.",
    samplePrayer: "Lord Jesus, You touched people whose skin made others step back. I bring You mine. You know how it itches, burns or hurts, and You know how it feels when people stare. Please heal it. Calm the redness, close what is open, and let new skin grow. Lead me to the right treatment and help me to keep at it. Let me sleep through the night without scratching. Heal the other hurt as well, the one that makes me want to hide. Remind me that You look at the heart, and that You are not embarrassed by me. Give me clear skin if You will, and give me peace while I wait. In Jesus' name, Amen.",
    scripture: [
      { ref: "Mark 1:40-41", text: "And Jesus, moved with compassion, put forth his hand, and touched him, and saith unto him, I will; be thou clean." },
      { ref: "2 Kings 5:14", text: "and his flesh came again like unto the flesh of a little child, and he was clean" },
      { ref: "Psalm 103:3", text: "Who forgiveth all thine iniquities; who healeth all thy diseases;" },
    ],
    sections: [
      {
        id: "short", nav: "Short prayers", title: "Short prayers for skin problems",
        prayers: [
          { title: "For itchy skin", text: "Father, this itching is wearing me out. Cool my skin and quiet it. Help me not to scratch, show me what is setting it off, and give me a full night's sleep. Amen." },
          { title: "For eczema or psoriasis", text: "Lord, this comes and goes and comes back again. Break the cycle. Calm my skin from the inside, let the treatment work, and give me patience with my own body. Amen." },
          { title: "For acne and clear skin", text: "God, I know it is only skin, but it does not feel small to me. Clear my face, and clear away the shame that came with it. Help me look people in the eye today. Amen." },
          { title: "For a wound or pressure sore", text: "Lord, this wound has been open too long. Keep infection out. Bring blood and life to it, and let it close a little more each day. Bless the hands that change the dressing. Amen." },
          { title: "For a child with sore skin", text: "Jesus, You love this little one. Soothe their skin, stop the itching, and let them sleep. Give us patience with the creams and the crying, and let them grow out of it soon. Amen." },
        ],
      },
      {
        id: "verses", nav: "Bible verses", title: "Bible verses about skin and healing",
        points: [
          { text: "Ask Him as the leper asked. Jesus answered with two words: I will.", ref: "Matthew 8:2-3", verse: "Lord, if thou wilt, thou canst make me clean." },
          { text: "Ten men called out from a distance. You can call from wherever you are.", ref: "Luke 17:13", verse: "Jesus, Master, have mercy on us." },
          { text: "On the days you feel ugly, remember where God looks.", ref: "1 Samuel 16:7", verse: "for man looketh on the outward appearance, but the LORD looketh on the heart" },
          { text: "Thank Him for the body you have, even while you ask Him to heal it.", ref: "Psalm 139:14", verse: "I will praise thee; for I am fearfully and wonderfully made" },
          { text: "Pray for the part of you that skin cannot touch.", ref: "2 Corinthians 4:16", verse: "though our outward man perish, yet the inward man is renewed day by day" },
        ],
      },
    ],
    howToPray: [
      "Pray while you put on your cream or change a dressing. It turns a chore into a quiet minute with God.",
      "Be honest about how it makes you feel, as well as how it looks.",
      "Pray in front of the mirror once this week and thank God for one thing you see.",
      "Tell one trusted person how much it bothers you, and ask them to pray too.",
    ],
    contextTitle: "Skin disease in the Bible",
    context: "Skin disease in Bible times did more than hurt. It could put a person outside the town, away from family and worship. That is why it matters so much that Jesus touched the leper before he was clean (Mark 1:41). He could have healed him with a word. He chose to touch someone whom others kept away from.\n\nJob knew it too. He said, my skin is broken, and become loathsome (Job 7:5). King Hezekiah had a boil that nearly killed him, and Isaiah told his servants to put a poultice of figs on it (Isaiah 38:21), so there was prayer and there was treatment. Do the same. See a doctor about a mole that changes, a sore that does not heal, or skin that is hot, spreading and painful, especially if you have a fever.",
    faqs: [
      { q: "What is a good prayer for skin healing?", a: "Lord Jesus, You touched people whose skin made others step back. I bring You mine. Calm the redness, close what is open, and let new skin grow. Amen. There are shorter prayers on this page for itching, eczema, acne and wounds." },
      { q: "Are there Bible verses for clear skin?", a: "The Bible does not speak about acne, but 2 Kings 5:14 describes Naaman's skin being made like a little child's, and Mark 1:41 shows Jesus healing a leper with a touch. For how you see yourself, pray Psalm 139:14 and 1 Samuel 16:7." },
      { q: "Who is the patron saint of skin diseases?", a: "Saint Bartholomew, one of the twelve apostles, is the one Catholics most often turn to for skin problems. His feast day is 24 August. The prayers on this page are spoken to God directly." },
      { q: "Is skin disease a punishment from God?", a: "No. Job was a good man and he was covered in sores. When Jesus met people with skin disease He did not accuse them. He healed them. Eczema, psoriasis and acne are medical conditions, and you can ask for help without shame." },
    ],
  },

  "stroke": {
    seoTitle: "Prayer for Stroke Recovery and Healing",
    metaDesc: "Prayers for someone who has had a stroke: for the hospital, for speech, for movement, for the family and for the long months of recovery, with healing scriptures and words of encouragement.",
    samplePrayer: "Father, a stroke has changed everything in a moment, and we need You. Be with the one we love in that bed. Protect the brain from any more harm. Bring back what has been lost: words, movement, balance, memory and strength. Give the doctors and therapists wisdom, and give them time and patience as well. On the days when nothing seems to change, keep hope alive. On the days when a finger moves or a word comes, let us see it and thank You. Take away fear of another stroke. Give the family rest, help and kindness toward each other. You hold this life, and You have not let go. In Jesus' name, Amen.",
    scripture: [
      { ref: "Jeremiah 30:17", text: "For I will restore health unto thee, and I will heal thee of thy wounds, saith the LORD" },
      { ref: "Isaiah 40:29", text: "He giveth power to the faint; and to them that have no might he increaseth strength." },
      { ref: "Psalm 41:3", text: "The LORD will strengthen him upon the bed of languishing" },
    ],
    sections: [
      {
        id: "short", nav: "Short prayers", title: "Short prayers for a stroke patient",
        prayers: [
          { title: "In the hospital, in the first days", text: "Lord, stay beside this bed. Stop the damage, protect the brain and steady the heart. Guide every decision the doctors make today. Let them hear our voices and know they are not alone. Amen." },
          { title: "For speech to come back", text: "God, the words are there and they will not come out. Loosen the tongue. Bring back one word, and then another. Give patience to the one trying to speak and to those of us listening. Amen." },
          { title: "For movement in an arm or leg", text: "Father, wake up what has gone still. Let strength return to this hand, this arm and this leg. Bless each exercise, even the ones that seem to do nothing. Amen." },
          { title: "For the stroke survivor to pray", text: "Jesus, I am angry and I am tired, and my body does not listen to me. Help me to do today's small thing. Remind me that I am still myself, and that I am still Yours. Amen." },
          { title: "For the person caring for them", text: "Lord, I am holding a lot. Give me sleep, good help and a gentle voice. Forgive me when I run out of patience. Show me who I can ask, and make me willing to ask. Amen." },
        ],
      },
      {
        id: "scriptures", nav: "Healing scriptures", title: "Healing scriptures for stroke recovery",
        points: [
          { text: "Bring the person to Jesus, as four friends once carried a paralysed man to Him.", ref: "Mark 2:12", verse: "And immediately he arose, took up the bed, and went forth before them all" },
          { text: "Aeneas had been in bed for eight years. Do not decide that it is too late.", ref: "Acts 9:34", verse: "Aeneas, Jesus Christ maketh thee whole: arise, and make thy bed." },
          { text: "Celebrate the little gains. A step or a spoon lifted is worth thanking God for.", ref: "Zechariah 4:10", verse: "For who hath despised the day of small things?" },
          { text: "For speech, pray what God told Moses.", ref: "Exodus 4:12", verse: "I will be with thy mouth, and teach thee what thou shalt say" },
          { text: "For the days when heart and body both fail.", ref: "Psalm 73:26", verse: "My flesh and my heart faileth: but God is the strength of my heart, and my portion for ever." },
          { text: "For an older person who is afraid of being a burden.", ref: "Isaiah 46:4", verse: "even to hoar hairs will I carry you" },
        ],
      },
      {
        id: "encourage", nav: "What to say", title: "Words of encouragement to send",
        prayers: [
          { title: "To the person recovering", text: "I am praying for you today, and not only for the big things. I am asking God for one small good thing before tonight. There is no rush. I will still be here next month. Isaiah 40:29." },
          { title: "To their husband, wife or children", text: "You are doing a hard thing well. I am praying for sleep and good news. I am bringing dinner on Thursday, and you do not have to talk." },
        ],
      },
    ],
    howToPray: [
      "Pray aloud at the bedside, slowly and in short sentences. Someone who cannot answer may still hear and understand you.",
      "Hold the weaker hand while you pray, if the nurses say that is fine.",
      "Choose one thing each week to pray for, such as swallowing, a word or standing, and write down what happens.",
      "Say the Lord's Prayer or sing a hymn they know well. Familiar words sometimes come back when others do not.",
      "Keep praying after the first months, when the visitors stop.",
    ],
    contextTitle: "Praying through a slow recovery",
    context: "The Bible talks about people sick of the palsy, an old word for paralysis. A Roman officer asked Jesus to help his servant, who lay at home and could not move (Matthew 8:6). Four men took a roof apart to get their friend to Jesus, and Mark says that Jesus saw their faith (Mark 2:5). When someone cannot pray for themselves, other people can carry them.\n\nMost recovery after a stroke is slow, and it comes through therapy. Progress is often quickest in the early months, but people can keep improving long after that. So pray for the miracle, and pray for the physiotherapist too. If you ever see a face droop, an arm go weak or speech slur, call the emergency number at once, even if it passes. With a stroke, minutes matter.",
    faqs: [
      { q: "How do you pray for someone who has had a stroke?", a: "Ask God to protect the brain, bring back speech, movement and memory, guide the doctors and therapists, and give hope to the person and their family. Pray for one small, clear thing at a time, and keep going for months instead of days." },
      { q: "What is a good Bible verse for a stroke patient?", a: "Jeremiah 30:17: For I will restore health unto thee, and I will heal thee of thy wounds, saith the LORD. Isaiah 40:29 is good for weakness, and Psalm 73:26 for days when they are discouraged." },
      { q: "What do you say to encourage someone after a stroke?", a: "Keep it short and take away the pressure. Tell them you are praying, name one thing you admire about how they are coping, and offer something definite, such as a lift or a meal. Talk to them, not over them, even if they cannot reply." },
      { q: "Can a person recover from a stroke?", a: "Many people do recover well, and some recover fully. It depends on the kind of stroke, where it happened and how fast treatment began. Therapy makes a real difference, so pray for the strength to keep doing it." },
    ],
  },
};
