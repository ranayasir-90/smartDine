package com.yasir.smartdine;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;

public class SettingsActivity extends AppCompatActivity {

    private ImageButton backBtn;
    private TextView appVersionText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Setup back button
        backBtn = findViewById(R.id.back_btn);
        backBtn.setOnClickListener(v -> finish());

        appVersionText = findViewById(R.id.app_version);

        // Load app version
        loadAppVersion();

        // Privacy & Terms
        findViewById(R.id.setting_privacy).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, WebViewActivity.class);
                intent.putExtra("content_type", "privacy");
                intent.putExtra("title", "Privacy Policy");
                startActivity(intent);
            }
        });

        findViewById(R.id.setting_terms).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, WebViewActivity.class);
                intent.putExtra("content_type", "terms");
                intent.putExtra("title", "Terms & Conditions");
                startActivity(intent);
            }
        });
    }

    private void loadAppVersion() {
        try {
            PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            String versionName = packageInfo.versionName;
            appVersionText.setText(versionName);
        } catch (PackageManager.NameNotFoundException e) {
            appVersionText.setText("1.0.0");
        }
    }
}

