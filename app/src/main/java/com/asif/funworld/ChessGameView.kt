package com.asif.funworld

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View

class ChessGameView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var tone = ToneGenerator(AudioManager.STREAM_MUSIC, 72)
    private var soundOn = true
    fun toggleSound() { soundOn = !soundOn; if (soundOn) tone.startTone(ToneGenerator.TONE_PROP_BEEP, 90) }
    fun setSoundVolume(value: Int) { tone.release(); tone = ToneGenerator(AudioManager.STREAM_MUSIC, value.coerceIn(0, 100)) }
    private val board = IntArray(64)
    private var selected = -1
    private var whiteTurn = true
    private var finished = false
    private var message = "সাদা পক্ষের চাল"
    private var matchLevel = 1
    private var enPassantTarget = -1
    private var whiteKingMoved = false
    private var blackKingMoved = false
    private var whiteLeftRookMoved = false
    private var whiteRightRookMoved = false
    private var blackLeftRookMoved = false
    private var blackRightRookMoved = false
    private fun dp(v: Float) = v * resources.displayMetrics.density
    private fun dp(v: Int) = v.toFloat() * resources.displayMetrics.density
    private fun side(piece: Int) = piece > 0
    private fun inside(r: Int, c: Int) = r in 0..7 && c in 0..7
    private fun at(r: Int, c: Int) = board[r * 8 + c]
    private fun resetPosition() {
        val back = intArrayOf(4,2,3,5,6,3,2,4)
        for (i in 0..7) { board[i] = -back[i]; board[8+i] = -1; board[48+i] = 1; board[56+i] = back[i] }
        for (i in 16..47) board[i] = 0
        selected = -1; whiteTurn = true; finished = false; enPassantTarget = -1; whiteKingMoved = false; blackKingMoved = false; whiteLeftRookMoved = false; whiteRightRookMoved = false; blackLeftRookMoved = false; blackRightRookMoved = false; message = "LEVEL $matchLevel • সাদা পক্ষের চাল"; invalidate()
    }
    init { resetPosition() }
    private fun pseudoMoves(from: Int): List<Int> {
        val piece = board[from]
        if (piece == 0) return emptyList()
        val r = from / 8; val c = from % 8; val sign = if (piece > 0) 1 else -1
        val out = mutableListOf<Int>()
        fun add(rr: Int, cc: Int): Boolean {
            if (!inside(rr, cc)) return false
            val target = at(rr, cc)
            if (target == 0) { out.add(rr*8+cc); return true }
            if (side(target) != side(piece) && kotlin.math.abs(target) != 6) out.add(rr*8+cc)
            return false
        }
        when (kotlin.math.abs(piece)) {
            1 -> {
                val dir = if (sign > 0) -1 else 1
                if (inside(r+dir,c) && at(r+dir,c)==0) {
                    out.add((r+dir)*8+c)
                    val start = if (sign > 0) 6 else 1
                    if (r==start && at(r+2*dir,c)==0) out.add((r+2*dir)*8+c)
                }
                for (dc in intArrayOf(-1,1)) if (inside(r+dir,c+dc) && at(r+dir,c+dc)!=0 && side(at(r+dir,c+dc)) != side(piece) && kotlin.math.abs(at(r+dir,c+dc))!=6) out.add((r+dir)*8+c+dc)
                if (enPassantTarget >= 0 && enPassantTarget / 8 == r + dir && kotlin.math.abs(enPassantTarget % 8 - c) == 1) out.add(enPassantTarget)
            }
            2 -> for ((dr,dc) in listOf(-2 to -1,-2 to 1,-1 to -2,-1 to 2,1 to -2,1 to 2,2 to -1,2 to 1)) add(r+dr,c+dc)
            3,4,5 -> {
                val dirs = mutableListOf<Pair<Int,Int>>()
                if (kotlin.math.abs(piece) in listOf(3,5)) dirs.addAll(listOf(-1 to -1,-1 to 1,1 to -1,1 to 1))
                if (kotlin.math.abs(piece) in listOf(4,5)) dirs.addAll(listOf(-1 to 0,1 to 0,0 to -1,0 to 1))
                for ((dr,dc) in dirs) { var rr=r+dr; var cc=c+dc; while(add(rr,cc)){rr+=dr;cc+=dc} }
            }
            6 -> {
                for (dr in -1..1) for (dc in -1..1) if (dr!=0 || dc!=0) add(r+dr,c+dc)
                if (piece > 0 && from == 60 && !whiteKingMoved && !inCheck(true)) {
                    if (!whiteRightRookMoved && board[63] == 4 && board[61] == 0 && board[62] == 0 && !attacked(61,false) && !attacked(62,false)) out.add(62)
                    if (!whiteLeftRookMoved && board[56] == 4 && board[59] == 0 && board[58] == 0 && board[57] == 0 && !attacked(59,false) && !attacked(58,false)) out.add(58)
                }
                if (piece < 0 && from == 4 && !blackKingMoved && !inCheck(false)) {
                    if (!blackRightRookMoved && board[7] == -4 && board[5] == 0 && board[6] == 0 && !attacked(5,true) && !attacked(6,true)) out.add(6)
                    if (!blackLeftRookMoved && board[0] == -4 && board[3] == 0 && board[2] == 0 && board[1] == 0 && !attacked(3,true) && !attacked(2,true)) out.add(2)
                }
            }
        }
        return out
    }
    private fun attacked(square: Int, byWhite: Boolean): Boolean {
        val tr=square/8; val tc=square%8
        for (i in 0..63) {
            val p=board[i]
            if(p==0 || side(p)!=byWhite) continue
            val r=i/8; val c=i%8; val dr=tr-r; val dc=tc-c
            when(kotlin.math.abs(p)) {
                1 -> if(dr==(if(byWhite)-1 else 1) && kotlin.math.abs(dc)==1) return true
                2 -> if((kotlin.math.abs(dr)==2 && kotlin.math.abs(dc)==1)||(kotlin.math.abs(dr)==1 && kotlin.math.abs(dc)==2)) return true
                6 -> if(kotlin.math.abs(dr)<=1 && kotlin.math.abs(dc)<=1) return true
                3,4,5 -> {
                    val diagonal=kotlin.math.abs(dr)==kotlin.math.abs(dc) && dr!=0
                    val straight=(dr==0) xor (dc==0)
                    val valid=when(kotlin.math.abs(p)){3->diagonal;4->straight;else->diagonal||straight}
                    if(valid){
                        val sr=dr.compareTo(0); val sc=dc.compareTo(0); var rr=r+sr; var cc=c+sc; var clear=true
                        while(rr!=tr || cc!=tc){if(at(rr,cc)!=0){clear=false;break};rr+=sr;cc+=sc}
                        if(clear)return true
                    }
                }
            }
        }
        return false
    }
    private fun inCheck(white: Boolean): Boolean {
        val king=board.indexOf(if(white)6 else -6)
        return king<0 || attacked(king,!white)
    }
    private fun legalMoves(from: Int): List<Int> = pseudoMoves(from).filter { to ->
        val a=board[from]; val b=board[to]
        val epCapture = kotlin.math.abs(a)==1 && to==enPassantTarget && b==0 && from%8!=to%8
        val epSquare = if (a>0) to+8 else to-8
        val epPiece = if (epCapture) board[epSquare] else 0
        board[to]=a; board[from]=0
        if (epCapture) board[epSquare]=0
        var rookFrom=-1; var rookTo=-1; var rookPiece=0
        if (kotlin.math.abs(a)==6 && kotlin.math.abs(to-from)==2) {
            val base=(from/8)*8
            rookFrom=if(to%8==6) base+7 else base
            rookTo=if(to%8==6) base+5 else base+3
            rookPiece=board[rookFrom]; board[rookTo]=rookPiece; board[rookFrom]=0
        }
        val safe=!inCheck(a>0)
        board[from]=a; board[to]=b
        if (epCapture) board[epSquare]=epPiece
        if (rookFrom>=0) { board[rookFrom]=rookPiece; board[rookTo]=0 }
        safe
    }
    private fun hasMove(white: Boolean): Boolean {
        for(i in 0..63) if(board[i]!=0 && side(board[i])==white && legalMoves(i).isNotEmpty()) return true
        return false
    }
    private fun finishMove(from: Int, to: Int) {
        val piece=board[from]
        val captured=board[to]!=0 || (kotlin.math.abs(piece)==1 && to==enPassantTarget && from%8!=to%8)
        if (kotlin.math.abs(piece)==1 && to==enPassantTarget && board[to]==0 && from%8!=to%8) board[if(piece>0) to+8 else to-8]=0
        if (kotlin.math.abs(piece)==1 && kotlin.math.abs(to-from)==16) enPassantTarget=(from+to)/2 else enPassantTarget=-1
        if (piece==6) whiteKingMoved=true
        if (piece==-6) blackKingMoved=true
        if (from==56 && piece==4) whiteLeftRookMoved=true
        if (from==63 && piece==4) whiteRightRookMoved=true
        if (from==0 && piece==-4) blackLeftRookMoved=true
        if (from==7 && piece==-4) blackRightRookMoved=true
        board[to]=piece; board[from]=0
        if (kotlin.math.abs(piece)==6 && kotlin.math.abs(to-from)==2) {
            val base=(from/8)*8
            if(to%8==6){board[base+5]=board[base+7];board[base+7]=0}else{board[base+3]=board[base];board[base]=0}
        }
        if(soundOn) tone.startTone(if(captured) ToneGenerator.TONE_PROP_NACK else ToneGenerator.TONE_PROP_ACK, 100)
        val row=to/8
        if(kotlin.math.abs(piece)==1 && (row==0 || row==7)) board[to]=if(piece>0)5 else -5
        whiteTurn=!whiteTurn; selected=-1
        val check=inCheck(whiteTurn)
        val moves=hasMove(whiteTurn)
        if(!moves){finished=true;message=if(check) "LEVEL $matchLevel • ম্যাট! "+(if(whiteTurn) "কালো" else "সাদা")+" পক্ষ জয়ী" else "LEVEL $matchLevel • ড্র! কোনো বৈধ চাল নেই"}
        else message=(if(whiteTurn) "সাদা" else "কালো")+" পক্ষের চাল"+if(check) " • CHECK!" else ""
        invalidate()
    }
    override fun onDraw(c: Canvas) {
        super.onDraw(c); val w=width.toFloat(); val h=height.toFloat(); if(w<=0||h<=0)return
        c.drawColor(0xFF091326.toInt())
        val size=minOf(w-dp(18),h-dp(95)); val left=(w-size)/2; val top=(h-size)/2; val cell=size/8
        for(r in 0..7) for(col in 0..7){
            paint.color=if((r+col)%2==0)0xFFE5D8BD.toInt() else 0xFF52745F.toInt()
            c.drawRect(left+col*cell,top+r*cell,left+(col+1)*cell,top+(r+1)*cell,paint)
            val index=r*8+col
            if(index==selected){paint.color=0x8835DFFF.toInt();c.drawRect(left+col*cell,top+r*cell,left+(col+1)*cell,top+(r+1)*cell,paint)}
            if(selected>=0 && index in legalMoves(selected)){paint.color=0x8855E6A5.toInt();c.drawCircle(left+(col+.5f)*cell,top+(r+.5f)*cell,cell*.12f,paint)}
            val p=board[index]
            if(p!=0){
                val glyph=if(p>0) when(p){1->"♙";2->"♘";3->"♗";4->"♖";5->"♕";else->"♔"} else when(-p){1->"♟";2->"♞";3->"♝";4->"♜";5->"♛";else->"♚"}
                paint.textSize=cell*.72f;paint.textAlign=Paint.Align.CENTER;paint.typeface=Typeface.DEFAULT_BOLD
                paint.color=if(p>0)0xFF101827.toInt() else 0xFFF9F4E9.toInt()
                c.drawText(glyph,left+(col+.5f)*cell,top+(r+.76f)*cell,paint)
            }
        }
        paint.textAlign=Paint.Align.CENTER;paint.textSize=dp(16f);paint.color=0xFF35DFFF.toInt();paint.typeface=Typeface.DEFAULT_BOLD
        c.drawText(message,w/2,h-dp(18f),paint)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if(e.action!=MotionEvent.ACTION_UP || finished)return true
        val w=width.toFloat();val h=height.toFloat();val size=minOf(w-dp(18f),h-dp(95f));val left=(w-size)/2;val top=(h-size)/2
        if(e.x<left||e.x>=left+size||e.y<top||e.y>=top+size)return true
        val col=((e.x-left)/(size/8)).toInt().coerceIn(0,7);val row=((e.y-top)/(size/8)).toInt().coerceIn(0,7);val to=row*8+col
        if(selected<0){if(board[to]!=0 && side(board[to])==whiteTurn){selected=to;invalidate()}}
        else if(to==selected){selected=-1;invalidate()}
        else if(to in legalMoves(selected)){finishMove(selected,to)}
        else if(board[to]!=0 && side(board[to])==whiteTurn){selected=to;invalidate()}
        return true
    }
    fun resetGame(){ if(finished) matchLevel++; resetPosition() }
    override fun onDetachedFromWindow() { tone.release(); super.onDetachedFromWindow() }
}
