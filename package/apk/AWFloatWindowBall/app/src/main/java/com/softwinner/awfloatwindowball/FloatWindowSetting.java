package com.softwinner.awfloatwindowball;

import com.softwinner.awfloatwindowball.model.IFloatWindowAction;
import com.softwinner.awfloatwindowball.model.action.BackAction;
import com.softwinner.awfloatwindowball.model.action.HomeAction;
import com.softwinner.awfloatwindowball.model.action.RecentsAction;
import com.softwinner.awfloatwindowball.model.action.LockScreenAction;
import com.softwinner.awfloatwindowball.model.action.ScreenshotAction;

import java.util.HashMap;
import java.util.LinkedHashMap;

public class FloatWindowSetting {

    private static LinkedHashMap<Integer, IFloatWindowAction> actionMap;

    static {
        actionMap = new LinkedHashMap<>();
        BackAction backAction = new BackAction();
        HomeAction homeAction = new HomeAction();
        RecentsAction recentsAction = new RecentsAction();
        LockScreenAction lockScreenAction = new LockScreenAction();
        ScreenshotAction screenshotAction = new ScreenshotAction();
        actionMap.put(backAction.getActionId(), backAction);
        actionMap.put(homeAction.getActionId(), homeAction);
        actionMap.put(recentsAction.getActionId(), recentsAction);
        actionMap.put(lockScreenAction.getActionId(), lockScreenAction);
        actionMap.put(screenshotAction.getActionId(), screenshotAction);
    }

    private static final class SingleHolder {
        private static final FloatWindowSetting INSTANCE = new FloatWindowSetting();
    }

    public static FloatWindowSetting getInstance() {
        return SingleHolder.INSTANCE;
    }

    public HashMap<Integer, IFloatWindowAction> getCurrentActions() {
        return actionMap;
    }
}
