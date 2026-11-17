package com.example.photobook.data;

import android.content.Context;

import androidx.room.Room;

import com.example.photobook.model.Chapter;
import com.example.photobook.model.Photo;
import com.example.photobook.model.PhotoBook;

import java.util.List;

public class PhotoBookRepository {

    private final AppDatabase db;

    public PhotoBookRepository(Context context) {
        db = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "photobook-db"
                )
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build();
    }

    public List<PhotoBook> getAllBooks() {
        return db.photoBookDao().getAllBooks();
    }

    public PhotoBook getBook(long id) {
        return db.photoBookDao().getBook(id);
    }

    public long insertBook(PhotoBook book) {
        return db.photoBookDao().insert(book);
    }

    public void updateBook(PhotoBook book) {
        db.photoBookDao().update(book);
    }

    public void deleteBook(PhotoBook book) {
        db.photoDao().deleteByBookId(book.id);
        db.chapterDao().deleteByBookId(book.id);
        db.photoBookDao().delete(book);
    }

    public List<Chapter> getChapters(long bookId) {
        return db.chapterDao().getChapters(bookId);
    }

    public Chapter getChapter(long chapterId) {
        return db.chapterDao().getChapter(chapterId);
    }

    public long insertChapter(Chapter chapter) {
        return db.chapterDao().insert(chapter);
    }

    public void updateChapter(Chapter chapter) {
        db.chapterDao().update(chapter);
    }

    public void deleteChapter(Chapter chapter) {
        db.chapterDao().delete(chapter);
    }

    public List<Photo> getPhotos(long bookId) {
        return db.photoDao().getPhotos(bookId);
    }

    public List<Photo> getFavorites() {
        return db.photoDao().getFavorites();
    }

    public void insertPhoto(Photo photo) {
        db.photoDao().insert(photo);
    }

    public void updatePhoto(Photo photo) {
        db.photoDao().update(photo);
    }

    public void deletePhoto(Photo photo) {
        db.photoDao().delete(photo);
    }

    public AppDatabase getDatabase() {
        return db;
    }
}
