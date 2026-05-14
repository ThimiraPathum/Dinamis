package com.example.dinamis;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper.java — SQLite database helper for the DINAMIS app.
 *
 * This class handles ALL database operations:
 *   1. Creating the "users" and "tasks" tables
 *   2. User registration (sign-up)
 *   3. User login (sign-in)
 *   4. CRUD operations for tasks (Create, Read, Update, Delete)
 *
 * Tables:
 *   users(id, username, email, password)
 *   tasks(id, title, description, date, is_completed, user_id)
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // ── Database name and version ──
    private static final String DATABASE_NAME = "dinamis.db";
    private static final int DATABASE_VERSION = 1;

    // ── Users table ──
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_EMAIL = "email";
    private static final String COL_PASSWORD = "password";

    // ── Tasks table ──
    private static final String TABLE_TASKS = "tasks";
    private static final String COL_TASK_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_DESCRIPTION = "description";
    private static final String COL_DATE = "date";
    private static final String COL_IS_COMPLETED = "is_completed";
    private static final String COL_TASK_USER_ID = "user_id";

    // ── Constructor ──
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // ══════════════════════════════════════════════════════════════════
    // onCreate — Called when the database is created for the first time
    // ══════════════════════════════════════════════════════════════════
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create the users table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT NOT NULL, "
                + COL_EMAIL + " TEXT NOT NULL, "
                + COL_PASSWORD + " TEXT NOT NULL)";
        db.execSQL(createUsersTable);

        // Create the tasks table
        String createTasksTable = "CREATE TABLE " + TABLE_TASKS + " ("
                + COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_DATE + " TEXT, "
                + COL_IS_COMPLETED + " INTEGER DEFAULT 0, "
                + COL_TASK_USER_ID + " INTEGER, "
                + "FOREIGN KEY(" + COL_TASK_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COL_USER_ID + "))";
        db.execSQL(createTasksTable);
    }

    // ══════════════════════════════════════════════════════════════════
    // onUpgrade — Called when the database version increases
    // ══════════════════════════════════════════════════════════════════
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ══════════════════════════════════════════════════════════════════
    //                      USER OPERATIONS
    // ══════════════════════════════════════════════════════════════════

    /**
     * Register a new user. Returns true if successful, false if username already exists.
     */
    public boolean registerUser(String username, String email, String password) {
        // Check if username already exists
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USERNAME + " = ?",
                new String[]{username});

        if (cursor.getCount() > 0) {
            cursor.close();
            return false; // Username already taken
        }
        cursor.close();

        // Insert the new user
        db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1; // true if insert was successful
    }

    /**
     * Check login credentials. Returns the user ID if valid, or -1 if invalid.
     */
    public int loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS
                        + " WHERE " + COL_USERNAME + " = ? AND " + COL_PASSWORD + " = ?",
                new String[]{username, password});

        if (cursor.moveToFirst()) {
            int userId = cursor.getInt(0);
            cursor.close();
            return userId; // Return the user's ID
        }
        cursor.close();
        return -1; // Invalid credentials
    }

    /**
     * Get the username for a given user ID.
     */
    public String getUsername(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_USERNAME + " FROM " + TABLE_USERS
                        + " WHERE " + COL_USER_ID + " = ?",
                new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            String username = cursor.getString(0);
            cursor.close();
            return username;
        }
        cursor.close();
        return "";
    }

    /**
     * Get the email for a given user ID.
     */
    public String getEmail(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_EMAIL + " FROM " + TABLE_USERS
                        + " WHERE " + COL_USER_ID + " = ?",
                new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            String email = cursor.getString(0);
            cursor.close();
            return email;
        }
        cursor.close();
        return "";
    }

    /**
     * Update the username and email for a given user ID.
     * Returns true if the update was successful.
     */
    public boolean updateUser(int userId, String newUsername, String newEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, newUsername);
        values.put(COL_EMAIL, newEmail);

        int rowsAffected = db.update(TABLE_USERS, values,
                COL_USER_ID + " = ?",
                new String[]{String.valueOf(userId)});
        return rowsAffected > 0;
    }

    // ══════════════════════════════════════════════════════════════════
    //                      TASK OPERATIONS
    // ══════════════════════════════════════════════════════════════════

    /**
     * Add a new task to the database. Returns the new task's ID.
     */
    public long addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, task.getTitle());
        values.put(COL_DESCRIPTION, task.getDescription());
        values.put(COL_DATE, task.getDate());
        values.put(COL_IS_COMPLETED, task.isCompleted() ? 1 : 0);
        values.put(COL_TASK_USER_ID, task.getUserId());

        return db.insert(TABLE_TASKS, null, values);
    }

    /**
     * Update an existing task.
     */
    public void updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, task.getTitle());
        values.put(COL_DESCRIPTION, task.getDescription());
        values.put(COL_DATE, task.getDate());
        values.put(COL_IS_COMPLETED, task.isCompleted() ? 1 : 0);

        db.update(TABLE_TASKS, values,
                COL_TASK_ID + " = ?",
                new String[]{String.valueOf(task.getId())});
    }

    /**
     * Delete a task by its ID.
     */
    public void deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TASKS,
                COL_TASK_ID + " = ?",
                new String[]{String.valueOf(taskId)});
    }

    /**
     * Get ALL tasks for a specific user.
     */
    public List<Task> getAllTasks(int userId) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS
                        + " WHERE " + COL_TASK_USER_ID + " = ?"
                        + " ORDER BY " + COL_TASK_ID + " DESC",
                new String[]{String.valueOf(userId)});

        // Loop through all rows and add to list
        if (cursor.moveToFirst()) {
            do {
                Task task = new Task();
                task.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)));
                task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                task.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                task.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)));
                task.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_COMPLETED)) == 1);
                task.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_USER_ID)));
                tasks.add(task);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return tasks;
    }

    /**
     * Get only COMPLETED tasks for a user.
     */
    public List<Task> getCompletedTasks(int userId) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS
                        + " WHERE " + COL_TASK_USER_ID + " = ? AND " + COL_IS_COMPLETED + " = 1"
                        + " ORDER BY " + COL_TASK_ID + " DESC",
                new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task();
                task.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)));
                task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                task.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                task.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)));
                task.setCompleted(true);
                task.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_USER_ID)));
                tasks.add(task);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return tasks;
    }

    /**
     * Get only PENDING (not completed) tasks for a user.
     */
    public List<Task> getPendingTasks(int userId) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS
                        + " WHERE " + COL_TASK_USER_ID + " = ? AND " + COL_IS_COMPLETED + " = 0"
                        + " ORDER BY " + COL_TASK_ID + " DESC",
                new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task();
                task.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)));
                task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                task.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                task.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)));
                task.setCompleted(false);
                task.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_USER_ID)));
                tasks.add(task);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return tasks;
    }

    /**
     * Get tasks for today only (matching today's date string).
     */
    public List<Task> getTodayTasks(int userId, String todayDate) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS
                        + " WHERE " + COL_TASK_USER_ID + " = ? AND " + COL_DATE + " = ?"
                        + " ORDER BY " + COL_TASK_ID + " DESC",
                new String[]{String.valueOf(userId), todayDate});

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task();
                task.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)));
                task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                task.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                task.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)));
                task.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_COMPLETED)) == 1);
                task.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_USER_ID)));
                tasks.add(task);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return tasks;
    }

    /**
     * Toggle the completed status of a task.
     */
    public void toggleTaskCompleted(int taskId, boolean isCompleted) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_COMPLETED, isCompleted ? 1 : 0);
        db.update(TABLE_TASKS, values,
                COL_TASK_ID + " = ?",
                new String[]{String.valueOf(taskId)});
    }
}
