package com.allwinner.aw360;

import java.lang.reflect.Method;

import android.hardware.Camera;
import android.util.Log;

import com.allwinner.aw360.BaseRecord;

public class HD360Record extends BaseRecord
{
    static final String TAG = "HD360Record";
    @Override
    public boolean initRecord(Camera camera,String path,int format,int width,int height,int fps,int rate)
    {
        boolean bret = false;
        if(camera!=null)
        {
            try
            {
                Class cls = Camera.class;
                Method initRecord =
                        cls.getMethod("awCamRecInit", String.class, int.class, int.class, int.class, int.class, int.class, int.class, int.class);
                Log.d(TAG, "awCamRecInit start");
                initRecord.invoke(camera, path, format, width, height, fps, rate, 0, 0);
                bret= true;
                Log.d(TAG,"awCamRecInit end");
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
        return bret;
    }

    @Override
    public synchronized void startRecord(Camera camera)
    {
       //  TODO Auto-generated method stub
        if (camera == null && misRecording)
        {
            return;
        }

        try
        {
            Class cls= Camera.class;
            Method startRecord = cls.getMethod("awCamRecStart");
            Log.d(TAG,"awCamRecStart start");
            startRecord.invoke(camera);
            misRecording = true;
            Log.d(TAG,"awCamRecStart end");
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public synchronized void stopRecord(Camera camera)
    {
       //  TODO Auto-generated method stub
        if (camera == null&&!misRecording)
        {
            return;
        }

        try
        {
            Class cls = Camera.class;
            Method stopRecord = cls.getMethod("awCamRecStop");
            Log.d(TAG,"awCamRecStop start");
            stopRecord.invoke(camera);
            Log.d(TAG,"awCamRecStop end");
            Method awCamRecRelease = cls.getMethod("awCamRecRelease");
            Log.d(TAG,"awCamRecRelease start");
            awCamRecRelease.invoke(camera);
            misRecording = false;
            Log.d(TAG,"awCamRecRelease end");
        }
        catch (Exception e)
        {
            misRecording = false;
            e.printStackTrace();
        }

    }

    @Override
    public void startRecordNextFile(Camera camera,String path)
    {
        // TODO Auto-generated method stub
        if (camera == null  && !misRecording)
        {
            return;
        }

        try
        {
            Class cls = Camera.class;
            Method stopRecord = cls.getMethod("awCamRecStartNextFile", String.class);
            Log.d(TAG,"awCamRecStartNextFile start");
            stopRecord.invoke(camera, path);
            Log.d(TAG,"awCamRecStartNextFile end");
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public boolean isHasSignal()
    {
       //  TODO Auto-generated method stub
        return true;
//        boolean isHasSignal=false;
//        try
//        {
//            Object obj = ReflectUtil.invokeStatic(Hardware.class, "getMipiPanoramaSignal", null, null);
//            if (obj != null&&(Integer)obj==0)
//            {
//                isHasSignal=true;
//            }
//        }
//        catch (Exception e)
//        {
//            e.printStackTrace();
//           //  handle exception
//        }
//
//        return isHasSignal;
    }

    @Override
    public boolean isRecordError()
    {
        // TODO Auto-generated method stub
        return misRecordError;
    }

    @Override
    public void setWaterMark(boolean isWaterMark)
    {
       //  TODO Auto-generated method stub
        if(misWaterMark!=isWaterMark)
        {
            misWaterMark = isWaterMark;
        }
    }

}
