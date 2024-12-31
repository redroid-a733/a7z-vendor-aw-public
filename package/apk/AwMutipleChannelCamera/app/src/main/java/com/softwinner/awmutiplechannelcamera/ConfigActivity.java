package com.softwinner.awmutiplechannelcamera;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

public class ConfigActivity extends Activity {
    private static final String TAG = "AWMCC-SplashActivity";
    private Spinner spinnerCameraResolution;
    private TextView tvDefaultResolution;
    private Button btnConfigured;
    private EditText etCameraId1, etCameraId2;
    private int resolutionIndex;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config);

        spinnerCameraResolution = findViewById(R.id.spinner_camera_resolution);
        tvDefaultResolution = findViewById(R.id.tv_default_resolution);
        btnConfigured = findViewById(R.id.btn_configured);
        etCameraId1 = findViewById(R.id.et_camera_id1);
        etCameraId2 = findViewById(R.id.et_camera_id2);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_resolution, ConstantUtils.resolutions);
        spinnerCameraResolution.setAdapter(adapter);
        onResolutionIndexChanged(DataUtils.getResolutionIndex(this, 0), false);
        Log.d(TAG, "resolutionIndex:" + resolutionIndex);
        spinnerCameraResolution.setSelection(resolutionIndex);
        spinnerCameraResolution.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d(TAG, "onItemSelected: pos=" + position);
                onResolutionIndexChanged(position, true);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        btnConfigured.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ConfigActivity.this, MainActivity.class));
            }
        });

        int cameraId1 = DataUtils.getCameraId1(this, -1);
        int cameraId2 = DataUtils.getCameraId2(this, -1);
        Log.d(TAG, "CameraIds: [" + cameraId1 + " " + cameraId2 + "]");
        if (cameraId1 >= 0) {
            etCameraId1.setText(String.valueOf(cameraId1));
        }
        if (cameraId2 >= 0) {
            etCameraId2.setText(String.valueOf(cameraId2));
        }
        etCameraId1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    Log.d(TAG, "etCameraId1 afterTextChanged: " + s.toString());
                    int cameraId1 = Integer.parseInt(s.toString());
                    DataUtils.saveCameraId1(ConfigActivity.this, cameraId1);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        etCameraId2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    Log.d(TAG, "etCameraId2 afterTextChanged: " + s.toString());
                    int cameraId2 = Integer.parseInt(s.toString());
                    DataUtils.saveCameraId2(ConfigActivity.this, cameraId2);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void onResolutionIndexChanged(int index, boolean saved) {
        if (saved) {
            DataUtils.saveResolutionIndex(this, index);
        }
        resolutionIndex = index;
        tvDefaultResolution.setText(getString(R.string.text_default_resolution, ConstantUtils.resolutions[index]));
    }
}
