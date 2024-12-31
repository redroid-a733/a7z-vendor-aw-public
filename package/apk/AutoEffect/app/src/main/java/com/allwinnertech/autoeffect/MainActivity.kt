package com.allwinnertech.autoeffect

import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.media.AudioManager
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.Manifest
import android.widget.EditText
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    var mode = 0
    var device = "Speaker"
    var ap_name = ""
    var sub_id = 0
    val TAG = "AutoEffect"
    val KEY_SFX = "audio_sound_effects"
    private val REQUEST_CODE_MODIFY_AUDIO_SETTINGS = 1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val spinner_mode = findViewById<Spinner>(R.id.spinner_mode)
        val items_mode = arrayOf("Sync", "Setup", "Setup_done")
        val adapter_mode =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items_mode)
        spinner_mode.adapter = adapter_mode
        spinner_mode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                mode = items_mode.indexOf(items_mode.get(position))
                Log.d(TAG, "mode = $mode")
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
        //
        val spinner_device = findViewById<Spinner>(R.id.spinner_device)
        val items_device = arrayOf("Mixer", "Speaker", "Hpout", "MIC", "MIC_PHONE", "MIC_PHONE_AEC")
        val adapter_device =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items_device)
        spinner_device.adapter = adapter_device
        spinner_device.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                device = items_device.get(position)
                Log.d(TAG, "device = $device")
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        // initialize spinner_algorithm
        val spinner_algorithm = findViewById<Spinner>(R.id.spinner_algorithm)
        val items = arrayOf("VOLUME", "DELAY", "EQ", "ROUTE", "RTC_AEC")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
        spinner_algorithm.adapter = adapter
        spinner_algorithm.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                ap_name = items.get(position)
                Log.d(TAG, "algorithm = $ap_name")
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
        // initialize sub_id
        val spinner_subid = findViewById<Spinner>(R.id.spinner_subid)
        val items_subid = arrayOf("0", "1", "2", "3")
        val adapter_subid =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items_subid)
        spinner_subid.adapter = adapter_subid
        spinner_subid.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                sub_id = items_subid.get(position).toInt()
                Log.d(TAG, "sub_id = $sub_id")
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        val text_key = findViewById<EditText>(R.id.editTextKey)
        val text_val = findViewById<EditText>(R.id.editTextVal)

        val button_send = findViewById<View>(R.id.button)
        button_send.setOnClickListener {

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.MODIFY_AUDIO_SETTINGS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                Log.d(TAG, "permission not granted")
                // Permission is not granted, request it
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.MODIFY_AUDIO_SETTINGS),
                    REQUEST_CODE_MODIFY_AUDIO_SETTINGS
                )
            } else {
                // Permission already granted, you can perform your audio modification here
                Log.d(TAG, "permission granted")
            }
            Log.d(
                TAG,
                "mode = $mode, device = $device, ap_name = $ap_name, sub_id = $sub_id, setup_mode = $mode, key = ${text_key.text}, val = ${text_val.text}"
            )
            val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
            audioManager.setParameters("${KEY_SFX}={\"dev_name\":\"$device\",\"ap_name\":\"$ap_name\",\"ap_sub_id\":$sub_id,\"setup_mode\":$mode,\"param_type\":\"${text_key.text}\",\"param\":{${text_val.text}}}")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_CODE_MODIFY_AUDIO_SETTINGS -> {
                if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                    // Permission was granted, you can perform your audio modification here
                    Log.d(TAG, "permission granted")
                } else {
                    // Permission denied, show a message to the user
                    Toast.makeText(
                        this,
                        "Permission denied to modify audio settings",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                return
            }
            // Handle other permissions if you have more
        }
    }
}
