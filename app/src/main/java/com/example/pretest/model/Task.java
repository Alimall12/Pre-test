package com.example.pretest.model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Task implements Serializable {

    // Fields
    private int id;
    private String title;
    private String description;
    private String notes;
    private String imagePath;
    private boolean isCompleted;
    private Date dueDate;
    private Date createdAt;
    private Date completedAt;

    // Date formatters
    private SimpleDateFormat displayDateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private SimpleDateFormat displayDateTimeFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    // Constructors
    public Task() {
        this.createdAt = new Date();
        this.isCompleted = false;
    }

    public Task(String title, String description) {
        this();
        this.title = title;
        this.description = description;
    }

    public Task(String title, String description, Date dueDate) {
        this(title, description);
        this.dueDate = dueDate;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getNotes() {
        return notes;
    }

    public String getImagePath() {
        return imagePath;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Date getCompletedDate() {
        return completedAt;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
        if (completed && completedAt == null) {
            completedAt = new Date();
        } else if (!completed) {
            completedAt = null;
        }
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public void setCompletedDate(Date completedAt) {
        this.completedAt = completedAt;
    }

    // Helper methods for display
    public String getFormattedDueDate() {
        if (dueDate != null) {
            return displayDateFormat.format(dueDate);
        }
        return null;
    }

    public String getFormattedCreatedAt() {
        if (createdAt != null) {
            return displayDateTimeFormat.format(createdAt);
        }
        return null;
    }

    public String getFormattedCompletedAt() {
        if (completedAt != null) {
            return displayDateTimeFormat.format(completedAt);
        }
        return null;
    }

    // Boolean helper methods
    public boolean hasImage() {
        return imagePath != null && !imagePath.trim().isEmpty();
    }

    public boolean hasNotes() {
        return notes != null && !notes.trim().isEmpty();
    }

    public boolean hasDueDate() {
        return dueDate != null;
    }

    // ★★★ TAMBAHKAN METHOD INI ★★★
    public boolean isOverdue() {
        if (dueDate == null || isCompleted) {
            return false;
        }
        Date now = new Date();
        return dueDate.before(now); // dueDate sudah lewat dari waktu sekarang
    }

    // Status methods
    public String getStatus() {
        if (isCompleted) {
            return "Selesai";
        } else if (isOverdue()) {
            return "Terlambat";
        } else {
            return "Aktif";
        }
    }

    // Helper untuk mendapatkan warna status (opsional)
    public int getStatusColor() {
        if (isCompleted) {
            return android.R.color.holo_green_dark; // Hijau untuk selesai
        } else if (isOverdue()) {
            return android.R.color.holo_red_dark; // Merah untuk terlambat
        } else {
            return android.R.color.holo_orange_dark; // Oranye untuk aktif
        }
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", completed=" + isCompleted +
                ", dueDate=" + (dueDate != null ? displayDateFormat.format(dueDate) : "null") +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return id == task.id;
    }

    @Override
    public int hashCode() {
        return id;
    }
    // Di kelas Task.java, tambahkan method untuk validasi
    public boolean canAddAttachments() {
        return isCompleted; // Hanya task selesai yang bisa punya attachment
    }

    public String getAttachmentSummary() {
        if (!isCompleted) return "Belum selesai";

        StringBuilder summary = new StringBuilder();
        if (hasNotes()) summary.append("Catatan");
        if (hasImage()) {
            if (summary.length() > 0) summary.append(", ");
            summary.append("Foto");
        }

        return summary.length() > 0 ? summary.toString() : "Tidak ada lampiran";
    }
}