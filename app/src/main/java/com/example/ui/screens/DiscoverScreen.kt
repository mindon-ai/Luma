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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.Mood
import com.example.model.UserPreferencesState
import com.example.model.WallpaperItem
import com.example.ui.CatalogUiState
import com.example.ui.components.WallpaperCard

@Composable
fun DiscoverScreen(
  catalogState: CatalogUiState,
  filteredWallpapers: List<WallpaperItem>,
  searchQuery: String,
  selectedMood: Mood,
  preferences: UserPreferencesState,
  onSearchChange: (String) -> Unit,
  onMoodSelected: (Mood) -> Unit,
  onClearFilters: () -> Unit,
  onRefreshCatalog: () -> Unit,
  onOpenWallpaper: (String) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onOpenPassCheckout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    // Header + Search + Mood filter bar
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "LUMA STUDIO",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Discover",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (!preferences.isPremiumSubscribed) {
            Surface(
              onClick = onOpenPassCheckout,
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = CircleShape,
              modifier =
                Modifier.border(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    CircleShape,
                  )
                  .testTag("discover_lumaplus_pill"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Luma+ Demo",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }

          IconButton(
            onClick = onRefreshCatalog,
            modifier = Modifier.testTag("discover_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "Refresh curated catalog",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        placeholder = {
          Text("Search moods, titles, or creators…", style = MaterialTheme.typography.bodyLarge)
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchChange("") },
              modifier = Modifier.testTag("discover_search_clear"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Clear search query",
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
        modifier = Modifier.fillMaxWidth().testTag("discover_search_field"),
      )

      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(Mood.entries) { mood ->
          val selected = mood == selectedMood
          FilterChip(
            selected = selected,
            onClick = { onMoodSelected(mood) },
            label = { Text(mood.label, style = MaterialTheme.typography.labelLarge) },
            shape = CircleShape,
            colors =
              FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            border =
              FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.testTag("mood_chip_${mood.name.lowercase()}"),
          )
        }
      }
    }

    when (catalogState) {
      CatalogUiState.Loading -> {
        DiscoverLoadingState(modifier = Modifier.fillMaxSize())
      }

      is CatalogUiState.Error -> {
        DiscoverErrorState(
          message = catalogState.message,
          onRetry = onRefreshCatalog,
          modifier = Modifier.fillMaxSize(),
        )
      }

      is CatalogUiState.Ready -> {
        if (filteredWallpapers.isEmpty()) {
          DiscoverEmptyState(
            searchQuery = searchQuery,
            selectedMood = selectedMood,
            onClearFilters = onClearFilters,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          val featured = filteredWallpapers.filter { it.isFeatured }
          val showFeaturedRow = searchQuery.isBlank() && selectedMood == Mood.ALL && featured.isNotEmpty()

          LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize().testTag("discover_grid"),
          ) {
            if (showFeaturedRow) {
              item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "Featured Motion",
                      style = MaterialTheme.typography.titleLarge,
                      color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                      text = "Interactive scenes",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(featured, key = { "featured_${it.id}" }) { item ->
                      WallpaperCard(
                        wallpaper = item,
                        isFavorite = item.id in preferences.favoriteIds,
                        isUnlocked = item.id in preferences.unlockedWallpaperIds,
                        isSubscribed = preferences.isPremiumSubscribed,
                        animationQuality = preferences.animationQuality,
                        preferRiveIfReady = preferences.preferRiveRenderer,
                        onClick = { onOpenWallpaper(item.id) },
                        onToggleFavorite = { onToggleFavorite(item.id) },
                        modifier = Modifier.width(220.dp),
                        aspectRatio = 0.85f,
                        cardTestTag = "featured_card_${item.id}",
                      )
                    }
                  }
                }
              }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(top = if (showFeaturedRow) 8.dp else 0.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text =
                    if (selectedMood == Mood.ALL && searchQuery.isBlank()) "All Wallpapers"
                    else "Filtered Results",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                  text = "${filteredWallpapers.size} scenes",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.testTag("discover_result_count"),
                )
              }
            }

            items(filteredWallpapers, key = { it.id }) { wallpaper ->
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
  }
}

@Composable
private fun DiscoverLoadingState(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.padding(20.dp).testTag("discover_loading_state"),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text("Refreshing curated scenes…", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      repeat(2) {
        Box(
          modifier =
            Modifier.weight(1f)
              .height(220.dp)
              .clip(RoundedCornerShape(24.dp))
              .background(MaterialTheme.colorScheme.surfaceContainer)
        )
      }
    }
  }
}

@Composable
private fun DiscoverEmptyState(
  searchQuery: String,
  selectedMood: Mood,
  onClearFilters: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .verticalScroll(rememberScrollState())
        .padding(20.dp)
        .testTag("discover_empty_state"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier.size(52.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.SearchOff,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(26.dp),
        )
      }
      Text(
        text = "No matching wallpapers",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text =
          buildString {
            append("Nothing matched ")
            if (searchQuery.isNotBlank()) append("\"$searchQuery\" ")
            if (selectedMood != Mood.ALL) append("in ${selectedMood.label} mood")
            append(". Try another mood or reset your filters.")
          },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      OutlinedButton(
        onClick = onClearFilters,
        modifier = Modifier.height(48.dp).testTag("discover_clear_filters_button"),
      ) {
        Text("Reset Filters")
      }
    }
  }
}

@Composable
private fun DiscoverErrorState(
  message: String,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .verticalScroll(rememberScrollState())
        .padding(20.dp)
        .testTag("discover_error_state"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.ErrorOutline,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(40.dp),
      )
      Text("Catalog unavailable", style = MaterialTheme.typography.titleLarge)
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Button(onClick = onRetry, modifier = Modifier.height(48.dp)) { Text("Restore Catalog") }
    }
  }
}
