package com.softwinner.awvideoin.audio;
import android.content.Context;
import android.media.AudioDevicePort;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioPatch;
import android.media.AudioPortConfig;
import android.media.AudioSystem;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class AudioHelper {
    private static final String TAG = "AudioHelper";
    private static final String PARAM_AUDIO_DEVICE_IN_ACTIVE = "audio_devices_in_active";


    private final Context context;
    private final AudioManager mAudioManager;
    private final AudioModePatch mDpAudioPatch = new AudioModePatch();

    public AudioHelper(Context context) {
        this.context = context;
        mAudioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

    }


    public void startAudio() {
        setDpAudioPatch();
    }
    public void stopAudio() {
        if (mDpAudioPatch.audioPatch != null) {
            Log.d(TAG, "stopAudio");
            mAudioManager.releaseAudioPatch(mDpAudioPatch.audioPatch);
            mDpAudioPatch.audioPatch = null;
        }
    }
    private AudioDevicePort findAudioDevicePort(int type) {
        if (type == AudioManager.DEVICE_NONE) {
            return null;
        }
        ArrayList<AudioDevicePort> devicePorts = new ArrayList<>();
        if (mAudioManager.listAudioDevicePorts(devicePorts) != AudioManager.SUCCESS) {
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
        if (mAudioManager.listAudioDevicePorts(devicePorts) != AudioManager.SUCCESS) {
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
        if (mDpAudioPatch.audioPatch != null) {
            mAudioManager.releaseAudioPatch(mDpAudioPatch.audioPatch);
            mDpAudioPatch.audioPatch = null;
        }

        ArrayList<AudioPatch> patches = new ArrayList<AudioPatch>();
        if (AudioManager.listAudioPatches(patches) != AudioManager.SUCCESS) {
            Log.i(TAG, "AudioManager.listAudioPatches fail");
            return;
        }

        for (int i = 0; i < patches.size(); i++) {
            AudioPatch patch = patches.get(i);
            AudioPortConfig[] sources = patch.sources();
            AudioPortConfig[] sinks = patch.sinks();
            if ((sources != null) && (sources.length > 0) && (sinks != null) && (sinks.length > 0)) {
                if (sources[0].samplingRate() == 48000 && sinks[0].samplingRate() == 48000) {
                    Log.i(TAG, "sourceConfig: " + sources[0] + "  sources.length = " + sources.length);
                    Log.i(TAG, "sinkConfigs: " + sinks[0] + "  sink.length = " + sinks.length);
                    mAudioManager.releaseAudioPatch(patch);
                }
            }
        }

        //mAudioManager.setParameter(PARAM_AUDIO_DEVICE_IN_ACTIVE, "HDMIIN");
        //mDpAudioPatch.audioSource = findAudioDevicePort(AudioManager.DEVICE_IN_BUILTIN_MIC);

        mDpAudioPatch.audioSource = findAudioDevicePort(AudioManager.DEVICE_IN_HDMI);
        AudioPortConfig sourceConfig = mDpAudioPatch.audioSource.buildConfig(48000, AudioFormat.CHANNEL_IN_STEREO,
                AudioFormat.ENCODING_PCM_16BIT, null);
        mDpAudioPatch.audioSink = new ArrayList<>();
        findAudioSinkFromAudioPolicy(mDpAudioPatch.audioSink);
        List<AudioPortConfig> sinkConfigs = new ArrayList<>();
        for (AudioDevicePort audioSink : mDpAudioPatch.audioSink) {
            AudioPortConfig sinkConfig = audioSink.activeConfig();
            sinkConfig = audioSink.buildConfig(48000, AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT, null);
            sinkConfigs.add(sinkConfig);
        }
        AudioPatch[] audioPatchArray = new AudioPatch[]{mDpAudioPatch.audioPatch};
        mAudioManager.createAudioPatch(
                audioPatchArray,
                new AudioPortConfig[]{sourceConfig},
                sinkConfigs.toArray(new AudioPortConfig[sinkConfigs.size()]));
        Log.i(TAG, "sourceConfig: " + sourceConfig + ", sinkConfigs: " + sinkConfigs);
        mDpAudioPatch.audioPatch = audioPatchArray[0];
    }

    /**
     * 音频相关类，用于处理外接输入源音频，通过调用底层接口实现
     */

    private static class AudioModePatch {
        public AudioDevicePort audioSource;
        public List<AudioDevicePort> audioSink;
        public AudioPatch audioPatch = null;
    }
}
