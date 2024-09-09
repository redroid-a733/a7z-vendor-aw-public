package com.softwinner.dvr.ui.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.util.Logger;

/**
 * Created by aw on 20-10-24.
 */

public class LockScreenReceiver extends BroadcastReceiver{
    boolean mInvalid = true;
    private static final String TAG = "LockScreenReceiver";
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!mInvalid){
            return;
        }
        switch (intent.getAction()){
            case Intent.ACTION_SCREEN_OFF:
                Logger.d(TAG,"onReceive ACTION_SCREEN_OFF");
                DVRApplication.getInstance().sleep();
                break;
            case Intent.ACTION_SCREEN_ON:
                Logger.d(TAG,"onReceive ACTION_SCREEN_ON");
                break;
        }
    }

    public void setInvalid(boolean invalid){
        mInvalid = invalid;
    }
}
