package com.example.photobook.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.photobook.data.PhotoBookRepository;
import com.example.photobook.model.Chapter;
import com.example.photobook.model.PhotoBook;

import java.util.ArrayList;
import java.util.List;

public class MainViewModel extends AndroidViewModel {

    private final PhotoBookRepository repository;
    private final MutableLiveData<List<PhotoBook>> booksLiveData = new MutableLiveData<>();
    private final List<PhotoBook> allBooks = new ArrayList<>();
    private int currentSortMode = 0;
    private String currentSearchText = "";

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = new PhotoBookRepository(application);
        loadBooks();
    }

    public LiveData<List<PhotoBook>> getBooksLiveData() {
        return booksLiveData;
    }

    public PhotoBookRepository getRepository() {
        return repository;
    }

    public void loadBooks() {
        allBooks.clear();
        List<PhotoBook> dbBooks = repository.getAllBooks();

        PhotoBook favoritesBook = new PhotoBook();
        favoritesBook.id = -1;
        favoritesBook.name = "Favoriten";
        favoritesBook.createdAt = System.currentTimeMillis();

        sortBooks(dbBooks);
        allBooks.addAll(dbBooks);
        allBooks.add(0, favoritesBook);

        filterBooks(currentSearchText);
    }

    public void filterBooks(String searchText) {
        currentSearchText = searchText != null ? searchText : "";
        if (currentSearchText.trim().isEmpty()) {
            booksLiveData.setValue(new ArrayList<>(allBooks));
            return;
        }

        String query = currentSearchText.toLowerCase().trim();
        List<PhotoBook> filtered = new ArrayList<>();

        for (PhotoBook book : allBooks) {
            boolean match = false;
            if (book.name != null && book.name.toLowerCase().contains(query)) {
                match = true;
            }

            if (!match && book.id != -1) {
                List<Chapter> chapters = repository.getChapters(book.id);
                for (Chapter c : chapters) {
                    if ((c.title != null && c.title.toLowerCase().contains(query)) ||
                        (c.subtitle != null && c.subtitle.toLowerCase().contains(query)) ||
                        (c.notes != null && c.notes.toLowerCase().contains(query))) {
                        match = true;
                        break;
                    }
                }
            }

            if (match) {
                filtered.add(book);
            }
        }
        booksLiveData.setValue(filtered);
    }

    public void createBook(String name) {
        PhotoBook book = new PhotoBook();
        book.name = name;
        book.createdAt = System.currentTimeMillis();
        repository.insertBook(book);
        loadBooks();
    }

    public void renameBook(PhotoBook book, String newName) {
        book.name = newName;
        repository.updateBook(book);
        loadBooks();
    }

    public void deleteBook(PhotoBook book) {
        repository.deleteBook(book);
        loadBooks();
    }

    public void setSortMode(int sortMode) {
        this.currentSortMode = sortMode;
        loadBooks();
    }

    private void sortBooks(List<PhotoBook> books) {
        switch (currentSortMode) {
            case 0:
                books.sort((a, b) -> Long.compare(b.createdAt, a.createdAt));
                break;
            case 1:
                books.sort((a, b) -> Long.compare(a.createdAt, b.createdAt));
                break;
            case 2:
                books.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
                break;
            case 3:
                books.sort((a, b) -> b.name.compareToIgnoreCase(a.name));
                break;
        }
    }
}
