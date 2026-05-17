package com.student.taskmanager.activities;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.student.taskmanager.R;
import com.student.taskmanager.database.AppDatabase;
import com.student.taskmanager.models.Task;
import com.student.taskmanager.utils.DateTimeUtils;
import com.student.taskmanager.utils.ReminderManager;

public class TaskDetailActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvTitle, tvDescription, tvCategory, tvPriority;
    // FIX: tvStatus was declared but never bound via findViewById — removed unused field,
    // status display is handled exclusively by chipStatus (Chip widget).
    private TextView tvDueDate, tvAssignedTo, tvNotes, tvCreated;
    private MaterialButton btnEdit, btnDelete, btnComplete;
    private Chip chipStatus;

    private AppDatabase db;
    private Task task;
    private int taskId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        db = AppDatabase.getInstance(this);
        taskId = getIntent().getIntExtra("task_id", -1);

        if (taskId == -1) { finish(); return; }

        initViews();
        loadTask();

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Détail de la tâche");
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        });

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTaskActivity.class);
            intent.putExtra("task_id", taskId);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        btnDelete.setOnClickListener(v -> confirmDelete());
        btnComplete.setOnClickListener(v -> toggleComplete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTask();
    }

    private void initViews() {
        toolbar      = findViewById(R.id.toolbar);
        tvTitle      = findViewById(R.id.tv_title);
        tvDescription = findViewById(R.id.tv_description);
        tvCategory   = findViewById(R.id.tv_category);
        tvPriority   = findViewById(R.id.tv_priority);
        tvDueDate    = findViewById(R.id.tv_due_date);
        tvAssignedTo = findViewById(R.id.tv_assigned_to);
        tvNotes      = findViewById(R.id.tv_notes);
        tvCreated    = findViewById(R.id.tv_created);
        chipStatus   = findViewById(R.id.chip_status);
        btnEdit      = findViewById(R.id.btn_edit);
        btnDelete    = findViewById(R.id.btn_delete);
        btnComplete  = findViewById(R.id.btn_complete);
    }

    private void loadTask() {
        task = db.taskDao().getTaskById(taskId);
        if (task == null) { finish(); return; }

        tvTitle.setText(task.getTitle());

        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            tvDescription.setText(task.getDescription());
            tvDescription.setVisibility(View.VISIBLE);
        } else {
            tvDescription.setVisibility(View.GONE);
        }

        tvCategory.setText(task.getCategory());
        tvPriority.setText(task.getPriorityLabel());
        tvDueDate.setText(DateTimeUtils.formatDateTime(task.getDueDateMillis()));
        tvCreated.setText("Créée le " + DateTimeUtils.formatDate(task.getCreatedAt()));

        if (task.getAssignedTo() != null && !task.getAssignedTo().isEmpty()) {
            tvAssignedTo.setText("👥 " + task.getAssignedTo());
            tvAssignedTo.setVisibility(View.VISIBLE);
        } else {
            tvAssignedTo.setVisibility(View.GONE);
        }

        if (task.getNotes() != null && !task.getNotes().isEmpty()) {
            tvNotes.setText(task.getNotes());
            tvNotes.setVisibility(View.VISIBLE);
        } else {
            tvNotes.setVisibility(View.GONE);
        }

        // Status chip
        chipStatus.setText(task.getStatusLabel());
        int statusColor;
        switch (task.getStatus()) {
            case Task.STATUS_DONE:
                statusColor = getColor(R.color.priority_low);
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                btnComplete.setText("Marquer comme à faire");
                break;
            case Task.STATUS_IN_PROGRESS:
                statusColor = getColor(R.color.priority_medium);
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                btnComplete.setText(getString(R.string.mark_complete));
                break;
            default:
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                if (task.isOverdue()) {
                    statusColor = getColor(R.color.priority_high);
                } else {
                    statusColor = getColor(R.color.status_todo);
                }
                btnComplete.setText(getString(R.string.mark_complete));
        }
        chipStatus.setChipBackgroundColor(
                android.content.res.ColorStateList.valueOf(statusColor));

        // Priority color
        int priorityColor;
        switch (task.getPriority()) {
            case Task.PRIORITY_HIGH: priorityColor = getColor(R.color.priority_high); break;
            case Task.PRIORITY_LOW:  priorityColor = getColor(R.color.priority_low);  break;
            default:                 priorityColor = getColor(R.color.priority_medium);
        }
        tvPriority.setTextColor(priorityColor);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la tâche")
                .setMessage("Êtes-vous sûr de vouloir supprimer \"" + task.getTitle() + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    ReminderManager.cancelReminder(this, task.getId());
                    db.taskDao().deleteTask(task);
                    Toast.makeText(this,
                            getString(R.string.success_task_deleted), Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void toggleComplete() {
        if (task.isCompleted()) {
            task.setStatus(Task.STATUS_TODO);
        } else {
            task.setStatus(Task.STATUS_DONE);
        }
        task.setUpdatedAt(System.currentTimeMillis());
        db.taskDao().updateTask(task);
        loadTask();
    }
}
