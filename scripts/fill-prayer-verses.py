"""Fill every { ref, text } in lib/prayer-engine/data.ts with the whole KJV verse(s), word for word."""
import json, re, sys, pathlib
root = pathlib.Path(__file__).resolve().parent.parent
books = json.load(open(root / "lib/bible-data/kjv.json", encoding="utf-8"))
NAMES = ["Genesis","Exodus","Leviticus","Numbers","Deuteronomy","Joshua","Judges","Ruth","1 Samuel","2 Samuel","1 Kings","2 Kings","1 Chronicles","2 Chronicles","Ezra","Nehemiah","Esther","Job","Psalm","Proverbs","Ecclesiastes","Song of Solomon","Isaiah","Jeremiah","Lamentations","Ezekiel","Daniel","Hosea","Joel","Amos","Obadiah","Jonah","Micah","Nahum","Habakkuk","Zephaniah","Haggai","Zechariah","Malachi","Matthew","Mark","Luke","John","Acts","Romans","1 Corinthians","2 Corinthians","Galatians","Ephesians","Philippians","Colossians","1 Thessalonians","2 Thessalonians","1 Timothy","2 Timothy","Titus","Philemon","Hebrews","James","1 Peter","2 Peter","1 John","2 John","3 John","Jude","Revelation"]
assert len(books) == 66
def verse(ref):
    m = re.match(r"^(.+?) (\d+):(\d+)(?:-(\d+))?$", ref)
    book, ch, a, b = m.group(1), int(m.group(2)), int(m.group(3)), int(m.group(4) or m.group(3))
    chap = books[NAMES.index(book)]["chapters"][ch - 1]
    text = " ".join(chap[v - 1] for v in range(a, b + 1))
    text = re.sub(r"\{[^{}]*:[^{}]*\}", "", text)     # translators' margin notes: {stripes: Heb. bruise}
    text = re.sub(r"\[[^\]]*\]", "", text)          # psalm titles: [A Song of degrees of David.]
    text = re.sub(r"[{}]", "", text)                  # italics braces: keep the words
    return re.sub(r"\s+", " ", text).strip()
p = root / "lib/prayer-engine/data.ts"
s = p.read_text(encoding="utf-8")
def fill(m):
    ref = m.group(1)
    return '{ ref: "%s", text: %s }' % (ref, json.dumps(verse(ref), ensure_ascii=False))
s2, n = re.subn(r'\{ ref: "([^"]+)", text: "[^"]*" \}', fill, s)
p.write_text(s2, encoding="utf-8")
print("filled", n)
