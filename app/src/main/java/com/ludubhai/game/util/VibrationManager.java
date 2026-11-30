package com.ludubhai.game.util;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

public class VibrationManager {
    private final Vibrator vibrator;
    private final GamePreferences preferences;

    public VibrationManager(Context context) {
        this.vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        this.preferences = new GamePreferences(context);
    }

    public void vibrateShort() {
        vibrate(40);
    }

    public void vibrateMedium() {
        vibrate(100);
    }

    public void vibrateCapture() {
        vibratePattern(new long[]{0, 50, 50, 100});
    }

    public void vibrateWin() {
        vibratePattern(new long[]{0, 100, 100, 200, 100, 300});
    }

    private void vibrate(long milliseconds) {
        if (!preferences.isVibrationEnabled() || vibrator == null || !vibrator.hasVibrator()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(milliseconds);
        }
    }

    private void vibratePattern(long[] pattern) {
        if (!preferences.isVibrationEnabled() || vibrator == null || !vibrator.hasVibrator()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
        } else {
            vibrator.vibrate(pattern, -1);
        }
    }
}
