/**
 * PrayerKey prayer composition: pure functions, no AI, runs anywhere.
 *
 * 1. Work out who the prayer is for ("my brother", "Tunde", or me).
 * 2. Score the needs by keyword, leaving out the words that only name the person.
 * 3. Keep the main need, and a second only if it was asked about nearly as much.
 * 4. Stitch: opening, the request in their words, (someone else: a line lifting
 *    them up), one paragraph per need, a closing. Every paragraph is written
 *    with tokens, so "give me" becomes "give him" when it is for a brother.
 * 5. Title from the person or the need, and whole KJV verses that fit.
 */

import {
  CATEGORIES, GENERAL, OPENINGS, PERSONAL, INTERCESSION, TRANSITIONS, CLOSINGS,
  type PrayerCategory, type PrayerVerse,
} from "./data";

export interface ComposedPrayer {
  prayer: string;          // full prayer text, paragraphs joined with \n\n (no "Amen")
  title: string;           // "A prayer for my brother", "A prayer for peace of mind"
  topics: string[];        // detected category labels
  verses: PrayerVerse[];   // attached scriptures (deduped, whole KJV verses)
  /** Who it is for: "me", or the person as written ("my brother", "Tunde"). */
  forWhom: string;
}

const pick = <T,>(arr: T[]): T => arr[Math.floor(Math.random() * arr.length)];

type Pronoun = "self" | "he" | "she" | "they";

interface Person {
  kind: Pronoun;
  /** As it should read inside a sentence: "my brother", "Tunde". */
  name: string;
  /** The exact words in the request, removed before scoring needs. */
  phrase: string;
}

const HE = ["brother","father","dad","daddy","son","husband","uncle","grandfather","grandpa","boyfriend","nephew","fiance","pastor's son","stepfather","stepson","father-in-law","brother-in-law","boss"];
const SHE = ["sister","mother","mum","mom","mummy","mommy","mama","daughter","wife","aunt","aunty","auntie","grandmother","grandma","girlfriend","niece","fiancee","stepmother","stepdaughter","mother-in-law","sister-in-law"];
const THEY = ["friend","best friend","child","baby","cousin","pastor","colleague","neighbour","neighbor","classmate","mentor","parents","children","kids","family","siblings","in-laws","in laws","grandparents","friends","team"];
const NOT_NAMES = new Set(["me","my","myself","us","our","god","jesus","lord","peace","healing","strength","wisdom","favour","favor","the","a","an","this","that","today","tomorrow","tonight","work","money","everyone","all","them","him","her","you"]);

/** Who the prayer is for. Defaults to the one praying. */
export function detectPerson(raw: string): Person {
  const text = raw.replace(/\s+/g, " ").trim();
  const lower = text.toLowerCase();
  const rel = [...HE.map((w) => [w, "he"] as const), ...SHE.map((w) => [w, "she"] as const), ...THEY.map((w) => [w, "they"] as const)]
    .sort((a, b) => b[0].length - a[0].length);
  // "my brother", "my little sister", "my best friend"
  let best: { at: number; person: Person } | null = null;
  for (const [word, kind] of rel) {
    const m = new RegExp(`\\b(my|our)\\s+((?:little|younger|older|big|elder|baby|dear|late)\\s+)?${word.replace(/[-]/g, "[- ]")}\\b`, "i").exec(lower);
    if (m && (best === null || m.index < best.at)) {
      const phrase = text.substr(m.index, m[0].length);
      const plural = ["parents","children","kids","family","siblings","in-laws","in laws","grandparents","friends","team"].includes(word);
      best = { at: m.index, person: { kind: plural ? "they" : (kind as Pronoun), name: phrase.replace(/^Our/, "our").replace(/^My/, "my"), phrase } };
    }
  }
  if (best) {
    // "my friend" with "she" or "he" in the request: use it
    if (best.person.kind === "they" && !/(parents|children|kids|family|siblings|laws|grandparents|friends|team)$/i.test(best.person.phrase)) {
      if (/\b(she|her|hers)\b/i.test(lower)) best.person.kind = "she";
      else if (/\b(he|him|his)\b/i.test(lower)) best.person.kind = "he";
    }
    return best.person;
  }
  // "pray for Tunde", "for Grace's healing", "Tunde is in hospital"
  const named = /\b(?:for|over|about)\s+([A-Z][a-z]+(?:\s[A-Z][a-z]+)?)(?:'s)?\b/.exec(text)
    ?? /^([A-Z][a-z]+)(?:'s)?\s+(?:is|has|was|needs|lost|got|just)\b/.exec(text);
  if (named && !NOT_NAMES.has(named[1].toLowerCase())) {
    const kind: Pronoun = /\b(she|her|hers)\b/i.test(lower) ? "she" : /\b(he|him|his)\b/i.test(lower) ? "he" : "they";
    return { kind, name: named[1], phrase: named[1] };
  }
  return { kind: "self", name: "me", phrase: "" };
}

const FORMS: Record<Pronoun, Record<string, string>> = {
  self: { me: "me", my: "my", mine: "mine", myself: "myself", I: "I", I_am: "I am", I_have: "I have" },
  he:   { me: "him", my: "his", mine: "his", myself: "himself", I: "he", I_am: "he is", I_have: "he has" },
  she:  { me: "her", my: "her", mine: "hers", myself: "herself", I: "she", I_am: "she is", I_have: "she has" },
  they: { me: "them", my: "their", mine: "theirs", myself: "themselves", I: "they", I_am: "they are", I_have: "they have" },
};

function voice(text: string, kind: Pronoun, who: string): string {
  const f = FORMS[kind];
  return text
    .replace(/\{who\}/g, kind === "self" ? "me" : who)
    .replace(/\{(me|my|mine|myself|I|I_am|I_have)\}/g, (_, k: string) => f[k]);
}

/** Score categories against the text; strongest first. */
export function scoreCategories(text: string): { key: string; s: number }[] {
  const t = " " + text.toLowerCase().replace(/[^a-z0-9'\s-]/g, " ") + " ";
  const scores: { key: string; s: number }[] = [];
  for (const key in CATEGORIES) {
    let s = 0;
    for (const kw of CATEGORIES[key].keywords) {
      const pattern = new RegExp("\\b" + kw.replace(/'/g, "'?").replace(/-/g, "[- ]") + "\\b", "g");
      const hits = (t.match(pattern) || []).length;
      if (hits) s += hits * (kw.includes(" ") ? 2 : 1);
    }
    if (s > 0) scores.push({ key, s });
  }
  return scores.sort((a, b) => b.s - a.s);
}

/** Kept for callers that only want the keys. */
export function detectCategories(text: string): string[] {
  return scoreCategories(text).slice(0, 2).map((o) => o.key);
}

function cleanInput(raw: string): string {
  let s = raw.trim().replace(/\s+/g, " ");
  // "Please help me pray for peace today." is a request to us, not words to God:
  // keep only what it is about, so the prayer reads "...at Your feet: peace today."
  const stripped = s.replace(/^(please\s+)?((can|could|would)\s+you\s+)?(help\s+me\s+(to\s+)?|i\s+(want|need)\s+to\s+)?pray\s+(for|about|over)\s+/i, "");
  // once the request is stripped, the rest keeps the writer's own capitals ("Tunde, he is...")
  const wasStripped = stripped !== s && stripped.length > 0;
  if (wasStripped) s = stripped;
  if (s.length > 180) s = s.slice(0, 180).replace(/\s\S*$/, "") + "…";
  // lower-case the first letter, unless it starts a name or "I"
  if (!wasStripped && !/^(I\b|[A-Z][a-z]+\s+(is|has|was|needs|lost|got)\b)/.test(s)) s = s.charAt(0).toLowerCase() + s.slice(1);
  return s.replace(/[.!?,;]+$/, "");
}

const SLEEP = /\b(sleep|sleepless|insomnia|nights?|can'?t sleep|cannot sleep)\b/i;
/* Feelings the one praying owns, even when the prayer is for someone else:
   "my mum is in hospital and I am so worried". */
const MY_FEELING = /\b(i am|i'm|im|i feel|i've been|i have been|i keep)\b[^.]{0,40}\b(worried|anxious|scared|afraid|stressed|sad|lonely|tired|weary|overwhelmed|heartbroken)\b/i;
const FEELINGS = new Set(["anxiety", "sadness", "loneliness", "strength"]);

/** Compose a complete prayer from free-text prayer points. */
export function composePrayer(raw: string, moods: string[] = []): ComposedPrayer {
  const person = detectPerson(raw);
  const forOther = person.kind !== "self";

  // the words that only name the person are not a need ("brother" is not a family crisis)
  let needText = person.phrase ? raw.replace(person.phrase, " ") : raw;
  // "lost his job" is about work, not a bereavement
  needText = needText.replace(/\blost\s+(my|his|her|their|our|your)\s+(job|work|business|money|contract|position|shop|house|home|phone|wallet|visa)\b/gi, "lost $2");
  let scored = scoreCategories(needText + " " + moods.join(" "));
  // "pray for my family" names no other need: then the people are the need
  if (!scored.length) scored = scoreCategories(raw + " " + moods.join(" "));
  // a prayer that opens with thanks is a thanksgiving first, whatever else it names
  if (/^\s*(thank|praise|grateful|i am grateful|i'm grateful|glory to)/i.test(raw)) {
    const i = scored.findIndex((o) => o.key === "thanksgiving");
    if (i > 0) scored.unshift(...scored.splice(i, 1));
  }
  const top = scored[0];
  const kept = top ? scored.filter((o, i) => i === 0 || (i === 1 && o.s * 2 >= top.s)).map((o) => o.key) : [];
  const cats: { key: string; cat: PrayerCategory }[] = kept.length
    ? kept.map((k) => ({ key: k, cat: CATEGORIES[k] }))
    : [{ key: "general", cat: GENERAL }];

  const parts: string[] = [];
  parts.push(pick(OPENINGS));
  parts.push(pick(PERSONAL).replace("{x}", cleanInput(raw)));
  if (forOther) parts.push(voice(pick(INTERCESSION), person.kind, person.name));

  cats.forEach(({ key, cat }, i) => {
    const sleepy = cat.sleepFragments?.length && SLEEP.test(raw);
    const frag = pick(sleepy ? cat.sleepFragments! : cat.fragments);
    // a worry that belongs to the one praying is prayed as theirs
    const kind: Pronoun = forOther && FEELINGS.has(key) && MY_FEELING.test(raw) ? "self" : person.kind;
    const text = voice(frag, kind, person.name);
    parts.push(i > 0 ? `${pick(TRANSITIONS)} ${text}` : text);
  });

  parts.push(pick(CLOSINGS));

  // the strongest need's best verse first, then one for the second need
  const used = new Set<string>();
  const verses: PrayerVerse[] = [];
  cats.forEach(({ cat }, i) => {
    const pool = i === 0 ? cat.verses.slice(0, 2) : cat.verses;
    const v = pick(pool);
    if (used.has(v.ref)) return;
    used.add(v.ref);
    verses.push(v);
  });

  const first = cats[0];
  const title = forOther
    ? `A prayer for ${person.name}`
    : first.key === "thanksgiving" ? "A prayer of thanksgiving"
    : `A prayer for ${first.cat.theme}`;

  return {
    prayer: parts.join("\n\n"),
    title,
    topics: cats.map((c) => c.cat.label),
    verses,
    forWhom: forOther ? person.name : "me",
  };
}
