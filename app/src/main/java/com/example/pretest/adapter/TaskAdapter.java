package com.example.pretest.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pretest.R;
import com.example.pretest.model.Task;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    // List of tasks
    private List<Task> taskList;

    // Listener for click events
    private OnTaskClickListener listener;

    // Date formatters
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private SimpleDateFormat timeFormatter = new SimpleDateFormat("HH:mm", Locale.getDefault());

    // Interface for click listeners
    public interface OnTaskClickListener {
        void onTaskClick(int position, Task task);
        void onTaskCheckedChanged(int position, Task task, boolean isChecked);
        void onTaskLongClick(int position, Task task);
    }

    // Constructor
    public TaskAdapter(List<Task> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    /**
     * Create ViewHolder
     */
    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    /**
     * Bind data to ViewHolder
     */
    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.bind(task);

        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null && position != RecyclerView.NO_POSITION) {
                listener.onTaskClick(position, task);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null && position != RecyclerView.NO_POSITION) {
                listener.onTaskLongClick(position, task);
                return true;
            }
            return false;
        });

        // Set checkbox listener (remove previous listeners first)
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(task.isCompleted());

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null && position != RecyclerView.NO_POSITION) {
                listener.onTaskCheckedChanged(position, task, isChecked);
            }
        });
    }

    /**
     * Get item count
     */
    @Override
    public int getItemCount() {
        return taskList != null ? taskList.size() : 0;
    }

    /**
     * Update task list
     */
    public void updateTasks(List<Task> tasks) {
        this.taskList = tasks;
        notifyDataSetChanged();
    }

    /**
     * Add a task
     */
    public void addTask(Task task) {
        taskList.add(0, task);
        notifyItemInserted(0);
    }

    /**
     * Update a task
     */
    public void updateTask(int position, Task task) {
        if (position >= 0 && position < taskList.size()) {
            taskList.set(position, task);
            notifyItemChanged(position);
        }
    }

    /**
     * Remove a task
     */
    public void removeTask(int position) {
        if (position >= 0 && position < taskList.size()) {
            taskList.remove(position);
            notifyItemRemoved(position);
        }
    }

    /**
     * Get task at position
     */
    public Task getTaskAt(int position) {
        if (position >= 0 && position < taskList.size()) {
            return taskList.get(position);
        }
        return null;
    }

    /**
     * Clear all tasks
     */
    public void clearTasks() {
        int size = taskList.size();
        taskList.clear();
        notifyItemRangeRemoved(0, size);
    }

    /**
     * Filter tasks by search query
     */
    public void filterTasks(List<Task> filteredList) {
        taskList = filteredList;
        notifyDataSetChanged();
    }

    /**
     * Sort tasks by different criteria
     */
    public void sortTasks(int sortBy) {
        // Implementation depends on your sorting logic
        // You can implement sorting based on date, title, status, etc.
        notifyDataSetChanged();
    }

    // ========== VIEW HOLDER CLASS ==========

    public static class TaskViewHolder extends RecyclerView.ViewHolder {

        // View components
        public CheckBox checkBox;
        public TextView textTitle;
        public TextView textDescription;
        public TextView textDueDate;
        public TextView textNotesIndicator;
        public ImageView imagePhotoIndicator;
        public View priorityIndicator;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views
            checkBox = itemView.findViewById(R.id.checkbox_task);
            textTitle = itemView.findViewById(R.id.text_task_title);
            textDescription = itemView.findViewById(R.id.text_task_description);
            textDueDate = itemView.findViewById(R.id.text_task_date);
            textNotesIndicator = itemView.findViewById(R.id.text_notes_indicator);
            imagePhotoIndicator = itemView.findViewById(R.id.image_photo_indicator);
            priorityIndicator = itemView.findViewById(R.id.priority_indicator);
        }

        /**
         * Bind task data to views
         */
        public void bind(Task task) {
            // Set title and description
            textTitle.setText(task.getTitle());
            textDescription.setText(task.getDescription() != null ? task.getDescription() : "");

            // Apply strikethrough if task is completed
            if (task.isCompleted()) {
                textTitle.setPaintFlags(textTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                textDescription.setPaintFlags(textDescription.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                textTitle.setAlpha(0.6f);
                textDescription.setAlpha(0.6f);
            } else {
                textTitle.setPaintFlags(textTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                textDescription.setPaintFlags(textDescription.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                textTitle.setAlpha(1.0f);
                textDescription.setAlpha(1.0f);
            }

            // Set due date
            if (task.getDueDate() != null) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                String dueDateText = dateFormat.format(task.getDueDate());

                // Add time if available (you can modify Task model to include time)
                SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                String dueTimeText = timeFormat.format(task.getDueDate());

                textDueDate.setText(dueDateText + " • " + dueTimeText);
                textDueDate.setVisibility(View.VISIBLE);

                // Color code for overdue tasks
                if (task.isOverdue() && !task.isCompleted()) {
                    textDueDate.setTextColor(itemView.getContext().getResources().getColor(android.R.color.holo_red_dark));
                } else if (task.isCompleted()) {
                    textDueDate.setTextColor(itemView.getContext().getResources().getColor(android.R.color.darker_gray));
                } else {
                    textDueDate.setTextColor(itemView.getContext().getResources().getColor(android.R.color.holo_green_dark));
                }
            } else {
                textDueDate.setVisibility(View.GONE);
            }

            // Show notes indicator if task has notes
            if (task.hasNotes()) {
                textNotesIndicator.setVisibility(View.VISIBLE);
                textNotesIndicator.setText("📝");
            } else {
                textNotesIndicator.setVisibility(View.GONE);
            }

            // Show photo indicator if task has image
            if (task.hasImage()) {
                imagePhotoIndicator.setVisibility(View.VISIBLE);
                imagePhotoIndicator.setImageResource(R.drawable.ic_image_placeholder);

                // Load thumbnail if needed (optional)
                // Glide.with(itemView.getContext())
                //      .load(task.getImagePath())
                //      .thumbnail(0.1f)
                //      .into(imagePhotoIndicator);
            } else {
                imagePhotoIndicator.setVisibility(View.GONE);
            }

            // Set priority indicator color based on due date
            if (priorityIndicator != null) {
                if (task.isOverdue() && !task.isCompleted()) {
                    priorityIndicator.setBackgroundColor(itemView.getContext().getResources().getColor(android.R.color.holo_red_dark));
                    priorityIndicator.setVisibility(View.VISIBLE);
                } else if (task.getDueDate() != null && !task.isCompleted()) {
                    // Task due within 24 hours
                    long timeLeft = task.getDueDate().getTime() - System.currentTimeMillis();
                    long hoursLeft = timeLeft / (1000 * 60 * 60);

                    if (hoursLeft <= 24) {
                        priorityIndicator.setBackgroundColor(itemView.getContext().getResources().getColor(android.R.color.holo_orange_dark));
                        priorityIndicator.setVisibility(View.VISIBLE);
                    } else {
                        priorityIndicator.setVisibility(View.GONE);
                    }
                } else {
                    priorityIndicator.setVisibility(View.GONE);
                }
            }

            // Set checkbox state
            checkBox.setChecked(task.isCompleted());
        }
    }

    // ========== HELPER METHODS ==========

    /**
     * Get position of task by ID
     */
    public int getPositionById(int taskId) {
        for (int i = 0; i < taskList.size(); i++) {
            if (taskList.get(i).getId() == taskId) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Swap two tasks (for drag and drop)
     */
    public void swapItems(int fromPosition, int toPosition) {
        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                Task temp = taskList.get(i);
                taskList.set(i, taskList.get(i + 1));
                taskList.set(i + 1, temp);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                Task temp = taskList.get(i);
                taskList.set(i, taskList.get(i - 1));
                taskList.set(i - 1, temp);
            }
        }
        notifyItemMoved(fromPosition, toPosition);
    }

    /**
     * Get all tasks
     */
    public List<Task> getAllTasks() {
        return taskList;
    }

    /**
     * Get completed tasks
     */
    public List<Task> getCompletedTasks() {
        List<Task> completed = new ArrayList<>();
        for (Task task : taskList) {
            if (task.isCompleted()) {
                completed.add(task);
            }
        }
        return completed;
    }

    /**
     * Get active tasks
     */
    public List<Task> getActiveTasks() {
        List<Task> active = new ArrayList<>();
        for (Task task : taskList) {
            if (!task.isCompleted()) {
                active.add(task);
            }
        }
        return active;
    }

    /**
     * Check if list is empty
     */
    public boolean isEmpty() {
        return taskList == null || taskList.isEmpty();
    }
}