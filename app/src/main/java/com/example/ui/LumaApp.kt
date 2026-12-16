package com.example.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.WallpaperCatalog
import com.example.model.WallpaperItem
import com.example.ui.components.ApplyWallpaperSheet
import com.example.ui.components.DemoCheckoutSheet
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PhonePreviewScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WallpaperDetailScreen
import com.example.ui.theme.LumaTheme
import com.example.wallpaper.WallpaperApplyHelper

private enum class TopTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  DISCOVER("discover", "Discover", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
  LIBRARY("library", "Library", Icons.Filled.CollectionsBookmark, Icons.Outlined.CollectionsBookmark, "nav_library"),
  PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
}

private const val ROUTE_DETAIL = "detail/{wallpaperId}"
private const val ROUTE_PREVIEW = "preview/{wallpaperId}"

@Composable
fun LumaApp(viewModel: LumaViewModel) {
  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
  val filteredWallpapers by viewModel.filteredWallpapers.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedMood by viewModel.selectedMood.collectAsStateWithLifecycle()
  val libraryFilter by viewModel.libraryFilter.collectAsStateWithLifecycle()
  val checkoutTarget by viewModel.checkoutTarget.collectAsStateWithLifecycle()
  val applyTarget by viewModel.applyTarget.collectAsStateWithLifecycle()
  val applyOutcome by viewModel.applyHandoffOutcome.collectAsStateWithLifecycle()
  val isPreparingHandoff by viewModel.isPreparingHandoff.collectAsStateWithLifecycle()
  val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

  LumaTheme(themeMode = preferences.themeMode) {
    if (!preferences.isLoaded) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
      return@LumaTheme
    }

    if (!preferences.onboardingCompleted) {
      OnboardingScreen(onComplete = viewModel::completeOnboarding)
      return@LumaTheme
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showNavigationChrome = currentRoute in TopTab.entries.map { it.route }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
      val msg = statusBanner
      if (msg != null) {
        snackbarHostState.showSnackbar(msg)
        viewModel.clearBanner()
      }
    }

    var applySheetWallpaper by remember { mutableStateOf<WallpaperItem?>(null) }
    val context = LocalContext.current

    val wallpaperPickerLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        viewModel.reportPickerResult(
          resultOk = result.resultCode == Activity.RESULT_OK,
          target = applyTarget,
        )
      }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavigationRail = maxWidth >= 600.dp

      Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          if (showNavigationChrome && !useNavigationRail) {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
              TopTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationBarItem(
                  selected = selected,
                  onClick = {
                    navController.navigate(tab.route) {
                      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                      launchSingleTop = true
                      restoreState = true
                    }
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  },
                  label = { Text(tab.label) },
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (showNavigationChrome && useNavigationRail) {
            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
              TopTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationRailItem(
                  selected = selected,
                  onClick = {
                    navController.navigate(tab.route) {
                      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                      launchSingleTop = true
                      restoreState = true
                    }
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  },
                  label = { Text(tab.label) },
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
            }
          }

          NavHost(
            navController = navController,
            startDestination = TopTab.DISCOVER.route,
            modifier = Modifier.weight(1f).fillMaxSize(),
          ) {
            composable(TopTab.DISCOVER.route) {
              DiscoverScreen(
                catalogState = catalogState,
                filteredWallpapers = filteredWallpapers,
                searchQuery = searchQuery,
                selectedMood = selectedMood,
                preferences = preferences,
                onSearchChange = viewModel::updateSearchQuery,
                onMoodSelected = viewModel::selectMood,
                onClearFilters = viewModel::clearFilters,
                onRefreshCatalog = { viewModel.refreshCatalog() },
                onOpenWallpaper = { id -> navController.navigate("detail/$id") },
                onToggleFavorite = viewModel::toggleFavorite,
                onOpenPassCheckout = viewModel::openSubscriptionCheckout,
              )
            }

            composable(TopTab.LIBRARY.route) {
              LibraryScreen(
                preferences = preferences,
                selectedFilter = libraryFilter,
                onSelectFilter = viewModel::setLibraryFilter,
                onOpenWallpaper = { id -> navController.navigate("detail/$id") },
                onToggleFavorite = viewModel::toggleFavorite,
                onNavigateToDiscover = {
                  navController.navigate(TopTab.DISCOVER.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                  }
                },
              )
            }

            composable(TopTab.PROFILE.route) {
              ProfileScreen(
                preferences = preferences,
                onSelectThemeMode = viewModel::setThemeMode,
                onSelectAnimationQuality = viewModel::setAnimationQuality,
                onToggleNotifications = viewModel::setNotificationsEnabled,
                onTogglePreferRive = viewModel::setPreferRiveRenderer,
                onOpenSubscriptionCheckout = viewModel::openSubscriptionCheckout,
                onResetDemoEntitlements = viewModel::resetDemoEntitlements,
                onReplayOnboarding = viewModel::replayOnboarding,
              )
            }

            composable(
              route = ROUTE_DETAIL,
              arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType }),
            ) { entry ->
              val wallpaper = WallpaperCatalog.findById(entry.arguments?.getString("wallpaperId"))
              WallpaperDetailScreen(
                wallpaper = wallpaper,
                preferences = preferences,
                onBack = { navController.popBackStack() },
                onToggleFavorite = { viewModel.toggleFavorite(wallpaper.id) },
                onOpenPhonePreview = { navController.navigate("preview/${wallpaper.id}") },
                onOpenApply = {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  viewModel.resetApplyOutcome()
                  applySheetWallpaper = wallpaper
                },
                onOpenUnlockCheckout = { viewModel.openSingleWallpaperCheckout(wallpaper) },
                onOpenSubscriptionCheckout = viewModel::openSubscriptionCheckout,
              )
            }

            composable(
              route = ROUTE_PREVIEW,
              arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType }),
            ) { entry ->
              val wallpaper = WallpaperCatalog.findById(entry.arguments?.getString("wallpaperId"))
              PhonePreviewScreen(
                wallpaper = wallpaper,
                preferences = preferences,
                selectedDestination = applyTarget,
                onClockStyleChange = viewModel::setPreviewClockStyle,
                onShowIconsChange = viewModel::setPreviewShowIcons,
                onBrightnessChange = viewModel::setPreviewBrightness,
                onApplyOrUnlock = {
                  if (preferences.hasAccess(wallpaper)) {
                    viewModel.resetApplyOutcome()
                    applySheetWallpaper = wallpaper
                  } else {
                    viewModel.openSingleWallpaperCheckout(wallpaper)
                  }
                },
                onBack = { navController.popBackStack() },
              )
            }
          }
        }
      }

      val activeCheckout = checkoutTarget
      if (activeCheckout != null) {
        DemoCheckoutSheet(
          target = activeCheckout,
          onSwitchToSubscription = viewModel::openSubscriptionCheckout,
          onConfirm = viewModel::confirmDemoCheckout,
          onDismiss = viewModel::dismissCheckout,
        )
      }

      val sheetWallpaper = applySheetWallpaper
      if (sheetWallpaper != null) {
        val capability = remember(context) { viewModel.inspectCapability(context) }
        ApplyWallpaperSheet(
          wallpaper = sheetWallpaper,
          selectedTarget = applyTarget,
          capability = capability,
          outcome = applyOutcome,
          isPreparingHandoff = isPreparingHandoff,
          animationQuality = preferences.animationQuality,
          preferRiveIfReady = preferences.preferRiveRenderer,
          onSelectTarget = viewModel::selectApplyTarget,
          onLaunchPicker = {
            val resolvedLaunch = WallpaperApplyHelper.resolveLaunch(context)
            viewModel.launchWallpaperHandoff(
              wallpaperId = sheetWallpaper.id,
              capability = capability,
              resolvedLaunch = resolvedLaunch,
              onReadyToLaunch = { intent -> wallpaperPickerLauncher.launch(intent) },
            )
          },
          onDismiss = {
            applySheetWallpaper = null
            viewModel.resetApplyOutcome()
          },
        )
      }
    }
  }
}
