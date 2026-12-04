package com.example.angivare;

import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.service.notification.NotificationListenerService;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.List;

public class MediaListenerService extends NotificationListenerService {
    private static final String TAG = "MediaListenerService";
    public static final String ACTION_MEDIA_CHANGED =
            "com.example.angivare.MEDIA_CHANGED";
    private MediaSessionManager mediaSessionManager;


    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        Log.d(TAG, "onListenerConnected");

        mediaSessionManager = (MediaSessionManager) getSystemService(MEDIA_SESSION_SERVICE);
        ComponentName componentName = new ComponentName(this, MediaListenerService.class);
        mediaSessionManager.addOnActiveSessionsChangedListener(this::handleActiveSessions, componentName);

        try{
            List<MediaController> controllers = mediaSessionManager.getActiveSessions(componentName);
            handleActiveSessions(controllers);
        }
        catch(SecurityException e){
            Log.e(TAG, "SecurityException", e);
        }
    }

    private void handleActiveSessions(List<MediaController> controllers){
        if(controllers == null || controllers.isEmpty()){
            Log.d(TAG, "No active media sessions");
            return;
        }

        for(MediaController controller : controllers){
            readMetadata(controller.getMetadata());
            controller.registerCallback(new MediaController.Callback() {
                @Override
                public void onMetadataChanged(@Nullable MediaMetadata metadata) {
                    readMetadata(metadata);
                }
                @Override
                public void onPlaybackStateChanged(PlaybackState state) {
                    if(state != null && state.getState() == PlaybackState.STATE_PLAYING){
                        Log.d(TAG, "Music is currently PLAYING");
                    }
                    else{
                        Log.d(TAG, "Music is PAUSED or STOPPED");
                    }
                }
            });



        }

    }
    private void readMetadata(MediaMetadata metadata) {
        if (metadata == null) return;

        String title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
        String artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
        String album = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM);
        String genre = metadata.getString(MediaMetadata.METADATA_KEY_GENRE);

        long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
        long year = metadata.getLong(MediaMetadata.METADATA_KEY_YEAR);

        Bitmap cover = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);

        Intent intent = new Intent(ACTION_MEDIA_CHANGED);

        intent.setPackage(getPackageName());

        intent.putExtra("title", title);
        intent.putExtra("artist", artist);
        intent.putExtra("album", album);
        intent.putExtra("genre", genre);
        intent.putExtra("duration", duration);
        intent.putExtra("year", year);

        // Bitmap can be sent as an extra.
        intent.putExtra("cover", cover);

        sendBroadcast(intent);

        Log.d(TAG, "Song: " + title);
    }
}
