package com.example.photobook.ui;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.photobook.R;
import com.example.photobook.adapter.BookDetailAdapter;
import com.example.photobook.data.AppDatabase;
import com.example.photobook.model.BookItem;
import com.example.photobook.model.Chapter;
import com.example.photobook.model.Photo;
import com.example.photobook.model.PhotoBook;
import com.example.photobook.widget.PhotoBookWidgetProvider;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class BookActivity extends AppCompatActivity {

    private AppDatabase db;
    private long bookId;
    private RecyclerView photosRecycler;
    private Button btnAddPhotos;
    private Button btnAddChapter;
    private View layoutAddButtons;
    private TextView txtTitle;
    private Button btnDeleteSelected;
    private BookDetailAdapter adapter;
    private TextView txtEmptyPhotos;
    private Button btnFavoriteSelected;
    private Button btnUnfavoriteSelected;
    private Button btnSetCover;
    private Button btnAssignChapter;

    private final ActivityResultLauncher<PickVisualMediaRequest> picker =
            registerForActivityResult(
                    new ActivityResultContracts.PickMultipleVisualMedia(),
                    uris -> {
                        List<Photo> existingPhotos = db.photoDao().getPhotos(bookId);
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

                            db.photoDao().insert(photo);
                        }
                        loadPhotos();
                        updateWidgets();
                    });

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

        txtTitle = findViewById(R.id.txtTitle);

        db = Room.databaseBuilder(
                        getApplicationContext(),
                        AppDatabase.class,
                        "photobook-db"
                )
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build();

        txtEmptyPhotos = findViewById(R.id.txtEmptyPhotos);
        photosRecycler = findViewById(R.id.photosRecycler);
        btnAddPhotos = findViewById(R.id.btnAddPhotos);
        btnAddChapter = findViewById(R.id.btnAddChapter);
        layoutAddButtons = findViewById(R.id.layoutAddButtons);
        btnFavoriteSelected = findViewById(R.id.btnFavoriteSelected);
        btnUnfavoriteSelected = findViewById(R.id.btnUnfavoriteSelected);
        btnDeleteSelected = findViewById(R.id.btnDeleteSelected);
        btnSetCover = findViewById(R.id.btnSetCover);
        btnAssignChapter = findViewById(R.id.btnAssignChapter);

        if (bookId == -1) {
            btnAddChapter.setVisibility(View.GONE);
            btnAssignChapter.setVisibility(View.GONE);
        }

        btnAddPhotos.setOnClickListener(v -> picker.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()
        ));

        btnAddChapter.setOnClickListener(v -> showAddChapterDialog());

        btnFavoriteSelected.setOnClickListener(v -> {
            List<Photo> selected = adapter.getSelectedPhotos();
            for (Photo photo : selected) {
                photo.favorite = true;
                db.photoDao().update(photo);
            }
            adapter.clearSelection();
            loadPhotos();
            updateWidgets();
        });

        btnUnfavoriteSelected.setOnClickListener(v -> {
            List<Photo> selected = adapter.getSelectedPhotos();
            for (Photo photo : selected) {
                photo.favorite = false;
                db.photoDao().update(photo);
            }
            adapter.clearSelection();
            loadPhotos();
            updateWidgets();
        });

        btnDeleteSelected.setOnClickListener(v -> {
            List<Photo> selected = adapter.getSelectedPhotos();
            if (selected.isEmpty()) return;

            new AlertDialog.Builder(this)
                    .setTitle("Bilder löschen")
                    .setMessage(selected.size() + " Bilder wirklich löschen?")
                    .setPositiveButton("Ja", (d, which) -> {
                        for (Photo p : selected) {
                            db.photoDao().delete(p);
                        }
                        adapter.clearSelection();
                        loadPhotos();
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
            PhotoBook book = db.photoBookDao().getBook(bookId);
            if (book != null) {
                txtTitle.setText(book.name);
            }
        }

        loadPhotos();
        updateWidgets();
    }

    private void loadPhotos() {
        List<BookItem> items = new ArrayList<>();

        if (bookId == -1) {
            List<Photo> favorites = db.photoDao().getFavorites();
            for (Photo p : favorites) {
                items.add(new BookItem(p));
            }
        } else {
            List<Chapter> chapters = db.chapterDao().getChapters(bookId);
            List<Photo> allPhotos = db.photoDao().getPhotos(bookId);

            for (Chapter chapter : chapters) {
                items.add(new BookItem(chapter));
                for (Photo p : allPhotos) {
                    if (p.chapterId != null && p.chapterId == chapter.id) {
                        items.add(new BookItem(p));
                    }
                }
            }

            // Unassigned photos
            boolean headerAdded = false;
            for (Photo p : allPhotos) {
                if (p.chapterId == null) {
                    if (!chapters.isEmpty() && !headerAdded) {
                        Chapter defaultChapter = new Chapter();
                        defaultChapter.title = "Weitere Bilder";
                        items.add(new BookItem(defaultChapter));
                        headerAdded = true;
                    }
                    items.add(new BookItem(p));
                }
            }
        }

        if (items.isEmpty()) {
            txtEmptyPhotos.setVisibility(View.VISIBLE);
            photosRecycler.setVisibility(View.GONE);
        } else {
            txtEmptyPhotos.setVisibility(View.GONE);
            photosRecycler.setVisibility(View.VISIBLE);
        }

        adapter = new BookDetailAdapter(
                this,
                items,
                db,
                new BookDetailAdapter.OnChapterActionListener() {
                    @Override
                    public void onEdit(Chapter chapter) {
                        showEditChapterDialog(chapter);
                    }

                    @Override
                    public void onDelete(Chapter chapter) {
                        showDeleteChapterDialog(chapter);
                    }
                },
                this::updateActionButtons
        );

        photosRecycler.setAdapter(adapter);
        updateActionButtons();
    }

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

                    Chapter chapter = new Chapter();
                    chapter.photoBookId = bookId;
                    chapter.title = title;
                    chapter.subtitle = editSubtitle.getText().toString().trim();
                    chapter.notes = editNotes.getText().toString().trim();
                    chapter.createdAt = System.currentTimeMillis();

                    List<Chapter> existing = db.chapterDao().getChapters(bookId);
                    chapter.position = existing.size();

                    db.chapterDao().insert(chapter);
                    loadPhotos();
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    private void showEditChapterDialog(Chapter chapter) {
        if (chapter.id == 0) return; // Ignore pseudo header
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

                    db.chapterDao().update(chapter);
                    loadPhotos();
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    private void showDeleteChapterDialog(Chapter chapter) {
        if (chapter.id == 0) return;
        new AlertDialog.Builder(this)
                .setTitle("Kapitel löschen")
                .setMessage("Möchtest du das Kapitel '" + chapter.title + "' wirklich löschen?")
                .setPositiveButton("Löschen", (dialog, which) -> {
                    List<Photo> photos = db.photoDao().getPhotos(bookId);
                    for (Photo p : photos) {
                        if (p.chapterId != null && p.chapterId == chapter.id) {
                            p.chapterId = null;
                            db.photoDao().update(p);
                        }
                    }
                    db.chapterDao().delete(chapter);
                    loadPhotos();
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    private void showAssignChapterDialog() {
        List<Photo> selected = adapter.getSelectedPhotos();
        if (selected.isEmpty()) return;

        List<Chapter> chapters = db.chapterDao().getChapters(bookId);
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
                        db.photoDao().update(p);
                    }
                    adapter.clearSelection();
                    loadPhotos();
                })
                .show();
    }

    private void showSetCoverDialog() {
        List<Photo> selected = adapter.getSelectedPhotos();
        if (selected.size() != 1) {
            Toast.makeText(this, "Bitte genau ein Bild auswählen", Toast.LENGTH_SHORT).show();
            return;
        }

        Photo photo = selected.get(0);
        List<Chapter> chapters = db.chapterDao().getChapters(bookId);

        List<String> options = new ArrayList<>();
        options.add("Als Fotobuch-Cover");
        for (Chapter c : chapters) {
            options.add("Als Cover für Kapitel: " + c.title);
        }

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
                            PhotoBook book = db.photoBookDao().getBook(bookId);
                            if (book != null) {
                                book.coverPhotoId = photo.id;
                                db.photoBookDao().update(book);
                            }
                        }
                    } else {
                        Chapter targetChapter = chapters.get(which - 1);
                        targetChapter.coverPhotoId = photo.id;
                        db.chapterDao().update(targetChapter);
                    }
                    adapter.clearSelection();
                    loadPhotos();
                    updateWidgets();
                    Toast.makeText(this, "Coverbild gespeichert", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void savePhotoPositions() {
        if (adapter == null) return;
        List<BookItem> currentItems = adapter.getItems();
        int pos = 0;
        for (BookItem item : currentItems) {
            if (item.type == BookItem.TYPE_PHOTO && item.photo != null) {
                item.photo.position = pos++;
                db.photoDao().update(item.photo);
            }
        }
        updateWidgets();
    }

    private void updateActionButtons() {
        int selectedCount = adapter != null ? adapter.getSelectedCount() : 0;

        if (selectedCount > 0) {
            layoutAddButtons.setVisibility(View.GONE);
            btnDeleteSelected.setVisibility(View.VISIBLE);
            btnFavoriteSelected.setVisibility(View.VISIBLE);
            btnUnfavoriteSelected.setVisibility(View.VISIBLE);
            btnSetCover.setVisibility(View.VISIBLE);
            btnAssignChapter.setVisibility(bookId == -1 ? View.GONE : View.VISIBLE);
            btnDeleteSelected.setText(selectedCount + " Bilder löschen");
        } else {
            layoutAddButtons.setVisibility(View.VISIBLE);
            btnDeleteSelected.setVisibility(View.GONE);
            btnFavoriteSelected.setVisibility(View.GONE);
            btnUnfavoriteSelected.setVisibility(View.GONE);
            btnSetCover.setVisibility(View.GONE);
            btnAssignChapter.setVisibility(View.GONE);
        }
    }

    private void updateWidgets() {
        AppWidgetManager manager = AppWidgetManager.getInstance(this);
        ComponentName componentName = new ComponentName(this, PhotoBookWidgetProvider.class);
        int[] widgetIds = manager.getAppWidgetIds(componentName);
        new PhotoBookWidgetProvider().onUpdate(this, manager, widgetIds);
    }
}
