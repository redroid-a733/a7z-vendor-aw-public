package com.softwinner.awlogsettings.view

import android.content.Context
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import androidx.viewpager.widget.ViewPager

/** Created by
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/12/19 11:31
 */

class ViewPagerNotSlide : ViewPager {

    private val TAG = "ViewPagerNotSlide"
    private var isCanScroll: Boolean = false

    constructor(context: Context) : super(context)
    constructor(context: Context, attr: AttributeSet) : super(context, attr)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var height = 0
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            child.measure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
            if (height < child.measuredHeight) {
                height = child.measuredHeight
            }
        }
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY))
    }

    override fun onInterceptHoverEvent(event: MotionEvent?): Boolean {
        return isCanScroll && super.onInterceptHoverEvent(event)
    }

    override fun onTouchEvent(ev: MotionEvent?): Boolean {
        if (ev!!.action == MotionEvent.ACTION_DOWN)
        {
            performClick()
        }
        return isCanScroll && super.onTouchEvent(ev)
    }

    override fun executeKeyEvent(event: KeyEvent): Boolean {
        var handled = false
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_TAB -> if (event.hasNoModifiers()) {
                    handled = arrowScroll(View.FOCUS_FORWARD)
                } else if (event.hasModifiers(KeyEvent.META_SHIFT_ON)) {
                    handled = arrowScroll(View.FOCUS_BACKWARD)
                }
            }
        }
        return handled
    }

    override fun performClick(): Boolean {
        return isCanScroll && super.performClick()
    }

    override fun setCurrentItem(item: Int) {
        super.setCurrentItem(item, false)
    }
}