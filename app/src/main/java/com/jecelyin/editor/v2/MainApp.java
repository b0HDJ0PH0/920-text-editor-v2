package com.jecelyin.editor.v2;

import com.jecelyin.common.app.JecApp;
import com.squareup.leakcanary.LeakCanary;
import com.squareup.leakcanary.RefWatcher;

public class MainApp extends JecApp {
    private RefWatcher refWatcher;

    @Override
    protected void installMonitor() {
        if (LeakCanary.isInAnalyzerProcess(this)) {

            return;
        }
        refWatcher = LeakCanary.install(this);

    }

    @Override
    public void watch(Object object) {
        if (refWatcher != null)
            refWatcher.watch(object);
    }

}
