package com.example.photobook.widget;

import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photobook.R;
import com.example.photobook.data.PhotoBookRepository;
import com.example.photobook.model.PhotoBook;

import java.util.List;

/**
 * Konfigurations-Activity für das Fotobuch-Widget auf dem Startbildschirm.
 * Wird vom Android-System gestartet, sobald der Nutzer ein Fotobuch-Widget platziert,
 * und ermöglicht die Auswahl des anzuzeigenden Fotobuchs (oder der Favoriten).
 */
public class PhotoBookWidgetConfigureActivity extends AppCompatActivity {

    /** ID des zu konfigurierenden Android-Widgets. */
    private int appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    /**
     * Initialisiert die Konfigurations-Activity, liest die AppWidgetId aus den Intent-Extras,
     * stellt die Fotobuch-Auswahlliste bereit und speichert die Konfiguration in den SharedPreferences.
     *
     * @param savedInstanceState Gespeicherter Zustand der Activity.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_widget_config);

        PhotoBookRepository repository = new PhotoBookRepository(this);

        Intent intent = getIntent();
        Bundle extras = intent.getExtras();

        if (extras != null) {
            appWidgetId = extras.getInt(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
            );
        }

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }

        Intent cancelResult = new Intent();
        cancelResult.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
        setResult(RESULT_CANCELED, cancelResult);

        RecyclerView recyclerView = findViewById(R.id.booksRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<PhotoBook> books = repository.getAllBooks();

        PhotoBook favoritesBook = new PhotoBook();
        favoritesBook.id = -1;
        favoritesBook.name = "Favoriten";
        books.add(0, favoritesBook);

        WidgetBookAdapter adapter = new WidgetBookAdapter(
                books,
                book -> {
                    SharedPreferences prefs = getSharedPreferences("MintoriesWidgets", MODE_PRIVATE);
                    prefs.edit()
                            .putLong("book_" + appWidgetId, book.id)
                            .apply();

                    Intent result = new Intent();
                    result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
                    setResult(RESULT_OK, result);

                    AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
                    PhotoBookWidgetProvider provider = new PhotoBookWidgetProvider();
                    provider.onUpdate(this, appWidgetManager, new int[]{appWidgetId});

                    finish();
                }
        );

        recyclerView.setAdapter(adapter);
    }
}