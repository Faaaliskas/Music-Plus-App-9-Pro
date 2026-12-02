package com.falisk.musicplus;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

/**
 * Animated squiggly playback progress bar (Material 3 Expressive)
 * with smooth transition from wave to straight line on pause and an end dot.
 */
public class SquigglyProgressView extends View {
    private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wavePath = new Path();

    private float progress = 0f; // 0..1
    private boolean isPlaying = false;
    private float phase = 0f;
    private float ampFraction = 0f; // 0 = straight line, 1 = full wave
    private ValueAnimator ampAnimator = null;
    private boolean isAnimRunning = false;

    private final Runnable animRunnable = new Runnable() {
        @Override
        public void run() {
            if (isPlaying || ampFraction > 0.01f) {
                isAnimRunning = true;
                phase += 0.16f;
                if (phase > Math.PI * 2) phase -= (float) (Math.PI * 2);
                invalidate();
                postDelayed(this, 33);
            } else {
                isAnimRunning = false;
            }
        }
    };

    private void ensureAnimRunning() {
        if (!isAnimRunning && (isPlaying || ampFraction > 0.01f)) {
            isAnimRunning = true;
            removeCallbacks(animRunnable);
            post(animRunnable);
        }
    }

    public SquigglyProgressView(Context context) {
        super(context);
        init();
    }

    public SquigglyProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        float d = getResources().getDisplayMetrics().density;
        activePaint.setStyle(Paint.Style.STROKE);
        activePaint.setStrokeWidth(3.5f * d);
        activePaint.setStrokeCap(Paint.Cap.ROUND);
        activePaint.setStrokeJoin(Paint.Join.ROUND);
        activePaint.setColor(0xFFD0BCFF);

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(3.5f * d);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(0x4DFFFFFF);

        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(0xFFD0BCFF);
    }

    public void setAccentColor(int color) {
        activePaint.setColor(color);
        dotPaint.setColor(color);
        invalidate();
    }

    public void setTrackColor(int color) {
        trackPaint.setColor(color);
        invalidate();
    }

    public void setProgress(float progress) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        invalidate();
    }

    public void setPlaying(boolean playing) {
        if (this.isPlaying == playing) {
            if (playing) {
                if (ampFraction < 1f && (ampAnimator == null || !ampAnimator.isRunning())) {
                    ampFraction = 1f;
                }
                ensureAnimRunning();
            }
            return;
        }
        this.isPlaying = playing;

        if (ampAnimator != null) {
            ampAnimator.cancel();
        }
        ampAnimator = ValueAnimator.ofFloat(ampFraction, playing ? 1f : 0f);
        ampAnimator.setDuration(280);
        ampAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        ampAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                ampFraction = (Float) animation.getAnimatedValue();
                invalidate();
            }
        });
        ampAnimator.start();

        isAnimRunning = false;
        removeCallbacks(animRunnable);
        post(animRunnable);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ensureAnimRunning();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) {
            ensureAnimRunning();
        } else {
            isAnimRunning = false;
            removeCallbacks(animRunnable);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        isAnimRunning = false;
        removeCallbacks(animRunnable);
        if (ampAnimator != null) ampAnimator.cancel();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float d = getResources().getDisplayMetrics().density;
        float pad = 6f * d;
        float w = getWidth() - pad * 2f;
        if (w <= 0f) return;
        float cy = getHeight() / 2f;
        float activeEndX = pad + w * progress;
        float gap = 5f * d;

        // 1. Inactive straight line on the right + end dot
        float trackStartX = (progress > 0.005f) ? Math.min(pad + w, activeEndX + gap) : pad;
        if (trackStartX < pad + w - 2f * d) {
            canvas.drawLine(trackStartX, cy, pad + w, cy, trackPaint);
        }
        // Dot at the right end of the track (Material 3 Expressive style)
        canvas.drawCircle(pad + w, cy, 2.2f * d, dotPaint);

        // 2. Active line on the left (wave while playing, smoothly flattens on pause)
        if (activeEndX > pad + 1f * d) {
            float amp = 3.2f * d * ampFraction;
            if (amp <= 0.15f) {
                canvas.drawLine(pad, cy, activeEndX, cy, activePaint);
            } else {
                float waveLen = 24f * d;
                wavePath.reset();
                wavePath.moveTo(pad, cy + (float) Math.sin(phase) * amp);
                float step = 2f * d;
                for (float x = pad + step; x <= activeEndX; x += step) {
                    float angle = phase + ((x - pad) / waveLen) * (float) (Math.PI * 2);
                    wavePath.lineTo(x, cy + (float) Math.sin(angle) * amp);
                }
                canvas.drawPath(wavePath, activePaint);
            }
        }
    }
}
