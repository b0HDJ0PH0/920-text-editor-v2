package com.jecelyin.editor.v2.ui.dialog;

import android.content.Context;
import android.view.View;

import com.afollestad.materialdialogs.MaterialDialog;
import com.jecelyin.editor.v2.R;
import com.jecelyin.editor.v2.common.Command;

public class CharsetsDialog extends AbstractDialog {
    private static final String[] NAMES = new String[]{
        "UTF-8",
        "UTF-16LE",
        "UTF-16BE",
        "Windows-1251",
        "KOI8-R",
        "ISO-8859-1"
    };

    public CharsetsDialog(Context context) {
        super(context);
    }

    @Override
    public void show() {
        MaterialDialog dlg = getDialogBuilder()
                .items(NAMES)
                .title(R.string.reopen_with_encoding)
                .itemsCallback(new MaterialDialog.ListCallback() {
                    @Override
                    public void onSelection(MaterialDialog materialDialog, View view, int i, CharSequence charSequence) {
                        Command command = new Command(Command.CommandEnum.RELOAD_WITH_ENCODING);
                        command.object = NAMES[i];
                        getMainActivity().doCommand(command);
                    }
                })
                .positiveText(R.string.cancel)
                .show();

        handleDialog(dlg);
    }
}
