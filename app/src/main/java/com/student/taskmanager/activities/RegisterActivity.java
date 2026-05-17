package com.student.taskmanager.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.student.taskmanager.R;
import com.student.taskmanager.database.AppDatabase;
import com.student.taskmanager.models.User;
import com.student.taskmanager.utils.SessionManager;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilStudentId, tilUniversity, tilField, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etStudentId, etUniversity, etField, etPassword, etConfirmPassword;
    private MaterialButton btnRegister;
    private TextView tvLoginLink;

    private AppDatabase db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        initViews();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        });
        setupLoginLink();

        btnRegister.setOnClickListener(v -> attemptRegister());

        View btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        }
    }

    private void initViews() {
        tilName = findViewById(R.id.til_name);
        tilEmail = findViewById(R.id.til_email);
        tilStudentId = findViewById(R.id.til_student_id);
        tilUniversity = findViewById(R.id.til_university);
        tilField = findViewById(R.id.til_field);
        tilPassword = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etStudentId = findViewById(R.id.et_student_id);
        etUniversity = findViewById(R.id.et_university);
        etField = findViewById(R.id.et_field);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        btnRegister = findViewById(R.id.btn_register);
        tvLoginLink = findViewById(R.id.tv_login_link);
    }

    private void setupLoginLink() {
        String text = getString(R.string.have_account) + getString(R.string.sign_in);
        SpannableString spannable = new SpannableString(text);

        String signIn = getString(R.string.sign_in);
        int start = text.indexOf(signIn);
        int end = start + signIn.length();

        spannable.setSpan(new ForegroundColorSpan(getColor(R.color.accent)), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
            }
        }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        tvLoginLink.setText(spannable);
        tvLoginLink.setMovementMethod(LinkMovementMethod.getInstance());
        tvLoginLink.setHighlightColor(getColor(android.R.color.transparent));
    }

    private boolean validateFields() {
        boolean valid = true;

        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        if (name.isEmpty()) {
            tilName.setError(getString(R.string.error_name_required));
            valid = false;
        } else { tilName.setError(null); }

        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.error_email_required));
            valid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        } else { tilEmail.setError(null); }

        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.error_password_required));
            valid = false;
        } else if (password.length() < 6) {
            tilPassword.setError(getString(R.string.error_password_short));
            valid = false;
        } else { tilPassword.setError(null); }

        if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.error_passwords_mismatch));
            valid = false;
        } else { tilConfirmPassword.setError(null); }

        return valid;
    }

    private void attemptRegister() {
        if (!validateFields()) return;

        String email = etEmail.getText().toString().trim();

        // Check if email already exists
        if (db.userDao().emailExists(email) > 0) {
            tilEmail.setError(getString(R.string.error_email_exists));
            return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText("Création...");

        String name = etName.getText().toString().trim();
        String password = etPassword.getText().toString();
        String studentId = etStudentId.getText() != null ? etStudentId.getText().toString().trim() : "";
        String university = etUniversity.getText() != null ? etUniversity.getText().toString().trim() : "";
        String field = etField.getText() != null ? etField.getText().toString().trim() : "";

        User user = new User(name, email, password, studentId, university, field);
        long userId = db.userDao().insertUser(user);

        if (userId > 0) {
            session.createLoginSession((int) userId, email, name);
            Toast.makeText(this, getString(R.string.success_register), Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        } else {
            btnRegister.setEnabled(true);
            btnRegister.setText(getString(R.string.btn_register));
            Toast.makeText(this, "Erreur lors de la création du compte", Toast.LENGTH_SHORT).show();
        }
    }


}
