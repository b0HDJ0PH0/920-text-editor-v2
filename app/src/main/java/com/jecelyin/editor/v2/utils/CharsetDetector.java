package com.jecelyin.editor.v2.utils;

import org.mozilla.intl.chardet.nsDetector;
import org.mozilla.intl.chardet.nsICharsetDetectionObserver;
import org.mozilla.intl.chardet.nsPSMDetector;

import java.io.BufferedInputStream;
import java.util.ArrayList;
import java.util.List;

public class CharsetDetector {

    public static String detect(BufferedInputStream bufferedInputStream) throws Exception {

        nsDetector det = new nsDetector(nsPSMDetector.ALL) ;

        final List<String> charsets = new ArrayList<>();
        det.Init(new nsICharsetDetectionObserver() {
            public void Notify(String charset) {
                charsets.add(charset);
            }
        });

        byte[] buf = new byte[1024] ;
        int len;
        boolean done = false ;
        boolean isAscii = true ;

        while( (len=bufferedInputStream.read(buf,0,buf.length)) != -1) {

            if (isAscii)
                isAscii = det.isAscii(buf,len);

            if (!isAscii && !done)
                done = det.DoIt(buf,len, false);
        }
        det.DataEnd();

        String encoding = charsets.isEmpty() ? "UTF-8" : charsets.get(0);
        if ("GB2312".equals(encoding))
            encoding = "GBK";
        return encoding;
    }
}
