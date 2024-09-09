package com.allwinner.aw360.util;

import android.content.Context;
import android.hardware.Camera;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;

import java.io.IOException;
import java.lang.reflect.Method;

public class AwCamera {
    private static final String TAG = "AwCamera";
    private Context mContext;
    private Camera mCamera;

    public AwCamera(Context context) {
        this.mContext = context;
    }

    public int open(int startId, int cameraNum, int width, int height, int is360View) {
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("open", int.class, int.class, int.class, int.class, int.class);
            mCamera = (Camera) method.invoke(null, startId, cameraNum, width, height, is360View);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To open");
            e.printStackTrace();
            return -1;
        }
        return 0;
    }

    public int open360() {
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("open360");
            mCamera = (Camera) method.invoke(null);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To open360");
            e.printStackTrace();
            return -1;
        }
        return 0;
    }

    public int open360(int startId, int cameraNum, int width, int height) {
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("open360", int.class, int.class, int.class, int.class);
            mCamera = (Camera) method.invoke(null, startId, cameraNum, width, height);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To open360");
            e.printStackTrace();
            return -1;
        }
        return 0;
    }

    public void setEGLPreviewSurface(Surface surface) {
        if(mCamera == null) {
            return ;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("setEGLPreviewSurface", Surface.class);
            method.invoke(mCamera, surface);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To setEGLPreviewSurface");
            e.printStackTrace();
        }
    }

    public void setPreviewDisplay(SurfaceHolder holder) {
        if(mCamera == null) {
            return ;
        }
        try {
            mCamera.setPreviewDisplay(holder);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void startEGLPreview() {
        if(mCamera == null) {
            return ;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("startEGLPreview");
            method.invoke(mCamera);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To startEGLPreview");
            e.printStackTrace();
        }
    }

    public void stopEGLPreview() {
        if(mCamera == null) {
            return ;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("stopEGLPreview");
            method.invoke(mCamera);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To stopEGLPreview");
            e.printStackTrace();
        }
    }

    public void startPreview() {
        if(mCamera == null) {
            return ;
        }
        mCamera.startPreview();
    }

    public void stopPreview() {
        if(mCamera == null) {
            return ;
        }
        mCamera.stopPreview();
    }

    public void startRender() {
        if(mCamera == null) {
            return ;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("startRender");
            method.invoke(mCamera);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To startRender");
            e.printStackTrace();
        }
    }

    public void stopRender() {
        if(mCamera == null) {
            return ;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("stopRender");
            method.invoke(mCamera);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To stopRender");
            e.printStackTrace();
        }
    }

    public void bv360SetVal(int type, int value) {
        if(mCamera == null) {
            return ;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("bv360SetVal", int.class, int.class);
            method.invoke(mCamera, type, value);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To bv360SetVal");
            e.printStackTrace();
        }
    }

    public void bvSetRoundViewImageMode(int mode) {
        if(mCamera == null) {
            return ;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("bvSetRoundViewImageMode", int.class);
            method.invoke(mCamera, mode);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To bvSetRoundViewImageMode");
            e.printStackTrace();
        }
    }

    public void startWaterMark() {
        if(mCamera == null) {
            return ;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("startWaterMark");
            method.invoke(mCamera);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To startWaterMark");
            e.printStackTrace();
        }
    }

    public void setTouchData(int type,int[] moveDis,int scaleDis) {
        if(mCamera == null) {
            return ;
        }
        try {
            Class<Camera> cls = Camera.class;
            Method method = cls.getMethod("setTouchData", int.class, int[].class, int.class);
            method.invoke(mCamera,type,moveDis,scaleDis);
        } catch (Exception e) {
            Log.e(TAG, "-----Error To setTouchData");
            e.printStackTrace();
        }
    }

    public void release() {
        if(mCamera == null) {
            return ;
        }
        mCamera.release();
        mCamera = null;
    }

    public Camera getCamera() {
        return mCamera;
    }

    public static String getProp(Context context, String key, String def) throws IllegalArgumentException {
        String ret = def;

        try {
            ClassLoader cl = context.getClassLoader();
            @SuppressWarnings("rawtypes")
            Class SystemProperties = cl.loadClass("android.os.SystemProperties");

            //参数类型
            @SuppressWarnings("rawtypes")
            Class[] paramTypes= new Class[2];
            paramTypes[0]= String.class;
            paramTypes[1]= String.class;

            Method get = SystemProperties.getMethod("get", paramTypes);

            //参数
            Object[] params= new Object[2];
            params[0]= new String(key);
            params[1]= new String(def);

            ret= (String) get.invoke(SystemProperties, params);

        }catch( IllegalArgumentException iAE ){
            throw iAE;
        }catch( Exception e ){
            ret = def;
        }
        return ret;
    }

}
