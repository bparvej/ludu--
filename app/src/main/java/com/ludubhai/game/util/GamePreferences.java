package com.ludubhai.game.util;

import android.content.Context;
import android.content.SharedPreferences;

public class GamePreferences {
    private static final String PREF_NAME = "ludubhai_prefs";

    private static final String KEY_SOUND_ENABLED = "sound_enabled";
    private static final String KEY_VIBRATION_ENABLED = "vibration_enabled";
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

    public boolean isSoundEnabled() {
        return prefs.getBoolean(KEY_SOUND_ENABLED, true);
    }

    public void setSoundEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
    }

    public boolean isVibrationEnabled() {
        return prefs.getBoolean(KEY_VIBRATION_ENABLED, true);
    }

    public void setVibrationEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_VIBRATION_ENABLED, enabled).apply();
    }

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
}
