package com.softwinner.dvr.ui.activity;

import android.Manifest;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.v7.widget.AppCompatSpinner;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import com.softwinner.dvr.R;
import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.permission.PermissionsManager;
import com.softwinner.dvr.permission.PermissionsResultAction;
import com.softwinner.dvr.util.Logger;
import com.softwinner.dvr.util.StorageUtils;

public class ChoiceCameraActivity extends BaseActivity {
    private static final String TAG = "ChoiceCameraActivity";
    private AppCompatSpinner mChoiceSpinner;
    private AppCompatSpinner mChoicePreviewTypeSpinner;
    private Spinner mFrontSpinner;
    private Spinner mReverseSpinner;
    private Spinner mRightSpinner;
    private Spinner mLeftSpinner;
    private Spinner mInnerSpinner;
    private Spinner mBottomSpinner;

    private ArrayAdapter mFrontAdapter;
    private ArrayAdapter mReverseAdapter;
    private ArrayAdapter mRightAdapter;
    private ArrayAdapter mLeftAdapter;
    private ArrayAdapter mInnerAdapter;
    private ArrayAdapter mBottomAdapter;

    private ProgressDialog mFormatProgressDialog;

    private Handler mFormatHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 0:
                    if (mFormatProgressDialog != null) {
                        mFormatProgressDialog.dismiss();
                    }
                    Intent intent1 = new Intent(ChoiceCameraActivity.this, RecordActivity.class);
                    startActivity(intent1);
                    finish();
                    break;
                case -1:
                    if (mFormatProgressDialog != null) {
                        mFormatProgressDialog.dismiss();
                    }

                    Toast.makeText(ChoiceCameraActivity.this, R.string.format_failed, Toast
                            .LENGTH_LONG).show();
                    break;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        boolean result = PermissionsManager.getInstance().hasPermission(getApplicationContext(),
                Manifest.permission.MANAGE_EXTERNAL_STORAGE);
        if (!result) {
            PermissionsManager.getInstance().requestPermissionsIfNecessaryForResult(this, new
                    String[]{Manifest.permission.MANAGE_EXTERNAL_STORAGE}, new
                    PermissionsResultAction() {
                @Override
                public void onGranted() {

                }

                @Override
                public void onDenied(String permission) {

                }
            });
        }

        if (DVRPreference.getInstance(this).isFirstStart()) {
            DVRApplication.getInstance().reset();
            setContentView(R.layout.activity_choice_camera);
            initView();
        } else {
            Intent intent2 = new Intent(this, RecordActivity.class);
            startActivity(intent2);
            finish();
        }
    }

    private void initView() {
        mChoiceSpinner = (AppCompatSpinner) findViewById(R.id.choice_s);
        mChoiceSpinner.setSelection(DVRPreference.getInstance(this).getDVRType());

        mChoicePreviewTypeSpinner = (AppCompatSpinner) findViewById(R.id.choice_preview_type);
        mChoicePreviewTypeSpinner.setSelection(DVRPreference.getInstance(this).getDVRPreviewType());
        mFrontSpinner = (Spinner) findViewById(R.id.front_s);
        mFrontSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int index = Integer.parseInt(mFrontAdapter.getItem(position).toString());
                Logger.d(TAG,"FrontSpinner select "+index);
                DVRPreference.getInstance(getApplicationContext()).setFrontCameraId(index);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        mReverseSpinner = (Spinner) findViewById(R.id.reverse_s);
        mReverseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int index = Integer.parseInt(mReverseAdapter.getItem(position).toString());
                Logger.d(TAG,"ReverseAdapter select "+index);
                DVRPreference.getInstance(getApplicationContext()).setReverseCameraId(index);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        mRightSpinner = (Spinner) findViewById(R.id.right_s);
        mRightSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int index = Integer.parseInt(mRightAdapter.getItem(position).toString());
                Logger.d(TAG,"RightAdapter select "+index);
                DVRPreference.getInstance(getApplicationContext()).setRightCameraId(index);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        mLeftSpinner = (Spinner) findViewById(R.id.left_s);
        mLeftSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int index = Integer.parseInt(mLeftAdapter.getItem(position).toString());
                Logger.d(TAG,"LeftAdapter select "+index);
                DVRPreference.getInstance(getApplicationContext()).setLeftCameraId(index);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        mInnerSpinner = (AppCompatSpinner) findViewById(R.id.inner_s);
        mInnerSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int index = Integer.parseInt(mInnerAdapter.getItem(position).toString());
                Logger.d(TAG,"InnerAdapter select "+index);
                DVRPreference.getInstance(getApplicationContext()).setInnerCameraId(index);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });        
        mBottomSpinner = (AppCompatSpinner) findViewById(R.id.bottom_s);
        mBottomSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int index = Integer.parseInt(mBottomAdapter.getItem(position).toString());
                Logger.d(TAG,"BottomAdapter select "+index);
                DVRPreference.getInstance(getApplicationContext()).setBottomCameraId(index);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });              

        mChoiceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedDVRType(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        mChoicePreviewTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position == 0) {
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_720P_25FPS);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(25);
                } else if(position == 1) {
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_720P_30FPS);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(30);
                } else if(position == 2) {
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_1080P_25FPS);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(25);
                } else if(position == 3) {
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_1080P_30FPS);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(30);
                } else if(position == 4) {
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_1440x576_PAL);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(25);
                } else if(position == 5) {
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_1440x480_NTSC);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(25);
                } else if(position == 6){
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_TD104_PAL);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(25);
                } else if(position == 7){
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_TD104_NTSC);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(25);
                } else if(position == 8){
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_UVC_640x480P_25FPS);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(25);
                } else if(position == 9){
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_UVC_640x480P_30FPS);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(30);
                } else {
                    DVRPreference.getInstance(getApplicationContext()).setDVRPreviewType(DVRPreference.DVR_PREVIEW_720P_25FPS);
                    DVRPreference.getInstance(getApplicationContext()).setFrameRate(25);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        findViewById(R.id.ok_b).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchDVR();
            }
        });
    }


    private void switchDVR() {
        //格式化sdCard
        //1.card是否存在
        if (false/*StorageUtils.haveExtraSdcard(getApplicationContext())*/) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage(R.string.format_sdcard_alert);
            builder.setPositiveButton(R.string.sure, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                    formatSdcard();
                }
            });
            builder.create().show();
        } else {
            DVRApplication.getInstance().reset();
            Intent intent3 = new Intent(ChoiceCameraActivity.this, RecordActivity.class);
            startActivity(intent3);
            finish();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Logger.i(TAG,"---onStart");
    }


    private void formatSdcard() {
        if (mFormatProgressDialog == null) {
            mFormatProgressDialog = new ProgressDialog(this);
            mFormatProgressDialog.setCanceledOnTouchOutside(false);
            mFormatProgressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        }
        mFormatProgressDialog.setMessage(getString(R.string.format_sdcard));
        mFormatProgressDialog.show(this, getString(R.string.format_sdcard), getString(R.string
                .please_wait));
        new Thread() {
            @Override
            public void run() {
                String[] paths = StorageUtils.getStoragePaths(getApplicationContext());
                for (String path : paths) {
                    if (path.contains("card")) {
                        mFormatHandler.sendEmptyMessageDelayed(-1, 60000);
                        StorageUtils.diskFormat(getApplicationContext(), path);
                        mFormatHandler.removeMessages(-1);
                        mFormatHandler.sendEmptyMessage(0);
                    }
                }
                mFormatHandler.sendEmptyMessage(0);
            }
        }.start();

    }

    private void selectedDVRType(int type) {
        DVRPreference.getInstance(getApplicationContext()).setDVRType(type);
        hideAllSpinnerView();
        switch (type) {
            case DVRPreference.DVR_TYPE_SINGLE_CAMERA:
                oneCamera();
                break;
            case DVRPreference.DVR_TYPE_TWO_CAMERA:
                twoCamera();
                break;
            case DVRPreference.DVR_TYPE_FOUR_CAMERA:
                fourCamera();
                break;
            case DVRPreference.DVR_TYPE_SIX_CAMERA:
                sixCamera();
                break;       
            case DVRPreference.DVR_TYPE_TWO_TO_ONE:
                two2oneCsiCamera();
                break;
            case DVRPreference.DVR_TYPE_FOUR_TO_ONE:
                four2OneCsiCamera();
                break;
            case DVRPreference.DVR_TYPE_SIX_TO_ONE:
                six2OneCsiCamera();
                break;                
            case DVRPreference.DVR_TYPE_CSI_GPU_COMPOSE:
                awGpuComposeCamera();
                break;
            case DVRPreference.DVR_TYPE_CSI_360:
                aw360Camera();
                break;
            default:
                oneCamera();
        }
    }

    private void oneCamera() {
        mFrontAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mFrontSpinner.setAdapter(mFrontAdapter);
        mFrontSpinner.setVisibility(View.VISIBLE);
        mReverseSpinner.setVisibility(View.GONE);
        mLeftSpinner.setVisibility(View.GONE);
        mRightSpinner.setVisibility(View.GONE);
        mFrontSpinner.setEnabled(true);
    }

    private void twoCamera() {
        mFrontAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mFrontSpinner.setAdapter(mFrontAdapter);
        mFrontSpinner.setSelection(0);
        mReverseAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.all_ids));
        mReverseSpinner.setAdapter(mReverseAdapter);
        mReverseSpinner.setSelection(4);
        mFrontSpinner.setVisibility(View.VISIBLE);
        mReverseSpinner.setVisibility(View.VISIBLE);
        mLeftSpinner.setVisibility(View.GONE);
        mRightSpinner.setVisibility(View.GONE);

        mFrontSpinner.setEnabled(true);
        mReverseSpinner.setEnabled(true);
    }

    private void fourCamera() {
        mFrontAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mFrontSpinner.setAdapter(mFrontAdapter);
        mReverseAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.all_ids));
        mReverseSpinner.setAdapter(mReverseAdapter);
        mLeftAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources()
                .getStringArray(R.array.all_ids));
        mLeftSpinner.setAdapter(mLeftAdapter);
        mRightAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mRightSpinner.setAdapter(mRightAdapter);
        mFrontSpinner.setVisibility(View.VISIBLE);
        mReverseSpinner.setVisibility(View.VISIBLE);
        mLeftSpinner.setVisibility(View.VISIBLE);
        mRightSpinner.setVisibility(View.VISIBLE);

        mFrontSpinner.setSelection(0);
        mReverseSpinner.setSelection(4);
        mLeftSpinner.setSelection(8);
        mRightSpinner.setSelection(12);
    }

    private void sixCamera() {
        mFrontAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mFrontSpinner.setAdapter(mFrontAdapter);
        mReverseAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.all_ids));
        mReverseSpinner.setAdapter(mReverseAdapter);
        mLeftAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources()
                .getStringArray(R.array.all_ids));
        mLeftSpinner.setAdapter(mLeftAdapter);
        mRightAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));

        mLeftAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources()
                .getStringArray(R.array.all_ids));
        mLeftSpinner.setAdapter(mLeftAdapter);
        mRightAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mRightSpinner.setAdapter(mRightAdapter);

        mInnerAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mInnerSpinner.setAdapter(mInnerAdapter);
        mBottomAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mBottomSpinner.setAdapter(mBottomAdapter);        

        mFrontSpinner.setVisibility(View.VISIBLE);
        mReverseSpinner.setVisibility(View.VISIBLE);
        mLeftSpinner.setVisibility(View.VISIBLE);
        mRightSpinner.setVisibility(View.VISIBLE);
        mInnerSpinner.setVisibility(View.VISIBLE);
        mBottomSpinner.setVisibility(View.VISIBLE);

        mFrontSpinner.setSelection(0);
        mReverseSpinner.setSelection(4);
        mLeftSpinner.setSelection(8);
        mRightSpinner.setSelection(12);
        mInnerSpinner.setSelection(16);
        mBottomSpinner.setSelection(17);
    }

    private void hideAllSpinnerView(){
        mFrontSpinner.setVisibility(View.INVISIBLE);
        mReverseSpinner.setVisibility(View.INVISIBLE);
        mLeftSpinner.setVisibility(View.INVISIBLE);
        mRightSpinner.setVisibility(View.INVISIBLE);
        mInnerSpinner.setVisibility(View.INVISIBLE);
        mBottomSpinner.setVisibility(View.INVISIBLE);
    }

    private void two2oneCsiCamera() {
        mFrontAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mFrontSpinner.setAdapter(mFrontAdapter);
        mReverseAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.all_ids));
        mReverseSpinner.setAdapter(mReverseAdapter);
        mLeftAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources()
                .getStringArray(R.array.all_ids));
        mLeftSpinner.setAdapter(mLeftAdapter);
        mRightAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mRightSpinner.setAdapter(mRightAdapter);
        mFrontSpinner.setVisibility(View.VISIBLE);
        mReverseSpinner.setVisibility(View.GONE);
        mLeftSpinner.setVisibility(View.GONE);
        mRightSpinner.setVisibility(View.GONE);

        mFrontSpinner.setSelection(0);
        mReverseSpinner.setSelection(4);
    }

    private void four2OneCsiCamera() {
        mFrontAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mFrontSpinner.setAdapter(mFrontAdapter);
        mReverseAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.all_ids));
        mReverseSpinner.setAdapter(mReverseAdapter);
        mLeftAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources()
                .getStringArray(R.array.all_ids));
        mLeftSpinner.setAdapter(mLeftAdapter);
        mRightAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mRightSpinner.setAdapter(mRightAdapter);
        mFrontSpinner.setVisibility(View.VISIBLE);
        mReverseSpinner.setVisibility(View.GONE);
        mLeftSpinner.setVisibility(View.GONE);
        mRightSpinner.setVisibility(View.GONE);

        mFrontSpinner.setSelection(0);
        mReverseSpinner.setSelection(4);
        mLeftSpinner.setSelection(8);
        mRightSpinner.setSelection(12);
        mFrontSpinner.setEnabled(true);
        mReverseSpinner.setEnabled(true);
        mLeftSpinner.setEnabled(true);
        mRightSpinner.setEnabled(true);
    }

    private void six2OneCsiCamera() {
        mFrontAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mFrontSpinner.setAdapter(mFrontAdapter);
        mReverseAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.all_ids));
        mReverseSpinner.setAdapter(mReverseAdapter);
        mLeftAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources()
                .getStringArray(R.array.all_ids));
        mLeftSpinner.setAdapter(mLeftAdapter);
        mRightAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mRightSpinner.setAdapter(mRightAdapter);
        mFrontSpinner.setVisibility(View.VISIBLE);
        mReverseSpinner.setVisibility(View.GONE);
        mLeftSpinner.setVisibility(View.GONE);
        mRightSpinner.setVisibility(View.GONE);
        mInnerSpinner.setVisibility(View.GONE);
        mBottomSpinner.setVisibility(View.GONE);

        mFrontSpinner.setSelection(0);
        mReverseSpinner.setSelection(4);
        mLeftSpinner.setSelection(8);
        mRightSpinner.setSelection(12);
        mInnerSpinner.setSelection(16);
        mBottomSpinner.setSelection(17);
        mFrontSpinner.setEnabled(true);
        mReverseSpinner.setEnabled(true);
        mLeftSpinner.setEnabled(true);
        mRightSpinner.setEnabled(true);
        mInnerSpinner.setEnabled(true);
        mBottomSpinner.setEnabled(true);
    }


    private void awGpuComposeCamera(){
        mFrontAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.csi_ids));
        mFrontSpinner.setAdapter(mFrontAdapter);
        mReverseAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.csi_ids));
        mReverseSpinner.setAdapter(mReverseAdapter);
        mLeftAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources()
                .getStringArray(R.array.csi_ids));
        mLeftSpinner.setAdapter(mLeftAdapter);
        mRightAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.csi_ids));
        mRightSpinner.setAdapter(mRightAdapter);
        mFrontSpinner.setVisibility(View.VISIBLE);
        mReverseSpinner.setVisibility(View.GONE);
        mLeftSpinner.setVisibility(View.GONE);
        mRightSpinner.setVisibility(View.GONE);

        mFrontSpinner.setSelection(0);
        mReverseSpinner.setSelection(4);
        mLeftSpinner.setSelection(8);
        mRightSpinner.setSelection(12);
    }

    private void aw360Camera() {
        mFrontAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mFrontSpinner.setAdapter(mFrontAdapter);
        mReverseAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.all_ids));
        mReverseSpinner.setAdapter(mReverseAdapter);
        mLeftAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources()
                .getStringArray(R.array.all_ids));
        mLeftSpinner.setAdapter(mLeftAdapter);
        mRightAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, getResources
                ().getStringArray(R.array.all_ids));
        mRightSpinner.setAdapter(mRightAdapter);
        mFrontSpinner.setVisibility(View.VISIBLE);
        mReverseSpinner.setVisibility(View.GONE);
        mLeftSpinner.setVisibility(View.GONE);
        mRightSpinner.setVisibility(View.GONE);

        mFrontSpinner.setSelection(0);
        mReverseSpinner.setSelection(4);
        mLeftSpinner.setSelection(8);
        mRightSpinner.setSelection(12);
        mFrontSpinner.setEnabled(true);
        mReverseSpinner.setEnabled(true);
        mLeftSpinner.setEnabled(true);
        mRightSpinner.setEnabled(true);
    }
    private void oneUsbCamera() {
        mFrontAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, new
                String[]{"10"});
        mRightSpinner.setVisibility(View.GONE);
        mLeftSpinner.setVisibility(View.GONE);
        mReverseSpinner.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        Logger.i(TAG, "---onDestroy");
        DVRPreference.getInstance(this).setFirstStart(false);
        super.onDestroy();
    }
}
