package com.prayerkey.manna.data.discover

import com.prayerkey.manna.platform.PlatformContext
import com.prayerkey.manna.platform.keyValues

enum class QuizCategory(val title: String) {
    OLD("Old Testament"),
    NEW("New Testament"),
    JESUS("Life of Jesus"),
    WISDOM("Psalms and Proverbs"),
    PEOPLE("People of the Bible"),
    KIDS("Easy for kids"),
}

/**
 * One question. [answer] is right; [wrong] are the other three choices.
 * [ref] is the verse that settles it, shown after the answer.
 */
data class QuizQuestion(
    val id: String,
    val category: QuizCategory,
    val question: String,
    val answer: String,
    val wrong: List<String>,
    val ref: LearnRef,
) {
    /** The four choices in an order that is fixed for this question, so the answer is not always first. */
    val options: List<String>
        get() {
            val all = listOf(answer) + wrong
            val shift = (id.hashCode() and 0x7fffffff) % 4
            return List(4) { all[(it + shift) % 4] }
        }
}

object QuizBank {

    private val OT = QuizCategory.OLD
    private val NT = QuizCategory.NEW
    private val JC = QuizCategory.JESUS
    private val PP = QuizCategory.WISDOM
    private val PE = QuizCategory.PEOPLE
    private val KD = QuizCategory.KIDS

    private var counter = 0
    private fun q(
        c: QuizCategory, question: String, answer: String, w1: String, w2: String, w3: String,
        book: String, chapter: Int, verse: Int, end: Int = verse,
    ) = QuizQuestion("${c.name.lowercase()}-${counter++}", c, question, answer, listOf(w1, w2, w3), LearnRef(book, chapter, verse, end))

    val all: List<QuizQuestion> by lazy { counter = 0; build() }

    fun of(category: QuizCategory): List<QuizQuestion> = all.filter { it.category == category }

    /** The same question for everyone on a given day. */
    fun questionOfTheDay(epochDay: Long): QuizQuestion {
        val list = all
        val i = ((epochDay * 37) % list.size + list.size) % list.size
        return list[i.toInt()]
    }

    fun best(context: PlatformContext, category: QuizCategory): Int =
        context.keyValues("discover_quiz").getInt("best_${category.name}", -1)

    /** Keeps the higher of the old best and this score. Returns true when it is a new best. */
    fun recordScore(context: PlatformContext, category: QuizCategory, score: Int): Boolean {
        val old = best(context, category)
        if (score <= old) return false
        context.keyValues("discover_quiz").edit().putInt("best_${category.name}", score).apply()
        return true
    }

    private fun build(): List<QuizQuestion> = listOf(
        // Old Testament
        q(OT, "In the beginning, what did God create?", "The heaven and the earth", "The sun and the moon", "Adam and Eve", "The garden of Eden", "Genesis", 1, 1),
        q(OT, "On which day did God rest from all His work?", "The seventh day", "The sixth day", "The first day", "The third day", "Genesis", 2, 2),
        q(OT, "After the flood, what did God set in the cloud as the token of a covenant?", "His bow, a rainbow", "A bright star", "A white dove", "A pillar of fire", "Genesis", 9, 13),
        q(OT, "Where did God confuse the language of all the earth?", "Babel", "Bethel", "Jericho", "Hebron", "Genesis", 11, 9),
        q(OT, "How old was Abraham when Isaac was born?", "One hundred", "Seventy five", "Ninety", "One hundred and twenty", "Genesis", 21, 5),
        q(OT, "What did Esau sell to Jacob for bread and stew?", "His birthright", "His flock", "His coat", "His land", "Genesis", 25, 33),
        q(OT, "What new name did God give Jacob?", "Israel", "Judah", "Edom", "Abraham", "Genesis", 32, 28),
        q(OT, "How many sons did Jacob have?", "Twelve", "Seven", "Ten", "Three", "Genesis", 35, 22),
        q(OT, "Out of what did the angel of the LORD appear to Moses in a flame of fire?", "A bush", "A cloud", "A rock", "A well", "Exodus", 3, 2),
        q(OT, "What did Israel call the bread God sent from heaven in the wilderness?", "Manna", "Barley loaves", "Showbread", "Honeycomb", "Exodus", 16, 31),
        q(OT, "On which mountain did God give Moses the two tables of testimony?", "Mount Sinai", "Mount Carmel", "Mount Zion", "Mount of Olives", "Exodus", 31, 18),
        q(OT, "What did Aaron make while Moses was up on the mountain?", "A golden calf", "A bronze serpent", "A stone altar", "A silver trumpet", "Exodus", 32, 3, 4),
        q(OT, "Which city's wall fell down flat when the people shouted?", "Jericho", "Ai", "Jerusalem", "Gath", "Joshua", 6, 20),
        q(OT, "On the seventh day, how many times did Israel march around Jericho?", "Seven times", "Three times", "Twelve times", "Once", "Joshua", 6, 15),
        q(OT, "With how many men did God tell Gideon He would save Israel?", "Three hundred", "One thousand", "Twelve thousand", "Forty", "Judges", 7, 7),
        q(OT, "Who was made king before the LORD in Gilgal, the first king of Israel?", "Saul", "David", "Samuel", "Solomon", "1 Samuel", 11, 15),
        q(OT, "What did David use to strike Goliath?", "A sling and a stone", "A sword and a shield", "A spear", "A bow and arrow", "1 Samuel", 17, 49),
        q(OT, "To which king did God give wisdom and understanding exceeding much?", "Solomon", "Saul", "Ahab", "Hezekiah", "1 Kings", 4, 29),
        q(OT, "What brought Elijah bread and meat by the brook Cherith?", "Ravens", "Doves", "Angels", "A widow", "1 Kings", 17, 6),
        q(OT, "On which mount did Elijah gather the prophets of Baal?", "Mount Carmel", "Mount Sinai", "Mount Hermon", "Mount Moriah", "1 Kings", 18, 19),
        q(OT, "How did Elijah go up into heaven?", "By a whirlwind", "On a cloud", "Up a ladder", "On an eagle's wings", "2 Kings", 2, 11),
        q(OT, "Where was Naaman told to wash seven times?", "In the Jordan", "In the Nile", "In the sea", "In the pool of Siloam", "2 Kings", 5, 10),
        q(OT, "Who said, \"if I perish, I perish\" before going in to the king?", "Esther", "Ruth", "Deborah", "Hannah", "Esther", 4, 16),
        q(OT, "Which three men were cast into the burning fiery furnace?", "Shadrach, Meshach and Abednego", "Peter, James and John", "Shem, Ham and Japheth", "Abraham, Isaac and Jacob", "Daniel", 3, 20),
        q(OT, "Who was cast into the den of lions?", "Daniel", "Jeremiah", "Joseph", "Elisha", "Daniel", 6, 16),
        q(OT, "To which great city did God send Jonah?", "Nineveh", "Babylon", "Tarshish", "Damascus", "Jonah", 1, 2),
        q(OT, "Isaiah said a virgin would bear a son. What would His name be called?", "Immanuel", "Elijah", "Israel", "Solomon", "Isaiah", 7, 14),
        q(OT, "Micah said a ruler in Israel would come out of which town?", "Bethlehem", "Nazareth", "Jericho", "Bethel", "Micah", 5, 2),

        // New Testament
        q(NT, "On which day were the disciples all together when the sound of a rushing mighty wind came?", "The day of Pentecost", "The Passover", "The sabbath", "The day of atonement", "Acts", 2, 1, 2),
        q(NT, "About how many souls were added to the church that day?", "Three thousand", "Five hundred", "Twelve", "Seventy", "Acts", 2, 41),
        q(NT, "Who was chosen to take the place of Judas among the apostles?", "Matthias", "Barnabas", "Stephen", "Silas", "Acts", 1, 26),
        q(NT, "What does the name Barnabas mean?", "The son of consolation", "The son of thunder", "A rock", "Beloved", "Acts", 4, 36),
        q(NT, "Who called on God and said \"Lord Jesus, receive my spirit\" as he was stoned?", "Stephen", "Paul", "James", "Philip", "Acts", 7, 59),
        q(NT, "Which prophet was the Ethiopian reading when Philip met him?", "Esaias, that is Isaiah", "Moses", "Jeremiah", "Daniel", "Acts", 8, 28),
        q(NT, "Saul was near which city when a light shone round about him from heaven?", "Damascus", "Jerusalem", "Rome", "Tarsus", "Acts", 9, 3),
        q(NT, "Which disciple at Joppa did Peter raise from the dead?", "Tabitha", "Lydia", "Rhoda", "Priscilla", "Acts", 9, 40),
        q(NT, "Where were the disciples first called Christians?", "Antioch", "Jerusalem", "Corinth", "Ephesus", "Acts", 11, 26),
        q(NT, "Who prayed and sang praises to God at midnight in the prison at Philippi?", "Paul and Silas", "Peter and John", "Barnabas and Mark", "Aquila and Priscilla", "Acts", 16, 25),
        q(NT, "What was Paul's trade, which he shared with Aquila?", "Tentmaking", "Fishing", "Carpentry", "Collecting taxes", "Acts", 18, 3),
        q(NT, "Which young man fell from the third loft while Paul was preaching?", "Eutychus", "Timothy", "Onesimus", "Titus", "Acts", 20, 9),
        q(NT, "On which island did Paul land after the shipwreck?", "Melita", "Cyprus", "Crete", "Patmos", "Acts", 28, 1),
        q(NT, "According to Romans, what are the wages of sin?", "Death", "Sorrow", "Shame", "Poverty", "Romans", 6, 23),
        q(NT, "According to Romans, love is the fulfilling of what?", "The law", "The prophets", "Our hope", "The promise", "Romans", 13, 10),
        q(NT, "Of faith, hope and charity, which does Paul call the greatest?", "Charity", "Faith", "Hope", "All are equal", "1 Corinthians", 13, 13),
        q(NT, "Which comes first in the fruit of the Spirit?", "Love", "Joy", "Peace", "Faith", "Galatians", 5, 22),
        q(NT, "By what are we saved, according to Ephesians?", "By grace through faith", "By keeping the law", "By our good works", "By being born in Israel", "Ephesians", 2, 8),
        q(NT, "What are we told to put on to stand against the wiles of the devil?", "The whole armour of God", "Sackcloth and ashes", "A priest's robe", "A crown of gold", "Ephesians", 6, 11),
        q(NT, "\"I can do all things through Christ which strengtheneth me\" is in which letter?", "Philippians", "Romans", "Galatians", "Colossians", "Philippians", 4, 13),
        q(NT, "Who wrote to Timothy as \"my own son in the faith\"?", "Paul", "Peter", "John", "James", "1 Timothy", 1, 1, 2),
        q(NT, "\"Faith is the substance of things hoped for\" is in which book?", "Hebrews", "Jude", "Titus", "Romans", "Hebrews", 11, 1),
        q(NT, "Which book says that faith without works is dead?", "James", "Jude", "1 Peter", "Titus", "James", 2, 26),
        q(NT, "\"God is love\" is written in which letter?", "1 John", "Philemon", "2 Peter", "Galatians", "1 John", 4, 8),
        q(NT, "On which island was John when he saw the Revelation?", "Patmos", "Malta", "Crete", "Cyprus", "Revelation", 1, 9),
        q(NT, "To how many churches in Asia was the Revelation written?", "Seven", "Three", "Twelve", "Four", "Revelation", 1, 4),
        q(NT, "In the new Jerusalem, what will God wipe away from our eyes?", "All tears", "All sight", "Dust", "Sleep", "Revelation", 21, 4),

        // Life of Jesus
        q(JC, "In which town was Jesus born?", "Bethlehem", "Nazareth", "Jerusalem", "Capernaum", "Matthew", 2, 1),
        q(JC, "Where did Mary lay the baby Jesus?", "In a manger", "In a basket", "In a cradle of gold", "In the temple", "Luke", 2, 7),
        q(JC, "What gifts did the wise men bring?", "Gold, frankincense and myrrh", "Silver, oil and wine", "Bread, fish and honey", "Lambs, doves and grain", "Matthew", 2, 11),
        q(JC, "How old was Jesus when He went up with His parents to Jerusalem for the feast and stayed in the temple?", "Twelve", "Seven", "Thirty", "Sixteen", "Luke", 2, 42),
        q(JC, "What was Jesus' trade before His ministry?", "A carpenter", "A fisherman", "A shepherd", "A tentmaker", "Mark", 6, 3),
        q(JC, "In which river was Jesus baptized?", "The Jordan", "The Nile", "The Euphrates", "The Tigris", "Mark", 1, 9),
        q(JC, "How long did Jesus fast in the wilderness?", "Forty days and forty nights", "Seven days", "Three days and three nights", "Twelve days", "Matthew", 4, 2),
        q(JC, "Where did Jesus do His first miracle?", "Cana of Galilee", "Bethany", "Jericho", "Nazareth", "John", 2, 11),
        q(JC, "About how many men ate when Jesus fed the crowd with five loaves and two fishes?", "Five thousand", "Five hundred", "One thousand", "Twelve thousand", "Matthew", 14, 21),
        q(JC, "Which disciple walked on the water to go to Jesus?", "Peter", "John", "Andrew", "Thomas", "Matthew", 14, 29),
        q(JC, "Who appeared talking with Jesus when He was transfigured?", "Moses and Elias", "Abraham and David", "Noah and Daniel", "Isaiah and Jeremiah", "Matthew", 17, 3),
        q(JC, "Which rich tax collector climbed a sycomore tree to see Jesus?", "Zacchaeus", "Matthew", "Nicodemus", "Bartimaeus", "Luke", 19, 2, 4),
        q(JC, "Which friend did Jesus call out of the grave, saying \"come forth\"?", "Lazarus", "Jairus", "Simon", "Joseph", "John", 11, 43),
        q(JC, "On what did Jesus sit as He came into Jerusalem?", "A young ass", "A horse", "A camel", "A chariot", "John", 12, 14),
        q(JC, "What did the crowds cry out as Jesus rode into Jerusalem?", "Hosanna", "Crucify him", "Amen", "Hallelujah", "Matthew", 21, 9),
        q(JC, "What did Jesus call the first and great commandment?", "Love the Lord thy God with all thy heart", "Keep the sabbath day", "Honour thy father and mother", "Thou shalt not steal", "Matthew", 22, 36, 37),
        q(JC, "For how many pieces of silver did Judas agree to betray Jesus?", "Thirty", "Ten", "Fifty", "One hundred", "Matthew", 26, 15),
        q(JC, "Where did Jesus go to pray before He was taken?", "Gethsemane", "Bethlehem", "Capernaum", "Emmaus", "Matthew", 26, 36),
        q(JC, "How many times did Jesus say Peter would deny Him before the cock crew?", "Three times", "Once", "Seven times", "Twice", "Matthew", 26, 34),
        q(JC, "Who washed his hands before the crowd at Jesus' trial?", "Pilate", "Herod", "Caiaphas", "Barabbas", "Matthew", 27, 24),
        q(JC, "Who was made to carry the cross of Jesus?", "Simon of Cyrene", "Simon Peter", "Joseph of Arimathaea", "Nicodemus", "Matthew", 27, 32),
        q(JC, "What does Golgotha mean?", "A place of a skull", "House of bread", "Garden of olives", "City of peace", "Matthew", 27, 33),
        q(JC, "What did Jesus say on the cross just before He gave up the ghost, in John's Gospel?", "It is finished", "I thirst", "Peace be still", "Follow me", "John", 19, 30),
        q(JC, "To whom did the risen Jesus appear first?", "Mary Magdalene", "Peter", "His mother Mary", "Thomas", "Mark", 16, 9),
        q(JC, "On which day did Christ rise again, according to the scriptures?", "The third day", "The seventh day", "The first day of the month", "The fortieth day", "1 Corinthians", 15, 4),
        q(JC, "Which disciple said he would not believe unless he saw the print of the nails?", "Thomas", "Peter", "Philip", "Andrew", "John", 20, 25),
        q(JC, "For how many days was the risen Jesus seen by the apostles before He was taken up?", "Forty days", "Seven days", "Three days", "Fifty days", "Acts", 1, 3),
        q(JC, "From which mount did the apostles return after Jesus was taken up?", "The mount called Olivet", "Mount Sinai", "Mount Carmel", "Mount Zion", "Acts", 1, 12),
        q(JC, "Jesus said, \"I am the way, the truth, and the...\"", "Life", "Light", "Door", "Vine", "John", 14, 6),

        // Psalms and Proverbs
        q(PP, "\"The LORD is my shepherd; I shall not...\"", "Want", "Fear", "Fall", "Wander", "Psalms", 23, 1),
        q(PP, "\"Thou preparest a table before me in the presence of...\"", "Mine enemies", "My friends", "The angels", "The king", "Psalms", 23, 5),
        q(PP, "\"Thy word is a lamp unto my feet, and a light unto my...\"", "Path", "Eyes", "Heart", "House", "Psalms", 119, 105),
        q(PP, "\"Be still, and know that...\"", "I am God", "I am near", "All is well", "I hear thee", "Psalms", 46, 10),
        q(PP, "\"This is the day which the LORD hath made; we will...\"", "Rejoice and be glad in it", "Rest and be still in it", "Work and labour in it", "Fast and pray in it", "Psalms", 118, 24),
        q(PP, "\"Let every thing that hath breath...\"", "Praise the LORD", "Bless the king", "Fear the night", "Rest in peace", "Psalms", 150, 6),
        q(PP, "The blessed man walketh not in the counsel of whom?", "The ungodly", "The wise", "The elders", "The priests", "Psalms", 1, 1),
        q(PP, "What do the heavens declare?", "The glory of God", "The coming storm", "The end of days", "The seasons", "Psalms", 19, 1),
        q(PP, "\"The LORD is my light and my salvation; whom shall I...\"", "Fear", "Follow", "Serve", "Call", "Psalms", 27, 1),
        q(PP, "\"O taste and see that the LORD is...\"", "Good", "Great", "Near", "Holy", "Psalms", 34, 8),
        q(PP, "\"Delight thyself also in the LORD; and he shall give thee...\"", "The desires of thine heart", "Riches and honour", "A long life", "Rest from thy labour", "Psalms", 37, 4),
        q(PP, "\"Create in me a clean heart, O God; and renew a right...\"", "Spirit within me", "Mind within me", "Song within me", "Path before me", "Psalms", 51, 10),
        q(PP, "\"So teach us to number our...\"", "Days", "Blessings", "Steps", "Sins", "Psalms", 90, 12),
        q(PP, "He that dwelleth in the secret place of the most High shall abide under what?", "The shadow of the Almighty", "The roof of the temple", "The cloud by day", "The stars of heaven", "Psalms", 91, 1),
        q(PP, "\"Enter into his gates with thanksgiving, and into his courts with...\"", "Praise", "Silence", "Fasting", "Gifts", "Psalms", 100, 4),
        q(PP, "How far has the LORD removed our transgressions from us?", "As far as the east is from the west", "As high as the heaven", "As deep as the sea", "As far as the ends of the earth", "Psalms", 103, 12),
        q(PP, "\"I will lift up mine eyes unto the...\"", "Hills", "Heavens", "Temple", "Sea", "Psalms", 121, 1),
        q(PP, "\"I will praise thee; for I am fearfully and...\"", "Wonderfully made", "Greatly loved", "Freely forgiven", "Richly blessed", "Psalms", 139, 14),
        q(PP, "Whose proverbs does the book of Proverbs say these are?", "Solomon the son of David", "David the son of Jesse", "Moses the man of God", "Asaph the singer", "Proverbs", 1, 1),
        q(PP, "\"The fear of the LORD is the beginning of...\"", "Knowledge", "Sorrow", "Riches", "Strength", "Proverbs", 1, 7),
        q(PP, "\"Trust in the LORD with all thine heart; and lean not unto...\"", "Thine own understanding", "Thine own strength", "The arm of flesh", "The wisdom of men", "Proverbs", 3, 5),
        q(PP, "\"Keep thy heart with all diligence; for out of it are...\"", "The issues of life", "The words of thy mouth", "Thy hopes and dreams", "Thy riches", "Proverbs", 4, 23),
        q(PP, "\"Go to the ___, thou sluggard; consider her ways, and be wise.\"", "Ant", "Bee", "Eagle", "Spider", "Proverbs", 6, 6),
        q(PP, "\"A soft answer turneth away...\"", "Wrath", "Friends", "Trouble", "Fools", "Proverbs", 15, 1),
        q(PP, "\"Pride goeth before...\"", "Destruction", "Honour", "Wisdom", "Riches", "Proverbs", 16, 18),
        q(PP, "\"A friend loveth at all...\"", "Times", "Costs", "Feasts", "Hours", "Proverbs", 17, 17),
        q(PP, "\"The name of the LORD is a strong...\"", "Tower", "Wall", "Sword", "Rock", "Proverbs", 18, 10),
        q(PP, "\"Train up a child in the way he should go: and when he is old, he will...\"", "Not depart from it", "Thank thee for it", "Teach it to others", "Remember thy words", "Proverbs", 22, 6),
        q(PP, "Who can find a virtuous woman? Her price is far above what?", "Rubies", "Gold", "Silver", "Pearls", "Proverbs", 31, 10),

        // People of the Bible
        q(PE, "Who gave names to all the cattle and the fowl of the air?", "Adam", "Noah", "Abraham", "Enoch", "Genesis", 2, 20),
        q(PE, "Who was called the mother of all living?", "Eve", "Sarah", "Rebekah", "Rachel", "Genesis", 3, 20),
        q(PE, "Who rose up against his brother Abel and slew him?", "Cain", "Seth", "Esau", "Lamech", "Genesis", 4, 8),
        q(PE, "Who walked with God, and was not, for God took him?", "Enoch", "Elijah", "Methuselah", "Noah", "Genesis", 5, 24),
        q(PE, "Who lived nine hundred sixty and nine years?", "Methuselah", "Adam", "Noah", "Enoch", "Genesis", 5, 27),
        q(PE, "Who laughed within herself when she heard she would have a son in old age?", "Sarah", "Rebekah", "Leah", "Hannah", "Genesis", 18, 12),
        q(PE, "Which son of Israel was given a coat of many colours?", "Joseph", "Benjamin", "Reuben", "Judah", "Genesis", 37, 3),
        q(PE, "Who was named because he was drawn out of the water?", "Moses", "Aaron", "Joshua", "Samuel", "Exodus", 2, 10),
        q(PE, "Who was Moses' brother, who could speak well?", "Aaron", "Caleb", "Joshua", "Levi", "Exodus", 4, 14),
        q(PE, "After Moses died, whom did the LORD tell to lead Israel over Jordan?", "Joshua", "Caleb", "Aaron", "Gideon", "Joshua", 1, 1, 2),
        q(PE, "Which prophetess judged Israel under a palm tree?", "Deborah", "Miriam", "Huldah", "Anna", "Judges", 4, 4, 5),
        q(PE, "Who said, \"whither thou goest, I will go\"?", "Ruth", "Naomi", "Orpah", "Esther", "Ruth", 1, 16),
        q(PE, "Whom did Ruth marry?", "Boaz", "Obed", "Jesse", "Elimelech", "Ruth", 4, 13),
        q(PE, "Who prayed for a son and named him Samuel?", "Hannah", "Elisabeth", "Sarah", "Rachel", "1 Samuel", 1, 20),
        q(PE, "Whose soul was knit with the soul of David?", "Jonathan", "Saul", "Absalom", "Joab", "1 Samuel", 18, 1),
        q(PE, "Which prophet said to David, \"Thou art the man\"?", "Nathan", "Samuel", "Elijah", "Gad", "2 Samuel", 12, 7),
        q(PE, "Who came to prove Solomon with hard questions?", "The queen of Sheba", "Pharaoh's daughter", "Queen Esther", "Queen Jezebel", "1 Kings", 10, 1),
        q(PE, "Who asked Elijah for a double portion of his spirit?", "Elisha", "Jonah", "Obadiah", "Ahab", "2 Kings", 2, 9),
        q(PE, "Who said, \"the LORD gave, and the LORD hath taken away\"?", "Job", "David", "Jeremiah", "Solomon", "Job", 1, 20, 21),
        q(PE, "Who brought up Esther as his own daughter?", "Mordecai", "Haman", "Ahasuerus", "Nehemiah", "Esther", 2, 7),
        q(PE, "Who was the father of John the Baptist?", "Zacharias", "Joseph", "Simeon", "Zebedee", "Luke", 1, 13),
        q(PE, "Who was the mother of John the Baptist?", "Elisabeth", "Mary", "Anna", "Martha", "Luke", 1, 57),
        q(PE, "Which just and devout man in Jerusalem waited for the consolation of Israel?", "Simeon", "Nicodemus", "Zacharias", "Joseph", "Luke", 2, 25),
        q(PE, "Which prophetess, of the tribe of Aser, saw the baby Jesus in the temple?", "Anna", "Deborah", "Huldah", "Miriam", "Luke", 2, 36),
        q(PE, "Who sat at Jesus' feet and heard His word while her sister served?", "Mary", "Martha", "Salome", "Joanna", "Luke", 10, 39),
        q(PE, "Who was sitting at the receipt of custom when Jesus said \"Follow me\"?", "Matthew", "Zacchaeus", "Peter", "Philip", "Matthew", 9, 9),
        q(PE, "Who was Simon Peter's brother, also a fisherman?", "Andrew", "James", "John", "Philip", "Matthew", 4, 18),
        q(PE, "Who was the father of James and John?", "Zebedee", "Alphaeus", "Jonas", "Joseph", "Matthew", 4, 21),
        q(PE, "Which two brothers did Jesus name Boanerges, the sons of thunder?", "James and John", "Peter and Andrew", "Philip and Bartholomew", "Simon and Jude", "Mark", 3, 17),
        q(PE, "Which seller of purple from Thyatira had her heart opened by the Lord?", "Lydia", "Priscilla", "Dorcas", "Phebe", "Acts", 16, 14),
        q(PE, "What was the name of Timothy's grandmother?", "Lois", "Eunice", "Lydia", "Chloe", "2 Timothy", 1, 5),

        // Easy for kids
        q(KD, "Who made the heaven and the earth?", "God", "Angels", "Adam", "Noah", "Genesis", 1, 1),
        q(KD, "What did God make first, when He said \"Let there be...\"?", "Light", "Fish", "Trees", "People", "Genesis", 1, 3),
        q(KD, "In how many days did the LORD make heaven and earth?", "Six days", "One day", "Forty days", "Ten days", "Exodus", 20, 11),
        q(KD, "What was the name of the garden God planted?", "Eden", "Gethsemane", "Bethany", "Canaan", "Genesis", 2, 8),
        q(KD, "Who was the first man?", "Adam", "Noah", "Moses", "David", "1 Corinthians", 15, 45),
        q(KD, "Which creature tricked Eve?", "The serpent", "A lion", "A fox", "A raven", "Genesis", 3, 13),
        q(KD, "What did God tell Noah to make?", "An ark", "A tower", "A temple", "A city", "Genesis", 6, 14),
        q(KD, "How many days and nights did the rain fall in Noah's flood?", "Forty", "Seven", "Seventy", "Three", "Genesis", 7, 12),
        q(KD, "Which bird came back to Noah with an olive leaf?", "A dove", "A raven", "An eagle", "A sparrow", "Genesis", 8, 11),
        q(KD, "What did baby Moses' mother lay him in by the river?", "An ark of bulrushes", "A wooden ship", "A clay pot", "A fishing net", "Exodus", 2, 3),
        q(KD, "What did God write on the tables of stone for Moses?", "The ten commandments", "A map", "The names of the tribes", "A song", "Deuteronomy", 10, 4),
        q(KD, "Which sea did God's people pass through as if on dry land?", "The Red sea", "The Dead sea", "The sea of Galilee", "The great sea", "Hebrews", 11, 29),
        q(KD, "What was young David doing when Samuel came to anoint a king?", "Keeping the sheep", "Fishing", "Building a house", "Sleeping", "1 Samuel", 16, 11),
        q(KD, "Who beat the giant Goliath?", "David", "Saul", "Samson", "Jonathan", "1 Samuel", 17, 50),
        q(KD, "Who said, \"My God hath sent his angel, and hath shut the lions' mouths\"?", "Daniel", "Jonah", "Moses", "Elijah", "Daniel", 6, 22),
        q(KD, "Who was in the belly of a great fish for three days and three nights?", "Jonah", "Peter", "Noah", "Paul", "Jonah", 1, 17),
        q(KD, "What was the name of Jesus' mother?", "Mary", "Martha", "Sarah", "Ruth", "Matthew", 1, 18),
        q(KD, "Who were keeping watch over their flock when the angel told of Jesus' birth?", "Shepherds", "Kings", "Fishermen", "Soldiers", "Luke", 2, 8),
        q(KD, "What did the wise men follow to find the young child Jesus?", "A star", "A cloud", "A river", "A road sign", "Matthew", 2, 9),
        q(KD, "What did Jesus turn the water into at the wedding?", "Wine", "Milk", "Honey", "Oil", "John", 2, 9),
        q(KD, "How many apostles did Jesus choose?", "Twelve", "Ten", "Seven", "Three", "Luke", 6, 13),
        q(KD, "What did Jesus say to the wind and the sea in the storm?", "Peace, be still", "Go away", "Be louder", "Come here", "Mark", 4, 39),
        q(KD, "What did the boy have that Jesus used to feed many people?", "Five barley loaves and two small fishes", "Ten apples", "A pot of soup", "Three cakes of figs", "John", 6, 9),
        q(KD, "What did Jesus say when the disciples sent little children away?", "Suffer the little children to come unto me", "Come back when you are older", "Wait outside", "Be quiet", "Mark", 10, 14),
        q(KD, "In Jesus' story, how many sheep did the shepherd leave to find the one that was lost?", "Ninety and nine", "Ten", "Fifty", "Twelve", "Luke", 15, 4),
        q(KD, "What did Jesus say He is, so that whoever follows Him will not walk in darkness?", "The light of the world", "The king of the hill", "The rock of ages", "The bread of the angels", "John", 8, 12),
        q(KD, "What did Jesus do when He came to the grave of His friend Lazarus?", "He wept", "He laughed", "He ran away", "He slept", "John", 11, 35),
        q(KD, "How does the Lord's Prayer begin?", "Our Father which art in heaven", "Now I lay me down to sleep", "God is great, God is good", "The Lord is my shepherd", "Matthew", 6, 9),
        q(KD, "What does the Bible tell children to do with their parents?", "Obey them in the Lord", "Ignore them", "Argue with them", "Hide from them", "Ephesians", 6, 1),
    )
}
