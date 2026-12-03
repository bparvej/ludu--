package com.ludubhai.game.ui.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import com.ludubhai.game.theme.DiceTheme;
import com.ludubhai.game.theme.GameThemeManager;

import java.util.Random;

public class DiceView extends View {

    private int diceValue = 1;
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF diceBounds = new RectF();
    private final Random random = new Random();

    // Idle & Rolling Animations
    private ValueAnimator idleAnimator;
    private ValueAnimator rollAnimator;
    private float pulseScale = 1.0f;
    private float rotationAngle = 0.0f;
    private boolean isRolling = false;

    public DiceView(Context context) {
        super(context);
        init();
    }

    public DiceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public DiceView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(6f);

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(12f);

        setupIdleAnimator();
    }

    private void setupIdleAnimator() {
        idleAnimator = ValueAnimator.ofFloat(1.0f, 1.10f);
        idleAnimator.setDuration(600);
        idleAnimator.setRepeatCount(ValueAnimator.INFINITE);
        idleAnimator.setRepeatMode(ValueAnimator.REVERSE);
        idleAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        idleAnimator.addUpdateListener(animation -> {
            pulseScale = (float) animation.getAnimatedValue();
            invalidate();
        });
    }

    public void setDiceValue(int value) {
        this.diceValue = Math.max(1, Math.min(6, value));
        invalidate();
    }

    public int getDiceValue() {
        return diceValue;
    }

    public void setIdleActive(boolean active) {
        if (isRolling) return;
        if (active) {
            if (!idleAnimator.isRunning()) idleAnimator.start();
        } else {
            if (idleAnimator.isRunning()) idleAnimator.cancel();
            pulseScale = 1.0f;
            invalidate();
        }
    }

    public void animateRoll(int finalValue, Runnable onComplete) {
        if (isRolling) return;
        isRolling = true;
        setIdleActive(false);

        rollAnimator = ValueAnimator.ofFloat(0f, 1f);
        rollAnimator.setDuration(550);
        rollAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

        rollAnimator.addUpdateListener(animation -> {
            float fraction = animation.getAnimatedFraction();
            rotationAngle = fraction * 360f;
            pulseScale = 1.0f + 0.18f * (float) Math.sin(fraction * Math.PI);
            diceValue = random.nextInt(6) + 1; // Shuffling dots
            invalidate();
        });

        rollAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isRolling = false;
                rotationAngle = 0f;
                pulseScale = 1.0f;
                diceValue = finalValue;
                invalidate();
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });

        rollAnimator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        int size = Math.min(width, height);
        if (size == 0) size = 120;
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        DiceTheme theme = GameThemeManager.getInstance(getContext()).getActiveDiceTheme();

        float w = getWidth();
        float h = getHeight();

        canvas.save();
        canvas.translate(w / 2f, h / 2f);
        canvas.scale(pulseScale, pulseScale);
        canvas.rotate(rotationAngle);
        canvas.translate(-w / 2f, -h / 2f);

        float margin = w * 0.08f;
        diceBounds.set(margin, margin, w - margin, h - margin);

        // Shadow
        shadowPaint.setColor(theme.getShadowColor());
        canvas.drawRoundRect(diceBounds.left + 4f, diceBounds.top + 6f, diceBounds.right + 4f, diceBounds.bottom + 6f, 20f, 20f, shadowPaint);

        // Six Roll Celebration Glow
        if (diceValue == 6 && !isRolling) {
            glowPaint.setColor(theme.getGlowColor());
            glowPaint.setAlpha(180);
            canvas.drawRoundRect(diceBounds.left - 4f, diceBounds.top - 4f, diceBounds.right + 4f, diceBounds.bottom + 4f, 24f, 24f, glowPaint);
        }

        // Body
        bgPaint.setColor(theme.getBgColor());
        borderPaint.setColor(theme.getBorderColor());

        canvas.drawRoundRect(diceBounds, 20f, 20f, bgPaint);
        canvas.drawRoundRect(diceBounds, 20f, 20f, borderPaint);

        // Draw Pips
        drawPips(canvas, diceBounds, theme);

        canvas.restore();
    }

    private void drawPips(Canvas canvas, RectF bounds, DiceTheme theme) {
        float cx = bounds.centerX();
        float cy = bounds.centerY();
        float r = bounds.width() * 0.10f;
        float offset = bounds.width() * 0.25f;

        dotPaint.setColor(theme.getDotColor());

        switch (diceValue) {
            case 1:
                canvas.drawCircle(cx, cy, r * 1.3f, dotPaint);
                break;
            case 2:
                canvas.drawCircle(cx - offset, cy - offset, r, dotPaint);
                canvas.drawCircle(cx + offset, cy + offset, r, dotPaint);
                break;
            case 3:
                canvas.drawCircle(cx - offset, cy - offset, r, dotPaint);
                canvas.drawCircle(cx, cy, r, dotPaint);
                canvas.drawCircle(cx + offset, cy + offset, r, dotPaint);
                break;
            case 4:
                canvas.drawCircle(cx - offset, cy - offset, r, dotPaint);
                canvas.drawCircle(cx + offset, cy - offset, r, dotPaint);
                canvas.drawCircle(cx - offset, cy + offset, r, dotPaint);
                canvas.drawCircle(cx + offset, cy + offset, r, dotPaint);
                break;
            case 5:
                canvas.drawCircle(cx - offset, cy - offset, r, dotPaint);
                canvas.drawCircle(cx + offset, cy - offset, r, dotPaint);
                canvas.drawCircle(cx, cy, r, dotPaint);
                canvas.drawCircle(cx - offset, cy + offset, r, dotPaint);
                canvas.drawCircle(cx + offset, cy + offset, r, dotPaint);
                break;
            case 6:
                canvas.drawCircle(cx - offset, cy - offset, r, dotPaint);
                canvas.drawCircle(cx + offset, cy - offset, r, dotPaint);
                canvas.drawCircle(cx - offset, cy, r, dotPaint);
                canvas.drawCircle(cx + offset, cy, r, dotPaint);
                canvas.drawCircle(cx - offset, cy + offset, r, dotPaint);
                canvas.drawCircle(cx + offset, cy + offset, r, dotPaint);
                break;
        }
    }
}
