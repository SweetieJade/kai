package com.example.kai;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView sliderText, headerTagline;
    private TextView statJournalDays, statAvgSleep, statEmotionDays;
    private final Handler handler = new Handler();
    private int index = 0;

    private final String[] messages = {
            "You are doing amazing 🌷",
            "Small steps still count ✨",
            "Take care of yourself 💌",
            "Rest is productive too 🌙"
    };

    private final Runnable runnable = new Runnable() {
        @Override public void run() {
            if (sliderText != null) {
                sliderText.setText(messages[index]);
                index = (index + 1) % messages.length;
                handler.postDelayed(this, 3000);
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sliderText      = view.findViewById(R.id.sliderText);
        headerTagline   = view.findViewById(R.id.headerTagline);
        statJournalDays = view.findViewById(R.id.statJournalDays);
        statAvgSleep    = view.findViewById(R.id.statAvgSleep);
        statEmotionDays = view.findViewById(R.id.statEmotionDays);

        String nickname = requireActivity()
                .getSharedPreferences("kai_prefs", android.content.Context.MODE_PRIVATE)
                .getString("nickname", null);
        if (nickname != null && !nickname.isEmpty()) {
            headerTagline.setText("hi, " + nickname + " 🌿");
        }

        handler.post(runnable);

        view.findViewById(R.id.todoCard).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), TodoActivity.class)));
        view.findViewById(R.id.emotionCard).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), EmotionActivity.class)));
        view.findViewById(R.id.sleepCard).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), SleepActivity.class)));
        view.findViewById(R.id.journalCard).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), JournalActivity.class)));

        loadStats();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        // Journal days
        new JournalRepository().loadAll(new JournalRepository.OnLoadListener() {
            @Override
            public void onLoaded(List<JournalEntry> entries) {
                // Count unique days
                java.util.Set<String> days = new java.util.HashSet<>();
                for (JournalEntry e : entries) {
                    if (e.getDateKey() != null) days.add(e.getDateKey());
                }
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (statJournalDays != null)
                            statJournalDays.setText(String.valueOf(days.size()));
                    });
                }
            }
            @Override public void onError(Exception e) {}
        });

        // Sleep avg
        new SleepRepository().loadAll(new SleepRepository.OnLoadListener() {
            @Override
            public void onLoaded(List<SleepEntry> entries) {
                if (entries.isEmpty()) return;
                float total = 0;
                for (SleepEntry e : entries) total += e.getHours();
                float avg = total / entries.size();
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (statAvgSleep != null)
                            statAvgSleep.setText(String.format(Locale.getDefault(),
                                    "%.1f", avg));
                    });
                }
            }
            @Override public void onError(Exception e) {}
        });

        // Emotion days
        new EmotionRepository().loadPast3Months(new EmotionRepository.OnLoadListener() {
            @Override
            public void onLoaded(List<EmotionEntry> entries) {
                java.util.Set<String> days = new java.util.HashSet<>();
                for (EmotionEntry e : entries) {
                    if (e.getDateKey() != null) days.add(e.getDateKey());
                }
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (statEmotionDays != null)
                            statEmotionDays.setText(String.valueOf(days.size()));
                    });
                }
            }
            @Override public void onError(Exception e) {}
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(runnable);
        sliderText = null;
    }
}