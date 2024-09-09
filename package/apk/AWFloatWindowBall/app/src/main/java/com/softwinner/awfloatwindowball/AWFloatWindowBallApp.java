package com.softwinner.awfloatwindowball;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;

import com.softwinner.awfloatwindowball.util.Utils;

public class AWFloatWindowBallApp extends Application {

    private static final String TAG = Utils.logTag(AWFloatWindowBallApp.class);
    private static AWFloatWindowBallApp mInstance;
    private static int mOrientation;
    private PrivateContentObserver mPrivateContentObserver;

    @Override
    public void onCreate() {
        super.onCreate();
        mInstance = this;
        mOrientation = getResources().getConfiguration().orientation;
        mPrivateContentObserver = new PrivateContentObserver();
        getContentResolver().registerContentObserver(Settings.Global.getUriFor(Settings.Global.FLOATWINDOW_BALL_ENABLED),
                false, mPrivateContentObserver);
    }

    private class PrivateContentObserver extends ContentObserver {

        public PrivateContentObserver() {
            super(new Handler());
        }

        @Override
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            boolean floatBallEnabled = Settings.Global.getInt(getContentResolver(),
                    Settings.Global.FLOATWINDOW_BALL_ENABLED, 0) == 1;
            Log.d(TAG,"floatBallEnabled: " + floatBallEnabled);
            FloatWindowStarter.setEnableFloatWindow(mInstance, floatBallEnabled);
        }
    }

    /**
     * @return the main context of the Application
     */
    public static Context getAppContext() {
        return mInstance.getApplicationContext();
    }

    /**
     * @return the main resources from the Application
     */
    public static Resources getAppResources() {
        if(mInstance == null) return null;
        return mInstance.getResources();
    }

    public static boolean isPortrait() {
        return mOrientation == Configuration.ORIENTATION_PORTRAIT;
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        mOrientation = newConfig.orientation;
    }

}
