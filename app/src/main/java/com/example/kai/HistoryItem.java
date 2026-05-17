package com.example.kai;

public class HistoryItem {
    public String dateLabel;
    public String dateKey;

    public boolean hasEmotion;
    public int     emotionLevel;
    public String  emotionFlower;
    public String  emotionLabel;
    public String  emotionTime;
    public String  emotionType;

    public boolean hasJournal;
    public String  journalPreview;
    public String  journalTime;

    public boolean hasTasks;
    public int     tasksCompleted;

    public boolean hasSleep;
    public float   sleepHours;
    public int     sleepQuality;
    public String  sleepTime;
    public String  wakeTime;

    public HistoryItem(String dateLabel, String dateKey) {
        this.dateLabel = dateLabel;
        this.dateKey   = dateKey;
    }
}