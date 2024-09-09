package com.softwinner.dvr.dvr;

/**
 * Created by aw on 20-10-24.
 */

public interface RecordListener {

    public void onInitFinished();

    public void onStartRecord();

    public void onRecordFailed(String reason);

    public void onStopRecord();

    public void onNextRecord();

    public void onFreshTime(String time);

    public void onUvcPlugOut();
}
