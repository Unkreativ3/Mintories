package com.example.photobook.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.photobook.model.Photo;

import java.util.List;

/**
 * Data Access Object (DAO) für Foto- und Video-Operationen in der Room-Datenbank.
 */
@Dao
public interface PhotoDao {

    /**
     * Fügt ein neues Foto/Video in die Datenbank ein.
     */
    @Insert
    void insert(Photo photo);

    /**
     * Aktualisiert ein bestehendes Foto/Video (z. B. Favoriten-Status, Notiz, Kapitelzuweisung, Position).
     */
    @Update
    void update(Photo photo);

    /**
     * Löscht ein Foto/Video aus der Datenbank.
     */
    @Delete
    void delete(Photo photo);

    /**
     * Liest alle Medien eines Fotobuchs, geordnet nach Position.
     */
    @Query("SELECT * FROM Photo WHERE photoBookId = :bookId ORDER BY position")
    List<Photo> getPhotos(long bookId);

    /**
     * Liest alle Medien eines Fotobuchs für die Widget-Anzeige.
     */
    @Query("SELECT * FROM Photo WHERE photoBookId = :bookId ORDER BY position")
    List<Photo> getPhotosForWidget(long bookId);

    /**
     * Zählt die Gesamtzahl aller Medien eines Fotobuchs.
     */
    @Query("SELECT COUNT(*) FROM Photo WHERE photoBookId = :bookId")
    int getPhotoCount(long bookId);

    /**
     * Liefert das erste Medium eines Fotobuchs (als Standard-Cover).
     */
    @Query("SELECT * FROM Photo WHERE photoBookId = :bookId ORDER BY position LIMIT 1")
    Photo getFirstPhoto(long bookId);

    /**
     * Löscht alle Medien eines Fotobuchs.
     */
    @Query("DELETE FROM Photo WHERE photoBookId = :bookId")
    void deleteByBookId(long bookId);

    /**
     * Liest alle favorisierten Medien ab.
     */
    @Query("SELECT * FROM Photo WHERE favorite = 1 ORDER BY position")
    List<Photo> getFavorites();

    /**
     * Zählt die Gesamtzahl aller favorisierten Medien.
     */
    @Query("SELECT COUNT(*) FROM Photo WHERE favorite = 1")
    int getFavoriteCount();

    /**
     * Liefert das erste favorisierte Medium (als Favoriten-Cover).
     */
    @Query("SELECT * FROM Photo WHERE favorite = 1 ORDER BY position LIMIT 1")
    Photo getFirstFavoritePhoto();

    /**
     * Liest ein einzelnes Medium anhand seiner ID.
     */
    @Query("SELECT * FROM Photo WHERE id = :photoId")
    Photo getPhoto(long photoId);
}