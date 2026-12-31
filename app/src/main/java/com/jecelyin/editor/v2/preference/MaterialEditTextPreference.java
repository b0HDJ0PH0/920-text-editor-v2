package com.jecelyin.editor.v2.preference;

import android.content.Context;
import android.preference.EditTextPreference;
import android.support.annotation.NonNull;
import android.util.AttributeSet;
import android.widget.EditText;
import com.jecelyin.common.widget.ModernDialog;

public class MaterialEditTextPreference extends EditTextPreference {
    private EditText mEditText;
    private ModernDialog mDialog;

    public MaterialEditTextPreference(Context context) { super(context); init(context, null); }
    public MaterialEditTextPreference(Context context, AttributeSet attrs) { super(context, attrs); init(context, attrs); }
    public MaterialEditTextPreference(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(context, attrs); }

    private void init(Context context, AttributeSet attrs) {
        mEditText = new EditText(context, attrs);
    }

    @Override
    public EditText getEditText() { return mEditText; }

    protected void onPrepareDialogBuilder(ModernDialog.Builder builder) {}

    @Override
    protected void showDialog(android.os.Bundle state) {
        mDialog = new ModernDialog.Builder(getContext())
                .title(getDialogTitle())
                .input(null, getText(), new ModernDialog.InputCallback() {
                    @Override
                    public void onInput(@NonNull ModernDialog dialog, CharSequence input) {
                        String val = input != null ? input.toString() : "";
                        if (callChangeListener(val)) setText(val);
                    }
                })
                .inputType(mEditText != null ? mEditText.getInputType() : 0)
                .positiveText(getPositiveButtonText() != null ? getPositiveButtonText() : getContext().getString(android.R.string.ok))
                .negativeText(getNegativeButtonText() != null ? getNegativeButtonText() : getContext().getString(android.R.string.cancel))
                .show();
    }
}
