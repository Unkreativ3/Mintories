package com.example.photobook.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.photobook.model.Chapter;
import com.example.photobook.model.Photo;
import com.example.photobook.model.PhotoBook;

@Database(
        entities = {
                Photo.class,
                PhotoBook.class,
                Chapter.class
        },
        version = 4,
        exportSchema = false
)
public abstract class AppDatabase
        extends RoomDatabase {

    public abstract PhotoBookDao photoBookDao();

    public abstract PhotoDao photoDao();

    public abstract ChapterDao chapterDao();
}