package com.softwinner.awfloatwindowball.util;

import android.content.Context;
import android.graphics.PointF;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import com.softwinner.awfloatwindowball.AWFloatWindowBallApp;
import com.softwinner.awfloatwindowball.R;

public class ScreenUtils {

    public static int getScreenWidth(Context context) {
        WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics outMetrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(outMetrics);
        return outMetrics.widthPixels;
    }

    public static int getScreenHeight(Context context) {
        WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics outMetrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(outMetrics);
        return outMetrics.heightPixels;
    }

    public static int getButtonDefaultPosX(Context context) {
        return getScreenWidth(context) - getDimensionPixelSize(context, R.dimen.float_button_bound_offset)
                - getDimensionPixelSize(context, R.dimen.float_button_size);
    }

    public static int getButtonDefaultPosY(Context context) {
        return (int) (getScreenHeight(context) * 0.6);
    }

    public static boolean isScreenWidthGreaterHeight(Context context) {
        return getScreenWidth(context) > getScreenHeight(context);
    }

    public static boolean isScreenTop(Context context, int y) {
        int halfLength = 0;
        if ((isScreenWidthGreaterHeight(context) && !AWFloatWindowBallApp.isPortrait()) ||
                (!isScreenWidthGreaterHeight(context) && AWFloatWindowBallApp.isPortrait())) {
            halfLength = getScreenHeight(context) / 2;
        } else {
            halfLength = getScreenWidth(context) / 2;
        }
        return y <= halfLength;
    }

    public static boolean isScreenLeft(Context context, int x) {
        int halfLength = 0;
        if ((isScreenWidthGreaterHeight(context) && !AWFloatWindowBallApp.isPortrait()) ||
                (!isScreenWidthGreaterHeight(context) && AWFloatWindowBallApp.isPortrait())) {
                halfLength = getScreenWidth(context) / 2;
        } else {
            halfLength = getScreenHeight(context) / 2;
        }
        return x <= halfLength;
    }

    public static float getDistanceBetween2Points(PointF pointOne, PointF pointTwo) {
        return (float) Math.sqrt(Math.pow(pointOne.y - pointTwo.y, 2) + Math.pow(pointOne.x - pointTwo.x, 2));
    }

    public static int dip2px(Context context, float dipValue) {
        final float scale = context.getResources().getDisplayMetrics().density;
        return (int) (dipValue * scale + 0.5f);
    }

    public static int getDimensionPixelSize(Context context, int id) {
        return context.getResources().getDimensionPixelSize(id);
    }

}
