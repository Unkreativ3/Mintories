package com.example.photobook.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.photobook.model.Photo;

import java.util.List;

@Dao
public interface PhotoDao {

    @Insert
    void insert(Photo photo);

    @Delete
    void delete(Photo photo);

    @Query("SELECT * FROM Photo WHERE photoBookId = :bookId ORDER BY position")
    List<Photo> getPhotos(long bookId);

    @Query("SELECT * FROM Photo WHERE photoBookId = :bookId ORDER BY position")
    List<Photo> getPhotosForWidget(long bookId);

    @Query("SELECT COUNT(*) FROM Photo WHERE photoBookId = :bookId")
    int getPhotoCount(long bookId);

    @Query("SELECT * FROM Photo WHERE photoBookId = :bookId ORDER BY position LIMIT 1")
    Photo getFirstPhoto(long bookId);

    @Query("DELETE FROM Photo WHERE photoBookId = :bookId")
    void deleteByBookId(long bookId);

    @Update
    void update(Photo photo);

    @Query("SELECT * FROM Photo WHERE favorite = 1 ORDER BY position")
    List<Photo> getFavorites();

    @Query("SELECT COUNT(*) FROM Photo WHERE favorite = 1")
    int getFavoriteCount();

    @Query("SELECT * FROM Photo WHERE favorite = 1 ORDER BY position LIMIT 1")
    Photo getFirstFavoritePhoto();

    @Query("SELECT * FROM Photo WHERE id = :photoId")
    Photo getPhoto(long photoId);

}