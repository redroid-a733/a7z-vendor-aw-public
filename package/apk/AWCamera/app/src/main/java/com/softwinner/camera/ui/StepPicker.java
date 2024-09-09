package com.softwinner.camera.ui;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.NumberPicker;

/**
 * Created by
 *
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/9/21 13:37
 */
public class StepPicker extends NumberPicker implements NumberPicker.OnValueChangeListener {
    private int mMinvalue = 0;

    public StepPicker(Context context) {
        super(context);
        init();
    }

    public StepPicker(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public StepPicker(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public StepPicker(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    private void init() {
        setOnValueChangedListener(this::onValueChange);
    }

    @Override
    public void setDisplayedValues(String[] displayedValues) {
        super.setDisplayedValues(displayedValues);
        setMinValue(Integer.parseInt(displayedValues[0]));
        setMaxValue(Integer.parseInt(displayedValues[displayedValues.length - 1]));
    }

    @Override
    public void setMinValue(int minValue) {
        mMinvalue = minValue;
        super.setMinValue(0);
    }

    @Override
    public void setMaxValue(int maxValue) {
        super.setMaxValue(maxValue - mMinvalue);
    }

    @Override
    public void setValue(int value) {
        super.setValue(value - mMinvalue);
    }

    @Override
    public void setFormatter(Formatter formatter) {
        Formatter ft = value -> Integer.toString(value + mMinvalue);
        super.setFormatter(ft);
    }

    @Override
    public void addView(View child, ViewGroup.LayoutParams params) {
        addView(child, 0, params);
    }

    @Override
    public void addView(View child, int index, ViewGroup.LayoutParams params) {
        super.addView(child, index, params);
        setCustomStyle(child);
    }

    private void setCustomStyle(View view) {
        if (view instanceof EditText) {
            ((EditText) view).setTextColor(Color.WHITE);
        }
    }

    @Override
    public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
        if (mValueChangeListener != null) mValueChangeListener.onValueChange(picker, oldVal + mMinvalue, newVal + mMinvalue);
    }

    public interface ValueChangeListener {
        void onValueChange(NumberPicker picker, int oldVal, int newVal);
    }

    private ValueChangeListener mValueChangeListener = null;

    public void setValueChangeListener(ValueChangeListener valueChangeListener) {
        mValueChangeListener = valueChangeListener;
    }
}
