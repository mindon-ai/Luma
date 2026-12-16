package com.example.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

data class LiveWallpaperCapability(
  val isSupported: Boolean,
  val isSetAllowed: Boolean,
  val hasDirectLivePicker: Boolean,
  val hasChooserFallback: Boolean,
  val summary: String,
)

sealed interface ApplyHandoffOutcome {
  data object Idle : ApplyHandoffOutcome
  data class HandoffConfirmedByPicker(val targetLabel: String) : ApplyHandoffOutcome
  data object PickerCancelledByUser : ApplyHandoffOutcome
  data class UnsupportedOrBlocked(val reason: String, val actionableHint: String) : ApplyHandoffOutcome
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
          "Ready for Android live wallpaper handoff. The system wallpaper picker will open so you can preview and choose Home screen or Home & Lock screen."
        hasChooser ->
          "Direct component preview is unavailable on this ROM; Android's live wallpaper chooser can still be opened so you can select \"Luma Live Studio\"."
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

  fun resolveLaunchIntent(context: Context): Intent? {
    val direct = buildDirectLiveWallpaperIntent(context)
    if (context.packageManager.resolveActivity(direct, 0) != null) {
      return direct
    }
    val chooser = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)
    if (context.packageManager.resolveActivity(chooser, 0) != null) {
      return chooser
    }
    return null
  }
}
