package com.azeesoft.lib.colorpicker;
import android.app.AlertDialog; import android.content.Context; import android.graphics.Color;
public class ColorPickerDialog {
    public static final int LIGHT_THEME = 1, DARK_THEME = 2;
    public interface OnColorPickedListener { void onColorPicked(int color, String hexVal); }
    private final Context ctx; private OnColorPickedListener listener;
    private ColorPickerDialog(Context c) { this.ctx = c; }
    public static ColorPickerDialog createColorPickerDialog(Context c, int theme) { return new ColorPickerDialog(c); }
    public void setOnColorPickedListener(OnColorPickedListener l) { this.listener = l; }
    public void setLastColor(String hex) {}
    public void show() {
        final String[] names = {"Red", "Green", "Blue", "Yellow", "Cyan", "Magenta", "Black", "White"};
        final String[] hexes = {"#FF0000", "#00FF00", "#0000FF", "#FFFF00", "#00FFFF", "#FF00FF", "#000000", "#FFFFFF"};
        new AlertDialog.Builder(ctx).setTitle("Color").setItems(names, (d, i) -> {
            if (listener != null) listener.onColorPicked(Color.parseColor(hexes[i]), hexes[i]);
        }).show();
    }
}