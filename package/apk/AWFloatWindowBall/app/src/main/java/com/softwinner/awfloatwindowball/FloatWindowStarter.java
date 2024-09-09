package com.softwinner.awfloatwindowball;

import android.content.Context;
import android.content.Intent;

import com.softwinner.awfloatwindowball.util.PropertyUtils;
import com.softwinner.awfloatwindowball.util.ScreenUtils;

public class FloatWindowStarter {

    private FloatWindowStarter() {}

    public static void setEnableFloatWindow(Context context, boolean isEnable) {
        Intent intent = new Intent(context, FloatWindowCoreService.class);
        if (isEnable) {
            intent.setAction(FloatWindowCoreService.Action.ACTION_SHOW_FLOATING_WINDOW_BALL);
        } else {
            intent.setAction(FloatWindowCoreService.Action.ACTION_HIDE_FLOATING_WINDOW_BALL);
        }
        context.startService(intent);
    }

    public static int getFloatButtonX(Context context) {
        return PropertyUtils.getInt(context, AppConfig.KEY_FLOAT_BUTTON_X,
                ScreenUtils.getButtonDefaultPosX(context));
    }

    public static int getFloatButtonY(Context context) {
        return PropertyUtils.getInt(context, AppConfig.KEY_FLOAT_BUTTON_Y,
                ScreenUtils.getButtonDefaultPosY(context));
    }

}
