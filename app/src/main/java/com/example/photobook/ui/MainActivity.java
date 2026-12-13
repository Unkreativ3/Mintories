package com.example.photobook.ui;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photobook.R;
import com.example.photobook.adapter.BookAdapter;
import com.example.photobook.model.PhotoBook;
import com.example.photobook.viewmodel.MainViewModel;
import com.google.android.material.appbar.MaterialToolbar;

/**
 * Hauptbildschirm der Mintories-Anwendung (Launcher Activity).
 * Stellt die Fotobuch-Übersichtsliste bereit und ermöglicht Suchen, Sortieren sowie
 * das Erstellen, Umbenennen und Löschen von Fotobüchern im MVVM-Muster.
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView booksRecycler;
    private TextView txtEmptyBooks;
    private MainViewModel viewModel;
    private String currentSearchText = "";

    /**
     * Initialisiert die Activity, verknüpft UI-Elemente, richtet LiveData-Observer ein
     * und verbindet Such- sowie Sortierevents.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        booksRecycler = findViewById(R.id.booksRecycler);
        Button btnNewBook = findViewById(R.id.btnNewBook);
        Button btnSort = findViewById(R.id.btnSort);
        SearchView searchBooks = findViewById(R.id.searchBooks);
        txtEmptyBooks = findViewById(R.id.txtEmptyBooks);

        booksRecycler.setLayoutManager(new LinearLayoutManager(this));

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        viewModel.getBooksLiveData().observe(this, books -> {
            if (books == null || books.isEmpty()) {
                txtEmptyBooks.setText(currentSearchText.isEmpty() ? "Noch keine Fotobücher vorhanden" : "Keine Fotobücher gefunden");
                txtEmptyBooks.setVisibility(View.VISIBLE);
                booksRecycler.setVisibility(View.GONE);
            } else {
                txtEmptyBooks.setVisibility(View.GONE);
                booksRecycler.setVisibility(View.VISIBLE);
            }

            BookAdapter adapter = new BookAdapter(
                    this,
                    books,
                    viewModel.getRepository().getDatabase(),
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
            adapter.setSearchQuery(currentSearchText);
            booksRecycler.setAdapter(adapter);
        });

        btnSort.setOnClickListener(v -> showSortDialog());

        btnNewBook.setOnClickListener(v -> {
            EditText input = new EditText(this);
            TypedValue typedValue = new TypedValue();
            getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurface, typedValue, true);
            input.setTextColor(typedValue.data);

            new AlertDialog.Builder(this)
                    .setTitle("Neues Fotobuch")
                    .setView(input)
                    .setPositiveButton("Speichern", (d, which) -> {
                        String name = input.getText().toString().trim();
                        if (!name.isEmpty()) {
                            viewModel.createBook(name);
                        }
                    })
                    .show();
        });

        MaterialToolbar toolbar = findViewById(R.id.toolBar);
        toolbar.setTitle("Mintories");

        searchBooks.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentSearchText = newText;
                viewModel.filterBooks(newText);
                return true;
            }
        });
    }

    /**
     * Lädt die Fotobücher beim Wiederaufnehmen der Activity neu aus der Datenbank.
     */
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadBooks();
    }

    /**
     * Zeigt einen Bestätigungsdialog zum Löschen eines Fotobuchs an.
     */
    private void showDeleteDialog(PhotoBook book) {
        new AlertDialog.Builder(this)
                .setTitle("Fotobuch löschen")
                .setMessage("Soll das Fotobuch wirklich gelöscht werden?")
                .setPositiveButton("Ja", (d, which) -> viewModel.deleteBook(book))
                .setNegativeButton("Nein", null)
                .show();
    }

    /**
     * Zeigt einen Dialog zum Umbenennen eines bestehenden Fotobuchs an.
     */
    private void showRenameDialog(PhotoBook book) {
        EditText input = new EditText(this);
        input.setText(book.name);

        new AlertDialog.Builder(this)
                .setTitle("Umbenennen")
                .setView(input)
                .setPositiveButton("Speichern", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        viewModel.renameBook(book, newName);
                    }
                })
                .show();
    }

    /**
     * Zeigt einen Auswahldialog für die Sortierreihenfolge der Fotobücher an.
     */
    private void showSortDialog() {
        String[] options = {
                "Neueste zuerst",
                "Älteste zuerst",
                "Name A-Z",
                "Name Z-A"
        };

        new AlertDialog.Builder(this)
                .setTitle("Sortieren")
                .setItems(options, (dialog, which) -> viewModel.setSortMode(which))
                .show();
    }
}
