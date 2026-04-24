package com.yasir.smartdine;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;
import com.yasir.smartdine.models.User;
import com.yasir.smartdine.services.FirestoreService;
import com.yasir.smartdine.services.FirebaseAuthService;

public class ProfileActivity extends AppCompatActivity {

    private ImageButton backBtn;
    private TextView profileName, profileEmail;
    private TextView profileAvatarText;
    private FirestoreService firestoreService;
    private FirebaseAuthService authService;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        backBtn = findViewById(R.id.back_btn);
        profileName = findViewById(R.id.profile_name);
        profileEmail = findViewById(R.id.profile_email);
        profileAvatarText = findViewById(R.id.profile_avatar_text);

        firestoreService = FirestoreService.getInstance();
        authService = FirebaseAuthService.getInstance(this);

        // Get current user ID
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getString("user_id", null);

        // Back button
        backBtn.setOnClickListener(v -> finish());

        // Load user data
        if (currentUserId == null) {
            // Fallback to SharedPreferences
            String name = prefs.getString("user_name", "User");
            String email = prefs.getString("user_email", "user@example.com");
            updateProfileUI(name, email);
        } else {
            loadUserData();
        }

        // Menu item clicks
        setupMenuItems();
    }

    private void updateProfileUI(String name, String email) {
        profileName.setText(name);
        profileEmail.setText(email);
        
        // Set avatar initial
        if (name != null && !name.isEmpty()) {
            profileAvatarText.setText(String.valueOf(name.charAt(0)).toUpperCase());
        } else {
            profileAvatarText.setText("U");
        }
    }

    private void loadUserData() {
        firestoreService.getUserById(currentUserId, new FirestoreService.UserCallback() {
            @Override
            public void onSuccess(User user) {
                if (user != null) {
                    String name = user.getName() != null ? user.getName() : "User";
                    String email = user.getEmail() != null ? user.getEmail() : "user@example.com";
                    updateProfileUI(name, email);
                } else {
                    // Fallback to SharedPreferences
                    SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                    String name = prefs.getString("user_name", "User");
                    String email = prefs.getString("user_email", "user@example.com");
                    updateProfileUI(name, email);
                }
            }

            @Override
            public void onError(String error) {
                // Fallback to SharedPreferences
                SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                String name = prefs.getString("user_name", "User");
                String email = prefs.getString("user_email", "user@example.com");
                updateProfileUI(name, email);
            }
        });
    }

    private void setupMenuItems() {
        // Edit Profile
        findViewById(R.id.menu_edit_profile).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        // Notifications
        findViewById(R.id.menu_notifications).setOnClickListener(v -> {
            Toast.makeText(this, "Notifications feature coming soon", Toast.LENGTH_SHORT).show();
        });

        // Favorites
        findViewById(R.id.menu_favorites).setOnClickListener(v -> {
            Toast.makeText(this, "Favorites feature coming soon", Toast.LENGTH_SHORT).show();
        });

        // Payment Methods
        findViewById(R.id.menu_payment).setOnClickListener(v -> {
            Toast.makeText(this, "Payment Methods feature coming soon", Toast.LENGTH_SHORT).show();
        });

        // Help & Support
        findViewById(R.id.menu_help).setOnClickListener(v -> {
            Toast.makeText(this, "Help & Support feature coming soon", Toast.LENGTH_SHORT).show();
        });

        // Settings
        findViewById(R.id.menu_settings).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        // Logout
        findViewById(R.id.menu_logout).setOnClickListener(v -> {
            showLogoutDialog();
        });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    // Clear SharedPreferences
                    SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.clear();
                    editor.apply();

                    // Sign out from Firebase
                    authService.signOut();

                    // Navigate to LoginActivity
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
