package com.softwinner.awfloatwindowball.controller;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

public abstract class BaseFloatWindowController {

    protected Context mContext;
    protected LayoutInflater mInflater;

    public BaseFloatWindowController(Context context) {
        this.mContext = context;
    }

    protected Context getApplicationContext() {
        return this.mContext.getApplicationContext();
    }

    protected LayoutInflater getLayoutInflater() {
        if (mInflater == null) {
            mInflater = LayoutInflater.from(getApplicationContext());
        }
        return mInflater;
    }

    public abstract View getView();
}
