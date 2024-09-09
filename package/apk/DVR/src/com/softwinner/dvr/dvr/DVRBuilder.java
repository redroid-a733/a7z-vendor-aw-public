package com.softwinner.dvr.dvr;

import android.content.Context;

import com.softwinner.dvr.camera.BaseCamera;
import com.softwinner.dvr.camera.CameraFactory;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.util.Logger;

/**
 * Created by aw on 20-10-25.
 */

public class DVRBuilder {
    private static final String TAG = "DVRBuilder";

    public static BaseDVR build(Context context) {
        BaseDVR result = null;
        Logger.d(TAG, "DVRPreference.getInstance(context).getDVRType() = " + DVRPreference.getInstance(context).getDVRType());
        switch (DVRPreference.getInstance(context).getDVRType()) {
            case DVRPreference.DVR_TYPE_SINGLE_CAMERA:
            case DVRPreference.DVR_TYPE_TWO_TO_ONE:
            case DVRPreference.DVR_TYPE_FOUR_TO_ONE:
            case DVRPreference.DVR_TYPE_SIX_TO_ONE:
            case DVRPreference.DVR_TYPE_CSI_360:
            case DVRPreference.DVR_TYPE_CSI_GPU_COMPOSE:
                result = oneCameraDVRBuild(context);
                break;
            case DVRPreference.DVR_TYPE_TWO_CAMERA:
                result = twoCameraDVRBuild(context);
                break;
            case DVRPreference.DVR_TYPE_FOUR_CAMERA:
                result = fourCameraDVRBuild(context);
                break;
            case DVRPreference.DVR_TYPE_SIX_CAMERA:
                result = sixCameraDVRBuild(context);
                break;                
        }
        return result;
    }

    private static OneCameraDVR oneCameraDVRBuild(Context context) {
        BaseCamera camera = null;
        switch (DVRPreference.getInstance(context).getDVRType()) {
            case DVRPreference.DVR_TYPE_SINGLE_CAMERA:
                camera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getFrontCameraId(),
                        DVRPreference.getInstance(context).getDVRPreviewType());
                break;
            case DVRPreference.DVR_TYPE_TWO_TO_ONE:
                camera = CameraFactory.createTwoCSICamera(DVRPreference.getInstance(context).getFrontCameraId(),
                        DVRPreference.getInstance(context).getDVRPreviewType());
                break;
            case DVRPreference.DVR_TYPE_FOUR_TO_ONE:
                camera = CameraFactory.createFourCSICamera(DVRPreference.getInstance(context).getFrontCameraId(),
                        DVRPreference.getInstance(context).getDVRPreviewType());
                break;
            case DVRPreference.DVR_TYPE_SIX_TO_ONE:
                camera = CameraFactory.createSixCSICamera(DVRPreference.getInstance(context).getFrontCameraId(),
                        DVRPreference.getInstance(context).getDVRPreviewType());
                break;                
            case DVRPreference.DVR_TYPE_CSI_360:
                camera = CameraFactory.createAw360Camera(DVRPreference.getInstance(context).getFrontCameraId(),
                        DVRPreference.getInstance(context).getDVRPreviewType());
                break;
            case DVRPreference.DVR_TYPE_CSI_GPU_COMPOSE:
                camera = CameraFactory.createGPUComposeCamera(DVRPreference.getInstance(context).getFrontCameraId(),
                        DVRPreference.getInstance(context).getDVRPreviewType());
                break;                     
        }
        if (camera != null) {
            return new OneCameraDVR(camera, context);
        } else {
            return null;
        }
    }

    private static TwoCameraDVR twoCameraDVRBuild(Context context) {
        BaseCamera frontCamera = null;
        BaseCamera reverseCamera = null;
        switch (DVRPreference.getInstance(context).getDVRType()) {
            case DVRPreference.DVR_TYPE_TWO_CAMERA:
                Logger.i(TAG, "twoCameraDVRBuild front id=" + DVRPreference.getInstance(context)
                        .getFrontCameraId() + " reverse id=" + DVRPreference.getInstance(context)
                        .getReverseCameraId());
                frontCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getFrontCameraId(),
                        DVRPreference.getInstance(context).getDVRPreviewType());
                reverseCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getReverseCameraId(),
                        DVRPreference.getInstance(context).getDVRPreviewType());
                break;
        }

        if ((frontCamera != null) && (reverseCamera != null)) {
            return new TwoCameraDVR(frontCamera, reverseCamera, context);
        } else {
            return null;
        }

    }

    private static FourCameraDVR fourCameraDVRBuild(final Context context) {

        BaseCamera frontCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getFrontCameraId(),
                DVRPreference.getInstance(context).getDVRPreviewType());
        BaseCamera reverseCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getReverseCameraId(),
                DVRPreference.getInstance(context).getDVRPreviewType());
        BaseCamera leftCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getLeftCameraId(),
                DVRPreference.getInstance(context).getDVRPreviewType());
        BaseCamera rightCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getRightCameraId(),
                DVRPreference.getInstance(context).getDVRPreviewType());

        if ((frontCamera != null) && (reverseCamera != null) && (leftCamera != null) &&
                (rightCamera != null)) {
            return new FourCameraDVR(frontCamera, reverseCamera, leftCamera, rightCamera, context);
        } else {
            return null;
        }
    }

    private static SixCameraDVR sixCameraDVRBuild(final Context context) {

        BaseCamera frontCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getFrontCameraId(),
                DVRPreference.getInstance(context).getDVRPreviewType());
        BaseCamera reverseCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getReverseCameraId(),
                DVRPreference.getInstance(context).getDVRPreviewType());
        BaseCamera leftCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getLeftCameraId(),
                DVRPreference.getInstance(context).getDVRPreviewType());
        BaseCamera rightCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getRightCameraId(),
                DVRPreference.getInstance(context).getDVRPreviewType());
        BaseCamera innnerCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getInnerCameraId(),
                DVRPreference.getInstance(context).getDVRPreviewType());
        BaseCamera bottomCamera = CameraFactory.createNormalCamera(DVRPreference.getInstance(context).getBottomCameraId(),
                DVRPreference.getInstance(context).getDVRPreviewType());                
        if ((frontCamera != null) && (reverseCamera != null) && (leftCamera != null) &&
                (rightCamera != null) && (innnerCamera != null) && (bottomCamera != null)) {
            return new SixCameraDVR(frontCamera, reverseCamera, leftCamera, rightCamera,innnerCamera,bottomCamera, context);
        } else {
            return null;
        }
    }
}
