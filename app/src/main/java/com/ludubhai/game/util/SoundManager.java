package com.ludubhai.game.util;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Build;
import android.util.Log;

import com.ludubhai.game.R;

import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private static final String TAG = "SoundManager";
    private static SoundManager instance;

    public enum Sound {
        BUTTON_CLICK,
        DICE_ROLL,
        TOKEN_MOVE,
        TOKEN_CAPTURE,
        HOME_ENTER,
        WIN_GAME
    }

    private SoundPool soundPool;
    private final Map<Sound, Integer> soundMap = new HashMap<>();
    private boolean loaded = false;
    private final GamePreferences preferences;

    private SoundManager(Context context) {
        preferences = new GamePreferences(context);

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(audioAttributes)
                .build();

        soundPool.setOnLoadCompleteListener((soundPool1, sampleId, status) -> {
            if (status == 0) {
                loaded = true;
            }
        });

        loadSounds(context);
    }

    public static synchronized SoundManager getInstance(Context context) {
        if (instance == null) {
            instance = new SoundManager(context.getApplicationContext());
        }
        return instance;
    }

    private void loadSounds(Context context) {
        try {
            soundMap.put(Sound.BUTTON_CLICK, soundPool.load(context, R.raw.button_click, 1));
            soundMap.put(Sound.DICE_ROLL, soundPool.load(context, R.raw.dice_roll, 1));
            soundMap.put(Sound.TOKEN_MOVE, soundPool.load(context, R.raw.token_move, 1));
            soundMap.put(Sound.TOKEN_CAPTURE, soundPool.load(context, R.raw.token_capture, 1));
            soundMap.put(Sound.HOME_ENTER, soundPool.load(context, R.raw.home_enter, 1));
            soundMap.put(Sound.WIN_GAME, soundPool.load(context, R.raw.win_game, 1));
        } catch (Exception e) {
            Log.e(TAG, "Error loading sound effects", e);
        }
    }

    public void playSound(Sound sound) {
        if (!preferences.isSoundEnabled()) {
            return;
        }

        Integer soundId = soundMap.get(sound);
        if (soundId != null && soundId != 0) {
            soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    public void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
        instance = null;
    }
}
