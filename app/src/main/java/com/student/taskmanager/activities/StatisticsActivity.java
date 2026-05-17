package com.student.taskmanager.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.student.taskmanager.R;
import com.student.taskmanager.database.AppDatabase;
import com.student.taskmanager.models.Task;
import com.student.taskmanager.utils.SessionManager;

public class StatisticsActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvTotalTasks, tvCompletedTasks, tvOverdueTasks, tvCompletionRate;
    private TextView tvCours, tvDevoir, tvExamen, tvProjet, tvPersonnel;

    private AppDatabase db;
    private SessionManager session;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);
        currentUserId = session.getUserId();

        initViews();
        loadStatistics();

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.stats_title));
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        });
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvTotalTasks = findViewById(R.id.tv_total_tasks);
        tvCompletedTasks = findViewById(R.id.tv_completed_tasks);
        tvOverdueTasks = findViewById(R.id.tv_overdue_tasks);
        tvCompletionRate = findViewById(R.id.tv_completion_rate);
        tvCours = findViewById(R.id.tv_count_cours);
        tvDevoir = findViewById(R.id.tv_count_devoir);
        tvExamen = findViewById(R.id.tv_count_examen);
        tvProjet = findViewById(R.id.tv_count_projet);
        tvPersonnel = findViewById(R.id.tv_count_personnel);
    }

    private void loadStatistics() {
        int total     = db.taskDao().getTotalTaskCount(currentUserId);
        int completed = db.taskDao().getCompletedTaskCount(currentUserId);
        int overdue   = db.taskDao().getOverdueTaskCount(currentUserId, System.currentTimeMillis());

        tvTotalTasks.setText(String.valueOf(total));
        tvCompletedTasks.setText(String.valueOf(completed));
        tvOverdueTasks.setText(String.valueOf(overdue));

        float rate = total > 0 ? (completed * 100f / total) : 0;
        tvCompletionRate.setText(String.format("%.0f%%", rate));

        // Use the efficient COUNT query instead of loading full Task lists
        tvCours.setText(String.valueOf(db.taskDao().getCategoryCount(currentUserId, Task.CATEGORY_COURS)));
        tvDevoir.setText(String.valueOf(db.taskDao().getCategoryCount(currentUserId, Task.CATEGORY_DEVOIR)));
        tvExamen.setText(String.valueOf(db.taskDao().getCategoryCount(currentUserId, Task.CATEGORY_EXAMEN)));
        tvProjet.setText(String.valueOf(db.taskDao().getCategoryCount(currentUserId, Task.CATEGORY_PROJET)));
        tvPersonnel.setText(String.valueOf(db.taskDao().getCategoryCount(currentUserId, Task.CATEGORY_PERSONNEL)));
    }
}
