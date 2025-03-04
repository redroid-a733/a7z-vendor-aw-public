package com.softwinner.dvr.ui.activity;

import android.Manifest;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.softwinner.dvr.R;
import com.softwinner.dvr.camera.CameraListener;
import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.dvr.Aw360CameraDVR;
import com.softwinner.dvr.dvr.BaseDVR;
import com.softwinner.dvr.dvr.RecordListener;
import com.softwinner.dvr.media.RecordManager;
import com.softwinner.dvr.permission.PermissionsManager;
import com.softwinner.dvr.permission.PermissionsResultAction;
import com.softwinner.dvr.ui.fragment.FourPreviewFragment;
import com.softwinner.dvr.ui.fragment.OnePreviewFragment;
import com.softwinner.dvr.ui.fragment.TwoPreviewFragment;
import com.softwinner.dvr.ui.fragment.SixPreviewFragment;
import com.softwinner.dvr.util.Logger;
import com.softwinner.dvr.util.StorageUtils;
import com.softwinner.dvr.util.LocationUtils;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Created by aw on 20-10-24.
 */

public class RecordActivity extends BaseActivity implements RecordListener, CameraListener, View
        .OnClickListener {
    private static String TAG = "RecordActivity";
    private static final int MSG_INIT_SUCCESS_SINGLE = 109;
    private static final int MSG_INIT_SUCCESS = 110;
    private static final int MSG_INIT_FAILED = 111;
    private static final int MSG_NO_STORAGE = 112;
    private static final int MSG_NO_PERMISSION = 113;
    private static final String SETTINGS_ACTIVITY = "SettingsActivity";
    private static final String FILE_ACTIVITY = "FileActivity";
    private static int cameraIndexMax = 5;
    private static int cameraIndex = 1;

    TextView mRecordDurationTV;
    RelativeLayout mRecordDurationView;

    private ImageButton mRecordBtn = null;
    private ImageButton mRecordLockBtn = null;
    private ImageButton mTakePictureBtn = null;
    private ImageButton mVideoFileBtn = null;
    private ImageButton mRecordSettingsBtn = null;
    private ImageButton mPreviewMaxBtn = null;

    private BaseDVR mBaseDvr;

    private boolean isPaused = true;
    private boolean isExit = false;
    private Fragment mFragment;
    private String mFragmentTag;

    private String mStartActivityAfterRecord = "";

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_INIT_SUCCESS_SINGLE:
                    Logger.i(TAG, "dvr init success");
                    initRecordManager();
                    freshLockView();
                    break;
                case MSG_INIT_SUCCESS:
                    Logger.i(TAG, "dvr init success");
                    initRecordManager();
                    loadFragment();
                    freshLockView();
                    break;
                case MSG_INIT_FAILED:
                    Logger.e(TAG, "dvr init failed");
                    Toast.makeText(getApplicationContext(), R.string.open_camera_failed, Toast
                            .LENGTH_SHORT).show();
                    break;
                case MSG_NO_STORAGE:
                    mRecordBtn.setEnabled(true);
                    mVideoFileBtn.setEnabled(true);
                    mRecordSettingsBtn.setEnabled(true);
                    Toast.makeText(getApplicationContext(), R.string.storage_not_exit, Toast
                            .LENGTH_LONG).show();
                    break;
                case MSG_NO_PERMISSION:
                    mRecordBtn.setEnabled(true);
                    mVideoFileBtn.setEnabled(true);
                    mRecordSettingsBtn.setEnabled(true);
                    Toast.makeText(getApplicationContext(), R.string.no_storage_permission, Toast
                            .LENGTH_LONG).show();
                    break;
                default:
                    break;
            }
        }
    };

    private final ExecutorService mExecutor = Executors.newFixedThreadPool(2);
    private final Runnable mSyncRunnable = new Runnable() {
        @Override
        public void run() {
            try {
                Runtime.getRuntime().exec("sync");
            } catch (IOException e) {
                Logger.e(TAG, "Sync Process Error");
                e.printStackTrace();
            }
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager
                .LayoutParams.FLAG_FULLSCREEN);
        requestPermission();
        initData();
        setContentView(R.layout.activity_record);
        Logger.i(TAG, "-------------onCreate");
        detectSupportToolBar();
    }

    private void initData() {
        // cameraIndex重新初始化为1，保证放大镜序号随着每次切换Camera模式而重置
        cameraIndex = 1;
    }

    private void init() {
        Logger.i(TAG, "init");
        LocationUtils.startupdateSpeedString(this);

        mRecordDurationTV = (TextView) findViewById(R.id.recordDurationTV);
        mRecordDurationView = (RelativeLayout) findViewById(R.id.recordDurationRL);
        mRecordBtn = (ImageButton) findViewById(R.id.recordBtn);
        mRecordLockBtn = (ImageButton) findViewById(R.id.recordLockBtn);
        mTakePictureBtn = (ImageButton) findViewById(R.id.takePictureBtn);
        mPreviewMaxBtn = (ImageButton) findViewById(R.id.previewMaxBtn);
        mVideoFileBtn = (ImageButton) findViewById(R.id.videoFileBtn);
        mRecordSettingsBtn = (ImageButton) findViewById(R.id.recordSettingsBtn);

        mRecordBtn.setOnClickListener(this);
        mRecordLockBtn.setOnClickListener(this);
        mTakePictureBtn.setOnClickListener(this);
        mPreviewMaxBtn.setOnClickListener(this);
        mVideoFileBtn.setOnClickListener(this);
        mRecordSettingsBtn.setOnClickListener(this);

        if (PermissionsManager.getInstance().hasPermission(getApplicationContext(), Manifest
                .permission.CAMERA)) {
            initDVR();
        }
    }

    private void initRecordManager() {
        RecordManager.getInstance(getApplicationContext()).registerListener(this);
        if (RecordManager.getInstance(getApplicationContext()).isInit()) {
            mRecordBtn.setEnabled(true);
        } else {
            mRecordBtn.setEnabled(false);
            RecordManager.getInstance(getApplicationContext()).init();
        }

        if (RecordManager.getInstance(getApplicationContext()).isRecording()) {
            mRecordBtn.setImageResource(R.drawable.ic_fiber_manual_record_red_600_48dp);
            mRecordDurationView.setVisibility(View.VISIBLE);
            mRecordDurationView.bringToFront();
        } else {
            mRecordBtn.setImageResource(R.drawable.ic_fiber_manual_record_grey_400_48dp);
            mRecordDurationView.setVisibility(View.GONE);
        }
    }

    private void freshLockView() {
        if (DVRApplication.getInstance().getDVR().isLock()) {
            mRecordLockBtn.setImageResource(R.drawable.ic_lock_outline_red_a400_48dp);
        } else {
            mRecordLockBtn.setImageResource(R.drawable.ic_lock_open_grey_400_48dp);
        }
    }


    private void startRecord() {
        Logger.i(TAG, "--startRecord");
        if (PermissionsManager.getInstance().hasPermission(getApplicationContext(), Manifest
                .permission.WRITE_EXTERNAL_STORAGE)) {
            if (StorageUtils.getAvailableSpace(DVRPreference.getInstance(getApplicationContext())
                    .getRecordPath()) != -1) {
                Logger.i(TAG, "--getAvailableSpace success ");
                RecordManager.getInstance(getApplicationContext()).startRecord();
            } else {
                Logger.e(TAG, "--getAvailableSpace failed");
                mHandler.sendEmptyMessage(MSG_NO_STORAGE);
            }
        } else {
            Logger.i(TAG, "--startRecord failed, check Permissions");
            PermissionsManager.getInstance().requestPermissionsIfNecessaryForResult(this, new
                    String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, new
                    PermissionsResultAction() {
                @Override
                public void onGranted() {
                    if (StorageUtils.getAvailableSpace(DVRPreference.getInstance
                            (getApplicationContext()).getRecordPath()) != 1) {
                        RecordManager.getInstance(getApplicationContext()).startRecord();
                    } else {
                        mHandler.sendEmptyMessage(MSG_NO_STORAGE);
//                        Toast.makeText(RecordActivity.this, R.string.storage_not_exit, Toast
//                                .LENGTH_LONG).show();
//                        mRecordBtn.setEnabled(true);
                    }
                }

                @Override
                public void onDenied(String permission) {
                    mHandler.sendEmptyMessage(MSG_NO_PERMISSION);
                }
            });
        }
    }

    private void stopRecord() {
        RecordManager.getInstance(getApplicationContext()).stopRecord();
    }

    @Override
    protected void onResume() {
        Logger.d(TAG, "--------onResume------");
        super.onResume();
        isPaused = false;
        init();
    }

    @Override
    protected void onPause() {
        isPaused = true;
        removeFragment();
        super.onPause();
        Logger.d(TAG, "--------onPause------");
        if (!DVRPreference.getInstance(getApplicationContext()).isBackstageRecord()){
            mBaseDvr.stopWaterMark();
        }
    }

    @Override
    protected void onDestroy() {
        RecordManager.getInstance(getApplicationContext()).unRegisterListener();
        mBaseDvr.setCameraListener(null);
        mBaseDvr = null;
        super.onDestroy();
        Logger.d(TAG, "------onDestroy------");
        if (isExit) {
            RecordManager.getInstance(getApplicationContext()).release();
            DVRApplication.getInstance().exit();
        }
    }

    /**
     * 根据当前状态决定加载哪个Fragment
     */
    private void loadFragment() {
        Logger.i(TAG, "loadFragment");
        switch (mBaseDvr.getCameraCount()) {
            case 1:
                mFragmentTag = "record_fragment";
                //mFragment = getSupportFragmentManager().findFragmentByTag(mFragmentTag);
                if (mFragment == null) {
                    mFragment = OnePreviewFragment.newInstance();
                }
                break;
            case 2:
                mFragmentTag = "2record_fragment";
                //mFragment = getSupportFragmentManager().findFragmentByTag(mFragmentTag);
                if (mFragment == null) {
                    mFragment = TwoPreviewFragment.newInstance();
                }
                break;
            case 4:
                mFragmentTag = "4record_fragment";
                //mFragment = getSupportFragmentManager().findFragmentByTag(mFragmentTag);
                if (mFragment == null) {
                    mFragment = FourPreviewFragment.newInstance();
                }
                break;
            case 6:
                mFragmentTag = "6record_fragment";
                //mFragment = getSupportFragmentManager().findFragmentByTag(mFragmentTag);
                if (mFragment == null) {
                    mFragment = SixPreviewFragment.newInstance();
                }
                break;                
        }

        if (mFragment != null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.previewContent,
                    mFragment, mFragmentTag).commit();
        }
    }

    private void removeFragment() {
        getSupportFragmentManager().beginTransaction().remove(mFragment);
        mFragment = null;
    }

    @Override
    public void onInitFinished() {
        mRecordBtn.setEnabled(true);
    }

    @Override
    public void onStartRecord() {
        Logger.d(TAG,"onStartRecord");
        mRecordBtn.setImageResource(R.drawable.ic_fiber_manual_record_red_600_48dp);
        mRecordDurationView.setVisibility(View.VISIBLE);
        mRecordDurationView.bringToFront();
        mRecordBtn.setEnabled(true);
        mVideoFileBtn.setEnabled(true);
        mRecordSettingsBtn.setEnabled(true);
        //Toast.makeText(this, R.string.start_record, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRecordFailed(String reason) {
        Logger.d(TAG,"onRecordFailed");
        mRecordBtn.setEnabled(true);
        mVideoFileBtn.setEnabled(true);
        mRecordSettingsBtn.setEnabled(true);
        if (isPaused) {
            return;
        }
        Toast.makeText(getApplicationContext(), reason, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onStopRecord() {
        Logger.d(TAG,"onStopRecord");
        if (isPaused) {
            return;
        }
        if (!DVRPreference.getInstance(getApplicationContext()).getRecordPath().contains("mnt/user")) {
            // 有外设，立马同步到磁盘
            mExecutor.submit(mSyncRunnable);
        }
        DVRApplication.getInstance().getDVR().setLock(false);
        mRecordLockBtn.setImageResource(R.drawable.ic_lock_open_grey_400_48dp);
        mRecordBtn.setImageResource(R.drawable.ic_fiber_manual_record_grey_400_48dp);
        mRecordDurationView.setVisibility(View.GONE);
        mRecordBtn.setEnabled(true);
        if (!mStartActivityAfterRecord.isEmpty()) {
            turnToActivity(mStartActivityAfterRecord);
            mStartActivityAfterRecord = "";
        }
        //Toast.makeText(this, "停止录像", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onUvcPlugOut() {
        Logger.i(TAG, "------onUvcPlugOut------");
        Toast.makeText(this, "please check usb camera", Toast.LENGTH_SHORT).show();
        DVRPreference.getInstance(getApplicationContext()).setFirstStart(true);
        startActivity(new Intent(this, ChoiceCameraActivity.class));
        finish();
    }

    @Override
    public void onNextRecord() {
        Logger.d(TAG,"onNextRecord");
    }

    @Override
    public void onFreshTime(String time) {
        if (isPaused) {
            return;
        }
        mRecordDurationTV.setText(time);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return mBaseDvr.onTouchEvent(event);
    }

    private void requestPermission() {
        PermissionsManager.getInstance().requestAllManifestPermissionsIfNecessary(this, new
                PermissionsResultAction() {
            @Override
            public void onGranted() {
                Logger.i(TAG, "--PermissionsManager-requestPermission----onGranted");
                //Toast.makeText(getApplicationContext(), R.string.message_granted, Toast
                //        .LENGTH_SHORT).show();
                initDVR();
            }

            @Override
            public void onDenied(String permission) {
                Logger.i(TAG, "--PermissionsManager-requestPermission----onDenied");
                String message = String.format(Locale.getDefault(), getString(R.string
                        .message_denied), permission);
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void initDVR() {
        Logger.i(TAG, "initDVR");
        mBaseDvr = DVRApplication.getInstance().getDVR();
        mBaseDvr.setCameraListener(this);
        mBaseDvr.initWaterMarkContent();
        mBaseDvr.initMirror();

        if (mBaseDvr.isHaveInit()) {
            loadFragment();
            mHandler.sendEmptyMessage(MSG_INIT_SUCCESS_SINGLE);
            return;
        }
        new Thread() {
            @Override
            public void run() {
                Logger.i(TAG, "mBaseDvr initDVR before ");
                boolean result = mBaseDvr.initDVR();
                Logger.i(TAG, "mBaseDvr initDVR after ");
                if (result) {
                    mHandler.sendEmptyMessage(MSG_INIT_SUCCESS);
                } else {
                    mHandler.sendEmptyMessage(MSG_INIT_FAILED);
                }
            }
        }.start();
    }

    @Override
    public void onStartPreviewFailed() {
        Toast.makeText(RecordActivity.this, R.string.preview_failed, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onOpenCameraFailed() {
        Toast.makeText(getApplicationContext(), R.string.open_camera_failed, Toast.LENGTH_SHORT)
                .show();
    }

    @Override
    public void onTakePictureSuccess() {
        Toast.makeText(getApplicationContext(), R.string.take_picture_success, Toast
                .LENGTH_SHORT).show();
    }

    @Override
    public void onTakePictureFailed() {
        Toast.makeText(getApplicationContext(), R.string.take_picture_failed, Toast.LENGTH_SHORT)
                .show();
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(RecordActivity.this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(R.string.exit_app_alert).setPositiveButton(R.string.sure, new DialogInterface
                .OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                isExit = true;
                dialog.dismiss();
                finish();
            }
        }).setNegativeButton(R.string.backstage_run, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                isExit = false;
                dialog.dismiss();
                finish();
            }
        }).show();
    }

    @Override
    protected void onStop() {
        Logger.d(TAG,"-----onStop---------");
        super.onStop();
        if (!DVRPreference.getInstance(getApplicationContext()).isBackstageRecord()) {
            RecordManager.getInstance(getApplicationContext()).stopRecord();
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.recordBtn:
                Logger.d(TAG,"onClick recordBtn");
                clickRecordBtn();
                break;
            case R.id.previewMaxBtn:
                Logger.d(TAG,"onClick previewMaxBtn");
                previewMax();
                break;
            case R.id.recordLockBtn:
                Logger.d(TAG,"onClick recordLockBtn");
                recordLock();
                break;
            case R.id.videoFileBtn:
                Logger.d(TAG,"onClick videoFileBtn");
                clickVideoFileBtn();
                break;
            case R.id.takePictureBtn:
                Logger.d(TAG,"onClick takePictureBtn");
                takePicture();
                break;
            case R.id.recordSettingsBtn:
                Logger.d(TAG,"onClick recordSettingsBtn");
                clickSettingBtn();
                break;
        }
    }

    private void previewMax() {
        switch (DVRPreference.getInstance(this).getDVRType()) {
            case DVRPreference.DVR_TYPE_SINGLE_CAMERA:
                cameraIndexMax = 2;
                break;
            case DVRPreference.DVR_TYPE_TWO_CAMERA:
            case DVRPreference.DVR_TYPE_TWO_TO_ONE:
                cameraIndexMax = 3;
                break;
            case DVRPreference.DVR_TYPE_FOUR_CAMERA:
            case DVRPreference.DVR_TYPE_FOUR_TO_ONE:
                cameraIndexMax = 5;
                break;
            case DVRPreference.DVR_TYPE_SIX_CAMERA:
            case DVRPreference.DVR_TYPE_SIX_TO_ONE:
                cameraIndexMax = 7;
                break;
            default:
                cameraIndexMax = 5;
                break;
        }
        if(0 < cameraIndex && cameraIndex < cameraIndexMax){
            mBaseDvr.previewMax(cameraIndex);
        }else if(cameraIndex >= cameraIndexMax){
            //恢复原始预览画面
            cameraIndex = 0;
            mBaseDvr.previewMax(cameraIndex);
        }
        cameraIndex ++;
    }

    private void clickRecordBtn() {
        mRecordBtn.setEnabled(false);
        new Thread() {
            @Override
            public void run() {
                if (!RecordManager.getInstance(getApplicationContext()).isRecording()) {
                    runOnUiThread(() -> {
                        mVideoFileBtn.setEnabled(false);
                        mRecordSettingsBtn.setEnabled(false);
                    });
                    startRecord();
                } else {
                    stopRecord();
                }
            }
        }.start();
    }

    private void clickSettingBtn() {
        if (RecordManager.getInstance(getApplicationContext()).isRecording()) {
            new AlertDialog.Builder(RecordActivity.this, android.R.style
                    .Theme_Material_Dialog_Alert).setTitle(R.string.stoprecord_to_setting).setPositiveButton(R.string.sure,
                    new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    stopRecord();
                    mStartActivityAfterRecord = SETTINGS_ACTIVITY;
                }
            }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            }).show();
        } else {
            turnToActivity(SETTINGS_ACTIVITY);
        }
    }

    private void clickVideoFileBtn() {
        if (RecordManager.getInstance(getApplicationContext()).isRecording()) {
            new AlertDialog.Builder(RecordActivity.this, android.R.style
                    .Theme_Material_Dialog_Alert).setTitle(R.string.stoprecord_to_files).setPositiveButton(R.string.sure,
                    new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    stopRecord();
                    mStartActivityAfterRecord = FILE_ACTIVITY;
                }
            }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                }
            }).show();
        } else {
            turnToActivity(FILE_ACTIVITY);
        }
    }

    private void takePicture() {
        long availableSpace = StorageUtils.getAvailableSpace(DVRPreference.getInstance
                (getApplicationContext()).getRecordPath());
        if (availableSpace > mBaseDvr.getMinSpace()) {
            mBaseDvr.takePicture();
        } else if (availableSpace == -1) {
            Toast.makeText(getApplicationContext(), R.string.storage_not_exit, Toast.LENGTH_LONG)
                    .show();
        } else {
            Toast.makeText(getApplicationContext(), R.string.storage_not_enough, Toast
                    .LENGTH_LONG).show();
        }
    }


    private void recordLock() {
        if (!RecordManager.getInstance(getApplicationContext()).isRecording()) {
            // 如果不处于录制状态，则不做任何处理
            Toast.makeText(getApplicationContext(), "不在录制状态", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean isLocked = DVRApplication.getInstance().getDVR().isLock();
        DVRApplication.getInstance().getDVR().setLock(!isLocked);
        if (!isLocked) {
            // 锁定
            Toast.makeText(getApplicationContext(), "锁定", Toast.LENGTH_SHORT).show();
            mRecordLockBtn.setImageResource(R.drawable.ic_lock_outline_red_a400_48dp);
        } else {
            // 解锁
            Toast.makeText(getApplicationContext(), "解锁", Toast.LENGTH_SHORT).show();
            mRecordLockBtn.setImageResource(R.drawable.ic_lock_open_grey_400_48dp);
        }
    }

    private void turnToActivity(String activityStr) {
        if (activityStr == null || activityStr.isEmpty()) {
            return;
        }
        Intent intent = null;
        switch (activityStr) {
            case SETTINGS_ACTIVITY :
                intent = new Intent(this, SettingsActivity.class);
                break;
            case FILE_ACTIVITY :
                intent = new Intent(this, FileActivity.class);
                break;
        }
        if (intent != null) {
            startActivity(intent);
        }
    }
}
