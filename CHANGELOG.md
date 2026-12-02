# Changelog — Ludu ভাই

All notable changes to the **Ludu ভাই** project will be documented in this file.

## [1.0.0] - Production Play Store Release

### Added & Enhanced
- **Default Player Names**:
  - Red (Player 1): **লাল মিয়া**
  - Green (Player 2): **সবুজ মেথলী**
  - Yellow (Player 3): **নয়া মিয়া**
  - Blue (Player 4): **চান মিয়া**
- **2-Player Default Match**: 2-player mode defaults to **লাল মিয়া (Red 0)** vs **নয়া মিয়া (Yellow 2)** across opposite diagonal corners.
- **Gaming-Styled Undo Rewarded Ad Dialog**: Custom dark card modal (`dialog_undo_ad.xml` & `UndoAdDialog.java`) prompting users to watch a video ad before undoing a move.
- **Interstitial Ads on Match Exit**: Interstitial ad served when quitting a match or returning to menu after game over.
- **3D Diamond / Gem Tokens**: Multi-faceted ruby, emerald, topaz, and sapphire gem tokens with metallic gold borders.
- **Crown Watermark**: Golden royal crown watermark rendered at the center of the board.
- **Vector 3D Dice View (`DiceView`)**: Custom view rendering traditional dot pips (1-6) with breathing idle animation and 500ms 3D roll shuffling.
- **Quadrant Player Controls**: Dice, roll button, and undo button positioned directly adjacent to each player's court corner.
- **Automated Gameplay Mechanics**: Auto-move for single valid token choices, and auto-shift turn when no valid moves exist.
- **Signed Play Store Artifacts**: Generated 2048-bit RSA release keystore (`keystore/ludubhai_release.jks`) and produced signed `app-release.apk` and `app-release.aab`.
