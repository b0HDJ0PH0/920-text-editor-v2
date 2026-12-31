package com.jecelyin.editor.v2.ui.dialog;

import android.content.Context;

import com.jecelyin.common.widget.ModernDialog;
import com.jecelyin.editor.v2.R;

public class SaveConfirmDialog extends AbstractDialog {
    private final ModernDialog.SingleButtonCallback callback;
    private final String filename;

    public SaveConfirmDialog(Context context, String filename, ModernDialog.SingleButtonCallback callback) {
        super(context);
        this.callback = callback;
        this.filename = filename;
    }

    @Override
    public void show() {
        ModernDialog dlg = getDialogBuilder().title(R.string.confirm_save)
                .content(context.getString(R.string.confirm_save_msg, filename))
                .positiveText(R.string.yes)
                .negativeText(R.string.no)
                .neutralText(R.string.cancel)
                .onPositive(callback)
                .onNegative(callback)
                .show();
        handleDialog(dlg);
    }
}
