package com.softwinner.awlogsettings.controller

/** Created by
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/12/19 11:28
 */
// add for manager child view manger
abstract class BaseController {
    abstract fun onStart()
    abstract fun onPause()
    abstract fun onResume()
    abstract fun onStop()
    abstract fun onDestroy()
}