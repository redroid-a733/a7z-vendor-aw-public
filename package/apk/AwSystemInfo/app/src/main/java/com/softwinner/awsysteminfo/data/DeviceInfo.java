package com.softwinner.awsysteminfo.data;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;

import java.io.File;



public class DeviceInfo extends BaseInfo {
    private final static String TAG = "DeviceInfo";

    private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);
    private static final boolean ISDEBUG = true;
    private void debug(String msg) {
        if (DEBUG || ISDEBUG)
            Log.d(TAG, msg);
    }

    private Context mContext;

    private static final int STORAGE_TOTAL_SIZE = 0;
    private static final int STORAGE_AVAILABLE_SIZE = 1;

    private static final String UNIT_SIZE = " MB";

    private static final String DEVICE_NAME = "Device Name";
    private static final String DEVICE_MODEL = "Device Model";
    private static final String DEVICE_FIRMWARE_VERSION = "Firmware Version";
    private static final String DEVICE_SCREEN_RESOLUTION = "Screen Size";
    private static final String DEVICE_BUILD_NUMBER = "Build Number";
    private static final String DEVICE_STORAGE_TOTAL_SIZE = "Internal Storage";
    private static final String DEVICE_STORAGE_AVAILABLE_SIZE = "Available Storage";

    private static DeviceInfo instance = null;

    public static DeviceInfo getInstance(Context context) {
        if (instance == null) {
            instance = new DeviceInfo(context);
        }
        return  instance;
    }

    public DeviceInfo(Context context) {
        mContext = context;
    }

    @Override
    public void readInfo() {
        mInfoMap.put(DEVICE_NAME, getDeviceName(mContext));
        mInfoMap.put(DEVICE_MODEL, getDeviceModel());
        mInfoMap.put(DEVICE_FIRMWARE_VERSION, getDeviceFirmwareVersion());
        mInfoMap.put(DEVICE_SCREEN_RESOLUTION, getDeviceScreenResolution());
        mInfoMap.put(DEVICE_BUILD_NUMBER, getDeviceBuildNumber());
        mInfoMap.put(DEVICE_STORAGE_TOTAL_SIZE, getDeviceStorageSize(STORAGE_TOTAL_SIZE) + UNIT_SIZE);
        mInfoMap.put(DEVICE_STORAGE_AVAILABLE_SIZE, getDeviceStorageSize(STORAGE_AVAILABLE_SIZE) + UNIT_SIZE + " " + availStoragePercent() + "%");

    }

    private String getDeviceName(Context context) {
        return Settings.Global.getString(context.getContentResolver(), Settings.Global.DEVICE_NAME);
    }

    private String getDeviceModel() {
        return Build.MODEL;
    }

    private String getDeviceFirmwareVersion() {
        return Build.VERSION.RELEASE;
    }

    private String getDeviceBuildNumber() {
        return Build.DISPLAY;
    }

    private String getDeviceScreenResolution() {
        String size = "";

        WindowManager wm = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics dm = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(dm);
        size = "[" + dm.widthPixels + "x" + dm.heightPixels + "]";
        return size;
    }

    private int getDeviceStorageSize(int type) {
        int size = 0;
        if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            return size;
        }

        File sdcardDir = Environment.getExternalStorageDirectory();
        if (type == STORAGE_TOTAL_SIZE) {
            size = (int) (sdcardDir.getTotalSpace()/1024/1024);
        } else if (type == STORAGE_AVAILABLE_SIZE) {
            size = (int) (sdcardDir.getUsableSpace()/1024/1024);
        }
        return size;
    }

    private int availStoragePercent() {
        double availSize = getDeviceStorageSize(STORAGE_AVAILABLE_SIZE);
        double totalSize = getDeviceStorageSize(STORAGE_TOTAL_SIZE);
        int percent = (int) (availSize/totalSize*100);
        return percent;
    }


    public static String getCpuBitWide() {
        String abi = SystemProperties.get("ro.product.cpu.abi").toLowerCase();
        if (abi.contains("arm64")) return "64bit";
        else return "32bit";
    }
}
