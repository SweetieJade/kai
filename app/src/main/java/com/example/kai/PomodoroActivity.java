package com.example.kai;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class PomodoroActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_NAME = "task_name";

    private static final long WORK_MILLIS  = 45 * 60 * 1000L;
    private static final long BREAK_MILLIS =  5 * 60 * 1000L;

    private TextView timerTv, phaseTv, taskNameTv, actionBtn, motiveTv;
    private android.view.View progressFill;
    private LinearLayout progressTrack;

    private CountDownTimer timer;
    private boolean isWorking  = true;
    private boolean isRunning  = false;
    private long    millisLeft = WORK_MILLIS;

    private final String[] workMessages = {
            "stay focused, you've got this 💪",
            "deep work mode — one step at a time 🧠",
            "you're doing great, keep going 🌿",
            "every minute counts ✨",
            "brilliant minds at work 🌸"
    };

    private final String[] breakMessages = {
            "rest well, you earned it 🌷",
            "breathe deeply, stretch a little 🌿",
            "grab some water, take it easy 💧",
            "close your eyes for a moment 🌙",
            "recharge — you did amazing work 🌸"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String taskName = getIntent().getStringExtra(EXTRA_TASK_NAME);
        if (taskName == null) taskName = "your task";

        buildUI(taskName);
        updateDisplay();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                stopTimer();
                finish();
            }
        });
    }

    // ── Build UI programmatically ──────────────────────────────────

    private void buildUI(String taskName) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));
        root.setPadding(dp(32), dp(32), dp(32), dp(32));
        setContentView(root);

        // Back
        TextView backBtn = new TextView(this);
        backBtn.setText("←");
        backBtn.setTextSize(22);
        backBtn.setTextColor(Color.parseColor("#3D2C2C"));
        backBtn.setClickable(true);
        backBtn.setFocusable(true);
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        backLp.setMargins(0, 0, 0, dp(32));
        backBtn.setLayoutParams(backLp);
        backBtn.setOnClickListener(v -> { stopTimer(); finish(); });
        root.addView(backBtn);

        // Task name
        taskNameTv = new TextView(this);
        taskNameTv.setText(taskName);
        taskNameTv.setTextSize(14);
        taskNameTv.setTextColor(Color.parseColor("#A08080"));
        taskNameTv.setGravity(Gravity.CENTER);
        taskNameTv.setTypeface(android.graphics.Typeface.SERIF);
        LinearLayout.LayoutParams taskLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        taskLp.setMargins(0, 0, 0, dp(8));
        taskNameTv.setLayoutParams(taskLp);
        root.addView(taskNameTv);

        // Phase label (WORK / BREAK)
        phaseTv = new TextView(this);
        phaseTv.setText("work");
        phaseTv.setTextSize(13);
        phaseTv.setTextColor(Color.parseColor("#FFB3B3"));
        phaseTv.setGravity(Gravity.CENTER);
        phaseTv.setLetterSpacing(0.15f);
        LinearLayout.LayoutParams phaseLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        phaseLp.setMargins(0, 0, 0, dp(24));
        phaseTv.setLayoutParams(phaseLp);
        root.addView(phaseTv);

        // Big timer circle
        LinearLayout circle = new LinearLayout(this);
        circle.setGravity(Gravity.CENTER);
        int circleSize = dp(220);
        LinearLayout.LayoutParams circleLp = new LinearLayout.LayoutParams(circleSize, circleSize);
        circleLp.gravity = Gravity.CENTER_HORIZONTAL;
        circleLp.setMargins(0, 0, 0, dp(32));
        circle.setLayoutParams(circleLp);
        GradientDrawable circleBg = new GradientDrawable();
        circleBg.setShape(GradientDrawable.OVAL);
        circleBg.setColor(Color.parseColor("#FFD6D6"));
        circle.setBackground(circleBg);

        timerTv = new TextView(this);
        timerTv.setText("45:00");
        timerTv.setTextSize(52);
        timerTv.setTextColor(Color.parseColor("#3D2C2C"));
        timerTv.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        timerTv.setGravity(Gravity.CENTER);
        circle.addView(timerTv);
        root.addView(circle);

        // Progress bar
        progressTrack = new LinearLayout(this);
        progressTrack.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(6));
        trackLp.setMargins(0, 0, 0, dp(32));
        progressTrack.setLayoutParams(trackLp);
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(Color.parseColor("#F0CCCC"));
        trackBg.setCornerRadius(dp(4));
        progressTrack.setBackground(trackBg);

        progressFill = new android.view.View(this);
        LinearLayout.LayoutParams fillLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT);
        progressFill.setLayoutParams(fillLp);
        GradientDrawable fillBg = new GradientDrawable();
        fillBg.setColor(Color.parseColor("#FFB3B3"));
        fillBg.setCornerRadius(dp(4));
        progressFill.setBackground(fillBg);
        progressTrack.addView(progressFill);
        root.addView(progressTrack);

        // Motivational message
        motiveTv = new TextView(this);
        motiveTv.setText(workMessages[0]);
        motiveTv.setTextSize(14);
        motiveTv.setTextColor(Color.parseColor("#A08080"));
        motiveTv.setGravity(Gravity.CENTER);
        motiveTv.setTypeface(android.graphics.Typeface.create(
                android.graphics.Typeface.SERIF, android.graphics.Typeface.ITALIC));
        LinearLayout.LayoutParams motiveLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        motiveLp.setMargins(0, 0, 0, dp(32));
        motiveTv.setLayoutParams(motiveLp);
        root.addView(motiveTv);

        // Action button (start/pause)
        actionBtn = new TextView(this);
        actionBtn.setText("start 🌸");
        actionBtn.setTextSize(16);
        actionBtn.setTextColor(Color.parseColor("#3D2C2C"));
        actionBtn.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        actionBtn.setGravity(Gravity.CENTER);
        actionBtn.setClickable(true);
        actionBtn.setFocusable(true);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(Color.parseColor("#FFD6D6"));
        btnBg.setCornerRadius(dp(32));
        actionBtn.setBackground(btnBg);
        actionBtn.setPadding(dp(48), dp(16), dp(48), dp(16));
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        btnLp.gravity = Gravity.CENTER_HORIZONTAL;
        actionBtn.setLayoutParams(btnLp);
        actionBtn.setOnClickListener(v -> toggleTimer());
        root.addView(actionBtn);
    }

    // ── Timer logic ────────────────────────────────────────────────

    private void toggleTimer() {
        if (isRunning) {
            pauseTimer();
        } else {
            startTimer();
        }
    }

    private void startTimer() {
        isRunning = true;
        actionBtn.setText("pause ⏸");

        String[] messages = isWorking ? workMessages : breakMessages;
        int idx = (int)(Math.random() * messages.length);
        motiveTv.setText(messages[idx]);

        timer = new CountDownTimer(millisLeft, 1000) {
            @Override
            public void onTick(long ms) {
                millisLeft = ms;
                updateDisplay();
                updateProgress();
            }

            @Override
            public void onFinish() {
                millisLeft = 0;
                updateDisplay();
                updateProgress();
                isRunning = false;
                onPhaseComplete();
            }
        }.start();
    }

    private void pauseTimer() {
        isRunning = false;
        if (timer != null) timer.cancel();
        actionBtn.setText("resume 🌸");
    }

    private void stopTimer() {
        isRunning = false;
        if (timer != null) timer.cancel();
    }

    private void onPhaseComplete() {
        if (isWorking) {
            // Work done → show break dialog
            showPhaseDialog(
                    "45 minutes done! 🎉",
                    "you crushed it.\ntime for a well-deserved break 🌿",
                    "start break 🌙",
                    () -> {
                        isWorking  = false;
                        millisLeft = BREAK_MILLIS;
                        updateDisplay();
                        updateColors(false);
                        startTimer();
                    }
            );
        } else {
            // Break done → show continue dialog
            showPhaseDialog(
                    "break's over! 🌸",
                    "you're rested and ready.\nlet's get back to it — you've got this! 💪",
                    "let's go! 🔥",
                    () -> {
                        isWorking  = true;
                        millisLeft = WORK_MILLIS;
                        updateDisplay();
                        updateColors(true);
                        startTimer();
                    }
            );
        }
    }

    private void showPhaseDialog(String title, String subtitle,
                                 String btnText, Runnable onAction) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28), dp(32), dp(28), dp(28));
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));

        TextView titleTv = new TextView(this);
        titleTv.setText(title);
        titleTv.setTextSize(22);
        titleTv.setTextColor(Color.parseColor("#3D2C2C"));
        titleTv.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        titleTv.setGravity(Gravity.CENTER);
        titleTv.setPadding(0, 0, 0, dp(12));
        root.addView(titleTv);

        TextView subTv = new TextView(this);
        subTv.setText(subtitle);
        subTv.setTextSize(14);
        subTv.setTextColor(Color.parseColor("#A08080"));
        subTv.setGravity(Gravity.CENTER);
        subTv.setTypeface(android.graphics.Typeface.create(
                android.graphics.Typeface.SERIF, android.graphics.Typeface.ITALIC));
        subTv.setPadding(0, 0, 0, dp(28));
        root.addView(subTv);

        TextView btn = new TextView(this);
        btn.setText(btnText);
        btn.setTextSize(16);
        btn.setTextColor(Color.parseColor("#3D2C2C"));
        btn.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#FFD6D6"));
        bg.setCornerRadius(dp(32));
        btn.setBackground(bg);
        btn.setPadding(dp(40), dp(14), dp(40), dp(14));
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        btnLp.gravity = Gravity.CENTER_HORIZONTAL;
        btn.setLayoutParams(btnLp);
        btn.setOnClickListener(v -> {
            dialog.dismiss();
            onAction.run();
        });
        root.addView(btn);

        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }
        dialog.show();
    }

    // ── Display helpers ────────────────────────────────────────────

    private void updateDisplay() {
        long totalSeconds = millisLeft / 1000;
        long mins = totalSeconds / 60;
        long secs = totalSeconds % 60;
        timerTv.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
        phaseTv.setText(isWorking ? "work 🌿" : "break 🌙");
    }

    private void updateProgress() {
        long total = isWorking ? WORK_MILLIS : BREAK_MILLIS;
        float fraction = 1f - ((float) millisLeft / total);

        progressTrack.post(() -> {
            int trackWidth = progressTrack.getWidth();
            LinearLayout.LayoutParams lp =
                    (LinearLayout.LayoutParams) progressFill.getLayoutParams();
            lp.width = (int)(trackWidth * fraction);
            progressFill.setLayoutParams(lp);
        });
    }

    private void updateColors(boolean working) {
        String circleColor = working ? "#FFD6D6" : "#EDE7F6";
        String fillColor   = working ? "#FFB3B3" : "#B39DDB";
        String phaseColor  = working ? "#FFB3B3" : "#9090C0";

        // Update circle background
        GradientDrawable circleBg = new GradientDrawable();
        circleBg.setShape(GradientDrawable.OVAL);
        circleBg.setColor(Color.parseColor(circleColor));
        if (timerTv.getParent() instanceof LinearLayout) {
            ((LinearLayout) timerTv.getParent()).setBackground(circleBg);
        }

        // Update fill color
        GradientDrawable fillBg = new GradientDrawable();
        fillBg.setColor(Color.parseColor(fillColor));
        fillBg.setCornerRadius(dp(4));
        progressFill.setBackground(fillBg);

        phaseTv.setTextColor(Color.parseColor(phaseColor));
    }

    private int dp(int v) {
        return (int)(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
    }
}