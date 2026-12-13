package com.example.photobook.adapter;

import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.photobook.R;
import com.example.photobook.model.Photo;

import java.util.List;
import java.util.Locale;

/**
 * ViewPager2-Adapter für die Vollbild-Anzeige und Galerie-Wiedergabe von Fotos und Videos in PhotoViewerActivity.
 * Unterstützt zoombare Bilder sowie Videowiedergabe mit Seekbar-Zeitleiste, Mute-Funktion und Steuerungselementen.
 */
public class PhotoViewerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /** ViewType für Standard-Fotos. */
    public static final int TYPE_PHOTO = 0;

    /** ViewType für Videoinhalte. */
    public static final int TYPE_VIDEO = 1;

    /** Anwendungskontext. */
    private final Context context;

    /** Liste aller darzustellenden Medien. */
    private final List<Photo> photos;

    /**
     * Erstellt eine neue Instanz des PhotoViewerAdapters.
     *
     * @param context Anwendungskontext.
     * @param photos Liste aller anzuzeigenden Medien.
     */
    public PhotoViewerAdapter(Context context, List<Photo> photos) {
        this.context = context;
        this.photos = photos;
    }

    /**
     * Ermittelt den ViewType für ein Anzeigeelement (Foto vs. Video).
     *
     * @param position Position in der Medienliste.
     * @return {@link #TYPE_VIDEO} bei Videos, sonst {@link #TYPE_PHOTO}.
     */
    @Override
    public int getItemViewType(int position) {
        Photo photo = photos.get(position);
        return (photo != null && photo.isVideo) ? TYPE_VIDEO : TYPE_PHOTO;
    }

    /**
     * Erstellt den passenden ViewHolder für ein Foto oder Video.
     *
     * @param parent Das Eltern-ViewGroup.
     * @param viewType Der ViewType des Eintrags.
     * @return {@link PhotoViewHolder} oder {@link VideoViewHolder}.
     */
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

    /**
     * Bindet ein Foto oder Video an das jeweilige ViewHolder-Layout.
     * Konfiguriert bei Videos die SeekBar, Mute-Toggle, Zeitanzeigen und Handler für den Wiedergabefortschritt.
     *
     * @param holder Der ViewHolder.
     * @param position Die Position in der Medienliste.
     */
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

            videoHolder.btnPlayPause.setImageResource(R.drawable.ic_play);
            videoHolder.layoutVideoControls.setVisibility(View.VISIBLE);

            if (videoHolder.updateProgressRunnable != null) {
                videoHolder.handler.removeCallbacks(videoHolder.updateProgressRunnable);
            }

            videoHolder.updateProgressRunnable = new Runnable() {
                @Override
                public void run() {
                    if (videoHolder.videoView != null && videoHolder.videoView.isPlaying()) {
                        int pos = videoHolder.videoView.getCurrentPosition();
                        videoHolder.seekBarVideo.setProgress(pos);
                        videoHolder.txtCurrentTime.setText(formatDuration(pos));
                        videoHolder.handler.postDelayed(this, 250);
                    }
                }
            };

            videoHolder.videoView.setOnPreparedListener(mp -> {
                videoHolder.mediaPlayer = mp;
                int duration = videoHolder.videoView.getDuration();
                videoHolder.seekBarVideo.setMax(duration);
                videoHolder.txtTotalTime.setText(formatDuration(duration));
                videoHolder.txtCurrentTime.setText("0:00");
                videoHolder.seekBarVideo.setProgress(0);
            });

            videoHolder.seekBarVideo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        videoHolder.videoView.seekTo(progress);
                        videoHolder.txtCurrentTime.setText(formatDuration(progress));
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });

            View.OnClickListener playToggleListener = v -> {
                if (videoHolder.videoView.isPlaying()) {
                    videoHolder.videoView.pause();
                    videoHolder.btnPlayPause.setImageResource(R.drawable.ic_play);
                    videoHolder.handler.removeCallbacks(videoHolder.updateProgressRunnable);
                } else {
                    videoHolder.videoView.start();
                    videoHolder.btnPlayPause.setImageResource(R.drawable.ic_pause);
                    videoHolder.handler.post(videoHolder.updateProgressRunnable);
                }
            };

            videoHolder.btnPlayPause.setOnClickListener(playToggleListener);

            videoHolder.videoView.setOnClickListener(v -> {
                if (videoHolder.layoutVideoControls.getVisibility() == View.VISIBLE) {
                    videoHolder.layoutVideoControls.setVisibility(View.GONE);
                } else {
                    videoHolder.layoutVideoControls.setVisibility(View.VISIBLE);
                }
            });

            videoHolder.btnMute.setOnClickListener(v -> {
                videoHolder.isMuted = !videoHolder.isMuted;
                if (videoHolder.mediaPlayer != null) {
                    float vol = videoHolder.isMuted ? 0f : 1f;
                    videoHolder.mediaPlayer.setVolume(vol, vol);
                }
                videoHolder.btnMute.setImageResource(videoHolder.isMuted ? R.drawable.ic_volume_off : R.drawable.ic_volume_up);
            });

            videoHolder.videoView.setOnCompletionListener(mp -> {
                videoHolder.btnPlayPause.setImageResource(R.drawable.ic_play);
                videoHolder.layoutVideoControls.setVisibility(View.VISIBLE);
                videoHolder.handler.removeCallbacks(videoHolder.updateProgressRunnable);
                videoHolder.seekBarVideo.setProgress(videoHolder.videoView.getDuration());
            });
        }
    }

    /**
     * Stoppt die Videowiedergabe und entfernt alle Handler-Runnables, wenn ein ViewHolder recycelt wird.
     *
     * @param holder Der zu recycelnde ViewHolder.
     */
    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewRecycled(holder);
        if (holder instanceof VideoViewHolder) {
            VideoViewHolder videoHolder = (VideoViewHolder) holder;
            if (videoHolder.handler != null && videoHolder.updateProgressRunnable != null) {
                videoHolder.handler.removeCallbacks(videoHolder.updateProgressRunnable);
            }
            if (videoHolder.videoView.isPlaying()) {
                videoHolder.videoView.stopPlayback();
            }
        }
    }

    /**
     * Formatiert Millisekunden in das Zeitformat MM:SS.
     *
     * @param ms Dauer in Millisekunden.
     * @return Formatisierter Laufzeit-String.
     */
    private static String formatDuration(long ms) {
        if (ms <= 0) return "0:00";
        long totalSecs = ms / 1000;
        long mins = totalSecs / 60;
        long secs = totalSecs % 60;
        return String.format(Locale.GERMANY, "%d:%02d", mins, secs);
    }

    /**
     * Liefert die Gesamtzahl aller Medien.
     *
     * @return Anzahl der Elemente.
     */
    @Override
    public int getItemCount() {
        return photos != null ? photos.size() : 0;
    }

    /**
     * ViewHolder für die Fotoanzeige.
     */
    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public PhotoViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }

    /**
     * ViewHolder für die Videoanzeige inklusive Bedienelementen und Galerie-Zeitleiste.
     */
    static class VideoViewHolder extends RecyclerView.ViewHolder {
        VideoView videoView;
        View layoutVideoControls;
        ImageView btnPlayPause;
        SeekBar seekBarVideo;
        TextView txtCurrentTime;
        TextView txtTotalTime;
        ImageView btnMute;
        Handler handler = new Handler(Looper.getMainLooper());
        Runnable updateProgressRunnable;
        MediaPlayer mediaPlayer;
        boolean isMuted = false;

        public VideoViewHolder(View itemView) {
            super(itemView);
            videoView = itemView.findViewById(R.id.videoView);
            layoutVideoControls = itemView.findViewById(R.id.layoutVideoControls);
            btnPlayPause = itemView.findViewById(R.id.btnPlayPause);
            seekBarVideo = itemView.findViewById(R.id.seekBarVideo);
            txtCurrentTime = itemView.findViewById(R.id.txtCurrentTime);
            txtTotalTime = itemView.findViewById(R.id.txtTotalTime);
            btnMute = itemView.findViewById(R.id.btnMute);
        }
    }
}
