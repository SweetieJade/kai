package com.example.kai;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

public class GuideManager {

    private static final String PREFS_NAME = "KaiGuides";

    public static class GuideStep {
        public final String emoji;
        public final String title;
        public final String description;

        public GuideStep(String emoji, String title, String description) {
            this.emoji       = emoji;
            this.title       = title;
            this.description = description;
        }
    }

    public static void showGuide(Context context, String featureKey, GuideStep[] steps) {
        Dialog dialog = buildDialog(context);
        View view = inflateStep(context, steps, 0, featureKey, dialog);
        dialog.setContentView(view);
        styleWindow(dialog);
        dialog.show();
        fadeIn(view);
    }

    public static boolean hasSeenGuide(Context context, String featureKey) {
        return prefs(context).getBoolean(featureKey + "_seen", false);
    }

    public static void resetGuide(Context context, String featureKey) {
        prefs(context).edit().putBoolean(featureKey + "_seen", false).apply();
    }

    private static View inflateStep(Context context, GuideStep[] steps,
                                    int index, String featureKey, Dialog dialog) {
        GuideStep step   = steps[index];
        boolean   isLast = index == steps.length - 1;

        View view = LayoutInflater.from(context)
                .inflate(R.layout.activity_tooltip_guide, null);

        TextView tvEmoji  = view.findViewById(R.id.tvGuideEmoji);
        TextView tvTitle  = view.findViewById(R.id.tvGuideTitle);
        TextView tvDesc   = view.findViewById(R.id.tvGuideDesc);
        TextView tvStep   = view.findViewById(R.id.tvStepIndicator);
        TextView btnNext  = view.findViewById(R.id.btnGuideNext);
        LinearLayout dots = view.findViewById(R.id.dotsContainer);

        tvEmoji.setText(step.emoji);
        tvTitle.setText(step.title);
        tvDesc.setText(step.description);
        tvStep.setText("step " + (index + 1) + " of " + steps.length);
        btnNext.setText(isLast ? "let's go 🌸" : "next →");

        dots.removeAllViews();
        int dp6 = dp(context, 6);
        int dp8 = dp(context, 8);
        for (int i = 0; i < steps.length; i++) {
            View dot = new View(context);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp8, dp8);
            lp.setMargins(dp6 / 2, 0, dp6 / 2, 0);
            dot.setLayoutParams(lp);
            dot.setBackground(context.getResources().getDrawable(
                    i == index ? R.drawable.dot_active : R.drawable.dot_inactive,
                    context.getTheme()));
            dots.addView(dot);
        }

        btnNext.setOnClickListener(v -> {
            if (!isLast) {
                fadeOut(view, () -> {
                    View next = inflateStep(context, steps, index + 1, featureKey, dialog);
                    dialog.setContentView(next);
                    fadeIn(next);
                });
            } else {
                fadeOut(view, () -> {
                    dialog.dismiss();
                    prefs(context).edit()
                            .putBoolean(featureKey + "_seen", true)
                            .apply();
                });
            }
        });

        return view;
    }

    private static void fadeIn(View view) {
        view.setAlpha(0f);
        view.setTranslationY(dp(view.getContext(), 12));
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(280)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private static void fadeOut(View view, Runnable onDone) {
        view.animate()
                .alpha(0f)
                .translationY(-dp(view.getContext(), 8))
                .setDuration(180)
                .setInterpolator(new DecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        onDone.run();
                    }
                })
                .start();
    }

    private static Dialog buildDialog(Context context) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        return dialog;
    }

    private static void styleWindow(Dialog dialog) {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
            window.setDimAmount(0.4f);
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density);
    }
}