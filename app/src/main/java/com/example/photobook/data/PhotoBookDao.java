package com.example.photobook.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.photobook.model.PhotoBook;

import java.util.List;

@Dao
public interface PhotoBookDao {

    @Insert
    long insert(PhotoBook photoBook);

    @Delete
    void delete(PhotoBook photoBook);

    @Update
    void update(PhotoBook photoBook);

    @Query(
            "SELECT * FROM PhotoBook " +
                    "ORDER BY createdAt DESC"
    )
    List<PhotoBook> getAllBooks();

    @Query("SELECT * FROM PhotoBook WHERE id = :id")
    PhotoBook getBook(long id);
}