package com.sas.arcadia

import android.app.Activity
import android.os.Bundle
import android.opengl.GLSurfaceView
import android.opengl.GLES20
import android.opengl.Matrix
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.WindowManager
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.*

class MainActivity : Activity() {
    private lateinit var game: ArcadiaSurface
    private lateinit var hud: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        val root = FrameLayout(this)
        game = ArcadiaSurface(this)
        root.addView(game)
        hud = TextView(this).apply {
            text = "ARCADIA  •  EAST DISTRICT     CASH  ₦0\nREACH THE GOLD BEACON"
            setTextColor(Color.WHITE); textSize = 14f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            setPadding(22, 18, 22, 18); setBackgroundColor(0x990B1218.toInt())
        }
        root.addView(hud, FrameLayout.LayoutParams(-2,-2,Gravity.TOP or Gravity.START))
        val hint = TextView(this).apply {
            text = "HOLD LEFT / RIGHT TO STEER     •     HOLD DRIVE TO ACCELERATE     •     BRAKE TO SLOW"
            setTextColor(0xFFE8C27A.toInt()); textSize = 11f; typeface = Typeface.DEFAULT_BOLD
            setPadding(16,10,16,10); setBackgroundColor(0x880B1218.toInt()); gravity=Gravity.CENTER
        }
        root.addView(hint, FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM))
        setContentView(root)
        game.onStats = { cash, speed, done -> runOnUiThread {
            hud.text = "ARCADIA  •  EAST DISTRICT     ₦$cash     ${speed.toInt()} KM/H\n" + if(done) "DELIVERY COMPLETE  •  +₦500" else "MISSION  •  REACH THE GOLD BEACON"
        } }
    }
    override fun onPause() { super.onPause(); game.onPause() }
    override fun onResume() { super.onResume(); game.onResume() }
}

private class ArcadiaSurface(context: Activity) : GLSurfaceView(context) {
    val renderer = ArcadiaRenderer { cash, speed, done -> onStats?.invoke(cash,speed,done) }
    var onStats: ((Int,Float,Boolean)->Unit)? = null
    init { setEGLContextClientVersion(2); setRenderer(renderer); renderMode=RENDERMODE_CONTINUOUSLY }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val w=width.toFloat().coerceAtLeast(1f); val h=height.toFloat().coerceAtLeast(1f)
        if(e.actionMasked==MotionEvent.ACTION_DOWN || e.actionMasked==MotionEvent.ACTION_POINTER_DOWN || e.actionMasked==MotionEvent.ACTION_MOVE || e.actionMasked==MotionEvent.ACTION_UP || e.actionMasked==MotionEvent.ACTION_POINTER_UP || e.actionMasked==MotionEvent.ACTION_CANCEL) {
            var l=false; var r=false; var d=false; var b=false
            for(i in 0 until e.pointerCount) {
                if((e.actionMasked==MotionEvent.ACTION_UP || e.actionMasked==MotionEvent.ACTION_POINTER_UP) && i==e.actionIndex) continue
                val x=e.getX(i); val y=e.getY(i)
                if(y>h*.58f) when { x<w*.25f -> l=true; x<w*.48f -> r=true; x>w*.78f -> b=true; else -> d=true }
            }
            renderer.setControls(l,r,d,b); return true
        }
        return true
    }
}

private class ArcadiaRenderer(private val stats:(Int,Float,Boolean)->Unit) : GLSurfaceView.Renderer {
    private var program=0; private var ph=0; private var ch=0; private var mh=0
    private lateinit var verts:FloatBuffer
    private val proj=FloatArray(16); private val view=FloatArray(16); private val model=FloatArray(16); private val mvp=FloatArray(16)
    private var x=0f; private var z=0f; private var yaw=0f; private var speed=0f; private var cash=0; private var done=false
    @Volatile private var left=false; @Volatile private var right=false; @Volatile private var drive=false; @Volatile private var brake=false
    private var last=System.nanoTime(); private var statTime=0L
    private val cube=floatArrayOf(
        -0.5f,-0.5f,0.5f, .5f,-.5f,.5f, .5f,.5f,.5f, -.5f,-.5f,.5f, .5f,.5f,.5f, -.5f,.5f,.5f,
        .5f,-.5f,-.5f, -.5f,-.5f,-.5f, -.5f,.5f,-.5f, .5f,-.5f,-.5f, -.5f,.5f,-.5f, .5f,.5f,-.5f,
        -.5f,-.5f,-.5f, -.5f,-.5f,.5f, -.5f,.5f,.5f, -.5f,-.5f,-.5f, -.5f,.5f,.5f, -.5f,.5f,-.5f,
        .5f,-.5f,.5f, .5f,-.5f,-.5f, .5f,.5f,-.5f, .5f,-.5f,.5f, .5f,.5f,-.5f, .5f,.5f,.5f,
        -.5f,.5f,.5f, .5f,.5f,.5f, .5f,.5f,-.5f, -.5f,.5f,.5f, .5f,.5f,-.5f, -.5f,.5f,-.5f,
        -.5f,-.5f,-.5f, .5f,-.5f,-.5f, .5f,-.5f,.5f, -.5f,-.5f,-.5f, .5f,-.5f,.5f, -.5f,-.5f,.5f)
    override fun onSurfaceCreated(gl:GL10?,config:EGLConfig?) {
        GLES20.glClearColor(.035f,.065f,.085f,1f); GLES20.glEnable(GLES20.GL_DEPTH_TEST); GLES20.glEnable(GLES20.GL_CULL_FACE)
        val vs="attribute vec3 aPosition; uniform mat4 uMVP; void main(){gl_Position=uMVP*vec4(aPosition,1.0);}"
        val fs="precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}"
        fun shader(t:Int,s:String):Int { val q=GLES20.glCreateShader(t); GLES20.glShaderSource(q,s); GLES20.glCompileShader(q); return q }
        program=GLES20.glCreateProgram(); GLES20.glAttachShader(program,shader(GLES20.GL_VERTEX_SHADER,vs)); GLES20.glAttachShader(program,shader(GLES20.GL_FRAGMENT_SHADER,fs)); GLES20.glLinkProgram(program)
        ph=GLES20.glGetAttribLocation(program,"aPosition"); mh=GLES20.glGetUniformLocation(program,"uMVP"); ch=GLES20.glGetUniformLocation(program,"uColor")
        verts=ByteBuffer.allocateDirect(cube.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer(); verts.put(cube).position(0)
    }
    override fun onSurfaceChanged(gl:GL10?,w:Int,h:Int) { GLES20.glViewport(0,0,w,h); Matrix.perspectiveM(proj,0,58f,w.toFloat()/h.coerceAtLeast(1),.1f,180f) }
    fun setControls(l:Boolean,r:Boolean,d:Boolean,b:Boolean) { left=l; right=r; drive=d; brake=b }
    override fun onDrawFrame(gl:GL10?) {
        val now=System.nanoTime(); val dt=((now-last)/1e9).toFloat().coerceIn(0f,.04f); last=now
        if(drive) speed+=16f*dt
        if(brake) speed-=25f*dt else speed*=1f-.55f*dt
        speed=speed.coerceIn(0f,24f)
        yaw+=((if(left) 1f else 0f)-(if(right) 1f else 0f))*dt*(.65f+speed*.07f)
        x+=sin(yaw)*speed*dt; z-=cos(yaw)*speed*dt
        if(!done && hypot(x,z+42f)<5f) { done=true; cash+=500 }
        Matrix.setLookAtM(view,0,x-sin(yaw)*9f,5.2f,z+cos(yaw)*9f,x,.7f,z-1.5f,0f,1f,0f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT); GLES20.glUseProgram(program)
        box(0f,-.55f,0f,150f,.5f,150f,.12f,.17f,.16f)
        for(i in -5..5) {
            box(i*18f,-.22f,0f,5.5f,.12f,150f,.13f,.15f,.16f)
            box(0f,-.21f,i*18f,150f,.12f,5.5f,.13f,.15f,.16f)
            box(i*18f,-.12f,0f,.13f,.04f,150f,.68f,.54f,.29f)
            box(0f,-.12f,i*18f,150f,.04f,.13f,.68f,.54f,.29f)
        }
        for(a in -4..4) for(b in -4..4) {
            if(abs(a)%2==0 && abs(b)%2==0) continue
            val bx=a*18f+9f; val bz=b*18f+9f; val ht=5f+((a*a+b*b+abs(a*b))%5)*1.8f
            val c=when((a-b+12)%3) { 0->floatArrayOf(.23f,.30f,.34f); 1->floatArrayOf(.29f,.31f,.29f); else->floatArrayOf(.20f,.26f,.30f) }
            box(bx,ht/2,bz,10f,ht,10f,c[0],c[1],c[2]); box(bx,ht+.08f,bz,10.2f,.16f,10.2f,.68f,.48f,.23f)
            box(bx+2f,ht+.7f,bz-1f,2f,1.2f,2f,.13f,.18f,.21f)
        }
        if(!done) { box(0f,1.6f,-42f,.8f,2.8f,.8f,1f,.68f,.2f); box(0f,.08f,-42f,3.8f,.12f,3.8f,.85f,.53f,.12f) }
        val car=FloatArray(16); Matrix.setIdentityM(car,0); Matrix.translateM(car,0,x,.55f,z); Matrix.rotateM(car,0,Math.toDegrees(yaw.toDouble()).toFloat(),0f,1f,0f)
        boxCar(car,0f,0f,0f,2.1f,.65f,4.1f,.84f,.53f,.15f)
        boxCar(car,0f,.53f,-.35f,1.55f,.62f,1.9f,.08f,.15f,.19f)
        for(wx in listOf(-.9f,.9f)) for(wz in listOf(-1.2f,1.2f)) boxCar(car,wx,-.18f,wz,.25f,.45f,.65f,.025f,.03f,.035f)
        if(now-statTime>250_000_000L) { statTime=now; stats(cash,speed,done) }
    }
    private fun box(px:Float,py:Float,pz:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,px,py,pz); Matrix.scaleM(model,0,sx,sy,sz); draw(model,r,g,b)
    }
    private fun boxCar(base:FloatArray,px:Float,py:Float,pz:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,px,py,pz); Matrix.scaleM(model,0,sx,sy,sz)
        val t=FloatArray(16); Matrix.multiplyMM(t,0,base,0,model,0); draw(t,r,g,b)
    }
    private fun draw(m:FloatArray,r:Float,g:Float,b:Float) {
        Matrix.multiplyMM(mvp,0,view,0,m,0); Matrix.multiplyMM(mvp,0,proj,0,mvp,0)
        GLES20.glUniformMatrix4fv(mh,1,false,mvp,0); GLES20.glUniform4f(ch,r,g,b,1f)
        GLES20.glEnableVertexAttribArray(ph); GLES20.glVertexAttribPointer(ph,3,GLES20.GL_FLOAT,false,0,verts)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36)
    }
}
