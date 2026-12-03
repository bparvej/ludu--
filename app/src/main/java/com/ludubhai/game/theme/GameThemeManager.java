package com.ludubhai.game.theme;

import android.content.Context;

import com.ludubhai.game.util.GamePreferences;

public class GameThemeManager {

    private static GameThemeManager instance;
    private final GamePreferences preferences;

    private BoardTheme activeBoardTheme;
    private TokenTheme activeTokenTheme;
    private DiceTheme activeDiceTheme;

    private GameThemeManager(Context context) {
        this.preferences = new GamePreferences(context);
        reloadThemes();
    }

    public static synchronized GameThemeManager getInstance(Context context) {
        if (instance == null) {
            instance = new GameThemeManager(context.getApplicationContext());
        }
        return instance;
    }

    public void reloadThemes() {
        activeBoardTheme = BoardTheme.fromId(preferences.getBoardTheme());
        activeTokenTheme = TokenTheme.fromId(preferences.getTokenTheme());
        activeDiceTheme = DiceTheme.fromId(preferences.getDiceTheme());
    }

    public BoardTheme getActiveBoardTheme() {
        if (activeBoardTheme == null) reloadThemes();
        return activeBoardTheme;
    }

    public TokenTheme getActiveTokenTheme() {
        if (activeTokenTheme == null) reloadThemes();
        return activeTokenTheme;
    }

    public DiceTheme getActiveDiceTheme() {
        if (activeDiceTheme == null) reloadThemes();
        return activeDiceTheme;
    }

    public void setBoardTheme(BoardTheme theme) {
        if (theme == null) return;
        preferences.setBoardTheme(theme.getId());
        this.activeBoardTheme = theme;
    }

    public void setTokenTheme(TokenTheme theme) {
        if (theme == null) return;
        preferences.setTokenTheme(theme.getId());
        this.activeTokenTheme = theme;
    }

    public void setDiceTheme(DiceTheme theme) {
        if (theme == null) return;
        preferences.setDiceTheme(theme.getId());
        this.activeDiceTheme = theme;
    }
}
