package com.softwinner.awvideoin.camera;

import android.os.SystemProperties;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 属性解析得到源信息
 */
public class VideoInInfoPropParser {
    private static final String VIDEO_HDMI_INFO_PROP = "sys.video_hdmi_info";
    private static final String VIDEO_DPIN_INFO_PROP = "sys.video_dpin_info";
    private static final String VIDEO_HDMI_ONLINE_PROP = "sys.video_hdmi_status";
    private static final String VIDEO_DPIN_ONLINE_PROP = "sys.video_dpin_status";
    public static final String REGEX = "(\\d+)-(\\d+)x(\\d+)(?:-(\\d+))?@([A-Za-z0-9]+)";
    public static final Pattern PATTERN = Pattern.compile(REGEX);


    public static VideoInInfo hdmiInInfo() {
        return getInfo(VIDEO_HDMI_INFO_PROP, "HDMI IN");
    }

    public static VideoInInfo dpInInfo() {
        return getInfo(VIDEO_DPIN_INFO_PROP, "DP IN");
    }

    private static VideoInInfo getInfo(String prop, String type) {
        //deviceId + "-"+ width + "x" + height + "@" + format
        //"1-1920x1080-444999@88"
        String info = SystemProperties.get(prop);

        if (info == null || info.isEmpty()) {
            return null;
        }
        Matcher matcher = PATTERN.matcher(info);
        if (!matcher.find()) {
            return null;
        }
        //100-1920x1080-44100@60, 100, 1920, 1080, 44100
        final String cameraId = matcher.group(1);
        final int width = Integer.parseInt(matcher.group(2));
        final int height = Integer.parseInt(matcher.group(3));
        final String audioSampleRateText = matcher.group(4);
        final String format = matcher.group(5);
        int audioSampleRate = -1;

        if (audioSampleRateText != null && !audioSampleRateText.isEmpty()) {
            audioSampleRate = Integer.parseInt(audioSampleRateText);
        }
        return new VideoInInfo(cameraId,
                type,
                width,
                height,
                format,
                0,
                0,
                0,
                audioSampleRate
        );


    }
}
