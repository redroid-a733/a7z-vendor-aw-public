package com.softwinner.awlogsettings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.softwinner.awlogsettings.controller.HelpCenterController

class HelpCenter: AppCompatActivity() {
    private lateinit var mHelpCenterController: HelpCenterController
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help_center)
        mHelpCenterController = HelpCenterController(this)
    }

    override fun onStart() {
        if (this::mHelpCenterController.isInitialized) mHelpCenterController.onStart()
        super.onStart()
    }

    override fun onStop() {
        if (this::mHelpCenterController.isInitialized) mHelpCenterController.onStop()
        super.onStop()
    }

    override fun onDestroy() {
        if (this::mHelpCenterController.isInitialized) mHelpCenterController.onStop()
        super.onDestroy()
    }

    override fun onResume() {
        if (this::mHelpCenterController.isInitialized) mHelpCenterController.onResume()
        super.onResume()
    }

    override fun onPause() {
        if (this::mHelpCenterController.isInitialized) mHelpCenterController.onPause()
        super.onPause()
    }
}
