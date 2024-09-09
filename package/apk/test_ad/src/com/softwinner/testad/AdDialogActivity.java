
package com.softwinner.testad;

import android.provider.MediaStore;
import android.widget.Button;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.softwinner.AdManager;
import android.util.Log;
import android.net.Uri;
import android.content.Intent;
import android.content.ActivityNotFoundException;

import com.softwinner.testad.R;

public class AdDialogActivity extends Activity  {

    private static final String TAG = "AdDialogActivity";
    private static final int REQUEST_LOGO = 0x0;
    private static final int REQUEST_ANIMATION = 0x1;

    private static final String RESERVE_0_BOOT_LOGO = "/Reserve0/bootlogo.bmp";
    private static final String RESERVE_0_BOOT_ANIMATION = "/Reserve0/bootanimation.zip";

    private AlertDialog listDialog = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate!!!");
        String[] choices = getResources().getStringArray(R.array.boot_logo_animation_choices);
        listDialog = new AlertDialog.Builder(this)
                    .setTitle("")
                    .setItems(choices, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int index) {
                            String type = null;
                            Log.d(TAG, "onCreate index=" + index);
                            int requestCode = -1;
                            switch (index) {
                                case REQUEST_LOGO:
                                    type = "image/*";
                                    requestCode = REQUEST_LOGO;
                                    break;
                                case REQUEST_ANIMATION:
                                    type = "application/zip";
                                    requestCode = REQUEST_ANIMATION;
                                    break;
                            }
                            openDocument(type, requestCode);
                        }
                    }).create();
        listDialog.setCanceledOnTouchOutside(false);
        listDialog.show();
    }

    private void openDocument(String type, int requestCode) {
        Log.d(TAG, "openDocument type=" + type + " requestCode=" + requestCode);
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        //intent.setType(type);
        intent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, type);
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        Log.d(TAG, "onActivityResult resultCode=" + resultCode + " requestCode=" + requestCode);
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == REQUEST_LOGO && resultCode == RESULT_OK){
            Uri uri = data.getData();
            if(uri != null){
                String path = DocUtils.getFilePathByUri(this, uri);
                Log.d(TAG,"boot path:" + path);
                if (path != null) AdManager.setBootLogo(path);
                Toast.makeText(AdDialogActivity.this, "set BootLogo path=" + path, Toast.LENGTH_SHORT).show();
            }
        }
        if(requestCode == REQUEST_ANIMATION && resultCode == RESULT_OK){
            Uri uri = data.getData();
            if(uri != null){
                String path = DocUtils.getFilePathByUri(this, uri);
                Log.d(TAG,"animation path:" + path);
                AdManager.copyFile(path, RESERVE_0_BOOT_ANIMATION);
                Toast.makeText(AdDialogActivity.this, "set BootAnimation path=" + path, Toast.LENGTH_SHORT).show();
            }
        }
        listDialog.dismiss();
        finish();
    }
}
