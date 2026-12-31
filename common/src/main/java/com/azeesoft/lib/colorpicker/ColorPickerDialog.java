package com.azeesoft.lib.colorpicker;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;

public class ColorPickerDialog {
    public static final int LIGHT_THEME = 0;
    public static final int DARK_THEME = 1;
    private int themeMode = DARK_THEME;
    public interface OnColorPickedListener {
        void onColorPicked(int color, String hexVal);
    }

    private final Context context;
    private OnColorPickedListener listener;

    private ColorPickerDialog(Context context) {
        this.context = context;
    }

    public static ColorPickerDialog createColorPickerDialog(Context context) {
        return new ColorPickerDialog(context);
    }

    public static ColorPickerDialog createColorPickerDialog(Context context, int theme) {
        ColorPickerDialog d = new ColorPickerDialog(context);
        d.themeMode = theme;
        return d;
    }

    public void setOnColorPickedListener(OnColorPickedListener listener) {
        this.listener = listener;
    }

    public void setInitialColor(int color) {}
    public void setLastColor(int color) {}
    public void showOpacityBar() {}
    public void hideOpacityBar() {}
    public void showHexaDecimalValue() {}
    public void hideHexaDecimalValue() {}

    public void show() {
        final int[] colors = {
            Color.parseColor("#EF4444"),
            Color.parseColor("#22C55E"),
            Color.parseColor("#38BDF8"),
            Color.parseColor("#EAB308"),
            Color.parseColor("#06B6D4"),
            Color.parseColor("#D946EF"),
            Color.parseColor("#0F172A"),
            Color.parseColor("#F8FAFC")
        };
        final String[] names = {"Красный", "Зелёный", "Синий", "Жёлтый", "Голубой", "Пурпурный", "Чёрный", "Белый"};
        AlertDialog dlg = new AlertDialog.Builder(context)
            .setTitle("Выберите цвет")
            .setItems(names, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (listener != null) {
                        int c = colors[which];
                        listener.onColorPicked(c, String.format("#%06X", (0xFFFFFF & c)));
                    }
                }
            })
            .create();
        dlg.show();
        if (dlg.getWindow() != null) {
            dlg.getWindow().setBackgroundDrawableResource(themeMode == LIGHT_THEME ? com.jecelyin.styles.R.drawable.bg_dialog_glass_light : com.jecelyin.styles.R.drawable.bg_dialog_glass_dark);
        }
    }
}
