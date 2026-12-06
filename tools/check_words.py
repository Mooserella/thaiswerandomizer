#!/usr/bin/env python3
"""Checks app/src/main/assets/words.txt the same way the app reads it.

Run from the repo root:  python3 tools/check_words.py
Optionally show how the words are split:  python3 tools/check_words.py -v
Optionally try a pool:  python3 tools/check_words.py --c ก,ข,ค --v v01,v02
"""
import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "app/src/main/java/com/mooserella/thairandomizer"
WORDS = ROOT / "app/src/main/assets/words.txt"
TONES = "่้๊๋"


def load_patterns():
    text = (SRC / "Words.kt").read_text(encoding="utf-8")
    return dict(re.findall(r'"(v\d+b?)" to "([^"]*)"', text))


def load_consonants():
    text = (SRC / "Letters.kt").read_text(encoding="utf-8")
    return {glyph: cid for cid, glyph in re.findall(r'Letter\("(c\d+)", "(.)"', text)}


def build(thai, keys, patterns, consonants):
    rest = [ch for ch in thai if ch not in TONES]
    vowels = []
    for key in keys:
        if key not in patterns:
            return None, f"okänd vokalnyckel {key}"
        for ch in patterns[key]:
            if ch not in rest:
                return None, f"{key} ({patterns[key]}) finns inte i ordet"
            rest.remove(ch)
        vowels.append(key[:3])
    cons = []
    for ch in rest:
        if ch not in consonants:
            return None, f"tecknet {ch} (U+{ord(ch):04X}) är varken konsonant i listan eller angivet som vokal"
        cons.append(consonants[ch])
    return (set(cons), set(vowels), rest), None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("-v", "--verbose", action="store_true")
    ap.add_argument("--c", help="konsonanter (tecken eller id), kommaseparerade")
    ap.add_argument("--v", help="vokal-id, kommaseparerade")
    args = ap.parse_args()

    patterns = load_patterns()
    consonants = load_consonants()
    glyph_of = {cid: g for g, cid in consonants.items()}
    errors, entries, seen = [], [], {}

    for n, line in enumerate(WORDS.read_text(encoding="utf-8").splitlines(), 1):
        if not line.strip() or line.startswith("#"):
            continue
        parts = line.split("|")
        if len(parts) < 2 or not parts[0].strip() or not parts[1].strip():
            errors.append(f"rad {n}: fel format: {line}")
            continue
        thai, sv = parts[0].strip(), parts[1].strip()
        keys = [k.strip() for k in parts[2].split(",") if k.strip()] if len(parts) > 2 else []
        res, err = build(thai, keys, patterns, consonants)
        if err:
            errors.append(f"rad {n}: {thai}: {err}")
            continue
        if thai in seen:
            errors.append(f"rad {n}: {thai} finns redan på rad {seen[thai]}")
            continue
        seen[thai] = n
        entries.append((thai, sv, keys, res[0], res[1]))
        if args.verbose:
            print(f"{thai:14} {sv:30} {' '.join(sorted(glyph_of[c] for c in res[0])):14} {','.join(keys)}")

    for e in errors:
        print("FEL", e)
    print(f"{len(entries)} ord ok, {len(errors)} fel")

    if args.c or args.v:
        cpool = {consonants.get(c, c) for c in (args.c or "").split(",") if c}
        vpool = {v for v in (args.v or "").split(",") if v}
        hits = [e for e in entries if e[3] <= cpool and e[4] <= vpool]
        print(f"\n{len(hits)} ord matchar:")
        for e in hits:
            print(f"  {e[0]}  {e[1]}")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
