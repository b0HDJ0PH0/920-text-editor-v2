package com.jecelyin.common.utils.command;

import android.support.annotation.NonNull;

import java.util.List;

public class MountFileSystemRORunner extends Runner<Boolean> {
    private final String path;

    public MountFileSystemRORunner(String path) {
        this.path = path;
    }

    @Override
    public String command() {
        return "umount -r \"" + path + "\"";
    }

    @Override
    protected void process(List<String> results, @NonNull String errors) {
        onResult(results.isEmpty(), errors);
    }

    @Override
    public void onResult(Boolean results, @NonNull String errors) {

    }

}
