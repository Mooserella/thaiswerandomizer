package com.mooserella.thairandomizer

import android.content.Context

/**
 * An everyday word with the letters it is written with.
 * [consonants] and [vowels] are letter ids (c01, v01 ...), the same ids the pool in [Prefs] uses.
 */
class WordEntry(
    val thai: String,
    val sv: String,
    val consonants: Set<String>,
    val vowels: Set<String>,
    val hasTones: Boolean,
)

/**
 * The word list in assets/words.txt, one line per word: thai|svenska|vowel keys.
 * The file explains the format. Only the vowels are written down per word; the consonants are
 * what remains when the vowel signs and tone marks are taken away.
 */
object Words {
    /** The tone marks. They are not letters in the pool; a setting decides if words with them are used. */
    private const val TONES = "่้๊๋"

    /**
     * The written signs of each vowel. A letter after the id is another way of writing the same vowel,
     * for example v01b is the short a that is written with a sign above the consonant.
     * The signs are removed one by one, so their order and any tone mark between them do not matter.
     */
    private val PATTERNS = mapOf(
        "v01" to "ะ", "v01b" to "ั",
        "v02" to "า",
        "v03" to "ิ",
        "v04" to "ี",
        "v05" to "ึ",
        "v06" to "ือ", "v06b" to "ื",
        "v07" to "ุ",
        "v08" to "ู",
        "v09" to "เะ", "v09b" to "เ็",
        "v10" to "เ",
        "v11" to "แะ", "v11b" to "แ็",
        "v12" to "แ",
        "v13" to "โะ",
        "v14" to "โ",
        "v15" to "เาะ", "v15b" to "็",
        "v16" to "อ",
        "v17" to "เอะ",
        "v18" to "เอ", "v18b" to "เิ",
        "v19" to "เียะ",
        "v20" to "เีย",
        "v21" to "เือ",
        "v22" to "ัว", "v22b" to "ว",
        "v23" to "ำ",
        "v24" to "ไ",
        "v25" to "ใ",
        "v26" to "เา",
        "v27" to "ฤ",
        "v28" to "ฤๅ",
    )

    private val CONSONANT_ID: Map<Char, String> = Letters.ALL.associate { it.glyph[0] to it.id }

    private var cache: List<WordEntry>? = null

    /** Reads the list once. Lines that do not add up are skipped instead of crashing the app. */
    fun all(context: Context): List<WordEntry> {
        cache?.let { return it }
        val lines = context.assets.open("words.txt").bufferedReader(Charsets.UTF_8).use { it.readLines() }
        val list = lines.mapNotNull { parse(it) }
        cache = list
        return list
    }

    private fun parse(line: String): WordEntry? {
        if (line.isBlank() || line.startsWith("#")) return null
        val parts = line.split("|")
        if (parts.size < 2) return null
        val thai = parts[0].trim()
        val sv = parts[1].trim()
        val keys = if (parts.size > 2) parts[2].split(",").map { it.trim() }.filter { it.isNotEmpty() } else emptyList()
        return build(thai, sv, keys)
    }

    /** Works out which consonants and vowels a word is made of, or null if the vowel keys do not fit the word. */
    fun build(thai: String, sv: String, vowelKeys: List<String>): WordEntry? {
        if (thai.isEmpty() || sv.isEmpty()) return null
        val rest = thai.filter { it !in TONES }.toMutableList()
        val vowels = HashSet<String>()
        for (key in vowelKeys) {
            val pattern = PATTERNS[key] ?: return null
            for (ch in pattern) {
                if (!rest.remove(ch)) return null
            }
            vowels.add(key.substring(0, 3))
        }
        val consonants = HashSet<String>()
        for (ch in rest) {
            consonants.add(CONSONANT_ID[ch] ?: return null)
        }
        return WordEntry(thai, sv, consonants, vowels, thai.any { it in TONES })
    }

    /**
     * The words that use only letters from the two pools. They do not have to use all of them.
     * Words with tone marks are left out unless [withTones] is true.
     */
    fun matching(
        context: Context,
        consonantPool: Set<String>,
        vowelPool: Set<String>,
        withTones: Boolean,
    ): List<WordEntry> =
        all(context).filter {
            (withTones || !it.hasTones) &&
                consonantPool.containsAll(it.consonants) && vowelPool.containsAll(it.vowels)
        }
}
