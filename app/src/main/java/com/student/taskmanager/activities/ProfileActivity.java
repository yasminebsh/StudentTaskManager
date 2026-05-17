package com.student.taskmanager.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.student.taskmanager.R;
import com.student.taskmanager.database.AppDatabase;
import com.student.taskmanager.models.User;
import com.student.taskmanager.utils.SessionManager;

public class ProfileActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvInitials, tvName, tvEmail, tvStudentId, tvUniversity, tvField;
    private TextInputEditText etBinomeName, etBinomeEmail;
    private View btnSaveProfile, btnLogout;

    private AppDatabase db;
    private SessionManager session;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        initViews();
        loadProfile();

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mon Profil");
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        });

        btnSaveProfile.setOnClickListener(v -> saveBinomeInfo());

        btnLogout.setOnClickListener(v -> {
            session.logout();
            Toast.makeText(ProfileActivity.this, "Déconnecté !", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvInitials = findViewById(R.id.tv_initials);
        tvName = findViewById(R.id.tv_name);
        tvEmail = findViewById(R.id.tv_email);
        tvStudentId = findViewById(R.id.tv_student_id);
        tvUniversity = findViewById(R.id.tv_university);
        tvField = findViewById(R.id.tv_field);
        etBinomeName = findViewById(R.id.et_binome_name);
        etBinomeEmail = findViewById(R.id.et_binome_email);
        btnSaveProfile = findViewById(R.id.btn_save_profile);
        btnLogout = findViewById(R.id.btn_logout);
    }

    private void loadProfile() {
        currentUser = db.userDao().getUserById(session.getUserId());
        if (currentUser == null) return;

        tvInitials.setText(currentUser.getInitials());
        tvName.setText(currentUser.getFullName());
        tvEmail.setText(currentUser.getEmail());
        tvStudentId.setText(currentUser.getStudentId() != null ? currentUser.getStudentId() : "Non renseigné");
        tvUniversity.setText(currentUser.getUniversity() != null ? currentUser.getUniversity() : "Non renseignée");
        tvField.setText(currentUser.getFieldOfStudy() != null ? currentUser.getFieldOfStudy() : "Non renseignée");

        if (currentUser.getBinomeName() != null) etBinomeName.setText(currentUser.getBinomeName());
        if (currentUser.getBinomeEmail() != null) etBinomeEmail.setText(currentUser.getBinomeEmail());
    }

    private void saveBinomeInfo() {
        if (currentUser == null) return;
        String name = etBinomeName.getText() != null ? etBinomeName.getText().toString().trim() : "";
        String email = etBinomeEmail.getText() != null ? etBinomeEmail.getText().toString().trim() : "";
        currentUser.setBinomeName(name);
        currentUser.setBinomeEmail(email);
        db.userDao().updateUser(currentUser);
        Toast.makeText(this, "Profil mis à jour !", Toast.LENGTH_SHORT).show();
    }
}
