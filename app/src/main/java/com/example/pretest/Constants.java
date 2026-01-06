package com.example.pretest;

public class Constants {

    // Request codes
    public static final int REQUEST_ADD_TASK = 100;
    public static final int REQUEST_EDIT_TASK = 101;
    public static final int REQUEST_VIEW_TASK = 102;

    // Intent extras
    public static final String EXTRA_TASK_ID = "task_id";
    public static final String EXTRA_TASK_TITLE = "task_title";
    public static final String EXTRA_TASK_DESCRIPTION = "task_description";
    public static final String EXTRA_TASK_NOTES = "task_notes";
    public static final String EXTRA_TASK_IMAGE = "task_image";
    public static final String EXTRA_TASK_COMPLETED = "task_completed";

    // Database constants
    public static final String DATABASE_NAME = "tasks.db";
    public static final int DATABASE_VERSION = 1;

    // Table and column names
    public static final String TABLE_TASKS = "tasks";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_NOTES = "notes";
    public static final String COLUMN_IMAGE_PATH = "image_path";
    public static final String COLUMN_IS_COMPLETED = "is_completed";
    public static final String COLUMN_DUE_DATE = "due_date";
    public static final String COLUMN_CREATED_AT = "created_at";
    public static final String COLUMN_COMPLETED_AT = "completed_at";

    // Date formats
    public static final String DATE_FORMAT = "dd/MM/yyyy";
    public static final String DATETIME_FORMAT = "dd/MM/yyyy HH:mm";
    public static final String DATETIME_DB_FORMAT = "yyyy-MM-dd HH:mm:ss";

    // File provider authority
    public static final String FILE_PROVIDER_AUTHORITY = "com.example.pretest.fileprovider";

    // Permission request codes
    public static final int PERMISSION_CAMERA = 200;
    public static final int PERMISSION_STORAGE = 201;

    // Image constants
    public static final int REQUEST_IMAGE_CAPTURE = 300;
    public static final int REQUEST_IMAGE_PICK = 301;
    public static final String IMAGE_DIRECTORY = "task_images";
}