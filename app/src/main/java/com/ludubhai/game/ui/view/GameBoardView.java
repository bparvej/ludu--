package com.ludubhai.game.ui.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RadialGradient;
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
import com.ludubhai.game.theme.BoardTheme;
import com.ludubhai.game.theme.GameEffectsManager;
import com.ludubhai.game.theme.GameThemeManager;
import com.ludubhai.game.theme.TokenTheme;
import com.ludubhai.game.util.GamePreferences;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameBoardView extends View {

    public interface OnTokenClickListener {
        void onTokenClick(Token token);
    }

    private GameEngine gameEngine;
    private OnTokenClickListener tokenClickListener;
    private GamePreferences preferences;
    private GameEffectsManager effectsManager;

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
    private Token animatingCapturedToken;
    private PointF animatedCapturedTokenPos;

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
        preferences = new GamePreferences(getContext());
        effectsManager = new GameEffectsManager();

        gridLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridLinePaint.setStyle(Paint.Style.STROKE);
        gridLinePaint.setStrokeWidth(2f);

        cellBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);

        starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        starPaint.setStyle(Paint.Style.FILL);

        tokenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        tokenStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tokenStrokePaint.setStyle(Paint.Style.STROKE);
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
        if (size == 0) size = 800;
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
        int[][] pathGrid = {
            {1, 6}, {2, 6}, {3, 6}, {4, 6}, {5, 6}, {6, 5}, {6, 4}, {6, 3}, {6, 2}, {6, 1}, {6, 0}, {7, 0}, {8, 0},
            {8, 1}, {8, 2}, {8, 3}, {8, 4}, {8, 5}, {9, 6}, {10, 6}, {11, 6}, {12, 6}, {13, 6}, {14, 6}, {14, 7},
            {14, 8}, {13, 8}, {12, 8}, {11, 8}, {10, 8}, {9, 8}, {8, 9}, {8, 10}, {8, 11}, {8, 12}, {8, 13}, {8, 14}, {7, 14},
            {6, 14}, {6, 13}, {6, 12}, {6, 11}, {6, 10}, {6, 9}, {5, 8}, {4, 8}, {3, 8}, {2, 8}, {1, 8}, {0, 8}, {0, 7}, {0, 6}
        };

        for (int i = 0; i < 52; i++) {
            mainPathCoords[i] = getCellCenter(pathGrid[i][0], pathGrid[i][1]);
        }

        PointF[] redStretch = new PointF[5];
        for (int i = 0; i < 5; i++) redStretch[i] = getCellCenter(1 + i, 7);
        homeStretchCoords.put(PlayerColor.RED, redStretch);

        PointF[] greenStretch = new PointF[5];
        for (int i = 0; i < 5; i++) greenStretch[i] = getCellCenter(7, 1 + i);
        homeStretchCoords.put(PlayerColor.GREEN, greenStretch);

        PointF[] yellowStretch = new PointF[5];
        for (int i = 0; i < 5; i++) yellowStretch[i] = getCellCenter(13 - i, 7);
        homeStretchCoords.put(PlayerColor.YELLOW, yellowStretch);

        PointF[] blueStretch = new PointF[5];
        for (int i = 0; i < 5; i++) blueStretch[i] = getCellCenter(7, 13 - i);
        homeStretchCoords.put(PlayerColor.BLUE, blueStretch);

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

        BoardTheme boardTheme = GameThemeManager.getInstance(getContext()).getActiveBoardTheme();

        drawBoardBackground(canvas, boardTheme);
        drawHomeBases(canvas, boardTheme);
        drawPathCells(canvas, boardTheme);
        drawSafeStars(canvas, boardTheme);
        drawHomeCenter(canvas, boardTheme);
        drawTokens(canvas);

        if (preferences.isParticleEffectsEnabled()) {
            effectsManager.drawEffects(canvas);
            if (effectsManager.hasActiveEffects()) {
                postInvalidateOnAnimation();
            }
        }
    }

    private void drawBoardBackground(Canvas canvas, BoardTheme theme) {
        cellBgPaint.setColor(theme.getBoardBgColor());
        canvas.drawRect(0, 0, boardSize, boardSize, cellBgPaint);
    }

    public void triggerVictoryCelebration() {
        if (preferences.isParticleEffectsEnabled() && preferences.isVictoryAnimationEnabled()) {
            effectsManager.addVictoryConfetti(boardSize, boardSize);
            invalidate();
        }
    }

    public void triggerCaptureBurst(PointF pos) {
        if (preferences.isParticleEffectsEnabled()) {
            effectsManager.addCaptureBurst(pos);
            invalidate();
        }
    }

    public void triggerSafeSparkle(PointF pos) {
        if (preferences.isParticleEffectsEnabled()) {
            effectsManager.addSafeSparkle(pos);
            invalidate();
        }
    }

    public void triggerHomeFlare(PointF pos, int color) {
        if (preferences.isParticleEffectsEnabled()) {
            effectsManager.addHomeFlare(pos, color);
            invalidate();
        }
    }

    public void triggerCaptureEmoji(PointF pos) {
        if (preferences.isParticleEffectsEnabled()) {
            String[] sadEmojis = {"😭", "😢", "😭"};
            String chosenEmoji = sadEmojis[new java.util.Random().nextInt(sadEmojis.length)];
            effectsManager.addEmojiBurst(pos, chosenEmoji, cellSize);
            invalidate();
        }
    }

    public void triggerHomeEmoji(PointF pos) {
        if (preferences.isParticleEffectsEnabled()) {
            String[] happyEmojis = {"🥳", "🎉", "😄", "😁"};
            String chosenEmoji = happyEmojis[new java.util.Random().nextInt(happyEmojis.length)];
            effectsManager.addEmojiBurst(pos, chosenEmoji, cellSize);
            invalidate();
        }
    }

    public PointF getHomeGoalCoord(PlayerColor color) {
        if (color == null) return new PointF(boardSize / 2f, boardSize / 2f);
        switch (color) {
            case RED: return getCellCenter(6.8f, 7.5f);
            case GREEN: return getCellCenter(7.5f, 6.8f);
            case YELLOW: return getCellCenter(8.2f, 7.5f);
            case BLUE: return getCellCenter(7.5f, 8.2f);
            default: return getCellCenter(7.5f, 7.5f);
        }
    }

    private void drawHomeBases(Canvas canvas, BoardTheme theme) {
        drawHomeQuadrant(canvas, 0, 0, PlayerColor.RED, theme.getRedColor(), theme);
        drawHomeQuadrant(canvas, 9, 0, PlayerColor.GREEN, theme.getGreenColor(), theme);
        drawHomeQuadrant(canvas, 9, 9, PlayerColor.YELLOW, theme.getYellowColor(), theme);
        drawHomeQuadrant(canvas, 0, 9, PlayerColor.BLUE, theme.getBlueColor(), theme);
    }

    private void drawHomeQuadrant(Canvas canvas, int gridX, int gridY, PlayerColor color, int mainColor, BoardTheme theme) {
        float left = gridX * cellSize;
        float top = gridY * cellSize;
        float right = left + 6 * cellSize;
        float bottom = top + 6 * cellSize;

        RectF outerRect = new RectF(left + 2f, top + 2f, right - 2f, bottom - 2f);
        cellBgPaint.setColor(mainColor);
        canvas.drawRoundRect(outerRect, 24f, 24f, cellBgPaint);

        Paint strokeP = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokeP.setStyle(Paint.Style.STROKE);
        strokeP.setStrokeWidth(4f);
        switch (color) {
            case RED: strokeP.setColor(Color.parseColor("#9E1425")); break;
            case GREEN: strokeP.setColor(Color.parseColor("#0E6B31")); break;
            case YELLOW: strokeP.setColor(Color.parseColor("#B57A00")); break;
            case BLUE: strokeP.setColor(Color.parseColor("#0E4C96")); break;
        }
        canvas.drawRoundRect(outerRect, 24f, 24f, strokeP);

        float innerLeft = left + cellSize;
        float innerTop = top + cellSize;
        float innerRight = right - cellSize;
        float innerBottom = bottom - cellSize;

        RectF innerRect = new RectF(innerLeft, innerTop, innerRight, innerBottom);
        cellBgPaint.setColor(theme.getCellBgColor());
        canvas.drawRoundRect(innerRect, 32f, 32f, cellBgPaint);

        PointF[] slots = homeBaseSlots.get(color);
        if (slots != null) {
            Paint slotBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            slotBg.setColor(mainColor);
            slotBg.setAlpha(45);

            Paint slotStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            slotStroke.setStyle(Paint.Style.STROKE);
            slotStroke.setStrokeWidth(3.5f);
            slotStroke.setColor(mainColor);
            slotStroke.setAlpha(140);

            for (PointF slot : slots) {
                canvas.drawCircle(slot.x, slot.y, cellSize * 0.72f, slotBg);
                canvas.drawCircle(slot.x, slot.y, cellSize * 0.72f, slotStroke);
            }
        }
    }

    private void drawPathCells(Canvas canvas, BoardTheme theme) {
        gridLinePaint.setColor(theme.getGridLineColor());
        gridLinePaint.setStrokeWidth(2f);

        for (int row = 0; row < 15; row++) {
            for (int col = 0; col < 15; col++) {
                if ((row < 6 && col < 6) || (row < 6 && col > 8) || (row > 8 && col < 6) || (row > 8 && col > 8) || (row >= 6 && row <= 8 && col >= 6 && col <= 8)) {
                    continue;
                }
                float left = col * cellSize + 1f;
                float top = row * cellSize + 1f;
                float right = left + cellSize - 2f;
                float bottom = top + cellSize - 2f;
                RectF cellRect = new RectF(left, top, right, bottom);

                cellBgPaint.setColor(theme.getCellBgColor());
                canvas.drawRoundRect(cellRect, 8f, 8f, cellBgPaint);
                canvas.drawRoundRect(cellRect, 8f, 8f, gridLinePaint);
            }
        }

        colorPathCells(canvas, homeStretchCoords.get(PlayerColor.RED), theme.getRedPathColor(), theme);
        colorPathCells(canvas, homeStretchCoords.get(PlayerColor.GREEN), theme.getGreenPathColor(), theme);
        colorPathCells(canvas, homeStretchCoords.get(PlayerColor.YELLOW), theme.getYellowPathColor(), theme);
        colorPathCells(canvas, homeStretchCoords.get(PlayerColor.BLUE), theme.getBluePathColor(), theme);

        colorCell(canvas, 1, 6, theme.getRedColor(), theme);
        colorCell(canvas, 8, 1, theme.getGreenColor(), theme);
        colorCell(canvas, 13, 8, theme.getYellowColor(), theme);
        colorCell(canvas, 6, 13, theme.getBlueColor(), theme);
    }

    private void colorPathCells(Canvas canvas, PointF[] points, int color, BoardTheme theme) {
        if (points == null) return;
        cellBgPaint.setColor(color);
        for (PointF p : points) {
            float left = p.x - cellSize / 2f + 1f;
            float top = p.y - cellSize / 2f + 1f;
            float right = left + cellSize - 2f;
            float bottom = top + cellSize - 2f;
            RectF cellRect = new RectF(left, top, right, bottom);
            canvas.drawRoundRect(cellRect, 8f, 8f, cellBgPaint);
            canvas.drawRoundRect(cellRect, 8f, 8f, gridLinePaint);
        }
    }

    private void colorCell(Canvas canvas, int gridX, int gridY, int color, BoardTheme theme) {
        float left = gridX * cellSize + 1f;
        float top = gridY * cellSize + 1f;
        float right = left + cellSize - 2f;
        float bottom = top + cellSize - 2f;
        RectF cellRect = new RectF(left, top, right, bottom);
        cellBgPaint.setColor(color);
        canvas.drawRoundRect(cellRect, 8f, 8f, cellBgPaint);
        canvas.drawRect(left, top, left + cellSize, top + cellSize, gridLinePaint);
    }

    private void drawSafeStars(Canvas canvas, BoardTheme theme) {
        starPaint.setColor(theme.getStarColor());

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

    private void drawHomeCenter(Canvas canvas, BoardTheme theme) {
        float left = 6 * cellSize;
        float top = 6 * cellSize;
        float right = 9 * cellSize;
        float bottom = 9 * cellSize;
        float cx = 7.5f * cellSize;
        float cy = 7.5f * cellSize;

        Path redPath = new Path();
        redPath.moveTo(left, top);
        redPath.lineTo(cx, cy);
        redPath.lineTo(left, bottom);
        redPath.close();
        cellBgPaint.setColor(theme.getRedColor());
        canvas.drawPath(redPath, cellBgPaint);

        Path greenPath = new Path();
        greenPath.moveTo(left, top);
        greenPath.lineTo(cx, cy);
        greenPath.lineTo(right, top);
        greenPath.close();
        cellBgPaint.setColor(theme.getGreenColor());
        canvas.drawPath(greenPath, cellBgPaint);

        Path yellowPath = new Path();
        yellowPath.moveTo(right, top);
        yellowPath.lineTo(cx, cy);
        yellowPath.lineTo(right, bottom);
        yellowPath.close();
        cellBgPaint.setColor(theme.getYellowColor());
        canvas.drawPath(yellowPath, cellBgPaint);

        Path bluePath = new Path();
        bluePath.moveTo(left, bottom);
        bluePath.lineTo(cx, cy);
        bluePath.lineTo(right, bottom);
        bluePath.close();
        cellBgPaint.setColor(theme.getBlueColor());
        canvas.drawPath(bluePath, cellBgPaint);

        canvas.drawRect(left, top, right, bottom, gridLinePaint);
        drawCrownWatermark(canvas, cx, cy, cellSize * 1.3f, theme.getCrownColor());
    }

    private void drawCrownWatermark(Canvas canvas, float cx, float cy, float size, int crownColor) {
        float w = size;
        float h = size * 0.75f;
        float left = cx - w / 2f;
        float top = cy - h / 2f;
        float right = cx + w / 2f;
        float bottom = cy + h / 2f;

        Paint crownPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        crownPaint.setColor(crownColor);
        crownPaint.setAlpha(200);

        Path crownPath = new Path();
        crownPath.moveTo(left, bottom);
        crownPath.lineTo(left - w * 0.08f, top + h * 0.35f);
        crownPath.lineTo(cx - w * 0.22f, top + h * 0.55f);
        crownPath.lineTo(cx, top);
        crownPath.lineTo(cx + w * 0.22f, top + h * 0.55f);
        crownPath.lineTo(right + w * 0.08f, top + h * 0.35f);
        crownPath.lineTo(right, bottom);
        crownPath.close();

        canvas.drawPath(crownPath, crownPaint);
        canvas.drawRect(left, bottom - h * 0.15f, right, bottom, crownPaint);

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
                } else if (token == animatingCapturedToken && animatedCapturedTokenPos != null) {
                    basePos = animatedCapturedTokenPos;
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
        long stepDuration = preferences.getMovementStepDuration();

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
                if (preferences.isParticleEffectsEnabled() && animatedTokenPos != null) {
                    effectsManager.addStepTrail(animatedTokenPos, Color.parseColor(color.getColorHex()));
                }
            }

            PointF p1 = waypoints.get(currIndex);
            PointF p2 = waypoints.get(nextIndex);

            // Parabolic Jump Elevation Curve
            float arcHeight = cellSize * 0.45f;
            float jumpElevation = arcHeight * (float) Math.sin(fraction * Math.PI);

            animatedTokenPos = new PointF(
                p1.x + (p2.x - p1.x) * fraction,
                p1.y + (p2.y - p1.y) * fraction - jumpElevation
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

    public void animateCapturedTokenReturn(Token capturedToken, PointF startPos, Runnable audio, Runnable onComplete) {
        if (capturedToken == null || startPos == null) {
            if (onComplete != null) onComplete.run();
            return;
        }

        PointF targetPos = getTokenPosition(capturedToken.getPlayerColor(), capturedToken);

        animatingCapturedToken = capturedToken;
        animatedCapturedTokenPos = new PointF(startPos.x, startPos.y);

        if (audio != null) audio.run();
        triggerCaptureBurst(startPos);
        triggerCaptureEmoji(startPos);

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(500);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());

        animator.addUpdateListener(animation -> {
            float fraction = animation.getAnimatedFraction();
            animatedCapturedTokenPos = new PointF(
                startPos.x + (targetPos.x - startPos.x) * fraction,
                startPos.y + (targetPos.y - startPos.y) * fraction
            );
            if (preferences.isParticleEffectsEnabled()) {
                effectsManager.addStepTrail(animatedCapturedTokenPos, Color.parseColor(capturedToken.getPlayerColor().getColorHex()));
            }
            invalidate();
        });

        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                animatingCapturedToken = null;
                animatedCapturedTokenPos = null;
                invalidate();
                if (onComplete != null) onComplete.run();
            }
        });

        animator.start();
    }

    public PointF getMainPathCoord(PlayerColor color, int stepPosition) {
        if (stepPosition >= 0 && stepPosition <= 50) {
            int mainIndex = (color.getStartStepIndex() + stepPosition) % 52;
            return mainPathCoords[mainIndex];
        }
        return new PointF(boardSize / 2f, boardSize / 2f);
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
        PlayerColor color = token.getPlayerColor();
        TokenTheme tokenTheme = GameThemeManager.getInstance(getContext()).getActiveTokenTheme();

        if (token.isSelectable()) {
            int tokenHexColor = Color.parseColor(color.getColorHex());
            int lightHexColor = Color.parseColor(color.getLightHex());

            highlightPaint.setStrokeWidth(10f);
            highlightPaint.setColor(lightHexColor);
            highlightPaint.setAlpha(150);
            canvas.drawCircle(cx, cy, r * pulseRadiusScale * 1.25f, highlightPaint);

            highlightPaint.setStrokeWidth(6f);
            highlightPaint.setColor(tokenHexColor);
            highlightPaint.setAlpha(255);
            canvas.drawCircle(cx, cy, r * pulseRadiusScale * 1.15f, highlightPaint);
        }

        Path shadowPath = createGemPath(cx + 4f, cy + 6f, r);
        canvas.drawPath(shadowPath, tokenShadowPaint);

        if (tokenTheme.getStyle() == TokenTheme.Style.FACETED_GEM) {
            drawFacetedGemToken(canvas, color, cx, cy, r, tokenTheme);
        } else if (tokenTheme.getStyle() == TokenTheme.Style.CANDY_ROUND) {
            drawCandyRoundToken(canvas, color, cx, cy, r);
        } else if (tokenTheme.getStyle() == TokenTheme.Style.NEON_GLOW) {
            drawNeonGlowToken(canvas, color, cx, cy, r);
        } else if (tokenTheme.getStyle() == TokenTheme.Style.WOODEN_CARVED) {
            drawWoodenCarvedToken(canvas, color, cx, cy, r);
        } else if (tokenTheme.getStyle() == TokenTheme.Style.MARBLE_STONE) {
            drawMarbleStoneToken(canvas, color, cx, cy, r);
        } else {
            drawGlossyPawnToken(canvas, color, cx, cy, r);
        }
    }

    private void drawWoodenCarvedToken(Canvas canvas, PlayerColor color, float cx, float cy, float r) {
        tokenPaint.setShader(new LinearGradient(
            cx - r, cy - r, cx + r, cy + r,
            Color.parseColor("#8D6E63"), Color.parseColor("#3E2723"),
            Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, r, tokenPaint);
        tokenPaint.setShader(null);

        cellBgPaint.setColor(Color.parseColor(color.getColorHex()));
        canvas.drawCircle(cx, cy, r * 0.65f, cellBgPaint);

        tokenStrokePaint.setColor(Color.parseColor("#D7CCC8"));
        tokenStrokePaint.setStrokeWidth(3.5f);
        canvas.drawCircle(cx, cy, r, tokenStrokePaint);
    }

    private void drawMarbleStoneToken(Canvas canvas, PlayerColor color, float cx, float cy, float r) {
        tokenPaint.setShader(new LinearGradient(
            cx - r, cy - r, cx + r, cy + r,
            Color.parseColor("#FAFAFA"), Color.parseColor(color.getLightHex()),
            Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, r, tokenPaint);
        tokenPaint.setShader(null);

        cellBgPaint.setColor(Color.parseColor(color.getColorHex()));
        cellBgPaint.setAlpha(180);
        canvas.drawCircle(cx - r * 0.2f, cy - r * 0.2f, r * 0.5f, cellBgPaint);

        tokenStrokePaint.setColor(Color.parseColor("#BDBDBD"));
        tokenStrokePaint.setStrokeWidth(3f);
        canvas.drawCircle(cx, cy, r, tokenStrokePaint);
    }

    private void drawFacetedGemToken(Canvas canvas, PlayerColor color, float cx, float cy, float r, TokenTheme theme) {
        Path gemPath = createGemPath(cx, cy, r);

        tokenPaint.setShader(new LinearGradient(
            cx - r, cy - r, cx + r, cy + r,
            Color.parseColor(color.getLightHex()), Color.parseColor(color.getColorHex()),
            Shader.TileMode.CLAMP
        ));
        canvas.drawPath(gemPath, tokenPaint);
        tokenPaint.setShader(null);

        drawGemFacets(canvas, cx, cy, r, color);

        tokenStrokePaint.setColor(Color.parseColor("#FFD700"));
        tokenStrokePaint.setStrokeWidth(3.5f);
        canvas.drawPath(gemPath, tokenStrokePaint);
    }

    private void draw3DPawnToken(Canvas canvas, PlayerColor color, float cx, float cy, float r) {
        float scale = r / 45f;

        Paint shadowP = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowP.setColor(Color.parseColor("#47000000"));
        canvas.drawOval(cx - 33f * scale, cy + 15f * scale, cx + 33f * scale, cy + 39f * scale, shadowP);

        int lightColor = Color.parseColor(color.getLightHex());
        int mainColor = Color.parseColor(color.getColorHex());
        int darkColor = Color.parseColor(color.getDarkHex());

        RadialGradient grad = new RadialGradient(
            cx - 15f * scale, cy - 25f * scale, r * 1.5f,
            new int[]{Color.WHITE, lightColor, mainColor, darkColor},
            new float[]{0.0f, 0.25f, 0.70f, 1.0f},
            Shader.TileMode.CLAMP
        );

        Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyPaint.setShader(grad);

        Paint strokeP = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokeP.setStyle(Paint.Style.STROKE);
        strokeP.setColor(Color.WHITE);
        strokeP.setStrokeWidth(4f * scale);

        Path bodyPath = new Path();
        bodyPath.moveTo(cx - 30f * scale, cy + 22f * scale);
        bodyPath.cubicTo(cx - 30f * scale, cy + 8f * scale, cx - 15f * scale, cy + 6f * scale, cx - 10f * scale, cy - 10f * scale);
        bodyPath.lineTo(cx + 10f * scale, cy - 10f * scale);
        bodyPath.cubicTo(cx + 15f * scale, cy + 6f * scale, cx + 30f * scale, cy + 8f * scale, cx + 30f * scale, cy + 22f * scale);
        bodyPath.cubicTo(cx + 30f * scale, cy + 37f * scale, cx - 30f * scale, cy + 37f * scale, cx - 30f * scale, cy + 22f * scale);
        bodyPath.close();

        canvas.drawPath(bodyPath, bodyPaint);
        canvas.drawPath(bodyPath, strokeP);

        float headR = 21f * scale;
        float headCy = cy - 20f * scale;
        canvas.drawCircle(cx, headCy, headR, bodyPaint);
        canvas.drawCircle(cx, headCy, headR, strokeP);

        Paint shineP = new Paint(Paint.ANTI_ALIAS_FLAG);
        shineP.setColor(Color.WHITE);
        shineP.setAlpha(215);
        canvas.drawOval(cx - 13f * scale, headCy - 12f * scale, cx - 1f * scale, headCy - 4f * scale, shineP);
    }

    private void drawGlossyPawnToken(Canvas canvas, PlayerColor color, float cx, float cy, float r) {
        draw3DPawnToken(canvas, color, cx, cy, r);
    }

    private void drawCandyRoundToken(Canvas canvas, PlayerColor color, float cx, float cy, float r) {
        draw3DPawnToken(canvas, color, cx, cy, r);
    }

    private void drawNeonGlowToken(Canvas canvas, PlayerColor color, float cx, float cy, float r) {
        cellBgPaint.setColor(Color.parseColor(color.getLightHex()));
        canvas.drawCircle(cx, cy, r * 1.15f, cellBgPaint);

        tokenPaint.setColor(Color.parseColor("#121420"));
        canvas.drawCircle(cx, cy, r, tokenPaint);

        tokenStrokePaint.setColor(Color.parseColor(color.getColorHex()));
        tokenStrokePaint.setStrokeWidth(5f);
        canvas.drawCircle(cx, cy, r, tokenStrokePaint);

        canvas.drawCircle(cx, cy, r * 0.4f, tokenStrokePaint);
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

        tokenPaint.setShader(new LinearGradient(
            cx - innerR, cy - innerR, cx + innerR, cy + innerR,
            Color.parseColor(color.getColorHex()), Color.parseColor(color.getDarkHex()),
            Shader.TileMode.CLAMP
        ));
        canvas.drawPath(crownPath, tokenPaint);
        tokenPaint.setShader(null);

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

    private int adjustAlpha(int color, float factor) {
        int alpha = Math.round(Color.alpha(color) * factor);
        int red = Color.red(color);
        int green = Color.green(color);
        int blue = Color.blue(color);
        return Color.argb(alpha, red, green, blue);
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
