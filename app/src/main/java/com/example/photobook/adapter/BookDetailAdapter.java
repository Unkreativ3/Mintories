package com.example.photobook.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.photobook.R;
import com.example.photobook.data.AppDatabase;
import com.example.photobook.model.BookItem;
import com.example.photobook.model.Chapter;
import com.example.photobook.model.Photo;
import com.example.photobook.ui.PhotoViewerActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BookDetailAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnChapterActionListener {
        void onEdit(Chapter chapter);
        void onDelete(Chapter chapter);
        void onToggleExpand(Chapter chapter);
    }

    public interface OnSelectionChangedListener {
        void onSelectionChanged();
    }

    private final Context context;
    private final List<BookItem> items;
    private final AppDatabase db;
    private final OnChapterActionListener chapterActionListener;
    private final OnSelectionChangedListener selectionListener;

    private boolean selectionMode = false;

    public BookDetailAdapter(
            Context context,
            List<BookItem> items,
            AppDatabase db,
            OnChapterActionListener chapterActionListener,
            OnSelectionChangedListener selectionListener
    ) {
        this.context = context;
        this.items = items;
        this.db = db;
        this.chapterActionListener = chapterActionListener;
        this.selectionListener = selectionListener;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == BookItem.TYPE_CHAPTER_HEADER) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_chapter_header, parent, false);
            return new ChapterViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_photo, parent, false);
            return new PhotoViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        BookItem item = items.get(position);

        if (holder instanceof ChapterViewHolder) {
            ChapterViewHolder chapterHolder = (ChapterViewHolder) holder;
            Chapter chapter = item.chapter;

            chapterHolder.txtTitle.setText(chapter.title);

            if (chapter.subtitle != null && !chapter.subtitle.trim().isEmpty()) {
                chapterHolder.txtSubtitle.setText(chapter.subtitle);
                chapterHolder.txtSubtitle.setVisibility(View.VISIBLE);
            } else {
                chapterHolder.txtSubtitle.setVisibility(View.GONE);
            }

            if (chapter.notes != null && !chapter.notes.trim().isEmpty()) {
                chapterHolder.txtNotes.setText(chapter.notes);
                chapterHolder.txtNotes.setVisibility(View.VISIBLE);
            } else {
                chapterHolder.txtNotes.setVisibility(View.GONE);
            }

            if (chapter.coverPhotoId != null) {
                Photo cover = db.photoDao().getPhoto(chapter.coverPhotoId);
                if (cover != null && cover.uri != null) {
                    chapterHolder.imgCover.setVisibility(View.VISIBLE);
                    Glide.with(context)
                            .load(cover.uri)
                            .centerCrop()
                            .into(chapterHolder.imgCover);
                } else {
                    chapterHolder.imgCover.setVisibility(View.GONE);
                }
            } else {
                chapterHolder.imgCover.setVisibility(View.GONE);
            }

            if (chapterHolder.imgExpand != null) {
                chapterHolder.imgExpand.setImageResource(
                        chapter.isExpanded ? R.drawable.ic_chevron_up : R.drawable.ic_chevron_down
                );
            }

            chapterHolder.itemView.setOnClickListener(v -> {
                if (chapterActionListener != null) {
                    chapterActionListener.onToggleExpand(chapter);
                }
            });

            if (chapter.id == 0) {
                chapterHolder.btnEdit.setVisibility(View.GONE);
                chapterHolder.btnDelete.setVisibility(View.GONE);
            } else {
                chapterHolder.btnEdit.setVisibility(View.VISIBLE);
                chapterHolder.btnDelete.setVisibility(View.VISIBLE);
                chapterHolder.btnEdit.setOnClickListener(v -> chapterActionListener.onEdit(chapter));
                chapterHolder.btnDelete.setOnClickListener(v -> chapterActionListener.onDelete(chapter));
            }

        } else if (holder instanceof PhotoViewHolder) {
            PhotoViewHolder photoHolder = (PhotoViewHolder) holder;
            Photo photo = item.photo;

            if (photo.uri == null) return;

            Glide.with(context)
                    .load(photo.uri)
            .centerCrop()
                    .into(photoHolder.imageView);

            photoHolder.imgSelected.setVisibility(photo.selected ? View.VISIBLE : View.GONE);
            photoHolder.imgFavorite.setVisibility(photo.favorite ? View.VISIBLE : View.GONE);

            photoHolder.itemView.setOnClickListener(v -> {
                if (selectionMode) {
                    photo.selected = !photo.selected;
                    notifyItemChanged(position);
                    selectionListener.onSelectionChanged();
                    return;
                }

                ArrayList<String> uris = new ArrayList<>();
                int photoIndex = 0;
                int startPos = 0;

                for (BookItem bi : items) {
                    if (bi.type == BookItem.TYPE_PHOTO) {
                        uris.add(bi.photo.uri);
                        if (bi.photo.id == photo.id) {
                            startPos = photoIndex;
                        }
                        photoIndex++;
                    }
                }

                Intent intent = new Intent(context, PhotoViewerActivity.class);
                intent.putExtra("position", startPos);
                intent.putStringArrayListExtra("uris", uris);
                context.startActivity(intent);
            });

            photoHolder.itemView.setOnLongClickListener(v -> {
                selectionMode = true;
                photo.selected = !photo.selected;
                notifyItemChanged(position);
                selectionListener.onSelectionChanged();
                return true;
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public List<BookItem> getItems() {
        return items;
    }

    public void clearSelection() {
        selectionMode = false;
        for (BookItem item : items) {
            if (item.photo != null) {
                item.photo.selected = false;
            }
        }
        notifyDataSetChanged();
    }

    public int getSelectedCount() {
        int count = 0;
        for (BookItem item : items) {
            if (item.type == BookItem.TYPE_PHOTO && item.photo.selected) {
                count++;
            }
        }
        return count;
    }

    public List<Photo> getSelectedPhotos() {
        List<Photo> selected = new ArrayList<>();
        for (BookItem item : items) {
            if (item.type == BookItem.TYPE_PHOTO && item.photo.selected) {
                selected.add(item.photo);
            }
        }
        return selected;
    }

    public void onItemMove(int fromPosition, int toPosition) {
        if (fromPosition < 0 || toPosition < 0 || fromPosition >= items.size() || toPosition >= items.size()) {
            return;
        }
        if (items.get(fromPosition).type != BookItem.TYPE_PHOTO || items.get(toPosition).type != BookItem.TYPE_PHOTO) {
            return;
        }

        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                Collections.swap(items, i, i + 1);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                Collections.swap(items, i, i - 1);
            }
        }
        notifyItemMoved(fromPosition, toPosition);
    }

    static class ChapterViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCover;
        TextView txtTitle;
        TextView txtSubtitle;
        TextView txtNotes;
        ImageView imgExpand;
        ImageView btnEdit;
        ImageView btnDelete;

        public ChapterViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCover = itemView.findViewById(R.id.imgChapterCover);
            txtTitle = itemView.findViewById(R.id.txtChapterTitle);
            txtSubtitle = itemView.findViewById(R.id.txtChapterSubtitle);
            txtNotes = itemView.findViewById(R.id.txtChapterNotes);
            imgExpand = itemView.findViewById(R.id.imgExpand);
            btnEdit = itemView.findViewById(R.id.btnEditChapter);
            btnDelete = itemView.findViewById(R.id.btnDeleteChapter);
        }
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ImageView imgSelected;
        ImageView imgFavorite;

        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            imgSelected = itemView.findViewById(R.id.imgSelected);
            imgFavorite = itemView.findViewById(R.id.imgFavorite);
        }
    }
}
