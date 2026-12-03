package com.example.angivare;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executors;

public class CurrentFragment extends Fragment {

    public CurrentFragment() {

    }

    public static CurrentFragment newInstance(String param1, String param2) {
        CurrentFragment fragment = new CurrentFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_current, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Button btnZapisz = view.findViewById(R.id.btnZapisz);
        btnZapisz.setOnClickListener(v -> saveCurrentPlayingSong());
    }

    private void saveCurrentPlayingSong() {
        Context context = getContext();
        if (context == null) {
            return;
        }

        MediaSessionManager mediaSessionManager = (MediaSessionManager) context.getSystemService(Context.MEDIA_SESSION_SERVICE);
        ComponentName componentName = new ComponentName(context, MediaListenerService.class);

        try {
            List<MediaController> controllers = mediaSessionManager.getActiveSessions(componentName);
            if (controllers != null && !controllers.isEmpty()) {
                MediaController controller = controllers.get(0);
                if (controller == null) {
                    Toast.makeText(context, "No active media sessions", Toast.LENGTH_SHORT).show();
                    return;
                }

                MediaMetadata metadata = controller.getMetadata();
                if (metadata == null) {
                    Toast.makeText(context, "No media metadata available", Toast.LENGTH_SHORT).show();
                    return;
                }

                String title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
                if (title == null) {
                    title = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
                }

                String artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
                if (artist == null) {
                    artist = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
                }
                if (artist == null) {
                    artist = metadata.getString(MediaMetadata.METADATA_KEY_AUTHOR);
                }

                String album = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM);
                long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
                long year = metadata.getLong(MediaMetadata.METADATA_KEY_YEAR);
                String genre = metadata.getString(MediaMetadata.METADATA_KEY_GENRE);

                Bitmap cover = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
                if (cover == null) {
                    cover = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
                }
                final Bitmap coverArt = cover;

                Song song = new Song();
                song.setTitle(title != null ? title : "Unknown Title");
                song.setArtist(artist != null ? artist : "Unknown Artist");
                song.setAlbum(album != null ? album : "Unknown Album");
                song.setDuration(duration);
                song.setYear((int) year);
                song.setGenre(genre != null ? genre : "Unknown Genre");
                song.setCover(coverArt);
                song.setTimestamp(System.currentTimeMillis());

                Executors.newSingleThreadExecutor().execute(() -> {
                    if (coverArt != null) {
                        String coverPath = saveCoverImage(context.getApplicationContext(), coverArt, song.getTimestamp());
                        song.setCoverPath(coverPath);
                    }

                    AppDatabase.getInstance(context.getApplicationContext()).songDao().insert(song);
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() ->
                            Toast.makeText(context, "Saved: " + song.getTitle(), Toast.LENGTH_SHORT).show()
                        );
                    }
                });
            } else {
                Toast.makeText(context, "No active playing media found", Toast.LENGTH_SHORT).show();
            }
        } catch (SecurityException e) {
            Toast.makeText(context, "Notification permission required", Toast.LENGTH_SHORT).show();
        }
    }

    private String saveCoverImage(Context context, Bitmap bitmap, long timestamp) {
        if (bitmap == null) {
            return null;
        }
        File coversDir = new File(context.getFilesDir(), "covers");
        if (!coversDir.exists()) {
            coversDir.mkdirs();
        }
        File coverFile = new File(coversDir, "cover_" + timestamp + ".png");
        try (FileOutputStream fos = new FileOutputStream(coverFile)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            return coverFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}