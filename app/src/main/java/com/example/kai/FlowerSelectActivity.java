package com.example.kai;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class FlowerSelectActivity extends AppCompatActivity {

    ImageView    bigFlowerImg;
    TextView     emotionLevelLabel, screenTitle, screenSubtitle, flowerNameTag, nextBtn;
    SeekBar      emotionSlider;
    LinearLayout flowerSelectRoot, levelDotsRow;

    String type;
    int    currentLevel = 4; // default neutral

    // Flower drawables per level
    private final int[] flowerDrawables = {
            R.drawable.flower_rose,
            R.drawable.flower_lavender,
            R.drawable.flower_dahila,
            R.drawable.flower_lotus,
            R.drawable.flower_peony,
            R.drawable.flower_daisy,
            R.drawable.flower_sunflower
    };

    private final String[] flowerNames = {
            "rose", "lavender", "dahlia", "lotus", "peony", "crown daisy", "sunflower"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flower_select);

        type = getIntent().getStringExtra("type");
        if (type == null) type = EmotionEntry.TYPE_EMOTION;

        bigFlowerImg      = findViewById(R.id.bigFlowerImg);
        emotionLevelLabel = findViewById(R.id.emotionLevelLabel);
        screenTitle       = findViewById(R.id.screenTitle);
        screenSubtitle    = findViewById(R.id.screenSubtitle);
        flowerNameTag     = findViewById(R.id.flowerNameTag);
        nextBtn           = findViewById(R.id.nextBtn);
        emotionSlider     = findViewById(R.id.emotionSlider);
        flowerSelectRoot  = findViewById(R.id.flowerSelectRoot);
        levelDotsRow      = findViewById(R.id.levelDotsRow);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });

        // Set title/subtitle based on type
        if (EmotionEntry.TYPE_MOOD.equals(type)) {
            screenTitle.setText("mood");
            screenSubtitle.setText("choose how you've felt today");
        } else {
            screenTitle.setText("emotion");
            screenSubtitle.setText("choose how you felt in this moment");
        }

        // Initial state
        updateUI(currentLevel, false);

        // Slider listener
        emotionSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int level = progress + 1; // slider is 0–6, level is 1–7
                if (level != currentLevel) {
                    currentLevel = level;
                    updateUI(level, true);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        nextBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, EmotionNoteActivity.class);
            intent.putExtra("type",    type);
            intent.putExtra("level",   currentLevel);
            intent.putExtra("flower",  EmotionEntry.flowerFromLevel(currentLevel));
            startActivity(intent);
        });
    }

    private void updateUI(int level, boolean animate) {
        // Update flower image
        bigFlowerImg.setImageResource(flowerDrawables[level - 1]);

        // Animate image scale
        bigFlowerImg.animate()
                .scaleX(0.85f).scaleY(0.85f)
                .setDuration(80)
                .withEndAction(() ->
                        bigFlowerImg.animate()
                                .scaleX(1f).scaleY(1f)
                                .setDuration(200)
                                .setInterpolator(new DecelerateInterpolator())
                                .start())
                .start();

        // Update labels
        emotionLevelLabel.setText(EmotionEntry.labelFromLevel(level));
        flowerNameTag.setText(flowerNames[level - 1]);

        // Animate background color
        String targetColorStr = EmotionEntry.colorFromLevel(level);
        int targetColor = Color.parseColor(targetColorStr);

        if (animate) {
            int currentColor = getCurrentBgColor();
            ValueAnimator colorAnim = ValueAnimator.ofArgb(currentColor, targetColor);
            colorAnim.setDuration(350);
            colorAnim.setInterpolator(new DecelerateInterpolator());
            colorAnim.addUpdateListener(a -> {
                flowerSelectRoot.setBackgroundColor((int) a.getAnimatedValue());
                updateNextBtnColor((int) a.getAnimatedValue());
            });
            colorAnim.start();
        } else {
            flowerSelectRoot.setBackgroundColor(targetColor);
            updateNextBtnColor(targetColor);
        }

        // Update dots
        buildDots(level);
    }

    private void buildDots(int activeLevel) {
        levelDotsRow.removeAllViews();
        int dp8  = dp(8);
        int dp6  = dp(6);
        int dp10 = dp(10);

        for (int i = 1; i <= 7; i++) {
            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(i == activeLevel ? dp10 : dp8,
                            i == activeLevel ? dp10 : dp8);
            lp.setMargins(dp6 / 2, 0, dp6 / 2, 0);

            android.view.View dot = new android.view.View(this);
            dot.setLayoutParams(lp);

            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(i == activeLevel
                    ? Color.parseColor("#3D2C2C")
                    : Color.parseColor("#D4B8B8"));
            dot.setBackground(gd);
            levelDotsRow.addView(dot);
        }
    }

    private void updateNextBtnColor(int bgColor) {
        // Make next button slightly darker than background
        float[] hsv = new float[3];
        Color.colorToHSV(bgColor, hsv);
        hsv[1] = Math.min(hsv[1] + 0.15f, 1f);
        hsv[2] = Math.max(hsv[2] - 0.08f, 0f);

        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.HSVToColor(hsv));
        gd.setCornerRadius(dp(40));
        nextBtn.setBackground(gd);
    }

    private int getCurrentBgColor() {
        if (flowerSelectRoot.getBackground() instanceof android.graphics.drawable.ColorDrawable) {
            return ((android.graphics.drawable.ColorDrawable)
                    flowerSelectRoot.getBackground()).getColor();
        }
        return Color.parseColor(EmotionEntry.colorFromLevel(currentLevel));
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}