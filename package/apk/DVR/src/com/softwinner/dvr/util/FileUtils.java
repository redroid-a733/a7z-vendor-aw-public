package com.softwinner.dvr.util;

import android.text.TextUtils;

import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.dao.ImageFile;
import com.softwinner.dvr.dao.VideoFile;
import com.softwinner.dvr.dao.VideoFileDao;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

/**
 * Created by aw on 20-3-22.
 */

public class FileUtils {
    private static final String TAG = FileUtils.class.getSimpleName();

    public static int release(String fileName, long size) {
        Logger.d(TAG, "ftruncate fileName:" + fileName);
        return ftruncate(fileName, size);
    }

    public static int create(String fileName, long size) {
        System.loadLibrary("nativefile");
        Logger.d(TAG, "fallocate fileName:" + fileName + ",size=" + size);
        synchronized (TAG) {
            return fallocate(fileName, size);
        }
    }

    public static native int ftruncate(String fileName, long size);

    public static native int fallocate(String fileName, long size);


    public synchronized static void updateFileList() {
        Logger.i(TAG, "start updateFileList() ");
        DVRApplication.getInstance().getDaoSession().getVideoFileDao().deleteAll();
        updateFrontFileList();
        updateReverseFileList();
        updateLeftFileList();
        updateRightFileList();
        updateLockFileList();
        updateInnerFileList();
        updateUnderFileList();
        DVRApplication.getInstance().getDaoSession().getImageFileDao().deleteAll();
        updateImageFileList();
        Logger.i(TAG, "end updateFileList() ");
    }

    private static void updateFrontFileList() {
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getFrontVideoPath());
        if (!file.exists()) {
            file.mkdirs();
            return;
        }
        File[] videoFiles = file.listFiles();
        List<VideoFile> videoFileList = new ArrayList<>();
        for (File tmp : videoFiles) {
            String name = tmp.getName();
            if (name.endsWith(".ts") || name.endsWith(".mp4")) {
                VideoFile videoFile = new VideoFile(null, name, tmp.getAbsolutePath(), 0);
                videoFileList.add(videoFile);
            }
        }
        if (videoFileList.size() > 0) {
            DVRApplication.getInstance().getDaoSession().getVideoFileDao().insertInTx
                    (videoFileList);
        }
    }

    private static void updateReverseFileList() {
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getReverseVideoPath());
        if (!file.exists()) {
            file.mkdirs();
            return;
        }
        File[] videoFiles = file.listFiles();
        List<VideoFile> videoFileList = new ArrayList<>();
        for (File tmp : videoFiles) {
            String name = tmp.getName();
            if (name.endsWith(".ts") || name.endsWith(".mp4")) {
                VideoFile videoFile = new VideoFile(null, name, tmp.getAbsolutePath(), 1);
                videoFileList.add(videoFile);
            }
        }
        if (videoFileList.size() > 0) {
            DVRApplication.getInstance().getDaoSession().getVideoFileDao().insertInTx
                    (videoFileList);
        }
    }

    private static void updateLeftFileList() {
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getLeftVideoPath());
        if (!file.exists()) {
            file.mkdirs();
            return;
        }
        File[] videoFiles = file.listFiles();
        List<VideoFile> videoFileList = new ArrayList<>();
        for (File tmp : videoFiles) {
            String name = tmp.getName();
            if (name.endsWith(".ts") || name.endsWith(".mp4")) {
                VideoFile videoFile = new VideoFile(null, name, tmp.getAbsolutePath(), 2);
                videoFileList.add(videoFile);
            }
        }
        if (videoFileList.size() > 0) {
            DVRApplication.getInstance().getDaoSession().getVideoFileDao().insertInTx
                    (videoFileList);
        }
    }

    private static void updateRightFileList() {
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getRightVideoPath());
        if (!file.exists()) {
            file.mkdirs();
            return;
        }
        File[] videoFiles = file.listFiles();
        List<VideoFile> videoFileList = new ArrayList<>();
        for (File tmp : videoFiles) {
            String name = tmp.getName();
            if (name.endsWith(".ts") || name.endsWith(".mp4")) {
                VideoFile videoFile = new VideoFile(null, name, tmp.getAbsolutePath(), 3);
                videoFileList.add(videoFile);
            }
        }
        if (videoFileList.size() > 0) {
            DVRApplication.getInstance().getDaoSession().getVideoFileDao().insertInTx
                    (videoFileList);
        }
    }

    private static void updateLockFileList() {
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getLockPath());
        if (!file.exists()) {
            file.mkdirs();
            return;
        }
        File[] videoFiles = file.listFiles();
        List<VideoFile> videoFileList = new ArrayList<>();
        for (File tmp : videoFiles) {
            String name = tmp.getName();
            if (name.endsWith(".ts") || name.endsWith(".mp4")) {
                VideoFile videoFile = new VideoFile(null, name, tmp.getAbsolutePath(), 4);
                videoFileList.add(videoFile);
            }
        }
        if (videoFileList.size() > 0) {
            DVRApplication.getInstance().getDaoSession().getVideoFileDao().insertInTx
                    (videoFileList);
        }
    }

    private static void updateInnerFileList() {
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getInnerVideoPath());
        if (!file.exists()) {
            file.mkdirs();
            return;
        }
        File[] videoFiles = file.listFiles();
        List<VideoFile> videoFileList = new ArrayList<>();
        for (File tmp : videoFiles) {
            String name = tmp.getName();
            if (name.endsWith(".ts") || name.endsWith(".mp4")) {
                VideoFile videoFile = new VideoFile(null, name, tmp.getAbsolutePath(), 5);
                videoFileList.add(videoFile);
            }
        }
        if (videoFileList.size() > 0) {
            DVRApplication.getInstance().getDaoSession().getVideoFileDao().insertInTx
                    (videoFileList);
        }
    }

    private static void updateUnderFileList() {
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getUnderVideoPath());
        if (!file.exists()) {
            file.mkdirs();
            return;
        }
        File[] videoFiles = file.listFiles();
        List<VideoFile> videoFileList = new ArrayList<>();
        for (File tmp : videoFiles) {
            String name = tmp.getName();
            if (name.endsWith(".ts") || name.endsWith(".mp4")) {
                VideoFile videoFile = new VideoFile(null, name, tmp.getAbsolutePath(), 6);
                videoFileList.add(videoFile);
            }
        }
        if (videoFileList.size() > 0) {
            DVRApplication.getInstance().getDaoSession().getVideoFileDao().insertInTx
                    (videoFileList);
        }
    }

    private static void updateImageFileList() {
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getPhotoPath());
        if (!file.exists()) {
            file.mkdirs();
            return;
        }
        File[] videoFiles = file.listFiles();
        List<ImageFile> imageFileList = new ArrayList<>();
        for (File tmp : videoFiles) {
            String name = tmp.getName();
            if (name.endsWith(".jpg")) {
                ImageFile imageFile = new ImageFile(null, name, tmp.getAbsolutePath());
                imageFileList.add(imageFile);
            }
        }
        if (imageFileList.size() > 0) {
            DVRApplication.getInstance().getDaoSession().getImageFileDao().insertInTx
                    (imageFileList);
        }
    }

    public static List<ImageFile> getImageFileList() {
        File file = new File(DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getPhotoPath());
        Logger.i(TAG, "getImageFileList----file=" + file);
        if (!file.exists()) {
            file.mkdirs();
            return null;
        }
        File[] videoFiles = file.listFiles();
        List<ImageFile> imageFileList = new ArrayList<>();
        for (File tmp : videoFiles) {
            String name = tmp.getName();
            boolean isValidFile = tmp.length() > 0; // TODO 照片低概率出现0kb，原因待进一步排查
            if (name.endsWith(".jpg") && isValidFile) {
                ImageFile imageFile = new ImageFile(null, name, tmp.getAbsolutePath());
                imageFileList.add(imageFile);
            }
        }
        if (imageFileList.size() > 0) {
            DVRApplication.getInstance().getDaoSession().getImageFileDao().insertInTx
                    (imageFileList);
        }
        return  imageFileList;
    }

    public static List<VideoFile> getFrontVideoFiles() {
        String fileName = DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getFrontVideoPath();
        File file = new File(fileName);
        if (!file.exists()) {
            file.mkdirs();
            return null;
        }
        return DVRApplication.getInstance().getDaoSession().getVideoFileDao().queryBuilder()
                .where(VideoFileDao.Properties.Type.eq(0)).list();
    }

    public static List<VideoFile> getVideoFilesByPath(String path) {
        Logger.i(TAG, "getVideoFilesByPath----path=" + path);
        if (TextUtils.isEmpty(path)) {
            Logger.e(TAG, "getVideoFilesByPath----path isEmpty");
            return null;
        }

        if (path.contains("f_")) {
            return getFrontVideoFiles();
        } else if (path.contains("b_")) {
            return getReverseVideoFiles();
        } else if (path.contains("r_")) {
            return getRightVideoFiles();
        } else if (path.contains("l_")) {
            return getLeftVideoFiles();
        } else if (path.contains("i_")) {
            return getInnerVideoFiles();
        } else if (path.contains("u_")) {
            return getUnderVideoFiles();
        }
        Logger.e(TAG, "getVideoFilesByPath----return null");
        return null;
    }

    public static List<VideoFile> getReverseVideoFiles() {
        String fileName = DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getReverseVideoPath();
        File file = new File(fileName);
        if (!file.exists()) {
            file.mkdirs();
            return null;
        }
        return DVRApplication.getInstance().getDaoSession().getVideoFileDao().queryBuilder()
                .where(VideoFileDao.Properties.Type.eq(1)).list();
    }

    public static List<VideoFile> getLeftVideoFiles() {
        String fileName = DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getLeftVideoPath();
        File file = new File(fileName);
        if (!file.exists()) {
            file.mkdirs();
            return null;
        }
        return DVRApplication.getInstance().getDaoSession().getVideoFileDao().queryBuilder()
                .where(VideoFileDao.Properties.Type.eq(2)).list();
    }

    public static List<VideoFile> getRightVideoFiles() {
        String fileName = DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getRightVideoPath();
        File file = new File(fileName);
        if (!file.exists()) {
            file.mkdirs();
            return null;
        }
        return DVRApplication.getInstance().getDaoSession().getVideoFileDao().queryBuilder()
                .where(VideoFileDao.Properties.Type.eq(3)).list();
    }

    public static List<VideoFile> getLockVideoFiles() {
        String fileName = DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getLockPath();
        File file = new File(fileName);
        if (!file.exists()) {
            file.mkdirs();
            return null;
        }
        return DVRApplication.getInstance().getDaoSession().getVideoFileDao().queryBuilder()
                .where(VideoFileDao.Properties.Type.eq(4)).list();
    }

    //Get the video files of th left front of the car
    public static List<VideoFile> getInnerVideoFiles() {
        String fileName = DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getInnerVideoPath();
        File file = new File(fileName);
        if (!file.exists()) {
            file.mkdirs();
            return null;
        }
        return DVRApplication.getInstance().getDaoSession().getVideoFileDao().queryBuilder()
                .where(VideoFileDao.Properties.Type.eq(5)).list();
    }

    //Get the video files of th left back of the car
    public static List<VideoFile> getUnderVideoFiles() {
        String fileName = DVRPreference.getInstance(DVRApplication.getInstance()
                .getApplicationContext()).getUnderVideoPath();
        File file = new File(fileName);
        if (!file.exists()) {
            file.mkdirs();
            return null;
        }
        return DVRApplication.getInstance().getDaoSession().getVideoFileDao().queryBuilder()
                .where(VideoFileDao.Properties.Type.eq(6)).list();
    }

    public static boolean addFile(String fileName) {
        Logger.i(TAG, "addFile----:" + fileName + " enter");
        File file = new File(fileName);
        if (!file.isFile()) {
            try {
                file.createNewFile();
            } catch (IOException ex) {
                Logger.e(TAG, "addFile----:" + fileName + " error", ex);
            }
        }
        if (!file.exists()) {
            Logger.e(TAG, "addFile----:" + fileName + " is not exists");
            return false;
        }

        if (fileName.endsWith(".ts") || fileName.endsWith(".mp4")) {
            int type = 0;
            if (DVRPreference.getInstance(DVRApplication.getInstance().getApplicationContext())
                    .getFrontVideoPath().contains(file.getParent())) {
                type = 0;
            } else if (DVRPreference.getInstance(DVRApplication.getInstance()
                    .getApplicationContext()).getReverseVideoPath().contains(file.getParent())) {
                type = 1;
            } else if (DVRPreference.getInstance(DVRApplication.getInstance()
                    .getApplicationContext()).getLeftVideoPath().contains(file.getParent())) {
                type = 2;
            } else if (DVRPreference.getInstance(DVRApplication.getInstance()
                    .getApplicationContext()).getRightVideoPath().contains(file.getParent())) {
                type = 3;
            } else if (DVRPreference.getInstance(DVRApplication.getInstance()
                    .getApplicationContext()).getLockPath().contains(file.getParent())) {
                type = 4;
            } else if (DVRPreference.getInstance(DVRApplication.getInstance()
                    .getApplicationContext()).getInnerVideoPath().contains(file.getParent())) {
                type = 5;
            } else if (DVRPreference.getInstance(DVRApplication.getInstance()
                    .getApplicationContext()).getUnderVideoPath().contains(file.getParent())) {
                type = 6;
            }
            Logger.i(TAG, "addFile----type=" + type);
            VideoFile videoFile = new VideoFile(null, file.getName(), fileName, type);
            DVRApplication.getInstance().getDaoSession().getVideoFileDao().insert(videoFile);
        } else if (fileName.endsWith("jpg")) {
            ImageFile imageFile = new ImageFile(null, file.getName(), fileName);
            DVRApplication.getInstance().getDaoSession().getImageFileDao().insert(imageFile);
        }
        return true;
    }

    public static void removeVideoFile(String file) {
        if (TextUtils.isEmpty(file)) {
            return;
        }
        VideoFile videoFile = DVRApplication.getInstance().getDaoSession().getVideoFileDao()
                .queryBuilder().where(VideoFileDao.Properties.Path.eq(file)).unique();
        if (videoFile == null) {
            return;
        }

        DVRApplication.getInstance().getDaoSession().getVideoFileDao().delete(videoFile);
    }

    public static boolean checkFileExists(String file) {
        return new File(file).exists();
    }
}
