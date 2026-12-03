package com.ludubhai.game.util;

import android.content.Context;
import android.content.SharedPreferences;

public class GamePreferences {
    private static final String PREF_NAME = "ludubhai_prefs";

    // Appearance Themes
    private static final String KEY_BOARD_THEME = "board_theme";
    private static final String KEY_TOKEN_THEME = "token_theme";
    private static final String KEY_DICE_THEME = "dice_theme";

    // Animation & Speed
    private static final String KEY_ANIMATIONS_ENABLED = "animations_enabled";
    private static final String KEY_MOVEMENT_SPEED = "movement_speed"; // "SLOW", "NORMAL", "FAST"
    private static final String KEY_DICE_ANIMATION_ENABLED = "dice_animation_enabled";
    private static final String KEY_PARTICLE_EFFECTS_ENABLED = "particle_effects_enabled";
    private static final String KEY_VICTORY_ANIMATION_ENABLED = "victory_animation_enabled";

    // Audio Controls
    private static final String KEY_SOUND_ENABLED = "sound_enabled";
    private static final String KEY_SFX_VOLUME = "sfx_volume"; // 0 - 100
    private static final String KEY_BGM_ENABLED = "bgm_enabled";
    private static final String KEY_BGM_VOLUME = "bgm_volume"; // 0 - 100

    // Feedback
    private static final String KEY_VIBRATION_ENABLED = "vibration_enabled";

    // System
    private static final String KEY_LANGUAGE = "language"; // "bn" or "en"
    private static final String KEY_DIFFICULTY = "ai_difficulty"; // "EASY", "MEDIUM", "HARD"

    // Configurable Rules
    private static final String KEY_RULE_ENTRY_SIX = "rule_entry_six";
    private static final String KEY_RULE_MAX_SIXES = "rule_max_sixes";
    private static final String KEY_RULE_EXTRA_TURN_CAPTURE = "rule_extra_turn_capture";
    private static final String KEY_RULE_EXTRA_TURN_HOME = "rule_extra_turn_home";

    // Player Names
    private static final String KEY_PLAYER_1_NAME = "player_1_name";
    private static final String KEY_PLAYER_2_NAME = "player_2_name";
    private static final String KEY_PLAYER_3_NAME = "player_3_name";
    private static final String KEY_PLAYER_4_NAME = "player_4_name";

    // Saved Game State
    private static final String KEY_SAVED_GAME_STATE = "saved_game_state";

    private final SharedPreferences prefs;

    public GamePreferences(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Themes
    public String getBoardTheme() {
        return prefs.getString(KEY_BOARD_THEME, "CLASSIC");
    }

    public void setBoardTheme(String themeId) {
        prefs.edit().putString(KEY_BOARD_THEME, themeId).apply();
    }

    public String getTokenTheme() {
        return prefs.getString(KEY_TOKEN_THEME, "FUN_COLLECTION");
    }

    public void setTokenTheme(String themeId) {
        prefs.edit().putString(KEY_TOKEN_THEME, themeId).apply();
    }

    public String getDiceTheme() {
        return prefs.getString(KEY_DICE_THEME, "CLASSIC_WHITE");
    }

    public void setDiceTheme(String themeId) {
        prefs.edit().putString(KEY_DICE_THEME, themeId).apply();
    }

    public boolean isThemeUnlocked(String themeId) {
        if (themeId == null) return true;
        if ("NEON_GAMING".equalsIgnoreCase(themeId) || "NEON_COLLECTION".equalsIgnoreCase(themeId)) {
            return prefs.getBoolean("unlocked_" + themeId, false);
        }
        return true; // Standard themes unlocked by default
    }

    public void unlockTheme(String themeId) {
        if (themeId != null) {
            prefs.edit().putBoolean("unlocked_" + themeId, true).apply();
        }
    }

    // Animations & Speed
    public boolean isAnimationsEnabled() {
        return prefs.getBoolean(KEY_ANIMATIONS_ENABLED, true);
    }

    public void setAnimationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_ANIMATIONS_ENABLED, enabled).apply();
    }

    public String getMovementSpeed() {
        return prefs.getString(KEY_MOVEMENT_SPEED, "NORMAL");
    }

    public void setMovementSpeed(String speed) {
        prefs.edit().putString(KEY_MOVEMENT_SPEED, speed).apply();
    }

    public int getMovementStepDuration() {
        String speed = getMovementSpeed();
        if ("SLOW".equalsIgnoreCase(speed)) return 350;
        if ("FAST".equalsIgnoreCase(speed)) return 100;
        return 200; // NORMAL
    }

    public boolean isDiceAnimationEnabled() {
        return prefs.getBoolean(KEY_DICE_ANIMATION_ENABLED, true);
    }

    public void setDiceAnimationEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_DICE_ANIMATION_ENABLED, enabled).apply();
    }

    public boolean isParticleEffectsEnabled() {
        return prefs.getBoolean(KEY_PARTICLE_EFFECTS_ENABLED, true);
    }

    public void setParticleEffectsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_PARTICLE_EFFECTS_ENABLED, enabled).apply();
    }

    public boolean isVictoryAnimationEnabled() {
        return prefs.getBoolean(KEY_VICTORY_ANIMATION_ENABLED, true);
    }

    public void setVictoryAnimationEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_VICTORY_ANIMATION_ENABLED, enabled).apply();
    }

    // Sound & Audio
    public boolean isSoundEnabled() {
        return prefs.getBoolean(KEY_SOUND_ENABLED, true);
    }

    public void setSoundEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
    }

    public int getSfxVolume() {
        return prefs.getInt(KEY_SFX_VOLUME, 100);
    }

    public void setSfxVolume(int volume) {
        prefs.edit().putInt(KEY_SFX_VOLUME, Math.max(0, Math.min(100, volume))).apply();
    }

    public boolean isBgmEnabled() {
        return prefs.getBoolean(KEY_BGM_ENABLED, true);
    }

    public void setBgmEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_BGM_ENABLED, enabled).apply();
    }

    public int getBgmVolume() {
        return prefs.getInt(KEY_BGM_VOLUME, 70);
    }

    public void setBgmVolume(int volume) {
        prefs.edit().putInt(KEY_BGM_VOLUME, Math.max(0, Math.min(100, volume))).apply();
    }

    // Feedback
    public boolean isVibrationEnabled() {
        return prefs.getBoolean(KEY_VIBRATION_ENABLED, true);
    }

    public void setVibrationEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_VIBRATION_ENABLED, enabled).apply();
    }

    // Language & AI
    public String getLanguage() {
        return prefs.getString(KEY_LANGUAGE, "bn");
    }

    public void setLanguage(String lang) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply();
    }

    public String getDifficulty() {
        return prefs.getString(KEY_DIFFICULTY, "MEDIUM");
    }

    public void setDifficulty(String difficulty) {
        prefs.edit().putString(KEY_DIFFICULTY, difficulty).apply();
    }

    // Rules
    public boolean isRuleEntrySix() {
        return prefs.getBoolean(KEY_RULE_ENTRY_SIX, true);
    }

    public void setRuleEntrySix(boolean enabled) {
        prefs.edit().putBoolean(KEY_RULE_ENTRY_SIX, enabled).apply();
    }

    public boolean isRuleMaxSixes() {
        return prefs.getBoolean(KEY_RULE_MAX_SIXES, true);
    }

    public void setRuleMaxSixes(boolean enabled) {
        prefs.edit().putBoolean(KEY_RULE_MAX_SIXES, enabled).apply();
    }

    public boolean isRuleExtraTurnCapture() {
        return prefs.getBoolean(KEY_RULE_EXTRA_TURN_CAPTURE, true);
    }

    public void setRuleExtraTurnCapture(boolean enabled) {
        prefs.edit().putBoolean(KEY_RULE_EXTRA_TURN_CAPTURE, enabled).apply();
    }

    public boolean isRuleExtraTurnHome() {
        return prefs.getBoolean(KEY_RULE_EXTRA_TURN_HOME, true);
    }

    public void setRuleExtraTurnHome(boolean enabled) {
        prefs.edit().putBoolean(KEY_RULE_EXTRA_TURN_HOME, enabled).apply();
    }

    // Player Names
    public String getPlayerName(int playerIndex, String defaultName) {
        String name;
        switch (playerIndex) {
            case 0: name = prefs.getString(KEY_PLAYER_1_NAME, defaultName); break;
            case 1: name = prefs.getString(KEY_PLAYER_2_NAME, defaultName); break;
            case 2: name = prefs.getString(KEY_PLAYER_3_NAME, defaultName); break;
            case 3: name = prefs.getString(KEY_PLAYER_4_NAME, defaultName); break;
            default: name = defaultName; break;
        }
        if (name == null || name.trim().isEmpty() || name.contains("Player")) {
            return defaultName;
        }
        return name;
    }

    public void setPlayerName(int playerIndex, String name) {
        switch (playerIndex) {
            case 0: prefs.edit().putString(KEY_PLAYER_1_NAME, name).apply(); break;
            case 1: prefs.edit().putString(KEY_PLAYER_2_NAME, name).apply(); break;
            case 2: prefs.edit().putString(KEY_PLAYER_3_NAME, name).apply(); break;
            case 3: prefs.edit().putString(KEY_PLAYER_4_NAME, name).apply(); break;
        }
    }

    // Saved Game State
    public String getSavedGameState() {
        return prefs.getString(KEY_SAVED_GAME_STATE, "");
    }

    public void saveGameState(String jsonState) {
        prefs.edit().putString(KEY_SAVED_GAME_STATE, jsonState).apply();
    }

    public void clearSavedGameState() {
        prefs.edit().remove(KEY_SAVED_GAME_STATE).apply();
    }

    // Reset Defaults
    public void resetToDefaults() {
        prefs.edit()
            .putString(KEY_BOARD_THEME, "CLASSIC")
            .putString(KEY_TOKEN_THEME, "FUN_COLLECTION")
            .putString(KEY_DICE_THEME, "CLASSIC_WHITE")
            .putBoolean(KEY_ANIMATIONS_ENABLED, true)
            .putString(KEY_MOVEMENT_SPEED, "NORMAL")
            .putBoolean(KEY_DICE_ANIMATION_ENABLED, true)
            .putBoolean(KEY_PARTICLE_EFFECTS_ENABLED, true)
            .putBoolean(KEY_VICTORY_ANIMATION_ENABLED, true)
            .putBoolean(KEY_SOUND_ENABLED, true)
            .putInt(KEY_SFX_VOLUME, 100)
            .putBoolean(KEY_BGM_ENABLED, true)
            .putInt(KEY_BGM_VOLUME, 70)
            .putBoolean(KEY_VIBRATION_ENABLED, true)
            .putBoolean(KEY_RULE_ENTRY_SIX, true)
            .putBoolean(KEY_RULE_MAX_SIXES, true)
            .putBoolean(KEY_RULE_EXTRA_TURN_CAPTURE, true)
            .putBoolean(KEY_RULE_EXTRA_TURN_HOME, true)
            .apply();
    }
}
