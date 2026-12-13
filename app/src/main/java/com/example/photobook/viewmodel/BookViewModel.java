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

/**
 * ViewModel für die Fotobuch-Detailansicht (BookActivity).
 * Steuert die Anzeige von Kapiteln, Fotos, Einklappen/Ausklappen, Filtern sowie Kapitel-Reihenfolge.
 */
public class BookViewModel extends AndroidViewModel {

    /**
     * Verfügbare Filtermodi im Fotobuch.
     */
    public enum FilterMode {
        ALL,
        FAVORITES,
        UNASSIGNED
    }

    private final PhotoBookRepository repository;
    private final MutableLiveData<List<BookItem>> itemsLiveData = new MutableLiveData<>();
    private final Set<Long> collapsedChapterIds = new HashSet<>();
    private long bookId = -1;
    private String searchQuery = "";
    private FilterMode filterMode = FilterMode.ALL;

    public BookViewModel(@NonNull Application application) {
        super(application);
        repository = new PhotoBookRepository(application);
    }

    /**
     * Observable LiveData für die Kombination aus Kapitel-Headern und Fotos.
     */
    public LiveData<List<BookItem>> getItemsLiveData() {
        return itemsLiveData;
    }

    /**
     * Liefert den Zugriff auf das Repository.
     */
    public PhotoBookRepository getRepository() {
        return repository;
    }

    /**
     * Setzt den Filtermodus und lädt die Elemente neu.
     */
    public void setFilterMode(FilterMode filterMode) {
        this.filterMode = filterMode;
        loadItems();
    }

    /**
     * Initialisiert das ViewModel für ein bestimmtes Fotobuch und eine optionale Suchanfrage.
     */
    public void init(long bookId, String searchQuery) {
        this.bookId = bookId;
        this.searchQuery = searchQuery != null ? searchQuery.trim().toLowerCase() : "";
        loadItems();
    }

    /**
     * Lädt Kapitel und Fotos aus der Datenbank und baut die flache Liste für den RecyclerView-Adapter auf.
     */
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

            if (filterMode == FilterMode.FAVORITES) {
                List<Photo> favPhotos = new ArrayList<>();
                for (Photo p : allPhotos) {
                    if (p.favorite) favPhotos.add(p);
                }
                allPhotos = favPhotos;
            } else if (filterMode == FilterMode.UNASSIGNED) {
                List<Photo> unassignedPhotos = new ArrayList<>();
                for (Photo p : allPhotos) {
                    if (p.chapterId == null) unassignedPhotos.add(p);
                }
                allPhotos = unassignedPhotos;
                chapters = new ArrayList<>();
            }

            for (Chapter chapter : chapters) {
                int chapterPhotoCount = 0;
                for (Photo p : allPhotos) {
                    if (p.chapterId != null && p.chapterId == chapter.id) {
                        chapterPhotoCount++;
                    }
                }

                if (filterMode == FilterMode.FAVORITES && chapterPhotoCount == 0) {
                    continue;
                }

                if (!searchQuery.isEmpty()) {
                    boolean chapterMatch = (chapter.title != null && chapter.title.toLowerCase().contains(searchQuery)) ||
                            (chapter.subtitle != null && chapter.subtitle.toLowerCase().contains(searchQuery)) ||
                            (chapter.notes != null && chapter.notes.toLowerCase().contains(searchQuery));

                    if (!chapterMatch) {
                        for (Photo p : allPhotos) {
                            if (p.chapterId != null && p.chapterId == chapter.id && p.note != null && p.note.toLowerCase().contains(searchQuery)) {
                                chapterMatch = true;
                                break;
                            }
                        }
                    }

                    if (chapterMatch) {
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

    /**
     * Schaltet den Ein-/Ausklappzustand eines Kapitels um.
     */
    public void toggleChapterExpand(Chapter chapter) {
        if (collapsedChapterIds.contains(chapter.id)) {
            collapsedChapterIds.remove(chapter.id);
        } else {
            collapsedChapterIds.add(chapter.id);
        }
        loadItems();
    }

    /**
     * Aktualisiert die Reihenfolge aller Kapitel in der Datenbank.
     */
    public void reorderChapters(List<Chapter> reorderedChapters) {
        if (reorderedChapters == null) return;
        for (int i = 0; i < reorderedChapters.size(); i++) {
            Chapter c = reorderedChapters.get(i);
            c.position = i;
            repository.updateChapter(c);
        }
        loadItems();
    }

    /**
     * Erstellt ein neues Kapitel in diesem Fotobuch.
     */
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

    /**
     * Aktualisiert ein bestehendes Kapitel.
     */
    public void updateChapter(Chapter chapter) {
        repository.updateChapter(chapter);
        loadItems();
    }

    /**
     * Löscht ein Kapitel und trennt die Zuordnung aller darin enthaltenen Fotos.
     */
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