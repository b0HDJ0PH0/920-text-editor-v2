package com.jecelyin.common.utils.command;

import android.support.annotation.NonNull;
import android.text.TextUtils;

import java.util.List;

public class CopyRunner extends Runner<Boolean> {
    private final String source;
    private final String destination;
    private final String mode;

    public CopyRunner(String source, String destination, String mode) {
        this.source = source;
        this.destination = destination;
        this.mode = mode;
    }

    @Override
    public String command() {
        String cmd = "cp -f \"" + source + "\" \"" + destination + "\"";
        if (!TextUtils.isEmpty(mode)) {
            cmd += ";chmod " + mode + "\"" + destination + "\"";
        }
        return cmd;
    }

    @Override
    protected void process(List<String> result, @NonNull String errors) {
        onResult(result.isEmpty(), errors);
    }

    @Override
    public void onResult(Boolean result, @NonNull String errors) {

    }
}
