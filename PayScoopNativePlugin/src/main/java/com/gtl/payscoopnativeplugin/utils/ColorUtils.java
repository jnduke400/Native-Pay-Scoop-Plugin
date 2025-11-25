package com.gtl.payscoopnativeplugin.utils;

import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;
import androidx.core.content.ContextCompat;

public class ColorUtils {

    public static int getColorWithFallback(String colorString, int fallbackResId, Context context) {
        if (colorString != null) {
            try {
                return Color.parseColor(colorString);
            } catch (IllegalArgumentException e) {
                // Fallback to resource color
                return ContextCompat.getColor(context, fallbackResId);
            }
        }
        return ContextCompat.getColor(context, fallbackResId);
    }

    public static boolean isColorDark(String colorString) {
        try {
            int color = Color.parseColor(colorString);
            return isColorDark(color);
        } catch (IllegalArgumentException e) {
            return true; // Default to dark if invalid
        }
    }

    public static boolean isColorDark(int color) {
        double darkness = 1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255;
        return darkness >= 0.5;
    }

    public static int getContrastColor(String backgroundColor) {
        return isColorDark(backgroundColor) ? Color.WHITE : Color.BLACK;
    }
}