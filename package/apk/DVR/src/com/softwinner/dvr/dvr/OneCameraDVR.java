package com.softwinner.dvr.dvr;

import android.app.AlarmManager;
import android.content.Context;
import android.hardware.Camera;
import android.icu.util.Calendar;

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
 * func： 单路显示(包含多路拼接)
 */

public class OneCameraDVR extends BaseDVR {
    private static final String TAG = "OneCameraDVR";

    private boolean mDoubleStreamSwitch = false;
    private boolean mSubStreamSwitch = false;
    private int mTimeLapseIntermission = 0;
    private int mAudioMode = 0;

    private boolean mYuvShareBufferEnabled = false;
    private int mYuvShareBufferWidth = 1280;
    private int mYuvShareBufferHeight = 720;
    private int mYuvShareBufferFps = 25;

    public OneCameraDVR(BaseCamera camera, Context context) {
        mContext = context;
        mFrontCamera = camera;
    }

    void setDate(int year, int month, int day) {
        Calendar c = Calendar.getInstance();

        c.set(Calendar.YEAR, year);
        c.set(Calendar.MONTH, month);
        c.set(Calendar.DAY_OF_MONTH, day);
        long when = Math.max(c.getTimeInMillis(), 1194220800000L);

        if (when / 1000 < Integer.MAX_VALUE) {
            ((AlarmManager) mContext.getSystemService(Context.ALARM_SERVICE)).setTime(when);
        }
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
        mDoubleStreamSwitch = DVRPreference.getInstance(mContext).isDoubleStream();
        mSubStreamSwitch = DVRPreference.getInstance(mContext).isSubStream();
        if(mFrontCamera.getCameraCount() == 4 || mFrontCamera.getCameraCount() == 6) {
            Logger.d(TAG,"this is 4in1 or 6inl camera , disable DoubleStream and SubStream Record");
            mDoubleStreamSwitch = false;
            mSubStreamSwitch = false;
        }
        Logger.i(TAG, "-initRecorder---mTimeLapse:" + mTimeLapseIntermission
                + ",mSubStreamSwitch:"+mSubStreamSwitch
                + ",mAudioMode:"+mAudioMode);
        if(!initRecorder()) {
            Logger.e(TAG, "-startRecorder---initRecorder--failed---");
            return RECORD_STATUS_STORAGE_ERROR;
        }
        Logger.i(TAG, "-startRecorder---initRecorder---success");
        if(!mFrontCamera.startRecord()) {
            Logger.e(TAG, "-startRecorder---initRecorder--failed---");
            return RECORD_STATUS_STORAGE_ERROR;
        }
        Logger.i(TAG, "-startRecorder---startRecord---success");
        if (mDoubleStreamSwitch) {
            Logger.i(TAG, "-startRecorder---mDoubleStreamSwitch---enabled");
            if (createMainStreamFile()) {
                mFrontCamera.startMainH264ReadShareBuffer(mContext, mAudioMode);
            } else {
                Logger.e(TAG, "-startRecorder---createMainStreamFile--failed---");
            }
            if (createSubStreamFile()) {
                mFrontCamera.startH264ReadShareBuffer(mContext, mAudioMode);
            } else {
                Logger.e(TAG, "-startRecorder---createSubStreamFile--failed---");
            }
        } else if (mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            Logger.i(TAG, "-startRecorder---mSubStreamSwitch---enabled");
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

    private boolean createMainStreamFile() {
        String MainVideoFile = getMainVideoFile(FRONT_CAMERA);
        if(checkSubStreamSpace(MainVideoFile,0,FRONT_CAMERA)) {
            mFrontCamera.setMainVideoFile(MainVideoFile);
        } else {
            Logger.e(TAG, "-startRecorder---setSubAudioFile--failed---");
        }
        return true;
    }

    private boolean initRecorder() {
        Logger.i(TAG, "-initRecorder---");
        boolean ret = false;
        int mWidth = mFrontCamera.getRecWidth();
        int mHeight = mFrontCamera.getRecHeight();
        int mFrameRate = mFrontCamera.getFrameRate();
        int mVideoBitRate = mFrontCamera.getVideoBitRate();
        int mAudioSampleRate = mFrontCamera.getAudioSampleRate();

        final String file = getVideoFile(FRONT_CAMERA);
        Logger.i(TAG, "-initRecorder---file:" + file);
        mPreFrontFile = file;
        if (checkStorageSpace(file)) {
            Logger.i(TAG, "-initRecorder---checkStorageSpace---ok");
            if(mTimeLapseIntermission > 0 || mSubStreamSwitch || mDoubleStreamSwitch) {
                FileDescriptor mFileDescriptor0 = null;
                FileDescriptor mFileDescriptor = null;
                int memLen0 = 0;
                int memLen = 0;
                int offset0 = 0;
                int offset = 0;
                if(getSubStreamCallBackEnabled()) {
                    mFileDescriptor0 = mFrontCamera.getMainH264FileDescriptor(mContext);
                    mFileDescriptor = mFrontCamera.getH264FileDescriptor(mContext);
                    memLen0 = mFrontCamera.getH264ShareBufferMemLen();
                    memLen = mFrontCamera.getH264ShareBufferMemLen();
                    offset0 = mFrontCamera.getH264ShareBufferOffset();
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
                if(mDoubleStreamSwitch) {
//                    ret = mFrontCamera.initCameraRec(DVRPreference.getInstance(mContext).getRecordFormat(),
//                            mWidth, mHeight, mFrameRate, mVideoBitRate,
//                            mRecSubWidth, mRecSubHeight, mRecSubFrameRate, mRecSubVideoBitRate,
//                            mAudioMode, mAudioSource, mAudioSampleRate, mAudioChannel, mTimeLapseIntermission);

                    ret = mFrontCamera.initCameraRec(DVRPreference.getInstance(mContext).getRecordFormat(), mFileDescriptor0, mFileDescriptor,
                            memLen0, offset0, memLen, offset,
                            mWidth, mHeight, mFrameRate, mVideoBitRate,
                            mRecSubWidth, mRecSubHeight, mRecSubFrameRate, mRecSubVideoBitRate,
                            mAudioMode, mAudioSource, mAudioSampleRate, mAudioChannel, mTimeLapseIntermission);
                    if(ret){
                       mFrontCamera.startReadMainShareBuf();
                       mFrontCamera.startReadSubShareBuf();
                    }else{
                        Logger.e(TAG,"initCameraRec2 mDoubleStreamSwitch error!");
                    }
                } else if (mSubStreamSwitch) {
                    ret = mFrontCamera.initCameraRec(file, DVRPreference.getInstance(mContext).getRecordFormat(),
                            mFileDescriptor, memLen, offset,
                            mWidth, mHeight, mFrameRate, mVideoBitRate,
                            mRecSubWidth, mRecSubHeight, mRecSubFrameRate, mRecSubVideoBitRate,
                            mAudioMode, mAudioSource, mAudioSampleRate, mAudioChannel, mTimeLapseIntermission);
                    mFrontCamera.startReadSubShareBuf();
                } else {
                    ret = mFrontCamera.initCameraRec(file, DVRPreference.getInstance(mContext).getRecordFormat(),
                            mFileDescriptor0, 0, 0,
                            mWidth, mHeight, mFrameRate, mVideoBitRate,
                            0, 0, 0, 0,
                            mAudioMode, mAudioSource, mAudioSampleRate, mAudioChannel, mTimeLapseIntermission);
                }
                if(mAudioChannel > 2 && mAudioChannel <= 16) {
                    int mCameraID = mFrontCamera.getStartIndex();
                    int mAudioChIndex = mCameraID;
                    if(mCameraID == 1 || mCameraID == 2 || mCameraID == 3)
                        mAudioChIndex = mCameraID + 3;
                    Logger.d(TAG,"-initRecorder---SetAudioChannelIndex:"+mAudioChIndex);
                    mFrontCamera.awCamRecSetAudioChannelIndex(mAudioChIndex);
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
            Logger.e(TAG, "-initRecorder---checkStorageSpace error");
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
        mFrontCamera.stopRecord();
        if(mDoubleStreamSwitch) {
            mFrontCamera.stopMainH264ReadShareBuffer();
            mFrontCamera.stopH264ReadShareBuffer();
        } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            mFrontCamera.stopH264ReadShareBuffer();
        }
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
        if(mDoubleStreamSwitch) {
            if(!createMainStreamFile()) {
                Logger.i(TAG, "-setNextFile---createMainStreamFile--failed---");
            }
            if(!createSubStreamFile()) {
                Logger.i(TAG, "-setNextFile---createSubStreamFile--failed---");
            }
        } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            if(!createSubStreamFile()) {
                Logger.i(TAG, "-setNextFile---createSubStreamFile--failed---");
            }
        }
        return RECORD_STATUS_SUCCESS;
    }

    @Override
    protected boolean isSupportTouchControl() {
        return true;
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
        Logger.i(TAG, "previewMax" + cameraIndex);
        if (mFrontCamera != null) {
            mFrontCamera.previewMax(cameraIndex);
            return true;
        }
        return false;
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
