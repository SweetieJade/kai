package com.example.kai;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.concurrent.Executor;

public class PinLockActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "kai_journal_prefs";
    private static final String KEY_PIN    = "journal_pin";

    public static final String MODE_SETUP  = "setup";
    public static final String MODE_UNLOCK = "unlock";
    public static final String MODE_CHANGE = "change";

    private String  mode;
    private String  enteredPin   = "";
    private String  confirmPin   = "";
    private boolean confirming   = false;
    private boolean verifyingOld = false;

    private TextView     pinTitleTv, pinSubtitleTv, pinErrorTv, pinSuccessTv;
    private LinearLayout pinDotsRow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin_lock);

        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = MODE_UNLOCK;

        pinTitleTv    = findViewById(R.id.pinTitleTv);
        pinSubtitleTv = findViewById(R.id.pinSubtitleTv);
        pinErrorTv    = findViewById(R.id.pinErrorTv);
        pinSuccessTv  = findViewById(R.id.pinSuccessTv);
        pinDotsRow    = findViewById(R.id.pinDotsRow);

        applyMode();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (MODE_SETUP.equals(mode)) finish();
                else if (MODE_CHANGE.equals(mode)) finish();
            }
        });

        setupNumpad();
        updateDots();

        // Change PIN button
        TextView changePinBtn = findViewById(R.id.changePinBtn);
        if (MODE_UNLOCK.equals(mode)) {
            changePinBtn.setVisibility(View.VISIBLE);
            changePinBtn.setOnClickListener(v -> {
                Intent intent = new Intent(this, PinLockActivity.class);
                intent.putExtra("mode", MODE_CHANGE);
                startActivity(intent);
            });
        } else {
            changePinBtn.setVisibility(View.GONE);
        }

        if (MODE_UNLOCK.equals(mode)) tryBiometrics();
    }

    private void applyMode() {
        switch (mode) {
            case MODE_SETUP:
                pinTitleTv.setText("create a PIN 🔒");
                pinSubtitleTv.setText("choose a 4-digit PIN for your journal");
                break;
            case MODE_CHANGE:
                verifyingOld = true;
                pinTitleTv.setText("change PIN 🔄");
                pinSubtitleTv.setText("enter your current PIN");
                break;
            default:
                pinTitleTv.setText("enter your PIN 🌸");
                pinSubtitleTv.setText("your journal is private");
                break;
        }
    }

    private void setupNumpad() {
        int[] ids = {
                R.id.pin1, R.id.pin2, R.id.pin3,
                R.id.pin4, R.id.pin5, R.id.pin6,
                R.id.pin7, R.id.pin8, R.id.pin9,
                R.id.pinBio, R.id.pin0, R.id.pinDel
        };
        String[] vals = {"1","2","3","4","5","6","7","8","9","bio","0","del"};

        for (int i = 0; i < ids.length; i++) {
            final String val = vals[i];
            TextView key = findViewById(ids[i]);
            key.setOnClickListener(v -> handleKey(val));
        }
    }

    private void handleKey(String val) {
        clearMessages();

        switch (val) {
            case "del":
                if (enteredPin.length() > 0)
                    enteredPin = enteredPin.substring(0, enteredPin.length() - 1);
                break;
            case "bio":
                tryBiometrics();
                return;
            default:
                if (enteredPin.length() < 4) enteredPin += val;
                break;
        }

        updateDots();

        if (enteredPin.length() == 4) {
            new Handler().postDelayed(this::processPin, 150);
        }
    }

    private void processPin() {
        switch (mode) {
            case MODE_SETUP:  handleSetup();  break;
            case MODE_CHANGE: handleChange(); break;
            default:          handleUnlock(); break;
        }
    }

    // ── Setup ──────────────────────────────────────────────────────

    private void handleSetup() {
        if (!confirming) {
            confirming = true;
            confirmPin = enteredPin;
            enteredPin = "";
            pinTitleTv.setText("confirm your PIN ✅");
            pinSubtitleTv.setText("enter the same PIN again");
            updateDots();
        } else {
            if (enteredPin.equals(confirmPin)) {
                savePin(enteredPin);
                showSuccess("PIN created! 🌸");
                new Handler().postDelayed(() -> {
                    setResult(RESULT_OK);
                    finish();
                }, 1000);
            } else {
                showError("PINs don't match — try again");
                resetSetup();
            }
        }
    }

    private void resetSetup() {
        enteredPin = "";
        confirmPin = "";
        confirming = false;
        pinTitleTv.setText("create a PIN 🔒");
        pinSubtitleTv.setText("choose a 4-digit PIN");
        updateDots();
    }

    // ── Unlock ─────────────────────────────────────────────────────

    private void handleUnlock() {
        String savedPin = getPrefs().getString(KEY_PIN, null);
        if (enteredPin.equals(savedPin)) {
            showSuccess("welcome back 🌸");
            new Handler().postDelayed(() -> {
                setResult(RESULT_OK);
                finish();
            }, 500);
        } else {
            showError("wrong PIN — try again");
            enteredPin = "";
            updateDots();
        }
    }

    // ── Change PIN ─────────────────────────────────────────────────

    private void handleChange() {
        if (verifyingOld) {
            // Step 1: verify current PIN
            String savedPin = getPrefs().getString(KEY_PIN, null);
            if (enteredPin.equals(savedPin)) {
                verifyingOld = false;
                enteredPin   = "";
                pinTitleTv.setText("new PIN 🔑");
                pinSubtitleTv.setText("choose your new 4-digit PIN");
                updateDots();
            } else {
                showError("wrong PIN — try again");
                enteredPin = "";
                updateDots();
            }
        } else if (!confirming) {
            // Step 2: enter new PIN
            confirming = true;
            confirmPin = enteredPin;
            enteredPin = "";
            pinTitleTv.setText("confirm new PIN ✅");
            pinSubtitleTv.setText("enter the new PIN again");
            updateDots();
        } else {
            // Step 3: confirm new PIN
            if (enteredPin.equals(confirmPin)) {
                savePin(enteredPin);
                showPinChangedDialog();
            } else {
                showError("PINs don't match — try again");
                enteredPin = "";
                confirmPin = "";
                confirming = false;
                pinTitleTv.setText("new PIN 🔑");
                pinSubtitleTv.setText("choose your new 4-digit PIN");
                updateDots();
            }
        }
    }

    // ── PIN changed confirmation dialog ────────────────────────────

    private void showPinChangedDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28), dp(32), dp(28), dp(28));
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));

        TextView emoji = new TextView(this);
        emoji.setText("🔒");
        emoji.setTextSize(52);
        emoji.setGravity(Gravity.CENTER);
        emoji.setPadding(0, 0, 0, dp(12));
        root.addView(emoji);

        TextView title = new TextView(this);
        title.setText("PIN changed! 🌸");
        title.setTextSize(20);
        title.setTextColor(Color.parseColor("#3D2C2C"));
        title.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(8));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("your journal is protected\nwith your new PIN 🌿");
        subtitle.setTextSize(13);
        subtitle.setTextColor(Color.parseColor("#A08080"));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, dp(28));
        root.addView(subtitle);

        TextView okBtn = new TextView(this);
        okBtn.setText("got it 🌸");
        okBtn.setTextSize(15);
        okBtn.setTextColor(Color.parseColor("#3D2C2C"));
        okBtn.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        okBtn.setGravity(Gravity.CENTER);
        okBtn.setBackgroundColor(Color.parseColor("#FFD6D6"));
        okBtn.setPadding(dp(24), dp(12), dp(24), dp(12));
        okBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        okBtn.setOnClickListener(v -> {
            dialog.dismiss();
            setResult(RESULT_OK);
            finish();
        });
        root.addView(okBtn);

        dialog.setContentView(root);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }
        dialog.show();
    }

    // ── Biometrics ─────────────────────────────────────────────────

    private void tryBiometrics() {
        if (!MODE_UNLOCK.equals(mode)) return;
        BiometricManager bioManager = BiometricManager.from(this);
        if (bioManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                != BiometricManager.BIOMETRIC_SUCCESS) return;

        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt prompt = new BiometricPrompt(this, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(
                            BiometricPrompt.AuthenticationResult result) {
                        showSuccess("welcome back 🌸");
                        new Handler().postDelayed(() -> {
                            setResult(RESULT_OK);
                            finish();
                        }, 500);
                    }
                    @Override public void onAuthenticationError(int code, CharSequence msg) {}
                    @Override public void onAuthenticationFailed() {
                        showError("biometrics failed — use PIN");
                    }
                });

        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("unlock journal")
                .setSubtitle("use biometrics to open your journal")
                .setNegativeButtonText("use PIN")
                .build();

        prompt.authenticate(info);
    }

    // ── Dots ───────────────────────────────────────────────────────

    private void updateDots() {
        pinDotsRow.removeAllViews();
        int dp16 = dp(16);
        int dp12 = dp(12);

        for (int i = 0; i < 4; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp16, dp16);
            lp.setMargins(dp12 / 2, 0, dp12 / 2, 0);
            dot.setLayoutParams(lp);

            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(i < enteredPin.length()
                    ? Color.parseColor("#FFB3B3")
                    : Color.parseColor("#F0CCCC"));
            dot.setBackground(gd);
            pinDotsRow.addView(dot);
        }
    }

    // ── Messages ───────────────────────────────────────────────────

    private void showError(String msg) {
        pinErrorTv.setText(msg);
        pinErrorTv.setVisibility(View.VISIBLE);
        pinSuccessTv.setVisibility(View.GONE);

        pinDotsRow.animate()
                .translationX(-10f).setDuration(60)
                .withEndAction(() -> pinDotsRow.animate()
                        .translationX(10f).setDuration(60)
                        .withEndAction(() -> pinDotsRow.animate()
                                .translationX(-6f).setDuration(50)
                                .withEndAction(() -> pinDotsRow.animate()
                                        .translationX(0f).setDuration(50).start())
                                .start())
                        .start())
                .start();
    }

    private void showSuccess(String msg) {
        pinSuccessTv.setText(msg);
        pinSuccessTv.setVisibility(View.VISIBLE);
        pinErrorTv.setVisibility(View.GONE);
    }

    private void clearMessages() {
        pinErrorTv.setVisibility(View.GONE);
        pinSuccessTv.setVisibility(View.GONE);
    }

    // ── Helpers ────────────────────────────────────────────────────

    private void savePin(String pin) {
        getPrefs().edit().putString(KEY_PIN, pin).apply();
    }

    private SharedPreferences getPrefs() {
        return getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean hasPinSet(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_PIN, null) != null;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}