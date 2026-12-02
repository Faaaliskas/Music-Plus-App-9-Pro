package com.falisk.musicplus;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * Material 3 Expressive volume bar:
 * thick rounded fill capsule + gap + track with a dot at the right end.
 */
public class MaterialVolumeBarView extends View {
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float progress = 0.5f;

    public MaterialVolumeBarView(Context context) {
        super(context);
        init();
    }

    public MaterialVolumeBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setColor(0xFF332D41);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(0xFFD0BCFF);
        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(0xFFD0BCFF);
    }

    public void setColors(int trackColor, int fillColor) {
        bgPaint.setColor(trackColor);
        fillPaint.setColor(fillColor);
        dotPaint.setColor(fillColor);
        invalidate();
    }

    public void setProgress(float progress) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;

        float r = h / 2f;
        float gap = 5f * d;

        float fillW = (progress <= 0.01f) ? 0f : Math.max(h, w * progress);
        if (fillW > w) fillW = w;

        // 1. Inactive track on the right (with a gap after the fill capsule)
        float trackLeft = (fillW > 0f) ? (fillW + gap) : 0f;
        if (trackLeft < w - 2f * d) {
            rect.set(trackLeft, 0f, w, h);
            canvas.drawRoundRect(rect, r, r, bgPaint);
        }

        // 2. Active capsule on the left
        if (fillW > 0f) {
            rect.set(0f, 0f, fillW, h);
            canvas.drawRoundRect(rect, r, r, fillPaint);
        }

        // 3. Dot at the right end of the track (if fill hasn't reached the end)
        if (fillW < w - h * 0.6f) {
            canvas.drawCircle(w - r, h / 2f, 2.2f * d, dotPaint);
        }
    }
}
