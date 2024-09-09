package com.softwinner.dvr.camera;

import android.hardware.Camera;
import android.os.MemoryFile;
import android.util.Log;
import android.view.Surface;

import com.softwinner.dvr.util.Logger;

import android.os.ParcelFileDescriptor;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class ExtCamera{
    private static final String TAG = "Camera";
    public static final int DIRETION_F = 0x01;
    public static final int DIRETION_L = 0x02;
    public static final int DIRETION_R = 0x03;
    public static final int DIRETION_B = 0x04;

    Camera mCamera;

    int mCameraId;

    int mCameraCount;

    int mDirection = DIRETION_F;

    public ExtCamera(int DIRETION) {
        this.mDirection = DIRETION;
    }

    public ExtCamera() {
    }

    public Camera get(){
        return mCamera;
    }

    public int getCameraId() {
        return mCameraId;
    }

    public void setCameraId(int mCameraId) {
        this.mCameraId = mCameraId;
    }

    public void setCamera(Camera camera) {
        this.mCamera = camera;
    }

    public int getDir() {
        return mDirection;
    }

    public int getCameraCount() {
        return mCameraCount;
    }

    public void open(int startId, int cameraNum, int width, int height){
        mCamera = (Camera) invoke(Camera.class,"open",int.class,int.class,int.class,int.class,
                startId,cameraNum,width,height);
        mCameraId = startId;
        mCameraCount = cameraNum;
        if (mCamera == null) {
            throw new RuntimeException("camera open faild!");
        }
    }

    public void open(int startId,int cameraNum,int width,int height,int type){
        mCamera = (Camera) invoke(Camera.class,"open",int.class,int.class,int.class,int.class,int.class,
                startId,cameraNum,width,height,type);
        mCameraId = startId;
        mCameraCount = cameraNum;
        if (mCamera == null) {
            throw new RuntimeException("camera open faild!");
        }
    }

    public boolean isCameraOpen(){
        return mCamera != null;
    }

    public void release(){
        if (mCamera != null){
            mCamera.release();
        }
        mCamera = null;
    }

    public void open360(int startId,int cameraNum,int width,int height){
        mCamera = (Camera) invoke(Camera.class,"open360",int.class,int.class,int.class,int.class,
                startId,cameraNum,width,height);
        mCameraId = startId;
        mCameraCount = cameraNum;
        if (mCamera == null) {
            throw new RuntimeException("camera open faild!");
        }
    }

    public void awCamSetViewOrientation(int index, int degrees, int mirror) {
        invoke(mCamera,"awCamSetViewOrientation",int.class,int.class,int.class,
                index,degrees,mirror);
    }

    public void awCamSetViewOrientation(int degrees, int mirror) {
        invoke(mCamera,"awCamSetViewOrientation",int.class,int.class,int.class,
                mCameraId,degrees,mirror);
    }

    public boolean awCamRecInit(String filename, int format, int width, int height, int framerate, int
            bitrate, int audiomode, int audiobitrate) {
        invoke(mCamera,"awCamRecInit",String.class, int.class, int.class,
                int.class, int.class, int.class, int.class, int.class,
                filename, format, width, height, framerate, bitrate,
                audiomode, audiobitrate);
        return true;
    }

    public void awCamRecStart() {
        invoke(mCamera,"awCamRecStart");
    }

    public void awCamRecStop() {
        invoke(mCamera,"awCamRecStop");
    }

    /**
     * 设置水印-反射调用
     *
     * @param camera
     */
    public void setWaterMark(android.hardware.Camera camera, String message) {
        invoke(camera,"awCamSetWaterMarkMultiple",String.class,message);
    }

    public void setWaterMark(String message) {
        invoke(mCamera,"awCamSetWaterMarkMultiple",
                String.class,"0,0,0,0,100,"+message);
    }

    /**
     * 开启水印
     */
    public void startWaterMark() {
        invoke(mCamera,"awCamStartWaterMark");
    }

    /**
     * 停止水印
     */
    public void stopWaterMark() {
        invoke(mCamera,"awCamStopWaterMark");
    }

    /**
     * 设置水印
     *
     * @param waterMark
     */
    public void setWaterMarkMultiple(String waterMark) {
        invoke(mCamera,"awCamSetWaterMarkMultiple", String.class, int.class,
                waterMark,0);
    }

    public final void setAWCameraPreviewPosition(int cameraId,int left,int top,int width,int height,int sync){
        invoke(mCamera,"awCamSetPreviewPosition",
                int.class,int.class,int.class,int.class,int.class,int.class,
                cameraId,left,top,width,height,sync);
    }

    public int setMemoryFileFileDescriptor(ParcelFileDescriptor pfd, int cameraId, int memLen, int offset){
        return (int)invoke(mCamera,"awCamSetShareBuffer",
                ParcelFileDescriptor.class,int.class,int.class,int.class,
                pfd,cameraId,memLen,offset);
    }

    public void setPreviewSurface(Surface surface){
        invoke(mCamera,"setPreviewSurface",Surface.class,surface);
    }

    public void setNextFile(String file) {
        invoke(mCamera,"awCamRecStartNextFile",String.class,file);
    }

    private static Object invoke(Object obj,String methodName,Object... parameters){
        try {
            ArrayList<Class<?>> parameterTypes = new ArrayList<Class<?>>();
            ArrayList<Object> parameterValues = new ArrayList<>();
            for (int i = 0;i < parameters.length;i++){
                if (parameters[i] instanceof Class){
                    parameterTypes.add((Class)parameters[i]);
                }else {
                    parameterValues.add(parameters[i]);
                }
            }
            Class<?>[] copy = new Class<?>[parameterTypes.size()];
            parameterTypes.toArray(copy);

            Class cls = obj instanceof Class? (Class) obj:obj.getClass();
            Method method = cls.getMethod(methodName,copy);
            return method.invoke(obj,parameterValues.toArray());
        } catch (Exception e) {
            Log.e(TAG, "invoke method ["+methodName+"] error:",e);
            e.printStackTrace();
            return null;
        }
    }
}
