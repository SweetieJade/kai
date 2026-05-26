package com.example.kai;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SleepActivity extends AppCompatActivity {

    private SleepChartView chartView;
    private TextView       monthLabel, avgLabel, weekAvgTv, weekQualityTv, goodNightMsg;
    private SleepRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sleep);

        repo = new SleepRepository();

        chartView     = findViewById(R.id.sleepChart);
        monthLabel    = findViewById(R.id.monthLabel);
        avgLabel      = findViewById(R.id.avgLabel);
        weekAvgTv     = findViewById(R.id.weekAvgTv);
        weekQualityTv = findViewById(R.id.weekQualityTv);
        goodNightMsg  = findViewById(R.id.goodNightMsg);

        goodNightMsg.setText(SleepRepository.randomGoodNightMessage());

        String month = new SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                .format(new Date());
        monthLabel.setText(month);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());
        findViewById(R.id.logSleepBtn).setOnClickListener(v -> showLogDialog());
        findViewById(R.id.helpBtn).setOnClickListener(v -> showGuide());

        if (!GuideManager.hasSeenGuide(this, "sleep")) {
            chartView.postDelayed(this::showGuide, 500);
        }

        loadData();
    }

    private void loadData() {
        repo.loadAll(new SleepRepository.OnLoadListener() {
            @Override
            public void onLoaded(List<SleepEntry> entries) {
                Map<String, Float> chartData = new HashMap<>();
                final float[] weekTotal   = {0f};
                final int[]   weekCount   = {0};
                final float[] weekQuality = {0f};

                Calendar weekAgo = Calendar.getInstance();
                weekAgo.add(Calendar.DAY_OF_YEAR, -7);

                for (SleepEntry e : entries) {
                    if (e.getDateKey() != null) {
                        chartData.put(e.getDateKey(), e.getHours());
                    }
                    if (e.getTimestamp() != null &&
                            e.getTimestamp().toDate().after(weekAgo.getTime())) {
                        weekTotal[0]   += e.getHours();
                        weekQuality[0] += e.getQuality();
                        weekCount[0]++;
                    }
                }

                runOnUiThread(() -> {
                    chartView.setData(chartData);
                    if (weekCount[0] > 0) {
                        float avg = weekTotal[0] / weekCount[0];
                        float q   = weekQuality[0] / weekCount[0];
                        weekAvgTv.setText(String.format(Locale.getDefault(), "%.1f hrs", avg));
                        weekQualityTv.setText(SleepEntry.qualityLabel(Math.round(q)));
                        avgLabel.setText(String.format(Locale.getDefault(),
                                "avg %.1f hrs this week", avg));
                    } else {
                        weekAvgTv.setText("— hrs");
                        weekQualityTv.setText("no data yet");
                        avgLabel.setText("log your first sleep 🌙");
                    }
                });
            }
            @Override public void onError(Exception e) {}
        });
    }

    private void showLogDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);

        final int[] sleepHour   = {23};
        final int[] sleepMinute = {0};
        final int[] wakeHour    = {7};
        final int[] wakeMinute  = {0};
        final boolean[] cancelled = {false};

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackgroundColor(Color.parseColor("#F0F4FF"));

        TextView title = makeText("log your sleep 🌙", 20, "#2C2C4A", true);
        title.setPadding(0, 0, 0, dp(6));
        root.addView(title);

        TextView msg = makeText(SleepRepository.randomGoodNightMessage(),
                13, "#9090C0", false);
        msg.setTypeface(android.graphics.Typeface.create(
                android.graphics.Typeface.SERIF, android.graphics.Typeface.ITALIC));
        msg.setPadding(0, 0, 0, dp(20));
        root.addView(msg);

        LinearLayout timesRow = new LinearLayout(this);
        timesRow.setOrientation(LinearLayout.HORIZONTAL);
        timesRow.setPadding(0, 0, 0, dp(8));

        LinearLayout sleepCol = new LinearLayout(this);
        sleepCol.setOrientation(LinearLayout.VERTICAL);
        sleepCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView sleepLabel = makeText("fell asleep", 11, "#9090C0", false);
        sleepLabel.setPadding(0, 0, 0, dp(6));
        sleepCol.addView(sleepLabel);
        TextView sleepTimeTv = new TextView(this);
        sleepTimeTv.setText("23:00");
        sleepTimeTv.setTextSize(28);
        sleepTimeTv.setTextColor(Color.parseColor("#2C2C4A"));
        sleepTimeTv.setTypeface(android.graphics.Typeface.SERIF,
                android.graphics.Typeface.BOLD);
        sleepTimeTv.setClickable(true);
        sleepTimeTv.setFocusable(true);
        sleepTimeTv.setOnClickListener(v -> new TimePickerDialog(this, (tp, h, m) -> {
            sleepHour[0]   = h;
            sleepMinute[0] = m;
            sleepTimeTv.setText(String.format(Locale.getDefault(), "%02d:%02d", h, m));
        }, sleepHour[0], sleepMinute[0], true).show());
        sleepCol.addView(sleepTimeTv);
        timesRow.addView(sleepCol);

        TextView arrow = makeText("→", 20, "#9090C0", false);
        arrow.setGravity(Gravity.CENTER);
        arrow.setPadding(dp(12), dp(20), dp(12), 0);
        timesRow.addView(arrow);

        LinearLayout wakeCol = new LinearLayout(this);
        wakeCol.setOrientation(LinearLayout.VERTICAL);
        wakeCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView wakeLabel = makeText("woke up", 11, "#9090C0", false);
        wakeLabel.setPadding(0, 0, 0, dp(6));
        wakeCol.addView(wakeLabel);
        TextView wakeTimeTv = new TextView(this);
        wakeTimeTv.setText("07:00");
        wakeTimeTv.setTextSize(28);
        wakeTimeTv.setTextColor(Color.parseColor("#2C2C4A"));
        wakeTimeTv.setTypeface(android.graphics.Typeface.SERIF,
                android.graphics.Typeface.BOLD);
        wakeTimeTv.setClickable(true);
        wakeTimeTv.setFocusable(true);
        wakeTimeTv.setOnClickListener(v -> new TimePickerDialog(this, (tp, h, m) -> {
            wakeHour[0]   = h;
            wakeMinute[0] = m;
            wakeTimeTv.setText(String.format(Locale.getDefault(), "%02d:%02d", h, m));
        }, wakeHour[0], wakeMinute[0], true).show());
        wakeCol.addView(wakeTimeTv);
        timesRow.addView(wakeCol);
        root.addView(timesRow);

        TextView hint = makeText("tap the times above to change them 👆",
                12, "#9090C0", false);
        hint.setPadding(0, 0, 0, dp(20));
        root.addView(hint);

        root.addView(makeText("sleep quality", 12, "#9090C0", false));
        LinearLayout starsRow = new LinearLayout(this);
        starsRow.setOrientation(LinearLayout.HORIZONTAL);
        starsRow.setPadding(0, dp(8), 0, dp(20));
        final int[] selectedQuality = {3};
        TextView[] stars = new TextView[5];
        for (int i = 0; i < 5; i++) {
            final int q = i + 1;
            TextView star = new TextView(this);
            star.setText(q <= 3 ? "★" : "☆");
            star.setTextSize(28);
            star.setTextColor(q <= 3
                    ? Color.parseColor("#7E57C2")
                    : Color.parseColor("#C0B0E0"));
            star.setPadding(dp(4), 0, dp(4), 0);
            star.setClickable(true);
            stars[i] = star;
            star.setOnClickListener(v -> {
                selectedQuality[0] = q;
                for (int j = 0; j < 5; j++) {
                    stars[j].setText(j < q ? "★" : "☆");
                    stars[j].setTextColor(j < q
                            ? Color.parseColor("#7E57C2")
                            : Color.parseColor("#C0B0E0"));
                }
            });
            starsRow.addView(star);
        }
        root.addView(starsRow);

        root.addView(makeText("a note (optional)", 12, "#9090C0", false));
        EditText noteInput = new EditText(this);
        noteInput.setHint("how did you sleep?");
        noteInput.setTextColor(Color.parseColor("#2C2C4A"));
        noteInput.setHintTextColor(Color.parseColor("#B0B0D0"));
        noteInput.setTextSize(15);
        noteInput.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                Color.parseColor("#C5CAE9")));
        noteInput.setPadding(dp(4), dp(6), dp(4), dp(6));
        root.addView(noteInput);
        root.addView(spacer(20));

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancelBtn = makeText("cancel", 14, "#9090C0", false);
        cancelBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        cancelBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setOnClickListener(v -> {
            cancelled[0] = true;
            dialog.dismiss();
        });
        btnRow.addView(cancelBtn);

        TextView saveBtn = makeText("save 🌙", 14, "#FFFFFF", true);
        saveBtn.setBackgroundColor(Color.parseColor("#7E57C2"));
        saveBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        saveLp.setMarginStart(dp(8));
        saveBtn.setLayoutParams(saveLp);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setOnClickListener(v -> {
            float hours = calculateHours(
                    sleepHour[0], sleepMinute[0],
                    wakeHour[0],  wakeMinute[0]);

            if (hours <= 0 || hours > 24) {
                Toast.makeText(this,
                        "check your times — something looks off 🌙",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Dismiss immediately
            dialog.dismiss();

            String sleepTimeStr = String.format(Locale.getDefault(),
                    "%02d:%02d", sleepHour[0], sleepMinute[0]);
            String wakeTimeStr  = String.format(Locale.getDefault(),
                    "%02d:%02d", wakeHour[0], wakeMinute[0]);

            SleepEntry entry = new SleepEntry(
                    repo.getUserId(), hours, sleepTimeStr, wakeTimeStr,
                    selectedQuality[0], noteInput.getText().toString().trim(),
                    new Timestamp(new Date()), SleepRepository.todayKey());

            // Show confirmation immediately
            showConfirmation(hours, selectedQuality[0]);

            // Save in background
            repo.save(entry, new SleepRepository.OnSaveListener() {
                @Override public void onSuccess() {
                    runOnUiThread(() -> loadData());
                }
                @Override public void onError(Exception e) {
                    runOnUiThread(() -> Toast.makeText(SleepActivity.this,
                            "couldn't save — check connection 🌙",
                            Toast.LENGTH_SHORT).show());
                }
            });
        });
        btnRow.addView(saveBtn);
        root.addView(btnRow);

        dialog.setContentView(root);
        styleDialog(dialog);
        dialog.show();
    }

    private float calculateHours(int sleepH, int sleepM, int wakeH, int wakeM) {
        int sleepMins = sleepH * 60 + sleepM;
        int wakeMins  = wakeH  * 60 + wakeM;
        if (wakeMins <= sleepMins) wakeMins += 24 * 60;
        return (wakeMins - sleepMins) / 60f;
    }

    private void showConfirmation(float hours, int quality) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28), dp(32), dp(28), dp(28));
        root.setBackgroundColor(Color.parseColor("#F0F4FF"));

        TextView emoji = makeText("🌙", 52, "#2C2C4A", false);
        emoji.setGravity(Gravity.CENTER);
        emoji.setPadding(0, 0, 0, dp(12));
        root.addView(emoji);

        TextView title = makeText("sleep logged ✨", 20, "#2C2C4A", true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(8));
        root.addView(title);

        int h = (int) hours;
        int m = Math.round((hours - h) * 60);
        String hoursStr = m > 0
                ? String.format(Locale.getDefault(), "%dh %dm", h, m)
                : String.format(Locale.getDefault(), "%d hours", h);

        TextView hoursLabel = makeText(hoursStr, 15, "#7E57C2", true);
        hoursLabel.setGravity(Gravity.CENTER);
        hoursLabel.setPadding(0, 0, 0, dp(4));
        root.addView(hoursLabel);

        TextView qualityLabel = makeText(SleepEntry.qualityLabel(quality),
                13, "#9090C0", false);
        qualityLabel.setGravity(Gravity.CENTER);
        qualityLabel.setPadding(0, 0, 0, dp(20));
        root.addView(qualityLabel);

        TextView msg = makeText(SleepRepository.randomGoodNightMessage(),
                13, "#9090C0", false);
        msg.setGravity(Gravity.CENTER);
        msg.setTypeface(android.graphics.Typeface.create(
                android.graphics.Typeface.SERIF, android.graphics.Typeface.ITALIC));
        msg.setPadding(dp(8), 0, dp(8), dp(24));
        root.addView(msg);

        TextView closeBtn = makeText("sweet dreams 🌸", 15, "#FFFFFF", true);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setBackgroundColor(Color.parseColor("#7E57C2"));
        closeBtn.setPadding(dp(24), dp(12), dp(24), dp(12));
        closeBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        root.addView(closeBtn);

        dialog.setContentView(root);
        styleDialog(dialog);
        dialog.show();
    }

    private void showGuide() {
        GuideManager.GuideStep[] steps = {
                new GuideManager.GuideStep("🌙", "sleep tracker",
                        "this is your sleep space.\ntrack how long and how well\nyou sleep each night."),
                new GuideManager.GuideStep("📊", "your chart",
                        "the chart shows the current\nhalf of the month.\neach bar is one night's sleep."),
                new GuideManager.GuideStep("+ log", "log your sleep",
                        "tap + log, pick when you\nfell asleep and when you woke up.\nthe app calculates hours for you!"),
                new GuideManager.GuideStep("⭐", "quality rating",
                        "rate your sleep from\n1 star (rough night) to\n5 stars (slept like a cloud ☁️)."),
                new GuideManager.GuideStep("📈", "weekly average",
                        "the card at the bottom shows\nyour average sleep hours\nand quality for this week.")
        };
        GuideManager.showGuide(this, "sleep", steps);
    }

    private void styleDialog(Dialog dialog) {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.getAttributes().windowAnimations =
                    android.R.style.Animation_InputMethod;
        }
    }

    private TextView makeText(String text, int sizeSp, String color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sizeSp);
        tv.setTextColor(Color.parseColor(color));
        if (bold) tv.setTypeface(android.graphics.Typeface.SERIF,
                android.graphics.Typeface.BOLD);
        return tv;
    }

    private View spacer(int heightDp) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(heightDp)));
        return v;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}