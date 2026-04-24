package com.yasir.smartdine;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Toast;
import android.widget.TextView;
import androidx.core.content.ContextCompat;

import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;
import com.yasir.smartdine.services.FirebaseAuthService;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import android.widget.ProgressBar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class SignupActivity extends AppCompatActivity {

    private TextInputLayout nameInputLayout, emailInputLayout, passwordInputLayout, confirmPasswordInputLayout, birthdayInputLayout;
    private TextInputEditText nameInput, emailInput, passwordInput, confirmPasswordInput, birthdayInput;
    private MaterialButtonToggleGroup genderToggle;
    private MaterialButton btnSaveContinue;
    private ProgressBar progressBar;
    private FirebaseAuthService authService;
    private SimpleDateFormat dateFormatter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        nameInputLayout = findViewById(R.id.name_input_layout);
        emailInputLayout = findViewById(R.id.email_input_layout);
        passwordInputLayout = findViewById(R.id.password_input_layout);
        confirmPasswordInputLayout = findViewById(R.id.confirm_password_input_layout);
        birthdayInputLayout = findViewById(R.id.birthday_input_layout);

        nameInput = findViewById(R.id.name_input);
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        confirmPasswordInput = findViewById(R.id.confirm_password_input);
        birthdayInput = findViewById(R.id.birthday_input);

        genderToggle = findViewById(R.id.gender_toggle);
        btnSaveContinue = findViewById(R.id.btn_save_continue);
        
        authService = FirebaseAuthService.getInstance(this);
        
        // Set password toggle icon color to dark red for both password fields - using color state list resource
        ColorStateList redColor = ContextCompat.getColorStateList(this, R.color.red_dark);
        if (redColor == null) {
            redColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.red_dark));
        }
        final ColorStateList finalRedColor = redColor;
        
        if (passwordInputLayout != null) {
            // Set immediately
            passwordInputLayout.setEndIconTintList(finalRedColor);
            
            // Set after layout
            passwordInputLayout.post(new Runnable() {
                @Override
                public void run() {
                    passwordInputLayout.setEndIconTintList(finalRedColor);
                }
            });
            
            // Set after view tree observer
            passwordInputLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    passwordInputLayout.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    passwordInputLayout.setEndIconTintList(finalRedColor);
                }
            });
        }
        
        if (confirmPasswordInputLayout != null) {
            // Set immediately
            confirmPasswordInputLayout.setEndIconTintList(finalRedColor);
            
            // Set after layout
            confirmPasswordInputLayout.post(new Runnable() {
                @Override
                public void run() {
                    confirmPasswordInputLayout.setEndIconTintList(finalRedColor);
                }
            });
            
            // Set after view tree observer
            confirmPasswordInputLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    confirmPasswordInputLayout.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    confirmPasswordInputLayout.setEndIconTintList(finalRedColor);
                }
            });
        }
        
        // Initialize date formatter
        dateFormatter = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        
        // Setup birthday field click listener
        setupBirthdayPicker();

        btnSaveContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateInputs()) {
                    performSignup();
                }
            }
        });
        
        // Already have an account? Login text - navigate to login
        // Format text: "Already have an account? Login" with "Login" in golden color
        TextView btnAlreadyHaveAccount = findViewById(R.id.btn_already_have_account);
        String fullText = "Already have an account? Login";
        SpannableString spannableString = new SpannableString(fullText);
        int startIndex = fullText.indexOf("Login");
        if (startIndex != -1) {
            int endIndex = startIndex + "Login".length();
            spannableString.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.red_dark)),
                startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        btnAlreadyHaveAccount.setText(spannableString);
        
        btnAlreadyHaveAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
    
    private void setupBirthdayPicker() {
        // Create date picker
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Birthday")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();
        
        datePicker.addOnPositiveButtonClickListener(selection -> {
            Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            calendar.setTimeInMillis(selection);
            String formattedDate = dateFormatter.format(calendar.getTime());
            birthdayInput.setText(formattedDate);
        });
        
        // Set click listener on birthday input
        birthdayInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                datePicker.show(getSupportFragmentManager(), "BIRTHDAY_PICKER");
            }
        });
        
        // Also handle click on the TextInputLayout
        birthdayInputLayout.setEndIconOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                datePicker.show(getSupportFragmentManager(), "BIRTHDAY_PICKER");
            }
        });
    }

    private boolean validateInputs() {
        boolean isValid = true;

        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            nameInputLayout.setError("Full name is required");
            isValid = false;
        } else {
            nameInputLayout.setError(null);
        }

        if (TextUtils.isEmpty(email)) {
            emailInputLayout.setError("Email is required");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.setError("Please enter a valid email");
            isValid = false;
        } else {
            emailInputLayout.setError(null);
        }

        if (TextUtils.isEmpty(password)) {
            passwordInputLayout.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            passwordInputLayout.setError("Password must be at least 6 characters");
            isValid = false;
        } else {
            passwordInputLayout.setError(null);
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            confirmPasswordInputLayout.setError("Please confirm your password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            confirmPasswordInputLayout.setError("Passwords do not match");
            isValid = false;
        } else {
            confirmPasswordInputLayout.setError(null);
        }

        return isValid;
    }

    private void performSignup() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        
        // Get gender
        String gender = null;
        if (genderToggle != null) {
            int selectedId = genderToggle.getCheckedButtonId();
            if (selectedId == R.id.btn_male) {
                gender = "Male";
            } else if (selectedId == R.id.btn_female) {
                gender = "Female";
            }
        }

        // Show progress
        btnSaveContinue.setEnabled(false);
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }

        authService.signUp(email, password, name, "", new FirebaseAuthService.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                btnSaveContinue.setEnabled(true);
                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }
                
                // Mark that user has logged in before
                SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("has_logged_in_before", true);
                editor.apply();
                
                Toast.makeText(SignupActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(SignupActivity.this, HomeActivity.class);
                intent.putExtra("is_guest", false);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String error) {
                btnSaveContinue.setEnabled(true);
                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }
                
                Toast.makeText(SignupActivity.this, "Signup failed: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}

