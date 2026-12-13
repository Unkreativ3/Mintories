package com.example.photobook.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.photobook.model.Chapter;

import java.util.List;

/**
 * Data Access Object (DAO) für Kapitel-Operationen in der Room-Datenbank.
 */
@Dao
public interface ChapterDao {

    /**
     * Fügt ein neues Kapitel ein und liefert dessen generierte ID zurück.
     */
    @Insert
    long insert(Chapter chapter);

    /**
     * Aktualisiert bestehende Kapiteldaten (Titel, Untertitel, Notizen, Position).
     */
    @Update
    void update(Chapter chapter);

    /**
     * Löscht ein Kapitel aus der Datenbank.
     */
    @Delete
    void delete(Chapter chapter);

    /**
     * Liest alle Kapitel eines bestimmten Fotobuchs, geordnet nach ihrer benutzerdefinierten Position.
     */
    @Query("SELECT * FROM Chapter WHERE photoBookId = :bookId ORDER BY position, createdAt")
    List<Chapter> getChapters(long bookId);

    /**
     * Liest ein einzelnes Kapitel anhand seiner ID.
     */
    @Query("SELECT * FROM Chapter WHERE id = :chapterId")
    Chapter getChapter(long chapterId);

    /**
     * Löscht alle Kapitel, die zu einem bestimmten Fotobuch gehören.
     */
    @Query("DELETE FROM Chapter WHERE photoBookId = :bookId")
    void deleteByBookId(long bookId);
}
