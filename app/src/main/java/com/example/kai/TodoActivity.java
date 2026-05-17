package com.example.kai;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TodoActivity extends AppCompatActivity
        implements TodoAdapter.OnTaskActionListener, ActiveAdapter.OnCompleteListener {

    RecyclerView     rvTodo, rvActive;
    TextView         fabCompleted, addTaskBtn, helpBtn, backBtn;
    DatabaseHelper   dbHelper;

    List<Task> todoList      = new ArrayList<>();
    List<Task> activeList    = new ArrayList<>();
    List<Task> completedList = new ArrayList<>();

    TodoAdapter   todoAdapter;
    ActiveAdapter activeAdapter;

    private final SimpleDateFormat fmt =
            new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault());

    // ── Lifecycle ──────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo);

        dbHelper = new DatabaseHelper(this);

        rvTodo       = findViewById(R.id.todoTasksList);
        rvActive     = findViewById(R.id.activeTasksList);
        fabCompleted = findViewById(R.id.completedFlowerBtn);
        addTaskBtn   = findViewById(R.id.addTaskBtn);
        helpBtn      = findViewById(R.id.helpBtn);
        backBtn      = findViewById(R.id.backButton);

        rvTodo.setLayoutManager(new LinearLayoutManager(this));
        rvActive.setLayoutManager(new LinearLayoutManager(this));

        todoAdapter   = new TodoAdapter(this, todoList, this);
        activeAdapter = new ActiveAdapter(this, activeList, this);

        rvTodo.setAdapter(todoAdapter);
        rvActive.setAdapter(activeAdapter);

        loadTasks();

        backBtn.setOnClickListener(v -> finish());
        addTaskBtn.setOnClickListener(v -> showAddTaskDialog());
        fabCompleted.setOnClickListener(v -> showCompletedDialog());
        helpBtn.setOnClickListener(v -> showTodoGuide());

        makeDraggable(fabCompleted);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });

        if (!GuideManager.hasSeenGuide(this, "todo")) {
            fabCompleted.postDelayed(this::showTodoGuide, 400);
        }
    }

    // ── Load tasks from DB ─────────────────────────────────────────

    private void loadTasks() {
        todoList.clear();
        activeList.clear();
        completedList.clear();

        SQLiteDatabase db     = dbHelper.getReadableDatabase();
        Cursor         cursor = db.query(DatabaseHelper.TABLE_TASKS,
                null, null, null, null, null, null);

        while (cursor.moveToNext()) {
            int    id          = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ID));
            String title       = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_TEXT));
            String desc        = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_DESC));
            int    status      = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_STATUS));
            String activatedAt = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ACTIVATED_AT));
            String completedAt = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_COMPLETED_AT));

            Task task = new Task(id, title, desc, status, activatedAt, completedAt);

            if (status == Task.STATUS_TODO)           todoList.add(task);
            else if (status == Task.STATUS_ACTIVE)    activeList.add(task);
            else if (status == Task.STATUS_COMPLETED) completedList.add(task);
        }

        cursor.close();
        db.close();

        todoAdapter.notifyDataSetChanged();
        activeAdapter.notifyDataSetChanged();
    }

    // ── Guide ──────────────────────────────────────────────────────

    private void showTodoGuide() {
        GuideManager.GuideStep[] steps = {
                new GuideManager.GuideStep("📝", "welcome to to-do!",
                        "this is your personal task space.\nlet's show you how it works."),
                new GuideManager.GuideStep("➕", "add a task",
                        "tap + in the top right to create\na new task with a title and\noptional description."),
                new GuideManager.GuideStep("▶", "activate it",
                        "when you're ready to work on a task,\ntap activate to move it to\nthe active now section."),
                new GuideManager.GuideStep("✏", "edit anytime",
                        "tap the pencil to edit a task's\ntitle or description at any time."),
                new GuideManager.GuideStep("🌸", "track your wins",
                        "once done, tap ✓ complete.\nthe floating flower shows all\nyour completed tasks with timestamps!")
        };
        GuideManager.showGuide(this, "todo", steps);
    }

    // ── Add task dialog ────────────────────────────────────────────

    private void showAddTaskDialog() {
        showInputDialog(null, null, "new task 🌱", "add", (title, desc) -> {
            SQLiteDatabase db     = dbHelper.getWritableDatabase();
            ContentValues  values = new ContentValues();
            values.put(DatabaseHelper.COL_TASK_TEXT,   title);
            values.put(DatabaseHelper.COL_TASK_DESC,   desc);
            values.put(DatabaseHelper.COL_TASK_STATUS, Task.STATUS_TODO);
            db.insert(DatabaseHelper.TABLE_TASKS, null, values);
            db.close();
            loadTasks();
            Toast.makeText(this, "task added 📝", Toast.LENGTH_SHORT).show();
        });
    }

    // ── Edit ───────────────────────────────────────────────────────

    @Override
    public void onEdit(Task task) {
        showInputDialog(task.getTitle(), task.getDescription(), "edit task ✏️", "save", (title, desc) ->
                showConfirmDialog(
                        "✏️", "save changes?",
                        "are you sure you want to update\n\"" + task.getTitle() + "\"?",
                        "#FFF9C4", "yes, save", () -> {
                            SQLiteDatabase db     = dbHelper.getWritableDatabase();
                            ContentValues  values = new ContentValues();
                            values.put(DatabaseHelper.COL_TASK_TEXT, title);
                            values.put(DatabaseHelper.COL_TASK_DESC, desc);
                            db.update(DatabaseHelper.TABLE_TASKS, values,
                                    DatabaseHelper.COL_TASK_ID + "=?",
                                    new String[]{String.valueOf(task.getId())});
                            db.close();
                            loadTasks();
                            Toast.makeText(this, "task updated ✅", Toast.LENGTH_SHORT).show();
                        }
                )
        );
    }

    // ── Activate ───────────────────────────────────────────────────

    @Override
    public void onActivate(Task task) {
        showConfirmDialog(
                "⚡", "activate task?",
                "ready to work on\n\"" + task.getTitle() + "\"?",
                "#E8F5E9", "yes, activate!", () -> {
                    SQLiteDatabase db     = dbHelper.getWritableDatabase();
                    ContentValues  values = new ContentValues();
                    values.put(DatabaseHelper.COL_TASK_STATUS,       Task.STATUS_ACTIVE);
                    values.put(DatabaseHelper.COL_TASK_ACTIVATED_AT, fmt.format(new Date()));
                    db.update(DatabaseHelper.TABLE_TASKS, values,
                            DatabaseHelper.COL_TASK_ID + "=?",
                            new String[]{String.valueOf(task.getId())});
                    db.close();
                    loadTasks();
                    Toast.makeText(this, "let's go! ⚡", Toast.LENGTH_SHORT).show();
                }
        );
    }

    // ── Complete ───────────────────────────────────────────────────

    @Override
    public void onComplete(Task task) {
        showConfirmDialog(
                "🌸", "mark as done?",
                "you finished\n\"" + task.getTitle() + "\"?\nthat's amazing!",
                "#FCE4EC", "yes, i'm done!", () -> {
                    SQLiteDatabase db     = dbHelper.getWritableDatabase();
                    ContentValues  values = new ContentValues();
                    values.put(DatabaseHelper.COL_TASK_STATUS,       Task.STATUS_COMPLETED);
                    values.put(DatabaseHelper.COL_TASK_COMPLETED_AT, fmt.format(new Date()));
                    db.update(DatabaseHelper.TABLE_TASKS, values,
                            DatabaseHelper.COL_TASK_ID + "=?",
                            new String[]{String.valueOf(task.getId())});
                    db.close();
                    loadTasks();
                    Toast.makeText(this, "great job! 🌸", Toast.LENGTH_SHORT).show();
                }
        );
    }

    // ── Completed tasks dialog ─────────────────────────────────────

    private void showCompletedDialog() {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(24));
        root.setBackgroundColor(Color.parseColor("#FFF0F0"));

        TextView header = makeText("completed 🌸", 20, "#3D2C2C", true);
        header.setPadding(0, 0, 0, dp(16));
        root.addView(header);

        if (completedList.isEmpty()) {
            root.addView(makeText("nothing completed yet ✨\nkeep going!", 14, "#A08080", false));
        } else {
            for (Task t : completedList) {
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setBackgroundColor(Color.parseColor("#FFFFFF"));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 0, 0, dp(10));
                card.setLayoutParams(lp);
                card.setPadding(dp(14), dp(12), dp(14), dp(12));

                TextView title = makeText("✓  " + t.getTitle(), 14, "#A08080", false);
                title.setPaintFlags(title.getPaintFlags() |
                        android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                card.addView(title);

                String times = "started " + safe(t.getActivatedAt())
                        + "  ·  done " + safe(t.getCompletedAt());
                TextView timeTv = makeText(times, 11, "#C0A0A0", false);
                timeTv.setPadding(dp(20), dp(2), 0, 0);
                card.addView(timeTv);

                root.addView(card);
            }
        }

        // Close button
        TextView closeBtn = makeText("close", 14, "#A08080", false);
        closeBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        closeLp.setMargins(0, dp(16), 0, 0);
        closeBtn.setLayoutParams(closeLp);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        root.addView(closeBtn);

        dialog.setContentView(root);
        styleBottomDialog(dialog);
        dialog.show();
    }

    // ── Styled input dialog ────────────────────────────────────────

    private void showInputDialog(String existingTitle, String existingDesc,
                                 String heading, String btnLabel,
                                 OnInputDone onDone) {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(24), dp(24), dp(20));
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));

        TextView header = makeText(heading, 18, "#3D2C2C", true);
        header.setPadding(0, 0, 0, dp(16));
        root.addView(header);

        EditText titleField = new EditText(this);
        titleField.setHint("task title");
        titleField.setTextColor(Color.parseColor("#3D2C2C"));
        titleField.setHintTextColor(Color.parseColor("#C09090"));
        titleField.setTextSize(15);
        titleField.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(Color.parseColor("#F0CCCC")));
        titleField.setPadding(dp(4), dp(8), dp(4), dp(8));
        if (existingTitle != null) titleField.setText(existingTitle);
        root.addView(titleField);

        root.addView(spacer(12));

        EditText descField = new EditText(this);
        descField.setHint("description (optional)");
        descField.setTextColor(Color.parseColor("#3D2C2C"));
        descField.setHintTextColor(Color.parseColor("#C09090"));
        descField.setTextSize(14);
        descField.setMinLines(2);
        descField.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(Color.parseColor("#F0CCCC")));
        descField.setPadding(dp(4), dp(8), dp(4), dp(8));
        if (existingDesc != null) descField.setText(existingDesc);
        root.addView(descField);

        root.addView(spacer(20));

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancelBtn = makeText("cancel", 14, "#A08080", false);
        cancelBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        cancelBtn.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        btnRow.addView(cancelBtn);

        TextView saveBtn = makeText(btnLabel + " 🌸", 14, "#3D2C2C", true);
        saveBtn.setBackgroundColor(Color.parseColor("#FFD6D6"));
        saveBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        saveLp.setMarginStart(dp(8));
        saveBtn.setLayoutParams(saveLp);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setOnClickListener(v -> {
            String t = titleField.getText().toString().trim();
            if (t.isEmpty()) {
                Toast.makeText(this, "please add a title 🌿", Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            onDone.done(t, descField.getText().toString().trim());
        });
        btnRow.addView(saveBtn);
        root.addView(btnRow);

        dialog.setContentView(root);
        styleBottomDialog(dialog);
        dialog.show();
    }

    // ── Styled confirmation dialog ─────────────────────────────────

    private void showConfirmDialog(String emoji, String title, String message,
                                   String cardColor, String confirmLabel,
                                   Runnable onConfirm) {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28), dp(28), dp(28), dp(24));
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));

        // Emoji
        TextView emojiTv = makeText(emoji, 48, "#000000", false);
        emojiTv.setGravity(Gravity.CENTER);
        emojiTv.setPadding(0, 0, 0, dp(12));
        root.addView(emojiTv);

        // Title
        TextView titleTv = makeText(title, 18, "#3D2C2C", true);
        titleTv.setGravity(Gravity.CENTER);
        titleTv.setPadding(0, 0, 0, dp(8));
        root.addView(titleTv);

        // Message
        TextView msgTv = makeText(message, 13, "#A08080", false);
        msgTv.setGravity(Gravity.CENTER);
        msgTv.setPadding(0, 0, 0, dp(24));
        root.addView(msgTv);

        // Confirm button
        TextView confirmBtn = makeText(confirmLabel, 15, "#3D2C2C", true);
        confirmBtn.setGravity(Gravity.CENTER);
        confirmBtn.setBackgroundColor(Color.parseColor(cardColor));
        confirmBtn.setPadding(dp(20), dp(12), dp(20), dp(12));
        confirmBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        confirmBtn.setOnClickListener(v -> {
            dialog.dismiss();
            onConfirm.run();
        });
        root.addView(confirmBtn);

        root.addView(spacer(8));

        // Cancel
        TextView cancelBtn = makeText("not yet", 13, "#C09090", false);
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setPadding(0, dp(8), 0, 0);
        cancelBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        root.addView(cancelBtn);

        dialog.setContentView(root);
        styleBottomDialog(dialog);
        dialog.show();
    }

    // ── Floating flower drag ───────────────────────────────────────

    @SuppressLint("ClickableViewAccessibility")
    private void makeDraggable(View view) {
        final float[] dX = {0}, dY = {0};
        final boolean[] moved = {false};

        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    dX[0] = v.getX() - event.getRawX();
                    dY[0] = v.getY() - event.getRawY();
                    moved[0] = false;
                    break;
                case MotionEvent.ACTION_MOVE:
                    v.setX(event.getRawX() + dX[0]);
                    v.setY(event.getRawY() + dY[0]);
                    moved[0] = true;
                    break;
                case MotionEvent.ACTION_UP:
                    if (!moved[0]) v.performClick();
                    break;
            }
            return true;
        });
    }

    // ── Helpers ────────────────────────────────────────────────────

    private void styleBottomDialog(android.app.Dialog dialog) {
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

    private String safe(String s) {
        return s != null ? s : "--";
    }

    interface OnInputDone {
        void done(String title, String description);
    }
}