package com.jecelyin.common.utils;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Environment;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

public class SysUtils {
    public static final boolean MONKEY_RUNNER_MODE = false;
    
    public static Object getBuildConfigValue(Context context, String fieldName) {
        try {
            Class<?> clazz = Class.forName(context.getPackageName() + ".BuildConfig");
            Field field = clazz.getField(fieldName);
            return field.get(null);
        } catch (Exception e) {

        }
        return null;
    }

    public static boolean isDebug(Context context) {
        Object result = getBuildConfigValue(context, "DEBUG");
        return result != null && ((boolean)result);
    }

    public static boolean isMonkeyRunner(Context context) {
        return isDebug(context) && MONKEY_RUNNER_MODE;
    }

    public static int dpAsPixels(Context context, int dp)
    {
        Resources resources = context.getResources();
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, resources.getDisplayMetrics());
    }

    public static File getCacheDir(Context context) {
        File cacheDir;
        if (Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())
                || !Environment.isExternalStorageRemovable()) {
            cacheDir = context.getExternalCacheDir();
            if(cacheDir == null)
                cacheDir = context.getCacheDir();
        } else {
            cacheDir = context.getCacheDir();
        }
        return cacheDir;
    }

    public static File getFileDir(Context context) {
        File fileDir;
        if (Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())
                || !Environment.isExternalStorageRemovable()) {
            fileDir = context.getExternalFilesDir(null);
            if(fileDir == null)
                fileDir = context.getFilesDir();
        } else {
            fileDir = context.getFilesDir();
        }
        return fileDir;
    }

    public static String getVersionName(Context context) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            L.e(e);
            return null;
        }
    }

    public static boolean isUIThread() {
        return Looper.getMainLooper().getThread() == Thread.currentThread();
    }

    public static void startWebView(Context context, String url) {
        Uri uri = Uri.parse(url);
        Intent launchBrowser = new Intent(Intent.ACTION_VIEW, uri);
        context.startActivity(launchBrowser);
    }

    public static boolean isNetworkAvailable(Context context) {
        try {
            ConnectivityManager connectivityManager
                    = (ConnectivityManager) context.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            return activeNetworkInfo != null && activeNetworkInfo.isConnected();
        } catch (Exception e) {
            return false;
        }
    }

    public static byte[] getSignature(Context context) {
        PackageInfo packageInfo = null;
        try {
            packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), PackageManager.GET_SIGNATURES);
        } catch (PackageManager.NameNotFoundException e) {
            L.e(e);
        }
        if (packageInfo == null || packageInfo.signatures == null)
            return null;
        Signature signature = packageInfo.signatures[0];
        return signature.toByteArray();
    }

    public static String getAppStoragePath(Context context) {
        File path = new File(getInternalStorageDirectory(), context.getPackageName());
        if (!path.exists()) {
            path.mkdirs();
        }
        return path.getPath();
    }

    public boolean isInternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        if (Environment.MEDIA_MOUNTED.equals(state)) {
            return true;
        }
        return false;
    }

    public boolean isInternalStorageReadable() {
        String state = Environment.getExternalStorageState();
        if (Environment.MEDIA_MOUNTED.equals(state) ||
                Environment.MEDIA_MOUNTED_READ_ONLY.equals(state)) {
            return true;
        }
        return false;
    }

    public static String getInternalStorageDirectory() {
        File file;
        String path = System.getenv("EXTERNAL_STORAGE");
        if (!TextUtils.isEmpty(path)) {
            file = new File(path);
            if (file.exists())
                return path;
        }
        return Environment.getExternalStorageDirectory().getPath();
    }

    public static List<String> getStorageDirectories(boolean removableStorageOnly)
    {
        List<String> list = new ArrayList<String>();
        String internalPath = getInternalStorageDirectory();

        BufferedReader buf_reader = null;
        try {
            buf_reader = new BufferedReader(new FileReader("/proc/mounts"));
            String line;
            while ((line = buf_reader.readLine()) != null) {
                StringTokenizer tokens = new StringTokenizer(line, " ");
                String unused = tokens.nextToken(); 
                String mountPoint = tokens.nextToken(); 

                unused = tokens.nextToken(); 
                if ("tmpfs".equals(unused))
                    continue;
                List<String> flags = Arrays.asList(tokens.nextToken().split(",")); 
                boolean readonly = flags.contains("ro");

                if (removableStorageOnly && mountPoint.equals(internalPath)) {
                } else if (mountPoint.startsWith("/mnt/") || mountPoint.startsWith("/storage")
                        || mountPoint.startsWith("/sdcard")){
                    list.add(mountPoint);
                }
            }

        } catch (Exception ex) {
            L.e(ex);
        } finally {
            if (buf_reader != null) {
                try {
                    buf_reader.close();
                } catch (IOException ex) {}
            }
        }
        return list;
    }

    public static boolean isRemovableMediaStoragePath(String path) {
        List<String> directories = getStorageDirectories(true);

        for (String directory : directories) {
            if (path.startsWith(directory))
                return true;
        }

        return false;
    }
}
