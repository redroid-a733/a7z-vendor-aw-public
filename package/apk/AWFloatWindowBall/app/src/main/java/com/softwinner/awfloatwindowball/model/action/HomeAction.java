package com.softwinner.awfloatwindowball.model.action;

import android.graphics.drawable.Drawable;

import com.softwinner.awfloatwindowball.AWFloatWindowBallApp;
import com.softwinner.awfloatwindowball.AppConfig;
import com.softwinner.awfloatwindowball.R;
import com.softwinner.awfloatwindowball.model.IFloatWindowAction;
import com.softwinner.awfloatwindowball.util.AppBroadcastManager;

public class HomeAction implements IFloatWindowAction {

    @Override
    public void onAction() {
        AppBroadcastManager.sendBroadcast(AWFloatWindowBallApp.getAppContext(), AppConfig.Action.ACTION_HOME);
    }

    @Override
    public int getActionId() {
        return 1;
    }

    @Override
    public String getActionName() {
        return "HOME";
    }

    @Override
    public Drawable getActionIconDrawable() {
        return AWFloatWindowBallApp.getAppResources().getDrawable(R.drawable.ic_action_home);
    }
}
