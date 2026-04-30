package com.example.mynavigationapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mynavigationapplication.data.DatabaseHelper;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvSubtitle, tvToggleAction;
    private boolean isLoginMode = true;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        tvToggleAction = findViewById(R.id.tvToggleAction);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isLoginMode) {
                // Check SQLite for credentials
                if (dbHelper.checkUser(email, password)) {
                    navigateToDashboard();
                } else {
                    Toast.makeText(this, "Invalid Email or Password", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Register new user in SQLite
                if (dbHelper.registerUser(email, password)) {
                    Toast.makeText(this, "Account Created! Please Login.", Toast.LENGTH_SHORT).show();
                    toggleMode(); // Switch back to login mode
                } else {
                    Toast.makeText(this, "Registration Failed (Email might exist)", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvToggleAction.setOnClickListener(v -> toggleMode());
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        if (!isLoginMode) {
            tvSubtitle.setText("Create your TaskFlow account");
            btnLogin.setText("Sign Up");
            tvToggleAction.setText("Already have an account? Login");
        } else {
            tvSubtitle.setText("Organize your life elegantly");
            btnLogin.setText("Login");
            tvToggleAction.setText("Don't have an account? Sign Up");
        }
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}