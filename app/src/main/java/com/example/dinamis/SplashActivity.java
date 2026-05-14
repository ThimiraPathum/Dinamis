package com.example.dinamis;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SplashActivity.java — The first screen the user sees when opening the app.
 *
 * This screen displays:
 *   - The DINAMIS logo (centered, 192x192 dp)
 *   - The app title "DINAMIS" in bold
 *   - The subtitle "Your smart task management"
 *
 * After 2 seconds, it automatically navigates to the Sign-In screen.
 * We use a Handler with postDelayed() to create this delay.
 */
public class SplashActivity extends AppCompatActivity {

    // How long the splash screen is displayed (2 seconds = 2000 ms)
    private static final int SPLASH_DELAY = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Set the layout for this activity
        setContentView(R.layout.activity_splash);

        // After 2 seconds, go to the Sign-In screen
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Create an Intent to start SignInActivity
            Intent intent = new Intent(SplashActivity.this, SignInActivity.class);
            startActivity(intent);
            // Close the splash screen so the user can't go back to it
            finish();
        }, SPLASH_DELAY);
    }
}
