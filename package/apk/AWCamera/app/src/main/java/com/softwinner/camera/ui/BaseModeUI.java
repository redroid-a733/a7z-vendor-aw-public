package com.softwinner.camera.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.Surface;
import android.view.View;

import com.softwinner.camera.utils.SoundPlayerUtil;

import static com.softwinner.camera.data.Contants.CameraCommand.TAKEPICTURE;

public class BaseModeUI {
    UIManager mUiManager;

    private View mRootView;

    boolean mIsCapture = false;
    boolean mIsCountDown = false;

    public BaseModeUI(View rootView,UIManager uiManager){
        mRootView = rootView;
        mUiManager = uiManager;
    }

    public UIManager getUiManager() {
        return mUiManager;
    }
    public Context getContext(){
        return mUiManager.getContext();
    }
    public void release() {
    }

    public void onResume() {

    }

    public void disable() {
        mIsCapture = true;
        mRootView.setEnabled(false);
    }

    public void enable() {
        mIsCapture = false;
        mRootView.setEnabled(true);
    }

    public void updateThumbnail(Bitmap bitmap) {

    }

    public void startCountDown(int time) {
        mIsCountDown = time > 0;
        getUiManager().startCountDown(time);
    }

    public void cancelCountDown() {
        mIsCountDown = false;
        getUiManager().cancelCountDown();
    }


    public void onCountDownStart() {

    }


    public void onCountDownEnd() {
        mUiManager.startCoverAnimation();
        SoundPlayerUtil.playSound(SoundPlayerUtil.TYPE_IMAGE_SOUND);
        getUiManager().sendCommand(TAKEPICTURE, null);
    }


    public void onCountDownCancel() {

    }

    public void onOrientationChanged(int orientationCompensation) {

    }
    public void setCaptureEnable(){
    }

    public Surface getPreviewSurface(){
        return null;
    }

    public void enter() {
    }

    public void onFlashStatus(boolean isFlashAvaliable) {
    }

    public void onModeChanged() {
    }
}
