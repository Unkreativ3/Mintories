package com.example.photobook.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.photobook.R;
import com.example.photobook.adapter.PhotoViewerAdapter;

import java.util.ArrayList;

public class PhotoViewerActivity
        extends AppCompatActivity {

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {

        super.onCreate(
                savedInstanceState
        );

        setContentView(
                R.layout.activity_photo_viewer
        );

        ArrayList<String> uris =
                getIntent()
                        .getStringArrayListExtra(
                                "uris"
                        );

        int startPosition =
                getIntent()
                        .getIntExtra(
                                "position",
                                0
                        );

        ViewPager2 viewPager =
                findViewById(
                        R.id.viewPager
                );

        PhotoViewerAdapter adapter =
                new PhotoViewerAdapter(
                        this,
                        uris
                );

        viewPager.setAdapter(
                adapter
        );

        viewPager.setCurrentItem(
                startPosition,
                false
        );
    }
}