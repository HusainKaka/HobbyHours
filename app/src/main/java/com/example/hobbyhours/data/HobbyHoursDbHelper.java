package com.example.hobbyhours.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class HobbyHoursDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "hobbyhours.db";
    public static final int DATABASE_VERSION = 3; // Incremented for Users table

    public static final String TABLE_USERS = "users";
    public static final String U_ID = "id";
    public static final String U_USERNAME = "username";
    public static final String U_PASSWORD = "password";

    public static final String TABLE_HOBBIES = "hobbies";
    public static final String H_ID = "id";
    public static final String H_USER_ID = "user_id"; // New column for user-specific data
    public static final String H_NAME = "name";
    public static final String H_DESCRIPTION = "description";
    public static final String H_COLOR = "color";
    public static final String H_CREATED_AT = "created_at";

    public static final String TABLE_SESSIONS = "sessions";
    public static final String S_ID = "id";
    public static final String S_HOBBY_ID = "hobby_id";
    public static final String S_START_TIME = "start_time";
    public static final String S_END_TIME = "end_time";
    public static final String S_DURATION_MINUTES = "duration_minutes";
    public static final String S_XP_EARNED = "xp_earned";
    public static final String S_CREATED_AT = "created_at";

    private static final String CREATE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    U_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    U_USERNAME + " TEXT UNIQUE NOT NULL, " +
                    U_PASSWORD + " TEXT NOT NULL" +
                    ");";

    private static final String CREATE_HOBBIES =
            "CREATE TABLE " + TABLE_HOBBIES + " (" +
                    H_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    H_USER_ID + " INTEGER NOT NULL, " +
                    H_NAME + " TEXT NOT NULL, " +
                    H_DESCRIPTION + " TEXT, " +
                    H_COLOR + " TEXT, " +
                    H_CREATED_AT + " TEXT, " +
                    "FOREIGN KEY(" + H_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + U_ID + ")" +
                    ");";

    private static final String CREATE_SESSIONS =
            "CREATE TABLE " + TABLE_SESSIONS + " (" +
                    S_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    S_HOBBY_ID + " INTEGER NOT NULL, " +
                    S_START_TIME + " TEXT NOT NULL, " +
                    S_END_TIME + " TEXT NOT NULL, " +
                    S_DURATION_MINUTES + " INTEGER NOT NULL, " +
                    S_XP_EARNED + " INTEGER NOT NULL, " +
                    S_CREATED_AT + " TEXT, " +
                    "FOREIGN KEY(" + S_HOBBY_ID + ") REFERENCES " + TABLE_HOBBIES + "(" + H_ID + ")" +
                    ");";

    public HobbyHoursDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_HOBBIES);
        db.execSQL(CREATE_SESSIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOBBIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
}
