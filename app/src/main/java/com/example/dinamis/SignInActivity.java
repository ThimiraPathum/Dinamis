package com.example.dinamis;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * SignInActivity.java — The login screen.
 *
 * This screen lets existing users sign in with their username and password.
 * It validates the credentials against the SQLite database.
 *
 * On successful login:
 *   - Saves the user ID in SharedPreferences (to keep the user logged in)
 *   - Navigates to the TaskActivity (main screen)
 *
 * It also has a link to navigate to the Sign-Up screen.
 */
public class SignInActivity extends AppCompatActivity {

    // ── UI elements ──
    private TextInputEditText etUsername, etPassword;
    private MaterialButton btnSignIn;
    private TextView tvGoToSignUp;

    // ── Database helper ──
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if user is already logged in
        SharedPreferences prefs = getSharedPreferences("dinamis_prefs", MODE_PRIVATE);
        int savedUserId = prefs.getInt("user_id", -1);
        if (savedUserId != -1) {
            // User is already logged in, go straight to tasks
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_sign_in);

        // Initialize the database helper
        dbHelper = new DatabaseHelper(this);

        // Find views by their IDs
        etUsername = findViewById(R.id.etSignInUsername);
        etPassword = findViewById(R.id.etSignInPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvGoToSignUp = findViewById(R.id.tvGoToSignUp);

        // ── Sign In button click ──
        btnSignIn.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Validate inputs
            if (username.isEmpty()) {
                etUsername.setError("Username is required");
                return;
            }
            if (password.isEmpty()) {
                etPassword.setError("Password is required");
                return;
            }

            // Try to login
            int userId = dbHelper.loginUser(username, password);

            if (userId != -1) {
                // Login successful! Save user ID in SharedPreferences
                SharedPreferences.Editor editor = prefs.edit();
                editor.putInt("user_id", userId);
                editor.apply();

                // Show success message
                Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show();

                // Go to the main tasks screen
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                // Login failed
                Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
            }
        });

        // ── Sign Up link click ──
        tvGoToSignUp.setOnClickListener(v -> {
            startActivity(new Intent(this, SignUpActivity.class));
        });
    }
}
