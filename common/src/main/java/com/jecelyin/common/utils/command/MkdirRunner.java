package com.jecelyin.common.utils.command;

import android.support.annotation.NonNull;

import java.util.List;

public class MkdirRunner extends Runner<Boolean> {
    private final String path;

    public MkdirRunner(String path) {
        this.path = path;
    }

    @Override
    public String command() {
        return "mkdir -p \"" + path + "\"";
    }

    @Override
    protected void process(List<String> results, @NonNull String errors) {
        onResult(results.isEmpty(), errors);
    }

    @Override
    public void onResult(Boolean result, @NonNull String errors) {

    }
}
