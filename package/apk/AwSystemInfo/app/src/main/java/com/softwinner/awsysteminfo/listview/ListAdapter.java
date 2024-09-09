package com.softwinner.awsysteminfo.listview;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.softwinner.awsysteminfo.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

public class ListAdapter extends BaseAdapter {
    private final static String TAG = "ListAdapter";

    private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);
    private static final boolean ISDEBUG = true;
    private void debug(String msg) {
        if (DEBUG || ISDEBUG)
            Log.d(TAG, msg);
    }

    private HashMap infoMap = new HashMap<String, String>();
    private ArrayList infoList = new ArrayList<String>();
    private Context mContext;

    public ListAdapter(Context context) {
        mContext = context;
    }

    @Override
    public int getCount() {
        if (infoList.isEmpty()) {
            return 0;
        }
        return infoList.size();
    }

    @Override
    public Object getItem(int i) {
        return infoList.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        LayoutInflater inflater = LayoutInflater.from(mContext);
        View v = inflater.inflate(R.layout.list_item, null);
        TextView textName = v.findViewById(R.id.name);
        String key = infoList.get(i).toString();
        textName.setText(key);

        TextView textData = v.findViewById(R.id.content);
        String value = infoMap.get(key).toString();
        textData.setText(value);
        return v;
    }

    public void setInfo(HashMap map) {
        this.infoMap = map;
        infoList.clear();
        Iterator iterator = infoMap.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next().toString();
            if (!infoList.contains(key)) {
                infoList.add(key);
                debug("key= " + key);
            }
        }
    }
}
