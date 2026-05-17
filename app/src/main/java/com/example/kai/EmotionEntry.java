package com.example.kai;

import com.google.firebase.Timestamp;

public class EmotionEntry {

    public static final String TYPE_EMOTION = "emotion";
    public static final String TYPE_MOOD    = "mood";

    private String    id;
    private String    userId;
    private String    type;       // "emotion" or "mood"
    private int       level;      // 1–7
    private String    flowerType; // rose, lavender, etc.
    private String    note;
    private Timestamp timestamp;
    private String    dateKey;    // "yyyy-MM-dd" for garden lookup

    public EmotionEntry() {} // Firestore needs empty constructor

    public EmotionEntry(String userId, String type, int level,
                        String flowerType, String note,
                        Timestamp timestamp, String dateKey) {
        this.userId     = userId;
        this.type       = type;
        this.level      = level;
        this.flowerType = flowerType;
        this.note       = note;
        this.timestamp  = timestamp;
        this.dateKey    = dateKey;
    }

    // Getters
    public String    getId()         { return id; }
    public String    getUserId()     { return userId; }
    public String    getType()       { return type; }
    public int       getLevel()      { return level; }
    public String    getFlowerType() { return flowerType; }
    public String    getNote()       { return note; }
    public Timestamp getTimestamp()  { return timestamp; }
    public String    getDateKey()    { return dateKey; }

    // Setters
    public void setId(String id)               { this.id = id; }
    public void setUserId(String userId)       { this.userId = userId; }
    public void setType(String type)           { this.type = type; }
    public void setLevel(int level)            { this.level = level; }
    public void setFlowerType(String flower)   { this.flowerType = flower; }
    public void setNote(String note)           { this.note = note; }
    public void setTimestamp(Timestamp ts)     { this.timestamp = ts; }
    public void setDateKey(String dateKey)     { this.dateKey = dateKey; }

    // Helper — flower name from level
    public static String flowerFromLevel(int level) {
        switch (level) {
            case 1: return "rose";
            case 2: return "lavender";
            case 3: return "dahlia";
            case 4: return "lotus";
            case 5: return "peony";
            case 6: return "daisy";
            case 7: return "sunflower";
            default: return "lotus";
        }
    }

    // Emoji representation for garden calendar
    public static String emojiFromLevel(int level) {
        switch (level) {
            case 1: return "🥀";
            case 2: return "💜";
            case 3: return "🌸";
            case 4: return "🪷";
            case 5: return "🌺";
            case 6: return "🌼";
            case 7: return "🌻";
            default: return "🪷";
        }
    }

    // Background color per level
    public static String colorFromLevel(int level) {
        switch (level) {
            case 1: return "#FADADD";
            case 2: return "#EDE0F5";
            case 3: return "#F5E0EC";
            case 4: return "#E8F5E9";
            case 5: return "#FFF3E0";
            case 6: return "#FFFDE7";
            case 7: return "#FFF8E1";
            default: return "#E8F5E9";
        }
    }

    // Label per level
    public static String labelFromLevel(int level) {
        switch (level) {
            case 1: return "very unpleasant";
            case 2: return "unpleasant";
            case 3: return "slightly unpleasant";
            case 4: return "neutral";
            case 5: return "slightly pleasant";
            case 6: return "pleasant";
            case 7: return "very pleasant";
            default: return "neutral";
        }
    }
}