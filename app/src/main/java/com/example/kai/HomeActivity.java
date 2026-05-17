package com.example.kai;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONArray;

public class HomeActivity extends AppCompatActivity {

    private static final String PREFS        = "kai_prefs";
    private static final String KEY_NICKNAME = "nickname";
    private static final String KEY_ACCOUNTS = "saved_accounts";

    TextView sliderText, headerTagline;

    String[] messages = {
            "You are doing amazing 🌷",
            "Small steps still count ✨",
            "Take care of yourself 💌",
            "Rest is productive too 🌙"
    };

    int index = 0;
    Handler handler = new Handler();

    Runnable runnable = new Runnable() {
        @Override
        public void run() {
            sliderText.setText(messages[index]);
            index = (index + 1) % messages.length;
            handler.postDelayed(this, 3000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Persistent login check
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        saveAccount(currentUser.getEmail());

        setContentView(R.layout.activity_home);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { moveTaskToBack(true); }
        });

        sliderText    = findViewById(R.id.sliderText);
        headerTagline = findViewById(R.id.headerTagline);

        updateTagline();
        handler.post(runnable);

        // Feature cards
        findViewById(R.id.todoCard).setOnClickListener(v ->
                startActivity(new Intent(this, TodoActivity.class)));
        findViewById(R.id.emotionCard).setOnClickListener(v ->
                startActivity(new Intent(this, EmotionActivity.class)));
        findViewById(R.id.sleepCard).setOnClickListener(v -> { });
        findViewById(R.id.journalCard).setOnClickListener(v -> { });
        findViewById(R.id.journalCard).setOnClickListener(v ->
                startActivity(new Intent(this, JournalActivity.class)));

        // Bottom nav
        findViewById(R.id.navProfile).setOnClickListener(v -> showProfileSheet());
        findViewById(R.id.navHome).setOnClickListener(v -> { });
    }

    // ── Tagline ────────────────────────────────────────────────────

    private void updateTagline() {
        String nickname = getPrefs().getString(KEY_NICKNAME, null);
        if (nickname != null && !nickname.isEmpty()) {
            headerTagline.setText("hi, " + nickname + " 🌿");
        } else {
            headerTagline.setText("your selfcare space 🌿");
        }
    }

    // ── Profile bottom sheet ───────────────────────────────────────

    private void showProfileSheet() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View view = LayoutInflater.from(this)
                .inflate(R.layout.activity_bottom_sheet_profile, null);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        TextView nameView  = view.findViewById(R.id.currentAccountName);
        TextView emailView = view.findViewById(R.id.currentAccountEmail);

        String nickname = getPrefs().getString(KEY_NICKNAME, null);
        nameView.setText(nickname != null && !nickname.isEmpty() ? nickname : "you");
        emailView.setText(user != null ? user.getEmail() : "");

        LinearLayout savedList = view.findViewById(R.id.savedAccountsList);
        populateSavedAccounts(savedList, user != null ? user.getEmail() : "", dialog);

        view.findViewById(R.id.editNicknameBtn).setOnClickListener(v -> {
            dialog.dismiss();
            showNicknameDialog();
        });

        view.findViewById(R.id.addAccountBtn).setOnClickListener(v -> {
            dialog.dismiss();
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.putExtra("add_account", true);
            startActivity(intent);
        });

        view.findViewById(R.id.logoutBtn).setOnClickListener(v -> {
            dialog.dismiss();
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        dialog.setContentView(view);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.getAttributes().windowAnimations =
                    android.R.style.Animation_InputMethod;
        }

        dialog.show();
    }

    // ── Saved accounts ─────────────────────────────────────────────

    private void populateSavedAccounts(LinearLayout container,
                                       String currentEmail, Dialog parentDialog) {
        container.removeAllViews();
        try {
            String json = getPrefs().getString(KEY_ACCOUNTS, "[]");
            JSONArray accounts = new JSONArray(json);

            for (int i = 0; i < accounts.length(); i++) {
                String email = accounts.getString(i);
                if (email.equals(currentEmail)) continue;

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(14), dp(12), dp(14), dp(12));
                row.setClickable(true);
                row.setFocusable(true);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                rowLp.setMargins(0, 0, 0, dp(4));
                row.setLayoutParams(rowLp);

                TextView avatar = new TextView(this);
                avatar.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
                avatar.setGravity(Gravity.CENTER);
                avatar.setText("🌼");
                avatar.setTextSize(18);
                avatar.setBackground(getResources().getDrawable(
                        R.drawable.circle_bg_yellow, getTheme()));
                row.addView(avatar);

                TextView emailTv = new TextView(this);
                emailTv.setText(email);
                emailTv.setTextSize(13);
                emailTv.setTextColor(Color.parseColor("#5C4040"));
                LinearLayout.LayoutParams emailLp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                emailLp.setMarginStart(dp(12));
                emailTv.setLayoutParams(emailLp);
                row.addView(emailTv);

                TextView switchTv = new TextView(this);
                switchTv.setText("switch");
                switchTv.setTextSize(12);
                switchTv.setTextColor(Color.parseColor("#C09090"));
                row.addView(switchTv);

                final String switchTo = email;
                row.setOnClickListener(v -> {
                    parentDialog.dismiss();
                    FirebaseAuth.getInstance().signOut();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.putExtra("switch_to_email", switchTo);
                    startActivity(intent);
                    finish();
                });

                container.addView(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Nickname dialog ────────────────────────────────────────────

    private void showNicknameDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(24), dp(24), dp(20));
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));

        TextView header = new TextView(this);
        header.setText("your nickname 🌸");
        header.setTextSize(18);
        header.setTextColor(Color.parseColor("#3D2C2C"));
        header.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        header.setPadding(0, 0, 0, dp(16));
        root.addView(header);

        EditText input = new EditText(this);
        input.setHint("enter a nickname");
        input.setTextColor(Color.parseColor("#3D2C2C"));
        input.setHintTextColor(Color.parseColor("#C09090"));
        input.setTextSize(15);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(Color.parseColor("#F0CCCC")));
        input.setPadding(dp(4), dp(8), dp(4), dp(8));
        String current = getPrefs().getString(KEY_NICKNAME, "");
        input.setText(current);
        input.setSelection(current.length());
        root.addView(input);

        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(20)));
        root.addView(spacer);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancelBtn = new TextView(this);
        cancelBtn.setText("cancel");
        cancelBtn.setTextSize(14);
        cancelBtn.setTextColor(Color.parseColor("#A08080"));
        cancelBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        cancelBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        btnRow.addView(cancelBtn);

        TextView saveBtn = new TextView(this);
        saveBtn.setText("save 🌸");
        saveBtn.setTextSize(14);
        saveBtn.setTextColor(Color.parseColor("#3D2C2C"));
        saveBtn.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        saveBtn.setBackgroundColor(Color.parseColor("#FFD6D6"));
        saveBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        saveLp.setMarginStart(dp(8));
        saveBtn.setLayoutParams(saveLp);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setOnClickListener(v -> {
            String nickname = input.getText().toString().trim();
            getPrefs().edit().putString(KEY_NICKNAME, nickname).apply();
            updateTagline();
            dialog.dismiss();
            Toast.makeText(this, "nickname saved 🌸", Toast.LENGTH_SHORT).show();
        });
        btnRow.addView(saveBtn);
        root.addView(btnRow);

        dialog.setContentView(root);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.getAttributes().windowAnimations =
                    android.R.style.Animation_InputMethod;
        }

        dialog.show();
    }

    // ── Save account ───────────────────────────────────────────────

    private void saveAccount(String email) {
        if (email == null) return;
        try {
            SharedPreferences prefs = getPrefs();
            String json = prefs.getString(KEY_ACCOUNTS, "[]");
            JSONArray accounts = new JSONArray(json);
            for (int i = 0; i < accounts.length(); i++) {
                if (accounts.getString(i).equals(email)) return;
            }
            accounts.put(email);
            prefs.edit().putString(KEY_ACCOUNTS, accounts.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Helpers ────────────────────────────────────────────────────

    private SharedPreferences getPrefs() {
        return getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(runnable);
    }
}