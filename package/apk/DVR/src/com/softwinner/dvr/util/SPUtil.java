package com.softwinner.dvr.restructure.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Created by xubaipei on 2016/9/8.
 */
public class SPUtil {

    private static final String SP_NAME = "setting_configs";
    private static final String DEFA_STRING = "";
    private static final Long DEFA_LONG = 0L;
    private static final int DEFA_INT = 1;
    private static final int DEFA_FLOAT = 0;
    private static final boolean DEFA_BOOLEAN = false;

    public static boolean setString(Context context, String key,String content) {
        return put(context,key,content);
    }

    public static String getString(Context context,String key) {
        return get(context,key,DEFA_STRING);
    }
    public static boolean setBoolean(Context context, String key,boolean value) {
        return put(context,key,value);
    }

    public static boolean getBoolean(Context context,String key) {
        return get(context,key,DEFA_BOOLEAN);
    }
    public static boolean setLong(Context context, String key,long value) {
        return put(context,key,value);
    }

    public static long getLong(Context context,String key) {
        return get(context,key,DEFA_LONG);
    }
    public static boolean setFloat(Context context, String key,float content) {
        return put(context,key,content);
    }

    public static float getFloat(Context context,String key) {
        return get(context,key,DEFA_FLOAT);
    }
    public static boolean setInteger(Context context, String key,Integer content) {
        return put(context,key,content);
    }

    public static int getInteger(Context context,String key) {
        return get(context,key,DEFA_INT);
    }

    public static boolean put(Context context,String key,Object value){
        SharedPreferences sp = context.getSharedPreferences(SP_NAME, 0);
        SharedPreferences.Editor editor = sp.edit();
        if (value instanceof String) {
            editor.putString(key, (String) value);
        } else if (value instanceof Integer) {
            editor.putInt(key, (Integer) value);
        } else if (value instanceof Boolean) {
            editor.putBoolean(key, (Boolean) value);
        } else if (value instanceof Float) {
            editor.putFloat(key, (Float) value);
        } else if (value instanceof Long) {
            editor.putLong(key, (Long) value);
        }
        return editor.commit();
    }

    public static <T> T get(Context context,String key,Object defalutValue){
        SharedPreferences sp = context.getSharedPreferences(SP_NAME, 0);
        Object value = null;
        if (defalutValue instanceof String) {
            value = sp.getString(key, (String) defalutValue);
        } else if (defalutValue instanceof Integer) {
            value = sp.getInt(key, (Integer) defalutValue);
        } else if (defalutValue instanceof Boolean) {
            value = sp.getBoolean(key, (Boolean) defalutValue);
        } else if (defalutValue instanceof Float) {
            value = sp.getFloat(key, (Float) defalutValue);
        } else if (defalutValue instanceof Long) {
            value = sp.getLong(key, (Long) defalutValue);
        }
        return (T)value;
    }

    public static void remove(Context context,String key) {
        SharedPreferences sp = context.getSharedPreferences(SP_NAME, 0);
        SharedPreferences.Editor editor = sp.edit();
        editor.remove(key);
    }
}