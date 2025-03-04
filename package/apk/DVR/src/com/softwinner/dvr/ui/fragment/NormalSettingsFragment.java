package com.softwinner.dvr.ui.fragment;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.softwinner.dvr.R;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.ui.activity.ChoiceCameraActivity;
import com.softwinner.dvr.ui.activity.RecordActivity;
import com.softwinner.dvr.util.Logger;
import com.softwinner.dvr.util.StorageUtils;

import java.util.Arrays;

public class NormalSettingsFragment extends Fragment implements View.OnClickListener,
        CompoundButton.OnCheckedChangeListener {
    private static final String TAG = "NormalSettingsFragment";

    private static final String USB_PATH1 = "/mnt/media_rw";
    private static final String USB_PATH2 = "udisk";
    private static final String USB_PATH3 = "usb";
    private static final String CARD_PATH1 = "extsd";
    private static final String STORAGE_INTERNAL_PATH = "/storage/emulated";
    private static final String T527V_DEFAULT_STORAGE_PATH = "/mnt/user/";

    Switch mAutoRunSwitch;
    Switch mWaterMakerSwitch;
    Switch mMuteSwitch;
    Switch mBackstageRecordSwitch;
    Switch mMirrorSwitch_f;
    Switch mMirrorSwitch_l;
    Switch mMirrorSwitch_r;
    Switch mMirrorSwitch_b;
    Switch mMirrorSwitch_i;
    Switch mMirrorSwitch_u;
    Switch mDoubleStreamSwitch;
    Switch mSubStreamSwitch;
    View mTimeLapseView;
    TextView mTimeLapseTV;

    View mStoragePathView;
    TextView mStoragePathTV;
    View mDurationView;
    TextView mDurationTV;
    RelativeLayout mDVRLayout;
    TextView mDVRTypeTV;
    EditText mWaterMarkEt;

    TextView mPreTextView;
    ImageView mPreImageView;
    Switch mPreSwitch;

    public NormalSettingsFragment() {
    }

    public static NormalSettingsFragment newInstance() {
        NormalSettingsFragment fragment = new NormalSettingsFragment();
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle
            savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_normal_settings, container, false);
        initView(view);
        return view;
    }

    private void initView(View view) {
        mAutoRunSwitch = (Switch) view.findViewById(R.id.autoRun);
        mMuteSwitch = (Switch) view.findViewById(R.id.mute_S);

        mMirrorSwitch_f = (Switch)view.findViewById(R.id.mirror_f);
        mMirrorSwitch_l = (Switch)view.findViewById(R.id.mirror_l);
        mMirrorSwitch_r = (Switch)view.findViewById(R.id.mirror_r);
        mMirrorSwitch_b = (Switch)view.findViewById(R.id.mirror_b);
        mMirrorSwitch_i = (Switch)view.findViewById(R.id.mirror_i);
        mMirrorSwitch_u = (Switch)view.findViewById(R.id.mirror_u);

        mBackstageRecordSwitch = (Switch) view.findViewById(R.id.background_record_S);
        mWaterMakerSwitch = (Switch) view.findViewById(R.id.waterMaker_S);
        mStoragePathView = view.findViewById(R.id.storagePathRL);
        mStoragePathTV = (TextView) view.findViewById(R.id.storagePathTV);
        mDurationTV = (TextView) view.findViewById(R.id.durationTV);
        mDurationView = view.findViewById(R.id.durationRL);
        mDVRTypeTV = (TextView) view.findViewById(R.id.typeTV);
        mDVRLayout = (RelativeLayout) view.findViewById(R.id.dvrTypeRL);
        mPreImageView = (ImageView) view.findViewById(R.id.show_info_iv);
        mPreTextView = (TextView) view.findViewById(R.id.pre_allocation_tv);
        mPreSwitch = (Switch) view.findViewById(R.id.pre_allocation_S);
        mWaterMarkEt = (EditText)view.findViewById(R.id.watermarke_value);

        mDoubleStreamSwitch = (Switch)view.findViewById(R.id.double_stream_S);
        mDoubleStreamSwitch.setVisibility(View.GONE);
        mSubStreamSwitch = (Switch)view.findViewById(R.id.sub_stream_S);
        mTimeLapseView = view.findViewById(R.id.timeLapseRL);
        mTimeLapseTV = (TextView) view.findViewById(R.id.timeLapseTV);
    }

    @Override
    public void onResume() {
        super.onResume();
        init();
    }

    private void init() {
        mStoragePathTV.setText(
                changeStoragePathToMnt(DVRPreference.getInstance(getContext()).getRecordPath())
        );
        mStoragePathView.setOnClickListener(this);
        mDurationView.setOnClickListener(this);
        mDurationTV.setText(DVRPreference.getInstance(getContext()).getRecordDuration() / (60*1000) +
                "min");
        mDVRTypeTV.setText(getResources().getStringArray(R.array.choice_type)[DVRPreference
                .getInstance(getActivity()).getDVRType()]);
        mDVRLayout.setOnClickListener(this);
        mAutoRunSwitch.setChecked(DVRPreference.getInstance(getContext()).isAutoStart());
        mWaterMakerSwitch.setChecked(DVRPreference.getInstance(getContext()).haveWaterMark());
        mBackstageRecordSwitch.setChecked(DVRPreference.getInstance(getContext())
                .isBackstageRecord());
        mMuteSwitch.setChecked(DVRPreference.getInstance(getContext()).isRecordMute());
        mPreSwitch.setChecked(DVRPreference.getInstance(getContext()).isPreAllocation());
        mWaterMarkEt.setText(DVRPreference.getInstance(getContext()).getWaterMarkStr());

        mMirrorSwitch_f.setChecked(DVRPreference.getInstance(getContext()).isMirror(0));
        mMirrorSwitch_f.setOnCheckedChangeListener(this);
        mMirrorSwitch_l.setChecked(DVRPreference.getInstance(getContext()).isMirror(2));
        mMirrorSwitch_l.setOnCheckedChangeListener(this);
        mMirrorSwitch_r.setChecked(DVRPreference.getInstance(getContext()).isMirror(3));
        mMirrorSwitch_r.setOnCheckedChangeListener(this);
        mMirrorSwitch_b.setChecked(DVRPreference.getInstance(getContext()).isMirror(1));
        mMirrorSwitch_b.setOnCheckedChangeListener(this);
        mMirrorSwitch_i.setChecked(DVRPreference.getInstance(getContext()).isMirror(4));
        mMirrorSwitch_i.setOnCheckedChangeListener(this);
        mMirrorSwitch_u.setChecked(DVRPreference.getInstance(getContext()).isMirror(5));
        mMirrorSwitch_u.setOnCheckedChangeListener(this);

        mAutoRunSwitch.setOnCheckedChangeListener(this);
        mWaterMakerSwitch.setOnCheckedChangeListener(this);
        mMuteSwitch.setOnCheckedChangeListener(this);
        mBackstageRecordSwitch.setOnCheckedChangeListener(this);
        mPreSwitch.setOnCheckedChangeListener(this);
        mPreImageView.setOnClickListener(this);

        mTimeLapseView.setOnClickListener(this);
        int mTimeLapseIntermission = DVRPreference.getInstance(getContext()).getTimeLapseIntermission();
        if(mTimeLapseIntermission == 0) {
            mTimeLapseTV.setText(R.string.time_lapse_close);
        } else {
            mTimeLapseTV.setText(mTimeLapseIntermission + "s");
        }
        mDoubleStreamSwitch.setChecked(DVRPreference.getInstance(getContext()).isDoubleStream());
        mDoubleStreamSwitch.setOnCheckedChangeListener(this);

        mSubStreamSwitch.setChecked(DVRPreference.getInstance(getContext()).isSubStream());
        mSubStreamSwitch.setOnCheckedChangeListener(this);
    }

    @Override
    public void onPause() {
        super.onPause();
        String waterMarkStr = mWaterMarkEt.getText().toString();
        DVRPreference.getInstance(getContext())
                .setWaterMarkStr(waterMarkStr);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.dvrTypeRL:
                Logger.d(TAG,"onClick dvrTypeRL");
                choiceDVRType();
                break;
            case R.id.durationRL:
                Logger.d(TAG,"onClick durationRL");
                setDuration();
                break;
            case R.id.storagePathRL:
                Logger.d(TAG,"onClick storagePathRL");
                selectStorage();
                break;
            case R.id.timeLapseRL:
                Logger.d(TAG,"onClick timeLapseRL");
                setTimeLapseIntermission();
                break;
            case R.id.show_info_iv:
                if (mPreTextView.getVisibility() == View.VISIBLE) {
                    mPreTextView.setVisibility(View.GONE);
                    mPreImageView.setImageResource(R.drawable.ic_to_bottom);
                } else {
                    mPreTextView.setVisibility(View.VISIBLE);
                    mPreImageView.setImageResource(R.drawable.ic_to_top);
                }
                break;
        }
    }

    private void choiceDVRType() {
        DVRPreference.getInstance(getContext()).setFirstStart(true);
        Intent intent = new Intent(getActivity(), ChoiceCameraActivity.class);
        startActivity(intent);
        getActivity().finish();
    }

    private void setDuration() {
        int during = DVRPreference.getInstance(getContext()).getRecordDuration();
        int defalutSelect = 0;
        if(during == 1 * 60 * 1000){
            defalutSelect = 0;
        }else if(during == 3 * 60 * 1000){
            defalutSelect = 1;
        }else if(during == 5 * 60 * 1000){
            defalutSelect = 2;
        }

        final String[] items = new String[] { "1min", "3min", "5min"};
        new AlertDialog.Builder(getActivity(),android.R.style.Theme_Material_Dialog_Alert)
        .setTitle(getString(R.string.settings_record_duration))
        .setSingleChoiceItems(items, defalutSelect, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(final DialogInterface dialog,final int which) {
                if (DVRPreference.getInstance(getContext()).isPreAllocation() &&
                        (DVRPreference.getInstance(getContext()).getRecordPath().contains(USB_PATH1) ||
                            DVRPreference.getInstance(getContext()).getRecordPath().contains(USB_PATH2) ||
                            DVRPreference.getInstance(getContext()).getRecordPath().contains(USB_PATH3) ||
                            DVRPreference.getInstance(getContext()).getRecordPath().contains(CARD_PATH1))){
                    showNeedFormatUsbDisk(new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.dismiss();
                        }
                    }, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            Logger.d(TAG, "-----setDuration----" + which);
                            if(0 == which){
                                DVRPreference.getInstance(getContext()).setRecordDuration(1 * 60 * 1000);
                            }else if(1 == which){
                                DVRPreference.getInstance(getContext()).setRecordDuration(3 * 60 * 1000);
                            }else if(2 == which){
                                DVRPreference.getInstance(getContext()).setRecordDuration(5 * 60 * 1000);
                            }
                            // TODO Auto-generated method stub
                            mDurationTV.setText(items[which]);
                            dialog.dismiss();
                            formatSdcard();
                        }
                    });
                    return;
                }

                Logger.d(TAG, "-----setDuration----" + which);
                if(0 == which){
                    DVRPreference.getInstance(getContext()).setRecordDuration(1 * 60 * 1000);
                }else if(1 == which){
                    DVRPreference.getInstance(getContext()).setRecordDuration(3 * 60 * 1000);
                }else if(2 == which){
                    DVRPreference.getInstance(getContext()).setRecordDuration(5 * 60 * 1000);
                }
                // TODO Auto-generated method stub
                mDurationTV.setText(items[which]);
                dialog.dismiss();
            }
        }).create().show();
    }

    private void showNeedFormatUsbDisk(final DialogInterface.OnClickListener cancel, DialogInterface.OnClickListener ok){
        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setCancelable(false)
                .setMessage(R.string.format_sdcard_alert)
                .setNegativeButton(R.string.cancel, cancel)
                .setPositiveButton(R.string.sure,ok)
                .create();
        dialog.show();
    }

    private void selectStorage() {
        final String[] paths = StorageUtils.getStoragePaths(getContext());
        int checkedItem = Arrays.binarySearch(paths, DVRPreference.getInstance(getContext())
                .getRecordPath());
        if (paths != null) {
            for (int i = 0; i < paths.length; i++) {
                if (paths[i].startsWith(STORAGE_INTERNAL_PATH)) {
                    String[] pathStr = paths[i].split("/");
                    String pathNum = pathStr[pathStr.length - 1];
                    String startStr = T527V_DEFAULT_STORAGE_PATH + pathNum + "/";
                    paths[i] = startStr + paths[i].replace("/storage/", "");
                }
            }
        }
        new AlertDialog.Builder(getActivity(), android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(getString(R.string.settings_file_storage_path)).setSingleChoiceItems
                (paths, checkedItem, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(final DialogInterface dialog, final int which) {
                Logger.d(TAG, "-----storage path----" + paths[which]);

                if (DVRPreference.getInstance(getContext()).isPreAllocation() &&
                        (paths[which].contains(USB_PATH1) || paths[which].contains(USB_PATH2) || paths[which].contains(USB_PATH3) || paths[which].contains(CARD_PATH1))){
                    showNeedFormatUsbDisk(new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialog.dismiss();
                        }
                    }, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            setStoragePathText(paths[which]);
                            dialog.dismiss();
                            formatSdcard();
                        }
                    });
                    return;
                } else if (DVRPreference.getInstance(getContext()).isPreAllocation() &&
                            !(paths[which].contains(USB_PATH1) || paths[which].contains(USB_PATH2) || paths[which].contains(USB_PATH3) || paths[which].contains(CARD_PATH1))) {
                    mPreSwitch.setChecked(false);
                    DVRPreference.getInstance(getContext()).setPreAllocation(false);
                }
                setStoragePathText(paths[which]);
                dialog.dismiss();
            }
        }).create().show();
    }

    private void setTimeLapseIntermission() {
        String close = getContext().getResources().getString(R.string.time_lapse_close);
        int timeLapseIntermission = DVRPreference.getInstance(getContext()).getTimeLapseIntermission();
        final String[] items = new String[] { close, "1s", "5s", "10s"};
        int index = 0;
        for (int i = 0; i < items.length; i++) {
            if (items[i].startsWith(String.valueOf(timeLapseIntermission))) {
                index = i;
                break;
            }
        }
        new AlertDialog.Builder(getActivity(),android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(getString(R.string.time_lapse_intermission))
                    .setSingleChoiceItems(items, index, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(final DialogInterface dialog,final int which) {
                if (DVRPreference.getInstance(getContext()).isPreAllocation() &&
                        (DVRPreference.getInstance(getContext()).getRecordPath().contains(USB_PATH1) ||
                                DVRPreference.getInstance(getContext()).getRecordPath().contains(USB_PATH1) ||
                                DVRPreference.getInstance(getContext()).getRecordPath().contains(CARD_PATH1))){
                    showNeedFormatUsbDisk(new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.dismiss();
                        }
                    }, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            Logger.d(TAG, "-----setTimeLapseIntermission----" + which);
                            if(0 == which){
                                DVRPreference.getInstance(getContext()).setTimeLapseIntermission(0);
                            }else if(1 == which){
                                DVRPreference.getInstance(getContext()).setTimeLapseIntermission(1);
                            }else if(2 == which){
                                DVRPreference.getInstance(getContext()).setTimeLapseIntermission(5);
                            }else if(3 == which){
                                DVRPreference.getInstance(getContext()).setTimeLapseIntermission(10);
                            }
                            mTimeLapseTV.setText(items[which]);
                            dialog.dismiss();
                            formatSdcard();
                        }
                    });
                    return;
                }

                Logger.d(TAG, "-----setTimeLapseIntermission----" + which);
                if(0 == which){
                    DVRPreference.getInstance(getContext()).setTimeLapseIntermission(0);
                }else if(1 == which){
                    DVRPreference.getInstance(getContext()).setTimeLapseIntermission(1);
                }else if(2 == which){
                    DVRPreference.getInstance(getContext()).setTimeLapseIntermission(5);
                }else if(3 == which){
                    DVRPreference.getInstance(getContext()).setTimeLapseIntermission(10);
                }
                // TODO Auto-generated method stub
                mTimeLapseTV.setText(items[which]);
                dialog.dismiss();
            }
        }).create().show();
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, final boolean isChecked) {
        switch (buttonView.getId()) {
            case R.id.autoRun:
                Logger.d(TAG,"onClick autoRun");
                setAutoRun(isChecked);
                break;
            case R.id.background_record_S:
                Logger.d(TAG,"onClick background_record_S");
                DVRPreference.getInstance(getContext()).setBackstageRecord(isChecked);
                break;
            case R.id.mute_S:
                Logger.d(TAG,"onClick mute_S");
                DVRPreference.getInstance(getContext()).setRecordMute(isChecked);
                break;
            case R.id.waterMaker_S:
                Logger.d(TAG,"onClick waterMaker_S");
                DVRPreference.getInstance(getContext()).setWaterMark(isChecked);
                break;
            case R.id.pre_allocation_S:
                Logger.d(TAG,"onClick pre_allocation_S");
                if (isChecked){
                    boolean ret = false;
                    String path = DVRPreference.getInstance(getContext()).getRecordPath();
                    if (!(path.contains(USB_PATH1) || path.contains(USB_PATH2) || path.contains(USB_PATH3) || path.contains(CARD_PATH1))) {
                        mPreSwitch.setChecked(false);
                        Toast.makeText(getContext(),R.string.pre_allocation_not_support,Toast.LENGTH_SHORT).show();
                        return;
                    }

                    showNeedFormatUsbDisk(new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            mPreSwitch.setChecked(false);
                        }
                    }, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            formatSdcard();
                            DVRPreference.getInstance(getContext()).setPreAllocation(isChecked);
                        }
                    });
                    return;
                }
                DVRPreference.getInstance(getContext()).setPreAllocation(isChecked);
                break;
            case R.id.mirror_f:
                Logger.d(TAG,"onClick mirror_f");
                DVRPreference.getInstance(getContext()).setMirror(0,isChecked);
                break;
            case R.id.mirror_l:
                Logger.d(TAG,"onClick mirror_l");
                DVRPreference.getInstance(getContext()).setMirror(2,isChecked);
                break;
            case R.id.mirror_r:
                Logger.d(TAG,"onClick mirror_r");
                DVRPreference.getInstance(getContext()).setMirror(3,isChecked);
                break;
            case R.id.mirror_b:
                Logger.d(TAG,"onClick mirror_b");
                DVRPreference.getInstance(getContext()).setMirror(1,isChecked);
                break;
            case R.id.mirror_i:
                Logger.d(TAG,"onClick mirror_lf");
                DVRPreference.getInstance(getContext()).setMirror(4, isChecked);
                break;
            case R.id.mirror_u:
                Logger.d(TAG,"onClick mirror_lb");
                DVRPreference.getInstance(getContext()).setMirror(5, isChecked);
                break;
            case R.id.double_stream_S:
                Logger.d(TAG,"onClick double_stream_S");
                DVRPreference.getInstance(getContext()).setDoubleStream(isChecked);
                break;
            case R.id.sub_stream_S:
                Logger.d(TAG,"onClick sub_stream_S");
                DVRPreference.getInstance(getContext()).setSubStream(isChecked);
                break;
        }
    }

    private void setAutoRun(boolean isAutoRun) {
        DVRPreference.getInstance(getContext()).setAutoStart(isAutoRun);
    }


    private ProgressDialog mFormatProgressDialog;

    private Handler mFormatHandler = null;

    private void formatSdcard() {
        if (mFormatProgressDialog == null) {
            mFormatProgressDialog = new ProgressDialog(getContext());
            mFormatProgressDialog.setCanceledOnTouchOutside(false);
            mFormatProgressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            mFormatHandler = new Handler(new Handler.Callback() {
                @Override
                public boolean handleMessage(Message message) {
                    switch (message.what) {
                        case 0:
                            if (mFormatProgressDialog != null) {
                                mFormatProgressDialog.dismiss();
                            }
                            String[] paths = StorageUtils.getStoragePaths(getContext().getApplicationContext());
                            for (String path : paths) {
                                if (path.contains(USB_PATH1) || path.contains(USB_PATH2) || path.contains(USB_PATH3) || path.contains(CARD_PATH1)) {
                                    setStoragePathText(path);
                                }
                            }
                            break;
                        case -1:
                            if (mFormatProgressDialog != null) {
                                mFormatProgressDialog.dismiss();
                            }
                            Toast.makeText(getContext(), R.string.format_failed, Toast
                                    .LENGTH_LONG).show();
                            break;
                    }
                    return true;
                }
            });
        }
        mFormatProgressDialog.setTitle(getString(R.string.format_sdcard));
        mFormatProgressDialog.setMessage(getString(R.string.please_wait));
        mFormatProgressDialog.show();
        new Thread() {
            @Override
            public void run() {
                String[] paths = StorageUtils.getStoragePaths(getContext().getApplicationContext());
                for (String path : paths) {
                    if (path.contains(USB_PATH1) || path.contains(USB_PATH2) || path.contains(USB_PATH3) || path.contains(CARD_PATH1)) {
                        mFormatHandler.sendEmptyMessageDelayed(-1, 60000);
                        StorageUtils.diskFormat(getContext().getApplicationContext(), path);
                        mFormatHandler.removeMessages(-1);
                        mFormatHandler.sendEmptyMessage(0);
                    }
                }
                mFormatHandler.sendEmptyMessage(0);
            }
        }.start();

    }

    /**
     * 设置文件存储路径
     * @param path
     */
    private void setStoragePathText(String path) {
        mStoragePathTV.setText(changeStoragePathToMnt(path));
        DVRPreference.getInstance(getContext()).setRecordPath(changeMntPathToStorage(path));
    }

    /**
     * 用于存储逻辑可访问的路径，将/mnt/user/10/emulated/10转换成/storage/emulated/10
     * @param path
     * @return
     */
    private String changeMntPathToStorage(String path) {

        if (path.startsWith(T527V_DEFAULT_STORAGE_PATH)) {
            Logger.d(TAG, "changeMntPathToStorage before: path = " + path);
            String[] pathStr = path.split("/");
            if (pathStr.length > 3) {
                path = "/storage/" + pathStr[pathStr.length - 2] + "/" + pathStr[pathStr.length - 1];
            }
            Logger.d(TAG, "changeMntPathToStorage after: path = " + path);
        }

        return path;
    }

    /**
     * T527V获取内部路径时，将/storage/emulated/10转换成/mnt/user/10/emulated/10,用作UI显示
     */
    private String changeStoragePathToMnt(String path) {

        if (path.startsWith(STORAGE_INTERNAL_PATH)) {
            Logger.d(TAG, "changeInternalToMnt before: path = " + path);
            String[] pathStr = path.split("/");
            String pathNum = pathStr[pathStr.length - 1];
            String startStr = T527V_DEFAULT_STORAGE_PATH + pathNum + "/";
            path = startStr + path.replace("/storage/", "");
            Logger.d(TAG, "changeInternalToMnt after: path = " + path);
        }

        return path;
    }

}
