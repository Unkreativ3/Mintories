package com.example.photobook.widget;

import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.photobook.R;
import com.example.photobook.data.AppDatabase;
import com.example.photobook.model.PhotoBook;

import java.util.List;

public class PhotoBookWidgetConfigureActivity extends AppCompatActivity {

    private int appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_widget_config);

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

        RadioGroup radioGroupSpeed = findViewById(R.id.radioGroupSpeed);
        RecyclerView recyclerView = findViewById(R.id.booksRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        AppDatabase db = Room.databaseBuilder(
                        getApplicationContext(),
                        AppDatabase.class,
                        "photobook-db"
                )
                .allowMainThreadQueries()
                .build();

        List<PhotoBook> books = db.photoBookDao().getAllBooks();

        PhotoBook favoritesBook = new PhotoBook();
        favoritesBook.id = -1;
        favoritesBook.name = "Favoriten";
        books.add(0, favoritesBook);

        WidgetBookAdapter adapter = new WidgetBookAdapter(
                books,
                book -> {
                    int selectedSpeedMillis = 300000; // Default 5 mins
                    if (radioGroupSpeed != null) {
                        int checkedId = radioGroupSpeed.getCheckedRadioButtonId();
                        if (checkedId == R.id.radioSlow) {
                            selectedSpeedMillis = 900000; // 15 mins
                        } else if (checkedId == R.id.radioFast) {
                            selectedSpeedMillis = 60000; // 1 min
                        }
                    }

                    SharedPreferences prefs = getSharedPreferences("MintoriesWidgets", MODE_PRIVATE);
                    prefs.edit()
                            .putLong("book_" + appWidgetId, book.id)
                            .putLong("speed_" + appWidgetId, selectedSpeedMillis)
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
