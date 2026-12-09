package com.asif.funworld

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import android.media.AudioManager
import android.media.ToneGenerator
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

/**
 * Standalone offline arcade engine. Each mode has its own interaction rule,
 * hazards, scoring and round progression. Modes 22/23 are dedicated Chess/Sudoku views.
 */
class ArcadeMiniGameView(context: Context, private val mode: Int, private val gameName: String) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var tone = ToneGenerator(AudioManager.STREAM_MUSIC, 72)
    private var soundOn = true
    private var running = false
    private var gameOver = false
    private var won = false
    private var score = 0
    private var lives = 3
    private var level = 1
    private var frame = 0
    private var playerX = .5f
    private var playerY = .76f
    private var targetX = .5f
    private var targetY = .32f
    private var startX = 0f
    private var startY = 0f
    private var lastX = 0f
    private var lastY = 0f
    private var dragging = false
    private var jumpUntil = 0
    private var towerCount = 0
    private var pinballLaunched = false
    private var lane = 1
    private var fishBite = false
    private var fishTimer = 0
    private var ballX = .5f
    private var ballY = .72f
    private var targetColor = 0
    private var best = 0
    private val colors = intArrayOf(0xFFFF596F.toInt(), 0xFF35DFFF.toInt(), 0xFFFFC857.toInt(), 0xFF9B6BFF.toInt())
    private val hazards = mutableListOf<Pair<Float, Float>>()
    private val stars = List(36) { Random.nextFloat() to Random.nextFloat() }

    private fun dp(v: Int): Float = v * resources.displayMetrics.density
    private fun fill(color: Int) { paint.color = color; paint.style = Paint.Style.FILL; paint.textAlign = Paint.Align.LEFT; paint.typeface = Typeface.DEFAULT }
    private fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int, radius: Float = dp(8)) {
        fill(color); c.drawRoundRect(x, y, x + w, y + h, radius, radius, paint)
    }
    private fun circle(c: Canvas, x: Float, y: Float, r: Float, color: Int) { fill(color); c.drawCircle(x, y, r, paint) }
    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int, center: Boolean = false) {
        fill(color); paint.textSize = dp(size.toInt()).coerceAtLeast(size); paint.typeface = Typeface.DEFAULT_BOLD
        paint.textAlign = if (center) Paint.Align.CENTER else Paint.Align.LEFT; c.drawText(s, x, y, paint); paint.textAlign = Paint.Align.LEFT
    }
    private fun beep(ok: Boolean = true) {
        if (soundOn) tone.startTone(if (ok) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK, 95)
    }
    fun setSound(enabled: Boolean) { soundOn = enabled; if (enabled) beep() }
    fun toggleSound() = setSound(!soundOn)
    fun setSoundVolume(value: Int) { tone.release(); tone = ToneGenerator(AudioManager.STREAM_MUSIC, value.coerceIn(0, 100)) }
    fun startGame() { if (gameOver || won) resetGame(); running = true; invalidate() }
    fun pauseGame() { running = false; invalidate() }
    fun resetGame() {
        running = false; gameOver = false; won = false; score = 0; lives = 3; level = 1; frame = 0
        playerX = .5f; playerY = .76f; targetX = .5f; targetY = .30f; lane = 1
        jumpUntil = 0; towerCount = 0; pinballLaunched = false; fishBite = false; fishTimer = 0; ballX = .5f; ballY = .72f
        hazards.clear(); nextTarget(); invalidate()
    }
    fun instruction(): String = when (mode) {
        2 -> "জিপ: আঙুল দিয়ে স্টিয়ারিং করো, সবুজ চেকপয়েন্টে পৌঁছাও; পাথর এড়িয়ে চলো।"
        3 -> "বাস: বাম/ডান টাচে লেন বদলাও, যাত্রী স্টপে থামো; ট্রাফিক এড়িয়ে চলো।"
        4 -> "পার্কিং: গাড়ি টেনে পার্কিং বক্সের ভেতরে রাখো, ধাক্কা লাগলে লাইফ কমবে।"
        5 -> "বাইক স্টান্ট: র‍্যাম্পের কাছে ওপরের দিকে সোয়াইপ করে জাম্প করো।"
        6 -> "মনস্টার ট্রাক: বাধা কাছে এলে নিচের JUMP জোনে টাচ করো।"
        7 -> "ড্রিফট: বাঁক অনুযায়ী বাম/ডান সোয়াইপ করে গেটের ভেতর দিয়ে যাও।"
        8 -> "জঙ্গল রান: বাধার আগে ওপরের দিকে সোয়াইপ করে লাফাও, কয়েন সংগ্রহ করো।"
        9 -> "স্পেস শুটার: শত্রু জাহাজে টাচ করে গুলি করো; মিসাইল এড়িয়ে চলো।"
        10 -> "জম্বি সারভাইভাল: জম্বি নিচে পৌঁছানোর আগে প্রতিটিতে টাচ করে মারো।"
        11 -> "হেলিকপ্টার: আঙুল ধরে উচ্চতা নিয়ন্ত্রণ করো, আকাশি গেট পার হও।"
        12 -> "বিমান: টেনে বিমান চালাও, রিংয়ের মাঝখান দিয়ে উড়ে যাও।"
        13 -> "ট্রেন রানার: বাম/ডান পাশে টাচ করে তিন লেনে বদলাও, বাধা এড়াও।"
        14 -> "জাম্প মাস্টার: স্ক্রিনে টাচ করে প্ল্যাটফর্মে লাফাও।"
        15 -> "ফুটবল: বল থেকে গোলের দিকে ওপরমুখী সোয়াইপ করে শট নাও।"
        16 -> "এয়ার হকি: প্যাডেল টেনে পাককে প্রতিপক্ষের গোলমুখে পাঠাও।"
        17 -> "আর্চারি: লক্ষ্য থেকে দূরে টেনে ছেড়ে তীর ছোড়ো।"
        18 -> "বাস্কেটবল: বল থেকে বাস্কেটের দিকে ওপরমুখী সোয়াইপ করো।"
        19 -> "বোলিং: বলের ওপর থেকে পিনের দিকে সোজা সোয়াইপ করো।"
        20 -> "৮ বল পুল: কিউ বল থেকে লক্ষ্য বলের দিকে সোয়াইপ করো।"
        21 -> "ফিশিং: ছিপ ফেলো, মাছ কামড় দিলে মাছের জায়গায় টাচ করো।"
        24 -> "কালার ম্যাচ: ওপরের রঙ দেখে নিচের চারটি রঙের সঠিকটি বেছে নাও।"
        25 -> "পিনবল: বল চালু করো; নিচের বাঁ/ডান ফ্লিপারে টাচ করে বল ওপরে পাঠাও।"
        26 -> "টাওয়ার ডিফেন্স: শত্রুর পথের পাশে টাচ করে টাওয়ার বসাও; টাওয়ার শত্রু থামাবে।"
        else -> "ট্যাংক: ট্যাংক টেনে নিশানা করো, শত্রু ট্যাংকে টাচ করে গুলি ছোড়ো।"
    }
    private fun nextTarget() {
        targetX = Random.nextFloat() * .68f + .16f
        targetY = Random.nextFloat() * .34f + .24f
        targetColor = Random.nextInt(4)
        if (mode == 13) targetX = listOf(.166f, .5f, .833f).random()
        if (mode == 21) { fishBite = false; fishTimer = 0 }
    }
    private fun award() {
        score++
        beep(true)
        val targetScore = 5 + level * 2
        if (score >= targetScore) {
            if (level >= 5) { won = true; running = false }
            else { level++; score = 0; lives = minOf(3, lives + 1); hazards.clear(); beep(true) }
        }
        nextTarget()
    }
    private fun damage() {
        lives--; beep(false)
        if (lives <= 0) { gameOver = true; running = false }
    }
    private fun spawnHazard() {
        if (hazards.size < 5 && Random.nextFloat() < (.035f + level * .008f)) {
            hazards.add(Random.nextFloat() * .76f + .12f to -.08f)
        }
    }
    private fun drawHud(c: Canvas, w: Float) {
        text(c, "SCORE $score", dp(12), dp(24), 14f, 0xFFF4F7FF.toInt())
        text(c, "LEVEL $level/5", w * .42f, dp(24), 13f, 0xFF35DFFF.toInt())
        text(c, "♥ $lives", w - dp(58), dp(24), 14f, 0xFFFF758B.toInt())
    }
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        c.drawColor(0xFF091326.toInt())
        when (mode) {
            2,3,7,13 -> {
                rect(c, w*.08f, h*.10f, w*.84f, h*.78f, 0xFF283747.toInt(), dp(12))
                for (i in 1..2) rect(c, w*(.08f+i*.28f), h*.10f, dp(3), h*.78f, 0xFFB7C6D8.toInt(), 0f)
                for (i in 0..6) rect(c, w*.49f, h*(.15f+i*.11f), dp(3), h*.045f, 0xFFE5E7EB.toInt(), 0f)
                hazards.forEach { rect(c, w*it.first-dp(12), h*it.second, dp(24), dp(34), 0xFFFF665C.toInt()) }
                rect(c, w*playerX-dp(16), h*.72f, dp(32), dp(48), 0xFF35DFFF.toInt(), dp(7))
                circle(c,w*targetX,h*.20f,dp(15),0xFF55E6A5.toInt())
            }
            4 -> {
                rect(c,w*.08f,h*.12f,w*.84f,h*.72f,0xFF31544B.toInt(),dp(15))
                for(i in 0..2) rect(c,w*(.18f+i*.23f),h*.18f,w*.17f,h*.18f,0xFF1B2639.toInt(),dp(6))
                rect(c,w*targetX-dp(34),h*targetY-dp(25),dp(68),dp(50),0x8855E6A5.toInt(),dp(5))
                rect(c,w*playerX-dp(22),h*playerY-dp(15),dp(44),dp(30),0xFF35DFFF.toInt(),dp(6))
            }
            5,6,8,14 -> {
                rect(c,0f,h*.80f,w,h*.20f,0xFF28543B.toInt(),0f)
                for(i in 0..4) rect(c,w*(i*.24f),h*.70f,dp(30),h*.10f,0xFF466D4E.toInt())
                hazards.forEach { rect(c,w*it.first-dp(12),h*it.second,dp(24),dp(28),0xFFFF665C.toInt()) }
                circle(c,w*playerX,h*if(frame<jumpUntil) .54f else .74f,dp(17),0xFF35DFFF.toInt())
                if(mode==8) circle(c,w*targetX,h*.62f,dp(9),0xFFFFC857.toInt())
            }
            9,10,27 -> {
                stars.forEach { circle(c,w*it.first,h*it.second,dp(1),0xFFB5C8E8.toInt()) }
                hazards.forEach { circle(c,w*it.first,h*it.second,dp(13),0xFFFF596F.toInt()) }
                circle(c,w*targetX,h*targetY,dp(22),if(mode==10)0xFF8CCB69.toInt() else 0xFFFF596F.toInt())
                circle(c,w*targetX-dp(7),h*targetY-dp(4),dp(3),0xFFFFFFFF.toInt())
                circle(c,w*targetX+dp(7),h*targetY-dp(4),dp(3),0xFFFFFFFF.toInt())
                if(mode==27) rect(c,w*playerX-dp(20),h*.76f,dp(40),dp(28),0xFF35DFFF.toInt())
                else circle(c,w*playerX,h*.80f,dp(15),0xFF35DFFF.toInt())
            }
            11,12 -> {
                stars.forEach { circle(c,w*it.first,h*it.second,dp(1),0xFFB5C8E8.toInt()) }
                for(i in 0..2) rect(c,w*(.16f+i*.27f),h*(.16f+i*.20f),dp(12),dp(62),0xFF55E6A5.toInt(),dp(5))
                text(c,if(mode==11)"✦" else "✈",w*playerX,h*playerY,34f,0xFF35DFFF.toInt(),true)
            }
            15,18,19,20 -> {
                rect(c,w*.08f,h*.12f,w*.84f,h*.74f,0xFF176044.toInt(),dp(18))
                circle(c,w*targetX,h*.24f,dp(25),0xFFFFC857.toInt())
                circle(c,w*playerX,h*.73f,dp(16),0xFFF4F7FF.toInt())
                if(mode==15) rect(c,w*.35f,h*.12f,w*.30f,dp(10),0xFFFFFFFF.toInt(),dp(4))
                if(mode==19) for(i in 0..5) circle(c,w*(.40f+(i%3)*.08f),h*(.25f+(i/3)*.06f),dp(9),0xFFFFD166.toInt())
                if(mode==20) for(i in 0..5) circle(c,w*(.30f+(i%3)*.10f),h*(.32f+(i/3)*.08f),dp(8),colors[i%4])
            }
            16 -> {
                rect(c,w*.08f,h*.10f,w*.84f,h*.78f,0xFF155D4B.toInt(),dp(16))
                rect(c,w*.08f,h*.43f,w*.84f,dp(2),0xFFE9F5E9.toInt(),0f)
                rect(c,w*.08f,h*.38f,dp(8),h*.12f,0xFFFFFFFF.toInt(),0f)
                rect(c,w*.84f,h*.38f,dp(8),h*.12f,0xFFFFFFFF.toInt(),0f)
                circle(c,w*playerX,h*playerY,dp(20),0xFF35DFFF.toInt())
                circle(c,w*targetX,h*targetY,dp(10),0xFFFFFFFF.toInt())
            }
            17 -> {
                circle(c,w*.15f,h*.76f,dp(16),0xFFB87943.toInt())
                for(i in 1..5) circle(c,w*.78f,h*(.20f+i*.10f),dp(28-i*4),if(i==3)0xFFFF596F.toInt() else 0xFFFFC857.toInt())
                rect(c,w*.15f,h*.74f,w*.64f,dp(3),0xFFFFFFFF.toInt(),0f)
            }
            21 -> {
                rect(c,0f,h*.57f,w,h*.43f,0xFF124D75.toInt(),0f)
                rect(c,w*.50f,h*.12f,dp(3),h*.44f,0xFFC9A66B.toInt(),0f)
                circle(c,w*.50f,h*.58f,dp(6),0xFFFFC857.toInt())
                circle(c,w*targetX,h*(if(fishBite).68f else .78f),dp(16),0xFF55C9E8.toInt())
                text(c,if(fishBite)"BITE! TAP FISH" else "WAIT FOR BITE",w/2,h*.30f,16f,0xFFFFFFFF.toInt(),true)
            }
            24 -> {
                circle(c,w*.5f,h*.30f,dp(38),colors[targetColor])
                for(i in 0..3) circle(c,w*(.20f+i*.20f),h*.70f,dp(24),colors[i])
            }
            25 -> {
                rect(c,w*.10f,h*.12f,w*.80f,h*.74f,0xFF253A5A.toInt(),dp(18))
                for(i in 0..4) circle(c,w*(.22f+i*.14f),h*(.26f+(i%2)*.18f),dp(9),0xFFFFC857.toInt())
                circle(c,w*ballX,h*ballY,dp(11),0xFFFFFFFF.toInt())
                rect(c,w*.18f,h*.78f,w*.24f,dp(12),0xFF35DFFF.toInt(),dp(8))
                rect(c,w*.58f,h*.78f,w*.24f,dp(12),0xFF9B6BFF.toInt(),dp(8))
            }
            26 -> {
                rect(c,w*.08f,h*.12f,w*.84f,h*.72f,0xFF254D39.toInt(),dp(16))
                for(i in 0..4) circle(c,w*(.18f+i*.16f),h*(.35f+(i%2)*.12f),dp(9),0xFFB9A47A.toInt())
                hazards.forEach { circle(c,w*it.first,h*it.second,dp(12),0xFFFF665C.toInt()) }
                for(i in 0 until towerCount) circle(c,w*(.18f+(i%4)*.20f),h*(.55f+(i/4)*.12f),dp(13),0xFF35DFFF.toInt())
                text(c,"TOWERS $towerCount",w*.5f,h*.75f,13f,0xFFFFFFFF.toInt(),true)
            }
            else -> {
                rect(c,w*.08f,h*.12f,w*.84f,h*.72f,0xFF394B5E.toInt(),dp(14))
                circle(c,w*targetX,h*targetY,dp(22),0xFFFF596F.toInt())
                rect(c,w*playerX-dp(22),h*.72f,dp(44),dp(34),0xFF35DFFF.toInt())
            }
        }
        drawHud(c,w)
        if (!running) {
            val message = when { won -> "YOU WIN! ALL 5 LEVELS"; gameOver -> "GAME OVER"; score==0 && level==1 -> "READY • TAP START"; else -> "PAUSED" }
            text(c,message,w/2,h*.09f,18f,0xFF35DFFF.toInt(),true)
        }
        if (running) {
            frame++
            when(mode) {
                2,3,7,13,5,6,8,14,9,10,11,12,26,27 -> {
                    spawnHazard()
                    val next=mutableListOf<Pair<Float,Float>>()
                    hazards.forEach { (x,y) ->
                        val speed=(.0035f+level*.001f)*(if(mode==10||mode==26)1.4f else 1f)
                        val ny=y+speed
                        val collision = abs(x-playerX)<.12f && ny >= .68f && ny <= .82f && frame>=jumpUntil
                        if(collision && mode in listOf(2,3,5,6,7,8,11,12,13,14,27)) damage()
                        if(ny>.88f) {
                            if(mode==10||mode==26) damage()
                        } else next.add(x to ny)
                    }
                    hazards.clear(); hazards.addAll(next)
                    if(mode==21) { fishTimer++; if(fishTimer>65){fishBite=true;fishTimer=0} }
                    if(mode==25 && pinballLaunched) { ballY=(ballY-.006f).coerceAtLeast(.24f); if(ballY<=.24f){ballY=.72f;pinballLaunched=false;award()} }
                }
            }
            if(frame%95==0 && mode in listOf(2,3,7,11,12,13,14)) nextTarget()
            postInvalidateDelayed(32)
        }
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val w=width.toFloat(); val h=height.toFloat()
        when(e.action) {
            MotionEvent.ACTION_DOWN -> { startX=e.x; startY=e.y; lastX=e.x; lastY=e.y; dragging=true; return true }
            MotionEvent.ACTION_MOVE -> {
                if(!running)return true
                lastX=e.x; lastY=e.y
                when(mode) {
                    2,3,4,7,11,12,13,16,20,27 -> { playerX=(e.x/w).coerceIn(.10f,.90f); playerY=(e.y/h).coerceIn(.18f,.84f) }
                }
                invalidate(); return true
            }
            MotionEvent.ACTION_UP -> {
                if(!running)return true
                val dx=e.x-startX; val dy=e.y-startY
                val hit=abs(e.x-w*targetX)<w*.20f && abs(e.y-h*targetY)<h*.19f
                val success=when(mode) {
                    2,3,7,11,12 -> { playerX=(e.x/w).coerceIn(.1f,.9f); hit }
                    4 -> { playerX=(e.x/w).coerceIn(.1f,.9f); playerY=(e.y/h).coerceIn(.1f,.9f); abs(playerX-targetX)<.12f && abs(playerY-targetY)<.12f }
                    5,8,14 -> { if(dy < -dp(28)){jumpUntil=frame+24; true}else false }
                    6 -> { if(e.y>h*.62f){jumpUntil=frame+20;true}else false }
                    9,10,27 -> hit
                    13 -> { lane=if(e.x<w/3)0 else if(e.x>w*2/3)2 else 1; playerX=(lane+0.5f)/3f; hit }
                    15,18,19,20 -> dy < -dp(30) && hit
                    16 -> { playerX=(e.x/w).coerceIn(.1f,.9f); playerY=(e.y/h).coerceIn(.1f,.9f); hit }
                    17 -> { hypot(dx,dy)>dp(30) && hypot(e.x-w*targetX,e.y-h*targetY)<w*.18f }
                    21 -> fishBite && abs(e.x-w*targetX)<w*.24f
                    24 -> ((e.x/w*4).toInt().coerceIn(0,3)==targetColor)
                    25 -> { if(e.y>h*.68f){if(!pinballLaunched){pinballLaunched=true;ballY=.72f};ballX=(e.x/w).coerceIn(.2f,.8f);true}else false }
                    26 -> { towerCount++; towerCount%2==0 }
                    else -> hit
                }
                if(success) { if(mode!=25) award() } else if(mode!=26 && mode!=25) damage()
                if(mode==26 && towerCount%2==0) { if(hazards.isNotEmpty()) hazards.removeAt(0) }
                dragging=false; invalidate(); return true
            }
            MotionEvent.ACTION_CANCEL -> { dragging=false; return true }
        }
        return true
    }
    override fun onDetachedFromWindow() { running=false; tone.release(); super.onDetachedFromWindow() }
}
