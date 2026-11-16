package com.example.photobook.model;

public class BookItem {
    public static final int TYPE_CHAPTER_HEADER = 0;
    public static final int TYPE_PHOTO = 1;

    public int type;
    public Chapter chapter;
    public Photo photo;

    public BookItem(Chapter chapter) {
        this.type = TYPE_CHAPTER_HEADER;
        this.chapter = chapter;
    }

    public BookItem(Photo photo) {
        this.type = TYPE_PHOTO;
        this.photo = photo;
    }
}
