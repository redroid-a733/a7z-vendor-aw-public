package com.softwinner.dvr.ui.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.media.RecordManager;
import com.softwinner.dvr.util.FileUtils;
import com.softwinner.dvr.util.Logger;
import com.softwinner.dvr.util.StorageUtils;
import android.os.Environment;
import android.os.SystemClock;

/**
 * Created by aw on 20-10-24.
 */

public class StorageReceiver extends BroadcastReceiver {
    private static final String TAG = "StorageReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        String path = intent.getData().getPath();
        if (Intent.ACTION_MEDIA_EJECT.equals(action) ||
                Intent.ACTION_MEDIA_UNMOUNTED.equals(action)) {
            Logger.i(TAG, "receiver--ACTION_MEDIA_EJECT:" + path);
            if (path != null) {
                if (!StorageUtils.isInternalStorage(path)) {
                    Logger.i(TAG, "umount "+path+" so start stopRecord()");
                    //停止录像
                    RecordManager.getInstance(context).stopRecord();
                    // 四路摄像头停止慢导致vold 杀进程，此处使用规避方法解决
                    SystemClock.sleep(2000);
                }
            }
        } else if (Intent.ACTION_MEDIA_MOUNTED.equals(action)) {
            Logger.i(TAG, "receiver--ACTION_MEDIA_MOUNTED:" + path);
            if (path != null) {
                if (!StorageUtils.isInternalStorage(path)) {
                    //提示
                    new Thread(new Runnable(){
                        @Override
                        public void run(){
                            Logger.i(TAG, "async start updateFileList() ");
                            FileUtils.updateFileList();
                        }
                    }).start();

                }else{
                    Logger.e(TAG, "receiver--ACTION_MEDIA_MOUNTED  not update database:" + path);
                }
            }
        }
    }
}
