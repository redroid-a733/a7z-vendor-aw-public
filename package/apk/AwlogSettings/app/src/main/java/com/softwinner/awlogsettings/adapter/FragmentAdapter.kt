package com.softwinner.awlogsettings.adapter

/** Created by
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/12/19 13:26
 */
import android.view.ViewGroup
import androidx.annotation.NonNull
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.fragment.app.FragmentStatePagerAdapter

class FragmentAdapter(private var fm: FragmentManager) : FragmentStatePagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

    private val TAG = "FragmentAdapter"
    private val mFragment = ArrayList<Fragment>()
    private var mChildCount = 0

    override fun getCount(): Int {
        return mFragment.size
    }

    override fun getItem(position: Int): Fragment {
        return mFragment[position]
    }

    fun addFragment(fragment: Fragment) {
        mFragment.add(fragment)
    }

    override fun notifyDataSetChanged() {
        mChildCount = count
        super.notifyDataSetChanged()
    }

    override fun getItemPosition(@NonNull `object`: Any): Int {
        return POSITION_NONE
    }

    override fun instantiateItem(@NonNull container: ViewGroup, position: Int): Any {
        removeFragment(container,position)
        return super.instantiateItem(container, position)
    }

    private fun removeFragment(container: ViewGroup?, index: Int) {
        val tag = getFragmentTag(container!!.id, index)
        val fragment = fm.findFragmentByTag(tag) ?: return
        val ft = fm.beginTransaction()
        ft.remove(fragment)
        ft.commit()
        fm.executePendingTransactions()
    }

    private fun getFragmentTag(viewId: Int, index: Int): String {
        return try {
            val cls = FragmentPagerAdapter::class.java
            val parameterTypes = arrayOf<Class<*>>(Int::class.javaPrimitiveType!!, Long::class.javaPrimitiveType!!)
            val method = cls.getDeclaredMethod("makeFragmentName", *parameterTypes)
            method.isAccessible = true
            method.invoke(this, viewId, index) as String
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }

    }
}