package com.asif.funworld

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
import android.content.Context
import kotlin.random.Random

private const val BG=0xFF070B18.toInt()
private const val CYAN=0xFF35DFFF.toInt()
private const val PURPLE=0xFF9B6BFF.toInt()
private const val WHITE=0xFFF4F7FF.toInt()
private const val MUTED=0xFF9AA8C7.toInt()

class MainActivity:Activity(){
 private val pages=ArrayList<View>(); private val handler=Handler(Looper.getMainLooper())
 private var currentFrame:View?=null
 private var best=0
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);best=getPreferences(0).getInt("best",0);immersive();home()}
 private fun immersive(){
  @Suppress("DEPRECATION")
  window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
  window.statusBarColor=BG;window.navigationBarColor=BG
 }
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun page(title:String,sub:String="ASIF FUN WORLD • OFFLINE"):LinearLayout{
  val content=LinearLayout(this).apply{orientation=1;setPadding(dp(18),dp(20),dp(18),dp(18));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(BG,0xFF0D1530.toInt()))}
  val scroll=ScrollView(this).apply{isFillViewport=true;setBackgroundColor(BG);isVerticalScrollBarEnabled=false;addView(content,ViewGroup.LayoutParams(-1,-1))}
  val frame=FrameLayout(this).apply{setBackgroundColor(BG);addView(scroll,FrameLayout.LayoutParams(-1,-1))}
  currentFrame?.let{pages.add(it)};currentFrame=frame;setContentView(frame)
  label(content,title,25,CYAN,true);label(content,sub,11,MUTED);gap(content,18);return content
 }
 private fun label(p:LinearLayout,s:String,z:Int,c:Int,b:Boolean=false){p.addView(TextView(this).apply{text=s;textSize=z.toFloat();setTextColor(c);if(b)typeface=Typeface.DEFAULT_BOLD;setPadding(0,dp(4),0,dp(5))})}
 private fun gap(p:LinearLayout,h:Int){p.addView(View(this),LinearLayout.LayoutParams(1,dp(h)))}
 private fun panel(p:LinearLayout,t:String,s:String,e:String,go:()->Unit){
  val box=LinearLayout(this).apply{orientation=1;setPadding(dp(16),dp(12),dp(16),dp(12));background=GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,intArrayOf(0xFF182744.toInt(),0xFF15152E.toInt())).apply{cornerRadius=dp(17).toFloat();setStroke(dp(1),0x5535DFFF)};isClickable=true;isFocusable=true;elevation=dp(3).toFloat();setOnClickListener{go()}}
  val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
  row.addView(TextView(this).apply{text=e;textSize=36f;setPadding(0,0,dp(14),0)})
  val col=LinearLayout(this).apply{orientation=1}
  col.addView(TextView(this).apply{text=t;textSize=17f;setTextColor(WHITE);typeface=Typeface.DEFAULT_BOLD})
  col.addView(TextView(this).apply{text=s;textSize=11f;setTextColor(MUTED)})
  row.addView(col,LinearLayout.LayoutParams(0,-2,1f));row.addView(TextView(this).apply{text="›";textSize=30f;setTextColor(CYAN)})
  box.addView(row);p.addView(box,LinearLayout.LayoutParams(-1,dp(88)).apply{bottomMargin=dp(12)});box.setOnTouchListener{v,e->if(e.action==MotionEvent.ACTION_DOWN)v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).start() else if(e.action==MotionEvent.ACTION_UP||e.action==MotionEvent.ACTION_CANCEL)v.animate().scaleX(1f).scaleY(1f).setDuration(110).start();false}
 }
 private fun action(p:LinearLayout,t:String,go:()->Unit){
  p.addView(TextView(this).apply{text=t;textSize=15f;gravity=Gravity.CENTER;setTextColor(WHITE);typeface=Typeface.DEFAULT_BOLD;background=GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,intArrayOf(0xFF245078.toInt(),0xFF593A91.toInt())).apply{cornerRadius=dp(15).toFloat()};isClickable=true;isFocusable=true;setOnClickListener{go()};setPadding(dp(12),dp(14),dp(12),dp(14))},LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(7);bottomMargin=dp(7)})
 }
 private fun volumeControl(p:LinearLayout,apply:(Int)->Unit){
  label(p,"SOUND VOLUME",10,MUTED,true)
  val bar=SeekBar(this).apply{
   max=100;progress=72
   setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
    override fun onProgressChanged(seekBar:SeekBar?,progress:Int,fromUser:Boolean){apply(progress)}
    override fun onStartTrackingTouch(seekBar:SeekBar?){}
    override fun onStopTrackingTouch(seekBar:SeekBar?){}
   })
  }
  p.addView(bar,LinearLayout.LayoutParams(-1,dp(38)))
 }
 private fun back(p:LinearLayout){action(p,"←  BACK • আগের পেজে ফিরুন"){goBack()}}
 private fun goBack(){handler.removeCallbacksAndMessages(null);if(pages.isNotEmpty()){currentFrame=pages.removeAt(pages.lastIndex);setContentView(currentFrame!!)}else home()}
 private fun home(){
  pages.clear();currentFrame=null;val p=page("ASIF FUN WORLD","✦ YOUR OFFLINE ENTERTAINMENT UNIVERSE")
  p.addView(TextView(this).apply{text="তোমার নিজের ছোট্ট\nবিনোদনের জগতে স্বাগতম ✨";textSize=23f;setTextColor(WHITE);typeface=Typeface.DEFAULT_BOLD;setPadding(0,dp(8),0,dp(8))})
  val brand=TextView(this).apply{text="MD ASIF SORKAR";textSize=19f;gravity=Gravity.CENTER;setTextColor(CYAN);typeface=Typeface.DEFAULT_BOLD;setPadding(0,dp(12),0,dp(12));animate().alpha(0.55f).setDuration(850).withEndAction{animate().alpha(1f).setDuration(850).start()}.start()};p.addView(brand,LinearLayout.LayoutParams(-1,-2))
  label(p,"BEST SCORE  $best",14,PURPLE,true);gap(p,12)
  panel(p,"MAGIC TOUCH","আঙুলের ছোঁয়ায় আলোর জাদু","✨"){magic()}
  panel(p,"MYSTERY BOX","প্রতিবার নতুন চমক","🎁"){mystery()}
  panel(p,"MINI UNIVERSE","নিজের গ্রহ ও মহাকাশ সাজাও","🪐"){universe()}
  panel(p,"SOUND PLAYGROUND","মজার সাউন্ড প্যাড","🎵"){sounds()}
  panel(p,"VISUAL SIMULATOR","আলোর রঙে ছবি আঁকো","🌌"){visual()}
  panel(p,"MINI ARCADE","নতুন নতুন ছোট গেম খেলো","🎮"){arcade()}
  gap(p,12);label(p,"NO INTERNET • NO ADS • JUST FUN",11,MUTED,true);label(p,"POWERED BY MD ASIF SORKAR",10,0xFF637391.toInt())
 }
 private fun magic(){val p=page("✨ MAGIC TOUCH","টাচ করো, রঙিন আলোর ঢেউ দেখো");val v=MagicBoard(this);p.addView(v,LinearLayout.LayoutParams(-1,0,1f));action(p,"CLEAR EFFECT"){v.clear()};back(p)}
 private fun mystery(){val p=page("🎁 MYSTERY BOX","একটি বাক্স, প্রতিবার নতুন চমক");val r=TextView(this).apply{text="🎁\n\nকী আছে ভেতরে?";textSize=27f;gravity=Gravity.CENTER;setTextColor(WHITE)};p.addView(r,LinearLayout.LayoutParams(-1,0,1f));action(p,"OPEN THE BOX ✨"){r.text=listOf("🌟 তুমি অসাধারণ!","🚀 নতুন কিছু শুরু করো!","💎 আজকের দিনটা তোমার!","🎉 হাসতে ভুলো না!","🔥 নিজের রেকর্ড ভাঙো!").random()};back(p)}
 private fun universe(){val p=page("🪐 MINI UNIVERSE","তোমার গ্রহের রং বদলাও");val v=View(this);var c=PURPLE
  fun paint(){v.background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(c,0xFF101A44.toInt())).apply{shape=GradientDrawable.OVAL;setStroke(dp(3),CYAN)}}
  paint();p.addView(v,LinearLayout.LayoutParams(dp(230),dp(230)).apply{gravity=Gravity.CENTER;topMargin=dp(55);bottomMargin=dp(35)})
  action(p,"CHANGE PLANET"){c=listOf(CYAN,PURPLE,0xFFFF6DAA.toInt(),0xFFFFC857.toInt(),0xFF55E6A5.toInt()).random();paint()};back(p)
 }
 private fun sounds(){val p=page("🎵 SOUND PLAYGROUND","বিভিন্ন সাউন্ড প্যাডে টাচ করো");val tone=android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC,85)
  val ns=listOf("LOW","SOFT","MID","HIGH","LASER","DING");val ts=listOf(0,1,2,3,4,5)
  ns.forEachIndexed{i,n->action(p,"♪  $n SOUND"){tone.startTone(android.media.ToneGenerator.TONE_DTMF_0+ts[i],220)}};back(p)
 }
 private fun visual(){val p=page("🌌 VISUAL SIMULATOR","আঙুল দিয়ে স্ক্রিনে আঁকো");val v=GlowCanvas(this);p.addView(v,LinearLayout.LayoutParams(-1,0,1f));action(p,"CLEAR CANVAS"){v.clear()};back(p)}
 private fun arcade(){
  val p=page("🎮 MINI ARCADE","২৮টি গেম • নিচে স্ক্রল করে বেছে নাও")
  val games=listOf(
   arrayOf("Honda Bike Racing","🏍️","ইঞ্জিন, ব্রেক, হর্ন ও রেসিং"),
   arrayOf("Private Car Racing","🚗","স্টিয়ারিং, এক্সিলারেটর ও ব্রেক"),
   arrayOf("Offroad Jeep","🚙","অফরোড ড্রাইভিং"),
   arrayOf("Bus Simulator","🚌","বাস চালানো ও হর্ন"),
   arrayOf("Car Parking Master","🅿️","পার্কিং চ্যালেঞ্জ"),
   arrayOf("Bike Stunt","🤸","বাইক স্টান্ট"),
   arrayOf("Monster Truck","🚚","মনস্টার ট্রাক চ্যালেঞ্জ"),
   arrayOf("Drift Racing","🏎️","ড্রিফট ও টাইম ট্রায়াল"),
   arrayOf("Jungle Run","🌴","দৌড় ও বাধা এড়ানো"),
   arrayOf("Space Shooter","🚀","স্পেস শুটিং"),
   arrayOf("Zombie Survival","🧟","সারভাইভাল চ্যালেঞ্জ"),
   arrayOf("Helicopter Pilot","🚁","হেলিকপ্টার কন্ট্রোল"),
   arrayOf("Airplane Pilot","✈️","বিমান চালানো"),
   arrayOf("Train Runner","🚆","ট্রেন রানার"),
   arrayOf("Jump Master","🦘","জাম্প চ্যালেঞ্জ"),
   arrayOf("Football Challenge","⚽","ফুটবল শট"),
   arrayOf("Air Hockey","🏒","এয়ার হকি"),
   arrayOf("Archery","🏹","লক্ষ্যভেদ"),
   arrayOf("Basketball","🏀","বাস্কেট শট"),
   arrayOf("Bowling","🎳","বোলিং"),
   arrayOf("8 Ball Pool","🎱","পুল শট"),
   arrayOf("Fishing Master","🎣","মাছ ধরা"),
   arrayOf("Chess Master","♟️","দাবা"),
   arrayOf("Sudoku","🔢","সংখ্যার ধাঁধা"),
   arrayOf("Color Match","🎨","রঙ মেলানো"),
   arrayOf("Pinball","🕹️","পিনবল"),
   arrayOf("Tower Defense","🏰","টাওয়ার ডিফেন্স"),
   arrayOf("Tank Battle","🛡️","ট্যাংক ব্যাটল")
  )
  games.forEachIndexed{index,g->panel(p,g[0],g[2],g[1]){if(index==0||index==1)raceGame(index==0) else miniGame(g[0],g[1],g[2],index)}}
  back(p)
 }
 private fun raceGame(isBike:Boolean){
  val title=if(isBike)"🏍️ HONDA BIKE RACING" else "🚗 PRIVATE CAR RACING"
  val p=page(title,"ARCADE RACE • STEER • ACCELERATE • BRAKE")
  val race=RacingGameView(this,isBike)
  p.addView(race,LinearLayout.LayoutParams(-1,0,1f).apply{topMargin=dp(8);bottomMargin=dp(8)})
  action(p,"▶  START / RESUME"){race.startRace()}
  action(p,"Ⅱ  PAUSE"){race.pauseRace()}
  action(p,"↻  RESTART"){race.resetRace()}
  action(p,"🔊  SOUND ON / OFF"){race.toggleSound()}
  volumeControl(p){race.setSoundVolume(it)}
  label(p,"কন্ট্রোল: স্ক্রিনের নিচের LEFT / RIGHT দিয়ে স্টিয়ারিং, BRAKE দিয়ে গতি কমাও, GAS দিয়ে গতি বাড়াও। বাধা এড়িয়ে স্কোর বাড়াও।",11,MUTED)
  back(p)
 }
 private fun miniGame(name:String,emoji:String,description:String,index:Int){
  if(index==22){chessGame();return}
   if(index==23){sudokuGame();return}
  val p=page(emoji+" "+name.uppercase(),"ARCADE CHALLENGE • OFFLINE")
  label(p,description,15,WHITE,true)
  val game=ArcadeMiniGameView(this,index,name)
  p.addView(game,LinearLayout.LayoutParams(-1,0,1f).apply{topMargin=dp(8);bottomMargin=dp(8)})
  action(p,"▶  START / RESUME"){game.startGame()}
  action(p,"Ⅱ  PAUSE"){game.pauseGame()}
  action(p,"↻  RESTART"){game.resetGame()}
  action(p,"🔊  SOUND ON / OFF"){game.toggleSound()}
  volumeControl(p){game.setSoundVolume(it)}
  label(p,game.instruction(),11,MUTED)
  back(p)
 }
 private fun chessGame(){
  val p=page("♟️ CHESS MASTER","দুইজনের পালা করে চাল • অফলাইন")
  val game=ChessGameView(this)
  p.addView(game,LinearLayout.LayoutParams(-1,0,1f))
  action(p,"↻  NEW CHESS MATCH"){game.resetGame()}
  action(p,"🔊  SOUND ON / OFF"){game.toggleSound()}
  volumeControl(p){game.setSoundVolume(it)}
  label(p,"নিজের ঘুঁটি টাচ করে সবুজ চিহ্নিত ঘরে চাল দাও। রাজাকে চেক/ম্যাট করলে খেলা শেষ। পন শেষ সারিতে পৌঁছালে কুইন হবে।",11,MUTED)
  back(p)
 }
 private fun sudokuGame(){
  val p=page("🔢 SUDOKU MASTER","৯×৯ নাম্বার পাজল • অফলাইন")
  val game=SudokuGameView(this)
  p.addView(game,LinearLayout.LayoutParams(-1,0,1f))
  action(p,"↻  NEW GAME / RESET"){game.resetGame()}
  action(p,"➡  NEXT LEVEL"){game.nextLevel()}
  action(p,"🔊  SOUND ON / OFF"){game.toggleSound()}
  volumeControl(p){game.setSoundVolume(it)}
  label(p,"ঘর নির্বাচন করে নিচের ১–৯ থেকে সঠিক সংখ্যা বসাও। ভুল সংখ্যা দিলে ভুলের সংখ্যা বাড়বে।",11,MUTED)
  back(p)
 }
 private fun tapRush(){
  val p=page("⚡ TAP RUSH","১০ সেকেন্ডে সর্বোচ্চ স্কোর করো");var score=0;var time=10;var active=false
  val timer=TextView(this).apply{text="10";textSize=52f;gravity=Gravity.CENTER;setTextColor(CYAN)}
  val info=TextView(this).apply{text="সময় বাকি";gravity=Gravity.CENTER;setTextColor(MUTED)}
  p.addView(timer,LinearLayout.LayoutParams(-1,dp(100)));p.addView(info)
  val tap=TextView(this).apply{text="TAP!";textSize=30f;gravity=Gravity.CENTER;setTextColor(WHITE);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xFF087C9C.toInt(),0xFF6338A6.toInt())).apply{cornerRadius=dp(28).toFloat()}}
  p.addView(tap,LinearLayout.LayoutParams(-1,0,1f).apply{topMargin=dp(18);bottomMargin=dp(18)})
  tap.setOnClickListener{if(active){score++;info.text="SCORE $score"}}
  action(p,"START 10 SECOND GAME"){
   if(active)return@action;active=true;time=10;score=0;timer.text="10";info.text="SCORE 0"
   val tick=object:Runnable{override fun run(){if(!active)return;time--;timer.text=time.toString();if(time<=0){active=false;if(score>best){best=score;getPreferences(0).edit().putInt("best",best).apply()};info.text="সময় শেষ! SCORE $score • BEST $best"}else handler.postDelayed(this,1000)}}
   handler.postDelayed(tick,1000)
  };back(p)
 }
 private fun reaction(){
  val p=page("🟢 REACTION TEST","সবুজ হলে দ্রুত টাচ করো");val d=TextView(this).apply{text="READY?";textSize=28f;gravity=Gravity.CENTER;setTextColor(WHITE);background=rounded(0xFF26334F.toInt())}
  p.addView(d,LinearLayout.LayoutParams(-1,0,1f));var start=0L;var waiting=false
  action(p,"START"){waiting=true;start=0;d.text="WAIT...";d.setBackgroundColor(0xFF8A3434.toInt());handler.postDelayed({if(waiting){start=android.os.SystemClock.elapsedRealtime();d.text="TAP NOW!";d.setBackgroundColor(0xFF168B5B.toInt())}},Random.nextLong(1500,4500))}
  d.setOnClickListener{if(start>0){val ms=android.os.SystemClock.elapsedRealtime()-start;d.text="তোমার সময়\n$ms ms";start=0;waiting=false}else if(waiting){waiting=false;d.text="খুব তাড়াতাড়ি! আবার চেষ্টা করো"}};back(p)
 }
 private fun guess(){
  val p=page("🔢 GUESS THE NUMBER","১ থেকে ২০ এর মধ্যে লুকানো সংখ্যা ধরো");val target=Random.nextInt(1,21)
  val f=EditText(this).apply{hint="তোমার অনুমান লিখো";inputType=2;textSize=20f;setTextColor(WHITE);setHintTextColor(MUTED);gravity=Gravity.CENTER}
  val r=TextView(this).apply{text="একটি সংখ্যা লিখে GUESS চাপো";textSize=17f;setTextColor(CYAN);gravity=Gravity.CENTER}
  p.addView(f);p.addView(r,LinearLayout.LayoutParams(-1,dp(100)))
  action(p,"GUESS"){val n=f.text.toString().toIntOrNull();r.text=when{n==null||n !in 1..20->"১ থেকে ২০ এর মধ্যে সংখ্যা দাও";n==target->"🎉 সঠিক! তুমি জিতে গেছো!";n<target->"আরও বড় সংখ্যা চেষ্টা করো ↑";else->"আরও ছোট সংখ্যা চেষ্টা করো ↓"}};back(p)
 }
 private fun memory(){
  val p=page("🧠 MEMORY COLORS","রঙের ক্রম মনে রেখে একই ক্রমে চাপো");val names=listOf("RED","BLUE","PURPLE","GOLD");val seq=List(5){Random.nextInt(4)}
  val status=TextView(this).apply{text="SHOW: "+seq.joinToString("  "){names[it]};textSize=17f;setTextColor(CYAN);gravity=Gravity.CENTER}
  p.addView(status,LinearLayout.LayoutParams(-1,dp(110)));var pos=0
  names.forEachIndexed{i,n->action(p,"●  $n"){if(seq[pos]==i){pos++;status.text=if(pos==seq.size)"🎉 অসাধারণ! সব ঠিক!" else "সঠিক! $pos / "+seq.size}else{pos=0;status.text="ভুল হয়েছে! আবার শুরু করো"}}};back(p)
 }
 private fun rounded(c:Int)=GradientDrawable().apply{setColor(c);cornerRadius=dp(18).toFloat()}
 @Deprecated("Deprecated in Android")
 override fun onBackPressed(){if(pages.isNotEmpty())goBack()else super.onBackPressed()}
 override fun onDestroy(){handler.removeCallbacksAndMessages(null);super.onDestroy()}
}
class MagicBoard(context:Context):View(context){
 private val dots=mutableListOf<Pair<Float,Float>>();private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 fun clear(){dots.clear();invalidate()}
 override fun onDraw(c:Canvas){c.drawColor(0xFF090F20.toInt());dots.forEachIndexed{i,d->paint.color=if(i%2==0)CYAN else PURPLE;paint.setShadowLayer(18f,0f,0f,paint.color);c.drawCircle(d.first,d.second,16f+(i%5)*4f,paint)}}
 override fun onTouchEvent(e:MotionEvent):Boolean{if(e.action==MotionEvent.ACTION_DOWN||e.action==MotionEvent.ACTION_MOVE){dots.add(e.x to e.y);if(dots.size>220)dots.removeAt(0);invalidate()};return true}
}
class GlowCanvas(context:Context):View(context){
 private val points=mutableListOf<Pair<Float,Float>>();private val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=CYAN;strokeWidth=8f;strokeCap=Paint.Cap.ROUND;style=Paint.Style.STROKE}
 fun clear(){points.clear();invalidate()}
 override fun onDraw(c:Canvas){c.drawColor(0xFF090F20.toInt());for(i in 1 until points.size){paint.color=if(i%2==0)CYAN else PURPLE;c.drawLine(points[i-1].first,points[i-1].second,points[i].first,points[i].second,paint)}}
 override fun onTouchEvent(e:MotionEvent):Boolean{if(e.action==MotionEvent.ACTION_DOWN||e.action==MotionEvent.ACTION_MOVE){points.add(e.x to e.y);if(points.size>700)points.removeAt(0);invalidate()};return true}
}

 
class RacingGameView(context:Context,private val bike:Boolean):View(context){
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 private val random=Random
 private var playerX=0f
 private var obstacles=mutableListOf<Pair<Float,Float>>()
 private var score=0
 private var speed=7f
 private var running=false
 private var paused=false
 private var crashed=false\n  private var finished=false\n  private var level=1
 private var soundOn=true
 private var tone=android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC,70)
 private var steer=0
 private var throttle=0
 private var last=System.currentTimeMillis()
 private fun color(c:Int)=paint.apply{color=c;style=Paint.Style.FILL;clearShadowLayer()}
 private fun rect(c:Canvas,l:Float,t:Float,r:Float,b:Float,col:Int,rad:Float=12f){color(col);c.drawRoundRect(l,t,r,b,rad,rad,paint)}
 fun startRace(){if(crashed||finished)resetRace();running=true;paused=false;last=System.currentTimeMillis();invalidate()}
 fun pauseRace(){paused=true;running=false;invalidate()}
 fun resetRace(){score=0;level=1;speed=7f;obstacles.clear();crashed=false;finished=false;paused=false;running=false;playerX=0f;invalidate()}
 fun toggleSound(){soundOn=!soundOn;if(soundOn)tone.startTone(android.media.ToneGenerator.TONE_PROP_BEEP,100);invalidate()}
  fun setSoundVolume(v:Int){tone.release();tone=android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC,v.coerceIn(0,100))}
 override fun onDraw(c:Canvas){
  super.onDraw(c);val w=width.toFloat();val h=height.toFloat();if(w<=0||h<=0)return
  if(playerX==0f)playerX=w*.5f
  c.drawColor(0xFF07101D.toInt())
  rect(c,0f,0f,w*.12f,h,0xFF143B2B.toInt(),0f);rect(c,w*.88f,0f,w,h,0xFF143B2B.toInt(),0f)
  rect(c,w*.12f,0f,w*.88f,h,0xFF252B36.toInt(),0f)
  val roadL=w*.18f;val roadR=w*.82f
  for(i in 0..7){val y=((i* h/7f)+(score*speed*0.7f)% (h/7f));rect(c,w*.495f,y,w*.505f,y+h*.045f,0xFFCAD2DF.toInt(),3f)}
  rect(c,roadL,0f,roadL+dp(4),h,0xFFFFD166.toInt(),0f);rect(c,roadR-dp(4),0f,roadR,h,0xFFFFD166.toInt(),0f)
  if(running&&!paused&&!crashed){
   val now=System.currentTimeMillis();val dt=((now-last).coerceAtMost(50))/16f;last=now
   playerX=(playerX+steer*dp(5)*dt).coerceIn(roadL+dp(35),roadR-dp(35))
   speed=(speed+throttle*.12f).coerceIn(4f,13f)
   val next=mutableListOf<Pair<Float,Float>>()
   for(o in obstacles){val y=o.second+speed*dt*2.3f;if(y>h+dp(40)){score++;if(score>=level*10){if(level>=5){finished=true;running=false}else level++};if(soundOn&&score%5==0)tone.startTone(android.media.ToneGenerator.TONE_PROP_BEEP,45)}else{next.add(o.first to y);if(kotlin.math.abs(o.first-playerX)<dp(if(bike)24 else 31)&&y>h*.70f&&y<h*.90f){crashed=true;running=false;if(soundOn)tone.startTone(android.media.ToneGenerator.TONE_PROP_NACK,350)}}}
   obstacles=next
   if(obstacles.size<4&&random.nextFloat()<.035f){val lanes=listOf(.31f,.5f,.69f);obstacles.add(w*lanes.random() to -dp(35).toFloat())}
  }else{last=System.currentTimeMillis()}
  obstacles.forEach{(x,y)->if(bike){rect(c,x-dp(13),y-dp(20),x+dp(13),y+dp(20),0xFFFF8C42.toInt(),dp(7).toFloat());rect(c,x-dp(5),y-dp(13),x+dp(5),y+dp(13),0xFF202A3A.toInt(),dp(4).toFloat())}else{rect(c,x-dp(20),y-dp(27),x+dp(20),y+dp(27),0xFFDC5265.toInt(),dp(7).toFloat());rect(c,x-dp(13),y-dp(18),x+dp(13),y-dp(4),0xFF8CD7E8.toInt(),dp(4).toFloat())}}
  val py=h*.79f
  if(bike){rect(c,playerX-dp(10),py-dp(30),playerX+dp(10),py+dp(30),0xFF35DFFF.toInt(),dp(9).toFloat());color(0xFF111827.toInt());c.drawCircle(playerX,py-dp(23),dp(8).toFloat(),paint);c.drawCircle(playerX,py+dp(23),dp(8).toFloat(),paint);rect(c,playerX-dp(4),py-dp(9),playerX+dp(4),py+dp(10),0xFF9B6BFF.toInt(),dp(4).toFloat())}
  else{rect(c,playerX-dp(23),py-dp(34),playerX+dp(23),py+dp(34),0xFF35DFFF.toInt(),dp(9).toFloat());rect(c,playerX-dp(15),py-dp(23),playerX+dp(15),py-dp(5),0xFF142A40.toInt(),dp(5).toFloat());rect(c,playerX-dp(16),py+dp(15),playerX+dp(16),py+dp(25),0xFF9B6BFF.toInt(),dp(4).toFloat())}
  color(WHITE);paint.textSize=dp(17).toFloat();paint.typeface=Typeface.DEFAULT_BOLD;c.drawText("SCORE $score",dp(14).toFloat(),dp(28).toFloat(),paint);c.drawText("SPEED "+speed.toInt(),dp(14).toFloat(),dp(51).toFloat(),paint);c.drawText("LEVEL "+level+"/5",dp(14).toFloat(),dp(72).toFloat(),paint)
  val labels=listOf("◀ LEFT","RIGHT ▶","BRAKE","GAS","HORN")
  val centers=listOf(w*.10f,w*.30f,w*.50f,w*.70f,w*.90f)
  labels.forEachIndexed{i,t->rect(c,centers[i]-w*.085f,h-dp(62),centers[i]+w*.085f,h-dp(10),if(i==3)0xFF176C62.toInt() else if(i==4)0xFF79502B.toInt() else 0xFF273B5C.toInt(),dp(12).toFloat());color(WHITE);paint.textSize=dp(10).toFloat();paint.textAlign=Paint.Align.CENTER;c.drawText(t,centers[i],h-dp(30),paint)}
  paint.textAlign=Paint.Align.LEFT
  if(!running||paused||crashed||finished){color(0xCC050A16.toInt());c.drawRect(0f,0f,w,h*.62f,paint);color(CYAN);paint.textAlign=Paint.Align.CENTER;paint.textSize=dp(22).toFloat();paint.typeface=Typeface.DEFAULT_BOLD;c.drawText(if(finished)"YOU WIN! ALL 5 LEVELS" else if(crashed)"CRASH! SCORE $score" else if(paused)"PAUSED" else "READY TO RACE",w/2,h*.30f,paint);paint.textSize=dp(13).toFloat();c.drawText(if(finished||crashed)"RESTART চাপো" else "START চাপো, তারপর কন্ট্রোল ব্যবহার করো",w/2,h*.30f+dp(27),paint);paint.textAlign=Paint.Align.LEFT}
  if(running&&!paused&&!crashed)postInvalidateDelayed(33)
 }
 override fun onTouchEvent(e:MotionEvent):Boolean{
  val w=width.toFloat();val h=height.toFloat()
  when(e.action){
   MotionEvent.ACTION_DOWN,MotionEvent.ACTION_MOVE->{if(e.y>h-dp(75)){val zone=(e.x/w*5).toInt().coerceIn(0,4);steer=if(zone==0)-1 else if(zone==1)1 else 0;throttle=if(zone==3)1 else if(zone==2)-1 else 0;if(e.action==MotionEvent.ACTION_DOWN&&soundOn&&zone==4)tone.startTone(android.media.ToneGenerator.TONE_DTMF_0,260);if(e.action==MotionEvent.ACTION_DOWN&&soundOn&&zone==3)tone.startTone(android.media.ToneGenerator.TONE_PROP_BEEP,80)}else{steer=if(e.x<w/2)-1 else 1};invalidate();return true}
   MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL->{steer=0;throttle=0;return true}
  };return true
 }
}
