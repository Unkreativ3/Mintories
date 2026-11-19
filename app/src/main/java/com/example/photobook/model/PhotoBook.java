package com.example.photobook.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room-Entität für ein Fotobuch.
 */
@Entity
public class PhotoBook {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public Long coverPhotoId;

    public String name;

    public long createdAt;
}
