# Testing & Quality Assurance Document — Ludu ভাই

## 1. Test Matrix Overview

This document details the test scenarios, target devices, automated test suite, and build verification for **Ludu ভাই**.

---

## 2. Unit & Logic Tests (`app/src/test/java/com/ludubhai/game/`)

| Test Case ID | Feature / Module | Verification Description | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **TC-ENG-01** | Dice Generator | Verify dice roll returns integer strictly between 1 and 6 | Value in range [1,6] | PASSED |
| **TC-ENG-02** | Token Entry Rule | Token in base requires rolling 6 to move to start | Token moves to start on 6, stays on <6 | PASSED |
| **TC-ENG-03** | Path Advancement | Token advances exact steps based on dice result | Coordinate updates accurately | PASSED |
| **TC-ENG-04** | Token Capture | Landing on single opponent on non-safe cell captures opponent | Opponent token returned to home base | PASSED |
| **TC-ENG-05** | Safe Zone Protection | Landing on opponent on star/start cell does not capture | Both tokens coexist on safe cell | PASSED |
| **TC-ENG-06** | 2-Player Match | 2-player match pairs Red (লাল মিয়া) and Yellow (নয়া মিয়া) | Active players placed in opposite corners | PASSED |
| **TC-ENG-07** | Auto-Move | Single valid move option moves automatically | Token moves without manual tap | PASSED |
| **TC-ENG-08** | Auto-Turn Shift | No valid moves available shifts turn automatically | Turn advances after delay | PASSED |
| **TC-ENG-09** | Win Condition | All 4 tokens reaching central home wins game | Player marked finished, rank assigned | PASSED |
| **TC-AI-01** | AI Selection | Computer AI selects valid token and handles turns automatically | Valid move chosen without crash | PASSED |

---

## 3. UI & Device Verification

- **Default Player Names**: Displays **লাল মিয়া**, **সবুজ মেথলী**, **নয়া মিয়া**, **চান মিয়া**.
- **Gaming-Styled Undo Dialog**: Displays custom dark modal with video ad icon and "Watch Ad 🎬" button.
- **Interstitial Ad Exit**: Interstitial ad is preloaded and served on quitting a match or returning to menu.
- **4.0" to 6.7" Displays**: Canvas board resizes dynamically maintaining exact 1:1 aspect ratio with no board clipping or overflow.
