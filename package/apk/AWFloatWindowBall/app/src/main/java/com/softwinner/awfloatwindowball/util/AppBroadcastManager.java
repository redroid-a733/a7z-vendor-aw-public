package com.softwinner.awfloatwindowball.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

public class AppBroadcastManager {

    private AppBroadcastManager() {}

    public static void sendBroadcast(Context context, String action) {
        sendBroadcast(context, action, null);
    }

    public static void sendBroadcast(Context context, String action, Bundle args) {
        Intent intent = new Intent(action);
        if (args != null) {
            intent.putExtras(args);
        }
        LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
    }

    public static void registerReceiver(Context context, BroadcastReceiver receiver, IntentFilter filter) {
        LocalBroadcastManager.getInstance(context).registerReceiver(receiver, filter);
    }

    public static void registerReceiver(Context context, BroadcastReceiver receiver, String... actions) {
        IntentFilter intentFilter = new IntentFilter();
        for (String action : actions) {
            intentFilter.addAction(action);
        }
        registerReceiver(context, receiver, intentFilter);
    }

    public static void registerReceiver(Context context, BroadcastReceiver receiver, String action) {
        registerReceiver(context, receiver, new IntentFilter(action));
    }

    public static void unregisterReceiver(Context context, BroadcastReceiver receiver) {
        LocalBroadcastManager
                .getInstance(context)
                .unregisterReceiver(receiver);
    }
}
