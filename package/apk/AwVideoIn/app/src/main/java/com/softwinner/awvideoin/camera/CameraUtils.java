package com.softwinner.awvideoin.camera;

import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.RequiresApi;

import java.util.Arrays;
import java.util.Objects;

public class CameraUtils {
    private static final String TAG = "CameraUtils";


    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public static boolean hasCamera(Context context, String cameraId) {
        if (TextUtils.isEmpty(cameraId)) {
            return false;
        }

        String[] cameraIdList = getCameraIdList(context);
        Log.d(TAG, "hasCamera: cameraIdList=" + Arrays.toString(cameraIdList) + " cameraId=" + cameraId);
        for (String camera : cameraIdList) {
            if (Objects.equals(camera, cameraId)) {
                return true;
            }
        }
        return false;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public static String[] getCameraIdList(Context context) {
        final CameraManager cameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        try {
            return cameraManager.getCameraIdList();
        } catch (CameraAccessException e) {
            e.printStackTrace();
            return new String[0];
        }

    }


}
