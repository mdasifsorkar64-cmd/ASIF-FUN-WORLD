package com.asif.funworld

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View

class SudokuGameView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var tone = ToneGenerator(AudioManager.STREAM_MUSIC, 72)
    private var soundOn = true
    fun toggleSound() { soundOn = !soundOn; if (soundOn) tone.startTone(ToneGenerator.TONE_PROP_BEEP, 90) }
    fun setSoundVolume(value: Int) { tone.release(); tone = ToneGenerator(AudioManager.STREAM_MUSIC, value.coerceIn(0, 100)) }
    private val puzzle = arrayOf(
        intArrayOf(5,3,0,0,7,0,0,0,0),
        intArrayOf(6,0,0,1,9,5,0,0,0),
        intArrayOf(0,9,8,0,0,0,0,6,0),
        intArrayOf(8,0,0,0,6,0,0,0,3),
        intArrayOf(4,0,0,8,0,3,0,0,1),
        intArrayOf(7,0,0,0,2,0,0,0,6),
        intArrayOf(0,6,0,0,0,0,2,8,0),
        intArrayOf(0,0,0,4,1,9,0,0,5),
        intArrayOf(0,0,0,0,8,0,0,7,9)
    )
    private val solution = arrayOf(
        intArrayOf(5,3,4,6,7,8,9,1,2),
        intArrayOf(6,7,2,1,9,5,3,4,8),
        intArrayOf(1,9,8,3,4,2,5,6,7),
        intArrayOf(8,5,9,7,6,1,4,2,3),
        intArrayOf(4,2,6,8,5,3,7,9,1),
        intArrayOf(7,1,3,9,2,4,8,5,6),
        intArrayOf(9,6,1,5,3,7,2,8,4),
        intArrayOf(2,8,7,4,1,9,6,3,5),
        intArrayOf(3,4,5,2,8,6,1,7,9)
    )
    private var selectedRow = -1
    private var selectedCol = -1
    private var mistakes = 0
    private var level = 1
    private var complete = false
    private var failed = false
    private val fixed = Array(9) { r -> BooleanArray(9) { c -> puzzle[r][c] != 0 } }
    private fun dp(v: Float) = v * resources.displayMetrics.density
    private fun dp(v: Int) = v.toFloat() * resources.displayMetrics.density
    private fun text(c: Canvas, value: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = false) {
        paint.color = color; paint.textSize = dp(size); paint.textAlign = Paint.Align.CENTER
        paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        c.drawText(value, x, y, paint)
    }
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        c.drawColor(0xFF091326.toInt())
        val side = minOf(w - dp(20), h - dp(150))
        val left = (w - side) / 2f
        val top = dp(22)
        val cell = side / 9f
        if (selectedRow >= 0) {
            paint.color = 0x4435DFFF
            c.drawRect(left + selectedCol * cell, top + selectedRow * cell, left + (selectedCol + 1) * cell, top + (selectedRow + 1) * cell, paint)
            for (i in 0..8) {
                c.drawRect(left + i * cell, top + selectedRow * cell, left + (i + 1) * cell, top + (selectedRow + 1) * cell, paint)
                c.drawRect(left + selectedCol * cell, top + i * cell, left + (selectedCol + 1) * cell, top + (i + 1) * cell, paint)
            }
        }
        for (r in 0..8) for (col in 0..8) {
            val value = puzzle[r][col]
            if (value != 0) text(c, value.toString(), left + (col + .5f) * cell, top + (r + .69f) * cell, 19f, if (fixed[r][col]) 0xFFF4F7FF.toInt() else 0xFF35DFFF.toInt(), fixed[r][col])
        }
        for (i in 0..9) {
            paint.color = if (i % 3 == 0) 0xFF35DFFF.toInt() else 0xFF536783.toInt()
            paint.strokeWidth = dp(if (i % 3 == 0) 2f else 0.7f)
            c.drawLine(left + i * cell, top, left + i * cell, top + side, paint)
            c.drawLine(left, top + i * cell, left + side, top + i * cell, paint)
        }
        val keyTop = top + side + dp(26)
        val keyW = (w - dp(32)) / 9f
        for (n in 1..9) {
            paint.color = 0xFF1A2A46.toInt()
            c.drawRoundRect(dp(16) + (n - 1) * keyW, keyTop, dp(16) + n * keyW - dp(3), keyTop + dp(46), dp(7), dp(7), paint)
            text(c, n.toString(), dp(16) + (n - .5f) * keyW, keyTop + dp(30), 17f, 0xFF35DFFF.toInt(), true)
        }
        text(c, "LEVEL $level  •  ভুল: $mistakes  •  ফাঁকা: ${puzzle.sumOf { row -> row.count { it == 0 } }}", w / 2f, keyTop + dp(72), 13f, 0xFF9AA8C7.toInt())
        if (complete) text(c, "🎉 LEVEL CLEARED!", w / 2f, keyTop + dp(102), 18f, 0xFF55E6A5.toInt(), true)
        if (failed) text(c, "GAME OVER • RESTART", w / 2f, keyTop + dp(102), 18f, 0xFFFF758B.toInt(), true)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action != MotionEvent.ACTION_UP || complete || failed) return true
        val w = width.toFloat(); val h = height.toFloat()
        val side = minOf(w - dp(20), h - dp(150))
        val left = (w - side) / 2f; val top = dp(22); val cell = side / 9f
        if (e.y >= top && e.y <= top + side && e.x >= left && e.x <= left + side) {
            selectedRow = ((e.y - top) / cell).toInt().coerceIn(0, 8)
            selectedCol = ((e.x - left) / cell).toInt().coerceIn(0, 8)
            invalidate(); return true
        }
        val keyTop = top + side + dp(26)
        if (e.y in keyTop..(keyTop + dp(46)) && selectedRow >= 0) {
            val keyW = (w - dp(32)) / 9f
            val n = (((e.x - dp(16)) / keyW).toInt() + 1).coerceIn(1, 9)
            if (!fixed[selectedRow][selectedCol]) {
                if (solution[selectedRow][selectedCol] == n) {
                    puzzle[selectedRow][selectedCol] = n
                    if (soundOn) tone.startTone(ToneGenerator.TONE_PROP_ACK, 90)
                    complete = puzzle.indices.all { r -> puzzle[r].contentEquals(solution[r]) }
                } else { mistakes++; if (soundOn) tone.startTone(ToneGenerator.TONE_PROP_NACK, 110); if (mistakes >= 3) failed = true }
            }
            invalidate(); return true
        }
        return true
    }
    fun nextLevel() {
        if (!complete) return
        level++
        for (r in 0..8) for (col in 0..8) {
            val old = solution[r][col]
            solution[r][col] = ((old + level - 2) % 9) + 1
            puzzle[r][col] = if (fixed[r][col]) solution[r][col] else 0
        }
        selectedRow = -1; selectedCol = -1; mistakes = 0; complete = false; failed = false; invalidate()
    }
    fun resetGame() {
        for (r in 0..8) for (col in 0..8) puzzle[r][col] = if (fixed[r][col]) solution[r][col] else 0
        selectedRow = -1; selectedCol = -1; mistakes = 0; complete = false; failed = false; invalidate()
    }
    override fun onDetachedFromWindow() { tone.release(); super.onDetachedFromWindow() }
}
