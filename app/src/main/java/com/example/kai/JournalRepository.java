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

public class JournalRepository {

    private static final String COLLECTION = "journal_entries";

    private final FirebaseFirestore db;
    private final String            userId;

    public interface OnSaveListener {
        void onSuccess(String docId);
        void onError(Exception e);
    }

    public interface OnLoadListener {
        void onLoaded(List<JournalEntry> entries);
        void onError(Exception e);
    }

    public interface OnDeleteListener {
        void onSuccess();
        void onError(Exception e);
    }

    public JournalRepository() {
        db     = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "anonymous";
    }

    public void save(JournalEntry entry, OnSaveListener listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId",    entry.getUserId());
        data.put("text",      entry.getText());
        data.put("photoPath", entry.getPhotoPath());
        data.put("prompt",    entry.getPrompt());
        data.put("type",      entry.getType());
        data.put("timestamp", entry.getTimestamp());
        data.put("dateKey",   entry.getDateKey());

        db.collection(COLLECTION)
                .add(data)
                .addOnSuccessListener(ref -> listener.onSuccess(ref.getId()))
                .addOnFailureListener(listener::onError);
    }

    public void update(String docId, String text, OnSaveListener listener) {
        db.collection(COLLECTION).document(docId)
                .update("text", text)
                .addOnSuccessListener(v -> listener.onSuccess(docId))
                .addOnFailureListener(listener::onError);
    }

    public void delete(String docId, OnDeleteListener listener) {
        db.collection(COLLECTION).document(docId)
                .delete()
                .addOnSuccessListener(v -> listener.onSuccess())
                .addOnFailureListener(listener::onError);
    }

    // Load all entries for user, filter in memory
    public void loadAll(OnLoadListener listener) {
        db.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<JournalEntry> entries = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        entries.add(parseDoc(doc));
                    }
                    // Sort newest first in memory
                    entries.sort((a, b) -> {
                        if (a.getTimestamp() == null || b.getTimestamp() == null) return 0;
                        return b.getTimestamp().compareTo(a.getTimestamp());
                    });
                    listener.onLoaded(entries);
                })
                .addOnFailureListener(listener::onError);
    }

    // Load past 3 months
    public void loadPast3Months(OnLoadListener listener) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -3);
        Date cutoff = cal.getTime();

        db.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<JournalEntry> entries = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        JournalEntry e = parseDoc(doc);
                        if (e.getTimestamp() != null &&
                                e.getTimestamp().toDate().after(cutoff)) {
                            entries.add(e);
                        }
                    }
                    listener.onLoaded(entries);
                })
                .addOnFailureListener(listener::onError);
    }

    private JournalEntry parseDoc(QueryDocumentSnapshot doc) {
        JournalEntry e = new JournalEntry();
        e.setId(doc.getId());
        e.setUserId(doc.getString("userId"));
        e.setText(doc.getString("text"));
        e.setPhotoPath(doc.getString("photoPath"));
        e.setPrompt(doc.getString("prompt"));
        e.setType(doc.getString("type"));
        e.setTimestamp(doc.getTimestamp("timestamp"));
        e.setDateKey(doc.getString("dateKey"));
        return e;
    }

    public String getUserId() { return userId; }

    public static String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    // Daily prompts — cycles by day of year
    public static String getDailyPrompt() {
        String[] prompts = {
                "what made you smile today?",
                "what are you grateful for right now?",
                "describe your mood in 3 words.",
                "what's something you're looking forward to?",
                "what drained your energy today?",
                "what's one thing you learned today?",
                "who made your day better?",
                "what would have made today perfect?",
                "what are you proud of this week?",
                "what do you need to let go of?",
                "describe your ideal tomorrow.",
                "what's a small win from today?",
                "what made you feel peaceful today?",
                "what's on your mind right now?",
                "what do you wish people knew about you?",
                "what's something that surprised you today?",
                "how did you take care of yourself today?",
                "what's a memory that made you smile?",
                "what do you want to remember about today?",
                "what's something you're excited about?",
        };
        int day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        return prompts[day % prompts.length];
    }
}