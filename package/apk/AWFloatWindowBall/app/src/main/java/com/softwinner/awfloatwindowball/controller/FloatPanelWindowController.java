package com.softwinner.awfloatwindowball.controller;

import android.content.Context;
import android.content.res.Configuration;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.softwinner.awfloatwindowball.AppConfig;
import com.softwinner.awfloatwindowball.FloatWindowManager;
import com.softwinner.awfloatwindowball.FloatWindowSetting;
import com.softwinner.awfloatwindowball.R;
import com.softwinner.awfloatwindowball.listener.DelayOnClickListener;
import com.softwinner.awfloatwindowball.model.FloatMoveEnum;
import com.softwinner.awfloatwindowball.model.FloatWindowOption;
import com.softwinner.awfloatwindowball.model.IFloatWindowAction;
import com.softwinner.awfloatwindowball.util.PropertyUtils;
import com.softwinner.awfloatwindowball.util.ScreenUtils;
import com.softwinner.awfloatwindowball.util.Utils;
import com.softwinner.awfloatwindowball.view.FloatActionButton;
import com.softwinner.awfloatwindowball.view.FloatPanel;
import com.softwinner.awfloatwindowball.view.FloatWindow;

import java.util.HashMap;
import java.util.Map;

public class FloatPanelWindowController extends BaseFloatWindowController {

    private static final String TAG = Utils.logTag(FloatPanelWindowController.class);
    private static final String TAG_PANEL = "panel_tag";
    private FloatWindowManager mFloatWindowManager;
    private FloatPanel mFloatPanelView;
    private FloatWindow mWindow;
    private View mFloatPanelRootView;

    public FloatPanelWindowController(Context context, FloatWindowManager floatWindowManager) {
        super(context);
        this.mFloatWindowManager = floatWindowManager;
        init();
    }

    private void init() {
        mFloatPanelRootView =  getLayoutInflater().inflate(R.layout.float_panel, null);
        mFloatPanelView = mFloatPanelRootView.findViewById(R.id.float_panel);
        mFloatPanelView.setOrientation(PropertyUtils.getBoolean(mContext, AppConfig.KEY_FLOAT_WINDOW_IS_LEFT, false));
        addActionButton();
        attachWindow();
        initLister();
    }

    private void initLister() {
        mFloatPanelView.setOnTogglePanelListener(open -> {
            if (open) {
                showWindow();
            } else {
                hideWindow();
            }
        });
    }

    public int getViewHeight() {
        return ScreenUtils.getDimensionPixelSize(mContext, R.dimen.float_panel_height);
    }

    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        clickOff();
    }

    private void addActionButton() {
        HashMap<Integer, IFloatWindowAction> actions = FloatWindowSetting.getInstance().getCurrentActions();
        for (final Map.Entry<Integer, IFloatWindowAction> entry : actions.entrySet()) {
            FloatActionButton actionView = new FloatActionButton(getApplicationContext());
            int iconSize = ScreenUtils.getDimensionPixelSize(mContext, R.dimen.float_action_size);
            int iconPadding = ScreenUtils.getDimensionPixelSize(mContext, R.dimen.float_action_padding);
            FrameLayout.LayoutParams params = new FloatPanel.LayoutParams(iconSize, iconSize);
            params.gravity = Gravity.CENTER;
            actionView.setScaleType(ImageView.ScaleType.CENTER);
            actionView.setPadding(iconPadding, iconPadding, iconPadding, iconPadding);
            actionView.setImageDrawable(entry.getValue().getActionIconDrawable());
            actionView.setBackground(mContext.getResources().getDrawable(R.drawable.float_button_bg));
            actionView.setOnClickListener(new DelayOnClickListener() {
                @Override
                public void onDelayClick(View view) {
                    entry.getValue().onAction();
                }
            });
            actionView.setVisibility(View.GONE);
            mFloatPanelView.addView(actionView, params);
        }
    }

    private void attachWindow() {
        this.mFloatWindowManager.makeFloatWindow(mFloatPanelRootView, TAG_PANEL,
                FloatWindowOption.create(new FloatWindowOption.Builder()
                        .setShapeType(FloatWindowOption.SHAPE_TYPE.TYPE_PANEL)
                        .setShow(false)
                        .setFloatMoveType(FloatMoveEnum.INACTIVE)));
        mWindow = mFloatWindowManager.getFloatWindow(TAG_PANEL);
    }

    public void followButtonPosition(int buttonX, int buttonY) {
        boolean isLeft = ScreenUtils.isScreenLeft(getApplicationContext(), buttonX);
        mFloatPanelView.setOrientation(isLeft);
        PropertyUtils.putBoolean(mContext, AppConfig.KEY_FLOAT_WINDOW_IS_LEFT, isLeft);
        FloatWindow panelWindow = mFloatWindowManager.getFloatWindow(TAG_PANEL);
        int[] result = mFloatPanelView.followButtonPosition(buttonX, buttonY);
        int fixX = result[0];
        int fixY = result[1];
        panelWindow.updateXY(fixX, fixY);
        PropertyUtils.putInt(mContext, AppConfig.KEY_FLOAT_PANEL_X, fixX);
        PropertyUtils.putInt(mContext, AppConfig.KEY_FLOAT_PANEL_Y, fixY);
    }

    @Override
    public View getView() {
        return mFloatPanelRootView;
    }

    public void showWindow() {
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
        mFloatPanelView.clickOpen();
    }

    public void clickOff() {
        mFloatPanelView.clickOff();
    }

    public boolean isInPanelArea(float x, float y) {
        int[] areaPoint = new int[2];
        View panelView = getView();
        panelView.getLocationOnScreen(areaPoint);
        int panelX = areaPoint[0];
        int panelY = areaPoint[1];
        int panelRightBound = panelView.getRight() + areaPoint[0];
        int panelBottomBound = panelView.getBottom() + areaPoint[1];
        return (x >= panelX && x <= panelRightBound) && (y >= panelY && y <= panelBottomBound);
    }
}
