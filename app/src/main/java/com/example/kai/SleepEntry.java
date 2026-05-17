package com.example.kai;

import com.google.firebase.Timestamp;

public class SleepEntry {

    private String    id;
    private String    userId;
    private float     hours;        // total sleep hours
    private String    sleepTime;    // e.g. "23:00"
    private String    wakeTime;     // e.g. "07:00"
    private int       quality;      // 1–5 stars
    private String    note;
    private Timestamp timestamp;
    private String    dateKey;      // "yyyy-MM-dd"

    public SleepEntry() {}

    public SleepEntry(String userId, float hours, String sleepTime,
                      String wakeTime, int quality, String note,
                      Timestamp timestamp, String dateKey) {
        this.userId    = userId;
        this.hours     = hours;
        this.sleepTime = sleepTime;
        this.wakeTime  = wakeTime;
        this.quality   = quality;
        this.note      = note;
        this.timestamp = timestamp;
        this.dateKey   = dateKey;
    }

    public String    getId()        { return id; }
    public String    getUserId()    { return userId; }
    public float     getHours()     { return hours; }
    public String    getSleepTime() { return sleepTime; }
    public String    getWakeTime()  { return wakeTime; }
    public int       getQuality()   { return quality; }
    public String    getNote()      { return note; }
    public Timestamp getTimestamp() { return timestamp; }
    public String    getDateKey()   { return dateKey; }

    public void setId(String id)             { this.id = id; }
    public void setUserId(String u)          { this.userId = u; }
    public void setHours(float h)            { this.hours = h; }
    public void setSleepTime(String s)       { this.sleepTime = s; }
    public void setWakeTime(String w)        { this.wakeTime = w; }
    public void setQuality(int q)            { this.quality = q; }
    public void setNote(String n)            { this.note = n; }
    public void setTimestamp(Timestamp ts)   { this.timestamp = ts; }
    public void setDateKey(String d)         { this.dateKey = d; }

    // Cute quality labels
    public static String qualityLabel(int quality) {
        switch (quality) {
            case 1: return "rough night 😔";
            case 2: return "could be better 😴";
            case 3: return "okay sleep 🌙";
            case 4: return "pretty good 🌸";
            case 5: return "slept like a cloud ☁️";
            default: return "okay sleep 🌙";
        }
    }
}