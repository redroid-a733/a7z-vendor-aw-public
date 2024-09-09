package com.softwinner.awsysteminfo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import com.google.android.material.tabs.TabLayout;
import com.softwinner.awsysteminfo.data.BaseInfo;
import com.softwinner.awsysteminfo.listview.ListAdapter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity implements TabLayout.BaseOnTabSelectedListener, AdapterView.OnItemClickListener {
    private final static String TAG = "MainActivity";

    private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);
    private static final boolean ISDEBUG = true;
    private void debug(String msg) {
        if (DEBUG || ISDEBUG)
            Log.d(TAG, msg);
    }

    private Context mContext = null;
    private TabLayout mMenuTab = null;
    private ArrayList mFragmentList = new ArrayList<Fragment>();
    private FragmentPagerAdapter mFragmentPagerAdapter;
    private ViewPager mViewPager;
    private ListAdapter mListAdapter;
    private ListView mListView;
    private BaseInfo info;
    private ConfigManager mConfigManager;

    private String mCurrentTab = KEY_DEVICE_INFO;

    private static final String KEY_DEVICE_INFO = "DeviceInfo";
    private static final String KEY_MEMORY_INFO = "MemoryInfo";
    private static final String KEY_CPU_INFO = "CPUInfo";
    private static final String KEY_BATTERY_INFO = "BatteryInfo";
    private static final String KEY_INVALID = "Invalid";

    private static final int UPDATE_PERIOD = 3000;

    private static final int UPDATE_INFO_MAP = 1;

    private boolean isRunTimer = false;

    @SuppressLint("HandlerLeak")
    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case UPDATE_INFO_MAP:
                    debug("current tab is: " + mCurrentTab);
                    updateInfoMap(mCurrentTab);
                    break;
            }
        }
    };

    private Timer mTimer = new Timer();

    private TimerTask mTimerTask = new TimerTask() {
        @Override
        public void run() {
            if (!isRunTimer) return;
            mHandler.sendEmptyMessage(UPDATE_INFO_MAP);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mContext = this;
        mConfigManager = ConfigManager.getInstance();
        mConfigManager.init(mContext);

        mMenuTab = findViewById(R.id.option_menu);
        mListAdapter = new ListAdapter(mContext);
        mListView = (ListView) findViewById(R.id.listview);
        mListView.setOnItemClickListener(this);
        updateInfoMap(KEY_DEVICE_INFO);
        init();
        mMenuTab.addOnTabSelectedListener(this);

        mTimer.schedule(mTimerTask, 2000, UPDATE_PERIOD);
    }

    @Override
    protected void onDestroy() {
        mTimer.cancel();
        super.onDestroy();
    }

    @Override
    public void onTabSelected(TabLayout.Tab tab) {
        mCurrentTab = (String) tab.getText();
        debug("mCurrentTab= " + mCurrentTab);
        if (mCurrentTab.equals(KEY_CPU_INFO) || mCurrentTab.equals(KEY_BATTERY_INFO)) {
            isRunTimer = true;
        } else {
            isRunTimer = false;
        }
        updateInfoMap(mCurrentTab);
    }

    @Override
    public void onTabUnselected(TabLayout.Tab tab) {

    }

    @Override
    public void onTabReselected(TabLayout.Tab tab) {

    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

    }

    private void init() {
        for (String key: mConfigManager.getKeyList()) {
            TabLayout.Tab tab = mMenuTab.newTab().setText(key);
            mMenuTab.addTab(tab);
        }
    }

    private void updateInfoMap(String key) {
        LinkedHashMap infoMap = null;
        debug("key= " + key);
        info = mConfigManager.getInstanceMap().get(key);
        infoMap = info.getInfoMap();

        mListAdapter.setInfo(infoMap);
        mListView.setAdapter(mListAdapter);
        mListAdapter.notifyDataSetChanged();
    }
}