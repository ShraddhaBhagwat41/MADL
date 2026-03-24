package com.example.smartreminderapp;

public class Reminder {
    private String title;
    private String description;
    private String time;
    private String location;
    private String priority;

    public Reminder(String title, String description, String time, String location, String priority) {
        this.title = title;
        this.description = description;
        this.time = time;
        this.location = location;
        this.priority = priority;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }
}
