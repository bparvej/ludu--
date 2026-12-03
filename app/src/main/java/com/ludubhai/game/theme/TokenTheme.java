package com.ludubhai.game.theme;

public enum TokenTheme {
    FUN_COLLECTION(
        "FUN_COLLECTION",
        "Fun Candy 🍬 (Default)",
        Style.CANDY_ROUND,
        false,
        false,
        false
    ),
    CLASSIC_GLOSSY(
        "CLASSIC_GLOSSY",
        "Classic Glossy ♟️",
        Style.GLOSSY_PAWN,
        true,
        false,
        false
    ),
    ROYAL_COLLECTION(
        "ROYAL_COLLECTION",
        "Royal Gems 💎",
        Style.FACETED_GEM,
        true,
        true,
        false
    ),
    WOODEN_CARVED(
        "WOODEN_CARVED",
        "Carved Wood 🪵",
        Style.WOODEN_CARVED,
        true,
        false,
        false
    ),
    MARBLE_STONE(
        "MARBLE_STONE",
        "Polished Marble 🔮",
        Style.MARBLE_STONE,
        true,
        true,
        false
    ),
    NEON_COLLECTION(
        "NEON_COLLECTION",
        "Neon Cyber 🔒 (Ad)",
        Style.NEON_GLOW,
        true,
        true,
        true // Requires Ad Unlock
    );

    public enum Style {
        GLOSSY_PAWN,
        FACETED_GEM,
        CANDY_ROUND,
        NEON_GLOW,
        WOODEN_CARVED,
        MARBLE_STONE
    }

    private final String id;
    private final String displayName;
    private final Style style;
    private final boolean showBezel;
    private final boolean showGlow;
    private final boolean isLocked;

    TokenTheme(String id, String displayName, Style style, boolean showBezel, boolean showGlow, boolean isLocked) {
        this.id = id;
        this.displayName = displayName;
        this.style = style;
        this.showBezel = showBezel;
        this.showGlow = showGlow;
        this.isLocked = isLocked;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public Style getStyle() { return style; }
    public boolean isShowBezel() { return showBezel; }
    public boolean isShowGlow() { return showGlow; }
    public boolean isLocked() { return isLocked; }

    public static TokenTheme fromId(String id) {
        if (id == null) return FUN_COLLECTION;
        for (TokenTheme theme : values()) {
            if (theme.id.equalsIgnoreCase(id)) return theme;
        }
        return FUN_COLLECTION;
    }
}
