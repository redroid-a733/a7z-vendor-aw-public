/*
 * Copyright (C) 2011 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.soundrecorder;

import java.io.File;
import java.io.FileDescriptor;
import java.io.IOException;

import android.content.Context;
import java.net.URISyntaxException;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.media.MediaPlayer.OnCompletionListener;
import android.media.MediaPlayer.OnErrorListener;
import android.os.ParcelFileDescriptor;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.provider.MediaStore;
import android.net.Uri;
import android.os.Bundle;
import java.net.URI;
import android.os.Environment;
import android.util.Log;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.text.TextUtils;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;


public class Mp3Recorder extends Recorder {
    static final String PCM_FILE_NAME = "SoundRecorder.pcm";
    private static final String TAG = "Mp3Recorder";
    private final static int AUDIO_INPUT = MediaRecorder.AudioSource.MIC;
    private final static int AUDIO_SAMPLE_RATE = 44100;
    private final static int AUDIO_CHANNEL = AudioFormat.CHANNEL_IN_MONO;
    private final static int AUDIO_ENCODING = AudioFormat.ENCODING_PCM_16BIT;

    private int mBufferSizeInBytes = 0;
    private AudioRecord mAudioRecord;
    private File mPcmFile = null;
    private int mMaxAmplitude = 0;

    @Override
    public int getMaxAmplitude() {
        if (mState != RECORDING_STATE)
            return 0;
        return mMaxAmplitude;
    }

    private void setOutputFilebyUri(Uri uri,Context context) {
        closeVideoFileDescriptor();
        ContentResolver contentResolver = context.getContentResolver();
        try {
            mVideoFileDescriptor = contentResolver.openFileDescriptor(uri, "rw");
            mPcmFile = new File(context.getFilesDir(), PCM_FILE_NAME);
        } catch (java.io.FileNotFoundException ex) {
            Log.e(TAG, "setOutputFile error:"+ ex.toString());
        }
    }

    @Override
    public void startRecording(int outputfileformat, String extension, Context context,Uri uri) {
        stop();

        mSampleStart = System.currentTimeMillis();
        setState(RECORDING_STATE);
        new Thread(new Runnable() {
            @Override
            public void run() {
                mBufferSizeInBytes = AudioRecord.getMinBufferSize(AUDIO_SAMPLE_RATE, AUDIO_CHANNEL, AUDIO_ENCODING);
                mAudioRecord = new AudioRecord(AUDIO_INPUT, AUDIO_SAMPLE_RATE,
                        AUDIO_CHANNEL, AUDIO_ENCODING, mBufferSizeInBytes);
                mAudioRecord.startRecording();
                setOutputFilebyUri(uri,context);
                native_init_mp3(mBufferSizeInBytes);
                writePcmDataToFile();
            }
        }).start();
    }

    private void writePcmDataToFile() {
        byte[] audiodata = new byte[mBufferSizeInBytes];
        int readsize = 0;

        try(FileOutputStream fos = new FileOutputStream(mVideoFileDescriptor.getFileDescriptor())) {
            while (mState == RECORDING_STATE) {
                readsize = mAudioRecord.read(audiodata, 0, mBufferSizeInBytes);
                if (AudioRecord.ERROR_INVALID_OPERATION != readsize) {
                    try {
                        mMaxAmplitude = 0;
                        native_convert_pcm_to_mp3(audiodata, readsize, fos.getFD());
                        for (int i = 0; i < readsize / 2; i++) {
                            short curSample = (short)(audiodata[i*2] | audiodata[i*2+1] << 8);
                            if (curSample > mMaxAmplitude) {
                                mMaxAmplitude = curSample;
                            }
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "AudioRecord error:" + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "writePcmDataToFile error:" + e);
        }
    }

    @Override
    public void stopRecording(boolean isFromUser) {
        // this method is invoked anywhere，but only need to calc value when user stopped
        if (isFromUser) {
            mSampleLength = (int)( (System.currentTimeMillis() - mSampleStart)/1000 );
        }
        setState(IDLE_STATE);
        if (mAudioRecord == null)
            return;

        try {
            mAudioRecord.stop();
        } catch (RuntimeException e) {
            Log.w(TAG, "Catch RuntimeException on MediaRecorder.stop() due to a call " +
                    "immediately after MediaRecorder.start().");
        }
        mAudioRecord.release();
        mAudioRecord = null;
        native_destroy_mp3();
    }

    private native void native_convert_pcm_to_mp3(byte[] audio_data, int buffer_size, FileDescriptor mp3_file);
    private native void native_init_mp3(int buffer_size);
    private native void native_destroy_mp3();
}
