package com.student.taskmanager.utils;

import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.app.PendingIntent;
import android.os.Build;
import android.util.Log;

import com.student.taskmanager.models.Task;
import com.student.taskmanager.receivers.ReminderReceiver;

public class ReminderManager {

    private static final String TAG = "ReminderManager";

    public static void scheduleReminder(Context context, Task task) {
        if (task.getReminderMinutesBefore() == Task.REMINDER_NONE) return;

        long reminderTime = task.getReminderTimeMillis();
        if (reminderTime <= System.currentTimeMillis()) return; // Already passed

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        // FIX: On Android 12+ (S), the app must hold SCHEDULE_EXACT_ALARM or
        // USE_EXACT_ALARM permission, or canScheduleExactAlarms() must return true.
        // If exact alarms are not permitted, fall back to an inexact alarm.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.w(TAG, "Exact alarm permission not granted; using inexact alarm for task "
                        + task.getId());
                alarmManager.set(AlarmManager.RTC_WAKEUP, reminderTime, buildPendingIntent(context, task));
                return;
            }
        }

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("task_id", task.getId());
        intent.putExtra("task_title", task.getTitle());

        PendingIntent pendingIntent = buildPendingIntent(context, task);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);
        }
    }

    public static void cancelReminder(Context context, int taskId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, taskId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        alarmManager.cancel(pendingIntent);
    }

    private static PendingIntent buildPendingIntent(Context context, Task task) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("task_id", task.getId());
        intent.putExtra("task_title", task.getTitle());
        return PendingIntent.getBroadcast(
                context, task.getId(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
