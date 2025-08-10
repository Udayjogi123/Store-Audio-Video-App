package com.example.storeaudiovideoapp;

import android.content.ContentResolver;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.MimeTypeMap;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

public class MediaPlayerActivity extends AppCompatActivity {

    VideoView videoView;
    MediaPlayer audioPlayer;
    String mediaUri;
    boolean isVideo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_media_player);

        videoView = findViewById(R.id.videoView);
        mediaUri = getIntent().getStringExtra("mediaUri");

        if (mediaUri == null) {
            Toast.makeText(this, "Invalid media URI", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Uri uri = Uri.parse(mediaUri);
        String mimeType = getMimeType(uri);

        if (mimeType != null && mimeType.startsWith("video")) {
            isVideo = true;
            playVideo(uri);
        } else if (mimeType != null && mimeType.startsWith("audio")) {
            isVideo = false;
            playAudio(uri);
        } else {
            Toast.makeText(this, "Unsupported media type", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void playVideo(Uri uri) {
        try {
            videoView.setVideoURI(uri);
            videoView.setMediaController(new MediaController(this));
            videoView.start();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error playing video", Toast.LENGTH_SHORT).show();
        }
    }

    private void playAudio(Uri uri) {
        try {
            audioPlayer = new MediaPlayer();
            audioPlayer.setDataSource(this, uri);
            audioPlayer.setOnPreparedListener(MediaPlayer::start);
            audioPlayer.prepareAsync();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error playing audio", Toast.LENGTH_SHORT).show();
        }
    }

    private String getMimeType(Uri uri) {
        ContentResolver cr = getContentResolver();
        return cr.getType(uri);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (!isVideo && audioPlayer != null) {
            audioPlayer.release();
        }
    }
}
