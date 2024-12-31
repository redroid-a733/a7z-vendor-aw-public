package com.softwinner.testad;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.softwinner.AdManager;

public class TestActivity extends Activity implements View.OnClickListener {

    private static final String TAG = "MainActivity";
    private static final String PATH_BOOT_LOGO = "/storage/emulated/0/Download/bootlogo.png";
    private static final String PATH_BOOT_ANIM = "/storage/emulated/0/Download/bootanimation.zip";

    private Button btnReplaceLogo, btnReplaceAnim;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LogUtils.d(TAG, "onCreate");
        setContentView(R.layout.activity_test);

        btnReplaceLogo = findViewById(R.id.btn_replace_logo);
        btnReplaceAnim = findViewById(R.id.btn_replace_anim);
        btnReplaceLogo.setOnClickListener(this);
        btnReplaceAnim.setOnClickListener(this);
    }


    @Override
    public void onClick(View v) {
        LogUtils.d(TAG, "onViewClick: " + v);
        if (v == btnReplaceLogo) {
            replaceLogo();
        } else if (v == btnReplaceAnim) {
            replaceAnim();
        } else {

        }
    }

    private void replaceLogo() {
        LogUtils.d(TAG, "replaceLogo:" + PATH_BOOT_LOGO);
        AdManager.setBootLogo(PATH_BOOT_LOGO);
    }

    private void replaceAnim() {
        LogUtils.d(TAG, "replaceAnim:" + PATH_BOOT_ANIM);
        AdManager.setBootAnimation(PATH_BOOT_ANIM);
    }
}