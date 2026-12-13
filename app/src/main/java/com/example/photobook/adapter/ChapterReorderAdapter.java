package com.example.photobook.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photobook.R;
import com.example.photobook.data.AppDatabase;
import com.example.photobook.model.Chapter;

import java.util.Collections;
import java.util.List;

/**
 * Adapter für das Umsortieren von Kapiteln per Drag & Drop im Dialog "Kapitel ordnen".
 */
public class ChapterReorderAdapter extends RecyclerView.Adapter<ChapterReorderAdapter.ViewHolder> {

    /**
     * Listener zum Auslösen der Drag-Geste beim Berühren des Drag-Griffs.
     */
    public interface OnStartDragListener {
        void onStartDrag(RecyclerView.ViewHolder viewHolder);
    }

    private final Context context;
    private final List<Chapter> chapters;
    private final AppDatabase db;
    private final OnStartDragListener dragListener;

    public ChapterReorderAdapter(Context context, List<Chapter> chapters, AppDatabase db, OnStartDragListener dragListener) {
        this.context = context;
        this.chapters = chapters;
        this.db = db;
        this.dragListener = dragListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chapter_reorder, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Chapter chapter = chapters.get(position);

        holder.txtTitle.setText(chapter.title);

        if (chapter.subtitle != null && !chapter.subtitle.trim().isEmpty()) {
            holder.txtSubtitle.setText(chapter.subtitle);
            holder.txtSubtitle.setVisibility(View.VISIBLE);
        } else {
            holder.txtSubtitle.setVisibility(View.GONE);
        }

        int photoCount = 0;
        if (db != null) {
            List<com.example.photobook.model.Photo> photos = db.photoDao().getPhotos(chapter.photoBookId);
            for (com.example.photobook.model.Photo p : photos) {
                if (p.chapterId != null && p.chapterId == chapter.id) {
                    photoCount++;
                }
            }
        }
        holder.txtPhotoCount.setText(photoCount + (photoCount == 1 ? " Bild" : " Bilder"));

        holder.imgDragHandle.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                if (dragListener != null) {
                    dragListener.onStartDrag(holder);
                }
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return chapters.size();
    }

    /**
     * Liefert die umsortierte Kapitel-Liste.
     */
    public List<Chapter> getChapters() {
        return chapters;
    }

    /**
     * Führt den Positionstausch zweier Kapitel in der Liste durch.
     */
    public void onItemMove(int fromPosition, int toPosition) {
        if (fromPosition < 0 || toPosition < 0 || fromPosition >= chapters.size() || toPosition >= chapters.size()) {
            return;
        }
        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                Collections.swap(chapters, i, i + 1);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                Collections.swap(chapters, i, i - 1);
            }
        }
        notifyItemMoved(fromPosition, toPosition);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgDragHandle;
        TextView txtTitle;
        TextView txtSubtitle;
        TextView txtPhotoCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgDragHandle = itemView.findViewById(R.id.imgDragHandle);
            txtTitle = itemView.findViewById(R.id.txtChapterTitle);
            txtSubtitle = itemView.findViewById(R.id.txtChapterSubtitle);
            txtPhotoCount = itemView.findViewById(R.id.txtPhotoCount);
        }
    }
}
