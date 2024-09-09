package com.softwinner.camera;

import android.util.Log;

import java.lang.ref.WeakReference;

public class CameraActivityMonitor {
    private static final String TAG = "CameraActivityMonitor";

    private static final CameraActivityMonitor instance = new CameraActivityMonitor();

    public static CameraActivityMonitor getInstance() {
        return instance;
    }

    private WeakReference<CameraActivity> currentActivityRef;

    public void add(CameraActivity activity) {
        Log.d(TAG, "add: "+activity);
        if (currentActivityRef != null) {
            CameraActivity current = currentActivityRef.get();
            if (current != null && current != activity) {
                Log.d(TAG, "finish camera activity: " + current);
                current.finish();
            }
        }
        currentActivityRef = new WeakReference<>(activity);
    }


}
