package com.example.kai;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class SleepChartView extends View {

    private final Paint barPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint todayPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);

    private Map<String, Float> data = new HashMap<>(); // dateKey -> hours
    private int startDay   = 1;
    private int endDay     = 15;
    private int currentDay = 1;
    private String currentMonth = "";
    private int currentYear = 0;

    private static final float MAX_HOURS = 14f;
    private static final int   Y_LABELS  = 7; // 0, 2, 4, 6, 8, 10, 12, 14

    public SleepChartView(Context context) {
        super(context);
        init();
    }

    public SleepChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint.setColor(Color.parseColor("#B39DDB"));
        barPaint.setStyle(Paint.Style.FILL);

        axisPaint.setColor(Color.parseColor("#E0E0F0"));
        axisPaint.setStrokeWidth(dp(1));
        axisPaint.setStyle(Paint.Style.STROKE);

        labelPaint.setColor(Color.parseColor("#9090C0"));
        labelPaint.setTextSize(dp(10));
        labelPaint.setAntiAlias(true);

        todayPaint.setColor(Color.parseColor("#7E57C2"));
        todayPaint.setStyle(Paint.Style.FILL);

        gridPaint.setColor(Color.parseColor("#F0F0FF"));
        gridPaint.setStrokeWidth(dp(1));
        gridPaint.setStyle(Paint.Style.STROKE);

        // Init with current month's second half
        Calendar cal = Calendar.getInstance();
        currentDay   = cal.get(Calendar.DAY_OF_MONTH);
        currentMonth = String.format("%02d", cal.get(Calendar.MONTH) + 1);
        currentYear  = cal.get(Calendar.YEAR);
        int maxDay   = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        if (currentDay <= 15) {
            startDay = 1;
            endDay   = 15;
        } else {
            startDay = 16;
            endDay   = maxDay;
        }
    }

    public void setData(Map<String, Float> data) {
        this.data = data;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();
        float paddingLeft  = dp(36);
        float paddingBottom= dp(28);
        float paddingTop   = dp(16);
        float paddingRight = dp(8);

        float chartW = w - paddingLeft - paddingRight;
        float chartH = h - paddingBottom - paddingTop;

        // Draw horizontal grid lines
        for (int i = 0; i <= 7; i++) {
            float hours = i * 2;
            float y = paddingTop + chartH - (chartH * hours / MAX_HOURS);
            canvas.drawLine(paddingLeft, y, w - paddingRight, y, gridPaint);

            // Y labels
            String label = String.valueOf((int) hours);
            canvas.drawText(label, dp(4), y + dp(4), labelPaint);
        }

        // Draw X axis
        canvas.drawLine(paddingLeft, h - paddingBottom,
                w - paddingRight, h - paddingBottom, axisPaint);

        // Draw bars
        int numDays = endDay - startDay + 1;
        float barAreaW = chartW / numDays;
        float barW = barAreaW * 0.5f;

        for (int day = startDay; day <= endDay; day++) {
            String key = String.format("%d-%s-%02d", currentYear, currentMonth, day);
            float hours = data.containsKey(key) ? data.get(key) : 0f;

            int i = day - startDay;
            float centerX = paddingLeft + i * barAreaW + barAreaW / 2f;
            float barH = chartH * Math.min(hours, MAX_HOURS) / MAX_HOURS;
            float left  = centerX - barW / 2f;
            float right = centerX + barW / 2f;
            float top   = paddingTop + chartH - barH;
            float bottom= paddingTop + chartH;

            if (hours > 0) {
                RectF rect = new RectF(left, top, right, bottom);
                int radius  = (int) dp(6);
                if (day == currentDay) {
                    barPaint.setColor(Color.parseColor("#7E57C2"));
                } else {
                    barPaint.setColor(Color.parseColor("#B39DDB"));
                }
                canvas.drawRoundRect(rect, radius, radius, barPaint);
            }

            // X label — day number
            String dayLabel = String.valueOf(day);
            float labelW = labelPaint.measureText(dayLabel);

            if (day == currentDay) {
                // Draw circle behind today's label
                float cx = centerX;
                float cy = h - paddingBottom + dp(14);
                todayPaint.setColor(Color.parseColor("#7E57C2"));
                canvas.drawCircle(cx, cy, dp(11), todayPaint);
                labelPaint.setColor(Color.WHITE);
            } else {
                labelPaint.setColor(Color.parseColor("#9090C0"));
            }

            canvas.drawText(dayLabel,
                    centerX - labelW / 2f,
                    h - paddingBottom + dp(20),
                    labelPaint);
        }
    }

    private float dp(float value) {
        return value * getContext().getResources().getDisplayMetrics().density;
    }
}