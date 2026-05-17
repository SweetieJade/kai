package com.example.kai;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HistoryFragment extends Fragment {

    private RecyclerView   historyList;
    private HistoryAdapter adapter;
    private final List<HistoryItem> items = new ArrayList<>();

    private final SimpleDateFormat displayFmt =
            new SimpleDateFormat("MMMM d", Locale.getDefault());
    private final SimpleDateFormat timeFmt =
            new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        historyList = view.findViewById(R.id.historyList);
        historyList.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new HistoryAdapter(getContext(), items);
        historyList.setAdapter(adapter);
        loadHistory();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistory();
    }

    private void loadHistory() {
        items.clear();
        Map<String, HistoryItem> dayMap = new HashMap<>();

        EmotionRepository emotionRepo = new EmotionRepository();
        JournalRepository journalRepo = new JournalRepository();
        Sleeprepository   sleepRepo   = new Sleeprepository();

        // Step 1: load emotions
        emotionRepo.loadPast3Months(new EmotionRepository.OnLoadListener() {
            @Override
            public void onLoaded(List<EmotionEntry> entries) {
                for (EmotionEntry e : entries) {
                    String key = e.getDateKey();
                    if (key == null) continue;
                    HistoryItem item = getOrCreate(dayMap, key);
                    if (!item.hasEmotion || EmotionEntry.TYPE_MOOD.equals(e.getType())) {
                        item.hasEmotion   = true;
                        item.emotionLevel = e.getLevel();
                        item.emotionFlower= e.getFlowerType();
                        item.emotionLabel = EmotionEntry.labelFromLevel(e.getLevel());
                        item.emotionType  = e.getType();
                        item.emotionTime  = e.getTimestamp() != null
                                ? timeFmt.format(e.getTimestamp().toDate()) : "";
                    }
                }

                // Step 2: load journals
                journalRepo.loadPast3Months(new JournalRepository.OnLoadListener() {
                    @Override
                    public void onLoaded(List<JournalEntry> jEntries) {
                        for (JournalEntry j : jEntries) {
                            String key = j.getDateKey();
                            if (key == null) continue;
                            HistoryItem item = getOrCreate(dayMap, key);
                            if (!item.hasJournal) {
                                item.hasJournal     = true;
                                item.journalPreview = j.getText() != null ? j.getText() : "";
                                item.journalTime    = j.getTimestamp() != null
                                        ? timeFmt.format(j.getTimestamp().toDate()) : "";
                            }
                        }

                        // Step 3: load sleep
                        sleepRepo.loadPast3Months(new Sleeprepository.OnLoadListener() {
                            @Override
                            public void onLoaded(List<SleepEntry> sEntries) {
                                for (SleepEntry s : sEntries) {
                                    String key = s.getDateKey();
                                    if (key == null) continue;
                                    HistoryItem item = getOrCreate(dayMap, key);
                                    if (!item.hasSleep) {
                                        item.hasSleep    = true;
                                        item.sleepHours  = s.getHours();
                                        item.sleepQuality= s.getQuality();
                                        item.sleepTime   = s.getSleepTime();
                                        item.wakeTime    = s.getWakeTime();
                                    }
                                }
                                renderItems(dayMap);
                            }
                            @Override public void onError(Exception e) { renderItems(dayMap); }
                        });
                    }
                    @Override public void onError(Exception e) { renderItems(dayMap); }
                });
            }
            @Override public void onError(Exception e) { renderItems(dayMap); }
        });
    }

    private void renderItems(Map<String, HistoryItem> dayMap) {
        List<HistoryItem> sorted = new ArrayList<>(dayMap.values());
        sorted.sort((a, b) -> b.dateKey.compareTo(a.dateKey));
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                items.clear();
                items.addAll(sorted);
                adapter.notifyDataSetChanged();
            });
        }
    }

    private HistoryItem getOrCreate(Map<String, HistoryItem> map, String key) {
        if (!map.containsKey(key)) {
            String label = key;
            try {
                Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(key);
                label = displayFmt.format(d);
            } catch (Exception ignored) {}
            map.put(key, new HistoryItem(label, key));
        }
        return map.get(key);
    }
}