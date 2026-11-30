package com.prayerkey.manna.data.discover

/** One book of the Bible: who wrote it, what it is about, and one verse to remember it by. */
data class LearnBook(
    val name: String,
    val group: String,
    val author: String,
    val about: String,
    val key: LearnRef,
)

object LearnBooks {

    val groups = listOf("Law", "History", "Poetry", "Prophets", "Gospels", "Acts", "Letters", "Revelation")

    private fun b(name: String, group: String, author: String, about: String, key: LearnRef) =
        LearnBook(name, group, author, about, key)

    val all: List<LearnBook> = listOf(
        b("Genesis", "Law", "Moses, traditionally", "Beginnings: creation, the fall, the flood, and God's promise to Abraham and his family.", r("Genesis", 1, 1)),
        b("Exodus", "Law", "Moses, traditionally", "God sets Israel free from Egypt and gives His law at Mount Sinai.", r("Exodus", 20, 2)),
        b("Leviticus", "Law", "Moses, traditionally", "How a holy God lives among His people: offerings, priests and feasts.", r("Leviticus", 19, 2)),
        b("Numbers", "Law", "Moses, traditionally", "Forty years in the wilderness, from Sinai to the edge of the promised land.", r("Numbers", 6, 24, 26)),
        b("Deuteronomy", "Law", "Moses, traditionally", "Moses gives the law again to a new generation before they enter the land.", r("Deuteronomy", 6, 5)),

        b("Joshua", "History", "Joshua, traditionally", "Israel crosses the Jordan and settles in the promised land.", r("Joshua", 1, 9)),
        b("Judges", "History", "Samuel, traditionally", "Again and again the people turn away, cry out, and God sends someone to save them.", r("Judges", 21, 25)),
        b("Ruth", "History", "Samuel, traditionally", "A loyal widow finds a home among God's people and becomes the great grandmother of King David.", r("Ruth", 1, 16)),
        b("1 Samuel", "History", "Samuel, with Nathan and Gad, traditionally", "Samuel the prophet, Saul the first king, and the rise of young David.", r("1 Samuel", 16, 7)),
        b("2 Samuel", "History", "Nathan and Gad, traditionally", "David reigns as king, falls into sin, and receives God's promise of a lasting throne.", r("2 Samuel", 7, 16)),
        b("1 Kings", "History", "Jeremiah, traditionally", "Solomon builds the temple, the kingdom splits in two, and Elijah stands for God.", r("1 Kings", 18, 21)),
        b("2 Kings", "History", "Jeremiah, traditionally", "Elisha's ministry, and both kingdoms drifting from God until they are taken into exile.", r("2 Kings", 6, 16)),
        b("1 Chronicles", "History", "Ezra, traditionally", "Israel's story told again from Adam to David, with the temple in view.", r("1 Chronicles", 16, 34)),
        b("2 Chronicles", "History", "Ezra, traditionally", "From Solomon to the exile, with a focus on Judah, its kings and the temple.", r("2 Chronicles", 7, 14)),
        b("Ezra", "History", "Ezra, traditionally", "The people come home from Babylon and rebuild the temple.", r("Ezra", 7, 10)),
        b("Nehemiah", "History", "Nehemiah", "Jerusalem's walls are rebuilt and the people turn back to God's word.", r("Nehemiah", 8, 10)),
        b("Esther", "History", "Unknown", "A Jewish queen risks her life to save her people.", r("Esther", 4, 14)),

        b("Job", "Poetry", "Unknown", "A good man suffers greatly, asks hard questions, and meets God.", r("Job", 19, 25)),
        b("Psalms", "Poetry", "David and others", "One hundred and fifty songs and prayers for every season of life.", r("Psalms", 23, 1)),
        b("Proverbs", "Poetry", "Mostly Solomon", "Short sayings of wisdom for everyday life.", r("Proverbs", 3, 5)),
        b("Ecclesiastes", "Poetry", "Solomon, traditionally", "Life under the sun feels empty without God.", r("Ecclesiastes", 12, 13)),
        b("Song of Solomon", "Poetry", "Solomon, traditionally", "A love song between a bride and her beloved.", r("Song of Solomon", 8, 7)),

        b("Isaiah", "Prophets", "Isaiah", "Warning and comfort, and the coming Servant who suffers for His people.", r("Isaiah", 53, 5)),
        b("Jeremiah", "Prophets", "Jeremiah", "The weeping prophet warns Judah and promises a new covenant.", r("Jeremiah", 29, 11)),
        b("Lamentations", "Prophets", "Jeremiah, traditionally", "Grief over fallen Jerusalem, with hope in God's mercies.", r("Lamentations", 3, 22, 23)),
        b("Ezekiel", "Prophets", "Ezekiel", "Visions of God's glory in exile, and dry bones brought to life.", r("Ezekiel", 36, 26)),
        b("Daniel", "Prophets", "Daniel", "Staying faithful in Babylon, and visions of God's kingdom.", r("Daniel", 3, 17)),
        b("Hosea", "Prophets", "Hosea", "A prophet's love for an unfaithful wife shows God's love for His people.", r("Hosea", 14, 4)),
        b("Joel", "Prophets", "Joel", "A plague of locusts, a call to come back to God, and the promise of His Spirit.", r("Joel", 2, 28)),
        b("Amos", "Prophets", "Amos", "A shepherd calls God's people to do right by the poor.", r("Amos", 5, 24)),
        b("Obadiah", "Prophets", "Obadiah", "Judgment on proud Edom for turning against Israel.", r("Obadiah", 1, 15)),
        b("Jonah", "Prophets", "Jonah, traditionally", "A runaway prophet, a great fish, and God's mercy to Nineveh.", r("Jonah", 2, 9)),
        b("Micah", "Prophets", "Micah", "Do justly, love mercy, and look for a ruler from Bethlehem.", r("Micah", 6, 8)),
        b("Nahum", "Prophets", "Nahum", "The fall of Nineveh, and the LORD as a safe place in trouble.", r("Nahum", 1, 7)),
        b("Habakkuk", "Prophets", "Habakkuk", "A prophet brings his questions to God and learns to trust Him.", r("Habakkuk", 2, 4)),
        b("Zephaniah", "Prophets", "Zephaniah", "The day of the LORD, and God rejoicing over His people with singing.", r("Zephaniah", 3, 17)),
        b("Haggai", "Prophets", "Haggai", "Get back to rebuilding God's house.", r("Haggai", 2, 9)),
        b("Zechariah", "Prophets", "Zechariah", "Visions of hope, and a humble king coming to Jerusalem.", r("Zechariah", 4, 6)),
        b("Malachi", "Prophets", "Malachi", "The last Old Testament prophet calls the people back to honest worship.", r("Malachi", 3, 10)),

        b("Matthew", "Gospels", "Matthew, traditionally", "Jesus is the promised King, with the Sermon on the Mount.", r("Matthew", 28, 19)),
        b("Mark", "Gospels", "John Mark, traditionally", "Jesus the servant, told quickly and full of action.", r("Mark", 10, 45)),
        b("Luke", "Gospels", "Luke, traditionally", "Jesus the Saviour of all, with care for the poor and the left out.", r("Luke", 19, 10)),
        b("John", "Gospels", "The apostle John, traditionally", "Signs and sayings that show Jesus is the Son of God.", r("John", 3, 16)),

        b("Acts", "Acts", "Luke, traditionally", "The Holy Spirit comes and the church spreads from Jerusalem to Rome.", r("Acts", 1, 8)),

        b("Romans", "Letters", "Paul", "The good news explained: all have sinned, and all can be made right with God by faith.", r("Romans", 1, 16)),
        b("1 Corinthians", "Letters", "Paul", "Help for a troubled church, including the great chapter on love.", r("1 Corinthians", 13, 13)),
        b("2 Corinthians", "Letters", "Paul", "Strength in weakness and comfort in trouble.", r("2 Corinthians", 12, 9)),
        b("Galatians", "Letters", "Paul", "Freedom in Christ, not by keeping the law.", r("Galatians", 2, 20)),
        b("Ephesians", "Letters", "Paul", "Who we are in Christ and how to live together as His church.", r("Ephesians", 2, 8)),
        b("Philippians", "Letters", "Paul", "A letter of joy written from prison.", r("Philippians", 4, 4)),
        b("Colossians", "Letters", "Paul", "Christ is over all things, so live for Him in everything.", r("Colossians", 3, 23)),
        b("1 Thessalonians", "Letters", "Paul", "Encouragement for a young church, and the hope of Christ's return.", r("1 Thessalonians", 5, 16, 18)),
        b("2 Thessalonians", "Letters", "Paul", "Stand firm and keep working while you wait for the Lord.", r("2 Thessalonians", 3, 3)),
        b("1 Timothy", "Letters", "Paul", "Guidance for a young pastor on caring for a church.", r("1 Timothy", 4, 12)),
        b("2 Timothy", "Letters", "Paul", "Paul's last letter: hold on to the faith and preach the word.", r("2 Timothy", 3, 16)),
        b("Titus", "Letters", "Paul", "Setting things in order in the churches of Crete.", r("Titus", 3, 5)),
        b("Philemon", "Letters", "Paul", "A plea to welcome back a runaway slave as a brother.", r("Philemon", 1, 16)),
        b("Hebrews", "Letters", "Unknown", "Jesus is greater: the great high priest and the once for all sacrifice.", r("Hebrews", 12, 2)),
        b("James", "Letters", "James, traditionally the brother of Jesus", "Real faith shows in how we live.", r("James", 1, 22)),
        b("1 Peter", "Letters", "Peter", "Hope and holy living when life is hard.", r("1 Peter", 5, 7)),
        b("2 Peter", "Letters", "Peter", "Grow in grace and watch out for false teachers.", r("2 Peter", 3, 9)),
        b("1 John", "Letters", "The apostle John, traditionally", "God is light and God is love, so we can know we have eternal life.", r("1 John", 1, 9)),
        b("2 John", "Letters", "The apostle John, traditionally", "Walk in truth and love.", r("2 John", 1, 6)),
        b("3 John", "Letters", "The apostle John, traditionally", "Thanks for a friend who welcomes faithful workers.", r("3 John", 1, 4)),
        b("Jude", "Letters", "Jude", "Hold on to the faith, and God will keep you from falling.", r("Jude", 1, 24)),

        b("Revelation", "Revelation", "John", "Visions of the end, and of Christ who makes all things new.", r("Revelation", 21, 5)),
    )
}
