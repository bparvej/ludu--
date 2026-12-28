package com.ludubhai.game.theme;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GameEffectsManager {

    public enum EffectType {
        TRAIL,
        CAPTURE_BURST,
        SAFE_SPARKLE,
        HOME_FLARE,
        CONFETTI
    }

    private static class Particle {
        float x, y, vx, vy, size, alpha = 255f, maxAlpha = 255f, rotation = 0f, vr = 0f;
        int color;
        EffectType type;
    }

    private static class EmojiParticle {
        float x, y, vy;
        float alpha = 255f;
        float scale = 0.4f;
        float baseSize;
        String emoji;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final List<EmojiParticle> emojiParticles = new ArrayList<>();
    private final Random random = new Random();
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emojiPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public void addStepTrail(PointF pos, int color) {
        for (int i = 0; i < 4; i++) {
            Particle p = new Particle();
            p.x = pos.x + (random.nextFloat() - 0.5f) * 12f;
            p.y = pos.y + (random.nextFloat() - 0.5f) * 12f;
            p.vx = (random.nextFloat() - 0.5f) * 3f;
            p.vy = (random.nextFloat() - 0.5f) * 3f;
            p.size = 6f + random.nextFloat() * 8f;
            p.color = color;
            p.type = EffectType.TRAIL;
            particles.add(p);
        }
    }

    public void addCaptureBurst(PointF pos) {
        int[] colors = {Color.RED, Color.YELLOW, Color.CYAN, Color.WHITE, Color.MAGENTA};
        for (int i = 0; i < 35; i++) {
            Particle p = new Particle();
            p.x = pos.x;
            p.y = pos.y;
            double angle = random.nextDouble() * Math.PI * 2;
            float speed = 6f + random.nextFloat() * 14f;
            p.vx = (float) (Math.cos(angle) * speed);
            p.vy = (float) (Math.sin(angle) * speed);
            p.size = 10f + random.nextFloat() * 12f;
            p.color = colors[random.nextInt(colors.length)];
            p.type = EffectType.CAPTURE_BURST;
            particles.add(p);
        }
    }

    public void addSafeSparkle(PointF pos) {
        for (int i = 0; i < 15; i++) {
            Particle p = new Particle();
            p.x = pos.x;
            p.y = pos.y;
            double angle = random.nextDouble() * Math.PI * 2;
            float speed = 2f + random.nextFloat() * 6f;
            p.vx = (float) (Math.cos(angle) * speed);
            p.vy = (float) (Math.sin(angle) * speed);
            p.size = 6f + random.nextFloat() * 8f;
            p.color = Color.parseColor("#FFD700");
            p.type = EffectType.SAFE_SPARKLE;
            particles.add(p);
        }
    }

    public void addHomeFlare(PointF pos, int color) {
        for (int i = 0; i < 25; i++) {
            Particle p = new Particle();
            p.x = pos.x;
            p.y = pos.y;
            double angle = random.nextDouble() * Math.PI * 2;
            float speed = 4f + random.nextFloat() * 10f;
            p.vx = (float) (Math.cos(angle) * speed);
            p.vy = (float) (Math.sin(angle) * speed);
            p.size = 8f + random.nextFloat() * 10f;
            p.color = color;
            p.type = EffectType.HOME_FLARE;
            particles.add(p);
        }
    }

    public void addVictoryConfetti(float width, float height) {
        int[] colors = {Color.RED, Color.GREEN, Color.YELLOW, Color.BLUE, Color.parseColor("#FFD700"), Color.MAGENTA, Color.CYAN};
        float cx = width / 2f;
        float cy = height / 2f;
        for (int i = 0; i < 100; i++) {
            Particle p = new Particle();
            p.x = cx;
            p.y = cy;
            double angle = random.nextDouble() * Math.PI * 2;
            float speed = 8f + random.nextFloat() * 16f;
            p.vx = (float) (Math.cos(angle) * speed);
            p.vy = (float) (Math.sin(angle) * speed - 6f);
            p.size = 12f + random.nextFloat() * 14f;
            p.color = colors[random.nextInt(colors.length)];
            p.rotation = random.nextFloat() * 360f;
            p.vr = -12f + random.nextFloat() * 24f;
            p.type = EffectType.CONFETTI;
            particles.add(p);
        }
    }

    public void addEmojiBurst(PointF pos, String emoji, float cellSize) {
        EmojiParticle ep = new EmojiParticle();
        ep.x = pos.x;
        ep.y = pos.y;
        ep.vy = -3.2f;
        ep.baseSize = Math.max(48f, cellSize * 1.1f);
        ep.emoji = emoji;
        emojiParticles.add(ep);
    }

    public void drawEffects(Canvas canvas) {
        if (!particles.isEmpty()) {
            Iterator<Particle> iterator = particles.iterator();
            while (iterator.hasNext()) {
                Particle p = iterator.next();
                p.x += p.vx;
                p.y += p.vy;

                if (p.type == EffectType.CONFETTI) {
                    p.vy += 0.45f; // Gravity
                    p.rotation += p.vr;
                    p.alpha -= 3f;
                } else if (p.type == EffectType.CAPTURE_BURST) {
                    p.vx *= 0.92f;
                    p.vy *= 0.92f;
                    p.alpha -= 10f;
                } else {
                    p.alpha -= 12f;
                }

                if (p.alpha <= 0) {
                    iterator.remove();
                    continue;
                }

                particlePaint.setColor(p.color);
                particlePaint.setAlpha((int) Math.max(0, p.alpha));

                if (p.type == EffectType.CONFETTI) {
                    canvas.save();
                    canvas.translate(p.x, p.y);
                    canvas.rotate(p.rotation);
                    canvas.drawRect(-p.size / 2f, -p.size / 2f, p.size / 2f, p.size / 2f, particlePaint);
                    canvas.restore();
                } else {
                    canvas.drawCircle(p.x, p.y, p.size / 2f, particlePaint);
                }
            }
        }

        if (!emojiParticles.isEmpty()) {
            Iterator<EmojiParticle> emojiIterator = emojiParticles.iterator();
            while (emojiIterator.hasNext()) {
                EmojiParticle ep = emojiIterator.next();
                ep.y += ep.vy;
                ep.vy *= 0.94f;

                if (ep.scale < 1.4f) {
                    ep.scale += 0.08f;
                } else {
                    ep.alpha -= 5.5f;
                }

                if (ep.alpha <= 0) {
                    emojiIterator.remove();
                    continue;
                }

                emojiPaint.setTextSize(ep.baseSize * ep.scale);
                emojiPaint.setTextAlign(Paint.Align.CENTER);
                emojiPaint.setAlpha((int) Math.max(0, ep.alpha));

                canvas.drawText(ep.emoji, ep.x, ep.y, emojiPaint);
            }
        }
    }

    public boolean hasActiveEffects() {
        return !particles.isEmpty() || !emojiParticles.isEmpty();
    }

    public void clear() {
        particles.clear();
        emojiParticles.clear();
    }
}
