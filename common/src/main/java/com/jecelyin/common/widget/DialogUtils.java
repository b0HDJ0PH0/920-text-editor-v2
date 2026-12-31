package com.jecelyin.common.widget;

import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;

public class DialogUtils {
    public static int resolveColor(Context context, int attr) {
        return resolveColor(context, attr, 0);
    }

    public static int resolveColor(Context context, int attr, int fallback) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, tv, true)) {
            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return tv.data;
            }
        }
        return fallback;
    }

    public static boolean isColorDark(int color) {
        double darkness = 1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255;
        return darkness >= 0.5;
    }
}
