package com.prayerkey.manna.data

private val PluralPsalm = Regex("""\bPsalms(?=\s+\d)""")

/**
 * A reference as a reader says it: one psalm is a Psalm. "Psalms 23:1"
 * shows as "Psalm 23:1". Only for showing; stored keys keep the book's
 * own name so saved verses, highlights and lookups still match.
 */
fun readableRef(reference: String): String = reference.replace(PluralPsalm, "Psalm")
