package com.softwinner.awvideoin;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.SystemProperties;
import android.util.Log;
import android.util.Size;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.softwinner.awvideoin.audio.AudioHelper;
import com.softwinner.awvideoin.camera.Camera2Helper;
import com.softwinner.awvideoin.camera.CameraUtils;
import com.softwinner.awvideoin.camera.VideoInInfo;
import com.softwinner.awvideoin.camera.VideoInManager;
import com.softwinner.awvideoin.utils.PermissionUtils;

import java.util.List;
import java.util.Objects;

@SuppressLint("NewApi")
public class CameraActivity extends Activity {
    private static final String TAG = "CameraActivity";
    private static final int PERMISSIONS_REQUEST_CODE = 10;
    private static final String[] PERMISSIONS_REQUIRED = {
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
    };
    private TextureView textureView;
    private TextView pixelView;
    private ViewGroup actionLayout;
    private Button pictureInPicture;
    private Button toggleCamera;

    private Camera2Helper camera2Helper;
    private AudioHelper audioHelper;

    private ConnectEventReceiver mConnectEventReceiver;

    /**
     * 活动正常生命周期，重要的流程有：1.UI逻辑 2.Camera逻辑 3.Audio逻辑
     */

    private Size preferSize = null;
    private String cameraId = "";

    private boolean isResumed;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");
        setContentView(R.layout.activity_camera);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        initView();


        audioHelper = new AudioHelper(this);
        mConnectEventReceiver = new ConnectEventReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.VIDEO_SIGNAL_CHANGE");
        intentFilter.addAction("android.intent.action.VIDEO_HOTPLUG_CHANGE");
        registerReceiver(mConnectEventReceiver, intentFilter);


        int width = getIntent().getIntExtra("width", 0);
        int height = getIntent().getIntExtra("height", 0);
        preferSize = new Size(width, height);


        if (!PermissionUtils.hasPermissions(this, PERMISSIONS_REQUIRED)) {
            requestPermissions(PERMISSIONS_REQUIRED, PERMISSIONS_REQUEST_CODE);
        }
    }

    private void initView() {
        textureView = findViewById(R.id.preview_view);

        pixelView = findViewById(R.id.pixel_view);
        pixelView.bringToFront();
        toggleCamera = findViewById(R.id.button_toggle_camera);
        toggleCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showChooseCameraDialog();
            }
        });

        actionLayout = findViewById(R.id.action_layout);


        final View containerView = findViewById(R.id.container);
        containerView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
                final Camera2Helper helper = camera2Helper;
                if (helper != null) {
                    helper.relayoutViewSize();
                }
            }
        });
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUI();
        }
    }

    private void hideSystemUI() {
        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE
                        // Set the content to appear under the system bars so that the
                        // content doesn't resize when the system bars hide and show.
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        // Hide the nav bar and status bar
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN);
    }

    /**
     * 用户选择切换源
     */
    private void showChooseCameraDialog() {
        final List<VideoInInfo> infoList = VideoInManager.getInstance().getInfoList(this);

        if (infoList.size() == 0) {
            Toast.makeText(this, "没有摄像头", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] desc = new String[infoList.size()];
        for (int i = 0; i < infoList.size(); i++) {
            desc[i] = infoList.get(i).getDeviceType();
        }


        new AlertDialog.Builder(this)
                .setTitle(R.string.choose_source)
                .setItems(desc, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int index) {
                        if (index >= 0 && index < infoList.size()) {
                            final VideoInInfo videoInInfo = infoList.get(index);
                            chooseCamera(videoInInfo.getCameraId(), new Size(videoInInfo.getWidth(), videoInInfo.getHeight()));
                        }
                        dialogInterface.dismiss();
                    }
                })
                .show();
    }

    /**
     * 用户选择指定源
     */
    private void chooseCamera(String id, Size size) {
        Log.d(TAG, "chooseCamera: " + id);
        cameraId = id;
        preferSize = size;
        stopCamera();
        checkStartCamera();
        checkStartAudio();

    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: ");
        isResumed = true;
        checkStartCamera();
        checkStartAudio();

    }

    private void checkStartAudio() {
        if (!CameraUtils.hasCamera(this, cameraId)) {
            Log.d(TAG, "checkStartAudio: camera not found " + cameraId);
            return;
        }
        if (!isResumed) {
            Log.d(TAG, "checkStartAudio: activity not resumed");
            return;
        }
        audioHelper.startAudio(findAudioSampleRate(cameraId));
    }

    private int findAudioSampleRate(String cameraId) {
        try {
            String debugSampleRate = SystemProperties.get("sys.awvideoin.debug_audio_sample_rate");
            if (!debugSampleRate.isBlank()) {
                final int sampleRate = Integer.parseInt(debugSampleRate);
                if (sampleRate > 0) {
                    Log.d(TAG, "findAudioSampleRate: Use debug sample rate " + sampleRate);
                    return sampleRate;
                }
            }
        } catch (Exception e) { // May parse fail
            Log.e(TAG, "findAudioSampleRate: Parse debug sample rate fail");
        }

        final List<VideoInInfo> infoList = VideoInManager.getInstance().getInfoList(this);
        for (VideoInInfo videoInInfo : infoList) {
            if (Objects.equals(videoInInfo.getCameraId(), cameraId)) {
                return videoInInfo.getAudioSampleRate();
            }
        }
        Log.e(TAG, "findAudioSampleRate: not info match camera "+cameraId);
        return -1;
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: ");
        isResumed = false;
        stopCamera();
        audioHelper.stopAudio();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        unregisterReceiver(mConnectEventReceiver);
    }


    private void stopCamera() {
        if (camera2Helper != null) {
            camera2Helper.releaseCamera();
            camera2Helper = null;
        }
    }

    /**
     * Camera交互类统一接口，用于初始化cameraHelper
     */
    @SuppressLint("MissingPermission")
    private void checkStartCamera() {
        if (camera2Helper != null && camera2Helper.isActive()) {
            Log.d(TAG, "checkStartCamera: active");
            return;
        }

        if (preferSize == null || preferSize.getWidth() <= 0 || preferSize.getHeight() <= 0) {
            Log.d(TAG, "checkStartCamera: preferSize = " + preferSize);

            return;
        }
        if (!PermissionUtils.hasPermissions(this, PERMISSIONS_REQUIRED)) {
            Log.d(TAG, "checkStartCamera: no permissions ");

            return;
        }
        if (!CameraUtils.hasCamera(this, cameraId)) {
            Log.d(TAG, "checkStartCamera: camera not found " + cameraId);
            return;
        }
        if (!isResumed) {
            Log.d(TAG, "checkStartCamera: activity not resumed");
            return;
        }
        Log.i(TAG, "checkStartCamera: open " + cameraId + " " + preferSize);

        camera2Helper = new Camera2Helper(this, textureView, cameraId, preferSize, new Camera2Helper.CameraListener() {
            @Override
            public void onPreview(final Size size) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        pixelView.setText("Size: " + size);
                    }
                });
            }
        });

    }


    /**
     * 热插拔事件类，用于处理热插拔事件逻辑（分辨率切换与拔插事件），通过广播实现
     */
    private void restartCameraWithSize(String deviceId, int width, int height) {
        if (camera2Helper != null &&
                Objects.equals(camera2Helper.getCameraId(), deviceId) &&
                camera2Helper.getPreviewSize().getWidth() == width &&
                camera2Helper.getPreviewSize().getHeight() == height
        ) {
            //配置未变化
            return;
        }

        //重新打开摄像头
        stopCamera();

        this.preferSize = new Size(width, height);
        this.cameraId = deviceId;
        Log.d(TAG, "restartCameraWithSize " + preferSize);
        checkStartCamera();
        checkStartAudio();

    }

    public class ConnectEventReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(final Context context, Intent intent) {
            if (intent.getAction().equals("android.intent.action.VIDEO_SIGNAL_CHANGE")) {
                int deviceId = intent.getIntExtra("device_id", -1);
                int width = intent.getIntExtra("width", 0);
                int height = intent.getIntExtra("height", 0);
                Log.d(TAG, String.format("onReceive android.intent.action.VIDEO_SIGNAL_CHANGE deviceId=%d (%dx%d)", deviceId, width, height));

                if (deviceId >= 0 && width > 0 && height > 0) {
                    restartCameraWithSize(String.valueOf(deviceId), width, height);
                }
                Toast.makeText(context, "Signal " + deviceId + " " + width + "x" + height, Toast.LENGTH_SHORT).show();

            } else if (intent.getAction().equals("android.intent.action.VIDEO_HOTPLUG_CHANGE")) {
                final int state = intent.getIntExtra("state", 0);
                Log.d(TAG, "onReceive android.intent.action.VIDEO_HOTPLUG_CHANGE state=" + state);
                Toast.makeText(context, "State " + state, Toast.LENGTH_SHORT).show();

                if (state == 0) {
                    finish();
                }
            }
        }
    }


    /**
     * 权限相关类，用于请求应用相关权限，通过调用Android原生接口实现
     */

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            if (!PermissionUtils.hasPermissions(grantResults)) {
                Toast.makeText(this, R.string.permission_refuse, Toast.LENGTH_LONG).show();
                finish();
            } else {
                checkStartCamera();
            }
        }
    }


}
