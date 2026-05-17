package com.example.kai;

import com.google.firebase.Timestamp;

public class JournalEntry {

    private String    id;
    private String    userId;
    private String    text;
    private String    photoPath;  // local file path
    private String    prompt;     // guided prompt used, or null
    private String    type;       // "free" or "prompted"
    private Timestamp timestamp;
    private String    dateKey;    // "yyyy-MM-dd"

    public static final String TYPE_FREE     = "free";
    public static final String TYPE_PROMPTED = "prompted";

    public JournalEntry() {} // Firestore needs empty constructor

    public JournalEntry(String userId, String text, String photoPath,
                        String prompt, String type,
                        Timestamp timestamp, String dateKey) {
        this.userId    = userId;
        this.text      = text;
        this.photoPath = photoPath;
        this.prompt    = prompt;
        this.type      = type;
        this.timestamp = timestamp;
        this.dateKey   = dateKey;
    }

    // Getters
    public String    getId()        { return id; }
    public String    getUserId()    { return userId; }
    public String    getText()      { return text; }
    public String    getPhotoPath() { return photoPath; }
    public String    getPrompt()    { return prompt; }
    public String    getType()      { return type; }
    public Timestamp getTimestamp() { return timestamp; }
    public String    getDateKey()   { return dateKey; }

    // Setters
    public void setId(String id)             { this.id = id; }
    public void setUserId(String u)          { this.userId = u; }
    public void setText(String t)            { this.text = t; }
    public void setPhotoPath(String p)       { this.photoPath = p; }
    public void setPrompt(String p)          { this.prompt = p; }
    public void setType(String t)            { this.type = t; }
    public void setTimestamp(Timestamp ts)   { this.timestamp = ts; }
    public void setDateKey(String d)         { this.dateKey = d; }
}