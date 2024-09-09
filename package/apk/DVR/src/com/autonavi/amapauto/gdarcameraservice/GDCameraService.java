// IGDCameraService.aidl
package com.autonavi.amapauto.gdarcameraservice;


import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.Camera;
import android.os.IBinder;
import android.os.Looper;
import android.os.MemoryFile;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.Surface;

import com.softwinner.dvr.camera.BaseCamera;
import com.softwinner.dvr.camera.ExtCamera;
import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.media.RecordManager;

import java.io.FileDescriptor;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * 高德AR导航AIDL标准协议接口
 *
 * 摄像头服务接口
 */
public class GDCameraService extends Service{
    private final String TAG = "GDCameraService";
    private ExtCamera mCamera = new ExtCamera();
    private Surface mTargetDisplay = null;
    private int mCameraId = 0;
    private String mCameraClientId;
    private int mImageFormat;
    private int mDataType;
    private int mCameraUseType;
    private int mImageWidth;
    private int mImageHeight;

    private GDSize mGdSize = new GDSize();
    private IGDCameraStateCallBack mCameraStateCallBack;
    private MemoryFile mMemoryFile;
    FileDescriptor mFd;
    ParcelFileDescriptor mPfd;
    private int mMemSize;
    private static final int SHARE_BUFF_OFFSET = 20;
    ScreenStatusReceiver mScreenReceiver = new ScreenStatusReceiver();

    private class ScreenStatusReceiver extends BroadcastReceiver{
        @Override
        public void onReceive(Context context, Intent intent) {
            switch (intent.getAction()){
                case Intent.ACTION_SCREEN_OFF:
                    if (mCameraStateCallBack != null){
                        try {
                            mCameraStateCallBack.onClosed(0,"");
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    break;
                case Intent.ACTION_SCREEN_ON:
                    if (mCameraStateCallBack != null){
                        try {
                            mCameraImpl.openCamera(mCameraClientId);
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    break;
            }
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }



    @Override
    public void onRebind(Intent intent) {
        super.onRebind(intent);
    }

    IGDCameraService mCameraImpl = new IGDCameraService.Stub() {
        @Override
        public boolean registerCameraStateCallback(String clientId, IGDCameraStateCallBack gdCameraStateCallBack) throws RemoteException {
            Log.d(TAG,"registerCameraStateCallback:"+gdCameraStateCallBack);
            mCameraStateCallBack = gdCameraStateCallBack;
            return false;
        }

        @Override
        public boolean unregisterCameraStateCallback(String clientId, IGDCameraStateCallBack gdCameraStateCallBack) throws RemoteException {
            Log.d(TAG,"unregisterCameraStateCallback:"+gdCameraStateCallBack);
            mCameraStateCallBack = null;
            return false;
        }

        @Override
        public boolean isSupportArNavi(String clientId) throws RemoteException {
            Log.i(TAG,"[isSupportArNavi]");
            return true;
        }

        @Override
        public IGDSize getRecommendSize(String clientId) throws RemoteException {
            Log.i(TAG,"[getRecommendSize]");
            return mGdSize;
        }

        @Override
        public boolean isCameraConnected(String clientId) throws RemoteException {
            Log.i(TAG,"[isCameraConnected]");
            return mCamera.isCameraOpen();
        }

        @Override
        public boolean isCameraOpened(String clientId) throws RemoteException {
            Log.i(TAG,"[isCameraOpened]");
            if (RecordManager.getInstance(getApplicationContext()).isRecording() ||
                    DVRApplication.getInstance().getDVR().getFrontCamera() != null){
                return false;
            }
            return mCamera.isCameraOpen();
        }

        @Override
        public void notityCanWrite() throws RemoteException {
            if (mMemoryFile != null){
                try {
                    mMemoryFile.writeBytes(new byte[]{1},0,0,1);
                    byte[] flag  = new byte[1];
                    mMemoryFile.readBytes(flag,0,0,1);
                }catch (Exception e){
                    e.printStackTrace();
                    Log.e(TAG,"error:",e);
                }
            }
        }

        /**
         *
         * @param clientId 客户端名称 "com.autonavi.amapauto"
         * @param imageFormat 图像格式
         * @param dataType 摄像头的数据类型 YUV H264
         * @param cameraUseType 摄像头所适用的类型 0:普通 1:AR导航
         * @param imageWidth
         * @param imageHeight
         * @param surface
         * @return
         * @throws RemoteException
         */
        @Override
        public boolean initCamera(String clientId, int imageFormat, int dataType, int cameraUseType, int imageWidth, int imageHeight, Surface surface) throws RemoteException {
            Log.i(TAG,"[initCamera]");
            mCameraClientId = clientId;
            mImageFormat = imageFormat;
            mDataType = dataType;
            mCameraUseType = cameraUseType;
            mImageWidth = imageWidth;
            mImageHeight = imageHeight;
            mTargetDisplay = surface;
            return true;
        }

        @Override
        public boolean openCamera(String clientId) throws RemoteException {
            try {
                Log.i(TAG,"[openCamera]");
                if (Looper.myLooper() == null){
                    Looper.prepare();
                }
                mCameraId = 0;
                BaseCamera baseCamera = DVRApplication.getInstance().getDVR().getFrontCamera();
                Camera mDvrCamera = baseCamera.getCamera();
                if (mDvrCamera != null) {
                    mCameraId = baseCamera.getStartIndex();
                    mCamera.setCameraId(mCameraId);
                    mCamera.setCamera(mDvrCamera);
                    Log.i(TAG,"GDCameraService use opened "+mCameraId+" camera!");
                } else {
                    mCamera.open(mCameraId,1,mGdSize.getWidth(),mGdSize.getHeight());
                    Log.i(TAG,"GDCameraService open camera"+mCameraId+"!");
                }

                mCameraClientId = clientId;
                mMemSize = mGdSize.getWidth() * mGdSize.getHeight() * 3/2 + SHARE_BUFF_OFFSET;
                mMemoryFile = new MemoryFile(getPackageName(),mMemSize);

                mFd = (FileDescriptor) invoke(mMemoryFile,"getFileDescriptor");
                int fd = (int)invoke(mFd,"getInt$");
                mPfd = ParcelFileDescriptor.fromFd(fd);

                int fps = DVRPreference.getInstance(getApplicationContext()).getFrameRate();
                Camera.Parameters parameters = mCamera.get().getParameters();
                parameters.setPreviewFrameRate(fps);
                mCamera.get().setParameters(parameters);

                mCamera.setMemoryFileFileDescriptor(mPfd,mCameraId,mMemSize,SHARE_BUFF_OFFSET);
                mCamera.get().startPreview();

                //ready write
                mMemoryFile.writeBytes(new byte[]{1},0,0,1);

                mCameraStateCallBack.onOpened(mPfd,(mImageWidth * mImageHeight * 3 / 2),
                        mImageWidth,mImageHeight,getPackageName());
            }catch (Exception e){
                if (mCameraStateCallBack != null) {
                    mCameraStateCallBack.onError(-1, "open Camera Error");
                }
                e.printStackTrace();
                Log.e(TAG,"error while open Camera",e);
            }
            return mCamera.isCameraOpen();
        }

        @Override
        public boolean closeCamera(String clientId) throws RemoteException {
            Log.i(TAG,"[closeCamera]");
            if (mMemoryFile != null){
                mMemoryFile.close();
            }
            Camera mDvrCamera = DVRApplication.getInstance().getDVR().getFrontCamera().getCamera();
            if (mDvrCamera != null){
                mCameraStateCallBack.onDisconnected();
                mCameraStateCallBack.onClosed(0,"");
//                mCamera.get().stopPreview();
                return true;
            }
            if (mCamera != null){
                mCamera.release();
            }
            mCameraStateCallBack.onDisconnected();
            mCameraStateCallBack.onClosed(0,"");
            return true;
        }

        @Override
        public boolean releaseCamera(String clientId) throws RemoteException {
            Log.d(TAG,"-releaseCamera");
            if (mMemoryFile != null){
                mMemoryFile.close();
            }
            if (mCamera != null){
                mCamera.release();
            }
            mCamera = null;
            return false;
        }
    };

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        Log.d(TAG,"[onBind]");
        return mCameraImpl.asBinder();
    }

    @Override
    public void onCreate() {
        Log.d(TAG,"[onCreate]");
        super.onCreate();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        DVRApplication.getInstance().setInvalid(false);
        registerReceiver(mScreenReceiver,filter);
    }

    @Override
    public void onDestroy() {
        Log.d(TAG,"[onDestroy]");
        unregisterReceiver(mScreenReceiver);
        DVRApplication.getInstance().setInvalid(true);
        if (mMemoryFile != null){
            mMemoryFile.close();
        }
        try {
            if (mCameraStateCallBack != null){
                mCameraStateCallBack.onDisconnected();
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        super.onDestroy();
    }


    private Object invoke(Object obj,String methodName,Object... parameters){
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
