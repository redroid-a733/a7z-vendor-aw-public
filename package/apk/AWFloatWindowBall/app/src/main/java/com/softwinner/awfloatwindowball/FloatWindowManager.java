package com.softwinner.awfloatwindowball;

import android.content.Context;
import android.view.View;

import com.softwinner.awfloatwindowball.model.FloatWindowOption;
import com.softwinner.awfloatwindowball.view.FloatWindow;

import java.util.HashMap;

public class FloatWindowManager {

    private Context mContext;
    private HashMap<String, FloatWindow> mMapping;

    public FloatWindowManager(Context context) {
        this.mContext = context.getApplicationContext();
    }

    private void ensureInitMapping() {
        if (mMapping == null) {
            mMapping = new HashMap<>();
        }
    }

    public void makeFloatWindow(View view, String tag, FloatWindowOption option) {
        ensureInitMapping();
        FloatWindow floatWindow = new FloatWindow(mContext, tag, view, option);
        mMapping.put(tag, floatWindow);
    }

    public FloatWindow getFloatWindow(String tag) {
        ensureInitMapping();
        return mMapping.get(tag);
    }
}
