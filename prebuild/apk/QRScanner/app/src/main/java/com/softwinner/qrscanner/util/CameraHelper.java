package com.softwinner.qrscanner.util;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.ImageFormat;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.CaptureResult;
import android.hardware.camera2.TotalCaptureResult;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.Image;
import android.media.ImageReader;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;

import androidx.annotation.NonNull;

import java.util.Arrays;

public class CameraHelper {
    public static final String TAG = "CameraHelper";
    private CameraCaptureSession mPreviewSession;
    private int mCameraFacing = CameraCharacteristics.LENS_FACING_BACK;
    private CameraDevice mCameraDevice;
    private Handler mBackgroundHandler;
    private CaptureRequest.Builder mPreviewRequestBuilder;
    private boolean mCurrentFlashStatus = false;
    public boolean reopen = false;
    private CameraManager mCameraManager = null;

    private ImageReader imageReader;
    public boolean mCameraStatus = true;
    private boolean mCameraClose = true;
    private Callback mCallback = null;

    private Activity mActivity;
    private TextureView mTextureView;

    public void setCamera(int num) {
        Log.w(TAG, "num " + num);
        mCameraFacing = num == 0
                ? CameraCharacteristics.LENS_FACING_FRONT : CameraCharacteristics.LENS_FACING_BACK;
    }
    public CameraHelper(Activity activity, TextureView textureView, int type) {
        mCameraFacing = type;
        initEnv(activity, textureView);
    }

    public CameraHelper(Activity activity, TextureView textureView) {
        initEnv(activity, textureView);
    }

    private void initEnv(Activity activity, TextureView textureView) {
        mCameraManager = (CameraManager) activity.getSystemService(Context.CAMERA_SERVICE);
        this.mTextureView = textureView;
        this.mActivity = activity;
        this.mTextureView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                Log.w(TAG, "onSurfaceTextureAvailable");
                if (mTextureView.isAvailable() && mCameraClose) {
                    openCamera();
                    mCameraClose = false;
                }
            }

            @Override
            public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
                Log.w(TAG, "onSurfaceTextureSizeChanged");
            }

            @Override
            public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                Log.w(TAG, "onSurfaceTextureDestroyed");
                return false;
            }

            @Override
            public void onSurfaceTextureUpdated(SurfaceTexture surface) {
                if (mTextureView.isAvailable() && mCameraClose) {
                    openCamera();
                    mCameraClose = false;
                }
            }
        });
        HandlerThread mBackgroundThread = new HandlerThread("camera");
        mBackgroundThread.start();
        mBackgroundHandler = new Handler(mBackgroundThread.getLooper());
    }

    public void reopenCamera() {
        Log.w(TAG, "isAvailable: " + mTextureView.isAvailable());
        Log.w(TAG, "mCameraClose: " + mCameraClose);
        if (mTextureView != null && mTextureView.isAvailable() && mCameraClose) {
            mCameraClose = false;
            openCamera();
        }
    }

    public boolean turnLightOnOrOff() {
        if (mCameraManager == null) return mCurrentFlashStatus;
        boolean needOpened = !mCurrentFlashStatus;
        boolean hasSuccessOpened = false;
        try {
            String[] ids = mCameraManager.getCameraIdList();
            for (String id : ids) {
                CameraCharacteristics cameraCharacteristics = mCameraManager.getCameraCharacteristics(id);
                Boolean flashAvailable = cameraCharacteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                Integer lensFacing = cameraCharacteristics.get(CameraCharacteristics.LENS_FACING);
                if (flashAvailable != null && flashAvailable
                        && lensFacing != null && lensFacing == CameraCharacteristics.LENS_FACING_BACK) {
                    setFlashOpen(needOpened);
                    hasSuccessOpened = true;
                }
            }
        } catch (CameraAccessException e) {
            e.printStackTrace();
        }
        if (hasSuccessOpened) mCurrentFlashStatus = needOpened;
        return mCurrentFlashStatus;
    }

    private void setFlashOpen(boolean open) {
        Log.w(TAG, "open: " + open);
        if (mPreviewRequestBuilder == null || mPreviewSession == null) return;
        mPreviewRequestBuilder.set(CaptureRequest.FLASH_MODE, open
                ? CaptureRequest.FLASH_MODE_TORCH
                : CaptureRequest.FLASH_MODE_OFF);
        try {
            mPreviewSession.setRepeatingRequest(mPreviewRequestBuilder.build(), null, mBackgroundHandler);
        } catch (CameraAccessException e) {
            e.printStackTrace();
        }
    }

    private CameraDevice.StateCallback mStateCallback = new CameraDevice.StateCallback() {
        @Override
        public void onOpened(@NonNull CameraDevice camera) {
            Log.i(TAG, " onOpened");
            mCameraDevice = camera;
            createCameraPreviewSession();
        }

        @Override
        public void onDisconnected(CameraDevice camera) {
            Log.i(TAG, " onDisconnected");
            camera.close();
            mCameraDevice = null;
            mCameraStatus = false;
        }

        @Override
        public void onError(CameraDevice camera, int error) {
            Log.w(TAG, " onError: " + error);
            camera.close();
            mCameraDevice = null;
            mCameraStatus = false;
            reopen = true;
        }
    };

    private CameraCaptureSession.CaptureCallback mCaptureCallback = new CameraCaptureSession.CaptureCallback() {
        @Override
        public void onCaptureCompleted(@NonNull CameraCaptureSession session, @NonNull CaptureRequest request, @NonNull TotalCaptureResult result) {
            if (!mCameraStatus || mCameraClose) closePreviewSession();
        }

        @Override
        public void onCaptureProgressed(@NonNull CameraCaptureSession session, @NonNull CaptureRequest request, @NonNull CaptureResult partialResult) {
        }
    };

    @SuppressLint("MissingPermission")
    private void openCamera() {
        Log.i(TAG, "openCamera");
        int rotation = mActivity.getWindowManager().getDefaultDisplay().getRotation();
        Log.i(TAG, "rotation: " + rotation);
        //获取相机对象
        CameraManager cameraManager = (CameraManager) mActivity.getSystemService(Context.CAMERA_SERVICE);
        String cameraId = "0";
        try {
            for (String id : cameraManager.getCameraIdList()) {
                CameraCharacteristics cameraCharacteristics = cameraManager.getCameraCharacteristics(id);
                Integer facing = cameraCharacteristics.get(CameraCharacteristics.LENS_FACING);
                StreamConfigurationMap map = cameraCharacteristics
                        .get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
                Integer mSensorOrientation = cameraCharacteristics.get(CameraCharacteristics.SENSOR_ORIENTATION);
                Log.i(TAG, "orientation" + mSensorOrientation);
                if (map == null) {
                    throw new RuntimeException("Cannot get available preview/video sizes");
                }
                if (facing != null && mCameraFacing == facing) {
                    cameraId = id;
                    imageReader = ImageReader.newInstance(mTextureView.getWidth(), mTextureView.getHeight(), ImageFormat.YUV_420_888, 1);
                    imageReader.setOnImageAvailableListener(mOnImageAvailableListener, mBackgroundHandler);
                    break;
                }
            }
            // matrix translate
            int width = mTextureView.getWidth();
            int height = mTextureView.getHeight();
            Matrix matrix = new Matrix();
            RectF textureRectF = new RectF(0, 0, width, height);
            RectF previewRectF = new RectF(0, 0, mTextureView.getHeight(), mTextureView.getWidth());
            float centerX = textureRectF.centerX();
            float centerY = textureRectF.centerY();
            if (rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270) {
                previewRectF.offset(centerX - previewRectF.centerX(), centerY - previewRectF.centerY());
                matrix.setRectToRect(textureRectF, previewRectF, Matrix.ScaleToFit.FILL);
                float scale = Math.max((float) width / width, (float) height / width);
                matrix.postScale(scale, scale, centerX, centerY);
                matrix.postRotate(90 * (rotation - 2), centerX, centerY);
            }
            mTextureView.setTransform(matrix);
        } catch (CameraAccessException e) {
            e.printStackTrace();
        }

        try {
            cameraManager.openCamera(cameraId, mStateCallback, mBackgroundHandler);
        } catch (CameraAccessException e) {
            e.printStackTrace();
        }
    }

    private void createCameraPreviewSession() {
        try {
            SurfaceTexture surfaceTexture = mTextureView.getSurfaceTexture();
            surfaceTexture.setDefaultBufferSize(mTextureView.getWidth(), mTextureView.getHeight());
            Log.d(TAG, "createCameraPreviewSession: "
                    + "width: " + mTextureView.getWidth() + " height: " + mTextureView.getHeight() );
            Surface mSurface = new Surface(surfaceTexture);
            mPreviewRequestBuilder = mCameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            mPreviewRequestBuilder.addTarget(mSurface);
            mPreviewRequestBuilder.addTarget(imageReader.getSurface());
            mCameraDevice.createCaptureSession(Arrays.asList(mSurface, imageReader.getSurface()), new CameraCaptureSession.StateCallback() {
                @Override
                public void onConfigured(@NonNull CameraCaptureSession session) {
                    mPreviewSession = session;
                    repeatPreview();
                }
                @Override
                public void onConfigureFailed(@NonNull CameraCaptureSession session) {
                    mCameraStatus = false;
                }
            }, null);


        } catch (Exception e) {
            e.printStackTrace();
        }

    }
    private void repeatPreview() {
        try {
            if (null == mCameraDevice)
                return;
            //预览时，需要设置自动聚焦模式
            mPreviewRequestBuilder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
            CaptureRequest previewRequest = mPreviewRequestBuilder.build();
            mPreviewSession.setRepeatingRequest(previewRequest, null, mBackgroundHandler);
        } catch (CameraAccessException e) {
            e.printStackTrace();
        }
    }

    public boolean closePreviewSession() {
        if (mPreviewSession != null) {
            try {
                mPreviewSession.stopRepeating();
                mPreviewSession.abortCaptures();
            } catch (CameraAccessException e) {
                e.printStackTrace();
            }
            mPreviewSession.close();
            mPreviewSession = null;
        }
        if (mCameraDevice != null) {
            mCameraDevice.close();
            mCameraDevice = null;
        }
        if (imageReader != null) {
            imageReader.close();
            imageReader = null;
        }
        mCameraClose = true;
        return mPreviewSession == null && mCameraDevice == null;
    }

    private ImageReader.OnImageAvailableListener mOnImageAvailableListener = new ImageReader.OnImageAvailableListener() {
        @Override
        public void onImageAvailable(ImageReader reader) {
            final Image image = reader.acquireLatestImage();
            if (image == null) return;
            if (mCallback != null) mCallback.handleImage(image);
            image.close();
        }
    };

    public void setCallback(Callback callback) {
        mCallback = callback;
    }

    public interface Callback {
        public void handleImage(Image image);
    }
}
