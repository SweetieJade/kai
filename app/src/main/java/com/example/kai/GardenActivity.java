package com.example.kai;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GardenActivity extends AppCompatActivity {

    LinearLayout      gardenContainer;
    EmotionRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_garden);

        repo            = new EmotionRepository();
        gardenContainer = findViewById(R.id.gardenContainer);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        loadGarden();
    }

    private void loadGarden() {
        repo.loadPast3Months(new EmotionRepository.OnLoadListener() {
            @Override
            public void onLoaded(List<EmotionEntry> entries) {
                // Build a map: dateKey → best entry (mood > emotion)
                Map<String, EmotionEntry> dayMap = new HashMap<>();
                for (EmotionEntry e : entries) {
                    String key = e.getDateKey();
                    if (key == null) continue;
                    EmotionEntry existing = dayMap.get(key);
                    if (existing == null) {
                        dayMap.put(key, e);
                    } else if (EmotionEntry.TYPE_MOOD.equals(e.getType())) {
                        // Mood always wins
                        dayMap.put(key, e);
                    }
                }
                buildCalendar(dayMap);
            }

            @Override
            public void onError(Exception e) {
                buildCalendar(new HashMap<>());
            }
        });
    }

    private void buildCalendar(Map<String, EmotionEntry> dayMap) {
        gardenContainer.removeAllViews();

        SimpleDateFormat monthFmt = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        SimpleDateFormat keyFmt   = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        Calendar cal = Calendar.getInstance();
        // Start from 3 months ago
        cal.add(Calendar.MONTH, -2);
        cal.set(Calendar.DAY_OF_MONTH, 1);

        Calendar today = Calendar.getInstance();

        for (int m = 0; m < 3; m++) {
            // Month label
            TextView monthLabel = new TextView(this);
            monthLabel.setText(monthFmt.format(cal.getTime()));
            monthLabel.setTextSize(15);
            monthLabel.setTextColor(Color.parseColor("#3D2C2C"));
            monthLabel.setTypeface(android.graphics.Typeface.SERIF,
                    android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            mlp.setMargins(0, dp(16), 0, dp(8));
            monthLabel.setLayoutParams(mlp);
            gardenContainer.addView(monthLabel);

            // Day-of-week headers
            String[] days = {"S", "M", "T", "W", "T", "F", "S"};
            LinearLayout headerRow = new LinearLayout(this);
            headerRow.setOrientation(LinearLayout.HORIZONTAL);
            headerRow.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            for (String d : days) {
                TextView h = new TextView(this);
                h.setText(d);
                h.setTextSize(11);
                h.setTextColor(Color.parseColor("#C09090"));
                h.setGravity(Gravity.CENTER);
                h.setLayoutParams(new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                headerRow.addView(h);
            }
            gardenContainer.addView(headerRow);

            // Build weeks
            int daysInMonth  = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
            int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun

            List<String> cellKeys = new ArrayList<>();
            for (int blank = 0; blank < firstDayOfWeek; blank++) cellKeys.add(null);
            for (int d = 1; d <= daysInMonth; d++) {
                cal.set(Calendar.DAY_OF_MONTH, d);
                cellKeys.add(keyFmt.format(cal.getTime()));
            }

            // Pad to complete last week
            while (cellKeys.size() % 7 != 0) cellKeys.add(null);

            for (int row = 0; row < cellKeys.size() / 7; row++) {
                LinearLayout weekRow = new LinearLayout(this);
                weekRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams wrLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                wrLp.setMargins(0, dp(4), 0, dp(4));
                weekRow.setLayoutParams(wrLp);

                for (int col = 0; col < 7; col++) {
                    String key = cellKeys.get(row * 7 + col);
                    weekRow.addView(buildDayCell(key, dayMap, today, keyFmt));
                }
                gardenContainer.addView(weekRow);
            }

            // Advance to next month
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.add(Calendar.MONTH, 1);
        }
    }

    private android.view.View buildDayCell(String dateKey,
                                           Map<String, EmotionEntry> dayMap,
                                           Calendar today,
                                           SimpleDateFormat keyFmt) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(
                0, dp(52), 1f);
        cell.setLayoutParams(cellLp);

        if (dateKey == null) return cell; // blank

        // Day number
        String dayNum = dateKey.substring(8); // "dd" from "yyyy-MM-dd"
        if (dayNum.startsWith("0")) dayNum = dayNum.substring(1);

        EmotionEntry entry = dayMap.get(dateKey);

        // Is today?
        String todayKey = keyFmt.format(today.getTime());
        boolean isToday = dateKey.equals(todayKey);

        // Is future?
        boolean isFuture = dateKey.compareTo(todayKey) > 0;

        if (isFuture) {
            // Show empty future cell
            TextView num = new TextView(this);
            num.setText(dayNum);
            num.setTextSize(11);
            num.setTextColor(Color.parseColor("#E0CCCC"));
            num.setGravity(Gravity.CENTER);
            cell.addView(num);
            return cell;
        }

        // Build circle background
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);

        if (entry != null) {
            circle.setColor(Color.parseColor(EmotionEntry.colorFromLevel(entry.getLevel())));
            if (isToday) circle.setStroke(dp(2), Color.parseColor("#FFB3B3"));
        } else {
            circle.setColor(Color.parseColor("#F5EEEE"));
            if (isToday) circle.setStroke(dp(2), Color.parseColor("#FFB3B3"));
        }

        LinearLayout.LayoutParams circleLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        cell.setBackground(null);

        LinearLayout innerCircle = new LinearLayout(this);
        innerCircle.setOrientation(LinearLayout.VERTICAL);
        innerCircle.setGravity(Gravity.CENTER);
        innerCircle.setLayoutParams(circleLp);
        innerCircle.setBackground(circle);

        if (entry != null) {
            // Show flower emoji
            TextView flowerTv = new TextView(this);
            flowerTv.setText(EmotionEntry.emojiFromLevel(entry.getLevel()));
            flowerTv.setTextSize(14);
            flowerTv.setGravity(Gravity.CENTER);
            innerCircle.addView(flowerTv);
        } else {
            // Show day number
            TextView num = new TextView(this);
            num.setText(dayNum);
            num.setTextSize(11);
            num.setTextColor(isToday
                    ? Color.parseColor("#FFB3B3")
                    : Color.parseColor("#C09090"));
            num.setGravity(Gravity.CENTER);
            innerCircle.addView(num);
        }

        cell.addView(innerCircle);
        return cell;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}