package com.softwinner.awvideoin.audio;

import android.content.Context;
import android.media.AudioDevicePort;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioPatch;
import android.media.AudioPortConfig;
import android.media.AudioSystem;
import android.os.SystemProperties;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class AudioHelper {
    private static final String TAG = "AudioHelper";
    private static final String PARAM_AUDIO_DEVICE_IN_ACTIVE = "audio_devices_in_active";

    public static final String PROP_STORE_APPLIED_PATCH_ID = "persist.sys.awvideoin.applied_video_patch_id";

    private final AudioManager mAudioManager;
    private int mSampleRateHz;
    private AudioPatch mCurrentAppliedAudioPatch = null;

    public AudioHelper(Context context) {
        mAudioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        mCurrentAppliedAudioPatch = loadApplied();
    }

    /**
     * 加载已经设置的数据
     */
    private AudioPatch loadApplied() {
        final String appliedPatch = SystemProperties.get(PROP_STORE_APPLIED_PATCH_ID);
        if (appliedPatch == null || appliedPatch.isBlank()) {
            return null;
        }
        try {
            final int appliedPatchId = Integer.parseInt(appliedPatch);

            ArrayList<AudioPatch> patches = new ArrayList<AudioPatch>();
            if (AudioManager.listAudioPatches(patches) != AudioManager.SUCCESS) {
                Log.e(TAG, "AudioManager.listAudioPatches fail");
                return null;
            }

            for (AudioPatch patch : patches) {
                if (patch.id() == appliedPatchId) {
                    return patch;
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "loadApplied Fail", e);
        }
        return null;
    }


    public void startAudio(int sampleRateHz) {
        if (mCurrentAppliedAudioPatch != null && mSampleRateHz == sampleRateHz) {
            Log.d(TAG, "startAudio ignore: ");
            return;
        }
        Log.d(TAG, "startAudio sampleRateHz= "+sampleRateHz);

        mSampleRateHz = sampleRateHz;
        setDpAudioPatch();
    }

    public void stopAudio() {
        if (mCurrentAppliedAudioPatch != null) {
            Log.d(TAG, "stopAudio");
            AudioManager.releaseAudioPatch(mCurrentAppliedAudioPatch);
            mCurrentAppliedAudioPatch = null;
        }
    }

    private AudioDevicePort findAudioDevicePort(int type) {
        if (type == AudioManager.DEVICE_NONE) {
            return null;
        }
        ArrayList<AudioDevicePort> devicePorts = new ArrayList<>();
        if (AudioManager.listAudioDevicePorts(devicePorts) != AudioManager.SUCCESS) {
            return null;
        }
        for (AudioDevicePort port : devicePorts) {
            if (port.type() == type) {
                return port;
            }
        }
        return null;
    }

    private void findAudioSinkFromAudioPolicy(List<AudioDevicePort> sinks) {
        sinks.clear();
        ArrayList<AudioDevicePort> devicePorts = new ArrayList<>();
        if (AudioManager.listAudioDevicePorts(devicePorts) != AudioManager.SUCCESS) {
            return;
        }
        int sinkDevice = mAudioManager.getDevicesForStream(AudioManager.STREAM_MUSIC);
        for (AudioDevicePort port : devicePorts) {
            if ((port.type() & sinkDevice) != 0 &&
                    (port.type() & AudioSystem.DEVICE_BIT_IN) == 0) {
                sinks.add(port);
            }
        }
    }

    private void setDpAudioPatch() {
        Log.d(TAG, "setDpAudioPatch");
        stopAudio();

        int sampleRate = 48000;
        if (mSampleRateHz > 0) {
            sampleRate = mSampleRateHz;
        }
        Log.d(TAG, "setDpAudioPatch sampleRate=" + sampleRate);


	AudioDevicePort audioSource = findAudioDevicePort(AudioManager.DEVICE_IN_HDMI);
	AudioPortConfig sourceConfig = audioSource.buildConfig(sampleRate, AudioFormat.CHANNEL_IN_STEREO,
        	AudioFormat.ENCODING_PCM_16BIT, null);
        List<AudioDevicePort> audioSinks = new ArrayList<>();
        findAudioSinkFromAudioPolicy(audioSinks);
        List<AudioPortConfig> sinkConfigs = new ArrayList<>();
        for (AudioDevicePort audioSink : audioSinks) {
            AudioPortConfig sinkConfig = audioSink.activeConfig();
            sinkConfig = audioSink.buildConfig(sampleRate, AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT, null);
            sinkConfigs.add(sinkConfig);
        }
        AudioPatch[] audioPatchArray = new AudioPatch[1];
        AudioManager.createAudioPatch(
                audioPatchArray,
                new AudioPortConfig[]{sourceConfig},
                sinkConfigs.toArray(new AudioPortConfig[sinkConfigs.size()]));
        mCurrentAppliedAudioPatch = audioPatchArray[0];
        Log.i(TAG, "setDpAudioPatch sourceConfig: " + sourceConfig + ", sinkConfigs: " + sinkConfigs + " currentAppliedAudioPatch=" + mCurrentAppliedAudioPatch);
        if (mCurrentAppliedAudioPatch != null) {
            SystemProperties.set(PROP_STORE_APPLIED_PATCH_ID, String.valueOf(mCurrentAppliedAudioPatch.id()));
        }
    }


}
