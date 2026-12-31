package com.jecelyin.editor.v2.ui.dialog;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.jecelyin.editor.v2.Pref;
import com.jecelyin.editor.v2.R;
import com.jecelyin.editor.v2.ThemeList;
import com.jecelyin.editor.v2.ui.MainActivity;

public abstract class AbstractDialog {
    protected final Context context;

    public AbstractDialog(Context context) {
        this.context = context;
    }

    protected MaterialDialog.Builder getDialogBuilder() {
        return new MaterialDialog.Builder(context);
    }

    protected void handleDialog(MaterialDialog dlg) {
        dlg.setCanceledOnTouchOutside(true);
        dlg.setCancelable(true);
        try {
            ThemeList.Theme t = Pref.getInstance(context).getThemeInfo();
            boolean isDark = (t == null || t.isDark);
            int bgRes = isDark ? R.drawable.bg_dialog_glass_dark : R.drawable.bg_dialog_glass_light;
            int btnRes = isDark ? R.drawable.bg_dialog_btn_dark : R.drawable.bg_dialog_btn_light;
            if (dlg.getWindow() != null) {
                dlg.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            View root = dlg.getView();
            if (root != null) {
                root.setBackgroundResource(bgRes);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    root.setClipToOutline(true);
                }
                if (root instanceof ViewGroup) {
                    ViewGroup vg = (ViewGroup) root;
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        vg.getChildAt(i).setBackgroundColor(Color.TRANSPARENT);
                    }
                }
            }
            for (DialogAction action : DialogAction.values()) {
                TextView btn = dlg.getActionButton(action);
                if (btn != null && btn.getVisibility() == View.VISIBLE) {
                    btn.setBackgroundResource(btnRes);
                    btn.setAllCaps(false);
                }
            }
        } catch (Exception ignored) {
        }
    }

    protected MainActivity getMainActivity() {
        return (MainActivity) context;
    }

    abstract public void show();
}
