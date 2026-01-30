package com.amastudio.xpirlyexpirydatetracker.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;

import java.util.Locale;

public class LocaleHelper {
    
    private static final String PREF_NAME = "app_prefs";
    private static final String KEY_LANGUAGE = "app_language";
    private static final String LANGUAGE_INDONESIAN = "in";
    private static final String LANGUAGE_ENGLISH = "en";
    
    /**
     * Set locale based on saved preference
     */
    public static Context setLocale(Context context) {
        String languageCode = getLanguage(context);
        return updateResources(context, languageCode);
    }
    
    /**
     * Set specific locale
     */
    public static Context setLocale(Context context, String languageCode) {
        saveLanguage(context, languageCode);
        return updateResources(context, languageCode);
    }
    
    /**
     * Get saved language preference
     */
    public static String getLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, LANGUAGE_INDONESIAN); // Default: Indonesian
    }
    
    /**
     * Save language preference
     */
    private static void saveLanguage(Context context, String languageCode) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply();
    }
    
    /**
     * Update app resources with new locale
     */
    private static Context updateResources(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);
        
        Resources resources = context.getResources();
        Configuration configuration = new Configuration(resources.getConfiguration());
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(locale);
            return context.createConfigurationContext(configuration);
        } else {
            configuration.locale = locale;
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
            return context;
        }
    }
    
    /**
     * Check if current language is Indonesian
     */
    public static boolean isIndonesian(Context context) {
        return getLanguage(context).equals(LANGUAGE_INDONESIAN);
    }
    
    /**
     * Check if current language is English
     */
    public static boolean isEnglish(Context context) {
        return getLanguage(context).equals(LANGUAGE_ENGLISH);
    }
    
    /**
     * Get language name for display
     */
    public static String getLanguageName(Context context) {
        String languageCode = getLanguage(context);
        if (languageCode.equals(LANGUAGE_INDONESIAN)) {
            return "Indonesia";
        } else {
            return "English";
        }
    }
}
