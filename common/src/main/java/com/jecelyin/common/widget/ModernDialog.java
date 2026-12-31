package com.jecelyin.common.widget;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.support.annotation.NonNull;
import android.support.annotation.ArrayRes;
import android.support.annotation.LayoutRes;
import android.support.annotation.StringRes;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import java.util.Collection;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

public class ModernDialog extends Dialog {

    public enum Action { POSITIVE, NEGATIVE, NEUTRAL }

    public interface SingleButtonCallback {
        void onClick(@NonNull ModernDialog dialog, @NonNull Action which);
    }

    public interface ListCallback {
        void onSelection(ModernDialog dialog, View itemView, int position, CharSequence text);
    }

    public interface ListCallbackSingleChoice {
        boolean onSelection(ModernDialog dialog, View itemView, int which, CharSequence text);
    }

    public interface InputCallback {
        void onInput(@NonNull ModernDialog dialog, CharSequence input);
    }

    public static abstract class ButtonCallback {
        public void onPositive(ModernDialog dialog) {}
        public void onNegative(ModernDialog dialog) {}
        public void onNeutral(ModernDialog dialog) {}
    }

    private EditText inputEditText;
    private View customViewRef;
    private int currentSelectedIndex = -1;
    private Button positiveBtn, negativeBtn, neutralBtn;
    private final LinearLayout rootContainer;

    private ModernDialog(@NonNull Context context, LinearLayout root) {
        super(context);
        this.rootContainer = root;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(root);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.90f);
            getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    public EditText getInputEditText() { return inputEditText; }
    public View getActionButton(Action action) {
        if (action == Action.POSITIVE) return positiveBtn;
        if (action == Action.NEGATIVE) return negativeBtn;
        return neutralBtn;
    }
    public View getView() { return rootContainer; }
    public View getCustomView() { return customViewRef; }
    public int getSelectedIndex() { return currentSelectedIndex; }

    private static int dp(Context ctx, float dp) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    private static boolean isDarkTheme(Context ctx) {
        TypedValue tv = new TypedValue();
        if (ctx.getTheme().resolveAttribute(android.R.attr.windowBackground, tv, true)) {
            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                int c = tv.data;
                double lum = (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)) / 255.0;
                return lum < 0.5;
            }
        }
        return true;
    }

    public static class Builder {
        private final Context context;
        private CharSequence title, content, inputHint, inputPrefill;
        private CharSequence positiveText, negativeText, neutralText;
        private CharSequence[] items;
        private int selectedIndex = -1, inputType = 0;
        private boolean singleChoice = false, hasInput = false, cancelable = true;
        private ListCallback listCallback;
        private ListCallbackSingleChoice listCallbackSingleChoice;
        private InputCallback inputCallback;
        private SingleButtonCallback onPositive, onNegative, onNeutral, onAny;
        private View customView;
        private RecyclerView.Adapter rvAdapter;
        private RecyclerView.LayoutManager rvLayoutManager;
        private ButtonCallback buttonCallback;
        private boolean autoDismiss = true;
        private OnDismissListener dismissListener;

        public Builder(@NonNull Context context) { this.context = context; }
        public Builder title(@StringRes int res) { if (res != 0) this.title = context.getString(res); return this; }
        public Builder title(CharSequence title) { this.title = title; return this; }
        public Builder icon(Object ignored) { return this; }
        public Builder content(@StringRes int res) { if (res != 0) this.content = context.getString(res); return this; }
        public Builder content(CharSequence content) { this.content = content; return this; }
        public Builder items(CharSequence... items) { this.items = items; return this; }
        public Builder items(@ArrayRes int itemsRes) { if (itemsRes != 0) this.items = context.getResources().getTextArray(itemsRes); return this; }
        public Builder items(Collection<?> collection) {
            if (collection != null) {
                this.items = new CharSequence[collection.size()];
                int i = 0;
                for (Object o : collection) this.items[i++] = o != null ? o.toString() : "";
            }
            return this;
        }
        public Builder adapter(RecyclerView.Adapter adapter, RecyclerView.LayoutManager lm) {
            this.rvAdapter = adapter;
            this.rvLayoutManager = lm;
            return this;
        }
        public Builder callback(ButtonCallback cb) { this.buttonCallback = cb; return this; }
        public Builder autoDismiss(boolean ad) { this.autoDismiss = ad; return this; }
        public Builder dividerColorRes(int res) { return this; }
        public Builder itemsCallback(ListCallback cb) { this.listCallback = cb; this.singleChoice = false; return this; }
        public Builder itemsCallbackSingleChoice(int idx, ListCallbackSingleChoice cb) { this.selectedIndex = idx; this.listCallbackSingleChoice = cb; this.singleChoice = true; return this; }
        public Builder input(CharSequence hint, CharSequence prefill, InputCallback cb) { this.hasInput = true; this.inputHint = hint; this.inputPrefill = prefill; this.inputCallback = cb; return this; }
        public Builder inputType(int type) { this.inputType = type; return this; }
        public Builder positiveText(@StringRes int res) { if (res != 0) this.positiveText = context.getString(res); return this; }
        public Builder positiveText(CharSequence text) { this.positiveText = text; return this; }
        public Builder negativeText(@StringRes int res) { if (res != 0) this.negativeText = context.getString(res); return this; }
        public Builder negativeText(CharSequence text) { this.negativeText = text; return this; }
        public Builder neutralText(@StringRes int res) { if (res != 0) this.neutralText = context.getString(res); return this; }
        public Builder neutralText(CharSequence text) { this.neutralText = text; return this; }
        public Builder onPositive(SingleButtonCallback cb) { this.onPositive = cb; return this; }
        public Builder onNegative(SingleButtonCallback cb) { this.onNegative = cb; return this; }
        public Builder onNeutral(SingleButtonCallback cb) { this.onNeutral = cb; return this; }
        public Builder onAny(SingleButtonCallback cb) { this.onAny = cb; return this; }
        public Builder customView(View view, boolean wrap) { this.customView = view; return this; }
        public Builder customView(@LayoutRes int layoutRes, boolean wrap) {
            if (layoutRes != 0) this.customView = LayoutInflater.from(context).inflate(layoutRes, null);
            return this;
        }
        public Builder dismissListener(OnDismissListener l) { this.dismissListener = l; return this; }
        public Builder cancelable(boolean c) { this.cancelable = c; return this; }

        public ModernDialog build() {
            final boolean dark = isDarkTheme(context);
            int bgColor = dark ? Color.parseColor("#EC121621") : Color.parseColor("#F7FFFFFF");
            int strokeColor = dark ? Color.parseColor("#3838BDF8") : Color.parseColor("#CBD5E1");
            int titleColor = dark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");
            int textColor = dark ? Color.parseColor("#CBD5E1") : Color.parseColor("#334155");
            int accentColor = dark ? Color.parseColor("#38BDF8") : Color.parseColor("#0284C7");
            int inputBgColor = dark ? Color.parseColor("#1B2130") : Color.parseColor("#F1F5F9");

            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(bgColor);
            cardBg.setCornerRadius(dp(context, 12));
            cardBg.setStroke(dp(context, 1), strokeColor);

            LinearLayout root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackground(cardBg);
            int pad = dp(context, 18);
            root.setPadding(pad, pad, pad, dp(context, 14));

            final ModernDialog dialog = new ModernDialog(context, root);
            dialog.setCancelable(cancelable);
            dialog.currentSelectedIndex = selectedIndex;
            dialog.setCanceledOnTouchOutside(cancelable);
            if (dismissListener != null) dialog.setOnDismissListener(dismissListener);

            if (!TextUtils.isEmpty(title)) {
                TextView tvTitle = new TextView(context);
                tvTitle.setText(title);
                tvTitle.setTextColor(titleColor);
                tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
                tvTitle.setPadding(0, 0, 0, dp(context, 12));
                root.addView(tvTitle);
            }

            if (!TextUtils.isEmpty(content)) {
                ScrollView sv = new ScrollView(context);
                TextView tvContent = new TextView(context);
                tvContent.setText(content);
                tvContent.setTextColor(textColor);
                tvContent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                tvContent.setLineSpacing(dp(context, 2), 1.0f);
                sv.addView(tvContent);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
                lp.bottomMargin = dp(context, 14);
                root.addView(sv, lp);
            }

            if (items != null && items.length > 0) {
                ListView lv = new ListView(context);
                lv.setDivider(new ColorDrawable(dark ? Color.parseColor("#1E2636") : Color.parseColor("#E2E8F0")));
                lv.setDividerHeight(dp(context, 1));
                ArrayAdapter<CharSequence> adapter = new ArrayAdapter<CharSequence>(context, android.R.layout.simple_list_item_1, items) {
                    @NonNull
                    @Override
                    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                        TextView tv = (TextView) super.getView(position, convertView, parent);
                        tv.setTextColor(position == selectedIndex ? accentColor : titleColor);
                        tv.setTypeface(position == selectedIndex ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                        tv.setPadding(dp(context, 6), dp(context, 11), dp(context, 6), dp(context, 11));
                        return tv;
                    }
                };
                lv.setAdapter(adapter);
                lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    // update selectedIndex
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                        dialog.currentSelectedIndex = position;
                        if (singleChoice && listCallbackSingleChoice != null) {
                            listCallbackSingleChoice.onSelection(dialog, view, position, items[position]);
                        } else if (listCallback != null) {
                            listCallback.onSelection(dialog, view, position, items[position]);
                        }
                        dialog.dismiss();
                    }
                });
                int maxH = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.55f);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, items.length > 8 ? maxH : ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = dp(context, 12);
                root.addView(lv, lp);
            }

            if (hasInput) {
                EditText et = new EditText(context);
                if (!TextUtils.isEmpty(inputHint)) et.setHint(inputHint);
                if (!TextUtils.isEmpty(inputPrefill)) {
                    et.setText(inputPrefill);
                    et.setSelection(inputPrefill.length());
                }
                if (inputType != 0) et.setInputType(inputType);
                et.setTextColor(titleColor);
                et.setHintTextColor(textColor);
                et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                GradientDrawable inBg = new GradientDrawable();
                inBg.setColor(inputBgColor);
                inBg.setCornerRadius(dp(context, 8));
                inBg.setStroke(dp(context, 1), accentColor);
                et.setBackground(inBg);
                et.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = dp(context, 14);
                root.addView(et, lp);
                dialog.inputEditText = et;
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
                }
            }

            if (rvAdapter != null) {
                RecyclerView rv = new RecyclerView(context);
                rv.setLayoutManager(rvLayoutManager != null ? rvLayoutManager : new android.support.v7.widget.LinearLayoutManager(context));
                rv.setAdapter(rvAdapter);
                int maxH = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.55f);
                LinearLayout.LayoutParams rvlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, maxH);
                rvlp.bottomMargin = dp(context, 12);
                root.addView(rv, rvlp);
            }
            if (customView != null) {
                dialog.customViewRef = customView;
                if (customView.getParent() instanceof ViewGroup) ((ViewGroup) customView.getParent()).removeView(customView);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = dp(context, 14);
                root.addView(customView, lp);
            }

            if (!TextUtils.isEmpty(neutralText) || !TextUtils.isEmpty(negativeText) || !TextUtils.isEmpty(positiveText)) {
                LinearLayout btnBar = new LinearLayout(context);
                btnBar.setOrientation(LinearLayout.HORIZONTAL);
                btnBar.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
                btnBar.setPadding(0, dp(context, 4), 0, 0);

                if (!TextUtils.isEmpty(neutralText)) {
                    dialog.neutralBtn = makeActionButton(context, neutralText, false, dark, accentColor, textColor);
                    dialog.neutralBtn.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            if (onNeutral != null) onNeutral.onClick(dialog, Action.NEUTRAL);
                            if (buttonCallback != null) buttonCallback.onNeutral(dialog);
                            if (onAny != null) onAny.onClick(dialog, Action.NEUTRAL);
                            dialog.dismiss();
                        }
                    });
                    btnBar.addView(dialog.neutralBtn);
                }
                if (!TextUtils.isEmpty(negativeText)) {
                    dialog.negativeBtn = makeActionButton(context, negativeText, false, dark, accentColor, textColor);
                    dialog.negativeBtn.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            if (onNegative != null) onNegative.onClick(dialog, Action.NEGATIVE);
                            if (buttonCallback != null) buttonCallback.onNegative(dialog);
                            if (onAny != null) onAny.onClick(dialog, Action.NEGATIVE);
                            dialog.dismiss();
                        }
                    });
                    btnBar.addView(dialog.negativeBtn);
                }
                if (!TextUtils.isEmpty(positiveText)) {
                    dialog.positiveBtn = makeActionButton(context, positiveText, true, dark, accentColor, textColor);
                    dialog.positiveBtn.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            if (hasInput && inputCallback != null && dialog.inputEditText != null) inputCallback.onInput(dialog, dialog.inputEditText.getText());
                            if (onPositive != null) onPositive.onClick(dialog, Action.POSITIVE);
                            if (buttonCallback != null) buttonCallback.onPositive(dialog);
                            if (onAny != null) onAny.onClick(dialog, Action.POSITIVE);
                            dialog.dismiss();
                        }
                    });
                    btnBar.addView(dialog.positiveBtn);
                }
                root.addView(btnBar);
            }
            return dialog;
        }

        private Button makeActionButton(Context ctx, CharSequence text, boolean primary, boolean dark, int accentColor, int secondaryText) {
            Button btn = new Button(ctx);
            btn.setText(text);
            btn.setAllCaps(false);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            btn.setTypeface(primary ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            btn.setTextColor(primary ? (dark ? Color.parseColor("#0B0F17") : Color.WHITE) : secondaryText);
            btn.setMinimumHeight(dp(ctx, 38));
            btn.setMinHeight(dp(ctx, 38));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(ctx, 8));
            if (primary) {
                bg.setColor(accentColor);
            } else {
                bg.setColor(dark ? Color.parseColor("#1D2434") : Color.parseColor("#E2E8F0"));
                bg.setStroke(dp(ctx, 1), dark ? Color.parseColor("#2E384D") : Color.parseColor("#CBD5E1"));
            }
            btn.setBackground(bg);
            btn.setPadding(dp(ctx, 16), dp(ctx, 6), dp(ctx, 16), dp(ctx, 6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = dp(ctx, 10);
            btn.setLayoutParams(lp);
            return btn;
        }

        public ModernDialog show() {
            ModernDialog d = build();
            d.show();
            return d;
        }
    }
}
