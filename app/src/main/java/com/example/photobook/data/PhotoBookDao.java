package com.example.photobook.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.photobook.model.PhotoBook;

import java.util.List;

/**
 * Data Access Object (DAO) für Fotobuch-Operationen in der Room-Datenbank.
 */
@Dao
public interface PhotoBookDao {

    /**
     * Fügt ein neues Fotobuch ein und liefert dessen generierte ID zurück.
     */
    @Insert
    long insert(PhotoBook photoBook);

    /**
     * Aktualisiert ein bestehendes Fotobuch (z. B. Name oder Coverbild-ID).
     */
    @Update
    void update(PhotoBook photoBook);

    /**
     * Löscht ein Fotobuch aus der Datenbank.
     */
    @Delete
    void delete(PhotoBook photoBook);

    /**
     * Liest alle Fotobücher, geordnet nach Erstellungsdatum (neueste zuerst).
     */
    @Query("SELECT * FROM PhotoBook ORDER BY createdAt DESC")
    List<PhotoBook> getAllBooks();

    /**
     * Liest ein einzelnes Fotobuch anhand seiner ID.
     */
    @Query("SELECT * FROM PhotoBook WHERE id = :id")
    PhotoBook getBook(long id);
}
