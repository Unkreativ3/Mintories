package com.example.photobook.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.photobook.R;
import com.example.photobook.model.Photo;

import java.util.List;

/**
 * ViewPager2-Adapter für die Vollbild-Anzeige und Wiedergabe von Fotos und Videos in PhotoViewerActivity.
 */
public class PhotoViewerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int TYPE_PHOTO = 0;
    public static final int TYPE_VIDEO = 1;

    private final Context context;
    private final List<Photo> photos;

    public PhotoViewerAdapter(Context context, List<Photo> photos) {
        this.context = context;
        this.photos = photos;
    }

    @Override
    public int getItemViewType(int position) {
        Photo photo = photos.get(position);
        return (photo != null && photo.isVideo) ? TYPE_VIDEO : TYPE_PHOTO;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_VIDEO) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_viewer_video, parent, false);
            return new VideoViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_viewer_photo, parent, false);
            return new PhotoViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Photo photo = photos.get(position);
        if (photo == null || photo.uri == null) return;

        if (holder instanceof PhotoViewHolder) {
            PhotoViewHolder photoHolder = (PhotoViewHolder) holder;
            Glide.with(context)
                    .load(photo.uri)
                    .into(photoHolder.imageView);
        } else if (holder instanceof VideoViewHolder) {
            VideoViewHolder videoHolder = (VideoViewHolder) holder;
            Uri videoUri = Uri.parse(photo.uri);
            videoHolder.videoView.setVideoURI(videoUri);

            videoHolder.btnPlayPause.setVisibility(View.VISIBLE);
            videoHolder.btnPlayPause.setImageResource(R.drawable.ic_play);

            View.OnClickListener playToggleListener = v -> {
                if (videoHolder.videoView.isPlaying()) {
                    videoHolder.videoView.pause();
                    videoHolder.btnPlayPause.setImageResource(R.drawable.ic_play);
                    videoHolder.btnPlayPause.setVisibility(View.VISIBLE);
                } else {
                    videoHolder.videoView.start();
                    videoHolder.btnPlayPause.setVisibility(View.GONE);
                }
            };

            videoHolder.btnPlayPause.setOnClickListener(playToggleListener);
            videoHolder.videoView.setOnClickListener(playToggleListener);

            videoHolder.videoView.setOnCompletionListener(mp -> {
                videoHolder.btnPlayPause.setImageResource(R.drawable.ic_play);
                videoHolder.btnPlayPause.setVisibility(View.VISIBLE);
            });
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewRecycled(holder);
        if (holder instanceof VideoViewHolder) {
            VideoViewHolder videoHolder = (VideoViewHolder) holder;
            if (videoHolder.videoView.isPlaying()) {
                videoHolder.videoView.stopPlayback();
            }
        }
    }

    @Override
    public int getItemCount() {
        return photos != null ? photos.size() : 0;
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public PhotoViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        VideoView videoView;
        ImageView btnPlayPause;

        public VideoViewHolder(View itemView) {
            super(itemView);
            videoView = itemView.findViewById(R.id.videoView);
            btnPlayPause = itemView.findViewById(R.id.btnPlayPause);
        }
    }
}
