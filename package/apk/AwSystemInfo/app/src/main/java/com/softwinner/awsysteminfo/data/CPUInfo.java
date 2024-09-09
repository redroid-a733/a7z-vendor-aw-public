package com.softwinner.awsysteminfo.data;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class CPUInfo extends BaseInfo{
    private final static String TAG = "CpuInfo";

    private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);
    private static final boolean ISDEBUG = true;
    private Context mContext;

    private void debug(String msg) {
        if (DEBUG || ISDEBUG)
            Log.d(TAG, msg);
    }

    private static final String DEVICE_CPU_PATH = "/sys/devices/system/cpu/";

    private static final String CURRENT_FREQUENCY = "scaling_cur_freq";
    private static final String MAX_FREQUENCY = "cpuinfo_max_freq";

    private ArrayList<String> mCpuList = new ArrayList<>();

    private static CPUInfo instance = null;

    public static CPUInfo getInstance(Context context) {
        if (instance == null) {
            instance = new CPUInfo(context);
        }
        return  instance;
    }

    public CPUInfo(Context context) {
        mContext = context;
    }

    @Override
    public void readInfo() {
        getCPUInfo();
    }

    private void getCPUInfo() {
        double maxFreq = 0;
        double currentFreq = 0;
        initCpuCoreList();
        mInfoMap.put("Cores: ", Integer.toString(getCpuCoreNum()));
        for (String cpuName: mCpuList) {
            currentFreq = getCPUFreq(cpuName, CURRENT_FREQUENCY);
            maxFreq = getCPUFreq(cpuName, MAX_FREQUENCY)/1000;
            mInfoMap.put(cpuName + "@" + maxFreq + "GHz", "current:" + Double.toString(currentFreq) + " MHz");
        }
    }

    private void initCpuCoreList() {
        File file = new File(DEVICE_CPU_PATH);
        File files[] = file.listFiles();

        mCpuList.clear();
        for (File f: files){
            if (f.isDirectory()) {
                String name = f.getName();
                debug("directory:" + name);
                if (name.contains("cpu") && name.length() == 4) {
                    mCpuList.add(name);
                }
            }
        }
        Collections.reverse(mCpuList);
        sortList(mCpuList, "@");
    }

    private int getCpuCoreNum() {
        if (mCpuList.isEmpty())
            return 0;
        return mCpuList.size();
    }

    private double getCPUFreq(String cpuName, String type) {
        double currentFreq = 0;
        try {
            RandomAccessFile readerCurFreq = new RandomAccessFile(DEVICE_CPU_PATH + cpuName + "/cpufreq/" + type, "r");
            String curfreq = readerCurFreq.readLine();
            readerCurFreq.close();
            currentFreq = Double.parseDouble(curfreq) / 1000;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return currentFreq;
    }

    private void sortList(List<String> list, String split) {
        for (int i = 0; i < list.size() - 1; i++) {
            for(int j = 0; j < list.size() - 1 -i; j++) {
                String str1 = list.get(j);
                String str2 = list.get(j + 1);

                if (compareString(str1, str2, split))                 {
                    String temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    private boolean compareString(String str1, String str2, String split) {
        String s1 = str1.split(split)[0];
        String s2 = str2.split(split)[0];

        return compare(s1, s2);
    }

    private boolean compare(String str1, String str2) {
        if (str1.compareTo(str2) < 0) {
            return false;
        }
        return true;
    }
}
