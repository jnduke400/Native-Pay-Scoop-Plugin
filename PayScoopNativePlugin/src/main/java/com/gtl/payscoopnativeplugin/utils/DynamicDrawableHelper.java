package com.gtl.payscoopnativeplugin.utils;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;

public class DynamicDrawableHelper {

    /**
     * Creates a rounded rectangle drawable with the specified color
     */
    public static GradientDrawable createRoundedDrawable(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radiusDp);
        return drawable;
    }

    /**
     * Creates a rounded rectangle with stroke (border)
     */
    public static GradientDrawable createRoundedDrawableWithStroke(
            int fillColor, int strokeColor, int strokeWidthPx, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fillColor);
        drawable.setStroke(strokeWidthPx, strokeColor);
        drawable.setCornerRadius(radiusDp);
        return drawable;
    }

    /**
     * Creates a StateListDrawable for button with normal, pressed, and disabled states
     */
    public static StateListDrawable createButtonStateDrawable(
            int normalColor, int cornerRadiusDp) {

        GradientDrawable normalState = createRoundedDrawable(normalColor, cornerRadiusDp);
        GradientDrawable pressedState = createRoundedDrawable(
                darkenColor(normalColor, 0.8f), cornerRadiusDp);
        GradientDrawable disabledState = createRoundedDrawable(
                lightenColor(normalColor, 0.5f), cornerRadiusDp);

        StateListDrawable stateList = new StateListDrawable();
        stateList.addState(new int[]{-android.R.attr.state_enabled}, disabledState);
        stateList.addState(new int[]{android.R.attr.state_pressed}, pressedState);
        stateList.addState(new int[]{}, normalState);

        return stateList;
    }

    /**
     * Creates a StateListDrawable for selectable items (like payment methods)
     * with selected and unselected states
     */
    public static StateListDrawable createSelectableDrawable(
            int selectedColor, int unselectedColor, int cornerRadiusDp) {

        GradientDrawable selectedState = createRoundedDrawableWithStroke(
                lightenColor(selectedColor, 0.1f), selectedColor, 3, cornerRadiusDp);

        GradientDrawable unselectedState = createRoundedDrawableWithStroke(
                Color.TRANSPARENT, unselectedColor, 2, cornerRadiusDp);

        StateListDrawable stateList = new StateListDrawable();
        stateList.addState(new int[]{android.R.attr.state_selected}, selectedState);
        stateList.addState(new int[]{android.R.attr.state_activated}, selectedState);
        stateList.addState(new int[]{}, unselectedState);

        return stateList;
    }

    /**
     * Darkens a color by a factor (0.0 = black, 1.0 = original)
     */
    public static int darkenColor(int color, float factor) {
        int a = Color.alpha(color);
        int r = Math.round(Color.red(color) * factor);
        int g = Math.round(Color.green(color) * factor);
        int b = Math.round(Color.blue(color) * factor);
        return Color.argb(a,
                Math.min(r, 255),
                Math.min(g, 255),
                Math.min(b, 255));
    }

    /**
     * Lightens a color by a factor (0.0 = white, 1.0 = original)
     */
    public static int lightenColor(int color, float factor) {
        int a = Color.alpha(color);
        int r = (int) ((Color.red(color) * factor) + (255 * (1 - factor)));
        int g = (int) ((Color.green(color) * factor) + (255 * (1 - factor)));
        int b = (int) ((Color.blue(color) * factor) + (255 * (1 - factor)));
        return Color.argb(a,
                Math.min(r, 255),
                Math.min(g, 255),
                Math.min(b, 255));
    }

    /**
     * Adds alpha transparency to a color
     * @param color The original color
     * @param alpha Alpha value from 0.0f (transparent) to 1.0f (opaque)
     */
    public static int addAlpha(int color, float alpha) {
        int a = Math.round(255 * alpha);
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        return Color.argb(a, r, g, b);
    }
}
