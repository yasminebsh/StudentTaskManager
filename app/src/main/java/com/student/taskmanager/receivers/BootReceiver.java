package com.student.taskmanager.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.student.taskmanager.database.AppDatabase;
import com.student.taskmanager.models.Task;
import com.student.taskmanager.utils.ReminderManager;

import java.util.List;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // Reschedule all pending reminders after device reboot
            AppDatabase db = AppDatabase.getInstance(context);
            List<Task> tasks = db.taskDao().getTasksNeedingReminder();

            for (Task task : tasks) {
                if (task.getReminderTimeMillis() > System.currentTimeMillis()) {
                    ReminderManager.scheduleReminder(context, task);
                }
            }
        }
    }
}
