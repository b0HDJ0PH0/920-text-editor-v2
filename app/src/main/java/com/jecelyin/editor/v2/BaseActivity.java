package com.jecelyin.editor.v2;

import com.jecelyin.common.app.JecApp;

public class BaseActivity extends FullScreenActivity {

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ((JecApp)getApplication()).watch(this);
    }

}
