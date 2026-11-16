package com.example.photobook.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.photobook.R;
import com.example.photobook.model.Photo;
import com.example.photobook.model.PhotoBook;
import com.example.photobook.ui.BookActivity;
import com.example.photobook.data.AppDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookAdapter
        extends RecyclerView.Adapter<BookAdapter.ViewHolder> {

    public interface OnBookActionListener {

        void onRename(PhotoBook book);

        void onDelete(PhotoBook book);
    }
    private final Context context;
    private final List<PhotoBook> books;

    private final AppDatabase db;

    private final OnBookActionListener actionListener;

    public BookAdapter(
            Context context,
            List<PhotoBook> books,
            AppDatabase db,
            OnBookActionListener actionListener
    ) {
        this.context = context;
        this.books = books;
        this.db = db;
        this.actionListener = actionListener;
    }

    @Override
    public ViewHolder onCreateViewHolder(
            ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(context)
                        .inflate(
                                R.layout.item_book,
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

        holder.txtBookName.setText(book.name);

        Photo cover = null;

        if(book.id == -1) {

            long favoriteCoverId =
                    context.getSharedPreferences(
                                    "MintoriesSettings",
                                    Context.MODE_PRIVATE
                            )
                            .getLong(
                                    "favoriteCoverPhotoId",
                                    -1
                            );

            if(favoriteCoverId != -1) {

                cover =
                        db.photoDao()
                                .getPhoto(
                                        favoriteCoverId
                                );
            }

            if(cover == null) {

                cover =
                        db.photoDao()
                                .getFirstFavoritePhoto();
            }
        }
        else {

            if(book.coverPhotoId != null) {

                cover =
                        db.photoDao()
                                .getPhoto(
                                        book.coverPhotoId
                                );

                if(cover == null) {

                    holder.txtDate.setText(
                            "Cover NULL: " + book.coverPhotoId
                    );
                }
                else {

                    holder.txtDate.setText(
                            "Cover OK: " + cover.id
                    );
                }
            }

            if(cover == null) {

                cover =
                        db.photoDao()
                                .getFirstPhoto(book.id);
            }
        }

        if (cover != null) {

            holder.txtBookName.setText(
                    book.name
            );

            Glide.with(context)
                    .load(cover.uri)
                    .error(R.drawable.ic_launcher_foreground)
                    .centerCrop()
                    .into(holder.imgCover);
        }

        holder.itemView.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            context,
                            BookActivity.class
                    );

            intent.putExtra(
                    "bookId",
                    book.id
            );

            context.startActivity(intent);
        });

        int count;

        if(book.id == -1) {

            count =
                    db.photoDao()
                            .getFavoriteCount();

        }
        else {

            count =
                    db.photoDao()
                            .getPhotoCount(book.id);
        }

        holder.txtPhotoCount.setText(
                count + " Bilder"
        );

        SimpleDateFormat formatter =
                new SimpleDateFormat(
                        "dd.MM.yyyy HH:mm",
                        Locale.GERMANY
                );

        if(book.id == -1) {

            holder.txtDate.setText(
                    "Deine Lieblingsbilder"
            );

        }
        else {

            holder.txtDate.setText(
                    formatter.format(
                            new Date(book.createdAt)
                    )
            );
        }


        holder.itemView.setOnLongClickListener(v -> {

            PopupMenu menu =
                    new PopupMenu(context, v);

            menu.getMenu().add("Umbenennen");
            menu.getMenu().add("Löschen");

            menu.setOnMenuItemClickListener(item -> {

                if ("Umbenennen".equals(item.getTitle())) {

                    actionListener.onRename(book);
                } else if ("Löschen".equals(item.getTitle())) {

                    actionListener.onDelete(book);
                }

                return true;
            });

            menu.show();
            return true;
        });

    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtBookName;
        TextView txtPhotoCount;
        TextView txtDate;
        ImageView imgCover;

        public ViewHolder(View itemView) {
            super(itemView);

            txtBookName =
                    itemView.findViewById(
                            R.id.txtBookName
                    );

            txtPhotoCount =
                    itemView.findViewById(
                            R.id.txtPhotoCount
                    );

            txtDate =
                    itemView.findViewById(
                            R.id.txtDate
                    );

            imgCover =
                    itemView.findViewById(
                            R.id.imgCover
                    );
        }
    }
}