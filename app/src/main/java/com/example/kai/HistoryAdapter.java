package com.example.kai;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {

    private final Context           context;
    private final List<HistoryItem> items;

    private final int[] flowerDrawables = {
            R.drawable.flower_rose,
            R.drawable.flower_lavender,
            R.drawable.flower_dahila,
            R.drawable.flower_lotus,
            R.drawable.flower_peony,
            R.drawable.flower_daisy,
            R.drawable.flower_sunflower
    };

    public HistoryAdapter(Context context, List<HistoryItem> items) {
        this.context = context;
        this.items   = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.activity_item_history_entry, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        HistoryItem item = items.get(position);

        h.dateLabel.setText(item.dateLabel);

        // Emotion
        if (item.hasEmotion) {
            h.emotionRow.setVisibility(View.VISIBLE);
            h.historyFlower.setImageResource(flowerDrawables[item.emotionLevel - 1]);
            h.emotionLabel.setText(item.emotionLabel);
            h.emotionTime.setText(item.emotionTime);
            h.emotionTag.setText(EmotionEntry.TYPE_MOOD.equals(item.emotionType)
                    ? "today's mood" : "emotion");
        } else {
            h.emotionRow.setVisibility(View.GONE);
        }

        // Divider 1
        h.divider.setVisibility(item.hasEmotion && item.hasJournal
                ? View.VISIBLE : View.GONE);

        // Journal
        if (item.hasJournal) {
            h.journalRow.setVisibility(View.VISIBLE);
            h.journalPreview.setText(item.journalPreview);
            h.journalTime.setText(item.journalTime);
        } else {
            h.journalRow.setVisibility(View.GONE);
        }

        // Divider 2
        boolean showDiv2 = (item.hasEmotion || item.hasJournal) && item.hasSleep;
        h.divider2.setVisibility(showDiv2 ? View.VISIBLE : View.GONE);

        // Sleep
        if (item.hasSleep) {
            h.sleepRow.setVisibility(View.VISIBLE);
            h.sleepHours.setText(String.format(Locale.getDefault(),
                    "%.1f hours", item.sleepHours));
            String times = "";
            if (item.sleepTime != null && !item.sleepTime.isEmpty()
                    && item.wakeTime != null && !item.wakeTime.isEmpty()) {
                times = item.sleepTime + " → " + item.wakeTime;
            }
            h.sleepTimes.setText(times);
            h.sleepQuality.setText(SleepEntry.qualityLabel(item.sleepQuality));
        } else {
            h.sleepRow.setVisibility(View.GONE);
        }

        // Tasks
        if (item.hasTasks && item.tasksCompleted > 0) {
            h.tasksRow.setVisibility(View.VISIBLE);
            h.tasksSummary.setText(item.tasksCompleted
                    + " task" + (item.tasksCompleted > 1 ? "s" : "") + " completed ✅");
        } else {
            h.tasksRow.setVisibility(View.GONE);
        }
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView     dateLabel, emotionLabel, emotionTime, emotionTag;
        TextView     journalPreview, journalTime, tasksSummary;
        TextView     sleepHours, sleepTimes, sleepQuality;
        ImageView    historyFlower;
        LinearLayout emotionRow, journalRow, tasksRow, sleepRow;
        View         divider, divider2;

        VH(View v) {
            super(v);
            dateLabel      = v.findViewById(R.id.historyDate);
            emotionRow     = v.findViewById(R.id.emotionRow);
            historyFlower  = v.findViewById(R.id.historyFlower);
            emotionLabel   = v.findViewById(R.id.historyEmotionLabel);
            emotionTime    = v.findViewById(R.id.historyEmotionTime);
            emotionTag     = v.findViewById(R.id.historyEmotionTag);
            divider        = v.findViewById(R.id.historyDivider);
            divider2       = v.findViewById(R.id.historyDivider2);
            journalRow     = v.findViewById(R.id.journalRow);
            journalPreview = v.findViewById(R.id.historyJournalPreview);
            journalTime    = v.findViewById(R.id.historyJournalTime);
            sleepRow       = v.findViewById(R.id.sleepRow);
            sleepHours     = v.findViewById(R.id.historySleepHours);
            sleepTimes     = v.findViewById(R.id.historySleepTimes);
            sleepQuality   = v.findViewById(R.id.historySleepQuality);
            tasksRow       = v.findViewById(R.id.tasksRow);
            tasksSummary   = v.findViewById(R.id.historyTasksSummary);
        }
    }
}