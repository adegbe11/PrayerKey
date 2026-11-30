package com.prayerkey.manna.data.discover

/** Who God says I am, because I belong to Jesus. Each line stands on its verse. */
internal object DeckInChrist {
    private fun c(title: String, refs: String, meaning: String, declare: String) =
        deckCard(title, refs = refs, meaning = meaning, pray = declare)

    val cards: List<DeckCard> = listOf(
        c(
            "I am a new creation", "2 Corinthians 5:17",
            "When you came to Christ, you were not just tidied up. You were made new, and the old life is gone.",
            "The old me is gone. In Christ I am brand new.",
        ),
        c(
            "I am a child of God", "John 1:12",
            "Everyone who receives Jesus is given the right to be called God's child. You belong in His family.",
            "I have received Jesus. I am a child of God.",
        ),
        c(
            "I am forgiven", "Colossians 2:13",
            "God has forgiven all your sins. Not some of them. All of them.",
            "I am forgiven, completely. I will not carry what God has taken away.",
        ),
        c(
            "I am not condemned", "Romans 8:1",
            "If you are in Christ, there is no sentence hanging over you. God does not condemn you.",
            "There is no condemnation for me. I am in Christ Jesus.",
        ),
        c(
            "I am deeply loved", "Romans 8:38-39",
            "Nothing in life or death, nothing now or later, can cut you off from God's love in Christ.",
            "Nothing can separate me from the love of God.",
        ),
        c(
            "I am chosen", "Ephesians 1:4",
            "God chose you in Christ before the world was made. You were never an afterthought.",
            "God chose me before the world began. I am wanted.",
        ),
        c(
            "I am adopted by God", "Ephesians 1:5",
            "God adopted you into His family through Jesus, and it gave Him pleasure to do it.",
            "I am adopted. God was glad to make me His own.",
        ),
        c(
            "I am redeemed", "Colossians 1:14",
            "To redeem means to buy back. Jesus paid with His own blood to set you free.",
            "I have been bought back by the blood of Jesus.",
        ),
        c(
            "I am justified", "Romans 3:24",
            "Justified means declared right with God. It is a free gift of His grace, not a reward for being good.",
            "God has declared me right with Him, freely, by His grace.",
        ),
        c(
            "I have peace with God", "Romans 5:1",
            "The war between you and God is over. Through Jesus you are at peace with Him.",
            "I am at peace with God through my Lord Jesus Christ.",
        ),
        c(
            "I am God's workmanship", "Ephesians 2:10",
            "You are something God made, on purpose, for good works He planned ahead of time.",
            "I am God's handiwork, made for the good things He prepared for me.",
        ),
        c(
            "I am a temple of the Holy Spirit", "1 Corinthians 6:19",
            "The Holy Spirit lives in you. Your body is His home, and you are not your own.",
            "The Holy Spirit lives in me. My body belongs to God.",
        ),
        c(
            "I am bought with a price", "1 Corinthians 6:20",
            "You were costly to God. He paid for you, so you can honour Him with your body and your life.",
            "I was bought with a price. I will honour God with my life.",
        ),
        c(
            "I am a friend of Jesus", "John 15:15",
            "Jesus does not only call you His servant. He calls you His friend and tells you what the Father said.",
            "Jesus calls me friend.",
        ),
        c(
            "I am complete in Him", "Colossians 2:10",
            "Everything you need for life with God you already have in Christ. Nothing is missing.",
            "I am complete in Christ. I lack nothing I need.",
        ),
        c(
            "I am free", "John 8:36",
            "When Jesus sets you free, you are really free, all the way through.",
            "The Son has set me free, and I am free indeed.",
        ),
        c(
            "I am more than a conqueror", "Romans 8:37",
            "Hard things still come, but they do not win. Through the One who loves you, you come through on top.",
            "In all these things I am more than a conqueror through Him who loves me.",
        ),
        c(
            "I am the salt of the earth", "Matthew 5:13",
            "Salt gives flavour and keeps things from going bad. Your life makes a difference where God has put you.",
            "I am salt where I live. My life makes a difference.",
        ),
        c(
            "I am the light of the world", "Matthew 5:14",
            "Jesus said this to ordinary people on a hillside. His light shines through you, and it is not meant to be hidden.",
            "I will not hide my light. Christ shines through me.",
        ),
        c(
            "I am a branch of the true vine", "John 15:5",
            "You do not have to strain to bear fruit. Stay joined to Jesus and the fruit will come.",
            "I abide in Jesus, and I will bear much fruit.",
        ),
        c(
            "I am seated with Christ", "Ephesians 2:6",
            "God has raised you up with Christ and seated you with Him in heavenly places. You share His place of rest and authority.",
            "I am seated with Christ in heavenly places.",
        ),
        c(
            "I am a citizen of heaven", "Philippians 3:20",
            "This world is not your final home. Your citizenship is in heaven, and you are waiting for your Saviour.",
            "My true home is heaven. I live here as its citizen.",
        ),
        c(
            "I am an heir of God", "Romans 8:17",
            "Children inherit from their father. You are an heir of God and share all of it with Christ.",
            "I am an heir of God and a joint heir with Christ.",
        ),
        c(
            "I am an ambassador for Christ", "2 Corinthians 5:20",
            "An ambassador speaks for their king in a foreign land. You represent Jesus wherever you go.",
            "I am an ambassador for Christ. I carry His message today.",
        ),
        c(
            "I am the righteousness of God in Him", "2 Corinthians 5:21",
            "Jesus took your sin, and you were given His righteousness. That is the great exchange.",
            "Jesus took my sin. In Him I am made the righteousness of God.",
        ),
        c(
            "I am sealed by the Holy Spirit", "Ephesians 1:13",
            "A seal marks something as owned and protected. The Holy Spirit is God's seal on you.",
            "I am sealed with the Holy Spirit. I belong to God.",
        ),
        c(
            "I am a royal priesthood", "1 Peter 2:9",
            "You are part of a chosen people, called out of darkness into His marvellous light to praise Him.",
            "I am chosen and royal. I was called out of darkness into His light.",
        ),
        c(
            "I have a sound mind", "2 Timothy 1:7",
            "Fear does not come from God. He has given you power, love and a sound mind.",
            "God has not given me a spirit of fear. I have power, love and a sound mind.",
        ),
        c(
            "I can do all things through Christ", "Philippians 4:13",
            "Paul wrote this from prison, about being content with much or little. Christ gives the strength for whatever comes.",
            "I can do all things through Christ who strengthens me.",
        ),
        c(
            "I am hidden with Christ in God", "Colossians 3:3",
            "Your real life is kept safe with Christ, in God. No one can reach in and take it.",
            "My life is hidden with Christ in God. I am safe.",
        ),
        c(
            "Christ lives in me", "Galatians 2:20",
            "The old self was crucified with Christ. Now Jesus lives in you, and you live by faith in Him who loved you.",
            "I live by faith in the Son of God, who loved me and gave Himself for me.",
        ),
        c(
            "I am part of His body", "1 Corinthians 12:27",
            "Every Christian is a part of the body of Christ. You have a place, and you are needed.",
            "I am part of the body of Christ. I belong and I am needed.",
        ),
        c(
            "I am reconciled to God", "2 Corinthians 5:18",
            "God has brought you back to Himself through Jesus, and given you the work of bringing others back too.",
            "I have been brought back to God, and I will help others come back.",
        ),
        c(
            "I am holy in His sight", "Colossians 1:22",
            "Through the death of Jesus you are presented to God holy, without blame and beyond reproach.",
            "Because of Jesus I am holy and blameless in God's sight.",
        ),
        c(
            "I have bold access to God", "Ephesians 3:12",
            "You do not need to stand at the door. Through faith in Christ you can come to God boldly and with confidence.",
            "I come to God with boldness and confidence through Christ.",
        ),
        c(
            "I am never alone", "Hebrews 13:5",
            "God Himself has said He will never leave you or forsake you.",
            "God will never leave me nor forsake me.",
        ),
        c(
            "I am a saint", "1 Corinthians 1:2",
            "Saint means one set apart for God. In Christ you are called to be one, along with everyone who calls on His name.",
            "I am set apart for God. I am called to be a saint.",
        ),
        c(
            "I am held in His hand", "John 10:28",
            "Jesus gives His sheep eternal life, and no one can snatch them out of His hand.",
            "No one can pluck me out of the hand of Jesus.",
        ),
        c(
            "I am anointed and established", "2 Corinthians 1:21-22",
            "God Himself makes you stand firm in Christ, has anointed you, and has put His Spirit in your heart as a promise.",
            "God has established me, anointed me and sealed me.",
        ),
        c(
            "He will finish His work in me", "Philippians 1:6",
            "God does not leave things half done. What He started in you, He will carry on to the end.",
            "God began a good work in me, and He will finish it.",
        ),
        c(
            "I am blessed with every spiritual blessing", "Ephesians 1:3",
            "Every spiritual blessing in heaven is already yours in Christ. You are not waiting to be blessed.",
            "I am blessed with every spiritual blessing in Christ.",
        ),
        c(
            "I am a member of God's household", "Ephesians 2:19",
            "You are no longer a stranger or outsider. You live in God's house with all His people.",
            "I am not a stranger. I am family in God's house.",
        ),
        c(
            "I overcome the world", "1 John 5:4",
            "Whoever is born of God overcomes the world, and the victory comes by faith.",
            "I am born of God. By faith I overcome the world.",
        ),
        c(
            "I have the mind of Christ", "1 Corinthians 2:16",
            "The Spirit helps you understand the things of God. You can think about life the way Jesus does.",
            "I have the mind of Christ.",
        ),
        c(
            "I have passed from death to life", "John 5:24",
            "Whoever hears Jesus and believes the Father has eternal life now, and will not come into condemnation.",
            "I have everlasting life. I have passed from death to life.",
        ),
        c(
            "I am a living stone", "1 Peter 2:5",
            "God is building a spiritual house, and you are one of its living stones.",
            "I am a living stone in the house God is building.",
        ),
        c(
            "I am kept by the power of God", "1 Peter 1:5",
            "Your faith is guarded by God's own power until the day salvation is fully revealed.",
            "I am kept by the power of God.",
        ),
    )
}
