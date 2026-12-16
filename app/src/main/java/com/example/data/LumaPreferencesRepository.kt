package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AnimationQuality
import com.example.model.AppThemeMode
import com.example.model.ClockStyle
import com.example.model.UserPreferencesState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.lumaDataStore: DataStore<Preferences> by preferencesDataStore(name = "luma_preferences")

class LumaPreferencesRepository(private val dataStore: DataStore<Preferences>) {

  private object Keys {
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
    val UNLOCKED_IDS = stringSetPreferencesKey("unlocked_wallpaper_ids")
    val IS_PREMIUM_SUBSCRIBED = booleanPreferencesKey("is_premium_subscribed")
    val ACTIVE_WALLPAPER_ID = stringPreferencesKey("active_wallpaper_id")
    val PREVIEW_CLOCK_STYLE = stringPreferencesKey("preview_clock_style")
    val PREVIEW_SHOW_ICONS = booleanPreferencesKey("preview_show_icons")
    val PREVIEW_BRIGHTNESS = floatPreferencesKey("preview_brightness")
    val ANIMATION_QUALITY = stringPreferencesKey("animation_quality")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val PREFER_RIVE_RENDERER = booleanPreferencesKey("prefer_rive_renderer")
  }

  val userPreferencesFlow: Flow<UserPreferencesState> =
    dataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(androidx.datastore.preferences.core.emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
        UserPreferencesState(
          isLoaded = true,
          onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
          favoriteIds = prefs[Keys.FAVORITE_IDS] ?: emptySet(),
          unlockedWallpaperIds = prefs[Keys.UNLOCKED_IDS] ?: emptySet(),
          isPremiumSubscribed = prefs[Keys.IS_PREMIUM_SUBSCRIBED] ?: false,
          activeWallpaperId = prefs[Keys.ACTIVE_WALLPAPER_ID] ?: WallpaperCatalog.items.first().id,
          previewClockStyle =
            prefs[Keys.PREVIEW_CLOCK_STYLE]?.let { name ->
              ClockStyle.entries.firstOrNull { it.name == name }
            } ?: ClockStyle.EDITORIAL,
          previewShowIcons = prefs[Keys.PREVIEW_SHOW_ICONS] ?: true,
          previewBrightness = (prefs[Keys.PREVIEW_BRIGHTNESS] ?: 0.92f).coerceIn(0.35f, 1.0f),
          animationQuality =
            prefs[Keys.ANIMATION_QUALITY]?.let { name ->
              AnimationQuality.entries.firstOrNull { it.name == name }
            } ?: AnimationQuality.BALANCED,
          themeMode =
            prefs[Keys.THEME_MODE]?.let { name ->
              AppThemeMode.entries.firstOrNull { it.name == name }
            } ?: AppThemeMode.WARM_OBSIDIAN,
          notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
          preferRiveRenderer = prefs[Keys.PREFER_RIVE_RENDERER] ?: true,
        )
      }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
  }

  suspend fun toggleFavorite(wallpaperId: String) {
    dataStore.edit { prefs ->
      val current = prefs[Keys.FAVORITE_IDS] ?: emptySet()
      prefs[Keys.FAVORITE_IDS] =
        if (wallpaperId in current) current - wallpaperId else current + wallpaperId
    }
  }

  suspend fun unlockWallpaperDemo(wallpaperId: String) {
    dataStore.edit { prefs ->
      val current = prefs[Keys.UNLOCKED_IDS] ?: emptySet()
      prefs[Keys.UNLOCKED_IDS] = current + wallpaperId
    }
  }

  suspend fun setDemoSubscription(subscribed: Boolean) {
    dataStore.edit { it[Keys.IS_PREMIUM_SUBSCRIBED] = subscribed }
  }

  suspend fun resetDemoEntitlements() {
    dataStore.edit { prefs ->
      prefs[Keys.IS_PREMIUM_SUBSCRIBED] = false
      prefs[Keys.UNLOCKED_IDS] = emptySet()
    }
  }

  suspend fun setActiveWallpaperId(wallpaperId: String) {
    dataStore.edit { it[Keys.ACTIVE_WALLPAPER_ID] = wallpaperId }
  }

  suspend fun setPreviewClockStyle(style: ClockStyle) {
    dataStore.edit { it[Keys.PREVIEW_CLOCK_STYLE] = style.name }
  }

  suspend fun setPreviewShowIcons(showIcons: Boolean) {
    dataStore.edit { it[Keys.PREVIEW_SHOW_ICONS] = showIcons }
  }

  suspend fun setPreviewBrightness(brightness: Float) {
    dataStore.edit { it[Keys.PREVIEW_BRIGHTNESS] = brightness.coerceIn(0.35f, 1.0f) }
  }

  suspend fun setAnimationQuality(quality: AnimationQuality) {
    dataStore.edit { it[Keys.ANIMATION_QUALITY] = quality.name }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setNotificationsEnabled(enabled: Boolean) {
    dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
  }

  suspend fun setPreferRiveRenderer(prefer: Boolean) {
    dataStore.edit { it[Keys.PREFER_RIVE_RENDERER] = prefer }
  }
}
