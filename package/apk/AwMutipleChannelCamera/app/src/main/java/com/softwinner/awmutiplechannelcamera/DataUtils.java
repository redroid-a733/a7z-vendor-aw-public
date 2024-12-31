package com.softwinner.awmutiplechannelcamera;

import android.content.Context;

public final class DataUtils {

    private DataUtils() {

    }

    public static int getResolutionIndex(Context context, int defValue) {
        return context.getSharedPreferences("data", Context.MODE_PRIVATE).getInt("key_resolution_index", defValue);
    }

    public static boolean saveResolutionIndex(Context context, int value) {
        return context.getSharedPreferences("data", Context.MODE_PRIVATE).edit().putInt("key_resolution_index", value).commit();
    }


    public static int getCameraId1(Context context, int defValue) {
        return context.getSharedPreferences("data", Context.MODE_PRIVATE).getInt("key_camera_id1", defValue);
    }

    public static boolean saveCameraId1(Context context, int value) {
        return context.getSharedPreferences("data", Context.MODE_PRIVATE).edit().putInt("key_camera_id1", value).commit();
    }

    public static int getCameraId2(Context context, int defValue) {
        return context.getSharedPreferences("data", Context.MODE_PRIVATE).getInt("key_camera_id2", defValue);
    }

    public static boolean saveCameraId2(Context context, int value) {
        return context.getSharedPreferences("data", Context.MODE_PRIVATE).edit().putInt("key_camera_id2", value).commit();
    }

}
