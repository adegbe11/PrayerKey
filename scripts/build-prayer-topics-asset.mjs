/**
 * Bakes the prayer deck into the Android app as an offline asset.
 *
 * The deck was the only part of Manna that needed a network: with no signal
 * the fetch threw and the screen span forever. Everything else — the KJV
 * text, the journal, the sermon listener — already works on the device, so
 * the deck ships with it too.
 *
 * The shape here is exactly what /api/prayer/topics returns, and it reads
 * the same PRAYER_TOPICS source, so the two cannot drift. Re-run whenever
 * the topic list changes:
 *
 *   node scripts/build-prayer-topics-asset.mjs
 *
 * jiti is the TypeScript loader Next already depends on, so this needs no
 * extra dev dependency.
 */
import { writeFileSync, mkdirSync } from "node:fs";
import { dirname, resolve } from "node:path";
// jiti ships as CommonJS, so it arrives on the default export
import jitiPkg from "jiti";

const createJiti = jitiPkg.createJiti ?? jitiPkg;
const jiti = createJiti(import.meta.url, { interopDefault: true });
const { PRAYER_TOPICS } = await jiti.import("../lib/seo/prayer-topics.ts");
const { enrich } = await jiti.import("../lib/seo/prayer-enrichment.ts");
const { readFileSync, existsSync } = await import("node:fs");

const OUT = resolve("android/app/src/main/assets/prayer-topics.json");

/* The app keeps its own edited prayer words and full KJV verses (the site
   shortens some verses and uses dashes the app does not), so a prayer the
   app already has keeps them; everything else comes from the site. */
const before = existsSync(OUT) ? JSON.parse(readFileSync(OUT, "utf8")).topics : [];
const kept = new Map(before.map((t) => [t.slug, t]));
const noDash = (s) => (typeof s === "string" ? s.replace(/ — /g, ", ").replace(/—/g, ", ").replace(/–/g, "-") : s);

// the title as it reads inside a sentence, as components/prayer/PrayerPost.tsx does it
function phraseOf(t) {
  return t.title.split(" ").map((w, i) => {
    if (!/^[A-Z][a-z]/.test(w)) return w;
    const bare = w.replace(/[^A-Za-z]/g, "");
    const keep = i > 0 && new RegExp(`[a-z,;]\s${bare}\b`).test(t.metaDesc);
    return keep ? w : w[0].toLowerCase() + w.slice(1);
  }).join(" ");
}

const slugs = new Set(PRAYER_TOPICS.map((t) => t.slug));
const topics = PRAYER_TOPICS.map((raw) => {
  const t = enrich(raw);
  const old = kept.get(t.slug);
  return {
    slug: t.slug,
    title: noDash(t.title),
    category: t.category,
    prayer: old ? old.prayer : noDash(t.samplePrayer),
    scripture: old ? old.scripture : t.scripture,
    prayerPoints: (t.prayerPoints ?? []).map(noDash),
    guide: (t.howToPray ?? []).map(noDash),
    phrase: phraseOf(t),
    summary: noDash(t.metaDesc),
    ...(t.context ? { context: noDash(t.context) } : {}),
    ...(t.faqs?.length ? { faqs: t.faqs.map((f) => ({ q: noDash(f.q), a: noDash(f.a) })) } : {}),
    related: (t.related ?? []).filter((r) => slugs.has(r)),
  };
});

mkdirSync(dirname(OUT), { recursive: true });
writeFileSync(
  OUT,
  JSON.stringify({
    topics,
    categories: [...new Set(topics.map((t) => t.category))].sort(),
    total: topics.length,
  }),
);

console.log(`wrote ${topics.length} topics -> ${OUT}`);
