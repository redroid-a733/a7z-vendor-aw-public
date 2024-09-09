package com.softwinner.awfloatwindowball.controller;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import com.softwinner.awfloatwindowball.AppConfig;
import com.softwinner.awfloatwindowball.FloatWindowStarter;
import com.softwinner.awfloatwindowball.R;
import com.softwinner.awfloatwindowball.FloatWindowManager;
import com.softwinner.awfloatwindowball.listener.DelayOnClickListener;
import com.softwinner.awfloatwindowball.listener.FloatWindowEventCallback;
import com.softwinner.awfloatwindowball.listener.FloatWindowViewStateCallback;
import com.softwinner.awfloatwindowball.model.FloatMoveEnum;
import com.softwinner.awfloatwindowball.model.FloatWindowOption;
import com.softwinner.awfloatwindowball.util.PropertyUtils;
import com.softwinner.awfloatwindowball.util.ScreenUtils;
import com.softwinner.awfloatwindowball.util.Utils;
import com.softwinner.awfloatwindowball.view.FloatButton;
import com.softwinner.awfloatwindowball.view.FloatWindow;

public class FloatButtonWindowController extends BaseFloatWindowController {

    private static final String TAG = Utils.logTag(FloatButtonWindowController.class);
    private static final String TAG_BUTTON = "button_tag";

    private FloatButton mFloatButtonView;
    private FloatWindow mWindow;
    private FloatWindowManager mFloatWindowManager;
    private FloatWindowEventCallback mFloatWindowEventCallback;
    private final Handler mMainHandler;
    private boolean isOpen = false;
    private boolean isAttach = false;

    public FloatButtonWindowController(Context context, FloatWindowManager floatWindowManager) {
        super(context);
        this.mFloatWindowManager = floatWindowManager;
        this.mMainHandler = new Handler((Looper.getMainLooper()));
        init();
    }

    @Override
    public View getView() {
        return mFloatButtonView;
    }

    private void init() {
        mFloatButtonView = (FloatButton) getLayoutInflater().inflate(R.layout.float_button, null);
        initLister();
    }

    private void initLister() {
        mFloatButtonView.setOnClickListener(new DelayOnClickListener() {
            @Override
            public void onDelayClick(View view) {
                if (!isOpen) {
                    clickOpen();
                    if (mFloatWindowEventCallback != null) {
                        mFloatWindowEventCallback.onToggle(true);
                    }
                } else {
                    clickOff();
                    if (mFloatWindowEventCallback != null) {
                        mFloatWindowEventCallback.onToggle(false);
                    }
                }
            }
        });
    }

    private void attachWindow() {
        if (!isAttach) {
            this.mFloatWindowManager.makeFloatWindow(mFloatButtonView, TAG_BUTTON,
                    FloatWindowOption.create(new FloatWindowOption.Builder()
                            .setShapeType(FloatWindowOption.SHAPE_TYPE.TYPE_BUTTON)
                            .setX(FloatWindowStarter.getFloatButtonX(mContext))
                            .setY(FloatWindowStarter.getFloatButtonY(mContext))
                            .setWidth(ScreenUtils.getDimensionPixelSize(mContext, R.dimen.float_button_size))
                            .setHeight(ScreenUtils.getDimensionPixelSize(mContext, R.dimen.float_button_size))
                            .setFloatMoveType(FloatMoveEnum.SLIDE)
                            .setShow(true)
                            .setBoundOffset(ScreenUtils.getDimensionPixelSize(mContext, R.dimen.float_button_bound_offset))
                            .setViewStateCallback(new FloatWindowViewStateCallback() {
                                @Override
                                public void onPositionUpdate(int oldX, int oldY, final int newX, final int newY) {
                                    mMainHandler.removeCallbacksAndMessages(null);
                                    mMainHandler.postDelayed(() -> {
                                        PropertyUtils.putInt(mContext, AppConfig.KEY_FLOAT_BUTTON_X, newX);
                                        PropertyUtils.putInt(mContext, AppConfig.KEY_FLOAT_BUTTON_Y, newY);
                                    }, 500);
                                    // make the panel follow button update
                                    if (mFloatWindowEventCallback != null) {
                                        mFloatWindowEventCallback.onPositionUpdate(newX, newY);
                                    }
                                }

                                @SuppressLint("LongLogTag")
                                @Override
                                public void onClickFloatOutsideArea(float x, float y) {
                                    if (mFloatWindowEventCallback != null && mFloatWindowEventCallback.isInPanelArea(x, y)) {
                                        //Log.d(TAG, "click float button inside area");
                                        return;
                                    }
                                    if (mFloatWindowEventCallback != null) {
                                        mFloatWindowEventCallback.onToggle(false);
                                    }
                                    clickOff();
                                }

                                @Override
                                public boolean isCanDrag() {
                                    return !isOpen;
                                }

                                @Override
                                public int getPanelViewHeight() {
                                    if (mFloatWindowEventCallback != null) {
                                        return mFloatWindowEventCallback.getPanelViewHeight();
                                    }
                                    return 0;
                                }

                            })
                    ));
            mWindow = this.mFloatWindowManager.getFloatWindow(TAG_BUTTON);
            isAttach = true;
        }
    }

    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        clickOff();
        Log.d(TAG,"onConfigurationChanged");
        if (mWindow != null) {
            mWindow.onConfigurationChanged(newConfig);
        }
    }

    public void showWindow() {
        attachWindow();
        if (mWindow != null) {
            mWindow.show();
        }
    }

    public void hideWindow() {
        if (mWindow != null) {
            mWindow.hide();
        }
    }

    public void removeWindow() {
        if (mWindow != null) {
            mWindow.remove();
        }
    }

    public void clickOpen() {
        mFloatButtonView.clickOpen();
        this.isOpen = true;
    }

    public void clickOff() {
        mFloatButtonView.clickOff();
        this.isOpen = false;
    }

    
    public void setFloatWindowEventCallback(FloatWindowEventCallback callback) {
        this.mFloatWindowEventCallback = callback;
    }
}
