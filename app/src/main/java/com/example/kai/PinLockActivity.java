package com.example.kai;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.GridLayout;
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
    public  static final String MODE_SETUP  = "setup";
    public  static final String MODE_UNLOCK = "unlock";

    private String mode;
    private String enteredPin  = "";
    private String confirmPin  = "";
    private boolean confirming = false;

    private TextView      pinTitleTv, pinSubtitleTv, pinErrorTv;
    private LinearLayout  pinDotsRow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin_lock);

        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = MODE_UNLOCK;

        pinTitleTv    = findViewById(R.id.pinTitleTv);
        pinSubtitleTv = findViewById(R.id.pinSubtitleTv);
        pinErrorTv    = findViewById(R.id.pinErrorTv);
        pinDotsRow    = findViewById(R.id.pinDotsRow);

        if (MODE_SETUP.equals(mode)) {
            pinTitleTv.setText("create a PIN");
            pinSubtitleTv.setText("choose a 4-digit PIN for your journal");
        } else {
            pinTitleTv.setText("enter your PIN");
            pinSubtitleTv.setText("your journal is private 🌸");
            // Try biometrics first
            tryBiometrics();
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                // Don't allow back — must enter PIN or use biometrics
                if (MODE_SETUP.equals(mode)) finish();
            }
        });

        setupNumpad();
        updateDots();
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
        pinErrorTv.setText("");

        if (enteredPin.length() == 4) {
            if (MODE_SETUP.equals(mode)) {
                handleSetup();
            } else {
                handleUnlock();
            }
        }
    }

    private void handleSetup() {
        if (!confirming) {
            confirming = true;
            confirmPin = enteredPin;
            enteredPin = "";
            pinTitleTv.setText("confirm your PIN");
            pinSubtitleTv.setText("enter the same PIN again");
            updateDots();
        } else {
            if (enteredPin.equals(confirmPin)) {
                // Save PIN
                getPrefs().edit().putString(KEY_PIN, enteredPin).apply();
                setResult(RESULT_OK);
                finish();
            } else {
                pinErrorTv.setText("PINs don't match, try again");
                enteredPin  = "";
                confirmPin  = "";
                confirming  = false;
                pinTitleTv.setText("create a PIN");
                pinSubtitleTv.setText("choose a 4-digit PIN");
                updateDots();
            }
        }
    }

    private void handleUnlock() {
        String savedPin = getPrefs().getString(KEY_PIN, null);
        if (enteredPin.equals(savedPin)) {
            setResult(RESULT_OK);
            finish();
        } else {
            pinErrorTv.setText("wrong PIN, try again");
            enteredPin = "";
            updateDots();
        }
    }

    private void tryBiometrics() {
        BiometricManager bioManager = BiometricManager.from(this);
        if (bioManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                != BiometricManager.BIOMETRIC_SUCCESS) return;

        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt prompt = new BiometricPrompt(this, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(
                            BiometricPrompt.AuthenticationResult result) {
                        setResult(RESULT_OK);
                        finish();
                    }
                    @Override
                    public void onAuthenticationError(int code, CharSequence msg) {}
                    @Override
                    public void onAuthenticationFailed() {
                        pinErrorTv.setText("biometrics failed, use PIN");
                    }
                });

        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("unlock journal")
                .setSubtitle("use biometrics to open your journal")
                .setNegativeButtonText("use PIN")
                .build();

        prompt.authenticate(info);
    }

    private void updateDots() {
        pinDotsRow.removeAllViews();
        int dp16 = dp(16);
        int dp12 = dp(12);

        for (int i = 0; i < 4; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(dp16, dp16);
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

    private SharedPreferences getPrefs() {
        return getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean hasPinSet(Context context) {
        return context.getSharedPreferences("kai_journal_prefs", Context.MODE_PRIVATE)
                .getString("journal_pin", null) != null;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}