package com.student.taskmanager.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks",
    foreignKeys = @ForeignKey(
        entity = User.class,
        parentColumns = "id",
        childColumns = "userId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("userId")}
)
public class Task {

    // Priority Constants
    public static final int PRIORITY_LOW = 0;
    public static final int PRIORITY_MEDIUM = 1;
    public static final int PRIORITY_HIGH = 2;

    // Status Constants
    public static final int STATUS_TODO = 0;
    public static final int STATUS_IN_PROGRESS = 1;
    public static final int STATUS_DONE = 2;
    public static final int STATUS_OVERDUE = 3;

    // Category Constants
    public static final String CATEGORY_COURS = "Cours";
    public static final String CATEGORY_DEVOIR = "Devoir";
    public static final String CATEGORY_EXAMEN = "Examen";
    public static final String CATEGORY_PROJET = "Projet";
    public static final String CATEGORY_PERSONNEL = "Personnel";
    public static final String CATEGORY_AUTRE = "Autre";

    // Reminder Constants (minutes before)
    public static final int REMINDER_NONE = -1;
    public static final int REMINDER_15MIN = 15;
    public static final int REMINDER_30MIN = 30;
    public static final int REMINDER_1H = 60;
    public static final int REMINDER_1DAY = 1440;

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;
    private String title;
    private String description;
    private String category;
    private int priority;
    private int status;
    private long dueDateMillis;
    private int reminderMinutesBefore;
    private String assignedTo; // Binôme partner name
    private String notes;
    private long createdAt;
    private long updatedAt;
    private boolean isNotified;

    public Task() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.status = STATUS_TODO;
        this.priority = PRIORITY_MEDIUM;
        this.reminderMinutesBefore = REMINDER_NONE;
        this.isNotified = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public long getDueDateMillis() { return dueDateMillis; }
    public void setDueDateMillis(long dueDateMillis) { this.dueDateMillis = dueDateMillis; }

    public int getReminderMinutesBefore() { return reminderMinutesBefore; }
    public void setReminderMinutesBefore(int reminderMinutesBefore) { this.reminderMinutesBefore = reminderMinutesBefore; }

    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public boolean isNotified() { return isNotified; }
    public void setNotified(boolean notified) { isNotified = notified; }

    // Helper Methods
    public String getPriorityLabel() {
        switch (priority) {
            case PRIORITY_HIGH: return "Haute";
            case PRIORITY_MEDIUM: return "Moyenne";
            case PRIORITY_LOW: return "Basse";
            default: return "Moyenne";
        }
    }

    public String getStatusLabel() {
        switch (status) {
            case STATUS_TODO: return "À faire";
            case STATUS_IN_PROGRESS: return "En cours";
            case STATUS_DONE: return "Terminée";
            case STATUS_OVERDUE: return "En retard";
            default: return "À faire";
        }
    }

    public boolean isOverdue() {
        return dueDateMillis < System.currentTimeMillis() && status != STATUS_DONE;
    }

    public boolean isCompleted() {
        return status == STATUS_DONE;
    }

    public long getReminderTimeMillis() {
        if (reminderMinutesBefore == REMINDER_NONE) return -1;
        return dueDateMillis - (reminderMinutesBefore * 60 * 1000L);
    }
}
