package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ApplicationProvider
import com.example.data.LumaPreferencesRepository
import com.example.data.lumaDataStore
import com.example.scene.LumaSceneManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LumaAppCujTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  private fun completeOnboardingIfShown() {
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("onboarding_skip_button").fetchSemanticsNodes().isNotEmpty() ||
        composeTestRule.onAllNodesWithTag("discover_search_field").fetchSemanticsNodes().isNotEmpty()
    }
    if (composeTestRule.onAllNodesWithTag("onboarding_skip_button").fetchSemanticsNodes().isNotEmpty()) {
      composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
      composeTestRule.waitUntil(timeoutMillis = 5_000) {
        composeTestRule.onAllNodesWithTag("discover_search_field").fetchSemanticsNodes().isNotEmpty()
      }
    }
  }

  @Test
  fun onboarding_discoverSearchAndMoodFilter_detailPreviewAndApplyHandoff() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Luma", context.getString(R.string.app_name))

    // 1. Onboarding step-through and completion
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("onboarding_continue_button").fetchSemanticsNodes().isNotEmpty() ||
        composeTestRule.onAllNodesWithTag("discover_search_field").fetchSemanticsNodes().isNotEmpty()
    }
    if (composeTestRule.onAllNodesWithTag("onboarding_continue_button").fetchSemanticsNodes().isNotEmpty()) {
      composeTestRule.onNodeWithTag("onboarding_continue_button").assertIsDisplayed().performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
      composeTestRule.waitUntil(timeoutMillis = 5_000) {
        composeTestRule.onAllNodesWithTag("discover_search_field").fetchSemanticsNodes().isNotEmpty()
      }
    }

    val repo = LumaPreferencesRepository(context.lumaDataStore)
    val prefsAfterOnboarding = runBlocking { repo.userPreferencesFlow.first() }
    assertTrue(prefsAfterOnboarding.onboardingCompleted)

    // 2. Discover: combine mood filter + search query, then clear
    composeTestRule.onNodeWithTag("mood_chip_neon").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("discover_search_field").performTextInput("Velvet")
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("wallpaper_card_velvet_prism").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("wallpaper_card_velvet_prism").assertIsDisplayed()

    // No match combined query -> empty state -> reset filters
    composeTestRule.onNodeWithTag("discover_search_field").performTextInput("zzzz")
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("discover_empty_state").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("discover_empty_state").assertIsDisplayed()
    composeTestRule.onNodeWithTag("discover_clear_filters_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("featured_card_velvet_prism").fetchSemanticsNodes().isNotEmpty()
    }

    // 3. Detail & Favorite & Demo Checkout on Premium item (velvet_prism)
    composeTestRule.onNodeWithTag("featured_card_velvet_prism").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("detail_favorite_button").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("detail_favorite_button").performClick()
    composeTestRule.waitForIdle()

    // Open interactive phone preview and exercise clock style + icon visibility
    composeTestRule.onNodeWithTag("detail_preview_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("phone_preview_surface").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("phone_preview_surface").assertIsDisplayed()
    composeTestRule.onNodeWithTag("clock_style_bold_stack").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("preview_icons_toggle").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("preview_close_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("detail_unlock_button").fetchSemanticsNodes().isNotEmpty()
    }

    // Unlock Premium item via DEMO ONLY checkout
    composeTestRule.onNodeWithTag("detail_unlock_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("demo_checkout_sheet").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("demo_checkout_sheet").assertIsDisplayed()
    composeTestRule.onNodeWithTag("checkout_confirm_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("detail_apply_button").fetchSemanticsNodes().isNotEmpty()
    }

    // Now Apply button should appear -> open Apply sheet and test honest handoff outcome in Robolectric
    composeTestRule.onNodeWithTag("detail_apply_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("apply_wallpaper_sheet").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("apply_wallpaper_sheet").assertIsDisplayed()
    composeTestRule.onNodeWithTag("apply_target_home_screen").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("apply_handoff_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("apply_outcome_unsupported").fetchSemanticsNodes().isNotEmpty()
    }
    // Under Robolectric without a system live-wallpaper picker, it must honestly report unsupported rather than fake success
    composeTestRule.onNodeWithTag("apply_outcome_unsupported").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("apply_close_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Back to Discover -> Library -> verify favorite & unlocked item appear -> Profile reset
    composeTestRule.onNodeWithTag("detail_back_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("nav_library").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("nav_library").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("library_filter_favorites").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("wallpaper_card_velvet_prism").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("wallpaper_card_velvet_prism").assertIsDisplayed()
    composeTestRule.onNodeWithTag("library_filter_unlocked").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("wallpaper_card_velvet_prism").assertIsDisplayed()

    // 4. Profile: inspect Rive diagnostics & reset demo unlocks
    composeTestRule.onNodeWithTag("nav_profile").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("profile_rive_status_card").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("profile_rive_status_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_reset_demo_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("profile_reset_demo_button").fetchSemanticsNodes().isEmpty()
    }

    val prefsAfterReset = runBlocking { repo.userPreferencesFlow.first() }
    assertFalse(prefsAfterReset.isPremiumSubscribed)
    assertTrue(prefsAfterReset.unlockedWallpaperIds.isEmpty())
    assertTrue("velvet_prism" in prefsAfterReset.favoriteIds)
  }

  @Test
  fun riveAssetInspection_honestlyReportsFallbackWhenUnbundled() {
    completeOnboardingIfShown()
    val context = ApplicationProvider.getApplicationContext<Context>()
    val status = LumaSceneManager.inspectRiveStatus(context)
    assertFalse(status.assetBundledInApp)
    assertFalse(status.isRiveRenderingActive)
    assertEquals(
      "C:\\Users\\ElMotaz Billah\\Documents\\Codex\\2026-12-16\\your-goal-today-is-to-control\\outputs\\Stillwater-Tidal-Garden-v2.riv",
      status.expectedExternalPath,
    )
    assertEquals("app/src/main/assets/Stillwater-Tidal-Garden-v2.riv", status.targetAndroidAssetPath)
    assertTrue(status.statusSummary.contains("Stillwater-Tidal-Garden-v2.riv"))
    assertTrue(status.statusSummary.contains("Compose Canvas fallback is active"))
    composeTestRule.onNodeWithTag("discover_search_field").assertIsDisplayed()
  }
}
