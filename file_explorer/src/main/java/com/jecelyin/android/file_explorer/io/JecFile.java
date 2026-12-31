package com.jecelyin.android.file_explorer.io;

import android.os.Parcelable;

import com.jecelyin.common.listeners.BoolResultListener;
import com.jecelyin.android.file_explorer.listener.FileListResultListener;
import com.jecelyin.android.file_explorer.listener.ProgressUpdateListener;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public abstract class JecFile implements Parcelable
{

    public JecFile(String pathname) {
        if (pathname == null) {
            throw new NullPointerException();
        }
    }

    public JecFile(String parent, String child) {
        if (child == null) {
            throw new NullPointerException();
        }
    }

    public JecFile(JecFile parent, String child) {
        if (child == null) {
            throw new NullPointerException();
        }
    }

    public abstract JecFile newFile(String filename);

    public abstract String getName();

    public abstract String getParent();

    public abstract JecFile getParentFile();

    public abstract String getPath();

    public abstract String getAbsolutePath();

    public abstract JecFile getAbsoluteFile();

    public abstract boolean canRead();

    public abstract boolean canWrite();

    public abstract boolean exists();

    public abstract boolean isDirectory();

    public abstract boolean isFile();

    public abstract long lastModified();

    public abstract long length();

    public abstract void delete(BoolResultListener listener);

    public abstract void listFiles(FileListResultListener listener);

    public abstract void mkdirs(BoolResultListener listener);

    public abstract void renameTo(JecFile dest, BoolResultListener listener);

    public abstract void copyTo(JecFile dest, BoolResultListener listener);

    public abstract void upload(LocalFile file, BoolResultListener resultListener, ProgressUpdateListener progressUpdateListener);

    public abstract OutputStream getOutputStream() throws IOException;

    public abstract InputStream getInputStream() throws IOException;

    public String toString() {
        return getPath();
    }

    public String getExtension() {
        String ret = getName();
        if (ret == null)
            return "";
        if (ret.indexOf(".") > -1)
            return ret.substring(ret.lastIndexOf(".") + 1);
        else
            return "";
    }

}
