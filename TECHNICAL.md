# Technical Architecture & Specification — Ludu ভাই

## 1. System Architecture Diagram

```
+-------------------------------------------------------------------+
|                        UI & VIEW LAYER                            |
|  +--------------------+  +--------------------+  +-------------+  |
|  |   GameActivity     |  |   GameBoardView    |  | HomeActivity|  |
|  |  (Layout & State)  |  |  (Canvas Render)   |  | (Selection) |  |
|  +---------+----------+  +---------+----------+  +------+------+  |
+------------|-----------------------|--------------------|---------+
             |                       |                    |
+------------v-----------------------v--------------------v---------+
|                      BUSINESS / ENGINE LAYER                       |
|  +--------------------+  +--------------------+  +-------------+  |
|  |     GameEngine     |  |   ComputerPlayer   |  |  GameRules  |  |
|  | (Turn & Movement)  |  |   (AI Algorithm)   |  | (Rule Set)  |  |
|  +---------+----------+  +---------+----------+  +------+------+  |
+------------|-----------------------|--------------------|---------+
             |                       |                    |
+------------v-----------------------v--------------------v---------+
|                    UTILITY & SYSTEM HELPERS                        |
|  +------------------+  +--------------------+  +---------------+  |
|  |   SoundManager   |  | GameStateManager   |  |   AdManager   |  |
|  | (SoundPool/Audio)|  | (Prefs & Storage)  |  | (AdMob Scope) |  |
|  +------------------+  +--------------------+  +---------------+  |
+-------------------------------------------------------------------+
```

---

## 2. Ludo Board Coordinate System

The board is represented logically as a 15x15 grid:
- **Grid Dimension**: 15 units wide by 15 units high.
- **Home Bases**:
  - Red: Top-Left (Grid 0,0 to 5,5)
  - Green: Top-Right (Grid 9,0 to 14,5)
  - Yellow: Bottom-Right (Grid 9,9 to 14,14)
  - Blue: Bottom-Left (Grid 0,9 to 5,14)
- **Main Movement Track**: 52 sequential step coordinates mapped around the cross shape.
  - Red Start: Step 0 (Grid col 1, row 6)
  - Green Start: Step 13 (Grid col 8, row 1)
  - Yellow Start: Step 26 (Grid col 13, row 8)
  - Blue Start: Step 39 (Grid col 6, row 13)
- **Home Stretches**: 5 cells leading into the 6th final home goal cell for each color.
- **Safe Zones (8 total)**:
  - 4 Starting cells (Red step 0, Green step 13, Yellow step 26, Blue step 39).
  - 4 Star cells (Step 8, Step 21, Step 34, Step 47).

---

## 3. Game Engine Logic (`GameEngine.java`)

### State Machine Flow
1. **DICE_ROLL_WAIT**: Waiting for current player to roll dice.
2. **TOKEN_SELECT_WAIT**: Waiting for player to select a movable token.
3. **MOVING_ANIMATION**: Animating step-by-step movement of chosen token.
4. **TURN_EVALUATION**: Evaluating captures, home entries, bonus turns, or advancing turn to next active player.

### Rule Evaluation (`GameRules.java`)
- **Token Release**: Requires a 6 (configurable in settings to allow 1 or 6).
- **Consecutive Sixes**: Rolling 3 sixes consecutively cancels the 3rd roll and passes the turn.
- **Capture Bonus**: Landing on an opponent token in a non-safe cell captures the token back to home base and awards an immediate extra dice roll.
- **Home Entry Bonus**: Reaching the final home cell awards an extra dice roll.
- **Win Condition**: First player to get all 4 tokens into the central home goal wins 1st place. Game continues for 2nd/3rd places if multi-player.

---

## 4. Computer AI Logic (`ComputerPlayer.java`)

Supported difficulty levels:
- **EASY**: Selects a random valid token move.
- **MEDIUM**: Prioritizes capturing opponents > releasing tokens from base > advancing token closest to home > safe zone placement.
- **HARD**: Uses weighted heuristic evaluation function:
  $$ Score = 100 \times \text{Capture} + 80 \times \text{HomeReach} + 50 \times \text{BaseExit} + 40 \times \text{SafeZoneLand} + 20 \times \text{DangerEscape} + \text{DistanceAdvanced} $$

---

## 5. Responsive Rendering Strategy (`GameBoardView.java`)

- Overrides `onMeasure(int widthSpec, int heightSpec)` to force a strict **1:1 square aspect ratio** based on `Math.min(availableWidth, availableHeight)`.
- Calculates cell dimension: `cellSize = boardWidth / 15f`.
- Dynamically computes token radii, star vector scaling, border stroke widths, and home quadrant bounds.
- Supports screen densities (`mdpi`, `hdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`) without pixelation.

---

## 6. Sound & Vibration Subsystem

- `SoundManager`: Uses `SoundPool.Builder` with `AudioAttributes.USAGE_GAME` for low-latency concurrent playback.
- Bundled sounds:
  - `dice_roll.wav`
  - `token_move.wav`
  - `token_capture.wav`
  - `home_enter.wav`
  - `win_game.wav`
  - `button_click.wav`
- Synthetic procedural wave generator backup included in Java for maximum safety.
