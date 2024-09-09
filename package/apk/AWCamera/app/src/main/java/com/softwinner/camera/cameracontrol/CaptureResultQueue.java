package com.softwinner.camera.cameracontrol;

import android.hardware.camera2.CaptureResult;

import java.util.LinkedList;

public class CaptureResultQueue {
    private final LinkedList<CaptureResult> captureResults = new LinkedList<>();
    private final LinkedList<ResultListener> listeners = new LinkedList<>();

    public synchronized void produceResult(CaptureResult result) {
        captureResults.addLast(result);

        consumeOne();
    }

    public synchronized void consumeResult(ResultListener listener) {
        listeners.addLast(listener);

        consumeOne();
    }


    private void consumeOne() {
        if (listeners.isEmpty()) {
            return;
        }
        if (captureResults.isEmpty()) {
            return;
        }
        final ResultListener resultListener = listeners.removeFirst();
        final CaptureResult captureResult = captureResults.removeFirst();
        resultListener.onResultAvailable(captureResult);
    }

    public interface ResultListener {
        void onResultAvailable(CaptureResult result);
    }
}
