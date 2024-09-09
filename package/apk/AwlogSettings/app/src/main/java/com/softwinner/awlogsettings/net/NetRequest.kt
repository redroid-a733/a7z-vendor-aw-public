package com.softwinner.awlogsettings.net

import android.util.Log
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException


/** Created by
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/12/26 10:46
 */
class NetRequest {
    private lateinit var mCallback: Callback
    var request: Pair<String, Request?>? = null
    private var mId = -1
    companion object {
        private val TAG = this::class.java.simpleName
        private var mIssueObj = JSONObject()
        private var mContentObject = JSONObject()

        private val KEY_ID = ""
        private val ID = 1
        private val KEY_SUBJECT = ""
        private val SUBJECT = ""
        private val KEY_HEAD_TOKEN = ""
        private val HEAD_TOKEN = ""
        private val CONTENT_TYPE = ""
        private val FORMAT_JSON = ""
        private val FORMAT_ZIP = ""
        private val REQUEST_URL = ""
        private val KEY_DESCRIPTION= ""
        private val KEY_FILE = ""
        private val KEY_ISSUE = ""
        val CREATE = "create"
        val UPDATE = "update"

        @Throws(JSONException::class)
        fun buildJSON(description: String): Pair<String, Request> {
            mContentObject.put(KEY_ID, ID)
                .put(KEY_SUBJECT, SUBJECT)
                .put(KEY_DESCRIPTION, description)
            mIssueObj.put(KEY_ISSUE, mContentObject)
            Log.w(TAG, "$KEY_ISSUE: $mIssueObj")
            val mediaType: MediaType? = FORMAT_JSON.toMediaTypeOrNull()
            val requestBody: RequestBody = RequestBody.create(mediaType, mIssueObj.toString())
            return Pair(CREATE,
                Request.Builder()
                    .url(REQUEST_URL)
                    .addHeader(KEY_HEAD_TOKEN, HEAD_TOKEN)
                    .addHeader(CONTENT_TYPE, FORMAT_JSON)
                    .post(requestBody)
                    .build()
            )
        }

        fun buildZIP(file: File, id: Int): Pair<String, Request?> {
            if (!file.exists()) return Pair(UPDATE, null)
            val builder: MultipartBody.Builder = MultipartBody.Builder().setType(MultipartBody.FORM)
            val mediaType: MediaType? = FORMAT_ZIP.toMediaTypeOrNull()
            val requestBody: RequestBody = RequestBody.Companion.create(mediaType, file)
            builder.addFormDataPart(KEY_FILE, file.name, requestBody)
            builder.addFormDataPart(KEY_ID, "$id")
            return Pair(UPDATE,
                Request.Builder()
                    .url(REQUEST_URL)
                    .addHeader(KEY_HEAD_TOKEN, HEAD_TOKEN)
                    .addHeader(CONTENT_TYPE, FORMAT_ZIP)
                    .post(builder.build())
                    .build()
            )
        }
    }

    private fun sendMsg(request: Request) : Response? {
        try {
            val okHttpClient = OkHttpClient()
            val call = okHttpClient.newCall(request)
            return call.execute()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    fun post() {
        Thread{
            request?.also { request ->
                if (request.second == null) return@also
                sendMsg(request.second!!)?.let {
                    if (it.code < 300) {
                        if (this::mCallback.isInitialized) {
                            try {
                                mId = it.message.toInt()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                            when (request.first) {
                                CREATE -> mCallback.createResponse(it, mId)
                                UPDATE -> mCallback.updateResponse(it)
                            }
                        }
                    }
                }
            }
        }.start()
    }


    fun setCallback(callback: Callback) {
        mCallback = callback
    }

    interface Callback {
        fun createResponse(response: Response, id: Int)
        fun updateResponse(response: Response)
    }
}