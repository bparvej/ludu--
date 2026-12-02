# Technical Architecture & Specification — Ludu ভাই

## 1. System Architecture Diagram

```
+-------------------------------------------------------------------+
|                        UI & VIEW LAYER                            |
|  +--------------------+  +--------------------+  +-------------+  |
|  |   GameActivity     |  |   GameBoardView    |  |  DiceView   |  |
|  |  (Layout & State)  |  | (Gem Canvas & Crown|  |(3D Pips/Roll|  |
|  +---------+----------+  +---------+----------+  +------+------+  |
+------------|-----------------------|--------------------|---------+
             |                       |                    |
+------------v-----------------------v--------------------v---------+
|                      BUSINESS / ENGINE LAYER                       |
|  +--------------------+  +--------------------+  +-------------+  |
|  |     GameEngine     |  |   ComputerPlayer   |  |  GameRules  |  |
|  | (Turn & Undo State)|  |   (AI Algorithm)   |  | (Rule Set)  |  |
|  +---------+----------+  +---------+----------+  +------+------+  |
+------------|-----------------------|--------------------|---------+
             |                       |                    |
+------------v-----------------------v--------------------v---------+
|                    UTILITY & SYSTEM HELPERS                        |
|  +------------------+  +--------------------+  +---------------+  |
|  |   SoundManager   |  |    NetworkUtils    |  |   AdManager   |  |
|  | (SoundPool/Audio)|  | (Online Undo Guard)|  | (Banner/Rew)  |  |
|  +------------------+  +--------------------+  +---------------+  |
+-------------------------------------------------------------------+
```

---

## 2. 2-Player Match Pairing & Default Names

In 2-player matches, active player slots default to:
- **Player 1 (Index 0)**: **লাল মিয়া** (Red - Top-Left, Quadrant 1)
- **Player 2 (Index 2)**: **নয়া মিয়া** (Yellow - Bottom-Right, Quadrant 3)

This ensures balanced diagonal opposite-corner gameplay. Player 2 (Green) and Player 4 (Blue) remain inactive with hidden court controls and hidden tokens.

---

## 3. Centralized AdManager Architecture (`AdManager.java`)

`AdManager.java` is isolated in `com.ludubhai.game.ads.AdManager` with zero direct coupling to `GameEngine.java`.
- **Banner Ads**: Loaded via `loadBannerAd(Context, ViewGroup)`.
- **Rewarded Ads**: Loaded via `preloadRewardedAd(...)` and displayed via `showRewardedAd(Activity, AdListener)`.
- **Interstitial Ads**: Preloaded and served on quitting match or returning to menu via `showInterstitialAd(Activity, Runnable)`.

---

## 4. Gaming-Styled Undo Rewarded Ad Dialog (`UndoAdDialog.java`)

- Prompted via custom dark card modal (`dialog_undo_ad.xml`).
- Requires network connectivity check (`NetworkUtils.isOnline(...)`).
- Triggers `AdManager.getInstance().showRewardedAd(...)` and restores game state snapshot upon receiving official SDK reward callback.

---

## 5. Release Code Signing

- **Keystore File**: `keystore/ludubhai_release.jks` (2048-bit RSA).
- **Keystore Config**: `keystore/keystore.properties`.
- **Signed Outputs**:
  - `app/build/outputs/apk/release/app-release.apk`
  - `app/build/outputs/bundle/release/app-release.aab`
