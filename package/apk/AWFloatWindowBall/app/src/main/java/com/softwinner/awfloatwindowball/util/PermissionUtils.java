package com.softwinner.awfloatwindowball.util;

import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

public class PermissionUtils {

    private PermissionUtils() {}

    public static boolean isAccessibilitySettingsOn(Context context) {
        boolean accessibilityEnabled =  Settings.Secure.getInt(context.getContentResolver(),
                android.provider.Settings.Secure.ACCESSIBILITY_ENABLED, 0) == 1;
        if (accessibilityEnabled) {
            String services = Settings.Secure.getString(context.getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            return services != null && services.contains(context.getPackageName());
        }
        return false;
    }

    public static void goToAccessibilitySetting(Context context) {
        Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    public static boolean checkAccessibilityIsOpen(Context context) {
        boolean isOpen = isAccessibilitySettingsOn(context);
        if (!isOpen) {
            goToAccessibilitySetting(context);
        }
        return isOpen;
    }
}
