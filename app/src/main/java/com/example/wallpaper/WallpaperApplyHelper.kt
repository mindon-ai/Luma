package com.example.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.example.model.ApplyTarget

enum class PickerLaunchMode {
  DIRECT_COMPONENT,
  GLOBAL_CHOOSER,
}

data class ResolvedPickerLaunch(
  val intent: Intent,
  val mode: PickerLaunchMode,
)

data class LiveWallpaperCapability(
  val isSupported: Boolean,
  val isSetAllowed: Boolean,
  val hasDirectLivePicker: Boolean,
  val hasChooserFallback: Boolean,
  val summary: String,
)

sealed interface ApplyHandoffOutcome {
  data object Idle : ApplyHandoffOutcome

  data class PickerReturnedOk(
    val launchMode: PickerLaunchMode,
    val requestedTarget: ApplyTarget,
  ) : ApplyHandoffOutcome

  data class PickerCancelledByUser(
    val launchMode: PickerLaunchMode? = null,
  ) : ApplyHandoffOutcome

  data class UnsupportedOrBlocked(
    val reason: String,
    val actionableHint: String,
  ) : ApplyHandoffOutcome
}

object WallpaperApplyHelper {

  fun inspectCapability(context: Context): LiveWallpaperCapability {
    val wm = WallpaperManager.getInstance(context)
    val supported = wm.isWallpaperSupported
    val allowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) wm.isSetWallpaperAllowed else true
    val hasFeature = context.packageManager.hasSystemFeature(PackageManager.FEATURE_LIVE_WALLPAPER)

    val directIntent = buildDirectLiveWallpaperIntent(context)
    val hasDirect = context.packageManager.resolveActivity(directIntent, 0) != null
    val chooserIntent = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)
    val hasChooser = context.packageManager.resolveActivity(chooserIntent, 0) != null

    val summary =
      when {
        !supported -> "This device profile reports that wallpaper changes are not supported."
        !allowed -> "Wallpaper changes are restricted by device policy or user profile settings."
        !hasFeature && !hasDirect && !hasChooser ->
          "Live wallpaper host is unavailable on this Android build or emulator."
        hasDirect ->
          "Targeted live wallpaper preview is available. Android's system picker will open so you can review and choose your placement."
        hasChooser ->
          "Direct component preview is unavailable on this ROM; Android's global live wallpaper chooser can still be opened so you can select \"Luma Live Studio\" manually."
        else ->
          "No Android live wallpaper picker activity responded on this device."
      }

    return LiveWallpaperCapability(
      isSupported = supported && (hasFeature || hasDirect || hasChooser),
      isSetAllowed = allowed,
      hasDirectLivePicker = hasDirect,
      hasChooserFallback = hasChooser,
      summary = summary,
    )
  }

  fun buildDirectLiveWallpaperIntent(context: Context): Intent {
    return Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
      putExtra(
        WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
        ComponentName(context, LumaWallpaperService::class.java),
      )
    }
  }

  fun resolveLaunch(context: Context): ResolvedPickerLaunch? {
    val direct = buildDirectLiveWallpaperIntent(context)
    if (context.packageManager.resolveActivity(direct, 0) != null) {
      return ResolvedPickerLaunch(intent = direct, mode = PickerLaunchMode.DIRECT_COMPONENT)
    }
    val chooser = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)
    if (context.packageManager.resolveActivity(chooser, 0) != null) {
      return ResolvedPickerLaunch(intent = chooser, mode = PickerLaunchMode.GLOBAL_CHOOSER)
    }
    return null
  }

  fun resolveLaunchIntent(context: Context): Intent? = resolveLaunch(context)?.intent
}
