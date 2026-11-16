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
import com.example.photobook.model.PhotoBook;
import com.example.photobook.ui.BookActivity;

import java.io.InputStream;
import java.util.List;

public class PhotoBookWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(
            Context context,
            AppWidgetManager appWidgetManager,
            int[] appWidgetIds
    ) {

        for (int widgetId : appWidgetIds) {

            RemoteViews views = new RemoteViews(
                    context.getPackageName(),
                    R.layout.widget_photobook
            );

            SharedPreferences prefs = context.getSharedPreferences(
                    "MintoriesWidgets",
                    Context.MODE_PRIVATE
            );

            long bookId = prefs.getLong("book_" + widgetId, -1);

            AppDatabase db = Room.databaseBuilder(
                            context,
                            AppDatabase.class,
                            "photobook-db"
                    )
                    .allowMainThreadQueries()
                    .build();

            List<Photo> photos;
            String titleText = "Favoriten";

            if (bookId == -1) {
                photos = db.photoDao().getFavorites();
            } else {
                PhotoBook book = db.photoBookDao().getBook(bookId);
                if (book != null) {
                    titleText = book.name;
                }
                photos = db.photoDao().getPhotos(bookId);
            }

            views.setTextViewText(R.id.widgetTitle, titleText);

            Photo displayPhoto = null;

            if (!photos.isEmpty()) {
                int currentIndex = prefs.getInt("index_" + widgetId, 0);
                displayPhoto = photos.get(currentIndex % photos.size());
                prefs.edit().putInt("index_" + widgetId, (currentIndex + 1) % photos.size()).apply();
            }

            if (displayPhoto != null && displayPhoto.uri != null) {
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

            Intent intent = new Intent(context, BookActivity.class);
            intent.putExtra("bookId", bookId);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context,
                    widgetId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            views.setOnClickPendingIntent(R.id.widgetRoot, pendingIntent);
            appWidgetManager.updateAppWidget(widgetId, views);
        }
    }
}
