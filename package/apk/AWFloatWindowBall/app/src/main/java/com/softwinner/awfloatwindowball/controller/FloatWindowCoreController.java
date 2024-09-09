package com.softwinner.awfloatwindowball.controller;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.res.Configuration;

import androidx.annotation.NonNull;

import com.softwinner.awfloatwindowball.FloatWindowManager;
import com.softwinner.awfloatwindowball.listener.FloatWindowEventCallback;

public class FloatWindowCoreController {

    private Context mContext;
    private FloatButtonWindowController mFloatButtonWC;
    private FloatPanelWindowController mFloatPanelWC;
    private FloatWindowManager mFloatWindowManager;
    private AccessibilityService mAccessibilityService;

    public FloatWindowCoreController(Context context, AccessibilityService service) {
        this.mContext = context;
        this.mAccessibilityService = service;
        mFloatWindowManager = new FloatWindowManager(mContext);
        mFloatPanelWC = new FloatPanelWindowController(mContext, mFloatWindowManager);
        mFloatButtonWC = new FloatButtonWindowController(mContext, mFloatWindowManager);
    }

    public void onBackAction() {
        this.mAccessibilityService.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
    }

    public void onHomeAction() {
        this.mAccessibilityService.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME);
    }

    public void onRecentsAction() {
        this.mAccessibilityService.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS);
    }

    public void onLockScreenAction() {
        this.mAccessibilityService.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN);
    }

    public void onScreenshotAction() {
        this.mAccessibilityService.performGlobalAction(AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT);
    }

    public void onScreenOff() {
        mFloatButtonWC.clickOff();
        mFloatPanelWC.clickOff();
    }

    public void showWindow() {
        mFloatButtonWC.showWindow();
        mFloatButtonWC.setFloatWindowEventCallback(new FloatWindowEventCallback() {
            @Override
            public void onPositionUpdate(int newX, int newY) {
                mFloatPanelWC.followButtonPosition(newX, newY);
            }

            @Override
            public void onToggle(boolean open) {
                if (open) {
                    mFloatPanelWC.clickOpen();
                } else {
                    mFloatPanelWC.clickOff();
                }
            }

            @Override
            public boolean isInPanelArea(float x, float y) {
                return mFloatPanelWC.isInPanelArea(x, y);
            }

            @Override
            public int getPanelViewHeight() {
                return mFloatPanelWC.getViewHeight();
            }
        });
    }

    public void hideWindow() {
        if (mFloatPanelWC != null) {
            mFloatPanelWC.hideWindow();
        }
        if (mFloatButtonWC != null) {
            mFloatButtonWC.hideWindow();
        }
    }

    public void removeWindow() {
        if (mFloatButtonWC != null) {
            mFloatButtonWC.removeWindow();
        }
        if (mFloatPanelWC != null) {
            mFloatPanelWC.removeWindow();
        }
    }

    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        if (mFloatPanelWC != null) {
            mFloatPanelWC.onConfigurationChanged(newConfig);
        }
        if (mFloatButtonWC != null) {
            mFloatButtonWC.onConfigurationChanged(newConfig);
        }
    }
}
