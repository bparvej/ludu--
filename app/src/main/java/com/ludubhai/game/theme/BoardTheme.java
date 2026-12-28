package com.ludubhai.game.theme;

import android.graphics.Color;

public enum BoardTheme {
    CLASSIC(
        "CLASSIC",
        "Classic (Default)",
        Color.parseColor("#35215F"), // boardBg
        Color.parseColor("#FBFAFF"), // cellBg
        Color.parseColor("#D9D4EC"), // gridLine
        Color.parseColor("#FFBE1A"), // border
        Color.parseColor("#FFBE1A"), // star
        Color.parseColor("#FFBE1A"), // crown
        Color.parseColor("#E5343F"), // red
        Color.parseColor("#22A84F"), // green
        Color.parseColor("#FFBE1A"), // yellow
        Color.parseColor("#1E7FE0"), // blue
        Color.parseColor("#E5343F"), // redPath
        Color.parseColor("#22A84F"), // greenPath
        Color.parseColor("#FFBE1A"), // yellowPath
        Color.parseColor("#1E7FE0"), // bluePath
        false
    ),
    CLASSIC_DELUXE(
        "CLASSIC_DELUXE",
        "Classic Deluxe",
        Color.parseColor("#1B1B2F"),
        Color.parseColor("#222436"),
        Color.parseColor("#343854"),
        Color.parseColor("#FFD700"),
        Color.parseColor("#FFD700"),
        Color.parseColor("#FFD700"),
        Color.parseColor("#E91E63"),
        Color.parseColor("#00E676"),
        Color.parseColor("#FFC107"),
        Color.parseColor("#00B0FF"),
        Color.parseColor("#532238"),
        Color.parseColor("#124531"),
        Color.parseColor("#524218"),
        Color.parseColor("#123D57"),
        false
    ),
    WOODEN_CLASSIC(
        "WOODEN_CLASSIC",
        "Wooden Board 🪵",
        Color.parseColor("#3E2723"),
        Color.parseColor("#4E342E"),
        Color.parseColor("#6D4C41"),
        Color.parseColor("#D7CCC8"),
        Color.parseColor("#FFB300"),
        Color.parseColor("#FFD700"),
        Color.parseColor("#D32F2F"),
        Color.parseColor("#2E7D32"),
        Color.parseColor("#F57F17"),
        Color.parseColor("#1976D2"),
        Color.parseColor("#6A1B29"),
        Color.parseColor("#1C4D25"),
        Color.parseColor("#684A12"),
        Color.parseColor("#153E6B"),
        false
    ),
    NATURE_PARK(
        "NATURE_PARK",
        "Nature Park 🌿",
        Color.parseColor("#1E382B"),
        Color.parseColor("#2A4D3B"),
        Color.parseColor("#3D6B53"),
        Color.parseColor("#81C784"),
        Color.parseColor("#FFD54F"),
        Color.parseColor("#FFE082"),
        Color.parseColor("#E53935"),
        Color.parseColor("#43A047"),
        Color.parseColor("#FDD835"),
        Color.parseColor("#1E88E5"),
        Color.parseColor("#5A2325"),
        Color.parseColor("#1E4E28"),
        Color.parseColor("#5C501E"),
        Color.parseColor("#1D3E5E"),
        false
    ),
    ROYAL_CASTLE(
        "ROYAL_CASTLE",
        "Royal Castle 👑",
        Color.parseColor("#0D1117"),
        Color.parseColor("#161B22"),
        Color.parseColor("#30363D"),
        Color.parseColor("#D4AF37"),
        Color.parseColor("#FFD700"),
        Color.parseColor("#FFD700"),
        Color.parseColor("#D32F2F"),
        Color.parseColor("#2E7D32"),
        Color.parseColor("#F57F17"),
        Color.parseColor("#1565C0"),
        Color.parseColor("#4A151B"),
        Color.parseColor("#13361A"),
        Color.parseColor("#4C3711"),
        Color.parseColor("#112F56"),
        false
    ),
    SPACE_GALAXY(
        "SPACE_GALAXY",
        "Space Galaxy 🌌",
        Color.parseColor("#0B091A"),
        Color.parseColor("#15122C"),
        Color.parseColor("#2A2454"),
        Color.parseColor("#B388FF"),
        Color.parseColor("#FF4081"),
        Color.parseColor("#E040FB"),
        Color.parseColor("#FF1744"),
        Color.parseColor("#00E676"),
        Color.parseColor("#FFEA00"),
        Color.parseColor("#00B0FF"),
        Color.parseColor("#520B22"),
        Color.parseColor("#0B4D2C"),
        Color.parseColor("#524C0A"),
        Color.parseColor("#0B3D52"),
        false
    ),
    NEON_GAMING(
        "NEON_GAMING",
        "Neon Gaming 🔒 (Ad)",
        Color.parseColor("#090A10"),
        Color.parseColor("#121420"),
        Color.parseColor("#1F2438"),
        Color.parseColor("#00E5FF"),
        Color.parseColor("#FF007F"),
        Color.parseColor("#00E5FF"),
        Color.parseColor("#FF0055"),
        Color.parseColor("#00FF66"),
        Color.parseColor("#FFEE00"),
        Color.parseColor("#00CCFF"),
        Color.parseColor("#540B22"),
        Color.parseColor("#0A4F2A"),
        Color.parseColor("#524B09"),
        Color.parseColor("#0B4154"),
        true // Requires Ad Unlock
    );

    private final String id;
    private final String displayName;
    private final int boardBgColor;
    private final int cellBgColor;
    private final int gridLineColor;
    private final int borderColor;
    private final int starColor;
    private final int crownColor;
    private final int redColor;
    private final int greenColor;
    private final int yellowColor;
    private final int blueColor;
    private final int redPathColor;
    private final int greenPathColor;
    private final int yellowPathColor;
    private final int bluePathColor;
    private final boolean isLocked;

    BoardTheme(String id, String displayName, int boardBgColor, int cellBgColor, int gridLineColor,
               int borderColor, int starColor, int crownColor, int redColor, int greenColor,
               int yellowColor, int blueColor, int redPathColor, int greenPathColor,
               int yellowPathColor, int bluePathColor, boolean isLocked) {
        this.id = id;
        this.displayName = displayName;
        this.boardBgColor = boardBgColor;
        this.cellBgColor = cellBgColor;
        this.gridLineColor = gridLineColor;
        this.borderColor = borderColor;
        this.starColor = starColor;
        this.crownColor = crownColor;
        this.redColor = redColor;
        this.greenColor = greenColor;
        this.yellowColor = yellowColor;
        this.blueColor = blueColor;
        this.redPathColor = redPathColor;
        this.greenPathColor = greenPathColor;
        this.yellowPathColor = yellowPathColor;
        this.bluePathColor = bluePathColor;
        this.isLocked = isLocked;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public int getBoardBgColor() { return boardBgColor; }
    public int getCellBgColor() { return cellBgColor; }
    public int getGridLineColor() { return gridLineColor; }
    public int getBorderColor() { return borderColor; }
    public int getStarColor() { return starColor; }
    public int getCrownColor() { return crownColor; }
    public int getRedColor() { return redColor; }
    public int getGreenColor() { return greenColor; }
    public int getYellowColor() { return yellowColor; }
    public int getBlueColor() { return blueColor; }
    public int getRedPathColor() { return redPathColor; }
    public int getGreenPathColor() { return greenPathColor; }
    public int getYellowPathColor() { return yellowPathColor; }
    public int getBluePathColor() { return bluePathColor; }
    public boolean isLocked() { return isLocked; }

    public static BoardTheme fromId(String id) {
        if (id == null) return CLASSIC;
        for (BoardTheme theme : values()) {
            if (theme.id.equalsIgnoreCase(id)) return theme;
        }
        return CLASSIC;
    }
}
