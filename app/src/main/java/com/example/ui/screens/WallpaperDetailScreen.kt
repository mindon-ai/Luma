package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.UserPreferencesState
import com.example.model.WallpaperItem
import com.example.scene.LumaSceneManager
import com.example.scene.SceneInteractionState
import com.example.ui.components.AccessBadge

@Composable
fun WallpaperDetailScreen(
  wallpaper: WallpaperItem,
  preferences: UserPreferencesState,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  onOpenPhonePreview: () -> Unit,
  onOpenApply: () -> Unit,
  onOpenUnlockCheckout: () -> Unit,
  onOpenSubscriptionCheckout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val hasAccess = preferences.hasAccess(wallpaper)
  val isFavorite = wallpaper.id in preferences.favoriteIds
  val isUnlocked = wallpaper.id in preferences.unlockedWallpaperIds

  Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Column(
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    ) {
      // Large edge-to-edge artwork showcase (strictly artwork-only, no phone UI overlay here)
      Box(modifier = Modifier.fillMaxWidth().height(420.dp)) {
        LumaSceneManager.RenderArtwork(
          wallpaper = wallpaper,
          interaction = SceneInteractionState(quality = preferences.animationQuality),
          preferRiveIfReady = preferences.preferRiveRenderer,
          modifier = Modifier.fillMaxSize().testTag("detail_artwork_canvas"),
        )

        Box(
          modifier =
            Modifier.fillMaxSize().background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color(0xFF0E0D12).copy(alpha = 0.55f),
                    Color.Transparent,
                    MaterialTheme.colorScheme.background,
                  )
              )
            )
        )
      }

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 24.dp)
            .widthIn(max = 640.dp)
            .align(Alignment.CenterHorizontally)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AccessBadge(
            wallpaper = wallpaper,
            isUnlocked = isUnlocked,
            isSubscribed = preferences.isPremiumSubscribed,
          )
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = CircleShape,
          ) {
            Text(
              text = wallpaper.mood.label,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = wallpaper.title,
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
          )
          Text(
            text = "Created by ${wallpaper.creator} · ${wallpaper.durationSeconds}s seamless loop",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (hasAccess) {
          Button(
            onClick = onOpenApply,
            shape = RoundedCornerShape(18.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("detail_apply_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Wallpaper,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Apply to Android Device", style = MaterialTheme.typography.titleMedium)
          }
        } else {
          Button(
            onClick = onOpenUnlockCheckout,
            shape = RoundedCornerShape(18.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("detail_unlock_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.LockOpen,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Unlock Scene · ${wallpaper.oneTimePriceLabel}", style = MaterialTheme.typography.titleMedium)
          }

          TextButton(
            onClick = onOpenSubscriptionCheckout,
            modifier = Modifier.align(Alignment.CenterHorizontally).testTag("detail_subscribe_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Or unlock all scenes with Luma+ Pass (DEMO)")
          }
        }

        OutlinedButton(
          onClick = onOpenPhonePreview,
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("detail_preview_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.PhoneAndroid,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Full-Screen Phone Preview", style = MaterialTheme.typography.titleMedium)
        }

        Text(
          text = wallpaper.description,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )

        // Palette & Scene spec card
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainer,
          shape = RoundedCornerShape(20.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Color Palette", style = MaterialTheme.typography.labelLarge)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                wallpaper.paletteColors.forEach { argb ->
                  Box(
                    modifier =
                      Modifier.size(22.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                  )
                }
              }
            }
            Text(
              text =
                "Scene contract: ${wallpaper.riveArtboardName} (${wallpaper.riveStateMachineName}) · Rive v2 pending, Compose Canvas fallback active",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Spacer(modifier = Modifier.height(84.dp))
      }
    }

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .align(Alignment.TopCenter)
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("detail_back_button"),
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.55f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back to wallpapers",
            tint = Color.White,
          )
        }
      }

      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier.testTag("detail_favorite_button"),
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.55f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription =
              if (isFavorite) "Remove from favorites" else "Add to favorites",
            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else Color.White,
          )
        }
      }
    }
  }
}
