package com.example

import android.app.Application
import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ApplicationProvider
import com.example.data.LumaPreferencesRepository
import com.example.data.WallpaperCatalog
import com.example.model.AnimationQuality
import com.example.model.ApplyTarget
import com.example.scene.LumaSceneManager
import com.example.ui.LumaViewModel
import com.example.ui.components.ApplyWallpaperSheet
import com.example.ui.theme.LumaTheme
import com.example.wallpaper.ApplyHandoffOutcome
import com.example.wallpaper.LiveWallpaperCapability
import com.example.wallpaper.PickerLaunchMode
import com.example.wallpaper.ResolvedPickerLaunch
import com.example.wallpaper.WallpaperApplyHelper
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LumaCorrectnessTest {

  @get:Rule
  val composeRule = createComposeRule()

  private class RecordingDataStore(
    private val commitGate: kotlinx.coroutines.CompletableDeferred<Unit>? = null,
    private val throwOnUpdate: Throwable? = null,
    private val events: MutableList<String> = mutableListOf(),
  ) : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())
    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
      commitGate?.await()
      throwOnUpdate?.let { throw it }
      val updated = transform(state.value)
      state.value = updated
      events.add("persisted:${updated[stringPreferencesKey("active_wallpaper_id")]}")
      return updated
    }
  }

  @Test
  fun riveStatus_remainsPendingWithFallbackActiveEvenIfAssetAndClassExist() {
    assertFalse(LumaSceneManager.IS_RIVE_RENDERER_WIRED)

    val bothPresent = LumaSceneManager.inspectRiveStatus(assetBundled = true, runtimeLinked = true)
    assertFalse(bothPresent.isRiveRenderingActive)
    assertTrue(bothPresent.statusSummary.contains("pending", ignoreCase = true))
    assertTrue(bothPresent.statusSummary.contains("Compose Canvas fallback is active", ignoreCase = true))

    val assetOnly = LumaSceneManager.inspectRiveStatus(assetBundled = true, runtimeLinked = false)
    assertFalse(assetOnly.isRiveRenderingActive)
    assertTrue(assetOnly.statusSummary.contains("pending", ignoreCase = true))

    val neither = LumaSceneManager.inspectRiveStatus(assetBundled = false, runtimeLinked = false)
    assertFalse(neither.isRiveRenderingActive)
    assertTrue(neither.statusSummary.contains("Compose Canvas fallback is active", ignoreCase = true))
  }

  @Suppress("DEPRECATION")
  @Test
  fun resolveLaunch_distinguishesDirectComponentGlobalChooserAndUnavailable() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val shadowPm = shadowOf(context.packageManager)

    // 1. Neither resolved -> null
    assertNull(WallpaperApplyHelper.resolveLaunch(context))

    // 2. Only global chooser resolved -> GLOBAL_CHOOSER
    val chooserComponent = ComponentName("com.android.wallpaper", "com.android.wallpaper.LiveChooser")
    val chooserResolve =
      ResolveInfo().apply {
        activityInfo =
          ActivityInfo().apply {
            packageName = chooserComponent.packageName
            name = chooserComponent.className
          }
      }
    shadowPm.addResolveInfoForIntent(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER), chooserResolve)

    val globalResolved = WallpaperApplyHelper.resolveLaunch(context)
    assertNotNull(globalResolved)
    assertEquals(PickerLaunchMode.GLOBAL_CHOOSER, globalResolved!!.mode)
    assertEquals(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER, globalResolved.intent.action)

    // 3. Direct component preview resolved -> takes precedence as DIRECT_COMPONENT
    val directComponent = ComponentName("com.android.wallpaper", "com.android.wallpaper.LivePreview")
    val directResolve =
      ResolveInfo().apply {
        activityInfo =
          ActivityInfo().apply {
            packageName = directComponent.packageName
            name = directComponent.className
          }
      }
    shadowPm.addResolveInfoForIntent(WallpaperApplyHelper.buildDirectLiveWallpaperIntent(context), directResolve)

    val directResolved = WallpaperApplyHelper.resolveLaunch(context)
    assertNotNull(directResolved)
    assertEquals(PickerLaunchMode.DIRECT_COMPONENT, directResolved!!.mode)
    assertEquals(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER, directResolved.intent.action)
  }

  @Test
  fun launchWallpaperHandoff_awaitsPersistenceBeforeLaunchingIntent() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val events = mutableListOf<String>()
    val commitGate = kotlinx.coroutines.CompletableDeferred<Unit>()
    val store = RecordingDataStore(commitGate = commitGate, events = events)
    val repo = LumaPreferencesRepository(store)
    val viewModel = LumaViewModel(app, repo)

    val capability =
      LiveWallpaperCapability(
        isSupported = true,
        isSetAllowed = true,
        hasDirectLivePicker = true,
        hasChooserFallback = true,
        summary = "Ready",
      )
    val resolved =
      ResolvedPickerLaunch(
        intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER),
        mode = PickerLaunchMode.DIRECT_COMPONENT,
      )

    var launched = false
    viewModel.launchWallpaperHandoff(
      wallpaperId = "kepler_halo",
      capability = capability,
      resolvedLaunch = resolved,
      onReadyToLaunch = {
        events.add("launched")
        launched = true
      },
    )

    shadowOf(android.os.Looper.getMainLooper()).idle()
    assertFalse("Picker must NOT launch while persistence is still in flight", launched)
    assertTrue("Preparing state should stay true while awaiting persistence", viewModel.isPreparingHandoff.value)

    commitGate.complete(Unit)
    shadowOf(android.os.Looper.getMainLooper()).idle()

    assertTrue("Expected picker launch to execute after persistence", launched)
    assertEquals(listOf("persisted:kepler_halo", "launched"), events)
    assertEquals("kepler_halo", runBlocking { repo.userPreferencesFlow.first().activeWallpaperId })
    assertEquals(PickerLaunchMode.DIRECT_COMPONENT, viewModel.pendingPickerMode.value)
    assertFalse(viewModel.isPreparingHandoff.value)
  }

  @Test
  fun launchWallpaperHandoff_abortsLaunchAndReportsErrorWhenPersistenceFails() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = RecordingDataStore(throwOnUpdate = IOException("Simulated disk error"))
    val repo = LumaPreferencesRepository(store)
    val viewModel = LumaViewModel(app, repo)

    val capability =
      LiveWallpaperCapability(
        isSupported = true,
        isSetAllowed = true,
        hasDirectLivePicker = false,
        hasChooserFallback = true,
        summary = "Global chooser",
      )
    val resolved =
      ResolvedPickerLaunch(
        intent = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER),
        mode = PickerLaunchMode.GLOBAL_CHOOSER,
      )

    var launched = false
    viewModel.launchWallpaperHandoff(
      wallpaperId = "velvet_prism",
      capability = capability,
      resolvedLaunch = resolved,
      onReadyToLaunch = { launched = true },
    )

    composeRule.waitUntil(timeoutMillis = 3_000) {
      viewModel.applyHandoffOutcome.value != ApplyHandoffOutcome.Idle
    }

    assertFalse("Picker must NOT launch when persistence fails", launched)
    val outcome = viewModel.applyHandoffOutcome.value
    assertTrue(outcome is ApplyHandoffOutcome.UnsupportedOrBlocked)
    assertTrue((outcome as ApplyHandoffOutcome.UnsupportedOrBlocked).reason.contains("Couldn't save"))
    assertFalse(viewModel.isPreparingHandoff.value)
  }

  @Test
  fun launchWallpaperHandoff_handlesIntentLaunchExceptionHonestly() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = RecordingDataStore()
    val repo = LumaPreferencesRepository(store)
    val viewModel = LumaViewModel(app, repo)

    val capability =
      LiveWallpaperCapability(
        isSupported = true,
        isSetAllowed = true,
        hasDirectLivePicker = true,
        hasChooserFallback = false,
        summary = "Direct preview missing activity",
      )
    val resolved =
      ResolvedPickerLaunch(
        intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER),
        mode = PickerLaunchMode.DIRECT_COMPONENT,
      )

    viewModel.launchWallpaperHandoff(
      wallpaperId = "solstice_veil",
      capability = capability,
      resolvedLaunch = resolved,
      onReadyToLaunch = { throw ActivityNotFoundException("No handler") },
    )

    composeRule.waitUntil(timeoutMillis = 3_000) {
      viewModel.applyHandoffOutcome.value != ApplyHandoffOutcome.Idle
    }

    assertTrue(viewModel.applyHandoffOutcome.value is ApplyHandoffOutcome.UnsupportedOrBlocked)
    assertNull(viewModel.pendingPickerMode.value)
    assertFalse(viewModel.isPreparingHandoff.value)
  }

  @Test
  fun applySheetCopy_accuratelyDistinguishesDirectPreviewAndGlobalChooserOutcomes() {
    val wallpaper = WallpaperCatalog.findById("velvet_prism")
    val capability =
      LiveWallpaperCapability(
        isSupported = true,
        isSetAllowed = true,
        hasDirectLivePicker = true,
        hasChooserFallback = true,
        summary = "Ready",
      )

    // Direct component preview RESULT_OK
    composeRule.setContent {
      LumaTheme {
        ApplyWallpaperSheet(
          wallpaper = wallpaper,
          selectedTarget = ApplyTarget.HOME_SCREEN,
          capability = capability,
          outcome =
            ApplyHandoffOutcome.PickerReturnedOk(
              launchMode = PickerLaunchMode.DIRECT_COMPONENT,
              requestedTarget = ApplyTarget.HOME_SCREEN,
            ),
          animationQuality = AnimationQuality.BALANCED,
          preferRiveIfReady = true,
          onSelectTarget = {},
          onLaunchPicker = {},
          onDismiss = {},
        )
      }
    }
    composeRule.onNodeWithTag("apply_outcome_confirmed").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("Android wallpaper preview returned OK").assertIsDisplayed()
    composeRule
      .onNodeWithText(
        "The targeted wallpaper preview returned successfully, and \"Velvet Prism\" was saved for Luma Live Studio. Android does not report whether Home screen, Lock screen, or both was chosen (you requested Home screen)—check your device wallpaper to verify."
      )
      .assertIsDisplayed()
  }

  @Test
  fun applySheetCopy_globalChooserResultDoesNotClaimLumaWasSelected() {
    val wallpaper = WallpaperCatalog.findById("velvet_prism")
    val capability =
      LiveWallpaperCapability(
        isSupported = true,
        isSetAllowed = true,
        hasDirectLivePicker = false,
        hasChooserFallback = true,
        summary = "Global chooser only",
      )

    composeRule.setContent {
      LumaTheme {
        ApplyWallpaperSheet(
          wallpaper = wallpaper,
          selectedTarget = ApplyTarget.BOTH,
          capability = capability,
          outcome =
            ApplyHandoffOutcome.PickerReturnedOk(
              launchMode = PickerLaunchMode.GLOBAL_CHOOSER,
              requestedTarget = ApplyTarget.BOTH,
            ),
          animationQuality = AnimationQuality.BALANCED,
          preferRiveIfReady = true,
          onSelectTarget = {},
          onLaunchPicker = {},
          onDismiss = {},
        )
      }
    }
    composeRule.onNodeWithTag("apply_outcome_confirmed").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("Android live wallpaper chooser returned OK").assertIsDisplayed()
    composeRule
      .onNodeWithText(
        "Android's global live wallpaper chooser returned successfully, and \"Velvet Prism\" was saved for Luma Live Studio. Because the global chooser lists all installed live wallpapers, Android does not confirm whether \"Luma Live Studio\" or Home/Lock placement was chosen—check your device wallpaper to verify."
      )
      .assertIsDisplayed()
  }

  @Test
  fun applySheetCopy_cancelledOutcomeIsDistinctFromUnsupported() {
    val wallpaper = WallpaperCatalog.findById("solstice_veil")
    val capability =
      LiveWallpaperCapability(
        isSupported = true,
        isSetAllowed = true,
        hasDirectLivePicker = true,
        hasChooserFallback = false,
        summary = "Ready",
      )

    composeRule.setContent {
      LumaTheme {
        ApplyWallpaperSheet(
          wallpaper = wallpaper,
          selectedTarget = ApplyTarget.HOME_SCREEN,
          capability = capability,
          outcome = ApplyHandoffOutcome.PickerCancelledByUser(PickerLaunchMode.DIRECT_COMPONENT),
          animationQuality = AnimationQuality.BALANCED,
          preferRiveIfReady = true,
          onSelectTarget = {},
          onLaunchPicker = {},
          onDismiss = {},
        )
      }
    }
    composeRule.onNodeWithTag("apply_outcome_cancelled").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("Picker closed without confirming").assertIsDisplayed()
  }
}
