package com.softwinner.dvr.camera;

import android.hardware.Camera;

import com.softwinner.dvr.util.Logger;

import java.io.File;
import java.io.FileDescriptor;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by aw on 17-10-24.
 * func: 4路CVBS标清合成
 */

public class FourCvbsCamera extends BaseCamera {
    private static final String TAG = "FourCvbsNCamera";
    private boolean isNTSC;
    private int CameraWidth = 720;
    private int CameraHeight = 480;

    private static final int mVideoBitRate = 4 * 1000 * 1000;//码率
    private static final int mSubVideoBitRate = 1 * 1000 * 1000;

    public FourCvbsCamera(int index) {
        mIndex = index;
        mCameraCount = 4;
    }

    @Override
    public boolean openCamera() {
        Logger.d(TAG,"----openCamera----mIndex:"+mIndex+",Num:"+mIndex);
        mCameraCount = 4;
        try {
            if (isNTSCCamera()) {
                isNTSC = true;
                Thread.sleep(1000);//release camera need time
                mCamera = BaseCamera.open(mIndex, 4, 720, 480);
                CameraWidth = 720;
                CameraHeight = 480;
            } else {
                isNTSC = false;
                Thread.sleep(1000);//release camera need time
                mCamera = BaseCamera.open(mIndex, 4, 720, 576);
                CameraWidth = 720;
                CameraHeight = 576;
            }

            if (mCamera == null) {
                Logger.e(TAG, "----openCamera----failed");
                return false;
            }
            return true;
        } catch (InterruptedException e) {
            Logger.e(TAG, "Camera was not released, can't open again.");
            if (mListener != null) {
                mListener.onOpenCameraFailed();
            }
            return false;
        }
    }

    @Override
    public boolean initCameraRec(String filename, int format, int width, int height, int framerate,
                              int bitrate, int audiomode, int audiobitrate) {
        if (isNTSC) {
            width = 720;
            height = 480;
        } else {
            width = 720;
            height = 576;
        }
        return awCamRecInit(filename, format, width, height, framerate, bitrate, audiomode, audiobitrate);
    }

    @Override
    public boolean initCameraRec(int format, int width, int height, int framerate, int bitrate, int width1, int height1, int framerate1, int bitrate1, int audiomode, int audioSource, int audiobitrate, int audioChannel, int timelapse) {
        return false;
    }

    @Override
    public boolean initCameraRec(String filename, int format,
                              FileDescriptor fileDescriptor, int memLen, int offset,
                              int width0, int height0, int framerate0, int bitrate0,
                              int width1, int height1, int framerate1, int bitrate1,
                              int audiomode, int audioSource, int audiobitrate,int audioChannel,
                              int timelapse) {
        if (isNTSC) {
            width0 = 720;
            height0 = 480;
            width1 = 720;
            height1 = 480;
        } else {
            width0 = 720;
            height0 = 576;
            width1 = 720;
            height1 = 576;
        }
        return awCamRecInit(filename, format, fileDescriptor, memLen, offset,
                width0, height0, framerate0, bitrate0,
                width1, height1, framerate1, bitrate1,
                audiomode, audioSource, audiobitrate, audioChannel, timelapse);
    }

    @Override
    public boolean initCameraRec(int format, FileDescriptor fileDescriptor0, FileDescriptor fileDescriptor, int memLen0, int offset0, int memLen, int offset, int width0, int height0, int framerate0, int bitrate0, int width1, int height1, int framerate1, int bitrate1, int audiomode, int audioSource, int audiobitrate, int audioChannel, int timelapse) {
        return false;
    }

    @Override
    public List<Camera.Size> getSupportVideoSize() {
        Camera.Size size = mCamera.getParameters().getPreviewSize();
        size.width = 720 * 2;
        size.height = 480 * 2;
        List<Camera.Size> sizes = new ArrayList<>();
        sizes.add(size);
        return sizes;
    }

    @Override
    public int getVideoBitRate() {
        return mVideoBitRate;
    }

    @Override
    public int getSubVideoBitRate() {
        return mSubVideoBitRate;
    }

    @Override
    public int getRecSubWidth() {
        mRecSubWidth = mCameraWidth * 2 / 4;
        return mRecSubWidth;
    }

    @Override
    public int getRecSubHeight() {
        mRecSubHeight = mCameraHeight * 2 / 4;
        return mRecSubHeight;
    }

    @Override
    boolean checkDevice(int index) {
        String cameraPath = "/dev/video" + index;
        if (new File(cameraPath).exists()) {
            return true;
        }
        return false;
    }

    @Override
    void setPreviewSize() {
        Camera.Parameters parameters = mCamera.getParameters();
        if (isNTSC) {
            parameters.setPreviewSize(1440, 480 * 2);
        } else {
            parameters.setPreviewSize(1440, 576 * 2);
        }
        mCamera.setParameters(parameters);
    }

    @Override
    void setPictureParams(String path) {
        Camera.Parameters parameters = mCamera.getParameters();
        if (isNTSC) {
            parameters.setPictureSize(1440, 480 * 2);
        } else {
            parameters.setPictureSize(1440, 576 * 2);
        }
        mCamera.setParameters(parameters);
    }

    @Override
    public int getTakePictureYuvSize() {
        return CameraHeight*CameraWidth*6;
    }

    private boolean isNTSCCamera() {
        Camera camera = null;
        try{
             camera = Camera.open(mIndex);
        }catch (Exception e){
            e.printStackTrace();
        }
        if (camera == null){
            return false;
        }
        List<Camera.Size> sizes = camera.getParameters().getSupportedPreviewSizes();
        camera.release();
        for (Camera.Size size : sizes) {
            if ((size.width == 720) && (size.height == 480)) {
                return true;
            }
        }
        sizes.clear();
        return false;
    }
}
