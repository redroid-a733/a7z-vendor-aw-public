package com.softwinner.awlogsettings.controller

import android.app.Activity
import androidx.fragment.app.FragmentActivity
import com.softwinner.awlogsettings.R
import com.softwinner.awlogsettings.util.Utils
import com.softwinner.awlogsettings.adapter.FragmentAdapter
import com.softwinner.awlogsettings.fragment.UploadReportFragment
import com.softwinner.awlogsettings.view.ViewPagerNotSlide

/** Created by
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/12/19 11:28
 */
class HelpCenterController(activity: Activity) : BaseController() {
    private var mSettingViewPage: ViewPagerNotSlide = activity.findViewById(R.id.settings_view)
    private var mFragmentAdapter: FragmentAdapter = FragmentAdapter((activity as FragmentActivity).supportFragmentManager)

    init {
        mFragmentAdapter.addFragment(UploadReportFragment())
        for (item in Utils.loadConfigArray(activity, R.array.help_nav)) {
            matchAndAddFragment(item)
        }
        mSettingViewPage.adapter = mFragmentAdapter
        mSettingViewPage.currentItem = 0
    }

    private fun matchAndAddFragment(item: String) {
        when(item) {
            "upload" -> {
                mFragmentAdapter.addFragment(UploadReportFragment())
            }
        }
    }

    override fun onStart() {
    }

    override fun onPause() {
    }

    override fun onResume() {
    }

    override fun onStop() {
    }

    override fun onDestroy() {
    }

}