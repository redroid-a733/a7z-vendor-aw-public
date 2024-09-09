package com.softwinner.dvr.ui.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.softwinner.dvr.R;
import com.softwinner.dvr.dao.VideoFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class VideoFileAdapter extends RecyclerView.Adapter<VideoFileAdapter.VideoFileViewHolder> {
    private List<VideoFile> mVideoInfos = new ArrayList<VideoFile>();
    private Context mContext;
    private RequestOptions mRequestOptions;

    public VideoFileAdapter(Context context) {
        mContext = context;
        mRequestOptions = new RequestOptions();
        mRequestOptions.placeholder(R.mipmap.ic_launcher).centerInside();
    }

    public void updateData(List<VideoFile> videoInfos) {
        mVideoInfos = videoInfos;
        if (videoInfos == null || videoInfos.size() == 0){
            notifyDataSetChanged();
            return;
        }
        List<VideoFile> list = new ArrayList<>();
        for (VideoFile videoFile:videoInfos){
            File file = new File(videoFile.getPath());
            if (file.canWrite() && file.canRead()){
                list.add(videoFile);
            }
        }
        mVideoInfos.clear();
        mVideoInfos.addAll(list);
        notifyDataSetChanged();
    }

    @Override
    public VideoFileViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_video_file, parent, false);
        return new VideoFileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(VideoFileViewHolder holder, int position) {
        final VideoFile file = mVideoInfos.get(position);
        holder.nameTV.setText(file.getName());
        final File videoFile = new File(file.getPath());
        Glide.with(mContext).load(Uri.fromFile(videoFile)).apply(mRequestOptions)
                .into(holder.thumbIV);
        holder.view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (videoFile.canRead() && videoFile.canWrite()){
                    String path = file.getPath();
                    // path = path.replace("/mnt/media_rw","/storage");
                    Uri uri = Uri.parse(path);
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setDataAndType(uri, "video/ts");
                    mContext.startActivity(intent);
                }
            }
        });
    }


    @Override
    public int getItemCount() {
        if (mVideoInfos == null) {
            return 0;
        }
        return mVideoInfos.size();
    }

    static class VideoFileViewHolder extends RecyclerView.ViewHolder {
        View view;
        ImageView thumbIV;
        TextView nameTV;

        VideoFileViewHolder(View itemView) {
            super(itemView);
            view = itemView;
            thumbIV = (ImageView) itemView.findViewById(R.id.videoThumbIV);
            nameTV = (TextView) itemView.findViewById(R.id.videoNameTV);
        }

    }
}
