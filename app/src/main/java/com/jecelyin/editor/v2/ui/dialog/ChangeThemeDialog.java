package com.jecelyin.editor.v2.ui.dialog;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import com.afollestad.materialdialogs.MaterialDialog;
import com.jecelyin.common.utils.UIUtils;
import com.jecelyin.editor.v2.Pref;
import com.jecelyin.editor.v2.R;
import com.jecelyin.editor.v2.ui.MainActivity;
import com.jecelyin.editor.v2.ThemeList;

public class ChangeThemeDialog extends AbstractDialog {
    public ChangeThemeDialog(Context context) {
        super(context);
    }

    @Override
    public void show() {
        int length = ThemeList.themes.length;
        final String[] names = new String[length];
        int themeIndex = Pref.getInstance(context).getTheme();

        ThemeList.Theme theme;
        for (int i = 0; i < length; i++) {
            theme = ThemeList.themes[i];
            names[i] = theme.title + (theme.isDark ? " (" + context.getString(R.string.dark) + ")" : "");
        }

        MaterialDialog dlg = getDialogBuilder()
            .items(names)
            .title(R.string.change_theme)
            .itemsCallbackSingleChoice(themeIndex, new MaterialDialog.ListCallbackSingleChoice() {

                @Override
                public boolean onSelection(MaterialDialog materialDialog, View view, final int i, CharSequence charSequence) {
                    materialDialog.dismiss();
                    UIUtils.showConfirmDialog(context, R.string.confirm_change_theme_message, new UIUtils.OnClickCallback() {
                        @Override
                        public void onOkClick() {
                            Pref.getInstance(context).setTheme(i);
                            restartApp();
                        }
                    });

                    return true;
                }
            })
            .show();
        handleDialog(dlg);
    }

    private void restartApp() {
        Intent it = new Intent(context, MainActivity.class);
        it.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(it);
    }
}
