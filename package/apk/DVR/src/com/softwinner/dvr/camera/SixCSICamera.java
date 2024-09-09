package com.softwinner.dvr.camera;

import android.hardware.Camera;

import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.util.Logger;

import java.io.File;
import java.io.FileDescriptor;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by aw on 20-10-24.
 * func: 6路CSI高清合成
 */
public class SixCSICamera extends BaseCamera {
    private static final String TAG = "SixCSICamera";

    private static final int mVideoBitRate = 4 * 1000 * 1000;//码率
    private static final int mFrameRate = 12;//G2D合成+VE缩放// 帧率 (保证同解1080p video流畅)
    /* GPU合成显示时，不支持高德AR数据Scale*/
    private static final int mFrameRateByGpu = 20;//GPU合成并缩放// 帧率 (保证同解1080p video流畅)
    private static final int mSubVideoBitRate = 1 * 1000 * 1000;
    private static final int mSubFrameRate = 12;//G2D合成+VE缩放 //子码流场景下帧率 (保证同解1080p video流畅)
    /* GPU合成显示时，不支持高德AR数据Scale*/
    private static final int mSubFrameRateByGpu = 15;//GPU合成并缩放 //子码流场景下帧率 (保证同解1080p video流畅)
    private static final boolean mUseGpuCompose = false;

    public SixCSICamera(int index, int type) {
        super(index,type);
        setRecWidth(mCameraWidth);
        setRecHeight(mCameraHeight);
        mCameraCount = 6;
    }

    @Override
    public boolean openCamera() {
        Logger.d(TAG,"----openCamera----mIndex:"+mIndex);
        if(!checkDevice(mIndex) || !checkDevice(mIndex+4)
                ||!checkDevice(mIndex+8) || !checkDevice(mIndex+12)) {
            Logger.e(TAG, "checkDevice failed!");
            return false;
        }

        if(mUseGpuCompose) {
            mCamera = BaseCamera.open(mIndex, mCameraCount, mCameraWidth, mCameraHeight,3);
        } else {
            mCamera = BaseCamera.open(mIndex, mCameraCount, mCameraWidth, mCameraHeight);
        }
        if (mCamera == null) {
            Logger.e(TAG,"----openCamera----failed");
            return false;
        }

        DVRApplication.getInstance().getDVR().recordOpendCameraID(mIndex);
        DVRApplication.getInstance().getDVR().recordOpendCameraID(mIndex+1);
        DVRApplication.getInstance().getDVR().recordOpendCameraID(mIndex+2);
        DVRApplication.getInstance().getDVR().recordOpendCameraID(mIndex+3);
        DVRApplication.getInstance().getDVR().recordOpendCameraID(mIndex+4);
        DVRApplication.getInstance().getDVR().recordOpendCameraID(mIndex+5);
        DVRApplication.getInstance().getDVR().setVideoBitRate(mVideoBitRate);
        return true;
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
        return awCamRecInit(format, fileDescriptor0, fileDescriptor,
                memLen0, offset0, memLen, offset,
                width0, height0, framerate0, bitrate0,
                width1, height1, framerate1, bitrate1,
                audiomode, audioSource, audiobitrate, audioChannel, timelapse);
    }

    @Override
    public boolean initCameraRec(int format, int width, int height, int framerate, int bitrate, int width1, int height1, int framerate1, int bitrate1, int audiomode, int audioSource, int audiobitrate, int audioChannel, int timelapse) {
        return awCamRecInit(format,
                width, height, framerate, bitrate,
                width1, height1, framerate1, bitrate1,
                audiomode, audioSource, audiobitrate, audioChannel, timelapse);
    }

    @Override
    public List<Camera.Size> getSupportVideoSize() {
        Camera.Size size = mCamera.getParameters().getPreviewSize();
        size.width = mCameraWidth * 2;
        size.height = mCameraHeight * 3;
        List<Camera.Size> sizes = new ArrayList<>();
        sizes.add(size);
        return sizes;
    }

    @Override
    public int getVideoBitRate() {
        return mVideoBitRate;
    }

    @Override
    public int getFrameRate() {
        if(mUseGpuCompose)
            return mFrameRateByGpu;
        return mFrameRate;
    }

    @Override
    public int getSubVideoBitRate() {
        return mSubVideoBitRate;
    }

    @Override
    public int getSubFrameRate() {
        if(mUseGpuCompose)
            return mSubFrameRateByGpu;
        return mSubFrameRate;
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
        Logger.i(TAG, "setPictureParams -- size: " + mCameraWidth*2 + "x" + mCameraHeight*2);
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance().getApplicationContext()).getPhotoPath());
        if (!file.exists()) {
            Logger.i(TAG, "setPicturePath:" + file.getName() + " no exists and create.");
            file.mkdirs();
        }

        Camera.Parameters parameters = mCamera.getParameters();
        parameters.setPictureSize(mCameraWidth * 2, mCameraHeight * 3);
        parameters.set("picture-path", path);//if it set "null",then do not save jpg to EMMC
        parameters.set("picture-watermark", "true");//if it is not set or set null,then yuv has no-watermark
        parameters.setJpegQuality(90);
        mCamera.setParameters(parameters);
    }

    @Override
    public int getTakePictureYuvSize() {
        return mCameraHeight*3 * mCameraWidth*2 * 3 / 2;
    }

}
