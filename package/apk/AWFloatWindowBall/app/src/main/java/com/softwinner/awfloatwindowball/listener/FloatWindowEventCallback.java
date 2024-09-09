package com.softwinner.awfloatwindowball.listener;

public interface FloatWindowEventCallback {
    void onPositionUpdate(int newX, int newY);
    void onToggle(boolean open);
    boolean isInPanelArea(float x, float y);
    int getPanelViewHeight();
}
