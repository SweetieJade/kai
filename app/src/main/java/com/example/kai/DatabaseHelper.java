package com.example.kai;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "kai.db";
    private static final int    DB_VERSION = 2;

    // ── Users table ───────────────────────────────────────────────
    public static final String TABLE_USERS       = "users";
    public static final String COL_USER_ID       = "id";
    public static final String COL_USER_EMAIL    = "email";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_NAME     = "name";

    // ── Tasks table — column names match existing DB ──────────────
    public static final String TABLE_TASKS           = "tasks";
    public static final String COL_TASK_ID           = "id";
    public static final String COL_TASK_TEXT         = "task_text";
    public static final String COL_TASK_DESC         = "task_desc";
    public static final String COL_TASK_STATUS       = "status";
    public static final String COL_TASK_ACTIVATED_AT = "activated_at";
    public static final String COL_TASK_COMPLETED_AT = "completed_at";

    private static final String CREATE_USERS =
            "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                    COL_USER_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_USER_EMAIL    + " TEXT UNIQUE NOT NULL, " +
                    COL_USER_PASSWORD + " TEXT NOT NULL, " +
                    COL_USER_NAME     + " TEXT" +
                    ");";

    private static final String CREATE_TASKS =
            "CREATE TABLE IF NOT EXISTS " + TABLE_TASKS + " (" +
                    COL_TASK_ID           + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_TASK_TEXT         + " TEXT NOT NULL, " +
                    COL_TASK_DESC         + " TEXT, " +
                    COL_TASK_STATUS       + " INTEGER DEFAULT 0, " +
                    COL_TASK_ACTIVATED_AT + " TEXT, " +
                    COL_TASK_COMPLETED_AT + " TEXT" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_TASKS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }
}