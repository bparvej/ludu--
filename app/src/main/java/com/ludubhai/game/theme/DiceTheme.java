package com.ludubhai.game.theme;

import android.graphics.Color;

public enum DiceTheme {
    CLASSIC_WHITE(
        "CLASSIC_WHITE",
        "Classic White",
        Color.parseColor("#FFFFFF"), // bg
        Color.parseColor("#E0E0E0"), // border
        Color.parseColor("#222222"), // dot
        Color.parseColor("#40000000"), // shadow
        Color.parseColor("#FFD700")  // glow
    ),
    ROYAL_GOLD(
        "ROYAL_GOLD",
        "Royal Gold",
        Color.parseColor("#FFD700"),
        Color.parseColor("#DAA520"),
        Color.parseColor("#8D0000"),
        Color.parseColor("#50000000"),
        Color.parseColor("#FFF59D")
    ),
    COLORFUL_GAMING(
        "COLORFUL_GAMING",
        "Colorful Gaming",
        Color.parseColor("#7C4DFF"),
        Color.parseColor("#B388FF"),
        Color.parseColor("#FFFFFF"),
        Color.parseColor("#50000000"),
        Color.parseColor("#E040FB")
    ),
    NEON(
        "NEON",
        "Neon Cyber",
        Color.parseColor("#121420"),
        Color.parseColor("#00E5FF"),
        Color.parseColor("#00FF66"),
        Color.parseColor("#6000E5FF"),
        Color.parseColor("#00E5FF")
    ),
    MINIMAL_FLAT(
        "MINIMAL_FLAT",
        "Minimal Flat",
        Color.parseColor("#F5F5F5"),
        Color.parseColor("#9E9E9E"),
        Color.parseColor("#333333"),
        Color.parseColor("#20000000"),
        Color.parseColor("#808080")
    );

    private final String id;
    private final String displayName;
    private final int bgColor;
    private final int borderColor;
    private final int dotColor;
    private final int shadowColor;
    private final int glowColor;

    DiceTheme(String id, String displayName, int bgColor, int borderColor, int dotColor, int shadowColor, int glowColor) {
        this.id = id;
        this.displayName = displayName;
        this.bgColor = bgColor;
        this.borderColor = borderColor;
        this.dotColor = dotColor;
        this.shadowColor = shadowColor;
        this.glowColor = glowColor;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public int getBgColor() { return bgColor; }
    public int getBorderColor() { return borderColor; }
    public int getDotColor() { return dotColor; }
    public int getShadowColor() { return shadowColor; }
    public int getGlowColor() { return glowColor; }

    public static DiceTheme fromId(String id) {
        if (id == null) return CLASSIC_WHITE;
        for (DiceTheme theme : values()) {
            if (theme.id.equalsIgnoreCase(id)) return theme;
        }
        return CLASSIC_WHITE;
    }
}
