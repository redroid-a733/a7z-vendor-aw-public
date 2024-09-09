package com.softwinner.awlogsettings.fragment

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText

import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment

import com.softwinner.awlogsettings.R
import com.softwinner.awlogsettings.net.NetRequest
import com.softwinner.awlogsettings.util.Constant.LOG_PATH
import com.softwinner.awlogsettings.util.Utils.zipFolder

import okhttp3.Response
import java.io.File

/** Created by
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/12/19 13:28
 */
class UploadReportFragment : Fragment(), NetRequest.Callback{
    private lateinit var mLogPath: String
    private lateinit var mNetRequest: NetRequest

    override fun onAttach(context: Context) {
        super.onAttach(context)
    }

    override fun onDetach() {
        super.onDetach()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.settings_help_upload_layout, container, false).apply{
            val uploadBtn = findViewById<Button>(R.id.upload)
            val uploadTitle = findViewById<EditText>(R.id.issue_title_edit)
            val uploadContent = findViewById<EditText>(R.id.issue_details_edit)
            uploadBtn.setOnClickListener {
                // collect log
                val logFile = File(context.cacheDir, "${System.currentTimeMillis()}.zip")
                mLogPath = logFile.absolutePath
                zipFolder(File(LOG_PATH), logFile)

                // upload
                mNetRequest = NetRequest()
                mNetRequest.setCallback(this@UploadReportFragment)
                mNetRequest.request = NetRequest.buildJSON("${uploadTitle.text}  ${uploadContent.text}")
                mNetRequest.post()
            }
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun createResponse(response: Response, id: Int) {
        if (this::mLogPath.isInitialized && id > 0) {
            mNetRequest.request = NetRequest.buildZIP(File(mLogPath), id)
            mNetRequest.post()
        } else {
            showMsg(response)
        }
    }

    override fun updateResponse(response: Response) {
        showMsg(response)
    }

    private fun showMsg(response: Response) {
        var msg: String = getString(R.string.help_center_issue_report)
        msg += if (response.code in 200 until 300)
            getString(R.string.help_center_issue_report_success)
        else getString(R.string.help_center_issue_report_failed)
        context?.let {
            AlertDialog.Builder(it)
                .setMessage(msg)
                .setNegativeButton(
                    R.string.help_center_issue_report_confirm
                ) { dialog: DialogInterface, _: Int ->
                    dialog.dismiss()
                }.create()
                .show()
        }
    }
}