package com.sas.arcadia

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.*
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        setContentView(ArcadiaView())
    }

    inner class ArcadiaView : View(this@MainActivity) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private var carX = 0f
        private var carY = 0f
        private var angle = -Math.PI.toFloat()/2f
        private var speed = 0f
        private var started = false
        private var missionDone = false
        private var cash = 0
        private var last = System.nanoTime()
        private var steer = 0f
        private var throttle = 0f
        private var brake = false
        private val buildings = mutableListOf<RectF>()
        private var worldW = 2400f
        private var worldH = 1800f

        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            val dt = ((System.nanoTime()-last)/1e9).toFloat().coerceIn(0f,0.04f); last=System.nanoTime()
            val w=width.toFloat(); val h=height.toFloat()
            if (carX==0f) { carX=worldW/2; carY=worldH/2; makeCity() }
            if (started) {
                speed += throttle*dt*230f
                if (brake) speed *= (1f-5f*dt) else speed *= (1f-0.8f*dt)
                speed=speed.coerceIn(-90f,260f)
                angle += steer*dt*(if(speed<0) -1.9f else 1.9f)*(0.35f+abs(speed)/150f)
                carX=(carX+cos(angle)*speed*dt).coerceIn(40f,worldW-40f)
                carY=(carY+sin(angle)*speed*dt).coerceIn(40f,worldH-40f)
                val dx=carX-worldW*0.72f; val dy=carY-worldH*0.25f
                if (!missionDone && hypot(dx,dy)<90f) { missionDone=true; cash+=500 }
            }
            c.drawColor(Color.rgb(22,31,34))
            val scale=min(w/950f,h/520f)
            c.save(); c.translate(w/2-carX*scale,h/2-carY*scale); c.scale(scale,scale)
            p.color=Color.rgb(47,55,58); p.style=Paint.Style.FILL
            for (x in 0..worldW.toInt() step 300) c.drawRect(x-48f,0f,x+48f,worldH,p)
            for (y in 0..worldH.toInt() step 300) c.drawRect(0f,y-48f,worldW,y+48f,p)
            p.color=Color.rgb(210,183,104); p.strokeWidth=3f; p.style=Paint.Style.STROKE
            for (x in 0..worldW.toInt() step 300) c.drawLine(x.toFloat(),0f,x.toFloat(),worldH,p)
            for (y in 0..worldH.toInt() step 300) c.drawLine(0f,y.toFloat(),worldW,y.toFloat(),p)
            p.style=Paint.Style.FILL
            for ((i,b) in buildings.withIndex()) {
                p.color=if(i%3==0) Color.rgb(72,83,88) else if(i%3==1) Color.rgb(88,91,86) else Color.rgb(62,75,83)
                c.drawRoundRect(b,12f,12f,p)
                p.color=Color.rgb(137,157,158)
                for (wx in b.left.toInt()+18 until b.right.toInt()-10 step 34) for (wy in b.top.toInt()+18 until b.bottom.toInt()-10 step 34) c.drawRect(wx.toFloat(),wy.toFloat(),wx+9f,wy+12f,p)
            }
            p.color=Color.rgb(255,196,74); c.drawCircle(worldW*.72f,worldH*.25f,34f,p)
            p.color=Color.BLACK; p.textSize=30f; c.drawText("M",worldW*.72f-10,worldH*.25f+10,p)
            c.save(); c.rotate(Math.toDegrees(angle.toDouble()).toFloat()+90f,carX,carY)
            p.color=Color.rgb(7,12,15); c.drawRoundRect(carX-28,carY-48,carX+28,carY+48,13f,13f,p)
            p.color=Color.rgb(218,166,68); c.drawRoundRect(carX-22,carY-42,carX+22,carY+42,10f,10f,p)
            p.color=Color.rgb(35,55,63); c.drawRoundRect(carX-17,carY-25,carX+17,carY+16,6f,6f,p)
            c.restore(); c.restore()
            p.typeface=Typeface.create("sans-serif-condensed",Typeface.BOLD); p.textSize=22f; p.color=Color.WHITE
            c.drawText("ARCADIA  /  EAST DISTRICT",24f,34f,p)
            p.textSize=17f; p.color=Color.rgb(225,190,112); c.drawText("CASH: " + cash,24f,61f,p)
            p.color=Color.WHITE; c.drawText(if(missionDone) "MISSION COMPLETE  +500" else "MISSION: Reach the gold marker",24f,88f,p)
            c.drawText(abs(speed).toInt().toString()+" KM/H",w-150f,36f,p)
            if(!started) {
                p.color=0xCC10171B.toInt(); c.drawRoundRect(w/2-190,h/2-72,w/2+190,h/2+72,22f,22f,p)
                p.color=Color.rgb(235,190,95); p.textSize=30f; c.drawText("GRAND THEFT: ARCADIA",w/2-158,h/2-18,p)
                p.color=Color.WHITE; p.textSize=18f; c.drawText("TAP START TO DRIVE",w/2-91,h/2+25,p)
                drawButton(c,w/2-85,h/2+44,w/2+85,h/2+94,"START")
            } else {
                drawButton(c,35f,h-112f,145f,h-32f,"LEFT")
                drawButton(c,160f,h-112f,270f,h-32f,"RIGHT")
                drawButton(c,w-155f,h-112f,w-35f,h-32f,"BRAKE")
                drawButton(c,w-290f,h-112f,w-170f,h-32f,"DRIVE")
            }
            postInvalidateOnAnimation()
        }
        private fun makeCity() {
            for (x in 80..worldW.toInt() step 300) for (y in 80..worldH.toInt() step 300) {
                val left=x+65f; val top=y+65f
                buildings.add(RectF(left,top,left+145f,top+145f))
            }
        }
        private fun drawButton(c:Canvas,l:Float,t:Float,r:Float,b:Float,label:String) {
            p.color=0xCC11191E.toInt(); c.drawRoundRect(l,t,r,b,18f,18f,p)
            p.color=Color.rgb(232,184,91); p.style=Paint.Style.STROKE; p.strokeWidth=3f
            c.drawRoundRect(l,t,r,b,18f,18f,p); p.style=Paint.Style.FILL
            p.color=Color.WHITE; p.textSize=18f; p.typeface=Typeface.DEFAULT_BOLD
            c.drawText(label,l+(r-l-p.measureText(label))/2,b-(b-t)/2+7,p)
        }
        override fun onTouchEvent(e:MotionEvent):Boolean {
            val x=e.x; val w=width.toFloat()
            if(e.action==MotionEvent.ACTION_UP) { steer=0f; throttle=0f; brake=false; return true }
            if(e.action==MotionEvent.ACTION_DOWN || e.action==MotionEvent.ACTION_MOVE) {
                if(!started) { if(e.action==MotionEvent.ACTION_DOWN) started=true; invalidate(); return true }
                steer=when { x<150f -> -1f; x<290f -> 1f; else -> 0f }
                throttle=if(x>w-310f && x<w-155f) 1f else 0f
                brake=x>w-155f
                return true
            }
            return true
        }
    }
}
