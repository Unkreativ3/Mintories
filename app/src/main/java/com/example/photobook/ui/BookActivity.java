package com.example.photobook.ui;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photobook.R;
import com.example.photobook.adapter.BookDetailAdapter;
import com.example.photobook.adapter.ChapterReorderAdapter;
import com.example.photobook.model.BookItem;
import com.example.photobook.model.Chapter;
import com.example.photobook.model.Photo;
import com.example.photobook.model.PhotoBook;
import com.example.photobook.viewmodel.BookViewModel;
import com.example.photobook.widget.PhotoBookWidgetProvider;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * Detailansicht eines spezifischen Fotobuchs (BookActivity).
 * Stellt Kapitel und Medien (Fotos & Videos) in einem 3-Spalten-Grid dar,
 * steuert Filter-Chips, Drag & Drop, Erstellung/Löschung von Kapiteln sowie das Zuweisen von Coverbildern.
 */
public class BookActivity extends AppCompatActivity {

    private long bookId;
    private RecyclerView photosRecycler;
    private Button btnAddChapter;
    private Button btnReorderChapters;
    private View layoutAddButtons;
    private Button btnDeleteSelected;
    private BookDetailAdapter adapter;
    private TextView txtEmptyPhotos;
    private Button btnFavoriteSelected;
    private Button btnUnfavoriteSelected;
    private Button btnSetCover;
    private Button btnAssignChapter;

    private BookViewModel viewModel;

    private final ActivityResultLauncher<PickVisualMediaRequest> picker =
            registerForActivityResult(
                    new ActivityResultContracts.PickMultipleVisualMedia(),
                    uris -> {
                        List<Photo> existingPhotos = viewModel.getRepository().getPhotos(bookId);
                        int nextPosition = existingPhotos.size();

                        for (Uri uri : uris) {
                            Photo photo = new Photo();
                            photo.photoBookId = bookId;

                            try {
                                getContentResolver().takePersistableUriPermission(
                                        uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception ignored) {}

                            photo.uri = uri.toString();
                            photo.position = nextPosition++;

                            String mimeType = getContentResolver().getType(uri);
                            boolean isVideo = (mimeType != null && mimeType.startsWith("video/"));
                            long durationMs = 0;
                            if (isVideo) {
                                try (MediaMetadataRetriever retriever = new MediaMetadataRetriever()) {
                                    retriever.setDataSource(this, uri);
                                    String durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                                    if (durStr != null) {
                                        durationMs = Long.parseLong(durStr);
                                    }
                                } catch (Exception ignored) {}
                            }
                            photo.isVideo = isVideo;
                            photo.durationMs = durationMs;

                            viewModel.getRepository().insertPhoto(photo);
                        }
                        viewModel.loadItems();
                        updateWidgets();
                    });

    /**
     * Initialisiert die Activity, richtet Toolbar, Filter-Chips, LayoutManager,
     * Drag-and-Drop per ItemTouchHelper sowie LiveData-Observer ein.
     *
     * @param savedInstanceState Gespeicherter Zustand der Activity.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book);

        MaterialToolbar toolbar = findViewById(R.id.toolBar);
        setSupportActionBar(toolbar);
        toolbar.setTitle("Mintories");
        toolbar.setNavigationIconTint(getColor(R.color.background));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        bookId = getIntent().getLongExtra("bookId", -1);
        String searchQuery = getIntent().getStringExtra("searchQuery");

        TextView txtTitle = findViewById(R.id.txtTitle);
        txtEmptyPhotos = findViewById(R.id.txtEmptyPhotos);
        photosRecycler = findViewById(R.id.photosRecycler);
        Button btnAddPhotos = findViewById(R.id.btnAddPhotos);
        btnAddChapter = findViewById(R.id.btnAddChapter);
        btnReorderChapters = findViewById(R.id.btnReorderChapters);
        layoutAddButtons = findViewById(R.id.layoutAddButtons);
        btnFavoriteSelected = findViewById(R.id.btnFavoriteSelected);
        btnUnfavoriteSelected = findViewById(R.id.btnUnfavoriteSelected);
        btnDeleteSelected = findViewById(R.id.btnDeleteSelected);
        btnSetCover = findViewById(R.id.btnSetCover);
        btnAssignChapter = findViewById(R.id.btnAssignChapter);

        ChipGroup chipGroupFilter = findViewById(R.id.chipGroupFilter);

        if (bookId == -1) {
            btnAddChapter.setVisibility(View.GONE);
            btnReorderChapters.setVisibility(View.GONE);
            btnAssignChapter.setVisibility(View.GONE);
            if (chipGroupFilter != null) {
                chipGroupFilter.setVisibility(View.GONE);
            }
        }

        viewModel = new ViewModelProvider(this).get(BookViewModel.class);
        viewModel.init(bookId, searchQuery);

        if (chipGroupFilter != null) {
            chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (checkedIds.contains(R.id.chipFilterFavorites)) {
                    viewModel.setFilterMode(BookViewModel.FilterMode.FAVORITES);
                } else if (checkedIds.contains(R.id.chipFilterUnassigned)) {
                    viewModel.setFilterMode(BookViewModel.FilterMode.UNASSIGNED);
                } else {
                    viewModel.setFilterMode(BookViewModel.FilterMode.ALL);
                }
            });
        }

        long targetChapterId = getIntent().getLongExtra("targetChapterId", -1);

        viewModel.getItemsLiveData().observe(this, items -> {
            if (items == null || items.isEmpty()) {
                txtEmptyPhotos.setVisibility(View.VISIBLE);
                photosRecycler.setVisibility(View.GONE);
            } else {
                txtEmptyPhotos.setVisibility(View.GONE);
                photosRecycler.setVisibility(View.VISIBLE);
            }

            adapter = new BookDetailAdapter(
                    this,
                    items,
                    viewModel.getRepository().getDatabase(),
                    new BookDetailAdapter.OnChapterActionListener() {
                        @Override
                        public void onEdit(Chapter chapter) {
                            showEditChapterDialog(chapter);
                        }

                        @Override
                        public void onDelete(Chapter chapter) {
                            showDeleteChapterDialog(chapter);
                        }

                        @Override
                        public void onToggleExpand(Chapter chapter) {
                            viewModel.toggleChapterExpand(chapter);
                        }
                    },
                    this::updateActionButtons
            );

            photosRecycler.setAdapter(adapter);
            updateActionButtons();

            if (targetChapterId != -1 && items != null) {
                for (int i = 0; i < items.size(); i++) {
                    BookItem item = items.get(i);
                    if (item.type == BookItem.TYPE_CHAPTER_HEADER && item.chapter != null && item.chapter.id == targetChapterId) {
                        final int scrollPos = i;
                        photosRecycler.post(() -> photosRecycler.scrollToPosition(scrollPos));
                        break;
                    }
                }
            }
        });

        btnAddPhotos.setText("Medien +");
        btnAddPhotos.setOnClickListener(v -> picker.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageAndVideo.INSTANCE)
                        .build()
        ));

        btnAddChapter.setOnClickListener(v -> showAddChapterDialog());
        btnReorderChapters.setOnClickListener(v -> showReorderChaptersDialog());

        btnFavoriteSelected.setOnClickListener(v -> {
            List<Photo> selected = adapter.getSelectedPhotos();
            for (Photo photo : selected) {
                photo.favorite = true;
                viewModel.getRepository().updatePhoto(photo);
            }
            adapter.clearSelection();
            viewModel.loadItems();
            updateWidgets();
        });

        btnUnfavoriteSelected.setOnClickListener(v -> {
            List<Photo> selected = adapter.getSelectedPhotos();
            for (Photo photo : selected) {
                photo.favorite = false;
                viewModel.getRepository().updatePhoto(photo);
            }
            adapter.clearSelection();
            viewModel.loadItems();
            updateWidgets();
        });

        btnDeleteSelected.setOnClickListener(v -> {
            List<Photo> selected = adapter.getSelectedPhotos();
            if (selected.isEmpty()) return;

            new AlertDialog.Builder(this)
                    .setTitle("Medien löschen")
                    .setMessage(selected.size() + " Elemente wirklich löschen?")
                    .setPositiveButton("Ja", (d, which) -> {
                        for (Photo p : selected) {
                            viewModel.getRepository().deletePhoto(p);
                        }
                        adapter.clearSelection();
                        viewModel.loadItems();
                        updateWidgets();
                    })
                    .setNegativeButton("Nein", null)
                    .show();
        });

        btnSetCover.setOnClickListener(v -> showSetCoverDialog());
        btnAssignChapter.setOnClickListener(v -> showAssignChapterDialog());

        GridLayoutManager layoutManager = new GridLayoutManager(this, 3);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                if (adapter != null && adapter.getItemViewType(position) == BookItem.TYPE_CHAPTER_HEADER) {
                    return 3;
                }
                return 1;
            }
        });
        photosRecycler.setLayoutManager(layoutManager);

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(
                new ItemTouchHelper.SimpleCallback(
                        ItemTouchHelper.UP | ItemTouchHelper.DOWN | ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT,
                        0
                ) {
                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                        int fromPos = viewHolder.getBindingAdapterPosition();
                        int toPos = target.getBindingAdapterPosition();
                        if (adapter != null) {
                            adapter.onItemMove(fromPos, toPos);
                        }
                        return true;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {}

                    @Override
                    public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                        super.clearView(recyclerView, viewHolder);
                        savePhotoPositions();
                    }
                }
        );
        itemTouchHelper.attachToRecyclerView(photosRecycler);

        if (bookId == -1) {
            txtTitle.setText("Favoriten");
        } else {
            PhotoBook book = viewModel.getRepository().getBook(bookId);
            if (book != null) {
                txtTitle.setText(book.name);
            }
        }

        updateWidgets();
    }

    /**
     * Öffnet den Kapitel-Sortierdialog zum Umsortieren per Drag & Drop.
     */
    private void showReorderChaptersDialog() {
        List<Chapter> chapters = viewModel.getRepository().getChapters(bookId);
        if (chapters.size() < 2) {
            Toast.makeText(this, "Mindestens 2 Kapitel benötigt, um sie zu sortieren", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_reorder_chapters, null);
        RecyclerView recyclerView = dialogView.findViewById(R.id.recyclerChapterReorder);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Chapter> chaptersCopy = new ArrayList<>(chapters);

        ItemTouchHelper[] touchHelperHolder = new ItemTouchHelper[1];

        ChapterReorderAdapter reorderAdapter = new ChapterReorderAdapter(
                this,
                chaptersCopy,
                viewModel.getRepository().getDatabase(),
                viewHolder -> {
                    if (touchHelperHolder[0] != null) {
                        touchHelperHolder[0].startDrag(viewHolder);
                    }
                }
        );

        recyclerView.setAdapter(reorderAdapter);

        ItemTouchHelper touchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0
        ) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                int fromPos = viewHolder.getBindingAdapterPosition();
                int toPos = target.getBindingAdapterPosition();
                reorderAdapter.onItemMove(fromPos, toPos);
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {}
        });

        touchHelperHolder[0] = touchHelper;
        touchHelper.attachToRecyclerView(recyclerView);

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Speichern", (dialog, which) -> {
                    viewModel.reorderChapters(reorderAdapter.getChapters());
                    Toast.makeText(this, "Kapitel-Reihenfolge gespeichert", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    /**
     * Zeigt einen Dialog zum Erstellen eines neuen Kapitels an.
     */
    private void showAddChapterDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_chapter, null);
        EditText editTitle = dialogView.findViewById(R.id.editChapterTitle);
        EditText editSubtitle = dialogView.findViewById(R.id.editChapterSubtitle);
        EditText editNotes = dialogView.findViewById(R.id.editChapterNotes);

        new AlertDialog.Builder(this)
                .setTitle("Neues Kapitel")
                .setView(dialogView)
                .setPositiveButton("Erstellen", (dialog, which) -> {
                    String title = editTitle.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(this, "Bitte einen Titel eingeben", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String subtitle = editSubtitle.getText().toString().trim();
                    String notes = editNotes.getText().toString().trim();
                    viewModel.createChapter(title, subtitle, notes);
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    /**
     * Zeigt einen Dialog zum Bearbeiten eines bestehenden Kapitels an.
     *
     * @param chapter Das zu bearbeitende Kapitel.
     */
    private void showEditChapterDialog(Chapter chapter) {
        if (chapter.id == 0) return;
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_chapter, null);
        EditText editTitle = dialogView.findViewById(R.id.editChapterTitle);
        EditText editSubtitle = dialogView.findViewById(R.id.editChapterSubtitle);
        EditText editNotes = dialogView.findViewById(R.id.editChapterNotes);

        editTitle.setText(chapter.title);
        editSubtitle.setText(chapter.subtitle);
        editNotes.setText(chapter.notes);

        new AlertDialog.Builder(this)
                .setTitle("Kapitel bearbeiten")
                .setView(dialogView)
                .setPositiveButton("Speichern", (dialog, which) -> {
                    String title = editTitle.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(this, "Bitte einen Titel eingeben", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    chapter.title = title;
                    chapter.subtitle = editSubtitle.getText().toString().trim();
                    chapter.notes = editNotes.getText().toString().trim();

                    viewModel.updateChapter(chapter);
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    /**
     * Zeigt einen Bestätigungsdialog zum Löschen eines Kapitels an.
     *
     * @param chapter Das zu löschende Kapitel.
     */
    private void showDeleteChapterDialog(Chapter chapter) {
        if (chapter.id == 0) return;
        new AlertDialog.Builder(this)
                .setTitle("Kapitel löschen")
                .setMessage("Möchtest du das Kapitel '" + chapter.title + "' wirklich löschen?")
                .setPositiveButton("Löschen", (dialog, which) -> viewModel.deleteChapter(chapter))
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    /**
     * Zeigt einen Dialog zur Kapitelzuweisung für alle aktuell ausgewählten Medien an.
     */
    private void showAssignChapterDialog() {
        List<Photo> selected = adapter.getSelectedPhotos();
        if (selected.isEmpty()) return;

        List<Chapter> chapters = viewModel.getRepository().getChapters(bookId);
        if (chapters.isEmpty()) {
            Toast.makeText(this, "Bitte erst ein Kapitel erstellen", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] chapterTitles = new String[chapters.size() + 1];
        chapterTitles[0] = "Kein Kapitel (ohne Zuordnung)";
        for (int i = 0; i < chapters.size(); i++) {
            chapterTitles[i + 1] = chapters.get(i).title;
        }

        new AlertDialog.Builder(this)
                .setTitle("Zu Kapitel zuweisen")
                .setItems(chapterTitles, (dialog, which) -> {
                    Long targetChapterId = (which == 0) ? null : chapters.get(which - 1).id;
                    for (Photo p : selected) {
                        p.chapterId = targetChapterId;
                        viewModel.getRepository().updatePhoto(p);
                    }
                    adapter.clearSelection();
                    viewModel.loadItems();
                })
                .show();
    }

    /**
     * Zeigt einen Auswahldialog zum Festlegen des Fotobuch- oder Kapitel-Coverbildes an.
     */
    private void showSetCoverDialog() {
        List<Photo> selected = adapter.getSelectedPhotos();
        if (selected.size() != 1) {
            Toast.makeText(this, "Bitte genau ein Element auswählen", Toast.LENGTH_SHORT).show();
            return;
        }

        Photo photo = selected.get(0);
        List<Chapter> chapters = viewModel.getRepository().getChapters(bookId);

        List<String> options = new ArrayList<>();
        options.add("Als Fotobuch-Cover");

        Chapter assignedChapter = null;
        if (photo.chapterId != null && photo.chapterId != 0) {
            assignedChapter = viewModel.getRepository().getChapter(photo.chapterId);
        }

        if (assignedChapter != null) {
            options.add("Als Cover für Kapitel '" + assignedChapter.title + "'");
        } else {
            for (Chapter c : chapters) {
                options.add("Als Cover für Kapitel '" + c.title + "'");
            }
        }

        final Chapter finalAssignedChapter = assignedChapter;

        new AlertDialog.Builder(this)
                .setTitle("Cover festlegen")
                .setItems(options.toArray(new String[0]), (dialog, which) -> {
                    if (which == 0) {
                        if (bookId == -1) {
                            getSharedPreferences("MintoriesSettings", MODE_PRIVATE)
                                    .edit()
                                    .putLong("favoriteCoverPhotoId", photo.id)
                                    .apply();
                        } else {
                            PhotoBook book = viewModel.getRepository().getBook(bookId);
                            if (book != null) {
                                book.coverPhotoId = photo.id;
                                viewModel.getRepository().updateBook(book);
                            }
                        }
                    } else {
                        Chapter targetChapter = (finalAssignedChapter != null) ? finalAssignedChapter : chapters.get(which - 1);
                        targetChapter.coverPhotoId = photo.id;
                        viewModel.getRepository().updateChapter(targetChapter);
                    }
                    adapter.clearSelection();
                    viewModel.loadItems();
                    updateWidgets();
                    Toast.makeText(this, "Coverbild gespeichert", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    /**
     * Speichert die geänderten Positionen und Kapitelzuweisungen aller Medien in der Datenbank ab.
     */
    private void savePhotoPositions() {
        if (adapter == null) return;
        List<BookItem> currentItems = adapter.getItems();
        int pos = 0;
        for (BookItem item : currentItems) {
            if (item.type == BookItem.TYPE_PHOTO && item.photo != null) {
                item.photo.position = pos++;
                viewModel.getRepository().updatePhoto(item.photo);
            }
        }
        updateWidgets();
    }

    /**
     * Schaltet die Sichtbarkeit der Aktions-Buttons basierend auf der Anzahl ausgewählter Medien um.
     */
    private void updateActionButtons() {
        int selectedCount = adapter != null ? adapter.getSelectedCount() : 0;

        if (selectedCount > 0) {
            layoutAddButtons.setVisibility(View.GONE);
            btnDeleteSelected.setVisibility(View.VISIBLE);
            btnFavoriteSelected.setVisibility(View.VISIBLE);
            btnUnfavoriteSelected.setVisibility(View.VISIBLE);
            btnSetCover.setVisibility(View.VISIBLE);
            btnAssignChapter.setVisibility(bookId == -1 ? View.GONE : View.VISIBLE);
            btnDeleteSelected.setText(selectedCount + " Elemente löschen");
        } else {
            layoutAddButtons.setVisibility(View.VISIBLE);
            btnDeleteSelected.setVisibility(View.GONE);
            btnFavoriteSelected.setVisibility(View.GONE);
            btnUnfavoriteSelected.setVisibility(View.GONE);
            btnSetCover.setVisibility(View.GONE);
            btnAssignChapter.setVisibility(View.GONE);
        }
    }

    /**
     * Löst das Aktualisieren aller platzierten Startbildschirm-Widgets aus.
     */
    private void updateWidgets() {
        AppWidgetManager manager = AppWidgetManager.getInstance(this);
        ComponentName componentName = new ComponentName(this, PhotoBookWidgetProvider.class);
        int[] widgetIds = manager.getAppWidgetIds(componentName);
        new PhotoBookWidgetProvider().onUpdate(this, manager, widgetIds);
    }
}