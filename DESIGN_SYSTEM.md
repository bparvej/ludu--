# Design Language & System Guide — Ludu ভাই

> **Tagline**: "লুডু খেলি, খুশি থাকি" (Play Ludo, Stay Happy!)

This document defines the visual, structural, and component design language for **Ludu ভাই**. It serves as a single source of truth for UI consistency and future feature enhancements (such as Online Multiplayer, Custom Skins, Sound Packs, and Event Boards).

---

## 1. Visual Identity & Design Principles

### Core Principles
1. **Cultural Vibrancy & Familiarity**: Designed to evoke the authentic, warm feeling of South Asian tabletop gaming in Bangladesh & India.
2. **High Accessibility & Touch Ergonomics**: Large touch targets (minimum 48dp), clear contrast, and clear visual indicators for all age groups.
3. **Adaptive & Responsive Scaling**: Dynamic pixel-independent layout architecture guaranteeing seamless rendering on 4-inch to 6.7+ inch Android displays.
4. **Delightful Feedback**: Subtle visual pulsing, sound triggers, and haptic feedback on every dice roll, token move, and win.

---

## 2. Color Palette & Theming System

### Primary & Dark Gaming Palette
- **Background Main (`#1E1B2E`)**: Rich deep indigo-navy gaming canvas.
- **Card Background (`#2D2845`)**: Soft elevated container color.
- **Accent Gold (`#FFD700`)**: Highlight color for victories, buttons, and trophies.
- **Text Primary (`#FFFFFF`)**: Pure white for maximum contrast.
- **Text Secondary (`#B0AEC2`)**: Muted cool gray for subtitles and body captions.

### Ludo Quadrant & Token Palette
Each player color includes a base shade, dark shadow shade, light highlight shade, and path cell background shade:

| Quadrant | Base Hex | Dark Shadow | Light Highlight | Track Path BG |
| :--- | :--- | :--- | :--- | :--- |
| **RED** | `#E53935` | `#B71C1C` | `#FFCDD2` | `#FFEEEF` |
| **GREEN** | `#4CAF50` | `#1B5E20` | `#C8E6C9` | `#E8F5E9` |
| **YELLOW** | `#FBC02D` | `#F57F17` | `#FFF9C4` | `#FFFDE7` |
| **BLUE** | `#1E88E5` | `#0D47A1` | `#BBDEFB` | `#E3F2FD` |

---

## 3. Typography Rules

- **Headline / App Title**: Bold Sans-Serif / Android System Default Bold, 24sp - 32sp.
- **Subheaders**: Medium 16sp - 20sp.
- **Body & Button Labels**: Regular / Medium 14sp - 16sp.
- **Status Banners**: Bold 16sp - 18sp.
- **Unicode Bengali Support**: Fully compatible with standard Android Bengali glyph rendering engines (`SolaimanLipi` / system default UTF-8).

---

## 4. Component Standards

### A. Ludo Board View (`GameBoardView`)
- **Grid Layout**: 15x15 cell coordinate space.
- **Aspect Ratio**: Enforced 1:1 square `onMeasure`.
- **Corner Radii**: 16dp rounded corner outer container border with 3dp gold/purple stroke.
- **Token Stack Representation**: When 2 or more tokens occupy the same cell, draw stacked tokens with a quantitative counter badge (e.g. `x2`, `x3`).
- **Selectable Highlight**: Pulsing radial glow ring around movable tokens when dice value permits valid moves.

### B. Action Buttons
- **Primary CTA (Play/Roll)**: 24dp rounded corners with linear gradient and drop shadow.
- **Secondary Action (Settings/Rules)**: Soft indigo container with subtle stroke.
- **Disabled State**: 40% opacity overlay with non-clickable interaction lock.

### C. Dialogs & Modals
- **Victory Modal**: Center overlay with gold trim, rank table (1st, 2nd, 3rd), winner crown icon, and dual CTA buttons (`Play Again`, `Main Menu`).
- **Pause Modal**: Dark translucent dim background (`#80000000`) with quick resume/restart options.

---

## 5. Guidelines for Future Enhancements

1. **Custom Skins & Themes**:
   - Board skin definitions should extend `GameBoardView` paint properties (e.g., Wooden Board Theme, Neon Cyber Ludo, Marble Classic).
2. **Online Multiplayer**:
   - GameEngine state messages serialized to JSON payloads over WebSocket/Firebase RTDB.
3. **Sound Packs**:
   - Modular audio mappings in `SoundManager` allowing downloadable audio theme packs.
4. **AdMob Integration Expansion**:
   - `AdManager.java` provides centralized hook for Banner, Interstitial, and Rewarded Video ad placements.
