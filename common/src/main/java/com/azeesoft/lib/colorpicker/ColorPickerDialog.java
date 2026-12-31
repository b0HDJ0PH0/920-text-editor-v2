package com.azeesoft.lib.colorpicker;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import com.jecelyin.common.widget.ModernDialog;

public class ColorPickerDialog {
    public static final int LIGHT_THEME = 0;
    public static final int DARK_THEME = 1;
    public interface OnColorPickedListener {
        void onColorPicked(int color, String hexVal);
    }
    private final Context context;
    private OnColorPickedListener listener;

    private ColorPickerDialog(Context context) { this.context = context; }
    public static ColorPickerDialog createColorPickerDialog(Context context) { return new ColorPickerDialog(context); }
    public static ColorPickerDialog createColorPickerDialog(Context context, int theme) { return new ColorPickerDialog(context); }
    public void setOnColorPickedListener(OnColorPickedListener listener) { this.listener = listener; }
    public void setInitialColor(int color) {}
    public void setLastColor(int color) {}
    public void showOpacityBar() {}
    public void hideOpacityBar() {}
    public void showHexaDecimalValue() {}
    public void hideHexaDecimalValue() {}

    public void show() {
        final int[] colors = {
            Color.parseColor("#EF4444"), Color.parseColor("#22C55E"), Color.parseColor("#38BDF8"),
            Color.parseColor("#EAB308"), Color.parseColor("#06B6D4"), Color.parseColor("#D946EF"),
            Color.parseColor("#0F172A"), Color.parseColor("#F8FAFC")
        };
        final String[] names = {"Красный", "Зелёный", "Синий", "Жёлтый", "Голубой", "Пурпурный", "Чёрный", "Белый"};
        new ModernDialog.Builder(context)
                .title("Выберите цвет")
                .items(names)
                .itemsCallback(new ModernDialog.ListCallback() {
                    @Override
                    public void onSelection(ModernDialog dialog, View itemView, int which, CharSequence text) {
                        if (listener != null) {
                            int c = colors[which];
                            listener.onColorPicked(c, String.format("#%06X", (0xFFFFFF & c)));
                        }
                    }
                })
                .negativeText(android.R.string.cancel)
                .show();
    }
}
