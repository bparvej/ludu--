# System Architecture & Theme Engine — Ludu ভাই

## 1. High-Level Class Relationships

```
+-----------------------------------------------------------------------+
|                            USER INTERFACE                             |
|  +--------------------+   +---------------------+   +--------------+  |
|  |   SettingsActivity |   |    GameBoardView    |   |   DiceView   |  |
|  +---------+----------+   +----------+----------+   +------+-------+  |
+------------|-------------------------|---------------------|----------+
             |                         |                     |
+------------v-------------------------v---------------------v----------+
|                        THEME & ASSET MANAGERS                         |
|  +---------------------+  +--------------------+  +----------------+  |
|  |  GameThemeManager   |  | GameEffectsManager |  | GamePreferences|  |
|  +----------+----------+  +----------+---------+  +--------+-------+  |
|             |                        |                     |          |
|    +--------+-------+                v                     v          |
|    | BoardTheme     |        Particle Physics     SharedPreferences   |
|    | TokenTheme     |        (Trails, Bursts,     ("ludubhai_prefs")  |
|    | DiceTheme      |         Confetti)                               |
|    +----------------+                                                 |
+-----------------------------------------------------------------------+
```

---

## 2. Rendering Layers in `GameBoardView`

When `onDraw(Canvas canvas)` is invoked, rendering occurs in strict depth order:

1. **Board Background Layer**: Fills total square canvas with active `BoardTheme.getBoardBgColor()`.
2. **Home Quadrants Layer**: Draws 6x6 player bases in active quadrant colors with inner slot circles.
3. **Path Grid & Home Stretches**: Draws 15x15 grid lines and colored home stretches.
4. **Safe Stars**: Draws 8 star-marked safe cells using `BoardTheme.getStarColor()`.
5. **Central Goal & Crown**: Draws 4 triangle home goals and golden crown watermark.
6. **Tokens Layer**: Renders player tokens using active `TokenTheme` (Glossy Pawns, Faceted Gems, Candy Round, Neon Glow) with jump curve elevation during animation.
7. **Effects & Confetti Layer**: Renders particle bursts, step dust trails, sparkles, and victory confetti.

---

## 3. Game Engine Interaction

`GameEngine.java` remains the pure state machine managing turns, dice rolls, token positions, captures, undo history, and computer AI. `GameBoardView` and `DiceView` act as visual observers rendering the engine state according to user theme preferences.
