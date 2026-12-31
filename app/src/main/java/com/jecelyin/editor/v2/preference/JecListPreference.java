package com.jecelyin.editor.v2.preference;

import android.content.Context;
import android.preference.ListPreference;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.AttributeSet;
import android.view.View;
import com.jecelyin.common.widget.ModernDialog;

public class JecListPreference extends ListPreference {
    private RecyclerView.Adapter customAdapter;

    public JecListPreference(Context context) { super(context); }
    public JecListPreference(Context context, AttributeSet attrs) { super(context, attrs); }
    public JecListPreference(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }
    public JecListPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) { super(context, attrs, defStyleAttr, defStyleRes); }

    public void setAdapter(RecyclerView.Adapter adapter) {
        this.customAdapter = adapter;
    }

    @Override
    protected void showDialog(android.os.Bundle state) {
        if (customAdapter != null) {
            new ModernDialog.Builder(getContext())
                    .title(getDialogTitle() != null ? getDialogTitle() : getTitle())
                    .adapter(customAdapter, new LinearLayoutManager(getContext()))
                    .negativeText(android.R.string.cancel)
                    .show();
            return;
        }
        CharSequence[] entries = getEntries();
        final CharSequence[] values = getEntryValues();
        int idx = findIndexOfValue(getValue());
        new ModernDialog.Builder(getContext())
                .title(getDialogTitle() != null ? getDialogTitle() : getTitle())
                .items(entries)
                .itemsCallbackSingleChoice(idx, new ModernDialog.ListCallbackSingleChoice() {
                    @Override
                    public boolean onSelection(ModernDialog dialog, View itemView, int which, CharSequence text) {
                        if (values != null && which >= 0 && which < values.length) {
                            String val = values[which].toString();
                            if (callChangeListener(val)) setValue(val);
                        } else if (callChangeListener(which)) {
                            setValueIndex(which);
                        }
                        return true;
                    }
                })
                .negativeText(android.R.string.cancel)
                .show();
    }
}
