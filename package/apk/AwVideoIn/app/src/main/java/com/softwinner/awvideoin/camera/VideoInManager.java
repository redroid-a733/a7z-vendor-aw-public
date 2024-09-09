package com.softwinner.awvideoin.camera;

import android.content.Context;
import android.os.Build;
import android.view.ContextThemeWrapper;
import android.widget.Toast;

import androidx.annotation.RequiresApi;

import com.softwinner.awvideoin.CameraActivity;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class VideoInManager {


    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public List<VideoInInfo> getInfoList(Context context) {
        final String[] cameraIdList = CameraUtils.getCameraIdList(context);
        if (cameraIdList.length == 0) {
            return Collections.emptyList();
        }
        List<VideoInInfo> list = new ArrayList<>();
        final VideoInInfo dpInInfo = VideoInInfoPropParser.dpInInfo();
        if (dpInInfo != null && CameraUtils.hasCamera(context, dpInInfo.getCameraId())) {
            list.add(dpInInfo);
        }
        final VideoInInfo hdmiInInfo = VideoInInfoPropParser.hdmiInInfo();
        if (hdmiInInfo != null && CameraUtils.hasCamera(context, hdmiInInfo.getCameraId())) {
            list.add(hdmiInInfo);
        }

        return list;
    }

    private VideoInManager() {
    }

    public static VideoInManager getInstance() {
        return InstanceHolder.instance;
    }


    private static class InstanceHolder {
        private static final VideoInManager instance = new VideoInManager();

    }
}
