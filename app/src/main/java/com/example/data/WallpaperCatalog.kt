package com.example.data

import com.example.model.AccessTier
import com.example.model.Mood
import com.example.model.SceneMotionStyle
import com.example.model.WallpaperItem

object WallpaperCatalog {
  val items: List<WallpaperItem> =
    listOf(
      WallpaperItem(
        id = "solstice_veil",
        title = "Solstice Veil",
        creator = "Maren Lindqvist",
        mood = Mood.CALM,
        accessTier = AccessTier.FREE,
        oneTimePriceLabel = "Free",
        description =
          "Slow-breathing amber dusk ribbons drifting across warm volcanic slate. Designed to frame home-screen widgets without visual noise.",
        paletteColors = listOf(0xFF141016, 0xFF5D2A3A, 0xFFE88D4F, 0xFFF7C97E),
        sceneStyle = SceneMotionStyle.AURORA_DRIFT,
        riveArtboardName = "solstice_veil",
        riveStateMachineName = "AmbientLoop",
        isFeatured = true,
        durationSeconds = 16,
      ),
      WallpaperItem(
        id = "velvet_prism",
        title = "Velvet Prism",
        creator = "Kaelen Voss",
        mood = Mood.NEON,
        accessTier = AccessTier.PREMIUM,
        oneTimePriceLabel = "$1.99 DEMO",
        description =
          "Refracted magenta and cyan light beams gliding along glass bevels. Responds to touch tilt with luminous edge highlights.",
        paletteColors = listOf(0xFF0D0A18, 0xFF3E1866, 0xFFFF3D8B, 0xFF38E8FF),
        sceneStyle = SceneMotionStyle.NEON_PRISM,
        riveArtboardName = "velvet_prism",
        riveStateMachineName = "InteractivePrism",
        isFeatured = true,
        durationSeconds = 10,
      ),
      WallpaperItem(
        id = "moss_bioluminescence",
        title = "Fern Canopy",
        creator = "Sora Takahashi",
        mood = Mood.NATURE,
        accessTier = AccessTier.FREE,
        oneTimePriceLabel = "Free",
        description =
          "Deep rainforest emerald swells lit by drifting golden spores and soft mist currents that calm late-night screen checks.",
        paletteColors = listOf(0xFF0A1410, 0xFF14382B, 0xFF2EA876, 0xFFCBE888),
        sceneStyle = SceneMotionStyle.BOTANICAL_GLOW,
        riveArtboardName = "fern_canopy",
        riveStateMachineName = "SporeDrift",
        isFeatured = false,
        durationSeconds = 14,
      ),
      WallpaperItem(
        id = "kepler_halo",
        title = "Kepler Halo",
        creator = "Avery Okafor",
        mood = Mood.SPACE,
        accessTier = AccessTier.PREMIUM,
        oneTimePriceLabel = "$2.49 DEMO",
        description =
          "A gravitational eclipse with orbiting stardust rings and warm coronal bloom rotating smoothly over deep obsidian space.",
        paletteColors = listOf(0xFF090A12, 0xFF25244F, 0xFF7B5CFF, 0xFFFFB469),
        sceneStyle = SceneMotionStyle.ORBITAL_COSMOS,
        riveArtboardName = "kepler_halo",
        riveStateMachineName = "OrbitalMotion",
        isFeatured = true,
        durationSeconds = 18,
      ),
      WallpaperItem(
        id = "silk_meridian",
        title = "Silk Meridian",
        creator = "Elena Rostova",
        mood = Mood.ABSTRACT,
        accessTier = AccessTier.FREE,
        oneTimePriceLabel = "Free",
        description =
          "Layered liquid silk folds shifting from warm terracotta to muted plum with ultra-gentle parallax responsiveness.",
        paletteColors = listOf(0xFF161013, 0xFF4A2535, 0xFFC85D53, 0xFFF2B183),
        sceneStyle = SceneMotionStyle.LIQUID_SILK,
        riveArtboardName = "silk_meridian",
        riveStateMachineName = "SilkFlow",
        isFeatured = false,
        durationSeconds = 12,
      ),
      WallpaperItem(
        id = "abyssal_tide",
        title = "Abyssal Tide",
        creator = "Noah Navarro",
        mood = Mood.NATURE,
        accessTier = AccessTier.PREMIUM,
        oneTimePriceLabel = "$1.99 DEMO",
        description =
          "Moonlit ocean caustics pulsing beneath indigo swells, bringing fluid depth and serene rhythm to OLED displays.",
        paletteColors = listOf(0xFF07111A, 0xFF123652, 0xFF2386A8, 0xFF8EE3F5),
        sceneStyle = SceneMotionStyle.DEEP_CURRENT,
        riveArtboardName = "abyssal_tide",
        riveStateMachineName = "TideCycle",
        isFeatured = false,
        durationSeconds = 15,
      ),
      WallpaperItem(
        id = "cyber_lattice",
        title = "Cyber Lattice",
        creator = "Kaelen Voss",
        mood = Mood.NEON,
        accessTier = AccessTier.FREE,
        oneTimePriceLabel = "Free",
        description =
          "Electric lime and violet kinetic waves pulsing through dark carbon space—built for high-contrast app icon legibility.",
        paletteColors = listOf(0xFF0D0D12, 0xFF291D54, 0xFF8C52FF, 0xFFB8FF4F),
        sceneStyle = SceneMotionStyle.GEOMETRIC_PULSE,
        riveArtboardName = "cyber_lattice",
        riveStateMachineName = "PulseGrid",
        isFeatured = false,
        durationSeconds = 9,
      ),
      WallpaperItem(
        id = "dusk_horizon",
        title = "Zen Horizon",
        creator = "Maren Lindqvist",
        mood = Mood.CALM,
        accessTier = AccessTier.PREMIUM,
        oneTimePriceLabel = "$1.49 DEMO",
        description =
          "Minimalist desert twilight dunes bathed in rose-gold atmospheric haze with meditative slow-panning light.",
        paletteColors = listOf(0xFF161116, 0xFF4E2D3D, 0xFFD27B66, 0xFFF8D8AE),
        sceneStyle = SceneMotionStyle.ZEN_HORIZON,
        riveArtboardName = "zen_horizon",
        riveStateMachineName = "HorizonBreath",
        isFeatured = false,
        durationSeconds = 20,
      ),
      WallpaperItem(
        id = "helio_bloom",
        title = "Helio Bloom",
        creator = "Elena Rostova",
        mood = Mood.ABSTRACT,
        accessTier = AccessTier.PREMIUM,
        oneTimePriceLabel = "$1.99 DEMO",
        description =
          "Sculptural molten-gold plasma petals unfolding in continuous symmetry across a velvety warm charcoal backdrop.",
        paletteColors = listOf(0xFF140F0E, 0xFF59251A, 0xFFE3642B, 0xFFFFD166),
        sceneStyle = SceneMotionStyle.SOLAR_FLARE,
        riveArtboardName = "helio_bloom",
        riveStateMachineName = "SolarBloom",
        isFeatured = false,
        durationSeconds = 11,
      ),
      WallpaperItem(
        id = "cygnus_drift",
        title = "Cygnus Drift",
        creator = "Avery Okafor",
        mood = Mood.SPACE,
        accessTier = AccessTier.PREMIUM,
        oneTimePriceLabel = "$2.49 DEMO",
        description =
          "Deep-field starlight clouds shimmering in rose-indigo and ice-blue dust filaments with subtle parallax star layers.",
        paletteColors = listOf(0xFF080914, 0xFF20204A, 0xFF9C4DCC, 0xFF66D9FF),
        sceneStyle = SceneMotionStyle.STARLIGHT_NEBULA,
        riveArtboardName = "cygnus_drift",
        riveStateMachineName = "NebulaLoop",
        isFeatured = false,
        durationSeconds = 17,
      ),
    )

  fun findById(id: String?): WallpaperItem =
    items.firstOrNull { it.id == id } ?: items.first()
}
