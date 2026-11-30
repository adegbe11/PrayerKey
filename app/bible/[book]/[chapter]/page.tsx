import { notFound } from "next/navigation";
import type { Metadata } from "next";
import { BIBLE_BOOKS, BOOK_MAP } from "@/lib/seo/bible-books";
import { getChapterMarked, getVerseText } from "@/lib/bible/kjv";
import Reader, { type ReaderBook, type ReaderVerse } from "./Reader";
import "./reader.css";

const BASE_URL = "https://www.prayerkey.com";

// Chapters are rendered the first time someone opens them, then kept.
export const dynamicParams = true;
export const revalidate = false;
export function generateStaticParams() {
  return [];
}

type Params = { params: { book: string; chapter: string } };

function resolve(params: Params["params"]) {
  const book = BOOK_MAP.get(params.book);
  if (!book || !/^\d{1,3}$/.test(params.chapter)) return null;
  const chapter = Number(params.chapter);
  if (chapter < 1 || chapter > book.chapters) return null;
  return { book, chapter };
}

// a single psalm is "Psalm 23", which is what people say
const nameOf = (bookName: string) => (bookName === "Psalms" ? "Psalm" : bookName);

export function generateMetadata({ params }: Params): Metadata {
  const r = resolve(params);
  if (!r) return {};
  const label = `${nameOf(r.book.name)} ${r.chapter}`;
  const url = `${BASE_URL}/bible/${r.book.slug}/${r.chapter}`;
  const first = getVerseText(r.book.slug, r.chapter, 1)?.replace(/^\[[^\]]*\]\s*/, "") ?? "";
  const description = `Read ${label} in the King James Version. ${first}`.slice(0, 158);
  return {
    title: `${label} (KJV) · Read the Bible | PrayerKey`,
    description,
    alternates: { canonical: url },
    // See lib/seo/indexed-verses.ts: only chosen verse pages ask to be indexed.
    robots: { index: false, follow: true },
    openGraph: { title: `${label} (KJV)`, description, url, siteName: "PrayerKey", type: "article", images: [{ url: "/og-image.png", width: 1200, height: 630 }] },
  };
}

export default function ReadChapterPage({ params }: Params) {
  const r = resolve(params);
  if (!r) notFound();
  const { book, chapter } = r;

  const marked = getChapterMarked(book.slug, chapter);
  const verses: ReaderVerse[] = marked.map((m, i) => ({ n: i + 1, marked: m }));
  if (!verses.length) notFound();

  // the chapter before and after, across books
  const at = BIBLE_BOOKS.findIndex((b) => b.slug === book.slug);
  const prevBook = BIBLE_BOOKS[at - 1];
  const nextBook = BIBLE_BOOKS[at + 1];
  const prev = chapter > 1
    ? { slug: book.slug, chapter: chapter - 1, label: `${nameOf(book.name)} ${chapter - 1}` }
    : prevBook ? { slug: prevBook.slug, chapter: prevBook.chapters, label: `${nameOf(prevBook.name)} ${prevBook.chapters}` } : null;
  const next = chapter < book.chapters
    ? { slug: book.slug, chapter: chapter + 1, label: `${nameOf(book.name)} ${chapter + 1}` }
    : nextBook ? { slug: nextBook.slug, chapter: 1, label: `${nameOf(nextBook.name)} 1` } : null;

  const books: ReaderBook[] = BIBLE_BOOKS.map((b) => ({ slug: b.slug, name: b.name, testament: b.testament, chapters: b.chapters }));

  return (
    <Reader
      book={{ slug: book.slug, name: book.name, testament: book.testament, chapters: book.chapters }}
      chapter={chapter}
      verses={verses}
      prev={prev}
      next={next}
      books={books}
    />
  );
}
