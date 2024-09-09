package com.softwinner.awfloatwindowball.util;

public class Utils {

    private Utils() { }

    public static String logTag(Class<?> c) {
        final String tag = "awfwb-" + c.getSimpleName();
        return tag.length() < 23 ? tag : tag.substring(0, 23);
    }
}
