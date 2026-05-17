package com.student.taskmanager.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.student.taskmanager.models.Task;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertTask(Task task);

    @Update
    void updateTask(Task task);

    @Delete
    void deleteTask(Task task);

    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY dueDateMillis ASC")
    List<Task> getAllTasksForUser(int userId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND status != 2 ORDER BY dueDateMillis ASC")
    List<Task> getPendingTasksForUser(int userId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND status = 2")
    List<Task> getCompletedTasksForUser(int userId);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND dueDateMillis < :now AND status != 2")
    List<Task> getOverdueTasks(int userId, long now);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND dueDateMillis BETWEEN :startOfDay AND :endOfDay ORDER BY dueDateMillis ASC")
    List<Task> getTasksForDay(int userId, long startOfDay, long endOfDay);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND category = :category ORDER BY dueDateMillis ASC")
    List<Task> getTasksByCategory(int userId, String category);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND priority = :priority ORDER BY dueDateMillis ASC")
    List<Task> getTasksByPriority(int userId, int priority);

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    Task getTaskById(int taskId);

    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId")
    int getTotalTaskCount(int userId);

    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId AND status = 2")
    int getCompletedTaskCount(int userId);

    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId AND status != 2 AND dueDateMillis < :now")
    int getOverdueTaskCount(int userId, long now);

    /** Efficient per-category count — avoids loading full Task objects. */
    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId AND category = :category")
    int getCategoryCount(int userId, String category);

    @Query("SELECT * FROM tasks WHERE userId = :userId AND dueDateMillis BETWEEN :start AND :end ORDER BY dueDateMillis ASC")
    List<Task> getTasksInRange(int userId, long start, long end);

    @Query("UPDATE tasks SET isNotified = 1 WHERE id = :taskId")
    void markAsNotified(int taskId);

    @Query("SELECT * FROM tasks WHERE isNotified = 0 AND reminderMinutesBefore != -1 AND status != 2")
    List<Task> getTasksNeedingReminder();

    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY createdAt DESC LIMIT 5")
    List<Task> getRecentTasks(int userId);
}
