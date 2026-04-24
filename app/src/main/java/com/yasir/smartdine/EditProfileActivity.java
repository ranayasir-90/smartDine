package com.yasir.smartdine;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;
import com.yasir.smartdine.models.User;
import com.yasir.smartdine.services.FirestoreService;
import com.yasir.smartdine.services.FirebaseAuthService;

import com.google.android.material.button.MaterialButton;

public class EditProfileActivity extends AppCompatActivity {

    private ImageButton backBtn;
    private TextView profileAvatarText;
    private EditText nameInput, emailInput;
    private MaterialButton btnSave, btnChangePhoto;
    private FirestoreService firestoreService;
    private FirebaseAuthService authService;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        backBtn = findViewById(R.id.back_btn);
        profileAvatarText = findViewById(R.id.profile_avatar_text);
        nameInput = findViewById(R.id.name_input);
        emailInput = findViewById(R.id.email_input);
        btnSave = findViewById(R.id.btn_save);
        btnChangePhoto = findViewById(R.id.btn_change_photo);

        firestoreService = FirestoreService.getInstance();
        authService = FirebaseAuthService.getInstance(this);

        // Get current user ID
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getString("user_id", null);

        // Back button
        backBtn.setOnClickListener(v -> finish());

        // Change photo button
        btnChangePhoto.setOnClickListener(v -> {
            // TODO: Implement photo picker
            Toast.makeText(this, "Photo picker coming soon", Toast.LENGTH_SHORT).show();
        });

        // Load existing data
        loadUserData();

        // Save button
        btnSave.setOnClickListener(v -> {
            if (validateInputs()) {
                saveProfile();
            }
        });
    }

    private void loadUserData() {
        if (currentUserId != null) {
            firestoreService.getUserById(currentUserId, new FirestoreService.UserCallback() {
                @Override
                public void onSuccess(User user) {
                    if (user != null) {
                        if (user.getName() != null) {
                            nameInput.setText(user.getName());
                            // Set avatar initial
                            profileAvatarText.setText(String.valueOf(user.getName().charAt(0)).toUpperCase());
                        }
                        if (user.getEmail() != null) {
                            emailInput.setText(user.getEmail());
                        }
                    } else {
                        loadFromSharedPreferences();
                    }
                }

                @Override
                public void onError(String error) {
                    loadFromSharedPreferences();
                }
            });
        } else {
            loadFromSharedPreferences();
        }
    }

    private void loadFromSharedPreferences() {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String name = prefs.getString("user_name", "");
        String email = prefs.getString("user_email", "");
        
        nameInput.setText(name);
        emailInput.setText(email);
        
        if (!name.isEmpty()) {
            profileAvatarText.setText(String.valueOf(name.charAt(0)).toUpperCase());
        }
    }

    private boolean validateInputs() {
        boolean isValid = true;

        if (TextUtils.isEmpty(nameInput.getText().toString().trim())) {
            nameInput.setError("Name is required");
            isValid = false;
        } else {
            nameInput.setError(null);
        }

        String email = emailInput.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Email is required");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Please enter a valid email");
            isValid = false;
        } else {
            emailInput.setError(null);
        }

        return isValid;
    }

    private void saveProfile() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();

        // Update SharedPreferences
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("user_name", name);
        editor.putString("user_email", email);
        editor.apply();

        // Update avatar initial
        if (!name.isEmpty()) {
            profileAvatarText.setText(String.valueOf(name.charAt(0)).toUpperCase());
        }

        // Update in Firestore if user is logged in
        if (currentUserId != null) {
            User user = new User();
            user.setName(name);
            user.setEmail(email);

            firestoreService.updateUser(currentUserId, user, new FirestoreService.UserCallback() {
                @Override
                public void onSuccess(User user) {
                    Toast.makeText(EditProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(EditProfileActivity.this, "Error updating profile: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
