package com.prayerkey.manna.data

import kotlin.test.*

class PersonalPrayerTest {
    @Test fun lossAndForgivenessKeepTheSpeaker() {
        val grief = PersonalPrayer.compose("My mother died yesterday and I cannot sleep")
        assertContains(grief.prayer, "awake")
        assertFalse(grief.prayer.contains("her body"))
        assertContains(PersonalPrayer.compose("I need to forgive my brother").prayer, "for me")
        assertContains(PersonalPrayer.compose("My wife lost her father yesterday").title, "wife")
        assertContains(PersonalPrayer.compose("Pray for Grace as she grieves her son").title, "Grace")
    }
    @Test fun ambiguousWordsAndSilence() {
        assertEquals("While I wait", PersonalPrayer.compose("I am waiting for test results").title)
        assertFalse(PersonalPrayer.compose("school test results").title == "While I wait")
        assertContains(PersonalPrayer.compose("I am angry with God").prayer, "anger")
        assertContains(PersonalPrayer.compose("I have no words").prayer, "silence")
        assertContains(PersonalPrayer.compose("I miss my dad today").prayer, "distance")
        assertContains(PersonalPrayer.compose("I lost my job and rent is due on Friday").prayer, "rent")
        assertContains(PersonalPrayer.compose("Please pray for my family").prayer, "home")
        assertContains(PersonalPrayer.compose("Thank you God for my new job").prayer, "thank You")
    }
    @Test fun guidedPrayerPreservesTheRequestAndThePrayer() {
        val request = "My daughter has surgery tomorrow and I am scared"
        val p = PersonalPrayer.compose(request)
        assertContains(p.prayer, "her body")
        assertContains(p.prayer, "my fears")
        val steps = PersonalPrayer.guide(request,p).steps
        assertEquals(p.prayer,steps.filter { it.kind == PrayerMachine.Kind.Ask }.joinToString("\n\n"){ it.text })
        assertEquals(PrayerMachine.Kind.Amen,steps.last().kind)
    }
}
