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
    public static final Pattern PATTERN = Pattern.compile("(\\S+)-(\\d+)x(\\d+)@(\\S+)");


    public static VideoInInfo hdmiInInfo(){
        return getInfo(VIDEO_HDMI_INFO_PROP,"HDMI IN");
    }
    public static VideoInInfo dpInInfo(){
        return getInfo(VIDEO_DPIN_INFO_PROP,"DP IN");
    }
    private static VideoInInfo getInfo(String prop,String type) {
        //deviceId + "-"+ width + "x" + height + "@" + format
        //"1-1920x1080@88"
        String info = SystemProperties.get(prop);

        if (info == null || info.isEmpty()) {
            return null;
        }
        Matcher matcher = PATTERN.matcher(info);
        if (!matcher.find()) {
            return null;
        }

        return new VideoInInfo(matcher.group(1),
                type,
                Integer.parseInt(matcher.group(2)),
                Integer.parseInt(matcher.group(3)),
                matcher.group(4),
                0,
                0,
                0
        );


    }
}
