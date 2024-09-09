package com.allwinnertech.socs;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class MainTestActivity extends Activity {

    protected static final int UPDATE_ETH_RESULT = 0x01;
    protected static final int UPDATE_ETH_FINISH = 0x02;
    protected static final String TAG = "MainTestActivity";
    TextView mCpuid_platform;
    TextView mCpuid_chipid;
    TextView mCpuid_ictype;
    TextView mCpuid_reason;
    TextView mCpuid_custtype;
    TextView mEthernetCmd;
    WebView mEthRes;
    View mCpuiditem;
    View mEthiditem;
    Handler mHandler = new Handler(){
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
            case UPDATE_ETH_RESULT:
                break;
            case UPDATE_ETH_FINISH:
                if (mEthernetCmd != null) {
                    Log.d(TAG,"load eth result url");
                    mEthRes.loadUrl("file:///sdcard/eth_result.html");
                }
                break;
            }
        }
    };

    void hideCpuidTestItem(boolean hide){
        mCpuiditem = this.findViewById(R.id.cpuiditem);
        if(hide)
            mCpuiditem.setVisibility(View.GONE);
        else
            mCpuiditem.setVisibility(View.VISIBLE);
    }
    void initAndStartCpuidTestItem(){
        mCpuid_platform = (TextView) this.findViewById(R.id.platform);
        mCpuid_chipid = (TextView) this.findViewById(R.id.chipid);
        mCpuid_ictype = (TextView) this.findViewById(R.id.ictype);
        mCpuid_reason = (TextView) this.findViewById(R.id.reason);
        mCpuid_custtype = (TextView) this.findViewById(R.id.custtype);
        final ChipidInfo cpuid = new ChipidInfo();
        /*Thread cpuinfoThread = new Thread(){
            @Override
            public void run(){

            }
        };
        cpuinfoThread.start();*/
        String[] info = cpuid.getChipType();
        Log.d(TAG,"mCpuid_chipid = " + info[1]);
        Log.d(TAG,"mCpuid_reason = " +info[3]);
        mCpuid_platform.setText(info[0]);
        mCpuid_chipid.setText(info[1]);
        mCpuid_ictype.setText(info[2]);
        mCpuid_ictype.setTextColor(Color.RED);
        mCpuid_reason.setText(info[3]);
        mCpuid_custtype.setText(info[4]);
    }


    void initAndStartEthTestItem(){
        mEthernetCmd = (TextView) this.findViewById(R.id.ethoutput);
        mEthRes = (WebView) this.findViewById(R.id.ethresult);
        Log.d("SysIntf","start run ethpkt");
        RootThread rt = new RootThread("/system/bin/ethpkt",mHandler);
        rt.start();
    }
    void hideEthTestItem(boolean hide){
        mEthiditem = this.findViewById(R.id.ethitem);
        if(hide)
            mEthiditem.setVisibility(View.GONE);
        else
            mEthiditem.setVisibility(View.VISIBLE);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        hookWebView();
        setContentView(R.layout.activity_main_test);
        TestsConfig tc = new TestsConfig();
        tc.loadAllConfigFromFile(this.getFilesDir() + "/config.json");
        if(tc.getEnableCpuidTest()){
            hideCpuidTestItem(false);
            initAndStartCpuidTestItem();
        }else{
            hideCpuidTestItem(true);
        }
        if(tc.getEnableEthTest()){
            hideEthTestItem(false);
            initAndStartEthTestItem();
        }else{
            hideEthTestItem(true);
        }

    }

    public static void hookWebView() {
        int sdkInt = Build.VERSION.SDK_INT;
        try {
            Class<?> factoryClass = Class.forName("android.webkit.WebViewFactory");
            Field field = factoryClass.getDeclaredField("sProviderInstance");
            field.setAccessible(true);
            Object sProviderInstance = field.get(null);
            if (sProviderInstance != null) {
                Log.i(TAG,"sProviderInstance isn't null");
                return;
            }

            Method getProviderClassMethod;
            if (sdkInt > 22) {
                getProviderClassMethod = factoryClass.getDeclaredMethod("getProviderClass");
            } else if (sdkInt == 22) {
                getProviderClassMethod = factoryClass.getDeclaredMethod("getFactoryClass");
            } else {
                Log.i(TAG,"Don't need to Hook WebView");
                return;
            }
            getProviderClassMethod.setAccessible(true);
            Class<?> factoryProviderClass = (Class<?>) getProviderClassMethod.invoke(factoryClass);
            Class<?> delegateClass = Class.forName("android.webkit.WebViewDelegate");
            Constructor<?> delegateConstructor = delegateClass.getDeclaredConstructor();
            delegateConstructor.setAccessible(true);
            if(sdkInt < 26){//低于Android O版本
                Constructor<?> providerConstructor = factoryProviderClass.getConstructor(delegateClass);
                if (providerConstructor != null) {
                    providerConstructor.setAccessible(true);
                    sProviderInstance = providerConstructor.newInstance(delegateConstructor.newInstance());
                }
            } else {
                @SuppressLint("SoonBlockedPrivateApi") Field chromiumMethodName = factoryClass.getDeclaredField("CHROMIUM_WEBVIEW_FACTORY_METHOD");
                chromiumMethodName.setAccessible(true);
                String chromiumMethodNameStr = (String)chromiumMethodName.get(null);
                if (chromiumMethodNameStr == null) {
                    chromiumMethodNameStr = "create";
                }
                Method staticFactory = factoryProviderClass.getMethod(chromiumMethodNameStr, delegateClass);
                if (staticFactory!=null){
                    sProviderInstance = staticFactory.invoke(null, delegateConstructor.newInstance());
                }
            }

            if (sProviderInstance != null){
                field.set("sProviderInstance", sProviderInstance);
                Log.i(TAG,"Hook success!");
            } else {
                Log.i(TAG,"Hook failed!");
            }
        } catch (Throwable e) {
            Log.w(TAG,e);
        }
    }
}
