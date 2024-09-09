package com.softwinner.awfloatwindowball.listener;

import android.view.View;

public abstract class DelayOnClickListener implements View.OnClickListener {

    private static final int DELAY_TIME = 300;
    private long mLastClickTime;

    @Override
    public final void onClick(View view) {
        if (System.currentTimeMillis() - mLastClickTime < DELAY_TIME) {
            return;
        }
        onDelayClick(view);
        this.mLastClickTime = System.currentTimeMillis();
    }

    public abstract void onDelayClick(View view);
}
