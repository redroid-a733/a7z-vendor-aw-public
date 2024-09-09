package com.softwinner.awfloatwindowball.view;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.softwinner.awfloatwindowball.R;
import com.softwinner.awfloatwindowball.util.Utils;

public class FloatButton extends ImageView {

    private static final String TAG = Utils.logTag(FloatButton.class);

    private AnimatorSet mOpenAnimatorSet;
    private AnimatorSet mOffAnimatorSet;
    private Context mContext;

    public FloatButton(Context context) {
        this(context, null);
    }

    public FloatButton(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FloatButton(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mContext = context;
    }

    /**
     * click open event, open float window panel
     */
    public void clickOpen() {
        startOpenAnimation();
    }

    /**
     * click off event, off itself.
     */
    public void clickOff() {
        startOffAnimation();
    }

    private void startOpenAnimation() {
        if (mOffAnimatorSet != null && mOffAnimatorSet.isRunning()) {
            mOffAnimatorSet.end();
        }
        setSelected(true);
        setImageResource(R.drawable.float_button_src_cross);
        if (mOpenAnimatorSet != null && mOpenAnimatorSet.isRunning()) {
            mOpenAnimatorSet.end();
        }
        mOpenAnimatorSet = new AnimatorSet();
        ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(this, View.SCALE_X, 0.9f);
        ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(this, View.SCALE_Y, 0.9f);
        mOpenAnimatorSet
                .play(scaleXAnimator)
                .with(scaleYAnimator);
        mOpenAnimatorSet.start();
    }

    private void startOffAnimation() {
        if (mOffAnimatorSet != null && mOffAnimatorSet.isRunning()) {
            mOffAnimatorSet.end();
        }
        setSelected(false);
        setImageResource(R.drawable.float_button_src_circle);
        mOffAnimatorSet = new AnimatorSet();
        ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(this, View.SCALE_X, 1f);
        ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(this, View.SCALE_Y, 1f);
        mOffAnimatorSet
                .play(scaleXAnimator)
                .with(scaleYAnimator);
        mOffAnimatorSet.start();
    }

}
