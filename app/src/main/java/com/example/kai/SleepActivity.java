package com.example.kai;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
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
    private Sleeprepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sleep);

        repo = new Sleeprepository();

        chartView    = findViewById(R.id.sleepChart);
        monthLabel   = findViewById(R.id.monthLabel);
        avgLabel     = findViewById(R.id.avgLabel);
        weekAvgTv    = findViewById(R.id.weekAvgTv);
        weekQualityTv= findViewById(R.id.weekQualityTv);
        goodNightMsg = findViewById(R.id.goodNightMsg);

        // Good night message
        goodNightMsg.setText(Sleeprepository.randomGoodNightMessage());

        // Month label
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

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    // ── Load data ──────────────────────────────────────────────────

    private void loadData() {
        repo.loadAll(new Sleeprepository.OnLoadListener() {
            @Override
            public void onLoaded(List<SleepEntry> entries) {
                Map<String, Float> chartData = new HashMap<>();
                float weekTotal   = 0f;
                int   weekCount   = 0;
                float weekQuality = 0f;

                Calendar today    = Calendar.getInstance();
                Calendar weekAgo  = Calendar.getInstance();
                weekAgo.add(Calendar.DAY_OF_YEAR, -7);

                for (SleepEntry e : entries) {
                    if (e.getDateKey() != null) {
                        chartData.put(e.getDateKey(), e.getHours());
                    }
                    // Weekly avg
                    if (e.getTimestamp() != null) {
                        Date d = e.getTimestamp().toDate();
                        if (d.after(weekAgo.getTime())) {
                            weekTotal   += e.getHours();
                            weekQuality += e.getQuality();
                            weekCount++;
                        }
                    }
                }

                chartView.setData(chartData);

                if (weekCount > 0) {
                    float avg = weekTotal / weekCount;
                    float q   = weekQuality / weekCount;
                    weekAvgTv.setText(String.format(Locale.getDefault(),
                            "%.1f hrs", avg));
                    weekQualityTv.setText(SleepEntry.qualityLabel(Math.round(q)));
                    avgLabel.setText(String.format(Locale.getDefault(),
                            "avg %.1f hrs this week", avg));
                } else {
                    weekAvgTv.setText("— hrs");
                    weekQualityTv.setText("no data yet");
                    avgLabel.setText("log your first sleep 🌙");
                }
            }

            @Override public void onError(Exception e) {}
        });
    }

    // ── Log dialog ─────────────────────────────────────────────────

    private void showLogDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackgroundColor(Color.parseColor("#F0F4FF"));

        // Title
        TextView title = makeText("log your sleep 🌙", 20, "#2C2C4A", true);
        title.setPadding(0, 0, 0, dp(6));
        root.addView(title);

        // Cute message
        TextView msg = makeText(Sleeprepository.randomGoodNightMessage(),
                13, "#9090C0", false);
        msg.setTypeface(android.graphics.Typeface.create(
                android.graphics.Typeface.SERIF, android.graphics.Typeface.ITALIC));
        msg.setPadding(0, 0, 0, dp(20));
        root.addView(msg);

        // Sleep time
        root.addView(makeText("sleep time", 12, "#9090C0", false));
        EditText sleepTimeInput = makeInput("e.g. 23:00");
        root.addView(sleepTimeInput);
        root.addView(spacer(12));

        // Wake time
        root.addView(makeText("wake time", 12, "#9090C0", false));
        EditText wakeTimeInput = makeInput("e.g. 07:00");
        root.addView(wakeTimeInput);
        root.addView(spacer(12));

        // Hours
        root.addView(makeText("total hours slept", 12, "#9090C0", false));
        EditText hoursInput = makeInput("e.g. 7.5");
        hoursInput.setInputType(InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL);
        root.addView(hoursInput);
        root.addView(spacer(16));

        // Quality stars
        root.addView(makeText("sleep quality", 12, "#9090C0", false));
        LinearLayout starsRow = new LinearLayout(this);
        starsRow.setOrientation(LinearLayout.HORIZONTAL);
        starsRow.setPadding(0, dp(8), 0, dp(16));
        final int[] selectedQuality = {3};
        TextView[] stars = new TextView[5];
        for (int i = 0; i < 5; i++) {
            final int q = i + 1;
            TextView star = new TextView(this);
            star.setText(q <= selectedQuality[0] ? "★" : "☆");
            star.setTextSize(28);
            star.setTextColor(q <= selectedQuality[0]
                    ? Color.parseColor("#7E57C2")
                    : Color.parseColor("#C0B0E0"));
            star.setPadding(dp(4), 0, dp(4), 0);
            stars[i] = star;
            final int idx = i;
            star.setOnClickListener(v -> {
                selectedQuality[0] = q;
                for (int j = 0; j < 5; j++) {
                    stars[j].setText(j < q ? "★" : "☆");
                    stars[j].setTextColor(j < q
                            ? Color.parseColor("#7E57C2")
                            : Color.parseColor("#C0B0E0"));
                }
            });
            star.setClickable(true);
            starsRow.addView(star);
        }
        root.addView(starsRow);

        // Note
        root.addView(makeText("a note (optional)", 12, "#9090C0", false));
        EditText noteInput = makeInput("how did you sleep?");
        noteInput.setInputType(InputType.TYPE_CLASS_TEXT);
        noteInput.setMinLines(2);
        root.addView(noteInput);
        root.addView(spacer(20));

        // Buttons
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancelBtn = makeText("cancel", 14, "#9090C0", false);
        cancelBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        cancelBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        btnRow.addView(cancelBtn);

        TextView saveBtn = makeText("save 🌙", 14, "#2C2C4A", true);
        saveBtn.setBackgroundColor(Color.parseColor("#B39DDB"));
        saveBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        saveLp.setMarginStart(dp(8));
        saveBtn.setLayoutParams(saveLp);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setOnClickListener(v -> {
            String hoursStr = hoursInput.getText().toString().trim();
            if (hoursStr.isEmpty()) {
                Toast.makeText(this, "please enter hours slept 🌙",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            float hours;
            try { hours = Float.parseFloat(hoursStr); }
            catch (Exception e) {
                Toast.makeText(this, "enter a valid number",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            SleepEntry entry = new SleepEntry(
                    repo.getUserId(),
                    hours,
                    sleepTimeInput.getText().toString().trim(),
                    wakeTimeInput.getText().toString().trim(),
                    selectedQuality[0],
                    noteInput.getText().toString().trim(),
                    new Timestamp(new Date()),
                    Sleeprepository.todayKey()
            );

            repo.save(entry, new Sleeprepository.OnSaveListener() {
                @Override public void onSuccess() {
                    dialog.dismiss();
                    showConfirmation(hours, selectedQuality[0]);
                    loadData();
                }
                @Override public void onError(Exception e) {
                    Toast.makeText(SleepActivity.this,
                            "error saving, try again", Toast.LENGTH_SHORT).show();
                }
            });
        });
        btnRow.addView(saveBtn);
        root.addView(btnRow);

        dialog.setContentView(root);
        styleDialog(dialog);
        dialog.show();
    }

    // ── Confirmation dialog ────────────────────────────────────────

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

        TextView hoursLabel = makeText(
                String.format(Locale.getDefault(), "%.1f hours", hours),
                15, "#7E57C2", true);
        hoursLabel.setGravity(Gravity.CENTER);
        hoursLabel.setPadding(0, 0, 0, dp(4));
        root.addView(hoursLabel);

        TextView qualityLabel = makeText(SleepEntry.qualityLabel(quality),
                13, "#9090C0", false);
        qualityLabel.setGravity(Gravity.CENTER);
        qualityLabel.setPadding(0, 0, 0, dp(20));
        root.addView(qualityLabel);

        TextView msg = makeText(Sleeprepository.randomGoodNightMessage(),
                13, "#9090C0", false);
        msg.setGravity(Gravity.CENTER);
        msg.setTypeface(android.graphics.Typeface.create(
                android.graphics.Typeface.SERIF, android.graphics.Typeface.ITALIC));
        msg.setPadding(0, 0, 0, dp(24));
        root.addView(msg);

        TextView closeBtn = makeText("sweet dreams 🌸", 15, "#2C2C4A", true);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setBackgroundColor(Color.parseColor("#B39DDB"));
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

    // ── Guide ──────────────────────────────────────────────────────

    private void showGuide() {
        GuideManager.GuideStep[] steps = {
                new GuideManager.GuideStep("🌙", "sleep tracker",
                        "this is your sleep space.\ntrack how long and how well\nyou sleep each night."),
                new GuideManager.GuideStep("📊", "your chart",
                        "the chart shows the current\nhalf of the month.\neach bar is one night's sleep."),
                new GuideManager.GuideStep("+ log", "log your sleep",
                        "tap + log to record your sleep.\nadd sleep time, wake time,\nhours and how you felt."),
                new GuideManager.GuideStep("⭐", "quality rating",
                        "rate your sleep quality from\n1 star (rough night) to\n5 stars (slept like a cloud ☁️)."),
                new GuideManager.GuideStep("📈", "weekly average",
                        "the card at the bottom shows\nyour average sleep hours\nand quality for this week.")
        };
        GuideManager.showGuide(this, "sleep", steps);
    }

    // ── Helpers ────────────────────────────────────────────────────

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

    private EditText makeInput(String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setTextColor(Color.parseColor("#2C2C4A"));
        et.setHintTextColor(Color.parseColor("#B0B0D0"));
        et.setTextSize(15);
        et.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                Color.parseColor("#C5CAE9")));
        et.setPadding(dp(4), dp(6), dp(4), dp(6));
        return et;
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