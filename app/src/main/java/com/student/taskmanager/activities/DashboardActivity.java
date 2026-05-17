package com.student.taskmanager.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.student.taskmanager.R;
import com.student.taskmanager.adapters.TaskAdapter;
import com.student.taskmanager.database.AppDatabase;
import com.student.taskmanager.models.Task;
import com.student.taskmanager.utils.DateTimeUtils;
import com.student.taskmanager.utils.SessionManager;

import java.util.Calendar;
import java.util.List;

public class DashboardActivity extends AppCompatActivity implements TaskAdapter.OnTaskClickListener {

    private TextView tvGreeting, tvUserName, tvDate;
    private TextView tvTasksTotal, tvTasksDone, tvTasksOverdue;
    private RecyclerView rvTasks;
    private ChipGroup chipGroupFilter;
    private ExtendedFloatingActionButton fabAddTask;
    private BottomNavigationView bottomNav;

    private AppDatabase db;
    private SessionManager session;
    private TaskAdapter taskAdapter;
    private int currentUserId;
    private String currentFilter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);
        currentUserId = session.getUserId();

        initViews();
        setupBottomNav();
        setupFilterChips();
        loadData();

        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTaskActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_up, R.anim.fade_out);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // Refresh on return
    }

    private void initViews() {
        tvGreeting      = findViewById(R.id.tv_greeting);
        tvUserName      = findViewById(R.id.tv_user_name);
        tvDate          = findViewById(R.id.tv_date);
        tvTasksTotal    = findViewById(R.id.tv_tasks_total);
        tvTasksDone     = findViewById(R.id.tv_tasks_done);
        tvTasksOverdue  = findViewById(R.id.tv_tasks_overdue);
        rvTasks         = findViewById(R.id.rv_tasks);
        chipGroupFilter = findViewById(R.id.chip_group_filter);
        fabAddTask      = findViewById(R.id.fab_add_task);
        bottomNav       = findViewById(R.id.bottom_nav);

        // Set greeting based on time of day
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour < 12)      greeting = getString(R.string.good_morning);
        else if (hour < 18) greeting = getString(R.string.good_afternoon);
        else                greeting = getString(R.string.good_evening);

        tvGreeting.setText(greeting);
        tvUserName.setText(session.getFirstName() + " 👋");
        tvDate.setText(DateTimeUtils.formatDisplayDate(System.currentTimeMillis()));

        // Setup RecyclerView
        taskAdapter = new TaskAdapter(this, this);
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        rvTasks.setAdapter(taskAdapter);
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true; // Already here
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(this, StatisticsActivity.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                return true;
            }
            return false;
        });
    }

    private void setupFilterChips() {
        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);

            // FIX: Added missing chip_devoir and chip_personnel cases
            if      (checkedId == R.id.chip_all)      currentFilter = "all";
            else if (checkedId == R.id.chip_today)    currentFilter = "today";
            else if (checkedId == R.id.chip_high)     currentFilter = "high";
            else if (checkedId == R.id.chip_cours)    currentFilter = Task.CATEGORY_COURS;
            else if (checkedId == R.id.chip_devoir)   currentFilter = Task.CATEGORY_DEVOIR;
            else if (checkedId == R.id.chip_examen)   currentFilter = Task.CATEGORY_EXAMEN;
            else if (checkedId == R.id.chip_projet)   currentFilter = Task.CATEGORY_PROJET;
            else if (checkedId == R.id.chip_personnel) currentFilter = Task.CATEGORY_PERSONNEL;

            applyFilter();
        });
    }

    private void loadData() {
        int total  = db.taskDao().getTotalTaskCount(currentUserId);
        int done   = db.taskDao().getCompletedTaskCount(currentUserId);
        int overdue = db.taskDao().getOverdueTaskCount(currentUserId, System.currentTimeMillis());

        tvTasksTotal.setText(String.valueOf(total));
        tvTasksDone.setText(String.valueOf(done));
        tvTasksOverdue.setText(String.valueOf(overdue));

        applyFilter();
    }

    private void applyFilter() {
        List<Task> tasks;
        long now = System.currentTimeMillis();

        switch (currentFilter) {
            case "today":
                tasks = db.taskDao().getTasksForDay(currentUserId,
                        DateTimeUtils.getStartOfDay(now),
                        DateTimeUtils.getEndOfDay(now));
                break;
            case "high":
                tasks = db.taskDao().getTasksByPriority(currentUserId, Task.PRIORITY_HIGH);
                break;
            case Task.CATEGORY_COURS:
            case Task.CATEGORY_DEVOIR:
            case Task.CATEGORY_EXAMEN:
            case Task.CATEGORY_PROJET:
            case Task.CATEGORY_PERSONNEL:
                tasks = db.taskDao().getTasksByCategory(currentUserId, currentFilter);
                break;
            default:
                tasks = db.taskDao().getPendingTasksForUser(currentUserId);
                break;
        }

        taskAdapter.setTasks(tasks);

        View emptyState = findViewById(R.id.layout_empty);
        if (emptyState != null) {
            emptyState.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onTaskClick(Task task) {
        Intent intent = new Intent(this, TaskDetailActivity.class);
        intent.putExtra("task_id", task.getId());
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    public void onTaskCompleteToggle(Task task) {
        task.setStatus(task.isCompleted() ? Task.STATUS_TODO : Task.STATUS_DONE);
        task.setUpdatedAt(System.currentTimeMillis());
        db.taskDao().updateTask(task);
        loadData();
    }
}
