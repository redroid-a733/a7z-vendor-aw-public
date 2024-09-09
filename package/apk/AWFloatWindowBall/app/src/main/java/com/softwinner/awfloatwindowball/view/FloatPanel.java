package com.softwinner.awfloatwindowball.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;

import com.softwinner.awfloatwindowball.R;
import com.softwinner.awfloatwindowball.util.Utils;

public class FloatPanel extends FrameLayout {

    private static final String TAG = Utils.logTag(FloatPanel.class);
    private static final int DEFAULT_OPEN_ANIM_DURATION = 250;
    private static final int DEFAULT_CLOSE_ANIM_DURATION = 200;

    private int mPanelRadius;
    int mRadius;
    int mChildRadius;
    int mButtonCenterX;
    int mButtonCenterY;
    private ValueAnimator mOpenAnimator;
    private ValueAnimator mOffAnimator;
    int mStartAngle = -90;
    private int mWidth;
    private int mHeight;
    private boolean isLeft = false;
    private int mOffset;
    private OnTogglePanelListener mTogglePanelListener;

    public FloatPanel(Context context) {
        this(context, null);
    }

    public FloatPanel(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FloatPanel(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setWillNotDraw(false);
        this.mOffset = 0;
        setStartAngle();
    }

    private void setStartAngle() {
        if (isLeft) {
            mStartAngle = -90;
        } else {
            mStartAngle = 90;
        }
    }

    /**
     * click open event, open float window panel
     */
    public void clickOpen() {
        startOpenAnimation();
    }

    /**
     * click off event, off itself
     */
    public void clickOff() {
        startOffAnimation();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        this.mWidth = w;
        this.mHeight = h;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View childView = getChildAt(i);
            measureChild(childView, widthMeasureSpec, heightMeasureSpec);
            mChildRadius = Math.max(childView.getMeasuredWidth(), childView.getMeasuredHeight()) / 2;
        }
        mRadius = Math.max(widthSize, heightSize) / 2 - (mChildRadius * 2);
        if (isLeft) {
            mButtonCenterX = mOffset;
        } else {
            mButtonCenterX = mWidth - mOffset;
        }
        mButtonCenterY = mHeight / 2;
        setMeasuredDimension(widthSize, heightSize);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        if (isInEditMode()) {
            return;
        }
        int childCount = getChildCount();
        //default hide child view.
        for (int i = 0; i < childCount; i++) {
            getChildAt(i).setVisibility(View.GONE);
        }
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        int count = getChildCount();
        int childAngle = 180 / count;
        int interval = (180 / count) / (count - 1);
        for (int i = 0; i < count; i++) {
            float[] point;
            if (!isLeft) {
                // Swap the first and last position
                int fixPosition = count - 1 - i;
                point = getCoordinatePoint(mPanelRadius, mStartAngle + ((fixPosition * childAngle) + (fixPosition * interval)));
            } else {
                point = getCoordinatePoint(mPanelRadius, mStartAngle + ((i * childAngle) + (i * interval)));
            }
            View childView = getChildAt(i);
            int childViewWidth = childView.getMeasuredWidth();
            int childViewHeight = childView.getMeasuredHeight();
            int halfHeight = childViewHeight / 2;
            int pointX = (int) point[0];
            int pointY = (int) point[1];
            if (isLeft) {
                childView.layout(pointX, pointY - halfHeight, pointX + childViewWidth, pointY + halfHeight);
            } else {
                childView.layout(pointX - childViewWidth, (pointY - halfHeight), (pointX), (pointY + halfHeight));
            }
        }
    }

    public float[] getCoordinatePoint(int panelRadius, float angle) {
        float[] point = new float[2];
        // The trigonometric functions of the Math class are in radians, so the angle must be converted to radians for calculation
        double arcAngle = Math.toRadians(angle);
        point[0] = (float) (mButtonCenterX + Math.cos(arcAngle) * panelRadius);
        point[1] = (float) (mButtonCenterY + Math.sin(arcAngle) * panelRadius);
        return point;
    }

    private void startOpenAnimation() {
        if (mOpenAnimator != null && mOpenAnimator.isRunning()) {
            return;
        }
        //enlarge radius
        mOpenAnimator = ValueAnimator.ofInt(0, mRadius);
        mOpenAnimator.setDuration(DEFAULT_OPEN_ANIM_DURATION);
        mOpenAnimator.setInterpolator(AnimationUtils.loadInterpolator(getContext(), R.anim.decelerate_interpolator_more));
        mOpenAnimator.addUpdateListener(valueAnimator -> {
            int cValue = (int) valueAnimator.getAnimatedValue();
            float alpha = cValue * 1f / mRadius;
            int childCount = getChildCount();
            for (int i = 0; i < childCount; i++) {
                getChildAt(i).setAlpha(alpha);
            }
            mPanelRadius = cValue;
            requestLayout();
        });
        mOpenAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                super.onAnimationStart(animation);
                int childCount = getChildCount();
                for (int i = 0; i < childCount; i++) {
                    getChildAt(i).setVisibility(View.VISIBLE);
                }
                if (mTogglePanelListener != null) {
                    mTogglePanelListener.onToggleChange(true);
                }
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                mOpenAnimator = null;
            }
        });
        mOpenAnimator.start();
    }

    private void startOffAnimation() {
        if (mOffAnimator != null && mOffAnimator.isRunning()) {
            return;
        }
        //reduce radius
        mOffAnimator = ValueAnimator.ofInt(mRadius, 0);
        mOffAnimator.setDuration(DEFAULT_CLOSE_ANIM_DURATION);
        mOffAnimator.setInterpolator(AnimationUtils.loadInterpolator(getContext(), R.anim.decelerate_interpolator_more));
        mOffAnimator.addUpdateListener(valueAnimator -> {
            int cValue = (int) valueAnimator.getAnimatedValue();
            float alpha = cValue * 1f / mRadius;
            int childCount = getChildCount();
            for (int i = 0; i < childCount; i++) {
                getChildAt(i).setAlpha(alpha);
            }
            mPanelRadius = cValue;
            requestLayout();
        });
        mOffAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                int childCount = getChildCount();
                for (int i = 0; i < childCount; i++) {
                    getChildAt(i).setVisibility(View.GONE);
                }
                if (mTogglePanelListener != null) {
                    mTogglePanelListener.onToggleChange(false);
                }
                mOffAnimator = null;
            }
        });
        mOffAnimator.start();
    }

    public void setOrientation(boolean isLeft) {
        if (this.isLeft != isLeft) {
            this.isLeft = isLeft;
            setStartAngle();
            requestLayout();
        }
    }

    public int[] followButtonPosition(int x, int y) {
        int[] result = new int[2];
        if (isLeft) {
            result[0] = x;
        } else {
            result[0] = x - mWidth + (mChildRadius * 2);
        }
        result[1] = y - (mHeight / 2) + mChildRadius;
        return result;
    }

    public interface OnTogglePanelListener {
        void onToggleChange(boolean open);
    }

    public void setOnTogglePanelListener(OnTogglePanelListener togglePanelListener) {
        this.mTogglePanelListener = togglePanelListener;
    }

}
