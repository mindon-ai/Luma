package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.WallpaperCatalog
import com.example.model.AccessTier
import com.example.model.UserPreferencesState
import com.example.ui.LibraryFilter
import com.example.ui.components.WallpaperCard

@Composable
fun LibraryScreen(
  preferences: UserPreferencesState,
  selectedFilter: LibraryFilter,
  onSelectFilter: (LibraryFilter) -> Unit,
  onOpenWallpaper: (String) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onNavigateToDiscover: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val unlockedCatalogItems =
    remember(preferences.unlockedWallpaperIds, preferences.isPremiumSubscribed) {
      WallpaperCatalog.items.filter { item ->
        item.id in preferences.unlockedWallpaperIds ||
          (preferences.isPremiumSubscribed && item.accessTier == AccessTier.PREMIUM)
      }
    }

  val displayedItems =
    remember(selectedFilter, preferences.favoriteIds, unlockedCatalogItems) {
      when (selectedFilter) {
        LibraryFilter.ALL_SAVED -> {
          val savedIds = preferences.favoriteIds + unlockedCatalogItems.map { it.id }.toSet()
          WallpaperCatalog.items.filter { it.id in savedIds }
        }
        LibraryFilter.FAVORITES -> WallpaperCatalog.items.filter { it.id in preferences.favoriteIds }
        LibraryFilter.UNLOCKED -> unlockedCatalogItems
      }
    }

  Column(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column {
        Text(
          text = "YOUR COLLECTION",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "Library",
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.semantics { heading() },
        )
      }

      if (preferences.isPremiumSubscribed) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
          shape = RoundedCornerShape(16.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Luma+ Pass (DEMO) active — all Premium scenes are unlocked.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(LibraryFilter.entries) { filter ->
          val selected = filter == selectedFilter
          FilterChip(
            selected = selected,
            onClick = { onSelectFilter(filter) },
            label = { Text(filter.label, style = MaterialTheme.typography.labelLarge) },
            shape = CircleShape,
            colors =
              FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.testTag("library_filter_${filter.name.lowercase()}"),
          )
        }
      }
    }

    if (displayedItems.isEmpty()) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("library_empty_state"),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.CollectionsBookmark,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(28.dp),
            )
          }
          Text(
            text =
              when (selectedFilter) {
                LibraryFilter.ALL_SAVED -> "Your Luma library is empty"
                LibraryFilter.FAVORITES -> "No favorited wallpapers yet"
                LibraryFilter.UNLOCKED -> "No unlocked premium scenes yet"
              },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text =
              when (selectedFilter) {
                LibraryFilter.ALL_SAVED ->
                  "Tap the heart icon on any wallpaper in Discover or unlock a Premium scene in demo mode to keep it here."
                LibraryFilter.FAVORITES ->
                  "Heart any animated wallpaper in Discover or Detail to pin it to your Favorites."
                LibraryFilter.UNLOCKED ->
                  "Try a simulated one-time unlock or Luma+ Pass (DEMO) on any Premium wallpaper."
              },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = onNavigateToDiscover,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.height(48.dp).testTag("library_browse_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Explore,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Explore Discover")
          }
        }
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().testTag("library_grid"),
      ) {
        items(displayedItems, key = { it.id }) { wallpaper ->
          WallpaperCard(
            wallpaper = wallpaper,
            isFavorite = wallpaper.id in preferences.favoriteIds,
            isUnlocked = wallpaper.id in preferences.unlockedWallpaperIds,
            isSubscribed = preferences.isPremiumSubscribed,
            animationQuality = preferences.animationQuality,
            preferRiveIfReady = preferences.preferRiveRenderer,
            onClick = { onOpenWallpaper(wallpaper.id) },
            onToggleFavorite = { onToggleFavorite(wallpaper.id) },
          )
        }
      }
    }
  }
}
