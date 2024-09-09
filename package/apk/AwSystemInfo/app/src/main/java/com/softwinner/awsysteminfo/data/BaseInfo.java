package com.softwinner.awsysteminfo.data;

import java.io.InputStream;
import java.util.LinkedHashMap;

public abstract class BaseInfo {
    public LinkedHashMap<String, String> mInfoMap;
    public ProcessBuilder cmd;
    public InputStream in;

    public BaseInfo() {
        mInfoMap = new LinkedHashMap<String, String>();
    }

    public LinkedHashMap<String, String> getInfoMap() {
        mInfoMap.clear();
        readInfo();
        return mInfoMap;
    }

    public  <T> T getInstance(Class<T> cls) throws InstantiationException, IllegalAccessException {
        T object = cls.newInstance();
        return object;
    }



    public abstract void readInfo();
}
