
package com.softwinner.testad;

import android.widget.Button;
import android.app.Activity;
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

public class MainActivity extends Activity  {

    private static final String TAG = "Test_AD_MainActivity";
    private static final int REQUEST_LOGO = 0x1;
    private static final int REQUEST_ANIMATION = 0x2;
    private Button logoButton;
    private Button animationButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        logoButton = (Button) findViewById(R.id.buttonSetLogo);
        animationButton = (Button) findViewById(R.id.buttonSetAnimation);
        logoButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("*/*");
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                startActivityForResult(intent,REQUEST_LOGO);
            }
        });
        animationButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("*/*");
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                startActivityForResult(intent,REQUEST_ANIMATION);
            }
        });
     }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == REQUEST_LOGO && resultCode == RESULT_OK){
            Uri uri = data.getData();
            if(uri != null){
                String path = DocUtils.getFilePathByUri(this, uri);
                Log.d(TAG,"boot path:" + path);
                AdManager.setBootLogo(path);
                Toast.makeText(MainActivity.this, "set BootLogo", Toast.LENGTH_SHORT).show();
            }
        }
        if(requestCode == REQUEST_ANIMATION && resultCode == RESULT_OK){
            Uri uri = data.getData();
            if(uri != null){
                String path = DocUtils.getFilePathByUri(this, uri);
                Log.d(TAG,"animation path:" + path);
                // if (path.startsWith("/storage/emulated/0"))
                //     path = path.replaceAll("/storage/emulated/0","/storage/emulated/legacy");
                AdManager.setBootAnimation(path);
                Toast.makeText(MainActivity.this, "set BootAnimation", Toast.LENGTH_SHORT).show();
            }
        }
    }

}
