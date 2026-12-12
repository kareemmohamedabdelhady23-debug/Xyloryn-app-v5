package com.xyloryn.owner.three_d

import android.content.Context
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.SystemClock
import android.util.Log
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.xyloryn.owner.model.Vehicle3DPart
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun Xyloryn3DVehicleView(
    modifier: Modifier = Modifier,
    isDark: Boolean,
    accentColor: Color,
    headlightsOn: Boolean,
    drlOn: Boolean,
    taillightsOn: Boolean,
    ambientOn: Boolean,
    isAutoRotating: Boolean,
    resetTrigger: Int,
    onArrivalComplete: () -> Unit,
    onPartTapped: (Vehicle3DPart) -> Unit
) {
    val latestOnArrival by rememberUpdatedState(onArrivalComplete)
    val latestOnPartTapped by rememberUpdatedState(onPartTapped)
    val lifecycleOwner = LocalLifecycleOwner.current

    val rendererHolder = remember { arrayOfNulls<XylorynGlbRenderer>(1) }
    val glViewHolder = remember { arrayOfNulls<GLSurfaceView>(1) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glViewHolder[0]?.onResume()
                Lifecycle.Event.ON_PAUSE -> glViewHolder[0]?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            XylorynSurfaceView(
                context = context,
                onCreateRenderer = { view ->
                    val renderer = XylorynGlbRenderer(
                        context = context,
                        onRequestRender = { view.requestRender() },
                        onArrivalDone = { view.post { latestOnArrival() } }
                    )
                    rendererHolder[0] = renderer
                    renderer
                },
                onPartTap = { part -> latestOnPartTapped(part) }
            ).also { glViewHolder[0] = it }
        },
        update = { view ->
            val renderer = rendererHolder[0] ?: return@AndroidView
            renderer.updateState(
                isDark = isDark,
                accentR = accentColor.red,
                accentG = accentColor.green,
                accentB = accentColor.blue,
                headlightsOn = headlightsOn,
                drlOn = drlOn,
                taillightsOn = taillightsOn,
                ambientOn = ambientOn,
                isAutoRotating = isAutoRotating,
                resetTrigger = resetTrigger
            )
            view.requestRender()
        }
    )
}

private class XylorynSurfaceView(
    context: Context,
    onCreateRenderer: (GLSurfaceView) -> XylorynGlbRenderer,
    private val onPartTap: (Vehicle3DPart) -> Unit
) : GLSurfaceView(context) {

    private val renderer: XylorynGlbRenderer
    private var prevX = 0f
    private var prevY = 0f
    private var downX = 0f
    private var downY = 0f
    private var downTime = 0L
    private var prevPinchDist = 0f
    private var isPinching = false

    init {
        setEGLContextClientVersion(3)
        setEGLConfigChooser(8, 8, 8, 8, 24, 0)
        renderer = onCreateRenderer(this)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY // Switches to WHEN_DIRTY automatically after arrival
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                prevX = event.x
                prevY = event.y
                downX = event.x
                downY = event.y
                downTime = SystemClock.uptimeMillis()
                isPinching = false
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount == 2) {
                    isPinching = true
                    prevPinchDist = spacing(event)
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (isPinching && event.pointerCount >= 2) {
                    val dist = spacing(event)
                    val delta = dist - prevPinchDist
                    prevPinchDist = dist
                    renderer.zoomBy(-delta * 0.012f)
                    requestRender()
                } else if (!isPinching && event.pointerCount == 1) {
                    val dx = event.x - prevX
                    val dy = event.y - prevY
                    prevX = event.x
                    prevY = event.y
                    renderer.orbitBy(-dx * 0.35f, dy * 0.25f)
                    requestRender()
                }
            }
            MotionEvent.ACTION_UP -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                val dt = SystemClock.uptimeMillis() - downTime
                val moveDist = hypot(event.x - downX, event.y - downY)
                if (dt < 260 && moveDist < 18f && !isPinching) {
                    val part = renderer.hitTest(event.x, event.y)
                    onPartTap(part)
                }
                isPinching = false
            }
            MotionEvent.ACTION_POINTER_UP -> {
                isPinching = false
            }
        }
        return true
    }

    private fun spacing(event: MotionEvent): Float {
        val x = event.getX(0) - event.getX(1)
        val y = event.getY(0) - event.getY(1)
        return sqrt(x * x + y * y)
    }

    private fun hypot(x: Float, y: Float): Float = sqrt(x * x + y * y)
}

private class XylorynGlbRenderer(
    private val context: Context,
    private val onRequestRender: () -> Unit,
    private val onArrivalDone: () -> Unit
) : GLSurfaceView.Renderer {

    private var model: GlbModel? = null
    private var programId = 0
    private var shadowProgramId = 0

    private val modelMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val projMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val viewProjMatrix = FloatArray(16)

    @Volatile private var viewportWidth = 1
    @Volatile private var viewportHeight = 1

    // Camera state (stationary after arrival!)
    @Volatile private var yawDeg = 35f
    @Volatile private var pitchDeg = 13f
    @Volatile private var distance = 5.45f

    // Arrival animation state
    private var arrivalStartMs = 0L
    private val arrivalDurationMs = 1900L
    private var arrivalFinished = false

    // Visual state
    @Volatile private var isDark = false
    @Volatile private var accentR = 0.85f
    @Volatile private var accentG = 0.12f
    @Volatile private var accentB = 0.16f
    @Volatile private var headlightsOn = true
    @Volatile private var drlOn = true
    @Volatile private var taillightsOn = true
    @Volatile private var ambientOn = true
    @Volatile private var isAutoRotating = false
    private var lastResetTrigger = 0

    private lateinit var shadowVerts: FloatBuffer

    fun updateState(
        isDark: Boolean,
        accentR: Float,
        accentG: Float,
        accentB: Float,
        headlightsOn: Boolean,
        drlOn: Boolean,
        taillightsOn: Boolean,
        ambientOn: Boolean,
        isAutoRotating: Boolean,
        resetTrigger: Int
    ) {
        this.isDark = isDark
        this.accentR = accentR
        this.accentG = accentG
        this.accentB = accentB
        this.headlightsOn = headlightsOn
        this.drlOn = drlOn
        this.taillightsOn = taillightsOn
        this.ambientOn = ambientOn
        this.isAutoRotating = isAutoRotating
        if (resetTrigger != lastResetTrigger) {
            lastResetTrigger = resetTrigger
            yawDeg = 35f
            pitchDeg = 13f
            distance = 5.45f
        }
    }

    fun orbitBy(dYaw: Float, dPitch: Float) {
        yawDeg += dYaw
        pitchDeg = max(4f, min(52f, pitchDeg + dPitch))
    }

    fun zoomBy(dDist: Float) {
        distance = max(3.6f, min(8.8f, distance + dDist))
    }

    fun hitTest(screenX: Float, screenY: Float): Vehicle3DPart {
        val loaded = model ?: return Vehicle3DPart.NONE
        val vp = FloatArray(16)
        System.arraycopy(viewProjMatrix, 0, vp, 0, 16)
        val w = viewportWidth.toFloat()
        val h = viewportHeight.toFloat()

        var bestName: String? = null
        var bestDist = Float.MAX_VALUE

        for (part in loaded.parts) {
            val cx = (part.minBounds[0] + part.maxBounds[0]) * 0.5f
            val cy = (part.minBounds[1] + part.maxBounds[1]) * 0.5f
            val cz = (part.minBounds[2] + part.maxBounds[2]) * 0.5f

            val worldPt = floatArrayOf(cx, cy, cz, 1f)
            val clipPt = FloatArray(4)
            Matrix.multiplyMV(clipPt, 0, vp, 0, worldPt, 0)
            if (clipPt[3] <= 0.001f) continue

            val ndcX = clipPt[0] / clipPt[3]
            val ndcY = clipPt[1] / clipPt[3]
            val sx = (ndcX * 0.5f + 0.5f) * w
            val sy = (1f - (ndcY * 0.5f + 0.5f)) * h

            val d = sqrt((sx - screenX) * (sx - screenX) + (sy - screenY) * (sy - screenY))
            val weight = when {
                part.name.contains("Headlights", true) ||
                    part.name.contains("Wheels", true) ||
                    part.name.contains("Brakes", true) ||
                    part.name.contains("Taillights", true) ||
                    part.name.contains("Rear", true) -> 0.78f
                part.name.contains("Body_Main", true) -> 1.35f
                else -> 1.0f
            }
            if (d * weight < bestDist && d < w * 0.22f) {
                bestDist = d * weight
                bestName = part.name
            }
        }

        return when {
            bestName == null -> Vehicle3DPart.NONE
            bestName.contains("Headlights", true) -> Vehicle3DPart.HEADLIGHTS
            bestName.contains("Wheels", true) || bestName.contains("Brakes", true) -> Vehicle3DPart.WHEELS
            bestName.contains("Taillights", true) || bestName.contains("Rear", true) || bestName.contains("Exhaust", true) -> Vehicle3DPart.REAR
            bestName.contains("Glass", true) -> Vehicle3DPart.ENGINE
            else -> Vehicle3DPart.DOORS
        }
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

        model = GlbParser.loadFromAssets(context, "models/xyloryn_super_edition_sp_exterior.glb")
        programId = createProgram(CAR_VERTEX_SHADER, CAR_FRAGMENT_SHADER)
        shadowProgramId = createProgram(SHADOW_VERTEX_SHADER, SHADOW_FRAGMENT_SHADER)

        val quad = floatArrayOf(
            -1.9f, -0.004f, -3.1f,
             1.9f, -0.004f, -3.1f,
            -1.9f, -0.004f,  3.1f,
             1.9f, -0.004f,  3.1f
        )
        shadowVerts = ByteBuffer.allocateDirect(quad.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(quad); position(0) }

        arrivalStartMs = SystemClock.uptimeMillis()
        arrivalFinished = false
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = max(1, width)
        viewportHeight = max(1, height)
        GLES30.glViewport(0, 0, viewportWidth, viewportHeight)
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 38f, aspect, 0.2f, 40f)
    }

    override fun onDrawFrame(gl: GL10?) {
        if (isDark) {
            GLES30.glClearColor(0.03f, 0.035f, 0.05f, 1.0f)
        } else {
            GLES30.glClearColor(0.95f, 0.96f, 0.98f, 1.0f)
        }
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        val elapsed = SystemClock.uptimeMillis() - arrivalStartMs
        val rawT = min(1f, elapsed.toFloat() / arrivalDurationMs.toFloat())
        // Smooth Cubic-Out arrival: starts farther away, smoothly slows down, parks stationary
        val inv = 1f - rawT
        val easeOut = 1f - inv * inv * inv
        val arrivalZOffset = -5.8f * (1f - easeOut)

        if (rawT >= 1f && !arrivalFinished) {
            arrivalFinished = true
            onArrivalDone()
        }

        val yawRad = Math.toRadians(yawDeg.toDouble())
        val pitchRad = Math.toRadians(pitchDeg.toDouble())
        val camX = (distance * cos(pitchRad) * sin(yawRad)).toFloat()
        val camY = (distance * sin(pitchRad) + 0.55f).toFloat()
        val camZ = (distance * cos(pitchRad) * cos(yawRad)).toFloat()

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, 0f, 0.52f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(viewProjMatrix, 0, projMatrix, 0, viewMatrix, 0)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 0f, arrivalZOffset)
        Matrix.multiplyMM(mvpMatrix, 0, viewProjMatrix, 0, modelMatrix, 0)

        drawGroundShadow()
        drawVehicle(camX, camY, camZ)

        if (!arrivalFinished) {
            onRequestRender()
        } else if (isAutoRotating) {
            yawDeg = (yawDeg + 0.45f) % 360f
            onRequestRender()
        }
    }

    private fun drawGroundShadow() {
        GLES30.glUseProgram(shadowProgramId)
        val mvpHandle = GLES30.glGetUniformLocation(shadowProgramId, "uMVP")
        val ambientHandle = GLES30.glGetUniformLocation(shadowProgramId, "uAmbientOn")
        val accentHandle = GLES30.glGetUniformLocation(shadowProgramId, "uAccent")
        GLES30.glUniformMatrix4fv(mvpHandle, 1, false, mvpMatrix, 0)
        GLES30.glUniform1f(ambientHandle, if (ambientOn) 1f else 0f)
        GLES30.glUniform3f(accentHandle, accentR, accentG, accentB)

        val posHandle = GLES30.glGetAttribLocation(shadowProgramId, "aPosition")
        GLES30.glEnableVertexAttribArray(posHandle)
        GLES30.glVertexAttribPointer(posHandle, 3, GLES30.GL_FLOAT, false, 0, shadowVerts)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
        GLES30.glDisableVertexAttribArray(posHandle)
    }

    private fun drawVehicle(camX: Float, camY: Float, camZ: Float) {
        val loaded = model ?: return
        GLES30.glUseProgram(programId)

        val mvpHandle = GLES30.glGetUniformLocation(programId, "uMVP")
        val modelHandle = GLES30.glGetUniformLocation(programId, "uModel")
        val camPosHandle = GLES30.glGetUniformLocation(programId, "uCamPos")
        val baseColorHandle = GLES30.glGetUniformLocation(programId, "uBaseColor")
        val metallicHandle = GLES30.glGetUniformLocation(programId, "uMetallic")
        val roughnessHandle = GLES30.glGetUniformLocation(programId, "uRoughness")
        val emissiveHandle = GLES30.glGetUniformLocation(programId, "uEmissive")

        GLES30.glUniformMatrix4fv(mvpHandle, 1, false, mvpMatrix, 0)
        GLES30.glUniformMatrix4fv(modelHandle, 1, false, modelMatrix, 0)
        GLES30.glUniform3f(camPosHandle, camX, camY, camZ)

        val posHandle = GLES30.glGetAttribLocation(programId, "aPosition")
        val normHandle = GLES30.glGetAttribLocation(programId, "aNormal")

        for (part in loaded.parts) {
            val mat = part.material
            GLES30.glUniform4fv(baseColorHandle, 1, mat.baseColor, 0)
            GLES30.glUniform1f(metallicHandle, mat.metallic)
            GLES30.glUniform1f(roughnessHandle, mat.roughness)

            var emR = mat.emissive[0]
            var emG = mat.emissive[1]
            var emB = mat.emissive[2]

            if (part.name.contains("Headlights", true)) {
                val intensity = when {
                    headlightsOn -> 1.5f
                    drlOn -> 0.85f
                    else -> 0.0f
                }
                emR = 0.92f * intensity
                emG = 0.96f * intensity
                emB = 1.0f * intensity
            } else if (part.name.contains("Taillights", true)) {
                val intensity = if (taillightsOn) 1.55f else 0.05f
                emR = 0.95f * intensity
                emG = 0.06f * intensity
                emB = 0.10f * intensity
            }
            GLES30.glUniform3f(emissiveHandle, emR, emG, emB)

            GLES30.glEnableVertexAttribArray(posHandle)
            GLES30.glVertexAttribPointer(posHandle, 3, GLES30.GL_FLOAT, false, 0, part.positions)

            GLES30.glEnableVertexAttribArray(normHandle)
            GLES30.glVertexAttribPointer(normHandle, 3, GLES30.GL_FLOAT, false, 0, part.normals)

            GLES30.glDrawElements(GLES30.GL_TRIANGLES, part.indexCount, GLES30.GL_UNSIGNED_INT, part.indices)

            GLES30.glDisableVertexAttribArray(posHandle)
            GLES30.glDisableVertexAttribArray(normHandle)
        }
    }

    private fun createProgram(vsCode: String, fsCode: String): Int {
        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vsCode)
        val fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fsCode)
        val prog = GLES30.glCreateProgram()
        GLES30.glAttachShader(prog, vs)
        GLES30.glAttachShader(prog, fs)
        GLES30.glLinkProgram(prog)
        val linkStatus = IntArray(1)
        GLES30.glGetProgramiv(prog, GLES30.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] == 0) {
            Log.e("Xyloryn3D", "Program link error: " + GLES30.glGetProgramInfoLog(prog))
            GLES30.glDeleteProgram(prog)
            return 0
        }
        return prog
    }

    private fun compileShader(type: Int, code: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, code)
        GLES30.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            Log.e("Xyloryn3D", "Shader compile error: " + GLES30.glGetShaderInfoLog(shader))
            GLES30.glDeleteShader(shader)
            return 0
        }
        return shader
    }

    companion object {
        private val CAR_VERTEX_SHADER = """
            #version 300 es
            uniform mat4 uMVP;
            uniform mat4 uModel;
            in vec3 aPosition;
            in vec3 aNormal;
            out vec3 vNormal;
            out vec3 vWorldPos;
            void main() {
                vec4 world = uModel * vec4(aPosition, 1.0);
                vWorldPos = world.xyz;
                vNormal = mat3(uModel) * aNormal;
                gl_Position = uMVP * vec4(aPosition, 1.0);
            }
        """.trimIndent()

        private val CAR_FRAGMENT_SHADER = """
            #version 300 es
            precision highp float;
            uniform vec3 uCamPos;
            uniform vec4 uBaseColor;
            uniform float uMetallic;
            uniform float uRoughness;
            uniform vec3 uEmissive;
            in vec3 vNormal;
            in vec3 vWorldPos;
            out vec4 fragColor;
            void main() {
                vec3 N = normalize(vNormal);
                vec3 V = normalize(uCamPos - vWorldPos);
                vec3 L1 = normalize(vec3(3.5, 6.0, 4.5));
                vec3 L2 = normalize(vec3(-4.0, 3.0, -3.5));

                float diff1 = max(dot(N, L1), 0.0);
                float diff2 = max(dot(N, L2), 0.0) * 0.45;

                vec3 H1 = normalize(L1 + V);
                float shininess = mix(96.0, 12.0, clamp(uRoughness, 0.05, 0.95));
                float spec1 = pow(max(dot(N, H1), 0.0001), shininess) * mix(0.35, 1.25, uMetallic);

                float fresnel = pow(max(1.0 - max(dot(N, V), 0.0), 0.0001), 3.0) * 0.32;
                vec3 base = uBaseColor.rgb;
                vec3 lit = base * (0.30 + diff1 * 0.72 + diff2) + vec3(spec1 + fresnel) + uEmissive;
                fragColor = vec4(clamp(lit, 0.0, 1.0), uBaseColor.a);
            }
        """.trimIndent()

        private val SHADOW_VERTEX_SHADER = """
            #version 300 es
            uniform mat4 uMVP;
            in vec3 aPosition;
            out vec3 vLocal;
            void main() {
                vLocal = aPosition;
                gl_Position = uMVP * vec4(aPosition, 1.0);
            }
        """.trimIndent()

        private val SHADOW_FRAGMENT_SHADER = """
            #version 300 es
            precision highp float;
            uniform float uAmbientOn;
            uniform vec3 uAccent;
            in vec3 vLocal;
            out vec4 fragColor;
            void main() {
                float rx = vLocal.x / 1.45;
                float rz = vLocal.z / 2.55;
                float d = sqrt(rx * rx + rz * rz);
                float shadow = smoothstep(1.05, 0.25, d) * 0.42;
                float glow = smoothstep(1.10, 0.55, d) * (1.0 - smoothstep(0.60, 0.25, d)) * uAmbientOn * 0.28;
                vec3 col = mix(vec3(0.0, 0.0, 0.0), uAccent, glow * 2.0);
                fragColor = vec4(col, clamp(shadow + glow, 0.0, 0.65));
            }
        """.trimIndent()
    }
}
