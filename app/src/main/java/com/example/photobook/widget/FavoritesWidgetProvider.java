package com.example.photobook.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.widget.RemoteViews;

import androidx.exifinterface.media.ExifInterface;
import androidx.room.Room;

import com.example.photobook.R;
import com.example.photobook.data.AppDatabase;
import com.example.photobook.model.Photo;
import com.example.photobook.ui.BookActivity;

import java.io.InputStream;
import java.util.List;

public class FavoritesWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(
            Context context,
            AppWidgetManager appWidgetManager,
            int[] appWidgetIds
    ) {

        for (int widgetId : appWidgetIds) {

            RemoteViews views = new RemoteViews(
                    context.getPackageName(),
                    R.layout.widget_favorites
            );

            Intent intent = new Intent(context, BookActivity.class);
            intent.putExtra("bookId", -1L);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context,
                    widgetId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            views.setOnClickPendingIntent(R.id.widgetRoot, pendingIntent);
            views.setTextViewText(R.id.widgetTitle, "Favoriten");

            SharedPreferences prefs = context.getSharedPreferences(
                    "MintoriesWidgets",
                    Context.MODE_PRIVATE
            );

            AppDatabase db = Room.databaseBuilder(
                            context,
                            AppDatabase.class,
                            "photobook-db"
                    )
                    .allowMainThreadQueries()
                    .build();

            List<Photo> favorites = db.photoDao().getFavorites();

            if (!favorites.isEmpty()) {
                int currentIndex = prefs.getInt("fav_index_" + widgetId, 0);
                Photo displayPhoto = favorites.get(currentIndex % favorites.size());
                prefs.edit().putInt("fav_index_" + widgetId, (currentIndex + 1) % favorites.size()).apply();

                if (displayPhoto.uri != null) {
                    try {
                        Uri uri = Uri.parse(displayPhoto.uri);
                        InputStream inputStream = context.getContentResolver().openInputStream(uri);
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inSampleSize = 4;

                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);
                        InputStream exifStream = context.getContentResolver().openInputStream(uri);
                        ExifInterface exif = new ExifInterface(exifStream);
                        int orientation = exif.getAttributeInt(
                                ExifInterface.TAG_ORIENTATION,
                                ExifInterface.ORIENTATION_NORMAL
                        );

                        Matrix matrix = new Matrix();
                        switch (orientation) {
                            case ExifInterface.ORIENTATION_ROTATE_90:
                                matrix.postRotate(90);
                                break;
                            case ExifInterface.ORIENTATION_ROTATE_180:
                                matrix.postRotate(180);
                                break;
                            case ExifInterface.ORIENTATION_ROTATE_270:
                                matrix.postRotate(270);
                                break;
                        }

                        if (bitmap != null && !matrix.isIdentity()) {
                            bitmap = Bitmap.createBitmap(
                                    bitmap,
                                    0,
                                    0,
                                    bitmap.getWidth(),
                                    bitmap.getHeight(),
                                    matrix,
                                    true
                            );
                        }

                        if (bitmap != null) {
                            views.setImageViewBitmap(R.id.widgetImage, bitmap);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            appWidgetManager.updateAppWidget(widgetId, views);
        }
    }
}
