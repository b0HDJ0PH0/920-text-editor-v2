package com.jecelyin.editor.v2.io;

import android.text.TextUtils;

import com.jecelyin.common.utils.L;
import com.jecelyin.editor.v2.utils.CharsetDetector;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;

public class FileEncodingDetector {
    public final static String DEFAULT_ENCODING = "UTF-8";

    public static String detectEncoding(File file) {

        String encoding = null;
        try {
            BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file));
            encoding = CharsetDetector.detect(bufferedInputStream);
            bufferedInputStream.close();

        } catch (Exception e) {
            L.e(e);
        }
        if(TextUtils.isEmpty(encoding)) {
            encoding = DEFAULT_ENCODING;
        }

        return encoding;
    }
}
