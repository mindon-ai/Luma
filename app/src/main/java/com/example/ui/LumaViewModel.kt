package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.LumaPreferencesRepository
import com.example.data.WallpaperCatalog
import com.example.data.lumaDataStore
import com.example.model.AnimationQuality
import com.example.model.AppThemeMode
import com.example.model.ApplyTarget
import com.example.model.ClockStyle
import com.example.model.Mood
import com.example.model.UserPreferencesState
import com.example.model.WallpaperItem
import android.content.Intent
import com.example.wallpaper.ApplyHandoffOutcome
import com.example.wallpaper.LiveWallpaperCapability
import com.example.wallpaper.PickerLaunchMode
import com.example.wallpaper.ResolvedPickerLaunch
import com.example.wallpaper.WallpaperApplyHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LibraryFilter(val label: String) {
  ALL_SAVED("All Saved"),
  FAVORITES("Favorites"),
  UNLOCKED("Unlocked"),
}

sealed interface CatalogUiState {
  data object Loading : CatalogUiState
  data class Ready(val items: List<WallpaperItem>) : CatalogUiState
  data class Error(val message: String) : CatalogUiState
}

sealed interface DemoCheckoutTarget {
  data class SingleWallpaper(val wallpaper: WallpaperItem) : DemoCheckoutTarget
  data object PremiumCatalogueSubscription : DemoCheckoutTarget
}

class LumaViewModel(
  application: Application,
  private val repository: LumaPreferencesRepository,
) : AndroidViewModel(application) {

  val preferences: StateFlow<UserPreferencesState> =
    repository.userPreferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = UserPreferencesState(isLoaded = false),
    )

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedMood = MutableStateFlow(Mood.ALL)
  val selectedMood: StateFlow<Mood> = _selectedMood.asStateFlow()

  private val _libraryFilter = MutableStateFlow(LibraryFilter.ALL_SAVED)
  val libraryFilter: StateFlow<LibraryFilter> = _libraryFilter.asStateFlow()

  private val _catalogState = MutableStateFlow<CatalogUiState>(CatalogUiState.Ready(WallpaperCatalog.items))
  val catalogState: StateFlow<CatalogUiState> = _catalogState.asStateFlow()

  private val _checkoutTarget = MutableStateFlow<DemoCheckoutTarget?>(null)
  val checkoutTarget: StateFlow<DemoCheckoutTarget?> = _checkoutTarget.asStateFlow()

  private val _applyTarget = MutableStateFlow(ApplyTarget.BOTH)
  val applyTarget: StateFlow<ApplyTarget> = _applyTarget.asStateFlow()

  private val _applyHandoffOutcome = MutableStateFlow<ApplyHandoffOutcome>(ApplyHandoffOutcome.Idle)
  val applyHandoffOutcome: StateFlow<ApplyHandoffOutcome> = _applyHandoffOutcome.asStateFlow()

  private val _isPreparingHandoff = MutableStateFlow(false)
  val isPreparingHandoff: StateFlow<Boolean> = _isPreparingHandoff.asStateFlow()

  private val _pendingPickerMode = MutableStateFlow<PickerLaunchMode?>(null)
  val pendingPickerMode: StateFlow<PickerLaunchMode?> = _pendingPickerMode.asStateFlow()

  private val _statusBanner = MutableStateFlow<String?>(null)
  val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

  val filteredWallpapers: StateFlow<List<WallpaperItem>> =
    combine(_catalogState, _searchQuery, _selectedMood) { catalog, query, mood ->
        val items = (catalog as? CatalogUiState.Ready)?.items ?: emptyList()
        val trimmed = query.trim().lowercase()
        items.filter { item ->
          val matchesMood = mood == Mood.ALL || item.mood == mood
          val matchesQuery =
            trimmed.isEmpty() ||
              item.title.lowercase().contains(trimmed) ||
              item.creator.lowercase().contains(trimmed) ||
              item.mood.label.lowercase().contains(trimmed) ||
              item.description.lowercase().contains(trimmed)
          matchesMood && matchesQuery
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WallpaperCatalog.items,
      )

  fun refreshCatalog(simulateError: Boolean = false) {
    viewModelScope.launch {
      _catalogState.value = CatalogUiState.Loading
      delay(350)
      _catalogState.value =
        if (simulateError) {
          CatalogUiState.Error("Couldn't refresh curated motion scenes. Local catalog can be restored immediately.")
        } else {
          CatalogUiState.Ready(WallpaperCatalog.items)
        }
    }
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectMood(mood: Mood) {
    _selectedMood.value = mood
  }

  fun clearFilters() {
    _searchQuery.value = ""
    _selectedMood.value = Mood.ALL
  }

  fun setLibraryFilter(filter: LibraryFilter) {
    _libraryFilter.value = filter
  }

  fun completeOnboarding() {
    viewModelScope.launch { repository.setOnboardingCompleted(true) }
  }

  fun replayOnboarding() {
    viewModelScope.launch { repository.setOnboardingCompleted(false) }
  }

  fun toggleFavorite(wallpaperId: String) {
    viewModelScope.launch { repository.toggleFavorite(wallpaperId) }
  }

  fun openSingleWallpaperCheckout(wallpaper: WallpaperItem) {
    _checkoutTarget.value = DemoCheckoutTarget.SingleWallpaper(wallpaper)
  }

  fun openSubscriptionCheckout() {
    _checkoutTarget.value = DemoCheckoutTarget.PremiumCatalogueSubscription
  }

  fun dismissCheckout() {
    _checkoutTarget.value = null
  }

  fun confirmDemoCheckout() {
    val target = _checkoutTarget.value ?: return
    viewModelScope.launch {
      when (target) {
        is DemoCheckoutTarget.SingleWallpaper -> {
          repository.unlockWallpaperDemo(target.wallpaper.id)
          _statusBanner.value = "DEMO ONLY: Unlocked \"${target.wallpaper.title}\" locally (no real charge)."
        }
        DemoCheckoutTarget.PremiumCatalogueSubscription -> {
          repository.setDemoSubscription(true)
          _statusBanner.value = "DEMO ONLY: Luma+ Pass activated locally (reversible in Profile)."
        }
      }
      _checkoutTarget.value = null
    }
  }

  fun resetDemoEntitlements() {
    viewModelScope.launch {
      repository.resetDemoPurchases()
      _statusBanner.value = "Demo unlocks and subscription reset."
    }
  }

  private suspend fun LumaPreferencesRepository.resetDemoPurchases() {
    resetDemoEntitlements()
  }

  fun setPreviewClockStyle(style: ClockStyle) {
    viewModelScope.launch { repository.setPreviewClockStyle(style) }
  }

  fun setPreviewShowIcons(show: Boolean) {
    viewModelScope.launch { repository.setPreviewShowIcons(show) }
  }

  fun setPreviewBrightness(brightness: Float) {
    viewModelScope.launch { repository.setPreviewBrightness(brightness) }
  }

  fun setAnimationQuality(quality: AnimationQuality) {
    viewModelScope.launch { repository.setAnimationQuality(quality) }
  }

  fun setThemeMode(mode: AppThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun setNotificationsEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
  }

  fun setPreferRiveRenderer(prefer: Boolean) {
    viewModelScope.launch { repository.setPreferRiveRenderer(prefer) }
  }

  fun selectApplyTarget(target: ApplyTarget) {
    _applyTarget.value = target
  }

  fun resetApplyOutcome() {
    _applyHandoffOutcome.value = ApplyHandoffOutcome.Idle
    _pendingPickerMode.value = null
    _isPreparingHandoff.value = false
  }

  fun launchWallpaperHandoff(
    wallpaperId: String,
    capability: LiveWallpaperCapability,
    resolvedLaunch: ResolvedPickerLaunch?,
    onReadyToLaunch: (Intent) -> Unit,
  ) {
    if (_isPreparingHandoff.value) return
    if (resolvedLaunch == null || !capability.isSetAllowed) {
      reportUnsupportedHandoff(capability)
      return
    }

    viewModelScope.launch {
      _isPreparingHandoff.value = true
      try {
        repository.setActiveWallpaperId(wallpaperId)
      } catch (_: Throwable) {
        _pendingPickerMode.value = null
        _isPreparingHandoff.value = false
        _applyHandoffOutcome.value =
          ApplyHandoffOutcome.UnsupportedOrBlocked(
            reason = "Couldn't save your selected scene before opening Android's wallpaper picker.",
            actionableHint = "Try again, or check available device storage before retrying.",
          )
        return@launch
      }

      _pendingPickerMode.value = resolvedLaunch.mode
      try {
        onReadyToLaunch(resolvedLaunch.intent)
      } catch (_: Throwable) {
        _pendingPickerMode.value = null
        reportUnsupportedHandoff(capability)
      } finally {
        _isPreparingHandoff.value = false
      }
    }
  }

  fun inspectCapability(context: Context): LiveWallpaperCapability {
    return WallpaperApplyHelper.inspectCapability(context)
  }

  fun reportPickerResult(resultOk: Boolean, target: ApplyTarget) {
    val launchedMode = _pendingPickerMode.value
    _pendingPickerMode.value = null
    _applyHandoffOutcome.value =
      if (resultOk) {
        ApplyHandoffOutcome.PickerReturnedOk(
          launchMode = launchedMode ?: PickerLaunchMode.DIRECT_COMPONENT,
          requestedTarget = target,
        )
      } else {
        ApplyHandoffOutcome.PickerCancelledByUser(launchMode = launchedMode)
      }
  }

  fun reportUnsupportedHandoff(capability: LiveWallpaperCapability) {
    _applyHandoffOutcome.value =
      ApplyHandoffOutcome.UnsupportedOrBlocked(
        reason = capability.summary,
        actionableHint =
          "You can still explore all animated scenes and interactive phone previews inside Luma, or manually check Android Settings > Wallpaper & style > Live wallpapers if your launcher supports it.",
      )
  }

  fun clearBanner() {
    _statusBanner.value = null
  }

  class Factory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      val repo = LumaPreferencesRepository(application.lumaDataStore)
      return LumaViewModel(application, repo) as T
    }
  }
}
