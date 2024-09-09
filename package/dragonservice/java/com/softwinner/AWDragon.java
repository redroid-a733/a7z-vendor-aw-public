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

package com.softwinner;

import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.Log;

import java.lang.String;

/**
 * Class that provides access to some of the gpio management functions.
 *
 */
public class AWDragon {
    public static final String TAG = "AWDragon";
    private static IDragonService mBinder;

    public static IDragonService getService() {
        return IDragonService.Stub.asInterface(ServiceManager.getService("aw_dragon"));
    }

    public static String getParameter(String name) {
        try {
            IDragonService binder = getService();
            Log.w(TAG, "binder is null: " + (binder == null));
            return binder == null ? "" : binder.getParameter(name);
        } catch (RemoteException e) {
            e.printStackTrace();
            Log.w(TAG, "getParameter failed");
            return "";
        }
    }

    public static void setParameter(String name, String value) {
        try {
            IDragonService binder = getService();
            Log.w(TAG, "binder is null: " + (binder == null));
            if (binder != null) binder.setParameter(name, value);
        } catch (RemoteException e) {
            e.printStackTrace();
            Log.w(TAG, "setParameter failed");
        }
    }

    public static void clearParameter(String name) {
        try {
            IDragonService binder = getService();
            Log.w(TAG, "binder is null: " + (binder == null));
            if (binder != null) binder.clearParameter(name);
        } catch (RemoteException e) {
            e.printStackTrace();
            Log.w(TAG, "clearParameter failed");
        }
    }
}

