package com.example.hobbyhours.model;

import com.example.hobbyhours.utils.Constants;

public class HobbyWithStats extends Hobby {
    private long totalMinutes;
    private int sessionCount;
    private String lastPracticedDate;
    private int currentStreak;

    public long getTotalMinutes() {
        return totalMinutes;
    }

    public void setTotalMinutes(long totalMinutes) {
        this.totalMinutes = totalMinutes;
    }

    public int getSessionCount() {
        return sessionCount;
    }

    public void setSessionCount(int sessionCount) {
        this.sessionCount = sessionCount;
    }

    public String getLastPracticedDate() {
        return lastPracticedDate;
    }

    public void setLastPracticedDate(String lastPracticedDate) {
        this.lastPracticedDate = lastPracticedDate;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getXp() {
        return (int) (totalMinutes * Constants.XP_PER_MINUTE);
    }

    public int getLevel() {
        int xp = getXp();
        int level = 1;
        int xpNeeded = Constants.XP_BASE;
        while (xp >= xpNeeded) {
            xp -= xpNeeded;
            level++;
            xpNeeded *= Constants.XP_MULTIPLIER;
        }
        return level;
    }

    public int getXpToNextLevel() {
        int xp = getXp();
        int xpNeeded = Constants.XP_BASE;
        while (xp >= xpNeeded) {
            xp -= xpNeeded;
            xpNeeded *= Constants.XP_MULTIPLIER;
        }
        return xpNeeded;
    }

    public int getProgressPercent() {
        int xp = getXp();
        int xpNeeded = Constants.XP_BASE;
        while (xp >= xpNeeded) {
            xp -= xpNeeded;
            xpNeeded *= Constants.XP_MULTIPLIER;
        }
        return (int) ((xp / (double) xpNeeded) * 100);
    }
}
