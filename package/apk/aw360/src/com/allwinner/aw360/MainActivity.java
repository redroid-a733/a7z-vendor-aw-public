package com.allwinner.aw360;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.hardware.Camera;
import android.hardware.Camera.Parameters;
import android.hardware.Camera.ShutterCallback;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.FrameLayout;

import com.allwinner.aw360.util.AwCamera;
import java.util.ArrayList;

import java.util.Calendar;

public class MainActivity extends Activity implements SurfaceHolder.Callback,OnClickListener
{
    private static final String TAG = "Camera360Demo";
    private static final String CAMERA_TYPE_PROP = "persist.camera.aw360.type";
    private AwCamera mAwCamera;
    private Camera mCamera;
    private SurfaceView mSurfaceView;
    private SurfaceHolder mSurfaceHolder;
    private FrameLayout mContainer;
    private final int MSG_DELAY_OPEN = 1;
    private final int MSG_COUNT_TIME = 2;
    private boolean mStartPreview = false;
    private boolean mPreviewDestroyed = true;
    private BaseRecord mRecord = new HD360Record();
    private int mCountTime;
    private boolean mbTzgMode;
    private String mPicPath="";
    ScreenOffReceiver mScreenOffReceiver = new ScreenOffReceiver();

    private int mPreviewWidth = 1280;
    private int mPreviewHeight = 720;
    private int mPreviewFps = 25;

    private int mRecFps = 25;
    private int mRecRate = 4*1000*1000;
    private int mRecFormat = 0;
    private int mRecWidth = 1280;
    private int mRecHeight = 720;

    class ScreenOffReceiver extends BroadcastReceiver{
        boolean mExcuteScreenOff = false;
        @Override
        public void onReceive(Context context, Intent intent) {
            switch (intent.getAction()) {
                case Intent.ACTION_SCREEN_OFF:
                    if(mRecord.isRecording()) {
                        mRecord.stopRecord(mCamera);
                        mCountTime=0;
                        updateTime(mCountTime);
                        if(mHandlerEx.hasMessages(MSG_COUNT_TIME)) {
                            mHandlerEx.removeMessages(MSG_COUNT_TIME);
                        }
                    }
                    closeCamera();
                    if (mSurfaceHolder != null){
                        mSurfaceHolder.removeCallback(MainActivity.this);
                    }
                    mExcuteScreenOff = true;
                    break;
                case Intent.ACTION_SCREEN_ON:
                    if (mExcuteScreenOff) {
                        openCamera();
                        initView();
                    }
                    break;
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager
                .LayoutParams.FLAG_FULLSCREEN);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);
        mContainer = findViewById(R.id.container);

        Log.d(TAG, "----onCreate()");
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        registerReceiver(mScreenOffReceiver,filter);
        String cameraType = AwCamera.getProp(getApplicationContext(),CAMERA_TYPE_PROP,"720P25");
        Log.d(TAG,"---getProp:"+cameraType);
        if(cameraType.equals("720P25")) {
            mPreviewWidth = 1280;
            mPreviewHeight = 720;
            mPreviewFps = 25;
            mRecFps = 25;
        } else if(cameraType.equals("720P30")) {
            mPreviewWidth = 1280;
            mPreviewHeight = 720;
            mPreviewFps = 30;
            mRecFps = 25;
        } else if(cameraType.equals("1080P25")) {
            mPreviewWidth = 1920;
            mPreviewHeight = 1080;
            mPreviewFps = 25;
            mRecFps = 20;
        } else if(cameraType.equals("1080P30")) {
            mPreviewWidth = 1920;
            mPreviewHeight = 1080;
            mPreviewFps = 30;
            mRecFps = 20;
        }
        mRecWidth = mPreviewWidth;
        mRecHeight = mPreviewHeight;
        Log.d(TAG,"---preview size:"+mPreviewWidth+"x"+mPreviewHeight+"P@"+mPreviewFps);
        openCamera();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "----onResume()");
        initView();
    }

    @Override
    protected void onDestroy() {
        // TODO Auto-generated method stub
        super.onDestroy();
        Log.d(TAG, "----onDestroy");
        mHandlerEx.removeCallbacksAndMessages(null);
        closeCamera();
        unregisterReceiver(mScreenOffReceiver);
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int arg1, int arg2, int arg3) {
        Log.d(TAG,"----surfaceChanged holder:"+holder);
        if (mAwCamera == null) {
            Log.d(TAG,"----mAwCamera == null");
            openCamera();
        }
        startPreview(holder);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        Log.d(TAG,"----surfaceCreated holder:"+holder);
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        Log.d(TAG, "----surfaceDestroyed holder:"+holder);
        stopPreview();
    }

    private void initView(){
        Button btn = findViewById(R.id.btn_start_record);
        btn.setOnClickListener(this);

        btn = findViewById(R.id.btn_stop_record);
        btn.setOnClickListener(this);

        btn = findViewById(R.id.btn_take_picture);
        btn.setOnClickListener(this);

        btn = findViewById(R.id.btn_switch_screen);
        btn.setOnClickListener(this);

        if (mSurfaceView != null){
            mContainer.removeView(mSurfaceView);
        }
        mSurfaceView = new SurfaceView(this);
        mSurfaceHolder = mSurfaceView.getHolder();
        mSurfaceHolder.addCallback(this);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,FrameLayout.LayoutParams.MATCH_PARENT);
        mContainer.addView(mSurfaceView,0,lp);
        Log.d(TAG,"add new mSurfaceHolder:" + mSurfaceHolder);
    }

    private void openCamera() {
        if(mAwCamera != null) {
            return;
        }
        Log.d(TAG,"----openCamera");
        mAwCamera = new AwCamera(this);
        if(mAwCamera.open360(2,4,mPreviewWidth,mPreviewHeight) != 0) {
            Log.d(TAG,"open 360 failed, delay open !");
            mHandlerEx.sendEmptyMessageDelayed(MSG_DELAY_OPEN, 1000);
            mAwCamera = null;
            return ;
        }
        mCamera = mAwCamera.getCamera();
        if(mPreviewHeight == 1080) {
            mAwCamera.bvSetRoundViewImageMode(1);
        } else {
            mAwCamera.bvSetRoundViewImageMode(0);
        }
        Camera.Parameters parameters = mCamera.getParameters();
        parameters.setPreviewFrameRate(mPreviewFps);
        parameters.setPreviewSize(mPreviewWidth, mPreviewHeight);
        mCamera.setParameters(parameters);
        mPreviewDestroyed = true;
    }

    private void startPreview(SurfaceHolder holder) {
        if(mStartPreview)
            return ;
        Log.d(TAG,"----startPreview holder:"+holder);
        if(mAwCamera != null && holder != null) {
            mAwCamera.setEGLPreviewSurface(holder.getSurface());
            Log.d(TAG, "--startRender()");
            mAwCamera.startRender();
            if(mPreviewDestroyed) {
                mPreviewDestroyed = false;
                mAwCamera.startPreview();
                mAwCamera.startWaterMark();
                mAwCamera.bv360SetVal(0x10,1);
                mAwCamera.bv360SetVal(0x0f,0);
            }
            mStartPreview = true;
        } else {
            Log.d(TAG,"open 360 failed, delay open !");
            mHandlerEx.sendEmptyMessageDelayed(MSG_DELAY_OPEN, 1000);
        }
    }

    private void stopPreview() {
        if(!mStartPreview)
            return ;
        Log.d(TAG,"----stopPreview");
        if(mAwCamera != null) {
            Log.d(TAG, "--stopRender()");
            mAwCamera.stopRender();
            mAwCamera.stopEGLPreview();
            mStartPreview = false;
        }
    }

    private void closeCamera() {
        Log.d(TAG,"----closeCamera");
        if(mAwCamera != null) {
            Log.d(TAG, "--stopPreview()");
            mAwCamera.stopPreview();
            mPreviewDestroyed = true;
            Log.d(TAG, "--release()");
            mAwCamera.release();
            mAwCamera = null;
            Log.d(TAG, "----closeCamera end");
        }
    }

    ArrayList<View> mViewModeSelectedBtns = new ArrayList<>();

    @SuppressLint("NonConstantResourceId")
    @Override
    public void onClick(View view) {
        for (View viewselected : mViewModeSelectedBtns) {
            viewselected.setSelected(false);
        }
        mViewModeSelectedBtns.clear();
        int id = view.getId();
        switch (id) {
            case R.id.btn_start_record:
                if(!mRecord.isRecording()) {
                    mRecord.initRecord(mCamera, getRecordFilePath(".ts"),mRecFormat,mRecWidth,mRecHeight,mRecFps,mRecRate);
                    mRecord.startRecord(mCamera);
                    if(mRecord.isRecording()) {
                        if(mHandlerEx.hasMessages(MSG_COUNT_TIME)) {
                            mHandlerEx.removeMessages(MSG_COUNT_TIME);
                        }
                        mCountTime=0;
                        updateTime(mCountTime);
                        mHandlerEx.sendEmptyMessageDelayed(MSG_COUNT_TIME,950);
                    }
                }
                break;
            case R.id.btn_stop_record:
                if(mRecord.isRecording()) {
                    mRecord.stopRecord(mCamera);
                    if(!mRecord.isRecording()) {
                        mCountTime=0;
                        updateTime(mCountTime);
                        if(mHandlerEx.hasMessages(MSG_COUNT_TIME)) {
                            mHandlerEx.removeMessages(MSG_COUNT_TIME);
                        }
                    }
                }
                break;
            case R.id.btn_switch_screen:
                if(mCamera!=null) {
                    if(mbTzgMode) {
                        mbTzgMode=false;
                        Log.d(TAG, "switch normal");
                        mAwCamera.bv360SetVal(0x10,1);
                        mAwCamera.bv360SetVal(0x0f,0);
                    } else {
                        mbTzgMode=true;
                        Log.d(TAG, "switch tian zi ge");
                        mAwCamera.bv360SetVal(0x10,0);
                        mAwCamera.bv360SetVal(0x0f,12);
                    }
                }
                break;
            case R.id.btn_take_picture:
                mPicPath = getRecordFilePath(".jpg");
                takePicture(mPicPath);
                break;
            case R.id.preview_model_ib:
                mViewModeSelectedBtns.add(view);
                view.setSelected(true);
                mAwCamera.bv360SetVal(0x10,1);
                mAwCamera.bv360SetVal(0x0f,1234);
                break;
            case R.id.preview_front_ib:
                view.setSelected(true);
                mViewModeSelectedBtns.add(view);
                mAwCamera.bv360SetVal(0x10,1);
                mAwCamera.bv360SetVal(0x0f,0);
                break;
            case R.id.preview_behind_ib:
                view.setSelected(true);
                mViewModeSelectedBtns.add(view);
                mAwCamera.bv360SetVal(0x10,1);
                mAwCamera.bv360SetVal(0x0f,1);
                break;
            case R.id.preview_left_ib:
                view.setSelected(true);
                mViewModeSelectedBtns.add(view);
                mAwCamera.bv360SetVal(0x10,1);
                mAwCamera.bv360SetVal(0x0f,2);
                break;
            case R.id.preview_right_ib:
                mViewModeSelectedBtns.add(view);
                view.setSelected(true);
                mAwCamera.bv360SetVal(0x10,1);
                mAwCamera.bv360SetVal(0x0f,3);
                break;
        }
    }

    private void updateTime(int count) {
        TextView tv = findViewById(R.id.tv_time);
        if (count == 0) {
            tv.setTextColor(Color.parseColor("#33b5e5"));
        } else {
            tv.setTextColor(Color.RED);
        }
        if(tv != null) {
            tv.setText(String.format("%02d:%02d", count/60,count%60));
        }
    }

    public void takePicture(String path) {
        if(mCamera!=null) {
            Parameters params = mCamera.getParameters();
            params.set("picture-path", path);
            params.setPictureSize(mPreviewWidth, mPreviewHeight);
            mCamera.setParameters(params);
            mCamera.takePicture(mShutterCallback, null, null);
        }
    }

    private ShutterCallback mShutterCallback = new ShutterCallback() {
        @Override
        public void onShutter() {
            // TODO Auto-generated method stub
            Log.d(TAG,"mShutterCallback successfully");
            Toast.makeText(getBaseContext(), "拍照成功! 保存路径:"+mPicPath, Toast.LENGTH_LONG).show();
        }
    };

    public String getRecordFilePath(String suffix) {
        String path = "/mnt/sdcard/";

        Calendar c = Calendar.getInstance();

        String name = String .format("Record%04d%02d%02d%02d%02d%02d", c.get(Calendar.YEAR),
                c.get(Calendar.MONTH)+1,c.get(Calendar.DATE),c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE),c.get(Calendar.SECOND));

        path+=name;

        path+=suffix;
        Log.d(TAG, "FilePath:"+path);
        return path;
    }

    private Handler mHandlerEx = new Handler() {

        @Override
        public void handleMessage(Message msg) {
            if( msg.what == MSG_DELAY_OPEN ) {
                openCamera();
            } else if(msg.what == MSG_COUNT_TIME) {
                mCountTime++;
                if(mCountTime > 60) {
                    mRecord.startRecordNextFile(mCamera, getRecordFilePath(".ts"));
                    mCountTime=0;
                }
                updateTime(mCountTime);
                mHandlerEx.sendEmptyMessageDelayed(MSG_COUNT_TIME, 950);
            }
            super.handleMessage(msg);
        }
    };

    float mx0;
    float my0;
    float mx1;
    float my1;
    float dis;
    int AVM_TOUCH_TYPE_SINGLE = 1;
    int AVM_TOUCH_TYPE_DOUBLE = 2;
    int []touch_data = new int[2];
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int actionBits = event.getAction();
        int count = event.getPointerCount();
        int action = (actionBits & MotionEvent.ACTION_MASK);
        int index  = (actionBits & MotionEvent.ACTION_POINTER_INDEX_MASK) >> MotionEvent.ACTION_POINTER_INDEX_SHIFT;

        // Simulate left mouse click with 1st touch and right mouse click with 2nd touch. ignore other touchs
        if (count < 2) { /* only one touch */
            switch (action) {
                case MotionEvent.ACTION_MOVE:
                    mx1 = event.getX(0);
                    my1 = event.getY(0);

                    int movX = (int)(mx1 - mx0);
                    int movY = (int)(my1 - my0);
                    touch_data[0] = movX;
                    touch_data[1] = movY;
                    mAwCamera.setTouchData(AVM_TOUCH_TYPE_SINGLE, touch_data, 0);
                    mx0 = mx1;
                    my0 = my1;
                    break;
                case MotionEvent.ACTION_DOWN:
                    mx0 = event.getX(0);
                    my0 = event.getY(0);
                    break;
                case MotionEvent.ACTION_UP:
                    mx0 = 0;
                    my0 = 0;
                    break;
                default:
                    break;
            }
        } else { /* more than one touchs */
            mx0 = event.getX(0);
            my0 = event.getY(0);
            mx1 = event.getX(1);
            my1 = event.getY(1);

            switch (action) {
                case MotionEvent.ACTION_POINTER_DOWN:
                    dis = (float) Math.sqrt(Math.pow(mx1 - mx0, 2) + Math.pow(my1 - my0, 2));
                    break;
                case MotionEvent.ACTION_MOVE:
                    float cur_dis = (float) Math.sqrt(Math.pow(mx1 - mx0, 2) + Math.pow(my1 - my0, 2));
                    touch_data[0] = 0;
                    touch_data[1] = 0;
                    mAwCamera.setTouchData(AVM_TOUCH_TYPE_DOUBLE, touch_data, (int)(dis - cur_dis));
                    dis = cur_dis;
                    break;
                case MotionEvent.ACTION_POINTER_UP:
                    dis = 0;
                    break;
                default:
                    break;
            }
        }
        return true;
    }
}
