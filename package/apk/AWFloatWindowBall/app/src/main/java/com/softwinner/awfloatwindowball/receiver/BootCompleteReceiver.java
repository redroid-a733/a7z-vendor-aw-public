package com.softwinner.awfloatwindowball.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.RequiresApi;

import com.softwinner.awfloatwindowball.FloatWindowStarter;
import com.softwinner.awfloatwindowball.util.Utils;

public class BootCompleteReceiver extends BroadcastReceiver {

    private static final String TAG = Utils.logTag(BootCompleteReceiver.class);

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onReceive(Context context, Intent intent) {
        boolean floatBallEnable = Settings.Global.getInt(context.getContentResolver(),
                    Settings.Global.FLOATWINDOW_BALL_ENABLED, 0) == 1;
        Log.d(TAG,"floatBallEnable: " + floatBallEnable);
        if (floatBallEnable) {
            FloatWindowStarter.setEnableFloatWindow(context, true);
        }
    }
}
