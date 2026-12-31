package com.jecelyin.editor.v2.ui;

import android.content.Context;
import android.support.annotation.NonNull;
import android.view.View;

import com.jecelyin.common.widget.ModernDialog;
import com.jecelyin.common.widget.ModernDialog;
import com.jecelyin.editor.v2.R;
import com.jecelyin.common.utils.DBHelper;

import java.util.ArrayList;

public class RecentFilesManager implements ModernDialog.ListCallback, ModernDialog.SingleButtonCallback {
    private final DBHelper dbHelper;
    private OnFileItemClickListener onFileItemClickListener;
    private ArrayList<DBHelper.RecentFileItem> list;

    static interface OnFileItemClickListener {
        void onClick(DBHelper.RecentFileItem item);
    }

    public RecentFilesManager(Context context) {
        dbHelper = DBHelper.getInstance(context.getApplicationContext());
    }

    public void show(Context context) {
        list = dbHelper.getRecentFiles();

        String[] items = new String[list.size()];
        for(int i=list.size()-1; i>=0; i--) {
            items[i] = list.get(i).path;
        }
        new ModernDialog.Builder(context)
                .items(items)
                .dividerColorRes(R.color.md_divider_black)
                .negativeText(R.string.clear_history)
                .onNegative(this)
                .positiveText(R.string.close)
                .title(R.string.recent_files)
                .itemsCallback(this)
                .show();
    }

    @Override
    public void onClick(@NonNull ModernDialog dialog, @NonNull ModernDialog.Action which) {
        if (which == ModernDialog.Action.NEGATIVE) {
            dbHelper.clearRecentFiles();
        }
    }

    @Override
    public void onSelection(ModernDialog materialDialog, View view, int i, CharSequence charSequence) {
        materialDialog.dismiss();
        if(onFileItemClickListener == null)
            return;
        DBHelper.RecentFileItem item = list.get(i);
        onFileItemClickListener.onClick(item);
    }

    public void setOnFileItemClickListener(OnFileItemClickListener onFileItemClickListener) {
        this.onFileItemClickListener = onFileItemClickListener;
    }
}
