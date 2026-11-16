package com.example.photobook.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.photobook.R;

import java.util.List;

public class PhotoViewerAdapter
        extends RecyclerView.Adapter<
        PhotoViewerAdapter.ViewHolder> {

    private final Context context;

    private final List<String> uris;

    public PhotoViewerAdapter(
            Context context,
            List<String> uris
    ) {
        this.context = context;
        this.uris = uris;
    }

    @Override
    public ViewHolder onCreateViewHolder(
            ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(context)
                        .inflate(
                                R.layout.item_viewer_photo,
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

        Glide.with(context)
                .load(
                        uris.get(position)
                )
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return uris.size();
    }

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imageView;

        public ViewHolder(View itemView) {

            super(itemView);

            imageView =
                    itemView.findViewById(
                            R.id.imageView
                    );
        }
    }
}
