package com.softwinner.dvr.ui.fragment;


import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.softwinner.dvr.R;
import com.softwinner.dvr.common.DVRApplication;
import com.softwinner.dvr.common.DVRPreference;
import com.softwinner.dvr.ui.activity.RecordActivity;
import com.softwinner.dvr.util.Logger;

import java.io.IOException;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link OnePreviewFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class OnePreviewFragment extends Fragment {
    private static final String TAG = "OnePreviewFragment";

    public OnePreviewFragment() {
        Logger.d(TAG, "OnePreviewFragment");
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment OnePreviewFragment.
     */
    public static OnePreviewFragment newInstance() {
        OnePreviewFragment fragment = new OnePreviewFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle
            savedInstanceState) {
        Logger.d(TAG,"-------onCreateView");
        View view = inflater.inflate(R.layout.fragment_one_preview, container, false);
        initView(view);
        return view;
    }

    private void initView(View view) {
        SurfaceView surfaceView = (SurfaceView) view.findViewById(R.id.surfaceView);
        surfaceView.setVisibility(View.VISIBLE);
        surfaceView.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override
            public void surfaceCreated(SurfaceHolder holder) {
                Logger.i(TAG, "mSurfaceHolder-->surfaceCreated");
                try {
                    DVRApplication.getInstance().getDVR().frontCameraStartPreview(holder);
                } catch (IOException e) {
                    Log.e(TAG, "-----startPreview ERROR");
                    e.printStackTrace();
                    Toast.makeText(getContext().getApplicationContext(), R.string.preview_failed, Toast.LENGTH_SHORT)
                            .show();
                } catch (Exception e1) {
                    e1.printStackTrace();
                    Toast.makeText(getContext().getApplicationContext(), R.string.preview_failed2, Toast.LENGTH_SHORT)
                            .show();
                    DVRPreference.getInstance(getContext()).clear();
                    DVRApplication.getInstance().exit();
                }
            }

            @Override
            public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {

            }

            @Override
            public void surfaceDestroyed(SurfaceHolder holder) {
                Logger.d(TAG, "mSurfaceHolder-->surfaceDestroyed");
                Log.d(TAG, "mSurfaceHolder-->surfaceDestroyed",new Exception("======="));
                DVRApplication.getInstance().getDVR().stopPreview();
                holder.removeCallback(this);
            }
        });

    }

    @Override
    public void onDestroy() {
        Logger.d(TAG, "------onDestroy");
        super.onDestroy();
    }
}
