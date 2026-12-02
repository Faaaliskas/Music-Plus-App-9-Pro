package com.falisk.musicplus;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class ThreeDotsButtonView extends View {
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ThreeDotsButtonView(Context context) {
        super(context);
        init();
    }

    public ThreeDotsButtonView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setClickable(true);
        setFocusable(true);
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setColor(0xFF332D41);
        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(0xFFEADDFF);
    }

    public void setColors(int bgColor, int dotColor) {
        bgPaint.setColor(bgColor);
        dotPaint.setColor(dotColor);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float d = getResources().getDisplayMetrics().density;
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float r = Math.min(cx, cy);
        canvas.drawCircle(cx, cy, r, bgPaint);

        float dotR = 2.0f * d;
        float step = 5.5f * d;
        canvas.drawCircle(cx, cy - step, dotR, dotPaint);
        canvas.drawCircle(cx, cy, dotR, dotPaint);
        canvas.drawCircle(cx, cy + step, dotR, dotPaint);
    }
}
