package com.softwinner.camera.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.OrientationEventListener;
import android.view.Surface;
import android.view.WindowManager;
import android.graphics.Point;
import android.app.Activity;
import android.app.KeyguardManager;

import com.softwinner.camera.R;
import com.softwinner.camera.data.Contants.PictureRatioStr;
import com.softwinner.camera.utils.CameraUtils;
import com.softwinner.camera.utils.SharedPreferencesUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class CameraData {
    private static final String TAG = "CameraData";
    private static CameraData mInstance = null;
    private int mSreenWidth;
    private int mScreenHeight;
    private int mViewVissableHeight_4_TO_3;
    private int mViewVissableHeight_16_TO_9;
    private int mViewVissableHeight_18_TO_9;
    private int mViewVissableHeight_1_TO_1;
    private float mDensity;
    private int mPreviewWidth = 640;
    private int mPreviewHieght = 480;
    Point mPreviewSize;
    Point mPictureSize;
    private HashMap<Integer, List<Point>> mSupportedPictureSizes = new HashMap();
    private HashMap<Integer, List<Point>> mSupportedPreviewSizes = new HashMap();
    private HashMap<Integer, List<Point>> mSupportedVideoSizes = new HashMap();
    private Contants.ModeType mModeType = Contants.ModeType.AutoMode;
    private int mFlashMode = Contants.FlashMode.FLASH_OFF;
    private WindowManager mWindowManager;
    private int mOrientation = OrientationEventListener.ORIENTATION_UNKNOWN;
    private int mDisplayRotation = 0;
    private int mThumbnailSize;
    private int mSensorOrientation = 0;
    private int mVideoQuality = 0;
    private SharedPreferences mSp;
    private Contants.FilterType mFilterType = Contants.FilterType.YUV;
    private boolean mFaceBeautyOn = false;
    private String mPath;
    private SharedPreferences mSharedPreferences;
    private SharedPreferences.Editor editor;
    private boolean mIsFaceHandle = false;
    private Context mContext;
    private Activity mActivity;
    private double[] mRatioPictrue = {(double) (4f / 3f), (double) (16f / 9f), (double) (18f / 9f), (double) (1f / 1f)};
    private String[] mVideoStrRatio = {Contants.VideoRatioStr.VIDEO_RATIO_STR_480P, Contants.VideoRatioStr.VIDEO_RATIO_STR_720P,
            Contants.VideoRatioStr.VIDEO_RATIO_STR_1080P, Contants.VideoRatioStr.VIDEO_RATIO_STR_4K};
    private List<String> mBackSupportedVideoQuality = new ArrayList<>();
    private List<String> mFrontSupportedVideoQuality = new ArrayList<>();
    private List<String> mFrontSupportedPictureQuality = new ArrayList<>();
    private List<String> mBackSupportedPictureQuality = new ArrayList<>();
    private Map<String, Point> mPictureQualityPointMap = new HashMap<>();
    private String mBackDefaultPictureQuality;
    private String mFrontDefaultPictureQuality;
    private Uri mUri;
    private boolean mIsFlashAvailable;
    private boolean mIsCaoturePano = false;
    private boolean mMosaicFrameProcessorInitialized = false;
    private float mMaxZoom = 400f;
    private boolean mIsSupportZoom = false;
    private Handler mCameraHandler;
    private CameraManager mCameraManager;
    private int mFrontCameraId =-1;
    private int mBackCameraId =-1;
    private boolean mIsPreviewStart = false;
    private boolean mCanChangeMode = true;
    private int mFrontCameraOrientation;
    private int mBackCameraOrientation;
    private int mIntentQuality = -1;
    private int mSeconds = -1;
    private long mRequestedSizeLimit = -1;
    private Uri mPhotoUri;
    private boolean mIsStorageError;
    private int mOrientationCompensation;
    private long mCaptureTime = 0;
    private String mCustomText="";
    private boolean mIsImageCaptureIntent;
    private boolean mIsVideoCaptureIntent;
    private boolean mSecureCamera;
    private String mStickerName ="";
    private int mSmoothProgress;
    private int mWhiteProgress;
    private int mBigeyeProgress;
    private int mFaceliftProgress;
    private boolean mFaceAdjustVisibility;
    private boolean mHasFrontCamera;
    private boolean mHasBackCamera;

    private CameraData() {

    }

    public synchronized static CameraData getInstance() {
        if (mInstance == null) {
            mInstance = new CameraData();
            return mInstance;
        } else {
            return mInstance;
        }
    }

    public void setActivity(Activity activity) {
        mActivity = activity;
    }

    public void initData(Context context) {
        mContext = context;
        DisplayMetrics metrics = new DisplayMetrics();
        mWindowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        mWindowManager.getDefaultDisplay().getMetrics(metrics);
        mSp = PreferenceManager.getDefaultSharedPreferences(context);
        mSharedPreferences = context.getSharedPreferences("data", Context.MODE_PRIVATE);
        editor = mSharedPreferences.edit();
        mDensity = metrics.density;
        mThumbnailSize = (int) ((float) context.getResources().getDimensionPixelOffset(R.dimen.thumbnail_size));
        // mSreenWidth = Math.min(metrics.heightPixels, metrics.widthPixels);
        // mScreenHeight = Math.max(metrics.heightPixels, metrics.widthPixels);
        Point point = new Point();
        mActivity.getDisplay().getRealSize(point);
        mSreenWidth = Math.min(point.x, point.y);
        mScreenHeight = Math.max(point.x, point.y);
        Log.i(TAG, "mSreenSize" + mSreenWidth + "x" + mScreenHeight + " mThumbnailSize " + mThumbnailSize + "mDensity" + mDensity);
        mViewVissableHeight_4_TO_3 = (int) (mSreenWidth * (4 / 3f));
        mViewVissableHeight_16_TO_9 = (int) (mSreenWidth * (16 / 9f));
        mViewVissableHeight_18_TO_9 = (int) (mSreenWidth * (18 / 9f));
        mViewVissableHeight_1_TO_1 = mSreenWidth;
        //updateCameraRatio(getCurrentRadioStr());
    }

    public int getSreenWidth() {
        return mSreenWidth;
    }

    public int getScreenHeight() {
        return mScreenHeight;
    }

    public int getScreenHeight_4_TO_3() {
        return mViewVissableHeight_4_TO_3;
    }

    public int getViewVissableHeight() {
        int cameraRatio;
        cameraRatio = getCameraRatio();
        if (cameraRatio == Contants.CameraRatio.RATIO_4_TO_3) {
            return mViewVissableHeight_4_TO_3;
        } else if (cameraRatio == Contants.CameraRatio.RATIO_16_TO_9) {
            return mViewVissableHeight_16_TO_9;
        } else if (cameraRatio == Contants.CameraRatio.RATIO_18_TO_9) {
            return mViewVissableHeight_18_TO_9;
        } else if (cameraRatio == Contants.CameraRatio.RATIO_1_TO_1) {
            return mViewVissableHeight_1_TO_1;
        } else {
            return mViewVissableHeight_4_TO_3;
        }
    }

    public boolean showReferenceLine() {
        return mSp.getBoolean("reference_line", false);
    }

    public boolean getIsSaveLocation() {
        if (CameraUtils.checkHasNotLocationPermission(mContext)) {
            return false;
        }
        return mSp.getBoolean(Contants.KEY_SAVE_POSITION, true);
    }
    public boolean getIsTimeWaterSign() {
        return mModeType == Contants.ModeType.AutoMode && mSp.getBoolean(Contants.KEY_TIME_WATERSIGN, false);
    }
    public String getModelWaterSignType() {
        return mSp.getString(Contants.KEY_MODEL_WATERSIGN, Contants.MODEL_WATERSIGN_DEFAULT_VALUE);
    }
    public boolean getFirstOpenCamera() {
        return mSharedPreferences.getBoolean("first_open_camera", true);
    }

    public boolean getIsOpenManualExposure() {
        return mSp.getBoolean(Contants.KEY_IS_OPEN_MANUAL_EXPOSURE, false);
    }

    public boolean getIsFrontCameraMirror() {
        return mSp.getBoolean(Contants.KEY_IS_FRONT_CAMERA_MIRROR, true);
    }

    public boolean getIsPhotoLockShow() {
        return mSp.getBoolean(Contants.KEY_IS_PHOTO_LOCK_SHOW, true);
    }

    public int getManualExposure() {
        return getIsOpenManualExposure()
                ? mSharedPreferences.getInt(Contants.KEY_MANUAL_EXPOSURE, Contants.MANUAL_EXPOSURE_DEFAULT)
                : Contants.MANUAL_EXPOSURE_DEFAULT;
    }

    public void setManualExposure(int exposureValue) {
        editor.putInt(Contants.KEY_MANUAL_EXPOSURE, exposureValue);
        editor.commit();
    }

    public void setFirstOpenCamera(boolean isFirstOpenCamera) {
        editor.putBoolean("first_open_camera", isFirstOpenCamera);
        editor.commit();
    }

    public void setCaptureFlashMode(int flashMode) {
        mFlashMode = flashMode;
        SharedPreferencesUtils.setParam(mContext, "captureflashmode",flashMode);
    }

    public int getCaptureFlashMode() {
        return (int) SharedPreferencesUtils.getParam(mContext, "captureflashmode", 0);
    }
    public void setVideoFlashMode(int flashMode) {
        mFlashMode = flashMode;
        SharedPreferencesUtils.setParam(mContext, "videoflashmode",flashMode);
    }

    public int getVideoFlashMode() {
        return (int) SharedPreferencesUtils.getParam(mContext, "videoflashmode", 0);
    }
    public void setIsFaceHandle(boolean isFaceHandle) {

        mIsFaceHandle = isFaceHandle;
    }

    public boolean getIsFaceHandle() {
        return mIsFaceHandle;
    }

    public void setIsFlashAvailable(boolean isFlashAvailable) {
        mIsFlashAvailable = isFlashAvailable;
    }

    public boolean getIsFlashAvailable() {
        return mIsFlashAvailable;
    }

    public float getDensity() {
        return mDensity;
    }

    public void setPreviewSize(int width, int height) {
        mPreviewWidth = width;
        mPreviewHieght = height;
        if (mPreviewSize == null) {
            mPreviewSize = new Point();
        }
        mPreviewSize.x = mPreviewWidth;
        mPreviewSize.y = mPreviewHieght;
        Log.i(TAG, "setPreviewSize: " + mPreviewSize);
    }

    public int getPreviewBufSize() {
        PixelFormat pixelInfo = new PixelFormat();
        PixelFormat.getPixelFormatInfo(PixelFormat.RGB_888, pixelInfo);
        // TODO: remove this extra 32 byte after the driver bug is fixed.
        return (mPreviewWidth * mPreviewHieght * pixelInfo.bitsPerPixel / 8) + 32;
    }

    public void setPictureSize(int width, int height) {
        if (mPictureSize == null) {
            mPictureSize = new Point();
        }
        mPictureSize.x = width;
        mPictureSize.y = height;
        Log.i(TAG, "setPictureSize: " + mPictureSize);
    }

    public void setPhotoUri(Uri uri) {
        mPhotoUri = uri;
    }

    public Uri getPhotoUri() {
        return mPhotoUri;
    }
    public void setPhotoPath(String path) {
        mPath = path;
    }

    public String getPhotoPath() {
        return mPath;
    }
    public int getPreviewWidth() {
        return mPreviewWidth;
    }

    public int getPreviewHeight() {
        return mPreviewHieght;
    }

    public Point getPreviewSize() {
        return mPreviewSize;
    }

    public Point getPictureSize() {
        return mPictureSize;
    }

    public void setOrientation(int rotation) {
        mOrientation = roundOrientation(rotation, mOrientation);

    }

    public void setIsCapturePano(boolean isCapturePano) {
        mIsCaoturePano = isCapturePano;
    }

    public boolean getIsCapturePano() {
        return mIsCaoturePano;
    }

    public static int roundOrientation(int orientation, int orientationHistory) {
        boolean changeOrientation = false;
        if (orientationHistory == OrientationEventListener.ORIENTATION_UNKNOWN) {
            changeOrientation = true;
        } else {

            int dist = Math.abs(orientation - orientationHistory);
            dist = Math.min(dist, 360 - dist);
            changeOrientation = (dist >= 60 + 5);
        }
        if (changeOrientation) {
            return ((orientation + 30) / 90 * 90) % 360;
        }
        return orientationHistory;
    }

    public int getOrientation() {
        // Log.i(TAG, "getOrientation: " + mOrientation);
        if (mOrientation == OrientationEventListener.ORIENTATION_UNKNOWN) {
            return 0;
        } else {
            return mOrientation;
        }

    }

    public int getDisplayRotation() {
        mDisplayRotation = mWindowManager.getDefaultDisplay().getRotation();
        switch (mDisplayRotation) {
            case Surface.ROTATION_0:
                mDisplayRotation = 0;
                break;
            case Surface.ROTATION_180:

                mDisplayRotation = 180;
                break;
            case Surface.ROTATION_90:
                mDisplayRotation = 90;
                break;
            case Surface.ROTATION_270:
                mDisplayRotation = 270;
                break;
            default:
                break;
        }
        return mDisplayRotation;

    }

    /**
     * 保存List
     *
     * @param tag
     */
    public void setDataList(String tag, List<String> environmentList) {
        editor.putInt("Nums" + tag, environmentList.size());
        for (int i = 0; i < environmentList.size(); i++) {
            editor.putString(tag + i, environmentList.get(i));
        }
        editor.commit();

    }

    /**
     * 获取List
     *
     * @param tag
     * @return
     */
    public List<String> getDataList(String tag) {
        int environNums = mSharedPreferences.getInt("Nums" + tag, 0);
        List<String> environmentList = new ArrayList<>(environNums);
        for (int i = 0; i < environNums; i++) {
            String str = mSharedPreferences.getString(tag + i, "");
            environmentList.add(str);
        }
        return environmentList;

    }
    public void setCustomText(String text) {
        mCustomText = text;
        editor.putString("custom_text",text );
        editor.commit();
    }

    public String getCustomText() {
        if(mCustomText.equals("")){
            return (String) mSharedPreferences.getString("custom_text","");
        }
        return mCustomText;
    }
    public Point getPictureSizebyRatio(List<Point> pointList,
                                       double targetRatio) {
        final double ASPECT_TOLERANCE = 0.1;
        Point picturesize = new Point();

        int optimalSizeIndex = -1;
        double minDiff = Double.MAX_VALUE;

        for (Point point : pointList) {
            Log.d(TAG, "getPictureSizebyRatio pointList=" + pointList + " targetRatio=" + targetRatio);
            double ratio = (double) point.x / point.y;
            if (Math.abs(ratio - targetRatio) > ASPECT_TOLERANCE * 2) {
                continue;
            }

            if (picturesize == null) {
                picturesize = point;
            }

            if (compareSize(point, picturesize)) {
                picturesize = point;
            }
        }
        return picturesize;
    }

    public Point getPreviewSizebyRatio(List<Point> pointList,
                                       double targetRatio) {
        final double ASPECT_TOLERANCE = 0.01;
        Point previewsize = null;

        int optimalSizeIndex = -1;
        double minDiff = Double.MAX_VALUE;
        float tagetHeight = Math.min(getSreenWidth(), getScreenHeight());
        for (Point point : pointList) {
            double ratio = (double) point.x / point.y;
            if (Math.abs(ratio - targetRatio) > ASPECT_TOLERANCE)
                continue;
            if (previewsize == null) {
                previewsize = point;
            }
            if (Math.abs(point.y - tagetHeight) < minDiff) {
                previewsize = point;
                minDiff = Math.abs(point.y - tagetHeight);
            }
        }


        return previewsize;
    }

    public String getPictureQuality() {
        String radioStr;

        if (CameraData.getInstance().getCameraId() == getBackCameraId()) {
            radioStr = mSp.getString(Contants.KEY_BACK_PICTURE_SCALE, Contants.INVALID_VALUE);
        } else {
            radioStr = mSp.getString(Contants.KEY_FRONT_PICTURE_SCALE, Contants.INVALID_VALUE);
        }
        return radioStr;
    }

    public boolean compareSize(Point size1, Point size2) {
        if (size1 == null || size2 == null) {
            return false;
        }
        float fsize1 = (float) size1.x * (float) size1.y / 1000000;
        float fsize2 = (float) size2.x * (float) size2.y / 1000000;
        if (fsize1 > fsize2) {
            return true;
        }
        return false;
    }

    public HashMap<Integer, List<Point>> getSurpportedPreviewSizes() {
        return mSupportedPreviewSizes;
    }

    public HashMap<Integer, List<Point>> getSurpportedPictureSizes() {
        return mSupportedPictureSizes;
    }


    public HashMap<Integer, List<Point>> getSurpportedVideoSizes() {
        return mSupportedVideoSizes;
    }

    public List<String> getSupportedPictureQuality(int cameraId) {
        if (cameraId == mBackCameraId) {
            return mBackSupportedPictureQuality;
        } else if (cameraId == mFrontCameraId) {
            return mFrontSupportedPictureQuality;
        }
        return mBackSupportedPictureQuality;
    }

    public void addPictureSizetoList(List<Point> list, int cameraid) {
        if (list.size() != 0) {
            mSupportedPictureSizes.put(cameraid, list);
            if (CameraData.getInstance().getBackCameraId() == cameraid) {
                updateBackCameraPictureQuality(list);
                setDataList("picturesize" + cameraid, mBackSupportedPictureQuality);
            } else if (CameraData.getInstance().getFrontCameraId() == cameraid) {
                updateFrontCameraPictureQuality(list);
                setDataList("picturesize" + cameraid, mFrontSupportedPictureQuality);
            }

            Log.i(TAG, "mBackSupportedPictureQuality=" + mBackSupportedPictureQuality + " mFronkSupportedPictureQuality=" + mFrontSupportedPictureQuality);
        }
    }

    private void updateBackCameraPictureQuality(List<Point> list) {
        final float MEGAPIXEL = 1000000;
        int maxValue = 0;
        boolean isUnused = false;

        mBackSupportedPictureQuality.clear();
        for (Point point : list) {
            isUnused = false;
            int pixels = point.x * point.y;
            float mp = pixels / MEGAPIXEL;
            String picturesize;
            if (mp > 0.1) {
                picturesize = String.format("%.1f", mp) + "MP";
            } else {
                picturesize = String.format("%.2f", mp) + "MP";
            }

            for (String unused: Contants.PictureRatioStr.NotSupportedRatioStr) {
                if (picturesize.equals(unused)) {
                    Log.i(TAG, "back camera, skip the unused picture quality " + picturesize);
                    isUnused = true;
                    continue;
                }
            }
            if (isUnused) continue;
            if (pixels > maxValue) {
                maxValue = pixels;
                mBackDefaultPictureQuality = picturesize;
            }
            mPictureQualityPointMap.put(picturesize, point);
            mBackSupportedPictureQuality.add(picturesize);
        }
        Log.i(TAG, "mBackDefaultPictureQuality=" + mBackDefaultPictureQuality + " updateBackCameraPictureQuality=" + mBackSupportedPictureQuality);
    }

    private void updateFrontCameraPictureQuality(List<Point> list) {
        final float MEGAPIXEL = 1000000;
        int maxValue = 0;
        boolean isUnused = false;

        mFrontSupportedPictureQuality.clear();
        for (Point point : list) {
            isUnused = false;
            int pixels = point.x * point.y;
            float mp = pixels / MEGAPIXEL;
            String picturesize;
            if (mp > 0.1) {
                picturesize = String.format("%.1f", mp) + "MP";
            } else {
                picturesize = String.format("%.2f", mp) + "MP";
            }
            for (String unused: Contants.PictureRatioStr.NotSupportedRatioStr) {
                if (picturesize.equals(unused)) {
                    Log.i(TAG, "front camera, skip the unused picture quality " + picturesize);
                    isUnused = true;
                    continue;
                }
            }
            if (isUnused) continue;
            if (pixels > maxValue) {
                maxValue = pixels;
                mFrontDefaultPictureQuality = picturesize;
            }
            if (!mPictureQualityPointMap.containsKey(picturesize)) mPictureQualityPointMap.put(picturesize, point);
            mFrontSupportedPictureQuality.add(picturesize);
        }
        Log.i(TAG, "mFrontDefaultPictureQuality=" + mFrontDefaultPictureQuality + " updateFrontCameraPictureQuality=" + mFrontSupportedPictureQuality); 
    }

    public String getDefaultPictureQuality(int cameraId) {
        if (cameraId == mFrontCameraId) {
            return mFrontDefaultPictureQuality;
        }
        return mBackDefaultPictureQuality;
    }

    public Map<String, Point> getPictureQualityPointMap() {
        return mPictureQualityPointMap;
    }

    public void addVideoSizetoList(List<Point> list, int cameraid) {
        if (CameraData.getInstance().getBackCameraId() == cameraid) {
            updateBackVideoQuality(list);
            setDataList("videoquality" + cameraid, mBackSupportedVideoQuality);
        } else if (CameraData.getInstance().getFrontCameraId() == cameraid) {
            updateFrontVideoQuality(list);
            setDataList("videoquality" + cameraid, mFrontSupportedVideoQuality);
        }
    }

    private void updateBackVideoQuality(List<Point> list) {
        mBackSupportedVideoQuality.clear();
        if (list.size() != 0) {
            mSupportedVideoSizes.put(CameraData.getInstance().getBackCameraId(), list);
            for (Point point : list) {
                if (point.equals(640, 480)) {
                    mBackSupportedVideoQuality.add(mVideoStrRatio[0]);
                } else if (point.equals(1280, 720)) {
                    mBackSupportedVideoQuality.add(mVideoStrRatio[1]);
                } else if (point.equals(1920, 1080)) {
                    mBackSupportedVideoQuality.add(mVideoStrRatio[2]);
                } else if (point.equals(3840, 2160)) {
                    mBackSupportedVideoQuality.add(mVideoStrRatio[3]);
                }
            }
        }
    }

    private void updateFrontVideoQuality(List<Point> list) {
        mFrontSupportedVideoQuality.clear();
        if (list.size() != 0) {
            mSupportedVideoSizes.put(CameraData.getInstance().getFrontCameraId(), list);
            for (Point point : list) {
                if (point.equals(640, 480)) {
                    mFrontSupportedVideoQuality.add(mVideoStrRatio[0]);
                } else if (point.equals(1280, 720)) {
                    mFrontSupportedVideoQuality.add(mVideoStrRatio[1]);
                } else if (point.equals(1920, 1080)) {
                    mFrontSupportedVideoQuality.add(mVideoStrRatio[2]);
                } else if (point.equals(3840, 2160)) {
                    mFrontSupportedVideoQuality.add(mVideoStrRatio[3]);
                }
            }
        }
    }

    public void addPreviewSizetoList(List<Point> list, int cameraid) {
        if (list.size() != 0) {
            mSupportedPreviewSizes.put(cameraid, list);
        }
    }

    public void setCurrentMode(Contants.ModeType type) {
        mModeType = type;
    }

    public Contants.ModeType getCurrentModeType() {
        return mModeType;
    }

    public int getCameraRatio() {
        String radioStr;
        if (getCurrentModeType().equals(Contants.ModeType.SquareMode)) {
            return Contants.CameraRatio.RATIO_4_TO_3;
        }
        if (getCurrentModeType().equals(Contants.ModeType.VideMode)) {
            if (CameraData.getInstance().getCameraId() == getBackCameraId()) {
                radioStr = mSp.getString("back_video_scale", Contants.VIDEO_SCALE_DEFAULT_VALUE);
            } else {
                radioStr = mSp.getString("front_video_scale", Contants.VIDEO_SCALE_DEFAULT_VALUE);
            }
            Log.v(TAG, "video radioStr:" + radioStr);
            if (radioStr.equals(Contants.VideoRatioStr.VIDEO_RATIO_STR_480P)) {
                return Contants.CameraRatio.RATIO_4_TO_3;
            } else if (radioStr.equals(Contants.VideoRatioStr.VIDEO_RATIO_STR_720P)) {
                return Contants.CameraRatio.RATIO_16_TO_9;
            } else if (radioStr.equals(Contants.VideoRatioStr.VIDEO_RATIO_STR_4K)) {
                return Contants.CameraRatio.RATIO_16_TO_9;
            } else if (radioStr.equals(Contants.VideoRatioStr.VIDEO_RATIO_STR_1080P)) {
                return Contants.CameraRatio.RATIO_16_TO_9;
            } else {
                return Contants.CameraRatio.RATIO_4_TO_3;
            }
        }
        if (CameraData.getInstance().getCameraId() == getBackCameraId()) {
            radioStr = mSp.getString(Contants.KEY_BACK_PICTURE_SCALE, getDefaultPictureQuality(mBackCameraId));
        } else {
            radioStr = mSp.getString(Contants.KEY_FRONT_PICTURE_SCALE, getDefaultPictureQuality(mFrontCameraId));
        }
        Log.v(TAG, "radioStr:" + radioStr);
        Integer cameraRatio = PictureRatioStr.PictureRatioStrMap.get(radioStr);
        if (cameraRatio != null) {
            Log.d(TAG, "getCameraRatio=" + cameraRatio);
            return cameraRatio;
        } else {
            return Contants.CameraRatio.RATIO_4_TO_3;
        }
        // return mCameraRatio;
    }

    public int getThumbnailSize() {
        return mThumbnailSize;
    }

    public int getCameraId() {
        int cameraId = mSharedPreferences.getInt("cameraid", mBackCameraId);
        if(cameraId < 0){
            if(getHasFrontCamera()){
                cameraId = mFrontCameraId;
            }
        }
        return mSharedPreferences.getInt("cameraid", cameraId);
    }

    public void setCameraId(int cameraId) {
        Log.i(TAG, "setCameraId: " + cameraId);
        editor.putInt("cameraid", cameraId);
        editor.commit();
    }

    public void setSensorOrientation(int sensorOrientation) {
        mSensorOrientation = sensorOrientation;
    }

    public int getSensorOrientation() {
        return mSensorOrientation;
    }

    public void setIntentUri(Uri uri) {
        mUri = uri;
    }

    public Uri getIntentUri() {
        return mUri;
    }

    public void setVideoQuality(int quality, int ratio) {
        mVideoQuality = quality;
        //?sharePerenfence
    }

    public int getVideoQuality() {
        String radioStr;
        if (CameraData.getInstance().getCameraId() == getBackCameraId()) {

            radioStr = mSp.getString("back_video_scale", Contants.VIDEO_SCALE_DEFAULT_VALUE);
        } else {

            radioStr = mSp.getString("front_video_scale", Contants.VIDEO_SCALE_DEFAULT_VALUE);
        }
        if (radioStr.equals(Contants.VideoRatioStr.VIDEO_RATIO_STR_480P)) {
            return Contants.VideoQuality.Q480P;
        } else if (radioStr.equals(Contants.VideoRatioStr.VIDEO_RATIO_STR_720P)) {
            return Contants.VideoQuality.Q720P;
        } else if (radioStr.equals(Contants.VideoRatioStr.VIDEO_RATIO_STR_4K)) {
            return Contants.VideoQuality.Q4K;
        } else if (radioStr.equals(Contants.VideoRatioStr.VIDEO_RATIO_STR_1080P)) {
            return Contants.VideoQuality.Q1080P;
        } else {
            return Contants.VideoQuality.Q480P;
        }
    }

    public void setFilterType(Contants.FilterType filtertype) {
        mFilterType = filtertype;
    }

    public Contants.FilterType getFilterType() {
        return mFilterType;
    }

    public void setFaceBeautyOn(boolean fbOn) {
        mFaceBeautyOn = fbOn;
    }

    public boolean getFaceBeautyStatus() {
        return mFaceBeautyOn;
    }

    public boolean isImageCaptureIntent() {
        return mIsImageCaptureIntent;
    }

    public boolean isVideoCaptureIntent() {
        return mIsVideoCaptureIntent;
    }

    public void setImageCaptureIntent(boolean isImageCaptureIntent) {
        mIsImageCaptureIntent = isImageCaptureIntent;
    }

    public void setVideoCaptureIntent(boolean isVideoCaptureIntent) {
        mIsVideoCaptureIntent = isVideoCaptureIntent;
    }

    public void setMosaicFrameProcessorInitialized(boolean isMosaicFrameProcessorInitialized) {
        mMosaicFrameProcessorInitialized = isMosaicFrameProcessorInitialized;
    }

    public boolean getMosaicFrameProcessorInitialized() {
        return mMosaicFrameProcessorInitialized;
    }

    public void setMaxZoom(float maxZoom) {
        mMaxZoom = maxZoom;
    }

    public float getMaxZoom() {
        return mMaxZoom;
    }

    public void setIsSupportZoom(boolean isSupportZoom) {
        mIsSupportZoom = isSupportZoom;
    }

    public boolean getIsSupportZoom() {
        return mIsSupportZoom;
    }

    public void setCameraHandler(Handler cameraHandler) {
        mCameraHandler = cameraHandler;
    }

    public Handler getCameraHandler() {
        return mCameraHandler;
    }

    public void setCameraManager(CameraManager cameraManager) {
        mCameraManager = cameraManager;
    }


    public void setFrontCameraId(int frontCameraId) {
        mFrontCameraId = frontCameraId;
    }

    public int getFrontCameraId() {
        return mFrontCameraId;
    }

    public boolean isCurrentFront() {
        return getCameraId() == getFrontCameraId() ;
    }

    public void setBackCameraId(int backCameraId) {
        mBackCameraId = backCameraId;
    }

    public int getBackCameraId() {
        return mBackCameraId;
    }

    public void setIsPreviewDone(boolean isPreviewStart) {
        Log.e(TAG,"setIsPreviewDone:"+isPreviewStart);
        mIsPreviewStart = isPreviewStart;
    }

    public boolean getIsPreviewDone() {
        Log.e(TAG,"getIsPreviewDone:"+mIsPreviewStart);

        return mIsPreviewStart;
    }
    public void setIsStorageError(boolean isStorageError) {
        Log.e(TAG,"setIsStorageError:"+mIsStorageError);
        mIsStorageError = isStorageError;
    }

    public boolean getIsStorageError() {
        Log.e(TAG,"getIsStorageError:"+mIsStorageError);

        return mIsStorageError;
    }
    public void setCanChangeMode(boolean canChangeMode) {
      mCanChangeMode = canChangeMode;
    }

    public boolean getCanChangeMode() {
        return mCanChangeMode;
    }

    public void setFrontCameraOrientation(int orientation) {
        mFrontCameraOrientation = orientation;
    }
    public int getFrontCameraOrientation(){
        return mFrontCameraOrientation;
    }

    public void setBackCameraOrientation(int orientation) {
        mBackCameraOrientation = orientation;
    }
    public int getBackCameraOrientation(){
        return mBackCameraOrientation;
    }

    public void setIntentDuration(int seconds) {
        mSeconds = seconds;
    }
    public int getIntentDuration(){
        return  mSeconds;
    }
    public void setIntentSize(long requestedSizeLimit) {
        mRequestedSizeLimit = requestedSizeLimit;
    }
    public long getIntentSize(){
        return  mRequestedSizeLimit;
    }
    public void setIntentQuality(int intentQuality) {
        mIntentQuality = intentQuality;
    }

    public int getIntentQuality() {
        return mIntentQuality;
    }

    public void setOrientationCompensation(int orientationCompensation) {
        mOrientationCompensation = orientationCompensation;
    }
    public int getOrientationCompensation() {
       return mOrientationCompensation ;
    }

    public void setCaptureTime(long captureTime) {
        mCaptureTime = captureTime;
    }
    public long getCaptureTime() {
       return mCaptureTime;
    }

    public void setSecureCameraIntent(boolean isSecure) {
        mSecureCamera = isSecure;
    }
    public boolean getIsSecureCameraIntent() {
        return mSecureCamera ;
    }

    public void setStickerName(String stickerName) {
        mStickerName = stickerName;
    }
    public String getStickerName() {
        return mStickerName ;
    }

    public void setSmoothProgress(int smoothProgress) {
        mSmoothProgress = smoothProgress;
    }
    
    public int getSmoothProgress(){
        return mSmoothProgress;
    }
    
    public void setWhiteProgress(int whiteProgress) {
        mWhiteProgress = whiteProgress;
    }
    
    public int getWhiteProgress(){
        return mWhiteProgress;
    }

    public void setBigeyeProgress(int bigeyeProgress) {
        mBigeyeProgress = bigeyeProgress;
    }
    
    public int getBigeyeProgress(){
        return mBigeyeProgress;
    }
    
    public void setFaceliftProgress(int faceliftProgress) {
        mFaceliftProgress = faceliftProgress;
    }
    
    public int getFaceliftProgress(){
        return mFaceliftProgress;
    }

    public void setFaceAdjustVisibility(boolean visibility) {
        mFaceAdjustVisibility = visibility;
    }
    public boolean getFaceAdjustVisibility(){
        return mFaceAdjustVisibility;
    }

    public void setHasFrontCamera(boolean hasFrontCamera) {
        mHasFrontCamera = hasFrontCamera;
    }

    public boolean getHasFrontCamera(){
        return mHasFrontCamera;
    }

    public void setHasBackCamera(boolean hasBackCamera) {
        mHasBackCamera = hasBackCamera;
    }

    public boolean getHasBackCamera(){
        return mHasBackCamera;
    }

    public boolean getIsKeyguardLocked() {
        KeyguardManager mKeyguardManager = (KeyguardManager) mContext.getSystemService(Context.KEYGUARD_SERVICE);
        boolean flag = mKeyguardManager.isKeyguardLocked();
        return flag;
    }
}
