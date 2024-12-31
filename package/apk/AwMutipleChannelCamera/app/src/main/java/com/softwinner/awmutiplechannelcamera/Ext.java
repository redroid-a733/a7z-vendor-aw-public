package com.softwinner.awmutiplechannelcamera;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.Looper;
import android.support.v4.content.ContextCompat;
import android.util.Log;
import android.widget.Toast;


public final class Ext {

    private static final String TAG = "AWMCC-Utils";

    private static Handler uiHandler = new Handler(Looper.getMainLooper());

    public static String[] PERMISSIONS = {Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE};

    private Ext() {

    }

    public static <T> void logArray(T[] arr, String logMsg) {
        if (arr == null) {
            Log.d(TAG, logMsg + " is null");
            return;
        }
        if (arr.length == 0) {
            Log.d(TAG, logMsg + " is empty");
            return;
        }
        StringBuilder logs = new StringBuilder();
        logs.append("[");
        for (int i = 0; i < arr.length; i++) {
            logs.append(" ").append(arr[i]);
        }
        logs.append(" ").append("]");
        Log.d(TAG, logMsg + " is " + logs);
    }

    public static  void logArray(int[] arr, String logMsg) {
        if (arr == null) {
            Log.d(TAG, logMsg + " is null");
            return;
        }
        if (arr.length == 0) {
            Log.d(TAG, logMsg + " is empty");
            return;
        }
        StringBuilder logs = new StringBuilder();
        logs.append("[");
        for (int i = 0; i < arr.length; i++) {
            logs.append(" ").append(arr[i]);
        }
        logs.append(" ").append("]");
        Log.d(TAG, logMsg + " is " + logs);
    }


    public static void toast(final Context context, final String message) {
        Runnable r = new Runnable() {
            @Override
            public void run() {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            }
        };

        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run();
        } else {
            uiHandler.post(r);
        }
    }

    public static String[] getCameraIdList(Context context) {
        try {
            CameraManager cameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
            return cameraManager.getCameraIdList();
        } catch (Exception e) {
            return null;
        }
    }


    public static boolean hasPermissions(Context context) {
        for (String permission : PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "hasn't " + permission);
                return false;
            }
        }
        return true;
    }
}

