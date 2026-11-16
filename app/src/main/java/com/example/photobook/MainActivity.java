package com.example.photobook;

import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.photobook.adapter.BookAdapter;
import com.example.photobook.data.AppDatabase;
import com.example.photobook.model.PhotoBook;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView booksRecycler;
    private Button btnNewBook;
    private AppDatabase db;
    private TextView txtEmptyBooks;
    private SearchView searchBooks;
    private Button btnSort;
    private List<PhotoBook> allBooks;
    private int currentSortMode = 0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        booksRecycler =
                findViewById(R.id.booksRecycler);

        btnNewBook =
                findViewById(R.id.btnNewBook);

        booksRecycler.setLayoutManager(
                new LinearLayoutManager(this)
        );

        btnSort =
                findViewById(
                        R.id.btnSort
                );

        btnSort.setOnClickListener(
                v -> showSortDialog()
        );

        searchBooks =
                findViewById(
                        R.id.searchBooks
                );

        db = Room.databaseBuilder(
                        getApplicationContext(),
                        AppDatabase.class,
                        "photobook-db"
                )
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build();

        txtEmptyBooks =
                findViewById(
                        R.id.txtEmptyBooks
                );

        loadBooks();

        btnNewBook.setOnClickListener(v -> {

            EditText input = new EditText(this);

            TypedValue typedValue =
                    new TypedValue();

            getTheme().resolveAttribute(
                    com.google.android.material.R.attr.colorOnSurface,
                    typedValue,
                    true
            );

            input.setTextColor(
                    typedValue.data
            );

            input.setHintTextColor(
                    getColor(R.color.background)
            );

            AlertDialog dialog =
                    new AlertDialog.Builder(this)
                            .setTitle("Neues Fotobuch")
                            .setView(input)
                            .setPositiveButton(
                                    "Speichern",
                                    (d, which) -> {

                                        PhotoBook photoBook =
                                                new PhotoBook();

                                        photoBook.name =
                                                input.getText()
                                                        .toString();

                                        photoBook.createdAt =
                                                System.currentTimeMillis();

                                        db.photoBookDao()
                                                .insert(photoBook);

                                        loadBooks();
                                    }
                            )
                            .create();

            dialog.show();

            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setTextColor(
                    getColor(R.color.primary)
            );
        });

        MaterialToolbar toolbar =
                findViewById(
                        R.id.toolBar
                );

        toolbar.setTitle(
                "Mintories"
        );

        searchBooks.setOnQueryTextListener(
                new SearchView.OnQueryTextListener() {

                    @Override
                    public boolean onQueryTextSubmit(
                            String query
                    ) {
                        return false;
                    }

                    @Override
                    public boolean onQueryTextChange(
                            String newText
                    ) {

                        filterBooks(newText);

                        return true;
                    }
                }
        );

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }
    private void showDeleteDialog(
            PhotoBook book
    ) {

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Fotobuch löschen")
                        .setMessage(
                                "Soll das Fotobuch wirklich gelöscht werden?"
                        )
                        .setPositiveButton(
                                "Ja",
                                (d, which) -> {

                                    db.photoDao()
                                            .deleteByBookId(book.id);

                                    db.photoBookDao()
                                            .delete(book);

                                    loadBooks();
                                }
                        )
                        .setNegativeButton(
                                "Nein",
                                null
                        )
                        .create();

        dialog.show();

        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setTextColor(
                getColor(R.color.primary)
        );

        dialog.getButton(
                AlertDialog.BUTTON_NEGATIVE
        ).setTextColor(
                getColor(R.color.primary)
        );    }

    private void showRenameDialog(
            PhotoBook book
    ) {

        EditText input =
                new EditText(this);

        input.setText(book.name);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Umbenennen")
                        .setView(input)
                        .setPositiveButton(
                                "Speichern",
                                (d, which) -> {

                                    book.name =
                                            input.getText()
                                                    .toString();

                                    db.photoBookDao()
                                            .update(book);

                                    loadBooks();
                                }
                        )
                        .create();

        dialog.show();

        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setTextColor(
                getColor(R.color.primary)
        );
    }

    private void loadBooks() {

        allBooks =
                db.photoBookDao()
                        .getAllBooks();


        PhotoBook favoritesBook =
                new PhotoBook();

        favoritesBook.id = -1;

        favoritesBook.name = "Favoriten";

        favoritesBook.createdAt =
                System.currentTimeMillis();


        List<PhotoBook> books = allBooks;

        sortBooks(books);

        allBooks.add(
                0,
                favoritesBook
        );

        if(books.isEmpty()) {

            txtEmptyBooks.setVisibility(
                    View.VISIBLE
            );

            booksRecycler.setVisibility(
                    View.GONE
            );

        }
        else {

            txtEmptyBooks.setVisibility(
                    View.GONE
            );

            booksRecycler.setVisibility(
                    View.VISIBLE
            );
        }

        BookAdapter adapter =
                new BookAdapter(
                        this,
                        books,
                        db,
                        new BookAdapter.OnBookActionListener() {

                            @Override
                            public void onRename(PhotoBook book) {
                                showRenameDialog(book);
                            }

                            @Override
                            public void onDelete(PhotoBook book) {
                                showDeleteDialog(book);
                            }
                        }
                );

        booksRecycler.setAdapter(adapter);
    }

    private void filterBooks(
            String searchText
    ) {

        if (searchText == null || searchText.trim().isEmpty()) {
            loadBooks();
            return;
        }

        String query = searchText.toLowerCase().trim();
        List<PhotoBook> filteredBooks = new ArrayList<>();

        for (PhotoBook book : allBooks) {
            boolean match = false;

            if (book.name != null && book.name.toLowerCase().contains(query)) {
                match = true;
            }

            if (!match && book.id != -1) {
                List<com.example.photobook.model.Chapter> chapters = db.chapterDao().getChapters(book.id);
                for (com.example.photobook.model.Chapter chapter : chapters) {
                    if ((chapter.title != null && chapter.title.toLowerCase().contains(query)) ||
                        (chapter.subtitle != null && chapter.subtitle.toLowerCase().contains(query)) ||
                        (chapter.notes != null && chapter.notes.toLowerCase().contains(query))) {
                        match = true;
                        break;
                    }
                }
            }

            if (match) {
                filteredBooks.add(book);
            }
        }

        if(filteredBooks.isEmpty()) {

            txtEmptyBooks.setText(
                    "🔍 Keine Fotobücher gefunden"
            );

            txtEmptyBooks.setVisibility(
                    View.VISIBLE
            );

        } else {

            txtEmptyBooks.setText(
                    "📚 Noch keine Fotobücher vorhanden"
            );

            txtEmptyBooks.setVisibility(
                    View.GONE
            );
        }

        BookAdapter adapter =
                new BookAdapter(
                        this,
                        filteredBooks,
                        db,
                        new BookAdapter.OnBookActionListener() {

                            @Override
                            public void onRename(
                                    PhotoBook book
                            ) {
                                showRenameDialog(book);
                            }

                            @Override
                            public void onDelete(
                                    PhotoBook book
                            ) {
                                showDeleteDialog(book);
                            }
                        }
                );

        booksRecycler.setAdapter(adapter);
    }

    private void showSortDialog() {

        String[] options = {

                "Neueste zuerst",
                "Älteste zuerst",
                "Name A-Z",
                "Name Z-A"
        };

        new AlertDialog.Builder(this)
                .setTitle("Sortieren")
                .setItems(
                        options,
                        (dialog, which) -> {

                            currentSortMode =
                                    which;

                            loadBooks();
                        }
                )
                .show();
    }

    private void sortBooks(
            List<PhotoBook> books
    ) {

        switch(currentSortMode) {

            case 0:

                books.sort(
                        (a,b) -> Long.compare(
                                b.createdAt,
                                a.createdAt
                        )
                );
                break;

            case 1:

                books.sort(
                        (a,b) -> Long.compare(
                                a.createdAt,
                                b.createdAt
                        )
                );
                break;

            case 2:

                books.sort(
                        (a,b) -> a.name.compareToIgnoreCase(
                                b.name
                        )
                );
                break;

            case 3:

                books.sort(
                        (a,b) -> b.name.compareToIgnoreCase(
                                a.name
                        )
                );
                break;
        }
    }
}