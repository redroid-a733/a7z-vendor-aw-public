package com.softwinner.camera.cameracontrol;

import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.CaptureResult;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.softwinner.camera.data.CameraData;
import com.softwinner.camera.data.Contants;

public class PreCaptureHelper {
    private static final String TAG = "PreCaptureHelper";


    private final CameraManager cameraManager;
    private final Runnable captureCallback;

    private ProcessingAction processingAction;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private Runnable timeoutCallback;

    private WaitFlashStatus status = WaitFlashStatus.IDLE;

    public PreCaptureHelper(CameraManager cameraManager, Runnable captureCallback) {
        this.cameraManager = cameraManager;
        this.captureCallback = captureCallback;
    }


    private void setProcessingAction(ProcessingAction processingAction) {
        this.processingAction = processingAction;
    }

    public void start() {
        Log.d(TAG, "start: "+status);
        final CaptureRequest.Builder builder = cameraManager.createRequestBuilderForPrecapture();
        if (builder == null) {
            captureCallback.run();
            return;
        }

        setRequest(builder, CaptureRequest.CONTROL_AE_PRECAPTURE_TRIGGER_IDLE);
        cameraManager.captureForPrecapture(builder.build());

        cameraManager.setPreviewForPrecapture();


        setRequest(builder, CaptureRequest.CONTROL_AE_PRECAPTURE_TRIGGER_START);
        cameraManager.captureForPrecapture(builder.build());

        startWaitPrecapture();

    }

    private void startWaitPrecapture() {
        status = WaitFlashStatus.WAIT_PRECAPTURE;
        Log.d(TAG, "startWaitPrecapture: "+status);
        setProcessingAction(new ProcessingAction() {
            @Override
            public void onProcess(CaptureResult result) {
                Integer aeState = result.get(CaptureResult.CONTROL_AE_STATE);
                if (aeState == null || aeState == CaptureResult.CONTROL_AE_STATE_PRECAPTURE) {
                    startWaitConverged();
                }
            }
        });

        setTimeout(new Runnable() {
            @Override
            public void run() {
                startWaitConverged();
            }
        });
    }

    private void setTimeout(final Runnable runnable) {
        if (timeoutCallback != null) {
            handler.removeCallbacks(timeoutCallback);
            timeoutCallback = null;
        }
        timeoutCallback = new Runnable() {
            @Override
            public void run() {
                runnable.run();
            }
        };
        handler.postDelayed(timeoutCallback, 3000);
    }

    private void startWaitConverged() {
        if (status != WaitFlashStatus.WAIT_PRECAPTURE) {
            return;
        }
        status = WaitFlashStatus.WAIT_CONVERGED;
        Log.d(TAG, "startWaitConverged: "+status);

        if (timeoutCallback != null) {
            handler.removeCallbacks(timeoutCallback);
            timeoutCallback = null;
        }
        setProcessingAction(new ProcessingAction() {
            @Override
            public void onProcess(CaptureResult result) {
                Integer aeState = result.get(CaptureResult.CONTROL_AE_STATE);
                if (aeState == null || aeState == CaptureResult.CONTROL_AE_STATE_CONVERGED) {
                    startCapture();
                }
            }
        });

    }

    private void startCapture() {
        if (status != WaitFlashStatus.WAIT_CONVERGED) {
            return;
        }
        status = WaitFlashStatus.READY;
        Log.d(TAG, "startCapture: "+status);
        setProcessingAction(null);

        captureCallback.run();

    }

    public static void setRequest(CaptureRequest.Builder builder, int trigger) {
        builder.set(CaptureRequest.CONTROL_CAPTURE_INTENT, CaptureRequest.CONTROL_CAPTURE_INTENT_STILL_CAPTURE);
        builder.set(CaptureRequest.CONTROL_AF_TRIGGER, CaptureRequest.CONTROL_AF_TRIGGER_IDLE);

        builder.set(CaptureRequest.CONTROL_AE_PRECAPTURE_TRIGGER, trigger);
    }


    public static boolean needPreCapture() {
        if (!CameraData.getInstance().getIsFlashAvailable()) {
            return false;
        }
        final int flashMode = CameraData.getInstance().getCaptureFlashMode();

        return (flashMode == Contants.FlashMode.FLASH_ON || flashMode == Contants.FlashMode.FLASH_AUTO);

    }


    public void resetPreCaptureState() {
        if (status != WaitFlashStatus.READY) {
            return;
        }
        Log.d(TAG, "resetPreCaptureState: "+status);
    }

    public void onProcess(CaptureResult result) {
        final ProcessingAction action = processingAction;
        Log.d(TAG, "onProcess: "+action +"->"+result.get(CaptureResult.CONTROL_AE_STATE));
        if (action != null) {
            action.onProcess(result);
        }

    }

    private interface ProcessingAction {
        void onProcess(CaptureResult result);
    }
    public enum WaitFlashStatus {
        IDLE,
        WAIT_PRECAPTURE,
        WAIT_CONVERGED,
        READY,
    }

}
