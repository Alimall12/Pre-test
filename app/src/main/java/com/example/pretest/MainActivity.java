package com.example.pretest;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pretest.adapter.TaskAdapter;
import com.example.pretest.database.TaskDatabaseHelper;
import com.example.pretest.model.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskClickListener {

    private RecyclerView recyclerView;
    private TaskAdapter taskAdapter;
    private List<Task> taskList;
    private TaskDatabaseHelper databaseHelper;
    private FloatingActionButton fabAddTask;
    private TextView textTaskCount;
    private View layoutEmptyState; // ★ ID: layout_empty_state
    private TextView textEmptyMessage; // ★ ID: text_empty_message (tambahan)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi database
        databaseHelper = new TaskDatabaseHelper(this);
        taskList = new ArrayList<>();

        // Inisialisasi view
        initializeViews();

        // Setup RecyclerView
        setupRecyclerView();

        // Load data tugas
        loadTasks();

        // Setup listener untuk FAB
        fabAddTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAddTaskActivity();
            }
        });
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recycler_view_tasks);
        fabAddTask = findViewById(R.id.fab_add_task);
        textTaskCount = findViewById(R.id.text_task_count);

        // ★★★ PERBAIKI DI SINI ★★★
        layoutEmptyState = findViewById(R.id.layout_empty_state); // BUKAN text_empty_state
        textEmptyMessage = findViewById(R.id.text_empty_message); // TextView untuk pesan
    }

    private void setupRecyclerView() {
        // Setup layout manager
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        // Setup adapter
        taskAdapter = new TaskAdapter(taskList, this);
        recyclerView.setAdapter(taskAdapter);
    }

    private void loadTasks() {
        // Clear list terlebih dahulu
        taskList.clear();

        // Ambil semua task dari database
        List<Task> tasks = databaseHelper.getAllTasks();

        // Tambahkan ke list
        taskList.addAll(tasks);

        // Update UI
        updateUI();
    }

    private void updateUI() {
        // Update adapter
        if (taskAdapter != null) {
            taskAdapter.updateTasks(taskList);
        }

        // Update task count
        int totalTasks = taskList.size();
        int completedTasks = 0;

        for (Task task : taskList) {
            if (task.isCompleted()) {
                completedTasks++;
            }
        }

        String taskCountText = totalTasks + " tugas";
        if (completedTasks > 0) {
            taskCountText += " (" + completedTasks + " selesai)";
        }
        textTaskCount.setText(taskCountText);

        // Show/hide empty state
        if (taskList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
            textEmptyMessage.setText("Belum ada tugas. Tambahkan tugas pertama Anda!");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }

    private void openAddTaskActivity() {
        Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
        startActivityForResult(intent, 1); // REQUEST_ADD_TASK = 1
    }

    @Override
    public void onTaskClick(int position, Task task) {
        // Handle ketika task diklik (buka detail)
        if (position >= 0 && position < taskList.size()) {
            Task clickedTask = taskList.get(position);
            openTaskDetailActivity(clickedTask.getId());
        }
    }

    @Override
    public void onTaskCheckedChanged(int position, Task task, boolean isChecked) {
        // Handle ketika checkbox task diubah
        if (position >= 0 && position < taskList.size()) {
            Task updatedTask = taskList.get(position);
            updatedTask.setCompleted(isChecked);

            // Update di database
            databaseHelper.updateTask(updatedTask);

            // Refresh UI
            loadTasks();
        }
    }

    @Override
    public void onTaskLongClick(int position, Task task) {
        // Handle long click (opsional: show delete dialog)
        if (position >= 0 && position < taskList.size()) {
            Task longClickedTask = taskList.get(position);
            showDeleteDialog(longClickedTask);
        }
    }

    private void openTaskDetailActivity(int taskId) {
        Intent intent = new Intent(MainActivity.this, TaskDetailActivity.class);
        intent.putExtra("TASK_ID", taskId); // EXTRA_TASK_ID = "TASK_ID"
        startActivityForResult(intent, 2); // REQUEST_VIEW_TASK = 2
    }

    private void showDeleteDialog(final Task task) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Hapus Tugas")
                .setMessage("Apakah Anda yakin ingin menghapus tugas \"" + task.getTitle() + "\"?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    // Delete task from database
                    databaseHelper.deleteTask(task.getId());
                    // Refresh list
                    loadTasks();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            // Refresh data setelah add/edit task
            loadTasks();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data setiap kali kembali ke MainActivity
        loadTasks();
    }
}