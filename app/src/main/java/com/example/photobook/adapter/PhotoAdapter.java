package com.example.photobook.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Ignore;

import com.bumptech.glide.Glide;
import com.example.photobook.R;
import com.example.photobook.model.Photo;
import com.example.photobook.ui.PhotoViewerActivity;

import java.util.ArrayList;
import java.util.List;

public class PhotoAdapter
        extends RecyclerView.Adapter<PhotoAdapter.ViewHolder> {

    public interface OnPhotoLongClickListener {
        void onLongClick(Photo photo);
    }
    private final Context context;
    private final List<Photo> photos;
    private final OnPhotoLongClickListener listener;
    private boolean selectionMode = false;

    public interface OnSelectionChangedListener {

        void onSelectionChanged();
    }
    private final OnSelectionChangedListener selectionListener;
    public PhotoAdapter(
            Context context,
            List<Photo> photos,
            OnPhotoLongClickListener listener,
            OnSelectionChangedListener selectionListener
    ) {
        this.context = context;
        this.photos = photos;
        this.listener = listener;
        this.selectionListener =
                selectionListener;
    }

    @Override
    public ViewHolder onCreateViewHolder(
            ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(context)
                        .inflate(
                                R.layout.item_photo,
                                parent,
                                false
                        );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            ViewHolder holder,
            int position
    ) {

        Photo photo = photos.get(position);

        if(photo.uri == null) {

            return;
        }

        Glide.with(context)
                .load(photo.uri)
                .centerCrop()
                .into(holder.imageView);

        if(photo.selected) {

            holder.imgSelected.setVisibility(
                    View.VISIBLE
            );

        }
        else {

            holder.imgSelected.setVisibility(
                    View.GONE
            );
        }

        if(photo.favorite) {

            holder.imgFavorite.setVisibility(
                    View.VISIBLE
            );

        } else {

            holder.imgFavorite.setVisibility(
                    View.GONE
            );
        }

        holder.itemView.setOnClickListener(v -> {

            if(selectionMode) {

                photo.selected =
                        !photo.selected;

                notifyItemChanged(position);

                selectionListener.onSelectionChanged();

                return;
            }

            ArrayList<String> uris =
                    new ArrayList<>();

            for(Photo p : photos) {

                uris.add(p.uri);
            }

            Intent intent =
                    new Intent(
                            context,
                            PhotoViewerActivity.class
                    );

            intent.putExtra(
                    "position",
                    position
            );

            intent.putStringArrayListExtra(
                    "uris",
                    uris
            );

            context.startActivity(intent);
        });

        holder.itemView.setOnLongClickListener(v -> {

            selectionMode = true;

            photo.selected = !photo.selected;

            notifyItemChanged(position);

            selectionListener.onSelectionChanged();

            return true;
        });
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    public void clearSelection() {

        selectionMode = false;

        for(Photo photo : photos) {

            photo.selected = false;
        }

        notifyDataSetChanged();
    }

    public int getSelectedCount() {

        int count = 0;

        for(Photo photo : photos) {

            if(photo.selected) {
                count++;
            }
        }

        return count;
    }

    public List<Photo> getPhotos() {
        return photos;
    }

    public void onItemMove(int fromPosition, int toPosition) {
        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                java.util.Collections.swap(photos, i, i + 1);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                java.util.Collections.swap(photos, i, i - 1);
            }
        }
        notifyItemMoved(fromPosition, toPosition);
    }
    public List<Photo> getSelectedPhotos() {

        List<Photo> selectedPhotos =
                new ArrayList<>();

        for (Photo photo : photos) {

            if (photo.selected) {

                selectedPhotos.add(photo);
            }
        }

        return selectedPhotos;
    }

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imageView;
        ImageView imgSelected;

        ImageView imgFavorite;

        public ViewHolder(View itemView) {

            super(itemView);

            imageView =
                    itemView.findViewById(
                            R.id.imageView
                    );

            imgSelected =
                    itemView.findViewById(
                            R.id.imgSelected
                    );
            imgFavorite =
                    itemView.findViewById(
                            R.id.imgFavorite
                    );
        }
    }
}