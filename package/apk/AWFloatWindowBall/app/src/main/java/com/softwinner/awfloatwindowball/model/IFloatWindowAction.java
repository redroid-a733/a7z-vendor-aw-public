package com.softwinner.awfloatwindowball.model;

import android.graphics.drawable.Drawable;

public interface IFloatWindowAction {

    void onAction();
    int getActionId();
    String getActionName();
    Drawable getActionIconDrawable();
}
