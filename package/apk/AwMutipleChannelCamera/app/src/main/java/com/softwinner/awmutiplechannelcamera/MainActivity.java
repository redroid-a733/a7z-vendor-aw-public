package com.softwinner.awmutiplechannelcamera;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.util.Log;
import android.util.Pair;
import android.util.Size;
import android.view.TextureView;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

public class MainActivity extends Activity implements View.OnClickListener {

    private static final String TAG = "AWMCC-MainActivity";
    private static final int REQUEST_CODE = 10000;
    private Button btnCapture, btnVideo;
    private TextureView textureView1, textureView2;
    private Spinner spinnerCameraResolution;
    private TextView tvCameraStatus;
    private boolean isVideoing;
    private int currentPosition;

    private CameraHelper fontCamera, backCamera;
    private String cameraCountsInfo = "", frontCameraStatusInfo = "", backCameraStatusInfo = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");
        setContentView(R.layout.activity_main);

        boolean hasPermissions = Ext.hasPermissions(this);
        if (!hasPermissions) {
            ActivityCompat.requestPermissions(this, Ext.PERMISSIONS, REQUEST_CODE);
        }

        btnCapture = findViewById(R.id.btn_capture);
        btnVideo = findViewById(R.id.btn_video);
        btnCapture.setOnClickListener(this);
        btnVideo.setOnClickListener(this);

        textureView1 = findViewById(R.id.textureview1);
        textureView2 = findViewById(R.id.textureview2);
        textureView1.setTag("textureViewLeft");
        textureView2.setTag("textureViewRight");

        currentPosition = DataUtils.getResolutionIndex(this, 0);
        spinnerCameraResolution = findViewById(R.id.spinner_camera_resolution);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_resolution, ConstantUtils.resolutions);
        spinnerCameraResolution.setAdapter(adapter);
        spinnerCameraResolution.setSelection(currentPosition);
        spinnerCameraResolution.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d(TAG, "onItemSelected: pos=" + position);
                if (currentPosition != position) {
                    setResolution(position);
                    currentPosition = position;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        tvCameraStatus = findViewById(R.id.tv_camera_state);
        initCameraStatusInfo();

        restState();

        initCameras();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Log.d(TAG, "onRequestPermissionsResul: " + requestCode);
        Ext.logArray(permissions, "onRequestPermissionsResult");
        Ext.logArray(grantResults, "onRequestPermissionsResult");
        if (requestCode == REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 权限被授予
                if (fontCamera != null) {
                    fontCamera.initCamera();
                }
                if (backCamera != null) {
                    backCamera.initCamera();
                }
            } else {
                // 权限被拒绝
                Ext.toast(this, "请打开相应权限");
                finish();
            }
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        if (fontCamera != null) {
            fontCamera.destroy();
        }
        if (backCamera != null) {
            backCamera.destroy();
        }
    }

    @Override
    public void onClick(View v) {
        Log.d(TAG, "view click: " + v);
        if (v == btnCapture) {
            capture();
        } else if (v == btnVideo) {
            switchVideo();
        } else {
        }
    }

    private void initCameras() {
        try {
            Pair<Integer, Integer> pair = ConstantUtils.resolutionValues[currentPosition];
            Size size = new Size(pair.first, pair.second);
            Log.d(TAG, "defaultSize: " + pair.first + " x " + pair.second);
            String[] cameraIdList = Ext.getCameraIdList(this);
            Ext.logArray(cameraIdList, "getCameras");
            int camera0;
            int camera1;
            int cameraId1 = DataUtils.getCameraId1(this, -1);
            int cameraId2 = DataUtils.getCameraId2(this, -1);
            if (cameraId1 >= 0 && cameraId2 >= 0) {
                Log.d(TAG, "has saved cameras");
                camera0 = cameraId1;
                camera1 = cameraId2;
            } else {
                if (cameraIdList != null && cameraIdList.length >= 2) {
                    // 从cameraIdList中获取前两个camera
                    Log.d(TAG, "has sys cameras");
                    camera0 = Integer.parseInt(cameraIdList[0]);
                    camera1 = Integer.parseInt(cameraIdList[1]);
                } else {
                    Log.d(TAG, "has test cameras");
                    camera0 = -1;
                    camera1 = -1;
                }
            }
            Log.d(TAG, "initCameras camera0:" + camera0 + " camera1:" + camera1);
            fontCamera = new CameraHelper(MainActivity.this, textureView1, camera0, size);
            backCamera = new CameraHelper(MainActivity.this, textureView2, camera1, size);
            fontCamera.setOnOpenChangeListener(new CameraHelper.OnOpenChangeListener() {
                @Override
                public void onOpenChanged(int state, String desc) {
                    frontCameraStatusInfo = "，左边:" + desc;
                    updateCameraStatus();
                }
            });
            backCamera.setOnOpenChangeListener(new CameraHelper.OnOpenChangeListener() {
                @Override
                public void onOpenChanged(int state, String desc) {
                    backCameraStatusInfo = "，右边:" + desc;
                    updateCameraStatus();
                }
            });
            fontCamera.init();
            backCamera.init();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initCameraStatusInfo() {
        String[] cameraIdList = Ext.getCameraIdList(this);
        if (cameraIdList == null || cameraIdList.length == 0) {
            tvCameraStatus.setText("没有获取到摄像头");
        } else {
            String cameraInfo = "[";
            for (String cameraId : cameraIdList) {
                cameraInfo += " " + cameraId;
            }
            cameraInfo += "]";
            this.cameraCountsInfo = String.format("获取到%d个摄像头", cameraIdList.length) + "，CameraIdList为" + cameraInfo;
            updateCameraStatus();
        }
    }

    private void restState() {
        updateVideoState(false);
    }

    private void updateCameraStatus() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                String status = cameraCountsInfo + frontCameraStatusInfo + backCameraStatusInfo;
                tvCameraStatus.setText(status);
            }
        });
    }

    private void updateVideoState(boolean isVideoing) {
        Log.d(TAG, "updateVideoState: curState = " + this.isVideoing + " -->  newState = " + isVideoing);
        this.isVideoing = isVideoing;
        String stateDesc = isVideoing ? "录像中" : "录像";
        btnVideo.setText(stateDesc);
    }

    private void capture() {
        Log.d(TAG, "capture");
        fontCamera.takePic();
        backCamera.takePic();

    }

    private void switchVideo() {
        Log.d(TAG, "switchVideo: curState = " + this.isVideoing + " -->  willState = " + !isVideoing);
        if (isVideoing) {
            fontCamera.stopRecorder();
            backCamera.stopRecorder();
        } else {
            fontCamera.startRecorder();
            backCamera.startRecorder();
        }
        this.isVideoing = !this.isVideoing;
        updateVideoState(this.isVideoing);
    }

    private void setResolution(int position) {
        Pair resolutionValue = ConstantUtils.resolutionValues[position];
        Log.d(TAG, "setResolution: " + resolutionValue);
        if (fontCamera != null) {
            fontCamera.setResolution(resolutionValue);
        }
        if (backCamera != null) {
            backCamera.setResolution(resolutionValue);
        }
    }
}