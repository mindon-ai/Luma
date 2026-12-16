package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.WallpaperCatalog
import com.example.model.AnimationQuality
import com.example.scene.LumaSceneManager
import com.example.scene.SceneInteractionState

private data class OnboardingPage(
  val badge: String,
  val title: String,
  val body: String,
  val icon: ImageVector,
  val wallpaperIndex: Int,
)

private val onboardingPages =
  listOf(
    OnboardingPage(
      badge = "01 · LIVING ARTWORK",
      title = "Wallpapers that breathe with light",
      body =
        "Explore curated motion scenes tuned for OLED depth—fluid aurora ribbons, refracted prisms, and calm horizons without clutter.",
      icon = Icons.Rounded.AutoAwesome,
      wallpaperIndex = 0,
    ),
    OnboardingPage(
      badge = "02 · REALISTIC PREVIEW",
      title = "Test on a live Android frame first",
      body =
        "Preview clock styles, app icon visibility, and screen dimming directly over the artwork before handing off to your device wallpaper picker.",
      icon = Icons.Rounded.PhoneAndroid,
      wallpaperIndex = 1,
    ),
    OnboardingPage(
      badge = "03 · HONEST HANDOFF",
      title = "Native Android live wallpaper engine",
      body =
        "Luma connects directly to Android's system live wallpaper chooser—so you stay in full control of Home and Lock screen placement.",
      icon = Icons.Rounded.Wallpaper,
      wallpaperIndex = 3,
    ),
  )

@Composable
fun OnboardingScreen(
  onComplete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var pageIndex by remember { mutableIntStateOf(0) }
  val currentPage = onboardingPages[pageIndex]
  val backdropWallpaper = WallpaperCatalog.items[currentPage.wallpaperIndex]

  Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    AnimatedContent(
      targetState = backdropWallpaper,
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      label = "onboarding_backdrop",
    ) { wallpaper ->
      LumaSceneManager.RenderArtwork(
        wallpaper = wallpaper,
        interaction =
          SceneInteractionState(
            brightness = 0.85f,
            quality = AnimationQuality.BALANCED,
          ),
        preferRiveIfReady = false,
        modifier = Modifier.fillMaxSize(),
      )
    }

    // Editorial dark vignette for effortless readability
    Box(
      modifier =
        Modifier.fillMaxSize().background(
          Brush.verticalGradient(
            colors =
              listOf(
                Color(0xFF0E0D12).copy(alpha = 0.55f),
                Color(0xFF0E0D12).copy(alpha = 0.25f),
                Color(0xFF0E0D12).copy(alpha = 0.88f),
                Color(0xFF0E0D12).copy(alpha = 0.98f),
              )
          )
        )
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 24.dp, vertical = 16.dp)
          .widthIn(max = 560.dp)
          .align(Alignment.Center),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
          shape = CircleShape,
          modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
        ) {
          Text(
            text = "LUMA",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          )
        }

        TextButton(
          onClick = onComplete,
          modifier = Modifier.testTag("onboarding_skip_button"),
        ) {
          Text(
            text = "Skip",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.82f),
          shape = RoundedCornerShape(28.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(28.dp)),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = currentPage.icon,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
              }
              Text(
                text = currentPage.badge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }

            Text(
              text = currentPage.title,
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onBackground,
              modifier = Modifier.semantics { heading() },
            )

            Text(
              text = currentPage.body,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            onboardingPages.indices.forEach { idx ->
              val active = idx == pageIndex
              Box(
                modifier =
                  Modifier.height(8.dp)
                    .width(if (active) 28.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                      if (active) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outline
                    )
              )
            }
          }

          Button(
            onClick = {
              if (pageIndex < onboardingPages.lastIndex) {
                pageIndex += 1
              } else {
                onComplete()
              }
            },
            shape = RoundedCornerShape(18.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.height(52.dp).testTag("onboarding_continue_button"),
          ) {
            Text(
              text = if (pageIndex < onboardingPages.lastIndex) "Continue" else "Enter Luma",
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}
