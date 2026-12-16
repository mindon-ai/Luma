package com.example.wallpaper

import android.app.WallpaperManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import com.example.data.LumaPreferencesRepository
import com.example.data.WallpaperCatalog
import com.example.data.lumaDataStore
import com.example.model.AnimationQuality
import com.example.model.WallpaperItem
import com.example.scene.LumaSceneManager
import com.example.scene.PreviewTouchEvent
import com.example.scene.SceneDestination
import com.example.scene.SceneHostVisibility
import com.example.scene.SceneInteractionState
import com.example.scene.SceneRuntimeContract
import com.example.scene.SceneTouchParallaxInputs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class LumaWallpaperService : WallpaperService() {

  override fun onCreateEngine(): Engine = LumaEngine()

  inner class LumaEngine : Engine() {
    private val handler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var prefsJob: Job? = null

    private var activeWallpaper: WallpaperItem = WallpaperCatalog.items.first()
    private var quality: AnimationQuality = AnimationQuality.BALANCED
    private var visible = false
    private var startTimeMs = System.currentTimeMillis()
    private var xOffsetFactor = 0f
    private var touchParallax = SceneTouchParallaxInputs()
    private var pulseStartMs = 0L

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    private val drawRunnable =
      object : Runnable {
        override fun run() {
          drawFrame()
          if (visible) {
            val frameDelay = (1000L / quality.fpsTarget.coerceAtLeast(15)).coerceAtLeast(16L)
            handler.postDelayed(this, frameDelay)
          }
        }
      }

    private fun resolveHostDestination(): SceneDestination {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val flags = wallpaperFlags
        val hasHome = (flags and WallpaperManager.FLAG_SYSTEM) != 0
        val hasLock = (flags and WallpaperManager.FLAG_LOCK) != 0
        return when {
          hasHome && !hasLock -> SceneDestination.HOME_SCREEN
          hasLock && !hasHome -> SceneDestination.LOCK_SCREEN
          else -> SceneDestination.BOTH
        }
      }
      return SceneDestination.BOTH
    }

    private fun currentRuntimeContract(): SceneRuntimeContract {
      val pulseAge =
        if (pulseStartMs > 0L) ((System.currentTimeMillis() - pulseStartMs) / 900f).coerceIn(0f, 1f)
        else 0f
      val combinedParallaxX =
        ((touchParallax.normalizedTouchX - 0.5f) + xOffsetFactor * 0.4f).coerceIn(-0.8f, 0.8f)
      val combinedParallaxY = (touchParallax.normalizedTouchY - 0.5f).coerceIn(-0.8f, 0.8f)
      return LumaSceneManager.buildRuntimeContract(
        wallpaper = activeWallpaper,
        interaction =
          SceneInteractionState(
            touchParallax =
              touchParallax.copy(
                parallaxOffsetX = combinedParallaxX,
                parallaxOffsetY = combinedParallaxY,
                pulseProgress = pulseAge,
              ),
            hostVisibility =
              if (visible) SceneHostVisibility.VISIBLE else SceneHostVisibility.HIDDEN,
            destination = resolveHostDestination(),
            quality = quality,
          ),
      )
    }

    override fun onCreate(surfaceHolder: SurfaceHolder?) {
      super.onCreate(surfaceHolder)
      setTouchEventsEnabled(true)
      val repo = LumaPreferencesRepository(applicationContext.lumaDataStore)
      prefsJob =
        scope.launch {
          repo.userPreferencesFlow.collect { prefs ->
            activeWallpaper = WallpaperCatalog.findById(prefs.activeWallpaperId)
            quality = prefs.animationQuality
            if (visible) {
              drawFrame()
            }
          }
        }
    }

    override fun onVisibilityChanged(visible: Boolean) {
      this.visible = visible
      handler.removeCallbacks(drawRunnable)
      if (visible) {
        handler.post(drawRunnable)
      }
    }

    override fun onOffsetsChanged(
      xOffset: Float,
      yOffset: Float,
      xOffsetStep: Float,
      yOffsetStep: Float,
      xPixelOffset: Int,
      yPixelOffset: Int,
    ) {
      xOffsetFactor = (xOffset - 0.5f) * 2f
    }

    override fun onTouchEvent(event: MotionEvent?) {
      if (event != null) {
        val frame = surfaceHolder.surfaceFrame
        if (frame.width() > 0 && frame.height() > 0) {
          val nx = (event.x / frame.width()).coerceIn(0f, 1f)
          val ny = (event.y / frame.height()).coerceIn(0f, 1f)
          val previewEvent =
            when (event.actionMasked) {
              MotionEvent.ACTION_DOWN -> {
                pulseStartMs = System.currentTimeMillis()
                PreviewTouchEvent.Down(nx, ny)
              }
              MotionEvent.ACTION_MOVE ->
                PreviewTouchEvent.Move(
                  normalizedX = nx,
                  normalizedY = ny,
                  deltaX = 0f,
                  deltaY = 0f,
                )
              MotionEvent.ACTION_UP,
              MotionEvent.ACTION_CANCEL -> PreviewTouchEvent.Up
              else -> null
            }
          if (previewEvent != null) {
            touchParallax = LumaSceneManager.reduceTouchEvent(touchParallax, previewEvent)
          }
        }
      }
      super.onTouchEvent(event)
    }

    override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
      super.onSurfaceDestroyed(holder)
      visible = false
      handler.removeCallbacks(drawRunnable)
    }

    override fun onDestroy() {
      super.onDestroy()
      handler.removeCallbacks(drawRunnable)
      prefsJob?.cancel()
      scope.cancel()
    }

    private fun drawFrame() {
      val holder = surfaceHolder ?: return
      var canvas: Canvas? = null
      try {
        canvas =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            holder.lockHardwareCanvas()
          } else {
            holder.lockCanvas()
          }
        if (canvas != null) {
          renderWallpaper(canvas)
        }
      } catch (_: Throwable) {
        // Ignore transient surface state errors during teardown/resize
      } finally {
        if (canvas != null) {
          try {
            holder.unlockCanvasAndPost(canvas)
          } catch (_: Throwable) {
            // Surface already released
          }
        }
      }
    }

    private fun renderWallpaper(canvas: Canvas) {
      val w = canvas.width.toFloat().coerceAtLeast(1f)
      val h = canvas.height.toFloat().coerceAtLeast(1f)
      val minDim = min(w, h)
      val elapsed = (System.currentTimeMillis() - startTimeMs) / 1000f
      val cycle = activeWallpaper.durationSeconds.toFloat().coerceAtLeast(6f)
      val phase = (elapsed % cycle) / cycle
      val angle = phase * 2f * PI.toFloat()

      val palette = activeWallpaper.paletteColors
      val c0 = palette.getOrElse(0) { 0xFF100E14 }.toInt()
      val c1 = palette.getOrElse(1) { 0xFF3A1F47 }.toInt()
      val c2 = palette.getOrElse(2) { 0xFFE07A5F }.toInt()
      val c3 = palette.getOrElse(3) { 0xFFF2CC8F }.toInt()

      bgPaint.shader = LinearGradient(0f, 0f, w, h, intArrayOf(c0, c1, c0), null, Shader.TileMode.CLAMP)
      canvas.drawRect(0f, 0f, w, h, bgPaint)

      val contract = currentRuntimeContract()
      val px = contract.touchParallax.parallaxOffsetX * w * 0.1f
      val py = contract.touchParallax.parallaxOffsetY * h * 0.1f

      val orb1X = w * (0.34f + 0.16f * sin(angle)) + px
      val orb1Y = h * (0.36f + 0.08f * cos(angle)) + py
      val r1 = minDim * 0.72f
      orbPaint.shader =
        RadialGradient(orb1X, orb1Y, r1, intArrayOf(c2, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
      canvas.drawCircle(orb1X, orb1Y, r1, orbPaint)

      val orb2X = w * (0.72f - 0.18f * cos(angle)) - px * 0.6f
      val orb2Y = h * (0.64f + 0.1f * sin(angle)) + py * 0.6f
      val r2 = minDim * 0.66f
      orbPaint.shader =
        RadialGradient(orb2X, orb2Y, r2, intArrayOf(c3, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
      canvas.drawCircle(orb2X, orb2Y, r2, orbPaint)

      val ribbonPath = Path().apply {
        val y0 = h * 0.52f
        moveTo(0f, y0)
        cubicTo(
          w * 0.33f,
          y0 + sin(angle) * h * 0.12f,
          w * 0.66f,
          y0 - cos(angle * 0.8f) * h * 0.12f,
          w,
          y0 + sin(angle) * h * 0.05f,
        )
        lineTo(w, h)
        lineTo(0f, h)
        close()
      }
      orbPaint.shader =
        LinearGradient(
          0f,
          h * 0.4f,
          0f,
          h,
          intArrayOf(withAlpha(c3, 95), withAlpha(c0, 210)),
          null,
          Shader.TileMode.CLAMP,
        )
      canvas.drawPath(ribbonPath, orbPaint)

      val pulseAge = (System.currentTimeMillis() - pulseStartMs) / 900f
      if (pulseStartMs > 0L && pulseAge in 0f..1f) {
        strokePaint.color = withAlpha(c3, ((1f - pulseAge) * 160).toInt())
        strokePaint.strokeWidth = minDim * 0.012f
        canvas.drawCircle(w * 0.5f + px, h * 0.5f + py, minDim * (0.12f + pulseAge * 0.45f), strokePaint)
      }
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
      return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
  }
}
