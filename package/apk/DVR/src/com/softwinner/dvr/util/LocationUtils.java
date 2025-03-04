package com.softwinner.dvr.util;

import android.location.LocationManager;
import android.location.LocationListener;
import android.location.Location;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.os.Bundle;

import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.dvr.BaseDVR;

public class LocationUtils{


    private final static int MIN_METRE = 10;

    private final static int MIN_MILLI_SECONDS = 60;

    public static final String TAG = "LocationUtils";

    private static LocationListener mListener = null;

    public static void startupdateSpeedString(Context context){

        if(mListener == null){
           mListener = new LocationListener(){
                @Override
                public void onLocationChanged(Location location) {
                    if(location == null){
                        return;
                    }
                    if(location.hasSpeed()){
                       float speed = location.getSpeed();
                       location.hasSpeed();
                       Logger.d(TAG,"onLocationChanged gps speed:"+speed);
                       BaseDVR dvr = DVRApplication.getInstance().getDVR();
                       if(dvr != null){
                          dvr.updateGPSSpeedWaterMark(speed+"KM/H");
                       }
                    }else{
                        Logger.e(TAG,"not support gps speed!");
                    }
                }
                @Override
                public void onProviderDisabled(String provider) {

                }
                @Override
                public void onProviderEnabled(String provider) {

                }
                @Override
                public void onStatusChanged(String provider, int status, Bundle extras) {

                }
            };
        }

        if (!isGpsHardwarePresent(context)) {
            Logger.e(TAG, "The device does not support GPS hardware or has no GPS hardware ");
            return;
        }

        Logger.d(TAG,"startupdateSpeedString");
        LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);

        final boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);

        if (!gpsEnabled) {
            Intent settingsIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            context.startActivity(settingsIntent);
        }

        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, MIN_MILLI_SECONDS, MIN_METRE,mListener);
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    /**
     * Check if the device supports GPS hardware
     */
    private static boolean isGpsHardwarePresent(Context context) {
        PackageManager pm = context.getPackageManager();
        return pm.hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS);
    }

}