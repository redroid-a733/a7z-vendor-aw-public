package com.softwinner.awsysteminfo.data;

import android.app.ActivityManager;
import android.content.Context;
import android.os.BatteryManager;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.util.Log;

import java.io.IOException;

public class BatteryInfo extends BaseInfo {
    private final static String TAG = "BatteryInfo";

    private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);
    private static final boolean ISDEBUG = true;
    private void debug(String msg) {
        if (DEBUG || ISDEBUG)
            Log.d(TAG, msg);
    }

    private Context mContext;
    private Intent mReceiverIntent;
    private String mBatteryTech;
    private String mBatteryVoltage;
    private String mBatteryLevel;
    private String mBatteryTemperature;
    private String mBatteryStatus;
    private String mBatteryHealth;
    private String mBatteryChargeType;

    private final static String POWER_PROFILE_CLASS = "com.android.internal.os.PowerProfile";
    private final static String KEY_BATTERY_CAPACITY = "battery_capacity";

    private static final String CAPACITY = "Capacity";
    private static final String BATTERY_TECH = "Battery Technology";
    private static final String BATTERY_VOLTAGE = "Battery Voltage";
    private static final String BATTERY_LEVEL = "Battery Level";
    private static final String BATTERY_TEMPERATURE = "Battery Temperature";
    private static final String BATTERY_STATUS = "Battery Status";
    private static final String BATTERY_HEALTH = "Battery Health";
    private static final String BATTERY_CHARGE_TYPE = "Battery Charging Type";

    private static final String UNIT_SIZE = " mAH";

    private static BatteryInfo instance = null;

    private BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            debug("onReceive intent action = " + intent.getAction());
            if (intent.getAction().equals(Intent.ACTION_BATTERY_CHANGED)) {
                mReceiverIntent = intent;
            }
        }
    };

    public static BatteryInfo getInstance(Context context) {
        if (instance == null) {
            instance = new BatteryInfo(context);
        }
        return  instance;
    }

    public BatteryInfo(Context context) {
        mContext = context;
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        mContext.registerReceiver(mReceiver, filter);
    }

    @Override
    public void readInfo() {
        if (mReceiverIntent != null) updateInfo();
    }

    private void updateInfo() {
        initReceiverBatteryOhterInfo();
        mInfoMap.put(CAPACITY, getBatteryCapacity());
        mInfoMap.put(BATTERY_TECH, mBatteryTech);
        mInfoMap.put(BATTERY_VOLTAGE, mBatteryVoltage);
        mInfoMap.put(BATTERY_LEVEL, mBatteryLevel);
        mInfoMap.put(BATTERY_TEMPERATURE, mBatteryTemperature);
        mInfoMap.put(BATTERY_STATUS, mBatteryStatus);
        mInfoMap.put(BATTERY_HEALTH, mBatteryHealth);
        mInfoMap.put(BATTERY_CHARGE_TYPE, mBatteryChargeType);
    }

    private String getBatteryCapacity() {
        Object mPowerProfile;
        double batteryCapacity = 0;
        try {
            mPowerProfile = Class.forName(POWER_PROFILE_CLASS)
                    .getConstructor(Context.class)
                    .newInstance(mContext);

            batteryCapacity = (double) Class
                    .forName(POWER_PROFILE_CLASS)
                    .getMethod("getBatteryCapacity")
                    .invoke(mPowerProfile);
            debug("battery capacity: "+batteryCapacity);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Integer.toString((int)batteryCapacity) + UNIT_SIZE;
    }

    public void  initReceiverBatteryOhterInfo() {
        mBatteryTech = mReceiverIntent.getStringExtra("technology");
        debug("mBatteryTech="+ mBatteryTech);
        if(mBatteryTech.equals("") || mBatteryTech.equals(null)){
            mBatteryTech = "Unknown";
        }
        mBatteryVoltage = Integer.toString(mReceiverIntent.getIntExtra("voltage", 0));
        mBatteryLevel = Integer.toString(mReceiverIntent.getIntExtra("level", 0));
        mBatteryTemperature = Double.toString(mReceiverIntent.getIntExtra("temperature", 0)/10.0);

        //Battery status
        switch (mReceiverIntent.getIntExtra("status",0)){
            case BatteryManager.BATTERY_HEALTH_UNKNOWN:
                mBatteryStatus = "Unknown";
                break;
            case BatteryManager.BATTERY_STATUS_CHARGING:
                mBatteryStatus = "Charging";
                break;
            case BatteryManager.BATTERY_STATUS_DISCHARGING:
                mBatteryStatus = "Discharging";
                break;
            case BatteryManager.BATTERY_STATUS_NOT_CHARGING:
                mBatteryStatus = "Not Charging";
                break;
            case BatteryManager.BATTERY_STATUS_FULL:
                mBatteryStatus = "Full";
                break;
        }

        //battery health
        switch (mReceiverIntent.getIntExtra("health",0)){
            case BatteryManager.BATTERY_HEALTH_UNKNOWN:
                mBatteryHealth = "Unknown";
                break;
            case BatteryManager.BATTERY_HEALTH_GOOD:
                mBatteryHealth = "Fine";
                break;
            case BatteryManager.BATTERY_HEALTH_OVERHEAT:
                mBatteryHealth = "Overheating";
                break;
            case BatteryManager.BATTERY_HEALTH_DEAD:
                mBatteryHealth = "Low Battery";
                break;
            case BatteryManager.BATTERY_HEALTH_COLD:
                mBatteryHealth = "Low temperature";
                break;
            case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE:
                mBatteryHealth = "Unknown error";
                break;
        }

        //Charging Type
        switch (mReceiverIntent.getIntExtra("plugged",0)){
            case BatteryManager.BATTERY_PLUGGED_AC:
                mBatteryChargeType = "AC";
                break;
            case BatteryManager.BATTERY_PLUGGED_USB:
                mBatteryChargeType = "USB";
                break;
            case BatteryManager.BATTERY_PLUGGED_WIRELESS:
                mBatteryChargeType = "Wireless";
                break;
            default:
                mBatteryChargeType = "Not Charging";
                break;
        }
    }
}
