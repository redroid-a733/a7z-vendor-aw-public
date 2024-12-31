package com.softwinner.dvr.dvr;

import android.content.Context;
import android.hardware.Camera;

import com.softwinner.dvr.camera.BaseCamera;
import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.util.FileUtils;
import com.softwinner.dvr.util.Logger;
import com.softwinner.dvr.util.StorageUtils;
import com.softwinner.dvr.util.Utils;

import java.io.FileDescriptor;
import java.util.List;

/**
 * Created by aw on 20-10-25.
 * func： 4路独立显示
 */

public class SixCameraDVR extends BaseDVR {
    private static final String TAG = "SixCameraDVR";

    private static final int VideoBitRate = 2 * 1000 * 1000;//码率
    private static final int FrameRate = 12;//帧率 (4路编码/不支持同时解码)
    private static final int SubVideoBitRate = 2 * 1000 * 1000;
    private static final int SubFrameRate = 12;//帧率 (8路编码/不支持同时解码)

    private boolean mDoubleStreamSwitch = false;
    private boolean mSubStreamSwitch = false;
    private int mTimeLapseIntermission = 0;
    private int mAudioMode = 0;

    private boolean mYuvShareBufferEnabled = false;
    private int mYuvShareBufferWidth = 1280;
    private int mYuvShareBufferHeight = 720;
    private int mYuvShareBufferFps = 5;

    public SixCameraDVR(BaseCamera frontCamera, BaseCamera reverseCamera, BaseCamera leftCamera,
                         BaseCamera rightCamera, BaseCamera innerCamera, BaseCamera underCamera, Context context) {
        mFrontCamera = frontCamera;
        mReverseCamera = reverseCamera;
        mLeftCamera = leftCamera;
        mRightCamera = rightCamera;
        mInnerCamera = innerCamera;
        mUnderCamera = underCamera;
        mContext = context;
    }

    @Override
    public int startRecorder() {
        Logger.i(TAG, "-startRecorder---file---");
        DVRApplication.getInstance().getDVR().setVideoBitRate(VideoBitRate);
        if (mFrontCamera == null || mReverseCamera == null || mLeftCamera == null
                || mRightCamera == null || mInnerCamera == null || mUnderCamera == null) {
            Logger.d(TAG, "mInnerCamera = " + mInnerCamera
                    + ",  mUnderCamera = " + mUnderCamera);
            return RECORD_STATUS_OPEN_CAMERA_FAILED;
        }
        mAudioMode = 1;
        if (DVRPreference.getInstance(mContext).isRecordMute()) {
            mAudioMode = 0;
        }
        mTimeLapseIntermission = DVRPreference.getInstance(mContext).getTimeLapseIntermission();
        mSubStreamSwitch = DVRPreference.getInstance(mContext).isSubStream();
        mDoubleStreamSwitch = DVRPreference.getInstance(mContext).isDoubleStream();
        Logger.i(TAG, "-initRecorder---mTimeLapse:" + mTimeLapseIntermission
                + ",mSubStreamSwitch:"+mSubStreamSwitch
                + ",mAudioMode:"+mAudioMode);

        if (!(initRecorder(mFrontCamera,FRONT_CAMERA)
                && initRecorder(mReverseCamera,REVERSE_CAMERA)
                && initRecorder(mLeftCamera,LEFT_CAMERA)
                && initRecorder(mRightCamera,RIGHT_CAMERA)
                && initRecorder(mInnerCamera, INNER_CAMERA)
                && initRecorder(mUnderCamera, UNDER_CAMERA))) {
            Logger.e(TAG, "-startRecorder---initRecorder--failed");
            return RECORD_STATUS_STORAGE_ERROR;
        }
        Logger.i(TAG, "-startRecorder---initRecorder---success");
        if(!(startRecord(mFrontCamera,FRONT_CAMERA)
                && startRecord(mReverseCamera,REVERSE_CAMERA)
                && startRecord(mLeftCamera,LEFT_CAMERA)
                && startRecord(mRightCamera,RIGHT_CAMERA)
                && startRecord(mInnerCamera, INNER_CAMERA)
                && startRecord(mUnderCamera, UNDER_CAMERA))) {
            Logger.e(TAG, "-startRecorder--failed");
            return RECORD_STATUS_STORAGE_ERROR;
        }
        Logger.i(TAG, "-startRecorder---startRecord---success");
        if(!FileUtils.checkFileExists(mPreFrontFile)) {
            Logger.e(TAG, "-startRecorder---checkFileExists--failed---"+mPreFrontFile);
            return RECORD_STATUS_START_ERROR;
        }

        return RECORD_STATUS_SUCCESS;
    }

    private boolean startRecord(BaseCamera iCamera, int cameraType) {
        if(!iCamera.startRecord()) {
            Logger.e(TAG, "-startRecorder--failed cameraType:"+cameraType);
            return false;
        }
        if(mDoubleStreamSwitch) {
            if(createMainStreamFile(iCamera,cameraType)) {
                iCamera.startMainH264ReadShareBuffer(mContext,mAudioMode);
            } else {
                Logger.e(TAG, "-startRecorder---createMainStreamFile--failed---");
            }
            if(createSubStreamFile(iCamera,cameraType)) {
                iCamera.startH264ReadShareBuffer(mContext,mAudioMode);
            } else {
                Logger.e(TAG, "-startRecorder---createSubStreamFile--failed---");
            }
        } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            if(createSubStreamFile(iCamera,cameraType)) {
                iCamera.startH264ReadShareBuffer(mContext,mAudioMode);
            } else {
                Logger.e(TAG, "-startRecorder---createSubStreamFile--failed---");
            }
        }
        if(mYuvShareBufferEnabled) {
            iCamera.startYuvReadShareBuffer(mContext);
        }
        return true;
    }

    private boolean createMainStreamFile(BaseCamera iCamera, int cameraType) {
        Logger.i(TAG,"-createSubStreamFile start, type:"+cameraType);
        String mainVideoFile = getMainVideoFile(cameraType);
        if(checkSubStreamSpace(mainVideoFile,0,cameraType)) {
            iCamera.setMainVideoFile(mainVideoFile);
        } else {
            Logger.e(TAG, "-startRecorder---setSubAudioFile--failed---");
        }
        return true;
    }

    private boolean createSubStreamFile(BaseCamera iCamera, int cameraType) {
        Logger.i(TAG,"-createSubStreamFile start, type:"+cameraType);
        String subVideoFile = getSubVideoFile(cameraType);
        if(checkSubStreamSpace(subVideoFile,0,cameraType)) {
            iCamera.setSubVideoFile(subVideoFile);
            if (mAudioMode == 1) {
                String subAudioFile = getSubAudioFile(cameraType);
                if(checkSubStreamSpace(subAudioFile,1,cameraType)) {
                    iCamera.setSubAudioFile(subAudioFile);
                } else {
                    Logger.e(TAG, "-startRecorder---file---");
                }
            }
        } else {
            Logger.e(TAG, "-startRecorder---setSubAudioFile--failed---");
        }
        return true;
    }
    private boolean initRecorder(final BaseCamera iCamera, final int cameraType) {
        Logger.i(TAG, "-initRecorder--start--cameraType："+cameraType);
        boolean ret = false;
        int mWidth = iCamera.getRecWidth();
        int mHeight = iCamera.getRecHeight();
        int mFrameRate = 0;
        if(mWidth >= 1920 &&mHeight >= 1080)
        {
            mFrameRate = 12;
        }else{
            mFrameRate = iCamera.getFrameRate();
        }
        int mVideoBitRate = VideoBitRate;
        int mAudioSampleRate = iCamera.getAudioSampleRate();
        final String recordFile = getVideoFile(cameraType);
        Logger.i(TAG, "-initRecorder---file:" + recordFile);
        if(cameraType == FRONT_CAMERA)
            mPreFrontFile = recordFile;
        else if(cameraType == REVERSE_CAMERA)
            mPreReverseFile = recordFile;
        else if(cameraType == LEFT_CAMERA)
            mPreLeftFile = recordFile;
        else if(cameraType == RIGHT_CAMERA)
            mPreRightFile = recordFile;
        else if (cameraType == INNER_CAMERA)
            mPreInnerFile = recordFile;
        else if (cameraType == UNDER_CAMERA)
            mPreUnderFile = recordFile;
        if (checkStorageSpace(recordFile)) {
            Logger.i(TAG, "-initRecorder---checkStorageSpace---ok cameraType："+cameraType);
            if(mTimeLapseIntermission > 0 || mSubStreamSwitch || mDoubleStreamSwitch) {
                FileDescriptor mFileDescriptor0 = null;
                FileDescriptor mFileDescriptor = null;
                int memLen0 = 0;
                int memLen = 0;
                int offset0 = 0;
                int offset = 0;
                if(getSubStreamCallBackEnabled()) {
                    mFileDescriptor0 = iCamera.getMainH264FileDescriptor(mContext);
                    mFileDescriptor = iCamera.getH264FileDescriptor(mContext);
                    memLen0 = iCamera.getH264ShareBufferMemLen();
                    memLen = iCamera.getH264ShareBufferMemLen();
                    offset0 = iCamera.getH264ShareBufferOffset();
                    offset = iCamera.getH264ShareBufferOffset();
                }
                int mRecSubWidth = iCamera.getRecSubWidth();
                int mRecSubHeight = iCamera.getRecSubHeight();
                int mRecSubFrameRate = SubFrameRate;
                int mRecSubVideoBitRate = SubVideoBitRate;
                int mAudioSource = iCamera.getAudioSource();
                int mAudioChannel = iCamera.getAudioChannel();
                Logger.i(TAG, "-initRecorder---initCameraRec2 mFileDescriptor:" + mFileDescriptor
                        + ",memLen:"+memLen
                        +",offset:"+offset
                        +",mRecSubWidth:"+mRecSubWidth
                        +",mRecSubHeight:"+mRecSubHeight
                        +",mRecSubFrameRate:"+mRecSubFrameRate
                        +",mRecSubVideoBitRate:"+mRecSubVideoBitRate);
                if(mDoubleStreamSwitch) {
                    ret = iCamera.initCameraRec(DVRPreference.getInstance(mContext).getRecordFormat(), mFileDescriptor0, mFileDescriptor,
                            memLen0, offset0, memLen, offset,
                            mWidth, mHeight, mFrameRate, mVideoBitRate,
                            mRecSubWidth, mRecSubHeight, mRecSubFrameRate, mRecSubVideoBitRate,
                            mAudioMode, mAudioSource, mAudioSampleRate, mAudioChannel, mTimeLapseIntermission);
                    iCamera.startReadMainShareBuf();
                    iCamera.startReadSubShareBuf();
                } else if (mSubStreamSwitch) {
                    ret = iCamera.initCameraRec(recordFile, DVRPreference.getInstance(mContext).getRecordFormat(),
                            mFileDescriptor, memLen, offset,
                            mWidth, mHeight, mFrameRate, mVideoBitRate,
                            mRecSubWidth, mRecSubHeight, mRecSubFrameRate, mRecSubVideoBitRate,
                            mAudioMode, mAudioSource, mAudioSampleRate, mAudioChannel, mTimeLapseIntermission);
                    iCamera.startReadSubShareBuf();
                } else {
                    ret = iCamera.initCameraRec(recordFile, DVRPreference.getInstance(mContext).getRecordFormat(),
                            mFileDescriptor0, 0, 0,
                            mWidth, mHeight, mFrameRate, mVideoBitRate,
                            0, 0, 0, 0,
                            mAudioMode, mAudioSource, mAudioSampleRate, mAudioChannel, mTimeLapseIntermission);
                }
                if(mAudioChannel > 2 && mAudioChannel <= 16) {
                    int mCameraID = iCamera.getStartIndex();
                    int mAudioChIndex = mCameraID;
                    if(mCameraID == 1 || mCameraID == 2 || mCameraID == 3)
                        mAudioChIndex = mCameraID + 3;
                    Logger.d(TAG,"-initRecorder---SetAudioChannelIndex:"+mAudioChIndex);
                    iCamera.awCamRecSetAudioChannelIndex(mAudioChIndex);
                }
            } else {
                ret = iCamera.initCameraRec(recordFile, DVRPreference.getInstance(mContext).getRecordFormat(),
                        mWidth, mHeight, mFrameRate, mVideoBitRate, mAudioMode, mAudioSampleRate);
            }
            if(!ret) {
                Logger.e(TAG, "-initRecorder--- error cameraType："+cameraType);
                return false;
            }
        } else {
            Logger.i(TAG, "-initFrontRecorder---checkStorageSpace error cameraType："+cameraType);
            return false;
        }
        Logger.i(TAG, "-initRecorder--end--cameraType："+cameraType);
        if(mYuvShareBufferEnabled) {
            FileDescriptor mFileDescriptor = iCamera.getYuvFileDescriptor(mContext,mYuvShareBufferWidth,mYuvShareBufferHeight);
            int memLen = iCamera.getYuvShareBufferMemLen();
            int offset = iCamera.getYuvShareBufferOffset();
            iCamera.setMemoryFileFileDescriptor(mFileDescriptor,iCamera.getStartIndex(),memLen,offset,mYuvShareBufferWidth,mYuvShareBufferHeight,mYuvShareBufferFps);
        }
        return true;
    }

    @Override
    public synchronized void stopRecorder() {
        Logger.d(TAG,"--stopRecorder--");
        if (mFrontCamera != null) {
            mFrontCamera.stopRecord();
            if(mDoubleStreamSwitch) {
                mFrontCamera.stopMainH264ReadShareBuffer();
                mFrontCamera.stopH264ReadShareBuffer();
            } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
                mFrontCamera.stopH264ReadShareBuffer();
            }

            if (isLock) {
                StorageUtils.lockFile(mPreFrontFile);
                mPreFrontFile = "";
            }
            if(mYuvShareBufferEnabled) {
                mFrontCamera.stopYuvReadShareBuffer();
            }
        }
        if (mReverseCamera != null) {
            mReverseCamera.stopRecord();
            if(mDoubleStreamSwitch) {
                mReverseCamera.stopMainH264ReadShareBuffer();
                mReverseCamera.stopH264ReadShareBuffer();
            } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
                mReverseCamera.stopH264ReadShareBuffer();
            }

            if (isLock) {
                StorageUtils.lockFile(mPreReverseFile);
                mPreReverseFile = "";
            }
            if(mYuvShareBufferEnabled) {
                mReverseCamera.stopYuvReadShareBuffer();
            }
        }

        if (mLeftCamera != null) {
            mLeftCamera.stopRecord();
            if (mDoubleStreamSwitch) {
                mLeftCamera.stopMainH264ReadShareBuffer();
                mLeftCamera.stopH264ReadShareBuffer();
            } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
                mLeftCamera.stopH264ReadShareBuffer();
            }

            if (isLock) {
                StorageUtils.lockFile(mPreLeftFile);
                mPreLeftFile = "";
            }
            if(mYuvShareBufferEnabled) {
                mLeftCamera.stopYuvReadShareBuffer();
            }
        }

        if (mRightCamera != null) {
            mRightCamera.stopRecord();
            if (mDoubleStreamSwitch) {
                mRightCamera.stopMainH264ReadShareBuffer();
                mRightCamera.stopH264ReadShareBuffer();
            } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
                mRightCamera.stopH264ReadShareBuffer();
            }

            if (isLock) {
                StorageUtils.lockFile(mPreRightFile);
                mPreRightFile = "";
                isLock = false;
            }
            if(mYuvShareBufferEnabled) {
                mRightCamera.stopYuvReadShareBuffer();
            }
        }

        if (mInnerCamera != null) {
            mInnerCamera.stopRecord();
            if (mDoubleStreamSwitch) {
                mInnerCamera.stopMainH264ReadShareBuffer();
                mInnerCamera.stopH264ReadShareBuffer();
            } else if (mSubStreamSwitch && getSubStreamCallBackEnabled()) {
                mInnerCamera.stopH264ReadShareBuffer();
            }

            if (isLock) {
                StorageUtils.lockFile(mPreInnerFile);
                mPreInnerFile = "";
                isLock = false;
            }
            if (mYuvShareBufferEnabled) {
                mInnerCamera.stopYuvReadShareBuffer();
            }
        }

        if (mUnderCamera != null) {
            mUnderCamera.stopRecord();
            if (mDoubleStreamSwitch) {
                mUnderCamera.stopMainH264ReadShareBuffer();
                mUnderCamera.stopH264ReadShareBuffer();
            } else if (mSubStreamSwitch && getSubStreamCallBackEnabled()) {
                mUnderCamera.stopH264ReadShareBuffer();
            }

            if (isLock) {
                StorageUtils.lockFile(mPreUnderFile);
                mPreUnderFile = "";
                isLock = false;
            }
            if (mYuvShareBufferEnabled) {
                mUnderCamera.stopYuvReadShareBuffer();
            }
        }
    }

    @Override
    public void forceStopRecord() {
        Logger.d(TAG,"--forceStopRecord--");
        if (mFrontCamera != null) {
            mFrontCamera.forceStopRecord();
        }
        if (mReverseCamera != null) {
            mReverseCamera.forceStopRecord();
        }
        if (mLeftCamera != null) {
            mLeftCamera.forceStopRecord();
        }
        if (mRightCamera != null) {
            mRightCamera.forceStopRecord();
        }
        if (mInnerCamera != null) {
            mInnerCamera.forceStopRecord();
        }
        if (mUnderCamera != null) {
            mUnderCamera.forceStopRecord();
        }
    }

    @Override
    public synchronized int setNextFile() {
        String file = getVideoFile(FRONT_CAMERA);
        Logger.i(TAG, "--NEXT FILE=" + file);
        if (checkStorageSpace(file)) {
            mFrontCamera.setNextFile(file);
            if (isLock) {
                StorageUtils.lockFile(mPreFrontFile);
            }
            mPreFrontFile = file;
        } else {
            Logger.e(TAG, "-setNextFile---checkStorageSpace--FRONT_CAMERA failed" + file);
            return RECORD_STATUS_STORAGE_ERROR;
        }
        if(mDoubleStreamSwitch) {
            if(!createMainStreamFile(mFrontCamera,FRONT_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createMainStreamFile--FRONT_CAMERA failed");
            }
            if(!createSubStreamFile(mFrontCamera,FRONT_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createSubStreamFile--FRONT_CAMERA failed");
            }
        } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            if(!createSubStreamFile(mFrontCamera,FRONT_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createSubStreamFile--FRONT_CAMERA failed");
            }
        }

        String file2 = getVideoFile(REVERSE_CAMERA);
        Logger.i(TAG, "--NEXT FILE2=" + file2);
        if (checkStorageSpace(file2)) {
            mReverseCamera.setNextFile(file2);
            if (isLock) {
                StorageUtils.lockFile(mPreReverseFile);
            }
            mPreReverseFile = file2;
        } else {
            Logger.e(TAG, "-setNextFile---checkStorageSpace--FRONT_CAMERA failed" + file);
            return RECORD_STATUS_STORAGE_ERROR;
        }
        if(mDoubleStreamSwitch) {
            if(!createMainStreamFile(mReverseCamera,REVERSE_CAMERA)) {
                Logger.e(TAG, "-setNextFile---createMainStreamFile--REVERSE_CAMERA failed");
            }
            if(!createSubStreamFile(mReverseCamera,REVERSE_CAMERA)) {
                Logger.e(TAG, "-setNextFile---createSubStreamFile--REVERSE_CAMERA failed");
            }
        } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            if(!createSubStreamFile(mReverseCamera,REVERSE_CAMERA)) {
                Logger.e(TAG, "-setNextFile---createSubStreamFile--REVERSE_CAMERA failed");
            }
        }

        String file3 = getVideoFile(LEFT_CAMERA);
        Logger.i(TAG, "--NEXT FILE3=" + file3);
        if (checkStorageSpace(file3)) {
            mLeftCamera.setNextFile(file3);
            if (isLock) {
                StorageUtils.lockFile(mPreLeftFile);
            }
            mPreLeftFile = file3;
        } else {
            Logger.e(TAG, "-setNextFile---checkStorageSpace--LEFT_CAMERA failed");
            return RECORD_STATUS_STORAGE_ERROR;
        }
        if(mDoubleStreamSwitch){
            if(!createMainStreamFile(mLeftCamera,LEFT_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createStreamFile--LEFT_CAMERA failed");
            }
            if(!createSubStreamFile(mLeftCamera,LEFT_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createSubStreamFile--LEFT_CAMERA failed");
            }
        } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            if(!createSubStreamFile(mLeftCamera,LEFT_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createSubStreamFile--LEFT_CAMERA failed");
            }
        }

        String file4 = getVideoFile(RIGHT_CAMERA);
        Logger.i(TAG, "--NEXT FILE4=" + file4);
        if (checkStorageSpace(file4)) {
            mRightCamera.setNextFile(file4);
            if (isLock) {
                StorageUtils.lockFile(mPreRightFile);
            }
            mPreRightFile = file4;
        } else {
            Logger.e(TAG, "-setNextFile--checkStorageSpace--mRightCamera failed");
            return RECORD_STATUS_STORAGE_ERROR;
        }
        if(mDoubleStreamSwitch) {
            if(!createMainStreamFile(mRightCamera,RIGHT_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createMainStreamFile--RIGHT_CAMERA failed");
            }
            if(!createSubStreamFile(mRightCamera,RIGHT_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createSubStreamFile--RIGHT_CAMERA failed");
            }
        } else if(mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            if(!createSubStreamFile(mRightCamera,RIGHT_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createSubStreamFile--RIGHT_CAMERA failed");
            }
        }

        String file5 = getVideoFile(INNER_CAMERA);
        Logger.i(TAG, "--NEXT FILE5 = " + file5);
        if (checkStorageSpace(file5)) {
            mInnerCamera.setNextFile(file5);
            if (isLock) {
                StorageUtils.lockFile(mPreInnerFile);
            }
            mPreInnerFile = file5;
        } else {
            Logger.e(TAG, "-setNextFile--checkStorageSpace--mInnerCamera failed");
            return RECORD_STATUS_STORAGE_ERROR;
        }
        if (mDoubleStreamSwitch) {
            if (!createMainStreamFile(mInnerCamera, INNER_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createMainStreamFile--INNER_CAMERA failed");
            }
            if (!createSubStreamFile(mInnerCamera, INNER_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createSubStreamFile--INNER_CAMERA failed");
            }
        } else if (mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            if(!createSubStreamFile(mInnerCamera, INNER_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createSubStreamFile--INNER_CAMERA failed");
            }
        }

        String file6 = getVideoFile(UNDER_CAMERA);
        Logger.i(TAG, "--NEXT FILE6 = " + file6);
        if (checkStorageSpace(file6)) {
            mUnderCamera.setNextFile(file6);
            if (isLock) {
                StorageUtils.lockFile(mPreUnderFile);
            }
            mPreUnderFile = file6;
        } else {
            Logger.e(TAG, "-setNextFile--checkStorageSpace--mUnderCamera failed");
            return RECORD_STATUS_STORAGE_ERROR;
        }
        if (mDoubleStreamSwitch) {
            if (!createMainStreamFile(mUnderCamera, UNDER_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createMainStreamFile--UNDER_CAMERA failed");
            }
            if (!createSubStreamFile(mUnderCamera, UNDER_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createSubStreamFile--UNDER_CAMERA failed");
            }
        } else if (mSubStreamSwitch && getSubStreamCallBackEnabled()) {
            if(!createSubStreamFile(mUnderCamera, UNDER_CAMERA)) {
                Logger.e(TAG, "-setNextFile--createSubStreamFile--UNDER_CAMERA failed");
            }
        }

        return RECORD_STATUS_SUCCESS;
    }

    @Override
    public int getCameraCount() {
        return 6;
    }

    @Override
    public void release() {
        Logger.i(TAG, "------release");
        if (mFrontCamera != null) {
            mFrontCamera.release();
            mFrontCamera = null;
        }

        if (mReverseCamera != null) {
            mReverseCamera.release();
            mReverseCamera = null;
        }

        if (mRightCamera != null) {
            mRightCamera.release();
            mRightCamera = null;
        }

        if (mLeftCamera != null) {
            mLeftCamera.release();
            mLeftCamera = null;
        }
        if (mInnerCamera != null) {
            mInnerCamera.release();
            mInnerCamera = null;
        }
        if (mUnderCamera != null) {
            mUnderCamera.release();
            mUnderCamera = null;
        }
        haveInit = false;
    }

    @Override
    public boolean takePicture() {
        if (mFrontCamera != null) {
            mFrontCamera.addRawImageCallbackBuffer(mFrontCamera.getTakePictureYuvSize());
            mFrontCamera.takePictureAsync(getPictureFile(FRONT_CAMERA));
        }

        if (mReverseCamera != null) {
            mReverseCamera.addRawImageCallbackBuffer(mReverseCamera.getTakePictureYuvSize());
            mReverseCamera.takePictureAsync(getPictureFile(REVERSE_CAMERA));
        }

        if (mLeftCamera != null) {
            mLeftCamera.addRawImageCallbackBuffer(mLeftCamera.getTakePictureYuvSize());
            mLeftCamera.takePictureAsync(getPictureFile(LEFT_CAMERA));
        }

        if (mRightCamera != null) {
            mRightCamera.addRawImageCallbackBuffer(mRightCamera.getTakePictureYuvSize());
            mRightCamera.takePictureAsync(getPictureFile(RIGHT_CAMERA));
        }

        if (mInnerCamera != null) {
            mInnerCamera.addRawImageCallbackBuffer(mInnerCamera.getTakePictureYuvSize());
            mInnerCamera.takePictureAsync(getPictureFile(INNER_CAMERA));
        }

        if (mUnderCamera != null) {
            mUnderCamera.addRawImageCallbackBuffer(mUnderCamera.getTakePictureYuvSize());
            mUnderCamera.takePictureAsync(getPictureFile(UNDER_CAMERA));
        }
        return true;
    }

    @Override
    public boolean previewMax(int cameraindex) {
        Logger.i(TAG, "previewMax" + cameraindex);
        return true;
    }

    private Camera.Size getFrontSupportVideoSize() {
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

    private Camera.Size getReverseSupportVideoSize() {
        List<Camera.Size> sizes = mReverseCamera.getSupportVideoSize();
        Camera.Size pSize = Utils.stringToSize(DVRPreference.getInstance(mContext)
                .getReverseRecordSize(), mReverseCamera);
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

    private Camera.Size getLeftSupportVideoSize() {
        List<Camera.Size> sizes = mLeftCamera.getSupportVideoSize();
        Camera.Size pSize = Utils.stringToSize(DVRPreference.getInstance(mContext)
                .getLeftRecordSize(), mLeftCamera);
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

    private Camera.Size getRightSupportVideoSize() {
        List<Camera.Size> sizes = mRightCamera.getSupportVideoSize();
        Camera.Size pSize = Utils.stringToSize(DVRPreference.getInstance(mContext)
                .getRightRecordSize(), mRightCamera);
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

    @Override
    public BaseCamera getFrontCamera() {
        return super.getFrontCamera();
    }

}
