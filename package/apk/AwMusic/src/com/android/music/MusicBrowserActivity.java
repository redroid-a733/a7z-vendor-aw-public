/*
 * Copyright (C) 2007 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.softwinner.music;

import android.Manifest.permission;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import com.softwinner.music.utils.LogHelper;

import java.util.ArrayList;

public class MusicBrowserActivity extends Activity {
    private static final String TAG = LogHelper.makeLogTag(MusicBrowserActivity.class);

    private static final int MY_PERMISSIONS_REQUEST = 42;

    private String permissions[] = {permission.POST_NOTIFICATIONS, permission.READ_MEDIA_AUDIO, permission.READ_MEDIA_IMAGES, permission.READ_MEDIA_VIDEO};
    private ArrayList<String> deniedPermissions;

    public MusicBrowserActivity() {}

    /**
     * Called when the activity is first created.
     */
    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        LogHelper.d(TAG, "onCreate()");
        /// AW CODE: [fix] add runtime permission
        for (String permission: permissions) {
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                if (deniedPermissions == null) deniedPermissions = new ArrayList<>();
                deniedPermissions.add(permission);
            }
        }
        if (deniedPermissions != null && deniedPermissions.size() != 0) {
            requestPermissions(deniedPermissions.toArray(new String[0]), MY_PERMISSIONS_REQUEST);
            return;
        }
        /// AW add end
        initApp();
    }

    public void initApp() {
        int activeTab = MusicUtils.getIntPref(this, "activetab", R.id.artisttab);
        LogHelper.d(TAG, "initApp() activeTab = ", activeTab);
        if (activeTab != R.id.artisttab && activeTab != R.id.albumtab && activeTab != R.id.songtab
                && activeTab != R.id.playlisttab) {
            activeTab = R.id.artisttab;
        }
        MusicUtils.activateTab(this, activeTab);
    }

    @Override
    public void onDestroy() {
        LogHelper.d(TAG, "onDestroy()");
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String permissions[], int[] grantResults) {
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST: {
                if (deniedPermissions != null) deniedPermissions.clear();
                for (int i = 0; i < grantResults.length; i++) {
                    if (grantResults[i] == PackageManager.PERMISSION_DENIED) {
                        deniedPermissions.add(permissions[i]);
                        LogHelper.d(TAG, "permission " + permissions[i] + " is denied!");
                    }
                }
                if (deniedPermissions != null && deniedPermissions.size() != 0) {
                    finish();
                    return;
                }
                initApp();
            }
        }
    }
}
