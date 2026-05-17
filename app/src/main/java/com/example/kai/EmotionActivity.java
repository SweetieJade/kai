package com.example.kai;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EmotionActivity extends AppCompatActivity {

    ImageView todayFlowerImg;
    TextView  todayEmotionLabel, todaySubLabel, todayDateTv;
    CardView  todayCard;

    EmotionRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emotion);

        repo = new EmotionRepository();

        todayFlowerImg    = findViewById(R.id.todayFlowerImg);
        todayEmotionLabel = findViewById(R.id.todayEmotionLabel);
        todaySubLabel     = findViewById(R.id.todaySubLabel);
        todayDateTv       = findViewById(R.id.todayDateTv);
        todayCard         = findViewById(R.id.todayCard);

        String date = new SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
                .format(new Date());
        todayDateTv.setText(date);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());
        findViewById(R.id.gardenBtn).setOnClickListener(v ->
                startActivity(new Intent(this, GardenActivity.class)));
        findViewById(R.id.logBtn).setOnClickListener(v ->
                startActivity(new Intent(this, LogTypeActivity.class)));
        findViewById(R.id.helpBtn).setOnClickListener(v -> showGuide());

        // Show guide first time
        if (!GuideManager.hasSeenGuide(this, "emotion")) {
            todayCard.postDelayed(this::showGuide, 500);
        }

        loadTodayEntry();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTodayEntry();
    }

    // ── Guide ──────────────────────────────────────────────────────

    private void showGuide() {
        GuideManager.GuideStep[] steps = {
                new GuideManager.GuideStep("🌸", "state of mind",
                        "this is your emotion tracker.\nhere you can see how you feel today\nand track your mood over time."),
                new GuideManager.GuideStep("+ log", "log how you feel",
                        "tap '+ log' to record an emotion\nor your overall mood for today.\nyou can log as many times as you like."),
                new GuideManager.GuideStep("🌻", "choose your flower",
                        "each flower represents a feeling —\nfrom a wilting rose when things are hard\nto a bright sunflower on great days."),
                new GuideManager.GuideStep("🌱", "your garden",
                        "tap 'garden' to see a calendar\nof your past 3 months.\neach day shows the flower you felt.")
        };
        GuideManager.showGuide(this, "emotion", steps);
    }

    // ── Load today ─────────────────────────────────────────────────

    private void loadTodayEntry() {
        repo.loadToday(new EmotionRepository.OnLoadListener() {
            @Override
            public void onLoaded(List<EmotionEntry> entries) {
                if (entries.isEmpty()) {
                    showDefaultState();
                    return;
                }

                // Prefer mood over emotion
                EmotionEntry display = entries.get(0);
                for (EmotionEntry e : entries) {
                    if (EmotionEntry.TYPE_MOOD.equals(e.getType())) {
                        display = e;
                        break;
                    }
                }
                updateCard(display);
            }

            @Override
            public void onError(Exception e) {
                showDefaultState();
            }
        });
    }

    private void showDefaultState() {
        todayFlowerImg.setImageResource(R.drawable.flower_lotus);
        todayEmotionLabel.setText("neutral");
        todaySubLabel.setText("tap + log to track how you feel");
        animateCardColor(Color.parseColor("#E8F5E9"));
    }

    private void updateCard(EmotionEntry entry) {
        todayFlowerImg.setImageResource(flowerRes(entry.getFlowerType()));
        todayEmotionLabel.setText(EmotionEntry.labelFromLevel(entry.getLevel()));
        todaySubLabel.setText(EmotionEntry.TYPE_MOOD.equals(entry.getType())
                ? "today's mood" : "latest emotion");
        animateCardColor(Color.parseColor(EmotionEntry.colorFromLevel(entry.getLevel())));
    }

    private void animateCardColor(int toColor) {
        int fromColor = Color.parseColor("#E8F5E9");
        ValueAnimator anim = ValueAnimator.ofArgb(fromColor, toColor);
        anim.setDuration(500);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor((int) a.getAnimatedValue());
            bg.setCornerRadius(dp(32));
            todayCard.setBackgroundDrawable(bg);
        });
        anim.start();
    }

    private int flowerRes(String flowerType) {
        if (flowerType == null) return R.drawable.flower_lotus;
        switch (flowerType) {
            case "rose":      return R.drawable.flower_rose;
            case "lavender":  return R.drawable.flower_lavender;
            case "dahlia":    return R.drawable.flower_dahila;
            case "peony":     return R.drawable.flower_peony;
            case "daisy":     return R.drawable.flower_daisy;
            case "sunflower": return R.drawable.flower_sunflower;
            default:          return R.drawable.flower_lotus;
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}