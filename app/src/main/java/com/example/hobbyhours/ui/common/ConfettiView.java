package com.example.hobbyhours.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ConfettiView extends View {
    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private boolean isRunning = false;

    public ConfettiView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void start() {
        start(false);
    }

    public void start(boolean isGreater) {
        if (isRunning) return;
        isRunning = true;
        particles.clear();
        int count = isGreater ? 500 : 100;
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(isGreater));
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!isRunning) return;

        boolean allFinished = true;
        for (Particle p : particles) {
            p.update();
            p.draw(canvas);
            if (!p.isFinished()) {
                allFinished = false;
            }
        }

        if (allFinished) {
            isRunning = false;
        } else {
            postInvalidateOnAnimation();
        }
    }

    private class Particle {
        float x, y, vx, vy;
        int color;
        float size;
        Paint paint = new Paint();

        Particle(boolean isGreater) {
            x = getWidth() / 2f;
            y = isGreater ? getHeight() / 2f : 0; // Burst from middle for greater, fall from top for normal
            double angle = random.nextDouble() * 2 * Math.PI;
            double speed = random.nextDouble() * (isGreater ? 40 : 20) + 5;
            vx = (float) (Math.cos(angle) * speed);
            vy = (float) (Math.sin(angle) * speed);
            color = Color.rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256));
            size = random.nextFloat() * (isGreater ? 30 : 20) + 5;
            paint.setColor(color);
        }

        void update() {
            x += vx;
            y += vy;
            vy += 0.5f; // Gravity
        }

        void draw(Canvas canvas) {
            canvas.drawRect(x, y, x + size, y + size, paint);
        }

        boolean isFinished() {
            return y > getHeight();
        }
    }
}
