package com.mooserella.thairandomizer

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

/**
 * Trains everyday words that are written only with letters from the pool chosen on the main screen.
 * Follows the "Omvänt" switch: without it the Thai word is shown first, with it the Swedish meaning.
 * Visa svar shows the other side and reads the Thai word aloud.
 */
class WordActivity : Activity(), TextToSpeech.OnInitListener {
    private val bg = Color.parseColor("#17151A")
    private val card = Color.parseColor("#211E24")
    private val fg = Color.parseColor("#EFE9E2")
    private val muted = Color.parseColor("#A39B91")
    private val accent = Color.parseColor("#E86B8F")
    private val off = Color.parseColor("#2C2830")

    private var tts: TextToSpeech? = null
    private var initDone = false     // the engine has answered, one way or the other
    private var ttsInit = false      // the engine has started
    private var thaiOk = false       // and it can speak Thai
    private var askedInstall = false // so the install question comes up once on its own

    private var matches: List<WordEntry> = emptyList()
    private var queue = ArrayDeque<WordEntry>()
    private var cur: WordEntry? = null
    private var revealed = false

    private lateinit var countView: TextView
    private lateinit var poolView: TextView
    private lateinit var promptView: TextView
    private lateinit var hintView: TextView
    private lateinit var revealBox: LinearLayout
    private lateinit var mainBtn: Button

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun text(s: String, sizeSp: Float, color: Int = fg, bold: Boolean = false) =
        TextView(this).apply {
            text = s
            textSize = sizeSp
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun button(s: String, onClick: () -> Unit) = Button(this).apply {
        text = s
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(accent)
        setOnClickListener { onClick() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(24), dp(16), dp(32))
        }
        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg)
            fitsSystemWindows = true
            addView(col)
        })

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(text("Camla · Ordträning", 13f, muted, true), LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(button("Tillbaka") { finish() })
        col.addView(top)

        val cardBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(card)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        promptView = text("", 64f).apply { gravity = Gravity.CENTER }
        hintView = text("", 14f, muted).apply { gravity = Gravity.CENTER }
        revealBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        mainBtn = button("Visa svar") {
            if (cur == null) return@button
            if (!revealed) {
                revealed = true
                render()
                speak(auto = true)
            } else {
                next()
            }
        }
        cardBox.addView(promptView)
        cardBox.addView(hintView)
        cardBox.addView(revealBox, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        cardBox.addView(mainBtn, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(12) })
        col.addView(cardBox, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

        countView = text("", 14f, muted)
        col.addView(countView, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(16) })
        poolView = text("", 14f, muted)
        col.addView(poolView, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(8) })
        col.addView(
            text("Orden använder bara bokstäverna i urvalet på första skärmen, men inte nödvändigtvis alla. Tonmarkörer styrs av kryssrutan där.", 12f, muted),
            LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(8) }
        )

        tts = TextToSpeech(this, this)
        loadMatches()
        next()
    }

    override fun onInit(status: Int) {
        initDone = true
        ttsInit = status == TextToSpeech.SUCCESS
        if (ttsInit) checkThai()
    }

    /** True when the speech engine has a Thai voice. Checked again on return from the install screen. */
    private fun checkThai() {
        val t = tts ?: return
        val r = t.setLanguage(Locale("th", "TH"))
        thaiOk = r >= TextToSpeech.LANG_AVAILABLE
        if (thaiOk) t.setSpeechRate(0.85f)
    }

    override fun onResume() {
        super.onResume()
        if (ttsInit && !thaiOk) checkThai()
    }

    /** Reads the pools saved by the main screen and finds the words that fit them. */
    private fun loadMatches() {
        val cPool = Prefs.pool(this, "c")
        val vPool = Prefs.pool(this, "v")
        matches = Words.matching(this, cPool, vPool, Prefs.wordTones(this))
        queue = ArrayDeque()

        countView.text = when (matches.size) {
            0 -> "Inga ord matchar urvalet"
            1 -> "1 ord matchar urvalet"
            else -> "${matches.size} ord matchar urvalet"
        }
        val cs = Letters.of("c").filter { it.id in cPool }.joinToString(" ") { it.glyph }
        val vs = Letters.of("v").filter { it.id in vPool }.joinToString("  ") { it.glyph }
        poolView.text = "Konsonanter: " + cs.ifEmpty { "–" } + "\nVokaler: " + vs.ifEmpty { "–" } +
            "\nTonmarkörer: " + if (Prefs.wordTones(this)) "med" else "utan"
    }

    /** Takes the words in random order and starts over, in a new order, first when all have been shown. */
    private fun next() {
        if (matches.isEmpty()) {
            cur = null
            revealed = false
            render()
            return
        }
        if (queue.isEmpty()) {
            val shuffled = matches.shuffled().toMutableList()
            // Do not show the word we just had again directly after the reshuffle.
            if (shuffled.size > 1 && shuffled.first() == cur) {
                val last = shuffled.lastIndex
                shuffled[0] = shuffled[last].also { shuffled[last] = shuffled[0] }
            }
            queue = ArrayDeque(shuffled)
        }
        cur = queue.removeFirst()
        revealed = false
        render()
    }

    private fun render() {
        revealBox.removeAllViews()
        val w = cur
        if (w == null) {
            promptView.textSize = 28f
            promptView.text = "Inga ord"
            hintView.text = "Inga ord kan skrivas med bara de valda bokstäverna. Lägg till fler bokstäver i urvalet på första skärmen."
            revealBox.visibility = View.GONE
            mainBtn.text = "Visa svar"
            mainBtn.isEnabled = false
            mainBtn.setBackgroundColor(off)
            mainBtn.setTextColor(muted)
            return
        }
        mainBtn.isEnabled = true
        mainBtn.setBackgroundColor(accent)
        mainBtn.setTextColor(Color.WHITE)

        val reverse = Prefs.reverse(this)
        if (reverse) {
            promptView.textSize = 36f
            promptView.text = w.sv.replaceFirstChar { it.uppercase() }
            hintView.text = "Hur säger man det på thai?"
        } else {
            promptView.textSize = 64f
            promptView.text = w.thai
            hintView.text = "Vad betyder ordet?"
        }

        if (!revealed) {
            revealBox.visibility = View.GONE
            mainBtn.text = "Visa svar"
            return
        }
        revealBox.visibility = View.VISIBLE
        mainBtn.text = "Nästa"

        if (reverse) {
            revealBox.addView(text(w.thai, 64f).apply { gravity = Gravity.CENTER })
        } else {
            revealBox.addView(text(w.sv.replaceFirstChar { it.uppercase() }, 28f, fg, true).apply { gravity = Gravity.CENTER })
        }
        revealBox.addView(button("▶ Lyssna") { speak(auto = false) }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(8) })
    }

    /** Reads the Thai word aloud. [auto] is true when the answer was just revealed, so the install question is not repeated every time. */
    private fun speak(auto: Boolean) {
        val w = cur ?: return
        if (!initDone) return // the engine is still starting, a second later it is ready
        if (ttsInit && thaiOk) {
            tts?.speak(w.thai, TextToSpeech.QUEUE_FLUSH, null, "word")
            return
        }
        if (!auto || !askedInstall) {
            askedInstall = true
            offerInstall()
        }
    }

    private fun offerInstall() {
        val message = if (ttsInit) {
            "För att höra orden behöver Androids talsyntes ha en thailändsk röst. Vill du installera den?"
        } else {
            "Telefonen har ingen fungerande talsyntes. Vill du öppna inställningarna för text-till-tal?"
        }
        AlertDialog.Builder(this)
            .setTitle("Thailändsk röst saknas")
            .setMessage(message)
            .setPositiveButton(if (ttsInit) "Installera" else "Öppna") { _, _ -> openVoiceSetup() }
            .setNegativeButton("Inte nu", null)
            .show()
    }

    private fun openVoiceSetup() {
        val install = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
        val settings = Intent("com.android.settings.TTS_SETTINGS")
        try {
            startActivity(if (ttsInit) install else settings)
        } catch (e: ActivityNotFoundException) {
            try {
                startActivity(settings)
            } catch (e2: ActivityNotFoundException) {
                android.widget.Toast.makeText(
                    this, "Öppna Inställningar > System > Språk > Text-till-tal och installera thailändska.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}
