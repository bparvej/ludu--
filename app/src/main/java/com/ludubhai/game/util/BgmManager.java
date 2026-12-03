package com.ludubhai.game.util;

import android.content.Context;
import android.media.MediaPlayer;
import android.util.Log;

public class BgmManager {

    private static final String TAG = "BgmManager";
    private static BgmManager instance;

    private MediaPlayer mediaPlayer;
    private final Context context;
    private final GamePreferences preferences;

    private BgmManager(Context context) {
        this.context = context.getApplicationContext();
        this.preferences = new GamePreferences(this.context);
    }

    public static synchronized BgmManager getInstance(Context context) {
        if (instance == null) {
            instance = new BgmManager(context);
        }
        return instance;
    }

    public void startBgm() {
        if (!preferences.isBgmEnabled()) {
            stopBgm();
            return;
        }

        try {
            if (mediaPlayer == null) {
                int bgmRes = context.getResources().getIdentifier("bgm_loop", "raw", context.getPackageName());
                if (bgmRes != 0) {
                    mediaPlayer = MediaPlayer.create(context, bgmRes);
                    if (mediaPlayer != null) {
                        mediaPlayer.setLooping(true);
                    }
                }
            }

            if (mediaPlayer != null) {
                float vol = preferences.getBgmVolume() / 100.0f;
                mediaPlayer.setVolume(vol, vol);
                if (!mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error playing background music", e);
        }
    }

    public void updateVolume() {
        if (mediaPlayer != null) {
            if (!preferences.isBgmEnabled()) {
                pauseBgm();
            } else {
                float vol = preferences.getBgmVolume() / 100.0f;
                mediaPlayer.setVolume(vol, vol);
                if (!mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                }
            }
        } else if (preferences.isBgmEnabled()) {
            startBgm();
        }
    }

    public void pauseBgm() {
        try {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error pausing BGM", e);
        }
    }

    public void stopBgm() {
        try {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
                mediaPlayer = null;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error stopping BGM", e);
        }
    }
}
