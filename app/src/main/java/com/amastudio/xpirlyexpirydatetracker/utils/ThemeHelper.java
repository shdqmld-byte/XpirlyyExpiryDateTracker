package com.amastudio.xpirlyexpirydatetracker.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class ThemeHelper {
    
    private static final String PREF_NAME = "app_prefs";
    private static final String KEY_THEME = "app_theme";
    
    public static final int THEME_LIGHT = 0;
    public static final int THEME_DARK = 1;
    public static final int THEME_AUTO = 2;
    
    /**
     * Apply saved theme
     */
    public static void applyTheme(Context context) {
        int theme = getTheme(context);
        applyTheme(theme);
    }
    
    /**
     * Apply specific theme
     */
    public static void applyTheme(int themeMode) {
        switch (themeMode) {
            case THEME_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case THEME_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case THEME_AUTO:
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }
    
    /**
     * Get saved theme preference
     */
    public static int getTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_THEME, THEME_AUTO); // Default: Auto
    }
    
    /**
     * Save theme preference
     */
    public static void saveTheme(Context context, int themeMode) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_THEME, themeMode).apply();
        applyTheme(themeMode);
    }
    
    /**
     * Get theme name for display
     */
    public static String getThemeName(Context context) {
        int theme = getTheme(context);
        switch (theme) {
            case THEME_LIGHT:
                return "Light";
            case THEME_DARK:
                return "Dark";
            case THEME_AUTO:
            default:
                return "Auto";
        }
    }
    
    /**
     * Check if current theme is light
     */
    public static boolean isLightTheme(Context context) {
        return getTheme(context) == THEME_LIGHT;
    }
    
    /**
     * Check if current theme is dark
     */
    public static boolean isDarkTheme(Context context) {
        return getTheme(context) == THEME_DARK;
    }
    
    /**
     * Check if current theme is auto
     */
    public static boolean isAutoTheme(Context context) {
        return getTheme(context) == THEME_AUTO;
    }
}
