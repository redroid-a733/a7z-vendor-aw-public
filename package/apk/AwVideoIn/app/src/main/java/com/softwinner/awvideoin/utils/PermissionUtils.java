package com.softwinner.awvideoin.utils;


import android.content.Context;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

/**
 * 权限工具
 */
public class PermissionUtils {


    /**
     * @param context Context
     * @param permissions 权限
     * @return 是否拥有权限
     */
    public static boolean hasPermissions(Context context, String... permissions) {
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }
    /**
     * @return 是否拥有权限
     */
    public static boolean hasPermissions( @NonNull int[] grantResults ) {
        for (int grantResult : grantResults) {
            if (grantResult != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }
}
