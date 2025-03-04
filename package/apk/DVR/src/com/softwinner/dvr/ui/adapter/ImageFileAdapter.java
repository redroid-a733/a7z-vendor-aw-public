package com.softwinner.dvr.ui.adapter;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.softwinner.dvr.R;
import com.softwinner.dvr.bean.ImageInfo;
import com.softwinner.dvr.dao.ImageFile;
import com.softwinner.dvr.ui.activity.ImageActivity;
import com.softwinner.dvr.util.Logger;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import com.nostra13.universalimageloader.core.ImageLoader;

public class ImageFileAdapter extends RecyclerView.Adapter<ImageFileAdapter.ImageFileViewHolder> {
    private static final String TAG = "ImageFileAdapter";
    private List<ImageFile> mImageFiles = new ArrayList<ImageFile>();
    private Context mContext;

    public ImageFileAdapter(Context context) {
        mContext = context;
    }

    public void updateData(List<ImageFile> imageFiles) {
        mImageFiles = imageFiles;
        notifyDataSetChanged();
    }

    @Override
    public ImageFileViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_image_file, null);

        return new ImageFileViewHolder(view);
    }


    @Override
    public void onBindViewHolder(ImageFileViewHolder holder, int position) {
        final ImageFile imageFile = mImageFiles.get(position);
        Logger.d(TAG, "start image load: " + imageFile.getPath());
        ImageLoader.getInstance().displayImage("file://" + imageFile.getPath(), holder.thumbIV);
        holder.nameTV.setText(imageFile.getName());
        holder.view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, ImageActivity.class);
                Bundle bundle = new Bundle();
                bundle.putString("path", imageFile.getPath());
                intent.putExtras(bundle);
                mContext.startActivity(intent);
            }
        });
    }


    @Override
    public int getItemCount() {
        if (mImageFiles == null) {
            return 0;
        }
        return mImageFiles.size();
    }

    static class ImageFileViewHolder extends RecyclerView.ViewHolder {
        View view;
        ImageView thumbIV;
        TextView nameTV;

        ImageFileViewHolder(View itemView) {
            super(itemView);
            view = itemView;
            thumbIV = (ImageView) itemView.findViewById(R.id.imageThumbIV);
            nameTV = (TextView) itemView.findViewById(R.id.imageNameTV);
        }


    }
}
