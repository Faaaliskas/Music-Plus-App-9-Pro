package com.falisk.musicplus;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

/**
 * Material 3 Expressive switch with animated thumb size, position, and color.
 */
public class Material3SwitchView extends View {
    public interface OnCheckedChangeListener {
        void onCheckedChanged(Material3SwitchView view, boolean isChecked);
    }

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();
    private final ArgbEvaluator argbEvaluator = new ArgbEvaluator();

    private boolean checked = false;
    private float animFraction = 0f; // 0 = off, 1 = on
    private ValueAnimator animator = null;
    private OnCheckedChangeListener listener = null;

    private int accentColor = 0xFFD0BCFF;
    private int onAccentColor = 0xFF381E72;
    private int trackOffColor = 0xFF332D41;
    private int outlineOffColor = 0xFFCAC4D0;

    public Material3SwitchView(Context context) {
        super(context);
        init();
    }

    public Material3SwitchView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setClickable(true);
        setFocusable(true);
        trackPaint.setStyle(Paint.Style.FILL);
        outlinePaint.setStyle(Paint.Style.STROKE);
        thumbPaint.setStyle(Paint.Style.FILL);

        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                setChecked(!checked, true);
            }
        });
    }

    public void setColors(int accent, int onAccent, int trackOff, int outlineOff) {
        this.accentColor = accent;
        this.onAccentColor = onAccent;
        this.trackOffColor = trackOff;
        this.outlineOffColor = outlineOff;
        invalidate();
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.listener = listener;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean isChecked) {
        setChecked(isChecked, false);
    }

    public void setChecked(boolean isChecked, boolean notify) {
        if (this.checked == isChecked) {
            if (animator == null || !animator.isRunning()) {
                animFraction = isChecked ? 1f : 0f;
                invalidate();
            }
            return;
        }
        this.checked = isChecked;

        if (animator != null) animator.cancel();
        if (!isAttachedToWindow()) {
            animFraction = isChecked ? 1f : 0f;
            invalidate();
        } else {
            animator = ValueAnimator.ofFloat(animFraction, isChecked ? 1f : 0f);
            animator.setDuration(220);
            animator.setInterpolator(new AccelerateDecelerateInterpolator());
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    animFraction = (Float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            animator.start();
        }

        if (notify && listener != null) {
            listener.onCheckedChanged(this, checked);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (animator == null || !animator.isRunning()) {
            animFraction = checked ? 1f : 0f;
            invalidate();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        animFraction = checked ? 1f : 0f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;

        float strokeW = 2f * d;
        float halfStroke = strokeW / 2f;
        trackRect.set(halfStroke, halfStroke, w - halfStroke, h - halfStroke);
        float r = (h - strokeW) / 2f;

        int trackCol = (Integer) argbEvaluator.evaluate(animFraction, trackOffColor, accentColor);
        trackPaint.setColor(trackCol);
        canvas.drawRoundRect(trackRect, r, r, trackPaint);

        int outlineAlpha = Math.round(255f * (1f - animFraction));
        if (outlineAlpha > 2) {
            outlinePaint.setStrokeWidth(strokeW);
            outlinePaint.setColor((outlineOffColor & 0x00FFFFFF) | (outlineAlpha << 24));
            canvas.drawRoundRect(trackRect, r, r, outlinePaint);
        }

        float minRadius = 8f * d;
        float maxRadius = 12f * d;
        float thumbRadius = minRadius + (maxRadius - minRadius) * animFraction;

        float startX = h / 2f;
        float endX = w - h / 2f;
        float cx = startX + (endX - startX) * animFraction;
        float cy = h / 2f;

        int thumbCol = (Integer) argbEvaluator.evaluate(animFraction, outlineOffColor, onAccentColor);
        thumbPaint.setColor(thumbCol);
        canvas.drawCircle(cx, cy, thumbRadius, thumbPaint);
    }
}
