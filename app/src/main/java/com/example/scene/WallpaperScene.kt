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
import com.example.model.WallpaperItem

/**
 * Runtime interaction inputs passed strictly to the edge-to-edge wallpaper artwork renderer.
 * System UI overlays (clock, status bar, app icons) stay outside [WallpaperSceneRenderer].
 */
data class SceneInteractionState(
  val touchOffsetX: Float = 0f,
  val touchOffsetY: Float = 0f,
  val pulseProgress: Float = 0f,
  val brightness: Float = 1f,
  val quality: AnimationQuality = AnimationQuality.BALANCED,
  val animate: Boolean = true,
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

  @Composable
  fun RenderArtwork(
    wallpaper: WallpaperItem,
    interaction: SceneInteractionState,
    preferRiveIfReady: Boolean,
    modifier: Modifier,
  )
}

object LumaSceneManager : WallpaperSceneRenderer {
  const val EXPECTED_EXTERNAL_RIV_PATH =
    "C:\\Users\\ElMotaz Billah\\Documents\\Codex\\2026-12-16\\your-goal-today-is-to-control\\outputs\\animated-wallpapers.riv"
  const val TARGET_ANDROID_ASSET_PATH = "app/src/main/assets/animated-wallpapers.riv"
  private const val ASSET_FILE_NAME = "animated-wallpapers.riv"
  private const val RIVE_ANDROID_CLASS = "app.rive.runtime.kotlin.RiveAnimationView"

  /**
   * Flips to true only once the verified Rive runtime dependency and AndroidView binding
   * are wired into [RenderArtwork]. Until then, Compose Canvas fallback always renders.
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
          "Rive runtime wired and animated-wallpapers.riv bundled. Rendering live .riv artboards."
        assetBundled && runtimeLinked ->
          "animated-wallpapers.riv and Rive classes detected, but Rive renderer wiring is pending in this build. Compose Canvas fallback is active."
        assetBundled ->
          "animated-wallpapers.riv found in assets, but Rive integration is pending (no Rive SDK linked or wired). Compose Canvas fallback is active."
        runtimeLinked ->
          "Rive integration is pending (awaiting animated-wallpapers.riv in assets/ and renderer wiring). Compose Canvas fallback is active."
        else ->
          "Rive integration is pending. Compose Canvas fallback is active until animated-wallpapers.riv is copied to app/src/main/assets/ and the Rive renderer is wired."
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
    // rive-android + animated-wallpapers.riv AndroidView binding is implemented cleanly.
    ComposeFallbackArtwork(wallpaper = wallpaper, interaction = interaction, modifier = modifier)
  }
}

@Composable
fun ComposeFallbackArtwork(
  wallpaper: WallpaperItem,
  interaction: SceneInteractionState,
  modifier: Modifier = Modifier,
) {
  val cycleMs =
    when (interaction.quality) {
      AnimationQuality.BATTERY_SAVER -> (wallpaper.durationSeconds * 1300).coerceAtLeast(8000)
      AnimationQuality.BALANCED -> (wallpaper.durationSeconds * 1000).coerceAtLeast(6000)
      AnimationQuality.ULTRA -> (wallpaper.durationSeconds * 800).coerceAtLeast(5000)
    }

  val phase =
    if (interaction.animate) {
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
      touchX = interaction.touchOffsetX,
      touchY = interaction.touchOffsetY,
      pulse = interaction.pulseProgress,
      brightness = interaction.brightness,
    )
  }
}
