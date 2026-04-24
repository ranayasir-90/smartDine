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
import androidx.core.content.ContextCompat;

import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;
import com.yasir.smartdine.services.FirebaseAuthService;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import android.widget.TextView;
import android.widget.ProgressBar;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailInputLayout, passwordInputLayout;
    private TextInputEditText emailInput, passwordInput;
    private MaterialButton btnLogin;
    private TextView btnForgotPassword, btnGuest;
    private ProgressBar progressBar;
    private FirebaseAuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailInputLayout = findViewById(R.id.email_input_layout);
        passwordInputLayout = findViewById(R.id.password_input_layout);
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        btnLogin = findViewById(R.id.btn_login);
        btnForgotPassword = findViewById(R.id.btn_forgot_password);
        btnGuest = findViewById(R.id.btn_guest);
        
        authService = FirebaseAuthService.getInstance(this);
        
        // Set password toggle icon color to dark red - using color state list resource
        if (passwordInputLayout != null) {
            ColorStateList redColor = ContextCompat.getColorStateList(this, R.color.red_dark);
            if (redColor == null) {
                redColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.red_dark));
            }
            final ColorStateList finalRedColor = redColor;
            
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
        
        // Check if user is already logged in
        if (authService.isLoggedIn()) {
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("is_guest", false);
            startActivity(intent);
            finish();
        }

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateInputs()) {
                    performLogin();
                }
            }
        });

        // Don't have account text - navigate to signup
        // Format text: "Don't have an account? Sign Up" with "Sign Up" in golden color
        String fullText = "Don't have an account? Sign Up";
        SpannableString spannableString = new SpannableString(fullText);
        int startIndex = fullText.indexOf("Sign Up");
        if (startIndex != -1) {
            int endIndex = startIndex + "Sign Up".length();
            spannableString.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.red_dark)),
                startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        btnGuest.setText(spannableString);
        
        btnGuest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to Signup
                navigateToSignup(v);
            }
        });

        btnForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO: Navigate to forgot password screen
                Toast.makeText(LoginActivity.this, "Forgot Password feature coming soon", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateInputs() {
        boolean isValid = true;

        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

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

        return isValid;
    }

    private void performLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // Show progress
        btnLogin.setEnabled(false);
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }

        authService.signIn(email, password, new FirebaseAuthService.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                btnLogin.setEnabled(true);
                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }
                
                // Mark that user has logged in before
                SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("has_logged_in_before", true);
                editor.apply();
                
                Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                
                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                intent.putExtra("is_guest", false);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String error) {
                btnLogin.setEnabled(true);
                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }
                
                Toast.makeText(LoginActivity.this, "Login failed: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    public void navigateToSignup(View view) {
        Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
        startActivity(intent);
    }
}

