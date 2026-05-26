package com.example.kai;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ActiveAdapter extends RecyclerView.Adapter<ActiveAdapter.VH> {

    public interface OnCompleteListener {
        void onComplete(Task task);
    }

    private final Context            context;
    private final List<Task>         tasks;
    private final OnCompleteListener listener;

    private static final long WORK_MILLIS  = 45 * 60 * 1000L;
    private static final long BREAK_MILLIS =  5 * 60 * 1000L;

    public ActiveAdapter(Context context, List<Task> tasks, OnCompleteListener listener) {
        this.context  = context;
        this.tasks    = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.activity_item_active_task, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Task task = tasks.get(position);

        holder.title.setText(task.getTitle());

        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            holder.desc.setText(task.getDescription());
            holder.desc.setVisibility(View.VISIBLE);
        } else {
            holder.desc.setVisibility(View.GONE);
        }

        String activated = task.getActivatedAt() != null
                ? "started " + task.getActivatedAt() : "";
        holder.time.setText(activated);

        holder.doneBtn.setOnClickListener(v -> listener.onComplete(task));
        holder.timerBtn.setOnClickListener(v -> showTimerDialog(task));
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    private void showTimerDialog(Task task) {
        long elapsedMillis = 0;
        if (task.getActivatedAt() != null) {
            try {
                String yearPrefix = String.valueOf(
                        Calendar.getInstance().get(Calendar.YEAR)) + " ";
                SimpleDateFormat fmt = new SimpleDateFormat(
                        "yyyy dd MMM, HH:mm", Locale.getDefault());
                Date activatedDate = fmt.parse(yearPrefix + task.getActivatedAt());
                if (activatedDate != null) {
                    elapsedMillis = new Date().getTime() - activatedDate.getTime();
                    if (elapsedMillis < 0 || elapsedMillis > 24 * 60 * 60 * 1000L) {
                        elapsedMillis = 0;
                    }
                }
            } catch (ParseException e) {
                elapsedMillis = 0;
            }
        }

        long cycle           = WORK_MILLIS + BREAK_MILLIS;
        long positionInCycle = elapsedMillis % cycle;
        boolean inBreak      = positionInCycle >= WORK_MILLIS;
        long phaseElapsed    = inBreak ? positionInCycle - WORK_MILLIS : positionInCycle;
        long phaseTotal      = inBreak ? BREAK_MILLIS : WORK_MILLIS;
        long phaseRemaining  = Math.max(0, phaseTotal - phaseElapsed);

        long mins = phaseRemaining / 1000 / 60;
        long secs = (phaseRemaining / 1000) % 60;

        int pomodorosDone = (int) (elapsedMillis / cycle);
        if (pomodorosDone > 20) pomodorosDone = 20; // cap it

        long totalMins = elapsedMillis / 1000 / 60;
        long totalHrs  = totalMins / 60;
        totalMins      = totalMins % 60;

        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28), dp(28), dp(28), dp(28));
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));

        TextView emojiTv = new TextView(context);
        emojiTv.setText(inBreak ? "☕" : "🍅");
        emojiTv.setTextSize(48);
        emojiTv.setGravity(Gravity.CENTER);
        emojiTv.setPadding(0, 0, 0, dp(8));
        root.addView(emojiTv);

        TextView taskTv = new TextView(context);
        taskTv.setText(task.getTitle());
        taskTv.setTextSize(15);
        taskTv.setTextColor(Color.parseColor("#A08080"));
        taskTv.setGravity(Gravity.CENTER);
        taskTv.setTypeface(android.graphics.Typeface.SERIF);
        taskTv.setPadding(0, 0, 0, dp(16));
        root.addView(taskTv);

        TextView phaseTv = new TextView(context);
        phaseTv.setText(inBreak ? "on a break ☕" : "focus time 🍅");
        phaseTv.setTextSize(13);
        phaseTv.setTextColor(Color.parseColor("#C09090"));
        phaseTv.setGravity(Gravity.CENTER);
        phaseTv.setLetterSpacing(0.1f);
        phaseTv.setPadding(0, 0, 0, dp(8));
        root.addView(phaseTv);

        TextView remainingTv = new TextView(context);
        remainingTv.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
        remainingTv.setTextSize(48);
        remainingTv.setTextColor(Color.parseColor("#3D2C2C"));
        remainingTv.setTypeface(android.graphics.Typeface.SERIF,
                android.graphics.Typeface.BOLD);
        remainingTv.setGravity(Gravity.CENTER);
        remainingTv.setPadding(0, 0, 0, dp(4));
        root.addView(remainingTv);

        TextView remainLabelTv = new TextView(context);
        remainLabelTv.setText(inBreak ? "until break ends" : "until break time");
        remainLabelTv.setTextSize(12);
        remainLabelTv.setTextColor(Color.parseColor("#C09090"));
        remainLabelTv.setGravity(Gravity.CENTER);
        remainLabelTv.setPadding(0, 0, 0, dp(20));
        root.addView(remainLabelTv);

        View div = new View(context);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        divLp.setMargins(0, 0, 0, dp(16));
        div.setLayoutParams(divLp);
        div.setBackgroundColor(Color.parseColor("#F5EEEE"));
        root.addView(div);

        TextView totalTv = new TextView(context);
        String totalStr = totalHrs > 0
                ? String.format(Locale.getDefault(), "%dh %02dm working", totalHrs, totalMins)
                : String.format(Locale.getDefault(), "%dm working", totalMins);
        totalTv.setText(totalStr);
        totalTv.setTextSize(13);
        totalTv.setTextColor(Color.parseColor("#A08080"));
        totalTv.setGravity(Gravity.CENTER);
        totalTv.setPadding(0, 0, 0, dp(4));
        root.addView(totalTv);

        if (pomodorosDone > 0) {
            TextView pomTv = new TextView(context);
            StringBuilder dots = new StringBuilder();
            for (int i = 0; i < pomodorosDone; i++) dots.append("🍅");
            pomTv.setText(pomodorosDone + " pomodoro" +
                    (pomodorosDone > 1 ? "s" : "") + " done  " + dots);
            pomTv.setTextSize(13);
            pomTv.setTextColor(Color.parseColor("#A08080"));
            pomTv.setGravity(Gravity.CENTER);
            pomTv.setPadding(0, 0, 0, dp(20));
            root.addView(pomTv);
        } else {
            View spacer = new View(context);
            spacer.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(20)));
            root.addView(spacer);
        }

        TextView closeBtn = new TextView(context);
        closeBtn.setText("got it 🌸");
        closeBtn.setTextSize(15);
        closeBtn.setTextColor(Color.parseColor("#3D2C2C"));
        closeBtn.setTypeface(android.graphics.Typeface.SERIF,
                android.graphics.Typeface.BOLD);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setBackgroundColor(Color.parseColor("#FFD6D6"));
        closeBtn.setPadding(dp(24), dp(12), dp(24), dp(12));
        closeBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        root.addView(closeBtn);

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

    private int dp(int v) {
        return (int) (v * context.getResources().getDisplayMetrics().density);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, desc, time, doneBtn, timerBtn;

        VH(View v) {
            super(v);
            title    = v.findViewById(R.id.activeTaskTitle);
            desc     = v.findViewById(R.id.activeTaskDesc);
            time     = v.findViewById(R.id.activeTaskTime);
            doneBtn  = v.findViewById(R.id.doneBtn);
            timerBtn = v.findViewById(R.id.timerBtn);
        }
    }
}