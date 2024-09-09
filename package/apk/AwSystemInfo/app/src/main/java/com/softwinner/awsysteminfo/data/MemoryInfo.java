package com.softwinner.awsysteminfo.data;

import android.app.ActivityManager;
import android.content.Context;
import android.os.SystemProperties;
import android.util.Log;

import java.io.IOException;

public class MemoryInfo extends BaseInfo {
    private final static String TAG = "MemoryInfo";

    private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);
    private static final boolean ISDEBUG = true;
    private void debug(String msg) {
        if (DEBUG || ISDEBUG)
            Log.d(TAG, msg);
    }

    private Context mContext;

    private static final String PROPERTY_EXTENDED_MEMORY = "persist.sys.ramconfig";

    private static final String TOTAL_MEMORY = "total memory";
    private static final String AVAIL_MEMORY = "available memory";

    private static int EXTENDED_MEMORY_DEFAULT = 0;

    private static final String UNIT_SIZE = " MB";

    private static MemoryInfo instance = null;

    public static MemoryInfo getInstance(Context context) {
        if (instance == null) {
            instance = new MemoryInfo(context);
        }
        return  instance;
    }

    public MemoryInfo(Context context) {
        mContext = context;
    }

    @Override
    public void readInfo() {
        getMemInfo();
    }

    private void getMemInfo() {
        ActivityManager am = (ActivityManager) mContext.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(memoryInfo);
        long totalMem = memoryInfo.totalMem/1024/1024;
        long availMem = memoryInfo.availMem/1024/1024;

        String extendedMem = SystemProperties.get(PROPERTY_EXTENDED_MEMORY, "none");
        if (extendedMem.equals("none")) extendedMem = Integer.toString(EXTENDED_MEMORY_DEFAULT);

        debug("totalMem= " + totalMem + ", availMem= " + availMem);
        int availPercent = (int) (((double) availMem / totalMem) * 100);
        String memSize = totalMem + UNIT_SIZE + "(extended memory: " + extendedMem + UNIT_SIZE + ")";
        mInfoMap.put(TOTAL_MEMORY, memSize);
        mInfoMap.put(AVAIL_MEMORY, availMem + UNIT_SIZE + " " + availPercent + "%");
    }

    private void runCmd() {
        String args[] = {"/system/bin/cat", "proc/meminfo"};
        try {
            cmd = new ProcessBuilder(args);
            Process process = cmd.start();
            in = process.getInputStream();
            byte ret[] = new byte[1024];
            while (in.read(ret) != -1) {
                String info = new String(ret);
                debug(info);
                String infoArray[] = info.split("\n");
                for (String eachItem : infoArray) {
                    if (eachItem.equals(infoArray[3])) return;
                    String item[] = eachItem.split(":");
                    if (item.length > 1) {
                        String a = item[1].trim();
                        mInfoMap.put(item[0].trim(), item[1].trim());
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
