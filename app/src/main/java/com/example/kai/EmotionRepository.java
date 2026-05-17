package com.example.kai;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EmotionRepository {

    private static final String COLLECTION = "emotion_entries";

    private final FirebaseFirestore db;
    private final String            userId;

    public interface OnSaveListener {
        void onSuccess();
        void onError(Exception e);
    }

    public interface OnLoadListener {
        void onLoaded(List<EmotionEntry> entries);
        void onError(Exception e);
    }

    public EmotionRepository() {
        db     = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "anonymous";
    }

    // Save a new emotion entry
    public void save(EmotionEntry entry, OnSaveListener listener) {
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("userId",     entry.getUserId());
        data.put("type",       entry.getType());
        data.put("level",      entry.getLevel());
        data.put("flowerType", entry.getFlowerType());
        data.put("note",       entry.getNote());
        data.put("timestamp",  entry.getTimestamp());
        data.put("dateKey",    entry.getDateKey());

        db.collection(COLLECTION)
                .add(data)
                .addOnSuccessListener(ref -> listener.onSuccess())
                .addOnFailureListener(listener::onError);
    }

    // Load past 3 months — only filter by userId, no composite index needed
    public void loadPast3Months(OnLoadListener listener) {
        db.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    // Calculate cutoff date
                    Calendar cal = Calendar.getInstance();
                    cal.add(Calendar.MONTH, -3);
                    Date cutoff = cal.getTime();

                    List<EmotionEntry> entries = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        EmotionEntry e = parseDoc(doc);
                        // Filter by date in memory
                        if (e.getTimestamp() != null &&
                                e.getTimestamp().toDate().after(cutoff)) {
                            entries.add(e);
                        }
                    }
                    listener.onLoaded(entries);
                })
                .addOnFailureListener(listener::onError);
    }

    // Load today's entries — only filter by userId + dateKey, no composite index
    public void loadToday(OnLoadListener listener) {
        String today = todayKey();

        db.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .whereEqualTo("dateKey", today)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<EmotionEntry> entries = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        entries.add(parseDoc(doc));
                    }
                    listener.onLoaded(entries);
                })
                .addOnFailureListener(listener::onError);
    }

    // Parse a Firestore document into an EmotionEntry
    private EmotionEntry parseDoc(QueryDocumentSnapshot doc) {
        EmotionEntry e = new EmotionEntry();
        e.setId(doc.getId());
        e.setUserId(doc.getString("userId"));
        e.setType(doc.getString("type"));
        Long level = doc.getLong("level");
        e.setLevel(level != null ? level.intValue() : 4);
        e.setFlowerType(doc.getString("flowerType"));
        e.setNote(doc.getString("note"));
        e.setTimestamp(doc.getTimestamp("timestamp"));
        e.setDateKey(doc.getString("dateKey"));
        return e;
    }

    public String getUserId() { return userId; }

    public static String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());
    }

    public static String dateKey(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date);
    }
}