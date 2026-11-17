package com.example.photobook.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.photobook.data.PhotoBookRepository;
import com.example.photobook.model.BookItem;
import com.example.photobook.model.Chapter;
import com.example.photobook.model.Photo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BookViewModel extends AndroidViewModel {

    private final PhotoBookRepository repository;
    private final MutableLiveData<List<BookItem>> itemsLiveData = new MutableLiveData<>();
    private final Set<Long> collapsedChapterIds = new HashSet<>();
    private long bookId = -1;
    private String searchQuery = "";

    public BookViewModel(@NonNull Application application) {
        super(application);
        repository = new PhotoBookRepository(application);
    }

    public LiveData<List<BookItem>> getItemsLiveData() {
        return itemsLiveData;
    }

    public PhotoBookRepository getRepository() {
        return repository;
    }

    public void init(long bookId, String searchQuery) {
        this.bookId = bookId;
        this.searchQuery = searchQuery != null ? searchQuery.trim().toLowerCase() : "";
        loadItems();
    }

    public void loadItems() {
        List<BookItem> items = new ArrayList<>();

        if (bookId == -1) {
            List<Photo> favorites = repository.getFavorites();
            for (Photo p : favorites) {
                items.add(new BookItem(p));
            }
        } else {
            List<Chapter> chapters = repository.getChapters(bookId);
            List<Photo> allPhotos = repository.getPhotos(bookId);

            for (Chapter chapter : chapters) {
                if (!searchQuery.isEmpty()) {
                    if ((chapter.title != null && chapter.title.toLowerCase().contains(searchQuery)) ||
                        (chapter.subtitle != null && chapter.subtitle.toLowerCase().contains(searchQuery)) ||
                        (chapter.notes != null && chapter.notes.toLowerCase().contains(searchQuery))) {
                        collapsedChapterIds.remove(chapter.id);
                    }
                }

                chapter.isExpanded = !collapsedChapterIds.contains(chapter.id);
                items.add(new BookItem(chapter));

                if (chapter.isExpanded) {
                    for (Photo p : allPhotos) {
                        if (p.chapterId != null && p.chapterId == chapter.id) {
                            items.add(new BookItem(p));
                        }
                    }
                }
            }

            boolean headerAdded = false;
            Chapter defaultChapter = new Chapter();
            defaultChapter.id = 0;
            defaultChapter.title = "Weitere Bilder";
            defaultChapter.isExpanded = !collapsedChapterIds.contains(0L);

            for (Photo p : allPhotos) {
                if (p.chapterId == null) {
                    if (!chapters.isEmpty() && !headerAdded) {
                        items.add(new BookItem(defaultChapter));
                        headerAdded = true;
                    }
                    if (chapters.isEmpty() || defaultChapter.isExpanded) {
                        items.add(new BookItem(p));
                    }
                }
            }
        }

        itemsLiveData.setValue(items);
    }

    public void toggleChapterExpand(Chapter chapter) {
        if (collapsedChapterIds.contains(chapter.id)) {
            collapsedChapterIds.remove(chapter.id);
        } else {
            collapsedChapterIds.add(chapter.id);
        }
        loadItems();
    }

    public void createChapter(String title, String subtitle, String notes) {
        Chapter chapter = new Chapter();
        chapter.photoBookId = bookId;
        chapter.title = title;
        chapter.subtitle = subtitle;
        chapter.notes = notes;
        chapter.createdAt = System.currentTimeMillis();

        List<Chapter> existing = repository.getChapters(bookId);
        chapter.position = existing.size();

        repository.insertChapter(chapter);
        loadItems();
    }

    public void updateChapter(Chapter chapter) {
        repository.updateChapter(chapter);
        loadItems();
    }

    public void deleteChapter(Chapter chapter) {
        if (chapter.id == 0) return;
        List<Photo> photos = repository.getPhotos(bookId);
        for (Photo p : photos) {
            if (p.chapterId != null && p.chapterId == chapter.id) {
                p.chapterId = null;
                repository.updatePhoto(p);
            }
        }
        repository.deleteChapter(chapter);
        loadItems();
    }
}
