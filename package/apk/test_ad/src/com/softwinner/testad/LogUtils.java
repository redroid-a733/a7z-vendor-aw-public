package com.softwinner.testad;

import android.util.Log;

public final class LogUtils {

    private static final String prefix = "TestAd-";


    public static void d(String tag, String msg) {
        Log.d(prefix + tag, msg);
    }

    public static void d(String tag, String msg, Throwable tr) {
        Log.d(prefix + tag, msg, tr);
    }


    public static void e(String tag, String msg) {
        Log.e(prefix + tag, msg);
    }

    public static void e(String tag, String msg, Throwable tr) {
        Log.e(prefix + tag, msg, tr);
    }
}
