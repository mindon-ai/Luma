package com.example.model

enum class Mood(val label: String) {
  ALL("All"),
  CALM("Calm"),
  NATURE("Nature"),
  NEON("Neon"),
  ABSTRACT("Abstract"),
  SPACE("Space"),
}

enum class AccessTier(val label: String) {
  FREE("Free"),
  PREMIUM("Premium"),
}

enum class SceneMotionStyle {
  AURORA_DRIFT,
  LIQUID_SILK,
  NEON_PRISM,
  ORBITAL_COSMOS,
  BOTANICAL_GLOW,
  SOLAR_FLARE,
  DEEP_CURRENT,
  GEOMETRIC_PULSE,
  ZEN_HORIZON,
  STARLIGHT_NEBULA,
}

data class WallpaperItem(
  val id: String,
  val title: String,
  val creator: String,
  val mood: Mood,
  val accessTier: AccessTier,
  val oneTimePriceLabel: String,
  val description: String,
  val paletteColors: List<Long>,
  val sceneStyle: SceneMotionStyle,
  val riveArtboardName: String,
  val riveStateMachineName: String,
  val isFeatured: Boolean = false,
  val durationSeconds: Int = 12,
)

enum class ClockStyle(val label: String) {
  EDITORIAL("Editorial"),
  BOLD_STACK("Bold"),
  MINIMAL_MONO("Mono"),
}

enum class AnimationQuality(val label: String, val subtitle: String, val fpsTarget: Int) {
  BATTERY_SAVER("Battery Saver", "30 fps · Low power", 30),
  BALANCED("Balanced", "60 fps · Smooth", 60),
  ULTRA("Ultra Motion", "120 fps · Fluid", 120),
}

enum class AppThemeMode(val label: String) {
  WARM_OBSIDIAN("Warm Obsidian"),
  PURE_PITCH("Pure Pitch"),
  SYSTEM_DARK("System Adaptive"),
}

enum class ApplyTarget(val label: String, val detail: String) {
  HOME_SCREEN("Home screen", "Apply live motion behind your app icons and widgets"),
  LOCK_SCREEN("Lock screen", "Show animated artwork on lock screen if your Android launcher supports it"),
  BOTH("Home & Lock", "Hand off to Android's system wallpaper picker to set both where supported"),
}

data class UserPreferencesState(
  val isLoaded: Boolean = false,
  val onboardingCompleted: Boolean = false,
  val favoriteIds: Set<String> = emptySet(),
  val unlockedWallpaperIds: Set<String> = emptySet(),
  val isPremiumSubscribed: Boolean = false,
  val activeWallpaperId: String = "solstice_veil",
  val previewClockStyle: ClockStyle = ClockStyle.EDITORIAL,
  val previewShowIcons: Boolean = true,
  val previewBrightness: Float = 0.92f,
  val animationQuality: AnimationQuality = AnimationQuality.BALANCED,
  val themeMode: AppThemeMode = AppThemeMode.WARM_OBSIDIAN,
  val notificationsEnabled: Boolean = true,
  val preferRiveRenderer: Boolean = true,
) {
  fun hasAccess(wallpaper: WallpaperItem): Boolean {
    return wallpaper.accessTier == AccessTier.FREE ||
      isPremiumSubscribed ||
      unlockedWallpaperIds.contains(wallpaper.id)
  }
}
