package com.softwinner.awsysteminfo.data

import android.content.Context
import android.os.SystemProperties
import android.util.DisplayMetrics
import android.view.WindowManager

class DragonFaceSysInfo(private val context: Context) : BaseInfo() {

    private companion object {
        const val BRAND = "brand"
        const val DEVICE = "device"
        const val RESOLUTION = "resolution"
        const val MANUFACTURER = "manufacturer"
        const val MODEL = "model"
        const val TIMEZONE = "timezone"
        const val LANGUAGE = "language"
        const val COUNTRY = "wificountrycode"
        const val FINGERPRINT = "fingerprint"
        const val DISPLAYID = "displayid"
    }

    override fun readInfo() {
        // {@see android.os.Build.java}
        mInfoMap.put(BRAND, "ro.product.brand".prop())
        mInfoMap.put(DEVICE, "ro.product.device".prop())
        mInfoMap.put(RESOLUTION, context.deviceScreenResolution())
        mInfoMap.put(MANUFACTURER, "ro.product.manufacturer".prop())
        mInfoMap.put(MODEL, "ro.product.model".prop())
        mInfoMap.put(TIMEZONE, "persist.sys.timezone".prop())
        mInfoMap.put(LANGUAGE, context.deviceLanguage())
        mInfoMap.put(COUNTRY, "ro.boot.wificountrycode".prop())
        mInfoMap.put(FINGERPRINT, "ro.system.build.fingerprint".prop())
        mInfoMap.put(DISPLAYID, "ro.build.display.id".prop())
    }
}

private fun Context.deviceLanguage(): String {
    return this.resources.configuration.locales[0].language
}

private fun Context.deviceCountry(): String {
    return this.resources.configuration.locales[0].country
}

private fun Context.deviceScreenResolution(): String {
    val wm = this.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val dm = DisplayMetrics()
    wm.defaultDisplay.getRealMetrics(dm)
    return "[" + dm.widthPixels + "x" + dm.heightPixels + "]"
}

private fun String.prop(): String {
    return SystemProperties.get(this)
}