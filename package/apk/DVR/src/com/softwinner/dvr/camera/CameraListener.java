package com.softwinner.dvr.camera;

/**
 * Created by aw on 20-11-14.
 */

public interface CameraListener {
    void onStartPreviewFailed();

    void onOpenCameraFailed();

    void onTakePictureSuccess();

    void onTakePictureFailed();

}
