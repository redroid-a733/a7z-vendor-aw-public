package com.softwinner.qrscanner.manager;

import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Looper;

/**
 * Created by
 *
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/9/6 16:23
 */
public class FlashManager {
    private CameraManager mCameraManager = null;
    private Context mContext = null;
    private boolean mCurrentFlashStatus = false;

    public FlashManager(Context context) {
        mContext = context;
        mCameraManager = (CameraManager) mContext.getSystemService(Context.CAMERA_SERVICE);
    }

    public boolean hasFlash() {
        return mContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH);
    }

    public boolean turnLightOnOrOff() {
        boolean needOpened = !mCurrentFlashStatus;
        boolean hasSuccessOpened = false;
        try {
            String[] ids = mCameraManager.getCameraIdList();
            for (String id : ids) {
                CameraCharacteristics cameraCharacteristics = mCameraManager.getCameraCharacteristics(id);
                Boolean flashAvailable = cameraCharacteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                Integer lensFacing = cameraCharacteristics.get(CameraCharacteristics.LENS_FACING);
                if (flashAvailable != null && flashAvailable
                && lensFacing != null && lensFacing == CameraCharacteristics.LENS_FACING_BACK) {
                    mCameraManager.setTorchMode(id, needOpened);
                    hasSuccessOpened = true;
                }
            }
        } catch (CameraAccessException e) {
            e.printStackTrace();
        }
        mCurrentFlashStatus = hasSuccessOpened;
        return hasSuccessOpened;
    }
}
