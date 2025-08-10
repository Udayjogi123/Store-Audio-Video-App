package com.example.storeaudiovideoapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ListView mediaListView;
    Button addMediaBtn;
    ArrayList<String> mediaPaths = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mediaListView = findViewById(R.id.mediaListView);
        addMediaBtn = findViewById(R.id.addMediaBtn);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, mediaPaths);
        mediaListView.setAdapter(adapter);

        ActivityResultLauncher<Intent> pickMediaLauncher =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            getContentResolver().takePersistableUriPermission(uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            mediaPaths.add(uri.toString());
                            adapter.notifyDataSetChanged();
                        }
                    }
                });

        addMediaBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"audio/*", "video/*"});
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            pickMediaLauncher.launch(intent);
        });

        mediaListView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, MediaPlayerActivity.class);
            intent.putExtra("mediaUri", mediaPaths.get(position));
            startActivity(intent);
        });
    }
}
