package com.amastudio.xpirlyexpirydatetracker.utils;

import android.graphics.Color;

import com.amastudio.xpirlyexpirydatetracker.data.entity.Item;

public class ColorUtils {
    
    // Urgency Colors
    private static final String COLOR_CRITICAL = "#EF5350";   // Red
    private static final String COLOR_WARNING = "#FFA726";    // Orange
    private static final String COLOR_SAFE = "#66BB6A";       // Green
    private static final String COLOR_VERY_SAFE = "#42A5F5";  // Blue
    private static final String COLOR_EXPIRED = "#9E9E9E";    // Gray
    
    /**
     * Parse color hex string to int color
     */
    public static int parseColor(String colorHex) {
        try {
            return Color.parseColor(colorHex);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return Color.GRAY; // Default color on error
        }
    }
    
    /**
     * Get color based on urgency level
     */
    public static int getUrgencyColor(Item.UrgencyLevel level) {
        switch (level) {
            case EXPIRED:
                return parseColor(COLOR_EXPIRED);
            case CRITICAL:
                return parseColor(COLOR_CRITICAL);
            case WARNING:
                return parseColor(COLOR_WARNING);
            case SAFE:
                return parseColor(COLOR_SAFE);
            case VERY_SAFE:
                return parseColor(COLOR_VERY_SAFE);
            default:
                return Color.GRAY;
        }
    }
    
    /**
     * Get color based on days remaining
     */
    public static int getColorByDaysRemaining(int daysRemaining) {
        if (daysRemaining < 0) {
            return parseColor(COLOR_EXPIRED);
        } else if (daysRemaining <= 3) {
            return parseColor(COLOR_CRITICAL);
        } else if (daysRemaining <= 7) {
            return parseColor(COLOR_WARNING);
        } else if (daysRemaining <= 14) {
            return parseColor(COLOR_SAFE);
        } else {
            return parseColor(COLOR_VERY_SAFE);
        }
    }
    
    /**
     * Get lighter version of a color (for backgrounds)
     */
    public static int getLighterColor(int color, float factor) {
        int red = (int) ((Color.red(color) * (1 - factor) / 255 + factor) * 255);
        int green = (int) ((Color.green(color) * (1 - factor) / 255 + factor) * 255);
        int blue = (int) ((Color.blue(color) * (1 - factor) / 255 + factor) * 255);
        return Color.argb(Color.alpha(color), red, green, blue);
    }
    
    /**
     * Get darker version of a color
     */
    public static int getDarkerColor(int color, float factor) {
        int red = (int) (Color.red(color) * factor);
        int green = (int) (Color.green(color) * factor);
        int blue = (int) (Color.blue(color) * factor);
        return Color.argb(Color.alpha(color), red, green, blue);
    }
    
    /**
     * Convert color int to hex string
     */
    public static String toHexString(int color) {
        return String.format("#%06X", (0xFFFFFF & color));
    }
    
    /**
     * Check if color is light or dark
     */
    public static boolean isColorLight(int color) {
        double darkness = 1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255;
        return darkness < 0.5;
    }
}
