# Asset Management & Extension Guide — Ludu ভাই

This guide explains the asset architecture, resource conventions, theme configurations, and step-by-step instructions for adding new themes, tokens, dice designs, and audio files to **Ludu ভাই**.

---

## 📁 1. Asset Directory Organization

```
app/src/main/
├── java/com/ludubhai/game/
│   ├── theme/
│   │   ├── BoardTheme.java        # 5 Board Theme Palette Definitions
│   │   ├── TokenTheme.java        # 4 Token Collection Styles
│   │   ├── DiceTheme.java         # 5 Dice Design Styles
│   │   ├── GameThemeManager.java  # Central Theme Manager
│   │   └── GameEffectsManager.java# Canvas Particle Physics Engine
│   └── util/
│       ├── SoundManager.java      # SoundPool SFX Player
│       └── BgmManager.java        # MediaPlayer Looping BGM Player
├── res/
│   ├── drawable/                  # Vector icons, backgrounds, gem assets
│   ├── raw/                       # Audio effects (button_click, dice_roll, token_move, token_capture, home_enter, win_game)
│   └── values/                    # strings.xml, colors.xml
```

---

## 🎨 2. How to Add a New Board Theme

1. Open `app/src/main/java/com/ludubhai/game/theme/BoardTheme.java`.
2. Add a new enum entry specifying:
   ```java
   MY_CUSTOM_THEME(
       "MY_CUSTOM_THEME",
       "My Custom Theme",
       Color.parseColor("#..."), // boardBg
       Color.parseColor("#..."), // cellBg
       Color.parseColor("#..."), // gridLine
       Color.parseColor("#..."), // border
       Color.parseColor("#..."), // star
       Color.parseColor("#..."), // crown
       Color.parseColor("#..."), // red
       Color.parseColor("#..."), // green
       Color.parseColor("#..."), // yellow
       Color.parseColor("#..."), // blue
       Color.parseColor("#..."), // redPath
       Color.parseColor("#..."), // greenPath
       Color.parseColor("#..."), // yellowPath
       Color.parseColor("#...")  // bluePath
   )
   ```
3. Rebuild the project. The theme will automatically populate in the Settings dropdown and load dynamically in `GameBoardView`.

---

## 💎 3. How to Add a New Token Collection

1. Open `app/src/main/java/com/ludubhai/game/theme/TokenTheme.java`.
2. Add a new enum entry and define its `Style` (`GLOSSY_PAWN`, `FACETED_GEM`, `CANDY_ROUND`, `NEON_GLOW`).
3. Add any specific rendering logic in `GameBoardView.java#drawSingleToken(...)`.

---

## 🎲 4. How to Add a New Dice Collection

1. Open `app/src/main/java/com/ludubhai/game/theme/DiceTheme.java`.
2. Add a new enum entry specifying:
   - `id`, `displayName`, `bgColor`, `borderColor`, `dotColor`, `shadowColor`, `glowColor`.
3. The new dice design will render immediately in `DiceView`.
