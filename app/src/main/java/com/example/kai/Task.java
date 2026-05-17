package com.example.kai;

public class Task {

    public static final int STATUS_TODO      = 0;
    public static final int STATUS_ACTIVE    = 1;
    public static final int STATUS_COMPLETED = 2;

    private int    id;
    private String title;
    private String description;
    private int    status;
    private String activatedAt;
    private String completedAt;

    // Constructor for new tasks (no id yet)
    public Task(String title, String description) {
        this.title       = title;
        this.description = description;
        this.status      = STATUS_TODO;
    }

    // Constructor when loading from DB
    public Task(int id, String title, String description,
                int status, String activatedAt, String completedAt) {
        this.id          = id;
        this.title       = title;
        this.description = description;
        this.status      = status;
        this.activatedAt = activatedAt;
        this.completedAt = completedAt;
    }

    public int    getId()          { return id; }
    public String getTitle()       { return title; }
    public String getDescription() { return description; }
    public int    getStatus()      { return status; }
    public String getActivatedAt() { return activatedAt; }
    public String getCompletedAt() { return completedAt; }

    public void setTitle(String t)       { this.title = t; }
    public void setDescription(String d) { this.description = d; }
    public void setStatus(int s)         { this.status = s; }
    public void setActivatedAt(String t) { this.activatedAt = t; }
    public void setCompletedAt(String t) { this.completedAt = t; }
}