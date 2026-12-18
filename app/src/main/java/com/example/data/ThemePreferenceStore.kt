package com.example.data

import android.content.Context
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.WallpaperStyle

object ThemePreferenceStore {
    private const val PREFS_NAME = "hsc_commerce_prefs"
    private const val KEY_THEME_ID = "selected_theme_id"
    private const val KEY_WALLPAPER_ID = "selected_wallpaper_id"
    private const val KEY_LAST_WALLPAPER_ID = "last_wallpaper_id"
    private const val KEY_FROSTED_GLASS = "frosted_glass_enabled"

    fun getSavedTheme(context: Context): AppThemeStyle {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_THEME_ID, AppThemeStyle.IVORY_SAPPHIRE.id)
        return AppThemeStyle.fromId(raw)
    }

    fun saveTheme(context: Context, style: AppThemeStyle) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_ID, style.id)
            .apply()
    }

    fun getSavedWallpaper(context: Context): WallpaperStyle {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_WALLPAPER_ID, WallpaperStyle.NONE.id)
        return WallpaperStyle.fromId(raw)
    }

    fun getLastWallpaperChoice(context: Context): WallpaperStyle {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_LAST_WALLPAPER_ID, WallpaperStyle.GALAXY.id)
        val parsed = WallpaperStyle.fromId(raw)
        return if (parsed == WallpaperStyle.NONE) WallpaperStyle.GALAXY else parsed
    }

    fun saveWallpaper(context: Context, style: WallpaperStyle) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WALLPAPER_ID, style.id)
        if (style != WallpaperStyle.NONE) {
            editor.putString(KEY_LAST_WALLPAPER_ID, style.id)
        }
        editor.apply()
    }

    fun getFrostedGlassEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_FROSTED_GLASS, true)
    }

    fun saveFrostedGlassEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_FROSTED_GLASS, enabled)
            .apply()
    }
}
