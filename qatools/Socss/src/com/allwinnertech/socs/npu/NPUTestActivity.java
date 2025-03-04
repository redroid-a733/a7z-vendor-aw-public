package com.allwinnertech.socs.npu;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.widget.Toast;
import android.util.Log;

import java.io.File;

import com.allwinnertech.socs.R;
import com.allwinnertech.socs.SysIntf;

public class NPUTestActivity extends Activity {

    String TAG = "NPUTest";
    private static Context mContext = null;
    private boolean isPass = false;
    private int checkNpu = -1;
    private int runNetwork = -1;
    JniNpuTest jniNpuTest = null;

    private Handler handler = new Handler() {

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    pass();
                    break;
                case 2:
                    fail("神经网络运行失败");
                    Log.d(TAG, "Run network have some errors");
                    break;
                case 3:
                    fail("NPU结点识别失败");
            Log.d(TAG, "can not find the npu dev,Please insmod");
                    break;
            }
        }
    };

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        mContext = this;

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_npu_test);
        Log.d(TAG, "initAssets begin");
        initAssets();
        Log.d(TAG, "initAssets success");
        mCountDownTimer.start();
    }

    CountDownTimer mCountDownTimer = new CountDownTimer(10 * 1000, 10 * 1000) {
        @Override
        public void onTick(long arg0) {
        }

        @Override
        public void onFinish() {

            fail("测试超时");
        }
    };

    CountDownTimer mShowTimer = new CountDownTimer(3 * 1000, 3 * 1000) {
        @Override
        public void onTick(long arg0) {

        }

        @Override
        public void onFinish() {
            finishTest();
        }
    };

    void startNPU() {
        new Thread(() -> {
            jniNpuTest = new JniNpuTest();
            checkNpu = jniNpuTest.checkNpu();
            runNetwork = jniNpuTest.runNetwork();
            Message message = new Message();
            if (checkNpu == 0) {
                Log.d(TAG, "checkNpu success");
                if (runNetwork == 0) {
                    message.what = 1;
                    handler.sendMessage(message);
                } else {
                    message.what = 2;
                    handler.sendMessage(message);
                }
            } else {
                message.what = 3;
                handler.sendMessage(message);
            }
        }).start();
    }

    @Override
    protected void onPause() {
        stopNPU();
        super.onPause();
    }

    void stopNPU() {
        jniNpuTest = null;
        checkNpu = -1;
        runNetwork = -1;
    }

    private void finishTest() {
        finish();
    }

    @Override
    public void finish() {
        mShowTimer.cancel();
        stopNPU();
        Intent returnIntened = new Intent();
        setResult(RESULT_OK, returnIntened);
        super.finish();
    }

    @Override
    protected void onDestroy() {
        if (mCountDownTimer != null) {
            mCountDownTimer.cancel();
        }
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        startNPU();
        super.onResume();
    }

    void fail(String msg) {
        mCountDownTimer.cancel();
        toast(msg);
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("测试失败");
        builder.setMessage(msg);
        builder.setPositiveButton("确定", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        builder.create().show();
    }

    void pass() {
        if (isPass){
            return;
        }
        isPass = true;
        mCountDownTimer.cancel();
        mShowTimer.start();
        toast("NPU测试成功");
    }

    public void toast(Object s) {
        if(s == null) {
            return;
        }
        Toast.makeText(this, s + "", Toast.LENGTH_SHORT).show();
    }

    private void initAssets() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Log.e(TAG, "执行");
                String File_Path = "data/assets";
                File file = new File(File_Path);
                if (!file.exists()) {
                    Log.e(TAG, "创建文件夹");
                    file.mkdirs();
                    Log.e(TAG, "复制文件");
                    Util.copyFolderFromAssets(NPUTestActivity.this, "vpm_run_test", File_Path);
                    SysIntf.runRootCmd("/system/bin/chmod 777 /data/assets/vpm_run_v2_static");
                }
            }
        }).start();
    }
}
