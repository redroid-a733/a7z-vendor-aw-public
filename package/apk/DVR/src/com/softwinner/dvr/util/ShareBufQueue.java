package com.softwinner.dvr.util;

import android.os.MemoryFile;
import android.os.SystemClock;
import android.util.Log;

import java.io.FileDescriptor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;


public class ShareBufQueue {
    public final String TAG = "ShareBufQueue-APP";
    public static final int HEAD_INFO_LEN = 20;
    //
    public static final int BUF_QUEUE_NATIVE_STATUS_POS = 1;
    public static final int BUF_QUEUE_APP_STATUS_POS = 2;
    public static final int BUF_QUEUE_CAPCITY_POS = 3;

    public static final int BUF_QUEUE_ACTIVE = 0;
    public static final int BUF_QUEUE_CLOSE = 1;
    //
    public static final int BUF_STATUS_POS = 0;
    public static final int BUF_MSG_TYPE_POS = 1;
    public static final int BUF_DATA_SIZE_POS = 2;
    public static final int BUF_DATA_POS = 6;
    //
    public static final int BUF_CAN_WRITE = 0;
    public static final int BUF_CAN_READ = 1;

    public static final int MSG_TYPE_DEFAULT = 0x00;
    public static final int MSG_TYPE_MAIN_H264_STEAM = 0x01;
    public static final int MSG_TYPE_SUB_H264_STEAM = 0x02;
    public static final int MSG_TYPE_AUDIO_STEAM = 0x03;


    public static final int H264_BUF_SIZE = 256*1024;//256kb
    public static final int BUF_QUEUE_SIZE = 8;

    public int mShareBufQueueCapcity = 0;
    private MemoryFile mMemoryFile;
    int mBufSize;
    int mTotalSize;
    int mIndex = 0;
    boolean mClose = false;
    Lock mLock = new ReentrantLock();
    String mName;

    static public class Message{
        public int type = 0;
        public byte[] data;
        public int dataSize;

        public Message() {
        }

        public Message(int type, byte[] data) {
            this.type = type;
            this.data = data;
        }
    }

    public ShareBufQueue(MemoryFile memoryFile) {
        mMemoryFile = memoryFile;
        mTotalSize = memoryFile.length();
        mShareBufQueueCapcity = BUF_QUEUE_SIZE;
        mBufSize = (mTotalSize - HEAD_INFO_LEN) / BUF_QUEUE_SIZE;
        mName = "default";
    }

    public ShareBufQueue(String name) {
        int size = BUF_QUEUE_SIZE * H264_BUF_SIZE + HEAD_INFO_LEN ;
        try {
            mMemoryFile = new MemoryFile(name,size);
        }catch (Exception e){
            e.printStackTrace();
        }
        mTotalSize = mMemoryFile.length();
        mBufSize = H264_BUF_SIZE;
        mShareBufQueueCapcity = BUF_QUEUE_SIZE;
        mName = name;
//        Log.d(TAG,"ShareBufSize:"+(mTotalSize/1024)+"kb  bufSize:"+mBufSize+" Capcity:"+mShareBufQueueCapcity);
        byte[] headInfo = new byte[HEAD_INFO_LEN];
        headInfo[BUF_QUEUE_CAPCITY_POS] = (byte)mShareBufQueueCapcity;
        try {
            mMemoryFile.writeBytes(headInfo,0,0,headInfo.length);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    byte[] intValue = new byte[4];
    byte[] zeros = new byte[4];
    byte[] value = new byte[1];
    Message message = new Message(0,new byte[2*(H264_BUF_SIZE+HEAD_INFO_LEN)]);
    int mPopWaitTime = 0;
    public final int MAX_WAIT_TIME = 20;

    public Message pop(){
        mLock.lock();
        message.dataSize = 0;
        message.type = 0;

        if(mClose)
        {
            mLock.unlock();
            Log.e(TAG,"return pop cause close");
            return message;
        }

        try{
            int addr = HEAD_INFO_LEN + mIndex * mBufSize;
            int status = BUF_CAN_WRITE;
            int nativeStatus = BUF_QUEUE_ACTIVE;
            while(status != BUF_CAN_READ){
                SystemClock.sleep(30);
                mMemoryFile.readBytes(value,BUF_QUEUE_NATIVE_STATUS_POS,0,value.length);
                nativeStatus = value[0];
                if(nativeStatus != BUF_QUEUE_ACTIVE){
                    mLock.unlock();
                    Log.e(TAG,"return pop cause native not active!");
                    return message;
                }
                mMemoryFile.readBytes(value,addr+BUF_STATUS_POS,0,value.length);
                status = value[0];
               if(status != BUF_CAN_READ){
                   mPopWaitTime++;
                   if(mPopWaitTime >= MAX_WAIT_TIME){
                      Log.e(TAG+mName,"pop empty msg!!!"+" index:"+mIndex+" status:"+status);
                      mPopWaitTime = 0;
                   }
                   SystemClock.sleep(100);
               }
            }
            mPopWaitTime = 0;

            mMemoryFile.readBytes(value,addr+BUF_MSG_TYPE_POS,0,value.length);
            int msgType = value[0];
            Arrays.fill(intValue,(byte)0);
            mMemoryFile.readBytes(intValue,addr+BUF_DATA_SIZE_POS,0,intValue.length);
            int size = byteToInt(intValue);
            mMemoryFile.readBytes(message.data,addr+BUF_DATA_POS,0,size);
            mMemoryFile.writeBytes(zeros,0,addr+BUF_DATA_SIZE_POS,zeros.length);

            // buf can write reset buf;
            value[0] = BUF_CAN_WRITE;
            mMemoryFile.writeBytes(value,0,addr+BUF_STATUS_POS,value.length);

            //output
            message.type = msgType;
            message.dataSize = size;

//            mMemoryFile.readBytes(bufHeadInfo,addr+BUF_STATUS_POS,0,bufHeadInfo.length);
//            Log.d(TAG,"index:"+mIndex+" pop message type:"+message.type+" message.data:"+message.data.length+" addr:"+(addr+BUF_STATUS_POS) +" status:"+bytesToHexString(bufHeadInfo));
            mIndex++;
            if (mIndex >= mShareBufQueueCapcity){
                mIndex = 0;
            }
        }catch (Exception e){
            e.printStackTrace();
            Log.e(TAG,"pop message error:",e);
        }
        mLock.unlock();
        return message;
    }

    public void close(){
        // 先停止native
        mLock.lock();
        try {
            mMemoryFile.writeBytes(new byte[]{BUF_QUEUE_CLOSE},0,BUF_QUEUE_APP_STATUS_POS,1);
        }catch (Exception e){
            e.printStackTrace();
            Log.e(TAG,"error",e);
            return;
        }
//        byte[] status = new byte[4];
//        while (status[BUF_QUEUE_NATIVE_STATUS_POS] != BUF_QUEUE_CLOSE){
//            try {
//                mMemoryFile.readBytes(status,0,0,status.length);
//                SystemClock.sleep(10);
//                Log.e(TAG,"status："+status[BUF_QUEUE_NATIVE_STATUS_POS]);
//            }catch (Exception e){
//                e.printStackTrace();
//                return;
//            }
//        }
        mMemoryFile.close();
        mClose = true;
        mLock.unlock();
    }


    private int byteToInt(byte[] bytes)
    {
        int ret = 0;
        int bit_arithmetic = 0;
        int len = bytes.length;
        for(int i = 0;i < len;i++){
            int tmp = bytes[i] & 0xFF;
            bit_arithmetic = (len - i - 1) * 8;
            ret += (tmp << bit_arithmetic);
        }
        return ret;
    }

    private byte[] writeInt(byte[] bytes,int value)
    {
        for (int i = 0;i < bytes.length;i++){
            bytes[i] = (byte)(value >> ((bytes.length - 1 - i)*8));
        }
        return bytes;
    }

    public static String bytesToHexString(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder("");
        if (src == null || src.length <= 0) {
            return null;
        }
        for (int i = 0; i < src.length; i++) {
            int v = src[i] & 0xFF;
            stringBuilder.append("0x");

            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
            if (i != src.length-1) {
                stringBuilder.append(",");
            }
        }
        return stringBuilder.toString();
    }

    public FileDescriptor getFileDescriptor(){
        try {
            Method getFileDescriptorMethod = mMemoryFile.getClass().getDeclaredMethod("getFileDescriptor");
            if (getFileDescriptorMethod != null) {
                FileDescriptor fd = (FileDescriptor) getFileDescriptorMethod.invoke(mMemoryFile);
                return fd;
            } else {
                Logger.e(TAG, "err:getFileDescriptorMethod is null");
            }
        }catch (Exception e){
            Logger.e(TAG, "err:getFileDescriptorMethod",e);
            e.printStackTrace();
        }
        return null;
    }

    public int getMemSize(){
        return mMemoryFile.length();
    }
}
