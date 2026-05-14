package com.example.dinamis;

/**
 * Task.java — Simple model class for a To-Do task.
 *
 * This class holds all the data for one task:
 *   - id:          unique database ID
 *   - title:       task title (e.g. "STUDY")
 *   - description: optional description (e.g. "LEARN PYTHON")
 *   - date:        due date as a string (e.g. "03/22/2025")
 *   - isCompleted: whether the task is done (true/false)
 *   - userId:      the ID of the user who owns this task
 */
public class Task {

    // ── Fields ──
    private int id;
    private String title;
    private String description;
    private String date;
    private boolean isCompleted;
    private int userId;

    // ── Empty constructor (needed when creating a new task before saving) ──
    public Task() {
    }

    // ── Full constructor (used when reading from the database) ──
    public Task(int id, String title, String description, String date, boolean isCompleted, int userId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.isCompleted = isCompleted;
        this.userId = userId;
    }

    // ── Getters and Setters ──

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
