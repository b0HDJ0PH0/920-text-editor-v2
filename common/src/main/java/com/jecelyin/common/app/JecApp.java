package com.jecelyin.common.app;

import android.app.Application;
import android.content.Context;
import android.os.StrictMode;
import android.util.Log;

import com.jecelyin.common.app.crash.CrashUtils;
import com.jecelyin.common.utils.L;
import com.jecelyin.common.utils.SysUtils;

public abstract class JecApp extends Application implements Thread.UncaughtExceptionHandler {
    private static Context context;
    private static long startupTimestamp;

    @Override
    public void onCreate() {
        super.onCreate();
        context = getApplicationContext();

        if (startupTimestamp == 0)
            startupTimestamp = System.currentTimeMillis();

        if (SysUtils.isDebug(this))
        {
            L.debug = true;
            
            StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
            builder.detectAll();
            builder.penaltyLog();
            StrictMode.setVmPolicy(builder.build());
        }
        
        Thread.setDefaultUncaughtExceptionHandler(this);
        
        if (!SysUtils.isMonkeyRunner(this))
            installMonitor();
    }

    @Override
    public void uncaughtException(Thread thread, final Throwable ex)
    {
        Log.e("uncaughtException", "#ERROR: " + ex.getMessage(), ex);

        CrashUtils.saveException(getApplicationContext(), ex, thread);
        CrashReportDialogActivity.startActivity(this, ex);

        System.exit(1);
    }

    public static Context getContext() {
        return context;
    }

    public static long getStartupTimestamp() {
        return startupTimestamp;
    }

    abstract protected void installMonitor();

    abstract public void watch(Object object);
}
