package com.softwinner.dvr.camera;

import android.hardware.Camera;
import android.util.Log;

import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.util.Logger;

import java.io.File;
import java.io.FileDescriptor;
import java.util.List;

/**
 * Created by aw on 17-10-25.
 * func： 四方位合成
 */
public class FourGpuComCamera extends BaseCamera {
    private static final String TAG = "FourGpuComCamera";
    private int mDx = 640;
    private int mDy = 360;

    private static final int mVideoBitRate = 4 * 1000 * 1000;//码率
    private static final int mSubVideoBitRate = 1 * 1000 * 1000;

    public FourGpuComCamera(int index, int type) {
        super(index,type);
        mDx = mCameraWidth/2;
        mDy = mCameraHeight/2;
        setRecWidth(mCameraWidth);
        setRecHeight(mCameraHeight);
        mCameraCount = 4;
    }

    @Override
    public boolean openCamera() {
        Logger.d(TAG, "openCamera -- index = " + mIndex);
        if(!checkDevice(mIndex) || !checkDevice(mIndex+4)
                ||!checkDevice(mIndex+8) || !checkDevice(mIndex+12)) {
            Logger.e(TAG, "checkDevice failed!");
            return false;
        }

        mCamera = open(mIndex,4,mCameraWidth,mCameraHeight,3);
        if (mCamera == null) {
            Logger.e(TAG,"----openCamera----failed");
            return false;
        }

        changePreviewPosition();
        DVRApplication.getInstance().getDVR().recordOpendCameraID(mIndex);
        DVRApplication.getInstance().getDVR().recordOpendCameraID(mIndex+1);
        DVRApplication.getInstance().getDVR().recordOpendCameraID(mIndex+2);
        DVRApplication.getInstance().getDVR().recordOpendCameraID(mIndex+3);
        DVRApplication.getInstance().getDVR().setVideoBitRate(mVideoBitRate);
        return true;
    }

    @Override
    public void setAW360CameraPreviewPosition(int dx, int dy) {
        if (mCamera != null){
            mDx += dx;
            mDy += dy;
            mDx = mDx >= mCameraWidth? mCameraWidth:mDx;
            mDx = mDx <= 0? 0:mDx;

            mDy = mDy >= mCameraHeight? mCameraHeight:mDy;
            mDy = mDy <= 0? 0:mDy;
            changePreviewPosition();
        }
    }

    @Override
    public void fullScreenPreviewPosition(int cameraIndex) {
        switch (cameraIndex){
            case 0:
                setAW360CameraPreviewPosition(720,-360);
                break;
            case 1:
                setAW360CameraPreviewPosition(-720,-360);
                break;
            case 2:
                setAW360CameraPreviewPosition(720,360);
                break;
            case 3:
                setAW360CameraPreviewPosition(-720,360);
                break;
            default:
                mDx = 640;
                mDy = 360;
                changePreviewPosition();

        }
    }

    private void changePreviewPosition() {
        setAWCameraPreviewPosition(0,0,0,mDx,mDy,1);
        setAWCameraPreviewPosition(1,mDx,0,mCameraWidth - mDx,mDy,1);
        setAWCameraPreviewPosition(2,0,mDy,mDx,mCameraHeight - mDy,1);
        setAWCameraPreviewPosition(3,mDx,mDy,mCameraWidth-mDx,mCameraHeight - mDy,1);
    }

    @Override
    public boolean initCameraRec(String filename, int format, int width, int height, int framerate,
                              int bitrate, int audiomode, int audiobitrate) {
        return awCamRecInit(filename, format, width, height, framerate, bitrate, audiomode, audiobitrate);
    }

    @Override
    public boolean initCameraRec(String filename, int format,
                              FileDescriptor fileDescriptor, int memLen, int offset,
                              int width0, int height0, int framerate0, int bitrate0,
                              int width1, int height1, int framerate1, int bitrate1,
                              int audiomode, int audioSource, int audiobitrate,int audioChannel,
                              int timelapse) {

        return awCamRecInit(filename, format, fileDescriptor, memLen, offset,
                width0, height0, framerate0, bitrate0,
                width1, height1, framerate1, bitrate1,
                audiomode, audioSource, audiobitrate, audioChannel, timelapse);
    }

    @Override
    public boolean initCameraRec(int format, FileDescriptor fileDescriptor0, FileDescriptor fileDescriptor, int memLen0, int offset0, int memLen, int offset, int width0, int height0, int framerate0, int bitrate0, int width1, int height1, int framerate1, int bitrate1, int audiomode, int audioSource, int audiobitrate, int audioChannel, int timelapse) {
        Logger.w(TAG,"Not Support!");
        return false;
    }

    @Override
    public boolean initCameraRec(int format, int width, int height, int framerate, int bitrate, int width1, int height1, int framerate1, int bitrate1, int audiomode, int audioSource, int audiobitrate, int audioChannel, int timelapse) {
        Logger.w(TAG,"Not Support!");
        return false;
    }

    @Override
    public List<Camera.Size> getSupportVideoSize() {
        return mCamera.getParameters().getSupportedVideoSizes();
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
    boolean checkDevice(int index) {
        String cameraPath = "/dev/video" + index;
        if ((new File(cameraPath).exists()) && (index >= 0) && (index <= 20)) {
            return true;
        }
        Logger.e(TAG, "/dev/video" + index + " is not exists!!!");
        return false;
    }

    @Override
    void setPreviewSize() {
        Logger.i(TAG, "setPreviewSize -- size: " + mCameraWidth + "x" + mCameraHeight + ", fps:" + mPreviewFps);
        Camera.Parameters parameters = mCamera.getParameters();
        parameters.setPreviewSize(mCameraWidth, mCameraHeight);
        parameters.setPreviewFrameRate(mPreviewFps);
        mCamera.setParameters(parameters);
    }

    @Override
    void setPictureParams(String path) {
        Logger.i(TAG, "setPictureParams -- size: " + mCameraWidth + "x" + mCameraHeight);
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance().getApplicationContext()).getPhotoPath());
        if (!file.exists()) {
            Logger.i(TAG, "setPicturePath:" + file.getName() + " no exists and create.");
            file.mkdirs();
        }

        Camera.Parameters parameters = mCamera.getParameters();
        parameters.setPictureSize(mCameraWidth, mCameraHeight);
        parameters.set("picture-path", path);//if it set "null",then do not save jpg to EMMC
        parameters.set("picture-watermark", "true");//if it is not set or set null,then yuv has no-watermark
        //parameters.setJpegQuality(90);
        mCamera.setParameters(parameters);
    }

    @Override
    public int getTakePictureYuvSize() {
        return mCameraHeight*mCameraWidth*6;
    }
}


