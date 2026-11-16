package com.example.photobook.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.photobook.model.Chapter;

import java.util.List;

@Dao
public interface ChapterDao {

    @Insert
    long insert(Chapter chapter);

    @Update
    void update(Chapter chapter);

    @Delete
    void delete(Chapter chapter);

    @Query("SELECT * FROM Chapter WHERE photoBookId = :bookId ORDER BY position, createdAt")
    List<Chapter> getChapters(long bookId);

    @Query("SELECT * FROM Chapter WHERE id = :chapterId")
    Chapter getChapter(long chapterId);

    @Query("DELETE FROM Chapter WHERE photoBookId = :bookId")
    void deleteByBookId(long bookId);
}
