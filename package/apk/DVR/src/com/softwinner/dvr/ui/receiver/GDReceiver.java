package com.softwinner.dvr.ui.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * Created by aw on 20-10-24.
 */

public class GDReceiver extends BroadcastReceiver {
    private static final String TAG = "GDReceiver";

    public GDReceiver() {
        Log.i(TAG,"[GDReceiver]");
    }

    public final static String AUTONAVI_STANDARD_BROADCAST_RECV="AUTONAVI_STANDARD_BROADCAST_RECV";
    public final static String AUTONAVI_STANDARD_BROADCAST_SEND="AUTONAVI_STANDARD_BROADCAST_SEND";
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Log.i(TAG,"[onReceive]"+action);
        if (AUTONAVI_STANDARD_BROADCAST_SEND.equals(action)){
            int autonavikey = 0;
            try {
                autonavikey = intent.getIntExtra("KEY_TYPE", 0);
                Log.i(TAG, "autonavikey: " + autonavikey);
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (autonavikey == 12116){
                sendGDAr720P(context);
            }
        }

        if (AUTONAVI_STANDARD_BROADCAST_RECV.equals(action)){

        }

    }

    private void sendGDAr720P(Context context){
        //我们双录适配720P的12116协议
        Log.d(TAG,"[sendGDAr720P]");
        Intent intentAR = new Intent(AUTONAVI_STANDARD_BROADCAST_RECV);
        intentAR.putExtra("KEY_TYPE", 12116);
        intentAR.putExtra("cameraDisplay", "1280x720");
        intentAR.putExtra("productModel", "QUADCOREt507DEMO2");
        intentAR.putExtra("productName", "mercurydemo2");
        intentAR.putExtra("imu", "");
        intentAR.putExtra("cameraConnect", "ahd");
        intentAR.putExtra("cameraName", "camerahd2");
//        intentAR.putExtra("apkName", "com.nwd.carkithd2cam");
        intentAR.putExtra("apkName", "com.softwinner.dvr");
        intentAR.putExtra("serviceAction", "com.nwd.ACTION_GDCAMERA_SERVICE");
        context.sendBroadcast(intentAR);
    }

    private void sendGDAr1080P(Context context){
        Log.d(TAG,"[sendGDAr1080P]");
        //我们双录适配1080P的12116协议
        Intent intentAR = new Intent(AUTONAVI_STANDARD_BROADCAST_RECV);
        intentAR.putExtra("KEY_TYPE", 12116);
        intentAR.putExtra("cameraDisplay", "1920x1080");
        intentAR.putExtra("productModel", "QUADCOREt507DEMO2");
        intentAR.putExtra("productName", "mercurydemo2");
        intentAR.putExtra("imu", "");
        intentAR.putExtra("cameraConnect", "ahd");
        intentAR.putExtra("cameraName", "camerahd1080p");
        intentAR.putExtra("apkName", "com.softwinner.dvr");
        intentAR.putExtra("serviceAction", "com.nwd.ACTION_GDCAMERA_SERVICE");
        context.sendBroadcast(intentAR);
    }
}
