package com.example.photobook.widget;

import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.photobook.R;
import com.example.photobook.data.AppDatabase;
import com.example.photobook.model.PhotoBook;

import java.util.List;

public class PhotoBookWidgetConfigureActivity
        extends AppCompatActivity {

    private int appWidgetId =
            AppWidgetManager.INVALID_APPWIDGET_ID;

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {

        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_widget_config
        );

        Intent intent =
                getIntent();

        Bundle extras =
                intent.getExtras();

        if(extras != null) {

            appWidgetId =
                    extras.getInt(
                            AppWidgetManager.EXTRA_APPWIDGET_ID,
                            AppWidgetManager.INVALID_APPWIDGET_ID
                    );
        }

        if(appWidgetId ==
                AppWidgetManager.INVALID_APPWIDGET_ID) {

            finish();

            return;
        }

        Intent cancelResult =
                new Intent();

        cancelResult.putExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                appWidgetId
        );

        setResult(
                RESULT_CANCELED,
                cancelResult
        );

        RecyclerView recyclerView =
                findViewById(
                        R.id.booksRecycler
                );

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        AppDatabase db =
                Room.databaseBuilder(
                                getApplicationContext(),
                                AppDatabase.class,
                                "photobook-db"
                        )
                        .allowMainThreadQueries()
                        .build();

        List<PhotoBook> books =
                db.photoBookDao()
                        .getAllBooks();

        PhotoBook favoritesBook =
                new PhotoBook();

        favoritesBook.id = -1;
        favoritesBook.name = "Favoriten";

        books.add(
                0,
                favoritesBook
        );

        WidgetBookAdapter adapter =
                new WidgetBookAdapter(
                        books,
                        book -> {

                            SharedPreferences prefs =
                                    getSharedPreferences(
                                            "MintoriesWidgets",
                                            MODE_PRIVATE
                                    );

                            android.widget.Toast.makeText(
                                    this,
                                    book.name + " -> " + book.id,
                                    android.widget.Toast.LENGTH_LONG
                            ).show();

                            prefs.edit()
                                    .putLong(
                                            "book_" + appWidgetId,
                                            book.id
                                    )
                                    .apply();

                            Intent result =
                                    new Intent();

                            result.putExtra(
                                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                                    appWidgetId
                            );

                            setResult(
                                    RESULT_OK,
                                    result
                            );

                            AppWidgetManager appWidgetManager =
                                    AppWidgetManager.getInstance(
                                            this
                                    );

                            PhotoBookWidgetProvider provider =
                                    new PhotoBookWidgetProvider();

                            provider.onUpdate(
                                    this,
                                    appWidgetManager,
                                    new int[]{appWidgetId}
                            );

                            finish();
                        }
                );

        recyclerView.setAdapter(
                adapter
        );
    }
}