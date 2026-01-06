package com.example.pretest.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.pretest.model.Task;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskDatabaseHelper extends SQLiteOpenHelper {

    // Database Version
    private static final int DATABASE_VERSION = 1;

    // Database Name
    private static final String DATABASE_NAME = "tasks.db";

    // Table name
    private static final String TABLE_TASKS = "tasks";

    // Column names
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_NOTES = "notes";
    private static final String COLUMN_IMAGE_PATH = "image_path";
    private static final String COLUMN_IS_COMPLETED = "is_completed";
    private static final String COLUMN_DUE_DATE = "due_date";
    private static final String COLUMN_CREATED_AT = "created_at";
    private static final String COLUMN_COMPLETED_AT = "completed_at";

    // Date formatter for database
    private SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    // Create table SQL query
    private static final String CREATE_TABLE_TASKS =
            "CREATE TABLE " + TABLE_TASKS + "("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_TITLE + " TEXT NOT NULL,"
                    + COLUMN_DESCRIPTION + " TEXT,"
                    + COLUMN_NOTES + " TEXT,"
                    + COLUMN_IMAGE_PATH + " TEXT,"
                    + COLUMN_IS_COMPLETED + " INTEGER DEFAULT 0,"
                    + COLUMN_DUE_DATE + " TEXT,"
                    + COLUMN_CREATED_AT + " TEXT NOT NULL,"
                    + COLUMN_COMPLETED_AT + " TEXT"
                    + ")";

    // Constructor
    public TaskDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Creating Tables
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_TASKS);
    }

    // Upgrading database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);

        // Create tables again
        onCreate(db);
    }

    // ========== CRUD OPERATIONS ==========

    /**
     * Method to add a new task
     */
    public long addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, task.getTitle());
        values.put(COLUMN_DESCRIPTION, task.getDescription());
        values.put(COLUMN_NOTES, task.getNotes());
        values.put(COLUMN_IMAGE_PATH, task.getImagePath());
        values.put(COLUMN_IS_COMPLETED, task.isCompleted() ? 1 : 0);
        values.put(COLUMN_CREATED_AT, dbDateFormat.format(task.getCreatedAt()));

        // Handle optional fields
        if (task.getDueDate() != null) {
            values.put(COLUMN_DUE_DATE, dbDateFormat.format(task.getDueDate()));
        }

        if (task.getCompletedDate() != null) {
            values.put(COLUMN_COMPLETED_AT, dbDateFormat.format(task.getCompletedDate()));
        } else if (task.isCompleted()) {
            values.put(COLUMN_COMPLETED_AT, dbDateFormat.format(new Date()));
        }

        // Insert row
        long id = db.insert(TABLE_TASKS, null, values);

        // Set the generated ID to the task object
        task.setId((int) id);

        db.close();

        return id;
    }

    /**
     * Method to get a single task by ID
     */
    public Task getTask(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_TASKS,
                new String[]{
                        COLUMN_ID,
                        COLUMN_TITLE,
                        COLUMN_DESCRIPTION,
                        COLUMN_NOTES,
                        COLUMN_IMAGE_PATH,
                        COLUMN_IS_COMPLETED,
                        COLUMN_DUE_DATE,
                        COLUMN_CREATED_AT,
                        COLUMN_COMPLETED_AT
                },
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null, null);

        Task task = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                task = cursorToTask(cursor);
            }
            cursor.close();
        }

        db.close();
        return task;
    }

    /**
     * Method to get all tasks
     */
    public List<Task> getAllTasks() {
        List<Task> taskList = new ArrayList<>();

        // Select All Query
        String selectQuery = "SELECT * FROM " + TABLE_TASKS
                + " ORDER BY " + COLUMN_IS_COMPLETED + " ASC, "
                + "CASE WHEN " + COLUMN_DUE_DATE + " IS NULL THEN 1 ELSE 0 END ASC, "
                + COLUMN_DUE_DATE + " ASC, "
                + COLUMN_CREATED_AT + " DESC";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // Looping through all rows and adding to list
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Task task = cursorToTask(cursor);
                taskList.add(task);
            } while (cursor.moveToNext());

            cursor.close();
        }

        db.close();
        return taskList;
    }

    /**
     * Method to get active tasks (not completed)
     */
    public List<Task> getActiveTasks() {
        List<Task> taskList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS,
                null,
                COLUMN_IS_COMPLETED + " = ?",
                new String[]{"0"},
                null, null,
                COLUMN_CREATED_AT + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Task task = cursorToTask(cursor);
                taskList.add(task);
            } while (cursor.moveToNext());

            cursor.close();
        }

        db.close();
        return taskList;
    }

    /**
     * Method to get completed tasks
     */
    public List<Task> getCompletedTasks() {
        List<Task> taskList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS,
                null,
                COLUMN_IS_COMPLETED + " = ?",
                new String[]{"1"},
                null, null,
                COLUMN_COMPLETED_AT + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Task task = cursorToTask(cursor);
                taskList.add(task);
            } while (cursor.moveToNext());

            cursor.close();
        }

        db.close();
        return taskList;
    }

    /**
     * Method to update a task
     */
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, task.getTitle());
        values.put(COLUMN_DESCRIPTION, task.getDescription());
        values.put(COLUMN_NOTES, task.getNotes());
        values.put(COLUMN_IMAGE_PATH, task.getImagePath());
        values.put(COLUMN_IS_COMPLETED, task.isCompleted() ? 1 : 0);

        if (task.getDueDate() != null) {
            values.put(COLUMN_DUE_DATE, dbDateFormat.format(task.getDueDate()));
        } else {
            values.putNull(COLUMN_DUE_DATE);
        }

        if (task.getCompletedDate() != null) {
            values.put(COLUMN_COMPLETED_AT, dbDateFormat.format(task.getCompletedDate()));
        } else if (task.isCompleted()) {
            values.put(COLUMN_COMPLETED_AT, dbDateFormat.format(new Date()));
        } else {
            values.putNull(COLUMN_COMPLETED_AT);
        }

        // Updating row
        int rowsAffected = db.update(TABLE_TASKS, values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(task.getId())});

        db.close();
        return rowsAffected;
    }

    /**
     * Method to delete a task
     */
    public boolean deleteTask(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(TABLE_TASKS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});

        db.close();
        return result > 0;
    }

    /**
     * Method to delete all tasks
     */
    public void deleteAllTasks() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TASKS, null, null);
        db.close();
    }

    /**
     * Method to get task count
     */
    public int getTaskCount() {
        String countQuery = "SELECT * FROM " + TABLE_TASKS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);

        int count = cursor != null ? cursor.getCount() : 0;

        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return count;
    }

    /**
     * Method to get completed task count
     */
    public int getCompletedTaskCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS,
                null,
                COLUMN_IS_COMPLETED + " = ?",
                new String[]{"1"},
                null, null, null);

        int count = cursor != null ? cursor.getCount() : 0;

        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return count;
    }

    /**
     * Method to search tasks by title or description
     */
    public List<Task> searchTasks(String query) {
        List<Task> taskList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS,
                null,
                COLUMN_TITLE + " LIKE ? OR " + COLUMN_DESCRIPTION + " LIKE ?",
                new String[]{"%" + query + "%", "%" + query + "%"},
                null, null,
                COLUMN_CREATED_AT + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Task task = cursorToTask(cursor);
                taskList.add(task);
            } while (cursor.moveToNext());

            cursor.close();
        }

        db.close();
        return taskList;
    }

    /**
     * Method to mark task as completed
     */
    public boolean markTaskAsCompleted(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_COMPLETED, 1);
        values.put(COLUMN_COMPLETED_AT, dbDateFormat.format(new Date()));

        int result = db.update(TABLE_TASKS, values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(taskId)});

        db.close();
        return result > 0;
    }

    /**
     * Method to mark task as not completed
     */
    public boolean markTaskAsNotCompleted(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_COMPLETED, 0);
        values.putNull(COLUMN_COMPLETED_AT);

        int result = db.update(TABLE_TASKS, values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(taskId)});

        db.close();
        return result > 0;
    }

    /**
     * Method to get overdue tasks
     */
    public List<Task> getOverdueTasks() {
        List<Task> taskList = new ArrayList<>();
        String currentDate = dbDateFormat.format(new Date());

        String query = "SELECT * FROM " + TABLE_TASKS
                + " WHERE " + COLUMN_IS_COMPLETED + " = 0"
                + " AND " + COLUMN_DUE_DATE + " IS NOT NULL"
                + " AND " + COLUMN_DUE_DATE + " < ?"
                + " ORDER BY " + COLUMN_DUE_DATE + " ASC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{currentDate});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Task task = cursorToTask(cursor);
                taskList.add(task);
            } while (cursor.moveToNext());

            cursor.close();
        }

        db.close();
        return taskList;
    }

    /**
     * Method to get tasks due today
     */
    public List<Task> getTasksDueToday() {
        List<Task> taskList = new ArrayList<>();

        // Get today's date at start and end of day
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = dateFormat.format(new Date());
        String todayStart = today + " 00:00:00";
        String todayEnd = today + " 23:59:59";

        String query = "SELECT * FROM " + TABLE_TASKS
                + " WHERE " + COLUMN_IS_COMPLETED + " = 0"
                + " AND " + COLUMN_DUE_DATE + " IS NOT NULL"
                + " AND " + COLUMN_DUE_DATE + " BETWEEN ? AND ?"
                + " ORDER BY " + COLUMN_DUE_DATE + " ASC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{todayStart, todayEnd});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Task task = cursorToTask(cursor);
                taskList.add(task);
            } while (cursor.moveToNext());

            cursor.close();
        }

        db.close();
        return taskList;
    }

    // ========== HELPER METHODS ==========

    /**
     * Convert Cursor to Task object
     * INI METHOD YANG DIPANGGIL DI cursorToTask()!
     */
    private Task cursorToTask(Cursor cursor) {
        Task task = new Task();

        // Get column indices
        int idIndex = cursor.getColumnIndex(COLUMN_ID);
        int titleIndex = cursor.getColumnIndex(COLUMN_TITLE);
        int descIndex = cursor.getColumnIndex(COLUMN_DESCRIPTION);
        int notesIndex = cursor.getColumnIndex(COLUMN_NOTES);
        int imageIndex = cursor.getColumnIndex(COLUMN_IMAGE_PATH);
        int completedIndex = cursor.getColumnIndex(COLUMN_IS_COMPLETED);
        int dueDateIndex = cursor.getColumnIndex(COLUMN_DUE_DATE);
        int createdAtIndex = cursor.getColumnIndex(COLUMN_CREATED_AT);
        int completedAtIndex = cursor.getColumnIndex(COLUMN_COMPLETED_AT);

        // Set task properties from cursor
        if (idIndex != -1) task.setId(cursor.getInt(idIndex));
        if (titleIndex != -1) task.setTitle(cursor.getString(titleIndex));
        if (descIndex != -1) task.setDescription(cursor.getString(descIndex));
        if (notesIndex != -1) task.setNotes(cursor.getString(notesIndex));
        if (imageIndex != -1) task.setImagePath(cursor.getString(imageIndex));

        if (completedIndex != -1) {
            task.setCompleted(cursor.getInt(completedIndex) == 1);
        }

        // Parse date strings to Date objects
        try {
            if (dueDateIndex != -1 && !cursor.isNull(dueDateIndex)) {
                String dueDateStr = cursor.getString(dueDateIndex);
                if (dueDateStr != null) {
                    task.setDueDate(dbDateFormat.parse(dueDateStr));
                }
            }

            if (createdAtIndex != -1 && !cursor.isNull(createdAtIndex)) {
                String createdAtStr = cursor.getString(createdAtIndex);
                if (createdAtStr != null) {
                    task.setCreatedAt(dbDateFormat.parse(createdAtStr));
                }
            }

            if (completedAtIndex != -1 && !cursor.isNull(completedAtIndex)) {
                String completedAtStr = cursor.getString(completedAtIndex);
                if (completedAtStr != null) {
                    task.setCompletedDate(dbDateFormat.parse(completedAtStr));
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
            // Set default dates if parsing fails
            task.setCreatedAt(new Date());
        }

        return task;
    }

    /**
     * Method to check if database exists
     */
    public boolean isDatabaseExists() {
        SQLiteDatabase db = null;
        try {
            db = this.getReadableDatabase();
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    /**
     * Method to backup database (simplified)
     */
    public boolean backupDatabase(String backupPath) {
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            db.close();

            // In production, implement actual backup logic
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}