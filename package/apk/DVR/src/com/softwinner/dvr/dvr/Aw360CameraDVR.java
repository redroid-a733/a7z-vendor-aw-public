package com.softwinner.dvr.dvr;

import android.content.Context;
import android.hardware.Camera;
import android.util.Log;
import android.view.MotionEvent;

import com.softwinner.dvr.camera.BaseCamera;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.util.FileUtils;
import com.softwinner.dvr.util.Logger;
import com.softwinner.dvr.util.StorageUtils;
import com.softwinner.dvr.util.Utils;

import java.io.FileDescriptor;
import java.util.List;

/**
 * Created by aw on 20-10-25.
 * func: 四方位合成
 */
public class Aw360CameraDVR extends BaseDVR {
    private static final String TAG = "Aw360CameraDVR";
    private static final int FULL_SCREEEN = 0x01;
    private static final int FOUR_DIRECTION = 0x02;

    private boolean mSubStreamSwitch = false;
    private int mTimeLapseIntermission = 0;
    private int mAudioMode = 0;

    private boolean mYuvShareBufferEnabled = false;
    private int mYuvShareBufferWidth = 1280;
    private int mYuvShareBufferHeight = 720;
    private int mYuvShareBufferFps = 25;

    public Aw360CameraDVR(BaseCamera camera, Context context) {
        mContext = context;
        mFrontCamera = camera;
    }

    @Override
    public int startRecorder() {
        Logger.i(TAG, "-startRecorder---file---");
        if (mFrontCamera == null) {
            return RECORD_STATUS_OPEN_CAMERA_FAILED;
        }
        mAudioMode = 1;
        if (DVRPreference.getInstance(mContext).isRecordMute()) {
            mAudioMode = 0;
        }
        mTimeLapseIntermission = DVRPreference.getInstance(mContext).getTimeLapseIntermission();
        mSubStreamSwitch = DVRPreference.getInstance(mContext).isSubStream();
        Logger.i(TAG, "-initRecorder---mTimeLapse:" + mTimeLapseIntermission
                + ",mSubStreamSwitch:"+mSubStreamSwitch
                + ",mAudioMode:"+mAudioMode);
        if(!initRecorder()) {
            Logger.e(TAG, "-startRecorder---initRecorder--failed---");
            return RECORD_STATUS_STORAGE_ERROR;
        }
        Logger.i(TAG, "-startRecorder---initRecorder---success");
        if(!mFrontCamera.startRecord()) {
            Logger.e(TAG, "-startRecorder--failed---");
            return RECORD_STATUS_STORAGE_ERROR;
        }
        Logger.i(TAG, "-startRecorder---startRecord---success");
        if (mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            if (createSubStreamFile()) {
                mFrontCamera.startH264ReadShareBuffer(mContext, mAudioMode);
            } else {
                Logger.e(TAG, "-startRecorder---createSubStreamFile--failed---");
            }
        }
        if(mYuvShareBufferEnabled) {
            mFrontCamera.startYuvReadShareBuffer(mContext);
        }
        if(!FileUtils.checkFileExists(mPreFrontFile)) {
            Logger.e(TAG, "-startRecorder---checkFileExists--failed---"+mPreFrontFile);
            return RECORD_STATUS_START_ERROR;
        }
        return RECORD_STATUS_SUCCESS;
    }

    private boolean initRecorder() {
        Logger.i(TAG, "-initRecorder---");
        boolean ret = false;
        int mWidth = mFrontCamera.getRecWidth();
        int mHeight = mFrontCamera.getRecHeight();
        int mFrameRate = mFrontCamera.getFrameRate();
        int mVideoBitRate = mFrontCamera.getVideoBitRate();
        int mAudioSampleRate = mFrontCamera.getAudioSampleRate();

        String file = getVideoFile(FRONT_CAMERA);
        Logger.i(TAG, "-initRecorder---file:" + file);
        mPreFrontFile = file;
        if (checkStorageSpace(file)) {
            Logger.i(TAG, "-initRecorder---checkStorageSpace---ok");
            if(mTimeLapseIntermission > 0 || mSubStreamSwitch) {
                FileDescriptor mFileDescriptor = null;
                int memLen = 0;
                int offset = 0;
                if(getSubStreamCallBackEnabled()) {
                    mFileDescriptor = mFrontCamera.getH264FileDescriptor(mContext);
                    memLen = mFrontCamera.getH264ShareBufferMemLen();
                    offset = mFrontCamera.getH264ShareBufferOffset();
                }
                int mRecSubWidth = mFrontCamera.getRecSubWidth();
                int mRecSubHeight = mFrontCamera.getRecSubHeight();
                int mRecSubFrameRate = mFrontCamera.getSubFrameRate();
                mFrameRate = mRecSubFrameRate;
                int mRecSubVideoBitRate = mFrontCamera.getSubVideoBitRate();
                int mAudioSource = mFrontCamera.getAudioSource();
                int mAudioChannel = mFrontCamera.getAudioChannel();
                Logger.i(TAG, "-initRecorder---initCameraRec2 mFileDescriptor:" + mFileDescriptor
                        + ",memLen:"+memLen
                        +",offset:"+offset
                        +",mRecSubWidth:"+mRecSubWidth
                        +",mRecSubHeight:"+mRecSubHeight
                        +",mRecSubFrameRate:"+mRecSubFrameRate
                        +",mRecSubVideoBitRate:"+mRecSubVideoBitRate);
                if(mSubStreamSwitch) {
                    ret = mFrontCamera.initCameraRec(file, DVRPreference.getInstance(mContext).getRecordFormat(),
                            mFileDescriptor, memLen, offset,
                            mWidth, mHeight, mFrameRate, mVideoBitRate,
                            mRecSubWidth, mRecSubHeight, mRecSubFrameRate, mRecSubVideoBitRate,
                            mAudioMode, mAudioSource, mAudioSampleRate, mAudioChannel, mTimeLapseIntermission);
                } else {
                    ret = mFrontCamera.initCameraRec(file, DVRPreference.getInstance(mContext).getRecordFormat(),
                            mFileDescriptor, 0, 0,
                            mWidth, mHeight, mFrameRate, mVideoBitRate,
                            0, 0, 0, 0,
                            mAudioMode, mAudioSource, mAudioSampleRate, mAudioChannel, mTimeLapseIntermission);
                }
            } else {
                ret = mFrontCamera.initCameraRec(file, DVRPreference.getInstance(mContext).getRecordFormat()
                        , mWidth, mHeight, mFrameRate, mVideoBitRate, mAudioMode, mAudioSampleRate);
            }
            if(!ret) {
                Logger.e(TAG, "-initRecorder--- error");
                return false;
            }
        } else {
            Logger.i(TAG, "-initRecorder---checkStorageSpace error");
            return false;
        }
        if(mYuvShareBufferEnabled) {
            FileDescriptor mFileDescriptor = mFrontCamera.getYuvFileDescriptor(mContext,mYuvShareBufferWidth,mYuvShareBufferHeight);
            int memLen = mFrontCamera.getYuvShareBufferMemLen();
            int offset = mFrontCamera.getYuvShareBufferOffset();
            mFrontCamera.setMemoryFileFileDescriptor(mFileDescriptor,mFrontCamera.getStartIndex(),memLen,offset,mYuvShareBufferWidth,mYuvShareBufferHeight,mYuvShareBufferFps);
        }
        return true;
    }

    private boolean createSubStreamFile() {
        String subVideoFile = getSubVideoFile(FRONT_CAMERA);
        if(checkSubStreamSpace(subVideoFile,0,FRONT_CAMERA)) {
            mFrontCamera.setSubVideoFile(subVideoFile);
            if (mAudioMode == 1) {
                String subAudioFile = getSubAudioFile(FRONT_CAMERA);
                if(checkSubStreamSpace(subAudioFile,1,FRONT_CAMERA)) {
                    mFrontCamera.setSubAudioFile(subAudioFile);
                } else {
                    Logger.e(TAG, "-startRecorder---file---");
                }
            }
        } else {
            Logger.e(TAG, "-startRecorder---setSubAudioFile--failed---");
        }
        return true;
    }

    @Override
    public void stopRecorder() {
        if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            mFrontCamera.stopH264ReadShareBuffer();
        }
        mFrontCamera.stopRecord();
        if(mYuvShareBufferEnabled) {
            mFrontCamera.stopYuvReadShareBuffer();
        }
        if (isLock) {
            StorageUtils.lockFile(mPreFrontFile);
            mPreFrontFile = "";
            isLock = false;
        }
    }

    @Override
    public void forceStopRecord() {
        Logger.d(TAG,"--forceStopRecord--");
        if (mFrontCamera != null) {
            mFrontCamera.forceStopRecord();
        }
    }

    @Override
    public int setNextFile() {
        String file = getVideoFile(FRONT_CAMERA);
        if (checkStorageSpace(file)) {
            Logger.i(TAG, "-setNextFile---file---" + file);
            mFrontCamera.setNextFile(file);
            if (isLock) {
                StorageUtils.lockFile(mPreFrontFile);
            }
            mPreFrontFile = file;
        } else {
            Logger.i(TAG, "-setNextFile---checkStorageSpace--failed---" + file);
            return RECORD_STATUS_STORAGE_ERROR;
        }
        if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            if(!createSubStreamFile()) {
                Logger.i(TAG, "-setNextFile---createSubStreamFile--failed---");
            }
        }
        return RECORD_STATUS_SUCCESS;
    }

    @Override
    public int getCameraCount() {
        return 1;
    }

    @Override
    public void release() {
        Logger.i(TAG, "------release");
        if (mFrontCamera != null) {
            mFrontCamera.release();
            mFrontCamera = null;
        }
        haveInit = false;
    }

    int mClickTimes;
    long mClickInterval = 0;
    int status = FOUR_DIRECTION;
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        Log.e(TAG,"event.getAction():"+getString(event.getAction()));
        if (event.getAction() == MotionEvent.ACTION_DOWN){
            originX = event.getX();
            originY = event.getY();
            if(mClickInterval == 0) {
                mClickInterval = System.currentTimeMillis();
            }
            mClickTimes++;
        }else if (event.getAction() == MotionEvent.ACTION_UP) {

            if (System.currentTimeMillis() - mClickInterval <= 500){
                if (mClickTimes >= 2){
                    mClickTimes = 0;
                    mClickInterval = 0;
                    int cameraIndex = 0;
                    int x,y;
                    if (originX <= 720){
                        x = 0;
                        cameraIndex = 0;
                    }else{
                        cameraIndex = 1;
                        x = 720;
                    }
                    if (originY <= 400){
                        y = 0;
                    }else{
                        y = 400;
                        cameraIndex += 2;
                    }
                    switch (status){
                        case FULL_SCREEEN:
                            fullScreenPreviewPosition(-1);
                            status = FOUR_DIRECTION;
                            break;
                        case FOUR_DIRECTION:
                            fullScreenPreviewPosition(cameraIndex);
                            status = FULL_SCREEEN;
                            break;
                    }
                }
            }else{
                mClickTimes = 0;
                mClickInterval = 0;
            }

            float dx = event.getX() - originX;
            float dy = originY - event.getY();
            setAW360CameraPreviewPosition((int)dx,(int)dy);
        }
        return true;
    }

    private String getString(int event){
        String ret = "";
        switch (event){
            case MotionEvent.ACTION_DOWN:
                ret = "ACTION_DOWN";
                break;
            case MotionEvent.ACTION_UP:
                ret = "ACTION_UP";
                break;
            case MotionEvent.ACTION_MOVE:
                ret = "ACTION_MOVE";
                break;
        }
        return ret;
    }

    @Override
    public boolean takePicture() {
        if (mFrontCamera != null) {
            mFrontCamera.addRawImageCallbackBuffer(mFrontCamera.getTakePictureYuvSize());
            mFrontCamera.takePictureAsync(getPictureFile(FRONT_CAMERA));
        }
        return true;
    }

    @Override
    public boolean previewMax(int cameraIndex) {
        Logger.i(TAG, "not support previewMax");
        return true;
    }

    private Camera.Size getSupportVideoSize() {
        List<Camera.Size> sizes = mFrontCamera.getSupportVideoSize();
        Camera.Size pSize = Utils.stringToSize(DVRPreference.getInstance(mContext)
                .getFrontRecordSize(), mFrontCamera);
        if (sizes.size() != 0) {
            if (pSize == null) {
                return sizes.get(0);
            }
            for (Camera.Size size : sizes) {
                if (size.equals(pSize)) {
                    return size;
                }
            }
            return sizes.get(0);
        }
        return null;
    }
}
