package com.jecelyin.android.file_explorer;

import android.support.v7.view.ActionMode;

public interface FileExplorerView {
    ActionMode startActionMode(ActionMode.Callback callback);

    void setSelectAll(boolean checked);

    void refresh();

    void finish();
}
