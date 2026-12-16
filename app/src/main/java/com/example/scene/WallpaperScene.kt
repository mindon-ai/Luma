package com.example.scene

import android.content.Context
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.model.AnimationQuality
import com.example.model.ApplyTarget
import com.example.model.WallpaperItem

/**
 * Host-supplied visibility state for the animated wallpaper surface.
 */
enum class SceneHostVisibility {
  VISIBLE,
  HIDDEN,
}

/**
 * Host-supplied Android wallpaper placement target (Home, Lock, or both).
 */
enum class SceneDestination {
  HOME_SCREEN,
  LOCK_SCREEN,
  BOTH,
}

fun ApplyTarget.toSceneDestination(): SceneDestination =
  when (this) {
    ApplyTarget.HOME_SCREEN -> SceneDestination.HOME_SCREEN
    ApplyTarget.LOCK_SCREEN -> SceneDestination.LOCK_SCREEN
    ApplyTarget.BOTH -> SceneDestination.BOTH
  }

/**
 * Touch events captured by the Android host preview or live wallpaper surface and forwarded
 * to the scene adapter. Coordinates are normalized to [0f, 1f] within the artwork bounds.
 */
sealed interface PreviewTouchEvent {
  data class Down(val normalizedX: Float, val normalizedY: Float) : PreviewTouchEvent

  data class Move(
    val normalizedX: Float,
    val normalizedY: Float,
    val deltaX: Float,
    val deltaY: Float,
  ) : PreviewTouchEvent

  data object Up : PreviewTouchEvent

  data class Tap(val normalizedX: Float, val normalizedY: Float) : PreviewTouchEvent
}

/**
 * Semantic, data-bound touch and parallax inputs derived from host pointer events.
 * Exact Rive ViewModel / State Machine binding keys are intentionally omitted until
 * Stillwater-Tidal-Garden-v2.riv is exported and inspected.
 */
data class SceneTouchParallaxInputs(
  val normalizedTouchX: Float = 0.5f,
  val normalizedTouchY: Float = 0.5f,
  val parallaxOffsetX: Float = 0f,
  val parallaxOffsetY: Float = 0f,
  val isPointerPressed: Boolean = false,
  val pulseProgress: Float = 0f,
)

/**
 * Typed runtime integration inputs passed strictly to the edge-to-edge wallpaper artwork renderer.
 * System UI overlays (clock, status bar, widgets, app icons) stay outside [WallpaperSceneRenderer].
 */
data class SceneInteractionState(
  val touchParallax: SceneTouchParallaxInputs = SceneTouchParallaxInputs(),
  val hostVisibility: SceneHostVisibility = SceneHostVisibility.VISIBLE,
  val destination: SceneDestination = SceneDestination.BOTH,
  val brightness: Float = 1f,
  val quality: AnimationQuality = AnimationQuality.BALANCED,
  val animate: Boolean = hostVisibility == SceneHostVisibility.VISIBLE,
) {
  val touchOffsetX: Float
    get() = touchParallax.parallaxOffsetX

  val touchOffsetY: Float
    get() = touchParallax.parallaxOffsetY

  val pulseProgress: Float
    get() = touchParallax.pulseProgress
}

/**
 * Resolved semantic runtime contract ready for either Compose fallback rendering or future
 * v2 Rive data binding once Stillwater-Tidal-Garden-v2.riv is inspected and wired.
 */
data class SceneRuntimeContract(
  val wallpaperId: String,
  val targetAssetFileName: String,
  val touchParallax: SceneTouchParallaxInputs,
  val hostVisibility: SceneHostVisibility,
  val destination: SceneDestination,
  val brightness: Float,
  val quality: AnimationQuality,
  val shouldAnimate: Boolean,
  val isRiveRenderingActive: Boolean,
)

data class RiveAssetStatus(
  val assetBundledInApp: Boolean,
  val riveRuntimeLinked: Boolean,
  val isRiveRenderingActive: Boolean,
  val expectedExternalPath: String,
  val targetAndroidAssetPath: String,
  val statusSummary: String,
)

/**
 * Clean artwork-only scene abstraction separating animated wallpaper rendering from Android UI overlays.
 */
interface WallpaperSceneRenderer {
  fun inspectRiveStatus(context: Context): RiveAssetStatus

  fun reduceTouchEvent(
    current: SceneTouchParallaxInputs,
    event: PreviewTouchEvent,
  ): SceneTouchParallaxInputs

  fun buildRuntimeContract(
    wallpaper: WallpaperItem,
    interaction: SceneInteractionState,
    isRiveActive: Boolean = false,
  ): SceneRuntimeContract

  @Composable
  fun RenderArtwork(
    wallpaper: WallpaperItem,
    interaction: SceneInteractionState,
    preferRiveIfReady: Boolean,
    modifier: Modifier,
  )
}

object LumaSceneManager : WallpaperSceneRenderer {
  /**
   * Pending v2 export for the interactive moon-jelly character wallpaper.
   * Note: earlier v1 .riv outputs contain only background scenes and must not be copied,
   * loaded, or described as the interactive moon-jelly character wallpaper.
   */
  const val EXPECTED_EXTERNAL_RIV_PATH =
    "C:\\Users\\ElMotaz Billah\\Documents\\Codex\\2026-12-16\\your-goal-today-is-to-control\\outputs\\Stillwater-Tidal-Garden-v2.riv"
  const val TARGET_ANDROID_ASSET_PATH = "app/src/main/assets/Stillwater-Tidal-Garden-v2.riv"
  private const val ASSET_FILE_NAME = "Stillwater-Tidal-Garden-v2.riv"
  private const val RIVE_ANDROID_CLASS = "app.rive.runtime.kotlin.RiveAnimationView"

  /**
   * Flips to true only once the verified Rive runtime dependency, Stillwater-Tidal-Garden-v2.riv
   * binding inspection, and AndroidView wiring are implemented in [RenderArtwork].
   * Until then, Compose Canvas fallback always renders.
   */
  const val IS_RIVE_RENDERER_WIRED = false

  override fun inspectRiveStatus(context: Context): RiveAssetStatus {
    return inspectRiveStatus(
      assetBundled = rememberAssetExists(context, ASSET_FILE_NAME),
      runtimeLinked = isRiveRuntimePresent(),
    )
  }

  internal fun inspectRiveStatus(
    assetBundled: Boolean,
    runtimeLinked: Boolean,
    rendererWired: Boolean = IS_RIVE_RENDERER_WIRED,
  ): RiveAssetStatus {
    val active = rendererWired && assetBundled && runtimeLinked
    val summary =
      when {
        active ->
          "Rive runtime wired and $ASSET_FILE_NAME bundled. Rendering interactive v2 scene."
        assetBundled && runtimeLinked ->
          "$ASSET_FILE_NAME and Rive runtime classes detected, but v2 renderer wiring is pending inspection. Compose Canvas fallback is active."
        assetBundled ->
          "$ASSET_FILE_NAME found in assets, but Rive integration is pending (no verified Rive runtime linked or wired). Compose Canvas fallback is active."
        runtimeLinked ->
          "Rive integration is pending $ASSET_FILE_NAME in assets and v2 renderer wiring (v1 background-only exports are excluded). Compose Canvas fallback is active."
        else ->
          "Rive integration is pending $ASSET_FILE_NAME (moon-jelly v2 export; v1 background-only .riv is excluded). Compose Canvas fallback is active."
      }
    return RiveAssetStatus(
      assetBundledInApp = assetBundled,
      riveRuntimeLinked = runtimeLinked,
      isRiveRenderingActive = active,
      expectedExternalPath = EXPECTED_EXTERNAL_RIV_PATH,
      targetAndroidAssetPath = TARGET_ANDROID_ASSET_PATH,
      statusSummary = summary,
    )
  }

  override fun reduceTouchEvent(
    current: SceneTouchParallaxInputs,
    event: PreviewTouchEvent,
  ): SceneTouchParallaxInputs =
    when (event) {
      is PreviewTouchEvent.Down ->
        current.copy(
          normalizedTouchX = event.normalizedX.coerceIn(0f, 1f),
          normalizedTouchY = event.normalizedY.coerceIn(0f, 1f),
          isPointerPressed = true,
        )
      is PreviewTouchEvent.Move ->
        current.copy(
          normalizedTouchX = event.normalizedX.coerceIn(0f, 1f),
          normalizedTouchY = event.normalizedY.coerceIn(0f, 1f),
          parallaxOffsetX = (current.parallaxOffsetX + event.deltaX).coerceIn(-0.8f, 0.8f),
          parallaxOffsetY = (current.parallaxOffsetY + event.deltaY).coerceIn(-0.8f, 0.8f),
          isPointerPressed = true,
        )
      PreviewTouchEvent.Up ->
        current.copy(
          parallaxOffsetX = current.parallaxOffsetX * 0.4f,
          parallaxOffsetY = current.parallaxOffsetY * 0.4f,
          isPointerPressed = false,
        )
      is PreviewTouchEvent.Tap ->
        current.copy(
          normalizedTouchX = event.normalizedX.coerceIn(0f, 1f),
          normalizedTouchY = event.normalizedY.coerceIn(0f, 1f),
          isPointerPressed = false,
        )
    }

  override fun buildRuntimeContract(
    wallpaper: WallpaperItem,
    interaction: SceneInteractionState,
    isRiveActive: Boolean,
  ): SceneRuntimeContract {
    val shouldAnimate =
      interaction.animate && interaction.hostVisibility == SceneHostVisibility.VISIBLE
    return SceneRuntimeContract(
      wallpaperId = wallpaper.id,
      targetAssetFileName = ASSET_FILE_NAME,
      touchParallax = interaction.touchParallax,
      hostVisibility = interaction.hostVisibility,
      destination = interaction.destination,
      brightness = interaction.brightness.coerceIn(0.35f, 1f),
      quality = interaction.quality,
      shouldAnimate = shouldAnimate,
      isRiveRenderingActive = isRiveActive && IS_RIVE_RENDERER_WIRED,
    )
  }

  private fun isRiveRuntimePresent(): Boolean {
    return try {
      Class.forName(RIVE_ANDROID_CLASS)
      true
    } catch (_: ClassNotFoundException) {
      false
    }
  }

  private fun rememberAssetExists(context: Context, fileName: String): Boolean {
    return try {
      context.assets.open(fileName).use { true }
    } catch (_: Exception) {
      false
    }
  }

  @Composable
  override fun RenderArtwork(
    wallpaper: WallpaperItem,
    interaction: SceneInteractionState,
    preferRiveIfReady: Boolean,
    modifier: Modifier,
  ) {
    // Only ComposeFallbackArtwork is currently wired; IS_RIVE_RENDERER_WIRED remains false until
    // Stillwater-Tidal-Garden-v2.riv is inspected and a verified Rive runtime binding is added.
    val contract =
      remember(wallpaper.id, interaction) {
        buildRuntimeContract(wallpaper = wallpaper, interaction = interaction, isRiveActive = false)
      }
    ComposeFallbackArtwork(wallpaper = wallpaper, contract = contract, modifier = modifier)
  }
}

@Composable
fun ComposeFallbackArtwork(
  wallpaper: WallpaperItem,
  contract: SceneRuntimeContract,
  modifier: Modifier = Modifier,
) {
  val cycleMs =
    when (contract.quality) {
      AnimationQuality.BATTERY_SAVER -> (wallpaper.durationSeconds * 1300).coerceAtLeast(8000)
      AnimationQuality.BALANCED -> (wallpaper.durationSeconds * 1000).coerceAtLeast(6000)
      AnimationQuality.ULTRA -> (wallpaper.durationSeconds * 800).coerceAtLeast(5000)
    }

  val phase =
    if (contract.shouldAnimate) {
      val transition = rememberInfiniteTransition(label = "luma_scene_${wallpaper.id}")
      val animatedPhase by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = cycleMs, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "luma_phase_${wallpaper.id}",
        )
      animatedPhase
    } else {
      0.28f
    }

  val colors =
    remember(wallpaper.id) { wallpaper.paletteColors.map { Color(it) } }

  Canvas(modifier = modifier.fillMaxSize()) {
    drawLumaWallpaperScene(
      style = wallpaper.sceneStyle,
      colors = colors,
      phase = phase,
      touchX = contract.touchParallax.parallaxOffsetX,
      touchY = contract.touchParallax.parallaxOffsetY,
      pulse = contract.touchParallax.pulseProgress,
      brightness = contract.brightness,
    )
  }
}
