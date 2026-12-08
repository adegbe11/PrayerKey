/**
 * PrayerKey prayer composition, the words.
 *
 * Keyword-scored categories, stitched into one prayer by compose.ts.
 * Scripture is the King James Version, whole verses, word for word (checked
 * against lib/bible-data/kjv.json by scripts/check-prayer-verses).
 *
 * Every fragment is written so it can be prayed for yourself or for someone
 * else. Wherever the person being prayed for appears, a token stands in:
 *
 *   {me}      me / him / her / them
 *   {my}      my / his / her / their
 *   {mine}    mine / his / hers / theirs
 *   {myself}  myself / himself / herself / themselves
 *   {I}       I / he / she / they        (only before can, will, may, need...)
 *   {I_am}    I am / he is / she is / they are
 *   {I_have}  I have / he has / she has / they have
 *   {who}     me / my brother / Tunde    (the person, named)
 *
 * "I" outside a token is always the one praying.
 */

export interface PrayerVerse {
  ref: string;
  text: string;
}

export interface PrayerCategory {
  label: string;
  /** How a title names it, after "A prayer for ". */
  theme: string;
  keywords: string[];
  fragments: string[];
  /** Used only when the request mentions sleep. */
  sleepFragments?: string[];
  verses: PrayerVerse[];
}

export const CATEGORIES: Record<string, PrayerCategory> = {
  healing: {
    label: "Healing",
    theme: "healing",
    keywords: ["sick","sickness","ill","illness","heal","healing","health","pain","hospital","surgery","operation","disease","cancer","fever","recover","recovery","doctor","diagnosis","malaria","typhoid","blood pressure","diabetes","stroke","admitted"],
    fragments: [
      "You are Jehovah Rapha, the God who heals. I bring this sickness before You and ask that Your healing power flow into every part of {my} body that is hurting. Touch what doctors cannot reach, restore what has been weakened, and let strength return to {me} day by day.",
      "Lord, You carried our infirmities and bore our sicknesses. I refuse to accept this sickness as the final word. Let every symptom bow to the name of Jesus, guide the hands of every doctor and nurse caring for {me}, and let complete recovery come swiftly and fully.",
      "Father, breathe Your life into {my} body. Where there is pain, bring relief; where there is weakness, bring strength; where there is fear of bad news, write a testimony of restoration.",
    ],
    verses: [
      { ref: "Jeremiah 30:17", text: "For I will restore health unto thee, and I will heal thee of thy wounds, saith the LORD; because they called thee an Outcast, saying, This is Zion, whom no man seeketh after." },
      { ref: "Psalm 103:2-3", text: "Bless the LORD, O my soul, and forget not all his benefits: Who forgiveth all thine iniquities; who healeth all thy diseases;" },
      { ref: "Isaiah 53:5", text: "But he was wounded for our transgressions, he was bruised for our iniquities: the chastisement of our peace was upon him; and with his stripes we are healed. wounded: or, tormented stripes: Heb. bruise" },
    ],
  },
  finances: {
    label: "Provision",
    theme: "provision",
    keywords: ["money","finance","finances","financial","broke","debt","debts","loan","rent","bills","salary","provision","provide","poverty","lack","income","fees","school fees","afford"],
    fragments: [
      "You are Jehovah Jireh, the Lord who provides, and the cattle on a thousand hills are Yours. I bring {my} finances before You. Open doors of provision that no man can shut, send help from expected and unexpected places, and let lack give way to more than enough.",
      "Lord, You know every bill, every need and every obligation weighing on {me}. Supply all {my} need according to Your riches in glory by Christ Jesus. Give {me} wisdom to manage what You provide, and lift this pressure off {my} shoulders.",
      "Father, command Your blessing on the work of {my} hands. Break every cycle of lack, settle every debt that towers over {me}, and bring {me} into a place of overflow, so that {I} may become a blessing to others.",
    ],
    verses: [
      { ref: "Philippians 4:19", text: "But my God shall supply all your need according to his riches in glory by Christ Jesus." },
      { ref: "Psalm 34:10", text: "The young lions do lack, and suffer hunger: but they that seek the LORD shall not want any good thing." },
    ],
  },
  work: {
    label: "Work",
    theme: "a door at work",
    keywords: ["job","jobs","work","interview","career","promotion","employment","unemployed","jobless","laid off","sacked","fired","retrenched","redundant","office","boss","application","cv","resume","contract","employer","hired","hiring"],
    fragments: [
      "Lord, I commit {my} work into Your hands. Go before {me} into every interview and every room where {my} name is mentioned. Give {me} favour with those who decide, let {my} gifts make room for {me}, and order {my} steps into the place You have prepared.",
      "Father, promotion does not come from the east or the west; it comes from You. Where one door has closed, open a better one. Connect {me} with the right opportunity at the right time, and let {my} work be marked by excellence.",
      "Lord, You have never forsaken the righteous. Provide for {me} in this season of waiting, keep {my} hope from fading, and lead {me} to work that is steady, fair and full of Your favour.",
    ],
    verses: [
      { ref: "Psalm 37:25", text: "I have been young, and now am old; yet have I not seen the righteous forsaken, nor his seed begging bread." },
      { ref: "Philippians 4:19", text: "But my God shall supply all your need according to his riches in glory by Christ Jesus." },
      { ref: "Proverbs 18:16", text: "A man's gift maketh room for him, and bringeth him before great men." },
      { ref: "Psalm 75:6-7", text: "For promotion cometh neither from the east, nor from the west, nor from the south. south: Heb. desert But God is the judge: he putteth down one, and setteth up another." },
    ],
  },
  exams: {
    label: "Exams & Studies",
    theme: "exams and studies",
    keywords: ["exam","exams","test","study","studies","school","university","grade","grades","results","waec","jamb","neco","gcse","assignment","thesis","dissertation","course","student","admission"],
    fragments: [
      "Lord, You give wisdom generously to all who ask. I ask for a sound mind, sharp recall and deep understanding for {me}. In the exam hall, calm every nerve, bring back to memory everything {I_have} studied, and let the results bring joy.",
      "Father, You gave Daniel knowledge and skill in all learning. Give {me} that same grace. Let understanding come easily, make every hour of study count, and let success in these studies open doors for the future.",
    ],
    verses: [
      { ref: "James 1:5", text: "If any of you lack wisdom, let him ask of God, that giveth to all men liberally, and upbraideth not; and it shall be given him." },
      { ref: "Daniel 1:17", text: "As for these four children, God gave them knowledge and skill in all learning and wisdom: and Daniel had understanding in all visions and dreams. Daniel...: or, he made Daniel understand" },
    ],
  },
  marriage: {
    label: "Marriage",
    theme: "a marriage",
    keywords: ["marriage","married","husband","wife","spouse","wedding","divorce","separation","separated","relationship","partner","fiance","fiancee","engaged","boyfriend","girlfriend"],
    fragments: [
      "Lord, You instituted marriage and You alone can sustain it. Pour fresh love, patience and understanding into this home. Heal every wound caused by words or by silence, rebuild trust where it has cracked, and let this marriage reflect Your covenant love.",
      "Father, where there is distance, draw these two hearts back together. Where there is misunderstanding, bring honest and gentle words. Defend this marriage against everything that seeks to divide it, and make it a place of joy again.",
    ],
    verses: [
      { ref: "Ecclesiastes 4:12", text: "And if one prevail against him, two shall withstand him; and a threefold cord is not quickly broken." },
      { ref: "1 Corinthians 13:7", text: "Beareth all things, believeth all things, hopeth all things, endureth all things." },
    ],
  },
  family: {
    label: "Family",
    theme: "my family",
    keywords: ["family","families","parents","siblings","relatives","household","home front","in-laws","in laws"],
    fragments: [
      "Lord, I lift my family before You. Cover each one with Your protection, supply each one's needs, and let peace reign in our home. Where there is conflict, bring reconciliation; where there is distance, bring us close again.",
      "Father, You set the solitary in families. Bind us together with cords of love that cannot be broken. Watch over every member of my family, near and far, and let goodness and mercy follow each of us all the days of our lives.",
    ],
    verses: [
      { ref: "Joshua 24:15", text: "And if it seem evil unto you to serve the LORD, choose you this day whom ye will serve; whether the gods which your fathers served that were on the other side of the flood, or the gods of the Amorites, in whose land ye dwell: but as for me and my house, we will serve the LORD." },
      { ref: "Psalm 133:1", text: "[A Song of degrees of David.] Behold, how good and how pleasant it is for brethren to dwell together in unity! together...: Heb. even together" },
    ],
  },
  children: {
    label: "Children",
    theme: "my children",
    keywords: ["children","kids","my child","my son","my daughter","teenager","teenagers","baby"],
    fragments: [
      "Lord, I bring my children before You. Keep them in Your ways, protect them from every harm seen and unseen, and surround them with godly friends. Let them grow in wisdom and stature, and in favour with God and man.",
      "Father, You promised that our children shall be taught of the Lord, and great shall be their peace. Guard their hearts, guide their choices, and fulfil every good plan You have written for their lives.",
    ],
    verses: [
      { ref: "Isaiah 54:13", text: "And all thy children shall be taught of the LORD; and great shall be the peace of thy children." },
      { ref: "Proverbs 22:6", text: "Train up a child in the way he should go: and when he is old, he will not depart from it. Train...: or, Catechise in...: Heb. in his way" },
    ],
  },
  fertility: {
    label: "Fruit of the Womb",
    theme: "the fruit of the womb",
    keywords: ["pregnant","pregnancy","conceive","womb","fertility","barren","ivf","trying for a baby","childless","miscarriage"],
    fragments: [
      "Lord, You remembered Hannah and You remembered Sarah. Remember this home today. Let the womb that has waited carry life, let every medical report bow to Your word, and turn this season of waiting into a season of testimony.",
      "Father, You make the barren woman a joyful mother of children. We trust Your timing even as we ask boldly: open the womb, sustain the pregnancy, and bring forth a healthy child whose life will glorify You.",
    ],
    verses: [
      { ref: "Psalm 113:9", text: "He maketh the barren woman to keep house, and to be a joyful mother of children. Praise ye the LORD. to keep...: Heb. to dwell in an house" },
      { ref: "Exodus 23:26", text: "There shall nothing cast their young, nor be barren, in thy land: the number of thy days I will fulfil." },
    ],
  },
  protection: {
    label: "Protection",
    theme: "protection",
    keywords: ["protect","protection","safety","safe","danger","attack","attacked","enemies","enemy","evil","harm","accident","kidnap","kidnapped","robbery","security","wicked"],
    fragments: [
      "Lord, You are a refuge and a fortress. Cover {me} and all that concerns {me} under the shadow of Your wings. Let no weapon formed against {me} prosper, frustrate every plan of the wicked, and set Your angels around {my} going out and {my} coming in.",
      "Father, keep {me} in the secret place of the Most High. Let the terror by night and the arrow by day pass {me} by. Be a wall of fire around {me}, and keep {me} from every danger, seen and unseen.",
    ],
    verses: [
      { ref: "Psalm 91:11", text: "For he shall give his angels charge over thee, to keep thee in all thy ways." },
      { ref: "Isaiah 54:17", text: "No weapon that is formed against thee shall prosper; and every tongue that shall rise against thee in judgment thou shalt condemn. This is the heritage of the servants of the LORD, and their righteousness is of me, saith the LORD." },
    ],
  },
  travel: {
    label: "Journey Mercies",
    theme: "a safe journey",
    keywords: ["travel","travelling","traveling","journey","trip","flight","road","driving","airport","relocate","relocation","moving abroad","abroad","japa"],
    fragments: [
      "Lord, I commit this journey into Your hands. Go before {me}, stand behind {me}, and be beside {me} on the way. Keep every vehicle, every road and every flight under Your watch, and bring {me} to the destination safely and in peace.",
    ],
    verses: [
      { ref: "Psalm 121:8", text: "The LORD shall preserve thy going out and thy coming in from this time forth, and even for evermore." },
    ],
  },
  visa: {
    label: "Visa & Documents",
    theme: "a visa",
    keywords: ["visa","embassy","passport","immigration","documents","papers","green card","permit","residency","citizenship"],
    fragments: [
      "Lord, You hold the hearts of kings and officials in Your hand. I place this application before You. Give {me} favour with every officer who handles the file, let every document be found in order, and let the answer be yes in Your perfect timing.",
      "Father, the door You open no man can shut. Open this door of approval, silence every voice of refusal, and let this process move faster and smoother than anyone expects.",
    ],
    verses: [
      { ref: "Proverbs 21:1", text: "The king's heart is in the hand of the LORD, as the rivers of water: he turneth it whithersoever he will." },
      { ref: "Revelation 3:8", text: "I know thy works: behold, I have set before thee an open door, and no man can shut it: for thou hast a little strength, and hast kept my word, and hast not denied my name." },
    ],
  },
  business: {
    label: "Business",
    theme: "a business",
    keywords: ["business","customers","clients","sales","shop","startup","company","venture","trade","market","invest","investment","profit","entrepreneur"],
    fragments: [
      "Lord, I dedicate this business to You. Send customers and the right connections, give {me} ideas that stand apart, and protect the work from loss, theft and sabotage. Let it grow from strength to strength and become a blessing to many.",
      "Father, it is You who gives power to get wealth. Bless the work of {my} hands, give {me} integrity and wisdom in every decision, and let Your favour carry this business into places {I_have} never been.",
    ],
    verses: [
      { ref: "Deuteronomy 8:18", text: "But thou shalt remember the LORD thy God: for it is he that giveth thee power to get wealth, that he may establish his covenant which he sware unto thy fathers, as it is this day." },
      { ref: "Psalm 1:3", text: "And he shall be like a tree planted by the rivers of water, that bringeth forth his fruit in his season; his leaf also shall not wither; and whatsoever he doeth shall prosper. wither: Heb. fade" },
    ],
  },
  anxiety: {
    label: "Peace of Mind",
    theme: "peace of mind",
    keywords: ["anxious","anxiety","worry","worried","worrying","fear","fearful","afraid","scared","stress","stressed","overwhelmed","panic","peace","restless","nervous","cant sleep","can't sleep","insomnia","sleepless"],
    fragments: [
      "Lord, {my} mind has been heavy and fear has crowded in. I cast every anxiety on You, because You care. Quiet the storm inside {me}, replace fear with faith, and let Your peace, which passes all understanding, keep {my} heart and mind in Christ Jesus.",
      "Father, You have not given us a spirit of fear, but of power, and of love, and of a sound mind. Take the worries {I} cannot carry. Hold {me} steady, remind {me} that You are near, and let a settled heart replace the fear.",
    ],
    sleepFragments: [
      "Father, the nights have been long and sleep has not come easily. Take the worries {I} cannot carry. Grant {me} deep, restful sleep, and let {me} wake with strength and a settled heart.",
    ],
    verses: [
      { ref: "Isaiah 41:10", text: "Fear thou not; for I am with thee: be not dismayed; for I am thy God: I will strengthen thee; yea, I will help thee; yea, I will uphold thee with the right hand of my righteousness." },
      { ref: "Philippians 4:6-7", text: "Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God. And the peace of God, which passeth all understanding, shall keep your hearts and minds through Christ Jesus." },
      { ref: "1 Peter 5:7", text: "Casting all your care upon him; for he careth for you." },
    ],
  },
  grief: {
    label: "Comfort",
    theme: "comfort in grief",
    keywords: ["grief","grieving","died","death","funeral","mourning","passed away","bereaved","bereavement","lost my","lost her","lost his","miscarried"],
    fragments: [
      "Lord, You are near to the broken-hearted. I bring this grief to You honestly: the ache, the questions, the empty space. Hold {me} through this valley, comfort everyone who mourns, and in time turn this mourning into a quiet strength.",
      "Father of all comfort, wrap Your arms around this season of loss. Carry the memories tenderly, heal the heart that is torn, and remind {me} of the hope we have in You that death cannot take away.",
    ],
    verses: [
      { ref: "Psalm 34:18", text: "The LORD is nigh unto them that are of a broken heart; and saveth such as be of a contrite spirit. unto...: Heb. to the broken of heart of a contrite...: Heb. contrite of spirit" },
      { ref: "Matthew 5:4", text: "Blessed are they that mourn: for they shall be comforted." },
    ],
  },
  guidance: {
    label: "Direction",
    theme: "direction",
    keywords: ["decision","decide","deciding","direction","guidance","guide","confused","crossroads","choice","choose","path","purpose","will of god","next step","clarity"],
    fragments: [
      "Lord, {I_am} at a crossroads and in need of Your direction. Help {me} trust You with all {my} heart and lean not on {my} own understanding. Make the right path clear, close every wrong door firmly, and give {me} peace as the sign of Your leading.",
      "Father, You know the end from the beginning. Order {my} steps in this decision. Where {my} own wisdom ends, let Yours begin, and one day let {me} look back on this moment and see Your hand all over it.",
    ],
    verses: [
      { ref: "Proverbs 3:5-6", text: "Trust in the LORD with all thine heart; and lean not unto thine own understanding. In all thy ways acknowledge him, and he shall direct thy paths." },
      { ref: "Psalm 32:8", text: "I will instruct thee and teach thee in the way which thou shalt go: I will guide thee with mine eye. guide...: Heb. counsel thee, mine eye shall be upon thee" },
    ],
  },
  breakthrough: {
    label: "Breakthrough",
    theme: "a breakthrough",
    keywords: ["breakthrough","stagnation","stagnant","stuck","delay","delayed","obstacle","barrier","open doors","uplift","elevation","favour","favor"],
    fragments: [
      "Lord of the breakthrough, the waiting has been long and the door has not moved. Today I ask You to break through. Scatter every delay, remove every obstacle, and let this season of waiting end in a testimony that surprises everyone.",
      "Father, You make a way in the wilderness and rivers in the desert. Do a new thing for {me}. Let what has been stuck begin to move, let closed doors swing open, and let Your favour go ahead of {me} into every room.",
    ],
    verses: [
      { ref: "Isaiah 43:19", text: "Behold, I will do a new thing; now it shall spring forth; shall ye not know it? I will even make a way in the wilderness, and rivers in the desert." },
      { ref: "Revelation 3:8", text: "I know thy works: behold, I have set before thee an open door, and no man can shut it: for thou hast a little strength, and hast kept my word, and hast not denied my name." },
    ],
  },
  forgiveness: {
    label: "Forgiveness",
    theme: "forgiveness",
    keywords: ["forgive","forgiveness","sin","sinned","repent","repentance","guilt","guilty","ashamed","shame"],
    fragments: [
      "Lord, I come honestly before You. Where {I_have} fallen short, have mercy. Wash {me} clean, silence the voice of guilt and shame, and lead {me} in a new direction from today. Thank You that Your mercies are new every morning.",
      "Father, You are faithful and just to forgive. I bring before You what weighs on the conscience, and I ask for Your cleansing. Restore the joy of salvation, and give {me} grace never to return to what You have delivered {me} from.",
    ],
    verses: [
      { ref: "1 John 1:9", text: "If we confess our sins, he is faithful and just to forgive us our sins, and to cleanse us from all unrighteousness." },
      { ref: "Psalm 51:10", text: "Create in me a clean heart, O God; and renew a right spirit within me. right: or, constant" },
    ],
  },
  addiction: {
    label: "Freedom",
    theme: "freedom",
    keywords: ["addiction","addicted","pornography","porn","alcohol","drinking","drunk","drugs","smoking","gambling","betting","deliverance","bondage","free me"],
    fragments: [
      "Lord, there is a chain here that will not break by willpower alone. I bring it into Your light today. Whom the Son sets free is free indeed, so set {me} free. Break the grip of this habit, renew {my} mind, and surround {me} with people who help {me} walk in freedom.",
      "Father, give {me} a hatred for what has held {me} and a hunger for what heals. Strengthen {me} in the moment of temptation, make a way of escape every time, and let this pattern be broken for good by Your power.",
    ],
    verses: [
      { ref: "John 8:36", text: "If the Son therefore shall make you free, ye shall be free indeed." },
      { ref: "1 Corinthians 10:13", text: "There hath no temptation taken you but such as is common to man: but God is faithful, who will not suffer you to be tempted above that ye are able; but will with the temptation also make a way to escape, that ye may be able to bear it. common...: or, moderate" },
    ],
  },
  loneliness: {
    label: "Companionship",
    theme: "companionship",
    keywords: ["lonely","loneliness","alone","isolated","no friends","single","singleness","rejected","abandoned","nobody"],
    fragments: [
      "Lord, You see the loneliness that is rarely spoken about. Thank You that You never leave nor forsake. Fill the empty places with Your presence, lead {me} to genuine friendship and community, and in Your time bring the right people close.",
      "Father, You set the solitary in families. Heal the sting of rejection {I_have} carried, remind {me} of {my} worth in Your eyes, and open the way to relationships that are safe, honest and life-giving.",
    ],
    verses: [
      { ref: "Psalm 68:6", text: "God setteth the solitary in families: he bringeth out those which are bound with chains: but the rebellious dwell in a dry land. in families: Heb. in a house" },
      { ref: "Deuteronomy 31:6", text: "Be strong and of a good courage, fear not, nor be afraid of them: for the LORD thy God, he it is that doth go with thee; he will not fail thee, nor forsake thee." },
    ],
  },
  sadness: {
    label: "Joy & Strength",
    theme: "joy and strength",
    keywords: ["sad","sadness","depressed","depression","hopeless","despair","crying","tears","heartbroken","tired of life","give up","giving up","discouraged"],
    fragments: [
      "Lord, the heart is heavy and strength feels small. I bring You honest tears. You are the lifter of the head; lift {my} head now. Renew {my} hope, send light into this dark season, and let joy return, even slowly, like the morning.",
      "Father, weeping may endure for a night, but joy comes in the morning. Hold {me} through this night season. Surround {me} with people who care, give {me} courage to reach out for help, and restore the will to keep going.",
    ],
    verses: [
      { ref: "Psalm 30:5", text: "For his anger endureth but a moment; in his favour is life: weeping may endure for a night, but joy cometh in the morning. his anger...: Heb. there is but a moment in his anger for a night: Heb. in the evening joy: Heb. singing" },
      { ref: "Psalm 3:3", text: "But thou, O LORD, art a shield for me; my glory, and the lifter up of mine head. for: or, about" },
    ],
  },
  thanksgiving: {
    label: "Thanksgiving",
    theme: "thanksgiving",
    keywords: ["thank","thanks","thanksgiving","grateful","gratitude","testimony","praise","celebrate","answered"],
    fragments: [
      "Lord, before anything else, thank You. Thank You for life, for mercy none of us earned, and for prayers You have already answered. Keep this heart grateful in every season, and let this testimony encourage someone else to trust You.",
    ],
    verses: [
      { ref: "Psalm 107:1", text: "O give thanks unto the LORD, for he is good: for his mercy endureth for ever." },
      { ref: "Psalm 103:2", text: "Bless the LORD, O my soul, and forget not all his benefits:" },
    ],
  },
  legal: {
    label: "Justice",
    theme: "justice",
    keywords: ["court","case","lawyer","judge","legal","lawsuit","justice","police","arrested","charges","verdict","detained"],
    fragments: [
      "Lord, You are the righteous Judge above every earthly court. I place this legal matter in Your hands. Let truth prevail, give wisdom to everyone representing {me}, grant {me} favour before those who decide, and let the outcome carry Your justice and Your mercy.",
    ],
    verses: [
      { ref: "Isaiah 54:17", text: "No weapon that is formed against thee shall prosper; and every tongue that shall rise against thee in judgment thou shalt condemn. This is the heritage of the servants of the LORD, and their righteousness is of me, saith the LORD." },
      { ref: "Psalm 37:6", text: "And he shall bring forth thy righteousness as the light, and thy judgment as the noonday." },
    ],
  },
  salvation: {
    label: "Salvation",
    theme: "salvation",
    keywords: ["salvation","saved","unbeliever","backslide","backslid","backslidden","come to christ","know god","prodigal","church again","give his life","give her life"],
    fragments: [
      "Lord, I stand in the gap for {who}. Open eyes to see You, soften every hardness of heart, and arrange encounters with You that cannot be explained away. Draw {me} home to You, and let me see the day it happens.",
    ],
    verses: [
      { ref: "Acts 16:31", text: "And they said, Believe on the Lord Jesus Christ, and thou shalt be saved, and thy house." },
      { ref: "2 Peter 3:9", text: "The Lord is not slack concerning his promise, as some men count slackness; but is longsuffering to us-ward, not willing that any should perish, but that all should come to repentance." },
    ],
  },
  housing: {
    label: "A Home",
    theme: "a home",
    keywords: ["house","apartment","accommodation","landlord","eviction","evicted","mortgage","new home","own house","shelter","homeless"],
    fragments: [
      "Lord, You prepare a place for Your own. I bring this need for a home before You. Provide the right place at the right cost in the right location, give {me} favour with landlords and agents, and let that dwelling be one of peace and safety.",
    ],
    verses: [
      { ref: "Isaiah 32:18", text: "And my people shall dwell in a peaceable habitation, and in sure dwellings, and in quiet resting places;" },
    ],
  },
  strength: {
    label: "Strength & Faith",
    theme: "strength and faith",
    keywords: ["strength","strengthen","weak","weary","faith","believe","doubt","doubting","trust","endure","persevere","hold on"],
    fragments: [
      "Lord, strength is running low, but our eyes are on You. They that wait upon You shall renew their strength; renew {mine} today. Where faith wavers, steady it; where {I_am} weary, carry {me}; and let {me} finish what You have given {me} to do.",
    ],
    verses: [
      { ref: "Isaiah 40:31", text: "But they that wait upon the LORD shall renew their strength; they shall mount up with wings as eagles; they shall run, and not be weary; and they shall walk, and not faint. renew: Heb. change" },
    ],
  },
};

export const GENERAL: PrayerCategory = {
  label: "Your Request",
  theme: "what is on my heart",
  keywords: [],
  fragments: [
    "You heard every word, and the words that could not be found. You understand this better than anyone. Step into it with Your power and Your wisdom. Work where we cannot see, move what we cannot move, and let Your perfect will be done.",
    "Lord, I lay this fully at Your feet. Nothing is too hard for You, and nothing about {my} life escapes Your attention. Take charge of every detail, surprise {me} with Your goodness, and let the outcome bring peace and bring You glory.",
  ],
  verses: [
    { ref: "Jeremiah 32:27", text: "Behold, I am the LORD, the God of all flesh: is there any thing too hard for me?" },
    { ref: "1 Peter 5:7", text: "Casting all your care upon him; for he careth for you." },
  ],
};

export const OPENINGS = [
  "Heavenly Father, I come before Your throne of grace with confidence, because You invited me to come.",
  "Lord God, thank You for another opportunity to call on Your name. You are faithful, and You hear me.",
  "Father, I quiet my heart in Your presence. Before I speak, You already know, and still You ask me to ask.",
  "Almighty God, I lift my eyes to You, the One from whom my help comes.",
  "Gracious Father, thank You that I never need an appointment to reach You. I come just as I am.",
];

/** The request itself, in the person's own words. */
export const PERSONAL = [
  "Today I bring this before You: {x}.",
  "I lay this matter at Your feet: {x}. You know it fully, even better than I can put it into words.",
  "This is my prayer today: {x}. I will not carry it alone any longer.",
];

/** When the prayer is for someone else, said once after the request. */
export const INTERCESSION = [
  "I lift {who} up to You now. Meet {me} right where {I_am}, and let {me} know that {I_am} not alone.",
  "I stand in the gap for {who}. You love {me} even more than I do, and You see every part of this.",
  "I bring {who} before You by name. Hold {me} close today, and let Your presence be near.",
];

/** Between one need and the next: a whole sentence, so the next paragraph keeps its own opening. */
export const TRANSITIONS = [
  "There is more on my heart, Lord.",
  "And Father, I bring one more thing.",
  "Lord, I also ask this.",
];

export const CLOSINGS = [
  "I thank You in advance, because I know You have heard me. Let everything I have asked be done according to Your perfect will, in Jesus' name.",
  "I leave this in Your faithful hands, and I choose to walk in peace. Thank You, Father, for the answer already on its way. In Jesus' name I pray.",
  "Have Your way completely, Lord. Turn this prayer into a testimony, and let Your name be glorified through it all. In Jesus' mighty name.",
  "I seal this prayer with faith and thanksgiving, trusting Your timing and Your love. In the name of Jesus Christ I pray.",
];
