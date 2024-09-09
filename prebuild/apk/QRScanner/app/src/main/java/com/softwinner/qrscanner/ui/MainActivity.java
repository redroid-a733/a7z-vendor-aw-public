package com.softwinner.qrscanner.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.TextureView;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;


import androidx.appcompat.app.AppCompatActivity;

import com.softwinner.qrscanner.R;
import com.softwinner.qrscanner.controller.QRController;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private QRController mQRController = null;
    private static final int PERMISSION_REQUEST_CODE = 999;
    private PackageInfo mPackageInfo = null;
    private Button mPermissionBtn = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setShowWhenLocked(true);
        setContentView(R.layout.activity_main);
        setShowWhenLocked(true);
        mPermissionBtn = findViewById(R.id.grant_permission);

        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            mPermissionBtn.setVisibility(View.VISIBLE);
            mPermissionBtn.setOnClickListener(v -> {
                checkPermission();
            });
        } else {
            initView();
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        Log.w(TAG, "event: " +  event);
        if (event.getKeyCode() == KeyEvent.KEYCODE_BACK
                && event.getAction() == KeyEvent.ACTION_UP) {
            finish();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    public void initView() {
        mPermissionBtn.setVisibility(View.GONE);
        ImageView imageView = findViewById(R.id.scan_line);
        TextureView textureView = findViewById(R.id.text);
        Button openFlash = findViewById(R.id.open_flash);
        mQRController = new QRController(this, textureView, imageView);
        if (mQRController.hasFlash()) {
            openFlash.setVisibility(View.VISIBLE);
            openFlash.setOnClickListener(v -> {
                openFlash.setText(mQRController.turnLightOnOrOff()
                        ? getString(R.string.qr_code_close_flash)
                        : getString(R.string.qr_code_open_flash));
                ;
            });
        }
    }

    @Override
    protected void onResume() {


        if (mQRController != null) mQRController.reopenCamera();
        super.onResume();
    }

    @Override
    protected void onPause() {
        if (mQRController != null) mQRController.closeCamera();
        super.onPause();
    }

    private boolean requestPermission() {
        boolean hasGranted = true;
        if (mPackageInfo.requestedPermissions != null) {
            for (String permission : mPackageInfo.requestedPermissions) {
                Log.v(TAG, "Checking permissions for: " + permission);
                if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                    hasGranted = false;
                    break;
                }
            }
        }
        return hasGranted;
    }

    private void checkPermission() {
        try {
            mPackageInfo = getPackageManager().getPackageInfo(
                    getApplicationInfo().packageName, PackageManager.GET_PERMISSIONS);
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Unable to load package's permissions", e);
            e.printStackTrace();
        }
        requestPermissions(mPackageInfo.requestedPermissions,
                PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String permissions[], int[] grantResults) {
        if (grantResults.length == 0) {
            finish();
            return;
        }
        if (requestCode == PERMISSION_REQUEST_CODE && permissions.length == grantResults.length) {
            for (int item : grantResults) {
                if (item != PackageManager.PERMISSION_GRANTED) {
                    Log.w(TAG, "granted permission failed!");
                    finish();
                    return;
                }
            }
            initView();
        }
    }
}
