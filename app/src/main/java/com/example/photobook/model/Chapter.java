package com.example.photobook.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Room-Entität für ein Kapitel innerhalb eines Fotobuchs.
 */
@Entity
public class Chapter {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long photoBookId;

    public String title;

    public String subtitle;

    public String notes;

    public Long coverPhotoId;

    public int position;

    public long createdAt;

    @Ignore
    public boolean isExpanded = true;
}
