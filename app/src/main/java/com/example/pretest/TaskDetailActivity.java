package com.example.pretest;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.pretest.database.TaskDatabaseHelper;
import com.example.pretest.model.Task;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskDetailActivity extends AppCompatActivity {

    // UI Components
    private TextView textViewTitle, textViewDescription, textViewNotes;
    private TextView textViewDueDate, textViewStatus, textViewCreatedAt, textViewCompletedAt;
    private TextView textViewAttachmentInfo;
    private ImageView imageViewPhoto;
    private Button buttonEdit, buttonDelete;

    // Variables
    private TaskDatabaseHelper databaseHelper;
    private Task task;
    private int taskId;

    // Date formatters
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private SimpleDateFormat datetimeFormatter = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        // Get task ID from intent
        taskId = getIntent().getIntExtra("TASK_ID", -1);
        if (taskId == -1) {
            Toast.makeText(this, "Tugas tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize database helper
        databaseHelper = new TaskDatabaseHelper(this);

        // Initialize views
        initializeViews();

        // Load task data
        loadTaskData();

        // Setup button listeners
        setupButtonListeners();
    }

    private void initializeViews() {
        textViewTitle = findViewById(R.id.text_view_title);
        textViewDescription = findViewById(R.id.text_view_description);
        textViewNotes = findViewById(R.id.text_view_notes);
        textViewDueDate = findViewById(R.id.text_view_due_date);
        textViewStatus = findViewById(R.id.text_view_status);
        textViewCreatedAt = findViewById(R.id.text_view_created_at);
        textViewCompletedAt = findViewById(R.id.text_view_completed_at);
        textViewAttachmentInfo = findViewById(R.id.text_view_attachment_info);
        imageViewPhoto = findViewById(R.id.image_view_photo);
        buttonEdit = findViewById(R.id.button_edit);
        buttonDelete = findViewById(R.id.button_delete);
    }

    private void loadTaskData() {
        // Get task from database
        task = databaseHelper.getTask(taskId);

        if (task == null) {
            Toast.makeText(this, "Tugas tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display task data
        textViewTitle.setText(task.getTitle());
        textViewDescription.setText(task.getDescription() != null ? task.getDescription() : "Tidak ada deskripsi");

        // Display notes - hanya jika task selesai
        if (task.isCompleted()) {
            if (task.getNotes() != null && !task.getNotes().isEmpty()) {
                textViewNotes.setText(task.getNotes());
                textViewNotes.setVisibility(View.VISIBLE);
            } else {
                textViewNotes.setText("Tidak ada catatan penyelesaian");
                textViewNotes.setVisibility(View.VISIBLE);
            }
        } else {
            textViewNotes.setVisibility(View.GONE);
        }

        // Display due date
        if (task.getDueDate() != null) {
            textViewDueDate.setText("Tanggal Jatuh Tempo: " + dateFormatter.format(task.getDueDate()));
            textViewDueDate.setVisibility(View.VISIBLE);
        } else {
            textViewDueDate.setVisibility(View.GONE);
        }

        // Display status
        if (task.isCompleted()) {
            textViewStatus.setText("Status: Selesai ✓");
            textViewStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            textViewStatus.setText("Status: Belum Selesai");
            textViewStatus.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
        }

        // Display created date
        if (task.getCreatedAt() != null) {
            textViewCreatedAt.setText("Dibuat: " + datetimeFormatter.format(task.getCreatedAt()));
        }

        // Display completed date if task is completed
        if (task.isCompleted() && task.getCompletedDate() != null) {
            textViewCompletedAt.setText("Diselesaikan: " + datetimeFormatter.format(task.getCompletedDate()));
            textViewCompletedAt.setVisibility(View.VISIBLE);
        } else {
            textViewCompletedAt.setVisibility(View.GONE);
        }

        // Tampilkan info attachment
        updateAttachmentInfo();

        // Display image if exists and task is completed
        if (task.isCompleted() && task.getImagePath() != null && !task.getImagePath().isEmpty()) {
            loadAndDisplayImage();
        } else {
            imageViewPhoto.setVisibility(View.GONE);
        }
    }

    private void updateAttachmentInfo() {
        if (task.isCompleted()) {
            boolean hasNotes = task.getNotes() != null && !task.getNotes().isEmpty();
            boolean hasImage = task.getImagePath() != null && !task.getImagePath().isEmpty();

            StringBuilder info = new StringBuilder("Lampiran: ");

            if (hasNotes && hasImage) {
                info.append("Catatan & Foto");
            } else if (hasNotes) {
                info.append("Catatan");
            } else if (hasImage) {
                info.append("Foto");
            } else {
                info.append("Tidak ada lampiran");
            }

            textViewAttachmentInfo.setText(info.toString());
            textViewAttachmentInfo.setVisibility(View.VISIBLE);
        } else {
            textViewAttachmentInfo.setVisibility(View.GONE);
        }
    }

    private void loadAndDisplayImage() {
        try {
            String imagePath = task.getImagePath();
            Log.d("TaskDetail", "Mencoba memuat gambar dari: " + imagePath);

            // Check if file exists
            File imageFile = new File(imagePath);

            if (!imageFile.exists()) {
                Log.e("TaskDetail", "File tidak ditemukan: " + imagePath);
                imageViewPhoto.setImageResource(R.drawable.ic_image_placeholder);
                imageViewPhoto.setVisibility(View.VISIBLE);
                Toast.makeText(this, "File gambar tidak ditemukan", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check file size
            long fileSize = imageFile.length();
            Log.d("TaskDetail", "Ukuran file: " + fileSize + " bytes");

            if (fileSize == 0) {
                Log.e("TaskDetail", "File kosong");
                imageViewPhoto.setImageResource(R.drawable.ic_image_placeholder);
                imageViewPhoto.setVisibility(View.VISIBLE);
                Toast.makeText(this, "File gambar kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            // Load and display image
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);

            if (bitmap != null) {
                imageViewPhoto.setImageBitmap(bitmap);
                imageViewPhoto.setVisibility(View.VISIBLE);

                // Add click listener untuk zoom
                imageViewPhoto.setOnClickListener(v -> showImageFullScreen(bitmap));

                Log.d("TaskDetail", "Gambar berhasil dimuat. Dimensi: " +
                        bitmap.getWidth() + "x" + bitmap.getHeight());
            } else {
                Log.e("TaskDetail", "Gagal decode bitmap");
                imageViewPhoto.setImageResource(R.drawable.ic_image_placeholder);
                imageViewPhoto.setVisibility(View.VISIBLE);
                Toast.makeText(this, "Gagal memuat gambar", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("TaskDetail", "Error memuat gambar: " + e.getMessage(), e);
            imageViewPhoto.setImageResource(R.drawable.ic_image_placeholder);
            imageViewPhoto.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showImageFullScreen(Bitmap bitmap) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        ImageView fullScreenImageView = new ImageView(this);
        fullScreenImageView.setImageBitmap(bitmap);
        fullScreenImageView.setScaleType(ImageView.ScaleType.FIT_CENTER);

        // Set click listener untuk close
        fullScreenImageView.setOnClickListener(v -> {
            // Dapatkan dialog dari tag
            if (fullScreenImageView.getTag() instanceof AlertDialog) {
                ((AlertDialog) fullScreenImageView.getTag()).dismiss();
            }
        });

        AlertDialog dialog = builder.setView(fullScreenImageView)
                .setCancelable(true)
                .create();

        // Simpan reference ke dialog
        fullScreenImageView.setTag(dialog);

        dialog.show();
    }

    private void setupButtonListeners() {
        // Edit button
        buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(TaskDetailActivity.this, AddEditTaskActivity.class);
            intent.putExtra("TASK_ID", taskId);
            startActivityForResult(intent, 101);
        });

        // Delete button
        buttonDelete.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Tugas")
                .setMessage("Apakah Anda yakin ingin menghapus tugas \"" + task.getTitle() + "\"?")
                .setPositiveButton("Hapus", (dialog, which) -> deleteTask())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteTask() {
        // Hapus file gambar jika ada
        if (task.getImagePath() != null && !task.getImagePath().isEmpty()) {
            File imageFile = new File(task.getImagePath());
            if (imageFile.exists()) {
                boolean deleted = imageFile.delete();
                Log.d("TaskDetail", "File gambar dihapus: " + deleted);
            }
        }

        // Hapus dari database
        boolean success = databaseHelper.deleteTask(taskId);

        if (success) {
            Toast.makeText(this, "Tugas berhasil dihapus", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Gagal menghapus tugas", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            // Refresh data after edit
            loadTaskData();

            // Notify MainActivity to refresh list
            setResult(RESULT_OK);
        }
    }

    // Helper method untuk copy image (digunakan jika perlu)
    private String copyImageToAppDir(Uri uri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "TASK_IMG_" + timeStamp + ".jpg";

        File storageDir = getExternalFilesDir(null);
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }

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