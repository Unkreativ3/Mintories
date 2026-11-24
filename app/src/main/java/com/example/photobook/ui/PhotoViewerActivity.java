package com.example.photobook.ui;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.photobook.R;
import com.example.photobook.adapter.PhotoViewerAdapter;
import com.example.photobook.data.PhotoBookRepository;
import com.example.photobook.model.Photo;

import java.util.ArrayList;
import java.util.List;

/**
 * Vollbild-Betrachter für Fotos und Videos.
 * Ermöglicht die Wiedergabe von Videos, das Ansehen von Bildern und das Erstellen von Medien-Notizen.
 */
public class PhotoViewerActivity extends AppCompatActivity {

    private long[] photoIds;
    private PhotoBookRepository repository;
    private TextView txtPhotoNote;
    private int currentPosition = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_viewer);

        repository = new PhotoBookRepository(this);

        photoIds = getIntent().getLongArrayExtra("photoIds");
        currentPosition = getIntent().getIntExtra("position", 0);

        ViewPager2 viewPager = findViewById(R.id.viewPager);
        txtPhotoNote = findViewById(R.id.txtPhotoNote);
        ImageView btnEditNote = findViewById(R.id.btnEditNote);

        List<Photo> photoList = new ArrayList<>();
        if (photoIds != null) {
            for (long photoId : photoIds) {
                Photo p = repository.getDatabase().photoDao().getPhoto(photoId);
                if (p != null) {
                    photoList.add(p);
                }
            }
        }

        PhotoViewerAdapter adapter = new PhotoViewerAdapter(this, photoList);
        viewPager.setAdapter(adapter);
        viewPager.setCurrentItem(currentPosition, false);

        updateNoteForPosition(currentPosition);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentPosition = position;
                updateNoteForPosition(position);
            }
        });

        View.OnClickListener editNoteClickListener = v -> showEditNoteDialog();
        btnEditNote.setOnClickListener(editNoteClickListener);
        txtPhotoNote.setOnClickListener(editNoteClickListener);
    }

    private void updateNoteForPosition(int position) {
        if (photoIds != null && position >= 0 && position < photoIds.length) {
            long photoId = photoIds[position];
            Photo photo = repository.getDatabase().photoDao().getPhoto(photoId);
            if (photo != null && photo.note != null && !photo.note.trim().isEmpty()) {
                txtPhotoNote.setText(photo.note);
                return;
            }
        }
        txtPhotoNote.setText("");
        txtPhotoNote.setHint("Notiz / Beschreibung hinzufügen...");
    }

    private void showEditNoteDialog() {
        if (photoIds == null || currentPosition < 0 || currentPosition >= photoIds.length) {
            Toast.makeText(this, "Notiz kann für dieses Medium nicht gespeichert werden", Toast.LENGTH_SHORT).show();
            return;
        }

        long photoId = photoIds[currentPosition];
        Photo photo = repository.getDatabase().photoDao().getPhoto(photoId);
        if (photo == null) return;

        EditText input = new EditText(this);
        TypedValue typedValue = new TypedValue();
        getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurface, typedValue, true);
        input.setTextColor(typedValue.data);
        if (photo.note != null) {
            input.setText(photo.note);
            input.setSelection(photo.note.length());
        }

        new AlertDialog.Builder(this)
                .setTitle("Notiz bearbeiten")
                .setView(input)
                .setPositiveButton("Speichern", (dialog, which) -> {
                    photo.note = input.getText().toString().trim();
                    repository.updatePhoto(photo);
                    updateNoteForPosition(currentPosition);
                    Toast.makeText(this, "Notiz gespeichert", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Abbrechen", null)
                .setNeutralButton("Löschen", (dialog, which) -> {
                    photo.note = null;
                    repository.updatePhoto(photo);
                    updateNoteForPosition(currentPosition);
                })
                .show();
    }
}
