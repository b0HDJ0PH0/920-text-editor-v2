package com.jecelyin.editor.v2.ui.dialog;

import android.content.Context;
import com.jecelyin.common.widget.ModernDialog;
import com.jecelyin.editor.v2.ui.MainActivity;

public abstract class AbstractDialog {
    protected final Context context;

    public AbstractDialog(Context context) {
        this.context = context;
    }

    protected ModernDialog.Builder getDialogBuilder() {
        return new ModernDialog.Builder(context);
    }

    protected void handleDialog(ModernDialog dlg) {
        if (dlg != null) {
            dlg.setCanceledOnTouchOutside(true);
            dlg.setCancelable(true);
        }
    }

    protected MainActivity getMainActivity() {
        return (MainActivity) context;
    }

    abstract public void show();
}
