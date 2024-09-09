package com.softwinner.dvr.dvr;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.SurfaceTexture;
import android.os.PowerManager;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.util.Log;

import com.softwinner.dvr.camera.BaseCamera;
import com.softwinner.dvr.camera.CameraListener;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.util.FileUtils;
import com.softwinner.dvr.util.Logger;
import com.softwinner.dvr.util.StorageUtils;
import com.softwinner.dvr.util.Utils;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by aw on 20-10-25.
 */

public abstract class BaseDVR {
    private static final String TAG = "BaseDVR";
    protected BaseCamera mFrontCamera;
    protected BaseCamera mReverseCamera;
    protected BaseCamera mLeftCamera;
    protected BaseCamera mRightCamera;
    protected BaseCamera mInnerCamera;
    protected BaseCamera mUnderCamera;
    protected List<BaseCamera> mCameraLists = new ArrayList<>();
    protected long mMinSpace = 1 * 1000 * 1000 * 1000l;
    private int mVideoBitRate = 4 * 1000 * 1000;

    private boolean mSubStreamCallBackEnabled = true;

    public static final int FRONT_CAMERA = 1;
    public static final int REVERSE_CAMERA = 2;
    public static final int LEFT_CAMERA = 3;
    public static final int RIGHT_CAMERA = 4;
    public static final int INNER_CAMERA = 5;
    public static final int UNDER_CAMERA = 6;

    public static final int RECORD_STATUS_SUCCESS = 0;
    public static final int RECORD_STATUS_OPEN_CAMERA_FAILED = 1;
    public static final int RECORD_STATUS_STORAGE_ERROR = 2;
    public static final int RECORD_STATUS_INIT_ERROR = 3;
    public static final int RECORD_STATUS_START_ERROR = 4;

    private PowerManager.WakeLock mWakeLock;

    protected String mPreFrontFile;
    protected String mPreReverseFile;
    protected String mPreLeftFile;
    protected String mPreRightFile;
    protected String mPreInnerFile;
    protected String mPreUnderFile;

    protected List<String> subFrontVideoFileList = new ArrayList<>();
    protected List<String> subReverseVideoFileList = new ArrayList<>();
    protected List<String> subLeftVideoFileList = new ArrayList<>();
    protected List<String> subRightVideoFileList = new ArrayList<>();
    protected List<String> subInnerVideoFileList = new ArrayList<>();
    protected List<String> subUnderVideoFileList = new ArrayList<>();
    protected List<String> subFrontAudioFileList = new ArrayList<>();
    protected List<String> subReverseAudioFileList = new ArrayList<>();
    protected List<String> subLeftAudioFileList = new ArrayList<>();
    protected List<String> subRightAudioFileList = new ArrayList<>();
    protected List<String> subInnerAudioFileList = new ArrayList<>();
    protected List<String> subUnderAudioFileList = new ArrayList<>();
    protected int mSubFrontStreamFileCount = 0;
    protected int mSubReverseStreamFileCount = 0;
    protected int mSubLeftStreamFileCount = 0;
    protected int mSubRightStreamFileCount = 0;
    protected int mSubInnerStreamFileCount = 0;
    protected int mSubUnderStreamFileCount = 0;
    /**
     * mSubStreamFileCountMax
     * 子码流功能，控制每路子码流保存文件最大数量，当超出mSubStreamFileCountMax则删除第二旧的文件(第一个文件包含码头信息)
     * 默认路径：/mnt/sdcard/DVR/
     * 单个文件时长：与分段录像时长一致
     */
    protected int mSubStreamFileCountMax = 10;
    /**
     * SubFileMax
     * 子码流老化功能，控制每路子码流能存储的最大个数，当超出SUBFILEMAX则不再储存文件，仅读取到ddr中
     * 由于老化需求，会持续写文件至emmc中，为防止写文件太多导致磁盘碎片化过多影响性能，最大只能写SubFileMax个文件
     */
    protected int SubFileMax = 100;

    Context mContext;
    boolean haveInit = false;

    boolean isLock = false;
    boolean usbState = false;

    int cameraIdNum = 0;
    int[] cameraUsedId = {-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1};//20

    protected float originX,originY;

    int oritation = 0;
    int mMirror = 0;

    public void stopPreview() {
        if (mFrontCamera != null) {
            mFrontCamera.stopPreview();
        }

        if (mReverseCamera != null) {
            mReverseCamera.stopPreview();
        }

        if (mLeftCamera != null) {
            mLeftCamera.stopPreview();
        }

        if (mRightCamera != null) {
            mRightCamera.stopPreview();
        }

        if (mInnerCamera != null) {
            mInnerCamera.stopPreview();
        }

        if (mUnderCamera != null) {
            mUnderCamera.stopPreview();
        }
    }

    protected boolean isSupportTouchControl(){
        return false;
    }


    public boolean onTouchEvent(MotionEvent event) {
        if (!isSupportTouchControl()) {
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN){
            originX = event.getX();
            originY = event.getY();
        }else if (event.getAction() == MotionEvent.ACTION_UP){
            float dx =  event.getX() - originX;
            float dy = originY - event.getY();
            if (Math.abs(dx) >= 100 && Math.abs(dy) <= 30){
                mMirror = mMirror == 0? 1:0;
                for (BaseCamera camera:mCameraLists){
                    camera.awCamSetViewOrientation(0,0,mMirror);
                }
            }else if(dy <= -100 && Math.abs(dx) > 100){
                //clock
                oritation += 180;
                for (BaseCamera camera:mCameraLists){
                    camera.awCamSetViewOrientation(0,oritation,0);
                }
                if (oritation >= 360 || oritation < 0){
                    oritation = 0;
                }
            }else if(dx <= -100 && Math.abs(dy) > 100){
                oritation -= 180;
                for (BaseCamera camera:mCameraLists){
                    camera.awCamSetViewOrientation(0,oritation,0);
                }
                if (oritation >= 360 || oritation < 0){
                    oritation = 0;
                }
            }else if (dx >= 100 && dy >= 100){
                //clock
                oritation += 180;
                for (BaseCamera camera:mCameraLists){
                    camera.awCamSetViewOrientation(0,oritation,0);
                }
                if (oritation >= 360 || oritation < 0){
                    oritation = 0;
                }
            }else if (dx <= -100 && dy <= -100){
                oritation -= 180;
                for (BaseCamera camera:mCameraLists){
                    camera.awCamSetViewOrientation(0,oritation,0);
                }
                if (oritation >= 360 || oritation < 0){
                    oritation = 0;
                }
            }
        }
        return true;
    }

    public abstract int startRecorder();

    public abstract void stopRecorder();

    public abstract void forceStopRecord();

    public abstract int setNextFile();

    public abstract int getCameraCount();

    public abstract void release();

    public abstract boolean takePicture();

    public abstract boolean previewMax(int cameraIndex);

    public BaseCamera getFrontCamera() {
        return mFrontCamera;
    }

    public BaseCamera getReverseCamera() {
        return mReverseCamera;
    }

    public BaseCamera getLeftCamera() {
        return mLeftCamera;
    }

    public BaseCamera getRightCamera() {
        return mRightCamera;
    }

    public BaseCamera getInnerCamera() {
        return mInnerCamera;
    }

    public BaseCamera getUnderCamera() {
        return mUnderCamera;
    }

    public void setAW360CameraPreviewPosition(int dx, int dy) {
        if (mFrontCamera != null){
            mFrontCamera.setAW360CameraPreviewPosition(dx,dy);
        }
    }

    public void  fullScreenPreviewPosition(int cameraInde){
        if (mFrontCamera != null){
            mFrontCamera.fullScreenPreviewPosition(cameraInde);
        }
    }

    public void frontCameraStartPreview(SurfaceTexture surfaceTexture) throws IOException {
        Logger.i(TAG, "frontCameraStartPreview-106");
        if (mFrontCamera != null) {
            mFrontCamera.startPreview(surfaceTexture);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mFrontCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "frontCameraStartPreview camera == null");
        }
    }

    public void frontCameraStartPreview(SurfaceHolder surfaceHolder) throws IOException {
        Logger.i(TAG, "frontCameraStartPreview-118");
        if (mFrontCamera != null) {
            mFrontCamera.startPreview(surfaceHolder);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mFrontCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "frontCameraStartPreview camera == null");
        }
    }

    public void reverseCameraStartPreview(SurfaceTexture surfaceTexture) throws IOException {
        Logger.i(TAG, "reverseCameraStartPreview");
        if (mReverseCamera != null) {
            mReverseCamera.startPreview(surfaceTexture);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mReverseCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "reverseCameraStartPreview camera == null");
        }
    }

    public void reverseCameraStartPreview(SurfaceHolder surfaceHolder) throws IOException {
        Logger.i(TAG, "reverseCameraStartPreview");
        if (mReverseCamera != null) {
            mReverseCamera.startPreview(surfaceHolder);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mReverseCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "reverseCameraStartPreview camera == null");
        }
    }

    public void rightCameraStartPreview(SurfaceTexture surfaceTexture) throws IOException {
        Logger.i(TAG, "rightCameraStartPreview");
        if (mRightCamera != null) {
            mRightCamera.startPreview(surfaceTexture);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mRightCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "rightCameraStartPreview camera == null");
        }
    }

    public void rightCameraStartPreview(SurfaceHolder surfaceHolder) throws IOException {
        Logger.i(TAG, "rightCameraStartPreview");
        if (mRightCamera != null) {
            mRightCamera.startPreview(surfaceHolder);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mRightCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "rightCameraStartPreview camera == null");
        }
    }

    public void leftCameraStartPreview(SurfaceTexture surfaceTexture) throws IOException {
        Logger.i(TAG, "leftCameraStartPreview");
        if (mLeftCamera != null) {
            mLeftCamera.startPreview(surfaceTexture);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mLeftCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "leftCameraStartPreview camera == null");
        }
    }

    public void leftCameraStartPreview(SurfaceHolder surfaceHolder) throws IOException {
        Logger.i(TAG, "leftCameraStartPreview");
        if (mLeftCamera != null) {
            mLeftCamera.startPreview(surfaceHolder);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mLeftCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "leftCameraStartPreview camera == null");
        }
    }

    public void innerCameraStartPreview(SurfaceTexture surfaceTexture) throws IOException {
        Logger.i(TAG, "innerCameraStartPreview");
        if (mInnerCamera != null) {
            mInnerCamera.startPreview(surfaceTexture);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mInnerCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "innerCameraStartPreview camera == null");
        }
    }

    public void innerCameraStartPreview(SurfaceHolder surfaceHolder) throws IOException {
        Logger.i(TAG, "innerCameraStartPreview");
        if (mInnerCamera != null) {
            mInnerCamera.startPreview(surfaceHolder);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mInnerCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "innerCameraStartPreview camera == null");
        }
    }
    public void underCameraStartPreview(SurfaceTexture surfaceTexture) throws IOException {
        Logger.i(TAG, "UnderCameraStartPreview");
        if (mUnderCamera != null) {
            mUnderCamera.startPreview(surfaceTexture);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mUnderCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "UnderCameraStartPreview camera == null");
        }
    }

    public void underCameraStartPreview(SurfaceHolder surfaceHolder) throws IOException {
        Logger.i(TAG, "UnderCameraStartPreview");
        if (mUnderCamera != null) {
            mUnderCamera.startPreview(surfaceHolder);
            if (DVRPreference.getInstance(mContext.getApplicationContext()).haveWaterMark()) {
                mUnderCamera.startWaterMark();
            }
        } else {
            Logger.e(TAG, "UnderCameraStartPreview camera == null");
        }
    }




    protected boolean checkStorageSpace(String file) {
        //检查空间
        String path = file.substring(0, file.lastIndexOf(File.separatorChar));
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        if (StorageUtils.getAvailableSpace(path) < mMinSpace) {
            List<String> fileList = StorageUtils.getSortFiles(file);
            if (fileList == null || fileList.size() == 0) {
                Logger.i(TAG, "--getSortFiles after fileList is Empty");
                return false;
            }
            //清空
            String fileName = "";
            if (DVRPreference.getInstance(mContext).isPreAllocation()) {
                for (int i = 0; i < fileList.size(); i++) {
                    fileName = fileList.get(i);
                    if (0 == StorageUtils.releasePreFile(fileName)) {
                        Logger.i(TAG, "--releasePreFile:"+fileName);
                        boolean ret = new File(fileName).renameTo(new File(file));
                        if(!ret){
                           Logger.e(TAG,fileName+" renameTo "+file+" faild!");
                        }else{
                           Logger.d(TAG,fileName+" renameTo "+file+".");
                        }
                        FileUtils.removeVideoFile(fileName);
                        if(!FileUtils.addFile(file)) {
                            Logger.e(TAG,"add File failed");
                            return false;
                        }
                        break;
                    } else if (i == fileList.size() - 1) {
                        Logger.e(TAG, "--releasePreFile failed: no file to release");
                        return false;
                    } else {
                        Logger.w(TAG, "--releasePreFile failed :" + fileName);
                    }
                }
            } else {
                if (StorageUtils.getAvailableSpace(path) < mMinSpace) {
                    Logger.e(TAG, "error----------------getAvailableSpace = " + StorageUtils.getAvailableSpace(path) +
                            "---mMinSpace = " + mMinSpace);
                    ArrayList<String> paths = new ArrayList<>();
                    paths.add(DVRPreference.getInstance(mContext).getFrontVideoPath());
                    paths.add(DVRPreference.getInstance(mContext).getReverseVideoPath());
                    paths.add(DVRPreference.getInstance(mContext).getLeftVideoPath());
                    paths.add(DVRPreference.getInstance(mContext).getRightVideoPath());
                    paths.add(DVRPreference.getInstance(mContext).getInnerVideoPath());
                    paths.add(DVRPreference.getInstance(mContext).getUnderVideoPath());
                    paths.add(DVRPreference.getInstance(mContext).getPhotoPath());
                    paths.add(DVRPreference.getInstance(mContext).getLockPath());
                    for (String dirPath:paths){
                        File dvrSubDir = new File(dirPath);
                        if (!dvrSubDir.exists()){
                            break;
                        }
                        File[] canDeleteFiles = dvrSubDir.listFiles();
                        if (canDeleteFiles != null && canDeleteFiles.length > 0){
                            Arrays.sort(canDeleteFiles);
                            Logger.e(TAG,"---------del file:"+canDeleteFiles[0].getName());
                            try {
                                canDeleteFiles[0].delete();
                                FileUtils.removeVideoFile(canDeleteFiles[0].getPath());
                            }catch (Exception e){
                                e.printStackTrace();
                                Logger.e(TAG,"---------delete file error",e);
                            }
                        }

                    }
                }
                if(!FileUtils.addFile(file)) {
                    Logger.e(TAG,"add File failed");
                    return false;
                }
            }
        } else {
            if (DVRPreference.getInstance(mContext).isPreAllocation()) {
                long preSize = StorageUtils.calcPreFileSize(mVideoBitRate,DVRPreference.getInstance(mContext).getRecordDuration());
                int result = StorageUtils.createPreFile(file, preSize);
                Logger.i(TAG, "--PreAllocate create-" + file + "-result=" + result);
                if (result == -1) {
                    Logger.e(TAG, "--PreAllocate create failed:" + result);
                    return false;
                } else {
                    if(!FileUtils.addFile(file)) {
                        Logger.e(TAG,"add File failed");
                        return false;
                    }
                }
            } else {
                if(!FileUtils.addFile(file)) {
                    Logger.e(TAG,"add File failed");
                    return false;
                }
            }
        }
        Logger.i(TAG, "--checkStorageSpace- return true");
        return true;
    }

    protected boolean checkSubStreamSpace(String file, int streamType, int cameraType) {
        Logger.d(TAG, "checkSubStreamSpace---file = " + file + ", streamType = " + streamType + ", cameraType = " + cameraType);
        BaseCamera iCamera = null;
        if(cameraType == FRONT_CAMERA)
            iCamera = mFrontCamera;
        else if(cameraType == REVERSE_CAMERA)
            iCamera = mReverseCamera;
        else if(cameraType == LEFT_CAMERA)
            iCamera = mLeftCamera;
        else if(cameraType == RIGHT_CAMERA)
            iCamera = mRightCamera;
        else if (cameraType == INNER_CAMERA)
            iCamera = mInnerCamera;
        else if (cameraType == UNDER_CAMERA)
            iCamera = mUnderCamera;
        else
            iCamera = mFrontCamera;

        if(!iCamera.getEnableWriteSubStream()) {
            Logger.e(TAG, "Do not write h264 to emmc");
            return true;
        }

        String path = file.substring(0, file.lastIndexOf(File.separatorChar));
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        long space = StorageUtils.getAvailableSpace(path);
        if(space < 1 * 1000 * 1000 * 1000l) { //1G
            Logger.e(TAG, "getAvailableSpace < 1G , please check.");
            iCamera.setEnableWriteSubStream(false);
            return true;
        }
        if(mSubFrontStreamFileCount > SubFileMax ||
                mSubReverseStreamFileCount > SubFileMax ||
                mSubLeftStreamFileCount > SubFileMax ||
                mSubRightStreamFileCount > SubFileMax ||
                mSubInnerStreamFileCount > SubFileMax ||
                mSubUnderStreamFileCount > SubFileMax) {
            Logger.e(TAG,"cameraType:"+ cameraType +",SubStreamFileCount is to "+SubFileMax+", dont write to file!！");
            iCamera.setEnableWriteSubStream(false);
            return true;
        }
        List<String> subFileList = subFrontVideoFileList;
        if (cameraType == FRONT_CAMERA) {
            mSubFrontStreamFileCount ++;
            if(streamType == 0)
                subFileList = subFrontVideoFileList;
            else
                subFileList = subFrontAudioFileList;
        } else if (cameraType == REVERSE_CAMERA) {
            mSubReverseStreamFileCount ++;
            if(streamType == 0)
                subFileList = subReverseVideoFileList;
            else
                subFileList = subReverseAudioFileList;
        } else if (cameraType == LEFT_CAMERA) {
            mSubLeftStreamFileCount ++;
            if(streamType == 0)
                subFileList = subLeftVideoFileList;
            else
                subFileList = subLeftAudioFileList;
        } else if (cameraType == RIGHT_CAMERA) {
            mSubRightStreamFileCount ++;
            if(streamType == 0)
                subFileList = subRightVideoFileList;
            else
                subFileList = subRightAudioFileList;
        } else if (cameraType == INNER_CAMERA) {
            mSubInnerStreamFileCount ++;
            if (streamType == 0)
                subFileList = subInnerVideoFileList;
            else
                subFileList = subInnerAudioFileList;
        } else if (cameraType == UNDER_CAMERA) {
            mSubUnderStreamFileCount ++;
            if (streamType == 0)
                subFileList = subUnderVideoFileList;
            else
                subFileList = subUnderAudioFileList;
        }
        if (subFileList.size() >= mSubStreamFileCountMax) {
            Collections.sort(subFileList);
            Logger.w(TAG, "subVideoFileList is to "+ mSubStreamFileCountMax +", del " + subFileList.get(0));
            new File(subFileList.get(0)).delete();
            subFileList.remove(0);
        }
        subFileList.add(file);
        return true;
    }

    /**
     * 检查当前环境（如存储）是否可以拍照
     */
    private boolean canTakePicture() {
        String rootPath = DVRPreference.getInstance(mContext).getPhotoPath();
        while (StorageUtils.getAvailableSpace(rootPath) < mMinSpace) {
            File[] files = new File(rootPath).listFiles();
            if (files == null || files.length == 0) {
                return false;
            }
            //排序
            ArrayList<String> fileList = new ArrayList<>();
            for (File tmpFile : files) {
                if (tmpFile.getName().endsWith(".jpg")) {
                    fileList.add(tmpFile.getAbsolutePath());
                }
            }
            Collections.sort(fileList);
            //清空
            String fileName = fileList.get(0);
            File file = new File(fileName);
            if (file.exists()) {
                file.delete();
            }
        }

        return true;
    }

    /**
     * 获取视频文件名
     *
     * @return
     */
    protected String getVideoFile(int cameraType) {
        String suffix = ".ts";
        String result = "";
        switch (cameraType) {
            case FRONT_CAMERA:
                if (isLock) {
                    result = DVRPreference.getInstance(mContext).getLockPath() + "f_" + Utils
                            .getCurrentDateTime() + suffix;
                } else {
                    result = DVRPreference.getInstance(mContext).getFrontVideoPath() + "f_" +
                            Utils.getCurrentDateTime() + suffix;
                }
                break;
            case REVERSE_CAMERA:
                if (isLock) {
                    result = DVRPreference.getInstance(mContext).getLockPath() + "b_" + Utils
                            .getCurrentDateTime() + suffix;
                } else {
                    result = DVRPreference.getInstance(mContext).getReverseVideoPath() + "b_" +
                            Utils.getCurrentDateTime() + suffix;
                }
                break;
            case LEFT_CAMERA:
                if (isLock) {
                    result = DVRPreference.getInstance(mContext).getLockPath() + "l_" + Utils
                            .getCurrentDateTime() + suffix;
                } else {
                    result = DVRPreference.getInstance(mContext).getLeftVideoPath() + "l_" +
                            Utils.getCurrentDateTime() + suffix;
                }
                break;
            case RIGHT_CAMERA:
                if (isLock) {
                    result = DVRPreference.getInstance(mContext).getLockPath() + "r_" + Utils
                            .getCurrentDateTime() + suffix;
                } else {
                    result = DVRPreference.getInstance(mContext).getRightVideoPath() + "r_" +
                            Utils.getCurrentDateTime() + suffix;
                }
                break;
            case INNER_CAMERA:
                if (isLock) {
                    result = DVRPreference.getInstance(mContext).getLockPath() + "i_" + Utils
                            .getCurrentDateTime() + suffix;
                } else {
                    result = DVRPreference.getInstance(mContext).getInnerVideoPath() + "i_" +
                            Utils.getCurrentDateTime() + suffix;
                }
                break;
            case UNDER_CAMERA:
                if (isLock) {
                    result = DVRPreference.getInstance(mContext).getLockPath() + "u_" + Utils
                            .getCurrentDateTime() + suffix;
                } else {
                    result = DVRPreference.getInstance(mContext).getUnderVideoPath() + "u_" +
                            Utils.getCurrentDateTime() + suffix;
                }
                break;
        }
        return result;
    }

    /**
     * 获取子码流视频文件名
     *
     * @return
     */
    protected String getMainVideoFile(int cameraType) {
        String suffix = ".h264";
        String result = "";
        String Path = "/mnt/sdcard/DVR";
        switch (cameraType) {
            case FRONT_CAMERA:
                result = Path + "/front/m_f_" + Utils.getCurrentDateTime() + suffix;
                break;
            case REVERSE_CAMERA:
                result = Path + "/reverse/m_b_" + Utils.getCurrentDateTime() + suffix;
                break;
            case LEFT_CAMERA:
                result = Path + "/left/m_l_" + Utils.getCurrentDateTime() + suffix;
                break;
            case RIGHT_CAMERA:
                result = Path + "/right/m_r_" + Utils.getCurrentDateTime() + suffix;
                break;
            case INNER_CAMERA:
                result = Path + "/inner/m_i_" + Utils.getCurrentDateTime() + suffix;
                break;
            case UNDER_CAMERA:
                result = Path + "/under/m_u_" + Utils.getCurrentDateTime() + suffix;
                break;
        }
        return result;
    }

    /**
     * 获取子码流视频文件名
     *
     * @return
     */
    protected String getSubVideoFile(int cameraType) {
        String suffix = ".h264";
        String result = "";
        String Path = "/mnt/sdcard/DVR";
        switch (cameraType) {
            case FRONT_CAMERA:
                result = Path + "/front/s_f_" + Utils.getCurrentDateTime() + suffix;
                break;
            case REVERSE_CAMERA:
                result = Path + "/reverse/s_b_" + Utils.getCurrentDateTime() + suffix;
                break;
            case LEFT_CAMERA:
                result = Path + "/left/s_l_" + Utils.getCurrentDateTime() + suffix;
                break;
            case RIGHT_CAMERA:
                result = Path + "/right/s_r_" + Utils.getCurrentDateTime() + suffix;
                break;
			case INNER_CAMERA:
                result = Path + "/inner/s_i_" + Utils.getCurrentDateTime() + suffix;
                break;
            case UNDER_CAMERA:
                result = Path + "/under/s_u_" + Utils.getCurrentDateTime() + suffix;
                break;
        }
        return result;
    }

    /**
     * 获取子码流音频文件名
     *
     * @return
     */
    protected String getSubAudioFile(int cameraType) {
        String suffix = ".aac";
        String result = "";
        String Path = "/mnt/sdcard/DVR";
        switch (cameraType) {
            case FRONT_CAMERA:
                result = Path + "/front/s_f_" + Utils.getCurrentDateTime() + suffix;
                break;
            case REVERSE_CAMERA:
                result = Path + "/reverse/s_b_" + Utils.getCurrentDateTime() + suffix;
                break;
            case LEFT_CAMERA:
                result = Path + "/left/s_l_" + Utils.getCurrentDateTime() + suffix;
                break;
            case RIGHT_CAMERA:
                result = Path + "/right/s_r_" + Utils.getCurrentDateTime() + suffix;
                break;
            case INNER_CAMERA:
                result = Path + "/inner/s_i_" + Utils.getCurrentDateTime() + suffix;
                break;
            case UNDER_CAMERA:
                result = Path + "/under/s_u_" + Utils.getCurrentDateTime() + suffix;
                break;
        }
        return result;
    }

    /**
     * 获取照片文件名
     *
     * @return
     */
    protected String getPictureFile(int cameraType) {
        String suffix = ".jpg";
        switch (cameraType) {
            case FRONT_CAMERA:
                return DVRPreference.getInstance(mContext).getPhotoPath() + "f_" + Utils
                        .getCurrentDateTime() + suffix;
            case REVERSE_CAMERA:
                return DVRPreference.getInstance(mContext).getPhotoPath() + "b_" + Utils
                        .getCurrentDateTime() + suffix;
            case LEFT_CAMERA:
                return DVRPreference.getInstance(mContext).getPhotoPath() + "l_" + Utils
                        .getCurrentDateTime() + suffix;
            case RIGHT_CAMERA:
                return DVRPreference.getInstance(mContext).getPhotoPath() + "r_" + Utils
                        .getCurrentDateTime() + suffix;
            case INNER_CAMERA:
                return DVRPreference.getInstance(mContext).getPhotoPath() + "i_" + Utils
                        .getCurrentDateTime() + suffix;
            case UNDER_CAMERA:
                return DVRPreference.getInstance(mContext).getPhotoPath() + "u_" + Utils
                        .getCurrentDateTime() + suffix;
        }
        return null;
    }

    public long getMinSpace() {
        return mMinSpace;
    }

    public synchronized boolean initDVR() {
        if (haveInit) {
            return true;
        }
        boolean result = false;
        if (mFrontCamera != null) {
            result = mFrontCamera.openCamera();
            mCameraLists.add(mFrontCamera);
        }
        if (!result) {
            return false;
        }

        if (mReverseCamera != null) {
            result = mReverseCamera.openCamera();
            mCameraLists.add(mReverseCamera);
            if (!result) {
                return false;
            }
        }

        if (mLeftCamera != null) {
            result = mLeftCamera.openCamera();
            mCameraLists.add(mLeftCamera);
            if (!result) {
                return false;
            }
        }

        if (mRightCamera != null) {
            result = mRightCamera.openCamera();
            mCameraLists.add(mRightCamera);
            if (!result) {
                return false;
            }
        }
        if (mInnerCamera != null) {
            result = mInnerCamera.openCamera();
            mCameraLists.add(mInnerCamera);
            if (!result) {
                return false;
            }
        }

        if (mUnderCamera != null) {
            result = mUnderCamera.openCamera();
            mCameraLists.add(mUnderCamera);
            if (!result) {
                return false;
            }
        }
        initWaterMarkContent();
        initMirror();
//        acquirePowerLock();
        haveInit = true;
        return true;
    }

    public void initWaterMarkContent(){
        for (BaseCamera camera:mCameraLists){
            String waterMark = DVRPreference.getInstance(mContext)
                    .getWaterMarkStr();
            camera.setWaterMarkMultiple(waterMark);
        }
        updateGPSSpeedWaterMark("0KM/H");
    }

    public void updateGPSSpeedWaterMark(String gpsSpeed){
        Logger.d(TAG, "----updateGPSSpeedWaterMark ");
        for (BaseCamera camera:mCameraLists){
            String waterMark = DVRPreference.getInstance(mContext)
                    .getWaterMarkStr();
            waterMark += gpsSpeed;
            camera.setWaterMarkMultiple(waterMark);
        }
    }

    public void initMirror(){
        if(mFrontCamera != null && mFrontCamera.getCameraCount() != 1){
            int count = mFrontCamera.getCameraCount();
            for(int i = 0;i < count;i++){
                int mirror = DVRPreference.getInstance(mContext).isMirror(i)? 1:0;
                mFrontCamera.awCamSetViewOrientation(i,0,mirror);
            }
            return;
        }

        if (mFrontCamera != null) {
            int mirror = DVRPreference.getInstance(mContext).isMirror(0)? 1:0;
            mFrontCamera.awCamSetViewOrientation(0,0,mirror);
        }

        if (mReverseCamera != null) {
            int mirror = DVRPreference.getInstance(mContext).isMirror(1)? 1:0;
            mReverseCamera.awCamSetViewOrientation(0,0,mirror);
        }

        if (mLeftCamera != null) {
            int mirror = DVRPreference.getInstance(mContext).isMirror(2)? 1:0;
            mLeftCamera.awCamSetViewOrientation(0,0,mirror);
        }

        if (mRightCamera != null) {
            int mirror = DVRPreference.getInstance(mContext).isMirror(3)? 1:0;
            mRightCamera.awCamSetViewOrientation(0,0,mirror);
        }

        if (mInnerCamera != null) {
            int mirror = DVRPreference.getInstance(mContext).isMirror(4)? 1:0;
            mInnerCamera.awCamSetViewOrientation(0, 0, mirror);
        }

        if (mUnderCamera != null) {
            int mirror = DVRPreference.getInstance(mContext).isMirror(5)? 1:0;
            mUnderCamera.awCamSetViewOrientation(0, 0, mirror);
        }
    }

    public boolean isHaveInit() {
        return haveInit;
    }

    public void setCameraListener(CameraListener listener) {
        if (mFrontCamera != null) {
            mFrontCamera.setCameraListener(listener);
        }

        if (mReverseCamera != null) {
            mReverseCamera.setCameraListener(listener);
        }

        if (mLeftCamera != null) {
            mLeftCamera.setCameraListener(listener);
        }

        if (mRightCamera != null) {
            mRightCamera.setCameraListener(listener);
        }

        if (mInnerCamera != null) {
            mInnerCamera.setCameraListener(listener);
        }

        if (mUnderCamera != null) {
            mUnderCamera.setCameraListener(listener);
        }
    }

    public void startWaterMark() {
        Logger.d(TAG, "----startWaterMark ");
        if (mFrontCamera != null) {
            mFrontCamera.startWaterMark();
        }

        if (mReverseCamera != null) {
            mReverseCamera.startWaterMark();
        }

        if (mLeftCamera != null) {
            mLeftCamera.startWaterMark();
        }

        if (mRightCamera != null) {
            mRightCamera.startWaterMark();
        }

        if (mInnerCamera != null) {
            mInnerCamera.startWaterMark();
        }

        if (mUnderCamera != null) {
            mUnderCamera.startWaterMark();
        }
    }

    public void stopWaterMark() {
        Logger.d(TAG, "----stopWaterMark ");
        if (mFrontCamera != null) {
            mFrontCamera.stopWaterMark();
        }

        if (mReverseCamera != null) {
            mReverseCamera.stopWaterMark();
        }

        if (mLeftCamera != null) {
            mLeftCamera.stopWaterMark();
        }

        if (mRightCamera != null) {
            mRightCamera.stopWaterMark();
        }

        if (mInnerCamera != null) {
            mInnerCamera.stopWaterMark();
        }

        if (mUnderCamera != null) {
            mUnderCamera.stopWaterMark();
        }
    }


    @SuppressLint("InvalidWakeLockTag")
    private void acquirePowerLock() {
        if (mWakeLock == null) {
            PowerManager powerManager = (PowerManager) mContext.getSystemService(Context
                    .POWER_SERVICE);
            mWakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "DVR");
        }
        mWakeLock.acquire();
    }

    protected void releasePowerLock() {
        if (mWakeLock != null) {
            mWakeLock.release();
        }
        mWakeLock = null;
    }

    public boolean isLock() {
        return isLock;
    }

    public void setLock(boolean lock) {
        isLock = lock;
    }

    public void recordOpendCameraID(int id) {
        Logger.d(TAG, "recordOpendCameraID----"+id);
        if(id < 15) {
            cameraUsedId[id] = 1;
        }
    }

    public void releaseOpendCameraID(int id) {
        Logger.d(TAG, "releaseOpendCameraID----"+id);
        if(id < 15) {
            cameraUsedId[id] = -1;
        }
    }

    public int getOpendCameraID(int id) {
        if(id > 15) {
            return -1;
        }
        return cameraUsedId[id];
    }

    public void setVideoBitRate(int bitrate) {
        mVideoBitRate = bitrate;
    }

    public int getVideoBitRate() {
        return mVideoBitRate;
    }

    public boolean getSubStreamCallBackEnabled() {
        return mSubStreamCallBackEnabled;
    }
}
