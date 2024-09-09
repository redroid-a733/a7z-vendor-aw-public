package com.softwinner.dvr.camera;


import com.softwinner.dvr.util.Logger;

/**
 * Created by aw on 20-10-24.
 */

public class CameraFactory {
    private static final String TAG = "CameraFactory";

    public static NormalCamera createNormalCamera(int index, int type) {
        Logger.i(TAG, "createNormalCamera index=" + index + ",type:"+type);
//        NormalCamera normalCamera = new NormalCamera(index);
//        boolean result = normalCamera.openCamera();
//        if (result) {
//            return normalCamera;
//        } else {
//            return null;
//        }
        return new NormalCamera(index,type);
    }

    public static BaseCamera createFourCvbsCamera(int index, int type) {
        Logger.i(TAG, "createFourCvbsCamera index=" + index + ",type:"+type);
//        FourCvbsCamera fourCamera = new FourCvbsCamera();
//        if (fourCamera.openCamera()) {
//            return fourCamera;
//        }
        return new FourCvbsCamera(index);
    }

    public static BaseCamera createSixCSICamera(int index, int type) {
        Logger.i(TAG, "createSixCSICamera index=" + index + ",type:"+type);
//        FourCSICamera fourCSICamera = new FourCSICamera();
//        if (fourCSICamera.openCamera()) {
//            return fourCSICamera;
//        }
        return new SixCSICamera(index,type);
    }



    public static BaseCamera createFourCSICamera(int index, int type) {
        Logger.i(TAG, "createFourCSICamera index=" + index + ",type:"+type);
//        FourCSICamera fourCSICamera = new FourCSICamera();
//        if (fourCSICamera.openCamera()) {
//            return fourCSICamera;
//        }
        return new FourCSICamera(index,type);
    }

    public static BaseCamera createTwoCSICamera(int index, int type) {
        Logger.i(TAG, "createTwoCSICamera index=" + index + ",type:"+type);
//        TwoCSICamera twoCSICamera = new TwoCSICamera();
//        if (twoCSICamera.openCamera()) {
//            return twoCSICamera;
//        }
        return new TwoCSICamera(index,type);
    }

    public static BaseCamera createAw360Camera(int index, int type) {
        Logger.i(TAG, "createAw360Camera index= " + index + ",type:"+type);
//        NormalCamera normalCamera = new NormalCamera(index);
//        boolean result = normalCamera.openCamera();
//        if (result) {
//            return normalCamera;
//        } else {
//            return null;
//        }
        return new Aw360Camera(index,type);
    }

    public static BaseCamera createGPUComposeCamera(int index, int type) {
        Logger.i(TAG, "createGPUComposeCamera index=" + index + ",type:"+type);
//        NormalCamera normalCamera = new NormalCamera(index);
//        boolean result = normalCamera.openCamera();
//        if (result) {
//            return normalCamera;
//        } else {
//            return null;
//        }
        return new FourGpuComCamera(index,type);
    }

}
