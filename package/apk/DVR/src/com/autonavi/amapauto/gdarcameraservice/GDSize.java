package com.autonavi.amapauto.gdarcameraservice;

import android.os.RemoteException;

public class GDSize extends IGDSize.Stub{

    @Override
    public int getWidth() throws RemoteException {
        return 1280;
    }

    @Override
    public int getHeight() throws RemoteException {
        return 720;
    }
}
