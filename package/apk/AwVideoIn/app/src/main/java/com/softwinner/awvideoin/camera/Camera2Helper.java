package com.softwinner.awvideoin.camera;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureFailure;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.TotalCaptureResult;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.ImageReader;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import android.util.Size;
import android.view.Surface;
import android.view.TextureView;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;

import java.util.Arrays;
import java.util.Collections;

/**
 * 相机预览的工具类。
 */
@TargetApi(Build.VERSION_CODES.LOLLIPOP)
public class Camera2Helper {

    private final String TAG = "Camera2Helper";
    private final Activity mActivity;
    private final TextureView mTextureView;
    private final CameraManager mCameraManager;
    private CameraDevice mCameraDevice;
    private CameraCaptureSession mCameraCaptureSession;
    private final Handler mCameraHandler;
    private final HandlerThread mHandlerThread = new HandlerThread("CameraThread");
    private Size mPreviewSize;
    private final String mCameraId;

    private Runnable mOnSurfaceTextureAvailableCallback;
    private CameraListener mCameraListener;
    private int mCameraSensorOrientation;

    private volatile boolean released = false;

    ImageReader imageReader;
    @RequiresPermission(Manifest.permission.CAMERA)
    public Camera2Helper(Activity activity, TextureView textureView, final String cameraId, final Size preferSize,CameraListener cameraListener) {
        mActivity = activity;
        mCameraManager = (CameraManager) mActivity.getSystemService(Context.CAMERA_SERVICE);
        mTextureView = textureView;
        this.mCameraId = cameraId;
        this.mPreviewSize = preferSize;

        this.mCameraListener=cameraListener;
        mHandlerThread.start();
        mCameraHandler = new Handler(mHandlerThread.getLooper());

        //这里必须再次设置，来覆盖掉之前的，否则mTextureView会回调到之前的Camera2Helper。
        mTextureView.setSurfaceTextureListener(new SurfaceTextureListenerImpl());


        if (mTextureView.isAvailable()) {
            try {
                initCameraInfo(mCameraId, preferSize);
            } catch (CameraAccessException e) {
                e.printStackTrace();
            }
        } else {
            mOnSurfaceTextureAvailableCallback = new Runnable() {
                @SuppressLint("MissingPermission")
                @Override
                public void run() {
                    try {
                        initCameraInfo(mCameraId, preferSize);
                    } catch (CameraAccessException e) {
                        e.printStackTrace();
                    }
                }
            };
        }

    }

    private void toast(final String message) {
        if (mActivity.isDestroyed()) {
            return;
        }
        mActivity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(mActivity, message, Toast.LENGTH_SHORT).show();
            }
        });

    }


    public void setCameraListener(CameraListener cameraListener) {
        this.mCameraListener = cameraListener;
    }

    public Size getPreviewSize() {
        return mPreviewSize;
    }

    public String getCameraId() {
        return mCameraId;
    }

    //TODO 理论上需要考虑对象创建，但是还未开始预览的状态
    public boolean isActive() {
        return mCameraDevice != null && mCameraCaptureSession != null;
    }

    public void relayoutViewSize() {
        configureTextureViewTransform();
    }

    class SurfaceTextureListenerImpl implements TextureView.SurfaceTextureListener {
        @Override
        public void onSurfaceTextureAvailable(SurfaceTexture surfaceTexture, int i, int i1) {
            Log.d(TAG, "onSurfaceTextureAvailable");
            if (mOnSurfaceTextureAvailableCallback != null) {
                mOnSurfaceTextureAvailableCallback.run();
                mOnSurfaceTextureAvailableCallback = null;
            }
        }

        @Override
        public void onSurfaceTextureSizeChanged(SurfaceTexture surfaceTexture, int i, int i1) {
            Log.d(TAG, "onSurfaceTextureSizeChanged");
            configureTextureViewTransform();
        }

        @Override
        public boolean onSurfaceTextureDestroyed(SurfaceTexture surfaceTexture) {
            Log.d(TAG, "onSurfaceTextureDestroyed");
            releaseCamera();
            return true;
        }

        @Override
        public void onSurfaceTextureUpdated(SurfaceTexture surfaceTexture) {
        }
    }

    /**
     * 初始化
     */
    @RequiresPermission(Manifest.permission.CAMERA)
    private void initCameraInfo(String mCameraId, Size preferSize) throws CameraAccessException {
        if (released) {
            return;
        }

        final CameraCharacteristics cameraCharacteristics = mCameraManager.getCameraCharacteristics(mCameraId);
        //TODO 获取摄像头方向,通过Camera2 api 获取的可能不准确
        mCameraSensorOrientation = cameraCharacteristics.get(CameraCharacteristics.SENSOR_ORIENTATION);
//        StreamConfigurationMap configurationMap = cameraCharacteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
//        Size[] previewSizes = configurationMap.getOutputSizes(SurfaceTexture.class); //预览尺寸
//        mPreviewSize = getBestSize(previewSizes, preferSize);

        //getOutputSizes获取的并不准确，直接使用推荐值
        mPreviewSize = preferSize;

        if (mCameraListener != null) {
            mCameraListener.onPreview(mPreviewSize);
        }
        configureTextureViewTransform();

        mTextureView.getSurfaceTexture().setDefaultBufferSize(mPreviewSize.getWidth(), mPreviewSize.getHeight());


        StringBuilder sb = new StringBuilder()
                .append("cameraId=").append(mCameraId).append(",")
                .append("preferSize=").append(preferSize).append(",")
                .append("previewSize=").append(mPreviewSize).append("");
        Log.d(TAG, "initCameraInfo: " + sb);

        //根据预览的尺寸大小调整TextureView的大小，保证画面不被拉伸
        openCamera();
    }

    /**
     * 根据提供的屏幕方向 [displayRotation] 和相机方向 [sensorOrientation] 返回是否需要交换宽高
     */
    private boolean exchangeWidthAndHeight(int displayRotation, int sensorOrientation) {
        boolean exchange = false;
        if (displayRotation == Surface.ROTATION_0 | displayRotation == Surface.ROTATION_180) {
            if (sensorOrientation == 90 || sensorOrientation == 270) {
                exchange = true;
            }
        } else if (displayRotation == Surface.ROTATION_90 | displayRotation == Surface.ROTATION_270) {
            if (sensorOrientation == 0 || sensorOrientation == 180) {
                exchange = true;
            }
        }
        Log.d(TAG, "屏幕方向:" + displayRotation);
        Log.d(TAG, "相机方向:" + sensorOrientation);
        return exchange;
    }

    private Size getBestSize(Size[] sizeList, Size prefer) {

        if (sizeList == null || sizeList.length == 0) {
            return prefer;
        }
        for (Size size : sizeList) {
            //查找是否支持设定的值
            if (size.getWidth() == prefer.getWidth() && size.getHeight() == prefer.getHeight()) {
                return prefer;
            }
        }
        //设定的值不支持，我们使用默认的
        return sizeList[0];
    }

    /**
     * 打开相机
     */
    @RequiresPermission(Manifest.permission.CAMERA)
    private void openCamera() throws CameraAccessException {
        if (released) {
            return;
        }
        Log.d(TAG, "openCamera: start mCameraId="+mCameraId);
        mCameraManager.openCamera(mCameraId, new CameraDevice.StateCallback() {
            @Override
            public void onOpened(@NonNull CameraDevice cameraDevice) {
                if (released) {
                    return;
                }
                Log.d(TAG, "onOpened:" + mCameraId);
                mCameraDevice = cameraDevice;
                try {
                    createCaptureSession(cameraDevice);
                } catch (CameraAccessException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onDisconnected(@NonNull CameraDevice cameraDevice) {
                Log.d(TAG, "onDisconnected");
            }

            @Override
            public void onError(@NonNull CameraDevice cameraDevice, int i) {
                Log.e(TAG, "openCamera onError "+cameraDevice+" -> "+i);
                toast("打开相机失败！" + i);
            }
        }, mCameraHandler);
    }

    /**
     * 是否旋转镜头
     */
    private void configureTextureViewTransform() {
        if (null == mTextureView || mPreviewSize == null || mTextureView.getParent() == null) {
            return;
        }
        int rotation = mActivity.getWindowManager().getDefaultDisplay().getRotation();

        boolean exchange = exchangeWidthAndHeight(rotation, mCameraSensorOrientation);
        Log.d(TAG, "configureTextureViewTransform: exchange="+exchange);

        exchange = false;

        //绘制的时候，计算的是旋转后的尺寸
        Size previewSize;
        if (exchange) {
            previewSize = new Size(mPreviewSize.getHeight(), mPreviewSize.getWidth());
        } else {
            previewSize = new Size(mPreviewSize.getWidth(), mPreviewSize.getHeight());
        }
        final ViewGroup parent = (ViewGroup) mTextureView.getParent();

        int viewWidth = parent.getWidth();
        int viewHeight = parent.getHeight();
        Log.d(TAG, String.format("configureTextureViewTransform: viewSize(%dx%d) previewSize=%s rotation=%d", viewWidth, viewHeight, previewSize, rotation));
        float scale = Math.min(
                (float) viewHeight / previewSize.getHeight(),
                (float) viewWidth / previewSize.getWidth());

        final int scaledWidth = Math.round (scale * previewSize.getWidth());
        final int scaledHeight =  Math.round (scale * previewSize.getHeight());
        Log.d(TAG, String.format("configureTextureViewTransform: scale=%.2f scaleSize(%dx%d)", scale, scaledWidth, scaledHeight));


        final ViewGroup.LayoutParams layoutParams = mTextureView.getLayoutParams();
        if (layoutParams != null) {
            if (layoutParams.width == scaledWidth && layoutParams.height == scaledHeight) {
                Log.d(TAG, String.format("configureTextureViewTransform: size not change scaleSize(%dx%d)",scaledWidth, scaledHeight));
                return;
            }
            layoutParams.width = scaledWidth;
            layoutParams.height = scaledHeight;
            mTextureView.setLayoutParams(layoutParams);
        }

    }


    /**
     * 创建预览会话
     */
    private void createCaptureSession(CameraDevice cameraDevice) throws CameraAccessException {

        final CaptureRequest.Builder captureRequestBuilder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
        Surface surface = new Surface(mTextureView.getSurfaceTexture());
        captureRequestBuilder.addTarget(surface);
        Log.d(TAG, "createCaptureSession: start");
        cameraDevice.createCaptureSession(Collections.singletonList(surface), new CameraCaptureSession.StateCallback() {
            @Override
            public void onConfigured(@NonNull CameraCaptureSession cameraCaptureSession) {
                if (released) {
                    return;
                }
                Log.d(TAG, "createCaptureSession!");
                mCameraCaptureSession = cameraCaptureSession;
                try {
                    cameraCaptureSession.setRepeatingRequest(captureRequestBuilder.build(), mCaptureCallBack, mCameraHandler);
                } catch (Exception e) {
                    e.printStackTrace();
                    toast("预览失败！");

                }
            }

            @Override
            public void onConfigureFailed(@NonNull CameraCaptureSession cameraCaptureSession) {
                if (released) {
                    return;
                }
                Log.e(TAG, "createCaptureSession onConfigureFailed: ");
                toast("开启预览会话失败！");
            }

        }, mCameraHandler);
    }

    private final CameraCaptureSession.CaptureCallback mCaptureCallBack = new CameraCaptureSession.CaptureCallback() {
        @Override
        public void onCaptureCompleted(@NonNull CameraCaptureSession session, @NonNull CaptureRequest request, @NonNull TotalCaptureResult result) {
            super.onCaptureCompleted(session, request, result);
        }

        @Override
        public void onCaptureFailed(@NonNull CameraCaptureSession session, @NonNull CaptureRequest request, @NonNull CaptureFailure failure) {
            super.onCaptureFailed(session, request, failure);
            if (released) {
                return;
            }
            Log.d(TAG, "onCaptureFailed");
//            toast("开启预览失败！");
        }
    };

    /**
     * 释放相机占有资源
     */
    public void releaseCamera() {
        released = true;
        if (mCameraCaptureSession != null) {
            mCameraCaptureSession.close();
            mCameraCaptureSession = null;
        }

        if (mCameraDevice != null) {
            mCameraDevice.close();
            mCameraDevice = null;
        }
        mHandlerThread.quitSafely();
    }


    public interface CameraListener {
        void onPreview(Size size);
    }
}
