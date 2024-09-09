package com.softwinner.qrscanner.controller;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.hardware.Camera;
import android.hardware.camera2.CameraCharacteristics;
import android.util.Log;
import android.view.TextureView;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.Toast;

import com.softwinner.qrscanner.R;
import com.softwinner.qrscanner.manager.FlashManager;
import com.softwinner.qrscanner.manager.QRManager;
import com.softwinner.qrscanner.model.ResultModel;
import com.softwinner.qrscanner.ui.ShowResult;
import com.softwinner.qrscanner.util.CameraHelper;

import static com.softwinner.qrscanner.ui.ShowResult.SHOW_RESULT_DATA;

/**
 * Created by
 *
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/9/8 14:17
 */
public class QRController  implements QRManager.Callback {
    private static final String TAG = "QRController";
    private TextureView mTextureView = null;
    private CameraHelper mCameraHelper = null;
    private QRManager mQRManager = null;
    private FlashManager mFlashManager = null;
    private Context mContext = null;
    public QRController(Context context, TextureView textureView, ImageView imageView) {
        mContext = context;
        initView(imageView, textureView);
        initData();
    }

    public boolean turnLightOnOrOff() {
        return mCameraHelper != null && mCameraHelper.turnLightOnOrOff();
    }

    public boolean hasFlash() {
        return mFlashManager != null && mFlashManager.hasFlash();
    }

    public void reopenCamera() {
        mCameraHelper.reopenCamera();
    }

    public void closeCamera() {
        mCameraHelper.closePreviewSession();
    }

    private void initView(ImageView imageView, TextureView textureView) {
        mTextureView = textureView;
        TranslateAnimation mAnimation = new TranslateAnimation(
                TranslateAnimation.ABSOLUTE, 0f,
                TranslateAnimation.ABSOLUTE,0f,
                TranslateAnimation.RELATIVE_TO_PARENT, 0f,
                TranslateAnimation.RELATIVE_TO_PARENT, 0.9f);
        mAnimation.setDuration(1500);
        mAnimation.setRepeatCount(-1);
        mAnimation.setRepeatMode(Animation. RESTART);
        mAnimation.setInterpolator(new LinearInterpolator());
        imageView.setAnimation(mAnimation);
    }

    private boolean checkHasBackCamera() {
        boolean hasBackCamera = false;
        int cameraNum = Camera.getNumberOfCameras();
        Log.w(TAG, "cameraNum: " + cameraNum);
        if (cameraNum == 0) {
            Toast.makeText(mContext, R.string.qr_code_no_camera, Toast.LENGTH_LONG).show();
        } else {
            Camera.CameraInfo info = new Camera.CameraInfo();
            for (int i = 0; i < cameraNum; i++) {
                Camera.getCameraInfo(i, info);
                if (Camera.CameraInfo.CAMERA_FACING_BACK == info.facing) {
                    hasBackCamera = true;
                    break;
                }
            }
        }
        return hasBackCamera;
    }

    public void initData() {
        mQRManager = new QRManager(mContext);
        mQRManager.setCallback(this);
        mFlashManager = new FlashManager(mContext);
        mCameraHelper = new CameraHelper((Activity) mContext, mTextureView);
        mCameraHelper.setCamera(checkHasBackCamera() ? CameraCharacteristics.LENS_FACING_BACK : CameraCharacteristics.LENS_FACING_FRONT);
        mCameraHelper.setCallback(mQRManager);
    }

    @Override
    public void parseSuccess(ResultModel resultModel) {
        Intent intent = new Intent(mContext, ShowResult.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(SHOW_RESULT_DATA, resultModel);
        mContext.startActivity(intent);
    }
}
