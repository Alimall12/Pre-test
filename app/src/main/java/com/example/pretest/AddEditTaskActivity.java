package com.example.pretest;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.example.pretest.database.TaskDatabaseHelper;
import com.example.pretest.model.Task;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.database.Cursor;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;
import android.content.ContentResolver;

public class AddEditTaskActivity extends AppCompatActivity {

    // UI Components
    private EditText editTextTitle, editTextDescription, editTextNotes;
    private TextView textDueDate;
    private Button buttonSelectDate, buttonSave, buttonCancel;
    private Button buttonTakePhoto, buttonSelectPhoto;
    private ImageView imageViewPhoto;
    private CheckBox checkBoxCompleted;
    private LinearLayout layoutNotesPhoto; // Container untuk notes & photo

    // Variables
    private TaskDatabaseHelper databaseHelper;
    private Task currentTask;
    private Date selectedDueDate;
    private String imagePath;
    private File photoFile;

    // Constants
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final int REQUEST_STORAGE_PERMISSION = 101;
    private static final int REQUEST_ALL_PERMISSIONS = 102;


    // Date formatter
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        // Initialize database helper
        databaseHelper = new TaskDatabaseHelper(this);

        // Initialize views
        initializeViews();

        // Check if editing existing task
        checkIfEditing();

        // Setup listeners
        setupListeners();

        // Initially hide notes & photo section
        updateNotesPhotoVisibility();

        // ★★★ LOG PERMISSIONS STATUS ★★★
        logPermissionStatus();
    }
    private void logPermissionStatus() {
        StringBuilder log = new StringBuilder("Permission Status:\n");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean hasMediaImages = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
            boolean hasWriteStorage = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;

            log.append("READ_MEDIA_IMAGES: ").append(hasMediaImages).append("\n");
            log.append("WRITE_EXTERNAL_STORAGE: ").append(hasWriteStorage).append("\n");
        } else {
            boolean hasReadStorage = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
            boolean hasWriteStorage = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;

            log.append("READ_EXTERNAL_STORAGE: ").append(hasReadStorage).append("\n");
            log.append("WRITE_EXTERNAL_STORAGE: ").append(hasWriteStorage).append("\n");
        }

        Log.d("PermissionDebug", log.toString());
    }

    private void initializeViews() {
        editTextTitle = findViewById(R.id.edit_text_title);
        editTextDescription = findViewById(R.id.edit_text_description);
        editTextNotes = findViewById(R.id.edit_text_notes);
        textDueDate = findViewById(R.id.text_due_date);
        buttonSelectDate = findViewById(R.id.button_select_date);
        buttonSave = findViewById(R.id.button_save);
        buttonCancel = findViewById(R.id.button_cancel);
        buttonTakePhoto = findViewById(R.id.button_take_photo);
        buttonSelectPhoto = findViewById(R.id.button_select_photo);
        imageViewPhoto = findViewById(R.id.image_view_photo);
        checkBoxCompleted = findViewById(R.id.checkbox_completed);
        layoutNotesPhoto = findViewById(R.id.layout_notes_photo); // ID baru

        // Set default due date text
        textDueDate.setText("Pilih tanggal (opsional)");
    }

    private void checkIfEditing() {
        // Check if we're editing an existing task
        if (getIntent().hasExtra("TASK_ID")) {
            int taskId = getIntent().getIntExtra("TASK_ID", -1);
            if (taskId != -1) {
                currentTask = databaseHelper.getTask(taskId);
                if (currentTask != null) {
                    populateTaskData();
                    setTitle("Edit Tugas");
                }
            }
        } else {
            setTitle("Tambah Tugas Baru");
        }
    }

    private void populateTaskData() {
        if (currentTask == null) return;

        // Populate form with existing task data
        editTextTitle.setText(currentTask.getTitle());
        editTextDescription.setText(currentTask.getDescription());
        editTextNotes.setText(currentTask.getNotes());
        checkBoxCompleted.setChecked(currentTask.isCompleted());

        // Set due date if exists
        if (currentTask.getDueDate() != null) {
            selectedDueDate = currentTask.getDueDate();
            textDueDate.setText(dateFormatter.format(selectedDueDate));
        }

        // Load image if exists
        if (currentTask.getImagePath() != null && !currentTask.getImagePath().isEmpty()) {
            imagePath = currentTask.getImagePath();
            imageViewPhoto.setImageResource(R.drawable.ic_image_placeholder);
            imageViewPhoto.setVisibility(View.VISIBLE);
        }

        // Update visibility based on completion status
        updateNotesPhotoVisibility();
    }

    private void setupListeners() {
        // Date picker button
        buttonSelectDate.setOnClickListener(v -> showDatePickerDialog());

        // Save button
        buttonSave.setOnClickListener(v -> saveTask());

        // Cancel button
        buttonCancel.setOnClickListener(v -> finish());

        // Take photo button
        buttonTakePhoto.setOnClickListener(v -> {
            if (checkBoxCompleted.isChecked()) {
                requestCameraPermission();
            } else {
                Toast.makeText(this, "Hanya task yang selesai bisa melampirkan foto", Toast.LENGTH_SHORT).show();
            }
        });

        // Select photo button
        buttonSelectPhoto.setOnClickListener(v -> {
            if (checkBoxCompleted.isChecked()) {
                requestStoragePermission();
            } else {
                Toast.makeText(this, "Hanya task yang selesai bisa melampirkan foto", Toast.LENGTH_SHORT).show();
            }
        });

        // Checkbox listener untuk show/hide notes & photo section
        checkBoxCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateNotesPhotoVisibility();

            if (isChecked) {
                Toast.makeText(this, "Task selesai! Sekarang bisa tambah catatan dan foto", Toast.LENGTH_SHORT).show();
            } else {
                // Clear notes and photo when task is marked as not completed
                if (currentTask == null || !currentTask.isCompleted()) {
                    editTextNotes.setText("");
                    imagePath = null;
                    imageViewPhoto.setVisibility(View.GONE);
                }
            }
        });
    }

    private void updateNotesPhotoVisibility() {
        boolean isCompleted = checkBoxCompleted.isChecked();

        if (layoutNotesPhoto != null) {
            if (isCompleted) {
                layoutNotesPhoto.setVisibility(View.VISIBLE);
                buttonTakePhoto.setEnabled(true);
                buttonSelectPhoto.setEnabled(true);
                editTextNotes.setEnabled(true);
            } else {
                layoutNotesPhoto.setVisibility(View.GONE);
                buttonTakePhoto.setEnabled(false);
                buttonSelectPhoto.setEnabled(false);
                editTextNotes.setEnabled(false);

                // Show message jika sedang edit task yang belum selesai
                if (currentTask != null && currentTask.isCompleted()) {
                    // Jika task sudah selesai sebelumnya, tetap tampilkan notes & photo
                    layoutNotesPhoto.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        if (selectedDueDate != null) {
            calendar.setTime(selectedDueDate);
        }

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    Calendar selectedCalendar = Calendar.getInstance();
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay);
                    selectedDueDate = selectedCalendar.getTime();
                    textDueDate.setText(dateFormatter.format(selectedDueDate));
                },
                year, month, day
        );

        datePickerDialog.show();
    }

    private void saveTask() {
        // Validate input
        String title = editTextTitle.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Judul tugas harus diisi", Toast.LENGTH_SHORT).show();
            editTextTitle.requestFocus();
            return;
        }

        String description = editTextDescription.getText().toString().trim();
        String notes = editTextNotes.getText().toString().trim();
        boolean isCompleted = checkBoxCompleted.isChecked();

        // Validate: jika task selesai, foto dan notes opsional (boleh kosong)
        // Validate: jika task belum selesai, tidak boleh ada foto/notes
        if (!isCompleted && (!TextUtils.isEmpty(notes) || imagePath != null)) {
            Toast.makeText(this, "Catatan dan foto hanya untuk task yang selesai", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create or update task
        Task task;
        if (currentTask != null) {
            // Update existing task
            task = currentTask;
        } else {
            // Create new task
            task = new Task();
            task.setCreatedAt(new Date());
        }

        // Set task properties
        task.setTitle(title);
        task.setDescription(description);
        task.setCompleted(isCompleted);

        // Only set notes and image if task is completed
        if (isCompleted) {
            task.setNotes(notes);
            task.setImagePath(imagePath);

            if (task.getCompletedDate() == null) {
                task.setCompletedDate(new Date());
            }
        } else {
            task.setNotes(null);
            task.setImagePath(null);
            task.setCompletedDate(null);
        }

        task.setDueDate(selectedDueDate);

        // Save to database
        boolean success;
        if (currentTask != null) {
            success = databaseHelper.updateTask(task) > 0;
        } else {
            success = databaseHelper.addTask(task) != -1;
        }

        // Show result message
        if (success) {
            String message = currentTask != null ? "Tugas berhasil diperbarui" : "Tugas berhasil ditambahkan";
            if (isCompleted && (!TextUtils.isEmpty(notes) || imagePath != null)) {
                message += " dengan lampiran";
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

            // Set result and finish
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Gagal menyimpan tugas", Toast.LENGTH_SHORT).show();
        }
    }

    private void requestCameraPermission() {
        if (!checkBoxCompleted.isChecked()) {
            Toast.makeText(this, "Tandai task sebagai selesai dulu", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        } else {
            openCamera();
        }
    }

    private void requestStoragePermission() {
        if (!checkBoxCompleted.isChecked()) {
            Toast.makeText(this, "Tandai task sebagai selesai dulu", Toast.LENGTH_SHORT).show();
            return;
        }

        // ★★★ PERBAIKAN DI SINI ★★★
        // Cek permission berdasarkan versi Android
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ (API 33+)
            requestAndroid13Permissions();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Android 6.0 - 12 (API 23-32)
            requestLegacyStoragePermissions();
        } else {
            // Android < 6.0 - tidak perlu runtime permission
            openGallery();
        }
    }

    private void requestAndroid13Permissions() {
        List<String> permissionsNeeded = new ArrayList<>();

        // Untuk Android 13+, butuh READ_MEDIA_IMAGES
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_MEDIA_IMAGES);
        }

        // Jika app target SDK < 33, mungkin masih butuh WRITE_EXTERNAL_STORAGE
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsNeeded.toArray(new String[0]),
                    REQUEST_STORAGE_PERMISSION);
        } else {
            // Semua permission sudah diberikan
            openGallery();
        }
    }

    private void requestLegacyStoragePermissions() {
        List<String> permissionsNeeded = new ArrayList<>();

        // Untuk Android < 13, butuh READ dan WRITE_EXTERNAL_STORAGE
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsNeeded.toArray(new String[0]),
                    REQUEST_STORAGE_PERMISSION);
        } else {
            // Semua permission sudah diberikan
            openGallery();
        }
    }

    private boolean hasAllRequiredPermissions() {
        // ★★★ FUNGSI UNTUK CEK SEMUA PERMISSION YANG DIPERLUKAN ★★★
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Android 6.0 - 12
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
        return true; // Android < 6.0 tidak perlu runtime permission
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        // Ensure there's a camera activity to handle the intent
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            // Create the File where the photo should go
            photoFile = createImageFile();

            if (photoFile != null) {
                try {
                    Uri photoURI = FileProvider.getUriForFile(
                            AddEditTaskActivity.this,
                            "com.example.pretest.fileprovider",
                            photoFile
                    );

                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                    takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

                    startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Gagal membuka kamera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            Toast.makeText(this, "Tidak ada aplikasi kamera yang tersedia", Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        try {
            // ★★★ OPTION 1: ACTION_GET_CONTENT (Lebih modern) ★★★
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);

            // Untuk Android 5.0+ berikan flag ini
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
            }

            // ★★★ PENTING: Cek apakah ada app yang bisa handle intent ini ★★★
            if (intent.resolveActivity(getPackageManager()) != null) {
                Log.d("GalleryDebug", "Found activity to handle gallery intent");
                startActivityForResult(Intent.createChooser(intent, "Pilih Foto"), REQUEST_IMAGE_PICK);
            } else {
                // ★★★ OPTION 2: Coba dengan ACTION_PICK ★★★
                Intent pickIntent = new Intent(Intent.ACTION_PICK);
                pickIntent.setType("image/*");

                if (pickIntent.resolveActivity(getPackageManager()) != null) {
                    Log.d("GalleryDebug", "Found activity for ACTION_PICK");
                    startActivityForResult(Intent.createChooser(pickIntent, "Pilih Foto"), REQUEST_IMAGE_PICK);
                } else {
                    // ★★★ OPTION 3: Gunakan MediaStore langsung ★★★
                    openMediaStoreDirectly();
                }
            }
        } catch (Exception e) {
            Log.e("GalleryDebug", "Error opening gallery: " + e.getMessage(), e);
            Toast.makeText(this, "Tidak bisa membuka galeri: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void openMediaStoreDirectly() {
        try {
            // Intent ke MediaStore UI
            Intent mediaStoreIntent = new Intent(Intent.ACTION_VIEW);
            mediaStoreIntent.setData(MediaStore.Images.Media.EXTERNAL_CONTENT_URI);

            if (mediaStoreIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mediaStoreIntent);
                Toast.makeText(this, "Buka galeri melalui MediaStore", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Tidak ada aplikasi galeri yang tersedia", Toast.LENGTH_LONG).show();
                Log.e("GalleryDebug", "No gallery app available");
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";

        // Get the Pictures directory
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        // Create the directory if it doesn't exist
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }

        try {
            // Create the file
            File image = File.createTempFile(
                    imageFileName,  /* prefix */
                    ".jpg",         /* suffix */
                    storageDir      /* directory */
            );

            // Save the file path
            imagePath = image.getAbsolutePath();
            return image;

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal membuat file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return null;
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case REQUEST_STORAGE_PERMISSION:
                // ★★★ PERBAIKI LOGIC CEK PERMISSION RESULT ★★★
                boolean allGranted = true;

                for (int i = 0; i < permissions.length; i++) {
                    if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                        allGranted = false;
                        break;
                    }
                }

                if (allGranted) {
                    // Semua permission diberikan
                    openGallery();
                } else {
                    // Beberapa permission ditolak
                    showPermissionExplanationDialog();
                }
                break;

            case REQUEST_CAMERA_PERMISSION:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openCamera();
                } else {
                    Toast.makeText(this, "Izin kamera diperlukan untuk mengambil foto", Toast.LENGTH_SHORT).show();
                }
                break;
        }
    }
    private void showPermissionExplanationDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Izin Diperlukan")
                .setMessage("Aplikasi memerlukan izin penyimpanan untuk memilih foto dari galeri. " +
                        "Silakan berikan izin di pengaturan aplikasi.")
                .setPositiveButton("Buka Pengaturan", (dialog, which) -> {
                    openAppSettings();
                })
                .setNegativeButton("Nanti", null)
                .show();
    }
    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }
    // ★★★ TAMBAHKAN METHOD INI SEBELUM onActivityResult() ★★★

    /**
     * Method untuk mendapatkan real path file dari URI
     * Support untuk berbagai tipe URI di Android
     */
    private String getRealPathFromURI(Uri uri) {
        try {
            Log.d("PathDebug", "Getting real path for URI: " + uri.toString());

            // 1. Cek jika URI adalah content URI
            if (ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
                return getPathFromContentResolver(uri);
            }
            // 2. Cek jika URI adalah file URI
            else if (ContentResolver.SCHEME_FILE.equals(uri.getScheme())) {
                return uri.getPath();
            }
            // 3. URI tidak dikenal
            else {
                Log.w("PathDebug", "Unknown URI scheme: " + uri.getScheme());
                return null;
            }

        } catch (Exception e) {
            Log.e("PathDebug", "Error getting real path: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Generic method untuk content URI melalui ContentResolver
     */
    private String getPathFromContentResolver(Uri uri) {
        Cursor cursor = null;
        try {
            String[] projection = {MediaStore.Images.Media.DATA};
            cursor = getContentResolver().query(uri, projection, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                String path = cursor.getString(columnIndex);
                Log.d("PathDebug", "ContentResolver path: " + path);
                return path;
            } else {
                // Coba dengan OpenableColumns untuk mendapatkan display name
                cursor = getContentResolver().query(uri, null, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        String fileName = cursor.getString(nameIndex);
                        Log.d("PathDebug", "File name from OpenableColumns: " + fileName);

                        // Create temp file dengan nama asli
                        return createTempFileFromStream(uri, fileName);
                    }
                }
            }
        } catch (Exception e) {
            Log.e("PathDebug", "Error in getPathFromContentResolver", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    /**
     * Buat file temporary dari InputStream
     */
    private String createTempFileFromStream(Uri uri, String fileName) {
        InputStream inputStream = null;
        FileOutputStream outputStream = null;

        try {
            inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                Log.e("PathDebug", "InputStream is null");
                return null;
            }

            // Buat directory temporary jika belum ada
            File cacheDir = getExternalCacheDir();
            if (cacheDir != null && !cacheDir.exists()) {
                cacheDir.mkdirs();
            }

            // Buat file temporary
            File tempFile = new File(cacheDir, "temp_" + System.currentTimeMillis() + "_" + fileName);
            outputStream = new FileOutputStream(tempFile);

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            Log.d("PathDebug", "Created temp file: " + tempFile.getAbsolutePath());
            return tempFile.getAbsolutePath();

        } catch (Exception e) {
            Log.e("PathDebug", "Error creating temp file", e);
            return null;
        } finally {
            try {
                if (inputStream != null) inputStream.close();
                if (outputStream != null) outputStream.close();
            } catch (IOException e) {
                Log.e("PathDebug", "Error closing streams", e);
            }
        }
    }

    /**
     * Method alternatif yang lebih sederhana (untuk kasus umum)
     */
    private String getSimpleRealPath(Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);

        if (cursor != null) {
            try {
                int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                cursor.moveToFirst();
                return cursor.getString(column_index);
            } catch (Exception e) {
                Log.e("PathDebug", "Error in simple method: " + e.getMessage());
                return null;
            } finally {
                cursor.close();
            }
        }
        return null;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Log.d("GalleryDebug", "onActivityResult called - Request: " + requestCode + ", Result: " + resultCode);

        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case REQUEST_IMAGE_CAPTURE:
                    // ... kode kamera ...
                    break;

                case REQUEST_IMAGE_PICK:
                    if (data != null) {
                        Uri selectedImageUri = data.getData();
                        Log.d("GalleryDebug", "Gallery result URI: " + selectedImageUri);

                        if (selectedImageUri != null) {
                            try {
                                // Dapatkan path sebenarnya
                                String realPath = getRealPathFromURI(selectedImageUri);
                                Log.d("GalleryDebug", "Real path: " + realPath);

                                // Copy ke app directory
                                imagePath = copyImageToAppDir(selectedImageUri);
                                Log.d("GalleryDebug", "Copied to: " + imagePath);

                                // Tampilkan preview
                                Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                                        getContentResolver(),
                                        selectedImageUri
                                );

                                if (bitmap != null) {
                                    imageViewPhoto.setImageBitmap(bitmap);
                                    imageViewPhoto.setVisibility(View.VISIBLE);
                                    Toast.makeText(this, "Foto berhasil dipilih", Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                Log.e("GalleryDebug", "Error processing image: " + e.getMessage(), e);
                                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        } else {
                            Log.e("GalleryDebug", "Selected image URI is null");
                            Toast.makeText(this, "Gagal memilih foto", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e("GalleryDebug", "Data intent is null");
                    }
                    break;
            }
        } else if (resultCode == RESULT_CANCELED) {
            Log.d("GalleryDebug", "User cancelled gallery selection");
        }
    }



    private String copyImageToAppDir(Uri uri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "TASK_IMG_" + timeStamp + ".jpg";

        File storageDir = getExternalFilesDir(null);
        File imageFile = new File(storageDir, imageFileName);

        FileOutputStream outputStream = new FileOutputStream(imageFile);
        byte[] buffer = new byte[1024];
        int bytesRead;

        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }

        inputStream.close();
        outputStream.close();

        return imageFile.getAbsolutePath();
    }
}