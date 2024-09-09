package com.softwinner.awfloatwindowball.listener;

public interface FloatWindowViewStateCallback {

    void onPositionUpdate(int oldX, int oldY, int newX, int newY);
    void onClickFloatOutsideArea(float x, float y);
    boolean isCanDrag();
    int getPanelViewHeight();
}
