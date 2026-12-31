package com.jecelyin.common.utils.command;

import android.support.annotation.NonNull;

import java.util.List;

public class MountFileSystemRWRunner extends Runner<String> {
    private final String path;

    public MountFileSystemRWRunner(String path) {
        this.path = path;
    }

    @Override
    public String command() {
        return "mount";
    }

    @Override
    protected void process(List<String> results, @NonNull String errors) {
        String mountPoint = "", types = null;
        for (String line : results) {
            String[] words = line.split(" ");

            if (words.length >= 4 && path.contains(words[1])) {

                if (words[1].length() > mountPoint.length()) {
                    mountPoint = words[1];
                    types = words[3];
                }
            }
        }

        if (!mountPoint.equals("") && types != null) {
            final String mountPointPath = mountPoint;
            
            if (types.contains("rw")) {
                
                onResult(null, errors);
            } else if (types.contains("ro")) {
                
                ShellDaemon.getShell().addCommand(new Runner<Boolean>() {
                    @Override
                    public String command() {
                        return "mount -o rw,remount " + mountPointPath;
                    }

                    @Override
                    protected void process(List result, @NonNull String errors) {
                        onResult(result.isEmpty(), errors);
                    }

                    @Override
                    public void onResult(Boolean result, @NonNull String errors) {
                        MountFileSystemRWRunner.this.onResult(result ? mountPointPath : null, errors);
                    }
                });
            }
        } else {
            onResult(null, "");
        }
    }

    @Override
    public void onResult(String mountPoint, @NonNull String errors) {

    }

}
