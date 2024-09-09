package com.softwinner.awfloatwindowball;

import android.accessibilityservice.AccessibilityService;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.provider.Settings;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

import com.softwinner.awfloatwindowball.controller.FloatWindowCoreController;
import com.softwinner.awfloatwindowball.util.AppBroadcastManager;
import com.softwinner.awfloatwindowball.util.PermissionUtils;
import com.softwinner.awfloatwindowball.util.Utils;

public class FloatWindowCoreService extends AccessibilityService {

    private static final String TAG = Utils.logTag(FloatWindowCoreService.class);

    private FloatWindowCoreController mFloatWindowCoreController;
    private BroadcastReceiver mActionReceiver;
    private ScreenStatusReceiver mScreenStatusReceiver;
    private boolean isBallShow = false;

    public static class Action {
        public static final String ACTION_SHOW_FLOATING_WINDOW_BALL = "com.softwinner.awfloatwindowball.SHOW_FLOATING_WINDOW_BALL";
        public static final String ACTION_HIDE_FLOATING_WINDOW_BALL = "com.softwinner.awfloatwindowball.HIDE_FLOATING_WINDOW_BALL";
    }

    @Override
    public void onCreate() {
        super.onCreate();
        init();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || intent.getAction() == null) {
            return super.onStartCommand(null, flags, startId);
        }
        switch (intent.getAction()) {
            case Action.ACTION_SHOW_FLOATING_WINDOW_BALL:
                if (!isBallShow) {
                    Log.d(TAG, "showWindow");
                    mFloatWindowCoreController.showWindow();
                    isBallShow = true;
                }
                break;
            case Action.ACTION_HIDE_FLOATING_WINDOW_BALL:
                if (isBallShow) {
                    Log.d(TAG, "hideWindow");
                    mFloatWindowCoreController.hideWindow();
                    isBallShow = false;
                }
                break;
        }
        return START_STICKY;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        mFloatWindowCoreController.onConfigurationChanged(newConfig);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override
    public void onInterrupt() { }

    @Override
    public void onDestroy() {
        super.onDestroy();
        release();
    }

    private void init() {
        this.mFloatWindowCoreController = new FloatWindowCoreController(this, this);

        mActionReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent.getAction() == null) return;
                Log.d(TAG, "onReceive action: " + intent.getAction());
                if (!PermissionUtils.checkAccessibilityIsOpen(context)) {
                    Log.d(TAG,"no permission.");
                    return;
                }
                switch (intent.getAction()) {
                    case AppConfig.Action.ACTION_BACK:
                        mFloatWindowCoreController.onBackAction();
                        break;
                    case AppConfig.Action.ACTION_HOME:
                        mFloatWindowCoreController.onHomeAction();
                        break;
                    case AppConfig.Action.ACTION_RECENTS:
                        mFloatWindowCoreController.onRecentsAction();
                        break;
                    case AppConfig.Action.ACTION_LOCK_SCREEN:
                        mFloatWindowCoreController.onLockScreenAction();
                        break;
                    case AppConfig.Action.ACTION_SCREENSHOT:
                        mFloatWindowCoreController.onScreenshotAction();
                        break;
                }
            }
        };
        AppBroadcastManager.registerReceiver(this, mActionReceiver,
                AppConfig.Action.ACTION_BACK, AppConfig.Action.ACTION_HOME,
                AppConfig.Action.ACTION_RECENTS, AppConfig.Action.ACTION_LOCK_SCREEN, AppConfig.Action.ACTION_SCREENSHOT);
        mScreenStatusReceiver = new ScreenStatusReceiver();
        IntentFilter screenFilter = new IntentFilter();
        screenFilter.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(mScreenStatusReceiver, screenFilter);
    }

    private void release() {
        if (mActionReceiver != null) {
            AppBroadcastManager.unregisterReceiver(this.getApplicationContext(), mActionReceiver);
        }
        if (mFloatWindowCoreController != null) {
            mFloatWindowCoreController.removeWindow();
        }
        if (mScreenStatusReceiver != null) {
            unregisterReceiver(mScreenStatusReceiver);
            mScreenStatusReceiver = null;
        }
    }

    private class ScreenStatusReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null) return;
            if (Intent.ACTION_SCREEN_OFF.equals(action)) {
                Log.d(TAG, "screen off isBallShow: " + isBallShow);
                if (isBallShow) {
                    mFloatWindowCoreController.onScreenOff();
                }
            }
        }
    }

}
