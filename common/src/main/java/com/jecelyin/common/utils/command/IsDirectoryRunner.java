package com.jecelyin.common.utils.command;

import android.support.annotation.NonNull;

import java.util.List;

public abstract class IsDirectoryRunner extends Runner<Boolean> {
    private final String path;

    public IsDirectoryRunner(String path) {
        this.path = path;
    }

    @Override
    public String command() {
        return "if [ -d \"" + path + "\" ]; then echo \"yes\"; else echo \"no\"; fi";
    }

    @Override
    protected void process(List<String> results, @NonNull String errors) {
        onResult(!results.isEmpty() && "yes".equals(results.get(0)), errors);
    }

}
