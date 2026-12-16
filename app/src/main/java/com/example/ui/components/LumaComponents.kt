package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccessTier
import com.example.model.AnimationQuality
import com.example.model.ApplyTarget
import com.example.model.WallpaperItem
import com.example.scene.LumaSceneManager
import com.example.scene.SceneInteractionState
import com.example.scene.toSceneDestination
import com.example.ui.DemoCheckoutTarget
import com.example.ui.theme.LumaMintContainer
import com.example.ui.theme.LumaMintFree
import com.example.wallpaper.ApplyHandoffOutcome
import com.example.wallpaper.LiveWallpaperCapability
import com.example.wallpaper.PickerLaunchMode

@Composable
fun AccessBadge(
  wallpaper: WallpaperItem,
  isUnlocked: Boolean,
  isSubscribed: Boolean,
  modifier: Modifier = Modifier,
) {
  val (label, bg, fg, icon) =
    when {
      wallpaper.accessTier == AccessTier.FREE ->
        Quad("FREE", LumaMintContainer, LumaMintFree, null)
      isSubscribed ->
        Quad("LUMA+", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Icons.Rounded.AutoAwesome)
      isUnlocked ->
        Quad("UNLOCKED", LumaMintContainer, LumaMintFree, Icons.Rounded.LockOpen)
      else ->
        Quad("PREMIUM", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Icons.Rounded.Lock)
    }

  Surface(
    color = bg.copy(alpha = 0.92f),
    shape = CircleShape,
    modifier = modifier.border(1.dp, fg.copy(alpha = 0.35f), CircleShape),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = fg,
          modifier = Modifier.size(11.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
      )
    }
  }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun WallpaperCard(
  wallpaper: WallpaperItem,
  isFavorite: Boolean,
  isUnlocked: Boolean,
  isSubscribed: Boolean,
  animationQuality: AnimationQuality,
  preferRiveIfReady: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
  aspectRatio: Float = 0.72f,
  cardTestTag: String = "wallpaper_card_${wallpaper.id}",
) {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier =
      modifier
        .fillMaxWidth()
        .aspectRatio(aspectRatio)
        .clip(RoundedCornerShape(24.dp))
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
        .clickable(onClick = onClick)
        .testTag(cardTestTag),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      LumaSceneManager.RenderArtwork(
        wallpaper = wallpaper,
        interaction = SceneInteractionState(quality = animationQuality),
        preferRiveIfReady = preferRiveIfReady,
        modifier = Modifier.fillMaxSize(),
      )

      Box(
        modifier =
          Modifier.fillMaxSize().background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.Black.copy(alpha = 0.25f),
                  Color.Transparent,
                  Color(0xFF0E0D12).copy(alpha = 0.88f),
                )
            )
          )
      )

      Row(
        modifier = Modifier.fillMaxWidth().padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AccessBadge(
          wallpaper = wallpaper,
          isUnlocked = isUnlocked,
          isSubscribed = isSubscribed,
        )

        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier.testTag("favorite_toggle_${wallpaper.id}"),
        ) {
          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription =
                if (isFavorite) "Remove ${wallpaper.title} from favorites"
                else "Save ${wallpaper.title} to favorites",
              tint = if (isFavorite) MaterialTheme.colorScheme.secondary else Color.White,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = wallpaper.mood.label.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = wallpaper.title,
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = wallpaper.creator,
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.78f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoCheckoutSheet(
  target: DemoCheckoutTarget,
  onSwitchToSubscription: () -> Unit,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp)
          .testTag("demo_checkout_sheet"),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = CircleShape,
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f), CircleShape),
      ) {
        Text(
          text = "DEMO ONLY · SIMULATED CHECKOUT",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }

      when (target) {
        is DemoCheckoutTarget.SingleWallpaper -> {
          Text(
            text = "Unlock \"${target.wallpaper.title}\"",
            style = MaterialTheme.typography.headlineMedium,
          )
          Text(
            text =
              "Simulated one-time unlock (${target.wallpaper.oneTimePriceLabel}). Stored locally on this device only—no Google Play Billing, no network call, and no real charge.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Or try Luma+ Catalogue Pass", style = MaterialTheme.typography.titleMedium)
                Text(
                  "Unlock all current & future Premium scenes in demo mode",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              TextButton(
                onClick = onSwitchToSubscription,
                modifier = Modifier.testTag("checkout_switch_to_pass"),
              ) {
                Text("View Pass")
              }
            }
          }
        }

        DemoCheckoutTarget.PremiumCatalogueSubscription -> {
          Text(
            text = "Luma+ Catalogue Pass (DEMO)",
            style = MaterialTheme.typography.headlineMedium,
          )
          Text(
            text =
              "Simulated $3.99/mo catalogue pass that unlocks all Premium wallpapers locally so you can test the full Library and Apply experience. Completely reversible in Profile settings.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "No payment method is collected. You can reset demo unlocks and subscription status anytime from Profile.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).height(50.dp).testTag("checkout_cancel_button"),
        ) {
          Text("Cancel")
        }
        Button(
          onClick = onConfirm,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.weight(1f).height(50.dp).testTag("checkout_confirm_button"),
        ) {
          Text(
            if (target is DemoCheckoutTarget.SingleWallpaper) "Confirm Demo Unlock"
            else "Start Demo Pass"
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyWallpaperSheet(
  wallpaper: WallpaperItem,
  selectedTarget: ApplyTarget,
  capability: LiveWallpaperCapability,
  outcome: ApplyHandoffOutcome,
  isPreparingHandoff: Boolean = false,
  animationQuality: AnimationQuality,
  preferRiveIfReady: Boolean,
  onSelectTarget: (ApplyTarget) -> Unit,
  onLaunchPicker: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp)
          .testTag("apply_wallpaper_sheet"),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier =
            Modifier.size(width = 58.dp, height = 84.dp)
              .clip(RoundedCornerShape(14.dp))
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
        ) {
          LumaSceneManager.RenderArtwork(
            wallpaper = wallpaper,
            interaction =
              SceneInteractionState(
                destination = selectedTarget.toSceneDestination(),
                quality = animationQuality,
              ),
            preferRiveIfReady = preferRiveIfReady,
            modifier = Modifier.fillMaxSize(),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Apply \"${wallpaper.title}\"",
            style = MaterialTheme.typography.headlineMedium,
          )
          Text(
            text = "Android Native Live Wallpaper Handoff",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Text(
        text = "Preferred placement",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ApplyTarget.entries.forEach { target ->
          val selected = target == selectedTarget
          Surface(
            color =
              if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
              else MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(16.dp),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(
                  1.dp,
                  if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                  RoundedCornerShape(16.dp),
                )
                .clickable { onSelectTarget(target) }
                .testTag("apply_target_${target.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = selected,
                onClick = { onSelectTarget(target) },
              )
              Spacer(modifier = Modifier.width(6.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(target.label, style = MaterialTheme.typography.titleMedium)
                Text(
                  target.detail,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "How Android applies live wallpapers",
            style = MaterialTheme.typography.labelLarge,
          )
          Text(
            text =
              "${capability.summary} Note: Android's system wallpaper picker decides whether Lock screen can be set independently or paired with Home screen on your device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      when (outcome) {
        is ApplyHandoffOutcome.PickerReturnedOk -> {
          val isGlobalChooser = outcome.launchMode == PickerLaunchMode.GLOBAL_CHOOSER
          OutcomeBanner(
            icon = Icons.Rounded.CheckCircle,
            containerColor = LumaMintContainer,
            contentColor = LumaMintFree,
            title =
              if (isGlobalChooser) "Android live wallpaper chooser returned OK"
              else "Android wallpaper preview returned OK",
            message =
              if (isGlobalChooser) {
                "Android's global live wallpaper chooser returned successfully, and \"${wallpaper.title}\" was saved for Luma Live Studio. Because the global chooser lists all installed live wallpapers, Android does not confirm whether \"Luma Live Studio\" or Home/Lock placement was chosen—check your device wallpaper to verify."
              } else {
                "The targeted wallpaper preview returned successfully, and \"${wallpaper.title}\" was saved for Luma Live Studio. Android does not report whether Home screen, Lock screen, or both was chosen (you requested ${outcome.requestedTarget.label})—check your device wallpaper to verify."
              },
            tag = "apply_outcome_confirmed",
          )
        }
        is ApplyHandoffOutcome.PickerCancelledByUser -> {
          val isGlobalChooser = outcome.launchMode == PickerLaunchMode.GLOBAL_CHOOSER
          OutcomeBanner(
            icon = Icons.Rounded.Info,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface,
            title = "Picker closed without confirming",
            message =
              if (isGlobalChooser) {
                "You exited Android's live wallpaper chooser without returning a confirmation. Check your device wallpaper if you already changed it inside the chooser."
              } else {
                "You exited Android's wallpaper preview before confirming, so your device wallpaper was not changed."
              },
            tag = "apply_outcome_cancelled",
          )
        }
        is ApplyHandoffOutcome.UnsupportedOrBlocked -> {
          OutcomeBanner(
            icon = Icons.Rounded.ErrorOutline,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.error,
            title = "Live wallpaper handoff unavailable",
            message = "${outcome.reason} ${outcome.actionableHint}",
            tag = "apply_outcome_unsupported",
          )
        }
        ApplyHandoffOutcome.Idle -> Unit
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(0.85f).height(52.dp).testTag("apply_close_button"),
        ) {
          Text("Close")
        }
        Button(
          onClick = onLaunchPicker,
          enabled = !isPreparingHandoff,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.weight(1.4f).height(52.dp).testTag("apply_handoff_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Wallpaper,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(if (isPreparingHandoff) "Saving Scene…" else "Open System Picker")
        }
      }
    }
  }
}

@Composable
private fun OutcomeBanner(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  containerColor: Color,
  contentColor: Color,
  title: String,
  message: String,
  tag: String,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(16.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, contentColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        .testTag(tag),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = contentColor)
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}
