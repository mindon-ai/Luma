package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.ApplyTarget
import com.example.model.ClockStyle
import com.example.model.UserPreferencesState
import com.example.model.WallpaperItem
import com.example.scene.LumaSceneManager
import com.example.scene.PreviewTouchEvent
import com.example.scene.SceneHostVisibility
import com.example.scene.SceneInteractionState
import com.example.scene.SceneTouchParallaxInputs
import com.example.scene.toSceneDestination
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PlusJakartaFamily
import kotlinx.coroutines.launch

@Composable
fun PhonePreviewScreen(
  wallpaper: WallpaperItem,
  preferences: UserPreferencesState,
  selectedDestination: ApplyTarget = ApplyTarget.BOTH,
  onClockStyleChange: (ClockStyle) -> Unit,
  onShowIconsChange: (Boolean) -> Unit,
  onBrightnessChange: (Float) -> Unit,
  onApplyOrUnlock: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  var previewSize by remember { mutableStateOf(IntSize(1, 1)) }
  var touchParallax by remember(wallpaper.id) { mutableStateOf(SceneTouchParallaxInputs()) }
  var hostVisibility by remember { mutableStateOf(SceneHostVisibility.VISIBLE) }
  var showControlsPanel by remember { mutableStateOf(true) }
  val pulseAnim = remember { Animatable(0f) }
  val scope = rememberCoroutineScope()
  val hasAccess = preferences.hasAccess(wallpaper)
  val lifecycleOwner = LocalLifecycleOwner.current

  DisposableEffect(lifecycleOwner) {
    hostVisibility =
      if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
        SceneHostVisibility.VISIBLE
      } else {
        SceneHostVisibility.HIDDEN
      }
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> hostVisibility = SceneHostVisibility.VISIBLE
        Lifecycle.Event.ON_PAUSE,
        Lifecycle.Event.ON_STOP -> hostVisibility = SceneHostVisibility.HIDDEN
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  fun normalizeX(rawX: Float): Float =
    (rawX / previewSize.width.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

  fun normalizeY(rawY: Float): Float =
    (rawY / previewSize.height.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Color.Black)
        .onSizeChanged { previewSize = it }
        .pointerInput(wallpaper.id) {
          detectTapGestures(
            onPress = { offset ->
              touchParallax =
                LumaSceneManager.reduceTouchEvent(
                  touchParallax,
                  PreviewTouchEvent.Down(normalizeX(offset.x), normalizeY(offset.y)),
                )
              tryAwaitRelease()
              touchParallax = LumaSceneManager.reduceTouchEvent(touchParallax, PreviewTouchEvent.Up)
            },
            onTap = { offset ->
              touchParallax =
                LumaSceneManager.reduceTouchEvent(
                  touchParallax,
                  PreviewTouchEvent.Tap(normalizeX(offset.x), normalizeY(offset.y)),
                )
              scope.launch {
                pulseAnim.snapTo(0.02f)
                pulseAnim.animateTo(1f, tween(700))
                pulseAnim.snapTo(0f)
              }
            },
          )
        }
        .pointerInput(wallpaper.id) {
          detectDragGestures(
            onDragStart = { offset ->
              touchParallax =
                LumaSceneManager.reduceTouchEvent(
                  touchParallax,
                  PreviewTouchEvent.Down(normalizeX(offset.x), normalizeY(offset.y)),
                )
            },
            onDrag = { change, dragAmount ->
              change.consume()
              touchParallax =
                LumaSceneManager.reduceTouchEvent(
                  touchParallax,
                  PreviewTouchEvent.Move(
                    normalizedX = normalizeX(change.position.x),
                    normalizedY = normalizeY(change.position.y),
                    deltaX = dragAmount.x / 400f,
                    deltaY = dragAmount.y / 400f,
                  ),
                )
            },
            onDragEnd = {
              touchParallax = LumaSceneManager.reduceTouchEvent(touchParallax, PreviewTouchEvent.Up)
            },
            onDragCancel = {
              touchParallax = LumaSceneManager.reduceTouchEvent(touchParallax, PreviewTouchEvent.Up)
            },
          )
        }
        .testTag("phone_preview_surface")
  ) {
    // 1. Edge-to-edge pure animated wallpaper artwork (typed host contract only; overlays remain outside)
    LumaSceneManager.RenderArtwork(
      wallpaper = wallpaper,
      interaction =
        SceneInteractionState(
          touchParallax = touchParallax.copy(pulseProgress = pulseAnim.value),
          hostVisibility = hostVisibility,
          destination = selectedDestination.toSceneDestination(),
          brightness = preferences.previewBrightness,
          quality = preferences.animationQuality,
        ),
      preferRiveIfReady = preferences.preferRiveRenderer,
      modifier = Modifier.fillMaxSize(),
    )

    // 2. Separate Android phone UI overlay (belongs ONLY inside preview, never in artwork)
    Column(
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 22.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Representative Android Status Bar + preview toolbar
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "9:41",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.SignalCellularAlt,
              contentDescription = "Cellular signal preview icon",
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
            Icon(
              imageVector = Icons.Rounded.Wifi,
              contentDescription = "Wi-Fi preview icon",
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
            Icon(
              imageVector = Icons.Rounded.BatteryFull,
              contentDescription = "Battery preview icon",
              tint = Color.White,
              modifier = Modifier.size(17.dp),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("preview_close_button"),
          ) {
            Box(
              modifier =
                Modifier.size(38.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.45f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close phone preview",
                tint = Color.White,
              )
            }
          }

          Surface(
            color = Color.Black.copy(alpha = 0.42f),
            shape = CircleShape,
          ) {
            Text(
              text = "Tap or drag to test motion",
              style = MaterialTheme.typography.labelMedium,
              color = Color.White.copy(alpha = 0.88f),
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }

          IconButton(
            onClick = { showControlsPanel = !showControlsPanel },
            modifier = Modifier.testTag("preview_toggle_controls_button"),
          ) {
            Box(
              modifier =
                Modifier.size(38.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.45f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (showControlsPanel) Icons.Rounded.VisibilityOff else Icons.Rounded.Tune,
                contentDescription =
                  if (showControlsPanel) "Hide customization controls" else "Show customization controls",
                tint = Color.White,
              )
            }
          }
        }
      }

      // Representative Android Clock & At-a-Glance Widget
      Column(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        when (preferences.previewClockStyle) {
          ClockStyle.EDITORIAL -> {
            Text(
              text = "09:41",
              fontFamily = OutfitFamily,
              fontSize = 72.sp,
              fontWeight = FontWeight.Light,
              color = Color.White,
              letterSpacing = (-2).sp,
            )
          }
          ClockStyle.BOLD_STACK -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "09",
                fontFamily = PlusJakartaFamily,
                fontSize = 66.sp,
                lineHeight = 62.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
              )
              Text(
                text = "41",
                fontFamily = PlusJakartaFamily,
                fontSize = 66.sp,
                lineHeight = 62.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White.copy(alpha = 0.85f),
              )
            }
          }
          ClockStyle.MINIMAL_MONO -> {
            Text(
              text = "09 : 41",
              fontFamily = JetBrainsMonoFamily,
              fontSize = 48.sp,
              fontWeight = FontWeight.Medium,
              color = Color.White,
              letterSpacing = 2.sp,
            )
          }
        }

        Surface(
          color = Color.Black.copy(alpha = 0.28f),
          shape = CircleShape,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.WbSunny,
              contentDescription = null,
              tint = Color(0xFFFFD166),
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Wed, Dec 16 · 19°",
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
            )
          }
        }
      }

      // Representative Android Dock Icons + Customization Sheet
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp).align(Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AnimatedVisibility(
          visible = preferences.previewShowIcons,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("preview_mock_icons_row"),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            PreviewAppIcon(icon = Icons.Rounded.Phone, label = "Phone", tint = Color(0xFF6CE5B1))
            PreviewAppIcon(icon = Icons.Rounded.Email, label = "Messages", tint = Color(0xFF66D9FF))
            PreviewAppIcon(icon = Icons.Rounded.MusicNote, label = "Music", tint = Color(0xFFEF7E8E))
            PreviewAppIcon(icon = Icons.Rounded.CameraAlt, label = "Camera", tint = Color(0xFFF4B66A))
          }
        }

        AnimatedVisibility(visible = showControlsPanel) {
          Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shape = RoundedCornerShape(26.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(26.dp))
                .testTag("preview_controls_panel"),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Preview Overlay", style = MaterialTheme.typography.titleMedium)
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = if (preferences.previewShowIcons) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                  )
                  Text("Icons", style = MaterialTheme.typography.labelLarge)
                  Switch(
                    checked = preferences.previewShowIcons,
                    onCheckedChange = onShowIconsChange,
                    modifier = Modifier.testTag("preview_icons_toggle"),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ClockStyle.entries.forEach { style ->
                  FilterChip(
                    selected = preferences.previewClockStyle == style,
                    onClick = { onClockStyleChange(style) },
                    label = { Text(style.label) },
                    modifier = Modifier.weight(1f).testTag("clock_style_${style.name.lowercase()}"),
                  )
                }
              }

              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text("Artwork brightness", style = MaterialTheme.typography.labelMedium)
                  Text(
                    "${(preferences.previewBrightness * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
                Slider(
                  value = preferences.previewBrightness,
                  onValueChange = onBrightnessChange,
                  valueRange = 0.35f..1.0f,
                  modifier = Modifier.testTag("preview_brightness_slider"),
                )
              }

              Button(
                onClick = onApplyOrUnlock,
                shape = RoundedCornerShape(16.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("preview_apply_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Wallpaper,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (hasAccess) "Apply Wallpaper" else "Unlock Scene (DEMO)")
              }
            }
          }
        }

        // System Gesture Indicator Pill (preview-only)
        Box(
          modifier =
            Modifier.align(Alignment.CenterHorizontally)
              .padding(top = 2.dp)
              .size(width = 110.dp, height = 4.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.65f))
        )
      }
    }
  }
}

@Composable
private fun PreviewAppIcon(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  tint: Color,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(
      modifier =
        Modifier.size(48.dp)
          .clip(RoundedCornerShape(15.dp))
          .background(Color(0xFF17151E).copy(alpha = 0.85f))
          .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(15.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = "$label preview icon",
        tint = tint,
        modifier = Modifier.size(22.dp),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = Color.White.copy(alpha = 0.88f),
    )
  }
}
