package com.softwinner.dvr.common;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Created by aw on 20-10-23.
 */

public final class DVRPreference {
    private SharedPreferences mPreferences;
    private SharedPreferences.Editor mEditor;
    private static DVRPreference sInstance;
    private final String NAME = "dvr";

    public static final int DVR_TYPE_SINGLE_CAMERA = 0;
    public static final int DVR_TYPE_TWO_CAMERA = 1;
    public static final int DVR_TYPE_FOUR_CAMERA = 2;
    public static final int DVR_TYPE_SIX_CAMERA = 3;
    public static final int DVR_TYPE_TWO_TO_ONE = 4;
    public static final int DVR_TYPE_FOUR_TO_ONE = 5;
    public static final int DVR_TYPE_SIX_TO_ONE = 6;
    public static final int DVR_TYPE_CSI_360 = 7;
    public static final int DVR_TYPE_CSI_GPU_COMPOSE = 8;


    public static final int DVR_PREVIEW_720P_25FPS = 0;
    public static final int DVR_PREVIEW_720P_30FPS = 1;
    public static final int DVR_PREVIEW_1080P_25FPS = 2;
    public static final int DVR_PREVIEW_1080P_30FPS = 3;
    public static final int DVR_PREVIEW_1440x576_PAL = 4;
    public static final int DVR_PREVIEW_1440x480_NTSC = 5;
    public static final int DVR_PREVIEW_TD104_PAL = 6;
    public static final int DVR_PREVIEW_TD104_NTSC = 7;
    public static final int DVR_PREVIEW_UVC_640x480P_25FPS = 8;
    public static final int DVR_PREVIEW_UVC_640x480P_30FPS = 9;

//    public static final int DVR_TYPE_SINGLE_CAMERA = 0;
//    public static final int DVR_TYPE_TWO_CAMERA = 1;
//    public static final int DVR_TYPE_FOUR_CVBS = 2;
//    public static final int DVR_TYPE_FOUR_CSI = 3;
//    public static final int DVR_TYPE_CVBS_FOUR_TO_ONE = 4;
//    public static final int DVR_TYPE_CSI_FOUR_TO_ONE = 5;
//    public static final int DVR_TYPE_CSI_TWO_TWO = 6;
//    public static final int DVR_TYPE_CSI_FOUR_AW360 = 8;

    public static final int RECORD_FORMAT_H264_TS = 0;
    public static final int RECORD_FORMAT_H265_TS = 1;
    public static final int RECORD_FORMAT_H264_MP4 = 2;
    public static final int RECORD_FORMAT_H265_MP4 = 3;

    private final String KEY_DVR_TYPE = "dvr_type";

    private final String KEY_DVR_PREVIEW_TYPE = "dvr_preview_size";

    private final String KEY_FIRST_START = "first_start";

    private final String KEY_FRONT_CAMERA_ID = "front_id";
    private final String KEY_REVERSE_CAMERA_ID = "reverse_id";
    private final String KEY_LEFT_CAMERA_ID = "left_id";
    private final String KEY_RIGHT_CAMERA_ID = "right_id";
    private final String KEY_INNER_CAMERA_ID = "inner_id";
    private final String KEY_BOTTOM_CAMERA_ID = "bottom_id";

    private final String KEY_FRONT_CAMERA_RECODE_SIZE = "front_recode_size";
    private final String KEY_REVERSE_CAMERA_RECODE_SIZE = "reverse_recode_size";
    private final String KEY_LEFT_CAMERA_RECODE_SIZE = "left_recode_size";
    private final String KEY_RIGHT_CAMERA_RECODE_SIZE = "right_recode_size";
    private final String KEY_INNER_CAMERA_RECODE_SIZE = "inner_recode_size";
    private final String KEY_UNDER_CAMERA_RECODE_SIZE = "under_recode_size";

    private final String KEY_RECORD_DURATION = "record_duration";

    private final String KEY_RECORD_FORMAT = "record_format";

    private final String KEY_MIRROR = "mirror";

    private final String KEY_WATERMARKE_STRING = "watermark";

    private final String KEY_RECORD_MUTE = "record_mute";

    private final String KEY_WATER_MARK = "water_mark";

    private final String KEY_AUTO_START = "auto_start";

    private final String KEY_BACKSTAGE_RECORD = "backstage_record";
    private final String KEY_PRE_ALLOCATION = "pre_allocation";

    private final String KEY_TIME_LAPSE = "time_lapse";
    private final String KEY_DOUBLE_STREAM = "double_stream";
    private final String KEY_SUB_STREAM = "sub_stream";
    private final String KEY_GPS_SPEED = "gps_speed";
    private final String KEY_FRAME_RATE = "frame_rate";
    private final int DEFAULT_RECORD_DURATION = 3 * 60 * 1000;

    private final String KEY_RECORD_PATH = "record_path";

    // private final String DEFAULT_RECORD_PATH = "/storage/emulated/0";
    private final String DEFAULT_RECORD_PATH = "/sdcard";
    // private final String DEFAULT_RECORD_PATH = "/data/media/0";

    private final String FRONT_VIDEO_PATH = "/DVR/front/";
    private final String REVERSE_VIDEO_PATH = "/DVR/reverse/";
    private final String RIGHT_VIDEO_PATH = "/DVR/right/";
    private final String LEFT_VIDEO_PATH = "/DVR/left/";
    private final String LOCK_VIDEO_PATH = "/DVR/lock/";
    private final String PHOTO_PATH = "/DVR/photo/";
    private final String INNER_VIDEO_PATH = "/DVR/inner/";
    private final String UNDER_VIDEO_PATH = "/DVR/under/";

    private DVRPreference(Context context) {
        mPreferences = context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
        mEditor = mPreferences.edit();
    }

    public static DVRPreference getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new DVRPreference(context.getApplicationContext());
        }
        return sInstance;
    }

    public void clear(){
        if (mPreferences == null) {
            return;
        }
        mEditor.clear();
        mEditor.commit();
    }


    public boolean isFirstStart() {
        if (mPreferences == null) {
            return true;
        }
        return mPreferences.getBoolean(KEY_FIRST_START, true);
    }

    public void setFirstStart(boolean isFirstStart) {
        if (mPreferences == null) {
            return;
        }
        mEditor.putBoolean(KEY_FIRST_START, isFirstStart);
        mEditor.commit();
    }

    public void setDVRType(int type) {
        if (mPreferences == null) {
            return;
        }
        mEditor.putInt(KEY_DVR_TYPE, type);
        mEditor.commit();
    }

    public int getDVRType() {
        if (mPreferences == null) {
            return 0;
        }
        return mPreferences.getInt(KEY_DVR_TYPE, 0);
    }

    public void setDVRPreviewType(int type) {
        if (mPreferences == null) {
            return;
        }
        mEditor.putInt(KEY_DVR_PREVIEW_TYPE, type);
        mEditor.commit();
    }

    public int getDVRPreviewType() {
        if (mPreferences == null) {
            return 0;
        }
        return mPreferences.getInt(KEY_DVR_PREVIEW_TYPE, 0);
    }

    public int getFrontCameraId() {
        if (mPreferences == null) {
            return 0;
        }
        return mPreferences.getInt(KEY_FRONT_CAMERA_ID, 0);
    }

    public void setFrontCameraId(int cameraId) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putInt(KEY_FRONT_CAMERA_ID, cameraId);
        mEditor.commit();
    }

    public int getReverseCameraId() {
        if (mPreferences == null) {
            return 0;
        }
        return mPreferences.getInt(KEY_REVERSE_CAMERA_ID, 4);
    }

    public void setReverseCameraId(int cameraId) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putInt(KEY_REVERSE_CAMERA_ID, cameraId);
        mEditor.commit();
    }

    public int getLeftCameraId() {
        if (mPreferences == null) {
            return 0;
        }
        return mPreferences.getInt(KEY_LEFT_CAMERA_ID, 8);
    }

    public void setLeftCameraId(int cameraId) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putInt(KEY_LEFT_CAMERA_ID, cameraId);
        mEditor.commit();
    }

    public int getRightCameraId() {
        if (mPreferences == null) {
            return 0;
        }
        return mPreferences.getInt(KEY_RIGHT_CAMERA_ID, 12);
    }

    public void setRightCameraId(int cameraId) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putInt(KEY_RIGHT_CAMERA_ID, cameraId);
        mEditor.commit();
    }


    public int getInnerCameraId() {
        if (mPreferences == null) {
            return 0;
        }
        return mPreferences.getInt(KEY_INNER_CAMERA_ID, 12);
    }

    public void setInnerCameraId(int cameraId) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putInt(KEY_INNER_CAMERA_ID, cameraId);
        mEditor.commit();
    }

    public int getBottomCameraId() {
        if (mPreferences == null) {
            return 0;
        }
        return mPreferences.getInt(KEY_BOTTOM_CAMERA_ID, 12);
    }

    public void setBottomCameraId(int cameraId) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putInt(KEY_BOTTOM_CAMERA_ID, cameraId);
        mEditor.commit();
    }


    public String getFrontRecordSize() {
        if (mPreferences == null) {
            return "";
        }
        return mPreferences.getString(KEY_FRONT_CAMERA_RECODE_SIZE, "");
    }

    public void setFrontRecordSize(String recordSize) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putString(KEY_FRONT_CAMERA_RECODE_SIZE, recordSize);
        mEditor.commit();
    }

    public String getReverseRecordSize() {
        if (mPreferences == null) {
            return "";
        }
        return mPreferences.getString(KEY_FRONT_CAMERA_RECODE_SIZE, "");
    }

    public void setReverseRecordSize(String recordSize) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putString(KEY_REVERSE_CAMERA_RECODE_SIZE, recordSize);
        mEditor.commit();
    }

    public String getLeftRecordSize() {
        if (mPreferences == null) {
            return "";
        }
        return mPreferences.getString(KEY_LEFT_CAMERA_RECODE_SIZE, "");
    }

    public void setLeftRecordSize(String recordSize) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putString(KEY_LEFT_CAMERA_RECODE_SIZE, recordSize);
        mEditor.commit();
    }

    public String getRightRecordSize() {
        if (mPreferences == null) {
            return "";
        }
        return mPreferences.getString(KEY_RIGHT_CAMERA_RECODE_SIZE, "");
    }

    public void setRightRecordSize(String recordSize) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putString(KEY_RIGHT_CAMERA_RECODE_SIZE, recordSize);
        mEditor.commit();
    }

    public String getInnerRecordSize() {
        if (mPreferences == null) {
            return "";
        }
        return mPreferences.getString(KEY_INNER_CAMERA_RECODE_SIZE, "");
    }

    public void setInnerRecordSize(String recordSize) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putString(KEY_INNER_CAMERA_RECODE_SIZE, recordSize);
        mEditor.commit();
    }

    public String getUnderRecordSize() {
        if (mPreferences == null) {
            return "";
        }
        return mPreferences.getString(KEY_UNDER_CAMERA_RECODE_SIZE, "");
    }

    public void setUnderRecordSize(String recordSize) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putString(KEY_UNDER_CAMERA_RECODE_SIZE, recordSize);
        mEditor.commit();
    }

    public int getRecordDuration() {
        if (mPreferences == null) {
            return DEFAULT_RECORD_DURATION;
        }
        return mPreferences.getInt(KEY_RECORD_DURATION, DEFAULT_RECORD_DURATION);
    }

    public void setRecordDuration(int duration) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putInt(KEY_RECORD_DURATION, duration);
        mEditor.commit();
    }

    public int getRecordFormat() {
        if (mPreferences == null) {
            return RECORD_FORMAT_H264_TS;
        }
        return mPreferences.getInt(KEY_RECORD_FORMAT, RECORD_FORMAT_H264_TS);
    }

    public void setVideoFormat(int format) {

        if (mPreferences == null) {
            return;
        }

        mEditor.putInt(KEY_RECORD_FORMAT, format);
        mEditor.commit();
    }

    public String getRecordPath() {
        if (mPreferences == null) {
            return DEFAULT_RECORD_PATH;
        }
        return mPreferences.getString(KEY_RECORD_PATH, DEFAULT_RECORD_PATH);
    }

    public void setRecordPath(String path) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putString(KEY_RECORD_PATH, path);
        mEditor.commit();
    }


    public String getFrontVideoPath() {
        return getRecordPath() + FRONT_VIDEO_PATH;
    }

    public String getReverseVideoPath() {
        return getRecordPath() + REVERSE_VIDEO_PATH;
    }

    public String getRightVideoPath() {
        return getRecordPath() + RIGHT_VIDEO_PATH;
    }

    public String getLeftVideoPath() {
        return getRecordPath() + LEFT_VIDEO_PATH;
    }

    public String getInnerVideoPath() {
        return getRecordPath() + INNER_VIDEO_PATH;
    }

    public String getUnderVideoPath() {
        return getRecordPath() + UNDER_VIDEO_PATH;
    }

    public String getPhotoPath() {
        return getRecordPath() + PHOTO_PATH;
    }

    public String getLockPath() {
        return getRecordPath() + LOCK_VIDEO_PATH;
    }

    public String getWaterMarkStr() {
        if (mPreferences == null) {
            return "";
        }
        return mPreferences.getString(KEY_WATERMARKE_STRING,"");
    }
    public void setWaterMarkStr(String str) {
        if (mPreferences == null) {
            return;
        }
        mEditor.putString(KEY_WATERMARKE_STRING, str);
        mEditor.commit();
    }


    public boolean isMirror(int index) {
        if (mPreferences == null) {
            return false;
        }
        return mPreferences.getBoolean(KEY_MIRROR+index, false);
    }

    public void setMirror(int index,boolean mirror) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putBoolean(KEY_MIRROR+index, mirror);
        mEditor.commit();
    }

    public boolean isRecordMute() {
        if (mPreferences == null) {
            return true;
        }
        return mPreferences.getBoolean(KEY_RECORD_MUTE, true);
    }

    public void setRecordMute(boolean mute) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putBoolean(KEY_RECORD_MUTE, mute);
        mEditor.commit();
    }

    public boolean isAutoStart() {
        if (mPreferences == null) {
            return false;
        }
        return mPreferences.getBoolean(KEY_AUTO_START, false);
    }

    public void setAutoStart(boolean autoStart) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putBoolean(KEY_AUTO_START, autoStart);
        mEditor.commit();
    }

    public boolean isBackstageRecord() {
        if (mPreferences == null) {
            return true;
        }
        return mPreferences.getBoolean(KEY_BACKSTAGE_RECORD, true);
    }

    public void setBackstageRecord(boolean isBackstage) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putBoolean(KEY_BACKSTAGE_RECORD, isBackstage);
        mEditor.commit();
    }

    public boolean haveWaterMark() {
        if (mPreferences == null) {
            return false;
        }
        return mPreferences.getBoolean(KEY_WATER_MARK, false);
    }

    public void setWaterMark(boolean waterMark) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putBoolean(KEY_WATER_MARK, waterMark);
        mEditor.commit();
    }

    public void setPreAllocation(boolean isPre) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putBoolean(KEY_PRE_ALLOCATION, isPre);
        mEditor.commit();
    }

    public boolean isPreAllocation() {
        if (mPreferences == null) {
            return true;
        }
        return mPreferences.getBoolean(KEY_PRE_ALLOCATION, false);
    }


    public void setTimeLapseIntermission(int intermission) {
        if (mPreferences == null) {
            return;
        }

        mEditor.putInt(KEY_TIME_LAPSE, intermission);
        mEditor.commit();
    }

    public int getTimeLapseIntermission() {
        if (mPreferences == null) {
            return 0;
        }
        return mPreferences.getInt(KEY_TIME_LAPSE, 0);
    }

    public void setDoubleStream(boolean enable) {
        if (mPreferences == null) {
            return;
        }
        mEditor.putBoolean(KEY_DOUBLE_STREAM, enable);
        mEditor.commit();
    }

    public boolean isDoubleStream() {
        if (mPreferences == null) {
            return true;
        }
        return mPreferences.getBoolean(KEY_DOUBLE_STREAM, false);
    }

    public void setSubStream(boolean enable) {
        if (mPreferences == null) {
            return;
        }
        mEditor.putBoolean(KEY_SUB_STREAM, enable);
        mEditor.commit();
    }

    public boolean isSubStream() {
        if (mPreferences == null) {
            return true;
        }
        return mPreferences.getBoolean(KEY_SUB_STREAM, false);
    }

    public void setGpsSpeedEnable(boolean enable) {
        if (mPreferences == null) {
            return;
        }
        mEditor.putBoolean(KEY_GPS_SPEED, enable);
        mEditor.commit();
    }

    public boolean isGpsSpeedEnable() {
        if (mPreferences == null) {
            return true;
        }
        return mPreferences.getBoolean(KEY_GPS_SPEED, false);
    }

    public void setFrameRate(int frameRate){
        if (mPreferences == null) {
            return;
        }
        mEditor.putInt(KEY_FRAME_RATE, frameRate);
        mEditor.commit();
    }

    public int getFrameRate(){
        if (mPreferences == null) {
            return 25;
        }
        return mPreferences.getInt(KEY_FRAME_RATE, 25);
    }

    public void reset() {
        mEditor.remove(KEY_FRONT_CAMERA_RECODE_SIZE);
        mEditor.remove(KEY_REVERSE_CAMERA_RECODE_SIZE);
        mEditor.remove(KEY_RIGHT_CAMERA_RECODE_SIZE);
        mEditor.remove(KEY_LEFT_CAMERA_RECODE_SIZE);
        mEditor.remove(KEY_INNER_CAMERA_RECODE_SIZE);
        mEditor.remove(KEY_UNDER_CAMERA_RECODE_SIZE);
        mEditor.commit();
    }
}
