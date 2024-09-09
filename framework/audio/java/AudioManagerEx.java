package android.media;

import android.content.Context;
import android.media.AudioManager;
import android.os.SystemProperties;
import android.util.Log;
import android.provider.Settings;

import java.util.ArrayList;

public class AudioManagerEx extends AudioManager {

   /* define audio device name */
    public static final String AUDIO_NAME_CODEC     = "AUDIO_CODEC";
    public static final String AUDIO_NAME_AC107     = "AUDIO_AC107";
    public static final String AUDIO_NAME_HDMI      = "AUDIO_HDMI";
    public static final String AUDIO_NAME_OWA     = "AUDIO_OWA";

    /* define type of device */
    public static final String AUDIO_INPUT_TYPE     = "audio_devices_in";
    public static final String AUDIO_OUTPUT_TYPE    = "audio_devices_out";
    public static final String AUDIO_INPUT_ACTIVE   = "audio_devices_in_active";
    public static final String AUDIO_OUTPUT_ACTIVE  = "audio_devices_out_active";

    private static final String TAG = "AudioManagerEx";

    /* control the raw data mode */
    private static final String PROP_RAWDATA_KEY            =  "mediasw.sft.rawdata";
    private static final String PROP_RAWDATA_MODE_PCM       =  "PCM";
    private static final String PROP_RAWDATA_MODE_HDMI_RAW  =  "HDMI_RAW";
    private static final String PROP_RAWDATA_MODE_OWA_RAW =  "OWA_RAW";
    private static final String PROP_RAWDATA_DEFAULT_VALUE  =  PROP_RAWDATA_MODE_PCM;
    private final Context mContextEx;
    private static final boolean enable_close_hdmiplug = false;

   public AudioManagerEx(Context ctx) {
       super(ctx);
       mContextEx = ctx;
       Log.d(TAG,"AudioManagerEx");
    }

    /* get audio devices list(the devices which are supported)
    *  @param devType  the audio device type,maybe in/out
    */
    public ArrayList<String> getAudioDevices(String devType){
        if(!devType.equals(AUDIO_INPUT_TYPE) && !devType.equals(AUDIO_OUTPUT_TYPE)){
            return null;
        }
        int length = 0;
        ArrayList<String> audioDevList = new ArrayList<String>();
        String list = getParameters(devType);
        if(list == null)
            return null;
        Log.d(TAG,"type " + devType + "  list " + list);
        String[] audioList = list.split(",");
        for (String audio: audioList) {
            length  = audio.length();
            if (audio.contains("="))
                audio = audio.substring(0, length-1);
            if (!"".equals(audio)) {
                audioDevList.add(audio);
            }
        }
        return audioDevList;
    }

    /* get current active devices */
    /* @param devType  the audio device type
    *  @return the current list of the active device
    */
    public ArrayList<String> getActiveAudioDevices(String devType){
        if(!devType.equals(AUDIO_INPUT_ACTIVE) && !devType.equals(AUDIO_OUTPUT_ACTIVE)){
            return null;
        }
        int length = 0;
        ArrayList<String> audioDevList = new ArrayList<String>();
        String list = getParameters(devType);
        if(list == null)
            return null;
        Log.d(TAG,"type " + devType + "  list " + list);
        String[] audioList = list.split(",");
        for (String audio: audioList) {
            length  = audio.length();
            if (audio.contains("="))
                audio = audio.substring(0, length-1);
            if (!"".equals(audio)) {
                audioDevList.add(audio);
            }
        }
        return audioDevList;
    }
    /* set audio devices active
    * @param devices
    * @param state  must be AUDIO_INPUT_ACTIVE or AUDIO_OUTPUT_ACTIVE
    */
    public void setAudioDeviceActive(ArrayList<String> dev, String state){
        if((!state.equals(AUDIO_INPUT_ACTIVE) && !state.equals(AUDIO_OUTPUT_ACTIVE)) ||
            dev == null)
        return;

        String audio = null;
        ArrayList<String> devices = (ArrayList<String>) dev.clone();
        Log.d(TAG, "state=" + state + ",dev=" + dev);
        boolean enablePassThrough = Settings.System.getInt(mContextEx.getContentResolver(),
                Settings.System.ENABLE_PASS_THROUGH, 0) == 1;
        Log.d(TAG,"enablePassThrough = " + enablePassThrough);
        if (enablePassThrough && state.equals(AUDIO_OUTPUT_ACTIVE)) {
            boolean usbConnected = false;
            for(String dev_name:devices){
                if(dev_name.contains("USB")){
                    usbConnected = true;
                    audio = dev_name;
                    Log.d(TAG,"USB Audio Output Device " + dev_name +" is Connect!");
                    break;
                }
            }
            if(usbConnected){
                SystemProperties.set(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_PCM);
                setParameter(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_PCM);
            }else{
                if(enable_close_hdmiplug){
                    if(devices.contains(AUDIO_NAME_HDMI)){
                        Log.d(TAG,"AUDIO_NAME_HDMI");
                        audio = AUDIO_NAME_HDMI;
                        SystemProperties.set(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_HDMI_RAW);
                        setParameter(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_HDMI_RAW);
                    }else if (devices.contains(AUDIO_NAME_OWA)) {
                        Log.d(TAG,"AUDIO_NAME_OWA");
                        audio = AUDIO_NAME_OWA;
                        SystemProperties.set(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_OWA_RAW);
                        setParameter(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_OWA_RAW);
                    } else if (devices.contains(AUDIO_NAME_CODEC)) {
                        Log.d(TAG,"AUDIO_NAME_CODEC");
                        audio = AUDIO_NAME_CODEC;
                        SystemProperties.set(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_PCM);
                        setParameter(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_PCM);
                    }
                }
                else{
                    if(devices.contains(AUDIO_NAME_HDMI) /*&& hdmi*/){
                        Log.d(TAG,"AUDIO_NAME_HDMI");
                        audio = AUDIO_NAME_HDMI;
                        SystemProperties.set(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_HDMI_RAW);
                        setParameter(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_HDMI_RAW);
                    }else if (devices.contains(AUDIO_NAME_OWA)) {
                        Log.d(TAG,"AUDIO_NAME_OWA");
                        audio = AUDIO_NAME_OWA;
                        SystemProperties.set(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_OWA_RAW);
                        setParameter(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_OWA_RAW);
                    } else if (devices.contains(AUDIO_NAME_CODEC)) {
                        Log.d(TAG,"AUDIO_NAME_CODEC");
                        audio = AUDIO_NAME_CODEC;
                        SystemProperties.set(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_PCM);
                        setParameter(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_PCM);
                    }
                }
            }
        } else {
            for (String device : devices) {
                if (audio == null) {
                    audio = device;
                } else {
                audio = audio + "," + device;
                }
            }
        }
        Log.d(TAG, "  audio=" + audio);
        if (!enablePassThrough) {
            SystemProperties.set(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_PCM);
            setParameter(PROP_RAWDATA_KEY, PROP_RAWDATA_MODE_PCM);
        }
        setParameter(state,audio);
        //save audio out device
        //if(state.equals(AUDIO_OUTPUT_ACTIVE)){
            //Settings.System.putString(mContextEx.getContentResolver(), Settings.System.AUDIO_OUTPUT_CHANNEL, audio);
            //Log.d(TAG, "Update Settings.System.AUDIO_OUTPUT_CHANNEL, now save audio is " + audio);
        //}
    }

}

