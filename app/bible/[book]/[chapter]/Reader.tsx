"use client";
import Link from "next/link";
import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { createPortal } from "react-dom";
import {
  ArrowLeft, Bookmark, BookmarkCheck, Check, ChevronDown, ChevronLeft, ChevronRight,
  Copy, HandHeart, ImageIcon, BookOpen, Pause, PenLine, Share2, Volume2, X,
} from "lucide-react";

export type ReaderVerse = { n: number; marked: string };
export type ReaderBook = { slug: string; name: string; testament: "old" | "new"; chapters: number };
type Turn = { slug: string; chapter: number; label: string } | null;
type CrossRef = { ref: string; text: string };

const BASE_URL = "https://www.prayerkey.com";
const STORE_KEY = "pk-bible-reader";
const SETTINGS_KEY = "pk-bible-reader-settings";
const LAST_KEY = "pk-bible-last";

/* ── what the reader keeps: highlights, bookmarks and notes, one key ── */
const HUES = [
  { id: "gold", label: "Gold" },
  { id: "lavender", label: "Lavender" },
  { id: "pink", label: "Pink" },
  { id: "blue", label: "Blue" },
  { id: "green", label: "Green" },
] as const;
type Hue = (typeof HUES)[number]["id"];
type Store = { hl: Record<string, Hue>; bm: Record<string, number>; notes: Record<string, string> };
const EMPTY: Store = { hl: {}, bm: {}, notes: {} };

function readStore(): Store {
  try {
    const s = JSON.parse(localStorage.getItem(STORE_KEY) || "null");
    return s && typeof s === "object" ? { hl: s.hl ?? {}, bm: s.bm ?? {}, notes: s.notes ?? {} } : EMPTY;
  } catch { return EMPTY; }
}
function writeStore(s: Store) {
  try { localStorage.setItem(STORE_KEY, JSON.stringify(s)); } catch { /* storage is off */ }
}

// "[A Psalm of David.] The LORD {is} my shepherd" -> heading and the verse
function splitHeading(marked: string) {
  const m = marked.match(/^\[([^\]]*)\]\s*/);
  return m ? { heading: m[1], body: marked.slice(m[0].length) } : { heading: "", body: marked };
}
const plainOf = (text: string) => text.replace(/^\[[^\]]*\]\s*/, "");
// the verse as plain words: the same text getVerseText() gives, without the braces
const wordsOf = (marked: string) => plainOf(marked.replace(/[{}]/g, ""));

// supplied words, in braces in the source, are set in italics
function Words({ marked }: { marked: string }) {
  const parts = marked.split(/\{([^{}]*)\}/);
  return <>{parts.map((p, i) => (i % 2 ? <i key={i}>{p}</i> : p))}</>;
}

/* ── the bottom sheet ── */
function Sheet({ open, onClose, label, children }: { open: boolean; onClose: () => void; label: string; children: React.ReactNode }) {
  useEffect(() => {
    if (!open) return;
    const esc = (e: KeyboardEvent) => { if (e.key === "Escape") onClose(); };
    window.addEventListener("keydown", esc);
    const was = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => { window.removeEventListener("keydown", esc); document.body.style.overflow = was; };
  }, [open, onClose]);
  if (!open) return null;
  // on the body, so it sits above the site's own floating bar
  return createPortal(
    <div className="rd-sheet" role="dialog" aria-modal="true" aria-label={label}>
      <button type="button" className="rd-sheet__shade" aria-label="Close" onClick={onClose} />
      <div className="rd-sheet__panel">
        <span className="rd-sheet__grip" aria-hidden />
        {children}
      </div>
    </div>,
    document.body,
  );
}

/* ── the share card: 1080 by 1350, drawn on a canvas ── */
async function drawCard(text: string, display: string): Promise<Blob | null> {
  const W = 1080, H = 1350, PAD = 120;
  const canvas = document.createElement("canvas");
  canvas.width = W; canvas.height = H;
  const ctx = canvas.getContext("2d");
  if (!ctx) return null;

  let family = "Georgia, serif";
  try {
    const f = getComputedStyle(document.documentElement).getPropertyValue("--pk-font-book").trim();
    if (f && !f.includes("var(")) family = f;
    await document.fonts.load(`400 56px ${family}`);
    await document.fonts.load(`italic 400 56px ${family}`);
  } catch { /* the fallback serif will do */ }

  const bg = ctx.createLinearGradient(0, 0, W * 0.4, H);
  bg.addColorStop(0, "#3b0a7a");
  bg.addColorStop(0.55, "#1d0840");
  bg.addColorStop(1, "#0b0318");
  ctx.fillStyle = bg;
  ctx.fillRect(0, 0, W, H);
  const glow = ctx.createRadialGradient(W / 2, H * 0.42, 40, W / 2, H * 0.42, W * 0.75);
  glow.addColorStop(0, "rgba(232,201,140,0.16)");
  glow.addColorStop(1, "rgba(232,201,140,0)");
  ctx.fillStyle = glow;
  ctx.fillRect(0, 0, W, H);

  // the largest size at which the verse fits
  const maxW = W - PAD * 2, maxH = 760;
  const words = text.split(/\s+/);
  let size = 72, lines: string[] = [];
  for (; size >= 28; size -= 2) {
    ctx.font = `400 ${size}px ${family}`;
    lines = [];
    let line = "";
    for (const w of words) {
      const t = line ? `${line} ${w}` : w;
      if (ctx.measureText(t).width > maxW && line) { lines.push(line); line = w; } else line = t;
    }
    if (line) lines.push(line);
    if (lines.length * size * 1.42 <= maxH) break;
  }
  const lh = size * 1.42;
  const blockH = lines.length * lh;
  let y = H * 0.44 - blockH / 2 + size;
  ctx.fillStyle = "#FFFFFF";
  ctx.textAlign = "center";
  ctx.textBaseline = "alphabetic";
  ctx.font = `400 ${size}px ${family}`;
  for (const l of lines) { ctx.fillText(l, W / 2, y); y += lh; }

  y += 40;
  ctx.fillStyle = "rgba(232,201,140,0.7)";
  ctx.fillRect(W / 2 - 30, y - 10, 60, 2);
  ctx.fillStyle = "#E8C98C";
  ctx.font = `italic 400 44px ${family}`;
  ctx.fillText(display, W / 2, y + 60);

  ctx.fillStyle = "rgba(255,255,255,0.55)";
  ctx.font = `600 26px ${family}`;
  (ctx as CanvasRenderingContext2D & { letterSpacing?: string }).letterSpacing = "8px";
  ctx.fillText("PRAYERKEY", W / 2, H - 90);

  return new Promise((res) => canvas.toBlob((b) => res(b), "image/png"));
}

/* ── the reader ── */
export default function Reader({ book, chapter, verses, prev, next, books }: {
  book: ReaderBook; chapter: number; verses: ReaderVerse[]; prev: Turn; next: Turn; books: ReaderBook[];
}) {
  const bookLabel = book.name === "Psalms" ? "Psalm" : book.name;
  const chapterTitle = book.name === "Psalms" ? `Psalm ${chapter}` : `Chapter ${chapter}`;
  const refKey = (n: number) => `${book.slug}-${chapter}-${n}`;
  const displayOf = (n: number) => `${bookLabel} ${chapter}:${n}`;

  const [store, setStore] = useState<Store>(EMPTY);
  const [size, setSize] = useState(1);
  const [plain, setPlain] = useState(false);
  const [range, setRange] = useState<[number, number]>([1, verses.length]);
  const [sel, setSel] = useState<number | null>(null);
  const [flash, setFlash] = useState<number | null>(null);
  const [picker, setPicker] = useState(false);
  const [pickBook, setPickBook] = useState<string | null>(null);

  // sheet tools
  const [speaking, setSpeaking] = useState(false);
  const [canSpeak, setCanSpeak] = useState(false);
  const [noteOpen, setNoteOpen] = useState(false);
  const [noteDraft, setNoteDraft] = useState("");
  const [study, setStudy] = useState<CrossRef[] | null>(null);
  const [studying, setStudying] = useState(false);
  const [toast, setToast] = useState("");
  const [making, setMaking] = useState(false);
  const textRef = useRef<HTMLDivElement>(null);

  /* load what was kept, and remember this chapter as the last one read */
  useEffect(() => {
    setStore(readStore());
    try {
      const s = JSON.parse(localStorage.getItem(SETTINGS_KEY) || "null");
      if (s && typeof s.size === "number") setSize(Math.max(0, Math.min(2, s.size)));
      if (s && typeof s.plain === "boolean") setPlain(s.plain);
    } catch { /* defaults */ }
    try {
      localStorage.setItem(LAST_KEY, JSON.stringify({ path: `/bible/${book.slug}/${chapter}`, label: `${bookLabel} ${chapter}` }));
    } catch { /* storage is off */ }
    setCanSpeak("speechSynthesis" in window);
    return () => { if ("speechSynthesis" in window) window.speechSynthesis.cancel(); };
  }, [book.slug, chapter, bookLabel]);

  const saveSettings = (s: { size: number; plain: boolean }) => {
    try { localStorage.setItem(SETTINGS_KEY, JSON.stringify(s)); } catch { /* storage is off */ }
  };

  const update = useCallback((fn: (s: Store) => Store) => {
    setStore((cur) => { const nx = fn(cur); writeStore(nx); return nx; });
  }, []);

  /* a verse named in the address (#v12) comes into view and glows */
  const goTo = useCallback((n: number, smooth = true) => {
    const el = document.getElementById(`v${n}`);
    if (!el) return;
    el.scrollIntoView({ behavior: smooth ? "smooth" : "auto", block: "center" });
    setFlash(n);
    window.setTimeout(() => setFlash((f) => (f === n ? null : f)), 2400);
  }, []);
  useEffect(() => {
    const fromHash = () => {
      const m = window.location.hash.match(/^#v(\d+)$/);
      if (m) goTo(Number(m[1]), false);
    };
    fromHash();
    window.addEventListener("hashchange", fromHash);
    return () => window.removeEventListener("hashchange", fromHash);
  }, [goTo]);

  /* the range on the page follows what is on screen */
  useEffect(() => {
    const root = textRef.current;
    if (!root || !("IntersectionObserver" in window)) return;
    const seen = new Set<number>();
    const io = new IntersectionObserver((entries) => {
      for (const e of entries) {
        const n = Number((e.target as HTMLElement).dataset.v);
        if (e.isIntersecting) seen.add(n); else seen.delete(n);
      }
      if (seen.size) setRange([Math.min(...seen), Math.max(...seen)]);
    }, { rootMargin: "-80px 0px -60px 0px" });
    root.querySelectorAll<HTMLElement>("[data-v]").forEach((el) => io.observe(el));
    return () => io.disconnect();
  }, [verses]);

  /* opening and closing a verse */
  const openVerse = (n: number) => {
    if (window.getSelection()?.toString()) return; // they are selecting text
    setSel(n);
    setStudy(null);
    setNoteOpen(false);
    setNoteDraft(store.notes[refKey(n)] ?? "");
  };
  const closeVerse = useCallback(() => {
    setSel(null);
    if ("speechSynthesis" in window) window.speechSynthesis.cancel();
    setSpeaking(false);
  }, []);
  const closePicker = useCallback(() => { setPicker(false); setPickBook(null); }, []);

  const say = (msg: string) => { setToast(msg); window.setTimeout(() => setToast(""), 1800); };

  const v = sel ? verses[sel - 1] : null;
  const vKey = sel ? refKey(sel) : "";
  const vText = v ? wordsOf(v.marked) : "";
  const vDisplay = sel ? displayOf(sel) : "";
  const vUrl = sel ? `${BASE_URL}/bible/verse/${vKey}` : "";

  const listen = () => {
    const synth = window.speechSynthesis;
    if (speaking) { synth.cancel(); setSpeaking(false); return; }
    synth.cancel();
    const u = new SpeechSynthesisUtterance(`${vText} ${vDisplay}.`);
    const voices = synth.getVoices().filter((x) => x.lang.startsWith("en"));
    const voice = voices.find((x) => /Google UK English Male|Daniel|Google UK English Female|Samantha/.test(x.name)) ?? voices[0];
    if (voice) u.voice = voice;
    u.rate = 0.88;
    u.onend = () => setSpeaking(false);
    u.onerror = () => setSpeaking(false);
    setSpeaking(true);
    synth.speak(u);
  };

  const copy = async () => {
    try {
      await navigator.clipboard.writeText(`${vText}\n${vDisplay} (KJV)\n\n${vUrl}`);
      say("Copied");
    } catch { say("Could not copy"); }
  };

  const share = async () => {
    if (navigator.share) {
      try { await navigator.share({ title: vDisplay, text: `${vText}\n${vDisplay} (KJV)`, url: vUrl }); } catch { /* closed */ }
      return;
    }
    copy();
  };

  const card = async () => {
    if (making) return;
    setMaking(true);
    try {
      const blob = await drawCard(vText, vDisplay);
      if (!blob) { say("Could not make the card"); return; }
      const name = `${vKey}.png`;
      const file = new File([blob], name, { type: "image/png" });
      if (navigator.canShare?.({ files: [file] })) {
        try { await navigator.share({ files: [file], title: vDisplay }); } catch { /* closed */ }
        return;
      }
      const href = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = href; a.download = name;
      document.body.appendChild(a); a.click(); a.remove();
      window.setTimeout(() => URL.revokeObjectURL(href), 4000);
      say("Card saved");
    } finally {
      setMaking(false);
    }
  };

  const loadStudy = async () => {
    if (study || studying || !sel) return;
    setStudying(true);
    try {
      const res = await fetch(`/api/bible/cross-refs?ref=${encodeURIComponent(`${book.name} ${chapter}:${sel}`)}`);
      const data = await res.json();
      setStudy((data.refs ?? []).map((r: CrossRef) => ({ ref: r.ref, text: r.text })));
    } catch { setStudy([]); }
    finally { setStudying(false); }
  };

  // "Genesis 1:3" -> where it lives in the reader
  const hrefOf = (ref: string) => {
    const m = ref.match(/^(.*)\s+(\d+):(\d+)$/);
    const b = m && books.find((x) => x.name === m[1]);
    return m && b ? { slug: b.slug, chapter: Number(m[2]), verse: Number(m[3]), href: `/bible/${b.slug}/${m[2]}#v${m[3]}` } : null;
  };

  const setHue = (hue: Hue) => update((s) => {
    const hl = { ...s.hl };
    if (hl[vKey] === hue) delete hl[vKey]; else hl[vKey] = hue;
    return { ...s, hl };
  });
  const toggleMark = (key: string) => update((s) => {
    const bm = { ...s.bm };
    if (bm[key]) delete bm[key]; else bm[key] = Date.now();
    return { ...s, bm };
  });
  const saveNote = () => {
    const t = noteDraft.trim();
    update((s) => {
      const notes = { ...s.notes };
      if (t) notes[vKey] = t; else delete notes[vKey];
      return { ...s, notes };
    });
    setNoteOpen(false);
    say(t ? "Note saved" : "Note removed");
  };

  const chapterKey = `${book.slug}-${chapter}`;
  const ot = useMemo(() => books.filter((b) => b.testament === "old"), [books]);
  const nt = useMemo(() => books.filter((b) => b.testament === "new"), [books]);
  const picked = pickBook ? books.find((b) => b.slug === pickBook) : null;
  const sizes = ["Small", "Medium", "Large"];
  const first = splitHeading(verses[0].marked);

  return (
    <div className={`rd ${plain ? "is-plain" : ""}`} data-size={size}>
      <article className="rd-page" lang="en">
        <header className="rd-bar">
          <Link href={`/bible/${book.slug}`} className="rd-icon" aria-label={`Back to ${book.name}`}><ArrowLeft size={20} /></Link>
          <span className="rd-brand">PrayerKey</span>
          <div className="rd-bar__end">
            <button type="button" className="rd-icon" onClick={() => toggleMark(chapterKey)} aria-pressed={!!store.bm[chapterKey]} aria-label={store.bm[chapterKey] ? "Remove bookmark" : "Bookmark this chapter"}>
              {store.bm[chapterKey] ? <BookmarkCheck size={19} /> : <Bookmark size={19} />}
            </button>
            <button type="button" className="rd-icon rd-aa" onClick={() => { const s = (size + 1) % 3; setSize(s); saveSettings({ size: s, plain }); }} aria-label={`Text size, ${sizes[size]}`}>
              Aa
            </button>
            <button type="button" className="rd-plain" aria-pressed={plain} onClick={() => { setPlain(!plain); saveSettings({ size, plain: !plain }); }}>
              Read plain
            </button>
          </div>
        </header>

        <div className="rd-running">
          <button type="button" className="rd-book" onClick={() => setPicker(true)} aria-label="Choose a book and chapter">
            {book.name} <ChevronDown size={13} aria-hidden />
          </button>
          <span className="rd-range">{chapter}:{range[0]}{range[1] > range[0] ? `-${range[1]}` : ""}</span>
        </div>

        <h1 className="rd-title"><span className="sr-only">{book.name} </span>{chapterTitle}</h1>
        {first.heading && <p className="rd-heading">{first.heading}</p>}

        <div className="rd-text" ref={textRef}>
          <p>
            {verses.map((vs) => {
              const { body } = splitHeading(vs.marked);
              const key = refKey(vs.n);
              const hue = store.hl[key];
              const cls = ["rd-v", hue ? `hl-${hue}` : "", sel === vs.n ? "is-sel" : "", flash === vs.n ? "is-flash" : "", store.notes[key] ? "has-note" : ""].filter(Boolean).join(" ");
              const drop = vs.n === 1 ? body.match(/^([^A-Za-z{]*)([A-Za-z])/) : null;
              return (
                <span
                  key={vs.n}
                  id={`v${vs.n}`}
                  data-v={vs.n}
                  className={cls}
                  role="button"
                  tabIndex={0}
                  onClick={() => openVerse(vs.n)}
                  onKeyDown={(e) => { if (e.key === "Enter" || e.key === " ") { e.preventDefault(); openVerse(vs.n); } }}
                >
                  {drop ? (
                    <>
                      <span className="rd-drop" aria-hidden>{drop[1]}{drop[2]}</span>
                      <span className="sr-only">{drop[1]}{drop[2]}</span>
                      <Words marked={body.slice(drop[0].length)} />
                    </>
                  ) : (
                    <>
                      <sup className="rd-n">{vs.n}</sup>
                      <Words marked={body} />
                    </>
                  )}
                  {store.bm[key] && <Bookmark className="rd-mark" size={12} aria-label="Bookmarked" />}
                  {" "}
                </span>
              );
            })}
          </p>
        </div>

        <nav className="rd-turn" aria-label="Previous and next chapter">
          {prev ? <Link href={`/bible/${prev.slug}/${prev.chapter}`} className="rd-turn__prev"><ChevronLeft size={18} aria-hidden />{prev.label}</Link> : <span />}
          {next ? <Link href={`/bible/${next.slug}/${next.chapter}`} className="rd-turn__next">{next.label}<ChevronRight size={18} aria-hidden /></Link> : <span />}
        </nav>
        <p className="rd-kjv">King James Version</p>
      </article>

      {/* always to hand: turn the page, or choose another */}
      <nav className="rd-dock" aria-label="Chapters">
        {prev ? <Link href={`/bible/${prev.slug}/${prev.chapter}`} aria-label={prev.label} className="rd-dock__btn"><ChevronLeft size={20} /></Link> : <span className="rd-dock__btn is-off" />}
        <button type="button" className="rd-dock__where" onClick={() => setPicker(true)}>{bookLabel} {chapter}<ChevronDown size={14} aria-hidden /></button>
        {next ? <Link href={`/bible/${next.slug}/${next.chapter}`} aria-label={next.label} className="rd-dock__btn"><ChevronRight size={20} /></Link> : <span className="rd-dock__btn is-off" />}
      </nav>

      {/* a verse, opened */}
      <Sheet open={!!v} onClose={closeVerse} label={vDisplay}>
        {v && (
          <div className="rd-verse">
            <button type="button" className="rd-sheet__x" onClick={closeVerse} aria-label="Close"><X size={18} /></button>
            <h2 className="rd-verse__ref">{vDisplay}</h2>
            <p className="rd-verse__text"><Words marked={splitHeading(v.marked).body} /></p>

            <div className="rd-keep">
              <div className="rd-hues" role="group" aria-label="Highlight">
                {HUES.map((h) => (
                  <button key={h.id} type="button" className={`rd-hue hl-${h.id}`} aria-label={h.label} aria-pressed={store.hl[vKey] === h.id} onClick={() => setHue(h.id)}>
                    {store.hl[vKey] === h.id && <Check size={14} aria-hidden />}
                  </button>
                ))}
              </div>
              <button type="button" className="rd-icon" aria-pressed={!!store.bm[vKey]} aria-label={store.bm[vKey] ? "Remove bookmark" : "Bookmark"} onClick={() => toggleMark(vKey)}>
                {store.bm[vKey] ? <BookmarkCheck size={19} /> : <Bookmark size={19} />}
              </button>
              <button type="button" className="rd-icon" aria-pressed={noteOpen || !!store.notes[vKey]} aria-label="Note" onClick={() => setNoteOpen(!noteOpen)}>
                <PenLine size={18} />
              </button>
            </div>

            {noteOpen ? (
              <div className="rd-note">
                <label htmlFor="rd-note" className="sr-only">Note on {vDisplay}</label>
                <textarea id="rd-note" value={noteDraft} onChange={(e) => setNoteDraft(e.target.value)} rows={3} placeholder="Write a note" autoFocus />
                <button type="button" className="rd-save" onClick={saveNote}>Save</button>
              </div>
            ) : store.notes[vKey] ? (
              <button type="button" className="rd-note__kept" onClick={() => setNoteOpen(true)}>{store.notes[vKey]}</button>
            ) : null}

            <div className="rd-acts">
              {canSpeak && (
                <button type="button" onClick={listen} aria-pressed={speaking}>
                  <span>{speaking ? <Pause size={20} /> : <Volume2 size={20} />}</span>{speaking ? "Pause" : "Listen"}
                </button>
              )}
              <button type="button" onClick={card} disabled={making}><span><ImageIcon size={20} /></span>Card</button>
              <button type="button" onClick={loadStudy} aria-pressed={!!study}><span><BookOpen size={20} /></span>Study</button>
              <Link href={`/pray?topic=${encodeURIComponent(`${vText} (${vDisplay})`)}`}><span><HandHeart size={20} /></span>Pray</Link>
              <button type="button" onClick={copy}><span><Copy size={19} /></span>Copy</button>
              <button type="button" onClick={share}><span><Share2 size={19} /></span>Share</button>
            </div>

            {(studying || study) && (
              <div className="rd-study">
                {studying && <p className="rd-study__wait">Finding related verses</p>}
                {study && study.length === 0 && <p className="rd-study__wait">No related verses found.</p>}
                {study?.map((r) => {
                  const to = hrefOf(r.ref);
                  if (!to) return null;
                  const here = to.slug === book.slug && to.chapter === chapter;
                  return (
                    <Link
                      key={r.ref}
                      href={to.href}
                      className="rd-study__item"
                      onClick={(e) => {
                        if (!here) return;
                        e.preventDefault();
                        closeVerse();
                        history.replaceState(null, "", `#v${to.verse}`);
                        window.setTimeout(() => goTo(to.verse), 60);
                      }}
                    >
                      <span className="rd-study__ref">{r.ref}</span>
                      <span className="rd-study__text">{plainOf(r.text)}</span>
                    </Link>
                  );
                })}
              </div>
            )}

            <Link href={`/bible/verse/${vKey}`} className="rd-verse__page">Open the page for {vDisplay}</Link>
          </div>
        )}
      </Sheet>

      {/* choose a book, then a chapter */}
      <Sheet open={picker} onClose={closePicker} label="Choose a book and chapter">
        <div className="rd-pick">
          <div className="rd-pick__head">
            {picked ? (
              <button type="button" className="rd-pick__back" onClick={() => setPickBook(null)}><ChevronLeft size={18} aria-hidden />Books</button>
            ) : <span />}
            <h2 className="rd-pick__title">{picked ? picked.name : "Books"}</h2>
            <button type="button" className="rd-sheet__x" onClick={closePicker} aria-label="Close"><X size={18} /></button>
          </div>
          {picked ? (
            <ol className="rd-grid">
              {Array.from({ length: picked.chapters }, (_, i) => i + 1).map((c) => (
                <li key={c}>
                  <Link href={`/bible/${picked.slug}/${c}`} onClick={closePicker} aria-current={picked.slug === book.slug && c === chapter ? "page" : undefined}>{c}</Link>
                </li>
              ))}
            </ol>
          ) : (
            [{ title: "Old Testament", list: ot }, { title: "New Testament", list: nt }].map((g) => (
              <section key={g.title} className="rd-books">
                <h3>{g.title}</h3>
                <ul>
                  {g.list.map((b) => (
                    <li key={b.slug}>
                      {b.chapters === 1 ? (
                        <Link href={`/bible/${b.slug}/1`} onClick={closePicker} aria-current={b.slug === book.slug ? "page" : undefined}>{b.name}</Link>
                      ) : (
                        <button type="button" onClick={() => setPickBook(b.slug)} aria-current={b.slug === book.slug ? "page" : undefined}>{b.name}</button>
                      )}
                    </li>
                  ))}
                </ul>
              </section>
            ))
          )}
        </div>
      </Sheet>

      {toast && createPortal(<p className="rd-toast is-on" role="status" aria-live="polite">{toast}</p>, document.body)}
    </div>
  );
}
