package com.softwinner.dvr.common;

import android.app.Application;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;

import com.softwinner.dvr.dao.DaoMaster;
import com.softwinner.dvr.dao.DaoSession;
import com.softwinner.dvr.dvr.BaseDVR;
import com.softwinner.dvr.dvr.DVRBuilder;
import com.softwinner.dvr.ui.activity.BaseActivity;
import com.softwinner.dvr.ui.activity.RecordActivity;
import com.softwinner.dvr.ui.receiver.GDReceiver;
import com.softwinner.dvr.ui.receiver.LockScreenReceiver;
import com.softwinner.dvr.util.Logger;

import org.greenrobot.greendao.database.Database;

import java.util.ArrayList;
import java.util.List;

import com.nostra13.universalimageloader.cache.disc.naming.Md5FileNameGenerator;
import com.nostra13.universalimageloader.core.ImageLoader;
import com.nostra13.universalimageloader.core.ImageLoaderConfiguration;
import com.nostra13.universalimageloader.core.assist.QueueProcessingType;
import android.content.Context;
import com.nostra13.universalimageloader.core.DisplayImageOptions;
import com.softwinner.dvr.R;

/**
 * Created by aw on 20-10-24.
 */

public class DVRApplication extends Application {

    private BaseDVR mDVR;
    private static final String TAG = "DVRApplication";

    private static DVRApplication sInstance;

    private List<BaseActivity> mCurActivitys;
    private DaoSession mDaoSession;
    public static final boolean ENCRYPTED = false;
    private GDReceiver gdReceiver = new GDReceiver();
    private LockScreenReceiver mLockScreenReceiver = new LockScreenReceiver();

    @Override
    public void onCreate() {
        Logger.i(TAG, "------onCreate");
        super.onCreate();
        mCurActivitys = new ArrayList<>();
        getDaoSession();
        sInstance = this;

        IntentFilter filter = new IntentFilter();
        filter.addAction(GDReceiver.AUTONAVI_STANDARD_BROADCAST_SEND);
        filter.addAction(GDReceiver.AUTONAVI_STANDARD_BROADCAST_RECV);
        registerReceiver(gdReceiver,filter);

        IntentFilter filter1 = new IntentFilter();
        filter1.addAction(Intent.ACTION_SCREEN_ON);
        filter1.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(mLockScreenReceiver,filter1);

        initImageLoader(this);
    }


    public static DVRApplication getInstance() {
        return sInstance;
    }

    public BaseDVR getDVR() {
        //Logger.i(TAG, "------getDVR");
        if (mDVR == null) {
            mDVR = DVRBuilder.build(this);
        }
        return mDVR;
    }

    public void setInvalid(boolean invalid){
        mLockScreenReceiver.setInvalid(invalid);
    }

    public void reset() {
        for (BaseActivity activity : mCurActivitys) {
            if (activity instanceof RecordActivity) {
                activity.finish();
            }
        }

        Logger.i(TAG, "------reset");
        DVRPreference.getInstance(getApplicationContext()).reset();
        if (mDVR != null) {
            mDVR.release();
            mDVR = null;
        }
    }

    public void sleep() {
        if (mDVR != null) {
            mDVR.release();
            mDVR = null;
        }
    }


    private DaoSession initDatabase() {
        DaoMaster.DevOpenHelper helper = new DaoMaster.DevOpenHelper
                (getApplicationContext(), ENCRYPTED ? "dvr-db-encrypted" : "dvr-db");
        Database db = ENCRYPTED ? helper.getEncryptedWritableDb("super-secret") : helper
                .getWritableDb();
        return new DaoMaster(db).newSession();
    }


    public DaoSession getDaoSession() {
        synchronized(this){
           if(mDaoSession == null){
              mDaoSession = initDatabase();
           }
           return mDaoSession;
        }
    }

    public void addActivity(BaseActivity activity) {
        if (!mCurActivitys.contains(activity)) {
            mCurActivitys.add(activity);
            Logger.d(TAG, "addActivity  size=" + mCurActivitys.size());
        }
    }

    public void removeActivity(BaseActivity activity) {

        if (mCurActivitys.contains(activity)) {
            mCurActivitys.remove(activity);
            Logger.d(TAG, "removeActivity  size=" + mCurActivitys.size() + "class name = " +
                    activity.getClass().getSimpleName());
        }
    }

    public void exit() {
        if (mCurActivitys.size() > 0) {
            for (BaseActivity activity : mCurActivitys) {
                activity.finish();
            }
            mCurActivitys.clear();
        }

        if (mDVR != null) {
            mDVR.release();
            mDVR = null;
        }
    }

    public static void initImageLoader(Context context) {
        // This configuration tuning is custom. You can tune every option, you may tune some of them,
        // or you can create default configuration by
        //  ImageLoaderConfiguration.createDefault(this);
        // method.
        ImageLoaderConfiguration.Builder config = new ImageLoaderConfiguration.Builder(context);
        config.threadPriority(Thread.NORM_PRIORITY - 2);
        config.denyCacheImageMultipleSizesInMemory();
        config.diskCacheFileNameGenerator(new Md5FileNameGenerator());
        config.diskCacheSize(50 * 1024 * 1024); // 50 MiB
        config.tasksProcessingOrder(QueueProcessingType.LIFO);
        config.defaultDisplayImageOptions(new DisplayImageOptions.Builder()
                .showImageForEmptyUri(R.mipmap.ic_launcher)
                .showImageOnFail(R.mipmap.ic_launcher)
                .showImageOnLoading(R.mipmap.ic_launcher).build());
        // config.writeDebugLogs(); // Remove for release app

        // Initialize ImageLoader with configuration.
        ImageLoader.getInstance().init(config.build());
    }
}
