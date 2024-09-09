package com.softwinner.dvr.camera;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.hardware.Camera;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.MemoryFile;
import android.os.Message;
import android.os.SystemClock;
import android.support.annotation.RequiresApi;
import android.util.Log;
import android.view.SurfaceHolder;

import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.util.Logger;
import com.softwinner.dvr.util.ShareBufQueue;
import com.softwinner.dvr.util.StorageUtils;
import com.softwinner.dvr.util.Utils;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileDescriptor;
import android.os.ParcelFileDescriptor;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.List;

import io.reactivex.Flowable;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;

/**
 * Created by aw on 20-10-24.
 */

public abstract class BaseCamera {
    private static final String TAG = "BaseCamera";
    int mIndex;
    int mCameraCount = 1;
    private boolean isPreviewing = false;
    private boolean isRecording = false;

    Camera mCamera;
    CameraListener mListener;
    private int mRecWidth = 1280;
    private int mRecHeight = 720;
    protected int mRecSubWidth = 720;
    protected int mRecSubHeight = 480;

    private int mAudioSampleRate = 16 * 1000;
    private int mAudioMode = 0;
    private int mAudioSource = MediaRecorder.AudioSource.MIC;
    private int mAudioChannel = 1;

    private static final int ShareBufferCanRead = 0;
    private static final int ShareBufferCanWrite = 1;
    private int mH264ShareBufferOffset = 20;
    private final boolean DEBUG_SHARE_BUFQUEUE_SAVE_FILE = false;
    private ShareBufQueue mMainH264StreamBufQueue;
    private ShareBufQueue mSubH264StreamBufQueue;


    private MemoryFile mYuvMemoryFile;
    private FileDescriptor mYuvMemoryFileDescriptor = null;
    private int mYuvShareBufferOffset = 20;
    private int mYuvShareBufferMemLen = 0;

    private BufferedOutputStream outputMainStreamVideo;
    private BufferedOutputStream outputStreamVideo;
    private BufferedOutputStream outputStreamAudio;

    private byte[] mYuvShareBuffer;
    private byte[] mYuvShareOffset;
    private boolean isMainH264Looper = false;
    private boolean isH264Looper = false;
    private boolean isYuvLooper = false;


    private ShareBufferHandler mShareBufferHandler;
    private static final int MSG_READ_BUFFER_H264 = 0;
    private static final int MSG_CLOSE_BUFFER_H264 = 1;
    private static final int MSG_READ_BUFFER_YUV = 2;
    private static final int MSG_CLOSE_BUFFER_YUV = 3;
    private static final int MSG_READ_BUFFER_MainH264 = 4;
    private static final int MSG_CLOSE_BUFFER_MainH264 = 5;

    private boolean enableWriteMainStream = false;
    private boolean enableWriteSubStream = false;
    private boolean enablePreviewCallback = false;

    protected int mCameraWidth = 1280;
    protected int mCameraHeight = 720;
    protected int mPreviewFps = 25;
    private final boolean ENABLE_DELETE_EMPTY_FILE = true;
    private String mCurrentRecordPath;
    // public final float MIN_SCALE = 0.25;
    // public final float MAX_SCALE = 8;

    public BaseCamera(int index,int type) {
        mIndex = index;
        if (type == DVRPreference.DVR_PREVIEW_720P_25FPS) {
            mCameraWidth = 1280;
            mCameraHeight = 720;
            mPreviewFps = 25;
        } else if (type == DVRPreference.DVR_PREVIEW_720P_30FPS) {
            mCameraWidth = 1280;
            mCameraHeight = 720;
            mPreviewFps = 30;
        } else if (type == DVRPreference.DVR_PREVIEW_1080P_25FPS) {
            mCameraWidth = 1920;
            mCameraHeight = 1080;
            mPreviewFps = 25;
        } else if (type == DVRPreference.DVR_PREVIEW_1080P_30FPS) {
            mCameraWidth = 1920;
            mCameraHeight = 1080;
            mPreviewFps = 30;
        } else if (type == DVRPreference.DVR_PREVIEW_1440x576_PAL) {
            mCameraWidth = 1440;
            mCameraHeight = 576;
            mPreviewFps = 25;
        } else if (type == DVRPreference.DVR_PREVIEW_1440x480_NTSC) {
            mCameraWidth = 1440;
            mCameraHeight = 480;
            mPreviewFps = 25;
        }else if (type == DVRPreference.DVR_PREVIEW_TD104_PAL) {
            mCameraWidth = 720;
            mCameraHeight = 576;
            mPreviewFps = 25;
        } else if (type == DVRPreference.DVR_PREVIEW_TD104_NTSC) {
            mCameraWidth = 720;
            mCameraHeight = 480;
            mPreviewFps = 25;
        } else if (type == DVRPreference.DVR_PREVIEW_UVC_640x480P_25FPS) {
            mCameraWidth = 640;
            mCameraHeight = 480;
            mPreviewFps = 25;
        }  else if (type == DVRPreference.DVR_PREVIEW_UVC_640x480P_30FPS) {
            mCameraWidth = 640;
            mCameraHeight = 480;
            mPreviewFps = 30;
        } else {
            mCameraWidth = 1280;
            mCameraHeight = 720;
            mPreviewFps = 25;
        }

    }

    public BaseCamera() {
    }

    public abstract boolean openCamera();

    public abstract int getVideoBitRate();

    public abstract int getSubVideoBitRate();

    abstract boolean checkDevice(int index);

    public abstract List<Camera.Size> getSupportVideoSize();

    abstract void setPreviewSize();

    abstract void setPictureParams(String path);

    public abstract int getTakePictureYuvSize();

    public int getFrameRate(){
        return mPreviewFps;
    }

    public int getSubFrameRate(){
        return mPreviewFps;
    }

    public abstract boolean initCameraRec(String filename, int format, int width, int height, int
            frameRate, int bitrate, int audioMode, int audioBitrate);

    public abstract boolean initCameraRec(String filename, int format,
                                       FileDescriptor fileDescriptor, int memLen, int offset,
                                       int width0, int height0, int framerate0, int bitrate0,
                                       int width1, int height1, int framerate1, int bitrate1,
                                       int audiomode, int audioSource, int audiobitrate,int audioChannel,
                                       int timelapse);

    public abstract boolean initCameraRec(int format, FileDescriptor fileDescriptor0, FileDescriptor fileDescriptor,
                                          int memLen0, int offset0, int memLen, int offset,
                                          int width0, int height0, int framerate0, int bitrate0,
                                          int width1, int height1, int framerate1, int bitrate1,
                                          int audiomode, int audioSource, int audiobitrate,int audioChannel,
                                          int timelapse);

    public abstract boolean initCameraRec(int format,
                                          int width, int height, int framerate, int bitrate,
                                          int width1, int height1, int framerate1, int bitrate1,
                                          int audiomode, int audioSource, int audiobitrate,int audioChannel,
                                          int timelapse);

    public int getRecWidth() {
        return mRecWidth;
    }

    public void setRecWidth(int width) {
        mRecWidth = width;
    }

    public int getRecHeight() {
        return mRecHeight;
    }

    public void setRecHeight(int height) {
        mRecHeight = height;
    }

    public int getRecSubWidth() {
        mRecSubWidth = mCameraWidth / 4;
        return mRecSubWidth;
    }

    public int getRecSubHeight() {
        mRecSubHeight = mCameraHeight / 4;
        return mRecSubHeight;
    }

    public int getAudioSampleRate() {
        return mAudioSampleRate;
    }

    public int getAudioChannel() {
        return mAudioChannel;
    }

    public int getAudioSource() {
        return mAudioSource;
    }

    public int getCameraId(){return mIndex;}



    public FileDescriptor getMainH264FileDescriptor(Context con) {
        if (mMainH264StreamBufQueue == null){
            mMainH264StreamBufQueue = new ShareBufQueue("mainstream-"+mIndex);
        }
        return mMainH264StreamBufQueue.getFileDescriptor();
    }

    public FileDescriptor getH264FileDescriptor(Context con) {
        if (mSubH264StreamBufQueue == null){
            mSubH264StreamBufQueue = new ShareBufQueue("substream-"+mIndex);
        }
        return mSubH264StreamBufQueue.getFileDescriptor();
    }

    Thread mReadMainThread = null;
    Thread mReadSubThread = null;
    public static boolean mReadMainThreadStop = false;
    public static boolean mReadSubThreadStop = false;


    public void startReadMainShareBuf()
    {
        if(mReadMainThread == null){
            mReadMainThreadStop = false;
            mReadMainThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    ShareBufQueue queue = mMainH264StreamBufQueue;
                    int frameCount = 0;
                    if(!DEBUG_SHARE_BUFQUEUE_SAVE_FILE){
                        while(!mReadMainThreadStop){
                            ShareBufQueue.Message message = queue.pop();
                            if(message.dataSize <= 0){
                               Log.e(TAG,"exit startReadMainShareBuf message.dataSize <= 0");
                               return;
                            }
                            frameCount++;
                            if(frameCount ==  100){
                                Log.d(TAG,"update main Stream!");
                                frameCount = 0;
                            }
                        }
                        return;
                    }
                    File main_file = new File("/sdcard/camera/camera_"+getCameraId()+"_main_steam.h264");
                    try {
                        if (main_file.exists()){
                            main_file.delete();
                        }
                        main_file.getParentFile().mkdirs();
                        main_file.createNewFile();
                    }catch (Exception e){
                        e.printStackTrace();
                        Log.e(TAG,"error:",e);
                    }

                    File audio_file = null;
                    try {
                        audio_file = new File("/sdcard/camera/camera_"+getCameraId()+"_main_audio.aac");
                        if (audio_file.exists()){
                            audio_file.delete();
                        }
                        audio_file.getParentFile().mkdirs();
                        audio_file.createNewFile();
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                    boolean writespspps = false;
                    while(!mReadMainThreadStop){
                        ShareBufQueue.Message message = queue.pop();
                        if(message.dataSize <= 0){
                           return;
                        }
                        if (!writespspps)
                        {
                            writespspps = true;
                            byte[] main_spspps = awCamSubRecGetSpspps(0);

                            try {
                                FileOutputStream fileOutputStream = new FileOutputStream(main_file);
                                fileOutputStream.write(main_spspps);
                                fileOutputStream.close();
                            }catch (Exception e){
                                e.printStackTrace();
                            }
                        }
                        FileOutputStream fileOutputStream = null;
                        File avaliableFile = null;
                        switch (message.type){
                            case ShareBufQueue.MSG_TYPE_MAIN_H264_STEAM:
                                avaliableFile = main_file;
                                break;
                            case ShareBufQueue.MSG_TYPE_AUDIO_STEAM:
                                avaliableFile = audio_file;
                                if (avaliableFile == null){
                                    continue;
                                }
                                break;
                            default:
                                continue;
                        }

                        try {
                            fileOutputStream = new FileOutputStream(avaliableFile,true);
                            fileOutputStream.write(message.data);
                            fileOutputStream.flush();
                            fileOutputStream.close();
                        }catch (Exception e){
                            Log.e(TAG,"main error:",e);
                            e.printStackTrace();
                        }
                    }
                }
            });
            mReadMainThread.start();
        }
    }

    public void startReadSubShareBuf()
    {
        if(mReadSubThread == null){
            mReadSubThreadStop = false;
            mReadSubThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    ShareBufQueue queue = mSubH264StreamBufQueue;
                    int frameCount = 0;
                    if(!DEBUG_SHARE_BUFQUEUE_SAVE_FILE){
                        while(!mReadSubThreadStop){
                            ShareBufQueue.Message message = queue.pop();
                           if(message.dataSize <= 0){
                            Log.e(TAG,"exit startReadSubShareBuf message.dataSize <= 0");
                              return;
                            }
                            frameCount++;
                            if(frameCount ==  100){
                                Log.d(TAG,"update sub Stream!");
                                frameCount = 0;
                            }
                        }
                        return;
                    }
                    String name = "/sdcard/camera/camera_"+getCameraId()+"_sub_steam.h264";
                    File sub_file = new File(name);
                    try {
                        if (sub_file.exists()){
                            sub_file.delete();
                        }
                        sub_file.getParentFile().mkdirs();
                        sub_file.createNewFile();
                        Log.e(TAG,"create newFile:"+name);
                    }catch (Exception e){
                        e.printStackTrace();
                        Log.e(TAG,"error:",e);
                    }

                    File audio_file = null;
                    try {
                        audio_file = new File("/sdcard/camera/camera_"+getCameraId()+"_main_audio.aac");
                        if (audio_file.exists()){
                            audio_file.delete();
                        }
                        audio_file.getParentFile().mkdirs();
                        audio_file.createNewFile();
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                    boolean writespspps = false;

                    while(!mReadSubThreadStop){
                        ShareBufQueue.Message message = queue.pop();
                        if(message.dataSize <= 0){
                           return;
                        }
                        if (!writespspps)
                        {
                            writespspps = true;
                            byte[] sub_spspps = awCamSubRecGetSpspps(1);

                            try {
                                FileOutputStream fileOutputStream = new FileOutputStream(sub_file);
                                fileOutputStream.write(sub_spspps);
                                fileOutputStream.close();
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                        }
                        FileOutputStream fileOutputStream = null;

                        switch (message.type){
                            case ShareBufQueue.MSG_TYPE_SUB_H264_STEAM:
                                try {
                                    fileOutputStream = new FileOutputStream(sub_file,true);
                                    fileOutputStream.write(message.data);
                                    fileOutputStream.flush();
                                    fileOutputStream.close();
                                }catch (Exception e){
                                    Log.e(TAG,"main error:",e);
                                    e.printStackTrace();
                                }
                                break;
                            case ShareBufQueue.MSG_TYPE_AUDIO_STEAM:
                                if (audio_file == null){
                                    continue;
                                }
                                try {
                                    fileOutputStream = new FileOutputStream(audio_file,true);
                                    fileOutputStream.write(message.data);
                                    fileOutputStream.flush();
                                    fileOutputStream.close();
                                }catch (Exception e){
                                    Log.e(TAG,"main error:",e);
                                    e.printStackTrace();
                                }
                                break;
                        }


                    }
                }
            });
            mReadSubThread.start();
        }
    }



    public int getH264ShareBufferMemLen() {
        return mSubH264StreamBufQueue.getMemSize();
    }

    public int getH264ShareBufferOffset() {
        return 0;
    }

    public FileDescriptor getYuvFileDescriptor(Context con,int width,int height) {
        if (mYuvMemoryFileDescriptor != null) {
            return mYuvMemoryFileDescriptor;
        }
        mYuvShareBufferMemLen = width * height * 3 / 2;
        if (mYuvMemoryFile == null && mYuvShareBufferMemLen > 0) {
            Logger.d(TAG, "new mYuvMemoryFile()");
            try {
                mYuvMemoryFile = new MemoryFile(con.getPackageName(), mYuvShareBufferMemLen+mYuvShareBufferOffset);
                Method getFileDescriptorMethod = mYuvMemoryFile.getClass().getDeclaredMethod("getFileDescriptor");
                if (getFileDescriptorMethod != null) {
                    mYuvMemoryFileDescriptor = (FileDescriptor) getFileDescriptorMethod.invoke(mYuvMemoryFile);
                } else {
                    Logger.e(TAG, "err:getFileDescriptorMethod is null");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return mYuvMemoryFileDescriptor;
    }

    public int getYuvShareBufferMemLen() {
        return mYuvShareBufferMemLen;
    }

    public int getYuvShareBufferOffset() {
        return mYuvShareBufferOffset;
    }

    public void setAW360CameraPreviewPosition(int dx, int dy) {

    }

    public void fullScreenPreviewPosition(int cameraIndex) {

    }


    public void startPreview(SurfaceHolder surfaceHolder) throws IOException {
        if (mCamera == null) {
            if (mListener != null) {
                mListener.onStartPreviewFailed();
            }
            return;
        }

        if (isPreviewing) {
            stopPreview();
        }
        setPreviewSize();
        mCamera.setPreviewDisplay(surfaceHolder);
        if (enablePreviewCallback) {
            Logger.i(TAG, "------- To setPreviewCallback");
            mCamera.setPreviewCallback(new Camera.PreviewCallback() {
                @Override
                public void onPreviewFrame(byte[] data, Camera camera) {
                    //Logger.i(TAG, "------- To setPreviewCallback onPreviewFrame size:"+data.length);
                    //StorageUtils.savePicture("/sdcard/preview.yuv", data);
                }
            });
        }
        if (!isRecording) {
            mCamera.startPreview();
        } else {
            startRender();
        }
        isPreviewing = true;
    }

    public void startPreview(SurfaceTexture surfaceTexture) throws IOException {
        if (mCamera == null) {
            if (mListener != null) {
                mListener.onStartPreviewFailed();
            }
            return;
        }
        if (isPreviewing) {
            return;
        }
        mCamera.setPreviewTexture(surfaceTexture);
        setPreviewSize();

        if (isRecording) {
            mCamera.startPreview();
        } else {
            startRender();
        }
        isPreviewing = true;
    }

    public void stopPreview() {
        if (mCamera == null) {
            return;
        }

        if (isPreviewing) {
            if (isRecording) {
                Logger.i(TAG, "----- To stopPreview");
                stopRender();
            } else {
                stopWaterMark();
                mCamera.stopPreview();
            }
            isPreviewing = false;
        }
    }

    public Camera getCamera() {
        return mCamera;
    }

    public boolean startRecord() {
        if (mCamera == null) {
            Logger.d(TAG,"--startRecord camera null--");
            return false;
        }
        if (isRecording) {
            Logger.d(TAG,"--startRecord already start--");
            return false;
        }

        try {
            Class<Camera> cls = Camera.class;
            Method startRecord = cls.getMethod("awCamRecStart");
            startRecord.invoke(mCamera);
            Logger.d(TAG,"--awCamRecStart successed--");
            isRecording = true;
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRecStart");
            e.printStackTrace();
            return false;
        }
        return true;
    }

    public void stopRecord() {
        if (mCamera == null) {
            return;
        }
        Logger.d(TAG,"--stopRecord--isRecording:"+isRecording);
        if (!isRecording) {
            return;
        }
        isRecording = false;
        try {
            Class<Camera> cls = Camera.class;
            Method stopRecord = cls.getMethod("awCamRecStop");
            stopRecord.invoke(mCamera);
            Logger.d(TAG,"awCamRecStop successed");
            awCamRecRelease();
            if(ENABLE_DELETE_EMPTY_FILE && mCurrentRecordPath != null && !"".equals(mCurrentRecordPath)){
                File mCurrentRecordFile = new File(mCurrentRecordPath);
                if(mCurrentRecordFile.exists()){
                    FileInputStream fis = new FileInputStream(mCurrentRecordFile);
                    long size = fis.available();
                    fis.close();
                    if(size < 1024){
                        Logger.d(TAG,"stopRecord check record file mCurrentRecordPath:"+mCurrentRecordPath+" size small 1024 delete!");
                        mCurrentRecordFile.delete();
                    }
                }
            }

        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRecStop",e);
            isRecording = true;
        }
    }

    public void forceStopRecord() {
        if (mCamera == null) {
            return;
        }
        Logger.d(TAG,"--forceStopRecord--isRecording:"+isRecording);

        try {
            Class<Camera> cls = Camera.class;
            Method stopRecord = cls.getMethod("awCamRecStop");
            stopRecord.invoke(mCamera);
            Logger.d(TAG,"forceStopRecord awCamRecStop successed");
            awCamRecRelease();
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRecStop",e);
        }
    }

    public void startSubRecord(int videoCh,int audioEn) {
        if (mCamera == null) {
            return;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method startRecord = cls.getMethod("awCamSubRecStart",int.class,int.class);
            startRecord.invoke(mCamera,videoCh,audioEn);
            isRecording = true;
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamSubRecStart");
            e.printStackTrace();
        }
    }

    public void stopSubRecord(int videoCh) {
        if (mCamera == null) {
            return;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method stopRecord = cls.getMethod("awCamSubRecStop",int.class);
            stopRecord.invoke(mCamera,videoCh);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamSubRecStop");
        }
    }

    public void setNextFile(String file) {
        if (mCamera == null) {
            return;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method stopRecord = cls.getMethod("awCamRecStartNextFile", String.class);
            stopRecord.invoke(mCamera, file);
            mCurrentRecordPath = file;
            Logger.d(TAG, "-----awCamRecStartNextFile  mCurrentRecordPath"+mCurrentRecordPath);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRecStartNextFile");
        }
    }

    public void setPictureFile(String file) {
        if (mCamera == null) {
            return;
        }
        try {
            File imgFile = new File(file);
            File dir = imgFile.getParentFile();
            if (!dir.exists()) {
                Logger.i(TAG, "setPicturePath:"  +file+ " no exists and create.");
                dir.mkdirs();
            }
            Class<Camera> cls = Camera.class;
            Method stopRecord = cls.getMethod("awCamSetPicturePath", String.class);
            stopRecord.invoke(mCamera, file);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamSetPicturePath",e);
        }
    }

    protected static Camera open(int startId, int cameraNum, int width, int height) {
        try {
            Class<Camera> cls = Camera.class;
            Method open = cls.getMethod("open", int.class, int.class, int.class, int.class);
            return (Camera) open.invoke(null, startId, cameraNum, width, height);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To open");
            e.printStackTrace();
        }
        return null;
    }

    protected static Camera open(int startId, int cameraNum, int width, int height, int is360View) {
        try {
            Class<Camera> cls = Camera.class;
            Method open = cls.getMethod("open", int.class, int.class, int.class, int.class, int.class);
            return (Camera) open.invoke(null, startId, cameraNum, width, height, is360View);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To open");
            e.printStackTrace();
        }
        return null;
    }

    public void release() {
        Logger.i(TAG, "------release");
        if (isRecording) {
            stopRecord();
        }
        if (isPreviewing) {
            stopPreview();
        }
        if (mListener != null) {
            mListener = null;
        }
        if (mCamera != null) {
            mCamera.release();
            mCamera = null;
        }
    }

    public void awCamSetViewOrientation(int index, int degrees, int mirror) {
        if (mCamera != null) {
            try {
                Class<Camera> cls = Camera.class;
                Method method = cls.getMethod("awCamSetViewOrientation", int.class, int.class, int.class);
                method.invoke(mCamera, index, degrees, mirror);
            } catch (Exception e) {
                Logger.e(TAG, "-----Error To awCamSetViewOrientation");
            }
        }
    }

    public void setAWCameraPreviewPosition(int index, int left, int top, int width, int height, int sync) {
        if (mCamera != null) {
            try {
                Class<Camera> cls = Camera.class;
                Method method = cls.getMethod("awCamSetPreviewPosition", int.class, int.class, int.class, int.class, int.class, int.class);
                method.invoke(mCamera, index, left, top, width, height, sync);
            } catch (Exception e) {
                Logger.e(TAG, "-----Error To awCamSetPreviewPosition");
                e.printStackTrace();
            }
        }
    }

    boolean awCamRecInit(String filename, int format, int width, int height, int framerate, int
            bitrate, int audiomode, int audiobitrate) {
        if (mCamera == null) {
            return false;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method initRecord = cls.getMethod("awCamRecInit", String.class, int.class, int.class,
                    int.class, int.class, int.class, int.class, int.class);
            initRecord.invoke(mCamera, filename, format, width, height, framerate, bitrate,
                    audiomode, audiobitrate);
            mCurrentRecordPath = filename;
            return true;
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRecInit");
            Logger.e(TAG, "-----Error:",e);
            e.printStackTrace();
            return false;
        }
    }

    boolean awCamRecInit(String filename, int format, FileDescriptor fileDescriptor, int memLen, int offset,
                         int width0, int height0, int framerate0, int bitrate0,
                         int width1, int height1, int framerate1, int bitrate1,
                         int audiomode, int audioSource, int audiobitrate,int audioChannel,
                         int timelapse) {
        if (mCamera == null) {
            return false;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("awCamRecInit", String.class, int.class,
                    ParcelFileDescriptor.class, int.class, int.class,
                    int.class, int.class, int.class, int.class,
                    int.class, int.class, int.class, int.class,
                    int.class, int.class, int.class, int.class, int.class);
            method.invoke(mCamera, filename, format, fromFileDescriptor(fileDescriptor), memLen, offset,
                    width0, height0, framerate0, bitrate0,
                    width1, height1, framerate1, bitrate1,
                    audiomode, audioSource, audiobitrate, audioChannel, timelapse);
            mCurrentRecordPath = filename;
            return true;
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRecInit2");
            Logger.e(TAG, "-----Error:",e);
            e.printStackTrace();
            return false;
        }
    }

    boolean awCamRecInit(int format, FileDescriptor fileDescriptor0, FileDescriptor fileDescriptor,
                         int memLen0, int offset0, int memLen, int offset,
                         int width0, int height0, int framerate0, int bitrate0,
                         int width1, int height1, int framerate1, int bitrate1,
                         int audiomode, int audioSource, int audiobitrate,int audioChannel,
                         int timelapse) {
        if (mCamera == null) {
            return false;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("awCamRecInit", int.class,
                    ParcelFileDescriptor.class,  ParcelFileDescriptor.class, int.class, int.class, int.class, int.class,
                    int.class, int.class, int.class, int.class,
                    int.class, int.class, int.class, int.class,
                    int.class, int.class, int.class, int.class, int.class);
            method.invoke(mCamera, format, fromFileDescriptor(fileDescriptor0), fromFileDescriptor(fileDescriptor), memLen0, offset0, memLen, offset,
                    width0, height0, framerate0, bitrate0,
                    width1, height1, framerate1, bitrate1,
                    audiomode, audioSource, audiobitrate, audioChannel, timelapse);
            return true;
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRecInit3");
            Logger.e(TAG, "-----Error:",e);
            e.printStackTrace();
            return false;
        }
    }

    boolean awCamRecInit(int format,
                         int width, int height, int framerate, int bitrate,
                         int width1, int height1, int framerate1, int bitrate1,
                         int audiomode, int audioSource, int audiobitrate,int audioChannel,int timelapse) {
        if (mCamera == null) {
            return false;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method initRecord = cls.getMethod("awCamRecInit",int.class,
                    int.class, int.class, int.class, int.class,
                    int.class, int.class, int.class, int.class,
                    int.class, int.class, int.class, int.class,int.class);
            initRecord.invoke(mCamera,format,
                    width, height, framerate, bitrate,
                    width1, height1, framerate1, bitrate1,
                    audiomode,audioSource,audiobitrate,audioChannel,timelapse);
            return true;
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRecInit");
            Logger.e(TAG, "-----Error:",e);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 指定Audio多通道的通道index
     */
    public boolean awCamRecSetAudioChannelIndex(int index) {
        Logger.d(TAG, "awCamRecSetAudioChannelIndex index：" + index);
        if (mCamera == null) {
            return false;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("awCamRecSetAudioChannelIndex", int.class);
            method.invoke(mCamera, index);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRecSetAudioChannelIndex");
            e.printStackTrace();
        }
        return true;
    }

    public void setMemoryFileFileDescriptor(FileDescriptor fileDescriptor, int cameraId, int memLen, int offset,
                         int width, int height, int fps) {
        if (mCamera == null) {
            return ;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("awCamSetShareBuffer", FileDescriptor.class,
                    int.class, int.class,int.class, int.class, int.class, int.class);
            method.invoke(mCamera, fileDescriptor, cameraId, memLen, offset,
                    width, height, fps);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamSetShareBuffer");
            e.printStackTrace();
        }
        return ;
    }

    void startRender() {
        if (mCamera == null) {
            return;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method startRender = cls.getMethod("awCamRenderStart");
            startRender.invoke(mCamera);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRenderStart");
            e.printStackTrace();
        }
    }

    void stopRender() {
        Logger.i(TAG, "----- To awCamRenderStop");
        if (mCamera == null) {
            return;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method stopRender = cls.getMethod("awCamRenderStop");
            stopRender.invoke(mCamera);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRenderStop");
            e.printStackTrace();
        }
    }

    private void awCamRecRelease() {
        if (mCamera == null) {
            return;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method awCamRecRelease = cls.getMethod("awCamRecRelease");
            awCamRecRelease.invoke(mCamera);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamRecRelease");
            e.printStackTrace();
        }
    }

    /**
     * 预览最大
     */
    public boolean previewMax(int index) {
        Logger.d(TAG, "previewMax index：" + index);
        if (mCamera == null) {
            return false;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method previewMax = cls.getMethod("awCamSetPreviewMax", int.class);
            previewMax.invoke(mCamera, index);
        } catch (Exception e) {
            Logger.e(TAG, "-----Error To awCamSetPreviewMax");
            e.printStackTrace();
        }
        return true;
    }

    /**
     * 拍照
     */
    public void takePictureAsync(final String path) {
        Logger.d(TAG, "----takePictureAsync");

        final Camera.ShutterCallback sc = new Camera.ShutterCallback() {
            @Override
            public void onShutter() {
                Logger.d(TAG, "----ShutterCallback");
                if (mListener != null) {
                    Logger.d(TAG, "----ShutterCallback");
                    mListener.onTakePictureSuccess();
                }
            }
        };

       final Camera.PictureCallback raw = new Camera.PictureCallback() {
            @Override
            public void onPictureTaken(byte[] bytes, Camera camera) {
                // Logger.d(TAG, "----raw.len = " + bytes.length);
                //StorageUtils.savePicture("/sdcard/photo.yuv", bytes);
            }
        };

        final Camera.PictureCallback jpeg = new Camera.PictureCallback() {
            @Override
            public void onPictureTaken(byte[] data, Camera camera) {
                // Logger.d(TAG, "----jpeg.len = " + data.length);
                //StorageUtils.savePicture("/sdcard/photo.jpg", data);
            }
        };

        Flowable.just("takePictureAsync").observeOn(Schedulers.io()).subscribe(new Consumer<String>() {
            @Override
            public void accept(String s) throws Exception {

                if (mCamera != null) {
                    setPictureFile(path);
                    setPictureParams(path);

                    try {
                        // mCamera.takePicture(null, raw, jpeg);
                        mCamera.takePicture(sc, raw, jpeg);
                    } catch (Exception e) {
                        Log.e(TAG, "-----Error To takePictureAsync-------");
                        e.printStackTrace();
                        if (mListener != null) {
                            mListener.onTakePictureFailed();
                        }
                    }
                }
            }
        });
    }

    public void addRawImageCallbackBuffer(int size) {
        Logger.d(TAG,"takePicture addRawImageCallbackBuffer size:"+size);
        byte[] mRawBuffer = new byte[size];
        Class<Camera> cls = Camera.class;
        try {
            Method method = cls.getMethod("addRawImageCallbackBuffer", byte[].class);
            method.invoke(mCamera, mRawBuffer);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To addRawImageCallbackBuffer-------");
            e.printStackTrace();
        }
    }

    /**
     *
     * @param waterMark
     */
    public void setWaterMarkMultiple(String waterMark) {
        Class<Camera> cls = Camera.class;
        try {
            Method method = cls.getMethod("awCamSetWaterMarkMultiple", String.class);
            waterMark = waterMark.toUpperCase();
            method.invoke(mCamera, "0,0,0,10,100," + waterMark);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To awCamSetWaterMarkMultiple-------");
            e.printStackTrace();
        }
    }

    /**
     *
     * @param waterMark
     * @param dispMode  (VIDEO_AND_PREVIEW = 0;VIDEO_ONLY = 1;)
     */
    public void setWaterMarkMultiple(String waterMark, int dispMode) {
        Class<Camera> cls = Camera.class;
        try {
            Method method = cls.getMethod("awCamSetWaterMarkMultiple", String.class, int.class);
            method.invoke(mCamera, "0,0,0,10,100," + waterMark, dispMode);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To awCamSetWaterMarkMultiple-------");
            e.printStackTrace();
        }
    }

    /**
     * 开启水印
     */
    public void startWaterMark() {
        Class<Camera> cls = Camera.class;
        try {
            Method method = cls.getMethod("awCamStartWaterMark");
            method.invoke(mCamera);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To startWaterMark-------");
            e.printStackTrace();
        }
    }

    /**
     */
    public void stopWaterMark() {
        Class<Camera> cls = Camera.class;
        try {
            Method method = cls.getMethod("awCamStopWaterMark");
            method.invoke(mCamera);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To startWaterMark-------");
            e.printStackTrace();
        }
    }

    public byte[] awCamSubRecGetSpspps(int ch) {
        int[] s = null;
        Class<Camera> cls = Camera.class;
        try {
            Method method = cls.getMethod("awCamSubRecGetSpspps",int.class);
            s = (int[]) method.invoke(mCamera,ch);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To awCamSubRecGetSpspps-------");
            e.printStackTrace();
        }
        return Utils.intToByte(s);
    }

    public void setCameraListener(CameraListener listener) {
        mListener = listener;
    }

    public int getCameraCount() {
        return mCameraCount;
    }

    public int getStartIndex() {
        return mIndex;
    }

    public void setMainVideoFile(String filePath) {
        if(!enableWriteMainStream)
            return;
        Logger.d(TAG, "setMainVideoFile:" + filePath);
        File file = new File(filePath);
        if (file.exists()) {
            file.delete();
        }
        try {
            outputMainStreamVideo = new BufferedOutputStream(new FileOutputStream(file));

            byte[] spspps = awCamSubRecGetSpspps(0);
            Logger.d(TAG, "awCamSubRecGetSpspps write spspps.len:" + spspps.length);
            try {
                outputMainStreamVideo.write(spspps, 0, spspps.length);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void setSubVideoFile(String filePath) {
        if(!enableWriteSubStream)
            return;
        Logger.d(TAG, "setSubVideoFile:" + filePath);
        File file = new File(filePath);
        if (file.exists()) {
            file.delete();
        }
        try {
            outputStreamVideo = new BufferedOutputStream(new FileOutputStream(file));

            byte[] spspps = awCamSubRecGetSpspps(1);
            Logger.d(TAG, "awCamSubRecGetSpspps write spspps.len:" + spspps.length);
            try {
                outputStreamVideo.write(spspps, 0, spspps.length);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void setSubAudioFile(String filePath) {
        if(!enableWriteSubStream)
            return;
        Log.d(TAG, "setSubAudioFile:" + filePath);
        File file = new File(filePath);
        if (file.exists()) {
            file.delete();
        }
        try {
            outputStreamAudio = new BufferedOutputStream(new FileOutputStream(file));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }
    public void setEnableWriteMainStream(boolean enable) {
        Logger.d(TAG,"-setEnableWriteMainStream :"+enable);
        enableWriteMainStream = enable;
    }

    public boolean getEnableWriteMainStream() {
        Logger.d(TAG,"-getEnableWriteMainStream :"+enableWriteMainStream);
        return enableWriteMainStream;
    }

    public void setEnableWriteSubStream(boolean enable) {
        Logger.d(TAG,"-setEnableWriteSubStream :"+enable);
        enableWriteSubStream = enable;
    }

    public boolean getEnableWriteSubStream() {
        Logger.d(TAG,"-getEnableWriteSubStream :"+enableWriteSubStream);
        return enableWriteSubStream;
    }

    public void startMainH264ReadShareBuffer(Context con, int audioMode) {
//        Logger.i(TAG, "startMainH264ReadShareBuffer audioMode:" + audioMode + ",isMainH264Looper:" + isMainH264Looper);
//        if (isMainH264Looper)
//            return;
//
//        isMainH264Looper = true;
//        if (mShareBufferHandler != null) {
//            mShareBufferHandler.sendEmptyMessage(MSG_READ_BUFFER_MainH264);
//        }
    }

    public void startH264ReadShareBuffer(Context con, int audioMode) {
//        Logger.i(TAG, "startH264ReadShareBuffer audioMode:" + audioMode + ",isH264Looper:" + isH264Looper);
//        if (isH264Looper)
//            return;
//        mAudioMode = audioMode;
//        isH264Looper = true;
//        if (mShareBufferHandler != null) {
//            mShareBufferHandler.sendEmptyMessage(MSG_READ_BUFFER_H264);
//        }
    }

    public void stopMainH264ReadShareBuffer() {
        Logger.d(TAG, "-stopMainH264ReadShareBuffer ");

        if(mReadMainThread != null){
            mReadMainThreadStop = true;
            mMainH264StreamBufQueue.close();
            mMainH264StreamBufQueue = null;
            mReadMainThread.interrupt();
            mReadMainThread = null;
        }

        if (isMainH264Looper) {
            isMainH264Looper = false;
            if (mShareBufferHandler != null)
                mShareBufferHandler.sendEmptyMessageDelayed(MSG_CLOSE_BUFFER_H264, 50);// ms
            return;
        }

        try {
            if(outputMainStreamVideo != null) {
                outputMainStreamVideo.flush();
                outputMainStreamVideo.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void stopH264ReadShareBuffer() {
        Log.e(TAG,"startReadSubShareBuf cameraId:"+getCameraId() + ""+mReadSubThread);
        if(mReadSubThread != null){
            mReadSubThreadStop = true;
            mSubH264StreamBufQueue.close();
            mSubH264StreamBufQueue = null;
            mReadSubThread.interrupt();
            mReadSubThread = null;
        }
        if (isH264Looper) {
            isH264Looper = false;
            if (mShareBufferHandler != null)
                mShareBufferHandler.sendEmptyMessageDelayed(MSG_CLOSE_BUFFER_H264, 50);// ms
            return;
        }

        try {
            if(outputStreamVideo != null) {
                outputStreamVideo.flush();
                outputStreamVideo.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (mAudioMode == 1) {
            try {
                if(outputStreamAudio != null) {
                    outputStreamAudio.flush();
                    outputStreamAudio.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void initYuvShareBuffer(Context con) {
        if (mShareBufferHandler == null) {
            HandlerThread sHandlerThread = new HandlerThread(con.getPackageName());
            sHandlerThread.start();
            mShareBufferHandler = new ShareBufferHandler(sHandlerThread.getLooper());
        }
        mYuvShareBuffer = new byte[mYuvShareBufferMemLen];
        mYuvShareOffset = new byte[mYuvShareBufferOffset];

        for(int i = 0; i < mYuvShareBuffer.length; i++)
            mYuvShareBuffer[i] = 0;
        mYuvShareBuffer[0] = ShareBufferCanWrite;

        try {
            mYuvMemoryFile.writeBytes(mYuvShareBuffer, 0, 0, mYuvShareBuffer.length);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void startYuvReadShareBuffer(Context con) {
        Logger.i(TAG, "startYuvReadShareBuffer isYuvLooper:" + isYuvLooper);
        if (isYuvLooper)
            return;
        isYuvLooper = true;
        initYuvShareBuffer(con);

        if (mShareBufferHandler != null) {
            mShareBufferHandler.sendEmptyMessage(MSG_READ_BUFFER_YUV);
        }
    }

    public void stopYuvReadShareBuffer() {
        Logger.d(TAG, "-stopYuvReadShareBuffer ");
        if (isYuvLooper) {
            isYuvLooper = false;
            if (mShareBufferHandler != null)
                mShareBufferHandler.sendEmptyMessageDelayed(MSG_CLOSE_BUFFER_YUV, 50);// ms
            return;
        }
        if (mYuvMemoryFile != null) {
            Logger.d(TAG, "-mYuvMemoryFile close ");
            mYuvMemoryFile.close();
            mYuvMemoryFile = null;
            mYuvMemoryFileDescriptor = null;
        }
        mYuvShareBuffer = null;
        mYuvShareOffset = null;
    }

    private ParcelFileDescriptor fromFileDescriptor(FileDescriptor fdobj){

            try{
                Class cls = FileDescriptor.class;
                Method getInt = cls.getMethod("getInt$");
                Log.e(TAG, "==fromFileDescriptor"+fdobj);
                int fd = (int)getInt.invoke(fdobj);
                ParcelFileDescriptor pfd = ParcelFileDescriptor.fromFd(fd);
                return pfd;
            }catch(Exception e){
                e.printStackTrace();
                Log.e(TAG, "fromFileDescriptor error:",e);
            }
            return null;
    }


    private void readYuvShareBufferMsg() {
        try {
            if (mYuvMemoryFile != null) {
                mYuvMemoryFile.readBytes(mYuvShareOffset, 0, 0, mH264ShareBufferOffset);
                //Log.d(TAG, "---------------readYuvShareBufferMsg isCanRead:" + mYuvShareOffset[0]);

                if (mYuvShareOffset[0] == ShareBufferCanRead) {
                    mYuvMemoryFile.readBytes(mYuvShareBuffer, mH264ShareBufferOffset, 0, mYuvShareBuffer.length);
                    mYuvShareOffset[0] = ShareBufferCanWrite;
                    mYuvMemoryFile.writeBytes(mYuvShareOffset, 0, 0, 1);
                    //Log.d(TAG, getStartIndex()+"---------------readYuvShareBufferMsg  end +isCanRead:" + mYuvShareOffset[0]);
                }
                if (isYuvLooper) {
                    mShareBufferHandler.sendEmptyMessageDelayed(MSG_READ_BUFFER_YUV, 20);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public class ShareBufferHandler extends Handler {

        public ShareBufferHandler(Looper looper) {
            super(looper);
        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_CLOSE_BUFFER_H264:
                    stopH264ReadShareBuffer();
                    break;
                case MSG_READ_BUFFER_YUV:
                    if (isYuvLooper) {
                        readYuvShareBufferMsg();
                    }
                    break;
                case MSG_CLOSE_BUFFER_YUV:
                    stopYuvReadShareBuffer();
                    break;
                case MSG_CLOSE_BUFFER_MainH264:
                    stopMainH264ReadShareBuffer();
                    break;
                default:
                    break;
            }
        }
    }
}
