package com.example.photobook.widget;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.photobook.model.PhotoBook;

import java.util.List;

public class WidgetBookAdapter
        extends RecyclerView.Adapter<
        WidgetBookAdapter.ViewHolder> {

    public interface OnBookSelectedListener {

        void onSelected(
                PhotoBook book
        );
    }

    private final List<PhotoBook> books;

    private final OnBookSelectedListener listener;

    public WidgetBookAdapter(
            List<PhotoBook> books,
            OnBookSelectedListener listener
    ) {
        this.books = books;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(
            ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(
                        parent.getContext()
                ).inflate(
                        android.R.layout.simple_list_item_1,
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

        PhotoBook book =
                books.get(position);

        holder.textView.setText(
                book.name
        );

        holder.itemView.setOnClickListener(
                v -> listener.onSelected(book)
        );
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView textView;

        public ViewHolder(View itemView) {

            super(itemView);

            textView =
                    itemView.findViewById(
                            android.R.id.text1
                    );
        }
    }
}