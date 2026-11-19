package com.example.photobook.data;

import android.content.Context;

import androidx.room.Room;

import com.example.photobook.model.Chapter;
import com.example.photobook.model.Photo;
import com.example.photobook.model.PhotoBook;

import java.util.List;

/**
 * Repository-Klasse im MVVM-Pattern.
 * Bündelt alle Datenzugriffe auf die Room-Datenbank für Fotobücher, Kapitel und Fotos.
 */
public class PhotoBookRepository {

    private static volatile AppDatabase instance;
    private final AppDatabase db;

    public PhotoBookRepository(Context context) {
        this.db = getDatabaseInstance(context);
    }

    private static AppDatabase getDatabaseInstance(Context context) {
        if (instance == null) {
            synchronized (PhotoBookRepository.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "photobook-db"
                            )
                            .fallbackToDestructiveMigration()
                            .allowMainThreadQueries()
                            .build();
                }
            }
        }
        return instance;
    }

    /**
     * Lädt alle Fotobücher aus der Datenbank.
     */
    public List<PhotoBook> getAllBooks() {
        return db.photoBookDao().getAllBooks();
    }

    /**
     * Lädt ein einzelnes Fotobuch anhand der ID.
     */
    public PhotoBook getBook(long id) {
        return db.photoBookDao().getBook(id);
    }

    /**
     * Fügt ein neues Fotobuch ein.
     */
    public long insertBook(PhotoBook book) {
        return db.photoBookDao().insert(book);
    }

    /**
     * Aktualisiert ein vorhandenes Fotobuch.
     */
    public void updateBook(PhotoBook book) {
        db.photoBookDao().update(book);
    }

    /**
     * Löscht ein Fotobuch samt zugehörigen Fotos und Kapiteln.
     */
    public void deleteBook(PhotoBook book) {
        db.photoDao().deleteByBookId(book.id);
        db.chapterDao().deleteByBookId(book.id);
        db.photoBookDao().delete(book);
    }

    /**
     * Lädt alle Kapitel eines Fotobuchs, sortiert nach Position.
     */
    public List<Chapter> getChapters(long bookId) {
        return db.chapterDao().getChapters(bookId);
    }

    /**
     * Lädt ein einzelnes Kapitel.
     */
    public Chapter getChapter(long chapterId) {
        return db.chapterDao().getChapter(chapterId);
    }

    /**
     * Fügt ein neues Kapitel ein.
     */
    public long insertChapter(Chapter chapter) {
        return db.chapterDao().insert(chapter);
    }

    /**
     * Aktualisiert ein Kapitel (Titel, Notizen, Position etc.).
     */
    public void updateChapter(Chapter chapter) {
        db.chapterDao().update(chapter);
    }

    /**
     * Löscht ein Kapitel.
     */
    public void deleteChapter(Chapter chapter) {
        db.chapterDao().delete(chapter);
    }

    /**
     * Lädt alle Fotos eines Fotobuchs, sortiert nach Position.
     */
    public List<Photo> getPhotos(long bookId) {
        return db.photoDao().getPhotos(bookId);
    }

    /**
     * Lädt alle als Favoriten markierten Fotos.
     */
    public List<Photo> getFavorites() {
        return db.photoDao().getFavorites();
    }

    /**
     * Fügt ein neues Foto ein.
     */
    public void insertPhoto(Photo photo) {
        db.photoDao().insert(photo);
    }

    /**
     * Aktualisiert ein Foto (Favoritenstatus, Notiz, Kapitelzuweisung, Position).
     */
    public void updatePhoto(Photo photo) {
        db.photoDao().update(photo);
    }

    /**
     * Löscht ein Foto aus der Datenbank.
     */
    public void deletePhoto(Photo photo) {
        db.photoDao().delete(photo);
    }

    /**
     * Liefert die zugrunde liegende AppDatabase-Instanz.
     */
    public AppDatabase getDatabase() {
        return db;
    }
}
