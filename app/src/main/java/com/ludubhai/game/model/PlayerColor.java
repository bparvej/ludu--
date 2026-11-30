package com.ludubhai.game.model;

public enum PlayerColor {
    RED("Red", "#E53935", "#B71C1C", "#FFCDD2", 0, 50, 2, 2),
    GREEN("Green", "#4CAF50", "#1B5E20", "#C8E6C9", 13, 11, 11, 2),
    YELLOW("Yellow", "#FBC02D", "#F57F17", "#FFF9C4", 26, 24, 11, 11),
    BLUE("Blue", "#1E88E5", "#0D47A1", "#BBDEFB", 39, 37, 2, 11);

    private final String displayName;
    private final String colorHex;
    private final String darkHex;
    private final String lightHex;
    private final int startStepIndex; // Step index on main 52-step path
    private final int homeEntranceStepIndex; // Step index before entering home stretch
    private final int homeBaseCenterX;
    private final int homeBaseCenterY;

    PlayerColor(String displayName, String colorHex, String darkHex, String lightHex,
                int startStepIndex, int homeEntranceStepIndex, int homeBaseCenterX, int homeBaseCenterY) {
        this.displayName = displayName;
        this.colorHex = colorHex;
        this.darkHex = darkHex;
        this.lightHex = lightHex;
        this.startStepIndex = startStepIndex;
        this.homeEntranceStepIndex = homeEntranceStepIndex;
        this.homeBaseCenterX = homeBaseCenterX;
        this.homeBaseCenterY = homeBaseCenterY;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColorHex() {
        return colorHex;
    }

    public String getDarkHex() {
        return darkHex;
    }

    public String getLightHex() {
        return lightHex;
    }

    public int getStartStepIndex() {
        return startStepIndex;
    }

    public int getHomeEntranceStepIndex() {
        return homeEntranceStepIndex;
    }

    public int getHomeBaseCenterX() {
        return homeBaseCenterX;
    }

    public int getHomeBaseCenterY() {
        return homeBaseCenterY;
    }
}
