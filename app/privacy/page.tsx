import InView from "@/components/home/InView";
import { ReadingHero, ReadingLayout, Section } from "@/components/reading/Reading";
import "@/components/reading/reading.css";

export const metadata = {
  title: "Privacy Policy — PrayerKey",
  description: "PrayerKey privacy policy: no account, no stored prayers, and how adverts and cookies work on the website.",
};

const TOC = [
  { id: "commitment",  label: "Our Commitment" },
  { id: "not-collected", label: "What We Do Not Collect" },
  { id: "processed",   label: "What Is Processed During Use" },
  { id: "app",         label: "The PrayerKey App" },
  { id: "cookies",     label: "Cookies and Local Storage" },
  { id: "adverts",     label: "Adverts on the Website" },
  { id: "third-party", label: "Third-Party Services" },
  { id: "children",    label: "Children's Privacy" },
  { id: "security",    label: "Data Security" },
  { id: "rights",      label: "Your Rights" },
  { id: "links",       label: "Links to Other Websites" },
  { id: "changes",     label: "Changes to This Policy" },
  { id: "contact",     label: "Contact Us" },
];

export default function PrivacyPage() {
  return (
    <div className="rd">
      <InView />
      <ReadingHero
        crumbs={[{ href: "/", label: "Home" }, { label: "Privacy Policy" }]}
        title="Privacy Policy"
        meta="Last updated: December 2026"
      />

      <ReadingLayout toc={TOC}>

        <Section id="commitment" title="Our Commitment to Your Privacy">
          <p>
            PrayerKey is built on a simple principle: you should be able to use a church tool without handing over
            your personal information to do it. We do not require you to create an account. We do not ask for your
            name, email address or phone number. We designed PrayerKey from the ground up to be as
            privacy-respecting as possible while still delivering useful features. This Privacy Policy explains
            what information is processed when you use PrayerKey, how it is used, and what your rights are.
          </p>
        </Section>

        <Section id="not-collected" title="Information We Do Not Collect">
          <p>
            Because PrayerKey requires no account or registration, we do not collect or store your name, email
            address, phone number, date of birth or any other personal identifier. We do not build a user profile
            for you. We do not store your prayer requests or the text of prayers generated for you after your
            session ends. We do not retain audio from live sermon sessions. Your personal faith journey is your own
            and PrayerKey has no interest in recording or monetising it.
          </p>
        </Section>

        <Section id="processed" title="Information That Is Processed During Use">
          <p>When you use PrayerKey, certain information is necessarily processed in order to deliver the service.</p>
          <p>
            When you use the prayer generator on the website, your prayer is composed in your browser from
            Scripture-based prayer patterns, and the text you type is not sent to PrayerKey to do this. Where a
            prayer is composed on our servers instead, the text you provide is processed in real time to produce
            the response you see on screen. It is not stored by PrayerKey after the request is completed.
          </p>
          <p>
            When you use the live sermon verse detection feature, audio from your microphone is processed by a
            speech recognition service that converts it to text. That text is then analysed to detect Bible verse
            references. The audio itself is not recorded or stored. The transcription is processed in memory and
            used only to identify verses in the moment.
          </p>
          <p>
            When you use Bible search, your search query is sent to our servers to find the matching verses and
            cross-references in the King James Version. The query is not stored after the response is returned.
          </p>
        </Section>

        <Section id="app" title="The PrayerKey App (iPhone and Android)">
          <p>
            The PrayerKey app has no account and no sign-in. Everything you write or keep in it, your journal,
            prayers, sermon notes, saved verses, memory verses, photos you attach, streaks and settings, is stored
            only on your phone. PrayerKey does not upload it, cannot see it, and has no copy of it. Deleting the app
            deletes it. If you want a copy, the app can create a backup file that you save or share yourself.
          </p>
          <p>
            A few features need the internet. When you ask for a prayer, the words you type are sent to
            prayerkey.com, a prayer is composed from Scripture and sent back, and the request is not stored. Bible
            search sends your search words to prayerkey.com. Translations other than the King James Version are
            fetched from bible-api.com using the verse reference. The audio Bible streams public-domain recordings
            from publicdomainaudiobibles.com. None of these requests carries your name or any account, because
            there is none.
          </p>
          <p>
            Church notes and spoken journal entries use the microphone, only while you are recording, and only
            after you allow it. Speech is turned into text by your phone: on iPhone by Apple&apos;s speech
            recognition, on the device itself where your iPhone supports it; on Android by your phone&apos;s speech
            service or an offline model downloaded once to your phone. A recording of the sermon is kept on your
            phone so the transcript can be improved later, and deleting the note deletes the recording. PrayerKey
            never receives your audio.
          </p>
          <p>
            On Android, a journal page can note the town it was written in. Only when you tap Add where you are
            does PrayerKey ask for your approximate location, and only after you allow it. Your phone turns it into
            a town name using Android&apos;s place lookup, which may contact Google to do so, and the town is saved
            with that page on your phone. PrayerKey never receives your location, and never reads it in the
            background. The iPhone app does not use location.
          </p>
          <p>
            Reminders are scheduled on your phone. If you turn on the journal lock, your phone&apos;s own Face ID,
            Touch ID or passcode check is used; PrayerKey never sees biometric data. The app contains no
            advertising, no analytics and no tracking of any kind, and it does not share data with anyone.
          </p>
        </Section>

        <Section id="cookies" title="Cookies and Local Storage">
          <p>
            PrayerKey may use browser cookies or local storage for basic session functionality, such as remembering
            your preferred Bible translation during a live sermon session. PrayerKey does not use its own cookies to
            follow you across other websites or build a behavioural profile of you. Where the website shows
            adverts, the companies that provide them may use cookies, as the next section explains.
          </p>
        </Section>

        <Section id="adverts" title="Adverts on the Website">
          <p>
            Some pages of prayerkey.com may show adverts, which help keep PrayerKey free. The PrayerKey app and the
            PrayerKey Live screens do not show adverts. Adverts are provided by Google AdSense. We do not give
            Google the prayers, prayer requests or journal entries you write.
          </p>
          <p>
            Third-party vendors, including Google, use cookies to serve adverts based on your earlier visits to this
            website or other websites. Google&apos;s use of advertising cookies enables it and its partners to serve
            adverts to you based on your visits to this site and other sites on the internet. Like most websites,
            showing an advert also shares technical details such as your IP address, your browser and the page you
            are on.
          </p>
          <p>
            You can turn off personalised advertising in{" "}
            <a href="https://www.google.com/settings/ads">Google&apos;s Ads Settings</a>, and opt out of some other
            vendors&apos; personalised advertising at <a href="https://www.aboutads.info">www.aboutads.info</a>. You can
            read <a href="https://policies.google.com/technologies/partner-sites">how Google uses information from
            sites that use its services</a>. If you are in the European Economic Area, the United Kingdom or
            Switzerland, you will be asked for your choice before cookies are used for personalised adverts.
          </p>
        </Section>

        <Section id="third-party" title="Third-Party Services">
          <p>
            PrayerKey uses third-party services, such as speech recognition and search providers, to power some of
            its features. These providers receive the minimum data necessary to process your request, specifically
            the text you provide or the audio from your microphone during a live session. These providers are bound
            by their own privacy policies and do not use your data to train their public models based on your
            individual requests. PrayerKey does not sell your data, or share what you write with advertisers or data
            brokers. Adverts on the website work as described above.
          </p>
        </Section>

        <Section id="children" title="Children's Privacy">
          <p>
            PrayerKey does not knowingly collect any information from children under the age of 13. The platform is
            intended for use by adults and church leaders. If you believe a child has submitted personal information
            through PrayerKey, please contact us and we will take appropriate action.
          </p>
        </Section>

        <Section id="security" title="Data Security">
          <p>
            All communication between your browser and PrayerKey is encrypted using HTTPS. We take reasonable
            technical measures to protect any data that passes through our systems. Because we do not store personal
            user data, the risk of a data breach exposing your information is significantly lower than platforms that
            build and maintain user databases.
          </p>
        </Section>

        <Section id="rights" title="Your Rights">
          <p>
            Because PrayerKey does not store personal data linked to your identity, there is generally no personal
            data for us to retrieve, correct or delete on your behalf. If you have used PrayerKey and have a specific
            concern about data that may have been retained, you may contact us at prayerkey.com and we will respond
            to your request in good faith.
          </p>
          <p>
            If you are located in the European Union or United Kingdom, you have rights under the GDPR and UK GDPR
            including the right to access, rectify and erase personal data. If you are located in California, you
            have rights under the CCPA. We respect these rights and will respond to legitimate requests.
          </p>
        </Section>

        <Section id="links" title="Links to Other Websites">
          <p>
            PrayerKey may contain links to external websites or resources. We are not responsible for the privacy
            practices of those sites. We encourage you to read the privacy policies of any external site you visit
            from a link on PrayerKey.
          </p>
        </Section>

        <Section id="changes" title="Changes to This Privacy Policy">
          <p>
            We may update this Privacy Policy from time to time to reflect changes in the service or in applicable
            law. When we make changes, we will update the date at the top of this page. We encourage you to review
            this page periodically. Continued use of PrayerKey after changes are posted means you accept the updated
            policy.
          </p>
        </Section>

        <Section id="contact" title="Contact Us">
          <p>
            If you have any questions about this Privacy Policy or how your data is handled when you use PrayerKey,
            please reach out to us through the PrayerKey website at prayerkey.com. We take privacy seriously and
            will respond to all genuine enquiries.
          </p>
        </Section>

        <p className="rd-after">
          Questions about this policy? Write to <a href="mailto:support@prayerkey.com">support@prayerkey.com</a>, or read
          the <a href="/terms">Terms of Service</a>.
        </p>

      </ReadingLayout>
    </div>
  );
}
