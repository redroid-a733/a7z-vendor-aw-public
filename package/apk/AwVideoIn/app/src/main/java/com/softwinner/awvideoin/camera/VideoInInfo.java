package com.softwinner.awvideoin.camera;

public class VideoInInfo {
    private final String cameraId;
    private final String deviceType;
    private final int width;
    private final int height;
    private final String format;
    private final int degree;

    private final int facing;
    private final int jpegOrientation;
    private final int audioSampleRate;

    public VideoInInfo(String cameraId, String deviceType, int width, int height, String format, int degree, int facing, int jpegOrientation, int audioSampleRate) {
        this.cameraId = cameraId;
        this.deviceType = deviceType;
        this.width = width;
        this.height = height;
        this.format = format;
        this.degree = degree;
        this.facing = facing;
        this.jpegOrientation = jpegOrientation;
        this.audioSampleRate = audioSampleRate;
    }

    public String getCameraId() {
        return cameraId;
    }


    public String getDeviceType() {
        return deviceType;
    }


    public int getDegree() {
        return degree;
    }


    public int getFacing() {
        return facing;
    }


    public int getJpegOrientation() {
        return jpegOrientation;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public String getFormat() {
        return format;
    }

    public int getAudioSampleRate() {
        return audioSampleRate;
    }

    @Override
    public String toString() {
        return "CameraCfg{" +
                "cameraId='" + cameraId + '\'' +
                ", deviceType='" + deviceType + '\'' +
                ", degree=" + degree +
                ", facing=" + facing +
                ", jpegOrientation=" + jpegOrientation +
                ", audioSampleRate=" + audioSampleRate +
                '}';
    }
}