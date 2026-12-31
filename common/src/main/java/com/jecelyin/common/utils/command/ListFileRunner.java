package com.jecelyin.common.utils.command;

import android.support.annotation.NonNull;
import android.text.TextUtils;

import com.jecelyin.common.utils.FileInfo;
import com.jecelyin.common.utils.L;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public abstract class ListFileRunner extends Runner<List<FileInfo>> {
    private final String path;
    private String errors;
    private ArrayList<FileInfo> mFiles;
    final Object locker = new Object();

    public ListFileRunner(String path) {
        this.path = path;
    }

    @Override
    public String command() {
        return "ls -la \"" + path + "\"";
    }

    @Override
    protected void process(List<String> results, String errors) {
        this.errors = errors;
        mFiles = new ArrayList<>();
        for (String result : results) {
            eachResults(result);
        }
        onResult(mFiles, this.errors);
    }

    private void eachResults(String result) {
        String line = result.trim();

        if (line.isEmpty()) {
            return;
        }

        if (line.startsWith("lstat \'" + path) && line.contains("\' failed: Permission denied")) {
            line = line.replace("lstat \'" + path, "");
            line = line.replace("\' failed: Permission denied", "");
            if (line.startsWith("/")) {
                line = line.substring(1);
            }
            FileInfo failedToRead = new FileInfo(false, line);
            mFiles.add(failedToRead);
            eachResults(result);
            return;
        }
        
        if (line.startsWith("/") && (line.contains(": No such file")
                || line.contains("Permission denied"))) {
            errors += line + "\n";
            eachResults(result);
            return;
        }
        try {
            lsParser(path, line);
        } catch (Exception e) {
            L.e("parse line error: " + line, e);
            eachResults(result);
        }
    }

    private void lsParser(String path, String line) {
        final String[] split = line.split(" ");
        int index = 0;

        final FileInfo file = new FileInfo(false, "");

        String date = "";
        String time = "";
        
        for (String token : split) {
            if (token.trim().isEmpty())
                continue;
            switch (index) {
                case 0: {
                    file.permissions = token;
                    break;
                }
                case 1: {
                    if (TextUtils.isDigitsOnly(token))
                        continue;
                    file.owner = token;
                    break;
                }
                case 2: {
                    file.group = token;
                    break;
                }
                case 3: {
                    if (token.contains("-")) {
                        
                        file.size = -1;
                        date = token;
                    } else if (token.contains(",")) {
                        
                        file.size = -2;
                    } else {
                        
                        try {
                            file.size = Long.parseLong(token);
                        } catch (Exception e) {
                            throw new NumberFormatException(e.getMessage() + " Line: " + line);
                        }
                    }
                    break;
                }
                case 4: {
                    if (file.size == -1) {
                        
                        time = token;
                    } else {
                        
                        date = token;
                    }
                    break;
                }
                case 5: {
                    if (file.size == -2) {
                        date = token;
                    } else if (file.size > -1) {
                        time = token;
                    }
                    break;
                }
                case 6:
                    if (file.size == -2) {
                        time = token;
                    }
                    break;
            }
            index++;
        }

        if (line.length() > 0) {
            final String nameAndLink = line.substring(line.indexOf(time) + time.length() + 1);
            if (nameAndLink.contains(" -> ")) {
                final String[] splitSl = nameAndLink.split(" -> ");
                file.name = splitSl[0].trim();
                String realPath = splitSl[1].trim();
                if (realPath.charAt(0) != '/') {
                    file.linkedPath  = new File(path).getParent() + "/" + realPath;
                } else {
                    file.linkedPath  = realPath;
                }
            } else {
                file.name = nameAndLink;
            }
        }

        file.lastModified = 0;
        try {
            if (!TextUtils.isEmpty(date) && !TextUtils.isEmpty(time)) {
                file.lastModified = new SimpleDateFormat("yyyy-MM-ddHH:mm", Locale.getDefault())
                        .parse(date + time).getTime();
            }

        } catch (Exception e) {

        }

        file.readAvailable = true;
        file.directoryFileCount = "";

        char type = file.permissions.charAt(0);

        if (type == 'd') {
            file.isDirectory = true;
            mFiles.add(file);
        } else if (type == 'l') {
            file.isSymlink = true;
            String linkPath = file.linkedPath;

            ShellDaemon.getShell().addCommand(new IsDirectoryRunner(linkPath) {
                @Override
                public void onResult(Boolean result, @NonNull String errors) {
                    file.isDirectory = result;
                    mFiles.add(file);
                    synchronized (locker) {
                        try {
                            locker.notifyAll();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
            synchronized (locker) {
                try {
                    locker.wait();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else {
            mFiles.add(file);
        }

    }
}
