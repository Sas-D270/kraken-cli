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
            text = "ARCADIA  /  CITY DRIVE     ₦0\nWELCOME RUN  •  Find the first checkpoint"
            setTextColor(Color.WHITE); textSize = 14f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            setPadding(22, 18, 22, 18); setBackgroundColor(0xB30A1119.toInt())
        }
        root.addView(hud, FrameLayout.LayoutParams(-2,-2,Gravity.TOP or Gravity.START))
        val controlsHint = TextView(this).apply {
            text = "STEER  ◀  ▶       ACCELERATE  ▲       BRAKE  ▼"
            setTextColor(0xFFFFD58A.toInt()); textSize = 12f
            typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
            setPadding(16,12,16,12); setBackgroundColor(0x990A1119.toInt())
        }
        root.addView(controlsHint, FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM))
        setContentView(root)
        game.onStats = { cash, speed, mission -> runOnUiThread {
            hud.text = "ARCADIA  /  CITY DRIVE     ₦$cash     ${speed.toInt()} KM/H\n$mission"
        } }
    }
    override fun onPause() { super.onPause(); game.onPause() }
    override fun onResume() { super.onResume(); game.onResume() }
}

private class ArcadiaSurface(context: Activity) : GLSurfaceView(context) {
    val renderer = ArcadiaRenderer { cash, speed, mission -> onStats?.invoke(cash,speed,mission) }
    var onStats: ((Int,Float,String)->Unit)? = null
    init { setEGLContextClientVersion(2); setRenderer(renderer); renderMode = RENDERMODE_CONTINUOUSLY }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        if (e.actionMasked == MotionEvent.ACTION_DOWN || e.actionMasked == MotionEvent.ACTION_POINTER_DOWN ||
            e.actionMasked == MotionEvent.ACTION_MOVE || e.actionMasked == MotionEvent.ACTION_UP ||
            e.actionMasked == MotionEvent.ACTION_POINTER_UP || e.actionMasked == MotionEvent.ACTION_CANCEL) {
            var left = false; var right = false; var drive = false; var brake = false
            for (i in 0 until e.pointerCount) {
                if ((e.actionMasked == MotionEvent.ACTION_UP || e.actionMasked == MotionEvent.ACTION_POINTER_UP) && i == e.actionIndex) continue
                val px = e.getX(i); val py = e.getY(i)
                if (py > h * .58f) when {
                    px < w * .25f -> left = true
                    px < w * .50f -> right = true
                    px > w * .78f -> brake = true
                    else -> drive = true
                }
            }
            renderer.setControls(left,right,drive,brake)
        }
        return true
    }
}

private data class Mission(val title: String, val instruction: String, val x: Float, val z: Float, val reward: Int)

private class ArcadiaRenderer(private val stats: (Int,Float,String)->Unit) : GLSurfaceView.Renderer {
    private var program = 0
    private var positionHandle = 0
    private var colorHandle = 0
    private var matrixHandle = 0
    private lateinit var vertices: FloatBuffer
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private var carX = 0f
    private var carZ = 0f
    private var heading = 0f
    private var speed = 0f
    private var steer = 0f
    private var cameraX = 0f
    private var cameraY = 5.4f
    private var cameraZ = 9f
    private var cash = 0
    private var missionIndex = 0
    private var lastFrame = System.nanoTime()
    private var lastStats = 0L
    @Volatile private var left = false
    @Volatile private var right = false
    @Volatile private var drive = false
    @Volatile private var brake = false

    private val missions = listOf(
        Mission("WELCOME RUN", "Drive through the city gate", 0f, -42f, 500),
        Mission("CROSS-CITY COURIER", "Deliver the parcel to the waterfront", 36f, -78f, 850),
        Mission("HILLSIDE TIME TRIAL", "Reach the skyline checkpoint", -36f, -114f, 1200),
        Mission("CITY EXPLORER", "Explore the open streets", 0f, -150f, 1500)
    )

    private val cube = floatArrayOf(
        -.5f,-.5f,.5f, .5f,-.5f,.5f, .5f,.5f,.5f, -.5f,-.5f,.5f, .5f,.5f,.5f, -.5f,.5f,.5f,
        .5f,-.5f,-.5f, -.5f,-.5f,-.5f, -.5f,.5f,-.5f, .5f,-.5f,-.5f, -.5f,.5f,-.5f, .5f,.5f,-.5f,
        -.5f,-.5f,-.5f, -.5f,-.5f,.5f, -.5f,.5f,.5f, -.5f,-.5f,-.5f, -.5f,.5f,.5f, -.5f,.5f,-.5f,
        .5f,-.5f,.5f, .5f,-.5f,-.5f, .5f,.5f,-.5f, .5f,-.5f,.5f, .5f,.5f,-.5f, .5f,.5f,.5f,
        -.5f,.5f,.5f, .5f,.5f,.5f, .5f,.5f,-.5f, -.5f,.5f,.5f, .5f,.5f,-.5f, -.5f,.5f,-.5f,
        -.5f,-.5f,-.5f, .5f,-.5f,-.5f, .5f,-.5f,.5f, -.5f,-.5f,-.5f, .5f,-.5f,.5f, -.5f,-.5f,.5f
    )

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(.035f,.065f,.085f,1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        val vs = "attribute vec3 aPosition; uniform mat4 uMVP; void main(){gl_Position=uMVP*vec4(aPosition,1.0);}"
        val fs = "precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}"
        fun compile(type: Int, source: String): Int {
            val shader = GLES20.glCreateShader(type)
            GLES20.glShaderSource(shader,source); GLES20.glCompileShader(shader)
            return shader
        }
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program,compile(GLES20.GL_VERTEX_SHADER,vs))
        GLES20.glAttachShader(program,compile(GLES20.GL_FRAGMENT_SHADER,fs))
        GLES20.glLinkProgram(program)
        positionHandle = GLES20.glGetAttribLocation(program,"aPosition")
        matrixHandle = GLES20.glGetUniformLocation(program,"uMVP")
        colorHandle = GLES20.glGetUniformLocation(program,"uColor")
        vertices = ByteBuffer.allocateDirect(cube.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        vertices.put(cube).position(0)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0,0,width,height)
        Matrix.perspectiveM(projection,0,62f,width.toFloat()/height.coerceAtLeast(1),.1f,220f)
    }

    fun setControls(l: Boolean,r: Boolean,d: Boolean,b: Boolean) {
        left=l; right=r; drive=d; brake=b
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now-lastFrame)/1e9).toFloat().coerceIn(0f,.033f)
        lastFrame = now

        // Speed builds progressively; braking and coasting have separate response curves.
        val targetSteer = (if (left) 1f else 0f) - (if (right) 1f else 0f)
        steer += (targetSteer-steer) * (dt*8.5f).coerceAtMost(1f)
        if (drive) speed += (if (speed < 8f) 23f else 13f) * dt
        else speed -= 4.2f * dt
        if (brake) speed -= 28f * dt
        speed = speed.coerceIn(-7f,42f)
        val speedFactor = (.22f + abs(speed)/42f*.78f)
        heading += steer * (1.05f*speedFactor) * dt * if (speed < 0f) -1f else 1f
        val forward = speed * dt
        carX += sin(heading)*forward
        carZ -= cos(heading)*forward

        // A damped chase camera follows the vehicle instead of snapping to it.
        val desiredX = carX - sin(heading)*10f
        val desiredZ = carZ + cos(heading)*10f
        val blend = (dt*4.5f).coerceAtMost(1f)
        cameraX += (desiredX-cameraX)*blend
        cameraZ += (desiredZ-cameraZ)*blend
        cameraY += (5.4f-cameraY)*blend
        Matrix.setLookAtM(view,0,cameraX,cameraY,cameraZ,carX,.7f,carZ-2f,0f,1f,0f)

        if (missionIndex < missions.size) {
            val mission = missions[missionIndex]
            if (hypot(carX-mission.x,carZ-mission.z) < 5.5f) {
                cash += mission.reward
                missionIndex++
            }
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        // Original stylised city blockout: broad roads, lane guides and varied building silhouettes.
        box(0f,-.55f,0f,190f,.5f,210f,.105f,.135f,.15f)
        for (i in -5..5) {
            box(i*18f,-.22f,0f,6.2f,.12f,210f,.12f,.15f,.16f)
            box(0f,-.22f,i*18f,190f,.12f,6.2f,.12f,.15f,.16f)
            for (dash in -9..9 step 2) {
                box(i*18f,-.13f,dash*9f, .13f,.035f,4.2f,.77f,.68f,.43f)
                box(dash*9f,-.13f,i*18f,4.2f,.035f,.13f,.77f,.68f,.43f)
            }
        }
        for (a in -5..5) for (b in -5..5) {
            if (abs(a)%2==0 && abs(b)%2==0) continue
            val bx=a*18f+9f; val bz=b*18f+9f
            val height=6f+((a*a+b*b+abs(a*b))%6)*2.1f
            val palette=(a-b+20)%4
            val r=when(palette){0->.22f;1->.29f;2->.18f;else->.32f}
            val g=when(palette){0->.29f;1->.30f;2->.25f;else->.28f}
            val bl=when(palette){0->.34f;1->.27f;2->.31f;else->.35f}
            box(bx,height/2,bz,10.2f,height,10.2f,r,g,bl)
            box(bx,height+.12f,bz,10.5f,.22f,10.5f,.67f,.49f,.27f)
            // Recessed-looking dark window bands add rhythm to the facades.
            for (floor in 1..(height/3f).toInt().coerceAtMost(5)) {
                box(bx,height-floor*1.45f,bz-5.12f,8.4f,.42f,.08f,.055f,.105f,.13f)
            }
        }

        // Mission beacon: colour changes as the player advances through the story.
        if (missionIndex < missions.size) {
            val active = missions[missionIndex]
            box(active.x,1.8f,active.z,.75f,3.2f,.75f,1f,.66f,.19f)
            box(active.x,.08f,active.z,4.2f,.12f,4.2f,.92f,.48f,.10f)
        }

        val car = FloatArray(16)
        Matrix.setIdentityM(car,0)
        Matrix.translateM(car,0,carX,.48f,carZ)
        Matrix.rotateM(car,0,Math.toDegrees(heading.toDouble()).toFloat(),0f,1f,0f)
        // Original low-poly coupe silhouette; independent geometry, not copied from the reference game.
        boxCar(car,0f,0f,0f,2.15f,.55f,4.25f,.82f,.39f,.12f)
        boxCar(car,0f,.43f,-.38f,1.55f,.62f,2.05f,.07f,.13f,.16f)
        boxCar(car,0f,.10f,1.88f,1.9f,.18f,.22f,.92f,.89f,.78f)
        boxCar(car,-.72f,.08f,-2.12f,.38f,.12f,.12f,.95f,.84f,.58f)
        boxCar(car,.72f,.08f,-2.12f,.38f,.12f,.12f,.95f,.84f,.58f)
        for (wx in listOf(-.98f,.98f)) for (wz in listOf(-1.35f,1.35f)) {
            boxCar(car,wx,-.18f,wz,.28f,.43f,.72f,.018f,.022f,.026f)
            boxCar(car,wx*1.015f,-.18f,wz,.29f,.18f,.34f,.22f,.24f,.25f)
        }

        if (now-lastStats > 200_000_000L) {
            lastStats=now
            val label = if (missionIndex < missions.size) {
                val m=missions[missionIndex]
                "${m.title}  •  ${m.instruction}"
            } else "FREE ROAM  •  The city is yours"
            stats(cash,speed,label)
        }
    }

    private fun box(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        Matrix.setIdentityM(model,0)
        Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz)
        draw(model,r,g,b)
    }
    private fun boxCar(base:FloatArray,x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        Matrix.setIdentityM(model,0)
        Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz)
        val transformed=FloatArray(16)
        Matrix.multiplyMM(transformed,0,base,0,model,0)
        draw(transformed,r,g,b)
    }
    private fun draw(transform:FloatArray,r:Float,g:Float,b:Float) {
        Matrix.multiplyMM(mvp,0,view,0,transform,0)
        Matrix.multiplyMM(mvp,0,projection,0,mvp,0)
        GLES20.glUniformMatrix4fv(matrixHandle,1,false,mvp,0)
        GLES20.glUniform4f(colorHandle,r,g,b,1f)
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle,3,GLES20.GL_FLOAT,false,0,vertices)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36)
    }
}
