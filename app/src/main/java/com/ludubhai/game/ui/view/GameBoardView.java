package com.ludubhai.game.ui.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import com.ludubhai.game.engine.GameEngine;
import com.ludubhai.game.model.Player;
import com.ludubhai.game.model.PlayerColor;
import com.ludubhai.game.model.Token;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map;

public class GameBoardView extends View {

    public interface OnTokenClickListener {
        void onTokenClick(Token token);
    }

    private GameEngine gameEngine;
    private OnTokenClickListener tokenClickListener;

    // Paints
    private Paint gridLinePaint;
    private Paint cellBgPaint;
    private Paint borderPaint;
    private Paint starPaint;
    private Paint tokenPaint;
    private Paint tokenStrokePaint;
    private Paint tokenShadowPaint;
    private Paint highlightPaint;
    private Paint textPaint;

    // Geometry
    private float cellSize;
    private float boardSize;
    private float tokenRadius;
    private float pulseRadiusScale = 1.0f;
    private ValueAnimator pulseAnimator;

    // Animation state
    private Token animatingToken;
    private PointF animatedTokenPos;

    // Celebration Confetti System
    private static class ConfettiParticle {
        float x, y, vx, vy, size, alpha = 255f, rotation, vr;
        int color;
    }
    private final List<ConfettiParticle> confettiParticles = new ArrayList<>();
    private boolean isCelebrating = false;

    // Coordinates cache for 52 main path steps & home stretches
    private final PointF[] mainPathCoords = new PointF[52];
    private final Map<PlayerColor, PointF[]> homeStretchCoords = new HashMap<>();
    private final Map<PlayerColor, PointF[]> homeBaseSlots = new HashMap<>();

    public GameBoardView(Context context) {
        super(context);
        init();
    }

    public GameBoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public GameBoardView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        gridLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridLinePaint.setColor(Color.parseColor("#CCCCCC"));
        gridLinePaint.setStyle(Paint.Style.STROKE);
        gridLinePaint.setStrokeWidth(2f);

        cellBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setColor(Color.parseColor("#3D355C"));
        borderPaint.setStyle(Paint.Style.STROKE);

        starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        starPaint.setColor(Color.parseColor("#FFB300"));
        starPaint.setStyle(Paint.Style.FILL);

        tokenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        tokenStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tokenStrokePaint.setStyle(Paint.Style.STROKE);
        tokenStrokePaint.setColor(Color.WHITE);
        tokenStrokePaint.setStrokeWidth(4f);

        tokenShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tokenShadowPaint.setColor(Color.parseColor("#50000000"));

        highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        highlightPaint.setStyle(Paint.Style.STROKE);
        highlightPaint.setColor(Color.parseColor("#FFD700"));
        highlightPaint.setStrokeWidth(8f);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);

        startPulseAnimation();
    }

    private void startPulseAnimation() {
        pulseAnimator = ValueAnimator.ofFloat(1.0f, 1.25f);
        pulseAnimator.setDuration(750);
        pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnimator.setRepeatMode(ValueAnimator.REVERSE);
        pulseAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        pulseAnimator.addUpdateListener(animation -> {
            pulseRadiusScale = (float) animation.getAnimatedValue();
            invalidate();
        });
        pulseAnimator.start();
    }

    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        invalidate();
    }

    public void setOnTokenClickListener(OnTokenClickListener listener) {
        this.tokenClickListener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        int size = Math.min(width, height);
        if (size == 0) size = 800; // Fallback
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        boardSize = Math.min(w, h);
        cellSize = boardSize / 15f;
        tokenRadius = cellSize * 0.38f;
        borderPaint.setStrokeWidth(cellSize * 0.2f);
        textPaint.setTextSize(cellSize * 0.4f);

        calculateBoardCoordinates();
    }

    private void calculateBoardCoordinates() {
        // Main 52-step path mapping (x, y in grid indices 0..14)
        int[][] pathGrid = {
            {1, 6}, {2, 6}, {3, 6}, {4, 6}, {5, 6}, {6, 5}, {6, 4}, {6, 3}, {6, 2}, {6, 1}, {6, 0}, {7, 0}, {8, 0}, // Red Start -> Green Entrance
            {8, 1}, {8, 2}, {8, 3}, {8, 4}, {8, 5}, {9, 6}, {10, 6}, {11, 6}, {12, 6}, {13, 6}, {14, 6}, {14, 7}, // Green Start -> Yellow Entrance
            {14, 8}, {13, 8}, {12, 8}, {11, 8}, {10, 8}, {9, 8}, {8, 9}, {8, 10}, {8, 11}, {8, 12}, {8, 13}, {8, 14}, {7, 14}, // Yellow Start -> Blue Entrance
            {6, 14}, {6, 13}, {6, 12}, {6, 11}, {6, 10}, {6, 9}, {5, 8}, {4, 8}, {3, 8}, {2, 8}, {1, 8}, {0, 8}, {0, 7}, {0, 6} // Blue Start -> Red Entrance
        };

        for (int i = 0; i < 52; i++) {
            mainPathCoords[i] = getCellCenter(pathGrid[i][0], pathGrid[i][1]);
        }

        // Home Stretches (5 steps leading to final goal center)
        // Red (row 7, cols 1..5)
        PointF[] redStretch = new PointF[5];
        for (int i = 0; i < 5; i++) redStretch[i] = getCellCenter(1 + i, 7);
        homeStretchCoords.put(PlayerColor.RED, redStretch);

        // Green (col 7, rows 1..5)
        PointF[] greenStretch = new PointF[5];
        for (int i = 0; i < 5; i++) greenStretch[i] = getCellCenter(7, 1 + i);
        homeStretchCoords.put(PlayerColor.GREEN, greenStretch);

        // Yellow (row 7, cols 13..9)
        PointF[] yellowStretch = new PointF[5];
        for (int i = 0; i < 5; i++) yellowStretch[i] = getCellCenter(13 - i, 7);
        homeStretchCoords.put(PlayerColor.YELLOW, yellowStretch);

        // Blue (col 7, rows 13..9)
        PointF[] blueStretch = new PointF[5];
        for (int i = 0; i < 5; i++) blueStretch[i] = getCellCenter(7, 13 - i);
        homeStretchCoords.put(PlayerColor.BLUE, blueStretch);

        // Home Base Slots
        homeBaseSlots.put(PlayerColor.RED, new PointF[]{
            getCellCenter(1.5f, 1.5f), getCellCenter(3.5f, 1.5f),
            getCellCenter(1.5f, 3.5f), getCellCenter(3.5f, 3.5f)
        });
        homeBaseSlots.put(PlayerColor.GREEN, new PointF[]{
            getCellCenter(10.5f, 1.5f), getCellCenter(12.5f, 1.5f),
            getCellCenter(10.5f, 3.5f), getCellCenter(12.5f, 3.5f)
        });
        homeBaseSlots.put(PlayerColor.YELLOW, new PointF[]{
            getCellCenter(10.5f, 10.5f), getCellCenter(12.5f, 10.5f),
            getCellCenter(10.5f, 12.5f), getCellCenter(12.5f, 12.5f)
        });
        homeBaseSlots.put(PlayerColor.BLUE, new PointF[]{
            getCellCenter(1.5f, 10.5f), getCellCenter(3.5f, 10.5f),
            getCellCenter(1.5f, 12.5f), getCellCenter(3.5f, 12.5f)
        });
    }

    private PointF getCellCenter(float gridX, float gridY) {
        return new PointF((gridX + 0.5f) * cellSize, (gridY + 0.5f) * cellSize);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        drawBoardBackground(canvas);
        drawHomeBases(canvas);
        drawPathCells(canvas);
        drawSafeStars(canvas);
        drawHomeCenter(canvas);
        drawTokens(canvas);
        drawCelebrationConfetti(canvas);
    }

    private void drawBoardBackground(Canvas canvas) {
        cellBgPaint.setColor(Color.parseColor("#FAF8FF"));
        canvas.drawRect(0, 0, boardSize, boardSize, cellBgPaint);
    }

    public void triggerVictoryCelebration() {
        confettiParticles.clear();
        isCelebrating = true;
        Random r = new Random();
        int[] colors = {Color.RED, Color.GREEN, Color.YELLOW, Color.BLUE, Color.parseColor("#FFD700"), Color.MAGENTA, Color.CYAN};

        float cx = boardSize / 2f;
        float cy = boardSize / 2f;

        for (int i = 0; i < 120; i++) {
            ConfettiParticle p = new ConfettiParticle();
            p.x = cx;
            p.y = cy;
            double angle = r.nextDouble() * Math.PI * 2;
            float speed = 8f + r.nextFloat() * 16f;
            p.vx = (float) (Math.cos(angle) * speed);
            p.vy = (float) (Math.sin(angle) * speed - 5f);
            p.color = colors[r.nextInt(colors.length)];
            p.size = 12f + r.nextFloat() * 14f;
            p.rotation = r.nextFloat() * 360f;
            p.vr = -12f + r.nextFloat() * 24f;
            confettiParticles.add(p);
        }
        invalidate();
    }

    private void drawCelebrationConfetti(Canvas canvas) {
        if (!isCelebrating || confettiParticles.isEmpty()) return;

        Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        List<ConfettiParticle> toRemove = new ArrayList<>();

        for (ConfettiParticle p : confettiParticles) {
            p.x += p.vx;
            p.y += p.vy;
            p.vy += 0.45f;
            p.rotation += p.vr;
            p.alpha -= 2.5f;

            if (p.alpha <= 0) {
                toRemove.add(p);
                continue;
            }

            particlePaint.setColor(p.color);
            particlePaint.setAlpha((int) Math.max(0, p.alpha));

            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.rotation);
            canvas.drawRect(-p.size / 2f, -p.size / 2f, p.size / 2f, p.size / 2f, particlePaint);
            canvas.restore();
        }

        confettiParticles.removeAll(toRemove);
        if (!confettiParticles.isEmpty()) {
            postInvalidateDelayed(16);
        } else {
            isCelebrating = false;
        }
    }

    private void drawHomeBases(Canvas canvas) {
        // Red Home Base (Top-Left 6x6)
        drawHomeQuadrant(canvas, 0, 0, PlayerColor.RED);
        // Green Home Base (Top-Right 6x6)
        drawHomeQuadrant(canvas, 9, 0, PlayerColor.GREEN);
        // Yellow Home Base (Bottom-Right 6x6)
        drawHomeQuadrant(canvas, 9, 9, PlayerColor.YELLOW);
        // Blue Home Base (Bottom-Left 6x6)
        drawHomeQuadrant(canvas, 0, 9, PlayerColor.BLUE);
    }

    private void drawHomeQuadrant(Canvas canvas, int gridX, int gridY, PlayerColor color) {
        float left = gridX * cellSize;
        float top = gridY * cellSize;
        float right = left + 6 * cellSize;
        float bottom = top + 6 * cellSize;

        // Outer colored box
        cellBgPaint.setColor(Color.parseColor(color.getColorHex()));
        canvas.drawRect(left, top, right, bottom, cellBgPaint);

        // Inner white slot box (4x4 cells offset by 1 cell)
        float innerLeft = left + cellSize;
        float innerTop = top + cellSize;
        float innerRight = right - cellSize;
        float innerBottom = bottom - cellSize;

        cellBgPaint.setColor(Color.WHITE);
        canvas.drawRect(innerLeft, innerTop, innerRight, innerBottom, cellBgPaint);

        // 4 token base slots
        cellBgPaint.setColor(Color.parseColor(color.getLightHex()));
        PointF[] slots = homeBaseSlots.get(color);
        if (slots != null) {
            for (PointF slot : slots) {
                canvas.drawCircle(slot.x, slot.y, cellSize * 0.7f, cellBgPaint);
            }
        }

        // Quadrant border
        canvas.drawRect(left, top, right, bottom, gridLinePaint);
    }

    private void drawPathCells(Canvas canvas) {
        // Draw 15x15 grid lines
        for (int i = 0; i <= 15; i++) {
            canvas.drawLine(i * cellSize, 0, i * cellSize, boardSize, gridLinePaint);
            canvas.drawLine(0, i * cellSize, boardSize, i * cellSize, gridLinePaint);
        }

        // Color Home Stretches
        colorPathCells(canvas, homeStretchCoords.get(PlayerColor.RED), PlayerColor.RED.getColorHex());
        colorPathCells(canvas, homeStretchCoords.get(PlayerColor.GREEN), PlayerColor.GREEN.getColorHex());
        colorPathCells(canvas, homeStretchCoords.get(PlayerColor.YELLOW), PlayerColor.YELLOW.getColorHex());
        colorPathCells(canvas, homeStretchCoords.get(PlayerColor.BLUE), PlayerColor.BLUE.getColorHex());

        // Color Starting Cells
        colorCell(canvas, 1, 6, PlayerColor.RED.getColorHex());
        colorCell(canvas, 8, 1, PlayerColor.GREEN.getColorHex());
        colorCell(canvas, 13, 8, PlayerColor.YELLOW.getColorHex());
        colorCell(canvas, 6, 13, PlayerColor.BLUE.getColorHex());
    }

    private void colorPathCells(Canvas canvas, PointF[] points, String hexColor) {
        if (points == null) return;
        cellBgPaint.setColor(Color.parseColor(hexColor));
        for (PointF p : points) {
            float left = p.x - cellSize / 2f;
            float top = p.y - cellSize / 2f;
            canvas.drawRect(left, top, left + cellSize, top + cellSize, cellBgPaint);
            canvas.drawRect(left, top, left + cellSize, top + cellSize, gridLinePaint);
        }
    }

    private void colorCell(Canvas canvas, int gridX, int gridY, String hexColor) {
        float left = gridX * cellSize;
        float top = gridY * cellSize;
        cellBgPaint.setColor(Color.parseColor(hexColor));
        canvas.drawRect(left, top, left + cellSize, top + cellSize, cellBgPaint);
        canvas.drawRect(left, top, left + cellSize, top + cellSize, gridLinePaint);
    }

    private void drawSafeStars(Canvas canvas) {
        int[][] starCells = {
            {1, 6}, {6, 2}, {8, 1}, {12, 6},
            {13, 8}, {8, 12}, {6, 13}, {2, 8}
        };

        for (int[] cell : starCells) {
            PointF center = getCellCenter(cell[0], cell[1]);
            drawStar(canvas, center.x, center.y, cellSize * 0.35f, starPaint);
        }
    }

    private void drawStar(Canvas canvas, float cx, float cy, float radius, Paint paint) {
        Path path = new Path();
        double angle = -Math.PI / 2;
        double step = Math.PI / 5;

        for (int i = 0; i < 10; i++) {
            float r = (i % 2 == 0) ? radius : radius * 0.45f;
            float x = (float) (cx + r * Math.cos(angle));
            float y = (float) (cy + r * Math.sin(angle));
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
            angle += step;
        }
        path.close();
        canvas.drawPath(path, paint);
    }

    private void drawHomeCenter(Canvas canvas) {
        float left = 6 * cellSize;
        float top = 6 * cellSize;
        float right = 9 * cellSize;
        float bottom = 9 * cellSize;
        float cx = 7.5f * cellSize;
        float cy = 7.5f * cellSize;

        // Red triangle (Left)
        Path redPath = new Path();
        redPath.moveTo(left, top);
        redPath.lineTo(cx, cy);
        redPath.lineTo(left, bottom);
        redPath.close();
        cellBgPaint.setColor(Color.parseColor(PlayerColor.RED.getColorHex()));
        canvas.drawPath(redPath, cellBgPaint);

        // Green triangle (Top)
        Path greenPath = new Path();
        greenPath.moveTo(left, top);
        greenPath.lineTo(cx, cy);
        greenPath.lineTo(right, top);
        greenPath.close();
        cellBgPaint.setColor(Color.parseColor(PlayerColor.GREEN.getColorHex()));
        canvas.drawPath(greenPath, cellBgPaint);

        // Yellow triangle (Right)
        Path yellowPath = new Path();
        yellowPath.moveTo(right, top);
        yellowPath.lineTo(cx, cy);
        yellowPath.lineTo(right, bottom);
        yellowPath.close();
        cellBgPaint.setColor(Color.parseColor(PlayerColor.YELLOW.getColorHex()));
        canvas.drawPath(yellowPath, cellBgPaint);

        // Blue triangle (Bottom)
        Path bluePath = new Path();
        bluePath.moveTo(left, bottom);
        bluePath.lineTo(cx, cy);
        bluePath.lineTo(right, bottom);
        bluePath.close();
        cellBgPaint.setColor(Color.parseColor(PlayerColor.BLUE.getColorHex()));
        canvas.drawPath(bluePath, cellBgPaint);

        // Center border box
        canvas.drawRect(left, top, right, bottom, gridLinePaint);

        // Golden Royal Crown Watermark at Central Home Goal
        drawCrownWatermark(canvas, cx, cy, cellSize * 1.3f);
    }

    private void drawCrownWatermark(Canvas canvas, float cx, float cy, float size) {
        float w = size;
        float h = size * 0.75f;
        float left = cx - w / 2f;
        float top = cy - h / 2f;
        float right = cx + w / 2f;
        float bottom = cy + h / 2f;

        Paint crownPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        crownPaint.setColor(Color.parseColor("#FFD700"));
        crownPaint.setAlpha(200); // Watermark translucency

        // Crown Main Body
        Path crownPath = new Path();
        crownPath.moveTo(left, bottom);
        crownPath.lineTo(left - w * 0.08f, top + h * 0.35f); // Left Peak
        crownPath.lineTo(cx - w * 0.22f, top + h * 0.55f); // Left Valley
        crownPath.lineTo(cx, top); // Center Main Peak
        crownPath.lineTo(cx + w * 0.22f, top + h * 0.55f); // Right Valley
        crownPath.lineTo(right + w * 0.08f, top + h * 0.35f); // Right Peak
        crownPath.lineTo(right, bottom);
        crownPath.close();

        canvas.drawPath(crownPath, crownPaint);

        // Crown Base Bar
        canvas.drawRect(left, bottom - h * 0.15f, right, bottom, crownPaint);

        // Crown Peak Jewel Orbs
        crownPaint.setColor(Color.WHITE);
        crownPaint.setAlpha(220);
        float orbR = w * 0.07f;
        canvas.drawCircle(left - w * 0.08f, top + h * 0.35f, orbR, crownPaint);
        canvas.drawCircle(cx, top, orbR * 1.2f, crownPaint);
        canvas.drawCircle(right + w * 0.08f, top + h * 0.35f, orbR, crownPaint);
    }

    private void drawTokens(Canvas canvas) {
        if (gameEngine == null) return;

        Map<String, List<Token>> cellTokenMap = new HashMap<>();

        for (Player player : gameEngine.getPlayers()) {
            if (!player.isActive()) continue;
            for (Token token : player.getTokens()) {
                PointF pos = getTokenPosition(player, token);
                String cellKey = ((int) pos.x) + "_" + ((int) pos.y);

                if (!cellTokenMap.containsKey(cellKey)) {
                    cellTokenMap.put(cellKey, new ArrayList<>());
                }
                cellTokenMap.get(cellKey).add(token);
            }
        }

        for (List<Token> tokensOnCell : cellTokenMap.values()) {
            int count = tokensOnCell.size();
            for (int i = 0; i < count; i++) {
                Token token = tokensOnCell.get(i);
                PointF basePos;

                if (token == animatingToken && animatedTokenPos != null) {
                    basePos = animatedTokenPos;
                } else {
                    basePos = getTokenPosition(token.getPlayerColor(), token);
                }

                float drawX = basePos.x;
                float drawY = basePos.y;

                if (count > 1 && !token.isInHomeBase() && token != animatingToken) {
                    float offset = (i - (count - 1) / 2.0f) * (cellSize * 0.18f);
                    drawX += offset;
                    drawY += offset;
                }

                drawSingleToken(canvas, token, drawX, drawY);
            }
        }
    }

    public void animateTokenStepByStep(Token token, PlayerColor color, int fromStep, int toStep, Runnable stepAudio, Runnable onComplete) {
        if (fromStep == toStep) {
            if (onComplete != null) onComplete.run();
            return;
        }

        List<PointF> waypoints = new ArrayList<>();
        int start = Math.max(0, fromStep);

        for (int step = start; step <= toStep; step++) {
            if (step >= 0 && step <= 50) {
                int mainIndex = (color.getStartStepIndex() + step) % 52;
                waypoints.add(mainPathCoords[mainIndex]);
            } else if (step >= 51 && step <= 55) {
                PointF[] stretch = homeStretchCoords.get(color);
                if (stretch != null) waypoints.add(stretch[step - 51]);
            } else if (step == 56) {
                PointF goal = new PointF(0, 0);
                switch (color) {
                    case RED: goal = getCellCenter(6.8f, 7.5f); break;
                    case GREEN: goal = getCellCenter(7.5f, 6.8f); break;
                    case YELLOW: goal = getCellCenter(8.2f, 7.5f); break;
                    case BLUE: goal = getCellCenter(7.5f, 8.2f); break;
                }
                waypoints.add(goal);
            }
        }

        if (waypoints.isEmpty()) {
            if (onComplete != null) onComplete.run();
            return;
        }

        animatingToken = token;
        int totalWaypoints = waypoints.size();
        long stepDuration = 110;

        ValueAnimator animator = ValueAnimator.ofFloat(0, totalWaypoints - 1);
        animator.setDuration((totalWaypoints - 1) * stepDuration);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());

        final int[] lastIndex = {-1};

        animator.addUpdateListener(animation -> {
            float val = (float) animation.getAnimatedValue();
            int currIndex = (int) val;
            int nextIndex = Math.min(currIndex + 1, totalWaypoints - 1);
            float fraction = val - currIndex;

            if (currIndex != lastIndex[0]) {
                lastIndex[0] = currIndex;
                if (stepAudio != null) stepAudio.run();
            }

            PointF p1 = waypoints.get(currIndex);
            PointF p2 = waypoints.get(nextIndex);

            animatedTokenPos = new PointF(
                p1.x + (p2.x - p1.x) * fraction,
                p1.y + (p2.y - p1.y) * fraction
            );
            invalidate();
        });

        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                animatingToken = null;
                animatedTokenPos = null;
                invalidate();
                if (onComplete != null) onComplete.run();
            }
        });

        animator.start();
    }

    private PointF getTokenPosition(Player player, Token token) {
        return getTokenPosition(player.getPlayerColor(), token);
    }

    private PointF getTokenPosition(PlayerColor color, Token token) {
        if (token.isInHomeBase()) {
            PointF[] slots = homeBaseSlots.get(color);
            return slots != null ? slots[token.getBaseSlotIndex()] : new PointF(0, 0);
        }

        int step = token.getStepPosition();
        if (step >= 0 && step <= 50) {
            int mainIndex = (color.getStartStepIndex() + step) % 52;
            return mainPathCoords[mainIndex];
        } else if (step >= 51 && step <= 55) {
            PointF[] stretch = homeStretchCoords.get(color);
            return stretch != null ? stretch[step - 51] : new PointF(0, 0);
        } else {
            // Finished in Home Goal
            switch (color) {
                case RED: return getCellCenter(6.8f, 7.5f);
                case GREEN: return getCellCenter(7.5f, 6.8f);
                case YELLOW: return getCellCenter(8.2f, 7.5f);
                case BLUE: return getCellCenter(7.5f, 8.2f);
            }
        }
        return new PointF(0, 0);
    }

    private void drawSingleToken(Canvas canvas, Token token, float cx, float cy) {
        float r = tokenRadius * 0.95f;

        // 1. Selectable Pulse Glow Halo
        if (token.isSelectable()) {
            canvas.drawCircle(cx, cy, r * pulseRadiusScale * 1.15f, highlightPaint);
        }

        // 2. Drop Shadow
        Path shadowPath = createGemPath(cx + 4f, cy + 6f, r);
        canvas.drawPath(shadowPath, tokenShadowPaint);

        // 3. Gem Base Body Polygon (8-sided Octagon Cut)
        Path gemPath = createGemPath(cx, cy, r);
        PlayerColor color = token.getPlayerColor();

        tokenPaint.setShader(new LinearGradient(
            cx - r, cy - r,
            cx + r, cy + r,
            Color.parseColor(color.getLightHex()),
            Color.parseColor(color.getColorHex()),
            Shader.TileMode.CLAMP
        ));
        canvas.drawPath(gemPath, tokenPaint);
        tokenPaint.setShader(null);

        // 4. Facet Lines & Glossy Top Facet
        drawGemFacets(canvas, cx, cy, r, color);

        // 5. Metallic Gold Border
        tokenStrokePaint.setColor(Color.parseColor("#FFD700"));
        tokenStrokePaint.setStrokeWidth(3.5f);
        canvas.drawPath(gemPath, tokenStrokePaint);
    }

    private Path createGemPath(float cx, float cy, float radius) {
        Path path = new Path();
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45 - 22.5);
            float x = (float) (cx + radius * Math.cos(angle));
            float y = (float) (cy + radius * Math.sin(angle));
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        return path;
    }

    private void drawGemFacets(Canvas canvas, float cx, float cy, float radius, PlayerColor color) {
        float innerR = radius * 0.52f;
        Path crownPath = createGemPath(cx, cy, innerR);

        // Inner Crown Facet Shader
        tokenPaint.setShader(new LinearGradient(
            cx - innerR, cy - innerR,
            cx + innerR, cy + innerR,
            Color.parseColor(color.getColorHex()),
            Color.parseColor(color.getDarkHex()),
            Shader.TileMode.CLAMP
        ));
        canvas.drawPath(crownPath, tokenPaint);
        tokenPaint.setShader(null);

        // Top Gloss Highlight Shine
        Path shinePath = new Path();
        double a1 = Math.toRadians(225 - 22.5);
        double a2 = Math.toRadians(270 - 22.5);
        double a3 = Math.toRadians(315 - 22.5);
        shinePath.moveTo(cx, cy);
        shinePath.lineTo((float) (cx + radius * Math.cos(a1)), (float) (cy + radius * Math.sin(a1)));
        shinePath.lineTo((float) (cx + radius * Math.cos(a2)), (float) (cy + radius * Math.sin(a2)));
        shinePath.lineTo((float) (cx + radius * Math.cos(a3)), (float) (cy + radius * Math.sin(a3)));
        shinePath.close();

        cellBgPaint.setColor(Color.parseColor("#80FFFFFF"));
        canvas.drawPath(shinePath, cellBgPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP && gameEngine != null) {
            float x = event.getX();
            float y = event.getY();

            Player current = gameEngine.getCurrentPlayer();
            if (current != null) {
                for (Token token : current.getTokens()) {
                    if (token.isSelectable()) {
                        PointF pos = getTokenPosition(current, token);
                        float dist = (float) Math.hypot(x - pos.x, y - pos.y);

                        if (dist <= cellSize * 0.8f) {
                            if (tokenClickListener != null) {
                                tokenClickListener.onTokenClick(token);
                            }
                            return true;
                        }
                    }
                }
            }
        }
        return true;
    }
}
