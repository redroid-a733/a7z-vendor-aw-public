package com.softwinner.imageParser;

import androidx.annotation.NonNull;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceHolder.Callback;
import android.view.SurfaceView;
import android.widget.LinearLayout;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.util.DisplayMetrics;
import android.Manifest;
import android.content.pm.PackageManager;
import android.widget.ImageView;
import android.widget.Toast;
import com.softwinner.GifPlayer;
import android.view.View;
import android.os.Build;

public class MainActivity extends Activity {

    private final String TAG = "ImageParser-Main";
    private String image_path;
    private Context mContext;
    private Bitmap mBitmap;
    private int mWidth, mHeight;
    private ImageView mIvShowPortrait;
    private ImageView mIvShowLandscape;
    private ImageView mIvShow;
    private LinearLayout mLlSfvRoot;
    private SurfaceView mSurfaceview;
    private GifPlayer mGifPlayer;
    private boolean mIsPause = false;
    private String gifPath;
    private int mMaxWidth;
    private int mMaxHeight;
    private int mMinWidth;
    private int mMinHeight;
    private int mWidthScaleFactor;
    private int mHeightScaleFactor;
    private int mIvWidth;
    private int mIvHeight;
    private boolean mIsPortrait = true;
    private LinearLayout.LayoutParams mLayoutParams;
    private boolean mIsGif;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mContext = (Context) this;

        mSurfaceview = (SurfaceView) findViewById(R.id.surfaceView);
        mIvShowPortrait = (ImageView) findViewById(R.id.iv_show_portrait);
        mIvShowLandscape = (ImageView) findViewById(R.id.iv_show_landscape);
        mLlSfvRoot = (LinearLayout) findViewById(R.id.ll_sfv_root);

        Uri uri = getIntent().getData();
        Log.d(TAG,"uri:"+uri);
        image_path = DocUtils.getFilePathByUri(mContext, uri);

        Log.d(TAG,"image_path:"+image_path);

        if (Build.VERSION.SDK_INT < 30) {
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED){
                requestPermissions(new String[] {Manifest.permission.READ_EXTERNAL_STORAGE}, 666);
            } else {
                init();
            }
        } else {
            init();
        }
    }

    private void init() {
        mIsGif = DocUtils.isGifType(image_path);
        initParam();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(gifPath,options);
        mIsPortrait = options.outWidth > options.outHeight;
        if (mIsPortrait) {
            mIvShowPortrait.setVisibility(View.VISIBLE);
            mIvShowLandscape.setVisibility(View.GONE);
            mIvShow = mIvShowPortrait;
        } else {
            mIvShowPortrait.setVisibility(View.GONE);
            mIvShowLandscape.setVisibility(View.VISIBLE);
            mIvShow = mIvShowLandscape;
        }
        mIvShow.setOnTouchListener(new View.OnTouchListener() {

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    onGifTouchEvent();
                }
                return false;
            }
        });

        if (mIsGif) {
            mLlSfvRoot.setVisibility(View.GONE);
            mIvShow.setVisibility(View.VISIBLE);
            initGifPlayer(image_path);
        } else {
            mLlSfvRoot.setVisibility(View.VISIBLE);
            mIvShow.setVisibility(View.GONE);
            initSurfaceView(image_path);
        }
    }

    private void onGifTouchEvent() {
        if (mGifPlayer != null) {
            Log.d(TAG,"onGifTouchEvent mIsPause: " + mIsPause);
            if (!mIsPause) {
                mGifPlayer.pause();
            } else {
                mGifPlayer.resume();
            }
            mIsPause = !mIsPause;
        }
    }

    private void initParam() {
        Log.d(TAG,"initParam");
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        mMaxWidth = 4 * dm.widthPixels;
        mMaxHeight = 4 * dm.heightPixels;
        mMinWidth = (int) (0.2 * dm.widthPixels);
        mMinHeight = (int) (0.2 * dm.heightPixels);
        mWidthScaleFactor = (int) (0.1 * dm.widthPixels);
        mHeightScaleFactor = (int) (0.1 * dm.heightPixels);
        mIvWidth = dm.widthPixels;
        mIvHeight = dm.heightPixels;
        mLayoutParams = new LinearLayout.LayoutParams(mIvWidth, mIvHeight);
    }

    private Bitmap initBitmap(String filePath) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(filePath,opts);
        mHeight = opts.outHeight;
        mWidth = opts.outWidth;
        opts.inJustDecodeBounds = false;
        Bitmap bitmap = BitmapFactory.decodeFile(filePath,opts);
        Log.d(TAG,"pic width = " + mWidth + " height = " + mHeight);
        return bitmap;
    }

    private void initSurfaceView(String filePath) {
        Log.d(TAG, "initSurfaceView file path = " + filePath);
        mBitmap = initBitmap(filePath);

        SurfaceHolder holder = mSurfaceview.getHolder();
        holder.addCallback(
                new Callback() {

                    @Override
                    public void surfaceCreated(SurfaceHolder holder) {
                        Canvas canvas = null;
                        try {
                            canvas = holder.lockCanvas(null);
                            synchronized (holder) {
                                onDraw(canvas);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        } finally {
                            if (canvas != null) {
                                holder.unlockCanvasAndPost(canvas);
                            }
                        }
                    }

                    @Override
                    public void surfaceChanged(
                            SurfaceHolder holder, int format, int width, int height) {
                        Canvas canvas = null;
                        try {
                            canvas = holder.lockCanvas(null);
                            synchronized (holder) {
                                onDraw(canvas);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        } finally {
                            if (canvas != null) {
                                holder.unlockCanvasAndPost(canvas);
                            }
                        }
                    }

                    @Override
                    public void surfaceDestroyed(SurfaceHolder holder) {}

                    protected void onDraw(Canvas canvas) {
                        canvas.drawColor(Color.BLACK);
                        canvas.drawBitmap(mBitmap, 0, 0, new Paint());
                    }
                });
        mSurfaceview.getHolder().setFixedSize(mWidth, mHeight);
    }

    private void initGifPlayer(String filePath) {
        Log.d(TAG, "initGifPlayer file path = " + filePath);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(gifPath,options);
        if (options.outWidth > options.outHeight) {
            mIsPortrait = false;
        }

        if (mGifPlayer == null) {
            mGifPlayer = new GifPlayer();
        }
        mGifPlayer.play(filePath,true);
        mGifPlayer.setOnDrawGifCallBack(new GifPlayer.OnDrawGifCallBack() {

            @Override
            public void onDrawFrame(final Bitmap bitmap) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mIvShow.setImageBitmap(bitmap);
                    }
                });
            }

            @Override
            public void onError(final String msg) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(mContext,msg,Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
                mIvWidth -= mWidthScaleFactor;
                if (mIvWidth <= mMinWidth) {
                    mIvWidth = mMinWidth;
                }
                mIvHeight -= mHeightScaleFactor;
                if (mIvHeight <= mMinHeight) {
                    mIvHeight = mMinHeight;
                }
                setLayoutParams(mIvWidth,mIvHeight);
                break;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                mIvWidth += mWidthScaleFactor;
                if (mIvWidth >= mMaxWidth) {
                    mIvWidth = mMaxWidth;
                }
                mIvHeight += mHeightScaleFactor;
                if (mIvHeight >= mMaxHeight) {
                    mIvHeight = mMaxHeight;
                }
                setLayoutParams(mIvWidth,mIvHeight);
                break;
            case KeyEvent.KEYCODE_DPAD_CENTER:
                onGifTouchEvent();
                break;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void setLayoutParams(int width,int height) {
        if (mLayoutParams != null) {
            mLayoutParams.width = width;
            mLayoutParams.height = height;
            if (mIsGif) {
                mIvShow.setLayoutParams(new LinearLayout.LayoutParams(width, height));
            } else {
                mLlSfvRoot.setLayoutParams(new LinearLayout.LayoutParams(width, height));
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 666) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                init();
            } else {
                Log.e(TAG,"no read permission,then finish activity!!!");
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mGifPlayer != null) {
            mGifPlayer.release();
        }
    }

}
