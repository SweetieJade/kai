package com.example.kai;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class JournalActivity extends AppCompatActivity {

    private RecyclerView     journalList;
    private ScrollView       calendarScroll;
    private LinearLayout     calendarContainer;
    private TextView         listToggleBtn, calendarToggleBtn;

    private JournalAdapter   adapter;
    private List<JournalEntry> entries = new ArrayList<>();
    private JournalRepository repo;

    private boolean showingList = true;
    private boolean unlocked    = false;

    private final SimpleDateFormat monthFmt =
            new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
    private final SimpleDateFormat keyFmt =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    // PIN launcher
    private final ActivityResultLauncher<Intent> pinLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            unlocked = true;
                            loadEntries();
                        } else {
                            finish(); // Didn't unlock — go back
                        }
                    });

    // New entry launcher
    private final ActivityResultLauncher<Intent> newEntryLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> loadEntries()); // Refresh after writing

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal);

        repo = new JournalRepository();

        journalList       = findViewById(R.id.journalList);
        calendarScroll    = findViewById(R.id.calendarScroll);
        calendarContainer = findViewById(R.id.calendarContainer);
        listToggleBtn     = findViewById(R.id.listToggleBtn);
        calendarToggleBtn = findViewById(R.id.calendarToggleBtn);

        journalList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new JournalAdapter(this, entries, entry -> {
            // Open entry for editing
            Intent intent = new Intent(this, JournalEntryActivity.class);
            intent.putExtra(JournalEntryActivity.EXTRA_ENTRY_ID,   entry.getId());
            intent.putExtra(JournalEntryActivity.EXTRA_ENTRY_TEXT, entry.getText());
            intent.putExtra(JournalEntryActivity.EXTRA_ENTRY_TYPE, entry.getType());
            intent.putExtra(JournalEntryActivity.EXTRA_PROMPT,     entry.getPrompt());
            newEntryLauncher.launch(intent);
        });
        journalList.setAdapter(adapter);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());
        findViewById(R.id.helpBtn).setOnClickListener(v -> showGuide());
        findViewById(R.id.newEntryBtn).setOnClickListener(v -> showNewEntryOptions());

        listToggleBtn.setOnClickListener(v -> switchToList());
        calendarToggleBtn.setOnClickListener(v -> switchToCalendar());

        // PIN check
        if (!PinLockActivity.hasPinSet(this)) {
            // First time — set up PIN
            Intent intent = new Intent(this, PinLockActivity.class);
            intent.putExtra("mode", PinLockActivity.MODE_SETUP);
            pinLauncher.launch(intent);
        } else {
            // Unlock
            Intent intent = new Intent(this, PinLockActivity.class);
            intent.putExtra("mode", PinLockActivity.MODE_UNLOCK);
            pinLauncher.launch(intent);
        }

        // Guide
        if (!GuideManager.hasSeenGuide(this, "journal")) {
            journalList.postDelayed(this::showGuide, 600);
        }
    }

    // ── Guide ──────────────────────────────────────────────────────

    private void showGuide() {
        GuideManager.GuideStep[] steps = {
                new GuideManager.GuideStep("📔", "your journal",
                        "this is your private space.\nwrite freely or follow a daily prompt.\nyour entries are protected by PIN."),
                new GuideManager.GuideStep("✨", "guided prompts",
                        "tap + and choose 'prompted'\nto get today's writing prompt.\na new one appears every day."),
                new GuideManager.GuideStep("📝", "free write",
                        "choose 'free write' to open\na blank page and write whatever\nis on your mind."),
                new GuideManager.GuideStep("📷", "add photos",
                        "you can attach a photo to\nany entry to remember a moment.\nphotos are saved on your device."),
                new GuideManager.GuideStep("🗓", "calendar view",
                        "toggle to calendar view to see\nwhich days you've journaled\nover the past 3 months.")
        };
        GuideManager.showGuide(this, "journal", steps);
    }

    // ── New entry options ──────────────────────────────────────────

    private void showNewEntryOptions() {
        if (!unlocked) return;

        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));

        TextView title = new TextView(this);
        title.setText("new entry");
        title.setTextSize(18);
        title.setTextColor(Color.parseColor("#3D2C2C"));
        title.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        title.setPadding(0, 0, 0, dp(20));
        root.addView(title);

        // Free write option
        LinearLayout freeCard = makeOptionRow("📝", "free write",
                "blank page, your words");
        freeCard.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(this, JournalEntryActivity.class);
            intent.putExtra(JournalEntryActivity.EXTRA_ENTRY_TYPE, JournalEntry.TYPE_FREE);
            newEntryLauncher.launch(intent);
        });
        root.addView(freeCard);

        root.addView(spacer(10));

        // Prompted option
        String todayPrompt = JournalRepository.getDailyPrompt();
        LinearLayout promptedCard = makeOptionRow("✨", "today's prompt",
                todayPrompt);
        promptedCard.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(this, JournalEntryActivity.class);
            intent.putExtra(JournalEntryActivity.EXTRA_ENTRY_TYPE, JournalEntry.TYPE_PROMPTED);
            intent.putExtra(JournalEntryActivity.EXTRA_PROMPT, todayPrompt);
            newEntryLauncher.launch(intent);
        });
        root.addView(promptedCard);

        dialog.setContentView(root);

        android.view.Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            window.setLayout(android.view.WindowManager.LayoutParams.MATCH_PARENT,
                    android.view.WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.getAttributes().windowAnimations =
                    android.R.style.Animation_InputMethod;
        }
        dialog.show();
    }

    // ── Load entries ───────────────────────────────────────────────

    private void loadEntries() {
        if (!unlocked) return;

        repo.loadAll(new JournalRepository.OnLoadListener() {
            @Override
            public void onLoaded(List<JournalEntry> loaded) {
                entries.clear();
                entries.addAll(loaded);
                adapter.notifyDataSetChanged();
                if (!showingList) buildCalendar();
            }

            @Override
            public void onError(Exception e) {}
        });
    }

    // ── Toggle ─────────────────────────────────────────────────────

    private void switchToList() {
        showingList = true;
        journalList.setVisibility(View.VISIBLE);
        calendarScroll.setVisibility(View.GONE);
        setToggleActive(listToggleBtn, calendarToggleBtn);
    }

    private void switchToCalendar() {
        showingList = false;
        journalList.setVisibility(View.GONE);
        calendarScroll.setVisibility(View.VISIBLE);
        setToggleActive(calendarToggleBtn, listToggleBtn);
        buildCalendar();
    }

    private void setToggleActive(TextView active, TextView inactive) {
        GradientDrawable activeBg = new GradientDrawable();
        activeBg.setColor(Color.parseColor("#FFD6D6"));
        activeBg.setCornerRadius(dp(20));
        active.setBackground(activeBg);
        active.setTextColor(Color.parseColor("#3D2C2C"));

        inactive.setBackground(null);
        inactive.setTextColor(Color.parseColor("#A08080"));
    }

    // ── Calendar ───────────────────────────────────────────────────

    private void buildCalendar() {
        calendarContainer.removeAllViews();

        // Build dateKey → hasEntry map
        Map<String, Boolean> entryDays = new HashMap<>();
        for (JournalEntry e : entries) {
            if (e.getDateKey() != null) entryDays.put(e.getDateKey(), true);
        }

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -2);
        cal.set(Calendar.DAY_OF_MONTH, 1);

        Calendar today = Calendar.getInstance();

        for (int m = 0; m < 3; m++) {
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
            calendarContainer.addView(monthLabel);

            // Day headers
            String[] days = {"S","M","T","W","T","F","S"};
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
                h.setLayoutParams(new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                headerRow.addView(h);
            }
            calendarContainer.addView(headerRow);

            int daysInMonth    = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
            int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1;

            List<String> cells = new ArrayList<>();
            for (int b = 0; b < firstDayOfWeek; b++) cells.add(null);
            for (int d = 1; d <= daysInMonth; d++) {
                cal.set(Calendar.DAY_OF_MONTH, d);
                cells.add(keyFmt.format(cal.getTime()));
            }
            while (cells.size() % 7 != 0) cells.add(null);

            for (int row = 0; row < cells.size() / 7; row++) {
                LinearLayout weekRow = new LinearLayout(this);
                weekRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams wrLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                wrLp.setMargins(0, dp(4), 0, dp(4));
                weekRow.setLayoutParams(wrLp);

                for (int col = 0; col < 7; col++) {
                    String key = cells.get(row * 7 + col);
                    weekRow.addView(buildDayCell(key, entryDays, today));
                }
                calendarContainer.addView(weekRow);
            }

            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.add(Calendar.MONTH, 1);
        }
    }

    private View buildDayCell(String dateKey, Map<String, Boolean> entryDays,
                              Calendar today) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER);
        cell.setLayoutParams(new LinearLayout.LayoutParams(0, dp(48), 1f));

        if (dateKey == null) return cell;

        String dayNum = dateKey.substring(8).replaceFirst("^0", "");
        String todayKey = keyFmt.format(today.getTime());
        boolean isToday  = dateKey.equals(todayKey);
        boolean isFuture = dateKey.compareTo(todayKey) > 0;
        boolean hasEntry = entryDays.containsKey(dateKey);

        LinearLayout circle = new LinearLayout(this);
        circle.setGravity(Gravity.CENTER);
        circle.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));

        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);

        if (isFuture) {
            gd.setColor(Color.TRANSPARENT);
        } else if (hasEntry) {
            gd.setColor(Color.parseColor("#FCE4EC"));
            if (isToday) gd.setStroke(dp(2), Color.parseColor("#FFB3B3"));
        } else {
            gd.setColor(Color.parseColor("#F5EEEE"));
            if (isToday) gd.setStroke(dp(2), Color.parseColor("#FFB3B3"));
        }
        circle.setBackground(gd);

        TextView numTv = new TextView(this);
        numTv.setText(hasEntry ? "📔" : dayNum);
        numTv.setTextSize(hasEntry ? 14 : 11);
        numTv.setTextColor(isFuture ? Color.parseColor("#E0CCCC")
                : isToday ? Color.parseColor("#FFB3B3")
                : Color.parseColor("#C09090"));
        numTv.setGravity(Gravity.CENTER);
        circle.addView(numTv);
        cell.addView(circle);

        // Click to filter entries for that day
        if (hasEntry) {
            final String dk = dateKey;
            cell.setClickable(true);
            cell.setOnClickListener(v -> {
                switchToList();
                // Scroll to first entry for this day — basic highlight
            });
        }

        return cell;
    }

    // ── Helpers ────────────────────────────────────────────────────

    private LinearLayout makeOptionRow(String emoji, String title, String subtitle) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(getResources().getDrawable(
                android.R.drawable.list_selector_background, getTheme()));
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        row.setClickable(true);
        row.setFocusable(true);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#FFF0F0"));
        bg.setCornerRadius(dp(16));
        row.setBackground(bg);

        TextView emojiTv = new TextView(this);
        emojiTv.setText(emoji);
        emojiTv.setTextSize(22);
        emojiTv.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        emojiTv.setGravity(Gravity.CENTER);
        row.addView(emojiTv);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textLp.setMarginStart(dp(12));
        textCol.setLayoutParams(textLp);

        TextView titleTv = new TextView(this);
        titleTv.setText(title);
        titleTv.setTextSize(15);
        titleTv.setTextColor(Color.parseColor("#3D2C2C"));
        titleTv.setTypeface(android.graphics.Typeface.SERIF,
                android.graphics.Typeface.BOLD);
        textCol.addView(titleTv);

        TextView subtitleTv = new TextView(this);
        subtitleTv.setText(subtitle);
        subtitleTv.setTextSize(12);
        subtitleTv.setTextColor(Color.parseColor("#A08080"));
        subtitleTv.setMaxLines(2);
        subtitleTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        textCol.addView(subtitleTv);

        row.addView(textCol);
        return row;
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