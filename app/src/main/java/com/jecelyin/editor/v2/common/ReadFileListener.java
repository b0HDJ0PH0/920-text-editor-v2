package com.jecelyin.editor.v2.common;

public interface ReadFileListener {
    void onStart();
    void onDone(StringBuilder stringBuilder, String encoding, Throwable throwable);
}
