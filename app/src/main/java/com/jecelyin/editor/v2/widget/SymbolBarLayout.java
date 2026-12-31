package com.jecelyin.editor.v2.widget;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.jecelyin.editor.v2.Pref;
import com.jecelyin.editor.v2.R;
import com.jecelyin.editor.v2.common.Command;

import org.apmem.tools.layouts.FlowLayout;

public class SymbolBarLayout extends FlowLayout implements View.OnClickListener {
    private OnSymbolCharClickListener onSymbolCharClickListener;
    private String[] charList;

    public interface OnSymbolCharClickListener {
        void onClick(View v, String text);
    }

    public SymbolBarLayout(Context context) {
        super(context);
        init();
    }

    public SymbolBarLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        init();
    }

    public SymbolBarLayout(Context context, AttributeSet attributeSet, int defStyle) {
        super(context, attributeSet, defStyle);
        init();
    }

    private void init() {
        String symbol = Pref.getInstance(getContext()).getSymbol();
        charList = TextUtils.split(symbol, "\n");
        makeItemViews(getContext());
    }

    private void makeItemViews(Context context) {
        if (charList == null || charList.length == 0)
            return;

        LayoutInflater inflater = LayoutInflater.from(context);

        TextView tv;
        for (String str : charList) {
            tv = (TextView) inflater.inflate(R.layout.symbol_item, this, false);
            tv.setText(str);

            tv.setOnClickListener(this);
            addView(tv);
        }
    }

    @Override
    public void onClick(View v) {
        if (onSymbolCharClickListener == null)
            return;

        String str = ((TextView)v).getText().toString();
        if ("\\t".equals(str)) {
            str = "\t";
        } else if ("\\n".equals(str)) {
            str = "\n";
        }
        onSymbolCharClickListener.onClick(v, str);
    }

    public void setOnSymbolCharClickListener(OnSymbolCharClickListener listener) {
        this.onSymbolCharClickListener = listener;
    }
}
