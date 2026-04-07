package com.example.hobbyhours.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.hobbyhours.model.GlobalStats;
import com.example.hobbyhours.model.Hobby;
import com.example.hobbyhours.model.HobbyWithStats;
import com.example.hobbyhours.model.Session;
import com.example.hobbyhours.utils.Constants;
import com.example.hobbyhours.utils.DateUtils;
import java.util.ArrayList;
import java.util.List;

public class HobbyRepository {
    private final HobbyHoursDbHelper dbHelper;

    public HobbyRepository(Context context) {
        this.dbHelper = new HobbyHoursDbHelper(context);
    }

    public long insertUser(String username, String password) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HobbyHoursDbHelper.U_USERNAME, username);
        values.put(HobbyHoursDbHelper.U_PASSWORD, password);
        return db.insert(HobbyHoursDbHelper.TABLE_USERS, null, values);
    }

    public long login(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(HobbyHoursDbHelper.TABLE_USERS, new String[]{HobbyHoursDbHelper.U_ID},
                HobbyHoursDbHelper.U_USERNAME + "=? AND " + HobbyHoursDbHelper.U_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(0);
        }
        cursor.close();
        return userId;
    }

    public long insertHobby(long userId, Hobby hobby) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HobbyHoursDbHelper.H_USER_ID, userId);
        values.put(HobbyHoursDbHelper.H_NAME, hobby.getName());
        values.put(HobbyHoursDbHelper.H_DESCRIPTION, hobby.getDescription());
        values.put(HobbyHoursDbHelper.H_COLOR, hobby.getColor());
        values.put(HobbyHoursDbHelper.H_CREATED_AT, DateUtils.nowTimestamp());
        return db.insert(HobbyHoursDbHelper.TABLE_HOBBIES, null, values);
    }

    public boolean updateHobby(Hobby hobby) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HobbyHoursDbHelper.H_NAME, hobby.getName());
        values.put(HobbyHoursDbHelper.H_DESCRIPTION, hobby.getDescription());
        values.put(HobbyHoursDbHelper.H_COLOR, hobby.getColor());
        return db.update(HobbyHoursDbHelper.TABLE_HOBBIES, values, HobbyHoursDbHelper.H_ID + "=?", new String[]{String.valueOf(hobby.getId())}) > 0;
    }

    public boolean deleteHobby(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // Sessions will be deleted automatically if CASCADE is enabled, but let's be explicit if not.
        db.delete(HobbyHoursDbHelper.TABLE_SESSIONS, HobbyHoursDbHelper.S_HOBBY_ID + "=?", new String[]{String.valueOf(id)});
        return db.delete(HobbyHoursDbHelper.TABLE_HOBBIES, HobbyHoursDbHelper.H_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public List<Hobby> getAllHobbies(long userId) {
        List<Hobby> hobbies = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(HobbyHoursDbHelper.TABLE_HOBBIES, null,
                HobbyHoursDbHelper.H_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, HobbyHoursDbHelper.H_NAME + " ASC");
        while (cursor.moveToNext()) {
            hobbies.add(mapHobby(cursor));
        }
        cursor.close();
        return hobbies;
    }

    public HobbyWithStats getHobbyWithStats(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(HobbyHoursDbHelper.TABLE_HOBBIES, null, HobbyHoursDbHelper.H_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor.moveToFirst()) {
            HobbyWithStats hobby = mapHobbyWithStats(cursor);
            cursor.close();
            
            // Get total minutes and xp
            Cursor sCursor = db.rawQuery("SELECT SUM(" + HobbyHoursDbHelper.S_DURATION_MINUTES + ") FROM " + HobbyHoursDbHelper.TABLE_SESSIONS + " WHERE " + HobbyHoursDbHelper.S_HOBBY_ID + "=?", new String[]{String.valueOf(id)});
            if (sCursor.moveToFirst()) {
                hobby.setTotalMinutes(sCursor.getLong(0));
            }
            sCursor.close();

            hobby.setCurrentStreak(calculateStreakForHobby(db, id));
            return hobby;
        }
        cursor.close();
        return null;
    }

    public long insertSession(Session session) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HobbyHoursDbHelper.S_HOBBY_ID, session.getHobbyId());
        values.put(HobbyHoursDbHelper.S_START_TIME, session.getStartTime());
        values.put(HobbyHoursDbHelper.S_END_TIME, session.getEndTime());
        values.put(HobbyHoursDbHelper.S_DURATION_MINUTES, session.getDurationMinutes());
        values.put(HobbyHoursDbHelper.S_XP_EARNED, session.getXpEarned());
        values.put(HobbyHoursDbHelper.S_CREATED_AT, DateUtils.nowTimestamp());
        return db.insert(HobbyHoursDbHelper.TABLE_SESSIONS, null, values);
    }

    public boolean deleteSession(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(HobbyHoursDbHelper.TABLE_SESSIONS, HobbyHoursDbHelper.S_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public List<Session> getSessionsForHobby(long hobbyId) {
        List<Session> sessions = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(HobbyHoursDbHelper.TABLE_SESSIONS, null, HobbyHoursDbHelper.S_HOBBY_ID + "=?", new String[]{String.valueOf(hobbyId)}, null, null, HobbyHoursDbHelper.S_START_TIME + " DESC");
        while (cursor.moveToNext()) {
            sessions.add(mapSession(cursor));
        }
        cursor.close();
        return sessions;
    }

    public GlobalStats getGlobalStats(long userId) {
        GlobalStats stats = new GlobalStats();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT SUM(s." + HobbyHoursDbHelper.S_DURATION_MINUTES + "), SUM(s." + HobbyHoursDbHelper.S_XP_EARNED + ") " +
                "FROM " + HobbyHoursDbHelper.TABLE_SESSIONS + " s " +
                "JOIN " + HobbyHoursDbHelper.TABLE_HOBBIES + " h ON s." + HobbyHoursDbHelper.S_HOBBY_ID + " = h." + HobbyHoursDbHelper.H_ID + " " +
                "WHERE h." + HobbyHoursDbHelper.H_USER_ID + "=?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            stats.totalMinutes = cursor.getLong(0);
            stats.totalXp = cursor.getInt(1);
        }
        cursor.close();

        // Count active streaks (at least 2 days)
        int activeStreaks = 0;
        List<Hobby> hobbies = getAllHobbies(userId);
        for (Hobby h : hobbies) {
            if (calculateStreakForHobby(db, h.getId()) >= 2) {
                activeStreaks++;
            }
        }
        stats.activeStreaks = activeStreaks;

        return stats;
    }

    private int calculateStreakForHobby(SQLiteDatabase db, long hobbyId) {
        Cursor cursor = db.rawQuery("SELECT DISTINCT SUBSTR(" + HobbyHoursDbHelper.S_START_TIME + ", 1, 10) FROM " + HobbyHoursDbHelper.TABLE_SESSIONS + " WHERE " + HobbyHoursDbHelper.S_HOBBY_ID + "=? ORDER BY " + HobbyHoursDbHelper.S_START_TIME + " DESC", new String[]{String.valueOf(hobbyId)});
        List<String> dates = new ArrayList<>();
        while (cursor.moveToNext()) {
            dates.add(cursor.getString(0));
        }
        cursor.close();

        if (dates.isEmpty()) return 0;

        int streak = 0;
        for (int i = 0; i < 365; i++) {
            String target = DateUtils.daysAgoIso(i);
            if (dates.contains(target)) {
                streak++;
            } else {
                if (i == 0) continue; // Skip today if no session yet
                break;
            }
        }
        return streak;
    }

    public Hobby getHobbyById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(HobbyHoursDbHelper.TABLE_HOBBIES, null, HobbyHoursDbHelper.H_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor.moveToFirst()) {
            Hobby hobby = mapHobby(cursor);
            cursor.close();
            return hobby;
        }
        cursor.close();
        return null;
    }

    private Hobby mapHobby(Cursor cursor) {
        Hobby hobby = new Hobby();
        hobby.setId(cursor.getLong(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.H_ID)));
        hobby.setName(cursor.getString(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.H_NAME)));
        hobby.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.H_DESCRIPTION)));
        hobby.setColor(cursor.getString(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.H_COLOR)));
        return hobby;
    }

    private HobbyWithStats mapHobbyWithStats(Cursor cursor) {
        HobbyWithStats hobby = new HobbyWithStats();
        hobby.setId(cursor.getLong(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.H_ID)));
        hobby.setName(cursor.getString(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.H_NAME)));
        hobby.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.H_DESCRIPTION)));
        hobby.setColor(cursor.getString(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.H_COLOR)));
        return hobby;
    }

    private Session mapSession(Cursor cursor) {
        Session session = new Session();
        session.setId(cursor.getLong(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.S_ID)));
        session.setHobbyId(cursor.getLong(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.S_HOBBY_ID)));
        session.setStartTime(cursor.getString(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.S_START_TIME)));
        session.setEndTime(cursor.getString(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.S_END_TIME)));
        session.setDurationMinutes(cursor.getLong(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.S_DURATION_MINUTES)));
        session.setXpEarned(cursor.getInt(cursor.getColumnIndexOrThrow(HobbyHoursDbHelper.S_XP_EARNED)));
        return session;
    }
}
