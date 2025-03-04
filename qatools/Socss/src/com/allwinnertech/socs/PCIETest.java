package com.allwinnertech.socs;

import android.app.Activity;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.os.Handler;
import android.os.Message;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;
import android.util.Log;

import java.io.File;

public class PCIETest extends Activity implements OnClickListener {

    private String TAG = "PCIETest";
    private Context mContext;

    private boolean mTestResult;

    private ToastInfo mToastInfo;

    private TextView mResult;

    private final int TEST_SUCCESS = 0xaa;
    private final int TEST_FAIL = 0xac;
    private final int TEST_FINISH = 0xae;

    private Handler mHandler = new Handler(){
        @Override
        public void handleMessage( Message msg){
            switch(msg.what){

                case TEST_SUCCESS:
                    mToastInfo.showInfo("PCIE测试成功");
                    mResult.setText("PCIE测试成功");
                    sendEmptyMessageDelayed(TEST_FINISH, 1500);
                    break;

                case TEST_FAIL:
                    mToastInfo.showInfo("测试失败");
                    mResult.setText("测试失败");
                    break;
                case TEST_FINISH:
                    finish();
                    break;
            }
        }
    };

    private Thread mTestThread = new Thread(){

        @Override
        public void run(){
            SysIntf.runRootCmd("mkdir /mnt/nvme");
            SystemClock.sleep(200);
            SysIntf.runRootCmd("mount -t ext4 /dev/block/nvme0n1 /mnt/nvme");
            SystemClock.sleep(1000);

            File checkfile = new File("/mnt/nvme/hello.txt");
            if(checkfile.exists()){
                mTestResult = true;
                Log.d(TAG, "PCIE Test OK!");
                mHandler.sendEmptyMessage(TEST_SUCCESS);
            }else{
                mTestResult = false;
                Log.d(TAG, "PCIE Test Fail!");
                mHandler.sendEmptyMessage(TEST_FAIL);
            }
        }
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pcie_test);
        mContext = (Context) this;
        mResult = (TextView)findViewById(R.id.result);
        mToastInfo = new ToastInfo(mContext);
        mTestThread.start();
    }

    @Override
    public void onClick(View arg0) {

    }


    private void finishTest() {
        finish();
    }

    @Override
    public void finish() {
        Intent returnIntend =new Intent();
        setResult(RESULT_OK,returnIntend);
        super.finish();
    };




    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        // for which our TestCase

    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // Maybe for which third party app test
    }

}
