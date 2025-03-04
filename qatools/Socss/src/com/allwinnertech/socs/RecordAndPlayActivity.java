package com.allwinnertech.socs;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;

public class RecordAndPlayActivity extends Activity {
    private static final String TAG = "RecordAndPlayActivity";
    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;
    private String audioFilePath;
    private CountDownTimer mCountDownTimer = null;
    private boolean isPass = false;
    private TextView statusTextView;
    private long overTime = 11;
    private Handler recordingHandler;
    private Runnable recordingRunnable;

    @SuppressLint("NewApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record);
        statusTextView = findViewById(R.id.statusTextView);
        recordingHandler = new Handler(Looper.getMainLooper());
        startRecording();
        mCountDownTimer = getOverTime(overTime, overTime);
        mCountDownTimer.start();
    }

    private void startRecording() {
        audioFilePath = getExternalFilesDir(null).getAbsolutePath() + "/audio_record.3gp";
        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        mediaRecorder.setOutputFile(audioFilePath);
        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            Log.i(TAG, "startRecording: 开始录音 10s");
            statusTextView.setText("正在录音(5s)...");

            recordingRunnable = new Runnable() {
                @Override
                public void run() {
                    RecordAndPlayActivity.this.stopRecording();
                }
            };
            recordingHandler.postDelayed(recordingRunnable, 5 * 1000);

        } catch (IOException e) {
            fail("录音失败");
            e.printStackTrace();
        }
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;
            statusTextView.setText("录音完成!");
            startPlaying();
        }
    }

    private void startPlaying() {
        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(audioFilePath);
            mediaPlayer.prepare();
            mediaPlayer.start();
            statusTextView.setText("正在播放录音(5s)...");
            statusTextView.setTextColor(Color.RED);

            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    if (mediaPlayer != null) {
                        mediaPlayer.release();
                        mediaPlayer = null;
                    }
                    pass();
                }
            });
        } catch (IOException e) {
            fail("播放失败");
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (recordingHandler != null && recordingRunnable != null) {
            recordingHandler.removeCallbacks(recordingRunnable);
        }

        if (mediaRecorder != null) {
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;
        }

        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (mCountDownTimer != null) {
            mCountDownTimer.cancel();
        }
    }

    private CountDownTimer getOverTime(long secondInFuture, long countDownInterval) {
        return new CountDownTimer(secondInFuture * 1000, countDownInterval * 1000) {

            public void onTick(long arg0) {
            }

            public void onFinish() {
                fail("测试超时");
            }
        };
    }

    private CountDownTimer getShowTime(long secondInFuture, long countDownInterval) {
        return new CountDownTimer(secondInFuture * 1000, countDownInterval * 1000) {

            public void onTick(long arg0) {
            }

            public void onFinish() {
                finishTest();
            }
        };
    }

    void fail(String msg) {
        statusTextView.setText(msg);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("测试失败");
        builder.setMessage(msg);
        builder.setPositiveButton("确定", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        builder.create().show();
    }

    private void finishTest() {
        Intent returnIntend = new Intent();
        setResult(RESULT_OK, returnIntend);
        finish();
    }

    private void pass() {
        statusTextView.setText("录音播放完成！");
        if (isPass) {
            return;
        }
        isPass = true;
        mCountDownTimer.cancel();
        mCountDownTimer = getShowTime(1, 1);
        mCountDownTimer.start();
    }
}

