package com.softwinner.dvr.ui.activity;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;

import com.softwinner.dvr.common.DVRApplication;

/**
 * Created by aw on 20-10-24.
 */

public class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DVRApplication.getInstance().addActivity(this);
    }

    @Override
    protected void onDestroy() {
        DVRApplication.getInstance().removeActivity(this);
        super.onDestroy();
    }
}
