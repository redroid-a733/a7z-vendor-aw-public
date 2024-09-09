package com.softwinner.qrscanner.model;

import android.util.Pair;

import com.softwinner.qrscanner.data.ResultDataType;

import java.io.Serializable;

/**
 * Created by
 *
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/9/6 16:04
 */
public class ResultModel implements Serializable {
    private final static String TAG = "ConnectConfig";
    private static final long serialVersionUID = 999L;

    private StringBuilder showResult = new StringBuilder();
    public int getType() {
        return type;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    private String uri = "";

    private int type = ResultDataType.TYPE_DEFAULT;

    public void setType(int type) {
        this.type = type;
    }

    public StringBuilder getShowResult() {
        return showResult;
    }
    public void setShowResult(StringBuilder showResult) {
        this.showResult = showResult;
    }
}
