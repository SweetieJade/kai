package com.example.kai;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SleepRepository {

    private static final String COLLECTION = "sleep_entries";

    private final FirebaseFirestore db;
    private final String            userId;

    public interface OnSaveListener {
        void onSuccess();
        void onError(Exception e);
    }

    public interface OnLoadListener {
        void onLoaded(List<SleepEntry> entries);
        void onError(Exception e);
    }

    public SleepRepository() {
        db     = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "anonymous";
    }

    public void save(SleepEntry entry, OnSaveListener listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId",    entry.getUserId());
        data.put("hours",     entry.getHours());
        data.put("sleepTime", entry.getSleepTime());
        data.put("wakeTime",  entry.getWakeTime());
        data.put("quality",   entry.getQuality());
        data.put("note",      entry.getNote());
        data.put("timestamp", entry.getTimestamp());
        data.put("dateKey",   entry.getDateKey());

        db.collection(COLLECTION)
                .add(data)
                .addOnSuccessListener(r -> listener.onSuccess())
                .addOnFailureListener(listener::onError);
    }

    public void loadAll(OnLoadListener listener) {
        db.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<SleepEntry> entries = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        entries.add(parseDoc(doc));
                    }
                    listener.onLoaded(entries);
                })
                .addOnFailureListener(listener::onError);
    }

    public void loadPast3Months(OnLoadListener listener) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -3);
        Date cutoff = cal.getTime();

        db.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<SleepEntry> entries = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        SleepEntry e = parseDoc(doc);
                        if (e.getTimestamp() != null &&
                                e.getTimestamp().toDate().after(cutoff)) {
                            entries.add(e);
                        }
                    }
                    listener.onLoaded(entries);
                })
                .addOnFailureListener(listener::onError);
    }

    private SleepEntry parseDoc(QueryDocumentSnapshot doc) {
        SleepEntry e = new SleepEntry();
        e.setId(doc.getId());
        e.setUserId(doc.getString("userId"));
        Double hours = doc.getDouble("hours");
        e.setHours(hours != null ? hours.floatValue() : 0f);
        e.setSleepTime(doc.getString("sleepTime"));
        e.setWakeTime(doc.getString("wakeTime"));
        Long quality = doc.getLong("quality");
        e.setQuality(quality != null ? quality.intValue() : 3);
        e.setNote(doc.getString("note"));
        e.setTimestamp(doc.getTimestamp("timestamp"));
        e.setDateKey(doc.getString("dateKey"));
        return e;
    }

    public String getUserId() { return userId; }

    public static String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    // Cute good night messages
    public static String randomGoodNightMessage() {
        String[] messages = {
                "rest well, you deserve it 🌙",
                "sweet dreams are waiting 🌸",
                "your body thanks you for sleeping 💤",
                "recharge, tomorrow needs you 🌿",
                "good night, brave soul ✨",
                "sleep is self care too 🛁",
                "the stars are out, time to rest 🌟",
                "close your eyes, you did great today 🌷",
                "let tonight be soft and peaceful 🕊",
                "you are allowed to rest 💌"
        };
        int i = (int) (Math.random() * messages.length);
        return messages[i];
    }
}