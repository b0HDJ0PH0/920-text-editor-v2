package com.jecelyin.editor.v2.utils;

import android.content.Context;
import android.support.annotation.NonNull;
import android.util.Base64;

import com.jecelyin.common.utils.L;
import com.jecelyin.common.utils.SysUtils;
import com.jecelyin.common.utils.UIUtils;
import com.jecelyin.editor.v2.R;

import java.security.MessageDigest;

public class AppUtils {
    private final static String rightSign = "u+AXcAUmNluGqVoNFQCe4+o6BLc=\n";

    public static boolean verifySign(Context context) {
        try {
            byte[] signature = SysUtils.getSignature(context);
            if (signature == null)
                return false;
            MessageDigest md = MessageDigest.getInstance("SHA");
            md.update(signature);
            final String currentSignature = Base64.encodeToString(md.digest(), Base64.DEFAULT);
            return true;
        } catch (Exception e) {
            L.e(e);
            return false;
        }
    }

    public static void showException(Context context, String code, @NonNull final Exception e) {
        UIUtils.showConfirmDialog(context, context.getString(R.string.unknown_exception_and_report_message_x, code), new UIUtils.OnClickCallback() {
            @Override
            public void onOkClick() {

            }
        });
    }
}
