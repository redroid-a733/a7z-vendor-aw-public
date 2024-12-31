package com.softwinner.awmutiplechannelcamera;

import android.content.Context;
import android.graphics.ImageFormat;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CameraMetadata;
import android.hardware.camera2.CaptureFailure;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.CaptureResult;
import android.hardware.camera2.TotalCaptureResult;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.Image;
import android.media.ImageReader;
import android.media.MediaRecorder;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.support.annotation.NonNull;
import android.util.Log;
import android.util.Pair;
import android.util.Size;
import android.view.Surface;
import android.view.TextureView;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CameraHelper {


    private Size previewSize;

    private Context context;
    private CameraManager cameraManager;
    private TextureView textureView;
    private ImageReader imageReader;
    private Handler cameraHandler;
    private HandlerThread cameraThread;
    private ExecutorService executorService;

    private boolean cameraOpened = false;
    private int cameraFacing;
    private String cameraId;
    private int cameraSensorOrientation;
    private CameraCharacteristics cameraCharacteristics;
    private CameraDevice cameraDevice;
    private CameraCaptureSession cameraCaptureSession;

    private MediaRecorder mediaRecorder;
    private File videoFile;

    private int openState = DISCONNECTED;
    private OnOpenChangeListener onOpenChangeListener;

    public CameraHelper(Context context, TextureView textureView, int cameraFacing, Size size) {
        this.context = context;
        this.textureView = textureView;
        this.cameraFacing = cameraFacing;
        this.previewSize = new Size(size.getWidth(), size.getHeight());
        this.executorService = Executors.newCachedThreadPool();
    }

    private String logTag() {
        return "AWMCC-CameraHelper-" + cameraFacing + "-" + textureView.getTag();
    }

    public void init() {
        Log.d(logTag(), "init");
        setSurfaceTextureListener();
        startThread();
    }

    private void setSurfaceTextureListener() {
        Log.d(logTag(), "setSurfaceTextureListener");
        textureView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                Log.d(logTag(), "onSurfaceTextureAvailable: " + surface + " width = " + width + " height =" + height);
                initCamera();
            }

            @Override
            public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
                Log.d(logTag(), "onSurfaceTextureSizeChanged: " + surface + " width = " + width + " height =" + height);
            }

            @Override
            public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                Log.d(logTag(), "onSurfaceTextureDestroyed: " + surface);
                return false;
            }

            @Override
            public void onSurfaceTextureUpdated(SurfaceTexture surface) {

            }
        });
    }

    private void startThread() {
        cameraThread = new HandlerThread("camera_thread");
        cameraThread.start();
        cameraHandler = new Handler(cameraThread.getLooper());
    }

    private void closeThread() {
        if (cameraThread != null) {
            cameraThread.quitSafely();
        }
    }

    public void initCamera() {
        try {
            boolean prevCameraOpened = cameraOpened;
            boolean willCameraOpened = true;
            Log.d(logTag(), "cameraOpened curCameraOpened=" + prevCameraOpened + " willCameraOpened=" + willCameraOpened);
            if (prevCameraOpened) {
                Log.d(logTag(), "already initCamera, return");
                return;
            }
            // 找到指定的摄像头
            cameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
            String[] cameraIdList = cameraManager.getCameraIdList();
            Ext.logArray(cameraIdList, "cameraIdList");
            for (int i = 0; i < cameraIdList.length; i++) {
                String cameraId = cameraIdList[i];
                // 获取摄像头特征信息
                CameraCharacteristics cameraCharacteristics = cameraManager.getCameraCharacteristics(cameraId);
                // 获取摄像头方向，如前摄后摄
                int cameraFacing = cameraCharacteristics.get(CameraCharacteristics.LENS_FACING);
                Log.d(logTag(), "find camera: cameraId=" + cameraId + " curCameraFacing=" + cameraFacing + " thisCameraFacing=" + this.cameraFacing);
                // TODO 判断cameraId，当前机器获取到的cameraFacing都是一样的
                int cameraIdInt = Integer.parseInt(cameraId);
                if (cameraIdInt == this.cameraFacing) {
                    this.cameraId = cameraId;
                    this.cameraCharacteristics = cameraCharacteristics;
                    Log.d(logTag(), "cameraFacing: " + cameraFacing + " cameraId:" + cameraId);
                    break;
                }
            }
            if (cameraCharacteristics == null) {
                Log.d(logTag(), "cameraCharacteristics is null");
                return;
            }
            // 获取摄像头硬件支持等级
            int cameraHardwareLevel = cameraCharacteristics.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL);
            // 获取摄像头角度方向
            cameraSensorOrientation = cameraCharacteristics.get(CameraCharacteristics.SENSOR_ORIENTATION);

            Log.d(logTag(), "cameraHardwareLevel: " + cameraHardwareLevel + " cameraSensorOrientation: " + cameraSensorOrientation);
            // 设置预览框大小
            textureView.getSurfaceTexture().setDefaultBufferSize(previewSize.getWidth(), previewSize.getHeight());

            StreamConfigurationMap streamConfigurationMap = (StreamConfigurationMap) this.cameraCharacteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            Size[] arrayOfSize1 = streamConfigurationMap.getOutputSizes(ImageFormat.JPEG);
            Size[] arrayOfSize2 = streamConfigurationMap.getOutputSizes(SurfaceTexture.class);
            Ext.logArray(arrayOfSize1, "getOutputSizes(ImageFormat.JPEG)");
            Ext.logArray(arrayOfSize2, "getOutputSizes(SurfaceTexture.class)");
            // 打开摄像头
            openCamera();
            cameraOpened = willCameraOpened;
            Log.d(logTag(), "openCamera success");
        } catch (Exception e) {
            Log.e(logTag(), "initCamera fail");
            cameraOpened = false;
            e.printStackTrace();
        }
    }


    private void onImageAvailable(final ImageReader reader) {
        Log.d(logTag(), "onImageAvailable");
        // 保存图片到sdcard
        Runnable r = new Runnable() {
            @Override
            public void run() {
                try {
                    Image image = reader.acquireLatestImage();
                    ByteBuffer byteBuffer = image.getPlanes()[0].getBuffer();
                    byte[] arrayOfByte = new byte[byteBuffer.remaining()];
                    byteBuffer.get(arrayOfByte);
                    reader.close();
                    image.close();
                    String photoPath = Environment.getExternalStorageDirectory() + "/DCIM/" + System.currentTimeMillis() + "camera" + ".jpg";
                    Log.d(logTag(), "photoPath: " + photoPath);
                    File file = new File(photoPath);
                    FileOutputStream fos = new FileOutputStream(file);
                    fos.write(arrayOfByte, 0, arrayOfByte.length);
                    fos.close();
                    Ext.toast(context, context.getResources().getString(R.string.toast_photo_save_success));
                } catch (Exception e) {
                    e.printStackTrace();
                    Ext.toast(context, context.getResources().getString(R.string.toast_photo_save_fail));
                }

            }
        };
        executorService.execute(r);
    }

    private void openCamera() throws CameraAccessException {
        cameraManager.openCamera(cameraId, new CameraDevice.StateCallback() {
            @Override
            public void onOpened(@NonNull CameraDevice device) {
                CameraHelper.this.onOpenChanged(OPENED);
                CameraHelper.this.cameraDevice = device;
                Log.d(logTag(), "onOpened: deviceId:" + device.getId());

                // 默认创建一个预览会话
                createCaptureSession(device, null);
            }

            @Override
            public void onDisconnected(@NonNull CameraDevice device) {
                Log.d(logTag(), "onDisconnected: deviceId:" + device.getId());
                CameraHelper.this.onOpenChanged(DISCONNECTED);
            }

            @Override
            public void onError(@NonNull CameraDevice device, int error) {
                Log.d(logTag(), "onError: deviceId:" + device.getId() + " error:" + error);
                CameraHelper.this.onOpenChanged(ERROR);
            }
        }, cameraHandler);

    }

    private void createCaptureSession(CameraDevice device, final Runnable runnable) {
        try {
            imageReader = ImageReader.newInstance(previewSize.getWidth(), previewSize.getHeight(), ImageFormat.JPEG, 1);
            imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                @Override
                public void onImageAvailable(ImageReader reader) {
                    CameraHelper.this.onImageAvailable(reader);
                }
            }, cameraHandler);
            Log.d(logTag(), "createCaptureSession");
            final CaptureRequest.Builder captureRequest = device.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            Surface surface = new Surface(textureView.getSurfaceTexture());
            captureRequest.addTarget(surface);
            captureRequest.set(CaptureRequest.CONTROL_AE_MODE, CameraMetadata.CONTROL_AE_MODE_ON_AUTO_FLASH);
            captureRequest.set(CaptureRequest.CONTROL_AF_MODE, CameraMetadata.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
            List<Surface> surfaces = new ArrayList<>();
            surfaces.add(surface);
            surfaces.add(imageReader.getSurface());
            device.createCaptureSession(surfaces, new CameraCaptureSession.StateCallback() {
                @Override
                public void onConfigured(@NonNull CameraCaptureSession session) {
                    Log.d(logTag(), "onConfigured: session:" + session);
                    CameraHelper.this.cameraCaptureSession = session;
                    try {
                        session.setRepeatingRequest(captureRequest.build(), captureCallback, CameraHelper.this.cameraHandler);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (runnable != null) {
                        runnable.run();
                    }
                }

                @Override
                public void onConfigureFailed(@NonNull CameraCaptureSession session) {
                    Log.d(logTag(), "onConfigureFailed");
                }
            }, cameraHandler);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void closeCameraCaptureSession() {
        try {
            if (cameraCaptureSession != null) {
                Log.d(logTag(), "closeCameraCaptureSession");
                cameraCaptureSession.stopRepeating();
                cameraCaptureSession.close();
                cameraCaptureSession = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setResolution(Pair<Integer, Integer> resolution) {
        int w = resolution.first;
        int h = resolution.second;
        Log.d(logTag(), "setResolution: " + w + "x" + h);
        this.previewSize = new Size(w, h);
        if (cameraDevice == null) {
            Log.d(logTag(), "cameraDevice is null");
            return;
        }
        // 设置预览框大小
        textureView.getSurfaceTexture().setDefaultBufferSize(previewSize.getWidth(), previewSize.getHeight());
        // 重新创建一个预览会话
        createCaptureSession(cameraDevice, null);
    }

    public void takePic() {
        if (cameraDevice == null) {
            Log.d(logTag(), "cameraDevice is null");
            return;
        }
        closeCameraCaptureSession();
        createCaptureSession(cameraDevice, new Runnable() {
            @Override
            public void run() {
                try {
                    Log.d(logTag(), "takePic");
                    CaptureRequest.Builder captureRequest = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
                    captureRequest.addTarget(imageReader.getSurface());
                    captureRequest.set(CaptureRequest.CONTROL_AE_MODE, CameraMetadata.CONTROL_AE_MODE_ON_AUTO_FLASH);
                    captureRequest.set(CaptureRequest.CONTROL_AF_MODE, CameraMetadata.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
                    captureRequest.set(CaptureRequest.JPEG_ORIENTATION, cameraSensorOrientation);
                    cameraCaptureSession.capture(captureRequest.build(), captureCallback, cameraHandler);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void startRecorder() {
        Log.d(logTag(), "startRecorder");
        setupMediaRecorder();
    }

    public void stopRecorder() {
        Log.d(logTag(), "stopRecorder");
        try {
            closeCameraCaptureSession();
            if (mediaRecorder != null) {
                mediaRecorder.stop();
                mediaRecorder.reset();
                mediaRecorder.release();
                mediaRecorder = null;
            }
            Ext.toast(context, context.getResources().getString(R.string.toast_video_save_success));
        } catch (Exception e) {
            e.printStackTrace();
            Ext.toast(context, context.getResources().getString(R.string.toast_video_save_fail));
        }
        // 重新创建一个预览会话
        if (cameraDevice != null) {
            createCaptureSession(cameraDevice, null);
        }
    }

    private void setupMediaRecorder() {
        if (cameraDevice == null) {
            Log.d(logTag(), "cameraDevice is null");
            return;
        }
        Log.d(logTag(), "setupMediaRecorder");
        closeCameraCaptureSession();
        String videoFilePath = Environment.getExternalStorageDirectory() + "/DCIM/" + System.currentTimeMillis() + "camera" + ".mp4";
        Log.d(logTag(), "videoPath:" + videoFilePath);
        videoFile = new File(videoFilePath);
        if (mediaRecorder == null) {
            mediaRecorder = new MediaRecorder();
        }
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        mediaRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
        mediaRecorder.setVideoEncodingBitRate(15728640);
        mediaRecorder.setVideoFrameRate(60);
        // 设置分辨率，这个要设置正确
        mediaRecorder.setVideoSize(previewSize.getWidth(), previewSize.getHeight());
        mediaRecorder.setOrientationHint(0);
        Surface surface1 = new Surface(textureView.getSurfaceTexture());
        mediaRecorder.setPreviewDisplay(surface1);
        mediaRecorder.setOutputFile(videoFile.getAbsolutePath());
        try {
            mediaRecorder.prepare();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Surface surface2 = new Surface(textureView.getSurfaceTexture());
        Surface surface3 = mediaRecorder.getSurface();
        try {
            final CaptureRequest.Builder builder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_RECORD);
            builder.set(CaptureRequest.CONTROL_AF_MODE, CameraMetadata.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
            builder.addTarget(surface2);
            builder.addTarget(surface3);
            List<Surface> surfaces = Arrays.asList(new Surface[]{surface2, surface3});
            CameraCaptureSession.StateCallback stateCallback = new CameraCaptureSession.StateCallback() {
                public void onConfigureFailed(CameraCaptureSession session) {
                    Log.d(logTag(), "onConfigureFailed");
                }

                public void onConfigured(CameraCaptureSession session) {
                    Log.d(logTag(), "onConfigured: session:" + session);
                    CameraHelper.this.cameraCaptureSession = session;
                    builder.set(CaptureRequest.CONTROL_MODE, CameraMetadata.CONTROL_MODE_AUTO);
                    try {
                        session.setRepeatingRequest(builder.build(), null, cameraHandler);
                        // 开始录像
                        CameraHelper.this.mediaRecorder.start();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            };
            cameraDevice.createCaptureSession(surfaces, stateCallback, cameraHandler);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void destroy() {
        Log.d(logTag(), "destroy");
        closeThread();
        closeCameraCaptureSession();
        releaseCamera();
    }


    public void releaseCamera() {
        if (cameraDevice != null) {
            cameraDevice.close();
            this.cameraDevice = null;
        }
        if (imageReader != null) {
            imageReader.close();
            imageReader = null;
        }
    }

    private CameraCaptureSession.CaptureCallback captureCallback = new CameraCaptureSession.CaptureCallback() {
        @Override
        public void onCaptureStarted(@NonNull CameraCaptureSession session, @NonNull CaptureRequest request, long timestamp, long frameNumber) {
            super.onCaptureStarted(session, request, timestamp, frameNumber);
            //Log.d(logTag(), "onCaptureStarted");
        }

        @Override
        public void onCaptureProgressed(@NonNull CameraCaptureSession session, @NonNull CaptureRequest request, @NonNull CaptureResult partialResult) {
            super.onCaptureProgressed(session, request, partialResult);
            Log.d(logTag(), "onCaptureProgressed");
        }

        @Override
        public void onCaptureCompleted(@NonNull CameraCaptureSession session, @NonNull CaptureRequest request, @NonNull TotalCaptureResult result) {
            super.onCaptureCompleted(session, request, result);
            //Log.d(logTag(), "onCaptureCompleted");
        }

        @Override
        public void onCaptureFailed(@NonNull CameraCaptureSession session, @NonNull CaptureRequest request, @NonNull CaptureFailure failure) {
            super.onCaptureFailed(session, request, failure);
            Log.d(logTag(), "onCaptureFailed");
        }
    };

    public static final int DISCONNECTED = 0;
    public static final int OPENED = 1;
    public static final int ERROR = -1;

    public int getOpenState() {
        return openState;
    }

    private void onOpenChanged(int openState) {
        this.openState = openState;
        String desc = "";
        if (openState == OPENED) {
            desc = "OPENED";
        } else if (openState == ERROR) {
            desc = "ERROR";
        } else {
            desc = "DISCONNECTED";
        }
        if (onOpenChangeListener != null) {
            onOpenChangeListener.onOpenChanged(openState, desc);
        }
    }

    public interface OnOpenChangeListener {
        void onOpenChanged(int state, String desc);
    }

    public void setOnOpenChangeListener(OnOpenChangeListener listener) {
        this.onOpenChangeListener = listener;
    }
}
