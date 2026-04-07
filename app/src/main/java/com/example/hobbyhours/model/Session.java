package com.example.hobbyhours.model;

public class Session {
    private long id;
    private long hobbyId;
    private String startTime;
    private String endTime;
    private long durationMinutes;
    private int xpEarned;
    private String createdAt;

    public Session() {
    }

    public Session(long hobbyId, String startTime, String endTime, long durationMinutes, int xpEarned) {
        this.hobbyId = hobbyId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationMinutes = durationMinutes;
        this.xpEarned = xpEarned;
    }

    public Session(long id, long hobbyId, String startTime, String endTime, long durationMinutes, int xpEarned, String createdAt) {
        this.id = id;
        this.hobbyId = hobbyId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationMinutes = durationMinutes;
        this.xpEarned = xpEarned;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getHobbyId() {
        return hobbyId;
    }

    public void setHobbyId(long hobbyId) {
        this.hobbyId = hobbyId;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public long getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(long durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public int getXpEarned() {
        return xpEarned;
    }

    public void setXpEarned(int xpEarned) {
        this.xpEarned = xpEarned;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
