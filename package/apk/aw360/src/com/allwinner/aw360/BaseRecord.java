package com.allwinner.aw360;

import android.hardware.Camera;

public abstract class BaseRecord
{
    protected boolean misRecording;
    protected boolean misRecordError;
    protected boolean misWaterMark;

    public abstract boolean initRecord(Camera camera,String path,int format,int width,int height,int fps,int rate);

    public abstract void startRecord(Camera camera);

    public abstract void stopRecord(Camera camera);

    public abstract void startRecordNextFile(Camera camera,String path);

    public abstract boolean isHasSignal();

    public abstract boolean isRecordError();

    public abstract void setWaterMark(boolean isWaterMark);

    public boolean isRecording()
    {
        return misRecording;
    }
}
