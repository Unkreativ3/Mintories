package com.example.photobook.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Room-Entität für ein Foto oder Video.
 * Gehört zu einem Fotobuch und optional zu einem Kapitel.
 */
@Entity
public class Photo {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long photoBookId;

    public Long chapterId;

    public String uri;

    public boolean favorite;

    public int position;

    public String note;

    public boolean isVideo;

    public long durationMs;

    @Ignore
    public boolean selected = false;
}
