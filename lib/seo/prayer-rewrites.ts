import type { PrayerTopic } from "./prayer-topics";
import { REWRITES_1 } from "./prayer-rewrites-1";
import { REWRITES_2 } from "./prayer-rewrites-2";

// Full pages for the 20 most visited prayers (Search Console, the three months
// to 30 December 2026). Each entry is merged over the prayer's own data by
// enrich(), and replaces the general text with its own.

export type Rewrite =
  Required<Pick<PrayerTopic, "metaDesc" | "samplePrayer" | "scripture" | "sections" | "howToPray" | "context" | "contextTitle" | "faqs">>
  & Pick<PrayerTopic, "seoTitle">;

/** The day the pages were rewritten. Change it when their words change. */
const UPDATED = "2026-12-30";

export const REWRITES: Record<string, Partial<PrayerTopic>> = Object.fromEntries(
  Object.entries({ ...REWRITES_1, ...REWRITES_2 }).map(([slug, r]) => {
    const prayers = 1 + r.sections.reduce((n, s) => n + (s.prayers?.length ?? 0), 0);
    return [slug, { ...r, updated: UPDATED, meta: `${prayers} prayers` }];
  })
);
