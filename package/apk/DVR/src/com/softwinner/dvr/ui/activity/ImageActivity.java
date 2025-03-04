package com.softwinner.dvr.ui.activity;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.Window;
import android.view.WindowManager;

import com.github.chrisbanes.photoview.PhotoView;
import com.softwinner.dvr.R;
import com.softwinner.dvr.util.Logger;
import com.nostra13.universalimageloader.core.ImageLoader;

public class ImageActivity extends BaseActivity {
    private static final String TAG = "ImageActivity";

    PhotoView mPicturePV;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager
                .LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_image);
        mPicturePV = (PhotoView) findViewById(R.id.picturePV);

        String path = getIntent().getExtras().getString("path");
        Logger.d(TAG, "path:" + path);
        if (path != null) {
            ImageLoader.getInstance().displayImage("file://" + path, mPicturePV);
        }
    }
}
