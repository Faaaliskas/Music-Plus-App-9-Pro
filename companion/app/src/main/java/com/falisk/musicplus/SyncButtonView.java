package com.falisk.musicplus;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class SyncButtonView extends View {
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcRect = new RectF();
    private final Path arrowPath = new Path();

    public SyncButtonView(Context context) {
        super(context);
        init();
    }

    public SyncButtonView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setClickable(true);
        setFocusable(true);
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setColor(0xFF332D41);
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
        iconPaint.setColor(0xFFEADDFF);
        arrowPaint.setStyle(Paint.Style.FILL);
        arrowPaint.setColor(0xFFEADDFF);
    }

    public void setColors(int bgColor, int fgColor) {
        bgPaint.setColor(bgColor);
        iconPaint.setColor(fgColor);
        arrowPaint.setColor(fgColor);
        invalidate();
    }

    private void drawArrowHead(Canvas canvas, float cx, float cy, float ir, double endDeg, float sz, boolean cw) {
        double rad = Math.toRadians(endDeg);
        float tipX = cx + (float) (ir * Math.cos(rad));
        float tipY = cy + (float) (ir * Math.sin(rad));
        // Tangent direction (clockwise = +90 deg)
        double tanRad = rad + (cw ? Math.PI / 2.0 : -Math.PI / 2.0);
        double backRad = tanRad + Math.PI;
        double normRad = rad;

        float headTipX = tipX + (float) (sz * 0.55 * Math.cos(tanRad));
        float headTipY = tipY + (float) (sz * 0.55 * Math.sin(tanRad));

        float baseX = tipX + (float) (sz * 0.65 * Math.cos(backRad));
        float baseY = tipY + (float) (sz * 0.65 * Math.sin(backRad));

        float p1x = baseX + (float) (sz * 0.85 * Math.cos(normRad));
        float p1y = baseY + (float) (sz * 0.85 * Math.sin(normRad));
        float p2x = baseX - (float) (sz * 0.85 * Math.cos(normRad));
        float p2y = baseY - (float) (sz * 0.85 * Math.sin(normRad));

        arrowPath.reset();
        arrowPath.moveTo(headTipX, headTipY);
        arrowPath.lineTo(p1x, p1y);
        arrowPath.lineTo(p2x, p2y);
        arrowPath.close();
        canvas.drawPath(arrowPath, arrowPaint);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float d = getResources().getDisplayMetrics().density;
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float r = Math.min(cx, cy);
        canvas.drawCircle(cx, cy, r, bgPaint);

        float ir = 8.5f * d;
        iconPaint.setStrokeWidth(2.1f * d);
        arcRect.set(cx - ir, cy - ir, cx + ir, cy + ir);

        // Symmetric two-arc Material Sync icon
        canvas.drawArc(arcRect, -155f, 125f, false, iconPaint);
        canvas.drawArc(arcRect, 25f, 125f, false, iconPaint);

        float sz = 4.2f * d;
        drawArrowHead(canvas, cx, cy, ir, -30.0, sz, true);
        drawArrowHead(canvas, cx, cy, ir, 150.0, sz, true);
    }
}
