package com.softwinner.awfloatwindowball.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.PixelFormat;
import android.graphics.PointF;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;

import com.softwinner.awfloatwindowball.AWFloatWindowBallApp;
import com.softwinner.awfloatwindowball.R;
import com.softwinner.awfloatwindowball.model.FloatMoveEnum;
import com.softwinner.awfloatwindowball.model.FloatWindowOption;
import com.softwinner.awfloatwindowball.util.ScreenUtils;
import com.softwinner.awfloatwindowball.util.Utils;

public class FloatWindow {

    private static final String TAG = Utils.logTag(FloatWindow.class);
    private static final int TOUCH_DURATION_LIMIT = 400;
    private static int CLICK_DISPLAY_LIMIT = 0;
    private Context mContext;
    private String mTag;

    private View mView;
    private int mX;
    private int mY;
    private WindowManager mWindowManager;
    private WindowManager.LayoutParams mLayoutParams;
    private final FloatWindowOption mWindowOption;
    private final int mSlop;
    private ValueAnimator mSlideXAnimator;
    private ValueAnimator mSlideYAnimator;
    private RectF mInsideRectF;

    public FloatWindow(Context context, String tag, View view, FloatWindowOption option) {
        this.mContext = context;
        this.mTag = tag;
        this.mView = view;
        mWindowOption = option;
        mWindowManager = getWindowManager();
        mLayoutParams = new WindowManager.LayoutParams();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.flags =
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;
        if (option.isNotTouchable()) {
            mLayoutParams.flags = mLayoutParams.flags | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        }
        mLayoutParams.windowAnimations = 0;
        mLayoutParams.gravity = Gravity.LEFT | Gravity.TOP;
        mLayoutParams.x = option.getX();
        this.mX = mLayoutParams.x;
        mLayoutParams.y = option.getY();
        this.mY = mLayoutParams.y;
        mLayoutParams.width = option.getWidth();
        mLayoutParams.height = option.getHeight();
        mLayoutParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        mSlop = ViewConfiguration.get(context.getApplicationContext()).getScaledTouchSlop();
        CLICK_DISPLAY_LIMIT = ScreenUtils.getDimensionPixelSize(mContext, R.dimen.float_button_size) + mSlop;
        handleGesture();
        mWindowManager.addView(mView, mLayoutParams);
        if (!mWindowOption.isShow()) {
            hide();
        }
        if (mWindowOption.getShapeType() != FloatWindowOption.SHAPE_TYPE.TYPE_PANEL) {
            mInsideRectF = getFloatWindowInsideArea();
        }
    }

    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        if (mWindowOption.getShapeType() == FloatWindowOption.SHAPE_TYPE.TYPE_PANEL) return;
        int newY = getTransformedY(getY());
        mInsideRectF = getFloatWindowInsideArea();
        int newX = getSlideEndX(getX());
        //Log.d(TAG,"onConfigurationChanged newX: " + newX + " ,oldX: " + getX()  + " ,newY: " + newY + " ,oldY: " + getY());
        newX = (int) getInsideAreaXY(newX, newY) [0];
        newY = (int) getInsideAreaXY(newX, newY) [1];
        //Log.d(TAG,"onConfigurationChanged mInsideRectF: " + mInsideRectF + " ,newX: " + newX + " ,newY: " + newY);
        if (newY < getSlideTopY() || newY > getSlideBottomY()) {
            playSlideEndYAnimator(newY);
        } else {
            updateY(newY);
        }
        updateX(newX);
    }

    private void handleGesture() {
        final FloatMoveEnum moveType = this.mWindowOption.getMoveType();
        switch (moveType) {
            case INACTIVE:
                break;
            default:
                getView().setOnTouchListener(new View.OnTouchListener() {
                    private float downX;
                    private float downY;
                    private float lastX;
                    private float lastY;
                    private long downTime;
                    private boolean isCanDrag;

                    @SuppressLint("ClickableViewAccessibility")
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {

                        if (event.getAction() == MotionEvent.ACTION_OUTSIDE) {
                            if (mWindowOption.getViewStateCallback() != null) {
                                mWindowOption.getViewStateCallback()
                                        .onClickFloatOutsideArea(event.getRawX(), event.getRawY());
                            }
                            return false;
                        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                            downTime = System.currentTimeMillis();
                            downX = event.getRawX();
                            downY = event.getRawY();
                            lastX = event.getRawX();
                            lastY = event.getRawY();
//                            Log.d(TAG, "down downX: " + downX + " ,downY: " + downY);
                            cancelSlideXAnimator();
                            cancelSlideYAnimator();
                            return false;
                        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
                            if (mWindowOption.getViewStateCallback() != null) {
                                isCanDrag = mWindowOption.getViewStateCallback().isCanDrag();
                                if (!isCanDrag) {
                                    return true;
                                }
                            }
                            float moveX = event.getRawX();
                            float moveY = event.getRawY();
                            int oldX = (int) lastX;
                            int oldY = (int) lastY;
                            float changeX = moveX - lastX;
                            float changeY = moveY - lastY;

                            int newX = (int) (getX() + changeX);
                            int newY = (int) (getY() + changeY);

                            newX = (int) getInsideAreaXY(newX, newY)[0];
                            newY = (int) getInsideAreaXY(newX, newY)[1];

                            updateXY(newX, newY);
                            if (mWindowOption.getViewStateCallback() != null) {
                                mWindowOption.getViewStateCallback().onPositionUpdate(oldX, oldY, newX, newY);
                            }
                            lastX = event.getRawX();
                            lastY = event.getRawY();
                            return false;
                        } else if (event.getAction() == MotionEvent.ACTION_UP) {
                            long upTime = System.currentTimeMillis();
                            long touchDuration = upTime - downTime;
                            float upX = event.getRawX();
                            float upY = event.getRawY();
                            upX = getInsideAreaXY(upX, upY)[0];
                            upY = getInsideAreaXY(upX, upY)[1];

                            float dis = ScreenUtils.getDistanceBetween2Points(new PointF(downX, downY), new PointF(upX, upY));
                            boolean isClick = touchDuration < TOUCH_DURATION_LIMIT && dis <= CLICK_DISPLAY_LIMIT;
//                            Log.d(TAG, "up upX: " + upX + " ,upY: " + upY + " ,touchDuration: " + touchDuration
//                                    + " ,dis：" + dis + " ,CLICK_DISPLAY_LIMIT: " + CLICK_DISPLAY_LIMIT + " ,isClick: " + isClick);
                            if (!isClick) {
                                if (!isCanDrag) {
                                    return true;
                                }
                                playSlideEndXAnimator((int) upX);
                                if (upY < getSlideTopY() || upY > getSlideBottomY()) {
                                    playSlideEndYAnimator((int) upY);
                                } else {
                                    updateY((int) upY - mWindowOption.getHeight() / 2);
                                }
                                return true;
                            } else {
                                return false;
                            }
                        }
                        return true;
                    }
                });
        }
    }

    private void playSlideEndYAnimator(int startY) {
        if (this.mWindowOption.getMoveType() == FloatMoveEnum.SLIDE) {
            int endY = getSlideEndY(startY);
            mSlideYAnimator = ValueAnimator.ofInt(startY, endY);
            mSlideYAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                int preY = startY;

                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    int y = (int) animation.getAnimatedValue();
                    updateY(y);
                    if (mWindowOption.getViewStateCallback() != null) {
                        mWindowOption.getViewStateCallback().onPositionUpdate(getX(), preY, getX(), y);
                    }
                    preY = y;
                }
            });
            startSlideYAnimator();
        }
    }


    private void playSlideEndXAnimator(int startX) {
        if (this.mWindowOption.getMoveType() == FloatMoveEnum.SLIDE) {
            int endX = getSlideEndX(startX);
            mSlideXAnimator = ValueAnimator.ofInt(startX, endX);
            mSlideXAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                int preX = startX;

                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    int x = (int) animation.getAnimatedValue();
                    updateX(x);
                    if (mWindowOption.getViewStateCallback() != null) {
                        mWindowOption.getViewStateCallback().onPositionUpdate(preX, getY(), x, getY());
                    }
                    preX = x;
                }
            });
            startSlideXAnimator();
        }
    }

    private float[] getInsideAreaXY(float oldX, float oldY) {
        float[] newXY = new float[2];
        newXY[0] = oldX;
        newXY[1] = oldY;
        if (oldX < mInsideRectF.left) {
            newXY[0] = (int) mInsideRectF.left;
        }
        if (oldX > mInsideRectF.right) {
            newXY[0] = (int) mInsideRectF.right;
        }
        if (oldY < mInsideRectF.top) {
            newXY[1] = (int) mInsideRectF.top;
        }
        if (oldY > mInsideRectF.bottom) {
            newXY[1] = (int) mInsideRectF.bottom;
        }
        return newXY;
    }

    /**
     * For horizontal and vertical screen switching, convert y coordinates to corresponding y coordinates
     * @param y y-coordinate
     * @return x-coordinate
     */
    private int getTransformedY(int y) {
        float ratio = y / mInsideRectF.bottom;
        return (int) (ratio * mInsideRectF.right);
    }

    private int getSlideTopY() {
        return (int) (mInsideRectF.top + mWindowOption.getViewStateCallback().getPanelViewHeight() / 2);
    }

    private int getSlideBottomY() {
        return (int) (mInsideRectF.bottom - mWindowOption.getViewStateCallback().getPanelViewHeight() / 2);
    }

    private int getSlideEndY(int startY) {
        int endY;
        boolean isTop = ScreenUtils.isScreenTop(getContext(), startY);
        if (isTop) {
            endY = getSlideTopY();
        } else {
            endY = getSlideBottomY();
        }
        return endY;
    }

    private int getSlideEndX(int startX) {
        int endX;
        boolean isLeft = ScreenUtils.isScreenLeft(getContext(), startX);
        if (isLeft) {
            endX = (int) mInsideRectF.left;
        } else {
            endX = (int) mInsideRectF.right;
        }
        return endX;
    }

    private RectF getFloatWindowInsideArea() {
        RectF rectF = new RectF();
        rectF.left = mWindowOption.getBoundOffset();
        rectF.top = mWindowOption.getBoundOffset();
        if ((ScreenUtils.isScreenWidthGreaterHeight(mContext) && !AWFloatWindowBallApp.isPortrait()) ||
                (!ScreenUtils.isScreenWidthGreaterHeight(mContext) && AWFloatWindowBallApp.isPortrait())) {
            rectF.right = ScreenUtils.getScreenWidth(mContext) - mWindowOption.getWidth() - mWindowOption.getBoundOffset();
            rectF.bottom = ScreenUtils.getScreenHeight(mContext) - mWindowOption.getHeight() - mWindowOption.getBoundOffset();
        } else {
            rectF.right = ScreenUtils.getScreenHeight(mContext) - mWindowOption.getHeight() - mWindowOption.getBoundOffset();
            rectF.bottom = ScreenUtils.getScreenWidth(mContext) - mWindowOption.getWidth() - mWindowOption.getBoundOffset();
        }
        return rectF;
    }

    private void startSlideXAnimator() {
        TimeInterpolator animatorInterpolator = mWindowOption.getInterpolator() == null ?
                new DecelerateInterpolator() : mWindowOption.getInterpolator();
        mSlideXAnimator.setInterpolator(animatorInterpolator);
        mSlideXAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                mSlideXAnimator.removeAllUpdateListeners();
                mSlideXAnimator.removeAllListeners();
                mSlideXAnimator = null;
            }
        });
        mSlideXAnimator.setDuration(mWindowOption.getDuration()).start();
    }

    private void cancelSlideXAnimator() {
        if (mSlideXAnimator != null && mSlideXAnimator.isRunning()) {
            mSlideXAnimator.cancel();
        }
    }

    private void startSlideYAnimator() {
        TimeInterpolator animatorInterpolator = mWindowOption.getInterpolator() == null ?
                new DecelerateInterpolator() : mWindowOption.getInterpolator();
        mSlideYAnimator.setInterpolator(animatorInterpolator);
        mSlideYAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                mSlideYAnimator.removeAllUpdateListeners();
                mSlideYAnimator.removeAllListeners();
                mSlideYAnimator = null;
            }
        });
        mSlideYAnimator.setDuration(mWindowOption.getDuration()).start();
    }

    private void cancelSlideYAnimator() {
        if (mSlideYAnimator != null && mSlideYAnimator.isRunning()) {
            mSlideYAnimator.cancel();
        }
    }

    protected WindowManager getWindowManager() {
        if (mWindowManager == null) {
            mWindowManager = (WindowManager) mContext.getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
        }
        return mWindowManager;
    }

    public void show() {
        getView().setVisibility(View.VISIBLE);
    }

    public void hide() {
        getView().setVisibility(View.GONE);
    }

    public void remove() {
        if (mView != null) {
            getWindowManager().removeView(mView);
            mView = null;
        }
    }

    public int getX() {
        return mX;
    }

    public int getY() {
        return mY;
    }

    public void updateX(int newX) {
        mLayoutParams.x = newX;
        mX = newX;
        getWindowManager().updateViewLayout(mView, mLayoutParams);
    }

    public void updateY(int newY) {
        mLayoutParams.y = newY;
        mY = newY;
        getWindowManager().updateViewLayout(mView, mLayoutParams);
    }

    public void updateXY(int newX, int newY) {
        mLayoutParams.x = newX;
        mLayoutParams.y = newY;
        mX = newX;
        mY = newY;
        getWindowManager().updateViewLayout(mView, mLayoutParams);
    }

    public View getView() {
        return this.mView;
    }

    public Context getContext() {
        return this.mContext;
    }

    public String getTag() {
        return this.mTag;
    }

}
