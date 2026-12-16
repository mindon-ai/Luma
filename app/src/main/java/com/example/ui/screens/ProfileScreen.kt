package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.AnimationQuality
import com.example.model.AppThemeMode
import com.example.model.UserPreferencesState
import com.example.scene.LumaSceneManager
import com.example.ui.theme.LumaMintContainer
import com.example.ui.theme.LumaMintFree

@Composable
fun ProfileScreen(
  preferences: UserPreferencesState,
  onSelectThemeMode: (AppThemeMode) -> Unit,
  onSelectAnimationQuality: (AnimationQuality) -> Unit,
  onToggleNotifications: (Boolean) -> Unit,
  onTogglePreferRive: (Boolean) -> Unit,
  onOpenSubscriptionCheckout: () -> Unit,
  onResetDemoEntitlements: () -> Unit,
  onReplayOnboarding: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val riveStatus = remember(context) { LumaSceneManager.inspectRiveStatus(context) }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Column {
        Text(
          text = "STUDIO PREFERENCES",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "Profile",
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.semantics { heading() },
        )
      }

      // Demo Profile Card
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
      ) {
        Row(
          modifier = Modifier.padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Box(
            modifier =
              Modifier.size(56.dp)
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                  )
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Person,
              contentDescription = "Demo profile avatar",
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(28.dp),
            )
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Maya Lin · Demo Profile", style = MaterialTheme.typography.titleLarge)
            Text(
              text = "${preferences.favoriteIds.size} favorites · ${preferences.unlockedWallpaperIds.size} unlocked scenes",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Demo Subscription Status Card
      Surface(
        color =
          if (preferences.isPremiumSubscribed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(
              1.dp,
              if (preferences.isPremiumSubscribed) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
              else MaterialTheme.colorScheme.outlineVariant,
              RoundedCornerShape(24.dp),
            )
            .testTag("profile_subscription_card"),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text =
                  if (preferences.isPremiumSubscribed) "Luma+ Pass (DEMO Active)"
                  else "Free Studio Tier",
                style = MaterialTheme.typography.titleMedium,
              )
            }

            Surface(
              color = if (preferences.isPremiumSubscribed) LumaMintContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
              shape = CircleShape,
            ) {
              Text(
                text = if (preferences.isPremiumSubscribed) "ACTIVE" else "DEMO",
                style = MaterialTheme.typography.labelSmall,
                color = if (preferences.isPremiumSubscribed) LumaMintFree else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Text(
            text =
              if (preferences.isPremiumSubscribed)
                "All Premium animated wallpapers are unlocked locally in Demo Mode. No real billing or subscription exists."
              else
                "Upgrade with simulated DEMO ONLY checkout to test Premium unlocks without real payment or Google Play Billing.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!preferences.isPremiumSubscribed) {
              Button(
                onClick = onOpenSubscriptionCheckout,
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                modifier = Modifier.weight(1f).testTag("profile_subscribe_button"),
              ) {
                Text("Start Luma+ (DEMO)")
              }
            }

            if (preferences.isPremiumSubscribed || preferences.unlockedWallpaperIds.isNotEmpty()) {
              OutlinedButton(
                onClick = onResetDemoEntitlements,
                modifier = Modifier.weight(1f).testTag("profile_reset_demo_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.RestartAlt,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset Demo State")
              }
            }
          }
        }
      }

      // Display & Motion Preferences
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("Surface Theme", style = MaterialTheme.typography.titleMedium)
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AppThemeMode.entries.forEach { mode ->
              FilterChip(
                selected = preferences.themeMode == mode,
                onClick = { onSelectThemeMode(mode) },
                label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                modifier = Modifier.weight(1f).testTag("theme_mode_${mode.name.lowercase()}"),
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.Animation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("Animation Quality", style = MaterialTheme.typography.titleMedium)
          }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AnimationQuality.entries.forEach { quality ->
              val selected = preferences.animationQuality == quality
              Surface(
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                  else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(14.dp),
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectAnimationQuality(quality) }
                    .testTag("quality_option_${quality.name.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(quality.label, style = MaterialTheme.typography.titleMedium)
                  Text(
                    quality.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color =
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Column {
                Text("New Scene Drops", style = MaterialTheme.typography.titleMedium)
                Text(
                  "Local reminder preference for weekly motion packs",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Switch(
              checked = preferences.notificationsEnabled,
              onCheckedChange = onToggleNotifications,
              modifier = Modifier.testTag("profile_notifications_toggle"),
            )
          }
        }
      }

      // Rive Integration Status Card
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            .testTag("profile_rive_status_card"),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Rive Scene Engine", style = MaterialTheme.typography.titleMedium)
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              shape = CircleShape,
            ) {
              Text(
                text =
                  if (riveStatus.isRiveRenderingActive) "RIVE ACTIVE"
                  else "RIVE PENDING · FALLBACK ACTIVE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          Text(
            text = riveStatus.statusSummary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Expected v2 source: ${riveStatus.expectedExternalPath}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Android asset target: ${riveStatus.targetAndroidAssetPath}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Prefer .riv once v2 export & Rive renderer are wired",
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.weight(1f),
            )
            Switch(
              checked = preferences.preferRiveRenderer,
              onCheckedChange = onTogglePreferRive,
              modifier = Modifier.testTag("profile_rive_toggle"),
            )
          }
        }
      }

      // Privacy & About + Replay Onboarding
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("Privacy & About Luma", style = MaterialTheme.typography.titleMedium)
          }
          Text(
            text =
              "All favorites, demo unlocks, and preview preferences are persisted locally on your device via Jetpack DataStore. No analytics, payment details, or personal data leave the app.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(
            onClick = onReplayOnboarding,
            modifier = Modifier.testTag("profile_replay_onboarding_button"),
          ) {
            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Replay First-Launch Onboarding")
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
