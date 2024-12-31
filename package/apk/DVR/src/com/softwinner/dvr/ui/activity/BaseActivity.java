package com.softwinner.dvr.ui.activity;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;

import com.softwinner.dvr.common.DVRApplication;
import android.support.v7.widget.Toolbar;

import android.view.View;
import com.softwinner.dvr.R;
/**
 * Created by aw on 20-10-24.
 */

public class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DVRApplication.getInstance().addActivity(this);
    }


    protected void detectSupportToolBar(){
        Toolbar toolbar = findViewById(R.id.toolbar);
        if(toolbar == null){
            return;
        }
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        DVRApplication.getInstance().removeActivity(this);
        super.onDestroy();
    }
}
