package com.example.dinamis;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * SignUpActivity.java — The registration screen.
 *
 * This screen lets new users create an account with:
 *   - Username
 *   - Email
 *   - Password
 *   - Confirm Password
 *
 * It validates all inputs (non-empty, passwords match) and then
 * saves the new user to the SQLite database. After successful
 * registration, it navigates back to the Sign-In screen.
 */
public class SignUpActivity extends AppCompatActivity {

    // ── UI elements ──
    private TextInputEditText etUsername, etEmail, etPassword, etConfirmPassword;
    private MaterialButton btnCreateAccount;
    private TextView tvGoToSignIn;

    // ── Database helper ──
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // Initialize the database helper
        dbHelper = new DatabaseHelper(this);

        // Find views by their IDs
        etUsername = findViewById(R.id.etSignUpUsername);
        etEmail = findViewById(R.id.etSignUpEmail);
        etPassword = findViewById(R.id.etSignUpPassword);
        etConfirmPassword = findViewById(R.id.etSignUpConfirmPassword);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        tvGoToSignIn = findViewById(R.id.tvGoToSignIn);

        // ── Create Account button click ──
        btnCreateAccount.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            // Validate all inputs
            if (username.isEmpty()) {
                etUsername.setError("Username is required");
                return;
            }
            if (email.isEmpty()) {
                etEmail.setError("Email is required");
                return;
            }
            if (password.isEmpty()) {
                etPassword.setError("Password is required");
                return;
            }
            if (confirmPassword.isEmpty()) {
                etConfirmPassword.setError("Please confirm your password");
                return;
            }
            if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");
                return;
            }

            // Try to register the user
            boolean success = dbHelper.registerUser(username, email, password);

            if (success) {
                Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                // Go back to sign in
                startActivity(new Intent(this, SignInActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
            }
        });

        // ── Sign In link click ──
        tvGoToSignIn.setOnClickListener(v -> {
            startActivity(new Intent(this, SignInActivity.class));
            finish();
        });
    }
}
