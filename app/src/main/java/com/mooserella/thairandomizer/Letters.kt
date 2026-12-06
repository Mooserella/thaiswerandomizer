package com.mooserella.thairandomizer

data class Letter(
    val id: String,
    val glyph: String,
    val word: String,
    val roman: String,
    val meaning: String,
    val sound: String,
    val cls: String,
)

object Letters {
    val ALL = listOf(
    Letter("c01", "ก", "ไก่", "gor gài", "kyckling", "g / k", "mellanklass"),
    Letter("c02", "ข", "ไข่", "khǒr khài", "ägg", "kh / k", "högklass"),
    Letter("c03", "ค", "ควาย", "khor khwaai", "buffel", "kh / k", "lågklass"),
    Letter("c04", "ฆ", "ระฆัง", "khor rá-khang", "klocka", "kh / k", "lågklass"),
    Letter("c05", "ง", "งู", "ngor nguu", "orm", "ng / ng", "lågklass"),
    Letter("c06", "จ", "จาน", "jor jaan", "tallrik", "j / t", "mellanklass"),
    Letter("c07", "ฉ", "ฉิ่ง", "chǒr chìng", "cymbaler", "ch / -", "högklass"),
    Letter("c08", "ช", "ช้าง", "chor cháang", "elefant", "ch / t", "lågklass"),
    Letter("c09", "ซ", "โซ่", "sor sôh", "kedja", "s / t", "lågklass"),
    Letter("c10", "ฌ", "เฌอ", "chor choe", "träd", "ch / -", "lågklass"),
    Letter("c11", "ญ", "หญิง", "yor yǐng", "kvinna", "y / n", "lågklass"),
    Letter("c12", "ฎ", "ชฎา", "dor chá-daa", "huvudbonad", "d / t", "mellanklass"),
    Letter("c13", "ฏ", "ปฏัก", "dtor bpà-dtàk", "drivstav", "dt / t", "mellanklass"),
    Letter("c14", "ฐ", "ฐาน", "thǒr thǎan", "sockel", "th / t", "högklass"),
    Letter("c15", "ฑ", "มณโฑ", "thor mon-toh", "Montho (drottning)", "th / t", "lågklass"),
    Letter("c16", "ฒ", "ผู้เฒ่า", "thor pûu-tâo", "äldre person", "th / t", "lågklass"),
    Letter("c17", "ณ", "เณร", "nor neen", "novismunk", "n / n", "lågklass"),
    Letter("c18", "ด", "เด็ก", "dor dèk", "barn", "d / t", "mellanklass"),
    Letter("c19", "ต", "เต่า", "dtor dtào", "sköldpadda", "dt / t", "mellanklass"),
    Letter("c20", "ถ", "ถุง", "thǒr thǔng", "påse", "th / t", "högklass"),
    Letter("c21", "ท", "ทหาร", "thor tá-hǎan", "soldat", "th / t", "lågklass"),
    Letter("c22", "ธ", "ธง", "thor thong", "flagga", "th / t", "lågklass"),
    Letter("c23", "น", "หนู", "nor nǔu", "mus", "n / n", "lågklass"),
    Letter("c24", "บ", "ใบไม้", "bor bai-máai", "löv", "b / p", "mellanklass"),
    Letter("c25", "ป", "ปลา", "bpor bplaa", "fisk", "bp / p", "mellanklass"),
    Letter("c26", "ผ", "ผึ้ง", "phǒr phûeng", "bi", "ph / -", "högklass"),
    Letter("c27", "ฝ", "ฝา", "fǒr fǎa", "lock", "f / -", "högklass"),
    Letter("c28", "พ", "พาน", "phor phaan", "bricka", "ph / p", "lågklass"),
    Letter("c29", "ฟ", "ฟัน", "for fan", "tand", "f / p", "lågklass"),
    Letter("c30", "ภ", "สำเภา", "phor sǎm-phao", "segelfartyg", "ph / p", "lågklass"),
    Letter("c31", "ม", "ม้า", "mor máa", "häst", "m / m", "lågklass"),
    Letter("c32", "ย", "ยักษ์", "yor yák", "jätte", "y / y", "lågklass"),
    Letter("c33", "ร", "เรือ", "ror rua", "båt", "r / n", "lågklass"),
    Letter("c34", "ล", "ลิง", "lor ling", "apa", "l / n", "lågklass"),
    Letter("c35", "ว", "แหวน", "wor wǎen", "ring", "w / w", "lågklass"),
    Letter("c36", "ศ", "ศาลา", "sǒr sǎa-laa", "paviljong", "s / t", "högklass"),
    Letter("c37", "ษ", "ฤๅษี", "sǒr rue-sǐi", "eremit", "s / t", "högklass"),
    Letter("c38", "ส", "เสือ", "sǒr sǔea", "tiger", "s / t", "högklass"),
    Letter("c39", "ห", "หีบ", "hǒr hìip", "kista", "h / -", "högklass"),
    Letter("c40", "ฬ", "จุฬา", "lor jù-laa", "drake", "l / n", "lågklass"),
    Letter("c41", "อ", "อ่าง", "or àang", "balja", "vokalbärare / -", "mellanklass"),
    Letter("c42", "ฮ", "นกฮูก", "hor nók-hûuk", "uggla", "h / -", "lågklass"),
    )

    fun byId(id: String?): Letter? =
        ALL.firstOrNull { it.id == id } ?: Vowels.ALL.firstOrNull { it.id == id }

    /** All letters of a category: "c" for consonants, "v" for vowels. */
    fun of(cat: String): List<Letter> = if (cat == "v") Vowels.ALL else ALL

    /**
     * The 20 consonants most used in real Thai text, about 91 % of all consonants:
     * น ร อ ก ม ง ย ว ล ท ด ค ส บ ห ต ป จ พ ช.
     */
    private val COMMON_C = setOf(
        "c23", "c33", "c41", "c01", "c31", "c05", "c32", "c35", "c34", "c21",
        "c18", "c03", "c38", "c24", "c39", "c19", "c25", "c06", "c28", "c08",
    )

    /** The 12 vowels to start with: อะ อา อิ อี อุ อู เอ แอ โอ ออ ไอ เอา. */
    private val COMMON_V = setOf(
        "v01", "v02", "v03", "v04", "v07", "v08", "v10", "v12", "v14", "v16", "v24", "v26",
    )

    /** Ids of the most used letters of a category, for the Vanligaste button. */
    fun common(cat: String): Set<String> = if (cat == "v") COMMON_V else COMMON_C
}
