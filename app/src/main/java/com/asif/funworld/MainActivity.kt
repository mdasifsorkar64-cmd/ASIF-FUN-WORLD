package com.asif.funworld

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import android.view.Gravity
import android.widget.*
import android.content.Context
import kotlin.random.Random

private const val BG = 0xFF080B16.toInt()
private const val CARD = 0xFF111A2E.toInt()
private const val CYAN = 0xFF32D9FF.toInt()
private const val PURPLE = 0xFF9B5CFF.toInt()
private const val WHITE = 0xFFF3F6FF.toInt()

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private var best = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        best = getPreferences(0).getInt("best", 0)
        home()
    }

    private fun base(title: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 18, 20, 20)
            setBackgroundColor(BG)
        }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
        text(title, 25, CYAN, true)
        text("ASIF FUN WORLD  •  OFFLINE", 11, 0xFF8793B2.toInt())
        gap(18)
    }

    private fun text(s: String, size: Int, color: Int, bold: Boolean = false) {
        root.addView(TextView(this).apply {
            text = s
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 5, 0, 5)
        })
    }

    private fun gap(h: Int) {
        root.addView(View(this), LinearLayout.LayoutParams(1, h))
    }

    private fun button(label: String, action: () -> Unit) {
        root.addView(Button(this).apply {
            text = label
            textSize = 15f
            setTextColor(WHITE)
            setBackgroundColor(CARD)
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = 10
        })
    }

    private fun home() {
        base("ASIF FUN WORLD")
        text("তোমার নিজের ছোট্ট অফলাইন বিনোদনের জগৎ", 16, WHITE)
        text("Best Score: $best", 14, PURPLE, true)
        gap(10)
        button("✨  Magic Touch") { magicTouch() }
        button("🎁  Mystery Box") { mysteryBox() }
        button("🪐  Mini Universe") { universe() }
        button("🎵  Sound Playground") { soundPlayground() }
        button("🌌  Visual Simulator") { visualSimulator() }
        button("🎮  Mini Arcade") { miniArcade() }
        gap(12)
        text("কোনো লগইন নেই • কোনো বিজ্ঞাপন নেই • কোনো নেটওয়ার্ক নেই", 12, 0xFF8793B2.toInt())
    }

    private fun backButton() = button("←  হোমে ফিরে যাও") { home() }

    private fun magicTouch() {
        base("MAGIC TOUCH")
        text("স্ক্রিনে ট্যাপ করো, আলো ছড়িয়ে পড়বে!", 15, WHITE)
        val board = MagicBoard(this)
        root.addView(board, LinearLayout.LayoutParams(-1, 650))
        backButton()
    }

    private fun mysteryBox() {
        base("MYSTERY BOX")
        text("বাক্স খুলে আজকের চমক দেখো।", 15, WHITE)
        val result = TextView(this).apply {
            text = "🎁"
            textSize = 72f
            gravity = Gravity.CENTER
            setTextColor(CYAN)
            setPadding(0, 45, 0, 45)
        }
        root.addView(result)
        button("বাক্স খোলো") {
            val prizes = listOf(
                "✨ আজ তোমার দিন!", "🌟 তুমি অসাধারণ!",
                "💎 নতুন কিছু চেষ্টা করো!", "🚀 এবার আরও এগিয়ে যাও!",
                "🎉 নিজের জন্য একটু আনন্দ!"
            )
            result.text = prizes.random()
            result.textSize = 24f
        }
        backButton()
    }

    private fun universe() {
        base("MINI UNIVERSE")
        text("নিজের গ্রহের রং বদলাও।", 15, WHITE)
        val planet = View(this)
        var color = PURPLE
        planet.background = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(color)
        }
        root.addView(planet, LinearLayout.LayoutParams(220, 220).apply {
            gravity = Gravity.CENTER
            topMargin = 35
            bottomMargin = 35
        })
        button("গ্রহের রং বদলাও") {
            color = listOf(CYAN, PURPLE, 0xFFFF6DAA.toInt(), 0xFFFFC857.toInt()).random()
            planet.background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(color)
            }
        }
        backButton()
    }

    private fun soundPlayground() {
        base("SOUND PLAYGROUND")
        text("টাচ করে সাউন্ড তৈরি করো।", 15, WHITE)
        val tone = android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC, 80)
        val pads = listOf(440, 523, 659, 784, 880, 1046)
        pads.forEachIndexed { i, hz ->
            button("♪  Sound Pad ${i + 1}") {
                tone.startTone(
                    android.media.ToneGenerator.TONE_DTMF_0 + (i % 10),
                    180
                )
            }
        }
        text("সাউন্ড ফোনের নিজস্ব টোন ব্যবহার করে।", 12, 0xFF8793B2.toInt())
        backButton()
    }

    private fun visualSimulator() {
        base("VISUAL SIMULATOR")
        text("স্ক্রিনে আঙুল টেনে আলোর রেখা আঁকো।", 15, WHITE)
        root.addView(GlowCanvas(this), LinearLayout.LayoutParams(-1, 620))
        backButton()
    }

    private fun miniArcade() {
        base("MINI ARCADE")
        text("দ্রুত ট্যাপ করে ১০ সেকেন্ডে যত পারো পয়েন্ট করো!", 15, WHITE)
        val scoreView = TextView(this).apply {
            text = "Score: 0"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(CYAN)
        }
        root.addView(scoreView)
        val tap = Button(this).apply {
            text = "TAP!"
            textSize = 26f
            setOnClickListener {
                val n = scoreView.text.toString().substringAfter(": ").toInt() + 1
                scoreView.text = "Score: $n"
            }
        }
        root.addView(tap, LinearLayout.LayoutParams(-1, 150))
        button("স্কোর সেভ করো") {
            val n = scoreView.text.toString().substringAfter(": ").toInt()
            if (n > best) best = n
            getPreferences(0).edit().putInt("best", best).apply()
            scoreView.text = "Best: $best"
        }
        backButton()
    }
}

class MagicBoard(context: Context) : View(context) {
    private val dots = mutableListOf<Pair<Float, Float>>()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        c.drawColor(BG)
        dots.forEachIndexed { i, d ->
            p.color = if (i % 2 == 0) CYAN else PURPLE
            p.style = Paint.Style.FILL
            c.drawCircle(d.first, d.second, 18f + (i % 5) * 5f, p)
        }
    }
    override fun onTouchEvent(e: android.view.MotionEvent): Boolean {
        if (e.action == android.view.MotionEvent.ACTION_DOWN ||
            e.action == android.view.MotionEvent.ACTION_MOVE) {
            dots.add(e.x to e.y)
            if (dots.size > 180) dots.removeAt(0)
            invalidate()
        }
        return true
    }
}

class GlowCanvas(context: Context) : View(context) {
    private val points = mutableListOf<Pair<Float, Float>>()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = CYAN
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
    }
    override fun onDraw(c: Canvas) {
        c.drawColor(BG)
        points.forEach { c.drawCircle(it.first, it.second, 7f, p) }
    }
    override fun onTouchEvent(e: android.view.MotionEvent): Boolean {
        if (e.action == android.view.MotionEvent.ACTION_DOWN ||
            e.action == android.view.MotionEvent.ACTION_MOVE) {
            points.add(e.x to e.y)
            if (points.size > 500) points.removeAt(0)
            invalidate()
        }
        return true
    }
}
