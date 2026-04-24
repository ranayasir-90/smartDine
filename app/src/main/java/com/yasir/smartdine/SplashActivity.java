package com.yasir.smartdine;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Set default language to English
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        if (!prefs.contains("language")) {
            editor.putString("language", "en");
        }
        editor.apply();

        // Navigate to next screen after delay
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // Check if user has logged in before
                boolean hasLoggedInBefore = prefs.getBoolean("has_logged_in_before", false);
                
                Intent intent;
                if (!hasLoggedInBefore) {
                    // First time - go to Signup
                    intent = new Intent(SplashActivity.this, SignupActivity.class);
                } else {
                    // User has logged in before - go to Login
                    intent = new Intent(SplashActivity.this, LoginActivity.class);
                }
                startActivity(intent);
                finish();
            }
        }, SPLASH_DELAY);
    }
}

