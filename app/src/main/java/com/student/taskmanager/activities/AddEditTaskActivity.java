package com.student.taskmanager.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.student.taskmanager.R;
import com.student.taskmanager.database.AppDatabase;
import com.student.taskmanager.models.Task;
import com.student.taskmanager.utils.DateTimeUtils;
import com.student.taskmanager.utils.ReminderManager;
import com.student.taskmanager.utils.SessionManager;

import java.util.Calendar;

public class AddEditTaskActivity extends AppCompatActivity {

    private TextInputLayout tilTitle, tilDescription, tilCategory, tilPriority,
            tilReminder, tilAssignedTo, tilNotes;
    private TextInputEditText etTitle, etDescription, etAssignedTo, etNotes;
    private AutoCompleteTextView acCategory, acPriority, acReminder;
    private TextView tvDueDate, tvDueTime;
    private MaterialButton btnSave;
    private Toolbar toolbar;

    private AppDatabase db;
    private SessionManager session;
    private Task editingTask; // null if creating new
    private Calendar selectedDateTime = Calendar.getInstance();
    private boolean dateSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        initViews();
        setupDropdowns();

        // Check if editing
        int taskId = getIntent().getIntExtra("task_id", -1);
        if (taskId != -1) {
            editingTask = db.taskDao().getTaskById(taskId);
            if (editingTask != null) populateFields();
            toolbar.setTitle("Modifier la tâche");
        } else {
            toolbar.setTitle("Nouvelle tâche");
        }

        tvDueDate.setOnClickListener(v -> showDatePicker());
        tvDueTime.setOnClickListener(v -> showTimePicker());

        btnSave.setOnClickListener(v -> saveTask());

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(R.anim.slide_in_down, R.anim.fade_out);
            }
        });
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
    }

    private void initViews() {
        toolbar       = findViewById(R.id.toolbar);
        tilTitle      = findViewById(R.id.til_title);
        // FIX: tilDescription, tilAssignedTo, tilNotes were declared but never bound
        tilDescription = findViewById(R.id.til_description);
        tilAssignedTo  = findViewById(R.id.til_assigned_to);
        tilNotes       = findViewById(R.id.til_notes);

        etTitle       = findViewById(R.id.et_title);
        etDescription = findViewById(R.id.et_description);
        acCategory    = findViewById(R.id.ac_category);
        acPriority    = findViewById(R.id.ac_priority);
        acReminder    = findViewById(R.id.ac_reminder);
        etAssignedTo  = findViewById(R.id.et_assigned_to);
        etNotes       = findViewById(R.id.et_notes);
        tvDueDate     = findViewById(R.id.tv_due_date);
        tvDueTime     = findViewById(R.id.tv_due_time);
        btnSave       = findViewById(R.id.btn_save);
    }

    private void setupDropdowns() {
        // Category
        String[] categories = {
                Task.CATEGORY_COURS, Task.CATEGORY_DEVOIR,
                Task.CATEGORY_EXAMEN, Task.CATEGORY_PROJET,
                Task.CATEGORY_PERSONNEL, Task.CATEGORY_AUTRE
        };
        acCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, categories));
        acCategory.setText(Task.CATEGORY_DEVOIR, false);

        // Priority
        String[] priorities = {"Basse", "Moyenne", "Haute"};
        acPriority.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, priorities));
        acPriority.setText("Moyenne", false);

        // Reminder
        String[] reminders = {
                "Aucun rappel", "15 minutes avant", "30 minutes avant",
                "1 heure avant", "1 jour avant"
        };
        acReminder.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, reminders));
        acReminder.setText("30 minutes avant", false);
    }

    private void populateFields() {
        etTitle.setText(editingTask.getTitle());
        etDescription.setText(editingTask.getDescription());
        acCategory.setText(editingTask.getCategory(), false);
        acPriority.setText(priorityToString(editingTask.getPriority()), false);
        acReminder.setText(reminderToString(editingTask.getReminderMinutesBefore()), false);
        etAssignedTo.setText(editingTask.getAssignedTo());
        etNotes.setText(editingTask.getNotes());

        if (editingTask.getDueDateMillis() > 0) {
            selectedDateTime.setTimeInMillis(editingTask.getDueDateMillis());
            dateSelected = true;
            tvDueDate.setText(DateTimeUtils.formatDate(editingTask.getDueDateMillis()));
            tvDueTime.setText(DateTimeUtils.formatTime(editingTask.getDueDateMillis()));
        }
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    selectedDateTime.set(year, month, day);
                    dateSelected = true;
                    tvDueDate.setText(String.format("%02d/%02d/%04d", day, month + 1, year));
                },
                selectedDateTime.get(Calendar.YEAR),
                selectedDateTime.get(Calendar.MONTH),
                selectedDateTime.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    private void showTimePicker() {
        new TimePickerDialog(
                this,
                (view, hour, minute) -> {
                    selectedDateTime.set(Calendar.HOUR_OF_DAY, hour);
                    selectedDateTime.set(Calendar.MINUTE, minute);
                    tvDueTime.setText(String.format("%02d:%02d", hour, minute));
                },
                selectedDateTime.get(Calendar.HOUR_OF_DAY),
                selectedDateTime.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void saveTask() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        if (title.isEmpty()) {
            tilTitle.setError(getString(R.string.error_title_required));
            return;
        }
        tilTitle.setError(null);

        if (!dateSelected) {
            Toast.makeText(this, getString(R.string.error_date_required), Toast.LENGTH_SHORT).show();
            return;
        }

        Task task = editingTask != null ? editingTask : new Task();
        task.setUserId(session.getUserId());
        task.setTitle(title);
        task.setDescription(etDescription.getText() != null
                ? etDescription.getText().toString().trim() : "");
        task.setCategory(acCategory.getText().toString());
        task.setPriority(stringToPriority(acPriority.getText().toString()));
        task.setReminderMinutesBefore(stringToReminder(acReminder.getText().toString()));
        task.setDueDateMillis(selectedDateTime.getTimeInMillis());
        task.setAssignedTo(etAssignedTo.getText() != null
                ? etAssignedTo.getText().toString().trim() : "");
        task.setNotes(etNotes.getText() != null
                ? etNotes.getText().toString().trim() : "");
        task.setUpdatedAt(System.currentTimeMillis());

        if (editingTask != null) {
            db.taskDao().updateTask(task);
            ReminderManager.cancelReminder(this, task.getId());
        } else {
            long newId = db.taskDao().insertTask(task);
            task.setId((int) newId);
        }

        // Schedule reminder
        if (task.getReminderMinutesBefore() != Task.REMINDER_NONE) {
            ReminderManager.scheduleReminder(this, task);
        }

        Toast.makeText(this, getString(R.string.success_task_saved), Toast.LENGTH_SHORT).show();
        finish();
        overridePendingTransition(R.anim.slide_in_down, R.anim.fade_out);
    }

    private String priorityToString(int priority) {
        switch (priority) {
            case Task.PRIORITY_HIGH: return "Haute";
            case Task.PRIORITY_LOW:  return "Basse";
            default:                 return "Moyenne";
        }
    }

    private int stringToPriority(String s) {
        if ("Haute".equals(s)) return Task.PRIORITY_HIGH;
        if ("Basse".equals(s)) return Task.PRIORITY_LOW;
        return Task.PRIORITY_MEDIUM;
    }

    private String reminderToString(int minutes) {
        if (minutes == Task.REMINDER_15MIN) return "15 minutes avant";
        if (minutes == Task.REMINDER_30MIN) return "30 minutes avant";
        if (minutes == Task.REMINDER_1H)    return "1 heure avant";
        if (minutes == Task.REMINDER_1DAY)  return "1 jour avant";
        return "Aucun rappel";
    }

    private int stringToReminder(String s) {
        if (s.contains("15 min"))  return Task.REMINDER_15MIN;
        if (s.contains("30 min"))  return Task.REMINDER_30MIN;
        if (s.contains("1 heure")) return Task.REMINDER_1H;
        if (s.contains("1 jour"))  return Task.REMINDER_1DAY;
        return Task.REMINDER_NONE;
    }
}
